/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2022 Peter S. Heijnen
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
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.*;

import ab.j3d.*;
import static ab.j3d.geom.GeometryTools.*;
import ab.j3d.junit.*;

/**
 * This class tests the {@link GeometryTools} class.
 *
 * @author Peter S. Heijnen
 */
class TestGeometryTools
{
	private static final double CYLINDER_HEIGHT = 50.0;

	private static final double CYLINDER_RADIUS = 10.0;

	private record RayPolygonCase( Polygon3D polygon, double rayOriginX, double rayOriginY, double rayOriginZ, double rayDirectionX, double rayDirectionY, double rayDirectionZ, @Nullable Vector3D expected )
	{
	}

	private record RayPlaneCase( double planeNormalX, double planeNormalY, double planeNormalZ, double planeDistance, boolean planeTwoSided, Vector3D rayOrigin, Vector3D rayDirection, @Nullable Vector3D expected )
	{
	}

	private record PlaneNormalCase( Vector3D p1, Vector3D p2, Vector3D p3, double normalX, double normalY, double normalZ )
	{
	}

	private record PointInPolygonCase( Polygon3D polygon, double x, double y, double z, boolean expected )
	{
	}

	@ParameterizedTest
	@MethodSource( "orientedBoundingBoxes" )
	void testTestOrientedBoundingBoxIntersection( String first, String second, Matrix3D secondToFirst, boolean expected )
	{
		assertEquals( expected, testOrientedBoundingBoxIntersection( Bounds3D.fromString( first ), secondToFirst, Bounds3D.fromString( second ) ), expected ? "Expected collision" : "Expected no collision" );
	}

	private static Stream<Arguments> orientedBoundingBoxes()
	{
		return Stream.of(
		Arguments.of( "18.0,0.0,54.75;44.85,56.5,278.723625994732", "0.0,0.0,0.0;500.0,764.0,18.0", new Matrix3D(
			0.0, 0.0, 1.0, 0.0,
			1.0, 0.0, 0.0, 0.0,
			0.0, 1.0, 0.0, 18.0 ), false ),
		Arguments.of( "18.0,0.0,54.75;44.85,56.5,278.723625994732", "0.0,0.0,0.0;578.0,779.0,18.0", new Matrix3D(
			1.0, 0.0, 0.0, 11.0,
			0.0, 0.0, -1.0, 0.0,
			0.0, 1.0, 0.0, 10.5 ), false ),
		Arguments.of( "309.791845703125,0.0,54.75;336.641845703125,56.5,278.723625994732", "0.0,0.0,0.0;151.85658264160156,480.0,18.0", new Matrix3D(
			1.0, 0.0, 0.0, 184.3,
			0.0, 1.0, 0.0, 0.0,
			0.0, 0.0, 1.0, 195.5 ), true ),
		Arguments.of( "309.791845703125,0.0,54.75;336.641845703125,56.5,278.723625994732", "0.0,0.0,0.0;151.85658264160156,480.0,18.0", new Matrix3D(
			1.0, 0.0, 0.0, 184.3,
			0.0, 1.0, 0.0, 0.0,
			0.0, 0.0, 1.0, 195.5 ), true ),
		Arguments.of( "309.791845703125,0.0,54.75;336.641845703125,56.5,278.723625994732", "0.0,0.0,0.0;480.0,373.0,18.0", new Matrix3D(
			0.0, 0.0, 1.0, 336.6,
			1.0, 0.0, 0.0, 0.0,
			0.0, 1.0, 0.0, 18.0 ), true ),
		Arguments.of( "309.791845703125,0.0,54.75;336.641845703125,56.5,278.723625994732", "0.0,0.0,0.0;578.0,779.0,18.0", new Matrix3D(
			1.0, 0.0, 0.0, 11.0,
			0.0, 0.0, -1.0, 0.1,
			0.0, 1.0, 0.0, 10.5 ), true ),
		Arguments.of( "555.15,0.0,54.75;582.0,56.5,278.723625994732", "0.0,0.0,0.0;578.0,779.0,18.0", new Matrix3D(
			1.0, 0.0, 0.0, 11.0,
			0.0, 0.0, -1.0, 0.1,
			0.0, 1.0, 0.0, 10.5 ), true ),
		Arguments.of( "555.15,0.0,54.75;582.0,56.5,278.723625994732", "0.0,0.0,0.0;500.0,764.0,18.0", new Matrix3D(
			0.0, 0.0, 1.0, 581.9,
			1.0, 0.0, 0.0, 0.0,
			0.0, 1.0, 0.0, 18.0 ), true ) );
	}

	@ParameterizedTest
	@MethodSource( "rayPolygonCases" )
	void testGetIntersectionBetweenRayAndPolygon( RayPolygonCase testCase )
	{
		var ray = new BasicRay3D( testCase.rayOriginX(), testCase.rayOriginY(), testCase.rayOriginZ(), testCase.rayDirectionX(), testCase.rayDirectionY(), testCase.rayDirectionZ(), true );

		assertEquals( testCase.expected(), getIntersectionBetweenRayAndPolygon( testCase.polygon(), ray ) );
	}

