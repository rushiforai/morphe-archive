/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudHooks.java
// Java / Android API 26+ / Clean-Room bytecode hook entrypoints for SoundCloud 2026.12.04-release (Zero Raw Reflection)

package app.zaxor.extension.soundcloud;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import app.zaxor.aurora.AuroraReflectCache;

@SuppressWarnings("unused")
public final class SoundCloudHooks {

    private static final AtomicBoolean HOOKS_READY = new AtomicBoolean(true);

    private SoundCloudHooks() {}

    public static void onApplicationCreate(Application app) {
        SoundCloudRuntime.init(app);
    }

    public static void markFeatureApplied(String featureId) {
        SoundCloudSettings.markApplied(featureId);
    }

    public static boolean shouldInterceptBackPress() {
        return SoundCloudSettings.isActive(SoundCloudPatchFeature.DOUBLE_BACK_EXIT);
    }

    public static boolean shouldSuppressTelemetry() {
        return SoundCloudSettings.isActive(SoundCloudPatchFeature.TELEMETRY_SHIELD);
    }

    public static boolean shouldBlockAudioAndBannerAds() {
        return SoundCloudSettings.isActive(SoundCloudPatchFeature.AD_INTERSTITIAL_BLOCKER)
                || SoundCloudSettings.isActive(SoundCloudPatchFeature.GO_UPSELL_BLOCKER);
    }

