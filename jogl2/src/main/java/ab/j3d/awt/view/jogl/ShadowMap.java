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

import org.jspecify.annotations.*;
import ab.j3d.*;
import ab.j3d.geom.*;
import ab.j3d.model.*;
import com.jogamp.opengl.*;
import com.jogamp.opengl.fixedfunc.*;
import com.jogamp.opengl.glu.*;

/**
 * Encapsulates a shadow map that represents shadows cast by objects as seen
 * from a single light source.
 *
 * <h3>Sample usage</h3>
 * <p>
 * The following code snippet shows how a shadow map object would typically be
 * used to render shadows.
 * </p>
 * <pre>
 * ShadowMap shadowMap;
 *
 * init( GL gl )
 * {
 *   shadowMap = new ShadowMap( size );
 *   shadowMap.init( gl );
 * }
 *
 * display( GL gl )
 * {
 *   shadowMap.setLight( light, lightTransform );
 *
 *   shadowMap.begin( gl );
 *   // render scene
 *   shadowMap.end( gl );
 *
 *   // bind depth texture
 *   shadowMap.loadProjectionMatrix( gl );
 *   // render scene with projected shadow map
 * }
 * </pre>
 *
 * @author G. Meinders
 */
public class ShadowMap
{
	/**
	 * Transformation from normalized screen coordinates (-1 to 1) to
	 * texture coordinates (0 to 1).
	 */
	private static final double[] SCREEN_TO_TEXTURE = {
		0.5, 0.0, 0.0, 0.0,
		0.0, 0.5, 0.0, 0.0,
		0.0, 0.0, 0.5, 0.0,
		0.5, 0.5, 0.5, 1.0
	};

	/**
	 * Length and width of the shadow map.
	 */
	private final int size;

	/**
	 * Whether a color map should be rendered.
	 */
	private final boolean renderColorMap;

	/**
	 * Framebuffer used to render the shadow map.
	 */
	private @Nullable Framebuffer framebuffer;

	/**
	 * Texture used as the framebuffer's color attachment.
	 */
	private int colorTexture;

	/**
	 * Texture used as the framebuffer's depth attachment.
	 */
	private int depthTexture;

	/**
	 * Light that casts the shadows to be mapped.
	 */
	private @Nullable Light3D light;

	/**
	 * Light-to-scene transformation.
	 */
	private Matrix3D transform;

	/**
	 * Light projection matrix.
	 */
	private double @Nullable [] projectionMatrix;

	/**
	 * Transformation matrix to view the scene from the light source.
	 */
	private double @Nullable [] modelviewMatrix;

	private int @Nullable [] textures;

	/**
	 * Constructs a new shadow map of the given size.
	 *
	 * @param shadowSize Length and width of the shadow map.
	 */
	public ShadowMap( int shadowSize )
	{
		this( shadowSize, false );
	}

	/**
	 * Constructs a new shadow map of the given size. If requested, a color map
	 * is rendered in addition to a depth map. This can be used to easily view
	 * what the light 'sees'.
	 *
	 * @param shadowSize     Length and width of the shadow map.
	 * @param renderColorMap <code>true</code> to render a color map;
	 *                       otherwise only depth is rendered.
	 */
	public ShadowMap( int shadowSize, boolean renderColorMap )
	{
		size = shadowSize;
		this.renderColorMap = renderColorMap;

		framebuffer = null;
		colorTexture = 0;
		depthTexture = 0;

		light = null;
		transform = Matrix3D.IDENTITY;

		projectionMatrix = null;
		modelviewMatrix = null;
	}

	/**
	 * Sets the light to render the shadow map for.
	 *
	 * @param light     Light.
	 * @param transform Light to scene transform.
	 */
	public void setLight( Light3D light, Matrix3D transform )
	{
		this.light = light;
		this.transform = transform;
	}