	private static Stream<RayPolygonCase> rayPolygonCases()
	{
		/*
		 * Define tests to execute.
		 */
		var leftFrontBottom = new Vector3D( -1.0, -1.0, -1.0 );
		var leftFrontTop = new Vector3D( -1.0, -1.0, 1.0 );
		var leftRearBottom = new Vector3D( -1.0, 1.0, -1.0 );
		var leftRearTop = new Vector3D( -1.0, 1.0, 1.0 );
		var rightFrontBottom = new Vector3D( 1.0, -1.0, -1.0 );
		var rightFrontTop = new Vector3D( 1.0, -1.0, 1.0 );
		var rightRearBottom = new Vector3D( 1.0, 1.0, -1.0 );
		var rightRearTop = new Vector3D( 1.0, 1.0, 1.0 );

		Polygon3D leftSide = new BasicPolygon3D( new Vector3D[] { leftRearBottom, leftRearTop, leftFrontTop, leftFrontBottom }, false );
		Polygon3D rightSide = new BasicPolygon3D( new Vector3D[] { rightFrontBottom, rightFrontTop, rightRearTop, rightRearBottom }, false );
		Polygon3D frontSide = new BasicPolygon3D( new Vector3D[] { leftFrontBottom, leftFrontTop, rightFrontTop, rightFrontBottom }, false );
		Polygon3D rearSide = new BasicPolygon3D( new Vector3D[] { rightRearBottom, rightRearTop, leftRearTop, leftRearBottom }, false );
		Polygon3D bottomSide = new BasicPolygon3D( new Vector3D[] { leftRearBottom, leftFrontBottom, rightFrontBottom, rightRearBottom }, false );
		Polygon3D topSide = new BasicPolygon3D( new Vector3D[] { leftFrontTop, leftRearTop, rightRearTop, rightFrontTop }, false );

		return Stream.of(
		new RayPolygonCase( leftSide, -2.0, 0.0, 0.0, 1.0, 0.0, 0.0, Vector3D.NEGATIVE_X_AXIS ),
		new RayPolygonCase( leftSide, -1.0, 0.0, 0.0, 1.0, 0.0, 0.0, Vector3D.NEGATIVE_X_AXIS ),
		new RayPolygonCase( leftSide, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, null ),
		new RayPolygonCase( leftSide, 1.0, 0.0, 0.0, 1.0, 0.0, 0.0, null ),
		new RayPolygonCase( leftSide, 2.0, 0.0, 0.0, 1.0, 0.0, 0.0, null ),

		new RayPolygonCase( rightSide, -2.0, 0.0, 0.0, -1.0, 0.0, 0.0, null ),
		new RayPolygonCase( rightSide, -1.0, 0.0, 0.0, -1.0, 0.0, 0.0, null ),
		new RayPolygonCase( rightSide, 0.0, 0.0, 0.0, -1.0, 0.0, 0.0, null ),
		new RayPolygonCase( rightSide, 1.0, 0.0, 0.0, -1.0, 0.0, 0.0, Vector3D.POSITIVE_X_AXIS ),
		new RayPolygonCase( rightSide, 2.0, 0.0, 0.0, -1.0, 0.0, 0.0, Vector3D.POSITIVE_X_AXIS ),

		new RayPolygonCase( frontSide, 0.0, -2.0, 0.0, 0.0, 1.0, 0.0, Vector3D.NEGATIVE_Y_AXIS ),
		new RayPolygonCase( frontSide, 0.0, -1.0, 0.0, 0.0, 1.0, 0.0, Vector3D.NEGATIVE_Y_AXIS ),
		new RayPolygonCase( frontSide, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, null ),
		new RayPolygonCase( frontSide, 0.0, 1.0, 0.0, 0.0, 1.0, 0.0, null ),
		new RayPolygonCase( frontSide, 0.0, 2.0, 0.0, 0.0, 1.0, 0.0, null ),

		new RayPolygonCase( rearSide, 0.0, -2.0, 0.0, 0.0, -1.0, 0.0, null ),
		new RayPolygonCase( rearSide, 0.0, -1.0, 0.0, 0.0, -1.0, 0.0, null ),
		new RayPolygonCase( rearSide, 0.0, 0.0, 0.0, 0.0, -1.0, 0.0, null ),
		new RayPolygonCase( rearSide, 0.0, 1.0, 0.0, 0.0, -1.0, 0.0, Vector3D.POSITIVE_Y_AXIS ),
		new RayPolygonCase( rearSide, 0.0, 2.0, 0.0, 0.0, -1.0, 0.0, Vector3D.POSITIVE_Y_AXIS ),

		new RayPolygonCase( bottomSide, 0.0, 0.0, -2.0, 0.0, 0.0, 1.0, Vector3D.NEGATIVE_Z_AXIS ),
		new RayPolygonCase( bottomSide, 0.0, 0.0, -1.0, 0.0, 0.0, 1.0, Vector3D.NEGATIVE_Z_AXIS ),
		new RayPolygonCase( bottomSide, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, null ),
		new RayPolygonCase( bottomSide, 0.0, 0.0, 1.0, 0.0, 0.0, 1.0, null ),
		new RayPolygonCase( bottomSide, 0.0, 0.0, 2.0, 0.0, 0.0, 1.0, null ),

		new RayPolygonCase( topSide, 0.0, 0.0, -2.0, 0.0, 0.0, -1.0, null ),
		new RayPolygonCase( topSide, 0.0, 0.0, -1.0, 0.0, 0.0, -1.0, null ),
		new RayPolygonCase( topSide, 0.0, 0.0, 0.0, 0.0, 0.0, -1.0, null ),
		new RayPolygonCase( topSide, 0.0, 0.0, 1.0, 0.0, 0.0, -1.0, Vector3D.POSITIVE_Z_AXIS ),
		new RayPolygonCase( topSide, 0.0, 0.0, 2.0, 0.0, 0.0, -1.0, Vector3D.POSITIVE_Z_AXIS ) );
	}

	/**
	 * Test the {@link GeometryTools#getIntersectionBetweenRayAndPlane} method.
	 */
	@ParameterizedTest
	@MethodSource( "rayPlaneCases" )
	void testGetIntersectionBetweenRayAndPlane( RayPlaneCase testCase )
	{
		Vector3D result = getIntersectionBetweenRayAndPlane( testCase.planeNormalX(), testCase.planeNormalY(), testCase.planeNormalZ(), testCase.planeDistance(), testCase.planeTwoSided(), testCase.rayOrigin(), testCase.rayDirection(), true );

		assertEquals( testCase.expected(), result );
	}

