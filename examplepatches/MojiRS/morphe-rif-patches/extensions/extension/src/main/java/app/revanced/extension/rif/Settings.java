package app.revanced.extension.rif;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Reads the settings the patches expose in rif's settings UI.
 *
 * The checkboxes live in a "rif patches" preference screen that inherits rif's base
 * settings fragment, so they write booleans to rif's "settings" SharedPreferences
 * file. The app Context comes from a hook in rif's Application.onCreate
 * ({@link #init}); reads are safe from any thread (e.g. the comment-render worker).
 */
public final class Settings {

    public static final String KEY_BLOCK_ADS = "BLOCK_ADS";
    public static final String KEY_INLINE_IMAGES = "INLINE_IMAGES";
    public static final String KEY_INLINE_IMAGES_SCALE = "INLINE_IMAGES_SCALE";
    public static final String KEY_INLINE_IMAGES_LIMIT_WIDTH = "INLINE_IMAGES_LIMIT_WIDTH";
    public static final String KEY_INLINE_IMAGES_MAX_WIDTH = "INLINE_IMAGES_MAX_WIDTH";
    public static final String KEY_INLINE_IMAGES_LIMIT_HEIGHT = "INLINE_IMAGES_LIMIT_HEIGHT";
    public static final String KEY_INLINE_IMAGES_MAX_HEIGHT = "INLINE_IMAGES_MAX_HEIGHT";
    public static final String KEY_INLINE_ALBUM_NAVIGATION = "INLINE_ALBUM_NAVIGATION";
    public static final String KEY_INLINE_IMAGES_LONG_PRESS_SELECT = "INLINE_IMAGES_LONG_PRESS_SELECT";
    public static final String KEY_INLINE_IMAGES_LONG_PRESS_DELAY = "INLINE_IMAGES_LONG_PRESS_DELAY";
    public static final String KEY_INLINE_VIDEOS = "INLINE_VIDEOS";
    public static final String KEY_INLINE_VIDEOS_AUTOPLAY = "INLINE_VIDEOS_AUTOPLAY";
    public static final String KEY_INLINE_IMAGES_HIDE_URL = "INLINE_IMAGES_HIDE_URL";
    public static final String KEY_INLINE_VIDEOS_HIDE_URL = "INLINE_VIDEOS_HIDE_URL";
    public static final String KEY_INLINE_VIDEOS_PROGRESS_BAR = "INLINE_VIDEOS_PROGRESS_BAR";
    public static final String KEY_INLINE_TABLES = "INLINE_TABLES";
    public static final String KEY_YOUTUBE_CAPTIONS_LANDSCAPE = "YOUTUBE_CAPTIONS_LANDSCAPE";
    public static final String KEY_YOUTUBE_CAPTIONS_VERTICAL = "YOUTUBE_CAPTIONS_VERTICAL";
    public static final String KEY_YOUTUBE_CAPTIONS_SHORTS = "YOUTUBE_CAPTIONS_SHORTS";
    public static final String KEY_HIDE_BLOCKED_DISTINGUISHED = "HIDE_BLOCKED_DISTINGUISHED";
    public static final String KEY_RANDNSFW_SIDEBAR = "RANDNSFW_SIDEBAR";

    // Not a setting: set once the 1.10.1 videos-follow-images migration has run (see migrate()).
    private static final String KEY_MIGRATED_VIDEOS_FROM_IMAGES = "MIGRATED_INLINE_VIDEOS_FROM_IMAGES";

    private static SharedPreferences prefs;
    private static Context appContext;

    private Settings() {}

    /**
     * Captures the application Context. Called from a hook injected into rif's
     * Application.onCreate, so we never depend on (hidden-API-restricted)
     * ActivityThread reflection to read preferences.
     */
    public static void init(Context context) {
        try {
            if (context != null && appContext == null) {
                appContext = context.getApplicationContext();
                prefs = null; // re-resolve against the real context
                migrate();
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * One-time upgrade step. Before 1.10.1 inline videos only worked with inline images on, so a
     * user who switched Inline images off got no inline videos either; the dependency is gone, and
     * their stored-true default would now turn videos on. Keep what they had: Inline images stored
     * off -> Inline videos stored off. The marker is written on the first run either way, so fresh
     * installs and later changes are never touched.
     */
    private static void migrate() {
        try {
            SharedPreferences p = prefs();
            if (p == null || p.contains(KEY_MIGRATED_VIDEOS_FROM_IMAGES)) return;
            SharedPreferences.Editor e = p.edit();
            if (p.contains(KEY_INLINE_IMAGES) && !p.getBoolean(KEY_INLINE_IMAGES, true)) {
                e.putBoolean(KEY_INLINE_VIDEOS, false);
            }
            e.putBoolean(KEY_MIGRATED_VIDEOS_FROM_IMAGES, true).apply();
        } catch (Throwable ignored) {
        }
    }

    /**
     * The app Context captured by {@link #init}, falling back to (hidden-API)
     * ActivityThread reflection if init() somehow hasn't run. May return null.
     */
    static Context context() {
        Context ctx = appContext;
        if (ctx != null) return ctx;
        try {
            return (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }

    private static SharedPreferences prefs() {
        if (prefs == null) {
            try {
                Context ctx = context();
                if (ctx != null) {
                    // rif overrides the preference name to "settings" in its base
                    // settings fragment (RifBaseSettingsFragment.s4 ->
                    // setSharedPreferencesName("settings")), so our checkboxes — and
                    // these reads — must use that file, not the androidx default.
                    prefs = ctx.getSharedPreferences("settings", Context.MODE_PRIVATE);
                }
            } catch (Throwable ignored) {
            }
        }
        return prefs;
    }

    /** The "settings" SharedPreferences (what the settings screen writes), for the screen's change listener. */
    static SharedPreferences sharedPreferences() {
        return prefs();
    }

    private static boolean get(String key, boolean def) {
        try {
            SharedPreferences p = prefs();
            return p == null ? def : p.getBoolean(key, def);
        } catch (Throwable t) {
            return def;
        }
    }

    public static boolean blockAds() {
        return get(KEY_BLOCK_ADS, true);
    }

    public static boolean inlineImages() {
        return !inlineTablesOnly() && get(KEY_INLINE_IMAGES, true);
    }

    /**
     * True when another bundle's inline media is patched into this app, so "Inline comment images"
     * leaves images and videos to it and keeps inline tables only. Decided when patching: the Morphe
     * bundle rewrites this method to return true when Patcheddit's "Inline media" is applied with it.
     * Always false in the ReVanced bundle.
     */
    public static boolean inlineTablesOnly() {
        return false;
    }

    public static boolean scaleInlineImages() {
        return get(KEY_INLINE_IMAGES_SCALE, true);
    }

    /** Inline media width cap, % of the comment width at full screen (10-100), or 0 when off. */
    public static int inlineMaxWidthPercent() {
        return get(KEY_INLINE_IMAGES_LIMIT_WIDTH, false) ? percent(KEY_INLINE_IMAGES_MAX_WIDTH, 100) : 0;
    }

    /** Inline media height cap, % of the screen height (10-300), or 0 when off. */
    public static int inlineMaxHeightPercent() {
        return get(KEY_INLINE_IMAGES_LIMIT_HEIGHT, false) ? percent(KEY_INLINE_IMAGES_MAX_HEIGHT, 300) : 0;
    }

    private static int percent(String key, int max) {
        try {
            SharedPreferences p = prefs();
            int v = p == null ? 100 : p.getInt(key, 100);
            return Math.max(10, Math.min(max, v));
        } catch (Throwable t) {
            return 100;
        }
    }

    public static boolean inlineAlbumNavigation() {
        return get(KEY_INLINE_ALBUM_NAVIGATION, true);
    }

    /** Inline videos, independent of "Inline images" (like tables). Left to the other bundle in tables-only mode. */
    public static boolean inlineVideos() {
        return !inlineTablesOnly() && get(KEY_INLINE_VIDEOS, true);
    }

    /** Markdown tables drawn inline (on by default; independent of "Inline images"). */
    public static boolean inlineTables() {
        return get(KEY_INLINE_TABLES, true);
    }

    public static boolean autoplayInlineVideos() {
        return get(KEY_INLINE_VIDEOS_AUTOPLAY, true);
    }

    /** A bare image link (or "[gif]") is replaced by the image; off: the link text stays, image below it. */
    public static boolean hideBareImageLinks() {
        return get(KEY_INLINE_IMAGES_HIDE_URL, true);
    }

    /** A bare video link is replaced by the video; off: the link text stays, video below it. */
    public static boolean hideBareVideoLinks() {
        return get(KEY_INLINE_VIDEOS_HIDE_URL, true);
    }

    /** Thin progress line over the bottom edge of a started inline video while its controls are hidden. */
    public static boolean videoProgressBar() {
        return get(KEY_INLINE_VIDEOS_PROGRESS_BAR, true);
    }

    /** Captions on by default: landscape videos (also when the shape is unknown). Off unless turned on. */
    public static boolean youtubeCaptionsLandscape() {
        return get(KEY_YOUTUBE_CAPTIONS_LANDSCAPE, false);
    }

    /** Captions on by default: vertical videos. */
    public static boolean youtubeCaptionsVertical() {
        return get(KEY_YOUTUBE_CAPTIONS_VERTICAL, false);
    }

    /** Captions on by default: videos opened from a youtube.com/shorts link. */
    public static boolean youtubeCaptionsShorts() {
        return get(KEY_YOUTUBE_CAPTIONS_SHORTS, false);
    }

    /** Hide distinguished (mod/admin) comments from blocked users. Off unless turned on. */
    public static boolean hideBlockedDistinguished() {
        return get(KEY_HIDE_BLOCKED_DISTINGUISHED, false);
    }

    /** Show a randnsfw row below Random in the subreddit picker. Off unless turned on. */
    public static boolean randnsfwSidebar() {
        return get(KEY_RANDNSFW_SIDEBAR, false);
    }

    /** Long press on an inline image, video or table selects its comment. Off when all three are off (its UI dependency). */
    public static boolean longPressImageSelectsComment() {
        return (inlineImages() || inlineVideos() || inlineTables()) && get(KEY_INLINE_IMAGES_LONG_PRESS_SELECT, true);
    }

    /** Hold time (ms) for a long press on an inline image (a slider, 100-1000). */
    public static int longPressImageDelayMs() {
        try {
            SharedPreferences p = prefs();
            int ms = p == null ? 250 : p.getInt(KEY_INLINE_IMAGES_LONG_PRESS_DELAY, 250);
            return Math.max(100, Math.min(1000, ms));
        } catch (Throwable t) {
            return 250;
        }
    }
}
