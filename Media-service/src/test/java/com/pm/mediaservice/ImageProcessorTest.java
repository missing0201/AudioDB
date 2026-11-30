package com.pm.mediaservice;

import com.pm.mediaservice.exception.InvalidMediaException;
import com.pm.mediaservice.service.ImageProcessor;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class ImageProcessorTest {

    private final ImageProcessor processor = new ImageProcessor();

    private static byte[] image(int w, int h, String format) throws IOException {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, format, out);
        return out.toByteArray();
    }

    private static BufferedImage read(byte[] bytes) throws IOException {
        return ImageIO.read(new ByteArrayInputStream(bytes));
    }

    @Test
    void largeJpegIsResizedToMediumAndThumb() throws IOException {
        var result = processor.process(image(3000, 2000, "jpg"));
        assertEquals(1024, read(result.medium()).getWidth());
        assertEquals(320, read(result.thumb()).getWidth());
    }

    @Test
    void smallImageIsNotEnlarged() throws IOException {
        var result = processor.process(image(200, 100, "png"));
        assertEquals(200, read(result.medium()).getWidth());
    }

    @Test
    void nonImageBytesAreRejected() {
        byte[] text = "not an image".getBytes();
        assertThrows(InvalidMediaException.class, () -> processor.process(text));
    }

    @Test
    void gifIsRejected() throws IOException {
        assertThrows(InvalidMediaException.class, () -> processor.process(image(50, 50, "gif")));
    }
}