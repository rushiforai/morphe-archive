package app.pcx.ext;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

/**
 * The mod's one SharedPreferences file (files/../shared_prefs/pcx_mod.xml) and the static getters every hook reads at run time.
 * A getter never throws and never needs a Context from the caller: the file is opened lazily through the application context, and any
 * failure answers the default. Defaults are the owner's: sponsored hidden, clean Home, product-page carousels off, disclaimers hidden,
 * Browse and Deals tabs hidden, trackers blocked.
 */
public final class PcxPrefs {
    private PcxPrefs() {}

    public static final String FILE = "pcx_mod";

    public static final String THEME = "pcx_theme";
    public static final String DARK_IMAGES = "pcx_dark_images";
    public static final String SPONSORED = "pcx_sponsored";
    public static final String CLEAN_HOME = "pcx_clean_home";
    public static final String KEEP_SCROLL = "pcx_keep_scroll";
    public static final String REMEMBER_TIP = "pcx_remember_tip";
    public static final String RELATED = "pcx_related";
    public static final String BESTSELLERS = "pcx_bestsellers";
    public static final String RECENT = "pcx_recent";
    public static final String DISCLAIMERS = "pcx_disclaimers";
    /** Outside reviews (app.pcx.rev) and the Zero Sugar title tag. */
    public static final String REVIEWS = "pcx_reviews";
    public static final String ZERO_TAG = "pcx_zero_tag";
    public static final String TAB_BROWSE = "pcx_tab_browse";
    public static final String TAB_DEALS = "pcx_tab_deals";
    public static final String TRACKERS = "pcx_trackers";

    private static volatile SharedPreferences prefs;

    /** The default of a boolean key. */
    public static boolean defaultOf(String key) {
        switch (key) {
            case RELATED: case BESTSELLERS: case RECENT: case TAB_BROWSE: case TAB_DEALS:
                return false;
            default:
                return true;
        }
    }

    /** LDApp.onCreate: take the application context (getters also find it on their own). */
    public static void init(Application app) {
        try {
            if (app != null) prefs = app.getSharedPreferences(FILE, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
        }
    }

    private static SharedPreferences prefs() {
        SharedPreferences p = prefs;
        if (p != null) return p;
        try {
            Object app = Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
            if (app instanceof Context) {
                p = ((Context) app).getSharedPreferences(FILE, Context.MODE_PRIVATE);
                prefs = p;
            }
        } catch (Throwable ignored) {
        }
        return p;
    }

    public static boolean get(String key) {
        try {
            SharedPreferences p = prefs();
            return p == null ? defaultOf(key) : p.getBoolean(key, defaultOf(key));
        } catch (Throwable t) {
            return defaultOf(key);
        }
    }

    public static void set(String key, boolean value) {
        try {
            SharedPreferences p = prefs();
            if (p != null) p.edit().putBoolean(key, value).commit();
        } catch (Throwable ignored) {
        }
    }

    /** Theme choice: 0 Auto, 1 Light, 2 Dark. The theme used to live in its own file (pcx_theme.xml, key "mode"); it is read from there once. */
    public static int theme(Context c) {
        try {
            SharedPreferences p = c.getSharedPreferences(FILE, Context.MODE_PRIVATE);
            if (p.contains(THEME)) return p.getInt(THEME, 0);
            int old = c.getSharedPreferences("pcx_theme", Context.MODE_PRIVATE).getInt("mode", 0);
            p.edit().putInt(THEME, old).commit();
            return old;
        } catch (Throwable t) {
            return 0;
        }
    }

    public static void setTheme(Context c, int mode) {
        try {
            c.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putInt(THEME, mode).commit();
        } catch (Throwable ignored) {
        }
    }

    public static boolean sponsored() { return get(SPONSORED); }
    public static boolean cleanHome() { return get(CLEAN_HOME); }
    public static boolean keepScroll() { return get(KEEP_SCROLL); }
    public static boolean rememberTip() { return get(REMEMBER_TIP); }
    public static boolean darkImages() { return get(DARK_IMAGES); }
    public static boolean hideDisclaimers() { return get(DISCLAIMERS); }
    public static boolean trackers() { return get(TRACKERS); }
}
