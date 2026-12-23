/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2021 Peter S. Heijnen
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
package ab.j3d.pov;

import org.jspecify.annotations.*;
import java.io.*;

import ab.j3d.*;


/**
 * Pov Vector (also used to define colors).
 * <pre>
 * &lt; x , y , z &gt;
 * </pre>
 *
 * @author Sjoerd Bouwman
 */
public class PovVector
	extends PovObject
{
	/**
	 * Vector.
	 */
	private Vector3D vector;

	/**
	 * Creates a vector based on a 3D vector.
	 *
	 * @param   v   3D vector.
	 */
	public PovVector( Vector3D v )
	{
		vector = v;
	}

	/**
	 * Creates a vector based on 3D coordinates.
	 *
	 * @param   x   X coordinate of vector.
	 * @param   y   Y coordinate of vector.
	 * @param   z   Z coordinate of vector.
	 */
	public PovVector( float x , float y , float z )
	{
		vector = new Vector3D( (double)x , (double)y , (double)z );
	}

	/**
	 * Creates a vector based on 3D coordinates.
	 *
	 * @param   x   X coordinate of vector.
	 * @param   y   Y coordinate of vector.
	 * @param   z   Z coordinate of vector.
	 */
	public PovVector( double x , double y , double z )
	{
		vector = new Vector3D( x , y , z );
	}

	/**
	 * Get X component of vector.
	 *
	 * @return  X component of vector.
	 */
	public double getX()
	{
		return vector.x;
	}

	/**
	 * Get Y component of vector.
	 *
	 * @return  Y component of vector.
	 */
	public double getY()
	{
		return vector.y;
	}

	/**
	 * Get Z component of vector.
	 *
	 * @return  Z component of vector.
	 */
	public double getZ()
	{
		return vector.z;
	}

	/**
	 * Set vector.
	 *
	 * @param   vector  Vector to set.
	 */
	public void setVector3D( Vector3D vector )
	{
		this.vector = vector;
	}

	public void write( PovWriter out )
		throws IOException
	{
		out.write( (int)'<' );
		out.write( out.format( getX() ) );
		out.write( (int)',' );
		out.write( out.format( getY() ) );
		out.write( (int)',' );
		out.write( out.format( getZ() ) );
		out.write( (int)'>' );
	}

	public boolean equals( @Nullable Object other )
	{
		boolean result;

		if ( other == this )
		{
			result = true;
		}
		else if ( other instanceof PovVector )
		{
			PovVector otherVector = (PovVector)other;
			result = vector.equals( otherVector.vector );
		}
		else
		{
			result = false;
		}

		return result;
	}

	public int hashCode()
	{
		return vector.hashCode();
	}

	public String toString()
	{
		return "PovVector[x=" + getX() + ",y=" + getY() + ",z=" + getZ() + ']';
	}
}
