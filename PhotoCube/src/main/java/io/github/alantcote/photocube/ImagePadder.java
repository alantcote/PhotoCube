package io.github.alantcote.photocube;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

/**
 * A wrapper for static methods used to pad images out to square.
 */
public class ImagePadder {

    /**
     * Pad an image with a given color and returns a new Image.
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
    
	/**
	 * Pad an image to square.
	 * @param original The original image.
	 * @param padColor The color for the padding.
	 * @return The padded (square) image.
	 */
    public static WritableImage padImageToSquare(Image original, Color padColor) {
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

}
