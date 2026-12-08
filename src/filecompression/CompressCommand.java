package filecompression;

import java.io.File;

/** Stores the arguments for one compress request. */
public class CompressCommand implements Command {
    private final CompressionManager manager;
    private final File source;
    private final File destination;
    private final String format;

    public CompressCommand(CompressionManager manager, File source, File destination, String format) {
        this.manager = manager;
        this.source = source;
        this.destination = destination;
        this.format = format;
    }

    @Override
    public void execute() {
        manager.compress(source, destination, format);
    }
}
