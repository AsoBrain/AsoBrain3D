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
package ab.j3d.demo;

import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import javax.swing.*;

import ab.j3d.*;
import ab.j3d.appearance.*;
import ab.j3d.awt.*;
import ab.j3d.control.*;
import ab.j3d.geom.*;
import ab.j3d.model.*;
import ab.j3d.view.*;
import org.jetbrains.annotations.*;

/**
 * TODO
 *
 * @author  G. Meinders
 * @version $Revision$ $Date$
 */
public class FrustumDemo
{
	/**
	 * Run application.
	 *
	 * @param args Command-line arguments.
	 *
	 * @throws Exception if the application crashes.
	 */
	public static void main( String[] args )
	throws Exception
	{
		SwingUtilities.invokeAndWait( new Runnable()
		{
			@Override
			public void run()
			{
				var demo = new FrustumDemo();
				Ab3dExample.createFrame( demo.getClass().getSimpleName(), 800, 600, demo.init( "luscious" ) );
				demo.start();
			}
		} );
	}

	/**
	 * The scene.
	 */
	protected Scene scene;

	protected View3D normalView;

	private FrustumNode frustumNode;

	/**
	 * Initialize application.
	 *
	 * @param   engineName  Name of engine to use.
	 *
	 * @return  Component containing example.
	 *
	 * @see     {@link Ab3dExample#createRenderEngine(String)}
	 */
	public Component init( String engineName )
	{
		RenderEngine engine = Ab3dExample.createRenderEngine( engineName );

		Scene scene = createScene();
		this.scene = scene;

		var panel = new JPanel();
		panel.setLayout( new GridLayout( 1, 2 ) );

		View3D normalView = engine.createView( scene );
		normalView.setFrontClipDistance( 1.0 );
		normalView.setBackClipDistance( 100.0 );
		normalView.setBackground( Background.createSolid( new Color4f( 0.0f, 0.0f, 0.0f ) ) );

//		normalView.setProjectionPolicy( ProjectionPolicy.PARALLEL );
//		normalView.setZoomFactor( 0.1 );

//		normalView.setCameraControl( new FromToCameraControl( normalView, new Vector3D( 1.55, -19.73, 7.79 ), new Vector3D( 0.32, 0.33, 0.80 ), Vector3D.POSITIVE_Z_AXIS ) );
		normalView.setCameraControl( new FromToCameraControl( normalView, new Vector3D( 1.55, -19.73, 7.79 ), Vector3D.ZERO, Vector3D.POSITIVE_Z_AXIS ) );
		panel.add( normalView.getComponent() );
		this.normalView = normalView;

		normalView.addViewListener( new ViewListener()
		{
			public void beforeFrame( View3D view )
			{
				frustumNode.update();
			}

			public void afterFrame( View3D view )
			{
			}
		} );

		View3D frustumView = engine.createView( scene );
		frustumView.appendRenderStyleFilter( new RenderStyleFilter()
		{
			public RenderStyle applyFilter( RenderStyle style, Object context )
			{
				RenderStyle result = style;
				if ( context instanceof Node3DPath )
				{
					Node3DPath path = (Node3DPath)context;
					if ( path.getNode() instanceof Object3D )
					{
						Object3D object = (Object3D)path.getNode();
						Projector projector = normalView.getProjector();
						Matrix3D scene2View = normalView.getScene2View();
						Matrix3D object2Scene = path.getTransform();
						boolean visible = projector.inViewVolume( object2Scene.multiply( scene2View ), object.getOrientedBoundingBox() );

						result = style.clone();
						result.setExtraAlpha( visible ? 1.0f : 0.2f );
					}
				}
				return result;
			}
		} );
		frustumView.setViewFrustumCulling( false );
		frustumView.setBackground( Background.createSolid( new Color4f( 0.0f, 0.0f, 0.0f ) ) );
		frustumView.setCameraControl( new FromToCameraControl( frustumView, new Vector3D( 10.0, -20.0, 10.0 ), new Vector3D( 0.32, 0.33, 0.80 ), Vector3D.POSITIVE_Z_AXIS ) );
		panel.add( frustumView.getComponent() );

		return panel;
	}

