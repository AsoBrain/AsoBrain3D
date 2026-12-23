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
package ab.j3d.awt.view.java2d;

import java.util.*;

import ab.j3d.*;
import ab.j3d.geom.*;
import ab.j3d.model.*;
import ab.j3d.view.*;

/**
 * This class manages a render queue that can be used by a 3D render engine. It
 * has the following features:
 * <dl>
 *   <dt>Manage a queue of 'to be rendered' objects.</dt>
 *   <dd>
 *     This is the core function of this class. The queue is filled based on
 *     the contents of a view and updated whenever the view changes. The render
 *     engine takes the queue contents and renders them on the output device.
 *     <br /><br />Methods: {@link #enqueueObject}.
 *   </dd>
 *   <dt>Provide a mechanism to reuse objects in the queue.</dt>
 *   <dd>
 *     Objects in the queue may require considerable memory but have a short
 *     life cycle (it ends whenever the view volume or its contents change).
 *     To improve performance a lightweight mechanism to reuse such objects
 *     is needed. This should also allow the use of more complex or memory
 *     consuming temporary objects.
 *     <br /><br />Methods: {@link #allocatePolygon}, {@link #releasePolygon}.
 *   </dd>
 *   </dd>
 * </dl>
 *
 * @author  Peter S. Heijnen
 * @version $Revision$ $Date$
 */
public class RenderQueue
{
	/**
	 * Indicates a polygon is in front of another. Used in {@link #compare}.
	 *
	 * @see #compare
	 */
	public static final int IN_FRONT     = 0;

	/**
	 * Indicates a polygon is in behind another. Used in {@link #compare}.
	 *
	 * @see #compare
	 */
	public static final int BEHIND       = 1;

	/**
	 * Indicates a polygon intersects with another. Used in {@link #compare}.
	 *
	 * @see #compare
	 */
	public static final int INTERSECTING = 2;

	/**
	 * Indicates a polygon is coplanar to another. Used in {@link #compare}.
	 *
	 * @see #compare
	 */
	public static final int COPLANAR     = 3;

	/**
	 * List of queued polygons. If sorted, they shall be sorted in rear-to-front
	 * ordering.
	 */
	final List<RenderedPolygon> queue;

	/**
	 * List of {@link List} instances containing freed objects. The index in the
	 * list is the number of vertices in the freed polygon Index minus 1.
	 * Elements are created on-demand (inialized to <code>null</code>).
	 */
	final List<List<RenderedPolygon>> freeLists;

	/**
	 * Construct new render queue.
	 */
	public RenderQueue()
	{
		queue = new ArrayList<RenderedPolygon>( 64 );
		freeLists = new ArrayList<List<RenderedPolygon>>( 4 );
	}

	/**
	 * Clear contents of queue.
	 */
	public void clearQueue()
	{
		for ( int i = queue.size() ; --i >= 0 ; )
		{
			releasePolygon( queue.get( i ) );
		}

		queue.clear();
	}

	/**
	 * Add 3D object to queue.
	 *
	 * @param   projector           Projects view coordinates on image plate pixels.
	 * @param   backfaceCulling     Prevent backfaces from being rendered.
	 * @param   object2view         Transformation from object to view space.
	 * @param   object              Object to add to queue.
	 */
	public void enqueueObject( Projector projector, boolean backfaceCulling, Matrix3D object2view, Object3D object )
	{
		int imageWidth  = projector.getImageWidth();
		int imageHeight = projector.getImageHeight();

		for ( FaceGroup faceGroup : object.getFaceGroups() )
		{
			for ( Face3D face : faceGroup.getFaces() )
			{
				Tessellation tessellation = face.getTessellation();

				for ( TessellationPrimitive primitive : tessellation.getPrimitives() )
				{
					int[] triangles = primitive.getTriangles();
					for ( int i = 0; i < triangles.length; i += 3 )
					{
						RenderedPolygon polygon = allocatePolygon( 3 );
						polygon.initialize( object2view, projector, object, faceGroup, face, new int[] { triangles[ i ], triangles[ i + 1], triangles[ i + 2 ] } );

						if ( polygon.inViewVolume( imageWidth, imageHeight ) && // View volume culling
						     ( !backfaceCulling || face.isTwoSided() || !polygon.isBackface() ) ) // Backface removal
						{
							enqueuePolygon( polygon );
						}
						else
						{
							releasePolygon( polygon );
						}
					}
				}
			}
		}
	}

