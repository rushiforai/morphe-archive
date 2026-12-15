/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutHooks.java
// Java / Android API 26+ / Clean bytecode hook entrypoints for CapCut 20.5.0

package app.zaxor.extension.capcut;

import android.app.Activity;
import android.app.Application;

@SuppressWarnings("unused")
public final class CapCutHooks {

    private CapCutHooks() {}

    public static void onApplicationCreate(Application app) {
        CapCutRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        CapCutSettings.markApplied(featureId);
    }

    public static boolean shouldSkipSplashAd() {
        return CapCutSettings.isActive(CapCutPatchFeature.SPLASH_AD_SKIPPER);
    }

    public static boolean interceptSplashOrFullscreenAd(Activity activity) {
        if (activity == null) return false;
        String name = activity.getClass().getName();
        boolean isSplash = name.contains("SplashAd");
        boolean shouldBlock = isSplash
                ? CapCutSettings.isActive(CapCutPatchFeature.SPLASH_AD_SKIPPER)
                : (CapCutSettings.isActive(CapCutPatchFeature.SPLASH_AD_SKIPPER)
                        || CapCutSettings.isActive(CapCutPatchFeature.UPSELL_DECLUTTER));
        if (shouldBlock) {
            try { activity.finish(); } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    public static boolean shouldBypassWatermarkCheck() {
        return CapCutSettings.isActive(CapCutPatchFeature.CLEAN_ENDING_GUARD);
    }

    public static boolean shouldSuppressTelemetry() {
        return CapCutSettings.isActive(CapCutPatchFeature.TELEMETRY_FIREWALL);
    }

    public static boolean shouldSuppressWatermarkFilter() {
        return CapCutSettings.isActive(CapCutPatchFeature.WATERMARK_FILTER_SUPPRESSOR);
    }
}
