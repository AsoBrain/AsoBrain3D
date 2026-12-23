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

import com.jogamp.opengl.*;
import org.jetbrains.annotations.*;

/**
 * Handles the creation, modification and deletion of shader objects.
 *
 * @author G. Meinders
 * @version $Revision$ $Date$
 */
public class ShaderManager
{
	/**
	 * Shader implementation to be used.
	 */
	private ShaderImplementation shaderImplementation;

	/**
	 * Shaders by name.
	 */
	private final Map<String, Shader> shaders;

	/**
	 * Shader programs by name.
	 */
	private final Map<String, ShaderProgram> shaderPrograms;

	/**
	 * Currently active shader program.
	 */
	private ShaderProgram activeShaderProgram = null;

	/**
	 * Whether texturing is enabled.
	 */
	private boolean textureEnabled = false;

	/**
	 * Whether lighting is enabled.
	 */
	private boolean lightingEnabled = false;

	/**
	 * Whether shadow casting is enabled.
	 */
	private boolean shadowsEnabled = false;

	/**
	 * Whether lighting is rendered in multiple passes, i.e. per-light.
	 */
	private boolean multiPassLightingEnabled = false;

	/**
	 * Constructs a new shader manager.
	 *
	 * @param   shaderImplementation    Shader implementation to be used.
	 */
	public ShaderManager( ShaderImplementation shaderImplementation )
	{
		this.shaderImplementation = shaderImplementation;
		shaders = new HashMap<String, Shader>();
		shaderPrograms = new HashMap<String, ShaderProgram>();
	}

	/**
	 * Initializes the shaders and shader programs used.
	 *
	 * @throws  IOException if there was a problem reading the shader file.
	 */
	public void init()
		throws IOException
	{
		/*
		 * Load vertex and fragment shaders.
		 */
		register( "lighting-vertex", loadShader( Shader.Type.VERTEX, "lighting-vertex.glsl" ) );
		register( "lighting-fragment-single", loadShader( Shader.Type.FRAGMENT, "lighting-fragment.glsl" ) );
		register( "lighting-fragment-multi", loadShader( Shader.Type.FRAGMENT, "lighting-fragment.glsl", "#define MULTIPASS_LIGHTING" ) );
		register( "material-vertex", loadShader( Shader.Type.VERTEX, "material-vertex.glsl" ) );
		register( "material-fragment", loadShader( Shader.Type.FRAGMENT, "material-fragment.glsl" ) );

		register( "shadow-vertex", loadShader( Shader.Type.VERTEX, "shadow-vertex.glsl" ) );
		register( "shadow-fragment-disabled", loadShader( Shader.Type.FRAGMENT, "shadow-fragment-disabled.glsl" ) );
//		register( "shadow-fragment", loadShader( Shader.Type.FRAGMENT, "shadow-fragment.glsl" ) );
		register( "shadow-fragment", loadShader( Shader.Type.FRAGMENT, "shadow-fragment-multisample.glsl" ) );

		/*
		 * Generate 'main' functions for various shader usages.
		 */
		register( "unlit-vertex", createVertexShaderMain( "color", null ) );
		register( "unlit-fragment", createFragmentShaderMain( "color", null ) );
		register( "colored-vertex", createVertexShaderMain( "color", "lighting" ) );
		register( "colored-fragment", createFragmentShaderMain( "color", "lighting" ) );
		register( "textured-vertex", createVertexShaderMain( "texture", "lighting" ) );
		register( "textured-fragment", createFragmentShaderMain( "texture", "lighting" ) );

		/*
		 * Create distinct shader programs for the various kinds of rendering
		 * that occur during a single rendering pass.
		 */

		// No shadows at all.
		createShaderProgram( "unlit",
		                     "unlit-vertex", "unlit-fragment",
		                     "material-vertex", "material-fragment",
		                     "shadow-vertex", "shadow-fragment-disabled" );

		createShaderProgram( "colored",
		                     "colored-vertex", "colored-fragment",
		                     "material-vertex", "material-fragment",
		                     "lighting-vertex", "lighting-fragment-single",
		                     "shadow-vertex", "shadow-fragment-disabled" );

		createShaderProgram( "textured",
		                     "textured-vertex", "textured-fragment",
		                     "material-vertex", "material-fragment",
		                     "lighting-vertex", "lighting-fragment-single",
		                     "shadow-vertex", "shadow-fragment-disabled" );

		// No shadows right now, but still rendered with multi-pass lighting.
		createShaderProgram( "colored-multi",
		                     "colored-vertex", "colored-fragment",
		                     "material-vertex", "material-fragment",
		                     "lighting-vertex", "lighting-fragment-multi",
		                     "shadow-vertex", "shadow-fragment-disabled" );

		createShaderProgram( "textured-multi",
		                     "textured-vertex", "textured-fragment",
		                     "material-vertex", "material-fragment",
		                     "lighting-vertex", "lighting-fragment-multi",
		                     "shadow-vertex", "shadow-fragment-disabled" );

		// Shadows enabled, rendered with multi-pass lighting.
		createShaderProgram( "unlit-shadow",
		                     "unlit-vertex", "unlit-fragment",
		                     "material-vertex", "material-fragment",
		                     "shadow-vertex", "shadow-fragment" );

		createShaderProgram( "colored-shadow",
		                     "colored-vertex", "colored-fragment",
		                     "material-vertex", "material-fragment",
		                     "lighting-vertex", "lighting-fragment-multi",
		                     "shadow-vertex", "shadow-fragment" );

		createShaderProgram( "textured-shadow",
		                     "textured-vertex", "textured-fragment",
		                     "material-vertex", "material-fragment",
		                     "lighting-vertex", "lighting-fragment-multi",
		                     "shadow-vertex", "shadow-fragment" );
	}

