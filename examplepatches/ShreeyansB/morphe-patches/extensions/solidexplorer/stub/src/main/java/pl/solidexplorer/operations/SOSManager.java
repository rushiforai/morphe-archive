package pl.solidexplorer.operations;

import android.content.Intent;
import androidx.work.Data;
import java.util.Collection;
import pl.solidexplorer.filesystem.FileSystem;
import pl.solidexplorer.filesystem.SEFile;

public final class SOSManager {
    @SuppressWarnings("rawtypes")
    public static OperationJob enqueueJob(Class type, Collection sourceFiles, FileSystem sourceFileSystem,
                                          SEFile targetFile, FileSystem targetFileSystem, Intent intent, Data data) {
        throw new UnsupportedOperationException("Stub");
    }
}
