/* $Id$
 * ====================================================================
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2010 Peter S. Heijnen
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
 * An extended 'Hello world' example with a simple animation going.
 *
 * @author Peter S. Heijnen
 */
public class AnimatedHelloWorld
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
				var demo = new AnimatedHelloWorld();
				Ab3dExample.createFrame( demo.getClass().getSimpleName(), 800, 600, demo.init( "luscious" ) );
				demo.start();

			}
		} );
	}

	/**
	 * The scene.
	 */
	protected Scene scene;

	/**
	 * Initialize application.
	 *
	 * @param engineName Name of engine to use.
	 *
	 * @return Component containing example.
	 *
	 * @see Ab3dExample#createRenderEngine(String)
	 */
	public Component init( String engineName )
	{
		RenderEngine engine = Ab3dExample.createRenderEngine( engineName );

		Scene scene = createScene();
		this.scene = scene;

		View3D view = engine.createView( scene );
		view.setBackground( Background.createSolid( new Color4f( 0.0f, 0.0f, 0.0f ) ) );
		var lookFrom = new Vector3D( 1.55, -19.73, 7.79 );
		var lookAt = new Vector3D( 0.32, 0.33, 0.80 );
		view.setCameraControl( new FromToCameraControl( view, lookFrom, lookAt, Vector3D.POSITIVE_Z_AXIS ) );
		return view.getComponent();
	}

	/**
	 * Create scene to show.
	 *
	 * @return {@link Scene} to show.
	 */
	protected Scene createScene()
	{
		var scene = new Scene( Scene.M );

		Appearance backgroundAppearance = BasicAppearances.ALU_PLATE;
		var backgroundMap = new BoxUVMap( Scene.CM );
		scene.addContentNode( "alu-plate", Matrix3D.getTranslation( -500.0, 10.0, -500.0 ), new Box3D( 1000.0, 0.1, 1000.0, backgroundAppearance, backgroundMap, backgroundAppearance, backgroundMap, backgroundAppearance, backgroundMap, backgroundAppearance, backgroundMap, backgroundAppearance, backgroundMap, backgroundAppearance, backgroundMap ) );

		scene.addContentNode( "Hello world", Matrix3D.IDENTITY, HelloWorld.createHelloWorld3D() );

		addPrimitivesBelt( scene );

		scene.setAmbient( 0.4f, 0.4f, 0.4f );

		var spotLight1a = new SpotLight3D( Vector3D.normalize( -3.0, 5.0, -3.0 ), 10.0f );
		spotLight1a.setIntensity( 1.0f, 2.0f, 2.0f );
		spotLight1a.setAttenuation( 1.0f, 0.0f, 0.0f );
		spotLight1a.setConcentration( 1.0f );
		spotLight1a.setCastingShadows( true );
		scene.addContentNode( "spotLight1a", Matrix3D.getTranslation( 4.0, -5.0, 3.0 ), spotLight1a );

		var spotLight1b = new SpotLight3D( Vector3D.normalize( -3.0, 5.0, -3.0 ), 10.0f );
		spotLight1b.setIntensity( 2.0f, 1.0f, 1.0f );
		spotLight1b.setAttenuation( 1.0f, 0.0f, 0.0f );
		spotLight1b.setConcentration( 1.0f );
		spotLight1b.setCastingShadows( true );
		scene.addContentNode( "spotLight1b", Matrix3D.getTranslation( 5.0, -5.0, 3.0 ), spotLight1b );

		var spotLight2 = new SpotLight3D( Vector3D.normalize( 0.0, 1.0, 0.0 ), 35.0f );
		spotLight2.setIntensity( 1.0f );
		spotLight2.setAttenuation( 1.0f, 0.0f, 0.0f );
		spotLight2.setConcentration( 1.0f );
		spotLight2.setCastingShadows( true );
		scene.addContentNode( "spotLight2", Matrix3D.getTranslation( 0.0, -10.0, 0.0 ), spotLight2 );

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
	 * @param scene Scene to add content to.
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

		Shape shapeToExtrude = new Arc2D.Double( -1.0, -1.0, 2.0, 2.0, 80.0, 280.0, Arc2D.PIE );

		var builder = new Object3DBuilder();
		Tessellator shapeTessellator = ShapeTools.createTessellator( shapeToExtrude, 0.025 );
		builder.addExtrudedShape( shapeTessellator, Vector3D.POSITIVE_Z_AXIS, true, Matrix3D.IDENTITY, true, BasicAppearances.BLUE, null, false, true, BasicAppearances.RED, null, false, true, BasicAppearances.GREEN, null, false, false, false, false );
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
	 * @return {@link Object3D} containing 'AB' mesh.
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
		freeShape.lineTo( 0.0, -1.0 );
		freeShape.lineTo( -0.4, 1.0 );
		freeShape.lineTo( -0.6, 1.0 );
		freeShape.closePath();

		// B
		freeShape.moveTo( 0.0, -1.0 );
		freeShape.lineTo( 0.3, -1.0 );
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
		 * @param orbitStartAngle Start azimuth angle on orbital sphere.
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
			double time = (double)System.currentTimeMillis();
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
}
