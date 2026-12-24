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
import javafx.scene.Scene;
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
import javafx.scene.paint.Color;
import javafx.scene.paint.Material;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import javafx.util.Duration;

public class PhotoCube extends Application {
	/*
	 * Want image chooser, image duration (UI), display of active image paths
	 * 
	 * image chooser should display a dialog with tree on which to choose dir
	 * trees. when a button is pushed, the trees should be searched for image
	 * files, a collection of which paths may be retrieved.
	 */

	/**
	 * A class that provides access to replace images on faces.
	 */
	public class ImageReplacer {
		protected int lastFaceIndex = 0;

		public void replaceAnImage() {
			Object[] faceArray = cube.cubeFaces.toArray();
			if (faceArray != null) {
//				double randomNbr = Math.random();
//				double randomFaceIndexDouble = randomNbr * faceArray.length;
//				int randomFaceIndex = (int) randomFaceIndexDouble;
				int randomFaceIndex = (lastFaceIndex + 1) % 6;
				
				lastFaceIndex = randomFaceIndex;

				if (faceArray[randomFaceIndex] != null) {
					if (faceArray[randomFaceIndex] instanceof CubeFace) {
						CubeFace face = (CubeFace) faceArray[randomFaceIndex];
						
						if ((imagePaths != null)&& (imagePaths.length > 0)) {
							Path imagePath = randomImagePath();

//							System.out.println(
//									"ImageReplacer.replaceAnImage() applying " +
//							imagePath + " to face " + randomFaceIndex);

							loadImageToCubeFace(face, imagePath);
						}
					}
				}
			}
		}
	}

	public static final double DEFAULTSECONDSPERREVOLUTION = 15.0;

	public static final double IMAGEHEIGHT = 800;

	public static final double IMAGEWIDTH = 800;

	public static final double MAXSECONDSPERREVOLUTION = 60.0 * 5.0;

	public static final double MINSECONDSPERREVOLUTION = 1.0;
	public static void main(String[] args) {
		launch(args);
	}
	protected Cube cube = new Cube(200);
	protected CubeRotator cubeRotator = null;
	protected FaceReplacementAnimator faceReplacementAnimator;
	protected ConcurrentHashMap<CubeFace, Path> faceToPathMap =
		(ConcurrentHashMap<CubeFace, Path>)
		new ConcurrentHashMap<CubeFace, Path>();
	protected ImageChooser imageChooser = null;
	protected ImageDisplay imageDisplay;

	protected Path[] imagePaths;

	protected PhotoCubeController photoCubeController;
	
	protected double secondsPerRevolution = DEFAULTSECONDSPERREVOLUTION;

	protected Stage stage;

	/**
	 * Set up the image chooser.
	 * 
	 * The imageChooser field remains null if assembly fails.
	 * @param stage the PhotoCube main stage.
	 */
	protected void buildImageChooser(Stage stage) {
		try {
			imageChooser = new ImageChooser(stage);
		} catch (IOException e) {
			Alert alert = new Alert(
					Alert.AlertType.ERROR,
					"Cannot create an image chooser: " + e.toString(),
					ButtonType.OK);

			alert.showAndWait();

			e.printStackTrace();
		}
	}

	/**
	 * Copy the pixels from image to writableImage.
	 * 
	 * It is assumed, here, that both dimensions of writableImage are at least
	 * as large as the corresponding dimensions of image.
	 * @param image the pixel source.
	 * @param writableImage the pixel destination.
	 */
	protected void copyImagePixelsToWritableImage(
			Image image, WritableImage writableImage) {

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
			throw new IllegalArgumentException(
					"image is wider than writableImage");
		}

		if (height > wHeight) {
			throw new IllegalArgumentException(
					"image is taller than writableImage");
		}

		// now copy the pixels
		PixelReader reader = image.getPixelReader();
		PixelWriter writer = writableImage.getPixelWriter();

