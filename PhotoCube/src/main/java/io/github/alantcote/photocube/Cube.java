package io.github.alantcote.photocube;

import java.util.HashSet;

import javafx.scene.Group;
import javafx.scene.transform.Rotate;

public class Cube extends Group {

	// faces
	protected HashSet<CubeFace> cubeFaces = new HashSet<CubeFace>();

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

	public boolean isMemberCubeFace(CubeFace cubeFace) {
		return cubeFaces.contains(cubeFace);
	}

	/**
	 * Creates a single square face.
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

}
