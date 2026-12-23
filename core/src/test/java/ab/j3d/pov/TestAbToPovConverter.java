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
package ab.j3d.pov;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.util.List;
import java.util.*;

import ab.j3d.*;
import ab.j3d.appearance.*;
import ab.j3d.awt.view.*;
import ab.j3d.model.*;
import ab.j3d.view.*;

/**
 * This class tests the conversion of a {@link AbPovTestModel test model} to
 * POV-Ray by {@link AbToPovConverter}. All objects are converted separately.
 *
 * @author Rob Veneberg
 */
class TestAbToPovConverter
{
	/**
	 * This method tests if the needed texture declarations are generated. All
	 * textures should be declared.
	 *
	 * @throws Exception if the test fails.
	 */
	@Test
	void testDeclarations()
	throws Exception
	{
		String texturesDirectory = getTexturesDirectory();

		var testModel = new AbPovTestModel();
		Scene scene = testModel.getScene();
		var converter = new AbToPovConverter();
		PovScene povScene = converter.convert( scene );

		var stringWriter = new StringWriter();
		PovWriter povWriter = PovScene.getPovWriter( stringWriter, new ClassLoaderTextureLibrary( ClassLoader.getSystemClassLoader(), "." ) );
		povScene.write( povWriter );
		String povScript = stringWriter.toString();

		Set<String> expectedTextures = povScene.getTextureCodes();
		Iterator<String> textureIterator = expectedTextures.iterator();

		/*
		 * The whole scene needs to be converted, but only the texture
		 * definition part is needed.
		 */
		int texturesStart = povScript.indexOf( " * Texture definitions" ) - 3;
		int declaredGeometryStart = povScript.indexOf( " * Declared geometry" ) - 3;
		String actual = povScript.substring( texturesStart, declaredGeometryStart );

		String expected =
		"/*\n" +
		" * Texture definitions\n" +
		" */\n" +
		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\tcolor      rgb <1.0,0.001,0.001>\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    rgb <1.0,0.0,0.0>\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\tcolor      rgb <0.001,1.0,0.001>\n" +
		"\t\t\ttransmit   0.8\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    rgb <0.0,1.0,0.0>\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\tcolor      rgb <0.001,0.001,1.0>\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    rgb <0.0,0.0,1.0>\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\timage_map\n" +
		"\t\t\t{\n" +
		"\t\t\t\tjpeg \"" + texturesDirectory + "MPXs.jpg\"\n" +
		"\t\t\t}\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    1.0\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\timage_map\n" +
		"\t\t\t{\n" +
		"\t\t\t\tjpeg \"" + texturesDirectory + "MFCs.jpg\"\n" +
		"\t\t\t}\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    1.0\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\tcolor      rgb <0.001,1.0,1.0>\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    rgb <0.0,1.0,1.0>\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\tcolor      rgb <1.0,0.001,1.0>\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    rgb <1.0,0.0,1.0>\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\tcolor      rgb <1.0,1.0,1.0>\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    1.0\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\tcolor      rgb <1.0,0.7,0.7>\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    1.0\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\tcolor      rgb <1.0,0.38,0.001>\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    rgb <1.0,1.0,0.0>\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t\tphong      0.2\n" +
		"\t\t\tphong_size 8.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\timage_map\n" +
		"\t\t\t{\n" +
		"\t\t\t\tjpeg \"" + texturesDirectory + "CUBE_TOP.jpg\"\n" +
		"\t\t\t}\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    1.0\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\timage_map\n" +
		"\t\t\t{\n" +
		"\t\t\t\tjpeg \"" + texturesDirectory + "CUBE_BOTTOM.jpg\"\n" +
		"\t\t\t}\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    1.0\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\timage_map\n" +
		"\t\t\t{\n" +
		"\t\t\t\tjpeg \"" + texturesDirectory + "CUBE_FRONT.jpg\"\n" +
		"\t\t\t}\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    1.0\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\timage_map\n" +
		"\t\t\t{\n" +
		"\t\t\t\tjpeg \"" + texturesDirectory + "CUBE_BACK.jpg\"\n" +
		"\t\t\t}\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    1.0\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\timage_map\n" +
		"\t\t\t{\n" +
		"\t\t\t\tjpeg \"" + texturesDirectory + "CUBE_LEFT.jpg\"\n" +
		"\t\t\t}\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    1.0\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\timage_map\n" +
		"\t\t\t{\n" +
		"\t\t\t\tjpeg \"" + texturesDirectory + "CUBE_RIGHT.jpg\"\n" +
		"\t\t\t}\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    1.0\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\timage_map\n" +
		"\t\t\t{\n" +
		"\t\t\t\tjpeg \"" + texturesDirectory + "CUBE_TOP.jpg\"\n" +
		"\t\t\t}\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    rgb <1.0,1000.0,1000.0>\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t}\n" +
		"\t}\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\tcolor      rgb <1.0,0.001,0.001> filter 1.0\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\timage_map\n" +
		"\t\t\t{\n" +
		"\t\t\t\tjpeg \"" + texturesDirectory + "CUBE_BOTTOM.jpg\"\n" +
		"\t\t\t}\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    rgb <1000.0,1.0,1000.0>\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t}\n" +
		"\t}\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\tcolor      rgb <0.001,1.0,0.001> filter 1.0\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\timage_map\n" +
		"\t\t\t{\n" +
		"\t\t\t\tjpeg \"" + texturesDirectory + "CUBE_FRONT.jpg\"\n" +
		"\t\t\t}\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    rgb <1000.0,1000.0,1.0>\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t}\n" +
		"\t}\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\tcolor      rgb <0.001,0.001,1.0> filter 1.0\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\timage_map\n" +
		"\t\t\t{\n" +
		"\t\t\t\tjpeg \"" + texturesDirectory + "CUBE_BACK.jpg\"\n" +
		"\t\t\t}\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    rgb <1.0,1.0,1000.0>\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t}\n" +
		"\t}\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\tcolor      rgb <1.0,1.0,0.001> filter 1.0\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\timage_map\n" +
		"\t\t\t{\n" +
		"\t\t\t\tjpeg \"" + texturesDirectory + "CUBE_LEFT.jpg\"\n" +
		"\t\t\t}\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    rgb <1000.0,1.0,1.0>\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t}\n" +
		"\t}\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\tcolor      rgb <0.001,1.0,1.0> filter 1.0\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n" +

		"#declare TEX_" + textureIterator.next() + " =\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\timage_map\n" +
		"\t\t\t{\n" +
		"\t\t\t\tjpeg \"" + texturesDirectory + "CUBE_RIGHT.jpg\"\n" +
		"\t\t\t}\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tambient    rgb <1.0,1000.0,1.0>\n" +
		"\t\t\tdiffuse    1.0\n" +
		"\t\t}\n" +
		"\t}\n" +
		"\ttexture\n" +
		"\t{\n" +
		"\t\tpigment\n" +
		"\t\t{\n" +
		"\t\t\tcolor      rgb <1.0,0.001,1.0> filter 1.0\n" +
		"\t\t}\n" +
		"\t\tfinish\n" +
		"\t\t{\n" +
		"\t\t\tphong      1.0\n" +
		"\t\t\tphong_size 4.0\n" +
		"\t\t}\n" +
		"\t}\n\n";

		assertEquals( expected, actual, "Declaration generation error" );
	}

