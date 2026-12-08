package filecompression;

import java.io.File;
import java.util.Arrays;
import java.util.List;

/** Shares validation while each concrete handler declares its own category and extensions. */
public abstract class FileTypeHandler {
    private final String typeName;
    private final List<String> extensions;

    protected FileTypeHandler(String typeName, String... extensions) {
        this.typeName = typeName;
        this.extensions = Arrays.asList(extensions.clone());
    }

    public final String getTypeName() {
        return typeName;
    }

    final boolean supportsExtension(String extension) {
        return extensions.contains(extension);
    }

    public final boolean isValidFile(File file) {
        return file.isFile() && file.canRead() && supportsExtension(FileTypeFactory.extensionOf(file));
    }
}
