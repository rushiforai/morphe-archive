package app.template.extension.zalo.labels;

import java.lang.reflect.Method;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/** Startup helpers for Zalo's conversation labels (chat tags). */
public final class ConversationLabels {
    private ConversationLabels() { }

    private static final String TAG = "ConversationLabels";

    private static volatile boolean startupSyncDone;
    private static volatile Method tagVersionMethod;

    /**
     * Hook for the periodic "UpdateMainThread" chat-tag sync check (now - lastSync >= interval).
     * Returns 0 (forcing the sync) once per process when no tag data was ever synced (local tag
     * version <= 0); otherwise the real last-sync timestamp. Any failure returns lastSync unchanged.
     */
    public static long lastTagSync(long lastSync) {
        if (startupSyncDone) return lastSync;
        try {
            if (localTagVersion() > 0) return lastSync;
            startupSyncDone = true;
            return 0L;
        } catch (Throwable failure) {
            startupSyncDone = true; // do not retry reflection every tick
            NezumiLog.swallowedOnce(Patch.CONVERSATION_LABELS, TAG, "tag version unavailable, sync left to Zalo", failure);
            return lastSync;
        }
    }

    /** bo4.h(): static int returning the local chat-tag data version. */
    private static int localTagVersion() throws Exception {
        Method method = tagVersionMethod;
        if (method == null) {
            method = Class.forName("bo4").getMethod("h");
            tagVersionMethod = method;
        }
        return ((Number) method.invoke(null)).intValue();
    }
}
