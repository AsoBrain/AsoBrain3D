/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2025 Peter S. Heijnen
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
package ab.j3d.view;

import ab.j3d.*;
import ab.j3d.geom.*;
import ab.j3d.model.*;
import org.jspecify.annotations.*;

/**
 * A projector defines abstract methods to project 3D points on to a 2D
 * surface (image plate, view plane, screen) and back. Implementations
 * of this class provide several projection methods.
 *
 * @author Rob Veneberg
 * @author Peter S. Heijnen
 */
public abstract class Projector
{
	/**
	 * Image width in pixels.
	 */
	protected final int imageWidth;

	/**
	 * Image height in pixels.
	 */
	protected final int imageHeight;

	/**
	 * Image width in pixels.
	 */
	protected final int imageCenterX;

	/**
	 * Image height in pixels.
	 */
	protected final int imageCenterY;

	/**
	 * Image resolution in meters per pixel.
	 */
	protected final double imageResolution;

	/**
	 * View unit in meters per unit (e.g. {@link ab.j3d.model.Scene#MM}).
	 */
	protected final double viewUnit;

	/**
	 * Front clipping plane distance in view units.
	 */
	protected final double frontClipDistance;

	/**
	 * Back clipping plane distance in view units.
	 */
	protected final double backClipDistance;

	/**
	 * Linear zoom factor.
	 */
	protected final double zoomFactor;

	/**
	 * Scale factor from view coordinates to image coordinates (pixels).
	 */
	protected final double view2pixels;

	/**
	 * Horizontal limit of view volume.
	 * <p />
	 * This is the distance from the left edge of the view volume to the
	 * center of the view volume.
	 * <pre>
	 *    +-------------+
	 *   /             /|
	 *  /             / |
	 * +-------------+  |
	 * |             |  |
	 * |             |  |
	 * |             |  |
	 * |<---->0      |  |
	 * |             |  +
	 * |             | /
	 * |             |/
	 * +-------------+
	 * </pre>
	 */
	protected final double limitX;

	/**
	 * Vertical limit of view volume.
	 * <p />
	 * This is the distance from the top edge of the view volume to the
	 * center of the view volume.
	 * <pre>
	 *    +-------------+
	 *   /             /|
	 *  /             / |
	 * +-------------+  |
	 * |      ^      |  |
	 * |      |      |  |
	 * |      v      |  |
	 * |      0      |  |
	 * |             |  +
	 * |             | /
	 * |             |/
	 * +-------------+
	 * </pre>
	 */
	protected final double limitY;

	/**
	 * Viewing frustum.
	 */
	private @Nullable ViewingFrustum viewingFrustum;

	/**
	 * Create projector with the specified properties.
	 *
	 * @param   projectionPolicy    Projection policy.
	 * @param   imageWidth          Image width in pixels.
	 * @param   imageHeight         Image height in pixels.
	 * @param   imageResolution     Image resolution in meters per pixel.
	 * @param   viewUnit            Unit scale factor (e.g. {@link ab.j3d.model.Scene#MM}).
	 * @param   frontClipDistance   Front clipping plane distance in view units.
	 * @param   backClipDistance    Back clipping plane distance in view units.
	 * @param   fieldOfView         Camera's field of view in radians.
	 * @param   zoomFactor          Linear zoom factor.
	 *
	 * @return  Projector instance.
	 *
	 * @throws  IllegalArgumentException if no projector could be created for
	 *          the specified properties.
	 */
	public static Projector createInstance( ProjectionPolicy projectionPolicy, int imageWidth, int imageHeight, double imageResolution, double viewUnit, double frontClipDistance, double backClipDistance, double fieldOfView, double zoomFactor )
	{
		Projector result;

		switch ( projectionPolicy )
		{
			case PERSPECTIVE :
				result = new PerspectiveProjector( imageWidth, imageHeight, imageResolution, viewUnit, frontClipDistance, backClipDistance, fieldOfView, zoomFactor );
				break;

			case PARALLEL :
				result = new ParallelProjector( imageWidth, imageHeight, imageResolution, viewUnit, frontClipDistance, backClipDistance, zoomFactor );
				break;

			default :
				throw new IllegalArgumentException( "unknown projection policy: " + projectionPolicy );
		}

		return result;
	}

