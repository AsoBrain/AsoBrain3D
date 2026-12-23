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
 * This chunk specifies a camera.
 * <pre>
 * Chunk ID :
 * - OBJ_CAMERA = 0x4700
 *
 * Parent chunk :
 * - EDIT_OBJECT = 0x4000
 * </pre>
 *
 * @author  Sjoerd Bouwman
 * @version $Revision$ $Date$
 */
public class Ab3dsCamera
	extends HierarchyChunk
{
	/**
	 * X-position of camera.
	 */
	private float x;

	/**
	 * Y-position of camera.
	 */
	private float y;

	/**
	 * Z-position of camera.
	 */
	private float z;

	/**
	 * Target X-position of camera.
	 */
	private float tx;

	/**
	 * Target Y-position of camera.
	 */
	private float ty;

	/**
	 * Target Z-position of camera.
	 */
	private float tz;

	/**
	 * Camera angle (tilt).
	 */
	private float bank;

	/**
	 * Lens specification in mm.
	 */
	private float lens;

	/**
	 * Default constructor. ID of chuck is always <code>OBJ_CAMERA</code>.
	 *
	 * @see     #OBJ_CAMERA
	 */
	public Ab3dsCamera()
	{
		super( OBJ_CAMERA );

		x    = 0;
		y    = 0;
		z    = 0;
		tx   = 0;
		ty   = 0;
		tz   = 0;
		bank = 0;
		lens = 0;
	}

	/**
	 * Returns the size in bytes of the chunk.
	 *
	 * @return  the size of the chunk in bytes.
	 */
	public long getSize()
	{
		return super.getSize() + 8 * FLOAT_SIZE;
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

		x = is.readFloat();
		y = is.readFloat();
		z = is.readFloat();

		tx = is.readFloat();
		ty = is.readFloat();
		tz = is.readFloat();

		bank = is.readFloat();
		lens = is.readFloat();

		readSubChunks( is );
	}

	/**
	 * Parameters for the camera.
	 *
	 * @param   x       X-position of camera
	 * @param   y       Y-position of camera
	 * @param   z       Z-position of camera
	 * @param   tx      Target x-position of camera
	 * @param   ty      Target y-position of camera
	 * @param   tz      Target z-position of camera
	 * @param   bank    Camera angle (tilt).
	 * @param   lens    Lens specification in mm.
	 */
	public void set( float x , float y , float z , float tx , float ty , float tz , float bank , float lens )
	{
		this.x = x;
		this.y = y;
		this.z = z;
		this.tx = tx;
		this.ty = ty;
		this.tz = tz;
		this.bank = bank;
		this.lens = lens;
	}

	/**
	 * Writes the chunk the output stream.
	 *
	 * @param   os      Stream to write to.
	 *
	 * @throws IOException when an io error occurred.
	 */
	public void write( Ab3dsOutputStream os )
		throws IOException
	{
		writeHeader( os );

		os.writeFloat( x );
		os.writeFloat( y );
		os.writeFloat( z );

		os.writeFloat( tx );
		os.writeFloat( ty );
		os.writeFloat( tz );

		os.writeFloat( bank );
		os.writeFloat( lens );

		writeSubChunks( os );
	}

}
