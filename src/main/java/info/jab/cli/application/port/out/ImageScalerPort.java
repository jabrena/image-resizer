package info.jab.cli.application.port.out;

import info.jab.cli.domain.ImageFormat;
import info.jab.cli.domain.ImageSize;
import java.awt.image.BufferedImage;

public interface ImageScalerPort {

    BufferedImage resize(BufferedImage source, ImageSize targetSize, ImageFormat outputFormat);
}
