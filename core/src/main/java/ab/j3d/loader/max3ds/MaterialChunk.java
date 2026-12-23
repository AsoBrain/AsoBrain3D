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
import ab.j3d.appearance.*;

/**
 * Type   : {@link #MAT_BLOCK}
 * Parent : {@link #EDIT_3DS}
 *
 * @noinspection JavaDoc,PublicField,InstanceVariableMayNotBeInitialized
 */
class MaterialChunk
	extends Chunk
{
	String name;

	BasicAppearance appearance;

	TextureMapChunk textureMapOne;

	TextureMapChunk textureMapTwo;

	TextureMapChunk reflectionMap;

	TextureMapChunk bumpMap;

	MaterialChunk( InputStream in, int chunkType, int remainingChunkBytes )
		throws IOException
	{
		super( in, chunkType, remainingChunkBytes );
	}

	@Override
	protected void processChunk( InputStream in, int chunkType, int remainingChunkBytes )
		throws IOException
	{
		appearance = new BasicAppearance();

		super.processChunk( in, chunkType, remainingChunkBytes );
	}

	@Override
	protected void processChildChunk( InputStream in, int chunkType, int remainingChunkBytes )
		throws IOException
	{
		BasicAppearance appearance = this.appearance;

		ColorChunk colorChunk;

		switch ( chunkType )
		{
			case MAT_NAME:
				name = readCString( in );
				break;

			case MAT_AMB_COLOR:
				colorChunk = new ColorChunk( in, chunkType, remainingChunkBytes );
				appearance.setAmbientColor( colorChunk.getColor() );
				break;

			case MAT_DIF_COLOR:
				colorChunk = new ColorChunk( in, chunkType, remainingChunkBytes );
				appearance.setDiffuseColor( colorChunk.getColor() );
				break;

			case MAT_SPEC_CLR:
				colorChunk = new ColorChunk( in, chunkType, remainingChunkBytes );
				appearance.setSpecularColor( colorChunk.getColor() );
				break;

			case MAT_SHINE:
				appearance.setShininess( (int)( 128.0f * new PercentageChunk( in, chunkType, remainingChunkBytes ).percentage ) );
				break;

			case MAT_ALPHA:
				Color4 oldDiffuseColor = appearance.getDiffuseColor();
				float newAlpha = 1.0f - new PercentageChunk( in, chunkType, remainingChunkBytes ).percentage;
				if ( newAlpha != oldDiffuseColor.getAlphaFloat() )
				{
					appearance.setDiffuseColor( new Color4f( oldDiffuseColor.getRedFloat(), oldDiffuseColor.getGreenFloat(), oldDiffuseColor.getBlueFloat(), newAlpha ) );
				}
				break;

			case IN_TRANC_FLAG:
				break;

			case TEXMAP_ONE:
				textureMapOne = new TextureMapChunk( in, chunkType, remainingChunkBytes );
				break;

			case MAT_TEX_BUMPMAP:
				bumpMap = new TextureMapChunk( in, chunkType, remainingChunkBytes );
				break;

			case MAT_SOFTEN:
				break;

			case MAT_REFL_BLUR:
				break;

			case MAT_WIRE_ABS:
				break;

			case MAT_REFLECT_MAP:
				reflectionMap = new TextureMapChunk( in, chunkType, remainingChunkBytes );
				break;

			case MAT_TWO_SIDED:
				/* how can we set this in the material? */
				break;

			case MAT_FALLOFF:
				break;

			case MAT_WIREFRAME_ON:
				break;

			case MAT_TEX2MAP:
				textureMapTwo = new TextureMapChunk( in, chunkType, remainingChunkBytes );
				break;

			default:
				skipFully( in, remainingChunkBytes );
		}
	}
}
