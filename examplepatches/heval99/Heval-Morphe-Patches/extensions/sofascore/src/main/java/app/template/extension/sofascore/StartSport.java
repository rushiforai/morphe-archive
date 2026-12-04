package app.template.extension.sofascore;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * Runtime hook of "Start sport": the home sport getter asks once per process for the sport to start
 * on. The answer is stored in the app's own home-sport cache, so every later read, and the user's own
 * sport changes, behave as stock.
 */
@SuppressWarnings("unused")
public final class StartSport {

    static final String PREFIX = "sofascore.start_sport_";

    /** The sports offered, in the order they are checked. The patch lists the same slugs. */
    static final String[] SLUGS = {
        "football", "basketball", "tennis", "ice-hockey", "volleyball", "handball", "baseball",
        "american-football", "cricket", "motorsport", "rugby", "mma", "esports",
    };

    /** A yes/no question about a sport slug. */
    interface Check {
        boolean test(String slug);
    }

    private static boolean taken;

    private StartSport() { }

    /** The sport to start on, or null for the app's own choice (also on every call after the first). */
    public static synchronized String take() {
        if (taken) return null;
        taken = true;
        try {
            return pick(
                slug -> HevalSettings.isEnabled(PREFIX + slug.replace('-', '_')),
                SofascoreControls::isSportHidden);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(PREFIX + "pick", failure);
            return null;
        }
    }

    /** The first chosen sport that is not hidden; a hidden choice falls back to the app's own. */
    static String pick(Check chosen, Check hidden) {
        for (String slug : SLUGS) {
            if (chosen.test(slug)) return hidden.test(slug) ? null : slug;
        }
        return null;
    }
}