	/**
	 * This method tests the conversion from {@link View3D} object to {@link
	 * PovCamera}.
	 *
	 * @throws IOException When there was a problem writing to the {@link
	 * PovWriter}.
	 */
	@Test
	void testView3DToPovCamera()
	throws IOException
	{
		var testModel = new AbPovTestModel();

		View3D view = testModel.getView();
		String name = view.getLabel();
		Matrix3D view2scene = view.getView2Scene();
		double angle = Math.toDegrees( view.getFieldOfView() );
		Component viewComponent = view.getComponent();
		double aspectRatio = (double)viewComponent.getWidth() / (double)viewComponent.getHeight();

		var povObject = new PovCamera( name, view2scene, angle, aspectRatio );

		String actual = getWrittenOutput( povObject );

		String expected =
		"camera\n" +
		"{\n" +
		"\tright  <1.33,0.0,0.0>\n" +
		"\tangle  45.0\n" +
		"\tmatrix < 1.0, 0.0, 0.0,\n" +
		"\t         0.0, 0.0, 1.0,\n" +
		"\t         0.0, 1.0, 0.0,\n" +
		"\t         0.0, -1000.0, 0.0 >\n" +
		"}\n";

		assertEquals( expected, actual, "Camera to pov conversion error" );
	}

	/**
	 * This method tests the conversion of a red, rotated (10 degrees around
	 * x-axis) {@link Box3D} object to a {@link PovBox}.
	 *
	 * @throws IOException When there was a problem writing to the {@link
	 * PovWriter}.
	 */
	@Test
	void testRedXRotatedBox3DToPov()
	throws IOException
	{
		var testModel = new AbPovTestModel();
		var converter = new AbToPovConverter();
		Box3D abObject = testModel.getRedXRotatedBox3D();
		PovGeometry povObject = converter.convertBox3D( abObject );
		assertNotNull( povObject, "Missing geometry" );
		povObject.setTransform( new PovMatrix( Matrix3D.getTransform( -10.0, 0.0, 0.0, -200.0, 0.0, -250.0 ) ) );

		List<String> expectedTextures = getTextureNames( abObject );
		assertEquals( 1, expectedTextures.size(), "Unexpected number of textures" );
		String textureName = expectedTextures.getFirst();

		String expected =
		"box\n" +
		"{\n" +
		"\t<0.0,0.0,0.0>,\n" +
		"\t<100.0,200.0,100.0>\n" +
		"\ttexture { TEX_" + textureName + " }\n" +
		"\tmatrix < 1.0, 0.0, 0.0,\n" +
		"\t         0.0, 0.984807753012208, 0.1736481776669303,\n" +
		"\t         0.0, -0.1736481776669303, 0.984807753012208,\n" +
		"\t         -200.0, 0.0, -250.0 >\n" +
		"}\n";

		String actual = getWrittenOutput( povObject );

		assertEquals( expected, actual, "RedBox3D to pov conversion error" );
	}

	/**
	 * This method tests the conversion of a green, rotated (10 degrees around
	 * y-axis) {@link Box3D} object to a {@link PovBox}. The box characteristics
	 * opacity, ambient, diffuse, specular reflectivity and specular exponent are
	 * also tested.
	 *
	 * @throws IOException When there was a problem writing to the {@link
	 * PovWriter}.
	 */
	@Test
	void testGreenYRotatedBox3DToPov()
	throws IOException
	{
		var testModel = new AbPovTestModel();
		var converter = new AbToPovConverter();
		Box3D abObject = testModel.getGreenYRotatedBox3D();
		PovGeometry povObject = converter.convertBox3D( abObject );
		assertNotNull( povObject, "Missing geometry" );
		povObject.setTransform( new PovMatrix( Matrix3D.getTransform( 0.0, 10.0, 0.0, -50.0, 0.0, -250.0 ) ) );
		String actual = getWrittenOutput( povObject );

		List<String> expectedTextures = getTextureNames( abObject );
		assertEquals( 1, expectedTextures.size(), "Unexpected number of textures" );
		String textureName = expectedTextures.getFirst();

		String expected =
		"box\n" +
		"{\n" +
		"\t<0.0,0.0,0.0>,\n" +
		"\t<100.0,200.0,100.0>\n" +
		"\ttexture { TEX_" + textureName + " }\n" +
		"\tmatrix < 0.984807753012208, 0.0, -0.1736481776669303,\n" +
		"\t         0.0, 1.0, 0.0,\n" +
		"\t         0.1736481776669303, 0.0, 0.984807753012208,\n" +
		"\t         -50.0, 0.0, -250.0 >\n" +
		"}\n";

		assertEquals( expected, actual, "GreenBox3D to pov conversion error" );
	}