	/**
	 * Initializes the shadow map.
	 *
	 * @param gl OpenGL pipeline.
	 */
	public void init( GL gl )
	{
		int textureCount = renderColorMap ? 2 : 1;

		textures = new int[ textureCount ];
		gl.glGenTextures( textures.length, textures, 0 );

		var framebuffer = new Framebuffer();
		this.framebuffer = framebuffer;
		framebuffer.bind();

		{
			int depthTexture = textures[ 0 ];
			gl.glBindTexture( GL.GL_TEXTURE_2D, depthTexture );
			gl.glTexImage2D( GL.GL_TEXTURE_2D, 0, GL2ES2.GL_DEPTH_COMPONENT, size, size, 0, GL2ES2.GL_DEPTH_COMPONENT, GL.GL_UNSIGNED_INT, null );
			gl.glTexParameteri( GL.GL_TEXTURE_2D, GL.GL_TEXTURE_MIN_FILTER, GL.GL_LINEAR );
			gl.glTexParameteri( GL.GL_TEXTURE_2D, GL.GL_TEXTURE_MAG_FILTER, GL.GL_LINEAR );
			gl.glTexParameteri( GL.GL_TEXTURE_2D, GL.GL_TEXTURE_WRAP_S, GL.GL_CLAMP_TO_EDGE );
			gl.glTexParameteri( GL.GL_TEXTURE_2D, GL.GL_TEXTURE_WRAP_T, GL.GL_CLAMP_TO_EDGE );
			gl.glTexParameteri( GL.GL_TEXTURE_2D, GL2ES2.GL_TEXTURE_COMPARE_MODE, GL2.GL_COMPARE_R_TO_TEXTURE );
			this.depthTexture = depthTexture;
		}
		gl.glFramebufferTexture2D( GL.GL_FRAMEBUFFER, GL.GL_DEPTH_ATTACHMENT, GL.GL_TEXTURE_2D, this.depthTexture, 0 );

		if ( renderColorMap )
		{
			int colorTexture = textures[ 1 ];
			gl.glBindTexture( GL.GL_TEXTURE_2D, colorTexture );
			gl.glTexImage2D( GL.GL_TEXTURE_2D, 0, GL.GL_RGBA, size, size, 0, GL.GL_RGBA, GL.GL_UNSIGNED_INT, null );
			gl.glTexParameteri( GL.GL_TEXTURE_2D, GL.GL_TEXTURE_MIN_FILTER, GL.GL_LINEAR );
			gl.glTexParameteri( GL.GL_TEXTURE_2D, GL.GL_TEXTURE_MAG_FILTER, GL.GL_LINEAR );
			gl.glTexParameteri( GL.GL_TEXTURE_2D, GL.GL_TEXTURE_WRAP_S, GL.GL_CLAMP_TO_EDGE );
			gl.glTexParameteri( GL.GL_TEXTURE_2D, GL.GL_TEXTURE_WRAP_T, GL.GL_CLAMP_TO_EDGE );
			this.colorTexture = colorTexture;

			gl.glFramebufferTexture2D( GL.GL_FRAMEBUFFER, GL.GL_COLOR_ATTACHMENT0, GL.GL_TEXTURE_2D, this.colorTexture, 0 );
		}
		else
		{
			framebuffer.disableColorAttachments();
		}

		framebuffer.check();
		Framebuffer.unbind();
	}

	public void delete()
	{
		GL gl = GLContext.getCurrentGL();

		if ( framebuffer != null )
		{
			framebuffer.delete();
			framebuffer = null;
		}

		if ( textures != null )
		{
			gl.glDeleteTextures( textures.length, textures, 0 );
			textures = null;
		}
	}

