/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Remembers the user's main-feed view mode (Card / Classic / Compact) across Reddit sessions.
 *
 * Reddit keeps "listingViewMode.globalDefault" in a per-session store, so an Incognito (or logged-out) session
 * starts empty and falls back to the patched default even when the user chose Card. Every read of the global
 * default is recorded here and the last value becomes the fallback, so switching sessions keeps the choice.
 */
public final class FeedViewModeHelper {
    static final String PREFS_NAME = "redditpatch_feed_prefs";
    static final String KEY_LAST_VIEW_MODE = "last_global_view_mode";

    private static volatile SharedPreferences prefs;
    private static volatile String remembered;
    private static volatile boolean loaded;

    private FeedViewModeHelper() {}

    public static void init(Context context) {
        if (context == null || prefs != null) return;
        try {
            prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
        }
    }

    /** Hooked into the default argument of Reddit's globalDefault read: the remembered mode, else the patch default. */
    public static String defaultViewMode(String patchDefault) {
        String mode = load();
        return isValid(mode) ? mode : patchDefault;
    }

    /** Hooked after Reddit reads the globalDefault: remembers the effective mode for the next session. */
    public static void rememberViewMode(String mode) {
        if (!isValid(mode) || mode.equals(remembered)) return;
        remembered = mode;
        SharedPreferences sp = preferences();
        if (sp != null) {
            try {
                sp.edit().putString(KEY_LAST_VIEW_MODE, mode).apply();
            } catch (Throwable ignored) {
            }
        }
    }

    static boolean isValid(String mode) {
        return mode != null && !mode.trim().isEmpty();
    }

    /** Test hook: forget the in-memory value. */
    static void reset() {
        remembered = null;
        loaded = false;
        prefs = null;
    }

    private static String load() {
        if (!loaded) {
            SharedPreferences sp = preferences();
            if (sp != null) {
                try {
                    String stored = sp.getString(KEY_LAST_VIEW_MODE, null);
                    if (remembered == null && isValid(stored)) remembered = stored;
                    loaded = true;
                } catch (Throwable ignored) {
                }
            }
        }
        return remembered;
    }

    private static SharedPreferences preferences() {
        SharedPreferences sp = prefs;
        if (sp != null) return sp;
        try {
            // The hook can run before RedditPatchSettings.init (or without the settings patch): use the app context.
            Object app = Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
            if (app instanceof Context) init((Context) app);
        } catch (Throwable ignored) {
        }
        return prefs;
    }
}
