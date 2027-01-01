/**
 * 
 */
package io.github.alantcote.incubator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

/**
 * Program to separate photos having landscape vs. portrait aspect ratios.
 */
public class DivvyPhotos extends Application {
	
	/**
	 * The source directory.
	 */
	public static final String SOURCEDIR = "D:\\Pictures";
	
	/**
	 * The destination directory for landscape images.
	 */
	public static final String LANDSCAPEDIR = "D:\\PixLandscape";
	
	/**
	 * The destination directory for portrait images.
	 */
	public static final String PORTRAITDIR = "D:\\PixPortrait";
	
	/**
	 * Required no-argument constructor.
	 */
	public DivvyPhotos() {
		// nothing needs doing.
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void start(Stage stage) throws Exception {
		Path sourceDir = Path.of(SOURCEDIR);
		PathSearchVisitor pathSearchVisitor =
				new PathSearchVisitor(SOURCEDIR, LANDSCAPEDIR, PORTRAITDIR);

		// copy photos to the appropriate directory depending on aspect ratio
		try {
			Files.walkFileTree(sourceDir, pathSearchVisitor);
		} catch (IOException e) {
			System.err.println("DivvyPhotos: " + e.getLocalizedMessage());
			e.printStackTrace();
		}
		
		// report statistics: # photos processed, # landscape, # portrait
		System.out.println("DivvyPhotos: Results:");
		System.out.println(
				"regularFileCount = " +
						pathSearchVisitor.getRegularFileCount().get());
		System.out.println(
				"imageCount = " + pathSearchVisitor.getImageCount().get());
		System.out.println(
				"landscapeCount = " +
						pathSearchVisitor.getLandscapeCount().get());
		System.out.println(
				"portraitCount = " +
						pathSearchVisitor.getPortraitCount().get());
		System.out.println("otherCount = " +
				pathSearchVisitor.getOtherCount().get());
		
		Platform.exit();
	}

}
