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

import lombok.*;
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
	@Getter
	@Setter
	private @Nullable String name = null;

	/**
	 * Physical width of map in meters (<code>0.0</code>0 if indeterminate).
	 */
	@Getter
	@Setter
	private float physicalWidth;

	/**
	 * Physical height of map in meters (<code>0.0</code>0 if indeterminate).
	 */
	@Getter
	@Setter
	private float physicalHeight;

	protected AbstractTextureMap()
	{
		name = null;
		physicalWidth = 0.0f;
		physicalHeight = 0.0f;
	}

	protected AbstractTextureMap( String name, float physicalWidth, float physicalHeight )
	{
		this.name = name;
		this.physicalWidth = physicalWidth;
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
		else if ( other instanceof TextureMap map )
		{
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
