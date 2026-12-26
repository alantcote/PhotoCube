package io.github.alantcote.photocube;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.util.concurrent.ConcurrentHashMap;

import javafx.application.Application;
import javafx.beans.property.DoubleProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.PerspectiveCamera;
import javafx.scene.Scene;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Slider;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.input.PickResult;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Material;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import javafx.util.Duration;

public class PhotoCube extends Application {

	/**
	 * A class that provides access to replace images on faces.
	 */
	public class ImageReplacer {
		protected Cube cube;
		protected int lastFaceIndex = 0;

		public ImageReplacer(Cube cube) {
			super();

			this.cube = cube;
		}

		/**
		 * Pick a random image from the known set and display it on the next cube face.
		 */
		public void replaceAnImage() {
			Object[] faceArray = cube.cubeFaces.toArray();
			if (faceArray != null) {
				int randomFaceIndex = (lastFaceIndex + 1) % 6;

				lastFaceIndex = randomFaceIndex;

				if (faceArray[randomFaceIndex] != null) {
					if (faceArray[randomFaceIndex] instanceof CubeFace) {
						CubeFace face = (CubeFace) faceArray[randomFaceIndex];

						if ((imagePaths != null) && (imagePaths.length > 0)) {
							Path imagePath = randomImagePath();

							loadImageToCubeFace(face, imagePath);
						}
					}
				}
			}
		}
	}

	/**
	 * The default number of seconds per revolution of the cube.
	 */
	public static final double DEFAULTSECONDSPERREVOLUTION = 15.0;

	/**
	 * The limiting image height.
	 */
	public static final double IMAGEHEIGHT = 800;

	/**
	 * The limiting image width.
	 */
	public static final double IMAGEWIDTH = 800;

	/**
	 * The maximum number of seconds per revolution of the cube.
	 */
	public static final double MAXSECONDSPERREVOLUTION = 60.0 * 5.0;

	/**
	 * The minimum number of seconds per revolution of the cube.
	 */
	public static final double MINSECONDSPERREVOLUTION = 1.0;

	/**
	 * The main method for the application.
	 * @param args The command-line arguments.
	 */
	public static void main(String[] args) {
		launch(args);
	}

	/**
	 * The 3D cube.
	 */
	protected Cube cube = new Cube(200);
	
	/**
	 * An object that rotates the cube periodically when enabled.
	 */
	protected CubeRotator cubeRotator = null;
	
	/**
	 * An object that replaces images on cube faces periodically.
	 */
	protected FaceReplacementAnimator faceReplacementAnimator;
	
	/**
	 * A map used to keep track of what image is displayed on what cube face.
	 */
	protected ConcurrentHashMap<CubeFace, Path> faceToPathMap = (ConcurrentHashMap<CubeFace, Path>) new ConcurrentHashMap<CubeFace, Path>();
	
	/**
	 * An object that displays a dialog that the user can use to choose image directories.
	 */
	protected ImageChooser imageChooser = null;
	
	/**
	 * An object that displays an image in a dialog.
	 */
	protected ImageDisplay imageDisplay;

	/**
	 * The collection of known image paths.
	 */
	protected Path[] imagePaths;

	/**
	 * The object used as an interface to the FXML model.
	 */
	protected PhotoCubeController photoCubeController;

	/**
	 * The number of seconds per revolution of the cube (when enabled).
	 */
	protected double secondsPerRevolution = DEFAULTSECONDSPERREVOLUTION;

	/**
	 * The main window of the application.
	 */
	protected Stage stage;

	/**
	 * The cube's rotation about the Y axis.
	 */
	protected Rotate yRot;