	private static Stream<RayPlaneCase> rayPlaneCases()
	{
		return Stream.of(
		/*
		 * Tests with plane: Z = -5
		 */

		new RayPlaneCase( 0.0, 0.0, 1.0, -5.0, false, new Vector3D( 0.0, 0.0, -10.0 ), Vector3D.NEGATIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, 1.0, -5.0, false, new Vector3D( 0.0, 0.0, 0.0 ), Vector3D.NEGATIVE_Z_AXIS, new Vector3D( 0.0, 0.0, -5.0 ) ),
		new RayPlaneCase( 0.0, 0.0, 1.0, -5.0, false, new Vector3D( 0.0, 0.0, 10.0 ), Vector3D.NEGATIVE_Z_AXIS, new Vector3D( 0.0, 0.0, -5.0 ) ),
		new RayPlaneCase( 0.0, 0.0, 1.0, -5.0, false, new Vector3D( 0.0, 0.0, -10.0 ), Vector3D.POSITIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, 1.0, -5.0, false, new Vector3D( 0.0, 0.0, 0.0 ), Vector3D.POSITIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, 1.0, -5.0, false, new Vector3D( 0.0, 0.0, 10.0 ), Vector3D.POSITIVE_Z_AXIS, null ),

		new RayPlaneCase( 0.0, 0.0, 1.0, -5.0, true, new Vector3D( 0.0, 0.0, -10.0 ), Vector3D.NEGATIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, 1.0, -5.0, true, new Vector3D( 0.0, 0.0, 0.0 ), Vector3D.NEGATIVE_Z_AXIS, new Vector3D( 0.0, 0.0, -5.0 ) ),
		new RayPlaneCase( 0.0, 0.0, 1.0, -5.0, true, new Vector3D( 0.0, 0.0, 10.0 ), Vector3D.NEGATIVE_Z_AXIS, new Vector3D( 0.0, 0.0, -5.0 ) ),
		new RayPlaneCase( 0.0, 0.0, 1.0, -5.0, true, new Vector3D( 0.0, 0.0, -10.0 ), Vector3D.POSITIVE_Z_AXIS, new Vector3D( 0.0, 0.0, -5.0 ) ),
		new RayPlaneCase( 0.0, 0.0, 1.0, -5.0, true, new Vector3D( 0.0, 0.0, 0.0 ), Vector3D.POSITIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, 1.0, -5.0, true, new Vector3D( 0.0, 0.0, 10.0 ), Vector3D.POSITIVE_Z_AXIS, null ),

		/*
		 * Tests with plane: Z = 0
		 */

		new RayPlaneCase( 0.0, 0.0, 1.0, 0.0, false, new Vector3D( 0.0, 0.0, -10.0 ), Vector3D.NEGATIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, 1.0, 0.0, false, new Vector3D( 0.0, 0.0, 0.0 ), Vector3D.NEGATIVE_Z_AXIS, Vector3D.ZERO ),
		new RayPlaneCase( 0.0, 0.0, 1.0, 0.0, false, new Vector3D( 0.0, 0.0, 10.0 ), Vector3D.NEGATIVE_Z_AXIS, Vector3D.ZERO ),
		new RayPlaneCase( 0.0, 0.0, 1.0, 0.0, false, new Vector3D( 0.0, 0.0, -10.0 ), Vector3D.POSITIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, 1.0, 0.0, false, new Vector3D( 0.0, 0.0, 0.0 ), Vector3D.POSITIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, 1.0, 0.0, false, new Vector3D( 0.0, 0.0, 10.0 ), Vector3D.POSITIVE_Z_AXIS, null ),

		new RayPlaneCase( 0.0, 0.0, -1.0, 0.0, false, new Vector3D( 0.0, 0.0, -10.0 ), Vector3D.NEGATIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, -1.0, 0.0, false, new Vector3D( 0.0, 0.0, 0.0 ), Vector3D.NEGATIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, -1.0, 0.0, false, new Vector3D( 0.0, 0.0, 10.0 ), Vector3D.NEGATIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, -1.0, 0.0, false, new Vector3D( 0.0, 0.0, -10.0 ), Vector3D.POSITIVE_Z_AXIS, Vector3D.ZERO ),
		new RayPlaneCase( 0.0, 0.0, -1.0, 0.0, false, new Vector3D( 0.0, 0.0, 0.0 ), Vector3D.POSITIVE_Z_AXIS, Vector3D.ZERO ),
		new RayPlaneCase( 0.0, 0.0, -1.0, 0.0, false, new Vector3D( 0.0, 0.0, 10.0 ), Vector3D.POSITIVE_Z_AXIS, null ),

		/*
		 * Tests with plane: Z = 5
		 */

		new RayPlaneCase( 0.0, 0.0, 1.0, 5.0, false, new Vector3D( 0.0, 0.0, -10.0 ), Vector3D.NEGATIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, 1.0, 5.0, false, new Vector3D( 0.0, 0.0, 0.0 ), Vector3D.NEGATIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, 1.0, 5.0, false, new Vector3D( 0.0, 0.0, 10.0 ), Vector3D.NEGATIVE_Z_AXIS, new Vector3D( 0.0, 0.0, 5.0 ) ),
		new RayPlaneCase( 0.0, 0.0, 1.0, 5.0, false, new Vector3D( 0.0, 0.0, -10.0 ), Vector3D.POSITIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, 1.0, 5.0, false, new Vector3D( 0.0, 0.0, 0.0 ), Vector3D.POSITIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, 1.0, 5.0, false, new Vector3D( 0.0, 0.0, 10.0 ), Vector3D.POSITIVE_Z_AXIS, null ),

		new RayPlaneCase( 0.0, 0.0, 1.0, 5.0, true, new Vector3D( 0.0, 0.0, -10.0 ), Vector3D.NEGATIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, 1.0, 5.0, true, new Vector3D( 0.0, 0.0, 0.0 ), Vector3D.NEGATIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, 1.0, 5.0, true, new Vector3D( 0.0, 0.0, 10.0 ), Vector3D.NEGATIVE_Z_AXIS, new Vector3D( 0.0, 0.0, 5.0 ) ),
		new RayPlaneCase( 0.0, 0.0, 1.0, 5.0, true, new Vector3D( 0.0, 0.0, -10.0 ), Vector3D.POSITIVE_Z_AXIS, new Vector3D( 0.0, 0.0, 5.0 ) ),
		new RayPlaneCase( 0.0, 0.0, 1.0, 5.0, true, new Vector3D( 0.0, 0.0, 0.0 ), Vector3D.POSITIVE_Z_AXIS, new Vector3D( 0.0, 0.0, 5.0 ) ),
		new RayPlaneCase( 0.0, 0.0, 1.0, 5.0, true, new Vector3D( 0.0, 0.0, 10.0 ), Vector3D.POSITIVE_Z_AXIS, null ),

		new RayPlaneCase( 0.0, 0.0, -1.0, -5.0, false, new Vector3D( 0.0, 0.0, -10.0 ), Vector3D.NEGATIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, -1.0, -5.0, false, new Vector3D( 0.0, 0.0, 0.0 ), Vector3D.NEGATIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, -1.0, -5.0, false, new Vector3D( 0.0, 0.0, 10.0 ), Vector3D.NEGATIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, -1.0, -5.0, false, new Vector3D( 0.0, 0.0, -10.0 ), Vector3D.POSITIVE_Z_AXIS, new Vector3D( 0.0, 0.0, 5.0 ) ),
		new RayPlaneCase( 0.0, 0.0, -1.0, -5.0, false, new Vector3D( 0.0, 0.0, 0.0 ), Vector3D.POSITIVE_Z_AXIS, new Vector3D( 0.0, 0.0, 5.0 ) ),
		new RayPlaneCase( 0.0, 0.0, -1.0, -5.0, false, new Vector3D( 0.0, 0.0, 10.0 ), Vector3D.POSITIVE_Z_AXIS, null ),

		new RayPlaneCase( 0.0, 0.0, -1.0, -5.0, true, new Vector3D( 0.0, 0.0, -10.0 ), Vector3D.NEGATIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, -1.0, -5.0, true, new Vector3D( 0.0, 0.0, 0.0 ), Vector3D.NEGATIVE_Z_AXIS, null ),
		new RayPlaneCase( 0.0, 0.0, -1.0, -5.0, true, new Vector3D( 0.0, 0.0, 10.0 ), Vector3D.NEGATIVE_Z_AXIS, new Vector3D( 0.0, 0.0, 5.0 ) ),
		new RayPlaneCase( 0.0, 0.0, -1.0, -5.0, true, new Vector3D( 0.0, 0.0, -10.0 ), Vector3D.POSITIVE_Z_AXIS, new Vector3D( 0.0, 0.0, 5.0 ) ),
		new RayPlaneCase( 0.0, 0.0, -1.0, -5.0, true, new Vector3D( 0.0, 0.0, 0.0 ), Vector3D.POSITIVE_Z_AXIS, new Vector3D( 0.0, 0.0, 5.0 ) ),
		new RayPlaneCase( 0.0, 0.0, -1.0, -5.0, true, new Vector3D( 0.0, 0.0, 10.0 ), Vector3D.POSITIVE_Z_AXIS, null ),

		/*
		 * Tests with plane: X = 0
		 */

		new RayPlaneCase( 1.0, 0.0, 0.0, 0.0, false, new Vector3D( 1.0, 1.0, 1.0 ), Vector3D.POSITIVE_X_AXIS, null ),
		new RayPlaneCase( 1.0, 0.0, 0.0, 0.0, false, new Vector3D( 1.0, 1.0, 1.0 ), Vector3D.POSITIVE_Y_AXIS, null ),
		new RayPlaneCase( 1.0, 0.0, 0.0, 0.0, false, new Vector3D( 1.0, 1.0, 1.0 ), Vector3D.POSITIVE_Z_AXIS, null ),
		new RayPlaneCase( 1.0, 0.0, 0.0, 0.0, false, new Vector3D( 1.0, 1.0, 1.0 ), Vector3D.NEGATIVE_X_AXIS, new Vector3D( 0.0, 1.0, 1.0 ) ),
		new RayPlaneCase( 1.0, 0.0, 0.0, 0.0, false, new Vector3D( 1.0, 1.0, 1.0 ), Vector3D.NEGATIVE_Y_AXIS, null ),
		new RayPlaneCase( 1.0, 0.0, 0.0, 0.0, false, new Vector3D( 1.0, 1.0, 1.0 ), Vector3D.NEGATIVE_Z_AXIS, null ) );
	}

