/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2025 Peter S. Heijnen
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
package ab.j3d.view;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import static org.junit.jupiter.api.Assertions.*;
import ab.j3d.*;
import ab.j3d.model.*;

/**
 * This class tests the {@link Projector} class.
 *
 * @author Mart Slot
 * @author Peter S. Heijnen
 */
class TestProjector
{
	@ParameterizedTest
	@CsvSource( {
		"41.42, 41.42, 100.0, 0, 100",
		"41.42, -41.42, 100.0, 0, 0",
		"-41.42, 41.42, 100.0, 100, 100",
		"-41.42, -41.42, 100.0, 100, 0",
		"0, 0, 100.0, 50, 50" } )
	void testProject_Perspective( double x, double y, double z, int expectedX, int expectedY )
	{
		Projector projector = Projector.createInstance( ProjectionPolicy.PERSPECTIVE, 100, 100, 1.0, Scene.M, 0.1, 1000.0, Math.toRadians( 45.0 ), 1.0 );
		assertArrayEquals( new int[] { expectedX, expectedY }, projector.project( new double[] { x, y, z }, new int[ 2 ], 1 ) );
	}

	@ParameterizedTest
	@CsvSource( {
		"-50, 50, 100.0, 0, 0",
		"-50, -50, 100.0, 0, 100",
		"50, 50, 100.0, 100, 0",
		"50, -50, 100.0, 100, 100",
		"0, 0, 100.0, 50, 50" } )
	void testProject_Parallel( double x, double y, double z, int expectedX, int expectedY )
	{
		Projector projector = Projector.createInstance( ProjectionPolicy.PARALLEL, 100, 100, 1.0, Scene.M, 0.1, 1000.0, Math.toRadians( 45.0 ), 1.0 );
		assertArrayEquals( new int[] { expectedX, expectedY }, projector.project( new double[] { x, y, z }, new int[ 2 ], 1 ) );
	}

	@ParameterizedTest
	@CsvSource( {
		"0.0, 100.0, 100.0, 41.42, 41.42, 100.0",
		"0.0, 0.0, 100.0, 41.42, -41.42, 100.0",
		"100.0, 100.0, 100.0, -41.42, 42.42, 100.0",
		"100.0, 0.0, 100.0, -41.42, -41.42, 100.0",
		"50.0, 50.0, 100.0, 0.0, 0.0, 100.0" } )
	void testImageToView_Perspective( double screenX, double screenY, double screenZ, double expectedX, double expectedY, double expectedZ )
	{
		Projector projector = Projector.createInstance( ProjectionPolicy.PERSPECTIVE, 100, 100, 1.0, Scene.M, 0.1, 1000.0, Math.toRadians( 45.0 ), 1.0 );

		Vector3D world = projector.imageToView( screenX, screenY, screenZ );
		var expected = new Vector3D( expectedX, expectedY, expectedZ );
		assertTrue( world.distanceTo( expected ) < 1.0, "The calculated world coordinates do not match the expected coordinates. Expected: " + expected + "  result: " + world.toString() );
	}

	@ParameterizedTest
	@CsvSource( {
		"0.0, 0.0, 100.0, -50.0, 50.0, 100.0",
		"0.0, 100.0, 100.0, -50.0, -50.0, 100.0",
		"100.0, 0.0, 100.0, 50.0, 50.0, 100.0",
		"100.0, 100.0, 100.0, 50.0, -50.0, 100.0",
		"50.0, 50.0, 100.0, 0.0, 0.0, 100.0" } )
	void testImageToView_Parallel( double screenX, double screenY, double screenZ, double expectedX, double expectedY, double expectedZ )
	{
		Projector projector = Projector.createInstance( ProjectionPolicy.PARALLEL, 100, 100, 1.0, Scene.M, 0.1, 1000.0, Math.toRadians( 45.0 ), 1.0 );

		Vector3D world = projector.imageToView( screenX, screenY, screenZ );
		var expected = new Vector3D( expectedX, expectedY, expectedZ );
		assertTrue( world.distanceTo( expected ) < 1.0, "The calculated world coordinates do not match the expected coordinates. Expected: " + expected + "  result: " + world.toString() );
	}
}
