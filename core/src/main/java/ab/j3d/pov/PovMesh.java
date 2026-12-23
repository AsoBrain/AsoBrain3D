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
package ab.j3d.pov;

import org.jspecify.annotations.*;
import java.io.*;
import java.util.*;


/**
 * Free patch object of triangles.
 * <pre>
 * mesh // name
 * {
 *     triangle { &lt;x1,y1,z1&gt;, &lt;x2,y2,z2&gt;, &lt;x3,y3,z3&gt; [texture] }
 *     triangle { &lt;x1,y1,z1&gt;, &lt;x2,y2,z2&gt;, &lt;x3,y3,z3&gt; [texture] }
 *     triangle { &lt;x1,y1,z1&gt;, &lt;x2,y2,z2&gt;, &lt;x3,y3,z3&gt; [texture] }
 *     [rotate]
 *     [matrix]
 *     [texture]
 * }
 * </pre>
 *
 * @author  Sjoerd Bouwman
 * @version $Revision$ ($Date$, $Author$)
 */
public class PovMesh
	extends PovGeometry
{
	/**
	 * Collection of all triangles of the mesh.
	 */
	private List<Triangle> triangles = new ArrayList<Triangle>();

	/**
	 * The inside vector of a mesh can be used to make it solid. Which, in turn,
	 * makes it possible to use it as constructive solid geometry; for example,
	 * to perform boolean operations, like {@link PovBool#DIFFERENCE} to make
	 * holes.
	 */
	private @Nullable PovVector insideVector;

	/**
	 * Represents one triangle of the mesh.
	 */
	private static class Triangle
		extends PovObject
	{
		public final PovVector p1;
		public final PovVector p2;
		public final PovVector p3;
		public final boolean   smooth;
		public @Nullable PovTexture      texture;

		Triangle( PovVector p1, PovVector p2, PovVector p3, boolean smooth )
		{
			this( p1, p2, p3, smooth, null );
		}

		Triangle( PovVector p1, PovVector p2, PovVector p3, boolean smooth, @Nullable PovTexture texture )
		{
			this.p1      = p1;
			this.p2      = p2;
			this.p3      = p3;
			this.smooth  = smooth;
			this.texture = texture;
		}

		public void write( PovWriter out )
			throws IOException
		{
			PovTexture texture    = this.texture;

			if ( ( texture != null ) && !texture.isDeclared() )
			{
				out.write( "#declare TM = " );
				texture.write( out );
				out.newLine();
			}

			out.write( "triangle { " );
			p1.write( out );
			out.write( ", " );
			p2.write( out );
			out.write( ", " );
			p3.write( out );
			out.write( (int)' ' );

			if ( texture != null )
			{
				if ( !texture.isDeclared() )
					out.write( "texture { TM }" );
				else
					texture.write( out );
			}

			out.write( " }" );
			out.newLine();
		}
	}

	/**
	 * Creates a mesh with specified name and texture.
	 *
	 * @param   name        Name of the shape.
	 * @param   texture     Texture of the shape.
	 */
	public PovMesh( String name, PovTexture texture )
	{
		super( name, texture );

		insideVector = null;
	}

	/**
	 * Get optional inside vector of a mesh that makes it solid. Which, in turn,
	 * makes it possible to use it as constructive solid geometry; for example,
	 * to perform boolean operations, like {@link PovBool#DIFFERENCE} to make
	 * holes.
	 *
	 * @return  Inside vector of a mesh that makes it solid;
	 *          <code>null</code> if the mesh is not solid (just surfaces).
	 */
	public PovVector getInsideVector()
	{
		return insideVector;
	}

	/**
	 * Set optional inside vector of a mesh to make it solid. Which, in turn,
	 * makes it possible to use it as constructive solid geometry; for example,
	 * to perform boolean operations, like {@link PovBool#DIFFERENCE} to make
	 * holes.
	 *
	 * @param   insideVector    Inside vector of a mesh to make it solid
	 *                          (typically <code>&lt;0,0,1&gt;</code>;
	 *                          <code>null</code> to make the mesh not solid).
	 */
	public void setInsideVector( PovVector insideVector )
	{
		this.insideVector = insideVector;
	}

	/**
	 * Add triangle to mesh.
	 *
	 * @param   p1          First vertex' coordinates.
	 * @param   p2          Second vertex' coordinates.
	 * @param   p3          Third vertex' coordinates.
	 * @param   smooth      The triangle is used to immitate a smooth surface.
	 * @param   texture     Texture applied to triangle.
	 */
	public void addTriangle( PovVector p1, PovVector p2, PovVector p3, boolean smooth, PovTexture texture )
	{
		triangles.add( new Triangle( p1, p2, p3, smooth, texture ) );
	}

	/**
	 * Adds a number of points that make one face. The N-face is converted into
	 * triangles, because POV-Ray only supports triangles. The face MUST be
	 * convex!
	 *
	 * @param   points      Array of points that make the face.
	 * @param   smooth      Face is smooth.
	 * @param   texture     Texture of the face (may be <code>null</code>).
	 */
	public void addPolygon( PovVector[] points, boolean smooth, PovTexture texture )
	{
		for ( int i = 0 ; i < points.length - 2 ; i++ )
			addTriangle( points[ 0 ], points[ i + 1 ], points[ i + 2 ], smooth, texture );
	}

	public void write( PovWriter out )
		throws IOException
	{
		/*
		 * No triangles, no mesh.
		 */
		List<Triangle> triangles = this.triangles;
		if ( !triangles.isEmpty() )
		{
			out.write( "mesh //" );
			out.write( getName() );
			out.write( (int)'{' );
			out.newLine();
			out.indentIn();

			PovVector insideVector = getInsideVector();
			if ( insideVector != null )
			{
				out.write( "inside_vector " );
				insideVector.write( out );
				out.newLine();
			}

			/*
			 * Figure out if maybe each triangle is same texture.
			 */
			boolean allTrianglesSame = true;
			boolean allTrianglesNull = true;

			PovTexture first = triangles.get( 0 ).texture;

			for ( int i = 1 ; i < triangles.size() ; i++ )
			{
				Triangle   triangle = triangles.get( i );
				PovTexture texture  = triangle.texture;

				allTrianglesNull &= ( texture == null );
				allTrianglesSame &= ( texture != null ) && texture.equals( first );
			}

			PovTexture defaultTexture = getTexture();
			PovTexture main = defaultTexture;

			/*
			 * All the same textures, but not null,
			 * use global texture;
			 */
			if ( allTrianglesSame && !allTrianglesNull )
			{
				main = first;

				for ( Triangle triangle : triangles )
				{
					triangle.texture = null;
				}
			}

			for ( Triangle triangle : triangles )
			{
				triangle.write( out );
			}

			setTexture( main );

			writeModifiers( out );

			/*
			 * Restore original textures.
			 */
			setTexture( defaultTexture );

			if ( allTrianglesSame && !allTrianglesNull )
			{
				for ( Triangle triangle : triangles )
				{
					triangle.texture = main;
				}
			}

			out.indentOut();
			out.writeln( "}" );
		}
	}
}