	/**
	 * Prepares for rendering of the shadow map.
	 *
	 * @param gl    OpenGL pipeline.
	 * @param scene Scene being rendered.
	 */
	public void begin( GL gl, Scene scene )
	{
		GL2 gl2 = gl.getGL2();
		var glu = new GLU();

		// Store projection matrix for final rendering pass.
		gl2.glPushAttrib( GL2.GL_VIEWPORT_BIT );
		gl2.glMatrixMode( GLMatrixFunc.GL_PROJECTION );
		gl2.glPushMatrix();

		// Adjust viewport size and projection matrix for shadow map.
		gl.glViewport( 0, 0, size, size );
		gl2.glLoadIdentity();

		// View from light.
		Matrix3D lightViewTransform = Matrix3D.IDENTITY;
		Bounds3D sceneBounds = scene.getBounds();
		if ( sceneBounds != null )
		{
			Vector3D lightTarget = sceneBounds.center();

			Light3D light = this.light;
			Matrix3D lightNodeTransform = transform;

			if ( light instanceof DirectionalLight3D )
			{
				DirectionalLight3D directional = (DirectionalLight3D)light;
				lightViewTransform = Matrix3D.getFromToTransform( Vector3D.ZERO, lightNodeTransform.rotate( directional.getDirection() ), Vector3D.POSITIVE_Z_AXIS, Vector3D.POSITIVE_Y_AXIS );
			}
			else if ( light instanceof SpotLight3D )
			{
				SpotLight3D spot = (SpotLight3D)light;
				lightViewTransform = Matrix3D.getFromToTransform( lightNodeTransform.getTranslation(), lightNodeTransform.transform( spot.getDirection() ), Vector3D.POSITIVE_Z_AXIS, Vector3D.POSITIVE_Y_AXIS );
			}
			else
			{
				lightViewTransform = Matrix3D.getFromToTransform( lightNodeTransform.getTranslation(), lightTarget, Vector3D.POSITIVE_Z_AXIS, Vector3D.POSITIVE_Y_AXIS );
			}

			Bounds3D transformedBounds = GeometryTools.convertObbToAabb( lightViewTransform, sceneBounds );
			Vector3D min = transformedBounds.min();
			Vector3D max = transformedBounds.max();

			double zFar = -min.z;

			if ( light instanceof DirectionalLight3D )
			{
				double zNear = -max.z;
				gl2.glOrtho( min.x, max.x, min.y, max.y, zNear, zFar );
			}
			else
			{
				double zNear = Math.max( zFar / 10000.0, -max.z );

				if ( light instanceof SpotLight3D )
				{
					SpotLight3D spot = (SpotLight3D)light;
					glu.gluPerspective( 2.0 * (double)spot.getSpreadAngle(), 1.0, zNear, zFar );
				}
				else // point light
				{
					// TODO: Calculating optimal field of view would improve shadows and avoid clipping. However, a true point-light (FoV=180) cannot be modeled in this way.
					glu.gluPerspective( 30.0, 1.0, zNear, zFar );
				}
			}
		}

		gl2.glMatrixMode( GLMatrixFunc.GL_MODELVIEW );
		gl2.glLoadIdentity();
		JOGLTools.glMultMatrixd( gl, lightViewTransform );

		double[] projectionMatrix = new double[ 16 ];
		gl2.glGetDoublev( GLMatrixFunc.GL_PROJECTION_MATRIX, projectionMatrix, 0 );
		this.projectionMatrix = projectionMatrix;

		double[] modelviewMatrix = new double[ 16 ];
		gl2.glGetDoublev( GLMatrixFunc.GL_MODELVIEW_MATRIX, modelviewMatrix, 0 );
		this.modelviewMatrix = modelviewMatrix;

		framebuffer.bind();

		/* Clear buffers. */
		gl.glClearDepth( 1.0 );
		if ( renderColorMap )
		{
			gl.glClearColor( 0.0f, 0.0f, 0.0f, 0.0f );
			gl.glClear( GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT );
		}
		else
		{
			gl.glClear( GL.GL_DEPTH_BUFFER_BIT );
		}
	}

	/**
	 * Finishes rendering of the shadow map.
	 *
	 * @param gl OpenGL pipeline.
	 */
	public void end( GL gl )
	{
		Framebuffer.unbind();

		// Restore viewport size and camera projection.
		GL2 gl2 = gl.getGL2();
		gl2.glMatrixMode( GLMatrixFunc.GL_PROJECTION );
		gl2.glPopMatrix();
		gl2.glPopAttrib();
	}

	/**
	 * Loads the projection matrix for projecting the shadow map on the scene.
	 *
	 * @param gl OpenGL pipeline.
	 */
	public void loadProjectionMatrix( GL gl )
	{
		GL2 gl2 = gl.getGL2();
		gl2.glLoadMatrixd( SCREEN_TO_TEXTURE, 0 );
		gl2.glMultMatrixd( projectionMatrix, 0 );
		gl2.glMultMatrixd( modelviewMatrix, 0 );
	}

	/**
	 * Returns the depth texture.
	 *
	 * @return OpenGL texture.
	 */
	public int getDepthTexture()
	{
		return depthTexture;
	}

	/**
	 * Returns the color texture, if any.
	 *
	 * @return OpenGL texture.
	 */
	public int getColorTexture()
	{
		return colorTexture;
	}
}