	/**
	 * Construct new Projector.
	 *
	 * @param   imageWidth          Image width in pixels.
	 * @param   imageHeight         Image height in pixels.
	 * @param   imageResolution     Image resolution in meters per pixel.
	 * @param   viewUnit            Unit scale factor (e.g. {@link ab.j3d.model.Scene#MM}).
	 * @param   frontClipDistance   Front clipping plane distance in view units.
	 * @param   backClipDistance    Back clipping plane distance in view units.
	 * @param   zoomFactor          Linear zoom factor.
	 *
	 * @throws  IllegalArgumentException if <code>frontClipDistance</code> is
	 *          negative, zero or not less than <code>backClipDistance</code>.
	 */
	protected Projector( int imageWidth, int imageHeight, double imageResolution, double viewUnit, double frontClipDistance, double backClipDistance, double zoomFactor )
	{
		if ( frontClipDistance <= 0.0 )
		{
			throw new IllegalArgumentException( "frontClipDistance <= 0.0: " + frontClipDistance );
		}

		if ( frontClipDistance >= backClipDistance )
		{
			throw new IllegalArgumentException( "frontClipDistance >= backClipDistance: " + frontClipDistance + " >= " + backClipDistance );
		}

		this.viewUnit          = viewUnit;
		this.imageWidth        = imageWidth;
		this.imageHeight       = imageHeight;
		imageCenterX      = imageWidth / 2;
		imageCenterY      = imageHeight / 2;
		this.imageResolution   = imageResolution;
		this.frontClipDistance = frontClipDistance;
		this.backClipDistance  = backClipDistance;
		this.zoomFactor        = zoomFactor;

		double view2pixels = zoomFactor * viewUnit / imageResolution;

		this.view2pixels = view2pixels;
		limitX      = (double)imageWidth  / ( 2.0 * view2pixels );
		limitY      = (double)imageHeight / ( 2.0 * view2pixels );
		viewingFrustum = null;
	}

	/**
	 * Returns whether the given bounds intersect the view volume.
	 *
	 * @param   transform   Transform from bounds to scene space.
	 * @param   bounds      Bounds to be checked.
	 *
	 * @return  <code>true</code> if the bounds intersect the view volume.
	 */
	public boolean inViewVolume( Matrix3D transform, Bounds3D bounds )
	{
		ViewingFrustum frustum = getViewingFrustum();
		return ( frustum == null ) || frustum.contains( transform, bounds );
	}

	/**
	 * Returns the viewing frustum for this projector.
	 *
	 * @return  Viewing frustum.
	 */
	public @Nullable ViewingFrustum getViewingFrustum()
	{
		ViewingFrustum result = viewingFrustum;
		if ( result == null )
		{
			Matrix4D projectionMatrix = getProjectionMatrix();
			if ( projectionMatrix != null )
			{
				result = new ViewingFrustum( projectionMatrix );
				viewingFrustum = result;
			}
		}
		return result;
	}

	/**
	 * This function tests if a face lies within the view volume of this
	 * projector. The view coordinates of the face vertices are specified as a
	 * <code>double</code>-array argument.
	 *
	 * @param   face                Face to test against view volume.
	 * @param   vertexCoordinates   View coordinates of object's vertices.
	 *
	 * @return  <code>true</code> if the face lies completely within the view volume;
	 *          <code>false</code> if the face has no vertices, or lies (partly)
	 *          outside the view volume.
	 *
	 * @see     #inViewVolume(double, double, double)
	 */
	public final boolean inViewVolume( Face3D face, double[] vertexCoordinates )
	{
		boolean result = false;

		int vertexCount = face.getVertexCount();
		if ( vertexCount > 0 )
		{
//			final int[] vertexIndices = face.getVertexIndices();
//			for ( int vertex = 0 ; vertex < vertexCount ; vertex++ )
//			{
//				final int vertexIndex = vertexIndices[ vertex ] * 3;
//
//				final double x = vertexCoordinates[ vertexIndex ];
//				final double y = vertexCoordinates[ vertexIndex + 1 ];
//				final double z = vertexCoordinates[ vertexIndex + 2 ];
//
//				if ( inViewVolume( x, y, z ) )
//				{
					result = true;
//					break;
//				}
//			}
		}

		return result;
	}

