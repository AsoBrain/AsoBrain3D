/*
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
 */
package ab.j3d;

import org.jetbrains.annotations.*;

/**
 * This class can be used to calculate a bounding box around a collection of
 * points.
 *
 * @author Peter S. Heijnen
 */
@SuppressWarnings( "InstanceVariableMayNotBeInitialized" )
public class Bounds3DBuilder
{
	/**
	 * Number of points that were added.
	 */
	private int count;

	/**
	 * Minimum X value sofar.
	 */
	private double minX;

	/**
	 * Minimum Y value sofar.
	 */
	private double minY;

	/**
	 * Minimum Z value sofar.
	 */
	private double minZ;

	/**
	 * Maximum X value sofar.
	 */
	private double maxX;

	/**
	 * Maximum Y value sofar.
	 */
	private double maxY;

	/**
	 * Maximum Z value sofar.
	 */
	private double maxZ;

	/**
	 * Summarized X values.
	 */
	private double sumX;

	/**
	 * Summarized Y values.
	 */
	private double sumY;

	/**
	 * Summarized Z values.
	 */
	private double sumZ;

	/**
	 * Cached average point.
	 */
	private Vector3D average;

	/**
	 * Cached bounds.
	 */
	private Bounds3D bounds;

	/**
	 * Construct new {@link Bounds3D} builder.
	 */
	public Bounds3DBuilder()
	{
		reset();
	}

	public void reset()
	{
		count = 0;
		minX = Double.POSITIVE_INFINITY;
		minY = Double.POSITIVE_INFINITY;
		minZ = Double.POSITIVE_INFINITY;
		maxX = Double.NEGATIVE_INFINITY;
		maxY = Double.NEGATIVE_INFINITY;
		maxZ = Double.NEGATIVE_INFINITY;
		sumX = 0.0;
		sumY = 0.0;
		sumZ = 0.0;
		average = Vector3D.ZERO;
		bounds = Bounds3D.EMPTY;
	}

	/**
	 * Add {@link Bounds3D} to the bounding box.
	 *
	 * @param bounds {@link Bounds3D} to add.
	 */
	public void addBounds( Bounds3D bounds )
	{
		addPoint( bounds.v1 );
		addPoint( bounds.v2 );
	}

	/**
	 * Add 3D bounds to the bounding box.
	 *
	 * @param x1 First X coordinate of bounds.
	 * @param y1 First Y coordinate of bounds.
	 * @param z1 First Z coordinate of bounds.
	 * @param x2 Second X coordinate of bounds.
	 * @param y2 Second Y coordinate of bounds.
	 * @param z2 Second Z coordinate of bounds.
	 */
	public void addBounds( double x1, double y1, double z1, double x2, double y2, double z2 )
	{
		addPoint( x1, y1, z1 );
		addPoint( x2, y2, z2 );
	}

	/**
	 * Add transformed {@link Bounds3D} to the bounding box.
	 *
	 * @param transform Transformation to apply to {@link Bounds3D}.
	 * @param bounds    {@link Bounds3D} to add.
	 */
	public void addBounds( Matrix3D transform, Bounds3D bounds )
	{
		addBounds( transform, bounds.v1.x, bounds.v1.y, bounds.v1.z, bounds.v2.x, bounds.v2.y, bounds.v2.z );
	}

	/**
	 * Add transformed 3D bounds to the bounding box.
	 *
	 * @param transform Transformation to apply to bounds.
	 * @param x1        First X coordinate of bounds.
	 * @param y1        First Y coordinate of bounds.
	 * @param z1        First Z coordinate of bounds.
	 * @param x2        Second X coordinate of bounds.
	 * @param y2        Second Y coordinate of bounds.
	 * @param z2        Second Z coordinate of bounds.
	 */
	public void addBounds( Matrix3D transform, double x1, double y1, double z1, double x2, double y2, double z2 )
	{
		addPoint( transform, x1, y1, z1 );
		addPoint( transform, x1, y1, z2 );
		addPoint( transform, x1, y2, z1 );
		addPoint( transform, x1, y2, z2 );
		addPoint( transform, x2, y1, z1 );
		addPoint( transform, x2, y1, z2 );
		addPoint( transform, x2, y2, z1 );
		addPoint( transform, x2, y2, z2 );
	}

	/**
	 * Add point to builder to include in the bounding box being built.
	 *
	 * @param point Point to add.
	 *
	 * @throws NullPointerException if {@code point} is {@code null}.
	 */
	public void addPoint( Vector3D point )
	{
		addPoint( point.x, point.y, point.z );
	}

	/**
	 * Add point to builder to include in the bounding box being built.
	 *
	 * @param x X coordinate of point to add.
	 * @param y Y coordinate of point to add.
	 * @param z Z coordinate of point to add.
	 */
	public void addPoint( double x, double y, double z )
	{
		count++;

		if ( x < minX )
		{
			minX = x;
		}

		if ( y < minY )
		{
			minY = y;
		}

		if ( z < minZ )
		{
			minZ = z;
		}

		if ( x > maxX )
		{
			maxX = x;
		}

		if ( y > maxY )
		{
			maxY = y;
		}

		if ( z > maxZ )
		{
			maxZ = z;
		}

		sumX += x;
		sumY += y;
		sumZ += z;
	}

	/**
	 * Add transformed point to the bounding box.
	 *
	 * @param transform Transformation to apply to point.
	 * @param point     Point.
	 */
	public void addPoint( Matrix3D transform, Vector3D point )
	{
		addPoint( transform, point.x, point.y, point.z );
	}

	/**
	 * Add transformed point to the bounding box.
	 *
	 * @param transform Transformation to apply to point.
	 * @param x         X coordinate of point.
	 * @param y         Y coordinate of point.
	 * @param z         Z coordinate of point.
	 */
	public void addPoint( Matrix3D transform, double x, double y, double z )
	{
		addPoint( transform.transformX( x, y, z ), transform.transformY( x, y, z ), transform.transformZ( x, y, z ) );
	}

	/**
	 * Get average point from this builder. If no points were added, this method
	 * returns {@link Vector3D#ZERO}.
	 *
	 * @return Average point.
	 */
	@NotNull
	public Vector3D getAveragePoint()
	{
		Vector3D result;

		if ( this.count > 0 )
		{
			double count = (double)this.count;
			result = average.set( sumX / count, sumY / count, sumZ / count );
		}
		else
		{
			result = Vector3D.ZERO;
		}

		average = result;

		return result;
	}

	/**
	 * Get center point from this builder. If no points were added, this method
	 * returns {@link Vector3D#ZERO}.
	 *
	 * @return Center point.
	 */
	@NotNull
	public Vector3D getCenterPoint()
	{
		return ( count > 0 ) ? new Vector3D( 0.5 * ( minX + maxX ), 0.5 * ( minY + maxY ), 0.5 * ( minZ + maxZ ) ) : Vector3D.ZERO;
	}

	/**
	 * Get resulting bounding box from this builder. These bounds are always
	 * {@link Bounds3D#sorted() sorted}. If no initial bounds were specified and
	 * no points were added to this builder, then this method will return
	 * {@code null} to indicate that no bounding box could be calculated.
	 *
	 * @return Bounding box as {@link Bounds3D} instance;
	 * {@code null} if no bounding box could be determined.
	 */
	@Nullable
	public Bounds3D getBounds()
	{
		Bounds3D result;

		if ( count > 0 )
		{
			result = bounds;
			result = result.set( result.v1.set( minX, minY, minZ ), result.v2.set( maxX, maxY, maxZ ) );
			bounds = result;
		}
		else
		{
			result = null;
		}

		return result;
	}
}
