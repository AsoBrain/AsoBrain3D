/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2022 Peter S. Heijnen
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

import org.jspecify.annotations.*;
/**
 * This class represents rectangular 2D bounds.
 *
 * @author Peter S. Heijnen
 */
public abstract class Bounds2D
{
	/**
	 * Get constant version of these bounds. This will return this object when
	 * it is already constant.
	 *
	 * @return  {@link ConstBounds2D}.
	 */
	public abstract ConstBounds2D toConst();

	/**
	 * Get variable version of these bounds. This will return this object when
	 * it is already variable.
	 *
	 * @return  {@link VarBounds2D}.
	 */
	public abstract VarBounds2D toVar();

	/**
	 * Get width of bounds.
	 *
	 * @return  Width of bounds.
	 */
	public double getWidth()
	{
		return getMaxX() - getMinX();
	}

	/**
	 * Get height of bounds.
	 *
	 * @return  Height of bounds.
	 */
	public double getHeight()
	{
		return getMaxY() - getMinY();
	}

	/**
	 * Get minimum X coordinate of bounds.
	 *
	 * @return  Minimum X coordinate of bounds.
	 */
	public abstract double getMinX();

	/**
	 * Get minimum Y coordinate of bounds.
	 *
	 * @return  Minimum Y coordinate of bounds.
	 */
	public abstract double getMinY();

	/**
	 * Get maximum X coordinate of bounds.
	 *
	 * @return  Maximum X coordinate of bounds.
	 */
	public abstract double getMaxX();

	/**
	 * Get maximum Y coordinate of bounds.
	 *
	 * @return  Maximum Y coordinate of bounds.
	 */
	public abstract double getMaxY();

	/**
	 * Get X coordinate of bounds center point.
	 *
	 * @return  X coordinate of bounds center point.
	 */
	public double getCenterX()
	{
		return ( getMinX() + getMaxX() ) / 2.0;
	}

	/**
	 * Get Y coordinate of bounds center point.
	 *
	 * @return  Y coordinate of bounds center point.
	 */
	public double getCenterY()
	{
		return ( getMinY() + getMaxY() ) / 2.0;
	}

	/**
	 * Determines whether the {@code RectangularShape} is empty. When the
	 * {@code RectangularShape} is empty, it encloses no area.
	 *
	 * @return {@code true} if the {@code RectangularShape} is empty;
	 *         {@code false} otherwise.
	 */
	public boolean isEmpty()
	{
		return ( getWidth() <= 0.0 ) || ( getHeight() <= 0.0 );
	}

	/**
	 * Tests whether the given point is within these bounds.
	 *
	 * @param   point   Point to test.
	 *
	 * @return  {@code true} if the point is within these bounds;
	 *          {@code false} otherwise.
	 */
	public boolean contains( Vector2D point )
	{
		return contains( point.getX(), point.getY() );
	}

	/**
	 * Tests whether the given point is within these bounds.
	 *
	 * @param   x   X coordinate of  point to test.
	 * @param   y   Y coordinate of  point to test.
	 *
	 * @return  {@code true} if the point is within these bounds;
	 *          {@code false} otherwise.
	 */
	public boolean contains( double x, double y )
	{
		return ( ( x >= getMinX() ) && ( y >= getMinY() ) && ( x <= getMaxX() ) && ( y <= getMaxY() ) );
	}

	/**
	 * Tests if the given bounds are entirely contained by these bounds.
	 *
	 * @param   other   Bounds to test.
	 *
	 * @return  {@code true} if the other bounds are contained wihin these
	 *          bounds; {@code false} otherwise.
	 */
	public boolean contains( Bounds2D other )
	{
		return contains( other.getMinX(), other.getMinY(), other.getMaxX(), other.getMaxY() );
	}

