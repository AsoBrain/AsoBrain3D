/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2026 Peter S. Heijnen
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
package ab.j3d.awt.view.jogl;

import java.awt.image.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.swing.*;

import ab.j3d.appearance.*;
import ab.j3d.awt.view.*;
import com.jogamp.opengl.*;
import com.jogamp.opengl.glu.*;
import com.jogamp.opengl.util.texture.*;
import org.jspecify.annotations.*;

/**
 * Provides loading and caching of textures for JOGL-based rendering.
 *
 * @author Gerrit Meinders
 */
public class TextureCache
{
	/**
	 * Pool number for the next new factory.
	 */
	private static final AtomicInteger THREAD_FACTORY_POOL_NUMBER = new AtomicInteger( 1 );

	/**
	 * Texture cache key for the normalization cube map, used for DOT3 bump
	 * mapping.
	 */
	public static final String NORMALIZATION_CUBE_MAP = "__normalizationCubeMap";

	/**
	 * Library providing texture images.
	 */
	private @Nullable TextureLibrary textureLibrary;

	/**
	 * Cached textures, mapped by arbitrary key objects.
	 */
	private final Map<Object, TextureProxy> textures = new HashMap<>();

	/**
	 * Used to load texture data asynchronously.
	 */
	private final ExecutorService executorService = Executors.newSingleThreadExecutor( new DaemonThreadFactory() );

	/**
	 * Set of textures, by key object, with an alpha channel.
	 */
	private final Set<Object> alpha = new HashSet<>();

	/**
	 * Maximum allowed texture size.
	 */
	private int maximumTextureSize = 0;

	/**
	 * Whether non-power-of-two textures are supported.
	 */
	private boolean nonPowerOfTwo = false;

	/**
	 * Whether OpenGL 1.2 support is available.
	 */
	private boolean isOpenGL12 = false;

	/**
	 * Event listeners.
	 */
	private final List<TextureCacheListener> listeners = new ArrayList<>();

	/**
	 * Whether textures should be loaded asynchronously.
	 */
	private boolean asynchronous = true;

	public TextureCache( @Nullable TextureLibrary textureLibrary )
	{
		this.textureLibrary = textureLibrary;
	}

	public void setTextureLibrary( TextureLibrary textureLibrary )
	{
		this.textureLibrary = textureLibrary;
	}

	/**
	 * Notifies the texture cache that the GL context was (re)initialized. Any
	 * previously created texture objects are no longer valid.
	 */
	public void init()
	{
		/*
		 * Determine requirements for textures.
		 */
		GL gl = GLU.getCurrentGL();

		int[] maxTextureSizeBuffer = new int[ 1 ];
		gl.glGetIntegerv( GL.GL_MAX_TEXTURE_SIZE, maxTextureSizeBuffer, 0 );

		maximumTextureSize = Math.max( 64, maxTextureSizeBuffer[ 0 ] );
		boolean mac = "Mac OS X".equals( System.getProperty( "os.name" ) );
		nonPowerOfTwo = !mac && gl.isExtensionAvailable( "GL_ARB_texture_non_power_of_two" );
		isOpenGL12 = gl.isExtensionAvailable( "GL_VERSION_1_2" );

		/*
		 * Remove references to textures that are no longer valid.
		 */
		Set<Map.Entry<Object, TextureProxy>> textureEntries = textures.entrySet();
		for ( Iterator<Map.Entry<Object, TextureProxy>> i = textureEntries.iterator(); i.hasNext(); )
		{
			Map.Entry<Object, TextureProxy> entry = i.next();
			TextureProxy textureProxy = entry.getValue();
			Texture texture = textureProxy.getTexture();

			/*
			 * If texture data is still available, a new texture can be created.
			 * Otherwise, the proxy is of no use anymore.
			 */
			boolean notLoaded = texture == null && !textureProxy.isTextureDataSet();

			/*
			 * If the texture object was already created, but is no longer valid
			 * then it has to be recreated.
			 */
			boolean invalidTexture = texture != null && !gl.glIsTexture( texture.getTextureObject() );

			if ( invalidTexture || notLoaded )
			{
				i.remove();
				alpha.remove( entry.getKey() );
			}
		}
	}

