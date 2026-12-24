package dev.vortexnode.sbrowserx.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import dev.vortexnode.sbrowserx.extension.settings.SBrowserXAboutActivity;
import dev.vortexnode.sbrowserx.extension.settings.SBrowserXBackupActivity;
import dev.vortexnode.sbrowserx.extension.settings.SBrowserXBrowsingAssistActivity;
import dev.vortexnode.sbrowserx.extension.settings.SBrowserXCompactButtonDialogActivity;
import dev.vortexnode.sbrowserx.extension.settings.SBrowserXExtensionsActivity;
import dev.vortexnode.sbrowserx.extension.settings.SBrowserXExternalDownloaderDialogActivity;
import dev.vortexnode.sbrowserx.extension.settings.SBrowserXSettingsActivity;
import dev.vortexnode.sbrowserx.extension.settings.SBrowserXStartPageSettingsActivity;
import dev.vortexnode.sbrowserx.extension.settings.SBrowserXTranslateSettingsActivity;
import dev.vortexnode.sbrowserx.extension.settings.SBrowserXTransparencyDialogActivity;
import dev.vortexnode.sbrowserx.extension.settings.SBrowserXWebRtcDialogActivity;

/**
 * Injects all SBrowserX settings into Samsung Internet's native settings search
 * (SettingSearchData) across all 20 supported locales + English keywords, and
 * provides an in-place One UI 8 search overlay for the SBrowserX Hub without
 * kicking the user back to root SettingsActivity.
 */
public final class SBrowserXSettingsSearch {
    private static final String TAG = "SBrowserXSearch";
    public static final String KEY_PREFIX = "sbx_srch_";
    public static final String EXTRA_SCROLL_TO_KEY = "sbx_scroll_to_key";
    private static final Set<String> HIDDEN_STOCK_KEYS = new HashSet<>(java.util.Arrays.asList(
            "pref_drawing_assist",
            "pref_shopping_assistant",
            "pref_shopping_assistant_main_switch",
            "pref_auto_check_coupons",
            "pref_read_aloud",
            "pref_read_aloud_install_voice_data",
            "pref_read_aloud_preference_desc",
            "pref_read_aloud_voice_category",
            "pref_awesome_intelligence_feature",
            "pref_awesome_intelligence_land_thumbnail_desc",
            "pref_awesome_intelligence_thumbnail",
            "pref_leave_internet",
            "pref_privacy_notice",
            "notice_board",
            "pref_permissions",
            "debug_settings",
            "pref_parental_control_notice",
            "sbrowserx_stock_privacy_cat",
            "pref_samsung_cloud",
            "samsung_cloud",
            "samsung_account"
    ));
    private static final String PREF_RECENT_SEARCHES = "sbx_hub_recent_searches";
    private static final String RECENT_SEP = "\n";
    private static final int MAX_RECENT = 8;
    private static final String PARENT_KEY = "sbrowserx_hub";

    private static volatile boolean sPendingOpenNativeSearch = false;
    private static volatile boolean sLifecycleRegistered = false;
    private static volatile String sPendingStandaloneClass = null;
    private static volatile String sPendingStandaloneTitle = null;
    private static volatile String sPendingStandaloneCategory = null;

    public static boolean consumePendingOpenNativeSearch() {
        if (sPendingOpenNativeSearch) {
            sPendingOpenNativeSearch = false;
            return true;
        }
        return false;
    }

    private static final String NATIVE_SETTINGS_ACTIVITY = "com.sec.android.app.sbrowser.settings.SettingsActivity";
    private static final String EXTRA_SHOW_FRAGMENT = "sbrowser.settings.show_fragment";
    private static final String EXTRA_SHOW_FRAGMENT_ARGS = "sbrowser.settings.show_fragment_args";
    private static final String FRAG_LAYOUT = "com.sec.android.app.sbrowser.settings.LayoutPreferenceFragment";
    private static final String FRAG_DISPLAY = "com.sec.android.app.sbrowser.settings.DisplayPreferenceFragment";
    private static final String FRAG_DARK_MODE = "com.sec.android.app.sbrowser.settings.manage_dark_mode.ManageDarkModePreferenceFragment";
    private static final String FRAG_PRIVACY = "com.sec.android.app.sbrowser.settings.security_panel.PrivacyPreferenceFragment";
    private static final String FRAG_USEFUL = "com.sec.android.app.sbrowser.settings.UsefulFeaturesPreferenceFragment";
    private static final String FRAG_AUTOCLOSE = "com.sec.android.app.sbrowser.settings.auto_close_unused_tabs.AutoCloseUnusedTabsPreferenceFragment";
    private static final String FRAG_SITES_CONTENT = "com.sec.android.app.sbrowser.settings.SitesContentPreferenceFragment";
    private static final String FRAG_SEARCH_ENGINE = "com.sec.android.app.sbrowser.settings.SearchEnginePreferenceFragment";
    private static final String FRAG_HOMEPAGE = "com.sec.android.app.sbrowser.settings.homepage.HomePagePreferenceFragment";
    private static final String ARG_SETTING_SEARCH_KEY = "setting_search_key";

    private static final class Entry {
        final String key;
        final String titleKey;
        final String engKeywords;
        final String categoryKey;
        final Class<?> targetActivity;
        final String targetFragmentClass;
        final String targetPrefKey;

        Entry(String key, String titleKey, String engKeywords, String categoryKey, Class<?> targetActivity) {
            this(key, titleKey, engKeywords, categoryKey, targetActivity, null, null);
        }

        Entry(String key, String titleKey, String engKeywords, String categoryKey,
              String targetFragmentClass, String targetPrefKey) {
            this(key, titleKey, engKeywords, categoryKey, null, targetFragmentClass, targetPrefKey);
        }

        private Entry(String key, String titleKey, String engKeywords, String categoryKey,
                      Class<?> targetActivity, String targetFragmentClass, String targetPrefKey) {
            this.key = key;
            this.titleKey = titleKey;
            this.engKeywords = engKeywords;
            this.categoryKey = categoryKey;
            this.targetActivity = targetActivity;
            this.targetFragmentClass = targetFragmentClass;
            this.targetPrefKey = targetPrefKey;
        }
    }