	@ParameterizedTest
	@MethodSource( "rayBoxCases" )
	void testGetIntersectionBetweenRayAndBox( Vector3D origin, Vector3D direction, @Nullable Vector3D expected, String message )
	{
		var bounds = new Bounds3D( new Vector3D( -10, -20, -30 ), new Vector3D( 30, 10, 20 ) );

		assertEquals( expected, getIntersectionBetweenRayAndBox( bounds, origin, direction ), message );
	}

	private static Stream<Arguments> rayBoxCases()
	{
		return Stream.of(
		// Ray from X- to X+
		Arguments.of( new Vector3D( -50, 0, 0 ), Vector3D.POSITIVE_X_AXIS, new Vector3D( -10, 0, 0 ), "Unexpected intersection." ),
		Arguments.of( new Vector3D( -50, -20, 0 ), Vector3D.POSITIVE_X_AXIS, new Vector3D( -10, -20, 0 ), "Unexpected intersection on box edge." ),
		Arguments.of( new Vector3D( -50, -30, 0 ), Vector3D.POSITIVE_X_AXIS, null, "Expected no intersection." ),
		// Ray from X+ to X-
		Arguments.of( new Vector3D( 50, 0, 0 ), Vector3D.NEGATIVE_X_AXIS, new Vector3D( 30, 0, 0 ), "Unexpected intersection." ),
		Arguments.of( new Vector3D( 50, -20, 0 ), Vector3D.NEGATIVE_X_AXIS, new Vector3D( 30, -20, 0 ), "Unexpected intersection on box edge." ),
		Arguments.of( new Vector3D( 50, -30, 0 ), Vector3D.NEGATIVE_X_AXIS, null, "Expected no intersection." ),
		// Ray from Y- to Y+
		Arguments.of( new Vector3D( -20, -50, 0 ), Vector3D.POSITIVE_Y_AXIS, null, "Expected no intersection." ),
		Arguments.of( new Vector3D( 0, -50, -40 ), Vector3D.POSITIVE_Y_AXIS, null, "Expected no intersection." ),
		Arguments.of( new Vector3D( -10, -50, 0 ), Vector3D.POSITIVE_Y_AXIS, new Vector3D( -10, -20, 0 ), "Unexpected intersection on box edge." ),
		Arguments.of( new Vector3D( 0, -50, -30 ), Vector3D.POSITIVE_Y_AXIS, new Vector3D( 0, -20, -30 ), "Unexpected intersection on box edge." ),
		Arguments.of( new Vector3D( 5, -50, 0 ), Vector3D.POSITIVE_Y_AXIS, new Vector3D( 5, -20, 0 ), "Unexpected intersection." ),
		Arguments.of( new Vector3D( 30, -50, 0 ), Vector3D.POSITIVE_Y_AXIS, new Vector3D( 30, -20, 0 ), "Unexpected intersection on box edge." ),
		Arguments.of( new Vector3D( 0, -50, 20 ), Vector3D.POSITIVE_Y_AXIS, new Vector3D( 0, -20, 20 ), "Unexpected intersection on box edge." ),
		Arguments.of( new Vector3D( 40, -50, 0 ), Vector3D.POSITIVE_Y_AXIS, null, "Expected no intersection." ),
		Arguments.of( new Vector3D( 0, -50, 30 ), Vector3D.POSITIVE_Y_AXIS, null, "Expected no intersection." ),
		// Ray from Z- to Z+
		Arguments.of( new Vector3D( -20, 0, -50 ), Vector3D.POSITIVE_Z_AXIS, null, "Expected no intersection." ),
		Arguments.of( new Vector3D( -10, 0, -50 ), Vector3D.POSITIVE_Z_AXIS, new Vector3D( -10, 0, -30 ), "Unexpected intersection on box edge." ),
		Arguments.of( new Vector3D( 5, 0, -50 ), Vector3D.POSITIVE_Z_AXIS, new Vector3D( 5, 0, -30 ), "Unexpected intersection." ),
		Arguments.of( new Vector3D( 30, 0, -50 ), Vector3D.POSITIVE_Z_AXIS, new Vector3D( 30, 0, -30 ), "Unexpected intersection on box edge." ),
		Arguments.of( new Vector3D( 40, 0, -50 ), Vector3D.POSITIVE_Z_AXIS, null, "Expected no intersection." ),
		// Ray not axis-aligned
		Arguments.of( new Vector3D( -20, 0, 0 ), Vector3D.normalize( 2, 1, 0.5 ), new Vector3D( -10, 5, 2.5 ), "Unexpected intersection." ),
		Arguments.of( new Vector3D( 0, -30, 0 ), Vector3D.normalize( 0.5, 2, 1 ), new Vector3D( 2.5, -20, 5 ), "Unexpected intersection." ),
		Arguments.of( new Vector3D( 0, 0, -40 ), Vector3D.normalize( 1, 0.5, 2 ), new Vector3D( 5, 2.5, -30 ), "Unexpected intersection." ) );
	}

