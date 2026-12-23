package app.tikkamasalla.stremio.introskip;

/**
 * SP-259: a player that reports no episode length (the app's backup player, VLC through the Media3 hook, on a
 * Blu-ray .m2ts) is taken as playing only from a moving position: {@link #STEPS} samples in a row (1 to 3 s apart),
 * each advancing between a quarter and twice real time (plus {@link #SLACK_S}), {@link #MIN_ADVANCE_S} of position in all. A still,
 * backward or jumping position (pause, stall, seek) starts the count again. Pure, no Android classes.
 * <p>
 * {@link #scheduleSec} is NOT a length: it is the playhead plus {@link #AHEAD_S}, given only to the gates that decide
 * WHEN background work starts (the playing-episode search admission, the next-episode gate). It never reaches a skip,
 * a segment, a seek target or the search job's own length.
 */
public final class MovingClock {
    static final int STEPS = 3;
    static final double MIN_ADVANCE_S = 2.0, SLACK_S = 0.25, AHEAD_S = 600.0;
    /** Samples are at least a second apart (the poll runs every 200 ms; a coarse position must not read as still). */
    static final long MIN_GAP_MS = 1000L, MAX_GAP_MS = 3000L;

    private long lastAt = -1L;
    private double lastPos, advanced;
    private int steps;

    /** One poll: true while the position has been moving like playback (see the class note). */
    boolean update(long nowMs, double posSec) {
        if (lastAt >= 0L && nowMs >= lastAt && nowMs - lastAt < MIN_GAP_MS) return moving();
        long dt = lastAt < 0L ? -1L : nowMs - lastAt;
        double dp = posSec - lastPos;
        lastAt = nowMs;
        lastPos = posSec;
        double secs = dt / 1000.0;
        if (dt >= MIN_GAP_MS && dt <= MAX_GAP_MS && dp >= 0.25 * secs && dp <= 2.0 * secs + SLACK_S) {
            steps++;
            advanced += dp;
        } else {
            steps = 0;
            advanced = 0;
        }
        return moving();
    }

    boolean moving() {
        return steps >= STEPS && advanced >= MIN_ADVANCE_S;
    }

    /** The scheduling horizon for a length-less moving play (see the class note); 0 when not moving. */
    double scheduleSec(double posSec) {
        return moving() ? Math.max(0.0, posSec) + AHEAD_S : 0.0;
    }
}
