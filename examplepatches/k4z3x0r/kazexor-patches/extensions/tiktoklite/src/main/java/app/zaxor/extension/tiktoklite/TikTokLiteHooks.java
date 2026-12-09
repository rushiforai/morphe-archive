// extensions/tiktoklite/src/main/java/app/zaxor/extension/tiktoklite/TikTokLiteHooks.java
package app.zaxor.extension.tiktoklite;

import android.content.ClipData;
import android.net.Uri;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

@SuppressWarnings("unused")
public final class TikTokLiteHooks {

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "_t", "_r", "is_from_webapp", "sender_device", "sender_web_id", "share_app_id",
            "share_author_id", "share_link_id", "social_sharing", "checksum", "sec_uid",
            "sec_user_id", "u_code", "ug_btm", "ugbiz_name", "user_id", "utm_source",
            "utm_medium", "utm_campaign", "utm_content", "utm_term", "tt_from", "timestamp"
    ));

    private static final AtomicBoolean FIRST_LAUNCH_PAUSED = new AtomicBoolean(false);

    private TikTokLiteHooks() {}

    public static boolean isHideFeedAdsActive() {
        return TikTokLiteSettings.isFeatureActive(TikTokLitePatchFeature.HIDE_FEED_ADS);
    }

    public static boolean isCleanShareLinksActive() {
        return TikTokLiteSettings.isFeatureActive(TikTokLitePatchFeature.CLEAN_SHARE_LINKS);
    }

    public static boolean isStopVideoLoopingActive() {
        return TikTokLiteSettings.isFeatureActive(TikTokLitePatchFeature.STOP_VIDEO_LOOPING);
    }

    public static boolean filterVideoLooping(boolean requested) {
        return isStopVideoLoopingActive() ? false : requested;
    }

    public static boolean isExactCountsActive() {
        return TikTokLiteSettings.isFeatureActive(TikTokLitePatchFeature.SHOW_EXACT_COUNTS);
    }

    public static boolean isSeekbarActive() {
        return TikTokLiteSettings.isFeatureActive(TikTokLitePatchFeature.SHOW_VIDEO_SEEKBAR);
    }

    public static boolean isCleanDownloadActive() {
        return TikTokLiteSettings.isFeatureActive(TikTokLitePatchFeature.PREFER_CLEAN_DOWNLOAD);
    }

    public static boolean isDisableScreenshotDetectionActive() {
        return TikTokLiteSettings.isFeatureActive(TikTokLitePatchFeature.DISABLE_SCREENSHOT_DETECTION);
    }

    public static boolean shouldPauseFirstVideo() {
        if (!TikTokLiteSettings.isFeatureActive(TikTokLitePatchFeature.PAUSE_FIRST_VIDEO)) return false;
        return FIRST_LAUNCH_PAUSED.compareAndSet(false, true);
    }

    public static void onFirstFrameRendered(Object feedHolder) {
        if (feedHolder == null || !shouldPauseFirstVideo()) return;
        try {
            Method getContainer = feedHolder.getClass().getMethod("getPlayViewContainer");
            Object v = getContainer.invoke(feedHolder);
            if (v instanceof android.view.View) {
                final android.view.View container = (android.view.View) v;
                container.post(container::performClick);
            }
        } catch (Throwable ignored) {
        }
    }

    public static String formatExactCount(long value) {
        try {
            return NumberFormat.getIntegerInstance(Locale.getDefault()).format(value);
        } catch (Throwable ignored) {
            return Long.toString(value);
        }
    }

    public static List<?> filterFeed(List<?> items) {
        if (items == null || items.isEmpty() || !isHideFeedAdsActive()) return items;
        try {
            List<Object> kept = new ArrayList<>(items.size());
            for (Object aweme : items) {
                if (aweme == null) continue;
                if (isSponsoredAweme(aweme)) continue;
                kept.add(aweme);
            }
            return kept.isEmpty() ? items : kept;
        } catch (Throwable ignored) {
            return items;
        }
    }

    private static boolean isSponsoredAweme(Object aweme) {
        if (invokeBool(aweme, "isAd") || invokeBool(aweme, "isLiveAd") || invokeBool(aweme, "isSponsored")) {
            return true;
        }
        try {
            Field adField = aweme.getClass().getField("isAd");
            if (adField.getType() == boolean.class && adField.getBoolean(aweme)) return true;
        } catch (Throwable ignored) {}
        try {
            Method rawAd = aweme.getClass().getMethod("getAwemeRawAd");
            if (rawAd.invoke(aweme) != null) return true;
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean invokeBool(Object obj, String name) {
        try {
            Method m = obj.getClass().getMethod(name);
            Object v = m.invoke(obj);
            return v instanceof Boolean && (Boolean) v;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String cleanShareUrl(String url) {
        if (url == null || url.isEmpty() || !isCleanShareLinksActive()) return url;
        return stripTrackingFromUrl(url);
    }

    public static String stripTrackingFromUrl(String raw) {
        if (raw == null || raw.isEmpty()) return raw;
        int http = raw.indexOf("https://");
        if (http < 0) http = raw.indexOf("http://");
        if (http < 0) return raw;
        int end = http;
        while (end < raw.length() && !Character.isWhitespace(raw.charAt(end))) end++;
        String url = raw.substring(http, end);
        String cleaned = cleanSingleUrl(url);
        // Drop TikTok promotional boilerplate when sharing a TikTok link directly
        String lower = cleaned.toLowerCase(Locale.ROOT);
        if (lower.contains("tiktok.com/") || lower.contains("vm.tiktok.com/") || lower.contains("vt.tiktok.com/")) {
            return cleaned;
        }
        return raw.substring(0, http) + cleaned + raw.substring(end);
    }

    public static String cleanSingleUrl(String url) {
        try {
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
        } catch (Throwable ignored) {
            return url;
        }
    }

    public static ClipData cleanCopiedLink(ClipData clip) {
        if (clip == null || clip.getItemCount() == 0 || !isCleanShareLinksActive()) return clip;
        try {
            CharSequence txt = clip.getItemAt(0).getText();
            if (txt == null) return clip;
            String orig = txt.toString();
            String cleaned = stripTrackingFromUrl(orig);
            if (cleaned.equals(orig)) return clip;
            return ClipData.newPlainText(clip.getDescription().getLabel(), cleaned);
        } catch (Throwable ignored) {
            return clip;
        }
    }
}
