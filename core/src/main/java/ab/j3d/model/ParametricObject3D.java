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
 * Object with parametric geometry. The entire object shares a single 3D vector
 * as its parameter, while a linear function using that parameter is associated
 * with each vertex.
 *
 * @author Gerrit Meinders
 */
public class ParametricObject3D
extends Object3D
{
	/**
	 * Parametric coordinates.
	 */
	private final List<LinearFunction3D> parametricCoordinates;

	/**
	 * Parameter value matching the current vertex coordinates.
	 */
	private Vector3D parameter;

	/**
	 * Constructs a new parametric 3D object from two given variations, using
	 * the size of the objects as parameter.
	 */
	public ParametricObject3D()
	{
		parametricCoordinates = new ArrayList<>();
		parameter = Vector3D.ZERO;
	}

	/**
	 * Constructs a new parametric 3D object from two given variations, using
	 * the size of the objects as parameter.
	 *
	 * @param geometry              Object to be parameterized.
	 * @param parametricCoordinates Parametric vertex coordinates to use.
	 * @param initialParameter      Initial parameter value, corresponding
	 *                              with the current state of the geometry.
	 */
	public ParametricObject3D( Object3D geometry, List<LinearFunction3D> parametricCoordinates, Vector3D initialParameter )
	{
		for ( FaceGroup faceGroup : geometry.getFaceGroups() )
		{
			addFaceGroup( faceGroup );
		}

		this.parametricCoordinates = parametricCoordinates;
		parameter = initialParameter;

		updateVertexCoordinates();
	}

	/**
	 * Creates a parametric object 3D based on the given objects, using their
	 * respective sizes as parameter.
	 *
	 * <p>It is required that both objects have an identical tessellation.
	 * The tessellation of the first object is reused by the resulting
	 * parametric object, so that object should no longer be used.
	 *
	 * @param a First object.
	 * @param b Second object.
	 *
	 * @return Parametric object.
	 *
	 * @throws NullPointerException if {@link Object3D#getOrientedBoundingBox()}
	 * returns {@code null} for either object.
	 */
	public static @NotNull ParametricObject3D fromObjectsBySize( @NotNull Object3D a, @NotNull Object3D b )
	{
		Bounds3D boundsA = Objects.requireNonNull( a.getOrientedBoundingBox(), "first object is empty" );
		Bounds3D boundsB = Objects.requireNonNull( b.getOrientedBoundingBox(), "second object is empty" );
		return fromObjects( a, boundsA, b, boundsB );
	}

	/**
	 * Creates a parametric object 3D based on the given objects, using the
	 * given bounds as offset and parameter. This is useful for objects that are
	 * part of a larger whole, such as a glass pane inside a wooden frame.
	 *
	 * <p>It is required that both objects have an identical tessellation.
	 * The tessellation of the first object is reused by the resulting
	 * parametric object, so that object should no longer be used.
	 *
	 * @param objectA First object.
	 * @param boundsA Bounds used for the first object.
	 * @param objectB Second object.
	 * @param boundsB Bounds used for the second object.
	 *
	 * @return Parametric object.
	 */
	public static ParametricObject3D fromObjects( Object3D objectA, Bounds3D boundsA, Object3D objectB, Bounds3D boundsB )
	{
		Vector3D minA = boundsA.min();
		Vector3D minB = boundsB.min();

		Vector3D sizeA = boundsA.size();
		Vector3D sizeB = boundsB.size();

		List<LinearFunction3D> parametricCoordinates = new ArrayList<>( objectA.getVertexCount() );
		{
			List<Vector3D> coordinatesA = objectA.getVertexCoordinates();
			List<Vector3D> coordinatesB = objectB.getVertexCoordinates();

			for ( int i = 0; i < coordinatesA.size(); i++ )
			{
				Vector3D pointA = coordinatesA.get( i );
				Vector3D pointB = coordinatesB.get( i );

				LinearFunction3D point = LinearFunction3D.fromPoints( sizeA, pointA.minus( minA ), sizeB, pointB.minus( minB ) );
				parametricCoordinates.add( point );
			}
		}

		return new ParametricObject3D( objectA, parametricCoordinates, sizeA );
	}

	/**
	 * Returns the parameter value for the current geometry.
	 *
	 * @return Parameter value.
	 */
	public Vector3D getParameter()
	{
		return parameter;
	}

	/**
	 * Sets the parameter value and updates the geometry accordingly.
	 *
	 * @param parameter Parameter value.
	 */
	public void setParameter( Vector3D parameter )
	{
		if ( !this.parameter.equals( parameter ) )
		{
			this.parameter = parameter;
			updateVertexCoordinates();
		}
	}

	/**
	 * Updates vertex coordinates (including {@link Vertex3D#point}) based on
	 * the current parameter value, {@link #parameter}.
	 */
	private void updateVertexCoordinates()
	{
		Vector3D parameter = this.parameter;

		List<Vector3D> coordinates = new ArrayList<>( parametricCoordinates.size() );
		for ( LinearFunction3D parametricCoordinate : parametricCoordinates )
		{
			coordinates.add( parametricCoordinate.get( parameter ) );
		}
		setVertexCoordinates( coordinates );

		List<FaceGroup> original = getFaceGroups();
		List<FaceGroup> updated = new ArrayList<>( original.size() );
		for ( FaceGroup originalGroup : original )
		{
			var updatedGroup = new FaceGroup( originalGroup.getAppearance(), originalGroup.isSmooth(), originalGroup.isSmooth() );
			for ( Face3D face : originalGroup.getFaces() )
			{
				updatedGroup.addFace( face );
				for ( Vertex3D vertex : face.getVertices() )
				{
					vertex.point = coordinates.get( vertex.vertexCoordinateIndex );
				}
				face.updateNormal();
			}
			updated.add( updatedGroup );
		}
		setFaceGroups( updated );
	}

	/**
	 * Returns the parametric vertex coordinates of the object. Each element
	 * corresponds to an element of {@link #getVertexCoordinates()}.
	 *
	 * @return Parametric vertex coordinates.
	 */
	public List<LinearFunction3D> getParametricCoordinates()
	{
		return Collections.unmodifiableList( parametricCoordinates );
	}

	/**
	 * Sets the parametric vertex coordinates of the object.
	 *
	 * @param parametricCoordinates Parametric vertex coordinates.
	 */
	public void setParametricCoordinates( List<LinearFunction3D> parametricCoordinates )
	{
		this.parametricCoordinates.clear();
		this.parametricCoordinates.addAll( parametricCoordinates );
	}
}
