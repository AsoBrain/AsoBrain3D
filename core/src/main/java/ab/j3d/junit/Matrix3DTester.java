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
package ab.j3d.junit;

import ab.j3d.*;
import org.junit.jupiter.api.*;

/**
 * JUnit unit tool class to help with testing {@link Matrix3D} objects.
 *
 * @author H.B.J. te Lintelo
 */
public class Matrix3DTester
{
	/**
	 * Constant to specify a negative direction.
	 *
	 * @see #assertRelativeDirectionX
	 * @see #assertRelativeDirectionY
	 * @see #assertRelativeDirectionZ
	 */
	public static final int LESS = -1;

	/**
	 * Test variant when testing two values with each other.
	 * (i.e. A equals B.)
	 */
	public static final int EQUAL = 0;

	/**
	 * Test variant when testing two values with each other.
	 * (i.e. A is greater than B.)
	 */
	public static final int GREATER = 1;

	/**
	 * Standard matrix usable for tests. This defines the identity matrix.
	 */
	public static final Matrix3D IDENTITY = Matrix3D.IDENTITY;

	/**
	 * Utility class is not supposed to be instantiated.
	 */
	private Matrix3DTester()
	{
	}

	/**
	 * Asserts that the 'distance' between two matrices has a specific value.
	 * <p />
	 * The distance is defined as the distance between the two positional
	 * vectors defined by the translational parts of the 3D transformation
	 * matrices. These vectors are defined in the following 3x1 sub-matrix:
	 * <pre>
	 *   [   xx   xy   xz [ xo ] ]
	 *   [   yx   yy   yz [ yo ] ]
	 *   [   zx   zy   zz [ zo ] ]
	 *   [    0    0    0    1   ]
	 * <pre>
	 *
	 * @param   messagePrefix       Prefix to failure messages.
	 * @param   matrix1             First matrix determine distance between.
	 * @param   matrix2             Second matrix determine distance between.
	 * @param   expectedDistance    Expected distance between the matrices.
	 * @param   delta               Delta value to limit the acceptable value range.
	 *
	 * @throws AssertionError is the assertion fails.
	 */
	public static void assertDistance( final String messagePrefix, final Matrix3D matrix1, final Matrix3D matrix2, final double expectedDistance, final double delta )
	{
		final double dx = matrix2.xo - matrix1.xo;
		final double dy = matrix2.yo - matrix1.yo;
		final double dz = matrix2.zo - matrix1.zo;
		final double distance = Math.sqrt( dx * dx + dy * dy + dz * dz );
		final String actualPrefix = ( messagePrefix != null ) ? messagePrefix + " - " : "";
		final String messageSuffix = "\n\nmatrix1 =\n" + matrix1.toFriendlyString()
		                             + "\n\nmatrix2 =\n" + matrix2.toFriendlyString();

		Assertions.assertEquals( expectedDistance, distance, delta, actualPrefix + "Has incorrect distance." + messageSuffix );
	}

	/**
	 * Asserts that one matrix has the specified relative position to another
	 * matrix.
	 * <p />
	 * The position of a 3D transformation matrix is defined by its
	 * translational components as defined by the following 3x1 sub-matrix:
	 * <pre>
	 *   [   xx   xy   xz [ xo ] ]
	 *   [   yx   yy   yz [ yo ] ]
	 *   [   zx   zy   zz [ zo ] ]
	 *   [    0    0    0    1   ]
	 * <pre>
	 *
	 * @param   messagePrefix   Prefix to failure messages.
	 * @param   relativeTo      Matrix relative to which the test is performed.
	 * @param   matrix          Matrix to test the position of.
	 * @param   expectedX       Expected x distance between the two matrices.
	 * @param   expectedY       Expected y distance between the two matrices.
	 * @param   expectedZ       Expected z distance between the two matrices.
	 * @param   delta           Delta value to limit the acceptable value range.
	 *
	 * @throws AssertionError is the assertion fails.
	 */
	public static void assertRelativePosition( final String messagePrefix, final Matrix3D relativeTo, final Matrix3D matrix, final double expectedX, final double expectedY, final double expectedZ, final double delta )
	{
		final Matrix3D relativeMatrix = matrix.multiply( relativeTo.inverse() );
		final String actualPrefix = ( messagePrefix != null ) ? messagePrefix + " - " : "";
		final String messageSuffix = "\n\nrelativeTo =\n" + relativeTo.toFriendlyString()
		                             + "\n\nmatrix =\n" + matrix.toFriendlyString()
		                             + "\n\nrelativeMatrix =\n" + relativeMatrix.toFriendlyString();

		Assertions.assertEquals( expectedX, relativeMatrix.xo, delta, actualPrefix + "Incorrect relative X-value." + messageSuffix );
		Assertions.assertEquals( expectedY, relativeMatrix.yo, delta, actualPrefix + "Incorrect relative Y-value." + messageSuffix );
		Assertions.assertEquals( expectedZ, relativeMatrix.zo, delta, actualPrefix + "Incorrect relative Z-value." + messageSuffix );
	}

