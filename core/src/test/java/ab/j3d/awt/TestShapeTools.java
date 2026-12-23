/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2013 Peter S. Heijnen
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
package ab.j3d.awt;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import static org.junit.jupiter.api.Assertions.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.stream.*;
import java.util.List;

import ab.j3d.*;
import ab.j3d.geom.*;
import ab.j3d.geom.tessellator.*;

/**
 * This class tests the {@link ShapeTools} class.
 *
 * @author Peter S. Heijnen
 * @version $Revision$ ($Date$, $Author$)
 */
class TestShapeTools
{
	@ParameterizedTest
	@MethodSource( "shapeClasses" )
	void testGetShapeClass( Contour.ShapeClass expected, Shape shape )
	{
		assertEquals( expected, ShapeTools.getShapeClass( shape.getPathIterator( null ) ), "Unexpected 'getShapeClass( shape.getPathIterator( null ) )' result" );
		assertEquals( expected, ShapeTools.getShapeClass( shape.getPathIterator( null, 0.5 ) ), "Unexpected 'getShapeClass( shape.getPathIterator( null, 0.5 ) )' result" );
		assertEquals( expected, ShapeTools.getShapeClass( shape ), "Unexpected 'getShapeClass( shape )' result" );
	}

	private static Stream<Arguments> shapeClasses()
	{
		return Stream.of(
		Arguments.of( Contour.ShapeClass.OPEN_PATH, new Arc2D.Double( 20.0, 10.0, 100.0, 80.0, 45.0, -90.0, Arc2D.OPEN ) ),
		Arguments.of( Contour.ShapeClass.CCW_CONVEX, new Arc2D.Double( 20.0, 10.0, 100.0, 80.0, 45.0, -90.0, Arc2D.PIE ) ),
		Arguments.of( Contour.ShapeClass.CCW_CONVEX, new Arc2D.Double( 20.0, 10.0, 100.0, 80.0, 45.0, -90.0, Arc2D.CHORD ) ),
		Arguments.of( Contour.ShapeClass.OPEN_PATH, new Arc2D.Double( 20.0, 10.0, 100.0, 80.0, -45.0, 90.0, Arc2D.OPEN ) ),
		Arguments.of( Contour.ShapeClass.CW_CONVEX, new Arc2D.Double( 20.0, 10.0, 100.0, 80.0, -45.0, 90.0, Arc2D.PIE ) ),
		Arguments.of( Contour.ShapeClass.CW_CONVEX, new Arc2D.Double( 20.0, 10.0, 100.0, 80.0, -45.0, 90.0, Arc2D.CHORD ) ),
		Arguments.of( Contour.ShapeClass.VOID, new Arc2D.Double( 20.0, 10.0, 0.0, 0.0, 45.0, -90.0, Arc2D.PIE ) ),
		Arguments.of( Contour.ShapeClass.VOID, new Arc2D.Double( 20.0, 10.0, -10.0, -1.0, 45.0, -90.0, Arc2D.PIE ) ),
		Arguments.of( Contour.ShapeClass.CCW_CONVEX, new Arc2D.Double( 20.0, 10.0, 100.0, 80.0, 0.0, 0.0, Arc2D.PIE ) ),
		Arguments.of( Contour.ShapeClass.CCW_CONVEX, new Ellipse2D.Double( 20.0, 10.0, 100.0, 80.0 ) ),
		Arguments.of( Contour.ShapeClass.VOID, new Ellipse2D.Double( 20.0, 10.0, 0.0, 0.0 ) ),
		Arguments.of( Contour.ShapeClass.VOID, new Ellipse2D.Double( 20.0, 10.0, -100.0, 0.0 ) ),
		Arguments.of( Contour.ShapeClass.CCW_QUAD, new Rectangle2D.Double( 20.0, 10.0, 100.0, 80.0 ) ),
		Arguments.of( Contour.ShapeClass.VOID, new Rectangle2D.Double( 20.0, 10.0, 0.0, 0.0 ) ),
		Arguments.of( Contour.ShapeClass.VOID, new Rectangle2D.Double( 20.0, 10.0, 0.0, -80.0 ) ),
		Arguments.of( Contour.ShapeClass.LINE_SEGMENT, new Line2D.Double( 20.0, 10.0, 100.0, 80.0 ) ),
		Arguments.of( Contour.ShapeClass.VOID, new Line2D.Double( 20.0, 10.0, 20.0, 10.0 ) ) );
	}

	/**
	 * Test {@link ShapeTools#addPathToMesh(Mesh, PathIterator)} method.
	 */
	@ParameterizedTest( name = "{0}" )
	@MethodSource( "pathsForMesh" )
	void testAddPathToMesh( String description, Shape shape, List<Vector2D> expected )
	{
		assertAddPathToMesh( shape, expected );
	}

