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
package ab.j3d.geom;

import org.jspecify.annotations.*;
import java.util.*;

import ab.j3d.*;
import ab.j3d.appearance.*;
import ab.j3d.geom.tessellator.*;
import ab.j3d.model.*;

/**
 * This class can be used to slice 3D objects.
 *
 * @author Peter S. Heijnen
 */
@SuppressWarnings( { "OverlyComplexMethod", "AccessingNonPublicFieldOfAnotherObject" } )
public class Object3DSlicer
{
	/**
	 * Cutting plane that slices the object.
	 */
	private @Nullable Plane3D cuttingPlane = null;

	/**
	 * Transforms 2D plane coordinates to 3D object coordinates.
	 */
	private Matrix3D plane2object = Matrix3D.IDENTITY;

	/**
	 * Transforms 3D object coordinates to 2D plane coordinates.
	 */
	private Matrix3D object2plane = Matrix3D.IDENTITY;

	/**
	 * Distance from cutting plane to each vertex of the object.
	 *
	 * Set by {@link #slice} method.
	 */
	private final DoubleArray objectVertexDistances = new DoubleArray();

	/**
	 * This flag indicates whether faces are intersected. If this is disabled,
	 * intersecting faces are simply omitted from the result.
	 */
	private boolean intersectFaces = true;

	/**
	 * This flag indicates whether triangles are intersected. If this is
	 * disabled, intersecting triangles are simply omitted from the result.
	 */
	private boolean intersectTriangles = true;

	/**
	 * This flag indicate whether duplicate vertices will be removed from
	 * resulting objects.
	 *
	 * It may be wise to set this to {@code false} for large meshes, because the
	 * required look-ups may not be worth the cost (duplicate vertices are only
	 * created for intersection points).
	 */
	private boolean removeDuplicateVertices = true;

	/**
	 * Is intersection slice enabled.
	 */
	private boolean sliceEnabled = false;

	/**
	 * 3D object for intersection slice.
	 *
	 * Initialized by {@link #slice} method.
	 */
	private @Nullable Object3D sliceObject = null;

	/**
	 * Appearance to use for face of {@link #sliceObject}.
	 *
	 * This should be set before a slice operation is started.
	 */
	private @Nullable Appearance sliceAppearance = null;

	/**
	 * UV-map for face of {@link #sliceObject}.
	 *
	 * This should be set before a slice operation is started.
	 */
	private @Nullable UVMap sliceUVMap = null;

	/**
	 * Slice intersection graph. The graph nodes are mapped by vertex index in
	 * {@link #sliceObject}.
	 */
	private final Map<Integer, IntersectionNode> sliceIntersectionGraph = new HashMap<>();

	/**
	 * Plane vertices for intersection.
	 */
	private final HashList<Vector2D> sliceVertices = new HashList<>();

	/**
	 * Appearance override for {@link #topObject}. If set to {@code null}, the
	 * original appearance will be maintained.
	 *
	 * This should be set before a slice operation is started.
	 */
	private @Nullable Appearance topAppearance = null;

	/**
	 * Appearance override for {@link #bottomObject}. If set to {@code null},
	 * the original appearance will be maintained.
	 *
	 * This should be set before a slice operation is started.
	 */
	private @Nullable Appearance bottomAppearance = null;

	/**
	 * Is top object enabled.
	 */
	private boolean topEnabled = false;

	/**
	 * Is bottom object enabled.
	 */
	private boolean bottomEnabled = false;

	/**
	 * Is top object capped.
	 */
	private boolean topCapped = true;

	/**
	 * Is bottom object capped.
	 */
	private boolean bottomCapped = true;

	/**
	 * 3D object with top part of sliced object.
	 *
	 * Initialized by {@link #slice}.
	 */
	private @Nullable Object3D topObject = null;

	/**
	 * 3D object with bottom part of sliced object.
	 *
	 * Initialized by {@link #slice}.
	 */
	private @Nullable Object3D bottomObject = null;

	/**
	 * Maps source object vertex indices to top object vertex indices.
	 *
	 * Initialized by {@link #processObject}.
	 */
	private @Nullable IntArray topObjectVertexMap = null;

	/**
	 * Maps source object vertex indices to bottom object vertex indices.
	 *
	 * Initialized by {@link #processObject}.
	 */
	private @Nullable IntArray bottomObjectVertexMap = null;

	/**
	 * Builder for top part of a face that intersects the cutting plane.
	 *
	 * Initialized by {@link #processFace}.
	 */
	private @Nullable Face3DBuilder topFace = null;

	/**
	 * Builder for bottom part of a face that intersects the cutting plane.
	 *
	 * Initialized by {@link #processFace}.
	 */
	private @Nullable Face3DBuilder bottomFace = null;

	/**
	 * Builder for top part of a face that intersects the cutting plane.
	 *
	 * Initialized by {@link #processFace}.
	 */
	private @Nullable IntArray topFaceVertexMap = null;

	/**
	 * Builder for bottom part of a face that intersects the cutting plane.
	 *
	 * Initialized by {@link #processFace}.
	 */
	private @Nullable IntArray bottomFaceVertexMap = null;

	/**
	 * Link list for top outline, (re)used by {@link #processOutline}.
	 */
	private @Nullable IntArray topOutlineNext = null;

	/**
	 * Link list for bottom outline ,(re)used by {@link #processOutline}.
	 */
	private @Nullable IntArray bottomOutlineNext = null;

	/**
	 * List of intersection vertices, (re)used by {@link #processOutline}.
	 */
	private @Nullable List<Vector3D> outlineIntersections = null;

	/**
	 * List of intersection positions, (re)used by {@link #processOutline}.
	 */
	private @Nullable DoubleArray outlineIntersectionPositions = null;

	/**
	 * New top outline buffer, (re)used by {@link #processOutline}.
	 */
	private @Nullable IntArray newTopOutline = null;

	/**
	 * New bottom outline buffer, (re)used by {@link #processOutline}.
	 */
	private @Nullable IntArray newBottomOutline = null;

	/**
	 * Slice object using the given cutting plane.
	 *
	 * @param object       Object to slice.
	 * @param cuttingPlane Cutting plane that slices the object.
	 */
	public void slice( Object3D object, Plane3D cuttingPlane )
	{
		setCuttingPlane( cuttingPlane );
		slice( object );
	}

	/**
	 * Slice object.
	 *
	 * @param object Object to slice.
	 */
	public void slice( Object3D object )
	{
		processObject( object );
	}

	/**
	 * Get cutting plane.
	 *
	 * @return Cutting plane.
	 */
	public Plane3D getCuttingPlane()
	{
		return cuttingPlane;
	}

	/**
	 * Set cutting plane.
	 *
	 * @param cuttingPlane Cutting plane to use.
	 */
	public void setCuttingPlane( Plane3D cuttingPlane )
	{
		this.cuttingPlane = cuttingPlane;

		Vector3D planeNormal = cuttingPlane.getNormal();
		double planeDistance = cuttingPlane.getDistance();

		Matrix3D plane2object = Matrix3D.getPlaneTransform( planeNormal.multiply( planeDistance ), planeNormal, true );
		this.plane2object = plane2object;
		object2plane = plane2object.inverse();
	}

	/**
	 * Set cutting plane.
	 *
	 * @param plane2object Transformation from plane to object coordinates.
	 */
	public void setCuttingPlane( Matrix3D plane2object )
	{
		cuttingPlane = new BasicPlane3D( plane2object, true );
		this.plane2object = plane2object;
		object2plane = plane2object.inverse();
	}

	/**
	 * Get appearance for top object. This overrides the appearance of the
	 * original object.
	 *
	 * @return Appearance override for top object; {@code null} if original
	 * appearance is kept.
	 */
	public @Nullable Appearance getTopAppearance()
	{
		return topAppearance;
	}

	/**
	 * Set appearance for top object. This overrides the appearance of the
	 * original object.
	 *
	 * @param appearance Appearance override for top object; {@code null} to
	 *                   keep original appearance.
	 */
	public void setTopAppearance( @Nullable Appearance appearance )
	{
		topAppearance = appearance;
	}

	/**
	 * Test whether the top object should be capped.
	 *
	 * @return {@code true} if the top object is capped; {@code false} if the
	 * top object is not capped.
	 */
	public boolean isTopCapped()
	{
		return topCapped;
	}

	/**
	 * Set whether the top object should be capped.
	 *
	 * @param enabled {@code true} if the top object should be capped; {@code
	 *                false} if the top object should not be capped.
	 */
	public void setTopCapped( boolean enabled )
	{
		topCapped = enabled;
	}

