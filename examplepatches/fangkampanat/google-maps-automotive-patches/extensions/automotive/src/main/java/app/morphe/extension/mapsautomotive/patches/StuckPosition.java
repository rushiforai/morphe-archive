package app.morphe.extension.mapsautomotive.patches;

import android.location.Location;
import android.location.LocationManager;
import android.os.SystemClock;

import org.json.JSONException;
import org.json.JSONObject;

import app.morphe.extension.shared.Utils;

/**
 * Stuck position fix (patch "Stuck position fix", switch "stuck_position", which the problem report screen turns off).
 * <p>
 * Seen on a Dolphin (parked): Maps' arrow stayed 4.2 km from the car for minutes while the GPS fixes it
 * received were good to 4 m, and Maps routed from there. It was right again after Maps was reopened. Maps' position engine
 * (its native location integrator) starts with the last fix and then takes back the road position Maps saved when the car
 * last stood still, with no look at how old or how far away that is; standing still, GPS did not pull it back. Where the
 * wrong position came from is not proven, so there are two parts:
 * <ul>
 * <li>When the engine starts with a fresh, good GPS fix, the saved road position is left out, and so is the last position
 * Maps accepted when that is more than {@link #FAR_M} m from the fix (it outlives a stop of the pipeline). Without a good
 * fix, as in a garage, both go in as Google does it.</li>
 * <li>While the car stands still and the arrow is more than {@link #FAR_M} m from good, steady GPS fixes for
 * {@link #STUCK_MS}, the engine is deleted and started again with Maps' own calls (the patch fills in {@link #restart}),
 * from the last fix, without the saved position and with the same route.</li>
 * </ul>
 * The hooks all run on Maps' location thread. The report and the log get distances, ages and counts, never a position, and
 * no position is stored.
 */
@SuppressWarnings("unused")
public final class StuckPosition {
    static final String TAG = "MorpheStuckPosition";
    /** Farther than this from a good GPS fix a position is wrong: a road the arrow snaps to is nearer than that. */
    static final double FAR_M = 200;
    /** A fix this accurate (m) counts as good. */
    static final float GOOD_ACCURACY_M = 20;
    /** The oldest fix that says where the car is when the engine starts. */
    static final long START_FIX_AGE_MS = 5_000;
    /** The oldest fix the arrow is compared with. The arrow itself may be older: Maps then still shows it. */
    static final long FRESH_MS = 3_000;
    /** How long the arrow must stay far from GPS. */
    static final long STUCK_MS = 10_000;
    /** The fixes of that time stay this close (m) to the first of them. */
    static final double STEADY_M = 50;
    /** The same when neither the car nor GPS gives a speed: then the steady fixes alone say that the car stands. */
    static final double STEADY_WITHOUT_SPEED_M = 15;
    static final long RESTART_GAP_MS = 60_000;
    /** Restarts while the car stands at one place. */
    static final int MAX_RESTARTS = 3;
    /** m/s: up to here the car stands, by its own speed or by GPS; above the second one it has moved. */
    private static final float CAR_STANDS = 0.05f, GPS_STANDS = 0.5f, CAR_MOVED = 0.3f, GPS_MOVED = 2f;
    static final int NONE = 0, FAR = 1, RESTART = 2, NEAR = 3;

    // Maps' location thread.
    private static final Watch watch = new Watch();
    private static Location lastFix;
    private static double arrowLat, arrowLng;
    /** elapsedRealtime (ms) of the arrow above, and of the last engine start whose first arrow is not compared yet; 0 = none. */
    private static long arrowAt, startAt;
    /** elapsedRealtime (ms) of the last {@link #check}, and of the last one before the pipeline stood still. */
    private static long checkedAt, checkedBeforeStop;
    private static boolean restarting, firstSeen, firstCompared;
    private static double firstLat, firstLng;
    // For the report.
    private static volatile boolean broken, far;
    private static volatile int starts, restarts, restartsRefused, savedUsed, savedLeftOut, firstLeftOut;
    private static volatile long distanceM = -1, farthestParkedM = -1, restartM = -1, restartAt, startFixAgeMs = -1, startFixAccuracyM = -1,
            startFirstM = -1, startArrowM = -1, firstAgeS = -1, firstToGpsM = -1;
    private static volatile String savedDecision, firstProvider;

    private StuckPosition() {
    }

