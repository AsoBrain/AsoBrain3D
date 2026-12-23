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
import ab.j3d.appearance.*;
import ab.j3d.geom.*;
import org.jetbrains.annotations.*;

/**
 * This class defined a 3D object node in a 3D tree. The 3D object consists of
 * vertices, edges, and faces.
 *
 * @author Peter S. Heijnen
 * @author G.B.M. Rupert
 */
public class Object3D
extends Node3D
{
	/**
	 * List of face groups in this object.
	 */
	private final List<FaceGroup> faceGroups;

	/**
	 * Coordinates of vertex coordinates in object. Vertex coordinates are stored
	 * in an array of doubles with a triplet for each vertex.
	 */
	private final HashList<Vector3D> vertices;

	/**
	 * Helper for collision tests.
	 */
	private CollisionNode collisionNode = null;

	/**
	 * Bounding box of object in the local coordinate system.
	 *
	 * @see #getOrientedBoundingBox()
	 */
	private Bounds3D orientedBoundingBox;

	/**
	 * Low-detail representation of the object.
	 */
	private Node3D lowDetail = null;

	/**
	 * Threshold value for using the low-detail representation of the object,
	 * specified as the area in pixels occupied by the object in image space. If
	 * the approximated area occupied by the object is smaller, the low-detail
	 * representation will be rendered instead.
	 */
	private double lowDetailThreshold = 0.0;

	/**
	 * Construct base object. Additional properties need to be set to make the
	 * object usable.
	 */
	public Object3D()
	{
		faceGroups = new ArrayList<FaceGroup>();
		vertices = new HashList<Vector3D>();
		orientedBoundingBox = null;
	}

	/**
	 * Construct base object. Additional properties need to be set to make the
	 * object usable.
	 *
	 * @param vertices Object vertices.
	 */
	public Object3D( @NotNull Collection<Vector3D> vertices )
	{
		this();
		setVertexCoordinates( vertices );
	}

	/**
	 * Returns a builder for creating the geometry of this object.
	 *
	 * @return 3D object builder.
	 */
	@NotNull
	public Object3DBuilder getBuilder()
	{
		return new Object3DBuilder( this, false );
	}

	/**
	 * Calculates vertex normals and removes edges based on the angles between
	 * adjacent faces.
	 *
	 * @param maximumSmoothAngle Maximum smoothing angle, in degrees.
	 * @param maximumEdgeAngle   Maximum angle for which edges are removed.
	 * @param separateMaterials  {@code true} to treat faces with different
	 *                           materials as not adjacent.
	 */
	public void smooth( double maximumSmoothAngle, double maximumEdgeAngle, boolean separateMaterials )
	{
		int vertexCount = getVertexCount();
		if ( separateMaterials )
		{
			for ( FaceGroup faceGroup : getFaceGroups() )
			{
				smooth( Collections.singletonList( faceGroup ), maximumSmoothAngle, maximumEdgeAngle, vertexCount );
			}
		}
		else
		{
			smooth( getFaceGroups(), maximumSmoothAngle, maximumEdgeAngle, vertexCount );
		}
	}

	/**
	 * Calculates vertex normals and removes edges based on the angles between
	 * adjacent faces.
	 *
	 * @param faceGroups         Face groups to be smoothed.
	 * @param maximumSmoothAngle Maximum smoothing angle, in degrees.
	 * @param maximumEdgeAngle   Maximum angle for which edges are removed.
	 * @param vertexCount        Number of vertex coordinates stored in the object
	 *                           containing the faces.
	 */
	private static void smooth( @NotNull Iterable<FaceGroup> faceGroups, double maximumSmoothAngle, double maximumEdgeAngle, int vertexCount )
	{
		boolean smoothFaces = maximumSmoothAngle > 0.0;
		boolean smoothEdges = maximumEdgeAngle > 0.0;

		if ( smoothEdges || smoothFaces )
		{
			/*
			 * Map faces by vertex coordinate.
			 */
			List<List<Face3D>> facesByVertexCoordinate = new ArrayList<List<Face3D>>( Collections.nCopies( vertexCount, Collections.<Face3D>emptyList() ) );
			for ( FaceGroup faceGroup : faceGroups )
			{
				faceGroup.setSmooth( smoothFaces );
				for ( Face3D face : faceGroup.getFaces() )
				{
					for ( Vertex3D vertex : face.getVertices() )
					{
						List<Face3D> faceList = facesByVertexCoordinate.get( vertex.vertexCoordinateIndex );
						if ( faceList.isEmpty() )
						{
							faceList = new ArrayList<Face3D>();
							facesByVertexCoordinate.set( vertex.vertexCoordinateIndex, faceList );
						}
						faceList.add( face );
					}
				}
			}

			if ( smoothEdges )
			{
				smoothEdges( faceGroups, facesByVertexCoordinate, maximumEdgeAngle );
			}

			if ( smoothFaces )
			{
				smoothFaces( facesByVertexCoordinate, maximumSmoothAngle );
			}
		}
	}

	/**
	 * Remove 'smooth' edges based on the angles between adjacent faces.
	 *
	 * @param faceGroups              Face groups to be smoothed.
	 * @param facesByVertexCoordinate Faces per object vertex coordinate.
	 * @param maximumEdgeAngle        Maximum angle for which edges are removed.
	 */
	private static void smoothEdges( @NotNull Iterable<FaceGroup> faceGroups, List<List<Face3D>> facesByVertexCoordinate, double maximumEdgeAngle )
	{
		double minCosEdges = Math.cos( Math.toRadians( maximumEdgeAngle ) );
		List<int[]> outlines = new LinkedList<int[]>();

		for ( FaceGroup faceGroup : faceGroups )
		{
			for ( Face3D face : faceGroup.getFaces() )
			{
				boolean outlinesModified = false;
				outlines.clear();

				for ( int[] outline : face.getOutlines() )
				{
					int outlineStart = 0;
					List<Vertex3D> faceVertices = face.getVertices();
					List<Face3D> startFaces = facesByVertexCoordinate.get( faceVertices.get( outline[ 0 ] ).vertexCoordinateIndex );

					for ( int i = 1; i < outline.length; i++ )
					{
						List<Face3D> endFaces = facesByVertexCoordinate.get( faceVertices.get( outline[ i ] ).vertexCoordinateIndex );

						/*
						 * Find face on the opposite side of this edge.
						 */
						Face3D symmetric = null;
						for ( Face3D candidate : startFaces )
						{
							if ( ( candidate != face ) && endFaces.contains( candidate ) )
							{
								symmetric = candidate;
								break;
							}
						}

						/*
						 * If a second face is found, check if the edge should
						 * be removed.
						 */
						if ( symmetric != null )
						{
							double cos = Vector3D.dot( face.getNormal(), symmetric.getNormal() );
							if ( cos >= minCosEdges )
							{
								if ( i - outlineStart > 1 )
								{
									int[] fragment = new int[ i - outlineStart ];
									System.arraycopy( outline, outlineStart, fragment, 0, i - outlineStart );
									outlines.add( fragment );
								}

								outlineStart = i;
							}
						}

						startFaces = endFaces;
					}

					if ( outlineStart == 0 )
					{
						outlines.add( outline );
					}
					else
					{
						outlinesModified = true;
						if ( outline.length - outlineStart > 1 )
						{
							int[] fragment = new int[ outline.length - outlineStart ];
							System.arraycopy( outline, outlineStart, fragment, 0, outline.length - outlineStart );
							outlines.add( fragment );
						}
					}
				}

				if ( outlinesModified )
				{
					Tessellation tessellation = face.getTessellation();
					switch ( outlines.size() )
					{
						case 0:
							face.setTessellation( new Tessellation( Collections.<int[]>emptyList(), tessellation.getPrimitives() ) );
							break;

						case 1:
							face.setTessellation( new Tessellation( Collections.singletonList( outlines.get( 0 ) ), tessellation.getPrimitives() ) );
							break;

						default:
							face.setTessellation( new Tessellation( new ArrayList<int[]>( outlines ), tessellation.getPrimitives() ) );
					}
				}
			}
		}
	}

	/**
	 * Apply smoothing to faces. This determine smoothing groups and applies
	 * smoothing to them.
	 *
	 * @param facesByVertexCoordinate Faces per object vertex coordinate.
	 * @param maximumSmoothAngle      Maximum smoothing angle, in degrees.
	 */
	private static void smoothFaces( List<List<Face3D>> facesByVertexCoordinate, double maximumSmoothAngle )
	{
		List<Face3D> visited = new ArrayList<Face3D>();
		double minCosSmooth = Math.cos( Math.toRadians( maximumSmoothAngle ) );
		for ( int i = 0; i < facesByVertexCoordinate.size(); i++ )
		{
			List<Face3D> faceList = facesByVertexCoordinate.get( i );
			for ( Face3D face1 : faceList )
			{
				if ( !visited.contains( face1 ) )
				{
					/*
					 * Find other faces in the same smoothing group.
					 */
					int groupStart = visited.size();
					visited.add( face1 );
					for ( Face3D face2 : faceList )
					{
						/*
						 * If requested, place different materials in
						 * different smoothing groups.
						 */
						if ( !visited.contains( face2 ) )
						{
							double cos = Vector3D.dot( face1.getNormal(), face2.getNormal() );
							if ( cos >= minCosSmooth )
							{
								visited.add( face2 );
							}
						}
					}
					int groupEnd = visited.size();

					/*
					 * Calculate smooth normal.
					 */
					double normalX = 0.0;
					double normalY = 0.0;
					double normalZ = 0.0;
					for ( int j = groupStart; j < groupEnd; j++ )
					{
						Face3D face = visited.get( j );
						Vector3D cross = face.getCross();
						normalX += cross.x;
						normalY += cross.y;
						normalZ += cross.z;
					}
					Vector3D normal = Vector3D.normalize( normalX, normalY, normalZ );

					/*
					 * Set vertex normals.
					 */
					for ( int j = groupStart; j < groupEnd; j++ )
					{
						Face3D face = visited.get( j );
						for ( Vertex3D vertex : face.getVertices() )
						{
							if ( vertex.vertexCoordinateIndex == i )
							{
								vertex.setNormal( normal );
							}
						}
					}
				}
			}
			visited.clear();
		}
	}

	/**
	 * Returns the face groups in this object.
	 *
	 * @return Face groups in this object.
	 */
	@NotNull
	public List<FaceGroup> getFaceGroups()
	{
		return Collections.unmodifiableList( faceGroups );
	}

	/**
	 * Add a face group to this object.
	 *
	 * @param faceGroup Face group to add.
	 */
	public void addFaceGroup( @NotNull FaceGroup faceGroup )
	{
		faceGroups.add( faceGroup );
	}

	/**
	 * Remove a face group from this object.
	 *
	 * @param faceGroup Face group to remove.
	 */
	public void removeFaceGroup( @NotNull FaceGroup faceGroup )
	{
		faceGroups.remove( faceGroup );
	}

	/**
	 * Sets the face groups for this object.
	 *
	 * @param faceGroups Face groups to be set.
	 */
	public void setFaceGroups( @NotNull Collection<FaceGroup> faceGroups )
	{
		this.faceGroups.clear();
		this.faceGroups.addAll( faceGroups );
	}

	/**
	 * Test collision between two scene (sub)graphs. Note that an object can
	 * collide with itself.
	 *
	 * @param subTree1 First scene (sub)graph to test.
	 * @param subTree2 Second scene (sub)graph to test.
	 *
	 * @return {@code true} if the two graphs collide; {@code false} otherwise.
	 */
	public static boolean testCollision( @Nullable Node3D subTree1, @Nullable Node3D subTree2 )
	{
		boolean result = false;

		if ( ( subTree1 != null ) && ( subTree2 != null ) )
		{
			var collector1 = new Node3DCollector( Object3D.class );
			Node3DTreeWalker.walk( collector1, subTree1 );
			List<Node3DPath> objects1 = collector1.getCollectedNodes();

			if ( !objects1.isEmpty() )
			{
				var collector2 = new Node3DCollector( Object3D.class );
				Node3DTreeWalker.walk( collector2, subTree2 );
				List<Node3DPath> objects2 = collector2.getCollectedNodes();

				if ( !objects2.isEmpty() )
				{
					for ( Node3DPath path1 : objects1 )
					{
						Object3D object1 = (Object3D)path1.getNode();
						Matrix3D object1ToWcs = path1.getTransform();

						for ( Node3DPath path2 : objects2 )
						{
							Object3D object2 = (Object3D)path2.getNode();
							Matrix3D object2ToWcs = path2.getTransform();
							Matrix3D object2to1 = object2ToWcs.multiplyInverse( object1ToWcs );

							if ( object1.collidesWith( object2to1, object2 ) )
							{
								result = true;
								break;
							}
						}

						if ( result )
						{
							break;
						}
					}
				}
			}
		}

		return result;
	}

	/**
	 * Test if this object collides with another.
	 *
	 * @param fromOtherToThis Transformation from other object to this.
	 * @param other           Object to test collision with.
	 *
	 * @return {@code true} if the objects collide; {@code false} otherwise.
	 */
	public boolean collidesWith( @NotNull Matrix3D fromOtherToThis, @NotNull Object3D other )
	{
		boolean result;

		Bounds3D thisOrientedBoundingBox = getOrientedBoundingBox();
		Bounds3D otherOrientedBoundingBox = other.getOrientedBoundingBox();

		if ( ( thisOrientedBoundingBox != null ) && ( otherOrientedBoundingBox != null ) && GeometryTools.testOrientedBoundingBoxIntersection( thisOrientedBoundingBox, fromOtherToThis, otherOrientedBoundingBox ) )
		{
			CollisionNode thisCollisionNode = getCollisionNode();
			CollisionNode otherCollisionNode = other.getCollisionNode();

			result = ( thisCollisionNode != null ) && ( otherCollisionNode != null ) &&
			         thisCollisionNode.collidesWith( otherCollisionNode, fromOtherToThis );
		}
		else
		{
			result = false;
		}

		return result;
	}

	/**
	 * Get helper for collision tests.
	 *
	 * @return Helper for collision tests.
	 */
	@Nullable
	private CollisionNode getCollisionNode()
	{
		CollisionNode result = collisionNode;
		if ( result == null )
		{
			List<Vector3D> vertexCoordinates = vertices;

			int nrTriangles = 0;

			for ( FaceGroup faceGroup : getFaceGroups() )
			{
				for ( Face3D face : faceGroup.getFaces() )
				{
					Tessellation tessellation = face.getTessellation();
					for ( TessellationPrimitive primitive : tessellation.getPrimitives() )
					{
						int[] triangles = primitive.getTriangles();
						nrTriangles += triangles.length / 3;
					}
				}
			}

			List<Triangle3D> triangles = new ArrayList<Triangle3D>( nrTriangles );
			var boundsBuilder = new Bounds3DBuilder();

			for ( FaceGroup faceGroup : getFaceGroups() )
			{
				for ( Face3D face : faceGroup.getFaces() )
				{
					Tessellation tessellation = face.getTessellation();
					for ( TessellationPrimitive primitive : tessellation.getPrimitives() )
					{
						List<Vertex3D> faceVertices = face.getVertices();
						for ( Vertex3D vertex : faceVertices )
						{
							boundsBuilder.addPoint( vertexCoordinates.get( vertex.vertexCoordinateIndex ) );
						}

						int[] primitiveTriangles = primitive.getTriangles();
						for ( int i = 0; i < primitiveTriangles.length; i += 3 )
						{
							Vertex3D v1 = faceVertices.get( primitiveTriangles[ i ] );
							Vertex3D v2 = faceVertices.get( primitiveTriangles[ i + 1 ] );
							Vertex3D v3 = faceVertices.get( primitiveTriangles[ i + 2 ] );

							triangles.add( new BasicTriangle3D( v1.point, v2.point, v3.point, true ) );
						}
					}
				}
			}

			// TODO Maybe cache 'null' result here as well
			result = triangles.isEmpty() ? null : new CollisionNode( triangles, 0, triangles.size() );

			collisionNode = result;
		}
		return result;
	}

	/**
	 * Get bounding box of this object in the object coordinate system (OCS).
	 *
	 * @return Bounding box in the object coordinate system (OCS); {@code null} if
	 *         object is empty.
	 */
	@Nullable
	public Bounds3D getOrientedBoundingBox()
	{
		Bounds3D result = orientedBoundingBox;
		if ( result == null )
		{
			result = calculateOrientedBoundingBox();
			orientedBoundingBox = result;
		}

		return result;
	}

	/**
	 * Get bounding box of this object in the object coordinate system (OCS).
	 *
	 * @return Bounding box in the object coordinate system (OCS); {@code null} if
	 *         object is empty.
	 */
	@Nullable
	protected Bounds3D calculateOrientedBoundingBox()
	{
		Bounds3D result = null;

		List<Vector3D> vertexCoordinates = vertices;
		if ( !vertexCoordinates.isEmpty() )
		{
			var builder = new Bounds3DBuilder();

			for ( Vector3D point : vertexCoordinates )
			{
				builder.addPoint( point );
			}

			result = builder.getBounds();
		}

		return result;
	}

	/**
	 * Add bounds of this object to a {@link Bounds3DBuilder}. Optionally.
	 *
	 * @param bounds3DBuilder Builder to add bounds to.
	 * @param transform       Transform to apply to vertex coordinates.
	 */
	public void addBounds( Bounds3DBuilder bounds3DBuilder, Matrix3D transform )
	{
		if ( ( transform != null ) && !Matrix3D.IDENTITY.equals( transform ) )
		{
			List<Vector3D> vertexCoordinates = vertices;
			if ( !vertexCoordinates.isEmpty() )
			{
				for ( Vector3D point : vertexCoordinates )
				{
					bounds3DBuilder.addPoint( transform, point );
				}
			}
		}
		else
		{
			Bounds3D boundingBox = getOrientedBoundingBox();
			if ( boundingBox != null )
			{
				bounds3DBuilder.addBounds( boundingBox );
			}
		}
	}

	/**
	 * Find intersections between this object and the specified ray. The ray starts
	 * at {@code rayOrigin} and points in {@code rayDirection}. The intersections
	 * are returned as a {@link List} containing {@link Face3DIntersection}
	 * instances, but may well be empty. <p> Note that the arguments are specified
	 * in world coordinates (WCS) and the {@code object2world} transformation
	 * matrix must be specified to define this object's place in the world.
	 *
	 * @param dest         Destination for found intersections ({@code null} =>
	 *                     create new).
	 * @param sortResult   Perform insertion sort in list.
	 * @param objectID     ID of object to test for intersections.
	 * @param path         Path in scene graph to this object.
	 * @param object2world Transforms object to world coordinates (OCS->WCS).
	 * @param ray          Ray expression in world coordinates (WCS).
	 *
	 * @return List containing found intersection (never {@code null}, same as
	 *         {@code dest} argument if it was non-{@code null}).
	 *
	 * @throws NullPointerException if a required input argument is {@code null}.
	 */
	public List<Face3DIntersection> getIntersectionsWithRay( List<Face3DIntersection> dest, boolean sortResult, Object objectID, Node3DPath path, Matrix3D object2world, Ray3D ray )
	{
		Matrix3D world2object = object2world.inverse();
		Ray3D ocsRay = new BasicRay3D( world2object, ray );

		List<Face3DIntersection> result = ( dest != null ) ? dest : new ArrayList<Face3DIntersection>();

		for ( FaceGroup faceGroup : getFaceGroups() )
		{
			for ( Face3D face : faceGroup.getFaces() )
			{
				Vector3D ocsPoint = face.getIntersection( ocsRay );
				if ( ocsPoint != null )
				{
					Vector3D wcsPoint = object2world.transform( ocsPoint );

					var intersection = new Face3DIntersection( objectID, object2world, this, path, face, ray, wcsPoint );
					if ( sortResult )
					{
						Face3DIntersection.addSortedByDistance( result, intersection );
					}
					else
					{
						result.add( intersection );
					}
				}
			}
		}

		return result;
	}

	/**
	 * Get vertex with the given index from this object.
	 *
	 * @param index Vertex index.
	 *
	 * @return Vertex (coordinates).
	 */
	public Vector3D getVertex( int index )
	{
		return vertices.get( index );
	}

	/**
	 * Get index of vertex at the specified point. If no vertex was found at the
	 * specified point, a new one is created.
	 *
	 * @param point Coordinates of vertex get vertex index of.
	 *
	 * @return Vertex index.
	 */
	public int getVertexIndex( Vector3D point )
	{
		return vertices.indexOfOrAdd( point );
	}

	/**
	 * Add vertex for the given point and return its index.
	 *
	 * @param point Coordinates of vertex to add.
	 *
	 * @return Vertex index.
	 */
	public int addVertex( Vector3D point )
	{
		List<Vector3D> vertexCoordinates = vertices;
		int result = vertexCoordinates.size();
		vertexCoordinates.add( point );
		return result;
	}

	/**
	 * Get coordinates of all vertices in this object.
	 *
	 * @return Point coordinates (one triplet per vertex).
	 */
	public List<Vector3D> getVertexCoordinates()
	{
		return Collections.unmodifiableList( vertices );
	}

	/**
	 * Get number of vertices in the model. Vertices are shared amongst faces to
	 * reduce the number of transformations required (vertices have an average
	 * usage count that approaches 3, so the gain is significant).
	 *
	 * @return Number of vertices.
	 */
	public int getVertexCount()
	{
		return vertices.size();
	}

	/**
	 * Invalidate derived data, because the face has been modified.
	 */
	void invalidate()
	{
		orientedBoundingBox = null;
		collisionNode = null;
	}

	/**
	 * Set coordinates of all vertices in this object. This is only allowed when no
	 * faces have been added yet, since the object integrity is otherwise lost.
	 *
	 * @param vertexCoordinates Vertex coordinates (one triplet per vertex).
	 *
	 * @throws IllegalStateException if faces have been added to the object.
	 */
	public void setVertexCoordinates( @NotNull Collection<Vector3D> vertexCoordinates )
	{
		vertices.clear();
		vertices.addAll( vertexCoordinates );
		invalidate();
	}

	/**
	 * Add {@link Face3D} to this object.
	 *
	 * @param appearance Appearance.
	 * @param smooth     Smoothing flag.
	 * @param twoSided   Two-sided flag.
	 * @param face       Face to add.
	 */
	public void addFace( Appearance appearance, boolean smooth, boolean twoSided, Face3D face )
	{
		FaceGroup faceGroup = getFaceGroup( appearance, smooth, twoSided );
		faceGroup.addFace( face );
	}

	/**
	 * Returns a face group with the given properties. If there an existing face
	 * group is found, it is returned. Otherwise a new face group is created.
	 *
	 * @param appearance Appearance.
	 * @param smooth     Smoothing flag.
	 * @param twoSided   Two-sided flag.
	 *
	 * @return Face group.
	 */
	public FaceGroup getFaceGroup( @Nullable Appearance appearance, boolean smooth, boolean twoSided )
	{
		FaceGroup result = null;

		for ( FaceGroup faceGroup : faceGroups )
		{
			//noinspection ObjectEquality
			if ( ( faceGroup.getAppearance() == appearance ) &&
			     ( faceGroup.isSmooth() == smooth ) &&
			     ( faceGroup.isTwoSided() == twoSided ) )
			{
				result = faceGroup;
				break;
			}
		}

		if ( result == null )
		{
			result = new FaceGroup( appearance, smooth, twoSided );
			addFaceGroup( result );
		}

		return result;
	}

	/**
	 * Returns a low-detail representation of the object or the object itself,
	 * based on the visual size of the object.
	 *
	 * @param area Approximate visual size of the object, in pixels.
	 *
	 * @return Object suitable for the specified visual size.
	 */
	public Node3D getLevelOfDetail( double area )
	{
		Node3D lowDetail = this.lowDetail;
		//noinspection ObjectEquality
		return ( area >= getLowDetailThreshold() ) ? this : ( ( lowDetail instanceof Object3D ) && ( lowDetail != this ) ) ? ( (Object3D)lowDetail ).getLevelOfDetail( area ) : lowDetail;
	}

	/**
	 * Returns a low-detail representation of the object. If {@code null} is
	 * returned, the object will not be rendered at low detail levels. Objects that
	 * should always be rendered at full detail may return {@code this}.
	 *
	 * @return Low-detail representation of the object.
	 */
	public Node3D getLowDetail()
	{
		return lowDetail;
	}

	/**
	 * Sets the low-detail representation of the object. If {@code null} is
	 * returned, the object will not be rendered below the {@link
	 * #getLowDetailThreshold() low-detail threshold}. Objects that should always
	 * be rendered at full detail may return {@code this}.
	 *
	 * @param lowDetail Low-detail representation of the object.
	 */
	public void setLowDetail( Node3D lowDetail )
	{
		this.lowDetail = lowDetail;
	}

	/**
	 * Returns the threshold value for using the low-detail representation of the
	 * object, specified as the area in pixels occupied by the object in image
	 * space. If the approximated area occupied by the object is smaller, the
	 * low-detail representation will be rendered instead.
	 *
	 * @return Low-detail threshold, in pixels.
	 */
	public double getLowDetailThreshold()
	{
		return lowDetailThreshold;
	}

	/**
	 * Sets the threshold value for using the low-detail representation of the
	 * object, specified as the area in pixels occupied by the object in image
	 * space. If the approximated area occupied by the object is smaller, the
	 * low-detail representation will be rendered instead.
	 *
	 * @param lowDetailThreshold Low-detail threshold, in pixels.
	 */
	public void setLowDetailThreshold( double lowDetailThreshold )
	{
		this.lowDetailThreshold = lowDetailThreshold;
	}

	/**
	 * Returns whether this object provides a low-detail version.
	 *
	 * @return {@code true} if a low-detail version is available.
	 */
	public boolean isLowDetailAvailable()
	{
		//noinspection ObjectEquality
		return ( getLowDetail() != this ) && ( getLowDetailThreshold() > 0.0 );
	}

	/**
	 * Low-detail representation of the object, consisting of a bounding box.
	 */
	@SuppressWarnings ( "UnusedDeclaration" )
	protected static class LowDetailObject3D
	extends Object3D
	{
		/**
		 * Bounding box.
		 */
		private final Bounds3D bounds;

		/**
		 * Appearance.
		 */
		private final Appearance appearance;

		/**
		 * Constructs a new instance.
		 *
		 * @param bounds     Bounding box.
		 * @param appearance Appearance.
		 */
		protected LowDetailObject3D( Bounds3D bounds, Appearance appearance )
		{
			this.bounds = bounds;
			this.appearance = appearance;

			var p1 = new Vector3D( bounds.v1.x, bounds.v1.y, bounds.v1.z );
			var p2 = new Vector3D( bounds.v2.x, bounds.v1.y, bounds.v1.z );
			var p3 = new Vector3D( bounds.v1.x, bounds.v2.y, bounds.v1.z );
			var p4 = new Vector3D( bounds.v2.x, bounds.v2.y, bounds.v1.z );
			var p5 = new Vector3D( bounds.v1.x, bounds.v1.y, bounds.v2.z );
			var p6 = new Vector3D( bounds.v2.x, bounds.v1.y, bounds.v2.z );
			var p7 = new Vector3D( bounds.v1.x, bounds.v2.y, bounds.v2.z );
			var p8 = new Vector3D( bounds.v2.x, bounds.v2.y, bounds.v2.z );

			Object3DBuilder builder = getBuilder();
			UVMap uvMap = new BoxUVMap( Scene.MM );
			builder.addQuad( p1, p3, p7, p5, appearance, uvMap, false );
			builder.addQuad( p2, p6, p8, p4, appearance, uvMap, false );
			builder.addQuad( p1, p5, p6, p2, appearance, uvMap, false );
			builder.addQuad( p4, p8, p7, p3, appearance, uvMap, false );
			builder.addQuad( p1, p2, p4, p3, appearance, uvMap, false );
			builder.addQuad( p5, p7, p8, p6, appearance, uvMap, false );
		}

		@Override
		public Bounds3D getOrientedBoundingBox()
		{
			return bounds;
		}

		@Override
		public boolean equals( Object object )
		{
			boolean result = false;
			if ( object == this )
			{
				result = true;
			}
			else if ( object instanceof LowDetailObject3D )
			{
				LowDetailObject3D other = (LowDetailObject3D)object;
				result = bounds.equals( other.bounds ) &&
				         appearance.equals( other.appearance );
			}
			return result;
		}

		@Override
		public int hashCode()
		{
			int result = bounds.hashCode();
			result = 31 * result + appearance.hashCode();
			return result;
		}
	}

	/**
	 * Returns whether the given object has the same geometry as this object.
	 * This is a strict check: order of vertices, faces and outlines, and
	 * tessellation of faces must all be equal.
	 *
	 * @param other Object to compare with.
	 *
	 * @return {@code true} if the objects have the same geometry.
	 */
	public boolean sameGeometryAs( @NotNull Object3D other )
	{
		return vertices.equals( other.vertices ) &&
		       faceGroups.equals( other.faceGroups );
	}
}