	/**
	 * Add polygon to queue.
	 *
	 * @param   polygon     Polygon to enqueue.
	 */
	public void enqueuePolygon( RenderedPolygon polygon )
	{
		boolean stop = false;

		if ( queue.isEmpty() )
		{
			queue.add( polygon );
			stop = true;
		}

		double z = polygon.minViewZ;
		for ( int pointer = 0 ; pointer < queue.size() && !stop ; pointer++ )
		{
			RenderedPolygon other = queue.get( pointer );
			double otherZ = other.minViewZ;

			if ( otherZ > z )
			{
				queue.add( pointer, polygon );
				stop = true;
			}
		}

		if ( !stop )
		{
			queue.add( queue.size(), polygon);
		}
	}

	/**
	 * Method for debugging purposes. Should be removed when the RenderQueue
	 * works properly. This methods sorts the {@link List} of
	 * {@link RenderedPolygon}s given to it, based on insertion sort.
	 *
	 * @param   tempQueue   {@link List} of {@link RenderedPolygon}s to sort.
	 *
	 * @return  Sorted version of the {@link List}.
	 */
	public static List<RenderedPolygon> sortPolygonList( List<RenderedPolygon> tempQueue )
	{
		List<RenderedPolygon> result = new ArrayList<RenderedPolygon>( tempQueue.size() );

		for ( RenderedPolygon polygon : tempQueue )
		{
			boolean stop = false;

			if ( result.isEmpty() )
			{
				result.add( polygon );
				stop = true;
			}

			double z = polygon.minViewZ;
			for ( int pointer = 0 ; pointer < result.size() && !stop ; pointer++ )
			{
				RenderedPolygon other = result.get( pointer );
				double otherZ = other.minViewZ;

				if ( otherZ > z )
				{
					result.add( pointer, polygon );
					stop = true;
				}
			}

			if ( !stop )
			{
				result.add( result.size(), polygon);
			}
		}

		return result;
	}

	/**
	 * Get unsorted list of polygons in queue.
	 *
	 * @return  Sorted list of polygons in queue.
	 */
	public RenderedPolygon[] getUnsortedQueue()
	{
		return queue.toArray( new RenderedPolygon[ queue.size() ] );
	}

	/**
	 * Get sorted list of polygons in queue.
	 *
	 * @return  Sorted list of polygons in queue.
	 */
	public RenderedPolygon[] getQueuedPolygons()
	{
		List<RenderedPolygon> queue = this.queue;

//		System.out.print( "Temp queue order: " );
//		for( int i = 0 ; i < queue.size() ; i++ )
//		{
//			RenderedPolygon p = (RenderedPolygon)queue.get( i );
//			System.out.print( p._name + " " );
//		}
//		System.out.println( " " );

		queue = sortQueue( queue );
//		queue = sortPolygonList( queue );
//		queue = sortQueue( queue );

//		System.out.print( "Final queue order: " );
//		for( int i = 0 ; i < queue.size() ; i++ )
//		{
//			RenderedPolygon p = (RenderedPolygon)queue.get( i );
//			System.out.print( p._name + " " );
//		}
//		System.out.println( " " );

		return queue.toArray( new RenderedPolygon[ queue.size() ] );
	}