	/**
	 * Create scene to show.
	 *
	 * @return  {@link Scene} to show.
	 */
	protected Scene createScene()
	{
		var scene = new Scene( Scene.M );

		Appearance backgroundAppearance = BasicAppearances.ALU_PLATE;
		var backgroundMap = new BoxUVMap( Scene.CM );

		scene.addContentNode( "alu-plate", Matrix3D.getTranslation( -500.0, 10.0, -500.0 ), new Box3D( 1000.0, 0.1, 1000.0, backgroundAppearance, backgroundMap, backgroundAppearance, backgroundMap, backgroundAppearance, backgroundMap, backgroundAppearance, backgroundMap, backgroundAppearance, backgroundMap, backgroundAppearance, backgroundMap ) );
		scene.addContentNode( "Hello world", Matrix3D.IDENTITY, HelloWorld.createHelloWorld3D() );
		addPrimitivesBelt( scene );

//		scene.addContentNode( "box", Matrix3D.IDENTITY, new Box3D( 1.0, 1.0, 1.0, null, BasicAppearances.WHITE ) );

		scene.setAmbient( 0.4f, 0.4f, 0.4f );

		var spotLight1 = new SpotLight3D( Vector3D.normalize( -3.0, 5.0, -3.0 ), 10.0f );
		spotLight1.setIntensity( 3.0f );
		spotLight1.setAttenuation( 1.0f, 0.0f, 0.0f );
		spotLight1.setConcentration( 1.0f );
		spotLight1.setCastingShadows( true );
		scene.addContentNode( "spotLight1", Matrix3D.getTranslation( 4.0, -5.0, 3.0 ), spotLight1 );

		var spotLight2 = new SpotLight3D( Vector3D.normalize( 0.0, 1.0, 0.0 ), 35.0f );
		spotLight2.setIntensity( 1.0f );
		spotLight2.setAttenuation( 1.0f, 0.0f, 0.0f );
		spotLight2.setConcentration( 1.0f );
		spotLight2.setCastingShadows( true );
		scene.addContentNode( "spotLight2", Matrix3D.getTranslation( 0.0, -10.0, 0.0 ), spotLight2 );

		var frustumNode = new FrustumNode();
		scene.addContentNode( "frustum", Matrix3D.IDENTITY, frustumNode );
		this.frustumNode = frustumNode;

		return scene;
	}

	/**
	 * Start animation.
	 */
	public void start()
	{
		scene.setAnimated( true );
	}

	/**
	 * Stop animation.
	 */
	public void stop()
	{
		scene.setAnimated( false );
	}

	/**
	 * Add animated belt of primities to the scene.
	 *
	 * @param   scene   Scene to add content to.
	 */
	private static void addPrimitivesBelt( Scene scene )
	{
		var box = new Transform3D( Matrix3D.getTranslation( -1.0, -1.0, -1.0 ), new Box3D( 2.0, 2.0, 2.0, BasicAppearances.RED, null, BasicAppearances.GREEN, null, BasicAppearances.BLUE, null, BasicAppearances.CYAN, null, BasicAppearances.MAGENTA, null, BasicAppearances.YELLOW, null ) );
		Transform3D boxRotator = new Rotator( 0.0 );
		boxRotator.addChild( box );
		scene.addContentNode( "box", Matrix3D.IDENTITY, boxRotator );

		var sphere = new Sphere3D( 1.0, 13, 13, BasicAppearances.BLUE );
		Transform3D sphereRotator = new Rotator( 60.0 );
		sphereRotator.addChild( sphere );
		scene.addContentNode( "sphere", Matrix3D.IDENTITY, sphereRotator );

		var cylinder = new Cylinder3D( 2.0, 1.0, 15, BasicAppearances.GREEN, null, true, BasicAppearances.BLUE, null, BasicAppearances.RED, null, false );
		Transform3D cylinderRotator = new Rotator( 120.0 );
		cylinderRotator.addChild( cylinder );
		scene.addContentNode( "cylinder", Matrix3D.IDENTITY, cylinderRotator );

		var cone = new Cone3D( 2.0, 1.0, 0.0, 15, BasicAppearances.GREEN, null, true, BasicAppearances.BLUE, null, BasicAppearances.RED, null, false );
		Transform3D coneRotator = new Rotator( 180.0 );
		coneRotator.addChild( cone );
		scene.addContentNode( "cone", Matrix3D.IDENTITY, coneRotator );

		Shape shapeToExtrude = new Arc2D.Double( -1.0, -1.0, 2.0, 2.0, 80.0, 280.0, Arc2D.PIE);
		var builder = new Object3DBuilder();
		Tessellator tessellatedShape = ShapeTools.createTessellator( shapeToExtrude, 0.025 );
		builder.addExtrudedShape( tessellatedShape, Vector3D.POSITIVE_Z_AXIS, true, Matrix3D.IDENTITY, true, BasicAppearances.BLUE, null, false, true, BasicAppearances.RED, null, false, true, BasicAppearances.GREEN, null, false, false, false, false );
		Object3D extrudedShape = builder.getObject3D();

		Transform3D extrudedShapeRotator = new Rotator( 240.0 );
		extrudedShapeRotator.addChild( extrudedShape );
		scene.addContentNode( "extrudedShape", Matrix3D.IDENTITY, extrudedShapeRotator );

		Object3D mesh = createAbMesh();
		Transform3D meshRotator = new Rotator( 300.0 );
		meshRotator.addChild( mesh );
		scene.addContentNode( "mesh", Matrix3D.IDENTITY, meshRotator );
	}

