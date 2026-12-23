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

import org.jspecify.annotations.*;
import ab.j3d.*;

/**
 * Basic implementation of {@link Plane3D}. This implementation has several
 * constructors to simplify the creation of planes and setters, so that plane
 * properties can be modified.
 *
 * @author  Peter S. Heijnen
 * @version $Revision$ $Date$
 */
public class BasicPlane3D
	implements Plane3D
{
	/**
	 * Plane normal. This defines the <code>A</code>, <code>B</code>, and
	 * <code>C</code> variables  in the plane equation:
	 * <pre>
	 *   A * x + B * y + C * z = D
	 * </pre>
	 */
	private Vector3D normal;

	/**
	 * Distance component of plane relative to origin. This defines the
	 * <code>D</code> variable in the plane equation:
	 * <pre>
	 *   A * x + B * y + C * z = D
	 * </pre>
	 */
	private double distance;

	/**
	 * Flag to indicate that the plane is two-sided. This means, if set, that
	 * both sides of the plane are 'visible'; if not set, the plane is only
	 * visible from the side in which the plane normal points.
	 */
	private boolean twoSided;

	/**
	 * Construct plane.
	 *
	 * @param   normalX     X component of plane normal in 3D space.
	 * @param   normalY     Y component of plane normal in 3D space.
	 * @param   normalZ     Z component of plane normal in 3D space.
	 * @param   distance    Distance to origin of plane in 3D space.
	 * @param   twoSided    Plane is two-sided.
	 *
	 * @throws  NullPointerException if <code>normal</code> is <code>null</code>.
	 */
	public BasicPlane3D( double normalX, double normalY, double normalZ, double distance, boolean twoSided )
	{
		this( new Vector3D( normalX, normalY, normalZ ), distance, twoSided );
	}

	/**
	 * Construct plane from {@link Matrix3D}.
	 *
	 * @param   planeTransform  Matrix to construct plane from.
	 * @param   twoSided        Plane is two-sided.
	 *
	 * @throws  NullPointerException if <code>planeTransform</code> is <code>null</code>.
	 */
	public BasicPlane3D( Matrix3D planeTransform, boolean twoSided )
	{
		this( planeTransform.xz, planeTransform.yz, planeTransform.zz, Vector3D.dot( planeTransform.xz, planeTransform.yz, planeTransform.zz, planeTransform.xo, planeTransform.yo, planeTransform.zo ), twoSided );
	}
	/**
	 * Construct transformed plane.
	 *
	 * @param   transform   Optional transformation to plane.
	 * @param   plane       Plane to transform.
	 *
	 * @throws  NullPointerException if <code>plane</code> is <code>null</code>.
	 */
	public BasicPlane3D( Matrix3D transform, Plane3D plane )
	{
		this( transform, plane.getNormal(), plane.getDistance(), plane.isTwoSided() );
	}

	/**
	 * Construct plane with the specified transformation applied to the specified
	 * plane normal and distance.
	 *
	 * @param   transform   Optional transformation to apply.
	 * @param   normal      Normal of plane in 3D space.
	 * @param   distance    Distance to origin of plane in 3D space.
	 * @param   twoSided    Plane is two-sided.
	 *
	 * @throws  NullPointerException if <code>normal</code> is <code>null</code>.
	 */
	public BasicPlane3D( @Nullable Matrix3D transform, @Nullable Vector3D normal, double distance, boolean twoSided )
	{
		if ( normal == null )
		{
			throw new NullPointerException( "normal" );
		}

		Vector3D transformedNormal;
		double   transformedDistance;

		if ( ( transform != null ) && ( transform != Matrix3D.IDENTITY ) )
		{
			double refX = normal.x * distance;
			double refY = normal.y * distance;
			double refZ = normal.z * distance;

			transformedNormal   = transform.rotate( normal );
			transformedDistance = transformedNormal.x * transform.transformX( refX, refY, refZ )
			                    + transformedNormal.y * transform.transformY( refX, refY, refZ )
			                    + transformedNormal.z * transform.transformZ( refX, refY, refZ );
		}
		else
		{
			transformedNormal   = normal;
			transformedDistance = distance;
		}

		this.normal   = transformedNormal;
		this.distance = transformedDistance;
		this.twoSided = twoSided;
	}

	/**
	 * Construct plane through the specified point. This creates a copy of the
	 * specified plane with its distance adjusted so that the specified point is
	 * on the plane.
	 *
	 * @param   plane   Plane to translate.
	 * @param   point   Point the plane should pass through.
	 *
	 * @throws  NullPointerException if <code>plane</code> is <code>null</code>.
	 */
	public BasicPlane3D( Plane3D plane, Vector3D point )
	{
		Vector3D normal = plane.getNormal();

		this.normal   = normal;
		distance = Vector3D.dot( normal, point );
		twoSided = plane.isTwoSided();
	}

	/**
	 * Construct plane.
	 *
	 * @param   normal      Normal of plane in 3D space.
	 * @param   distance    Distance to origin of plane in 3D space.
	 * @param   twoSided    Plane is two-sided.
	 *
	 * @throws  NullPointerException if <code>normal</code> is <code>null</code>.
	 */
	public BasicPlane3D( @Nullable Vector3D normal, double distance, boolean twoSided )
	{
		if ( normal == null )
		{
			throw new NullPointerException( "normal" );
		}

		this.normal   = normal;
		this.distance = distance;
		this.twoSided = twoSided;
	}

	/**
	 * Construct plane.
	 *
	 * @param   normal      Normal of plane in 3D space.
	 * @param   point       Arbitrary point on the plane.
	 * @param   twoSided    Plane is two-sided.
	 */
	public BasicPlane3D( Vector3D normal, Vector3D point, boolean twoSided )
	{
		this( normal, Vector3D.dot( normal, point ), twoSided );
	}

	public double getDistance()
	{
		return distance;
	}

	public Vector3D getNormal()
	{
		return normal;
	}

	public boolean isTwoSided()
	{
		return twoSided;
	}

	/**
	 * Set distance component of plane relative to origin. This defines the
	 * <code>D</code> variable in the plane equation:
	 * <pre>
	 *   A * x + B * y + C * z = D
	 * </pre>
	 *
	 * @param   distance    Distance to origin of plane in 3D space.
	 */
	public void setDistance( double distance )
	{
		this.distance = distance;
	}

	/**
	 * Set plane normal. This defines the <code>A</code>, <code>B</code>, and
	 * <code>C</code> variables  in the plane equation:
	 * <pre>
	 *   A * x + B * y + C * z = D
	 * </pre>
	 *
	 * @param   normal      Normal of plane in 3D space.
	 *
	 * @throws  NullPointerException if <code>normal</code> is <code>null</code>.
	 */
	public void setNormal( Vector3D normal )
	{
		this.normal = normal;
	}

	/**
	 * Mark plane as one- or two-sided. If two-sided, both sides of the plane
	 * are 'visible'; if one-sided, the plane is only visible from the side in
	 * which the plane normal points.
	 *
	 * @param   twoSided    Plane is two-sided.
	 */
	public void setTwoSided( boolean twoSided )
	{
		this.twoSided = twoSided;
	}

	public String toString()
	{
		return BasicPlane3D.class.getName() + "[normal=" + normal.toFriendlyString() + ",distance=" + distance + ']';
	}
}
