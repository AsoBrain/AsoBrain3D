/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2016 Peter S. Heijnen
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
import java.util.zip.*;

import ab.j3d.appearance.*;
import ab.j3d.awt.view.*;
import ab.j3d.model.*;
import ab.xml.*;

/**
 * Writes KMZ files.
 *
 * @see     <a href="http://www.opengeospatial.org/standards/kml/">Open Geospatial Consortium KML standard</a>
 *
 * @author  G. Meinders
 */
public class KmzWriter
{
	/**
	 * Internet Media Type for KMZ files.
	 */
	public static final String MEDIA_TYPE = "application/vnd.google-earth.kmz";

	/**
	 * Scene to be written.
	 */
	private final Scene scene;

	/**
	 * Texture library.
	 */
	private final TextureLibrary textureLibrary;

	/**
	 * Constructs a new instance.
	 *
	 * @param   scene   Scene to be written.
	 */
	public KmzWriter( Scene scene, TextureLibrary textureLibrary )
	{
		this.scene = scene;
		this.textureLibrary = textureLibrary;
	}

	/**
	 * Writes the KMZ file to the given output stream.
	 *
	 * @param   out     Output stream to write to.
	 *
	 * @throws  IOException if an I/O error occurs.
	 */
	public void write( OutputStream out )
		throws IOException
	{
		var zipOut = new ZipOutputStream( out );
		zipOut.putNextEntry( new ZipEntry( "doc.kml" ) );

		String colladaFileName = "model.dae";

		var kmlWriter = new KmlWriter();
		kmlWriter.addModelHref( colladaFileName );
		try
		{
			kmlWriter.write( zipOut );
		}
		catch ( XMLException e )
		{
			throw new IOException( e );
		}

		zipOut.putNextEntry( new ZipEntry( colladaFileName ) );

		var colladaWriter = new ColladaWriter( scene );

		try
		{
			colladaWriter.write( zipOut );
		}
		catch ( XMLException e )
		{
			throw new IOException( e );
		}

		zipOut.closeEntry();

		for ( TextureMap textureMap : colladaWriter.getImages() )
		{
			InputStream imageIn = textureLibrary.openImageStream( textureMap );
			if ( imageIn != null )
			{
				try
				{
					zipOut.putNextEntry( new ZipEntry( textureMap.getName() ) );

					byte[] buffer = new byte[ 65536 ];

					int read;
					while ( ( read = imageIn.read( buffer ) ) >= 0 )
					{
						zipOut.write( buffer, 0, read );
					}

					zipOut.closeEntry();
				}
				finally
				{
					imageIn.close();
				}
			}
		}

		zipOut.finish();
		zipOut.flush();
	}
}