	/**
	 * Method for debugging purposes. Contents of this method should be moved to
	 * {@link #getQueuedPolygons} when the {@link RenderQueue} works properly.
	 * This method sorts the {@link RenderedPolygon}s in a given {@link List},
	 * calling the {@link #order} method for each.
	 *
	 * @param   queue   {@link List} with the {@link RenderedPolygon}s to be
	 *                  sorted.
	 *
	 * @return  Sorted list of polygons in queue.
	 *
	 * @see     #order
	 */
	public List<RenderedPolygon> sortQueue( List<RenderedPolygon> queue )
	{
		List<RenderedPolygon> result = new ArrayList<RenderedPolygon>( queue.size() + ( queue.size() / 3 ) );
		var tempQueue = new ArrayList<RenderedPolygon>( queue );

		int i = 0;
		while ( i < tempQueue.size() )
		{
			for ( i = 0 ; i < tempQueue.size() ; i++ )
			{
				RenderedPolygon p = tempQueue.get( i );
				if ( p != null )
				{
//					out.writeln( "Ordering polygon " + p._name );
//					out.writeln( "{" );
//					out.indentIn();
					order( p, tempQueue, result, new ArrayList<RenderedPolygon>( 5 ) );
//					out.indentOut();
//					out.writeln( "}" );
					break;
				}
			}
		}

		return result;
	}

