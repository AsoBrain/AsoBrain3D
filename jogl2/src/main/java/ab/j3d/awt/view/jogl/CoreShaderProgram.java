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

import java.nio.charset.*;

import ab.j3d.*;
import com.jogamp.opengl.*;
import com.jogamp.opengl.glu.*;
import org.jetbrains.annotations.*;

/**
 * Represents an OpenGL Shading Language (GLSL) shader program. This
 * implementation uses the core API, available in OpenGL 2.0 and above.
 *
 * @author G. Meinders
 */
public class CoreShaderProgram
	implements ShaderProgram
{
	/**
	 * Name of the program, intended for traceability; not used by OpenGL.
	 */
	@Nullable
	private final String name;

	/**
	 * Shader program object.
	 */
	private final int program;

	/**
	 * Whether the program is linked.
	 */
	private boolean linked;

	/**
	 * Constructs a new shader program.
	 *
	 * @param name Name for the program, for traceability.
	 */
	public CoreShaderProgram( @Nullable String name )
	{
		this.name = name;
		linked = false;

		GL gl = GLU.getCurrentGL();
		GL2ES2 gl2 = gl.getGL2ES2();

		program = gl2.glCreateProgram();
	}

	/**
	 * Returns the underlying program object.
	 *
	 * @return Program object.
	 */
	public int getProgramObject()
	{
		return program;
	}

	@Override
	public void attach( Shader shader )
	{
		if ( !( shader instanceof CoreShader ) )
		{
			throw new IllegalArgumentException( "Incompatible shader: " + shader );
		}
		CoreShader coreShader = (CoreShader)shader;

		GL gl = GLU.getCurrentGL();
		GL2ES2 gl2 = gl.getGL2ES2();
		gl2.glAttachShader( program, coreShader.getShaderObject() );
		linked = false;
	}

	@Override
	public void detach( Shader shader )
	{
		if ( !( shader instanceof CoreShader ) )
		{
			throw new IllegalArgumentException( "Incompatible shader: " + shader );
		}
		CoreShader coreShader = (CoreShader)shader;

		GL gl = GLU.getCurrentGL();
		GL2ES2 gl2 = gl.getGL2ES2();
		gl2.glDetachShader( program, coreShader.getShaderObject() );
		linked = false;
	}

	@Override
	public void link()
	{
		if ( !linked )
		{
			GL gl = GLU.getCurrentGL();
			GL2ES2 gl2 = gl.getGL2ES2();

			/*
			 * Link the program.
			 */
			gl2.glLinkProgram( program );

			int[] linkStatus = new int[ 1 ];
			gl2.glGetProgramiv( program, GL2ES2.GL_LINK_STATUS, linkStatus, 0 );

			String infoLog = getInfoLog();
			if ( linkStatus[ 0 ] == GL.GL_FALSE )
			{
				throw new GLException( ( infoLog == null ) ? ( "'" + name + "' shader(s) failed to link (sorry, no details available)." ) : ( "Linking of '" + name + "' shader(s) failed: " + infoLog ) );
			}

			// Shaders can be detached after successful linking (https://registry.khronos.org/OpenGL-Refpages/gl4/html/glLinkProgram.xhtml)
			detachShaders( gl2 );

			linked = true;
		}
	}

	private void detachShaders( GL2ES2 gl2 )
	{
		// Detach shaders before deleting to prevent memory leak.
		// According to the standard it should be possible to detach immediately
		// after linking, but alas, that breaks shadow maps on my machine.
		int[] count = new int[ 1 ];
		int[] ids = new int[ 100 ];
		gl2.glGetAttachedShaders( program, ids.length, count, 0, ids, 0 );
		for ( int i = 0; i < count[ 0 ]; i++ )
		{
			gl2.glDetachShader( program, ids[ i ] );
		}
	}

	@Override
	public void validate()
	{
		GL gl = GLU.getCurrentGL();
		GL2ES2 gl2 = gl.getGL2ES2();

		gl2.glValidateProgram( program );

		int[] validateStatus = new int[ 1 ];
		gl2.glGetProgramiv( program, GL2ES2.GL_VALIDATE_STATUS, validateStatus, 0 );

		String infoLog = getInfoLog();
		if ( validateStatus[ 0 ] == GL.GL_FALSE )
		{
			throw new GLException( ( infoLog == null ) ? ( "Validation of '" + name + "' shader(s) failed (sorry, no details available)." ) : ( "Validation of '" + name + "' shader(s) failed: " + infoLog ) );
		}
	}

	@Nullable
	@Override
	public String getInfoLog()
	{
		GL gl = GLU.getCurrentGL();
		GL2ES2 gl2 = gl.getGL2ES2();
		int[] infoLogLength = new int[ 1 ];
		gl2.glGetProgramiv( program, GL2ES2.GL_INFO_LOG_LENGTH, infoLogLength, 0 );

		String infoLog;
		if ( infoLogLength[ 0 ] == 0 )
		{
			infoLog = null;
		}
		else
		{
			byte[] infoLogBytes = new byte[ infoLogLength[ 0 ] ];
			gl2.glGetProgramInfoLog( program, infoLogLength[ 0 ], infoLogLength, 0, infoLogBytes, 0 );
			infoLog = new String( infoLogBytes, 0, infoLogLength[ 0 ], Charset.forName( "iso-8859-1" ) );
		}
		return infoLog;
	}

	@Override
	public void enable()
	{
		GL gl = GLU.getCurrentGL();
		GL2ES2 gl2 = gl.getGL2ES2();
		link();
		gl2.glUseProgram( program );
	}

	@Override
	public void disable()
	{
		GL gl = GLU.getCurrentGL();
		GL2ES2 gl2 = gl.getGL2ES2();
		gl2.glUseProgram( 0 );
	}

	@Override
	public void dispose()
	{
		GL gl = GLU.getCurrentGL();
		GL2ES2 gl2 = gl.getGL2ES2();
		detachShaders( gl2 );
		gl2.glDeleteProgram( program );
	}

	@Override
	public void setUniform( String identifier, float value )
	{
		GL gl = GLU.getCurrentGL();
		GL2ES2 gl2 = gl.getGL2ES2();
		int variable = gl2.glGetUniformLocation( program, identifier );
		if ( variable != -1 )
		{
			gl2.glUniform1f( variable, value );
		}
	}

	@Override
	public void setUniform( String identifier, int value )
	{
		GL gl = GLU.getCurrentGL();
		GL2ES2 gl2 = gl.getGL2ES2();
		int variable = gl2.glGetUniformLocation( program, identifier );
		if ( variable != -1 )
		{
			gl2.glUniform1i( variable, value );
		}
	}

	@Override
	public void setUniform( String identifier, boolean value )
	{
		setUniform( identifier, value ? GL.GL_TRUE : GL.GL_FALSE );
	}

	@Override
	public void setUniform( String identifier, Vector3D value )
	{
		setUniform( identifier, (float)value.x, (float)value.y, (float)value.z );
	}

	@Override
	public void setUniform( String identifier, float x, float y, float z )
	{
		GL gl = GLU.getCurrentGL();
		GL2ES2 gl2 = gl.getGL2ES2();
		int variable = gl2.glGetUniformLocation( program, identifier );
		if ( variable != -1 )
		{
			gl2.glUniform3f( variable, x, y, z );
		}
	}

	@Override
	public String toString()
	{
		return super.toString() + "[" + name + "]";
	}
}
