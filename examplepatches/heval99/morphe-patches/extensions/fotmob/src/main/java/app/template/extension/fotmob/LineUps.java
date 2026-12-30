package app.template.extension.fotmob;

import java.util.ArrayList;
import java.util.List;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Hide in line-ups" (2026-12-24): what the line-up drawing code reads. FotMob's models stay as they are, so the
 * player sheet, the statistics and the ratings elsewhere keep their values. FotMob draws "no rating" and "no events"
 * itself: many matches have neither.
 */
@SuppressWarnings({"unused", "rawtypes"})
public final class LineUps {
    static final String RATINGS = "fotmob.lineup_hide_ratings";
    static final String EVENTS = "fotmob.lineup_hide_events";
    /** LineupFilter's constant of the team of the week, which is about nothing but the ratings. */
    static final String TEAM_OF_THE_WEEK = "TOTW";

    private LineUps() {
    }

    /** Before a player's rating or best-player mark is read; {@code filter} is what the pitch shows (a LineupFilter). */
    public static boolean hidesRatings(Object filter) {
        return HevalSettings.isEnabled(RATINGS) && !isTeamOfTheWeek(filter);
    }

    static boolean isTeamOfTheWeek(Object filter) {
        return filter instanceof Enum && TEAM_OF_THE_WEEK.equals(((Enum) filter).name());
    }

    /** The team's average rating above the line-up. */
    public static Double teamRating(Double rating) {
        return HevalSettings.isEnabled(RATINGS) ? null : rating;
    }

    /** The goals, assists and cards of one player: the list the drawing code gets while the switch is on, else null. */
    public static ArrayList events() {
        return HevalSettings.isEnabled(EVENTS) ? new ArrayList() : null;
    }

    /** The substitutions drawn at a player on the pitch. */
    public static List substitutions(List events) {
        return HevalSettings.isEnabled(EVENTS) ? null : events;
    }
}
