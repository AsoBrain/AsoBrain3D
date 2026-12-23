/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2018 Peter S. Heijnen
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

import java.util.*;

import ab.j3d.*;
import ab.j3d.appearance.*;
import ab.j3d.geom.*;
import org.jspecify.annotations.*;

/**
 * This class defines a bound 3D cylinder.
 *
 * <p>The cylinder has its base at the local origin, has a given constant
 * radius, and extends up to a given height along the positive Z-axis.
 *
 * @author Peter S. Heijnen
 */
public class Cylinder3D
extends Object3D
{
	/**
	 * Height of cylinder (z-axis).
	 */
	private final double height;

	/**
	 * Radius at bottom (z=0).
	 */
	private final double radius;

	/**
	 * Number of edges to approximate circle.
	 */
	private final int numEdges;

	/**
	 * Appearance of cylinder circumference.
	 */
	private final @Nullable Appearance sideAppearance;

	/**
	 * UV map to use for circumference.
	 */
	private final @Nullable UVMap sideMap;

	/**
	 * Apply smoothing to circumference of cylinder.
	 */
	private final boolean smoothCircumference;

	/**
	 * Appearance for top cap ({@code null} => no cap).
	 */
	private final @Nullable Appearance topAppearance;

	/**
	 * UV map for top cap.
	 */
	private final @Nullable UVMap topMap;

	/**
	 * Appearance for bottom cap ({@code null} => no cap).
	 */
	private final @Nullable Appearance bottomAppearance;

	/**
	 * UV map for bottom cap.
	 */
	private final @Nullable UVMap bottomMap;

	/**
	 * If set, flip normals.
	 */
	private final boolean flipNormals;

	/**
	 * Constructor for cylinder object. Radius of top or bottom may be set to 0 to
	 * create a cone.
	 *
	 * @param height              Height of cylinder (z-axis).
	 * @param radius              Radius.
	 * @param numEdges            Number of edges to approximate circle (minimum:
	 *                            3).
	 * @param sideAppearance      Appearance of cylinder circumference.
	 * @param sideMap             UV map to use for circumference.
	 * @param smoothCircumference Apply smoothing to circumference of cylinder.
	 * @param topAppearance       Appearance for top cap ({@code null} => no cap).
	 * @param topMap              UV map for top cap.
	 * @param bottomAppearance    Appearance for bottom cap ({@code null} => no
	 *                            cap).
	 * @param bottomMap           UV map for bottom cap.
	 * @param flipNormals         If set, flip normals.
	 */
	public Cylinder3D( double height, double radius, int numEdges, @Nullable Appearance sideAppearance, @Nullable UVMap sideMap, boolean smoothCircumference, @Nullable Appearance topAppearance, @Nullable UVMap topMap, @Nullable Appearance bottomAppearance, @Nullable UVMap bottomMap, boolean flipNormals )
	{
		if ( height < 0.0 )
		{
			throw new IllegalArgumentException( "height: " + height );
		}

		if ( radius <= 0.0 )
		{
			throw new IllegalArgumentException( "radius: " + radius );
		}

		if ( numEdges < 3 )
		{
			throw new IllegalArgumentException( "numEdges: " + numEdges );
		}

		this.height = height;
		this.radius = radius;
		this.numEdges = numEdges;
		this.sideAppearance = sideAppearance;
		this.sideMap = sideMap;
		this.smoothCircumference = smoothCircumference;
		this.topAppearance = topAppearance;
		this.topMap = topMap;
		this.bottomAppearance = bottomAppearance;
		this.bottomMap = bottomMap;
		this.flipNormals = flipNormals;

		if ( height != 0.0 )
		{
			/*
			 * Generate vertices and normals.
			 */
			List<Vector3D> vertexCoordinates = new ArrayList<Vector3D>( numEdges + numEdges );
			List<Vector3D> vertexNormals = new ArrayList<Vector3D>( numEdges );
			List<Vector3D> faceNormals = new ArrayList<Vector3D>( numEdges );

			double radStep = ( flipNormals ? -2.0 : 2.0 ) * Math.PI / (double)numEdges;

			for ( int i = 0; i < numEdges; i++ )
			{
				double vertexAngle = (double)i * radStep;
				double vertexNormalX = Math.sin( vertexAngle );
				double vertexNormalY = Math.cos( vertexAngle );

				double faceAngle = ( (double)i + 0.5 ) * radStep;
				double faceNormalX = Math.sin( faceAngle );
				double faceNormalY = Math.cos( faceAngle );

				vertexCoordinates.add( new Vector3D( radius * vertexNormalX, radius * vertexNormalY, 0.0 ) );
				vertexNormals.add( flipNormals ? new Vector3D( -vertexNormalX, -vertexNormalY, 0.0 ) : new Vector3D( vertexNormalX, vertexNormalY, 0.0 ) );
				faceNormals.add( flipNormals ? new Vector3D( -faceNormalX, -faceNormalY, 0.0 ) : new Vector3D( faceNormalX, faceNormalY, 0.0 ) );
			}

			for ( int i = 0; i < numEdges; i++ )
			{
				Vector3D point = vertexCoordinates.get( i );
				vertexCoordinates.add( new Vector3D( point.x, point.y, height ) );
			}

			setVertexCoordinates( vertexCoordinates );

			/*
			 * Bottom face (if it exists).
			 */
			if ( bottomAppearance != null || ( ( sideAppearance == null ) && ( topAppearance == null ) ) )
			{
				FaceGroup faceGroup = getFaceGroup( bottomAppearance, false, false );
				Vector3D faceNormal = flipNormals ? Vector3D.POSITIVE_Z_AXIS : Vector3D.NEGATIVE_Z_AXIS;
				List<Vertex3D> faceVertices = new ArrayList<Vertex3D>( numEdges );
				UVGenerator uvGenerator = UVGenerator.getColorMapInstance( bottomAppearance, bottomMap, faceNormal, false );

				int[] outline = new int[ numEdges + 1 ];
				int[] fanVertices = new int[ numEdges ];

				for ( int i = 0 ; i < numEdges; i++ )
				{
					outline[ i ] = i;
					fanVertices[ i ] = i;

					Vector3D point = vertexCoordinates.get( i );
					uvGenerator.generate( point );
					faceVertices.add( new Vertex3D( point, faceNormal, i, uvGenerator.getU(), uvGenerator.getV() ) );
				}

				var tessellation = new Tessellation( Collections.singletonList( outline ), Collections.<TessellationPrimitive>singletonList( new TriangleFan( fanVertices ) ) );

				faceGroup.addFace( new Face3D( faceNormal, 0.0, faceVertices, tessellation ) );
			}

			/*
			 * Circumference.
			 */
			FaceGroup sideFaceGroup = getFaceGroup( sideAppearance, smoothCircumference, ( topAppearance == null ) || ( bottomAppearance == null ) );
			var sideTessellation = new Tessellation( Collections.singletonList( new int[] { 0, 1, 2, 3, 0 } ), Collections.<TessellationPrimitive>singletonList( new QuadList( new int[] { 0, 1, 2, 3 } ) ) );

			for ( int i1 = 0; i1 < numEdges; i1++ )
			{
				Vector3D faceNormal = faceNormals.get( i1 );

				int vertexIndex0 = ( i1 + 1 ) % numEdges;
				int vertexIndex1 = i1;
				int vertexIndex2 = numEdges + vertexIndex1;
				int vertexIndex3 = numEdges + vertexIndex0;

				List<Vertex3D> faceVertices = new ArrayList<Vertex3D>( 4 );
				UVGenerator uvGenerator = UVGenerator.getColorMapInstance( sideAppearance, sideMap, faceNormal, false );

				Vector3D point = vertexCoordinates.get( vertexIndex0 );
				uvGenerator.generate( point );
				faceVertices.add( new Vertex3D( point, vertexNormals.get( vertexIndex0 ), vertexIndex0, uvGenerator.getU(), uvGenerator.getV() ) );

				point = vertexCoordinates.get( vertexIndex1 );
				uvGenerator.generate( point );
				faceVertices.add( new Vertex3D( point, vertexNormals.get( vertexIndex1 ), vertexIndex1, uvGenerator.getU(), uvGenerator.getV() ) );

				point = vertexCoordinates.get( vertexIndex2 );
				uvGenerator.generate( point );
				faceVertices.add( new Vertex3D( point, vertexNormals.get( vertexIndex1 ), vertexIndex2, uvGenerator.getU(), uvGenerator.getV() ) );

				point = vertexCoordinates.get( vertexIndex3 );
				uvGenerator.generate( point );
				faceVertices.add( new Vertex3D( point, vertexNormals.get( vertexIndex0 ), vertexIndex3, uvGenerator.getU(), uvGenerator.getV() ) );

				sideFaceGroup.addFace( new Face3D( faceNormal, faceVertices, sideTessellation ) );
			}

			/*
			 * Top face (if it exists).
			 */
			if ( topAppearance != null || ( ( sideAppearance == null ) && ( bottomAppearance == null ) ) )
			{
				FaceGroup faceGroup = getFaceGroup( topAppearance, false, false );
				Vector3D faceNormal = flipNormals ? Vector3D.NEGATIVE_Z_AXIS : Vector3D.POSITIVE_Z_AXIS;
				List<Vertex3D> faceVertices = new ArrayList<Vertex3D>( numEdges );
				UVGenerator uvGenerator = UVGenerator.getColorMapInstance( topAppearance, topMap, faceNormal, false );

				int[] outline = new int[ numEdges + 1 ];
				int[] fanVertices = new int[ numEdges ];
				int lastVertex = numEdges + numEdges - 1;

				for ( int i = 0 ; i < numEdges; i++ )
				{
					int vertexCoordinateIndex = lastVertex - i;

					outline[ i ] = i;
					fanVertices[ i ] = i;

					Vector3D point = vertexCoordinates.get( vertexCoordinateIndex );
					uvGenerator.generate( point );
					faceVertices.add( new Vertex3D( point, faceNormal, vertexCoordinateIndex, uvGenerator.getU(), uvGenerator.getV() ) );
				}

				outline[ numEdges ] = outline [ 0 ]; // close outline
				var tessellation = new Tessellation( Collections.singletonList( outline ), Collections.<TessellationPrimitive>singletonList( new TriangleFan( fanVertices ) ) );

				faceGroup.addFace( new Face3D( faceNormal, flipNormals ? -height : height, faceVertices, tessellation ) );
			}
		}
		else // create disc
		{
			List<Vector3D> vertexCoordinates = new ArrayList<Vector3D>( numEdges );
			double radStep = ( flipNormals ? -2.0 : 2.0 ) * Math.PI / (double)numEdges;

			for ( int i = 0; i < numEdges; i++ )
			{
				double angle = (double)i * radStep;
				double normalX = Math.sin( angle );
				double normalY = -Math.cos( angle );

				vertexCoordinates.add( new Vector3D( radius * normalX, radius * normalY, 0.0 ) );
			}

			setVertexCoordinates( vertexCoordinates );

			FaceGroup faceGroup = getFaceGroup( bottomAppearance, false, true );
			Vector3D faceNormal = flipNormals ? Vector3D.NEGATIVE_Z_AXIS : Vector3D.POSITIVE_Z_AXIS;
			List<Vertex3D> faceVertices = new ArrayList<Vertex3D>( numEdges );
			UVGenerator uvGenerator = UVGenerator.getColorMapInstance( bottomAppearance, bottomMap, faceNormal, false );
			int[] outline = new int[ numEdges + 1 ];
			int[] fanVertices = new int[ numEdges ];

			for ( int i = 0 ; i < numEdges; i++ )
			{
				outline[ i ] = i;
				fanVertices[ i ] = i;

				Vector3D point = vertexCoordinates.get( i );
				uvGenerator.generate( point );
				faceVertices.add( new Vertex3D( point, faceNormal, i, uvGenerator.getU(), uvGenerator.getV() ) );
			}

			var tessellation = new Tessellation( Collections.singletonList( outline ), Collections.<TessellationPrimitive>singletonList( new TriangleFan( fanVertices ) ) );

			faceGroup.addFace( new Face3D( faceNormal, 0.0, faceVertices, tessellation ) );
		}
	}

	/**
	 * Get height of cylinder.
	 *
	 * @return Height of cylinder.
	 */
	public double getHeight()
	{
		return height;
	}

	/**
	 * Get radius of cylinder.
	 *
	 * @return Radius of cylinder.
	 */
	public double getRadius()
	{
		return radius;
	}

	@Override
	protected Bounds3D calculateOrientedBoundingBox()
	{
		double radius = getRadius();
		return new Bounds3D( -radius, -radius, 0.0, radius, radius, getHeight() );
	}

	@Override
	public boolean collidesWith( Matrix3D fromOtherToThis, Object3D other )
	{
		boolean result;

		if ( other instanceof Sphere3D )
		{
			Sphere3D sphere = (Sphere3D)other;
			double x = fromOtherToThis.transformX( 0.0, 0.0, 0.0 );
			double y = fromOtherToThis.transformY( 0.0, 0.0, 0.0 );
			double z = fromOtherToThis.transformZ( 0.0, 0.0, 0.0 );
			result = GeometryTools.testSphereCylinderIntersection( x, y, z, sphere.getRadius(), height, radius );
		}
		else
		{
			boolean containsPoint = false;

			/*
			 * Test if the cylinder contains the other object. Theoretically
			 * checking a single vertex should be sufficient, but the
			 * containment check includes points (almost) on the boundary of the
			 * cylinder, so checking only a single vertex would lead to false
			 * positives.
			 */
			List<Vector3D> vertexCoordinates = getVertexCoordinates();
			List<Vector3D> otherVertexCoordinates = other.getVertexCoordinates();
			if ( !vertexCoordinates.isEmpty() && !otherVertexCoordinates.isEmpty() )
			{
				/*
				 * Only solid cylinders can contain anything.
				 */
				if ( ( topAppearance != null ) && ( bottomAppearance != null ) )
				{
					containsPoint = true;
					for ( Vector3D point : otherVertexCoordinates )
					{
						double x = fromOtherToThis.transformX( point );
						double y = fromOtherToThis.transformY( point );
						double z = fromOtherToThis.transformZ( point );
						if ( !GeometryTools.testCylinderContainsPoint( x, y, z, height, radius ) )
						{
							containsPoint = false;
							break;
						}
					}
				}

				/*
				 * If the other object is also a cylinder, test if it contains
				 * this cylinder.
				 */
				if ( !containsPoint && other instanceof Cylinder3D )
				{
					Cylinder3D otherCylinder = (Cylinder3D)other;

					/*
					 * Only solid cylinders can contain anything.
					 */
					if ( otherCylinder.topAppearance != null && otherCylinder.bottomAppearance != null )
					{
						containsPoint = true;
						for ( Vector3D point : vertexCoordinates )
						{
							double x = fromOtherToThis.inverse().transformX( point );
							double y = fromOtherToThis.inverse().transformY( point );
							double z = fromOtherToThis.inverse().transformZ( point );
							if ( !GeometryTools.testCylinderContainsPoint( x, y, z, otherCylinder.height, otherCylinder.radius ) )
							{
								containsPoint = false;
								break;
							}
						}
					}
				}
			}

			result = containsPoint || super.collidesWith( fromOtherToThis, other );
		}

		return result;
	}

	@Override
	public boolean equals( @Nullable Object other )
	{
		boolean result;
		if ( other == this )
		{
			result = true;
		}
		else if ( other instanceof Cylinder3D )
		{
			Cylinder3D cylinder = (Cylinder3D)other;
			result = ( height == cylinder.height ) &&
			         ( radius == cylinder.radius ) &&
			         ( numEdges == cylinder.numEdges ) &&
			         ( ( sideAppearance == null ) ? ( cylinder.sideAppearance == null ) : sideAppearance.equals( cylinder.sideAppearance ) ) &&
			         ( ( topAppearance == null ) ? ( cylinder.topAppearance == null ) : topAppearance.equals( cylinder.topAppearance ) ) &&
			         ( ( bottomAppearance == null ) ? ( cylinder.bottomAppearance == null ) : bottomAppearance.equals( cylinder.bottomAppearance ) ) &&
			         ( ( sideMap == null ) ? ( cylinder.sideMap == null ) : sideMap.equals( cylinder.sideMap ) ) &&
			         ( ( topMap == null ) ? ( cylinder.topMap == null ) : topMap.equals( cylinder.topMap ) ) &&
			         ( ( bottomMap == null ) ? ( cylinder.bottomMap == null ) : bottomMap.equals( cylinder.bottomMap ) ) &&
			         ( smoothCircumference == cylinder.smoothCircumference ) &&
			         ( flipNormals == cylinder.flipNormals );
		}
		else
		{
			result = false;
		}
		return result;
	}

	@Override
	public int hashCode()
	{
		return MathTools.hashCode( height ) ^
		       MathTools.hashCode( radius ) ^
		       numEdges ^
		       ( ( sideAppearance != null ) ? sideAppearance.hashCode() : 0 ) ^
		       ( ( topAppearance != null ) ? topAppearance.hashCode() : 0 ) ^
		       ( ( bottomAppearance != null ) ? bottomAppearance.hashCode() : 0 );
	}

	@Override
	public String toString()
	{
		Class<?> clazz = getClass();
		return clazz.getSimpleName() + '@' + Integer.toHexString( hashCode() ) + "{tag=" + getTag() + ", height=" + height + ", radius=" + radius + '}';
	}
}