	/**
	 * This function tests if a polygon lies outside the view volume of this projector.
	 *
	 * @param   vertices    Vertices that specify the polygon (one triplet per vertex).
	 *
	 * @return  <code>true</code> if the polygon lies completely outside the view volume;
	 *          <code>false</code> if the polygon has no vertices, or lies (partly)
	 *          inside the view volume.
	 *
	 * @see     #inViewVolume(double, double, double)
	 */
	public final boolean outsideViewVolume( double[] vertices )
	{
		boolean result = false;

		if ( vertices.length / 3 > 0 )
		{
			result = true;

			for ( int i = 0 ; i < vertices.length ; i += 3 )
			{
				if ( inViewVolume( vertices[ i ], vertices[ i + 1 ], vertices[ i + 2 ] ) )
				{
					result = false;
					break;
				}
			}
		}

		return result;
	}

	/**
	 * This function tests if a point defined in view coordinates lies within
	 * the view volume of this projector.
	 *
	 * @param   x           X coordinate of point in view.
	 * @param   y           Y coordinate of point in view.
	 * @param   z           Z coordinate of point in view.
	 *
	 * @return  <code>true</code> if the point lies within the view volume;
	 *          <code>false</code> if the point lies outside the view volume.
	 *
	 * @see     #inViewVolume(Face3D, double[])
	 */
	public abstract boolean inViewVolume( double x, double y, double z );

	/**
	 * This function tests if a point defined in view coordinates lies within
	 * the view volume of this projector.
	 *
	 * @param   point       Point in view coordinates.
	 *
	 * @return  <code>true</code> if the point lies within the view volume;
	 *          <code>false</code> if the point lies outside the view volume.
	 */
	public boolean inViewVolume( Vector3D point )
	{
		return inViewVolume( point.x, point.y, point.z );
	}

	/**
	 * This function projects a set of 3D points in view coordinates onto the 2D
	 * image (image plate, view plane, screen).
	 *
	 * @param   source      Source array with 3D coordinates.
	 * @param   target      Target array for 2D coordinates (reused if it is not
	 *                      <code>null</code> and large enough).
	 * @param   pointCount  Number of points to project.
	 *
	 * @return  Array with projected 2D points (newly created if the supplied
	 *          <code>target</code> array was <code>null</code> or too small).
	 */
	public double[] project( double[] source, double[] target, int pointCount )
	{
		int resultLength = pointCount * 2;

		double[] result = target;
		if ( ( result == null ) || ( result.length < resultLength ) )
		{
			result = new double[ resultLength ];
		}

		for ( int resultIndex = 0, sourceIndex = 0; resultIndex < resultLength; resultIndex += 2 )
		{
			project( result, resultIndex, source[ sourceIndex++ ], source[ sourceIndex++ ], source[ sourceIndex++ ] );
		}

		return result;
	}

	/**
	 * This method projects a 3D point in view coordinates onto the 2D image
	 * (image plate, view plane, screen).
	 *
	 * The 2D point is stored in the <code>result</code> array as 2 elements at
	 * <code>resultOffset</code>.
	 *
	 * @param   result          Target array to store result in.
	 * @param   resultOffset    Offset in <code>result</code>.
	 * @param   point           3D point in view to project onto 2D plane.
	 */
	public void project( double[] result, int resultOffset, Vector3D point )
	{
		project( result, resultOffset, point.getX(), point.getY(), point.getZ() );
	}

	/**
	 * This method projects a 3D point in view coordinates onto the 2D image
	 * (image plate, view plane, screen).
	 *
	 * The 2D point is stored in the <code>result</code> array as 2 elements at
	 * <code>resultOffset</code>.
	 *
	 * @param   result          Target array to store result in.
	 * @param   resultOffset    Offset in <code>result</code>.
	 * @param   viewX           X coordinate of point in view.
	 * @param   viewY           Y coordinate of point in view.
	 * @param   viewZ           Z coordinate of point in view.
	 */
	public abstract void project( double[] result, int resultOffset, double viewX, double viewY, double viewZ );

