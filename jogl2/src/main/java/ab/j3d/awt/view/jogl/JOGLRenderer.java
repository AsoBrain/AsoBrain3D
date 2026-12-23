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

import java.io.*;
import java.util.*;
import java.util.logging.*;

import ab.j3d.*;
import ab.j3d.appearance.*;
import ab.j3d.geom.*;
import ab.j3d.model.*;
import ab.j3d.view.*;
import com.jogamp.opengl.*;
import com.jogamp.opengl.fixedfunc.*;
import com.jogamp.opengl.util.gl2.*;
import com.jogamp.opengl.util.texture.*;
import org.jetbrains.annotations.*;

/**
 * Renderer implemented using JOGL.
 *
 * @author Peter S. Heijnen
 * @author G. Meinders
 */
public class JOGLRenderer
{
	/**
	 * Log used for messages related to this class.
	 */
	private static final Logger LOG = Logger.getLogger( JOGLRenderer.class.getName() );

	/**
	 * If enabled, objects are drawn with lines for face and vertex normals.
	 */
	private static final boolean DRAW_NORMALS = false;

	/**
	 * Texture unit used for color maps.
	 */
	static final int TEXTURE_UNIT_COLOR = GL.GL_TEXTURE0;

	/**
	 * Texture unit used for bump maps.
	 */
	static final int TEXTURE_UNIT_BUMP = GL.GL_TEXTURE1;

	/**
	 * Texture unit used for environment maps (reflections).
	 */
	static final int TEXTURE_UNIT_ENVIRONMENT = GL.GL_TEXTURE2;

	/**
	 * Texture unit used for shadow mapping.
	 */
	static final int TEXTURE_UNIT_SHADOW = GL.GL_TEXTURE3;

	/**
	 * OpenGL pipeline.
	 */
	private final GL gl;

	/**
	 * Encapsulates complex and/or cacheable OpenGL state changes.
	 */
	private GLStateHelper state;

	/**
	 * Texture cache.
	 */
	private final TextureCache textureCache;

	/**
	 * Scene to view transformation.
	 */
	private Matrix3D sceneToView;

	/**
	 * View to scene transformation.
	 */
	private Matrix3D viewToScene;

	/**
	 * Scene to view transformation, excluding any translation components. This
	 * transformation is used for the sky box.
	 */
	private Matrix3D sceneToViewRotation;

	/**
	 * View to scene transformation, excluding any translation components. This
	 * transformation is used for environment mapping.
	 */
	private Matrix3D viewToSceneRotation;

	/**
	 * Manages shader programs.
	 */
	private ShaderManager shaderManager;

	/**
	 * Specifies which objects should be rendered during the current rendering pass
	 * when performing multi-pass rendering.
	 */
	private MultiPassRenderMode renderMode = MultiPassRenderMode.ALL;

	/**
	 * Rendering configuration to be used.
	 */
	private final JOGLConfiguration configuration;

	/**
	 * Available rendering capabilities.
	 */
	private JOGLCapabilities capabilities = null;

	/**
	 * Size of the shadow map texture (both width and height), in pixels.
	 */
	private final int shadowSize = 512;

	/**
	 * Set to {@code true} while a shadow map is being rendered.
	 */
	private boolean shadowPass;

	/**
	 * Framebuffer for multi-pass rendering.
	 */
	private final ColorDepthFramebuffer accumulationBuffer1 = new ColorDepthFramebuffer();

	/**
	 * Additional framebuffer for multi-pass rendering on MacOS.
	 */
	private final ColorDepthFramebuffer accumulationBuffer2 = new ColorDepthFramebuffer();

	/**
	 * Whether color should be rendered for shadow maps, instead of only depth.
	 * (Useful for debugging only.)
	 */
	private static final boolean DEBUG_RENDER_SHADOW_MAP = false;

	/**
	 * Shadow map instance, reused to render all shadow maps.
	 */
	private ShadowMap shadowMap;

	/**
	 * Indicates whether the first lighting pass is currently being rendered.
	 * Always {@code true} when using single-pass lighting.
	 */
	private boolean renderUnlit = false;

	/**
	 * Manages geometry for objects in the scene.
	 */
	private GeometryObjectManager geometryObjectManager;

	/**
	 * Projector to be used for view frustum culling.
	 */
	private View3D view;

	/**
	 * Specifies which objects should be rendered during the current rendering pass
	 * when performing multi-pass rendering.
	 */
	private enum MultiPassRenderMode
	{
		/**
		 * Render all faces.
		 */
		ALL,

		/**
		 * Render only opaque faces.
		 */
		OPAQUE_ONLY,

		/**
		 * Render only transparent faces.
		 */
		TRANSPARENT_ONLY
	}

	/**
	 * Flag used during multi-pass rendering to disable reflections in all but the
	 * first rendering pass.
	 */
	private boolean multiPassReflectionsDisabled;

	/**
	 * Keeps track of various statistics about the rendering process.
	 */
	@Nullable
	private RenderStatistics statistics;

	/**
	 * Environment map for {@link #renderEnvironment()}.
	 */
	private CubeMap environmentMap = null;

	/**
	 * Construct new JOGL renderer.
	 *
	 * @param gl            GL pipeline.
	 * @param configuration Specifies which OpenGL capabilities should be used, if
	 *                      available.
	 * @param textureCache  Map containing {@link Texture}s used in the scene.
	 * @param view          View to be rendered.
	 */
	public JOGLRenderer( GL gl, JOGLConfiguration configuration, TextureCache textureCache, View3D view )
	{
		this.gl = gl;
		state = null;

		this.textureCache = textureCache;
		this.configuration = configuration;
		this.view = view;

		shaderManager = null;

		sceneToView = Matrix3D.IDENTITY;
		viewToScene = Matrix3D.IDENTITY;
		sceneToViewRotation = Matrix3D.IDENTITY;
		viewToSceneRotation = Matrix3D.IDENTITY;

		shadowMap = null;
		shadowPass = false;

		statistics = null;

		var geometryObjectFactory = new GeometryObjectFactory();
		if ( !configuration.isVertexBufferObjectsEnabled() )
		{
			geometryObjectFactory.setImplementation( GeometryObjectFactory.Implementation.IMMEDIATE_MODE );
		}

		geometryObjectManager = new GeometryObjectManager( geometryObjectFactory );
	}

	/**
	 * Creates the OpenGL state helper for the renderer.
	 *
	 * @param gl OpenGL interface.
	 *
	 * @return Create helper.
	 */
	private static GLStateHelper createGLStateHelper( GL gl )
	{
		return new CachingGLStateHelper( gl );
	}

	/**
	 * Initialize GL context.
	 */
	public void init()
	{
		GLStateHelper state = createGLStateHelper( gl );
		this.state = state;

		/* Enable depth buffering. */
		state.setEnabled( GL.GL_DEPTH_TEST, true );
		gl.glDepthMask( true );
		gl.glDepthFunc( GL.GL_LEQUAL );

		/* Enable polygon offsets. */
		state.setEnabled( GL.GL_POLYGON_OFFSET_FILL, true );
		state.setEnabled( GL2GL3.GL_POLYGON_OFFSET_LINE, true );
		state.setEnabled( GL2GL3.GL_POLYGON_OFFSET_POINT, true );

		/* Normalize lighting normals after scaling */
		state.setEnabled( GLLightingFunc.GL_NORMALIZE, true );

		textureCache.init();

		var capabilities = new JOGLCapabilities( GLContext.getCurrent() );
		capabilities.logSummary( LOG, Level.FINE );
		this.capabilities = capabilities;

		ShaderManager shaderManager;
		{
			ShaderImplementation shaderImplementation = null;

			if ( configuration.isPerPixelLightingEnabled() ||
			     configuration.isShadowEnabled() )
			{
				if ( capabilities.isShaderSupported() )
				{
					shaderImplementation = new CoreShaderImplementation();
				}
				else if ( capabilities.isShaderSupportedARB() )
				{
					shaderImplementation = new ARBShaderImplementation();
				}
			}

			shaderManager = new ShaderManager( shaderImplementation );
		}

		if ( shaderManager.isShaderSupportAvailable() )
		{
			try
			{
				shaderManager.init();
			}
			catch ( IOException e )
			{
				e.printStackTrace();
				shaderManager.disableShaders();
			}
			catch ( GLException e )
			{
				e.printStackTrace();
				shaderManager.disableShaders();
			}
		}

		this.shaderManager = shaderManager;

		GL2 gl2 = gl.getGL2();

		/* Set Light Model to two sided lighting. */
		gl2.glLightModeli( GL2.GL_LIGHT_MODEL_TWO_SIDE, GL.GL_TRUE );

		/* Set local view point */
		gl2.glLightModeli( GL2.GL_LIGHT_MODEL_LOCAL_VIEWER, GL.GL_TRUE );

		/* Apply specular highlight after texturing (otherwise, this would be done before texturing, so we won't see it). */
		if ( gl.isExtensionAvailable( "GL_VERSION_1_2" ) )
		{
			gl2.glLightModeli( GL2.GL_LIGHT_MODEL_COLOR_CONTROL, GL2.GL_SEPARATE_SPECULAR_COLOR );
		}

		ShadowMap shadowMap = this.shadowMap;
		if ( shadowMap != null )
		{
			shadowMap.init( gl );
		}
	}

	/**
	 * Returns the shader manager.
	 *
	 * @return Shader manager.
	 */
	public ShaderManager getShaderManager()
	{
		return shaderManager;
	}

	/**
	 * Returns statistics about the rendering process. Statistics are only kept
	 * once this method has been called.
	 *
	 * @return Rendering statistics.
	 */
	@Nullable
	public RenderStatistics getStatistics()
	{
		RenderStatistics result = statistics;
		if ( result == null )
		{
			result = new RenderStatistics();
			statistics = result;
		}

		return result;
	}

