/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2017 Peter S. Heijnen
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
 */
package ab.j3d.model;

import java.util.*;
import javax.swing.*;

import ab.j3d.*;
import ab.j3d.view.control.planar.*;
import org.jetbrains.annotations.*;

/**
 * Content node in {@link Scene}.
 *
 * @author  G.B.M. Rupert
 * @version $Revision$ $Date$
 */
public class ContentNode
{
	/**
	 * Application-assigned ID of this node.
	 */
	@NotNull
	private final Object id;

	/**
	 * Transform for this node.
	 */
	@NotNull
	private Matrix3D transform;

	/**
	 * Use alternate color.
	 */
	private boolean alternate = false;

	/**
	 * Root in the 3D scene associated with this node.
	 */
	@NotNull
	private Node3D node3D;

	/**
	 * Context actions.
	 */
	private final List<Action> contextActions = new ArrayList<Action>();

	/**
	 * Cached collection of nodes the content of this node.
	 */
	private List<Node3DPath> cachedContent = null;

	/**
	 * Cached node oriented {@link Bounds3D} for all contents of this node.
	 */
	private Bounds3D cachedBounds3d = null;

	/**
	 * List of {@link SubPlaneControl}'s attached to this Node.
	 */
	private final List<SubPlaneControl> subPlaneControls = new ArrayList<SubPlaneControl>();

	/**
	 * Supported {@link PlaneControl} of this node.
	 */
	private PlaneControl planeControl = null;

	/**
	 * List of listeners to notify about node events.
	 */
	private final List<ContentNodeUpdateListener> contentNodeUpdateListeners = new ArrayList<ContentNodeUpdateListener>();

	/**
	 * Defines control behavior for the node.
	 */
	private ContentNodeControl control;

	/**
	 * Whether the content node can cast shadows.
	 */
	private boolean castingShadows = true;

	/**
	 * Construct new content node. The <code>materialOverride</code> and
	 * <code>opacity</code> values can be used to provide extra hints for
	 * rendering objects.
	 *
	 * @param   id          Application-assigned ID of this node.
	 * @param   transform   Initial transform (<code>null</code> => identity).
	 * @param   node3D      Root in the 3D scene.
	 */
	public ContentNode( @NotNull Object id, @Nullable Matrix3D transform, @NotNull Node3D node3D )
	{
		this.id = id;
		this.node3D = node3D;
		this.transform = ( transform != null ) ? transform : Matrix3D.IDENTITY;
	}

	/**
	 * Get application-assigned ID of this node.
	 *
	 * @return  Application-assigned ID of this node.
	 */
	@NotNull
	public Object getID()
	{
		return id;
	}

	/**
	 * Test if this node collides with another.
	 *
	 * @param   thatNode    Node to test collision with.
	 *
	 * @return  <code>true</code> if the nodes collide;
	 *          <code>false</code> otherwise.
	 */
	public boolean collidesWith( @Nullable ContentNode thatNode )
	{
		return collidesWith( getTransform(), thatNode );
	}

	/**
	 * Test if this node would collide with another with the specified
	 * transform.
	 *
	 * @param   thisNode2World  Transformation to apply to this node.
	 * @param   thatContentNode        Node to test collision with.
	 *
	 * @return  <code>true</code> if the nodes collide;
	 *          <code>false</code> otherwise.
	 */
	public boolean collidesWith( @NotNull Matrix3D thisNode2World, @Nullable ContentNode thatContentNode )
	{
		boolean result = false;

		if ( ( thatContentNode != null ) && ( this != thatContentNode ) )
		{
			List<Node3DPath> thisContent = getContent();
			List<Node3DPath> thatContent = thatContentNode.getContent();

			if ( !thisContent.isEmpty() && !thatContent.isEmpty() )
			{
				Matrix3D thatNode2World = thatContentNode.getTransform();
				Matrix3D thatNode2ThisNode = thatNode2World.multiplyInverse( thisNode2World );

				for ( Node3DPath thisPath : thisContent )
				{
					Node3D thisNode = thisPath.getNode();
					if ( thisNode instanceof Object3D )
					{
						Object3D thisObject = (Object3D) thisNode;
						Matrix3D thisObject2ThisNode = thisPath.getTransform();
						Matrix3D thatNode2ThisObject = thatNode2ThisNode.multiplyInverse( thisObject2ThisNode );

						for ( Node3DPath thatPath : thatContent )
						{
							Node3D thatNode = thatPath.getNode();
							if ( thatNode instanceof Object3D )
							{
								Object3D thatObject = (Object3D) thatNode;
								Matrix3D thatObject2ThatNode = thatPath.getTransform();
								Matrix3D thatObject2ThisObject = thatObject2ThatNode.multiply( thatNode2ThisObject );

								if ( thisObject.collidesWith( thatObject2ThisObject, thatObject ) )
								{
									result = true;
									break;
								}
							}
						}

						if ( result )
						{
							break;
						}
					}
				}
			}
		}

		return result;
	}

