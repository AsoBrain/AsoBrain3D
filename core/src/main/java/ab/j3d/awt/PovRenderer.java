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
package ab.j3d.awt;

import java.awt.image.*;
import java.io.*;
import java.util.*;
import javax.imageio.*;
import javax.swing.*;

import ab.j3d.awt.view.*;
import ab.j3d.pov.*;
import org.jspecify.annotations.*;

/**
 * This class provides a frontend for the POV-Ray renderer. It can be used to
 * render a {@link PovScene} using a native POV-Ray executable.
 *
 * @author Peter S. Heijnen
 */
public class PovRenderer
{
	/**
	 * Renders the scene to an image with the specified size and returns the
	 * resulting image.
	 *
	 * @param povScene       Scene to render.
	 * @param povFile        File or directory to write POV file to (optional).
	 * @param imageFile      Target image file ({@code null} use stdout on
	 *                       unix).
	 * @param width          The width of the rendered image.
	 * @param height         The height of the rendered image.
	 * @param progressModel  Progress model.
	 * @param log            Log to write console output to.
	 * @param background     Whether or not to draw a background.
	 * @param textureLibrary Texture library used to resolve textures to files.
	 *
	 * @return Rendered image.
	 *
	 * @throws IOException if there was a problem reading/writing data.
	 */
	public static BufferedImage render( PovScene povScene, @Nullable File povFile, @Nullable File imageFile, int width, int height, @Nullable BoundedRangeModel progressModel, PrintWriter log, boolean background, TextureLibrary textureLibrary )
	throws IOException
	{
		File actualPovFile = povScene.write( povFile, textureLibrary );

		File actualImageFile;
		if ( imageFile == null )
		{

			actualImageFile = File.createTempFile( povFile.getName(), ".png", actualPovFile.getParentFile() );
			actualImageFile.deleteOnExit();
		}
		else
		{
			actualImageFile = imageFile;
		}

		Process process = startPovRay( actualPovFile, actualImageFile, width, height, background );
		try
		{
			monitorPovRayProcess( process, height, progressModel, log );
			process.waitFor();
			return ImageIO.read( actualImageFile );
		}
		catch ( InterruptedException e )
		{
			throw new IOException( "POV-Ray was interrupted!", e );
		}
		finally
		{
			process.destroy();

			if ( actualPovFile != povFile )
			{
				actualPovFile.delete();
			}

			if ( ( actualImageFile != imageFile ) )
			{
				actualImageFile.delete();
			}
		}
	}

	/**
	 * Start POV-Ray render process.
	 *
	 * @param povFile    File containing POV-scene.
	 * @param imageFile  Target image file ({@code null} use stdout on unix).
	 * @param width      The width of the rendered image.
	 * @param height     The height of the rendered image.
	 * @param background Whether or not to draw a background.
	 *
	 * @return POV-Ray process.
	 *
	 * @throws IOException if the POV-Ray executable could not be accessed.
	 * @throws SecurityException if a security manager prevents file access.
	 */
	public static Process startPovRay( File povFile, File imageFile, int width, int height, boolean background )
	throws IOException
	{
		return startPovRay( povFile, imageFile, width, height, background, 0, width );
	}

	/**
	 * Start POV-Ray render process. By specifying start and end columns, only a
	 * part of the image can be rendered.
	 *
	 * @param povFile     File containing POV-scene.
	 * @param imageFile   Target image file ({@code null} use stdout on unix).
	 * @param width       The width of the rendered image.
	 * @param height      The height of the rendered image.
	 * @param background  Whether or not to draw a background.
	 * @param startColumn First column (x-coordinate) to render.
	 * @param endColumn   Last column (x-coordinate) to render.
	 *
	 * @return POV-Ray process.
	 *
	 * @throws IOException if the POV-Ray executable could not be accessed.
	 * @throws SecurityException if a security manager prevents file access.
	 */
	public static Process startPovRay( File povFile, File imageFile, int width, int height, boolean background, int startColumn, int endColumn )
	throws IOException
	{
		return startPovRay( getPovrayCommand( povFile, imageFile, width, height, background, startColumn, endColumn ) );
	}

	/**
	 * Start POV-Ray render process.
	 *
	 * @param command POV-Ray command.
	 *
	 * @return POV-Ray process.
	 *
	 * @throws IOException if the POV-Ray executable could not be accessed.
	 * @throws SecurityException if a security manager prevents file access.
	 */
	public static Process startPovRay( List<String> command )
	throws IOException
	{
		/*
		 * Start POV-Ray process.
		 */
		var processBuilder = new ProcessBuilder( command );
		Process result = processBuilder.start();

		/*
		 * Close 'stdin'
		 */
		OutputStream os = result.getOutputStream();
		try
		{
			os.close();
		}
		catch ( Exception e )
		{
			System.err.println( "failed to close 'stdin' of render process:" + e );
		}

		return result;
	}

