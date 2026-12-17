/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramHooks.java
// Java / Android API 26+ / Zero-allocation DEX hook bridge for Instagram X0R

package app.zaxor.extension.instagram;

import android.content.Context;

import java.net.URI;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Clean-room static bridge invoked by Instagram X0R Morphe bytecode hooks.
 *
 * <p>Live-broadcast safety invariant: NEVER blocks or mutates {@code /live/} or {@code /broadcast/}
 * endpoints so Instagram Live viewing remains 100% crash-free.
 */
@SuppressWarnings("unused")
public final class InstagramHooks {

    private static final String[] TRACKING_PARAMS = {
        "igsh", "igshid", "utm_source", "utm_medium", "utm_campaign",
        "utm_content", "utm_term", "fbclid", "s", "si", "ref"
    };
    private static final Set<String> ARCHIVED_VIEW_ONCE_URLS = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private InstagramHooks() {}

    public static void onAppCreate(Context ctx) {
        if (ctx == null) return;
        InstagramSettings.init(ctx);
        InstagramLogger.init(ctx);
        if (InstagramLogger.isSafeModeActive(ctx)) {
            InstagramSettings.setMasterPaused(true);
            InstagramLogger.warn("Safe Mode active -> Master Pause enabled");
        }
        InstagramProxyRouter.applyIfConfigured();
        InstagramAudioStudio.init(ctx);
        InstagramSystemAndChatEngine.applyNotificationChannelCustomization(ctx);
        InstagramRuntime.install(ctx);
    }

    public static void markApplied(String featureId) {
        InstagramSettings.markApplied(featureId);
    }

