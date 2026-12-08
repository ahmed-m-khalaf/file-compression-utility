package filecompression;

import java.io.*;
import java.util.zip.*;

/** Writes and reads a single file using ZIP. */
public class ZipStrategy implements CompressionStrategy {
    private final FileHandler files = FileHandler.getInstance();

    @Override
    public void compress(File source, File destination) throws IOException {
        try (InputStream input = files.openInput(source);
                OutputStream fileOutput = files.openOutput(destination);
                ZipOutputStream output = new ZipOutputStream(fileOutput)) {
            output.putNextEntry(new ZipEntry(source.getName()));
            files.copy(input, output);
            output.closeEntry();
        }
    }

    @Override
    public void decompress(File source, File destination) throws IOException {
        // Verify the archive has a readable ZIP directory.
        try (ZipFile archive = new ZipFile(source)) {
            if (archive.size() == 0) {
                throw new IOException("ZIP has no entries.");
            }
        }
        try (InputStream fileInput = files.openInput(source);
                ZipInputStream input = new ZipInputStream(fileInput);
                OutputStream output = files.openOutput(destination)) {
            ZipEntry entry = input.getNextEntry();
            if (entry == null || entry.isDirectory()) {
                throw new IOException("ZIP has no file as its first entry.");
            }
            // Use the chosen destination, never a path from the entry.
            files.copy(input, output);
            input.closeEntry();
        }
    }
}
