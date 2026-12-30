package app.template.extension.sofascore;

import java.util.Collections;
import java.util.List;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Hide in line-ups" (2026-12-24, both off by default): what a football player is drawn with on the pitch and in the
 * line-up lists. Each value passes through here right before Sofascore builds the player; an off switch gives it back.
 */
@SuppressWarnings("unused")
public final class Lineups {
    static final String RATINGS = "sofascore.lineup_hide_ratings";
    static final String EVENTS = "sofascore.lineup_hide_events";

    private Lineups() {
    }

    /** "Shows a rating" and "is the top rated player" (the halo around the best player's rating). */
    public static boolean rating(boolean shown) {
        return shown && !HevalSettings.isEnabled(RATINGS);
    }

    /** The second rating Sofascore shows while it tests a new formula. */
    public static Object rating(Object rating) {
        return HevalSettings.isEnabled(RATINGS) ? null : rating;
    }

    /** The cards and the substitution icon. */
    public static Object event(Object icon) {
        return HevalSettings.isEnabled(EVENTS) ? null : icon;
    }

    /** The icons of a player in the list: goals, assists and cards, or the substitutions. */
    public static List<?> icons(List<?> icons) {
        return HevalSettings.isEnabled(EVENTS) ? Collections.emptyList() : icons;
    }

    /** The number of goals, assists or own goals. */
    public static int event(int count) {
        return HevalSettings.isEnabled(EVENTS) ? 0 : count;
    }
}