	/**
	 * Enables rendering using shaders.
	 */
	public void enable()
	{
		setupShaders();
		useShader( getShaderProgram() );
	}

	/**
	 * Disables rendering using shaders.
	 */
	public void disable()
	{
		useShader( null );
	}

	/**
	 * Creates a shader program.
	 *
	 * @param   name        Name that identifies the shader program.
	 * @param   shaders     Names of shaders to be attached.
	 */
	public void createShaderProgram( String name, String... shaders )
	{
		ShaderImplementation shaderImplementation = this.shaderImplementation;
		if ( shaderImplementation != null )
		{
			ShaderProgram shaderProgram = shaderImplementation.createProgram( name );
			shaderPrograms.put( name, shaderProgram );

			for ( String shader : shaders )
			{
				shaderProgram.attach( getShader( shader ) );
			}

			shaderProgram.link();
		}
	}

	/**
	 * Sets whether lighting is enabled.
	 *
	 * @param   lightingEnabled     <code>true</code> to enable lighting.
	 */
	public void setLightingEnabled( boolean lightingEnabled )
	{
		this.lightingEnabled = lightingEnabled;
		update();
	}

	/**
	 * Sets whether textures are enabled.
	 *
	 * @param   textureEnabled  <code>true</code> to enable textures.
	 */
	public void setTextureEnabled( boolean textureEnabled )
	{
		this.textureEnabled = textureEnabled;
		update();
	}

	/**
	 * Sets whether shadows are enabled.
	 *
	 * @param   shadowsEnabled  <code>true</code> to enable shadows.
	 */
	public void setShadowsEnabled( boolean shadowsEnabled )
	{
		this.shadowsEnabled = shadowsEnabled;
		update();
	}

	/**
	 * Sets whether multi-pass lighting is enabled.
	 *
	 * @param   multiPassLightingEnabled    <code>true</code> to enable it.
	 */
	public void setMultiPassLightingEnabled( boolean multiPassLightingEnabled )
	{
		this.multiPassLightingEnabled = multiPassLightingEnabled;
		update();
	}

