/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2026 Peter S. Heijnen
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

import org.jspecify.annotations.*;
import java.awt.*;
import java.awt.image.*;
import java.util.*;
import javax.swing.*;

import ab.j3d.awt.view.*;
import ab.j3d.model.*;
import ab.j3d.view.*;
import com.jogamp.opengl.*;
import com.jogamp.opengl.fixedfunc.*;
import com.jogamp.opengl.glu.*;
import com.jogamp.opengl.util.awt.*;

/**
 * Off-screen JOGL view.
 *
 * @author Gerrit Meinders
 */
public class JOGLOffscreenView
	extends OffscreenView3D
{
	/**
	 * Engine that created this view.
	 */
	private final JOGLEngine joglEngine;

	/**
	 * Off-screen rendering target.
	 */
	private final GLOffscreenAutoDrawable drawable;

	/**
	 * Specifies which OpenGL capabilities should be used, if available.
	 */
	private final JOGLConfiguration configuration;

	/**
	 * Provides information about OpenGL capabilities.
	 */
	private @Nullable JOGLCapabilities capabilities = null;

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
	 * JOGL renderer.
	 */
	private @Nullable JOGLRenderer renderer;

	/**
	 * Graphics context for painting 2D graphics to the GL.
	 */
	private @Nullable JOGLGraphics2D graphics2D;

	/**
	 * Prevents the view from being disposed multiple times.
	 */
	private boolean disposed = false;

	/**
	 * Copies the framebuffer to an AWT buffered image.
	 */
	private @Nullable AWTGLReadBufferUtil framebufferReader = null;

	/**
	 * Construct new view with an alpha channel.
	 *
	 * @param joglEngine Engine that created this view.
	 * @param scene      Scene to view.
	 */
	public JOGLOffscreenView( JOGLEngine joglEngine, Scene scene )
	{
		this( joglEngine, scene, true );
	}

	/**
	 * Construct new view.
	 *
	 * @param joglEngine Engine that created this view.
	 * @param scene      Scene to view.
	 * @param alpha      {@code true} to include an alpha channel.
	 */
	public JOGLOffscreenView( JOGLEngine joglEngine, Scene scene, boolean alpha )
	{
		super( scene );

		GLProfile profile = GLProfile.get( GLProfile.GL2 );
		if ( !Threading.isOpenGLThread() )
		{
			throw new IllegalStateException( "Must be called from OpenGL thread" );
		}

		this.joglEngine = joglEngine;
		frontClipDistance = 0.1 / scene.getUnit();
		backClipDistance = 100.0 / scene.getUnit();
		renderer = null;
		graphics2D = null;

		/* Use heavyweight popups, since we use a heavyweight canvas */
		JPopupMenu.setDefaultLightWeightPopupEnabled( false );

		var capabilities = new GLCapabilities( profile );
		capabilities.setRedBits( 8 );
		capabilities.setGreenBits( 8 );
		capabilities.setBlueBits( 8 );
		capabilities.setAlphaBits( alpha ? 8 : 0 );
		capabilities.setDepthBits( 24 );
		capabilities.setHardwareAccelerated( true );
		capabilities.setOnscreen( false );
		capabilities.setDoubleBuffered( false );
		capabilities.setBackgroundOpaque( !alpha );

		GLDrawableFactory drawableFactory = GLDrawableFactory.getFactory( profile );
		GLOffscreenAutoDrawable drawable = drawableFactory.createOffscreenAutoDrawable( null, capabilities, null, 640, 480 );
		drawable.setContext( drawable.createContext( null ), true );
		this.drawable = drawable;

		JOGLConfiguration configuration = joglEngine.getConfiguration();
		this.configuration = configuration;
//		if ( configuration.isFSAAEnabled() )
//		{
//			capabilities.setSampleBuffers( true );
//			/* set multisampling to 4, most graphic cards support this, if they don't support multisampling it will silently fail */
//			capabilities.setNumSamples( 4 );
//		}

		var controlInput = new ViewControlInput( this );
		this.controlInput = controlInput;

		var defaultViewControl = new DefaultViewControl();
		controlInput.addControlInputListener( defaultViewControl );
		addOverlay( defaultViewControl );

		GLContext context = drawable.getContext();
		if ( context.makeCurrent() == GLContext.CONTEXT_NOT_CURRENT )
		{
			throw new GLException( "Failed to make offscreen context current." );
		}
		try
		{
			init( drawable );
		}
		finally
		{
			context.release();
		}
	}

	@Override
	public BufferedImage renderImage( int width, int height )
	{
		BufferedImage[] result = new BufferedImage[ 1 ];

		Threading.invokeOnOpenGLThread( true, new Runnable()
		{
			@Override
			public void run()
			{
				if ( ( drawable.getSurfaceWidth() != width ) || ( drawable.getSurfaceHeight() != height ) )
				{
					drawable.setSurfaceSize( width, height );
				}

				GLContext context = drawable.getContext();
				if ( context.makeCurrent() == GLContext.CONTEXT_NOT_CURRENT )
				{
					throw new GLException( "Failed to make offscreen context current." );
				}

				try
				{
					GL gl = context.getGL();
					gl.glViewport( 0, 0, drawable.getSurfaceWidth(), drawable.getSurfaceHeight() );
					display( drawable );

					AWTGLReadBufferUtil readBufferUtil = getFramebufferReader();
					result[ 0 ] = readBufferUtil.readPixelsToBufferedImage( gl, true );
				}
				finally
				{
					context.release();
				}
			}
		} );

		return result[ 0 ];
	}

	/**
	 * Returns an instance of {@link AWTGLReadBufferUtil} to copy the contents
	 * of the framebuffer to a buffered image.
	 *
	 * @return Created or re-used instance.
	 */
	private AWTGLReadBufferUtil getFramebufferReader()
	{
		AWTGLReadBufferUtil result = framebufferReader;
		if ( result == null )
		{
			GLCapabilitiesImmutable chosenGLCapabilities = drawable.getChosenGLCapabilities();
			result = new AWTGLReadBufferUtil( drawable.getGLProfile(), !chosenGLCapabilities.isBackgroundOpaque() );
			framebufferReader = result;
		}
		return result;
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
				Threading.invokeOnOpenGLThread( true, new Runnable()
				{
					@Override
					public void run()
					{
						disposeContext();
						drawable.destroy();
					}
				} );

				super.dispose();
			}
			catch ( Exception e )
			{
				e.printStackTrace();
			}

			framebufferReader = null;
		}
	}

	/**
	 * Disposes the GL context and associated resources. Either to dispose the view
	 * completely or to switch to another GL context (e.g. another screen).
	 */
	private void disposeContext()
	{
		GLContext context = drawable.getContext();
		if ( context != null )
		{
			try
			{
				if ( context.makeCurrent() == GLContext.CONTEXT_NOT_CURRENT )
				{
					throw new GLException( "Failed to make offscreen context current before disposal." );
				}

				if ( renderer != null )
				{
					renderer.dispose();
					renderer = null;
				}

				context.release();
			}
			finally
			{
				context.destroy();
			}
		}

		capabilities = null;

		JOGLGraphics2D graphics2D = this.graphics2D;
		if ( graphics2D != null )
		{
			graphics2D.dispose();
			this.graphics2D = null;
		}
	}

	@Override
	public @Nullable Component getComponent()
	{
		return null;
	}

	@Override
	public void update()
	{
	}

	@Override
	public Projector getProjector()
	{
		GLDrawable viewComponent = drawable;
		int imageWidth = viewComponent.getSurfaceWidth();
		int imageHeight = viewComponent.getSurfaceHeight();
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

	@Override
	public void setSize( int width, int height )
	{
		drawable.setSurfaceSize( width, height );
	}

	@Override
	protected int getWidth()
	{
		return drawable.getSurfaceWidth();
	}

	@Override
	protected int getHeight()
	{
		return drawable.getSurfaceHeight();
	}

	/**
	 * Initialize GL context.
	 *
	 * @param glAutoDrawable Target for performing OpenGL rendering.
	 */
	private void init( GLAutoDrawable glAutoDrawable )
	{
		capabilities = new JOGLCapabilities( drawable.getContext() );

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

	/**
	 * Renders a frame.
	 *
	 * @param glAutoDrawable Target for performing OpenGL rendering.
	 */
	private void display( GLAutoDrawable glAutoDrawable )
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
		GL gl = GLContext.getCurrentGL();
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
			textureCache.setAsynchronous( false );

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

	@Override
	public void setTextureLibrary( TextureLibrary textureLibrary )
	{
		joglEngine.getTextureCache().setTextureLibrary( textureLibrary );
	}
}
