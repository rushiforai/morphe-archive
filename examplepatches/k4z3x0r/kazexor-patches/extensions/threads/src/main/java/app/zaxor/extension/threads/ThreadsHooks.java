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
import android.content.IntentSender;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.telephony.TelephonyManager;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

@SuppressWarnings("unused")
public final class ThreadsHooks {

    private static final AtomicBoolean BOOTED = new AtomicBoolean(false);
    private static volatile long lastForegroundedMs = 0L;
    private static final byte[] META_RELEASE_CERT_PREFIX = new byte[]{0x30, (byte) 0x82, 0x03, 0x55};
    private static final String[] BROWSER_URL_EXTRAS = {
            "BrowserLiteIntent.EXTRA_URI",
            "extra_url",
            "url"
    };

    private ThreadsHooks() {}

    public static void onApplicationCreate(Application app) {
        if (app == null) return;
        BOOTED.set(true);
        ThreadsRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        ThreadsSettings.markApplied(featureId);
    }

    public static boolean shouldSuppressTelemetry() {
        return ThreadsSettings.isActive(ThreadsPatchFeature.TELEMETRY_SHIELD);
    }

    public static boolean shouldSuppressPreciseLocation() {
        return ThreadsSettings.isActive(ThreadsPatchFeature.DISABLE_PRECISE_LOCATION);
    }

    public static boolean shouldInterceptBackPress() {
        return ThreadsSettings.isActive(ThreadsPatchFeature.DOUBLE_BACK_EXIT);
    }

    public static boolean shouldSuppressAdvertisingId() {
        return ThreadsSettings.isActive(ThreadsPatchFeature.ZERO_AD_ID);
    }

    public static boolean shouldBlockScreenshotDetection() {
        return ThreadsSettings.isActive(ThreadsPatchFeature.DISABLE_SCREENSHOT_DETECTION);
    }

    public static void interceptRegisterScreenCaptureCallback(Activity activity, Executor executor, Object callback) {
        if (activity == null || callback == null || shouldBlockScreenshotDetection()) return;
        try {
            if (android.os.Build.VERSION.SDK_INT >= 34 && callback instanceof Activity.ScreenCaptureCallback) {
                activity.registerScreenCaptureCallback(executor, (Activity.ScreenCaptureCallback) callback);
            }
        } catch (Throwable ignored) {}
    }

    public static boolean shouldBlockRecentSearch() {
        return ThreadsSettings.isActive(ThreadsPatchFeature.INCOGNITO_SEARCH_HISTORY);
    }

    public static void onAppForegrounded() {
        lastForegroundedMs = SystemClock.elapsedRealtime();
    }

    public static boolean shouldBlockBackgroundFeedRefresh() {
        if (!ThreadsSettings.isActive(ThreadsPatchFeature.BLOCK_BG_FEED_REFRESH)) return false;
        long fg = lastForegroundedMs;
        return fg > 0L && (SystemClock.elapsedRealtime() - fg) < 3500L;
    }

    public static boolean shouldDisableVideoAutoplay() {
        return ThreadsSettings.isActive(ThreadsPatchFeature.DISABLE_VIDEO_AUTOPLAY);
    }

    public static void interceptMediaPlayerSetLooping(MediaPlayer mp, boolean looping) {
        if (mp == null) return;
        boolean effective = looping && !ThreadsSettings.isActive(ThreadsPatchFeature.DISABLE_VIDEO_LOOPING);
        try {
            mp.setLooping(effective);
        } catch (Throwable ignored) {}
    }

    public static String interceptSimCountryIso(TelephonyManager tm) {
        if (ThreadsSettings.isActive(ThreadsPatchFeature.SPOOF_SIM_REGION)) {
            return ThreadsSettings.getSimRegionIso();
        }
        return tm != null ? tm.getSimCountryIso() : "";
    }

    public static String interceptNetworkCountryIso(TelephonyManager tm) {
        if (ThreadsSettings.isActive(ThreadsPatchFeature.SPOOF_SIM_REGION)) {
            return ThreadsSettings.getSimRegionIso();
        }
        return tm != null ? tm.getNetworkCountryIso() : "";
    }

    public static String interceptSimOperator(TelephonyManager tm) {
        if (ThreadsSettings.isActive(ThreadsPatchFeature.SPOOF_SIM_REGION)) {
            String iso = ThreadsSettings.getSimRegionIso();
            if ("jp".equals(iso)) return "44010";
            if ("gb".equals(iso)) return "23410";
            if ("kr".equals(iso)) return "45005";
            if ("vn".equals(iso)) return "45204";
            if ("de".equals(iso)) return "26201";
            if ("sg".equals(iso)) return "52501";
            return "310260";
        }
        return tm != null ? tm.getSimOperator() : "";
    }

    public static Intent interceptCreateChooser(Intent target, CharSequence title) {
        Intent sanitizedTarget = sanitizeShareIntent(target);
        Intent chooser = Intent.createChooser(sanitizedTarget, title);
        return stripShareTargets(chooser);
    }