    /** Returns true if an outbound Instagram REST path should be suppressed for privacy/ad-blocking. */
    public static boolean shouldBlockRequestPath(String rawPath) {
        if (rawPath == null || rawPath.isEmpty()) return false;
        String path = rawPath.toLowerCase(Locale.ROOT);
        // Never interfere with Live broadcasts (prevents Live-mode crashes)
        if (path.contains("/live/")
                || path.contains("broadcast/")
                || path.contains("live_video")
                || path.contains("ig_live")) {
            return false;
        }
        if (InstagramPrivacyAndDmEngine.shouldBlockExtendedPath(path)
                || InstagramSystemAndChatEngine.shouldBlockWave4SystemPath(path)) {
            return true;
        }
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.GHOST_STORY_VIEWER)
                && (path.contains("media/seen") || path.contains("reel_seen") || path.contains("story_seen"))) {
            return true;
        }
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.GHOST_DM_READ_RECEIPT)
                && (path.contains("mark_seen") || (path.contains("direct_v2/threads/") && path.contains("/seen")))) {
            return true;
        }
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.STEALTH_DM_TYPING)
                && (path.contains("indicate_activity") || path.contains("typing_indicator"))) {
            return true;
        }
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.EPHEMERAL_SCREENSHOT_SHIELD)
                && (path.contains("screenshot") || path.contains("visual_item_seen"))) {
            return true;
        }
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.SPONSORED_FEED_REELS)
                && (path.contains("ads/inject")
                || path.contains("ads/async_ads")
                || path.contains("ads/get_ads")
                || path.contains("injected_story_units")
                || path.contains("feed/timeline_ad")
                || path.contains("sponsored_stories")
                || path.contains("sponsored_feed")
                || path.contains("clips/ad_")
                || path.contains("meta_verified/upsell")
                || path.contains("nme_upsell")
                || path.contains("subscriptions/upsell")
                || path.contains("fan_club/upsell"))) {
            return true;
        }
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.EXPLORE_SEARCH_PURGE)
                && (path.contains("fbsearch/recent_searches")
                || path.contains("fbsearch/register_recent_search_click"))) {
            return true;
        }
        return false;
    }

    /**
     * Tigon network-layer URL filter invoked from {@code TigonRequestBuilder.<init>(String, String)}.
     * Redirects blocked privacy/ad endpoints to an instant closed loopback port without returning null.
     */
    public static String filterTigonUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return rawUrl;
        InstagramSignatureExclusiveEngine.observeMediaUrl(rawUrl);
        InstagramPowerSuite.observeTigonMediaUrl(rawUrl);
        maybeArchiveViewOnceMediaUrl(rawUrl);
        if (shouldBlockRequestPath(rawUrl)) {
            return "https://127.0.0.1:9/x0r-blocked";
        }
        return rawUrl;
    }

    private static void maybeArchiveViewOnceMediaUrl(String rawUrl) {
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.RECALLED_DM_VIEWONCE_VAULT)) return;
        String lower = rawUrl.toLowerCase(Locale.ROOT);
        boolean isViewOnce = lower.contains("visual_item")
                || lower.contains("ephemeral")
                || lower.contains("raven")
                || lower.contains("direct_v2/visual_threads")
                || (lower.contains("cdninstagram.com") && lower.contains("direct") && (lower.contains(".jpg") || lower.contains(".mp4") || lower.contains(".webp")));
        if (!isViewOnce) return;
        if (ARCHIVED_VIEW_ONCE_URLS.size() > 200) {
            ARCHIVED_VIEW_ONCE_URLS.clear();
        }
        if (ARCHIVED_VIEW_ONCE_URLS.add(rawUrl)) {
            Context appCtx = InstagramSettings.getAppContext();
            InstagramPowerSuite.archiveRecalledDm(appCtx, "View-Once", rawUrl, true);
            if (!lower.contains(".mp4")) {
                InstagramPowerSuite.downloadViewOncePhotoAsync(appCtx, rawUrl);
            }
        }
    }

    /** Sanitizes copied Instagram URLs when Clipboard Auto-Sanitizer, Clean Share URLs, or Share Domain is active. */
    public static String sanitizeClipboardText(String input) {
        if (input == null || input.isEmpty()) return input;
        String out = input;
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.CLIPBOARD_LINK_SANITIZER)
                || InstagramSettings.isFeatureActive(InstagramPatchFeature.CLEAN_SHARE_URLS)) {
            out = stripTrackingParams(out);
        }
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.EXTERNAL_BROWSER_SHARE_DOMAIN)) {
            out = InstagramFeedAndUiApexEngine.rewriteShareDomain(out);
        }
        return out;
    }

    /** Strips tracking query parameters (igsh, igshid, utm_*, fbclid, etc.) and applies custom share domain if active. */
    public static String sanitizeShareUrl(String input) {
        if (input == null || input.isEmpty()) return input;
        String out = input;
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.CLEAN_SHARE_URLS)) {
            out = stripTrackingParams(out);
        }
        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.EXTERNAL_BROWSER_SHARE_DOMAIN)) {
            out = InstagramFeedAndUiApexEngine.rewriteShareDomain(out);
        }
        return out;
    }

    /** Pure deterministic URL sanitizer (exposed for unit tests). */
    public static String stripTrackingParams(String input) {
        if (input == null || !input.contains("?")) return input;
        String lower = input.toLowerCase(Locale.ROOT);
        if (!lower.contains("instagram.com/") && !lower.contains("instagr.am/")) {
            return input;
        }
        try {
            int qIdx = input.indexOf('?');
            int hashIdx = input.indexOf('#', qIdx);
            String base = input.substring(0, qIdx);
            String query = hashIdx >= 0 ? input.substring(qIdx + 1, hashIdx) : input.substring(qIdx + 1);
            String fragment = hashIdx >= 0 ? input.substring(hashIdx) : "";
            String[] pairs = query.split("&");
            StringBuilder kept = new StringBuilder();
            for (String pair : pairs) {
                if (pair.isEmpty()) continue;
                int eq = pair.indexOf('=');
                String key = (eq >= 0 ? pair.substring(0, eq) : pair).toLowerCase(Locale.ROOT);
                if (isTrackingParam(key)) continue;
                if (kept.length() > 0) kept.append('&');
                kept.append(pair);
            }
            if (kept.length() == 0) {
                return base + fragment;
            }
            return base + "?" + kept + fragment;
        } catch (Throwable ignored) {
            return input;
        }
    }

    private static boolean isTrackingParam(String key) {
        if (key.startsWith("utm_")) return true;
        for (String p : TRACKING_PARAMS) {
            if (p.equals(key)) return true;
        }
        return false;
    }

    public static boolean shouldSuppressAdvertisingId() {
        return InstagramSettings.isFeatureActive(InstagramPatchFeature.ZERO_AD_ID_TELEMETRY);
    }

    public static boolean shouldSuppressHaptics() {
        return InstagramSettings.isFeatureActive(InstagramPatchFeature.MUTE_UI_HAPTICS);
    }

    public static boolean shouldHideMetaAi() {
        return InstagramSettings.isFeatureActive(InstagramPatchFeature.META_AI_PURGE);
    }

    public static boolean shouldHideThreadsPromo() {
        return InstagramSettings.isFeatureActive(InstagramPatchFeature.THREADS_SUPPRESSOR);
    }

    public static boolean shouldHideSuggestedAndFollow() {
        return InstagramSettings.isFeatureActive(InstagramPatchFeature.SUGGESTED_FOLLOW_HIDER);
    }

    public static boolean shouldHideReelsTab() {
        return InstagramSettings.isFeatureActive(InstagramPatchFeature.REELS_TAB_DECLUTTER);
    }

    public static boolean shouldBlockSponsoredPayload() {
        return InstagramSettings.isFeatureActive(InstagramPatchFeature.SPONSORED_FEED_REELS);
    }

    public static String normalizeHost(String url) {
        try {
            URI uri = URI.create(url);
            return uri.getHost() != null ? uri.getHost().toLowerCase(Locale.ROOT) : "";
        } catch (Throwable ignored) {
            return "";
        }
    }
}
