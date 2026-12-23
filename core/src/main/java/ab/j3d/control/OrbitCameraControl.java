/*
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
 */
package ab.j3d.control;

import org.jspecify.annotations.*;
import java.util.*;

import ab.j3d.*;
import ab.j3d.view.*;

/**
 * This class implements a camera control based on a 'from' and 'to' point. The
 * control behavior of the {@link CameraControl} class is extended as
 * follows:
 * <dl>
 *  <dt>Dragging with the left mouse button</dt>
 *  <dd>Move 'from' point in plane perpendicular to the up vector.</dd>
 *
 *  <dt>Dragging with the middle mouse button</dt>
 *  <dd>Rotate around 'to' point and change elevation.</dd>
 *
 *  <dt>Dragging with the right mouse button</dt>
 *  <dd>Move 'from' point closer or away from the 'to' point by moving the
 *      mouse up or down.</dd>
 * </dl>
 *
 * @author Peter S. Heijnen
 * @author G.B.M. Rupert
 *
 * @deprecated For removal, since 1.24.0. These controls are outdated. Use {@link FromToCameraControl} instead.
 */
@Deprecated
public class OrbitCameraControl
	extends CameraControl
{
	private double originX;
	private double originY;
	private double originZ;
	private double rotationX;
	private double rotationY;
	private double rotationZ;
	private double translationX;
	private double translationY;
	private double translationZ;

	private double dragStartRotationX;
	private double dragStartRotationY;
//	private double _dragStartRotationZ;
	private double dragStartTranslationX;
	private double dragStartTranslationY;
	private double dragStartTranslationZ;

	/**
	 * Saved view settings.
	 *
	 * @see     #save()
	 * @see     #restore()
	 */
	private final double[] savedSettings;

	/**
	 * Create orbit camera control with no rotations and a distance of one meter
	 * from the origin along the negative Y-axis.
	 *
	 * @param   view    View to be controlled.
	 */
	public OrbitCameraControl( View3D view )
	{
		this( view, 1.0 );
	}

	/**
	 * Create orbit camera control with no rotations and the specified distance
	 * from the origin along the negative Y-axis.
	 *
	 * @param   view        View to be controlled.
	 * @param   distance    Distance from origin.
	 */
	public OrbitCameraControl( View3D view, double distance )
	{
		this( view, 0.0, 0.0, 0.0, 0.0, -distance, 0.0 );
	}

	/**
	 * Create orbit camera control with the specified rotation and translation parameters.
	 *
	 * @param   view        View to be controlled.
	 * @param   rx          Initial rotation around X axis.
	 * @param   ry          Initial rotation around Y axis.
	 * @param   rz          Initial rotation around Z axis.
	 * @param   x           Initial translation along X axis.
	 * @param   y           Initial translation along Y axis.
	 * @param   z           Initial translation along Z axis.
	 */
	public OrbitCameraControl( View3D view, double rx, double ry, double rz, double x, double y, double z )
	{
		this( view, 0.0, 0.0, 0.0, rx, ry, rz, x, y, z );
	}

	/**
	 * Create orbit camera control with the specified origin, rotation and
	 * translation parameters.
	 *
	 * @param   view    View to be controlled.
	 * @param   ox      Initial X-position of origin.
	 * @param   oy      Initial Y-position of origin.
	 * @param   oz      Initial Z-position of origin.
	 * @param   rx      Initial rotation around X axis.
	 * @param   ry      Initial rotation around Y axis.
	 * @param   rz      Initial rotation around Z axis.
	 * @param   x       Initial translation along X axis.
	 * @param   y       Initial translation along Y axis.
	 * @param   z       Initial translation along Z axis.
	 */
	public OrbitCameraControl( View3D view, double ox, double oy, double oz, double rx, double ry, double rz, double x, double y, double z )
	{
		super( view );

		originX               = 0.0;
		originY               = 0.0;
		originZ               = 0.0;
		dragStartRotationX    = 0.0;
		dragStartRotationY    = 0.0;
//		_dragStartRotationZ    = 0.0;
		dragStartTranslationX = 0.0;
		dragStartTranslationY = 0.0;
		dragStartTranslationZ = 0.0;

		savedSettings = new double[] { originX = ox, originY = oy, originZ = oz, rotationX = rx, rotationY = ry, rotationZ = rz, translationX = x, translationY = y, translationZ = z };
		updateTransform();
	}

	private void updateTransform()
	{
		Matrix3D originTransform = Matrix3D.getTranslation( originX, originY, originZ );

		setScene2View( originTransform.multiply( Matrix3D.getTransform( rotationX, rotationY, rotationZ, translationX, translationY, translationZ ) ) );
	}

	public void save()
	{
		double[] saved = savedSettings;
		saved[ 0 ] = originX;
		saved[ 1 ] = originY;
		saved[ 2 ] = originZ;
		saved[ 3 ] = rotationX;
		saved[ 4 ] = rotationY;
		saved[ 5 ] = rotationZ;
		saved[ 6 ] = translationX;
		saved[ 7 ] = translationY;
		saved[ 8 ] = translationZ;
	}

	public void restore()
	{
		double[] saved = savedSettings;
		originX      = saved[ 0 ];
		originY      = saved[ 1 ];
		originZ      = saved[ 2 ];
		rotationX    = saved[ 3 ];
		rotationY    = saved[ 4 ];
		rotationZ    = saved[ 5 ];
		translationX = saved[ 6 ];
		translationY = saved[ 7 ];
		translationZ = saved[ 8 ];

		updateTransform();
	}

	public void saveSettings( @Nullable Properties settings )
	{
		if ( settings == null )
			throw new NullPointerException( "settings" );

		settings.setProperty( "ox", String.valueOf( originX      ) );
		settings.setProperty( "oy", String.valueOf( originY      ) );
		settings.setProperty( "oz", String.valueOf( originZ      ) );
		settings.setProperty( "rx", String.valueOf( rotationX    ) );
		settings.setProperty( "ry", String.valueOf( rotationY    ) );
		settings.setProperty( "rz", String.valueOf( rotationZ    ) );
		settings.setProperty( "x" , String.valueOf( translationX ) );
		settings.setProperty( "y" , String.valueOf( translationY ) );
		settings.setProperty( "z" , String.valueOf( translationZ ) );
	}

	public void loadSettings( Properties settings )
	{
		try
		{
			double ox = Double.parseDouble( settings.getProperty( "ox" ) );
			double oy = Double.parseDouble( settings.getProperty( "oy" ) );
			double oz = Double.parseDouble( settings.getProperty( "oz" ) );
			double rx = Double.parseDouble( settings.getProperty( "rx" ) );
			double ry = Double.parseDouble( settings.getProperty( "ry" ) );
			double rz = Double.parseDouble( settings.getProperty( "rz" ) );
			double x  = Double.parseDouble( settings.getProperty( "x" ) );
			double y  = Double.parseDouble( settings.getProperty( "y" ) );
			double z  = Double.parseDouble( settings.getProperty( "z" ) );

			double[] saved = savedSettings;
			saved[ 0 ] = ox;
			saved[ 1 ] = oy;
			saved[ 2 ] = oz;
			saved[ 3 ] = rx;
			saved[ 4 ] = ry;
			saved[ 5 ] = rz;
			saved[ 6 ] = x;
			saved[ 7 ] = y;
			saved[ 8 ] = z;
			restore();
		}
		catch ( RuntimeException e )
		{
			/* ignored, caused by missing properties */
		}
	}

	@Override
	public void mousePressed( ControlInputEvent event )
	{
		dragStartRotationX    = rotationX;
		dragStartRotationY    = rotationY;
//		_dragStartRotationZ    = _rotationZ;
		dragStartTranslationX = translationX;
		dragStartTranslationY = translationY;
		dragStartTranslationZ = translationZ;

		super.mousePressed( event );
	}

	@Override
	protected boolean isDragStartEvent( ControlInputEvent event )
	{
		return true;
	}

	@Override
	public void mouseDragged( ControlInputEvent event )
	{
		if ( isCaptured() )
		{
			if ( event.isMouseButton1Down() )
			{
				rotate( event );
			}
			else if ( event.isMouseButton2Down() )
			{
				pan( event );
			}
			else if ( event.isMouseButton3Down() )
			{
				zoom( event );
			}
		}
	}

	protected void rotate( ControlInputEvent event )
	{
		double toDegrees = Math.toDegrees( view.getPixelsToRadiansFactor() );

		rotationY = dragStartRotationY + toDegrees * (double)event.getDragDeltaX();
		rotationX = dragStartRotationX - toDegrees * (double)event.getDragDeltaY();

		updateTransform();
	}

	protected void pan( ControlInputEvent event )
	{
		double toUnits = view.getPixelsToUnitsFactor();

		translationX = dragStartTranslationX + toUnits * (double)event.getDragDeltaX();
		translationY = dragStartTranslationY - toUnits * (double)event.getDragDeltaY();

		updateTransform();
	}

	protected void zoom( ControlInputEvent event )
	{
		double toUnits = view.getPixelsToUnitsFactor();

		translationZ = dragStartTranslationZ - toUnits * (double)event.getDragDeltaY();
		updateTransform();
	}

	/**
	 * Get rotation around X axis (in degrees).
	 *
	 * @return  Rotation around X axis (in degrees).
	 */
	public double getRotationX()
	{
		return rotationX;
	}

	/**
	 * Set rotation around X axis (in degrees).
	 *
	 * @param   value   Rotation around X axis (in degrees).
	 */
	public void setRotationX( double value )
	{
		rotationX = value;
	}

	/**
	 * Get rotation around Y axis (in degrees).
	 *
	 * @return  Rotation around Y axis (in degrees).
	 */
	public double getRotationY()
	{
		return rotationY;
	}

	/**
	 * Set rotation around Y axis (in degrees).
	 *
	 * @param   value   Rotation around Y axis (in degrees).
	 */
	public void setRotationY( double value )
	{
		rotationY = value;
	}

	/**
	 * Get rotation around Z axis (in degrees).
	 *
	 * @return  Rotation around Z axis (in degrees).
	 */
	public double getRotationZ()
	{
		return rotationZ;
	}

	/**
	 * Set rotation around Z axis (in degrees).
	 *
	 * @param   value   Rotation around Z axis (in degrees).
	 */
	public void setRotationZ( double value )
	{
		rotationZ = value;
	}

	/**
	 * Get translation along X axis (in model units).
	 *
	 * @return  Translation along X axis (in model units).
	 */
	public double getTranslationX()
	{
		return translationX;
	}

	/**
	 * Set translation along X axis (in model units).
	 *
	 * @param   value   Translation along X axis (in model units).
	 */
	public void setTranslationX( double value )
	{
		translationX = value;
	}

	/**
	 * Get translation along Y axis (in model units).
	 *
	 * @return  Translation along Y axis (in model units).
	 */
	public double getTranslationY()
	{
		return translationY;
	}

	/**
	 * Set translation along Y axis (in model units).
	 *
	 * @param   value   Translation along Y axis (in model units).
	 */
	public void setTranslationY( double value )
	{
		translationY = value;
	}

	/**
	 * Get translation along Z axis (in model units).
	 *
	 * @return  Translation along Z axis (in model units).
	 */
	public double getTranslationZ()
	{
		return translationZ;
	}

	/**
	 * Set translation along Z axis (in model units).
	 *
	 * @param   value   Translation along Z axis (in model units).
	 */
	public void setTranslationZ( double value )
	{
		translationZ = value;
	}
}
