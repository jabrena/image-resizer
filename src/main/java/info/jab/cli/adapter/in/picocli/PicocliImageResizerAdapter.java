package info.jab.cli.adapter.in.picocli;

import info.jab.cli.application.port.in.ResizeImageCommand;
import info.jab.cli.application.port.in.ResizeImageUseCase;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.Callable;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(
    name = "image-resizer",
    mixinStandardHelpOptions = true,
    version = "image-resizer 1.0",
    description = "Resizes PNG and JPEG images."
)
public final class PicocliImageResizerAdapter implements Callable<Integer> {

    private final ResizeImageUseCase useCase;

    @Option(names = {"-i", "--input"}, required = true, description = "Input .png, .jpg, or .jpeg file.")
    private Path input;

    @Option(names = {"-o", "--output"}, required = true, description = "Output .png, .jpg, or .jpeg file.")
    private Path output;

    @Option(names = {"-W", "--width"}, required = true, description = "Target width in pixels.")
    private int width;

    @Option(names = {"-H", "--height"}, required = true, description = "Target height in pixels.")
    private int height;

    @Option(
        names = {"-q", "--quality"},
        defaultValue = "0.85",
        description = "JPEG output quality from 0.0 to 1.0. Ignored for PNG output. Default: ${DEFAULT-VALUE}."
    )
    private float jpegQuality;

    public PicocliImageResizerAdapter(ResizeImageUseCase useCase) {
        this.useCase = Objects.requireNonNull(useCase, "useCase");
    }

    public int execute(String[] args) {
        return new CommandLine(this).execute(args);
    }

    @Override
    public Integer call() throws IOException {
        useCase.resize(ResizeImageCommand.of(input, output, width, height, jpegQuality));
        return 0;
    }
}
