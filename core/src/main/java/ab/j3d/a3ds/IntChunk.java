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

import java.io.IOException;

/**
 * This chunk simply holds an integer value.
 *
 * @author  Sjoerd Bouwman
 * @version $Revision$ $Date$
 */
public class IntChunk
	extends DataChunk
{
	/**
	 * Integer value of chunk.
	 */
	public int value;

	/**
	 * Constructor of Chunk with ChunkID to be used when the Chunk is read from
	 * inputstream.
	 *
	 * @param id ID of the chunk.
	 */
	public IntChunk( int id )
	{
		this( id , 0 );
	}

	/**
	 * DoubleByteChunk constructor comment.
	 *
	 * @param id int
	 */
	public IntChunk( int id , int value )
	{
		super( id );
		this.value = value;
	}

	/**
	 * Get integer value of chunk.
	 *
	 * @return  Integer value of chunk.
	 */
	public int getValue()
	{
		return value;
	}

	/**
	 * Set integer value of chunk.
	 *
	 * @param   value   Integer value of chunk.
	 */
	public void setValue( int value )
	{
		this.value = value;
	}

	public long getSize()
	{
		return HEADER_SIZE + INT_SIZE;
	}

	public void read( Ab3dsInputStream is )
		throws IOException
	{
		readHeader( is );
		setValue( is.readInt() );
	}

	public void write( Ab3dsOutputStream os )
		throws IOException
	{
		writeHeader( os );
		os.writeInt( getValue() );
	}
}