	/**
	 * Returns the combined bounds of all the {@link ab.j3d.model.Object3D}'s this
	 * {@link ContentNode} contains.
	 * <br /><br />
	 * May return <code>null</code> if this {@link ContentNode} doesn't
	 * contains any {@link Object3D}'s.
	 *
	 * @return combined bounds of all the {@link ab.j3d.model.Object3D}'s this
	 * {@link ContentNode} contains.
	 */
	@Nullable
	public Bounds3D getBounds()
	{
		Bounds3D result = cachedBounds3d;
		if ( result == null )
		{
			Node3D node3d = getNode3D();
			result = node3d.calculateBounds( Matrix3D.IDENTITY );
			cachedBounds3d = result;
		}
		return result;
	}

	/**
	 * Get collection of nodes with the content of this node. The returned
	 * collection is cached, so please make no alterations to it.
	 *
	 * @return  Content of this node.
	 */
	@NotNull
	public List<Node3DPath> getContent()
	{
		List<Node3DPath> result = cachedContent;
		if ( result == null )
		{
			var collector = new Node3DCollector( Object3D.class );
			Node3DTreeWalker.walk( collector, getNode3D() );
			result = collector.getCollectedNodes();
			cachedContent = result;
		}

		return result;
	}

	/**
	 * Get the transform for this node.
	 *
	 * @return  Transform for this node.
	 */
	@NotNull
	public Matrix3D getTransform()
	{
		return transform;
	}

	/**
	 * Set the transform for this node.
	 *
	 * @param   transform   Transform to set.
	 */
	public void setTransform( @NotNull Matrix3D transform )
	{
		if ( !transform.equals( this.transform ) )
		{
			this.transform = transform;
			fireTransformUpdated();
		}
	}

	/**
	 * Get root in the 3D scene associated with this node.
	 *
	 * @return  Root in the 3D scene associated with this node.
	 */
	@NotNull
	public Node3D getNode3D()
	{
		return node3D;
	}

	/**
	 * Get root in the 3D scene associated with this node.
	 *
	 * @param   node3D  Root in the 3D scene associated with this node.
	 */
	public void setNode3D( @NotNull Node3D node3D )
	{
		if ( this.node3D != node3D )
		{
			this.node3D = node3D;
			fireContentUpdated();
		}
	}

	/**
	 * Returns true if an alternate color is to be used.
	 *
	 * @return true if an alternate color is to be used.
	 */
	public boolean isAlternate()
	{
		return alternate;
	}

	/**
	 * If set to true draws an alternate color.
	 *
	 * @param alternate whether to use an alternate color or not.
	 */
	public void setAlternate( boolean alternate )
	{
		if ( alternate != this.alternate )
		{
			this.alternate = alternate;
			fireRenderingPropertiesUpdated();
		}
	}

	/**
	 * Returns true if this object is clickable.
	 * @return true if object is clickable.
	 */
	public boolean isClickable()
	{
		return hasContextActions() || hasSubPlaneControls() /*|| hasContentNodeUpdateListeners()*/;
	}

	/**
	 * Add a context action.
	 *
	 * @param   action  Context action to add.
	 */
	public void addContextAction( @NotNull Action action )
	{
		if ( !contextActions.contains( action ) )
		{
			contextActions.add( action );
		}
	}

	/**
	 * Clear all context actions.
	 */
	public void clearContextActions()
	{
		contextActions.clear();
	}

	/**
	 * Returns all the context actions that apply to this node.
	 *
	 * @return  Context actions.
	 */
	public List<Action> getContextActions()
	{
		return Collections.unmodifiableList( contextActions );
	}

	/**
	 * Test if this node has any context actions.
	 *
	 * @return  <code>true</code> if any context actions were added;
	 *          <code>false</code> otherwise.
	 */
	private boolean hasContextActions()
	{
		return !contextActions.isEmpty();
	}

	/**
	 * Remove context action.
	 *
	 * @param   action  Context action to remove.
	 */
	public void removeContextAction( @NotNull Action action )
	{
		contextActions.remove( action );
	}

	/**
	 * Add a sub-plane control.
	 *
	 * @param   subPlaneControl     Sub-plane control to add.
	 */
	public void addSubPlaneControl( @NotNull SubPlaneControl subPlaneControl )
	{
		subPlaneControls.add( subPlaneControl );
	}

	/**
	 * Clear all sub-plane controls.
	 */
	public void clearSubPlaneControls()
	{
		subPlaneControls.clear();
	}

	/**
	 * Returns all the sub-plane controls.
	 *
	 * @return  Sub-plane controls.
	 */
	public List<SubPlaneControl> getSubPlaneControls()
	{
		return Collections.unmodifiableList( subPlaneControls );
	}

