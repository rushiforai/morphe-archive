package app.template.extension.zalo.settings;

import android.content.Context;
import android.content.SharedPreferences;

/** Shared-preference file and keys backing every Nezumi option. */
public final class NezumiPrefs {
    private NezumiPrefs() { }

    private static final String NAME = "nezumi_settings";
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
    public static final String RICH_TEXT = "rich_text_toolbar";
    /** Whether the formatting toolbar above the composer is open; global, remembered across chats. */
    public static final String RICH_TEXT_TOOLBAR_OPEN = "rich_text_toolbar_open";
    /** Cache of the selected launcher icon key (original, nature, glitch, pixel, custom); the enabled alias is the source of truth. */
    public static final String APP_ICON = "app_icon";
    /** Liquid glass navigation bar; default on. Read when the main screen is created (the Activity is recreated on change). */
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
        SharedPreferences preferences = context.getSharedPreferences(NAME, Context.MODE_PRIVATE);
        String migration = "liquid_glass_default_off_2038";
        if (!preferences.getBoolean(migration, false)) {
            preferences.edit().putBoolean(LIQUID_GLASS_ENABLED, false)
                .putBoolean(migration, true).commit();
        }
        return preferences;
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
        return !stockAppearance(context) && bool(context, LIQUID_GLASS_ENABLED, false) && !softBlur(context)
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

    public static boolean bool(Context context, String key, boolean fallback) {
        if ((key.equals(RICH_TEXT) || key.equals(TRUE_BLACK_CALL_SCREEN) || key.equals(HIDE_DISCOVERY))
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
