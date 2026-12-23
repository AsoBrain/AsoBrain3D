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
package ab.j3d.awt;

import org.jspecify.annotations.*;
import java.util.*;
import java.util.concurrent.*;
import javax.swing.*;

import ab.j3d.model.*;


/**
 * <p>Encapsulates a set of changes to the scene. This implementation
 * prepares updates asynchronously using a given {@link ExecutorService}.
 * When all preparations are completed, the scene is updated on the EDT.
 *
 * @author  G. Meinders
 * @version $Revision$ $Date$
 */
public class AsynchronousSceneUpdate
	extends SceneUpdate
{
	/**
	 * Executor service used to perform tasks asynchronously.
	 */
	private ExecutorService executorService;

	/**
	 * Prepares updates asynchronously.
	 */
	private @Nullable PreparationRunner preparationRunner;

	/**
	 * If set, the updater should effectively be synchronous, with the exception
	 * that preparations may already have been completed asynchronously, saving
	 * some time.
	 */
	private static final boolean WAIT_FOR_PREPARATIONS_ON_EDT = false;

	private void trace( String message )
	{
		System.err.println( new Date() + " - " + this + " - " + message );
	}

	/**
	 * Constructs a new instance.
	 *
	 * @param   scene               Scene to be updated.
	 * @param   executorService     Used to perform tasks asynchronously.
	 */
	AsynchronousSceneUpdate( Scene scene, ExecutorService executorService )
	{
		super( scene );
		this.executorService = executorService;
		preparationRunner = null;
	}

	@Override
	public void add( NodeUpdate change )
	{
		if ( !SwingUtilities.isEventDispatchThread() )
		{
			throw new IllegalStateException( "Should only be called from EDT." );
		}

		updates.add( change );

		PreparationRunner preparationRunner = this.preparationRunner;
		if ( preparationRunner == null )
		{
			preparationRunner = new PreparationRunner();
			this.preparationRunner = preparationRunner;
			executorService.submit( preparationRunner );
		}

		preparationRunner.add( change );
	}

	private static class PreparationRunner
		implements Runnable
	{
		/**
		 * Updates to be prepared.
		 */
		private final Queue<NodeUpdate> updates = new ConcurrentLinkedQueue<NodeUpdate>();

		/**
		 * Set when no more updates will be added.
		 */
		private volatile boolean finish = false;

		/**
		 * Lock used to implement {@link #waitFor()}.
		 */
		private final Semaphore waitForLock = new Semaphore( 0 );

		/**
		 * Adds the given update to the queue of updates to be prepared.
		 * It will be prepared asynchronously.
		 *
		 * @param   nodeUpdate  Update to be prepared asynchronously.
		 */
		public void add( NodeUpdate nodeUpdate )
		{
			if ( !SwingUtilities.isEventDispatchThread() )
			{
				throw new IllegalStateException( "Should only be called from EDT." );
			}

			if ( finish )
			{
				throw new IllegalStateException( "Already finished." );
			}

			updates.add( nodeUpdate );
		}

		/**
		 * Notifies the runner that no more updates will be added, allowing the
		 * {@link #run()} method to finish.
		 */
		public void finish()
		{
			if ( !SwingUtilities.isEventDispatchThread() )
			{
				throw new IllegalStateException( "Should only be called from EDT." );
			}

			finish = true;
		}

		/**
		 * Waits for all preparation tasks to finish. May only be called after
		 * {@link #finish()}.
		 *
		 * @throws  InterruptedException if the calling thread is interrupted
		 *          while waiting.
		 */
		public void waitFor()
			throws InterruptedException
		{
			if ( !finish )
			{
				throw new IllegalStateException( "finish() not called" );
			}

			waitForLock.acquire();
			waitForLock.release(); /// For any subsequent calls.
		}

		public void run()
		{
			try
			{
				while ( true )
				{
					NodeUpdate update = updates.poll();
					if ( update == null )
					{
						if ( finish )
						{
							break;
						}
						else
						{
							try
							{
								Thread.sleep( 10L );
							}
							catch ( InterruptedException e )
							{
								// Ignore.
							}
						}
					}
					else
					{
						update.prepare();
					}
				}
			}
			finally
			{
				waitForLock.release();
			}
		}
	}

	@Override
	public void run()
	{
		if ( !SwingUtilities.isEventDispatchThread() )
		{
			throw new IllegalStateException( "Should only be called from EDT." );
		}

		trace( "Running asynchronous scene update." );

		PreparationRunner preparationRunner = this.preparationRunner;
		if ( preparationRunner == null )
		{
			trace( "No preparation needed. Running updates." );
			runUpdate();
		}
		else
		{
			trace( "Initiating completion of preparations." );
			preparationRunner.finish();
			this.preparationRunner = null;

			if ( WAIT_FOR_PREPARATIONS_ON_EDT )
			{
				try
				{
					trace( "Waiting for preparations to finish." );
					preparationRunner.waitFor();
					trace( "Running updates." );
					runUpdate();
				}
				catch ( InterruptedException e )
				{
					e.printStackTrace();
				}
				trace( "Done." );
			}
			else
			{
				trace( "Scheduling update." );
				executorService.submit( new Runnable()
				{
					public void run()
					{
						if ( isCurrent() )
						{
							try
							{
								trace( "Update is current. Waiting for preparations to finish." );
								preparationRunner.waitFor();

								trace( "Invoking updates on EDT." );
								SwingUtilities.invokeAndWait( new Runnable()
								{
									public void run()
									{
										trace( "Running updates on EDT." );
										runUpdate();
									}
								} );
								trace( "Done." );
							}
							catch ( Exception e )
							{
								e.printStackTrace();
							}
						}
						else
						{
							trace( "Update is no longer current." );
						}
					}
				} );
			}
		}
	}
}
