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

    public static void pointAt(String base) {
        ArcticShift.base = base;
        ArcticShift.reset();
        Thing.clock = NOW;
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
