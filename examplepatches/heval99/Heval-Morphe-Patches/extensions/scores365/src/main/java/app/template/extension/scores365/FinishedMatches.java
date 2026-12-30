package app.template.extension.scores365;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Hide finished matches" on the All Scores page: the matches of one competition, right before the app turns
 * them into rows, without those that were played today and are over. Matches of other days stay (their page
 * would be empty), and so do postponed, abandoned and cancelled ones. My Scores is not filtered: a finished
 * match of a followed team is what that page is for. Fails to the stock list.
 */
@SuppressWarnings("unused")
public final class FinishedMatches {
    public static final String FEATURE = "scores365.hide_finished";

    /** The section of popular competitions; its competitions can be half expanded. */
    private static final String POPULAR = "POPULAR";

    private static volatile Method finished, abnormal, startTime, halfExpanded, gamesCount;
    private static volatile Field inHalfExpanded;

    private FinishedMatches() { }

    /**
     * Patched where the All Scores page asks for the matches of {@code competition} (a CompetitionObj) in
     * {@code section} (the page's section enum).
     */
    public static List filter(List items, Object competition, Object section) {
        try {
            if (items == null || items.isEmpty() || !HevalSettings.isEnabled(FEATURE)) return items;
            return withoutFinished(items, competition, section instanceof Enum && POPULAR.equals(((Enum<?>) section).name()),
                    System.currentTimeMillis());
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE, failure);
            return items;
        }
    }

    static List withoutFinished(List<?> items, Object competition, boolean popular, long now) throws Exception {
        List<Object> kept = new ArrayList<>(items.size());
        for (Object item : items) if (!finishedToday(gameOf(item), now)) kept.add(item);
        if (kept.size() == items.size()) return items;
        // A half expanded competition lists only the matches marked for it, above a "show all" row. When those are
        // all over, an empty list would take the competition away with the matches behind that row.
        boolean half = popular && competition != null && isHalfExpanded(competition);
        for (Object item : kept) if (!half || isInHalfExpanded(gameOf(item))) return kept;
        if (!kept.isEmpty()) return items;
        // The app may have loaded only some of the competition's matches so far.
        return competition != null && gamesCountOf(competition) > items.size() ? items : kept;
    }

    /** The match of a list item. Filled in by the patch: the item class has no stable name. */
    static Object gameOf(Object item) {
        return item;
    }

    static boolean finishedToday(Object game, long now) throws Exception {
        if (game == null) return false;
        Method isFinished = finished, isAbnormal = abnormal, getStart = startTime;
        if (isFinished == null || isAbnormal == null || getStart == null) {
            finished = isFinished = game.getClass().getMethod("isFinished");
            abnormal = isAbnormal = game.getClass().getMethod("isAbnormal");
            startTime = getStart = game.getClass().getMethod("getSTime");
        }
        if (!(Boolean) isFinished.invoke(game) || (Boolean) isAbnormal.invoke(game)) return false;
        Date start = (Date) getStart.invoke(game);
        return start != null && sameDay(start.getTime(), now);
    }

    /** Whether both times are on the same day on this phone. */
    static boolean sameDay(long first, long second) {
        Calendar one = Calendar.getInstance(), other = Calendar.getInstance();
        one.setTimeInMillis(first);
        other.setTimeInMillis(second);
        return one.get(Calendar.YEAR) == other.get(Calendar.YEAR) && one.get(Calendar.DAY_OF_YEAR) == other.get(Calendar.DAY_OF_YEAR);
    }

    private static boolean isHalfExpanded(Object competition) throws Exception {
        Method method = halfExpanded;
        if (method == null) halfExpanded = method = competition.getClass().getMethod("isHalfExpanded");
        return (Boolean) method.invoke(competition);
    }

    private static int gamesCountOf(Object competition) throws Exception {
        Method method = gamesCount;
        if (method == null) gamesCount = method = competition.getClass().getMethod("getGamesCount");
        return (Integer) method.invoke(competition);
    }

    private static boolean isInHalfExpanded(Object game) throws Exception {
        Field field = inHalfExpanded;
        if (field == null) inHalfExpanded = field = game.getClass().getField("showInHalfExpandedMode");
        return field.getBoolean(game);
    }
}