    public static Intent interceptCreateChooserWithSender(Intent target, CharSequence title, IntentSender sender) {
        Intent sanitizedTarget = sanitizeShareIntent(target);
        Intent chooser = Intent.createChooser(sanitizedTarget, title, sender);
        return stripShareTargets(chooser);
    }

    private static Intent sanitizeShareIntent(Intent target) {
        if (target == null) return null;
        boolean clean = ThreadsSettings.isActive(ThreadsPatchFeature.LINK_SANITIZER)
                || ThreadsSettings.isActive(ThreadsPatchFeature.CLEAN_XMT_SHARE_URL)
                || ThreadsSettings.isActive(ThreadsPatchFeature.LINK_SHIM_UNWRAPPER);
        if (!clean) return target;
        try {
            String txt = target.getStringExtra(Intent.EXTRA_TEXT);
            if (txt != null && !txt.isEmpty()) {
                String cleaned = ThreadsLinkSanitizer.sanitizeTextWithLinks(txt);
                if (cleaned != null && !cleaned.equals(txt)) {
                    target.putExtra(Intent.EXTRA_TEXT, cleaned);
                }
            }
        } catch (Throwable ignored) {}
        return target;
    }

    private static Intent stripShareTargets(Intent chooser) {
        if (chooser == null || !ThreadsSettings.isActive(ThreadsPatchFeature.REMOVE_SHARE_TARGETS)) return chooser;
        try {
            chooser.removeExtra(Intent.EXTRA_INITIAL_INTENTS);
            chooser.removeExtra("android.intent.extra.CHOOSER_TARGETS");
            chooser.removeExtra("android.intent.extra.ALTERNATE_INTENTS");
        } catch (Throwable ignored) {}
        return chooser;
    }

    @SuppressWarnings("deprecation")
    public static PackageInfo interceptGetPackageInfo(PackageManager pm, String packageName, int flags)
            throws PackageManager.NameNotFoundException {
        PackageInfo info = pm.getPackageInfo(packageName, flags);
        if (info != null && ThreadsSettings.isActive(ThreadsPatchFeature.RESIGNED_INTEGRITY_GUARD)) {
            if ("com.instagram.barcelona".equals(packageName) || "com.instagram.barcelona.x0r".equals(packageName)) {
                if ((flags & PackageManager.GET_SIGNATURES) != 0 && (info.signatures == null || info.signatures.length == 0)) {
                    info.signatures = new Signature[]{new Signature(META_RELEASE_CERT_PREFIX)};
                }
            }
        }
        return info;
    }

