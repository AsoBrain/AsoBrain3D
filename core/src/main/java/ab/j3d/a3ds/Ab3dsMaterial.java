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

import lombok.*;
import lombok.extern.slf4j.*;
import org.jspecify.annotations.*;
import java.io.*;

/**
 * This chunk specifies a material definition.
 * <pre>
 * Chunk ID :
 * - EDIT_MATERIAL      = 0xAFFF
 *
 * Parent chunk :
 * - EDIT3DS            = 0x3D3D
 *
 * Possible sub chunks :
 * - MAT_NAME           = 0xA000
 * - MAT_AMBIEN         = 0xA010
 * - MAT_DIFFUSE        = 0xA020
 * - MAT_SPECULAR       = 0xA030
 * - MAT_SHININESS      = 0xA040
 * - MAT_SHINSTRENGTH   = 0xA041
 * - MAT_TRANSPARENCY   = 0xA050
 * - MAT_TRANSFALLOFF   = 0xA052
 * - MAT_REFLECTBLUR    = 0xA053
 * - MAT_TYPE           = 0xA100
 * - MAT_ILLUMINATION   = 0xA084
 * - MAT_WIRETHICKNESS  = 0xA087
 * </pre>
 *
 * @author  Sjoerd Bouwman
 * @version $Revision$ $Date$
 */