	private static Stream<Arguments> pathsForMesh()
	{
		return Stream.of(
		Arguments.of( "Test #1 - Line", new Line2D.Double( -10.0, -5.0, 10.0, 5.0 ), List.of() ),

		Arguments.of( "Test #2 - Rectangle", new Rectangle2D.Double( -10.0, -5.0, 20.0, 10.0 ), List.of(
			new Vector2D( -10.0, -5.0 ),
			new Vector2D( 10.0, -5.0 ),
			new Vector2D( 10.0, 5.0 ),
			new Vector2D( -10.0, 5.0 ) ) ),

		/*
		 *  shape                 expected contour
		 *
		 *  L------L/C/M----L     3---------------0
		 *  |               |     |               |
		 *  L---------------L     2---------------1
		 */
		Arguments.of( "Test #3 - Tail bites collinear head", createClosedPath( 5.0, 5.0, 10.0, 5.0, 10.0, -5.0, -10.0, -5.0, -10.0, 5.0, 5.0, 5.0 ), List.of(
			new Vector2D( 10.0, 5.0 ),
			new Vector2D( 10.0, -5.0 ),
			new Vector2D( -10.0, -5.0 ),
			new Vector2D( -10.0, 5.0 ) ) ),

		/*
		 *  shape          expected contour
		 *
		 *  M              1
		 *  |              |\
		 *  |              | \
		 *  |  + Close     |  \
		 *  |              |   \
		 *  |              |    \
		 *  L-----L        2-----0
		 */
		Arguments.of( "Test #4 - Triangle", createClosedPath( -10.0, 20.0, -10.0, -20.0, 10.0, -20.0 ), List.of(
			new Vector2D( 10.0, -20.0 ),
			new Vector2D( -10.0, 20.0 ),
			new Vector2D( -10.0, -20.0 ) ) ),

		/*
		 *  shape                 expected contour
		 *
		 *  L----L  C  M----L     3---------------0
		 *  |               |     |               |
		 *  L---------------L     2---------------1
		 */
		Arguments.of( "Test #5 - Rectangle with closed gate", createClosedPath( 5.0, 5.0, 10.0, 5.0, 10.0, -5.0, -10.0, -5.0, -10.0, 5.0, -5.0, 5.0 ), List.of(
			new Vector2D( 10.0, 5.0 ),
			new Vector2D( 10.0, -5.0 ),
			new Vector2D( -10.0, -5.0 ),
			new Vector2D( -10.0, 5.0 ) ) ),

		/*
		 *  shape                 expected contour
		 *
		 *  L---------------L     2---------------1
		 *  |               |     |               |
		 *  L/C/M-----------L     3---------------0
		 */
		Arguments.of( "Test #6 - Rectangle with common corner", createClosedPath( -10.0, -5.0, 10.0, -5.0, 10.0, 5.0, -10.0, 5.0, -10.0, -5.0 ), List.of(
			new Vector2D( -10.0, -5.0 ),
			new Vector2D( 10.0, -5.0 ),
			new Vector2D( 10.0, 5.0 ),
			new Vector2D( -10.0, 5.0 ) ) ),

		/*
		 *  shape                 expected contour
		 *
		 *  L---------------L     2---------------1
		 *  |               |     |               |
		 *  L/C/M-----------L     3---------------0
		 */
		Arguments.of( "Test #6 - Rectangle with common corner", createClosedPath( -10.0, -5.0, 10.0, -5.0, 10.0, 5.0, -10.0, 5.0, -10.0, -5.0 ), List.of(
			new Vector2D( -10.0, -5.0 ),
			new Vector2D( 10.0, -5.0 ),
			new Vector2D( 10.0, 5.0 ),
			new Vector2D( -10.0, 5.0 ) ) ) );
	}

	private static Path2D createClosedPath( double... coordinates )
	{
		var path = new Path2D.Double();
		path.moveTo( coordinates[ 0 ], coordinates[ 1 ] );
		for ( int i = 2; i < coordinates.length; i += 2 )
		{
			path.lineTo( coordinates[ i ], coordinates[ i + 1 ] );
		}
		path.closePath();
		return path;
	}

	/**
	 * Helper-method for {@link #testAddPathToMesh} to assert that the actual
	 * result is the expected result.
	 *
	 * @param shape    Shape to
	 * @param expected Expected contour vertices.
	 */
	private static void assertAddPathToMesh( Shape shape, List<Vector2D> expected )
	{
		Collection<Vector2D> actual = new ArrayList<>();

		Mesh mesh = new Mesh( Mesh.WindingRule.ODD )
		{
			@Override
			public void addVertex( Vector2D location )
			{
				actual.add( location );
				super.addVertex( location );
			}
		};

		ShapeTools.addPathToMesh( mesh, shape.getPathIterator( null, 0.1 ) );

		assertEquals( expected, actual, "Shape: " + shape + "\nExpected:" + expected + "\nActual: " + actual + "\n\n" );
	}
}