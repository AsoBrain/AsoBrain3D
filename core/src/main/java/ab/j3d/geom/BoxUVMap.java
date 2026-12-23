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
 * Defines a box UV-mapping.
 *
 * @author  G. Meinders
 * @version $Revision$ $Date$
 */
public class BoxUVMap
	implements UVMap
{
	/** Left map index.   */ public static final int LEFT   = 0;
	/** Right map index.  */ public static final int RIGHT  = 1;
	/** Front map index.  */ public static final int FRONT  = 2;
	/** Back map index.   */ public static final int BACK   = 3;
	/** Bottom map index. */ public static final int BOTTOM = 4;
	/** Top map index.    */ public static final int TOP    = 5;

	/**
	 * Transforms box to world coordinates.
	 */
	@NotNull
	private final Matrix3D box2wcs;

	/**
	 * UV maps used to map the sides.
	 */
	private final PlanarUVMap[] maps;

	/**
	 * Texture flipping for each map.
	 */
	private final boolean[] flips;

	/**
	 * Construct new UV-map that applies a uniform box mapping.
	 *
	 * @param   modelUnits  Size of a model unit in meters.
	 */
	public BoxUVMap( double modelUnits )
	{
		this( modelUnits, Matrix3D.IDENTITY );
	}

	/**
	 * Construct new UV-map that applies a uniform box mapping with the
	 * UV-origin located at the given spatial coordinates.
	 *
	 * @param   modelUnits  Size of a model unit in meters.
	 * @param   origin      Location of the UV-origin in spatial coordinates.
	 */
	public BoxUVMap( double modelUnits, Vector3D origin )
	{
		this( modelUnits, Matrix3D.getTranslation( origin.getX(), origin.getY(), origin.getZ() ) );
	}

	/**
	 * Construct new UV-map that applies a uniform box mapping with the
	 * specified box coordinate system.
	 *
	 * @param   modelUnits  Size of a model unit in meters.
	 * @param   box2wcs   Transforms spatial to box coordinates.
	 */
	public BoxUVMap( double modelUnits, @NotNull Matrix3D box2wcs )
	{
		this( modelUnits, box2wcs, false, false, false, false, false, false );
	}

	/**
	 * Construct new UV-map that applies a uniform box mapping with the
	 * specified box coordinate system.
	 *
	 * @param   modelUnits  Size of a model unit in meters.
	 * @param   box2wcs     Transforms box to world coordinates.
	 * @param   flipLeft    Flip left texture direction.
	 * @param   flipRight   Flip right texture direction.
	 * @param   flipFront   Flip front texture direction.
	 * @param   flipBack    Flip right texture direction.
	 * @param   flipTop     Flip top texture direction.
	 * @param   flipBottom  Flip bottom texture direction.
	 */
	public BoxUVMap( double modelUnits, @NotNull Matrix3D box2wcs, boolean flipLeft, boolean flipRight, boolean flipFront, boolean flipBack, boolean flipTop, boolean flipBottom )
	{
		PlanarUVMap[] maps = new PlanarUVMap[ 6 ];
		boolean[] flips = new boolean[ 6 ];

		maps[ LEFT ] = new PlanarUVMap( modelUnits, new Matrix3D(
			-box2wcs.xy,  box2wcs.xz, -box2wcs.xx, box2wcs.xo,     // [  0,  0, -1 ]
			-box2wcs.yy,  box2wcs.yz, -box2wcs.yx, box2wcs.yo,     // [ -1,  0,  0 ] * box2wcs
			-box2wcs.zy,  box2wcs.zz, -box2wcs.zx, box2wcs.zo ) ); // [  0,  1,  0 ]

		flips[ LEFT ] = flipLeft;

		maps[ RIGHT ] = new PlanarUVMap( modelUnits, new Matrix3D(
			 box2wcs.xy,  box2wcs.xz,  box2wcs.xx, box2wcs.xo,     // [ 0,  0,  1 ]
			 box2wcs.yy,  box2wcs.yz,  box2wcs.yx, box2wcs.yo,     // [ 1,  0,  0 ] * box2wcs
			 box2wcs.zy,  box2wcs.zz,  box2wcs.zx, box2wcs.zo ) ); // [ 0,  1,  0 ]

		flips[ RIGHT ] = flipRight;

		maps[ FRONT ] = new PlanarUVMap( modelUnits, new Matrix3D(
			 box2wcs.xx,  box2wcs.xz, -box2wcs.xy, box2wcs.xo,    // [ 1,  0,  0 ]
			 box2wcs.yx,  box2wcs.yz, -box2wcs.yy, box2wcs.yo,    // [ 0,  0, -1 ] * box2wcs
			 box2wcs.zx,  box2wcs.zz, -box2wcs.zy, box2wcs.zo ) ); // [ 0,  1,  0 ]

		flips[ FRONT ] = flipFront;

		maps[ BACK ] = new PlanarUVMap( modelUnits, new Matrix3D(
			-box2wcs.xx,  box2wcs.xz,  box2wcs.xy, box2wcs.xo,     // [ -1,  0,  0 ]
			-box2wcs.yx,  box2wcs.yz,  box2wcs.yy, box2wcs.yo,     // [  0,  0,  1 ] * box2wcs
			-box2wcs.zx,  box2wcs.zz,  box2wcs.zy, box2wcs.zo ) ); // [  0,  1,  0 ]

		flips[ BACK ] = flipBack;

		maps[ BOTTOM ] = new PlanarUVMap( modelUnits, new Matrix3D(
			-box2wcs.xx,  box2wcs.xy, -box2wcs.xz, box2wcs.xo,     // [ -1,  0,  0 ]
			-box2wcs.yx,  box2wcs.yy, -box2wcs.yz, box2wcs.yo,     // [  0,  1,  0 ] * box2wcs
			-box2wcs.zx,  box2wcs.zy, -box2wcs.zz, box2wcs.zo ) ); // [  0,  0, -1 ]

		flips[ BOTTOM ] = flipBottom;

		maps[ TOP ] = new PlanarUVMap( modelUnits, box2wcs );

		flips[ TOP ] = flipTop;

		this.box2wcs = box2wcs;
		this.maps = maps;
		this.flips = flips;
	}

	/**
	 * Returns the planar UV-map for one of the sides of the box.
	 *
	 * @param   side    Side to get the UV-map for. See constants.
	 *
	 * @return  Planar UV-map for the specified side.
	 */
	public PlanarUVMap getSide( int side )
	{
		if ( ( side < 0 ) || ( side >= maps.length ) )
		{
			throw new IllegalArgumentException( "side: " + side );
		}
		return maps[ side ];
	}

	public float[] generate( @Nullable TextureMap textureMap, @NotNull List<? extends Vector3D> vertexCoordinates, @Nullable int[] vertexIndices, boolean flipTexture )
	{
		int map = getTargetMap( vertexCoordinates, vertexIndices );
		return maps[ map ].generate( textureMap, vertexCoordinates, vertexIndices, flips[ map ] ^ flipTexture );
	}

	public void generate( @NotNull Vector2f result, @Nullable TextureMap textureMap, @NotNull Vector3D wcsPoint, @NotNull Vector3D normal, boolean flipTexture )
	{
		int map = getTargetMap( normal );
		maps[ map ].generate( result, textureMap, wcsPoint, normal, flips[ map ] ^ flipTexture );
	}

	public UVGenerator getGenerator( @Nullable TextureMap textureMap, @NotNull Vector3D normal, boolean flipTexture )
	{
		int map = getTargetMap( normal );
		return maps[ map ].getGenerator( textureMap, normal, flips[ map ] ^ flipTexture );
	}

	/**
	 * Try to determine the face normal and use it to choose the target map.
	 *
	 * Note that this assumes that the given indices represent a single face.
	 *
	 * @param   vertexCoordinates   Vertex coordinates, as xyz-triplets.
	 * @param   vertexIndices       Indices for all vertices in the face.
	 *
	 * @return  Target map.
	 */
	private int getTargetMap( @NotNull List<? extends Vector3D> vertexCoordinates, @Nullable int[] vertexIndices )
	{
		int result;

		if ( vertexIndices != null )
		{
			if ( vertexIndices.length >= 3 )
			{
				Vector3D p0 = vertexCoordinates.get( vertexIndices[ 0 ] );
				Vector3D p1 = vertexCoordinates.get( vertexIndices[ 1 ] );
				Vector3D p2 = vertexCoordinates.get( vertexIndices[ 2 ] );

				result = getTargetMap( Vector3D.cross( p0.x - p1.x, p0.y - p1.y, p0.z - p1.z, p2.x - p1.x, p2.y - p1.y, p2.z - p1.z ) );
			}
			else
			{
				result = 0;
			}
		}
		else
		{
			if ( vertexCoordinates.size() >= 3 )
			{
				Vector3D p0 = vertexCoordinates.get( 0 );
				Vector3D p1 = vertexCoordinates.get( 1 );
				Vector3D p2 = vertexCoordinates.get( 2 );

				result = getTargetMap( Vector3D.cross( p0.x - p1.x, p0.y - p1.y, p0.z - p1.z, p2.x - p1.x, p2.y - p1.y, p2.z - p1.z ) );
			}
			else
			{
				result = 0;
			}
		}


		return result;
	}

	/**
	 * Get target map based on the specified normal vector. The normal vector is
	 * rotated using the
	 *
	 * @param   normal  Normal vector (does not need to be normalized).
	 *
	 * @return  Target map.
	 */
	private int getTargetMap( Vector3D normal )
	{
		Vector3D boxNormal = box2wcs.inverseRotate( normal );

		boolean negX = ( boxNormal.x < 0.0 );
		boolean negY = ( boxNormal.y < 0.0 );
		boolean negZ = ( boxNormal.z < 0.0 );
		double  absX = negX ? -boxNormal.x : boxNormal.x;
		double  absY = negY ? -boxNormal.y : boxNormal.y;
		double  absZ = negZ ? -boxNormal.z : boxNormal.z;

		return ( absZ >= absX ) ? ( absZ >= absY ) ? negZ ? BOTTOM : TOP
		                                           : negY ? FRONT : BACK
		                        : ( absX >= absY ) ? negX ? LEFT : RIGHT
		                                           : negY ? FRONT : BACK;
	}

	@Override
	public boolean equals( Object obj )
	{
		boolean result;

		if ( obj == this )
		{
			result = true;
		}
		else if ( obj instanceof BoxUVMap )
		{
			BoxUVMap other = (BoxUVMap)obj;
			result = Arrays.equals( flips, other.flips ) &&
			         box2wcs.equals( other.box2wcs ) &&
			         Arrays.equals( maps, other.maps );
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
		return box2wcs.hashCode() ^
		       Arrays.hashCode( flips ) ^
		       Arrays.hashCode( maps );
	}
}
