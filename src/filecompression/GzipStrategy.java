package filecompression;

import java.io.*;
import java.util.zip.*;

/** Writes and reads a single file using GZIP. */
public class GzipStrategy implements CompressionStrategy {
    private final FileHandler files = FileHandler.getInstance();

    @Override
    public void compress(File source, File destination) throws IOException {
        try (InputStream input = files.openInput(source);
                OutputStream fileOutput = files.openOutput(destination);
                GZIPOutputStream output = new GZIPOutputStream(fileOutput)) {
            files.copy(input, output);
        }
    }

    @Override
    public void decompress(File source, File destination) throws IOException {
        try (InputStream fileInput = files.openInput(source);
                GZIPInputStream input = new GZIPInputStream(fileInput);
                OutputStream output = files.openOutput(destination)) {
            files.copy(input, output);
        }
    }
}
