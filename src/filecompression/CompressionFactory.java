package filecompression;

/** Creates the strategy requested by the user. */
public class CompressionFactory {
    public CompressionStrategy create(String format) {
        if ("ZIP".equals(format)) {
            return new ZipStrategy();
        }
        if ("GZIP".equals(format)) {
            return new GzipStrategy();
        }
        throw new IllegalArgumentException("Choose ZIP or GZIP.");
    }
}