	/**
	 * Returns whether reflections are requested and the required OpenGL
	 * capabilities are supported.
	 *
	 * @return {@code true} if reflections are enabled.
	 */
	private boolean isReflectionsEnabled()
	{
		return !multiPassReflectionsDisabled &&
		       configuration.isReflectionMapsEnabled() &&
		       capabilities.isCubeMapSupported() &&
		       capabilities.getMaxTextureUnits() >= 3;
	}

	/**
	 * Returns whether multi-pass lighting is supported and enabled.
	 *
	 * @return {@code true} if multi-pass lighting is enabled.
	 */
	private boolean isMultiPassLightingEnabled()
	{
		return shaderManager.isShaderSupportAvailable() &&
		       configuration.isShadowEnabled() &&
		       capabilities.isNonPowerOfTwoSupported() &&
		       capabilities.isTextureRectangleSupported();
	}

	/**
	 * Returns whether any light in the given scene is casting shadows.
	 *
	 * @param scene Scene to be checked.
	 *
	 * @return {@code true} if there is at least one shadow casting light.
	 */
	public static boolean isAnyLightCastingShadows( Scene scene )
	{
		return !scene.walk( SHADOW_CASTING_LIGHT_VISITOR );
	}

	/**
	 * This visitor is used by {@link #isAnyLightCastingShadows} to detect lights
	 * that cast a shadow. It aborts if such a light is encountered.
	 */
	private static final Node3DVisitor SHADOW_CASTING_LIGHT_VISITOR = new Node3DVisitor()
	{
		@Override
		public boolean visitNode( @NotNull Node3DPath path )
		{
			Node3D node = path.getNode();
			return !( ( node instanceof Light3D ) && ( (Light3D)node ).isCastingShadows() );
		}
	};

	/**
	 * Sets the scene to view transformation. The inverse of this transformation is
	 * used for environment mapping, i.e. to make the environment stationary with
	 * respect the the world instead of the camera.
	 *
	 * @param sceneToView Scene to view transformation.
	 */
	public void setSceneToViewTransform( Matrix3D sceneToView )
	{
		Matrix3D viewToScene = sceneToView.inverse();

		this.sceneToView = sceneToView;
		this.viewToScene = viewToScene;

		sceneToViewRotation = sceneToView.setTranslation( 0.0, 0.0, 0.0 );
		viewToSceneRotation = viewToScene.setTranslation( 0.0, 0.0, 0.0 );
	}

	/**
	 * Releases any resources used by the renderer.
	 */
	public void dispose()
	{
		if ( shaderManager != null )
		{
			shaderManager.dispose();
			shaderManager = null;
		}

		if (geometryObjectManager != null )
		{
			geometryObjectManager.dispose();
			geometryObjectManager = null;
		}

		accumulationBuffer1.delete();
		accumulationBuffer2.delete();

		if ( shadowMap != null )
		{
			shadowMap.delete();
			shadowMap = null;
		}
	}

	/**
	 * Render a scene.
	 *
	 * @param scene        Scene to be rendered.
	 * @param styleFilters Style filters to apply.
	 * @param sceneStyle   Render style to use as base for scene.
	 * @param background   Background to be rendered.
	 * @param grid         Grid to be rendered (when enabled).
	 */
	public void renderScene( Scene scene, Collection<RenderStyleFilter> styleFilters, RenderStyle sceneStyle, Background background, Grid grid )
	{
		RenderStatistics statistics = this.statistics;

		state = createGLStateHelper( gl );

		boolean hasLights = !scene.walk( new Node3DVisitor()
		{
			@Override
			public boolean visitNode( @NotNull Node3DPath path )
			{
				return !( path.getNode() instanceof Light3D );
			}
		} );

		if ( hasLights && isMultiPassLightingEnabled() )
		{
			renderSceneMultiPass( scene, styleFilters, sceneStyle, background, grid );
		}
		else
		{
			renderSceneSinglePass( scene, styleFilters, sceneStyle, background, grid );
		}

		if ( statistics != null )
		{
			statistics.frameRendered();
		}

		geometryObjectManager.frameRendered();
	}

	/**
	 * Render a scene, with lights rendered in multiple passes.
	 *
	 * @param scene        Scene to be rendered.
	 * @param styleFilters Style filters to apply.
	 * @param sceneStyle   Render style to use as base for scene.
	 * @param background   Background to be rendered.
	 * @param grid         Grid to be rendered (when enabled).
	 */
	private void renderSceneMultiPass( Scene scene, Collection<RenderStyleFilter> styleFilters, RenderStyle sceneStyle, Background background, Grid grid )
	{
		GLStateHelper state = this.state;

		GL2 gl2 = gl.getGL2();

		/*
		 * Set texture matrices to identity matrix (this should already be the
		 * case by default, but some OpenGL drivers seem to think otherwise).
		 */
		ShaderManager shaderManager = this.shaderManager;
		if ( shaderManager.isShaderSupportAvailable() || isReflectionsEnabled() )
		{
			gl2.glMatrixMode( GL.GL_TEXTURE );
			for ( int i = 2; i >= 0; i-- )
			{
				gl.glActiveTexture( GL.GL_TEXTURE0 + i );
				gl2.glLoadIdentity();
			}
			gl2.glMatrixMode( GLMatrixFunc.GL_MODELVIEW );
		}

		/*
		 * Create or update accumulation texture.
		 */
		int[] viewport = new int[ 4 ];
		gl.glGetIntegerv( GL.GL_VIEWPORT, viewport, 0 );
		int width = viewport[ 2 ];
		int height = viewport[ 3 ];

		accumulationBuffer1.update( width, height );

		// MacOS compatibility: render using two FBOs instead of the default back buffer and one FBO.
		Framebuffer.unbind();
		boolean framebufferCompatibility = JOGLTools.getInteger( gl, GL.GL_FRAMEBUFFER_BINDING ) != 0;
		if ( framebufferCompatibility )
		{
			accumulationBuffer2.update( width, height );
		}

		/*
		 * Render scene per light.
		 */
		var lightCollector = new Node3DCollector( Light3D.class );
		scene.walk( lightCollector );
		List<Node3DPath> lightPaths = lightCollector.getCollectedNodes();
		if ( lightPaths.isEmpty() )
		{
			throw new IllegalStateException( "Can't render multi-pass: there are no lights." );
		}

		shaderManager.setMultiPassLightingEnabled( true );

		for ( int i = 0; i < lightPaths.size(); i++ )
		{
			boolean firstPass = i == 0;
			boolean lastPass = i == lightPaths.size() - 1;

			renderUnlit = firstPass;

			Node3DPath path = lightPaths.get( i );
			Light3D light = (Light3D)path.getNode();
			Matrix3D lightTransform = path.getTransform();
			boolean castingShadows = shaderManager.isShaderSupportAvailable() && configuration.isShadowEnabled() && light.isCastingShadows();

			/*
			 * Shadow mapping pass (optional).
			 */
			ShadowMap shadowMap = null;
			if ( castingShadows )
			{
				shadowMap = this.shadowMap;
				if ( shadowMap == null )
				{
					shadowMap = new ShadowMap( shadowSize, DEBUG_RENDER_SHADOW_MAP );
					shadowMap.init( gl );
					this.shadowMap = shadowMap;
				}

				shadowMap.setLight( light, lightTransform );
				shadowMap.begin( gl, scene );

				// Render to depth texture.
				shadowPass = true;
				renderContentNodes( scene.getContentNodes(), styleFilters, sceneStyle );
				shadowPass = false;

				shadowMap.end( gl );
			}

			/*
			 * Render from camera.
			 */

			if ( framebufferCompatibility )
			{
				if ( lastPass )
				{
					Framebuffer.unbind();
				}
				else
				{
					( i % 2 == 0 ? accumulationBuffer1 : accumulationBuffer2 ).bind();
				}
			}
			else
			{
				Framebuffer.unbind();
			}

			if ( castingShadows )
			{
				// Bind shadow map.
				gl.glActiveTexture( TEXTURE_UNIT_SHADOW );
				gl.glBindTexture( GL.GL_TEXTURE_2D, shadowMap.getDepthTexture() );
				gl2.glMatrixMode( GL.GL_TEXTURE );
				shadowMap.loadProjectionMatrix( gl );
				JOGLTools.glMultMatrixd( gl, viewToScene );
				gl2.glMatrixMode( GLMatrixFunc.GL_MODELVIEW );
				gl.glActiveTexture( GL.GL_TEXTURE0 );
			}

			/*
			 * Render background during first pass. Use a black background for
			 * the remaining passes, needed for additive blending.
			 */
			if ( firstPass )
			{
				state.setEnabled( GLLightingFunc.GL_LIGHTING, false );
				renderBackground( background );
				state.setEnabled( GLLightingFunc.GL_LIGHTING, true );
				gl2.glLightModelfv( GL2ES1.GL_LIGHT_MODEL_AMBIENT, new float[] { scene.getAmbientRed(), scene.getAmbientGreen(), scene.getAmbientBlue(), 1.0f }, 0 );
			}
			else
			{
				multiPassReflectionsDisabled = true;
				gl.glClearColor( 0.0f, 0.0f, 0.0f, 0.0f );
				gl.glClearDepth( 1.0 );
				gl.glClear( GL.GL_DEPTH_BUFFER_BIT | GL.GL_COLOR_BUFFER_BIT );
				gl2.glLightModelfv( GL2ES1.GL_LIGHT_MODEL_AMBIENT, new float[] { 0.0f, 0.0f, 0.0f, 1.0f }, 0 );
			}

			/*
			 * Render from the camera.
			 */
			gl2.glMatrixMode( GLMatrixFunc.GL_MODELVIEW );
			gl2.glLoadIdentity();
			JOGLTools.glMultMatrixd( gl, sceneToView );

			/*
			 * Render scene content with only the current light enabled.
			 */
			renderLight( GLLightingFunc.GL_LIGHT0, light, lightTransform );
			shaderManager.setShadowsEnabled( castingShadows );
			renderContentNodes( scene.getContentNodes(), styleFilters, sceneStyle );

			/*
			 * Add previous rendering passes.
			 */
			if ( !firstPass )
			{
				TextureObject previousPass = framebufferCompatibility ? ( ( i - 1 ) % 2 == 0 ? accumulationBuffer1.getColorTexture() : accumulationBuffer2.getColorTexture() ) : accumulationBuffer1.getColorTexture();
				if ( previousPass != null )
				{
					state.setEnabled( GLLightingFunc.GL_LIGHTING, false );
					state.setBlendFunc( GL.GL_ONE, GL.GL_ONE );
					state.setEnabled( GL.GL_BLEND, true );
					JOGLTools.renderToScreen( gl, previousPass.getTexture(), -1.0f, -1.0f, 1.0f, 1.0f );
					state.setEnabled( GL.GL_BLEND, false );
					state.setBlendFunc( GL.GL_SRC_ALPHA, GL.GL_ONE_MINUS_SRC_ALPHA );
					state.setEnabled( GLLightingFunc.GL_LIGHTING, true );
				}
			}

			/*
			 * Render grid in final passes, such that it will properly occlude
			 * the objects behind it.
			 */
			if ( lastPass )
			{
				if ( grid.isEnabled() )
				{
					renderGrid( grid );
				}
			}

			/*
			 * DEBUG: Render shadow map color/depth texture to screen.
			 */
			if ( ( shadowMap != null ) && DEBUG_RENDER_SHADOW_MAP )
			{
				gl.glBindTexture( GL.GL_TEXTURE_2D, shadowMap.getDepthTexture() );
				gl.glTexParameteri( GL.GL_TEXTURE_2D, GL2ES2.GL_TEXTURE_COMPARE_MODE, GL.GL_NONE );
				JOGLTools.renderToScreen( gl, shadowMap.getDepthTexture(), -1.0f, -1.0f, -0.5f, -0.5f );
				gl.glBindTexture( GL.GL_TEXTURE_2D, shadowMap.getDepthTexture() );
				gl.glTexParameteri( GL.GL_TEXTURE_2D, GL2ES2.GL_TEXTURE_COMPARE_MODE, GL2.GL_COMPARE_R_TO_TEXTURE );
				JOGLTools.renderToScreen( gl, shadowMap.getColorTexture(), 0.5f, -1.0f, 1.0f, -0.5f );
			}

			if ( !framebufferCompatibility )
			{
				accumulationBuffer1.getColorTexture().bind();
				gl.glCopyTexSubImage2D( GL.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height );
			}

			boolean debugAccumulationBuffers = false;
			if ( debugAccumulationBuffers && lastPass )
			{
				Framebuffer.unbind();
				state.setEnabled( GLLightingFunc.GL_LIGHTING, false );
				TextureObject colorTexture1 = accumulationBuffer1.getColorTexture();
				if ( colorTexture1 != null )
				{
					JOGLTools.renderToScreen( gl, colorTexture1.getTexture(), -0.9f, 0.1f, -0.1f, 0.9f );
				}
				TextureObject colorTexture2 = accumulationBuffer2.getColorTexture();
				if ( colorTexture2 != null )
				{
					JOGLTools.renderToScreen( gl, colorTexture2.getTexture(), 0.1f, 0.1f, 0.9f, 0.9f );
				}
				state.setEnabled( GLLightingFunc.GL_LIGHTING, true );
			}
		}

		multiPassReflectionsDisabled = false;
	}

