/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2018 Peter S. Heijnen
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

import ab.j3d.*;
import org.jetbrains.annotations.*;

/**
 * This class defines a node in a 3D scene graph. It can be used directly as a
 * collection or merge point. Actual scene graph functionality is implemented by
 * sub-classes.
 * <p>
 * This class implements basic functionality for graph manipulation and
 * traversal.
 *
 * @author Sjoerd Bouwman
 * @author Peter S. Heijnen
 */
@SuppressWarnings( { "unused", "WeakerAccess" } )
public class Node3D
{
	/**
	 * Collection of children of this node.
	 */
	@NotNull
	private final List<Node3D> children;

	/**
	 * Tag of this node. <p /> A tag is an application-assigned object that is
	 * typically used to link application objects to scene graph objects. It is
	 * not used in any way by the AsoBrain 3D Toolkit classes.
	 *
	 * @see #getTag
	 * @see #setTag
	 */
	@Nullable
	private Object tag;

	/**
	 * Construct empty tree node.
	 */
	public Node3D()
	{
		children = new ArrayList<Node3D>();
		tag = null;
	}

	/**
	 * Invalidate any cached data in this node.
	 */
	protected void invalidateCache()
	{
	}

	/**
	 * Get tag that was set by {@link #setTag}. <p /> A tag is an
	 * application-assigned object that is typically used to link application
	 * objects to scene graph objects. It is not used in any way by the AsoBrain
	 * 3D Toolkit classes.
	 *
	 * @return Tag that was set by setTag().
	 *
	 * @see #setTag
	 */
	@Nullable
	public Object getTag()
	{
		Map<String, Object> propertyMap = getPropertyMap();
		return propertyMap == null ? tag : propertyMap.get( "tag" );
	}

	/**
	 * Set tag of this node. <p /> A tag is an application-assigned object that
	 * is typically used to link application objects to scene graph objects. It
	 * is not used in any way by the AsoBrain 3D Toolkit classes.
	 *
	 * @param tag Tag of node.
	 *
	 * @see #getTag
	 */
	public void setTag( @Nullable Object tag )
	{
		Map<String, Object> propertyMap = getPropertyMap();
		if ( propertyMap == null )
		{
			this.tag = tag;
		}
		else if ( tag == null )
		{
			removeProperty( "tag" );
		}
		else
		{
			setProperty( "tag", String.valueOf( tag ) );
		}
	}

	/**
	 * Returns the specified property.
	 *
	 * @param name Property to get.
	 *
	 * @return Property value.
	 */
	@Nullable
	public Object getProperty( @NotNull String name )
	{
		return getProperties().get( name );
	}

	/**
	 * Returns the specified boolean property.
	 *
	 * @param name         Property to get.
	 * @param defaultValue Return value if the property is not set.
	 *
	 * @return Property value.
	 */
	@Contract( "_, !null -> !null" )
	@Nullable
	public Boolean getProperty( @NotNull String name, @Nullable Boolean defaultValue )
	{
		Object value = getProperty( name );
		return ( value instanceof Boolean ) ? (Boolean)value :
		       ( value instanceof Number ) ? ( ( ( (Number)value ).intValue() > 0 ) ? Boolean.TRUE : Boolean.FALSE ) :
		       defaultValue;
	}

	/**
	 * Returns the specified number property as an integer.
	 *
	 * @param name         Property to get.
	 * @param defaultValue Return value if the property is not set.
	 *
	 * @return Property value.
	 */
	@Contract( "_, !null -> !null" )
	@Nullable
	public Integer getProperty( @NotNull String name, @Nullable Integer defaultValue )
	{
		Object value = getProperty( name );
		return ( value instanceof Number ) ? ( value instanceof Integer ) ? (Integer)value : Integer.valueOf( ( (Number)value ).intValue() ) :
		       ( value instanceof String ) ? Integer.valueOf( ( (String)value ).trim() ) :
		       defaultValue;
	}

	/**
	 * Returns the specified number property as a double.
	 *
	 * @param name         Property to get.
	 * @param defaultValue Return value if the property is not set.
	 *
	 * @return Property value.
	 */
	@Contract( "_, !null -> !null" )
	@Nullable
	public Double getProperty( @NotNull String name, @Nullable Double defaultValue )
	{
		Object value = getProperty( name );
		return ( value instanceof Number ) ? ( value instanceof Double ) ? (Double)value : Double.valueOf( ( (Number)value ).intValue() ) :
		       ( value instanceof String ) ? Double.valueOf( ( (String)value ).trim() ) :
		       defaultValue;
	}

	/**
	 * Returns the specified string property.
	 *
	 * @param name         Property to get.
	 * @param defaultValue Return value if the property is not set.
	 *
	 * @return Property value.
	 */
	@Contract( "_, !null -> !null" )
	@Nullable
	public String getProperty( @NotNull String name, @Nullable String defaultValue )
	{
		Object value = getProperty( name );
		return ( value != null ) ? value.toString() : defaultValue;
	}

