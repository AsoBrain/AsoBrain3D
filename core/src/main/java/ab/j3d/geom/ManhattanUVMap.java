/* $Id$
 * ====================================================================
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2012 Peter S. Heijnen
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
package ab.j3d.geom;

import java.util.*;

import ab.j3d.*;
import ab.j3d.appearance.*;
import org.jetbrains.annotations.*;

/**
 * Defines a UV-mapping that derives the u-coordinate from the Manhattan
 * distance to a fixed point, while the v-coordinate is derived from the
 * z-coordinate.
 *
 * @see     <a href="http://mathworld.wolfram.com/TaxicabMetric.html">
 *          Taxicab Metric from Wolfram MathWorld</a>
 *
 * @author  G. Meinders
 * @version $Revision$ $Date$
 */
public class ManhattanUVMap
	implements UVMap
{
	/**
	 * Transforms model units to UV coordinates.
	 */
	@NotNull
	private final Matrix3D transform;

	/**
	 * Constructs a new UV-map based on the Manhattan-distance from each mapped
	 * point to the given origin.
	 *
	 * @param   modelUnits  Size of a model unit in meters.
	 * @param   origin      Starting point for distance calculations.
	 */
	public ManhattanUVMap( double modelUnits, Vector3D origin )
	{
		transform = new Matrix3D(
			modelUnits, modelUnits, 0.0       , -modelUnits * ( origin.x + origin.y ),
			0.0       , 0.0       , modelUnits, -modelUnits * origin.y,
			0.0       , 0.0       , 1.0       , 0.0 );
	}

	public float[] generate( @Nullable TextureMap textureMap, @NotNull List<? extends Vector3D> vertexCoordinates, @Nullable int[] vertexIndices, boolean flipTexture )
	{
		int vertexCount = ( vertexIndices != null ) ? vertexIndices.length : vertexCoordinates.size();

		float[] result = new float[ vertexCount * 2 ];

		float scaleU;
		float scaleV;

		if ( ( textureMap != null ) && ( textureMap.getPhysicalWidth() > 0.0f ) && ( textureMap.getPhysicalHeight() > 0.0f ) )
		{
			scaleU = 1.0f / textureMap.getPhysicalWidth();
			scaleV = 1.0f / textureMap.getPhysicalHeight();
		}
		else
		{
			scaleU = 1.0f;
			scaleV = 1.0f;
		}

		int j = 0;
		for ( int i = 0; i < vertexCount; i++ )
		{
			Vector3D vertex = vertexCoordinates.get( ( vertexIndices != null ) ? vertexIndices[ i ] : i );

			float tx = (float)transform.transformX( vertex );
			float ty = (float)transform.transformY( vertex );

			result[ j++ ] = flipTexture ? ty * scaleU : tx * scaleU;
			result[ j++ ] = flipTexture ? tx * scaleV : ty * scaleV;
		}

		return result;
	}

	public void generate( @NotNull Vector2f result, @Nullable TextureMap textureMap, @NotNull Vector3D point, @NotNull Vector3D normal, boolean flipTexture )
	{
		float scaleU;
		float scaleV;

		if ( ( textureMap != null ) && ( textureMap.getPhysicalWidth() > 0.0f ) && ( textureMap.getPhysicalHeight() > 0.0f ) )
		{
			scaleU = 1.0f / textureMap.getPhysicalWidth();
			scaleV = 1.0f / textureMap.getPhysicalHeight();
		}
		else
		{
			scaleU = 1.0f;
			scaleV = 1.0f;
		}

		float tx = (float)transform.transformX( point );
		float ty = (float)transform.transformY( point );

		result.set( scaleU * ( flipTexture ? ty : tx ), scaleV * ( flipTexture ? tx : ty ) );
	}

	public UVGenerator getGenerator( @Nullable TextureMap textureMap, @NotNull Vector3D normal, boolean flipTexture )
	{
		Matrix3D uvTransform;

		double scaleU = 1.0;
		double scaleV = 1.0;

		if ( textureMap != null )
		{
			float physicalWidth = textureMap.getPhysicalWidth();
			float physicalHeight = textureMap.getPhysicalHeight();

			if ( ( physicalWidth > 0.0f ) && ( physicalHeight > 0.0f ) )
			{
				scaleU = 1.0 / physicalWidth;
				scaleV = 1.0 / physicalHeight;
			}
		}

		if ( flipTexture )
		{
			uvTransform = new Matrix3D( transform.yx * scaleU, transform.yy * scaleU, transform.yz * scaleU, transform.yo * scaleU,
			                            transform.xx * scaleV, transform.xy * scaleV, transform.xz * scaleV, transform.xo * scaleV, 0.0, 0.0, 0.0, 0.0 );
		}
		else
		{
			uvTransform = new Matrix3D( transform.xx * scaleU, transform.xy * scaleU, transform.xz * scaleU, transform.xo * scaleU,
			                            transform.yx * scaleV, transform.yy * scaleV, transform.yz * scaleV, transform.yo * scaleV, 0.0, 0.0, 0.0, 0.0 );
		}

		return new TransformUVGenerator( uvTransform );
	}

	@Override
	public boolean equals( Object obj )
	{
		boolean result;

		if ( obj == this )
		{
			result = true;
		}
		else if ( obj instanceof ManhattanUVMap )
		{
			ManhattanUVMap other = (ManhattanUVMap)obj;
			result = transform.equals( other.transform );
		}
		else
		{
			result = false;
		}

		return result;
	}

	@Override
	public int hashCode()
	{
		return transform.hashCode();
	}

}