	/**
	 * Test whether creation of the top object is enabled.
	 *
	 * @return {@code true} if a top object may be created; {@code false} if a
	 * top object is never created.
	 */
	public boolean isTopEnabled()
	{
		return topEnabled;
	}

	/**
	 * Set whether creation of the top object is enabled.
	 *
	 * @param enabled {@code true} if a top object may be created; {@code false}
	 *                if a top object should not be created.
	 */
	public void setTopEnabled( boolean enabled )
	{
		topEnabled = enabled;
	}

	/**
	 * Get 3D object with top part of last sliced object.
	 *
	 * @return Top part of last sliced object; {@code null} the sliced object
	 * was completely below the cutting plane, or no object was sliced yet.
	 */
	public Object3D getTopObject()
	{
		Object3D result = topObject;
		if ( result != null )
		{
			List<FaceGroup> topFaceGroups = result.getFaceGroups();
			if ( topFaceGroups.isEmpty() )
			{
				result = null;
			}
		}
		return result;
	}

	/**
	 * Get whether faces are intersected. If this is disabled, intersecting
	 * faces are simply omitted from the result.
	 *
	 * @return {@code true} if faces are intersected; {@code false} if
	 * intersecting faces are removed.
	 */
	public boolean isIntersectFaces()
	{
		return intersectFaces;
	}

	/**
	 * Set whether faces are intersected. If this is disabled, intersecting
	 * faces are simply omitted from the result.
	 *
	 * @param enabled {@code true} if faces are intersected; {@code false} if
	 *                intersecting faces are removed.
	 */
	public void setIntersectFaces( boolean enabled )
	{
		intersectFaces = enabled;
	}

	/**
	 * Get whether triangles are intersected. If this is disabled, intersecting
	 * triangles are simply omitted from the result.
	 *
	 * @return {@code true} if triangles are intersected; {@code false} if
	 * intersecting triangles are removed.
	 */
	public boolean isIntersectTriangles()
	{
		return intersectTriangles;
	}

	/**
	 * Set whether triangles are intersected. If this is disabled, intersecting
	 * triangles are simply omitted from the result.
	 *
	 * @param enabled {@code true} if triangles are intersected; {@code false}
	 *                if intersecting triangles are removed.
	 */
	public void setIntersectTriangles( boolean enabled )
	{
		intersectTriangles = enabled;
	}

	/**
	 * Get flag that indicates whether duplicate vertices will be removed from
	 * resulting objects.
	 *
	 * It may be wise to set this to {@code false} for large meshes, because the
	 * required look-ups may not be worth the cost (duplicate vertices are only
	 * created for intersection points).
	 *
	 * @return {@code true} if duplicate object vertices are removed; {@code
	 * false} if duplicate vertices are accepted.
	 */
	public boolean isRemoveDuplicateVertices()
	{
		return removeDuplicateVertices;
	}

	/**
	 * Get flag that indicates whether duplicate vertices will be removed from
	 * resulting objects.
	 *
	 * It may be wise to set this to {@code false} for large meshes, because the
	 * required look-ups may not be worth the cost (duplicate vertices are only
	 * created for intersection points).
	 *
	 * @param enabled {@code true} if duplicate object vertices are removed;
	 *                {@code false} if duplicate vertices are accepted.
	 */
	public void setRemoveDuplicateVertices( boolean enabled )
	{
		removeDuplicateVertices = enabled;
	}

	/**
	 * Get appearance for faces on the cutting plane.
	 *
	 * @return Appearance for faces on the cutting plane.
	 */
	public Appearance getSliceAppearance()
	{
		return sliceAppearance;
	}

	/**
	 * Set appearance for faces on the cutting plane.
	 *
	 * @param appearance Appearance for faces on the cutting plane.
	 */
	public void setSliceAppearance( Appearance appearance )
	{
		sliceAppearance = appearance;
	}

	/**
	 * Test whether creation of the slice object is enabled.
	 *
	 * @return {@code true} if a slice object may be created; {@code false} if a
	 * slice object is never created.
	 */
	public boolean isSliceEnabled()
	{
		return sliceEnabled;
	}

	/**
	 * Set whether creation of the slice object is enabled.
	 *
	 * @param enabled {@code true} if a slice object may be created; {@code
	 *                false} if a slice object should not be created.
	 */
	public void setSliceEnabled( boolean enabled )
	{
		sliceEnabled = enabled;
	}

	/**
	 * Get UV-map used for face of slice.
	 *
	 * @return UV-map used for face of slice; {@code null} if no UV-map is used.
	 */
	public UVMap getSliceUVMap()
	{
		return sliceUVMap;
	}

	/**
	 * Set UV-map for face of slice.
	 *
	 * This should be set before a slice operation is started.
	 *
	 * @param uvMap UV-map for face of slice; {@code null} to use no UV-map.
	 */
	public void setSliceUVMap( UVMap uvMap )
	{
		sliceUVMap = uvMap;
	}

	/**
	 * 3D object for intersection slice.
	 *
	 * @return Intersection slice object; {@code null} if the sliced object
	 * contained no faces that intersected the cutting plane, or no object was
	 * sliced yet.
	 */
	public Object3D getSliceObject()
	{
		Object3D result;

		Object3D sliceObject = this.sliceObject;
		if ( sliceObject != null )
		{
			List<FaceGroup> faceGroups = sliceObject.getFaceGroups();
			result = faceGroups.isEmpty() ? null : sliceObject;
		}
		else
		{
			result = null;
		}

		return result;
	}

	/**
	 * Test whether the bottom object should be capped.
	 *
	 * @return {@code true} if the bottom object is capped; {@code false} if the
	 * bottom object is not capped.
	 */
	public boolean isBottomCapped()
	{
		return bottomCapped;
	}

	/**
	 * Set whether the bottom object should be capped.
	 *
	 * @param enabled {@code true} if the bottom object should be capped; {@code
	 *                false} if the bottom object should not be capped.
	 */
	public void setBottomCapped( boolean enabled )
	{
		bottomCapped = enabled;
	}

	/**
	 * Test whether creation of the bottom object is enabled.
	 *
	 * @return {@code true} if a bottom object may be created; {@code false} if
	 * a bottom object is never created.
	 */
	public boolean isBottomEnabled()
	{
		return bottomEnabled;
	}

	/**
	 * Set whether creation of the bottom object is enabled.
	 *
	 * @param enabled {@code true} if a bottom object may be created; {@code
	 *                false} if a bottom object should not be created.
	 */
	public void setBottomEnabled( boolean enabled )
	{
		bottomEnabled = enabled;
	}

	/**
	 * Get appearance for bottom object. This overrides the appearance of the
	 * original object.
	 *
	 * @return Appearance override for bottom object; {@code null} if original
	 * appearance is kept.
	 */
	public @Nullable Appearance getBottomAppearance()
	{
		return bottomAppearance;
	}

	/**
	 * Set appearance for bottom object. This overrides the appearance of the
	 * original object.
	 *
	 * @param appearance Appearance override for bottom object; {@code null} to
	 *                   keep original appearance.
	 */
	public void setBottomAppearance( @Nullable Appearance appearance )
	{
		bottomAppearance = appearance;
	}

	/**
	 * Get 3D object with bottom part of last sliced object.
	 *
	 * @return Bottom part of last sliced object; {@code null} the sliced object
	 * was completely above the cutting plane, or no object was sliced yet.
	 */
	public Object3D getBottomObject()
	{
		Object3D result = bottomObject;
		if ( result != null )
		{
			List<FaceGroup> topFaceGroups = result.getFaceGroups();
			if ( topFaceGroups.isEmpty() )
			{
				result = null;
			}
		}
		return result;
	}

