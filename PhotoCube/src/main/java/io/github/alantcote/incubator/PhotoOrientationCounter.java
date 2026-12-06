package io.github.alantcote.incubator;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import javax.imageio.ImageIO;

public class PhotoOrientationCounter {

	public static void main(String[] args) throws IOException {
//		if (args.length == 0) {
//			System.out.println("Usage: java PhotoOrientationCounter <root-folder>");
//			return;
//		}

//		Path root = Paths.get(args[0]);
		Path root = Path.of("d:\\Pictures");

		AtomicInteger landscape = new AtomicInteger();
		AtomicInteger portrait = new AtomicInteger();
		AtomicInteger square = new AtomicInteger();
		AtomicInteger errors = new AtomicInteger();

		AtomicLong totalLandscapeSize = new AtomicLong();
		AtomicLong totalPortraitSize = new AtomicLong();
		AtomicLong totalSquareSize = new AtomicLong();

		Files.walkFileTree(root, new SimpleFileVisitor<Path>() {

			@Override
			public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
				String name = file.toString().toLowerCase();

				if (name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") || name.endsWith(".bmp")
						|| name.endsWith(".gif")) {

					try {
						BufferedImage img = ImageIO.read(file.toFile());
						if (img == null) {
							errors.incrementAndGet();
							return FileVisitResult.CONTINUE;
						}

						int w = img.getWidth();
						int h = img.getHeight();

						if (w > h) {
							landscape.incrementAndGet();
							totalLandscapeSize.addAndGet(attrs.size());
						} else if (h > w) {
							portrait.incrementAndGet();
							totalPortraitSize.addAndGet(attrs.size());
						} else {
							square.incrementAndGet();
							totalSquareSize.addAndGet(attrs.size());
						}

					} catch (Exception e) {
						errors.incrementAndGet();
					}
				}

				return FileVisitResult.CONTINUE;
			}
		});

		System.out.println("Landscape: " + landscape.get() +" (" + String.format(Locale.US, "%,d", totalLandscapeSize.longValue()) + " bytes)");
		System.out.println("Portrait: " + portrait.get() + " (" + String.format(Locale.US, "%,d", totalPortraitSize.longValue()) + " bytes)");
		System.out.println("Square: " + square.get() + " (" + String.format(Locale.US, "%,d", totalSquareSize.longValue()) + " bytes)");
		System.out.println("Unreadable files: " + errors.get());
	}
}