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

import ab.j3d.*;
import org.jetbrains.annotations.*;

/**
 * Basic implementation of {@link Ray3D}. This implementation has several
 * constructors to simplify the creation of rays and setters, so that ray
 * properties can be modified.
 *
 * @author  Peter S. Heijnen
 * @version $Revision$ $Date$
 */
public class BasicRay3D
	implements Ray3D
{
	/**
	 * Direction of ray in 3D space.
	 */
	private Vector3D direction;

	/**
	 * Origin of ray in 3D space.
	 */
	private Vector3D origin;

	/**
	 * If true, this ray is a half-ray; otherwise, this is a complete ray.
	 */
	private boolean halfRay;

	/**
	 * Construct ray with the specified ray origin and direction.
	 *
	 * @param   originX     X coordinate for origin of ray in 3D space.
	 * @param   originY     Y coordinate for origin of ray in 3D space.
	 * @param   originZ     Z coordinate for origin of ray in 3D space.
	 * @param   directionX  X component for direction of ray in 3D space.
	 * @param   directionY  Y component for direction of ray in 3D space.
	 * @param   directionZ  Z component for direction of ray in 3D space.
	 * @param   halfRay     If <code>true</code>, mark this as a half-ray;
	 *                      if <code>false</code>, mark this as a complete ray.
	 */
	public BasicRay3D( double originX, double originY, double originZ, double directionX, double directionY, double directionZ, boolean halfRay )
	{
		origin    = Vector3D.ZERO.set( originX, originY, originZ );
		direction = Vector3D.ZERO.set( directionX, directionY, directionZ );
		this.halfRay   = halfRay;
	}

	/**
	 * Construct ray with the specified transformation applied to the specified
	 * ray origin and direction.
	 *
	 * @param   transform   Optional transformation to apply.
	 * @param   originX     X coordinate for origin of ray in 3D space.
	 * @param   originY     Y coordinate for origin of ray in 3D space.
	 * @param   originZ     Z coordinate for origin of ray in 3D space.
	 * @param   directionX  X component for direction of ray in 3D space.
	 * @param   directionY  Y component for direction of ray in 3D space.
	 * @param   directionZ  Z component for direction of ray in 3D space.
	 * @param   halfRay     If <code>true</code>, mark this as a half-ray;
	 *                      if <code>false</code>, mark this as a complete ray.
	 */
	public BasicRay3D( Matrix3D transform, double originX, double originY, double originZ, double directionX, double directionY, double directionZ, boolean halfRay )
	{
		if ( ( transform != null ) && ( transform != Matrix3D.IDENTITY ) )
		{
			origin    = transform.transform( originX, originY, originZ );
			direction = transform.rotate( directionX, directionY, directionZ );
		}
		else
		{
			origin    = Vector3D.ZERO.set( originX, originY, originZ );
			direction = Vector3D.ZERO.set( directionX, directionY, directionZ );
		}

		this.halfRay = halfRay;
	}

	/**
	 * Construct transformed ray.
	 *
	 * @param   transform   Optional transformation to ray.
	 * @param   ray         Ray to transform.
	 */
	public BasicRay3D( @Nullable Matrix3D transform, @NotNull Ray3D ray )
	{
		this( transform, ray.getOrigin(), ray.getDirection(), ray.isHalfRay() );
	}

	/**
	 * Construct ray with the specified transformation applied to the specified
	 * ray origin and direction.
	 *
	 * @param   transform   Optional transformation to apply.
	 * @param   origin      Origin of ray in 3D space.
	 * @param   direction   Direction of ray in 3D space.
	 * @param   halfRay     If <code>true</code>, mark this as a half-ray;
	 *                      if <code>false</code>, mark this as a complete ray.
	 */
	public BasicRay3D( @Nullable Matrix3D transform, @NotNull Vector3D origin, @NotNull Vector3D direction, boolean halfRay )
	{
		if ( ( transform != null ) && ( transform != Matrix3D.IDENTITY ) )
		{
			this.origin    = transform.transform( origin );
			this.direction = transform.rotate( direction );
		}
		else
		{
			this.origin    = origin;
			this.direction = direction;
		}

		this.halfRay = halfRay;
	}

	/**
	 * Clone constructor.
	 *
	 * @param   original    Original ray to clone.
	 */
	public BasicRay3D( @NotNull Ray3D original )
	{
		this( original.getOrigin(), original.getDirection(), original.isHalfRay() );
	}

	/**
	 * Construct ray.
	 *
	 * @param   origin      Origin of ray in 3D space.
	 * @param   direction   Direction of ray in 3D space.
	 * @param   halfRay     If <code>true</code>, mark this as a half-ray;
	 *                      if <code>false</code>, mark this as a complete ray.
	 */
	public BasicRay3D( @NotNull Vector3D origin, @NotNull Vector3D direction, boolean halfRay )
	{
		this.origin = origin;
		this.direction = direction;
		this.halfRay = halfRay;
	}

	public Vector3D getDirection()
	{
		return direction;
	}

	public Vector3D getOrigin()
	{
		return origin;
	}

	public boolean isHalfRay()
	{
		return halfRay;
	}

	/**
	 * Set direction of ray in 3D space.
	 *
	 * @param   direction   Direction of ray in 3D space.
	 */
	public void setDirection( @NotNull Vector3D direction )
	{
		this.direction = direction;
	}

	/**
	 * Mark this ray as a half-ray or complete ray. A half-ray has a distinct
	 * point of origin and extends indefinitely into one direction; a complete
	 * ray has neither a distinct origin, nor a direction.
	 *
	 * @param   halfRay     If <code>true</code>, mark this as a half-ray;
	 *                      if <code>false</code>, mark this as a complete ray.
	 */
	public void setHalfRay( boolean halfRay )
	{
		this.halfRay = halfRay;
	}

	/**
	 * Set origin of ray in 3D space.
	 *
	 * @param   origin  Origin of ray in 3D space.
	 */
	public void setOrigin( @NotNull Vector3D origin )
	{
		this.origin = origin;
	}

	public String toString()
	{
		return BasicRay3D.class.getName() + "=[origin=" + origin.toFriendlyString() + ",direction=" + direction.toFriendlyString() + ']';
	}

	public boolean equals( Object other )
	{
		boolean result;
		if ( other == this )
		{
			result = true;
		}
		else if ( other instanceof Ray3D )
		{
			Ray3D ray = (Ray3D)other;
			result = ( isHalfRay() == ray.isHalfRay() ) &&
		             origin.equals( ray.getOrigin() ) &&
		             direction.equals( ray.getDirection() );
		}
		else
		{
			result = false;
		}
		return result;
	}

	public int hashCode()
	{
		return origin.hashCode() ^ direction.hashCode();
	}
}