	/**
	 * Asserts that one matrix lies at the specified relative direction along
	 * the X-axis to another matrix.
	 * <p />
	 * The required direction is specified using an integer which is less than,
	 * equal to, or greater than <code>0</code>. You may use the constants
	 * <code>LESS</code>, <code>EQUAL</code>, or <code>GREATER</code> to specify
	 * this in a more friendly matter.
	 * <p />
	 * The position of a 3D transformation matrix is defined by its
	 * translational components as defined by the following 3x1 sub-matrix:
	 * <pre>
	 *   [   xx   xy   xz [ xo ] ]
	 *   [   yx   yy   yz [ yo ] ]
	 *   [   zx   zy   zz [ zo ] ]
	 *   [    0    0    0    1   ]
	 * <pre>
	 *
	 * @param   messagePrefix   Prefix to failure messages.
	 * @param   relativeTo      Matrix relative to which the test is performed.
	 * @param   matrix          Matrix to test the direction of.
	 * @param   direction       Relative direction to test (see method comment).
	 * @param   delta           Delta value to limit the acceptable value range.
	 *
	 * @throws AssertionError is the assertion fails.
	 *
	 * @see     #LESS
	 * @see     #EQUAL
	 * @see     #GREATER
	 */
	public static void assertRelativeDirectionX( final String messagePrefix, final Matrix3D relativeTo, final Matrix3D matrix, final int direction, final double delta )
	{
		final Matrix3D relativeMatrix = matrix.multiply( relativeTo.inverse() );
		final String actualPrefix = ( messagePrefix != null ) ? messagePrefix + " - " : "";
		final String messageSuffix = "\n\nrelativeTo =\n" + relativeTo.toFriendlyString()
		                             + "\n\nmatrix =\n" + matrix.toFriendlyString()
		                             + "\n\nrelativeMatrix =\n" + relativeMatrix.toFriendlyString();

		if ( direction < 0 )
		{
			Assertions.assertTrue( relativeMatrix.xo < delta, actualPrefix + "Should have 'xo < 0', but it isn't." + messageSuffix );
		}
		else if ( direction == 0 )
		{
			Assertions.assertEquals( 0.0, relativeMatrix.xo, delta, actualPrefix + "Should have 'xo = 0', but it isn't." + messageSuffix );
		}
		else /* direction > 0 */
		{
			Assertions.assertTrue( relativeMatrix.xo > -delta, actualPrefix + "Should have 'xo > 0', but it isn't." + messageSuffix );
		}
	}

	/**
	 * Asserts that one matrix lies at the specified relative direction along
	 * the Y-axis to another matrix.
	 * <p />
	 * The required direction is specified using an integer which is less than,
	 * equal to, or greater than <code>0</code>. You may use the constants
	 * <code>LESS</code>, <code>EQUAL</code>, or <code>GREATER</code> to specify
	 * this in a more friendly matter.
	 * <p />
	 * The position of a 3D transformation matrix is defined by its
	 * translational components as defined by the following 3x1 sub-matrix:
	 * <pre>
	 *   [   xx   xy   xz [ xo ] ]
	 *   [   yx   yy   yz [ yo ] ]
	 *   [   zx   zy   zz [ zo ] ]
	 *   [    0    0    0    1   ]
	 * <pre>
	 *
	 * @param   messagePrefix   Prefix to failure messages.
	 * @param   relativeTo      Matrix relative to which the test is performed.
	 * @param   matrix          Matrix to test the direction of.
	 * @param   direction       Relative direction to test (see method comment).
	 * @param   delta           Delta value to limit the acceptable value range.
	 *
	 * @throws AssertionError is the assertion fails.
	 *
	 * @see     #LESS
	 * @see     #EQUAL
	 * @see     #GREATER
	 */
	public static void assertRelativeDirectionY( final String messagePrefix, final Matrix3D relativeTo, final Matrix3D matrix, final int direction, final double delta )
	{
		final Matrix3D relativeMatrix = matrix.multiply( relativeTo.inverse() );
		final String actualPrefix = ( messagePrefix != null ) ? messagePrefix + " - " : "";
		final String messageSuffix = "\n\nrelativeTo =\n" + relativeTo.toFriendlyString()
		                             + "\n\nmatrix =\n" + matrix.toFriendlyString()
		                             + "\n\nrelativeMatrix =\n" + relativeMatrix.toFriendlyString();

		if ( direction < 0 )
		{
			Assertions.assertTrue( relativeMatrix.yo < delta, actualPrefix + "Should have 'yo < 0', but it isn't." + messageSuffix );
		}
		else if ( direction == 0 )
		{
			Assertions.assertEquals( 0.0, relativeMatrix.yo, delta, actualPrefix + "Should have 'yo = 0', but it isn't." + messageSuffix );
		}
		else /* direction > 0 */
		{
			Assertions.assertTrue( relativeMatrix.yo > -delta, actualPrefix + "Should have 'yo > 0', but it isn't." + messageSuffix );
		}
	}

