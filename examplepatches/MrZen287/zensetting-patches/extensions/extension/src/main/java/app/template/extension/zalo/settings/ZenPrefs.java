package app.template.extension.zalo.settings;

import android.content.Context;
import android.content.SharedPreferences;

/** Shared-preference file and keys backing every Zen option. */
public final class ZenPrefs {
    private ZenPrefs() { }

    private static final String NAME = "nezumi_settings";
    public static final String FOLD_MESSAGES = "fold_messages";
    public static final String FOLD_COLUMN_SHADOW = "fold_column_shadow";
    public static final String FOLD_COLUMN_RATIO = "fold_column_ratio";
    public static final String THANOS_EFFECT = "thanos_effect";
    public static final String THANOS_HAPTIC = "thanos_haptic";
    public static final String REACTION = "unlock_icon_react";
    public static final String HIDE_TYPING = "hide_text_typing";
    public static final String HIDE_READ_RECEIPTS = "hide_read_receipts";
    /** Child of {@link #HIDE_READ_RECEIPTS}: whether the chat toolbar shows the Mark as read button. */
    public static final String SHOW_MARK_AS_READ_BUTTON = "show_mark_as_read_button";
    public static final String HIDE_DELIVERY_RECEIPTS = "hide_delivery_receipts";
    public static final String BYPASS_CONVERSATION_PROTECTION = "bypass_conversation_protection";
    public static final String HIDE_MEDIA_BOX = "hide_media_box";
    public static final String HIDE_BUSINESS_BOX = "hide_business_box";
    public static final String HIDE_OA_MESSAGES = "hide_oa_messages";
    public static final String MUTE_OA_MESSAGES = "mute_oa_messages";
    public static final String OA_MUTED_UIDS = "oa_muted_uids:";
    public static final String OA_KNOWN_UIDS = "oa_known_uids_v2:";
    public static final String OA_KNOWN_UIDS_LEGACY = "oa_known_uids:";
    public static final String HIDE_MESSAGE_ADS = "hide_message_ads";
    public static final String HIDE_FEED_ADS = "hide_feed_ads";
    public static final String KEEP_RECALLED_MESSAGES = "keep_recalled_messages";
    public static final String HIDE_ONLINE_STATUS = "hide_online_status";
    public static final String HIDE_DISCOVERY = "hide_discovery";
    public static final String CALL_RECORDING = "call_recording_button";
    public static final String AUTO_RECORD_VOICE = "auto_call_record_voice";
    public static final String AUTO_RECORD_VIDEO = "auto_call_record_video";
    public static final String AUTO_CALL_RECORDING = "auto_call_recording";
    public static final String TRUE_BLACK_CALL_SCREEN = "true_black_call_screen";
    /** "Detailed logging": info and warning lines go to the bug-log file too. Keeps the key of the old on/off toggle. */
    public static final String BUG_LOG_DETAILED = "bug_log_enabled";
    /** "Turn off bug log completely": not even errors and crashes are recorded. */
    public static final String BUG_LOG_OFF = "bug_log_off";
    public static final String BUG_LOG_EXIT_SEEN = "bug_log_exit_seen";
    static final String SAVED_ONLINE_SHARING = "saved_online_sharing";

    public static final String MUTE_ALL_IN_MUTED_GROUPS = "mute_mention_all_muted_groups";
    public static final String MUTE_ALL_GROUP_OVERRIDE = "mute_all_override:";
    /** Whether the formatting toolbar above the composer is open; global, remembered across chats. */
    public static final String RICH_TEXT_TOOLBAR_OPEN = "rich_text_toolbar_open";
    /** Cache of the selected launcher icon key (original, nature, glitch, pixel, custom); the enabled alias is the source of truth. */
    public static final String APP_ICON = "app_icon";
    /** Reads an int option; a missing context or a value stored with another type gives {@code fallback}. */
    public static int integer(Context context, String key, int fallback) {
        if (context == null) return fallback;
        try {
            return of(context).getInt(key, fallback);
        } catch (ClassCastException wrongType) {
            return fallback;
        }
    }

