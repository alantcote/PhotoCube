package io.github.alantcote.photocube;

import javafx.scene.shape.MeshView;
import javafx.scene.shape.TriangleMesh;

public class CubeFace extends MeshView {
	
	protected String name = "?";
	
	public CubeFace(double size, String name) {
        TriangleMesh mesh = new TriangleMesh();
        
        this.name = name;

        float s = (float) (size / 2);

        // 4 points of the square
        mesh.getPoints().addAll(
                -s, -s, 0,   // 0
                 s, -s, 0,   // 1
                 s,  s, 0,   // 2
                -s,  s, 0    // 3
        );

        // Texture coordinates (0,0) top-left → (1,1) bottom-right
        mesh.getTexCoords().addAll(
                0, 0,   // 0
                0, 1,   // 1
                1, 1,   // 2
                1, 0    // 3
        );

        // Two triangles
        mesh.getFaces().addAll(
                0, 0, 1, 1, 2, 2,   // triangle 1
                0, 0, 2, 2, 3, 3    // triangle 2
        );
    	
    	setMesh(mesh);
	}

	/**
	 * @return the name
	 */
	public String getName() {
		return name;
	}

	/**
	 * @param name the name to set
	 */
	public void setName(String name) {
		this.name = name;
	}

}
