package app.morphe.extension.mapsautomotive.patches;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Process;

import org.json.JSONException;
import org.json.JSONObject;

import app.morphe.extension.shared.Utils;

/**
 * BYD wheel speed (patch "BYD motion sensors", switch "wheel_speed", which the problem report screen turns off): on by
 * default on a BYD while BYD battery runs with the BYD SDK, which reads the display speed (metric units only).
 * <p>
 * On an Android Automotive car Maps gets the car's speed (PERF_VEHICLE_SPEED) as a speed event on its event bus, at most
 * every 200 ms, negative in R. Its dead reckoning reads it next to the gyroscope and accelerometer (the native inertial
 * monitor, with a scale it learns against GPS speed, 0.9 to 1.1), and so does its "car moving" state. DiLink 3 has no
 * car service, so Maps never gets one. While Maps' location pipeline runs, from the point where it subscribes its dead
 * reckoning to that event (the patch hands over the bus there) to the deletion of its inertial monitor, this posts the
 * car's display speed in m/s every 200 ms the same way, negative in R. The display speed reads a few percent over GPS,
 * inside the scale Maps learns. Above 0 the gear is read with each speed; a speed above 0 in an unknown gear counts as a
 * failed read, so no speed goes out with a sign that may be wrong.
 * <p>
 * Nothing is posted until a read succeeds. Three failed reads in a row after a speed above 0, or the pipeline's stop,
 * post 0 once so that "moving" cannot stay on; then nothing until a read succeeds again. After 5 s of failed reads the
 * reads slow to one per 2 s. Posting runs on a thread of its own; a post that throws five times in a row stops the feed
 * until Maps restarts.
 */
@SuppressWarnings("unused")
public final class WheelSpeed {
    private static final String TAG = "MorpheWheelSpeed";
    static final long PERIOD_MS = 200;
    /** Failed reads in a row after which 0 is posted once. */
    static final int MISSES_FOR_ZERO = 3;
    /** After this many failed reads in a row (5 s) the reads come every {@link #SLOW_PERIOD_MS}. */
    static final int MISSES_TO_SLOW = 25;
    static final long SLOW_PERIOD_MS = 2000;
    private static final int FAILED_POSTS_TO_STOP = 5;

    private static final Object lock = new Object();
    /** Maps' event bus while its location pipeline runs; null otherwise. Changed under lock. */
    private static volatile Object bus;
    /** Raised under lock at each start and stop: a posting loop of an earlier one ends. */
    private static volatile int generation;
    private static Handler handler;
    private static volatile String status = "not started";
    private static volatile boolean broken;
    private static volatile int starts, stops, posts, zeros, failedReads, unknownGears, failedPosts, gearValue = BydGear.UNKNOWN;
    private static volatile float lastPosted = Float.NaN;
    /** elapsedRealtime (ms) of the last speed that reached Maps' bus, 0 = none yet (TunnelArrow). */
    static volatile long postedAtMs;
    private static volatile double maxKmh = -1;
    private static volatile long firstPostAt;
    // The posting thread only.
    private static BydGear gear;
    private static int missesInRow, postFailuresInRow;

    private WheelSpeed() {
    }

    /**
     * Injection point: right after Maps' location pipeline subscribes its dead reckoning to the speed event, with the
     * event bus it subscribed on. Cheap: no BYD call on Maps' thread.
     */
    public static void start(Object mapsBus) {
        try {
            if (mapsBus == null) return;
            if (!SafeMode.on(SafeMode.WHEEL_SPEED)) {
                status = "switched off for now";
                return;
            }
            if (!BydBatteryPatch.isByd()) {
                status = "not a BYD";
                return;
            }
            if (!BydBatteryPatch.readsBydSpeed()) {
                status = "BYD battery not running with the BYD SDK";
                return;
            }
            if (broken) return;
            synchronized (lock) {
                if (handler == null) {
                    HandlerThread thread = new HandlerThread("MorpheWheelSpeed", Process.THREAD_PRIORITY_BACKGROUND);
                    thread.start();
                    handler = new Handler(thread.getLooper());
                }
                bus = mapsBus;
                starts++;
                handler.post(new Tick(++generation, mapsBus));
                status = "running";
            }
            if (starts == 1) ReportLog.i(TAG, "Maps' location pipeline started: the car's speed goes to Maps every " + PERIOD_MS + " ms");
        } catch (Throwable error) {
            status = "start failed";
            ReportLog.w(TAG, "wheel speed not started", error);
        }
    }

    /** Whether Maps' location pipeline runs with the car's speed (TunnelArrow). */
    static boolean running() {
        return bus != null;
    }

    /** Injection point: right before Maps' location pipeline deletes its inertial monitor (the pipeline's stop). */
    public static void stop() {
        try {
            synchronized (lock) {
                Object stopped = bus;
                if (stopped == null) return;
                bus = null;
                stops++;
                generation++;
                handler.post(() -> {
                    if (lastPosted != 0 && !Float.isNaN(lastPosted)) postZero(stopped, "the pipeline stopped");
                    missesInRow = 0;
                });
                if (!broken) status = "stopped";
            }
        } catch (Throwable error) {
            ReportLog.w(TAG, "wheel speed stop failed", error);
        }
    }

