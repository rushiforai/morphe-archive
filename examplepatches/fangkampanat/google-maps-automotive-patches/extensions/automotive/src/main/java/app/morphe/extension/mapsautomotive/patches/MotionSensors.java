package app.morphe.extension.mapsautomotive.patches;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.shared.Utils;

/**
 * BYD motion sensors (patch "BYD motion sensors", switch "motion_sensors", which the problem report screen turns off):
 * on by default on a BYD that has the sensors below.
 * <p>
 * Maps' inertial stage (dead reckoning between GPS fixes) starts only with an uncalibrated gyroscope (type 16), which
 * BYD DiLink 3 lacks, so Maps uses no motion sensor there. The Dolphin's head unit has two IMUs (a car
 * probe): smi130 in the turning screen, whose accelerometer reports one fixed value, and smi230, fixed in the car,
 * which the car's own dead reckoning reads every 20 ms. The Seal's head unit has an smi130 in the turning screen too
 * (its accelerometer also reports one fixed value), and its IMU fixed in the car is a second smi130 whose sensors
 * carry the same "-iner" names (a drive log: gravity on its z axis, the car's turns on its gyroscope's z axis, while the
 * screen's gyroscope sees them on y). The Sealion 7 (DiLink 5, vehicle type Di5.0_DXF_W, issue #33) has one IMU only, an
 * SMI230 named "3D gyroscope SMI230" and "3D accelerometer SMI230" (an owner's report); that pair is taken on that
 * vehicle type only, since such a lone IMU may sit in a turning screen on other models. In the Sealion 7 it is fixed in
 * the car (the drive summary below: gravity and the turns stay on z). On a BYD with one of these pairs, Maps' inertial input gets it:
 * the gyroscope as its type 16 (Maps reads values 0-2 and subtracts a bias only when there are 6, so none) and the
 * accelerometer as its default one. Android's gravity and linear acceleration are left out, as on a phone without
 * them: on the Dolphin and the Seal Android builds them from the screen's IMU, on other axes; on the Sealion 7 they
 * come from the same SMI230, but BYD's dispatch turns gravity too (only the accelerometer is turned back), and Maps
 * asks for them before the turn check has run. Maps' 5 ms requests for the pair are asked at 20 ms,
 * so the chip keeps the rate the car's dead reckoning set.
 * <p>
 * BYD's sensor dispatch turns accelerometer and gravity values a quarter turn (x' = y, y' = -x) for every listener
 * except the window manager's orientation listener; gyroscope values pass as the chip gives them. When Maps builds its
 * inertial input, two short listeners of ours compare the same events as an app sees them and as that exception sees
 * them. If they differ by exactly that turn, Maps' accelerometer values are turned back onto the gyroscope's axes; if
 * they are the same, nothing is turned. If the check ends any other way, Maps does without the car's sensors (they are
 * not registered, or are taken off Maps' listener), as without a gyroscope. A check that saw no event at all (Maps
 * started without a screen at a wake-up, and Android sends no accelerometer events then: 10 of 22 starts in an
 * owner's report) runs again when Maps next registers the pair, with the screen on: on Maps' thread for up to 500 ms (3
 * times per process, 5 s apart), and Maps' registration then goes ahead or is refused by that result; when Maps
 * registers on the main thread, on a thread of its own instead, and a pass within 2 s registers Maps' refused listener
 * late (see startLateCheck).
 * <p>
 * The choice is made once, when Maps builds its inertial input; the report screen restarts Maps after a switch change.
 * <p>
 * Drive summary (report field "drive", a log line every 5 min of gyroscope events and when Maps stops listening): from
 * the pair's events as Maps gets them (the accelerometer after any turn back), the accelerometer's mean, spread and
 * changes per axis (a frozen accelerometer never changes), gravity's axis and the tilt from it, and the gyroscope's RMS
 * and turn seconds per axis (see Drive). Where the IMU sits shows in gravity's axis and tilt: z with a small tilt for a
 * unit lying flat (the Dolphin's and the Seal's car IMUs), x or y for an upright screen, and a screen turned during the
 * drive changes gravity's axis between windows ("gravity_axis_changes"). "turns_on_gravity_axis" only shows that the
 * accelerometer and gyroscope share axes.
 */
@SuppressWarnings("unused")
public final class MotionSensors {
    private static final String TAG = "MorpheMotionSensors";
    /** Sensor.TYPE_GYROSCOPE_UNCALIBRATED: the gyroscope Maps' inertial stage takes. */
    static final int TYPE_GYROSCOPE_UNCALIBRATED = 16;
    private static final String LIMITED_AXES_GYRO = "android.sensor.gyroscope_limited_axes_uncalibrated";
    /** The Sealion 7's ro.vehicle.type. */
    static final String SEALION_7 = "Di5.0_DXF_W";
    /**
     * The IMUs fixed in the car, {gyroscope, accelerometer, the only vehicle type or null for any}: the Dolphin's smi230,
     * the Seal's second smi130 and the Sealion 7's SMI230.
     */
    static final String[][] CAR_PAIRS = {{"smi230-gyro-iner", "smi230-accel-iner", null},
            {"smi130-gyro-iner", "smi130-accel-iner", null}, {"3D gyroscope SMI230", "3D accelerometer SMI230", SEALION_7}};
    /** The pair this unit has, once decided; null before or without one. */
    private static volatile String carGyroName, carAccelName;
    /** The period the car's dead reckoning reads that IMU at, in µs. */
    static final int CAR_PERIOD_US = 20_000;
    /** BYD's dispatch leaves the values of a listener whose name contains this unturned. */
    private static final String UNTURNED_LISTENER = "com.android.server.policy.WindowOrientationListener";
    private static final long TURN_CHECK_MS = 3000;
    private static final int TURN_CHECK_EVENTS = 32;
    /** A repeated check waits this long for a common event, on Maps' registering thread (never the main thread). */
    private static final long RETRY_WAIT_MS = 500;
    /** Repeated checks per process, and the least time between two (Maps registers the gyroscope and the accelerometer in turn). */
    private static final int MAX_RETRIES = 3;
    private static final long RETRY_SPACING_MS = 5_000;
    static final String TURN_UNKNOWN = "unknown", TURN_NONE = "none", TURN_BYD = "byd", TURN_OTHER = "other",
            TURN_UNVERIFIED = "unverified";