	/**
	 * Render a scene, with lights rendered in multiple passes.
	 *
	 * @param scene        Scene to be rendered.
	 * @param styleFilters Style filters to apply.
	 * @param sceneStyle   Render style to use as base for scene.
	 * @param background   Background to be rendered.
	 * @param grid         Grid to be rendered (when enabled).
	 */
	private void renderSceneSinglePass( Scene scene, Collection<RenderStyleFilter> styleFilters, RenderStyle sceneStyle, Background background, Grid grid )
	{
		// TODO: Support single-pass shadow mapping.

		ShaderManager shaderManager = this.shaderManager;
		shaderManager.setShadowsEnabled( false );
		shaderManager.setMultiPassLightingEnabled( false );

		GL2 gl2 = gl.getGL2();
		renderUnlit = true;

		/*
		 * Set texture matrices to identity matrix (this should already be the
		 * case by default, but some OpenGL drivers seem to think otherwise).
		 */
		if ( shaderManager.isShaderSupportAvailable() || isReflectionsEnabled() )
		{
			gl2.glMatrixMode( GL.GL_TEXTURE );
			for ( int i = 2; i >= 0; i-- )
			{
				gl.glActiveTexture( GL.GL_TEXTURE0 + i );
				gl2.glLoadIdentity();
			}
			gl2.glMatrixMode( GLMatrixFunc.GL_MODELVIEW );
		}

		/*
		 * Render background.
		 */
		GLStateHelper state = this.state;
		state.setEnabled( GLLightingFunc.GL_LIGHTING, false );
		renderBackground( background );
		gl2.glLightModelfv( GL2ES1.GL_LIGHT_MODEL_AMBIENT, new float[] { scene.getAmbientRed(), scene.getAmbientGreen(), scene.getAmbientBlue(), 1.0f }, 0 );
		state.setEnabled( GLLightingFunc.GL_LIGHTING, true );

		/*
		 * Enable lights.
		 */
		scene.walk( new Node3DVisitor()
		{
			/**
			 * Current light number(0=first).
			 */
			int lightNumber = 0;

			/**
			 * Maximum supported number of lights (typically 8).
			 */
			final int maxlights = getMaxLights();

			@Override
			public boolean visitNode( @NotNull Node3DPath path )
			{
				boolean result;

				Node3D node = path.getNode();
				if ( node instanceof Light3D )
				{
					int lightNumber = this.lightNumber;
					renderLight( GLLightingFunc.GL_LIGHT0 + lightNumber, (Light3D)node, path.getTransform() );
					this.lightNumber = ++lightNumber;
					result = ( lightNumber < maxlights );
				}
				else
				{
					result = true;
				}

				return result;
			}
		} );

		/*
		 * Render from the camera.
		 */
		gl2.glMatrixMode( GLMatrixFunc.GL_MODELVIEW );
		gl2.glLoadIdentity();
		JOGLTools.glMultMatrixd( gl, sceneToView );
		renderContentNodes( scene.getContentNodes(), styleFilters, sceneStyle );

		/*
		 * Render grid.
		 */
		if ( grid.isEnabled() )
		{
			gl2.glMatrixMode( GLMatrixFunc.GL_MODELVIEW );
			renderGrid( grid );
		}
	}

	/**
	 * Renders the given background.
	 *
	 * @param background Background to be rendered.
	 */
	private void renderBackground( Background background )
	{
		GL2 gl2 = gl.getGL2();
		GLStateHelper state = this.state;

		/* Clear depth and color buffer. */
		Color4 backgroundColor = background.getColor();
		gl.glClearColor( backgroundColor.getRedFloat(), backgroundColor.getGreenFloat(), backgroundColor.getBlueFloat(), backgroundColor.getAlphaFloat() );
		gl.glClearDepth( 1.0 );
		gl.glClear( GL.GL_DEPTH_BUFFER_BIT | GL.GL_COLOR_BUFFER_BIT );

		List<Color4> gradient = background.getGradient();
		if ( !gradient.isEmpty() )
		{
			Color4 color0 = gradient.get( 0 % gradient.size() );
			Color4 color1 = gradient.get( 1 % gradient.size() );
			Color4 color2 = gradient.get( 2 % gradient.size() );
			Color4 color3 = gradient.get( 3 % gradient.size() );

			state.setEnabled( GL.GL_CULL_FACE, false );
			state.setEnabled( GL.GL_DEPTH_TEST, false );

			gl2.glMatrixMode( GLMatrixFunc.GL_PROJECTION );
			gl2.glPushMatrix();
			gl2.glLoadIdentity();

			gl2.glMatrixMode( GLMatrixFunc.GL_MODELVIEW );
			gl2.glPushMatrix();
			gl2.glLoadIdentity();

			gl2.glBegin( GL2.GL_QUADS );
			state.setColor( color0.getRedFloat(), color0.getGreenFloat(), color0.getBlueFloat(), color0.getAlphaFloat() );
			gl2.glVertex2d( -1.0, -1.0 );
			state.setColor( color1.getRedFloat(), color1.getGreenFloat(), color1.getBlueFloat(), color1.getAlphaFloat() );
			gl2.glVertex2d( 1.0, -1.0 );
			state.setColor( color2.getRedFloat(), color2.getGreenFloat(), color2.getBlueFloat(), color2.getAlphaFloat() );
			gl2.glVertex2d( 1.0, 1.0 );
			state.setColor( color3.getRedFloat(), color3.getGreenFloat(), color3.getBlueFloat(), color3.getAlphaFloat() );
			gl2.glVertex2d( -1.0, 1.0 );
			gl2.glEnd();

			gl2.glPopMatrix();
			gl2.glMatrixMode( GLMatrixFunc.GL_PROJECTION );
			gl2.glPopMatrix();
			gl2.glMatrixMode( GLMatrixFunc.GL_MODELVIEW );

			state.setEnabled( GL.GL_DEPTH_TEST, true );
			state.setEnabled( GL.GL_CULL_FACE, true );
		}

/*
		final TextureMap image = background.getImage();
		if ( image != null )
		{
			final Texture texture = _textureCache.getTexture( image );
			if ( texture != null )
			{
				state.setEnabled( GL.GL_CULL_FACE, false );
				state.setEnabled( GL.GL_DEPTH_TEST, false );

				texture.enable( gl );
				texture.bind( gl );

				gl2.glMatrixMode( GLMatrixFunc.GL_PROJECTION );
				gl2.glPushMatrix();
				gl2.glLoadIdentity();

				gl2.glMatrixMode( GLMatrixFunc.GL_MODELVIEW );
				gl2.glPushMatrix();
				gl2.glLoadIdentity();

				final int[] viewport = new int[ 4 ];
				gl.glGetIntegerv( GL.GL_VIEWPORT, viewport, 0 );
				final int width  = viewport[ 2 ];
				final int height = viewport[ 3 ];

				final float viewAspect = (float)width / (float)height;
				final float textureAspect = texture.getAspectRatio();
				gl2.glScalef( textureAspect, viewAspect, 1.0f );

				final double xo = background.getCenterX();
				final double yo = background.getCenterY();

				final double x1 = xo + -1.0;
				final double x2 = xo + 1.0;
				final double y1 = yo + -1.0;
				final double y2 = yo + 1.0;

				state.setColor( 1.0f, 1.0f, 1.0f, 1.0f );
				gl2.glBegin( GL2.GL_QUADS );
				gl2.glTexCoord2d( 0.0, 1.0 );
				gl2.glVertex2d( x1, y1 );
				gl2.glTexCoord2d( 1.0, 1.0 );
				gl2.glVertex2d( x2, y1 );
				gl2.glTexCoord2d( 1.0, 0.0 );
				gl2.glVertex2d( x2, y2 );
				gl2.glTexCoord2d( 0.0, 0.0 );
				gl2.glVertex2d( x1, y2 );
				gl2.glEnd();

				gl2.glPopMatrix();
				gl2.glMatrixMode( GLMatrixFunc.GL_PROJECTION );
				gl2.glPopMatrix();
				gl2.glMatrixMode( GLMatrixFunc.GL_MODELVIEW );

				texture.disable( gl );

				state.setEnabled( GL.GL_DEPTH_TEST, true );
				state.setEnabled( GL.GL_CULL_FACE, true );
			}
		}
*/

//		renderEnvironment();
	}