	/**
	 * Asserts that one matrix lies at the specified relative direction along
	 * the Z-axis to another matrix.
	 * <p />
	 * The required direction is specified using an integer which is less than,
	 * equal to, or greater than <code>0</code>. You may use the constants
	 * <code>LESS</code>, <code>EQUAL</code>, or <code>GREATER</code> to specify
	 * this in a more friendly matter.
	 * <p />
	 * The position of a 3D transformation matrix is defined by its
	 * translational components as defined by the following 3x1 sub-matrix:
	 * <pre>
	 *   [   xx   xy   xz [ xo ] ]
	 *   [   yx   yy   yz [ yo ] ]
	 *   [   zx   zy   zz [ zo ] ]
	 *   [    0    0    0    1   ]
	 * <pre>
	 *
	 * @param   messagePrefix   Prefix to failure messages.
	 * @param   relativeTo      Matrix relative to which the test is performed.
	 * @param   matrix          Matrix to test the direction of.
	 * @param   direction       Relative direction to test (see method comment).
	 * @param   delta           Delta value to limit the acceptable value range.
	 *
	 * @throws AssertionError is the assertion fails.
	 *
	 * @see     #LESS
	 * @see     #EQUAL
	 * @see     #GREATER
	 */
	public static void assertRelativeDirectionZ( final String messagePrefix, final Matrix3D relativeTo, final Matrix3D matrix, final int direction, final double delta )
	{
		final Matrix3D relativeMatrix = matrix.multiply( relativeTo.inverse() );
		final String actualPrefix = ( messagePrefix != null ) ? messagePrefix + " - " : "";
		final String messageSuffix = "\n\nrelativeTo =\n" + relativeTo.toFriendlyString()
		                             + "\n\nmatrix =\n" + matrix.toFriendlyString()
		                             + "\n\nrelativeMatrix =\n" + relativeMatrix.toFriendlyString();

		if ( direction < 0 )
		{
			Assertions.assertTrue( relativeMatrix.zo < delta, actualPrefix + "Should have 'zo < 0', but it isn't." + messageSuffix );
		}
		else if ( direction == 0 )
		{
			Assertions.assertEquals( 0.0, relativeMatrix.zo, delta, actualPrefix + "Should have 'zo = 0', but it isn't." + messageSuffix );
		}
		else /*   direction > 0 */
		{
			Assertions.assertTrue( relativeMatrix.zo > -delta, actualPrefix + "Should have 'zo > 0', but it isn't." + messageSuffix );
		}
	}

	/**
	 * Asserts that the orientation from one matrix is equal to the orientation
	 * from another matrix.
	 * <p />
	 * The orientation of a 3D transformation matrix is defined by the following
	 * 3x3 sub-matrix:
	 * <pre>
	 *   [  [ xx   xy   xz ] xo  ]
	 *   [  [ yx   yy   yz ] yo  ]
	 *   [  [ zx   zy   zz ] zo  ]
	 *   [     0    0    0    1  ]
	 * <pre>
	 *
	 * @param   messagePrefix   Prefix to failure messages.
	 * @param   expected        Expected matrix value.
	 * @param   actual          Actual matrix value.
	 * @param   delta           Delta value to limit the acceptable value range.
	 *
	 * @throws AssertionError is the assertion fails.
	 */
	public static void assertEqualOrientation( final String messagePrefix, final Matrix3D expected, final Matrix3D actual, final double delta )
	{
		final String actualPrefix = ( ( messagePrefix != null ) ? messagePrefix + "\n" : "" ) + "Expected:" + expected.toFriendlyString() + "\nActual: " + actual.toFriendlyString() + "\n";

		Assertions.assertEquals( expected.xx, actual.xx, delta, actualPrefix + "Incorrect 'xx' value." );
		Assertions.assertEquals( expected.xy, actual.xy, delta, actualPrefix + "Incorrect 'xy' value." );
		Assertions.assertEquals( expected.xz, actual.xz, delta, actualPrefix + "Incorrect 'xz' value." );

		Assertions.assertEquals( expected.yx, actual.yx, delta, actualPrefix + "Incorrect 'yx' value." );
		Assertions.assertEquals( expected.yy, actual.yy, delta, actualPrefix + "Incorrect 'yy' value." );
		Assertions.assertEquals( expected.yz, actual.yz, delta, actualPrefix + "Incorrect 'yz' value." );

		Assertions.assertEquals( expected.zx, actual.zx, delta, actualPrefix + "Incorrect 'zx' value." );
		Assertions.assertEquals( expected.zy, actual.zy, delta, actualPrefix + "Incorrect 'zy' value." );
		Assertions.assertEquals( expected.zz, actual.zz, delta, actualPrefix + "Incorrect 'zz' value." );
	}

