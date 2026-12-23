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
package ab.j3d.awt.view.java2d;

import java.awt.*;
import java.util.*;
import javax.swing.*;

import ab.j3d.*;
import ab.j3d.appearance.*;
import ab.j3d.model.*;
import ab.j3d.view.*;
import org.jetbrains.annotations.*;

/**
 * UI component that renders the view.
 *
 * @author  G.B.M. Rupert
 * @version $Revision$ $Date$
 */
class Java2dViewComponent
	extends JComponent
{
	/**
	 * Practical minimum size of images in dialog.
	 */
	private static final int MINIMUM_IMAGE_SIZE = 150;

	/**
	 * View that is rendered.
	 */
	private final Java2dView view;

	/**
	 * Construct view component.
	 *
	 * @param   view    View that is rendered.
	 */
	Java2dViewComponent( Java2dView view )
	{
		this.view = view;
		setDoubleBuffered( true );
	}

	@Override
	public Dimension getMinimumSize()
	{
		return new Dimension( MINIMUM_IMAGE_SIZE, MINIMUM_IMAGE_SIZE );
	}

	@Override
	public Dimension getPreferredSize()
	{
		return new Dimension( MINIMUM_IMAGE_SIZE, MINIMUM_IMAGE_SIZE );
	}

	@Override
	public void paintComponent( Graphics g )
	{
		Scene scene = view.getScene();

		/* Setup initial style and apply style filters to this view. */
		var defaultStyle = new RenderStyle();
		Collection<RenderStyleFilter> styleFilters = view.getRenderStyleFilters();
		RenderStyle viewStyle = defaultStyle.applyFilters( styleFilters , view );

		Map<Node3D,RenderStyle> nodeStyles = new HashMap<Node3D, RenderStyle>( );
		scene.walk( new Node3DVisitor()
		{
			public boolean visitNode( @NotNull Node3DPath path )
			{
				Node3D node = path.getNode();

				Node3DPath parentPath = path.getParent();
				RenderStyle parentStyle = ( parentPath != null ) ? nodeStyles.get( parentPath.getNode() ) : viewStyle;

				RenderStyle nodeStyle = parentStyle.applyFilters( styleFilters, node );
				nodeStyles.put( node, nodeStyle );
				return true;
			}
		} );

		Matrix3D view2scene = view.getView2Scene();
		Vector3D viewPoint  = view2scene.getTranslation();
		Matrix3D scene2view = view.getScene2View();
		Projector projector = view.getProjector();

		Insets insets = getInsets();
		int componentWidth = getWidth();
		int imageWidth = componentWidth - insets.left - insets.right;
		int componentHeight = getHeight();
		int imageHeight = componentHeight - insets.top - insets.bottom;

		BSPTree bspTree = view.getBspTree();
		RenderedPolygon[] renderQueue = bspTree.getRenderQueue( viewPoint, projector, scene2view, viewStyle.isBackfaceCullingEnabled(), true );

		if ( isOpaque() )
		{
			g.setColor( getBackground() );
			g.fillRect( 0, 0, componentWidth, componentHeight );
		}

		Graphics2D g2d = (Graphics2D)g.create( insets.left, insets.top, imageWidth, imageHeight );

		for ( RenderedPolygon polygon : renderQueue )
		{
			RenderStyle renderStyle = nodeStyles.get( polygon.object );
			if ( renderStyle != null )
			{
				paintPolygon( g2d, polygon, renderStyle );
			}
		}

		view.paintOverlay( g2d );

		g2d.dispose();
	}

	/**
	 * Paint the specified polygon.
	 *
	 * @param   g               Graphics context to paint on.
	 * @param   polygon         Polygon to paint.
	 * @param   renderStyle     Render style to use.
	 */
	private static void paintPolygon( Graphics2D g, RenderedPolygon polygon, RenderStyle renderStyle )
	{
		Object antiAliasingValue = g.getRenderingHint( RenderingHints.KEY_ANTIALIASING );

		boolean fill = renderStyle.isMaterialEnabled() || renderStyle.isFillEnabled();

		if ( fill )
		{
			Appearance appearance = polygon.appearance;

			Color fillPaint;
			if ( renderStyle.isMaterialEnabled() && ( appearance != null ) )
			{
				Color4 diffuseColor = appearance.getDiffuseColor();
				fillPaint = new Color( diffuseColor.getRedFloat(), diffuseColor.getGreenFloat(), diffuseColor.getBlueFloat(), diffuseColor.getAlphaFloat() );
			}
			else
			{
				Color4 fillColor = renderStyle.getFillColor();
				fillPaint = ( fillColor != null ) ? new Color( fillColor.getRedFloat(), fillColor.getGreenFloat(), fillColor.getBlueFloat(), fillColor.getAlphaFloat() ) : null;
			}

			if ( fillPaint != null )
			{
				if ( ( renderStyle.isMaterialEnabled() ? renderStyle.isMaterialLightingEnabled() : renderStyle.isFillLightingEnabled() ) )
				{
					float shadeFactor = 0.5f;

					float factor = Math.min( 1.0f, ( 1.0f - shadeFactor ) + shadeFactor * Math.abs( (float)polygon.planeNormalZ ) );
					if ( factor < 1.0f )
					{
						Color color = fillPaint;
						float[] rgb = color.getRGBComponents( null );

						fillPaint = new Color( factor * rgb[ 0 ], factor * rgb[ 1 ], factor * rgb[ 2 ], rgb[ 3 ] );
					}
				}

				g.setRenderingHint( RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF );
				g.setPaint( fillPaint );
				g.fill( polygon );
			}
		}

		if ( renderStyle.isStrokeEnabled() )
		{
			Color4 outlineColor = renderStyle.getStrokeColor();
			if ( outlineColor != null )
			{
				g.setRenderingHint( RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON );
				g.setPaint( new Color( outlineColor.getRedFloat(), outlineColor.getGreenFloat(), outlineColor.getBlueFloat(), outlineColor.getAlphaFloat() ) );
				g.draw( polygon );
			}
		}

		g.setRenderingHint( RenderingHints.KEY_ANTIALIASING, antiAliasingValue );
	}
}
