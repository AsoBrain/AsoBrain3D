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
package ab.j3d.control.controltest.model;

import ab.j3d.*;

/**
 * This class models a wall. A wall is always a box shape. The size of this box
 * may differ for each axis. The wall can be rotated around the z axis, and it
 * can be moved on the x,y plane.
 *
 * @author  Mart Slot
 * @version $Revision$ $Date$
 */
public class Wall
	extends SceneElement
	implements Resizable
{
	/**
	 * The x coordinate of the location of this wall.
	 */
	private double x;

	/**
	 * The y coordinate of the location of this wall.
	 */
	private double y;

	/**
	 * This wall's rotation around the z-axis.
	 */
	private double rotation;

	/**
	 * The height of this wall.
	 */
	private double height;

	/**
	 * The width of this wall.
	 */
	private double width;

	/**
	 * The depth of this wall.
	 */
	private double depth;

	/**
	 * Construct new {@link Wall}.
	 *
	 * @param   height  height of the wall.
	 * @param   width   width of the wall.
	 * @param   depth   depth of the wall.
	 */
	public Wall( double height, double width, double depth )
	{
		this( 0.0, 0.0, 0.0, height, width, depth );
	}

	/**
	 * Construct new {@link Wall}.
	 *
	 * @param   x           x coordinate of the location of the wall.
	 * @param   y           y coordinate of the location of the wall.
	 * @param   rotation    rotation of the wall in degrees.
	 * @param   height      height of the wall.
	 * @param   width       width of the wall.
	 * @param   depth       depth of the wall.
	 */
	public Wall( double x, double y, double rotation, double height, double width, double depth )
	{
		this.x        = x;
		this.y        = y;
		this.rotation = rotation;
		this.height   = height;
		this.width    = width;
		this.depth    = depth;
	}

	/**
	 * Returns a {@link Matrix3D} with the transformation of this element. This
	 * should include translation, rotation and scale where needed.
	 *
	 * @return  Transformation matrix of this element.
	 */
	@Override
	public Matrix3D getTransform()
	{
		return Matrix3D.getTransform( 0.0, 0.0, rotation, x, y, 0.0);
	}

	/**
	 * Returns the x coordinate of the location of this wall.
	 *
	 * @return  X coordinate of the location of this wall
	 */
	public double getX()
	{
		return x;
	}

	/**
	 * Sets the x coordinate of the location of this wall.
	 *
	 * @param   x   new x coordinate.
	 */
	public void setX( double x )
	{
		this.x = x;
		elementChanged();
	}

	/**
	 * Returns the y coordinate of the location of this wall.
	 *
	 * @return  Y coordinate of the location of this wall
	 */
	public double getY()
	{
		return y;
	}

	/**
	 * Sets the y coordinate of the location of this wall.
	 *
	 * @param   y   new y coordinate.
	 */
	public void setY( double y )
	{
		this.y = y;
		elementChanged();
	}

	/**
	 * Sets the new location of this wall.
	 *
	 * @param   x   x coordinate of the new location
	 * @param   y   y coordinate of the new location
	 */
	public void setLocation( double x, double y )
	{
		this.x = x;
		this.y = y;
		elementChanged();
	}

	/**
	 * Returns this wall's rotation. This is always a rotation around the
	 * z-axis, in degrees.
	 *
	 * @return  This wall's rotation in degrees.
	 */
	public double getRotation()
	{
		return rotation;
	}

	/**
	 * Sets the new rotation of this wall. This is the rotation around
	 * the z axis, in degrees
	 *
	 * @param   r   new rotation of the wall, in degrees.
	 */
	public void setRotation( double r )
	{
		rotation = r;
		elementChanged();
	}

	/**
	 * Returns the size of this element in the x dimension.
	 *
	 * @return x dimension of this element.
	 */
	public double getXSize()
	{
		return width;
	}

	/**
	 * Returns the size of this element in the y dimension.
	 *
	 * @return The y dimension of this element.
	 */
	public double getYSize()
	{
		return depth;
	}

	/**
	 * Returns the size of this element in the z dimension.
	 *
	 * @return Z dimension of this element.
	 */
	public double getZSize()
	{
		return height;
	}

	/**
	 * Sets the size of this element in the x dimension.
	 *
	 * @param x The new x dimension of this element.
	 */
	public void setXSize( double x )
	{
		setSize( x, depth, height );
	}

	/**
	 * Sets the size of this element in the y dimension.
	 *
	 * @param y new y dimension of this element.
	 */
	public void setYSize( double y )
	{
		setSize( width, y, height );
	}

	/**
	 * Sets the size of this element in the z dimension.
	 *
	 * @param z new z dimension of this element.
	 */
	public void setZSize( double z )
	{
		setSize( width, depth, z );
	}

	/**
	 * Set the new size of this element.
	 *
	 * @param x new x dimension of this element.
	 * @param y new y dimension of this element.
	 * @param z new z dimension of this element.
	 */
	public void setSize( double x, double y, double z )
	{
		boolean change = false;

		if ( x > 0.0 && width != x )
		{
			width = x;
			change = true;
		}
		if ( y > 0.0 && depth != y )
		{
			depth = y;
			change = true;
		}
		if ( z > 0.0 && height != z )
		{
			height = z;
			change = true;
		}

		if ( change )
		{
			elementChanged();
		}
	}
}