    public static String upgradeToFullResUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return rawUrl;
        String lower = rawUrl.toLowerCase(Locale.ROOT);
        if (!lower.contains("cdninstagram.com") && !lower.contains("fbcdn.net")) return rawUrl;
        if (lower.contains(".mp4") || lower.contains(".m4a")) return rawUrl;
        String upgraded = rawUrl
                .replaceAll("([/?&])s\\d+x\\d+([/?&]|$)", "$1")
                .replaceAll("([/?&])p\\d+x\\d+([/?&]|$)", "$1")
                .replaceAll("_s\\d+x\\d+_", "_")
                .replaceAll("&stp=[^&]*_p\\d+x\\d+[^&]*", "");
        return upgraded.isEmpty() ? rawUrl : upgraded;
    }

    public static String extractBrowserTargetUrl(Intent intent) {
        if (intent == null) return null;
        String dataStr = intent.getDataString();
        if (isHttpUrl(dataStr)) return dataStr.trim();
        for (String key : BROWSER_URL_EXTRAS) {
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

    public static void interceptInAppBrowserVoid(Activity activity) {
        interceptInAppBrowser(activity);
    }

    public static boolean interceptInAppBrowser(Activity activity) {
        if (activity == null) return false;
        boolean useExt = ThreadsSettings.isActive(ThreadsPatchFeature.EXTERNAL_BROWSER);
        boolean unwrap = ThreadsSettings.isActive(ThreadsPatchFeature.LINK_SHIM_UNWRAPPER);
        boolean sanitize = ThreadsSettings.isActive(ThreadsPatchFeature.LINK_SANITIZER)
                || ThreadsSettings.isActive(ThreadsPatchFeature.CLEAN_XMT_SHARE_URL)
                || ThreadsSettings.isActive(ThreadsPatchFeature.CLEAN_PROFILE_BIO_LINKS);
        boolean phish = ThreadsSettings.isActive(ThreadsPatchFeature.ANTIPHISHING_GUARD);
        boolean blockIgJump = ThreadsSettings.isActive(ThreadsPatchFeature.DISABLE_IG_APP_REDIRECT);
        if (!useExt && !unwrap && !sanitize && !phish && !blockIgJump) {
            return false;
        }
        try {
            Intent intent = activity.getIntent();
            String raw = extractBrowserTargetUrl(intent);
            if (raw == null || raw.isEmpty()) return false;

            if (phish && ThreadsLinkSanitizer.isSuspiciousPhishingUrl(raw)) {
                Toast.makeText(activity,
                        ThreadsSettings.isVietnamese() ? "⚠️ Đã chặn liên kết nghi vấn giả mạo!" : "⚠️ Suspicious phishing link blocked!",
                        Toast.LENGTH_LONG).show();
                activity.finish();
                return true;
            }

            String cleaned;
            if (sanitize) {
                cleaned = ThreadsLinkSanitizer.sanitizeUrl(raw);
            } else if (unwrap) {
                cleaned = ThreadsLinkSanitizer.unwrapLinkShim(raw);
            } else {
                cleaned = raw;
            }

            if (blockIgJump && cleaned.toLowerCase(Locale.US).contains("instagram.com/_n/")) {
                activity.finish();
                return true;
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

    public static void interceptCrossAppPromoVoid(Activity activity) {
        interceptCrossAppPromo(activity);
    }

    public static boolean interceptCrossAppPromo(Activity activity) {
        if (activity == null) return false;
        if (ThreadsSettings.isActive(ThreadsPatchFeature.CROSS_APP_PROMO_HIDER)
                || ThreadsSettings.isActive(ThreadsPatchFeature.DISABLE_IG_APP_REDIRECT)) {
            try { activity.finish(); } catch (Throwable ignored) {}
            return true;
        }
        return false;
    }

    public static String filterTigonUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return rawUrl;
        String effectiveUrl = ThreadsSettings.isActive(ThreadsPatchFeature.MAX_IMAGE_QUALITY)
                ? upgradeToFullResUrl(rawUrl)
                : rawUrl;
        ThreadsRuntime.recordObservedMediaUrl(effectiveUrl);
        String lower = effectiveUrl.toLowerCase(Locale.ROOT);
        if ((ThreadsSettings.isActive(ThreadsPatchFeature.META_AI_DECLUTTER)
                || ThreadsSettings.isActive(ThreadsPatchFeature.SUGGESTED_FEED_FILTER))
                && (lower.contains("/api/v1/feed/text_post_app_injected_media/")
                || lower.contains("/api/v1/ads/")
                || lower.contains("/api/v1/feed/injected_feed_units/"))) {
            return "https://127.0.0.1:9/x0r-blocked";
        }
        if (ThreadsSettings.isActive(ThreadsPatchFeature.TELEMETRY_SHIELD)
                && (lower.contains("igquantumsignals")
                || lower.contains("logging_client_events")
                || lower.contains("/logging/falco")
                || lower.contains("/b-api/pigeon"))) {
            return "https://127.0.0.1:9/x0r-blocked";
        }
        if (ThreadsSettings.isActive(ThreadsPatchFeature.INCOGNITO_SEARCH_HISTORY)
                && lower.contains("/api/v1/fbsearch/register_recent_search")) {
            return "https://127.0.0.1:9/x0r-blocked";
        }
        if (ThreadsSettings.isActive(ThreadsPatchFeature.DISABLE_SCREENSHOT_DETECTION)
                && lower.contains("screenshot_notification")) {
            return "https://127.0.0.1:9/x0r-blocked";
        }
        if (ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_GHOST_POST_BUBBLES)
                && lower.contains("ghost_post_tray")) {
            return "https://127.0.0.1:9/x0r-blocked";
        }
        if (shouldBlockBackgroundFeedRefresh()
                && lower.contains("/api/v1/feed/text_post_app_timeline/")
                && !lower.contains("is_pull_to_refresh=true")) {
            return "https://127.0.0.1:9/x0r-blocked";
        }
        return effectiveUrl;
    }

    /**
     * Losslessly strips APP1 (EXIF / GPS / XMP = 0xFFE1) and COM (0xFFFE) metadata segments
     * from a JPEG byte stream without re-encoding image scan data.
     */
    public static byte[] stripJpegExifMetadata(byte[] jpeg) {
        if (jpeg == null || jpeg.length < 4) return jpeg;
        if ((jpeg[0] & 0xFF) != 0xFF || (jpeg[1] & 0xFF) != 0xD8) {
            return jpeg;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream(jpeg.length);
        out.write(0xFF);
        out.write(0xD8);
        int pos = 2;
        while (pos + 1 < jpeg.length) {
            if ((jpeg[pos] & 0xFF) != 0xFF) {
                out.write(jpeg, pos, jpeg.length - pos);
                break;
            }
            int marker = jpeg[pos + 1] & 0xFF;
            if (marker == 0xDA || marker == 0xD9) {
                out.write(jpeg, pos, jpeg.length - pos);
                break;
            }
            if (pos + 3 >= jpeg.length) {
                out.write(jpeg, pos, jpeg.length - pos);
                break;
            }
            int segLen = ((jpeg[pos + 2] & 0xFF) << 8) | (jpeg[pos + 3] & 0xFF);
            if (segLen < 2 || pos + 2 + segLen > jpeg.length) {
                out.write(jpeg, pos, jpeg.length - pos);
                break;
            }
            if (marker != 0xE1 && marker != 0xFE) {
                out.write(jpeg, pos, 2 + segLen);
            }
            pos += 2 + segLen;
        }
        return out.toByteArray();
    }
}
