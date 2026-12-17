package app.morphe.extension.mapsautomotive.patches;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Whether a car speed read from a source not checked in a car (the TS car adapter on DiLink 5) matches the GPS speed,
 * so that it may go to Maps. One pair per new GPS fix, with the car speed read nearest to the fix's time (WheelSpeed).
 * At 20 km/h GPS or more a pair is in range when car / GPS is 0.85 to 1.2 (a display speed reads a few percent over
 * GPS). Passes when 12 of the last 15 such pairs are in range and their mean ratio is 0.9 to 1.1 (the scale Maps
 * learns against GPS). Once passed, a pair under 20 km/h GPS counts too, in range within 5 km/h, so that a speed stuck
 * above 0 while the car stops or crawls drops it; it drops when fewer than 8 of the last 15 are in range, which clears
 * the window: passing again takes 15 new pairs at 20 km/h or more. Before a pass, pairs under 20 km/h do not count
 * (a speed stuck at 0 would match a stopped car). A car speed stuck at 0, in another unit (mph: 0.62) or far off is out
 * of range. Kept for the process: Maps' location pipeline stopping and starting again does not reset it. Plain Java; all
 * methods synchronized (the posting thread writes, the report reads).
 */
final class SpeedGate {
    static final double MIN_GPS_KMH = 20, LOW = 0.85, HIGH = 1.2, SCALE_LOW = 0.9, SCALE_HIGH = 1.1, SLOW_TOLERANCE_KMH = 5;
    static final int WINDOW = 15, PASS_IN_RANGE = 12, KEEP_IN_RANGE = 8;
    static final int PASSED = 1, DROPPED = -1, UNCHANGED = 0;

    private final boolean[] window = new boolean[WINDOW];
    /** The pair's ratio, NaN for one under 20 km/h GPS. */
    private final double[] ratios = new double[WINDOW];
    private int filled, next, inRange;
    private boolean passed;
    private int pairs, slowPairs, ignoredSlow, inRangeTotal, passes, drops, scaleRefusals;
    private double inRangeRatioSum, lastRatio = Double.NaN;
    /** The window at the last pass or drop (before a drop clears it), for the log. */
    private String lastChange = "";

    /**
     * One pair of the car's and the GPS speed (km/h). {@link #PASSED} when the source passed with it, {@link #DROPPED}
     * when it dropped, {@link #UNCHANGED} otherwise, also for a pair that does not count.
     */
    synchronized int pair(double carKmh, double gpsKmh) {
        if (!(carKmh >= 0) || !(gpsKmh >= 0) || Double.isInfinite(carKmh) || Double.isInfinite(gpsKmh)) return UNCHANGED;
        boolean ok;
        double ratio;
        if (gpsKmh < MIN_GPS_KMH) {
            if (!passed) {
                ignoredSlow++;
                return UNCHANGED;
            }
            slowPairs++;
            ratio = Double.NaN;
            ok = Math.abs(carKmh - gpsKmh) <= SLOW_TOLERANCE_KMH;
        } else {
            ratio = carKmh / gpsKmh;
            lastRatio = ratio;
            ok = ratio >= LOW && ratio <= HIGH;
            if (ok) {
                inRangeTotal++;
                inRangeRatioSum += ratio;
            }
        }
        pairs++;
        if (filled == WINDOW) {
            if (window[next]) inRange--;
        } else {
            filled++;
        }
        window[next] = ok;
        ratios[next] = ratio;
        if (ok) inRange++;
        next = (next + 1) % WINDOW;
        if (!passed) {
            if (filled == WINDOW && inRange >= PASS_IN_RANGE) {
                double mean = windowMeanRatio();
                if (mean >= SCALE_LOW && mean <= SCALE_HIGH) {
                    passed = true;
                    passes++;
                    lastChange = describe();
                    return PASSED;
                }
                scaleRefusals++;
            }
        } else if (inRange < KEEP_IN_RANGE) {
            passed = false;
            drops++;
            lastChange = describe();
            filled = 0;
            next = 0;
            inRange = 0;
            return DROPPED;
        }
        return UNCHANGED;
    }

    synchronized boolean passed() {
        return passed;
    }

    /** The window at the last pass or drop, for the log: "12 of the last 15 in range 0.85-1.2, mean ratio 1.03, last 1.04". */
    synchronized String lastChange() {
        return lastChange;
    }

    synchronized String describe() {
        double mean = windowMeanRatio();
        return inRange + " of the last " + filled + " in range " + LOW + "-" + HIGH
                + (Double.isNaN(mean) ? "" : ", mean ratio " + round(mean))
                + (Double.isNaN(lastRatio) ? "" : ", last " + round(lastRatio));
    }

    // The mean ratio of the window's in-range pairs at 20 km/h or more, NaN without one.
    private double windowMeanRatio() {
        double sum = 0;
        int count = 0;
        for (int i = 0; i < filled; i++) {
            if (window[i] && !Double.isNaN(ratios[i])) {
                sum += ratios[i];
                count++;
            }
        }
        return count > 0 ? sum / count : Double.NaN;
    }

    synchronized JSONObject report() throws JSONException {
        double mean = windowMeanRatio();
        return new JSONObject()
                .put("passed", passed)
                .put("pairs", pairs)
                .put("slow_pairs", slowPairs)
                .put("ignored_slow", ignoredSlow)
                .put("in_range_last", inRange)
                .put("last", filled)
                .put("mean_ratio_last", Double.isNaN(mean) ? JSONObject.NULL : round(mean))
                .put("in_range_total", inRangeTotal)
                .put("mean_ratio_in_range", inRangeTotal > 0 ? round(inRangeRatioSum / inRangeTotal) : JSONObject.NULL)
                .put("last_ratio", Double.isNaN(lastRatio) ? JSONObject.NULL : round(lastRatio))
                .put("passes", passes)
                .put("drops", drops)
                .put("scale_refusals", scaleRefusals);
    }

    private static double round(double value) {
        return Math.round(value * 1000) / 1000.0;
    }
}
