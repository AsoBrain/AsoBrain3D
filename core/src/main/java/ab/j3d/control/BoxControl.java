/*
 * $Id$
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
package ab.j3d.control;

import java.awt.*;
import java.util.*;
import java.util.List;

import ab.j3d.geom.*;
import ab.j3d.model.*;
import ab.j3d.view.*;
import ab.j3d.view.control.planar.*;
import org.jspecify.annotations.*;

/**
 * A control for manipulating a content node based on its bounding box.
 *
 * <p>
 * The following diagram shows a fold-out of the box, including the sides and
 * edges.
 * <pre>
 *                    +--+------------+--+
 *                    |  |     Y+     |  |
 *                    +--+------------+--+
 *                    |  |            |  |
 *                    |X-|    Top     |X+|
 *                    |  |    (Z+)    |  |
 *                    +--+------------+--+
 *                    |  |     Y-     |  |
 * +--+------------+--+--+------------+--+--+------------+--+--+------------+--+
 * |  |     Y+     |  |  |     Y+     |  |  |     Y+     |  |  |     Y+     |  |
 * +--+------------+--+--+------------+--+--+------------+--+--+------------+--+
 * |  |            |  |  |            |  |  |            |  |  |            |  |
 * |X-|    Left    |X+|X-|   Front    |X+|X-|   Right    |X+|X-|    Rear    |X+|
 * |  |    (X-)    |  |  |    (Y-)    |  |  |    (X+)    |  |  |    (Y+)    |  |
 * +--+------------+--+--+------------+--+--+------------+--+--+------------+--+
 * |  |     Y-     |  |  |     Y-     |  |  |     Y-     |  |  |     Y-     |  |
 * +---------------+--+--+------------+--+--+------------+--+--+------------+--+
 *                    |  |     Y+     |  |
 *                    +--+------------+--+
 *                    |  |            |  |
 *                    |X-|   Bottom   |X+|
 *                    |  |    (Z-)    |  |
 *                    +--+------------+--+
 *                    |  |     Y-     |  |
 *                    +--+------------+--+
 * </pre>
 *
 * @author G. Meinders
 * @version $Revision$ $Date$
 */
