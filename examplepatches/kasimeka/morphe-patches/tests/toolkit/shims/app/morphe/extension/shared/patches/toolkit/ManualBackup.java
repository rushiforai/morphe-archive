package app.morphe.extension.shared.patches.toolkit;

import android.content.Context;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Test stand-in: records which keys the engine asked Photos to upload or withdraw. */
final class ManualBackup {
    static final List<String> started = new ArrayList<>();
    static final List<String> withdrawn = new ArrayList<>();

    private ManualBackup() {}

    static void start(Context context, int accountId, Collection<String> dedupKeys) {
        started.addAll(dedupKeys);
    }

    static void cancel(Context context, int accountId, Collection<String> dedupKeys) {
        withdrawn.addAll(dedupKeys);
    }
}
