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
package ab.j3d.pov;

import java.io.*;

import ab.j3d.*;


/**
 * Pov Box, 8 points / 12 faces.
 * <pre>
 * box // name
 * {
 *     &lt; x1 , y1 , z1 &gt;
 *     &lt; x2 , y2 , z2 &gt;
 *     [rotate]
 *     [matrix]
 *     [texture]
 * }
 * </pre>
 *
 * @author  Sjoerd Bouwman
 * @version $Revision$ ($Date$, $Author$)
 */
public class PovBox
	extends PovGeometry
{
	public static final boolean COMPACT = true;

	/**
	 * Lower left front corner of box.
	 */
	private PovVector p1;

	/**
	 * Upper right back corner of box.
	 */
	private PovVector p2;

	/**
	 * Creates a box with name, bounds and texture using 6 floats.
	 *
	 * @param   name        Name of the shape.
	 * @param   v1          Lower-left-front corner of box.
	 * @param   v2          Upper-right-back corner of box.
	 * @param   texture     Texture of the shape.
	 */
	public PovBox( String name , Vector3D v1 , Vector3D v2 , PovTexture texture )
	{
		this( name , new PovVector( v1 ) , new PovVector( v2 ) , texture );
	}

	/**
	 * Creates a box with name, bounds and texture
	 * using 2 vectors.
	 *
	 * @param   name        Name of the shape.
	 * @param   p1          Lower-left-front corner of box.
	 * @param   p2          Upper-right-back corner of box.
	 * @param   texture     Texture of the shape.
	 */
	public PovBox( String name , PovVector p1 , PovVector p2 , PovTexture texture )
	{
		super( name , texture );

		this.p1 = p1;
		this.p2 = p2;
	}

	/**
	 * Get lower-left-front corner of box.
	 *
	 * @return  Lower-left-front corner of box.
	 */
	public PovVector getP1()
	{
		return p1;
	}

	/**
	 * Set lower-left-front corner of box.
	 *
	 * @param   p1  Lower-left-front corner of box.
	 */
	public void setP1( PovVector p1 )
	{
		this.p1 = p1;
	}

	/**
	 * Get upper-right-back corner of box.
	 *
	 * @return  Upper-right-back corner of box.
	 */
	public PovVector getP2()
	{
		return p2;
	}

	/**
	 * Set upper-right-back corner of box.
	 *
	 * @param   p2  Upper-right-back corner of box.
	 */
	public void setP2( PovVector p2 )
	{
		this.p2 = p2;
	}

	public void write( PovWriter out )
		throws IOException
	{
		PovVector p1 = getP1();
		PovVector p2 = getP2();

		if ( COMPACT && !isTransformed() )
		{
			out.write( "box { " );
			p1.write( out );
			out.write( ", " );
			p2.write( out );

			PovTexture texture = getTexture();
			if ( texture != null )
			{
				out.write( (int)' ' );
				texture.write( out );
			}

			out.write( " }" );

			String name = getName();
			if ( name != null )
			{
				out.write( " // " );
				out.write( name );
			}

			out.newLine();
		}
		else
		{
			out.write( "box" );
			String name = getName();
			if ( name != null )
			{
				out.write( " // " );
				out.write( name );
			}
			out.newLine();
			out.writeln( "{" );
			out.indentIn();

			p1.write( out );
			out.write( (int)',' );
			out.newLine();

			p2.write( out );
			out.newLine();

			writeModifiers( out );

			out.indentOut();
			out.write( (int)'}' );
			out.newLine();
		}
	}
}
