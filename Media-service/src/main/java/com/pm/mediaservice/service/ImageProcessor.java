package com.pm.mediaservice.service;

import com.pm.mediaservice.exception.InvalidMediaException;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;

@Component
public class ImageProcessor {

    public record Processed(byte[] original, byte[] medium, byte[] thumb) {}

    private static final Set<String> ALLOWED_FORMATS = Set.of("jpeg", "png");
    private static final long MAX_PIXELS = 40_000_000L;   // guards against decompression bombs
    private static final int ORIGINAL_MAX_SIDE = 4096;
    private static final int MEDIUM_MAX_SIDE = 1024;
    private static final int THUMB_MAX_SIDE = 320;

    /** Validates the real file type from its bytes, then returns three clean JPEGs. */
    public Processed process(byte[] input) {
        int longestSide = validateAndMeasure(input);
        try {
            return new Processed(
                    render(input, longestSide, ORIGINAL_MAX_SIDE, 0.90),
                    render(input, longestSide, MEDIUM_MAX_SIDE, 0.85),
                    render(input, longestSide, THUMB_MAX_SIDE, 0.80));
        } catch (IOException | RuntimeException e) {
            throw new InvalidMediaException("Could not process image");
        }
    }

    /** Reads only the header, so a huge image is rejected before it is decoded. */
    private int validateAndMeasure(byte[] input) {
        try (ImageInputStream in = ImageIO.createImageInputStream(new ByteArrayInputStream(input))) {
            if (in == null) throw new InvalidMediaException("Not a readable image");

            Iterator<ImageReader> readers = ImageIO.getImageReaders(in);
            if (!readers.hasNext()) throw new InvalidMediaException("Unsupported or corrupt image");

            ImageReader reader = readers.next();
            try {
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                if (!ALLOWED_FORMATS.contains(format)) {
                    throw new InvalidMediaException("Only JPEG and PNG images are allowed");
                }
                reader.setInput(in, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if ((long) width * height > MAX_PIXELS) {
                    throw new InvalidMediaException("Image dimensions are too large");
                }
                return Math.max(width, height);
            } finally {
                reader.dispose();
            }
        } catch (IOException | IllegalArgumentException e) {
            throw new InvalidMediaException("Could not read image");
        }
    }

    private byte[] render(byte[] input, int longestSide, int maxSide, double quality) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        var builder = Thumbnails.of(new ByteArrayInputStream(input));
        if (longestSide > maxSide) {
            builder.size(maxSide, maxSide);   // keeps aspect ratio, fits inside the box
        } else {
            builder.scale(1.0);               // never enlarge small images
        }
        builder.imageType(BufferedImage.TYPE_INT_RGB)
                .outputFormat("jpg")
                .outputQuality(quality)
                .toOutputStream(out);
        return out.toByteArray();
    }
}