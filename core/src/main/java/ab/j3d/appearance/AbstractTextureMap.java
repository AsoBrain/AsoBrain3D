/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2016 Peter S. Heijnen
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
package ab.j3d.appearance;

import ab.j3d.*;
import org.jspecify.annotations.*;

/**
 * Abstract implementation of the {@link TextureMap} interface.
 *
 * @author  Peter S. Heijnen
 */
public abstract class AbstractTextureMap
	implements TextureMap
{
	/**
	 * Name of the texture.
	 */
	private @Nullable String name = null;

	/**
	 * Physical width of map in meters (<code>0.0</code>0 if indeterminate).
	 */
	private float physicalWidth;

	/**
	 * Physical height of map in meters (<code>0.0</code>0 if indeterminate).
	 */
	private float physicalHeight;

	/**
	 * Construct map with indeterminate physical dimensions.
	 */
	protected AbstractTextureMap()
	{
		name = null;
		physicalWidth = 0.0f;
		physicalHeight = 0.0f;
	}

	/**
	 * Construct map.
	 *
	 * @param name           Name of the texture.
	 * @param physicalWidth  Physical width in meters (<code>0.0</code> if unknown).
	 * @param physicalHeight Physical height in meters (<code>0.0</code> if unknown).
	 */
	protected AbstractTextureMap( String name, float physicalWidth, float physicalHeight )
	{
		this.name = name;
		this.physicalWidth = physicalWidth;
		this.physicalHeight = physicalHeight;
	}

	@Override
	public String getName()
	{
		return name;
	}

	/**
	 * Sets the name of the texture.
	 *
	 * @param name Texture name.
	 */
	public void setName( String name )
	{
		this.name = name;
	}

	@Override
	public float getPhysicalWidth()
	{
		return physicalWidth;
	}

	/**
	 * Set physical width of map in meters. If available, this can be used to
	 * correctly scale the map in a virtual environment.
	 *
	 * @param   physicalWidth   Physical width of map in meters;
	 *                          <code>0.0</code> if indeterminate.
	 */
	public void setPhysicalWidth( float physicalWidth )
	{
		this.physicalWidth = physicalWidth;
	}

	@Override
	public float getPhysicalHeight()
	{
		return physicalHeight;
	}

	/**
	 * Set physical height of map in meters. If available, this can be used to
	 * correctly scale the map in a virtual environment.
	 *
	 * @param   physicalHeight  Physical height of map in meters;
	 *                          <code>0.0</code> if indeterminate.
	 */
	public void setPhysicalHeight( float physicalHeight )
	{
		this.physicalHeight = physicalHeight;
	}

	@Override
	public boolean equals( @Nullable Object other )
	{
		boolean result;
		if ( other == this )
		{
			result = true;
		}
		else if ( other instanceof TextureMap )
		{
			TextureMap map = (TextureMap)other;
			result = MathTools.equals( name, map.getName() ) &&
			         ( physicalWidth == map.getPhysicalWidth() ) &&
			         ( physicalHeight == map.getPhysicalHeight() );
		}
		else
		{
			result = false;
		}
		return result;
	}

	@Override
	public int hashCode()
	{
		return name.hashCode() ^
		       Float.floatToRawIntBits( physicalWidth ) ^
		       Float.floatToRawIntBits( physicalHeight );
	}
}
