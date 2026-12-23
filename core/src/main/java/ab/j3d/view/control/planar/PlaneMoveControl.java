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

import org.jspecify.annotations.*;
import java.awt.*;

import ab.j3d.*;
import ab.j3d.control.*;
import ab.j3d.model.*;
import ab.j3d.view.*;

/**
 * This implementation of {@link PlaneControl} moves the selected node on a
 * fixed plane.
 *
 * @author  Peter S. Heijnen
 * @version $Revision$ $Date$
 */
public class PlaneMoveControl
	extends AbstractPlaneControl
{
	/**
	 * Transformation from drag plane to WCS.
	 */
	private final Matrix3D plane2wcs;

	/**
	 * Drag plane is two-sided vs. one-sided.
	 */
	private final boolean twoSidedPlane;

	/**
	 * Node transform when drag operation started.
	 */
	private @Nullable Matrix3D startTransform;

	/**
	 * Manipulation mode.
	 */
	public enum ManipulationMode
	{
		/**
		 * Not manipulating anything.
		 */
		NONE,

		/**
		 * Move.
		 */
		MOVE,

		/**
		 * Rotate.
		 */
		ROTATE
	}

	/**
	 * Current manipulation mode.
	 */
	private ManipulationMode manipulationMode;

	/**
	 * Create control.
	 *
	 * @param   plane2wcs       Transformation from drag plane to WCS.
	 * @param   twoSidedPlane   Plane is two-sided vs. one-sided.
	 */
	public PlaneMoveControl( Matrix3D plane2wcs, boolean twoSidedPlane )
	{
		this.plane2wcs = plane2wcs;
		this.twoSidedPlane = twoSidedPlane;
		startTransform = null;
		manipulationMode = ManipulationMode.NONE;
	}

	public Matrix3D getPlane2Wcs()
	{
		return plane2wcs;
	}

	public boolean isPlaneTwoSided()
	{
		return twoSidedPlane;
	}

	/**
	 * Get manipulation mode.
	 *
	 * @return  Manipulation mode.
	 */
	public ManipulationMode getManipulationMode()
	{
		return manipulationMode;
	}

	@Override
	public boolean mousePressed( ControlInputEvent event, ContentNode contentNode, Vector3D wcsStart )
	{
		ManipulationMode manipulationMode;

		if ( super.mousePressed( event, contentNode, wcsStart ) )
		{
			manipulationMode = event.isControlDown() ? ManipulationMode.ROTATE : ManipulationMode.MOVE;
		}
		else
		{
			manipulationMode = ManipulationMode.NONE;
		}

		startTransform = contentNode.getTransform();
		this.manipulationMode = manipulationMode;

		return ( manipulationMode != ManipulationMode.NONE );
	}

	@Override
	public void mouseDragged( ControlInputEvent event, ContentNode contentNode, Vector3D wcsPoint )
	{
		super.mouseDragged( event, contentNode, wcsPoint );

		drag( contentNode, event );
	}

	@Override
	public void mouseReleased( ControlInputEvent event, ContentNode contentNode, Vector3D wcsPoint )
	{
		super.mouseReleased( event, contentNode, wcsPoint );
		drag( contentNode, event );
	}

	public void paintOverlay( View3D view, Graphics2D g2d )
	{
	}

	/**
	 * Perform drag operation.
	 *
	 * @param   contentNode     Node that is being controlled.
	 * @param   event           Event from control.
	 */
	protected void drag( ContentNode contentNode, ControlInputEvent event )
	{
		switch ( getManipulationMode() )
		{
			case MOVE :
				contentNode.setTransform( startTransform.setTranslation( getNodeEnd() ) );
				break;

			case ROTATE :
				double toDegrees         = Math.toDegrees( View3D.DEFAULT_PIXELS_TO_RADIANS_FACTOR );
				double verticalDegrees   = -toDegrees * (double)event.getDragDeltaY();
				double horizontalDegrees =  toDegrees * (double)event.getDragDeltaX();

				Matrix3D rotation = Matrix3D.getTransform( 0.0, 0.0, verticalDegrees - horizontalDegrees, 0.0, 0.0, 0.0 );
				contentNode.setTransform( rotation.multiply( startTransform ) );
				break;
		}
	}

	/**
	 * Get end point for node of drag operation in the world coordinate system (WCS).
	 *
	 * @return  End point for node of drag operation in WCS.
	 */
	protected Vector3D getNodeEnd()
	{
		Matrix3D nodeTransform = startTransform;
		Vector3D wcsDelta      = getWcsDelta();

		return wcsDelta.plus( nodeTransform.xo, nodeTransform.yo, nodeTransform.zo );
	}
}