	/**
	 * Returns the specified vector property.
	 *
	 * @param name         Property to get.
	 * @param defaultValue Return value if the property is not set.
	 *
	 * @return Property value.
	 */
	@Contract( "_, !null -> !null" )
	@Nullable
	public Vector3D getProperty( @NotNull String name, @Nullable Vector3D defaultValue )
	{
		Object value = getProperty( name );
		return ( value instanceof Vector3D ) ? (Vector3D)value : defaultValue;
	}

	/**
	 * Returns the specified matrix property.
	 *
	 * @param name         Property to get.
	 * @param defaultValue Return value if the property is not set.
	 *
	 * @return Property value.
	 */
	@Contract( "_, !null -> !null" )
	@Nullable
	public Matrix3D getProperty( @NotNull String name, @Nullable Matrix3D defaultValue )
	{
		Object value = getProperty( name );
		return ( value instanceof Matrix3D ) ? (Matrix3D)value : defaultValue;
	}

	/**
	 * Returns the specified bounds property.
	 *
	 * @param name         Property to get.
	 * @param defaultValue Return value if the property is not set.
	 *
	 * @return Property value.
	 */
	@Contract( "_, !null -> !null" )
	@Nullable
	public Bounds3D getProperty( @NotNull String name, @Nullable Bounds3D defaultValue )
	{
		Object value = getProperty( name );
		return ( value instanceof Bounds3D ) ? (Bounds3D)value : defaultValue;
	}

	/**
	 * Returns the specified collection property.
	 *
	 * @param name         Property to get.
	 * @param defaultValue Return value if the property is not set.
	 * @param <T>          Element type (should be one of the other supported
	 *                     types: {@link Boolean}, {@link Integer}, {@link
	 *                     Double}, {@link String}, {@link Bounds3D}, {@link
	 *                     Matrix3D}, {@link Vector3D}).
	 *
	 * @return Property value.
	 */
	@Contract( "_, !null -> !null" )
	@Nullable
	public <T> Collection<T> getProperty( @NotNull String name, @Nullable Collection<T> defaultValue )
	{
		Object value = getProperty( name );
		return ( value instanceof Collection ) ? (Collection<T>)value : defaultValue;
	}

	/**
	 * Returns the node properties.
	 *
	 * @return Node properties.
	 */
	@NotNull
	public Map<String, Object> getProperties()
	{
		Map<String, Object> result;
		Map<String, Object> propertyMap = getPropertyMap();
		if ( propertyMap != null )
		{
			result = propertyMap;
		}
		else
		{
			Object tag = getTag();
			result = tag == null ? Collections.<String, Object>emptyMap() : Collections.singletonMap( "tag", tag );
		}
		return result;
	}

	/**
	 * Sets a node property.
	 *
	 * @param key   Property to set.
	 * @param value Property value.
	 */
	public void setProperty( @NotNull String key, int value )
	{
		Map<String, Object> properties = getPropertyMapNotNull();
		properties.put( key, Integer.valueOf( value ) );
	}

	/**
	 * Sets a node property.
	 *
	 * @param key   Property to set.
	 * @param value Property value.
	 */
	public void setProperty( @NotNull String key, double value )
	{
		Map<String, Object> properties = getPropertyMapNotNull();
		properties.put( key, Double.valueOf( value ) );
	}

	/**
	 * Sets a node property.
	 *
	 * @param key   Property to set.
	 * @param value Property value.
	 */
	public void setProperty( @NotNull String key, String value )
	{
		Map<String, Object> properties = getPropertyMapNotNull();
		properties.put( key, value );
	}

	/**
	 * Sets a node property.
	 *
	 * @param key   Property to set.
	 * @param value Property value.
	 */
	public void setProperty( @NotNull String key, Vector3D value )
	{
		Map<String, Object> properties = getPropertyMapNotNull();
		properties.put( key, value );
	}

	/**
	 * Sets a node property.
	 *
	 * @param key   Property to set.
	 * @param value Property value.
	 */
	public void setProperty( @NotNull String key, Matrix3D value )
	{
		Map<String, Object> properties = getPropertyMapNotNull();
		properties.put( key, value );
	}

	/**
	 * Sets a node property.
	 *
	 * @param key   Property to set.
	 * @param value Property value.
	 */
	public void setProperty( @NotNull String key, boolean value )
	{
		Map<String, Object> properties = getPropertyMapNotNull();
		properties.put( key, Boolean.valueOf( value ) );
	}

	/**
	 * Sets a node property.
	 *
	 * @param key   Property to set.
	 * @param value Property value.
	 */
	public void setProperty( @NotNull String key, Collection<?> value )
	{
		Map<String, Object> properties = getPropertyMapNotNull();
		properties.put( key, value );
	}

