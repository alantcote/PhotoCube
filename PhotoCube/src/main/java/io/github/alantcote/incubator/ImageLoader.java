/**
 * Donated by Grok.
 */
package io.github.alantcote.incubator;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import javafx.scene.image.Image;

/**
 * A loader for images that captures diagnostics.
 */
public class ImageLoader {
	public static class LoadResult {
		/**
		 * The result of image.getException().
		 */
		public final Exception exception;
		
		/**
		 * A freshly-loaded image.
		 */
		public final Image image;
		
		/**
		 * The result of image.isError().
		 */
		public final boolean isError;
		
		/**
		 * The text of any warning that was issued (null if no warning).
		 */
		public final String warning; // non-null if a warning was emitted

		/**
		 * Construct a new object.
		 * @param image The loaded image. 
		 * @param warning The text of the warning message.
		 */
		public LoadResult(Image image, String warning) {
			this.image = image;
			this.warning = warning;
			
			isError = image.isError();
			exception = image.getException();
		}
	}
	
	/**
	 * Synchronization lock.
	 */
	private static final Object ERR_LOCK = new Object();

	/**
	 * The limiting image height.
	 */
	public static final double IMAGEHEIGHT = 800;

	/**
	 * The limiting image width.
	 */
	public static final double IMAGEWIDTH = 800;

	/**
	 * Load an image.
	 * @param urlOrPath A URL or a path.
	 * @return Result of loading an image.
	 */
	public static LoadResult loadWithWarningCapture(String urlOrPath) {
		synchronized (ERR_LOCK) {
			PrintStream original = System.err;
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			PrintStream capture =
					new PrintStream(baos, true, StandardCharsets.UTF_8);

			try {
				System.setErr(capture);
				
				Image img = new Image(
						urlOrPath, IMAGEWIDTH, IMAGEHEIGHT, true, false);
				
				capture.flush();
				
				String msg = baos.toString(StandardCharsets.UTF_8).trim();

				msg = msg.isEmpty() ? null : msg;

				return new LoadResult(img, msg);
			} finally {
				System.setErr(original);
			}
		}
	}
}
