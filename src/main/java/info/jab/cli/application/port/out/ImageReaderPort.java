package info.jab.cli.application.port.out;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;

public interface ImageReaderPort {

    BufferedImage read(Path input) throws IOException;
}
