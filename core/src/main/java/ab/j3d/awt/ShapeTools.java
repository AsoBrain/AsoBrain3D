/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2020 Peter S. Heijnen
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

import java.awt.*;
import java.awt.font.*;
import java.awt.geom.*;
import java.text.*;
import java.util.List;
import java.util.*;

import ab.j3d.*;
import ab.j3d.appearance.*;
import ab.j3d.geom.*;
import ab.j3d.geom.tessellator.*;
import ab.j3d.model.*;
import org.jetbrains.annotations.*;

/**
 * This class provides tools using the AsoBrain 3D toolkit with Java 2D shapes.
 *
 * @author Peter S. Heijnen
 */
public class ShapeTools
{
	/**
	 * PI / 2.
	 */
	public static final double HALF_PI = Math.PI / 2.0;

	/**
	 * Create contour(s) from a flattened {@link Shape}.
	 *
	 * @param shape            Shape whose contour(s) to create.
	 * @param flatness         Flatness used for contours.
	 * @param counterClockwise Make all contours counter-clockwise.
	 * @param keepOpenPaths    Keep open paths as contours.
	 *
	 * @return Contour(s) that were created.
	 */
	@NotNull
	public static List<Contour> createContours( @NotNull Shape shape, double flatness, boolean counterClockwise, boolean keepOpenPaths )
	{
		List<Contour> result = new ArrayList<Contour>();
		addContours( result, shape.getPathIterator( null, flatness ), counterClockwise, keepOpenPaths );
		return result;
	}

