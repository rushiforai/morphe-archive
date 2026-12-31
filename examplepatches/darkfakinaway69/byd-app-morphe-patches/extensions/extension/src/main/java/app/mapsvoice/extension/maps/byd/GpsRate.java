package app.mapsvoice.extension.maps.byd;

import java.util.Arrays;

/**
 * Finds out how often the car's GPS gives a fix, from the fixes Maps gets.
 * <p>
 * Only right after Maps asked faster than any car delivers (it does so during guidance): while it asks once a second, every
 * car looks like one fix a second. A faster rate than that can only be the car's own, so it counts at once. About one a
 * second can still be a slow request (guidance ended meanwhile), so it only counts once two measurements say so.
 */
final class GpsRate {
    /** Maps asks at least this often: what comes back is the car's own rate. */
    static final long FAST_MS = 200;
    /** From here on it may be Maps' own slow request. */
    static final long DOUBTFUL_MS = 900;
    /** How many gaps between fixes make a measurement, how long it may take, and the gaps that count. */
    private static final int SAMPLES = 40;
    private static final long LONGEST_MS = 90_000, SHORTEST_GAP_MS = 50, LONGEST_GAP_MS = 3000;

    private final long[] gaps = new long[SAMPLES];
    private int count, slow;
    /** When this measurement started, -1: none is running. */
    private long since = -1;
    private long last = -1;

    /** Maps asks for a fix every [ms], at [now] (elapsed ms). */
    synchronized void asked(long ms, long now) {
        if (ms > FAST_MS || since >= 0 && now - since <= LONGEST_MS) return;
        since = now;
        count = 0;
        last = -1;
    }

    /** A fix of [time] (elapsed ms). The car's rate (ms) once it is known, else 0. */
    synchronized long fix(long time) {
        if (since < 0) return 0;
        if (time - since > LONGEST_MS) {   // too few fixes: the next fast request starts again
            since = -1;
            return 0;
        }
        long gap = time - last;
        boolean first = last < 0;
        last = time;
        if (first || gap < SHORTEST_GAP_MS || gap > LONGEST_GAP_MS) return 0;
        gaps[count++] = gap;
        if (count < SAMPLES) return 0;
        since = -1;
        long[] sorted = gaps.clone();
        Arrays.sort(sorted);
        long rate = Math.max(100, Math.round(sorted[SAMPLES / 2] / 100.0) * 100);
        if (rate >= DOUBTFUL_MS && ++slow < 2) return 0;
        return rate;
    }
}
