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
package ab.j3d;

import org.jspecify.annotations.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.stream.*;
import static org.junit.jupiter.api.Assertions.*;
import ab.j3d.junit.*;

/**
 * This tests the {@link Matrix3D} class.
 *
 * @author Peter S. Heijnen
 */
@SuppressWarnings( { "JavaDoc", "FieldNamingConvention" } )
class TestMatrix3D
{
	private record FromToCase( Vector3D from, Vector3D to, Matrix3D expected )
	{
	}

	private record RotationCase( Vector3D pivot, Vector3D direction, double thetaRad, Matrix3D expected )
	{
	}

	/**
	 * Test {@link Matrix3D#equals} method.
	 *
	 * RELATED BUGS (SOLVED): <ul> <li> <b>BUG:</b><br /> OBJ files contain bad
	 * geometric data. <br /> <b>Symptom:</b><br /> The geometry for a 2nd
	 * scenario contains negative Y coordinates. This seems to occur with almost
	 * every panel. <br /> <b>Analysis:</b><br /> Matrix3D.equals() method did
	 * not compare the translation correctly (comparing this.xo to
	 * other.xo/yo/zo instead of this.xo/yo/zo). Incredible how this bug has
	 * never been spotted before. <br /> <b>Fix:</b><br /> Fixed xo/yo/zo test
	 * in Matrix3D.equals() method. </li> </ul>
	 */
	@Test
	void testEquals_identity()
	{
		/*
		 * INIT must be identity matrix
		 */
		assertEquals( Matrix3D.IDENTITY, new Matrix3D( 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0 ), "Matrix3D.equals() identity failed" );
	}

	/**
	 * Tests that each component is correctly tested by equals().
	 */
	@ParameterizedTest
	@MethodSource( "singleComponentDifferences" )
	void testEquals_component( String component, Matrix3D matrix )
	{
		assertTrue( !Matrix3D.IDENTITY.equals( matrix ) && !matrix.equals( Matrix3D.IDENTITY ), "Matrix3D.equals() did not correctly test '" + component + '\'' );
	}

	private static Stream<Arguments> singleComponentDifferences()
	{
		return Stream.of(
		Arguments.of( "xx", new Matrix3D( 9.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0 ) ),
		Arguments.of( "xy", new Matrix3D( 1.0, 9.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0 ) ),
		Arguments.of( "xz", new Matrix3D( 1.0, 0.0, 9.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0 ) ),
		Arguments.of( "xo", new Matrix3D( 1.0, 0.0, 0.0, 9.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0 ) ),
		Arguments.of( "yx", new Matrix3D( 1.0, 0.0, 0.0, 0.0, 9.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0 ) ),
		Arguments.of( "yy", new Matrix3D( 1.0, 0.0, 0.0, 0.0, 0.0, 9.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0 ) ),
		Arguments.of( "yz", new Matrix3D( 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 9.0, 0.0, 0.0, 0.0, 1.0, 0.0 ) ),
		Arguments.of( "yo", new Matrix3D( 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 9.0, 0.0, 0.0, 1.0, 0.0 ) ),
		Arguments.of( "zx", new Matrix3D( 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 9.0, 0.0, 1.0, 0.0 ) ),
		Arguments.of( "zy", new Matrix3D( 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 9.0, 1.0, 0.0 ) ),
		Arguments.of( "zz", new Matrix3D( 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 9.0, 0.0 ) ),
		Arguments.of( "zo", new Matrix3D( 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 9.0 ) ) );
	}

	/**
	 * Test that {@link Matrix3D#getFromToTransform} rejects invalid arguments.
	 */
	@ParameterizedTest
	@MethodSource( "invalidFromToArguments" )
	void testGetFromToTransform_invalidArguments( @Nullable Vector3D from, @Nullable Vector3D to, Class<? extends Exception> expectedException )
	{
		assertThrowsExactly( expectedException, () -> Matrix3D.getFromToTransform( from, to, Vector3D.POSITIVE_Z_AXIS, Vector3D.POSITIVE_Y_AXIS ) );
	}