    /**
     * Posts one speed event (m/s) on Maps' event bus. Replaced by the patch with Maps' own event and post call; as
     * compiled it does nothing.
     */
    public static void post(Object mapsBus, float metersPerSecond) {
    }

    /** One posting loop, from a start to the next start or stop. */
    private static final class Tick implements Runnable {
        private final int loop;
        private final Object loopBus;

        Tick(int loop, Object loopBus) {
            this.loop = loop;
            this.loopBus = loopBus;
        }

        @Override
        public void run() {
            if (loop != generation || broken) return;
            try {
                tick(loopBus);
            } catch (Throwable error) {
                ReportLog.w(TAG, "wheel speed tick failed", error);
            }
            if (loop == generation && !broken) handler.postDelayed(this, missesInRow >= MISSES_TO_SLOW ? SLOW_PERIOD_MS : PERIOD_MS);
        }
    }

    // The posting thread.
    private static void tick(Object current) {
        double kmh;
        try {
            kmh = BydBatteryPatch.speedKmh();
        } catch (Throwable error) {
            kmh = Double.NaN;
        }
        if (!Double.isNaN(kmh) && kmh > 0) {
            gearValue = readGear();
            if (gearValue == BydGear.UNKNOWN) {
                unknownGears++;
                kmh = Double.NaN;
            }
        }
        if (Double.isNaN(kmh)) {
            failedReads++;
            missesInRow++;
            if (missesInRow == MISSES_FOR_ZERO && lastPosted != 0 && !Float.isNaN(lastPosted)) {
                postZero(current, MISSES_FOR_ZERO + " failed speed or gear reads in a row");
            }
            if (missesInRow == MISSES_TO_SLOW) {
                status = "no speed reading";
                ReportLog.i(TAG, "no speed or gear reading for 5 s: reading every " + SLOW_PERIOD_MS + " ms until one comes");
            }
            return;
        }
        if (missesInRow >= MISSES_TO_SLOW) status = "running";
        missesInRow = 0;
        float speed = metersPerSecond(kmh, gearValue);
        if (send(current, speed)) {
            posts++;
            if (firstPostAt == 0) {
                firstPostAt = System.currentTimeMillis();
                ReportLog.i(TAG, "first speed posted to Maps: " + kmh + " km/h, gear " + BydGear.name(gearValue));
            }
            if (kmh > maxKmh) maxKmh = kmh;
        }
    }

    /** km/h to m/s, negative in R as on Android Automotive. Plain Java. */
    static float metersPerSecond(double kmh, int gear) {
        float speed = (float) (kmh / 3.6);
        return gear == BydGear.REVERSE ? -speed : speed;
    }

    private static void postZero(Object current, String why) {
        if (send(current, 0f)) {
            zeros++;
            ReportLog.i(TAG, "speed 0 posted to Maps: " + why);
        }
    }

    // The posting thread.
    private static boolean send(Object current, float speed) {
        try {
            post(current, speed);
            lastPosted = speed;
            postedAtMs = android.os.SystemClock.elapsedRealtime();
            CarSpeedTrail.add(speed);
            postFailuresInRow = 0;
            return true;
        } catch (Throwable error) {
            failedPosts++;
            if (++postFailuresInRow >= FAILED_POSTS_TO_STOP) {
                broken = true;
                status = "stopped after " + FAILED_POSTS_TO_STOP + " failed posts";
                ReportLog.w(TAG, "wheel speed stopped until Maps restarts: Maps' event bus refused " + FAILED_POSTS_TO_STOP
                        + " posts in a row", error);
            }
            return false;
        }
    }

    // The posting thread.
    private static int readGear() {
        try {
            if (gear == null) {
                gear = new BydGear();
                String gearStatus = gear.init(Utils.getContext());
                ReportLog.i(TAG, "gear for the speed's sign: " + gearStatus);
            }
            return gear.read();
        } catch (Throwable error) {
            return BydGear.UNKNOWN;
        }
    }

    static JSONObject report() throws JSONException {
        long first = firstPostAt;
        float last = lastPosted;
        double max = maxKmh;
        return new JSONObject()
                .put("status", status)
                .put("running", bus != null)
                .put("starts", starts)
                .put("stops", stops)
                .put("posts", posts)
                .put("zeros", zeros)
                .put("failed_reads", failedReads)
                .put("unknown_gears", unknownGears)
                .put("failed_posts", failedPosts)
                .put("last_mps", Float.isNaN(last) ? JSONObject.NULL : Math.round(last * 100) / 100.0)
                .put("max_kmh", max < 0 ? JSONObject.NULL : max)
                .put("gear", BydGear.name(gearValue))
                .put("first_post_at", first != 0 ? ReportBuilder.formatUtc(first) : JSONObject.NULL);
    }
}
