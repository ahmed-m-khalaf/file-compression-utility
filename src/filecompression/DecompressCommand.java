package filecompression;

import java.io.File;

/** Stores the arguments for one decompress request. */
public class DecompressCommand implements Command {
    private final CompressionManager manager;
    private final File source;
    private final File destination;
    private final String format;

    public DecompressCommand(CompressionManager manager, File source, File destination, String format) {
        this.manager = manager;
        this.source = source;
        this.destination = destination;
        this.format = format;
    }

    @Override
    public void execute() {
        manager.decompress(source, destination, format);
    }
}