	/**
	 * Moves {@link RenderedPolygon} <code>poly</code> from the temporary queue
	 * of polygons (<code>tempQueue</code>) to the right position in the result
	 * queue (<code>finalQueue</code>). This method compares <code>poly</code>
	 * to all other {@link RenderedPolygon}s in <code>tempQueue</code> to see if
	 * it really is the {@link RenderedPolygon} furthest from the camera. If it
	 * is, it's reference in <code>tempQueue</code> is set to <code>null</code>
	 * and the polygon is added to <code>finalQueue</code>. If it is not
	 * furthest from the camera, the {@link RenderedPolygon} that lies behind it
	 * will be ordered first (by recursively calling this method for the other
	 * {@link RenderedPolygon}).
	 * <p>
	 * Although it is not absolutely necessary, it is recommended to sort the
	 * polygons in <code>tempQueue</code> by z-depth before ordering any
	 * polygons.
	 * <p>
	 * Note that this method does not work as it should at the moment. The
	 * biggest problem is that cycle detection isn't working properly. This
	 * causes either an infinite loop or some polygons are not sorted properly.
	 *
	 * @param   poly            {@link RenderedPolygon} to put in the final
	 *                          queue.
	 * @param   tempQueue       {@link List} holding the
	 *                          {@link RenderedPolygon}s still to be sorted.
	 *                          This {@link List} may contain <code>null</code>
	 *                          references to indicate the polygon at that
	 *                          location has already been sorted into the final
	 *                          queue.
	 * @param   finalQueue      {@link List} holding the
	 *                          {@link RenderedPolygon}s that have already been
	 *                          sorted.
	 * @param   polygonStack    {@link List} of all polygons that were being
	 *                          sorted but needed to recursively call this
	 *                          method because another polygon lay behind them.
	 *                          Used for cycle detection.
	 */
	private void order( RenderedPolygon poly, List<RenderedPolygon> tempQueue, List<RenderedPolygon> finalQueue, List<RenderedPolygon> polygonStack )
	{
		RenderedPolygon polygon = poly;
		int queueIndex = tempQueue.indexOf( polygon );

		/**
		 * Walk through the temporary queue to test this polygon with all others
		 * still in that queue.
		 */
		for ( int i = 0 ; i < tempQueue.size() ; i++ )
		{
			/**
			 * Check if there is a polygon at this place in the queue. If there
			 * is only null the polygon at that location has already been sorted
			 * into the final queue.
			 */
			Object object = tempQueue.get( i );
			if ( ( object != null ) && ( object != polygon ) )
			{
				RenderedPolygon other = (RenderedPolygon)object;

//				out.write( "Comparing with polygon " + other._name + " --- " );
				/**
				 * Comparing the polygons for an overlap in the z direction, x
				 * direction or y direction. If there is no overlap, there is no
				 * need for any sorting and the next polygon can be tested.
				 */
				if ( other.minViewZ < polygon.maxViewZ )
				{
					if ( other.minImageX < polygon.maxImageX && other.maxImageX > polygon.minImageX )
					{
						if ( other.minImageY < polygon.maxImageY && other.maxImageY > polygon.minImageY )
						{
							/**
							 * If there is an overlap, the two polygons are
							 * compared to eachother.
							 */
							int relation = -1;
							int compared = compare( polygon, other );

							if ( compared == IN_FRONT )
							{
								relation = IN_FRONT;
							}
							else if ( compared == INTERSECTING )
							{
//								out.write( " intersection between the polygons, comparing again --- " );
								/**
								 * If there is an intersection, the polygons need to be
								 * tested again, but now swapped. See javadoc for compare
								 * for an expanation.
								 */
								compared = compare( other, polygon );

								if ( compared == BEHIND )
								{
									relation = IN_FRONT;
								}
								else if ( compared == INTERSECTING )
								{
									relation = INTERSECTING;
								}
							}


							if ( relation == IN_FRONT )
							{
								/**
								 * If the polygon is in front of the other polygon,
								 * the other needs to be sorted first. This polygon
								 * is added to the stack, and removed from the stack
								 * once sorting is complete.
								 */
								if ( polygonStack.contains( other ) )
								{
//									out.writeln( "this polygon is in front of the other, but " + other._name + " is already on the stack." );
								}
								else
								{
//									out.writeln( "this polygon is in front of the other. Sorting " + other._name + " first " );
//									out.writeln( "{" );
//									out.indentIn();
									polygonStack.add( polygon );
									order( other, tempQueue, finalQueue, polygonStack );
									polygonStack.remove( polygon );
//									out.indentOut();
//									out.writeln( "}" );
								}
							}

							/**
							 * If the two polygons intersect, the polygon is clipped.
							 * The part furthest away from the camera is used to continue
							 * sorting, the other part is added to the temporary queue
							 * (using insertion sort)
							 */
							if ( relation == INTERSECTING )
							{
								RenderedPolygon[] clipped = clip( polygon, other );
								RenderedPolygon clip;

								if ( clipped[ 0 ].minViewZ == polygon.minViewZ )
								{
									polygon = clipped[ 0 ];
									clip = clipped[ 1 ];
								}
								else
								{
									polygon = clipped[ 1 ];
									clip = clipped[ 0 ];
								}

								double z = clip.minViewZ;
								boolean stop = false;
								for ( int pointer = 0; pointer < tempQueue.size() && !stop ; pointer++ )
								{
									if ( tempQueue.get( pointer ) != null )
									{
										RenderedPolygon rp = tempQueue.get( pointer );
										if ( rp.minViewZ > z )
										{
											tempQueue.add( pointer, clip );
											stop = true;
										}
									}
								}

								if ( !stop )
								{
									tempQueue.add( tempQueue.size(), clip );
								}

//								out.writeln( "clipping polygons. This is now " + polygon._name );
							}
							else
							{
//								out.writeln( "this polygon is behind or parallel to the other, continuing sorting" );
							}

						}
						else
						{
//							out.writeln( "no overlap in y. ( Polygon minY " + polygon._minY + ", maxY " + polygon._maxY+ " ) ( Other minY " + other._minY+ ", maxY " + other._maxY+ " )" );
						}
					}
					else
					{
//						out.writeln( "no overlap in x. ( Polygon minX " + polygon._minX + ", maxX " + polygon._maxX+ " ) ( Other minX " + other._minX+ ", maxX " + other._maxX+ " )" );
					}
				}
				else
				{
//					out.writeln( "no overlap in z. ( Polygon minZ " + polygon._minZ + ", maxZ " + polygon._maxZ+ " ) ( Other minZ " + other._minZ+ ", maxZ " + other._maxZ+ " )" );
				}
			}

		}
		/**
		 * Finally, after the polygon has been tested against all other polygons
		 * in the temporary queue, it is safe to add it to the final queue.
		 */
//		out.writeln( "done sorting, adding polygon." );
		finalQueue.add( polygon );
		tempQueue.set( queueIndex, null );
	}

