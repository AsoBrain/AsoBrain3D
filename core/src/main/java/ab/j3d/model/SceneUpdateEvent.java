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
 * Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA
 * ====================================================================
 */
package ab.j3d.model;

import org.jspecify.annotations.*;
import java.util.*;

/**
 * Event fired by {@link Scene}.
 *
 * @author  Peter S. Heijnen
 * @version $Revision$ $Date$
 */
public class SceneUpdateEvent
	extends EventObject
{
	/**
	 * ID for event to indicate that a node was updated.
	 */
	public static final int CONTENT_NODE_ADDED = 0;

	/**
	 * ID for event to indicate that a node was updated.
	 */
	public static final int CONTENT_NODE_REMOVED = 1;

	/**
	 * ID for event to indicate that a node's content was updated.
	 */
	public static final int CONTENT_NODE_CONTENT_UPDATED = 2;

	/**
	 * ID for event to indicate that a node property has changed.
	 */
	public static final int CONTENT_NODE_PROPERTY_CHANGED = 3;

	/**
	 * ID for event to indicate that the scene's ambient light has changed.
	 */
	public static final int AMBIENT_LIGHT_CHANGED = 4;

	/**
	 * ID for event to indicate that scene animation was started.
	 */
	public static final int ANIMATION_STARTED = 5;

	/**
	 * ID for event to indicate that scene animation was stopped.
	 */
	public static final int ANIMATION_STOPPED = 6;

	/**
	 * Serialized data version.
	 */
	private static final long serialVersionUID = -6457043864762971513L;

	/**
	 * Event ID.
	 */
	private final int id;

	/**
	 * Related node.
	 */
	private final ContentNode node;

	/**
	 * Construct event.
	 *
	 * @param   scene   Origin of event.
	 * @param   id      Event ID.
	 * @param   node    Related node.
	 */
	public SceneUpdateEvent( Scene scene, int id, @Nullable ContentNode node )
	{
		super( scene );
		this.id = id;
		this.node = node;
	}

	/**
	 * Get event ID.
	 *
	 * @return  Event ID.
	 */
	public int getId()
	{
		return id;
	}

	/**
	 * Get related node.
	 *
	 * @return  Related node.
	 */
	public ContentNode getNode()
	{
		return node;
	}
}