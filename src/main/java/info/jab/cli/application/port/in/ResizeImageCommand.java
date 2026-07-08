package info.jab.cli.application.port.in;

import info.jab.cli.domain.ImageSize;
import info.jab.cli.domain.RequestedImageSize;
import java.nio.file.Path;
import java.util.Objects;

public record ResizeImageCommand(Path input, Path output, RequestedImageSize requestedSize, float jpegQuality) {

    public static final float DEFAULT_JPEG_QUALITY = 0.85f;

    public ResizeImageCommand {
        Objects.requireNonNull(input, "input");
        Objects.requireNonNull(output, "output");
        Objects.requireNonNull(requestedSize, "requestedSize");
        validateJpegQuality(jpegQuality);
    }

    public static ResizeImageCommand withDefaultQuality(Path input, Path output, Integer width, Integer height) {
        return new ResizeImageCommand(input, output, new RequestedImageSize(width, height), DEFAULT_JPEG_QUALITY);
    }

    public static ResizeImageCommand of(Path input, Path output, Integer width, Integer height, float jpegQuality) {
        return new ResizeImageCommand(input, output, new RequestedImageSize(width, height), jpegQuality);
    }

    public ImageSize targetSize(ImageSize sourceSize) {
        return requestedSize.resolve(sourceSize);
    }

    private static void validateJpegQuality(float jpegQuality) {
        if (jpegQuality < 0.0f || jpegQuality > 1.0f) {
            throw new IllegalArgumentException("JPEG quality must be between 0.0 and 1.0");
        }
    }
}