	/**
	 * Create a mesh with two 'AB' characters.
	 *
	 * @return  {@link Object3D} containing 'AB' mesh.
	 */
	private static Object3D createAbMesh()
	{
		Path2D freeShape = new Path2D.Double();

		// A
		freeShape.moveTo( -1.0, -1.0 );
		freeShape.lineTo( -0.7, -1.0 );
		freeShape.lineTo( -0.6, -0.6 );
		freeShape.lineTo( -0.4, -0.6 );
		freeShape.lineTo( -0.3, -1.0 );
		freeShape.lineTo(  0.0, -1.0 );
		freeShape.lineTo( -0.4, 1.0 );
		freeShape.lineTo( -0.6, 1.0 );
		freeShape.closePath();

		// B
		freeShape.moveTo( 0.0, -1.0 );
		freeShape.lineTo(  0.3, -1.0 );
		freeShape.curveTo( 1.0, -1.0, 1.0, 0.0, 0.3, 0.0 );
		freeShape.curveTo( 1.0, 0.0, 1.0, 1.0, 0.3, 1.0 );
		freeShape.lineTo( 0.0, 1.0 );
		freeShape.closePath();

		var builder = new Object3DBuilder();
		Tessellator freeShapeTessellator = ShapeTools.createTessellator( freeShape, 0.1 );
		builder.addExtrudedShape( freeShapeTessellator, new Vector3D( 0.0, 0.0, 0.5 ), true, Matrix3D.getTranslation( 0.0, 0.0, 0.8 ), true, BasicAppearances.BLUE, null, false, true, BasicAppearances.RED, null, false, true, BasicAppearances.GREEN, null, false, false, false, true );
		builder.addExtrudedShape( freeShapeTessellator, new Vector3D( 0.0, 0.0, 0.5 ), true, Matrix3D.getTransform( 0.0, 0.0, 90.0, 0.0, 0.0, 0.0 ), true, BasicAppearances.BLUE, null, false, true, BasicAppearances.RED, null, false, true, BasicAppearances.GREEN, null, false, false, false, true );
		return builder.getObject3D();
	}

