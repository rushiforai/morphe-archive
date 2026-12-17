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
import android.view.View;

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

    public static boolean shouldTrimSplash() {
        return Warp1111Settings.isActive(Warp1111PatchFeature.FAST_SPLASH_BYPASS);
    }

    public static boolean shouldInterceptBackPress() {
        return Warp1111Settings.isActive(Warp1111PatchFeature.DOUBLE_BACK_EXIT);
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        return activity != null && Warp1111Settings.isActive(Warp1111PatchFeature.DOUBLE_BACK_EXIT);
    }

    public static boolean interceptUpsellActivity(Activity activity) {
        if (activity == null) return false;
        if (Warp1111Settings.isActive(Warp1111PatchFeature.REFERRAL_UPSELL_HIDER)) {
            try {
                activity.finish();
            } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    public static void onUpsellActivityCreated(Activity activity) {
        interceptUpsellActivity(activity);
    }

    public static void onMainControlViewCreated(final View rootView) {
        if (rootView == null) return;
        Warp1111Runtime.attachDisconnectGuardToRoot(rootView);
        rootView.post(() -> Warp1111Runtime.attachDisconnectGuardToRoot(rootView));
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
