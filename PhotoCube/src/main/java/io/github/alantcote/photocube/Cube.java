package io.github.alantcote.photocube;

import java.util.HashSet;

import javafx.scene.Group;
import javafx.scene.transform.Rotate;

/**
 * A 3D cube display that supports a separate texture on each face.
 */
public class Cube extends Group {

	/**
	 * The faces of the cube.
	 */
	protected HashSet<CubeFace> cubeFaces = new HashSet<CubeFace>();

	/**
	 * Construct a new object.
	 * @param size The length of each edge of the cube.
	 */
	public Cube(double size) {
		super();

		double half = size / 2;

		// Front face (+Z)
		getChildren().add(createFace(size, "Front", 0, 0, half, 0, 0, 0));

		// Back face (-Z)
		getChildren().add(createFace(size, "Back", 0, 0, -half, 0, 180, 0));

		// Left face (-X)
		getChildren().add(createFace(size, "Left", -half, 0, 0, 0, -90, 0));

		// Right face (+X)
		getChildren().add(createFace(size, "Right", half, 0, 0, 0, 90, 0));

		// Top face (+Y)
		getChildren().add(createFace(size, "Top", 0, -half, 0, 90, 0, 0));

		// Bottom face (-Y)
		getChildren().add(createFace(size, "Bottom", 0, half, 0, -90, 0, 0));
	}

	/**
	 * Create a single square cube face.
	 * @param size The height and width of the face.
	 * @param faceName A name for the face.
	 * @param x The X coordinate of the face's origin.
	 * @param y The Y coordinate of the face's origin.
	 * @param z The Z coordinate of the face's origin.
	 * @param rotX Rotation about the X axis.
	 * @param rotY Rotation about the Y axis.
	 * @param rotZ Rotation about the Z axis.
	 * @return The cube face.
	 */
	protected CubeFace createFace(double size, String faceName, double x, double y, double z, double rotX, double rotY, double rotZ) {
		CubeFace face = new CubeFace(size, faceName);

		// Position and rotate the face
		face.setTranslateX(x);
		face.setTranslateY(y);
		face.setTranslateZ(z);

		if (rotX != 0)
			face.getTransforms().add(new Rotate(rotX, Rotate.X_AXIS));
		if (rotY != 0)
			face.getTransforms().add(new Rotate(rotY, Rotate.Y_AXIS));
		if (rotZ != 0)
			face.getTransforms().add(new Rotate(rotZ, Rotate.Z_AXIS));

		// keep track of this object's faces
		cubeFaces.add(face);

		return face;
	}

	/**
	 * Find out whether a given cube face is a face of this cube.
	 * @param cubeFace A candidate face.
	 * @return True iff the candidate is a face of this cube.
	 */
	public boolean isMemberCubeFace(CubeFace cubeFace) {
		return cubeFaces.contains(cubeFace);
	}

}