    private static final Object lock = new Object(), retryLock = new Object();
    private static volatile boolean decided, turnCheckStarted, refused;
    /**
     * The last check saw no common event (Maps started without a screen, so Android sent it no accelerometer events;
     * an owner's report): Maps' next registration of the pair checks again. Other failures stay refused.
     */
    private static volatile boolean noEvents;
    private static volatile int retries;
    private static volatile long lastRetryAt;
    private static volatile String lastRetry, lastLate;
    private static volatile boolean screenOffLogged;
    /** A late registration only this soon after Maps' refused one: Maps' inertial stage has surely not stopped yet. */
    private static final long LATE_WINDOW_MS = 2_000;
    /** Maps' refused registrations of the pair (main thread, no event yet), one per sensor. Guarded by lock. */
    private static final List<Pending> pending = new ArrayList<>();
    private static long pendingSince;
    private static boolean lateCheckRunning;
    private static volatile int lateChecks, lateRegistrations, screenOffSkips;
    /**
     * The "started" flag of Maps' inertial input (ohz.n in 26.10.120003.E): set right after nzp.q's registrations,
     * cleared before its stop's unregisterListener. No late registration without it.
     */
    private static final String STAGE_STARTED_FIELD = "n", STAGE_STARTED_BUILD = "26.10.120003.E";
    /** Whether this Maps is the build the field name was read from; null before the first look. */
    private static volatile Boolean knownBuild;
    /** The pair Maps uses; null while Maps has its own sensors. */
    private static volatile Sensor gyro, accel;
    private static volatile String why, sensors, turn = TURN_UNKNOWN;
    private static volatile int registrations, gyroEvents, accelEvents, turned;
    private static volatile long firstEventAt;
    /** Maps' inertial listener once registered on the car's pair. Guarded by lock. */
    private static SensorEventListener mapsListener;
    private static SensorManager mapsManager;

    private MotionSensors() {
    }

    /** Injection point: each SensorManager.getDefaultSensor(type) of the constructor of Maps' inertial input. */
    public static Sensor defaultSensor(SensorManager manager, int type) {
        Sensor maps = manager.getDefaultSensor(type);
        try {
            decide(manager);
            if (gyro == null) return maps;
            switch (type) {
                case TYPE_GYROSCOPE_UNCALIBRATED:
                    return gyro;
                case Sensor.TYPE_ACCELEROMETER:
                    return accel;
                case Sensor.TYPE_GRAVITY:
                case Sensor.TYPE_LINEAR_ACCELERATION:
                    return null;
                default:
                    return maps;
            }
        } catch (Throwable error) {
            return maps;
        }
    }

    /** Injection point: Sensor.getType() in Maps' inertial input. The car's gyroscope reads as type 16. */
    public static int type(Sensor sensor) {
        int type = sensor.getType();
        try {
            return gyro != null && isCarGyro(sensor) ? TYPE_GYROSCOPE_UNCALIBRATED : type;
        } catch (Throwable error) {
            return type;
        }
    }

    /** Injection point: start of onSensorChanged of Maps' inertial input. Turns BYD's turned accelerometer values back. */
    public static void onEvent(SensorEvent event) {
        try {
            if (gyro == null || event == null || event.sensor == null) return;
            float[] values = event.values;
            if (isCarAccel(event.sensor)) {
                accelEvents++;
                if (TURN_BYD.equals(turn) && values != null && values.length >= 2) {
                    // BYD gave x' = y, y' = -x.
                    float x = values[1] == 0 ? 0 : -values[1];
                    values[1] = values[0];
                    values[0] = x;
                    turned++;
                }
                if (values != null && values.length >= 3) Drive.accel(values);
            } else if (isCarGyro(event.sensor)) {
                gyroEvents++;
                if (values != null && values.length >= 3) Drive.gyro(event.timestamp, values);
            } else {
                return;
            }
            if (firstEventAt == 0) firstEventAt = System.currentTimeMillis();
        } catch (Throwable ignored) {
        }
    }

