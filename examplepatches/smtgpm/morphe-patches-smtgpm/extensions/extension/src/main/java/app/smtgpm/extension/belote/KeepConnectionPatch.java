/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.extension.belote;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

/**
 * Called from com.unity3d.player.UnityPlayer.onPause/onResume ("Keep the game connection" patch).
 *
 * A few seconds after another app comes to the front, Android freezes the cached game process,
 * network threads included; the server then drops the table connection and the game kicks the
 * player when it comes back. While the game is in the background, a foreground service keeps
 * the process from being frozen, for a limited time. Unity itself pauses and resumes as usual.
 */
@SuppressWarnings("unused")
public final class KeepConnectionPatch {
    private static final String TAG = "KeepConnection";

    /** How long the process is kept from being frozen in the background. */
    private static final long GRACE_MILLIS = 5 * 60 * 1000L;

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    /** Stops the service at the end of the grace period. */
    private static final Runnable STOP = new Runnable() {
        @Override
        public void run() {
            Log.i(TAG, "Still in the background after " + GRACE_MILLIS / 1000 + " s: no longer kept connected");
            stopService();
        }
    };

    /** Application context, for the foreground service. */
    private static Context context;

    private KeepConnectionPatch() {
    }

    /** Start of UnityPlayer.onPause. */
    public static void onPause(Activity activity) {
        if (activity == null) return;
        context = activity.getApplicationContext();
        if (activity.isFinishing()) {
            // The player is quitting the game: no notification left behind.
            onResume();
            return;
        }
        HANDLER.removeCallbacks(STOP);
        HANDLER.postDelayed(STOP, GRACE_MILLIS);
        KeepConnectionService.start(context);
        Log.i(TAG, "In the background: kept connected for " + GRACE_MILLIS / 1000 + " s");
    }

    /** Start of UnityPlayer.onResume. */
    public static void onResume() {
        HANDLER.removeCallbacks(STOP);
        stopService();
    }

    private static void stopService() {
        if (context != null) KeepConnectionService.stop(context);
    }
}
