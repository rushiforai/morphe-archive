package app.tikkamasalla.stremio.oneahead;

/**
 * How a stored text-credits result (with the credits-over-story guard's facts) enters the merge,
 * beside {@link OneAheadGate#textCredits}, which stays as it was. Pure, no Android.
 *
 * <p>Rules added here: (1) a text start that is NOT automatic (button-only: the guard found no roll,
 * or the result has no guard decision) never moves a database credits start, which is an automatic
 * effect; (2) the optional end of the credits range is the stored end (a trailing stinger stays
 * playable), used only when it is a real end inside the file; (3) a theme-song credits range whose
 * start lies more than {@link #THEME_MOVE_MIN_S} before a roll the guard found is moved LATER to
 * the roll (never earlier), the same shape as the database move.
 */
public final class TextMerge {
    private TextMerge() {
    }

    /** A stored end counts only when it ends at least this far before the file does. */
    public static final double END_EOF_SLACK_S = 2.0;
    /** ... and leaves a range of at least this length. */
    public static final double END_MIN_RANGE_S = 15.0;
    /** The roll must start more than this much after the theme range's start for the theme to move. */
    public static final double THEME_MOVE_MIN_S = 8.0;
    /** The theme start moves later by at most this much. */
    public static final double THEME_MOVE_MAX_S = 120.0;
    /** A moved theme range keeps at least this much after the new start. */
    public static final double THEME_MIN_LEFT_S = 5.0;

    /**
     * {@link OneAheadGate#textCredits} with the guard's facts. {@code auto} = the stored result may be
     * skipped without a button ({@code TextResult.autoOk()}); {@code textEnd} NaN = no stored end.
     */
    public static OneAheadGate.TextCredits textCredits(boolean hasDb, double dbStart, double dbEnd,
                                                       double textStart, double textEnd, boolean auto,
                                                       double runtime) {
        OneAheadGate.TextCredits base = OneAheadGate.textCredits(hasDb, dbStart, dbEnd, textStart, runtime);
        if (base.kind == OneAheadGate.TextCredits.MOVE_DB_START) {
            return auto ? base : new OneAheadGate.TextCredits(OneAheadGate.TextCredits.NONE, 0, 0);
        }
        if (base.kind == OneAheadGate.TextCredits.ADD) {
            double end = usableEnd(base.start, textEnd, runtime);
            if (end != base.end) return new OneAheadGate.TextCredits(OneAheadGate.TextCredits.ADD, base.start, end);
        }
        return base;
    }

    /** The stored end when it is a real end inside the file, else the runtime. */
    public static double usableEnd(double start, double end, double runtime) {
        if (!finite(end) || !(runtime > 0)) return runtime;
        if (end > runtime - END_EOF_SLACK_S || end - start < END_MIN_RANGE_S) return runtime;
        return end;
    }

    /**
     * CR-20: true when the stored end is a real end inside the file (the guard found story after the
     * credits) that {@link #usableEnd} replaces by the runtime only because the range up to it is shorter
     * than {@link #END_MIN_RANGE_S}. The added range then runs over the story the guard found, so the
     * caller shows it as a button and never skips it by itself.
     */
    public static boolean endDropped(double start, double end, double runtime) {
        return finite(start) && finite(end) && runtime > 0 && end > start
                && end <= runtime - END_EOF_SLACK_S && end - start < END_MIN_RANGE_S;
    }

    /**
     * The new start of a theme-song credits range, or NaN when it stays. Moves only later, only for an
     * automatic text result whose roll was found, and only while the range keeps its last seconds.
     */
    public static double themeStart(double themeStart, double themeEnd, double textStart, double rollStart,
                                    boolean auto) {
        if (!auto || !finite(themeStart) || !finite(themeEnd) || !finite(textStart) || !finite(rollStart)) {
            return Double.NaN;
        }
        double to = Math.max(textStart, rollStart);
        if (rollStart - themeStart > THEME_MOVE_MIN_S && to - themeStart <= THEME_MOVE_MAX_S
                && themeEnd - to >= THEME_MIN_LEFT_S) {
            return to;
        }
        return Double.NaN;
    }

    private static boolean finite(double v) {
        return !Double.isNaN(v) && !Double.isInfinite(v);
    }
}