	/**
	 * Asserts that the TRANSLATION from one matrix is equal to the translation
	 * from another matrix.
	 * <p />
	 * The translational components of a 3D transformation matrix are defined by
	 * the following 3x1 sub-matrix:
	 * <pre>
	 *   [   xx   xy   xz [ xo ] ]
	 *   [   yx   yy   yz [ yo ] ]
	 *   [   zx   zy   zz [ zo ] ]
	 *   [    0    0    0    1   ]
	 * <pre>
	 *
	 * @param   messagePrefix   Prefix to failure messages.
	 * @param   expected        Expected matrix value.
	 * @param   actual          Actual matrix value.
	 * @param   delta           Delta value to limit the acceptable value range.
	 *
	 * @throws AssertionError is the assertion fails.
	 */
	public static void assertEqualTranslation( final String messagePrefix, final Matrix3D expected, final Matrix3D actual, final double delta )
	{
		final String actualPrefix = ( ( messagePrefix != null ) ? messagePrefix + "\n" : "" ) + "Expected:" + expected.toFriendlyString() + "\nActual: " + actual.toFriendlyString() + "\n";

		Assertions.assertEquals( expected.xo, actual.xo, delta, actualPrefix + "Incorrect 'xo' value." );
		Assertions.assertEquals( expected.yo, actual.yo, delta, actualPrefix + "Incorrect 'yo' value." );
		Assertions.assertEquals( expected.zo, actual.zo, delta, actualPrefix + "Incorrect 'zo' value." );
	}

	/**
	 * Asserts that one matrix is equal to another matrix.
	 *
	 * @param messagePrefix Prefix to failure messages.
	 * @param expected      Expected matrix value.
	 * @param actual        Actual matrix value.
	 * @param delta         Delta value to limit the acceptable value range.
	 *
	 * @throws AssertionError is the assertion fails.
	 */
	public static void assertEquals( final String messagePrefix, final Matrix3D expected, final Matrix3D actual, final double delta )
	{
		final String actualPrefix = ( ( messagePrefix != null ) ? messagePrefix + "\n" : "" ) + "Expected:" + expected.toFriendlyString() + "\nActual: " + actual.toFriendlyString() + "\n";

		Assertions.assertEquals( expected.xx, actual.xx, delta, actualPrefix + "Incorrect 'xx' value." );
		Assertions.assertEquals( expected.xy, actual.xy, delta, actualPrefix + "Incorrect 'xy' value." );
		Assertions.assertEquals( expected.xz, actual.xz, delta, actualPrefix + "Incorrect 'xz' value." );
		Assertions.assertEquals( expected.xo, actual.xo, delta, actualPrefix + "Incorrect 'xo' value." );

		Assertions.assertEquals( expected.yx, actual.yx, delta, actualPrefix + "Incorrect 'yx' value." );
		Assertions.assertEquals( expected.yy, actual.yy, delta, actualPrefix + "Incorrect 'yy' value." );
		Assertions.assertEquals( expected.yz, actual.yz, delta, actualPrefix + "Incorrect 'yz' value." );
		Assertions.assertEquals( expected.yo, actual.yo, delta, actualPrefix + "Incorrect 'yo' value." );

		Assertions.assertEquals( expected.zx, actual.zx, delta, actualPrefix + "Incorrect 'zx' value." );
		Assertions.assertEquals( expected.zy, actual.zy, delta, actualPrefix + "Incorrect 'zy' value." );
		Assertions.assertEquals( expected.zz, actual.zz, delta, actualPrefix + "Incorrect 'zz' value." );
		Assertions.assertEquals( expected.zo, actual.zo, delta, actualPrefix + "Incorrect 'zo' value." );
	}
}
