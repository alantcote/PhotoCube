package io.github.alantcote.photocube;

import io.github.alantcote.fxutilities.javafx.scene.control.PathTreeItem;
import io.github.alantcote.fxutilities.javafx.scene.control.PathTreeView;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TreeView;
import javafx.scene.layout.BorderPane;

/**
 * An object created by the FXML loader to contain scene graph information.
 */
public class ImageChooserController {

	/*
	 * The BorderPane that wraps most of the scene.
	 */
    @FXML
    protected BorderPane borderPane;

	/*
	 * The Scene at the top level of the Node tree.
	 */
    @FXML
    protected Scene chooserScene;

    /*
     * The TreeView that can be used to select directories.
     */
    @FXML
    protected TreeView<?> dirChooserTree;

    /*
     * The button to be pressed when all desired directories have been selected.
     */
    @FXML
    protected Button okButton;
    
    /**
     * Get the directory chooser tree view.
     * @return The tree view.
     */
    public TreeView<?> getDirChooserTree() {
		return dirChooserTree;
	}

    /**
     * Get the OK button.
     * @return The OK button.
     */
	public Button getOkButton() {
		return okButton;
	}

	/*
     * Finish initializing when the FXML has been loaded.
     */
    public void initialize() {
        assert borderPane != null :
        	"fx:id=\"borderPane\" was not injected: check your FXML file 'ImageChooser.fxml'.";
        assert dirChooserTree != null :
        	"fx:id=\"dirChooserTree\" was not injected: check your FXML file 'ImageChooser.fxml'.";
        assert okButton != null :
        	"fx:id=\"okButton\" was not injected: check your FXML file 'ImageChooser.fxml'.";

        // install a custom TreeView into the UI hierarchy
		PathTreeItem rootPathTreeItem = new PathTreeItem(null, chooserScene);

		dirChooserTree = new PathTreeView(rootPathTreeItem);
		dirChooserTree.getSelectionModel().setSelectionMode(
				SelectionMode.MULTIPLE);
		
		borderPane.setCenter(dirChooserTree);
    }
    
}
