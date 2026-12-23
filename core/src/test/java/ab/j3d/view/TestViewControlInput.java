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
package ab.j3d.view;

import lombok.*;
import org.jspecify.annotations.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import static org.junit.jupiter.api.Assertions.*;
import java.awt.event.*;
import java.util.*;
import java.util.stream.*;
import javax.swing.*;

import ab.j3d.*;
import ab.j3d.appearance.*;
import ab.j3d.awt.view.java2d.*;
import ab.j3d.control.*;
import ab.j3d.geom.*;
import ab.j3d.model.*;

/**
 * This class tests the {@link ViewControlInput} class.
 *
 * @author G.B.M. Rupert
 * @author Mart Slot
 */
class TestViewControlInput
{
	private record RayCase( BasicRay3D ray, int expectedCount, @Nullable List<String> expectedIds )
	{
	}

	/**
	 * Name of this class.
	 */
	private static final String CLASS_NAME = TestViewControlInput.class.getName();

	/**
	 * Creates a new Object3D in a plane shape, with a top and a bottom face.
	 *
	 * @param size The size of the plane
	 *
	 * @return The plane object
	 */
	private static Object3D createPlane( double size )
	{
		double halfSize = size / 2.0;
		var lf = new Vector3D( -halfSize, -halfSize, 0.0 );
		var rf = new Vector3D( halfSize, -halfSize, 0.0 );
		var rb = new Vector3D( halfSize, halfSize, 0.0 );
		var lb = new Vector3D( -halfSize, halfSize, 0.0 );

		var red = new BasicAppearance();
		red.setAmbientColor( Color4.RED );
		red.setDiffuseColor( Color4.RED );
		red.setSpecularColor( Color4.WHITE );
		red.setShininess( 16 );

		var green = new BasicAppearance();
		green.setAmbientColor( Color4.GREEN );
		green.setDiffuseColor( Color4.GREEN );
		green.setSpecularColor( Color4.WHITE );
		green.setShininess( 16 );

		var builder = new Object3DBuilder();
		/* top    */
		builder.addFace( new Vector3D[] { lf, lb, rb, rf }, red, false, false ); // Z =  size
		/* bottom */
		builder.addFace( new Vector3D[] { lb, lf, rf, rb }, green, false, false ); // Z = -size
		return builder.getObject3D();
	}

	/**
	 * Test the {@link ViewControlInput#getIntersections} method.
	 */
	@ParameterizedTest
	@MethodSource( "rayCases" )
	void testGetIntersections( RayCase testCase )
	{
		/*
		 * Create test scene.
		 */
		Object3D plane1 = createPlane( 100.0 );
		Object3D plane2 = createPlane( 100.0 );
		Object3D plane3 = createPlane( 100.0 );
		Object3D plane4 = createPlane( 100.0 );
		Object3D plane5 = createPlane( 100.0 );
		Object3D plane6 = createPlane( 100.0 );
		Object3D plane7 = createPlane( 100.0 );

		Matrix3D transform1 = Matrix3D.getTransform( 90.0, 0.0, 0.0, 0.0, 0.0, 0.0 );
		Matrix3D transform2 = Matrix3D.getTransform( 90.0, 0.0, 0.0, 10.0, -1.0, 0.0 );
		Matrix3D transform3 = Matrix3D.getTransform( 90.0, 0.0, 0.0, -10.0, -20.0, 0.0 );
		Matrix3D transform4 = Matrix3D.getTransform( 45.0, 90.0, 0.0, -150.0, 0.0, 0.0 );
		Matrix3D transform5 = Matrix3D.getTransform( -45.0, 90.0, 0.0, -150.0, 0.0, 0.0 );
		Matrix3D transform6 = Matrix3D.getTransform( 90.0, 0.0, 0.0, 150.0, 0.0, 0.0 );
		Matrix3D transform7 = Matrix3D.getTransform( 0.0, 90.0, 0.0, 150.0, 0.0, 0.0 );

		var scene = new Scene( Scene.MM );
		scene.addContentNode( "Plane 1", transform1, plane1 );
		scene.addContentNode( "Plane 2", transform2, plane2 );
		scene.addContentNode( "Plane 3", transform3, plane3 );
		scene.addContentNode( "Plane 4", transform4, plane4 );
		scene.addContentNode( "Plane 5", transform5, plane5 );
		scene.addContentNode( "Plane 6", transform6, plane6 );
		scene.addContentNode( "Plane 7", transform7, plane7 );

		var input = new ViewControlTestInput( new Java2dView( scene, null ) );

		List<Face3DIntersection> selection = input.getIntersections( testCase.ray() );
		assertEquals( testCase.expectedCount(), selection.size(), "Incorrect number of intersected faces;" );

		List<String> expectedIds = testCase.expectedIds();
		if ( expectedIds != null )
		{
			assertEquals( expectedIds, selection.stream().map( Face3DIntersection::getObjectID ).toList(), "The planes are not listed from front to back" );
		}
	}

