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

import org.jspecify.annotations.*;
import java.util.logging.*;

import ab.j3d.view.*;
import com.jogamp.opengl.*;

/**
 * Provides information about the capabilities and properties of an OpenGL
 * context.
 *
 * @author G. Meinders
 */
public class JOGLCapabilities
{
	/**
	 * OpenGL context to be used.
	 */
	private final GLContext context;

	/**
	 * Flag to indicate that capabilities were determined by the {@link
	 * #determineCapabilities} method. This is done to prevent multiple (expensive)
	 * capability probes.
	 */
	private boolean capabilitiesDetermined = false;

	/**
	 * OpenGL version 1.3 or above.
	 */
	private boolean opengl13 = false;

	/**
	 * GLSL vertex/pixel shaders.
	 */
	private boolean shaderObjects = false;

	/**
	 * GLSL vertex/pixel shaders (extension).
	 */
	private boolean shaderObjectsARB = false;

	/**
	 * Off-screen rendering to framebuffer.
	 */
	private boolean framebufferObject = false;

	/**
	 * Draw buffers.
	 */
	private boolean drawBuffers = false;

	/**
	 * Draw buffers (extension).
	 */
	private boolean drawBuffersARB = false;

	/**
	 * Occlusion query.
	 */
	private boolean occlusionQuery = false;

	/**
	 * Occlusion query (extension).
	 */
	private boolean occlusionQueryARB = false;

	/**
	 * Additional comparisons on shadow maps.
	 */
	private boolean shadowFuncs = false;

	/**
	 * Depth texture support.
	 */
	private boolean depthTexture = false;

	/**
	 * Depth buffer bits.
	 */
	private int depthBits = -1;

	/**
	 * Depth/shadow texture support.
	 */
	private boolean shadow = false;

	/**
	 * Rectangular textures.
	 */
	private boolean textureRectangle = false;

	/**
	 * Non-power-of-two textures.
	 */
	private boolean nonPowerOfTwo = false;

	/**
	 * Non-power-of-two textures (extension).
	 */
	private boolean nonPowerOfTwoARB = false;

	/**
	 * Multi-texturing.
	 */
	private boolean multitexture = false;

	/**
	 * Auto-generated mipmaps.
	 */
	private boolean generateMipmap = false;

	/**
	 * Seperate blending for color and alpha.
	 */
	private boolean blendFuncSeperate = false;

	/**
	 * Texture clamp to edges.
	 */
	private boolean edgeClamp = false;

	/**
	 * Number of supported texture units.
	 */
	private int maxTextureUnits = 1;

	/**
	 * OpenGL version.
	 */
	private @Nullable String version = null;

	/**
	 * OpenGL implementation vendor.
	 */
	private @Nullable String vendor = null;

	/**
	 * Supported extensions.
	 */
	private @Nullable String extensions = null;

	/**
	 * OpenGL implementation name/version.
	 */
	private @Nullable String renderer = null;

	/**
	 * Shading language version.
	 */
	private @Nullable String shadingLanguageVersion = null;

	/**
	 * Maximum number of varying floats.
	 */
	private int maxVaryingFloats = -1;

	/**
	 * Maximum number of combined texture image units.
	 */
	private int maxCombinedTextureImageUnits = -1;

	/**
	 * Maximum number of texture image units.
	 */
	private int maxTextureImageUnits = -1;

	/**
	 * Maximum number of fragment shader uniform components.
	 */
	private int maxFragmentUniformComponents = -1;

	/**
	 * Constructs a JOGL capabilities instance for the given OpenGL context.
	 *
	 * @param context OpenGL context to be used.
	 */
	public JOGLCapabilities( @Nullable GLContext context )
	{
		if ( context == null )
		{
			throw new NullPointerException( "context" );
		}

		this.context = context;
	}

	/**
	 * Determines the capabilities and properties of the OpenGL context.
	 *
	 * @throws GLException if an OpenGL call fails.
	 */
	private void determineCapabilities()
	throws GLException
	{
		if ( !capabilitiesDetermined )
		{
			capabilitiesDetermined = true;

			Probe probe = new CapabilitiesProbe();
			probe.invokeAndWait();
		}
	}

	/**
	 * Returns whether a rectangular texture target is supported.
	 *
	 * @return <code>true</code> if a rectangular texture target is supported.
	 */
	public boolean isTextureRectangleSupported()
	{
		determineCapabilities();
		return textureRectangle;
	}