	/**
	 * Add contour(s) from a {@link PathIterator}. If {@code keepOpenPaths} is set
	 * to {@code true}, then open paths are also added, otherwise only closed paths
	 * will be retained. The closing segment of closed shapes is not included.
	 *
	 * @param contours             Collection to store contours in.
	 * @param pathIterator         Path iterator to create contour from.
	 * @param makeCounterClockwise Make all contours counter-clockwise.
	 * @param keepOpenPaths        Keep open paths as contours.
	 */
	public static void addContours( @NotNull Collection<Contour> contours, @NotNull PathIterator pathIterator, boolean makeCounterClockwise, boolean keepOpenPaths )
	{
		List<Contour.Point> points = new ArrayList<Contour.Point>();

		boolean positiveAngles = false; /* encountered positive angles */
		boolean negativeAngles = false; /* encountered negative angles */
		double totalAngle = 0.0; /* should finish at 2PI (counter-clockwise) or -2PI (clockwise) for closed non-self-intersecting shapes */

		double[] coords = new double[ 6 ];

		for (; !pathIterator.isDone(); pathIterator.next() )
		{
			int segmentType = pathIterator.currentSegment( coords );

			switch ( segmentType )
			{
				case PathIterator.SEG_MOVETO:
				{
					if ( keepOpenPaths )
					{
						int pointCount = points.size();
						if ( pointCount >= 2 )
						{
							List<Contour.Point> vertices = new ArrayList<Contour.Point>( points );
							Contour.ShapeClass shapeClass = ( pointCount == 2 ) ? Contour.ShapeClass.LINE_SEGMENT : Contour.ShapeClass.OPEN_PATH;
							contours.add( new Contour( shapeClass, vertices ) );
						}
					}

					double moveX = coords[ 0 ];
					double moveY = coords[ 1 ];
					positiveAngles = false;
					negativeAngles = false;
					totalAngle = 0.0;

					points.clear();
					points.add( new Contour.Point( moveX, moveY ) );
					break;
				}

				case PathIterator.SEG_LINETO:
				{
					int pointIndex = points.size();
					if ( pointIndex == 0 )
					{
						throw new IllegalStateException( "Line segment before move encountered" );
					}

					double nextX = coords[ 0 ];
					double nextY = coords[ 1 ];

					Contour.Point current = points.get( pointIndex - 1 );

					if ( !MathTools.almostEqual( nextX, current.x ) || !MathTools.almostEqual( nextY, current.y ) )
					{
						var next = new Contour.Point( nextX, nextY );
						points.add( next );

						if ( pointIndex >= 2 )
						{
							Contour.Point previous = points.get( pointIndex - 2 );

							double angle = Contour.getAngle( current.x - previous.x, current.y - previous.y, next.x - current.x, next.y - current.y );
							current.setAngle( angle );
							positiveAngles |= ( angle > 0.0 );
							negativeAngles |= ( angle < 0.0 );
							totalAngle += angle;
						}
					}
					break;
				}

				case PathIterator.SEG_CLOSE:
					int pointCount = points.size();
					if ( pointCount > 2 )
					{
						Contour.Point start = points.get( 0 );

						Contour.Point last = points.get( pointCount - 1 );
						if ( MathTools.almostEqual( start.x, last.x ) && MathTools.almostEqual( start.y, last.y ) )
						{
							last = points.remove( --pointCount );
						}
						else
						{
							Contour.Point previous = points.get( pointCount - 2 );

							double angle = Contour.getAngle( last.x - previous.x, last.y - previous.y, start.x - last.x, start.y - last.y );
							last.setAngle( angle );
							positiveAngles |= ( angle > 0.0 );
							negativeAngles |= ( angle < 0.0 );
							totalAngle += angle;
						}

						if ( pointCount > 2 )
						{
							Contour.Point firstEdge = points.get( 1 );

							double angle = Contour.getAngle( start.x - last.x, start.y - last.y, firstEdge.x - start.x, firstEdge.y - start.y );
							start.setAngle( angle );
							positiveAngles |= ( angle > 0.0 );
							negativeAngles |= ( angle < 0.0 );
							totalAngle += angle;

							boolean counterClockwise = ( totalAngle >= 0.0 );
							boolean reverseContour = ( makeCounterClockwise && !counterClockwise );

							List<Contour.Point> vertices;

							if ( reverseContour )
							{
								vertices = new ArrayList<Contour.Point>();
								for ( int i = pointCount; --i >= 0; )
								{
									vertices.add( points.get( i ) );
								}
								counterClockwise = !counterClockwise;
							}
							else
							{
								vertices = new ArrayList<Contour.Point>( points );
							}

							Contour.ShapeClass shapeClass = ( positiveAngles && negativeAngles ) ? counterClockwise ? Contour.ShapeClass.CCW_CONCAVE : Contour.ShapeClass.CW_CONCAVE :
							                                      ( pointCount == 3 ) ? counterClockwise ? Contour.ShapeClass.CCW_TRIANGLE : Contour.ShapeClass.CW_TRIANGLE :
							                                      ( pointCount == 4 ) ? counterClockwise ? Contour.ShapeClass.CCW_QUAD : Contour.ShapeClass.CW_QUAD :
							                                      counterClockwise ? Contour.ShapeClass.CCW_CONVEX : Contour.ShapeClass.CW_CONVEX;

							contours.add( new Contour( shapeClass, vertices ) );
						}

						points.clear();
					}
					break;

				default:
					throw new AssertionError( segmentType + "?" );
			}
		}

		if ( keepOpenPaths )
		{
			int pointCount = points.size();
			if ( pointCount >= 2 )
			{
				List<Contour.Point> vertices = new ArrayList<Contour.Point>( points );
				Contour.ShapeClass shapeClass = ( pointCount == 2 ) ? Contour.ShapeClass.LINE_SEGMENT : Contour.ShapeClass.OPEN_PATH;
				contours.add( new Contour( shapeClass, vertices ) );
				points.clear();
			}
		}
	}

	/**
	 * Flatten shape.
	 *
	 * @param shape    {@link Shape} to flatten.
	 * @param flatness Flatness to apply ({@code -1} for normal path).
	 *
	 * @return {@code true} if the specified {@code shape} contains at least one
	 *         curve (potentially, that is).
	 *
	 * @throws NullPointerException if a parameter is {@code null}.
	 */
	public static Shape flatten( Shape shape, double flatness )
	{
		if ( shape == null )
		{
			throw new IllegalArgumentException( "shape == null" );
		}

		Shape result;

		if ( containsCurves( shape ) )
		{
			PathIterator it = shape.getPathIterator( null, flatness );
			var path = new Path2D.Double( it.getWindingRule() );
			path.append( it, false );
			result = path;
		}
		else
		{
			result = shape;
		}

		return result;
	}

