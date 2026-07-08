package info.jab.cli.application.port.in;

import java.io.IOException;
import java.nio.file.Path;

public interface ResizeImageUseCase {

    Path resize(ResizeImageCommand command) throws IOException;
}