	/**
	 * Removes a node property.
	 *
	 * @param key Property to remove.
	 */
	public void removeProperty( @NotNull String key )
	{
		Map<String, Object> propertyMap = getPropertyMapNotNull();
		propertyMap.remove( key );
	}

	/**
	 * Returns the property map for this node. If no properties were set, the
	 * result is {@code null}.
	 *
	 * @return Property map.
	 */
	@Nullable
	private Map<String, Object> getPropertyMap()
	{
		Object tag = this.tag;
		return tag instanceof Map ? (Map<String, Object>)tag : null;
	}

	/**
	 * Returns the property map for this node. If no properties were set, a new
	 * property map is created containing only the current tag object (if set).
	 *
	 * @return Property map.
	 */
	@NotNull
	private Map<String, Object> getPropertyMapNotNull()
	{
		Object tag = this.tag;
		Map<String, Object> result;
		if ( tag instanceof Map )
		{
			result = (Map<String, Object>)tag;
		}
		else
		{
			result = new HashMap<String, Object>();
			if ( tag != null )
			{
				result.put( "tag", tag );
			}
			this.tag = result;
		}
		return result;
	}

	/**
	 * Get child node with the specified index.
	 *
	 * @param index Index of child node.
	 *
	 * @return Child node with specified index.
	 *
	 * @throws IndexOutOfBoundsException if the index is out of range.
	 * @see #getChildCount
	 */
	public Node3D getChild( int index )
	{
		return children.get( index );
	}

	/**
	 * Get number of child nodes of this node.
	 *
	 * @return Number of child nodes (0 => none => leaf node).
	 *
	 * @see #getChild
	 * @see #isLeaf
	 */
	public int getChildCount()
	{
		return children.size();
	}

	/**
	 * Returns the collection of children of this node.
	 *
	 * @return Children of this node.
	 */
	public List<Node3D> getChildren()
	{
		return new ArrayList<Node3D>( children );
	}

	/**
	 * This method returns {@code true} if this node is a leaf node (it has no
	 * children).
	 *
	 * @return {@code true} if this node is a leaf node, {@code false}
	 * otherwise.
	 *
	 * @see #getChildCount
	 */
	public boolean isLeaf()
	{
		return children.isEmpty();
	}

	/**
	 * Add a child node to this node.
	 *
	 * @param node Node to add as a child.
	 *
	 * @see #removeChild
	 */
	public void addChild( @NotNull Node3D node )
	{
		if ( children.contains( node ) )
		{
			throw new IllegalArgumentException( node.toString() );
		}

		children.add( node );

		invalidateCache();
	}

	/**
	 * Add child nodes to this node.
	 *
	 * @param nodes Nodes to add as a child.
	 */
	public void addChildren( @NotNull Node3D... nodes )
	{
		boolean nodeAdded = false;
		for ( Node3D node : nodes )
		{
			children.add( node );
			nodeAdded = true;
		}

		if ( nodeAdded )
		{
			invalidateCache();
		}
	}

	/**
	 * Add child nodes to this node.
	 *
	 * @param nodes Nodes to add as a child.
	 */
	public void addChildren( @NotNull Collection<? extends Node3D> nodes )
	{
		if ( !nodes.isEmpty() )
		{
			children.addAll( nodes );
			invalidateCache();
		}
	}

	/**
	 * Add child nodes to this node.
	 *
	 * @param nodes Nodes to add as a child.
	 */
	public void addChildren( @NotNull Iterable<? extends Node3D> nodes )
	{
		boolean nodeAdded = false;
		for ( Node3D node : nodes )
		{
			children.add( node );
			nodeAdded = true;
		}

		if ( nodeAdded )
		{
			invalidateCache();
		}
	}

	/**
	 * Remove a child node from this node.
	 *
	 * @param node Child node to remove.
	 *
	 * @see #addChild
	 */
	public void removeChild( @NotNull Node3D node )
	{
		if ( !children.remove( node ) )
		{
			throw new IllegalArgumentException( node.toString() );
		}

		invalidateCache();
	}

	/**
	 * Remove all child nodes from this node.
	 *
	 * @see #removeChild
	 */
	public void removeAllChildren()
	{
		if ( !children.isEmpty() )
		{
			children.clear();
			invalidateCache();
		}
	}

	/**
	 * Calculate combined bounds all objects starting at this node.
	 *
	 * @param transform Transformation to apply to this node.
	 *
	 * @return Calculated bounds; {@code null} if bounds could not be
	 * determined.
	 */
	@Nullable
	public Bounds3D calculateBounds( Matrix3D transform )
	{
		var worker = new Bounds3DBuilderVisitor();
		Node3DTreeWalker.walk( worker, transform, this );
		return worker.getBounds();
	}

	@Override
	public String toString()
	{
		Class<?> clazz = getClass();
		return clazz.getSimpleName() + '@' + Integer.toHexString( hashCode() ) + "{tag=" + getTag() + '}';
	}
}
