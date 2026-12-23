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
package ab.j3d.geom;

import java.util.*;

import ab.j3d.*;
import ab.j3d.geom.tessellator.*;
import org.jspecify.annotations.*;

/**
 * Transforms 2-dimensional shapes into tessellated primitives. The result
 * consists primarily of {@link TessellationPrimitive} objects stored in a
 * {@link Tessellation}.
 *
 * The tessellation algorithm implemented as part of the OpenGL Sample
 * Implementation developed by Silicon Graphics, Inc.
 *
 * @author  G. Meinders
 * @version $Revision$ $Date$
 */
public class Tessellator
{
	/**
	 * List of 2D vertices used in results.
	 */
	private final HashList<Vector2D> vertexList;

	/**
	 * Mesh that was created.
	 */
	private final Mesh mesh;

	/**
	 * Cached result of {@link #getCounterClockwiseTriangles()} .
	 */
	private int @Nullable [] counterClockwiseTriangles = null;

	/**
	 * Cached result of {@link #getCounterClockwisePrimitives()}.
	 */
	private @Nullable List<TessellationPrimitive> counterClockwisePrimitives = null;

	/**
	 * Cached result of {@link #getCounterClockwiseOutlines()}.
	 */
	private @Nullable List<int[]> counterClockwiseOutlines = null;

	/**
	 * Cached result of {@link #getClockwiseTriangles()}.
	 */
	private int @Nullable [] clockwiseTriangles = null;

	/**
	 * Cached result of {@link #getClockwisePrimitives()}.
	 */
	private @Nullable List<TessellationPrimitive> clockwisePrimitives = null;

	/**
	 * Cached result of {@link #getClockwiseOutlines()}.
	 */
	private @Nullable List<int[]> clockwiseOutlines = null;

	/**
	 * Create tessellator for the given mesh.
	 *
	 * @param   mesh    Mesh to tessellate.
	 */
	public Tessellator( Mesh mesh )
	{
		this( new HashList<Vector2D>(), mesh );
	}

	/**
	 * Create tessellator for the given mesh.
	 *
	 * @param   vertexList  List of 2D vertices to use in results.
	 * @param   mesh        Mesh to tessellate.
	 */
	public Tessellator( HashList<Vector2D> vertexList, Mesh mesh )
	{
		this.vertexList = vertexList;
		this.mesh = mesh;
	}

	/**
	 * Constructs counter-clockwise triangles for interior of shape.
	 *
	 * @return  All triangles in the mesh.
	 */
	public int[] getCounterClockwiseTriangles()
	{
		int[] result = counterClockwiseTriangles;
		if ( result == null )
		{
			result = mesh.constructTriangles( vertexList, true );
			counterClockwiseTriangles = result;
		}
		return result;
	}

	/**
	 * Constructs tessellation of shape using counter-clockwise primitives
	 * (triangle fans, triangle strips, and triangle lists).
	 *
	 * @return  List of primitives that form the tessellation.
	 */
	public List<TessellationPrimitive> getCounterClockwisePrimitives()
	{
		List<TessellationPrimitive> result = counterClockwisePrimitives;
		if ( result == null )
		{
			result = mesh.constructPrimitives( vertexList, true );
			counterClockwisePrimitives = result;
		}
		return result;
	}

	/**
	 * Construct counter-clockwise outlines of shape. An outline is created for
	 * each boundary between the "inside" and "outside" of the mesh.
	 *
	 * @return  Outlines of shape.
	 */
	public List<int[]> getCounterClockwiseOutlines()
	{
		List<int[]> result = counterClockwiseOutlines;
		if ( result == null )
		{
			result = mesh.constructOutlines( vertexList, true );
			counterClockwiseOutlines = result;
		}
		return result;
	}

	/**
	 * Constructs clockwise triangles for interior of shape.
	 *
	 * @return  All triangles in the mesh.
	 */
	public int[] getClockwiseTriangles()
	{
		int[] result = clockwiseTriangles;
		if ( result == null )
		{
			result = mesh.constructTriangles( vertexList, false );
			clockwiseTriangles = result;
		}
		return result;
	}

	/**
	 * Constructs tessellation of shape using clockwise primitives (triangle
	 * fans, triangle strips, and triangle lists).
	 *
	 * @return  List of primitives that form the tessellation.
	 */
	public List<TessellationPrimitive> getClockwisePrimitives()
	{
		List<TessellationPrimitive> result = clockwisePrimitives;
		if ( result == null )
		{
			result = mesh.constructPrimitives( vertexList, false );
			clockwisePrimitives = result;
		}
		return result;
	}

	/**
	 * Construct clockwise outlines of shape. An outline is created for each
	 * boundary between the "inside" and "outside" of the mesh.
	 *
	 * @return  Outlines of shape.
	 */
	public List<int[]> getClockwiseOutlines()
	{
		List<int[]> result = clockwiseOutlines;
		if ( result == null )
		{
			result = mesh.constructOutlines( vertexList, false );
			clockwiseOutlines = result;
		}
		return result;
	}

	/**
	 * Get vertices that are used in the results.
	 *
	 * @return  Vertices that are used in the results.
	 */
	public HashList<Vector2D> getVertexList()
	{
		return vertexList;
	}
}
