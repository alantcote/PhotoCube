package io.github.alantcote.photocube;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedList;

import io.github.alantcote.fxutilities.javafx.scene.control.PathTreeItem;
import io.github.alantcote.fxutilities.javafx.scene.control.PathTreeView;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.MultipleSelectionModel;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TreeItem;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * This class displays a dialog wherein the user may select multiple search
 * directories (the dialog is closed before starting search) and then searches
 * the chosen directories for image files, whose paths are gathered in a
 * collection. The search will be monitored by a progress window, which will
 * display the count of found image files. The progress window is closed when
 * the search is completed. The above happens when the open() method is called,
 * and the image path collection is returned.
 * 
 * The directory browser tree is preserved, to be reused the next time open() is
 * called, for the user's convenience.
 */
public class ImageChooser {

	/**
	 * The window.
	 */
	protected Stage dirChooserStage;

	/**
	 * The image directory selection tree.
	 */
	protected PathTreeView dirChooserTree;
	
	/**
	 * The interface to the FXML file.
	 */
	protected ImageChooserController imageChooserController;
	
	/**
	 * The OK button.
	 */
	protected Button okButton = new Button("OK");
	
	/**
	 * The parent window.
	 */
	protected Stage parentStage;
	
	/**
	 * The scene graph.
	 */
	protected Scene scene;

	/**
	 * Construct a new object.
	 * @param theParentStage The parent window.
	 * @throws IOException Thrown if problems arise reading the FXML file. 
	 */
	public ImageChooser(Stage theParentStage) throws IOException {
		super();

		// remember what stage is in charge
		parentStage = theParentStage;

		createPathTree();

		// build the chooser scene
		scene = createChooserScene();
	}

	/**
	 * Assemble a chooser scene from the FXML specification.
	 * 
	 * @return the assembled Scene.
	 * @throws IOException if one is thrown by the FXMLLoader.
	 */
	protected Scene createChooserScene() throws IOException {
		FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/ImageChooser.fxml"));

		Scene scene = fxmlLoader.load();

		imageChooserController = fxmlLoader.getController();

		okButton = imageChooserController.getOkButton();
		dirChooserTree = (PathTreeView) imageChooserController.getDirChooserTree();

		return scene;
	}

	/*
	 * Create and initialize a Stage that can be used to display a chooser window.
	 * 
	 * @returns the new Stage.
	 */
	protected Stage createDirChooserStage() {
		Stage newStage = new Stage(StageStyle.DECORATED);

		newStage.initOwner(parentStage);
		newStage.setScene(scene);
		newStage.setTitle("Image Directories Chooser");

		return newStage;
	}

	/**
	 * Create a PathTreeView with the filesystems root at its root.
	 */
	protected void createPathTree() {
		PathTreeItem rootPathTreeItem = new PathTreeItem(null, scene);

		dirChooserTree = new PathTreeView(rootPathTreeItem);
		dirChooserTree.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
	}

	/*
	 * Filter a collection of paths of regular files to remove non-image ones.
	 * 
	 * @param allFilePaths a collection of regular file paths.
	 * 
	 * @returns the filtered collection.
	 */
	protected Path[] filterFilePaths(Collection<Path> allFilePaths) throws IOException {

		Path[] rawImagePaths = new Path[allFilePaths.size()];
		int ripIndex = 0;

		for (Path aPath : allFilePaths) {
			if (isImageByProbeContentType(aPath)) {
				rawImagePaths[ripIndex++] = aPath;
			}
		}

		// make an array of the right length
		Path[] finalImagePaths = new Path[ripIndex];

		for (int fipIndex = 0; fipIndex < ripIndex; ++fipIndex) {
			finalImagePaths[fipIndex] = rawImagePaths[fipIndex];
		}

		return finalImagePaths;
	}

	/*
	 * Search the the identified directory subtrees for files.
	 * 
	 * @returns the regular files.
	 * 
	 * @throws IOException if Files.walkFileTree throws one.
	 */
	protected Collection<Path> harvestFiles(Path[] selectedPathArray) throws IOException {
		// collection of found files
		Collection<Path> allFilePaths = new LinkedList<Path>();

		if (selectedPathArray != null && selectedPathArray.length > 0) {
			for (Path aPath : selectedPathArray) {
				PathSearchVisitor pathSearchVisitor = newPathSearchVisitor();

				Files.walkFileTree(aPath, pathSearchVisitor);

				Collection<Path> filePaths = pathSearchVisitor.getFiles();

				if (allFilePaths == null) {
					allFilePaths = filePaths;
				} else {
					allFilePaths.addAll(filePaths);
				}

			}
		}

		return allFilePaths;
	}

	/*
	 * Determine whether a given Path refers to an image file.
	 * 
	 * @param path the Path to be checked.
	 * 
	 * @returns the truth-value of the assertion, "path refers to an image file."
	 */
	protected boolean isImageByProbeContentType(Path path) throws IOException {
		String mimeType = Files.probeContentType(path);

		return mimeType != null && mimeType.startsWith("image/");
	}

	/**
	 * Create a new PathSearchVisitor.
	 * 
	 * @return a new object.
	 */
	protected PathSearchVisitor newPathSearchVisitor() {
		return new PathSearchVisitor();
	}

	/**
	 * Open the directory selection dialog.
	 * @return The paths of the discovered image files.
	 * @throws IOException If any is thrown at any point.
	 */
	public Path[] open() throws IOException {

		// directory choosing phase
		dirChooserStage = createDirChooserStage();

		// hook up okButton to do what will be needed
		okButton.setOnAction(e -> {
			if (e instanceof ActionEvent) {
//				System.out.println("okButton clicked!");

				if (dirChooserStage.isShowing()) {
					dirChooserStage.close();
				}
			}
		});

		// only proceed when the dirChooserStage has been closed
		dirChooserStage.showAndWait();

		MultipleSelectionModel<TreeItem<Path>> dirSelections = dirChooserTree.getSelectionModel();
		ObservableList<TreeItem<Path>> selectedItems = dirSelections.getSelectedItems();
		Path[] selectedPathArray = new Path[selectedItems.size()];
		int paIndex = 0;

		for (TreeItem<Path> treeItem : selectedItems) {
			Path path = treeItem.getValue();

			selectedPathArray[paIndex++] = path;
		}

		// find all the regular files in the selected directories
		Collection<Path> allFilePaths = harvestFiles(selectedPathArray);

		// filter the list of regular files, keeping only image files
		Path[] allImagePaths = null;

		if ((allFilePaths != null) && (!allFilePaths.isEmpty())) {
			allImagePaths = filterFilePaths(allFilePaths);
		}

		return allImagePaths;
	}

}
