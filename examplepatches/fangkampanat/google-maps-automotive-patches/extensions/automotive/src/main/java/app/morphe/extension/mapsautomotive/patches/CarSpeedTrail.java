package app.morphe.extension.mapsautomotive.patches;

import android.os.SystemClock;

/**
 * The car speeds that WheelSpeed (patch "BYD motion sensors") posted to Maps over the last seconds, with their
 * elapsedRealtime, for the smooth arrow: how far the car has driven since a fix, and how fast it drives now.
 * <p>
 * A speed holds from its sample until the next one (WheelSpeed posts every 200 ms). Negative in reverse, as posted.
 * Written on WheelSpeed's thread, read on the render thread; guarded by the class lock (a few doubles).
 */
public final class CarSpeedTrail {
    /** 64 samples at 200 ms: 12.8 s. */
    private static final int SIZE = 64;
    /** A speed older than this is not "now" any more (WheelSpeed stopped, Maps' bus refused it). */
    static final long FRESH_MS = 1_000L;

    private static final long[] atMs = new long[SIZE];
    private static final float[] speeds = new float[SIZE];
    private static int next, count;

    private CarSpeedTrail() {
    }

    /** From WheelSpeed after a speed (m/s) reached Maps' bus. */
    static void add(float metersPerSecond) {
        long now = SystemClock.elapsedRealtime();
        synchronized (CarSpeedTrail.class) {
            atMs[next] = now;
            speeds[next] = metersPerSecond;
            next = (next + 1) % SIZE;
            if (count < SIZE) count++;
        }
    }

    /** The newest speed (m/s) if it is at most {@link #FRESH_MS} old at {@code nowMs}, else NaN. */
    static synchronized double speedNow(long nowMs) {
        if (count == 0) return Double.NaN;
        int last = (next - 1 + SIZE) % SIZE;
        return nowMs - atMs[last] <= FRESH_MS ? speeds[last] : Double.NaN;
    }

    /** The speed (m/s) that held at {@code timeMs}, or NaN if the trail does not reach back that far. */
    static synchronized double speedAt(long timeMs) {
        if (count == 0) return Double.NaN;
        for (int k = 1; k <= count; k++) {
            int i = (next - k + SIZE) % SIZE;
            if (atMs[i] <= timeMs) return speeds[i];
        }
        return Double.NaN;
    }

    /**
     * Meters driven from {@code fromMs} to {@code toMs} by the trail (signed: negative in reverse), or NaN if the
     * trail does not reach back to {@code fromMs} or its newest speed is not fresh at {@code toMs}.
     */
    static synchronized double distance(long fromMs, long toMs) {
        if (count == 0 || toMs <= fromMs) return count == 0 ? Double.NaN : 0;
        int last = (next - 1 + SIZE) % SIZE;
        if (toMs - atMs[last] > FRESH_MS) return Double.NaN;
        int oldest = (next - count + SIZE) % SIZE;
        if (atMs[oldest] > fromMs) return Double.NaN;
        double meters = 0;
        long end = toMs;
        for (int k = 1; k <= count; k++) {
            int i = (next - k + SIZE) % SIZE;
            long start = Math.max(atMs[i], fromMs);
            if (end > start) meters += speeds[i] * (end - start) / 1000.0;
            if (atMs[i] <= fromMs) break;
            end = atMs[i];
        }
        return meters;
    }
}
