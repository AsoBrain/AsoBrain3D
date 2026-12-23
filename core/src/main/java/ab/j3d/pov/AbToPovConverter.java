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

import java.util.*;

import ab.j3d.*;
import ab.j3d.appearance.*;
import ab.j3d.geom.*;
import ab.j3d.model.*;
import org.jetbrains.annotations.*;

/**
 * This class can be used to convert a 3D scene from {@code ab.j3d.model} into a
 * POV-Ray scene ({@link PovScene}).
 *
 * @author Rob Veneberg
 */
public class AbToPovConverter
{
	/**
	 * Variable that will hold the converted scene.
	 */
	private final @NotNull PovScene scene = new PovScene();

	/**
	 * Method to check if an {@link Object3D} contains multiple materials and/or
	 * maps.
	 *
	 * @param object The {@link Object3D} to inspect.
	 *
	 * @return {@code true} if the {@link Object3D} contains multiple materials
	 * and/or maps; {@code false} otherwise.
	 */
	private static boolean containsMultipleMaterialsOrMaps( @NotNull Object3D object )
	{
		boolean result = false;

		Appearance lastAppearance = null;

		for ( FaceGroup faceGroup : object.getFaceGroups() )
		{
			Appearance appearance = faceGroup.getAppearance();
			if ( appearance != null )
			{
				result = ( ( lastAppearance != null ) && !lastAppearance.equals( appearance ) ) || ( appearance.getColorMap() != null );
				lastAppearance = appearance;
				if ( result )
				{
					break;
				}
			}
		}

		return result;
	}

	/**
	 * Work horse of the converter. Takes a {@link Scene} and then converts all
	 * individual nodes. Objects with texture mapping and/or multiple textures and
	 * extruded objects are converted as {@link Object3D}'s.
	 *
	 * @param scene Scene containing the nodes.
	 *
	 * @return The resulting {@link PovScene} object.
	 */
	public @NotNull PovScene convert( @NotNull Scene scene )
	{
		PovScene povScene = this.scene;
		povScene.setAmbientLight( new PovVector( scene.getAmbientRed(), scene.getAmbientGreen(), scene.getAmbientBlue() ) );
		scene.walk( new ConvertingVisitor() );
		return povScene;
	}

	/**
	 * This method constructs a {@link PovBox} from a {@link Box3D} object.
	 *
	 * @param box The {@link Box3D} to be converted.
	 *
	 * @return The resulting {@link PovGeometry} object; {@code null} if the object
	 * did not produce any geometry.
	 */
	public @Nullable PovGeometry convertBox3D( @NotNull Box3D box )
	{
		PovGeometry result;

		if ( containsMultipleMaterialsOrMaps( box ) )
		{
			result = convertObject3D( box );
		}
		else
		{
			List<FaceGroup> faceGroups = box.getFaceGroups();
			FaceGroup faceGroup = faceGroups.get( 0 );
			Appearance appearance = faceGroup.getAppearance();
			if ( appearance != null )
			{
				String name = ( box.getTag() != null ) ? String.valueOf( box.getTag() ) : null;
				Vector3D v1 = Vector3D.ZERO;
				Vector3D v2 = v1.plus( box.getDX(), box.getDY(), box.getDZ() );
				PovTexture texture = convertMaterialToPovTexture( appearance );

				result = new PovBox( name, v1, v2, texture );
			}
			else
			{
				result = null;
			}
		}

		return result;
	}

	/**
	 * This method constructs a {@link PovCylinder} from a {@link Cone3D} object.
	 *
	 * @param cone The {@link Cone3D} to be converted.
	 *
	 * @return The resulting {@link PovGeometry} object; {@code null} if the object
	 * did not produce any geometry.
	 */
	public @Nullable PovGeometry convertCone3D( @NotNull Cone3D cone )
	{
		PovGeometry result;

		if ( containsMultipleMaterialsOrMaps( cone ) )
		{
			result = convertObject3D( cone );
		}
		else
		{
			List<FaceGroup> faceGroups = cone.getFaceGroups();
			FaceGroup faceGroup = faceGroups.get( 0 );
			Appearance appearance = faceGroup.getAppearance();
			if ( appearance != null )
			{
				String name = ( cone.getTag() != null ) ? String.valueOf( cone.getTag() ) : null;
				PovTexture texture = convertMaterialToPovTexture( appearance );

				result = new PovCylinder( name, 0.0, 0.0, 0.0, cone.height, cone.radiusBottom, cone.radiusTop, texture );
			}
			else
			{
				result = null;
			}
		}

		return result;
	}

