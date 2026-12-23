/* $Id$
 * ====================================================================
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2012 Peter S. Heijnen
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
package ab.j3d.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.stream.*;

import ab.j3d.*;
import ab.j3d.junit.*;

/**
 * This class tests the {@link Face3D} class.
 *
 * @see     Face3D
 *
 * @author  Peter S. Heijnen
 * @version $Revision$ $Date$
 */
class TestFace3D
{
	private record DistanceCase( Vector3D[] vertices, double expected )
	{
	}

	private record NormalCase( Vector3D[] vertices, double normalX, double normalY, double normalZ )
	{
	}

	/**
	 * Test the {@link Face3D#getDistance} method.
	 */
	@ParameterizedTest
	@MethodSource( "distanceCases" )
	void testGetDistance( DistanceCase testCase )
	{
		assertEquals( testCase.expected(), createFace( testCase.vertices() ).getDistance(), 0.0001 );
	}

	private static Stream<DistanceCase> distanceCases()
	{
		/*
		 * Define tests to execute.
		 */
		var leftFrontBottom  = new Vector3D( -1.0, -1.0, -1.0 );
		var leftFrontTop     = new Vector3D( -1.0, -1.0,  1.0 );
		var leftRearBottom   = new Vector3D( -1.0,  1.0, -1.0 );
		var leftRearTop      = new Vector3D( -1.0,  1.0,  1.0 );
		var rightFrontBottom = new Vector3D(  1.0, -1.0, -1.0 );
		var rightFrontTop    = new Vector3D(  1.0, -1.0,  1.0 );
		var rightRearBottom  = new Vector3D(  1.0,  1.0, -1.0 );
		var rightRearTop     = new Vector3D(  1.0,  1.0,  1.0 );

		return Stream.of(
		/* normal = on XY plane */

		new DistanceCase( new Vector3D[] { leftRearBottom,   leftFrontBottom,  rightFrontBottom, rightRearBottom  },  1.0 ),
		new DistanceCase( new Vector3D[] { leftFrontTop,     leftRearTop,      rightRearTop,     rightFrontTop    },  1.0 ),
		new DistanceCase( new Vector3D[] { leftFrontBottom,  leftRearBottom,   rightRearBottom,  rightFrontBottom }, -1.0 ),
		new DistanceCase( new Vector3D[] { leftRearTop,      leftFrontTop,     rightFrontTop,    rightRearTop     }, -1.0 ),
		new DistanceCase( new Vector3D[] { leftRearBottom,   leftRearTop,      rightFrontTop,    rightFrontBottom },  0.0 ),
		new DistanceCase( new Vector3D[] { rightRearBottom,  rightRearTop,     leftFrontTop,     leftFrontBottom  },  0.0 ),
		new DistanceCase( new Vector3D[] { rightFrontBottom, rightFrontTop,    leftRearTop,      leftRearBottom   },  0.0 ),
		new DistanceCase( new Vector3D[] { leftFrontBottom,  leftFrontTop,     rightRearTop,     rightRearBottom  },  0.0 ),

		/* normal = on XZ plane */

		new DistanceCase( new Vector3D[] { leftFrontBottom,  leftFrontTop,     rightFrontTop,    rightFrontBottom },  1.0 ),
		new DistanceCase( new Vector3D[] { rightRearBottom,  rightRearTop,     leftRearTop,      leftRearBottom   },  1.0 ),
		new DistanceCase( new Vector3D[] { leftFrontTop,     leftFrontBottom,  rightFrontBottom, rightFrontTop    }, -1.0 ),
		new DistanceCase( new Vector3D[] { rightRearTop,     rightRearBottom,  leftRearBottom,   leftRearTop      }, -1.0 ),
		new DistanceCase( new Vector3D[] { rightRearBottom,  leftRearTop,      leftFrontTop,     rightFrontBottom },  0.0 ),
		new DistanceCase( new Vector3D[] { leftRearBottom,   rightRearTop,     rightFrontTop,    leftFrontBottom  },  0.0 ),
		new DistanceCase( new Vector3D[] { rightFrontBottom, leftFrontTop,     leftRearTop,      rightRearBottom  },  0.0 ),
		new DistanceCase( new Vector3D[] { leftFrontBottom,  rightFrontTop,    rightRearTop,     leftRearBottom   },  0.0 ),

		/* normal = on YZ plane */

		new DistanceCase( new Vector3D[] { leftRearBottom,   leftRearTop,      leftFrontTop,     leftFrontBottom  },  1.0 ),
		new DistanceCase( new Vector3D[] { rightFrontBottom, rightFrontTop,    rightRearTop,     rightRearBottom  },  1.0 ),
		new DistanceCase( new Vector3D[] { leftRearTop,      leftRearBottom,   leftFrontBottom,  leftFrontTop     }, -1.0 ),
		new DistanceCase( new Vector3D[] { rightFrontTop,    rightFrontBottom, rightRearBottom,  rightRearTop     }, -1.0 ),
		new DistanceCase( new Vector3D[] { leftRearBottom,   leftFrontTop,     rightFrontTop,    rightRearBottom  },  0.0 ),
		new DistanceCase( new Vector3D[] { leftFrontBottom,  leftRearTop,      rightRearTop,     rightFrontBottom },  0.0 ),
		new DistanceCase( new Vector3D[] { leftFrontTop,     leftRearBottom,   rightRearBottom,  rightFrontTop    },  0.0 ),
		new DistanceCase( new Vector3D[] { leftRearTop,      leftFrontBottom,  rightFrontBottom, rightRearTop     },  0.0 ) );
	}

