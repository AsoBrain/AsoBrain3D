/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2013 Peter S. Heijnen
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

import lombok.*;
import ab.j3d.*;
import org.jspecify.annotations.*;

/**
 * Path to a {@link Node3D}, keeping track of the path leading upto this node
 * and the combined transformation matrix at the node.
 *
 * @author Peter S. Heijnen
 */
public class Node3DPath
{
	/**
	 * Parent path element. This is {@code null} for the 'root'.
	 */
	private final @Nullable Node3DPath parent;

	/**
	 * Combined transformation matrix at the node.
	 */
	@Getter
	private final Matrix3D transform;

	/**
	 * {@link Node3D} to which this path leads.
	 */
	@Getter
	private final Node3D node;

	public Node3DPath( @Nullable Node3DPath parent, Matrix3D transform, Node3D node )
	{
		this.parent = parent;
		this.transform = transform;
		this.node = node;
	}

	/**
	 * Get parent path element. This is {@code null} for the 'root'.
	 *
	 * @return Parent path element; {@code null} if this is the 'root'.
	 */
	public @Nullable Node3DPath getParent()
	{
		return parent;
	}

	@Override
	public String toString()
	{
		Class<?> clazz = getClass();
		return clazz.getSimpleName() + '@' + Integer.toHexString( hashCode() ) + "{node=" + node + ", transform=" + transform.toShortFriendlyString() + ", parent=" + parent + '}';
	}

	/**
	 * Give string representation of path. This allows a separator to be specified
	 * that separates the parent from this instance.
	 *
	 * @param separator Path element separator.
	 *
	 * @return String representation of path.
	 */
	public String toString( String separator )
	{
		Class<?> clazz = getClass();
		return ( parent != null ? parent.toString( separator ) + separator : "" ) + clazz.getSimpleName() + '@' + Integer.toHexString( hashCode() ) + "{node=" + node + ", transform=" + transform.toShortFriendlyString() + '}';
	}
}
