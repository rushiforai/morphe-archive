/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Intent;
import android.content.IntentSender;
import android.os.Build;
import android.os.Bundle;

/** Opens MicroG-RE's Google account chooser for the app that asked for it. */
@SuppressWarnings("unused")
public final class GmsSignIn {

    private GmsSignIn() {
    }

    /**
     * Replaces the credentials library's own call. From Android 14 a screen of another app only opens when the visible
     * app that sends the request allows it. Google Play services is exempt, MicroG-RE is not, so without this the
     * button did nothing.
     */
    public static void startForResult(Activity activity, IntentSender sender, int requestCode, Intent fillIn,
                                      int flagsMask, int flagsValues, int extraFlags, Bundle options)
            throws IntentSender.SendIntentException {
        if (options == null && Build.VERSION.SDK_INT >= 34) {
            options = ActivityOptions.makeBasic()
                    .setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
                    .toBundle();
        }
        activity.startIntentSenderForResult(sender, requestCode, fillIn, flagsMask, flagsValues, extraFlags, options);
    }
}
