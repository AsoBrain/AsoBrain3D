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
package ab.j3d.control;

import java.awt.event.*;
import java.util.*;

import ab.j3d.*;
import ab.j3d.view.*;
import org.jetbrains.annotations.*;

/**
 * This class implements a camera control based on a first person view. The
 * control behavior of the {@link CameraControl} class is extended as
 * follows:
 * <dl>
 *  <dt>Dragging with the left mouse button</dt>
 *  <dd>Move 'to' point in plane perpendicular to the up vector.</dd>
 *
 *  <dt>Dragging with the middle mouse button</dt>
 *  <dd>Move 'from' point in plane perpendicular to the up vector.</dd>
 *
 *  <dt>Dragging with the right mouse button</dt>
 *  <dd>Move 'from' point closer or away from the 'to' point by moving the
 *      mouse up or down.</dd>
 *
 *  <dt>Cursor keys</dt>
 *  <dd>Move 'from' and 'to' point in plane  perpendicular to the up vector
 *      relative to the current view direction.</dd>
 * </dl>
 *
 * @author  Peter S. Heijnen
 * @version $Revision$ $Date$
 */
public class FirstPersonCameraControl
	extends CameraControl
{
	/**
	 * Point to look from.
	 */
	private Vector3D from;

	/**
	 * Point to look at.
	 */
	private Vector3D to;

	/**
	 * Primary up-vector (must be normalized).
	 */
	private Vector3D upPrimary;

	/**
	 * Secondary up vector. This up-vector is used in case the from-to vector is
	 * parallel to the primary up-vector (must be normalized).
	 */
	private Vector3D upSecondary;

	/**
	 * Saved point to look from.
	 *
	 * @see     #save()
	 * @see     #restore()
	 */
	private Vector3D savedFrom;

	/**
	 * Saved point to look at.
	 *
	 * @see     #save()
	 * @see     #restore()
	 */
	private Vector3D savedTo;

	/**
	 * Point from where was being looked when dragging started.
	 * <p />
	 * This is used as temporary state variable for dragging operations.
	 */
	private Vector3D dragStartFrom = Vector3D.ZERO;

	/**
	 * Point to which was being looked when dragging started.
	 * <p />
	 * This is used as temporary state variable for dragging operations.
	 */
	private Vector3D dragStartTo = Vector3D.ZERO;

	/**
	 * Construct default first person view. This creates a view from (1,0,0) to
	 * the origin along the Y+ axis.
	 *
	 * @param   view    View to be controlled.
	 */
	public FirstPersonCameraControl( View3D view )
	{
		this( view, 1.0 );
	}

	/**
	 * Construct first person view from a point at a given distance towards
	 * the origin along the positive Y-axis.
	 *
	 * @param   view        View to be controlled.
	 * @param   distance    Distance from the origin.
	 *
	 * @throws  IllegalArgumentException if the distance is (almost) 0.
	 */
	public FirstPersonCameraControl( View3D view, double distance )
	{
		this( view, new Vector3D( 0.0, -distance, 0.0 ), Vector3D.ZERO );
	}

	/**
	 * Construct new first person camera control looking from the specified point
	 * to the other specified point. The primary up vector is the Z+ axis, the
	 * secondary is the Y+ axis.
	 *
	 * @param   view    View to be controlled.
	 * @param   from    Initial point to look from.
	 * @param   to      Initial point to look at.
	 *
	 * @throws  NullPointerException if any of the arguments is <code>null</code>.
	 * @throws  IllegalArgumentException if the from and two points are too close.
	 */
	public FirstPersonCameraControl( View3D view, Vector3D from, Vector3D to )
	{
		this( view, from, to, Vector3D.POSITIVE_Z_AXIS, Vector3D.POSITIVE_Y_AXIS );
	}

	/**
	 * Construct new first person camera control looking from the specified point
	 * to the other specified point. The primary and secondary up vectors need to
	 * be specified to provide the proper view orientation.
	 *
	 * @param   view            View to be controlled.
	 * @param   from            Initial point to look from.
	 * @param   to              Initial point to look at.
	 * @param   upPrimary       Primary up-vector (must be normalized).
	 * @param   upSecondary     Secondary up vector. Used if from-to vector is
	 *                          parallel to the primary up-vector.
	 *
	 * @throws  NullPointerException if any of the arguments is <code>null</code>.
	 * @throws  IllegalArgumentException if the from and two points are too close.
	 */
	public FirstPersonCameraControl( View3D view, Vector3D from, Vector3D to, Vector3D upPrimary, Vector3D upSecondary )
	{
		super( view );

		this.from        = from;
		this.to          = to;
		this.upPrimary   = upPrimary;
		this.upSecondary = upSecondary;

		savedFrom   = from;
		savedTo     = to;

		setScene2View( Matrix3D.getFromToTransform( from, to, upPrimary, upSecondary ) );
	}

	/**
	 * Set view to look 'from' one point 'to' another point.
	 *
	 * @param   from    Point to look from.
	 * @param   to      Point to look at.
	 *
	 * @throws  NullPointerException if any of the arguments is <code>null</code>.
	 * @throws  IllegalArgumentException if the from and two points are too close.
	 */
	public void look( Vector3D from, Vector3D to )
	{
		setFrom( from );
		setTo( to );
	}

	/**
	 * Set the point to look from.
	 *
	 * @param   from    New point to look from.
	 *
	 * @throws  NullPointerException if any of the arguments is <code>null</code>.
	 * @throws  IllegalArgumentException if the from and two points are too close.
	 */
	public void setFrom( @NotNull Vector3D from )
	{
		if ( !from.equals( this.from ) )
		{
			this.from = from;
			setScene2View( Matrix3D.getFromToTransform( from, to, upPrimary, upSecondary ) );
		}
	}

	/**
	 * Set the point to look at.
	 *
	 * @param   to      New point to look at.
	 */
	public void setTo( @NotNull Vector3D to )
	{
		if ( !to.equals( this.to ) )
		{
			this.to = to;
			setScene2View( Matrix3D.getFromToTransform( from, to, upPrimary, upSecondary ) );
		}
	}

	/**
	 * Set primary up-vector.
	 *
	 * @param   upPrimary   Primary up-vector (must be normalized).
	 *
	 * @see     #setUpSecondary(Vector3D)
	 */
	public void setUpPrimary( @NotNull Vector3D upPrimary )
	{
		this.upPrimary = upPrimary;
	}

	/**
	 * Set secondary up vector. This up-vector is used in case the from-to
	 * vector is parallel to the primary up-vector.
	 *
	 * @param   upSecondary     Secondary up vector (must be normalized).
	 *
	 * @see     #setUpPrimary(Vector3D)
	 */
	public void setUpSecondary( @NotNull Vector3D upSecondary )
	{
		this.upSecondary = upSecondary;
	}

	@Override
	public void save()
	{
		savedFrom = from;
		savedTo   = to;
	}

	@Override
	public void restore()
	{
		look( savedFrom, savedTo );
	}

	@Override
	public void saveSettings( @NotNull Properties settings )
	{
		settings.setProperty( "from"       , from       .toString() );
		settings.setProperty( "to"         , to         .toString() );
		settings.setProperty( "upPrimary"  , upPrimary  .toString() );
		settings.setProperty( "upSecondary", upSecondary.toString() );
		settings.setProperty( "savedFrom"  , savedFrom  .toString() );
		settings.setProperty( "savedTo"    , savedTo    .toString() );
	}

	@Override
	public void loadSettings( @NotNull Properties settings )
	{
		try
		{
			Vector3D from        = Vector3D.fromString( settings.getProperty( "from"        ) );
			Vector3D to          = Vector3D.fromString( settings.getProperty( "to"          ) );
			Vector3D upPrimary   = Vector3D.fromString( settings.getProperty( "upPrimary"   ) );
			Vector3D upSecondary = Vector3D.fromString( settings.getProperty( "upSecondary" ) );
			Vector3D savedFrom   = Vector3D.fromString( settings.getProperty( "savedFrom"   ) );
			Vector3D savedTo     = Vector3D.fromString( settings.getProperty( "savedTo"     ) );

			/* verify settings */
			Matrix3D.getFromToTransform( from, to, upPrimary, upSecondary );

			/* activate settings */
			setUpPrimary( upPrimary );
			setUpSecondary( upSecondary );
			look( from, to );
			this.savedFrom = savedFrom;
			this.savedTo   = savedTo;
		}
		catch ( NullPointerException e )
		{
			/* ignored, caused by missing properties */
		}
		catch ( IllegalArgumentException e )
		{
			/* ignored, caused by malformed properties or invalid control properties */
		}
	}

	/**
	 * Get size of steps.
	 *
	 * @return  Size of steps.
	 */
	private double getStepSize()
	{
		return from.distanceTo( to ) / 10.0;
	}

	@Override
	public void inputReceived( ControlInputEvent event )
	{
		if ( isEnabled() )
		{
			InputEvent inputEvent = event.getInputEvent();
			if ( ( inputEvent != null ) && ( inputEvent.getID() == KeyEvent.KEY_TYPED ) )
			{
				handleKeyTyped( event );
			}
		}

		super.inputReceived( event );
	}

	/**
	 * Handle key.
	 *
	 * @param   event   Key event.
	 *
	 * @return  Filtered event (may be same or modified);
	 *          <code>null</code> to discard event completely.
	 */
	protected EventObject handleKeyTyped( ControlInputEvent event )
	{
		EventObject result = event;

		if ( event.getID() == KeyEvent.KEY_PRESSED )
		{
			KeyEvent keyEvent = (KeyEvent)event.getInputEvent();
			int      keyCode = keyEvent.getKeyCode();
			Vector3D from    = this.from;
			Vector3D to      = this.to;

			switch ( keyCode )
			{
				case KeyEvent.VK_LEFT :
					moveSteps( from, to, getScene2View(), -1.0,  0.0,  0.0 );
					result = null;
					break;

				case KeyEvent.VK_RIGHT :
					moveSteps( from, to, getScene2View(),  1.0,  0.0,  0.0 );
					result = null;
					break;

				case KeyEvent.VK_UP :
					moveSteps( from, to, getScene2View(),  0.0,  1.0,  0.0 );
					result = null;
					break;

				case KeyEvent.VK_DOWN :
					moveSteps( from, to, getScene2View(),  0.0, -1.0,  0.0 );
					result = null;
					break;

				case KeyEvent.VK_PAGE_DOWN :
					moveSteps( from, to, getScene2View(),  0.0,  0.0, -0.5 );
					result = null;
					break;

				case KeyEvent.VK_PAGE_UP :
					moveSteps( from, to, getScene2View(),  0.0,  0.0,  0.5 );
					result = null;
					break;
			}
		}

		return result;
	}

	@Override
	public void mousePressed( ControlInputEvent event )
	{
		dragStartFrom = from;
		dragStartTo   = to;

		super.mousePressed( event );
	}

	@Override
	protected boolean isDragStartEvent( ControlInputEvent event )
	{
		return event.isMouseButton2Down() || event.isMouseButton3Down();
	}

	@Override
	public void mouseDragged( ControlInputEvent event )
	{
		if ( isCaptured() )
		{
			if ( event.isMouseButton2Down() )
			{
				if ( event.isControlDown() )
				{
					dragFromAroundTo( event );
				}
				else
				{
					dragToAroundFrom( event );
				}
			}
			else if ( event.isMouseButton3Down() )
			{
				zoom( event );
			}
		}
	}

	/**
	 * Move the specified number of steps in any direction.
	 *
	 * @param   from        From point.
	 * @param   to          To point.
	 * @param   transform   Current view transform.
	 * @param   xSteps      Steps in X-direction.
	 * @param   ySteps      Steps in Y-direction.
	 * @param   zSteps      Steps in Z-direction.
	 */
	private void moveSteps( Vector3D from, Vector3D to, Matrix3D transform, double xSteps, double ySteps, double zSteps )
	{
		Vector3D upPrimary = this.upPrimary;
		var zAxis     = new Vector3D( transform.zx, transform.zy, transform.zz );
		Vector3D xAxis     = Vector3D.cross( upPrimary, zAxis );
		Vector3D yAxis     = Vector3D.cross( upPrimary, xAxis );

		double stepSize = getStepSize();

		Vector3D movement = xAxis.multiply( xSteps * stepSize );
		movement = movement.plus( yAxis.multiply( ySteps * stepSize ) );
		movement = movement.plus( upPrimary.multiply( zSteps * stepSize ) );

		setFrom( from.plus( movement ) );
		setTo( to.plus( movement ) );
	}

	/**
	 * Drag the 'to' point around the 'from' point. This provides the ability
	 * to change the rotation or elevation.
	 *
	 * @param   event   Drag event.
	 */
	protected void dragToAroundFrom( ControlInputEvent event )
	{
		Vector3D upPrimary = this.upPrimary;
		Vector3D from      = dragStartFrom;
		Vector3D to        = dragStartTo;
		double   distance  = from.distanceTo( to );

		double   toRadians = view.getPixelsToRadiansFactor();
		double   deltaX    = -toRadians * (double)event.getDragDeltaX();
		double   deltaY    = -(double)event.getDragDeltaY();

		Matrix3D rotation  = Matrix3D.getRotationTransform( from, upPrimary, deltaX );
		Vector3D elevation = upPrimary.multiply( distance * deltaY / 100.0 );

		Vector3D newto = to;
		newto = rotation.transform( newto );
		newto = newto.plus( elevation );
		setTo( newto );
	}

	/**
	 * Drag the 'from' point around the 'to' point. This provides the ability
	 * to change the rotation or elevation.
	 *
	 * @param   event   Drag event.
	 */
	protected void dragFromAroundTo( ControlInputEvent event )
	{
		Vector3D upPrimary = this.upPrimary;
		Vector3D from      = dragStartFrom;
		Vector3D to        = dragStartTo;
		double   distance  = to.distanceTo( from );

		double   toRadians = view.getPixelsToRadiansFactor();
		double   deltaX    = -toRadians * (double)event.getDragDeltaX();
		double   deltaY    = (double)event.getDragDeltaY();

		Matrix3D rotation  = Matrix3D.getRotationTransform( to, upPrimary, deltaX );
		Vector3D elevation = upPrimary.multiply( distance * deltaY / 100.0 );

		Vector3D newFrom = from;
		newFrom = rotation.transform( newFrom );
		newFrom = newFrom.plus( elevation );
		setFrom( newFrom );
	}

	/**
	 * Zoom by moving the 'from' point away from or towards the 'to' point.
	 *
	 * @param   event   Drag event.
	 */
	protected void zoom( ControlInputEvent event )
	{
		Vector3D from = dragStartFrom;
		Vector3D to   = dragStartTo;

		double deltaY = (double)event.getDragDeltaY();

		double zoom = Math.max( 0.1, 1.0 + deltaY / 100.0 );

		Vector3D newFrom = from;
		newFrom = newFrom.multiply( zoom );
		newFrom = newFrom.plus( to.multiply( 1.0 - zoom ) );
		setFrom( newFrom );
	}

	/**
	 * Move along the plane.
	 *
	 * @param   event   Drag event.
	 */
	protected void move( ControlInputEvent event )
	{
		Matrix3D transform = getScene2View();
		Vector3D upPrimary = this.upPrimary;
		var zAxis     = new Vector3D( transform.zx, transform.zy, transform.zz );
		Vector3D xAxis     = Vector3D.cross( upPrimary, zAxis );
		Vector3D yAxis     = Vector3D.cross( upPrimary, xAxis );

		Vector3D xMovement = xAxis.multiply( (double) event.getDragDeltaX() * 50.0 );
		Vector3D movement  = xMovement.plus( yAxis.multiply( (double)event.getDragDeltaY() * -100.0 ) );

		setFrom( dragStartFrom.plus( movement ) );
		setTo( dragStartTo.plus( movement ) );
	}

}