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

import ab.j3d.*;

/**
 * Type   : {@link #EDIT_3DS}
 * Parent : {@link #MAIN_3DS}
 *
 * @noinspection JavaDoc,PublicField,InstanceVariableMayNotBeInitialized
 */
class EditableObjectChunk
	extends Chunk
{
	Map<String,MaterialChunk> materials;

	Map<String,TriangleMeshChunk> meshes;

	Map<String,LightChunk> lights;

	Map<String,CameraChunk> cameras;

	float masterScale;

	float shadowMapRange;

	float rayTraceBias;

	Vector3f oConstPlanes;

	Color4 ambientColor;

	Color4 backgroundColor;

	String backgroundBigMap;

	boolean useBackgroundColor;

	float shadowBias;

	short shadowMapSize;

	LayeredFogChunk fogOptions;

	FogChunk fog;

	DistanceQueueChunk distanceQueue;

	EditableObjectChunk( InputStream in, int chunkType, int remainingChunkBytes )
		throws IOException
	{
		super( in, chunkType, remainingChunkBytes );
	}

	@Override
	protected void processChunk( InputStream in, int chunkType, int remainingChunkBytes )
		throws IOException
	{
		materials = new HashMap<String,MaterialChunk>();
		meshes = new HashMap<String,TriangleMeshChunk>();
		lights = new HashMap<String,LightChunk>();
		cameras = new HashMap<String,CameraChunk>();

		super.processChunk( in, chunkType, remainingChunkBytes );
	}

	@Override
	protected void processChildChunk( InputStream in, int chunkType, int remainingChunkBytes )
		throws IOException
	{
		ColorChunk colorChunk;

		switch ( chunkType )
		{
			case MASTER_SCALE :
				masterScale = readFloat( in );
				break;

			case SHADOW_MAP_RANGE :
				shadowMapRange = readFloat( in );
				break;

			case RAYTRACE_BIAS :
				rayTraceBias = readFloat( in );
				break;

			case O_CONSTS :
				oConstPlanes = new Vector3f( readFloat( in ), readFloat( in ), readFloat( in ) );
				break;

			case GEN_AMB_COLOR :
				colorChunk = new ColorChunk( in, chunkType, remainingChunkBytes );
				ambientColor = colorChunk.getColor();
				break;

			case BACKGRD_COLOR :
				colorChunk = new ColorChunk( in, chunkType, remainingChunkBytes );
				backgroundColor = colorChunk.getColor();
				break;

			case BACKGRD_BITMAP :
				backgroundBigMap = readCString( in );
				break;

			case USE_BCK_COLOR :
				useBackgroundColor = true;
				break;

			case FOG_FLAG :
				fog = new FogChunk( in, chunkType, remainingChunkBytes );
				break;

			case SHADOW_BIAS :
				shadowBias = readFloat( in );
				break;

			case SHADOW_MAP_SIZE :
				shadowMapSize = readShort( in );
				break;

			case LAYERED_FOG_OPT :
				fogOptions = new LayeredFogChunk( in, chunkType, remainingChunkBytes );
				break;

			case DISTANCE_QUEUE :
				distanceQueue = new DistanceQueueChunk( in, chunkType, remainingChunkBytes );
				break;

			case NAMED_OBJECT :
				var namedObjectChunk = new NamedObjectChunk( in, chunkType, remainingChunkBytes );

				Chunk content = namedObjectChunk.content;
				if ( content instanceof TriangleMeshChunk )
				{
					meshes.put( namedObjectChunk.name, (TriangleMeshChunk)content );
				}
				else if ( content instanceof LightChunk )
				{
					lights.put( namedObjectChunk.name, (LightChunk)content );
				}
				else if ( content instanceof CameraChunk )
				{
					cameras.put( namedObjectChunk.name, (CameraChunk)content );
				}
				else
				{
					throw new IOException( "Unrecognized named object '" + namedObjectChunk.name + " ' content: " + content );
				}
				break;

			case MAT_BLOCK :
				var material = new MaterialChunk( in, chunkType, remainingChunkBytes );
				materials.put( material.name, material );
				break;

			default : // Ignore unknown chunks
				skipFully( in, remainingChunkBytes );
		}
	}
}
