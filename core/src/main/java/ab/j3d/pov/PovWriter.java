/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2021 Peter S. Heijnen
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
 */
package ab.j3d.pov;

import java.io.*;
import java.text.*;
import java.util.*;

import ab.j3d.awt.view.*;
import org.jetbrains.annotations.*;

/**
 * This writer is used for POV-Ray files. It provides simple indentation and
 * line termination support.
 *
 * @author Peter S. Heijnen
 */
public class PovWriter
	extends FilterWriter
{
	/**
	 * Number format to format numeric as floating-point values.
	 */
	private final NumberFormat floatFormat;
	{
		NumberFormat floatFormat = NumberFormat.getNumberInstance( Locale.US );
		floatFormat.setMinimumFractionDigits( 1 );
		floatFormat.setMaximumFractionDigits( 5 );
		floatFormat.setGroupingUsed( false );
		this.floatFormat = floatFormat;
	}

	/**
	 * Number format to format numeric as floating-point values.
	 */
	private final NumberFormat doubleFormat;
	{
		NumberFormat doubleFormat = NumberFormat.getNumberInstance( Locale.US );
		doubleFormat.setMinimumFractionDigits( 1 );
		doubleFormat.setMaximumFractionDigits( 16 );
		doubleFormat.setGroupingUsed( false );
		this.doubleFormat = doubleFormat;
	}

	/**
	 * Flag to indicate that output is a the beginning of a new line.
	 */
	private boolean beginningOfLine = true;

	/**
	 * Current indent depth.
	 */
	private int currentIndent = 0;

	/**
	 * Texture library used to resolve textures to files.
	 */
	@Nullable
	private final TextureLibrary textureLibrary;

	/**
	 * Indenting string.
	 */
	private final String indentString;

	/**
	 * Constructor Writer that is able to indent.
	 *
	 * @param out            Writer object to provide the underlying stream.
	 * @param textureLibrary Texture library used to resolve textures to files.
	 */
	public PovWriter( @NotNull Writer out, @NotNull TextureLibrary textureLibrary )
	{
		this( out, textureLibrary, "    " );
	}

	/**
	 * Constructor Writer that is able to indent.
	 *
	 * @param out            Writer object to provide the underlying stream.
	 * @param textureLibrary Texture library used to resolve textures to files;
	 *                       if {@code null} texture names are used.
	 * @param indentString   String used for indentation.
	 */
	public PovWriter( @NotNull Writer out, @Nullable TextureLibrary textureLibrary, @NotNull String indentString )
	{
		super( out );
		this.textureLibrary = textureLibrary;
		this.indentString = indentString;
	}

	@Nullable
	public TextureLibrary getTextureLibrary()
	{
		return textureLibrary;
	}

	/**
	 * Before every output is written, this method is called to check if
	 * indenting should be performed (_beginningOfLine). If so, sufficient
	 * spaces a prepended to match the indent size.
	 *
	 * @throws  IOException if output cannot be written.
	 */
	protected void checkWrite()
		throws IOException
	{
		if ( beginningOfLine)
		{
			beginningOfLine = false;

			for ( int i = currentIndent ; i > 0 ; i-- )
			{
				write( indentString );
			}
		}
	}

	/**
	 * Increase indenting by one step.
	 */
	public void indentIn()
	{
		currentIndent++;
	}

	/**
	 * Decrease indenting by one step.
	 */
	public void indentOut()
	{
		if ( currentIndent > 0 )
		{
			currentIndent--;
		}
	}

	/**
	 * Generates a newline.
	 *
	 * @throws  IOException if output cannot be written.
	 */
	public void newLine()
		throws IOException
	{
		super.write( (int)'\n' );
		beginningOfLine = true;
	}

	@Override
	public void write( char[] cbuf, int off, int len )
		throws IOException
	{
		if ( len > 0 )
		{
			checkWrite();
		}

		super.write( cbuf, off, len );
	}

	@Override
	public void write( int c )
		throws IOException
	{
		checkWrite();

		super.write( c );
	}

	@Override
	public void write(String s, int off, int len)
		throws IOException
	{
		if ( len > 0 )
		{
			checkWrite();
		}

		super.write( s, off, len );
	}

	/**
	 * Writes a newline.
	 *
	 * @throws  IOException if output cannot be written.
	 */
	public void writeln()
		throws IOException
	{
		newLine();
	}

	/**
	 * Writes a String to the output followed by a newline.
	 *
	 * @param   s   String to write to the output.
	 *
	 * @throws  IOException if output cannot be written.
	 */
	public void writeln( String s )
		throws IOException
	{
		write( s );
		newLine();
	}

	/**
	 * Format float-point value.
	 *
	 * @param value Floating-point value.
	 *
	 * @return Formatted string.
	 */
	protected String format( double value )
	{
		return floatFormat.format( value + 0.0 ); // Prevent negative zero.
	}

	/**
	 * Format float-point value.
	 *
	 * @param value Floating-point value.
	 *
	 * @return Formatted string.
	 */
	protected String formatPrecise( double value )
	{
		return doubleFormat.format( value + 0.0 ); // Prevent negative zero.
	}
}