	/**
	 * This method tests the conversion of a blue, rotated (10 degrees around
	 * z-axis) {@link Box3D} object to a {@link PovBox}.
	 *
	 * @throws IOException When there was a problem writing to the {@link
	 * PovWriter}.
	 */
	@Test
	void testBlueZRotatedBox3DToPov()
	throws IOException
	{
		var testModel = new AbPovTestModel();
		var converter = new AbToPovConverter();
		Box3D abObject = testModel.getBlueZRotatedBox3D();
		PovGeometry povObject = converter.convertBox3D( abObject );
		assertNotNull( povObject, "Missing geometry" );
		povObject.setTransform( new PovMatrix( Matrix3D.getTransform( 0.0, 0.0, 10.0, 200.0, 0.0, -250.0 ) ) );

		List<String> expectedTextures = getTextureNames( abObject );
		assertEquals( 1, expectedTextures.size(), "Unexpected number of textures" );
		String textureName = expectedTextures.getFirst();

		String expected =
		"box\n" +
		"{\n" +
		"\t<0.0,0.0,0.0>,\n" +
		"\t<100.0,200.0,100.0>\n" +
		"\ttexture { TEX_" + textureName + " }\n" +
		"\tmatrix < 0.984807753012208, 0.1736481776669303, 0.0,\n" +
		"\t         -0.1736481776669303, 0.984807753012208, 0.0,\n" +
		"\t         0.0, 0.0, 1.0,\n" +
		"\t         200.0, 0.0, -250.0 >\n" +
		"}\n";

		String actual = getWrittenOutput( povObject );

		assertEquals( expected, actual, "BlueBox3D to pov conversion error" );
	}

	/**
	 * This method tests the conversion of a textured {@link Box3D} object (a
	 * wooden panel) with a different side-texture to a {@link PovMesh2}.
	 *
	 * @throws IOException When there was a problem writing to the {@link
	 * PovWriter}.
	 */
	@Test
	void testTexturedBox3DToPov()
	throws IOException
	{
		var testModel = new AbPovTestModel();
		var converter = new AbToPovConverter();
		Box3D abObject = testModel.getTexturedBox3D();
		PovMesh2 povObject = converter.convertObject3D( abObject );
		assertNotNull( povObject, "Missing geometry" );
		povObject.setTransform( new PovMatrix( Matrix3D.getTransform( 0.0, 0.0, 45.0, -350.0, 0.0, 0.0 ) ) );

		List<String> expectedTextures = getTextureNames( abObject );
		assertEquals( 2, expectedTextures.size(), "Unexpected number of textures" );
		String texture1 = expectedTextures.getFirst();
		String texture2 = expectedTextures.get( 1 );

		String expected =
		"mesh2\n" +
		"{\n" +
		"\tvertex_vectors\n" +
		"\t{\n" +
		"\t\t8,\n" +
		"\t\t<0.0,0.0,0.0>, <200.0,0.0,0.0>, <200.0,10.0,0.0>,\n" +
		"\t\t<0.0,10.0,0.0>, <0.0,0.0,200.0>, <200.0,0.0,200.0>,\n" +
		"\t\t<200.0,10.0,200.0>, <0.0,10.0,200.0>\n" +
		"\t}\n" +
		"\tuv_vectors\n" +
		"\t{\n" +
		"\t\t13,\n" +
		"\t\t<1.0,0.0>, <1.0,1.0>, <0.0,1.0>,\n" +
		"\t\t<0.0,0.0>, <-1.0,1.0>, <-1.0,0.0>,\n" +
		"\t\t<0.05,0.0>, <0.05,1.0>, <-0.05,1.0>,\n" +
		"\t\t<-0.05,0.0>, <1.0,0.05>, <0.0,0.05>,\n" +
		"\t\t<-1.0,0.05>\n" +
		"\t}\n" +
		"\ttexture_list\n" +
		"\t{\n" +
		"\t\t2,\n" +
		"\t\ttexture { TEX_" + texture1 + " }\n" +
		"\t\ttexture { TEX_" + texture2 + " }\n" +
		"\t}\n" +
		"\tface_indices\n" +
		"\t{\n" +
		"\t\t12,\n" +
		"\t\t<1,5,4>,0, <1,4,0>,0, <3,7,6>,0, <3,6,2>,0, <2,6,5>,1, <2,5,1>,1,\n" +
		"\t\t<0,4,7>,1, <0,7,3>,1, <5,6,7>,1, <5,7,4>,1, <0,3,2>,1, <0,2,1>,1\n" +
		"\t}\n" +
		"\tuv_indices\n" +
		"\t{\n" +
		"\t\t12,\n" +
		"\t\t<0,1,2>, <0,2,3>, <3,2,4>, <3,4,5>, <6,7,2>, <6,2,3>,\n" +
		"\t\t<3,2,8>, <3,8,9>, <0,10,11>, <0,11,3>, <3,11,12>, <3,12,5>\n" +
		"\t}\n" +
		"\tuv_mapping\n" +
		"\tmatrix < 0.7071067811865476, 0.7071067811865475, 0.0,\n" +
		"\t         -0.7071067811865475, 0.7071067811865476, 0.0,\n" +
		"\t         0.0, 0.0, 1.0,\n" +
		"\t         -350.0, 0.0, 0.0 >\n" +
		"}\n";

		String actual = getWrittenOutput( povObject );

		assertEquals( expected, actual, "Textured Box3D to pov conversion error" );
	}