	/**
	 * Compares two {@link RenderedPolygon}s with eachother. The result is one
	 * of {@link #IN_FRONT}, {@link #BEHIND}, {@link #INTERSECTING} or
	 * {@link #COPLANAR}, indicating where <code>polygon</code> is in relation
	 * to <code>other</code>. Please note that {@link #INTERSECTING} does not
	 * necessarily mean both polygons intersect, it simply means that the
	 * vertices of <code>polygon</code> are on both sides of a plane parallel to
	 * <code>other</code>. To test wether they really intersect, it is necessary
	 * to compare the two again, but now with <code>polygon</code> and
	 * <code>other</code> interchanged.
	 *
	 * @param   polygon     {@link RenderedPolygon} to test
	 * @param   other       {@link RenderedPolygon} to test against.
	 *
	 * @return  Where <code>polygon</code> is in relation to <code>other</code>.
	 *          One of {@link #IN_FRONT}, {@link #BEHIND}, {@link #INTERSECTING}
	 *          or {@link #COPLANAR}.
	 *
	 * @see     #IN_FRONT
	 * @see     #BEHIND
	 * @see     #INTERSECTING
	 * @see     #COPLANAR
	 */
	public static int compare( RenderedPolygon polygon, RenderedPolygon other )
	{
		boolean  behind      = false;
		boolean  inFront     = false;

		int      vertexCount = polygon.vertexCount;
		double[] xCoords     = polygon.viewX;
		double[] yCoords     = polygon.viewY;
		double[] zCoords     = polygon.viewZ;

		double  planeNormalX  = other.planeNormalX;
		double  planeNormalY  = other.planeNormalY;
		double  planeNormalZ  = other.planeNormalZ;
		double  planeDistance = other.planeConstant;
		boolean backface      = other.backface;

		for ( int vertex = 0 ; vertex < vertexCount ; vertex++ )
		{
			double distanceToPlane = Vector3D.dot( planeNormalX, planeNormalY, planeNormalZ, xCoords[ vertex ], yCoords[ vertex ], zCoords[ vertex ] ) - planeDistance;
			behind  = behind  || ( distanceToPlane < -0.001 );
			inFront = inFront || ( distanceToPlane >  0.001 );

			if ( behind && inFront )
			{
				break;
			}
		}

		return behind ? inFront ? INTERSECTING : backface ? IN_FRONT : BEHIND
		              : inFront ?                backface ? BEHIND   : IN_FRONT : COPLANAR;
	}

	/**
	 * Compare a specified point to the plane of a specified {@link RenderedPolygon}.
	 *
	 * @param   plane   Plane to compare point with.
	 * @param   point   Point to compare with the plane.
	 *
	 * @return  Relation of point to plane ({@link #IN_FRONT}, {@link #BEHIND},
	 *          or {@link #COPLANAR} ).
	 */
	public static int compare( RenderedPolygon plane, Vector3D point )
	{
		double distanceToPlane = Vector3D.dot( plane.planeNormalX, plane.planeNormalY, plane.planeNormalZ, point.x, point.y, point.z ) - plane.planeConstant;
		return ( distanceToPlane >  0.001 ) ? BEHIND :
		       ( distanceToPlane < -0.001 ) ? IN_FRONT : COPLANAR;
	}

