/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 2021 Peter S. Heijnen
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
import org.jetbrains.annotations.*;

/**
 * Tool class to help with testing {@link Bounds3D} objects.
 *
 * @author Gerrit Meinders
 */
public class Bounds3DTester
{
	/**
	 * Asserts that one bounds is equal to another bounds.
	 *
	 * @param messagePrefix Prefix to failure messages.
	 * @param expected      Expected vector value.
	 * @param actual        Actual vector value.
	 * @param delta         Delta value to limit the acceptable value range.
	 *
	 * @throws AssertionError is the assertion fails.
	 */
	public static void assertEquals( final @Nullable String messagePrefix, final @NotNull Bounds3D expected, final @NotNull Bounds3D actual, final double delta )
	{
		final String actualPrefix = messagePrefix == null ? "" : messagePrefix + " - ";
		Vector3DTester.assertEquals( actualPrefix + "Incorrect 'v1'", expected.v1, actual.v1, delta );
		Vector3DTester.assertEquals( actualPrefix + "Incorrect 'v2'", expected.v2, actual.v2, delta );
	}

	/**
	 * Not used.
	 */
	private Bounds3DTester()
	{
	}
}