	/**
	 * Test if this node has any sub-plane controls.
	 *
	 * @return  <code>true</code> if any sub-plane control is added;
	 *          <code>false</code> otherwise.
	 */
	private boolean hasSubPlaneControls()
	{
		return !subPlaneControls.isEmpty();
	}

	/**
	 * Remove sub-plane control.
	 *
	 * @param   subPlaneControl     Sub-plane control to remove.
	 */
	public void removeSubPlaneControl( @NotNull SubPlaneControl subPlaneControl )
	{
		subPlaneControls.remove( subPlaneControl );
	}

	/**
	 * Add listener for events about updated to this node.
	 *
	 * @param   listener    Listener to add.
	 */
	public void addContentNodeUpdateListener( @NotNull ContentNodeUpdateListener listener )
	{
		if ( contentNodeUpdateListeners.contains( listener ) )
		{
			throw new IllegalArgumentException( "already registered" );
		}

		contentNodeUpdateListeners.add( listener );
	}

	/**
	 * Remove listener for events about updated to this node.
	 *
	 * @param   listener    Listener to remove.
	 */
	public void removeContentNodeUpdateListener( ContentNodeUpdateListener listener )
	{
		contentNodeUpdateListeners.remove( listener );
	}

	/**
	 * Send event about updated node rendering properties to all registered
	 * listeners.
	 */
	public void fireRenderingPropertiesUpdated()
	{
		List<ContentNodeUpdateListener> listeners = contentNodeUpdateListeners;
		if ( !listeners.isEmpty() )
		{
			var event = new ContentNodeUpdateEvent( this, ContentNodeUpdateEvent.RENDERING_PROPERTIES_UPDATED );

			for ( ContentNodeUpdateListener listener : listeners )
			{
				listener.renderingPropertiesUpdated( event );
			}
		}
	}

	/**
	 * Send event about updated node transform to all registered listeners.
	 */
	public void fireTransformUpdated()
	{
		//reset bounds
		cachedBounds3d = null;

		List<ContentNodeUpdateListener> listeners = contentNodeUpdateListeners;
		if ( !listeners.isEmpty() )
		{
			var event = new ContentNodeUpdateEvent( this, ContentNodeUpdateEvent.TRANSFORM_UPDATED );

			for ( ContentNodeUpdateListener listener : listeners )
			{
				listener.transformUpdated( event );
			}
		}
	}

	/**
	 * Send event about updated node content to all registered listeners.
	 */
	public void fireContentUpdated()
	{
		//reset bounds and content
		cachedContent = null;
		cachedBounds3d = null;

		List<ContentNodeUpdateListener> listeners = contentNodeUpdateListeners;
		if ( !listeners.isEmpty() )
		{
			var event = new ContentNodeUpdateEvent( this, ContentNodeUpdateEvent.CONTENT_UPDATED );

			for ( ContentNodeUpdateListener listener : listeners )
			{
				listener.contentsUpdated( event );
			}
		}
	}

	/**
	 * Get plane control.
	 *
	 * @return  Plane control;
	 *          <code>null</code> if no plane control is set.
	 */
	@Nullable
	public PlaneControl getPlaneControl()
	{
		return planeControl;
	}

	/**
	 * Set plane control.
	 *
	 * @param   planeControl    Plane control to set or <code>null</code> to
	 *                          disable plane control.
	 */
	public void setPlaneControl( @Nullable PlaneControl planeControl )
	{
		this.planeControl = planeControl;
	}

	@Override
	public String toString()
	{
		return super.toString() + "[id=" + id +
		       ", transform=" + transform.toShortFriendlyString() +
		       ", alternate=" + alternate +
		       ", node3D=" + node3D +
		       ", contextActions=" + contextActions +
		       ", cachedContent=" + cachedContent +
		       ", cachedBounds3d=" + ( cachedBounds3d != null ? cachedBounds3d.toFriendlyString() : "null" ) +
		       ", subPlaneControls=" + subPlaneControls +
		       ", planeControl=" + planeControl +
		       ", contentNodeUpdateListeners=" + contentNodeUpdateListeners +
		       ", control=" + control +
		       ", castingShadows=" + castingShadows +
		       ']';
	}

	/**
	 * Returns the control for this content node.
	 *
	 * @return  Control.
	 */
	@Nullable
	public ContentNodeControl getControl()
	{
		return control;
	}

	/**
	 * Sets the control for this content node.
	 *
	 * @param   control     Control to be set.
	 */
	public void setControl( @Nullable ContentNodeControl control )
	{
		this.control = control;
	}

	/**
	 * Returns whether the content node can cast shadows.
	 *
	 * @return  <code>true</code> if the content node can cast shadows.
	 */
	public boolean isCastingShadows()
	{
		return castingShadows;
	}

	/**
	 * Sets whether the content node can cast shadows.
	 *
	 * @param   castingShadows  <code>true</code> to allow shadow casting.
	 */
	public void setCastingShadows( boolean castingShadows )
	{
		this.castingShadows = castingShadows;
	}
}
