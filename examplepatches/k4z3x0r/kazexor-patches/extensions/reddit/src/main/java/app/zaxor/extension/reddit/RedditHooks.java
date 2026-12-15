/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditHooks.java

package app.zaxor.extension.reddit;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

@SuppressWarnings("unused")
public final class RedditHooks {

    private RedditHooks() {}

    public static void onApplicationCreate(Application app) {
        RedditRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        RedditSettings.markApplied(featureId);
    }

    public static boolean shouldSuppressTelemetry() {
        return RedditSettings.isActive(RedditPatchFeature.TELEMETRY_SHIELD);
    }

    public static boolean interceptInAppBrowser(Activity activity) {
        if (activity == null) return false;
        if (!RedditSettings.isActive(RedditPatchFeature.EXTERNAL_BROWSER)
                && !RedditSettings.isActive(RedditPatchFeature.LINK_SANITIZER)
                && !RedditSettings.isActive(RedditPatchFeature.ANTIPHISHING_GUARD)) {
            return false;
        }
        try {
            Intent intent = activity.getIntent();
            if (intent == null) return false;
            Uri data = intent.getData();
            String raw = data != null ? data.toString() : intent.getStringExtra("url");
            if (raw == null || raw.isEmpty()) return false;
            if (RedditSettings.isActive(RedditPatchFeature.ANTIPHISHING_GUARD)
                    && RedditLinkSanitizer.isSuspiciousPhishingUrl(raw)) {
                Toast.makeText(activity,
                        RedditSettings.isVietnamese() ? "⚠️ Đã chặn liên kết nghi vấn giả mạo!" : "⚠️ Suspicious phishing link blocked!",
                        Toast.LENGTH_LONG).show();
                activity.finish();
                return true;
            }
            String cleaned = RedditSettings.isActive(RedditPatchFeature.LINK_SANITIZER)
                    ? RedditLinkSanitizer.sanitizeUrl(raw)
                    : raw;
            if (RedditSettings.isActive(RedditPatchFeature.EXTERNAL_BROWSER)) {
                Intent ext = new Intent(Intent.ACTION_VIEW, Uri.parse(cleaned));
                ext.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(ext);
                activity.finish();
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }
}
