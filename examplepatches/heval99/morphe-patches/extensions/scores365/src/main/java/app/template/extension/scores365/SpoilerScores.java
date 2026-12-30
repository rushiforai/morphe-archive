package app.template.extension.scores365;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;

/**
 * The scores of marked matches outside the match lists and the match page header: brackets, team pages, tips, head
 * to head, form chips and the rest. The patch sends every read of GameObj's score getters outside GameObj through
 * these methods, which answer what the app itself holds for a match without a score. The game keeps its real values,
 * so sorting, updates and full time work as before.
 */
@SuppressWarnings("unused")
public final class SpoilerScores {
    /** GameObj's own value for "no winner yet". */
    private static final int NO_WINNER = -1;
    /** The app's own value for a missing score. */
    private static final int NO_SCORE = -1;
    /** GameObj's own value for "nobody has the ball" (or serves, or bats). */
    private static final int NO_POSSESSION = -1;

    /** The one ScoreObj hidden matches share, so two reads of a hidden score are equal to the app. */
    private static volatile Object hiddenScore;
    private static volatile Object[] hiddenPair;

    private SpoilerScores() {
    }

    private static boolean hides(int surface, Object game) {
        return SpoilerFree.isSurfaceOn(surface) && SpoilerFree.hidesGame(game);
    }

    /** For what match rows and the match page header draw with the same code: either switch hides it in both. */
    private static boolean hidesPlay(Object game) {
        return (SpoilerFree.isSurfaceOn(SpoilerFree.SURFACE_LISTS) || SpoilerFree.isSurfaceOn(SpoilerFree.SURFACE_MATCH_HEADER))
                && SpoilerFree.hidesGame(game);
    }

    /** {@code real} (a ScoreObj[]) with the app's "no score" in every place. */
    static Object[] mask(Object[] real) throws Exception {
        Object[] pair = hiddenPair;
        Class<?> type = real.getClass().getComponentType();
        if (pair != null && pair.length == real.length && pair.getClass().getComponentType() == type) return pair;
        Object score = hiddenScore;
        if (!type.isInstance(score)) hiddenScore = score = type.getConstructor(double.class).newInstance((double) NO_SCORE);
        Object[] masked = (Object[]) Array.newInstance(type, real.length);
        java.util.Arrays.fill(masked, score);
        hiddenPair = masked;
        return masked;
    }

    public static Object[] scores(Object game, Object[] real) {
        if (real == null || real.length == 0 || !hides(SpoilerFree.SURFACE_OTHER, game)) return real;
        try {
            return mask(real);
        } catch (Throwable failure) {
            // Only a changed ScoreObj gets here, which the patch checks. A null or empty array would crash the screen.
            SpoilerFailures.report("scores", SpoilerFree.SURFACE_FEATURES[SpoilerFree.SURFACE_OTHER], failure);
            return real;
        }
    }

    /**
     * The empty list of a hidden match. The app asks for the list again after it checked the size, and the match can
     * start in between: then the numbers it reads are the missing score.
     */
    static final class NoScores extends ArrayList<Object> {
        @Override
        public Object get(int index) {
            return (double) NO_SCORE;
        }
    }

    public static ArrayList<?> aggregatedScore(Object game, ArrayList<?> real) {
        return real != null && hides(SpoilerFree.SURFACE_OTHER, game) ? new NoScores() : real;
    }

    /** Red cards and the like in match rows and the match page header. */
    public static List<?> majorEvents(Object game, List<?> real) {
        return real != null && hidesPlay(game) ? new ArrayList<>() : real;
    }

    /** The red card counts, which are shown when the events name none. */
    public static int[] redCards(Object game, int[] real) {
        return real != null && hidesPlay(game) ? null : real;
    }

    /** The last goal or card, which match rows and the header flash. */
    public static Object latestNotification(Object game, Object real) {
        return real != null && hidesPlay(game) ? null : real;
    }

    /** The VAR check match rows and the header flash. */
    public static ArrayList<?> varEvents(Object game, ArrayList<?> real) {
        return real != null && hidesPlay(game) ? null : real;
    }

    /** The status a row with set scores (tennis, volleyball) writes without the shared status text. */
    public static String statusName(Object game, String real) {
        CharSequence blank = SpoilerFree.statusText(game);
        return blank == null ? real : blank.toString();
    }

    /** Who has the ball, serves or bats. */
    public static int possession(Object game, int real) {
        return hidesPlay(game) ? NO_POSSESSION : real;
    }

    /** Baseball's inning, bases, balls and outs: without it the app shows the row and header of any other sport. */
    public static Object baseballStatus(Object game, Object real) {
        return real != null && hidesPlay(game) ? null : real;
    }

