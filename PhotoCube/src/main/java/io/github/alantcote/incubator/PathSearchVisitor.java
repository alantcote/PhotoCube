package io.github.alantcote.incubator;

import java.io.IOException;
import java.net.URI;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;

import io.github.alantcote.incubator.ImageLoader.LoadResult;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.scene.image.Image;

/**
 * A path visitor specialized to find and copy image files to different
 * destinations, depending on their respective aspect ratios.
 * 
 * The source directory structure is propagated to the destinations, as needed.
 */
public class PathSearchVisitor extends SimpleFileVisitor<Path> {
	/**
	 * The limiting image height.
	 */
	public static final double IMAGEHEIGHT = 800;

	/**
	 * The limiting image width.
	 */
	public static final double IMAGEWIDTH = 800;
	
	/**
	 * The number of image paths found.
	 */
	protected SimpleIntegerProperty imageCount = newSimpleIntegerProperty();

	/**
	 * The number of landscape images copied.
	 */
	protected SimpleIntegerProperty landscapeCount = newSimpleIntegerProperty();

	/**
	 * The landscape destination directory
	 */
	protected String landscapeDir;

	/**
	 * The number of paths that didn't fit in either category.
	 */
	protected SimpleIntegerProperty otherCount = newSimpleIntegerProperty();

	/**
	 * The number of portrait images copied.
	 */
	protected SimpleIntegerProperty portraitCount = newSimpleIntegerProperty();

	/**
	 * The portrait destination directory
	 */
	protected String portraitDir;

	/**
	 * The number of regular file paths found.
	 */
	protected SimpleIntegerProperty regularFileCount =
			newSimpleIntegerProperty();

	/**
	 * The source directory
	 */
	protected String sourceDir;

	public PathSearchVisitor(
			String sourceDir, String landscapeDir, String portraitDir) {
		super();
		
		// save the parameters for later
		this.sourceDir = sourceDir;
		this.landscapeDir = landscapeDir;
		this.portraitDir = portraitDir;
	}

	/**
	 * Handle the given file, distributing images and counting all others. 
	 * @param file The file to be analyzed and maybe distributed.
	 * @param attrs The attributes of the file.
	 * @throws IOException If distribute() throws one.
	 */
	protected void analyzeAndHandle(Path file, BasicFileAttributes attrs)
			throws IOException {
		if (attrs.isRegularFile()) {
			distribute(file);
			increment(regularFileCount);
		} else if (attrs.isDirectory()) {
			increment(otherCount);
		} else if (attrs.isSymbolicLink()) {
			increment(otherCount);
		} else {
			increment(otherCount);
		}
	}

	/**
	 * Distribute the given file.
	 * 
	 * If the given file is an image file, copy it to a the directory given by
	 * its aspect ratio. Otherwise, count the file as "other".
	 * @param file The file to distribute.
	 * @throws IOException If the file cannot be distributed.
	 */
	// there must be a way to refactor this to make it more readable!
	protected void distribute(Path file) throws IOException {
		if (file == null) {
			throw new NullPointerException("file is null");
		}

		// assume that file specifies a usable image file
		try {
			URI imageURI = file.toUri();
//			Image image = new Image(imageURI.toString(), IMAGEWIDTH,
//					IMAGEHEIGHT, true, false);
			LoadResult loadResult = 
					ImageLoader.loadWithWarningCapture(imageURI.toString());
			
//			if (image.isError() || image.getException() != null) {
//				System.err.println("\r\nError loading " + file);
//				
//				increment(otherCount);
			if (loadResult.isError) {
				System.err.println("\r\nError loading " + file);
				
				increment(otherCount);
				
				return;
			} else if (loadResult.exception != null) {
				System.err.println("\r\nException loading " + file);
				System.err.println(loadResult.exception.getLocalizedMessage());
				loadResult.exception.printStackTrace();
				
				increment(otherCount);
				
				return;
			} else if (loadResult.warning != null) {
				System.err.println("\r\nWarning loading " + file);
				System.err.println(loadResult.warning);
			}
			
			Image image = loadResult.image;
			double width = image.getWidth();
			double height = image.getHeight();

			increment(imageCount);
			
			boolean isPortrait = height > width;
			String relativeFileName =
					file.toString().substring(sourceDir.length());
			String destFileName = landscapeDir + relativeFileName;
			
			if (isPortrait) {
				destFileName = portraitDir + relativeFileName;
			}
			
			Path destPath = Path.of(destFileName);
			Path parentPath = destPath.getParent();
			
//			System.out.println(file.toString() + " --> " + destFileName);
			Files.createDirectories(parentPath);
			Files.copy(file, destPath, StandardCopyOption.COPY_ATTRIBUTES);
			
			if (isPortrait) {
				increment(portraitCount);
			} else {
				increment(landscapeCount);
			}
		} catch (IllegalArgumentException e) {
			// file does not specify a usable image file
			increment(otherCount);
		}
	}

	/**
	 * @return the imageCount
	 */
	public SimpleIntegerProperty getImageCount() {
		return imageCount;
	}

	/**
	 * @return the landscapeCount
	 */
	public SimpleIntegerProperty getLandscapeCount() {
		return landscapeCount;
	}

	/**
	 * @return the landscapeDir
	 */
	public String getLandscapeDir() {
		return landscapeDir;
	}

	/**
	 * @return the otherCount
	 */
	public SimpleIntegerProperty getOtherCount() {
		return otherCount;
	}

	/**
	 * @return the portraitCount
	 */
	public SimpleIntegerProperty getPortraitCount() {
		return portraitCount;
	}

	/**
	 * @return the regularFileCount
	 */
	public SimpleIntegerProperty getRegularFileCount() {
		return regularFileCount;
	}

	/**
	 * Increment the value stored in the given property.
	 * @param ip The property whose stored value is to be incremented.
	 */
	protected void increment(SimpleIntegerProperty ip) {
		ip.set(ip.get() + 1);
	}

	/**
	 * Determine whether a given path designates a readable file.
	 * @param file The path.
	 * @return True iff file designates a readable file.
	 */
	protected boolean isReadableFile(Path file) {
		return Files.isReadable(file);
	}

	/**
	 * Create a simple integer property object.
	 * @return a new object with its value set to zero.
	 */
	protected SimpleIntegerProperty newSimpleIntegerProperty() {
		return new SimpleIntegerProperty(0);
	}
	
	/**
	 * {@inheritDoc}
	 */
	@Override
	public FileVisitResult preVisitDirectory(
			Path dir, BasicFileAttributes attrs) throws IOException {

		if (!isReadableFile(dir)) {
			return FileVisitResult.SKIP_SUBTREE;
		}

		// indicate that something is happening
		System.out.print(".");
		
		return super.preVisitDirectory(dir, attrs);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public FileVisitResult visitFile(Path file, BasicFileAttributes attrs)
			throws IOException {
		if (isReadableFile(file)) {
			analyzeAndHandle(file, attrs);
		} else {
			increment(otherCount);
		}

		return FileVisitResult.CONTINUE;

	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public FileVisitResult visitFileFailed(Path file, IOException exc)
			throws IOException {
		otherCount.set(otherCount.get() + 1);

		return FileVisitResult.CONTINUE;
	}

}
