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
	private boolean materialEnabled;

	/**
	 * Flag to indicate that lighting should be applied to rendering with
	 * appearance.
	 */
	private boolean materialLightingEnabled;

	/**
	 * Override original appearance with this one. This may be <code>null</code>
	 * to disable override.
	 */
	private @Nullable Appearance appearanceOverride;

	/**
	 * Extra alpha value for appearance. This can be used to make the appearance
	 * (partially) translucent.
	 */
	private float extraAlpha;

	/**
	 * Flag to indicate that filling is enabled.
	 */
	private boolean fillEnabled;

	/**
	 * Color to use for filling.
	 */
	private @Nullable Color4 fillColor = null;

	/**
	 * Flag to indicate that lighting should be applied to filling.
	 */
	private boolean fillLightingEnabled;

	/**
	 * Flag to indicate that stroke (outline) is enabled.
	 */
	private boolean strokeEnabled;

	/**
	 * Color to use for stroking.
	 */
	private @Nullable Color4 strokeColor;

	/**
	 * Width of strokes.
	 */
	private float strokeWidth;

	/**
	 * Flag to indicate that lighting should be applied to strokes.
	 */
	private boolean strokeLightingEnabled;

	/**
	 * Flag to indicate that vertex rendering is enabled.
	 */
	private boolean vertexEnabled;

	/**
	 * Color to use for vertices.
	 */
	private @Nullable Color4 vertexColor = null;

	/**
	 * Size of vertices.
	 */
	private float vertexSize;

	/**
	 * Flag to indicate that lighting should be applied to vertices.
	 */
	private boolean vertexLightingEnabled;

	/**
	 * Flag to indicate that backfaces should be culled.
	 */
	private boolean backfaceCullingEnabled;

	/**
	 * Construct default style. This is a 'realistic' setting.
	 */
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
	 * Check whether rendering with appearances is enabled.
	 *
	 * @return  <code>true</code> if rendering with appearances is enabled;
	 *          <code>false</code> otherwise.
	 */
	public boolean isMaterialEnabled()
	{
		return materialEnabled;
	}

	/**
	 * Enable/disable rendering with appearances.
	 *
	 * @param   enable  Enable vs. disable rendering with appearances.
	 */
	public void setMaterialEnabled( boolean enable )
	{
		materialEnabled = enable;
	}

	/**
	 * Check whether lighting is applied to rendering with appearance.
	 *
	 * @return  <code>true</code> if lighting is applied to rendering with appearance;
	 *          <code>false</code> otherwise.
	 */
	public boolean isMaterialLightingEnabled()
	{
		return materialLightingEnabled;
	}

	/**
	 * Enable/disable application of lighting to rendering with appearance.
	 *
	 * @param   enable  Enable vs. disable of lighting for appearance rendering.
	 */
	public void setMaterialLightingEnabled( boolean enable )
	{
		materialLightingEnabled = enable;
	}

	/**
	 * Get appearance override. The original appearance will be replaced with
	 * this one.
	 *
	 * @return  Appearance override;
	 *          <code>null</code> if disabled.
	 */
	public Appearance getAppearanceOverride()
	{
		return appearanceOverride;
	}

	/**
	 * Set appearance override. The original appearance will be replaced with
	 * this one. This may be <code>null</code> to disable override.
	 *
	 * @param   appearance    Appearance override (<code>null</code> to disable).
	 */
	public void setAppearanceOverride( Appearance appearance )
	{
		appearanceOverride = appearance;
	}

	/**
	 * Get extra alpha value for appearance.
	 *
	 * @return  Extra alpha value for appearance (0.0 = completely translucent;
	 *          1.0 = use unaltered alpha values from appearance).
	 * Extra alpha value for appearance. This can be used to make the appearance
	 * (partially) translucent.
	 */
	public float getExtraAlpha()
	{
		return extraAlpha;
	}

	/**
	 * Set extra alpha value for appearance. This can be used to make the appearance
	 * (partially) translucent.
	 *
	 * @param   alpha   Extra alpha value for appearance (0.0 = completely
	 *                  translucent; 1.0 = use unaltered alpha values from
	 *                  appearance).
	 */
	public void setExtraAlpha( float alpha )
	{
		extraAlpha = alpha;
	}

	/**
	 * Check whether filling is enabled.
	 *
	 * @return  <code>true</code> if filling is enabled;
	 *          <code>false</code> otherwise.
	 */
	public boolean isFillEnabled()
	{
		return fillEnabled;
	}

	/**
	 * Enable/disable that filling is enabled.
	 *
	 * @param   enable  Enable vs. disable filling is enabled.
	 */
	public void setFillEnabled( boolean enable )
	{
		fillEnabled = enable;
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
	 * Set color to use for filling.
	 *
	 * @param   color   Color to use for filling.
	 */
	public void setFillColor( Color4 color )
	{
		fillColor = color;
	}

	/**
	 * Check whether lighting is applied to filling.
	 *
	 * @return  <code>true</code> if lighting is applied to filling;
	 *          <code>false</code> otherwise.
	 */
	public boolean isFillLightingEnabled()
	{
		return fillLightingEnabled;
	}

	/**
	 * Enable/disable application of lighting to filling.
	 *
	 * @param   enable  Enable vs. disable lighting for filling.
	 */
	public void setFillLightingEnabled( boolean enable )
	{
		fillLightingEnabled =  enable;
	}

	/**
	 * Check whether stroke (outline) rendering is enabled.
	 *
	 * @return  <code>true</code> if stroke (outline) rendering is enabled;
	 *          <code>false</code> otherwise.
	 */
	public boolean isStrokeEnabled()
	{
		return strokeEnabled;
	}

	/**
	 * Enable/disable rendering of strokes (outlines).
	 *
	 * @param   enable  Enable vs. disable rendering of strokes (outline).
	 */
	public void setStrokeEnabled( boolean enable )
	{
		strokeEnabled = enable;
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
	 * Set color to use for strokes.
	 *
	 * @param   color   Color to use for strokes.
	 */
	public void setStrokeColor( Color4 color )
	{
		strokeColor = color;
	}

	/**
	 * Get width of strokes.
	 *
	 * @return  Width of strokes.
	 */
	public float getStrokeWidth()
	{
		return strokeWidth;
	}

	/**
	 * Set width of strokes.
	 *
	 * @param   width   Width of strokes.
	 */
	public void setStrokeWidth( float width )
	{
		strokeWidth = width;
	}

	/**
	 * Check whether lighting are applied to strokes.
	 *
	 * @return  <code>true</code> if lighting is applied to strokes;
	 *          <code>false</code> otherwise.
	 */
	public boolean isStrokeLightingEnabled()
	{
		return strokeLightingEnabled;
	}

	/**
	 * Enable/disable application of lighting to strokes.
	 *
	 * @param   enable  Enable vs. disable lighting for strokes.
	 */
	public void setStrokeLightingEnabled( boolean enable )
	{
		strokeLightingEnabled = enable;
	}

	/**
	 * Check whether vertex rendering is enabled.
	 *
	 * @return  <code>true</code> if vertex rendering is enabled;
	 *          <code>false</code> otherwise.
	 */
	public boolean isVertexEnabled()
	{
		return vertexEnabled;
	}

	/**
	 * Enable/disable vertex rendering.
	 *
	 * @param   enable  Enable vs. disable vertex rendering.
	 */
	public void setVertexEnabled( boolean enable )
	{
		vertexEnabled = enable;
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

	/**
	 * Set color to use for vertices.
	 *
	 * @param   color   Color to use for vertices.
	 */
	public void setVertexColor( Color4 color )
	{
		vertexColor = color;
	}

	/**
	 * Check whether lighting are applied to vertices.
	 *
	 * @return  <code>true</code> if lighting are applied to vertices.
	 */
	public boolean isVertexLightingEnabled()
	{
		return vertexLightingEnabled;
	}

	/**
	 * Enable/disable application of lighting to vertices.
	 *
	 * @param   enable  Enable vs. disable lighting for vertices.
	 */
	public void setVertexLightingEnabled( boolean enable )
	{
		vertexLightingEnabled = enable;
	}

	/**
	 * Get size of vertices.
	 *
	 * @return  Size of vertices.
	 */
	public float getVertexSize()
	{
		return vertexSize;
	}

	/**
	 * Set size of vertices.
	 *
	 * @param   size    Size of vertices.
	 */
	public void setVertexSize( float size )
	{
		vertexSize = size;
	}

	/**
	 * Check whether backfaces are culled.
	 *
	 * @return  <code>true</code> if backfaces are culled;
	 *          <code>false</code> otherwise.
	 */
	public boolean isBackfaceCullingEnabled()
	{
		return backfaceCullingEnabled;
	}

	/**
	 * Enable/disable backfaces culling.
	 *
	 * @param   enable  Enable vs. disable culling of backfaces.
	 */
	public void setBackfaceCullingEnabled( boolean enable )
	{
		backfaceCullingEnabled = enable;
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