		writer.setPixels(0, 0, (int) width, (int) height, reader, 0, 0);
	}

	protected Cube createCube() {
		Cube cube = new Cube(400);

		cube.getTransforms().add(new Rotate(54.74, Rotate.X_AXIS));
		cube.getTransforms().add(new Rotate(45, Rotate.Y_AXIS));

		cube.setRotationAxis(Rotate.Y_AXIS);
		
		return cube;
	}

	//	protected BorderPane createMainBorderPane(SubScene scene3D, HBox topHBox) {
	//		BorderPane borderPane = new BorderPane();
	//        
	//        borderPane.setTop(topHBox);
	//        borderPane.setCenter(scene3D);
	//		return borderPane;
	//	}

	protected PhongMaterial createMaterial(Image rawImage) {
		PhongMaterial material = new PhongMaterial();

		Image paddedImage = padImage(rawImage);

		material.setDiffuseMap(paddedImage);

		return material;
	}

	protected WritableImage createWritableImageFromPath(Path path) {
		if (path == null) {
			throw new IllegalArgumentException("path is null");
		}

		URI imageURI = path.toUri();
		Image image = new Image(
				imageURI.toString(), IMAGEWIDTH, IMAGEHEIGHT, true, true);
		Image paddedImage = null;
		WritableImage result = new WritableImage(
				(int) IMAGEWIDTH, (int) IMAGEHEIGHT);
		
		try {
			paddedImage = padImage(image);
		} catch (IllegalArgumentException e) {
			System.err.println("Caught: " + e.getLocalizedMessage());
			System.err.println("(" + image.getWidth() + "x" +
					image.getHeight() + ") " + path);
			e.printStackTrace();
		}

		copyImagePixelsToWritableImage(paddedImage, result);
		
		double imageWidth = image.getWidth();
		double imageHeight = image.getHeight();
		
		if (imageWidth < 0 || imageHeight < 0) {
			System.err.println("Weird image dimensions: " +
					imageWidth + "x" + imageHeight);
		}

		return result;
	}

	protected void displayJavaVersionInfo() {
		String javaVersion = System.getProperty("java.version");
		String javaVersionDate = System.getProperty("java.version.date");
		String javaVendor = System.getProperty("java.vendor");
		String javaVendorUrl = System.getProperty("java.vendor.url");
		String javaVendorVersion = System.getProperty("java.vendor.version");
		String javafxRuntimeVersion =
				System.getProperty("javafx.runtime.version");

		System.out.println("java.version: " + javaVersion);
		System.out.println("java.version.date: " + javaVersionDate);
		System.out.println("java.vendor: " + javaVendor);
		System.out.println("java.vendor.url: " + javaVendorUrl);
		System.out.println("java.vendor.version: " + javaVendorVersion);
		System.out.println("javafx.runtime.version: " + javafxRuntimeVersion);
	}

	//	protected SubScene createSubScene(PerspectiveCamera camera, Group root3D) {
	//		SubScene scene3D = new SubScene(root3D, 900, 700);
	//        scene3D.setFill(Color.rgb(30, 30, 40));
	//        scene3D.setCamera(camera);
	//		return scene3D;
	//	}
	//
	//	protected PointLight creaatePointLight() {
	//		PointLight light = new PointLight(Color.WHITE);
	//        light.setTranslateX(300);
	//        light.setTranslateY(-200);
	//        light.setTranslateZ(-400);
	//		return light;
	//	}
	//
	//	protected PerspectiveCamera createPerspectiveCamera() {
	//		PerspectiveCamera camera = new PerspectiveCamera(true);
	//        camera.setNearClip(0.1);
	//        camera.setFarClip(10000);
	//        camera.setTranslateZ(-800);
	//		return camera;
	//	}

	protected Path getSourceForFace(CubeFace face) {
		Path result = null;
		
		if (face != null) {
			result = faceToPathMap.get(face);
		}
		
		return result;
	}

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

			//			face.materialProperty().set(pm);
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
				WritableImage existingWritableImage =
						(WritableImage) existingImage;
				copyImagePixelsToWritableImage(
						image, existingWritableImage);
				
				// keep track
				faceToPathMap.put(face, imagePath);
			}
		}

		// force the face content to be reevaluated? didn't work
		//		face.setVisible(false);
		//		face.setVisible(true);
	}

	/**
	 * @return
	 * @throws IOException
	 */
	protected Scene loadSceneFromFXML() throws IOException {
		FXMLLoader fxmlLoader = new FXMLLoader(ChooserDemo.class.getResource(
				"/fxml/PhotoCube.fxml"));

		Scene scene = fxmlLoader.load();

		// capture the controller created by fxmlLoader
		photoCubeController = fxmlLoader.getController();
		return scene;
	}

	/**
	 * Pad an image out to square, centering the original image and filling the
	 * excess space with white.
	 * @param rawImage the input image.
	 * @return a different image derived from rawImage as described above.
	 */
	protected Image padImage(Image rawImage) {
		Color color = Color.WHITE;

		WritableImage paddedImage =
				ImagePadder.padImageToSquare(rawImage, color);

		return paddedImage;
	}

	protected Path randomImagePath() {
		double randomNbr = Math.random();
		double randomPathIndexDouble = randomNbr * imagePaths.length;
		int randomPathIndex = (int) Math.rint(randomPathIndexDouble);

		return imagePaths[randomPathIndex];
	}

	// are the faces facing inward?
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

	// lots of assumptions in this example
	/*
	 * void example() {
	 * 
	 * Image source = new Image("file:texture.png"); int width = (int)
	 * source.getWidth(); int height = (int) source.getHeight();
	 * 
	 * WritableImage target = new WritableImage(width, height);
	 * 
	 * PixelReader reader = source.getPixelReader(); PixelWriter writer =
	 * target.getPixelWriter();
	 * 
	 * // Bulk copy all pixels from (0, 0) across full width and height
	 * writer.setPixels(0, 0, width, height, reader, 0, 0); }
	 */

	protected void runImageChooser() {
		Path[] newImagePaths = null;
		Scene scene = stage.getScene();
		Cursor originalCursor = scene.getCursor();
		
		scene.setCursor(Cursor.WAIT);

		try {
			newImagePaths = imageChooser.open();

			if ((newImagePaths == null) || (newImagePaths.length < 1)) {
				Alert alert = new Alert(
						Alert.AlertType.WARNING,
						"No image files found - try different directories.",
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
		}
		catch (IOException e) {
			// ignore that
		}

		scene.setCursor(originalCursor);
		
	}

	@Override
	public void start(Stage stage) {
//		displayJavaVersionInfo();
		
		this.stage = stage;

		// initialize the scene controller
		Scene scene = null;

		try {
			scene = loadSceneFromFXML();
		} catch (IOException e) {
			e.printStackTrace();

			// there is no point in continuing; report failure
			System.exit(1);
		}

		// set up the image chooser
		buildImageChooser(stage);

		if (imageChooser == null) {
			// there is no point in continuing; report failure
			System.exit(2);
		}

		// Create the cube
		cube = createCube();
		
		// add a tooltip to the cube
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
		    	
		        Tooltip.install(cube, tip);   // or install on the specific node
		    }
		});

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
							imageDisplay = new ImageDisplay(stage);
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

		// remove box from the scene graph
		Box box = photoCubeController.getCube();
		Group root3D = photoCubeController.getRoot3D();
		ObservableList<Node> kidList = root3D.getChildren();

		kidList.remove(box);

		// put cube in the scene graph
		kidList.add(cube);

		cubeRotator = new CubeRotator(cube, DEFAULTSECONDSPERREVOLUTION);

		// attach a tooltip to the slider (how will it get updated?)
		Slider sprSlider = photoCubeController.getSecsPerRevSlider();
		sprSlider.setTooltip(
				new Tooltip(Double.toString(DEFAULTSECONDSPERREVOLUTION)));

		// propagate slider value changes to fields
		DoubleProperty sprSliderValueProperty = sprSlider.valueProperty();

		sprSliderValueProperty.addListener(new ChangeListener<Number>() {

			@Override
			public void changed(
					ObservableValue<? extends Number> observable,
					Number oldValue, Number newValue) {
				sprSlider.setTooltip(
						new Tooltip(newValue.toString()));

				//		        if (!sprSlider.isValueChanging()) {
				secondsPerRevolution = newValue.doubleValue();
				cubeRotator.setSecondsPerRevolution(secondsPerRevolution);
				//		        }
			}

		});

		//        // Camera
		//        PerspectiveCamera camera = createPerspectiveCamera();
		//
		//        // Lighting
		//        PointLight light = creaatePointLight();
		//
		//        AmbientLight ambient = new AmbientLight(Color.rgb(80, 80, 80));
		//        
		//        // assemble subscene to hold the 3D stuff
		//        Group root3D = new Group(cube, light, ambient);
		//        
		//        SubScene scene3D = createSubScene(camera, root3D);
		//        
		//        // make a button so the user can request rotation of the cube
		//        Button rotateButton = createRotateButton(cube);
		//        
		//        // make a button so the user can request stopping rotation of the cube
		//        Button stopRotationButton = createStopRotationButton(cube);
		//        
		//        // make a button so the user can request opening the image chooser
		//        Button imageChooserButton = createImageChooserButton();
		//        
		//        // make the button bar
		//        ButtonBar buttonBar = createButtonBar(rotateButton, stopRotationButton,
		//        		imageChooserButton);
		//        
		//        // make a slider so user can vary cube rotation speed
		//        Slider sprSlider = createSpeedSlider();
		//        
		//        // create a border pane to organize the slider and its label
		//        BorderPane speedBorderPane = new BorderPane();
		//        
		//        speedBorderPane.setLeft(new Label("Seconds per revolution:"));
		//        speedBorderPane.setCenter(sprSlider);
		//        
		//        // create a box to hold the controls at the top of the scene
		//        HBox topHBox = new HBox();
		//        
		//        topHBox.getChildren().add(speedBorderPane);
		//        topHBox.getChildren().add(buttonBar);
		//        
		//        // create a border pane to organize the UI
		//        BorderPane borderPane = createMainBorderPane(scene3D, topHBox);

		supportImageChooserButton();
		supportStopRotationButton();
		supportRotateButton();

		stage.setTitle("Photo Cube");
		stage.setScene(scene);

		// open the main window
		stage.show();

		// collect image files for the first time
		runImageChooser();
		
		// set up to replace those images on the regular
		faceReplacementAnimator =
				new FaceReplacementAnimator(new ImageReplacer());
		faceReplacementAnimator.start();
	}

	//	protected Slider createSpeedSlider() {
	//		Slider sprSlider = new Slider(
	//        		MINSECONDSPERREVOLUTION,
	//        		MAXSECONDSPERREVOLUTION,
	//        		DEFAULTSECONDSPERREVOLUTION);
	//        
	//        sprSlider.setTooltip(
	//        		new Tooltip(Double.toString(DEFAULTSECONDSPERREVOLUTION)));
	//        sprSlider.setShowTickMarks(true);
	//        sprSlider.setShowTickLabels(true);
	//        sprSlider.setMajorTickUnit(10.0);
	//        sprSlider.setBlockIncrement(5.0);
	//        
	//        DoubleProperty sprSliderValueProperty = sprSlider.valueProperty();
	//        
	//        sprSliderValueProperty.addListener(new ChangeListener<Number>() {
	//
	//			@Override
	//			public void changed(
	//					ObservableValue<? extends Number> observable,
	//					Number oldValue, Number newValue) {
	//				System.out.println("newValue == " + newValue);
	//				
	//		        sprSlider.setTooltip(
	//		        		new Tooltip(newValue.toString()));
	//		        
	////		        if (!sprSlider.isValueChanging()) {
	//		        	secondsPerRevolution = newValue.doubleValue();
	//		        	cubeRotator.setSecondsPerRevolution(secondsPerRevolution);
	////		        }
	//			}
	//        	
	//        });
	//        
	//		return sprSlider;
	//	}

	//	protected ButtonBar createButtonBar(Button rotateButton, Button stopRotationButton, Button imageChooserButton) {
	//		ButtonBar buttonBar = new ButtonBar();
	//        
	//        buttonBar.getButtons().addAll(
	//        		imageChooserButton, rotateButton, stopRotationButton);
	//		return buttonBar;
	//	}

	protected void supportImageChooserButton() {
		Button imageChooserButton = photoCubeController.getImageChooserButton();

		imageChooserButton.setOnAction(
				new EventHandler<javafx.event.ActionEvent>() {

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
				/*
				double newRotation = (cube.getRotate() + 10.0) % 360.0;

				System.out.println("button pressed; newRotation == " + newRotation);

				cube.setRotate(newRotation);
				 */

				if (cubeRotator == null) {
					cubeRotator = new CubeRotator(cube, 60.0);
				}

				cubeRotator.setSecondsPerRevolution(secondsPerRevolution);

				cubeRotator.start();
			}
		});
	}

	protected void supportStopRotationButton() {
		Button stopRotationButton = photoCubeController.getStopRotationButton();

		stopRotationButton.setOnAction(
				new EventHandler<javafx.event.ActionEvent>() {

					@Override
					public void handle(javafx.event.ActionEvent event) {

						if (cubeRotator == null) {
							cubeRotator = new CubeRotator(cube, 60.0);
						}

						cubeRotator.stop();
					}
				});
	}
}
