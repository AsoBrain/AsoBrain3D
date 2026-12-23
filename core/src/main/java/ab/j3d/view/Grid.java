/*
 * $Id$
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
package ab.j3d.view;

import lombok.*;
import ab.j3d.*;

/**
 * Specifies the properties of a grid for use in a 3D view.
 *
 * @author G. Meinders
 * @version $Revision$ $Date$
 */
public class Grid
{
	/**
	 * Grid enabled/disabled flag.
	 */
	@Getter
	@Setter
	private boolean enabled = false;

	/**
	 * Transforms grid to world coordinates.
	 */
	@Getter
	@Setter
	private Matrix3D grid2wcs = Matrix3D.IDENTITY;


	/**
	 * Minimum X coordinate of grid in cell units.
	 */
	@Getter
	@Setter
	private int minimumX = -100;

	/**
	 * Minimum Y coordinate of grid in cell units.
	 */
	@Getter
	@Setter
	private int minimumY = -100;

	/**
	 * Maximum X coordinate of grid in cell units.
	 */
	@Getter
	@Setter
	private int maximumX = 100;

	/**
	 * Maximum Y coordinate of grid in cell units.
	 */
	@Getter
	@Setter
	private int maximumY = 100;

	/**
	 * Size of each grid cell in world units.
	 */
	@Getter
	private int cellSize = 1;

	/**
	 * If set, highlight X/Y grid axes.
	 */
	@Getter
	@Setter
	private boolean highlightAxes = true;

	/**
	 * Interval for highlighted grid lines. Less or equal to zero if
	 * highlighting is disabled.
	 */
	@Getter
	@Setter
	private int highlightInterval = 10;

	/**
	 * Set bounds of grid in cell units.
	 *
	 * @param   minimumX    Minimum X coordinate of grid in cell units.
	 * @param   minimumY    Minimum Y coordinate of grid in cell units.
	 * @param   maximumX    Maximum X coordinate of grid in cell units.
	 * @param   maximumY    Maximum Y coordinate of grid in cell units.
	 *
	 * @throws  IllegalArgumentException if the width or height of the given
	 *          bounds is negative or zero.
	 */
	public void setBounds( int minimumX, int minimumY, int maximumX, int maximumY )
	{
		this.minimumX = minimumX;
		this.minimumY = minimumY;
		this.maximumX = maximumX;
		this.maximumY = maximumY;
	}

	/**
	 * Size of each grid cell in world units.
	 *
	 * @param   cellSize    Size of each grid cell in world units.
	 *
	 * @throws  IllegalArgumentException if the specified cell size is negative
	 *          or zero.
	 */
	public void setCellSize( int cellSize )
	{
		if ( cellSize <= 0 )
		{
			throw new IllegalArgumentException( "cellSize: " + cellSize );
		}

		this.cellSize = cellSize;
	}

}
