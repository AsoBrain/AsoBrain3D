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
package ab.j3d.geom;

import org.jspecify.annotations.*;
import java.util.*;

/**
 * A quad list is a series of independent quads. Vertices 0, 1, 2, 3 define
 * the first quad; vertices 4, 5, 6, 7 define the second quad; then 8, 9,
 * 10, 11, and so on.
 *
 * @author Peter S. Heijnen
 */
public class QuadList
	implements TessellationPrimitive
{
	/**
	 * Empty triangle array.
	 */
	private static final int[] NO_TRIANGLES = new int[ 0 ];

	/**
	 * Vertices that define the quad strip.
	 */
	protected final int[] vertices;

	/**
	 * Cached triangles.
	 */
	private int @Nullable [] triangles;

	/**
	 * Construct quad strip.
	 *
	 * @param   vertices    Vertices that define the strip.
	 */
	public QuadList( int[] vertices )
	{
		//noinspection AssignmentToCollectionOrArrayFieldFromParameter
		this.vertices = vertices;
		triangles = null;
	}

	public int[] getVertices()
	{
		//noinspection ReturnOfCollectionOrArrayField
		return vertices;
	}

	public int[] getTriangles()
	{
		int[] result = triangles;
		if ( result == null )
		{
			int vertexCount = vertices.length;
			if ( vertexCount < 4 )
			{
				result = NO_TRIANGLES;
			}
			else
			{
				/*
				 * result[ 0 ] = { vertices[0], vertices[1], vertices[2] }
				 * result[ 1 ] = { vertices[0], vertices[2], vertices[3] }
				 * result[ 2 ] = { vertices[4], vertices[5], vertices[6] }
				 * result[ 3 ] = { vertices[4], vertices[6], vertices[7] }
				 * result[ 4 ] = { vertices[8], vertices[9], vertices[10] }
				*/
				int resultLength = ( vertexCount / 4 ) * 6;
				result = new int[ resultLength ];
				int resultIndex = 0;

				int vertexIndex = 0;
				while ( resultIndex < resultLength )
				{
					int v0 = vertices[ vertexIndex++ ];
					int v1 = vertices[ vertexIndex++ ];
					int v2 = vertices[ vertexIndex++ ];
					int v3 = vertices[ vertexIndex++ ];

					result[ resultIndex++ ] = v0;
					result[ resultIndex++ ] = v1;
					result[ resultIndex++ ] = v2;

					result[ resultIndex++ ] = v0;
					result[ resultIndex++ ] = v2;
					result[ resultIndex++ ] = v3;
				}
			}

			triangles = result;
		}

		return result;
	}

	@Override
	public String toString()
	{
		return super.toString() + "{vertices=" + Arrays.toString( vertices ) + '}';
	}

	@Override
	public int hashCode()
	{
		return Arrays.hashCode( vertices );
	}

	@Override
	public boolean equals( @Nullable Object obj )
	{
		boolean result;
		if ( obj == this )
		{
			result = true;
		}
		else if ( obj instanceof QuadList )
		{
			QuadList other = (QuadList)obj;
			result = Arrays.equals( vertices, other.vertices );
		}
		else
		{
			result = false;
		}
		return result;
	}
}
