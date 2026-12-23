/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2020 Peter S. Heijnen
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
package ab.j3d.appearance;

import lombok.*;
import java.util.*;

import ab.j3d.*;
import org.jspecify.annotations.*;

/**
 * Basic implementation of {@link Appearance} interface. This simply provides a
 * mutable version for each property defined by the {@link Appearance}
 * interface.
 *
 * @author  Peter S. Heijnen
 */
public class BasicAppearance
	implements Appearance
{
	/**
	 * Custom properties of the appearance.
	 */
	private final Map<String, Object> properties = new HashMap<>();

	@Setter
	private @Nullable String name;

	/**
	 * Red component of ambient reflection color.
	 */
	@Getter
	@Setter
	private Color4 ambientColor = Color4.BLACK;

	/**
	 * Red component of diffuse reflection color.
	 */
	@Getter
	@Setter
	private Color4 diffuseColor = Color4.BLACK;

	/**
	 * Specular highlight exponent.
	 */
	@Getter
	@Setter
	private int shininess = 0;

	/**
	 * Red component of specular highlight color.
	 */
	@Getter
	@Setter
	private Color4 specularColor = Color4.BLACK;

	/**
	 * Color map to use.
	 */
	@Setter
	private @Nullable TextureMap colorMap = null;

	/**
	 * Bump map to use.
	 */
	@Setter
	private @Nullable TextureMap bumpMap = null;

	/**
	 * Map to use for reflections.
	 */
	@Setter
	private @Nullable CubeMap reflectionMap = null;

	/**
	 * Reflectivity of the material when viewed parallel to its normal.
	 */
	@Getter
	@Setter
	private float reflectionMin = 0.0f;

	/**
	 * Reflectivity of the material when viewed perpendicular to its normal.
	 */
	@Getter
	@Setter
	private float reflectionMax = 1.0f;

	/**
	 * Red component of emissive color.
	 */
	@Getter
	@Setter
	private Color4 emissiveColor = Color4.BLACK;

	/**
	 * Reflection color/intensity of (specular) reflections.
	 */
	@Getter
	@Setter
	private Color4 reflectionColor = Color4.WHITE;

	/**
	 * Create {@link BasicAppearance} for a solid color.
	 *
	 * @param color Color to create appearance for.
	 *
	 * @return {@link BasicAppearance}.
	 */
	public static BasicAppearance createForColor( Color4 color )
	{
		return createForColor( null, color );
	}

	/**
	 * Create {@link BasicAppearance} for a solid color.
	 *
	 * @param name  Name of the appearance.
	 * @param color Color to create appearance for.
	 *
	 * @return {@link BasicAppearance}.
	 */
	public static BasicAppearance createForColor( @Nullable String name, Color4 color )
	{
		var result = new BasicAppearance( name );
		result.setAmbientColor( color );
		result.setDiffuseColor( color );
		result.setSpecularColor( Color4.WHITE );
		result.setShininess( 16 );
		return result;
	}

	public BasicAppearance()
	{
		this( (String)null );
	}

	public BasicAppearance( @Nullable String name )
	{
		this.name = name;
	}

	/**
	 * Constructs a copy of new appearance.
	 *
	 * @param original Appearance to copy.
	 */
	public BasicAppearance( Appearance original )
	{
		name = original.getName();
		ambientColor = original.getAmbientColor();
		diffuseColor = original.getDiffuseColor();
		specularColor = original.getSpecularColor();
		shininess = original.getShininess();
		emissiveColor = original.getEmissiveColor();
		colorMap = original.getColorMap();
		bumpMap = original.getBumpMap();
		reflectionMap = original.getReflectionMap();
		reflectionMin = original.getReflectionMin();
		reflectionMax = original.getReflectionMax();
		reflectionColor = original.getReflectionColor();
	}

	@Override
	public @Nullable String getName()
	{
		return name;
	}

	/**
	 * Set ambient reflection color.
	 * <p>
	 * This determines the amount of reflected light from ambient sources
	 * (normally just 1). This value may range from almost 0 for objects
	 * that absorb most ambient light to near 1 for objects that are highly
	 * reflective. Typical values range from 0.1 to 0.2 for dull surfaces
	 * and 0,7 to 0,8 for bright surfaces.
	 *
	 * @param   red     Red intensity.
	 * @param   green   Green intensity.
	 * @param   blue    Blue intensity.
	 */
	public void setAmbientColor( float red, float green, float blue )
	{
		setAmbientColor( new Color4f( red, green, blue ) );
	}

	/**
	 * Set diffuse reflection color and opacity.
	 * <p>
	 * This determines the amount of reflected light from diffuse sources.
	 * This value may range from almost 0 for objects that absorb most
	 * diffuse light to near 1 for objects that are highly reflective.
	 * Typical values range from 0.1 to 0.2 for dull surfaces and 0.7 to
	 * 0.8 for bright surfaces.
	 *
	 * @param   red     Red intensity.
	 * @param   green   Green intensity.
	 * @param   blue    Blue intensity.
	 * @param   alpha   Alpha value.
	 */
	public void setDiffuseColor( float red, float green, float blue, float alpha )
	{
		setDiffuseColor( new Color4f( red, green, blue, alpha ) );
	}

	/**
	 * Set specular reflection color.
	 * <p>
	 * Specular reflection is total or near total reflection of incoming
	 * light in a concentrated region. It can be used to create highlights
	 * on shiny surfaces.
	 *
	 * @param   red     Red intensity.
	 * @param   green   Green intensity.
	 * @param   blue    Blue intensity.
	 */
	public void setSpecularColor( float red, float green, float blue )
	{
		setSpecularColor( new Color4f( red, green, blue ) );
	}

	/**
	 * Set emissive color.
	 * <p>
	 * This determines the amount of light emitted by this material.
	 * Note that this automatically implies a light source.
	 *
	 * @param   red     Red intensity.
	 * @param   green   Green intensity.
	 * @param   blue    Blue intensity.
	 */
	public void setEmissiveColor( float red, float green, float blue )
	{
		setEmissiveColor( new Color4f( red, green, blue ) );
	}

	@Override
	public @Nullable TextureMap getColorMap()
	{
		return colorMap;
	}

	@Override
	public @Nullable TextureMap getBumpMap()
	{
		return bumpMap;
	}

	@Override
	public @Nullable CubeMap getReflectionMap()
	{
		return reflectionMap;
	}


	/**
	 * Set reflection color/intensity of (specular) reflections.
	 *
	 * @param   red     Red intensity.
	 * @param   green   Green intensity.
	 * @param   blue    Blue intensity.
	 */
	public void setReflectionColor( float red, float green, float blue )
	{
		setReflectionColor( new Color4f( red, green, blue ) );
	}

	@Override
	public Map<String, Object> getProperties()
	{
		return Collections.unmodifiableMap( properties );
	}

	public void setProperties( Map<String, Object> properties )
	{
		this.properties.clear();
		this.properties.putAll( properties );
	}

	@Override
	public void setProperty( String key, @Nullable Object value )
	{
		if ( value == null )
		{
			properties.remove( key );
		}
		else
		{
			properties.put( key, value );
		}
	}
}