    private static final Entry[] ENTRIES = new Entry[] {
            // Group: SBrowserXStrings.TITLE_HUB (8)
            new Entry("sbx_srch_hub", SBrowserXStrings.TITLE_HUB,
                    "SBrowserX settings hub tweaks customization", SBrowserXStrings.TITLE_HUB,
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_restart", SBrowserXStrings.RESTART_TITLE,
                    "Restart browser apply changes reload", SBrowserXStrings.TITLE_HUB,
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_about", "__ABOUT_SBX__",
                    "About SBrowserX Telegram GitHub contact support source", SBrowserXStrings.TITLE_HUB,
                    SBrowserXAboutActivity.class),
            new Entry("sbx_srch_whats_new", "__WHATS_NEW__",
                    "What's new changelog release notes update", SBrowserXStrings.TITLE_HUB,
                    SBrowserXAboutActivity.class),
            new Entry("sbx_srch_version_history", "__VER_HISTORY__",
                    "Version history previous updates changelog", SBrowserXStrings.TITLE_HUB,
                    SBrowserXAboutActivity.class),
            new Entry("sbx_srch_test_lang", "__TEST_LANG__",
                    "Test language locale switch preview", SBrowserXStrings.TITLE_HUB,
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_update_preview", "__UPDATE_PREVIEW__",
                    "Preview update dialog patches notification", SBrowserXStrings.TITLE_HUB,
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_logs", "__LOGS__",
                    "Debug logs logcat crash report clear logs save", SBrowserXStrings.TITLE_HUB,
                    SBrowserXSettingsActivity.class),

            // Group: SBrowserXStrings.CAT_HIGHLIGHT (1)
            new Entry("sbx_srch_highlight_days", SBrowserXStrings.HIGHLIGHT_DAYS_TITLE,
                    "Highlight new features badge days", SBrowserXStrings.CAT_HIGHLIGHT,
                    SBrowserXSettingsActivity.class),

            // Group: SBrowserXStrings.CAT_ASSIST_TRANSLATE (5)
            new Entry("sbx_srch_assist", SBrowserXStrings.ASSIST_TITLE,
                    "Browsing Assist AI Gemini summary translate", SBrowserXStrings.CAT_ASSIST_TRANSLATE,
                    SBrowserXBrowsingAssistActivity.class),
            new Entry("sbx_srch_assist_summary", SBrowserXStrings.ASSIST_SUMMARY_TITLE,
                    "AI Summary summarize page Gemini", SBrowserXStrings.CAT_ASSIST_TRANSLATE,
                    SBrowserXBrowsingAssistActivity.class),
            new Entry("sbx_srch_assist_translate", SBrowserXStrings.ASSIST_TRANSLATE_TITLE,
                    "AI Translate webpage Gemini", SBrowserXStrings.CAT_ASSIST_TRANSLATE,
                    SBrowserXBrowsingAssistActivity.class),
            new Entry("sbx_srch_gtrans", SBrowserXStrings.GTRANS_SETTINGS_TITLE,
                    "Translator Google Translate DeepL Yandex Microsoft", SBrowserXStrings.CAT_ASSIST_TRANSLATE,
                    SBrowserXTranslateSettingsActivity.class),
            new Entry("sbx_srch_gtrans_auto", SBrowserXStrings.GTRANS_AUTO_TITLE,
                    "Auto translate pages language", SBrowserXStrings.CAT_ASSIST_TRANSLATE,
                    SBrowserXTranslateSettingsActivity.class),

            // Group: "__NATIVE_SITES_CONTENTS__" (2)
            new Entry("sbx_srch_ext_dl", SBrowserXStrings.EXT_DL_TITLE,
                    "External download manager 1DM ADM AB DM", "__NATIVE_SITES_CONTENTS__",
                    FRAG_SITES_CONTENT, "sbrowserx_external_downloader"),
            new Entry("sbx_srch_ext_dl_min_size", "__EXT_DL_MIN_SIZE__",
                    "Minimum file size download manager threshold KB MB GB images", "__NATIVE_SITES_CONTENTS__",
                    FRAG_SITES_CONTENT, "sbrowserx_external_downloader_min_size"),

            // Group: "__NATIVE_USEFUL__" (11)
            new Entry("sbx_srch_unlimited_tabs", SBrowserXStrings.UNLIMITED_TABS_TITLE,
                    "Unlimited tabs remove 99 tab limit 9999", "__NATIVE_USEFUL__",
                    FRAG_USEFUL, "sbrowserx_unlimited_tabs"),
            new Entry("sbx_srch_text_reflow", SBrowserXStrings.TEXT_REFLOW_TITLE,
                    "Text reflow wrap on zoom Opera", "__NATIVE_USEFUL__",
                    FRAG_USEFUL, "sbrowserx_text_reflow_zoom"),
            new Entry("sbx_srch_force_reader", SBrowserXStrings.FORCE_READER_TITLE,
                    "Force Reader Mode every website article", "__NATIVE_USEFUL__",
                    FRAG_USEFUL, "sbrowserx_force_reader_mode"),
            new Entry("sbx_srch_close_last_tab", SBrowserXStrings.CLOSE_LAST_TAB_SP_TITLE,
                    "Close last tab open Start Page instead of exit", "__NATIVE_USEFUL__",
                    FRAG_USEFUL, "sbrowserx_close_last_tab_sp"),
            new Entry("sbx_srch_per_site_zoom", SBrowserXStrings.PER_SITE_ZOOM_TITLE,
                    "Per-site zoom remember scale domain", "__NATIVE_USEFUL__",
                    FRAG_USEFUL, "sbrowserx_per_site_zoom"),
            new Entry("sbx_srch_va_hold2x", "__VA_HOLD_2X__",
                    "Hold video for 2x speed long press playback", "__NATIVE_USEFUL__",
                    FRAG_USEFUL, "sbrowserx_va_long_press_speed"),
            new Entry("sbx_srch_va_dtap", "__VA_DTAP__",
                    "Double-tap seek step seconds video", "__NATIVE_USEFUL__",
                    FRAG_USEFUL, "sbrowserx_va_double_tap_step"),
            new Entry("sbx_srch_va_brightness", "__VA_BRIGHTNESS__",
                    "Remember video brightness fullscreen", "__NATIVE_USEFUL__",
                    FRAG_USEFUL, "sbrowserx_va_remember_brightness"),
            new Entry("sbx_srch_va_pill_timeout", "__VA_PILL_TIMEOUT__",
                    "Video Assistant display duration timeout", "__NATIVE_USEFUL__",
                    FRAG_USEFUL, "sbrowserx_va_pill_timeout"),
            new Entry("sbx_srch_va_exp_pip", "__VA_EXP_PIP__",
                    "Experimental PiP mode picture in picture video", "__NATIVE_USEFUL__",
                    FRAG_USEFUL, "sbrowserx_va_experimental_pip"),
            new Entry("sbx_srch_va_pip_audio", "__VA_PIP_AUDIO__",
                    "Allow PiP video keep playing other apps audio focus", "__NATIVE_USEFUL__",
                    FRAG_USEFUL, "sbrowserx_va_pip_ignore_audio_focus"),

            // Group: "__NATIVE_AUTOCLOSE__" (1)
            new Entry("sbx_srch_autoclose_1d", SBrowserXStrings.AUTOCLOSE_1D_TITLE,
                    "Auto-close unused tabs 1 day", "__NATIVE_AUTOCLOSE__",
                    FRAG_AUTOCLOSE, null),

            // Group: SBrowserXStrings.CAT_BACKUP_SECTION (8)
            new Entry("sbx_srch_sync_backup", SBrowserXStrings.SYNC_BACKUP_TITLE,
                    "Sync and Backup restore export import", SBrowserXStrings.CAT_BACKUP_SECTION,
                    SBrowserXBackupActivity.class),
            new Entry("sbx_srch_backup_local", SBrowserXStrings.BACKUP_FOLDER_TITLE,
                    "Local backup folder path", SBrowserXStrings.CAT_BACKUP_SECTION,
                    SBrowserXBackupActivity.class),
            new Entry("sbx_srch_backup_auto", SBrowserXStrings.BACKUP_AUTO_TITLE,
                    "Automatic scheduled local backup", SBrowserXStrings.CAT_BACKUP_SECTION,
                    SBrowserXBackupActivity.class),
            new Entry("sbx_srch_backup_drive", SBrowserXStrings.BACKUP_DRIVE_FOLDER_TITLE,
                    "Google Drive cloud backup folder", SBrowserXStrings.CAT_BACKUP_SECTION,
                    SBrowserXBackupActivity.class),
            new Entry("sbx_srch_backup_drive_auto", SBrowserXStrings.BACKUP_AUTO_DRIVE_TITLE,
                    "Automatic Google Drive cloud backup", SBrowserXStrings.CAT_BACKUP_SECTION,
                    SBrowserXBackupActivity.class),
            new Entry("sbx_srch_backup_bm", SBrowserXStrings.BACKUP_BM_AUTO_TITLE,
                    "Bookmarks auto backup", SBrowserXStrings.CAT_BACKUP_SECTION,
                    SBrowserXBackupActivity.class),
            new Entry("sbx_srch_backup_interval", SBrowserXStrings.BACKUP_INTERVAL_TITLE,
                    "Backup interval schedule frequency hours days", SBrowserXStrings.CAT_BACKUP_SECTION,
                    SBrowserXBackupActivity.class),
            new Entry("sbx_srch_backup_last", SBrowserXStrings.BACKUP_LAST_TITLE,
                    "Last backup date time status", SBrowserXStrings.CAT_BACKUP_SECTION,
                    SBrowserXBackupActivity.class),

            // Group: SBrowserXStrings.CAT_APPEARANCE (3)
            new Entry("sbx_srch_start_page", SBrowserXStrings.SP_TITLE,
                    "SBrowserX Start Page home shortcuts wallpaper weather", SBrowserXStrings.CAT_APPEARANCE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_transparency", SBrowserXStrings.LAYOUT_TRANSPARENCY_TITLE,
                    "Toolbar panel transparency opacity slider", SBrowserXStrings.CAT_APPEARANCE,
                    SBrowserXTransparencyDialogActivity.class),
            new Entry("sbx_srch_compact_btn", SBrowserXStrings.COMPACT_AI_BTN_TITLE,
                    "Compact layout toolbar button shortcut", SBrowserXStrings.CAT_APPEARANCE,
                    SBrowserXCompactButtonDialogActivity.class),

            // Group: SBrowserXStrings.SP_TITLE (29)
            new Entry("sbx_srch_sp_enable", SBrowserXStrings.SP_ENABLE_TITLE,
                    "Enable SBrowserX Start Page", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_wp", SBrowserXStrings.SP_CAT_WALLPAPER,
                    "Start Page wallpaper background dimming", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_wp_samsung", SBrowserXStrings.SP_WP_SAMSUNG_TITLE,
                    "Samsung wallpapers gallery colors", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_wp_daily", SBrowserXStrings.SP_WP_DAILY_TITLE,
                    "Daily wallpaper auto change Bing", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_weather", SBrowserXStrings.SP_CAT_WEATHER,
                    "Weather widget Open-Meteo city forecast", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_shortcuts", SBrowserXStrings.SP_CAT_SHORTCUTS,
                    "Start Page shortcuts grid icons folders", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_open_now", SBrowserXStrings.SP_OPEN_NOW,
                    "Open Start Page preview now", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_wp_source", SBrowserXStrings.SP_WP_SOURCE,
                    "Wallpaper source background Bing local AMOLED", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_wp_pick", SBrowserXStrings.SP_WP_PICK_PHONE,
                    "Choose photo from phone gallery wallpaper", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_wp_online_src", SBrowserXStrings.SP_ONLINE_WP_SOURCE,
                    "Online wallpaper source Bing Spotlight NASA Mix Источник онлайн-обоев микс", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_wp_interval", SBrowserXStrings.SP_WP_INTERVAL,
                    "Rotation interval auto change daily 6h 12h launch manual Частота смены интервал", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_wp_gallery", SBrowserXStrings.SP_WP_NEXT_ONLINE,
                    "Online wallpaper gallery browse Bing Spotlight NASA Mix Галерея онлайн-обоев", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_wp_dim", SBrowserXStrings.SP_WP_DIM,
                    "Wallpaper dimming darkness opacity", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_glass", "__SP_GLASS__",
                    "Card and button glass opacity blur transparency", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_wx_enable", SBrowserXStrings.SP_WX_ENABLE,
                    "Show weather widget Open-Meteo widget", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_wx_city", SBrowserXStrings.SP_WX_CITY,
                    "Weather city location forecast widget", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_wx_unit", SBrowserXStrings.SP_WX_UNIT,
                    "Temperature unit Celsius Fahrenheit weather widget", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_wx_style", "__SP_WX_STYLE__",
                    "Weather widget style hero compact card", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_wx_forecast", "__SP_WX_FORECAST__",
                    "Forecast hero widget daily hourly weather", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_wx_dynamic", "__SP_WX_DYNAMIC__",
                    "Dynamic weather background gradient widget", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_sc_grid", SBrowserXStrings.SP_SC_GRID_COLS,
                    "Shortcut grid columns 4 5 compact", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_sc_fill", SBrowserXStrings.SP_SC_TILE_FILL,
                    "Fill tile with icon shortcut full bleed", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_sc_tile_style", "__SP_TILE_FILL_STYLE__",
                    "Shortcut tile style classic hybrid adaptive squircle background", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_addr_shortcuts", SBrowserXStrings.SP_ADDR_SHORTCUTS_TITLE,
                    "Address bar shortcuts suggestions", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_sc_hide_labels", "__SP_SC_HIDE_LABELS__",
                    "Hide shortcut labels text icons only", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_sc_add", SBrowserXStrings.SP_SC_ADD,
                    "Add shortcut website tile", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_sc_clear", SBrowserXStrings.SP_SC_CLEAR,
                    "Clear all shortcuts remove delete", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_sc_tile_size", "__SP_SC_TILE_SIZE__",
                    "Shortcut tile size dp slider", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_sc_top_offset", "__SP_SC_TOP_OFFSET__",
                    "Grid vertical top offset spacing weather widget shortcuts", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_hide_buttons", "__SP_HIDE_BUTTONS__",
                    "Hide buttons plus gear settings minimalist start page", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_buttons_pos", "__SP_BUTTONS_POS__",
                    "Buttons position plus gear top right corner layout", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_startup", "__SP_STARTUP__",
                    "On browser startup always open blank start page", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),

            // Group: "__NATIVE_LAYOUT__" (8)
            new Entry("sbx_srch_material_you", SBrowserXStrings.MATERIAL_YOU_TITLE,
                    "Material You accent colors wallpaper palette theme dynamic", "__NATIVE_LAYOUT__",
                    FRAG_LAYOUT, "sbrowserx_material_you_accent"),
            new Entry("sbx_srch_bottom_blur", SBrowserXStrings.BOTTOM_BLUR_TITLE,
                    "Translucent bottom bar blur glass", "__NATIVE_LAYOUT__",
                    FRAG_LAYOUT, "sbrowserx_blur_bottom_sw"),
            new Entry("sbx_srch_url_blur", SBrowserXStrings.URL_BAR_BLUR_TITLE,
                    "Address bar URL bar blur glass", "__NATIVE_LAYOUT__",
                    FRAG_LAYOUT, "sbrowserx_blur_url_sw"),
            new Entry("sbx_srch_compact_blur", SBrowserXStrings.COMPACT_BAR_BLUR_TITLE,
                    "Compact mode bar blur transparency", "__NATIVE_LAYOUT__",
                    FRAG_LAYOUT, "sbrowserx_blur_compact_sw"),
            new Entry("sbx_srch_more_menu_blur", SBrowserXStrings.MORE_MENU_BLUR_TITLE,
                    "More menu popup blur glass", "__NATIVE_LAYOUT__",
                    FRAG_LAYOUT, "sbrowserx_blur_menu_sw"),
            new Entry("sbx_srch_ext_popup_blur", SBrowserXStrings.EXT_POPUP_BLUR_TITLE,
                    "Extension popup blur transparency", "__NATIVE_LAYOUT__",
                    FRAG_LAYOUT, "sbrowserx_blur_ext_sw"),
            new Entry("sbx_srch_home_lp", SBrowserXStrings.HOME_LONG_PRESS_TITLE,
                    "Home button long press action", "__NATIVE_LAYOUT__",
                    FRAG_LAYOUT, "sbrowserx_home_long_press_close_bg"),
            new Entry("sbx_srch_tabs_lp", SBrowserXStrings.TABS_LONG_PRESS_TITLE,
                    "Tabs button long press action", "__NATIVE_LAYOUT__",
                    FRAG_LAYOUT, "sbrowserx_tabs_long_press_close_bg"),

            // Group: "__NATIVE_DARK_MODE__" (1)
            new Entry("sbx_srch_amoled", SBrowserXStrings.AMOLED_TITLE,
                    "AMOLED pure black theme dark mode #000000", "__NATIVE_DARK_MODE__",
                    FRAG_DARK_MODE, "sbrowserx_dark_amoled"),

            // Group: "__NATIVE_DISPLAY__" (1)
            new Entry("sbx_srch_auto_hc", SBrowserXStrings.AUTO_HIGH_CONTRAST_TITLE,
                    "Auto high contrast dark mode text", "__NATIVE_DISPLAY__",
                    FRAG_DISPLAY, "sbrowserx_auto_high_contrast_dark"),

            // Group: SBrowserXStrings.CAT_EXTENSIONS (2)
            new Entry("sbx_srch_ext_manage", SBrowserXStrings.EXT_MANAGE_TITLE,
                    "Manage extensions Chrome Web Store CRX ZIP", SBrowserXStrings.CAT_EXTENSIONS,
                    SBrowserXExtensionsActivity.class),
            new Entry("sbx_srch_ext_pack", SBrowserXStrings.EXT_PACK_TITLE,
                    "Recommended extensions pack uBlock SponsorBlock Bitwarden", SBrowserXStrings.CAT_EXTENSIONS,
                    SBrowserXExtensionsActivity.class),

            // Group: SBrowserXStrings.CAT_PRIVACY (1)
            new Entry("sbx_srch_webrtc", SBrowserXStrings.WEBRTC_TITLE,
                    "WebRTC IP leak protection policy", SBrowserXStrings.CAT_PRIVACY,
                    SBrowserXWebRtcDialogActivity.class),

            // Group: "__NATIVE_PRIVACY__" (1)
            new Entry("sbx_srch_fingerprint", SBrowserXStrings.FINGERPRINT_TITLE,
                    "Anti-fingerprint canvas protection", "__NATIVE_PRIVACY__",
                    FRAG_PRIVACY, "sbrowserx_privacy_fingerprint"),

            // Group: "__NATIVE_SEARCH_ENGINE__" (1)
            new Entry("sbx_srch_custom_se", "__CUSTOM_SE__",
                    "Custom search engine address bar URL", "__NATIVE_SEARCH_ENGINE__",
                    FRAG_SEARCH_ENGINE, "sbrowserx_custom_se"),

            // Group: "__NATIVE_HOMEPAGE__" (1)
            new Entry("sbx_srch_hp_master", SBrowserXStrings.SP_MASTER_TITLE,
                    "Start page homepage master toggle SBrowserX", "__NATIVE_HOMEPAGE__",
                    FRAG_HOMEPAGE, "sbrowserx_hp_master_toggle"),
    };

