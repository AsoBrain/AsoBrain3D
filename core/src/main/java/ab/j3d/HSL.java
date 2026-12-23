/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2018 Peter S. Heijnen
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
package ab.j3d;

import static ab.j3d.MathTools.*;

/**
 * Color in the HSL (hue, saturation, lightness) color model.
 *
 * @author Gerrit Meinders
 */
public class HSL
{
	/**
	 * Hue, in degrees.
	 */
	private float hue;

	/**
	 * Saturation, between 0 and 1.
	 */
	private float saturation;

	/**
	 * Lightness, between 0 and 1.
	 */
	private float lightness;

	/**
	 * Alpha, between 0 and 1.
	 */
	private float alpha;

	/**
	 * Constructs a new instance.
	 *
	 * @param hue        Hue, in degrees.
	 * @param saturation Saturation, between 0 and 1.
	 * @param lightness  Lightness, between 0 and 1.
	 */
	public HSL( float hue, float saturation, float lightness )
	{
		this( hue, saturation, lightness, 1 );
	}

	/**
	 * Constructs a new instance.
	 *
	 * @param hue        Hue, in degrees.
	 * @param saturation Saturation, between 0 and 1.
	 * @param lightness  Lightness, between 0 and 1.
	 * @param alpha      Alpha, between 0 and 1.
	 */
	public HSL( float hue, float saturation, float lightness, float alpha )
	{
		this.hue = ( hue % 360 + 360 ) % 360;
		this.saturation = (float)clamp( saturation, 0, 1 );
		this.lightness = (float)clamp( lightness, 0, 1 );
		this.alpha = (float)clamp( alpha, 0, 1 );
	}

	public float getHue()
	{
		return hue;
	}

	public void setHue( float hue )
	{
		this.hue = hue;
	}

	public float getSaturation()
	{
		return saturation;
	}

	public void setSaturation( float saturation )
	{
		this.saturation = saturation;
	}

	public float getLightness()
	{
		return lightness;
	}

	public void setLightness( float lightness )
	{
		this.lightness = lightness;
	}

	public float getAlpha()
	{
		return alpha;
	}

	public void setAlpha( float alpha )
	{
		this.alpha = alpha;
	}

	/**
	 * Creates an instance from the given color.
	 *
	 * @param rgba Color as RGB.
	 *
	 * @return Same color as HSL.
	 */
	public static HSL fromColor( Color4 rgba )
	{
		float r = rgba.getRedFloat();
		float g = rgba.getGreenFloat();
		float b = rgba.getBlueFloat();

		float max = Math.max( Math.max( r, g ), b );
		float min = Math.min( Math.min( r, g ), b );

		float hue; // https://en.wikipedia.org/wiki/HSL_and_HSV#Hue_and_chroma
		float saturation; // https://en.wikipedia.org/wiki/HSL_and_HSV#Saturation
		float lightness = ( min + max ) / 2; // https://en.wikipedia.org/wiki/HSL_and_HSV#Lightness

		if ( min == max )
		{
			hue = 0;
			saturation = 0;
		}
		else
		{
			float c = max - min;

			float h;
			if ( max == r )
			{
				h = ( ( g - b ) / c + 6 ) % 6;
			}
			else if ( max == g )
			{
				h = ( ( b - r ) / c ) + 2;
			}
			else // if ( max == b )
			{
				h = ( ( r - g ) / c ) + 4;
			}

			hue = h * 60;
			saturation = lightness == 1 ? 0 : c / ( 1 - Math.abs( 2 * lightness - 1 ) );
		}

		return new HSL( hue, saturation, lightness, rgba.getAlphaFloat() );
	}

	/**
	 * Creates an RGB color from this HSL color.
	 *
	 * @return Same color as RGB.
	 */
	public Color4 toColor()
	{
		// https://en.wikipedia.org/wiki/HSL_and_HSV#From_HSL

		float c = ( 1 - Math.abs( 2 * lightness - 1 ) ) * saturation;
		float h = hue / 60;
		float x = c * ( 1 - Math.abs( h % 2 - 1 ) );

		float r1;
		float g1;
		float b1;

		if ( h < 1 )
		{
			r1 = c;
			g1 = x;
			b1 = 0;
		}
		else if ( h < 2 )
		{
			r1 = x;
			g1 = c;
			b1 = 0;
		}
		else if ( h < 3 )
		{
			r1 = 0;
			g1 = c;
			b1 = x;
		}
		else if ( h < 4 )
		{
			r1 = 0;
			g1 = x;
			b1 = c;
		}
		else if ( h < 5 )
		{
			r1 = x;
			g1 = 0;
			b1 = c;
		}
		else
		{
			r1 = c;
			g1 = 0;
			b1 = x;
		}

		float m = lightness - c / 2;
		return new Color4f( r1 + m, g1 + m, b1 + m, alpha );
	}
}
