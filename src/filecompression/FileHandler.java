package filecompression;

import java.io.*;

/** Opens file streams and copies bytes for both compression formats. */
public final class FileHandler {
    private static final FileHandler INSTANCE = new FileHandler();

    private FileHandler() {
    }

    public static FileHandler getInstance() {
        return INSTANCE;
    }

    public InputStream openInput(File file) throws IOException {
        return new BufferedInputStream(new FileInputStream(file));
    }

    public OutputStream openOutput(File file) throws IOException {
        return new BufferedOutputStream(new FileOutputStream(file));
    }

    public void copy(InputStream input, OutputStream output) throws IOException {
        byte[] buffer = new byte[4096];
        int bytesRead;
        // Each read fills part or all of the buffer. -1 means end of input.
        while ((bytesRead = input.read(buffer)) != -1) {
            output.write(buffer, 0, bytesRead);
        }
    }
}
