package info.jab.cli.application.port.out;

import info.jab.cli.domain.ImageFormat;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;

public interface ImageWriterPort {

    void write(BufferedImage image, Path output, ImageFormat outputFormat, float jpegQuality) throws IOException;
}
