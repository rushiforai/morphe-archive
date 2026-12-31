package app.morphe.extension.mapsautomotive.patches;

import android.location.Location;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Process;
import android.os.SystemClock;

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
 * inside the scale Maps learns. Above 0 the gear is read with each speed; a speed above 0 in an unknown gear, or over
 * 35 km/h in R, counts as a failed read, so no speed goes out with a sign that may be wrong.
 * <p>
 * Nothing is posted until a read succeeds. Three failed reads in a row after a speed above 0, or the pipeline's stop,
 * post 0 once so that "moving" cannot stay on; then nothing until a read succeeds again. After 5 s of failed reads the
 * reads slow to one per 2 s. Posting runs on a thread of its own; a post that throws five times in a row stops the feed
 * until Maps restarts.
 * <p>
 * Without the BYD SDK on Android 11 (DiLink 5, the Sealion 7) the speed and gear come from the TS car adapter
 * ({@link TsCarSpeed}), a source not checked in a car: it goes to Maps only while it matches the GPS speed
 * ({@link SpeedGate}; once a second a new GPS fix is paired with the speed read nearest to its time), so the first 15 s
 * or so above 20 km/h of each process post nothing, and a source that stops matching posts 0 once and then nothing until
 * it matches again. Until it matches, its gear is read once a second, for the report only.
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
    /** Below -10 m/s Maps (300005.E) ignores the car's speed until it restarts, so more than this in R is a failed read. */
    private static final double MAX_REVERSE_KMH = 35;
    private static final int FAILED_POSTS_TO_STOP = 5;
    static final int SOURCE_NONE = 0, SOURCE_BYD_SDK = 1, SOURCE_TS = 2;
    /** The TS speed is checked against GPS every this many ticks (1 s), with a fix at most 1.5 s old. */
    static final int GPS_CHECK_TICKS = 5;
    static final long MAX_FIX_AGE_NANOS = 1_500_000_000L;
    /** A GPS fix is paired with the TS speed read nearest to its time, at most this far from it. */
    static final long MAX_READ_GAP_NANOS = 300_000_000L;
    /** Under 20 km/h a fix counts only this accurate (m): a poor fix in a garage can read 10 to 30 km/h standing still. */
    static final float MAX_SLOW_FIX_ACCURACY_M = 20;
    /** The TS speed reads kept for that (3 s at 200 ms). */
    private static final int READS_KEPT = 15;
    /** The TS speed's check against GPS, kept for the process. */
    static final SpeedGate gate = new SpeedGate();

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
    /** Where the speed comes from: SOURCE_BYD_SDK, SOURCE_TS, or SOURCE_NONE before a start that posts. */
    private static volatile int source = SOURCE_NONE;
    private static volatile TsCarSpeed ts;
    // The posting thread only.
    private static BydGear gear;
    private static int missesInRow, postFailuresInRow, gpsTicks;
    private static long lastFixNanos;
    private static final long[] readNanos = new long[READS_KEPT];
    private static final double[] readKmh = new double[READS_KEPT];
    private static int readsNext, readsFilled;
    // GPS checks without a pair, for the report.
    private static volatile int noFix, oldFix, futureFix, noRead, poorSlowFix;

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
            boolean bydSdk = BydBatteryPatch.readsBydSpeed();
            boolean tsSource = !bydSdk && TsCarSpeed.available();
            // Before the probe starts: it then leaves connecting the TS adapter to this (readsTs).
            if (tsSource && !broken) source = SOURCE_TS;
            if (!bydSdk) {
                // Android 11 and newer only (DiLink 5): where else the car's speed can be read.
                CarSpeedProbe.start();
                if (!tsSource) {
                    status = "BYD battery not running with the BYD SDK";
                    return;
                }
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
                source = bydSdk ? SOURCE_BYD_SDK : SOURCE_TS;
                handler.post(new Tick(++generation, mapsBus));
                status = runningStatus();
            }
            if (starts == 1) {
                ReportLog.i(TAG, bydSdk ? "Maps' location pipeline started: the car's speed goes to Maps every " + PERIOD_MS + " ms"
                        : "Maps' location pipeline started: the TS car adapter's speed goes to Maps every " + PERIOD_MS
                        + " ms while it matches the GPS speed");
            }
        } catch (Throwable error) {
            status = "start failed";
            ReportLog.w(TAG, "wheel speed not started", error);
        }
    }

    /** Whether this reads the car's speed from the TS adapter, and so connects it (CarSpeedProbe). */
    static boolean readsTs() {
        return source == SOURCE_TS && !broken;
    }

    /** Whether Maps' location pipeline runs with the car's speed (TunnelArrow). */
    static boolean running() {
        return bus != null;
    }

    /** The speed (m/s, negative in R) that reached Maps within the last second, else NaN (StuckPosition). */
    static float freshSpeed(long now) {
        long at = postedAtMs;
        return running() && at != 0 && now - at <= 1000 ? lastPosted : Float.NaN;
    }

    /** Injection point: right before Maps' location pipeline deletes its inertial monitor (the pipeline's stop). */
    public static void stop() {
        try {
            stopWheelSpeed();
        } finally {
            // Apart, so neither can keep the wheel speed's stop from running.
            try {
                CarSpeedProbe.stop();
            } catch (Throwable ignored) {
            }
            try {
                MotionSensors.Drive.flush();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void stopWheelSpeed() {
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

    /** "running", or for the TS speed whether it matches GPS. */
    private static String runningStatus() {
        if (source != SOURCE_TS) return "running";
        return gate.passed() ? "running (TS speed matches GPS)" : "checking the TS speed against GPS";
    }

    // The posting thread.
    private static void tick(Object current) {
        boolean fromTs = source == SOURCE_TS;
        double kmh;
        try {
            kmh = fromTs ? tsSpeedKmh() : BydBatteryPatch.speedKmh();
        } catch (Throwable error) {
            kmh = Double.NaN;
        }
        if (fromTs) {
            try {
                keepRead(kmh);
                checkAgainstGps(current);
            } catch (Throwable error) {
                // Unchecked this second.
            }
        }
        // Until the TS speed matches GPS nothing goes to Maps; its gear is read once a second, for the report only.
        boolean holding = fromTs && !gate.passed();
        if (!Double.isNaN(kmh) && kmh > 0 && (!holding || gpsTicks % GPS_CHECK_TICKS == 0)) {
            gearValue = readGear(fromTs);
            if (gearValue == BydGear.UNKNOWN) {
                unknownGears++;
                kmh = Double.NaN;
            } else if (gearValue == BydGear.REVERSE && kmh > MAX_REVERSE_KMH) {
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
        if (missesInRow >= MISSES_TO_SLOW) status = runningStatus();
        missesInRow = 0;
        if (holding) return;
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
    private static double tsSpeedKmh() {
        TsCarSpeed reader = ts;
        if (reader == null) {
            // The head-up display opens before this connects to the car: both use the same adapter.
            if (!Utils.isContextSet() || HudCluster.opensFirst(Utils.getContext())) return Double.NaN;
            reader = new TsCarSpeed();
            String readerStatus = reader.init(Utils.getContext());
            ts = reader;
            ReportLog.i(TAG, "TS car adapter for the car's speed: " + readerStatus);
        }
        return reader.speedKmh();
    }

    // The posting thread: a TS speed read (NaN: none) and its time, for the pairing with GPS.
    private static void keepRead(double kmh) {
        if (Double.isNaN(kmh)) return;
        readNanos[readsNext] = SystemClock.elapsedRealtimeNanos();
        readKmh[readsNext] = kmh;
        readsNext = (readsNext + 1) % READS_KEPT;
        if (readsFilled < READS_KEPT) readsFilled++;
    }

    /** The posting thread: the TS speed read nearest to a time, at most 300 ms from it; NaN without one. */
    private static double readNear(long nanos) {
        double kmh = Double.NaN;
        long best = MAX_READ_GAP_NANOS;
        for (int i = 0; i < readsFilled; i++) {
            long gap = Math.abs(readNanos[i] - nanos);
            if (gap <= best) {
                best = gap;
                kmh = readKmh[i];
            }
        }
        return kmh;
    }

    /**
     * The posting thread, every tick with the TS speed: once a second, a new GPS fix at most 1.5 s old goes to the check
     * with the TS speed read nearest to its time. When the check drops after a pass, 0 is posted once.
     */
    private static void checkAgainstGps(Object current) {
        if (++gpsTicks % GPS_CHECK_TICKS != 0) return;
        Location fix = BydAltitude.lastGpsFix(Utils.getContext());
        if (fix == null || !fix.hasSpeed()) {
            noFix++;
            return;
        }
        long fixNanos = fix.getElapsedRealtimeNanos();
        if (fixNanos == lastFixNanos) return;
        lastFixNanos = fixNanos;
        long age = SystemClock.elapsedRealtimeNanos() - fixNanos;
        if (age < 0) {
            futureFix++;
            return;
        }
        if (age > MAX_FIX_AGE_NANOS) {
            oldFix++;
            return;
        }
        double gpsKmh = fix.getSpeed() * 3.6;
        if (gpsKmh < SpeedGate.MIN_GPS_KMH && !(fix.hasAccuracy() && fix.getAccuracy() <= MAX_SLOW_FIX_ACCURACY_M)) {
            poorSlowFix++;
            return;
        }
        double kmh = readNear(fixNanos);
        if (Double.isNaN(kmh)) {
            noRead++;
            return;
        }
        int change = gate.pair(kmh, gpsKmh);
        if (change == SpeedGate.UNCHANGED) return;
        status = runningStatus();
        if (change == SpeedGate.PASSED) {
            ReportLog.i(TAG, "TS car speed matches the GPS speed (" + gate.lastChange() + "): it goes to Maps every " + PERIOD_MS + " ms");
        } else {
            ReportLog.i(TAG, "TS car speed no longer matches the GPS speed (" + gate.lastChange() + "): Maps gets none until it does");
            if (lastPosted != 0 && !Float.isNaN(lastPosted)) postZero(current, "the TS speed stopped matching GPS");
        }
    }

    // The posting thread.
    private static int readGear(boolean fromTs) {
        if (fromTs) {
            TsCarSpeed reader = ts;
            return reader != null ? reader.gear() : BydGear.UNKNOWN;
        }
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
        TsCarSpeed reader = ts;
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
                .put("first_post_at", first != 0 ? ReportBuilder.formatUtc(first) : JSONObject.NULL)
                .put("source", source == SOURCE_TS ? "ts_adapter" : source == SOURCE_BYD_SDK ? "byd_sdk" : JSONObject.NULL)
                .put("ts", reader != null ? reader.report() : JSONObject.NULL)
                .put("gps_check", source == SOURCE_TS ? gate.report()
                        .put("no_fix", noFix)
                        .put("old_fix", oldFix)
                        .put("future_fix", futureFix)
                        .put("no_read", noRead)
                        .put("poor_slow_fix", poorSlowFix) : JSONObject.NULL);
    }
}
