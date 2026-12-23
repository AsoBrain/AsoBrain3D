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

import ab.j3d.*;
import org.jetbrains.annotations.*;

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
	private boolean enabled = false;

	/**
	 * Transforms grid to world coordinates.
	 */
	@NotNull
	private Matrix3D grid2wcs = Matrix3D.IDENTITY;


	/**
	 * Minimum X coordinate of grid in cell units.
	 */
	private int minimumX = -100;

	/**
	 * Minimum Y coordinate of grid in cell units.
	 */
	private int minimumY = -100;

	/**
	 * Maximum X coordinate of grid in cell units.
	 */
	private int maximumX = 100;

	/**
	 * Maximum Y coordinate of grid in cell units.
	 */
	private int maximumY = 100;

	/**
	 * Size of each grid cell in world units.
	 */
	private int cellSize = 1;

	/**
	 * If set, highlight X/Y grid axes.
	 */
	private boolean highlightAxes = true;

	/**
	 * Interval for highlighted grid lines. Less or equal to zero if
	 * highlighting is disabled.
	 */
	private int highlightInterval = 10;

	/**
	 * Get grid enabled option.
	 *
	 * @return  <code>true</code> if grid is enabled;
	 *          <code>false</code> if grid is disabled.
	 */
	public boolean isEnabled()
	{
		return enabled;
	}

	/**
	 * Get grid enabled option.
	 *
	 * @param   enabled     Grid enabled.
	 */
	public void setEnabled( boolean enabled )
	{
		this.enabled = enabled;
	}

	/**
	 * Get transform from grid to world coordinates.
	 *
	 * @return  Transform from grid to world coordinates.
	 */
	@NotNull
	public Matrix3D getGrid2wcs()
	{
		return grid2wcs;
	}

	/**
	 * Set transform from grid to world coordinates.
	 *
	 * @param   grid2wcs    Transforms grid to world coordinates.
	 */
	public void setGrid2wcs( @NotNull Matrix3D grid2wcs )
	{
		this.grid2wcs = grid2wcs;
	}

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
	 * Get size of each grid cell in world units.
	 *
	 * @return  Size of each grid cell in world units.
	 */
	public int getCellSize()
	{
		return cellSize;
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

	/**
	 * Get X/Y grid axes highlight option.
	 *
	 * @return  <code>true</code> if X/Y grid axes are highlighted;
	 *          <code>false</code> otherwise.
	 */
	public boolean isHighlightAxes()
	{
		return highlightAxes;
	}

	/**
	 * Set X/Y grid axes highlight option.
	 *
	 * @param   highlightAxes   If set, highlight X/Y grid axes.
	 */
	public void setHighlightAxes( boolean highlightAxes )
	{
		this.highlightAxes = highlightAxes;
	}

	/**
	 * Get interval for highlighted grid lines.
	 *
	 * @return  Interval for highlighted grid lines;
	 *          <= 0 if disabled.
	 */
	public int getHighlightInterval()
	{
		return highlightInterval;
	}

	/**
	 * Set interval for highlighted grid lines.
	 *
	 * @param   highlightInterval   Interval for highlighted grid lines
	 *                              (<= 0 to disable).
	 */
	public void setHighlightInterval( int highlightInterval )
	{
		this.highlightInterval = highlightInterval;
	}

	/**
	 * Get minimum X coordinate of grid in cell units.
	 *
	 * @return  Minimum X coordinate of grid in cell units.
	 */
	public int getMinimumX()
	{
		return minimumX;
	}

	/**
	 * Set minimum X coordinate of grid in cell units.
	 *
	 * @param   minimumX    Minimum X coordinate of grid in cell units.
	 */
	public void setMinimumX( int minimumX )
	{
		this.minimumX = minimumX;
	}

	/**
	 * Get minimum Y coordinate of grid in cell units.
	 *
	 * @return  Minimum Y coordinate of grid in cell units.
	 */
	public int getMinimumY()
	{
		return minimumY;
	}

	/**
	 * Set minimum Y coordinate of grid in cell units.
	 *
	 * @param   minimumY    Minimum Y coordinate of grid in cell units.
	 */
	public void setMinimumY( int minimumY )
	{
		this.minimumY = minimumY;
	}

	/**
	 * Get maximum X coordinate of grid in cell units.
	 *
	 * @return  Maximum X coordinate of grid in cell units.
	 */
	public int getMaximumX()
	{
		return maximumX;
	}

	/**
	 * Set maximum X coordinate of grid in cell units.
	 *
	 * @param   maximumX    Maximum X coordinate of grid in cell units.
	 */
	public void setMaximumX( int maximumX )
	{
		this.maximumX = maximumX;
	}

	/**
	 * Get maximum Y coordinate of grid in cell units.
	 *
	 * @return  Maximum Y coordinate of grid in cell units.
	 */
	public int getMaximumY()
	{
		return maximumY;
	}

	/**
	 * Set maximum Y coordinate of grid in cell units.
	 *
	 * @param   maximumY    Maximum Y coordinate of grid in cell units.
	 */
	public void setMaximumY( int maximumY )
	{
		this.maximumY = maximumY;
	}
}
