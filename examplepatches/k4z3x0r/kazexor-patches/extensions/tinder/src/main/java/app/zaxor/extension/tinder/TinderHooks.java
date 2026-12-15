/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderHooks.java

package app.zaxor.extension.tinder;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

@SuppressWarnings("unused")
public final class TinderHooks {

    private TinderHooks() {}

    public static void onApplicationCreate(Application app) {
        TinderRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        TinderSettings.markApplied(featureId);
    }

    public static boolean shouldSuppressTelemetry() {
        return TinderSettings.isActive(TinderPatchFeature.TELEMETRY_SHIELD);
    }

    public static boolean interceptAdActivity(Activity activity) {
        if (activity == null) return false;
        if (TinderSettings.isActive(TinderPatchFeature.AD_INTERSTITIAL_BLOCKER)) {
            try { activity.finish(); } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }
}
