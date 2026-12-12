package app.morphe.extension.youtube.patches.fullscreen;

import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.StringSetting;

/**
 * Centralized exportable Morphe settings for all YouTube add-on patches.
 * Every patch has a master toggle (when OFF, the patch performs zero work / passes through
 * untouched) plus rich per-feature customization settings with parent Availability dependencies.
 */
@SuppressWarnings("unused")
public final class YouTubeAddonSettings {

    private YouTubeAddonSettings() {
    }

    // -------------------------------------------------------------------------
    // 1. Glass navigation bar blur (merged into Morphe -> Navigation -> Glass navigation bar)
    // -------------------------------------------------------------------------
    public static final BooleanSetting GLASS_BLUR_ENABLED =
            new BooleanSetting("morphe_yt_glass_blur_enabled", false, false);
    // -1 = App default, 0 = Off (clear glass), 1..60 = custom blur radius in dp
    public static final IntegerSetting GLASS_BLUR_DP =
            new IntegerSetting("morphe_yt_glass_blur_dp", -1, false, Setting.parent(GLASS_BLUR_ENABLED));
    public static final BooleanSetting GLASS_HIDE_SHADOW =
            new BooleanSetting("morphe_yt_glass_hide_shadow", true, false, Setting.parent(GLASS_BLUR_ENABLED));

    // -------------------------------------------------------------------------
    // 2. Transparent status bar (YouTube) (Morphe -> General -> Transparent status bar)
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
    // 3. Remove top black bar (Morphe -> Fullscreen -> Remove top black bar)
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
    // 4. Scroll away home toolbar (Morphe -> Navigation -> Scroll away home toolbar)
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
    // 5. Swap profile photo with Library icon (Morphe -> Navigation -> Library tab icon)
    // -------------------------------------------------------------------------
    public static final BooleanSetting LIBRARY_ICON_ENABLED =
            new BooleanSetting("morphe_yt_library_icon_enabled", false, false);
    // "PERSON", "LIBRARY", "FOLDER"
    public static final StringSetting LIBRARY_ICON_STYLE =
            new StringSetting("morphe_yt_library_icon_style", "PERSON", false,
                    Setting.parent(LIBRARY_ICON_ENABLED));
    public static final BooleanSetting LIBRARY_ICON_MATCH_SIZE =
            new BooleanSetting("morphe_yt_library_icon_match_size", true, false,
                    Setting.parent(LIBRARY_ICON_ENABLED));
    public static final BooleanSetting LIBRARY_ICON_HIDE_RING =
            new BooleanSetting("morphe_yt_library_icon_hide_ring", true, false,
                    Setting.parent(LIBRARY_ICON_ENABLED));

    // -------------------------------------------------------------------------
    // 6. Tablet landscape watch layout (Morphe -> Player -> Tablet landscape watch layout)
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
    // 7. Sleep timer player button (Morphe -> Player -> Sleep timer player button)
    // -------------------------------------------------------------------------
    public static final BooleanSetting SLEEP_TIMER_ENABLED =
            new BooleanSetting("morphe_yt_sleep_timer_enabled", false, false);
    public static final BooleanSetting SLEEP_TIMER_SHOW_FULLSCREEN =
            new BooleanSetting("morphe_yt_sleep_timer_show_fullscreen", true, false,
                    Setting.parent(SLEEP_TIMER_ENABLED));
    public static final BooleanSetting SLEEP_TIMER_SHOW_INLINE =
            new BooleanSetting("morphe_yt_sleep_timer_show_inline", true, false,
                    Setting.parent(SLEEP_TIMER_ENABLED));
    public static final BooleanSetting SLEEP_TIMER_HAPTIC =
            new BooleanSetting("morphe_yt_sleep_timer_haptic", true, false,
                    Setting.parent(SLEEP_TIMER_ENABLED));

    // -------------------------------------------------------------------------
    // 8. Subscriptions tab search (Morphe -> Feed -> Subscriptions tab search)
    // -------------------------------------------------------------------------
    public static final BooleanSetting SUBS_SEARCH_ENABLED =
            new BooleanSetting("morphe_yt_subs_search_enabled", false, false);
    // "VIDEOS" or "CHANNELS"
    public static final StringSetting SUBS_SEARCH_DEFAULT_MODE =
            new StringSetting("morphe_yt_subs_search_default_mode", "VIDEOS", false,
                    Setting.parent(SUBS_SEARCH_ENABLED));
    public static final BooleanSetting SUBS_SEARCH_INCLUDE_SHORTS =
            new BooleanSetting("morphe_yt_subs_search_include_shorts", true, false,
                    Setting.parent(SUBS_SEARCH_ENABLED));
    public static final IntegerSetting SUBS_SEARCH_MAX_PAGES =
            new IntegerSetting("morphe_yt_subs_search_max_pages", 6, false,
                    Setting.parent(SUBS_SEARCH_ENABLED));

    // -------------------------------------------------------------------------
    // 9. Unified menus (Morphe -> Player -> Unified menus)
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
}
