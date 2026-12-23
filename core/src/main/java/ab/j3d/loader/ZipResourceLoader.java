/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2013 Peter S. Heijnen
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
package ab.j3d.loader;

import java.io.*;
import java.net.*;
import java.util.zip.*;

import org.jspecify.annotations.*;

/**
 * This class loads a specified resource from a ZIP-archive.
 *
 * @author Wijnand Wieskamp
 */
public class ZipResourceLoader
	implements ResourceLoader
{
	/**
	 * URL of ZIP file.
	 */
	private final @Nullable URL zipUrl;

	/**
	 *  The zip file as binary data.
	 */
	private byte @Nullable [] zipData;

	/**
	 * Constructs resource loader for ZIP file.
	 *
	 * @param   zipUrl  URL to ZIP archive.
	 */
	public ZipResourceLoader( URL zipUrl )
	{
		this.zipUrl = zipUrl;
		zipData = null;
	}

	/**
	 * Constructs resource loader for ZIP file.
	 *
	 * @param   zipData     Contents of ZIP file.
	 */
	public ZipResourceLoader( byte[] zipData )
	{
		zipUrl = null;
		this.zipData = zipData;
	}

	public @Nullable URL getResource( @Nullable String path )
	{
		URL result = null;

		if ( ( zipUrl != null ) && ( path != null ) && !path.isEmpty() )
		{
			try
			{
				String separator = ( path.charAt( 0 ) == '/' ) ? "!" : "!/";
				result = new URL( "jar:" + zipUrl.toExternalForm() + separator + path );
			}
			catch ( MalformedURLException e )
			{
				throw new IllegalArgumentException( path, e );
			}
		}

		return result;
	}

	public InputStream getResourceAsStream( String path )
	{
		byte[] binaryData = zipData;
		InputStream result = null;
		if ( ( binaryData == null ) || ( binaryData.length > 0 ) )
		{
			try
			{
				ZipInputStream zis = getZipInputStream();
				try
				{
					for ( ZipEntry zipEntry = zis.getNextEntry(); zipEntry != null; zipEntry = zis.getNextEntry() )
					{
//						System.out.println( zipEntry.getName() );
						if ( path.equals( zipEntry.getName() ) )
						{
							result = zis;
							break;
						}
					}
				}
				finally
				{
					if ( result == null )
					{
						zis.close();
					}
				}
			}
			catch ( IOException e )
			{
				e.printStackTrace();
			}
		}

		return result;
	}

	/**
	 * Get {@link ZipInputStream} for the ZIP file.
	 *
	 * @return  {@link ZipInputStream}.
	 *
	 * @throws  IOException if an I/O error occurs.
	 */
	private ZipInputStream getZipInputStream()
		throws IOException
	{
		byte[] binaryData = zipData;
		if ( binaryData == null )
		{
			var bos = new ByteArrayOutputStream();

			InputStream in = zipUrl.openStream();
			try
			{
				byte [] buffer = new byte[ 10240 ];
				for ( int length = in.read( buffer ); length > 0; length = in.read( buffer ) )
				{
					bos.write( buffer, 0, length );
				}
			}
			finally
			{
				in.close();
			}

			binaryData = bos.toByteArray();
			zipData = binaryData;
		}

		return new ZipInputStream( new ByteArrayInputStream( binaryData ) );
	}
}
