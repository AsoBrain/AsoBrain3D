/*
 * AsoBrain 3D Toolkit
 * Copyright (C) 1999-2017 Peter S. Heijnen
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
package ab.j3d.loader;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import java.util.*;
import javax.xml.datatype.*;
import javax.xml.parsers.*;
import org.w3c.dom.*;

import ab.j3d.*;
import ab.j3d.appearance.*;
import ab.j3d.geom.*;
import ab.j3d.model.*;

/**
 * Unit test for {@link ColladaWriter}.
 *
 * @author G. Meinders
 */
class TestColladaWriter
{
	/**
	 * Name of this class.
	 */
	private static final String CLASS_NAME = TestColladaWriter.class.getName();

	/**
	 * Tests that a COLLADA file can be written for a simple scene.
	 *
	 * @throws Exception if the test fails.
	 */
	@Test
	void testWrite()
	throws Exception
	{
		System.out.println( CLASS_NAME + ".testWrite()" );

		final Scene scene = new Scene( Scene.M );
		final UVMap aluUVMap = new BoxUVMap( Scene.M );

		final Cylinder3D cylinder = new Cylinder3D( 1.0, 0.5, 8, BasicAppearances.RED, null, true, BasicAppearances.GREEN, null, BasicAppearances.BLUE, null, false );
		scene.addContentNode( "cylinder", Matrix3D.getTranslation( 0.0, 2.0, 0.0 ), cylinder );

		final Sphere3D sphere = new Sphere3D( 0.5, 8, 8, BasicAppearances.ORANGE );
		scene.addContentNode( "sphere", Matrix3D.getTranslation( 2.0, 0.0, 0.5 ), sphere );

		final Box3D cube = new Box3D( 1.0, 1.0, 1.0, BasicAppearances.CYAN, null, BasicAppearances.WHITE, null, BasicAppearances.ALU_PLATE, aluUVMap, BasicAppearances.ALU_PLATE, aluUVMap, BasicAppearances.MAGENTA, aluUVMap, BasicAppearances.ALU_PLATE, aluUVMap );
		scene.addContentNode( "cube", Matrix3D.getTransform( 0.0, 45.0, 45.0, 0.0, 0.0, 0.0 ), cube );

		scene.setAmbient( 0.2f );
		final Matrix3D lightTransform = Matrix3D.getTransform( 45, 0, 90, 0, -2, 4 );

		final SpotLight3D light = new SpotLight3D( Vector3D.POSITIVE_X_AXIS, 32 );
		light.setIntensity( 20, 15, 10 );
		light.setConcentration( 0.5f );

		final Matrix3D lightDirectionTransform = Matrix3D.getPlaneTransform( Vector3D.ZERO, light.getDirection().inverse(), true );
		final Matrix3D combinedLightTransform = lightDirectionTransform.multiply( lightTransform );

		scene.addContentNode( "light", lightTransform, light );
		scene.addContentNode( "lightbulb", combinedLightTransform, new Cone3D( 0.4, 0.2, 0, 16, BasicAppearances.YELLOW, null, true, BasicAppearances.YELLOW, null, BasicAppearances.YELLOW, null, false ) );

		final ColladaWriter writer = new ColladaWriter( scene );
		final ByteArrayOutputStream out = new ByteArrayOutputStream();
		try
		{
			writer.write( out );
		}
		finally
		{
			out.close();
		}

		try ( var expected = TestColladaWriter.class.getResourceAsStream( "TestColladaWriter-testWrite.dae" ) )
		{
			assertXmlEquals( parse( expected ), parse( new ByteArrayInputStream( out.toByteArray() ) ), "" );
		}
	}

	private static Element parse( InputStream in )
	throws Exception
	{
		var factory = DocumentBuilderFactory.newInstance();
		factory.setNamespaceAware( true );
		var document = factory.newDocumentBuilder().parse( in );
		document.normalizeDocument();
		return document.getDocumentElement();
	}

	/**
	 * Compares elements, their attributes and their content. Numbers may differ
	 * in the last digits, which depends on the Java version.
	 */
	private static void assertXmlEquals( Element expected, Element actual, String parentPath )
	{
		var path = parentPath + '/' + expected.getTagName();
		assertEquals( expected.getTagName(), actual.getTagName(), path );
		assertEquals( attributes( expected ), attributes( actual ), path );

		var expectedChildren = childElements( expected );
		var actualChildren = childElements( actual );
		assertEquals( expectedChildren.size(), actualChildren.size(), path );

		if ( isDateTimePlaceholder( expected ) )
		{
			assertDoesNotThrow( () -> DatatypeFactory.newInstance().newXMLGregorianCalendar( actual.getTextContent() ), path );
		}
		else if ( expectedChildren.isEmpty() )
		{
			var expectedTokens = expected.getTextContent().strip().split( "\\s+" );
			var actualTokens = actual.getTextContent().strip().split( "\\s+" );
			assertEquals( expectedTokens.length, actualTokens.length, path );
			for ( var i = 0; i < expectedTokens.length; i++ )
			{
				assertTokenEquals( expectedTokens[ i ], actualTokens[ i ], path );
			}
		}
		else
		{
			for ( var i = 0; i < expectedChildren.size(); i++ )
			{
				assertXmlEquals( expectedChildren.get( i ), actualChildren.get( i ), path );
			}
		}
	}

	/**
	 * The expected file uses {@code <?unit-test validate type="dateTime"?>} for
	 * values that differ per run.
	 */
	private static boolean isDateTimePlaceholder( Element element )
	{
		return element.getFirstChild() instanceof ProcessingInstruction instruction
		       && "unit-test".equals( instruction.getTarget() )
		       && instruction.getData().contains( "dateTime" );
	}

	private static void assertTokenEquals( String expected, String actual, String path )
	{
		if ( !expected.equals( actual ) )
		{
			assertEquals( Double.parseDouble( expected ), Double.parseDouble( actual ), 1.0e-12, path );
		}
	}

	private static Map<String, String> attributes( Element element )
	{
		var result = new TreeMap<String, String>();
		var attributes = element.getAttributes();
		for ( var i = 0; i < attributes.getLength(); i++ )
		{
			result.put( attributes.item( i ).getNodeName(), attributes.item( i ).getNodeValue() );
		}
		return result;
	}

	private static List<Element> childElements( Element element )
	{
		var result = new ArrayList<Element>();
		for ( var child = element.getFirstChild(); child != null; child = child.getNextSibling() )
		{
			if ( child instanceof Element childElement )
			{
				result.add( childElement );
			}
		}
		return result;
	}
}