	/**
	 * This method tests the conversion of a {@link Sphere3D} object to a {@link
	 * PovSphere}.
	 *
	 * @throws IOException When there was a problem writing to the {@link
	 * PovWriter}.
	 */
	@Test
	void testSphere3DToPov()
	throws IOException
	{
		var testModel = new AbPovTestModel();
		var converter = new AbToPovConverter();
		Sphere3D abObject = testModel.getSphere3D();
		PovGeometry povObject = converter.convertSphere3D( abObject );
		assertNotNull( povObject, "Missing geometry" );
		povObject.setTransform( new PovMatrix( Matrix3D.getTranslation( 0.0, 300.0, -200.0 ) ) );

		List<String> expectedTextures = getTextureNames( abObject );
		assertEquals( 1, expectedTextures.size(), "Unexpected number of textures" );
		String textureName = expectedTextures.getFirst();

		String expected =
		"sphere\n" +
		"{\n" +
		"\t<0.0,0.0,0.0>, 50.0\n" +
		"\ttexture { TEX_" + textureName + " }\n" +
		"\tmatrix < 1.0, 0.0, 0.0,\n" +
		"\t         0.0, 1.0, 0.0,\n" +
		"\t         0.0, 0.0, 1.0,\n" +
		"\t         0.0, 300.0, -200.0 >\n" +
		"}\n";

		String actual = getWrittenOutput( povObject );

		assertEquals( expected, actual, "Sphere3D to pov conversion error" );
	}

	/**
	 * This method tests the conversion of a {@link Cylinder3D} object to a {@link
	 * PovCylinder}.
	 *
	 * @throws IOException When there was a problem writing to the {@link
	 * PovWriter}.
	 */
	@Test
	void testCylinder3DToPov()
	throws IOException
	{
		var testModel = new AbPovTestModel();
		var converter = new AbToPovConverter();
		Cylinder3D abObject = testModel.getCylinder3D();
		PovGeometry povObject = converter.convertCylinder3D( abObject );
		assertNotNull( povObject, "Missing geometry" );
		povObject.setTransform( new PovMatrix( Matrix3D.getTranslation( 0.0, 0.0, 150.0 ) ) );

		List<String> expectedTextures = getTextureNames( abObject );
		assertEquals( 1, expectedTextures.size(), "Unexpected number of textures" );
		String textureName = expectedTextures.getFirst();

		String expected =
		"cone\n" +
		"{\n" +
		"\t<0.0,0.0,0.0>,50.0\n" +
		"\t<0.0,0.0,100.0>,50.0\n" +
		"\ttexture { TEX_" + textureName + " }\n" +
		"\tmatrix < 1.0, 0.0, 0.0,\n" +
		"\t         0.0, 1.0, 0.0,\n" +
		"\t         0.0, 0.0, 1.0,\n" +
		"\t         0.0, 0.0, 150.0 >\n" +
		"}\n";

		String actual = getWrittenOutput( povObject );

		assertEquals( expected, actual, "Cylinder3D to pov conversion error" );
	}

	/**
	 * This method tests the conversion of a cone (also a {@link Cylinder3D}) to a
	 * {@link PovCylinder}.
	 *
	 * @throws IOException When there was a problem writing to the {@link
	 * PovWriter}.
	 */
	@Test
	void testCone3DToPov()
	throws IOException
	{
		var testModel = new AbPovTestModel();
		var converter = new AbToPovConverter();
		Cone3D abObject = testModel.getCone3D();
		PovGeometry povObject = converter.convertCone3D( abObject );
		assertNotNull( povObject, "Missing geometry" );
		povObject.setTransform( new PovMatrix( Matrix3D.getTransform( -45.0, 0.0, 0.0, 250.0, 0.0, 0.0 ) ) );

		List<String> expectedTextures = getTextureNames( abObject );
		assertEquals( 1, expectedTextures.size(), "Unexpected number of textures" );
		String textureName = expectedTextures.getFirst();

		String expected =
		"cone\n" +
		"{\n" +
		"\t<0.0,0.0,0.0>,100.0\n" +
		"\t<0.0,0.0,200.0>,50.0\n" +
		"\ttexture { TEX_" + textureName + " }\n" +
		"\tmatrix < 1.0, 0.0, 0.0,\n" +
		"\t         0.0, 0.7071067811865476, 0.7071067811865475,\n" +
		"\t         0.0, -0.7071067811865475, 0.7071067811865476,\n" +
		"\t         250.0, 0.0, 0.0 >\n" +
		"}\n";

		String actual = getWrittenOutput( povObject );

		assertEquals( expected, actual, "Cone3D to pov conversion error" );
	}

