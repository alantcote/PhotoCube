/**
 * 
 */
package io.github.alantcote.photocube;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;

import io.github.alantcote.fxutilities.javafx.scene.control.PathTreeItem;
import io.github.alantcote.fxutilities.javafx.scene.control.PathTreeView;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MultipleSelectionModel;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TreeItem;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;


/**
 * This class displays a dialog wherein the user may select multiple search
 * directories (the dialog is closed before starting search) and then searches
 * the chosen directories for image files, whose
 * paths are gathered in a collection. The search will be monitored by a
 * progress window, which will display the count of found image files. The
 * progress window is closed when the search is completed. The above happens
 * when the open() method is called, and the image path collection is returned.
 * 
 * The directory browser tree is preserved, to be reused the next time open() is
 * called, for the user's convenience.
 */
public class OldImageChooser {

	protected PathTreeView dirChooserTree;
	protected Button okButton = new Button("OK");
	protected Stage parentStage;

	public OldImageChooser(Stage theParentStage) {
		super();
		
		// remember what stage is in charge
		parentStage = theParentStage;

		PathTreeItem rootPathTreeItem = new PathTreeItem(null);

		dirChooserTree = new PathTreeView(rootPathTreeItem);
		dirChooserTree.getSelectionModel().setSelectionMode(
				SelectionMode.MULTIPLE);
	}

	public Path[] open() throws IOException {
		// directory choosing phase
		Stage dirChooserStage;

		dirChooserStage = createDirChooserStage();

		// hook up okButton to do what will be needed
		okButton.setOnAction(e -> {
			if (e instanceof ActionEvent) {
				System.out.println("okButton clicked!");
				
				if (dirChooserStage.isShowing()) {
					dirChooserStage.close();
				}
			}
		});
		
		// only proceed when the dirChooserStage has been closed
		dirChooserStage.showAndWait();

		MultipleSelectionModel<TreeItem<Path>> dirSelections =
				dirChooserTree.getSelectionModel();
		ObservableList<TreeItem<Path>> selectedItems =
				dirSelections.getSelectedItems();
		Path[] selectedPathArray = new Path[selectedItems.size()];
		int paIndex = 0;

		for (TreeItem<Path> treeItem : selectedItems) {
			Path path = treeItem.getValue();

			selectedPathArray[paIndex++] = path;
		}

		// image file path search phase
		Collection<Path> allFilePaths = null; // collection of found files

		for (Path aPath : selectedPathArray) {
			PathSearchVisitor pathSearchVisitor = newPathSearchVisitor();

			Files.walkFileTree(aPath, pathSearchVisitor);

			Collection<Path> filePaths = pathSearchVisitor.getFiles();

			if (allFilePaths == null) {
				allFilePaths = filePaths;
			}
			else {
				allFilePaths.addAll(filePaths);
			}

		}
		
		Path[] allImagePaths = null;
		if ((allFilePaths != null) && (!allFilePaths.isEmpty())) {
			allImagePaths = filterFilePaths(allFilePaths);
		} else {
			//alert?
		}

		return allImagePaths;
	}

	// return a collection of paths of image files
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

		for(int fipIndex = 0; fipIndex < ripIndex; ++fipIndex) {
			finalImagePaths[fipIndex] = rawImagePaths[fipIndex];
		}

		return finalImagePaths;
	}

	public static boolean isImageByProbeContentType(Path path) throws IOException {
		String mimeType = Files.probeContentType(path);

		return mimeType != null && mimeType.startsWith("image/");
	}

	/**
	 * @return a new object.
	 */
	protected PathSearchVisitor newPathSearchVisitor() {
		return new PathSearchVisitor();
	}

	// maybe Dialog<ButtonType> is a bad idea?
	protected Stage createDirChooserStage() {
		Stage newStage = new Stage(StageStyle.DECORATED);
		BorderPane borderPane = new BorderPane();
		Label coachLabel =
				new Label("Select directories to search for images ...");
		HBox buttonBox = new HBox();
		AnchorPane anchorPane = null;
		Scene scene = null;

		buttonBox.getChildren().add(okButton);

		borderPane.setTop(coachLabel);
		borderPane.setCenter(dirChooserTree);
		borderPane.setBottom(buttonBox);

		anchorPane = new AnchorPane(borderPane);
//		scene = new Scene(anchorPane, 300, 600);
		scene = new Scene(anchorPane);

		newStage.setScene(scene);
		newStage.setTitle("Image Directory Chooser");
		newStage.initOwner(parentStage);

		return newStage;
	}
}
