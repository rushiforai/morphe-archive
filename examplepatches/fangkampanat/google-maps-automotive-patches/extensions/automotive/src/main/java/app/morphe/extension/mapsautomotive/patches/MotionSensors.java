package app.morphe.extension.mapsautomotive.patches;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.HandlerThread;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
 * screen's gyroscope sees them on y). On a BYD with one of these pairs, Maps' inertial input gets it:
 * the gyroscope as its type 16 (Maps reads values 0-2 and subtracts a bias only when there are 6, so none) and the
 * accelerometer as its default one. Android's gravity and linear acceleration are left out, as on a phone without
 * them: Android builds them from the screen's IMU, on other axes. Maps' 5 ms requests for the pair are asked at 20 ms,
 * so the chip keeps the rate the car's dead reckoning set.
 * <p>
 * BYD's sensor dispatch turns accelerometer and gravity values a quarter turn (x' = y, y' = -x) for every listener
 * except the window manager's orientation listener; gyroscope values pass as the chip gives them. When Maps builds its
 * inertial input, two short listeners of ours compare the same events as an app sees them and as that exception sees
 * them. If they differ by exactly that turn, Maps' accelerometer values are turned back onto the gyroscope's axes; if
 * they are the same, nothing is turned. If the check ends any other way, Maps does without the car's sensors (they are
 * not registered, or are taken off Maps' listener), as without a gyroscope.
 * <p>
 * The choice is made once, when Maps builds its inertial input; the report screen restarts Maps after a switch change.
 */
@SuppressWarnings("unused")
public final class MotionSensors {
    private static final String TAG = "MorpheMotionSensors";
    /** Sensor.TYPE_GYROSCOPE_UNCALIBRATED: the gyroscope Maps' inertial stage takes. */
    static final int TYPE_GYROSCOPE_UNCALIBRATED = 16;
    private static final String LIMITED_AXES_GYRO = "android.sensor.gyroscope_limited_axes_uncalibrated";
    /** The IMUs fixed in the car, {gyroscope, accelerometer}: the Dolphin's smi230 and the Seal's second smi130. */
    static final String[][] CAR_PAIRS = {{"smi230-gyro-iner", "smi230-accel-iner"}, {"smi130-gyro-iner", "smi130-accel-iner"}};
    /** The pair this unit has, once decided; null before or without one. */
    private static volatile String carGyroName, carAccelName;
    /** The period the car's dead reckoning reads that IMU at, in µs. */
    static final int CAR_PERIOD_US = 20_000;
    /** BYD's dispatch leaves the values of a listener whose name contains this unturned. */
    private static final String UNTURNED_LISTENER = "com.android.server.policy.WindowOrientationListener";
    private static final long TURN_CHECK_MS = 3000;
    private static final int TURN_CHECK_EVENTS = 32;
    static final String TURN_UNKNOWN = "unknown", TURN_NONE = "none", TURN_BYD = "byd", TURN_OTHER = "other",
            TURN_UNVERIFIED = "unverified";

    private static final Object lock = new Object();
    private static volatile boolean decided, turnCheckStarted, refused;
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
            if (isCarAccel(event.sensor)) {
                accelEvents++;
                float[] values = event.values;
                if (TURN_BYD.equals(turn) && values != null && values.length >= 2) {
                    // BYD gave x' = y, y' = -x.
                    float x = values[1] == 0 ? 0 : -values[1];
                    values[1] = values[0];
                    values[0] = x;
                    turned++;
                }
            } else if (isCarGyro(event.sensor)) {
                gyroEvents++;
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
     * accelerometer's axes are known to be unusable.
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
        int asked = Math.max(periodUs, CAR_PERIOD_US);
        boolean registered, skipped;
        synchronized (lock) {
            skipped = refused;
            registered = !skipped && manager.registerListener(listener, sensor, asked, latencyUs, handler);
            if (registered) {
                mapsListener = listener;
                mapsManager = manager;
            }
        }
        registrations++;
        try {
            ReportLog.i(TAG, skipped
                    ? "Maps' " + sensor.getName() + " not registered (accelerometer turn " + turn + ")"
                    : "Maps registered " + sensor.getName() + " every " + asked + " us (asked " + periodUs + "): " + registered);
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
                    for (String[] pair : CAR_PAIRS) {
                        carGyro = named(manager, Sensor.TYPE_GYROSCOPE, pair[0]);
                        carAccel = named(manager, Sensor.TYPE_ACCELEROMETER, pair[1]);
                        if (carGyro != null && carAccel != null) break;
                    }
                    if (carGyro == null || carAccel == null) reason = "no car IMU pair here (" + pairNames() + ")";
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
        for (String[] pair : CAR_PAIRS) text.append(text.length() > 0 ? ", " : "").append(pair[0]).append(" + ").append(pair[1]);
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
            new TurnCheck(manager).start(sensor);
        } catch (Throwable error) {
            ended(TURN_UNVERIFIED, "check not started: " + error);
        }
    }

