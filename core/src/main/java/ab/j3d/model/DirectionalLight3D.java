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
 * A directional light emits parallel rays of light in a certain direction.
 * Directional lights are used to model light from very distant sources, such
 * as sunlight.
 *
 * @author  G. Meinders
 * @version $Revision$ $Date$
 */
public class DirectionalLight3D
	extends Light3D
{
	/**
	 * Direction in which light is emitted.
	 */
	@Getter
	@Setter
	private Vector3D direction = Vector3D.ZERO;

	/**
	 * Constructs a new directional light with an intensity of <code>1.0</code>,
	 * pointing in the given direction.
	 *
	 * @param   direction   Direction of the light.
	 */
	public DirectionalLight3D( Vector3D direction )
	{
		setDirection( direction );
	}

	/**
	 * Constructs a new directional light with a given intensity, pointing
	 * in the given direction.
	 *
	 * @param   direction   Direction of the light.
	 * @param   intensity   Light intensity.
	 */
	public DirectionalLight3D( Vector3D direction, float intensity )
	{
		setDirection( direction );
		setIntensity( intensity );
	}

}