public class BoxControl
	implements ContentNodeControl, ViewOverlay
{
	/**
	 * The (six) sides of the box.
	 */
	private final List<BoxSide> sides;

	/**
	 * Side that is currently being dragged.
	 */
	private @Nullable BoxSide activeSide = null;

	/**
	 * Listener to be used as a fallback, when no part of the box has captured
	 * an event.
	 */
	private @Nullable ContentNodeControl listener = null;

	/**
	 * Precedence of the control relative to other content node controls.
	 */
	private int precedence = 0;

	/**
	 * An arbitrary object that will be included in the {@link #toString} of
	 * the control for easily recognizing a particular control.
	 */
	private @Nullable Object tag = null;

	/**
	 * Whether the mouse is currently positioned inside the box.
	 */
	private boolean hover;

	/**
	 * Construct new control.
	 *
	 * @param   node    Content node to manipulate.
	 */
	public BoxControl( ContentNode node )
	{
		this( node, false );
	}

	/**
	 * Construct new control.
	 *
	 * @param   node            Content node to manipulate.
	 * @param   insideOfBox     <code>true</code> for an inverted box,
	 *                          controlled from the inside.
	 */
	public BoxControl( ContentNode node, boolean insideOfBox )
	{
		List<BoxSide> sides = new ArrayList<BoxSide>( BoxSide.Side.values().length );
		for ( BoxSide.Side side : BoxSide.Side.values() )
		{
			sides.add( new ContentNodeBoxSide( node, side, insideOfBox ) );
		}
		this.sides = sides;
	}

	public int getPrecedence()
	{
		return precedence;
	}

	/**
	 * Sets the precedence of the control.
	 *
	 * @param   precedence  Precedence to be set.
	 */
	public void setPrecedence( int precedence )
	{
		this.precedence = precedence;
	}

	/**
	 * Returns the object used to tag this control.
	 *
	 * @return  Tag object.
	 */
	public @Nullable Object getTag()
	{
		return tag;
	}

	/**
	 * Sets an arbitrary object used to tag this control (e.g. for debugging).
	 *
	 * @param   tag     Tag object.
	 */
	public void setTag( @Nullable Object tag )
	{
		this.tag = tag;
	}

	/**
	 * Returns the control that handles events for the entire box, if no sides
	 * or edges handle a given event.
	 *
	 * @return  Control for the entire box.
	 */
	public ContentNodeControl getListener()
	{
		return listener;
	}

	/**
	 * Sets a control to handle events for the entire box, if no sides or edges
	 * handle a given event.
	 *
	 * @param   listener    Control to be set.
	 */
	public void setListener( ContentNodeControl listener )
	{
		this.listener = listener;
	}

	/**
	 * Sets the delegate to be used for the specified side of the box.
	 *
	 * @param   side        Side of the box.
	 * @param   listener    Delegate to be set.
	 */
	public void setListener( BoxSide.Side side, BoxControlDelegate listener )
	{
		setListener( side, listener, BoxSide.BehaviorHint.NONE );
	}

	/**
	 * Sets the delegate to be used for the specified side of the box.
	 * For convenience, this method also sets the side's behavior hint.
	 *
	 * @param   side            Side of the box.
	 * @param   listener        Delegate to be set.
	 * @param   behaviorHint    Behavior hint to be set.
	 */
	public void setListener( BoxSide.Side side, BoxControlDelegate listener, BoxSide.BehaviorHint behaviorHint )
	{
		BoxSide sideObject = getSide( side );
		sideObject.setListener( listener );
		sideObject.setBehaviorHint( behaviorHint );
	}

	/**
	 * Sets the delegate to be used for the specified side of the box.
	 * For convenience, this method also sets the side's behavior.
	 *
	 * @param   side        Side of the box.
	 * @param   listener    Delegate to be set.
	 * @param   behavior    Behavior to be set.
	 */
	public void setListener( BoxSide.Side side, BoxControlDelegate listener, BoxSide.Behavior behavior )
	{
		setListener( side, listener, behavior, BoxSide.BehaviorHint.NONE );
	}

	/**
	 * Sets the delegate to be used for the specified side of the box.
	 * For convenience, this method also sets the side's behavior (and hint).
	 *
	 * @param   side            Side of the box.
	 * @param   listener        Delegate to be set.
	 * @param   behavior        Behavior to be set.
	 * @param   behaviorHint    Behavior hint to be set.
	 */
	public void setListener( BoxSide.Side side, BoxControlDelegate listener, BoxSide.Behavior behavior, BoxSide.BehaviorHint behaviorHint )
	{
		BoxSide sideObject = getSide( side );
		sideObject.setListener( listener );
		sideObject.setBehavior( behavior );
		sideObject.setBehaviorHint( behaviorHint );
	}

	/**
	 * Returns a side of the box.
	 *
	 * @param   side    Specifies a side.
	 *
	 * @return  Object representing the specified side.
	 */
	public BoxSide getSide( BoxSide.Side side )
	{
		return sides.get( side.ordinal() );
	}

	public Double getDepth( Ray3D pointerRay )
	{
		Double result = null;

		boolean entireBoxHasListener = ( listener != null );

		for ( BoxSide side : sides )
		{
			if ( side.isEnabled() || entireBoxHasListener )
			{
				Double reference = side.getDepth( pointerRay );
				if ( reference != null )
				{
					if ( ( result == null ) || ( reference < result ) )
					{
						result = reference;
					}
				}
			}
		}

		return result;
	}

	public void mouseMoved( ControlInputEvent event, ContentNode contentNode )
	{
		boolean hover = false;
		for ( BoxSide side : sides )
		{
			side.mouseMoved( event, contentNode );
			hover |= side.isHover();
		}
		this.hover = hover;

		if ( listener != null )
		{
			listener.mouseMoved( event, contentNode );
		}
	}

	/**
	 * Returns whether the mouse is hovering above the box.
	 *
	 * @return  {@code true} if the mouse is hovering above the box.
	 */
	public boolean isHover()
	{
		return hover;
	}

	public boolean mousePressed( ControlInputEvent event, ContentNode contentNode )
	{
		boolean result = false;

		if ( event.isMouseButton1Down() )
		{
			for ( BoxSide side : sides )
			{
				if ( side.isEnabled() && side.mousePressed( event, contentNode ) )
				{
					activeSide = side;
					result = true;
					break;
				}
			}

			if ( !result )
			{
				ContentNodeControl listener = this.listener;
				if ( listener != null )
				{
					result = listener.mousePressed( event, contentNode );
				}
			}
		}

		return result;
	}

	public boolean mouseDragged( ControlInputEvent event, ContentNode contentNode )
	{
		boolean result = false;

		BoxSide side = activeSide;
		if ( side != null )
		{
			result = side.mouseDragged( event, contentNode );
		}
		else
		{
			ContentNodeControl listener = this.listener;
			if ( listener != null )
			{
				result = listener.mouseDragged( event, contentNode );
			}
		}

		return result;
	}

	public void mouseReleased( ControlInputEvent event, ContentNode contentNode )
	{
		BoxSide activeSide = this.activeSide;
		if ( activeSide != null )
		{
			activeSide.mouseReleased( event, contentNode );
			this.activeSide = null;
		}
		else
		{
			ContentNodeControl listener = this.listener;
			if ( listener != null )
			{
				listener.mouseReleased( event, contentNode );
			}
		}
	}

	public void mouseEntered( ControlInputEvent event, ContentNode contentNode )
	{
		boolean hover = false;
		for ( BoxSide side : sides )
		{
			side.mouseEntered( event, contentNode );
			hover |= side.isHover();
		}
		this.hover = hover;

		if ( listener != null )
		{
			listener.mouseEntered( event, contentNode );
		}
	}

	public void mouseExited( ControlInputEvent event, ContentNode contentNode )
	{
		for ( BoxSide side : sides )
		{
			side.mouseExited( event, contentNode );
		}
		hover = false;

		if ( listener != null )
		{
			listener.mouseExited( event, contentNode );
		}
	}

	public void paintOverlay( View3D view, Graphics2D g )
	{
		for ( BoxSide side : sides )
		{
			side.paintOverlay( view, g );
		}
	}

	public void addView( View3D view )
	{
	}

	public void removeView( View3D view )
	{
	}

	/**
	 * Configures the edges on all sides of the box to use the specified
	 * listeners. This can be used, for example, to easily create a control to
	 * resize a box by dragging edges in the desired direction.
	 *
	 * @param   x1  Listener for edges on the left side of the box.
	 * @param   x2  Listener for edges on the right side of the box.
	 * @param   y1  Listener for edges on the front side of the box.
	 * @param   y2  Listener for edges on the rear side of the box.
	 * @param   z1  Listener for edges on the bottom side of the box.
	 * @param   z2  Listener for edges on the top side of the box.
	 */
	public void setupEdges( @Nullable BoxControlDelegate x1, @Nullable BoxControlDelegate x2, @Nullable BoxControlDelegate y1, @Nullable BoxControlDelegate y2, @Nullable BoxControlDelegate z1, @Nullable BoxControlDelegate z2 )
	{
		BoxSide top = getSide( BoxSide.Side.TOP );
		top.setEdgeBehavior( BoxSide.Behavior.PLANE );
		top.setEdgeListenerX1( x1 );
		top.setEdgeListenerX2( x2 );
		top.setEdgeListenerY1( y1 );
		top.setEdgeListenerY2( y2 );

		BoxSide bottom = getSide( BoxSide.Side.BOTTOM );
		bottom.setEdgeBehavior( BoxSide.Behavior.PLANE );
		bottom.setEdgeListenerX1( x2 );
		bottom.setEdgeListenerX2( x1 );
		bottom.setEdgeListenerY1( y1 );
		bottom.setEdgeListenerY2( y2 );

		BoxSide left = getSide( BoxSide.Side.LEFT );
		left.setEdgeBehavior( BoxSide.Behavior.PLANE );
		left.setEdgeListenerX1( y2 );
		left.setEdgeListenerX2( y1 );
		left.setEdgeListenerY1( z1 );
		left.setEdgeListenerY2( z2 );

		BoxSide right = getSide( BoxSide.Side.RIGHT );
		right.setEdgeBehavior( BoxSide.Behavior.PLANE );
		right.setEdgeListenerX1( y1 );
		right.setEdgeListenerX2( y2 );
		right.setEdgeListenerY1( z1 );
		right.setEdgeListenerY2( z2 );

		BoxSide front = getSide( BoxSide.Side.FRONT );
		front.setEdgeBehavior( BoxSide.Behavior.PLANE );
		front.setEdgeListenerX1( x1 );
		front.setEdgeListenerX2( x2 );
		front.setEdgeListenerY1( z1 );
		front.setEdgeListenerY2( z2 );

		BoxSide rear = getSide( BoxSide.Side.REAR );
		rear.setEdgeBehavior( BoxSide.Behavior.PLANE );
		rear.setEdgeListenerX1( x2 );
		rear.setEdgeListenerX2( x1 );
		rear.setEdgeListenerY1( z1 );
		rear.setEdgeListenerY2( z2 );
	}

	/**
	 * Configures the edges on the left (X-) and right (X+) of the box to use
	 * the given listeners. This affects edges on all sides of the box.
	 *
	 * @param   x1  Listener for edges on the left side of the box.
	 * @param   x2  Listener for edges on the right side of the box.
	 */
	public void setupLeftRight( @Nullable BoxControlDelegate x1, @Nullable BoxControlDelegate x2 )
	{
		BoxSide left = getSide( BoxSide.Side.LEFT );
		left.setListener( x1 );
		left.setBehavior( BoxSide.Behavior.NORMAL );

		BoxSide right = getSide( BoxSide.Side.RIGHT );
		right.setListener( x2 );
		right.setBehavior( BoxSide.Behavior.NORMAL );

		BoxSide top = getSide( BoxSide.Side.TOP );
		top.setEdgeBehavior( BoxSide.Behavior.PLANE );
		top.setEdgeListenerX1( x1 );
		top.setEdgeListenerX2( x2 );

		BoxSide bottom = getSide( BoxSide.Side.BOTTOM );
		bottom.setEdgeBehavior( BoxSide.Behavior.PLANE );
		bottom.setEdgeListenerX1( x1 );
		bottom.setEdgeListenerX2( x2 );

		BoxSide front = getSide( BoxSide.Side.FRONT );
		front.setEdgeBehavior( BoxSide.Behavior.PLANE );
		front.setEdgeListenerX1( x1 );
		front.setEdgeListenerX2( x2 );

		BoxSide rear = getSide( BoxSide.Side.REAR );
		rear.setEdgeBehavior( BoxSide.Behavior.PLANE );
		rear.setEdgeListenerX1( x2 );
		rear.setEdgeListenerX2( x1 );
	}

	/**
	 * Configures the edges on the front (Y-) and rear (Y+) of the box to use
	 * the given listeners. This affects edges on all sides of the box.
	 *
	 * @param   y1  Listener for edges on the front side of the box.
	 * @param   y2  Listener for edges on the rear side of the box.
	 */
	public void setupFrontRear( @Nullable BoxControlDelegate y1, @Nullable BoxControlDelegate y2 )
	{
		BoxSide front = getSide( BoxSide.Side.FRONT );
		front.setListener( y1 );
		front.setBehavior( BoxSide.Behavior.NORMAL );

		BoxSide rear = getSide( BoxSide.Side.REAR );
		rear.setListener( y2 );
		rear.setBehavior( BoxSide.Behavior.NORMAL );

		BoxSide top = getSide( BoxSide.Side.TOP );
		top.setEdgeBehavior( BoxSide.Behavior.PLANE );
		top.setEdgeListenerY1( y1 );
		top.setEdgeListenerY2( y2 );

		BoxSide bottom = getSide( BoxSide.Side.BOTTOM );
		bottom.setEdgeBehavior( BoxSide.Behavior.PLANE );
		bottom.setEdgeListenerY1( y1 );
		bottom.setEdgeListenerY2( y2 );

		BoxSide left = getSide( BoxSide.Side.LEFT );
		left.setEdgeBehavior( BoxSide.Behavior.PLANE );
		left.setEdgeListenerX1( y2 );
		left.setEdgeListenerX2( y1 );

		BoxSide right = getSide( BoxSide.Side.RIGHT );
		right.setEdgeBehavior( BoxSide.Behavior.PLANE );
		right.setEdgeListenerX1( y1 );
		right.setEdgeListenerX2( y2 );
	}

	/**
	 * Configures the edges on the bottom (Z-) and top (Z+) of the box to use
	 * the given listeners. This affects edges on all sides of the box.
	 *
	 * @param   z1  Listener for edges on the bottom side of the box.
	 * @param   z2  Listener for edges on the top side of the box.
	 */
	public void setupBottomTop( @Nullable BoxControlDelegate z1, @Nullable BoxControlDelegate z2 )
	{
		BoxSide bottom = getSide( BoxSide.Side.BOTTOM );
		bottom.setListener( z1 );
		bottom.setBehavior( BoxSide.Behavior.NORMAL );

		BoxSide top = getSide( BoxSide.Side.TOP );
		top.setListener( z2 );
		top.setBehavior( BoxSide.Behavior.NORMAL );

		BoxSide front = getSide( BoxSide.Side.FRONT );
		front.setEdgeBehavior( BoxSide.Behavior.PLANE );
		front.setEdgeListenerY1( z1 );
		front.setEdgeListenerY2( z2 );

		BoxSide rear = getSide( BoxSide.Side.REAR );
		rear.setEdgeBehavior( BoxSide.Behavior.PLANE );
		rear.setEdgeListenerY1( z1 );
		rear.setEdgeListenerY2( z2 );

		BoxSide left = getSide( BoxSide.Side.LEFT );
		left.setEdgeBehavior( BoxSide.Behavior.PLANE );
		left.setEdgeListenerY1( z1 );
		left.setEdgeListenerY2( z2 );

		BoxSide right = getSide( BoxSide.Side.RIGHT );
		right.setEdgeBehavior( BoxSide.Behavior.PLANE );
		right.setEdgeListenerY1( z1 );
		right.setEdgeListenerY2( z2 );
	}

	/**
	 * Sets the width of all edges.
	 *
	 * @param   width   Width to be set.
	 */
	public void setEdgeWidth( double width )
	{
		for ( BoxSide side : sides )
		{
			side.setEdgeWidth( width );
		}
	}

	/**
	 * Sets the color of all edges.
	 *
	 * @param   color   Color to be set.
	 */
	public void setEdgeColor( Color color )
	{
		for ( BoxSide side : sides )
		{
			side.setEdgeColor( color );
		}
	}

	@Override
	public String toString()
	{
		return super.toString() + "[tag=" + tag + ']';
	}
}