	/**
	 * Sets the reflectivity properties of the currently active shader.
	 *
	 * @param   reflectionMin       Reflectivity perpendicular to face normals.
	 * @param   reflectionMax       Reflectivity parallel to face normals.
	 * @param   reflectionRed       Red intensity of reflections.
	 * @param   reflectionGreen     Green intensity of reflections.
	 * @param   reflectionBlue      Blue intensity of reflections.
	 */
	public void setReflectivity( float reflectionMin, float reflectionMax, float reflectionRed, float reflectionGreen, float reflectionBlue )
	{
		ShaderProgram active = activeShaderProgram;
		if ( active != null )
		{
			active.setUniform( "reflectionMin", reflectionMin );
			active.setUniform( "reflectionMax", reflectionMax );
			active.setUniform( "reflectionColor", reflectionRed, reflectionGreen, reflectionBlue );
		}
	}

	/**
	 * Called when a property is changed to update the currently active shader.
	 */
	private void update()
	{
		if ( activeShaderProgram != null )
		{
			useShader( getShaderProgram() );
		}
	}

	/**
	 * Returns the shader program to be used for rendering, based on the current
	 * properties set on the shader manager.
	 *
	 * @return  Shader program.
	 */
	@Nullable
	private ShaderProgram getShaderProgram()
	{
		ShaderProgram result;

		boolean shadowsEnabled = this.shadowsEnabled;
		if ( lightingEnabled )
		{
			boolean multiPassLightingEnabled = this.multiPassLightingEnabled;
			if ( textureEnabled )
			{
				result = getShaderProgram( shadowsEnabled ? "textured-shadow" :
				                           multiPassLightingEnabled ? "textured-multi" : "textured" );
			}
			else
			{
				result = getShaderProgram( shadowsEnabled ? "colored-shadow" :
				                           multiPassLightingEnabled ? "colored-multi" : "colored" );
			}
		}
		else
		{
			result = getShaderProgram( shadowsEnabled ? "unlit-shadow" : "unlit" );
		}

		return result;
	}

	/**
	 * Returns the shader program with the given name.
	 *
	 * @param   name    Name that identifies the shader program.
	 *
	 * @return  Shader program.
	 */
	@Nullable
	public ShaderProgram getShaderProgram( String name )
	{
		return shaderPrograms.get( name );
	}

	/**
	 * Returns the shader with the given name.
	 *
	 * @param   name    Name of the shader.
	 *
	 * @return  Shader object.
	 */
	private Shader getShader( String name )
	{
		Shader result = shaders.get( name );
		if ( result == null )
		{
			throw new NoSuchElementException( "Unknown shader: " + name );
		}

		return result;
	}

	/**
	 * Registers the given shader, such that it can be used to create a
	 * shader program.
	 *
	 * @param   name    Name that identifies the shader.
	 * @param   shader  Shader object.
	 *
	 * @see     #createShaderProgram(String, String...)
	 */
	public void register( String name, Shader shader )
	{
		shaders.put( name, shader );
	}

