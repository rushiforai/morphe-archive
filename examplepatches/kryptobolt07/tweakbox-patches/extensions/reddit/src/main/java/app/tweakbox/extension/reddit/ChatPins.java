package app.tweakbox.extension.reddit;

import android.util.Log;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Run the SDK's own non-suspending pin and membership reducers inside its first mutable page. */
public final class ChatPins {
    private static final String TAG = "TweakboxChatSpeed";

    public static void prime(Object loader, List<?> pins, List<?> page, Object continuation) {
        try {
            if (pins.isEmpty() || !ExtraFeatures.read(ChatSpeed.PINS)) return;
            boolean log = Diagnostics.RECORDING;
            long start = log ? System.nanoTime() : 0;
            Set<Object> missing = missing(pins, page, ChatPins::id);
            List<?> updates = missing.isEmpty() ? null : new ArrayList<>(summaries(loader, missing).values());
            applyPins(loader, pins, page, continuation);
            if (updates != null && !updates.isEmpty()) merge(loader, updates, page, continuation);
            if (log && Diagnostics.RECORDING) Diagnostics.event("pins=" + pins.size() + " missing=" + missing.size()
                    + " summaries=" + (updates == null ? 0 : updates.size()) + " rows=" + page.size()
                    + " ms=" + ChatSpeed.elapsed(start));
        } catch (RuntimeException | LinkageError ignored) {
            Log.w(TAG, "Keeping native queued pin update");
        }
    }

    static Set<Object> missing(List<?> pins, List<?> page, java.util.function.Function<Object, String> key) {
        Set<Object> missing = new HashSet<>(pins);
        for (Object row : page) missing.remove(key.apply(row));
        return missing;
    }

    private static String id(Object row) { throw new IllegalStateException(); }
    private static Map<?, ?> summaries(Object loader, Set<?> missing) { throw new IllegalStateException(); }
    private static void applyPins(Object loader, List<?> pins, List<?> rows, Object continuation) { throw new IllegalStateException(); }
    private static void merge(Object loader, List<?> updates, List<?> rows, Object continuation) { throw new IllegalStateException(); }
}