	/**
	 * Add a tool-tip to the cube to display face image paths.
	 */
	protected void addCubeToolTip() {
		Tooltip tip = new Tooltip();
		tip.setShowDelay(new Duration(300));

		cube.setOnMouseMoved(e -> {
			PickResult pick = e.getPickResult();
			Node pickNode = pick.getIntersectedNode();

			if (pickNode != null) {
				// Map the intersected face / texture coordinate / node
				// to the corresponding File or Path that you stored earlier
				if (pickNode instanceof CubeFace) {
					CubeFace face = (CubeFace) pickNode;
					String faceName = face.getName();
					Path source = getSourceForFace(face);
					String tipString = "[" + faceName + "]";

					if (source != null) {
						tipString = tipString + " " + source;
					}

					tip.setText(tipString);
				}

				Tooltip.install(cube, tip); // or install on the specific node
			}
		});
	}

	/**
	 * Add support for opening a window containing a face's image.
	 */
	protected void addImageDisplaySupport() {
		cube.setOnMouseClicked(e -> {
			PickResult pick = e.getPickResult();
			Node pickNode = pick.getIntersectedNode();

			if (pickNode != null) {
				// Map the intersected face / texture coordinate / node
				// to the corresponding File or Path that you stored earlier
				if (pickNode instanceof CubeFace) {
					CubeFace face = (CubeFace) pickNode;
					Path source = getSourceForFace(face);

					if (imageDisplay == null) {
						try {
							imageDisplay = new ImageDisplay(this.stage);
						} catch (IOException e1) {
							System.err.println(e1.getLocalizedMessage());
							e1.printStackTrace();
						}
					}

					if (imageDisplay != null) {
						imageDisplay.showAndWait(source);
					}
				}
			}
		});
	}

	/**
	 * Set up the image chooser.
	 * 
	 * The imageChooser field remains null if assembly fails.
	 * 
	 * @param stage the PhotoCube main stage.
	 */
	protected void buildImageChooser(Stage stage) {
		try {
			imageChooser = new ImageChooser(stage);
		} catch (IOException e) {
			Alert alert = new Alert(Alert.AlertType.ERROR, "Cannot create an image chooser: " + e.toString(),
					ButtonType.OK);

			alert.showAndWait();

			e.printStackTrace();
		}
	}

	/**
	 * Copy the pixels from image to writableImage.
	 * 
	 * It is assumed, here, that both dimensions of writableImage are at least as
	 * large as the corresponding dimensions of image.
	 * 
	 * @param image         the pixel source.
	 * @param writableImage the pixel destination.
	 */
	protected void copyImagePixelsToWritableImage(Image image, WritableImage writableImage) {

		// verify that the parameters are legitimate
		if (image == null) {
			throw new IllegalArgumentException("image == null");
		}

		if (writableImage == null) {
			throw new IllegalArgumentException("writableImage == null");
		}

		double width = image.getWidth();
		double height = image.getHeight();
		double wWidth = writableImage.getWidth();
		double wHeight = writableImage.getHeight();

		if (width > wWidth) {
			throw new IllegalArgumentException("image is wider than writableImage");
		}

		if (height > wHeight) {
			throw new IllegalArgumentException("image is taller than writableImage");
		}

		// now copy the pixels
		PixelReader reader = image.getPixelReader();
		PixelWriter writer = writableImage.getPixelWriter();

		writer.setPixels(0, 0, (int) width, (int) height, reader, 0, 0);
	}

	/**
	 * Create the cube.
	 * @return the cube.
	 */
	protected Cube createCube() {
		Cube cube = new Cube(400);

		yRot = new Rotate(0, 0, 0, 0, Rotate.Y_AXIS);
		cube.getTransforms().add(0, yRot);
		cube.getTransforms().add(new Rotate(54.74, Rotate.X_AXIS));
		cube.getTransforms().add(new Rotate(45, Rotate.Y_AXIS));

		cube.setRotationAxis(Rotate.Y_AXIS);

		return cube;
	}

	/**
	 * Create a texture containing a given image for use on a cube face.
	 * @param rawImage the image.
	 * @return The texture.
	 */
	protected PhongMaterial createMaterial(Image rawImage) {
		PhongMaterial material = new PhongMaterial();

		Image paddedImage = padImage(rawImage);

		material.setDiffuseMap(paddedImage);

		return material;
	}