	private static Stream<RayCase> rayCases()
	{
		return Stream.of(
		new RayCase( new BasicRay3D( -45.0, -500.0, 0.0, 0.0, 1.0, 0.0, true ), 2, List.of( "Plane 3", "Plane 1" ) ),
		new RayCase( new BasicRay3D( 45.0, -500.0, 0.0, 0.0, 1.0, 0.0, true ), 2, List.of( "Plane 2", "Plane 1" ) ),
		new RayCase( new BasicRay3D( 0.0, -500.0, 0.0, 0.0, 1.0, 0.0, true ), 3, List.of( "Plane 3", "Plane 2", "Plane 1" ) ),
		new RayCase( new BasicRay3D( -125.0, -500.0, 0.0, 0.0, 1.0, 0.0, true ), 2, List.of( "Plane 4", "Plane 5" ) ),
		new RayCase( new BasicRay3D( -149.9, -500.0, 0.0, 0.0, 1.0, 0.0, true ), 2, List.of( "Plane 4", "Plane 5" ) ),
		new RayCase( new BasicRay3D( -150.0, -500.0, 0.0, 0.0, 1.0, 0.0, true ), 2, null ),
		new RayCase( new BasicRay3D( 200.0, -25.0, 0.0, -Math.sqrt( 0.5 ), Math.sqrt( 0.5 ), 0.0, true ), 2, List.of( "Plane 6", "Plane 7" ) ),
		new RayCase( new BasicRay3D( 100.0, 0.0, -25.0, 1.0, 0.0, 0.0, true ), 1, List.of( "Plane 7" ) ),
		new RayCase( new BasicRay3D( 100.0, 0.0, -100.0, 1.0, 0.0, 0.0, true ), 0, List.of() ),
		new RayCase( new BasicRay3D( -60.1, 0.0, -500.0, 0.0, 0.0, 1.0, true ), 0, List.of() ) );
	}

	/**
	 * Test the {@link ViewControlInput#mousePressed} method.
	 *
	 * @throws Exception if the test fails.
	 */
	@Test
	void testMousePressed()
	throws Exception
	{
		System.out.println( CLASS_NAME + ".testMousePressed()" );

		/*
		 * Create test scene.
		 */
		Object3D plane1 = createPlane( 100.0 );
		Object3D plane2 = createPlane( 100.0 );

		Matrix3D transform1 = Matrix3D.getTransform( 90.0, 0.0, 0.0, 0.0, 0.0, 0.0 );
		Matrix3D transform2 = Matrix3D.getTransform( 0.0, 0.0, 0.0, 0.0, 0.0, -75.0 );

		var scene = new Scene( Scene.MM );
		scene.addContentNode( "Plane 1", transform1, plane1 );
		scene.addContentNode( "Plane 2", transform2, plane2 );

		/*
		 * Perform tests.
		 */
		var input = new ViewControlTestInput( new Java2dView( scene, null ) );

		int modifiers = MouseEvent.BUTTON1_DOWN_MASK | MouseEvent.SHIFT_DOWN_MASK;
		var e = new MouseEvent( new JPanel(), MouseEvent.MOUSE_PRESSED, 0L, modifiers, 0, 0, 1, false, MouseEvent.BUTTON1 );
		input.mousePressed( e );

		assertTrue( input.getLastEvent() instanceof ControlInputEvent, "The last event is not a MouseControlEvent" );
		ControlInputEvent event = (ControlInputEvent)input.getLastEvent();
		assertSame( e, event.getInputEvent(), "Should get event back" );

		int lastNumber = event.getSequenceNumber();

		modifiers = MouseEvent.BUTTON1_DOWN_MASK | MouseEvent.CTRL_DOWN_MASK;
		e = new MouseEvent( new JPanel(), MouseEvent.MOUSE_PRESSED, 0L, modifiers, 50, 50, 1, false, MouseEvent.BUTTON2 );
		input.mousePressed( e );

		assertTrue( input.getLastEvent() instanceof ControlInputEvent, "The last event is not a MouseControlEvent" );
		event = (ControlInputEvent)input.getLastEvent();

		assertSame( e, event.getInputEvent(), "Should get event back" );

		assertEquals( lastNumber, event.getSequenceNumber(), "The event number has changed" );
	}