	/**
	 * This method tests the conversion of an {@link Object3D} (a colored cube with
	 * a different texture per face) to a {@link PovMesh2}.
	 *
	 * @throws IOException When there was a problem writing to the {@link
	 * PovWriter}.
	 */
	@Test
	void testColorCubeToPov()
	throws IOException
	{
		var testModel = new AbPovTestModel();
		var converter = new AbToPovConverter();
		Object3D abObject = testModel.getColorCube();
		PovGeometry povObject = converter.convertObject3D( abObject );
		assertNotNull( povObject, "Missing geometry" );

		List<String> expectedTextures = getTextureNames( abObject );
		assertEquals( 6, expectedTextures.size(), "Unexpected number of textures" );

		String expected =
		"mesh2\n"
		+ "{\n"
		+ "\tvertex_vectors\n"
		+ "\t{\n"
		+ "\t\t8,\n"
		+ "\t\t<-100.0,-100.0,100.0>, <-100.0,100.0,100.0>, <100.0,100.0,100.0>,\n"
		+ "\t\t<100.0,-100.0,100.0>, <-100.0,100.0,-100.0>, <-100.0,-100.0,-100.0>,\n"
		+ "\t\t<100.0,-100.0,-100.0>, <100.0,100.0,-100.0>\n"
		+ "\t}\n"
		+ "\tuv_vectors\n"
		+ "\t{\n"
		+ "\t\t4,\n"
		+ "\t\t<0.0,1.0>, <1.0,1.0>, <1.0,0.0>,\n"
		+ "\t\t<0.0,0.0>\n"
		+ "\t}\n"
		+ "\ttexture_list\n"
		+ "\t{\n"
		+ "\t\t6,\n"
		+ "\t\ttexture { TEX_" + expectedTextures.getFirst() + " }\n"
		+ "\t\ttexture { TEX_" + expectedTextures.get( 1 ) + " }\n"
		+ "\t\ttexture { TEX_" + expectedTextures.get( 2 ) + " }\n"
		+ "\t\ttexture { TEX_" + expectedTextures.get( 3 ) + " }\n"
		+ "\t\ttexture { TEX_" + expectedTextures.get( 4 ) + " }\n"
		+ "\t\ttexture { TEX_" + expectedTextures.get( 5 ) + " }\n"
		+ "\t}\n"
		+ "\tface_indices\n"
		+ "\t{\n"
		+ "\t\t12,\n"
		+ "\t\t<3,2,1>,0, <3,1,0>,0, <7,6,5>,1, <7,5,4>,1, <6,3,0>,2, <6,0,5>,2,\n"
		+ "\t\t<4,1,2>,3, <4,2,7>,3, <5,0,1>,4, <5,1,4>,4, <7,2,3>,5, <7,3,6>,5\n"
		+ "\t}\n"
		+ "\tuv_indices\n"
		+ "\t{\n"
		+ "\t\t12,\n"
		+ "\t\t<0,1,2>, <0,2,3>, <0,1,2>, <0,2,3>, <0,1,2>, <0,2,3>,\n"
		+ "\t\t<0,1,2>, <0,2,3>, <0,1,2>, <0,2,3>, <0,1,2>, <0,2,3>\n"
		+ "\t}\n"
		+ "\tuv_mapping\n"
		+ "}\n";

		String actual = getWrittenOutput( povObject );

		assertEquals( expected, actual, "ColorCube3D to pov conversion error" );
	}

	/**
	 * This method tests the conversion of a smooth {@link Object3D} (a colored
	 * cube with a different texture per face) to a {@link PovMesh2}.
	 *
	 * @throws IOException When there was a problem writing to the {@link
	 * PovWriter}.
	 */
	@Test
	void testSmoothColorCubeToPov()
	throws IOException
	{
		var testModel = new AbPovTestModel();
		var converter = new AbToPovConverter();
		Object3D abObject = testModel.getColorCube();
		abObject.smooth( 180, 180, false );
		PovGeometry povObject = converter.convertObject3D( abObject );
		assertNotNull( povObject, "Missing geometry" );

		List<String> expectedTextures = getTextureNames( abObject );
		assertEquals( 6, expectedTextures.size(), "Unexpected number of textures" );

		String expected =
		"mesh2\n"
		+ "{\n"
		+ "\tvertex_vectors\n"
		+ "\t{\n"
		+ "\t\t8,\n"
		+ "\t\t<-100.0,-100.0,100.0>, <-100.0,100.0,100.0>, <100.0,100.0,100.0>,\n"
		+ "\t\t<100.0,-100.0,100.0>, <-100.0,100.0,-100.0>, <-100.0,-100.0,-100.0>,\n"
		+ "\t\t<100.0,-100.0,-100.0>, <100.0,100.0,-100.0>\n"
		+ "\t}\n"
		+ "\tuv_vectors\n"
		+ "\t{\n"
		+ "\t\t4,\n"
		+ "\t\t<0.0,1.0>, <1.0,1.0>, <1.0,0.0>,\n"
		+ "\t\t<0.0,0.0>\n"
		+ "\t}\n"
		+ "\tnormal_vectors\n"
		+ "\t{\n"
		+ "\t\t8,\n"
		+ "\t\t<0.57735,-0.57735,0.57735>, <0.57735,0.57735,0.57735>, <-0.57735,0.57735,0.57735>,\n"
		+ "\t\t<-0.57735,-0.57735,0.57735>, <0.57735,0.57735,-0.57735>, <0.57735,-0.57735,-0.57735>,\n"
		+ "\t\t<-0.57735,-0.57735,-0.57735>, <-0.57735,0.57735,-0.57735>\n"
		+ "\t}\n"
		+ "\ttexture_list\n"
		+ "\t{\n"
		+ "\t\t6,\n"
		+ "\t\ttexture { TEX_" + expectedTextures.getFirst() + " }\n"
		+ "\t\ttexture { TEX_" + expectedTextures.get( 1 ) + " }\n"
		+ "\t\ttexture { TEX_" + expectedTextures.get( 2 ) + " }\n"
		+ "\t\ttexture { TEX_" + expectedTextures.get( 3 ) + " }\n"
		+ "\t\ttexture { TEX_" + expectedTextures.get( 4 ) + " }\n"
		+ "\t\ttexture { TEX_" + expectedTextures.get( 5 ) + " }\n"
		+ "\t}\n"
		+ "\tface_indices\n"
		+ "\t{\n"
		+ "\t\t12,\n"
		+ "\t\t<3,2,1>,0, <3,1,0>,0, <7,6,5>,1, <7,5,4>,1, <6,3,0>,2, <6,0,5>,2,\n"
		+ "\t\t<4,1,2>,3, <4,2,7>,3, <5,0,1>,4, <5,1,4>,4, <7,2,3>,5, <7,3,6>,5\n"
		+ "\t}\n"
		+ "\tuv_indices\n"
		+ "\t{\n"
		+ "\t\t12,\n"
		+ "\t\t<0,1,2>, <0,2,3>, <0,1,2>, <0,2,3>, <0,1,2>, <0,2,3>,\n"
		+ "\t\t<0,1,2>, <0,2,3>, <0,1,2>, <0,2,3>, <0,1,2>, <0,2,3>\n"
		+ "\t}\n"
		+ "\tnormal_indices\n"
		+ "\t{\n"
		+ "\t\t12,\n"
		+ "\t\t<0,1,2>, <0,2,3>, <4,5,6>,\n"
		+ "\t\t<4,6,7>, <5,0,3>, <5,3,6>,\n"
		+ "\t\t<7,2,1>, <7,1,4>, <6,3,2>,\n"
		+ "\t\t<6,2,7>, <4,1,0>, <4,0,5>\n"
		+ "\t}\n"
		+ "\tuv_mapping\n"
		+ "}\n";

		String actual = getWrittenOutput( povObject );

		assertEquals( expected, actual, "ColorCube3D to pov conversion error" );
	}

