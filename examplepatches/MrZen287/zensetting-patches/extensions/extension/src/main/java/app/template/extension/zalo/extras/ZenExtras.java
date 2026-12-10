package app.template.extension.zalo.extras;

import android.content.Context;
import android.view.View;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.buglog.ZenLog;
import app.template.extension.zalo.settings.ZenPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

// [Antigravity 2026-12-06] Ported runtime helpers from kazexor-patches ZaxorExtras
public final class ZenExtras {
    private ZenExtras() { }

    private static final String TAG = "ZenExtras";

    public static boolean isQuickRenameInChatHeaderEnabled() {
        Context context = ZaloEnv.appContext(Patch.QUICK_RENAME_IN_CHAT_HEADER);
        return context != null && ZenPrefs.bool(context, ZenPrefs.QUICK_RENAME_IN_CHAT_HEADER, true);
    }

    public static boolean isGroupNicknamesEnabled() {
        Context context = ZaloEnv.appContext(Patch.ENABLE_GROUP_NICKNAMES);
        return context != null && ZenPrefs.bool(context, ZenPrefs.ENABLE_GROUP_NICKNAMES, true);
    }

    public static boolean isHighQualityVoiceEnabled() {
        Context context = ZaloEnv.appContext(Patch.HIGH_QUALITY_VOICE_MESSAGES);
        return context != null && ZenPrefs.bool(context, ZenPrefs.HIGH_QUALITY_VOICE_MESSAGES, true);
    }

    public static int overrideVoiceBitRate(int original) {
        return isHighQualityVoiceEnabled() ? 128000 : original;
    }

    public static int overrideVoiceSampleRate(int original) {
        return isHighQualityVoiceEnabled() ? 44100 : original;
    }

    public static boolean isMultiSelectLimitExpanded() {
        Context context = ZaloEnv.appContext(Patch.EXPAND_MULTI_SELECT_LIMIT);
        return context != null && ZenPrefs.bool(context, ZenPrefs.EXPAND_MULTI_SELECT_LIMIT, true);
    }

    public static int expandMaxPhotoChatSend(int original) {
        return isMultiSelectLimitExpanded() ? Math.max(original, 100) : original;
    }

    public static int expandMultiSelectMessages(int original) {
        return isMultiSelectLimitExpanded() ? Math.max(original, 200) : original;
    }

    // --- Unified "Dọn rác & tối ưu giao diện" (CleanZaloClutterPatch) ---
    public static boolean isClutterCleaned() {
        Context context = ZaloEnv.appContext(Patch.CLEAN_ZALO_CLUTTER);
        return context != null && ZenPrefs.bool(context, ZenPrefs.CLEAN_ZALO_CLUTTER, true);
    }

    public static boolean isDiscoveryRedDotsHidden() { return isClutterCleaned(); }
    public static boolean isBirthdayHubHidden() { return isClutterCleaned(); }
    public static boolean isFeedVideoSectionHidden() { return isClutterCleaned(); }
    public static boolean isStoriesHidden() { return isClutterCleaned(); }
    public static boolean isZaloUpdatePromptsHidden() { return isClutterCleaned(); }
    public static boolean isZCloudPromptsHidden() { return isClutterCleaned(); }
    public static boolean isVideoAutoplayDisabled() { return isClutterCleaned(); }
    public static boolean isRatingPromptsBlocked() { return isClutterCleaned(); }

    public static boolean filterTimelineZVideoBool(boolean original) {
        return !isClutterCleaned() && original;
    }

    public static void hideDiscoveryBadgeDot(View badge) {
        try {
            if (badge == null) return;
            if (isDiscoveryRedDotsHidden()) {
                badge.setVisibility(View.GONE);
                badge.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                    if (v.getVisibility() != View.GONE && isDiscoveryRedDotsHidden()) {
                        v.post(() -> {
                            if (v.getVisibility() != View.GONE && isDiscoveryRedDotsHidden()) {
                                v.setVisibility(View.GONE);
                            }
                        });
                    }
                });
            }
        } catch (Throwable failure) {
            ZenLog.swallowedOnce(Patch.CLEAN_ZALO_CLUTTER, TAG, "hideDiscoveryBadgeDot failed", failure);
        }
    }

    public static View hideTabBadgeDotIfEnabled(View badge) {
        try {
            if (badge != null && isDiscoveryRedDotsHidden()) {
                badge.setVisibility(View.GONE);
                return null;
            }
        } catch (Throwable failure) {
            ZenLog.swallowedOnce(Patch.CLEAN_ZALO_CLUTTER, TAG, "hideTabBadgeDotIfEnabled failed", failure);
        }
        return badge;
    }

    // 57. Block background trackers
    public static boolean isBackgroundTrackersBlocked() {
        Context context = ZaloEnv.appContext(Patch.BLOCK_BACKGROUND_TRACKERS);
        return context == null || ZenPrefs.bool(context, ZenPrefs.BLOCK_BACKGROUND_TRACKERS, true);
    }

    public static int filterBackgroundTrackerFlag(int original) {
        return isBackgroundTrackersBlocked() ? 0 : original;
    }

    // 58. Block Zalo tracking endpoints
    public static boolean isZaloTrackingEndpointsBlocked() {
        Context context = ZaloEnv.appContext(Patch.BLOCK_ZALO_TRACKING_ENDPOINTS);
        return context == null || ZenPrefs.bool(context, ZenPrefs.BLOCK_ZALO_TRACKING_ENDPOINTS, true);
    }

    public static boolean isBlockedServiceName(String enumName) {
        if (enumName == null || enumName.isEmpty()) return false;
        return "ADS_PLATFORM".equals(enumName)
            || "CALL_HISTOGRAM".equals(enumName)
            || "QOS_TALK_S".equals(enumName)
            || "QOS_TALK_ZING_S".equals(enumName)
            || "QOS_TRK_INSTALL_ZALO_APP_S".equals(enumName)
            || "SHORT_VIDEO_LOG".equals(enumName)
            || "ZALO_LOG".equals(enumName);
    }

    public static boolean shouldBlockZaloService(Object serviceEnum) {
        if (!(serviceEnum instanceof Enum)) return false;
        if (!isBlockedServiceName(((Enum<?>) serviceEnum).name())) return false;
        return isZaloTrackingEndpointsBlocked();
    }

    public static boolean isBlockedApiUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        String lower = url.toLowerCase(java.util.Locale.ROOT);
        return lower.contains("/api/qos/")
            || lower.contains("/zpads/")
            || lower.contains("/group/ads")
            || lower.contains("/zalocloudqos")
            || lower.endsWith("/tracking")
            || lower.contains("/tracking?")
            || lower.contains("/tracking/");
    }

    public static String filterZaloApiUrl(String original) {
        if (isZaloTrackingEndpointsBlocked() && isBlockedApiUrl(original)) return "";
        return original;
    }
}
