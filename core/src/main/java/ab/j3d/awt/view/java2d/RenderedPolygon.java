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
package ab.j3d.awt.view.java2d;

import org.jspecify.annotations.*;
import java.awt.*;

import ab.j3d.*;
import ab.j3d.appearance.*;
import ab.j3d.model.*;
import ab.j3d.view.*;

/**
 * The <code>RenderedPolygon</code> class extends the {@link Polygon} features
 * with rendering properties for 3D face projected on a 2D surface.
 *
 * @author  Peter S. Heijnen
 * @version $Revision$ $Date$
 */
public class RenderedPolygon
	extends Polygon
{
	/**
	 * Object for which the polygon was defined.
	 */
	public @Nullable Object3D object;

	/**
	 * Material applied to this face.
	 *
	 * @see     FaceGroup#getAppearance()
	 */
	public @Nullable Appearance appearance;

	/**
	 * The total number of vertices in polygon.
	 */
	public final int vertexCount;

	/**
	 * Array of projected X coordinates. The number of elements matches the
	 * {@link #vertexCount} field, and the {@link #xpoints} field must always
	 * remain the same as this field.
	 */
	public final int[] projectedX;

	/**
	 * Array of projected Y coordinates. The number of elements matches the
	 * {@link #vertexCount} field, and the {@link #xpoints} field must always
	 * remain the same as this field.
	 */
	public final int[] projectedY;

	/**
	 * Array with X coordinates of points in view space.
	 */
	public final double[] viewX;

	/**
	 * Array with Y coordinates of points in view space.
	 */
	public final double[] viewY;

	/**
	 * Array with Z coordinates of points in view space.
	 */
	public final double[] viewZ;

	/**
	 * Flag to indicate that the polygon is back facing.
	 */
	public boolean backface;

	/**
	 * X component of face's plane normal in view space.
	 * <p />
	 * Any point (x,y,z,) on the face's plane satifies the plane equation:
	 * <pre>  (x,y,z) &#183; ({@link #planeNormalX},{@link #planeNormalY},{@link #planeNormalZ}) = {@link #planeConstant}</pre>
	 */
	public double planeNormalX;

	/**
	 * Y component of face's plane normal in view space.
	 * <p />
	 * Any point (x,y,z,) on the face's plane satifies the plane equation:
	 * <pre>  (x,y,z) &#183; ({@link #planeNormalX},{@link #planeNormalY},{@link #planeNormalZ}) = {@link #planeConstant}</pre>
	 */
	public double planeNormalY;

	/**
	 * Z component of face's plane normal in view space.
	 * <p />
	 * Any point (x,y,z,) on the face's plane satifies the plane equation:
	 * <pre>  (x,y,z) &#183; ({@link #planeNormalX},{@link #planeNormalY},{@link #planeNormalZ}) = {@link #planeConstant}</pre>
	 */
	public double planeNormalZ;

	/**
	 * Plane constant of face in view space.
	 * <p />
	 * Any point (x,y,z,) on the face's plane satifies the plane equation:
	 * <pre>  (x,y,z) &#183; ({@link #planeNormalX},{@link #planeNormalY},{@link #planeNormalZ}) = {@link #planeConstant}</pre>
	 */
	public double planeConstant;

	/**
	* The smallest of all the x values of this polygon.
	*/
	public int minImageX;

	/**
	* The largest of all the x values of this polygon.
	*/
	public int maxImageX;

	/**
	* The smallest of all the y values of this polygon.
	*/
	public int minImageY;

	/**
	* The largest of all the y values of this polygon.
	*/
	public int maxImageY;

	/**
	 * The smallest of all the z values of this polygon.
	 */
	public double minViewZ;

	/**
	 * The largest of all the z values of this polygon.
	 */
	public double maxViewZ;

	/**
	 * Debugging variable. Not for other uses. Should be removed once
	 * {@link RenderQueue} works properly.
	 */
	public String name = "";

	/**
	 * Debugging variable. Not for other uses. Should be removed once
	 * {@link RenderQueue} works properly.
	 */
	public String text = "";

	/**
	 * Construct polygon.
	 *
	 * @param   vertexCount     Desired number of vertices in polygon.
	 */
	RenderedPolygon( int vertexCount )
	{
		this( vertexCount, new int[ vertexCount ], new int[ vertexCount ] );
	}

	/**
	 * Private constructor for polygon. Created for efficiency related to
	 * array allocation in the {@link Polygon#Polygon(int[],int[],int)}
	 * constructor.
	 *
	 * @param   vertexCount     Desired number of vertices in polygon.
	 * @param   projectedX      Newly created array for projected X coordinates.
	 * @param   projectedY      Newly created array for projected Y coordinates.
	 */
	private RenderedPolygon( int vertexCount, int[] projectedX, int[] projectedY )
	{
		super( projectedX, projectedY, 0 );

		object              = null;
		this.vertexCount         = vertexCount;

		viewX = new double[ vertexCount ];
		viewY = new double[ vertexCount ];
		viewZ = new double[ vertexCount ];

		this.projectedX = projectedX;
		this.projectedY = projectedY;

		planeNormalX  = 0.0;
		planeNormalY  = 0.0;
		planeNormalZ  = 1.0;
		planeConstant = 0.0;
		backface      = false;

		minImageX = 0;
		maxImageX = 0;
		minImageY = 0;
		maxImageY = 0;
		minViewZ = 0.0;
		maxViewZ = 0.0;

		appearance = null;

		xpoints = projectedX;
		ypoints = projectedY;
		npoints = vertexCount;
	}

	/**
	 * Initialize polygon with face properties.
	 *
	 * @param   object2view     Transforms object to view coordinates.
	 * @param   projector       Projects view coordinates on image plate (pixels).
	 * @param   object          Object to get face from.
	 * @param   faceGroup       Face group containing the face.
	 * @param   face            Face to initialize polygon with.
	 * @param   vertexIndices   Convex face vertices.
	 */
	public void initialize( Matrix3D object2view, @Nullable Projector projector, Object3D object, FaceGroup faceGroup, Face3D face, int[] vertexIndices )
	{
		int      pointCount = vertexCount;

		if ( ( xpoints != projectedX ) || ( ypoints != projectedY ) || ( npoints != pointCount ) )
		{
			throw new IllegalStateException();
		}

		if ( pointCount < 3 || vertexIndices.length != pointCount )
		{
			throw new IllegalArgumentException();
		}

		int    minImageX = Integer.MAX_VALUE;
		int    maxImageX = Integer.MIN_VALUE;
		int    minImageY = Integer.MAX_VALUE;
		int    maxImageY = Integer.MIN_VALUE;
		double minViewZ = Double.POSITIVE_INFINITY;
		double maxViewZ = Double.NEGATIVE_INFINITY;

		int[] projectedPoint = new int[ 2 ];

		for ( int vertexIndex = 0 ; vertexIndex < pointCount ; vertexIndex++ )
		{
			Vertex3D vertex = face.getVertex( vertexIndices[ vertexIndex ] );
			Vector3D oPoint = vertex.point;

			double x = object2view.transformX( oPoint );
			double y = object2view.transformY( oPoint );
			double z = object2view.transformZ( oPoint );

			viewX[ vertexIndex ] = x;
			viewY[ vertexIndex ] = y;
			viewZ[ vertexIndex ] = z;

			minViewZ = z < minViewZ ? z : minViewZ;
			maxViewZ = z > maxViewZ ? z : maxViewZ;

			if ( projector != null )
			{
				projector.project( projectedPoint, 0, x, y, z );
				int projX = projectedPoint[ 0 ];
				int projY = projectedPoint[ 1 ];

				projectedX[ vertexIndex ] = projX;
				projectedY[ vertexIndex ] = projY;

				minImageX = projX < minImageX ? projX : minImageX;
				maxImageX = projX > maxImageX ? projX : maxImageX;
				minImageY = projY < minImageY ? projY : minImageY;
				maxImageY = projY > maxImageY ? projY : maxImageY;
			}
		}

		Vector3D faceNormal = face.getNormal();
		double  planeNormalX  = object2view.rotateX( faceNormal );
		double  planeNormalY  = object2view.rotateY( faceNormal );
		double  planeNormalZ  = object2view.rotateZ( faceNormal );
		double  planeConstant = planeNormalX * viewX[ 0 ] + planeNormalY * viewY[ 0 ] + planeNormalZ * viewZ[ 0 ];
		boolean backface  =  ( ( ( projectedX[ 0 ] - projectedX[ 1 ] ) * ( projectedY[ 2 ] - projectedY[ 1 ] ) - ( projectedY[ 0 ] - projectedY[ 1 ] ) * ( projectedX[ 2 ] - projectedX[ 1 ] ) ) >= 0 );

		this.object = object;
		this.planeNormalX = planeNormalX;
		this.planeNormalY = planeNormalY;
		this.planeNormalZ = planeNormalZ;
		this.planeConstant = planeConstant;
		this.backface = backface;
		this.minImageX = minImageX;
		this.maxImageX = maxImageX;
		this.minImageY = minImageY;
		this.maxImageY = maxImageY;
		this.minViewZ = minViewZ;
		this.maxViewZ = maxViewZ;
		appearance = faceGroup.getAppearance();
	}

	/**
	 * Release polygon for reuse.
	 */
	void destroy()
	{
		invalidate();
		object   = null;
		appearance = null;
	}

	/**
	 * Test if polygon is in view volume.
	 *
	 * @param   imageWidth      Width of image.
	 * @param   imageHeight     Height of image.
	 *
	 * @return  <code>true</code> if polygon is (possibly) in view volume;
	 *          <code>false</code> if polygon is (surely) outside view volume.
	 */
	public boolean inViewVolume( int imageWidth, int imageHeight )
	{
		return ( minImageX < imageWidth ) && ( maxImageX >= 0 ) && ( minImageY < imageHeight ) && ( maxImageY >= 0 );
	}

	/**
	 * Test if this is a back face.
	 *
	 * @return  <code>true</code> if this is a backface;
	 *          <code>false</code> if this is not a (back)face.
	 */
	public boolean isBackface()
	{
		return backface;
	}

	/**
	 * Get the estimated surface area factor of this rendered polygon.
	 * <p />
	 * This method does not return a estimated surface size, but only
	 * a factor which can be used to i.e. determine the polygon that has
	 * potentially the greatest surface area from a list of polygons.
	 *
	 * @return  The estimated surface area factor of this rendered polygon.
	 *
	 * @see     BSPTree#getPartitionPlane
	 */
	public double getEstimatedSurfaceAreaFactor()
	{
		double x1 = viewX[ 1 ] - viewX[ 0 ];
		double x2 = viewX[ 2 ] - viewX[ 1 ];
		double y1 = viewY[ 1 ] - viewY[ 0 ];
		double y2 = viewY[ 2 ] - viewY[ 1 ];
		double z1 = viewZ[ 1 ] - viewZ[ 0 ];
		double z2 = viewZ[ 2 ] - viewZ[ 1 ];

		double d1   = ( x1 * x1 ) + ( y1 * y1 ) + ( z1 * z1 );
		double d2   = ( x2 * x2 ) + ( y2 * y2 ) + ( z2 * z2 );

		return d1 * d2;
	}

	/**
	 * Returns a string with the values of all fields of this
	 * {@link RenderedPolygon}. This string is formatted along multiple lines.
	 *
	 * @return string with the values of all fields of this
	 *          {@link RenderedPolygon}.
	 */
	public String toFriendlyString()
	{
		var sb = new StringBuilder();

		sb.append(   "Object: "               ); sb.append( object.getTag() );
		sb.append( "\nAppearance: "           ); sb.append( appearance );
		sb.append( "\nNormal: "               ); sb.append( Vector3D.toFriendlyString( planeNormalX, planeNormalY, planeNormalZ ) );
		sb.append( "\nPlane constant: "       ); sb.append( planeConstant );
		sb.append( "\nBackface: "             ); sb.append( backface );

		sb.append( "\nCoordinates:" );
		for ( int i = 0; i < vertexCount; i++ )
		{
			sb.append( "\n\t" );
			sb.append( Vector3D.toFriendlyString( viewX[ i ], viewY[ i ], viewZ[ i ] ) );
			sb.append( '\n' );
		}

		sb.append( "Projected coordinates:" );
		for ( int i = 0 ; i < vertexCount ; i++ )
		{
			sb.append( "\n\t[ " );
			sb.append( projectedX[ i ] );
			sb.append( ", " );
			sb.append( projectedY[ i ] );
			sb.append( " ]\n" );
		}

		sb.append( "\nMinimum Z: " );
		sb.append( minViewZ );
		sb.append( "\nMaximum Z: " );
		sb.append( maxViewZ );

		sb.append( '\n' );

		return sb.toString();
	}
}
