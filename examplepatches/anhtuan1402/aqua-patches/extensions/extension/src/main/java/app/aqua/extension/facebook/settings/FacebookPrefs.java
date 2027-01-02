package app.aqua.extension.facebook.settings;

import android.content.Context;
import android.content.SharedPreferences;

import app.aqua.extension.facebook.shared.FacebookEnv;

/** Shared-preference file, keys, and defaults backing every Aqua Facebook option. */
@SuppressWarnings("unused")
public final class FacebookPrefs {
    private static final String NAME = "aqua_facebook_settings";

    // Read-only fallback for installations predating per-placement switches.
    private static final String LEGACY_ADS = "hide_feed_ads";
    public static final String AD_FEED = "hide_feed_placement_ads";
    public static final String AD_MULTI = "hide_multi_placement_ads";
    public static final String AD_PROFILE = "hide_profile_placement_ads";
    public static final String AD_STORY = "hide_story_placement_ads";
    public static final String AD_REELS = "hide_reels_placement_ads";
    public static final String AD_WATCH = "hide_watch_placement_ads";
    public static final String AD_BREAK = "hide_break_placement_ads";
    public static final String HIDE_SUGGESTIONS = "hide_suggestions";
    public static final String HIDE_FEED_REELS = "hide_feed_reels";
    public static final String HIDE_FEED_STORIES = "hide_feed_stories";
    public static final String FOCUS_MODE = "focus_mode";
    public static final String EXTERNAL_BROWSER = "external_browser";
    public static final String CLEAN_LINKS = "clean_links";
    public static final String HIDE_META_AI = "hide_meta_ai";
    public static final String HIDE_TAB_REELS = "hide_tab_reels";
    public static final String HIDE_TAB_VIDEO = "hide_tab_video";
    public static final String HIDE_TAB_MARKETPLACE = "hide_tab_marketplace";
    public static final String HIDE_TAB_FRIENDS = "hide_tab_friends";
    public static final String HIDE_TAB_DATING = "hide_tab_dating";
    public static final String DISABLE_UPDATE_PROMPTS = "disable_update_prompts";
    public static final String ANONYMOUS_STORY_VIEW = "anonymous_story_view";
    public static final String STORY_HOLD = "story_hold";
    public static final String DISABLE_AUTO_REFRESH = "disable_auto_refresh";
    public static final String MEDIA_DOWNLOADER = "media_downloader";
    public static final String ALLOW_SCREENSHOTS = "allow_screenshots";
    public static final String LIQUID_GLASS_NAV = "liquid_glass_nav";
    public static final String LIQUID_GLASS_STYLE = "liquid_glass_style";
    public static final String LIQUID_GLASS_TRANSPARENCY = "liquid_glass_transparency";
    public static final String LIQUID_GLASS_WIDTH_PCT = "liquid_glass_width_pct";
    public static final String LIQUID_GLASS_HEIGHT_DP = "liquid_glass_height_dp";
    public static final String BOTTOM_NAV_BAR = "bottom_nav_bar";
    public static final String HIDE_TAB_BAR_ON_SCROLL = "hide_tab_bar_on_scroll";

    /** Classic crisp opaque Facebook Light/Dark floating pill. */
    public static final int GLASS_STYLE_CLASSIC = 0;
    /** Real-time GPU refractive Liquid Glass (AGSL on Android 13+, frosted fallback on older). */
    public static final int GLASS_STYLE_LIQUID = 1;
    public static final String CHECK_PATCH_UPDATES = "check_patch_updates";
    public static final String APP_ICON_ALIAS = "app_icon_alias";
    public static final String LAST_UPDATE_CHECK_TS = "last_update_check_ts";
    public static final String IGNORED_UPDATE_VERSION = "ignored_update_version";

    public static final boolean DEFAULT_HIDE_FEED_ADS = true;
    public static final boolean DEFAULT_HIDE_SUGGESTIONS = true;
    public static final boolean DEFAULT_HIDE_FEED_REELS = false;
    public static final boolean DEFAULT_HIDE_FEED_STORIES = false;
    public static final boolean DEFAULT_FOCUS_MODE = false;
    public static final boolean DEFAULT_EXTERNAL_BROWSER = true;
    public static final boolean DEFAULT_CLEAN_LINKS = true;
    public static final boolean DEFAULT_HIDE_META_AI = true;
    public static final boolean DEFAULT_HIDE_TAB_REELS = false;
    public static final boolean DEFAULT_HIDE_TAB_VIDEO = false;
    public static final boolean DEFAULT_HIDE_TAB_MARKETPLACE = false;
    public static final boolean DEFAULT_HIDE_TAB_FRIENDS = false;
    public static final boolean DEFAULT_HIDE_TAB_DATING = false;
    public static final boolean DEFAULT_DISABLE_UPDATE_PROMPTS = true;
    public static final boolean DEFAULT_ANONYMOUS_STORY_VIEW = true;
    public static final boolean DEFAULT_STORY_HOLD = false;
    public static final boolean DEFAULT_DISABLE_AUTO_REFRESH = true;
    public static final boolean DEFAULT_MEDIA_DOWNLOADER = false;
    public static final boolean DEFAULT_ALLOW_SCREENSHOTS = true;
    public static final boolean DEFAULT_LIQUID_GLASS_NAV = true;
    public static final int DEFAULT_LIQUID_GLASS_STYLE = GLASS_STYLE_CLASSIC;
    /** Default Liquid Glass transparency percent (0 = most frosted, 100 = clearest). */
    public static final int DEFAULT_LIQUID_GLASS_TRANSPARENCY = 85;
    /** Default FloatingView width scale percent (100 = standard). */
    public static final int DEFAULT_LIQUID_GLASS_WIDTH_PCT = 100;
    /** Default FloatingView height in dp (54dp = standard). */
    public static final int DEFAULT_LIQUID_GLASS_HEIGHT_DP = 54;
    public static final boolean DEFAULT_BOTTOM_NAV_BAR = true;
    public static final boolean DEFAULT_HIDE_TAB_BAR_ON_SCROLL = true;
    public static final boolean DEFAULT_CHECK_PATCH_UPDATES = true;

    private FacebookPrefs() { }

    public static SharedPreferences of(Context context) {
        Context target = context != null ? context : FacebookEnv.appContext();
        if (target == null) return null;
        return target.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    public static boolean blockAds(Context context, String placement) {
        SharedPreferences prefs = of(context);
        if (prefs == null) return DEFAULT_HIDE_FEED_ADS;
        return prefs.getBoolean(placement, prefs.getBoolean(LEGACY_ADS, DEFAULT_HIDE_FEED_ADS));
    }

    public static boolean bool(Context context, String key, boolean fallback) {
        SharedPreferences prefs = of(context);
        return prefs == null ? fallback : prefs.getBoolean(key, fallback);
    }

    public static boolean bool(String key, boolean fallback) {
        return bool(FacebookEnv.appContext(), key, fallback);
    }

    public static void setBool(Context context, String key, boolean value) {
        SharedPreferences prefs = of(context);
        if (prefs != null) {
            prefs.edit().putBoolean(key, value).apply();
        }
    }

    public static int getInt(Context context, String key, int fallback) {
        SharedPreferences prefs = of(context);
        return prefs == null ? fallback : prefs.getInt(key, fallback);
    }

    public static void setInt(Context context, String key, int value) {
        SharedPreferences prefs = of(context);
        if (prefs != null) {
            prefs.edit().putInt(key, value).apply();
        }
    }
}
