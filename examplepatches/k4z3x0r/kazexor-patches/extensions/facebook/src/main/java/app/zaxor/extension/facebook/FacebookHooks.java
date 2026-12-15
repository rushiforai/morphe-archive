/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookHooks.java
// Java / Android API 26+ / Clean bytecode hook entrypoints for Facebook 589

package app.zaxor.extension.facebook;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

@SuppressWarnings("unused")
public final class FacebookHooks {

    private FacebookHooks() {}

    public static void onApplicationCreate(Application app) {
        FacebookRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        FacebookSettings.markApplied(featureId);
    }

    public static boolean interceptBrowserLite(Activity activity) {
        if (activity == null) return false;
        if (!FacebookSettings.isActive(FacebookPatchFeature.EXTERNAL_BROWSER)
                && !FacebookSettings.isActive(FacebookPatchFeature.LINK_TRACKING_STRIPPER)
                && !FacebookSettings.isActive(FacebookPatchFeature.ANTIPHISHING_GUARD)) {
            return false;
        }
        try {
            Intent intent = activity.getIntent();
            if (intent == null) return false;
            Uri data = intent.getData();
            String raw = data != null ? data.toString() : intent.getStringExtra("url");
            if (raw == null || raw.isEmpty()) return false;

            if (FacebookSettings.isActive(FacebookPatchFeature.ANTIPHISHING_GUARD)
                    && FacebookLinkSanitizer.isSuspiciousPhishingUrl(raw)) {
                boolean vi = FacebookSettings.isVietnamese();
                Toast.makeText(activity,
                        vi ? "⚠️ Cảnh báo liên kết nghi vấn giả mạo / Punycode!" : "⚠️ Suspicious phishing / Punycode link blocked!",
                        Toast.LENGTH_LONG).show();
                activity.finish();
                return true;
            }

            String cleaned = FacebookSettings.isActive(FacebookPatchFeature.LINK_TRACKING_STRIPPER)
                    ? FacebookLinkSanitizer.sanitizeUrl(raw)
                    : raw;

            if (FacebookSettings.isActive(FacebookPatchFeature.EXTERNAL_BROWSER)) {
                Intent ext = new Intent(Intent.ACTION_VIEW, Uri.parse(cleaned));
                ext.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(ext);
                activity.finish();
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static boolean shouldSuppressTelemetry() {
        return FacebookSettings.isActive(FacebookPatchFeature.TELEMETRY_SHIELD);
    }

    public static boolean shouldBlockScreenshotDetector() {
        return FacebookSettings.isActive(FacebookPatchFeature.SCREENSHOT_DETECTOR_SHIELD);
    }
}
