/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2016 Peter S. Heijnen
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
package ab.j3d.control.controltest;

import org.jspecify.annotations.*;
import java.beans.*;
import java.util.*;

import ab.j3d.*;
import ab.j3d.appearance.*;
import ab.j3d.awt.view.*;
import ab.j3d.control.controltest.model.*;
import ab.j3d.geom.*;
import ab.j3d.model.*;
import ab.j3d.view.*;
import ab.j3d.view.View3D;

/**
 * The {@link Model3D} creates a 3d representation of a {@link Model}.
 *
 * @author  Mart Slot
 */
public class Model3D
{
	/**
	 * The appearance for the floor.
	 */
	private static final Appearance FLOOR_APPEARANCE = createApperance( Color4.WHITE );

	/**
	 * The appearance for a Wall.
	 */
	private static final Appearance WALL_APPEARANCE = createApperance( Color4.RED );

	/**
	 * The appearance for a TetraHedron.
	 */
	private static final Appearance HEDRON_APPEARANCE = createApperance( Color4.GREEN );

	/**
	 * The appearance for a selected TetraHedron.
	 */
	private static final Appearance SELECTION_APPEARANCE = createApperance( Color4.BLUE );

	/**
	 * The appearance for a selected face.
	 */
	private static final Appearance FACE_SELECTION_APPEARANCE = createApperance( Color4.MAGENTA );

	/**
	 * Create appearance for solid color.
	 *
	 * @param   color   Color to create appearance for.
	 *
	 * @return  Appearance for solid color.
	 */
	public static Appearance createApperance( Color4 color )
	{
		var result = new BasicAppearance();
		result.setAmbientColor( color );
		result.setDiffuseColor( color );
		result.setSpecularColor( Color4.WHITE );
		result.setShininess( 16 );
		return result;
	}

	/**
	 * {@link Model} whose objects should be translated to 3d.
	 */
	private final Model model;

	/**
	 * 3D scene.
	 */
	private final Scene scene;

	/**
	 * Render engine for 3D scene.
	 */
	private final RenderEngine renderEngine;

	/**
	 * A {@link Set} with all {@link SceneElement}s in the 3d scene.
	 */
	private final Set<SceneElement> elements;

	/**
	 * Construct new Model3D to represent the given {@link Model} in 3D.
	 *
	 * @param   model   {@link Model} whose objects should be translated to 3d.
	 *
	 * @throws  NullPointerException if <code>main</code> is <code>null</code>.
	 */
	public Model3D( Model model )
	{
		PropertyChangeListener propertyListener = new PropertyChangeListener()
		{
			public void propertyChange( PropertyChangeEvent event )
			{
				Model3D.this.propertyChange( event );
			}
		};

		model.addPropertyChangeListener( SceneElement.ELEMENT_CHANGED, propertyListener );
		model.addPropertyChangeListener( Model.SELECTION_CHANGED, propertyListener );
		model.addPropertyChangeListener( Model.FACE_SELECTION_CHANGED, propertyListener );
		this.model = model;

		var scene = new Scene( Scene.FOOT );
		Scene.addLegacyLights( scene );
		this.scene = scene;

		renderEngine = RenderEngineFactory.createJOGLEngine( new DebugTextureLibrary(), new JOGLConfiguration() );

		elements = new HashSet<SceneElement>();

		updateScene();
	}

	/**
	 * Creates a {@link ab.j3d.view.View3D} that displays the 3d scene. The id object
	 * is used to identify the view, and should be unique for each view.
	 *
	 * @return  A {@link View3D} that displays the 3D scene.
	 */
	public View3D createView()
	{
		return renderEngine.createView( scene );
	}

	/**
	 * Called when the {@link Model} has changed, the selection has changed or
	 * a {@link SceneElement} has changed.
	 *
	 * @param   event   {@link PropertyChangeEvent} that was thrown.
	 */
	private void propertyChange( PropertyChangeEvent event )
	{
		String property = event.getPropertyName();

		if ( Model.MODEL_CHANGED == property )
		{
			updateScene();
		}
		else if ( SceneElement.ELEMENT_CHANGED == property )
		{
			SceneElement element = (SceneElement)event.getNewValue();
			updateElement( element );
		}
		else if ( Model.SELECTION_CHANGED == property )
		{
			SceneElement oldSelection = (SceneElement)event.getOldValue();
			SceneElement newSelection = (SceneElement)event.getNewValue();
			updateSelection( oldSelection, newSelection );
		}
		else if ( Model.FACE_SELECTION_CHANGED == property )
		{
			PaintableTriangle oldFace = (PaintableTriangle)event.getOldValue();
			PaintableTriangle newFace = (PaintableTriangle)event.getNewValue();
			updateFaceSelection( oldFace, newFace );
		}
	}

