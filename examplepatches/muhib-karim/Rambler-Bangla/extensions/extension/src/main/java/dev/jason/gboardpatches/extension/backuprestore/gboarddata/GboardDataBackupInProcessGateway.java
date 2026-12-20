package dev.jason.gboardpatches.extension.backuprestore.gboarddata;

import android.content.Context;
import android.os.*;
import java.io.*;
import java.util.Set;
import java.util.concurrent.*;
import java.util.function.Supplier;

/** Gateway for settings that run in Gboard's own process. */
public final class GboardDataBackupInProcessGateway implements GboardDataBackupGateway {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "gboard-data-backup"); t.setDaemon(true); return t;
    });
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private final Supplier<GboardDataBackupBinding> binding;

    public GboardDataBackupInProcessGateway(Supplier<GboardDataBackupBinding> binding) { this.binding = binding; }

    @Override public void inspect(Context context, Callback<GboardDataBackupResults.Inspection> cb) {
        run(cb, () -> GboardDataBackupManager.inspect(context, requireBinding()));
    }

    @Override public void export(Context context, Set<String> selectedIds, Callback<ExportedArchive> cb) {
        run(cb, () -> {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            GboardDataBackupResults.Export r = GboardDataBackupManager.export(context, requireBinding(), out, selectedIds);
            return new ExportedArchive(out.toByteArray(), r.getEntryCount(), r.getFailures());
        });
    }

    @Override public void restore(Context context, byte[] archive, Set<String> selectedIds, Callback<GboardDataBackupResults.Restore> cb) {
        run(cb, () -> GboardDataBackupManager.restore(context, requireBinding(), new ByteArrayInputStream(archive), selectedIds));
    }

    private GboardDataBackupBinding requireBinding() {
        GboardDataBackupBinding b = binding == null ? null : binding.get();
        if (b == null) throw new IllegalStateException("Gboard backup framework is unavailable");
        return b;
    }

    private interface Work<T> { T run() throws Exception; }

    private static <T> void run(Callback<T> cb, Work<T> work) {
        EXECUTOR.execute(() -> {
            T val = null; String err = null;
            try { val = work.run(); } catch (Throwable f) { err = GboardDataBackupManager.describe(f); }
            T fv = val; String fe = err;
            MAIN.post(() -> cb.onResult(fv, fe));
        });
    }
}
