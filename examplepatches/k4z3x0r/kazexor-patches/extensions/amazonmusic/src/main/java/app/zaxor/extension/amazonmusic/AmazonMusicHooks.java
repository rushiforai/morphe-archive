/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/amazonmusic/src/main/java/app/zaxor/extension/amazonmusic/AmazonMusicHooks.java

package app.zaxor.extension.amazonmusic;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

@SuppressWarnings("unused")
public final class AmazonMusicHooks {

    private AmazonMusicHooks() {}

    public static void onApplicationCreate(Application app) {
        AmazonMusicRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        AmazonMusicSettings.markApplied(featureId);
    }

    public static boolean shouldSuppressTelemetry() {
        return AmazonMusicSettings.isActive(AmazonMusicPatchFeature.TELEMETRY_SHIELD);
    }

    public static boolean shouldBlockAds() {
        return AmazonMusicSettings.isActive(AmazonMusicPatchFeature.AD_INTERSTITIAL_BLOCKER)
                || AmazonMusicSettings.isActive(AmazonMusicPatchFeature.UPSELL_DECLUTTER);
    }

    public static boolean interceptAdActivity(Activity activity) {
        if (activity == null) return false;
        if (AmazonMusicSettings.isActive(AmazonMusicPatchFeature.AD_INTERSTITIAL_BLOCKER)) {
            try {
                activity.finish();
                activity.overridePendingTransition(0, 0);
            } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    public static void interceptAdActivityFallback(Activity activity) {
        interceptAdActivity(activity);
    }

    public static boolean interceptBrowserActivityOnCreate(Activity activity) {
        if (activity == null) return false;
        boolean cleanLinks = AmazonMusicSettings.isActive(AmazonMusicPatchFeature.LINK_SANITIZER);
        boolean phishing = AmazonMusicSettings.isActive(AmazonMusicPatchFeature.ANTIPHISHING_GUARD);
        if (!cleanLinks && !phishing) return false;
        try {
            Intent intent = activity.getIntent();
            if (intent == null) return false;
            Uri data = intent.getData();
            String url = data != null ? data.toString() : null;
            if (cleanLinks && url != null) {
                String clean = AmazonMusicLinkSanitizer.sanitizeUrl(url);
                if (clean != null && !clean.equals(url)) {
                    intent.setData(Uri.parse(clean));
                    url = clean;
                }
            }
            if (phishing && url != null && AmazonMusicLinkSanitizer.isSuspiciousPhishingUrl(url)) {
                Toast.makeText(
                        activity,
                        AmazonMusicSettings.isVietnamese()
                                ? "⚠️ Amazon Music X0R đã chặn liên kết đáng ngờ"
                                : "⚠️ Amazon Music X0R blocked suspicious link",
                        Toast.LENGTH_SHORT
                ).show();
                activity.finish();
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static void sanitizeBrowserActivityIntent(Activity activity) {
        interceptBrowserActivityOnCreate(activity);
    }
}