	/**
	 * Renders an environment surrounding the entire scene using a cube map. This
	 * is currently not used, but provided for future reference.
	 */
	private void renderEnvironment()
	{
		CubeMap environmentMap = this.environmentMap;
		if ( environmentMap == null )
		{
			environmentMap = new CubeMap( "maps/reflect-sky-bw" );
			this.environmentMap = environmentMap;
		}

		Texture cubeMapTexture = textureCache.getCubeMap( environmentMap );
		if ( cubeMapTexture != null )
		{
			GLStateHelper state = this.state;

			state.setEnabled( GL.GL_DEPTH_TEST, false );
			state.setEnabled( GL.GL_CULL_FACE, false );

			GL2 gl2 = gl.getGL2();

			gl2.glMatrixMode( GLMatrixFunc.GL_MODELVIEW );
			gl2.glPushMatrix();
			gl2.glLoadIdentity();
			JOGLTools.glMultMatrixd( gl, sceneToViewRotation );

			cubeMapTexture.bind( gl );
			cubeMapTexture.enable( gl );

			gl2.glTexGeni( GL2.GL_S, GL2.GL_TEXTURE_GEN_MODE, GL2.GL_OBJECT_LINEAR );
			gl2.glTexGeni( GL2.GL_T, GL2.GL_TEXTURE_GEN_MODE, GL2.GL_OBJECT_LINEAR );
			gl2.glTexGeni( GL2.GL_R, GL2.GL_TEXTURE_GEN_MODE, GL2.GL_OBJECT_LINEAR );
			gl2.glTexGenfv( GL2.GL_S, GL2.GL_OBJECT_PLANE, new float[] { 1.0f, 0.0f, 0.0f, 1.0f }, 0 );
			gl2.glTexGenfv( GL2.GL_T, GL2.GL_OBJECT_PLANE, new float[] { 0.0f, 1.0f, 0.0f, 1.0f }, 0 );
			gl2.glTexGenfv( GL2.GL_R, GL2.GL_OBJECT_PLANE, new float[] { 0.0f, 0.0f, 1.0f, 1.0f }, 0 );
			state.setEnabled( GL2.GL_TEXTURE_GEN_S, true );
			state.setEnabled( GL2.GL_TEXTURE_GEN_T, true );
			state.setEnabled( GL2.GL_TEXTURE_GEN_R, true );

			var glut = new GLUT();
			state.setColor( 1.0f, 1.0f, 1.0f, 1.0f );
			glut.glutSolidCube( 1000.0f );

			state.setEnabled( GL2.GL_TEXTURE_GEN_S, false );
			state.setEnabled( GL2.GL_TEXTURE_GEN_T, false );
			state.setEnabled( GL2.GL_TEXTURE_GEN_R, false );

			cubeMapTexture.disable( gl );

			gl2.glPopMatrix();

			state.setEnabled( GL.GL_CULL_FACE, true );
			state.setEnabled( GL.GL_DEPTH_TEST, true );
		}
	}

	/**
	 * Renders the given content nodes applying render styles as specified.
	 *
	 * @param nodes        Nodes to be rendered.
	 * @param styleFilters Render style filters to be applied.
	 * @param sceneStyle   Base render style for the entire scene.
	 */
	private void renderContentNodes( List<ContentNode> nodes, Collection<RenderStyleFilter> styleFilters, RenderStyle sceneStyle )
	{
		state.setEnabled( GL.GL_CULL_FACE, true );

		if ( shadowPass )
		{
			gl.glCullFace( GL.GL_FRONT );

			renderMode = MultiPassRenderMode.ALL;
			renderObjects( nodes, styleFilters, sceneStyle );
		}
		else
		{
			gl.glCullFace( GL.GL_BACK );

			shaderManager.enable();

			renderMode = MultiPassRenderMode.OPAQUE_ONLY;
			renderObjects( nodes, styleFilters, sceneStyle );

			renderMode = MultiPassRenderMode.TRANSPARENT_ONLY;
			renderObjects( nodes, styleFilters, sceneStyle );

			shaderManager.disable();
		}
	}

	/**
	 * Render objects in scene.
	 *
	 * @param nodes        Nodes in the scene.
	 * @param styleFilters Style filters to apply.
	 * @param sceneStyle   Render style to use as base for scene.
	 */
	private void renderObjects( List<ContentNode> nodes, Collection<RenderStyleFilter> styleFilters, RenderStyle sceneStyle )
	{
		boolean shadowPass = this.shadowPass;

		Map<StyledObject3D, List<Node3DPath>> objectPathsByGroup = new LinkedHashMap<StyledObject3D, List<Node3DPath>>();
		Map<JOGLNode3D, List<Node3DPath>> renderNodes = new LinkedHashMap<JOGLNode3D, List<Node3DPath>>();

		for ( ContentNode node : nodes )
		{
			if ( shadowPass && !node.isCastingShadows() )
			{
				continue;
			}

			RenderStyle nodeStyle = sceneStyle.applyFilters( styleFilters, node );

			Node3DTreeWalker treeWalker = new LevelOfDetailTreeWalker();
			treeWalker.walkNode( new Node3DVisitor()
			{
				@Override
				public boolean visitNode( @NotNull Node3DPath path )
				{
					Node3D node = path.getNode();
					if ( node instanceof Object3D )
					{
						Object3D object = (Object3D)node;

						View3D view = JOGLRenderer.this.view;
						boolean visibleByCamera = view.isVisible( path.getTransform(), object );

						if ( shadowPass || visibleByCamera )
						{
							RenderStyle objectStyle = nodeStyle.applyFilters( styleFilters, path );
							var key = new StyledObject3D( object, objectStyle );

							List<Node3DPath> paths = objectPathsByGroup.get( key );
							if ( paths == null )
							{
								paths = new ArrayList<Node3DPath>();
								objectPathsByGroup.put( key, paths );
							}

							paths.add( path );
						}
					}
					else if ( node instanceof JOGLNode3D )
					{
						JOGLNode3D renderNode = (JOGLNode3D)node;

						List<Node3DPath> paths = renderNodes.get( renderNode );
						if ( paths == null )
						{
							paths = new ArrayList<Node3DPath>();
							renderNodes.put( renderNode, paths );
						}

						paths.add( path );
					}
					return true;
				}
			}, node.getTransform(), node.getNode3D() );
		}

		for ( Map.Entry<StyledObject3D, List<Node3DPath>> objectGroupEntry : objectPathsByGroup.entrySet() )
		{
			StyledObject3D objectGroup = objectGroupEntry.getKey();
			List<Node3DPath> paths = objectGroupEntry.getValue();
			renderObject( objectGroup.getObject(), paths, objectGroup.getRenderStyle() );
		}

		GL2 gl2 = gl.getGL2();
		GLStateHelper state = this.state;
		ShaderManager shaderManager = this.shaderManager;

		for ( Map.Entry<JOGLNode3D, List<Node3DPath>> entry : renderNodes.entrySet() )
		{
			JOGLNode3D node = entry.getKey();
			List<Node3DPath> paths = entry.getValue();
			for ( Node3DPath path : paths )
			{
				Matrix3D object2world = path.getTransform();
				gl2.glPushMatrix();
				JOGLTools.glMultMatrixd( gl, object2world );
				node.render( gl, state, shaderManager );
				gl2.glPopMatrix();
			}
		}
	}

	/**
	 * Returns the maximum number of lights supported by the OpenGL implementation.
	 * At least (and most commonly) 8 lights are supported.
	 *
	 * @return Maximum number of lights.
	 */
	private int getMaxLights()
	{
		return JOGLTools.getInteger( gl, GL2ES1.GL_MAX_LIGHTS );
	}

