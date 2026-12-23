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
package ab.j3d;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test for the {@link SphericalBounds} class.
 *
 * @author  G. Meinders
 * @version $Revision$ $Date$
 */
class TestSphericalBounds
{
	/**
	 * Unit test for {@link SphericalBounds#contains(double, double)}.
	 */
	@Test
	void testContainsAngles()
	{
		{
			// Bounds containing only the upward direction. Note that the azimuth should be ignored.
			final SphericalBounds bounds = new SphericalBounds( 0.0, 0.0, 0.0, 0.0 );
			assertTrue( bounds.contains( 0.0, 0.0 ), "Bounds should contain direction." );
			assertTrue( bounds.contains( 0.0, 2.0 * Math.PI ), "Bounds should contain direction." );
			assertTrue( bounds.contains( Math.PI, 0.0 ), "Bounds should contain direction." );
			assertTrue( bounds.contains( 2.0 * Math.PI, 2.0 * Math.PI ), "Bounds should contain direction." );
			assertTrue( bounds.contains( 0.0, -2.0 * Math.PI ), "Bounds should contain direction." );
			assertTrue( bounds.contains( -Math.PI, 0.0 ), "Bounds should contain direction." );
			assertTrue( bounds.contains( -2.0 * Math.PI, -2.0 * Math.PI ), "Bounds should contain direction." );
		}
		{
			// Bounds containing only the downward direction. Note that the azimuth should be ignored.
			final SphericalBounds bounds = new SphericalBounds( Math.PI, Math.PI, Math.PI, Math.PI );
			assertTrue( bounds.contains( Math.PI, Math.PI ), "Bounds should contain direction." );
			assertTrue( bounds.contains( Math.PI, 3.0 * Math.PI ), "Bounds should contain direction." );
			assertTrue( bounds.contains( 2.0 * Math.PI, Math.PI ), "Bounds should contain direction." );
			assertTrue( bounds.contains( 3.0 * Math.PI, 3.0 * Math.PI ), "Bounds should contain direction." );
			assertTrue( bounds.contains( 0.0, -Math.PI ), "Bounds should contain direction." );
			assertTrue( bounds.contains( -Math.PI,  Math.PI ), "Bounds should contain direction." );
			assertTrue( bounds.contains(  Math.PI, -Math.PI ), "Bounds should contain direction." );
		}
		{
			// Bounds containing all angles in the XY-plane.
			final SphericalBounds bounds = new SphericalBounds( -Math.PI, Math.PI, 0.5 * Math.PI, 0.5 * Math.PI );
			for ( double azimuth = -360.0 ; azimuth <= 360.0 ; azimuth += 10.0 )
			{
				final double azimuthRad = Math.toRadians( azimuth );
				assertTrue( bounds.contains( azimuthRad,  Math.PI * 0.5 ), "Bounds should contain direction. (azimuth = " + azimuth + ")" );
				assertTrue( bounds.contains( azimuthRad, -Math.PI * 0.5 ), "Bounds should contain direction. (azimuth = " + azimuth + ")" );
				assertTrue( bounds.contains( azimuthRad,  Math.PI * 1.5 ), "Bounds should contain direction. (azimuth = " + azimuth + ")" );
				assertTrue( bounds.contains( azimuthRad, -Math.PI * 1.5 ), "Bounds should contain direction. (azimuth = " + azimuth + ")" );
			}
		}
		{
			// Bounds consisting of a half-circle on the XZ plane on the side of the positive X-axis.
			final SphericalBounds bounds = new SphericalBounds( 0.0, 0.0, 0.0, Math.PI );
			for ( double zenith = 0.0 ; zenith <= 180.0 ; zenith += 10.0 )
			{
				final double zenithRad = Math.toRadians( zenith );

				assertTrue( bounds.contains( 0.0, zenithRad ), "Bounds should contain direction. (zenith = " + zenith + ")" );
				assertTrue( bounds.contains( 2.0 * Math.PI, zenithRad ), "Bounds should contain direction. (zenith = " + zenith + ")" );
				assertTrue( bounds.contains(  Math.PI, -zenithRad ), "Bounds should contain direction. (zenith = " + zenith + ")" );
				assertTrue( bounds.contains( -Math.PI, -zenithRad ), "Bounds should contain direction. (zenith = " + zenith + ")" );

				if ( ( zenith != 0.0 ) && ( zenith != 180.0 ) )
				{
					assertFalse( bounds.contains( 0.0, -zenithRad ), "Bounds should not contain direction. (zenith = " + zenith + ")" );
					assertFalse( bounds.contains( 2.0 * Math.PI, -zenithRad ), "Bounds should not contain direction. (zenith = " + zenith + ")" );
					assertFalse( bounds.contains(  Math.PI, zenithRad ), "Bounds should not contain direction. (zenith = " + zenith + ")" );
					assertFalse( bounds.contains( -Math.PI, zenithRad ), "Bounds should not contain direction. (zenith = " + zenith + ")" );
				}
			}
		}
	}