	/**
	 * Returns whether non-power-of-two sized textures are supported.
	 *
	 * @return <code>true</code> if non-power-of-two textures are supported.
	 */
	public boolean isNonPowerOfTwoSupported()
	{
		determineCapabilities();
		return nonPowerOfTwo;
	}

	/**
	 * Returns whether non-power-of-two sized textures are supported using the ARB
	 * extension.
	 *
	 * @return <code>true</code> if non-power-of-two textures are supported using
	 *         the ARB extension.
	 */
	public boolean isNonPowerOfTwoARBSupported()
	{
		determineCapabilities();
		return nonPowerOfTwoARB;
	}

	/**
	 * Returns whether GLSL shader objects are supported using the OpenGL core API.
	 * Shaders were added to the core in OpenGL 2.0.
	 *
	 * @return <code>true</code> if support of GLSL shaders is available.
	 */
	public boolean isShaderSupported()
	{
		determineCapabilities();
		return shaderObjects && ( shadingLanguageVersion != null );
	}

	/**
	 * Returns whether GLSL shader objects are supported using the ARB extension,
	 * which was written for OpenGL version 1.4.
	 *
	 * @return <code>true</code> if support of GLSL shaders is available.
	 */
	public boolean isShaderSupportedARB()
	{
		determineCapabilities();
		return shaderObjectsARB && ( shadingLanguageVersion != null );
	}

	/**
	 * Returns whether cube maps are supported.
	 *
	 * @return <code>true</code> if cube maps are supported.
	 */
	public boolean isCubeMapSupported()
	{
		determineCapabilities();
		return opengl13;
	}

	/**
	 * Returns whether {@link JOGLRenderer} can load, compile and link the shaders
	 * it requires. This may fail due to driver bugs or unknown programming
	 * errors.
	 *
	 * @return <code>true</code> if the shaders are working correctly.
	 */
	public boolean isJOGLRendererShadersSupported()
	{
		var probe = new JOGLRendererShadersProbe();
		probe.invokeAndWait();
		return probe.result;
	}

	/**
	 * Returns the maximum number of regular texture units, as defined by
	 * ARB_multitexture and OpenGL 1.3.
	 *
	 * @return Maximum number of texture units; at least <code>2</code>.
	 */
	public int getMaxTextureUnits()
	{
		return maxTextureUnits;
	}

	/**
	 * Logs a summary of OpenGL information and capabilities to the given
	 * logger.
	 *
	 * @param logger Logger.
	 * @param level  Log level.
	 */
	public void logSummary( Logger logger, Level level )
	{
		if ( logger.isLoggable( level ) )
		{
			determineCapabilities();

			logger.log( level, "OpenGL driver:       vendor={0}, renderer={1}, version={2}, shaders={3}",
			            new Object[] { vendor, renderer, version, ( ( shadingLanguageVersion != null ) ? shadingLanguageVersion : "none" ) } );
			logger.log( level, "OpenGL extensions:   {0}", extensions );
			logger.log( level, "OpenGL capabilities: shaderObjects={0}, framebufferObject={1}, drawBuffers={2}, occlusionQuery={3}, shadowFuncs={4}, depthTexture={5}, depthBufferBits={6}, shadow={7}, textureRectangle={8}, multitexture={9}, generateMipmap={10}, blendFuncSeperate={11}, edgeClamp={12}, nonPowerOfTwo={13}",
			            new Object[] {
			            ( shaderObjects ? "yes (core)" : shaderObjectsARB ? "yes (ARB)" : "no" ),
			            ( framebufferObject ? "yes" : "no" ),
			            ( drawBuffers ? "yes (core)" : drawBuffersARB ? "yes (ARB)" : "no" ),
			            ( occlusionQuery ? "yes (core)" : occlusionQueryARB ? "yes (ARB)" : "no" ),
			            ( shadowFuncs ? "yes" : "no" ),
			            ( depthTexture ? "yes" : "no" ),
			            ( depthBits < 0 ) ? "unknown" : String.valueOf( depthBits ),
			            ( shadow ? "yes" : "no" ),
			            ( textureRectangle ? "yes" : "no" ),
			            ( multitexture ? "yes" : "no" ),
			            ( generateMipmap ? "yes" : "no" ),
			            ( blendFuncSeperate ? "yes" : "no" ),
			            ( edgeClamp ? "yes" : "no" ),
			            ( nonPowerOfTwo ? nonPowerOfTwoARB ? "yes (core,ARB)" : "yes (core)" : nonPowerOfTwoARB ? "yes (ARB)" : "no" )
			            } );
			logger.log( level, "OpenGL limitations:  uniforms {0}, varyings {1}, combined tex units {2}, tex units {3}",
			            new Object[] { String.valueOf( maxFragmentUniformComponents ), String.valueOf( maxVaryingFloats ), String.valueOf( maxCombinedTextureImageUnits ), String.valueOf( maxTextureImageUnits ) } );
		}
	}

