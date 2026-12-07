package app.zaxor.extension.maps;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.HandlerThread;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * BYD DiLink 3 dead-reckoning motion sensor bridge (opt-in patch).
 *
 * Maps' inertial stage requires an uncalibrated gyroscope (type 16) or limited-axes gyro,
 * which BYD DiLink 3 omits while exposing the car's fixed IMU (smi230-gyro-iner /
 * smi230-accel-iner). On BYD builds lacking type 16 and exposing the smi230 pair, this
 * class feeds Maps the fixed car IMU at 20 ms and automatically verifies & compensates
 * BYD's quarter-turn accelerometer rotation (x' = y, y' = -x).
 *
 * Completely inert on non-BYD phones and when disabled or Master Paused.
 */
public final class MapsBydMotionSensors {
    static final int TYPE_GYROSCOPE_UNCALIBRATED = 16;
    private static final String LIMITED_AXES_GYRO = "android.sensor.gyroscope_limited_axes_uncalibrated";
    static final String CAR_GYRO = "smi230-gyro-iner";
    static final String CAR_ACCEL = "smi230-accel-iner";
    static final int CAR_PERIOD_US = 20_000;
    private static final String UNTURNED_LISTENER = "com.android.server.policy.WindowOrientationListener";
    private static final long TURN_CHECK_MS = 3000L;
    private static final int TURN_CHECK_EVENTS = 32;

    static final String TURN_UNKNOWN = "unknown";
    static final String TURN_NONE = "none";
    static final String TURN_BYD = "byd";
    static final String TURN_OTHER = "other";
    static final String TURN_UNVERIFIED = "unverified";

    private static final Object LOCK = new Object();
    private static volatile boolean decided;
    private static volatile boolean turnCheckStarted;
    private static volatile boolean refused;
    private static volatile Sensor gyro;
    private static volatile Sensor accel;
    private static volatile String turn = TURN_UNKNOWN;
    private static SensorEventListener mapsListener;
    private static SensorManager mapsManager;

    private MapsBydMotionSensors() {}

    public static Sensor defaultSensor(SensorManager manager, int type) {
        Sensor stock = manager.getDefaultSensor(type);
        try {
            if (ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.BYD_MOTION_SENSORS) return stock;
            decide(manager);
            if (gyro == null) return stock;
            switch (type) {
                case TYPE_GYROSCOPE_UNCALIBRATED:
                    return gyro;
                case Sensor.TYPE_ACCELEROMETER:
                    return accel;
                case Sensor.TYPE_GRAVITY:
                case Sensor.TYPE_LINEAR_ACCELERATION:
                    return null;
                default:
                    return stock;
            }
        } catch (Throwable ignored) {
            return stock;
        }
    }

    public static int type(Sensor sensor) {
        int stockType = sensor.getType();
        try {
            if (ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.BYD_MOTION_SENSORS) return stockType;
            return gyro != null && isCarGyro(sensor) ? TYPE_GYROSCOPE_UNCALIBRATED : stockType;
        } catch (Throwable ignored) {
            return stockType;
        }
    }

    public static void onEvent(SensorEvent event) {
        try {
            if (ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.BYD_MOTION_SENSORS) return;
            if (gyro == null || event == null || event.sensor == null) return;
            if (isCarAccel(event.sensor) && TURN_BYD.equals(turn) && event.values != null && event.values.length >= 2) {
                undoBydQuarterTurn(event.values);
            }
        } catch (Throwable ignored) {}
    }

    public static boolean register(SensorManager manager, SensorEventListener listener, Sensor sensor,
                                   int periodUs, int latencyUs, Handler handler) {
        boolean isCarSensor = false;
        try {
            isCarSensor = !ZaxorMapsPrefs.isMasterPaused()
                    && ZaxorMapsPrefs.BYD_MOTION_SENSORS
                    && gyro != null
                    && sensor != null
                    && (isCarGyro(sensor) || isCarAccel(sensor));
        } catch (Throwable ignored) {}
        if (!isCarSensor) {
            return manager.registerListener(listener, sensor, periodUs, latencyUs, handler);
        }
        int asked = Math.max(periodUs, CAR_PERIOD_US);
        synchronized (LOCK) {
            if (refused) return false;
            boolean ok = manager.registerListener(listener, sensor, asked, latencyUs, handler);
            if (ok) {
                mapsListener = listener;
                mapsManager = manager;
                ZaxorMapsPrefs.recordHit("byd_imu.registered");
            }
            return ok;
        }
    }

    /** Pure-Java inverse of BYD's quarter-turn (x' = y, y' = -x) -> (x = -y', y = x'). */
    static void undoBydQuarterTurn(float[] values) {
        if (values == null || values.length < 2) return;
        float x = values[1] == 0f ? 0f : -values[1];
        values[1] = values[0];
        values[0] = x;
    }

    /** Pure-Java turn classification between app-visible and unturned chip readings. */
    static String classifyTurn(float[] app, float[] chip) {
        if (app == null || chip == null || app.length < 2 || chip.length < 2) return TURN_UNVERIFIED;
        if (chip[0] == 0f && chip[1] == 0f) return TURN_UNKNOWN;
        if (app[0] == chip[0] && app[1] == chip[1]) return TURN_NONE;
        if (app[0] == chip[1] && app[1] == -chip[0]) return TURN_BYD;
        return TURN_OTHER;
    }

