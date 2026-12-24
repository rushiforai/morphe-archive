package app.morphe.extension.mapsautomotive.patches;

import android.os.SystemClock;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;

/**
 * The first question to Google about a guided route (patch "BYD battery"). During guidance Maps asks about once a minute
 * with the battery now and the metres driven on the route, and shows the battery on arrival from the answer. When the app
 * starts again during guidance, Maps takes the route up at once and asks before it has found the car on it: without the
 * metres the answer takes the whole route's energy off the battery now, and the battery on arrival is far too low until
 * the next answer (22 Dec 2026: 38% became 11%).
 * <p>
 * The first question about a route waits here until Maps has the car's place on it, {@link #WAIT_MS} at most: a car that
 * has not moved from the start, or has no GPS yet, is asked about as Maps does. The patch makes a held question due, so
 * Maps asks again at the next location. Later questions about the route always pass, and so do those with options (a road
 * closure the driver reports), which never come here.
 */
@SuppressWarnings("unused")
public final class RouteUpdate {
    private static final String TAG = "MorpheRouteUpdate";
    static final long WAIT_MS = 15000;

    /** The route asked about last, whether its first question passed, and when that one was held first (0: not held). */
    private static WeakReference<Object> route = new WeakReference<>(null);
    private static boolean passed;
    private static long heldAt;
    /** For the report: the first questions held, those that got the place, and the last one's wait and metres. */
    private static int held, placed;
    private static long lastWaitMs = -1, lastMeters = -1;

    private RouteUpdate() {
    }

    /**
     * Injection point: Maps is about to ask Google about [asked], with the car [meters] from the route's start (-1: no
     * place on it). True: not now.
     */
    public static synchronized boolean hold(Object asked, double meters) {
        try {
            if (!BydBatteryPatch.isActive() || asked == null) return false;
            long now = SystemClock.elapsedRealtime();
            if (route.get() != asked) {
                route = new WeakReference<>(asked);
                passed = false;
                heldAt = 0;
            }
            if (passed) return false;
            boolean known = meters > 0;
            if (!known && (heldAt == 0 || now - heldAt < WAIT_MS)) {
                if (heldAt == 0) {
                    heldAt = now;
                    held++;
                    ReportLog.i(TAG, "route update waits: Maps has no place on the route yet");
                }
                return true;
            }
            passed = true;
            if (heldAt == 0) return false;
            if (known) placed++;
            lastWaitMs = now - heldAt;
            lastMeters = Math.round(meters);
            ReportLog.i(TAG, "route update asked after " + lastWaitMs + " ms, " + lastMeters + " m from the route's start");
            return false;
        } catch (Throwable error) {
            passed = true;
            ReportLog.w(TAG, "route update asked as Maps does", error);
            return false;
        }
    }

    /** For the problem report. */
    static synchronized JSONObject report() throws JSONException {
        return new JSONObject()
                .put("held", held)
                .put("placed", placed)
                .put("last_wait_ms", lastWaitMs >= 0 ? lastWaitMs : JSONObject.NULL)
                .put("last_meters", lastMeters >= 0 ? lastMeters : JSONObject.NULL);
    }
}