	/**
	 * Slice object.
	 *
	 * @param object Object to slice.
	 */
	private void processObject( Object3D object )
	{
		Plane3D cuttingPlane = getCuttingPlane();
		Vector3D planeNormal = cuttingPlane.getNormal();
		double planeDistance = cuttingPlane.getDistance();

		List<Vector3D> vertexCoordinates = object.getVertexCoordinates();
		int vertexCount = vertexCoordinates.size();

		DoubleArray vertexDistances = objectVertexDistances;
		vertexDistances.clear();
		vertexDistances.ensureCapacity( vertexCount );

		boolean bottom = false;
		boolean top = false;
		for ( Vector3D point : vertexCoordinates )
		{
			double d = Vector3D.dot( planeNormal, point ) - planeDistance;
			vertexDistances.add( d );

			if ( d < 0.0 )
			{
				bottom = true;
			}
			else
			{
				top = true;
			}
		}

		Object3D topObject = ( top && topEnabled ) ? bottom ? createObject3D() : object : null;
		Object3D bottomObject = ( bottom && bottomEnabled ) ? top ? createObject3D() : object : null;

		this.topObject = topObject;
		sliceObject = top && bottom && sliceEnabled ? new Object3D() : null;
		sliceVertices.clear();
		sliceIntersectionGraph.clear();
		this.bottomObject = bottomObject;

		if ( top && bottom )
		{
			if ( topObject != null )
			{
				IntArray topVertexMap = topObjectVertexMap;
				if ( topVertexMap == null )
				{
					topVertexMap = new IntArray( vertexCount );
					topObjectVertexMap = topVertexMap;
				}
				else
				{
					topVertexMap.clear();
				}
			}

			if ( bottomObject != null )
			{
				IntArray bottomVertexMap = bottomObjectVertexMap;
				if ( bottomVertexMap == null )
				{
					bottomVertexMap = new IntArray( vertexCount );
					bottomObjectVertexMap = bottomVertexMap;
				}
				else
				{
					bottomVertexMap.clear();
				}
			}

			for ( FaceGroup faceGroup : object.getFaceGroups() )
			{
				for ( Face3D face3D : faceGroup.getFaces() )
				{
					processFace( object, faceGroup, face3D );
				}
			}

			if ( !sliceIntersectionGraph.isEmpty() )
			{
				buildCaps();
			}
		}
	}

	/**
	 * Slice face.
	 *
	 * @param object    Object being sliced.
	 * @param faceGroup Face group to which the sliced face belongs.
	 * @param face      Face to slice.
	 */
	private void processFace( Object3D object, FaceGroup faceGroup, Face3D face )
	{
		Object3D topObject = this.topObject;
		Object3D bottomObject = this.bottomObject;
		IntArray topObjectVertexMap = ( topObject != null ) ? this.topObjectVertexMap : null;
		IntArray bottomObjectVertexMap = ( bottomObject != null ) ? this.bottomObjectVertexMap : null;
		Appearance topAppearance = ( this.topAppearance != null ) ? this.topAppearance : faceGroup.getAppearance();
		Appearance bottomAppearance = ( this.bottomAppearance != null ) ? this.bottomAppearance : faceGroup.getAppearance();

		Vector3D faceNormal = face.getNormal();
		Tessellation tessellation = face.getTessellation();
		int faceVertexCount = face.getVertexCount();

		boolean bottom = false;
		boolean top = false;

		for ( int i = 0; i < faceVertexCount; i++ )
		{
			Vertex3D faceVertex = face.getVertex( i );

			double d = objectVertexDistances.get( faceVertex.vertexCoordinateIndex );
			if ( d < 0.0 )
			{
				bottom = true;
			}
			else
			{
				top = true;
			}
		}

		if ( top && bottom )
		{
			if ( intersectFaces )
			{
				Face3DBuilder topFace = null;
				if ( topObject != null )
				{
					topFace = this.topFace;
					if ( topFace == null )
					{
						topFace = new Face3DBuilder( topObject, faceNormal );
						this.topFace = topFace;
					}
					else
					{
						topFace.initialize( topObject, faceNormal );
					}

					IntArray topVertexMap = topFaceVertexMap;
					if ( topVertexMap == null )
					{
						topVertexMap = new IntArray( faceVertexCount );
						topFaceVertexMap = topVertexMap;
					}
					else
					{
						topVertexMap.clear();
					}
					topVertexMap.setSize( faceVertexCount, -1 );
				}

				Face3DBuilder bottomFace = null;
				if ( bottomObject != null )
				{
					bottomFace = this.bottomFace;
					if ( bottomFace == null )
					{
						bottomFace = new Face3DBuilder( bottomObject, faceNormal );
						this.bottomFace = bottomFace;
					}
					else
					{
						bottomFace.initialize( bottomObject, faceNormal );
					}

					IntArray bottomVertexMap = bottomFaceVertexMap;
					if ( bottomVertexMap == null )
					{
						bottomVertexMap = new IntArray( faceVertexCount );
						bottomFaceVertexMap = bottomVertexMap;
					}
					else
					{
						bottomVertexMap.clear();
					}
					bottomVertexMap.setSize( faceVertexCount, -1 );
				}

				for ( TessellationPrimitive primitive : tessellation.getPrimitives() )
				{
					processPrimitive( object, face, primitive );
				}

				if ( ( topFace != null ) || ( bottomFace != null ) )
				{
					for ( int[] outline : tessellation.getOutlines() )
					{
						processOutline( object, face, outline );
					}
				}

				if ( ( topFace != null ) && !topFace.isEmpty() )
				{
					topObject.addFace( topAppearance, faceGroup.isSmooth(), faceGroup.isTwoSided(), topFace.buildFace3D() );
					topFace.reset();
				}

				if ( ( bottomFace != null ) && !bottomFace.isEmpty() )
				{
					bottomObject.addFace( bottomAppearance, faceGroup.isSmooth(), faceGroup.isTwoSided(), bottomFace.buildFace3D() );
					bottomFace.reset();
				}
			}
		}
		else if ( top ) /* face completely above */
		{
			if ( isTopEnabled() )
			{
				//noinspection ConstantConditions
				copyFace( object, face, topObject, topObject.getFaceGroup( topAppearance, faceGroup.isSmooth(), faceGroup.isTwoSided() ), topObjectVertexMap );
			}
		}
		else if ( bottom ) /* face completely below */
		{
			if ( isBottomEnabled() )
			{
				//noinspection ConstantConditions
				copyFace( object, face, bottomObject, bottomObject.getFaceGroup( bottomAppearance, faceGroup.isSmooth(), faceGroup.isTwoSided() ), bottomObjectVertexMap );
			}
		}
		else
		{
			throw new AssertionError( "face should be on at least one side!" );
		}
	}

	/**
	 * Process tessellation primitive.
	 *
	 * @param object    Object being sliced.
	 * @param face      Face being sliced.
	 * @param primitive Tessellation primitive to slice.
	 */
	private void processPrimitive( Object3D object, Face3D face, TessellationPrimitive primitive )
	{
		boolean bottom = false;
		boolean top = false;

		for ( int vertex : primitive.getVertices() )
		{
			double d = objectVertexDistances.get( face.getVertex( vertex ).vertexCoordinateIndex );
			if ( d < 0.0 )
			{
				bottom = true;
			}
			else
			{
				top = true;
			}
		}

		if ( top && bottom ) /* primitive intersects cutting plane */
		{
			int[] triangles = primitive.getTriangles();
			for ( int i = 0; i < triangles.length; i += 3 )
			{
				Vertex3D v1 = face.getVertex( triangles[ i ] );
				Vertex3D v2 = face.getVertex( triangles[ i + 1 ] );
				Vertex3D v3 = face.getVertex( triangles[ i + 2 ] );

				processTriangle( object, v1, v2, v3 );
			}
		}
		else if ( top ) /* primitive completely above */
		{
			if ( isTopEnabled() )
			{
				copyPrimitive( object, face, primitive, topObjectVertexMap, topObject, topFace, topFaceVertexMap );
			}
		}
		else if ( bottom ) /* primitive completely below */
		{
			if ( isBottomEnabled() )
			{
				copyPrimitive( object, face, primitive, bottomObjectVertexMap, bottomObject, bottomFace, bottomFaceVertexMap );
			}
		}
		else
		{
			throw new AssertionError( "primitive should be on at least one side!" );
		}
	}

