package info.jab.cli.adapter.out.imageio;

import info.jab.cli.domain.ImageFormat;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;

interface ImageOutputWriter {

    ImageFormat format();

    void write(BufferedImage image, Path output, float jpegQuality) throws IOException;
}