	private static Stream<Arguments> invalidFromToArguments()
	{
		return Stream.of(
		Arguments.of( null, null, NullPointerException.class ),
		Arguments.of( null, Vector3D.ZERO, NullPointerException.class ),
		Arguments.of( Vector3D.ZERO, null, NullPointerException.class ),
		Arguments.of( Vector3D.ZERO, Vector3D.ZERO, IllegalArgumentException.class ) );
	}

	/**
	 * Test the {@link Matrix3D#getFromToTransform} method.
	 */
	@ParameterizedTest
	@MethodSource( "fromToCases" )
	void testGetFromToTransform( FromToCase testCase )
	{
		Matrix3D actual = Matrix3D.getFromToTransform( testCase.from(), testCase.to(), Vector3D.POSITIVE_Z_AXIS, Vector3D.POSITIVE_Y_AXIS );
		Matrix3D expected = testCase.expected();

		assertTrue( expected.almostEquals( actual ), "Expected:" + expected/*.toFriendlyString()*/ + "\nActual:" + actual/*.toFriendlyString()*/ );
	}

	private static Stream<FromToCase> fromToCases()
	{
		/*
		 * Define tests for orthogonal views.
		 */
		var leftView = new Matrix3D(
		0.0, -1.0, 0.0, 0.0,
		0.0, 0.0, 1.0, 0.0,
		-1.0, 0.0, 0.0, 0.0 );

		var rightView = new Matrix3D(
		0.0, 1.0, 0.0, 0.0,
		0.0, 0.0, 1.0, 0.0,
		1.0, 0.0, 0.0, 0.0 );

		var frontView = new Matrix3D(
		1.0, 0.0, 0.0, 0.0,
		0.0, 0.0, 1.0, 0.0,
		0.0, -1.0, 0.0, 0.0 );

		var rearView = new Matrix3D(
		-1.0, 0.0, 0.0, 0.0,
		0.0, 0.0, 1.0, 0.0,
		0.0, 1.0, 0.0, 0.0 );

		var bottomView = new Matrix3D(
		-1.0, 0.0, 0.0, 0.0,
		0.0, 1.0, 0.0, 0.0,
		0.0, 0.0, -1.0, 0.0 );

		var topView = new Matrix3D(
		1.0, 0.0, 0.0, 0.0,
		0.0, 1.0, 0.0, 0.0,
		0.0, 0.0, 1.0, 0.0 );

		double deg45 = Math.PI / 4.0;
		double deg90 = Math.PI / 2.0;
		double deg135 = deg90 + deg45;
		double sqrt2 = Math.sqrt( 2.0 );
		double sqrt3 = Math.sqrt( 3.0 );

		double deg125_2 = deg90 + Math.atan( 1.0 / sqrt2 );

		return Stream.of(
		/* Orthogonal views. */
		new FromToCase( Vector3D.ZERO, Vector3D.POSITIVE_X_AXIS, leftView ),
		new FromToCase( Vector3D.ZERO, Vector3D.NEGATIVE_X_AXIS, rightView ),
		new FromToCase( Vector3D.ZERO, Vector3D.POSITIVE_Y_AXIS, frontView ),
		new FromToCase( Vector3D.ZERO, Vector3D.NEGATIVE_Y_AXIS, rearView ),
		new FromToCase( Vector3D.ZERO, Vector3D.POSITIVE_Z_AXIS, bottomView ),
		new FromToCase( Vector3D.ZERO, Vector3D.NEGATIVE_Z_AXIS, topView ),

		new FromToCase( Vector3D.NEGATIVE_X_AXIS, Vector3D.ZERO, leftView.plus( 0.0, 0.0, -1.0 ) ),
		new FromToCase( Vector3D.POSITIVE_X_AXIS, Vector3D.ZERO, rightView.plus( 0.0, 0.0, -1.0 ) ),
		new FromToCase( Vector3D.NEGATIVE_Y_AXIS, Vector3D.ZERO, frontView.plus( 0.0, 0.0, -1.0 ) ),
		new FromToCase( Vector3D.POSITIVE_Y_AXIS, Vector3D.ZERO, rearView.plus( 0.0, 0.0, -1.0 ) ),
		new FromToCase( Vector3D.NEGATIVE_Z_AXIS, Vector3D.ZERO, bottomView.plus( 0.0, 0.0, -1.0 ) ),
		new FromToCase( Vector3D.POSITIVE_Z_AXIS, Vector3D.ZERO, topView.plus( 0.0, 0.0, -1.0 ) ),

		/* Diagonal views. */
		new FromToCase( new Vector3D( 0.0, -1.0, -1.0 ), Vector3D.ZERO, Matrix3D.IDENTITY.rotateX( -deg135 ).plus( 0.0, 0.0, -sqrt2 ) ),
		new FromToCase( new Vector3D( -1.0, 0.0, 1.0 ), Vector3D.ZERO, Matrix3D.IDENTITY.rotateY( deg45 ).rotateZ( deg90 ).plus( 0.0, 0.0, -sqrt2 ) ),
		new FromToCase( new Vector3D( 1.0, 0.0, 1.0 ), Vector3D.ZERO, Matrix3D.IDENTITY.rotateY( -deg45 ).rotateZ( -deg90 ).plus( 0.0, 0.0, -sqrt2 ) ),
		new FromToCase( Vector3D.POSITIVE_X_AXIS, Vector3D.ZERO, Matrix3D.IDENTITY.rotateZ( -deg90 ).rotateX( -deg90 ).plus( 0.0, 0.0, -1.0 ) ),
		new FromToCase( new Vector3D( -1.0, -1.0, -1.0 ), Vector3D.ZERO, Matrix3D.IDENTITY.rotateZ( deg45 ).rotateX( -deg125_2 ).plus( 0.0, 0.0, -sqrt3 ) ) );
	}

