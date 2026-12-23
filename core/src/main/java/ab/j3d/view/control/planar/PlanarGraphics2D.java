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
package ab.j3d.view.control.planar;

import org.jspecify.annotations.*;
import java.awt.*;
import java.awt.font.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.awt.image.renderable.*;
import java.text.*;
import java.util.*;

import ab.j3d.*;
import ab.j3d.view.*;

/**
 * This implementation of {@link Graphics2D} is used to draw on a plane in 3D
 * space.
 *
 * @author  Peter S. Heijnen
 * @version $Revision$ $Date$
 */
public class PlanarGraphics2D
	extends Graphics2D
{
	/**
	 * Encapsulated {@link Graphics2D} that renders to image.
	 */
	final Graphics2D g2d;

	/**
	 * Transformation matrix that transforms planar coordinates to view coordinates.
	 */
	private final Matrix3D plane2view;

	/**
	 * Projector that projects view coordinates to image coordinates.
	 */
	private final Projector projector;

	/**
	 * Construct {@link PlanarGraphics2D}.
	 *
	 * @param   g2d         {@link Graphics2D} that renders to image.
	 * @param   plane2view  Transformation matrix that transforms planar coordinates to view coordinates.
	 * @param   projector   Projector that projects view coordinates to image coordinates.
	 */
	public PlanarGraphics2D( Graphics2D g2d, Matrix3D plane2view, Projector projector )
	{
		this.g2d        = g2d;
		this.plane2view = plane2view;
		this.projector  = projector;
	}

	/**
	 * This method is called when an unimplemented feature is used.
	 *
	 * @return  <code>null</code>.
	 */
	private static <T> T notImplemented()
	{
		throw new AssertionError();
	}

	/**
	 * Convert plane coordinates to image coordinates.
	 *
	 * @param   x   X coordinate on plane.
	 * @param   y   Y coordinate on plane.
	 *
	 * @return  Image coordinates.
	 */
	private double[] plane2image( double x, double y )
	{
		double[] result = new double[ 2 ];
		projector.project( result, 0, plane2view.transformX( x, y, 0.0 ), plane2view.transformY( x, y, 0.0 ), plane2view.transformZ( x, y, 0.0 ) );
		return result;
	}

	/**
	 * Convert a {@link Shape} on the plane to a {@link Shape} on the image.
	 *
	 * @param   shape   Shape on plane.
	 *
	 * @return  shape on image.
	 */
	private Shape planeShape2ImageShape( Shape shape )
	{
		Shape result;

		if ( shape instanceof Line2D )
		{
			Line2D line = (Line2D)shape;

			double[] p1 = plane2image( line.getX1(), line.getY1() );
			double[] p2 = plane2image( line.getX2(), line.getY2() );

			result = new Line2D.Double( p1[ 0 ], p1[ 1 ], p2[ 0 ], p2[ 1 ] );
		}
		else
		{
			PathIterator pathIterator = shape.getPathIterator( getTransform() );

			var imageShape = new GeneralPath( pathIterator.getWindingRule(), 10 );

			double[] coordinates = new double[ 6 ];

			while ( !pathIterator.isDone() )
			{
				switch ( pathIterator.currentSegment( coordinates ) )
				{
					case PathIterator.SEG_MOVETO :
						{
							double[] p = plane2image( coordinates[ 0 ], coordinates[ 1 ] );
							imageShape.moveTo( p[ 0 ], p[ 1 ] );
						}
						break;

					case PathIterator.SEG_LINETO :
						{
							double[] p = plane2image( coordinates[ 0 ], coordinates[ 1 ] );
							imageShape.lineTo( p[ 0 ], p[ 1 ] );
						}
						break;

					case PathIterator.SEG_QUADTO :
						{
							double[] p1 = plane2image( coordinates[ 0 ], coordinates[ 1 ] );
							double[] p2 = plane2image( coordinates[ 2 ], coordinates[ 3 ] );
							imageShape.quadTo( p1[ 0 ], p1[ 1 ], p2[ 0 ], p2[ 1 ] );
						}
						break;

					case PathIterator.SEG_CUBICTO :
						{
							double[] p1 = plane2image( coordinates[ 0 ], coordinates[ 1 ] );
							double[] p2 = plane2image( coordinates[ 2 ], coordinates[ 3 ] );
							double[] p3 = plane2image( coordinates[ 4 ], coordinates[ 5 ] );
							imageShape.curveTo( p1[ 0 ], p1[ 1 ], p2[ 0 ], p2[ 1 ], p3[ 0 ], p3[ 1 ] );
						}
						break;

					case PathIterator.SEG_CLOSE :
						{
							imageShape.closePath();
						}
						break;
				}

				pathIterator.next();
			}

			result = imageShape;
		}

		return result;
	}

	@Override
	public Graphics create()
	{
		return notImplemented();
	}

	@Override
	public void dispose()
	{
	}

	@Override
	public GraphicsConfiguration getDeviceConfiguration()
	{
		return g2d.getDeviceConfiguration();
	}

	@Override
	public Object getRenderingHint( RenderingHints.Key hintKey )
	{
		return g2d.getRenderingHint( hintKey );
	}

	@Override
	public RenderingHints getRenderingHints()
	{
		return g2d.getRenderingHints();
	}

	@Override
	public void addRenderingHints( Map<?, ?> hints )
	{
		g2d.addRenderingHints( hints );
	}

	@Override
	public void setRenderingHint( RenderingHints.Key hintKey, Object hintValue )
	{
		g2d.setRenderingHint( hintKey, hintValue );
	}

	@Override
	public void setRenderingHints( Map<?,?> hints )
	{
		g2d.setRenderingHints( hints );
	}

	@Override
	public Shape getClip()
	{
		return notImplemented();
	}

	@Override
	public void setClip( Shape clip )
	{
		notImplemented();
	}

	@Override
	public void clip( Shape s )
	{
		notImplemented();
	}

	@Override
	public Rectangle getClipBounds()
	{
		return notImplemented();
	}

	@Override
	public void setClip( int x, int y, int width, int height )
	{
		notImplemented();
	}

	@Override
	public void clipRect( int x, int y, int width, int height )
	{
		notImplemented();
	}

	@Override
	public boolean hit( Rectangle rectangle, Shape shape, boolean onStroke )
	{
		notImplemented();
		return false;
	}

	@Override
	public void copyArea( int x, int y, int width, int height, int dx, int dy )
	{
		notImplemented();
	}

	@Override
	public Color getBackground()
	{
		return g2d.getBackground();
	}

	@Override
	public void setBackground( Color color )
	{
		g2d.setBackground( color );
	}

	@Override
	public Color getColor()
	{
		return g2d.getColor();
	}

	@Override
	public void setColor( Color c )
	{
		g2d.setColor( c );
	}

	@Override
	public Composite getComposite()
	{
		return g2d.getComposite();
	}

	@Override
	public void setComposite( Composite composite )
	{
		g2d.setComposite( composite );
	}

	@Override
	public Font getFont()
	{
		return g2d.getFont();
	}

	@Override
	public void setFont( Font font )
	{
		g2d.setFont( font );
	}

	@Override
	public FontMetrics getFontMetrics( Font font )
	{
		return g2d.getFontMetrics( font );
	}

	@Override
	public FontRenderContext getFontRenderContext()
	{
		return g2d.getFontRenderContext();
	}

	@Override
	public Paint getPaint()
	{
		return g2d.getPaint();
	}

	@Override
	public void setPaint( Paint paint )
	{
		g2d.setPaint( paint );
	}

	@Override
	public Stroke getStroke()
	{
		return g2d.getStroke();
	}

	@Override
	public void setStroke( Stroke stroke )
	{
		g2d.setStroke( stroke );
	}

	@Override
	public void setPaintMode()
	{
		g2d.setPaintMode();
	}

	@Override
	public void setXORMode( Color color )
	{
		g2d.setXORMode( color );
	}

	@Override
	public @Nullable AffineTransform getTransform()
	{
		return null;
	}

	@Override
	public void setTransform( AffineTransform tx )
	{
		notImplemented();
	}

	@Override
	public void rotate( double theta )
	{
		notImplemented();
	}

	@Override
	public void rotate( double theta, double x, double y )
	{
		notImplemented();
	}

	@Override
	public void scale( double sx, double sy )
	{
		notImplemented();
	}

	@Override
	public void shear( double shx, double shy )
	{
		notImplemented();
	}

	@Override
	public void transform( AffineTransform tx )
	{
		notImplemented();
	}

	@Override
	public void translate( double tx, double ty )
	{
		notImplemented();
	}

	@Override
	public void translate( int x, int y )
	{
		notImplemented();
	}

	@Override
	public void draw( Shape s )
	{
		g2d.draw( planeShape2ImageShape( s ) );
	}

	@Override
	public void fill( Shape s )
	{
		g2d.fill( planeShape2ImageShape( s ) );
	}

	@Override
	public void drawArc( int x, int y, int width, int height, int startAngle, int arcAngle )
	{
		draw( new Arc2D.Double( (double)x, (double)y, (double)width, (double)height, (double)startAngle, (double)arcAngle, Arc2D.OPEN ) );
	}

	@Override
	public void fillArc( int x, int y, int width, int height, int startAngle, int arcAngle )
	{
		fill( new Arc2D.Double( (double)x, (double)y, (double)width, (double)height, (double)startAngle, (double)arcAngle, Arc2D.OPEN ) );
	}

	@Override
	public void drawGlyphVector( GlyphVector g, float x, float y )
	{
		notImplemented();
	}

	@Override
	public void drawImage( BufferedImage img, BufferedImageOp op, int x, int y )
	{
		notImplemented();
	}

	@Override
	public boolean drawImage( Image img, int dx1, int dy1, int dx2, int dy2, int sx1, int sy1, int sx2, int sy2, ImageObserver observer )
	{
		notImplemented();
		return false;
	}

	@Override
	public boolean drawImage( Image img, int dx1, int dy1, int dx2, int dy2, int sx1, int sy1, int sx2, int sy2, Color bgcolor, ImageObserver observer )
	{
		notImplemented();
		return false;
	}

	@Override
	public boolean drawImage( Image img, int x, int y, Color bgcolor, ImageObserver observer )
	{
		notImplemented();
		return false;
	}

	@Override
	public boolean drawImage( Image img, int x, int y, ImageObserver observer )
	{
		notImplemented();
		return false;
	}

	@Override
	public boolean drawImage( Image img, int x, int y, int width, int height, Color bgcolor, ImageObserver observer )
	{
		notImplemented();
		return false;
	}

	@Override
	public boolean drawImage( Image img, int x, int y, int width, int height, ImageObserver observer )
	{
		notImplemented();
		return false;
	}

	@Override
	public boolean drawImage( Image img, AffineTransform xform, ImageObserver obs )
	{
		notImplemented();
		return false;
	}

	@Override
	public void drawLine( int x1, int y1, int x2, int y2 )
	{
		double[] p1 = plane2image( (double)x1, (double)y1 );
		double[] p2 = plane2image( (double)x2, (double)y2 );

		g2d.drawLine( (int)p1[ 0 ], (int)p1[ 1 ], (int)p2[ 0 ], (int)p2[ 1 ] );
	}

	@Override
	public void drawOval( int x, int y, int width, int height )
	{
		draw( new Ellipse2D.Double( (double)x, (double)y, (double)width, (double)height ) );
	}

	@Override
	public void fillOval( int x, int y, int width, int height )
	{
		fill( new Ellipse2D.Double( (double)x, (double)y, (double)width, (double)height ) );
	}

	@Override
	public void drawPolygon( int[] xPoints, int[] yPoints, int nPoints )
	{
		int[] imageX = new int[ nPoints ];
		int[] imageY = new int[ nPoints ];

		for ( int i = 0 ; i < nPoints ; i++ )
		{
			double[] p = plane2image( (double)xPoints[ i ], (double)yPoints[ i ] );

			imageX[ i ] = (int)p[ 0 ];
			imageY[ i ] = (int)p[ 1 ];
		}

		g2d.drawPolygon( imageX, imageY, nPoints );
	}

	@Override
	public void fillPolygon( int[] xPoints, int[] yPoints, int nPoints )
	{
		int[] imageX = new int[ nPoints ];
		int[] imageY = new int[ nPoints ];

		for ( int i = 0 ; i < nPoints ; i++ )
		{
			double[] p = plane2image( (double)xPoints[ i ], (double)yPoints[ i ] );

			imageX[ i ] = (int)p[ 0 ];
			imageY[ i ] = (int)p[ 1 ];
		}

		g2d.fillPolygon( imageX, imageY, nPoints );
	}

	@Override
	public void drawPolyline( int[] xPoints, int[] yPoints, int nPoints )
	{
		int[] imageX = new int[ nPoints ];
		int[] imageY = new int[ nPoints ];

		for ( int i = 0 ; i < nPoints ; i++ )
		{
			double[] p = plane2image( (double)xPoints[ i ], (double)yPoints[ i ] );

			imageX[ i ] = (int)p[ 0 ];
			imageY[ i ] = (int)p[ 1 ];
		}

		g2d.drawPolyline( imageX, imageY, nPoints );
	}

	@Override
	public void drawRect( int x, int y, int width, int height )
	{
		draw( new Rectangle2D.Double( (double)x, (double)y, (double)width, (double)height ) );
	}

	@Override
	public void fillRect( int x, int y, int width, int height )
	{
		fill( new Rectangle2D.Double( (double)x, (double)y, (double)width, (double)height ) );
	}

	@Override
	public void clearRect( int x, int y, int width, int height )
	{
		notImplemented();
	}

	@Override
	public void drawRenderableImage( RenderableImage img, AffineTransform xform )
	{
		notImplemented();
	}

	@Override
	public void drawRenderedImage( RenderedImage img, AffineTransform xform )
	{
		notImplemented();
	}

	@Override
	public void drawRoundRect( int x, int y, int width, int height, int arcWidth, int arcHeight )
	{
		draw( new RoundRectangle2D.Double( (double)x, (double)y, (double)width, (double)height, (double)arcWidth, (double)arcHeight ) );
	}

	@Override
	public void fillRoundRect( int x, int y, int width, int height, int arcWidth, int arcHeight )
	{
		fill( new RoundRectangle2D.Double( (double)x, (double)y, (double)width, (double)height, (double)arcWidth, (double)arcHeight ) );
	}

	@Override
	public void drawString( AttributedCharacterIterator iterator, float x, float y )
	{
		notImplemented();
	}

	@Override
	public void drawString( AttributedCharacterIterator iterator, int x, int y )
	{
		notImplemented();
	}

	@Override
	public void drawString( String str, float x, float y )
	{
		double[] point2d = plane2image( (double)x, (double)y );
		g2d.drawString( str, (float)point2d[ 0 ], (float)point2d[ 1 ] );
	}

	@Override
	public void drawString( String str, int x, int y )
	{
		drawString( str, (float)x, (float)y );
	}
}
