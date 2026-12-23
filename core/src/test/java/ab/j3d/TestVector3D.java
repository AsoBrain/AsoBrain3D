/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 2006-2013 Peter S. Heijnen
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
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.stream.*;

/**
 * This class tests the {@link Vector3D} class.
 *
 * @author Peter S. Heijnen
 */
class TestVector3D
{
	/**
	 * Name of this class.
	 */
	private static final String CLASS_NAME = TestVector3D.class.getName();

	@Test
	void testGetProperty()
	{
		System.out.println( CLASS_NAME + ".testGetSetVector()" );

		System.out.println( " - null-arguments" );
		{
			var p = new Properties();
			Vector3D v = Vector3D.getProperty( p, "vector" );
			assertNull( v, "get for default vector failed" );
		}

		System.out.println( " - default values" );
		{
			var p = new Properties();
			Vector3D v = Vector3D.getProperty( p, "vector" );
			assertNull( v, "get for default vector failed" );
		}
	}

	@ParameterizedTest
	@MethodSource( "propertyVectors" )
	void testGetProperty_roundTrip( @Nullable Vector3D in )
	{
		var p = new Properties();
		p.setProperty( "vector", String.valueOf( in ) );

		Vector3D out = Vector3D.getProperty( p, "vector" );

		assertEquals( in, out, "set/get for vector (" + in + ") failed" );
	}

	private static Stream<Arguments> propertyVectors()
	{
		return Stream.of(
		Arguments.of( (Object)null ),
		Arguments.of( Vector3D.ZERO ),
		Arguments.of( Vector3D.ZERO.set( 1.0, 2.0, 3.0 ) ),
		Arguments.of( Vector3D.ZERO.set( 0.0, 0.0, 0.0 ) ),
		Arguments.of( Vector3D.ZERO.set( 0.0, 0.0, 1.0 ) ),
		Arguments.of( Vector3D.ZERO.set( 0.0, 1.0, 0.0 ) ),
		Arguments.of( Vector3D.ZERO.set( 1.0, 0.0, 0.0 ) ) );
	}

	@ParameterizedTest
	@CsvSource( {
		"0.0, 0.0, 0.0, false",
		"0.0, 0.0, 1.0, true",
		"0.0, 0.0, NaN, false",
		"0.0, 1.0, 0.0, true",
		"0.0, 1.0, 1.0, true",
		"0.0, 1.0, NaN, false",
		"0.0, NaN, 0.0, false",
		"0.0, NaN, 1.0, false",
		"0.0, NaN, NaN, false",
		"1.0, 0.0, 0.0, true",
		"1.0, 0.0, 1.0, true",
		"1.0, 0.0, NaN, false",
		"1.0, 1.0, 0.0, true",
		"1.0, 1.0, 1.0, true",
		"1.0, 1.0, NaN, false",
		"1.0, NaN, 0.0, false",
		"1.0, NaN, 1.0, false",
		"1.0, NaN, NaN, false",
		"NaN, 0.0, 0.0, false",
		"NaN, 0.0, 1.0, false",
		"NaN, 0.0, NaN, false",
		"NaN, 1.0, 0.0, false",
		"NaN, 1.0, 1.0, false",
		"NaN, 1.0, NaN, false",
		"NaN, NaN, 0.0, false",
		"NaN, NaN, 1.0, false",
		"NaN, NaN, NaN, false" } )
	void testIsNonZero( double x, double y, double z, boolean expected )
	{
		assertEquals( expected, new Vector3D( x, y, z ).isNonZero(), "Bad result from isNonZero( " + x + ", " + y + ", " + z + " )" );
	}
}