@Slf4j
public class Ab3dsMaterial
	extends DataChunk
{
	/**
	 * Material type (Max: shader basic): flat.
	 */
	public static final int TYPE_FLAT  = 1;

	/**
	 * Material type (Max: shader basic): gouraud.
	 */
	public static final int TYPE_GOUR  = 2;

	/**
	 * Material type (Max: shader basic): phong.
	 */
	public static final int TYPE_PHONG = 3;

	/**
	 * Material type (Max: shader basic): metalic.
	 */
	public static final int TYPE_METAL = 4;

	/*
	 * Material properties.
	 */
	@Getter
	private String name;
	@Getter
	private Ab3dsRGB ambient;
	@Getter
	private Ab3dsRGB diffuse;
	@Getter
	private Ab3dsRGB specular;
	@Getter
	private int shininess; // Max: Glossiness
	@Getter
	private int shinstrength; // Max: Specular level
	private int transparency = 0; // Max: 0 = opacity 100%
	@Getter
	private int transfalloff = 0;
	@Getter
	private int reflectblur = 0;
	@Getter
	private boolean twoSided = false;
	@Getter
	private int type;
	@Getter
	private int selfilum;
	@Getter
	private float wireThickness;

	/*
	 * Texture maps.
	 */
	@Getter
	@Setter
	private @Nullable TextureMap texture1Map;
	@Getter
	private @Nullable TextureMap texture2Map;
	@Getter
	private @Nullable TextureMap opacityMap;
	@Getter
	private @Nullable TextureMap bumpMap;
	@Getter
	private @Nullable TextureMap specularMap;
	@Getter
	private @Nullable TextureMap shininessMap;
	@Getter
	private @Nullable TextureMap illuminationMap;
	@Getter
	private @Nullable TextureMap reflectionMap;

	public Ab3dsMaterial( int id )
	{
		super( id );
	}

	public Ab3dsMaterial( String name )
	{
		this( EDIT_MATERIAL );
		this.name = name;
	}

	public float getTransparency()
	{
		return (float)transparency / 255.0f;
	}

	/**
	 * Returns the size in bytes of the chunk.
	 *
	 * @return  Size of the chunk in bytes.
	 */
	public long getSize()
	{
		long size = HEADER_SIZE;					// chunk itself.

		size+= HEADER_SIZE + STRING_SIZE( name );	// name
		size+= HEADER_SIZE + ambient.getSize();	// ambient color
		size+= HEADER_SIZE + diffuse.getSize();	// diffuse color
		size+= HEADER_SIZE + specular.getSize();	// specular color
		size+= 6 * (2*HEADER_SIZE + INT_SIZE);		// shininess, shinystr, trans, transfalloff, relfect, illum
		size+= HEADER_SIZE + INT_SIZE;				// type
		size+= HEADER_SIZE + FLOAT_SIZE;			// wire thickness

		if ( texture1Map != null ) 	size+= texture1Map.getSize();
		if ( texture2Map != null ) 	size+= texture2Map.getSize();
		if ( opacityMap != null ) 		size+= opacityMap.getSize();
		if ( bumpMap != null ) 		size+= bumpMap.getSize();
		if ( specularMap != null ) 	size+= specularMap.getSize();
		if ( shininessMap != null ) 	size+= shininessMap.getSize();
		if ( illuminationMap != null ) size+= illuminationMap.getSize();
		if ( reflectionMap != null ) 	size+= reflectionMap.getSize();

		return size;
	}

	/**
	 * Reads the chunk from the input stream.
	 *
	 * @param   is      Stream to read from.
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
				case MAT_NAME -> name = is.readString();
				case MAT_AMBIENT -> ambient = readColor( is, size - HEADER_SIZE );
				case MAT_DIFFUSE -> diffuse = readColor( is, size - HEADER_SIZE );
				case MAT_SPECULAR -> specular = readColor( is, size - HEADER_SIZE );
				case MAT_SHININESS -> shininess = readDoubleByte( is );
				case MAT_SHINSTRENGTH -> shinstrength = readDoubleByte( is );
				case MAT_TRANSPARENCY -> transparency = readDoubleByte( is );
				case MAT_TRANSFALLOFF -> transfalloff = readDoubleByte( is );
				case MAT_REFLECTBLUR -> reflectblur = readDoubleByte( is );
				case MAT_TWO_SIDED ->
				{
					twoSided = true; is.skip( size - HEADER_SIZE );
				}
				case MAT_TYPE -> type = is.readInt();
				case MAT_ILLUMINATION -> selfilum = readDoubleByte( is );
				case MAT_WIRETHICKNESS -> wireThickness = is.readFloat();
				case MAT_TEXT1_MAP -> texture1Map = readMap( is , id );
				case MAT_TEXT2_MAP -> texture2Map = readMap( is , id );
				case MAT_OPACITY_MAP -> opacityMap = readMap( is , id );
				case MAT_BUMP_MAP -> bumpMap = readMap( is , id );
				case MAT_SPECULAR_MAP -> specularMap = readMap( is , id );
				case MAT_SHINI_MAP -> shininessMap = readMap( is , id );
				case MAT_ILLUM_MAP -> illuminationMap = readMap( is , id );
				case MAT_REFLECT_MAP -> reflectionMap = readMap( is , id );
				default ->
				{
					is.skip( size - HEADER_SIZE );		// skip unknown chunks.
				}
			}

			if ( is.getPointer() < chunkEnd )
			{
				id = is.readInt();
				size = is.readLong();
			}
		}

		if ( Ab3dsFile.DEBUG )
		{
			log.debug( "Material : {}", name );
			//System.out.println( "Ambient  : " + _ambient );
			//System.out.println( "Diffuse  : " + _diffuse );
			//System.out.println( "Specular : " + _specular );
			//System.out.println( "Shiny    : " + _shininess );
			//System.out.println( "Shinstr  : " + _shinstrength );
			//System.out.println( "Trans    : " + _transparency );
			//System.out.println( "TransFO  : " + _transfalloff );
			//System.out.println( "ReflBlur : " + _reflectblur );
			//System.out.println( "Type     : " + _type );
			//System.out.println( "Illum    : " + _selfilum );
			//System.out.println( "Wire     : " + _wireThickness );
			//System.out.println( "Map1     : " + _texture1Map );
		}
	}

	/**
	 * Read texture map from stream.
	 *
	 * @param   is      Stream to read from.
	 * @param   id      Chunk ID / map type.
	 *
	 * @return  Texture map that was read.
	 *
	 * @throws  IOException when an io error occurred.
	 */
	private static TextureMap readMap( Ab3dsInputStream is , int id )
		throws IOException
	{
		/*
		 * Go back 4 bytes, cause we've already read the size.
		 */
		is.skip( -4 );
		var map = new TextureMap( id );
		map.read( is );
		return map;
	}

	/**
	 * Set ambient color as floats.
	 *
	 * @param   r   Red segment (0..1).
	 * @param   g   Green segment (0..1).
	 * @param   b   Blue segment (0..1).
	 */
	public void setAmbient( float r , float g , float b )
	{
		ambient = new Ab3dsRGB( r , g , b );
	}

	/**
	 * Set ambient color as ints.
	 *
	 * @param   r   Red segment (0..255).
	 * @param   g   Green segment (0..255).
	 * @param   b   Blue segment (0..255).
	 */
	public void setAmbient( int r , int g , int b )
	{
		ambient = new Ab3dsRGB( r , g , b );
	}

	/**
	 * Set parameters for material.
	 *
	 * @param   type            Material type (FLAT,PHONG,METAL).
	 * @param   shininess       Shininess of the material.
	 * @param   shinstrength    Amount of shininess.
	 * @param   transparency    Thrue percentage.
	 * @param   selfilum        Selfilum percentage.
	 * @param   wireThickness   Thickness of wires in wireframe view.
	 */
	public void setBasic( int type , int shininess , int shinstrength , int transparency , int selfilum , int wireThickness )
	{
		this.type = type;
		this.shininess = shininess;
		this.shinstrength = shinstrength;
		this.transparency = transparency;
		this.selfilum = selfilum;
		this.wireThickness = wireThickness;
	}

	/**
	 * Set diffuse color as floats.
	 *
	 * @param   r   Red segment (0..1).
	 * @param   g   Green segment (0..1).
	 * @param   b   Blue segment (0..1).
	 */
	public void setDiffuse( float r , float g , float b )
	{
		diffuse = new Ab3dsRGB( r , g , b );
	}

	/**
	 * Set diffuse color as ints.
	 *
	 * @param   r   Red segment (0..255).
	 * @param   g   Green segment (0..255).
	 * @param   b   Blue segment (0..255).
	 */
	public void setDiffuse( int r , int g , int b )
	{
		diffuse = new Ab3dsRGB( r , g , b );
	}

	/**
	 * Set specular color as floats.
	 *
	 * @param   r   Red segment (0..1).
	 * @param   g   Green segment (0..1).
	 * @param   b   Blue segment (0..1).
	 */
	public void setSpecular( float r , float g , float b )
	{
		specular = new Ab3dsRGB( r , g , b );
	}

	/**
	 * Set specular color as ints.
	 *
	 * @param   r   Red segment (0..255).
	 * @param   g   Green segment (0..255).
	 * @param   b   Blue segment (0..255).
	 */
	public void setSpecular( int r , int g , int b )
	{
		specular = new Ab3dsRGB( r , g , b );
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

		os.writeInt( MAT_NAME );
		os.writeLong( HEADER_SIZE + STRING_SIZE( name ) );
		os.writeString( name );

		writeColor( os , MAT_AMBIENT , ambient );
		writeColor( os , MAT_DIFFUSE , diffuse );
		writeColor( os , MAT_SPECULAR , specular );

		writeDoubleByte( os , MAT_SHININESS , shininess );
		writeDoubleByte( os , MAT_SHINSTRENGTH , shinstrength );
		writeDoubleByte( os , MAT_TRANSPARENCY , transparency );
		writeDoubleByte( os , MAT_TRANSFALLOFF , transfalloff );
		writeDoubleByte( os , MAT_REFLECTBLUR , reflectblur );

		os.writeInt( MAT_TYPE );
		os.writeLong( HEADER_SIZE + INT_SIZE );
		os.writeInt( type );

		writeDoubleByte( os , MAT_ILLUMINATION , selfilum );

		os.writeInt( MAT_WIRETHICKNESS );
		os.writeLong( HEADER_SIZE + FLOAT_SIZE );
		os.writeFloat( wireThickness );

		if ( texture1Map     != null ) texture1Map    .write( os );
		if ( texture2Map     != null ) texture2Map    .write( os );
		if ( opacityMap      != null ) opacityMap     .write( os );
		if ( bumpMap         != null ) bumpMap        .write( os );
		if ( specularMap     != null ) specularMap    .write( os );
		if ( shininessMap    != null ) shininessMap   .write( os );
		if ( illuminationMap != null ) illuminationMap.write( os );
		if ( reflectionMap   != null ) reflectionMap  .write( os );
	}
}
