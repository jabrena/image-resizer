package info.jab.cli.adapter.out.imageio;

import info.jab.cli.domain.ImageFormat;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

final class JpegImageOutputWriter implements ImageOutputWriter {

    @Override
    public ImageFormat format() {
        return ImageFormat.JPEG;
    }

    @Override
    public void write(BufferedImage image, Path output, float jpegQuality) throws IOException {
        ImageWriter writer = ImageIO.getImageWritersByFormatName(format().writerFormatName()).next();
        ImageWriteParam params = writer.getDefaultWriteParam();
        params.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        params.setCompressionQuality(jpegQuality);

        try (ImageOutputStream out = ImageIO.createImageOutputStream(output.toFile())) {
            writer.setOutput(out);
            writer.write(null, new IIOImage(image, null, null), params);
        } finally {
            writer.dispose();
        }
    }
}
