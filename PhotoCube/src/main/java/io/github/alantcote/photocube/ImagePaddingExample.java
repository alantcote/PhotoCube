package io.github.alantcote.photocube;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.stage.Stage;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;

public class ImagePaddingExample extends Application {

    /**
     * Pads an image with a given color and returns a new Image.
     * @param original The original image.
     * @param padding The padding size in pixels.
     * @param padColor The color of the padding.
     * @return A new Image with padding applied.
     */
	public static Image padImage(Image original, int padding, Color padColor) {
        int newWidth = (int) original.getWidth() + padding * 2;
        int newHeight = (int) original.getHeight() + padding * 2;

        // Create a canvas to draw the padded image
        Canvas canvas = new Canvas(newWidth, newHeight);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Fill background with padding color
        gc.setFill(padColor);
        gc.fillRect(0, 0, newWidth, newHeight);

        // Draw original image centered with padding
        gc.drawImage(original, padding, padding);

        // Snapshot canvas into a WritableImage
        WritableImage paddedImage = new WritableImage(newWidth, newHeight);
        canvas.snapshot(null, paddedImage);

        return paddedImage;
    }
    
    public static Image padImageToSquare(Image original, Color padColor) {
    	int originalWidth = (int) original.getWidth();
    	int originalHeight = (int) original.getHeight();
    	int squareSize = Math.max(originalWidth, originalHeight);

        // Create a canvas to draw the padded image
        Canvas canvas = new Canvas(squareSize, squareSize);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        
        int newX = 0;
        int newY = 0;
        
        if (originalWidth > originalHeight) {
        	// landscape
        	newY = (squareSize - originalHeight) / 2;
        } else {
            if (originalWidth < originalHeight) {
            	// portrait
            	newX = (squareSize - originalWidth) / 2;
            }
        }

        // Fill background with padding color
        gc.setFill(padColor);
        gc.fillRect(0, 0, squareSize, squareSize);

        // Draw original image centered with padding
        gc.drawImage(original, newX, newY);

        // Snapshot canvas into a WritableImage
        WritableImage paddedImage = new WritableImage(squareSize, squareSize);
        canvas.snapshot(null, paddedImage);

        return paddedImage;
    }

    @Override
    public void start(Stage stage) {
        // Load original image
        Image originalImage = new Image("https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRUxGOxv2k2D7YhuIklF5qBNt9Y9p9CaU7lnX1QZdVEaA&s=10");

        // Pad image with red color
//        Image paddedImage = padImage(originalImage, 50, Color.RED);
        Image paddedImage = padImageToSquare(originalImage, Color.RED);

        // Create ImageView to preview
        ImageView iv = new ImageView(paddedImage);
        iv.setPreserveRatio(true);

        // Create PhongMaterial with padded image as diffuse map
        PhongMaterial material = new PhongMaterial();
        material.setDiffuseMap(paddedImage);

        // Apply material to a 3D box
        Box box = new Box(200, 200, 200);
        box.setMaterial(material);
        AnchorPane ap = new AnchorPane(iv);

        // Show both ImageView and 3D box in scene
        Scene scene = new Scene(ap); // For preview; replace with 3D scene if needed
        stage.setScene(scene);
        stage.setTitle("JavaFX Image Padding Example");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
