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

import java.util.*;

import ab.j3d.*;
import org.jspecify.annotations.*;
import org.junit.jupiter.api.*;

/**
 * JUnit unit tool class to help with testing {@link Vector3D} objects.
 *
 * @author H.B.J. te Lintelo
 */
public class Vector3DTester
{
	/**
	 * Utility class is not supposed to be instantiated.
	 */
	private Vector3DTester()
	{
	}

	/**
	 * Asserts that one vector is equal to another vector.
	 *
	 * @param messagePrefix Prefix to failure messages.
	 * @param expected      Expected vector value.
	 * @param actual        Actual vector value.
	 * @param delta         Delta value to limit the acceptable value range.
	 *
	 * @throws AssertionError is the assertion fails.
	 */
	public static void assertEquals( @Nullable String messagePrefix, Vector3D expected, Vector3D actual, double delta )
	{
		String actualPrefix = ( messagePrefix != null ) ? messagePrefix + " - " : "";

		AssertionError errorX = null;
		try
		{
			Assertions.assertEquals( expected.x, actual.x, delta, actualPrefix + "Incorrect 'x' value." );
		}
		catch ( AssertionError e )
		{
			errorX = e;
		}

		AssertionError errorY = null;
		try
		{
			Assertions.assertEquals( expected.y, actual.y, delta, actualPrefix + "Incorrect 'y' value." );
		}
		catch ( AssertionError e )
		{
			errorY = e;
		}

		AssertionError errorZ = null;
		try
		{
			Assertions.assertEquals( expected.z, actual.z, delta, actualPrefix + "Incorrect 'z' value." );
		}
		catch ( AssertionError e )
		{
			errorZ = e;
		}

		if ( ( ( errorX != null ) && ( ( errorY != null ) || ( errorZ != null ) ) )
		                          || ( ( errorY != null ) && ( errorZ != null ) ) )
		{
			Assertions.assertEquals( expected, actual, messagePrefix );
		}
		else
		{
			if ( errorX != null )
			{
				throw errorX;
			}

			if ( errorY != null )
			{
				throw errorY;
			}

			if ( errorZ != null )
			{
				throw errorZ;
			}
		}
	}

	/**
	 * Asserts that one vector is equal to another vector.
	 *
	 * @param messagePrefix Prefix to failure messages.
	 * @param expected      Expected vector value.
	 * @param actual        Actual vector value.
	 * @param delta         Delta value to limit the acceptable value range.
	 *
	 * @throws AssertionError is the assertion fails.
	 */
	public static void assertEquals( String messagePrefix, Vector3D[] expected, Vector3D[] actual, double delta )
	{
		assertEquals( messagePrefix, Arrays.asList( expected ), Arrays.asList( actual ), delta );
	}

	/**
	 * Asserts that one vector is equal to another vector.
	 *
	 * @param messagePrefix Prefix to failure messages.
	 * @param expected      Expected vector value.
	 * @param actual        Actual vector value.
	 * @param delta         Delta value to limit the acceptable value range.
	 *
	 * @throws AssertionError is the assertion fails.
	 */
	public static void assertEquals( @Nullable String messagePrefix, @Nullable List<Vector3D> expected, List<Vector3D> actual, double delta )
	{
		String actualPrefix = ( ( messagePrefix != null ) ? messagePrefix + " - " : "" );

		if ( expected == null )
		{
			Assertions.assertNull( actual, actualPrefix + "expected" + " is 'null', '" + "actual" + "' is not" );
		}
		else
		{
			Assertions.assertNotNull( actual, actualPrefix + "actual" + " is 'null', '" + "expected" + "' is not" );
			Assertions.assertEquals( expected.size(), actual.size(), actualPrefix + '\'' + "expected" + "' should have same length as '" + "actual" + '\'' );

			for ( int i = 0; i < expected.size(); i++ )
			{
				String expectedValueName = "expected" + "[ " + i + " ]";
				String actualValueName = "actual" + "[ " + i + " ]";
				Vector3D expectedValue = expected.get( i );
				Vector3D actualValue = actual.get( i );

				assertEquals( actualPrefix + "mismatch " + expectedValueName + " == " + actualValueName, expectedValue, actualValue, delta );
			}
		}
	}
}