	/**
	 * Load the image from a given path into a writable image.
	 * @param path the path.
	 * @return the writable image.
	 */
	protected WritableImage createWritableImageFromPath(Path path) {
		if (path == null) {
			throw new IllegalArgumentException("path is null");
		}

		URI imageURI = path.toUri();
		Image image = new Image(imageURI.toString(), IMAGEWIDTH, IMAGEHEIGHT, true, true);
		Image paddedImage = null;
		WritableImage result = new WritableImage((int) IMAGEWIDTH, (int) IMAGEHEIGHT);

		try {
			paddedImage = padImage(image);
		} catch (IllegalArgumentException e) {
			System.err.println("Caught: " + e.getLocalizedMessage());
			System.err.println("(" + image.getWidth() + "x" + image.getHeight() + ") " + path);
			e.printStackTrace();
		}

		copyImagePixelsToWritableImage(paddedImage, result);

		double imageWidth = image.getWidth();
		double imageHeight = image.getHeight();

		if (imageWidth < 0 || imageHeight < 0) {
			System.err.println("Weird image dimensions: " + imageWidth + "x" + imageHeight);
		}

		return result;
	}

	/**
	 * Display java version info on System.out.
	 */
	protected void displayJavaVersionInfo() {
		String javaVersion = System.getProperty("java.version");
		String javaVersionDate = System.getProperty("java.version.date");
		String javaVendor = System.getProperty("java.vendor");
		String javaVendorUrl = System.getProperty("java.vendor.url");
		String javaVendorVersion = System.getProperty("java.vendor.version");
		String javafxRuntimeVersion = System.getProperty("javafx.runtime.version");

		System.out.println("java.version: " + javaVersion);
		System.out.println("java.version.date: " + javaVersionDate);
		System.out.println("java.vendor: " + javaVendor);
		System.out.println("java.vendor.url: " + javaVendorUrl);
		System.out.println("java.vendor.version: " + javaVendorVersion);
		System.out.println("javafx.runtime.version: " + javafxRuntimeVersion);
	}

	/**
	 * Get the path used to load the image displayed on a given cube face.
	 * @param face the face.
	 * @return the path (null if not known).
	 */
	protected Path getSourceForFace(CubeFace face) {
		Path result = null;

		if (face != null) {
			result = faceToPathMap.get(face);
		}

		return result;
	}

	/**
	 * Load an image from a given path to a cube face.
	 * @param face the cube face.
	 * @param imagePath the path of the file containing the image.
	 */
	protected void loadImageToCubeFace(CubeFace face, Path imagePath) {
		// make sure the parameters are minimally valid
		if (imagePath == null) {
			throw new IllegalArgumentException("imagePath is null");
		}

		if (face == null) {
			throw new IllegalArgumentException("face is null");
		}

		if (!cube.isMemberCubeFace(face)) {
			throw new IllegalArgumentException("face is not part of cube");
		}

		WritableImage image = createWritableImageFromPath(imagePath);

		Material material = face.materialProperty().get();

		if (material == null) {
			// no pre-existing material; create one
			PhongMaterial pm = new PhongMaterial();

			pm.setDiffuseMap(image);

			// check to make sure the diffuse map got set
			if (image != pm.getDiffuseMap()) {
				System.err.println("loadImage(): diffuse map did not get set");
			}

			// face.materialProperty().set(pm);
			face.setMaterial(pm);

			// keep track
			faceToPathMap.put(face, imagePath);

			// check to make sure the material got set
			if (pm != face.getMaterial()) {
				System.err.println("loadImage(): material did not get set");
			}
		} else {
			// there is a pre-existing material
			PhongMaterial pm = (PhongMaterial) material;
			Image existingImage = pm.getDiffuseMap();

			if (existingImage instanceof WritableImage) {
				WritableImage existingWritableImage = (WritableImage) existingImage;
				copyImagePixelsToWritableImage(image, existingWritableImage);

				// keep track
				faceToPathMap.put(face, imagePath);
			}
		}
	}