    public static boolean interceptAdActivity(Activity activity) {
        if (activity == null) return false;
        if (SoundCloudSettings.isActive(SoundCloudPatchFeature.AD_INTERSTITIAL_BLOCKER)) {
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
        boolean cleanLinks = SoundCloudSettings.isActive(SoundCloudPatchFeature.LINK_SANITIZER)
                || SoundCloudSettings.isActive(SoundCloudPatchFeature.CLEAN_TRACK_SHARE_URL);
        boolean phishingGuard = SoundCloudSettings.isActive(SoundCloudPatchFeature.ANTIPHISHING_GUARD);
        if (!cleanLinks && !phishingGuard) return false;
        try {
            Intent intent = activity.getIntent();
            if (intent == null) return false;
            boolean isAuthScreen = activity.getClass().getName().contains("SignIn")
                    || activity.getClass().getName().contains("Auth");
            String inspected = null;
            Uri data = intent.getData();
            if (data != null) {
                inspected = data.toString();
                if (cleanLinks && !isAuthScreen) {
                    String clean = SoundCloudLinkSanitizer.sanitizeUrl(inspected);
                    if (clean != null && !clean.equals(inspected)) {
                        intent.setData(Uri.parse(clean));
                        inspected = clean;
                    }
                }
            }
            Bundle extras = intent.getExtras();
            if (extras != null) {
                for (String key : new String[]{"url", "extra_url", "web_url", "target_url"}) {
                    String val = intent.getStringExtra(key);
                    if (val != null && (val.startsWith("http://") || val.startsWith("https://"))) {
                        if (inspected == null) inspected = val;
                        if (cleanLinks && !isAuthScreen) {
                            String clean = SoundCloudLinkSanitizer.sanitizeUrl(val);
                            if (clean != null && !clean.equals(val)) {
                                intent.putExtra(key, clean);
                                inspected = clean;
                            }
                        }
                    }
                }
            }
            if (phishingGuard && inspected != null && SoundCloudLinkSanitizer.isSuspiciousPhishingUrl(inspected)) {
                boolean vi = SoundCloudSettings.isVietnamese();
                Toast.makeText(
                        activity,
                        vi ? "⚠️ SoundCloud X0R đã chặn liên kết đáng ngờ (Punycode/IP)"
                                : "⚠️ SoundCloud X0R blocked suspicious Punycode/raw-IP link",
                        Toast.LENGTH_LONG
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

    public static boolean shouldHideUpsellBanner() {
        return SoundCloudSettings.isActive(SoundCloudPatchFeature.GO_UPSELL_BLOCKER)
                || SoundCloudSettings.isActive(SoundCloudPatchFeature.HIDE_QUEUE_UPSELL_BANNER);
    }

    public static void onUpsellBannerCreated(View view) {
        if (view == null || !shouldHideUpsellBanner()) return;
        try {
            view.setVisibility(View.GONE);
            ViewGroup.LayoutParams lp = view.getLayoutParams();
            if (lp != null) {
                lp.height = 0;
                view.setLayoutParams(lp);
            }
        } catch (Throwable ignored) {}
    }

    public static String filterShareWebUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return rawUrl;
        String out = rawUrl;
        if (SoundCloudSettings.isActive(SoundCloudPatchFeature.LINK_SANITIZER)
                || SoundCloudSettings.isActive(SoundCloudPatchFeature.CLEAN_TRACK_SHARE_URL)) {
            out = SoundCloudLinkSanitizer.sanitizeUrl(out);
        }
        if (SoundCloudSettings.isIncludeTimestampOnShare()) {
            long posMs = SoundCloudAudioStudio.getCurrentPositionMs();
            if (posMs >= 1000L) {
                out = SoundCloudLinkSanitizer.appendPlaybackTimestampFragment(out, posMs);
            }
        }
        return out;
    }

    public static String filterShareText(String rawText) {
        if (rawText == null || rawText.isEmpty()) return rawText;
        String out = rawText;
        if (SoundCloudSettings.isActive(SoundCloudPatchFeature.CLEAN_TRACK_SHARE_URL)) {
            out = SoundCloudLinkSanitizer.extractCleanUrlOnly(out);
            if (SoundCloudSettings.isIncludeTimestampOnShare() && out != null && out.startsWith("http")) {
                long posMs = SoundCloudAudioStudio.getCurrentPositionMs();
                if (posMs >= 1000L) {
                    out = SoundCloudLinkSanitizer.appendPlaybackTimestampFragment(out, posMs);
                }
            }
        } else if (SoundCloudSettings.isActive(SoundCloudPatchFeature.LINK_SANITIZER)) {
            out = SoundCloudLinkSanitizer.sanitizeUrlsInText(out);
        }
        return out;
    }

    public static List<?> filterWaveformComments(List<?> comments) {
        if (comments == null || comments.isEmpty()) return comments;
        if (SoundCloudSettings.isActive(SoundCloudPatchFeature.WAVEFORM_COMMENT_HIDER)) {
            return Collections.emptyList();
        }
        return comments;
    }

    public static List<?> filterStreamItems(List<?> streamItems) {
        if (streamItems == null || streamItems.isEmpty()) return streamItems;
        boolean hideReposts = SoundCloudSettings.isActive(SoundCloudPatchFeature.STREAM_REPOST_DECLUTTER);
        boolean dedupReposts = SoundCloudSettings.isActive(SoundCloudPatchFeature.DUPLICATE_REPOST_DEDUP);
        boolean hidePromoted = shouldBlockAudioAndBannerAds();
        if (!hideReposts && !dedupReposts && !hidePromoted) {
            return streamItems;
        }
        try {
            List<Object> filtered = new ArrayList<>(streamItems.size());
            Set<String> seenUrns = dedupReposts ? new HashSet<String>() : null;
            boolean removedAny = false;
            for (Object item : streamItems) {
                if (item == null) continue;
                if (hidePromoted && isPromotedStreamEntry(item)) {
                    removedAny = true;
                    continue;
                }
                boolean isRepost = isRepostedStreamEntry(item);
                if (hideReposts && isRepost) {
                    removedAny = true;
                    continue;
                }
                if (dedupReposts) {
                    String urn = extractStreamEntryUrn(item);
                    if (urn != null && !urn.isEmpty()) {
                        if (!seenUrns.add(urn) && isRepost) {
                            removedAny = true;
                            continue;
                        }
                    }
                }
                filtered.add(item);
            }
            if (!removedAny) return streamItems;
            // Safety guard: never return an unexpectedly empty Stream page if every single card matched.
            return filtered.isEmpty() ? streamItems : filtered;
        } catch (Throwable ignored) {
            return streamItems;
        }
    }

    private static boolean isPromotedStreamEntry(Object item) {
        Object promotedBool = AuroraReflectCache.invoke(item, "isPromotedStreamItem");
        if (Boolean.TRUE.equals(promotedBool)) return true;
        if (AuroraReflectCache.invoke(item, "getPromotedProperties") != null) return true;
        if (AuroraReflectCache.readField(item, "promotedProperties") != null) return true;
        for (String fieldName : new String[]{"trackItem", "playlistItem", "cardItem", "a", "b", "c"}) {
            Object sub = AuroraReflectCache.readField(item, fieldName);
            if (sub == null) continue;
            if (sub.getClass().getName().endsWith("PromotedProperties")) return true;
            if (AuroraReflectCache.invoke(sub, "getPromotedProperties") != null) return true;
            if (AuroraReflectCache.readField(sub, "promotedProperties") != null) return true;
        }
        return false;
    }

    private static boolean isRepostedStreamEntry(Object item) {
        if (AuroraReflectCache.invoke(item, "getRepostedProperties") != null) return true;
        if (AuroraReflectCache.readField(item, "repostedProperties") != null) return true;
        for (String fieldName : new String[]{"trackItem", "playlistItem", "cardItem", "a", "b", "c", "d", "e", "f"}) {
            Object sub = AuroraReflectCache.readField(item, fieldName);
            if (sub == null) continue;
            if (sub.getClass().getName().endsWith("RepostedProperties")) return true;
            if (AuroraReflectCache.invoke(sub, "getRepostedProperties") != null) return true;
            if (AuroraReflectCache.readField(sub, "repostedProperties") != null) return true;
        }
        return false;
    }

    private static String extractStreamEntryUrn(Object item) {
        Object directUrn = AuroraReflectCache.invoke(item, "getUrn");
        if (directUrn == null) directUrn = AuroraReflectCache.readField(item, "urn");
        if (directUrn != null) return directUrn.toString();
        for (String fieldName : new String[]{"trackItem", "playlistItem", "cardItem", "a", "b", "c"}) {
            Object sub = AuroraReflectCache.readField(item, fieldName);
            if (sub == null) continue;
            Object urn = AuroraReflectCache.invoke(sub, "getUrn");
            if (urn == null) urn = AuroraReflectCache.readField(sub, "urn");
            if (urn != null) return urn.toString();
        }
        return null;
    }

    public static boolean shouldOverrideFlagFeature(Object flagFeature) {
        if (flagFeature == null) return false;
        String cls = flagFeature.getClass().getName();
        if (cls.endsWith("$PlaybackSpeed")) {
            return SoundCloudSettings.isActive(SoundCloudPatchFeature.PLAYBACK_SPEED_DSP_STUDIO);
        }
        if (cls.endsWith("$NoAppsFlyer")
                || cls.endsWith("$MoEngageKillSwitch")
                || cls.endsWith("$EngageKillSwitch")
                || cls.endsWith("$SentryBreadcrumbsKillSwitch")) {
            return SoundCloudSettings.isActive(SoundCloudPatchFeature.TELEMETRY_SHIELD);
        }
        if (cls.endsWith("$AdUpsellUiDrawerCta") || cls.endsWith("$MiniPlayerSupportNudge")) {
            return shouldHideUpsellBanner();
        }
        if (cls.endsWith("$CommentsSortByPopularV1")
                || cls.endsWith("$LikedByIndicator")
                || cls.endsWith("$LikedTracksProfile")) {
            return SoundCloudSettings.isActive(SoundCloudPatchFeature.LAUNCHER_ICON_APPFEATURES_LAB)
                    && SoundCloudSettings.isEnhancedAppFeaturesUxEnabled();
        }
        return false;
    }

    public static boolean getOverriddenFlagValue(Object flagFeature) {
        if (flagFeature == null) return false;
        String cls = flagFeature.getClass().getName();
        if (cls.endsWith("$AdUpsellUiDrawerCta") || cls.endsWith("$MiniPlayerSupportNudge")) {
            return false;
        }
        return true;
    }

    public static void onExoPlayerCreated(Object exoPlayer) {
        SoundCloudAudioStudio.registerExoPlayer(exoPlayer);
    }

    public static void onAudioSessionIdChanged(Object componentListener, int audioSessionId) {
        SoundCloudAudioStudio.onAudioSessionIdChanged(componentListener, audioSessionId);
    }

    public static boolean shouldSuppressConsentPopup() {
        return SoundCloudSettings.isActive(SoundCloudPatchFeature.CONSENT_POPUP_SUPPRESSOR);
    }

    public static boolean shouldHideCastIcon() {
        return SoundCloudSettings.isActive(SoundCloudPatchFeature.HIDE_CAST_ICON);
    }

    public static void onCastButtonBound(View view) {
        if (view != null && shouldHideCastIcon()) {
            try {
                view.setVisibility(View.GONE);
            } catch (Throwable ignored) {}
        }
    }

    public static boolean shouldHideMessageIcon() {
        return SoundCloudSettings.isActive(SoundCloudPatchFeature.HIDE_MESSAGE_ICON);
    }

    public static void onInboxButtonCreated(View view) {
        if (view != null && shouldHideMessageIcon()) {
            try {
                view.setVisibility(View.GONE);
                ViewGroup.LayoutParams lp = view.getLayoutParams();
                if (lp != null) {
                    lp.width = 0;
                    lp.height = 0;
                    view.setLayoutParams(lp);
                }
            } catch (Throwable ignored) {}
        }
    }

    public static boolean shouldEnableAndroidAutoHome() {
        return SoundCloudSettings.isActive(SoundCloudPatchFeature.ANDROID_AUTO_HOME);
    }

    public static void onWaveformCanvasDraw(Object waveformCanvas) {
        SoundCloudVisualStudio.styleWaveformCanvas(waveformCanvas);
    }

    public static void onBottomTabBarAttached(View tabBar) {
        SoundCloudVisualStudio.styleBottomTabBar(tabBar);
    }
}
