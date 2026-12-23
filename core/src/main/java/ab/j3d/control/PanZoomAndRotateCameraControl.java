/* $Id$
 * ====================================================================
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2010 Peter S. Heijnen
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
 * ====================================================================
 */
package ab.j3d.control;

import lombok.extern.slf4j.*;
import java.awt.*;

import ab.j3d.*;
import ab.j3d.view.*;

/**
 * This class implements a camera control that allows only camera panning and
 * zooming.
 * <p />
 * Panning is achieved by modifying the translational compnents of the view
 * matrix ({@link View3D#setScene2View}, while the zoom effect is
 * achieved by manipulating the view's zoom factor ({@link View3D#setZoomFactor}.
 *
 * @author  Peter S. Heijnen
 * @version $Revision$ $Date$
 */
@Slf4j
public class PanZoomAndRotateCameraControl
	extends PanAndZoomCameraControl
{
	public PanZoomAndRotateCameraControl( View3D view )
	{
		super( view );
	}

	@Override
	public void mouseDragged( ControlInputEvent event )
	{
		if ( isCaptured() )
		{
			if ( event.isMouseButton1Down() )
			{
				rotateDrag( event );
			}
		}
	}

	/**
	 * Moved the 'from' point around the 'to' point.
	 *
	 * @param   event   Drag event.
	 */
	protected void rotateDrag( ControlInputEvent event )
	{
		log.debug( "------[rotateDrag]---------------------------------------------" );
		Component viewComponent = view.getComponent();

//		final Vector3D from     = _dragStartFrom;
//		final Vector3D to       = _dragStartTo;
//		final Vector3D up       = _dragStartUp;
		Matrix3D scene2view = dragStartScene2View;
		log.debug( "scene2view = {}", scene2view.toFriendlyString() );
		Vector3D from = scene2view.inverseRotate( -scene2view.xo, -scene2view.yo, -scene2view.zo );
		log.debug( "from = {}", from.toFriendlyString() );
		var viewDirection = new Vector3D( -scene2view.zx,  -scene2view.zy,  -scene2view.zz );
		log.debug( "viewDirection = {}", viewDirection );

		double viewSize;
		{
			double pixels2units = view.getPixelsToUnitsFactor();
			int componentWidth = viewComponent.getWidth();
			int componentHeight = viewComponent.getHeight();
			double viewWidth = (double)componentWidth * pixels2units;
			double viewHeight = (double)componentHeight * pixels2units;
			viewSize = Math.max( viewWidth, viewHeight );
			log.debug( "component size = {} x {}", componentWidth, componentHeight );
			log.debug( " => pixels2units = {}", pixels2units );
			log.debug( "     => view size = {} x {}", viewWidth, viewHeight );
			log.debug( "          => view size = {}", viewSize );
		}

		double fieldOfView = view.getFieldOfView();
		log.debug( "fieldOfView = {}degrees", Math.toDegrees( fieldOfView ) );
		double distance2width = 2.0 * Math.tan( 0.5 * fieldOfView );
		log.debug( "  => distance2width = {}", distance2width );
		double eyeDistance = viewSize / distance2width;
		log.debug( "      => eyeDistance = {}", eyeDistance );
		var eyePosition = new Vector3D( from.x - eyeDistance * viewDirection.x, from.y - eyeDistance * viewDirection.y, from.z - eyeDistance * viewDirection.z );
		var targetPosition = new Vector3D( from.x + eyeDistance * viewDirection.x, from.y + eyeDistance * viewDirection.y, from.z + eyeDistance * viewDirection.z );
		log.debug( "          => eyePosition = {}", eyePosition );
		log.debug( "             targetPosition = {}", targetPosition );

		double toRadians = view.getPixelsToRadiansFactor();
		double deltaX = -toRadians * (double)event.getDragDeltaX();
		double deltaY = toRadians * (double)event.getDragDeltaY();
		log.debug( "drag amount:{}", Math.toDegrees( deltaX ) );
		log.debug( "  deltaX = DEG {}", Math.toDegrees( deltaX ) );
		log.debug( "  deltaY = DEG {}", Math.toDegrees( deltaY ) );


		Matrix3D orientation     = Matrix3D.getRotationTransform( new Vector3D( 0.0, 0.0, eyeDistance ), Vector3D.POSITIVE_Y_AXIS, deltaX );
		log.debug( "orientation = {}", orientation );

		Matrix3D view2scene = orientation.multiply( scene2view.inverse() );
		log.debug( "* NEW * scene2view = {}", Matrix3D.toFriendlyString( view2scene.inverse() ) );
		view.setScene2View( view2scene.inverse() );

//		final Vector3D orientedUp      = orientation.transform( up );
//
//		Vector3D delta = from.minus( to );
//		delta = orientation.transform( delta );
//
//		Vector3D elevationAxis = Vector3D.cross( delta , orientedUp );
//		elevationAxis = elevationAxis.normalize();
//
//		final Matrix3D elevation = Matrix3D.getRotationTransform( Vector3D.INIT , elevationAxis , deltaY );
//		final Vector3D newUp  = elevation.transform( orientedUp );
//
//		Vector3D newFrom = elevation.transform( delta );
//		newFrom = newFrom.plus( to );
//
//		look( newFrom , to , newUp );
	}
}
