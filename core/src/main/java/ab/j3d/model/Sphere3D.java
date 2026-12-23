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
package ab.j3d.model;

import java.util.*;

import ab.j3d.*;
import ab.j3d.appearance.*;
import ab.j3d.geom.*;
import org.jetbrains.annotations.*;

/**
 * This class defines a 3D sphere.
 *
 * @author Peter S. Heijnen
 */
public class Sphere3D
extends Object3D
{
	/**
	 * Radius of sphere.
	 */
	private final double radius;

	/**
	 * Constructor for sphere.
	 *
	 * @param radius     Radius of sphere.
	 * @param p          Number of faces around Y-axis to approximate the sphere.
	 * @param q          Number of faces around X/Z-axis to approximate the
	 *                   sphere.
	 * @param appearance Appearance of sphere.
	 */
	public Sphere3D( double radius, int p, int q, Appearance appearance )
	{
		this( radius, p, q, appearance, false );
	}

	/**
	 * Constructor for sphere.
	 *
	 * @param radius      Radius of sphere.
	 * @param p           Number of faces around Y-axis to approximate the sphere.
	 * @param q           Number of faces around X/Z-axis to approximate the
	 *                    sphere.
	 * @param appearance  Appearance of sphere.
	 * @param flipNormals {@code true} to flip normals, turning sphere inside-out.
	 */
	public Sphere3D( double radius, int p, int q, Appearance appearance, boolean flipNormals )
	{
		this.radius = radius;

		int vertexCount = p * ( q - 1 ) + 2;
		Collection<Vector3D> vertexCoordinates = new ArrayList<Vector3D>( vertexCount );
		List<Vector3D> vertexNormals = new ArrayList<Vector3D>( vertexCount );

		/*
		 * Generate vertices.
		 */
		vertexCoordinates.add( new Vector3D( 0.0, 0.0, -radius ) );
		vertexNormals.add( flipNormals ? Vector3D.POSITIVE_Z_AXIS : Vector3D.NEGATIVE_Z_AXIS );

		for ( int qc = 1; qc < q; qc++ )
		{
			double qrad = (double)qc * Math.PI / (double)q;
			double sinq = Math.sin( qrad );
			double cosq = Math.cos( qrad );

			for ( int pc = 0; pc < p; pc++ )
			{
				double prad = (double)pc * 2.0 * Math.PI / (double)p;
				double normalX = sinq * Math.sin( prad );
				double normalY = -sinq * Math.cos( prad );
				double normalZ = -cosq;

				vertexCoordinates.add( new Vector3D( radius * normalX, radius * normalY, radius * normalZ ) );
				vertexNormals.add( flipNormals ? new Vector3D( -normalX, -normalY, -normalZ ) : new Vector3D( normalX, normalY, normalZ ) );
			}
		}

		vertexCoordinates.add( new Vector3D( 0.0, 0.0, radius ) );
		vertexNormals.add( flipNormals ? Vector3D.NEGATIVE_Z_AXIS : Vector3D.POSITIVE_Z_AXIS );

		setVertexCoordinates( vertexCoordinates );

		/*
		 * Define faces
		 */
		int lastQ = q - 1;
		int lastV = vertexCount - 1;

		float scaleU = 1.0f / (float)p;
		float scaleV = 1.0f / (float)q;

		FaceGroup faceGroup = getFaceGroup( appearance, true, false );
		for ( int qc = 0; qc < q; qc++ )
		{
			for ( int pc = 0; pc < p; pc++ )
			{
				int p1 = ( qc - 1 ) * p + pc + 1;
				int p2 = ( qc - 1 ) * p + ( ( pc + 1 ) % p ) + 1;
				int p3 = qc * p + pc + 1;
				int p4 = qc * p + ( ( pc + 1 ) % p ) + 1;

				float uLeft = (float)pc * scaleU;
				float uRight = (float)( pc + 1 ) * scaleU;
				float uCenter = ( uLeft + uRight ) * 0.5f;

				float vBottom = (float)( q - qc ) * scaleV;
				float vTop = (float)( q - ( qc + 1 ) ) * scaleV;

				int[] vertexIndices;

				float[] texturePoints;

				if ( qc == 0 )
				{
					vertexIndices = flipNormals ? new int[] { 0, p4, p3 } :
					                new int[] { 0, p3, p4 };
					texturePoints = flipNormals ? new float[] { uCenter, vBottom, uRight, vTop, uLeft, vTop } :
					                new float[] { uCenter, vBottom, uLeft, vTop, uRight, vTop };
				}
				else if ( qc < lastQ )
				{
					vertexIndices = flipNormals ? new int[] { p2, p4, p3, p1 } :
					                new int[] { p2, p1, p3, p4 };
					texturePoints = flipNormals ? new float[] { uRight, vBottom, uRight, vTop, uLeft, vTop, uLeft, vBottom } :
					                new float[] { uRight, vBottom, uLeft, vBottom, uLeft, vTop, uRight, vTop };
				}
				else // qc == lastQ
				{
					vertexIndices = flipNormals ? new int[] { p1, p2, lastV } :
					                new int[] { p2, p1, lastV };
					texturePoints = flipNormals ? new float[] { uLeft, vBottom, uRight, vBottom, uCenter, vTop } :
					                new float[] { uRight, vBottom, uLeft, vBottom, uCenter, vTop };
				}

				var face = new Face3D( this, vertexIndices, texturePoints, null );
				for ( Vertex3D vertex : face.getVertices() )
				{
					vertex.setNormal( vertexNormals.get( vertex.vertexCoordinateIndex ) );
				}
				faceGroup.addFace( face );
			}
		}
	}

	/**
	 * Get radius of sphere.
	 *
	 * @return Radius of sphere.
	 */
	public double getRadius()
	{
		return radius;
	}

	@Override
	protected Bounds3D calculateOrientedBoundingBox()
	{
		double radius = getRadius();
		return new Bounds3D( -radius, -radius, -radius, radius, radius, radius );
	}

	@Override
	public boolean collidesWith( @NotNull Matrix3D fromOtherToThis, @NotNull Object3D other )
	{
		boolean result;

		if ( other instanceof Sphere3D ) /* sphere vs. sphere */
		{
			Sphere3D sphere = (Sphere3D)other;
			result = GeometryTools.testSphereIntersection( getRadius(), fromOtherToThis.xo, fromOtherToThis.yo, fromOtherToThis.zo, sphere.getRadius() );
		}
		else if ( other instanceof Box3D ) /* sphere vs. box */
		{
			Box3D box = (Box3D)other;
			double centerX = fromOtherToThis.inverseTransformX( 0.0, 0.0, 0.0 );
			double centerY = fromOtherToThis.inverseTransformY( 0.0, 0.0, 0.0 );
			double centerZ = fromOtherToThis.inverseTransformZ( 0.0, 0.0, 0.0 );
			result = GeometryTools.testSphereBoxIntersection( centerX, centerY, centerZ, getRadius(), 0.0, 0.0, 0.0, box.getDX(), box.getDY(), box.getDZ() );
		}
		else if ( other instanceof Cylinder3D ) /* sphere vs. cylinder */
		{
			Cylinder3D cylinder = (Cylinder3D)other;
			result = GeometryTools.testSphereCylinderIntersection( 0.0, 0.0, 0.0, getRadius(), fromOtherToThis, cylinder.getHeight(), cylinder.getRadius() );
		}
		else
		{
			result = super.collidesWith( fromOtherToThis, other );
		}

		return result;
	}
}