    private SBrowserXSettingsSearch() {}

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void augmentSearchData(ArrayList list) {
        if (list == null) return;
        try {
            Class<?> itemCls = Class.forName("com.sec.android.app.sbrowser.settings.search.SettingSearchItem");
            Constructor<?> ctor = itemCls.getConstructor(
                    String.class, String.class, String.class, String.class, String.class);
            Method getKey = itemCls.getMethod("getMPrefKey");

            Set<String> existingKeys = new HashSet<>();
            for (int i = list.size() - 1; i >= 0; i--) {
                Object o = list.get(i);
                if (o == null) continue;
                try {
                    Object k = getKey.invoke(o);
                    if (k instanceof String) {
                        String keyStr = (String) k;
                        if (HIDDEN_STOCK_KEYS.contains(keyStr)
                                || keyStr.startsWith("pref_shopping_")
                                || keyStr.startsWith("pref_auto_check_coupon")
                                || keyStr.startsWith("pref_drawing_assist")
                                || keyStr.startsWith("pref_read_aloud")
                                || keyStr.startsWith("pref_leave_internet")
                                || keyStr.startsWith("pref_awesome_intelligence")) {
                            list.remove(i);
                            continue;
                        }
                        existingKeys.add(keyStr);
                    }
                } catch (Throwable ignored) {}
            }

            for (Entry e : ENTRIES) {
                if (!SBrowserXHooks.isTestBuild()
                        && ("sbx_srch_test_lang".equals(e.key) || "sbx_srch_update_preview".equals(e.key))) {
                    continue;
                }
                if (existingKeys.contains(e.key)) continue;
                String localizedTitle = resolveTitle(e.titleKey);
                String parentTitle = resolveTitle(e.categoryKey);
                if (localizedTitle == null || localizedTitle.isEmpty()) {
                    localizedTitle = e.engKeywords;
                }
                if (parentTitle == null || parentTitle.isEmpty()) {
                    parentTitle = "SBrowserX";
                }
                Object item = ctor.newInstance(e.key, localizedTitle, e.engKeywords, parentTitle, "sbx_grp_" + e.categoryKey);
                list.add(item);
                existingKeys.add(e.key);
            }
        } catch (Throwable t) {
            Log.w(TAG, "augmentSearchData failed", t);
        }
    }

    private static String resolveNativeString(String resName, String fallback) {
        try {
            Context ctx = SBrowserXPrefs.getAppContext();
            if (ctx != null) {
                int id = ctx.getResources().getIdentifier(resName, "string", ctx.getPackageName());
                if (id != 0) {
                    String s = ctx.getResources().getString(id);
                    if (s != null && !s.isEmpty()) return s;
                }
            }
        } catch (Throwable ignored) {}
        return fallback;
    }

    private static String nativeHeaderFallback(String kind) {
        String lang = SBrowserXStrings.getAppLang();
        if (lang == null) lang = "en";
        String l = lang.toLowerCase(Locale.ROOT);
        if ("layout".equals(kind)) {
            switch (l) {
                case "ru": return "Макет и меню";
                case "uk": return "Макет і меню";
                case "de": return "Layout & Menü";
                case "fr": return "Disposition et menu";
                case "es": return "Diseño y menú";
                case "it": return "Layout e menu";
                case "pt": return "Layout e menu";
                case "pl": return "Układ i menu";
                case "tr": return "Düzen ve menü";
                case "nl": return "Indeling en menu";
                case "ar": return "التخطيط والقائمة";
                case "hi": return "लेआउट और मेनू";
                case "ja": return "レイアウトとメニュー";
                case "ko": return "레이아웃 및 메뉴";
                case "zh": return "布局和菜单";
                case "vi": return "Bố cục và menu";
                case "sw": return "Mpangilio na menyu";
                case "id": return "Tata letak & menu";
                case "fa": return "طرح‌بندی و منو";
                default: return "Layout and menu";
            }
        }
        if ("sites".equals(kind)) {
            switch (l) {
                case "ru": return "Веб-сайты и загрузки";
                case "uk": return "Веб-сайти та завантаження";
                case "de": return "Websites und Downloads";
                case "fr": return "Sites web et téléchargements";
                case "es": return "Sitios web y descargas";
                case "it": return "Siti web e download";
                case "pt": return "Sites e downloads";
                case "pl": return "Witryny i pobieranie";
                case "tr": return "Web siteleri ve indirmeler";
                case "nl": return "Websites en downloads";
                case "ar": return "مواقع الويب والتنزيلات";
                case "hi": return "वेबसाइट और डाउनलोड";
                case "ja": return "ウェブサイトとダウンロード";
                case "ko": return "웹사이트 및 다운로드";
                case "zh": return "网站和下载";
                case "vi": return "Trang web và tải xuống";
                case "sw": return "Tovuti na vipakuliwa";
                case "id": return "Situs web & unduhan";
                case "fa": return "وب‌سایت‌ها و بارگیری‌ها";
                default: return "Sites and downloads";
            }
        }
        if ("useful".equals(kind)) {
            switch (l) {
                case "ru": return "Полезные функции";
                case "uk": return "Корисні функції";
                case "de": return "Nützliche Funktionen";
                case "fr": return "Fonctions utiles";
                case "es": return "Funciones útiles";
                case "it": return "Funzioni utili";
                case "pt": return "Recursos úteis";
                case "pl": return "Przydatne funkcje";
                case "tr": return "Kullanışlı özellikler";
                case "nl": return "Handige functies";
                case "ar": return "ميزات مفيدة";
                case "hi": return "उपयोगी सुविधाएँ";
                case "ja": return "便利な機能";
                case "ko": return "유용한 기능";
                case "zh": return "实用功能";
                case "vi": return "Tính năng hữu ích";
                case "sw": return "Vipengele muhimu";
                case "id": return "Fitur berguna";
                case "fa": return "ویژگی‌های مفید";
                default: return "Useful features";
            }
        }
        if ("display".equals(kind)) {
            switch (l) {
                case "ru": return "Просмотр и прокрутка страниц";
                case "uk": return "Перегляд і прокручування сторінок";
                case "de": return "Webseitenansicht und Scrollen";
                case "fr": return "Affichage et défilement des pages";
                case "es": return "Vista y desplazamiento de página";
                case "it": return "Visualizzazione e scorrimento";
                case "pt": return "Visualização e rolagem";
                case "pl": return "Widok i przewijanie stron";
                case "tr": return "Web sayfası görünümü";
                case "nl": return "Webpaginaweergave en scrollen";
                case "ar": return "عرض صفحات الويب والتمرير";
                case "hi": return "वेबपृष्ठ दृश्य और स्क्रॉलिंग";
                case "ja": return "ウェブページの表示とスクロール";
                case "ko": return "웹페이지 보기 및 스크롤";
                case "zh": return "网页视图和滚动";
                case "vi": return "Xem và cuộn trang web";
                case "sw": return "Mwonekano wa ukurasa na kusogeza";
                case "id": return "Tampilan & pengguliran";
                case "fa": return "نمای صفحه وب و پیمایش";
                default: return "Webpage view and scrolling";
            }
        }
        if ("dark".equals(kind)) {
            switch (l) {
                case "ru": return "Темный режим";
                case "uk": return "Темний режим";
                case "de": return "Dunkelmodus";
                case "fr": return "Mode sombre";
                case "es": return "Modo oscuro";
                case "it": return "Modalità scura";
                case "pt": return "Modo escuro";
                case "pl": return "Tryb ciemny";
                case "tr": return "Karanlık mod";
                case "nl": return "Donkere modus";
                case "ar": return "الوضع الداكن";
                case "hi": return "डार्क मोड";
                case "ja": return "ダークモード";
                case "ko": return "다크 모드";
                case "zh": return "深色模式";
                case "vi": return "Chế độ tối";
                case "sw": return "Hali ya giza";
                case "id": return "Mode gelap";
                case "fa": return "حالت تیره";
                default: return "Dark mode";
            }
        }
        if ("privacy".equals(kind)) {
            switch (l) {
                case "ru": return "Безопасность и конфиденциальность";
                case "uk": return "Безпека і конфіденційність";
                case "de": return "Datenschutz und Sicherheit";
                case "fr": return "Confidentialité et sécurité";
                case "es": return "Privacidad y seguridad";
                case "it": return "Privacy e sicurezza";
                case "pt": return "Privacidade e segurança";
                case "pl": return "Prywatność i bezpieczeństwo";
                case "tr": return "Gizlilik ve güvenlik";
                case "nl": return "Privacy en beveiliging";
                case "ar": return "الخصوصية والأمان";
                case "hi": return "गोपनीयता और सुरक्षा";
                case "ja": return "プライバシーとセキュリティ";
                case "ko": return "개인정보 보호 및 보안";
                case "zh": return "隐私和安全";
                case "vi": return "Quyền riêng tư và bảo mật";
                case "sw": return "Faragha na usalama";
                case "id": return "Privasi & keamanan";
                case "fa": return "حریم خصوصی و امنیت";
                default: return "Privacy and security";
            }
        }
        switch (l) {
            case "ru": return "Автозакрытие неактивных вкладок";
            case "uk": return "Автозакриття неактивних вкладок";
            case "de": return "Unbenutzte Tabs automatisch schließen";
            case "fr": return "Fermer auto. les onglets inutilisés";
            case "es": return "Cerrar pestañas sin usar";
            case "it": return "Chiudi schede inutilizzate";
            case "pt": return "Fechar abas não usadas";
            case "pl": return "Automatyczne zamykanie kart";
            case "tr": return "Kullanılmayan sekmeleri kapat";
            case "nl": return "Ongebruikte tabbladen sluiten";
            case "ar": return "إغلاق علامات التبويب غير المستخدمة";
            case "hi": return "अप्रयुक्त टैब बंद करें";
            case "ja": return "未使用のタブを自動で閉じる";
            case "ko": return "사용하지 않는 탭 자동 닫기";
            case "zh": return "自动关闭未使用的标签页";
            case "vi": return "Tự đóng thẻ không dùng";
            case "sw": return "Funga vichupo visivyotumika";
            case "id": return "Tutup otomatis tab tidak terpakai";
            case "fa": return "بستن خودکار زبانه‌های استفاده نشده";
            default: return "Auto-close unused tabs";
        }
    }

