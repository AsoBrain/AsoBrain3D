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

import java.io.*;
import java.util.*;

import org.jetbrains.annotations.*;

/**
 * This chunk is the base class for any chunk that has subchunks.
 * The class itself can be used for chunks that only holds subchunks (no data).
 *
 * @author  Sjoerd Bouwman
 * @version $Revision$ $Date$
 */
public class HierarchyChunk
	extends Chunk
{
	/**
	 * Collection of subchunks.
	 */
	private final List<Chunk> chunks = new ArrayList<Chunk>();

	/**
	 * Constructor of Chunk with ChunkID to be used
	 * when the Chunk is read from inputstream.
	 *
	 * @param   id      ID of the chunk.
	 */
	public HierarchyChunk( int id )
	{
		super( id );
		if ( Ab3dsFile.DEBUG )
			System.out.println( "New Hierarchy Chunk ID = " + getHex( id ) );
	}

	/**
	 * Adds a new chunk to the hierarchy.
	 *
	 * @param   chunk   The new chunk.
	 */
	public final void add( Chunk chunk )
	{
		chunks.add( chunk );
	}

	/**
	 * Get the chunk at the specified index.
	 *
	 * @param   index   Index of the chunk to get.
	 *
	 * @return  the chunk at specified index.
	 */
	public final Chunk getChunk( int index )
	{
		List<Chunk> chunks = getChunks();
		return chunks.get( index );
	}

	/**
	 * Gets the number of chunks in this hierarchy chunk.
	 *
	 * @return  the number of subchunks.
	 */
	public final int getChunkCount()
	{
		List<Chunk> chunks = getChunks();
		return chunks.size();
	}

	/**
	 * Gets all subchunks.
	 *
	 * @return  List containing all subchunks of this chunk.
	 */
	public final List<Chunk> getChunks()
	{
		return chunks;
	}

	/**
	 * Get all subchunks of this chunks with the specified ID.
	 *
	 * @param   id      ID of chunks to get.
	 *
	 * @return  List with all chunks matching the ID.
	 */
	public final List<Chunk> getChunksByID( int id )
	{
		List<Chunk> collect = new ArrayList<Chunk>();

		for ( int i = 0 ; i < getChunkCount() ; i++ )
		{
			Chunk chunk = getChunk( i );
			if ( chunk.getID() == id )
			{
				collect.add( chunk );
			}
		}

		return collect;
	}

	/**
	 * Gets the first occurence of a chunk with specified ID.
	 *
	 * @param   id  ID of the Chunk to get.
	 *
	 * @return  Chunk with specified ID or null if not found.
	 */
	@Nullable
	public final Chunk getFirstChunkByID( int id )
	{
		Chunk result = null;

		for ( int i = 0 ; i < getChunkCount() ; i++ )
		{
			Chunk chunk = getChunk( i );
			if ( chunk.getID() == id )
			{
				result = chunk;
				break;
			}
		}

		return result;
	}

	@Override
	public long getSize()
	{
		List<Chunk> sub = getChunks();

		int size = 0;
		for ( Chunk chunk : sub )
		{
			size += (int)chunk.getSize();
		}

		return HEADER_SIZE + (long)size;
	}

	@Override
	public void read( Ab3dsInputStream is )
		throws IOException
	{
		readHeader( is );
		if ( Ab3dsFile.DEBUG )
			System.out.println( "size = " + chunkSize );
		readSubChunks( is );
	}

	/**
	 * Reads all subchunks of the hierarchchunk from inputstream.
	 *
	 * @param   is      Stream to read from.
	 *
	 * @throws IOException when an io error occurred.
	 */
	public final void readSubChunks( Ab3dsInputStream is )
		throws IOException
	{
		int id = is.readInt();
		while ( !is.isEOF() && is.getPointer() < chunkEnd )
		{
			if ( Ab3dsFile.DEBUG )
			{
				System.out.println( this + " found id : " + getHex(id) + " at " + is.getPointer() );
			}

			Chunk sub = createChunk( id, this );
			sub.read( is );
			List<Chunk> chunks = getChunks();
			chunks.add( sub );

			if ( is.getPointer() < chunkEnd )
			{
				id = is.readInt();
			}
		}
	}

	@Override
	public void write( Ab3dsOutputStream os )
		throws IOException
	{
		writeHeader( os );
		writeSubChunks( os );
	}

	/**
	 * Writes all subchunks to the outputstream.
	 *
	 * @param   os      Stream to write to.
	 *
	 * @throws IOException when an io error occurred.
	 */
	public final void writeSubChunks( Ab3dsOutputStream os )
		throws IOException
	{
		List<Chunk> sub = getChunks();
		for ( Chunk chunk : sub )
		{
			chunk.write( os );
		}
	}

}