	/**
	 * This function projects a set of 3D points in view coordinates onto the 2D
	 * image (image plate, view plane, screen).
	 *
	 * @param   source      Source array with 3D coordinates.
	 * @param   target      Target array for 2D coordinates (reused if it is not
	 *                      <code>null</code> and large enough).
	 * @param   pointCount  Number of points to project.
	 *
	 * @return  Array with projected 2D points (newly created if the supplied
	 *          <code>target</code> array was <code>null</code> or too small).
	 */
	public float[] project( double[] source, float[] target, int pointCount )
	{
		int resultLength = pointCount * 2;

		float[] result = target;
		if ( ( result == null ) || ( result.length < resultLength ) )
		{
			result = new float[ resultLength ];
		}

		for ( int resultIndex = 0, sourceIndex = 0; resultIndex < resultLength; resultIndex += 2 )
		{
			project( result, resultIndex, source[ sourceIndex++ ], source[ sourceIndex++ ], source[ sourceIndex++ ] );
		}

		return result;
	}

	/**
	 * This method projects a 3D point in view coordinates onto the 2D image
	 * (image plate, view plane, screen).
	 *
	 * The 2D point is stored in the <code>result</code> array as 2 elements at
	 * <code>resultOffset</code>.
	 *
	 * @param   result          Target array to store result in.
	 * @param   resultOffset    Offset in <code>result</code>.
	 * @param   point           3D point in view to project onto 2D plane.
	 */
	public void project( float[] result, int resultOffset, Vector3D point )
	{
		project( result, resultOffset, point.getX(), point.getY(), point.getZ() );
	}

	/**
	 * This method projects a 3D point in view coordinates onto the 2D image
	 * (image plate, view plane, screen).
	 *
	 * The 2D point is stored in the <code>result</code> array as 2 elements at
	 * <code>resultOffset</code>.
	 *
	 * @param   result          Target array to store result in.
	 * @param   resultOffset    Offset in <code>result</code>.
	 * @param   viewX           X coordinate of point in view.
	 * @param   viewY           Y coordinate of point in view.
	 * @param   viewZ           Z coordinate of point in view.
	 */
	public abstract void project( float[] result, int resultOffset, double viewX, double viewY, double viewZ );

	/**
	 * This function projects a set of 3D points in view coordinates onto the 2D
	 * image (image plate, view plane, screen).
	 *
	 * @param   source      Source array with 3D coordinates.
	 * @param   target      Target array for 2D coordinates (reused if it is not
	 *                      <code>null</code> and large enough).
	 * @param   pointCount  Number of points to project.
	 *
	 * @return  Array with projected 2D points (newly created if the supplied
	 *          <code>target</code> array was <code>null</code> or too small).
	 */
	public int[] project( double[] source, int[] target, int pointCount )
	{
		int resultLength = pointCount * 2;

		int[] result = target;
		if ( ( result == null ) || ( result.length < resultLength ) )
		{
			result = new int[ resultLength ];
		}

		for ( int resultIndex = 0, sourceIndex = 0; resultIndex < resultLength; resultIndex += 2 )
		{
			project( result, resultIndex, source[ sourceIndex++ ], source[ sourceIndex++ ], source[ sourceIndex++ ] );
		}

		return result;
	}

	/**
	 * This method projects a 3D point in view coordinates onto the 2D image
	 * (image plate, view plane, screen).
	 *
	 * The 2D point is stored in the <code>result</code> array as 2 elements at
	 * <code>resultOffset</code>.
	 *
	 * @param   result          Target array to store result in.
	 * @param   resultOffset    Offset in <code>result</code>.
	 * @param   point           3D point in view to project onto 2D plane.
	 */
	public void project( int[] result, int resultOffset, Vector3D point )
	{
		project( result, resultOffset, point.getX(), point.getY(), point.getZ() );
	}

	/**
	 * This method projects a 3D point in view coordinates onto the 2D image
	 * (image plate, view plane, screen). The 3
	 *
	 * The 2D point is stored in the <code>result</code> array as 2 elements at
	 * <code>resultOffset</code>.
	 *
	 * @param   result          Target array to store result in.
	 * @param   resultOffset    Offset in <code>result</code>.
	 * @param   viewX           X coordinate of point in view.
	 * @param   viewY           Y coordinate of point in view.
	 * @param   viewZ           Z coordinate of point in view.
	 */
	public abstract void project( int[] result, int resultOffset, double viewX, double viewY, double viewZ );

	/**
	 * Get image width in pixels.
	 *
	 * @return  Image width in pixels.
	 */
	public int getImageWidth()
	{
		return imageWidth;
	}

	/**
	 * Get image height in pixels.
	 *
	 * @return  Image height in pixels.
	 */
	public int getImageHeight()
	{
		return imageHeight;
	}

