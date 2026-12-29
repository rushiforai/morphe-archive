package app.aapam.extension.hotstarmobile;

import android.util.Log;

/**
 * Shared diagnostic logger for JioHotstar mobile patches.
 * Silent by default; overridden to {@code return true} at patch time by "Enable logs".
 */
public final class MobileLog {

    private MobileLog() {
    }

    public static boolean isEnabled() {
        return false;
    }

    public static void d(String tag, String message) {
        if (isEnabled() && message != null) {
            Log.d(tag, message);
        }
    }
}
