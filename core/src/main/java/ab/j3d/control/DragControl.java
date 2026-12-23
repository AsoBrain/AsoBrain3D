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

import java.util.*;

import ab.j3d.*;
import ab.j3d.geom.*;
import ab.j3d.model.*;
import ab.j3d.view.*;
import org.jspecify.annotations.*;

/**
 * Basic implementation of a control to drag stuff.
 *
 * @author  Peter S. Heijnen
 * @version $Revision$ $Date$
 */
public abstract class DragControl
	extends MouseControl
{
	/**
	 * Registered draggers.
	 */
	private final List<Dragger> draggers = new ArrayList<Dragger>();

	/**
	 * Active dragger.
	 */
	protected @Nullable Dragger activeDragger = null;

	/**
	 * Dragged node.
	 */
	protected @Nullable ContentNode draggedNode = null;

	/**
	 * Plane used for dragging operation.
	 */
	protected @Nullable Matrix3D wcsDragPlane = null;

	/**
	 * Calculate plane to use for dragging operation. Parameters and result
	 * are all in the same coordinate system. This makes sure that the
	 * pointer ray is not parallel to the reference Z=0 plane. The result is
	 * the reference translates to the specified point.
	 *
	 * @param   orientedPlane   Reference plane for dragging.
	 * @param   pointerRay      Pointer ray.
	 * @param   point           Point on drag plane.
	 *
	 * @return  Plane on which dragging should take place;
	 *          <code>null</code> if no drag plane is available.
	 */
	public static @Nullable Matrix3D getDragPlane( Matrix3D orientedPlane, Ray3D pointerRay, Vector3D point )
	{
		Vector3D pointerDirection = pointerRay.getDirection();
		boolean pointerRayParallelToPlane = MathTools.almostEqual( 0.0, Vector3D.dot( orientedPlane.xz, orientedPlane.yz, orientedPlane.zz, pointerDirection.x, pointerDirection.y, pointerDirection.z ) );
		return !pointerRayParallelToPlane ? orientedPlane .setTranslation( point ) : null;
	}

	@Override
	public void mousePressed( ControlInputEvent event )
	{
		if ( isEnabled() && event.isMouseButton1Down() )
		{
			ViewControlInput viewControlInput = event.getSource();
			View3D           view             = viewControlInput.getView();
			Scene            scene            = view.getScene();

			for( Face3DIntersection intersection : event.getIntersections() )
			{
				ContentNode node = scene.getContentNode( intersection.getObjectID() );
				if ( node != null )
				{
					if ( dragStart( event, node, intersection ) )
					{
						if ( activeDragger != null )
						{
							startCapture( event );
						}
						break;
					}
				}
			}
		}
	}

	@Override
	public void mouseDragged( ControlInputEvent event )
	{
		if ( activeDragger != null )
		{
			dragTo( event );
		}
	}

	@Override
	public void mouseReleased( ControlInputEvent event )
	{
		if ( activeDragger != null )
		{
			dragTo( event );
			dragEnd( event );
			dragStop();
		}
	}

	/**
	 * Add dragger to this control.
	 *
	 * @param   dragger     Dragger to add.
	 */
	public void addDragger( Dragger dragger )
	{
		draggers.add( dragger );
	}

	/**
	 * Try to start drag operation.
	 *
	 * @param   event           Event from control.
	 * @param   node            Node to test (never <code>null</code>).
	 * @param   intersection    Intersection with node.
	 *
	 * @return  <code>true</code> to stop trying to drag;
	 *          <code>false</code> if we should continue.
	 */
	protected boolean dragStart( ControlInputEvent event, ContentNode node, Face3DIntersection intersection )
	{
		boolean result = false;

		for ( Dragger dragger : draggers )
		{
			Matrix3D wcsDragPlane = dragger.dragStart( event, node, event.getPointerRay(), intersection );
			if ( wcsDragPlane != null )
			{
				activeDragger = dragger;
				draggedNode = node;
				this.wcsDragPlane = wcsDragPlane;
				result = true;
				break;
			}
		}

		return result;
	}

	/**
	 * Perform dragging.
	 *
	 * @param   event   Event from control.
	 */
	protected void dragTo( ControlInputEvent event )
	{
		Dragger activeDragger = this.activeDragger;
		if ( activeDragger != null )
		{
			Matrix3D wcsDragPlane = this.wcsDragPlane;

			Vector3D wcsPoint = GeometryTools.getIntersectionBetweenRayAndPlane( wcsDragPlane, true, event.getPointerRay() );
			if ( wcsPoint != null )
			{
				activeDragger.dragTo( event, draggedNode, wcsDragPlane.inverseRotate( wcsPoint.minus( wcsDragPlane.xo, wcsDragPlane.yo, wcsDragPlane.zo ) ) );
			}
		}
	}

	/**
	 * End drag operation.
	 *
	 * @param   event   Event from control.
	 */
	protected void dragEnd( ControlInputEvent event )
	{
		activeDragger.dragEnd( event, draggedNode );
	}

	/**
	 * Stop dragging.
	 */
	protected void dragStop()
	{
		activeDragger = null;
		draggedNode = null;
		wcsDragPlane = null;
		stopCapture();
	}

	/**
	 * Interface to drag nodes.
	 */
	public interface Dragger
	{
		/**
		 * Calculate plane to use for dragging operation. Parameters and result
		 * are in world coordinates (WCS).
		 *
		 * @param   event           Event from control.
		 * @param   node            Node to drag.
		 * @param   pointerRay      Pointer ray.
		 * @param   intersection    Intersection between pointer and node.
		 *
		 * @return  Plane on which dragging should take place (plane to wcs);
		 *          <code>null</code> if no drag plane is available.
		 */
		Matrix3D dragStart( ControlInputEvent event, ContentNode node, Ray3D pointerRay, Face3DIntersection intersection );

		/**
		 * Drag node.
		 *
		 * @param   event       Event from control.
		 * @param   node        Node being dragged.
		 * @param   planeDelta  Movement on plane during drag operation.
		 */
		void dragTo( ControlInputEvent event, ContentNode node, Vector3D planeDelta );

		/**
		 * End drag operation.
		 *
		 * @param   event       Event from control.
		 * @param   node        Node being dragged.
		 */
		void dragEnd( ControlInputEvent event, ContentNode node );
	}
}