	/**
	 * Determine if {@link Shape} contains any curves.
	 *
	 * @param shape {@link Shape} to test.
	 *
	 * @return {@code true} if the specified {@code shape} contains at least one
	 *         curve (potentially, that is).
	 *
	 * @throws NullPointerException if a parameter is {@code null}.
	 */
	public static boolean containsCurves( Shape shape )
	{
		if ( shape == null )
		{
			throw new IllegalArgumentException( "shape == null" );
		}

		boolean result;

		if ( ( shape instanceof Line2D ) ||
		     ( shape instanceof Polygon ) ||
		     ( shape instanceof Rectangle2D ) )
		{
			result = false;
		}
		else if ( ( shape instanceof Arc2D ) ||
		          ( shape instanceof CubicCurve2D ) ||
		          ( shape instanceof Ellipse2D ) ||
		          ( shape instanceof QuadCurve2D ) ||
		          ( shape instanceof RoundRectangle2D ) )
		{
			result = true;
		}
		else
		{
			result = false;

			float[] coords = new float[ 6 ];
			for ( PathIterator i = shape.getPathIterator( null ); !result && !i.isDone(); i.next() )
			{
				switch ( i.currentSegment( coords ) )
				{
					case PathIterator.SEG_CUBICTO:
					case PathIterator.SEG_QUADTO:
						result = true;
				}
			}
		}

		return result;
	}

	/**
	 * Create tessellator for a shape. Any curves in the shape are flattened using
	 * the given flatness.
	 *
	 * @param shape    Shape to tessellate.
	 * @param flatness Maximum distance between line segments and the curves they
	 *                 approximate.
	 *
	 * @return {@link Tessellator} for the shape.
	 */
	public static Tessellator createTessellator( Shape shape, double flatness )
	{
		return new Tessellator( createTessellatorMesh( shape, flatness ) );
	}

	/**
	 * Create a mesh to tessellate. Any curves in the shape are flattened using the
	 * given flatness.
	 *
	 * @param shape    Shape to tessellate.
	 * @param flatness Maximum distance between line segments and the curves they
	 *                 approximate.
	 *
	 * @return {@link Mesh} for the shape.
	 */
	private static Mesh createTessellatorMesh( @NotNull Shape shape, double flatness )
	{
		PathIterator pathIterator = shape.getPathIterator( null, flatness );

		Mesh.WindingRule windingRule;

		switch ( pathIterator.getWindingRule() )
		{
			case PathIterator.WIND_EVEN_ODD:
				windingRule = Mesh.WindingRule.ODD;
				break;

			case PathIterator.WIND_NON_ZERO:
				windingRule = Mesh.WindingRule.NONZERO;
				break;

			default:
				throw new AssertionError( "Illegal winding rule: " + pathIterator.getWindingRule() );
		}

		var result = new Mesh( windingRule );
		addPathToMesh( result, pathIterator );
		result.finish();

		return result;
	}

	/**
	 * Add contour(s) from a {@link PathIterator}.
	 *
	 * @param mesh         Mesh to add contours to.
	 * @param pathIterator Path iterator to create contour from.
	 */
	public static void addPathToMesh( Mesh mesh, @NotNull PathIterator pathIterator )
	{
		var points = new DoubleArray();
		double[] coords = new double[ 2 ];
		double curX = 0.0;
		double curY = 0.0;

		for (; !pathIterator.isDone(); pathIterator.next() )
		{
			switch ( pathIterator.currentSegment( coords ) )
			{
				case PathIterator.SEG_MOVETO:
				{
					curX = coords[ 0 ];
					curY = coords[ 1 ];

					points.clear();
					points.add( curX );
					points.add( curY );
					break;
				}

				case PathIterator.SEG_LINETO:
				{
					double x = coords[ 0 ];
					double y = coords[ 1 ];
					if ( !MathTools.almostEqual( x, curX ) || !MathTools.almostEqual( y, curY ) )
					{
						points.add( x );
						points.add( y );
						curX = x;
						curY = y;
					}
					break;
				}

				case PathIterator.SEG_CLOSE:
				{
//					System.out.println( "SEG_CLOSE" );
					if ( points.size() > 4 )
					{
						double[] data = points.getData();
						int size = points.size();

						double prevX = points.get( size - 4 );
						double prevY = points.get( size - 3 );
						curX = points.get( size - 2 );
						curY = points.get( size - 1 );
						boolean begun = false;
						double beginX = curX;
						double beginY = curY;

						for ( int i = 0; i < size; i += 2 )
						{
							double x = data[ i ];
							double y = data[ i + 1 ];

							// add vertex for each point that is not collinear to its predecessor and successor.
							if ( isPlanar( prevX, prevY, curX, curY, x, y ) )
							{
								if ( !begun )
								{
									mesh.beginContour();
									beginX = curX;
									beginY = curY;
									begun = true;
								}
								mesh.addVertex( curX, curY );
								prevX = curX;
								prevY = curY;
							}

							curX = x;
							curY = y;
						}

						// add start segment if necessary
						if ( begun )
						{
							if ( isPlanar( prevX, prevY, curX, curY, beginX, beginY ) )
							{
								mesh.addVertex( curX, curY );
							}

							mesh.endContour();
						}
					}

					// reset to initial state
					points.clear();
					curX = 0.0;
					curY = 0.0;
					break;
				}

			}
		}
	}

