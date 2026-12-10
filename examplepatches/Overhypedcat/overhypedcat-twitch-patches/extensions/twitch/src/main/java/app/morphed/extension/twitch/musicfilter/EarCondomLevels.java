package app.morphed.extension.twitch.musicfilter;

import android.os.SystemClock;

/**
 * The Ear condom's levels of the last seconds, for its graph in the Options: written by the sound's thread (20 a
 * second), read by the graph as it draws. A ring of the newest KEPT.
 */
public final class EarCondomLevels {
    static final int KEPT = 400; // (20 a second: more than the graph's span)
    private static final long[] TIMES = new long[KEPT];
    private static final double[] LEVELS = new double[KEPT];
    private static int next, count;

    static final EarCondom.Report REPORT = db -> add(SystemClock.uptimeMillis(), db);

    private EarCondomLevels() {
    }

    private static long last;

    static synchronized void add(long t, double db) {
        // (the graph draws a gap over GAP_MS as a pause: logged, to tell pauses from the player's write rhythm)
        if (count > 0 && t - last > app.morphed.extension.twitch.ui.EarCondomGraph.GAP_MS && t - last < 5_000) {
            String gap = "Ear condom levels: " + (t - last) + " ms gap";
            android.util.Log.d("TwitchMorphed", gap);
            app.morphed.extension.twitch.patches.DebugLog.log(gap);
        }
        last = t;
        TIMES[next] = t;
        LEVELS[next] = db;
        next = (next + 1) % KEPT;
        if (count < KEPT) count++;
    }

    /** The levels told since `since` (uptime ms), oldest first: times into t, levels into db; how many. */
    public static synchronized int since(long since, long[] t, double[] db) {
        int n = 0;
        for (int i = 0; i < count && n < t.length; i++) {
            int at = (next - count + i + KEPT) % KEPT;
            if (TIMES[at] < since) continue;
            t[n] = TIMES[at];
            db[n] = LEVELS[at];
            n++;
        }
        return n;
    }

    static synchronized void clear() {
        next = 0;
        count = 0;
    }
}