    /**
     * Injection point: SensorManager.registerListener(listener, sensor, period, latency, handler) at the start of
     * Maps' inertial stage. The car's pair is asked at no less than the car's own 20 ms, and not at all once the
     * accelerometer's axes are known to be unusable. When the last check saw no event at all, the check runs again
     * first (up to 500 ms on this thread), so Maps gets the pair once its screen is up.
     */
    public static boolean register(SensorManager manager, SensorEventListener listener, Sensor sensor, int periodUs,
                                   int latencyUs, Handler handler) {
        boolean car;
        try {
            car = gyro != null && sensor != null && (isCarGyro(sensor) || isCarAccel(sensor));
        } catch (Throwable error) {
            car = false;
        }
        if (!car) return manager.registerListener(listener, sensor, periodUs, latencyUs, handler);
        boolean mainThread = Looper.myLooper() == Looper.getMainLooper();
        if (refused && noEvents && !mainThread) {
            try {
                retryTurnCheck(manager);
            } catch (Throwable ignored) {
                // Still refused.
            }
        }
        int asked = Math.max(periodUs, CAR_PERIOD_US);
        boolean registered, skipped, late = false;
        synchronized (lock) {
            skipped = refused;
            registered = !skipped && manager.registerListener(listener, sensor, asked, latencyUs, handler);
            if (registered) {
                mapsListener = listener;
                mapsManager = manager;
            } else if (skipped && noEvents && mainThread) {
                // Not blocking the main thread: the check runs on its own thread and registers this one if it passes.
                keepPending(new Pending(manager, listener, sensor, asked, latencyUs, handler));
                late = true;
            }
        }
        if (late) {
            try {
                startLateCheck(manager);
            } catch (Throwable ignored) {
                // Stays refused.
            }
        }
        registrations++;
        try {
            // The thread's name: whether Maps registers on its main thread decides whether the check can run again here.
            ReportLog.i(TAG, (skipped
                    ? "Maps' " + sensor.getName() + " not registered (accelerometer turn " + turn + ")"
                    : "Maps registered " + sensor.getName() + " every " + asked + " us (asked " + periodUs + "): " + registered)
                    + " on thread " + Thread.currentThread().getName());
        } catch (Throwable ignored) {
        }
        return registered;
    }

    private static boolean isCarGyro(Sensor sensor) {
        return sensor.getType() == Sensor.TYPE_GYROSCOPE && sensor.getName().equals(carGyroName);
    }

    private static boolean isCarAccel(Sensor sensor) {
        return sensor.getType() == Sensor.TYPE_ACCELEROMETER && sensor.getName().equals(carAccelName);
    }

    private static void decide(SensorManager manager) {
        if (decided) return;
        synchronized (lock) {
            if (decided) return;
            String reason;
            Sensor carGyro = null, carAccel = null;
            try {
                sensors = describe(manager);
                reason = blocker(manager);
                if (reason == null) {
                    String vehicleType = BydBatteryPatch.vehicleType();
                    for (String[] pair : CAR_PAIRS) {
                        carGyro = carAccel = null;
                        if (pair[2] != null && !pair[2].equals(vehicleType)) continue;
                        carGyro = named(manager, Sensor.TYPE_GYROSCOPE, pair[0]);
                        carAccel = named(manager, Sensor.TYPE_ACCELEROMETER, pair[1]);
                        if (carGyro != null && carAccel != null) break;
                    }
                    if (carGyro == null || carAccel == null) {
                        reason = "no car IMU pair here (" + pairNames() + "; vehicle type "
                                + (vehicleType != null ? vehicleType : "unknown") + ")";
                    }
                }
            } catch (Throwable error) {
                reason = "not chosen: " + error;
            }
            if (reason == null) {
                carGyroName = carGyro.getName();
                carAccelName = carAccel.getName();
                accel = carAccel;
                // Last: a gyroscope marks the pair in use.
                gyro = carGyro;
            }
            why = reason;
            decided = true;
            try {
                ReportLog.i(TAG, reason == null
                        ? "Maps' inertial stage gets " + carGyroName + " and " + carAccelName + ", no gravity or linear acceleration"
                        : "Maps' own motion sensors (" + reason + "); " + sensors);
            } catch (Throwable ignored) {
            }
            if (reason == null) startTurnCheck(manager, carAccel);
        }
    }

    /** Why Maps keeps its own sensors, or null. */
    private static String blocker(SensorManager manager) {
        if (!SafeMode.on(SafeMode.MOTION_SENSORS)) return "switched off for now";
        if (!BydBatteryPatch.isByd()) return "not a BYD";
        if (manager.getDefaultSensor(TYPE_GYROSCOPE_UNCALIBRATED) != null) return "Maps has an uncalibrated gyroscope";
        for (Sensor sensor : manager.getSensorList(Sensor.TYPE_ALL)) {
            if (LIMITED_AXES_GYRO.equals(sensor.getStringType())) return "Maps has a limited-axes gyroscope";
        }
        return null;
    }

    private static String pairNames() {
        StringBuilder text = new StringBuilder();
        for (String[] pair : CAR_PAIRS) {
            text.append(text.length() > 0 ? ", " : "").append(pair[0]).append(" + ").append(pair[1]);
            if (pair[2] != null) text.append(" on ").append(pair[2]);
        }
        return text.toString();
    }

    private static Sensor named(SensorManager manager, int type, String name) {
        for (Sensor sensor : manager.getSensorList(type)) if (name.equals(sensor.getName())) return sensor;
        return null;
    }

    /** The unit's accelerometers, gyroscopes, gravity and linear acceleration, the default marked *, for the log and report. */
    private static String describe(SensorManager manager) {
        StringBuilder text = new StringBuilder();
        int[] types = {Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_GYROSCOPE, TYPE_GYROSCOPE_UNCALIBRATED, Sensor.TYPE_GRAVITY,
                Sensor.TYPE_LINEAR_ACCELERATION};
        for (int type : types) {
            Sensor fallback = manager.getDefaultSensor(type);
            List<Sensor> list = manager.getSensorList(type);
            if (text.length() > 0) text.append("; ");
            text.append(type).append(':');
            if (list.isEmpty()) text.append(" none");
            for (int i = 0; i < list.size(); i++) {
                Sensor sensor = list.get(i);
                text.append(i == 0 ? " " : ", ").append(sensor.getName()).append(sensor.equals(fallback) ? "*" : "");
            }
        }
        return text.toString();
    }

