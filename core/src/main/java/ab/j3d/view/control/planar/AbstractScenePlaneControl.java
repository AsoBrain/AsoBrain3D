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
package ab.j3d.view.control.planar;

import java.awt.geom.*;

import ab.j3d.*;
import ab.j3d.control.*;
import ab.j3d.view.*;
import org.jetbrains.annotations.*;

/**
 * Implements common functionality defined by {@link ScenePlaneControl}.
 *
 * @author  G. Meinders
 * @version $Revision$ $Date$
 */
public abstract class AbstractScenePlaneControl
	implements ScenePlaneControl
{
	/**
	 * Start X coordinate of drag operation.
	 */
	private double startX;

	/**
	 * Start Y coordinate of drag operation.
	 */
	private double startY;

	/**
	 * End X coordinate of drag operation.
	 */
	private double endX;

	/**
	 * End Y coordinate of drag operation.
	 */
	private double endY;

	/**
	 * Flag to indicate that this behavior is 'active'.
	 */
	private boolean active;

	/**
	 * Construct new control.
	 */
	protected AbstractScenePlaneControl()
	{
		startX = Double.NaN;
		startY = Double.NaN;
		endX   = Double.NaN;
		endY   = Double.NaN;
		active = false;
	}

	public boolean isVisible( View3D view )
	{
		return isEnabled();
	}

	public boolean isEnabled()
	{
		return true;
	}

	public boolean mousePressed( ControlInputEvent event, double x, double y )
	{
		startX = x;
		startY = y;
		endX   = x;
		endY   = y;
		active = true;

		return isActive();
	}

	public void mouseDragged( ControlInputEvent event, double x, double y )
	{
		endX = x;
		endY = y;
	}

	public void mouseReleased( ControlInputEvent event, double x, double y )
	{
		endX   = x;
		endY   = y;
		active = false;
	}

	public void mouseMoved( ControlInputEvent event, double x, double y )
	{
	}

	/**
	 * Get start X coordinate of drag operation.
	 *
	 * @return  Start X coordinate of drag operation.
	 */
	public double getStartX()
	{
		return startX;
	}

	/**
	 * Get start Y coordinate of drag operation.
	 *
	 * @return  Start Y coordinate of drag operation.
	 */
	public double getStartY()
	{
		return startY;
	}

	/**
	 * Get end X coordinate of drag operation.
	 *
	 * @return  End X coordinate of drag operation.
	 */
	public double getEndX()
	{
		return endX;
	}

	/**
	 * Get end Y coordinate of drag operation.
	 *
	 * @return  End Y coordinate of drag operation.
	 */
	public double getEndY()
	{
		return endY;
	}

	/**
	 * Get line that represents the drag movement on the drag plane from the
	 * drag start point to the drag end point.
	 *
	 * @return  Line that represents the drag movement.
	 */
	public Line2D getLine2D()
	{
		return new Line2D.Double( startX, startY, endX, endY );
	}

	/**
	 * Get direction from start to end point of drag movement.
	 *
	 * @return  Direction from start to end point of drag movement.
	 */
	@Nullable
	public Point2D getDirection()
	{
		Point2D result;

		double dx = endX - startX;
		double dy = endY - startY;

		if ( !MathTools.almostEqual( dx, 0.0 ) && !MathTools.almostEqual( dx, 0.0 ) )
		{
			double l = Math.sqrt( dx * dx + dy * dy );

			result = new Point2D.Double( dx / l, dy / l );
		}
		else
		{
			result = null;
		}

		return result;
	}

	/**
	 * Test if this behavior is active. Meaning that is currently being used.
	 *
	 * @return  <code>true</code> if this behavior is active;
	 *          <code>false</code> otherwise.
	 */
	public boolean isActive()
	{
		return active;
	}
}