	/**
	 * Clips {@link RenderedPolygon} <code>polygon</code> into two polygons,
	 * clipping at the plane of <code>cuttingPlane</code>. The result is an
	 * array containing the two new {@link RenderedPolygon}s.
	 *
	 * @param polygon       {@link RenderedPolygon} to clip.
	 * @param cuttingPlane  {@link RenderedPolygon} to clip at.
	 *
	 * @return  An array containing the two new {@link RenderedPolygon}s.
	 */
	public RenderedPolygon[] clip( RenderedPolygon polygon, RenderedPolygon cuttingPlane )
	{
		/**
		 * Setup variables to be used.
		 */
		double   cuttingD    = cuttingPlane.planeConstant;
		int      vertexCount = polygon.vertexCount;
		double[] xCoords     = polygon.viewX;
		double[] yCoords     = polygon.viewY;
		double[] zCoords     = polygon.viewZ;
		int[]    projectedX  = polygon.projectedX;
		int[]    projectedY  = polygon.projectedY;

		int frontCount = 0;
		int backCount = 0;
		double[] frontX = new double[ vertexCount + 2 ];
		double[] frontY = new double[ vertexCount + 2 ];
		double[] frontZ = new double[ vertexCount + 2 ];
		double[]  backX = new double[ vertexCount + 2 ];
		double[]  backY = new double[ vertexCount + 2 ];
		double[]  backZ = new double[ vertexCount + 2 ];

		int[] frontProjX = new int[ vertexCount + 2 ];
		int[] frontProjY = new int[ vertexCount + 2 ];
		int[]  backProjX = new int[ vertexCount + 2 ];
		int[]  backProjY = new int[ vertexCount + 2 ];

		double cuttingNX = cuttingPlane.planeNormalX;
		double cuttingNY = cuttingPlane.planeNormalY;
		double cuttingNZ = cuttingPlane.planeNormalZ;

		int lastIndex = vertexCount - 1;
		double lastX     =    xCoords[ lastIndex ];
		double lastY     =    yCoords[ lastIndex ];
		double lastZ     =    zCoords[ lastIndex ];
		int    lastProjX = projectedX[ lastIndex ];
		int    lastProjY = projectedY[ lastIndex ];
		double lastDot   = Vector3D.dot( cuttingNX, cuttingNY, cuttingNZ, lastX, lastY, lastZ );

		/**
		 * Iterate through all vertices of the plane
		 */
		for ( int vertex = 0 ; vertex < vertexCount ; vertex++ )
		{
			/**
			 * The plane constant of a plane is the result of the equation
			 * N . P = x, where N is the plane normal and P is any point on the
			 * plane. Substituting P for another point in the 3d world, for
			 * example a vertex of another polygon, can indicate wether this
			 * vertex is in front ( x < constant) or behind ( x > constant) the
			 * plane.
			 */
			double x     =    xCoords[ vertex ];
			double y     =    yCoords[ vertex ];
			double z     =    zCoords[ vertex ];
			int    projX = projectedX[ vertex ];
			int    projY = projectedY[ vertex ];
			double dot   = Vector3D.dot( cuttingNX, cuttingNY, cuttingNZ, x, y, z );

			/**
			 * If this vertex is on one side of the plane and the previous
			 * vertex on the other, the intersection point must be calculated
			 * and added to both sides.
			 */
			if ( ( dot > cuttingD && lastDot < cuttingD )
			  || ( dot < cuttingD && lastDot > cuttingD ) )
			{
				/**
				 * For an explanation of this piece of math, read: http://astronomy.swin.edu.au/~pbourke/geometry/planeline/
				 */
				double u = ( ( cuttingNX *   lastX )     + ( cuttingNY *   lastY )     + ( cuttingNZ *   lastZ )     - cuttingD )
				                                                        /
				                   ( cuttingNX * ( lastX - x ) +   cuttingNY * ( lastY - y ) +   cuttingNZ * ( lastZ - z ) );

				if ( u < -0.001 || u > 1.001 )
				{
					System.err.println( "cuttingNormal: " + Vector3D.toFriendlyString( new Vector3D( cuttingNX, cuttingNY, cuttingNZ ) ) + " - cuttingD: " + cuttingD );
					System.err.println( "Last: coordinates: (" + (int)lastX + ',' + (int)lastY + ',' + (int)lastZ + ") - dot: " + lastDot );
					System.err.println( "Current: coordinates: (" + (int)x + ',' + (int)y + ',' + (int)z + ")  - dot: " + dot );

					throw new IllegalStateException( "Error! Trying to cut a line that does not intersect the cutting plane (u=" + u ); //+ ", u1=" + u1 + ')' );
				}

				double cutX     = lastX + u * ( x - lastX );
				double cutY     = lastY + u * ( y - lastY );
				double cutZ     = lastZ + u * ( z - lastZ );
				int    cutProjX = (int)( (double)lastProjX + u * (double)( projX - lastProjX ) );
				int    cutProjY = (int)( (double)lastProjY + u * (double)( projY - lastProjY ) );

				frontX[ frontCount ]     = cutX;
				frontY[ frontCount ]     = cutY;
				frontZ[ frontCount ]     = cutZ;
				frontProjX[ frontCount ] = cutProjX;
				frontProjY[ frontCount ] = cutProjY;
				frontCount++;

				backX[ backCount ]     = cutX;
				backY[ backCount ]     = cutY;
				backZ[ backCount ]     = cutZ;
				backProjX[ backCount ] = cutProjX;
				backProjY[ backCount ] = cutProjY;
				backCount++;
			}
			/**
			 * If the point is on the front side, add it to the front.
			 */
			if ( dot >= cuttingD )
			{
				frontX[ frontCount ]     = x;
				frontY[ frontCount ]     = y;
				frontZ[ frontCount ]     = z;
				frontProjX[ frontCount ] = projX;
				frontProjY[ frontCount ] = projY;
				frontCount++;
			}
			/**
			 * Same thing for the back side.
			 */
			if ( dot <= cuttingD )
			{
				backX[ backCount ]     = x;
				backY[ backCount ]     = y;
				backZ[ backCount ]     = z;
				backProjX[ backCount ] = projX;
				backProjY[ backCount ] = projY;
				backCount++;
			}

			lastDot   = dot;
			lastX     = x;
			lastY     = y;
			lastZ     = z;
			lastProjX = projX;
			lastProjY = projY;
		}

		/**
		 * Finally create the two new polygons.
		 */
//		System.out.println( "Frontcount: " + frontVertexCount + "  - backcount: " + backVertexCount );
		var front = new RenderedPolygon( frontCount );
		double minZ = Double.MAX_VALUE;
		double maxZ = Double.MIN_VALUE;
		int    minX = Integer.MAX_VALUE;
		int    maxX = Integer.MIN_VALUE;
		int    minY = Integer.MAX_VALUE;
		int    maxY = Integer.MIN_VALUE;
		for ( int i = 0 ; i < frontCount ; i++ )
		{
			front.viewX[ i ] = frontX[ i ];
			front.viewY[ i ] = frontY[ i ];
			front.viewZ[ i ] = frontZ[ i ];

			int projX = frontProjX[ i ];
			int projY = frontProjY[ i ];
			front.projectedX[ i ] = projX;
			front.projectedY[ i ] = projY;

			double vertexZ = frontZ[ i ];
			minZ = vertexZ < minZ ? vertexZ : minZ;
			maxZ = vertexZ > maxZ ? vertexZ : maxZ;
			minX = projX   < minX ? projX   : minX;
			maxX = projX   > maxX ? projX   : maxX;
			minY = projY   < minY ? projY   : minY;
			maxY = projY   > maxY ? projY   : maxY;
		}
		front.minViewZ = minZ;
		front.maxViewZ = maxZ;
		front.minImageX = minX;
		front.maxImageX = maxX;
		front.minImageY = minY;
		front.maxImageY = maxY;
		front.object              = polygon.object;
		front.planeConstant       = polygon.planeConstant;
		front.planeNormalX        = polygon.planeNormalX;
		front.planeNormalY        = polygon.planeNormalY;
		front.planeNormalZ        = polygon.planeNormalZ;
		front.backface            = polygon.backface;
		front.appearance = polygon.appearance;
		front.name                = polygon.name + "_front";

		var back = new RenderedPolygon( backCount );
		minZ = Double.MAX_VALUE;
		maxZ = Double.MIN_VALUE;
		minX = Integer.MAX_VALUE;
		maxX = Integer.MIN_VALUE;
		minY = Integer.MAX_VALUE;
		maxY = Integer.MIN_VALUE;
		for ( int i = 0 ; i < backCount ; i++ )
		{
			back.viewX[ i ] = backX[ i ];
			back.viewY[ i ] = backY[ i ];
			back.viewZ[ i ] = backZ[ i ];

			int projX = backProjX[ i ];
			int projY = backProjY[ i ];
			back.projectedX[ i ] = projX;
			back.projectedY[ i ] = projY;

			double vertexZ = backZ[ i ];
			minZ = vertexZ < minZ ? vertexZ : minZ;
			maxZ = vertexZ > maxZ ? vertexZ : maxZ;
			minX = projX   < minX ? projX   : minX;
			maxX = projX   > maxX ? projX   : maxX;
			minY = projY   < minY ? projY   : minY;
			maxY = projY   > maxY ? projY   : maxY;
		}
		back.minViewZ = minZ;
		back.maxViewZ = maxZ;
		back.minImageX = minX;
		back.maxImageX = maxX;
		back.minImageY = minY;
		back.maxImageY = maxY;
		back.object = polygon.object;
		back.planeConstant = polygon.planeConstant;
		back.planeNormalX = polygon.planeNormalX;
		back.planeNormalY = polygon.planeNormalY;
		back.planeNormalZ = polygon.planeNormalZ;
		back.backface = polygon.backface;
		back.appearance = polygon.appearance;
		back.name = polygon.name + "_back";

		return new RenderedPolygon[] { back, front };
	}

