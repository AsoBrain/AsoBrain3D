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
package ab.j3d;

/**
 * This is an implementation of {@link Bounds2D} with constant properties.
 *
 * @author  Peter S. Heijnen
 * @version $Revision$ ($Date$, $Author$)
 */
public class ConstBounds2D
	extends Bounds2D
{
	/**
	 * Minimum X coordinate of these bounds.
	 */
	private final double minX;

	/**
	 * Minimum Y coordinate of these bounds.
	 */
	private final double minY;

	/**
	 * Maximum X coordinate of these bounds.
	 */
	private final double maxX;

	/**
	 * Maximum Y coordinate of these bounds.
	 */
	private final double maxY;

	/**
	 * Constructs bounds from other bounds.
	 *
	 * @param   bounds  Bounds whose properties to copy.
	 */
	public ConstBounds2D( Bounds2D bounds )
	{
		this( bounds.getMinX(), bounds.getMinY(), bounds.getMaxX(), bounds.getMaxY() );
	}

	/**
	 * Construct bounds.
	 *
	 * @param   minX    Minimum X coordinate of bounds.
	 * @param   minY    Minimum Y coordinate of bounds.
	 * @param   maxX    Maximum X coordinate of bounds.
	 * @param   maxY    Maximum Y coordinate of bounds.
	 */
	public ConstBounds2D( double minX, double minY, double maxX, double maxY )
	{
		this.minX = minX;
		this.minY = minY;
		this.maxX = maxX;
		this.maxY = maxY;
	}

	@Override
	public ConstBounds2D toConst()
	{
		return this;
	}

	@Override
	public VarBounds2D toVar()
	{
		return new VarBounds2D( this );
	}

	/**
	 * Get minimum X coordinate of bounds.
	 *
	 * @return  Minimum X coordinate of bounds.
	 */
	@Override
	public double getMinX()
	{
		return minX;
	}

	/**
	 * Get minimum Y coordinate of bounds.
	 *
	 * @return  Minimum Y coordinate of bounds.
	 */
	@Override
	public double getMinY()
	{
		return minY;
	}

	/**
	 * Get maximum X coordinate of bounds.
	 *
	 * @return  Maximum X coordinate of bounds.
	 */
	@Override
	public double getMaxX()
	{
		return maxX;
	}

	/**
	 * Get maximum Y coordinate of bounds.
	 *
	 * @return  Maximum Y coordinate of bounds.
	 */
	@Override
	public double getMaxY()
	{
		return maxY;
	}
}