	/**
	 * Slice triangle.
	 *
	 * @param object Object being sliced.
	 * @param v1     First vertex of triangle.
	 * @param v2     Second vertex of triangle.
	 * @param v3     Third vertex of triangle.
	 */
	private void processTriangle( Object3D object, Vertex3D v1, Vertex3D v2, Vertex3D v3 )
	{
		Object3D topObject = this.topObject;
		Object3D bottomObject = this.bottomObject;
		IntArray topObjectVertexMap = ( topObject != null ) ? this.topObjectVertexMap : null;
		IntArray bottomObjectVertexMap = ( bottomObject != null ) ? this.bottomObjectVertexMap : null;
		Face3DBuilder topFace = ( topObject != null ) ? this.topFace : null;
		Face3DBuilder bottomFace = ( bottomObject != null ) ? this.bottomFace : null;
		boolean intersect = intersectTriangles;

		double d1 = objectVertexDistances.get( v1.vertexCoordinateIndex );
		double d2 = objectVertexDistances.get( v2.vertexCoordinateIndex );
		double d3 = objectVertexDistances.get( v3.vertexCoordinateIndex );

		// In the diagrams below, notice that the winding (clockwise or
		// counter-clockwise) of triangle (v1,v2,v3) must always match the
		// winding of triangle (i1,i2,vi). This gives the intersection edges
		// a distinct direction, which is used to identify holes.

		if ( d1 < 0.0 )
		{
			if ( d2 < 0.0 )
			{
				if ( d3 < 0.0 )
				{
					//                above
					// -------------- intersection
					//   v1  v2  v3   below
					//
					if ( bottomFace != null )
					{
						addTriangle( object, v1, v2, v3, bottomObject, bottomFace, bottomObjectVertexMap );
					}
				}
				else if ( intersect )
				{
					//       v3       above
					// ----i1--i2---> intersection
					//   v1      v2   below
					//
					Vertex3D i1 = calculateIntersectionVertex( v1, d1, v3, d3 );
					Vertex3D i2 = calculateIntersectionVertex( v2, d2, v3, d3 );

					if ( topFace != null )
					{
						addTriangle( object, i1, i2, v3, topObject, topFace, topObjectVertexMap );
					}

					addIntersectionEdge( i1.point, i2.point );

					if ( bottomFace != null )
					{
						addQuad( object, i2, i1, v1, v2, bottomObject, bottomFace, bottomObjectVertexMap );
					}
				}
			}
			else if ( intersect ) /* d2 >= 0.0 */
			{
				if ( d3 < 0.0 )
				{
					//       v2       above
					// ----i1--i2---> intersection
					//   v3      v1   below
					//
					Vertex3D i1 = calculateIntersectionVertex( v3, d3, v2, d2 );
					Vertex3D i2 = calculateIntersectionVertex( v1, d1, v2, d2 );

					if ( topFace != null )
					{
						addTriangle( object, i1, i2, v2, topObject, topFace, topObjectVertexMap );
					}

					addIntersectionEdge( i1.point, i2.point );

					if ( bottomFace != null )
					{
						addQuad( object, i2, i1, v3, v1, bottomObject, bottomFace, bottomObjectVertexMap );
					}
				}
				else
				{
					//   v3      v2   above
					// ----i2--i1---> intersection
					//       v1       below
					//
					Vertex3D i1 = calculateIntersectionVertex( v1, d1, v2, d2 );
					Vertex3D i2 = calculateIntersectionVertex( v1, d1, v3, d3 );

					if ( topFace != null )
					{
						addQuad( object, i2, i1, v2, v3, topObject, topFace, topObjectVertexMap );
					}

					addIntersectionEdge( i2.point, i1.point );

					if ( bottomFace != null )
					{
						addTriangle( object, i1, i2, v1, bottomObject, bottomFace, bottomObjectVertexMap );
					}
				}
			}
		}
		else /* d1 >= 0.0 */
		{
			if ( d2 >= 0.0 )
			{
				if ( d3 >= 0.0 )
				{
					//   v1  v2  v3   above
					// -------------- intersection
					//                below
					//
					if ( topFace != null )
					{
						addTriangle( object, v1, v2, v3, topObject, topFace, topObjectVertexMap );
					}
				}
				else if ( intersect ) /* d3 < 0.0 */
				{
					//   v2      v1   above
					// ----i2--i1---> intersection
					//       v3       below
					//
					Vertex3D i1 = calculateIntersectionVertex( v1, d1, v3, d3 );
					Vertex3D i2 = calculateIntersectionVertex( v2, d2, v3, d3 );

					if ( topFace != null )
					{
						addQuad( object, i2, i1, v1, v2, topObject, topFace, topObjectVertexMap );
					}

					addIntersectionEdge( i2.point, i1.point );

					if ( bottomFace != null )
					{
						addTriangle( object, i1, i2, v3, bottomObject, bottomFace, bottomObjectVertexMap );
					}
				}
			}
			else if ( intersect ) /* d2 < 0.0 */
			{
				if ( d3 >= 0.0 )
				{
					//   v1      v3   above
					// ----i2--i1---> intersection
					//       v2       below
					//
					Vertex3D i1 = calculateIntersectionVertex( v2, d2, v3, d3 );
					Vertex3D i2 = calculateIntersectionVertex( v2, d2, v1, d1 );

					if ( topFace != null )
					{
						addQuad( object, i2, i1, v3, v1, topObject, topFace, topObjectVertexMap );
					}

					addIntersectionEdge( i2.point, i1.point );

					if ( bottomFace != null )
					{
						addTriangle( object, i1, i2, v2, bottomObject, bottomFace, bottomObjectVertexMap );
					}
				}
				else /* d3 < 0.0 */
				{
					//       v1       above
					// ----i1--i2---> intersection
					//   v2      v3   below
					//
					Vertex3D i1 = calculateIntersectionVertex( v1, d1, v2, d2 );
					Vertex3D i2 = calculateIntersectionVertex( v1, d1, v3, d3 );

					if ( topFace != null )
					{
						addTriangle( object, i1, i2, v1, topObject, topFace, topObjectVertexMap );
					}

					addIntersectionEdge( i1.point, i2.point );

					if ( bottomFace != null )
					{
						addQuad( object, i2, i1, v2, v3, bottomObject, bottomFace, bottomObjectVertexMap );
					}
				}
			}
		}
	}

	/**
	 * Add quad to a 3D face.
	 *
	 * @param object          Object being sliced.
	 * @param v1              First vertex of quad.
	 * @param v2              Second vertex of quad.
	 * @param v3              Third vertex of quad.
	 * @param v4              Fourth vertex of quad.
	 * @param targetObject    Target object
	 * @param targetFace      Target face.
	 * @param objectVertexMap Maps source object vertex coordinate indices
	 */
	private void addQuad( Object3D object, Vertex3D v1, Vertex3D v2, Vertex3D v3, Vertex3D v4, Object3D targetObject, Face3DBuilder targetFace, IntArray objectVertexMap )
	{
		int objectVertexIndex1 = ( v1.vertexCoordinateIndex < 0 ) ? getVertexIndex( targetObject, v1.point ) : copyObjectVertex( object, v1.vertexCoordinateIndex, targetObject, objectVertexMap );
		int objectVertexIndex2 = ( v2.vertexCoordinateIndex < 0 ) ? getVertexIndex( targetObject, v2.point ) : copyObjectVertex( object, v2.vertexCoordinateIndex, targetObject, objectVertexMap );
		int objectVertexIndex3 = ( v3.vertexCoordinateIndex < 0 ) ? getVertexIndex( targetObject, v3.point ) : copyObjectVertex( object, v3.vertexCoordinateIndex, targetObject, objectVertexMap );
		int objectVertexIndex4 = ( v4.vertexCoordinateIndex < 0 ) ? getVertexIndex( targetObject, v4.point ) : copyObjectVertex( object, v4.vertexCoordinateIndex, targetObject, objectVertexMap );

		int vi1 = targetFace.getVertexIndex( v1.point, objectVertexIndex1, v1.colorMapU, v1.colorMapV );
		int vi2 = targetFace.getVertexIndex( v2.point, objectVertexIndex2, v2.colorMapU, v2.colorMapV );
		int vi3 = targetFace.getVertexIndex( v3.point, objectVertexIndex3, v3.colorMapU, v3.colorMapV );
		int vi4 = targetFace.getVertexIndex( v4.point, objectVertexIndex4, v4.colorMapU, v4.colorMapV );

		targetFace.addQuad( vi1, vi2, vi3, vi4 );
	}

	/**
	 * Add triangle to a 3D face.
	 *
	 * @param object          Object being sliced.
	 * @param v1              First vertex of triangle.
	 * @param v2              Second vertex of triangle.
	 * @param v3              Third vertex of triangle.
	 * @param targetObject    Target object
	 * @param targetFace      Target face.
	 * @param objectVertexMap Maps source object vertex coordinate indices
	 */
	private void addTriangle( Object3D object, Vertex3D v1, Vertex3D v2, Vertex3D v3, Object3D targetObject, Face3DBuilder targetFace, IntArray objectVertexMap )
	{
		int objectVertexIndex1 = ( v1.vertexCoordinateIndex < 0 ) ? getVertexIndex( targetObject, v1.point ) : copyObjectVertex( object, v1.vertexCoordinateIndex, targetObject, objectVertexMap );
		int objectVertexIndex2 = ( v2.vertexCoordinateIndex < 0 ) ? getVertexIndex( targetObject, v2.point ) : copyObjectVertex( object, v2.vertexCoordinateIndex, targetObject, objectVertexMap );
		int objectVertexIndex3 = ( v3.vertexCoordinateIndex < 0 ) ? getVertexIndex( targetObject, v3.point ) : copyObjectVertex( object, v3.vertexCoordinateIndex, targetObject, objectVertexMap );

		int vi1 = targetFace.getVertexIndex( v1.point, objectVertexIndex1, v1.colorMapU, v1.colorMapV );
		int vi2 = targetFace.getVertexIndex( v2.point, objectVertexIndex2, v2.colorMapU, v2.colorMapV );
		int vi3 = targetFace.getVertexIndex( v3.point, objectVertexIndex3, v3.colorMapU, v3.colorMapV );

		targetFace.addTriangle( vi1, vi2, vi3 );
	}