	/**
	 * Test whether given three points define a plane (i.e. they are <em>not</em>
	 * collinear).
	 *
	 * @param x1 X coordinate of first point.
	 * @param y1 Y coordinate of first point.
	 * @param x2 X coordinate of second point.
	 * @param y2 Y coordinate of second point.
	 * @param x3 X coordinate of third point.
	 * @param y3 Y coordinate of third point.
	 *
	 * @return {@code true} if the three points define a plane; {@code false} if
	 *         the three points are equal or collinear.
	 */
	private static boolean isPlanar( double x1, double y1, double x2, double y2, double x3, double y3 )
	{
		double cross = ( ( x2 - x1 ) * ( y3 - y1 ) - ( y2 - y1 ) * ( x3 - x1 ) );
		return ( cross < -0.0001 ) || ( cross > 0.0001 );
	}

	/**
	 * Get shape class.
	 *
	 * @param shape Shape to classify.
	 *
	 * @return {@link Contour.ShapeClass}
	 *
	 * @throws IllegalArgumentException if parameter is {@code null}.
	 */
	public static Contour.ShapeClass getShapeClass( Shape shape )
	{
		if ( shape == null )
		{
			throw new IllegalArgumentException( "shape == null" );
		}

		Contour.ShapeClass result;

		if ( shape instanceof Rectangle2D )
		{
			Rectangle2D rectangle = (Rectangle2D)shape;

			if ( ( rectangle.getWidth() <= 0.0 ) || ( rectangle.getHeight() <= 0.0 ) )
			{
				result = Contour.ShapeClass.VOID;
			}
			else
			{
				result = Contour.ShapeClass.CCW_QUAD;
			}
		}
		else if ( shape instanceof Line2D )
		{
			Line2D line = (Line2D)shape;

			result = ( ( line.getX1() == line.getX2() ) && ( line.getY1() == line.getY2() ) ) ? Contour.ShapeClass.VOID : Contour.ShapeClass.LINE_SEGMENT;
		}
		else if ( shape instanceof Arc2D )
		{
			Arc2D arc = (Arc2D)shape;

			if ( ( arc.getWidth() <= 0.0 ) || ( arc.getHeight() <= 0.0 ) )
			{
				result = Contour.ShapeClass.VOID;
			}
			else if ( arc.getArcType() == Arc2D.OPEN )
			{
				result = Contour.ShapeClass.OPEN_PATH;
			}
			else
			{
				result = ( arc.getAngleExtent() > 0.0 ) ? Contour.ShapeClass.CW_CONVEX : Contour.ShapeClass.CCW_CONVEX;
			}
		}
		else if ( ( shape instanceof Ellipse2D ) || ( shape instanceof RoundRectangle2D ) )
		{
			RectangularShape rectangle = (RectangularShape)shape;

			if ( ( rectangle.getWidth() <= 0.0 ) || ( rectangle.getHeight() <= 0.0 ) )
			{
				result = Contour.ShapeClass.VOID;
			}
			else
			{
				result = Contour.ShapeClass.CCW_CONVEX;
			}
		}
		else
		{
			result = getShapeClass( shape.getPathIterator( null ) );
		}

		return result;
	}