	/**
	 * Get POV-Ray command-line to execute. By specifying start and end columns,
	 * only a part of the image can be rendered.
	 *
	 * @param povFile     File containing POV-scene.
	 * @param imageFile   Target image file ({@code null} use stdout on unix).
	 * @param width       The width of the rendered image.
	 * @param height      The height of the rendered image.
	 * @param background  Whether or not to draw a background.
	 * @param startColumn First column (x-coordinate) to render.
	 * @param endColumn   Last column (x-coordinate) to render.
	 *
	 * @return POV-Ray command line.
	 *
	 * @throws SecurityException if a security manager prevents file access.
	 */
	public static List<String> getPovrayCommand( File povFile, @Nullable File imageFile, int width, int height, boolean background, int startColumn, int endColumn )
	{
		List<String> command = new ArrayList<String>( 16 );

		boolean isWindows = ( File.separatorChar == '\\' );
		if ( isWindows )
		{
			if ( imageFile == null )
			{
				throw new IllegalArgumentException( "Windows required a 'pngFile' to be specified" );
			}

			command.add( "pvengine" );
			command.add( "/EXIT" );
		}
		else
		{
			command.add( "povray" );
		}

		command.add( "+I" + povFile.getPath() );   /* Input file ('-' = stdin) */
		command.add( "+O" + ( ( imageFile == null ) ? "-" : imageFile.getPath() ) ); /* Output file ('-' = stdout) */
		command.add( "+FN" );                      /* File format: PNG */
		command.add( "+W" + width );               /* Image width */
		command.add( "+H" + height );              /* Image height */
		command.add( "-D" );                       /* Don't show preview */
		command.add( "+Q9" );                      /* Quality (default=9) */
		command.add( "+A0.2" );                    /* Turn on anti-aliasing */
		command.add( "+AM1" );
		command.add( "+R3" );
		command.add( "+GA" );                      /* Turn on all debug, fatal, render, statistic, and warning text to the console */
		command.add( background ? "-UA" : "+UA" ); /* Turn on/off alpha channel output */

		if ( startColumn != 0 )
		{
			command.add( "+SC" + startColumn ); /* Turn on/off alpha channel output */
		}
		if ( endColumn != height - 1 )
		{
			command.add( "+EC" + endColumn ); /* Turn on/off alpha channel output */
		}

		return command;
	}

	/**
	 * Monitor 'stderr' for progress monitoring and logging from POV-Ray.
	 *
	 * @param povProcess    POV-Ray process to monitor.
	 * @param height        The height of the rendered image.
	 * @param progressModel Progress model.
	 * @param log           Log to write console output to.
	 */
	public static void monitorPovRayProcess( Process povProcess, int height, @Nullable BoundedRangeModel progressModel, @Nullable PrintWriter log )
	{
		if ( ( progressModel != null ) || ( log != null ) )
		{
			var monitor = new PovRayProcessMonitor( povProcess, height, progressModel, log );
			var stderrMonitor = new Thread( monitor );
			stderrMonitor.start();
		}
	}

	/**
	 * Monitor for POV-Ray to read output from 'stderr' and monitor progress
	 * reported by POV-Ray in real time.
	 */
	public static class PovRayProcessMonitor
	implements Runnable
	{
		/**
		 * Progress model.
		 */
		private final Process povProcess;

		/**
		 * Progress model.
		 */
		private final @Nullable BoundedRangeModel progressModel;

		/**
		 * Log to write console output to.
		 */
		private final @Nullable PrintWriter log;

		/**
		 * Construct monitor.
		 *
		 * @param povProcess    POV-Ray process to monitor.
		 * @param height        The height of the rendered image.
		 * @param progressModel Progress model.
		 * @param log           Log to write console output to.
		 */
		public PovRayProcessMonitor( Process povProcess, int height, @Nullable BoundedRangeModel progressModel, @Nullable PrintWriter log )
		{
			if ( progressModel != null )
			{
				progressModel.setMinimum( 0 );
				progressModel.setValue( 0 );
				progressModel.setMaximum( height );
			}

			this.povProcess = povProcess;
			this.progressModel = progressModel;
			this.log = log;
		}

		public void run()
		{
			InputStream stderr = povProcess.getErrorStream();
			try
			{
				var errorStream = new BufferedReader( new InputStreamReader( stderr ) );
				String line;
				while ( ( line = errorStream.readLine() ) != null )
				{
					if ( line.contains( " Rendering line " ) )
					{
						if ( progressModel != null )
						{
							String temp = line.substring( line.indexOf( " Rendering line " ) + 16 );
							int end = temp.indexOf( (int)' ' );
							temp = temp.substring( 0, end );

							try
							{
								int value = Integer.parseInt( temp );
								progressModel.setValue( value );
							}
							catch ( Exception e )
							{
								/* ignore */
							}

						}
					}
					else if ( log != null )
					{
						log.println( line );
						log.flush();
					}
				}
			}
			catch ( IOException e )
			{
				/* ignore */
			}
			finally
			{
				try
				{
					stderr.close();
				}
				catch ( IOException e )
				{
					/* ignore */
				}
			}
		}
	}
}
