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

import org.jspecify.annotations.*;
/**
 * A cube map consists of six images, each projected onto a side of a cup.
 *
 * @author Peter S. Heijnen
 * @author Gerrit Meinders
 */
public class CubeMap
{
	/**
	 * Name of the cube map.
	 */
	private String name;

	/**
	 * Image on the left side of the cube.
	 */
	private @Nullable TextureMap left = null;

	/**
	 * Image on the front side of the cube.
	 */
	private @Nullable TextureMap front = null;

	/**
	 * Image on the bottom side of the cube.
	 */
	private @Nullable TextureMap bottom = null;

	/**
	 * Image on the right side of the cube.
	 */
	private @Nullable TextureMap right = null;

	/**
	 * Image on the rear side of the cube.
	 */
	private @Nullable TextureMap rear = null;

	/**
	 * Image on the top side of the cube.
	 */
	private @Nullable TextureMap top = null;

	/**
	 * Constructs a new instance.
	 *
	 * @param name Name of the cube map.
	 */
	public CubeMap( String name )
	{
		this.name = name;
		left = new BasicTextureMap( name + "-left" );
		front = new BasicTextureMap( name + "-front" );
		bottom = new BasicTextureMap( name + "-bottom" );
		right = new BasicTextureMap( name + "-right" );
		rear = new BasicTextureMap( name + "-rear" );
		top = new BasicTextureMap( name + "-top" );
	}

	/**
	 * Constructs a new instance.
	 *
	 * @param name   Name of the cube map.
	 * @param left   Image on the left side of the cube.
	 * @param front  Image on the front side of the cube.
	 * @param bottom Image on the bottom side of the cube.
	 * @param right  Image on the right side of the cube.
	 * @param rear   Image on the rear side of the cube.
	 * @param top    Image on the top side of the cube.
	 */
	public CubeMap( String name, TextureMap left, TextureMap front, TextureMap bottom, TextureMap right, TextureMap rear, TextureMap top )
	{
		this.name = name;
		this.left = left;
		this.front = front;
		this.bottom = bottom;
		this.right = right;
		this.rear = rear;
		this.top = top;
	}

	public String getName()
	{
		return name;
	}

	/**
	 * Get image on the left side of the cube.
	 *
	 * @return Image on the left side of the cube.
	 */
	public TextureMap getImageLeft()
	{
		return left;
	}

	/**
	 * Get image on the front side of the cube.
	 *
	 * @return Image on the front side of the cube.
	 */
	public TextureMap getImageFront()
	{
		return front;
	}

	/**
	 * Get image on the bottom side of the cube.
	 *
	 * @return Image on the bottom side of the cube.
	 */
	public TextureMap getImageBottom()
	{
		return bottom;
	}

	/**
	 * Get image on the right side of the cube.
	 *
	 * @return Image on the right side of the cube.
	 */
	public TextureMap getImageRight()
	{
		return right;
	}

	/**
	 * Get image on the rear side of the cube.
	 *
	 * @return Image on the rear side of the cube.
	 */
	public TextureMap getImageRear()
	{
		return rear;
	}

	/**
	 * Get image on the top side of the cube.
	 *
	 * @return Image on the top side of the cube.
	 */
	public TextureMap getImageTop()
	{
		return top;
	}

	@Override
	public boolean equals( @Nullable Object o )
	{
		if ( !( o instanceof CubeMap ) )
		{
			return false;
		}

		CubeMap cubeMap = (CubeMap)o;
		return name.equals( cubeMap.name );
	}

	@Override
	public int hashCode()
	{
		return name.hashCode();
	}
}