    /** The check's result. Unusable axes: the car's pair is not registered, or is taken off Maps' listener. */
    private static void ended(String result, String detail) {
        turn = result;
        boolean refuse = !TURN_BYD.equals(result) && !TURN_NONE.equals(result);
        if (refuse) {
            synchronized (lock) {
                refused = true;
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
                    : refuse ? "Maps does without the car's sensors" : "Maps' values unchanged"));
        } catch (Throwable ignored) {
        }
    }

    /** Two listeners on one thread: the same accelerometer events as an app sees them and unturned. */
    private static final class TurnCheck {
        private final SensorManager manager;
        private final HandlerThread thread;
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

        TurnCheck(SensorManager manager) {
            this.manager = manager;
            this.thread = new HandlerThread("MorpheMotionTurn");
        }

        void start(Sensor sensor) {
            thread.start();
            Handler handler = new Handler(thread.getLooper());
            // First, so the check ends whatever happens below.
            handler.postDelayed(() -> finish(TURN_UNVERIFIED, "no common event in " + TURN_CHECK_MS + " ms"), TURN_CHECK_MS);
            try {
                boolean plainOn = manager.registerListener(plain, sensor, CAR_PERIOD_US, handler);
                boolean rawOn = manager.registerListener(raw, sensor, CAR_PERIOD_US, handler);
                if (!plainOn || !rawOn) handler.post(() -> finish(TURN_UNVERIFIED, "listeners not registered (" + plainOn + ", " + rawOn + ")"));
            } catch (Throwable error) {
                handler.post(() -> finish(TURN_UNVERIFIED, "listeners not registered: " + error));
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
                finish(TURN_NONE, "an app sees the chip's values");
            } else if (app[0] == chip[1] && app[1] == -chip[0]) {
                finish(TURN_BYD, "an app sees x' = y, y' = -x");
            } else {
                finish(TURN_OTHER, "app " + app[0] + ", " + app[1] + "; chip " + chip[0] + ", " + chip[1]);
            }
        }

        /** On the check's thread. */
        private void finish(String result, String detail) {
            if (done) return;
            done = true;
            try {
                manager.unregisterListener(plain);
                manager.unregisterListener(raw);
            } catch (Throwable ignored) {
            }
            thread.quitSafely();
            ended(result, detail);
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

    /** For the problem report (main process). */
    static JSONObject report() throws JSONException {
        Sensor inUse = gyro;
        long first = firstEventAt;
        String reason = why, seen = sensors;
        return new JSONObject()
                .put("decided", decided)
                .put("in_use", inUse != null && !refused)
                .put("reason", reason != null ? reason : JSONObject.NULL)
                .put("turn", turn)
                .put("refused", refused)
                .put("registrations", registrations)
                .put("gyro_events", gyroEvents)
                .put("accel_events", accelEvents)
                .put("turned", turned)
                .put("first_event_at", first != 0 ? ReportBuilder.formatUtc(first) : JSONObject.NULL)
                .put("sensors", seen != null ? seen : JSONObject.NULL);
    }
}