	@ParameterizedTest
	@MethodSource( "planeNormalCases" )
	void testGetPlaneNormal( PlaneNormalCase testCase )
	{
		var expected = new Vector3D( testCase.normalX(), testCase.normalY(), testCase.normalZ() );
		Vector3D actual = getPlaneNormal( testCase.p1(), testCase.p2(), testCase.p3() );
		assertNotNull( actual, "Could not determine plane normal" );

		Vector3DTester.assertEquals( testCase.toString(), expected, actual, 0.0001 );
	}

	private static Stream<PlaneNormalCase> planeNormalCases()
	{
		/*
		 * Define tests to execute.
		 */
		var leftFrontBottom = new Vector3D( -1.0, -1.0, -1.0 );
		var leftFrontTop = new Vector3D( -1.0, -1.0, 1.0 );
		var leftRearBottom = new Vector3D( -1.0, 1.0, -1.0 );
		var leftRearTop = new Vector3D( -1.0, 1.0, 1.0 );
		var rightFrontBottom = new Vector3D( 1.0, -1.0, -1.0 );
		var rightFrontTop = new Vector3D( 1.0, -1.0, 1.0 );
		var rightRearBottom = new Vector3D( 1.0, 1.0, -1.0 );
		var rightRearTop = new Vector3D( 1.0, 1.0, 1.0 );

		double hr2 = Math.sqrt( 0.5 );

		return Stream.of(
		new PlaneNormalCase( leftRearBottom, leftRearTop, leftFrontTop, -1.0, 0.0, 0.0 ),
		new PlaneNormalCase( rightFrontBottom, rightFrontTop, rightRearTop, 1.0, 0.0, 0.0 ),
		new PlaneNormalCase( leftFrontBottom, leftFrontTop, rightFrontTop, 0.0, -1.0, 0.0 ),
		new PlaneNormalCase( rightRearBottom, rightRearTop, leftRearTop, 0.0, 1.0, 0.0 ),
		new PlaneNormalCase( leftRearBottom, leftFrontBottom, rightFrontBottom, 0.0, 0.0, -1.0 ),
		new PlaneNormalCase( leftFrontTop, leftRearTop, rightRearTop, 0.0, 0.0, 1.0 ),

		new PlaneNormalCase( leftRearBottom, leftRearTop, rightFrontTop, -hr2, -hr2, 0.0 ),
		new PlaneNormalCase( rightRearBottom, rightRearTop, leftFrontTop, -hr2, hr2, 0.0 ),
		new PlaneNormalCase( rightFrontBottom, rightFrontTop, leftRearTop, hr2, hr2, 0.0 ),
		new PlaneNormalCase( leftFrontBottom, leftFrontTop, rightRearTop, hr2, -hr2, 0.0 ),

		new PlaneNormalCase( rightRearBottom, leftRearTop, leftFrontTop, -hr2, 0.0, -hr2 ),
		new PlaneNormalCase( leftRearBottom, rightRearTop, rightFrontTop, -hr2, 0.0, hr2 ),
		new PlaneNormalCase( rightFrontBottom, leftFrontTop, leftRearTop, hr2, 0.0, hr2 ),
		new PlaneNormalCase( leftFrontBottom, rightFrontTop, rightRearTop, hr2, 0.0, -hr2 ),

		new PlaneNormalCase( leftRearBottom, leftFrontTop, rightFrontTop, 0.0, -hr2, -hr2 ),
		new PlaneNormalCase( leftFrontBottom, leftRearTop, rightRearTop, 0.0, -hr2, hr2 ),
		new PlaneNormalCase( leftFrontTop, leftRearBottom, rightRearBottom, 0.0, hr2, hr2 ),
		new PlaneNormalCase( leftRearTop, leftFrontBottom, rightFrontBottom, 0.0, hr2, -hr2 ) );
	}

	/**
	 * Test the {@link GeometryTools#isPointInsidePolygon} method.
	 */
	@ParameterizedTest
	@MethodSource( "pointInPolygonCases" )
	void testIsPointInsidePolygon( PointInPolygonCase testCase )
	{
		assertEquals( testCase.expected(), isPointInsidePolygon( testCase.polygon(), testCase.x(), testCase.y(), testCase.z() ) );
	}

