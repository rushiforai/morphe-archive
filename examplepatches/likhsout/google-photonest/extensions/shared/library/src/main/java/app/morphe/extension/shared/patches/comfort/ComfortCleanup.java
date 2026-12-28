package app.morphe.extension.shared.patches.comfort;

import android.content.Context;
import android.content.SharedPreferences;

import app.morphe.extension.shared.patches.PhenotypeFlagManager;

/**
 * Comfort & Cleanup — curated declutter toggles backed by registered Phenotype flags.
 *
 * <p>Every flag ID below is verified in {@code PhotoFlagsRegistry} / {@code FLAGS_348_CLASSIFICATION.md}.
 * Stock-first contract: nothing is written until the user explicitly toggles a filter. Turning a
 * toggle back off removes the override so Google Photos reverts cleanly to stock defaults.
 */
public final class ComfortCleanup {

    /** Rewritten to `true` at patch time when the matching patch is applied. */
    public static boolean isPatchIncluded() { return false; }

    /** Memories: stacked Explore (Video Lane) feed card. */
    public static final String FLAG_MEMORIES_EXPLORE = "45763041";
    /** Memories: "Photo Puzzle — Let's play" mini-game card. */
    public static final String FLAG_PHOTO_PUZZLE = "45762615";
    /** Create tab: rotating storefront hero banner. */
    public static final String FLAG_HERO_BANNER = "45754250";
    /** Create tab: quick-action suggestion chips. */
    public static final String FLAG_SUGGESTION_CHIPS = "45774010";
    /** Create tab: Made For You promo carousel & suggestions shelf. */
    public static final String FLAG_MFY_PROMO_SHELF = "45815129";
    /** Account avatar: Google One subscriber ring highlight. */
    public static final String FLAG_GOOGLE_ONE_RING = "45531621";
    /** Account avatar: Google One blue aura subscriber ring. */
    public static final String FLAG_BLUE_AURA_RING = "45781251";

    public static final String[] ALL_DECLUTTER_FLAGS = new String[]{
            FLAG_MEMORIES_EXPLORE,
            FLAG_PHOTO_PUZZLE,
            FLAG_HERO_BANNER,
            FLAG_SUGGESTION_CHIPS,
            FLAG_MFY_PROMO_SHELF,
            FLAG_GOOGLE_ONE_RING,
            FLAG_BLUE_AURA_RING
    };

    private static final String SETTINGS_PREFS = "morphe_settings";
    /** Per-filter time the user switched it on. Written only by a toggle; device-bound, so not exported. */
    public static final String PREF_KEY_HIDDEN_SINCE_PREFIX = "morphe_comfort_hidden_since_";

    private ComfortCleanup() {
    }

    /** When this filter was switched on, or 0 when it is off or the time was not recorded. Read-only. */
    public static long hiddenSince(Context context, String flagId) {
        if (!isQuiet(context, flagId)) return 0L;
        try {
            return context.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)
                    .getLong(PREF_KEY_HIDDEN_SINCE_PREFIX + flagId, 0L);
        } catch (ClassCastException e) {
            return 0L;
        }
    }

    /**
     * @return true when the suppression override is active for this flag.
     */
    public static boolean isQuiet(Context context, String flagId) {
        SharedPreferences prefs = PhenotypeFlagManager.getPrefs(context);
        if (!prefs.contains(flagId)) {
            return false;
        }
        try {
            return !prefs.getBoolean(flagId, true);
        } catch (ClassCastException e) {
            return false;
        }
    }

    public static void setQuiet(Context context, String flagId, boolean quiet) {
        SharedPreferences prefs = PhenotypeFlagManager.getPrefs(context);
        SharedPreferences settings = context.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE);
        String sinceKey = PREF_KEY_HIDDEN_SINCE_PREFIX + flagId;
        if (quiet) {
            // Keep the original start when the filter is already on.
            if (!isQuiet(context, flagId) || !settings.contains(sinceKey)) {
                settings.edit().putLong(sinceKey, System.currentTimeMillis()).apply();
            }
            prefs.edit().remove(flagId).putBoolean(flagId, false).apply();
        } else {
            prefs.edit().remove(flagId).apply();
            settings.edit().remove(sinceKey).apply();
        }
    }

    public static int activeCount(Context context) {
        int count = 0;
        for (String flag : ALL_DECLUTTER_FLAGS) {
            if (isQuiet(context, flag)) {
                count++;
            }
        }
        return count;
    }

    public static boolean anyActive(Context context) {
        return activeCount(context) > 0;
    }

    public static void clearAll(Context context) {
        SharedPreferences.Editor edit = PhenotypeFlagManager.getPrefs(context).edit();
        for (String flag : ALL_DECLUTTER_FLAGS) {
            edit.remove(flag);
        }
        edit.apply();
        SharedPreferences.Editor since = context.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE).edit();
        for (String flag : ALL_DECLUTTER_FLAGS) {
            since.remove(PREF_KEY_HIDDEN_SINCE_PREFIX + flag);
        }
        since.apply();
    }

    public static String getSummary(Context context) {
        int count = activeCount(context);
        if (count == 0) {
            return "Off — stock Google Photos surfaces";
        }
        return count + " of " + ALL_DECLUTTER_FLAGS.length + " declutter filters active";
    }
}