    /** Whether the arrow is stuck away from GPS, from one comparison after another. Plain Java. */
    static final class Watch {
        private long farSince, standsSince, restartedAt;
        private double anchorLat, anchorLng, restartLat, restartLng;
        private int restartsHere;
        private boolean noted;

        /**
         * One comparison of the arrow with a good, fresh fix: {@link #RESTART} when the engine has to start again,
         * {@link #FAR} once when the arrow has been far for {@link #STUCK_MS}, {@link #NEAR} once when it is back after
         * either, else {@link #NONE}. [steady] is how far (m) the fixes may lie from the first of the {@link #STUCK_MS}.
         */
        int step(long now, double distance, double fixLat, double fixLng, boolean stands, boolean moved, double steady) {
            if (moved || restartsHere > 0 && metres(restartLat, restartLng, fixLat, fixLng) > FAR_M) restartsHere = 0;
            if (distance <= FAR_M) {
                boolean back = noted;
                pause();
                noted = false;
                return back ? NEAR : NONE;
            }
            if (farSince == 0) farSince = now;
            if (!stands) {
                standsSince = 0;
            } else if (standsSince == 0 || metres(anchorLat, anchorLng, fixLat, fixLng) > steady) {
                standsSince = now;
                anchorLat = fixLat;
                anchorLng = fixLng;
            }
            if (standsSince != 0 && now - standsSince >= STUCK_MS && restartsHere < MAX_RESTARTS
                    && (restartedAt == 0 || now - restartedAt >= RESTART_GAP_MS)) {
                restartedAt = now;
                restartLat = fixLat;
                restartLng = fixLng;
                standsSince = 0;
                noted = true;
                return RESTART;
            }
            if (!noted && now - farSince >= STUCK_MS) {
                noted = true;
                return FAR;
            }
            return NONE;
        }

        /** The engine did start again after {@link #RESTART}. */
        void restarted() {
            restartsHere++;
        }

        /** Nothing to compare now: the times start again. */
        void pause() {
            farSince = 0;
            standsSince = 0;
        }
    }

    /** Metres between two positions on a sphere. Plain Java. */
    static double metres(double lat1, double lng1, double lat2, double lng2) {
        double lat = Math.toRadians(lat2 - lat1) / 2, lng = Math.toRadians(lng2 - lng1) / 2;
        double a = Math.sin(lat) * Math.sin(lat)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.sin(lng) * Math.sin(lng);
        return 2 * 6_371_000 * Math.asin(Math.min(1, Math.sqrt(a)));
    }

    /** Injection point: every position Android gives Maps' location pipeline, before Maps looks at it. */
    public static void fix(Location location) {
        try {
            if (location == null) return;
            boolean gps = LocationManager.GPS_PROVIDER.equals(location.getProvider());
            if (gps) lastFix = location;
            if (!firstSeen) {
                firstSeen = true;
                firstProvider = location.getProvider();
                firstAgeS = ageMs(location) / 1000;
                firstLat = location.getLatitude();
                firstLng = location.getLongitude();
                ReportLog.i(TAG, "first position for Maps: " + firstProvider + ", " + firstAgeS + " s old, accuracy "
                        + (location.hasAccuracy() ? Math.round(location.getAccuracy()) + " m" : "unknown"));
            }
            if (!firstCompared && gps && good(location, FRESH_MS)) {
                firstCompared = true;
                firstToGpsM = Math.round(metres(firstLat, firstLng, location.getLatitude(), location.getLongitude()));
                ReportLog.i(TAG, "first good GPS fix: the first position was " + firstToGpsM + " m from it");
            }
        } catch (Throwable ignored) {
            // Maps goes on as without this.
        }
    }

    /** Injection point: every position Maps' location pipeline gives out (the arrow). */
    public static void arrow(double latitude, double longitude) {
        arrowLat = latitude;
        arrowLng = longitude;
        arrowAt = SystemClock.elapsedRealtime();
    }