	/**
	 * Get image resolution in meters per pixel.
	 *
	 * @return  Image resolution in meters per pixel.
	 */
	public double getImageResolution()
	{
		return imageResolution;
	}

	/**
	 * Get view unit in meters per unit.
	 *
	 * @return  View unit in meters per unit (e.g. {@link ab.j3d.model.Scene#MM}).
	 */
	public double getViewUnit()
	{
		return viewUnit;
	}

	/**
	 * Get front clipping plane distance in view units.
	 *
	 * @return  Front clipping plane distance in view units.
	 */
	public double getFrontClipDistance()
	{
		return frontClipDistance;
	}

	/**
	 * Get back clipping plane distance in view units.
	 *
	 * @return  Back clipping plane distance in view units.
	 */
	public double getBackClipDistance()
	{
		return backClipDistance;
	}

	/**
	 * Get linear zoom factor.
	 *
	 * @return  Linear zoom factor.
	 */
	public double getZoomFactor()
	{
		return zoomFactor;
	}

	/**
	 * Get multiplicative scale factor from view coordinates to image
	 * coordinates (pixels).
	 *
	 * @return  Scale factor from view units to pixels.
	 */
	public double getView2pixels()
	{
		return view2pixels;
	}

	/**
	 * This method does the oposite of project. Where project returns a point on
	 * the screen for a given point in the 3D view, this method returns the
	 * point in the view for a given point on the screen. <code>x</code> and
	 * <code>y</code> are the screen coordinates, and distance is the distance
	 * between the viewing plane and the 'unprojected' coordinate.
	 *
	 * @param   imageX  X image plane coordinate (pixels).
	 * @param   imageY  Y image plane coordinate (pixels).
	 * @param   viewZ   Z coordinate relative to view plane (view units).
	 *
	 * @return  3D view coordinates for the given 2D image coordinates.
	 */
	public abstract Vector3D imageToView( double imageX, double imageY, double viewZ );

	/**
	 * Returns the scale of a single pixel in view coordinates at the given
	 * viewing distance.
	 *
	 * @param viewZ Z-coordinate relative to view plane (view units).
	 */
	public abstract double imageToViewScale( double viewZ );

	/**
	 * Get a ray originating from a (mouse) pointer at (<code>pointerX</code>,
	 * <code>pointerY</code>) on the image plate, pointing into the view volume.
	 * <p />
	 * The ray is defined in the view's coordinate system, but may optionally be
	 * transformed using the <code>transform</code> argument.
	 *
	 * @param   transform   Optional transformation to apply to ray.
	 * @param   pointerX    X coordinate of pointer on image (in pixels).
	 * @param   pointerY    Y coordinate of pointer on image (in pixels).
	 *
	 * @return  Ray from pointer into view volume (VCS if not transformed).
	 */
	public abstract Ray3D getPointerRay( Matrix3D transform, double pointerX, double pointerY );

	/**
	 * Returns a projection matrix for this projection.
	 *
	 * @return  Projection matrix.
	 */
	public abstract Matrix4D getProjectionMatrix();