	/**
	 * Get shape class from {@link PathIterator}. The iterator should be at the
	 * initial position in order to get a useful classification.
	 *
	 * @param pathIterator {@link PathIterator} to use.
	 *
	 * @return {@link Contour.ShapeClass}.
	 *
	 * @throws IllegalArgumentException if parameter is {@code null}.
	 */
	public static Contour.ShapeClass getShapeClass( PathIterator pathIterator )
	{
		Contour.ShapeClass result;

		if ( pathIterator == null )
		{
			throw new IllegalArgumentException( "pathIterator == null" );
		}

		int numberOfSegments = 0;     /* number of non-void segments */
		boolean curved = false;
		boolean positiveAngles = false; /* encountered positive angles */
		boolean negativeAngles = false; /* encountered negative angles */
		boolean multipleSubPaths = false; /* encountered multiple subpaths */

		double[] coords = new double[ 6 ];

		double moveX = 0.0;
		double moveY = 0.0;
		double previousX = 0.0;
		double previousY = 0.0;
		double currentX = 0.0;
		double currentY = 0.0;
		boolean needFirst = true;
		double firstX = 0.0;
		double firstY = 0.0;
		double totalAngle = 0.0; /* should finish at 2PI (counter-clockwise) or -2PI (clockwise) for closed non-self-intersecting shapes */

		for (; !multipleSubPaths && !pathIterator.isDone(); pathIterator.next() )
		{
			int segmentType = pathIterator.currentSegment( coords );
			int numCoords = 2;

			switch ( segmentType )
			{
				case PathIterator.SEG_MOVETO:
					multipleSubPaths = ( numberOfSegments > 0 );
					moveX = coords[ 0 ];
					moveY = coords[ 1 ];
					previousX = moveX;
					previousY = moveY;
					currentX = moveX;
					currentY = moveY;
					needFirst = true;
					break;

				case PathIterator.SEG_CUBICTO:
					numCoords += 2;
					//noinspection fallthrough
				case PathIterator.SEG_QUADTO:
					numCoords += 2;
					curved = true;
					//noinspection fallthrough
				case PathIterator.SEG_LINETO:
					for ( int i = 0; i < numCoords; i += 2 )
					{
						double nextX = coords[ i ];
						double nextY = coords[ i + 1 ];

						if ( ( nextX != currentX ) || ( nextY != currentY ) )
						{
							double angle = Contour.getAngle( currentX - previousX, currentY - previousY, nextX - currentX, nextY - currentY );
							totalAngle += angle;
							positiveAngles |= ( angle > 0.0 );
							negativeAngles |= ( angle < 0.0 );

							if ( needFirst )
							{
								firstX = nextX;
								firstY = nextY;
								needFirst = false;
							}

							previousX = currentX;
							previousY = currentY;
							currentX = nextX;
							currentY = nextY;
							numberOfSegments++;
						}
					}
					break;

				case PathIterator.SEG_CLOSE:
					double firstAngle = Contour.getAngle( moveX - currentX, moveY - currentY, firstX - moveX, firstY - moveY );
					totalAngle += firstAngle;
					positiveAngles |= ( firstAngle > 0.0 );
					negativeAngles |= ( firstAngle < 0.0 );

					if ( ( moveX != currentX ) || ( moveY != currentY ) )
					{
						double lastAngle = Contour.getAngle( currentX - previousX, currentY - previousY, moveX - currentX, moveY - currentY );
						totalAngle += lastAngle;
						positiveAngles |= ( lastAngle > 0.0 );
						negativeAngles |= ( lastAngle < 0.0 );

						previousX = currentX;
						previousY = currentY;
						currentX = moveX;
						currentY = moveY;
						numberOfSegments++;
					}
					break;

				default:
					throw new AssertionError( segmentType + "?" );
			}
		}

		if ( numberOfSegments == 0 )
		{
			result = Contour.ShapeClass.VOID;
		}
		else if ( multipleSubPaths )
		{
			result = Contour.ShapeClass.COMPLEX;
		}
		else if ( numberOfSegments == 1 )
		{
			result = Contour.ShapeClass.LINE_SEGMENT;
		}
		else
		{
			boolean closed = ( currentX == moveX ) && ( currentY == moveY );
			if ( !closed )
			{
				result = Contour.ShapeClass.OPEN_PATH;
			}
			else
			{
				if ( positiveAngles && negativeAngles )
				{
					result = ( totalAngle < 0.0 ) ? Contour.ShapeClass.CW_CONCAVE : Contour.ShapeClass.CCW_CONCAVE;
				}
				else if ( !curved && ( numberOfSegments == 3 ) )
				{
					result = negativeAngles ? Contour.ShapeClass.CW_TRIANGLE : Contour.ShapeClass.CCW_TRIANGLE;
				}
				else if ( !curved && ( numberOfSegments == 4 ) )
				{
					result = negativeAngles ? Contour.ShapeClass.CW_QUAD : Contour.ShapeClass.CCW_QUAD;
				}
				else
				{
					result = negativeAngles ? Contour.ShapeClass.CW_CONVEX : Contour.ShapeClass.CCW_CONVEX;
				}
			}
		}

		return result;
	}

