package io.github.alantcote.photocube;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;

/**
 * An object created by the FXML loader to contain scene graph info.
 */
public class ImageDisplayController {

	/**
	 * The BorderPane.
	 */
    @FXML
    private BorderPane borderPane;

	/**
	 * The ImageView.
	 */
    @FXML
    private ImageView imageView;

	/**
	 * The Label to display the pathname.
	 */
    @FXML
    private Label pathnameLabel;

	/**
	 * The Scene.
	 */
	@FXML
    private Scene scene;

	/**
	 * @return the borderPane
	 */
	public BorderPane getBorderPane() {
		return borderPane;
	}

	/**
	 * @return the imageView
	 */
	public ImageView getImageView() {
		return imageView;
	}

	/**
	 * @return the pathnameLabel
	 */
	public Label getPathnameLabel() {
		return pathnameLabel;
	}

	/**
	 * @return the scene
	 */
	public Scene getScene() {
		return scene;
	}

    /*
     * Finish initializing when the FXML has been loaded.
     */
    public void initialize() {
        assert borderPane != null :
        	"fx:id=\"borderPane\" was not injected: check your FXML file 'ImageChooser.fxml'.";
        assert pathnameLabel != null :
        	"fx:id=\"pathnameLabel\" was not injected: check your FXML file 'ImageChooser.fxml'.";
        assert scene != null :
        	"fx:id=\"scene : scene\" was not injected: check your FXML file 'ImageChooser.fxml'.";
    }

	/**
	 * @param imageView the imageView to set
	 */
	public void setImageView(ImageView imageView) {
		this.imageView = imageView;
	}
    
}
