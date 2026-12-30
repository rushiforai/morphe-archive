package app.template.extension.flashscore;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Hide line-up ratings" ({@value #FEATURE_ID}, 2026-12-24). Patched where the line-ups read a player's or a team's
 * rating: the app already draws a line-up without ratings (competitions that have none), so a null rating is enough.
 */
@SuppressWarnings("unused")
public final class LineupRatings {
    static final String FEATURE_ID = "flashscore.lineup_hide_ratings";

    private LineupRatings() {
    }

    /** Patched: {@code rating}, or null while the switch is on. */
    public static Object filter(Object rating) {
        try {
            return HevalSettings.isEnabled(FEATURE_ID) ? null : rating;
        } catch (Throwable failure) {
            return rating;
        }
    }
}
