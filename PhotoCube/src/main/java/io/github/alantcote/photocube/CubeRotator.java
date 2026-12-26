package io.github.alantcote.photocube;

import javafx.animation.AnimationTimer;
import javafx.scene.transform.Rotate;

public class CubeRotator extends AnimationTimer {

	public static final double DEFAULTSECONDSPERREVOLUTION = 60.0;
	public static final double DEGREESPERREVOLUTION = 360.0;
	public static final double STEPSPERREVOLUTION = 60.0;
	public static final double DEFAULTDEGREESPERSTEP =
			DEGREESPERREVOLUTION / STEPSPERREVOLUTION;
	private static final double NANOSPERSECOND = 1000000000.0;
	private static final double STEPSPERSECOND = 30.0;
	
	protected Cube cube = null;
	
	protected double degreesPerStep = DEFAULTDEGREESPERSTEP;
	
	protected long lastRotationNanos = 0;

	protected long nanosPerStep = 0;
	
	protected double secondsPerRevolution = DEFAULTSECONDSPERREVOLUTION;
	protected Rotate yRot;
	
	public CubeRotator(Cube aCube, double secsPerRevolution, Rotate yRot) {
		super();
		
		cube = aCube;
		this.yRot = yRot;
		
		setSecondsPerRevolution(secsPerRevolution);
	}
	
	public double getSecondsPerRevolution() {
		return secondsPerRevolution;
	}

	@Override
	public void handle(long now) {
		long interval = now - lastRotationNanos;
		
		if (interval >= nanosPerStep) {
			lastRotationNanos = now;
			
			performRotationStep();
		}
	}

	public void setSecondsPerRevolution(double secondsPerRevolution) {
		double secondsPerStep = 1.0 / STEPSPERSECOND;
		
		this.secondsPerRevolution = secondsPerRevolution;
		
		nanosPerStep = (long) (secondsPerStep * NANOSPERSECOND);
		
		double stepsPerRevolution = secondsPerRevolution / secondsPerStep;
		
		degreesPerStep = DEGREESPERREVOLUTION / stepsPerRevolution;
		
//		System.out.println("CubeRotator.setSecondsPerRevolution(): secondsPerStep = " + secondsPerStep);
	}

	protected void performRotationStep() {
		yRot.setAngle((yRot.getAngle() + degreesPerStep) % 360.0);
	}

}
