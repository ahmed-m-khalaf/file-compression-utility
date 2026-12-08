package filecompression;

import java.io.File;
import java.io.IOException;

/** Common operations for all supported compression formats. */
public interface CompressionStrategy {
    void compress(File source, File destination) throws IOException;
    void decompress(File source, File destination) throws IOException;
}