	/**
	 * Test the {@link Matrix3D#getRotationTransform} method.
	 */
	@ParameterizedTest
	@MethodSource( "rotationCases" )
	void testGetRotationTransform( RotationCase testCase )
	{
		Matrix3D actual = Matrix3D.getRotationTransform( testCase.pivot(), testCase.direction(), testCase.thetaRad() );
		Matrix3D expected = testCase.expected();

		assertEquals( expected, actual, "Expected:" + expected.toFriendlyString() + "\nActual:" + actual.toFriendlyString() + '\n' );
	}

	private static Stream<RotationCase> rotationCases()
	{
		return Stream.of(
		new RotationCase( Vector3D.ZERO, Vector3D.POSITIVE_X_AXIS, 0.0, Matrix3D.IDENTITY ),
		new RotationCase( Vector3D.ZERO, Vector3D.POSITIVE_X_AXIS, 1.0, Matrix3D.IDENTITY.rotateX( 1.0 ) ),
		new RotationCase( Vector3D.ZERO, Vector3D.POSITIVE_Y_AXIS, 0.0, Matrix3D.IDENTITY ),
		new RotationCase( Vector3D.ZERO, Vector3D.POSITIVE_Y_AXIS, 1.0, Matrix3D.IDENTITY.rotateY( 1.0 ) ),
		new RotationCase( Vector3D.ZERO, Vector3D.POSITIVE_Z_AXIS, 0.0, Matrix3D.IDENTITY ),
		new RotationCase( Vector3D.ZERO, Vector3D.POSITIVE_Z_AXIS, 1.0, Matrix3D.IDENTITY.rotateZ( 1.0 ) ) );
	}