    /**
     * Injection point: Maps' position engine starts, with the last position Maps accepted (NaN: none), which Maps is about
     * to give it. False leaves that position out: the engine then starts from the next fix.
     */
    public static boolean keepFirst(double latitude, double longitude) {
        try {
            starts++;
            startAt = SystemClock.elapsedRealtime();
            Location fix = goodStartFix();
            boolean none = Double.isNaN(latitude);
            startFirstM = none || fix == null ? -1 : Math.round(metres(latitude, longitude, fix.getLatitude(), fix.getLongitude()));
            boolean leaveOut = startFirstM > FAR_M && (restarting || SafeMode.on(SafeMode.STUCK_POSITION));
            if (leaveOut) firstLeftOut++;
            ReportLog.i(TAG, "position engine started (" + starts + "), GPS fix "
                    + (startFixAgeMs < 0 ? "none" : startFixAgeMs + " ms old, accuracy "
                    + (startFixAccuracyM >= 0 ? startFixAccuracyM + " m" : "unknown")) + ", Maps' last position "
                    + (none ? "none" : startFirstM < 0 ? "not compared" : startFirstM + " m from it") + (leaveOut ? ", left out" : ""));
            return !leaveOut;
        } catch (Throwable error) {
            ReportLog.w(TAG, "Maps' last position not checked", error);
            return true;
        }
    }

    /** Injection point: right before Maps gives a started position engine the saved road position. True leaves it out. */
    public static boolean skipSaved() {
        try {
            boolean leaveOut = restarting || SafeMode.on(SafeMode.STUCK_POSITION) && goodStartFix() != null;
            if (leaveOut) savedLeftOut++;
            else savedUsed++;
            savedDecision = restarting ? "left out: started again from GPS" : leaveOut ? "left out: good GPS fix"
                    : SafeMode.on(SafeMode.STUCK_POSITION) ? "used: no good GPS fix" : "used: switched off";
            ReportLog.i(TAG, "saved road position " + savedDecision);
            return leaveOut;
        } catch (Throwable error) {
            ReportLog.w(TAG, "saved road position not checked", error);
            return false;
        }
    }

    /**
     * Injection point: Maps' location check, at the end of every pass of its location pipeline, with the pipeline.
     * Starts the position engine again when the arrow is stuck.
     */
    public static void check(Object pipeline) {
        try {
            long now = SystemClock.elapsedRealtime();
            Location fix = lastFix;
            if (now - checkedAt > FRESH_MS) {
                // The pipeline stood still: the times start again, and an arrow from before does not count.
                watch.pause();
                checkedBeforeStop = checkedAt;
            }
            checkedAt = now;
            if (fix == null || !good(fix, FRESH_MS) || arrowAt == 0 || arrowAt <= checkedBeforeStop) {
                watch.pause();
                return;
            }
            double distance = metres(arrowLat, arrowLng, fix.getLatitude(), fix.getLongitude());
            distanceM = Math.round(distance);
            if (startAt != 0 && arrowAt >= startAt) {
                startAt = 0;
                startArrowM = distanceM;
                ReportLog.i(TAG, "first arrow after that start: " + distanceM + " m from GPS");
            }
            float car = WheelSpeed.freshSpeed(now);
            boolean stands, moved, noSpeed = Float.isNaN(car) && !fix.hasSpeed();
            if (!Float.isNaN(car)) {
                stands = Math.abs(car) <= CAR_STANDS;
                moved = Math.abs(car) > CAR_MOVED;
            } else {
                stands = noSpeed || fix.getSpeed() <= GPS_STANDS;
                moved = !noSpeed && fix.getSpeed() > GPS_MOVED;
            }
            if (stands && distanceM > farthestParkedM) farthestParkedM = distanceM;
            boolean on = SafeMode.on(SafeMode.STUCK_POSITION) && !broken;
            // Switched off, the distance is still noted for the report; nothing starts again.
            int step = watch.step(now, distance, fix.getLatitude(), fix.getLongitude(), stands && on, moved,
                    noSpeed ? STEADY_WITHOUT_SPEED_M : STEADY_M);
            if (step == NONE) return;
            far = step != NEAR;
            if (step == RESTART) {
                restartNow(pipeline);
            } else {
                ReportLog.i(TAG, step == FAR ? "the arrow has been far from GPS for " + STUCK_MS / 1000 + " s: " + distanceM + " m ("
                        + (stands ? "standing" : "driving") + ", GPS accuracy " + Math.round(fix.getAccuracy()) + " m, arrow set " + (now - arrowAt) + " ms ago)"
                        : "the arrow is back at GPS: " + distanceM + " m");
            }
            if (Utils.isContextSet()) ReportBuilder.saveSnapshot(Utils.getContext(), true);
        } catch (Throwable error) {
            ReportLog.w(TAG, "arrow not compared with GPS", error);
        }
    }

