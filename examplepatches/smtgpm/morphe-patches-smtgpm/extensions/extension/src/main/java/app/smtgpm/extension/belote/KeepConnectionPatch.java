/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.extension.belote;

import android.app.Activity;
import android.content.Context;
import android.util.Log;

/**
 * Called from com.unity3d.player.UnityPlayer.onPause/onResume/destroy ("Keep the game connection" patch).
 *
 * A few seconds after another app comes to the front, Android freezes the cached game process,
 * network threads included; the server then drops the table connection and the game kicks the
 * player when it comes back. While the game is in the background, a foreground service keeps
 * the process from being frozen, for a limited time (enforced by the service itself). Unity
 * itself pauses and resumes as usual.
 */
@SuppressWarnings("unused")
public final class KeepConnectionPatch {
    private static final String TAG = "KeepConnection";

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
        KeepConnectionService.start(context);
        Log.i(TAG, "In the background: kept connected");
    }

    /** Start of UnityPlayer.onResume. */
    public static void onResume() {
        if (context != null) KeepConnectionService.stop(context);
    }

    /** Start of UnityPlayer.destroy: the game screen is gone, so is the table. */
    public static void onDestroy() {
        Log.i(TAG, "Game closed: no longer kept connected");
        onResume();
    }
}
