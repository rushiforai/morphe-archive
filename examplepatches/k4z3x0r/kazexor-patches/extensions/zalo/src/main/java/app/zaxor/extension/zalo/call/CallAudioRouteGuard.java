/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.call;

import android.content.Context;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Prevents Bluetooth smartwatches/accessories from hijacking call audio
 * away from speakerphone or the user's manually chosen audio output.
 */
public final class CallAudioRouteGuard {
    private static final String TAG = "CallAudioRouteGuard";
    private static volatile String preferredRoute = "";

    private CallAudioRouteGuard() {}

    public static void onManualRouteSelected(Enum<?> route) {
        if (route == null) return;
        preferredRoute = route.name();
    }

    public static void resetSession() {
        preferredRoute = "";
    }

    /**
     * Returns {@code true} when an automatic (non-manual) switch to {@code BLUETOOTH}
     * should be blocked to preserve speakerphone or user-chosen output.
     */
    public static boolean shouldBlockAutoRoute(Enum<?> route, boolean isManual) {
        if (isManual || route == null) return false;
        try {
            if (!"BLUETOOTH".equals(route.name())) {
                return false;
            }
            Context ctx = ZaxorPrefs.appContext();
            if (ctx == null || !ZaxorPrefs.bool(ctx, ZaxorPrefs.CALL_AUDIO_ROUTE_GUARD, true)) {
                return false;
            }
            String pref = preferredRoute;
            if ("SPEAKER".equals(pref) || "EARPIECE".equals(pref) || "WIRED_HEADSET".equals(pref)) {
                Hits.callAudioRouteGuard();
                return true;
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_AUDIO_ROUTE_GUARD, TAG, "shouldBlockAutoRoute failed", failure);
        }
        return false;
    }
}