	/**
	 * Renders the contents of the given texture to the viewport.
	 *
	 * @param texture Texture to be rendered.
	 */
	private void renderToViewport( Texture texture )
	{
		GL2 gl2 = gl.getGL2();

		texture.enable( gl );
		texture.bind( gl );
		toViewportSpace();

		TextureCoords textureCoords = texture.getImageTexCoords();

		float left = textureCoords.left();
		float bottom = textureCoords.bottom();
		float right = textureCoords.right();
		float top = textureCoords.top();

		state.setColor( 1.0f, 1.0f, 1.0f, 1.0f );
		gl2.glBegin( GL2.GL_QUADS );
		gl2.glMultiTexCoord2f( TEXTURE_UNIT_COLOR, left, bottom );
		gl2.glVertex2d( -1.0, -1.0 );
		gl2.glMultiTexCoord2f( TEXTURE_UNIT_COLOR, right, bottom );
		gl2.glVertex2d( 1.0, -1.0 );
		gl2.glMultiTexCoord2f( TEXTURE_UNIT_COLOR, right, top );
		gl2.glVertex2d( 1.0, 1.0 );
		gl2.glMultiTexCoord2f( TEXTURE_UNIT_COLOR, left, top );
		gl2.glVertex2d( -1.0, 1.0 );
		gl2.glEnd();

		fromViewportSpace();
		texture.disable( gl );
	}

	/**
	 * Changes the projection and model-view transforms to viewport coordinates,
	 * ranging from -1 to 1. The current transforms are preserved and can be
	 * restored using {@link #fromViewportSpace()}.
	 */
	private void toViewportSpace()
	{
		GL2 gl2 = gl.getGL2();
		gl2.glMatrixMode( GLMatrixFunc.GL_PROJECTION );
		gl2.glPushMatrix();
		gl2.glLoadIdentity();
		gl2.glMatrixMode( GLMatrixFunc.GL_MODELVIEW );
		gl2.glPushMatrix();
		gl2.glLoadIdentity();
	}

	/**
	 * Restores the projection and model-view transforms that were replaced by a
	 * previous call to {@link #toViewportSpace()}.
	 */
	private void fromViewportSpace()
	{
		GL2 gl2 = gl.getGL2();
		gl2.glMatrixMode( GLMatrixFunc.GL_MODELVIEW );
		gl2.glPopMatrix();
		gl2.glMatrixMode( GLMatrixFunc.GL_PROJECTION );
		gl2.glPopMatrix();
		gl2.glMatrixMode( GLMatrixFunc.GL_MODELVIEW );
	}

	/**
	 * Renders small previews of the given textures on the screen, for debugging
	 * purposes.
	 *
	 * @param textures Texture to be rendered.
	 * @param x        Horizontal position; <code>-1.0</code> for the left side of
	 *                 the screen, <code>1.0</code> for the right.
	 * @param blend    Whether the texture should be alpha-blended.
	 */
	private void displayTextures( Texture[] textures, double x, boolean blend )
	{
		GL2 gl2 = gl.getGL2();

		/*
		 * Render one of the buffers to a small rectangle on screen.
		 */
		toViewportSpace();

		gl2.glPushAttrib( GL2.GL_ALL_ATTRIB_BITS ); // Don't use state helper until after 'glPopAttrib'!
		gl.glDisable( GLLightingFunc.GL_LIGHTING );

		if ( blend )
		{
			gl.glEnable( GL.GL_BLEND );
			gl.glBlendFunc( GL.GL_SRC_ALPHA, GL.GL_ONE_MINUS_SRC_ALPHA );
		}
		else
		{
			gl.glDisable( GL.GL_BLEND );
		}

		for ( int i = 0; i < textures.length; i++ )
		{
			Texture texture = textures[ i ];

			gl.glActiveTexture( TEXTURE_UNIT_COLOR );
			texture.enable( gl );
			texture.bind( gl );

			double minX = x * 0.75 - 0.2;
			double maxX = minX + 0.4;
			double minY = -0.95 + 0.5 * (double)i;
			double maxY = minY + 0.4;

			TextureCoords textureCoords = texture.getImageTexCoords();

			float left = textureCoords.left();
			float bottom = textureCoords.bottom();
			float right = textureCoords.right();
			float top = textureCoords.top();

			gl2.glColor4f( 1.0f, 1.0f, 1.0f, 1.0f );
			gl2.glBegin( GL2.GL_QUADS );
			gl2.glMultiTexCoord2f( TEXTURE_UNIT_COLOR, left, bottom );
			gl2.glVertex2d( minX, minY );
			gl2.glMultiTexCoord2f( TEXTURE_UNIT_COLOR, right, bottom );
			gl2.glVertex2d( maxX, minY );
			gl2.glMultiTexCoord2f( TEXTURE_UNIT_COLOR, right, top );
			gl2.glVertex2d( maxX, maxY );
			gl2.glMultiTexCoord2f( TEXTURE_UNIT_COLOR, left, top );
			gl2.glVertex2d( minX, maxY );
			gl2.glEnd();
		}
		gl2.glPopAttrib();

		fromViewportSpace();
	}

	/**
	 * Renders the given light.
	 *
	 * @param lightNumber OpenGL identifier for the light.
	 * @param light       Light to be rendered.
	 * @param light2world Light to world transformation.
	 */
	private void renderLight( int lightNumber, Light3D light, Matrix3D light2world )
	{
		GL2 gl2 = gl.getGL2();

		gl2.glLightfv( lightNumber, GLLightingFunc.GL_AMBIENT, new float[] { 0.0f, 0.0f, 0.0f, 1.0f }, 0 );
		gl2.glLightfv( lightNumber, GLLightingFunc.GL_DIFFUSE, new float[] { light.getDiffuseRed(), light.getDiffuseGreen(), light.getDiffuseBlue(), 1.0f }, 0 );
		gl2.glLightfv( lightNumber, GLLightingFunc.GL_SPECULAR, new float[] { light.getSpecularRed(), light.getSpecularGreen(), light.getSpecularBlue(), 1.0f }, 0 );

		if ( light instanceof DirectionalLight3D )
		{
			DirectionalLight3D directional = (DirectionalLight3D)light;
			Vector3D direction = light2world.rotate( directional.getDirection() );
			gl2.glLightfv( lightNumber, GLLightingFunc.GL_POSITION, new float[] { -(float)direction.x, -(float)direction.y, -(float)direction.z, 0.0f }, 0 );
			gl2.glLightf( lightNumber, GLLightingFunc.GL_CONSTANT_ATTENUATION, 1.0f );
			gl2.glLightf( lightNumber, GLLightingFunc.GL_LINEAR_ATTENUATION, 0.0f );
			gl2.glLightf( lightNumber, GLLightingFunc.GL_QUADRATIC_ATTENUATION, 0.0f );
		}
		else
		{
			gl2.glLightfv( lightNumber, GLLightingFunc.GL_POSITION, new float[] { (float)light2world.xo, (float)light2world.yo, (float)light2world.zo, 1.0f }, 0 );
			gl2.glLightf( lightNumber, GLLightingFunc.GL_CONSTANT_ATTENUATION, light.getConstantAttenuation() );
			gl2.glLightf( lightNumber, GLLightingFunc.GL_LINEAR_ATTENUATION, light.getLinearAttenuation() );
			gl2.glLightf( lightNumber, GLLightingFunc.GL_QUADRATIC_ATTENUATION, light.getQuadraticAttenuation() );
		}

		if ( light instanceof SpotLight3D )
		{
			SpotLight3D spot = (SpotLight3D)light;
			Vector3D direction = light2world.rotate( spot.getDirection() );
			gl2.glLightfv( lightNumber, GLLightingFunc.GL_SPOT_DIRECTION, new float[] { (float)direction.x, (float)direction.y, (float)direction.z }, 0 );
			gl2.glLightf( lightNumber, GLLightingFunc.GL_SPOT_CUTOFF, spot.getSpreadAngle() );
			gl2.glLightf( lightNumber, GLLightingFunc.GL_SPOT_EXPONENT, spot.getConcentration() );
		}
		else
		{
			gl2.glLightf( lightNumber, GLLightingFunc.GL_SPOT_CUTOFF, 180.0f );
			gl2.glLightf( lightNumber, GLLightingFunc.GL_SPOT_EXPONENT, 0.0f );
		}

		state.setEnabled( lightNumber, true );
	}

	/**
	 * Renders the given object.
	 *
	 * @param object      Object to be rendered.
	 * @param paths       Node paths to the object.
	 * @param objectStyle Render style applied to the object.
	 */
	private void renderObject( Object3D object, List<Node3DPath> paths, RenderStyle objectStyle )
	{
		boolean anyMaterialEnabled = objectStyle.isMaterialEnabled();
		boolean anyFillEnabled = objectStyle.isFillEnabled() && ( objectStyle.getFillColor() != null );
		boolean anyStrokeEnabled = objectStyle.isStrokeEnabled() && ( objectStyle.getStrokeColor() != null );
		boolean anyVertexEnabled = objectStyle.isVertexEnabled() && ( objectStyle.getVertexColor() != null );

		if ( anyMaterialEnabled || anyFillEnabled || anyStrokeEnabled || anyVertexEnabled )
		{
			RenderStatistics statistics = this.statistics;
			if ( statistics != null )
			{
				statistics.objectRendered( object, paths.size() );
			}

			if ( anyMaterialEnabled )
			{
				renderObjectMaterial( object, paths, objectStyle );
			}
			else if ( anyFillEnabled )
			{
				renderObjectFilled( object, paths, objectStyle );
			}

			if ( !shadowPass )
			{
				if ( anyStrokeEnabled )
				{
					renderObjectStroked( object, paths, objectStyle );
				}

				if ( anyVertexEnabled )
				{
					renderObjectVertices( object, paths, objectStyle );
				}
			}
		}
	}

