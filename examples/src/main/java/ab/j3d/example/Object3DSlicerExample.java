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
package ab.j3d.example;

import java.awt.*;
import java.io.*;
import java.net.*;
import java.util.*;
import javax.swing.*;

import ab.j3d.*;
import ab.j3d.appearance.*;
import ab.j3d.awt.view.*;
import ab.j3d.control.*;
import ab.j3d.geom.*;
import ab.j3d.loader.*;
import ab.j3d.model.*;
import ab.j3d.view.*;

/**
 * This application provides an example for  the {@link Object3DSlicer} class.
 *
 * @author Peter S. Heijnen
 */
public class Object3DSlicerExample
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
		var example = new Object3DSlicerExample();

		var frame = new JFrame( "Slicer Demo" );
		frame.setDefaultCloseOperation( WindowConstants.EXIT_ON_CLOSE );
		frame.setContentPane( example.viewPanel );
		frame.setSize( 1024, 700 );

		Toolkit toolkit = frame.getToolkit();
		GraphicsConfiguration graphicsConfiguration = frame.getGraphicsConfiguration();
		Rectangle screenBounds = graphicsConfiguration.getBounds();
		Insets screenInsets = toolkit.getScreenInsets( graphicsConfiguration );
		frame.setLocation( screenBounds.x + ( screenBounds.width + screenInsets.left + screenInsets.right - frame.getWidth() ) / 2,
		                   screenBounds.y + ( screenBounds.height + screenInsets.top + screenInsets.bottom - frame.getHeight() ) / 2 );

		frame.setVisible( true );
	}

	/**
	 * 3D scene.
	 */
	private final Scene scene;

	/**
	 * Appearance for 3D object.
	 */
	private final Appearance objectAppearance = BasicAppearance.createForColor( new Color4f( 1.0f, 1.0f, 1.0f, 0.3f ) );

	/**
	 * Override appearance to use for top object.
	 */
	private final Appearance topAppearance = BasicAppearances.BLUE;

	/**
	 * Override appearance to use for bottom object.
	 */
	private final Appearance bottomAppearance = BasicAppearances.RED;

	/**
	 * Appearance for slice.
	 */
	private final Appearance sliceAppearance = BasicAppearances.ALU_PLATE;

	/**
	 * Appearance to use for cutting plane.
	 */
	private final BasicAppearance planeAppearance = BasicAppearance.createForColor( new Color4f( 0.3f, 0.3f, 0.3f, 0.3f ) );

	/**
	 * UV-map to use for all textures.
	 */
	private final BoxUVMap uvMap = new BoxUVMap( Scene.MM );

	/**
	 * The object slicer.
	 */
	private final Object3DSlicer slicer;

	/**
	 * Show cutting plane.
	 */
	private boolean showCuttingPlane = true;

	/**
	 * Size of shown cutting plane.
	 */
	private double cuttingPlaneSize = 300.0;

	/**
	 * Object to slice.
	 */
	private final Object3D object;

	/**
	 * Panel with 3D view of result.
	 */
	private final JPanel viewPanel;

	/**
	 * Cutting plane rotation parameter.
	 */
	private double cuttingPlaneRx = 0.0;

	/**
	 * Cutting plane rotation parameter.
	 */
	private double cuttingPlaneRy = 0.0;

	/**
	 * Cutting plane translation parameter.
	 */
	private double cuttingPlaneDistance = 0.0;

	/**
	 * Construct demo.
	 *
	 * @throws IOException if an error occurs while loading the 3D object.
	 */
	private Object3DSlicerExample()
	throws IOException
	{
		Object3D object = loadObject( Matrix3D.IDENTITY, getUrl( "data/bordatore.stl" ), true, true );
		Bounds3D objectBounds = object.getOrientedBoundingBox();
		Vector3D objectCenter = objectBounds.center();
		this.object = object;

		Vector3D viewFrom = objectCenter.plus( 0.0, -2000.0, 250.0 );
		Vector3D viewAt = objectCenter;

		var scene = new Scene( Scene.MM );
		Scene.addLegacyLights( scene );
		scene.addContentNode( "object", Matrix3D.IDENTITY, object );
		this.scene = scene;

		var slicer = new Object3DSlicer();
		slicer.setTopEnabled( true );
		slicer.setTopCapped( true );
		slicer.setTopAppearance( topAppearance );
		slicer.setSliceEnabled( true );
		slicer.setSliceAppearance( sliceAppearance );
		slicer.setSliceUVMap( uvMap );
		slicer.setBottomEnabled( true );
		slicer.setBottomCapped( true );
		slicer.setBottomAppearance( bottomAppearance );
		this.slicer = slicer;

		update();

		JPanel viewPanel = createView( viewFrom, viewAt );
		viewPanel.add( createOptionsPanel(), BorderLayout.EAST );
		this.viewPanel = viewPanel;
	}

	/**
	 * Slice 3D object and update scene.
	 */
	private void update()
	{
		Bounds3D objectBounds = object.getOrientedBoundingBox();
		Vector3D objectCenter = objectBounds.center();

		Matrix3D plane2object = Matrix3D.getTransform( cuttingPlaneRy, cuttingPlaneRx, 0.0, objectCenter.x, objectCenter.y, objectCenter.z );
		double planeDistance = cuttingPlaneDistance;
		var planeNormal = new Vector3D( plane2object.xz, plane2object.yz, plane2object.zz );
		plane2object = plane2object.setTranslation( plane2object.rotate( 0.0, 0.0, planeDistance ) );

		if ( showCuttingPlane )
		{
			var planeObject = new Object3D();
			Appearance planeAppearance = this.planeAppearance;
			FaceGroup planeGroup = planeObject.getFaceGroup( planeAppearance, false, true );
			var planeFaceBuilder = new Face3DBuilder( planeObject, Vector3D.POSITIVE_Z_AXIS );
			double size = cuttingPlaneSize;
			planeFaceBuilder.addQuad( new Vector3D( -size, -size, 0.0 ), new Vector3D( size, -size, 0.0 ), new Vector3D( size, size, 0.0 ), new Vector3D( -size, size, 0.0 ) );
			planeGroup.addFace( planeFaceBuilder.buildFace3D() );
			scene.addContentNode( "cuttingPlane", plane2object, planeObject );
		}
		else
		{
			scene.removeContentNode( "cuttingPlane" );
		}

		slicer.setCuttingPlane( plane2object );
		slicer.slice( object );

		boolean objectShown = ( scene.getContentNode( "object" ) != null );
		Object3D topObject = slicer.getTopObject();
		Object3D sliceObject = slicer.getSliceObject();
		Object3D bottomObject = slicer.getBottomObject();

		double planeOffset = 0.0;

		if ( slicer.isTopEnabled() && slicer.isBottomEnabled() && ( slicer.isTopCapped() || slicer.isBottomCapped() ) )
		{
			planeOffset += 25.0;
		}

		if ( slicer.isSliceEnabled() )
		{
			planeOffset += 25.0;
		}

		if ( topObject != null )
		{
			scene.addContentNode( "slicedTop", Matrix3D.getTranslation( objectShown ? new Vector3D( 0.0, 0.0, objectBounds.sizeZ() ) : planeNormal.multiply( planeOffset ) ), topObject );
		}
		else
		{
			scene.removeContentNode( "slicedTop" );
		}

		if ( sliceObject != null )
		{
			scene.addContentNode( "slice", Matrix3D.IDENTITY, sliceObject );
		}
		else
		{
			scene.removeContentNode( "slice" );
		}

		if ( bottomObject != null )
		{
			scene.addContentNode( "slicedBottom", Matrix3D.getTranslation( objectShown ? new Vector3D( 0.0, 0.0, -objectBounds.sizeZ() ) : planeNormal.multiply( -planeOffset ) ), bottomObject );
		}
		else
		{
			scene.removeContentNode( "slicedBottom" );
		}
	}

	/**
	 * Create 3D view panel.
	 *
	 * @param viewFrom Camera from-point.
	 * @param viewAt   Camera to-point.
	 *
	 * @return 3D view panel.
	 */
	private JPanel createView( Vector3D viewFrom, Vector3D viewAt )
	{
		JOGLConfiguration configuration = JOGLConfiguration.createSafeInstance();
		configuration.setFSAAEnabled( true );
		configuration.setPerPixelLightingEnabled( true );
		configuration.setVertexBufferObjectsEnabled( true );

		RenderEngine renderEngine = RenderEngineFactory.createJOGLEngine( new ClassLoaderTextureLibrary( getClass().getClassLoader() ), configuration );

		View3D view = renderEngine.createView( scene );
		view.setRenderingPolicy( RenderingPolicy.SKETCH );
		view.setBackground( Background.createGradient( new Color4f( 0x67, 0x79, 0x88 ), new Color4f( 0x17, 0x47, 0x72 ), new Color4f( 0x85, 0xA4, 0xBF ), new Color4f( 0x9F, 0xB8, 0xCE ) ) );
		var cameraControl = new FromToCameraControl( view, viewFrom, viewAt );
		cameraControl.setPanEventModifiers( 0 );
		view.setCameraControl( cameraControl );

		ViewControlInput controlInput = view.getControlInput();
		controlInput.addControlInputListener( new MouseControl()
		{
			/**
			 * {@link Object3DSlicerExample#cuttingPlaneRx} at drag start.
			 */
			private double dragStartCuttingPlaneRx = 0.0;

			/**
			 * {@link Object3DSlicerExample#cuttingPlaneRy} at drag start.
			 */
			private double dragStartCuttingPlaneRy = 0.0;

			/**
			 * {@link Object3DSlicerExample#cuttingPlaneDistance} at drag start.
			 */
			private double dragStartCuttingPlaneDistance = 0.0;

			@Override
			public void mousePressed( ControlInputEvent event )
			{
				if ( event.getMouseButtonDown() == 2 )
				{
					dragStartCuttingPlaneRx = cuttingPlaneRx;
					dragStartCuttingPlaneRy = cuttingPlaneRy;
				}
				else if ( event.getMouseButtonDown() == 3 )
				{
					dragStartCuttingPlaneDistance = cuttingPlaneDistance;
				}
			}

			@Override
			public void mouseDragged( ControlInputEvent event )
			{
				if ( event.getMouseButtonDown() == 2 )
				{
					cuttingPlaneRx = dragStartCuttingPlaneRx + event.getDragDeltaX();
					cuttingPlaneRy = dragStartCuttingPlaneRy - event.getDragDeltaY();
					update();
				}
				else if ( event.getMouseButtonDown() == 3 )
				{
					cuttingPlaneDistance = dragStartCuttingPlaneDistance + event.getDragDeltaX() - event.getDragDeltaY();
					update();
				}

				super.mouseDragged( event );
			}
		} );

		var viewPanel = new JPanel( new BorderLayout() );
		viewPanel.add( view.getComponent(), BorderLayout.CENTER );
		viewPanel.add( View3DPanel.createToolBar( view, new Locale( "nl" ) ), BorderLayout.SOUTH );
		return viewPanel;
	}

	/**
	 * Construct slicer options panel.
	 *
	 * @return Panel with slicer options.
	 */
	private JComponent createOptionsPanel()
	{
		var result = new Box( BoxLayout.Y_AXIS );

		var objectEnabledCheckBox = new JCheckBox( "Object enabled" );
		result.add( objectEnabledCheckBox );
		objectEnabledCheckBox.setModel( new JToggleButton.ToggleButtonModel()
		{
			@Override
			public boolean isSelected()
			{
				return ( scene.getContentNode( "object" ) != null );
			}

			@Override
			public void setSelected( boolean value )
			{
				super.setSelected( value );
				if ( value != isSelected() )
				{
					if ( value )
					{
						scene.addContentNode( "object", Matrix3D.IDENTITY, object );
					}
					else
					{
						scene.removeContentNode( "object" );
					}
					update();
				}
			}
		} );

		var planeEnabledCheckBox = new JCheckBox( "Show cutting plane" );
		result.add( planeEnabledCheckBox );
		planeEnabledCheckBox.setModel( new JToggleButton.ToggleButtonModel()
		{
			@Override
			public boolean isSelected()
			{
				return showCuttingPlane;
			}

			@Override
			public void setSelected( boolean value )
			{
				super.setSelected( value );
				if ( value != isSelected() )
				{
					showCuttingPlane = value;
					update();
				}
			}
		} );

		result.add( Box.createVerticalStrut( 10 ) );

		var topEnabledCheckBox = new JCheckBox( "Top enabled" );
		result.add( topEnabledCheckBox );
		topEnabledCheckBox.setModel( new JToggleButton.ToggleButtonModel()
		{
			@Override
			public boolean isSelected()
			{
				return slicer.isTopEnabled();
			}

			@Override
			public void setSelected( boolean value )
			{
				super.setSelected( value );
				if ( value != isSelected() )
				{
					slicer.setTopEnabled( value );
					update();
				}
			}
		} );

		var topCappedCheckBox = new JCheckBox( "Top capped" );
		result.add( topCappedCheckBox );
		topCappedCheckBox.setModel( new JToggleButton.ToggleButtonModel()
		{
			@Override
			public boolean isSelected()
			{
				return slicer.isTopCapped();
			}

			@Override
			public void setSelected( boolean value )
			{
				super.setSelected( value );
				if ( value != isSelected() )
				{
					slicer.setTopCapped( value );
					update();
				}
			}
		} );

		var topAppearanceOverrideCheckBox = new JCheckBox( "Top appearance override" );
		result.add( topAppearanceOverrideCheckBox );
		topAppearanceOverrideCheckBox.setModel( new JToggleButton.ToggleButtonModel()
		{
			@Override
			public boolean isSelected()
			{
				return ( slicer.getTopAppearance() != null );
			}

			@Override
			public void setSelected( boolean value )
			{
				super.setSelected( value );
				if ( value != isSelected() )
				{
					slicer.setTopAppearance( value ? topAppearance : null );
					update();
				}
			}
		} );

		result.add( Box.createVerticalStrut( 10 ) );

		var bottomEnabledCheckBox = new JCheckBox( "Bottom enabled" );
		result.add( bottomEnabledCheckBox );
		bottomEnabledCheckBox.setModel( new JToggleButton.ToggleButtonModel()
		{
			@Override
			public boolean isSelected()
			{
				return slicer.isBottomEnabled();
			}

			@Override
			public void setSelected( boolean value )
			{
				super.setSelected( value );
				if ( value != isSelected() )
				{
					slicer.setBottomEnabled( value );
					update();
				}
			}
		} );

		var bottomCappedCheckBox = new JCheckBox( "Bottom capped" );
		result.add( bottomCappedCheckBox );
		bottomCappedCheckBox.setModel( new JToggleButton.ToggleButtonModel()
		{
			@Override
			public boolean isSelected()
			{
				return slicer.isBottomCapped();
			}

			@Override
			public void setSelected( boolean value )
			{
				super.setSelected( value );
				if ( value != isSelected() )
				{
					slicer.setBottomCapped( value );
					update();
				}
			}
		} );

		var bottomAppearanceOverrideCheckBox = new JCheckBox( "Bottom appearance override" );
		result.add( bottomAppearanceOverrideCheckBox );
		bottomAppearanceOverrideCheckBox.setModel( new JToggleButton.ToggleButtonModel()
		{
			@Override
			public boolean isSelected()
			{
				return ( slicer.getBottomAppearance() != null );
			}

			@Override
			public void setSelected( boolean value )
			{
				super.setSelected( value );
				if ( value != isSelected() )
				{
					slicer.setBottomAppearance( value ? bottomAppearance : null );
					update();
				}
			}
		} );

		result.add( Box.createVerticalStrut( 10 ) );

		var sliceEnabledCheckBox = new JCheckBox( "Slice enabled" );
		result.add( sliceEnabledCheckBox );
		sliceEnabledCheckBox.setModel( new JToggleButton.ToggleButtonModel()
		{
			@Override
			public boolean isSelected()
			{
				return slicer.isSliceEnabled();
			}

			@Override
			public void setSelected( boolean value )
			{
				super.setSelected( value );
				if ( value != isSelected() )
				{
					slicer.setSliceEnabled( value );
					update();
				}
			}
		} );

		var intersectFacesCheckBox = new JCheckBox( "Intersect faces" );
		result.add( intersectFacesCheckBox );
		intersectFacesCheckBox.setModel( new JToggleButton.ToggleButtonModel()
		{
			@Override
			public boolean isSelected()
			{
				return slicer.isIntersectFaces();
			}

			@Override
			public void setSelected( boolean value )
			{
				super.setSelected( value );
				if ( value != isSelected() )
				{
					slicer.setIntersectFaces( value );
					update();
				}
			}
		} );

		var intersectTrianglesCheckBox = new JCheckBox( "Intersect triangles" );
		result.add( intersectTrianglesCheckBox );
		intersectTrianglesCheckBox.setModel( new JToggleButton.ToggleButtonModel()
		{
			@Override
			public boolean isSelected()
			{
				return slicer.isIntersectTriangles();
			}

			@Override
			public void setSelected( boolean value )
			{
				super.setSelected( value );
				if ( value != isSelected() )
				{
					slicer.setIntersectTriangles( value );
					update();
				}
			}
		} );

		result.add( Box.createGlue() );
		return result;
	}


	/**
	 * Load 3D object to slice.
	 *
	 * @param transform  Transform to apply to 3D object (scale/rotate).
	 * @param url        3D object URL.
	 * @param smooth     Smooth object.
	 * @param generateUv Generate UV-coordinates for object.
	 *
	 * @return 3D object.
	 *
	 * @throws IOException if an error occurs while loading the 3D object.
	 */
	private Object3D loadObject( Matrix3D transform, URL url, boolean smooth, boolean generateUv )
	throws IOException
	{
		Appearance appearance = objectAppearance;

		Object3D object;

		String path = url.getFile();
		String filename = path.substring( path.lastIndexOf( '/' ) + 1 );

		if ( filename.regionMatches( true, filename.length() - 4, ".stl", 0, 4 ) )
		{
			var loader = new StlLoader();
			loader.setAppearance( appearance );
			InputStream in = url.openStream();
			try
			{
				object = loader.load( transform, in );
			}
			finally
			{
				in.close();
			}
		}
		else if ( filename.regionMatches( true, filename.length() - 4, ".obj", 0, 4 ) )
		{
			var loader = new ObjLoader( transform );
			object = loader.load( new URLResourceLoader( url ), filename );
		}
		else
		{
			throw new RuntimeException( "Don't know how to load '" + path + '\'' );
		}

		if ( smooth )
		{
			object.smooth( 30.0, 0.1, true );
		}

		if ( generateUv )
		{
			BoxUVMap boxMap = uvMap;
			for ( FaceGroup faceGroup : object.getFaceGroups() )
			{
				for ( Face3D face3D : faceGroup.getFaces() )
				{
					UVGenerator uvGenerator = UVGenerator.getColorMapInstance( appearance, boxMap, face3D.getNormal(), false );

					for ( Vertex3D vertex3D : face3D.getVertices() )
					{
						uvGenerator.generate( vertex3D.point );
						vertex3D.colorMapU = uvGenerator.getU();
						vertex3D.colorMapV = uvGenerator.getV();
					}
				}
			}
		}

		return object;
	}

	/**
	 * Get resource file URL.
	 *
	 * @param path Resource path.
	 *
	 * @return Resource file URL.
	 */
	private static URL getUrl( String path )
	{
		URL url = Object3DSlicerExample.class.getResource( path );
		if ( url == null )
		{
			throw new RuntimeException( "Demo data not found!" );
		}
		return url;
	}
}