	/**
	 * Perspective projector implementation.
	 * <p />
	 * Perspective projection maps 3D points on a 2D surface by taking the
	 * intersection point between the image plate and a line from the eye to
	 * the 3D point.
	 * <pre>
	 *  3D points     |
	 *     (1)---___  |Projected 2D points
	 *              -(a)-____
	 *                |      ---(E) Eye point
	 *                |___---
	 *         (2)__-(b)
	 *                |
	 * *          image plate
	 * </pre>
	 */
	public static class PerspectiveProjector
		extends Projector
	{
		/**
		 * Eye distance in view coordinates.
		 */
		private final double eyeDistance;

		/**
		 * Construct perspective projector.
		 *
		 * @param   imageWidth          Image width in pixels.
		 * @param   imageHeight         Image height in pixels.
		 * @param   imageResolution     Image resolution in meters per pixel.
		 * @param   viewUnit            Unit scale factor (e.g. {@link ab.j3d.model.Scene#MM}).
		 * @param   frontClipDistance   Front clipping plane distance in view units.
		 * @param   backClipDistance    Back clipping plane distance in view units.
		 * @param   fieldOfView         Camera's field of view in radians.
		 * @param   zoomFactor          Linear zoom factor.
		 */
		PerspectiveProjector( int imageWidth, int imageHeight, double imageResolution, double viewUnit, double frontClipDistance, double backClipDistance, double fieldOfView, double zoomFactor )
		{
			super( imageWidth, imageHeight, imageResolution, viewUnit, frontClipDistance, backClipDistance, zoomFactor );

			double viewWidth   = (double)imageWidth / view2pixels;

			eyeDistance = viewWidth / ( 2.0 * Math.tan( fieldOfView / 2.0 ) );
		}

		@Override
		public Ray3D getPointerRay( Matrix3D transform, double pointerX, double pointerY )
		{
			double centerX     = (double)( imageCenterX );
			double centerY     = (double)( imageCenterY );

			double viewX = ( pointerX - centerX ) / view2pixels;
			double viewY = ( centerY - pointerY ) / view2pixels;

			double distance = Math.sqrt( viewX * viewX + viewY * viewY + eyeDistance * eyeDistance );

			double directionX = viewX / distance;
			double directionY = viewY / distance;
			double directionZ = -eyeDistance / distance;

			return new BasicRay3D( transform, viewX - eyeDistance * directionX, viewY - eyeDistance * directionY, -eyeDistance - eyeDistance * directionZ, directionX, directionY, directionZ, true );
		}

		@Override
		public void project( double[] result, int resultOffset, double viewX, double viewY, double viewZ )
		{
			double f = viewToImageScale( viewZ );
			double x = imageCenterX - f * viewX;
			double y = imageCenterY + f * viewY;

			result[ resultOffset ] = x;
			result[ resultOffset + 1 ] = y;
		}

		@Override
		public void project( float[] result, int resultOffset, double viewX, double viewY, double viewZ )
		{
			double f = viewToImageScale( viewZ );
			double x = imageCenterX - f * viewX;
			double y = imageCenterY + f * viewY;

			result[ resultOffset ] = (float)x;
			result[ resultOffset + 1 ] = (float)y;
		}

		@Override
		public void project( int[] result, int resultOffset, double viewX, double viewY, double viewZ )
		{
			double f = viewToImageScale( viewZ );
			double x = imageCenterX - f * viewX;
			double y = imageCenterY + f * viewY;

			result[ resultOffset ] = (int)Math.floor( x + 0.5 );
			result[ resultOffset + 1 ] = (int)Math.floor( y + 0.5 );
		}

		@Override
		public Vector3D imageToView( double imageX, double imageY, double viewZ )
		{
			double f = imageToViewScale( viewZ );
			double viewX = ( imageCenterX - imageX ) * f;
			double viewY = ( imageY - imageCenterY ) * f;
			return new Vector3D( viewX, viewY, viewZ );
		}

		private double viewToImageScale( double viewZ )
		{
			return view2pixels / ( ( viewZ + eyeDistance ) / eyeDistance - 1.0 );
		}

		@Override
		public double imageToViewScale( double viewZ )
		{
			return ( ( viewZ + eyeDistance ) / eyeDistance - 1.0 ) / view2pixels;
		}

		@Override
		public boolean inViewVolume( double x, double y, double z )
		{
			boolean result;

			double depth = -z;
			if ( ( depth >= frontClipDistance ) && ( depth <= backClipDistance ) )
			{
				result = true;
//				final double f      = 1.0 - z / _eyeDistance;
//				final double limitX = _limitX * f;
//				final double limitY = _limitY * f;
//
//				result = ( x >= -limitX ) && ( x <= limitX )
//				      && ( y >= -limitY ) && ( y <= limitY );
			}
			else /* outside front/back clipping plane */
			{
				result = false;
			}

			return result;
		}

		/**
		 * Returns the eye distance.
		 *
		 * @return  Distance from the screen to the user's eye(s).
		 */
		public double getEyeDistance()
		{
			return eyeDistance;
		}

		@Override
		public Matrix4D getProjectionMatrix()
		{
			double zNear = getFrontClipDistance();
			double zFar = getBackClipDistance();
			double aspect = (double)getImageWidth() / (double)getImageHeight();
			double f = 2.0 * getEyeDistance() * getView2pixels() / (double)getImageHeight();

			return new Matrix4D(
				f / aspect, 0.0, 0.0, 0.0,
				0.0, f, 0.0, 0.0,
				0.0, 0.0, ( zFar + zNear ) / ( zNear - zFar ), 2.0 * zFar * zNear / ( zNear - zFar ),
				0.0, 0.0, -1.0, 0.0
			);
		}
	}