    /** Basketball's team fouls and "BONUS" in the match page header. */
    public static Object teamFouls(Object game, Object real) {
        return real != null && hides(SpoilerFree.SURFACE_MATCH_HEADER, game) ? null : real;
    }

    /** Hockey's power play in the match page header. */
    public static Object hockeyStrength(Object game, Object real) {
        return real != null && hides(SpoilerFree.SURFACE_MATCH_HEADER, game) ? null : real;
    }

    /** The statistics the match page header takes hockey's shots from. */
    public static Object[] headerStatistics(Object game, Object[] real) {
        return real != null && hides(SpoilerFree.SURFACE_MATCH_HEADER, game) ? null : real;
    }

    /** The shoot-out score of a bracket cell. */
    public static String penaltyScore(Object game, String real) {
        return real != null && hides(SpoilerFree.SURFACE_OTHER, game) ? null : real;
    }

    /**
     * The tie-break points of a set, which match rows read from the field. Empty, not null: the row reads the field
     * again after its null check, and the match can start in between.
     */
    public static ArrayList<?> extraScore(Object game, ArrayList<?> real) {
        return real != null && hides(SpoilerFree.SURFACE_OTHER, game) ? new ArrayList<>() : real;
    }

    /** The address of the match page's summary pop-up. */
    public static String gameSummary(Object game, String real) {
        return real != null && hides(SpoilerFree.SURFACE_MATCH_HEADER, game) ? null : real;
    }

    /** The clips behind the match page's floating stories button, which it reads from the field. */
    public static ArrayList<?> stories(Object game, ArrayList<?> real) {
        return real != null && hides(SpoilerFree.SURFACE_MATCH_HEADER, game) ? null : real;
    }

    public static int singleScore(Object game, int real) {
        return hides(SpoilerFree.SURFACE_OTHER, game) ? NO_SCORE : real;
    }

    public static String singleStringScore(Object game, String real) {
        return hides(SpoilerFree.SURFACE_OTHER, game) ? "" : real;
    }

    public static int winner(Object game, int real) {
        return hides(SpoilerFree.SURFACE_WINNER, game) ? NO_WINNER : real;
    }

    public static int toQualify(Object game, int real) {
        return hides(SpoilerFree.SURFACE_WINNER, game) ? 0 : real;
    }

    public static String winDescription(Object game, String real) {
        return real != null && hides(SpoilerFree.SURFACE_WINNER, game) ? "" : real;
    }

    /**
     * Patched into GameExtensionsKt's score text (GameObj, boolean), which turns a missing score into 0: the kickoff
     * time for a hidden match, else null (the stock text).
     */
    public static String text(Object game) {
        return hides(SpoilerFree.SURFACE_OTHER, game) ? SpoilerFree.kickoff(game) : null;
    }

    /** Patched into ScoreObj.getStringScore(): true (an empty text) for the score hidden matches get. */
    public static boolean isHidden(Object score) {
        return score != null && score == hiddenScore;
    }

    /** Whether {@code score} is the missing score a hidden match gets; the app itself stays stock until one is hidden. */
    private static boolean isMissing(int score) {
        return score == NO_SCORE && hiddenScore != null;
    }

    /** Patched in for String.valueOf(int) on a score: a dash instead of "-1". */
    public static String scoreText(int score) {
        return isMissing(score) ? "-" : String.valueOf(score);
    }

    /** Patched in for String.valueOf(Object) on a boxed score, which can be null. */
    public static String scoreText(Object score) {
        return score instanceof Integer ? scoreText(((Integer) score).intValue()) : String.valueOf(score);
    }

    /** Patched in for StringBuilder.append(int) on a score. */
    public static StringBuilder appendScore(StringBuilder text, int score) {
        return text.append(scoreText(score));
    }

    /**
     * Patched in where a video highlights list adds a card ({@code row}, which holds its game): the card of a hidden
     * match, with its picture and its video, is left out.
     */
    public static boolean addVideo(ArrayList<Object> rows, Object row) {
        return !hidesVideo(row) && rows.add(row);
    }

    private static boolean hidesVideo(Object row) {
        try {
            return row != null && hides(SpoilerFree.SURFACE_OTHER, SpoilerFree.gameOf(row));
        } catch (Throwable failure) {
            SpoilerFailures.report("addVideo", SpoilerFree.SURFACE_FEATURES[SpoilerFree.SURFACE_OTHER], failure);
            return false;
        }
    }

    /** Patched into the app's "home + separator + away" text: true shows only the separator, not "-1 - -1". */
    public static boolean bothHidden(int home, int away) {
        return isMissing(home) && isMissing(away);
    }
}
