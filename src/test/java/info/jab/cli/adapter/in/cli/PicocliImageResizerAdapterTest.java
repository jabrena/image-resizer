package info.jab.cli.adapter.in.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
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
            "--quality", "0.75"
        });

        assertEquals(0, exitCode);
        ResizeImageCommand command = useCase.commands().getFirst();
        assertEquals(Path.of("input.jpg"), command.input());
        assertEquals(Path.of("output.jpg"), command.output());
        assertEquals(120, command.requestedSize().width());
        assertNull(command.requestedSize().height());
        assertEquals(0.75f, command.jpegQuality());
    }

    @Test
    void acceptsWidthWithoutHeight() {
        RecordingResizeImageUseCase useCase = new RecordingResizeImageUseCase();

        int exitCode = new PicocliImageResizerAdapter(useCase).execute(new String[] {
            "--input", "input.png",
            "--output", "output.png",
            "--width", "600"
        });

        assertEquals(0, exitCode);
        ResizeImageCommand command = useCase.commands().getFirst();
        assertEquals(600, command.requestedSize().width());
        assertNull(command.requestedSize().height());
    }

    @Test
    void acceptsHeightWithoutWidth() {
        RecordingResizeImageUseCase useCase = new RecordingResizeImageUseCase();

        int exitCode = new PicocliImageResizerAdapter(useCase).execute(new String[] {
            "--input", "input.png",
            "--output", "output.png",
            "--height", "300"
        });

        assertEquals(0, exitCode);
        ResizeImageCommand command = useCase.commands().getFirst();
        assertNull(command.requestedSize().width());
        assertEquals(300, command.requestedSize().height());
    }

    @Test
    void usesDefaultOutputWhenOutputIsOmitted() {
        RecordingResizeImageUseCase useCase = new RecordingResizeImageUseCase();

        int exitCode = new PicocliImageResizerAdapter(useCase).execute(new String[] {
            "--input", "input.png",
            "--width", "600"
        });

        assertEquals(0, exitCode);
        ResizeImageCommand command = useCase.commands().getFirst();
        assertEquals(Path.of("input-new.png"), command.output());
    }

    @Test
    void usesDefaultOutputNextToInputWhenOutputIsOmitted() {
        RecordingResizeImageUseCase useCase = new RecordingResizeImageUseCase();

        int exitCode = new PicocliImageResizerAdapter(useCase).execute(new String[] {
            "--input", "images/photo.sample.jpeg",
            "--height", "300"
        });

        assertEquals(0, exitCode);
        ResizeImageCommand command = useCase.commands().getFirst();
        assertEquals(Path.of("images/photo.sample-new.jpeg"), command.output());
    }

    @Test
    void usesInputAsOutputWhenOverwriteIsEnabled() {
        RecordingResizeImageUseCase useCase = new RecordingResizeImageUseCase();

        int exitCode = new PicocliImageResizerAdapter(useCase).execute(new String[] {
            "--input", "input.png",
            "--width", "600",
            "--overwrite"
        });

        assertEquals(0, exitCode);
        ResizeImageCommand command = useCase.commands().getFirst();
        assertEquals(Path.of("input.png"), command.output());
    }

    @Test
    void rejectsOverwriteWithOutput() {
        RecordingResizeImageUseCase useCase = new RecordingResizeImageUseCase();
        StringWriter err = new StringWriter();

        int exitCode = new PicocliImageResizerAdapter(useCase).execute(
            new String[] {
                "--input", "input.png",
                "--output", "output.png",
                "--width", "600",
                "--overwrite"
            },
            new PrintWriter(err)
        );

        assertEquals(1, exitCode);
        assertTrue(err.toString().contains("Overwrite cannot be used with output"));
        assertTrue(useCase.commands().isEmpty());
    }

    @Test
    void rejectsMissingWidthAndHeight() {
        RecordingResizeImageUseCase useCase = new RecordingResizeImageUseCase();
        StringWriter err = new StringWriter();

        int exitCode = new PicocliImageResizerAdapter(useCase).execute(
            new String[] {
                "--input", "input.png",
                "--output", "output.png"
            },
            new PrintWriter(err)
        );

        assertEquals(1, exitCode);
        assertTrue(err.toString().contains("Width or height must be provided"));
        assertTrue(useCase.commands().isEmpty());
    }

    @Test
    void rejectsWidthAndHeightTogether() {
        RecordingResizeImageUseCase useCase = new RecordingResizeImageUseCase();
        StringWriter err = new StringWriter();

        int exitCode = new PicocliImageResizerAdapter(useCase).execute(
            new String[] {
                "--input", "input.png",
                "--output", "output.png",
                "--width", "600",
                "--height", "300"
            },
            new PrintWriter(err)
        );

        assertEquals(1, exitCode);
        assertTrue(err.toString().contains("Width and height cannot be used together"));
        assertTrue(useCase.commands().isEmpty());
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
        assertTrue(normalizedHelp.contains("Defaults to <input-name>-new.<extension>"));
        assertTrue(normalizedHelp.contains("Overwrite the input file"));
        assertTrue(normalizedHelp.contains("Cannot be used with --height"));
        assertTrue(normalizedHelp.contains("Cannot be used with --width"));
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