	/**
	 * This method constructs a {@link PovCylinder} from a {@link Cylinder3D}
	 * object.
	 *
	 * @param cylinder The {@link Cylinder3D} to be converted.
	 *
	 * @return The resulting {@link PovGeometry} object; {@code null} if the object
	 * did not produce any geometry.
	 */
	public @Nullable PovGeometry convertCylinder3D( @NotNull Cylinder3D cylinder )
	{
		PovGeometry result;

		if ( containsMultipleMaterialsOrMaps( cylinder ) )
		{
			result = convertObject3D( cylinder );
		}
		else
		{
			List<FaceGroup> faceGroups = cylinder.getFaceGroups();
			FaceGroup faceGroup = faceGroups.get( 0 );
			Appearance appearance = faceGroup.getAppearance();
			if ( appearance != null )
			{
				String name = ( cylinder.getTag() != null ) ? String.valueOf( cylinder.getTag() ) : null;
				PovTexture texture = convertMaterialToPovTexture( appearance );

				result = new PovCylinder( name, 0.0, 0.0, 0.0, cylinder.getHeight(), cylinder.getRadius(), cylinder.getRadius(), texture );
			}
			else
			{
				result = null;
			}
		}

		return result;
	}

	/**
	 * This method converts a {@link Light3D} object to a {@link PovLight} object.
	 *
	 * @param transform Transform to apply to node.
	 * @param light     The {@link Light3D} object to be converted.
	 *
	 * @return The resulting {@link PovLight} object.
	 */
	public static @NotNull PovLight convertLight3D( @NotNull Matrix3D transform, @NotNull Light3D light )
	{
		String name = ( light.getTag() != null ) ? String.valueOf( light.getTag() ) : null;

		var color = new PovVector( light.getDiffuseRed(), light.getDiffuseGreen(), light.getDiffuseBlue() );
		var result = new PovLight( name, transform.xo, transform.yo, transform.zo, color, true );

		if ( light instanceof DirectionalLight3D )
		{
			/*
			 * NOTE: Directional lights are not attenuated.
			 */
			DirectionalLight3D directionalLight = (DirectionalLight3D)light;
			Vector3D pointAt = transform.transform( directionalLight.getDirection() );

			result.setPointAt( new PovVector( pointAt ) );
			result.setParallel( true );
		}
		else
		{
			if ( light instanceof SpotLight3D )
			{
				SpotLight3D spotLight = (SpotLight3D)light;
				Vector3D pointAt = transform.transform( spotLight.getDirection() );

				result.setSpotlight( true );
				result.setPointAt( new PovVector( pointAt ) );
				result.setFallOff( spotLight.getSpreadAngle() );
				result.setRadius( spotLight.getSpreadAngle() );
				result.setTightness( spotLight.getConcentration() / 128.0 * 100.0 );
			}
			// else: regular point light

			if ( !( light.getFullIntensityDistance() > 0.0f ) ) // May be NaN!
			{
				// Light definition is incompatible with POV. Don't fade.
				result.setFadePower( PovLight.FADE_NONE );
			}
			else if ( light.getQuadraticAttenuation() > 0.0f )
			{
				result.setFadeDistance( light.getFullIntensityDistance() );
				result.setFadePower( PovLight.FADE_QUADRATIC );
			}
			else if ( light.getLinearAttenuation() > 0.0f )
			{
				result.setFadeDistance( light.getFullIntensityDistance() );
				result.setFadePower( PovLight.FADE_LINEAR );
			}
			else
			{
				result.setFadePower( PovLight.FADE_NONE );
			}
		}

		return result;
	}