	/**
	 * Test the {@link Face3D#getNormal} method.
	 */
	@ParameterizedTest
	@MethodSource( "normalCases" )
	void testGetNormal1( NormalCase testCase )
	{
		var expected = new Vector3D( testCase.normalX(), testCase.normalY(), testCase.normalZ() );
		Vector3D actual = createFace( testCase.vertices() ).getNormal();

		Vector3DTester.assertEquals( testCase.toString(), expected, actual, 0.0001 );
	}

	private static Stream<NormalCase> normalCases()
	{
		/*
		 * Define tests to execute.
		 */
		var leftFrontBottom  = new Vector3D( -1.0, -1.0, -1.0 );
		var leftFrontTop     = new Vector3D( -1.0, -1.0,  1.0 );
		var leftRearBottom   = new Vector3D( -1.0,  1.0, -1.0 );
		var leftRearTop      = new Vector3D( -1.0,  1.0,  1.0 );
		var rightFrontBottom = new Vector3D(  1.0, -1.0, -1.0 );
		var rightFrontTop    = new Vector3D(  1.0, -1.0,  1.0 );
		var rightRearBottom  = new Vector3D(  1.0,  1.0, -1.0 );
		var rightRearTop     = new Vector3D(  1.0,  1.0,  1.0 );

		double hr2 = Math.sqrt( 0.5 );

		return Stream.of(
		new NormalCase( new Vector3D[] { leftRearBottom,   leftRearTop,      leftFrontTop,     leftFrontBottom  }, -1.0,  0.0,  0.0 ), /* left   */
		new NormalCase( new Vector3D[] { rightFrontBottom, rightFrontTop,    rightRearTop,     rightRearBottom  },  1.0,  0.0,  0.0 ), /* right  */
		new NormalCase( new Vector3D[] { leftFrontBottom,  leftFrontTop,     rightFrontTop,    rightFrontBottom },  0.0, -1.0,  0.0 ), /* front  */
		new NormalCase( new Vector3D[] { rightRearBottom,  rightRearTop,     leftRearTop,      leftRearBottom   },  0.0,  1.0,  0.0 ), /* rear   */
		new NormalCase( new Vector3D[] { leftRearBottom,   leftFrontBottom,  rightFrontBottom, rightRearBottom  },  0.0,  0.0, -1.0 ), /* bottom */
		new NormalCase( new Vector3D[] { leftFrontTop,     leftRearTop,      rightRearTop,     rightFrontTop    },  0.0,  0.0,  1.0 ), /* top    */

		new NormalCase( new Vector3D[] { leftRearBottom,   leftRearTop,      rightFrontTop,    rightFrontBottom }, -hr2, -hr2,  0.0 ),
		new NormalCase( new Vector3D[] { rightRearBottom,  rightRearTop,     leftFrontTop,     leftFrontBottom  }, -hr2,  hr2,  0.0 ),
		new NormalCase( new Vector3D[] { rightFrontBottom, rightFrontTop,    leftRearTop,      leftRearBottom   },  hr2,  hr2,  0.0 ),
		new NormalCase( new Vector3D[] { leftFrontBottom,  leftFrontTop,     rightRearTop,     rightRearBottom  },  hr2, -hr2,  0.0 ),

		new NormalCase( new Vector3D[] { rightRearBottom,  leftRearTop,      leftFrontTop,     rightFrontBottom }, -hr2,  0.0, -hr2 ),
		new NormalCase( new Vector3D[] { leftRearBottom,   rightRearTop,     rightFrontTop,    leftFrontBottom  }, -hr2,  0.0,  hr2 ),
		new NormalCase( new Vector3D[] { rightFrontBottom, leftFrontTop,     leftRearTop,      rightRearBottom  },  hr2,  0.0,  hr2 ),
		new NormalCase( new Vector3D[] { leftFrontBottom,  rightFrontTop,    rightRearTop,     leftRearBottom   },  hr2,  0.0, -hr2 ),

		new NormalCase( new Vector3D[] { leftRearBottom,   leftFrontTop,     rightFrontTop,    rightRearBottom  },  0.0, -hr2, -hr2 ),
		new NormalCase( new Vector3D[] { leftFrontBottom,  leftRearTop,      rightRearTop,     rightFrontBottom },  0.0, -hr2,  hr2 ),
		new NormalCase( new Vector3D[] { leftFrontTop,     leftRearBottom,   rightRearBottom,  rightFrontTop    },  0.0,  hr2,  hr2 ),
		new NormalCase( new Vector3D[] { leftRearTop,      leftFrontBottom,  rightFrontBottom, rightRearTop     },  0.0,  hr2, -hr2 ) );
	}

