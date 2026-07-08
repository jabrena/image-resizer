package info.jab.cli.adapter.in.picocli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import info.jab.cli.application.port.in.ResizeImageCommand;
import info.jab.cli.application.port.in.ResizeImageUseCase;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

class PicocliImageResizerAdapterTest {

    @Test
    void resizesImageThroughInboundAdapter() {
        RecordingResizeImageUseCase useCase = new RecordingResizeImageUseCase();

        int exitCode = new PicocliImageResizerAdapter(useCase).execute(new String[] {
            "--input", "input.jpg",
            "--output", "output.jpg",
            "--width", "120",
            "--height", "80",
            "--quality", "0.75"
        });

        assertEquals(0, exitCode);
        ResizeImageCommand command = useCase.commands().getFirst();
        assertEquals(Path.of("input.jpg"), command.input());
        assertEquals(Path.of("output.jpg"), command.output());
        assertEquals(120, command.targetSize().width());
        assertEquals(80, command.targetSize().height());
        assertEquals(0.75f, command.jpegQuality());
    }

    @Test
    void printsPicocliHelp() {
        StringWriter out = new StringWriter();
        CommandLine commandLine = new CommandLine(new PicocliImageResizerAdapter(new RecordingResizeImageUseCase()));
        commandLine.setOut(new PrintWriter(out));

        int exitCode = commandLine.execute("--help");

        String normalizedHelp = out.toString().replaceAll("\\s+", " ");
        assertEquals(0, exitCode);
        assertTrue(normalizedHelp.contains("Usage: image-resizer"));
        assertTrue(normalizedHelp.contains("Ignored for PNG output"));
    }

    private static final class RecordingResizeImageUseCase implements ResizeImageUseCase {

        private final List<ResizeImageCommand> commands = new ArrayList<>();

        @Override
        public Path resize(ResizeImageCommand command) throws IOException {
            commands.add(command);
            return command.output();
        }

        List<ResizeImageCommand> commands() {
            return commands;
        }
    }
}