	private static Stream<PointInPolygonCase> pointInPolygonCases()
	{
		/*
		 * Define tests to execute.
		 *
		 *             Polygon 1              Polygon 2
		 *
		 * 30  --     1---------2       10   3---------2
		 *           /          |            |         |
		 * 20  --   0           3            |         |
		 *          |           |            |         |
		 * 10  --   7           4            |         |
		 *           \          |            |         |
		 *  0  --     6---------5      -10   0---------1
		 *  ^
		 *  Y       | |         |            |         |
		 *
		 *       X> 0 10       30          -10        10
		 *
		 *                 Z = 5                Z = 5
		 */
		Polygon3D polygon1 = new Polygon3D()
		{
			private final Vector3D[] vertices =
			{
			/* 0 */ new Vector3D( 0.0, 20.0, 5.0 ),
			/* 1 */ new Vector3D( 10.0, 30.0, 5.0 ),
			/* 2 */ new Vector3D( 30.0, 30.0, 5.0 ),
			/* 3 */ new Vector3D( 30.0, 20.0, 5.0 ),
			/* 4 */ new Vector3D( 30.0, 10.0, 5.0 ),
			/* 5 */ new Vector3D( 30.0, 0.0, 5.0 ),
			/* 6 */ new Vector3D( 10.0, 0.0, 5.0 ),
			/* 7 */ new Vector3D( 0.0, 10.0, 5.0 ),
			};

			private final Vector3D normal;

			{
				Vector3D y = vertices[ 0 ].minus( vertices[ 1 ] );
				Vector3D x = vertices[ 2 ].minus( vertices[ 1 ] );
				Vector3D cross = Vector3D.cross( x, y );

				normal = cross.normalize();
			}

			@Override
			public int getVertexCount()
			{
				return vertices.length;
			}

			@Override
			public double getX( int index )
			{
				return vertices[ index ].x;
			}

			@Override
			public double getY( int index )
			{
				return vertices[ index ].y;
			}

			@Override
			public double getZ( int index )
			{
				return vertices[ index ].z;
			}

			@Override
			public double getDistance()
			{
				return Vector3D.dot( normal, vertices[ 0 ] );
			}

			@Override
			public Vector3D getNormal()
			{
				return normal;
			}

			@Override
			public boolean isTwoSided()
			{
				return false;
			}
		};

		Polygon3D polygon2 = new Polygon3D()
		{
			private final Vector3D[] vertices =
			{
			/* 0 */ new Vector3D( -10.0, -10.0, 5.0 ),
			/* 1 */ new Vector3D( 10.0, -10.0, 5.0 ),
			/* 2 */ new Vector3D( 10.0, 10.0, 5.0 ),
			/* 3 */ new Vector3D( -10.0, 10.0, 5.0 ),
			};

			private final Vector3D normal = new Vector3D( 0.0, 0.0, -1.0 );

			@Override
			public int getVertexCount()
			{
				return vertices.length;
			}

			@Override
			public double getX( int index )
			{
				return vertices[ index ].x;
			}

			@Override
			public double getY( int index )
			{
				return vertices[ index ].y;
			}

			@Override
			public double getZ( int index )
			{
				return vertices[ index ].z;
			}

			@Override
			public double getDistance()
			{
				return Vector3D.dot( normal, vertices[ 0 ] );
			}

			@Override
			public Vector3D getNormal()
			{
				return normal;
			}

			@Override
			public boolean isTwoSided()
			{
				return false;
			}
		};

		return Stream.of(
		/* center */

		new PointInPolygonCase( polygon1, 20.0, 15.0, 0.0, false ),
		new PointInPolygonCase( polygon1, 20.0, 15.0, 5.0, true ),
		new PointInPolygonCase( polygon1, 20.0, 15.0, 10.0, false ),

		new PointInPolygonCase( polygon2, 0.0, 0.0, 0.0, false ),
		new PointInPolygonCase( polygon2, 0.0, 0.0, 5.0, true ),
		new PointInPolygonCase( polygon2, 0.0, 0.0, 10.0, false ),

		/* outside */

		new PointInPolygonCase( polygon1, 0.0, 0.0, 0.0, false ),
		new PointInPolygonCase( polygon1, 0.0, 0.0, 5.0, false ),
		new PointInPolygonCase( polygon1, 2.5, 2.5, 5.0, false ),
		new PointInPolygonCase( polygon1, 0.0, 40.0, 5.0, false ),
		new PointInPolygonCase( polygon1, 40.0, 20.0, 5.0, false ),

		new PointInPolygonCase( polygon2, -10.1, 0.0, 5.0, false ),
		new PointInPolygonCase( polygon2, -10.1, 10.0, 5.0, false ),
		new PointInPolygonCase( polygon2, -10.1, 10.1, 5.0, false ),
		new PointInPolygonCase( polygon2, -10.0, 10.1, 5.0, false ),
		new PointInPolygonCase( polygon2, 0.0, 10.1, 5.0, false ),
		new PointInPolygonCase( polygon2, 10.0, 10.1, 5.0, false ),
		new PointInPolygonCase( polygon2, 10.1, 10.1, 5.0, false ),
		new PointInPolygonCase( polygon2, 10.1, 0.0, 5.0, false ),
		new PointInPolygonCase( polygon2, 10.1, -10.0, 5.0, false ),
		new PointInPolygonCase( polygon2, 10.1, -10.1, 5.0, false ),
		new PointInPolygonCase( polygon2, 10.0, -10.1, 5.0, false ),
		new PointInPolygonCase( polygon2, 0.0, -10.1, 5.0, false ),
		new PointInPolygonCase( polygon2, -10.0, -10.1, 5.0, false ),
		new PointInPolygonCase( polygon2, -10.1, -10.1, 5.0, false ),
		new PointInPolygonCase( polygon2, -10.1, -10.0, 5.0, false ),

		/* on vertices */

		new PointInPolygonCase( polygon1, polygon1.getX( 0 ), polygon1.getY( 0 ), polygon1.getZ( 0 ), true ),
		new PointInPolygonCase( polygon1, polygon1.getX( 1 ), polygon1.getY( 1 ), polygon1.getZ( 1 ), true ),
		new PointInPolygonCase( polygon1, polygon1.getX( 2 ), polygon1.getY( 2 ), polygon1.getZ( 2 ), true ),
		new PointInPolygonCase( polygon1, polygon1.getX( 3 ), polygon1.getY( 3 ), polygon1.getZ( 3 ), true ),
		new PointInPolygonCase( polygon1, polygon1.getX( 4 ), polygon1.getY( 4 ), polygon1.getZ( 4 ), true ),
		new PointInPolygonCase( polygon1, polygon1.getX( 5 ), polygon1.getY( 5 ), polygon1.getZ( 5 ), true ),
		new PointInPolygonCase( polygon1, polygon1.getX( 6 ), polygon1.getY( 6 ), polygon1.getZ( 6 ), true ),
		new PointInPolygonCase( polygon1, polygon1.getX( 7 ), polygon1.getY( 7 ), polygon1.getZ( 7 ), true ),
		new PointInPolygonCase( polygon2, polygon2.getX( 0 ), polygon2.getY( 0 ), polygon2.getZ( 0 ), true ),
		new PointInPolygonCase( polygon2, polygon2.getX( 1 ), polygon2.getY( 1 ), polygon2.getZ( 1 ), true ),
		new PointInPolygonCase( polygon2, polygon2.getX( 2 ), polygon2.getY( 2 ), polygon2.getZ( 2 ), true ),
		new PointInPolygonCase( polygon2, polygon2.getX( 3 ), polygon2.getY( 3 ), polygon2.getZ( 3 ), true ),

		/* on edges */

		new PointInPolygonCase( polygon1, 0.5 * ( polygon1.getX( 0 ) + polygon1.getX( 1 ) ), 0.5 * ( polygon1.getY( 0 ) + polygon1.getY( 1 ) ), 0.5 * ( polygon1.getZ( 0 ) + polygon1.getZ( 1 ) ), true ),
		new PointInPolygonCase( polygon1, 0.5 * ( polygon1.getX( 1 ) + polygon1.getX( 2 ) ), 0.5 * ( polygon1.getY( 1 ) + polygon1.getY( 2 ) ), 0.5 * ( polygon1.getZ( 1 ) + polygon1.getZ( 2 ) ), true ),
		new PointInPolygonCase( polygon1, 0.5 * ( polygon1.getX( 2 ) + polygon1.getX( 3 ) ), 0.5 * ( polygon1.getY( 2 ) + polygon1.getY( 3 ) ), 0.5 * ( polygon1.getZ( 2 ) + polygon1.getZ( 3 ) ), true ),
		new PointInPolygonCase( polygon1, 0.5 * ( polygon1.getX( 3 ) + polygon1.getX( 4 ) ), 0.5 * ( polygon1.getY( 3 ) + polygon1.getY( 4 ) ), 0.5 * ( polygon1.getZ( 3 ) + polygon1.getZ( 4 ) ), true ),
		new PointInPolygonCase( polygon1, 0.5 * ( polygon1.getX( 4 ) + polygon1.getX( 5 ) ), 0.5 * ( polygon1.getY( 4 ) + polygon1.getY( 5 ) ), 0.5 * ( polygon1.getZ( 4 ) + polygon1.getZ( 5 ) ), true ),
		new PointInPolygonCase( polygon1, 0.5 * ( polygon1.getX( 5 ) + polygon1.getX( 6 ) ), 0.5 * ( polygon1.getY( 5 ) + polygon1.getY( 6 ) ), 0.5 * ( polygon1.getZ( 5 ) + polygon1.getZ( 6 ) ), true ),
		new PointInPolygonCase( polygon1, 0.5 * ( polygon1.getX( 6 ) + polygon1.getX( 7 ) ), 0.5 * ( polygon1.getY( 6 ) + polygon1.getY( 7 ) ), 0.5 * ( polygon1.getZ( 6 ) + polygon1.getZ( 7 ) ), true ),
		new PointInPolygonCase( polygon1, 0.5 * ( polygon1.getX( 7 ) + polygon1.getX( 0 ) ), 0.5 * ( polygon1.getY( 7 ) + polygon1.getY( 0 ) ), 0.5 * ( polygon1.getZ( 7 ) + polygon1.getZ( 0 ) ), true ),
		new PointInPolygonCase( polygon2, 0.5 * ( polygon2.getX( 0 ) + polygon2.getX( 1 ) ), 0.5 * ( polygon2.getY( 0 ) + polygon2.getY( 1 ) ), 0.5 * ( polygon2.getZ( 0 ) + polygon2.getZ( 1 ) ), true ),
		new PointInPolygonCase( polygon2, 0.5 * ( polygon2.getX( 1 ) + polygon2.getX( 2 ) ), 0.5 * ( polygon2.getY( 1 ) + polygon2.getY( 2 ) ), 0.5 * ( polygon2.getZ( 1 ) + polygon2.getZ( 2 ) ), true ),
		new PointInPolygonCase( polygon2, 0.5 * ( polygon2.getX( 2 ) + polygon2.getX( 3 ) ), 0.5 * ( polygon2.getY( 2 ) + polygon2.getY( 3 ) ), 0.5 * ( polygon2.getZ( 2 ) + polygon2.getZ( 3 ) ), true ),
		new PointInPolygonCase( polygon2, 0.5 * ( polygon2.getX( 3 ) + polygon2.getX( 0 ) ), 0.5 * ( polygon2.getY( 3 ) + polygon2.getY( 0 ) ), 0.5 * ( polygon2.getZ( 3 ) + polygon2.getZ( 0 ) ), true ) );
	}

