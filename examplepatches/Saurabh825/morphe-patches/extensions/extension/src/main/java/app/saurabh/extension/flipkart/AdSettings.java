package app.saurabh.extension.flipkart;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

/**
 * Persistent on/off switches, one per ad type. Everything defaults to ON.
 */
public final class AdSettings {

    /** The three kinds of Flipkart page we know how to clean. */
    public enum Page {
        HOME("block_home_ads", "Home page ads",
                "Sponsored product cards, brand carousels and banners on the home page."),
        PRODUCT("block_product_ads", "Product page ads",
                "Ad banners and sponsored \"similar products\" cards on product pages."),
        SEARCH("block_search_ads", "Search result ads",
                "Sponsored products, video and animated ad carousels in search results.");

        public final String key;
        public final String title;
        public final String summary;

        Page(String key, String title, String summary) {
            this.key = key;
            this.title = title;
            this.summary = summary;
        }

        /** Whether the matching patch was applied when the APK was built. */
        public boolean isPatchedIn() {
            switch (this) {
                case HOME:
                    return AdFeatures.isHomeAdBlockPatched();
                case PRODUCT:
                    return AdFeatures.isProductAdBlockPatched();
                case SEARCH:
                    return AdFeatures.isSearchAdBlockPatched();
                default:
                    return false;
            }
        }
    }

    private static final String PREFS_NAME = "fk_adblock_prefs";

    /** True if at least one ad-block patch is part of this build. */
    public static boolean isAnyPatchedIn() {
        for (Page page : Page.values()) if (page.isPatchedIn()) return true;
        return false;
    }

    /** True when the patch is included AND the user has not switched it off. */
    public static boolean isBlockingEnabled(Page page) {
        if (!page.isPatchedIn()) return false;
        try {
            Context context = getContext();
            if (context == null) return true; // very early start-up: keep the default (on)
            return prefs(context).getBoolean(page.key, true);
        } catch (Throwable t) {
            return true;
        }
    }

    public static void setBlockingEnabled(Context context, Page page, boolean enabled) {
        prefs(context).edit().putBoolean(page.key, enabled).apply();
    }

    public static boolean getStoredValue(Context context, Page page) {
        return prefs(context).getBoolean(page.key, true);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static volatile Context cachedContext;

    /** Application context without needing a hook into the app's own start-up code. */
    @SuppressLint("PrivateApi")
    private static Context getContext() {
        Context c = cachedContext;
        if (c != null) return c;
        try {
            Application app = (Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication")
                    .invoke(null);
            if (app != null) {
                cachedContext = app.getApplicationContext();
            }
        } catch (Throwable ignored) {
        }
        return cachedContext;
    }

    private AdSettings() {
    }
}
