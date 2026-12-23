/*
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
 */
package ab.j3d.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ab.j3d.*;

/**
 * This class tests the {@link Object3DBuilder} class.
 *
 * @author Peter S. Heijnen
 */
class TestObject3DBuilder
{
	/**
	 * Name of this class.
	 */
	private static final String CLASS_NAME = TestObject3DBuilder.class.getName();

	/**
	 * Test {@link Object3DBuilder#getVertexIndex(Vector3D)} method.
	 */
	@Test
	void testGetVertexIndex()
	{
		System.out.println( CLASS_NAME + ".testGetVertexIndex" );

		final Object3DBuilder builder = new Object3DBuilder();
		assertEquals( 0, builder.getVertexCount(), "[pre] vertexCount" );

		assertEquals( 0, builder.getVertexIndex( Vector3D.ZERO ), "test1 - vertexIndex" );
		assertEquals( 1, builder.getVertexCount(), "test1 - vertexCount" );

		assertEquals( 0, builder.getVertexIndex( Vector3D.ZERO ), "test2 - vertexIndex" );
		assertEquals( 1, builder.getVertexCount(), "test2 - vertexCount" );

		assertEquals( 1, builder.getVertexIndex( Vector3D.POSITIVE_X_AXIS ), "test3 - vertexIndex" );
		assertEquals( 2, builder.getVertexCount(), "test3 - vertexCount" );

		assertEquals( 2, builder.getVertexIndex( Vector3D.POSITIVE_Y_AXIS ), "test4 - vertexIndex" );
		assertEquals( 3, builder.getVertexCount(), "test4 - vertexCount" );

		assertEquals( 3, builder.getVertexIndex( Vector3D.POSITIVE_Z_AXIS ), "test5 - vertexIndex" );
		assertEquals( 4, builder.getVertexCount(), "test5 - vertexCount" );
	}
}