    private static String resolveTitle(String titleKey) {
        if ("__NATIVE_LAYOUT__".equals(titleKey)) {
            return resolveNativeString("pref_layout_title", nativeHeaderFallback("layout"));
        }
        if ("__NATIVE_SITES_CONTENTS__".equals(titleKey)) {
            return resolveNativeString("pref_sitescontents_title", nativeHeaderFallback("sites"));
        }
        if ("__NATIVE_USEFUL__".equals(titleKey)) {
            return resolveNativeString("pref_useful_features_title", nativeHeaderFallback("useful"));
        }
        if ("__NATIVE_DISPLAY__".equals(titleKey)) {
            return resolveNativeString("pref_display_title", nativeHeaderFallback("display"));
        }
        if ("__NATIVE_DARK_MODE__".equals(titleKey)) {
            return resolveNativeString("dark_mode_menu", nativeHeaderFallback("dark"));
        }
        if ("__NATIVE_PRIVACY__".equals(titleKey)) {
            return resolveNativeString("pref_privacy_title_new", nativeHeaderFallback("privacy"));
        }
        if ("__NATIVE_AUTOCLOSE__".equals(titleKey)) {
            return resolveNativeString("settings_auto_close_unused_tabs", nativeHeaderFallback("autoclose"));
        }
        if ("__VA_HOLD_2X__".equals(titleKey)) {
            return SBrowserXVideoLocales.get(SBrowserXVideoLocales.HOLD_2X_TITLE);
        }
        if ("__VA_DTAP__".equals(titleKey)) {
            return SBrowserXVideoLocales.get(SBrowserXVideoLocales.DTAP_TITLE);
        }
        if ("__VA_BRIGHTNESS__".equals(titleKey)) {
            return SBrowserXVideoLocales.get(SBrowserXVideoLocales.REMEMBER_BRIGHTNESS_TITLE);
        }
        if ("__VA_PILL_TIMEOUT__".equals(titleKey)) {
            return SBrowserXVideoLocales.getPillTimeoutTitle();
        }
        if ("__VA_EXP_PIP__".equals(titleKey)) {
            return SBrowserXVideoLocales.getExperimentalPipTitle();
        }
        if ("__VA_PIP_AUDIO__".equals(titleKey)) {
            return SBrowserXVideoLocales.getPipIgnoreAudioFocusTitle();
        }
        if ("__SP_GLASS__".equals(titleKey)) {
            String l = (SBrowserXStrings.getAppLang() == null ? "en" : SBrowserXStrings.getAppLang().toLowerCase(Locale.ROOT));
            switch (l) {
                case "ru": return "Прозрачность стекла карточек и кнопок";
                case "uk": return "Прозорість скла карток і кнопок";
                case "de": return "Glastransparenz von Karten & Schaltflächen";
                case "fr": return "Opacité verre des cartes et boutons";
                case "es": return "Opacidad de cristal de tarjetas y botones";
                case "it": return "Opacità vetro di schede e pulsanti";
                case "pt": return "Opacidade de vidro de cartões e botões";
                case "pl": return "Przezroczystość szkła kart i przycisków";
                case "tr": return "Kart ve düğme cam opaklığı";
                case "nl": return "Glasdekking kaarten en knoppen";
                case "ar": return "شفافية زجاج البطاقات والأزرار";
                case "hi": return "कार्ड और बटन ग्लास अपारदर्शिता";
                case "ja": return "カードとボタンのガラス透明度";
                case "ko": return "카드 및 버튼 유리 투명도";
                case "zh": return "卡片与按钮玻璃透明度";
                case "vi": return "Độ mờ kính thẻ và nút";
                case "sw": return "Uwazi wa kioo cha kadi na vitufe";
                case "id": return "Opasitas kaca kartu & tombol";
                case "fa": return "شفافیت شیشه کارت‌ها و دکمه‌ها";
                default: return "Card & button glass opacity";
            }
        }
        if ("__SP_WX_STYLE__".equals(titleKey)) {
            String l = (SBrowserXStrings.getAppLang() == null ? "en" : SBrowserXStrings.getAppLang().toLowerCase(Locale.ROOT));
            switch (l) {
                case "ru": return "Стиль виджета погоды";
                case "uk": return "Стиль віджета погоди";
                case "de": return "Wetter-Widget-Stil";
                case "fr": return "Style du widget météo";
                case "es": return "Estilo del widget del clima";
                case "it": return "Stile widget meteo";
                case "pt": return "Estilo do widget de clima";
                case "pl": return "Styl widżetu pogody";
                case "tr": return "Hava durumu widget stili";
                case "nl": return "Weerwidgetstijl";
                case "ar": return "نمط أداة الطقس";
                case "hi": return "मौसम विजेट शैली";
                case "ja": return "天気ウィジェットのスタイル";
                case "ko": return "날씨 위젯 스타일";
                case "zh": return "天气小组件样式";
                case "vi": return "Kiểu tiện ích thời tiết";
                case "sw": return "Mtindo wa wijeti ya hali ya hewa";
                case "id": return "Gaya widget cuaca";
                case "fa": return "سبک ویجت آب‌وهوا";
                default: return "Weather widget style";
            }
        }
        if ("__SP_WX_FORECAST__".equals(titleKey)) {
            String l = (SBrowserXStrings.getAppLang() == null ? "en" : SBrowserXStrings.getAppLang().toLowerCase(Locale.ROOT));
            switch (l) {
                case "ru": return "Прогноз (крупный виджет)";
                case "uk": return "Прогноз (великий віджет)";
                case "de": return "Vorhersage (großes Widget)";
                case "fr": return "Prévisions (grand widget)";
                case "es": return "Pronóstico (widget grande)";
                case "it": return "Previsioni (widget grande)";
                case "pt": return "Previsão (widget grande)";
                case "pl": return "Prognoza (duży widżet)";
                case "tr": return "Tahmin (büyük widget)";
                case "nl": return "Voorspelling (grote widget)";
                case "ar": return "التوقعات (أداة كبيرة)";
                case "hi": return "पूर्वानुमान (बड़ा विजेट)";
                case "ja": return "予報（大ウィジェット）";
                case "ko": return "예보 (큰 위젯)";
                case "zh": return "天气预报（大组件）";
                case "vi": return "Dự báo (tiện ích lớn)";
                case "sw": return "Utabiri (wijeti kubwa)";
                case "id": return "Prakiraan (widget besar)";
                case "fa": return "پیش‌بینی (ویجت بزرگ)";
                default: return "Forecast (Hero widget)";
            }
        }
        if ("__SP_HIDE_BUTTONS__".equals(titleKey)) {
            String l = (SBrowserXStrings.getAppLang() == null ? "en" : SBrowserXStrings.getAppLang().toLowerCase(Locale.ROOT));
            switch (l) {
                case "ru": return "Скрыть кнопки (+ и ⚙)";
                case "uk": return "Приховати кнопки (+ і ⚙)";
                case "de": return "Schaltflächen ausblenden (+ & ⚙)";
                case "fr": return "Masquer les boutons (+ et ⚙)";
                case "es": return "Ocultar botones (+ y ⚙)";
                case "it": return "Nascondi pulsanti (+ e ⚙)";
                case "pt": return "Ocultar botões (+ e ⚙)";
                case "pl": return "Ukryj przyciski (+ i ⚙)";
                case "tr": return "Düğmeleri gizle (+ ve ⚙)";
                case "nl": return "Knoppen verbergen (+ en ⚙)";
                case "ar": return "إخفاء الأزرار (+ و ⚙)";
                case "hi": return "बटन छिपाएँ (+ और ⚙)";
                case "ja": return "ボタンを非表示（+ と ⚙）";
                case "ko": return "버튼 숨기기 (+ 및 ⚙)";
                case "zh": return "隐藏按钮（+ 和 ⚙）";
                case "vi": return "Ẩn nút (+ và ⚙)";
                case "sw": return "Ficha vitufe (+ na ⚙)";
                case "id": return "Sembunyikan tombol (+ & ⚙)";
                case "fa": return "پنهان کردن دکمه‌ها (+ و ⚙)";
                default: return "Hide buttons (+ & ⚙)";
            }
        }
        if ("__SP_BUTTONS_POS__".equals(titleKey)) {
            String l = (SBrowserXStrings.getAppLang() == null ? "en" : SBrowserXStrings.getAppLang().toLowerCase(Locale.ROOT));
            switch (l) {
                case "ru": return "Расположение кнопок (+ и ⚙)";
                case "uk": return "Розташування кнопок (+ і ⚙)";
                case "de": return "Position der Schaltflächen (+ & ⚙)";
                case "fr": return "Position des boutons (+ et ⚙)";
                case "es": return "Posición de botones (+ y ⚙)";
                case "it": return "Posizione pulsanti (+ e ⚙)";
                case "pt": return "Posição dos botões (+ e ⚙)";
                case "pl": return "Położenie przycisków (+ i ⚙)";
                case "tr": return "Düğme konumu (+ ve ⚙)";
                case "nl": return "Knoppositie (+ en ⚙)";
                case "ar": return "موضع الأزرار (+ و ⚙)";
                case "hi": return "बटन की स्थिति (+ और ⚙)";
                case "ja": return "ボタンの位置（+ と ⚙）";
                case "ko": return "버튼 위치 (+ 및 ⚙)";
                case "zh": return "按钮位置（+ 和 ⚙）";
                case "vi": return "Vị trí nút (+ và ⚙)";
                case "sw": return "Mahali pa vitufe (+ na ⚙)";
                case "id": return "Posisi tombol (+ & ⚙)";
                case "fa": return "موقعیت دکمه‌ها (+ و ⚙)";
                default: return "Button position (+ & ⚙)";
            }
        }
        if ("__SP_STARTUP__".equals(titleKey)) {
            String l = (SBrowserXStrings.getAppLang() == null ? "en" : SBrowserXStrings.getAppLang().toLowerCase(Locale.ROOT));
            switch (l) {
                case "ru": return "При запуске браузера";
                case "uk": return "Під час запуску браузера";
                case "de": return "Beim Browserstart";
                case "fr": return "Au démarrage du navigateur";
                case "es": return "Al iniciar el navegador";
                case "it": return "All'avvio del browser";
                case "pt": return "Ao iniciar o navegador";
                case "pl": return "Przy uruchamianiu przeglądarki";
                case "tr": return "Tarayıcı başlatıldığında";
                case "nl": return "Bij het starten van de browser";
                case "ar": return "عند بدء تشغيل المتصفح";
                case "hi": return "ब्राउज़र शुरू होने पर";
                case "ja": return "ブラウザ起動時";
                case "ko": return "브라우저 시작 시";
                case "zh": return "启动浏览器时";
                case "vi": return "Khi khởi động trình duyệt";
                case "sw": return "Unapofungua kivinjari";
                case "id": return "Saat browser dibuka";
                case "fa": return "هنگام شروع مرورگر";
                default: return "On browser startup";
            }
        }
        if ("__SP_TILE_FILL_STYLE__".equals(titleKey)) {
            return SBrowserXStrings.tileFillStyleTitle();
        }
        if ("__SP_WX_DYNAMIC__".equals(titleKey)) {
            String l = (SBrowserXStrings.getAppLang() == null ? "en" : SBrowserXStrings.getAppLang().toLowerCase(Locale.ROOT));
            switch (l) {
                case "ru": return "Динамический фон по погоде";
                case "uk": return "Динамічний фон за погодою";
                case "de": return "Dynamischer Wetterhintergrund";
                case "fr": return "Arrière-plan météo dynamique";
                case "es": return "Fondo dinámico del clima";
                case "it": return "Sfondo meteo dinamico";
                case "pt": return "Fundo dinâmico do clima";
                case "pl": return "Dynamiczne tło pogodowe";
                case "tr": return "Dinamik hava durumu arka planı";
                case "nl": return "Dynamische weerachtergrond";
                case "ar": return "خلفية الطقس الديناميكية";
                case "hi": return "गतिशील मौसम पृष्ठभूमि";
                case "ja": return "動的天気背景";
                case "ko": return "동적 날씨 배경";
                case "zh": return "动态天气背景";
                case "vi": return "Nền thời tiết động";
                case "sw": return "Mandharinyuma ya hali ya hewa";
                case "id": return "Latar belakang cuaca dinamis";
                case "fa": return "پس‌زمینه پویای آب‌وهوا";
                default: return "Dynamic weather background";
            }
        }
        if ("__SP_SC_HIDE_LABELS__".equals(titleKey)) {
            String l = (SBrowserXStrings.getAppLang() == null ? "en" : SBrowserXStrings.getAppLang().toLowerCase(Locale.ROOT));
            switch (l) {
                case "ru": return "Скрыть подписи под ярлыками";
                case "uk": return "Приховати підписи під ярликами";
                case "de": return "Verknüpfungsbeschriftungen ausblenden";
                case "fr": return "Masquer les libellés des raccourcis";
                case "es": return "Ocultar etiquetas de accesos directos";
                case "it": return "Nascondi etichette scorciatoie";
                case "pt": return "Ocultar rótulos dos atalhos";
                case "pl": return "Ukryj etykiety skrótów";
                case "tr": return "Kısayol etiketlerini gizle";
                case "nl": return "Labels van snelkoppelingen verbergen";
                case "ar": return "إخفاء تسميات الاختصارات";
                case "hi": return "शॉर्टकट लेबल छिपाएँ";
                case "ja": return "ショートカットラベルを非表示";
                case "ko": return "바로가기 라벨 숨기기";
                case "zh": return "隐藏快捷方式标签";
                case "vi": return "Ẩn nhãn lối tắt";
                case "sw": return "Ficha lebo za njia za mkato";
                case "id": return "Sembunyikan label pintasan";
                case "fa": return "پنهان کردن برچسب میانبرها";
                default: return "Hide shortcut labels";
            }
        }
        if ("__SP_SC_TILE_SIZE__".equals(titleKey)) {
            String l = (SBrowserXStrings.getAppLang() == null ? "en" : SBrowserXStrings.getAppLang().toLowerCase(Locale.ROOT));
            switch (l) {
                case "ru": return "Размер плиток ярлыков";
                case "uk": return "Розмір плиток ярликів";
                case "de": return "Größe der Verknüpfungskacheln";
                case "fr": return "Taille des tuiles de raccourci";
                case "es": return "Tamaño de iconos de accesos directos";
                case "it": return "Dimensione icone scorciatoie";
                case "pt": return "Tamanho dos blocos de atalho";
                case "pl": return "Rozmiar kafelków skrótów";
                case "tr": return "Kısayol simge boyutu";
                case "nl": return "Grootte van snelkoppelingstegels";
                case "ar": return "حجم مربعات الاختصارات";
                case "hi": return "शॉर्टकट टाइल आकार";
                case "ja": return "ショートカットタイルサイズ";
                case "ko": return "바로가기 타일 크기";
                case "zh": return "快捷方式磁贴大小";
                case "vi": return "Kích thước ô lối tắt";
                case "sw": return "Ukubwa wa vigae vya njia za mkato";
                case "id": return "Ukuran ubin pintasan";
                case "fa": return "اندازه کاشی میانبرها";
                default: return "Shortcut tile size";
            }
        }
        if ("__SP_SC_TOP_OFFSET__".equals(titleKey)) {
            String l = (SBrowserXStrings.getAppLang() == null ? "en" : SBrowserXStrings.getAppLang().toLowerCase(Locale.ROOT));
            switch (l) {
                case "ru": return "Вертикальный отступ сетки";
                case "uk": return "Вертикальний відступ сітки";
                case "de": return "Vertikaler Rasterabstand";
                case "fr": return "Marge supérieure de la grille";
                case "es": return "Margen vertical de la cuadrícula";
                case "it": return "Spaziatura verticale griglia";
                case "pt": return "Espaçamento vertical da grade";
                case "pl": return "Pionowy odstęp siatki";
                case "tr": return "Izgara dikey boşluğu";
                case "nl": return "Verticale rastermarge";
                case "ar": return "الهامش العمودي للشبكة";
                case "hi": return "ग्रिड ऊर्ध्वाधर दूरी";
                case "ja": return "グリッドの上余白";
                case "ko": return "그리드 상단 여백";
                case "zh": return "网格垂直间距";
                case "vi": return "Khoảng cách dọc lưới";
                case "sw": return "Nafasi ya juu ya gridi";
                case "id": return "Jarak vertikal kisi";
                case "fa": return "فاصله عمودی شبکه";
                default: return "Grid vertical top offset";
            }
        }
        if ("__ABOUT_SBX__".equals(titleKey)) {
            String l = (SBrowserXStrings.getAppLang() == null ? "en" : SBrowserXStrings.getAppLang().toLowerCase(Locale.ROOT));
            switch (l) {
                case "ru": return "О SBrowserX (Telegram / GitHub)";
                case "uk": return "Про SBrowserX (Telegram / GitHub)";
                case "de": return "Über SBrowserX (Telegram / GitHub)";
                case "fr": return "À propos de SBrowserX (Telegram / GitHub)";
                case "es": return "Acerca de SBrowserX (Telegram / GitHub)";
                case "it": return "Info su SBrowserX (Telegram / GitHub)";
                case "pt": return "Sobre o SBrowserX (Telegram / GitHub)";
                case "pl": return "O SBrowserX (Telegram / GitHub)";
                case "tr": return "SBrowserX hakkında (Telegram / GitHub)";
                case "nl": return "Over SBrowserX (Telegram / GitHub)";
                case "ar": return "حول SBrowserX (Telegram / GitHub)";
                case "hi": return "SBrowserX के बारे में (Telegram / GitHub)";
                case "ja": return "SBrowserXについて (Telegram / GitHub)";
                case "ko": return "SBrowserX 정보 (Telegram / GitHub)";
                case "zh": return "关于 SBrowserX (Telegram / GitHub)";
                case "vi": return "Giới thiệu về SBrowserX (Telegram / GitHub)";
                case "sw": return "Kuhusu SBrowserX (Telegram / GitHub)";
                case "id": return "Tentang SBrowserX (Telegram / GitHub)";
                case "fa": return "درباره SBrowserX (Telegram / GitHub)";
                default: return "About SBrowserX (Telegram / GitHub)";
            }
        }
        if ("__WHATS_NEW__".equals(titleKey)) {
            String l = (SBrowserXStrings.getAppLang() == null ? "en" : SBrowserXStrings.getAppLang().toLowerCase(Locale.ROOT));
            switch (l) {
                case "ru": return "Что нового";
                case "uk": return "Що нового";
                case "de": return "Was ist neu";
                case "fr": return "Nouveautés";
                case "es": return "Novedades";
                case "it": return "Novità";
                case "pt": return "Novidades";
                case "pl": return "Co nowego";
                case "tr": return "Yenilikler";
                case "nl": return "Wat is er nieuw";
                case "ar": return "ما الجديد";
                case "hi": return "नया क्या है";
                case "ja": return "新機能";
                case "ko": return "새로운 기능";
                case "zh": return "新功能";
                case "vi": return "Có gì mới";
                case "sw": return "Kipi kipya";
                case "id": return "Apa yang baru";
                case "fa": return "چه چیز جدید است";
                default: return "What's new";
            }
        }
        if ("__VER_HISTORY__".equals(titleKey)) {
            String l = (SBrowserXStrings.getAppLang() == null ? "en" : SBrowserXStrings.getAppLang().toLowerCase(Locale.ROOT));
            switch (l) {
                case "ru": return "История версий";
                case "uk": return "Історія версій";
                case "de": return "Versionsverlauf";
                case "fr": return "Historique des versions";
                case "es": return "Historial de versiones";
                case "it": return "Cronologia versioni";
                case "pt": return "Histórico de versões";
                case "pl": return "Historia wersji";
                case "tr": return "Sürüm geçmişi";
                case "nl": return "Versiegeschiedenis";
                case "ar": return "سجل الإصدارات";
                case "hi": return "संस्करण इतिहास";
                case "ja": return "バージョン履歴";
                case "ko": return "버전 기록";
                case "zh": return "版本历史";
                case "vi": return "Lịch sử phiên bản";
                case "sw": return "Historia ya matoleo";
                case "id": return "Riwayat versi";
                case "fa": return "تاریخچه نسخه‌ها";
                default: return "Version history";
            }
        }
        if ("__TEST_LANG__".equals(titleKey)) {
            String l = (SBrowserXStrings.getAppLang() == null ? "en" : SBrowserXStrings.getAppLang().toLowerCase(Locale.ROOT));
            switch (l) {
                case "ru": return "Тестовый язык";
                case "uk": return "Тестова мова";
                case "de": return "Testsprache";
                case "fr": return "Langue de test";
                case "es": return "Idioma de prueba";
                case "it": return "Lingua di test";
                case "pt": return "Idioma de teste";
                case "pl": return "Język testowy";
                case "tr": return "Test dili";
                case "nl": return "Testtaal";
                case "ar": return "لغة الاختبار";
                case "hi": return "परीक्षण भाषा";
                case "ja": return "テスト言語";
                case "ko": return "테스트 언어";
                case "zh": return "测试语言";
                case "vi": return "Ngôn ngữ thử nghiệm";
                case "sw": return "Lugha ya majaribio";
                case "id": return "Bahasa uji";
                case "fa": return "زبان آزمایشی";
                default: return "Test language";
            }
        }
        if ("__UPDATE_PREVIEW__".equals(titleKey)) {
            String l = (SBrowserXStrings.getAppLang() == null ? "en" : SBrowserXStrings.getAppLang().toLowerCase(Locale.ROOT));
            switch (l) {
                case "ru": return "Предпросмотр окна обновления";
                case "uk": return "Попередній перегляд вікна оновлення";
                case "de": return "Update-Dialog-Vorschau";
                case "fr": return "Aperçu de la fenêtre de mise à jour";
                case "es": return "Vista previa del diálogo de actualización";
                case "it": return "Anteprima finestra aggiornamento";
                case "pt": return "Prévia da janela de atualização";
                case "pl": return "Podgląd okna aktualizacji";
                case "tr": return "Güncelleme penceresi önizlemesi";
                case "nl": return "Voorbeeld van updatevenster";
                case "ar": return "معاينة نافذة التحديث";
                case "hi": return "अपडेट डायलॉग पूर्वावलोकन";
                case "ja": return "更新ダイアログのプレビュー";
                case "ko": return "업데이트 대화상자 미리보기";
                case "zh": return "更新弹窗预览";
                case "vi": return "Xem trước hộp thoại cập nhật";
                case "sw": return "Hakiki kidirisha cha sasisho";
                case "id": return "Pratinjau dialog pembaruan";
                case "fa": return "پیش‌نمایش پنجره به‌روزرسانی";
                default: return "Preview update dialog";
            }
        }
        if ("__EXT_DL_MIN_SIZE__".equals(titleKey)) {
            return SBrowserXHooks.getExternalDownloaderMinSizeTitle();
        }
        if ("__CUSTOM_SE__".equals(titleKey)) {
            String l = (SBrowserXStrings.getAppLang() == null ? "en" : SBrowserXStrings.getAppLang().toLowerCase(Locale.ROOT));
            switch (l) {
                case "ru": return "Пользоват. поисковая система";
                case "uk": return "Користув. пошукова система";
                case "de": return "Benutzerdefinierte Suchmaschine";
                case "fr": return "Moteur de recherche personnalisé";
                case "es": return "Motor de búsqueda personalizado";
                case "it": return "Motore di ricerca personalizzato";
                case "pt": return "Mecanismo de busca personalizado";
                case "pl": return "Niestandardowa wyszukiwarka";
                case "tr": return "Özel arama motoru";
                case "nl": return "Aangepaste zoekmachine";
                case "ar": return "محرك بحث مخصص";
                case "hi": return "कस्टम खोज इंजन";
                case "ja": return "カスタム検索エンジン";
                case "ko": return "사용자 지정 검색 엔진";
                case "zh": return "自定义搜索引擎";
                case "vi": return "Công cụ tìm kiếm tùy chỉnh";
                case "sw": return "Injini ya utafutaji maalum";
                case "id": return "Mesin pencari kustom";
                case "fa": return "موتور جستجوی سفارشی";
                default: return "Custom search engine";
            }
        }
        if ("__NATIVE_SEARCH_ENGINE__".equals(titleKey)) {
            String l = (SBrowserXStrings.getAppLang() == null ? "en" : SBrowserXStrings.getAppLang().toLowerCase(Locale.ROOT));
            switch (l) {
                case "ru": return "Поисковая система";
                case "uk": return "Пошукова система";
                case "de": return "Suchmaschine";
                case "fr": return "Moteur de recherche";
                case "es": return "Motor de búsqueda";
                case "it": return "Motore di ricerca";
                case "pt": return "Mecanismo de busca";
                case "pl": return "Wyszukiwarka";
                case "tr": return "Arama motoru";
                case "nl": return "Zoekmachine";
                case "ar": return "محرك البحث";
                case "hi": return "खोज इंजन";
                case "ja": return "検索エンジン";
                case "ko": return "검색 엔진";
                case "zh": return "搜索引擎";
                case "vi": return "Công cụ tìm kiếm";
                case "sw": return "Injini ya utafutaji";
                case "id": return "Mesin pencari";
                case "fa": return "موتور جستجو";
                default: return "Search engine";
            }
        }
        if ("__NATIVE_HOMEPAGE__".equals(titleKey)) {
            String l = (SBrowserXStrings.getAppLang() == null ? "en" : SBrowserXStrings.getAppLang().toLowerCase(Locale.ROOT));
            switch (l) {
                case "ru": return "Домашняя страница";
                case "uk": return "Домашня сторінка";
                case "de": return "Startseite";
                case "fr": return "Page d'accueil";
                case "es": return "Página de inicio";
                case "it": return "Pagina iniziale";
                case "pt": return "Página inicial";
                case "pl": return "Strona główna";
                case "tr": return "Ana sayfa";
                case "nl": return "Startpagina";
                case "ar": return "الصفحة الرئيسية";
                case "hi": return "होम पेज";
                case "ja": return "ホームページ";
                case "ko": return "홈 페이지";
                case "zh": return "主页";
                case "vi": return "Trang chủ";
                case "sw": return "Ukurasa wa mwanzo";
                case "id": return "Halaman beranda";
                case "fa": return "صفحه اصلی";
                default: return "Homepage";
            }
        }
        if ("__LOGS__".equals(titleKey)) {
            String lang = SBrowserXStrings.getAppLang();
            if (lang == null) lang = "en";
            switch (lang.toLowerCase(Locale.ROOT)) {
                case "ru": return "Отладка и логи (сохранить / очистить)";
                case "uk": return "Налагодження і логи (зберегти / очистити)";
                case "de": return "Debug und Protokolle (speichern / löschen)";
                case "fr": return "Débogage et journaux (enregistrer / effacer)";
                case "es": return "Depuración y registros (guardar / borrar)";
                case "it": return "Debug e log (salva / cancella)";
                case "pt": return "Depuração e registros (salvar / limpar)";
                case "pl": return "Debugowanie i logi (zapisz / wyczyść)";
                case "tr": return "Hata ayıklama ve günlükler (kaydet / temizle)";
                case "nl": return "Foutopsporing en logboeken (opslaan / wissen)";
                case "ar": return "التصحيح والسجلات (حفظ / مسح)";
                case "hi": return "डीबग और लॉग (सहेजें / साफ़ करें)";
                case "ja": return "デバッグとログ（保存 / 消去）";
                case "ko": return "디버그 및 로그 (저장 / 지우기)";
                case "zh": return "调试与日志（保存 / 清除）";
                case "vi": return "Gỡ lỗi và nhật ký (lưu / xóa)";
                case "sw": return "Utatuzi na kumbukumbu (hifadhi / futa)";
                case "id": return "Debug dan log (simpan / hapus)";
                case "fa": return "اشکال‌زدایی و گزارش‌ها (ذخیره / پاک کردن)";
                default: return "Debug and logs (save / clear)";
            }
        }
        try {
            return SBrowserXStrings.get(titleKey);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean handleSearchItemClick(Activity activity, Object item) {
        if (activity == null || item == null) return false;
        try {
            Method getKey = item.getClass().getMethod("getMPrefKey");
            Object keyObj = getKey.invoke(item);
            if (!(keyObj instanceof String)) return false;
            String key = (String) keyObj;
            if ("pref_contact_us".equals(key) || "about".equals(key)) {
                activity.startActivity(new Intent(activity, SBrowserXAboutActivity.class));
                return true;
            }
            if ("cloud_sync".equals(key)) {
                activity.startActivity(new Intent(activity, SBrowserXBackupActivity.class));
                return true;
            }
            if ("pref_browsing_assist".equals(key)) {
                activity.startActivity(new Intent(activity, SBrowserXBrowsingAssistActivity.class));
                return true;
            }
            if (!key.startsWith(KEY_PREFIX)) return false;

            Entry matched = null;
            for (Entry e : ENTRIES) {
                if (e.key.equals(key)) {
                    matched = e;
                    break;
                }
            }
            if (matched != null) {
                openEntry(activity, matched);
            } else {
                Intent intent = new Intent(activity, SBrowserXSettingsActivity.class);
                intent.putExtra(EXTRA_SCROLL_TO_KEY, key);
                intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                activity.startActivity(intent);
            }
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "handleSearchItemClick failed", t);
            return false;
        }
    }

    private static void openEntry(Activity activity, Entry e) {
        if (activity == null || e == null) return;
        if (e.targetFragmentClass != null) {
            Intent intent = new Intent();
            intent.setClassName(activity.getPackageName(), NATIVE_SETTINGS_ACTIVITY);
            intent.putExtra(EXTRA_SHOW_FRAGMENT, e.targetFragmentClass);
            if (e.targetPrefKey != null && !e.targetPrefKey.isEmpty()) {
                Bundle args = new Bundle();
                args.putString(EXTRA_SCROLL_TO_KEY, e.targetPrefKey);
                intent.putExtra(EXTRA_SHOW_FRAGMENT_ARGS, args);
                intent.putExtra(EXTRA_SCROLL_TO_KEY, e.targetPrefKey);
            }
            activity.startActivity(intent);
            return;
        }
        Class<?> target = e.targetActivity != null ? e.targetActivity : SBrowserXSettingsActivity.class;
        if (target == SBrowserXSettingsActivity.class
                && activity instanceof SBrowserXSettingsActivity) {
            ((SBrowserXSettingsActivity) activity).scrollToAndHighlight(e.key);
            return;
        }
        if (target != SBrowserXSettingsActivity.class) {
            armStandaloneScroll(activity, target.getName(), resolveTitle(e.titleKey), resolveTitle(e.categoryKey));
        }
        Intent intent = new Intent(activity, target);
        intent.putExtra(EXTRA_SCROLL_TO_KEY, e.key);
        if (target == SBrowserXSettingsActivity.class) {
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        }
        activity.startActivity(intent);
    }

    private static void armStandaloneScroll(Activity host, String targetClassName,
                                            String targetTitle, String targetCategory) {
        if (host == null || targetClassName == null || targetTitle == null || targetTitle.isEmpty()) {
            return;
        }
        sPendingStandaloneClass = targetClassName;
        sPendingStandaloneTitle = targetTitle;
        sPendingStandaloneCategory = targetCategory;
        if (sLifecycleRegistered) return;
        try {
            android.app.Application app = host.getApplication();
            if (app == null) return;
            sLifecycleRegistered = true;
            app.registerActivityLifecycleCallbacks(new android.app.Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity a, Bundle b) {}
                @Override public void onActivityStarted(Activity a) {}
                @Override public void onActivityPaused(Activity a) {}
                @Override public void onActivityStopped(Activity a) {}
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
                @Override public void onActivityDestroyed(Activity a) {}

                @Override
                public void onActivityResumed(final Activity a) {
                    if (a == null) return;
                    final String wantClass = sPendingStandaloneClass;
                    if (wantClass == null || !wantClass.equals(a.getClass().getName())) return;
                    final String wantTitle = sPendingStandaloneTitle;
                    final String wantCat = sPendingStandaloneCategory;
                    sPendingStandaloneClass = null;
                    sPendingStandaloneTitle = null;
                    sPendingStandaloneCategory = null;
                    if (wantTitle == null || wantTitle.isEmpty()) return;
                    final android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());
                    h.postDelayed(() -> scrollStandaloneActivityToTitle(a, wantTitle, wantCat, h, 0), 220L);
                }
            });
        } catch (Throwable ignored) {}
    }

    private static void scrollStandaloneActivityToTitle(final Activity a, final String title,
                                                        final String category, final android.os.Handler h,
                                                        final int attempt) {
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        try {
            View decor = a.getWindow() != null ? a.getWindow().getDecorView() : null;
            if (decor == null) return;
            final ScrollView scroll = findFirstScrollView(decor);
            if (scroll == null || scroll.getHeight() == 0) {
                if (attempt < 5) {
                    h.postDelayed(() -> scrollStandaloneActivityToTitle(a, title, category, h, attempt + 1), 160L);
                }
                return;
            }
            TextView match = findMatchingTextView(scroll, title, true);
            if (match == null) {
                match = findMatchingTextView(scroll, title, false);
            }
            if (match == null && category != null && !category.isEmpty() && !category.equals(title)) {
                match = findMatchingTextView(scroll, category, true);
            }
            if (match == null) {
                if (attempt < 3) {
                    h.postDelayed(() -> scrollStandaloneActivityToTitle(a, title, category, h, attempt + 1), 180L);
                }
                return;
            }

            // Pick the row container (a direct child inside a card or the TextView parent)
            final View highlightTarget = pickRowContainer(match, scroll);
            int[] sLoc = new int[2];
            int[] tLoc = new int[2];
            scroll.getLocationInWindow(sLoc);
            highlightTarget.getLocationInWindow(tLoc);
            int targetTopInScroll = scroll.getScrollY() + (tLoc[1] - sLoc[1]);
            int targetCenterY = targetTopInScroll + highlightTarget.getHeight() / 2;
            int destY = Math.max(0, targetCenterY - scroll.getHeight() / 2);
            scroll.smoothScrollTo(0, destY);

            h.postDelayed(() -> flashRowHighlight(a, highlightTarget), 240L);
        } catch (Throwable ignored) {}
    }

    private static ScrollView findFirstScrollView(View v) {
        if (v instanceof ScrollView) return (ScrollView) v;
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                ScrollView r = findFirstScrollView(vg.getChildAt(i));
                if (r != null) return r;
            }
        }
        return null;
    }

    private static TextView findMatchingTextView(View v, String target, boolean exact) {
        if (v == null || v.getVisibility() != View.VISIBLE) return null;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null && cs.length() > 0) {
                String txt = cs.toString().replace("●", "").trim().toLowerCase(Locale.ROOT);
                String q = target.replace("●", "").trim().toLowerCase(Locale.ROOT);
                if (!q.isEmpty()) {
                    if (exact ? txt.equals(q) : txt.contains(q)) {
                        return (TextView) v;
                    }
                }
            }
            return null;
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                TextView r = findMatchingTextView(vg.getChildAt(i), target, exact);
                if (r != null) return r;
            }
        }
        return null;
    }

    private static View pickRowContainer(View tv, View stopAt) {
        View cur = tv;
        while (cur.getParent() instanceof View && cur.getParent() != stopAt) {
            View parent = (View) cur.getParent();
            if (parent.getHeight() > 0 && parent.getHeight() < stopAt.getHeight() / 2
                    && !(parent.getParent() == stopAt)) {
                cur = parent;
                // Stop at the first clickable row or card-level row (not the full card)
                if (cur.isClickable() || cur.getHeight() >= dp(tv.getContext(), 44)) {
                    break;
                }
            } else {
                break;
            }
        }
        return cur;
    }

    private static void flashRowHighlight(Activity a, final View row) {
        if (row == null) return;
        try {
            final android.graphics.drawable.Drawable origBg = row.getBackground();
            boolean night = false;
            try { night = SBrowserXHooks.isBrowserNightMode(a); } catch (Throwable ignored) {}
            final int flashColor = night ? 0x38FFFFFF : 0x26000000;
            final android.graphics.drawable.ColorDrawable overlay =
                    new android.graphics.drawable.ColorDrawable(flashColor);
            if (origBg != null) {
                android.graphics.drawable.LayerDrawable ld =
                        new android.graphics.drawable.LayerDrawable(
                                new android.graphics.drawable.Drawable[] { origBg, overlay });
                row.setBackground(ld);
            } else {
                row.setBackground(overlay);
            }
            android.animation.ValueAnimator anim = android.animation.ValueAnimator.ofInt(255, 0);
            anim.setStartDelay(220L);
            anim.setDuration(480L);
            anim.addUpdateListener(va -> {
                try {
                    overlay.setAlpha((Integer) va.getAnimatedValue());
                } catch (Throwable ignored) {}
            });
            anim.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator animation) {
                    try {
                        row.setBackground(origBg);
                    } catch (Throwable ignored) {}
                }
            });
            anim.start();
        } catch (Throwable ignored) {}
    }

    private static List<String> loadRecentSearches(Context ctx) {
        List<String> out = new ArrayList<>();
        try {
            SharedPreferences sp = ctx.getSharedPreferences(SBrowserXPrefs.PREFS_NAME, Context.MODE_PRIVATE);
            String raw = sp.getString(PREF_RECENT_SEARCHES, "");
            if (raw != null && !raw.isEmpty()) {
                for (String s : raw.split(RECENT_SEP)) {
                    String trimmed = s.trim();
                    if (!trimmed.isEmpty() && !out.contains(trimmed)) {
                        out.add(trimmed);
                    }
                }
            }
        } catch (Throwable ignored) {}
        return out;
    }

    private static void saveRecentSearch(Context ctx, String query) {
        if (query == null) return;
        String q = query.trim();
        if (q.length() < 2) return;
        try {
            List<String> list = loadRecentSearches(ctx);
            list.remove(q);
            list.add(0, q);
            while (list.size() > MAX_RECENT) {
                list.remove(list.size() - 1);
            }
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(RECENT_SEP);
                sb.append(list.get(i));
            }
            ctx.getSharedPreferences(SBrowserXPrefs.PREFS_NAME, Context.MODE_PRIVATE)
                    .edit().putString(PREF_RECENT_SEARCHES, sb.toString()).apply();
        } catch (Throwable ignored) {}
    }

    private static void removeRecentSearch(Context ctx, String query) {
        try {
            List<String> list = loadRecentSearches(ctx);
            list.remove(query);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(RECENT_SEP);
                sb.append(list.get(i));
            }
            ctx.getSharedPreferences(SBrowserXPrefs.PREFS_NAME, Context.MODE_PRIVATE)
                    .edit().putString(PREF_RECENT_SEARCHES, sb.toString()).apply();
        } catch (Throwable ignored) {}
    }

    private static void clearRecentSearches(Context ctx) {
        try {
            ctx.getSharedPreferences(SBrowserXPrefs.PREFS_NAME, Context.MODE_PRIVATE)
                    .edit().remove(PREF_RECENT_SEARCHES).apply();
        } catch (Throwable ignored) {}
    }

    private static int dp(Context ctx, float v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }

    private static CharSequence highlightQuery(String text, String query, int accentColor) {
        if (text == null || query == null || query.isEmpty()) return text;
        String lowerText = text.toLowerCase(Locale.ROOT);
        String lowerQ = query.toLowerCase(Locale.ROOT);
        int idx = lowerText.indexOf(lowerQ);
        if (idx < 0) return text;
        SpannableString span = new SpannableString(text);
        while (idx >= 0) {
            span.setSpan(new ForegroundColorSpan(accentColor), idx, idx + lowerQ.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            idx = lowerText.indexOf(lowerQ, idx + lowerQ.length());
        }
        return span;
    }

    /**
     * Opens an in-place full-screen One UI 8 search overlay directly inside the Hub,
     * matching Samsung's native settings search layout (bottom rounded search bar,
     * recent searches card, blue substring highlights) without redirecting back to
     * root SettingsActivity.
     */
    public static void showHubSearchDialog(final Activity act) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        try {
            final boolean night = SBrowserXHooks.isBrowserNightMode(act);
            final boolean amoled = night && SBrowserXPrefs.isAmoledBlackEnabled(act);
            final int bgColor = amoled ? 0xFF000000 : (night ? 0xFF0D0D10 : 0xFFF2F2F7);
            final int cardColor = amoled ? 0xFF121216 : (night ? 0xFF1C1C22 : 0xFFFFFFFF);
            final int barColor = amoled ? 0xFF18181D : (night ? 0xFF25252D : 0xFFFFFFFF);
            final int textPrimary = night ? 0xFFF3F4F6 : 0xFF111827;
            final int textSecondary = night ? 0xFF9CA3AF : 0xFF6B7280;
            final int dividerColor = night ? 0xFF2D2D36 : 0xFFE5E7EB;
            final int chipColor = night ? 0xFF2A2A33 : 0xFFE5E7EB;
            final int accentBlue = 0xFF387AFF;

            final String langRaw = SBrowserXStrings.getAppLang();
            final String lang = langRaw == null ? "en" : langRaw.toLowerCase(Locale.ROOT);
            final String searchTitle;
            final String recentTitle;
            final String clearAllText;
            final String noResultsText;
            switch (lang) {
                case "ru":
                    searchTitle = "Поиск"; recentTitle = "Последние запросы";
                    clearAllText = "Очистить все"; noResultsText = "Ничего не найдено"; break;
                case "uk":
                    searchTitle = "Пошук"; recentTitle = "Останні запити";
                    clearAllText = "Очистити все"; noResultsText = "Нічого не знайдено"; break;
                case "de":
                    searchTitle = "Suchen"; recentTitle = "Letzte Suchanfragen";
                    clearAllText = "Alle löschen"; noResultsText = "Keine Ergebnisse gefunden"; break;
                case "fr":
                    searchTitle = "Rechercher"; recentTitle = "Recherches récentes";
                    clearAllText = "Tout effacer"; noResultsText = "Aucun résultat trouvé"; break;
                case "es":
                    searchTitle = "Buscar"; recentTitle = "Búsquedas recientes";
                    clearAllText = "Borrar todo"; noResultsText = "No se encontraron resultados"; break;
                case "it":
                    searchTitle = "Cerca"; recentTitle = "Ricerche recenti";
                    clearAllText = "Cancella tutto"; noResultsText = "Nessun risultato trovato"; break;
                case "pt":
                    searchTitle = "Pesquisar"; recentTitle = "Pesquisas recentes";
                    clearAllText = "Limpar tudo"; noResultsText = "Nenhum resultado encontrado"; break;
                case "pl":
                    searchTitle = "Szukaj"; recentTitle = "Ostatnie wyszukiwania";
                    clearAllText = "Wyczyść wszystko"; noResultsText = "Nie znaleziono wyników"; break;
                case "tr":
                    searchTitle = "Ara"; recentTitle = "Son aramalar";
                    clearAllText = "Tümünü temizle"; noResultsText = "Sonuç bulunamadı"; break;
                case "nl":
                    searchTitle = "Zoeken"; recentTitle = "Recente zoekopdrachten";
                    clearAllText = "Alles wissen"; noResultsText = "Geen resultaten gevonden"; break;
                case "ar":
                    searchTitle = "بحث"; recentTitle = "عمليات البحث الأخيرة";
                    clearAllText = "مسح الكل"; noResultsText = "لم يتم العثور على نتائج"; break;
                case "hi":
                    searchTitle = "खोजें"; recentTitle = "हाल की खोजें";
                    clearAllText = "सभी साफ़ करें"; noResultsText = "कोई परिणाम नहीं मिला"; break;
                case "ja":
                    searchTitle = "検索"; recentTitle = "最近の検索";
                    clearAllText = "すべて削除"; noResultsText = "結果が見つかりません"; break;
                case "ko":
                    searchTitle = "검색"; recentTitle = "최근 검색";
                    clearAllText = "모두 지우기"; noResultsText = "결과를 찾을 수 없습니다"; break;
                case "zh":
                    searchTitle = "搜索"; recentTitle = "最近搜索";
                    clearAllText = "全部清除"; noResultsText = "未找到结果"; break;
                case "vi":
                    searchTitle = "Tìm kiếm"; recentTitle = "Tìm kiếm gần đây";
                    clearAllText = "Xóa tất cả"; noResultsText = "Không tìm thấy kết quả"; break;
                case "sw":
                    searchTitle = "Tafuta"; recentTitle = "Utafutaji wa hivi karibuni";
                    clearAllText = "Futa yote"; noResultsText = "Hakuna matokeo yaliyopatikana"; break;
                case "id":
                    searchTitle = "Cari"; recentTitle = "Pencarian terbaru";
                    clearAllText = "Hapus semua"; noResultsText = "Tidak ada hasil yang ditemukan"; break;
                case "fa":
                    searchTitle = "جستجو"; recentTitle = "جستجوهای اخیر";
                    clearAllText = "پاک کردن همه"; noResultsText = "نتیجه‌ای یافت نشد"; break;
                default:
                    searchTitle = "Search"; recentTitle = "Recent searches";
                    clearAllText = "Clear all"; noResultsText = "No results found"; break;
            }

            final Dialog dialog = new Dialog(act, android.R.style.Theme_DeviceDefault_NoActionBar);
            final Window win = dialog.getWindow();
            if (win != null) {
                win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                win.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(bgColor));
                win.setStatusBarColor(bgColor);
                win.setNavigationBarColor(bgColor);
                win.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
                        | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
                win.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                win.setWindowAnimations(android.R.style.Animation_Dialog);
            }

            // Root container with vertical layout: header, scroll content, bottom search bar
            final LinearLayout root = new LinearLayout(act);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(bgColor);

            int statusPad = 0;
            int resId = act.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (resId > 0) statusPad = act.getResources().getDimensionPixelSize(resId);
            if (statusPad <= 0) statusPad = dp(act, 28);

            // Top bar: '<' back button + title
            LinearLayout topBar = new LinearLayout(act);
            topBar.setOrientation(LinearLayout.HORIZONTAL);
            topBar.setGravity(Gravity.CENTER_VERTICAL);
            topBar.setBackgroundColor(bgColor);
            topBar.setPadding(dp(act, 12), statusPad + dp(act, 10), dp(act, 16), dp(act, 12));

            ImageView backBtn = new ImageView(act);
            backBtn.setImageDrawable(SBrowserXSettingsActivity.createOneUiBackChevron(
                    act.getResources().getDisplayMetrics().density, textPrimary));
            backBtn.setScaleType(ImageView.ScaleType.FIT_XY);
            TypedValue bRipple = new TypedValue();
            act.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, bRipple, true);
            if (bRipple.resourceId != 0) backBtn.setBackgroundResource(bRipple.resourceId);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(act, 36), dp(act, 36));
            blp.rightMargin = dp(act, 8);
            backBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });
            topBar.addView(backBtn, blp);

            // Match native One UI 8 search (90238.mp4): only the thin '<' chevron in top bar
            root.addView(topBar);

            // Scrollable middle area
            final ScrollView scroll = new ScrollView(act);
            scroll.setFillViewport(true);
            final LinearLayout content = new LinearLayout(act);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(dp(act, 16), dp(act, 6), dp(act, 16), dp(act, 16));
            scroll.addView(content);
            root.addView(scroll, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            // Bottom floating rounded search bar (One UI 8 style)
            int navPad = 0;
            int navResId = act.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
            if (navResId > 0) navPad = act.getResources().getDimensionPixelSize(navResId);
            if (navPad <= 0) navPad = dp(act, 16);

            LinearLayout barOuter = new LinearLayout(act);
            barOuter.setOrientation(LinearLayout.HORIZONTAL);
            barOuter.setGravity(Gravity.CENTER_VERTICAL);
            barOuter.setBackgroundColor(bgColor);
            barOuter.setPadding(dp(act, 16), dp(act, 10), dp(act, 16), navPad + dp(act, 10));

            LinearLayout barBox = new LinearLayout(act);
            barBox.setOrientation(LinearLayout.HORIZONTAL);
            barBox.setGravity(Gravity.CENTER_VERTICAL);
            GradientDrawable barBg = new GradientDrawable();
            barBg.setColor(barColor);
            barBg.setCornerRadius(dp(act, 28));
            barBg.setStroke(Math.max(1, dp(act, 0.8f)), night ? 0x33FFFFFF : 0x1A000000);
            barBox.setBackground(barBg);
            barBox.setElevation(dp(act, 4));
            barBox.setPadding(dp(act, 18), dp(act, 4), dp(act, 10), dp(act, 4));

            final EditText input = new EditText(act);
            input.setHint(searchTitle);
            input.setHintTextColor(textSecondary);
            input.setTextColor(textPrimary);
            input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
            input.setBackground(null);
            input.setSingleLine(true);
            input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
            barBox.addView(input, new LinearLayout.LayoutParams(
                    0, dp(act, 44), 1f));

            final TextView clearBtn = new TextView(act);
            clearBtn.setText("\u00D7");
            clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            clearBtn.setTextColor(textSecondary);
            clearBtn.setGravity(Gravity.CENTER);
            clearBtn.setVisibility(View.GONE);
            clearBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    input.setText("");
                }
            });
            barBox.addView(clearBtn, new LinearLayout.LayoutParams(dp(act, 36), dp(act, 36)));

            barOuter.addView(barBox, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            root.addView(barOuter);

            // Render helper
            final Runnable[] renderRef = new Runnable[1];
            renderRef[0] = new Runnable() {
                @Override
                public void run() {
                    content.removeAllViews();
                    final String q = input.getText() != null ? input.getText().toString().trim() : "";
                    final String qLower = q.toLowerCase(Locale.ROOT);
                    clearBtn.setVisibility(q.isEmpty() ? View.GONE : View.VISIBLE);

                    // Recent searches card when query is empty
                    if (q.isEmpty()) {
                        List<String> recent = loadRecentSearches(act);
                        if (!recent.isEmpty()) {
                            LinearLayout recentCard = new LinearLayout(act);
                            recentCard.setOrientation(LinearLayout.VERTICAL);
                            GradientDrawable rbg = new GradientDrawable();
                            rbg.setColor(cardColor);
                            rbg.setCornerRadius(dp(act, 26));
                            recentCard.setBackground(rbg);
                            recentCard.setPadding(dp(act, 18), dp(act, 14), dp(act, 18), dp(act, 14));

                            LinearLayout rHeader = new LinearLayout(act);
                            rHeader.setOrientation(LinearLayout.HORIZONTAL);
                            rHeader.setGravity(Gravity.CENTER_VERTICAL);
                            TextView rTitle = new TextView(act);
                            rTitle.setText(recentTitle);
                            rTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                            rTitle.setTextColor(textSecondary);
                            rHeader.addView(rTitle, new LinearLayout.LayoutParams(
                                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                            TextView clearAll = new TextView(act);
                            clearAll.setText(clearAllText);
                            clearAll.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                            clearAll.setTypeface(null, Typeface.BOLD);
                            clearAll.setTextColor(accentBlue);
                            clearAll.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    clearRecentSearches(act);
                                    renderRef[0].run();
                                }
                            });
                            rHeader.addView(clearAll);
                            recentCard.addView(rHeader);

                            HorizontalScrollView hsv = new HorizontalScrollView(act);
                            hsv.setHorizontalScrollBarEnabled(false);
                            LinearLayout chipRow = new LinearLayout(act);
                            chipRow.setOrientation(LinearLayout.HORIZONTAL);
                            chipRow.setPadding(0, dp(act, 10), 0, 0);

                            for (final String term : recent) {
                                LinearLayout chip = new LinearLayout(act);
                                chip.setOrientation(LinearLayout.HORIZONTAL);
                                chip.setGravity(Gravity.CENTER_VERTICAL);
                                GradientDrawable cbg = new GradientDrawable();
                                cbg.setColor(chipColor);
                                cbg.setCornerRadius(dp(act, 18));
                                chip.setBackground(cbg);
                                chip.setPadding(dp(act, 12), dp(act, 6), dp(act, 8), dp(act, 6));

                                TextView ct = new TextView(act);
                                ct.setText(term);
                                ct.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                                ct.setTextColor(textPrimary);
                                ct.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        input.setText(term);
                                        input.setSelection(term.length());
                                    }
                                });
                                chip.addView(ct);

                                TextView cx = new TextView(act);
                                cx.setText(" \u00D7");
                                cx.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
                                cx.setTextColor(textSecondary);
                                cx.setPadding(dp(act, 4), 0, dp(act, 2), 0);
                                cx.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        removeRecentSearch(act, term);
                                        renderRef[0].run();
                                    }
                                });
                                chip.addView(cx);

                                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                clp.rightMargin = dp(act, 8);
                                chipRow.addView(chip, clp);
                            }
                            hsv.addView(chipRow);
                            recentCard.addView(hsv);

                            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                            rlp.bottomMargin = dp(act, 14);
                            content.addView(recentCard, rlp);
                        }
                    }

                    // Match native One UI 8 search: do NOT dump all settings on empty query
                    if (q.isEmpty()) {
                        return;
                    }

                    // Filter entries
                    List<Entry> matches = new ArrayList<>();
                    for (Entry e : ENTRIES) {
                        if (!SBrowserXHooks.isTestBuild()
                                && ("sbx_srch_test_lang".equals(e.key) || "sbx_srch_update_preview".equals(e.key))) {
                            continue;
                        }
                        String t = resolveTitle(e.titleKey);
                        String c = resolveTitle(e.categoryKey);
                        if (t == null) t = "";
                        if (c == null) c = "";
                        if (qLower.isEmpty()
                                || t.toLowerCase(Locale.ROOT).contains(qLower)
                                || c.toLowerCase(Locale.ROOT).contains(qLower)
                                || e.engKeywords.toLowerCase(Locale.ROOT).contains(qLower)) {
                            matches.add(e);
                        }
                    }

                    if (matches.isEmpty()) {
                        FrameLayout emptyWrap = new FrameLayout(act);
                        TextView emptyTv = new TextView(act);
                        emptyTv.setText(noResultsText);
                        emptyTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
                        emptyTv.setTextColor(textSecondary);
                        emptyTv.setGravity(Gravity.CENTER);
                        FrameLayout.LayoutParams elp = new FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                                Gravity.CENTER);
                        elp.topMargin = dp(act, 64);
                        emptyWrap.addView(emptyTv, elp);
                        content.addView(emptyWrap);
                        return;
                    }

                    LinearLayout resultsCard = new LinearLayout(act);
                    resultsCard.setOrientation(LinearLayout.VERTICAL);
                    GradientDrawable resBg = new GradientDrawable();
                    resBg.setColor(cardColor);
                    resBg.setCornerRadius(dp(act, 26));
                    resultsCard.setBackground(resBg);

                    for (int i = 0; i < matches.size(); i++) {
                        final Entry e = matches.get(i);
                        if (i > 0) {
                            View div = new View(act);
                            div.setBackgroundColor(dividerColor);
                            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(act, 0.5f)));
                            dlp.leftMargin = dp(act, 20);
                            dlp.rightMargin = dp(act, 20);
                            resultsCard.addView(div, dlp);
                        }
                        LinearLayout row = new LinearLayout(act);
                        row.setOrientation(LinearLayout.VERTICAL);
                        row.setPadding(dp(act, 20), dp(act, 14), dp(act, 20), dp(act, 14));
                        TypedValue out = new TypedValue();
                        act.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, out, true);
                        if (out.resourceId != 0) row.setBackgroundResource(out.resourceId);

                        String t = resolveTitle(e.titleKey);
                        String c = resolveTitle(e.categoryKey);
                        if (t == null || t.isEmpty()) t = e.engKeywords;
                        if (c == null || c.isEmpty()) c = "SBrowserX";

                        TextView tView = new TextView(act);
                        tView.setText(highlightQuery(t, q, accentBlue));
                        tView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
                        tView.setTextColor(textPrimary);
                        row.addView(tView);

                        TextView cView = new TextView(act);
                        cView.setText(highlightQuery(c, q, accentBlue));
                        cView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                        cView.setTextColor(textSecondary);
                        cView.setPadding(0, dp(act, 2), 0, 0);
                        row.addView(cView);

                        row.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (!q.isEmpty()) {
                                    saveRecentSearch(act, q);
                                }
                                hideKeyboard(act, input);
                                dialog.dismiss();
                                openEntry(act, e);
                            }
                        });
                        resultsCard.addView(row);
                    }
                    content.addView(resultsCard);
                }
            };

            input.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) {
                    renderRef[0].run();
                }
            });

            input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
                @Override
                public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                    if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                        String q = input.getText() != null ? input.getText().toString().trim() : "";
                        if (!q.isEmpty()) {
                            saveRecentSearch(act, q);
                        }
                        hideKeyboard(act, input);
                        return true;
                    }
                    return false;
                }
            });

            dialog.setContentView(root);
            renderRef[0].run();
            dialog.show();
            input.requestFocus();
        } catch (Throwable t) {
            Log.w(TAG, "showHubSearchDialog failed", t);
        }
    }

    private static void hideKeyboard(Context ctx, View v) {
        try {
            InputMethodManager imm = (InputMethodManager) ctx.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null && v != null) {
                imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
            }
        } catch (Throwable ignored) {}
    }
}