	@ParameterizedTest
	@MethodSource( "rotationAngles" )
	void testRotateX( double angle )
	{
		/*
		 * Test matrix contents for simple rotations.
		 */
		double rad = Math.toRadians( angle );
		double cos = Math.cos( rad );
		double sin = Math.sin( rad );

		Matrix3D matrix = Matrix3D.IDENTITY.rotateX( rad );

		String where = "Rotate X over " + angle + " degrees";

		assertEquals( 1.0, matrix.xx, 0.0, where + " - xx" );
		assertEquals( 0.0, matrix.xy, 0.0, where + " - xy" );
		assertEquals( 0.0, matrix.xz, 0.0, where + " - xz" );
		assertEquals( 0.0, matrix.xo, 0.0, where + " - xo" );
		assertEquals( 0.0, matrix.yx, 0.0, where + " - yx" );
		assertEquals( cos, matrix.yy, 0.0, where + " - yy" );
		assertEquals( -sin, matrix.yz, 0.0, where + " - yz" );
		assertEquals( 0.0, matrix.yo, 0.0, where + " - yo" );
		assertEquals( 0.0, matrix.zx, 0.0, where + " - zx" );
		assertEquals( sin, matrix.zy, 0.0, where + " - zy" );
		assertEquals( cos, matrix.zz, 0.0, where + " - zz" );
		assertEquals( 0.0, matrix.zo, 0.0, where + " - zo" );
	}

	private static DoubleStream rotationAngles()
	{
		return DoubleStream.iterate( 0.0, angle -> angle < 360.0, angle -> angle + 15.0 );
	}

	@ParameterizedTest
	@CsvSource( {
		"90.0, 1.0, 0.0, 0.0, 1.0, 0.0, 0.0",
		"90.0, 0.0, 1.0, 0.0, 0.0, 0.0, 1.0",
		"90.0, 0.0, 0.0, 1.0, 0.0, -1.0, 0.0" } )
	void testRotateX_vector( double deg, double x, double y, double z, double expectedX, double expectedY, double expectedZ )
	{
		var vector = new Vector3D( x, y, z );
		var expected = new Vector3D( expectedX, expectedY, expectedZ );

		Matrix3D matrix = Matrix3D.IDENTITY.rotateX( Math.toRadians( deg ) );
		Vector3D actual = matrix.transform( vector );

		if ( !expected.almostEquals( actual ) )
		{
			fail( "Rotate vector " + vector.toFriendlyString() + ' ' + deg + " degrees over X-axis failed -"
			      + " expected:" + expected.toFriendlyString()
			      + " but was:" + actual.toFriendlyString() );
		}
	}

	@ParameterizedTest
	@MethodSource( "rotationAngles" )
	void testRotateY( double angle )
	{
		/*
		 * Test matrix contents for simple rotations.
		 */
		double rad = Math.toRadians( angle );
		double cos = Math.cos( rad );
		double sin = Math.sin( rad );

		Matrix3D matrix = Matrix3D.IDENTITY.rotateY( rad );

		String where = "Rotate Y over " + angle + " degrees";

		assertEquals( cos, matrix.xx, 0.0, where + " - xx" );
		assertEquals( 0.0, matrix.xy, 0.0, where + " - xy" );
		assertEquals( sin, matrix.xz, 0.0, where + " - xz" );
		assertEquals( 0.0, matrix.xo, 0.0, where + " - xo" );
		assertEquals( 0.0, matrix.yx, 0.0, where + " - yx" );
		assertEquals( 1.0, matrix.yy, 0.0, where + " - yy" );
		assertEquals( 0.0, matrix.yz, 0.0, where + " - yz" );
		assertEquals( 0.0, matrix.yo, 0.0, where + " - yo" );
		assertEquals( -sin, matrix.zx, 0.0, where + " - zx" );
		assertEquals( 0.0, matrix.zy, 0.0, where + " - zy" );
		assertEquals( cos, matrix.zz, 0.0, where + " - zz" );
		assertEquals( 0.0, matrix.zo, 0.0, where + " - zo" );
	}

	@ParameterizedTest
	@CsvSource( {
		"90.0, 1.0, 0.0, 0.0, 0.0, 0.0, -1.0",
		"90.0, 0.0, 1.0, 0.0, 0.0, 1.0, 0.0",
		"90.0, 0.0, 0.0, 1.0, 1.0, 0.0, 0.0" } )
	void testRotateY_vector( double deg, double x, double y, double z, double expectedX, double expectedY, double expectedZ )
	{
		var vector = new Vector3D( x, y, z );
		var expected = new Vector3D( expectedX, expectedY, expectedZ );

		Matrix3D matrix = Matrix3D.IDENTITY.rotateY( Math.toRadians( deg ) );
		Vector3D actual = matrix.transform( vector );

		if ( !expected.almostEquals( actual ) )
		{
			fail( "Rotate vector " + vector.toFriendlyString() + ' ' + deg + " degrees over Y-axis failed -"
			      + " expected:" + expected.toFriendlyString()
			      + " but was:" + actual.toFriendlyString() );
		}
	}