    /** The turn check, once per process, when Maps builds its inertial input with the car's pair. */
    private static void startTurnCheck(SensorManager manager, Sensor sensor) {
        synchronized (lock) {
            if (turnCheckStarted) return;
            turnCheckStarted = true;
        }
        try {
            new TurnCheck(manager, TURN_CHECK_MS, MotionSensors::ended).start(sensor);
        } catch (Throwable error) {
            ended(TURN_UNVERIFIED, "check not started: " + error, false);
        }
    }

    /**
     * On Maps' registering thread, when the last check saw no event: the check again, waiting up to 500 ms for a common
     * event. A pass lets the registration go ahead; no event leaves the next registration to try (3 tries per process,
     * 5 s apart); any other result stays refused. Not on the main thread.
     */
    private static void retryTurnCheck(SensorManager manager) {
        // With the screen off Android sends Maps no events: a check would only use up a try.
        if (retries >= MAX_RETRIES) return;
        if (!interactive()) {
            screenOffSkips++;
            if (!screenOffLogged) {
                screenOffLogged = true;
                ReportLog.i(TAG, "Accelerometer turn not checked again yet: the screen is off");
            }
            return;
        }
        synchronized (retryLock) {
            long now = SystemClock.elapsedRealtime();
            if (!refused || !noEvents || retries >= MAX_RETRIES || lastRetryAt != 0 && now - lastRetryAt < RETRY_SPACING_MS) return;
            int attempt = ++retries;
            lastRetryAt = now;
            CountDownLatch answered = new CountDownLatch(1);
            String[] outcome = {TURN_UNVERIFIED, "no answer in " + RETRY_WAIT_MS + " ms"};
            boolean[] withoutEvents = {true};
            new TurnCheck(manager, RETRY_WAIT_MS, (result, detail, none) -> {
                outcome[0] = result;
                outcome[1] = detail;
                withoutEvents[0] = none;
                answered.countDown();
            }).start(accel);
            boolean done;
            try {
                done = answered.await(RETRY_WAIT_MS + 250, TimeUnit.MILLISECONDS);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                done = false;
            }
            // After await, the check thread's writes are visible; without an answer they are not read.
            String result = done ? outcome[0] : TURN_UNVERIFIED, detail = done ? outcome[1] : "no answer";
            boolean pass = TURN_BYD.equals(result) || TURN_NONE.equals(result);
            synchronized (lock) {
                if (pass) {
                    turn = result;
                    refused = false;
                    noEvents = false;
                } else {
                    noEvents = !done || withoutEvents[0];
                }
            }
            lastRetry = "check " + (attempt + 1) + ": " + result + " (" + detail + ")";
            ReportLog.i(TAG, "Accelerometer turn, " + lastRetry + " at Maps' registration; "
                    + (TURN_BYD.equals(result) ? "Maps gets the pair, values turned back"
                    : pass ? "Maps gets the pair, values unchanged"
                    : noEvents ? "still no event, Maps does without the car's sensors for now"
                    : "Maps does without the car's sensors"));
        }
    }

    /** One of Maps' refused registrations, kept for a late one. */
    private static final class Pending {
        final SensorManager manager;
        final SensorEventListener listener;
        final Sensor sensor;
        final int periodUs, latencyUs;
        final Handler handler;

        Pending(SensorManager manager, SensorEventListener listener, Sensor sensor, int periodUs, int latencyUs, Handler handler) {
            this.manager = manager;
            this.listener = listener;
            this.sensor = sensor;
            this.periodUs = periodUs;
            this.latencyUs = latencyUs;
            this.handler = handler;
        }
    }

    /** Under lock: keeps a refused registration, replacing an older one of the same sensor. */
    private static void keepPending(Pending registration) {
        for (int i = pending.size() - 1; i >= 0; i--) if (pending.get(i).sensor.equals(registration.sensor)) pending.remove(i);
        if (pending.isEmpty()) pendingSince = SystemClock.elapsedRealtime();
        pending.add(registration);
    }

    /**
     * When Maps registers the pair on the main thread and the last check saw no event: the check on its own thread (up
     * to 500 ms, 3 per process, not with the screen off). A pass within 2 s of Maps' refused registration registers Maps'
     * listener with Maps' own arguments. Maps' code (26.10.120003.E, nzp.q) sets its inertial input up whatever
     * registerListener answers and its onSensorChanged takes every event; the answer only goes to its
     * "inertial sensors working" flag, which decides the 100 ms GPS request and a usage counter. So late events are
     * used as if the registration had passed, and Maps keeps its 100 ms GPS request until the next start.
     */
    private static void startLateCheck(SensorManager manager) {
        boolean screenOn = interactive();
        boolean start;
        synchronized (lock) {
            start = !lateCheckRunning && lateChecks < MAX_RETRIES && screenOn && refused && noEvents;
            if (start) {
                lateCheckRunning = true;
                lateChecks++;
            } else if (!lateCheckRunning) {
                pending.clear();
                pendingSince = 0;
            }
        }
        if (!start) {
            if (!screenOn) {
                screenOffSkips++;
                if (!screenOffLogged) {
                    screenOffLogged = true;
                    ReportLog.i(TAG, "Accelerometer turn not checked again yet: the screen is off");
                }
            }
            return;
        }
        try {
            new TurnCheck(manager, RETRY_WAIT_MS, MotionSensors::lateResult).start(accel);
        } catch (Throwable error) {
            lateResult(TURN_UNVERIFIED, "check not started: " + error, false);
        }
    }

