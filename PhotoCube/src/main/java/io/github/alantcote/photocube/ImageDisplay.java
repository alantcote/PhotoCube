
package io.github.alantcote.photocube;

import java.io.IOException;
import java.nio.file.Path;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Manager for a modal window to display an image and its pathname.
 */
public class ImageDisplay {

	/**
	 * The border pane..
	 */
	protected BorderPane borderPane;
	
	/**
	 * The image display controller.
	 */
	protected ImageDisplayController imageDisplayController;
	
	/**
	 * The parent stage.
	 */
	protected Stage parentStage;

	/**
	 * The pathname label.
	 */
	protected Label pathnameLabel;

	/**
	 * The scene.
	 */
	protected Scene scene;

	/**
	 * The window.
	 */
	protected Stage stage = new Stage();
	
	/**
	 * Construct a new object.
	 * @throws IOException if the underlying plumbing throws one.
	 */
	public ImageDisplay(Stage parentStage) throws IOException {

        assert parentStage != null :
        	"Parameter \"parentStage\" cannot be null.";
        
        this.parentStage = parentStage;
        
        scene = loadScene();
        
        stage.setTitle("Image Display");
        stage.setMinHeight(650);
        stage.setMinWidth(650);
        stage.setScene(scene);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(parentStage);
	}

	/**
	 * Load the scene from the FXML file.
	 * @return the scene.
	 * @throws IOException if the underlying plumbing throws one.
	 */
	protected Scene loadScene() throws IOException {
		FXMLLoader fxmlLoader = new FXMLLoader(
				ImageDisplay.class.getResource("/fxml/ImageDisplay.fxml"));

		Scene scene = fxmlLoader.load();

		imageDisplayController = fxmlLoader.getController();

		borderPane = imageDisplayController.getBorderPane();
		pathnameLabel = imageDisplayController.getPathnameLabel();

		return scene;
	}
	
	/**
	 * Show the stage (modal) and wait for the user to close it.
	 * @param imagePath the Path of the image to show.
	 */
	public void showAndWait(Path imagePath) {
		Image image = new Image(imagePath.toUri().toString(),
				600, 600, true, true, false);
		ImageView imageView = new ImageView(image);
		
		pathnameLabel.setText(imagePath.toString());
		borderPane.setCenter(imageView);
		
		stage.showAndWait();
	}

}
