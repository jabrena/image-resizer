package info.jab.cli.adapter.out.imageio;

import info.jab.cli.application.port.out.ImageScalerPort;
import info.jab.cli.domain.ImageFormat;
import info.jab.cli.domain.ImageSize;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

public final class AwtImageScaler implements ImageScalerPort {

    @Override
    public BufferedImage resize(BufferedImage source, ImageSize targetSize, ImageFormat outputFormat) {
        int imageType = outputFormat.alphaSupported() ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;
        BufferedImage target = new BufferedImage(targetSize.width(), targetSize.height(), imageType);

        Graphics2D graphics = target.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (outputFormat.whiteBackgroundRequired()) {
                graphics.setColor(Color.WHITE);
                graphics.fillRect(0, 0, targetSize.width(), targetSize.height());
            }

            graphics.drawImage(source, 0, 0, targetSize.width(), targetSize.height(), null);
        } finally {
            graphics.dispose();
        }

        return target;
    }
}
