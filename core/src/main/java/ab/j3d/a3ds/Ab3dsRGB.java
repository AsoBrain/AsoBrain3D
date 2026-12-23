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
 * This chunk specifies a RGB color value.
 *
 * @author  Sjoerd Bouwman
 * @version $Revision$ $Date$
 */
public class Ab3dsRGB extends DataChunk
{
	/**
	 * If true, the color is specified by floats, otherwise by ints.
	 */
	private final boolean floats;

	/**
	 * <code>true</code> is the color is gamma-corrected.
	 */
	private boolean gamma;

	/**
	 * Float value (0..1) of color's red segment.
	 */
	private float fr;

	/**
	 * Float value (0..1) of color's green segment.
	 */
	private float fg;

	/**
	 * Float value (0..1) of color's blue segment.
	 */
	private float fb;

	/**
	 * Integer value (0..255) of color's red segment.
	 */
	private byte  r;

	/**
	 * Integer value (0..255) of color's green segment.
	 */
	private byte  g;

	/**
	 * Integer value (0..255) of color's blue segment.
	 */
	private byte  b;

	/**
	 * Constructs a rgb color with specified float values.
	 *
	 * @param   r   Red segment (0..1).
	 * @param   g   Green segment (0..1).
	 * @param   b   Blue segment (0..1).
	 */
	public Ab3dsRGB( float r , float g , float b )
	{
		this( RGB_FLOAT, true, false );
		fr = r;
		fg = g;
		fb = b;
	}

	/**
	 * Constructor of Chunk with ChunkID to be used
	 * when the Chunk is read from inputstream.
	 *
	 * @param   id      ID of the chunk.
	 * @param   floats  If true, the rgb is specified as floats, otherwise with bytes.
	 * @param   gamma   <code>true</code> is the color is gamma-corrected.
	 */
	public Ab3dsRGB( int id, boolean floats, boolean gamma )
	{
		super( id );

		this.floats = floats;
		this.gamma  = gamma;
		fr     = 0.0f;
		fg     = 0.0f;
		fb     = 0.0f;
		r      = (byte)0;
		g      = (byte)0;
		b      = (byte)0;

		if ( Ab3dsFile.DEBUG )
			System.out.println( "  - RGB " + (floats?"floats":"bytes") );
	}

	/**
	 * Constructs a rgb color with specified int values.
	 *
	 * @param   r   Red segment (0..255).
	 * @param   g   Green segment (0..255).
	 * @param   b   Blue segment (0..255).
	 */
	public Ab3dsRGB( int r , int g , int b )
	{
		this( RGB_BYTE, false, false );

		this.r      = (byte)r;
		this.g      = (byte)g;
		this.b      = (byte)b;
	}

	public long getSize()
	{
		return HEADER_SIZE + (floats ? 3*FLOAT_SIZE : 3*BYTE_SIZE);
	}

	public void read( Ab3dsInputStream is )
		throws IOException
	{
		readHeader( is );

		if ( floats )
		{
			fr = is.readFloat();
			fg = is.readFloat();
			fb = is.readFloat();
		}
		else
		{
			r = is.readByte();
			g = is.readByte();
			b = is.readByte();
		}
	}

	public void write( Ab3dsOutputStream os )
		throws IOException
	{
		writeHeader( os );

		if ( floats )
		{
			os.writeFloat( fr );
			os.writeFloat( fg );
			os.writeFloat( fb );
		}
		else
		{
			os.writeByte( r );
			os.writeByte( g );
			os.writeByte( b );
		}
	}

	/**
	 * Returns a String representation of this chunk.
	 *
	 * @return  this chunk as a string.
	 */
	public String toString()
	{
		String result;

		if ( floats )
			result = "R:" + fr + " G:" + fg + " B:" + fb;
		else
			result = "R:" + ( r & 0xff ) + " G:" + ( g & 0xff ) + " B:" + ( b & 0xff );

		return result;
	}

	/**
	 * Converts the given byte to a float in the range from 0.0 to 1.0.
	 *
	 * @param   b   Byte value.
	 *
	 * @return  Float value.
	 */
	private static float byteToFloat( byte b )
	{
		return (float)( (int)b & 0xff ) / 255.0f;
	}

	/**
	 * Returns the red component of this color.
	 *
	 * @return  Red component, between 0.0 and 1.0.
	 */
	public float getRed()
	{
		return floats ? fr : byteToFloat( r );
	}

	/**
	 * Returns the green component of this color.
	 *
	 * @return  Green component, between 0.0 and 1.0.
	 */
	public float getGreen()
	{
		return floats ? fg : byteToFloat( g );
	}

	/**
	 * Returns the blue component of this color.
	 *
	 * @return  Blue component, between 0.0 and 1.0.
	 */
	public float getBlue()
	{
		return floats ? fb : byteToFloat( b );
	}

	/**
	 * Returns whether the color is gamma-corrected.
	 *
	 * @return  <code>true</code> if the color is gamma-corrected.
	 */
	public boolean isGamma()
	{
		return gamma;
	}
}