	/**
	 * This rotates an object around itself and along a big circle.
	 */
	private static class Rotator
		extends Transform3D
	{
		/**
		 * Orbit radius.
		 */
		private final double orbitRadius;

		/**
		 * Orbit rotation speed about X-axis in degrees per millisecond.
		 */
		private final double orbitRotationSpeedX;

		/**
		 * Orbit rotation speed about Z-axis in degrees per millisecond.
		 */
		private final double orbitRotationSpeedZ;

		/**
		 * Start azimuth angle on orbital sphere.
		 */
		private final double orbitStartAngle;

		/**
		 * Rotation about X-axis in degrees per millisecond.
		 */
		private final double roationSpeedX;

		/**
		 * Rotation about Y-axis in degrees per millisecond.
		 */
		private final double rotationSpeedY;

		/**
		 * Construct rotator.
		 *
		 * @param   orbitStartAngle     Start azimuth angle on orbital sphere.
		 */
		private Rotator( double orbitStartAngle )
		{
			var random = new Random();

			orbitRadius = 6.0;
			orbitRotationSpeedX = 1.0 / 13.0;
			orbitRotationSpeedZ = 1.0 / 11.0;
			this.orbitStartAngle = orbitStartAngle;
			roationSpeedX = 1.0 / ( 5.0 + random.nextDouble() * 15.0 );
			rotationSpeedY = 1.0 / ( 5.0 + random.nextDouble() * 15.0 );
		}

		@NotNull
		@Override
		public Matrix3D getTransform()
		{
			double time = (double) System.currentTimeMillis();
			double orbitAngleZ = orbitStartAngle + time * orbitRotationSpeedZ;
			double orbitAngleX = time * orbitRotationSpeedX;
			double rotationAngleX = time * roationSpeedX;
			double rotationAngleZ = time * rotationSpeedY;

			Matrix3D orbitTransform = Matrix3D.getTransform( orbitAngleX, 0.0, orbitAngleZ, 0.0, 0.0, 0.0 );
			orbitTransform = orbitTransform.plus( orbitTransform.transform( orbitRadius, 0.0, 0.0 ) );
			Matrix3D rotationTransform = Matrix3D.getTransform( rotationAngleX, rotationAngleZ, 0.0, 0.0, 0.0, 0.0 );
			return rotationTransform.multiply( orbitTransform );
		}
	}