	/**
	 * Test the {@link ViewControlInput#mouseReleased} method.
	 *
	 * @throws Exception if the test fails.
	 */
	@Test
	void testMouseReleased()
	throws Exception
	{
		System.out.println( CLASS_NAME + ".testMouseReleased()" );

		/*
		 * Create test scene.
		 */
		Object3D plane1 = createPlane( 100.0 );
		Object3D plane2 = createPlane( 100.0 );

		Matrix3D transform1 = Matrix3D.getTransform( 90.0, 0.0, 0.0, 0.0, 0.0, 0.0 );
		Matrix3D transform2 = Matrix3D.getTransform( 0.0, 0.0, 0.0, 0.0, 0.0, -75.0 );

		var scene = new Scene( Scene.MM );
		scene.addContentNode( "Plane 1", transform1, plane1 );
		scene.addContentNode( "Plane 2", transform2, plane2 );

		/*
		 * Perform tests.
		 */
		var input = new ViewControlTestInput( new Java2dView( scene, null ) );

		int modifiers = MouseEvent.SHIFT_DOWN_MASK;
		var e = new MouseEvent( new JPanel(), MouseEvent.MOUSE_RELEASED, 0L, modifiers, 0, 0, 1, false, MouseEvent.BUTTON1 );
		input.mouseReleased( e );

		assertTrue( input.getLastEvent() instanceof ControlInputEvent, "The last event is not a MouseControlEvent" );
		ControlInputEvent event = (ControlInputEvent)input.getLastEvent();

		assertSame( e, event.getInputEvent(), "Should get event back" );
		int lastNumber = event.getSequenceNumber();

		modifiers = MouseEvent.CTRL_DOWN_MASK;
		e = new MouseEvent( new JPanel(), MouseEvent.MOUSE_RELEASED, 0L, modifiers, 0, 0, 1, false, MouseEvent.BUTTON3 );
		input.mouseReleased( e );

		assertTrue( input.getLastEvent() instanceof ControlInputEvent, "The last event is not a MouseControlEvent" );
		event = (ControlInputEvent)input.getLastEvent();

		assertSame( e, event.getInputEvent(), "Should get event back" );
		assertEquals( lastNumber + 1, event.getSequenceNumber(), "The event number has not increased" );
	}

	/**
	 * This inner class implements {@link ViewControlInput} for testing.
	 */
	public static class ViewControlTestInput
	extends ViewControlInput
	{
		/**
		 * Last event that was handled.
		 */
		@Getter
		private @Nullable EventObject lastEvent;

		/**
		 * Create view control input used in tests.
		 *
		 * @param view {@link View3D} whose input events to monitor.
		 */
		public ViewControlTestInput( View3D view )
		{
			super( view );

			lastEvent = null;

			addControlInputListener( new ControlInputListener()
			{
				@Override
				public void inputReceived( ControlInputEvent event )
				{
					lastEvent = event;
				}
			} );
		}

		@Override
		public Projector getProjector()
		{
			return Projector.createInstance( ProjectionPolicy.PERSPECTIVE, 100, 100, 1.0, Scene.M, 10.0, 1000.0, Math.toRadians( 45.0 ), 1.0 );
		}

		@Override
		public Matrix3D getScene2View()
		{
			return new Matrix3D( 1.0, 0.0, 0.0, 0.0,
			                     0.0, 0.0, 1.0, 0.0,
			                     0.0, -1.0, 0.0, -500.0 );
		}

		@Override
		public Matrix3D getView2Scene()
		{
			return new Matrix3D( 1.0, 0.0, 0.0, 0.0,
			                     0.0, 0.0, -1.0, -500.0,
			                     0.0, 1.0, 0.0, 0.0 );
		}
	}
}
