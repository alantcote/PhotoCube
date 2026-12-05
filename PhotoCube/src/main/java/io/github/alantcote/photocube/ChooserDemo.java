/**
 * 
 */
package io.github.alantcote.photocube;

import java.io.IOException;

import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

/**
 * 
 */
public class ChooserDemo extends Application {

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		launch(args);
	}

	@Override
	public void start(Stage stage) throws Exception {
		FXMLLoader fxmlLoader = new FXMLLoader(ChooserDemo.class.getResource(
				"/fxml/ImageChooser.fxml"));

		Scene scene = fxmlLoader.load();
//		 System.out.println("hierarchy.getClass() == " + hierarchy.getClass());

		stage.setScene(scene);
		stage.setTitle("Image Directories Chooser");

		// There should be a parent window.
//		stage.initOwner(null);

		ImageChooserController controller = fxmlLoader.getController();
		Button okButton = controller.getOkButton();

		// hook up okButton to do what will be needed
		okButton.setOnAction(e -> {
			if (e instanceof ActionEvent) {
				System.out.println("okButton clicked!");

				if (stage.isShowing()) {
					stage.close();
				}
			}
		});

		// There should be a parent window, so showAndWait would work.
		stage.show();

		// harvest the choices

//		 System.exit(0);
	}

	/**
	 * Create a new {@link Parent} by loading fxml.
	 * 
	 * @param fxml the fxml to load.
	 * @return the new object.
	 * @throws IOException if any is thrown by the underlying code.
	 */
	protected Parent loadFXML(String fxml) throws IOException {
		FXMLLoader fxmlLoader = new FXMLLoader(ChooserDemo.class.getResource("/fxml/" + fxml + ".fxml"));
		return fxmlLoader.load();
	}

}
