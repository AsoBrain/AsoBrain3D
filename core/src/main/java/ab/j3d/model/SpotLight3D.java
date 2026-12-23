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
package ab.j3d.model;

import lombok.*;
import ab.j3d.*;

/**
 * A spot light emits light from a single point, but only in a cone pointing in
 * a certain direction. Spot lights are used to efficiently model a point light
 * source that is partly occluded by its container, without having to resort to
 * expensive techniques such as shadow mapping.
 *
 * <p>
 * The shape of the cone of light that is emitted is defined by the direction
 * of the spot and the spread angle, as shown below. In addition, the
 * concentration of the light can be specified, such that the sharpness of the
 * edge of the spot light can vary.
 * <pre>
 *    direction
 *        ^
 *        | spreadAngle
 * \      |<---->/
 *  \     |     /
 *   \    |    /
 *    \   |   /
 *     \  |  /
 *      \ | /
 *       \|/
 *        V
 *  light source
 * </pre>
 *
 *
 * @author  G. Meinders
 * @version $Revision$ $Date$
 */
public class SpotLight3D
	extends Light3D
{
	/**
	 * Direction that the spot light points in.
	 */
	@Getter
	@Setter
	private Vector3D direction = Vector3D.ZERO;

	/**
	 * The angle between the light direction and the edge of the light cone
	 * being emitted, in the range from <code>0.0</code> to <code>90.0</code>
	 * degrees.
	 */
	@Getter
	@Setter
	private float spreadAngle = 0.0f;

	/**
	 * An exponent specifying the concentration of the emitted light, in the
	 * range from <code>0.0</code> (sharp) to <code>128.0</code> (smooth).
	 */
	@Getter
	@Setter
	private float concentration = 0.0f;

	/**
	 * Constructs a new spot light with an intensity of <code>1.0</code>,
	 * pointing in the given direction, with the given spread angle. The light
	 * concentration is initially <code>0.0</code>.
	 *
	 * @param   direction       Direction that the spot light points in.
	 * @param   spreadAngle     Angle between the direction and outer edge of
	 *                          the light cone, in degrees. Must be between
	 *                          <code>0.0</code> and <code>90.0</code>.
	 */
	public SpotLight3D( Vector3D direction, float spreadAngle )
	{
		setDirection( direction );
		setSpreadAngle( spreadAngle );
	}

}