	@ParameterizedTest
	@MethodSource( "rotationAngles" )
	void testRotateZ( double angle )
	{
		/*
		 * Test matrix contents for simple rotations.
		 */
		double rad = Math.toRadians( angle );
		double cos = Math.cos( rad );
		double sin = Math.sin( rad );

		Matrix3D matrix = Matrix3D.IDENTITY.rotateZ( rad );

		String where = "Rotate Z over " + angle + " degrees";

		assertEquals( cos, matrix.xx, 0.0, where + " - xx" );
		assertEquals( -sin, matrix.xy, 0.0, where + " - xy" );
		assertEquals( 0.0, matrix.xz, 0.0, where + " - xz" );
		assertEquals( 0.0, matrix.xo, 0.0, where + " - xo" );
		assertEquals( sin, matrix.yx, 0.0, where + " - yx" );
		assertEquals( cos, matrix.yy, 0.0, where + " - yy" );
		assertEquals( 0.0, matrix.yz, 0.0, where + " - yz" );
		assertEquals( 0.0, matrix.yo, 0.0, where + " - yo" );
		assertEquals( 0.0, matrix.zx, 0.0, where + " - zx" );
		assertEquals( 0.0, matrix.zy, 0.0, where + " - zy" );
		assertEquals( 1.0, matrix.zz, 0.0, where + " - zz" );
		assertEquals( 0.0, matrix.zo, 0.0, where + " - zo" );
	}

	@ParameterizedTest
	@CsvSource( {
		"90.0, 1.0, 0.0, 0.0, 0.0, 1.0, 0.0",
		"90.0, 0.0, 1.0, 0.0, -1.0, 0.0, 0.0",
		"90.0, 0.0, 0.0, 1.0, 0.0, 0.0, 1.0" } )
	void testRotateZ_vector( double deg, double x, double y, double z, double expectedX, double expectedY, double expectedZ )
	{
		var vector = new Vector3D( x, y, z );
		var expected = new Vector3D( expectedX, expectedY, expectedZ );

		Matrix3D matrix = Matrix3D.IDENTITY.rotateZ( Math.toRadians( deg ) );
		Vector3D actual = matrix.transform( vector );

		if ( !expected.almostEquals( actual ) )
		{
			fail( "Rotate vector " + vector.toFriendlyString() + ' ' + deg + " degrees over Z-axis failed -"
			      + " expected:" + expected.toFriendlyString()
			      + " but was:" + actual.toFriendlyString() );
		}
	}

	@ParameterizedTest
	@MethodSource( "transformAngles" )
	void testGetTransform_singleAngle( int angle )
	{
		/*
		 * Test matrix contents for simple rotations.
		 */
		double rad = Math.toRadians( angle );
		double cos = Math.cos( rad );
		double sin = Math.sin( rad );

		{
			var expected = new Matrix3D( 1, 0, 0, 0,
			                                        0, cos, sin, 0,
			                                        0, -sin, cos, 0 );
			Matrix3D actual = Matrix3D.getTransform( angle, 0, 0, 0, 0, 0 );
			Matrix3DTester.assertEquals( "getTransform( " + angle + ", 0, 0, 0, 0, 0 )", expected, actual, 0.001 );
		}

		{
			var expected = new Matrix3D( cos, 0, sin, 0,
			                                        0, 1, 0, 0,
			                                        -sin, 0, cos, 0 );
			Matrix3D actual = Matrix3D.getTransform( 0, angle, 0, 0, 0, 0 );
			Matrix3DTester.assertEquals( "getTransform( 0, " + angle + ", 0, 0, 0, 0 )", expected, actual, 0.001 );
		}

		{
			var expected = new Matrix3D( cos, -sin, 0, 0,
			                                        sin, cos, 0, 0,
			                                        0, 0, 1, 0 );
			Matrix3D actual = Matrix3D.getTransform( 0, 0, angle, 0, 0, 0 );
			Matrix3DTester.assertEquals( "getTransform( 0, 0, " + angle + ", 0, 0, 0 )", expected, actual, 0.001 );
		}
	}

