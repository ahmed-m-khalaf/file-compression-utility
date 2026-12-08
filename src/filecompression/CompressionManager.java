package filecompression;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** Coordinates one operation and reports its result to registered observers. */
public final class CompressionManager {
    private static final CompressionManager INSTANCE = new CompressionManager();

    private final CompressionFactory compressionFactory = new CompressionFactory();
    private final FileTypeFactory fileTypeFactory = new FileTypeFactory();
    private final List<CompressionObserver> observers = new ArrayList<>();

    private CompressionManager() {
    }

    public static CompressionManager getInstance() {
        return INSTANCE;
    }

    public void addObserver(CompressionObserver observer) {
        observers.add(observer);
    }

    public void compress(File source, File destination, String format) {
        process(source, destination, format, true);
    }

    public void decompress(File source, File destination, String format) {
        process(source, destination, format, false);
    }

    /** Validate, run the selected strategy, then report success or failure. */
    private void process(File source, File destination, String format, boolean compress) {
        String message;
        try {
            String type = "";
            validatePaths(source, destination);
            if (compress) {
                FileTypeHandler handler = fileTypeFactory.create(source);
                if (!handler.isValidFile(source)) {
                    throw new IOException("Cannot read the selected file.");
                }
                type = " (" + handler.getTypeName() + ")";
            }
            CompressionStrategy strategy = compressionFactory.create(format);
            writeResult(source, destination, strategy, compress);
            String action = compress ? "Compressed" : "Decompressed";
            message = action + type + ": " + destination.getName();
        } catch (IOException | IllegalArgumentException | SecurityException error) {
            message = "Failed: " + error.getMessage();
        }

        for (CompressionObserver observer : observers) {
            observer.onStatusChanged(message);
        }
    }

    private void validatePaths(File source, File destination) throws IOException {
        if (source == null || destination == null) {
            throw new IOException("Choose a source file and a destination.");
        }
        if (!source.isFile() || !source.canRead()) {
            throw new IOException("The source file is missing or unreadable.");
        }
        if (source.getCanonicalFile().equals(destination.getCanonicalFile())
                || (destination.exists() && Files.isSameFile(source.toPath(), destination.toPath()))) {
            throw new IOException("Choose a destination different from the source.");
        }
        if (destination.isDirectory()) {
            throw new IOException("Choose a file name for the destination.");
        }
    }

    /** Keep the existing destination intact until the strategy finishes. */
    private void writeResult(File source, File destination, CompressionStrategy strategy,
            boolean compress) throws IOException {
        Path target = destination.toPath().toAbsolutePath();
        Path temporary = Files.createTempFile(target.getParent(), "compression-", ".tmp");
        try {
            if (compress) {
                strategy.compress(source, temporary.toFile());
            } else {
                strategy.decompress(source, temporary.toFile());
            }
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