	/**
	 * Tests if the given bounds are entirely contained by these bounds.
	 *
	 * @param   minX    Minimum X coordinate of bounds to test.
	 * @param   minY    Minimum Y coordinate of bounds to test.
	 * @param   maxX    Maximum X coordinate of bounds to test.
	 * @param   maxY    Maximum Y coordinate of bounds to test.
	 *
	 * @return  {@code true} if the other bounds are contained wihin these
	 *          bounds; {@code false} otherwise.
	 */
	public boolean contains( double minX, double minY, double maxX, double maxY )
	{
		return ( ( minX >= getMinX() ) && ( maxX <= getMaxX() ) && ( minY >= getMinY() ) && ( maxY <= getMaxY() ) );
	}

	/**
	 * Create intersection between this and the given bounds.
	 *
	 * @param   other   Bounds to intersect with.
	 *
	 * @return  Intersection of bounds;
	 *          {@code null} if the bounds are disjunct.
	 */
	public VarBounds2D intersect( Bounds2D other )
	{
		return intersect( this, other );
	}

	/**
	 * Create intersection of two bounds.
	 *
	 * @param   bounds1     First bounds to intersect.
	 * @param   bounds2     Second bounds to intersect.
	 *
	 * @return  Intersection of bounds;
	 *          {@code null} if the bounds are disjunct.
	 */
	public static @Nullable VarBounds2D intersect( Bounds2D bounds1, Bounds2D bounds2 )
	{
		double x1 = Math.max( bounds1.getMinX(), bounds2.getMinX() );
		double y1 = Math.max( bounds1.getMinY(), bounds2.getMinY() );
		double x2 = Math.min( bounds1.getMaxX(), bounds2.getMaxX() );
		double y2 = Math.min( bounds1.getMaxY(), bounds2.getMaxY() );

		return ( ( ( x2 >= x1 ) && ( y2 >= y1 ) ) ) ? new VarBounds2D( x1, y1, x2 - x1, y2 - y1 ) : null;
	}

	/**
	 * Test whether these bounds intersect with the given bounds.
	 *
	 * @param   other   Bounds to test for intersection.
	 *
	 * @return  {@code true} if the bounds intersect;
	 *          {@code false} otherwise.
	 */
	public boolean intersects( Bounds2D other )
	{
		return intersects( other.getMinX(), other.getMinY(), other.getMaxX(), other.getMaxY() );
	}

	/**
	 * Test whether these bounds intersect with the given bounds.
	 *
	 * @param   minX    Minimum X coordinate of bounds to test.
	 * @param   minY    Minimum Y coordinate of bounds to test.
	 * @param   maxX    Maximum X coordinate of bounds to test.
	 * @param   maxY    Maximum Y coordinate of bounds to test.
	 *
	 * @return  {@code true} if the bounds intersect;
	 *          {@code false} otherwise.
	 */
	public boolean intersects( double minX, double minY, double maxX, double maxY )
	{
		return ( ( minX <= getMaxX() ) && ( maxX >= getMinX() ) && ( minY <= getMaxY() ) && ( maxY >= getMinY() ) );
	}

	/**
	 * Tests if the specified line segment intersects these bounds.
	 *
	 * @param   startX  X coordinate of line segment start point.
	 * @param   startY  Y coordinate of line segment start point.
	 * @param   endX    X coordinate of line segment end point.
	 * @param   endY    Y coordinate of line segment end point.
	 *
	 * @return  {@code true} if the line segment intersects these bounds;
	 *          {@code false} otherwise.
	 */
	public boolean intersectsLine( double startX, double startY, double endX, double endY )
	{
		double minX = getMinX();
		double minY = getMinY();
		double maxX = getMaxX();
		double maxY = getMaxY();

		boolean result = ( ( minX <= maxX ) && ( minY <= maxY ) );
		if ( result )
		{
			boolean endOutMinX = ( endX < minX );
			boolean endOutMinY = ( endY < minY );
			boolean endOutMaxX = ( endX > maxX );
			boolean endOutMaxY = ( endY > maxY );

			if ( endOutMinX || endOutMaxX || endOutMinY || endOutMaxY )
			{
				double curX = startX;
				double curY = startY;

				while ( true )
				{
					boolean curOutMinX = ( curX < minX );
					boolean curOutMinY = ( curY < minY );
					boolean curOutMaxX = ( curX > maxX );
					boolean curOutMaxY = ( curY > maxY );

					if ( ( curOutMinX && endOutMinX ) || ( curOutMinY && endOutMinY ) ||( curOutMaxX && endOutMaxX ) || ( curOutMaxY && endOutMaxY ) )
					{
						result = false;
						break;
					}

					if ( curOutMinX )
					{
						curY += ( minX - curX ) * ( endY - curY ) / ( endX - curX );
						curX = minX;
					}
					else if ( curOutMaxX )
					{
						curY += ( maxX - curX ) * ( endY - curY ) / ( endX - curX );
						curX = minX;
					}
					else if ( curOutMinY )
					{
						curX += ( minY - curY ) * ( endX - curX ) / ( endY - curY );
						curY = minY;
					}
					else if ( curOutMaxY )
					{
						curX += ( maxY - curY ) * ( endX - curX ) / ( endY - curY );
						curY = maxY;
					}
					else
					{
						break;
					}
				}
			}
		}

		return result;
	}

