package info.jab.cli.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import info.jab.cli.adapter.out.imageio.AwtImageScaler;
import info.jab.cli.adapter.out.imageio.ImageIoImageReader;
import info.jab.cli.adapter.out.imageio.ImageIoImageWriter;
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
        "the-first-pr.png,resized.png",
        "hexagonal-architecture-explained.jpg,resized.jpg",
        "menos-software-mas-impacto.jpg,resized.jpeg"
    })
    void resizesPngAndJpegImages(String resourceName, String outputName) throws Exception {
        Path output = tempDir.resolve("nested").resolve(outputName);
        ResizeImageService service = new ResizeImageService(
            new ImageIoImageReader(),
            new AwtImageScaler(),
            new ImageIoImageWriter()
        );

        service.resize(ResizeImageCommand.withDefaultQuality(resourcePath(resourceName), output, 240, 160));

        assertTrue(Files.exists(output));
        BufferedImage resized = ImageIO.read(output.toFile());
        assertEquals(240, resized.getWidth());
        assertEquals(160, resized.getHeight());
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
            () -> service.resize(ResizeImageCommand.withDefaultQuality(input, output, 100, 100))
        );

        assertTrue(exception.getMessage().contains("Only .png, .jpg, and .jpeg"));
    }

    @Test
    void rejectsInvalidDimensions() throws Exception {
        Path input = resourcePath("the-first-pr.png");
        Path output = tempDir.resolve("resized.png");

        assertThrows(IllegalArgumentException.class, () -> ResizeImageCommand.withDefaultQuality(input, output, 0, 100));
        assertThrows(IllegalArgumentException.class, () -> ResizeImageCommand.withDefaultQuality(input, output, 100, -1));
    }

    @Test
    void rejectsInvalidJpegQuality() throws Exception {
        Path input = resourcePath("hexagonal-architecture-explained.jpg");
        Path output = tempDir.resolve("resized.jpg");

        assertThrows(IllegalArgumentException.class, () -> ResizeImageCommand.of(input, output, 100, 100, -0.1f));
        assertThrows(IllegalArgumentException.class, () -> ResizeImageCommand.of(input, output, 100, 100, 1.1f));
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
