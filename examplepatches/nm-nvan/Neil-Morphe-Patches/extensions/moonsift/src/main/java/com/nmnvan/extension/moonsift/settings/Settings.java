package com.nmnvan.extension.moonsift.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

/**
 * The patch settings, stored in SharedPreferences. They are read every time a page loads,
 * so no app restart is needed.
 */
public final class Settings {

    private static final String PREFERENCES_NAME = "neil_morphe_moonsift";
    private static final String DARK_MODE_KEY = "dark_mode";

    public static final String DARK_SYSTEM = "system";
    public static final String DARK_LIGHT = "light";
    public static final String DARK_DARK = "dark";

    private Settings() {
    }

    /** An on/off patch. */
    public enum Feature {
        CLEAN_LINKS("clean_links", "Clean outgoing links",
                "Opens the real store page without Skimlinks or other redirects and without tracking parameters."),
        HIDE_PROFILE("hide_profile", "Remove profile info",
                "Hides the avatar, name and username block at the top of My Collections."),
        HIDE_FEEDBACK("hide_feedback", "Remove Feedback button",
                "Hides the Feedback tab on the right edge of the screen."),
        REORDER("reorder_collections", "Re-order collections",
                "Adds a Reorder button on My Collections to move collections earlier or later. "
                        + "The order is saved on this device only."),
        TILE_ITEMS("tile_items", "Tile items",
                "Shows two items per row inside a collection instead of one.");

        public final String key;
        public final String title;
        public final String summary;

        Feature(String key, String title, String summary) {
            this.key = key;
            this.title = title;
            this.summary = summary;
        }

        /** @return true if the patch for this feature was applied. */
        public boolean isIncluded() {
            switch (this) {
                case CLEAN_LINKS:
                    return PatchFlags.cleanLinks();
                case HIDE_PROFILE:
                    return PatchFlags.hideProfile();
                case HIDE_FEEDBACK:
                    return PatchFlags.hideFeedback();
                case REORDER:
                    return PatchFlags.reorderCollections();
                default:
                    return PatchFlags.tileItems();
            }
        }

        public boolean isEnabled(Context context) {
            return context == null || preferences(context).getBoolean(key, true);
        }

        public void setEnabled(Context context, boolean enabled) {
            preferences(context).edit().putBoolean(key, enabled).apply();
        }
    }

    /** @return {@link #DARK_SYSTEM}, {@link #DARK_LIGHT} or {@link #DARK_DARK}. */
    public static String getDarkMode(Context context) {
        if (context == null) return DARK_SYSTEM;
        return preferences(context).getString(DARK_MODE_KEY, DARK_SYSTEM);
    }

    public static void setDarkMode(Context context, String mode) {
        preferences(context).edit().putString(DARK_MODE_KEY, mode).apply();
    }

    /** @return true if the page should be dark right now: dark patch applied and the mode resolves to dark. */
    public static boolean isDarkActive(Context context) {
        if (!PatchFlags.darkMode() || context == null) return false;
        String mode = getDarkMode(context);
        if (DARK_DARK.equals(mode)) return true;
        if (DARK_LIGHT.equals(mode)) return false;
        return isSystemDark(context);
    }

    public static boolean isSystemDark(Context context) {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }
}
