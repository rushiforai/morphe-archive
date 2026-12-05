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
    public static final String OA_KNOWN_UIDS = "oa_known_uids:";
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
    public static final String FLOATING_DOCK = "floating_dock";
    public static final String DOCK_STYLE = "dock_style";

    public enum DockStyle { DEFAULT, ZEN_BLUR, LIQUID_GLASS }

    public static DockStyle dockStyle(Context context) {
        SharedPreferences prefs = of(context);
        String style = prefs.getString(DOCK_STYLE, "");
        if (DockStyle.DEFAULT.name().equals(style)) return DockStyle.DEFAULT;
        if (DockStyle.LIQUID_GLASS.name().equals(style)) return DockStyle.LIQUID_GLASS;
        if (DockStyle.ZEN_BLUR.name().equals(style)) return DockStyle.ZEN_BLUR;
        return prefs.getBoolean(FLOATING_DOCK, false) ? DockStyle.LIQUID_GLASS : DockStyle.ZEN_BLUR;
    }
    public static final String LIQUID_GLASS_ENABLED = "liquid_glass_enabled";
    public static final String STOCK_APPEARANCE = "stock_appearance";
    public static final String SOFT_BLUR = "soft_blur";
    public static final String LIQUID_GLASS_MESSAGES = "liquid_glass_messages";
    public static final String LIQUID_GLASS_NAV = "liquid_glass_nav";
    public static final String LIQUID_GLASS_CHAT = "liquid_glass_chat";
    public static final String LIQUID_GLASS_TABS = "liquid_glass_tabs";
    /*
     * Liquid glass look, edited in the "Customize liquid glass" dialog and applied to live bars
     * without a recreate. Defaults and ranges live in LiquidGlassNav.GlassConfig.
     */
    /** Backdrop blur of the pill, dp (0-8). */
    public static final String LIQUID_GLASS_BLUR_DP = "liquid_glass_blur_dp";
    /** Rim refraction depth of the pill, dp (0-24). */
    public static final String LIQUID_GLASS_REFRACT_DP = "liquid_glass_refract_dp";
    /** Tint coverage in Zalo's light theme, percent (0-80). */
    public static final String LIQUID_GLASS_TINT_LIGHT = "liquid_glass_tint_light";
    /** Tint coverage in Zalo's dark theme, percent (0-80). */
    public static final String LIQUID_GLASS_TINT_DARK = "liquid_glass_tint_dark";
    /** Rainbow (chromatic) split at the rim, percent (0-100; 100 = shader dispersion 0.5). */
    public static final String LIQUID_GLASS_DISPERSION = "liquid_glass_dispersion";
    /** Glass drop under the selected tab. */
    public static final String LIQUID_GLASS_DROP = "liquid_glass_drop";
    /** Dragging the drop along the bar switches tabs. */
    public static final String LIQUID_GLASS_DRAG = "liquid_glass_drag";
    /** Lens press depth and drop lift on touch. */
    public static final String LIQUID_GLASS_PRESS = "liquid_glass_press";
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

    /** Reads a boolean option; a missing context means the option is treated as off. */
    public static boolean stockAppearance(Context context) {
        return bool(context, STOCK_APPEARANCE, false);
    }

    public static boolean stockAppearance() {
        return stockAppearance(app.template.extension.zalo.shared.ZaloEnv.appContext(
            app.template.extension.zalo.buglog.Patch.LIQUID_GLASS_NAVIGATION_BAR));
    }

    public static boolean glassEnabled(Context context, String key) {
        return !stockAppearance(context) && bool(context, LIQUID_GLASS_ENABLED, true)
            && bool(context, key, true);
    }

    public static boolean softBlur(Context context) {
        return !stockAppearance(context) && bool(context, SOFT_BLUR, true);
    }

    public static boolean surfaceEffect(Context context, String key) {
        return softBlur(context) || glassEnabled(context, key);
    }

    private static boolean ofStockAppearance(Context context) {
        return context != null && of(context).getBoolean(STOCK_APPEARANCE, false);
    }

    public enum RecordingMode { OFF, AUTO, MANUAL }

    private static String recordingModeKey(boolean video) {
        return video ? "video_recording_mode" : "voice_recording_mode";
    }

    public static RecordingMode recordingMode(android.content.SharedPreferences prefs, boolean video) {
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

    public static boolean customAvatar(Context context, String location) {
        return !stockAppearance(context) && bool(context, CUSTOM_AVATAR, true) && bool(context, location, true);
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
        String[] switches = {THANOS_EFFECT, FLOATING_DOCK, SOFT_BLUR, LIQUID_GLASS_ENABLED, LIQUID_GLASS_NAV, LIQUID_GLASS_CHAT,
            LIQUID_GLASS_TABS, LIQUID_GLASS_MESSAGES, CUSTOM_AVATAR, CHAT_HEADER_AVATAR, MESSAGES_AVATAR,
            TRUE_BLACK_CALL_SCREEN, MUTE_ALL_IN_MUTED_GROUPS, HIDE_DISCOVERY, HIDE_ONLINE_STATUS,
            HIDE_TYPING, HIDE_READ_RECEIPTS, SHOW_MARK_AS_READ_BUTTON, HIDE_DELIVERY_RECEIPTS,
            KEEP_RECALLED_MESSAGES, CALL_RECORDING, LIQUID_GLASS_DROP, LIQUID_GLASS_DRAG, LIQUID_GLASS_PRESS,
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
                return true;
            default:
                return context != null && of(context).getBoolean(key, fallback);
        }
    }
}
