package pl.solidexplorer.common.plugin.interfaces;

import pl.solidexplorer.filesystem.FileSystem;

public abstract class FileSystemContainer extends FileSystem {
    public FileSystem getContainer() {
        throw new UnsupportedOperationException("Stub");
    }
}