	/**
	 * Allocate polygon with the specified number of vertices.
	 *
	 * @param   vertexCount      Desired number of vertices in polygon.
	 *
	 * @return  {@link RenderedPolygon} object.
	 *
	 * @see     #releasePolygon
	 */
	public RenderedPolygon allocatePolygon( int vertexCount )
	{
		RenderedPolygon result;

		List<List<RenderedPolygon>> lists = freeLists;
		int  listIndex = vertexCount - 1;

		if ( listIndex >= lists.size() )
		{
			result = new RenderedPolygon( vertexCount );
		}
		else
		{
			List<RenderedPolygon> list = lists.get( listIndex );
			if ( ( list == null ) || list.isEmpty() )
			{
				result = new RenderedPolygon( vertexCount );
			}
			else
			{
				result = list.remove( list.size() - 1 );
			}
		}

		return result;
	}

	/**
	 * Release polygon for reuse by the render queue. This can be called after
	 * a polygon is removed from the queue and is no longer used.
	 * <dl>
	 *  <dt>IMPORTANT:</dt>
	 *  <dd>
	 *   This method invalidates the specified polygon. <strong>Do not use
	 *   the polygon object in any way after calling this method.</strong>
	 *  </dd>
	 * </dl>
	 *
	 * @param   polygon     Polygon to be released.
	 *
	 * @see     #allocatePolygon
	 */
	public void releasePolygon( RenderedPolygon polygon )
	{
		int vertexCount = polygon.vertexCount;
		int listIndex   = vertexCount - 1;

		List<List<RenderedPolygon>> lists = freeLists;
		for ( int tail = lists.size(); --tail > listIndex; )
		{
			lists.remove( tail );
		}

		List<RenderedPolygon> list = lists.get( listIndex );
		if ( list == null )
		{
			list = new ArrayList<RenderedPolygon>( 16 );
			lists.set( listIndex, list );
		}

		polygon.destroy();
		list.add( polygon );
	}
}
