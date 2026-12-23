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
import java.io.*;

import ab.j3d.*;

/**
 * This chunk specifies a list of vertices for a mesh.
 *
 * @author  Sjoerd Bouwman
 * @version $Revision$ $Date$
 */
@Slf4j
public class VertexList
	extends DataChunk
{
	private Vector3D[] vertices;

	/**
	 * Default constructor for generation purposes.
	 */
	public VertexList()
	{
		this( TRI_VERTEXLIST );
	}

	/**
	 * Constructor of Chunk with ChunkID to be used
	 * when the Chunk is read from inputstream.
	 *
	 * @param   id      ID of the chunk.
	 */
	public VertexList( int id )
	{
		super(id);
		if ( Ab3dsFile.DEBUG ) log.debug( "  - Reading vertext list" );
	}

	/**
	 * Returns the size in bytes of the chunk.
	 *
	 * @return  Size of the chunk in bytes.
	 */
	public long getSize()
	{
		return HEADER_SIZE + 2 + vertices.length * 3 * FLOAT_SIZE;
	}

	/**
	 * Get vertex at specified index.
	 *
	 * @param   i   Index of the vertex to get.
	 *
	 * @return  Vertex at index.
	 */
	public Vector3D getVertex( int i )
	{
		return vertices[i];
	}

	/**
	 * Get total amount of vertices in list.
	 *
	 * @return  Vertex count.
	 */
	public int getVertexCount()
	{
		return vertices.length;
	}

	/**
	 * Reads the chunk from the input stream.
	 *
	 * @param   is  Stream to read from.
	 *
	 * @throws IOException when an io error occurred.
	 */
	public void read( Ab3dsInputStream is )
		throws IOException
	{
		readHeader( is );

		int vertexCount = is.readInt();

		vertices = new Vector3D[ vertexCount ];

		for ( int i = 0 ; i < vertexCount ; i++ )
		{
			float x = is.readFloat();
			float y = is.readFloat();
			float z = is.readFloat();
			vertices[i] = new Vector3D( x , y , z );
		}
	}

	/**
	 * Set all vertices at once.
	 *
	 * @param   vertices    Array of new vertices.
	 */
	public void set( Vector3D[] vertices )
	{
		this.vertices = vertices;
	}

	/**
	 * Writes the chunk the output stream.
	 *
	 * @param   os  Stream to write to.
	 *
	 * @throws IOException when an io error occurred.
	 */
	public void write( Ab3dsOutputStream os )
		throws IOException
	{
		if ( Ab3dsFile.DEBUG )
			log.debug( "  - Writing vertex list" );

		writeHeader( os );

		os.writeInt( vertices.length );

		for ( int i = 0 ; i < vertices.length ; i++ )
		{
			os.writeFloat( (float)vertices[ i ].x );
			os.writeFloat( (float)vertices[ i ].y );
			os.writeFloat( (float)vertices[ i ].z );
		}
	}
}
