package info.jab.cli.adapter.out.imageio;

import info.jab.cli.domain.ImageFormat;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

final class PngImageOutputWriter implements ImageOutputWriter {

    @Override
    public ImageFormat format() {
        return ImageFormat.PNG;
    }

    @Override
    public void write(BufferedImage image, Path output, float jpegQuality) throws IOException {
        try (OutputStream out = Files.newOutputStream(output)) {
            if (!ImageIO.write(image, format().writerFormatName(), out)) {
                throw new IOException("No PNG writer available");
            }
        }
    }
}
