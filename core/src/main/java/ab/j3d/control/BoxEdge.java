/*
 * $Id$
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
package ab.j3d.control;

import java.awt.*;

import org.jspecify.annotations.*;

/**
 * Represent an edge on one of the sides of a box control.
 *
 * @author G. Meinders
 * @version $Revision$ $Date$
 */
public class BoxEdge
{
	/**
	 * Default color for edges.
	 */
	public static final Color DEFAULT_COLOR = new Color( 0.0f, 0.0f, 1.0f, 0.25f );

	/**
	 * Delegate that handles actions performed on the edge.
	 */
	private @Nullable BoxControlDelegate listener;

	/**
	 * Color of the edge.
	 */
	private @Nullable Color color;

	/**
	 * Width of the edge, in scene units.
	 */
	private double width;

	/**
	 * Constructs a new instance.
	 */
	public BoxEdge()
	{
		listener = null;
		color = DEFAULT_COLOR;
		width = 0.1;
	}

	/**
	 * Returns the delegate that handles actions performed on the edge.
	 *
	 * @return  Delegate for this edge.
	 */
	public BoxControlDelegate getListener()
	{
		return listener;
	}

	/**
	 * Sets the delegate that handles actions performed on the edge.
	 *
	 * @param   listener    Delegate to be set.
	 */
	public void setListener( BoxControlDelegate listener )
	{
		this.listener = listener;
	}

	/**
	 * Returns the color of the edge.
	 *
	 * @return  Edge color; <code>null</code> for invisible.
	 */
	public @Nullable Color getColor()
	{
		return color;
	}

	/**
	 * Sets the color of the edge.
	 *
	 * @param   color   Color to be set.
	 */
	public void setColor( @Nullable Color color )
	{
		this.color = color;
	}

	/**
	 * Returns the width of the edge.
	 *
	 * @return  Edge width, in scene units.
	 */
	public double getWidth()
	{
		return width;
	}

	/**
	 * Sets the width of the edge.
	 *
	 * @param   width   Width to be set.
	 */
	public void setWidth( double width )
	{
		this.width = width;
	}

	/**
	 * Returns whether the edge is enabled, i.e. capable of receiving events.
	 *
	 * @return  <code>true</code> if the edge is enabled.
	 */
	public boolean isEnabled()
	{
		return ( listener != null ) && listener.isEnabled();
	}

	/**
	 * Returns whether the edge is visible.
	 *
	 * @return  <code>true</code> if the edge is visible.
	 */
	public boolean isVisible()
	{
		return ( listener != null ) && listener.isVisible();
	}
}
