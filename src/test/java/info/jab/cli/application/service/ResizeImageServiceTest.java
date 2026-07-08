package info.jab.cli.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import info.jab.cli.adapter.out.fs.AwtImageScaler;
import info.jab.cli.adapter.out.fs.ImageIoImageReader;
import info.jab.cli.adapter.out.fs.ImageIoImageWriter;
import info.jab.cli.application.port.in.ResizeImageCommand;
import info.jab.cli.domain.ImageFormat;
import java.awt.image.BufferedImage;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ResizeImageServiceTest {

    @TempDir
    Path tempDir;

    @ParameterizedTest
    @CsvSource({
        "the-first-pr.png,resized.png,153",
        "hexagonal-architecture-explained.jpg,resized.jpg,371",
        "menos-software-mas-impacto.jpg,resized.jpeg,360"
    })
    void resizesPngAndJpegImages(String resourceName, String outputName, int expectedHeight) throws Exception {
        Path output = tempDir.resolve("nested").resolve(outputName);
        ResizeImageService service = new ResizeImageService(
            new ImageIoImageReader(),
            new AwtImageScaler(),
            new ImageIoImageWriter()
        );

        service.resize(ResizeImageCommand.withDefaultQuality(resourcePath(resourceName), output, 240, null));

        assertTrue(Files.exists(output));
        BufferedImage resized = ImageIO.read(output.toFile());
        assertEquals(240, resized.getWidth());
        assertEquals(expectedHeight, resized.getHeight());
    }

    @Test
    void calculatesHeightFromWidthWhenHeightIsOmitted() throws Exception {
        Path output = tempDir.resolve("the-first-pr-v2.png");
        ResizeImageService service = new ResizeImageService(
            new ImageIoImageReader(),
            new AwtImageScaler(),
            new ImageIoImageWriter()
        );

        service.resize(ResizeImageCommand.withDefaultQuality(resourcePath("the-first-pr.png"), output, 600, null));

        assertTrue(Files.exists(output));
        BufferedImage resized = ImageIO.read(output.toFile());
        assertEquals(600, resized.getWidth());
        assertEquals(383, resized.getHeight());
    }

    @Test
    void calculatesWidthFromHeightWhenWidthIsOmitted() throws Exception {
        Path output = tempDir.resolve("the-first-pr-v2.png");
        ResizeImageService service = new ResizeImageService(
            new ImageIoImageReader(),
            new AwtImageScaler(),
            new ImageIoImageWriter()
        );

        service.resize(ResizeImageCommand.withDefaultQuality(resourcePath("the-first-pr.png"), output, null, 300));

        assertTrue(Files.exists(output));
        BufferedImage resized = ImageIO.read(output.toFile());
        assertEquals(470, resized.getWidth());
        assertEquals(300, resized.getHeight());
    }

    @Test
    void rejectsUnsupportedOutputFormats() {
        Path input = tempDir.resolve("input.gif");
        Path output = tempDir.resolve("output.gif");
        ResizeImageService service = new ResizeImageService(
            new ImageIoImageReader(),
            new AwtImageScaler(),
            new ImageIoImageWriter()
        );

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.resize(ResizeImageCommand.withDefaultQuality(input, output, 100, null))
        );

        assertTrue(exception.getMessage().contains("Only .png, .jpg, and .jpeg"));
    }

    @Test
    void rejectsInvalidDimensions() throws Exception {
        Path input = resourcePath("the-first-pr.png");
        Path output = tempDir.resolve("resized.png");

        assertThrows(IllegalArgumentException.class, () -> ResizeImageCommand.withDefaultQuality(input, output, 0, null));
        assertThrows(IllegalArgumentException.class, () -> ResizeImageCommand.withDefaultQuality(input, output, null, -1));
        assertThrows(IllegalArgumentException.class, () -> ResizeImageCommand.withDefaultQuality(input, output, null, null));
        assertThrows(IllegalArgumentException.class, () -> ResizeImageCommand.withDefaultQuality(input, output, 100, 100));
    }

    @Test
    void rejectsInvalidJpegQuality() throws Exception {
        Path input = resourcePath("hexagonal-architecture-explained.jpg");
        Path output = tempDir.resolve("resized.jpg");

        assertThrows(IllegalArgumentException.class, () -> ResizeImageCommand.of(input, output, 100, null, -0.1f));
        assertThrows(IllegalArgumentException.class, () -> ResizeImageCommand.of(input, output, 100, null, 1.1f));
    }

    @Test
    void detectsImageFormatFromOutputExtension() {
        assertEquals(ImageFormat.PNG, ImageFormat.from(Path.of("output.png")));
        assertEquals(ImageFormat.JPEG, ImageFormat.from(Path.of("output.jpg")));
        assertEquals(ImageFormat.JPEG, ImageFormat.from(Path.of("output.jpeg")));
    }

    private Path resourcePath(String name) throws URISyntaxException {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        return Path.of(Objects.requireNonNull(classLoader.getResource("images/" + name)).toURI());
    }
}
