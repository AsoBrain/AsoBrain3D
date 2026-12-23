/* $Id$
 * ====================================================================
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2011 Peter S. Heijnen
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
 * ====================================================================
 */
package ab.j3d.view;

import lombok.*;
import org.jspecify.annotations.*;
import java.util.*;

import ab.j3d.*;
import ab.j3d.appearance.*;

/**
 * Described how things should be rendered.
 *
 * @see     RenderStyleFilter
 *
 * @author  Peter S. Heijnen
 * @version $Revision$ $Date$
 */
public class RenderStyle
	implements Cloneable
{
	/**
	 * Flag to indicate that rendering with appearance is enabled.
	 */
	@Getter
	@Setter
	private boolean materialEnabled;

	/**
	 * Flag to indicate that lighting should be applied to rendering with
	 * appearance.
	 */
	@Getter
	@Setter
	private boolean materialLightingEnabled;

	/**
	 * Override original appearance with this one. This may be <code>null</code>
	 * to disable override.
	 */
	@Getter
	@Setter
	private @Nullable Appearance appearanceOverride;

	/**
	 * Extra alpha value for appearance. This can be used to make the appearance
	 * (partially) translucent.
	 */
	@Getter
	@Setter
	private float extraAlpha;

	/**
	 * Flag to indicate that filling is enabled.
	 */
	@Getter
	@Setter
	private boolean fillEnabled;

	/**
	 * Color to use for filling.
	 */
	@Setter
	private @Nullable Color4 fillColor = null;

	/**
	 * Flag to indicate that lighting should be applied to filling.
	 */
	@Getter
	@Setter
	private boolean fillLightingEnabled;

	/**
	 * Flag to indicate that stroke (outline) is enabled.
	 */
	@Getter
	@Setter
	private boolean strokeEnabled;

	/**
	 * Color to use for stroking.
	 */
	@Setter
	private @Nullable Color4 strokeColor;

	@Getter
	@Setter
	private float strokeWidth;

	/**
	 * Flag to indicate that lighting should be applied to strokes.
	 */
	@Getter
	@Setter
	private boolean strokeLightingEnabled;

	/**
	 * Flag to indicate that vertex rendering is enabled.
	 */
	@Getter
	@Setter
	private boolean vertexEnabled;

	/**
	 * Color to use for vertices.
	 */
	@Setter
	private @Nullable Color4 vertexColor = null;

	/**
	 * Size of vertices.
	 */
	@Getter
	@Setter
	private float vertexSize;

	/**
	 * Flag to indicate that lighting should be applied to vertices.
	 */
	@Getter
	@Setter
	private boolean vertexLightingEnabled;

	/**
	 * Flag to indicate that backfaces should be culled.
	 */
	@Getter
	@Setter
	private boolean backfaceCullingEnabled;

	public RenderStyle()
	{
		materialEnabled = true;
		materialLightingEnabled = true;
		appearanceOverride = null;
		extraAlpha = 1.0f;
		fillEnabled = false;
		fillLightingEnabled = true;
		strokeEnabled = false;
		strokeColor = null;
		strokeWidth = 1.0f;
		strokeLightingEnabled = false;
		vertexEnabled = false;
		vertexSize = 1.0f;
		vertexLightingEnabled = false;
		backfaceCullingEnabled = true;
	}

	/**
	 * Apply filters to this style.
	 *
	 * @param   styleFilters    Style filters to apply.
	 * @param   context         Context object (never <code>null</code>).
	 *
	 * @return  Filtered style.
	 */
	public RenderStyle applyFilters( Collection<RenderStyleFilter> styleFilters , Object context )
	{
		RenderStyle result = this;

		for ( RenderStyleFilter filter : styleFilters )
		{
			result = filter.applyFilter( result , context );
		}

		return result;
	}

	/**
	 * Blend two colors.
	 *
	 * @param   src     Incoming color, blended with the destination color.
	 * @param   dst     Destination color.
	 *
	 * @return  Blended color.
	 */
	public static Color4 blendColors( Color4 src, @Nullable Color4 dst )
	{
		return ( dst != null ) ? blendColors( src, dst.getRedFloat(), dst.getGreenFloat(), dst.getBlueFloat(), dst.getAlphaFloat() ) : src;
	}

	/**
	 * Blend two colors.
	 *
	 * @param   src         Incoming color, blended with the destination color.
	 * @param   dstRed      Red intensity of destination color.
	 * @param   dstGreen    Green intensity of destination color.
	 * @param   dstBlue     Blue value of destination color.
	 * @param   dstAlpha    Alpha value of destination color.
	 *
	 * @return  Blended color.
	 */
	public static Color4 blendColors( Color4 src, float dstRed, float dstGreen, float dstBlue, float dstAlpha )
	{
		Color4 result;

		float srcAlpha = src.getAlphaFloat();
		if ( srcAlpha < 1.0f )
		{
			float dstRatio = dstAlpha * ( 1.0f - srcAlpha );

			float alpha = dstRatio + srcAlpha;
			float red   = ( dstRatio * dstRed + srcAlpha * src.getRedFloat() ) / alpha;
			float green = ( dstRatio * dstGreen + srcAlpha * src.getGreenFloat() ) / alpha;
			float blue  = ( dstRatio * dstBlue + srcAlpha * src.getBlueFloat() ) / alpha;

			result = new Color4f( red, green, blue, alpha );
		}
		else
		{
			result = src;
		}

		return result;
	}

	@Override
	public RenderStyle clone()
	{
		try
		{
			return (RenderStyle)super.clone();
		}
		catch ( CloneNotSupportedException e )
		{
			throw new AssertionError( e.getMessage() );
		}
	}

	/**
	 * Get color used for filling.
	 *
	 * @return  Color used for filling;
	 *          <code>null</code> if undefined.
	 */
	public @Nullable Color4 getFillColor()
	{
		return fillColor;
	}

	/**
	 * Get color used for strokes.
	 *
	 * @return  Color used for strokes;
	 *          <code>null</code> if undefined.
	 */
	public @Nullable Color4 getStrokeColor()
	{
		return strokeColor;
	}

	/**
	 * Get color used for vertices.
	 *
	 * @return  Color used for vertices;
	 *          <code>null</code> if undefined.
	 */
	public @Nullable Color4 getVertexColor()
	{
		return vertexColor;
	}

	@Override
	public boolean equals( @Nullable Object o )
	{
		if ( this == o ) return true;
		if ( !( o instanceof RenderStyle ) ) return false;

		RenderStyle that = (RenderStyle)o;

		if ( backfaceCullingEnabled != that.backfaceCullingEnabled )
			return false;
		if ( fillEnabled != that.fillEnabled ) return false;
		if ( fillLightingEnabled != that.fillLightingEnabled ) return false;
		if ( Float.compare( that.extraAlpha, extraAlpha ) != 0 )
		{
			return false;
		}
		if ( materialEnabled != that.materialEnabled ) return false;
		if ( materialLightingEnabled != that.materialLightingEnabled )
		{
			return false;
		}
		if ( strokeEnabled != that.strokeEnabled ) return false;
		if ( strokeLightingEnabled != that.strokeLightingEnabled )
			return false;
		if ( Float.compare( that.strokeWidth, strokeWidth ) != 0 )
			return false;
		if ( vertexEnabled != that.vertexEnabled ) return false;
		if ( vertexLightingEnabled != that.vertexLightingEnabled )
			return false;
		if ( Float.compare( that.vertexSize, vertexSize ) != 0 ) return false;
		if ( fillColor != null ? !fillColor.equals( that.fillColor ) : that.fillColor != null )
		{
			return false;
		}
		if ( appearanceOverride != null ? !appearanceOverride.equals( that.appearanceOverride ) : that.appearanceOverride != null )
		{
			return false;
		}
		if ( strokeColor != null ? !strokeColor.equals( that.strokeColor ) : that.strokeColor != null )
		{
			return false;
		}
		if ( vertexColor != null ? !vertexColor.equals( that.vertexColor ) : that.vertexColor != null )
		{
			return false;
		}

		return true;
	}

	@Override
	public int hashCode()
	{
		int result = ( materialEnabled ? 1 : 0 );
		result = 31 * result + ( materialLightingEnabled ? 1 : 0 );
		result = 31 * result + ( appearanceOverride != null ? appearanceOverride.hashCode() : 0 );
		result = 31 * result + ( extraAlpha != +0.0f ? Float.floatToIntBits( extraAlpha ) : 0 );
		result = 31 * result + ( fillEnabled ? 1 : 0 );
		result = 31 * result + ( fillColor != null ? fillColor.hashCode() : 0 );
		result = 31 * result + ( fillLightingEnabled ? 1 : 0 );
		result = 31 * result + ( strokeEnabled ? 1 : 0 );
		result = 31 * result + ( strokeColor != null ? strokeColor.hashCode() : 0 );
		result = 31 * result + ( strokeWidth != +0.0f ? Float.floatToIntBits( strokeWidth ) : 0 );
		result = 31 * result + ( strokeLightingEnabled ? 1 : 0 );
		result = 31 * result + ( vertexEnabled ? 1 : 0 );
		result = 31 * result + ( vertexColor != null ? vertexColor.hashCode() : 0 );
		result = 31 * result + ( vertexSize != +0.0f ? Float.floatToIntBits( vertexSize ) : 0 );
		result = 31 * result + ( vertexLightingEnabled ? 1 : 0 );
		result = 31 * result + ( backfaceCullingEnabled ? 1 : 0 );
		return result;
	}
}