	/**
	 * Check the OpenGL context for various capabilities.
	 */
	private class CapabilitiesProbe
	extends Probe
	{
		@Override
		protected void run( GL gl )
		{
			String version = gl.glGetString( GL.GL_VERSION );
			boolean opengl12 = "1.2".compareTo( version ) <= 0;
			boolean opengl13 = "1.3".compareTo( version ) <= 0;
			boolean opengl14 = "1.4".compareTo( version ) <= 0;
			boolean opengl15 = "1.5".compareTo( version ) <= 0;
			boolean opengl20 = "2.0".compareTo( version ) <= 0;

			JOGLCapabilities.this.opengl13 = opengl13;

			textureRectangle = gl.isExtensionAvailable( "GL_ARB_texture_rectangle" );

			nonPowerOfTwo = opengl20;
			nonPowerOfTwoARB = gl.isExtensionAvailable( "GL_ARB_texture_non_power_of_two" );

			framebufferObject = gl.isExtensionAvailable( "GL_EXT_framebuffer_object" );

			shaderObjects = opengl20;
			shaderObjectsARB = gl.isExtensionAvailable( "GL_ARB_vertex_shader" ) &&
			                    gl.isExtensionAvailable( "GL_ARB_fragment_shader" ) &&
			                    gl.isExtensionAvailable( "GL_ARB_shader_objects" );

			drawBuffers = opengl20;
			drawBuffersARB = gl.isExtensionAvailable( "GL_ARB_draw_buffers" );

			// NOTE: For shaders written in low-level assembly langauge, the
			// following extensions would be needed: (or OpenGL 2+)
			//  - GL_ARB_fragment_program
			//  - GL_ARB_vertex_program

			occlusionQuery = opengl15;
			occlusionQueryARB = gl.isExtensionAvailable( "GL_ARB_occlusion_query" );

			shadowFuncs = opengl15 || gl.isExtensionAvailable( "GL_EXT_shadow_funcs" );
			depthTexture = opengl14 || gl.isExtensionAvailable( "GL_ARB_depth_texture" );
			shadow = opengl14 || gl.isExtensionAvailable( "GL_ARB_shadow" );
			blendFuncSeperate = opengl14 || gl.isExtensionAvailable( "GL_EXT_blend_func_separate" );
			generateMipmap = opengl14 || gl.isExtensionAvailable( "GL_SGIS_generate_mipmap" );

			if ( opengl13 || gl.isExtensionAvailable( "GL_ARB_multitexture" ) )
			{
				multitexture = true;
				maxTextureUnits = JOGLTools.getInteger( gl, GL2ES1.GL_MAX_TEXTURE_UNITS );
			}

			/*
			 * NOTE: The extension is specified as 'GL_SGIS_texture_edge_clamp',
			 *       but Nvidia uses 'GL_EXT_texture_edge_clamp'.
			 */
			edgeClamp = opengl12 || gl.isExtensionAvailable( "GL_SGIS_texture_edge_clamp" )
			             || gl.isExtensionAvailable( "GL_EXT_texture_edge_clamp" );

			int[] colorBits = new int[ 4 ];
			gl.glGetIntegerv( GL.GL_RED_BITS, colorBits, 0 );
			gl.glGetIntegerv( GL.GL_GREEN_BITS, colorBits, 1 );
			gl.glGetIntegerv( GL.GL_BLUE_BITS, colorBits, 2 );
			gl.glGetIntegerv( GL.GL_ALPHA_BITS, colorBits, 3 );
			depthBits = JOGLTools.getInteger( gl, GL.GL_DEPTH_BITS );

			// Limits the number of passes that could be combined using a
			// multi-layer depth-peeling algorithm.
			if ( drawBuffers )
			{
				JOGLTools.getInteger( gl, GL2ES2.GL_MAX_DRAW_BUFFERS );
			}

			// Limits the complexity of shaders we can use.
			if ( shaderObjects )
			{
				maxVaryingFloats = JOGLTools.getInteger( gl, GL2GL3.GL_MAX_VARYING_FLOATS );
				maxCombinedTextureImageUnits = JOGLTools.getInteger( gl, GL2ES2.GL_MAX_COMBINED_TEXTURE_IMAGE_UNITS );
				maxTextureImageUnits = JOGLTools.getInteger( gl, GL2ES2.GL_MAX_TEXTURE_IMAGE_UNITS );
				maxFragmentUniformComponents = JOGLTools.getInteger( gl, GL2ES3.GL_MAX_FRAGMENT_UNIFORM_COMPONENTS );
				shadingLanguageVersion = gl.glGetString( GL2ES2.GL_SHADING_LANGUAGE_VERSION );
			}
			else if ( shaderObjectsARB )
			{
				maxVaryingFloats = JOGLTools.getInteger( gl, GL2GL3.GL_MAX_VARYING_FLOATS );
				maxCombinedTextureImageUnits = JOGLTools.getInteger( gl, GL2ES2.GL_MAX_COMBINED_TEXTURE_IMAGE_UNITS );
				maxTextureImageUnits = JOGLTools.getInteger( gl, GL2.GL_MAX_TEXTURE_IMAGE_UNITS_ARB );
				maxFragmentUniformComponents = JOGLTools.getInteger( gl, GL2ES3.GL_MAX_FRAGMENT_UNIFORM_COMPONENTS );
				shadingLanguageVersion = gl.glGetString( GL2.GL_SHADING_LANGUAGE_VERSION_ARB );
			}

			JOGLCapabilities.this.version = gl.glGetString( GL.GL_VERSION );
			vendor = gl.glGetString( GL.GL_VENDOR );
			extensions = gl.glGetString( GL.GL_EXTENSIONS );
			renderer = gl.glGetString( GL.GL_RENDERER );
		}
	}

