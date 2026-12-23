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
package ab.j3d.awt.view;

import org.jspecify.annotations.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

import ab.j3d.*;
import ab.j3d.control.*;
import ab.j3d.geom.*;
import ab.j3d.model.*;
import ab.j3d.view.*;
import ab.j3d.view.control.planar.*;

/**
 * This class implements the default control and overlay painter for
 * {@link ContentNode}s. It is automatically attached to all
 * {@link View3D}s by {@link RenderEngine}.
 *
 * TODO: This class is starting to do too many different things (or even the same things in different ways). Should be split.
 *
 * @author  Jark Reijerink
 * @author  Peter S. Heijnen
 * @version $Revision$ $Date$
 */
public class DefaultViewControl
	extends MouseControl
	implements ViewOverlay
{
	/**
	 * List of registered views.
	 */
	private final List<View3D> views = new ArrayList<View3D>();

	/**
	 * Currently node being controlled.
	 */
	private @Nullable ContentNode node = null;

	/**
	 * Drag plane in WCS for active control.
	 */
	private @Nullable Matrix3D plane2wcs = null;

	/**
	 * Currently active node control.
	 */
	private @Nullable ContentNodeControl control = null;

	/**
	 * Currently active plane control.
	 */
	private @Nullable PlaneControl planeControl = null;

	/**
	 * Currently active sub-plane control.
	 */
	private @Nullable SubPlaneControl subPlaneControl = null;

	/**
	 * Currently active scene plane control.
	 */
	private @Nullable ScenePlaneControl scenePlaneControl = null;

	/**
	 * Point where the mouse was last clicked.
	 */
	private @Nullable Ray3D previousRay = null;

	/**
	 * Content nodes associated with the last click.
	 */
	private @Nullable List<ContentNode> previousContentNodes = null;

	/**
	 * Content nodes that the mouse has entered.
	 */
	private @Nullable ContentNode hoverNode = null;

	/**
	 * Returns content nodes with a {@link ContentNodeControl} in the appropriate order
	 * for the given event.
	 *
	 * <p>
	 * This implementation sorts based on {@link ContentNodeControl#getDepth(Ray3D)}
	 * only. To apply additional (or different) sorting, override this method.
	 *
	 * @param   event   Control input event.
	 *
	 * @return  Sorted list of content nodes with a <code>NodeControl</code>.
	 */
	protected List<ContentNode> getControlledContentNodes( ControlInputEvent event )
	{
		ViewControlInput source = event.getSource();
		View3D view = source.getView();
		Scene scene = view.getScene();
		Ray3D pointerRay = event.getPointerRay();

		List<ContentNode> contentNodes = scene.getContentNodes();
		Map<ContentNodeControl,Double> controlDepths = new HashMap<ContentNodeControl, Double>();

		for ( Iterator<ContentNode> it = contentNodes.iterator(); it.hasNext(); )
		{
			ContentNode contentNode = it.next();

			ContentNodeControl control = contentNode.getControl();
			if ( control == null )
			{
				it.remove();
			}
			else
			{
				Double depth = control.getDepth( pointerRay );
				if ( depth == null )
				{
					it.remove();
				}
				else
				{
					controlDepths.put( control, depth );
				}
			}
		}

		Collections.sort( contentNodes, new Comparator<ContentNode>()
		{
			public int compare( ContentNode o1, ContentNode o2 )
			{
				int result = 0;

				ContentNodeControl control1 = o1.getControl();
				ContentNodeControl control2 = o2.getControl();

				if ( ( control1 != null ) && ( control2 != null ) ) /* always true */
				{
					result = control2.getPrecedence() - control1.getPrecedence();
					if ( result == 0 )
					{
						Double depth1 = controlDepths.get( control1 );
						Double depth2 = controlDepths.get( control2 );
						if ( ( depth1 != null ) && ( depth2 != null ) ) /* always true */
						{
							result = depth1.compareTo( depth2 );
						}
					}
				}

				return result;
			}
		} );

		return contentNodes;
	}

	@Override
	public void mouseClicked( ControlInputEvent event )
	{
		if ( event.isMouseButton3Down() )
		{
			ViewControlInput viewControlInput = event.getSource();
			View3D view = viewControlInput.getView();
			Scene scene = view.getScene();

			for( Face3DIntersection intersection : event.getIntersections() )
			{
				ContentNode contentNode = scene.getContentNode( intersection.getObjectID() );
				if ( contentNode != null )
				{
					List<Action> actions = contentNode.getContextActions();
					if ( !actions.isEmpty() )
					{
						JPopupMenu popup = new ContentNodeContextMenu( null, event, contentNode, intersection );

						for ( Action action : actions )
						{
							popup.add( action );
						}

						popup.show( event.getSourceComponent(), event.getX(), event.getY() );
						break;
					}
				}
			}
		}
	}

	@Override
	public void mousePressed( ControlInputEvent event )
	{
		ViewControlInput viewControlInput = event.getSource();
		View3D view = viewControlInput.getView();
		Scene scene = view.getScene();

		List<ContentNode> controlledContentNodes;
		if ( previousRay != null && previousRay.equals( event.getPointerRay() ) )
		{
			controlledContentNodes = previousContentNodes;
			if ( controlledContentNodes.size() > 1 )
			{
				controlledContentNodes.add( controlledContentNodes.remove( 0 ) );
			}
		}
		else
		{
			controlledContentNodes = getControlledContentNodes( event );
			previousRay = event.getPointerRay();
			previousContentNodes = controlledContentNodes;
		}

		for ( ContentNode contentNode : controlledContentNodes )
		{
			ContentNodeControl control = contentNode.getControl();
			if ( ( control != null ) && control.mousePressed( event, contentNode ) )
			{
				this.node = contentNode;
				this.control = control;

				// Fix order of '_previousContentNodes' (this node's control must come first).
				for ( int i = 0; i < controlledContentNodes.indexOf( contentNode ); i++ )
				{
					controlledContentNodes.add( controlledContentNodes.remove( 0 ) );
				}

				updateViews();
				startCaptureOnDrag( event );
				break;
			}
		}

		Ray3D pointerRay = event.getPointerRay();

		if ( !isCaptured() )
		{
			for( Face3DIntersection intersection : event.getIntersections() )
			{
				ContentNode node = scene.getContentNode( intersection.getObjectID() );
				if ( node != null )
				{
					PlaneControl planeControl = node.getPlaneControl();
					if ( ( planeControl != null ) && planeControl.isEnabled() )
					{
						Vector3D wcsPoint         = intersection.getIntersectionPoint();
						Matrix3D controlPlane2wcs = planeControl.getPlane2Wcs();
						Matrix3D plane2wcs        = controlPlane2wcs.setTranslation( wcsPoint );

						Vector3D pointerDirection = pointerRay.getDirection();

						if ( !MathTools.almostEqual( Vector3D.dot( pointerDirection.x, pointerDirection.y, pointerDirection.z, plane2wcs.xz, plane2wcs.yz, plane2wcs.zz ), 0.0 ) &&
							 planeControl.mousePressed( event, node, wcsPoint ) )
						{
							this.node         = node;
							this.plane2wcs    = plane2wcs;
							this.planeControl = planeControl;

							updateViews();
							startCapture( event );
							break;
						}
					}

					for ( SubPlaneControl subPlaneControl : node.getSubPlaneControls() )
					{
						if ( subPlaneControl.isEnabled() )
						{
							Matrix3D plane2node = subPlaneControl.getPlane2Node();
							Matrix3D node2wcs   = node.getTransform();
							Matrix3D plane2wcs  = plane2node.multiply( node2wcs );

							Vector3D wcsPoint = GeometryTools.getIntersectionBetweenRayAndPlane( plane2wcs, subPlaneControl.isPlaneTwoSided(), pointerRay );
							if ( wcsPoint != null )
							{
								Vector3D planePoint = plane2wcs.inverseTransform( wcsPoint );

								if ( ( planePoint.x >= 0.0 ) && ( planePoint.y >= 0.0 ) && ( planePoint.x <= subPlaneControl.getPlaneWidth() ) && ( planePoint.y <= subPlaneControl.getPlaneHeight() ) )
								{
									if ( subPlaneControl.mousePressed( event, node, planePoint.x, planePoint.y ) )
									{
										this.node            = node;
										this.plane2wcs       = plane2wcs;
										this.subPlaneControl = subPlaneControl;

										updateViews();

										startCapture( event );
										break;
									}
								}
							}
						}
					}
				}

				if ( isCaptured() )
				{
					break;
				}
			}
		}

		if ( !isCaptured() )
		{
			for ( ScenePlaneControl planeControl : scene.getPlaneControls() )
			{
				if ( planeControl.isEnabled() )
				{
					Matrix3D plane2wcs  = planeControl.getPlane2Wcs();

					Vector3D wcsPoint = GeometryTools.getIntersectionBetweenRayAndPlane( plane2wcs, planeControl.isPlaneTwoSided(), pointerRay );
					if ( wcsPoint != null )
					{
						Vector3D planePoint = plane2wcs.inverseTransform( wcsPoint );

						Rectangle2D bounds = planeControl.getPlaneBounds();
						if ( bounds.contains( planePoint.x, planePoint.y ) )
						{
							if ( planeControl.mousePressed( event, planePoint.x, planePoint.y ) )
							{
								this.plane2wcs         = plane2wcs;
								scenePlaneControl = planeControl;

								updateViews();

								startCapture( event );
								break;
							}
						}
					}
				}
			}
		}
	}

	@Override
	public void mouseDragged( ControlInputEvent event )
	{
		ContentNode       node              = this.node;
		ContentNodeControl control           = this.control;
		PlaneControl      planeControl      = this.planeControl;
		SubPlaneControl   subPlaneControl   = this.subPlaneControl;
		ScenePlaneControl scenePlaneControl = this.scenePlaneControl;

		if ( control != null )
		{
			if ( control.mouseDragged( event, node ) )
			{
				if ( !isCaptured() )
				{
					startCapture( event );
					updateViews();
				}
			}
		}

		if ( isCaptured() )
		{
			Matrix3D plane2wcs = this.plane2wcs;
			if ( plane2wcs != null )
			{
				if ( planeControl != null )
				{
					Vector3D wcsPoint = GeometryTools.getIntersectionBetweenRayAndPlane( plane2wcs, planeControl.isPlaneTwoSided(), event.getPointerRay() );
					/**
					 * The wcsPoint can be null, this is done to accomplish elevation.
					 * Be sure to handle it in the planeControl's mouseDragged method.
					 */
					planeControl.mouseDragged( event, node, wcsPoint );
					updateViews();
				}

				if ( subPlaneControl != null )
				{
					Vector3D wcsPoint = GeometryTools.getIntersectionBetweenRayAndPlane( plane2wcs, subPlaneControl.isPlaneTwoSided(), event.getPointerRay() );
					if ( wcsPoint != null )
					{
						Vector3D planePoint = plane2wcs.inverseTransform( wcsPoint );
						subPlaneControl.mouseDragged( event, node, planePoint.x, planePoint.y );
						updateViews();
					}
				}

				if ( scenePlaneControl != null )
				{
					Vector3D wcsPoint = GeometryTools.getIntersectionBetweenRayAndPlane( plane2wcs, scenePlaneControl.isPlaneTwoSided(), event.getPointerRay() );
					if ( wcsPoint != null )
					{
						Vector3D planePoint = plane2wcs.inverseTransform( wcsPoint );
						scenePlaneControl.mouseDragged( event, planePoint.x, planePoint.y );
						updateViews();
					}
				}
			}
		}
	}

	@Override
	public void mouseReleased( ControlInputEvent event )
	{
		if ( !event.isMouseButtonDown() )
		{
			ContentNode       node              = this.node;
			ContentNodeControl control           = this.control;
			PlaneControl      planeControl      = this.planeControl;
			SubPlaneControl   subPlaneControl   = this.subPlaneControl;
			ScenePlaneControl scenePlaneControl = this.scenePlaneControl;

			if ( control != null )
			{
				control.mouseReleased( event, node );
				updateViews();
			}

			if ( isCaptured() )
			{
				Matrix3D plane2wcs = this.plane2wcs;
				if ( plane2wcs != null )
				{
					if ( planeControl != null )
					{
						Vector3D wcsPoint = GeometryTools.getIntersectionBetweenRayAndPlane( plane2wcs, planeControl.isPlaneTwoSided(), event.getPointerRay() );
						if ( wcsPoint != null )
						{
							planeControl.mouseReleased( event, node, wcsPoint );
							updateViews();
						}
					}

					if ( subPlaneControl != null )
					{
						Vector3D wcsPoint = GeometryTools.getIntersectionBetweenRayAndPlane( plane2wcs, subPlaneControl.isPlaneTwoSided(), event.getPointerRay() );
						if ( wcsPoint != null )
						{
							Vector3D planePoint = plane2wcs.inverseTransform( wcsPoint );
							subPlaneControl.mouseReleased( event, node, planePoint.x, planePoint.y );
							updateViews();
						}
					}

					if ( scenePlaneControl != null )
					{
						Vector3D wcsPoint = GeometryTools.getIntersectionBetweenRayAndPlane( plane2wcs, scenePlaneControl.isPlaneTwoSided(), event.getPointerRay() );
						if ( wcsPoint != null )
						{
							Vector3D planePoint = plane2wcs.inverseTransform( wcsPoint );
							scenePlaneControl.mouseReleased( event, planePoint.x, planePoint.y );
							updateViews();
						}
					}
				}
			}
		}

		this.node              = null;
		this.plane2wcs         = null;
		this.control           = null;
		this.planeControl      = null;
		this.subPlaneControl   = null;
		this.scenePlaneControl = null;
	}

	@Override
	public void mouseMoved( ControlInputEvent event )
	{
		ViewControlInput viewControlInput = event.getSource();
		View3D view = viewControlInput.getView();
		Scene scene = view.getScene();

		boolean update = false;

		ContentNode hoverNode = null;

		List<ContentNode> controlledContentNodes = getControlledContentNodes( event );
		for ( ContentNode contentNode : controlledContentNodes )
		{
			ContentNodeControl control = contentNode.getControl();
			if ( control != null )
			{
				if ( control.getDepth( event.getPointerRay() ) != null )
				{
					hoverNode = contentNode;
					break;
				}
			}
		}

		ContentNode currentHoverNode = this.hoverNode;
		if ( currentHoverNode != hoverNode )
		{
			if ( currentHoverNode != null )
			{
				ContentNodeControl control = currentHoverNode.getControl();
				if ( control != null )
				{
					control.mouseExited( event, currentHoverNode );
				}
			}

			if ( hoverNode != null )
			{
				ContentNodeControl control = hoverNode.getControl();
				if ( control != null )
				{
					control.mouseEntered( event, hoverNode );
					control.mouseMoved( event, hoverNode );
				}
			}

			this.hoverNode = hoverNode;
		}

		for ( ScenePlaneControl planeControl : scene.getPlaneControls() )
		{
			if ( planeControl.isEnabled() )
			{
				Matrix3D plane2wcs = planeControl.getPlane2Wcs();

				Vector3D wcsPoint = GeometryTools.getIntersectionBetweenRayAndPlane( plane2wcs, planeControl.isPlaneTwoSided(), event.getPointerRay() );
				if ( wcsPoint != null )
				{
					Vector3D planePoint = plane2wcs.inverseTransform( wcsPoint );

					Rectangle2D bounds = planeControl.getPlaneBounds();
					if ( bounds.contains( planePoint.x, planePoint.y ) )
					{
						planeControl.mouseMoved( event, planePoint.x, planePoint.y );
						update = true;
					}
				}
			}
		}

		if ( update )
		{
			view.update();
		}
	}

	public void addView( View3D view )
	{
		views.add( view );
	}

	public void removeView( View3D view )
	{
		views.remove( view );
	}

	/**
	 * Update all views.
	 */
	protected void updateViews()
	{
		for ( View3D view : views )
		{
			view.update();
		}
	}

	public void paintOverlay( View3D view, Graphics2D g2d )
	{
		Scene scene = view.getScene();
		for ( ContentNode node : scene.getContentNodes() )
		{
			ContentNodeControl control = node.getControl();
			if ( ( control instanceof ViewOverlay ) )
			{
				ViewOverlay overlay = (ViewOverlay)control;
				overlay.paintOverlay( view, g2d );
			}
		}

		Matrix3D          plane2wcs         = this.plane2wcs;
		PlaneControl      planeControl      = this.planeControl;
		SubPlaneControl   subPlaneControl   = this.subPlaneControl;

		if ( ( planeControl != null ) && ( planeControl.isEnabled() ) )
		{
			Matrix3D  wcs2view   = view.getScene2View();
			Matrix3D  plane2view = plane2wcs.multiply( wcs2view );
			Projector projector  = view.getProjector();

			var planarGraphics2D = new PlanarGraphics2D( g2d, plane2view, projector );
			planeControl.paintOverlay( view, g2d );
			planarGraphics2D.dispose();
		}

		if ( ( subPlaneControl != null ) && ( subPlaneControl.isEnabled() ) )
		{
			Matrix3D  wcs2view   = view.getScene2View();
			Matrix3D  plane2view = plane2wcs.multiply( wcs2view );
			Projector projector  = view.getProjector();

			var planarGraphics2D = new PlanarGraphics2D( g2d, plane2view, projector );
			subPlaneControl.paint( view, planarGraphics2D );
			planarGraphics2D.dispose();
		}

		for ( ScenePlaneControl scenePlaneControl : scene.getPlaneControls() )
		{
			if ( scenePlaneControl.isVisible( view ) )
			{
				Matrix3D controlPlane2wcs = scenePlaneControl.getPlane2Wcs();
				Matrix3D wcs2view = view.getScene2View();
				Matrix3D plane2view = controlPlane2wcs.multiply( wcs2view );
				Projector projector = view.getProjector();

				var planarGraphics2D = new PlanarGraphics2D( g2d, plane2view, projector );
				scenePlaneControl.paint( view, planarGraphics2D );
				planarGraphics2D.dispose();
			}
		}
	}
}