	/**
	 * Load the scene from the FXML file.
	 * 
	 * @return the scene.
	 * @throws IOException
	 */
	protected Scene loadSceneFromFXML() throws IOException {
		FXMLLoader fxmlLoader = new FXMLLoader(ChooserDemo.class.getResource("/fxml/PhotoCube.fxml"));

		Scene scene = fxmlLoader.load();

		// capture the controller created by fxmlLoader
		photoCubeController = fxmlLoader.getController();

		return scene;
	}

	/**
	 * Pad an image out to square, centering the original image and filling the
	 * excess space with white.
	 * 
	 * @param rawImage the input image.
	 * @return a different image derived from rawImage as described above.
	 */
	protected Image padImage(Image rawImage) {
		Color color = Color.WHITE;

		WritableImage paddedImage = ImagePadder.padImageToSquare(rawImage, color);

		return paddedImage;
	}

	/**
	 * Choose a random image from the collection.
	 * @return the image file's path.
	 */
	protected Path randomImagePath() {
		double randomNbr = Math.random();
		double randomPathIndexDouble = randomNbr * imagePaths.length;
		int randomPathIndex = (int) Math.rint(randomPathIndexDouble);

		return imagePaths[randomPathIndex];
	}

	/**
	 * Load fresh images to all 6 of the cube's faces.
	 */
	protected void repopulateFaces() {
		ObservableList<Node> faces = cube.getChildren();

		for (Node node : faces) {
			if (node instanceof CubeFace) {
				CubeFace face = (CubeFace) node;
				Path imagePath = randomImagePath();

//				System.out.println("repopulateFaces() applying " + imagePath);

				loadImageToCubeFace(face, imagePath);
			}
		}
	}

	/**
	 * Open up a dialog that lets the user select the directories containing photos.
	 */
	protected void runImageChooser() {
		Path[] newImagePaths = null;
		Scene scene = stage.getScene();
		Cursor originalCursor = scene.getCursor();

		scene.setCursor(Cursor.WAIT);

		try {
			newImagePaths = imageChooser.open();

			if ((newImagePaths == null) || (newImagePaths.length < 1)) {
				Alert alert = new Alert(Alert.AlertType.WARNING, "No image files found - try different directories.",
						ButtonType.OK);

				alert.showAndWait();
			} else {
//				System.out.println(
//						"newImagePaths.length = " + newImagePaths.length);

				imagePaths = newImagePaths;

				// should this call take place in temporary thread?
				// No; it must, in fact, take place in the application thread.
				repopulateFaces();
			}
		} catch (IOException e) {
			// ignore that
		}

		scene.setCursor(originalCursor);

	}

	/**
	 * Set up the 2D content.
	 * 
	 * @return the Scene.
	 */
	protected Scene setUp2DView() {
		// initialize the scene controller
		Scene scene = null;

		try {
			scene = loadSceneFromFXML();
		} catch (IOException e) {
			e.printStackTrace();

			// there is no point in continuing; report failure
			System.exit(1);
		}

		// attach a tooltip to the slider
		setUpSlider();

		supportImageChooserButton();
		supportStopRotationButton();
		supportRotateButton();
		return scene;
	}

