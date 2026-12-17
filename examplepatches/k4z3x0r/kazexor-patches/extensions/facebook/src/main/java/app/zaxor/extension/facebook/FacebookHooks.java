/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookHooks.java
// Java / Android API 26+ / Clean bytecode hook entrypoints for Facebook 590.1.0.55.111

package app.zaxor.extension.facebook;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

@SuppressWarnings("unused")
public final class FacebookHooks {

    private static final AtomicBoolean BOOTED = new AtomicBoolean(false);
    private static final String[] BROWSER_URL_EXTRAS = {
            "BrowserLiteIntent.EXTRA_URI",
            "extra_url",
            "url",
            "BrowserLiteIntent.EXTRA_REFERER"
    };

    private FacebookHooks() {}

    public static void onApplicationCreate(Application app) {
        if (app == null) return;
        BOOTED.set(true);
        FacebookRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        FacebookSettings.markApplied(featureId);
    }

    public static String extractBrowserTargetUrl(Intent intent) {
        if (intent == null) return null;
        String dataStr = intent.getDataString();
        if (isHttpUrl(dataStr)) return dataStr.trim();
        for (int i = 0; i < 3; i++) {
            String key = BROWSER_URL_EXTRAS[i];
            String val = intent.getStringExtra(key);
            if (isHttpUrl(val)) return val.trim();
            Object rawExtra = intent.getExtras() != null ? intent.getExtras().get(key) : null;
            if (rawExtra instanceof Uri && isHttpUrl(rawExtra.toString())) {
                return rawExtra.toString().trim();
            }
        }
        Bundle extras = intent.getExtras();
        if (extras != null) {
            for (String k : extras.keySet()) {
                if (k == null) continue;
                String kl = k.toLowerCase(Locale.US);
                if (kl.contains("uri") || kl.contains("url")) {
                    Object v = extras.get(k);
                    if (v != null && isHttpUrl(v.toString())) {
                        return v.toString().trim();
                    }
                }
            }
        }
        return null;
    }

    private static boolean isHttpUrl(String candidate) {
        if (candidate == null) return false;
        String s = candidate.trim().toLowerCase(Locale.US);
        return s.startsWith("http://") || s.startsWith("https://");
    }

    public static void interceptBrowserLiteVoid(Activity activity) {
        interceptBrowserLite(activity);
    }