	/**
	 * Renders the given object with a material applied to it.
	 *
	 * @param object      Object to be rendered.
	 * @param paths       Node paths to the object.
	 * @param objectStyle Render style to be applied.
	 */
	private void renderObjectMaterial( @NotNull Object3D object, @NotNull List<Node3DPath> paths, @NotNull RenderStyle objectStyle )
	{
		for ( FaceGroup faceGroup : object.getFaceGroups() )
		{
			Appearance appearance = faceGroup.getAppearance();

			if ( appearance != null )
			{
				GL2 gl2 = gl.getGL2();
				MultiPassRenderMode renderMode = this.renderMode;

				/*
				 * Get textures.
				 */

				float extraAlpha = objectStyle.getExtraAlpha();
				Color4 diffuseColor = appearance.getDiffuseColor();
				float combinedAlpha = diffuseColor.getAlphaFloat() * extraAlpha;
				boolean isTransparent = ( combinedAlpha < 0.99f ) || textureCache.hasAlpha( appearance.getColorMap() );
				boolean blend = ( renderMode != MultiPassRenderMode.OPAQUE_ONLY ) && isTransparent;

				if ( shadowPass && ( diffuseColor.getAlphaFloat() < 0.50f ) )
				{
					continue;
				}

				if ( ( ( renderMode != MultiPassRenderMode.OPAQUE_ONLY ) || !isTransparent ) &&
				     ( ( renderMode != MultiPassRenderMode.TRANSPARENT_ONLY ) || isTransparent ) )
				{
					boolean hasLighting = objectStyle.isMaterialLightingEnabled();

					ShaderManager shaderManager = this.shaderManager;

					Texture colorMap = textureCache.getColorMapTexture( appearance );
					Texture bumpMap = shaderManager.isShaderSupportAvailable() && hasLighting ? textureCache.getBumpMapTexture( appearance ) : null;

					/*
					 * Set render/material properties.
					 */
					GLStateHelper state = this.state;
					if ( blend )
					{
						if ( combinedAlpha < 0.25f )
						{
							gl.glDepthMask( false );
						}
						state.setBlendFunc( GL.GL_SRC_ALPHA, GL.GL_ONE_MINUS_SRC_ALPHA );
					}

					state.setEnabled( GL.GL_BLEND, blend );
					state.setEnabled( GLLightingFunc.GL_LIGHTING, hasLighting );
					state.setAppearance( appearance, objectStyle, extraAlpha );

					/*
					 * Enable bump map.
					 */
					if ( bumpMap != null )
					{
						gl.glActiveTexture( TEXTURE_UNIT_BUMP );
						bumpMap.enable( gl );
						bumpMap.bind( gl );
						gl.glActiveTexture( TEXTURE_UNIT_COLOR );
					}

					boolean reflectionsEnabled = isReflectionsEnabled();

					CubeMap reflectionMap = appearance.getReflectionMap();
					Texture reflectionTexture = reflectionsEnabled && ( reflectionMap != null ) ? textureCache.getCubeMap( reflectionMap ) : null;
					if ( reflectionTexture != null )
					{
						gl.glActiveTexture( TEXTURE_UNIT_ENVIRONMENT );
						reflectionTexture.enable( gl );
						reflectionTexture.bind( gl );

						if ( !shaderManager.isShaderSupportAvailable() )
						{
							/*
							 * Interpolate with previous texture stage.
							 */
							gl2.glTexEnvi( GL2ES1.GL_TEXTURE_ENV, GL2ES1.GL_TEXTURE_ENV_MODE, GL2ES1.GL_COMBINE );
							float reflectivity = ( appearance.getReflectionMin() + appearance.getReflectionMax() ) / 2.0f;
							gl2.glTexEnvfv( GL2ES1.GL_TEXTURE_ENV, GL2ES1.GL_TEXTURE_ENV_COLOR, new float[] { 0.0f, 0.0f, 0.0f, reflectivity }, 0 );

							gl2.glTexEnvi( GL2ES1.GL_TEXTURE_ENV, GL2ES1.GL_COMBINE_RGB, GL2ES1.GL_INTERPOLATE );
							gl2.glTexEnvi( GL2ES1.GL_TEXTURE_ENV, GL2.GL_SOURCE0_RGB, GL.GL_TEXTURE );
							gl2.glTexEnvi( GL2ES1.GL_TEXTURE_ENV, GL2.GL_SOURCE1_RGB, GL2ES1.GL_PREVIOUS );
							gl2.glTexEnvi( GL2ES1.GL_TEXTURE_ENV, GL2.GL_SOURCE2_RGB, GL2ES1.GL_CONSTANT );

							gl2.glTexEnvi( GL2ES1.GL_TEXTURE_ENV, GL2ES1.GL_COMBINE_ALPHA, GL2ES1.GL_INTERPOLATE );
							gl2.glTexEnvi( GL2ES1.GL_TEXTURE_ENV, GL2.GL_SOURCE0_ALPHA, GL.GL_TEXTURE );
							gl2.glTexEnvi( GL2ES1.GL_TEXTURE_ENV, GL2.GL_SOURCE1_ALPHA, GL2ES1.GL_PREVIOUS );
							gl2.glTexEnvi( GL2ES1.GL_TEXTURE_ENV, GL2.GL_SOURCE2_ALPHA, GL2ES1.GL_CONSTANT );

							/*
							 * Generate reflection map UV coordinates.
							 */
							gl2.glTexGeni( GL2.GL_S, GL2.GL_TEXTURE_GEN_MODE, GL2.GL_REFLECTION_MAP );
							gl2.glTexGeni( GL2.GL_T, GL2.GL_TEXTURE_GEN_MODE, GL2.GL_REFLECTION_MAP );
							gl2.glTexGeni( GL2.GL_R, GL2.GL_TEXTURE_GEN_MODE, GL2.GL_REFLECTION_MAP );
							state.setEnabled( GL2.GL_TEXTURE_GEN_S, true );
							state.setEnabled( GL2.GL_TEXTURE_GEN_T, true );
							state.setEnabled( GL2.GL_TEXTURE_GEN_R, true );
						}

						/*
						 * Inverse camera rotation.
						 */
						gl2.glMatrixMode( GL.GL_TEXTURE );
						gl2.glPushMatrix();
						JOGLTools.glMultMatrixd( gl, viewToSceneRotation.rotateX( Math.PI / -2 ) );
						gl2.glMatrixMode( GLMatrixFunc.GL_MODELVIEW );

						gl.glActiveTexture( TEXTURE_UNIT_COLOR );
					}

					/*
					 * Enable color map.
					 */
					if ( colorMap != null )
					{
						colorMap.enable( gl );
						colorMap.bind( gl );
					}

					shaderManager.setLightingEnabled( true );
					shaderManager.setTextureEnabled( colorMap != null );
					Color4 reflectionColor = appearance.getReflectionColor();
					float reflectionMin = ( reflectionTexture == null ) ? 0.0f : appearance.getReflectionMin();
					float reflectionMax = ( reflectionTexture == null ) ? 0.0f : appearance.getReflectionMax();
					shaderManager.setReflectivity( reflectionMin, reflectionMax, reflectionColor.getRedFloat(), reflectionColor.getGreenFloat(), reflectionColor.getBlueFloat() );

					/*
					 * Render faces.
					 */
					state.setEnabled( GL.GL_CULL_FACE, objectStyle.isBackfaceCullingEnabled() && !faceGroup.isTwoSided() );

					GeometryObject geometryObject = geometryObjectManager.getGeometryObject( faceGroup, GeometryType.FACES );
					for ( Node3DPath path : paths )
					{
						Matrix3D object2world = path.getTransform();
						gl2.glPushMatrix();
						JOGLTools.glMultMatrixd( gl, object2world );
						geometryObject.draw();

						if ( DRAW_NORMALS )
						{
							renderFaceNormals( faceGroup.getFaces() );
						}

						gl2.glPopMatrix();
					}

					/*
					 * Disable color map.
					 */
					if ( colorMap != null )
					{
						colorMap.disable( gl );
					}

					/*
					 * Disable bump map.
					 */
					if ( bumpMap != null )
					{
						gl.glActiveTexture( TEXTURE_UNIT_BUMP );
						bumpMap.disable( gl );
						gl.glActiveTexture( TEXTURE_UNIT_COLOR );
					}

					/*
					 * Disable reflection map.
					 */
					if ( reflectionTexture != null )
					{
						gl.glActiveTexture( TEXTURE_UNIT_ENVIRONMENT );

						gl2.glMatrixMode( GL.GL_TEXTURE );
						gl2.glPopMatrix();
						gl2.glMatrixMode( GLMatrixFunc.GL_MODELVIEW );

						if ( !shaderManager.isShaderSupportAvailable() )
						{
							gl2.glTexEnvi( GL2ES1.GL_TEXTURE_ENV, GL2ES1.GL_TEXTURE_ENV_MODE, GL2ES1.GL_MODULATE );

							state.setEnabled( GL2.GL_TEXTURE_GEN_S, false );
							state.setEnabled( GL2.GL_TEXTURE_GEN_T, false );
							state.setEnabled( GL2.GL_TEXTURE_GEN_R, false );
						}

						reflectionTexture.disable( gl );

						gl.glActiveTexture( TEXTURE_UNIT_COLOR );
					}

					if ( blend )
					{
						if ( combinedAlpha < 0.25f )
						{
							gl.glDepthMask( true );
						}
					}
				}
			}
		}
	}