	private static IntStream transformAngles()
	{
		return IntStream.iterate( -720, angle -> angle < 720, angle -> angle + 15 );
	}

	/**
	 * Tests (optimized) standard orientations.
	 */
	@ParameterizedTest( name = "{0}" )
	@MethodSource( "standardOrientations" )
	void testGetTransform_standardOrientation( String message, Matrix3D expected, double rx, double ry, double rz, double tx, double ty, double tz )
	{
		Matrix3DTester.assertEquals( message, expected, Matrix3D.getTransform( rx, ry, rz, tx, ty, tz ), 0.0 );
	}

	private static Stream<Arguments> standardOrientations()
	{
		return Stream.of(
		Arguments.of( "getTransform( 0, 0, 0, 1, 2, 3 )", new Matrix3D( 1, 0, 0, 1, 0, 1, 0, 2, 0, 0, 1, 3 ), 0, 0, 0, 1, 2, 3 ),
		Arguments.of( "getTransform( 90, 0, 0, 4, 5, 6 )", new Matrix3D( 1, 0, 0, 4, 0, 0, 1, 5, 0, -1, 0, 6 ), 90, 0, 0, 4, 5, 6 ),
		Arguments.of( "getTransform( 180, 0, 0, 7, 8, 9 )", new Matrix3D( 1, 0, 0, 7, 0, -1, 0, 8, 0, 0, -1, 9 ), 180, 0, 0, 7, 8, 9 ),
		Arguments.of( "getTransform( 270, 0, 0, 10, 11, 12 )", new Matrix3D( 1, 0, 0, 10, 0, 0, -1, 11, 0, 1, 0, 12 ), 270, 0, 0, 10, 11, 12 ),
		Arguments.of( "getTransform( 0, 90, 0, 13, 14, 15 )", new Matrix3D( 0, 0, 1, 13, 0, 1, 0, 14, -1, 0, 0, 15 ), 0, 90, 0, 13, 14, 15 ),
		Arguments.of( "getTransform( 0, 180, 0, 16, 17, 18)", new Matrix3D( -1, 0, 0, 16, 0, 1, 0, 17, 0, 0, -1, 18 ), 0, 180, 0, 16, 17, 18 ),
		Arguments.of( "getTransform( 0, 270, 0, 19, 20, 21 )", new Matrix3D( 0, 0, -1, 19, 0, 1, 0, 20, 1, 0, 0, 21 ), 0, 270, 0, 19, 20, 21 ),
		Arguments.of( "getTransform( 0, 0, 90, 22, 23, 24 )", new Matrix3D( 0, -1, 0, 22, 1, 0, 0, 23, 0, 0, 1, 24 ), 0, 0, 90, 22, 23, 24 ),
		Arguments.of( "getTransform( 0, 0, 180, 25, 26, 27 )", new Matrix3D( -1, 0, 0, 25, 0, -1, 0, 26, 0, 0, 1, 27 ), 0, 0, 180, 25, 26, 27 ),
		Arguments.of( "getTransform( 0, 0, 270, 28, 29, 30 )", new Matrix3D( 0, 1, 0, 28, -1, 0, 0, 29, 0, 0, 1, 30 ), 0, 0, 270, 28, 29, 30 ),
		Arguments.of( "getTransform( 90, 90, 0, 31, 32, 33 )", new Matrix3D( 1, 0, 0, 31, 0, 0, 1, 32, 0, -1, 0, 33 ), 90, 0, 0, 31, 32, 33 ),
		Arguments.of( "getTransform( 0, 90, 270, 34, 35, 36 )", new Matrix3D( 1, 0, 0, 34, 0, 0, 1, 35, 0, -1, 0, 36 ), 90, 0, 0, 34, 35, 36 ) );
	}
}
