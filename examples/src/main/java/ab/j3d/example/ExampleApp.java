/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2020 Peter S. Heijnen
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
package ab.j3d.example;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

import ab.j3d.model.*;
import ab.j3d.view.*;

/**
 * App for running an {@link Example}.
 *
 * @author Gerrit Meinders
 */
public class ExampleApp
implements Runnable
{
	/**
	 * Example to run.
	 */
	private final Example example;

	/**
	 * Construct new instance.
	 *
	 * @param example Example to run.
	 */
	public ExampleApp( Example example )
	{
		this.example = example;
	}

	@Override
	public void run()
	{
		Scene scene = example.createScene();
		View3D view = example.createEngine().createView( scene );

		view.addViewListener( new ViewListener()
		{
			@Override
			public void beforeFrame( View3D view )
			{
			}

			@Override
			public void afterFrame( View3D view )
			{
				if ( example.animate( scene, view ) )
				{
					view.update();
				}
			}
		} );

		example.configureView( view );

		var frame = new JFrame();
		frame.setDefaultCloseOperation( WindowConstants.DISPOSE_ON_CLOSE );
		frame.setLayout( new BorderLayout() );
		frame.add( view.getComponent(), BorderLayout.CENTER );
		frame.setSize( 1024, 768 );
		frame.setVisible( true );

		frame.addWindowListener( new WindowAdapter()
		{
			@Override
			public void windowOpened( WindowEvent e )
			{
				example.animate( scene, view );
			}

			@Override
			public void windowClosed( WindowEvent e )
			{
				view.dispose();
			}
		} );
	}
}
