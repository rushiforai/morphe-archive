/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/warp1111/src/main/java/app/zaxor/extension/warp1111/Warp1111Hooks.java

package app.zaxor.extension.warp1111;

import android.app.Activity;
import android.app.Application;

@SuppressWarnings("unused")
public final class Warp1111Hooks {

    private Warp1111Hooks() {}

    public static void onApplicationCreate(Application app) {
        Warp1111Runtime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        Warp1111Settings.markApplied(featureId);
    }

    public static boolean shouldSuppressTelemetry() {
        return Warp1111Settings.isActive(Warp1111PatchFeature.TELEMETRY_SHIELD);
    }

    public static boolean shouldBypassSslPinning() {
        return Warp1111Settings.isActive(Warp1111PatchFeature.SSL_PINNING_BYPASS);
    }

    public static boolean shouldUseUnlimitedUi() {
        return Warp1111Settings.isActive(Warp1111PatchFeature.UNLIMITED_UI_PREVIEW);
    }

    public static boolean shouldTrimSplash() {
        return Warp1111Settings.isActive(Warp1111PatchFeature.FAST_SPLASH_BYPASS);
    }

    public static void onSplashCreate(Activity activity) {
        if (activity == null || !shouldTrimSplash()) return;
        try {
            if (activity.getWindow() != null) {
                activity.getWindow().setWindowAnimations(0);
            }
        } catch (Throwable ignored) {}
    }
}
