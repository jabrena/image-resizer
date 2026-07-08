package info.jab.cli.adapter.out.imageio;

import info.jab.cli.application.port.out.ImageReaderPort;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;

public final class ImageIoImageReader implements ImageReaderPort {

    @Override
    public BufferedImage read(Path input) throws IOException {
        BufferedImage source = ImageIO.read(input.toFile());
        if (source == null) {
            throw new IOException("Unsupported or unreadable image: " + input);
        }
        return source;
    }
}
