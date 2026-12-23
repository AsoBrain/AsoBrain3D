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

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.stream.*;
import static org.junit.jupiter.api.Assertions.*;
import ab.j3d.*;

/**
 * Test {@link BasicTriangle3D} class.
 *
 * @author  G.B.M. Rupert
 * @version $Revision$ $Date$
 */
class TestAbstractTriangle3D
{
	/**
	 * Tests the {@link AbstractTriangle3D#calculatePerimeter} and {@link AbstractTriangle3D#calculateArea} methods.
	 */
	@ParameterizedTest
	@MethodSource( "triangles" )
	void testTriangleMath( Vector3D p1, Vector3D p2, Vector3D p3, double expectedPerimeter, double expectedArea )
	{
		double actualPerimeter = AbstractTriangle3D.calculatePerimeter( p1, p2, p3 );
		assertTrue( MathTools.almostEqual( expectedPerimeter, actualPerimeter ), "Invalid perimeter calculated. Expected: " + expectedPerimeter + " Actual: " + actualPerimeter );

		double actualArea = AbstractTriangle3D.calculateArea( p1, p2, p3 );
		assertTrue( MathTools.almostEqual( expectedArea, actualArea ), "Invalid area calculated. Expected: " + expectedArea + " Actual: " + actualArea );
	}

	private static Stream<Arguments> triangles()
	{
		return Stream.of(
		Arguments.of( Vector3D.ZERO, new Vector3D( 10.0, 0.0,  0.0 ), new Vector3D( 10.0, 10.0,  0.0 ), 34.142, 50.000 ),
		Arguments.of( Vector3D.ZERO, new Vector3D( 10.0, 0.0,  0.0 ), new Vector3D( 20.0, 10.0,  0.0 ), 46.502, 49.999 ),
		Arguments.of( Vector3D.ZERO, new Vector3D( 10.0, 0.0,  0.0 ), new Vector3D(  5.0, 10.0,  0.0 ), 32.360, 50.000 ),
		Arguments.of( Vector3D.ZERO, new Vector3D(  0.0, 0.0, 10.0 ), new Vector3D(  0.0, 10.0, 10.0 ), 34.142, 50.000 ) );
	}
}