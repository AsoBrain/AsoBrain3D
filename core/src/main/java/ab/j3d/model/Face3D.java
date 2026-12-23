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
package ab.j3d.model;

import java.util.*;

import ab.j3d.*;
import ab.j3d.geom.*;
import org.jetbrains.annotations.*;

/**
 * This class defines a 3D face of a 3D object.
 *
 * @author G.B.M. Rupert
 */
public class Face3D
implements Plane3D
{
	/**
	 * Value used for normal vector if no normal vector can be determined.
	 */
	private static final Vector3D NO_NORMAL = new Vector3D( Double.NaN, 0.0, Double.NaN );

	/**
	 * Vertices of this face.
	 */
	private final List<Vertex3D> vertices;

	/**
	 * Tessellation of this face ({@code null} = not tessellated yet).
	 */
	@Nullable
	private Tessellation tessellation;

	/**
	 * Cross product of first and second edge of this face.
	 */
	private Vector3D cross = null;

	/**
	 * Plane normal. This defines the {@code A}, {@code B}, and
	 * {@code C} variables  in the plane equation:
	 * <pre>
	 *   A * x + B * y + C * z = D
	 * </pre>
	 * <dl>
	 *  <dt>NOTE:</dt>
	 *  <dd>Using the individual normal components (X,Y,Z) may be more efficient,
	 *   since this does not require a {@link Vector3D} instance.</dd>
	 * </dl>
	 */
	private Vector3D normal;

	/**
	 * Distance component of plane relative to origin. This defines the
	 * {@code D} variable in the plane equation:
	 * <pre>
	 *   A * x + B * y + C * z = D
	 * </pre>
	 *
	 * @see #getNormal()
	 */
	private Double planeDistance;

	/**
	 * Construct new face.
	 *
	 * @param object        Object to which this face belongs.
	 * @param vertexIndices Indices in {@link Object3D#getVertexCoordinates()}.
	 * @param texturePoints Texture coordinates for each vertex (optional).
	 * @param vertexNormals Normal for each vertex (optional).
	 */
	public Face3D( @NotNull Object3D object, int @NotNull [] vertexIndices, float @Nullable [] texturePoints, @Nullable Vector3D @Nullable [] vertexNormals )
	{
		this( createVertices( object, vertexIndices, texturePoints, vertexNormals ), null );
	}

	/**
	 * Construct new face.
	 *
	 * @param vertices     Vertices used by this face.
	 * @param tessellation Tessellation of this face (optional).
	 */
	public Face3D( @NotNull List<Vertex3D> vertices, @Nullable Tessellation tessellation )
	{
		this.vertices = vertices;
		this.tessellation = tessellation;
		normal = null;
		planeDistance = null;
	}

	/**
	 * Construct new face.
	 *
	 * @param normal       Face normal ({@link Plane3D#getNormal()}.
	 * @param vertices     Vertices used by this face.
	 * @param tessellation Tessellation of this face (optional).
	 */
	public Face3D( Vector3D normal, @NotNull List<Vertex3D> vertices, @Nullable Tessellation tessellation )
	{
		this.vertices = vertices;
		this.tessellation = tessellation;
		this.normal = normal;
		planeDistance = null;
	}

	/**
	 * Construct new face.
	 *
	 * @param normal        Face normal ({@link Plane3D#getNormal()}.
	 * @param planeDistance Distance of plane {@link Plane3D#getDistance()}.
	 * @param vertices      Vertices used by this face.
	 * @param tessellation  Tessellation of this face (optional).
	 */
	public Face3D( @NotNull Vector3D normal, double planeDistance, @NotNull List<Vertex3D> vertices, @Nullable Tessellation tessellation )
	{
		this.vertices = vertices;
		this.tessellation = tessellation;
		this.normal = normal;
		this.planeDistance = planeDistance;
	}

	/**
	 * Construct vertices for face.
	 *
	 * @param object        Object to which this face belongs.
	 * @param vertexIndices Indices in {@link Object3D#getVertexCoordinates()}.
	 * @param texturePoints Texture coordinates for each vertex (optional).
	 * @param vertexNormals Normal for each vertex (optional).
	 *
	 * @return Vertices for face.
	 */
	public static List<Vertex3D> createVertices( @NotNull Object3D object, int @NotNull [] vertexIndices, float @Nullable [] texturePoints, @Nullable Vector3D @Nullable [] vertexNormals )
	{
		List<Vector3D> vertexCoordinates = object.getVertexCoordinates();
		int vertexCount = vertexIndices.length;

		List<Vertex3D> vertices = new ArrayList<>( vertexCount );

		for ( int vertexIndex = 0; vertexIndex < vertexCount; vertexIndex++ )
		{
			var vertex = new Vertex3D( vertexCoordinates, vertexIndices[ vertexIndex ] );
			if ( texturePoints != null )
			{
				int texturePointIndex = vertexIndex * 2;
				vertex.colorMapU = texturePoints[ texturePointIndex ];
				vertex.colorMapV = texturePoints[ texturePointIndex + 1 ];
			}

			if ( vertexNormals != null )
			{
				vertex.normal = vertexNormals[ vertexIndex ];
			}

			vertices.add( vertex );
		}

		return vertices;
	}

	/**
	 * Get cross product of first two edges of this face. This is an
	 * 'unnormalized normal' of the face and can be used to weigh normals of
	 * adjacent faces. This is used for the Object3D's smoothing algorithm.
	 *
	 * @return Cross product of first two edges of this face.
	 *
	 * @TODO Determine whether we can just use the real normal instead.
	 */
	public Vector3D getCross()
	{
		Vector3D result = cross;
		if ( result == null )
		{
			int vertexCount = vertices.size();
			if ( vertexCount >= 3 )
			{
				int vi1 = 0;
				int vi2 = 1;
				int vi3 = 2;

				Tessellation tessellation = this.tessellation;
				if ( tessellation != null )
				{
					Collection<TessellationPrimitive> primitives = tessellation.getPrimitives();

					Iterator<TessellationPrimitive> it = primitives.iterator();
					if ( it.hasNext() )
					{
						TessellationPrimitive primitive = it.next();
						int[] vertexIndices = primitive.getVertices();
						vi1 = vertexIndices[ 2 ];
						vi2 = vertexIndices[ 1 ];
						vi3 = vertexIndices[ 0 ];
					}
				}

				Vector3D p0 = vertices.get( vi1 ).point;
				Vector3D p1 = vertices.get( vi2 ).point;
				Vector3D p2 = vertices.get( vi3 ).point;

				double u1 = p0.x - p1.x;
				double u2 = p0.y - p1.y;
				double u3 = p0.z - p1.z;

				double v1 = p2.x - p1.x;
				double v2 = p2.y - p1.y;
				double v3 = p2.z - p1.z;

				result = Vector3D.cross( u1, u2, u3, v1, v2, v3 );
			}
			else
			{
				result = Vector3D.ZERO;
			}
			cross = result;
		}

		return result;
	}

	public double getDistance()
	{
		Double result = planeDistance;
		if ( result == null )
		{
			if ( !vertices.isEmpty() )
			{
				Vector3D normal = getNormal();
				Vertex3D vertex = vertices.get( 0 );
				result = Vector3D.dot( normal, vertex.point );
			}
			else
			{
				result = 0.0;
			}

			planeDistance = result;
		}
		return result;
	}

	public Vector3D getNormal()
	{
		Vector3D result = normal;
		if ( result == null )
		{
			Vector3D cross = getCross();
			double length = cross.length();
			result = ( length > 0.0 ) ? new Vector3D( cross.x / length, cross.y / length, cross.z / length ) : NO_NORMAL;
			normal = result;
		}
		return result;
	}

	/**
	 * Clears the cached face normal, such that {@link #getNormal()} will return
	 * an updated normal.
	 */
	public void updateNormal()
	{
		normal = null;
	}

	public boolean isTwoSided()
	{
		return false;
	}

	/**
	 * Returns the vertices of this face.
	 *
	 * @return Vertices of this face.
	 */
	public List<Vertex3D> getVertices()
	{
		return Collections.unmodifiableList( vertices );
	}

	/**
	 * Get vertex with the specified index.
	 *
	 * @param index Index of vertex in face.
	 *
	 * @return Vertex.
	 *
	 * @throws IndexOutOfBoundsException if {@code index} is out of bounds.
	 */
	public Vertex3D getVertex( int index )
	{
		return vertices.get( index );
	}

	/**
	 * Get number of vertices that define this face.
	 *
	 * @return Number of vertices.
	 */
	public int getVertexCount()
	{
		return vertices.size();
	}

	/**
	 * Get vertex normal with the specified index.
	 *
	 * @param index Index of vertex in face.
	 *
	 * @return Vertex normal.
	 *
	 * @throws IndexOutOfBoundsException if {@code index} is out of bounds.
	 */
	@NotNull
	public Vector3D getVertexNormal( int index )
	{
		Vertex3D vertex = vertices.get( index );
		Vector3D result = vertex.normal;
		if ( result == null )
		{
			result = getNormal();
			vertex.setNormal( result );
		}
		return result;
	}

	/**
	 * Get outlines of face.
	 *
	 * @return Outlines of tessellated shapes.
	 */
	@NotNull
	public List<int[]> getOutlines()
	{
		Tessellation tessellation = getTessellation();
		return tessellation.getOutlines();
	}

	/**
	 * This method returns a tessellated version of this face.
	 *
	 * @return {@link Tessellation} of this face.
	 */
	@NotNull
	public Tessellation getTessellation()
	{
		Tessellation result = tessellation;
		if ( result == null )
		{
			int vertexCount = vertices.size();

			int[] outline = new int[ vertexCount + 1 ];
			for ( int i = 0; i < vertexCount; i++ )
			{
				outline[ i ] = i;
			}
			outline[ outline.length - 1 ] = outline[ 0 ];

			List<TessellationPrimitive> primitives;
			if ( vertexCount >= 3 )
			{
				int[] vertexIndices = new int[ vertexCount ];
				int lastVertex = vertexCount - 1;
				for ( int i = 0; i < vertexIndices.length; i++ )
				{
					vertexIndices[ i ] = lastVertex - i;
				}
				primitives = Collections.singletonList( new TriangleFan( vertexIndices ) );
			}
			else
			{
				primitives = Collections.emptyList();
			}

			result = new Tessellation( Collections.singletonList( outline ), primitives );
			tessellation = result;
		}

		return result;
	}

	/**
	 * Set tessellation of this face.
	 *
	 * @param tessellation Tessellation to use for this face.
	 */
	public void setTessellation( @NotNull Tessellation tessellation )
	{
		this.tessellation = tessellation;
	}

	/**
	 * Returns the intersection point between the face and the given ray.
	 * If no intersection exists {@code null} will be returned. In the
	 * following cases, there is no intersection:
	 * <ol>
	 *  <li>The ray is parallel to the face's plane;</li>
	 *  <li>The ray does not point towards the face;</li>
	 *  <li>The ray intersects the face's plane outside the face.</li>
	 * </ol>
	 *
	 * @param ray Ray to get intersection from.
	 *
	 * @return Intersection point with the ray, if any.
	 */
	@Nullable
	public Vector3D getIntersection( @NotNull Ray3D ray )
	{
		Vector3D result = null;

		int vertexCount = getVertexCount();
		if ( vertexCount >= 3 )
		{
			result = GeometryTools.getIntersectionBetweenRayAndPlane( this, ray );

			if ( result != null )
			{
				boolean inside = false;

				Tessellation tessellation = getTessellation();

				for ( TessellationPrimitive primitive : tessellation.getPrimitives() )
				{
					int[] triangles = primitive.getTriangles();

					for ( int i = 0; i < triangles.length; i += 3 )
					{
						Vector3D v1 = vertices.get( triangles[ i ] ).point;
						Vector3D v2 = vertices.get( triangles[ i + 1 ] ).point;
						Vector3D v3 = vertices.get( triangles[ i + 2 ] ).point;

						if ( GeometryTools.isPointInsideTriangle( v1, v2, v3, result ) )
						{
							inside = true;
							break;
						}
					}

					if ( inside )
					{
						break;
					}
				}

				if ( !inside )
				{
					result = null;
				}
			}
		}

		return result;
	}

	@Override
	public int hashCode()
	{
		return vertices.hashCode();
	}

	@Override
	public boolean equals( Object obj )
	{
		boolean result;
		if ( obj == this )
		{
			result = true;
		}
		else if ( obj instanceof Face3D )
		{
			Face3D other = (Face3D)obj;
			result = vertices.equals( other.vertices ) &&
			         ( ( tessellation == null ) ? ( other.tessellation == null ) : ( ( other.tessellation != null ) && tessellation.equals( other.tessellation ) ) );
		}
		else
		{
			result = false;
		}
		return result;
	}
}
