/* $Id$
 * ====================================================================
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2004 Sjoerd Bouwman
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
package ab.j3d.a3ds;

import lombok.extern.slf4j.*;
import org.jspecify.annotations.*;
import java.io.IOException;

/**
 * This chunk specifies a list of faces for a mesh.
 *
 * @author  Sjoerd Bouwman
 * @version $Revision$ $Date$
 */
@Slf4j
public class FaceList
	extends HierarchyChunk
{
	/**
	 * Array of faces in list.
	 */
	private Triangle @Nullable [] faces = null;

	public static class FaceMaterial
		extends DataChunk
	{
		public String name;
		public int[]  faces;

		/**
		 * Constructor of Chunk with ChunkID to be used when the Chunk is read from
		 * inputstream.
		 *
		 * @param id ID of the chunk.
		 */
		public FaceMaterial( int id )
		{
			super( id );
			if ( Ab3dsFile.DEBUG ) log.debug( "  - Reading face materials" );
		}

		public FaceMaterial( String name )
		{
			this( TRI_MATERIAL );
			this.name = name;
		}

		public long getSize()
		{
			return HEADER_SIZE + STRING_SIZE( name ) + INT_SIZE + faces.length * INT_SIZE;
		}

		public void read( Ab3dsInputStream is )
			throws IOException
		{
			readHeader( is );

			name = is.readString();
			if ( Ab3dsFile.DEBUG )
				log.debug( "  Material = {}", name );

			faces = new int[ is.readInt() ];
			for ( int i = 0; i < faces.length; i++ )
				faces[ i ] = is.readInt();
		}

		public void write( Ab3dsOutputStream os )
			throws IOException
		{
			writeHeader( os );

			os.writeString( name );

			os.writeInt( faces.length );
			for ( int i = 0; i < faces.length; i++ )
				os.writeInt( faces[ i ] );
		}

		public void set( int[] faces )
		{
			this.faces = faces;
		}
	}

	/**
	 * This class defines a tringular face.
	 */
	public static class Triangle
	{
		/**
		 * Vertex index for first corner of triangle.
		 */
		private final int v1;

		/**
		 * Vertex index for second corner of triangle.
		 */
		private final int v2;

		/**
		 * Vertex index for third corner of triangle.
		 */
		private final int v3;

		private final int info;

		public Triangle( int v1 , int v2 , int v3 , int info )
		{
			this.v1 = v1;
			this.v2 = v2;
			this.v3 = v3;
			this.info = info;
		}

		public int getVertex( int index )
		{
			switch( index )
			{
				case 1 ->
				{
					return v1;
				}
				case 2 ->
				{
					return v2;
				}
				case 3 ->
				{
					return v3;
				}
			}
			throw new RuntimeException( "Face always has 3 vertices (index 1..3)" );
		}
	}

	/**
	 * No-op constructor for generation purposes.
	 */
	public FaceList()
	{
		this( TRI_FACEL1 );
	}

	/**
	 * Constructor of Chunk with ChunkID to be used
	 * when the Chunk is read from inputstream.
	 *
	 * @param   id      ID of the chunk.
	 */
	public FaceList( int id )
	{
		super( id );

		if ( Ab3dsFile.DEBUG )
			log.debug( "  - Reading face list" );
	}

	/**
	 * Get face at specified index.
	 *
	 * @param   index   Index of Face to get.
	 *
	 * @return  Face at specified index.
	 */
	public Triangle getFace( int index )
	{
		return faces[index];
	}

	/**
	 * Get total number of faces in list.
	 *
	 * return   Number of faces in list.
	 */
	public int getFaceCount()
	{
		return faces.length;
	}

	/**
	 * Set all faces at once.
	 *
	 * @param   faces   Array of new faces.
	 */
	public void set( Triangle[] faces )
	{
		this.faces = faces;
	}

	public long getSize()
	{
		return super.getSize() + INT_SIZE + faces.length * 4 * INT_SIZE;
	}

	public void read( Ab3dsInputStream is )
		throws IOException
	{
		readHeader( is );

		int faceCount = is.readInt();

		faces = new Triangle[ faceCount ];

		for ( int i = 0 ; i < faceCount ; i++ )
		{
			int v1   = is.readInt();
			int v2   = is.readInt();
			int v3   = is.readInt();
			int info = is.readInt();

			faces[ i ] = new Triangle( v1 , v2 , v3 , info );
		}

		readSubChunks( is );
	}

	public void write( Ab3dsOutputStream os )
		throws IOException
	{
		if ( Ab3dsFile.DEBUG )
			log.debug( "  - Writing face list" );

		writeHeader( os );

		os.writeInt( faces.length );

		for ( int i = 0 ; i < faces.length ; i++ )
		{
			os.writeInt( faces[i].v1 );
			os.writeInt( faces[i].v2 );
			os.writeInt( faces[i].v3 );
			os.writeInt( faces[i].info );
		}

		writeSubChunks( os );
	}

}