	/**
	 * Unit test for {@link GeometryTools#testSphereCylinderIntersection}.
	 */
	@ParameterizedTest
	@MethodSource( "sphereCylinderCases" )
	void testIntersectSphereCylinder( double centerX, double centerY, double centerZ, double sphereRadius, double cylinderHeight, double cylinderRadius, boolean expected )
	{
		assertEquals( expected, testSphereCylinderIntersection( centerX, centerY, centerZ, sphereRadius, cylinderHeight, cylinderRadius ), "Unexpected result." );
	}

	private static Stream<Arguments> sphereCylinderCases()
	{
		return Stream.of(
		// Obvious intersections and misses.
		Arguments.of( 1.0, 1.0, 1.0, 1.0, 2.0, 1.0, true ),
		Arguments.of( 2.0, 1.0, 1.0, 1.0, 2.0, 1.0, false ),
		Arguments.of( 1.0, 2.0, 1.0, 1.0, 2.0, 1.0, false ),
		Arguments.of( 1.0, 1.0, -0.5, 1.0, 2.0, 1.0, true ),

		// Sphere center below cylinder. (extreme cases)
		Arguments.of( 1.0, 1.0, -Math.sqrt( 2.0 * Math.sqrt( 2.0 ) - 2.0 ), 1.0, 2.0, 1.0, true ),
		Arguments.of( 1.0, 1.0, -Math.sqrt( 2.0 * Math.sqrt( 2.0 ) - 2.0 ) - 0.001, 1.0, 2.0, 1.0, false ),

		// Sphere center above cylinder. (extreme cases)
		Arguments.of( 1.0, 1.0, 2.0 + Math.sqrt( 2.0 * Math.sqrt( 2.0 ) - 2.0 ), 1.0, 2.0, 1.0, true ),
		Arguments.of( 1.0, 1.0, 2.0 + Math.sqrt( 2.0 * Math.sqrt( 2.0 ) - 2.0 ) + 0.001, 1.0, 2.0, 1.0, false ),

		// Sphere center on cylinder center line.
		Arguments.of( 0.0, 0.0, -1.001, 1.0, 1.0, 1.0, false ),
		Arguments.of( 0.0, 0.0, -1.0, 1.0, 1.0, 1.0, true ),
		Arguments.of( 0.0, 0.0, 0.0, 1.0, 1.0, 1.0, true ),
		Arguments.of( 0.0, 0.0, 1.0, 1.0, 1.0, 1.0, true ),
		Arguments.of( 0.0, 0.0, 2.0, 1.0, 1.0, 1.0, true ),
		Arguments.of( 0.0, 0.0, 2.001, 1.0, 1.0, 1.0, false ) );
	}

