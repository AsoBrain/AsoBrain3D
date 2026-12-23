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
package ab.j3d.geom;

import org.jspecify.annotations.*;
import ab.j3d.*;

/**
 * Abstract implementation of {@link Triangle3D} interface.
 *
 * @author  Peter S. Heijnen
 * @version $Revision$ $Date$
 */
public abstract class AbstractTriangle3D
	implements Triangle3D
{
	/**
	 * Normal vector of triangle. Calculated on-demand by {@link #getNormal}.
	 */
	protected @Nullable Vector3D normal;

	/**
	 * Perimeter of triangle. Calculated on-demand by {@link #getPerimeter}.
	 */
	protected double perimeter;

	/**
	 * Area of triangle. Calculated on-demand by {@link #getArea}.
	 */
	protected double area;

	/**
	 * Average point of triangle. Calculated on-demand by {@link #getAveragePoint}.
	 */
	protected @Nullable Vector3D averagePoint;

	/**
	 * Construct new AbstractTriangle3D.
	 */
	protected AbstractTriangle3D()
	{
		normal = null;
		perimeter = -1.0;
		averagePoint = null;
		area = -1.0;
	}

	public int getVertexCount()
	{
		return 3;
	}

	public double getX( int index )
	{
		double result;

		switch ( index )
		{
			case 0 : result = getP1().x; break;
			case 1 : result = getP2().x; break;
			case 2 : result = getP3().x; break;

			default : throw new IndexOutOfBoundsException( "No such vertex index for triangle: " + index );
		}

		return result;
	}

	public double getY( int index )
	{
		double result;

		switch ( index )
		{
			case 0 : result = getP1().y; break;
			case 1 : result = getP2().y; break;
			case 2 : result = getP3().y; break;

			default : throw new IndexOutOfBoundsException( "No such vertex index for triangle: " + index );
		}

		return result;
	}

	public double getZ( int index )
	{
		double result;

		switch ( index )
		{
			case 0 : result = getP1().z; break;
			case 1 : result = getP2().z; break;
			case 2 : result = getP3().z; break;

			default : throw new IndexOutOfBoundsException( "No such vertex index for triangle: " + index );
		}

		return result;
	}

	public double getDistance()
	{
		return Vector3D.dot( getNormal(), getP1() );
	}

	public Vector3D getNormal()
	{
		Vector3D result = normal;
		if ( result == null )
		{
			result = GeometryTools.getPlaneNormal( getP1(), getP2(), getP3() );
			normal = result;
		}
		return result;
	}

	/**
	 * Get perimeter this triangle.
	 *
	 * @return  Perimeter of this triangle.
	 */
	public double getPerimeter()
	{
		double result = perimeter;
		if ( result == -1.0 )
		{
			result = calculatePerimeter( getP1(), getP2(), getP3() );
			perimeter = result;
		}
		return result;
	}

	/**
	 * Calculate perimeter of specified triangle.
	 *
	 * @param   p1  First point of the triangle.
	 * @param   p2  Second point of the triangle.
	 * @param   p3  Third point of the triangle.
	 *
	 * @return  Perimeter of specified triangle.
	 */
	public static double calculatePerimeter( Vector3D p1, Vector3D p2, Vector3D p3 )
	{
		double edge1Length = p1.distanceTo( p2 );
		double edge2Length = p2.distanceTo( p3 );
		double edge3Length = p3.distanceTo( p1 );

		return edge1Length + edge2Length + edge3Length;
	}

	/**
	 * Get area of this triangle.
	 *
	 * @return  Area of this triangle.
	 */
	public double getArea()
	{
		double result = area;
		if ( result == -1.0 )
		{
			result = calculateArea( getP1(), getP2(), getP3() );
			area = result;
		}
		return result;
	}

	public Vector3D getAveragePoint()
	{
		Vector3D result = averagePoint;
		if ( result == null )
		{
			Vector3D p1 = getP1();
			Vector3D p2 = getP2();
			Vector3D p3 = getP3();
			result = p1.set( p1.x + p2.x + p3.x / 3.0, p1.y + p2.y + p3.y / 3.0, p1.z + p2.z + p3.z / 3.0 );
			averagePoint = result;
		}
		return result;
	}

	/**
	 * Calculate area of specified triangle.
	 * <p />
	 * The area is calculated by using "Heron's formula".
	 *
	 * @param   p1  First point of the triangle.
	 * @param   p2  Second point of the triangle.
	 * @param   p3  Third point of the triangle.
	 *
	 * @return  Area of specified triangle.
	 */
	public static double calculateArea( Vector3D p1, Vector3D p2, Vector3D p3 )
	{
		double a = p1.distanceTo( p2 );
		double b = p2.distanceTo( p3 );
		double c = p3.distanceTo( p1 );
		double p = ( a + b + c ) / 2.0;

		return Math.sqrt( p * ( p - a ) * ( p - b ) * ( p - c ) );
	}
}
