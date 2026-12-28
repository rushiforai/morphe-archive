/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.extras;

import android.content.Context;
import android.os.SystemClock;

import org.json.JSONObject;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Central, zero-allocation-fast-path Remote Config &amp; Legacy Prefs policy engine for Zalo X0R.
 *
 * <p>Intercepts Zalo's central Remote Config facade/store/LevelDB readers and legacy XML/DB flag
 * readers to power:
 * <ul>
 *   <li><b>Package 1 — Hidden Zalo Client Features Lab:</b>
 *       Undo Delete (10s), Floating Date View, Realtime Inbox Preview, Reaction Detail/Undo,
 *       In-Chat Audio Player, MiniApp PDF Preview, Native View Origin &amp; EXIF Clear,
 *       Auto-Open File After Download, HTTP/3 (QUIC), Modern CameraX Engine &amp; Document Scanner,
 *       Hardware ESC Back, Sync OS Font Size, MediaPipe Face FX, Story Beauty, Multi-Photo Feed
 *       Collage, Emoji Status, Feed Reactions v3, Unified In-App Browser, Friend Relation Cleanup,
 *       QR PC-Web OCR, E2EE Incognito, Account Data Export, PC-to-Mobile Backup, Clone Group,
 *       Native TTS/STT (incl. E2EE), AI Vision &amp; Quick OCR, Auto/Chat/Feed Translate,
 *       Android 12+ CallStyle &amp; Stranger Call v2, JPEG XL (JXL) &amp; HEIC, and Auto-Download HD.</li>
 *   <li><b>Package 2 — Remaining Ads, Upsells, Banners &amp; Telemetry/Wakeups (28 verified flags):</b>
 *       Silences rolled-media subscription promos, reaction mini-app promos, promotion stories,
 *       suggest promotions, translate promo banners/messages, mutual-feed mini surveys, fixed
 *       battery-restriction nag banners, zStyle profile visit promos, zCloud backup-detail
 *       IAP/data-loss banners &amp; forced home fetches, sticker-panel &amp; suggest-sticker
 *       tracking logs, message-detail &amp; MainTab &amp; Timeline &amp; WebView &amp;
 *       Unified-Browser &amp; Contact-Sync trackers, remote-config logging, multi-file QoS logs,
 *       passive device-tracking interval timers, and ZaloSDK preload wakeups.</li>
 * </ul>
 *
 * <p>Fast-path invariant: unrelated keys (&gt;99% of lookups) bounce directly out of the {@code switch}
 * without touching {@link Context} or {@link android.content.SharedPreferences}. Every active rule
 * respects Global Master Pause ({@link ZaxorPrefs#isMasterPaused(Context)}) and the patch-time
 * baked capability mask ({@link #bakedCapabilities()}).
 */
public final class ZaloRemoteConfig {
    private static final String TAG = "ZaloRemoteConfig";

    private ZaloRemoteConfig() { }

    // Capability bits baked by ZaloRemoteConfigPatch.finalize() based on which Morphe patches were applied.
    public static final int CAP_ADS = 1 << 0;
    public static final int CAP_ZSTYLE = 1 << 1;
    public static final int CAP_ZCLOUD = 1 << 2;
    public static final int CAP_TOOLTIPS = 1 << 3;
    public static final int CAP_TRACKERS = 1 << 4;
    public static final int CAP_HIDDEN_LAB = 1 << 5;

    // Runtime snapshot bitmask flags (cached in a single volatile int with 2s TTL + explicit invalidation).
    public static final int FLAG_ADS_SUPPRESSED = 1 << 0;
    public static final int FLAG_ZSTYLE_SUPPRESSED = 1 << 1;
    public static final int FLAG_ZCLOUD_SUPPRESSED = 1 << 2;
    public static final int FLAG_TOOLTIPS_SUPPRESSED = 1 << 3;
    public static final int FLAG_TRACKERS_SUPPRESSED = 1 << 4;
    public static final int FLAG_HIDDEN_VOICE_FIRST = 1 << 16;
    public static final int FLAG_HIDDEN_SHORTCUTS = 1 << 12;
    public static final int FLAG_HIDDEN_VOICE_MEDIA = 1 << 13;
    public static final int FLAG_HIDDEN_PROFILE_TOOLS = 1 << 14;
    public static final int FLAG_HIDDEN_BUILD_INFO = 1 << 15; public static final int FLAG_SEARCH_GIF_IN_PANEL = 1 << 17;
    public static final int FLAG_HIDDEN_CHAT_UX = 1 << 5;
    public static final int FLAG_HIDDEN_MEDIA_READER = 1 << 6;
    public static final int FLAG_HIDDEN_NETWORK_CAMERA = 1 << 7;
    public static final int FLAG_HIDDEN_SOCIAL_BEAUTY = 1 << 8;
    public static final int FLAG_HIDDEN_TOOLS_CLEANUP = 1 << 9;
    public static final int FLAG_HIDDEN_SPEECH_TRANSLATE_CALL = 1 << 10;
    public static final int FLAG_HIDDEN_NEXTGEN_CODECS = 1 << 11;

    /** 365 days in milliseconds — safely neutralizes passive device-tracking interval without tight-loop risk. */
    public static final long SAFE_DISABLED_TRACKING_INTERVAL_MS = 31_536_000_000L;

    /** Expanded undo-delete snackbar window in milliseconds (clamped inside Zalo's 3000..15000 ms range). */
    public static final int UNDO_DELETE_TIMEOUT_MS = 10_000;
    /** Boosted batch file selection cap for client-side file picker (file@max_file_count). */
    public static final int BOOSTED_MAX_FILE_COUNT = 50;
    /** Boosted conversation cap per Comm4Work chat label (features@comm4work@chat_label@max_conversation_ids). */
    public static final int BOOSTED_COMM4WORK_LABEL_CONVS = 200;
    /** Boosted max width percentage for chat bubbles on large screens (chat@ui_configs@chat_bubble@max_width_percent_large). */
    public static final int BOOSTED_BUBBLE_MAX_WIDTH_PCT = 86;
    /** Boosted max Rich Text font size (chat@message@rtf_configs@rtf_font_size_max). */
    public static final int BOOSTED_RTF_FONT_SIZE_MAX = 32;
    /** Boosted max parallel minimized tasks in unified in-app browser UI (inapp_browser_config@unified_ui@max_minimized_tasks). */
    public static final int BOOSTED_MAX_MINIMIZED_TASKS = 8;

    private static final long CACHE_TTL_MS = 2_000L;
    private static volatile int cachedFlags = -1;
    private static volatile long cachedAtUptimeMs = 0L;

    /**
     * Baked by {@code ZaloRemoteConfigPatch.finalize()} with the bitwise OR of applied {@code CAP_*} bits.
     * In unit tests (unpatched bytecode), returns {@code 0}.
     */
    public static int bakedCapabilities() {
        return 0;
    }

    /** Clears the in-memory preference snapshot so toggle edits take effect immediately. */
    public static void invalidateCache() {
        cachedFlags = -1;
        cachedAtUptimeMs = 0L;
    }

    /** Normalizes dotted keys ({@code platform.qos_log.*}) to {@code @}-delimited form with zero allocation on {@code @} keys. */
    public static String normalizeKey(String key) {
        if (key == null || key.isEmpty()) return "";
        return key.indexOf('.') >= 0 ? key.replace('.', '@') : key;
    }

    private static int loadLiveFlags() {
        int caps = bakedCapabilities();
        if (caps == 0) return 0;

        long now = SystemClock.uptimeMillis();
        int snap = cachedFlags;
        if (snap >= 0 && (now - cachedAtUptimeMs) < CACHE_TTL_MS) {
            return snap;
        }

        Context ctx = ZaloEnv.appContext(Patch.HIDDEN_ZALO_FEATURES);
        if (ctx == null) {
            return 0;
        }
        if (ZaxorPrefs.isMasterPaused(ctx)) {
            cachedFlags = 0;
            cachedAtUptimeMs = now;
            return 0;
        }

        int mask = 0;
        if ((caps & CAP_ADS) != 0 && ZaxorPrefs.bool(ctx, ZaxorPrefs.HIDE_MESSAGE_ADS, false)) {
            mask |= FLAG_ADS_SUPPRESSED;
        }
        if ((caps & CAP_ZSTYLE) != 0 && ZaxorPrefs.bool(ctx, ZaxorPrefs.HIDE_ZSTYLE_BUSINESS, false)) {
            mask |= FLAG_ZSTYLE_SUPPRESSED;
        }
        if ((caps & CAP_ZCLOUD) != 0
                && (ZaxorPrefs.bool(ctx, ZaxorPrefs.HIDE_ZCLOUD_PROMPTS, false)
                    || ZaxorPrefs.bool(ctx, ZaxorPrefs.HIDE_ME_ZCLOUD, false))) {
            mask |= FLAG_ZCLOUD_SUPPRESSED;
        }
        if ((caps & CAP_TOOLTIPS) != 0 && ZaxorPrefs.bool(ctx, ZaxorPrefs.HIDE_CHAT_TOOLTIPS, false)) {
            mask |= FLAG_TOOLTIPS_SUPPRESSED;
        }
        if ((caps & CAP_TRACKERS) != 0
                && (ZaxorPrefs.bool(ctx, ZaxorPrefs.BLOCK_BACKGROUND_TRACKERS, false)
                    || ZaxorPrefs.bool(ctx, ZaxorPrefs.BLOCK_ZALO_TRACKING_ENDPOINTS, false))) {
            mask |= FLAG_TRACKERS_SUPPRESSED;
        }
        if ((caps & CAP_HIDDEN_LAB) != 0) {
            if (ZaxorPrefs.bool(ctx, ZaxorPrefs.HIDDEN_VOICE_FIRST, false)) mask |= FLAG_HIDDEN_VOICE_FIRST;
            if (ZaxorPrefs.bool(ctx, ZaxorPrefs.HIDDEN_SHORTCUTS, false)) mask |= FLAG_HIDDEN_SHORTCUTS; if (ZaxorPrefs.bool(ctx, ZaxorPrefs.SEARCH_GIF_IN_PANEL, true)) mask |= FLAG_SEARCH_GIF_IN_PANEL;
            if (ZaxorPrefs.bool(ctx, ZaxorPrefs.HIDDEN_VOICE_MEDIA, false)) mask |= FLAG_HIDDEN_VOICE_MEDIA;
            if (ZaxorPrefs.bool(ctx, ZaxorPrefs.HIDDEN_PROFILE_TOOLS, false)) mask |= FLAG_HIDDEN_PROFILE_TOOLS;
            if (ZaxorPrefs.bool(ctx, ZaxorPrefs.HIDDEN_BUILD_INFO, false)) mask |= FLAG_HIDDEN_BUILD_INFO;
            if (ZaxorPrefs.bool(ctx, ZaxorPrefs.HIDDEN_CHAT_UX, false)) mask |= FLAG_HIDDEN_CHAT_UX;
            if (ZaxorPrefs.bool(ctx, ZaxorPrefs.HIDDEN_MEDIA_READER, false)) mask |= FLAG_HIDDEN_MEDIA_READER;
            if (ZaxorPrefs.bool(ctx, ZaxorPrefs.HIDDEN_NETWORK_CAMERA, false)) mask |= FLAG_HIDDEN_NETWORK_CAMERA;
            if (ZaxorPrefs.bool(ctx, ZaxorPrefs.HIDDEN_SOCIAL_BEAUTY, false)) mask |= FLAG_HIDDEN_SOCIAL_BEAUTY;
            if (ZaxorPrefs.bool(ctx, ZaxorPrefs.HIDDEN_TOOLS_CLEANUP, false)) mask |= FLAG_HIDDEN_TOOLS_CLEANUP;
            if (ZaxorPrefs.bool(ctx, ZaxorPrefs.HIDDEN_SPEECH_TRANSLATE_CALL, false)) {
                mask |= FLAG_HIDDEN_SPEECH_TRANSLATE_CALL;
            }
            if (ZaxorPrefs.bool(ctx, ZaxorPrefs.HIDDEN_NEXTGEN_CODECS, false)) mask |= FLAG_HIDDEN_NEXTGEN_CODECS;
        }

        cachedFlags = mask;
        cachedAtUptimeMs = now;
        return mask;
    }

    private static void markHiddenHit() {
        try {
            Hits.hiddenZaloFeatures();
        } catch (Throwable ignored) { }
    }

    // -------------------------------------------------------------------------
    // Live DEX Bridge Entry Points (called from ZaloRemoteConfigPatch wrappers)
    // -------------------------------------------------------------------------

    public static int filterInt(String key, int original) {
        original = app.zaxor.extension.zalo.settings.Studio.config(key, original);
        if (key == null || key.isEmpty()) return original;
        try {
            if (original == 1 && ("contacttab@birthdayhub@enable_banner_tab_chat".equals(key)
                    || "contacttab@birthdayhub@enable_icon_bd_tab_chat".equals(key))) {
                int result = app.zaxor.extension.zalo.settings.LocalPolicy.birthdayDecoration(key, original);
                if (result != original) markHiddenHit();
                return result;
            }
            String k = normalizeKey(key);
            if (!isManagedIntKey(k)) return original;
            int flags = loadLiveFlags();
            if (flags == 0) return original;
            int out = evaluateInt(k, original, flags);
            if (out != original && (flags & ALL_HIDDEN_MASK) != 0 && isHiddenIntKey(k)) {
                markHiddenHit();
            }
            return out;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.HIDDEN_ZALO_FEATURES, TAG, "filterInt failed", failure);
            return original;
        }
    }

    /**
     * Direct LevelDB reader filter (for keys like {@code platform@remote_config_log@enable} read
     * directly from {@code mql.g} without passing through {@code lrl.p}). Narrowly scoped so
     * {@code lrl}'s in-memory cache is never polluted with overridden values.
     */
    public static int filterMqlInt(String key, int original) {
        if (key == null || key.isEmpty()) return original;
        try {
            String k = normalizeKey(key);
            if (!"platform@remote_config_log@enable".equals(k)) return original;
            int flags = loadLiveFlags();
            return (flags & FLAG_TRACKERS_SUPPRESSED) != 0 ? 0 : original;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.HIDDEN_ZALO_FEATURES, TAG, "filterMqlInt failed", failure);
            return original;
        }
    }

    public static boolean filterBool(String key, boolean original) {
        if (key == null || key.isEmpty()) return original;
        try {
            String k = normalizeKey(key);
            if (!"platform@camera@enable_camera_x".equals(k)
                    && !"platform@camera@use_legacy_approach".equals(k)) {
                return original;
            }
            int flags = loadLiveFlags();
            if ((flags & FLAG_HIDDEN_NETWORK_CAMERA) == 0) return original;
            markHiddenHit();
            return evaluateBool(k, original, flags);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.HIDDEN_ZALO_FEATURES, TAG, "filterBool failed", failure);
            return original;
        }
    }

    public static long filterLong(String key, long original) {
        if (key == null || key.isEmpty()) return original;
        try {
            String k = normalizeKey(key);
            if (!"friend@relation_cleanup@enable".equals(k)
                    && !"friend@relation_cleanup@select_all_candidates".equals(k)
                    && !"friend@relation_cleanup@filter_chat@enable".equals(k)
                    && !"friend@relation_cleanup@suggest_from_delete_friend@enable".equals(k)
                    && !"platform@location@submit_device_tracking_info_interval".equals(k)) {
                return original;
            }
            int flags = loadLiveFlags();
            if (flags == 0) return original;
            long out = evaluateLong(k, original, flags);
            if (out != original && k.startsWith("friend@relation_cleanup@")) {
                markHiddenHit();
            }
            return out;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.HIDDEN_ZALO_FEATURES, TAG, "filterLong failed", failure);
            return original;
        }
    }

    public static JSONObject filterJson(String key, JSONObject original) {
        if (key == null || key.isEmpty() || original == null) return original;
        try {
            String k = normalizeKey(key);
            if (!"social@story@promotion_story".equals(k)
                    && !"social@mini_survey_mutual_feed".equals(k)
                    && !"auto_translate@rm_setting@zinstant_data_banner_promote".equals(k)
                    && !"auto_translate@rm_setting@zinstant_data_msg_promote".equals(k)) {
                return original;
            }
            int flags = loadLiveFlags();
            return evaluateJson(k, original, flags);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.HIDDEN_ZALO_FEATURES, TAG, "filterJson failed", failure);
            return original;
        }
    }

    // Only the display branch is changed. Zalo retains its counter reset and permission checks.
    public static int buildInfoCount(int count, int threshold) {
        try {
            return evaluateBuildInfoCount(count, threshold, loadLiveFlags());
        } catch (Throwable failure) {
            return count;
        }
    }

    static int evaluateBuildInfoCount(int count, int threshold, int flags) {
        return (flags & FLAG_HIDDEN_BUILD_INFO) != 0 && threshold == 10 ? threshold : count;
    }

    private static int shortcutIntFlag(String key) {
        switch (key) {
            case "chat@message@partial_quote@enable":
            case "hidden_chat@suggest_mute":
                return FLAG_HIDDEN_SHORTCUTS;
            case "chat_voice_record@default_voice_board_mode":
                return FLAG_HIDDEN_VOICE_FIRST; // VOICE_ONLY = 1, DICTATION = 2.
            case "chat_voice_record@new_ui_v2_3":
                return FLAG_HIDDEN_VOICE_MEDIA | FLAG_HIDDEN_CHAT_UX;
            case "voicebubble@toggle_inear_enable":
            case "mediastore@enableSearchV2":
                return FLAG_HIDDEN_VOICE_MEDIA;
            case "contacttab@enable_context_menu":
            case "contacttab@show_num_new_fr_req":
            case "friend_new_finding_ui@manage_request":
            case "social@emoji_status@enable_reaction":
            case "features@globalsearch@integrations@enable_emoji_status":
            case "social@timeline_tab_zvideo@enable_user_setting":
                return FLAG_HIDDEN_PROFILE_TOOLS;
            case "chat_translate@footer_v2":
            case "features@voip@enable_unstable_connecting":
                return FLAG_HIDDEN_SPEECH_TRANSLATE_CALL;
            default:
                return 0;
        }
    }

    // Match only resolved decimal account suffixes. Never store or log the identifier.
    private static boolean scopedKey(String key, String prefix) {
        if (!key.startsWith(prefix) || key.length() == prefix.length()) return false;
        for (int i = prefix.length(); i < key.length(); i++) {
            char c = key.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }

    private static int shortcutBoolFlag(String key) {
        if (scopedKey(key, "ENABLE_SEARCH_GIF_IN_PANEL_")) return FLAG_SEARCH_GIF_IN_PANEL;
        if ("ENABLE_EDIT_AFTER_PIN".equals(key)
                || scopedKey(key, "ENABLE_TOOL_STORAGE_RIGHT_MENU_")) return FLAG_HIDDEN_SHORTCUTS;
        if (scopedKey(key, "ENABLE_STORY_MUSIC_")
                || scopedKey(key, "ENABLE_PRIVACY_QUICK_SETTING_PROFILE_")) return FLAG_HIDDEN_PROFILE_TOOLS;
        return 0;
    }

    public static boolean filterLegacyBool(String key, boolean original) {
        if (key == null || key.isEmpty()) return original;
        try {
            if ("ENABLE_GALLERY_PICKER_WHEN_OPENING_CAMERA_CHAT".equals(key)
                    || "ENABLE_ANIM_JUMP_CAMERA_ICON".equals(key)) {
                boolean result = app.zaxor.extension.zalo.settings.LocalPolicy.cameraPreference(key, original);
                if (result != original) markHiddenHit();
                return result;
            }
            if (key.startsWith("ENABLE_PHOTO_EDIT_DOODLE_BLUR_")
                    || key.startsWith("ENABLE_PRELOAD_PHOTO_DETAILS_VIEWFULL_")) {
                boolean value = app.zaxor.extension.zalo.settings.LocalPolicy.photoEditorOrFeed(key, original);
                if (value != original) markHiddenHit();
                return value;
            }
            if ("ENABLE_CHAT_PHOTO_SLIDER".equals(key) || "ENABLE_PASTEBOARD_SUGGESTION".equals(key)
                    || "ENABLE_ANIMATION_STORY_VIEWER".equals(key)) {
                boolean show = app.zaxor.extension.zalo.settings.LocalPolicy.showNativeHint(key, original);
                if (original && !show) markHiddenHit();
                return show;
            }
            if (!isHiddenLegacyBoolKey(key)
                    && !"ENABLE_SUGGEST_PROMOTION".equals(key)
                    && !"ENABLE_SUBMIT_TRACKING_LOG_STICKER_PANEL".equals(key)
                    && !"ENABLE_SUBMIT_TRACKING_LOG_SUGGEST_STICKER".equals(key)) {
                return original;
            }
            int flags = loadLiveFlags();
            if (flags == 0) return original;
            boolean out = evaluateLegacyBool(key, original, flags);
            if (out != original && isHiddenLegacyBoolKey(key)) {
                markHiddenHit();
            }
            return out;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.HIDDEN_ZALO_FEATURES, TAG, "filterLegacyBool failed", failure);
            return original;
        }
    }

    private static boolean isChatResourceAnalyzerKey(String key) {
        return "CONFIG_CHAT_RESOURCE_ANALYZER".equals(key)
            || (key != null && key.startsWith("CONFIG_CHAT_RESOURCE_ANALYZER_"));
    }

    private static boolean isHiddenLegacyBoolKey(String key) {
        return shortcutBoolFlag(key) != 0
            || "ENABLE_SUPPORT_HEIC_FORMAT".equals(key)
            || "ENABLE_FEED_TRANSLATE".equals(key)
            || "CONFIG_ENABLE_CLONE_GROUP".equals(key)
            || "ENABLE_CAMERA_DOCUMENT_SCANNER".equals(key)
            || "ENABLE_GALLERY_SWIPE_TO_MULTI_SELECT".equals(key)
            || "CONFIG_ENABLE_GROUP_NAME_COLOR".equals(key)
            || "CONFIG_ENABLE_MINI_PROFILE".equals(key)
            || "ENABLE_COMMENT_PHOTO_STICKER".equals(key)
            || "ENABLE_AUTO_PLAY_STICKER_IN_STICKER_POPUP".equals(key)
            || "ENABLE_BIG_OLD_FILE_TOOL".equals(key)
            || isChatResourceAnalyzerKey(key);
    }

    public static int filterLegacyInt(String key, int original) {
        if (original == 1 && key != null && key.startsWith("ENABLE_SHOW_PREVIEW_")) {
            try {
                int out = app.zaxor.extension.zalo.settings.LocalPolicy.notificationPreview(key, original);
                if (out != original) markHiddenHit();
                return out;
            } catch (Throwable failure) {
                ZaxorLog.swallowedOnce(Patch.HIDDEN_ZALO_FEATURES, TAG, "notificationPreview failed", failure);
                return original;
            }
        }
        if (!"KEEP_SUGGEST_STICKER_AFTER_SEND_MSG".equals(key)
                && !"CONFIG_AUTO_DOWNLOAD_HD".equals(key)
                && !"CONFIG_ENABLE_AUTO_OPEN_FILE_AFTER_DOWNLOAD".equals(key)
                && !"ENABLE_SEARCH_MENTION_WITHOUT_PREFIX".equals(key)
                && !"CONFIG_ENABLE_GROUP_NAME_COLOR".equals(key)
                && !"CONFIG_ENABLE_MINI_PROFILE".equals(key)
                && !"ENABLE_CHAT_BUBBLES_ANDROID_11".equals(key)
                && !"ENABLE_BIOMETRIC_SETTING_2FA_LOGIN".equals(key)
                && !"ENABLE_CALL_TEXT_SUPPORT".equals(key)
                && !isChatResourceAnalyzerKey(key)) {
            return original;
        }
        try {
            int flags = loadLiveFlags();
            if (flags == 0) return original;
            int out = evaluateLegacyInt(key, original, flags);
            if (out != original) {
                markHiddenHit();
            }
            return out;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.HIDDEN_ZALO_FEATURES, TAG, "filterLegacyInt failed", failure);
            return original;
        }
    }

    // -------------------------------------------------------------------------
    // Pure Deterministic Evaluators (100% unit-testable with zero Android deps)
    // -------------------------------------------------------------------------

    private static final int ALL_HIDDEN_MASK =
        FLAG_HIDDEN_CHAT_UX
            | FLAG_HIDDEN_MEDIA_READER
            | FLAG_HIDDEN_NETWORK_CAMERA
            | FLAG_HIDDEN_SOCIAL_BEAUTY
            | FLAG_HIDDEN_TOOLS_CLEANUP
            | FLAG_HIDDEN_SPEECH_TRANSLATE_CALL
            | FLAG_HIDDEN_VOICE_FIRST
            | FLAG_HIDDEN_SHORTCUTS
            | FLAG_HIDDEN_VOICE_MEDIA
            | FLAG_HIDDEN_PROFILE_TOOLS
            | FLAG_HIDDEN_BUILD_INFO
            | FLAG_SEARCH_GIF_IN_PANEL
            | FLAG_HIDDEN_NEXTGEN_CODECS;

    static boolean isManagedIntKey(String k) {
        if (k.endsWith("promote@subscription@rolled_media_view")) return true;
        switch (k) {
            // Package 2 — Ads, promos, banners, zStyle, zCloud, telemetry & wakeups
            case "reaction_ui@enable_promotion":
            case "tab_msg_fixed_banner@notification_restrict@enable_type":
            case "social@profile@visit_profile_zstyle@enable":
            case "zalo_cloud@z_cloud@ui_indicator@iap@backup_detail":
            case "zalo_cloud@z_cloud@ui_indicator@data_loss_warning@setup_banner":
            case "zalo_cloud@z_cloud@force_cloud_info_on_home":
            case "features@parse_message_detail@enable_tracking":
            case "features@reaction_config@enable_qos_log":
            case "maintab@tracking":
            case "platform@remote_config_log@enable":
            case "platform@webview@track_feature":
            case "platform@webview@cookie@enable_tracing":
            case "platform_governance@unified_browser_tracking@enable":
            case "social@timeline@enable_performance_tracking":
            case "contacttab@submit_log_sync_contact_enable":
            case "zalosdk@preload@wakeup@wakeup_on_enter_background":
            case "zalosdk@preload@wakeup@wakeup_on_show_activity":
            case "zalosdk@preload@wakeup@wakeup_on_startup":
            case "platform@qos_log@enable_native_multi_files":
                return true;
            default:
                return isHiddenIntKey(k);
        }
    }

    private static boolean isHiddenIntKey(String k) {
        if (shortcutIntFlag(k) != 0) return true;
        switch (k) {
            // Toggle 1: Chat UX, Reactions, Voice UI v2.3, Expandable Sticker, Pin Stranger, QR E2EE & Comm4Work
            case "undo_delete_message@enable":
            case "undo_delete_message@timeout":
            case "chat@enable_floating_date_view":
            case "chat@message@preview_inbox@create_realtime@enable":
            case "reaction_ui@enable_undo_reaction_message_type":
            case "reaction_ui@show_reaction_on_detail":
            case "reaction_ui@show_remove_in_detail":
            case "features@chat_sticker@expand_panel@enable":
            case "features@chat_sticker@expand_suggestion_new_ui@enable":
            case "features@chat_sticker@sheet_store_enable":
            case "features@chat@keyboard_animation":
            case "features@pin_setting@enable_pin_stranger":
            case "features@comm4work@chat_label@enable_chat_filter":
            case "features@comm4work@chat_label@enable_manage_tag":
            case "features@comm4work@chat_label@force_setting_focus_mode":
            case "features@comm4work@chat_label@tag_show_beta_badge":
            case "features@comm4work@chat_label@max_conversation_ids":
            case "features@qr@bank_card@can_pin_e2ee":
            case "features@qr@bank_card@canForward":
            case "features@qr@payment_card@can_pin":
            case "features@location@send_poi_enable":
            case "chat@ui_configs@chat_bubble@max_width_percent_large":
            case "chat@message@rtf_configs@rtf_font_size_max":
            case "chat_animated_content@enable":
            case "chat_thumb_generate@enable":
            case "chat@message@wrong_message_timestamp@enable":
            // Toggle 2: Media, Audio Player, PDF, MediaStore Voice, Google Photo Picker & View Origin
            case "chat_file@audio_file_player":
            case "android@miniapp@pdf_preview@enable":
            case "media_viewer@enable_view_origin":
            case "media_picker@pick_quality@allow_send_original_photo":
            case "media_picker@pick_quality@free_user_can_reupload_original":
            case "media_picker@pick_quality@clear_exif":
            case "share_view@show_caption_toggle":
            case "mediastore@show_voice":
            case "features@gallery@enable_google_photo_picker":
            case "media_picker@pick_quality@using_remember_quality":
            case "media_picker@pick_quality@show_beta_badge":
            case "file@max_file_count":
            // Toggle 3: Network HTTP/3, Global Search v3, ESC, Multi-Task & OS Font Sync
            case "network@enable_http3":
            case "platform@enable_esc_as_back":
            case "features@setting@sync_os_font_size@enable":
            case "features@globalsearch@globalsearch_v3@enable":
            case "inapp_browser_config@unified_ui@max_minimized_tasks":
            case "cache_manager@enable":
            case "platform@webview@preinit@enable":
            // Toggle 4: MediaPipe Face FX, Story Beauty, Mini Profile, Text Story Font, Stranger Privacy & Feed UI
            case "mediapipe@faceeffect@enable":
            case "social@story@enable_beauty_mode":
            case "social@feed_multi_photo@enable_layout_multi_photo":
            case "social@emoji_status@enable":
            case "social@feed_reactions@enable_ui_v3":
            case "inapp_browser_config@unified_ui@enable":
            case "new_mini_profile@enable":
            case "friend_new_finding_ui@enable":
            case "story@text_story@enable_thumb_font":
            case "social@post_feed@new_typo":
            case "social@story@enable_camera_gallery_mini":
            case "profile@hide_stranger_info_enable":
            case "feed@feed_snapshot@enable":
            case "feed@enable_cates":
            case "group@enable_group_lobby_bts":
            case "social@emoji_status@anim_tab_me@enable":
            case "features@profile_music@suggest_music@enable":
            case "friend_profile@enable":
            // Toggle 5: E2EE Incognito, Account Export, Email Setup, Deactivated Friends, Sensitive Data Hub & Backup
            case "features@e2ee@incognito":
            case "features@setting@account@export_data@enable":
            case "features@setting@account@email_setup@enable":
            case "contacttab@enable_deactivated_friends":
            case "backup_pc2mobile@enable":
            case "qr_login_pcweb@ocr@enable":
            case "sensitive_data_hub@enable":
            case "zalo_transfer@address_book@enable":
            case "safety@zinstant@security_hub@enable":
            // Toggle 6: Native TTS/STT, AI Vision, Translate, VoIP PiP, Call BG & Ringtone v2
            case "text_to_speech@enable":
            case "text_to_speech@enable_e2ee":
            case "voice_to_text@enable":
            case "voice_to_text@enable_e2ee":
            case "ai_vision@enable_features":
            case "ai_vision@enable_quick_trigger_ocr":
            case "auto_translate@enable":
            case "chat_translate@enable":
            case "chat_translate@show_beta":
            case "voip@enable_notif_call_style":
            case "voip@fullscreen_notification@enable":
            case "features@voip@stranger_call_setting_v2":
            case "voip@setting_call_background@enable":
            case "features@voip@enable_item_base_on_system_ringtone_v2":
            case "features@voip@android_version_apply_pip":
            case "features@voip@feature_ringtone":
            // Toggle 7: Next-Gen JPEG XL (JXL)
            case "jxl_chat@enable_upload":
            case "jxl_chat@upload_e2ee":
            case "jxl_social@feed@uploadjxl":
            case "jxl_social@story@uploadjxl":
                return true;
            default:
                return false;
        }
    }

    public static int evaluateInt(String rawKey, int original, int flags) {
        if (rawKey == null || rawKey.isEmpty() || flags == 0) return original;
        String k = normalizeKey(rawKey);
        if (k.endsWith("promote@subscription@rolled_media_view")) {
            return (flags & FLAG_ADS_SUPPRESSED) != 0 ? 0 : original;
        }
        if ((flags & shortcutIntFlag(k)) != 0) return 1;
        switch (k) {
            // --- Package 2: Remaining Ads, Upsells, Nag Banners ---
            case "reaction_ui@enable_promotion":
                return (flags & FLAG_ADS_SUPPRESSED) != 0 ? 0 : original;
            case "tab_msg_fixed_banner@notification_restrict@enable_type":
                return (flags & (FLAG_ADS_SUPPRESSED | FLAG_TOOLTIPS_SUPPRESSED)) != 0 ? 0 : original;
            case "social@profile@visit_profile_zstyle@enable":
                return (flags & FLAG_ZSTYLE_SUPPRESSED) != 0 ? 0 : original;
            case "zalo_cloud@z_cloud@ui_indicator@iap@backup_detail":
            case "zalo_cloud@z_cloud@ui_indicator@data_loss_warning@setup_banner":
            case "zalo_cloud@z_cloud@force_cloud_info_on_home":
                return (flags & FLAG_ZCLOUD_SUPPRESSED) != 0 ? 0 : original;

            // --- Package 2: Remaining Telemetry, WebView Tracing, QoS & SDK Wakeups ---
            case "features@parse_message_detail@enable_tracking":
            case "features@reaction_config@enable_qos_log":
            case "maintab@tracking":
            case "platform@remote_config_log@enable":
            case "platform@webview@track_feature":
            case "platform@webview@cookie@enable_tracing":
            case "platform_governance@unified_browser_tracking@enable":
            case "social@timeline@enable_performance_tracking":
            case "contacttab@submit_log_sync_contact_enable":
            case "zalosdk@preload@wakeup@wakeup_on_enter_background":
            case "zalosdk@preload@wakeup@wakeup_on_show_activity":
            case "zalosdk@preload@wakeup@wakeup_on_startup":
            case "platform@qos_log@enable_native_multi_files":
                return (flags & FLAG_TRACKERS_SUPPRESSED) != 0 ? 0 : original;

            // --- Package 1 / Toggle 1: Undo Delete (10s), Floating Date, Realtime Preview, Voice v2.3, IME Anim, QR E2EE & Comm4Work ---
            case "undo_delete_message@enable":
            case "chat@enable_floating_date_view":
            case "chat@message@preview_inbox@create_realtime@enable":
            case "reaction_ui@enable_undo_reaction_message_type":
            case "reaction_ui@show_reaction_on_detail":
            case "reaction_ui@show_remove_in_detail":
            case "features@chat_sticker@expand_panel@enable":
            case "features@chat_sticker@expand_suggestion_new_ui@enable":
            case "features@chat_sticker@sheet_store_enable":
            case "features@chat@keyboard_animation":
            case "features@pin_setting@enable_pin_stranger":
            case "features@comm4work@chat_label@enable_chat_filter":
            case "features@comm4work@chat_label@enable_manage_tag":
            case "features@comm4work@chat_label@force_setting_focus_mode":
            case "features@qr@bank_card@can_pin_e2ee":
            case "features@qr@bank_card@canForward":
            case "features@qr@payment_card@can_pin":
            case "features@location@send_poi_enable":
            case "chat_animated_content@enable":
            case "chat_thumb_generate@enable":
            case "chat@message@wrong_message_timestamp@enable":
                return (flags & FLAG_HIDDEN_CHAT_UX) != 0 ? 1 : original;
            case "features@comm4work@chat_label@tag_show_beta_badge":
                return (flags & FLAG_HIDDEN_CHAT_UX) != 0 ? 0 : original;
            case "undo_delete_message@timeout":
                return (flags & FLAG_HIDDEN_CHAT_UX) != 0 ? Math.max(original, UNDO_DELETE_TIMEOUT_MS) : original;
            case "features@comm4work@chat_label@max_conversation_ids":
                return (flags & FLAG_HIDDEN_CHAT_UX) != 0 ? Math.max(original, BOOSTED_COMM4WORK_LABEL_CONVS) : original;
            case "chat@ui_configs@chat_bubble@max_width_percent_large":
                return (flags & FLAG_HIDDEN_CHAT_UX) != 0 ? Math.max(original, BOOSTED_BUBBLE_MAX_WIDTH_PCT) : original;
            case "chat@message@rtf_configs@rtf_font_size_max":
                return (flags & FLAG_HIDDEN_CHAT_UX) != 0 ? Math.max(original, BOOSTED_RTF_FONT_SIZE_MAX) : original;

            // --- Package 1 / Toggle 2: In-Chat Audio Player, MiniApp PDF, MediaStore Voice, Google Photo Picker & View Origin ---
            case "chat_file@audio_file_player":
            case "android@miniapp@pdf_preview@enable":
            case "media_viewer@enable_view_origin":
            case "media_picker@pick_quality@allow_send_original_photo":
            case "media_picker@pick_quality@free_user_can_reupload_original":
            case "media_picker@pick_quality@clear_exif":
            case "share_view@show_caption_toggle":
            case "mediastore@show_voice":
            case "features@gallery@enable_google_photo_picker":
            case "media_picker@pick_quality@using_remember_quality":
                return (flags & FLAG_HIDDEN_MEDIA_READER) != 0 ? 1 : original;
            case "media_picker@pick_quality@show_beta_badge":
                return (flags & FLAG_HIDDEN_MEDIA_READER) != 0 ? 0 : original;
            case "file@max_file_count":
                return (flags & FLAG_HIDDEN_MEDIA_READER) != 0 ? Math.max(original, BOOSTED_MAX_FILE_COUNT) : original;

            // --- Package 1 / Toggle 3: HTTP/3 (QUIC), Global Search v3, Multi-Task, ESC Back & OS Font Sync ---
            case "network@enable_http3":
            case "platform@enable_esc_as_back":
            case "features@setting@sync_os_font_size@enable":
            case "features@globalsearch@globalsearch_v3@enable":
            case "cache_manager@enable":
            case "platform@webview@preinit@enable":
                return (flags & FLAG_HIDDEN_NETWORK_CAMERA) != 0 ? 1 : original;
            case "inapp_browser_config@unified_ui@max_minimized_tasks":
                return (flags & FLAG_HIDDEN_NETWORK_CAMERA) != 0 ? Math.max(original, BOOSTED_MAX_MINIMIZED_TASKS) : original;

            // --- Package 1 / Toggle 4: MediaPipe Face FX, Story Beauty, Mini Profile, Stranger Privacy & Feed UI ---
            case "mediapipe@faceeffect@enable":
            case "social@story@enable_beauty_mode":
            case "social@feed_multi_photo@enable_layout_multi_photo":
            case "social@emoji_status@enable":
            case "social@feed_reactions@enable_ui_v3":
            case "inapp_browser_config@unified_ui@enable":
            case "new_mini_profile@enable":
            case "friend_new_finding_ui@enable":
            case "story@text_story@enable_thumb_font":
            case "social@post_feed@new_typo":
            case "social@story@enable_camera_gallery_mini":
            case "profile@hide_stranger_info_enable":
            case "feed@feed_snapshot@enable":
            case "feed@enable_cates":
            case "group@enable_group_lobby_bts":
            case "social@emoji_status@anim_tab_me@enable":
            case "features@profile_music@suggest_music@enable":
            case "friend_profile@enable":
                return (flags & FLAG_HIDDEN_SOCIAL_BEAUTY) != 0 ? 1 : original;

            // --- Package 1 / Toggle 5: E2EE Incognito, Account Export, Email Setup, Deactivated Friends & Data Hub ---
            case "features@e2ee@incognito":
            case "features@setting@account@export_data@enable":
            case "features@setting@account@email_setup@enable":
            case "contacttab@enable_deactivated_friends":
            case "backup_pc2mobile@enable":
            case "qr_login_pcweb@ocr@enable":
            case "sensitive_data_hub@enable":
            case "zalo_transfer@address_book@enable":
            case "safety@zinstant@security_hub@enable":
                return (flags & FLAG_HIDDEN_TOOLS_CLEANUP) != 0 ? 1 : original;

            // --- Package 1 / Toggle 6: Native TTS/STT, AI Vision, Translate, VoIP PiP, Call BG & Ringtone v2 ---
            case "text_to_speech@enable":
            case "text_to_speech@enable_e2ee":
            case "voice_to_text@enable":
            case "voice_to_text@enable_e2ee":
            case "ai_vision@enable_features":
            case "ai_vision@enable_quick_trigger_ocr":
            case "auto_translate@enable":
            case "chat_translate@enable":
            case "voip@enable_notif_call_style":
            case "voip@fullscreen_notification@enable":
            case "features@voip@stranger_call_setting_v2":
            case "voip@setting_call_background@enable":
            case "features@voip@enable_item_base_on_system_ringtone_v2":
            case "features@voip@android_version_apply_pip":
            case "features@voip@feature_ringtone":
                return (flags & FLAG_HIDDEN_SPEECH_TRANSLATE_CALL) != 0 ? 1 : original;
            case "chat_translate@show_beta":
                return (flags & FLAG_HIDDEN_SPEECH_TRANSLATE_CALL) != 0 ? 0 : original;

            // --- Package 1 / Toggle 7: Next-Gen JPEG XL (JXL) ---
            case "jxl_chat@enable_upload":
            case "jxl_chat@upload_e2ee":
            case "jxl_social@feed@uploadjxl":
            case "jxl_social@story@uploadjxl":
                return (flags & FLAG_HIDDEN_NEXTGEN_CODECS) != 0 ? 1 : original;

            default:
                return original;
        }
    }

    public static boolean evaluateBool(String rawKey, boolean original, int flags) {
        if (rawKey == null || rawKey.isEmpty() || (flags & FLAG_HIDDEN_NETWORK_CAMERA) == 0) {
            return original;
        }
        String k = normalizeKey(rawKey);
        if ("platform@camera@enable_camera_x".equals(k)) return true;
        if ("platform@camera@use_legacy_approach".equals(k)) return false;
        return original;
    }

    public static long evaluateLong(String rawKey, long original, int flags) {
        if (rawKey == null || rawKey.isEmpty() || flags == 0) return original;
        String k = normalizeKey(rawKey);
        switch (k) {
            case "friend@relation_cleanup@enable":
            case "friend@relation_cleanup@select_all_candidates":
            case "friend@relation_cleanup@filter_chat@enable":
            case "friend@relation_cleanup@suggest_from_delete_friend@enable":
                return (flags & FLAG_HIDDEN_TOOLS_CLEANUP) != 0 ? 1L : original;
            case "platform@location@submit_device_tracking_info_interval":
                return (flags & FLAG_TRACKERS_SUPPRESSED) != 0
                    ? Math.max(original, SAFE_DISABLED_TRACKING_INTERVAL_MS)
                    : original;
            default:
                return original;
        }
    }

    public static JSONObject evaluateJson(String rawKey, JSONObject original, int flags) {
        // Never fabricate a non-null JSONObject when Zalo's config returned null (#137, #141).
        if (original == null || rawKey == null || rawKey.isEmpty() || flags == 0) {
            return original;
        }
        String k = normalizeKey(rawKey);
        if ("social@story@promotion_story".equals(k) || "social@mini_survey_mutual_feed".equals(k)) {
            return (flags & FLAG_ADS_SUPPRESSED) != 0 ? new JSONObject() : original;
        }
        if ("auto_translate@rm_setting@zinstant_data_banner_promote".equals(k)
                || "auto_translate@rm_setting@zinstant_data_msg_promote".equals(k)) {
            return (flags & (FLAG_ADS_SUPPRESSED | FLAG_TOOLTIPS_SUPPRESSED)) != 0 ? new JSONObject() : original;
        }
        return original;
    }

    public static boolean evaluateLegacyBool(String key, boolean original, int flags) {
        if (key == null || key.isEmpty() || flags == 0) return original;
        if ((flags & shortcutBoolFlag(key)) != 0) return true;
        switch (key) {
            case "ENABLE_SUPPORT_HEIC_FORMAT":
                return (flags & FLAG_HIDDEN_NEXTGEN_CODECS) != 0 ? true : original;
            case "ENABLE_FEED_TRANSLATE":
                return (flags & FLAG_HIDDEN_SPEECH_TRANSLATE_CALL) != 0 ? true : original;
            case "CONFIG_ENABLE_CLONE_GROUP":
                return (flags & FLAG_HIDDEN_TOOLS_CLEANUP) != 0 ? true : original;
            case "ENABLE_CAMERA_DOCUMENT_SCANNER":
                return (flags & FLAG_HIDDEN_NETWORK_CAMERA) != 0 ? true : original;
            case "ENABLE_GALLERY_SWIPE_TO_MULTI_SELECT":
                return (flags & FLAG_HIDDEN_MEDIA_READER) != 0 ? true : original;
            case "CONFIG_ENABLE_GROUP_NAME_COLOR":
            case "CONFIG_ENABLE_MINI_PROFILE":
            case "ENABLE_COMMENT_PHOTO_STICKER":
            case "ENABLE_AUTO_PLAY_STICKER_IN_STICKER_POPUP":
                return (flags & FLAG_HIDDEN_CHAT_UX) != 0 ? true : original;
            case "ENABLE_BIG_OLD_FILE_TOOL":
                return (flags & FLAG_HIDDEN_TOOLS_CLEANUP) != 0 ? true : original;
            case "ENABLE_SUGGEST_PROMOTION":
                return (flags & FLAG_ADS_SUPPRESSED) != 0 ? false : original;
            case "ENABLE_SUBMIT_TRACKING_LOG_STICKER_PANEL":
            case "ENABLE_SUBMIT_TRACKING_LOG_SUGGEST_STICKER":
                return (flags & FLAG_TRACKERS_SUPPRESSED) != 0 ? false : original;
            default:
                if (isChatResourceAnalyzerKey(key)) {
                    return (flags & FLAG_HIDDEN_TOOLS_CLEANUP) != 0 ? true : original;
                }
                return original;
        }
    }

    public static int evaluateLegacyInt(String key, int original, int flags) {
        if ("KEEP_SUGGEST_STICKER_AFTER_SEND_MSG".equals(key)
                && (flags & FLAG_HIDDEN_SHORTCUTS) != 0) return 1;
        if (("CONFIG_AUTO_DOWNLOAD_HD".equals(key)
                || "CONFIG_ENABLE_AUTO_OPEN_FILE_AFTER_DOWNLOAD".equals(key))
                && (flags & FLAG_HIDDEN_MEDIA_READER) != 0) {
            return 1;
        }
        if (("ENABLE_SEARCH_MENTION_WITHOUT_PREFIX".equals(key)
                || "CONFIG_ENABLE_GROUP_NAME_COLOR".equals(key)
                || "CONFIG_ENABLE_MINI_PROFILE".equals(key)
                || "ENABLE_CHAT_BUBBLES_ANDROID_11".equals(key))
                && (flags & FLAG_HIDDEN_CHAT_UX) != 0) {
            return 1;
        }
        if ("ENABLE_BIOMETRIC_SETTING_2FA_LOGIN".equals(key)
                && (flags & FLAG_HIDDEN_TOOLS_CLEANUP) != 0) {
            return 1;
        }
        if ("ENABLE_CALL_TEXT_SUPPORT".equals(key)
                && (flags & FLAG_HIDDEN_SPEECH_TRANSLATE_CALL) != 0) {
            return 1;
        }
        if (isChatResourceAnalyzerKey(key) && (flags & FLAG_HIDDEN_TOOLS_CLEANUP) != 0) {
            return 1;
        }
        return original;
    }
}