	/**
	 * Unit test for {@link GeometryTools#testCylinderContainsPoint}.
	 */
	@ParameterizedTest( name = "x={0}, z={1}" )
	@MethodSource( "cylinderPoints" )
	void testCylinderContainsPoint( double x, double z )
	{
		double height = CYLINDER_HEIGHT;
		double radius = CYLINDER_RADIUS;

		boolean zInRange = ( z >= 0 ) && ( z <= height );
		boolean xInRange = ( x >= -radius ) && ( x <= radius );
		double diagonal = Math.sqrt( 0.5 ) * x;

		assertEquals( zInRange, GeometryTools.testCylinderContainsPoint( 0.0, 0.0, z, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( x, 0.0, z, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( diagonal, diagonal, z, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( 0.0, x, z, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( -diagonal, diagonal, z, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( -x, 0.0, z, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( -diagonal, -diagonal, z, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( 0.0, -x, z, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( diagonal, -diagonal, z, height, radius ), "Unexpected result" );

		// Z+
		assertEquals( zInRange, GeometryTools.testCylinderContainsPoint( 0.0, 0.0, z, 0.0, 0.0, 1.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( x, 0.0, z, 0.0, 0.0, 1.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( diagonal, diagonal, z, 0.0, 0.0, 1.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( 0.0, x, z, 0.0, 0.0, 1.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( -diagonal, diagonal, z, 0.0, 0.0, 1.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( -x, 0.0, z, 0.0, 0.0, 1.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( -diagonal, -diagonal, z, 0.0, 0.0, 1.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( 0.0, -x, z, 0.0, 0.0, 1.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( diagonal, -diagonal, z, 0.0, 0.0, 1.0, height, radius ), "Unexpected result" );

		// Z-
		assertEquals( zInRange, GeometryTools.testCylinderContainsPoint( 0.0, 0.0, -z, 0.0, 0.0, -1.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( x, 0.0, -z, 0.0, 0.0, -1.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( diagonal, diagonal, -z, 0.0, 0.0, -1.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( 0.0, x, -z, 0.0, 0.0, -1.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( -diagonal, diagonal, -z, 0.0, 0.0, -1.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( -x, 0.0, -z, 0.0, 0.0, -1.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( -diagonal, -diagonal, -z, 0.0, 0.0, -1.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( 0.0, -x, -z, 0.0, 0.0, -1.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( diagonal, -diagonal, -z, 0.0, 0.0, -1.0, height, radius ), "Unexpected result" );

		// X+
		assertEquals( zInRange, GeometryTools.testCylinderContainsPoint( z, 0.0, 0.0, 1.0, 0.0, 0.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( z, x, 0.0, 1.0, 0.0, 0.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( z, diagonal, diagonal, 1.0, 0.0, 0.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( z, 0.0, x, 1.0, 0.0, 0.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( z, -diagonal, diagonal, 1.0, 0.0, 0.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( z, -x, 0.0, 1.0, 0.0, 0.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( z, -diagonal, -diagonal, 1.0, 0.0, 0.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( z, 0.0, -x, 1.0, 0.0, 0.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( z, diagonal, -diagonal, 1.0, 0.0, 0.0, height, radius ), "Unexpected result" );

		// Y-
		assertEquals( zInRange, GeometryTools.testCylinderContainsPoint( 0.0, -z, 0.0, 0.0, -1.0, 0.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( x, -z, 0.0, 0.0, -1.0, 0.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( diagonal, -z, diagonal, 0.0, -1.0, 0.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( 0.0, -z, x, 0.0, -1.0, 0.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( -diagonal, -z, diagonal, 0.0, -1.0, 0.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( -x, -z, 0.0, 0.0, -1.0, 0.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( -diagonal, -z, -diagonal, 0.0, -1.0, 0.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( 0.0, -z, -x, 0.0, -1.0, 0.0, height, radius ), "Unexpected result" );
		assertEquals( zInRange && xInRange, GeometryTools.testCylinderContainsPoint( diagonal, -z, -diagonal, 0.0, -1.0, 0.0, height, radius ), "Unexpected result" );
	}

	private static Stream<Arguments> cylinderPoints()
	{
		double height = CYLINDER_HEIGHT;
		double radius = CYLINDER_RADIUS;

		return Stream.of( 0.0, 0.5 * height, height, -10.0, height + 10.0 ).flatMap( z ->
			Stream.of( 0.0, 0.5 * radius, radius, radius + 5.0 ).map( x -> Arguments.of( x, z ) ) );
	}

	/**
	 * Test {@link GeometryTools#getTriangleArea(Vector2D, Vector2D, Vector2D)}.
	 */
	@ParameterizedTest
	@MethodSource( "triangleAreas" )
	void testGetTriangleArea( Vector2D p1, Vector2D p2, Vector2D p3, double expected )
	{
		assertEquals( expected, getTriangleArea( p1, p2, p3 ), 0.001 );
	}

	private static Stream<Arguments> triangleAreas()
	{
		return Stream.of(
		Arguments.of( Vector2D.ZERO, new Vector2D( 10.0, 0.0 ), new Vector2D( 10.0, 10.0 ), 50.000 ),
		Arguments.of( Vector2D.ZERO, new Vector2D( 10.0, 0.0 ), new Vector2D( 20.0, 10.0 ), 49.999 ),
		Arguments.of( Vector2D.ZERO, new Vector2D( 10.0, 0.0 ), new Vector2D( 5.0, 10.0 ), 50.000 ),
		Arguments.of( Vector2D.ZERO, Vector2D.ZERO, new Vector2D( 0.0, 10.0 ), 0.000 ) );
	}
}