	/**
	 * This method tests the conversion of an {@link Object3D} (a colored cube with
	 * a different texture per face) to a {@link PovMesh2}.
	 *
	 * @throws IOException When there was a problem writing to the {@link
	 * PovWriter}.
	 */
	@Test
	void testTexturedColorCubeToPov()
	throws IOException
	{
		var testModel = new AbPovTestModel();
		var converter = new AbToPovConverter();
		Object3D abObject = testModel.getTexturedColorCube();
		PovGeometry povObject = converter.convertObject3D( abObject );
		assertNotNull( povObject, "Missing geometry" );

		List<String> expectedTextures = getTextureNames( abObject );
		assertEquals( 6, expectedTextures.size(), "Unexpected number of textures" );

		String expected =
		"mesh2\n"
		+ "{\n"
		+ "\tvertex_vectors\n"
		+ "\t{\n"
		+ "\t\t8,\n"
		+ "\t\t<-100.0,-100.0,100.0>, <-100.0,100.0,100.0>, <100.0,100.0,100.0>,\n"
		+ "\t\t<100.0,-100.0,100.0>, <-100.0,100.0,-100.0>, <-100.0,-100.0,-100.0>,\n"
		+ "\t\t<100.0,-100.0,-100.0>, <100.0,100.0,-100.0>\n"
		+ "\t}\n"
		+ "\tuv_vectors\n"
		+ "\t{\n"
		+ "\t\t4,\n"
		+ "\t\t<0.0,0.0>, <0.0,0.5>, <0.5,0.5>,\n"
		+ "\t\t<0.5,0.0>\n"
		+ "\t}\n"
		+ "\ttexture_list\n"
		+ "\t{\n"
		+ "\t\t6,\n"
		+ "\t\ttexture { TEX_" + expectedTextures.getFirst() + " }\n"
		+ "\t\ttexture { TEX_" + expectedTextures.get( 1 ) + " }\n"
		+ "\t\ttexture { TEX_" + expectedTextures.get( 2 ) + " }\n"
		+ "\t\ttexture { TEX_" + expectedTextures.get( 3 ) + " }\n"
		+ "\t\ttexture { TEX_" + expectedTextures.get( 4 ) + " }\n"
		+ "\t\ttexture { TEX_" + expectedTextures.get( 5 ) + " }\n"
		+ "\t}\n"
		+ "\tface_indices\n"
		+ "\t{\n"
		+ "\t\t12,\n"
		+ "\t\t<3,2,1>,0, <3,1,0>,0, <7,6,5>,1, <7,5,4>,1, <6,3,0>,2, <6,0,5>,2,\n"
		+ "\t\t<4,1,2>,3, <4,2,7>,3, <5,0,1>,4, <5,1,4>,4, <7,2,3>,5, <7,3,6>,5\n"
		+ "\t}\n"
		+ "\tuv_indices\n"
		+ "\t{\n"
		+ "\t\t12,\n"
		+ "\t\t<0,1,2>, <0,2,3>, <0,1,2>, <0,2,3>, <0,1,2>, <0,2,3>,\n"
		+ "\t\t<0,1,2>, <0,2,3>, <0,1,2>, <0,2,3>, <0,1,2>, <0,2,3>\n"
		+ "\t}\n"
		+ "\tuv_mapping\n"
		+ "}\n";

		String actual = getWrittenOutput( povObject );

		assertEquals( expected, actual, "ColorCube3D to pov conversion error" );
	}

	/**
	 * This method tests the conversion of an extruded {@link java.awt.Shape} to a
	 * {@link PovMesh2}.
	 */
	@Test
	void testExtrudedObject2DAToPov()
	{
		var testModel = new AbPovTestModel();
		var converter = new AbToPovConverter();
		Object3D abObject = testModel.getExtrudedObject2DA();
		PovMesh2 povObject = converter.convertObject3D( abObject );
		assertNotNull( povObject, "Missing geometry" );

		List<Vector3D[]> expectedTriangles = new ArrayList<>( Arrays.asList(
		new Vector3D[] { new Vector3D( -300.0, 0.0, -250.0 ), new Vector3D( -300.0, 100.0, -150.0 ), new Vector3D( -400.0, 100.0, -150.0 ) },
		new Vector3D[] { new Vector3D( -300.0, 0.0, -250.0 ), new Vector3D( -400.0, 100.0, -150.0 ), new Vector3D( -400.0, 0.0, -250.0 ) },
		new Vector3D[] { new Vector3D( -300.0, 100.0, -250.0 ), new Vector3D( -300.0, 200.0, -150.0 ), new Vector3D( -300.0, 100.0, -150.0 ) },
		new Vector3D[] { new Vector3D( -300.0, 100.0, -250.0 ), new Vector3D( -300.0, 100.0, -150.0 ), new Vector3D( -300.0, 0.0, -250.0 ) },
		new Vector3D[] { new Vector3D( -400.0, 100.0, -250.0 ), new Vector3D( -400.0, 200.0, -150.0 ), new Vector3D( -300.0, 200.0, -150.0 ) },
		new Vector3D[] { new Vector3D( -400.0, 100.0, -250.0 ), new Vector3D( -300.0, 200.0, -150.0 ), new Vector3D( -300.0, 100.0, -250.0 ) },
		new Vector3D[] { new Vector3D( -400.0, 0.0, -250.0 ), new Vector3D( -400.0, 100.0, -150.0 ), new Vector3D( -400.0, 200.0, -150.0 ) },
		new Vector3D[] { new Vector3D( -400.0, 0.0, -250.0 ), new Vector3D( -400.0, 200.0, -150.0 ), new Vector3D( -400.0, 100.0, -250.0 ) }
		) );
		assertSameMesh( expectedTriangles, povObject );

		List<String> expectedTextures = getTextureNames( abObject );
		List<PovTexture> actualTextures = povObject.getTextureList();
		assertEquals( expectedTextures.size(), actualTextures.size(), "Unexpected number of textures." );
		for ( int i = 0; i < expectedTextures.size(); i++ )
		{
			PovTexture actualTexture = actualTextures.get( i );
			assertEquals( expectedTextures.get( i ), actualTexture.getName(), "Unexpected texture[ " + i + " ]" );
		}
	}

