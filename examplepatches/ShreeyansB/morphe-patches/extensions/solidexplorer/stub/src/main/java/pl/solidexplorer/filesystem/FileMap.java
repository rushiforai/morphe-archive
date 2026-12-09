package pl.solidexplorer.filesystem;

import java.util.List;

public abstract class FileMap {
    /**
     * Throws pl.solidexplorer.common.exceptions.SEException in the app.
     */
    public void add(SEFile file) throws Exception {
        throw new UnsupportedOperationException("Stub");
    }

    public List<SEFile> get(String path) {
        throw new UnsupportedOperationException("Stub");
    }

    public SEFile find(String path) {
        throw new UnsupportedOperationException("Stub");
    }
}
