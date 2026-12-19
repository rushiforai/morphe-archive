package app.variablenine.archive.shift;

/** Lets tests of other packages point the archive client at a server of their own. */
public final class ShiftTesting {

    private static final String REAL = ArcticShift.base;

    private ShiftTesting() {
    }

    /**
     * The time the tests take it to be: a little after 1 800 000 000, the round number
     * their newest things are made at. The clock of the machine that runs them does not
     * matter then, whether it stands before that moment or long after it.
     */
    public static final long NOW = 1_800_000_000L + 3_600;

    /**
     * Points the client at a server, and has it forget everything it learned about the
     * one before. A question that is turned away is asked again after a moment here, and
     * not after the seconds it takes in the app.
     */
    public static void pointAt(String base) {
        ArcticShift.base = base;
        ArcticShift.reset();
        ArcticShift.againAfterMs = new long[]{20, 20, 20, 20, 20, 20, 20};
        ArcticShift.lookupAgainAfterMs = new long[]{20, 20};
        Thing.clock = NOW;
    }

    /** How long a search waits after each try that the archive was too busy for. One more try than waits. */
    public static void waits(long... ms) {
        ArcticShift.againAfterMs = ms;
    }

    /** How long an answer is kept that no page was waiting for any more. */
    public static void keepFor(long ms) {
        ArcticShift.keepMs = ms;
    }

    /** After how long a search begins no further try. */
    public static void longestSearch(long ms) {
        ArcticShift.longestSearchMs = ms;
    }

    /** The time for which the archive is left alone is over. How often it failed is not forgotten. */
    public static void pauseOver() {
        ArcticShift.pauseOver();
    }

    /** For how long it is remembered that the archive does not have a thing that was asked for by its id. */
    public static void rememberMissingFor(long ms) {
        Records.missingForMs = ms;
    }

    /** For tests that read the archive's records without asking a server for them. */
    public static void setTheTime() {
        Thing.clock = NOW;
    }

    public static void restore() {
        ArcticShift.base = REAL;
        ArcticShift.reset();
        Thing.clock = 0;
    }
}
