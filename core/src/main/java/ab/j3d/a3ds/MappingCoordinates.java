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
import java.io.*;

/**
 * Texture mapping coordinates.
 *
 * @author  Sjoerd Bouwman
 * @version $Revision$ $Date$
 */
@Slf4j
public class MappingCoordinates
	extends DataChunk
{
	/**
	 * Texture X-coordinate for each vertex (a.k.a. U-coordinates).
	 */
	private float @Nullable [] mapX;

	/**
	 * Texture Y-coordinate for each vertex (a.k.a. V-coordinates).
	 */
	private float @Nullable [] mapY;

	/**
	 * Constructor of Chunk with ChunkID to be used
	 * when the Chunk is read from inputstream.
	 *
	 * @param   id      ID of the chunk.
	 */
	public MappingCoordinates( int id )
	{
		super( id );

		mapX = null;
		mapY = null;

		if ( Ab3dsFile.DEBUG )
			log.debug( "Mapping coordinates" );
	}

	/**
	 * Returns the texture U-coordinate for the specified vertex.
	 *
	 * @param   vertexIndex     Vertex index.
	 *
	 * @return  U-coordinate for the vertex.
	 */
	public float getMapU( int vertexIndex )
	{
		return mapX[ vertexIndex ];
	}

	/**
	 * Returns the texture V-coordinate for the specified vertex.
	 *
	 * @param   vertexIndex     Vertex index.
	 *
	 * @return  V-coordinate for the vertex.
	 */
	public float getMapV( int vertexIndex )
	{
		return mapY[ vertexIndex ];
	}

	public long getSize()
	{
		return HEADER_SIZE + INT_SIZE + 2 * mapX.length * FLOAT_SIZE;
	}

	public void read( Ab3dsInputStream is )
		throws IOException
	{
		readHeader( is );

		int count = is.readInt();

		mapX = new float[ count ];
		mapY = new float[ count ];

		for ( int i = 0 ; i < count ; i++ )
		{
			mapX[ i ] = is.readFloat();
			mapY[ i ] = is.readFloat();
		}

		if ( Ab3dsFile.DEBUG )
		{
			log.debug( "Mapping" );
			for ( int i = 0 ; i < count ; i++ )
			{
				log.debug( "Vertex : {} x:{} y:{}", i, mapX[ i ], mapY[ i ] );
			}
		}
	}

	public void write( Ab3dsOutputStream os )
		throws IOException
	{
		writeHeader( os );

		os.writeInt( mapX.length );

		for ( int i = 0 ; i < mapX.length ; i++ )
		{
			os.writeFloat( mapX[ i ] );
			os.writeFloat( mapY[ i ] );
		}
	}

}