	/**
	 * Finish setting up the 3D content.
	 */
	protected void setUp3DView() {
		// Create the cube
		cube = createCube();

		// add a tooltip to the cube
		addCubeToolTip();

		// give user a way to see a face's image in a window.
		addImageDisplaySupport();

		// remove box from the scene graph
		BorderPane outerBorderPane = photoCubeController.getOuterBorderPane();
		Box box = photoCubeController.getCube();
		Group root3D = photoCubeController.getRoot3D();
		ObservableList<Node> kidList = root3D.getChildren();

		kidList.remove(box);
		outerBorderPane.setCenter(null); // remove group3D from the border pane
		root3D.setManaged(false);

		// put cube in the scene graph
		kidList.add(cube);

		cubeRotator = new CubeRotator(cube, DEFAULTSECONDSPERREVOLUTION, yRot);

		// embed the 3D pieces in a SubScene.
		SubScene subScene = new SubScene(root3D, 800, 700, true, SceneAntialiasing.BALANCED);
		subScene.setFill(Color.rgb(30, 30, 40));

		// set up a better camera
		PerspectiveCamera camera = new PerspectiveCamera(true);
		camera.setNearClip(0.1);
		camera.setFarClip(10000);
		camera.setTranslateZ(-1500); // pull back far enough to see the whole cube
		root3D.getChildren().remove(photoCubeController.getPerspectiveCamera());
		subScene.setCamera(camera);
		photoCubeController.setPerspectiveCamera(camera); // remember the camera

		// put the 3D objects under control of a SubScene.

		subScene.setFill(Color.rgb(30, 30, 40));
		outerBorderPane.setCenter(subScene);
	}

	/**
	 * Finish setting up the rotation speed slider.
	 */
	protected void setUpSlider() {
		Slider sprSlider = photoCubeController.getSecsPerRevSlider();
		sprSlider.setTooltip(new Tooltip(Double.toString(DEFAULTSECONDSPERREVOLUTION)));

		// propagate slider value changes to fields
		DoubleProperty sprSliderValueProperty = sprSlider.valueProperty();

		sprSliderValueProperty.addListener(new ChangeListener<Number>() {

			@Override
			public void changed(ObservableValue<? extends Number> observable, Number oldValue, Number newValue) {
				sprSlider.setTooltip(new Tooltip(newValue.toString()));

				// if (!sprSlider.isValueChanging()) {
				secondsPerRevolution = newValue.doubleValue();
				cubeRotator.setSecondsPerRevolution(secondsPerRevolution);
				// }
			}

		});
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void start(Stage stage) {
//		displayJavaVersionInfo();

		this.stage = stage;

		Scene scene = setUp2DView();

		// set up the image chooser
		buildImageChooser(stage);

		if (imageChooser == null) {
			// there is no point in continuing; report failure
			System.exit(2);
		}

		setUp3DView();

		stage.setTitle("Photo Cube");
		stage.setScene(scene);

		// open the main window
		stage.show();

		// collect image files for the first time
		runImageChooser();

		// set up to replace those images on the regular
		faceReplacementAnimator = new FaceReplacementAnimator(new ImageReplacer(cube));
		faceReplacementAnimator.start();
	}

	protected void supportImageChooserButton() {
		Button imageChooserButton = photoCubeController.getImageChooserButton();

		imageChooserButton.setOnAction(new EventHandler<javafx.event.ActionEvent>() {

			@Override
			public void handle(javafx.event.ActionEvent event) {

//						System.out.println("imageChooserButton pressed");

				runImageChooser();
			}
		});
	}

	protected void supportRotateButton() {
		Button rotateButton = photoCubeController.getRotateButton();

		rotateButton.setOnAction(new EventHandler<javafx.event.ActionEvent>() {

			@Override
			public void handle(javafx.event.ActionEvent event) {
				if (cubeRotator == null) {
					cubeRotator = new CubeRotator(cube, 60.0, yRot);
				}

				cubeRotator.setSecondsPerRevolution(secondsPerRevolution);

				cubeRotator.start();
			}
		});
	}

	protected void supportStopRotationButton() {
		Button stopRotationButton = photoCubeController.getStopRotationButton();

		stopRotationButton.setOnAction(new EventHandler<javafx.event.ActionEvent>() {

			@Override
			public void handle(javafx.event.ActionEvent event) {

				if (cubeRotator == null) {
					cubeRotator = new CubeRotator(cube, 60.0, yRot);
				}

				cubeRotator.stop();
			}
		});
	}
}