	/**
	 * This method converts an {@link Object3D} to a {@link PovMesh2}. All faces
	 * are converted to one or more mesh triangles and the face textures are
	 * uv-mapped to the triangles. For every triangle the first vertex is the same
	 * (a {@link Face3D} is always convex).
	 * <pre>
	 *  0  _________ 1
	 *    |\        |
	 *    | \       |
	 *    |  \      |
	 *    |   \     |
	 *    |    \    |
	 *    |     \   |
	 *    |      \  |
	 *    |       \ |
	 *  3 |________\| 2
	 *
	 * </pre>
	 * Triangle 1: ( 0, 1, 2 )<br> Triangle 2: ( 0, 2, 3 )
	 *
	 * @param object The {@link Object3D} to be converted.
	 *
	 * @return The resulting {@link PovMesh2} object; {@code null} if the object
	 * did not produce any geometry.
	 */
	public @Nullable PovMesh2 convertObject3D( @NotNull Object3D object )
	{
		PovMesh2 result = null;

		boolean hasFaces = false;

		for ( FaceGroup faceGroup : object.getFaceGroups() )
		{
			if ( faceGroup.getAppearance() != null )
			{
				for ( Face3D face : faceGroup.getFaces() )
				{
					Tessellation tessellation = face.getTessellation();
					Collection<TessellationPrimitive> primitives = tessellation.getPrimitives();
					if ( !primitives.isEmpty() )
					{
						hasFaces = true;
						break;
					}
				}
			}
		}

		if ( hasFaces )
		{
			hasFaces = false;
			var mesh = new PovMesh2( ( object.getTag() != null ) ? String.valueOf( object.getTag() ) : null );

			List<Vector3D> vertexCoordinates = object.getVertexCoordinates();

			List<PovVector> vertexVectors = new ArrayList<>( vertexCoordinates.size() );
			for ( Vector3D point : vertexCoordinates )
			{
				vertexVectors.add( new PovVector( point ) );
			}

			mesh.setVertexVectors( vertexVectors );

			int textureIndex = 0;
			boolean uvMapping = false;

			Appearance lastAppearance = null;

			for ( FaceGroup faceGroup : object.getFaceGroups() )
			{
				Appearance appearance = faceGroup.getAppearance();
				if ( appearance != null )
				{
					boolean smooth = faceGroup.isSmooth();

					/*
					 * Convert material.
					 */
					if ( appearance != lastAppearance )
					{
						uvMapping = ( appearance.getColorMap() != null );
						textureIndex = mesh.getOrAddTextureIndex( convertMaterialToPovTexture( appearance ) );
						lastAppearance = appearance;
					}

					for ( Face3D face : faceGroup.getFaces() )
					{
						/*
						 * Add triangles.
						 */
						Tessellation tessellation = face.getTessellation();
						for ( TessellationPrimitive primitive : tessellation.getPrimitives() )
						{
							int[] triangles = primitive.getTriangles();
							for ( int j = 0; j < triangles.length; j += 3 )
							{
								Vertex3D vertex0 = face.getVertex( triangles[ j ] );
								int v1 = vertex0.vertexCoordinateIndex;
								int vn1 = smooth ? mesh.getOrAddNormalVectorIndex( new PovVector( face.getVertexNormal( triangles[ j ] ) ) ) : 0;
								int uv1 = uvMapping ? mesh.getOrAddUvVectorIndex( new PovVector( vertex0.colorMapU, vertex0.colorMapV, 0.0 ) ) : -1;

								Vertex3D vertex1 = face.getVertex( triangles[ j + 1 ] );
								int v2 = vertex1.vertexCoordinateIndex;
								int vn2 = smooth ? mesh.getOrAddNormalVectorIndex( new PovVector( face.getVertexNormal( triangles[ j + 1 ] ) ) ) : 0;
								int uv2 = uvMapping ? mesh.getOrAddUvVectorIndex( new PovVector( vertex1.colorMapU, vertex1.colorMapV, 0.0 ) ) : -1;

								Vertex3D vertex2 = face.getVertex( triangles[ j + 2 ] );
								int v3 = vertex2.vertexCoordinateIndex;
								int vn3 = smooth ? mesh.getOrAddNormalVectorIndex( new PovVector( face.getVertexNormal( triangles[ j + 2 ] ) ) ) : 0;
								int uv3 = uvMapping ? mesh.getOrAddUvVectorIndex( new PovVector( vertex2.colorMapU, vertex2.colorMapV, 0.0 ) ) : -1;

								mesh.addTriangle( v1, uv1, vn1, v2, uv2, vn2, v3, uv3, vn3, textureIndex );
								hasFaces = true;
							}
						}
					}
				}
			}

			if ( hasFaces )
			{
				result = mesh;
			}
		}

		return result;
	}