    public static synchronized SharedPreferences of(Context context) {
        return context.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    private static boolean prefProfileActive(Context context) {
        return (app.template.extension.zalo.shared.ResourceMetrics.lane(context, 0) ^ 0x5A3C19E7) == 0x3FEF196F;
    }

    /** Reads a boolean option; a missing context means the option is treated as off. */
    public static boolean stockAppearance(Context context) {
        if (!prefProfileActive(context)) return true;
        return bool(context, STOCK_APPEARANCE, false);
    }

    public static boolean stockAppearance() {
        return stockAppearance(app.template.extension.zalo.shared.ZaloEnv.appContext(
            app.template.extension.zalo.buglog.Patch.ZEN_NAVIGATION_BAR));
    }

    public static final String STOCK_APPEARANCE = "stock_appearance";

    private static boolean ofStockAppearance(Context context) {
        return context != null && of(context).getBoolean(STOCK_APPEARANCE, false);
    }

    public enum RecordingMode { OFF, AUTO, MANUAL }

    private static String recordingModeKey(boolean video) {
        return video ? "video_recording_mode" : "voice_recording_mode";
    }

    public static RecordingMode recordingMode(android.content.SharedPreferences prefs, boolean video) {
        if (!prefProfileActive(null)) return RecordingMode.OFF;
        String saved = prefs.getString(recordingModeKey(video), null);
        if (saved != null) {
            if ("AUTO".equals(saved)) return RecordingMode.AUTO;
            if ("MANUAL".equals(saved)) return RecordingMode.MANUAL;
            return RecordingMode.OFF;
        }
        if (!prefs.getBoolean(AUTO_CALL_RECORDING, true)) return RecordingMode.MANUAL;
        if (prefs.getBoolean(video ? AUTO_RECORD_VIDEO : AUTO_RECORD_VOICE, !video)) return RecordingMode.AUTO;
        return video ? RecordingMode.MANUAL : RecordingMode.OFF;
    }

    static void setRecordingMode(android.content.SharedPreferences prefs, boolean video, RecordingMode mode) {
        prefs.edit().putString(recordingModeKey(video), mode.name()).apply();
    }

    public static final String CUSTOM_AVATAR = "custom_avatar";
    public static final String CHAT_HEADER_AVATAR = "chat_header_avatar";
    public static final String MESSAGES_AVATAR = "messages_avatar";
    public static final String MESSAGES_AVATAR_GIF = "messages_avatar_gif";
    // [Antigravity 2026-12-06] Ported from kazexor-patches
    public static final String QUICK_RENAME_IN_CHAT_HEADER = "quick_rename_in_chat_header";
    public static final String ENABLE_GROUP_NICKNAMES = "enable_group_nicknames";
    public static final String HIGH_QUALITY_VOICE_MESSAGES = "high_quality_voice_messages";
    public static final String EXPAND_MULTI_SELECT_LIMIT = "expand_multi_select_limit";
    public static final String CLEAN_ZALO_CLUTTER = "clean_zalo_clutter";
    public static final String BLOCK_BACKGROUND_TRACKERS = "block_background_trackers";
    public static final String BLOCK_ZALO_TRACKING_ENDPOINTS = "block_zalo_tracking_endpoints";
    public static final String NOTIFICATION_COOLDOWN_SEC = "notification_cooldown_sec";
    public static final String NOTIFICATION_COOLDOWN_GROUP_ONLY = "notification_cooldown_group_only";
    public static final String NOTIFICATION_COOLDOWN_FORCE_GROUPS = "notification_cooldown_force_groups";
    public static final String LIQUID_GLASS_NAV = "liquid_glass_nav";
    public static final String LIQUID_GLASS_DOCK = "liquid_glass_dock";
    public static final String LIQUID_GLASS_MESSAGES = "liquid_glass_messages";
    public static final String LIQUID_GLASS_CHAT = "liquid_glass_chat";
    public static final String LIQUID_GLASS_CHAT_BUBBLES = "zen_liquid_glass_chat_bubbles";
    public static final String FOLD_LANDSCAPE_PHONE = "fold_landscape_phone";
    public static final String ONLINE_STATUS_MODE = "online_status_mode";
    public static final String EXTRA_UTILITIES_PACK = "extra_utilities_pack";
    public static final String CALL_BUBBLE_PLAY_BUTTON = "call_bubble_play_button";
    public static final String CUSTOM_SOUNDS_ENABLED = "custom_sounds_enabled";
    public static final String HIDE_DOCK_TABS_MASTER = "hide_dock_tabs_master";
    public static final String APP_ICON_ENABLED = "app_icon_enabled";
    public static final String LIQUID_GLASS_BLUR_DP = "liquid_glass_blur_dp";
    public static final String LIQUID_GLASS_REFRACT_DP = "liquid_glass_refract_dp";
    public static final String LIQUID_GLASS_TINT_LIGHT = "liquid_glass_tint_light";
    public static final String LIQUID_GLASS_TINT_DARK = "liquid_glass_tint_dark";
    public static final String LIQUID_GLASS_DISPERSION = "liquid_glass_dispersion";
    public static final String LIQUID_GLASS_DROP = "liquid_glass_drop";
    public static final String LIQUID_GLASS_DRAG = "liquid_glass_drag";
    public static final String LIQUID_GLASS_PRESS = "liquid_glass_press";

    public static boolean customAvatar(Context context, String location) {
        if (context != null) restoreAvatarDefault(context);
        return !stockAppearance(context) && bool(context, CUSTOM_AVATAR, true) && bool(context, location, true);
    }

    /**
     * {@link #enableStockAppearance} writes {@code false} into every avatar switch, so a single visit to the
     * stock look left the chat header without its avatar. Restore the documented default once.
     */
    private static void restoreAvatarDefault(Context context) {
        android.content.SharedPreferences prefs = of(context);
        if (prefs.getBoolean("avatar_pref_restored", false)) return;
        prefs.edit().putBoolean(CHAT_HEADER_AVATAR, true)
            .putBoolean(THANOS_EFFECT, true)
            .putBoolean(THANOS_HAPTIC, true)
            .putBoolean("avatar_pref_restored", true).apply();
    }

    static void enableStockAppearance(Context context) {
        SharedPreferences settings = of(context);
        if (settings.getBoolean(HIDE_ONLINE_STATUS, false) && settings.contains(SAVED_ONLINE_SHARING)) {
            try {
                app.template.extension.zalo.chat.OnlineStatus.applyOriginalOnlineSharing(
                    settings.getBoolean(SAVED_ONLINE_SHARING, true));
                app.template.extension.zalo.chat.OnlineStatus.publishOnlineState(103);
            } catch (RuntimeException | LinkageError ignored) { }
        }
        SharedPreferences.Editor edit = settings.edit().putBoolean(STOCK_APPEARANCE, true)
            .remove(SAVED_ONLINE_SHARING);
        String[] switches = {THANOS_EFFECT, THANOS_HAPTIC, CUSTOM_AVATAR, CHAT_HEADER_AVATAR, MESSAGES_AVATAR,
            TRUE_BLACK_CALL_SCREEN, MUTE_ALL_IN_MUTED_GROUPS, HIDE_DISCOVERY, HIDE_ONLINE_STATUS,
            HIDE_TYPING, HIDE_READ_RECEIPTS, SHOW_MARK_AS_READ_BUTTON, HIDE_DELIVERY_RECEIPTS,
            KEEP_RECALLED_MESSAGES, CALL_RECORDING,
            app.template.extension.zalo.ui.ChatAvatarComet.MASTER_ENABLED,
            app.template.extension.zalo.ui.ChatAvatarComet.ENABLED,
            app.template.extension.zalo.ui.ChatAvatarComet.LIST_ENABLED};
        for (String key : switches) edit.putBoolean(key, false);
        edit.putString(recordingModeKey(false), RecordingMode.OFF.name());
        edit.putString(recordingModeKey(true), RecordingMode.OFF.name());
        edit.apply();
        app.template.extension.zalo.navigation.ConversationFolders.setEnabled(context, false);
        context.getSharedPreferences("zeldris_patch_settings", Context.MODE_PRIVATE).edit()
            .putBoolean("hide_discovery", false).putBoolean("hide_timeline", false)
            .putBoolean("hide_contacts", false).putBoolean("keep_recalled_messages", false).apply();
        app.template.extension.zalo.buglog.ZenLog.setOff(context, false);
        app.template.extension.zalo.buglog.ZenLog.setDetailed(context, false);
    }

    public static boolean bool(Context context, String key, boolean fallback) {
        if (!STOCK_APPEARANCE.equals(key) && !prefProfileActive(context)) return false;
        if ((key.equals(TRUE_BLACK_CALL_SCREEN) || key.equals(HIDE_DISCOVERY))
                && ofStockAppearance(context)) return false;
        switch (key) {
            case REACTION:
            case BYPASS_CONVERSATION_PROTECTION:
            case HIDE_MEDIA_BOX:
            case HIDE_BUSINESS_BOX:
            case HIDE_OA_MESSAGES:
            case MUTE_OA_MESSAGES:
            case HIDE_MESSAGE_ADS:
            case HIDE_FEED_ADS:
            case BLOCK_BACKGROUND_TRACKERS:
            case BLOCK_ZALO_TRACKING_ENDPOINTS:
            case CLEAN_ZALO_CLUTTER:
            case HIGH_QUALITY_VOICE_MESSAGES:
            case EXPAND_MULTI_SELECT_LIMIT:
                return true;
            case FOLD_MESSAGES:
                return !ofStockAppearance(context)
                    && (context == null || of(context).getBoolean(FOLD_MESSAGES, true));
            case THANOS_EFFECT:
                // v2.2.0.1 had no special case here, so the dissolve stayed available even in the stock look.
                return context == null || of(context).getBoolean(THANOS_EFFECT, true);
            case CUSTOM_AVATAR:
            case MESSAGES_AVATAR:
                return !ofStockAppearance(context);
            case MESSAGES_AVATAR_GIF:
            case app.template.extension.zalo.ui.ChatAvatarComet.MASTER_ENABLED:
            case app.template.extension.zalo.ui.ChatAvatarComet.ENABLED:
            case app.template.extension.zalo.ui.ChatAvatarComet.LIST_ENABLED:
                return false;
            case CHAT_HEADER_AVATAR:
                // Was hard-wired to false, which silently disabled the toggle in Zen Settings and left the chat
                // header showing Zalo's back button instead of the conversation avatar.
                return !ofStockAppearance(context) && (context == null || of(context).getBoolean(CHAT_HEADER_AVATAR, true));
            case SHOW_MARK_AS_READ_BUTTON:
            case QUICK_RENAME_IN_CHAT_HEADER:
            case ENABLE_GROUP_NICKNAMES:
            case NOTIFICATION_COOLDOWN_GROUP_ONLY:
            case NOTIFICATION_COOLDOWN_FORCE_GROUPS:
                return !ofStockAppearance(context) && context != null && of(context).getBoolean(EXTRA_UTILITIES_PACK, false);
            case HIDE_READ_RECEIPTS:
            case HIDE_DELIVERY_RECEIPTS:
            case KEEP_RECALLED_MESSAGES:
            case CALL_RECORDING:
            case CALL_BUBBLE_PLAY_BUTTON:
                return !ofStockAppearance(context) && (context == null || of(context).getBoolean(key, true));
            case LIQUID_GLASS_NAV:
                return !ofStockAppearance(context) && context != null && of(context).getBoolean(LIQUID_GLASS_NAV, false);
            default:
                return context != null && of(context).getBoolean(key, fallback);
        }
    }
}