	/**
	 * Loads a shader of the specified type.
	 *
	 * @param   shaderType      Type of shader.
	 * @param   name            Name of the resource to be loaded.
	 * @param   prefixLines     Shader program lines to be prepended, if any.
	 *
	 * @return  Loaded shader.
	 *
	 * @throws  GLException if compilation of the shader fails.
	 * @throws  IOException if there was a problem reading the shader file.
	 */
	@NotNull
	public Shader loadShader( Shader.Type shaderType, String name, String... prefixLines )
		throws IOException
	{
		ShaderImplementation shaderImplementation = this.shaderImplementation;
		if ( shaderImplementation == null )
		{
			throw new IllegalStateException( "Must have shader implementation to be able to load any shaders" );
		}

		Class<?> clazz = JOGLRenderer.class;
		InputStream sourceIn = clazz.getResourceAsStream( name );
		if ( sourceIn == null )
		{
			throw new FileNotFoundException( name );
		}

		String source;
		try
		{
			var bis = new BufferedInputStream( sourceIn );

			var sb = new StringBuilder( Math.min( 10, bis.available() ) );
			for ( int c = bis.read(), l = -1; c >= 0; l = c, c = bis.read() )
			{
				if ( ( l != (int)'\r' || c != (int)'\n' ) && ( l != (int)'\n' || c != (int)'\r' ) )
				{
					sb.append( ( c == (int) '\r' ) ? '\n' : (char)c );
				}
			}
			source = sb.toString();
		}
		finally
		{
			sourceIn.close();
		}

		List<String> prefixedSource = new ArrayList<String>();
		prefixedSource.add( "#define TEXTURE_UNIT_COLOR " + ( JOGLRenderer.TEXTURE_UNIT_COLOR - GL.GL_TEXTURE0 ) + "\n" );
		prefixedSource.add( "#define TEXTURE_UNIT_BUMP " + ( JOGLRenderer.TEXTURE_UNIT_BUMP - GL.GL_TEXTURE0 ) + "\n" );
		prefixedSource.add( "#define TEXTURE_UNIT_ENVIRONMENT " + ( JOGLRenderer.TEXTURE_UNIT_ENVIRONMENT - GL.GL_TEXTURE0 ) + "\n" );
		prefixedSource.add( "#define TEXTURE_UNIT_SHADOW " + ( JOGLRenderer.TEXTURE_UNIT_SHADOW - GL.GL_TEXTURE0 ) + "\n" );
		for ( String prefixLine : prefixLines )
		{
			prefixedSource.add( prefixLine + '\n' );
		}
		prefixedSource.add( source );

		Shader result = shaderImplementation.createShader( shaderType );
		result.setSource( prefixedSource.toArray( new String[ prefixedSource.size() ] ) );
		return result;
	}

	/**
	 * Releases all OpenGL resources allocated by the shader manager.
	 */
	public void dispose()
	{
		useShader( null );

		for ( ShaderProgram shaderProgram : shaderPrograms.values() )
		{
			shaderProgram.dispose();
		}
		shaderPrograms.clear();

		for ( Shader shader : shaders.values() )
		{
			shader.dispose();
		}
		shaders.clear();
	}

	/**
	 * Creates a vertex shader providing the main method for rendering with the
	 * specified settings.
	 *
	 * @param   colorFunction       Name of the color function, defined in
	 *                              another vertex shader.
	 * @param   lightingFunction    Name of the lighting function, defined
	 *                              in another vertex shader;
	 *                              <code>null</code> to use no lighting.
	 *
	 * @return  Created vertex shader.
	 */
	@Nullable
	private Shader createVertexShaderMain( @NotNull String colorFunction, @Nullable String lightingFunction )
	{
		Shader result = null;

		ShaderImplementation shaderImplementation = this.shaderImplementation;
		if ( shaderImplementation != null )
		{
			var source = new StringBuilder();

			source.append( "void " );
			source.append( colorFunction );
			source.append( "();\n" );

			source.append( "void shadow();\n" );

			if ( lightingFunction != null )
			{
				source.append( "void " );
				source.append( lightingFunction );
				source.append( "();\n" );
			}

			source.append( "void main()\n" );
			source.append( "{\n" );

			source.append( "\tgl_Position = ftransform();\n" );
			source.append( "\t" );
			source.append( colorFunction );
			source.append( "();\n" );

			if ( lightingFunction != null )
			{
				source.append( "\t" );
				source.append( lightingFunction );
				source.append( "();\n" );
			}

			source.append( "\tshadow();\n" );

			source.append( "}\n" );

			result = shaderImplementation.createShader( Shader.Type.VERTEX );
			result.setSource( source.toString() );
		}

		return result;
	}