	/**
	 * Unit test for {@link SphericalBounds#contains(SphericalBounds, boolean)}.
	 */
	@Test
	void testContainsBounds()
	{
		final SphericalBounds bounds = new SphericalBounds( 1.5, 2.5, 1.0, 2.0 );
		/* Exact match.              */ assertTrue ( bounds.contains( new SphericalBounds( 1.5, 2.5, 1.0, 2.0 ), false ), "Should be inside bounds." );
		/* Smaller azimuth range.    */ assertTrue ( bounds.contains( new SphericalBounds( 2.0, 2.0, 1.0, 2.0 ), false ), "Should be inside bounds." );
		/* Smaller zenith range.     */ assertTrue ( bounds.contains( new SphericalBounds( 1.5, 2.5, 1.5, 1.5 ), false ), "Should be inside bounds." );
		/* Point inside bounds.      */ assertTrue ( bounds.contains( new SphericalBounds( 2.0, 2.0, 1.5, 1.5 ), false ), "Should be inside bounds." );
		/* Azimuth before minimum.   */ assertFalse( bounds.contains( new SphericalBounds( 0.5, 2.5, 1.0, 2.0 ), false ), "Should not be inside bounds." );
		/* Azimuth after maximum.    */ assertFalse( bounds.contains( new SphericalBounds( 1.5, 3.0, 1.0, 2.0 ), false ), "Should not be inside bounds." );
		/* Zenith before minimum.    */ assertFalse( bounds.contains( new SphericalBounds( 1.5, 2.5, 0.0, 2.0 ), false ), "Should not be inside bounds." );
		/* Zenith after maximum.     */ assertFalse( bounds.contains( new SphericalBounds( 1.5, 2.5, 1.0, 3.0 ), false ), "Should not be inside bounds." );
		/* Inverted minimum/maximum. */ assertFalse( bounds.contains( new SphericalBounds( 2.5, 1.5, 1.0, 2.0 ), false ), "Should not be inside bounds." );
	}

	/**
	 * Unit test for {@link SphericalBounds#fromRange(double, double, double, double, double)}.
	 */
	@Test
	void testFromRangeWithDelta()
	{
		final double delta   = Math.toRadians( 0.001 );
		final double epsilon = 0.001 * delta;

		{
			// range from 90 to 270 degrees on the XY plane.
			final SphericalBounds bounds = SphericalBounds.fromRange( 0.5 * Math.PI, Math.PI, 0.5 * Math.PI, 0.0, delta );
			assertEquals( 0.5 * Math.PI - delta, bounds.getMinimumAzimuth(), epsilon, "Unexpected minimum azimuth." );
			assertEquals( -0.5 * Math.PI + delta, bounds.getMaximumAzimuth(), epsilon, "Unexpected maximum azimuth." );
			assertEquals( 0.5 * Math.PI - delta, bounds.getMinimumZenith(), epsilon, "Unexpected minimum zenith." );
			assertEquals( 0.5 * Math.PI + delta, bounds.getMaximumZenith(), epsilon, "Unexpected maximum zenith." );
		}
	}

	/**
	 * Unit test for {@link SphericalBounds#add(double, double)}.
	 */
	@Test
	void testAdd()
	{
		SphericalBounds bounds = new SphericalBounds();

		bounds = bounds.add( 1.0, 0.5 );
		assertEquals( new SphericalBounds( 1.0, 0.5 ), bounds, "Unexpected bounds." );
		bounds = bounds.add( 1.0, 0.1 );
		assertEquals( new SphericalBounds( 1.0, 1.0, 0.1, 0.5 ), bounds, "Unexpected bounds." );
		bounds = bounds.add( 1.0, 3.0 );
		assertEquals( new SphericalBounds( 1.0, 1.0, 0.1, 3.0 ), bounds, "Unexpected bounds." );

		bounds = bounds.add( 0.1, 1.0 );
		assertEquals( new SphericalBounds( 0.1, 1.0, 0.1, 3.0 ), bounds, "Unexpected bounds." );
		bounds = bounds.add( 1.9, 1.0 );
		assertEquals( new SphericalBounds( 0.1, 1.9, 0.1, 3.0 ), bounds, "Unexpected bounds." );
		bounds = bounds.add( -3.0, 1.0 ); // Note that -3.0 is closer to 1.9 than to 0.1 (modulo 2pi).
		assertEquals( new SphericalBounds( 0.1, -3.0, 0.1, 3.0 ), bounds, "Unexpected bounds." );
	}
}
