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
import java.nio.charset.*;

import com.jogamp.opengl.*;
import com.jogamp.opengl.glu.*;

/**
 * Represents an OpenGL Shading Language (GLSL) shader object. This
 * implementation uses the ARB extension for GLSL. As such, it may be supported
 * on OpenGL versions 1.4 and above.
 *
 * @author G. Meinders
 */
public class ARBShader
implements Shader
{
	/**
	 * Shader type.
	 */
	private final Type shaderType;

	/**
	 * Shader source.
	 */
	private String @Nullable [] source = null;

	/**
	 * Shader object.
	 */
	private final long shader;

	/**
	 * Constructs a new shader of the given type.
	 *
	 * @param shaderType Type of shader.
	 */
	public ARBShader( @Nullable Type shaderType )
	{
		if ( shaderType == null )
		{
			throw new NullPointerException( "shaderType" );
		}
		this.shaderType = shaderType;

		GL gl = GLU.getCurrentGL();
		GL2 gl2 = gl.getGL2();

		long shader;

		switch ( shaderType )
		{
			case VERTEX:
				shader = gl2.glCreateShaderObjectARB( GL2.GL_VERTEX_SHADER );
				break;

			case FRAGMENT:
				shader = gl2.glCreateShaderObjectARB( GL2.GL_FRAGMENT_SHADER );
				break;

			default:
				throw new IllegalArgumentException( "Unknown shader type: " + shaderType );
		}

		this.shader = shader;
	}

	public long getShaderObject()
	{
		return shader;
	}

	@Override
	public void setSource( String... source )
	{
		int[] length = new int[ source.length ];
		for ( int i = 0; i < source.length; i++ )
		{
			length[ i ] = source[ i ].length();
		}

		GL gl = GLU.getCurrentGL();
		GL2 gl2 = gl.getGL2();

		gl2.glShaderSourceARB( shader, source.length, source, length, 0 );
		this.source = source.clone();

		compile();
	}

	/**
	 * Compiles the shader.
	 *
	 * @throws GLException if compilation fails.
	 */
	private void compile()
	{
		GL gl = GLU.getCurrentGL();
		GL2 gl2 = gl.getGL2();

		gl2.glCompileShaderARB( shader );

		int[] compileStatus = new int[ 1 ];
		gl2.glGetObjectParameterivARB( shader, GL2.GL_OBJECT_COMPILE_STATUS_ARB, compileStatus, 0 );

		if ( compileStatus[ 0 ] == GL.GL_FALSE )
		{
			int[] infoLogLength = new int[ 1 ];
			gl2.glGetObjectParameterivARB( shader, GL2.GL_OBJECT_INFO_LOG_LENGTH_ARB, infoLogLength, 0 );

			var message = new StringBuilder();

			if ( infoLogLength[ 0 ] == 0 )
			{
				message.append( shaderType );
				message.append( " shader failed to compile." );
			}
			else
			{
				byte[] infoLog = new byte[ infoLogLength[ 0 ] ];
				gl2.glGetInfoLogARB( shader, infoLogLength[ 0 ], infoLogLength, 0, infoLog, 0 );
				message.append( new String( infoLog, 0, infoLogLength[ 0 ], Charset.forName( "iso-8859-1" ) ) );
			}

			String[] source = this.source;
			if ( ( source != null ) && ( source.length > 0 ) )
			{
				message.append( "\n---[ Shader program ]----------------------------\n" );
				for ( String text : source )
				{
					message.append( text );
					message.append( '\n' );
				}
				message.append( "-------------------------------------------------" );
			}

			throw new GLException( message.toString() );
		}
	}

	@Override
	public void dispose()
	{
		GL gl = GLU.getCurrentGL();
		GL2 gl2 = gl.getGL2();
		gl2.glDeleteObjectARB( shader );
	}
}
