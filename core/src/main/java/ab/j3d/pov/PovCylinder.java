/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2021 Peter S. Heijnen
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
package ab.j3d.pov;

import java.io.*;

/**
 * Pov cylinder.
 * <pre>
 * cone
 * {
 *     &lt; x1 , y1 , z1 &gt; , radius1
 *     &lt; x2 , y2 , z2 &gt; , radius2
 *     [rotate]
 *     [matrix]
 *     [texture]
 * }
 * </pre>
 *
 * @author Sjoerd Bouwman
 */
public class PovCylinder
	extends PovGeometry
{
	/**
	 * Lower center of cylinder/cone.
	 */
	private PovVector p1;

	/**
	 * Upper center of cylinder/cone.
	 */
	private PovVector p2;

	/**
	 * The radius of the cylinder/cone at p1.
	 */
	private double r1;

	/**
	 * The radius of the cylinder/cone at p2.
	 */
	private double r2;

	/**
	 * Creates a cylinder with name, bounds and texture using 8 doubles.
	 *
	 * @param   name        Name of the shape.
	 * @param   x1          Bottom x-position of cylinder.
	 * @param   y1          Bottom y-position of cylinder.
	 * @param   z1          Bottom z-position of of cylinder.
	 * @param   r1          Radius of cylinder at lower cap.
	 * @param   x2          Top x-position of cylinder.
	 * @param   y2          Top y-position of cylinder.
	 * @param   z2          Top z-position of cylinder.
	 * @param   r2          Radius of cylinder at upper cap.
	 * @param   texture     Texture of the shape.
	 */
	public PovCylinder( String name , double x1 , double y1 , double z1 , double r1 , double x2 , double y2 , double z2 , double r2 , PovTexture texture )
	{
		this( name , new PovVector( x1 , y1 , z1 ) , r1 , new PovVector( x2 , y2 , z2 ) , r2 , texture );
	}

	/**
	 * Creates a cylinder with name, bounds and texture using 6 doubles.
	 *
	 * @param   name        Name of the shape.
	 * @param   x           X-position of cylinder.
	 * @param   y           Y-position of cylinder.
	 * @param   z           Z-position of cylinder.
	 * @param   h           Height of cylinder
	 * @param   r1          Radius of cylinder at lower cap.
	 * @param   r2          Radius of cylinder at upper cap.
	 * @param   texture     Texture of the shape.
	 */
	public PovCylinder( String name , double x , double y , double z , double h , double r1 , double r2 , PovTexture texture )
	{
		this( name , x , y , z , r1 , x , y , z + h , r2 , texture );
	}

	/**
	 * Creates a cylinder with name, bounds and texture using 5 doubles.
	 *
	 * @param   name        Name of the shape.
	 * @param   x           X-position of cylinder.
	 * @param   y           Y-position of cylinder.
	 * @param   z           Z-position of cylinder.
	 * @param   h           Height of cylinder
	 * @param   r           Radius of cylinder.
	 * @param   texture     Texture of the shape.
	 */
	public PovCylinder( String name , double x , double y , double z , double h , double r , PovTexture texture )
	{
		this( name , x , y , z , r , x , y , z + h , r , texture );
	}

	/**
	 * Creates a cylinder with name, bounds and texture using 2 vectors for
	 * position and height and 2 doubles for radius.
	 *
	 * @param   name        Name of the shape.
	 * @param   p1          Position of lower cap.
	 * @param   p2          Position of upper cap.
	 * @param   r1          Radius of cylinder at lower cap.
	 * @param   r2          Radius of cylinder at upper cap.
	 * @param   texture     Texture of the shape.
	 */
	public PovCylinder( String name , PovVector p1 , double r1 , PovVector p2 , double r2 , PovTexture texture )
	{
		super( name , texture );

		this.p1 = p1;
		this.r1 = r1;
		this.p2 = p2;
		this.r2 = r2;
	}

	/**
	 * Get lower center of cylinder/cone.
	 *
	 * @return  Lower center of cylinder/cone.
	 */
	public final PovVector getP1()
	{
		return p1;
	}

	/**
	 * Set lower center of cylinder/cone.
	 *
	 * @param   p1  Lower center of cylinder/cone.
	 */
	public final void setP1( PovVector p1 )
	{
		this.p1 = p1;
	}

	/**
	 * Get upper center of cylinder/cone.
	 *
	 * @return  Upper center of cylinder/cone.
	 */
	public final PovVector getP2()
	{
		return p2;
	}

	/**
	 * Set upper center of cylinder/cone.
	 *
	 * @param   p2  Upper center of cylinder/cone.
	 */
	public final void setP2( PovVector p2 )
	{
		this.p2 = p2;
	}

	/**
	 * Get radius of the cylinder/cone at p1.
	 *
	 * @return  Radius of the cylinder/cone at p1.
	 */
	public final double getR1()
	{
		return r1;
	}

	/**
	 * Set radius of the cylinder/cone at p1.
	 *
	 * @param   r1  Radius of the cylinder/cone at p1.
	 */
	public final void setR1( double r1 )
	{
		this.r1 = r1;
	}

	/**
	 * Get radius of the cylinder/cone at p2.
	 *
	 * @return  Radius of the cylinder/cone at p2.
	 */
	public final double getR2()
	{
		return r2;
	}

	/**
	 * Set radius of the cylinder/cone at p2.
	 *
	 * @param   r2  Radius of the cylinder/cone at p2.
	 */
	public final void setR2( double r2 )
	{
		this.r2 = r2;
	}

	public void write( PovWriter out )
		throws IOException
	{
		out.write( "cone" );
		String name = getName();
		if ( name != null )
		{
			out.write( " // " );
			out.write( name );
		}
		out.newLine();
		out.writeln( "{" );
		out.indentIn();

		PovVector p1 = getP1();
		p1.write( out );
		out.write( (int)',' );
		out.write( out.format( getR1() ) );
		out.newLine();

		PovVector p2 = getP2();
		p2.write( out );
		out.write( (int)',' );
		out.write( out.format( getR2() ) );
		out.newLine();

		writeModifiers( out );

		out.indentOut();
		out.writeln( "}" );
	}
}
