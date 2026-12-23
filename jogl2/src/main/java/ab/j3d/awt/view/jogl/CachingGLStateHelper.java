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

import lombok.extern.slf4j.*;
import java.util.*;

import ab.j3d.*;
import ab.j3d.appearance.*;
import com.jogamp.opengl.*;
import com.jogamp.opengl.fixedfunc.*;

/**
 * Handles OpenGL state changes and caches OpenGL state to improve performance.
 *
 * @author  G. Meinders
 */
@Slf4j
public class CachingGLStateHelper
	extends GLStateHelper
{
	/** Cached value of 'glColor'. */ private float[] color;

	/** Cached value of 'glMaterial(GL_AMBIENT)'.   */ private float[] materialAmbient;
	/** Cached value of 'glMaterial(GL_DIFFUSE)'.   */ private float[] materialDiffuse;
	/** Cached value of 'glMaterial(GL_SPECULAR)'.  */ private float[] materialSpecular;
	/** Cached value of 'glMaterial(GL_EMISSIVE)'.  */ private float[] materialEmissive;
	/** Cached value of 'glMaterial(GL_SHININESS)'. */ private float shininess;

	/** Cached value of 'glBlendFunc'. */ private int blendFuncSource;
	/** Cached value of 'glBlendFunc'. */ private int blendFuncDestination;

	/**
	 * Cached values of 'glEnable'/'glDisable'.
	 */
	private Map<Integer, Boolean> enableStates;

	/**
	 * Number of cached operations.
	 */
	private int cached;

	/**
	 * Total number of operations.
	 */
	private int total;

	/**
	 * Constructs a new instance.
	 *
	 * @param   gl  OpenGL interface.
	 */
	public CachingGLStateHelper( GL gl )
	{
		super( gl );

		color = new float[] { Float.NaN, Float.NaN, Float.NaN, Float.NaN };

		materialAmbient = new float[] { Float.NaN, Float.NaN, Float.NaN, Float.NaN };
		materialDiffuse = new float[] { Float.NaN, Float.NaN, Float.NaN, Float.NaN };
		materialSpecular = new float[] { Float.NaN, Float.NaN, Float.NaN, Float.NaN };
		materialEmissive = new float[] { Float.NaN, Float.NaN, Float.NaN, Float.NaN };
		shininess = Float.NaN;

		blendFuncSource = GL.GL_ONE;
		blendFuncDestination = GL.GL_ZERO;

		enableStates = new HashMap<>();

		cached = 0;
		total = 0;
	}

	@Override
	public void setColor( float red, float green, float blue, float alpha, float ambientFactor, float diffuseFactor, float specularReflectivity, float shininess )
	{
		GL2 gl2 = gl.getGL2();

		if ( update( color, red, green, blue, alpha ) )
		{
			gl2.glColor4fv( color, 0 );
		}

		if ( update( materialAmbient, ambientFactor * red, ambientFactor * green, ambientFactor * blue, alpha ) )
		{
			gl2.glMaterialfv( GL.GL_FRONT_AND_BACK, GLLightingFunc.GL_AMBIENT, materialAmbient, 0 );
		}

		if ( update( materialDiffuse, diffuseFactor * red, diffuseFactor * green, diffuseFactor * blue, alpha ) )
		{
			gl2.glMaterialfv( GL.GL_FRONT_AND_BACK, GLLightingFunc.GL_DIFFUSE, materialDiffuse, 0 );
		}

		if ( update( materialSpecular, specularReflectivity, specularReflectivity, specularReflectivity, alpha ) )
		{
			gl2.glMaterialfv( GL.GL_FRONT_AND_BACK, GLLightingFunc.GL_SPECULAR, materialSpecular, 0 );
		}

		if ( update( materialEmissive, 0.0f, 0.0f, 0.0f, alpha ) )
		{
			gl2.glMaterialfv( GL.GL_FRONT_AND_BACK, GLLightingFunc.GL_EMISSION, materialEmissive, 0 );
		}

		if ( this.shininess != shininess )
		{
			this.shininess = shininess;
			gl2.glMaterialf( GL.GL_FRONT_AND_BACK, GLLightingFunc.GL_SHININESS, shininess );
		}
	}

	@Override
	protected void setAppearance( Appearance appearance, float diffuseRed, float diffuseGreen, float diffuseBlue, float diffuseAlpha )
	{
		GL2 gl2 = gl.getGL2();

		if ( update( color, diffuseRed, diffuseGreen, diffuseBlue, diffuseAlpha ) )
		{
			gl2.glColor4fv( color, 0 );
		}

		Color4 ambientColor = appearance.getAmbientColor();
		if ( update( materialAmbient, ambientColor.getRedFloat() , ambientColor.getGreenFloat() , ambientColor.getBlueFloat() , diffuseAlpha ) )
		{
			gl2.glMaterialfv( GL.GL_FRONT_AND_BACK, GLLightingFunc.GL_AMBIENT , materialAmbient, 0 );
		}

		if ( update( materialDiffuse, diffuseRed, diffuseGreen, diffuseBlue, diffuseAlpha ) )
		{
			gl2.glMaterialfv( GL.GL_FRONT_AND_BACK, GLLightingFunc.GL_DIFFUSE , materialDiffuse, 0 );
		}

		Color4 specularColor = appearance.getSpecularColor();
		if ( update( materialSpecular, specularColor.getRedFloat() , specularColor.getGreenFloat() , specularColor.getBlueFloat() , diffuseAlpha ) )
		{
			gl2.glMaterialfv( GL.GL_FRONT_AND_BACK, GLLightingFunc.GL_SPECULAR, materialSpecular, 0 );
		}

		Color4 emissiveColor = appearance.getEmissiveColor();
		if ( update( materialEmissive, emissiveColor.getRedFloat() , emissiveColor.getGreenFloat() , emissiveColor.getBlueFloat() , diffuseAlpha ) )
		{
			gl2.glMaterialfv( GL.GL_FRONT_AND_BACK, GLLightingFunc.GL_EMISSION, materialEmissive, 0 );
		}

		if ( shininess != (float)appearance.getShininess() )
		{
			shininess = (float)appearance.getShininess();
			gl2.glMaterialf( GL.GL_FRONT_AND_BACK, GLLightingFunc.GL_SHININESS, (float)appearance.getShininess() );
		}
	}

	/**
	 * Updates the given 4-element array with the given values.
	 *
	 * @param   current     Array with 4 elements.
	 * @param   red         First element.
	 * @param   green       Second element.
	 * @param   blue        Third element.
	 * @param   alpha       Fourth element.
	 *
	 * @return  <code>true</code> if the contents of the array has changed.
	 */
	private static boolean update( float[] current, float red, float green, float blue, float alpha )
	{
		boolean result = ( current[ 0 ] != red ) || ( current[ 1 ] != green ) || ( current[ 2 ] != blue ) || ( current[ 3 ] != alpha );
		if ( result )
		{
			current[ 0 ] = red;
			current[ 1 ] = green;
			current[ 2 ] = blue;
			current[ 3 ] = alpha;
		}
//		count( !result );
		return result;
	}

	/*
	public void setEnabled( final int capability, final boolean enabled )
	{
		setEnabledCached( capability, enabled, false );
	}
	*/

	/**
	 * Enables or disables the specified capability.
	 *
	 * <p>
	 * So far there is no performance gain from caching. Also, there are issues
	 * with validity, e.g. for glEnable(GL_TEXTURE_2D), which is dependent on
	 * other OpenGL state (the currently active texture).
	 *
	 * @param   capability  Capability to be enabled or disabled.
	 * @param   enabled     <code>true</code> to enable the capability.
	 * @param   verify      <code>true</code> to verify cached values. (For validity testing only!)
	 */
	private void setEnabledCached( int capability, boolean enabled, boolean verify )
	{
		Map<Integer, Boolean> enableStates = this.enableStates;
		Boolean current = enableStates.get( Integer.valueOf( capability ) );

		// Verify the cached value. For testing only, as it likely exceeds any performance gain from caching.
		if ( verify && ( current != null ) )
		{
			boolean actual = gl.glIsEnabled( capability );
			if ( actual != current )
			{
				throw new IllegalStateException( "Illegal capability state detected: expected " + current + ", but was " + actual );
			}
		}

		if ( ( current == null ) || ( current != enabled ) )
		{
			enableStates.put( Integer.valueOf( capability ), Boolean.valueOf( enabled ) );
			if ( enabled )
			{
				gl.glEnable( capability );
			}
			else
			{
				gl.glDisable( capability );
			}

			count( false );
		}
		else
		{
			count ( true );
		}
	}

	@Override
	public void setBlendFunc( int source, int destination ) // 5%
	{
		if ( ( blendFuncSource != source ) || ( blendFuncDestination != destination ) )
		{
			blendFuncSource = source;
			blendFuncDestination = destination;
			gl.glBlendFunc( source, destination );
//			count( false );
		}
		else
		{
//			count( true );
		}
	}

	/**
	 * Counts how many operations were performed and how many of those were
	 * cached, showing statistics occasionally.
	 *
	 * @param   cached  <code>true</code> to count a cached operation;
	 *                  <code>false</code> to count an uncached operation.
	 *
	 * @noinspection FieldRepeatedlyAccessedInMethod
	 */
	private void count( boolean cached )
	{
		if ( cached )
		{
			this.cached++;
		}
		total++;

		if ( total % 100 == 0 )
		{
			log.debug( "State cache efficiency: {} of {}", Math.floor( (double)this.cached * 1000.0 / (double)total ) / 1000.0, total );
		}
	}
}