	/**
	 * Slice outline.
	 *
	 * @param object  Object being sliced.
	 * @param face    Face being sliced.
	 * @param outline Outline to slice.
	 */
	private void processOutline( Object3D object, Face3D face, int[] outline )
	{
		Object3D topObject = this.topObject;
		Object3D bottomObject = this.bottomObject;
		IntArray topObjectVertexMap = ( topObject != null ) ? this.topObjectVertexMap : null;
		IntArray bottomObjectVertexMap = ( bottomObject != null ) ? this.bottomObjectVertexMap : null;
		Face3DBuilder topFace = ( topObject != null ) ? this.topFace : null;
		Face3DBuilder bottomFace = ( bottomObject != null ) ? this.bottomFace : null;
		IntArray topFaceVertexMap = ( topFace != null ) ? this.topFaceVertexMap : null;
		IntArray bottomFaceVertexMap = ( bottomFace != null ) ? this.bottomFaceVertexMap : null;

		boolean bottom = false;
		boolean top = false;

		for ( int vertex : outline )
		{
			double d = objectVertexDistances.get( face.getVertex( vertex ).vertexCoordinateIndex );
			if ( d < 0.0 )
			{
				bottom = true;
			}
			else
			{
				top = true;
			}
		}

		if ( top && bottom )
		{
			int outlineLength = outline.length;

			IntArray newTopOutline = this.newTopOutline;
			if ( newTopOutline == null )
			{
				newTopOutline = new IntArray( outlineLength );
				this.newTopOutline = newTopOutline;
			}
			else
			{
				newTopOutline.clear();
			}

			IntArray newBottomOutline = this.newBottomOutline;
			if ( newBottomOutline == null )
			{
				newBottomOutline = new IntArray( outlineLength );
				this.newBottomOutline = newBottomOutline;
			}
			else
			{
				newBottomOutline.clear();
			}

			boolean closed = outline[ outlineLength - 1 ] == outline[ 0 ];
			if ( closed )
			{
				/*
				 * Slicing algorithm for closed outlines.
				 *
				 * The basic principle of the algorithm is that we build two linked
				 * list of outline vertices; one for the top face, and one for the
				 * bottom face. When intersections are detected, we insert these
				 * into the link lists.
				 */

				/*
				 * Initialize linked lists and intersection containers.
				 */
				IntArray topNext = topOutlineNext;
				if ( topNext == null )
				{
					topNext = new IntArray( outlineLength * 2 );
					topOutlineNext = topNext;
				}
				else
				{
					topNext.clear();
				}
				topNext.setSize( outlineLength, -1 );

				IntArray bottomNext = bottomOutlineNext;
				if ( bottomNext == null )
				{
					bottomNext = new IntArray( outlineLength * 2 );
					bottomOutlineNext = bottomNext;
				}
				else
				{
					bottomNext.clear();
				}
				bottomNext.setSize( outlineLength, -1 );

				Vector3D intersectionDirection = Vector3D.cross( face.getNormal(), cuttingPlane.getNormal() );

				List<Vector3D> intersectionPoints = outlineIntersections;
				if ( intersectionPoints == null )
				{
					intersectionPoints = new ArrayList<>( outlineLength );
					outlineIntersections = intersectionPoints;
				}
				else
				{
					intersectionPoints.clear();
				}

				DoubleArray intersectionPositions = outlineIntersectionPositions;
				if ( intersectionPositions == null )
				{
					intersectionPositions = new DoubleArray( outlineLength );
					outlineIntersectionPositions = intersectionPositions;
				}
				else
				{
					intersectionPositions.clear();
				}

				/*
				 * Step 1: Build link list.
				 *
				 * Each element in the link list is the index of the next
				 * element in the link list. A -1 indicates that the element is
				 * not valid or is the last element of an outline.
				 *
				 * Intersection entries are added at the end of the link lists,
				 * since we don't know the next intersection point on the same
				 * side yet during this loop, that next entry will be set to -1
				 * at the moment, so we can fill in those entries in the next
				 * step.
				 */
				int curIndex = 0;
				Vertex3D curVertex = face.getVertex( outline[ curIndex ] );
				double curDistance = objectVertexDistances.get( curVertex.vertexCoordinateIndex );
				boolean curBottom = ( curDistance < 0.0 );

				for ( int nextIndex = 1; nextIndex < outlineLength; nextIndex++ )
				{
					Vertex3D nextVertex = face.getVertex( outline[ nextIndex ] );
					double nextDistance = objectVertexDistances.get( nextVertex.vertexCoordinateIndex );
					boolean nextSide = ( nextDistance < 0.0 );

					if ( curBottom != nextSide ) // intersection found
					{
						Vector3D intersectionPoint = calculateIntersectionPoint( curVertex.point, curDistance, nextVertex.point, nextDistance );
						intersectionPoints.add( intersectionPoint );
						intersectionPositions.add( Vector3D.dot( intersectionDirection, intersectionPoint ) );

						if ( nextSide ) // going from top to bottom
						{
							topNext.set( curIndex, bottomNext.size() );
							topNext.add( -1 );
							bottomNext.add( nextIndex );
						}
						else // going from bottom to top
						{

							bottomNext.set( curIndex, topNext.size() );
							topNext.add( nextIndex );
							bottomNext.add( -1 );
						}
					}
					else if ( curBottom ) // bottom edge
					{
						bottomNext.set( curIndex, nextIndex );
					}
					else // top edge
					{
						topNext.set( curIndex, nextIndex );
					}

					curIndex = nextIndex;
					curVertex = nextVertex;
					curDistance = nextDistance;
					curBottom = nextSide;
				}

				/*
				 * Step 2: Link intersection points.
				 *
				 * Intersection entries in the link list must still be linked
				 * together so that the outlines can be closed.
				 *
				 * The sorting loop below iterates 2 times for each pair of
				 * intersection points that will be linked in both link lists
				 * (this removed the -1 entries that were created in step 1).
				 */
				int intervalIndex1 = -1;
				double intervalPosition1 = Double.NEGATIVE_INFINITY;

				for ( boolean inside = false; ; inside = !inside )
				{
					// find next intersection point
					int intervalIndex2 = -1;
					double intervalPosition2 = Double.POSITIVE_INFINITY;

					for ( int index = outlineLength; index < topNext.size(); index++ )
					{
						if ( ( index != intervalIndex1 ) && ( ( topNext.get( index ) < 0 ) || ( bottomNext.get( index ) < 0 ) ) )
						{
							double position = intersectionPositions.get( index - outlineLength );
							if ( ( position >= intervalPosition1 ) && ( position < intervalPosition2 ) )
							{
								intervalIndex2 = index;
								intervalPosition2 = position;
							}
						}
					}

					if ( intervalIndex2 < 0 )
					{
						// no more intersection points => we're done
						break;
					}

					if ( inside ) // have interval pair (~~ inside polygon)
					{
						if ( topNext.get( intervalIndex1 ) < 0 ) // going from top to bottom at first intersection
						{
							topNext.set( intervalIndex1, intervalIndex2 );
							bottomNext.set( intervalIndex2, intervalIndex1 );
						}
						else // going from bottom to top at first intersection
						{
							topNext.set( intervalIndex2, intervalIndex1 );
							bottomNext.set( intervalIndex1, intervalIndex2 );
						}
					}

					intervalIndex1 = intervalIndex2;
					intervalPosition1 = intervalPosition2;
				}

				/*
				 * Step 3: Build top and bottom outlines.
				 *
				 * Walk through link lists and find all paths they contains.
				 *
				 * When a list entry is used it is set to -1 to mark it as
				 * 'used', so that it won't be found again.
				 */
				if ( topFace != null )
				{
					for ( int topStart = 0; topStart < outlineLength; topStart++ )
					{
						if ( topNext.get( topStart ) >= 0 ) // found top outline
						{
							for ( int index = topStart; index >= 0; index = topNext.set( index, -1 ) )
							{
								if ( index < outlineLength ) // add copy of original vertex
								{
									newTopOutline.add( copyFaceVertex( object, face, outline[ index ], topObject, topFace, topObjectVertexMap, topFaceVertexMap ) );
								}
								else // add intersection vertex
								{
									Vector3D point = intersectionPoints.get( index - outlineLength );
									newTopOutline.add( topFace.getVertexIndex( point, getVertexIndex( topObject, point ), 0.0f, 0.0f ) );
								}
							}

							topFace.addOutline( newTopOutline.toArray() );
							newTopOutline.clear();
						}
					}
				}

				if ( bottomFace != null )
				{
					for ( int bottomStart = 0; bottomStart < outlineLength; bottomStart++ )
					{
						if ( bottomNext.get( bottomStart ) >= 0 ) // found bottom outline
						{
							for ( int index = bottomStart; index >= 0; index = bottomNext.set( index, -1 ) )
							{
								if ( index < outlineLength ) // add copy of original vertex
								{
									newBottomOutline.add( copyFaceVertex( object, face, outline[ index ], bottomObject, bottomFace, bottomObjectVertexMap, bottomFaceVertexMap ) );
								}
								else // add intersection vertex
								{
									Vector3D point = intersectionPoints.get( index - outlineLength );
									newBottomOutline.add( bottomFace.getVertexIndex( point, getVertexIndex( bottomObject, point ), 0.0f, 0.0f ) );
								}
							}

							bottomFace.addOutline( newBottomOutline.toArray() );
							newBottomOutline.clear();
						}
					}
				}
			}
			else
			{
				/*
				 * Slicing algorithm for open outlines.
				 *
				 * Slicing an open outline is pretty straightforward. Simply
				 * iterate over the outline points and add outline sections as
				 * new outlines to either the top or bottom face.
				 */
				Vector3D prevPoint = null;
				double prevDist = 0.0;
				boolean prevTop = false;

				for ( int vertexIndex : outline )
				{
					Vertex3D curVertex = face.getVertex( vertexIndex );
					Vector3D curPoint = curVertex.point;
					double curDist = objectVertexDistances.get( curVertex.vertexCoordinateIndex );
					boolean curTop = ( curDist >= 0.0 );

					if ( ( prevPoint != null ) && ( curTop != prevTop ) ) // intersecting segment
					{
						Vector3D intersectionPoint = calculateIntersectionPoint( prevPoint, prevDist, curPoint, curDist );

						if ( curTop ) // going from bottom to top
						{
							if ( bottomFace != null ) // finish current bottom outline
							{
								newBottomOutline.add( bottomFace.getVertexIndex( intersectionPoint, getVertexIndex( bottomObject, intersectionPoint ), 0.0f, 0.0f ) );
								bottomFace.addOutline( newBottomOutline.toArray() );
								newBottomOutline.clear();
							}

							if ( topFace != null ) // start new top outline
							{
								newTopOutline.add( topFace.getVertexIndex( intersectionPoint, getVertexIndex( topObject, intersectionPoint ), 0.0f, 0.0f ) );
							}
						}
						else // going from top to bottom
						{
							if ( topFace != null ) // finish current top outline
							{
								newTopOutline.add( topFace.getVertexIndex( intersectionPoint, getVertexIndex( topObject, intersectionPoint ), 0.0f, 0.0f ) );
								topFace.addOutline( newTopOutline.toArray() );
								newTopOutline.clear();
							}

							if ( bottomFace != null ) // start new bottom outline
							{
								newBottomOutline.add( bottomFace.getVertexIndex( intersectionPoint, getVertexIndex( bottomObject, intersectionPoint ), 0.0f, 0.0f ) );
							}
						}

					}

					// add current vertex to bottom or top outline

					if ( curTop )
					{
						if ( topFace != null )
						{
							newTopOutline.add( copyFaceVertex( object, face, vertexIndex, topObject, topFace, topObjectVertexMap, topFaceVertexMap ) );
						}
					}
					else
					{
						if ( bottomFace != null )
						{
							newBottomOutline.add( copyFaceVertex( object, face, vertexIndex, bottomObject, bottomFace, bottomObjectVertexMap, bottomFaceVertexMap ) );
						}
					}


					prevPoint = curPoint;
					prevDist = curDist;
					prevTop = curTop;
				}

				// finish last outline
				if ( ( topFace != null ) && ( newTopOutline.size() > 1 ) )
				{
					topFace.addOutline( newTopOutline.toArray() );
					newTopOutline.clear();
				}

				if ( ( bottomFace != null ) && ( newBottomOutline.size() > 1 ) )
				{
					bottomFace.addOutline( newBottomOutline.toArray() );
					newBottomOutline.clear();
				}
			}
		}
		else if ( top ) // outline completely above
		{
			if ( topFace != null )
			{
				topFace.addOutline( copyFaceVertices( object, face, outline, topObjectVertexMap, topObject, topFace, topFaceVertexMap ) );
			}
		}
		else if ( bottom ) // outline completely below
		{
			if ( bottomFace != null )
			{
				bottomFace.addOutline( copyFaceVertices( object, face, outline, bottomObjectVertexMap, bottomObject, bottomFace, bottomFaceVertexMap ) );
			}
		}
		else // outline is void
		{
			throw new AssertionError( "outline should be on at least one side!" );
		}
	}