    private static void restartNow(Object pipeline) {
        long metres = distanceM, arrowAgeMs = SystemClock.elapsedRealtime() - arrowAt;
        boolean done = false;
        restarting = true;
        try {
            done = restart(pipeline);
        } catch (Throwable error) {
            broken = true;
            ReportLog.w(TAG, "position engine not started again; no more tries until Maps restarts", error);
            try {
                engineOff(pipeline);
            } catch (Throwable ignored) {
                // Nothing more to do here.
            }
        } finally {
            restarting = false;
        }
        if (done) {
            watch.restarted();
            restarts++;
            restartM = metres;
            restartAt = System.currentTimeMillis();
        } else {
            restartsRefused++;
        }
        ReportLog.i(TAG, "standing still with the arrow " + metres + " m from GPS for " + STUCK_MS / 1000 + " s (set " + arrowAgeMs + " ms ago): Maps' position engine "
                + (done ? "started again (" + restarts + ")" : broken ? "failed to start again" : "not started again (it does not run)"));
    }

    /**
     * Deletes Maps' position engine and starts it again; false when it does not run now. Replaced by the patch with Maps'
     * own calls; as compiled it does nothing.
     */
    public static boolean restart(Object pipeline) {
        return false;
    }

    /**
     * Tells Maps that its position engine is off, after a start that failed half way: Maps then shows the plain GPS
     * position instead of asking an engine that is not there, and starts one the next time it needs one. Replaced by the
     * patch; as compiled it does nothing.
     */
    public static void engineOff(Object pipeline) {
    }

    private static long ageMs(Location location) {
        return (SystemClock.elapsedRealtimeNanos() - location.getElapsedRealtimeNanos()) / 1_000_000;
    }

    private static boolean good(Location location, long maxAgeMs) {
        if (!location.hasAccuracy() || location.getAccuracy() > GOOD_ACCURACY_M) return false;
        long age = ageMs(location);
        return age >= -FRESH_MS && age <= maxAgeMs;
    }

    /**
     * The GPS fix that says where the car is now, or null without a fresh, good one: the last one Maps got, else Android's
     * last known one (the engine can start before Maps gets any). Keeps its age and accuracy for the report.
     */
    private static Location goodStartFix() {
        Location fix = lastFix;
        if (fix == null || !good(fix, START_FIX_AGE_MS)) {
            Location android = Utils.isContextSet() ? BydAltitude.lastGpsFix(Utils.getContext()) : null;
            if (fix == null || android != null && android.getElapsedRealtimeNanos() > fix.getElapsedRealtimeNanos()) fix = android;
        }
        startFixAgeMs = fix != null ? Math.max(0, ageMs(fix)) : -1;
        startFixAccuracyM = fix != null && fix.hasAccuracy() ? Math.round(fix.getAccuracy()) : -1;
        return fix != null && good(fix, START_FIX_AGE_MS) ? fix : null;
    }

    /** For the problem report (main process): distances in metres, ages and counts, no position. */
    static JSONObject report() throws JSONException {
        return new JSONObject()
                .put("on", SafeMode.on(SafeMode.STUCK_POSITION) && !broken)
                .put("arrow_to_gps_m", orNull(distanceM))
                .put("farthest_parked_m", orNull(farthestParkedM))
                .put("far_now", far)
                .put("engine_starts", starts)
                .put("restarts", restarts)
                .put("restarts_refused", restartsRefused)
                .put("last_restart_at", restartAt != 0 ? ReportBuilder.formatUtc(restartAt) : JSONObject.NULL)
                .put("last_restart_m", orNull(restartM))
                .put("saved_used", savedUsed)
                .put("saved_left_out", savedLeftOut)
                .put("saved_decision", savedDecision != null ? savedDecision : JSONObject.NULL)
                .put("start_fix_age_ms", orNull(startFixAgeMs))
                .put("start_fix_accuracy_m", orNull(startFixAccuracyM))
                .put("start_first_to_gps_m", orNull(startFirstM))
                .put("first_left_out", firstLeftOut)
                .put("start_arrow_to_gps_m", orNull(startArrowM))
                .put("first_provider", firstProvider != null ? firstProvider : JSONObject.NULL)
                .put("first_age_s", firstProvider != null ? (Object) firstAgeS : JSONObject.NULL)
                .put("first_to_gps_m", orNull(firstToGpsM));
    }

    private static Object orNull(long value) {
        return value >= 0 ? (Object) value : JSONObject.NULL;
    }
}