	/**
	 * This utility-method calculates an approximation of an arc segment or
	 * semicircle using quadratic B&eacute;zier curves and adds it to a {@link
	 * Path2D}.
	 *
	 * @param path  Path to append arc to.
	 * @param start Start point of arc.
	 * @param end   End point of arc.
	 * @param angle Included angle in radians.
	 */
	public static void appendArcCurves( Path2D path, Point2D start, Point2D end, double angle )
	{
		appendArcCurves( path, start.getX(), start.getY(), end.getX(), end.getY(), angle );
	}

	/**
	 * This utility-method calculates an approximation of an arc segment or
	 * semicircle using quadratic B&eacute;zier curves and adds it to a {@link
	 * Path2D}.
	 *
	 * @param path   Path to append arc to.
	 * @param startX Start X coordinate of arc.
	 * @param startY Start Y coordinate of arc.
	 * @param endX   End X coordinate of arc.
	 * @param endY   End Y coordinate of arc.
	 * @param angle  Included angle in radians.
	 */
	public static void appendArcCurves( Path2D path, double startX, double startY, double endX, double endY, double angle )
	{
		double chordDeltaX = endX - startX;
		double chordDeltaY = endY - startY;
		double chordMidX = ( startX + endX ) / 2.0;
		double chordMidY = ( startY + endY ) / 2.0;
		double chordLength = Math.sqrt( chordDeltaX * chordDeltaX + chordDeltaY * chordDeltaY );

		double halfChordLength = chordLength / 2.0;
		double signedArcHeight = halfChordLength * Math.tan( angle / 4.0 );
		double signedRadius = ( halfChordLength * halfChordLength + signedArcHeight * signedArcHeight ) / ( 2.0 * signedArcHeight );
		double radius = Math.abs( signedRadius );
		double tanApothem = ( signedRadius - signedArcHeight ) / chordLength;
		double centerX = chordMidX - chordDeltaY * tanApothem;
		double centerY = chordMidY + chordDeltaX * tanApothem;

		appendArcCurves( path, centerX, centerY, radius, endX, endY, angle );
	}

	/**
	 * This utility-method calculates an approximation of an arc segment or
	 * semicircle using quadratic B&eacute;zier curves and adds it to a {@link
	 * Path2D}.
	 *
	 * <p>Information about the mathematics behind polyline bulges can be found at
	 * <a href='http://www.afralisp.net/archive/lisp/Bulges1.htm'>http://www.afralisp.net/archive/lisp/Bulges1.htm</a>
	 * (Stig Madsen 2003).
	 *
	 * <p>The implementation is based on {@link ArcIterator} (most magic is in
	 * {@link ArcIterator#btan}).
	 *
	 * @param path   Path to append arc to.
	 * @param center Center of circle on which the arc is defined.
	 * @param radius Radius of circle on which the arc is defined.
	 * @param end    End point of arc.
	 * @param extend Included angle of extend (in radians, may be negative).
	 */
	public static void appendArcCurves( Path2D path, Point2D center, double radius, Point2D end, double extend )
	{
		appendArcCurves( path, center.getX(), center.getY(), radius, end.getX(), end.getY(), extend );
	}