	private class FrustumNode
		extends Node3D
	{
		public void update()
		{
			View3D view = normalView;
			Projector projector = view.getProjector();
			Matrix4D projection = projector.getProjectionMatrix();
			Matrix4D scene2projection = projection.multiply( view.getScene2View() );

			removeAllChildren();

			// Fast extraction of viewing frustum planes; see http://crazyjoke.free.fr/doc/3D/plane%20extraction.pdf
			var frustum = new ViewingFrustum( scene2projection );
			Vector4D left = frustum.getLeftPlane();
			Vector4D right = frustum.getRightPlane();
			Vector4D bottom = frustum.getBottomPlane();
			Vector4D top = frustum.getTopPlane();
			Vector4D near = frustum.getNearPlane();
			Vector4D far = frustum.getFarPlane();

			var smallSphere = new Sphere3D( 0.1, 6, 6, BasicAppearances.YELLOW );
			Vector3D lbn = intersectPlanes( left, bottom, near );
			Vector3D rbn = intersectPlanes( right, bottom, near );
			Vector3D ltn = intersectPlanes( left, top, near );
			Vector3D rtn = intersectPlanes( right, top, near );
			Vector3D lbf = intersectPlanes( left, bottom, far );
			Vector3D rbf = intersectPlanes( right, bottom, far );
			Vector3D ltf = intersectPlanes( left, top, far );
			Vector3D rtf = intersectPlanes( right, top, far );
			Vector3D eye = intersectPlanes( left, right, bottom );

			addChild( new Transform3D( Matrix3D.getTranslation( lbn ), smallSphere ) );
			addChild( new Transform3D( Matrix3D.getTranslation( rbn ), smallSphere ) );
			addChild( new Transform3D( Matrix3D.getTranslation( ltn ), smallSphere ) );
			addChild( new Transform3D( Matrix3D.getTranslation( rtn ), smallSphere ) );
			addChild( new Transform3D( Matrix3D.getTranslation( lbf ), smallSphere ) );
			addChild( new Transform3D( Matrix3D.getTranslation( rbf ), smallSphere ) );
			addChild( new Transform3D( Matrix3D.getTranslation( ltf ), smallSphere ) );
			addChild( new Transform3D( Matrix3D.getTranslation( rtf ), smallSphere ) );
			addChild( new Transform3D( Matrix3D.getTranslation( eye ), smallSphere ) );

//			addChild( createPlane( left, new Appearance( 0x80ff0000 ) ) );
//			addChild( createPlane( right, new Appearance( ~0x80ff0000 ) ) );
//			addChild( createPlane( bottom, new Appearance( 0x8000ff00 ) ) );
//			addChild( createPlane( top, new Appearance( ~0x8000ff00 ) ) );
//			addChild( createPlane( near, new Appearance( 0x800000ff ) ) );
//			addChild( createPlane( far, new Appearance( ~0x800000ff ) ) );

			var yellow = new BasicAppearance();
			yellow.setAmbientColor( new Color4f( 1.0f, 1.0f, 0.0f ) );
			yellow.setDiffuseColor( new Color4f( 1.0f, 1.0f, 0.0f, 0.5f ) );
			addChild( createQuad( lbn, lbf, ltf, ltn, yellow ) );
			addChild( createQuad( rbn, rbf, rtf, rtn, yellow ) );
			addChild( createQuad( lbn, rbn, rbf, lbf, yellow ) );
			addChild( createQuad( ltn, rtn, rtf, ltf, yellow ) );
		}

		/**
		 * Returns the single intersection point of three planes. If the planes
		 * do not have a single intersection point, the result is undefined.
		 *
		 * @param   p1  Coefficients of the first plane equation.
		 * @param   p2  Coefficients of the second plane equation.
		 * @param   p3  Coefficients of the third plane equation.
		 *
		 * @return  Intersection point.
		 */
		private Vector3D intersectPlanes( Vector4D p1, Vector4D p2, Vector4D p3 )
		{
			Vector3D c1 = Vector3D.cross( p2.x, p2.y, p2.z, p3.x, p3.y, p3.z );
			Vector3D c2 = Vector3D.cross( p3.x, p3.y, p3.z, p1.x, p1.y, p1.z );
			Vector3D c3 = Vector3D.cross( p1.x, p1.y, p1.z, p2.x, p2.y, p2.z );

			double d = Vector3D.dot( p1.x, p1.y, p1.z, c1.x, c1.y, c1.z );
			double d1 = -p1.w / d;
			double d2 = -p2.w / d;
			double d3 = -p3.w / d;

			double x = Vector3D.dot( c1.x, c2.x, c3.x, d1, d2, d3 );
			double y = Vector3D.dot( c1.y, c2.y, c3.y, d1, d2, d3 );
			double z = Vector3D.dot( c1.z, c2.z, c3.z, d1, d2, d3 );

			return new Vector3D( x, y, z );
		}

		/**
		 * Creates geometry for (part of) a plane with the equation
		 * <var>a</var>x + <var>b</var>y + * <var>c</var>z + <var>d</var> = 0.0
		 *
		 * @param   plane       4D vector specifying the plane coefficients and
		 *                      plane distance, i.e. the vector [a, b, c, d].
		 * @param   appearance    Appearance to be used.
		 *
		 * @return  Rectangle on the specified plane.
		 */
		private Object3D createPlane( Vector4D plane, Appearance appearance )
		{
			double normalLength = Vector3D.length( plane.x, plane.y, plane.z );
			Vector3D normal = Vector3D.normalize( plane.x / normalLength, plane.y / normalLength, plane.z / normalLength );
			Vector3D point = normal.multiply( -plane.w / normalLength );
			Matrix3D planeTransform = Matrix3D.getPlaneTransform( point, normal, true );

			// Make the size of the plane independent of the plane. (Don't ask me how it works.)
			double size = 1.0 / Math.sqrt( planeTransform.determinant() );

			Vector3D p1 = planeTransform.transform( -size, -size, 0.0 );
			Vector3D p2 = planeTransform.transform(  size, -size, 0.0 );
			Vector3D p3 = planeTransform.transform(  size,  size, 0.0 );
			Vector3D p4 = planeTransform.transform( -size,  size, 0.0 );

			var builder = new Object3DBuilder();
			builder.addQuad( p1, p2, p3, p4, appearance, true );
			return builder.getObject3D();
		}

		private Object3D createQuad( Vector3D p1, Vector3D p2, Vector3D p3, Vector3D p4, Appearance appearance )
		{
			var builder = new Object3DBuilder();
			builder.addQuad( p1, p2, p3, p4, appearance, true );
			return builder.getObject3D();
		}
	}

}
