/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudHooks.java

package app.zaxor.extension.soundcloud;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

@SuppressWarnings("unused")
public final class SoundCloudHooks {

    private SoundCloudHooks() {}

    public static void onApplicationCreate(Application app) {
        SoundCloudRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        SoundCloudSettings.markApplied(featureId);
    }

    public static boolean shouldSuppressTelemetry() {
        return SoundCloudSettings.isActive(SoundCloudPatchFeature.TELEMETRY_SHIELD);
    }

    public static boolean interceptAdActivity(Activity activity) {
        if (activity == null) return false;
        if (SoundCloudSettings.isActive(SoundCloudPatchFeature.AD_INTERSTITIAL_BLOCKER)) {
            try { activity.finish(); } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    public static boolean shouldHideUpsellBanner() {
        return SoundCloudSettings.isActive(SoundCloudPatchFeature.GO_UPSELL_BLOCKER);
    }
}
