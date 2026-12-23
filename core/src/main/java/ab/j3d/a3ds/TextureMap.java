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

/**
 * Material texture map chunk.
 * Also applies to material masks.
 *
 * @author  Sjoerd Bouwman
 * @version $Revision$ $Date$
 */
public class TextureMap extends DataChunk
{
	private int amount;
	private String path;
	private int options;
	private float blur;
	/**
	 * Constructor of Chunk with ChunkID to be used
	 * when the Chunk is read from inputstream.
	 *
	 * @param   id      ID of the chunk.
	 */
	public TextureMap( int id )
	{
		super( id );
	}

	/**
	 * Peturns the path to the texture image.
	 *
	 * @return  Texture image path.
	 */
	public String getPath()
	{
		return path;
	}

	/**
	 * Returns the size in bytes of the chunk.
	 *
	 * @return  the size of the chunk in bytes.
	 */
	public long getSize()
	{
		long size = HEADER_SIZE;	// the chunk itself

		size+= HEADER_SIZE + INT_SIZE;	// amount
		size+= HEADER_SIZE + STRING_SIZE( path ); 	// path
		size+= HEADER_SIZE + INT_SIZE;	// map options
		size+= HEADER_SIZE + FLOAT_SIZE;	// map filtering blur

		return size;
	}

	/**
	 * Reads the chunk from the input stream.
	 *
	 * @param   is	the stream to read from.
	 *
	 * @throws IOException when an io error occurred.
	 */
	public void read( Ab3dsInputStream is )
		throws IOException
	{
		readHeader( is );

		/*
		 * Read properties.
		 */
		int id = is.readInt();
		long size = is.readLong();

		while ( !is.isEOF() && is.getPointer() < chunkEnd )
		{
			switch ( id )
			{
				case DOUBLE_BYTE		: amount = is.readInt();		break;
				case MAP_PATH			: path = is.readString();		break;
				case MAP_OPTIONS		: options = is.readInt();		break;
				case MAP_BLUR			: blur = is.readFloat();		break;

				default 				: is.skip( size - HEADER_SIZE );		// skip unknown chunks.
			}

			if ( is.getPointer() < chunkEnd )
			{
				id = is.readInt();
				size = is.readLong();
			}
		}

		if ( Ab3dsFile.DEBUG ) System.out.println( "  Map = " + path );
	}

	/**
	 * Set parameters for TextureMap
	 *
	 * @param   amount	opacity percentage
	 * @param   path	location of map.
	 * @param   options	options (don't know).
	 * @param   blur	blur amount.
	 */
	public void set( int amount , String path , int options , float blur )
	{
		this.amount = amount;
		this.path = path;
		this.options = options;
		this.blur = blur;
	}

	/**
	 * Writes the chunk the output stream.
	 *
	 * @param   os	the stream to write to.
	 *
	 * @throws IOException when an io error occurred.
	 */
	public void write( Ab3dsOutputStream os )
		throws IOException
	{
		writeHeader( os );

		os.writeInt( DOUBLE_BYTE );
		os.writeLong( HEADER_SIZE + INT_SIZE );
		os.writeInt( amount );

		os.writeInt( MAP_PATH );
		os.writeLong( HEADER_SIZE + STRING_SIZE( path ) );
		os.writeString( path );

		os.writeInt( MAP_OPTIONS );
		os.writeLong( HEADER_SIZE + INT_SIZE );
		os.writeInt( options );

		os.writeInt( MAP_BLUR );
		os.writeLong( HEADER_SIZE + FLOAT_SIZE );
		os.writeFloat( blur );
	}
}
