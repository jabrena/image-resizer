package info.jab.cli.application.service;

import info.jab.cli.application.port.in.ResizeImageCommand;
import info.jab.cli.application.port.in.ResizeImageUseCase;
import info.jab.cli.application.port.out.ImageReaderPort;
import info.jab.cli.application.port.out.ImageScalerPort;
import info.jab.cli.application.port.out.ImageWriterPort;
import info.jab.cli.domain.ImageFormat;
import info.jab.cli.domain.ImageSize;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

public final class ResizeImageService implements ResizeImageUseCase {

    private final ImageReaderPort imageReader;
    private final ImageScalerPort imageScaler;
    private final ImageWriterPort imageWriter;

    public ResizeImageService(ImageReaderPort imageReader, ImageScalerPort imageScaler, ImageWriterPort imageWriter) {
        this.imageReader = Objects.requireNonNull(imageReader, "imageReader");
        this.imageScaler = Objects.requireNonNull(imageScaler, "imageScaler");
        this.imageWriter = Objects.requireNonNull(imageWriter, "imageWriter");
    }

    @Override
    public Path resize(ResizeImageCommand command) throws IOException {
        Objects.requireNonNull(command, "command");

        ImageFormat outputFormat = ImageFormat.from(command.output());
        BufferedImage source = imageReader.read(command.input());
        ImageSize targetSize = command.targetSize(new ImageSize(source.getWidth(), source.getHeight()));
        BufferedImage resized = imageScaler.resize(source, targetSize, outputFormat);
        imageWriter.write(resized, command.output(), outputFormat, command.jpegQuality());
        return command.output();
    }
}
