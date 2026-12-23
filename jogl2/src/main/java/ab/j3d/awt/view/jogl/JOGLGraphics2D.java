/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2019 Peter S. Heijnen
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
import java.awt.*;
import java.awt.font.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.awt.image.renderable.*;
import java.nio.*;
import java.text.*;
import java.util.*;

import com.jogamp.opengl.*;
import com.jogamp.opengl.fixedfunc.*;
import com.jogamp.opengl.util.awt.*;

/**
 * This class tries to imitate some functions of the java2d api in OpenGL using JOGL.
 *
 * @author  Jark Reijerink
 */
public class JOGLGraphics2D
	extends Graphics2D
{
	/**
	 * Default font render context.
	 */
	private static final FontRenderContext DEFAULT_FONT_RENDER_CONTEXT = new FontRenderContext( null , false , false );

	/**
	 * Used for getting the size of the canvas.
	 */
	private @Nullable GLAutoDrawable gla;

	/**
	 * Used for displaying text using java2d and opengl, not accelerated.
	 */
	private @Nullable TextRenderer renderer = null;

	/**
	 * Current clip shape.
	 */
	private @Nullable Shape clip = null;

	/**
	 * Current transform.
	 */
	private AffineTransform transform = new AffineTransform();

	/**
	 * Current background.
	 */
	private @Nullable Color background = null;

	/**
	 * Current paint.
	 */
	private @Nullable Paint paint = null;

	/**
	 * Current stroke.
	 */
	private @Nullable Stroke stroke = null;

	/**
	 * Current composite.
	 */
	private @Nullable Composite composite = null;

	/**
	 * Current font.
	 */
	private @Nullable Font font = null;

	/**
	 * Rendering hints.
	 */
	private final RenderingHints renderingHints = new RenderingHints( Collections.<RenderingHints.Key,Object>emptyMap() );

	/**
	 * Construct new JOGL2dGraphics.
	 *
	 * @param   gla     Used to get the size of the canvas
	 */
	public JOGLGraphics2D( GLAutoDrawable gla )
	{
		this.gla  = gla;
		reset();
	}

	/**
	 * Resets the fonts and colors of the graphics context to their defaults.
	 */
	public void reset()
	{
		font = new Font( Font.SANS_SERIF , Font.PLAIN , 12 );
		paint = Color.BLACK;
		background = Color.GRAY;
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
	 * Start the ortographic projection conform the java2d grid (top left = 0,0)
	 */
	private void glBegin2D()
	{
		GL gl = gla.getGL();
		GL2 gl2 = gl.getGL2();

		DoubleBuffer vPort = DoubleBuffer.allocate( 4 );
		gl2.glGetDoublev( GL.GL_VIEWPORT, vPort );
		gl2.glMatrixMode( GLMatrixFunc.GL_PROJECTION );

		// save projection settings
		gl2.glPushMatrix();
		gl2.glLoadIdentity();

		// Set orthographic projection: left, right, bottom, top, near, far
		gl2.glOrtho( 0.0 , vPort.get( 2 ) , vPort.get( 3 ) , 0.0 , 0.0 , 1.0 );
		gl2.glMatrixMode( GLMatrixFunc.GL_MODELVIEW );

		// save model view settings
		gl2.glPushMatrix();
		gl2.glLoadIdentity();
		gl.glDisable( GL.GL_DEPTH_TEST );
		gl.glDisable( GLLightingFunc.GL_LIGHTING );
		gl.glDisable( GL.GL_CULL_FACE );

		/* Enable blending to support transparency. */
		gl.glEnable( GL.GL_BLEND );
		gl.glBlendFunc( GL.GL_SRC_ALPHA , GL.GL_ONE_MINUS_SRC_ALPHA );

		Color   color = getColor();
		float[] argb  = color.getRGBComponents( null );
		gl2.glColor4f( argb[ 0 ] , argb[ 1 ] , argb[ 2 ] , argb[ 3 ] );

		Stroke stroke = getStroke();
		if( stroke instanceof BasicStroke )
		{
			gl.glLineWidth( ((BasicStroke)stroke).getLineWidth() );
		}
	}

	/**
	 * End the ortographic projection and restore previous settings.
	 */
	private void glEnd2D()
	{
		GL gl = gla.getGL();
		GL2 gl2 = gl.getGL2();

		gl.glEnable( GL.GL_CULL_FACE );
		gl.glEnable( GL.GL_DEPTH_TEST );
		gl2.glMatrixMode( GLMatrixFunc.GL_PROJECTION );

		 // restore previous projection settings
		gl2.glPopMatrix();
		gl2.glMatrixMode( GLMatrixFunc.GL_MODELVIEW );

		// restore previous model view settings
		gl2.glPopMatrix();
		gl.glEnable( GLLightingFunc.GL_LIGHTING );
	}

	/**
	 * Normalizes the given coordinate for the purpose of
	 * {@link RenderingHints#KEY_STROKE_CONTROL}.
	 *
	 * @param   coordinate  Coordinate to be normalized.
	 *
	 * @return  Normalized coordinate, no more than 0.5 units from the original.
	 */
	private float normalize( float coordinate )
	{
		float result;
		Object strokeControl = getRenderingHint( RenderingHints.KEY_STROKE_CONTROL );
		if ( strokeControl == RenderingHints.VALUE_STROKE_PURE )
		{
			result = coordinate;
		}
		else
		{
			result = (float)(int)coordinate + 0.5f;
		}
		return result;
	}

	/**
	 * Normalizes the given coordinate for the purpose of
	 * {@link RenderingHints#KEY_STROKE_CONTROL}.
	 *
	 * @param   coordinate  Coordinate to be normalized.
	 *
	 * @return  Normalized coordinate, no more than 0.5 units from the original.
	 */
	private double normalize( double coordinate )
	{
		double result;
		Object strokeControl = getRenderingHint( RenderingHints.KEY_STROKE_CONTROL );
		if ( strokeControl == RenderingHints.VALUE_STROKE_PURE )
		{
			result = coordinate;
		}
		else
		{
			result = Math.floor( coordinate ) + 0.5;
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
		gla = null;

		TextRenderer textRenderer = renderer;
		if ( textRenderer != null )
		{
			if ( GLContext.getCurrent() != null )
			{
				textRenderer.dispose();
			}

			renderer = null;
		}
	}

	@Override
	public GraphicsConfiguration getDeviceConfiguration()
	{
		return notImplemented();
	}

	@Override
	public Object getRenderingHint( RenderingHints.Key hintKey )
	{
		return renderingHints.get( hintKey );
	}

	@Override
	public RenderingHints getRenderingHints()
	{
		return renderingHints;
	}

	@Override
	public void addRenderingHints( Map<?,?> hints )
	{
		renderingHints.putAll( hints );
	}

	@Override
	public void setRenderingHint( RenderingHints.Key hintKey , Object hintValue )
	{
		renderingHints.put( hintKey , hintValue  );
	}

	@Override
	public void setRenderingHints( Map<?,?> hints )
	{
		renderingHints.clear();
		renderingHints.putAll( hints );
	}

	@Override
	public void copyArea( int x , int y , int width , int height , int dx , int dy )
	{
		notImplemented();
	}

	@Override
	public Color getBackground()
	{
		return background;
	}

	@Override
	public void setBackground( Color color )
	{
		background = color;
	}

	@Override
	public @Nullable Color getColor()
	{
		Paint p = getPaint();
		return ( p instanceof Color ) ? (Color)p : null;
	}

	@Override
	public void setColor( Color c )
	{
		setPaint( c );
	}

	@Override
	public Paint getPaint()
	{
		return paint;
	}

	@Override
	public void setPaint( Paint paint )
	{
		this.paint = paint;
	}

	@Override
	public Stroke getStroke()
	{
		return stroke;
	}

	@Override
	public void setStroke( Stroke stroke )
	{
		this.stroke = stroke;
	}

	@Override
	public void setPaintMode()
	{
		notImplemented();
	}

	@Override
	public void setXORMode( Color color )
	{
		notImplemented();
	}

	@Override
	public Shape getClip()
	{
		return clip;
	}

	@Override
	public void setClip( Shape clip )
	{
		this.clip = clip;
	}

	@Override
	public void clip( @Nullable Shape clip )
	{
		if ( clip != null )
		{
			Shape previousClip = this.clip;
			if ( previousClip != null )
			{
				var area = new Area( previousClip );
				area.intersect( new Area( clip ) );
				setClip( area );
			}
			else
			{
				setClip( clip );
			}
		}
	}

	@Override
	public @Nullable Rectangle getClipBounds()
	{
		Shape clip = getClip();
		return ( clip == null ) ? null : clip.getBounds();
	}

	@Override
	public void clipRect( int x , int y , int width , int height )
	{
		clip( new Rectangle2D.Float( (float)x , (float)y , (float)width , (float)height ) );
	}

	@Override
	public void setClip( int x , int y , int width , int height )
	{
		setClip( new Rectangle2D.Float( (float)x , (float)y , (float)width , (float)height ) );
	}

	@Override
	public AffineTransform getTransform()
	{
		return transform;
	}

	@Override
	public void setTransform( AffineTransform transform )
	{
		this.transform = transform;
	}

	@Override
	public void translate( int x , int y )
	{
		translate( (double)x , (double)y );
	}

	@Override
	public void translate( double tx, double ty )
	{
		transform( AffineTransform.getTranslateInstance( tx , ty ) );
	}

	@Override
	public void rotate( double theta )
	{
		transform( AffineTransform.getRotateInstance( theta ) );
	}

	@Override
	public void rotate( double theta, double x, double y )
	{
		transform( AffineTransform.getRotateInstance( theta , x , y ) );
	}

	@Override
	public void scale( double sx, double sy )
	{
		transform( AffineTransform.getScaleInstance( sx , sy ) );
	}

	@Override
	public void shear( double shx , double shy )
	{
		transform( AffineTransform.getShearInstance( shx , shy ) );
	}

	@Override
	public void transform( AffineTransform tx )
	{
		var transform = new AffineTransform( getTransform() );
		transform.concatenate( tx );
		setTransform( transform );
	}

	@Override
	public void draw( Shape shape )
	{
		GL gl = gla.getGL();
		GL2 gl2 = gl.getGL2();

		glBegin2D();

		boolean started = false;
		double  startX  = 0.0;
		double  startY  = 0.0;

		double[] coordinates = new double[ 2 ];

		PathIterator pathIterator = shape.getPathIterator( getTransform() , 1.0 );
		while ( !pathIterator.isDone() )
		{
			switch ( pathIterator.currentSegment( coordinates ) )
			{
				case PathIterator.SEG_MOVETO :
					if ( started )
					{
						gl2.glEnd();
					}

					gl2.glBegin( GL.GL_LINE_STRIP );
					startX = coordinates[ 0 ];
					startY = coordinates[ 1 ];
					gl2.glVertex2d( normalize( startX ), normalize( startY ) );
					started = true;
					break;

				case PathIterator.SEG_CLOSE :
					if ( started )
					{
						gl2.glVertex2d( normalize( startX ), normalize( startY ) );
						gl2.glEnd();
						started = false;
					}
					break;

				case PathIterator.SEG_LINETO :
					if ( started )
					{
						gl2.glVertex2d( normalize( coordinates[ 0 ] ), normalize( coordinates[ 1 ] ) );
					}
					break;
			}

			pathIterator.next();
		}

		if ( started )
		{
			gl2.glEnd();
		}

		glEnd2D();
	}

	@Override
	public void fill( Shape shape )
	{
		GL gl = gla.getGL();
		GL2 gl2 = gl.getGL2();

		glBegin2D();

		if ( shape instanceof Line2D )
		{
			Line2D line = (Line2D)shape;
			gl2.glBegin( GL.GL_LINES );
			gl2.glVertex2d( line.getX1(), line.getY1() );
			gl2.glVertex2d( line.getX2(), line.getY2() );
			gl2.glEnd();
		}
		else if ( shape instanceof Rectangle2D )
		{
			Rectangle2D rectangle = (Rectangle2D)shape;
			glBegin2D();
			gl2.glBegin( GL2.GL_QUADS );
			gl2.glVertex2d( rectangle.getMinX(), rectangle.getMinY() );
			gl2.glVertex2d( rectangle.getMaxX(), rectangle.getMinY() );
			gl2.glVertex2d( rectangle.getMaxX(), rectangle.getMaxY() );
			gl2.glVertex2d( rectangle.getMinX(), rectangle.getMaxY() );
			gl2.glEnd();
			glEnd2D();
		}
		else
		{
			// TODO: Support concave shapes, i.e. use tesselator.

			boolean started = false;
			double  startX  = 0.0;
			double  startY  = 0.0;

			double[] coordinates = new double[ 2 ];

			PathIterator pathIterator = shape.getPathIterator( getTransform() , 1.0 );
			while ( !pathIterator.isDone() )
			{
				switch ( pathIterator.currentSegment( coordinates ) )
				{
					case PathIterator.SEG_MOVETO :
						if ( started )
						{
							gl2.glEnd();
						}

						gl2.glBegin( GL2.GL_POLYGON );
						startX = coordinates[ 0 ];
						startY = coordinates[ 1 ];
						gl2.glVertex2d( startX , startY );
						started = true;
						break;

					case PathIterator.SEG_CLOSE :
						if ( started )
						{
							gl2.glVertex2d( startX , startY );
							gl2.glEnd();
							started = false;
						}
						break;

					case PathIterator.SEG_LINETO :
						if ( started )
						{
							gl2.glVertex2d( coordinates[ 0 ] , coordinates[ 1 ] );
						}
						break;
				}

				pathIterator.next();
			}

			if ( started )
			{
				gl2.glEnd();
			}
		}

		glEnd2D();
	}

	@Override
	public Composite getComposite()
	{
		return composite;
	}

	@Override
	public void setComposite( Composite composite )
	{
		this.composite = composite;
	}

	@Override
	public Font getFont()
	{
		return font;
	}

	@Override
	public void setFont( Font font )
	{
		this.font = font;
	}

	@Override
	public FontMetrics getFontMetrics( Font font )
	{
		TextRenderer textRenderer = getTextRenderer();
		LineMetrics lineMetrics = font.getLineMetrics( "", textRenderer.getFontRenderContext() );

		return new FontMetrics( font )
		{
			@Override
			public int getAscent()
			{
				return (int)lineMetrics.getAscent();
			}

			@Override
			public int getDescent()
			{
				return (int)lineMetrics.getDescent();
			}

			@Override
			public int getLeading()
			{
				return (int)lineMetrics.getLeading();
			}

			@Override
			public int getMaxAdvance()
			{
				return -1;
			}

			@Override
			public int charWidth( char ch )
			{
				Rectangle2D bounds = font.getStringBounds( new char[] { ch }, 0, 0, renderer.getFontRenderContext() );
				return (int)bounds.getWidth();
			}

			@Override
			public int charsWidth( char[] data, int off, int len )
			{
				Rectangle2D bounds = font.getStringBounds( data, off, off + len, renderer.getFontRenderContext() );
				return (int)bounds.getWidth();
			}
		};
	}

	@Override
	public FontRenderContext getFontRenderContext()
	{
		return DEFAULT_FONT_RENDER_CONTEXT;
	}

	@Override
	public void drawArc( int x , int y , int width , int height , int startAngle , int arcAngle )
	{
		draw( new Arc2D.Float( (float)x , (float)y , (float)width , (float)height , (float)startAngle , (float)arcAngle , Arc2D.OPEN ) );
	}

	@Override
	public void fillArc( int x , int y , int width , int height , int startAngle , int arcAngle )
	{
		fill( new Arc2D.Float( (float)x , (float)y , (float)width , (float)height , (float)startAngle , (float)arcAngle , Arc2D.OPEN ) );
	}

	@Override
	public void drawGlyphVector( GlyphVector glyphVector , float x , float y )
	{
		fill( glyphVector.getOutline( x , y ) );
	}

	@Override
	public void drawImage( BufferedImage image , BufferedImageOp op , int x , int y )
	{
		BufferedImage result = op.createCompatibleDestImage( image , image.getColorModel() );
		result = op.filter( image , result );
		drawImage( result , x , y , null );
	}

	@Override
	public boolean drawImage( Image image , int x , int y , @Nullable ImageObserver observer )
	{
		return drawImage( image , x , y , null , observer );
	}

	@Override
	public boolean drawImage( Image image , int x , int y , int width , int height , ImageObserver observer )
	{
		return drawImage( image , x , y , width , height , null , observer );
	}

	@Override
	public boolean drawImage( Image image , int x , int y , @Nullable Color bgcolor , ImageObserver observer )
	{
		return drawImage( image , x , y , image.getWidth( observer ) , image.getHeight( observer ) , bgcolor , observer );
	}

	@Override
	public boolean drawImage( Image image , int x , int y , int width , int height , @Nullable Color bgcolor , ImageObserver observer )
	{
		boolean result;
		if ( ( width > 0 ) && ( height > 0 ) )
		{
			Paint oldPaint = getPaint();
			setPaint( bgcolor );
			fillRect( x, y, x + width - 1 - x + 1, y + height - 1 - y + 1 );
			setPaint( oldPaint );

			AffineTransform transform = AffineTransform.getTranslateInstance( (double)x , (double)y );
			transform.scale( (double)width / (double)image.getWidth( observer ) , (double)height / (double)image.getHeight( observer ) );
			result = drawImage( image, transform , observer );
		}
		else
		{
			result = true;
		}

		return result;
	}

	@Override
	public boolean drawImage( Image image , int dx1 , int dy1 , int dx2 , int dy2 , int sx1 , int sy1 , int sx2 , int sy2 , ImageObserver observer )
	{
		return drawImage( image , dx1 , dy1 , dx2 , dy2 , sx1 , sy1 , sx2 , sy2 , null , observer );
	}

	@Override
	public boolean drawImage( Image image , int dx1 , int dy1 , int dx2 , int dy2 , int sx1 , int sy1 , int sx2 , int sy2 , @Nullable Color bgcolor , ImageObserver observer )
	{
		boolean result;

		if ( ( dx2 >= dx1 ) && ( dy2 >= dy1 ) && ( sx2 >= sx1 ) && ( sy2 >= sy1 ) )
		{
			Paint oldPaint = getPaint();
			setPaint( bgcolor );
			fillRect( dx1, dy1, dx2 - dx1 + 1, dy2 - dy1 + 1 );
			setPaint( oldPaint );

			double dwidth  = (double)( dx2 - dx1 + 1 );
			double dheight = (double)( dy2 - dy1 + 1 );
			double swidth  = (double)( sx2 - sx1 + 1 );
			double sheight = (double)( sy2 - sy1 + 1 );

			double scalex = dwidth / swidth;
			double scaley = dheight / sheight;
			double transx = (double)dx1 - (double)sx1 * scalex;
			double transy = (double)dy1 - (double)sy1 * scaley;

			AffineTransform transform = AffineTransform.getTranslateInstance( transx , transy );
			transform.scale( scalex , scaley );
			result = drawImage( image , transform , observer );
		}
		else
		{
			result = true;
		}

		return result;
	}

	@Override
	public boolean drawImage( Image img , AffineTransform xform , ImageObserver obs )
	{
		notImplemented();
		return false;
	}

	@Override
	public void drawLine( int x1 , int y1 , int x2 , int y2 )
	{
		GL gl = gla.getGL();
		GL2 gl2 = gl.getGL2();
		glBegin2D();
		gl2.glBegin( GL.GL_LINES );
		gl2.glVertex2f( normalize( (float)x1 ), normalize( (float)y1 ) );
		gl2.glVertex2f( normalize( (float)x2 ), normalize( (float)y2 ) );
		gl2.glEnd();
		glEnd2D();
	}

	@Override
	public void drawOval( int x, int y, int width, int height )
	{
		draw( new Ellipse2D.Float( (float)x , (float)y , (float)width , (float)height ) );
	}

	@Override
	public void fillOval( int x , int y , int width , int height )
	{
		fill( new Ellipse2D.Float( (float)x , (float)y , (float)width , (float)height ) );
	}

	@Override
	public void drawPolyline( int[] xPoints , int[] yPoints , int nPoints )
	{
		GL gl = gla.getGL();
		GL2 gl2 = gl.getGL2();

		glBegin2D();
		gl2.glBegin( GL.GL_LINE_STRIP );

		for ( int i = 0; i < nPoints; i++ )
		{
			gl2.glVertex2f( normalize( (float)xPoints[ i ] ), normalize( (float)yPoints[ i ] ) );
		}

		gl2.glEnd();
		glEnd2D();
	}

	@Override
	public void drawPolygon( int[] xPoints , int[] yPoints , int nPoints )
	{
		GL gl = gla.getGL();
		GL2 gl2 = gl.getGL2();

		glBegin2D();
		gl2.glBegin( GL.GL_LINE_LOOP );

		for ( int i = 0; i < nPoints; i++ )
		{
			gl2.glVertex2f( normalize( (float)xPoints[ i ] ), normalize( (float)yPoints[ i ] ) );
		}

		gl2.glEnd();
		glEnd2D();
	}

	@Override
	public void fillPolygon( int[] xPoints , int[] yPoints , int nPoints )
	{
		GL gl = gla.getGL();
		GL2 gl2 = gl.getGL2();

		glBegin2D();
		gl2.glBegin( GL2.GL_POLYGON );

		for ( int i = 0 ; i < nPoints ; i++ )
		{
			gl2.glVertex2i( xPoints[ i ], yPoints[ i ] );
		}

		gl2.glEnd();
		glEnd2D();
	}

	@Override
	public void drawRect( int x , int y , int width , int height )
	{
		GL gl = gla.getGL();
		GL2 gl2 = gl.getGL2();

		glBegin2D();
		gl2.glBegin( GL.GL_LINE_LOOP );
		gl2.glVertex2f( normalize( (float)( x         ) ), normalize( (float)( y          ) ) );
		gl2.glVertex2f( normalize( (float)( x + width ) ), normalize( (float)( y          ) ) );
		gl2.glVertex2f( normalize( (float)( x + width ) ), normalize( (float)( y + height ) ) );
		gl2.glVertex2f( normalize( (float)( x         ) ), normalize( (float)( y + height ) ) );
		gl2.glEnd();
		glEnd2D();
	}

	@Override
	public void fillRect( int x , int y , int width , int height )
	{
		GL gl = gla.getGL();
		GL2 gl2 = gl.getGL2();

		glBegin2D();
		gl2.glBegin( GL2.GL_QUADS );
		gl2.glVertex2i( x         , y          );
		gl2.glVertex2i( x + width , y          );
		gl2.glVertex2i( x + width , y + height );
		gl2.glVertex2i( x         , y + height );
		gl2.glEnd();
		glEnd2D();
	}

	@Override
	public void clearRect( int x , int y , int width , int height )
	{
		Paint oldPaint = getPaint();
		setPaint( getBackground() );
		fillRect( x , y , width , height );
		setPaint( oldPaint );
	}

	@Override
	public void drawRenderableImage( RenderableImage image , AffineTransform transform )
	{
		drawRenderedImage( image.createDefaultRendering() , transform );
	}

	@Override
	public void drawRenderedImage( RenderedImage img , AffineTransform xform )
	{
		notImplemented();
	}

	@Override
	public void drawRoundRect( int x , int y , int width , int height , int arcWidth , int arcHeight )
	{
		draw( new RoundRectangle2D.Float( (float)x , (float)y , (float)width , (float)height , (float)arcWidth , (float)arcHeight ) );
	}

	@Override
	public void fillRoundRect( int x , int y , int width , int height , int arcWidth , int arcHeight )
	{
		fill( new RoundRectangle2D.Float( (float)x , (float)y , (float)width , (float)height , (float)arcWidth , (float)arcHeight ) );
	}

	@Override
	public void drawString( String str , int x , int y )
	{
		GLAutoDrawable gla = this.gla;

		//create renderer if renderer has not been created already.
		TextRenderer renderer = getTextRenderer();

		renderer.setColor( getColor() );
		renderer.beginRendering( gla.getSurfaceWidth() , gla.getSurfaceHeight() );
		// Draw text
		renderer.draw( str , x , gla.getSurfaceHeight() - y );
		// Clean up rendering
		renderer.endRendering();
	}

	/**
	 * Returns a text renderer for the current font.
	 *
	 * @return  Text renderer.
	 */
	private TextRenderer getTextRenderer()
	{
		TextRenderer renderer = this.renderer;
		Font font = getFont();
		if ( ( renderer == null ) || !font.equals( renderer.getFont() ) )
		{
			if ( renderer != null )
			{
				renderer.dispose();
			}
			renderer = new TextRenderer( getFont() );
			this.renderer = renderer;
		}
		return renderer;
	}

	@Override
	public void drawString( String str , float x , float y )
	{
		drawString( str , (int) x , (int) y );
	}

	@Override
	public void drawString( AttributedCharacterIterator iterator , int x , int y )
	{
		drawString( iterator , (float)x , (float)y );
	}

	@Override
	public void drawString( AttributedCharacterIterator iterator , float x , float y )
	{
		var sb = new StringBuilder();

		for ( char c = iterator.first() ; c != AttributedCharacterIterator.DONE ; c = iterator.next() )
		{
			sb.append( c );
		}

		drawString( sb.toString() , x , y );
	}

	@Override
	public boolean hit( Rectangle rectangle , Shape shape , boolean onStroke )
	{
		Shape testedShape = shape;

		if ( onStroke )
		{
			Stroke stroke = getStroke();
			testedShape = stroke.createStrokedShape( testedShape );
		}

		AffineTransform transform = getTransform();
		testedShape = transform.createTransformedShape( testedShape );

		var area = new Area( testedShape );

		Shape clip = getClip();
		if ( clip != null )
		{
			area.intersect( new Area( clip ) );
		}

		return area.intersects( (double)rectangle.x , (double)rectangle.y , (double)rectangle.width , (double)rectangle.height );
	}
}
