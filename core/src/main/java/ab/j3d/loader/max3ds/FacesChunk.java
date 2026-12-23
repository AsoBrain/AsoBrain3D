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
import java.util.*;

/**
 * Type   : {@link #FACES_ARRAY}
 * Parent : {@link #OBJ_TRIMESH}
 *
 * @noinspection JavaDoc,PublicField,InstanceVariableMayNotBeInitialized
 */
class FacesChunk
	extends Chunk
{
	int numberOfFaces;

	int[][] faces;

	int[] smoothingGroups;

	List<String> materialNames;

	List<int[]> materialIndices;

	FacesChunk( InputStream in, int chunkType, int remainingChunkBytes )
		throws IOException
	{
		super( in, chunkType, remainingChunkBytes );
	}

	@Override
	protected void processChunk( InputStream in, int chunkType, int remainingChunkBytes )
		throws IOException
	{
		int numberOfFaces = readUnsignedShort( in );

		int[][] faces = new int[ numberOfFaces ][];

		for ( int i = 0; i < numberOfFaces; i++ )
		{
			faces[ i ] = new int[] { readUnsignedShort( in ), readUnsignedShort( in ), readUnsignedShort( in ) };
			/*short flag =*/ readShort( in );
		}

		materialNames = new ArrayList<String>();
		materialIndices = new ArrayList<int[]>();
		this.numberOfFaces = numberOfFaces;
		this.faces = faces;

		super.processChunk( in, chunkType, remainingChunkBytes - ( 2 + numberOfFaces * ( 3 * 2 + 2 ) ) );
	}


	@Override
	protected void processChildChunk( InputStream in, int chunkType, int remainingChunkBytes )
		throws IOException
	{
		switch ( chunkType )
		{
			case SMOOTH_GROUP:
				readSmoothing( in );
				break;

			case MESH_MAT_GROUP:
				readMeshMaterialGroup( in );
				break;

			default : // Ignore unknown chunks
				skipFully( in, remainingChunkBytes );
		}
	}

	private void readMeshMaterialGroup( InputStream in )
		throws IOException
	{
		String name = readCString( in );

		int numberOfFaces = readUnsignedShort( in );

		int[] appliedFacesIndexes = new int[ numberOfFaces ];
		for ( int i = 0; i < numberOfFaces; i++ )
		{
			appliedFacesIndexes[ i ] = readUnsignedShort( in );
		}

		materialNames.add( name );
		materialIndices.add( appliedFacesIndexes );
	}

	private void readSmoothing( InputStream in )
		throws IOException
	{
		int numberOfFaces = this.numberOfFaces;

		int[] smoothingGroups = new int[ numberOfFaces ];
		for ( int i = 0; i < numberOfFaces; i++ )
		{
			smoothingGroups[ i ] = readInt( in );
		}

		this.smoothingGroups = smoothingGroups;
	}
}