	/**
	 * This utility-method calculates an approximation of an arc segment or
	 * semicircle using quadratic B&eacute;zier curves and adds it to a {@link
	 * Path2D}.
	 *
	 * <p>Information about the mathematics behind polyline bulges can be found at
	 * <a href='http://www.afralisp.net/archive/lisp/Bulges1.htm'>http://www.afralisp.net/archive/lisp/Bulges1.htm</a>
	 * (Stig Madsen 2003).
	 *
	 * <p>The implementation is based on {@link ArcIterator} (most magic is in
	 * {@link ArcIterator#btan}).
	 *
	 * @param path    Path to append arc to.
	 * @param centerX Center of circle on which the arc is defined.
	 * @param centerY Center of circle on which the arc is defined.
	 * @param radius  Radius of circle on which the arc is defined.
	 * @param endX    End point of arc.
	 * @param endY    End point of arc.
	 * @param extend  Included angle of extend (in radians, may be negative).
	 */
	public static void appendArcCurves( Path2D path, double centerX, double centerY, double radius, double endX, double endY, double extend )
	{
		int segmentCount = (int)Math.ceil( Math.abs( extend ) / HALF_PI );
		if ( segmentCount > 0 )
		{
			double angleIncrement = extend / (double)segmentCount;

			double bezierSegmentLength = 4.0 / 3.0 * Math.sin( angleIncrement / 2.0 ) / ( 1.0 + Math.cos( angleIncrement / 2.0 ) );
			if ( bezierSegmentLength != 0.0 )
			{
				double currentAngle = Math.atan2( endY - centerY, endX - centerX ) - extend;
				double cos1 = Math.cos( currentAngle ) * radius;
				double sin1 = Math.sin( currentAngle ) * radius;

				for ( int i = 0; i < segmentCount; i++ )
				{
					currentAngle += angleIncrement;
					double cos2 = Math.cos( currentAngle ) * radius;
					double sin2 = Math.sin( currentAngle ) * radius;

					double p1x = centerX + cos1 - bezierSegmentLength * sin1;
					double p1y = centerY + sin1 + bezierSegmentLength * cos1;
					double p2x = centerX + cos2 + bezierSegmentLength * sin2;
					double p2y = centerY + sin2 - bezierSegmentLength * cos2;
					double p3x = centerX + cos2;
					double p3y = centerY + sin2;

					if ( i == segmentCount - 1 )
					{
						path.curveTo( p1x, p1y, p2x, p2y, endX, endY );
					}
					else
					{
						path.curveTo( p1x, p1y, p2x, p2y, p3x, p3y );
					}

					cos1 = cos2;
					sin1 = sin2;
				}
			}
		}
	}

	/**
	 * Convert {@link Shape} to a friendly but short string format.
	 *
	 * @param shape {@link Shape} to convert.
	 *
	 * @return Friendly but short string.
	 */
	public static String toShortFriendlyString( Shape shape )
	{
		String result;

		NumberFormat df = NumberFormat.getNumberInstance( Locale.US );
		df.setGroupingUsed( false );
		df.setMinimumFractionDigits( 0 );
		df.setMaximumFractionDigits( 2 );

		if ( shape instanceof Line2D )
		{
			Line2D line = (Line2D)shape;
			result = "Line2D( p1:[" + df.format( line.getX1() ) +
			         ',' + df.format( line.getY1() ) +
			         "], p2:[" + df.format( line.getX2() ) +
			         ',' + df.format( line.getY2() ) + "] )";
		}
		else if ( shape instanceof Rectangle2D )
		{
			Rectangle2D rectangle = (Rectangle2D)shape;
			result = "Rectangle2D( x:" + df.format( rectangle.getX() ) +
			         ", y:" + df.format( rectangle.getY() ) +
			         ", w:" + df.format( rectangle.getWidth() ) +
			         ", h:" + df.format( rectangle.getHeight() ) + " )";
		}
		else
		{
			var sb = new StringBuilder();
			sb.append( shape );
			sb.append( " : " );

			double[] coords = new double[ 6 ];
			boolean empty = true;

			for ( PathIterator pathIterator = shape.getPathIterator( null ); !pathIterator.isDone(); pathIterator.next() )
			{
				if ( empty )
				{
					sb.append( "path {" );
					empty = false;
				}
				else
				{
					sb.append( ", " );
				}

				switch ( pathIterator.currentSegment( coords ) )
				{
					case PathIterator.SEG_LINETO:
						sb.append( "LINE[" );
						sb.append( df.format( coords[ 0 ] ) );
						sb.append( ',' );
						sb.append( df.format( coords[ 1 ] ) );
						sb.append( ']' );
						break;

					case PathIterator.SEG_MOVETO:
						sb.append( "START[" );
						sb.append( df.format( coords[ 0 ] ) );
						sb.append( ',' );
						sb.append( df.format( coords[ 1 ] ) );
						sb.append( ']' );
						break;

					case PathIterator.SEG_CLOSE:
						sb.append( "CLOSE" );
						break;

					case PathIterator.SEG_QUADTO:
						sb.append( "QUAD[" );
						sb.append( df.format( coords[ 2 ] ) );
						sb.append( ',' );
						sb.append( df.format( coords[ 3 ] ) );
						sb.append( "](p1=[" );
						sb.append( df.format( coords[ 0 ] ) );
						sb.append( ',' );
						sb.append( df.format( coords[ 1 ] ) );
						sb.append( "])" );
						break;

					case PathIterator.SEG_CUBICTO:
						sb.append( "CUBIC[" );
						sb.append( df.format( coords[ 4 ] ) );
						sb.append( ',' );
						sb.append( df.format( coords[ 5 ] ) );
						sb.append( "](p1=[" );
						sb.append( df.format( coords[ 0 ] ) );
						sb.append( ',' );
						sb.append( df.format( coords[ 1 ] ) );
						sb.append( "],p2=[" );
						sb.append( df.format( coords[ 2 ] ) );
						sb.append( ',' );
						sb.append( df.format( coords[ 3 ] ) );
						sb.append( "])" );
						break;

					default:
						sb.append( "unknown segment" );
				}
			}

			if ( empty )
			{
				sb.append( "empty path" );
			}
			else
			{
				sb.append( " }" );
			}

			result = sb.toString();
		}

		return result;
	}

