package app.archivetune.microg.extension;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

/**
 * Support for the "Show status messages" patch: every optional message these patches show, in one place.
 *
 * They are Android's own toasts, so nothing in ArchiveTune's screens is touched. Errors the user needs to see
 * (microG missing, sign-in failed) are not here: those always show, whatever patches are applied.
 *
 * ArchiveTune shows its own "login successful" message, so there is none for that.
 */
public final class StatusMessages {
    static final String SIGNING_IN = "Signing in again with microG";
    static final String CHOOSE_ACCOUNT = "microG needs you to choose an account";
    static final String BRAND_KEPT = "Brand account kept";
    static final String GOOGLE_PAGE = "Using Google's sign-in page instead";
    static final String PLAYLIST_LOADED = "Playlist loaded, you can skip now";

    private StatusMessages() {
    }

    /** Returns false unless the "Show status messages" patch is applied. */
    public static boolean isEnabled() {
        return false; // Modified during patching.
    }

    static void show(String message) {
        show(message, 0);
    }

    /** Safe to call from any thread. Must never throw. */
    static void show(final String message, long delayMs) {
        try {
            if (!isEnabled()) return;
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        Context context = AccountMemory.appContext();
                        if (context != null) Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
                    } catch (Throwable t) {
                        Log.w(MicroGAuth.TAG, "could not show a message", t);
                    }
                }
            }, delayMs);
        } catch (Throwable t) {
            Log.w(MicroGAuth.TAG, "could not queue a message", t);
        }
    }
}