	/**
	 * Creates a fragment shader providing the main method for rendering with
	 * the specified settings.
	 *
	 * @param   colorFunction           Name of the color function, defined in
	 *                                  another fragment shader.
	 * @param   lightingFunction        Name of the lighting function, defined
	 *                                  in another fragment shader;
	 *                                  <code>null</code> to use no lighting.
	 *
	 * @return  Created vertex shader.
	 */
	@Nullable
	private Shader createFragmentShaderMain( @NotNull String colorFunction, @Nullable String lightingFunction )
	{
		Shader result = null;

		ShaderImplementation shaderImplementation = this.shaderImplementation;
		if ( shaderImplementation != null )
		{
			var source = new StringBuilder();

			source.append( "vec4 " );
			source.append( colorFunction );
			source.append( "();\n" );

			if ( lightingFunction != null )
			{
				source.append( "vec4 " );
				source.append( lightingFunction );
				source.append( "( in vec4 color );\n" );
			}

			source.append( "void main()\n" );
			source.append( "{\n" );

			source.append( "\tgl_FragColor = " );
			if ( lightingFunction != null )
			{
				source.append( lightingFunction );
				source.append( "( " );
				source.append( colorFunction );
				source.append( "() );\n" );
			}
			else
			{
				source.append( colorFunction );
				source.append( "();\n" );
			}
			// TODO: Check if this works well with multi-pass lighting. Could end up too bright.
			source.append( "\tgl_FragColor.rgb += gl_FrontMaterial.emission.rgb * gl_FragColor.a;\n" );

			source.append( "}\n" );

			result = shaderImplementation.createShader( Shader.Type.FRAGMENT );
			result.setSource( source.toString() );
		}

		return result;
	}

	/**
	 * Enables the given shader program, replacing the current one.
	 *
	 * @param   shaderProgram   Shader program to be used; <code>null</code> to
	 *                          use OpenGL's fixed functionality instead.
	 */
	private void useShader( @Nullable ShaderProgram shaderProgram )
	{
		ShaderProgram active = activeShaderProgram;
		if ( active != shaderProgram )
		{
			activeShaderProgram = shaderProgram;

			try
			{
				if ( active != null )
				{
					active.disable();
				}

				if ( shaderProgram != null )
				{
					shaderProgram.enable();
				}
			}
			catch ( GLException e )
			{
				e.printStackTrace();
				disableShaders();
			}
		}
	}

	/**
	 * Permanently disables shaders, e.g. because of an error while compiling
	 * or linking a shader program.
	 */
	public void disableShaders()
	{
		System.out.println( "ShaderManager: Disabling shaders. (" + shaderImplementation + ')' );
		dispose();
		shaderImplementation = null;
	}

	/**
	 * Returns whether shader support is available. Shaders may not be available
	 * when the target hardware or driver doesn't support them or when shaders
	 * have been permanently disabled using {@link #disableShaders()}.
	 *
	 * @return  <code>true</code> if shaders are enabled.
	 */
	public boolean isShaderSupportAvailable()
	{
		return ( shaderImplementation != null );
	}

	/**
	 * Sets uniform variables of GLSL shaders, specifying e.g. the texture units
	 * to be used.
	 */
	private void setupShaders()
	{
		try
		{
			for ( ShaderProgram shaderProgram : shaderPrograms.values() )
			{
				shaderProgram.enable();
				shaderProgram.setUniform( "colorMap", JOGLRenderer.TEXTURE_UNIT_COLOR - GL.GL_TEXTURE0 );
				shaderProgram.setUniform( "bumpMap", JOGLRenderer.TEXTURE_UNIT_BUMP - GL.GL_TEXTURE0 );
				shaderProgram.setUniform( "reflectionMap", JOGLRenderer.TEXTURE_UNIT_ENVIRONMENT - GL.GL_TEXTURE0 );
				shaderProgram.setUniform( "shadowMap", JOGLRenderer.TEXTURE_UNIT_SHADOW - GL.GL_TEXTURE0 );

				shaderProgram.disable();
				shaderProgram.validate();
			}

			if ( activeShaderProgram != null )
			{
				activeShaderProgram.enable();
			}
		}
		catch ( GLException e )
		{
			e.printStackTrace();
			disableShaders();
		}
	}
}
