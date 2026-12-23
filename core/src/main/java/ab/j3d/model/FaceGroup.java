/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2018 Peter S. Heijnen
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
package ab.j3d.model;

import java.util.*;

import ab.j3d.appearance.*;
import org.jetbrains.annotations.*;

/**
 * A group of faces with a common appearance.
 *
 * @author G. Meinders
 */
public class FaceGroup
{
	/**
	 * Faces in this group.
	 */
	@NotNull
	private final List<Face3D> faces;

	/**
	 * Smooth rendering flag for faces in this group. Smooth faces are used to
	 * approximate smooth/curved/rounded parts of objects. <p /> This flag is
	 * typically used to adjust the shading algorithm, e.g. by interpolating
	 * vertex normals across the surface (Phong shading).
	 */
	private boolean smooth;

	/**
	 * Appearance of faces in this group.
	 */
	@Nullable
	private Appearance appearance;

	/**
	 * Flag to indicate that faces in this group are two-sided as opposed to
	 * single-sided. This means, that the plane is 'visible' on both sides (no
	 * back-face culling is performed).
	 */
	private boolean twoSided;

	/**
	 * Construct new face group.
	 *
	 * @param appearance Material to apply to the face.
	 * @param smooth     Face is smooth/curved vs. flat.
	 * @param twoSided   Face is two-sided.
	 */
	public FaceGroup( @Nullable Appearance appearance, boolean smooth, boolean twoSided )
	{
		faces = new ArrayList<Face3D>();
		this.appearance = appearance;
		this.smooth = smooth;
		this.twoSided = twoSided;
	}

	/**
	 * Construct new face group.
	 *
	 * @param appearance Material to apply to the face.
	 * @param smooth     Face is smooth/curved vs. flat.
	 * @param twoSided   Face is two-sided.
	 * @param faces      Initial faces in group.
	 */
	public FaceGroup( @Nullable Appearance appearance, boolean smooth, boolean twoSided, @NotNull Collection<Face3D> faces )
	{
		this.faces = new ArrayList<Face3D>( faces );
		this.appearance = appearance;
		this.smooth = smooth;
		this.twoSided = twoSided;
	}

	@NotNull
	public List<Face3D> getFaces()
	{
		return Collections.unmodifiableList( faces );
	}

	/**
	 * Add a face to this group.
	 *
	 * @param face Face to add.
	 */
	public void addFace( @NotNull Face3D face )
	{
		faces.add( face );
	}

	/**
	 * Remove a face from this group.
	 *
	 * @param face Face to remove.
	 */
	public void removeFace( @NotNull Face3D face )
	{
		faces.remove( face );
	}

	public boolean isSmooth()
	{
		return smooth;
	}

	public void setSmooth( boolean smooth )
	{
		this.smooth = smooth;
	}

	@Nullable
	public Appearance getAppearance()
	{
		return appearance;
	}

	public void setAppearance( @Nullable Appearance appearance )
	{
		this.appearance = appearance;
	}

	public boolean isTwoSided()
	{
		return twoSided;
	}

	public void setTwoSided( boolean twoSided )
	{
		this.twoSided = twoSided;
	}

	@Override
	public int hashCode()
	{
		return ( ( appearance != null ) ? appearance.hashCode() * 31 : 0 ) + faces.hashCode();
	}

	@Override
	public boolean equals( Object obj )
	{
		boolean result;
		if ( obj == this )
		{
			result = true;
		}
		else if ( obj instanceof FaceGroup )
		{
			FaceGroup other = (FaceGroup)obj;
			result = smooth == other.smooth &&
			         twoSided == other.twoSided &&
			         ( ( appearance != null ) ? appearance.equals( other.appearance ) : ( other.appearance == null ) ) &&
			         faces.equals( other.faces );
		}
		else
		{
			result = false;
		}
		return result;
	}
}