	/**
	 * Disposes the texture cache, releasing any resources it uses.
	 */
	public void dispose()
	{
		try
		{
			executorService.shutdownNow();
			executorService.awaitTermination( 10L, TimeUnit.SECONDS );
		}
		catch ( InterruptedException e )
		{
			Thread.currentThread().interrupt();
		}
	}

	public int getMaximumTextureSize()
	{
		return maximumTextureSize;
	}

	public boolean isNonPowerOfTwo()
	{
		return nonPowerOfTwo;
	}

	public boolean isOpenGL12()
	{
		return isOpenGL12;
	}

	/**
	 * Returns whether the specified texture has an alpha channel.
	 *
	 * @param texture Name of the texture.
	 *
	 * @return {@code true} if the texture has an alpha channel.
	 */
	public boolean hasAlpha( TextureMap texture )
	{
		return alpha.contains( texture );
	}

	/**
	 * Get {@link Texture} for the specified map.
	 *
	 * @param textureMap Texture map.
	 *
	 * @return Texture for the specified name; {@code null} if the texture
	 * is not available (or not yet).
	 */
	public @Nullable Texture getTexture( TextureMap textureMap )
	{
		TextureProxy textureProxy = textures.get( textureMap );
		if ( textureProxy == null )
		{
			textureProxy = new TextureProxy( textureMap, this );
			loadTexture( textureMap, textureProxy );
		}

		Texture result = textureProxy.getTexture();

		if ( result != null )
		{
			TextureData textureData = textureProxy.getTextureData();
			if ( ( textureData != null ) && ( textureData.getInternalFormat() == GL.GL_RGBA ) )
			{
				alpha.add( textureMap );
			}
		}

		return result;
	}

	/**
	 * Get {@link Texture} for color map of {@link Appearance}.
	 *
	 * @param appearance Appearance to get color map texture from.
	 *
	 * @return Color map texture; {@code null} if face has no color map or
	 * no texture coordinates.
	 */
	public @Nullable Texture getColorMapTexture( @Nullable Appearance appearance )
	{
		Texture result = null;

		if ( appearance != null )
		{
			TextureMap colorMap = appearance.getColorMap();
			if ( colorMap != null )
			{
				result = getTexture( colorMap );
			}
		}

		return result;
	}

	/**
	 * Get {@link Texture} for bump map of {@link Appearance}.
	 *
	 * @param appearance Appearance  to get bump map texture from.
	 *
	 * @return Color map texture; {@code null} if face has no color map or
	 * no texture coordinates.
	 */
	public @Nullable Texture getBumpMapTexture( @Nullable Appearance appearance )
	{
		Texture result = null;

		if ( appearance != null )
		{
			TextureMap bumpMap = appearance.getBumpMap();
			if ( bumpMap != null )
			{
				TextureProxy textureProxy = textures.get( bumpMap );
				if ( textureProxy == null )
				{
					textureProxy = new BumpTextureProxy( bumpMap, this );
					loadTexture( bumpMap, textureProxy );
				}

				result = textureProxy.getTexture();
			}
		}

		return result;
	}

	/**
	 * Get normalization cube map, used to perform DOT3 bump mapping. For each
	 * 3D texture coordinate, the value of the map represents the normalized
	 * vector from the origin in the direction of the coordinate.
	 *
	 * @return Normalization cube map.
	 */
	public @Nullable Texture getNormalizationCubeMap()
	{
		TextureProxy result = textures.get( NORMALIZATION_CUBE_MAP );
		if ( result == null )
		{
			result = new TextureProxy( JOGLTools.createNormalizationCubeMap( GLU.getCurrentGL() ) );
			textures.put( NORMALIZATION_CUBE_MAP, result );
		}
		return result.getTexture();
	}