	/**
	 * This method tests the conversion of an extruded {@link java.awt.Shape} to a
	 * {@link PovMesh2}.
	 */
	@Test
	void testExtrudedObject2DBToPov()
	{
		var testModel = new AbPovTestModel();
		var converter = new AbToPovConverter();

		Object3D abObject = testModel.getExtrudedObject2DB();
		PovMesh2 povObject = converter.convertObject3D( abObject );
		assertNotNull( povObject, "Missing geometry" );

		List<Vector3D[]> expectedTriangles = new ArrayList<>( Arrays.asList(
		new Vector3D[] { new Vector3D( -400.0, 100.0, -300.0 ), new Vector3D( -300.0, 100.0, -300.0 ), new Vector3D( -300.0, 0.0, -300.0 ) },
		new Vector3D[] { new Vector3D( -400.0, 100.0, -300.0 ), new Vector3D( -300.0, 0.0, -300.0 ), new Vector3D( -400.0, 0.0, -300.0 ) },
		new Vector3D[] { new Vector3D( -400.0, 0.0, -250.0 ), new Vector3D( -400.0, 0.0, -300.0 ), new Vector3D( -300.0, 0.0, -300.0 ) },
		new Vector3D[] { new Vector3D( -400.0, 0.0, -250.0 ), new Vector3D( -300.0, 0.0, -300.0 ), new Vector3D( -300.0, 0.0, -250.0 ) },
		new Vector3D[] { new Vector3D( -400.0, 100.0, -250.0 ), new Vector3D( -400.0, 100.0, -300.0 ), new Vector3D( -400.0, 0.0, -300.0 ) },
		new Vector3D[] { new Vector3D( -400.0, 100.0, -250.0 ), new Vector3D( -400.0, 0.0, -300.0 ), new Vector3D( -400.0, 0.0, -250.0 ) },
		new Vector3D[] { new Vector3D( -300.0, 100.0, -250.0 ), new Vector3D( -300.0, 100.0, -300.0 ), new Vector3D( -400.0, 100.0, -300.0 ) },
		new Vector3D[] { new Vector3D( -300.0, 100.0, -250.0 ), new Vector3D( -400.0, 100.0, -300.0 ), new Vector3D( -400.0, 100.0, -250.0 ) },
		new Vector3D[] { new Vector3D( -300.0, 0.0, -250.0 ), new Vector3D( -300.0, 0.0, -300.0 ), new Vector3D( -300.0, 100.0, -300.0 ) },
		new Vector3D[] { new Vector3D( -300.0, 0.0, -250.0 ), new Vector3D( -300.0, 100.0, -300.0 ), new Vector3D( -300.0, 100.0, -250.0 ) }
		) );
		assertSameMesh( expectedTriangles, povObject );

		List<String> expectedTextures = getTextureNames( abObject );
		List<PovTexture> actualTextures = povObject.getTextureList();
		assertEquals( expectedTextures.size(), actualTextures.size(), "Unexpected number of textures." );
		for ( int i = 0; i < expectedTextures.size(); i++ )
		{
			PovTexture actualTexture = actualTextures.get( i );
			assertEquals( expectedTextures.get( i ), actualTexture.getName(), "Unexpected texture[ " + i + " ]" );
		}
	}

	/**
	 * This method tests the {@link AbToPovConverter#convertLight3D} method.
	 *
	 * @throws Exception if the test fails.
	 */
	@Test
	void testLight3DToPov()
	throws Exception
	{
		var testModel = new AbPovTestModel();
		Light3D abObject = testModel.getLight3D();
		PovLight povObject = AbToPovConverter.convertLight3D( Matrix3D.getTranslation( 500.0, -500.0, 500.0 ), abObject );

		String expected =
		"light_source\n" +
		"{\n" +
		"\t<500.0,-500.0,500.0>\n" +
		"\tcolor <1.0,1.0,1.0>\n" +
		"\tfade_distance 100.0\n" +
		"\tfade_power 2\n" +
		"}\n";

		String actual = getWrittenOutput( povObject );

		assertEquals( expected, actual, "Light3D to pov conversion error" );
	}

	/**
	 * Get the path to the package directory.
	 *
	 * @return The path to the package directory.
	 */
	private static URL getTestDirectory()
	{
		Class<?> thisClass = TestAbToPovConverter.class;
		ClassLoader classLoader = thisClass.getClassLoader();
		Package thisPackage = thisClass.getPackage();
		String packageName = thisPackage.getName();
		String packageDirection = packageName.replace( '.', '/' ) + '/';
		URL result = classLoader.getResource( packageDirection );
		if ( result == null )
		{
			throw new AssertionError( "Can't find my own package directory: " + packageDirection );
		}
		return result;
	}

