/**
 * 
 */
package io.github.alantcote.photocube;

import javafx.animation.AnimationTimer;

/**
 * An AnimationTimer that periodically replaces an image on a face.
 */
public class FaceReplacementAnimator extends AnimationTimer {

	/**
	 * The number of nanoseconds in a second.
	 */
	public static final double NANOSPERSECOND = 1000000000.0;
	
	/**
	 * The approximate number of seconds between image replacements.
	 */
	public static final double SECSPERREPLACEMENT = 30.0;
	
	/**
	 * The approximate number of image replacements per second.
	 */
	public static final double STEPSPERSECOND = 1.0 / SECSPERREPLACEMENT;
	
	/**
	 * The approximate number of nanoseconds betwen image replacement actionw.
	 */
	public static final double NANOSPERREPLACEMENT =
			SECSPERREPLACEMENT * NANOSPERSECOND;

	/**
	 * The helper object used to perform an image replacement.
	 */
	protected PhotoCube.ImageReplacer imageReplacer = null;
	
	/**
	 * The timestamp of the last image replacement.
	 */
	protected long lastReplacementNanos;

	/**
	 * Construct a new object.
	 * @param imageReplacer an object that can be used to load a random image
	 * 		onto a random face.
	 */
	public FaceReplacementAnimator(PhotoCube.ImageReplacer imageReplacer) {
		super();

		this.imageReplacer = imageReplacer;
	}

	/**
	 * Handle activation once per frame.
	 * @param now time per Animator.
	 */
	@Override
	public void handle(long now) {
		long interval = now - lastReplacementNanos;

		if (interval >= NANOSPERREPLACEMENT) {
			lastReplacementNanos = now;

			if (imageReplacer != null) {
				imageReplacer.replaceAnImage();
			}
		}
	}

}
