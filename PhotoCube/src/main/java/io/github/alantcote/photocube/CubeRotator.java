package io.github.alantcote.photocube;

import javafx.animation.AnimationTimer;
import javafx.scene.transform.Rotate;

/**
 * An AnimationTimer specialized to rotate a 3D cube periodically.
 */
public class CubeRotator extends AnimationTimer {
	
	/**
	 * The default number of seconds per revolution of the cube.
	 */
	public static final double DEFAULTSECONDSPERREVOLUTION = 15.0;
	
	/**
	 * The number of decrees of rotation that comprise a full revolution.
	 */
	public static final double DEGREESPERREVOLUTION = 360.0;
	
	/**
	 * The number of nanoseconds in a second.
	 */
	private static final double NANOSPERSECOND = 1000000000.0;
	
	/**
	 * The number of steps of animation per revolution.
	 */
	public static final double STEPSPERREVOLUTION = 60.0;
	
	/**
	 * The approximate number of animation steps per second.
	 */
	private static final double STEPSPERSECOND = 30.0;

	/**
	 * The default number of degrees per animation step.
	 */
	public static final double DEFAULTDEGREESPERSTEP =
			DEGREESPERREVOLUTION / STEPSPERREVOLUTION;
	
	/**
	 * The cube to be rotated.
	 */
	protected Cube cube = null;
	
	/**
	 * The calculated number of degrees of rotation per animation step.
	 */
	protected double degreesPerStep = DEFAULTDEGREESPERSTEP;
	
	/**
	 * The time stamp from the last rotation step.
	 */
	protected long lastRotationNanos = 0;

	/**
	 * The calculated approximate number of nanoseconds per rotation step.
	 */
	protected long nanosPerStep = 0;
	
	/**
	 * The desired number of seconds per full revolution.
	 */
	protected double secondsPerRevolution = DEFAULTSECONDSPERREVOLUTION;
	
	/**
	 * The current amount of rotation.
	 */
	protected Rotate yRot;
	
	/**
	 * Construct a new object.
	 * @param aCube The cube to rotate.
	 * @param secsPerRevolution The desired number of seconds per revolution.
	 * @param yRot The current amount of rotation.
	 */
	public CubeRotator(Cube aCube, double secsPerRevolution, Rotate yRot) {
		super();
		
		cube = aCube;
		this.yRot = yRot;
		
		setSecondsPerRevolution(secsPerRevolution);
	}
	
	/**
	 * Get the approximate number of seconds per revolution.
	 * @return
	 */
	public double getSecondsPerRevolution() {
		return secondsPerRevolution;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void handle(long now) {
		long interval = now - lastRotationNanos;
		
		if (interval >= nanosPerStep) {
			lastRotationNanos = now;
			
			performRotationStep();
		}
	}

	/**
	 * Perform a single step of rotation.
	 */
	protected void performRotationStep() {
		yRot.setAngle((yRot.getAngle() + degreesPerStep) % 360.0);
	}

	/**
	 * Set a new desired rotation pace.
	 * @param secondsPerRevolution The desired rotation pace.
	 */
	public void setSecondsPerRevolution(double secondsPerRevolution) {
		double secondsPerStep = 1.0 / STEPSPERSECOND;
		
		this.secondsPerRevolution = secondsPerRevolution;
		
		nanosPerStep = (long) (secondsPerStep * NANOSPERSECOND);
		
		double stepsPerRevolution = secondsPerRevolution / secondsPerStep;
		
		degreesPerStep = DEGREESPERREVOLUTION / stepsPerRevolution;
	}

}