	/**
	 * Renders the given object in a solid color.
	 *
	 * @param object      Object to be rendered.
	 * @param paths       Node paths to the object.
	 * @param objectStyle Render style to be applied.
	 */
	private void renderObjectFilled( @NotNull Object3D object, @NotNull List<Node3DPath> paths, @NotNull RenderStyle objectStyle )
	{
		MultiPassRenderMode renderMode = this.renderMode;

		Color4 color = objectStyle.getFillColor();
		float alpha = color.getAlphaFloat() * objectStyle.getExtraAlpha();
		boolean blend = ( renderMode != MultiPassRenderMode.OPAQUE_ONLY ) && ( alpha < 1.0f );
		boolean hasLighting = objectStyle.isFillLightingEnabled();

		if ( ( alpha >= 0.50f ) || !shadowPass )
		{
			if ( !hasLighting && !renderUnlit )
			{
				gl.glColorMask( false, false, false, false );
			}

			if ( ( ( renderMode != MultiPassRenderMode.OPAQUE_ONLY ) || ( alpha >= 1.0f ) ) &&
			     ( ( renderMode != MultiPassRenderMode.TRANSPARENT_ONLY ) || ( alpha < 1.0f ) ) )
			{
				/*
				 * Set render/material properties.
				 */
				GLStateHelper state = this.state;
				if ( blend )
				{
					if ( alpha < 0.25 )
					{
						gl.glDepthMask( false );
					}
					state.setBlendFunc( GL.GL_SRC_ALPHA, GL.GL_ONE_MINUS_SRC_ALPHA );
				}

				state.setEnabled( GL.GL_BLEND, blend );
				state.setEnabled( GLLightingFunc.GL_LIGHTING, hasLighting );

				state.setColor( color.getRedFloat(), color.getGreenFloat(), color.getBlueFloat(), alpha );
				ShaderManager shaderManager = this.shaderManager;
				shaderManager.setLightingEnabled( hasLighting );
				shaderManager.setTextureEnabled( false );
				shaderManager.setReflectivity( 0.0f, 0.0f, 0.0f, 0.0f, 0.0f );

				/*
				 * Render faces.
				 */
				GL2 gl2 = gl.getGL2();
				for ( FaceGroup faceGroup : object.getFaceGroups() )
				{
					state.setEnabled( GL.GL_CULL_FACE, objectStyle.isBackfaceCullingEnabled() && !faceGroup.isTwoSided() );

					GeometryObject geometryObject = geometryObjectManager.getGeometryObject( faceGroup, GeometryType.FACES );
					for ( Node3DPath path : paths )
					{
						Matrix3D object2world = path.getTransform();
						gl2.glPushMatrix();
						JOGLTools.glMultMatrixd( gl, object2world );
						geometryObject.draw();
						gl2.glPopMatrix();
					}
				}

				if ( blend )
				{
					if ( alpha < 0.25 )
					{
						gl.glDepthMask( true );
					}
				}
			}

			if ( !hasLighting && !renderUnlit )
			{
				gl.glColorMask( true, true, true, true );
			}
		}
	}

	/**
	 * Renders the outlines of the given object.
	 *
	 * @param object      Object to be rendered.
	 * @param paths       Node paths to the object.
	 * @param objectStyle Render style to be applied.
	 */
	private void renderObjectStroked( Object3D object, @NotNull List<Node3DPath> paths, @NotNull RenderStyle objectStyle )
	{
		Color4 color = objectStyle.getStrokeColor();
		float width = objectStyle.getStrokeWidth();
		boolean hasLighting = objectStyle.isStrokeLightingEnabled();

		boolean depthOnly = !hasLighting && !renderUnlit;
		if ( depthOnly )
		{
			gl.glColorMask( false, false, false, false );
		}

		GLStateHelper state = this.state;
		state.setEnabled( GL.GL_BLEND, false );
		state.setEnabled( GLLightingFunc.GL_LIGHTING, hasLighting );
		state.setColor( color );

		gl.glLineWidth( width );

		ShaderManager shaderManager = this.shaderManager;
		shaderManager.setLightingEnabled( hasLighting );
		shaderManager.setTextureEnabled( false );
		shaderManager.setReflectivity( 0.0f, 0.0f, 0.0f, 0.0f, 0.0f );

		GL2 gl2 = gl.getGL2();
		for ( FaceGroup faceGroup : object.getFaceGroups() )
		{
			// FIXME: Backface culling doesn't work on lines. Do it ourselves? (Shader?)
			boolean backfaceCulling = objectStyle.isBackfaceCullingEnabled() && !faceGroup.isTwoSided();

			GeometryObject geometryObject = geometryObjectManager.getGeometryObject( faceGroup, GeometryType.OUTLINES );
			for ( Node3DPath path : paths )
			{
				Matrix3D object2world = path.getTransform();
				gl2.glPushMatrix();
				JOGLTools.glMultMatrixd( gl, object2world );
				geometryObject.draw();
				gl2.glPopMatrix();
			}
		}

		if ( depthOnly )
		{
			gl.glColorMask( true, true, true, true );
		}
	}

	/**
	 * Renders the vertices of the given object.
	 *
	 * @param object      Object to be rendered.
	 * @param paths       Node paths to the object.
	 * @param objectStyle Render style to be applied.
	 */
	private void renderObjectVertices( @NotNull Object3D object, @NotNull List<Node3DPath> paths, @NotNull RenderStyle objectStyle )
	{
		boolean hasLighting = objectStyle.isVertexLightingEnabled();

		boolean depthOnly = !hasLighting && !renderUnlit;
		if ( depthOnly )
		{
			gl.glColorMask( false, false, false, false );
		}

		GLStateHelper state = this.state;
		state.setEnabled( GL.GL_BLEND, false );
		state.setEnabled( GLLightingFunc.GL_LIGHTING, hasLighting );
		state.setColor( objectStyle.getVertexColor() );

		ShaderManager shaderManager = this.shaderManager;
		shaderManager.setLightingEnabled( hasLighting );
		shaderManager.setTextureEnabled( false );
		shaderManager.setReflectivity( 0.0f, 0.0f, 0.0f, 0.0f, 0.0f );

		GL2 gl2 = gl.getGL2();
		for ( FaceGroup faceGroup : object.getFaceGroups() )
		{
			// FIXME: Backface culling doesn't work on vertices. Do it ourselves? (Shader?)
			boolean backfaceCulling = objectStyle.isBackfaceCullingEnabled() && !faceGroup.isTwoSided();

			GeometryObject geometryObject = geometryObjectManager.getGeometryObject( faceGroup, GeometryType.OUTLINES );
			for ( Node3DPath path : paths )
			{
				Matrix3D object2world = path.getTransform();
				gl2.glPushMatrix();
				JOGLTools.glMultMatrixd( gl, object2world );
				geometryObject.draw();
				gl2.glPopMatrix();
			}
		}

		if ( depthOnly )
		{
			gl.glColorMask( true, true, true, true );
		}
	}

	/**
	 * Renders the normals of the given face as lines.
	 *
	 * @param faces Faces to be rendered.
	 */
	private void renderFaceNormals( @NotNull Collection<Face3D> faces )
	{
		GL2 gl2 = gl.getGL2();
		gl2.glBegin( GL.GL_LINES );

		for ( Face3D face : faces )
		{
			Vector3D normal = face.getNormal();

			double x = 0.0;
			double y = 0.0;
			double z = 0.0;

			double scale = 10.0;
			for ( int i = 0; i < face.getVertexCount(); i++ )
			{
				Vector3D point = face.getVertex( i ).point;

				x += point.x;
				y += point.y;
				z += point.z;

				Vector3D vertexNormal = face.getVertexNormal( i );
				gl2.glVertex3d( point.x, point.y, point.z );
				gl2.glVertex3d( point.x + scale * vertexNormal.x, point.y + scale * vertexNormal.y, point.z + scale * vertexNormal.z );
			}

			/*
			 * Render face normal (at average vertex coordinate).
			 */
			x /= (double)face.getVertexCount();
			y /= (double)face.getVertexCount();
			z /= (double)face.getVertexCount();

			gl2.glVertex3d( x, y, z );
			gl2.glVertex3d( x + scale * normal.x, y + scale * normal.y, z + scale * normal.z );
		}

		gl2.glEnd();
	}

