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
 * Defines a planar UV-mapping.
 *
 * @author  G. Meinders
 * @version $Revision$ $Date$
 */
public class PlanarUVMap
	implements UVMap
{
	/**
	 * Scale applied to model coordinates when calculating the texture
	 * U-coordinates.
	 */
	private float scaleU;

	/**
	 * Scale applied to model coordinates when calculating the texture
	 * V-coordinates.
	 */
	private float scaleV;

	/**
	 * Transforms plane coordinates to model coordinates in model units.
	 */
	@NotNull
	private Matrix3D plane2wcs;

	/**
	 * Constructs a new planar UV-map parallel to the XY-plane, with its UV
	 * origin at the spatial origin.
	 *
	 * @param   scale   Scale of the UV-map.
	 */
	public PlanarUVMap( double scale )
	{
		this( scale, Matrix3D.IDENTITY );
	}

	/**
	 * Constructs a new planar UV-map perpendicular to the given normal, with
	 * its UV origin at the spatial origin.
	 *
	 * @param   scale   Scale of the UV-map.
	 * @param   normal  Normal vector indicating the orientation of the
	 *                  plane.
	 */
	public PlanarUVMap( double scale, Vector3D normal )
	{
		this( scale, Vector3D.ZERO, normal );
	}

	/**
	 * Constructs a new planar UV-map perpendicular to the given normal, with
	 * its origin at the given position.
	 *
	 * @param   scale   Scale of the UV-map.
	 * @param   origin  Spatial coordinate of the UV-origin.
	 * @param   normal  Normal vector indicating the orientation of the
	 *                  plane.
	 */
	public PlanarUVMap( double scale, Vector3D origin, Vector3D normal )
	{
		this( scale, Matrix3D.getPlaneTransform( origin, normal, true ) );
	}

	/**
	 * Constructs a new planar UV-map parallel to the XY-plane defined by the
	 * given transformation.
	 *
	 * @param   scale       Scale of the UV-map.
	 * @param   plane2wcs   Transform plane to world coordinates.
	 */
	public PlanarUVMap( double scale, Matrix3D plane2wcs )
	{
		this( (float)scale, (float)scale, plane2wcs );
	}

	/**
	 * Constructs a new planar UV-map parallel to the XY-plane.
	 *
	 * @param   scaleU      Scale of the UV-map in the U-direction.
	 * @param   scaleV      Scale of the UV-map in the V-direction.
	 */
	public PlanarUVMap( float scaleU, float scaleV )
	{
		this( scaleU, scaleV, Matrix3D.IDENTITY );
	}

	/**
	 * Constructs a new planar UV-map parallel to the XY-plane defined by the
	 * given transformation.
	 *
	 * @param   scaleU      Scale of the UV-map in the U-direction.
	 * @param   scaleV      Scale of the UV-map in the V-direction.
	 * @param   plane2wcs   Transform plane to world coordinates.
	 */
	public PlanarUVMap( float scaleU, float scaleV, @NotNull Matrix3D plane2wcs )
	{
		this.scaleU = scaleU;
		this.scaleV = scaleV;
		this.plane2wcs = plane2wcs;
	}

	/**
	 * Returns the scale of the UV-map in the U-direction.
	 *
	 * @return  Scale of the UV-map in the U-direction.
	 */
	public float getScaleU()
	{
		return scaleU;
	}

	/**
	 * Sets the scale of the UV-map in the U-direction.
	 *
	 * @param   scaleU  Scale of the UV-map in the U-direction.
	 */
	public void setScaleU( float scaleU )
	{
		this.scaleU = scaleU;
	}

	/**
	 * Returns the scale of the UV-map in the V-direction.
	 *
	 * @return  Scale of the UV-map in the V-direction.
	 */
	public float getScaleV()
	{
		return scaleV;
	}

	/**
	 * Sets the scale of the UV-map in the V-direction.
	 *
	 * @param   scaleV  Scale of the UV-map in the V-direction.
	 */
	public void setScaleV( float scaleV )
	{
		this.scaleV = scaleV;
	}

	/**
	 * Returns the matrix that transforms plane coordinates to model
	 * coordinates. No scaling is performed by the matrix.
	 *
	 * @return  Plane to world coordinate transformation matrix.
	 */
	@NotNull
	public Matrix3D getPlane2wcs()
	{
		return plane2wcs;
	}

	/**
	 * Sets the matrix that transforms plane coordinates to model coordinates.
	 * No scaling is performed by the matrix.
	 *
	 * @param   plane2wcs   Plane to world coordinate transformation matrix.
	 */
	public void setPlane2wcs( @NotNull Matrix3D plane2wcs )
	{
		this.plane2wcs = plane2wcs;
	}

	public float[] generate( @Nullable TextureMap textureMap, @NotNull List<? extends Vector3D> vertexCoordinates, @Nullable int[] vertexIndices, boolean flipTexture )
	{
		int vertexCount = ( vertexIndices != null ) ? vertexIndices.length : vertexCoordinates.size();

		float[] result = new float[ vertexCount * 2 ];

		Matrix3D plane2wcs = this.plane2wcs;

		float scaleU;
		float scaleV;

		if ( ( textureMap != null ) && ( textureMap.getPhysicalWidth() > 0.0f ) && ( textureMap.getPhysicalHeight() > 0.0f ) )
		{
			scaleU = this.scaleU / textureMap.getPhysicalWidth();
			scaleV = this.scaleV / textureMap.getPhysicalHeight();
		}
		else
		{
			scaleU = this.scaleU;
			scaleV = this.scaleV;
		}

		int j = 0;
		for ( int i = 0 ; i < vertexCount; i++ )
		{
			Vector3D vertex = vertexCoordinates.get( ( vertexIndices != null ) ? vertexIndices[ i ] : i );

			float tx = (float)plane2wcs.inverseTransformX( vertex );
			float ty = (float)plane2wcs.inverseTransformY( vertex );

			result[ j++ ] = flipTexture ? ty * scaleU : tx * scaleU;
			result[ j++ ] = flipTexture ? tx * scaleV : ty * scaleV;
		}

		return result;
	}

	public void generate( @NotNull Vector2f result, @Nullable TextureMap textureMap, @NotNull Vector3D point, @NotNull Vector3D normal, boolean flipTexture )
	{
		Matrix3D plane2wcs = this.plane2wcs;

		float scaleU;
		float scaleV;

		if ( ( textureMap != null ) && ( textureMap.getPhysicalWidth() > 0.0f ) && ( textureMap.getPhysicalHeight() > 0.0f ) )
		{
			scaleU = this.scaleU / textureMap.getPhysicalWidth();
			scaleV = this.scaleV / textureMap.getPhysicalHeight();
		}
		else
		{
			scaleU = this.scaleU;
			scaleV = this.scaleV;
		}

		float tx = (float)plane2wcs.inverseTransformX( point );
		float ty = (float)plane2wcs.inverseTransformY( point );

		result.set( ( flipTexture ? ty : tx ) * scaleU, ( flipTexture ? tx : ty ) * scaleV );
	}

	public UVGenerator getGenerator( @Nullable TextureMap textureMap, @NotNull Vector3D normal, boolean flipTexture )
	{
		Matrix3D plane2wcs = this.plane2wcs;
		double scaleU = this.scaleU;
		double scaleV = this.scaleV;

		if ( textureMap != null )
		{
			float physicalWidth = textureMap.getPhysicalWidth();
			float physicalHeight = textureMap.getPhysicalHeight();

			if ( ( physicalWidth > 0.0f ) && ( physicalHeight > 0.0f ) )
			{
				scaleU /= physicalWidth;
				scaleV /= physicalHeight;
			}
		}

		Matrix3D uvTransform;

		if ( flipTexture )
		{
			uvTransform = new Matrix3D( plane2wcs.xy * scaleU, plane2wcs.yy * scaleU, plane2wcs.zy * scaleU, plane2wcs.inverseYo() * scaleU,
			                            plane2wcs.xx * scaleV, plane2wcs.yx * scaleV, plane2wcs.zx * scaleV, plane2wcs.inverseXo() * scaleV, 0.0, 0.0, 0.0, 0.0 );
		}
		else
		{
			uvTransform = new Matrix3D( plane2wcs.xx * scaleU, plane2wcs.yx * scaleU, plane2wcs.zx * scaleU, plane2wcs.inverseXo() * scaleU,
			                            plane2wcs.xy * scaleV, plane2wcs.yy * scaleV, plane2wcs.zy * scaleV, plane2wcs.inverseYo() * scaleV, 0.0, 0.0, 0.0, 0.0 );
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
		else if ( obj instanceof PlanarUVMap )
		{
			PlanarUVMap other = (PlanarUVMap)obj;
			result = ( scaleU == other.scaleU ) &&
			         ( scaleV == other.scaleV ) &&
			         plane2wcs.equals( other.plane2wcs );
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
		return Float.floatToIntBits( scaleU ) ^
		       Float.floatToIntBits( scaleV ) ^
		       plane2wcs.hashCode();
	}


}
