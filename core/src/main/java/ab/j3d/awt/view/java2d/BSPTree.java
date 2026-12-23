/* $Id$
 * ====================================================================
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2010 Peter S. Heijnen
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
import org.jspecify.annotations.*;

/**
 * This class manages a Binary Space Partitioning Tree that can be used by a 3D render engine.
 * <p />
 * Following docs are used for algorithm:
 * <ul>
 *   <li>BSP FAQ (Original): http://www.faqs.org/faqs/graphics/bsptree-faq/ </li>
 *   <li>BSP FAQ (Nicely formatted): http://www.xs4all.nl/~smit/whole.htm <li>
 * </ul>
 *
 * @author  G.B.M. Rupert
 * @version $Revision$ $Date$
 */
public class BSPTree
{
	private class BSPTreeNode
	{
		private @Nullable RenderedPolygon       partitionPlane;
		private List<RenderedPolygon> nodePolygons;
		private @Nullable BSPTreeNode           front;
		private @Nullable BSPTreeNode           back;

		private BSPTreeNode()
		{
			partitionPlane = null;
			nodePolygons   = new ArrayList<RenderedPolygon>();
			front          = null;
			back           = null;
		}

		public void addPolygon( RenderedPolygon polygon )
		{
			nodePolygons.add( polygon );
		}

		public List<RenderedPolygon> getPolygons()
		{
			return nodePolygons;
		}

		public void setPartitionPlane( RenderedPolygon plane )
		{
			if ( partitionPlane == null )
			{
				partitionPlane = plane;
			}
			else
			{
				throw new IllegalStateException( "Partition plane for this node was already set." );
			}
		}

		public RenderedPolygon getPartitionPlane()
		{
			return partitionPlane;
		}

		public void setFront( BSPTreeNode front )
		{
			if ( this.front == null )
			{
				this.front = front;
			}
			else
			{
				throw new IllegalStateException( "Front tree node for this node was already set." );
			}
		}

		public BSPTreeNode getFront()
		{
			return front;
		}

		public void setBack( BSPTreeNode back )
		{
			if ( this.back == null )
			{
				this.back = back;
			}
			else
			{
				throw new IllegalStateException( "Back tree node for this node was already set." );
			}
		}

		public BSPTreeNode getBack()
		{
			return back;
		}
	}

	/**
	 * Root of the tree.
	 */
	private @Nullable BSPTreeNode root;

	/**
	 * List containing polygons to create tree from.
	 */
	private @Nullable List<RenderedPolygon> polygons;

	/**
	 * Used to split polygons.
	 *
	 * @see RenderQueue#clip
	 */
	private RenderQueue renderQueue;

	/**
	 * Construct a new Binary Space Partitioning Tree.
	 */
	public BSPTree()
	{
		root = null;
		polygons = null;
		renderQueue = new RenderQueue();

		reset();
	}

	/**
	 * Reset/clear the tree.
	 */
	public void reset()
	{
		root = new BSPTreeNode();
		polygons = new ArrayList<RenderedPolygon>();
	}

	/**
	 * Add a scene to the tree ( Note: the tree is not rebuild! ).
	 *
	 * @param   scene   Scene to add.
	 */
	public void addScene( Scene scene )
	{
		scene.walk( new Node3DVisitor()
		{
			@Override
			public boolean visitNode( Node3DPath path )
			{
				Node3D node = path.getNode();
				if ( node instanceof Object3D )
				{
					addObject3D( (Object3D)node, path.getTransform() );
				}

				return true;
			}
		} );
	}