	/**
	 * Copy face to the top/bottom object.
	 *
	 * @param object          Object being sliced.
	 * @param face            Face to copy.
	 * @param targetObject    Object to add copied face to.
	 * @param targetFaceGroup Group to add copied face to.
	 * @param objectVertexMap Maps source object vertex coordinate indices
	 */
	private void copyFace( Object3D object, Face3D face, Object3D targetObject, FaceGroup targetFaceGroup, IntArray objectVertexMap )
	{
		int vertexCount = face.getVertexCount();

		List<Vertex3D> vertices = new ArrayList<>( vertexCount );
		for ( int i = 0; i < vertexCount; i++ )
		{
			Vertex3D vertex = face.getVertex( i );
			vertices.add( new Vertex3D( vertex.point, vertex.getNormal(), copyObjectVertex( object, vertex.vertexCoordinateIndex, targetObject, objectVertexMap ), vertex.colorMapU, vertex.colorMapV ) );
		}

		targetFaceGroup.addFace( new Face3D( face.getNormal(), face.getDistance(), vertices, face.getTessellation() ) );
	}

	/**
	 * Copy primitive from the currently processed face to the given
	 * (top/bottom) face.
	 *
	 * @param object          Object being sliced.
	 * @param face            Face being sliced.
	 * @param primitive       Primitive to copy.
	 * @param objectVertexMap Maps source object vertex coordinate indices to
	 *                        target object vertex indices.
	 * @param targetObject    Object to copy vertex to.
	 * @param targetFace      Face to copy primitive to.
	 * @param faceVertexMap   Maps vertex indices from{@code #face} to {@code
	 *                        targetFace}.
	 */
	private void copyPrimitive( Object3D object, Face3D face, TessellationPrimitive primitive, IntArray objectVertexMap, Object3D targetObject, Face3DBuilder targetFace, IntArray faceVertexMap )
	{
		int[] vertices = copyFaceVertices( object, face, primitive.getVertices(), objectVertexMap, targetObject, targetFace, faceVertexMap );

		if ( primitive instanceof QuadList )
		{
			targetFace.addPrimitive( new QuadList( vertices ) );
		}
		else if ( primitive instanceof QuadStrip )
		{
			targetFace.addPrimitive( new QuadStrip( vertices ) );
		}
		else if ( primitive instanceof TriangleFan )
		{
			targetFace.addPrimitive( new TriangleFan( vertices ) );
		}
		else if ( primitive instanceof TriangleList )
		{
			targetFace.addPrimitive( new TriangleList( vertices ) );
		}
		else if ( primitive instanceof TriangleStrip )
		{
			targetFace.addPrimitive( new TriangleStrip( vertices ) );
		}
		else
		{
			throw new AssertionError( "Don't know how to copy primitive: " + primitive );
		}
	}