	/**
	 * Renders the given grid. This method is only called when the given grid is
	 * enabled.
	 *
	 * @param grid Grid to be rendered.
	 */
	private void renderGrid( @NotNull Grid grid )
	{
		GL2 gl2 = gl.getGL2();
		GLStateHelper state = this.state;

		gl2.glPushMatrix();
		JOGLTools.glMultMatrixd( gl, grid.getGrid2wcs() );

		state.setEnabled( GL.GL_BLEND, true );
		state.setBlendFunc( GL.GL_SRC_ALPHA, GL.GL_ONE_MINUS_SRC_ALPHA );
		state.setEnabled( GL.GL_LINE_SMOOTH, true );
		state.setEnabled( GLLightingFunc.GL_LIGHTING, false );

		int minCellX = grid.getMinimumX();
		int maxCellX = grid.getMaximumX();
		int minCellY = grid.getMinimumY();
		int maxCellY = grid.getMaximumY();

		int cellSize = grid.getCellSize();
		int minX = minCellX * cellSize;
		int maxX = maxCellX * cellSize;
		int minY = minCellY * cellSize;
		int maxY = maxCellY * cellSize;

		boolean highlightAxes = grid.isHighlightAxes();
		int highlightInterval = grid.getHighlightInterval();

		gl.glLineWidth( 1.0f );
		state.setColor( 0.75f, 0.75f, 0.75f, 1.0f );
		gl2.glBegin( GL.GL_LINES );

		for ( int x = minCellX; x <= maxCellX; x++ )
		{
			if ( ( !highlightAxes || ( x != 0 ) ) && ( ( highlightInterval <= 1 ) || ( x % highlightInterval != 0 ) ) )
			{
				gl2.glVertex3i( x * cellSize, minY, 0 );
				gl2.glVertex3i( x * cellSize, maxY, 0 );
			}
		}

		for ( int y = minCellY; y <= maxCellY; y++ )
		{
			if ( ( !highlightAxes || ( y != 0 ) ) && ( ( highlightInterval <= 1 ) || ( y % highlightInterval != 0 ) ) )
			{
				gl2.glVertex3i( minX, y * cellSize, 0 );
				gl2.glVertex3i( maxX, y * cellSize, 0 );
			}
		}

		gl2.glEnd();

		if ( highlightInterval > 1 )
		{
			int highlightMinX = minCellX - minCellX % highlightInterval;
			int highLightMaxX = maxCellX - maxCellX % highlightInterval;
			int highlightMinY = minCellX - minCellX % highlightInterval;
			int highLightMaxY = maxCellX - maxCellX % highlightInterval;

			boolean hasHighlightX = ( highLightMaxX >= highlightMinX ) && ( !highlightAxes || ( highlightMinX < 0 ) || ( highLightMaxX > 0 ) );
			boolean hasHighlightY = ( highLightMaxY >= highlightMinY ) && ( !highlightAxes || ( highlightMinY < 0 ) || ( highLightMaxY > 0 ) );

			if ( hasHighlightX || hasHighlightY )
			{
				gl.glLineWidth( 1.5f );
				state.setColor( 0.5f, 0.5f, 0.5f, 1.0f );
				gl2.glBegin( GL.GL_LINES );

				for ( int x = highlightMinX; x <= highLightMaxX; x += highlightInterval )
				{
					if ( !highlightAxes || ( x != 0 ) )
					{
						gl2.glVertex3i( x * cellSize, minY, 0 );
						gl2.glVertex3i( x * cellSize, maxY, 0 );
					}
				}

				for ( int y = highlightMinY; y <= highLightMaxY; y += highlightInterval )
				{
					if ( !highlightAxes || ( y != 0 ) )
					{
						gl2.glVertex3i( minX, y * cellSize, 0 );
						gl2.glVertex3i( maxX, y * cellSize, 0 );
					}
				}

				gl2.glEnd();
			}
		}

		if ( highlightAxes )
		{
			boolean hasXaxis = ( minCellY <= 0 ) && ( maxCellY >= 0 );
			boolean hasYaxis = ( minCellX <= 0 ) && ( maxCellX >= 0 );

			if ( ( hasXaxis || hasYaxis ) )
			{
				gl.glLineWidth( 2.0f );
				state.setColor( 0.1f, 0.1f, 0.1f, 1.0f );
				gl2.glBegin( GL.GL_LINES );

				if ( hasXaxis )
				{
					gl2.glVertex3i( minX, 0, 0 );
					gl2.glVertex3i( maxX, 0, 0 );
				}

				if ( hasYaxis )
				{
					gl2.glVertex3i( 0, minY, 0 );
					gl2.glVertex3i( 0, maxY, 0 );
				}

				gl2.glEnd();
			}
		}

		gl2.glPopMatrix();
	}

	/**
	 * Provides information about the number of objects and primitives rendered
	 * during a single frame.
	 */
	public static class RenderStatistics
	{
		/**
		 * Number of primitives rendered so far during the current frame.
		 */
		private int primitiveCounter;

		/**
		 * Number of primitives rendered during the last frame.
		 */
		private int primitiveCount;

		/**
		 * Number of objects rendered so far during the current frame.
		 */
		private int objectCounter;

		/**
		 * Number of objects rendered during the last frame.
		 */
		private int objectCount;

		/**
		 * Set of unique objects rendered so far during the current frame.
		 */
		private final Set<Object> uniqueObjects;

		/**
		 * Number of unique objects rendered during the last frame.
		 */
		private int uniqueObjectCount;

		/**
		 * Determines the rendering framerate.
		 */
		private final FrameCounter frameCounter;

		/**
		 * Constructs a new instance.
		 */
		private RenderStatistics()
		{
			primitiveCounter = 0;
			primitiveCount = 0;
			objectCounter = 0;
			objectCount = 0;
			uniqueObjects = new HashSet<Object>();
			uniqueObjectCount = 0;

			var frameCounter = new FrameCounter();
//			frameCounter.addChangeListener( new ChangeListener()
//			{
//				@Override
//				public void stateChanged( final ChangeEvent e )
//				{
//					System.out.println( frameCounter.get() + " fps" );
//				}
//			} );
			this.frameCounter = frameCounter;
		}

		/**
		 * Returns the number of primitives rendered during the last frame.
		 *
		 * @return Number of primitives.
		 */
		public int getPrimitiveCount()
		{
			return primitiveCount;
		}

		/**
		 * Returns the number of unique objects rendered during the last frame. Unique
		 * is defined here as not equal to any of the other objects, based on {@link
		 * Object#equals(Object)}.
		 *
		 * @return Number of unique objects.
		 */
		public int getUniqueObjectCount()
		{
			return uniqueObjectCount;
		}

		/**
		 * Returns the number of objects rendered during the last frame. This includes
		 * objects that are equal and objects being rendered multiple times.
		 *
		 * @return Number of objects.
		 */
		public int getObjectCount()
		{
			return objectCount;
		}

		/**
		 * Called at the end of a frame, allowing the current value of each counter to
		 * be stored and to prepare for the next frame.
		 */
		private void frameRendered()
		{
			primitiveCount = primitiveCounter;
			primitiveCounter = 0;

			objectCount = objectCounter;
			objectCounter = 0;

			uniqueObjectCount = uniqueObjects.size();
			uniqueObjects.clear();

			frameCounter.increment();
			frameCounter.get();
		}

		/**
		 * Called when an object is rendered, such that the statistics may be updated
		 * accordingly.
		 *
		 * @param object Object that was rendered.
		 * @param count  Number of times the object was rendered.
		 */
		private void objectRendered( Object object, int count )
		{
			uniqueObjects.add( object );
			objectCounter += count;
		}

		/**
		 * Called when a primitive is rendered, such that the statistics may be
		 * updated accordingly.
		 */
		private void primitiveRendered()
		{
			primitiveCounter++;
		}

		/**
		 * Returns the number of frames rendered during the previous second.
		 *
		 * @return Number of frames rendered.
		 */
		public int getFPS()
		{
			return frameCounter.get();
		}
	}

	/**
	 * Tree walker that takes level of detail of {@link Object3D}s into account.
	 */
	private class LevelOfDetailTreeWalker
		extends Node3DTreeWalker
	{
		/**
		 * Calculates projected object bounds.
		 */
		private final ConvexHull2D projectedBounds = new ConvexHull2D( 8 );

		@Override
		public boolean walkNode( @NotNull Node3DVisitor visitor, @NotNull Node3DPath path )
		{
			boolean result = visitor.visitNode( path );
			if ( result )
			{
				Node3D node = path.getNode();
				Matrix3D transform = path.getTransform();

				for ( Node3D child : node.getChildren() )
				{
					Node3D renderedChild = child;
					if ( view.isLevelOfDetail() && ( renderedChild instanceof Object3D ) )
					{
						Object3D object = (Object3D)renderedChild;
						if ( object.isLowDetailAvailable() )
						{
							Bounds3D boundingBox = object.getOrientedBoundingBox();
							if ( boundingBox != null )
							{
								Projector projector = view.getProjector();
								Matrix3D scene2View = view.getScene2View();
								Matrix3D object2scene = path.getTransform();
								Matrix3D object2View = object2scene.multiply( scene2View );

								double[] points =
									{
										boundingBox.v1.x, boundingBox.v1.y, boundingBox.v1.z,
										boundingBox.v2.x, boundingBox.v1.y, boundingBox.v1.z,
										boundingBox.v1.x, boundingBox.v2.y, boundingBox.v1.z,
										boundingBox.v2.x, boundingBox.v2.y, boundingBox.v1.z,
										boundingBox.v1.x, boundingBox.v1.y, boundingBox.v2.z,
										boundingBox.v2.x, boundingBox.v1.y, boundingBox.v2.z,
										boundingBox.v1.x, boundingBox.v2.y, boundingBox.v2.z,
										boundingBox.v2.x, boundingBox.v2.y, boundingBox.v2.z
									};

								object2View.transform( points, points, 8 );
								projector.project( points, points, 8 );

								projectedBounds.clear();
								projectedBounds.add( points, 0, 8 );

								double area = projectedBounds.area();
								renderedChild = object.getLevelOfDetail( area );
							}
						}
					}

					if ( renderedChild != null )
					{
						if ( !walkNode( visitor, createPath( path, transform, renderedChild ) ) )
						{
							result = false;
							break;
						}
					}
				}
			}

			return result;
		}
	}

	/**
	 * Combination of 3D object and render style. This is used during rendering to
	 * render the same object and style efficiently.
	 */
	private static class StyledObject3D
	{
		/**
		 * 3D object.
		 */
		private final Object3D object;

		/**
		 * Render style.
		 */
		private final RenderStyle renderStyle;

		/**
		 * Construct.
		 *
		 * @param object      3D object.
		 * @param renderStyle Render style.
		 */
		StyledObject3D( Object3D object, RenderStyle renderStyle )
		{
			this.object = object;
			this.renderStyle = renderStyle;
		}

		/**
		 * Get 3D object.
		 *
		 * @return 3D object.
		 */
		public Object3D getObject()
		{
			return object;
		}

		/**
		 * Get render style.
		 *
		 * @return Render style.
		 */
		public RenderStyle getRenderStyle()
		{
			return renderStyle;
		}

		public boolean equals( Object obj )
		{
			boolean result;

			if ( obj instanceof StyledObject3D )
			{
				StyledObject3D other = (StyledObject3D)obj;
				result = object.equals( other.object ) && renderStyle.equals( other.getRenderStyle() );
			}
			else
			{
				result = false;
			}

			return result;
		}

		public int hashCode()
		{
			return ( ( object != null ) ? object.hashCode() : 0 ) ^
			       ( ( renderStyle != null ) ? renderStyle.hashCode() : 0 );
		}

	}
}