	/**
	 * Get the path to the test textures.
	 *
	 * @return The path to the test textures.
	 */
	private static String getTexturesDirectory()
	{
		try
		{
			var url = new URL( getTestDirectory(), "textures/" );
			assertEquals( "file", url.getProtocol(), "Should be file URL: " + url );
			var file = new File( url.toURI() );
			return file.getPath() + File.separator;
		}
		catch ( MalformedURLException | URISyntaxException e )
		{
			/* should not happen */
			throw new AssertionError( e );
		}
	}

	/**
	 * Asserts that the given mesh matches the given list of triangles.
	 *
	 * @param expected Vertex coordinates of the expected triangles.
	 * @param actual   Actual mesh.
	 */
	private static void assertSameMesh( List<Vector3D[]> expected, PovMesh2 actual )
	{
		List<PovVector> vertices = actual.getVertexVectors();

		List<PovMesh2.Triangle> unexpected = new ArrayList<>();
		List<Vector3D[]> missing = new ArrayList<>( expected );

		for ( PovMesh2.Triangle actualTriangle : actual.getTriangles() )
		{
			PovVector actualVertex1 = vertices.get( actualTriangle.vertexIndex1 );
			PovVector actualVertex2 = vertices.get( actualTriangle.vertexIndex2 );
			PovVector actualVertex3 = vertices.get( actualTriangle.vertexIndex3 );

			boolean found = false;
			for ( Iterator<Vector3D[]> iterator = missing.iterator(); iterator.hasNext(); )
			{
				Vector3D[] expectedTriangle = iterator.next();
				if ( isSameTriangle( expectedTriangle, actualVertex1, actualVertex2, actualVertex3 ) )
				{
					found = true;
					iterator.remove();
					break;
				}
			}

			if ( !found )
			{
				unexpected.add( actualTriangle );
			}
		}

		if ( !missing.isEmpty() || !unexpected.isEmpty() )
		{
			var message = new StringBuilder();
			message.append( "Meshes differ:\n" );

			message.append( "\tMissing triangles:\n" );
			for ( Vector3D[] triangle : missing )
			{
				message.append( "\t\t" );
				message.append( triangle[ 0 ].toFriendlyString() );
				message.append( ", " );
				message.append( triangle[ 1 ].toFriendlyString() );
				message.append( ", " );
				message.append( triangle[ 2 ].toFriendlyString() );
				message.append( '\n' );
			}

			message.append( "\tUnexpected  triangles:\n" );
			for ( PovMesh2.Triangle triangle : unexpected )
			{
				message.append( "\t\t" );
				message.append( vertices.get( triangle.vertexIndex1 ) );
				message.append( ", " );
				message.append( vertices.get( triangle.vertexIndex2 ) );
				message.append( ", " );
				message.append( vertices.get( triangle.vertexIndex3 ) );
				message.append( '\n' );
			}

			fail( message.toString() );
		}
	}

	/**
	 * Returns whether the given sets of vertex coordinates represent the same
	 * triangle. Both triangles must have the same winding to be equal, but the
	 * starting point may be different.
	 *
	 * @param expectedTriangle Vertex coordinates of the expected triangle.
	 * @param actualVertex1    Vertex coordinate 1 of the actual triangle.
	 * @param actualVertex2    Vertex coordinate 2 of the actual triangle.
	 * @param actualVertex3    Vertex coordinate 3 of the actual triangle.
	 *
	 * @return {@code true} if the triangles are the same.
	 */
	private static boolean isSameTriangle( Vector3D[] expectedTriangle, PovVector actualVertex1, PovVector actualVertex2, PovVector actualVertex3 )
	{
		return ( expectedTriangle[ 0 ].equals( actualVertex1.getX(), actualVertex1.getY(), actualVertex1.getZ() ) &&
		         expectedTriangle[ 1 ].equals( actualVertex2.getX(), actualVertex2.getY(), actualVertex2.getZ() ) &&
		         expectedTriangle[ 2 ].equals( actualVertex3.getX(), actualVertex3.getY(), actualVertex3.getZ() ) ) ||

		       ( expectedTriangle[ 1 ].equals( actualVertex1.getX(), actualVertex1.getY(), actualVertex1.getZ() ) &&
		         expectedTriangle[ 2 ].equals( actualVertex2.getX(), actualVertex2.getY(), actualVertex2.getZ() ) &&
		         expectedTriangle[ 0 ].equals( actualVertex3.getX(), actualVertex3.getY(), actualVertex3.getZ() ) ) ||

		       ( expectedTriangle[ 2 ].equals( actualVertex1.getX(), actualVertex1.getY(), actualVertex1.getZ() ) &&
		         expectedTriangle[ 0 ].equals( actualVertex2.getX(), actualVertex2.getY(), actualVertex2.getZ() ) &&
		         expectedTriangle[ 1 ].equals( actualVertex3.getX(), actualVertex3.getY(), actualVertex3.getZ() ) );
	}

	private static String getWrittenOutput( PovObject povObject )
	throws IOException
	{
		String actual;
		var stringWriter = new StringWriter();
		PovWriter povWriter = PovScene.getPovWriter( stringWriter, new ClassLoaderTextureLibrary( ClassLoader.getSystemClassLoader(), "." ) );
		povObject.write( povWriter );
		actual = stringWriter.toString();
		return actual;
	}

	private static List<String> getTextureNames( Object3D abObject )
	{
		List<String> expectedTextures = new ArrayList<>();
		for ( FaceGroup faceGroup : abObject.getFaceGroups() )
		{
			Appearance appearance = faceGroup.getAppearance();
			String name = getTextureName( appearance );
			if ( !expectedTextures.contains( name ) )
			{
				expectedTextures.add( name );
			}
		}
		return expectedTextures;
	}

	private static String getTextureName( Appearance appearance )
	{
		return "APPEARANCE_" + Integer.toHexString( System.identityHashCode( appearance ) );
	}
}
