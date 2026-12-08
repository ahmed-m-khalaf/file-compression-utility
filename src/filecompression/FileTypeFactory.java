package filecompression;

import java.io.File;
import java.util.Locale;

/** Creates the supported handlers and selects one using the source file's extension. */
public class FileTypeFactory {
    // Handlers hold only category rules, so the same instances can serve successive requests.
    private final FileTypeHandler[] handlers = {
        new TextFileHandler(), new ImageFileHandler(), new VideoFileHandler()
    };

    public FileTypeHandler create(File file) {
        String extension = extensionOf(file);
        for (FileTypeHandler handler : handlers) {
            if (handler.supportsExtension(extension)) {
                return handler;
            }
        }
        throw new IllegalArgumentException("Unsupported file type. Choose a text, image, or video file.");
    }

    static String extensionOf(File file) {
        String name = file.getName();
        int dot = name.lastIndexOf('.');
        if (dot < 0) {
            return "";
        }
        return name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private static final class TextFileHandler extends FileTypeHandler {
        private TextFileHandler() {
            super("Text", "txt", "csv", "md");
        }
    }

    private static final class ImageFileHandler extends FileTypeHandler {
        private ImageFileHandler() {
            super("Image", "jpg", "jpeg", "png", "gif");
        }
    }

    private static final class VideoFileHandler extends FileTypeHandler {
        private VideoFileHandler() {
            super("Video", "mp4", "avi", "mkv");
        }
    }
}
