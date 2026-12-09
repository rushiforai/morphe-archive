// extensions/pinterest/src/main/java/app/zaxor/extension/pinterest/PinterestHooks.java
package app.zaxor.extension.pinterest;

import android.content.ClipData;
import android.content.Intent;
import android.view.View;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@SuppressWarnings("unused")
public final class PinterestHooks {
    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "utm_source", "utm_medium", "utm_campaign", "utm_content", "utm_term",
            "sfo", "sender", "epik", "invite_code", "sh", "mt", "nic_v3", "rs", "e_t", "e_t_s"
    ));

    private static final ExecutorService RESOLVER_POOL = Executors.newCachedThreadPool();

    private PinterestHooks() {}

    public static boolean isHidePromotedPinsActive() {
        return PinterestSettings.isFeatureActive(PinterestPatchFeature.HIDE_PROMOTED_PINS);
    }

    public static boolean isHideAdViewsActive() {
        return PinterestSettings.isFeatureActive(PinterestPatchFeature.HIDE_AD_VIEWS);
    }

    public static boolean isHideShoppingPinsActive() {
        return PinterestSettings.isFeatureActive(PinterestPatchFeature.HIDE_SHOPPING_PINS);
    }

    public static boolean isDisableAppsFlyerActive() {
        return PinterestSettings.isFeatureActive(PinterestPatchFeature.DISABLE_APPSFLYER);
    }

    public static boolean isDisableGoogleEngageActive() {
        return PinterestSettings.isFeatureActive(PinterestPatchFeature.DISABLE_GOOGLE_ENGAGE);
    }

    public static boolean isSanitizeCopyLinksActive() {
        return PinterestSettings.isFeatureActive(PinterestPatchFeature.SANITIZE_COPY_LINKS);
    }

    public static boolean isSanitizeSharingLinksActive() {
        return PinterestSettings.isFeatureActive(PinterestPatchFeature.SANITIZE_SHARING_LINKS);
    }

    public static boolean isDisableScreenshotDetectionActive() {
        return PinterestSettings.isFeatureActive(PinterestPatchFeature.DISABLE_SCREENSHOT_DETECTION);
    }

    // ---- Zero-local-register return filters ----
    public static boolean filterPromotedBool(boolean orig) {
        return isHidePromotedPinsActive() ? false : orig;
    }

    public static Boolean filterPromotedBoxedBool(Boolean orig) {
        return isHidePromotedPinsActive() ? Boolean.FALSE : orig;
    }

    public static Object filterAdDataObj(Object orig) {
        return isHidePromotedPinsActive() ? null : orig;
    }

    public static boolean filterShoppingBool(boolean orig) {
        return isHideShoppingPinsActive() ? false : orig;
    }

    public static Boolean filterShoppingBoxedBool(Boolean orig) {
        return isHideShoppingPinsActive() ? Boolean.FALSE : orig;
    }

    public static Object filterShoppingObj(Object orig) {
        return isHideShoppingPinsActive() ? null : orig;
    }

    public static boolean filterAppsFlyerStopped(boolean orig) {
        return isDisableAppsFlyerActive() ? true : orig;
    }

    public static void collapseAdViewIfEnabled(View v) {
        if (v != null && isHideAdViewsActive()) {
            v.setVisibility(View.GONE);
        }
    }

    // ---- URL & Clipboard sanitization (GPL-3.0 credit: SouBryan/pinterest-morphed) ----
    public static String sanitizeTextUrl(String raw, boolean resolveShortLinks) {
        if (raw == null || raw.isEmpty()) return raw;
        int http = raw.indexOf("https://");
        if (http < 0) http = raw.indexOf("http://");
        if (http < 0) return raw;
        int end = http;
        while (end < raw.length() && !Character.isWhitespace(raw.charAt(end))) end++;
        String url = raw.substring(http, end);
        String lower = url.toLowerCase(Locale.ROOT);
        if (!lower.contains("pinterest.") && !lower.contains("pin.it/")) {
            return raw;
        }
        String resolved = url;
        if (resolveShortLinks && (lower.contains("://pin.it/") || lower.contains("/url_shortener/"))) {
            resolved = resolveShortRedirect(url);
        }
        String clean = stripTrackingParams(resolved);
        return raw.substring(0, http) + clean + raw.substring(end);
    }

    public static String stripTrackingParams(String url) {
        if (url == null || url.isEmpty()) return url;
        int q = url.indexOf('?');
        if (q < 0) return url;
        String base = url.substring(0, q);
        String query = url.substring(q + 1);
        String frag = "";
        int h = query.indexOf('#');
        if (h >= 0) {
            frag = query.substring(h);
            query = query.substring(0, h);
        }
        StringBuilder kept = new StringBuilder();
        for (String pair : query.split("&")) {
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            String key = (eq >= 0 ? pair.substring(0, eq) : pair).toLowerCase(Locale.ROOT);
            if (TRACKING_PARAMS.contains(key)) continue;
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        return kept.length() == 0 ? base + frag : base + "?" + kept + frag;
    }

    private static String resolveShortRedirect(final String shortUrl) {
        try {
            Future<String> fut = RESOLVER_POOL.submit((Callable<String>) () -> {
                String current = shortUrl;
                for (int hop = 0; hop < 3; hop++) {
                    HttpURLConnection conn = null;
                    try {
                        conn = (HttpURLConnection) new URL(current).openConnection();
                        conn.setRequestMethod("HEAD");
                        conn.setInstanceFollowRedirects(false);
                        conn.setConnectTimeout(2500);
                        conn.setReadTimeout(2500);
                        int code = conn.getResponseCode();
                        if (code >= 300 && code < 400) {
                            String loc = conn.getHeaderField("Location");
                            if (loc == null || loc.isEmpty()) break;
                            current = loc;
                            if (!loc.toLowerCase(Locale.ROOT).contains("pin.it/") && !loc.contains("/url_shortener/")) break;
                        } else {
                            break;
                        }
                    } finally {
                        if (conn != null) conn.disconnect();
                    }
                }
                return current;
            });
            return fut.get(3, TimeUnit.SECONDS);
        } catch (Throwable ignored) {
            return shortUrl;
        }
    }

    public static ClipData sanitizeClipData(ClipData clip) {
        if (clip == null || clip.getItemCount() == 0 || !isSanitizeCopyLinksActive()) return clip;
        try {
            CharSequence txt = clip.getItemAt(0).getText();
            if (txt == null) return clip;
            String orig = txt.toString();
            String cleaned = sanitizeTextUrl(orig, true);
            if (cleaned.equals(orig)) return clip;
            return ClipData.newPlainText(clip.getDescription().getLabel(), cleaned);
        } catch (Throwable ignored) {
            return clip;
        }
    }

    public static Intent sanitizeShareIntent(Intent intent) {
        if (intent == null || !isSanitizeSharingLinksActive()) return intent;
        try {
            CharSequence extra = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
            if (extra == null) return intent;
            String orig = extra.toString();
            String cleaned = sanitizeTextUrl(orig, false);
            if (!cleaned.equals(orig)) {
                intent.putExtra(Intent.EXTRA_TEXT, cleaned);
            }
        } catch (Throwable ignored) {}
        return intent;
    }
}
