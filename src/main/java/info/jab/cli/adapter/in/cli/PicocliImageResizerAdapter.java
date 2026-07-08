package info.jab.cli.adapter.in.cli;

import info.jab.cli.application.port.in.ResizeImageCommand;
import info.jab.cli.application.port.in.ResizeImageUseCase;
import java.io.IOException;
import java.io.PrintWriter;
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

    @Option(
        names = {"-o", "--output"},
        description = "Output .png, .jpg, or .jpeg file. Defaults to <input-name>-new.<extension>."
    )
    private Path output;

    @Option(
        names = "--overwrite",
        description = "Overwrite the input file by using --input as the output path. Cannot be used with --output."
    )
    private boolean overwrite;

    @Option(
        names = {"-W", "--width"},
        description = "Target width in pixels. Cannot be used with --height."
    )
    private Integer width;

    @Option(
        names = {"-H", "--height"},
        description = "Target height in pixels. Cannot be used with --width."
    )
    private Integer height;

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
        return execute(args, new PrintWriter(System.err, true));
    }

    int execute(String[] args, PrintWriter err) {
        CommandLine commandLine = new CommandLine(this);
        commandLine.setErr(err);
        commandLine.setExecutionExceptionHandler((exception, parsedCommandLine, parseResult) -> {
            parsedCommandLine.getErr().println(exception.getMessage());
            return parsedCommandLine.getCommandSpec().exitCodeOnExecutionException();
        });
        return commandLine.execute(args);
    }

    @Override
    public Integer call() throws IOException {
        useCase.resize(ResizeImageCommand.of(input, outputOrDefault(), width, height, jpegQuality));
        return 0;
    }

    private Path outputOrDefault() {
        if (overwrite) {
            if (output != null) {
                throw new IllegalArgumentException("Overwrite cannot be used with output");
            }
            return input;
        }
        if (output != null) {
            return output;
        }

        String fileName = input.getFileName().toString();
        int extensionSeparator = fileName.lastIndexOf('.');
        if (extensionSeparator < 0) {
            return input.resolveSibling(fileName + "-new");
        }

        String baseName = fileName.substring(0, extensionSeparator);
        String extension = fileName.substring(extensionSeparator);
        return input.resolveSibling(baseName + "-new" + extension);
    }
}