	/**
	 * Updates the scene. Any existing 3d objects are either updated or deleted
	 * if they were removed from the {@link Model}.
	 */
	private void updateScene()
	{
		/*** ALLEEN 'EIGEN' NODES REMOVEN (LAZY REMOVE) ****/

		Set<SceneElement> removedElements = new HashSet<SceneElement>( elements );

		for ( SceneElement element : model.getScene() )
		{
			if ( elements.contains( element ) )
			{
				scene.removeContentNode( element );
				removedElements.remove( element );
			}

			updateElement( element );
		}

		for ( SceneElement element : removedElements )
		{
			scene.removeContentNode( element );
		}
	}

	/**
	 * Updates a {@link SceneElement} in the 3D world. This method recreates the
	 * 3d object and then adds it to the scene.
	 *
	 * @param   element     {@link SceneElement} to update.
	 */
	private void updateElement( SceneElement element )
	{
		Object3D element3D = null;
		Matrix3D transform = element.getTransform();

		if ( element instanceof Floor )
		{
			element3D = createFloor3D( (Floor)element );
		}
		else if ( element instanceof Wall )
		{
			element3D = createWall3D( (Wall)element );
		}
		else if ( element instanceof TetraHedron )
		{
			element3D = createTetraHedron3D( (TetraHedron)element );
		}

		if ( element == model.getSelection() )
		{
			setAppearanceOfAllFaces( element3D, SELECTION_APPEARANCE );
		}

		scene.addContentNode( element, transform, element3D );
		elements.add( element );
	}

	/**
	 * Creates a 3D representation of a {@link Floor}.
	 *
	 * @param   floor   The {@link Floor} for which to make the {@link Object3D}
	 *
	 * @return  3D object representing the {@link Floor}.
	 */
	private static Object3D createFloor3D( Floor floor )
	{
		double halfX = floor.getXSize() / 2.0;
		double halfY = floor.getYSize() / 2.0;

		var builder = new Object3DBuilder();
		builder.addQuad( new Vector3D( -halfX, -halfY, 0.0 ),
		                 new Vector3D( -halfX,  halfY, 0.0 ),
		                 new Vector3D(  halfX,  halfY, 0.0 ),
		                 new Vector3D(  halfX, -halfY, 0.0 ), FLOOR_APPEARANCE, true );
		return builder.getObject3D();
	}

	/**
	 * Creates a 3D representation of a {@link Wall}.
	 *
	 * @param   wall    The {@link Wall} for which to make the {@link Object3D}.
	 *
	 * @return  3D object representing the {@link Wall}.
	 */
	private static Object3D createWall3D( Wall wall )
	{
		double width  = wall.getXSize();
		double height = wall.getZSize();
		double depth  = wall.getYSize();

		Appearance appearance = WALL_APPEARANCE;
		return new Box3D( width, depth, height, new BoxUVMap( Scene.MM ), appearance );
	}

	/**
	 * Creates a 3D representation of a {@link TetraHedron}.
	 *
	 * @param   hedron  {@link TetraHedron} for which to make the
	 *                  {@link Object3D}.
	 *
	 * @return  3D object representing the {@link TetraHedron}.
	 */
	private static Object3D createTetraHedron3D( TetraHedron hedron )
	{
		var result = new Object3D();

		Appearance appearance = HEDRON_APPEARANCE;

		double width     = hedron.getSize();
		double depth     = Math.cos( Math.toRadians( 30.0 ) ) * width;
		double height    = Math.sin( Math.toRadians( 71.0 ) ) * depth;

		double halfWidth = width  / 2.0;
		double depth1    = height / Math.tan( Math.toRadians( 51.0 ) );
		double depth2    = depth  - depth1;

		var v0 = new Vector3D( -halfWidth, -depth2,    0.0 );
		var v1 = new Vector3D(  halfWidth, -depth2,    0.0 );
		var v2 = new Vector3D(        0.0,  depth1,    0.0 );
		var v3 = new Vector3D(        0.0,     0.0, height );

		var builder = new Object3DBuilder();
		/* Bottom */ builder.addTriangle( v2, v0, v1, appearance, false );
		/* Back   */ builder.addTriangle( v3, v1, v0, appearance, false );
		/* Left   */ builder.addTriangle( v3, v0, v2, appearance, false );
		/* Right  */ builder.addTriangle( v3, v2, v1, appearance, false );
		return result;
	}

