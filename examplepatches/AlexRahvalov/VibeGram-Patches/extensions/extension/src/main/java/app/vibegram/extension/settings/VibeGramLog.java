package app.vibegram.extension.settings;

import android.util.Log;

/**
 * Privacy-safe logger for VibeGram runtime extensions.
 *
 * Logs only a static site identifier and the exception class name under the "VibeGram" tag,
 * never user data, chat content, account IDs, or free-form exception messages that might
 * contain personal information.
 */
public final class VibeGramLog {
    private static final String TAG = "VibeGram";

    private VibeGramLog() {
    }

    public static void warn(String site, Throwable t) {
        try {
            String type = t != null ? t.getClass().getSimpleName() : "unknown";
            Log.w(TAG, (site != null ? site : "unknown") + ": " + type);
        } catch (Throwable ignored) {
        }
    }
}
