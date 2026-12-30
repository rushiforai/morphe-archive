package app.template.extension.flashscore;

import java.util.Calendar;
import java.util.TimeZone;

import app.template.extension.hevalcontrols.QuietHours;

/**
 * What the list filters and the long-press entries read from a match (2026-12-24). The methods marked "patched" are
 * stubs: the patch rewrites their bodies with the app's R8 names. Each takes the app's event model, which
 * {@link CompetitionFilter#eventModel} (lists) and {@link SpoilerFree#eventModel} (rows) answer.
 */
@SuppressWarnings("unused")
public final class MatchInfo {
    /** The app's stage types: Scheduled 1, Live 2, Finished 3. */
    static final int SCHEDULED = 1, FINISHED = 3;
    /** The stages of a match that was played to a result: Finished, Retired, Walkover, AfterET, AfterPen, Awarded. */
    private static final int[] PLAYED = {3, 8, 9, 10, 11, 54};

    private MatchInfo() {
    }

    /** Patched: the stage type id of {@code model}. */
    public static int stageType(Object model) {
        return 0;
    }

    /** Patched: the stage id of {@code model} (finer than the type: Postponed 4, AfterPen 11, ...). */
    public static int stage(Object model) {
        return 0;
    }

    /** Patched: the kick-off of {@code model} in seconds since 1970 (0 when unknown). */
    public static int startSeconds(Object model) {
        return 0;
    }

    /** Patched: the home side's plain name, or null. */
    public static String homeName(Object model) {
        return null;
    }

    /** Patched: the away side's plain name, or null. */
    public static String awayName(Object model) {
        return null;
    }

    /**
     * Whether the ids mean "played to a result". The app files postponed, cancelled and abandoned matches and the
     * rest days of a longer match under the same type, so only the known results count; a new stage stays visible.
     */
    static boolean isPlayed(int stageType, int stage) {
        if (stageType != FINISHED) return false;
        for (int played : PLAYED) if (stage == played) return true;
        return false;
    }

    /**
     * Whether a match that has not started or was played to a result starts outside {@code range} (minutes after midnight
     * in {@code zone}, see {@link QuietHours#contains}). Every other match is inside: live, postponed, interrupted, of an
     * unknown state or without a start.
     */
    static boolean startsOutside(int[] range, int stageType, int stage, int startSeconds, TimeZone zone) {
        if (startSeconds <= 0 || stageType != SCHEDULED && !isPlayed(stageType, stage)) return false;
        long millis = startSeconds * 1000L;
        int minute = (int) ((millis + zone.getOffset(millis)) / 60_000 % (24 * 60));
        return !QuietHours.contains(range, minute);
    }

    /** Whether {@code startSeconds} and {@code nowMillis} are on one calendar day in {@code zone}. */
    static boolean sameDay(int startSeconds, long nowMillis, TimeZone zone) {
        if (startSeconds <= 0) return false;
        Calendar start = Calendar.getInstance(zone);
        start.setTimeInMillis(startSeconds * 1000L);
        Calendar now = Calendar.getInstance(zone);
        now.setTimeInMillis(nowMillis);
        return start.get(Calendar.YEAR) == now.get(Calendar.YEAR) && start.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR);
    }
}
