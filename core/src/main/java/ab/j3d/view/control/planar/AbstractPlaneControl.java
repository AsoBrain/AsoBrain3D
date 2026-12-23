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
package ab.j3d.view.control.planar;

import lombok.*;
import org.jspecify.annotations.*;
import java.util.*;

import ab.j3d.*;
import ab.j3d.control.*;
import ab.j3d.model.*;
import ab.j3d.view.*;

/**
 * This class provides some basic functionality of a {@link PlaneControl}.
 *
 * @author  Peter S. Heijnen
 * @version $Revision$ $Date$
 */
public abstract class AbstractPlaneControl
	implements PlaneControl
{
	/**
	 * Flag to indicate that this behavior is 'active'.
	 */
	@Getter
	private boolean active;

	/**
	 * Start point of drag operation in WCS.
	 */
	@Getter
	private @Nullable Vector3D wcsStart;

	/**
	 * End point of drag operation in WCS.
	 */
	@Getter
	private @Nullable Vector3D wcsEnd;

	/**
	 * List of registered views.
	 */
	private final List<View3D> views = new ArrayList<>();

	protected AbstractPlaneControl()
	{
		active   = false;
		wcsStart = null;
		wcsEnd   = null;
	}

	public boolean isEnabled()
	{
		return true;
	}

	public void addView( View3D view )
	{
		views.add( view );
	}

	public void removeView( View3D view )
	{
		views.remove( view );
	}

	/**
	 * Update all views.
	 */
	protected void updateViews()
	{
		for ( View3D view : views )
		{
			view.update();
		}
	}

	public boolean mousePressed( ControlInputEvent event, ContentNode contentNode, Vector3D wcsStart )
	{
		this.wcsStart = wcsStart;
		wcsEnd   = null;
		active   = true;

		return isActive();
	}

	public void mouseDragged( ControlInputEvent event, ContentNode contentNode, Vector3D wcsEnd )
	{
		this.wcsEnd = wcsEnd;

	}

	public void mouseReleased( ControlInputEvent event, ContentNode contentNode, Vector3D wcsEnd )
	{
		this.wcsEnd = wcsEnd;
		active = false;
	}

	/**
	 * Get movement of drag operation in the world coordinate system (WCS).
	 *
	 * @return  Movement of drag operation in WCS.
	 */
	public Vector3D getWcsDelta()
	{
		return ( wcsEnd != null ) && ( wcsStart != null ) ? wcsEnd.minus( wcsStart ) : Vector3D.ZERO;
	}

	/**
	 * Get movement of drag operation on plane. This is always a 2D movement
	 * (the Z component of the result is always 0).
	 *
	 * @return  Movement of drag operation on plane.
	 */
	public Vector3D getPlaneDelta()
	{
		Matrix3D plane2wcs = getPlane2Wcs();
		return plane2wcs.inverseTransform( getWcsDelta() );
	}
}
