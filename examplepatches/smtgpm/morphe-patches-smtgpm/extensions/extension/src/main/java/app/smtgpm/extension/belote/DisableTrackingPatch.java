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

/** Called at the start of BeloteActivity.onCreate ("Disable analytics and tracking" patch). */
@SuppressWarnings("unused")
public final class DisableTrackingPatch {
    private static final String TAG = "DisableTracking";

    private DisableTrackingPatch() {
    }

    /** Braze's own off switch, before the game's Braze activity configures it. */
    public static void onCreate(Activity activity) {
        try {
            Class.forName("com.braze.Braze")
                    .getMethod("disableSdk", Context.class)
                    .invoke(null, activity.getApplicationContext());
        } catch (Throwable e) {
            Log.w(TAG, "Cannot disable Braze", e);
        }
    }
}