	/**
	 * Parallel projector implementation.
	 * <p />
	 * Parallel projection maps 3D X and Y coordinates linearly to 2D
	 * coordinates. Depth information (Z) is ignored completely. It only scales,
	 * translates, and flips the Y axis direction.
	 */
	static class ParallelProjector
		extends Projector
	{
		/**
		 * Direction of pointer ray.
		 */
		private static final Vector3D POINTER_DIRECTION = Vector3D.NEGATIVE_Z_AXIS;

		/**
		 * Construct parallel projector.
		 *
		 * @param   imageWidth          Image width in pixels.
		 * @param   imageHeight         Image height in pixels.
		 * @param   imageResolution     Image resolution in meters per pixel.
		 * @param   viewUnit            Unit scale factor in meters per view unit.
		 * @param   frontClipDistance   Front clipping plane distance in view units.
		 * @param   backClipDistance    Back clipping plane distance in view units.
		 * @param   zoomFactor          Linear zoom factor.
		 */
		ParallelProjector( int imageWidth, int imageHeight, double imageResolution, double viewUnit, double frontClipDistance, double backClipDistance, double zoomFactor )
		{
			super( imageWidth, imageHeight, imageResolution, viewUnit, frontClipDistance, backClipDistance, zoomFactor );
		}

		@Override
		public Ray3D getPointerRay( Matrix3D transform, double pointerX, double pointerY )
		{
			Vector3D origin    = imageToView( pointerX, pointerY, 0.0 );
			Vector3D direction = POINTER_DIRECTION;

			return new BasicRay3D( transform, origin, direction, false );
		}

		@Override
		public void project( double[] result, int resultOffset, double viewX, double viewY, double viewZ )
		{
			double x = imageCenterX + view2pixels * viewX;
			double y = imageCenterY - view2pixels * viewY;

			result[ resultOffset ] = x;
			result[ resultOffset + 1 ] = y;
		}

		@Override
		public void project( float[] result, int resultOffset, double viewX, double viewY, double viewZ )
		{
			double x = imageCenterX + view2pixels * viewX;
			double y = imageCenterY - view2pixels * viewY;

			result[ resultOffset ] = (float)x;
			result[ resultOffset + 1 ] = (float)y;
		}

		@Override
		public void project( int[] result, int resultOffset, double viewX, double viewY, double viewZ )
		{
			double x = imageCenterX + view2pixels * viewX;
			double y = imageCenterY - view2pixels * viewY;

			result[ resultOffset ] = (int) Math.floor( x + 0.5);
			result[ resultOffset + 1 ] = (int) Math.floor( y + 0.5 );
		}

		@Override
		public Vector3D imageToView( double imageX, double imageY, double viewZ )
		{
			double centerX     = (double)imageWidth / 2.0;
			double centerY     = (double)imageHeight / 2.0;

			double viewX = ( imageX - centerX ) / view2pixels;
			double viewY = ( centerY - imageY ) / view2pixels;

			return new Vector3D( viewX, viewY, viewZ );
		}

		@Override
		public double imageToViewScale( double viewZ )
		{
			return 1.0 / view2pixels;
		}

		@Override
		public boolean inViewVolume( double x, double y, double z )
		{
			double depth = -z;
			return ( x >= -limitX ) && ( x <= limitX )
			    && ( y >= -limitY ) && ( y <= limitY )
			    && ( depth >= frontClipDistance ) && ( depth <= backClipDistance );
		}

		@Override
		public Matrix4D getProjectionMatrix()
		{
			double left = -limitX;
			double right = limitX;
			double bottom = -limitY;
			double top = limitY;
			double near = frontClipDistance;
			double far = backClipDistance;

			return new Matrix4D(
				2.0 / ( right - left ), 0.0, 0.0, -( right + left ) / ( right - left ),
				0.0, 2.0 / ( top - bottom ), 0.0, -( top + bottom ) / ( top - bottom ),
				0.0, 0.0, -2.0 / ( far - near ), -( far + near ) / ( far - near ),
				0.0, 0.0, 0.0, 1.0
			);
		}
	}

}
