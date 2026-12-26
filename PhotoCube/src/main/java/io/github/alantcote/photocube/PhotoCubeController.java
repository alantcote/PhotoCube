/**
 * Sample Skeleton for 'PhotoCube.fxml' Controller Class
 */

package io.github.alantcote.photocube;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.scene.AmbientLight;
import javafx.scene.Group;
import javafx.scene.PerspectiveCamera;
import javafx.scene.PointLight;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Box;

public class PhotoCubeController {

    @FXML // fx:id="ambientLight"
    private AmbientLight ambientLight; // Value injected by FXMLLoader

    @FXML // fx:id="cube"
    private Box cube; // Value injected by FXMLLoader

    @FXML // fx:id="imageChooserButton"
    private Button imageChooserButton; // Value injected by FXMLLoader

    @FXML // URL location of the FXML file that was given to the FXMLLoader
    private URL location;

    @FXML
    private BorderPane outerBorderPane; // Value injected by FXMLLoader

	@FXML // fx:id="perspectiveCamera"
    private PerspectiveCamera perspectiveCamera; // Value injected by FXMLLoader

	@FXML // fx:id="pointLight"
    private PointLight pointLight; // Value injected by FXMLLoader
    
    @FXML // ResourceBundle that was given to the FXMLLoader
    private ResourceBundle resources;

	@FXML // fx:id="root3D"
    private Group root3D; // Value injected by FXMLLoader

	@FXML // fx:id="rotateButton"
    private Button rotateButton; // Value injected by FXMLLoader

	@FXML // fx:id="scene"
    private Scene scene; // Value injected by FXMLLoader

	@FXML // fx:id="secsPerRevHBox"
    private HBox secsPerRevHBox; // Value injected by FXMLLoader

	@FXML // fx:id="secsPerRevLabel"
    private Label secsPerRevLabel; // Value injected by FXMLLoader

	@FXML // fx:id="secsPerRevSlider"
    private Slider secsPerRevSlider; // Value injected by FXMLLoader

    @FXML // fx:id="stopRotationButton"
    private Button stopRotationButton; // Value injected by FXMLLoader

    /**
	 * @return the ambientLight
	 */
	public AmbientLight getAmbientLight() {
		return ambientLight;
	}

    /**
	 * @return the cube
	 */
	public Box getCube() {
		return cube;
	}

    /**
	 * @return the imageChooserButton
	 */
	public Button getImageChooserButton() {
		return imageChooserButton;
	}

    /**
	 * @return the outerBorderPane
	 */
	public BorderPane getOuterBorderPane() {
		return outerBorderPane;
	}

    /**
	 * @return the perspectiveCamera
	 */
	public PerspectiveCamera getPerspectiveCamera() {
		return perspectiveCamera;
	}

    /**
	 * @return the pointLight
	 */
	public PointLight getPointLight() {
		return pointLight;
	}

    /**
	 * @return the root3D
	 */
	public Group getRoot3D() {
		return root3D;
	}

    /**
	 * @return the rotateButton
	 */
	public Button getRotateButton() {
		return rotateButton;
	}

    /**
	 * @return the scene
	 */
	public Scene getScene() {
		return scene;
	}

	/**
	 * @return the secsPerRevSlider
	 */
	public Slider getSecsPerRevSlider() {
		return secsPerRevSlider;
	}

	/**
	 * @return the stopRotationButton
	 */
	public Button getStopRotationButton() {
		return stopRotationButton;
	}

	/**
	 * Finish setting up the scene graph.
	 */
	@FXML // This method is called by the FXMLLoader when initialization is complete
    void initialize() {
        assert ambientLight != null : "fx:id=\"ambientLight\" was not injected: check your FXML file 'PhotoCube.fxml'.";
        assert cube != null : "fx:id=\"cube\" was not injected: check your FXML file 'PhotoCube.fxml'.";
        assert imageChooserButton != null : "fx:id=\"imageChooserButton\" was not injected: check your FXML file 'PhotoCube.fxml'.";
        assert perspectiveCamera != null : "fx:id=\"perspectiveCamera\" was not injected: check your FXML file 'PhotoCube.fxml'.";
        assert pointLight != null : "fx:id=\"pointLight\" was not injected: check your FXML file 'PhotoCube.fxml'.";
        assert root3D != null : "fx:id=\"root3D\" was not injected: check your FXML file 'PhotoCube.fxml'.";
        assert rotateButton != null : "fx:id=\"rotateButton\" was not injected: check your FXML file 'PhotoCube.fxml'.";
        assert scene != null : "fx:id=\"scene\" was not injected: check your FXML file 'PhotoCube.fxml'.";
        assert secsPerRevHBox != null : "fx:id=\"secsPerRevHBox\" was not injected: check your FXML file 'PhotoCube.fxml'.";
        assert secsPerRevLabel != null : "fx:id=\"secsPerRevLabel\" was not injected: check your FXML file 'PhotoCube.fxml'.";
        assert secsPerRevSlider != null : "fx:id=\"secsPerRevSlider\" was not injected: check your FXML file 'PhotoCube.fxml'.";
        assert stopRotationButton != null : "fx:id=\"stopRotationButton\" was not injected: check your FXML file 'PhotoCube.fxml'.";

    }

	/**
	 * @param ambientLight the ambientLight to set
	 */
	public void setAmbientLight(AmbientLight ambientLight) {
		this.ambientLight = ambientLight;
	}

	/**
	 * @param perspectiveCamera the perspectiveCamera to set
	 */
	public void setPerspectiveCamera(PerspectiveCamera perspectiveCamera) {
		this.perspectiveCamera = perspectiveCamera;
	}

	/**
	 * @param pointLight the pointLight to set
	 */
	public void setPointLight(PointLight pointLight) {
		this.pointLight = pointLight;
	}

}
