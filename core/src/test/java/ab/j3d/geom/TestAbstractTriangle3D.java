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
	@Test
	void testTriangleMath()
	{
		/**
		 * Test properties.
		 *
		 * @noinspection JavaDoc
		 */
		class Test
		{
			Vector3D p1;
			Vector3D p2;
			Vector3D p3;

			double expectedPerimeter;
			double expectedArea;

			Test( Vector3D p1, Vector3D p2, Vector3D p3, double expectedPerimeter, double expectedArea )
			{
				this.p1 = p1;
				this.p2 = p2;
				this.p3 = p3;

				this.expectedPerimeter = expectedPerimeter;
				this.expectedArea      = expectedArea;
			}
		}

		/*
		 * Create tests.
		 */
		Test[] tests =
			{
				/* Test 1 */ new Test( Vector3D.ZERO, new Vector3D( 10.0, 0.0,  0.0 ), new Vector3D( 10.0, 10.0,  0.0 ), 34.142, 50.000 ),
				/* Test 2 */ new Test( Vector3D.ZERO, new Vector3D( 10.0, 0.0,  0.0 ), new Vector3D( 20.0, 10.0,  0.0 ), 46.502, 49.999 ),
				/* Test 3 */ new Test( Vector3D.ZERO, new Vector3D( 10.0, 0.0,  0.0 ), new Vector3D(  5.0, 10.0,  0.0 ), 32.360, 50.000 ),
				/* Test 4 */ new Test( Vector3D.ZERO, new Vector3D(  0.0, 0.0, 10.0 ), new Vector3D(  0.0, 10.0, 10.0 ), 34.142, 50.000 ),
			};

		/*
		 * Run tests.
		 */
		int testNr = 1;

		for ( Test test : tests )
		{
			String desc = "Test #" + ( testNr++ ) + ": ";

			double actualPerimeter = AbstractTriangle3D.calculatePerimeter( test.p1, test.p2, test.p3 );
			assertTrue( MathTools.almostEqual( test.expectedPerimeter, actualPerimeter ), desc + "Invalid perimeter calculated. Expected: " + test.expectedPerimeter + " Actual: " + actualPerimeter );

			double actualArea = AbstractTriangle3D.calculateArea( test.p1, test.p2, test.p3 );
			assertTrue( MathTools.almostEqual( test.expectedArea, actualArea ), desc + "Invalid area calculated. Expected: " + test.expectedArea + " Actual: " + actualArea );
		}
	}
}