	/**
	 * Create union between this and the given bounds.
	 *
	 * @param   other   Bounds to union with.
	 *
	 * @return  Union of bounds.
	 */
	public VarBounds2D union( Bounds2D other )
	{
		return union( this, other );
	}

	/**
	 * Create union of two bounds.
	 *
	 * @param   bounds1     First bounds to union.
	 * @param   bounds2     Second bounds to union.
	 *
	 * @return  Union of bounds.
	 */
	public static VarBounds2D union( Bounds2D bounds1, Bounds2D bounds2 )
	{
		double x1 = Math.min( bounds1.getMinX(), bounds2.getMinX() );
		double x2 = Math.max( bounds1.getMaxX(), bounds2.getMaxX() );
		double y1 = Math.min( bounds1.getMinY(), bounds2.getMinY() );
		double y2 = Math.max( bounds1.getMaxY(), bounds2.getMaxY() );

		return new VarBounds2D( x1, y1, x2 - x1, y2 - y1 );
	}

	@Override
	public int hashCode()
	{
		long bits = Double.doubleToLongBits( getMinX() ) +
		                  Double.doubleToLongBits( getMinY() ) * 37L +
		                  Double.doubleToLongBits( getMaxX() ) * 43L +
		                  Double.doubleToLongBits( getMaxY() ) * 47L;

		return ( ( (int)bits ) ^ ( (int)( bits >> 32 ) ) );
	}

	@Override
	public boolean equals( @Nullable Object object )
	{
		boolean result;

		if ( object == this )
		{
			result = true;
		}
		else if ( object instanceof Bounds2D )
		{
			Bounds2D other = (Bounds2D)object;

			result =  ( ( getMinX() == other.getMinX() ) &&
			            ( getMinY() == other.getMinY() ) &&
			            ( getMaxX() == other.getMaxX() ) &&
			            ( getMaxY() == other.getMaxY() ) );
		}
		else
		{
			result = false;
		}

		return result;
	}

	@Override
	public String toString()
	{
		return getMinX() + "," + getMinY() + ";" + getMaxX() + "," + getMaxY();
	}

	/**
	 * Create human-readable representation of this {@link Bounds3D} object.
	 *
	 * @return  Human-readable representation of this {@link Bounds3D} object.
	 */
	public String toFriendlyString()
	{
		return toFriendlyString( this );
	}

	/**
	 * Create human-readable representation of {@link Bounds3D} object.
	 *
	 * @param   bounds      Bounds3D value ({@code null} produces 'null').
	 *
	 * @return Human-readable representation of {@link Bounds3D} object.
	 */
	public static String toFriendlyString( @Nullable Bounds2D bounds )
	{
		return ( bounds == null ) ? "null" : "[ " + Vector2D.toFriendlyString( bounds.getMinX(), bounds.getMinY() ) + ", " + Vector2D.toFriendlyString( bounds.getMaxX(), bounds.getMaxY() ) + " ]";
	}
}
