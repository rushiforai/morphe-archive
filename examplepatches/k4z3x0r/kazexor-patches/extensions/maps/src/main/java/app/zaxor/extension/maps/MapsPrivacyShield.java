/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.os.Build;
import android.view.Window;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Process-wide Recents & Screenshot Privacy Shield for Google Maps.
 * - Mode 0 (OFF): stock behavior
 * - Mode 1 (RECENTS_ONLY): API 33+ Activity.setRecentsScreenshotEnabled(false) so App Switcher
 *   thumbnail is blank while in-app screenshots keep working; API 26–32 applies pause-time FLAG_SECURE.
 * - Mode 2 (FULL_SHIELD): always-on FLAG_SECURE blocking Recents previews, screenshots, and recording.
 *
 * Uses MapsWindowSecurity bitmask arbitration so FLAG_SECURE never leaks or collides with MapsAppLock.
 */
public final class MapsPrivacyShield {
    public static final int MODE_OFF = 0;
    public static final int MODE_RECENTS_ONLY = 1;
    public static final int MODE_FULL_SHIELD = 2;

    private static final Map<Activity, Boolean> RECENTS_DISABLED =
            Collections.synchronizedMap(new WeakHashMap<Activity, Boolean>());

    private MapsPrivacyShield() {}

    public static int clampMode(int mode) {
        if (mode < MODE_OFF || mode > MODE_FULL_SHIELD) return MODE_OFF;
        return mode;
    }

    public static void onResume(Activity activity) {
        if (activity == null) return;
        try {
            ZaxorMapsPrefs.refresh(activity);
            if (!ZaxorMapsPrefs.privacyShieldPatched()) return;
            applyState(activity, false);
        } catch (Throwable ignored) {}
    }

    public static void onPause(Activity activity) {
        if (activity == null) return;
        try {
            if (!ZaxorMapsPrefs.privacyShieldPatched()) return;
            applyState(activity, true);
        } catch (Throwable ignored) {}
    }

    static void applyState(Activity activity, boolean pausing) {
        if (activity == null) return;
        Window window = activity.getWindow();
        if (window == null) return;
        // Security boundary: Recents Privacy Shield remains immune to Master Pause.
        int mode = clampMode(ZaxorMapsPrefs.PRIVACY_SHIELD_MODE);

        if (Build.VERSION.SDK_INT >= 33) {
            boolean disableRecents = (mode == MODE_RECENTS_ONLY || mode == MODE_FULL_SHIELD);
            if (disableRecents) {
                if (setRecentsScreenshotEnabledApi33(activity, false)) {
                    RECENTS_DISABLED.put(activity, Boolean.TRUE);
                    ZaxorMapsPrefs.recordHit("privacy.recents_blank");
                }
            } else if (!MapsAppLock.isFeatureEnabled(activity)
                    && Boolean.TRUE.equals(RECENTS_DISABLED.remove(activity))) {
                setRecentsScreenshotEnabledApi33(activity, true);
            }
        }

        boolean wantFlagSecure = (mode == MODE_FULL_SHIELD)
                || (mode == MODE_RECENTS_ONLY && Build.VERSION.SDK_INT < 33 && pausing);
        MapsWindowSecurity.setFlagSecureOwner(window, MapsWindowSecurity.OWNER_PRIVACY_SHIELD, wantFlagSecure);
        if (wantFlagSecure) {
            ZaxorMapsPrefs.recordHit("privacy.flag_secure");
        }
    }

    private static boolean setRecentsScreenshotEnabledApi33(Activity activity, boolean enabled) {
        try {
            Method m = Activity.class.getMethod("setRecentsScreenshotEnabled", boolean.class);
            m.invoke(activity, enabled);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