	/**
	 * Add a {@link Object3D} to the tree ( Note: the tree is not rebuild! ).
	 *
	 * @param   object          Object to add.
	 * @param   object2model    Transformation from object to model coordinates.
	 */
	public void addObject3D( Object3D object, Matrix3D object2model )
	{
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
						var polygon = new RenderedPolygon( 3 );
						polygon.initialize( object2model, null, object, faceGroup, face, new int[] { triangles[ i + 2 ], triangles[ i + 1 ], triangles[ i ] } );
						polygons.add( polygon );
					}
				}
			}
		}
	}

	/**
	 * Get polygons to render in the specified order ('back-to-front' or 'front-to-back').
	 *
	 * @param   viewPoint           Point from where the view is rendered.
	 * @param   projector           Projector used to e.g. check polygons against view volume.
	 * @param   model2view          Transformation from model to view coordinates.
	 * @param   backfaceCulling     Prevent backfaces from being rendered.
	 * @param   backToFront         Should the polygons be ordered 'back-to-front' or 'front-to-back'.
	 *
	 * @return  Array filled with {@link RenderedPolygon} objects in specified paint order.
	 */
	public RenderedPolygon[] getRenderQueue( Vector3D viewPoint, Projector projector, Matrix3D model2view, boolean backfaceCulling, boolean backToFront )
	{
		List<RenderedPolygon> queue = new ArrayList<RenderedPolygon>();
		getSortedPolygons( viewPoint, root, queue, backToFront );

		List<RenderedPolygon> result = new ArrayList<RenderedPolygon>();
		for ( RenderedPolygon polygon : queue )
		{
			RenderedPolygon renderedPolygon = getRenderedPolygon( polygon, model2view, projector, backfaceCulling );
			if ( renderedPolygon != null )
			{
				result.add( renderedPolygon );
			}
		}

		return result.toArray( new RenderedPolygon[ result.size() ] );
	}

	/**
	 * Create a {@link RenderedPolygon} by using another one.
	 * <p />
	 * The vertices are translated by using the specified {@link Matrix3D},
	 * and projected by using the specified {@link Projector}.
	 *
	 * @param   polygon             Source polygon (that is in BSP tree).
	 * @param   model2view          Transformation from model to view coordinates.
	 * @param   projector           Projector used to e.g. check polygons against view volume.
	 * @param   backfaceCulling     Prevent backfaces from being rendered.
	 *
	 * @return  The created rendered polygon.
	 */
	private static RenderedPolygon getRenderedPolygon( RenderedPolygon polygon, Matrix3D model2view, Projector projector, boolean backfaceCulling )
	{
		double x;
		double y;
		double z;

		RenderedPolygon result = null;

		int      vertexCount          = polygon.vertexCount;
		double[] viewCoordinates      = new double[ vertexCount * 3 ];
		int[]    projectedCoordinates = new int[ vertexCount * 2 ];
		Vector3D viewNormal           = model2view.rotate( polygon.planeNormalX, polygon.planeNormalY, polygon.planeNormalZ );

		for ( int j = 0 ; j < vertexCount ; j++ )
		{
			x = polygon.viewX[ j ];
			y = polygon.viewY[ j ];
			z = polygon.viewZ[ j ];

			Vector3D translated = model2view.transform( x, y, z );

			viewCoordinates[ j * 3     ] = translated.x;
			viewCoordinates[ j * 3 + 1 ] = translated.y;
			viewCoordinates[ j * 3 + 2 ] = translated.z;
		}
		projector.project( viewCoordinates, projectedCoordinates, vertexCount );

		if ( !projector.outsideViewVolume( viewCoordinates ) )
		{
			result = new RenderedPolygon( vertexCount );
			int[] projectedX = result.projectedX;
			int[] projectedY = result.projectedY;
			double[] viewX = result.viewX;
			double[] viewY = result.viewY;
			double[] viewZ = result.viewZ;

			int    minX = Integer.MAX_VALUE;
			int    maxX = Integer.MIN_VALUE;
			int    minY = Integer.MAX_VALUE;
			int    maxY = Integer.MIN_VALUE;
			double minZ = Double.POSITIVE_INFINITY;
			double maxZ = Double.NEGATIVE_INFINITY;

			for ( int i = 0 ; i < vertexCount ; i++ )
			{
				int index1 = i * 2;
				int projX = projectedCoordinates[ index1     ];
				int projY = projectedCoordinates[ index1 + 1 ];
				projectedX[ i ] = projX;
				projectedY[ i ] = projY;

				int index2 = i * 3;
				viewX[ i ] = viewCoordinates[ index2     ];
				viewY[ i ] = viewCoordinates[ index2 + 1 ];
				viewZ[ i ] = viewCoordinates[ index2 + 2 ];
				z = viewCoordinates[ index2 + 2 ];

				minX = projX < minX ? projX : minX;
				maxX = projX > maxX ? projX : maxX;
				minY = projY < minY ? projY : minY;
				maxY = projY > maxY ? projY : maxY;
				minZ = z     < minZ ? z     : minZ;
				maxZ = z     > maxZ ? z     : maxZ;
			}

			result.minImageX = minX;
			result.maxImageX = maxX;
			result.minImageY = minY;
			result.maxImageY = maxY;
			result.minViewZ = minZ;
			result.maxViewZ = maxZ;

			double x0 = result.viewX[ 0 ];
			double y0 = result.viewY[ 0 ];
			double z0 = result.viewZ[ 0 ];

			double planeNormalX = viewNormal.x;
			double planeNormalY = viewNormal.y;
			double planeNormalZ = viewNormal.z;
			double planeConstant = planeNormalX * x0 + planeNormalY * y0 + planeNormalZ * z0;
			boolean backface = ( ( ( projectedX[ 0 ] - projectedX[ 1 ] ) * ( projectedY[ 2 ] - projectedY[ 1 ] ) - ( projectedY[ 0 ] - projectedY[ 1 ] ) * ( projectedX[ 2 ] - projectedX[ 1 ] ) ) >= 0 );

			result.object = polygon.object;
			result.planeNormalX        = planeNormalX;
			result.planeNormalY        = planeNormalY;
			result.planeNormalZ        = planeNormalZ;
			result.planeConstant       = planeConstant;
			result.backface = backface;
			result.appearance = polygon.appearance;
		}

		// Perform backface culling.
		if ( ( result != null ) && result.isBackface() && backfaceCulling )
		{
			result = null;
		}

		return result;
	}

	/**
	 * Build up the BSP tree from the currently specified polygons. If there
	 * are no polygons specified yet, the tree is not build.
	 */
	public void build()
	{
		if ( !polygons.isEmpty() )
		{
			build( root, polygons );
		}
	}

	/**
	 * Build up a {@link BSPTree} from the specified list of polygons.
	 * <p />
	 * The algorithm to build a BSP tree is very simple:
	 * <ol>
	 *   <li>Select a partition plane.</li>
	 *   <li>Partition the set of polygons with the plane.</li>
	 *   <li>Recurse with each of the two new sets.</li>
	 * </ol>
	 *
	 * This method should be further improved:
	 * <ul>
	 *   <li>The number of polygons that is splitted should be decreased
	 *       by selecting a better partition plane. </li>
	 *   <li>Try to create a more balanced tree.</li>
	 * </ul>
	 *
	 * @param   root        Root node of the tree.
	 * @param   polygons    List of polygons to build up tree from.
	 */
	private void build( BSPTreeNode root, List<RenderedPolygon> polygons )
	{
		RenderedPolygon       partitionPolygon = getPartitionPlane( polygons );
		RenderedPolygon       partitionPlane   = partitionPolygon;
		List<RenderedPolygon> frontList        = new ArrayList<RenderedPolygon>();
		List<RenderedPolygon> backList         = new ArrayList<RenderedPolygon>();

		root.setPartitionPlane( partitionPlane );
		root.addPolygon( partitionPolygon );

		for ( RenderedPolygon poly : polygons )
		{
			if ( poly != partitionPolygon )
			{
				switch ( RenderQueue.compare( poly, partitionPlane ) )
				{
					case RenderQueue.COPLANAR:
					{
						root.addPolygon( poly );
						break;
					}

					case RenderQueue.BEHIND:
					{
						backList.add( poly );
						break;
					}

					case RenderQueue.IN_FRONT:
					{
						frontList.add( poly );
						break;
					}

					case RenderQueue.INTERSECTING:
					{
						RenderedPolygon[] splitted = renderQueue.clip( poly, partitionPlane );
						backList.add( splitted[ 0 ] );
						frontList.add( splitted[ 1 ] );
						break;
					}
				}
			}
		}

		if ( !frontList.isEmpty() )
		{
			var frontTree = new BSPTreeNode();
			root.setFront( frontTree );

			build( frontTree, frontList );
		}

		if ( !backList.isEmpty() )
		{
			var backTree = new BSPTreeNode();
			root.setBack( backTree );

			build( backTree, backList );
		}
	}

	/**
	 * Method that tries to determine the "best" polygon that can be used as
	 * partition plane from a list of polygons.
	 * <p />
	 * The polygon that potentially has the greatest surface, will be returned.
	 *
	 * @param   polygons    Polygons to choose from (not <code>null</code>).
	 *
	 * @return  Determined polygon;
	 *          <code>null</code> if specified polygon list is empty.
	 */
	private static RenderedPolygon getPartitionPlane( List<RenderedPolygon> polygons )
	{
		RenderedPolygon result;

		if ( polygons.isEmpty() )
		{
			result = null;
		}
		else if ( polygons.size() == 1 )
		{
			result = polygons.get( 0 );
		}
		else
		{
			RenderedPolygon potential     = polygons.get( 0 );
			double          potentialSize = potential.getEstimatedSurfaceAreaFactor();

			for ( int i = 1 ; i < polygons.size() ; i++ )
			{
				RenderedPolygon polygon = polygons.get( i );
				double          size    = polygon.getEstimatedSurfaceAreaFactor();

				if ( size > potentialSize )
				{
					potentialSize = size;
					potential = polygon;
				}
			}

			result = potential;
		}

		return result;
	}

	/**
	 * Sort polygons in the specified order ('back-to-front' or 'front-to-back').
	 *
	 * @param   viewPoint       Point from where the view is rendered.
	 * @param   root            Start node in tree.
	 * @param   result          Result list.
	 * @param   backToFront     Should the polygons be ordered 'back-to-front' or 'front-to-back'.
	 */
	private static void getSortedPolygons( Vector3D viewPoint, @Nullable BSPTreeNode root, List<RenderedPolygon> result, boolean backToFront )
	{
		if ( root != null )
		{
			RenderedPolygon       partitionPlane = root.getPartitionPlane();
			BSPTreeNode           front          = backToFront ? root.getFront() : root.getBack();
			BSPTreeNode           back           = backToFront ? root.getBack() : root.getFront();
			List<RenderedPolygon> polygons       = root.getPolygons();

			if ( front == null && back == null )
			{
				result.addAll( polygons );
			}
			else
			{
				switch ( RenderQueue.compare( partitionPlane, viewPoint ) )
				{
					case RenderQueue.IN_FRONT :
					{
						getSortedPolygons( viewPoint, back, result, backToFront );
						result.addAll( polygons );
						getSortedPolygons( viewPoint, front, result, backToFront );
						break;
					}

					case RenderQueue.BEHIND :
					{
						getSortedPolygons( viewPoint, front, result, backToFront );
						result.addAll( polygons );
						getSortedPolygons( viewPoint, back, result, backToFront );
						break;
					}

					case RenderQueue.COPLANAR :
					{
						getSortedPolygons( viewPoint, back, result, backToFront );
						getSortedPolygons( viewPoint, front, result, backToFront );
						break;
					}
				}
			}
		}
	}
}
