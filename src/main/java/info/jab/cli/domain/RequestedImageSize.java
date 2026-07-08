package info.jab.cli.domain;

import java.util.Objects;

public record RequestedImageSize(Integer width, Integer height) {

    public RequestedImageSize {
        if (width == null && height == null) {
            throw new IllegalArgumentException("Width or height must be provided");
        }
        if (width != null && height != null) {
            throw new IllegalArgumentException("Width and height cannot be used together");
        }
        validatePositive(width, "Width");
        validatePositive(height, "Height");
    }

    public ImageSize resolve(ImageSize sourceSize) {
        Objects.requireNonNull(sourceSize, "sourceSize");

        if (width != null) {
            return new ImageSize(width, scaledDimension(width, sourceSize.height(), sourceSize.width()));
        }
        return new ImageSize(scaledDimension(height, sourceSize.width(), sourceSize.height()), height);
    }

    private static void validatePositive(Integer value, String label) {
        if (value != null && value <= 0) {
            throw new IllegalArgumentException(label + " must be greater than zero");
        }
    }

    private static int scaledDimension(int targetDimension, int sourceOtherDimension, int sourceSameDimension) {
        long scaled = Math.round((double) targetDimension * sourceOtherDimension / sourceSameDimension);
        if (scaled > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Calculated image dimension is too large");
        }
        return (int) Math.max(1L, scaled);
    }
}
