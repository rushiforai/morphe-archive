/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/waze/src/main/java/app/zaxor/extension/waze/WazeHooks.java

package app.zaxor.extension.waze;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

@SuppressWarnings("unused")
public final class WazeHooks {

    private WazeHooks() {}

    public static void onApplicationCreate(Application app) {
        WazeRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        WazeSettings.markApplied(featureId);
    }

    public static boolean shouldSuppressTelemetry() {
        return WazeSettings.isActive(WazePatchFeature.TELEMETRY_SHIELD);
    }

    public static boolean interceptInAppBrowser(Activity activity) {
        if (activity == null) return false;
        if (!WazeSettings.isActive(WazePatchFeature.EXTERNAL_BROWSER)
                && !WazeSettings.isActive(WazePatchFeature.LINK_SANITIZER)
                && !WazeSettings.isActive(WazePatchFeature.ANTIPHISHING_GUARD)) {
            return false;
        }
        try {
            Intent intent = activity.getIntent();
            if (intent == null) return false;
            Uri data = intent.getData();
            String raw = data != null ? data.toString() : intent.getStringExtra("url");
            if (raw == null || raw.isEmpty()) return false;
            if (WazeSettings.isActive(WazePatchFeature.ANTIPHISHING_GUARD)
                    && WazeLinkSanitizer.isSuspiciousPhishingUrl(raw)) {
                Toast.makeText(activity,
                        WazeSettings.isVietnamese() ? "⚠️ Đã chặn liên kết nghi vấn giả mạo!" : "⚠️ Suspicious phishing link blocked!",
                        Toast.LENGTH_LONG).show();
                activity.finish();
                return true;
            }
            String cleaned = WazeSettings.isActive(WazePatchFeature.LINK_SANITIZER)
                    ? WazeLinkSanitizer.sanitizeUrl(raw)
                    : raw;
            if (WazeSettings.isActive(WazePatchFeature.EXTERNAL_BROWSER)) {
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