    /** On the late check's thread: its result, and Maps' kept registrations when it passed in time. */
    private static void lateResult(String result, String detail, boolean withoutEvents) {
        boolean pass = TURN_BYD.equals(result) || TURN_NONE.equals(result);
        StringBuilder done = new StringBuilder();
        boolean inTime;
        synchronized (lock) {
            lateCheckRunning = false;
            inTime = pendingSince != 0 && SystemClock.elapsedRealtime() - pendingSince <= LATE_WINDOW_MS;
            if (pass) {
                turn = result;
                refused = false;
                noEvents = false;
                if (inTime) {
                    for (Pending registration : pending) {
                        String outcome = registerLate(registration);
                        done.append(done.length() > 0 ? ", " : "").append(registration.sensor.getName()).append(' ').append(outcome);
                    }
                }
            } else {
                noEvents = withoutEvents;
            }
            pending.clear();
            pendingSince = 0;
        }
        lastLate = "check " + lateChecks + " off the main thread: " + result + " (" + detail + ")";
        try {
            ReportLog.i(TAG, "Accelerometer turn, " + lastLate + "; "
                    + (!pass ? (withoutEvents ? "still no event, " : "") + "Maps does without the car's sensors"
                    : inTime ? "Maps' listener registered late: " + done + " (its 100 ms GPS request stays until the next start)"
                    : "too late for Maps' refused registration; its next one gets the pair"));
        } catch (Throwable ignored) {
        }
    }

    /**
     * Under lock: one kept registration, only while Maps' inertial stage runs (its started flag before and after, so a
     * stop in between takes ours off again). "true", "false" (Android refused), "stage stopped" or "no started flag".
     */
    private static String registerLate(Pending registration) {
        Boolean started = stageStarted(registration.listener);
        if (started == null) return "no started flag";
        if (!started) return "stage stopped";
        boolean ok;
        try {
            ok = registration.manager.registerListener(registration.listener, registration.sensor,
                    registration.periodUs, registration.latencyUs, registration.handler);
        } catch (Throwable error) {
            ok = false;
        }
        if (!ok) return "false";
        if (!Boolean.TRUE.equals(stageStarted(registration.listener))) {
            try {
                registration.manager.unregisterListener(registration.listener, registration.sensor);
            } catch (Throwable ignored) {
            }
            return "stage stopped";
        }
        mapsListener = registration.listener;
        mapsManager = registration.manager;
        lateRegistrations++;
        return "true";
    }

    /** Maps' started flag on its inertial input, or null on another Maps build or without the field. */
    private static Boolean stageStarted(Object listener) {
        try {
            // An obfuscated name: on another Maps build "n" may be another flag.
            Boolean known = knownBuild;
            if (known == null) {
                Context context = Utils.getContext();
                known = STAGE_STARTED_BUILD.equals(context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName);
                knownBuild = known;
            }
            if (!known) return null;
            Field field = listener.getClass().getDeclaredField(STAGE_STARTED_FIELD);
            if (field.getType() != boolean.class) return null;
            field.setAccessible(true);
            return field.getBoolean(listener);
        } catch (Throwable error) {
            return null;
        }
    }

    /** From WheelSpeed.stop (Maps' location pipeline stops): no late registration after it. */
    static void dropPending() {
        synchronized (lock) {
            pending.clear();
            pendingSince = 0;
        }
    }

    /** Whether the screen is on; true when unknown, so a check is not skipped for nothing. */
    private static boolean interactive() {
        try {
            PowerManager power = Utils.isContextSet() ? (PowerManager) Utils.getContext().getSystemService(Context.POWER_SERVICE) : null;
            return power == null || power.isInteractive();
        } catch (Throwable error) {
            return true;
        }
    }

    /** The check's result. Unusable axes: the car's pair is not registered, or is taken off Maps' listener. */
    private static void ended(String result, String detail, boolean withoutEvents) {
        turn = result;
        boolean refuse = !TURN_BYD.equals(result) && !TURN_NONE.equals(result);
        if (refuse) {
            synchronized (lock) {
                refused = true;
                noEvents = withoutEvents;
                if (mapsListener != null && mapsManager != null) {
                    try {
                        mapsManager.unregisterListener(mapsListener, gyro);
                        mapsManager.unregisterListener(mapsListener, accel);
                        detail += "; Maps' listener taken off the car's pair";
                    } catch (Throwable error) {
                        detail += "; Maps' listener not taken off: " + error;
                    }
                }
            }
        }
        try {
            ReportLog.i(TAG, "Accelerometer turn: " + result + " (" + detail + "); "
                    + (TURN_BYD.equals(result) ? "Maps' values are turned back"
                    : refuse ? "Maps does without the car's sensors" + (withoutEvents ? " until a registration checks again" : "")
                    : "Maps' values unchanged"));
        } catch (Throwable ignored) {
        }
    }

    /** A check's end: its result, the detail, and whether it saw no common event in its time. */
    private interface TurnResult {
        void done(String result, String detail, boolean withoutEvents);
    }

    /** Two listeners on one thread: the same accelerometer events as an app sees them and unturned. */
    private static final class TurnCheck {
        private final SensorManager manager;
        private final HandlerThread thread;
        private final long timeoutMs;
        private final TurnResult sink;
        // Both listeners run on the check's thread, so these need no lock.
        private final Map<Long, float[]> plainEvents = recent(), rawEvents = recent();
        private boolean done;

