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
package ab.j3d.loader.max3ds;

import java.io.*;

import ab.j3d.*;

/**
 * Type   : {@link #LIGHT_SPOTLIGHT}
 * Parent : {@link #LIGHT_OBJ}
 *
 * @noinspection JavaDoc,PublicField,InstanceVariableMayNotBeInitialized
 */
class SpotLightChunk
	extends Chunk
{
	Vector3f target;

	float hotSpot;

	float fallOff;

	boolean shadowed;

	float roll;

	short shadowSize;

	float bias;

	float shadowFilter;

	float shadowBias;

	boolean seeCone;

	boolean spotOvershoot;

	SpotLightChunk( InputStream in, int chunkType, int remainingChunkBytes )
		throws IOException
	{
		super( in, chunkType, remainingChunkBytes );
	}

	@Override
	protected void processChunk( InputStream in, int chunkType, int remainingChunkBytes )
		throws IOException
	{
		target = new Vector3f( readFloat( in ), readFloat( in ), readFloat( in ) );
		hotSpot = readFloat( in );
		fallOff = readFloat( in );

		super.processChunk( in, chunkType, remainingChunkBytes - 5 * 4 );
	}

	@Override
	protected void processChildChunk( InputStream in, int chunkType, int remainingChunkBytes )
		throws IOException
	{
		switch ( chunkType )
		{
			case LIGHT_SPOT_ROLL :
				roll = readFloat( in );
				break;

			case LIGHT_SPOT_SHADOWED :
				shadowed = true;
				break;

			case LIGHT_SPOT_BIAS :
				bias = readFloat( in );
				break;

			case LIGHT_LOC_SHADOW :
				shadowBias   = readFloat( in );
				shadowFilter = readFloat( in );
				shadowSize   = readShort( in );
				break;

			case LIGHT_SEE_CONE :
				seeCone = true;
				break;

			case LIGHT_SPOT_OVERSHOOT :
				spotOvershoot = true;
				break;

			default : // Ignore unknown chunks
				skipFully( in, remainingChunkBytes );
		}
	}
}