	/**
	 * Test {@link Face3D#getNormal()} method.
	 */
	@ParameterizedTest( name = "{1}" )
	@CsvSource( {
		"0, top, 0.0, 0.0, 1.0",
		"1, bottom, 0.0, 0.0, -1.0",
		"2, front, 0.0, -1.0, 0.0",
		"3, back, 0.0, 1.0, 0.0",
		"4, left, -1.0, 0.0, 0.0",
		"5, right, 1.0, 0.0, 0.0" } )
	void testGetNormal2( int faceIndex, String side, double expectedX, double expectedY, double expectedZ )
	{
		var lfb = new Vector3D( -1.0, -1.0, -1.0 );
		var rfb = new Vector3D(  1.0, -1.0, -1.0 );
		var rbb = new Vector3D(  1.0,  1.0, -1.0 );
		var lbb = new Vector3D( -1.0,  1.0, -1.0 );
		var lft = new Vector3D( -1.0, -1.0,  1.0 );
		var rft = new Vector3D(  1.0, -1.0,  1.0 );
		var rbt = new Vector3D(  1.0,  1.0,  1.0 );
		var lbt = new Vector3D( -1.0,  1.0,  1.0 );

		var builder = new Object3DBuilder();
		/* top    */ builder.addFace( new Vector3D[] { lft, lbt, rbt, rft }, null, false, false );
		/* bottom */ builder.addFace( new Vector3D[] { lbb, lfb, rfb, rbb }, null, false, false );
		/* front  */ builder.addFace( new Vector3D[] { lfb, lft, rft, rfb }, null, false, false );
		/* back   */ builder.addFace( new Vector3D[] { rbb, rbt, lbt, lbb }, null, false, false );
		/* left   */ builder.addFace( new Vector3D[] { lbb, lbt, lft, lfb }, null, false, false );
		/* right  */ builder.addFace( new Vector3D[] { rfb, rft, rbt, rbb }, null, false, false );
		Object3D cube = builder.getObject3D();

		List<FaceGroup> faceGroups = cube.getFaceGroups();
		FaceGroup faceGroup = faceGroups.getFirst();
		List<Face3D> faces = faceGroup.getFaces();

		Vector3D normal = faces.get( faceIndex ).getNormal();

		assertEquals( expectedX, normal.x, 0.001, "Normal(" + side + ").x" );
		assertEquals( expectedY, normal.y, 0.001, "Normal(" + side + ").y" );
		assertEquals( expectedZ, normal.z, 0.001, "Normal(" + side + ").z" );
	}

	private static Face3D createFace( Vector3D[] vertices )
	{
		var builder = new Object3DBuilder();
		builder.addFace( vertices, null, false, false );
		Object3D object = builder.getObject3D();

		List<FaceGroup> faceGroups = object.getFaceGroups();
		FaceGroup faceGroup = faceGroups.getFirst();
		List<Face3D> faces = faceGroup.getFaces();
		return faces.getFirst();
	}
}
