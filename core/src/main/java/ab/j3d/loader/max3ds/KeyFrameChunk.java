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

import org.jspecify.annotations.*;
import java.awt.*;
import java.io.*;
import java.util.*;

import ab.j3d.*;

/**
 * <pre>
 * Type   : {@link #KEY_OBJECT},
 *          {@link #KEY_CAM_TARGET},
 *          {@link #KEY_CAMERA_OBJECT},
 *          {@link #KEY_OMNI_LI_INFO},
 *          {@link #KEY_AMB_LI_INFO},
 *          {@link #KEY_SPOT_TARGET},
 *          {@link #KEY_SPOT_OBJECT}
 * Parent : {@link #KEYFRAMES} ({@link KeyFramesChunk})
 * </pre>
 * @noinspection JavaDoc,PublicField,InstanceVariableMayNotBeInitialized
 */
class KeyFrameChunk
	extends Chunk
{
	String name;

	short parent;

	short id;

	Vector3f pivot;

	ArrayList<Frame> track;

	float morphSmoothAngle;

	Vector3f boundingBoxMin;

	Vector3f boundingBoxMax;

	KeyFrameChunk( InputStream in, int chunkType, int remainingChunkBytes )
		throws IOException
	{
		super( in, chunkType, remainingChunkBytes );
	}

	@Override
	protected void processChunk( InputStream in, int chunkType, int remainingChunkBytes )
		throws IOException
	{
		track = new ArrayList<Frame>();
		super.processChunk( in, chunkType, remainingChunkBytes );
	}

	@Override
	protected void processChildChunk( InputStream in, int chunkType, int remainingChunkBytes )
		throws IOException
	{
		switch ( chunkType )
		{
			case NODE_ID :
				id = readShort( in );
				break;

			case TRACK_HEADER :
				name = readCString( in );
				 readShort( in ); /* flag1 */
				readShort( in ); /* flag2 */
				parent = readShort( in );
				break;

			case TRACK_PIVOT :
				pivot = new Vector3f( readFloat( in ), readFloat( in ), readFloat( in ) );
				break;

			case TRACK_POS_TAG :
				readShort( in ); /* flags */
				readLong( in ); /* unknown */

				for ( int frameCount = readInt( in ); --frameCount >= 0; )
				{
					Frame frame = getFrame( readInt( in ) ); /* frame number */
					readShort( in ); /* acceleration data */

					frame.position = new Vector3f( readFloat( in ), readFloat( in ), readFloat( in ) );
				}
				break;

			case TRACK_ROT_TAG :
				readShort( in ); /* flags */
				readLong( in ); /* unknown */

				for ( int frameCount = readInt( in ); --frameCount >= 0; )
				{
					Frame frame = getFrame( readInt( in ) ); /* frame number */
					readShort( in ); /* acceleration data */

					float angle = readFloat( in );
					float axisX = readFloat( in );
					float axisY = readFloat( in );
					float axisZ = readFloat( in );

					frame.rotation = Matrix3D.getRotationTransform( 0.0, 0.0, 0.0, (double)axisX, (double)axisY, (double)axisZ, (double)angle );
				}
				break;

			case TRACK_SCL_TAG :
				readShort( in ); /* flags */
				readLong( in ); /* unknown */

				for ( int frameCount = readInt( in ); --frameCount >= 0; )
				{
					Frame frame = getFrame( readInt( in ) ); /* frame number */
					readShort( in ); /* acceleration data */

					frame.scale = new Vector3f( readFloat( in ), readFloat( in ), readFloat( in ) );
				}
				break;

			case MORPH_SMOOTH :
				morphSmoothAngle = readFloat( in );
				break;

			case KEY_FOV_TRACK :
				readShort( in ); /* flags */
				readLong( in ); /* unknown */

				for ( int frameCount = readInt( in ); --frameCount >= 0; )
				{
					Frame frame = getFrame( readInt( in ) ); /* frame number */
					readShort( in ); /* acceleration data */

					frame.fieldOfView = readFloat( in );
				}
				break;

			case KEY_ROLL_TRACK :
				readShort( in ); /* flags */
				readLong( in ); /* unknown */

				for ( int frameCount = readInt( in ); --frameCount >= 0; )
				{
					Frame frame = getFrame( readInt( in ) ); /* frame number */
					readShort( in ); /* acceleration data */

					frame.roll = readFloat( in );
				}
				break;

			case KEY_COLOR_TRACK :
				readShort( in ); /* flags */
				readLong( in ); /* unknown */

				for ( int frameCount = readInt( in ); --frameCount >= 0; )
				{
					Frame frame = getFrame( readInt( in ) ); /* frame number */
					readShort( in ); /* acceleration data */

					frame.color = new Color( readFloat( in ), readFloat( in ), readFloat( in ), 1.0f );
				}
				break;

			case KEY_HOTSPOT_TRACK :
				readShort( in ); /* flags */
				readLong( in ); /* unknown */

				for ( int frameCount = readInt( in ); --frameCount >= 0; )
				{
					Frame frame = getFrame( readInt( in ) ); /* frame number */
					readShort( in ); /* acceleration data */

					frame.hotSpot = readFloat( in );
				}
				break;

			case KEY_FALLOFF_TRACK :
				readShort( in ); /* flags */
				readLong( in ); /* unknown */

				for ( int frameCount = readInt( in ); --frameCount >= 0; )
				{
					Frame frame = getFrame( readInt( in ) ); /* frame number */
					readShort( in ); /* acceleration data */

					frame.fallOff = readFloat( in );
				}
				break;

			case BOUNDING_BOX :
				boundingBoxMin = new Vector3f( readFloat( in ), readFloat( in ), readFloat( in ) );
				boundingBoxMax = new Vector3f( readFloat( in ), readFloat( in ), readFloat( in ) );
				break;

			case INSTANCE_NAME :
				name = readCString( in );
				break;

			default : // Ignore unknown chunks
				skipFully( in, remainingChunkBytes );
		}
	}

	private Frame getFrame( int number )
	{
		Frame result = null;

		ArrayList<Frame> track = this.track;

		int i;
		for ( i = 0; i < track.size(); i++ )
		{
			Frame frame = track.get( i );

			if ( number > frame.number )
			{
				break;
			}

			if ( number == frame.number )
			{
				result = frame;
				break;
			}
		}

		if ( result == null )
		{
			result = new Frame();
			result.number = number;
			track.add( i, result );
		}

		return result;
	}

	public static class Frame
	{
		public int number = 0;

		public @Nullable Vector3f position = null;

		public @Nullable Matrix3D rotation = null;

		public @Nullable Vector3f scale = null;

		public float fieldOfView = 0.0f;

		public float roll = 0.0f;

		public @Nullable String morphName = null;

		public float hotSpot = 0.0f;

		public float fallOff = 0.0f;

		public @Nullable Color color = null;
	}
}
