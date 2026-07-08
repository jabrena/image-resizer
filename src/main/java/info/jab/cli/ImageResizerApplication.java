package info.jab.cli;

import info.jab.cli.adapter.in.picocli.PicocliImageResizerAdapter;
import info.jab.cli.adapter.out.imageio.AwtImageScaler;
import info.jab.cli.adapter.out.imageio.ImageIoImageReader;
import info.jab.cli.adapter.out.imageio.ImageIoImageWriter;
import info.jab.cli.application.port.in.ResizeImageUseCase;
import info.jab.cli.application.service.ResizeImageService;

public final class ImageResizerApplication {

    private ImageResizerApplication() {
    }

    public static void main(String[] args) {
        System.exit(run(args));
    }

    static int run(String[] args) {
        ResizeImageUseCase useCase = new ResizeImageService(
            new ImageIoImageReader(),
            new AwtImageScaler(),
            new ImageIoImageWriter()
        );
        return new PicocliImageResizerAdapter(useCase).execute(args);
    }
}
