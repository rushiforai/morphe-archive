package dev.jason.gboardpatches.extension.backuprestore.gboarddata;

import android.content.Context;
import java.util.*;

/** Settings-side access to GboardDataBackupManager. */
public interface GboardDataBackupGateway {
    interface Callback<T> { void onResult(T value, String error); }

    void inspect(Context context, Callback<GboardDataBackupResults.Inspection> callback);
    void export(Context context, Set<String> selectedIds, Callback<ExportedArchive> callback);
    void restore(Context context, byte[] archive, Set<String> selectedIds, Callback<GboardDataBackupResults.Restore> callback);

    final class ExportedArchive {
        private final byte[] data;
        private final int entryCount;
        private final List<String> failures;

        public ExportedArchive(byte[] data, int entryCount, List<String> failures) {
            this.data = data; this.entryCount = entryCount;
            this.failures = Collections.unmodifiableList(new ArrayList<>(failures));
        }

        public byte[] getData() { return data; }
        public int getEntryCount() { return entryCount; }
        public List<String> getFailures() { return failures; }
    }
}