    private static boolean isCarGyro(Sensor sensor) {
        return sensor.getType() == Sensor.TYPE_GYROSCOPE && CAR_GYRO.equals(sensor.getName());
    }

    private static boolean isCarAccel(Sensor sensor) {
        return sensor.getType() == Sensor.TYPE_ACCELEROMETER && CAR_ACCEL.equals(sensor.getName());
    }

    private static void decide(SensorManager manager) {
        if (decided) return;
        synchronized (LOCK) {
            if (decided) return;
            Sensor foundGyro = null;
            Sensor foundAccel = null;
            try {
                if (MapsAudioRouting.isBydBuild()
                        && manager.getDefaultSensor(TYPE_GYROSCOPE_UNCALIBRATED) == null
                        && !hasLimitedAxesGyro(manager)) {
                    foundGyro = findNamed(manager, Sensor.TYPE_GYROSCOPE, CAR_GYRO);
                    foundAccel = findNamed(manager, Sensor.TYPE_ACCELEROMETER, CAR_ACCEL);
                }
            } catch (Throwable ignored) {}
            if (foundGyro != null && foundAccel != null) {
                accel = foundAccel;
                gyro = foundGyro;
            }
            decided = true;
            if (foundGyro != null && foundAccel != null) {
                startTurnCheck(manager, foundAccel);
            }
        }
    }

    private static boolean hasLimitedAxesGyro(SensorManager manager) {
        List<Sensor> all = manager.getSensorList(Sensor.TYPE_ALL);
        if (all == null) return false;
        for (Sensor s : all) {
            if (LIMITED_AXES_GYRO.equals(s.getStringType())) return true;
        }
        return false;
    }

    private static Sensor findNamed(SensorManager manager, int type, String name) {
        List<Sensor> list = manager.getSensorList(type);
        if (list == null) return null;
        for (Sensor s : list) {
            if (name.equals(s.getName())) return s;
        }
        return null;
    }

    private static void startTurnCheck(SensorManager manager, Sensor sensor) {
        synchronized (LOCK) {
            if (turnCheckStarted) return;
            turnCheckStarted = true;
        }
        try {
            new TurnCheck(manager).start(sensor);
        } catch (Throwable ignored) {
            ended(TURN_UNVERIFIED);
        }
    }

    private static void ended(String result) {
        turn = result;
        if (!TURN_BYD.equals(result) && !TURN_NONE.equals(result)) {
            synchronized (LOCK) {
                refused = true;
                if (mapsListener != null && mapsManager != null) {
                    try {
                        mapsManager.unregisterListener(mapsListener, gyro);
                        mapsManager.unregisterListener(mapsListener, accel);
                    } catch (Throwable ignored) {}
                }
            }
        }
    }

    private static final class TurnCheck {
        private final SensorManager manager;
        private final HandlerThread thread;
        private final Map<Long, float[]> plainEvents = recent();
        private final Map<Long, float[]> rawEvents = recent();
        private boolean done;

        final SensorEventListener plain = new SensorEventListener() {
            @Override public void onSensorChanged(SensorEvent event) { seen(event, false); }
            @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}
        };

        final SensorEventListener raw = new SensorEventListener() {
            @Override public void onSensorChanged(SensorEvent event) { seen(event, true); }
            @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}
            @Override public String toString() { return "ZaxorMotionSensors unturned view, as " + UNTURNED_LISTENER; }
        };

        TurnCheck(SensorManager manager) {
            this.manager = manager;
            this.thread = new HandlerThread("ZaxorMotionTurn");
        }

        void start(Sensor sensor) {
            thread.start();
            Handler handler = new Handler(thread.getLooper());
            handler.postDelayed(() -> finish(TURN_UNVERIFIED), TURN_CHECK_MS);
            try {
                boolean pOn = manager.registerListener(plain, sensor, CAR_PERIOD_US, handler);
                boolean rOn = manager.registerListener(raw, sensor, CAR_PERIOD_US, handler);
                if (!pOn || !rOn) handler.post(() -> finish(TURN_UNVERIFIED));
            } catch (Throwable ignored) {
                handler.post(() -> finish(TURN_UNVERIFIED));
            }
        }

        private void seen(SensorEvent event, boolean unturned) {
            if (done || event.values == null || event.values.length < 2) return;
            float[] vals = {event.values[0], event.values[1]};
            float[] other = (unturned ? plainEvents : rawEvents).remove(event.timestamp);
            if (other == null) {
                (unturned ? rawEvents : plainEvents).put(event.timestamp, vals);
                return;
            }
            float[] app = unturned ? other : vals;
            float[] chip = unturned ? vals : other;
            String verdict = classifyTurn(app, chip);
            if (!TURN_UNKNOWN.equals(verdict)) {
                finish(verdict);
            }
        }

        private void finish(String result) {
            if (done) return;
            done = true;
            try {
                manager.unregisterListener(plain);
                manager.unregisterListener(raw);
            } catch (Throwable ignored) {}
            thread.quitSafely();
            ended(result);
        }

        private static Map<Long, float[]> recent() {
            return new LinkedHashMap<Long, float[]>() {
                @Override protected boolean removeEldestEntry(Map.Entry<Long, float[]> eldest) {
                    return size() > TURN_CHECK_EVENTS;
                }
            };
        }
    }
}