	/**
	 * Copy vertices from one face to another. Vertices to be copied are
	 * specified using face vertex indices.
	 *
	 * The given {@code faceVertexMap} is used to reuse previously copied
	 * vertices. Its size must be equal to the number of vertices in {@code
	 * srcFace} and its elements be initialized to -1.
	 *
	 * @param object          Object being sliced.
	 * @param face            Face being sliced.
	 * @param vertices        Vertices to copy.
	 * @param objectVertexMap Maps source object vertex coordinate indices to
	 *                        target object vertex indices.
	 * @param targetObject    Object to copy vertices to.
	 * @param targetFace      Face to copy vertices to.
	 * @param faceVertexMap   Maps vertex indices from{@code #face} to {@code
	 *                        targetFace}.
	 *
	 * @return Indices of copied face vertices in {@code targetFace}.
	 */
	private int[] copyFaceVertices( Object3D object, Face3D face, int[] vertices, IntArray objectVertexMap, Object3D targetObject, Face3DBuilder targetFace, IntArray faceVertexMap )
	{
		int[] result = new int[ vertices.length ];

		for ( int i = 0; i < vertices.length; i++ )
		{
			result[ i ] = copyFaceVertex( object, face, vertices[ i ], targetObject, targetFace, objectVertexMap, faceVertexMap );
		}

		return result;
	}

	/**
	 * Copy vertex from one face to another. The vertex to copy is specified
	 * using face vertex indices.
	 *
	 * The given {@code faceVertexMap} is used to reuse previously copied
	 * vertices. Its size must be equal to the number of vertices in {@code
	 * srcFace} and its elements be initialized to -1.
	 *
	 * @param object          Object being sliced.
	 * @param face            Face being sliced.
	 * @param faceVertexIndex Vertex index in {@code face}.
	 * @param targetObject    Object to copy vertex to.
	 * @param targetFace      Face to copy vertices to.
	 * @param objectVertexMap Maps source object vertex coordinate indices to
	 *                        target object vertex indices.
	 * @param faceVertexMap   Maps face vertex indices from {@code face} to
	 *                        {@code targetFace}.
	 *
	 * @return Index of copied face vertex in {@code targetFace}.
	 */
	private int copyFaceVertex( Object3D object, Face3D face, int faceVertexIndex, Object3D targetObject, Face3DBuilder targetFace, IntArray objectVertexMap, IntArray faceVertexMap )
	{
		int result;

		if ( faceVertexIndex < faceVertexMap.size() )
		{
			result = faceVertexMap.get( faceVertexIndex );
			if ( result < 0 )
			{
				Vertex3D vertex = face.getVertex( faceVertexIndex );
				int objectVertexIndex = copyObjectVertex( object, vertex.vertexCoordinateIndex, targetObject, objectVertexMap );
				result = targetFace.getVertexIndex( vertex.point, objectVertexIndex, vertex.colorMapU, vertex.colorMapV );

				faceVertexMap.set( faceVertexIndex, result );
			}
		}
		else
		{
			Vertex3D vertex = face.getVertex( faceVertexIndex );
			int objectVertexIndex = copyObjectVertex( object, vertex.vertexCoordinateIndex, targetObject, objectVertexMap );
			result = targetFace.getVertexIndex( vertex.point, objectVertexIndex, vertex.colorMapU, vertex.colorMapV );

			faceVertexMap.ensureCapacity( face.getVertexCount() );
			faceVertexMap.setSize( faceVertexIndex, -1 );
			faceVertexMap.add( result );
		}

		return result;
	}

	/**
	 * Copy vertex from one object to another.
	 *
	 * @param object          Object being sliced.
	 * @param vertexIndex     Index of object vertex.
	 * @param targetObject    Object to copy vertex to.
	 * @param objectVertexMap Maps source object vertex coordinate indices to
	 *                        target object vertex indices.
	 *
	 * @return Index of copied face vertex in {@code targetFace}.
	 */
	private int copyObjectVertex( Object3D object, int vertexIndex, Object3D targetObject, IntArray objectVertexMap )
	{
		int result;

		if ( vertexIndex < objectVertexMap.size() )
		{
			result = objectVertexMap.get( vertexIndex );
			if ( result < 0 )
			{
				result = getVertexIndex( targetObject, object.getVertex( vertexIndex ) );
				objectVertexMap.set( vertexIndex, result );
			}
		}
		else
		{
			result = getVertexIndex( targetObject, object.getVertex( vertexIndex ) );

			int vertexCount = object.getVertexCount();
			if ( vertexIndex < vertexCount )
			{
				objectVertexMap.ensureCapacity( vertexCount );
				objectVertexMap.setSize( vertexIndex, -1 );
				objectVertexMap.add( result );
			}
		}

		return result;
	}

	/**
	 * This method is used to create a new 3D result object.
	 *
	 * @return Created object.
	 */
	private Object3D createObject3D()
	{
		return removeDuplicateVertices ? new Object3D() : new Object3D( new ArrayList<>() );
	}

	/**
	 * This method is used to get the index for a vertex of an 3D object.
	 *
	 * @param object Object to get vertex index for.
	 * @param point  Coordinates of vertex.
	 *
	 * @return Index of object vertex.
	 *
	 * @see Object3D#getVertexIndex
	 */
	private int getVertexIndex( Object3D object, Vector3D point )
	{
		return removeDuplicateVertices ? object.getVertexIndex( point ) : object.addVertex( point );
	}

	/**
	 * Calculate intersection point with cutting plane for an edge between the
	 * two given points. This only works if there is actually an intersection;
	 * if not, the result is unpredictable.
	 *
	 * @param p1 First point of edge.
	 * @param d1 Signed distance from the cutting plane to the first vertex.
	 * @param p2 Second point of edge.
	 * @param d2 Signed distance from the cutting plane to the second vertex.
	 *
	 * @return Intersection point on cutting plane.
	 */
	private Vector3D calculateIntersectionPoint( Vector3D p1, double d1, Vector3D p2, double d2 )
	{
		double total = d2 - d1;
		double r1 = d2 / total;
		double r2 = -d1 / total;

		double x = r1 * p1.x + r2 * p2.x;
		double y = r1 * p1.y + r2 * p2.y;
		double z = r1 * p1.z + r2 * p2.z;

		return new Vector3D( x, y, z );
	}

	/**
	 * Calculate intersection point with cutting plane for an edge between the
	 * two given vertices. This only works if there is actually an intersection;
	 * if not, the result is unpredictable.
	 *
	 * @param v1 First vertex of edge.
	 * @param d1 Signed distance from the cutting plane to the first vertex.
	 * @param v2 Second vertex of edge.
	 * @param d2 Signed distance from the cutting plane to the second vertex.
	 *
	 * @return Vertex on cutting plane with interpolated properties.
	 */
	private Vertex3D calculateIntersectionVertex( Vertex3D v1, double d1, Vertex3D v2, double d2 )
	{
		double total = d2 - d1;
		double r1 = d2 / total;
		double r2 = -d1 / total;

		Vector3D p1 = v1.point;
		Vector3D p2 = v2.point;

		double x = r1 * p1.x + r2 * p2.x;
		double y = r1 * p1.y + r2 * p2.y;
		double z = r1 * p1.z + r2 * p2.z;

		float u = (float)( r1 * v1.colorMapU + r2 * v2.colorMapU );
		float v = (float)( r1 * v1.colorMapV + r2 * v2.colorMapV );

		return new Vertex3D( new Vector3D( x, y, z ), -1, u, v );
	}

	/**
	 * Add intersection edge to the cutting plane. Intersection edges are the
	 * result of faces that intersect the cutting plane.
	 *
	 * @param v1 First point of edge.
	 * @param v2 Second point of edge.
	 */
	private void addIntersectionEdge( Vector3D v1, Vector3D v2 )
	{
		//noinspection OverlyComplexBooleanExpression
		if ( ( sliceEnabled || ( topEnabled && topCapped ) || ( bottomEnabled && bottomCapped ) ) && !v1.equals( v2 ) )
		{
			IntersectionNode node1 = addIntersectionNode( v1 );
			IntersectionNode node2 = addIntersectionNode( v2 );
			if ( node1 != node2 )
			{
				node1.connectTo( node2 );
			}
		}
	}

	/**
	 * Add node to plane intersection graph.
	 *
	 * @param point 3D point in object.
	 *
	 * @return Node in plane intersection graph.
	 */
	private IntersectionNode addIntersectionNode( Vector3D point )
	{
		Matrix3D object2plane = this.object2plane;
		var planePoint = new Vector2D( object2plane.transformX( point ), object2plane.transformY( point ) );
		int sliceVertexIndex = sliceVertices.indexOfOrAdd( planePoint );

		Map<Integer, IntersectionNode> graph = sliceIntersectionGraph;
		Integer key = sliceVertexIndex;
		IntersectionNode result = graph.get( key );
		if ( result == null )
		{
			result = new IntersectionNode( planePoint, sliceVertexIndex );
			graph.put( key, result );
		}

		return result;
	}

