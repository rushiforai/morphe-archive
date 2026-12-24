package dev.vortexnode.sbrowserx.extension;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class SBrowserXPrefs {
    public static final String PREFS_NAME = "sbrowserx_prefs";

    public static final String KEY_WEBRTC_POLICY = "webrtc_ip_policy";
    public static final String KEY_FINGERPRINT_PROTECTION = "fingerprint_protection_enabled";
    public static final String KEY_HIDE_SAMSUNG_ADBLOCKERS = "hide_samsung_adblockers_enabled";
    public static final String KEY_BOTTOM_BAR_BLUR = "bottom_bar_blur_enabled";
    public static final String KEY_BOTTOM_BAR_TRANSPARENCY = "bottom_bar_transparency_percent";
    public static final String KEY_URL_BAR_BLUR = "url_bar_blur_enabled";
    public static final String KEY_URL_BAR_TRANSPARENCY = "url_bar_transparency_percent";
    public static final String KEY_COMPACT_BAR_BLUR = "compact_bar_blur_enabled";
    public static final String KEY_COMPACT_BAR_TRANSPARENCY = "compact_bar_transparency_percent";
    public static final String KEY_MORE_MENU_BLUR = "more_menu_blur_enabled";
    public static final String KEY_MORE_MENU_TRANSPARENCY = "more_menu_transparency_percent";
    public static final String KEY_EXT_POPUP_BLUR = "extensions_popup_blur_enabled";
    public static final String KEY_EXT_POPUP_TRANSPARENCY = "extensions_popup_transparency_percent";
    public static final String KEY_COMPACT_AI_BUTTON = "compact_ai_slot_button";
    public static final String KEY_HOME_LONG_PRESS_CLOSE_BG = "home_long_press_close_bg";
    public static final String KEY_TABS_LONG_PRESS_CLOSE_BG = "tabs_long_press_close_bg";
    public static final String KEY_AUTO_HIGH_CONTRAST_DARK = "auto_high_contrast_dark";
    public static final String KEY_START_PAGE_ADDRESS_BAR_SHORTCUTS = "sp_address_bar_shortcuts";
    public static final String KEY_UNLIMITED_TABS = "unlimited_tabs_enabled";
    public static final String KEY_TEXT_REFLOW_ZOOM = "text_reflow_zoom_enabled";
    public static final String KEY_BACKUP_LOCAL_AUTO = "backup_local_auto";
    public static final String KEY_BACKUP_LOCAL_INTERVAL = "backup_local_interval";
    public static final String KEY_BACKUP_LOCAL_TREE = "backup_local_tree_uri";
    public static final String KEY_BACKUP_LOCAL_TS = "backup_last_ts_local";
    public static final String KEY_BACKUP_DRIVE_AUTO = "backup_drive_auto";
    public static final String KEY_BACKUP_DRIVE_INTERVAL = "backup_drive_interval";
    public static final String KEY_BACKUP_DRIVE_TREE = "backup_drive_tree_uri";
    public static final String KEY_BACKUP_DRIVE_TS = "backup_last_ts_drive";
    public static final String KEY_BACKUP_LOCAL_INCLUDE_BOOKMARKS = "backup_local_include_bookmarks";
    public static final String KEY_BACKUP_DRIVE_INCLUDE_BOOKMARKS = "backup_drive_include_bookmarks";
    public static final String KEY_SP_ENABLED = "start_page_enabled";
    public static final String KEY_SP_WP_MODE = "start_page_wp_mode";
    public static final String KEY_SP_WP_DIM = "start_page_wp_dim";
    public static final String KEY_SP_WP_DAILY = "start_page_wp_daily";
    public static final String KEY_SP_WP_DATE = "start_page_wp_date";
    public static final String KEY_SP_WP_IDX = "start_page_wp_idx";
    public static final String KEY_SP_WP_VER = "start_page_wp_ver";
    public static final String KEY_SP_WP_ONLINE_SOURCE = "start_page_wp_online_source";
    public static final String KEY_SP_WP_INTERVAL = "start_page_wp_interval";
    public static final String KEY_SP_WP_LAST_TS = "start_page_wp_last_ts";
    public static final String KEY_SP_WP_MIX_CURSOR = "start_page_wp_mix_cursor";
    public static final String KEY_SP_WX_ENABLED = "start_page_wx_enabled";
    public static final String KEY_SP_WX_CITY = "start_page_wx_city";
    public static final String KEY_SP_WX_UNIT = "start_page_wx_unit";
    public static final String KEY_SP_SHORTCUTS = "start_page_shortcuts_json";
    public static final String KEY_SP_FOLDER_RECENT_COLORS = "start_page_folder_recent_colors";
    public static final String KEY_SP_GRID_COLS = "start_page_grid_cols";
    public static final String KEY_SP_TILE_FILL = "start_page_tile_fill";
    private static final String KEY_SP_HIDE_LABELS = "sp_hide_labels";
    private static final String KEY_SP_FAB_POS = "start_page_fab_pos";
    private static final String KEY_SP_STARTUP_MODE = "start_page_startup_mode";
    private static final String KEY_SP_TILE_SIZE = "start_page_tile_size";
    private static final String KEY_SP_TOP_OFFSET = "start_page_top_offset";
    private static final String KEY_SP_WEATHER_COMPACT = "start_page_weather_compact";
    private static final String KEY_SP_WEATHER_STYLE = "start_page_weather_style";
    private static final String KEY_SP_WEATHER_FORECAST = "start_page_weather_forecast";
    private static final String KEY_SP_WEATHER_DYNAMIC_BG = "start_page_weather_dynamic_bg";
    public static final String KEY_FORCE_READER_MODE = "force_reader_mode";
    public static final String KEY_CLOSE_LAST_TAB_SP = "close_last_tab_start_page";
    public static final String KEY_PER_SITE_ZOOM_ENABLED = "per_site_zoom_enabled";
    public static final String KEY_PER_SITE_ZOOM_MAP = "per_site_zoom_map";
    private static final String KEY_SP_GLASS_OPACITY = "start_page_glass_opacity";
    private static final String KEY_SP_HIDE_FABS = "start_page_hide_fabs";
    private static final String KEY_AMOLED_V141_RESET_DONE = "amoled_v141_reset_done";
    public static final String KEY_CUSTOM_SEARCH_ENGINES = "custom_search_engines_json";
    public static final String KEY_AMOLED_BLACK = "amoled_black_enabled";
    public static final String KEY_MATERIAL_YOU_ACCENT = "material_you_accent_enabled";
    public static final String KEY_FORCE_ADAPTIVE_DARK = "force_adaptive_dark_enabled";
    public static final String KEY_DARK_BRIGHT_IMAGES = "dark_bright_images_enabled";
    public static final String KEY_EXTERNAL_DOWNLOADER = "external_downloader_enabled";
    public static final String KEY_EXTERNAL_DOWNLOADER_PKG = "external_downloader_package";
    public static final String KEY_EXTERNAL_DOWNLOADER_IMAGES = "external_downloader_images_enabled";
    public static final String KEY_EXTERNAL_DOWNLOADER_MIN_SIZE_BYTES = "external_downloader_min_size_bytes";
    public static final long DEFAULT_EXTERNAL_DOWNLOADER_MIN_SIZE_BYTES = 1024L * 1024L;
    public static final long MAX_EXTERNAL_DOWNLOADER_MIN_SIZE_BYTES = 100L * 1024L * 1024L * 1024L;
    public static final String KEY_LOG_CLEAR_SINCE_MS = "log_clear_since_ms";
    public static final String KEY_CUSTOM_SEARCH_ENABLED = "custom_search_engine_enabled";
    public static final String KEY_CUSTOM_SEARCH_ACTIVE_ID = "custom_search_engine_active_id";
    public static final String KEY_AUTO_CLOSE_1DAY = "auto_close_tabs_1day_enabled";
    public static final String KEY_GOOGLE_TRANSLATE = "google_translate_backend_enabled";
    public static final String KEY_TRANS_TARGET_LANG = "google_translate_target_lang";
    public static final String KEY_TRANS_ENGINE = "google_translate_engine";
    public static final String KEY_TRANS_API_KEY = "google_translate_api_key";
    public static final String KEY_TRANS_AUTO_TRANSLATE = "google_translate_auto_enabled";
    public static final String KEY_TRANS_NEVER_LANGS = "google_translate_never_langs";
    public static final String KEY_TRANS_ALWAYS_LANGS = "google_translate_always_langs";
    public static final String KEY_TRANS_NEVER_SITES = "google_translate_never_sites";
    public static final String KEY_TRANS_GUIDE_ACK = "trans_guide_ack_v137";
    public static final String KEY_CHANGELOG_VER = "last_seen_changelog_ver";
    public static final String KEY_SUPPORT_VIEWED = "support_viewed_v154";
    public static final String KEY_HIGHLIGHT_DAYS = "new_feature_highlight_days";

    public static final String WEBRTC_DEFAULT = "default";
    public static final String WEBRTC_PUBLIC_AND_PRIVATE = "default_public_and_private_interfaces";
    public static final String WEBRTC_PUBLIC_ONLY = "default_public_interface_only";
    public static final String WEBRTC_DISABLE_NON_PROXIED_UDP = "disable_non_proxied_udp";

    public static final String COMPACT_BTN_NEW_TAB = "new_tab";
    public static final String COMPACT_BTN_BOOKMARKS = "bookmarks";
    public static final String COMPACT_BTN_SHARE = "share";
    public static final String COMPACT_BTN_DOWNLOADS = "downloads";
    public static final String COMPACT_BTN_HISTORY = "history";
    public static final String COMPACT_BTN_HOME = "home";
    public static final String COMPACT_BTN_HIDE = "hide";

    public static final String FEATURE_WEBRTC = "feat_webrtc_020";
    public static final String FEATURE_AMOLED = "feat_amoled_020";
    public static final String FEATURE_BOTTOM_BLUR = "feat_bottom_blur_020";
    public static final String FEATURE_EXT_INSTALLER = "feat_ext_installer_030";
    public static final String FEATURE_EXT_PACK = "feat_ext_pack_030";
    public static final String FEATURE_FINGERPRINT = "feat_fingerprint_030";
    public static final String FEATURE_EXT_DOWNLOADER = "feat_ext_downloader_040";
    public static final String FEATURE_AUTO_CLOSE_1DAY = "feat_autoclose_1day_040";
    public static final String FEATURE_GOOGLE_TRANSLATE = "feat_google_translate_050";
    public static final String FEATURE_HIDE_ADBLOCKERS = "feat_hide_adblockers_050";
    public static final String FEATURE_FORCE_DARK = "feat_force_dark_080";
    public static final String FEATURE_ADDR_BAR_SHORTCUTS = "feat_addr_bar_shortcuts_144";
    public static final String FEATURE_AUTO_HIGH_CONTRAST = "feat_auto_hc_dark_144";
    public static final String FEATURE_FORCE_READER_MODE = "feat_force_reader_146";
    public static final String FEATURE_CLOSE_LAST_TAB_SP = "feat_close_last_tab_sp_146";
    public static final String FEATURE_PER_SITE_ZOOM = "feat_per_site_zoom_146";
    public static final String FEATURE_WEATHER_DYNAMIC_BG = "feat_weather_dyn_bg_146";
    public static final String FEATURE_MORE_MENU_BLUR = "feat_more_menu_blur_152";
    public static final String FEATURE_EXT_POPUP_BLUR = "feat_ext_popup_blur_152";
    public static final String FEATURE_ONLINE_WP_GALLERY = "feat_online_wp_gallery_160";
    public static final String FEATURE_DEBUG_LOGS = "feat_debug_logs_160";
    public static final String FEATURE_VA_EXPERIMENTAL_PIP = "feat_va_exp_pip_160";
    public static final String FEATURE_VA_PILL_TIMEOUT = "feat_va_pill_timeout_160";
    public static final String FEATURE_TABS_LONG_PRESS = "feat_tabs_long_press_161";
    public static final String FEATURE_VA_PIP_IGNORE_AUDIO_FOCUS = "feat_va_pip_ignore_audio_161";
    public static final String FEATURE_MATERIAL_YOU = "feat_material_you_163";
    public static final String FEATURE_ABOUT_SCREEN = "feat_about_screen_163";
    public static final String FEATURE_WHATS_NEW_MENU = "feat_whats_new_menu_163";
    public static final String FEATURE_SEARCH_ENGINE_CHC = "feat_search_engine_chc_163";
    public static final String FEATURE_SETTINGS_SEARCH = "feat_settings_search_163";
    public static final String FEATURE_HIGHLIGHT_LOGIC = "feat_highlight_logic_163";
    public static final String FEATURE_BOOKMARKS_V163 = "feat_bookmarks_163";
    public static final String FEATURE_BLUR_SLIDERS_163 = "feat_blur_sliders_163";
    public static final String FEATURE_START_PAGE_ICONS_163 = "feat_sp_icons_163";
    public static final String FEATURE_WEBAPK_OPT_163 = "feat_webapk_opt_163";
    public static final String FEATURE_UPDATE_DIALOG_163 = "feat_update_dialog_163";
    public static final String FEATURE_RESTART_DIALOG_163 = "feat_restart_dialog_163";
    public static final String FEATURE_EXT_DOWNLOADER_163 = "feat_ext_downloader_163";
    public static final String FEATURE_TILE_FILL_STYLE_164 = "feat_tile_fill_style_164";
    public static final String FEATURE_AMOLED_164 = "feat_amoled_164";
    public static final String FEATURE_TRANSLATE_164 = "feat_translate_164";
    public static final String FEATURE_ONLINE_WP_SOURCE_165 = "feat_online_wp_source_165";
    public static final String FEATURE_ONLINE_WP_INTERVAL_165 = "feat_online_wp_interval_165";
    public static final String FEATURE_ONLINE_WP_GALLERY_165 = "feat_online_wp_gallery_165";

    private static final String[] ALL_FEATURES = new String[] {
            FEATURE_WEBRTC,
            FEATURE_AMOLED,
            FEATURE_BOTTOM_BLUR,
            FEATURE_EXT_INSTALLER,
            FEATURE_EXT_PACK,
            FEATURE_FINGERPRINT,
            FEATURE_EXT_DOWNLOADER,
            FEATURE_AUTO_CLOSE_1DAY,
            FEATURE_GOOGLE_TRANSLATE,
            FEATURE_HIDE_ADBLOCKERS,
            FEATURE_ADDR_BAR_SHORTCUTS,
            FEATURE_AUTO_HIGH_CONTRAST,
            FEATURE_FORCE_READER_MODE,
            FEATURE_CLOSE_LAST_TAB_SP,
            FEATURE_PER_SITE_ZOOM,
            FEATURE_WEATHER_DYNAMIC_BG,
            FEATURE_MORE_MENU_BLUR,
            FEATURE_EXT_POPUP_BLUR,
            FEATURE_ONLINE_WP_GALLERY,
            FEATURE_DEBUG_LOGS,
            FEATURE_VA_EXPERIMENTAL_PIP,
            FEATURE_VA_PILL_TIMEOUT,
            FEATURE_TABS_LONG_PRESS,
            FEATURE_VA_PIP_IGNORE_AUDIO_FOCUS,
            FEATURE_MATERIAL_YOU,
            FEATURE_ABOUT_SCREEN,
            FEATURE_WHATS_NEW_MENU,
            FEATURE_SEARCH_ENGINE_CHC,
            FEATURE_SETTINGS_SEARCH,
            FEATURE_HIGHLIGHT_LOGIC,
            FEATURE_BOOKMARKS_V163,
            FEATURE_BLUR_SLIDERS_163,
            FEATURE_START_PAGE_ICONS_163,
            FEATURE_WEBAPK_OPT_163,
            FEATURE_UPDATE_DIALOG_163,
            FEATURE_RESTART_DIALOG_163,
            FEATURE_EXT_DOWNLOADER_163,
            FEATURE_TILE_FILL_STYLE_164,
            FEATURE_AMOLED_164,
            FEATURE_TRANSLATE_164,
            FEATURE_ONLINE_WP_SOURCE_165,
            FEATURE_ONLINE_WP_INTERVAL_165,
            FEATURE_ONLINE_WP_GALLERY_165
    };

    private static final String[] HUB_FEATURES = new String[] {
            FEATURE_EXT_PACK,
            FEATURE_EXT_INSTALLER,
            FEATURE_WEBRTC,
            FEATURE_FINGERPRINT,
            FEATURE_GOOGLE_TRANSLATE,
            FEATURE_EXT_DOWNLOADER,
            FEATURE_AMOLED,
            FEATURE_BOTTOM_BLUR,
            FEATURE_ADDR_BAR_SHORTCUTS,
            FEATURE_FORCE_READER_MODE,
            FEATURE_CLOSE_LAST_TAB_SP,
            FEATURE_PER_SITE_ZOOM,
            FEATURE_WEATHER_DYNAMIC_BG,
            FEATURE_MORE_MENU_BLUR,
            FEATURE_EXT_POPUP_BLUR,
            FEATURE_ONLINE_WP_GALLERY,
            FEATURE_DEBUG_LOGS,
            FEATURE_TABS_LONG_PRESS
    };

    private static volatile Context sAppContext;

    private SBrowserXPrefs() {}

    public static void init(Context context) {
        if (context != null) {
            sAppContext = context.getApplicationContext();
            SBrowserXLogManager.installCrashHandler(sAppContext);
            ensureFeatureTimestamps(sAppContext);
            // One-time silent migration for v1.4.1: switch AMOLED users back to standard Dark Mode
            // (AMOLED is now marked Experimental; users can still re-enable it manually anytime).
            try {
                SharedPreferences p = prefs(sAppContext);
                if (!p.getBoolean(KEY_AMOLED_V141_RESET_DONE, false)) {
                    p.edit()
                            .putBoolean(KEY_AMOLED_BLACK, false)
                            .putBoolean(KEY_AMOLED_V141_RESET_DONE, true)
                            .apply();
                }
            } catch (Throwable ignored) {}
        }
    }

    public static Context getAppContext() {
        return sAppContext;
    }

    public static SharedPreferences prefs(Context context) {
        Context ctx = context != null ? context.getApplicationContext() : sAppContext;
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static String getWebRtcPolicy(Context context) {
        return prefs(context).getString(KEY_WEBRTC_POLICY, WEBRTC_DISABLE_NON_PROXIED_UDP);
    }

    public static void setWebRtcPolicy(Context context, String policy) {
        prefs(context).edit().putString(KEY_WEBRTC_POLICY, policy).apply();
        markFeatureViewed(context, FEATURE_WEBRTC);
    }

    public static boolean isFingerprintProtectionEnabled(Context context) {
        return prefs(context).getBoolean(KEY_FINGERPRINT_PROTECTION, true);
    }

    public static void setFingerprintProtectionEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_FINGERPRINT_PROTECTION, enabled).apply();
        markFeatureViewed(context, FEATURE_FINGERPRINT);
    }

    public static boolean isHideSamsungAdBlockersEnabled(Context context) {
        return prefs(context).getBoolean(KEY_HIDE_SAMSUNG_ADBLOCKERS, false);
    }

    public static void setHideSamsungAdBlockersEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_HIDE_SAMSUNG_ADBLOCKERS, enabled).apply();
        markFeatureViewed(context, FEATURE_HIDE_ADBLOCKERS);
    }

    public static boolean isBottomBarBlurEnabled(Context context) {
        return prefs(context).getBoolean(KEY_BOTTOM_BAR_BLUR, true);
    }

    public static void setBottomBarBlurEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_BOTTOM_BAR_BLUR, enabled).apply();
        markFeatureViewed(context, FEATURE_BOTTOM_BLUR);
    }

    public static int getBottomBarTransparency(Context context) {
        int val = prefs(context).getInt(KEY_BOTTOM_BAR_TRANSPARENCY, 50);
        return Math.max(15, Math.min(85, val));
    }

    public static void setBottomBarTransparency(Context context, int percent) {
        int clamped = Math.max(15, Math.min(85, percent));
        prefs(context).edit().putInt(KEY_BOTTOM_BAR_TRANSPARENCY, clamped).apply();
        markFeatureViewed(context, FEATURE_BOTTOM_BLUR);
    }

    public static boolean isUrlBarBlurEnabled(Context context) {
        return prefs(context).getBoolean(KEY_URL_BAR_BLUR, true);
    }

    public static void setUrlBarBlurEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_URL_BAR_BLUR, enabled).apply();
        markFeatureViewed(context, FEATURE_BOTTOM_BLUR);
    }

    public static int getUrlBarTransparency(Context context) {
        int val = prefs(context).getInt(KEY_URL_BAR_TRANSPARENCY, 50);
        return Math.max(15, Math.min(85, val));
    }

    public static void setUrlBarTransparency(Context context, int percent) {
        int clamped = Math.max(15, Math.min(85, percent));
        prefs(context).edit().putInt(KEY_URL_BAR_TRANSPARENCY, clamped).apply();
        markFeatureViewed(context, FEATURE_BOTTOM_BLUR);
    }

    public static boolean isCompactBarBlurEnabled(Context context) {
        return prefs(context).getBoolean(KEY_COMPACT_BAR_BLUR, true);
    }

    public static void setCompactBarBlurEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_COMPACT_BAR_BLUR, enabled).apply();
        markFeatureViewed(context, FEATURE_BOTTOM_BLUR);
    }

    public static int getCompactBarTransparency(Context context) {
        int val = prefs(context).getInt(KEY_COMPACT_BAR_TRANSPARENCY, 50);
        return Math.max(15, Math.min(85, val));
    }

    public static void setCompactBarTransparency(Context context, int percent) {
        int clamped = Math.max(15, Math.min(85, percent));
        prefs(context).edit().putInt(KEY_COMPACT_BAR_TRANSPARENCY, clamped).apply();
        markFeatureViewed(context, FEATURE_BOTTOM_BLUR);
    }

    public static boolean isMoreMenuBlurEnabled(Context context) {
        return prefs(context).getBoolean(KEY_MORE_MENU_BLUR, true);
    }

    public static void setMoreMenuBlurEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_MORE_MENU_BLUR, enabled).apply();
        markFeatureViewed(context, FEATURE_MORE_MENU_BLUR);
    }

    public static int getMoreMenuTransparency(Context context) {
        int val = prefs(context).getInt(KEY_MORE_MENU_TRANSPARENCY, 50);
        return Math.max(15, Math.min(95, val));
    }

    public static void setMoreMenuTransparency(Context context, int percent) {
        int clamped = Math.max(15, Math.min(95, percent));
        prefs(context).edit().putInt(KEY_MORE_MENU_TRANSPARENCY, clamped).apply();
        markFeatureViewed(context, FEATURE_MORE_MENU_BLUR);
    }

    public static boolean isExtensionsPopupBlurEnabled(Context context) {
        return prefs(context).getBoolean(KEY_EXT_POPUP_BLUR, true);
    }

    public static void setExtensionsPopupBlurEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_EXT_POPUP_BLUR, enabled).apply();
        markFeatureViewed(context, FEATURE_EXT_POPUP_BLUR);
    }

    public static int getExtensionsPopupTransparency(Context context) {
        int val = prefs(context).getInt(KEY_EXT_POPUP_TRANSPARENCY, 50);
        return Math.max(15, Math.min(95, val));
    }

    public static void setExtensionsPopupTransparency(Context context, int percent) {
        int clamped = Math.max(15, Math.min(95, percent));
        prefs(context).edit().putInt(KEY_EXT_POPUP_TRANSPARENCY, clamped).apply();
        markFeatureViewed(context, FEATURE_EXT_POPUP_BLUR);
    }

    public static boolean isAmoledBlackEnabled(Context context) {
        return prefs(context).getBoolean(KEY_AMOLED_BLACK, false);
    }

    public static void setAmoledBlackEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_AMOLED_BLACK, enabled).apply();
        markFeatureViewed(context, FEATURE_AMOLED);
    }

    public static boolean isMaterialYouAccentEnabled(Context context) {
        return prefs(context).getBoolean(KEY_MATERIAL_YOU_ACCENT, false);
    }

    public static void setMaterialYouAccentEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_MATERIAL_YOU_ACCENT, enabled).apply();
    }

    public static boolean isForceAdaptiveDarkEnabled(Context context) {
        return prefs(context).getBoolean(KEY_FORCE_ADAPTIVE_DARK, false);
    }

    public static void setForceAdaptiveDarkEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_FORCE_ADAPTIVE_DARK, enabled).apply();
        markFeatureViewed(context, FEATURE_FORCE_DARK);
    }

    public static boolean isDarkBrightImagesEnabled(Context context) {
        return prefs(context).getBoolean(KEY_DARK_BRIGHT_IMAGES, true);
    }

    public static void setDarkBrightImagesEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_DARK_BRIGHT_IMAGES, enabled).apply();
        markFeatureViewed(context, FEATURE_FORCE_DARK);
    }

    public static String getCompactAiButton(Context context) {
        return prefs(context).getString(KEY_COMPACT_AI_BUTTON, COMPACT_BTN_NEW_TAB);
    }

    public static void setCompactAiButton(Context context, String value) {
        prefs(context).edit().putString(KEY_COMPACT_AI_BUTTON, value != null ? value : COMPACT_BTN_NEW_TAB).apply();
    }

    public static boolean isUnlimitedTabsEnabled(Context context) {
        return prefs(context).getBoolean(KEY_UNLIMITED_TABS, true);
    }

    public static void setUnlimitedTabsEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_UNLIMITED_TABS, enabled).apply();
    }

    public static boolean isTextReflowOnZoomEnabled(Context context) {
        return prefs(context).getBoolean(KEY_TEXT_REFLOW_ZOOM, false);
    }

    public static void setTextReflowOnZoomEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_TEXT_REFLOW_ZOOM, enabled).apply();
    }

    public static boolean isLocalAutoBackupEnabled(Context context) {
        return prefs(context).getBoolean(KEY_BACKUP_LOCAL_AUTO, false);
    }

    public static void setLocalAutoBackupEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_BACKUP_LOCAL_AUTO, enabled).apply();
    }

    public static String getLocalAutoBackupInterval(Context context) {
        return prefs(context).getString(KEY_BACKUP_LOCAL_INTERVAL, SBrowserXBackupManager.INTERVAL_WEEKLY);
    }

    public static void setLocalAutoBackupInterval(Context context, String interval) {
        prefs(context).edit().putString(KEY_BACKUP_LOCAL_INTERVAL, interval).apply();
    }

    public static String getLocalBackupTreeUri(Context context) {
        return prefs(context).getString(KEY_BACKUP_LOCAL_TREE, "");
    }

    public static void setLocalBackupTreeUri(Context context, String uri) {
        prefs(context).edit().putString(KEY_BACKUP_LOCAL_TREE, uri != null ? uri : "").apply();
    }

    public static long getLocalBackupLastTs(Context context) {
        return prefs(context).getLong(KEY_BACKUP_LOCAL_TS, 0L);
    }

    public static void setLocalBackupLastTs(Context context, long ts) {
        prefs(context).edit().putLong(KEY_BACKUP_LOCAL_TS, ts).apply();
    }

    public static boolean isDriveAutoBackupEnabled(Context context) {
        return prefs(context).getBoolean(KEY_BACKUP_DRIVE_AUTO, false);
    }

    public static void setDriveAutoBackupEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_BACKUP_DRIVE_AUTO, enabled).apply();
    }

    public static String getDriveAutoBackupInterval(Context context) {
        return prefs(context).getString(KEY_BACKUP_DRIVE_INTERVAL, SBrowserXBackupManager.INTERVAL_WEEKLY);
    }

    public static void setDriveAutoBackupInterval(Context context, String interval) {
        prefs(context).edit().putString(KEY_BACKUP_DRIVE_INTERVAL, interval).apply();
    }

    public static String getDriveBackupTreeUri(Context context) {
        return prefs(context).getString(KEY_BACKUP_DRIVE_TREE, "");
    }

    public static void setDriveBackupTreeUri(Context context, String uri) {
        prefs(context).edit().putString(KEY_BACKUP_DRIVE_TREE, uri != null ? uri : "").apply();
    }

    public static long getDriveBackupLastTs(Context context) {
        return prefs(context).getLong(KEY_BACKUP_DRIVE_TS, 0L);
    }

    public static void setDriveBackupLastTs(Context context, long ts) {
        prefs(context).edit().putLong(KEY_BACKUP_DRIVE_TS, ts).apply();
    }

    public static boolean isLocalAutoBackupBookmarksEnabled(Context context) {
        return prefs(context).getBoolean(KEY_BACKUP_LOCAL_INCLUDE_BOOKMARKS, true);
    }

    public static void setLocalAutoBackupBookmarksEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_BACKUP_LOCAL_INCLUDE_BOOKMARKS, enabled).apply();
    }

    public static boolean isDriveAutoBackupBookmarksEnabled(Context context) {
        return prefs(context).getBoolean(KEY_BACKUP_DRIVE_INCLUDE_BOOKMARKS, true);
    }

    public static void setDriveAutoBackupBookmarksEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_BACKUP_DRIVE_INCLUDE_BOOKMARKS, enabled).apply();
    }

    private static final String KEY_SP_DEFAULT_APPLIED = "start_page_default_applied_v1";

    public static boolean isStartPageEnabled(Context context) {
        return prefs(context).getBoolean(KEY_SP_ENABLED, true);
    }

    public static void setStartPageEnabled(Context context, boolean enabled) {
        prefs(context).edit()
                .putBoolean(KEY_SP_ENABLED, enabled)
                .putBoolean(KEY_SP_DEFAULT_APPLIED, true)
                .apply();
    }

    public static boolean isStartPageDefaultApplied(Context context) {
        return prefs(context).getBoolean(KEY_SP_DEFAULT_APPLIED, false);
    }

    public static void markStartPageDefaultApplied(Context context) {
        prefs(context).edit().putBoolean(KEY_SP_DEFAULT_APPLIED, true).apply();
    }

    public static String getStartPageWallpaperMode(Context context) {
        return prefs(context).getString(KEY_SP_WP_MODE, SBrowserXStartPageServer.WALLPAPER_AMOLED);
    }

    public static void setStartPageWallpaperMode(Context context, String mode) {
        prefs(context).edit().putString(KEY_SP_WP_MODE, mode != null ? mode : SBrowserXStartPageServer.WALLPAPER_AMOLED).apply();
    }

    public static int getStartPageWallpaperDim(Context context) {
        return prefs(context).getInt(KEY_SP_WP_DIM, 30);
    }

    public static void setStartPageWallpaperDim(Context context, int dim) {
        int clamped = Math.max(0, Math.min(80, dim));
        prefs(context).edit().putInt(KEY_SP_WP_DIM, clamped).apply();
    }

    public static boolean isStartPageDailyWallpaperEnabled(Context context) {
        return prefs(context).getBoolean(KEY_SP_WP_DAILY, true);
    }

    public static void setStartPageDailyWallpaperEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_SP_WP_DAILY, enabled).apply();
    }

    public static String getStartPageOnlineWallpaperDate(Context context) {
        return prefs(context).getString(KEY_SP_WP_DATE, "");
    }

    public static void setStartPageOnlineWallpaperDate(Context context, String date) {
        prefs(context).edit().putString(KEY_SP_WP_DATE, date != null ? date : "").apply();
    }

    public static int getStartPageOnlineWallpaperIndex(Context context) {
        return prefs(context).getInt(KEY_SP_WP_IDX, 0);
    }

    public static void setStartPageOnlineWallpaperIndex(Context context, int idx) {
        prefs(context).edit().putInt(KEY_SP_WP_IDX, idx).apply();
    }

    public static int getStartPageWallpaperVersion(Context context) {
        return prefs(context).getInt(KEY_SP_WP_VER, 1);
    }

    public static void bumpStartPageWallpaperVersion(Context context) {
        int next = getStartPageWallpaperVersion(context) + 1;
        prefs(context).edit().putInt(KEY_SP_WP_VER, next).apply();
    }

    public static String getStartPageOnlineWallpaperSource(Context context) {
        String def = SBrowserXStartPageServer.ONLINE_SRC_BING;
        String val = prefs(context).getString(KEY_SP_WP_ONLINE_SOURCE, def);
        return (val != null && !val.isEmpty()) ? val : def;
    }

    public static void setStartPageOnlineWallpaperSource(Context context, String source) {
        String s = (source != null && !source.isEmpty())
                ? source : SBrowserXStartPageServer.ONLINE_SRC_BING;
        prefs(context).edit().putString(KEY_SP_WP_ONLINE_SOURCE, s).apply();
    }

    public static String getStartPageWallpaperInterval(Context context) {
        String val = prefs(context).getString(KEY_SP_WP_INTERVAL, null);
        if (val != null && !val.isEmpty()) return val;
        // Migrate smoothly from legacy boolean daily toggle
        return isStartPageDailyWallpaperEnabled(context)
                ? SBrowserXStartPageServer.WP_INTERVAL_DAILY
                : SBrowserXStartPageServer.WP_INTERVAL_MANUAL;
    }

    public static void setStartPageWallpaperInterval(Context context, String interval) {
        String v = (interval != null && !interval.isEmpty())
                ? interval : SBrowserXStartPageServer.WP_INTERVAL_DAILY;
        boolean autoEnabled = !SBrowserXStartPageServer.WP_INTERVAL_MANUAL.equals(v);
        prefs(context).edit()
                .putString(KEY_SP_WP_INTERVAL, v)
                .putBoolean(KEY_SP_WP_DAILY, autoEnabled)
                .apply();
    }

    public static long getStartPageOnlineWallpaperLastTs(Context context) {
        return prefs(context).getLong(KEY_SP_WP_LAST_TS, 0L);
    }

    public static void setStartPageOnlineWallpaperLastTs(Context context, long ts) {
        prefs(context).edit().putLong(KEY_SP_WP_LAST_TS, ts).apply();
    }

    public static int getStartPageOnlineWallpaperMixCursor(Context context) {
        return prefs(context).getInt(KEY_SP_WP_MIX_CURSOR, 0);
    }

    public static void setStartPageOnlineWallpaperMixCursor(Context context, int cursor) {
        prefs(context).edit().putInt(KEY_SP_WP_MIX_CURSOR, Math.max(0, cursor)).apply();
    }

    public static boolean isStartPageWeatherEnabled(Context context) {
        return prefs(context).getBoolean(KEY_SP_WX_ENABLED, false);
    }

    public static void setStartPageWeatherEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_SP_WX_ENABLED, enabled).apply();
    }

    public static String getStartPageWeatherCity(Context context) {
        return prefs(context).getString(KEY_SP_WX_CITY, "");
    }

    public static void setStartPageWeatherCity(Context context, String city) {
        prefs(context).edit().putString(KEY_SP_WX_CITY, city != null ? city : "").apply();
    }

    public static String getStartPageWeatherUnit(Context context) {
        return prefs(context).getString(KEY_SP_WX_UNIT, "C");
    }

    public static void setStartPageWeatherUnit(Context context, String unit) {
        prefs(context).edit().putString(KEY_SP_WX_UNIT, "F".equalsIgnoreCase(unit) ? "F" : "C").apply();
    }

    public static String getStartPageShortcutsJson(Context context) {
        return prefs(context).getString(KEY_SP_SHORTCUTS, "[]");
    }

    public static void setStartPageShortcutsJson(Context context, String json) {
        prefs(context).edit().putString(KEY_SP_SHORTCUTS, json != null ? json : "[]").apply();
    }

    public static int[] getFolderRecentColors(Context context) {
        String raw = prefs(context).getString(KEY_SP_FOLDER_RECENT_COLORS, "");
        int[] out = new int[5];
        if (raw == null || raw.isEmpty()) return out;
        String[] parts = raw.split(",");
        int idx = 0;
        for (String p : parts) {
            if (idx >= 5) break;
            try {
                String t = p.trim();
                if (!t.isEmpty()) {
                    out[idx++] = android.graphics.Color.parseColor(t);
                }
            } catch (Throwable ignored) {}
        }
        return out;
    }

    public static void addFolderRecentColor(Context context, int argb) {
        if (argb == 0) return;
        String hex = String.format(java.util.Locale.US, "#%08X", argb);
        int[] existing = getFolderRecentColors(context);
        java.util.List<String> list = new java.util.ArrayList<>();
        list.add(hex);
        for (int c : existing) {
            if (c == 0) continue;
            String h = String.format(java.util.Locale.US, "#%08X", c);
            if (!list.contains(h) && list.size() < 5) {
                list.add(h);
            }
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(list.get(i));
        }
        prefs(context).edit().putString(KEY_SP_FOLDER_RECENT_COLORS, sb.toString()).apply();
    }

    public static int getStartPageGridColumns(Context context) {
        int cols = prefs(context).getInt(KEY_SP_GRID_COLS, 4);
        return cols == 5 ? 5 : 4;
    }

    public static void setStartPageGridColumns(Context context, int cols) {
        prefs(context).edit().putInt(KEY_SP_GRID_COLS, cols == 5 ? 5 : 4).apply();
    }

    public static boolean isStartPageTileFillEnabled(Context context) {
        return prefs(context).getBoolean(KEY_SP_TILE_FILL, false);
    }

    public static void setStartPageTileFillEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_SP_TILE_FILL, enabled).apply();
    }

    public static boolean isStartPageHideLabels(Context context) {
        return prefs(context).getBoolean(KEY_SP_HIDE_LABELS, false);
    }

    public static void setStartPageHideLabels(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_SP_HIDE_LABELS, enabled).apply();
    }

    public static String getStartPageFabPos(Context context) {
        String v = prefs(context).getString(KEY_SP_FAB_POS, "top_right");
        if ("bottom_right".equals(v) || "top_left".equals(v) || "bottom_left".equals(v)) return v;
        return "top_right";
    }

    public static void setStartPageFabPos(Context context, String pos) {
        prefs(context).edit().putString(KEY_SP_FAB_POS, pos != null ? pos : "top_right").apply();
    }

    public static String getStartPageStartupMode(Context context) {
        String v = prefs(context).getString(KEY_SP_STARTUP_MODE, "last_tab");
        return "clean_start_page".equals(v) ? "clean_start_page" : "last_tab";
    }

    public static void setStartPageStartupMode(Context context, String mode) {
        prefs(context).edit().putString(KEY_SP_STARTUP_MODE, mode != null ? mode : "last_tab").apply();
    }

    public static int getStartPageTileSize(Context context) {
        int v = prefs(context).getInt(KEY_SP_TILE_SIZE, 56);
        return Math.max(48, Math.min(72, v));
    }

    public static void setStartPageTileSize(Context context, int dpSize) {
        prefs(context).edit().putInt(KEY_SP_TILE_SIZE, Math.max(48, Math.min(72, dpSize))).apply();
    }

    public static int getStartPageTopOffset(Context context) {
        int v = prefs(context).getInt(KEY_SP_TOP_OFFSET, 54);
        return Math.max(0, Math.min(240, v));
    }

    public static void setStartPageTopOffset(Context context, int dpOffset) {
        prefs(context).edit().putInt(KEY_SP_TOP_OFFSET, Math.max(0, Math.min(240, dpOffset))).apply();
    }

    public static boolean isStartPageWeatherCompact(Context context) {
        return prefs(context).getBoolean(KEY_SP_WEATHER_COMPACT, false);
    }

    public static void setStartPageWeatherCompact(Context context, boolean compact) {
        prefs(context).edit().putBoolean(KEY_SP_WEATHER_COMPACT, compact).apply();
    }

    public static String getStartPageWeatherStyle(Context context) {
        String s = prefs(context).getString(KEY_SP_WEATHER_STYLE, null);
        if ("compact".equals(s) || "hero".equals(s) || "standard".equals(s)) return s;
        return isStartPageWeatherCompact(context) ? "compact" : "standard";
    }

    public static void setStartPageWeatherStyle(Context context, String style) {
        String norm = ("compact".equals(style) || "hero".equals(style)) ? style : "standard";
        prefs(context).edit()
                .putString(KEY_SP_WEATHER_STYLE, norm)
                .putBoolean(KEY_SP_WEATHER_COMPACT, "compact".equals(norm))
                .apply();
    }

    public static String getStartPageWeatherForecast(Context context) {
        String f = prefs(context).getString(KEY_SP_WEATHER_FORECAST, "both");
        if ("hourly".equals(f) || "daily".equals(f) || "off".equals(f)) return f;
        return "both";
    }

    public static void setStartPageWeatherForecast(Context context, String forecast) {
        String norm = ("hourly".equals(forecast) || "daily".equals(forecast) || "off".equals(forecast))
                ? forecast : "both";
        prefs(context).edit().putString(KEY_SP_WEATHER_FORECAST, norm).apply();
    }

    public static boolean isStartPageWeatherDynamicBg(Context context) {
        return prefs(context).getBoolean(KEY_SP_WEATHER_DYNAMIC_BG, false);
    }

    public static void setStartPageWeatherDynamicBg(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_SP_WEATHER_DYNAMIC_BG, enabled).apply();
        markFeatureViewed(context, FEATURE_WEATHER_DYNAMIC_BG);
    }

    public static boolean isForceReaderModeEnabled(Context context) {
        return prefs(context).getBoolean(KEY_FORCE_READER_MODE, false);
    }

    public static void setForceReaderModeEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_FORCE_READER_MODE, enabled).apply();
        markFeatureViewed(context, FEATURE_FORCE_READER_MODE);
    }

    public static boolean isCloseLastTabStartPageEnabled(Context context) {
        return prefs(context).getBoolean(KEY_CLOSE_LAST_TAB_SP, false);
    }

    public static void setCloseLastTabStartPageEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_CLOSE_LAST_TAB_SP, enabled).apply();
        markFeatureViewed(context, FEATURE_CLOSE_LAST_TAB_SP);
    }

    public static int getStartPageGlassOpacity(Context context) {
        int v = prefs(context).getInt(KEY_SP_GLASS_OPACITY, 54);
        return Math.max(0, Math.min(90, v));
    }

    public static void setStartPageGlassOpacity(Context context, int pct) {
        prefs(context).edit().putInt(KEY_SP_GLASS_OPACITY, Math.max(0, Math.min(90, pct))).apply();
    }

    public static boolean isStartPageHideFabs(Context context) {
        return prefs(context).getBoolean(KEY_SP_HIDE_FABS, false);
    }

    public static void setStartPageHideFabs(Context context, boolean hide) {
        prefs(context).edit().putBoolean(KEY_SP_HIDE_FABS, hide).apply();
    }

    public static boolean isExternalDownloaderEnabled(Context context) {
        return prefs(context).getBoolean(KEY_EXTERNAL_DOWNLOADER, false);
    }

    public static void setExternalDownloaderEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_EXTERNAL_DOWNLOADER, enabled).apply();
        markFeatureViewed(context, FEATURE_EXT_DOWNLOADER);
    }

    public static String getExternalDownloaderPackage(Context context) {
        return prefs(context).getString(KEY_EXTERNAL_DOWNLOADER_PKG, "");
    }

    public static void setExternalDownloaderPackage(Context context, String pkg) {
        prefs(context).edit().putString(KEY_EXTERNAL_DOWNLOADER_PKG, pkg != null ? pkg : "").apply();
        markFeatureViewed(context, FEATURE_EXT_DOWNLOADER);
    }

    public static boolean isExternalDownloaderImagesEnabled(Context context) {
        return prefs(context).getBoolean(KEY_EXTERNAL_DOWNLOADER_IMAGES, false);
    }

    public static void setExternalDownloaderImagesEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_EXTERNAL_DOWNLOADER_IMAGES, enabled).apply();
        markFeatureViewed(context, FEATURE_EXT_DOWNLOADER);
    }

    public static long getExternalDownloaderMinSizeBytes(Context context) {
        SharedPreferences p = prefs(context);
        if (p.contains(KEY_EXTERNAL_DOWNLOADER_MIN_SIZE_BYTES)) {
            long val = p.getLong(KEY_EXTERNAL_DOWNLOADER_MIN_SIZE_BYTES, DEFAULT_EXTERNAL_DOWNLOADER_MIN_SIZE_BYTES);
            return Math.max(0L, Math.min(val, MAX_EXTERNAL_DOWNLOADER_MIN_SIZE_BYTES));
        }
        // Backward-compatible migration from legacy "Also forward images" toggle
        if (p.getBoolean(KEY_EXTERNAL_DOWNLOADER_IMAGES, false)) {
            return 0L;
        }
        return DEFAULT_EXTERNAL_DOWNLOADER_MIN_SIZE_BYTES;
    }

    public static void setExternalDownloaderMinSizeBytes(Context context, long bytes) {
        long safe = Math.max(0L, Math.min(bytes, MAX_EXTERNAL_DOWNLOADER_MIN_SIZE_BYTES));
        prefs(context).edit()
                .putLong(KEY_EXTERNAL_DOWNLOADER_MIN_SIZE_BYTES, safe)
                .putBoolean(KEY_EXTERNAL_DOWNLOADER_IMAGES, safe == 0L)
                .apply();
        markFeatureViewed(context, FEATURE_EXT_DOWNLOADER);
    }

    public static boolean shouldHandOffToExternalDownloader(Context context, long fileSizeBytes, boolean isImage) {
        if (!isExternalDownloaderEnabled(context)) return false;
        long minBytes = getExternalDownloaderMinSizeBytes(context);
        if (minBytes <= 0L) return true;
        if (fileSizeBytes > 0L) return fileSizeBytes >= minBytes;
        // Unknown size (missing Content-Length): keep images in browser, hand off other files to manager
        return !isImage;
    }

    public static String formatFileSizeThreshold(long bytes, String lang) {
        boolean ru = "ru".equalsIgnoreCase(lang);
        boolean uk = "uk".equalsIgnoreCase(lang);
        if (bytes <= 0L) {
            return ru ? "Все файлы (0 Б)" : (uk ? "Усі файли (0 Б)" : "All files (0 B)");
        }
        long gb = 1024L * 1024L * 1024L;
        long mb = 1024L * 1024L;
        long kb = 1024L;
        if (bytes >= gb && bytes % gb == 0L) {
            return (bytes / gb) + (ru || uk ? " ГБ" : " GB");
        }
        if (bytes >= gb) {
            return String.format(java.util.Locale.US, "%.1f %s", bytes / (double) gb, ru || uk ? "ГБ" : "GB");
        }
        if (bytes >= mb && bytes % mb == 0L) {
            return (bytes / mb) + (ru || uk ? " МБ" : " MB");
        }
        if (bytes >= mb) {
            return String.format(java.util.Locale.US, "%.1f %s", bytes / (double) mb, ru || uk ? "МБ" : "MB");
        }
        if (bytes >= kb && bytes % kb == 0L) {
            return (bytes / kb) + (ru || uk ? " КБ" : " KB");
        }
        if (bytes >= kb) {
            return String.format(java.util.Locale.US, "%.1f %s", bytes / (double) kb, ru || uk ? "КБ" : "KB");
        }
        return bytes + (ru || uk ? " Б" : " B");
    }

    public static long getLogClearSinceMs(Context context) {
        return prefs(context).getLong(KEY_LOG_CLEAR_SINCE_MS, 0L);
    }

    public static void setLogClearSinceMs(Context context, long tsMs) {
        prefs(context).edit().putLong(KEY_LOG_CLEAR_SINCE_MS, Math.max(0L, tsMs)).apply();
    }

    public static boolean isCustomSearchEngineEnabled(Context context) {
        return prefs(context).getBoolean(KEY_CUSTOM_SEARCH_ENABLED, false);
    }

    public static void setCustomSearchEngineEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_CUSTOM_SEARCH_ENABLED, enabled).apply();
    }

    public static String getActiveCustomSearchEngineId(Context context) {
        return prefs(context).getString(KEY_CUSTOM_SEARCH_ACTIVE_ID, "");
    }

    public static void setActiveCustomSearchEngineId(Context context, String id) {
        prefs(context).edit().putString(KEY_CUSTOM_SEARCH_ACTIVE_ID, id != null ? id : "").apply();
    }

    public static boolean isAutoClose1DayEnabled(Context context) {
        return prefs(context).getBoolean(KEY_AUTO_CLOSE_1DAY, false);
    }

    public static void setAutoClose1DayEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_AUTO_CLOSE_1DAY, enabled).apply();
        markFeatureViewed(context, FEATURE_AUTO_CLOSE_1DAY);
    }

    public static boolean isGoogleTranslateEnabled(Context context) {
        return prefs(context).getBoolean(KEY_GOOGLE_TRANSLATE, true);
    }

    public static void setGoogleTranslateEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_GOOGLE_TRANSLATE, enabled).apply();
        markFeatureViewed(context, FEATURE_GOOGLE_TRANSLATE);
    }

    public static String getTranslateTargetLang(Context context) {
        String saved = prefs(context).getString(KEY_TRANS_TARGET_LANG, "");
        if (saved != null && !saved.isEmpty()) return saved;
        String sys = SBrowserXStrings.getAppLang();
        return (sys != null && !sys.isEmpty()) ? sys.toLowerCase(Locale.US) : "en";
    }

    public static void setTranslateTargetLang(Context context, String langCode) {
        prefs(context).edit().putString(KEY_TRANS_TARGET_LANG, langCode).apply();
        markFeatureViewed(context, FEATURE_GOOGLE_TRANSLATE);
    }

    public static String getTranslateEngine(Context context) {
        return prefs(context).getString(KEY_TRANS_ENGINE, "bing");
    }

    public static void setTranslateEngine(Context context, String engine) {
        prefs(context).edit().putString(KEY_TRANS_ENGINE, engine != null ? engine : "bing").apply();
        markFeatureViewed(context, FEATURE_GOOGLE_TRANSLATE);
    }

    public static String getTranslateApiKey(Context context) {
        return prefs(context).getString(KEY_TRANS_API_KEY, "");
    }

    public static void setTranslateApiKey(Context context, String apiKey) {
        prefs(context).edit().putString(KEY_TRANS_API_KEY, apiKey != null ? apiKey.trim() : "").apply();
        markFeatureViewed(context, FEATURE_GOOGLE_TRANSLATE);
    }

    public static boolean isTranslateAutoEnabled(Context context) {
        return prefs(context).getBoolean(KEY_TRANS_AUTO_TRANSLATE, false);
    }

    public static void setTranslateAutoEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_TRANS_AUTO_TRANSLATE, enabled).apply();
        markFeatureViewed(context, FEATURE_GOOGLE_TRANSLATE);
    }

    public static Set<String> getTranslateNeverLangs(Context context) {
        SharedPreferences sp = prefs(context);
        if (!sp.contains(KEY_TRANS_NEVER_LANGS)) {
            Set<String> def = new HashSet<>();
            String sys = SBrowserXStrings.getAppLang();
            if (sys != null && !sys.isEmpty()) def.add(sys.toLowerCase(Locale.US));
            return def;
        }
        Set<String> stored = sp.getStringSet(KEY_TRANS_NEVER_LANGS, Collections.emptySet());
        return stored != null ? new HashSet<>(stored) : new HashSet<>();
    }

    public static void setTranslateNeverLangs(Context context, Set<String> langs) {
        prefs(context).edit().putStringSet(KEY_TRANS_NEVER_LANGS, new HashSet<>(langs)).apply();
        markFeatureViewed(context, FEATURE_GOOGLE_TRANSLATE);
    }

    public static Set<String> getTranslateAlwaysLangs(Context context) {
        Set<String> stored = prefs(context).getStringSet(KEY_TRANS_ALWAYS_LANGS, Collections.emptySet());
        return stored != null ? new HashSet<>(stored) : new HashSet<>();
    }

    public static void setTranslateAlwaysLangs(Context context, Set<String> langs) {
        prefs(context).edit().putStringSet(KEY_TRANS_ALWAYS_LANGS, new HashSet<>(langs)).apply();
        markFeatureViewed(context, FEATURE_GOOGLE_TRANSLATE);
    }

    public static Set<String> getTranslateNeverSites(Context context) {
        Set<String> stored = prefs(context).getStringSet(KEY_TRANS_NEVER_SITES, Collections.emptySet());
        return stored != null ? new HashSet<>(stored) : new HashSet<>();
    }

    public static void setTranslateNeverSites(Context context, Set<String> sites) {
        prefs(context).edit().putStringSet(KEY_TRANS_NEVER_SITES, new HashSet<>(sites)).apply();
    }

    public static boolean isTranslateGuideAcked(Context context) {
        return prefs(context).getBoolean(KEY_TRANS_GUIDE_ACK, false);
    }

    public static void setTranslateGuideAcked(Context context, boolean acked) {
        prefs(context).edit().putBoolean(KEY_TRANS_GUIDE_ACK, acked).apply();
    }

    public static String getLastSeenChangelogVersion(Context context) {
        return prefs(context).getString(KEY_CHANGELOG_VER, "");
    }

    public static void setLastSeenChangelogVersion(Context context, String version) {
        prefs(context).edit().putString(KEY_CHANGELOG_VER, version != null ? version : "").apply();
    }

    public static boolean isSupportBadgeVisible(Context context) {
        return !prefs(context).getBoolean(KEY_SUPPORT_VIEWED, false);
    }

    public static void markSupportViewed(Context context) {
        prefs(context).edit().putBoolean(KEY_SUPPORT_VIEWED, true).apply();
    }

    public static void resetTranslateSettings(Context context) {
        prefs(context).edit()
                .remove(KEY_TRANS_TARGET_LANG)
                .remove(KEY_TRANS_AUTO_TRANSLATE)
                .remove(KEY_TRANS_NEVER_LANGS)
                .remove(KEY_TRANS_ALWAYS_LANGS)
                .remove(KEY_TRANS_NEVER_SITES)
                .putBoolean(KEY_GOOGLE_TRANSLATE, true)
                .apply();
    }

    public static int getHighlightDays(Context context) {
        return prefs(context).getInt(KEY_HIGHLIGHT_DAYS, 7);
    }

    public static void setHighlightDays(Context context, int days) {
        int clamped = Math.max(0, Math.min(10, days));
        prefs(context).edit().putInt(KEY_HIGHLIGHT_DAYS, clamped).apply();
    }

    private static void ensureFeatureTimestamps(Context context) {
        SharedPreferences sp = prefs(context);
        long now = System.currentTimeMillis();
        SharedPreferences.Editor editor = null;
        for (String feat : ALL_FEATURES) {
            String key = "first_seen_" + feat;
            if (!sp.contains(key)) {
                if (editor == null) editor = sp.edit();
                editor.putLong(key, now);
            }
        }
        if (editor != null) editor.apply();
    }

    public static boolean isAnyFeatureNew(Context context) {
        if (getHighlightDays(context) <= 0) return false;
        for (String feat : ALL_FEATURES) {
            if (isFeatureNew(context, feat)) return true;
        }
        return false;
    }

    public static boolean isAnyHubFeatureNew(Context context) {
        if (getHighlightDays(context) <= 0) return false;
        for (String feat : HUB_FEATURES) {
            if (isFeatureNew(context, feat)) return true;
        }
        return isFeatureNew(context, FEATURE_HIGHLIGHT_LOGIC)
                || isFeatureNew(context, FEATURE_SETTINGS_SEARCH)
                || isFeatureNew(context, FEATURE_RESTART_DIALOG_163)
                || isFeatureNew(context, FEATURE_UPDATE_DIALOG_163)
                || isFeatureNew(context, FEATURE_WEBAPK_OPT_163)
                || isFeatureNew(context, FEATURE_MATERIAL_YOU)
                || isFeatureNew(context, FEATURE_TILE_FILL_STYLE_164)
                || isFeatureNew(context, FEATURE_AMOLED_164)
                || isFeatureNew(context, FEATURE_TRANSLATE_164);
    }

    public static boolean isFeatureNew(Context context, String featureId) {
        int days = getHighlightDays(context);
        if (days <= 0) return false;
        ensureFeatureTimestamps(context);
        SharedPreferences sp = prefs(context);
        if (sp.getBoolean("viewed_" + featureId, false)) return false;
        long firstSeen = sp.getLong("first_seen_" + featureId, System.currentTimeMillis());
        long windowMs = days * 24L * 60L * 60L * 1000L;
        return (System.currentTimeMillis() - firstSeen) < windowMs;
    }

    public static void markFeatureViewed(Context context, String featureId) {
        // Intentionally disabled in v1.6.3: turquoise dots persist for highlight_days
        // or until the user explicitly taps "Mark all as viewed".
    }

    public static boolean isHomeLongPressCloseBgEnabled(Context context) {
        return prefs(context).getBoolean(KEY_HOME_LONG_PRESS_CLOSE_BG, false);
    }

    public static void setHomeLongPressCloseBgEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_HOME_LONG_PRESS_CLOSE_BG, enabled).apply();
    }

    public static boolean isTabsLongPressCloseBgEnabled(Context context) {
        return prefs(context).getBoolean(KEY_TABS_LONG_PRESS_CLOSE_BG, false);
    }

    public static void setTabsLongPressCloseBgEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_TABS_LONG_PRESS_CLOSE_BG, enabled).apply();
        markFeatureViewed(context, FEATURE_TABS_LONG_PRESS);
    }


    public static boolean isAutoHighContrastInDarkEnabled(Context context) {
        return context != null && prefs(context).getBoolean(KEY_AUTO_HIGH_CONTRAST_DARK, false);
    }

    public static void setAutoHighContrastInDarkEnabled(Context context, boolean enabled) {
        if (context == null) return;
        prefs(context).edit().putBoolean(KEY_AUTO_HIGH_CONTRAST_DARK, enabled).apply();
        markFeatureViewed(context, FEATURE_AUTO_HIGH_CONTRAST);
    }

    public static boolean isStartPageAddressBarShortcutsEnabled(Context context) {
        return context != null && prefs(context).getBoolean(KEY_START_PAGE_ADDRESS_BAR_SHORTCUTS, false);
    }

    public static void setStartPageAddressBarShortcutsEnabled(Context context, boolean enabled) {
        if (context == null) return;
        prefs(context).edit().putBoolean(KEY_START_PAGE_ADDRESS_BAR_SHORTCUTS, enabled).apply();
        markFeatureViewed(context, FEATURE_ADDR_BAR_SHORTCUTS);
    }

    public static void markAllViewed(Context context) {
        SharedPreferences.Editor editor = prefs(context).edit();
        for (String feat : ALL_FEATURES) {
            editor.putBoolean("viewed_" + feat, true);
        }
        editor.apply();
    }

    public static String getCustomSearchEnginesJson(Context context) {
        return prefs(context).getString(KEY_CUSTOM_SEARCH_ENGINES, "[]");
    }

    public static void setCustomSearchEnginesJson(Context context, String json) {
        prefs(context).edit().putString(KEY_CUSTOM_SEARCH_ENGINES, json != null ? json : "[]").apply();
    }

    private static String sCachedPerSiteZoomRaw = null;
    private static Map<String, Double> sCachedPerSiteZoomMap = new HashMap<>();

    public static boolean isPerSiteZoomEnabled(Context context) {
        return context != null && prefs(context).getBoolean(KEY_PER_SITE_ZOOM_ENABLED, false);
    }

    public static void setPerSiteZoomEnabled(Context context, boolean enabled) {
        if (context == null) return;
        prefs(context).edit().putBoolean(KEY_PER_SITE_ZOOM_ENABLED, enabled).apply();
        markFeatureViewed(context, FEATURE_PER_SITE_ZOOM);
    }

    private static synchronized Map<String, Double> getPerSiteZoomMapInternal(Context context) {
        if (context == null) return Collections.emptyMap();
        String raw = prefs(context).getString(KEY_PER_SITE_ZOOM_MAP, "{}");
        if (raw == null || raw.isEmpty()) raw = "{}";
        if (raw.equals(sCachedPerSiteZoomRaw)) {
            return sCachedPerSiteZoomMap;
        }
        Map<String, Double> parsed = new HashMap<>();
        try {
            JSONObject obj = new JSONObject(raw);
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if (k == null || k.isEmpty()) continue;
                double v = obj.optDouble(k, -1.0);
                if (v >= 0.25 && v <= 5.0) {
                    parsed.put(k, v);
                }
            }
        } catch (Throwable ignored) {
        }
        sCachedPerSiteZoomRaw = raw;
        sCachedPerSiteZoomMap = parsed;
        return sCachedPerSiteZoomMap;
    }

    public static double getPerSiteZoom(Context context, String domain) {
        if (context == null || domain == null || domain.isEmpty()) return -1.0;
        Double val = getPerSiteZoomMapInternal(context).get(domain);
        return val != null ? val : -1.0;
    }

    public static synchronized void setPerSiteZoom(Context context, String domain, double zoom) {
        if (context == null || domain == null || domain.isEmpty()) return;
        if (zoom < 0.25 || zoom > 5.0) return;
        Map<String, Double> current = new HashMap<>(getPerSiteZoomMapInternal(context));
        Double prev = current.get(domain);
        if (prev != null && Math.abs(prev - zoom) < 0.001) return;
        current.put(domain, zoom);
        try {
            JSONObject obj = new JSONObject();
            for (Map.Entry<String, Double> e : current.entrySet()) {
                obj.put(e.getKey(), e.getValue());
            }
            String json = obj.toString();
            sCachedPerSiteZoomRaw = json;
            sCachedPerSiteZoomMap = current;
            prefs(context).edit().putString(KEY_PER_SITE_ZOOM_MAP, json).apply();
        } catch (Throwable ignored) {
        }
    }

    public static synchronized int getPerSiteZoomCount(Context context) {
        return getPerSiteZoomMapInternal(context).size();
    }

    public static final String KEY_VA_SHOW_MUTED = "sbrowserx_va_show_muted";
    public static final String KEY_VA_LONG_PRESS_SPEED = "sbrowserx_va_long_press_speed";
    public static final String KEY_VA_LONG_PRESS_RATE = "sbrowserx_va_long_press_rate";
    public static final String KEY_VA_DOUBLE_TAP_SEC = "sbrowserx_va_double_tap_sec";
    public static final String KEY_VA_PILL_TIMEOUT_SEC = "sbrowserx_va_pill_timeout_sec";
    public static final String KEY_DEBUG_LOGGING_ENABLED = "sbrowserx_debug_logging_enabled";
    public static final String KEY_PENDING_CRASH_DIALOG = "sbrowserx_pending_crash_dialog";
    public static final String KEY_VA_REMEMBER_BRIGHTNESS = "sbrowserx_va_remember_brightness";
    public static final String KEY_VA_EXPERIMENTAL_PIP = "sbrowserx_va_experimental_pip";
    public static final String KEY_VA_PIP_IGNORE_AUDIO_FOCUS = "sbrowserx_va_pip_ignore_audio_focus";
    public static final String KEY_UPDATE_CHECK_LAST_MS = "sbrowserx_update_check_last_ms";
    public static final String KEY_UPDATE_DISMISSED_TAG = "sbrowserx_update_dismissed_tag";
    public static final String KEY_VA_SAVED_BRIGHTNESS = "sbrowserx_va_saved_brightness";

    public static boolean isVaShowMutedEnabled(Context context) {
        return context == null || prefs(context).getBoolean(KEY_VA_SHOW_MUTED, true);
    }

    public static void setVaShowMutedEnabled(Context context, boolean enabled) {
        if (context == null) return;
        prefs(context).edit().putBoolean(KEY_VA_SHOW_MUTED, enabled).apply();
    }

    public static boolean isVaLongPressSpeedEnabled(Context context) {
        return context == null || prefs(context).getBoolean(KEY_VA_LONG_PRESS_SPEED, true);
    }

    public static void setVaLongPressSpeedEnabled(Context context, boolean enabled) {
        if (context == null) return;
        prefs(context).edit().putBoolean(KEY_VA_LONG_PRESS_SPEED, enabled).apply();
    }

    public static double getVaLongPressSpeedRate(Context context) {
        if (context == null) return 2.0;
        float v = prefs(context).getFloat(KEY_VA_LONG_PRESS_RATE, 2.0f);
        return (v >= 1.5f && v <= 4.0f) ? (double) v : 2.0;
    }

    public static void setVaLongPressSpeedRate(Context context, double rate) {
        if (context == null) return;
        prefs(context).edit().putFloat(KEY_VA_LONG_PRESS_RATE, (float) rate).apply();
    }

    public static int getVaDoubleTapSeekSec(Context context) {
        if (context == null) return 10;
        int v = prefs(context).getInt(KEY_VA_DOUBLE_TAP_SEC, 10);
        return (v == 5 || v == 10 || v == 15 || v == 30) ? v : 10;
    }

    public static void setVaDoubleTapSeekSec(Context context, int sec) {
        if (context == null) return;
        prefs(context).edit().putInt(KEY_VA_DOUBLE_TAP_SEC, sec).apply();
    }

    public static int getVaPillTimeoutSec(Context context) {
        if (context == null) return 3;
        int v = prefs(context).getInt(KEY_VA_PILL_TIMEOUT_SEC, 3);
        return (v == 1 || v == 3 || v == 5 || v == 8 || v == 10 || v == 0) ? v : 3;
    }

    public static void setVaPillTimeoutSec(Context context, int sec) {
        if (context == null) return;
        prefs(context).edit().putInt(KEY_VA_PILL_TIMEOUT_SEC, sec).apply();
        markFeatureViewed(context, FEATURE_VA_PILL_TIMEOUT);
    }

    public static boolean isDebugLoggingEnabled(Context context) {
        return context != null && prefs(context).getBoolean(KEY_DEBUG_LOGGING_ENABLED, false);
    }

    public static void setDebugLoggingEnabled(Context context, boolean enabled) {
        if (context == null) return;
        prefs(context).edit().putBoolean(KEY_DEBUG_LOGGING_ENABLED, enabled).apply();
        markFeatureViewed(context, FEATURE_DEBUG_LOGS);
    }

    public static boolean hasPendingCrashDialog(Context context) {
        return context != null && prefs(context).getBoolean(KEY_PENDING_CRASH_DIALOG, false);
    }

    public static void setPendingCrashDialog(Context context, boolean pending) {
        if (context == null) return;
        prefs(context).edit().putBoolean(KEY_PENDING_CRASH_DIALOG, pending).commit();
    }

    public static boolean isVaRememberBrightnessEnabled(Context context) {
        return context == null || prefs(context).getBoolean(KEY_VA_REMEMBER_BRIGHTNESS, true);
    }

    public static void setVaRememberBrightnessEnabled(Context context, boolean enabled) {
        if (context == null) return;
        prefs(context).edit().putBoolean(KEY_VA_REMEMBER_BRIGHTNESS, enabled).apply();
    }

    public static boolean isVaExperimentalPipEnabled(Context context) {
        return context != null && prefs(context).getBoolean(KEY_VA_EXPERIMENTAL_PIP, false);
    }

    public static void setVaExperimentalPipEnabled(Context context, boolean enabled) {
        if (context == null) return;
        prefs(context).edit().putBoolean(KEY_VA_EXPERIMENTAL_PIP, enabled).apply();
        markFeatureViewed(context, FEATURE_VA_EXPERIMENTAL_PIP);
    }

    public static boolean isVaPipIgnoreAudioFocusEnabled(Context context) {
        return context != null && prefs(context).getBoolean(KEY_VA_PIP_IGNORE_AUDIO_FOCUS, false);
    }

    public static void setVaPipIgnoreAudioFocusEnabled(Context context, boolean enabled) {
        if (context == null) return;
        prefs(context).edit().putBoolean(KEY_VA_PIP_IGNORE_AUDIO_FOCUS, enabled).apply();
        markFeatureViewed(context, FEATURE_VA_PIP_IGNORE_AUDIO_FOCUS);
    }

    public static long getUpdateCheckLastMs(Context context) {
        if (context == null) return 0L;
        return prefs(context).getLong(KEY_UPDATE_CHECK_LAST_MS, 0L);
    }

    public static void setUpdateCheckLastMs(Context context, long ms) {
        if (context == null) return;
        prefs(context).edit().putLong(KEY_UPDATE_CHECK_LAST_MS, ms).apply();
    }

    public static String getUpdateDismissedTag(Context context) {
        if (context == null) return "";
        return prefs(context).getString(KEY_UPDATE_DISMISSED_TAG, "");
    }

    public static void setUpdateDismissedTag(Context context, String tag) {
        if (context == null) return;
        prefs(context).edit().putString(KEY_UPDATE_DISMISSED_TAG, tag != null ? tag : "").apply();
    }

    public static int getVaSavedBrightness(Context context) {
        if (context == null) return -1;
        return prefs(context).getInt(KEY_VA_SAVED_BRIGHTNESS, -1);
    }

    public static void setVaSavedBrightness(Context context, int brightness) {
        if (context == null) return;
        prefs(context).edit().putInt(KEY_VA_SAVED_BRIGHTNESS, brightness).apply();
    }

    public static synchronized void clearPerSiteZooms(Context context) {
        if (context == null) return;
        sCachedPerSiteZoomRaw = "{}";
        sCachedPerSiteZoomMap = new HashMap<>();
        prefs(context).edit().putString(KEY_PER_SITE_ZOOM_MAP, "{}").apply();
    }
}
