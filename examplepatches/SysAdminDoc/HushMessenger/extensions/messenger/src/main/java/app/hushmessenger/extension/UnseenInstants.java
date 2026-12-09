package app.hushmessenger.extension;

import android.util.Log;
import java.util.Collections;
import java.util.List;

/**
 * View stories anonymously, for Instants too (#331). Messenger sends an Instant's seen from one WorkManager job,
 * MsgrQuicksnapMarkSeenSyncWorker, which reads the Instant ids it was handed and sends FBQuicksnapMarkSeenMutation for
 * them; with no ids it ends at once as done. While the switch is on, the job gets no ids, so the person never sees you
 * in their Instant's viewers. Messenger still marks the Instant seen on your side, the way it does with stories. Nothing
 * here saves an Instant or lets one be watched again.
 */
public final class UnseenInstants {
    /** The control this rides on, which holds a story's seen back the same way. */
    static final String KEY = "anonymous_stories";

    private UnseenInstants() {}

    /** The Instant ids the seen job is about to send. With the switch on, none. */
    public static List<?> toMark(List<?> ids) {
        try {
            // Counted as a use only when a seen is really held back.
            if (ids == null || ids.isEmpty() || !Settings.enabled(KEY)) return ids;
            Log.i("HushMessenger", "Instants: kept the seen back for " + ids.size());
            return Collections.emptyList();
        } catch (RuntimeException error) {
            Settings.hookFailedPrivately(KEY, "Couldn't keep an Instant's seen back", error);
            return ids;
        }
    }
}
