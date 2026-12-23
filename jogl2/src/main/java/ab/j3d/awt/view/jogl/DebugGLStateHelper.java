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

import java.util.*;

import ab.j3d.*;
import ab.j3d.appearance.*;
import com.jogamp.opengl.*;
import com.jogamp.opengl.fixedfunc.*;

/**
 * Handles OpenGL state changes and verifies that changes were properly applied.
 *
 * @author  G. Meinders
 */
public class DebugGLStateHelper
	extends CachingGLStateHelper
{
	/**
	 * Constructs a new instance.
	 *
	 * @param   gl  OpenGL interface.
	 */
	public DebugGLStateHelper( GL gl )
	{
		super( gl );
	}

	@Override
	public void setColor( float red, float green, float blue, float alpha, float ambientFactor, float diffuseFactor, float specularReflectivity, float shininess )
	{
		GL2 gl2 = gl.getGL2();

		super.setColor( red, green, blue, alpha, ambientFactor, diffuseFactor, specularReflectivity, shininess );

		{
			float[] expected = { red, green, blue, alpha };
			float[] actual = new float[4];
			gl.glGetFloatv( GL2ES1.GL_CURRENT_COLOR, actual, 0 );
			assertEquals( expected, actual );
		}

		{
			float[] expected = { ambientFactor * red, ambientFactor * green, ambientFactor * blue, alpha };
			float[] actual = new float[ 4 ];
			gl2.glGetMaterialfv( GL.GL_FRONT, GLLightingFunc.GL_AMBIENT, actual, 0 );
			assertEquals( expected, actual );
			gl2.glGetMaterialfv( GL.GL_BACK, GLLightingFunc.GL_AMBIENT, actual, 0 );
			assertEquals( expected, actual );
		}

		{
			float[] expected = { diffuseFactor * red, diffuseFactor * green, diffuseFactor * blue, alpha };
			float[] actual = new float[ 4 ];
			gl2.glGetMaterialfv( GL.GL_FRONT, GLLightingFunc.GL_DIFFUSE, actual, 0 );
			assertEquals( expected, actual );
			gl2.glGetMaterialfv( GL.GL_BACK, GLLightingFunc.GL_DIFFUSE, actual, 0 );
			assertEquals( expected, actual );
		}

		{
			float[] expected = { specularReflectivity, specularReflectivity, specularReflectivity, alpha };
			float[] actual = new float[ 4 ];
			gl2.glGetMaterialfv( GL.GL_FRONT, GLLightingFunc.GL_SPECULAR, actual, 0 );
			assertEquals( expected, actual );
			gl2.glGetMaterialfv( GL.GL_BACK, GLLightingFunc.GL_SPECULAR, actual, 0 );
			assertEquals( expected, actual );
		}

		{
			float[] expected = { 0.0f, 0.0f, 0.0f, alpha };
			float[] actual = new float[ 4 ];
			gl2.glGetMaterialfv( GL.GL_FRONT, GLLightingFunc.GL_EMISSION, actual, 0 );
			assertEquals( expected, actual );
			gl2.glGetMaterialfv( GL.GL_BACK, GLLightingFunc.GL_EMISSION, actual, 0 );
			assertEquals( expected, actual );
		}

		{
			float[] expected = { shininess };
			float[] actual = new float[ 1 ];
			gl2.glGetMaterialfv( GL.GL_FRONT, GLLightingFunc.GL_SHININESS, actual, 0 );
			assertEquals( expected, actual );
			gl2.glGetMaterialfv( GL.GL_BACK, GLLightingFunc.GL_SHININESS, actual, 0 );
			assertEquals( expected, actual );
		}
	}

	@Override
	protected void setAppearance( Appearance appearance, float diffuseRed, float diffuseGreen, float diffuseBlue, float diffuseAlpha )
	{
		GL2 gl2 = gl.getGL2();

		super.setAppearance( appearance, diffuseRed, diffuseGreen, diffuseBlue, diffuseAlpha );

		{
			float[] expected = { diffuseRed, diffuseGreen, diffuseBlue, diffuseAlpha };
			float[] actual = new float[ 4 ];
			gl.glGetFloatv( GL2.GL_CURRENT_COLOR, actual, 0 );
			assertEquals( expected, actual );
		}

		{
			Color4 ambientColor = appearance.getAmbientColor();
			float[] expected = { ambientColor.getRedFloat(), ambientColor.getGreenFloat(), ambientColor.getBlueFloat(), diffuseAlpha };
			float[] actual = new float[ 4 ];
			gl2.glGetMaterialfv( GL.GL_FRONT, GLLightingFunc.GL_AMBIENT, actual, 0 );
			assertEquals( expected, actual );
			gl2.glGetMaterialfv( GL.GL_BACK, GLLightingFunc.GL_AMBIENT, actual, 0 );
			assertEquals( expected, actual );
		}

		{
			float[] expected = { diffuseRed, diffuseGreen, diffuseBlue, diffuseAlpha };
			float[] actual = new float[ 4 ];
			gl2.glGetMaterialfv( GL.GL_FRONT, GLLightingFunc.GL_DIFFUSE, actual, 0 );
			assertEquals( expected, actual );
			gl2.glGetMaterialfv( GL.GL_BACK, GLLightingFunc.GL_DIFFUSE, actual, 0 );
			assertEquals( expected, actual );
		}

		{
			Color4 specularColor = appearance.getSpecularColor();
			float[] expected = { specularColor.getRedFloat(), specularColor.getGreenFloat(), specularColor.getBlueFloat(), diffuseAlpha };
			float[] actual = new float[ 4 ];
			gl2.glGetMaterialfv( GL.GL_FRONT, GLLightingFunc.GL_SPECULAR, actual, 0 );
			assertEquals( expected, actual );
			gl2.glGetMaterialfv( GL.GL_BACK, GLLightingFunc.GL_SPECULAR, actual, 0 );
			assertEquals( expected, actual );
		}

		{
			Color4 emissiveColor = appearance.getEmissiveColor();
			float[] expected = { emissiveColor.getRedFloat(), emissiveColor.getGreenFloat(), emissiveColor.getBlueFloat(), diffuseAlpha };
			float[] actual = new float[ 4 ];
			gl2.glGetMaterialfv( GL.GL_FRONT, GLLightingFunc.GL_EMISSION, actual, 0 );
			assertEquals( expected, actual );
			gl2.glGetMaterialfv( GL.GL_BACK, GLLightingFunc.GL_EMISSION, actual, 0 );
			assertEquals( expected, actual );
		}

		{
			float[] expected = { (float)appearance.getShininess() };
			float[] actual = new float[ 1 ];
			gl2.glGetMaterialfv( GL.GL_FRONT, GLLightingFunc.GL_SHININESS, actual, 0 );
			assertEquals( expected, actual );
			gl2.glGetMaterialfv( GL.GL_BACK, GLLightingFunc.GL_SHININESS, actual, 0 );
			assertEquals( expected, actual );
		}
	}

	@Override
	public void setBlendFunc( int source, int destination )
	{
		super.setBlendFunc( source, destination );

		int[] actual = new int[ 4 ];
		gl.glGetIntegerv( GL.GL_BLEND_SRC_RGB  , actual, 0 );
		gl.glGetIntegerv( GL.GL_BLEND_SRC_ALPHA, actual, 1 );
		gl.glGetIntegerv( GL.GL_BLEND_DST_RGB  , actual, 2 );
		gl.glGetIntegerv( GL.GL_BLEND_DST_ALPHA, actual, 3 );
		assertEquals( new int[] { source, source, destination, destination }, actual );
	}

	private static void assertEquals( float[] expected, float[] actual )
	{
		for ( int i = 0; i < Math.min( expected.length, actual.length ); i++ )
		{
			if ( expected[ i ] != actual[ i ] )
			{
				throw new AssertionError( "Unexpected values: expected " + Arrays.toString( expected ) + ", but was " + Arrays.toString( actual ) );
			}
		}

		if ( expected.length != actual.length )
		{
			throw new AssertionError( "Additional/missing values: expected " + Arrays.toString( expected ) + ", but was " + Arrays.toString( actual ) );
		}
	}

	private static void assertEquals( int[] expected, int[] actual )
	{
		for ( int i = 0; i < Math.min( expected.length, actual.length ); i++ )
		{
			if ( expected[ i ] != actual[ i ] )
			{
				throw new AssertionError( "Unexpected values: expected " + Arrays.toString( expected ) + ", but was " + Arrays.toString( actual ) );
			}
		}

		if ( expected.length != actual.length )
		{
			throw new AssertionError( "Additional/missing values: expected " + Arrays.toString( expected ) + ", but was " + Arrays.toString( actual ) );
		}
	}
}