    public static boolean interceptBrowserLite(Activity activity) {
        if (activity == null) return false;
        boolean useExt = FacebookSettings.isActive(FacebookPatchFeature.EXTERNAL_BROWSER);
        boolean strip = FacebookSettings.isActive(FacebookPatchFeature.LINK_TRACKING_STRIPPER)
                || FacebookSettings.isActive(FacebookPatchFeature.CLIPBOARD_LINK_CLEANER);
        boolean phish = FacebookSettings.isActive(FacebookPatchFeature.ANTIPHISHING_GUARD)
                || FacebookSettings.isActive(FacebookPatchFeature.COMMENT_PHISHING_LINK_GUARD);
        boolean preview = FacebookSettings.isActive(FacebookPatchFeature.DOMAIN_PREVIEW_TOAST);
        if (!useExt && !strip && !phish && !preview) {
            return false;
        }
        try {
            Intent intent = activity.getIntent();
            String raw = extractBrowserTargetUrl(intent);
            if (raw == null || raw.isEmpty()) return false;

            if (phish && FacebookLinkSanitizer.isSuspiciousPhishingUrl(raw)) {
                boolean vi = FacebookSettings.isVietnamese();
                Toast.makeText(activity,
                        vi ? "⚠️ Cảnh báo liên kết nghi vấn giả mạo / Punycode!"
                                : "⚠️ Suspicious phishing / Punycode link blocked!",
                        Toast.LENGTH_LONG).show();
                activity.finish();
                return true;
            }

            String cleaned = strip ? FacebookLinkSanitizer.sanitizeUrl(raw) : raw;
            if (preview) {
                String domain = FacebookLinkSanitizer.extractTargetDomain(cleaned);
                if (!domain.isEmpty() && !domain.endsWith("facebook.com")) {
                    boolean vi = FacebookSettings.isVietnamese();
                    Toast.makeText(activity,
                            (vi ? "🔗 Đích đến: " : "🔗 Target: ") + domain,
                            Toast.LENGTH_SHORT).show();
                }
            }

            if (useExt) {
                Intent ext = new Intent(Intent.ACTION_VIEW, Uri.parse(cleaned));
                ext.addCategory(Intent.CATEGORY_BROWSABLE);
                ext.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(ext);
                activity.finish();
                return true;
            }

            if (intent != null && !cleaned.equals(raw)) {
                if (intent.getData() != null) {
                    intent.setData(Uri.parse(cleaned));
                }
                if (intent.hasExtra("BrowserLiteIntent.EXTRA_URI")) {
                    intent.putExtra("BrowserLiteIntent.EXTRA_URI", cleaned);
                }
                if (intent.hasExtra("extra_url")) {
                    intent.putExtra("extra_url", cleaned);
                }
                if (intent.hasExtra("url")) {
                    intent.putExtra("url", cleaned);
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static void interceptAudienceNetworkVoid(Activity activity) {
        interceptAudienceNetwork(activity);
    }

    public static boolean interceptAudienceNetwork(Activity activity) {
        if (activity == null) return false;
        if (FacebookSettings.isActive(FacebookPatchFeature.SPONSORED_FILTER)
                || FacebookSettings.isActive(FacebookPatchFeature.TELEMETRY_SHIELD)) {
            try {
                activity.finish();
            } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    public static boolean shouldSuppressTelemetry() {
        return FacebookSettings.isActive(FacebookPatchFeature.TELEMETRY_SHIELD);
    }

    public static boolean shouldBlockScreenshotDetector() {
        return FacebookSettings.isActive(FacebookPatchFeature.SCREENSHOT_DETECTOR_SHIELD);
    }

    public static boolean shouldInterceptBackPress() {
        return FacebookSettings.isActive(FacebookPatchFeature.DOUBLE_BACK_EXIT);
    }

    public static boolean shouldSilenceLauncherBadges() {
        return FacebookSettings.isActive(FacebookPatchFeature.BADGE_PROMO_SILENCER)
                || FacebookSettings.isActive(FacebookPatchFeature.VIVO_LAUNCHER_BADGE_SYNC);
    }

    public static int filterLauncherBadgeCount(int count) {
        if (shouldSilenceLauncherBadges()) {
            return 0;
        }
        return count;
    }

    public static String filterTigonUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return rawUrl;
        FacebookRuntime.recordObservedMediaUrl(rawUrl);
        String lower = rawUrl.toLowerCase(Locale.ROOT);
        if (lower.contains("/live/") || lower.contains("live_video")) {
            return rawUrl;
        }
        if (FacebookSettings.isActive(FacebookPatchFeature.STEALTH_TYPING_STORY_SEEN)
                && (lower.contains("story_seen")
                || lower.contains("stories_seen")
                || lower.contains("typing_indicator")
                || lower.contains("feedback_typing"))) {
            return "https://127.0.0.1:9/x0r-blocked";
        }
        if (FacebookSettings.isActive(FacebookPatchFeature.SEARCH_SUGGEST_CLEANER)
                && (lower.contains("recent_searches") || lower.contains("register_recent_search"))) {
            return "https://127.0.0.1:9/x0r-blocked";
        }
        if (FacebookSettings.isActive(FacebookPatchFeature.TELEMETRY_SHIELD)
                && (lower.contains("logging_client_events") || lower.contains("ads_impression"))) {
            return "https://127.0.0.1:9/x0r-blocked";
        }
        if ((FacebookSettings.isActive(FacebookPatchFeature.SPONSORED_FILTER)
                || FacebookSettings.isActive(FacebookPatchFeature.HIDE_REELS_SPONSORED_OVERLAY))
                && (lower.contains("ads/inject") || lower.contains("sponsored_data"))) {
            return "https://127.0.0.1:9/x0r-blocked";
        }
        if (FacebookSettings.isActive(FacebookPatchFeature.LOW_DATA_CELLULAR_SAVER)
                && FacebookRuntime.isActiveNetworkMetered()
                && (lower.contains("video_prefetch") || lower.contains("story_prefetch"))) {
            return "https://127.0.0.1:9/x0r-blocked";
        }
        return rawUrl;
    }
}
