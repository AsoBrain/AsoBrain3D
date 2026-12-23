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
package ab.j3d.awt.view;

import java.awt.event.*;
import java.net.*;
import java.util.*;
import javax.swing.*;

import ab.j3d.control.*;
import ab.j3d.view.*;

/**
 * This action can be used to perform 'Zoom to fit' on a camera control.
 *
 * @author  Peter S. Heijnen
 * @version $Revision$ $Date$
 */
public class ZoomToFitAction
	extends AbstractAction
{
	/**
	 * Name of resource bundle for this class.
	 */
	private static final String BUNDLE_NAME = ZoomToFitAction.class.getPackage().getName() + ".LocalStrings";

	/**
	 * View to perform action on.
	 */
	private View3D view;

	/**
	 * Create action.
	 *
	 * @param   locale  Locale to use.
	 * @param   view    View to perform action on.
	 */
	public ZoomToFitAction( Locale locale, View3D view )
	{
		this.view = view;
		ResourceBundle bundle = ResourceBundle.getBundle( BUNDLE_NAME, locale );

		putValue( ACTION_COMMAND_KEY, CameraControl.ZOOM_TO_FIT );
		putValue( NAME, bundle.getString( CameraControl.ZOOM_TO_FIT ) );
		putValue( SHORT_DESCRIPTION, bundle.getString( CameraControl.ZOOM_TO_FIT + "Tip" ) );
		putValue( MNEMONIC_KEY, Integer.valueOf( KeyEvent.VK_Z ) );

		URL iconUrl = CameraControl.class.getResource( "/ab3d/resetView-16x16.gif" );
		if ( iconUrl != null )
		{
			putValue( SMALL_ICON, new ImageIcon( iconUrl ) );
		}
	}

	@Override
	public boolean isEnabled()
	{
		View3D view = getView();
		return ( view != null ) && ( view.getCameraControl() != null );
	}

	public void actionPerformed( ActionEvent e )
	{
		View3D view = getView();
		if ( view != null )
		{
			CameraControl cameraControl = view.getCameraControl();
			if ( cameraControl != null )
			{
				cameraControl.zoomToFit();
			}
		}
	}

	/**
	 * Get view to perform action on.
	 *
	 * @return  View to perform action on.
	 */
	public View3D getView()
	{
		return view;
	}

	/**
	 * Set view to perform action on.
	 *
	 * @return  View to perform action on.
	 */
	public void setView( View3D view )
	{
		this.view = view;
	}
}