	/**
	 * Returns a cube map texture for the given cube map.
	 *
	 * @param cubeMap Cube map.
	 *
	 * @return Cube map texture.
	 */
	public @Nullable Texture getCubeMap( CubeMap cubeMap )
	{
		TextureProxy textureProxy = textures.get( cubeMap );
		if ( textureProxy == null )
		{
			textureProxy = new CubeTextureProxy( cubeMap, this );
			loadTexture( cubeMap, textureProxy );
		}

		return textureProxy.getTexture();
	}

	/**
	 * Asynchronously loads the given texture.
	 *
	 * @param key          Key identifying the texture.
	 * @param textureProxy Texture to be loaded.
	 */
	private void loadTexture( Object key, TextureProxy textureProxy )
	{
		textures.put( key, textureProxy );

		Future<TextureData> textureData = executorService.submit( textureProxy );
		textureProxy.setTextureData( textureData );

		executorService.submit( () -> fireTextureChange( textureProxy ) );

		if ( !isAsynchronous() )
		{
			try
			{
				textureData.get();
			}
			catch ( InterruptedException e )
			{
				Throwable cause = e.getCause();
				if ( cause != null )
				{
					e.printStackTrace();
				}
				Thread.currentThread().interrupt();
			}
			catch ( ExecutionException e )
			{
				Throwable cause = e.getCause();
				if ( cause != null )
				{
					e.printStackTrace();
				}
			}
		}
	}

	/**
	 * Adds an event listener to the texture cache.
	 *
	 * @param listener Listener to be added.
	 */
	public void addListener( TextureCacheListener listener )
	{
		listeners.add( listener );
	}

	/**
	 * Removes an event listener to the texture cache.
	 *
	 * @param listener Listener to be removed.
	 */
	public void removeListener( TextureCacheListener listener )
	{
		listeners.remove( listener );
	}

	/**
	 * Notifies registered event listeners of a change in the given texture.
	 *
	 * @param textureProxy Changed texture.
	 */
	protected void fireTextureChange( TextureProxy textureProxy )
	{
		SwingUtilities.invokeLater( () -> listeners.forEach( listener -> listener.textureChanged( this, textureProxy ) ) );
	}

	public void setAsynchronous( boolean asynchronous )
	{
		this.asynchronous = asynchronous;
	}

	public boolean isAsynchronous()
	{
		return asynchronous;
	}

	/**
	 * Loads the image for the given texture map.
	 *
	 * @param textureMap Texture map to load.
	 *
	 * @return Texture map image.
	 *
	 * @throws IOException if an I/O error occurs while reading the image.
	 */
	public @Nullable BufferedImage loadImage( TextureMap textureMap )
		throws IOException
	{
		return textureLibrary == null ? null : textureLibrary.loadImage( textureMap );
	}

	/**
	 * Thread factory used to create worker threads to load textures. Unlike the
	 * default factory, this creates daemon threads so they will not prevent the
	 * runtime from stopping.
	 */
	private static class DaemonThreadFactory
		implements ThreadFactory
	{
		/**
		 * Thread group for new threads.
		 */
		private final ThreadGroup group;

		/**
		 * Pool number for this factory.
		 */
		private final int poolNumber;

		/**
		 * Thread number for the next new thread.
		 */
		private final AtomicInteger threadNumber = new AtomicInteger( 1 );

		/**
		 * Constructs a new thread factory.
		 */
		private DaemonThreadFactory()
		{
			group = Thread.currentThread().getThreadGroup();
			poolNumber = THREAD_FACTORY_POOL_NUMBER.getAndIncrement();
		}

		public Thread newThread( Runnable runnable )
		{
			var result = new Thread( group, runnable, "TextureCache-" + poolNumber + "-thread-" + threadNumber.getAndIncrement(), 0L );
			result.setDaemon( true );
			result.setPriority( Thread.NORM_PRIORITY );
			return result;
		}
	}
}
