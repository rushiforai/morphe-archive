/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/threads/src/main/java/app/zaxor/extension/threads/ThreadsHooks.java

package app.zaxor.extension.threads;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

@SuppressWarnings("unused")
public final class ThreadsHooks {

    private ThreadsHooks() {}

    public static void onApplicationCreate(Application app) {
        ThreadsRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        ThreadsSettings.markApplied(featureId);
    }

    public static boolean shouldSuppressTelemetry() {
        return ThreadsSettings.isActive(ThreadsPatchFeature.TELEMETRY_SHIELD);
    }

    public static boolean interceptInAppBrowser(Activity activity) {
        if (activity == null) return false;
        if (!ThreadsSettings.isActive(ThreadsPatchFeature.EXTERNAL_BROWSER)
                && !ThreadsSettings.isActive(ThreadsPatchFeature.LINK_SANITIZER)
                && !ThreadsSettings.isActive(ThreadsPatchFeature.ANTIPHISHING_GUARD)) {
            return false;
        }
        try {
            Intent intent = activity.getIntent();
            if (intent == null) return false;
            Uri data = intent.getData();
            String raw = data != null ? data.toString() : intent.getStringExtra("url");
            if (raw == null || raw.isEmpty()) return false;
            if (ThreadsSettings.isActive(ThreadsPatchFeature.ANTIPHISHING_GUARD)
                    && ThreadsLinkSanitizer.isSuspiciousPhishingUrl(raw)) {
                Toast.makeText(activity,
                        ThreadsSettings.isVietnamese() ? "⚠️ Đã chặn liên kết nghi vấn giả mạo!" : "⚠️ Suspicious phishing link blocked!",
                        Toast.LENGTH_LONG).show();
                activity.finish();
                return true;
            }
            String cleaned = ThreadsSettings.isActive(ThreadsPatchFeature.LINK_SANITIZER)
                    ? ThreadsLinkSanitizer.sanitizeUrl(raw)
                    : raw;
            if (ThreadsSettings.isActive(ThreadsPatchFeature.EXTERNAL_BROWSER)) {
                Intent ext = new Intent(Intent.ACTION_VIEW, Uri.parse(cleaned));
                ext.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(ext);
                activity.finish();
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static boolean interceptCrossAppPromo(Activity activity) {
        if (activity == null) return false;
        if (ThreadsSettings.isActive(ThreadsPatchFeature.CROSS_APP_PROMO_HIDER)) {
            try { activity.finish(); } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }
}
