package filecompression;

/** Receives the result of a compression or extraction operation. */
public interface CompressionObserver {
    void onStatusChanged(String message);
}
