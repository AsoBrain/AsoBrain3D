/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2013 Peter S. Heijnen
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
package ab.j3d.view;

import lombok.*;

/**
 * Specifies which rendering features should be enabled, provided that the
 * required OpenGL capabilities are present.
 *
 * @author G. Meinders
 */
public class JOGLConfiguration
{
	/**
	 * Returns whether per-pixel lighting should be enabled.
	 *
	 */
	@Getter
	@Setter
	private boolean perPixelLightingEnabled = true;

	/**
	 * Maximum number of OpenGL lights to use in a single rendering pass.
	 */
	@Getter
	@Setter
	private int maximumNumberOfLights = 3;

	/**
	 * Returns whether reflection maps should be enabled.
	 *
	 */
	@Getter
	@Setter
	private boolean reflectionMapsEnabled = true;

	/**
	 * Whether full scene anti-aliasing should be enabled.
	 */
	private boolean fsaaEnabled = true;

	/**
	 * Whether shadow mapping should be enabled.
	 */
	@Getter
	@Setter
	private boolean shadowEnabled = false;

	/**
	 * Whether multisample (soft) shadows should be enabled.
	 */
	@Getter
	@Setter
	private boolean shadowMultisampleEnabled = false;

	/**
	 * Returns whether vertex buffer objects should be enabled.
	 *
	 */
	@Getter
	@Setter
	private boolean vertexBufferObjectsEnabled = true;

	/**
	 * Constructs a new JOGL configuration with default settings.
	 */
	public JOGLConfiguration()
	{
		setDefaultOptions();
	}

	/**
	 * Create instance of {@link JOGLConfiguration} with default options.
	 *
	 * @return  {@link JOGLConfiguration} instance.
	 */
	public static JOGLConfiguration createDefaultInstance()
	{
		var result = new JOGLConfiguration();
		result.setDefaultOptions();
		return result;
	}

	/**
	 * Resets this configuration to default options.
	 */
	public void setDefaultOptions()
	{
		setPerPixelLightingEnabled( true );
		setMaximumNumberOfLights( 3 );
		setReflectionMapsEnabled( true );
		setFSAAEnabled( true );
		setShadowEnabled( false );
		setShadowMultisampleEnabled( false );
		setVertexBufferObjectsEnabled( true );
	}

	/**
	 * Create instance of {@link JOGLConfiguration} with 'safe mode' options,
	 * meaning that all optional functionality is disabled.
	 *
	 * @return  {@link JOGLConfiguration} instance.
	 */
	public static JOGLConfiguration createSafeInstance()
	{
		var result = new JOGLConfiguration();
		result.setSafeOptions();
		return result;
	}

	/**
	 * Disable all options in this configuration. This enables 'safe mode'.
	 */
	public void setSafeOptions()
	{
		setPerPixelLightingEnabled( false );
		setMaximumNumberOfLights( 3 );
		setReflectionMapsEnabled( false );
		setFSAAEnabled( false );
		setShadowEnabled( false );
		setShadowMultisampleEnabled( false );
		setVertexBufferObjectsEnabled( false );
	}

	/**
	 * Create instance of {@link JOGLConfiguration} with 'luscious mode' options,
	 * meaning that all optional features are enabled.
	 *
	 * @return  {@link JOGLConfiguration} instance.
	 */
	public static JOGLConfiguration createLusciousInstance()
	{
		var result = new JOGLConfiguration();
		result.setLusciousOptions();
		return result;
	}

	/**
	 * Enable all options in this configuration. This enabled 'luscious mode'.
	 */
	public void setLusciousOptions()
	{
		setPerPixelLightingEnabled( true );
		setMaximumNumberOfLights( 3 );
		setReflectionMapsEnabled( true );
		setFSAAEnabled( true );
		setShadowEnabled( true );
		setShadowMultisampleEnabled( true );
		setVertexBufferObjectsEnabled( true );
	}

	/**
	 * Returns whether full scene anti-aliasing (FSAA) should be used.
	 *
	 * @return  <code>true</code> if full scene anti-aliasing should be used.
	 */
	public boolean isFSAAEnabled()
	{
		return fsaaEnabled;
	}

	/**
	 * Sets whether full scene anti-aliasing (FSAA) should be used.
	 *
	 * @param   fsaaEnabled     <code>true</code> to use full scene
	 *                          anti-aliasing.
	 */
	public void setFSAAEnabled( boolean fsaaEnabled )
	{
		this.fsaaEnabled = fsaaEnabled;
	}

}
