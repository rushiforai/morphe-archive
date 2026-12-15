/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/duolingo/src/main/java/app/zaxor/extension/duolingo/DuolingoHooks.java

package app.zaxor.extension.duolingo;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

@SuppressWarnings("unused")
public final class DuolingoHooks {

    private DuolingoHooks() {}

    public static void onApplicationCreate(Application app) {
        DuolingoRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        DuolingoSettings.markApplied(featureId);
    }

    public static boolean shouldSuppressTelemetry() {
        return DuolingoSettings.isActive(DuolingoPatchFeature.TELEMETRY_SHIELD);
    }

    public static boolean interceptAdActivity(Activity activity) {
        if (activity == null) return false;
        if (DuolingoSettings.isActive(DuolingoPatchFeature.PANGLE_AD_BLOCKER)) {
            try { activity.finish(); } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }
}