	/**
	 * Add extruded shape without caps.
	 *
	 * @param objectBuilder 3D object builder.
	 * @param shape         Shape to add.
	 * @param extrusion     Extrusion vector (control-point displacement).
	 * @param transform     Transform to apply.
	 * @param uvMap         Provides UV coordinates.
	 * @param appearance    Appearance specification to use for shading.
	 * @param flipTexture   Whether the side texture direction is flipped.
	 * @param flatness      Flatness to use.
	 * @param twoSided      Flag to indicate if extruded faces are two-sided.
	 * @param flipNormals   If {@code true}, normals are flipped to point in the
	 *                      opposite direction.
	 * @param smooth        Shape is smooth.
	 *
	 * @throws IllegalArgumentException if the shape is not extruded along the
	 * z-axis.
	 */
	public static void addExtrudedShape( Object3DBuilder objectBuilder, @NotNull Shape shape, double flatness, @NotNull Vector3D extrusion, @NotNull Matrix3D transform, @Nullable Appearance appearance, @Nullable UVMap uvMap, boolean flipTexture, boolean twoSided, boolean flipNormals, boolean smooth )
	{
		List<Contour> contours = createContours( shape, flatness, true, true );
		objectBuilder.addExtrudedShape( contours, extrusion, transform, appearance, uvMap, flipTexture, twoSided, flipNormals, smooth );
	}

	/**
	 * Add text.
	 *
	 * @param objectBuilder    3D object builder.
	 * @param transform        Transforms text to the object being build.
	 * @param text             Text to add.
	 * @param font             Font to use.
	 * @param scale            To apply to the font.
	 * @param alignX           X alignment (0=left, 0.5=left, 1=right).
	 * @param alignY           Y alignment (0=baseline, 0.5=center, 1=ascent).
	 * @param alignZ           Z alignment (0=below, 0.5=center, 1=on top).
	 * @param extrusion        Extrusion along Z-axis.
	 * @param flatness         Flatness to use for curves.
	 * @param topAppearance    Appearance for top surface.
	 * @param topMap           UV map for top surface.
	 * @param bottomAppearance Appearance for bottom surface.
	 * @param bottomMap        UV map for bottom surface.
	 * @param sideAppearance   Appearance for side surfaces.
	 * @param sideMap          UV map for side surfaces.
	 */
	public static void addText( Object3DBuilder objectBuilder, Matrix3D transform, String text, Font font, double scale, double alignX, double alignY, double alignZ, double extrusion, double flatness, Appearance topAppearance, BoxUVMap topMap, Appearance bottomAppearance, BoxUVMap bottomMap, Appearance sideAppearance, BoxUVMap sideMap )
	{
		GlyphVector glyphVector = font.createGlyphVector( new FontRenderContext( null, false, true ), text );
		Rectangle2D visualBounds = glyphVector.getVisualBounds();

		double x = -visualBounds.getMinX() - alignX * visualBounds.getWidth();
		double y = visualBounds.getMaxY() - alignY * visualBounds.getHeight();
		double z = -alignZ * extrusion;

		Matrix3D glyphTransform = Matrix3D.multiply( scale, 0.0, 0.0, scale * x, 0.0, -scale, 0.0, scale * y, 0.0, 0.0, -scale, scale * z, transform );
		var extrusionVector = new Vector3D( 0.0, 0.0, -extrusion );
		Tessellator outlineTessellator = createTessellator( glyphVector.getOutline(), flatness );
		objectBuilder.addExtrudedShape( outlineTessellator, extrusionVector, true, glyphTransform, true, topAppearance, topMap, false, true, bottomAppearance, bottomMap, false, true, sideAppearance, sideMap, false, false, false, true );
	}
}
