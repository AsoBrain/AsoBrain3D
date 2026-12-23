/*
 * $Id$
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
package ab.j3d.loader;

import java.io.*;
import java.net.*;
import java.util.*;

import org.jetbrains.annotations.*;

/**
 * Combines multiple resource loaders, providing access to their combined
 * resources.
 *
 * <p>
 * Resources are added to this loader by mounting resources loaders. A resource
 * loader can be mounted using any resource name as a mount point. It is also
 * possible to mount only part of a resource loader by providing the resource
 * name of a sub-tree.
 *
 * <p>
 * Mounted resource loaders may overlap, in which case they are merged on a
 * per-resource basis. If any resource loader can provide a resource with a
 * given name, that resource will be returned. If multiple resource loaders
 * provide a given resource, the loader that was mounted first takes precedence.
 *
 * @author  G. Meinders
 * @version $Revision$ $Date$
 */
public class MultiResourceLoader
	implements ResourceLoader
{
	/**
	 * Resource loaders that were mounted.
	 */
	@NotNull
	private final List<Mount> mounts;

	/**
	 * Constructs a new resource loader.
	 */
	public MultiResourceLoader()
	{
		mounts = new ArrayList<Mount>();
	}

	/**
	 * Mounts a resource loader, adding (part of) its contents to the root of
	 * this resource loader.
	 *
	 * @param   resourceLoader  Resource loader.
	 */
	public void mount( @NotNull ResourceLoader resourceLoader )
	{
		mount( resourceLoader, "", "" );
	}

	/**
	 * Mounts a resource loader, adding (part of) its contents to this resource
	 * loader.
	 *
	 * @param   resourceLoader  Resource loader.
	 * @param   mountPoint      Resource name where the contents of the given
	 *                          resource loader is mounted.
	 * @param   subTree         Name of a sub-tree of the given resource loader
	 *                          to be mounted.
	 */
	public void mount( @NotNull ResourceLoader resourceLoader, @NotNull String mountPoint, @NotNull String subTree )
	{
		mounts.add( new Mount( resourceLoader, mountPoint, subTree ) );
	}

	public URL getResource( String path )
	{
		URL result = null;

		for ( Mount entry : mounts )
		{
			if ( path.startsWith( entry.mountPoint ) )
			{
				result = entry.resourceLoader.getResource( entry.subTree + path.substring( entry.mountPoint.length() ) );
				if ( result != null )
				{
					break;
				}
			}
		}

		return result;
	}

	public InputStream getResourceAsStream( String path )
	{
		InputStream result = null;

		for ( Mount entry : mounts )
		{
			if ( path.startsWith( entry.mountPoint ) )
			{
				result = entry.resourceLoader.getResourceAsStream( entry.subTree + path.substring( entry.mountPoint.length() ) );
				if ( result != null )
				{
					break;
				}
			}
		}

		return result;
	}

	/**
	 * Defines how a resource loader is mounted.
	 */
	private static class Mount
	{
		/**
		 * Resource loader that is mounted.
		 */
		@NotNull
		private final ResourceLoader resourceLoader;

		/**
		 * Mount point.
		 */
		@NotNull
		private final String mountPoint;

		/**
		 * Sub-tree.
		 */
		@NotNull
		private final String subTree;

		/**
		 * Constructs a new instance.
		 *
		 * @param   resourceLoader  Resource loader that is mounted.
		 * @param   mountPoint      Mount point.
		 * @param   subTree         Sub-tree.
		 */
		private Mount( @NotNull ResourceLoader resourceLoader, @NotNull String mountPoint, @NotNull String subTree )
		{
			this.resourceLoader = resourceLoader;
			this.mountPoint = mountPoint;
			this.subTree = subTree;
		}
	}
}
