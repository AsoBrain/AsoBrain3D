/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2019 Peter S. Heijnen
 *
 * This library is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 2.1 of the License, or (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
 */
package ab.j3d.awt.view.jogl;

import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.*;
import javax.swing.*;

import ab.j3d.awt.view.*;
import ab.j3d.model.*;
import ab.j3d.view.*;
import com.jogamp.nativewindow.*;
import com.jogamp.opengl.*;
import com.jogamp.opengl.awt.*;
import com.jogamp.opengl.fixedfunc.*;
import com.jogamp.opengl.glu.*;
import org.jspecify.annotations.*;

/**
 * JOGL view implementation.
 *
 * @author G.B.M. Rupert
 */
public class JOGLView
extends View3D
implements GLEventListener
{
	/**
	 * Engine that created this view.
	 */
	private final JOGLEngine joglEngine;

	/**
	 * Component through which a rendering of the view is shown.
	 */
	private final GLCanvas glCanvas;

	/**
	 * Specifies which OpenGL capabilities should be used, if available.
	 */
	private final JOGLConfiguration configuration;

	/**
	 * Provides information about OpenGL capabilities.
	 */
	private @Nullable JOGLCapabilities capabilities;

	/**
	 * Scene input translator for this View.
	 */
	private final ViewControlInput controlInput;

	/**
	 * Front clipping plane distance in view units.
	 */
	private double frontClipDistance;

	/**
	 * Back clipping plane distance in view units.
	 */
	private double backClipDistance;

	/**
	 * Render thread.
	 */
	private @Nullable RenderThread renderThread;

	/**
	 * JOGL renderer.
	 */
	private @Nullable JOGLRenderer renderer;

	/**
	 * Texture cache listener.
	 */
	private final TextureCacheListener textureCacheListener;

	/**
	 * Graphics context for painting 2D graphics to the GL.
	 */
	private @Nullable JOGLGraphics2D graphics2D;

	/**
	 * Prevents the view from being disposed multiple times.
	 */
	private boolean disposed = false;

	/**
	 * Construct new view.
	 *
	 * @param joglEngine Engine that created this view.
	 * @param scene      Scene to view.
	 */
	public JOGLView( JOGLEngine joglEngine, Scene scene )
	{
		super( scene );

		this.joglEngine = joglEngine;
		frontClipDistance = 0.1 / scene.getUnit();
		backClipDistance = 100.0 / scene.getUnit();
		renderThread = null;
		renderer = null;
		graphics2D = null;

		/* Use heavyweight popups, since we use a heavyweight canvas */
		JPopupMenu.setDefaultLightWeightPopupEnabled( false );

		GLProfile profile = GLProfile.get( GLProfile.GL2 );

		var capabilities = new GLCapabilities( profile );
		capabilities.setRedBits( 8 );
		capabilities.setGreenBits( 8 );
		capabilities.setBlueBits( 8 );
		capabilities.setDepthBits( 24 );

		JOGLConfiguration configuration = joglEngine.getConfiguration();
		this.configuration = configuration;
		if ( configuration.isFSAAEnabled() )
		{
			capabilities.setSampleBuffers( true );
			/* set multisampling to 4, most graphic cards support this, if they don't support multisampling it will silently fail */
			capabilities.setNumSamples( 4 );
		}

		var glCanvas = new GLCanvas( capabilities, new CapabilitiesChooser(), null );
		glCanvas.setSharedAutoDrawable( joglEngine.getSharedAutoDrawable( profile, capabilities ) );
		glCanvas.setMinimumSize( new Dimension( 0, 0 ) ); //resize workaround
		glCanvas.addGLEventListener( this );
		glCanvas.addHierarchyListener( new DisposeListener() );
		this.glCanvas = glCanvas;

		var controlInput = new ViewControlInput( this );
		this.controlInput = controlInput;

		var defaultViewControl = new DefaultViewControl();
		controlInput.addControlInputListener( defaultViewControl );
		addOverlay( defaultViewControl );

		update();

		TextureCacheListener textureCacheListener = new TextureCacheListener()
		{
			@Override
			public void textureChanged( TextureCache textureCache, TextureProxy textureProxy )
			{
				startRenderer();
			}
		};
		TextureCache textureCache = joglEngine.getTextureCache();
		textureCache.addListener( textureCacheListener );
		this.textureCacheListener = textureCacheListener;
	}

	/**
	 * Add overlay that displays the render statistics.
	 */
	public void addStatisticsOverlay()
	{
		addOverlay( new RenderStatisticsOverlay() );
	}

	/**
	 * Returns the view's rendering configuration.
	 *
	 * @return Rendering configuration.
	 */
	public JOGLConfiguration getConfiguration()
	{
		return configuration;
	}

	/**
	 * Returns the view's rendering capabilities.
	 *
	 * @return Rendering capabilities.
	 */
	public JOGLCapabilities getCapabilities()
	{
		return capabilities;
	}

	@Override
	public double getFrontClipDistance()
	{
		return frontClipDistance;
	}

	@Override
	public void setFrontClipDistance( double frontClipDistance )
	{
		this.frontClipDistance = frontClipDistance;
		update();
	}

	@Override
	public double getBackClipDistance()
	{
		return backClipDistance;
	}

	@Override
	public void setBackClipDistance( double backClipDistance )
	{
		this.backClipDistance = backClipDistance;
		update();
	}

	@Override
	public void dispose()
	{
		if ( !disposed )
		{
			disposed = true;

			try
			{
				disposeContext();
				glCanvas.destroy();

				TextureCache textureCache = joglEngine.getTextureCache();
				textureCache.removeListener( textureCacheListener );

				super.dispose();
			}
			catch ( Exception e )
			{
				e.printStackTrace();
			}
		}
	}

	/**
	 * Disposes the GL context and associated resources. Either to dispose the view
	 * completely or to switch to another GL context (e.g. another screen).
	 */
	private void disposeContext()
	{
		GLContext context = glCanvas.getContext();
		if ( context != null )
		{
			try
			{
				context.release();
			}
			catch ( GLException gle )
			{
				// expected
			}
			finally
			{
				context.destroy();
			}
		}

		renderer = null;
		capabilities = null;

		JOGLGraphics2D graphics2D = this.graphics2D;
		if ( graphics2D != null )
		{
			graphics2D.dispose();
			this.graphics2D = null;
		}
	}

	@Override
	public Component getComponent()
	{
		return glCanvas;
	}

	@Override
	public void update()
	{
		startRenderer();
	}

	@Override
	public Projector getProjector()
	{
		GLCanvas viewComponent = glCanvas;
		int imageWidth = viewComponent.getWidth();
		int imageHeight = viewComponent.getHeight();
		double imageResolution = getResolution();

		Scene scene = getScene();
		double viewUnit = scene.getUnit();

		double fieldOfView = getFieldOfView();
		double zoomFactor = getZoomFactor();
		double frontClipDistance = this.frontClipDistance;
		double backClipDistance = this.backClipDistance;

		return Projector.createInstance( getProjectionPolicy(), imageWidth, imageHeight, imageResolution, viewUnit, frontClipDistance, backClipDistance, fieldOfView, zoomFactor );
	}

	@Override
	public ViewControlInput getControlInput()
	{
		return controlInput;
	}

	/**
	 * Start render thread.
	 */
	private void startRenderer()
	{
		RenderThread renderThread = this.renderThread;
		if ( renderThread == null || !renderThread.isAlive() )
		{
			if ( glCanvas.isShowing() )
			{
				renderThread = new RenderThread();
				this.renderThread = renderThread;
				renderThread.start();
			}
		}
		else
		{
			renderThread.requestUpdate();
		}
	}

	/**
	 * Disposes the current renderer. It will automatically be replaced with a new
	 * renderer when the next frame is rendered.
	 */
	public void disposeRenderer()
	{
		JOGLRenderer renderer = this.renderer;

		if ( renderer != null )
		{
			GLContext current = GLContext.getCurrent();
			GLContext context = glCanvas.getContext();

			if ( current == context )
			{
				renderer.dispose();
				renderer = null;
			}
			else
			{
				if ( context.makeCurrent() != GLContext.CONTEXT_NOT_CURRENT )
				{
					try
					{
						renderer.dispose();
						renderer = null;
					}
					finally
					{
						context.release();
						if ( current != null )
						{
							if ( current.makeCurrent() == GLContext.CONTEXT_NOT_CURRENT )
							{
								System.out.println( "Failed to make original GL context current after 'disposeRenderer'." );
							}
						}
					}
				}
			}

			this.renderer = renderer;
		}
	}

	/**
	 * Render loop for the view.
	 */
	private class RenderThread
	extends Thread
	{
		/**
		 * This thread control flag is set when <code>requestUpdate()</code> is
		 * called. It is used to trigger the thread loop to start rendering a new
		 * image. It is also tested at various loop points in the rendering code to
		 * abort rendering of a previous image, so the next rendering will be
		 * completed as soon as possible.
		 *
		 * @see #requestUpdate()
		 */
		protected boolean updateRequested;

		/**
		 * Construct render thread.
		 */
		private RenderThread()
		{
			super( "JOGLView.renderThread:" );
			setDaemon( true );
			setPriority( NORM_PRIORITY );
			updateRequested = true;
		}

		@Override
		public void run()
		{
			GLCanvas viewComponent = glCanvas;
			while ( !disposed && viewComponent.isShowing() )
			{
				boolean exceptionOccurred = false;

				try
				{
					if ( isAnimationRunning() || updateRequested )
					{
						if ( viewComponent.isShowing() && ( viewComponent.getWidth() > 0 ) && ( viewComponent.getHeight() > 0 ) )
						{
							updateRequested = false;
							viewComponent.display();
						}
					}
				}
				catch ( Throwable t )
				{
					System.err.println( "Render exception: " + t );
					t.printStackTrace( System.err );

					GLContext context = GLContext.getCurrent();
					if ( context != null )
					{
						try
						{
							context.release();
						}
						catch ( GLException e )
						{
							e.printStackTrace();
						}
					}

					exceptionOccurred = true;
				}

				if ( exceptionOccurred || !( isAnimationRunning() || updateRequested ) )
				{
					/*
					 * No update needed or an exception occured.
					 *
					 * Wait 300ms or wait to be notified.
					 */
					try
					{
						synchronized ( this )
						{
							wait( 300L );
						}
					}
					catch ( InterruptedException e )
					{ /*ignored*/ }
				}
			}
		}

		/**
		 * Request update of rendered image.
		 */
		public void requestUpdate()
		{
			updateRequested = true;

			synchronized ( this )
			{
				notifyAll();
			}
		}
	}

	/**
	 * Initialize GL context.
	 *
	 * @param glAutoDrawable Target for performing OpenGL rendering.
	 */
	@Override
	public void init( GLAutoDrawable glAutoDrawable )
	{
		capabilities = new JOGLCapabilities( glCanvas.getContext() );

		try
		{
			GL gl = new DebugGL2( glAutoDrawable.getGL().getGL2() );
			glAutoDrawable.setGL( gl );

			getOrCreateRenderer( gl, true );
		}
		catch ( Throwable t )
		{
			t.printStackTrace();
		}
	}

	@Override
	public void dispose( GLAutoDrawable glAutoDrawable )
	{
		disposeContext();
	}

	@Override
	public void reshape( GLAutoDrawable glAutoDrawable, int x, int y, int width, int height )
	{
		try
		{
			if ( renderThread != null )
			{
				renderThread.requestUpdate();
			}
		}
		catch ( Throwable t )
		{
			t.printStackTrace();
		}
	}

	@Override
	public final void display( GLAutoDrawable glAutoDrawable )
	{
		fireBeforeFrameEvent();

		try
		{
			displayImpl( glAutoDrawable );
		}
		catch ( Throwable t )
		{
			t.printStackTrace();
		}

		fireAfterFrameEvent();
	}

	/**
	 * Renders a frame.
	 *
	 * @param glAutoDrawable Component to render to.
	 */
	protected void displayImpl( GLAutoDrawable glAutoDrawable )
	{
		GL gl = glAutoDrawable.getGL();
		GL2 gl2 = gl.getGL2();

		int width = glAutoDrawable.getSurfaceWidth();
		int height = glAutoDrawable.getSurfaceHeight();

		if ( ( width > 0 ) && ( height > 0 ) )
		{
			double aspect = (double)width / (double)height;

			ProjectionPolicy projectionPolicy = getProjectionPolicy();
			if ( projectionPolicy == ProjectionPolicy.PARALLEL )
			{
				Scene scene = getScene();
				double left = -0.5 * (double)width;
				double right = 0.5 * (double)width;
				double bottom = -0.5 * (double)height;
				double top = 0.5 * (double)height;
				double scale = getZoomFactor() * scene.getUnit() / getResolution();
				double near = frontClipDistance * scale;
				double far = backClipDistance * scale;

				gl2.glMatrixMode( GLMatrixFunc.GL_PROJECTION );
				gl2.glLoadIdentity();
				gl2.glOrtho( left, right, bottom, top, near, far );
				gl2.glScaled( scale, scale, scale );
			}
			else if ( projectionPolicy == ProjectionPolicy.PERSPECTIVE )
			{
				double fov = Math.toDegrees( getFieldOfView() );
				double near = frontClipDistance;
				double far = backClipDistance;

				/* Setup the projection matrix. */
				gl2.glMatrixMode( GLMatrixFunc.GL_PROJECTION );
				gl2.glLoadIdentity();

				var glu = new GLU();
				glu.gluPerspective( fov, 1.0, near, far );
				gl.glHint( GL2ES1.GL_PERSPECTIVE_CORRECTION_HINT, GL.GL_NICEST );

				gl2.glScaled( 1.0, aspect, 1.0 );
			}
			else
			{
				throw new AssertionError( "Not implemented: " + projectionPolicy );
			}

			renderScene( gl );

			if ( hasOverlay() )
			{
				JOGLGraphics2D joglGraphics2D = graphics2D;
				if ( joglGraphics2D == null )
				{
					joglGraphics2D = new JOGLGraphics2D( glAutoDrawable );
					graphics2D = joglGraphics2D;
				}
				else
				{
					joglGraphics2D.reset();
				}

				paintOverlay( joglGraphics2D );
			}

			if ( isAnimationRunning() )
			{
				startRenderer();
			}
		}
	}

	/**
	 * Renders the scene.
	 *
	 * @param gl OpenGL pipeline.
	 */
	private void renderScene( GL gl )
	{
		Scene scene = getScene();

		/* Setup initial style and apply style filters to this view. */
		var defaultStyle = new RenderStyle();
		Collection<RenderStyleFilter> styleFilters = getRenderStyleFilters();
		RenderStyle viewStyle = defaultStyle.applyFilters( styleFilters, this );

		/* Apply view transform. */
		GL2 gl2 = gl.getGL2();
		gl2.glMatrixMode( GLMatrixFunc.GL_MODELVIEW );
		gl2.glLoadIdentity();
		JOGLTools.glMultMatrixd( gl, getScene2View() );

		JOGLRenderer renderer = getOrCreateRenderer( gl, false );
		renderer.setSceneToViewTransform( getScene2View() );
		renderer.renderScene( scene, styleFilters, viewStyle, getBackground(), getGrid() );
	}

	/**
	 * Creates a renderer for the given OpenGL pipeline or returns an existing
	 * one.
	 *
	 * @param gl         OpenGL pipeline.
	 * @param alwaysInit Always call {@link JOGLRenderer#init()} vs. only if a new
	 *                   renderer was created.
	 *
	 * @return New or existing renderer.
	 */
	private JOGLRenderer getOrCreateRenderer( GL gl, boolean alwaysInit )
	{
		JOGLRenderer renderer = this.renderer;
		if ( renderer == null )
		{
			TextureCache textureCache = joglEngine.getTextureCache();
			renderer = new JOGLRenderer( gl, configuration, textureCache, this );
			renderer.init();
			this.renderer = renderer;
		}
		else if ( alwaysInit )
		{
			renderer.init();
		}

		return renderer;
	}

	/**
	 * Diposes the view when its parent window is closed.
	 */
	private class DisposeListener
	extends WindowAdapter
	implements HierarchyListener
	{
		/**
		 * Root component.
		 */
		private @Nullable Component root = null;

		@Override
		public void hierarchyChanged( HierarchyEvent e )
		{
			if ( ( e.getChangeFlags() & (long)HierarchyEvent.PARENT_CHANGED ) == (long)HierarchyEvent.PARENT_CHANGED )
			{
				Component root = SwingUtilities.getRoot( e.getChanged() );
				Component oldRoot = this.root;
				if ( oldRoot != root )
				{
					if ( oldRoot instanceof Window )
					{
						( (Window)oldRoot ).removeWindowListener( this );
					}

					if ( root instanceof Window )
					{
						( (Window)root ).addWindowListener( this );
					}

					this.root = root;
				}
			}
		}

		@Override
		public void windowClosed( WindowEvent e )
		{
			dispose();
		}
	}

	/**
	 * Chooses the optimal set of GL capabilities. Always chooses the recommended
	 * choice at the moment.
	 */
	private static class CapabilitiesChooser
	extends DefaultGLCapabilitiesChooser
	{
		@Override
		public int chooseCapabilities( CapabilitiesImmutable desired, List<? extends CapabilitiesImmutable> available, int windowSystemRecommendedChoice )
		{
/*
			System.out.println( " - desired = " + desired );
			System.out.println( " - available" );
			for ( final GLCapabilities availableCapabilities : available )
			{
				System.out.println( "    - " + availableCapabilities );
			}
			System.out.println( " - windowSystemRecommendedChoice = " + windowSystemRecommendedChoice );
*/
			return super.chooseCapabilities( desired, available, windowSystemRecommendedChoice );
		}
	}

	/**
	 * Displays render statistics.
	 *
	 * @see JOGLRenderer.RenderStatistics
	 */
	private class RenderStatisticsOverlay
	implements ViewOverlay
	{
		@Override
		public void addView( View3D view )
		{
		}

		@Override
		public void removeView( View3D view )
		{
		}

		@Override
		public void paintOverlay( View3D view, Graphics2D g )
		{
			JOGLRenderer renderer = JOGLView.this.renderer;
			if ( renderer != null )
			{
				JOGLRenderer.RenderStatistics statistics = renderer.getStatistics();
				if ( statistics != null )
				{
					Font font = g.getFont();
					g.setFont( font.deriveFont( 10.0f ) );
					g.setColor( new Color( 0xa0ffffff, true ) );
					g.fillRect( 0, 0, 150, 50 );
					g.setColor( Color.BLACK );
					g.drawString( "FPS: " + statistics.getFPS(), 5, 15 );
					g.drawString( "Primitives: " + statistics.getPrimitiveCount(), 5, 30 );
					g.drawString( "Objects: " + statistics.getObjectCount() + " (" + statistics.getUniqueObjectCount() + " unique)", 5, 45 );
				}
			}
		}
	}
}