	/**
	 * Build caps from slice intersection graph.
	 */
	private void buildCaps()
	{
		Map<Integer, IntersectionNode> intersectionGraph = sliceIntersectionGraph;
		if ( !intersectionGraph.isEmpty() && ( sliceEnabled || topCapped || bottomCapped ) )
		{
			Collection<IntersectionNode> nodes = new ArrayList<>( intersectionGraph.values() );

			/*
			 * Build mesh from connected nodes and build caps from this mesh.
			 */
			if ( !nodes.isEmpty() )
			{
				List<IntersectionNode> path = new ArrayList<>();
				var mesh = new Mesh( Mesh.WindingRule.NONZERO );

				for ( IntersectionNode node : nodes )
				{
					if ( !node.visited )
					{
						addCapContours( mesh, path, node );
					}
				}

				mesh.finish();

				buildCapFaces( mesh );
			}
		}
	}

	/**
	 * Build faces for mesh that was created for the intersection slice.
	 *
	 * @param intersectionMesh Mesh with intersection slice.
	 */
	private void buildCapFaces( Mesh intersectionMesh )
	{
		HashList<Vector2D> planeVertices = this.sliceVertices;
		var tessellator = new Tessellator( planeVertices, intersectionMesh );

		List<TessellationPrimitive> ccwPrimitives = tessellator.getCounterClockwisePrimitives();
		if ( !ccwPrimitives.isEmpty() )
		{
			List<TessellationPrimitive> cwPrimitives = tessellator.getClockwisePrimitives();
			var ccwTessellation = new Tessellation( tessellator.getCounterClockwiseOutlines(), ccwPrimitives );
			var cwTessellation = new Tessellation( tessellator.getClockwiseOutlines(), cwPrimitives );

			Vector3D planeNormal = cuttingPlane.getNormal();
			Vector3D inversePlaneNormal = planeNormal.inverse();

			Object3D sliceObject = this.sliceEnabled ? this.sliceObject : null;
			boolean sliceEnabled = ( sliceObject != null );
			Appearance sliceAppearance = this.sliceAppearance;
			UVMap sliceUVMap = this.sliceUVMap;
			UVGenerator sliceUvGenerator = sliceEnabled ? UVGenerator.getColorMapInstance( sliceAppearance, sliceUVMap, planeNormal, false ) : null;
			List<Vertex3D> sliceVertices = sliceEnabled ? new ArrayList<>( planeVertices.size() ) : null;

			Object3D topObject = topCapped ? this.topObject : null;
			boolean topCapEnabled = ( topObject != null );
			Appearance topAppearance = topCapEnabled ? ( this.topAppearance != null ) ? this.topAppearance : sliceAppearance : null;
			UVGenerator topUvGenerator = topCapEnabled ? UVGenerator.getColorMapInstance( topAppearance, sliceUVMap, inversePlaneNormal, false ) : null;
			List<Vertex3D> topVertices = topCapEnabled ? new ArrayList<>( planeVertices.size() ) : null;

			Object3D bottomObject = bottomCapped ? this.bottomObject : null;
			boolean bottomCapEnabled = ( bottomObject != null );
			Appearance bottomAppearance = bottomCapEnabled ? ( this.bottomAppearance != null ) ? this.bottomAppearance : sliceAppearance : null;
			UVGenerator bottomUvGenerator = bottomCapEnabled ? UVGenerator.getColorMapInstance( bottomAppearance, sliceUVMap, planeNormal, false ) : null;
			List<Vertex3D> bottomVertices = bottomCapEnabled ? new ArrayList<>( planeVertices.size() ) : null;

			Matrix3D plane2object = this.plane2object;

			for ( Vector2D planePoint : planeVertices )
			{
				Vector3D point = plane2object.transform( planePoint.getX(), planePoint.getY(), 0.0 );

				if ( sliceEnabled )
				{
					sliceUvGenerator.generate( point );
					sliceVertices.add( new Vertex3D( point, planeNormal, getVertexIndex( sliceObject, point ), sliceUvGenerator.getU(), sliceUvGenerator.getV() ) );
				}

				if ( topCapEnabled )
				{
					topUvGenerator.generate( point );
					topVertices.add( new Vertex3D( point, inversePlaneNormal, getVertexIndex( topObject, point ), topUvGenerator.getU(), topUvGenerator.getV() ) );
				}

				if ( bottomCapEnabled )
				{
					bottomUvGenerator.generate( point );
					bottomVertices.add( new Vertex3D( point, planeNormal, getVertexIndex( bottomObject, point ), bottomUvGenerator.getU(), bottomUvGenerator.getV() ) );
				}
			}

			if ( sliceEnabled )
			{
				sliceObject.addFace( sliceAppearance, false, true, new Face3D( sliceVertices, ccwTessellation ) );
			}

			if ( topCapEnabled )
			{
				topObject.addFace( topAppearance, false, false, new Face3D( topVertices, cwTessellation ) );
			}

			if ( bottomCapEnabled )
			{
				bottomObject.addFace( bottomAppearance, false, false, new Face3D( bottomVertices, ccwTessellation ) );
			}
		}
	}

	/**
	 * This recursive method performs a depth-first walk through the
	 * intersection graph nodes, starting at an arbitrary point. Any loop it
	 * encounters, will be added as a contour to the given {@code mesh}.
	 *
	 * @param mesh Intersection mesh.
	 * @param path Walked path sofar.
	 * @param node Node to walk.
	 */
	private void addCapContours( Mesh mesh, List<IntersectionNode> path, IntersectionNode node )
	{
		int pathLength = path.size();
		path.add( node );
		node.visited = true;

		IntersectionNode previousNode = ( pathLength > 0 ) ? path.get( pathLength - 1 ) : null;
		for ( IntersectionNode nextNode : node.connectedTo )
		{
			if ( ( nextNode != node ) && ( nextNode != previousNode ) )
			{
				int cycleIndex = path.indexOf( nextNode );
				if ( cycleIndex < 0 )
				{
					// continue tree walk recursively
					addCapContours( mesh, path, nextNode );
				}
				else
				{
					// found cycle => add contour
					addContour( mesh, path, cycleIndex, path.size() );
				}
			}
		}

		// track back
		path.remove( pathLength );
	}

	/**
	 * Add contour (closed path) to mesh. The path is automatically closed by
	 * linking the last point tot he first point. This method also makes sure
	 * that the added path has counter-clockwise ordering.
	 *
	 * @param mesh  Mesh to add contour to.
	 * @param path  List containing path points.
	 * @param start Index of first point in list (inclusive).
	 * @param end   Index of last point in list (exclusive).
	 */
	private void addContour( Mesh mesh, List<IntersectionNode> path, int start, int end )
	{
		mesh.beginContour();

		for ( int i = start; i < end; i++ )
		{
			mesh.addVertex( path.get( i ).planePoint );
		}

		mesh.endContour();
	}

	/**
	 * This is used as a simple graph node.
	 */
	private static class IntersectionNode
	{
		/**
		 * This flag is used by {@link Object3DSlicer#buildCaps} and {@link
		 * Object3DSlicer#buildCapFaces} to make sure we don't start at graph
		 * walk at a node that was previously visited.
		 */
		private boolean visited = false;

		/**
		 * 2D point on intersection plane (projected by {@link
		 * Object3DSlicer#object2plane}.
		 */
		private final Vector2D planePoint;

		/**
		 * Index of {@link #planePoint} in {@link Object3DSlicer#sliceVertices}.
		 */
		private final int sliceVertexIndex;

		/**
		 * Set of nodes to which this node is connected.
		 */
		private final Set<IntersectionNode> connectedTo = new HashSet<>();

		/**
		 * Construct node.
		 *
		 * @param planePoint       2D point on intersection plane (projected by
		 *                         {@link Object3DSlicer#object2plane}.
		 * @param sliceVertexIndex Index of {@code planePoint} in {@link
		 *                         Object3DSlicer#sliceVertices}.
		 */
		IntersectionNode( Vector2D planePoint, int sliceVertexIndex )
		{
			this.planePoint = planePoint;
			this.sliceVertexIndex = sliceVertexIndex;
		}

		/**
		 * Connected another node to this node.
		 *
		 * @param node Node to connect to this node.
		 */
		public void connectTo( IntersectionNode node )
		{
			connectedTo.add( node );
		}

		@Override
		public int hashCode()
		{
			return sliceVertexIndex;
		}

		@Override
		public boolean equals( @Nullable Object obj )
		{
			return ( obj == this ) || ( ( obj instanceof IntersectionNode ) && ( sliceVertexIndex == ( (IntersectionNode)obj ).sliceVertexIndex ) );
		}

		@Override
		public String toString()
		{
			return sliceVertexIndex + ":" + planePoint;
		}
	}
}