	/**
	 * This method constructs a {@link PovSphere} from a {@link Sphere3D} object.
	 *
	 * @param sphere The {@link Sphere3D} to be converted.
	 *
	 * @return The resulting {@link PovGeometry} object; {@code null} if the object
	 * did not produce any geometry.
	 */
	public @Nullable PovGeometry convertSphere3D( @NotNull Sphere3D sphere )
	{
		PovGeometry result;

		if ( containsMultipleMaterialsOrMaps( sphere ) )
		{
			result = convertObject3D( sphere );
		}
		else
		{
			List<FaceGroup> faceGroups = sphere.getFaceGroups();
			FaceGroup faceGroup = faceGroups.get( 0 );
			Appearance appearance = faceGroup.getAppearance();
			if ( appearance != null )
			{
				PovTexture texture = convertMaterialToPovTexture( appearance );
				result = new PovSphere( ( sphere.getTag() != null ) ? String.valueOf( sphere.getTag() ) : null, Vector3D.ZERO, sphere.getRadius(), texture );
			}
			else
			{
				result = null;
			}
		}

		return result;
	}

	/**
	 * Convert a {@link Appearance} to a {@link PovTexture} object.
	 *
	 * @param appearance The {@link Appearance} object to convert.
	 *
	 * @return The resulting {@link PovTexture}.
	 */
	private @NotNull PovTexture convertMaterialToPovTexture( @NotNull Appearance appearance )
	{
		String textureName = PovTexture.getName( appearance );

		PovTexture result = scene.getTexture( textureName );
		if ( result == null )
		{
			var newTexture = new PovTexture( appearance );
//			newTexture.setReflection( 0.05 );
			newTexture.setDeclared();
			scene.addTexture( textureName, newTexture );
			result = newTexture;
		}

		return result;
	}

	/**
	 * This {@link Node3DTreeWalker} calls conversion methods for all convertible
	 * {@link Node3D} instances it encounters.
	 */
	private class ConvertingVisitor
	implements Node3DVisitor
	{
		/**
		 * Keeps track of previously declared objects.
		 */
		private final Map<Node3D, String> declaredNodes = new HashMap<>();

		public boolean visitNode( @NotNull Node3DPath path )
		{
			Node3D node = path.getNode();

			if ( node instanceof Light3D )
			{
				scene.add( convertLight3D( path.getTransform(), (Light3D)node ) );
			}
			else
			{
				String name = declaredNodes.computeIfAbsent( node, n -> {
					String result = null;

					PovGeometry geometry = null;
					if ( node instanceof Box3D )
					{
						geometry = convertBox3D( (Box3D)node );
					}
					else if ( node instanceof Cone3D )
					{
						geometry = convertCone3D( (Cone3D)node );
					}
					else if ( node instanceof Cylinder3D )
					{
						geometry = convertCylinder3D( (Cylinder3D)node );
					}
					else if ( node instanceof Sphere3D )
					{
						geometry = convertSphere3D( (Sphere3D)node );
					}
					else if ( node instanceof Object3D )
					{
						geometry = convertObject3D( (Object3D)node );
					}

					if ( geometry != null )
					{
						result = "geometry" + declaredNodes.size();
						geometry.setName( result );
						scene.declare( geometry );
					}

					return result;
				} );

				if ( name != null )
				{
					var object = new PovDeclared( name );
					object.setTransform( new PovMatrix( path.getTransform() ) );
					scene.add( object );
				}
			}

			return true;
		}
	}
}
