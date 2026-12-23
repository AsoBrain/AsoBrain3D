/*
 * ====================================================================
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2020 Peter S. Heijnen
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
package ab.j3d.awt.view.java2d;

import java.awt.*;
import java.awt.image.*;

import ab.j3d.*;
import ab.j3d.awt.view.*;
import ab.j3d.model.*;
import ab.j3d.view.*;
import org.jetbrains.annotations.*;

/**
 * Java 2D view implementation.
 *
 * @author G.B.M. Rupert
 */
public class Java2dView
extends OffscreenView3D
{
	/**
	 * Component through which a rendering of the view is shown.
	 */
	@NotNull
	private final Java2dViewComponent viewComponent;

	/**
	 * The SceneInputTranslator for this View.
	 */
	@NotNull
	private final ViewControlInput controlInput;

	/**
	 * Front clipping plane distance in view units.
	 */
	private double frontClipDistance;

	/**
	 * Back clipping plane distance in view units.
	 */
	private double backClipDistance;

	/**
	 * Binary Space Partitioning Tree ({@link BSPTree}) of the scene.
	 *
	 * <p>The tree is only calculated when the scene changes (indicated by
	 * the {@link #bspTreeDirty} field).
	 */
	@NotNull
	private final BSPTree bspTree;

	/**
	 * This internal flag is set to indicate that the scene is
	 * changed, so the {@link BSPTree} needs to be re-calculated.
	 */
	private boolean bspTreeDirty;

	/**
	 * Construct new view.
	 *
	 * @param scene      Scene to view.
	 * @param background Background color to use for 3D views. May be
	 *                   {@code null}, in which case the default
	 *                   background color of the current look and feel is
	 *                   used.
	 */
	public Java2dView( @NotNull Scene scene, @Nullable Color background )
	{
		super( scene );

		frontClipDistance = 0.1 / scene.getUnit();
		backClipDistance = 100.0 / scene.getUnit();

		/*
		 * Create view component.
		 */
		var viewComponent = new Java2dViewComponent( this );
		viewComponent.setOpaque( true );
		if ( background != null )
		{
			viewComponent.setBackground( background );
		}
		this.viewComponent = viewComponent;

		var controlInput = new ViewControlInput( this );
		this.controlInput = controlInput;

		var defaultViewControl = new DefaultViewControl();
		controlInput.addControlInputListener( defaultViewControl );
		addOverlay( defaultViewControl );

		bspTree = new BSPTree();
		bspTreeDirty = true;

		update();
	}

	@Override
	public void setBackground( @NotNull Background background )
	{
		Color4 color = background.getColor();
		viewComponent.setBackground( new Color( color.getRedFloat(), color.getGreenFloat(), color.getBlueFloat(), color.getAlphaFloat() ) );
	}

	@Override
	public double getFrontClipDistance()
	{
		return frontClipDistance;
	}

	@Override
	public void setFrontClipDistance( double front )
	{
		frontClipDistance = front;
		update();
	}

	@Override
	public double getBackClipDistance()
	{
		return backClipDistance;
	}

	@Override
	public void setBackClipDistance( double back )
	{
		backClipDistance = back;
		update();
	}

	@Override
	public Component getComponent()
	{
		return viewComponent;
	}

	@Override
	public void contentNodeAdded( @NotNull SceneUpdateEvent event )
	{
		bspTreeDirty = true;
		super.contentNodeAdded( event );
	}

	@Override
	public void contentNodeContentUpdated( @NotNull SceneUpdateEvent event )
	{
		bspTreeDirty = true;
		super.contentNodeContentUpdated( event );
	}

	@Override
	public void contentNodePropertyChanged( @NotNull SceneUpdateEvent event )
	{
		bspTreeDirty = true;
		super.contentNodePropertyChanged( event );
	}

	@Override
	public void contentNodeRemoved( @NotNull SceneUpdateEvent event )
	{
		bspTreeDirty = true;
		super.contentNodeRemoved( event );
	}

	@Override
	public void update()
	{
		viewComponent.repaint();
	}

	@NotNull
	public BSPTree getBspTree()
	{
		BSPTree result = bspTree;

		if ( bspTreeDirty )
		{
			result.reset();
			result.addScene( getScene() );
			result.build();

			bspTreeDirty = false;
		}

		return result;
	}

	@Override
	public Projector getProjector()
	{
		Insets insets = viewComponent.getInsets( null );
		int imageWidth = viewComponent.getWidth() - insets.left - insets.right;
		int imageHeight = viewComponent.getHeight() - insets.top - insets.bottom;

		Scene scene = getScene();
		double viewUnit = scene.getUnit();

		double fieldOfView = getFieldOfView();
		double zoomFactor = getZoomFactor();
		double frontClipDistance = this.frontClipDistance;
		double backClipDistance = this.backClipDistance;

		return Projector.createInstance( getProjectionPolicy(), imageWidth, imageHeight, getResolution(), viewUnit, frontClipDistance, backClipDistance, fieldOfView, zoomFactor );
	}

	@Override
	protected void paintOverlay( @NotNull Graphics2D g2d )
	{
		super.paintOverlay( g2d );
	}

	@Override
	public ViewControlInput getControlInput()
	{
		return controlInput;
	}

	@Override
	public void setSize( int width, int height )
	{
		viewComponent.setSize( width, height );
	}

	@Override
	public BufferedImage renderImage( int width, int height )
	{
		viewComponent.setSize( width, height );
		var result = new BufferedImage( width, height, BufferedImage.TYPE_INT_ARGB );
		Graphics2D g2d = result.createGraphics();
		viewComponent.paintComponent( g2d );
		g2d.dispose();
		return result;
	}
}
