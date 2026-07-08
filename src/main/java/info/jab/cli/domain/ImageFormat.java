package info.jab.cli.domain;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;

public enum ImageFormat {
    PNG("png", true, false, Set.of(".png")),
    JPEG("jpg", false, true, Set.of(".jpg", ".jpeg"));

    private final String writerFormatName;
    private final boolean alphaSupported;
    private final boolean whiteBackgroundRequired;
    private final Set<String> extensions;

    ImageFormat(String writerFormatName, boolean alphaSupported, boolean whiteBackgroundRequired, Set<String> extensions) {
        this.writerFormatName = writerFormatName;
        this.alphaSupported = alphaSupported;
        this.whiteBackgroundRequired = whiteBackgroundRequired;
        this.extensions = extensions;
    }

    public static ImageFormat from(Path path) {
        String fileName = path.getFileName().toString().toLowerCase(Locale.ROOT);
        for (ImageFormat format : values()) {
            if (format.hasExtension(fileName)) {
                return format;
            }
        }
        throw new IllegalArgumentException("Only .png, .jpg, and .jpeg images are supported: " + path);
    }

    public String writerFormatName() {
        return writerFormatName;
    }

    public boolean alphaSupported() {
        return alphaSupported;
    }

    public boolean whiteBackgroundRequired() {
        return whiteBackgroundRequired;
    }

    private boolean hasExtension(String fileName) {
        return extensions.stream().anyMatch(fileName::endsWith);
    }
}
