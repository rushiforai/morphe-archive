package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.content.SharedPreferences;
import android.preference.Preference;
import android.preference.PreferenceFragment;
import android.preference.PreferenceGroup;
import android.preference.PreferenceManager;
import android.preference.PreferenceScreen;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Locale;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.StringSetting;
import app.morphe.extension.shared.settings.preference.SeekBarPreference;

/**
 * Centralized exportable Morphe settings and preference-fragment lifecycle hooks for all
 * YouTube add-on patches.
 * Every patch has a master toggle (when OFF, the patch performs zero work / passes through
 * untouched) plus per-feature customization settings with parent Availability dependencies.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class YouTubeAddonSettings {

    public static final String RESET_KEY_TSB = "morphe_yt_tsb_reset";
    public static final String RESET_KEY_FULLSCREEN_BLACK_BAR = "morphe_yt_fullscreen_black_bar_reset";
    public static final String RESET_KEY_SCROLL_TOOLBAR = "morphe_yt_scroll_toolbar_reset";
    public static final String RESET_KEY_TABLET_WATCH = "morphe_yt_tablet_watch_reset";
    public static final String RESET_KEY_UNIFIED_MENUS = "morphe_yt_unified_menus_reset";
    public static final String RESET_KEY_NAV_ICON_SHADOW = "morphe_yt_nav_icon_shadow_reset";
    public static final String RESET_KEY_NAV_LAYOUT = "morphe_yt_nav_layout_reset";
    public static final String RESET_KEY_ASPECT_RATIO = "morphe_yt_aspect_ratio_reset";
    public static final String RESET_KEY_FULLSCREEN_LAYOUT = "morphe_yt_fullscreen_layout_reset";

    static final int NAV_LAYOUT_SPACING_MIN_DP = 1;
    static final int NAV_LAYOUT_SPACING_MAX_DP = 96;
    static final int NAV_LAYOUT_MARGIN_MIN_DP = 0;
    static final int NAV_LAYOUT_MARGIN_MAX_DP = 720;
    static final int NAV_LAYOUT_MARGIN_STEP_DP = 2;
    static final int NAV_LAYOUT_MINIPLAYER_GAP_MIN_DP = 0;
    static final int NAV_LAYOUT_MINIPLAYER_GAP_MAX_DP = 32;
    static final int NAV_LAYOUT_MINIPLAYER_MIN_W_MIN_DP = 180;
    static final int NAV_LAYOUT_MINIPLAYER_MIN_W_MAX_DP = 480;
    static final int NAV_LAYOUT_MINIPLAYER_MIN_W_STEP_DP = 10;

    private static final int TSB_EXTRA_TOP_PADDING_MIN_DP = 0;
    private static final int TSB_EXTRA_TOP_PADDING_MAX_DP = 24;
    private static final int NAV_ICON_SHADOW_RADIUS_MIN_DP = 1;
    private static final int NAV_ICON_SHADOW_RADIUS_MAX_DP = 8;
    private static final int NAV_ICON_SHADOW_OPACITY_MIN = 20;
    private static final int NAV_ICON_SHADOW_OPACITY_MAX = 100;
    private static final int NAV_ICON_SHADOW_OPACITY_STEP = 5;
    private static final int ASPECT_RATIO_MAX_HEIGHT_MIN = 35;
    private static final int ASPECT_RATIO_MAX_HEIGHT_MAX = 75;
    private static final int ASPECT_RATIO_MAX_HEIGHT_STEP = 5;
    private static final int FULLSCREEN_LAYOUT_GAP_MIN_DP = 2;
    private static final int FULLSCREEN_LAYOUT_GAP_MAX_DP = 24;
    private static final int FULLSCREEN_LAYOUT_GAP_STEP = 2;
    private static final int SEEK_BAR_STEP = 1;

    private static boolean seekBarsRegistered;
    private static boolean prefListenerRegistered;
    private static WeakReference<PreferenceFragment> initializingFragmentRef = new WeakReference<>(null);

    private YouTubeAddonSettings() {
    }

    // -------------------------------------------------------------------------
    // 1. Glass navigation bar blur (Navigation -> Navigation bar)
    // -------------------------------------------------------------------------
    public static final BooleanSetting GLASS_BLUR_ENABLED =
            new BooleanSetting("morphe_yt_glass_blur_enabled", false, false);
    // -1 = App default, 0 = Off (clear glass), 1..60 = custom blur radius in dp
    public static final IntegerSetting GLASS_BLUR_DP =
            new IntegerSetting("morphe_yt_glass_blur_dp", -1, false, Setting.parent(GLASS_BLUR_ENABLED));
    public static final BooleanSetting GLASS_HIDE_SHADOW =
            new BooleanSetting("morphe_yt_glass_hide_shadow", true, false, Setting.parent(GLASS_BLUR_ENABLED));

    // -------------------------------------------------------------------------
    // 2. Transparent status bar (YouTube) (Appearance)
    // -------------------------------------------------------------------------
    public static final BooleanSetting TSB_ENABLED =
            new BooleanSetting("morphe_yt_tsb_enabled", false, true);
    public static final BooleanSetting TSB_TRANSPARENT_TOP_BAR =
            new BooleanSetting("morphe_yt_tsb_transparent_top_bar", true, false, Setting.parent(TSB_ENABLED));
    public static final BooleanSetting TSB_TRANSPARENT_SHORTS =
            new BooleanSetting("morphe_yt_tsb_transparent_shorts", true, false, Setting.parent(TSB_ENABLED));
    public static final BooleanSetting TSB_SUPPRESS_SCRIMS =
            new BooleanSetting("morphe_yt_tsb_suppress_scrims", true, false, Setting.parent(TSB_ENABLED));
    public static final BooleanSetting TSB_SEARCH_SAFE_PADDING =
            new BooleanSetting("morphe_yt_tsb_search_safe_padding", true, false, Setting.parent(TSB_ENABLED));
    public static final IntegerSetting TSB_EXTRA_TOP_PADDING_DP =
            new IntegerSetting("morphe_yt_tsb_extra_top_padding_dp", 0, false, Setting.parent(TSB_ENABLED));

    // -------------------------------------------------------------------------
    // 3. Remove top black bar (Player -> Fullscreen)
    // -------------------------------------------------------------------------
    public static final BooleanSetting FULLSCREEN_BLACK_BAR_ENABLED =
            new BooleanSetting("morphe_yt_fullscreen_black_bar_enabled", false, false);
    public static final BooleanSetting FULLSCREEN_PORTRAIT_ONLY =
            new BooleanSetting("morphe_yt_fullscreen_portrait_only", false, false,
                    Setting.parent(FULLSCREEN_BLACK_BAR_ENABLED));
    public static final BooleanSetting FULLSCREEN_COLLAPSE_SCRIM =
            new BooleanSetting("morphe_yt_fullscreen_collapse_scrim", true, false,
                    Setting.parent(FULLSCREEN_BLACK_BAR_ENABLED));
    // "ALWAYS" or "SHORT_EDGES"
    public static final StringSetting FULLSCREEN_CUTOUT_MODE =
            new StringSetting("morphe_yt_fullscreen_cutout_mode", "ALWAYS", false,
                    Setting.parent(FULLSCREEN_BLACK_BAR_ENABLED));

    // -------------------------------------------------------------------------
    // 4. Scroll away home toolbar (Navigation)
    // -------------------------------------------------------------------------
    public static final BooleanSetting SCROLL_TOOLBAR_ENABLED =
            new BooleanSetting("morphe_yt_scroll_toolbar_enabled", false, false);
    // "SCROLL_ONLY", "ENTER_ALWAYS", "ENTER_ALWAYS_SNAP"
    public static final StringSetting SCROLL_TOOLBAR_MODE =
            new StringSetting("morphe_yt_scroll_toolbar_mode", "SCROLL_ONLY", false,
                    Setting.parent(SCROLL_TOOLBAR_ENABLED));
    public static final BooleanSetting SCROLL_CHIP_BAR =
            new BooleanSetting("morphe_yt_scroll_chip_bar", true, false,
                    Setting.parent(SCROLL_TOOLBAR_ENABLED));
    public static final BooleanSetting SCROLL_SUBPAGES =
            new BooleanSetting("morphe_yt_scroll_subpages", true, false,
                    Setting.parent(SCROLL_TOOLBAR_ENABLED));
    public static final BooleanSetting SCROLL_PAUSE_IN_SEARCH =
            new BooleanSetting("morphe_yt_scroll_pause_in_search", true, false,
                    Setting.parent(SCROLL_TOOLBAR_ENABLED));

    // -------------------------------------------------------------------------
    // 5. Tablet landscape watch layout (Player)
    // -------------------------------------------------------------------------
    public static final BooleanSetting TABLET_WATCH_ENABLED =
            new BooleanSetting("morphe_yt_tablet_watch_enabled", false, false);
    public static final BooleanSetting TABLET_WATCH_AUTO_OPEN_COMMENTS =
            new BooleanSetting("morphe_yt_tablet_watch_auto_open_comments", true, false,
                    Setting.parent(TABLET_WATCH_ENABLED));
    public static final BooleanSetting TABLET_WATCH_SHOW_COMMENT_PILL =
            new BooleanSetting("morphe_yt_tablet_watch_show_comment_pill", true, false,
                    Setting.parent(TABLET_WATCH_ENABLED));
    public static final BooleanSetting TABLET_WATCH_HIDE_COMMENTS_HEADER =
            new BooleanSetting("morphe_yt_tablet_watch_hide_comments_header", true, false,
                    Setting.parent(TABLET_WATCH_ENABLED));
    public static final BooleanSetting TABLET_WATCH_COLLAPSE_COMPOSER =
            new BooleanSetting("morphe_yt_tablet_watch_collapse_composer", true, false,
                    Setting.parent(TABLET_WATCH_ENABLED));
    public static final BooleanSetting TABLET_WATCH_UNIFIED_SCROLL =
            new BooleanSetting("morphe_yt_tablet_watch_unified_scroll", true, false,
                    Setting.parent(TABLET_WATCH_ENABLED));

    // -------------------------------------------------------------------------
    // 7. Unified menus (Player)
    // -------------------------------------------------------------------------
    public static final BooleanSetting UNIFIED_MENUS_ENABLED =
            new BooleanSetting("morphe_yt_unified_menus_enabled", false, false);
    public static final BooleanSetting UNIFIED_MENUS_INCLUDE_PLAYER =
            new BooleanSetting("morphe_yt_unified_menus_include_player", true, false,
                    Setting.parent(UNIFIED_MENUS_ENABLED));
    public static final BooleanSetting UNIFIED_MENUS_FLATTEN_MORE =
            new BooleanSetting("morphe_yt_unified_menus_flatten_more", true, false,
                    Setting.parent(UNIFIED_MENUS_ENABLED));
    public static final BooleanSetting UNIFIED_MENUS_UNIFY_PLAYER_GEAR =
            new BooleanSetting("morphe_yt_unified_menus_unify_player_gear", false, false,
                    Setting.parent(UNIFIED_MENUS_ENABLED));
    public static final BooleanSetting UNIFIED_MENUS_HIDE_PLAYER_GEAR =
            new BooleanSetting("morphe_yt_unified_menus_hide_player_gear", false, false,
                    Setting.parent(UNIFIED_MENUS_ENABLED));
    // "ACTIONS_FIRST" or "PLAYER_FIRST"
    public static final StringSetting UNIFIED_MENUS_SECTION_ORDER =
            new StringSetting("morphe_yt_unified_menus_section_order", "ACTIONS_FIRST", false,
                    Setting.parent(UNIFIED_MENUS_ENABLED));

    // -------------------------------------------------------------------------
    // 10. Tablet video action bar layout (Player -> next to Video action bar layout)
    // -------------------------------------------------------------------------
    public static final BooleanSetting TABLET_ACTION_BAR_ENABLED =
            new BooleanSetting("morphe_yt_tablet_action_bar_enabled", false, true);

    // -------------------------------------------------------------------------
    // 11. Navigation bar icon outline shadow (Navigation)
    // -------------------------------------------------------------------------
    public static final BooleanSetting NAV_ICON_SHADOW_ENABLED =
            new BooleanSetting("morphe_yt_nav_icon_shadow_enabled", false, false);
    // "OUTLINE_GLOW", "STRONG_OUTLINE", "SOFT_DROP"
    public static final StringSetting NAV_ICON_SHADOW_STYLE =
            new StringSetting("morphe_yt_nav_icon_shadow_style", "OUTLINE_GLOW", false,
                    Setting.parent(NAV_ICON_SHADOW_ENABLED));
    // "AUTO", "BLACK", "WHITE"
    public static final StringSetting NAV_ICON_SHADOW_COLOR =
            new StringSetting("morphe_yt_nav_icon_shadow_color", "AUTO", false,
                    Setting.parent(NAV_ICON_SHADOW_ENABLED));
    public static final IntegerSetting NAV_ICON_SHADOW_RADIUS_DP =
            new IntegerSetting("morphe_yt_nav_icon_shadow_radius_dp", 2, false,
                    Setting.parent(NAV_ICON_SHADOW_ENABLED));
    public static final IntegerSetting NAV_ICON_SHADOW_OPACITY =
            new IntegerSetting("morphe_yt_nav_icon_shadow_opacity", 70, false,
                    Setting.parent(NAV_ICON_SHADOW_ENABLED));
    public static final BooleanSetting NAV_ICON_SHADOW_LABELS =
            new BooleanSetting("morphe_yt_nav_icon_shadow_labels", false, false,
                    Setting.parent(NAV_ICON_SHADOW_ENABLED));

    // -------------------------------------------------------------------------
    // 12. Glass navigation bar spacing & margins (Navigation)
    // -------------------------------------------------------------------------
    public static final BooleanSetting NAV_LAYOUT_ENABLED =
            new BooleanSetting("morphe_yt_nav_layout_enabled", false, false);
    public static final BooleanSetting NAV_LAYOUT_OVERRIDE_SPACING =
            new BooleanSetting("morphe_yt_nav_layout_override_spacing", true, false,
                    Setting.parent(NAV_LAYOUT_ENABLED));
    public static final IntegerSetting NAV_LAYOUT_BUTTON_SPACING_DP =
            new IntegerSetting("morphe_yt_nav_layout_button_spacing_dp", 6, false,
                    Setting.parent(NAV_LAYOUT_ENABLED));
    public static final IntegerSetting NAV_LAYOUT_LEFT_MARGIN_DP =
            new IntegerSetting("morphe_yt_nav_layout_left_margin_dp", 12, false,
                    Setting.parent(NAV_LAYOUT_ENABLED));
    public static final IntegerSetting NAV_LAYOUT_RIGHT_MARGIN_DP =
            new IntegerSetting("morphe_yt_nav_layout_right_margin_dp", 12, false,
                    Setting.parent(NAV_LAYOUT_ENABLED));
    public static final BooleanSetting NAV_LAYOUT_MINIPLAYER_DOCK =
            new BooleanSetting("morphe_yt_nav_layout_miniplayer_dock", true, false,
                    Setting.parent(NAV_LAYOUT_ENABLED));
    public static final IntegerSetting NAV_LAYOUT_MINIPLAYER_GAP_DP =
            new IntegerSetting("morphe_yt_nav_layout_miniplayer_gap_dp", 8, false,
                    Setting.parent(NAV_LAYOUT_ENABLED));
    public static final IntegerSetting NAV_LAYOUT_MINIPLAYER_MIN_WIDTH_DP =
            new IntegerSetting("morphe_yt_nav_layout_miniplayer_min_width_dp", 260, false,
                    Setting.parent(NAV_LAYOUT_ENABLED));

    // -------------------------------------------------------------------------
    // 10. Portrait player aspect ratio (Player)
    // -------------------------------------------------------------------------
    public static final BooleanSetting PLAYER_ASPECT_RATIO_ENABLED =
            new BooleanSetting("morphe_yt_aspect_ratio_enabled", false, false);
    // "AUTO", "18_9", "195_9", "21_9", "16_10", "4_3", "1_1"
    public static final StringSetting PLAYER_ASPECT_RATIO_MODE =
            new StringSetting("morphe_yt_aspect_ratio_mode", "AUTO", false,
                    Setting.parent(PLAYER_ASPECT_RATIO_ENABLED));
    public static final BooleanSetting PLAYER_ASPECT_RATIO_PORTRAIT_ONLY =
            new BooleanSetting("morphe_yt_aspect_ratio_portrait_only", true, false,
                    Setting.parent(PLAYER_ASPECT_RATIO_ENABLED));
    public static final BooleanSetting PLAYER_ASPECT_RATIO_TABLETS =
            new BooleanSetting("morphe_yt_aspect_ratio_tablets", true, false,
                    Setting.parent(PLAYER_ASPECT_RATIO_ENABLED));
    public static final BooleanSetting PLAYER_ASPECT_RATIO_MOBILE =
            new BooleanSetting("morphe_yt_aspect_ratio_mobile", true, false,
                    Setting.parent(PLAYER_ASPECT_RATIO_ENABLED));
    public static final BooleanSetting PLAYER_ASPECT_RATIO_ALLOW_TALLER =
            new BooleanSetting("morphe_yt_aspect_ratio_allow_taller", true, false,
                    Setting.parent(PLAYER_ASPECT_RATIO_ENABLED));
    public static final IntegerSetting PLAYER_ASPECT_RATIO_MAX_HEIGHT_PCT =
            new IntegerSetting("morphe_yt_aspect_ratio_max_height_pct", 60, false,
                    Setting.parent(PLAYER_ASPECT_RATIO_ENABLED));

    // -------------------------------------------------------------------------
    // 11. Fullscreen player layout (Player)
    // -------------------------------------------------------------------------
    public static final BooleanSetting FULLSCREEN_LAYOUT_ENABLED =
            new BooleanSetting("morphe_yt_fullscreen_layout_enabled", false, false);
    public static final StringSetting FULLSCREEN_LAYOUT_DATA =
            new StringSetting("morphe_yt_fullscreen_layout_data", "", false,
                    Setting.parent(FULLSCREEN_LAYOUT_ENABLED));
    public static final BooleanSetting FULLSCREEN_LAYOUT_HIDE_CHANNEL =
            new BooleanSetting("morphe_yt_fullscreen_layout_hide_channel", false, false,
                    Setting.parent(FULLSCREEN_LAYOUT_ENABLED));
    public static final BooleanSetting FULLSCREEN_LAYOUT_COMPACT_BAR_ICONS =
            new BooleanSetting("morphe_yt_fullscreen_layout_compact_bars", true, false,
                    Setting.parent(FULLSCREEN_LAYOUT_ENABLED));
    public static final BooleanSetting FULLSCREEN_LAYOUT_FULLSCREEN_ONLY =
            new BooleanSetting("morphe_yt_fullscreen_layout_fullscreen_only", true, false,
                    Setting.parent(FULLSCREEN_LAYOUT_ENABLED));
    public static final IntegerSetting FULLSCREEN_LAYOUT_GAP_DP =
            new IntegerSetting("morphe_yt_fullscreen_layout_gap_dp", 8, false,
                    Setting.parent(FULLSCREEN_LAYOUT_ENABLED));

    private static final SharedPreferences.OnSharedPreferenceChangeListener PREF_CHANGE_LISTENER =
            (sharedPreferences, key) -> {
                if (key == null || !key.startsWith("morphe_yt_")) {
                    return;
                }
                try {
                    dispatchLiveRefresh(key);
                } catch (Exception ex) {
                    Logger.printException(() -> "YouTubeAddonSettings live refresh failure for " + key, ex);
                }
            };

    /**
     * Registers all add-on SeekBar configs and the live preference-change listener once per process.
     * Safe to invoke eagerly from MainActivity/hook entrypoints as well as from the settings
     * fragment lifecycle, so opening any SeekBar dialog never fails with an unregistered key even if
     * YouTubePreferenceFragment inherits initialize() from AbstractPreferenceFragment.
     */
    public static synchronized void ensureRegisteredAndListening() {
        try {
            if (!seekBarsRegistered) {
                SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                        TSB_EXTRA_TOP_PADDING_DP,
                        TSB_EXTRA_TOP_PADDING_MIN_DP,
                        TSB_EXTRA_TOP_PADDING_MAX_DP,
                        SEEK_BAR_STEP,
                        " dp"
                ));
                SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                        NAV_ICON_SHADOW_RADIUS_DP,
                        NAV_ICON_SHADOW_RADIUS_MIN_DP,
                        NAV_ICON_SHADOW_RADIUS_MAX_DP,
                        SEEK_BAR_STEP,
                        " dp"
                ));
                SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                        NAV_ICON_SHADOW_OPACITY,
                        NAV_ICON_SHADOW_OPACITY_MIN,
                        NAV_ICON_SHADOW_OPACITY_MAX,
                        NAV_ICON_SHADOW_OPACITY_STEP,
                        "%"
                ));
                SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                        PLAYER_ASPECT_RATIO_MAX_HEIGHT_PCT,
                        ASPECT_RATIO_MAX_HEIGHT_MIN,
                        ASPECT_RATIO_MAX_HEIGHT_MAX,
                        ASPECT_RATIO_MAX_HEIGHT_STEP,
                        "%"
                ));
                SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                        FULLSCREEN_LAYOUT_GAP_DP,
                        FULLSCREEN_LAYOUT_GAP_MIN_DP,
                        FULLSCREEN_LAYOUT_GAP_MAX_DP,
                        FULLSCREEN_LAYOUT_GAP_STEP,
                        " dp"
                ));
                SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                        NAV_LAYOUT_BUTTON_SPACING_DP,
                        NAV_LAYOUT_SPACING_MIN_DP,
                        NAV_LAYOUT_SPACING_MAX_DP,
                        SEEK_BAR_STEP,
                        " dp"
                ));
                SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                        NAV_LAYOUT_LEFT_MARGIN_DP,
                        NAV_LAYOUT_MARGIN_MIN_DP,
                        NAV_LAYOUT_MARGIN_MAX_DP,
                        NAV_LAYOUT_MARGIN_STEP_DP,
                        " dp"
                ));
                SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                        NAV_LAYOUT_RIGHT_MARGIN_DP,
                        NAV_LAYOUT_MARGIN_MIN_DP,
                        NAV_LAYOUT_MARGIN_MAX_DP,
                        NAV_LAYOUT_MARGIN_STEP_DP,
                        " dp"
                ));
                SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                        NAV_LAYOUT_MINIPLAYER_GAP_DP,
                        NAV_LAYOUT_MINIPLAYER_GAP_MIN_DP,
                        NAV_LAYOUT_MINIPLAYER_GAP_MAX_DP,
                        SEEK_BAR_STEP,
                        " dp"
                ));
                SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                        NAV_LAYOUT_MINIPLAYER_MIN_WIDTH_DP,
                        NAV_LAYOUT_MINIPLAYER_MIN_W_MIN_DP,
                        NAV_LAYOUT_MINIPLAYER_MIN_W_MAX_DP,
                        NAV_LAYOUT_MINIPLAYER_MIN_W_STEP_DP,
                        " dp"
                ));
                seekBarsRegistered = true;
            }
            if (!prefListenerRegistered && Setting.preferences != null) {
                SharedPreferences appPrefs = Setting.preferences.preferences;
                if (appPrefs != null) {
                    appPrefs.unregisterOnSharedPreferenceChangeListener(PREF_CHANGE_LISTENER);
                    appPrefs.registerOnSharedPreferenceChangeListener(PREF_CHANGE_LISTENER);
                    prefListenerRegistered = true;
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "ensureRegisteredAndListening failure", ex);
        }
    }

    /**
     * Hooked at index 0 of AbstractPreferenceFragment/YouTubePreferenceFragment.initialize() before
     * XML inflation. Ensures all Setting static fields are initialized, registers SeekBarPreference
     * configs, migrates legacy glass blur prefs, and attaches the live refresh listener.
     */
    public static void onPreferenceFragmentInitialize(@Nullable PreferenceFragment fragment) {
        try {
            ensureRegisteredAndListening();
            initializingFragmentRef = new WeakReference<>(fragment);
            if (fragment == null) {
                return;
            }
            Activity activity = fragment.getActivity();
            if (activity != null) {
                YouTubeGlassBlurHelper.ensureGlassBlurPrefLoaded(activity);
            }
            PreferenceManager pm = fragment.getPreferenceManager();
            if (pm != null) {
                SharedPreferences prefs = pm.getSharedPreferences();
                if (prefs != null) {
                    prefs.unregisterOnSharedPreferenceChangeListener(PREF_CHANGE_LISTENER);
                    prefs.registerOnSharedPreferenceChangeListener(PREF_CHANGE_LISTENER);
                    prefListenerRegistered = true;
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onPreferenceFragmentInitialize failure", ex);
        }
    }

    /**
     * Zero-arg entry point hooked before sortPreferenceGroups() so bytecode verification never
     * depends on R8-reused p0 registers.
     */
    public static void onPreferenceFragmentInflated() {
        PreferenceFragment fragment = initializingFragmentRef.get();
        initializingFragmentRef = new WeakReference<>(null);
        onPreferenceFragmentInflated(fragment);
    }

    /**
     * Hooked right after super.initialize() and before sortPreferenceGroups / setPreferenceScreenToolbar.
     * If a target Morphe screen was omitted because the user deselected all official patches for that
     * category, moves any add-on preference that fell back to root into the best existing official screen
     * so the Morphe root screen stays completely clean and toolbar wiring applies to every sub-screen.
     */
    public static void onPreferenceFragmentInflated(@Nullable PreferenceFragment fragment) {
        try {
            if (fragment == null) {
                return;
            }
            PreferenceScreen root = fragment.getPreferenceScreen();
            if (root == null) {
                return;
            }
            for (int i = root.getPreferenceCount() - 1; i >= 0; i--) {
                Preference child = root.getPreference(i);
                String key = child.getKey();
                if (key == null || !key.startsWith("morphe_yt_")) {
                    continue;
                }
                String[] fallbackTargets = getFallbackScreenKeys(key);
                if (fallbackTargets == null) {
                    continue;
                }
                PreferenceGroup target = findFirstExistingGroup(root, fallbackTargets);
                if (target != null && target != root) {
                    root.removePreference(child);
                    target.addPreference(child);
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onPreferenceFragmentInflated failure", ex);
        }
    }

    static boolean resetFeature(@Nullable String resetKey) {
        if (resetKey == null) {
            return false;
        }
        boolean restartNeeded = false;
        switch (resetKey) {
            case RESET_KEY_TSB:
                restartNeeded |= resetSetting(TSB_ENABLED);
                restartNeeded |= resetSetting(TSB_TRANSPARENT_TOP_BAR);
                restartNeeded |= resetSetting(TSB_TRANSPARENT_SHORTS);
                restartNeeded |= resetSetting(TSB_SUPPRESS_SCRIMS);
                restartNeeded |= resetSetting(TSB_SEARCH_SAFE_PADDING);
                restartNeeded |= resetSetting(TSB_EXTRA_TOP_PADDING_DP);
                YouTubeTransparentStatusBarHelper.refreshFromSettings();
                break;
            case RESET_KEY_FULLSCREEN_BLACK_BAR:
                restartNeeded |= resetSetting(FULLSCREEN_BLACK_BAR_ENABLED);
                restartNeeded |= resetSetting(FULLSCREEN_PORTRAIT_ONLY);
                restartNeeded |= resetSetting(FULLSCREEN_COLLAPSE_SCRIM);
                restartNeeded |= resetSetting(FULLSCREEN_CUTOUT_MODE);
                YouTubeFullscreenFilter.refreshFromSettings();
                break;
            case RESET_KEY_SCROLL_TOOLBAR:
                restartNeeded |= resetSetting(SCROLL_TOOLBAR_ENABLED);
                restartNeeded |= resetSetting(SCROLL_TOOLBAR_MODE);
                restartNeeded |= resetSetting(SCROLL_CHIP_BAR);
                restartNeeded |= resetSetting(SCROLL_SUBPAGES);
                restartNeeded |= resetSetting(SCROLL_PAUSE_IN_SEARCH);
                YouTubeScrollToolbarHelper.refreshFromSettings();
                break;
            case RESET_KEY_TABLET_WATCH:
                restartNeeded |= resetSetting(TABLET_WATCH_ENABLED);
                restartNeeded |= resetSetting(TABLET_WATCH_AUTO_OPEN_COMMENTS);
                restartNeeded |= resetSetting(TABLET_WATCH_SHOW_COMMENT_PILL);
                restartNeeded |= resetSetting(TABLET_WATCH_HIDE_COMMENTS_HEADER);
                restartNeeded |= resetSetting(TABLET_WATCH_COLLAPSE_COMPOSER);
                restartNeeded |= resetSetting(TABLET_WATCH_UNIFIED_SCROLL);
                YouTubeTabletWatchLayout.refreshFromSettings();
                break;
            case RESET_KEY_UNIFIED_MENUS:
                restartNeeded |= resetSetting(UNIFIED_MENUS_ENABLED);
                restartNeeded |= resetSetting(UNIFIED_MENUS_INCLUDE_PLAYER);
                restartNeeded |= resetSetting(UNIFIED_MENUS_FLATTEN_MORE);
                restartNeeded |= resetSetting(UNIFIED_MENUS_UNIFY_PLAYER_GEAR);
                restartNeeded |= resetSetting(UNIFIED_MENUS_HIDE_PLAYER_GEAR);
                restartNeeded |= resetSetting(UNIFIED_MENUS_SECTION_ORDER);
                YouTubeUnifiedMenusHelper.refreshFromSettings();
                break;
            case RESET_KEY_NAV_ICON_SHADOW:
                restartNeeded |= resetSetting(NAV_ICON_SHADOW_ENABLED);
                restartNeeded |= resetSetting(NAV_ICON_SHADOW_STYLE);
                restartNeeded |= resetSetting(NAV_ICON_SHADOW_COLOR);
                restartNeeded |= resetSetting(NAV_ICON_SHADOW_RADIUS_DP);
                restartNeeded |= resetSetting(NAV_ICON_SHADOW_OPACITY);
                restartNeeded |= resetSetting(NAV_ICON_SHADOW_LABELS);
                YouTubeNavIconShadowHelper.refreshFromSettings();
                break;
            case RESET_KEY_NAV_LAYOUT:
                restartNeeded |= resetSetting(NAV_LAYOUT_ENABLED);
                restartNeeded |= resetSetting(NAV_LAYOUT_OVERRIDE_SPACING);
                restartNeeded |= resetSetting(NAV_LAYOUT_BUTTON_SPACING_DP);
                restartNeeded |= resetSetting(NAV_LAYOUT_LEFT_MARGIN_DP);
                restartNeeded |= resetSetting(NAV_LAYOUT_RIGHT_MARGIN_DP);
                restartNeeded |= resetSetting(NAV_LAYOUT_MINIPLAYER_DOCK);
                restartNeeded |= resetSetting(NAV_LAYOUT_MINIPLAYER_GAP_DP);
                restartNeeded |= resetSetting(NAV_LAYOUT_MINIPLAYER_MIN_WIDTH_DP);
                YouTubeGlassNavLayoutHelper.refreshFromSettings();
                break;
            case RESET_KEY_ASPECT_RATIO:
                restartNeeded |= resetSetting(PLAYER_ASPECT_RATIO_ENABLED);
                restartNeeded |= resetSetting(PLAYER_ASPECT_RATIO_MODE);
                restartNeeded |= resetSetting(PLAYER_ASPECT_RATIO_PORTRAIT_ONLY);
                restartNeeded |= resetSetting(PLAYER_ASPECT_RATIO_TABLETS);
                restartNeeded |= resetSetting(PLAYER_ASPECT_RATIO_MOBILE);
                restartNeeded |= resetSetting(PLAYER_ASPECT_RATIO_ALLOW_TALLER);
                restartNeeded |= resetSetting(PLAYER_ASPECT_RATIO_MAX_HEIGHT_PCT);
                YouTubePlayerAspectRatioHelper.refreshFromSettings();
                break;
            case RESET_KEY_FULLSCREEN_LAYOUT:
                restartNeeded |= resetSetting(FULLSCREEN_LAYOUT_ENABLED);
                restartNeeded |= resetSetting(FULLSCREEN_LAYOUT_DATA);
                restartNeeded |= resetSetting(FULLSCREEN_LAYOUT_HIDE_CHANNEL);
                restartNeeded |= resetSetting(FULLSCREEN_LAYOUT_COMPACT_BAR_ICONS);
                restartNeeded |= resetSetting(FULLSCREEN_LAYOUT_FULLSCREEN_ONLY);
                restartNeeded |= resetSetting(FULLSCREEN_LAYOUT_GAP_DP);
                YouTubeFullscreenLayoutHelper.refreshFromSettings();
                break;
            default:
                break;
        }
        return restartNeeded;
    }

    private static <T> boolean resetSetting(Setting<T> setting) {
        T current = setting.get();
        T def = setting.defaultValue;
        final boolean changed = (current == null) ? (def != null) : !current.equals(def);
        if (changed) {
            setting.save(def);
        }
        return changed && setting.rebootApp;
    }

    private static void dispatchLiveRefresh(String key) {
        if (key.startsWith("morphe_yt_glass_")) {
            YouTubeGlassBlurHelper.refreshFromSettings();
        } else if (key.startsWith("morphe_yt_tsb_")) {
            YouTubeTransparentStatusBarHelper.refreshFromSettings();
        } else if (key.startsWith("morphe_yt_fullscreen_layout_")) {
            if (key.equals(FULLSCREEN_LAYOUT_HIDE_CHANNEL.key)) {
                YouTubeFullscreenLayoutModel model =
                        YouTubeFullscreenLayoutModel.parse(FULLSCREEN_LAYOUT_DATA.get());
                boolean hideChannel = FULLSCREEN_LAYOUT_HIDE_CHANNEL.get();
                if (model.isHidden(YouTubeFullscreenLayoutModel.ElementId.CHANNEL) != hideChannel) {
                    model.setHidden(YouTubeFullscreenLayoutModel.ElementId.CHANNEL, hideChannel);
                    FULLSCREEN_LAYOUT_DATA.save(model.serialize());
                    return;
                }
            }
            YouTubeFullscreenLayoutHelper.refreshFromSettings();
        } else if (key.startsWith("morphe_yt_fullscreen_")) {
            YouTubeFullscreenFilter.refreshFromSettings();
        } else if (key.startsWith("morphe_yt_scroll_")) {
            YouTubeScrollToolbarHelper.refreshFromSettings();
        } else if (key.startsWith("morphe_yt_tablet_watch_")) {
            YouTubeTabletWatchLayout.refreshFromSettings();
        } else if (key.startsWith("morphe_yt_unified_menus_")) {
            YouTubeUnifiedMenusHelper.refreshFromSettings();
        } else if (key.startsWith("morphe_yt_nav_icon_shadow_")) {
            YouTubeNavIconShadowHelper.refreshFromSettings();
        } else if (key.startsWith("morphe_yt_nav_layout_")) {
            YouTubeGlassNavLayoutHelper.refreshFromSettings();
        } else if (key.startsWith("morphe_yt_aspect_ratio_")) {
            YouTubePlayerAspectRatioHelper.refreshFromSettings();
        }
    }

    @Nullable
    private static String[] getFallbackScreenKeys(String key) {
        if (key.startsWith("morphe_yt_glass_")
                || key.startsWith("morphe_yt_scroll_toolbar_")
                || key.startsWith("morphe_yt_nav_icon_shadow_")
                || key.startsWith("morphe_yt_nav_layout_")) {
            return new String[]{
                    "morphe_navigation_bar_screen",
                    "morphe_navigation_screen",
                    "morphe_appearance_screen",
                    "morphe_general_screen"
            };
        }
        if (key.startsWith("morphe_yt_transparent_status_bar_")) {
            return new String[]{
                    "morphe_appearance_screen",
                    "morphe_general_screen"
            };
        }
        if (key.startsWith("morphe_yt_remove_top_black_bar_")) {
            return new String[]{
                    "morphe_player_fullscreen_category",
                    "morphe_player_screen",
                    "morphe_appearance_screen",
                    "morphe_general_screen"
            };
        }
        if (key.startsWith("morphe_yt_tablet_watch_")
                || key.startsWith("morphe_yt_tablet_action_bar_")
                || key.startsWith("morphe_yt_unified_menus_")
                || key.startsWith("morphe_yt_aspect_ratio_")
                || key.startsWith("morphe_yt_fullscreen_layout_")) {
            return new String[]{
                    "morphe_player_screen",
                    "morphe_general_screen"
            };
        }
        return null;
    }

    @Nullable
    private static PreferenceGroup findFirstExistingGroup(PreferenceGroup root, String[] candidateKeys) {
        for (String candidate : candidateKeys) {
            PreferenceGroup found = findGroupByKeyPrefix(root, candidate);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    @Nullable
    private static PreferenceGroup findGroupByKeyPrefix(PreferenceGroup group, String keyPrefix) {
        String lowerPrefix = keyPrefix.toLowerCase(Locale.US);
        for (int i = 0, n = group.getPreferenceCount(); i < n; i++) {
            Preference child = group.getPreference(i);
            if (!(child instanceof PreferenceGroup childGroup)) {
                continue;
            }
            String key = childGroup.getKey();
            if (key != null) {
                String lowerKey = key.toLowerCase(Locale.US);
                if (lowerKey.equals(lowerPrefix) || lowerKey.startsWith(lowerPrefix + "_sort_by")) {
                    return childGroup;
                }
            }
            PreferenceGroup deeper = findGroupByKeyPrefix(childGroup, keyPrefix);
            if (deeper != null) {
                return deeper;
            }
        }
        return null;
    }
}
