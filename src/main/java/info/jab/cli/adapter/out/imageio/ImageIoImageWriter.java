package info.jab.cli.adapter.out.imageio;

import info.jab.cli.application.port.out.ImageWriterPort;
import info.jab.cli.domain.ImageFormat;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class ImageIoImageWriter implements ImageWriterPort {

    private final Map<ImageFormat, ImageOutputWriter> writers;

    public ImageIoImageWriter() {
        this(List.of(new PngImageOutputWriter(), new JpegImageOutputWriter()));
    }

    ImageIoImageWriter(List<ImageOutputWriter> writers) {
        this.writers = writersByFormat(writers);
    }

    @Override
    public void write(BufferedImage image, Path output, ImageFormat outputFormat, float jpegQuality) throws IOException {
        createParentDirectory(output);
        writerFor(outputFormat).write(image, output, jpegQuality);
    }

    private static Map<ImageFormat, ImageOutputWriter> writersByFormat(List<ImageOutputWriter> writers) {
        Objects.requireNonNull(writers, "writers");
        Map<ImageFormat, ImageOutputWriter> writersByFormat = new EnumMap<>(ImageFormat.class);
        for (ImageOutputWriter writer : writers) {
            ImageOutputWriter previous = writersByFormat.put(writer.format(), writer);
            if (previous != null) {
                throw new IllegalArgumentException("Duplicate image writer for format: " + writer.format());
            }
        }
        return Map.copyOf(writersByFormat);
    }

    private ImageOutputWriter writerFor(ImageFormat format) {
        ImageOutputWriter writer = writers.get(format);
        if (writer == null) {
            throw new IllegalStateException("No image writer available for format: " + format);
        }
        return writer;
    }

    private static void createParentDirectory(Path output) throws IOException {
        Path parent = output.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
    }
}