	/**
	 * Updates selection from <code>oldSelection</code> to
	 * <code>newSelection</code>. The old {@link SceneElement} (if not
	 * <code>null</code>) is given back the normal appearance, while the new
	 * {@link SceneElement} (if not <code>null</code>) is given the color of a
	 * selected {@link SceneElement}.
	 *
	 * @param   oldSelection   Previous selection (may be <code>null</code>).
	 * @param   newSelection   New selection (may be <code>null</code>).
	 */
	private void updateSelection( @Nullable SceneElement oldSelection, @Nullable SceneElement newSelection )
	{
		if ( oldSelection != null )
		{
			ContentNode oldNode = scene.getContentNode( oldSelection );
			Object3D oldObject3D = ( oldNode != null ) ? (Object3D)oldNode.getNode3D() : null;

			Appearance appearance = null;

			if ( oldSelection instanceof Floor )
			{
				appearance = FLOOR_APPEARANCE;
			}
			else if ( oldSelection instanceof Wall )
			{
				appearance = WALL_APPEARANCE;
			}
			else if ( oldSelection instanceof TetraHedron )
			{
				appearance = HEDRON_APPEARANCE;
			}

			setAppearanceOfAllFaces( oldObject3D, appearance );

			ContentNode contentNode = scene.getContentNode( oldSelection );
			contentNode.fireContentUpdated();
		}

		if ( newSelection != null )
		{
			ContentNode newNode = scene.getContentNode( newSelection );
			Object3D newObject3D = ( newNode != null ) ? (Object3D)newNode.getNode3D() : null;

			setAppearanceOfAllFaces( newObject3D, SELECTION_APPEARANCE );
			ContentNode contentNode = scene.getContentNode( newSelection );
			contentNode.fireContentUpdated();
		}
	}

	/**
	 * Updates face selection from <code>oldFace</code> to <code>newFace</code>.
	 * The old face (if not <code>null</code>) is given back the normal appearance,
	 * while the new face (if not <code>null</code>) is given the color of a
	 * selected face.
	 *
	 * @param   oldFace   Previous selection (may be <code>null</code>).
	 * @param   newFace   New selection (may be <code>null</code>).
	 */
	private void updateFaceSelection( @Nullable PaintableTriangle oldFace, @Nullable PaintableTriangle newFace )
	{
		TetraHedron oldHedron = null;
		if ( oldFace != null )
		{
			oldHedron = oldFace.getTetraHedron();

			ContentNode hedronNode = scene.getContentNode( oldHedron );
			Object3D hedron3D = ( hedronNode != null ) ? (Object3D)hedronNode.getNode3D() : null;
			setAppearanceOfAllFaces( hedron3D, SELECTION_APPEARANCE );
		}

		TetraHedron newHedron = null;
		if ( newFace != null )
		{
			newHedron = newFace.getTetraHedron();

			ContentNode hedronNode = scene.getContentNode( newHedron );
			if ( hedronNode != null )
			{
				Object3D hedron3D = (Object3D)hedronNode.getNode3D();

				// FIXME: broken
/*
				final Face3D face = hedron3D.getFace( newFace.getFaceNumber() );
				face.appearance = FACE_SELECTION_APPEARANCE;
*/
			}
		}

		if ( oldHedron != null )
		{
			ContentNode contentNode = scene.getContentNode( oldHedron );
			contentNode.fireContentUpdated();
		}

		if ( ( newHedron != null ) && ( newHedron != oldHedron ) )
		{
			ContentNode contentNode = scene.getContentNode( newHedron );
			contentNode.fireContentUpdated();
		}
	}

	/**
	 * Set appearance of all faces of the specified 3D object.
	 *
	 * @param   object      3D object whose face appearance to set.
	 * @param   appearance    Appearance to set.
	 */
	private static void setAppearanceOfAllFaces( Object3D object, Appearance appearance )
	{
		for ( FaceGroup faceGroup : object.getFaceGroups() )
		{
			faceGroup.setAppearance( appearance );
		}
	}
}