	/**
	 * Check the OpenGL context for various capabilities.
	 */
	private class JOGLRendererShadersProbe
	extends Probe
	{
		private boolean result = false;

		@Override
		protected void run( GL gl )
		{
			if ( isShaderSupported() )
			{
				var configuration = new JOGLConfiguration();
				var textureCache = new TextureCache( null );
				var renderer = new JOGLRenderer( context.getGL(), configuration, textureCache, null );
				renderer.init();
				ShaderManager shaderManager = renderer.getShaderManager();
				result = shaderManager.isShaderSupportAvailable();
				textureCache.dispose();
			}
		}
	}

	/**
	 * Base class for an object that performs OpenGL calls to determine the
	 * capabilities and properties of the OpenGL implementation.
	 */
	private abstract class Probe
	implements Runnable
	{
		/**
		 * This method is called on the OpenGL thread.
		 *
		 * @param gl OpenGL pipeline.
		 */
		protected abstract void run( GL gl );

		public final void run()
		{
			makeContextCurrentAndRun();
		}

		/**
		 * Makes the OpenGL context current on the calling thread, calls {@link
		 * #run(GL)} and then releases the OpenGL context.
		 */
		private void makeContextCurrentAndRun()
		{
			GLContext current = GLContext.getCurrent();

			if ( context != current )
			{
				System.out.println( "Making context current..." );
				if ( context.makeCurrent() == GLContext.CONTEXT_NOT_CURRENT )
				{
					throw new GLException( "GLContext.makeCurrent failed" );
				}
			}

			try
			{
				run( context.getGL() );
			}
			finally
			{
				if ( context != current )
				{
					System.out.println( "Releasing context..." );
					context.release();

					if ( current != null )
					{
						System.out.println( "Making previous context current..." );
						if ( current.makeCurrent() == GLContext.CONTEXT_NOT_CURRENT )
						{
							throw new GLException( "GLContext.makeCurrent failed (to restore old context)" );
						}
					}
				}
			}
		}

		/**
		 * Runs the probe on the OpenGL thread. This method blocks until the probe is
		 * completed.
		 */
		public final void invokeAndWait()
		{
			if ( Threading.isOpenGLThread() )
			{
				makeContextCurrentAndRun();
			}
			else
			{
				Threading.invokeOnOpenGLThread( true, this );
			}
		}
	}
}