        final SensorEventListener plain = new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent event) {
                seen(event, false);
            }

            @Override
            public void onAccuracyChanged(Sensor sensor, int accuracy) {
            }
        };

        final SensorEventListener raw = new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent event) {
                seen(event, true);
            }

            @Override
            public void onAccuracyChanged(Sensor sensor, int accuracy) {
            }

            // BYD's dispatch leaves this listener's values unturned.
            @Override
            public String toString() {
                return "MotionSensors unturned view, as " + UNTURNED_LISTENER;
            }
        };

        TurnCheck(SensorManager manager, long timeoutMs, TurnResult sink) {
            this.manager = manager;
            this.thread = new HandlerThread("MorpheMotionTurn");
            this.timeoutMs = timeoutMs;
            this.sink = sink;
        }

        void start(Sensor sensor) {
            thread.start();
            Handler handler = new Handler(thread.getLooper());
            // First, so the check ends whatever happens below.
            handler.postDelayed(() -> finish(TURN_UNVERIFIED, "no common event in " + timeoutMs + " ms", true), timeoutMs);
            try {
                boolean plainOn = manager.registerListener(plain, sensor, CAR_PERIOD_US, handler);
                boolean rawOn = manager.registerListener(raw, sensor, CAR_PERIOD_US, handler);
                if (!plainOn || !rawOn) handler.post(() -> finish(TURN_UNVERIFIED, "listeners not registered (" + plainOn + ", " + rawOn + ")", false));
            } catch (Throwable error) {
                handler.post(() -> finish(TURN_UNVERIFIED, "listeners not registered: " + error, false));
            }
        }

        private void seen(SensorEvent event, boolean unturned) {
            if (done || event.values == null || event.values.length < 2) return;
            float[] values = {event.values[0], event.values[1]};
            float[] other = (unturned ? plainEvents : rawEvents).remove(event.timestamp);
            if (other == null) {
                (unturned ? rawEvents : plainEvents).put(event.timestamp, values);
                return;
            }
            float[] app = unturned ? other : values, chip = unturned ? values : other;
            // Zero on both axes reads the same turned or not.
            if (chip[0] == 0 && chip[1] == 0) return;
            if (app[0] == chip[0] && app[1] == chip[1]) {
                finish(TURN_NONE, "an app sees the chip's values", false);
            } else if (app[0] == chip[1] && app[1] == -chip[0]) {
                finish(TURN_BYD, "an app sees x' = y, y' = -x", false);
            } else {
                finish(TURN_OTHER, "app " + app[0] + ", " + app[1] + "; chip " + chip[0] + ", " + chip[1], false);
            }
        }

        /** On the check's thread. */
        private void finish(String result, String detail, boolean withoutEvents) {
            if (done) return;
            done = true;
            try {
                manager.unregisterListener(plain);
                manager.unregisterListener(raw);
            } catch (Throwable ignored) {
            }
            thread.quitSafely();
            sink.done(result, detail, withoutEvents);
        }

        private static Map<Long, float[]> recent() {
            return new LinkedHashMap<Long, float[]>() {
                @Override
                protected boolean removeEldestEntry(Map.Entry<Long, float[]> eldest) {
                    return size() > TURN_CHECK_EVENTS;
                }
            };
        }
    }

    /**
     * The drive summary: sums of the car pair's events as Maps gets them, for the whole process and for 5 min windows.
     * Turns are counted per second of gyroscope events: the mean rate per axis over the second (bumps and shakes cancel
     * out, turns stay), one turn second for the axis with the largest mean when it is above 0.1 rad/s. A gap of more than
     * 2 s between gyroscope events (Maps stopped listening) ends the window and drops the second in progress.
     */
    static final class Drive {
        static final long WINDOW_NS = 300_000_000_000L, SECOND_NS = 1_000_000_000L, GAP_NS = 2_000_000_000L;
        /** About 5.7 °/s; a car's turn is mostly 10 to 30 °/s. */
        static final double TURN_RAD_S = 0.1;
        private static final Object lock = new Object();
        // Guarded by lock.
        private static final Sums total = new Sums(), window = new Sums();
        private static long windowStartNs, lastGyroNs, secondStartNs;
        private static final double[] secondSum = new double[3];
        private static int secondEvents, windows, gravityAxisChanges;
        private static String lastWindowGravity;

        private Drive() {
        }

        /** Maps' sensor thread: an accelerometer event (x, y, z in m/s², after any turn back). */
        static void accel(float[] values) {
            synchronized (lock) {
                total.accel(values);
                window.accel(values);
            }
        }

        /** Maps' sensor thread: a gyroscope event (x, y, z in rad/s); logs and restarts the window every 5 min. */
        static void gyro(long timestampNs, float[] values) {
            String line = null;
            synchronized (lock) {
                if (lastGyroNs != 0 && (timestampNs < lastGyroNs || timestampNs - lastGyroNs > GAP_NS)) {
                    // Maps stopped listening (or the clock went back): close the window at its last event.
                    line = closeWindow(lastGyroNs);
                    windowStartNs = 0;
                    secondEvents = 0;
                }
                lastGyroNs = timestampNs;
                total.gyro(values);
                window.gyro(values);
                if (secondEvents == 0) secondStartNs = timestampNs;
                for (int i = 0; i < 3; i++) secondSum[i] = (secondEvents == 0 ? 0 : secondSum[i]) + values[i];
                secondEvents++;
                if (timestampNs - secondStartNs >= SECOND_NS) {
                    int top = 0;
                    for (int i = 1; i < 3; i++) if (Math.abs(secondSum[i]) > Math.abs(secondSum[top])) top = i;
                    if (Math.abs(secondSum[top]) / secondEvents > TURN_RAD_S) {
                        total.turn(top);
                        window.turn(top);
                    }
                    secondEvents = 0;
                }
                if (windowStartNs == 0) {
                    // Also right after a gap's close above, so the 5-min close below cannot follow it in this call.
                    windowStartNs = timestampNs;
                } else if (timestampNs - windowStartNs >= WINDOW_NS) {
                    line = closeWindow(timestampNs);
                    windowStartNs = timestampNs;
                }
            }
            logWindow(line);
        }

        /**
         * From WheelSpeed.stop (Maps' location pipeline stops, as when the car is switched off): the window so far is
         * logged and closed, so the last minutes of a drive reach the log.
         */
        static void flush() {
            String line;
            synchronized (lock) {
                if (lastGyroNs == 0) return;
                line = closeWindow(lastGyroNs);
                windowStartNs = 0;
                secondEvents = 0;
                lastGyroNs = 0;
            }
            logWindow(line);
        }

        private static void logWindow(String line) {
            if (line == null) return;
            ReportLog.i(TAG, line);
            // So a report built in the report screen's process has the drive (at most once a minute, off this thread).
            if (Utils.isContextSet()) ReportBuilder.saveSnapshot(Utils.getContext(), false);
        }

        /** Under lock: the window's log line, or null when it is empty; the window is cleared. */
        private static String closeWindow(long endNs) {
            if (window.gyroEvents == 0 && window.accelEvents == 0 || windowStartNs == 0) {
                window.reset();
                return null;
            }
            windows++;
            String gravity = window.gravityAxis();
            if (gravity != null) {
                if (lastWindowGravity != null && !lastWindowGravity.equals(gravity)) gravityAxisChanges++;
                lastWindowGravity = gravity;
            }
            String line = "drive sensors, last " + Math.max(0, endNs - windowStartNs) / SECOND_NS + " s: " + window.describe();
            window.reset();
            return line;
        }

        /** Null before any event. */
        static JSONObject report() throws JSONException {
            Sums copy;
            int windowCount, changes;
            synchronized (lock) {
                copy = total.copy();
                windowCount = windows;
                changes = gravityAxisChanges;
            }
            JSONObject json = copy.json();
            if (json != null) json.put("windows", windowCount).put("gravity_axis_changes", changes);
            return json;
        }
    }

    private static final class Sums {
        private static final String[] AXES = {"x", "y", "z"};
        long accelEvents, accelChanges, gyroEvents;
        final double[] accelSum = new double[3], accelSquares = new double[3], gyroSquares = new double[3];
        final long[] gyroTurns = new long[3];
        private final float[] lastAccel = new float[3];

        void accel(float[] values) {
            if (accelEvents > 0 && (values[0] != lastAccel[0] || values[1] != lastAccel[1] || values[2] != lastAccel[2])) {
                accelChanges++;
            }
            accelEvents++;
            for (int i = 0; i < 3; i++) {
                lastAccel[i] = values[i];
                accelSum[i] += values[i];
                accelSquares[i] += (double) values[i] * values[i];
            }
        }

        void gyro(float[] values) {
            gyroEvents++;
            for (int i = 0; i < 3; i++) gyroSquares[i] += (double) values[i] * values[i];
        }

        /** One second of turning on this axis. */
        void turn(int axis) {
            gyroTurns[axis]++;
        }

        /** For the report, taken under Drive's lock. */
        Sums copy() {
            Sums copy = new Sums();
            copy.accelEvents = accelEvents;
            copy.accelChanges = accelChanges;
            copy.gyroEvents = gyroEvents;
            System.arraycopy(accelSum, 0, copy.accelSum, 0, 3);
            System.arraycopy(accelSquares, 0, copy.accelSquares, 0, 3);
            System.arraycopy(gyroSquares, 0, copy.gyroSquares, 0, 3);
            System.arraycopy(gyroTurns, 0, copy.gyroTurns, 0, 3);
            return copy;
        }

        void reset() {
            accelEvents = accelChanges = gyroEvents = 0;
            for (int i = 0; i < 3; i++) {
                accelSum[i] = 0;
                accelSquares[i] = 0;
                gyroSquares[i] = 0;
                lastAccel[i] = 0;
                gyroTurns[i] = 0;
            }
        }

        private double mean(int axis) {
            return accelSum[axis] / accelEvents;
        }

        private double spread(int axis) {
            double mean = mean(axis);
            return Math.sqrt(Math.max(0, accelSquares[axis] / accelEvents - mean * mean));
        }

        private double rmsDegrees(int axis) {
            return Math.toDegrees(Math.sqrt(gyroSquares[axis] / gyroEvents));
        }

        /** The axis with the largest mean, with its sign, such as "+z"; null without accelerometer events. */
        private String gravityAxis() {
            if (accelEvents == 0) return null;
            int top = 0;
            for (int i = 1; i < 3; i++) if (Math.abs(mean(i)) > Math.abs(mean(top))) top = i;
            return (mean(top) < 0 ? "-" : "+") + AXES[top];
        }

        /** Degrees between the mean and gravity's axis; NaN without a mean. */
        private double tiltDegrees() {
            if (accelEvents == 0) return Double.NaN;
            double norm = 0, top = 0;
            for (int i = 0; i < 3; i++) {
                norm += mean(i) * mean(i);
                top = Math.max(top, Math.abs(mean(i)));
            }
            norm = Math.sqrt(norm);
            return norm == 0 ? Double.NaN : Math.toDegrees(Math.acos(Math.min(1, top / norm)));
        }

        /** The axis with the most turn seconds, or null with none. */
        private String turnAxis() {
            int top = -1;
            for (int i = 0; i < 3; i++) if (gyroTurns[i] > 0 && (top < 0 || gyroTurns[i] > gyroTurns[top])) top = i;
            return top < 0 ? null : AXES[top];
        }

        String describe() {
            StringBuilder text = new StringBuilder("accelerometer ").append(accelEvents);
            if (accelEvents > 0) {
                text.append(" (changes ").append(accelChanges).append("), mean ").append(axes(this::mean, "%.2f"))
                        .append(" m/s², spread ").append(axes(this::spread, "%.3f")).append(", gravity ")
                        .append(gravityAxis()).append(String.format(Locale.ROOT, " tilt %.0f°", tiltDegrees()));
            }
            text.append("; gyroscope ").append(gyroEvents);
            if (gyroEvents > 0) {
                String turns = turnAxis();
                text.append(", rms ").append(axes(this::rmsDegrees, "%.2f")).append(" °/s, turn s ")
                        .append(gyroTurns[0]).append('/').append(gyroTurns[1]).append('/').append(gyroTurns[2])
                        .append(" (axis ").append(turns != null ? turns : "none").append(')');
            }
            return text.toString();
        }

        JSONObject json() throws JSONException {
            if (accelEvents == 0 && gyroEvents == 0) return null;
            JSONObject accel = new JSONObject().put("events", accelEvents).put("changes", accelChanges);
            if (accelEvents > 0) {
                double tilt = tiltDegrees();
                accel.put("mean", array(this::mean, 1000)).put("spread", array(this::spread, 10000))
                        .put("gravity_axis", gravityAxis())
                        .put("tilt_deg", Double.isNaN(tilt) ? JSONObject.NULL : Math.round(tilt * 10) / 10.0);
            }
            JSONObject gyroscope = new JSONObject().put("events", gyroEvents);
            String turns = gyroEvents > 0 ? turnAxis() : null;
            if (gyroEvents > 0) {
                gyroscope.put("rms_dps", array(this::rmsDegrees, 100))
                        .put("turn_seconds", new JSONArray().put(gyroTurns[0]).put(gyroTurns[1]).put(gyroTurns[2]))
                        .put("turn_axis", turns != null ? turns : JSONObject.NULL);
            }
            // Accelerometer and gyroscope share axes when the car's turns show on gravity's axis; where the IMU sits
            // shows in gravity's axis and tilt (and their changes between windows), not here.
            String gravity = gravityAxis();
            Object shared = gravity != null && turns != null ? Boolean.valueOf(gravity.substring(1).equals(turns)) : JSONObject.NULL;
            return new JSONObject().put("accelerometer", accel).put("gyroscope", gyroscope).put("turns_on_gravity_axis", shared);
        }

        private interface PerAxis {
            double value(int axis);
        }

        private static String axes(PerAxis values, String format) {
            return String.format(Locale.ROOT, format + "/" + format + "/" + format, values.value(0), values.value(1), values.value(2));
        }

        private static JSONArray array(PerAxis values, int scale) throws JSONException {
            JSONArray array = new JSONArray();
            for (int i = 0; i < 3; i++) {
                double value = values.value(i);
                array.put(Double.isNaN(value) || Double.isInfinite(value) ? 0 : Math.round(value * scale) / (double) scale);
            }
            return array;
        }
    }

    /** [gyroscope, accelerometer] min or max delay in us, or null before the pair is chosen. */
    private static Object delays(boolean min) {
        Sensor g = gyro, a = accel;
        if (g == null || a == null) return JSONObject.NULL;
        try {
            return new JSONArray().put(min ? g.getMinDelay() : g.getMaxDelay()).put(min ? a.getMinDelay() : a.getMaxDelay());
        } catch (Throwable error) {
            return JSONObject.NULL;
        }
    }

    /** For the problem report (main process). */
    static JSONObject report() throws JSONException {
        Sensor inUse = gyro;
        long first = firstEventAt;
        String reason = why, seen = sensors, pairGyro = carGyroName, pairAccel = carAccelName;
        JSONObject drive = Drive.report();
        return new JSONObject()
                .put("decided", decided)
                .put("in_use", inUse != null && !refused)
                .put("pair", inUse != null ? pairGyro + " + " + pairAccel : JSONObject.NULL)
                // The fastest and slowest periods the pair offers (us; the Sealion 7 sends about 10 Hz).
                .put("pair_min_delay_us", delays(true))
                .put("pair_max_delay_us", delays(false))
                .put("drive", drive != null ? drive : JSONObject.NULL)
                .put("reason", reason != null ? reason : JSONObject.NULL)
                .put("turn", turn)
                .put("refused", refused)
                .put("registrations", registrations)
                .put("gyro_events", gyroEvents)
                .put("accel_events", accelEvents)
                .put("turned", turned)
                .put("turn_no_events", noEvents)
                .put("turn_retries", retries)
                .put("turn_retry", lastRetry != null ? lastRetry : JSONObject.NULL)
                .put("late_checks", lateChecks)
                .put("late_registrations", lateRegistrations)
                .put("late_check", lastLate != null ? lastLate : JSONObject.NULL)
                .put("screen_off_skips", screenOffSkips)
                .put("first_event_at", first != 0 ? ReportBuilder.formatUtc(first) : JSONObject.NULL)
                .put("sensors", seen != null ? seen : JSONObject.NULL);
    }
}
