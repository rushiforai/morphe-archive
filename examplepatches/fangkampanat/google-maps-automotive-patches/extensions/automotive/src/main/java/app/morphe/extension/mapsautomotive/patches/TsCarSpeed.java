package app.morphe.extension.mapsautomotive.patches;

import android.content.Context;
import android.os.Build;
import android.os.SystemClock;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Method;
import java.util.TreeSet;

/**
 * The car's speed and gear from the TS car adapter on DiLink 5 (the Sealion 7, Android 11), which has no BYD SDK, for
 * WheelSpeed: the adapter's "sensor" manager's getCurrentSpeed (km/h) and its "body" manager's getShiftMode (1 P, 3 N,
 * 4 D), the getters the Sealion 7 owner's telemetry app reads (issue #33). R is never read as R: with R the 360°
 * camera restarts the adapter's service, so the adapter unbinds and reads fail until it binds again; 2 (that app's
 * guess for R, never seen there) and any other value are an unknown gear. A speed outside 0 to 282 is a failed read.
 * <p>
 * Managers are taken on a read once the adapter is bound (in its connection callback getCarAdapterManager waits for a
 * lock the callback holds) and dropped when it unbinds, since a new connection serves new ones. While it is unbound
 * this connects it again every 5 s (every 30 s after 12 tries without a bind), unless BYD battery's TS reader reads it,
 * which does that itself; the speed probe then leaves it to this. A failed setup is tried again every 30 s. getInstance
 * and connect run under {@link TsEnergyReader#ADAPTER_LOCK}, which the other readers of the adapter take too. By
 * reflection; no TS class is bundled. The posting thread only; the report reads the volatile fields.
 */
final class TsCarSpeed {
    private static final String SENSOR_MANAGER = "sensor", BODY_MANAGER = "body";
    private static final String SPEED_GETTER = "getCurrentSpeed", GEAR_GETTER = "getShiftMode";
    static final int TS_PARK = 1, TS_NEUTRAL = 3, TS_DRIVE = 4;
    private static final long RECONNECT_MS = 5000, SLOW_RECONNECT_MS = 30_000, RETRY_INIT_MS = 30_000;
    private static final int FAST_CONNECTS = 12;
    private static final double MAX_KMH = 282;
    private static final int MAX_RAW_GEARS = 12;

    private Context context;
    private Object adapter;
    private Method boundGetter, connect, managerGetter;
    private long initAtMs;
    private int connectsSinceBind;
    private Object sensor, body;
    private Method speedGetter, gearGetter;
    private boolean wasBound;
    private long unboundSinceMs, lastConnectMs;
    private final TreeSet<Integer> rawGears = new TreeSet<>();

    private volatile String state = "not started", speedState = "not resolved", gearState = "not resolved";
    private volatile int inits, binds, unbinds, connects, speedReads, speedFailures, gearReads, gearFailures;
    private volatile String rawGearsSeen = "";

    /** Whether the TS car adapter can be there: Android 11 or newer and its class is found (not initialized). Never throws. */
    static boolean available() {
        if (Build.VERSION.SDK_INT < 30) return false;
        try {
            Class.forName(TsEnergyReader.ADAPTER_CLASS, false, TsCarSpeed.class.getClassLoader());
            return true;
        } catch (Throwable error) {
            return false;
        }
    }

    /** The adapter's instance and methods, and a connect unless BYD battery's reader keeps it connected. */
    String init(Context appContext) {
        context = appContext;
        initAtMs = SystemClock.elapsedRealtime();
        inits++;
        try {
            Class<?> type = Class.forName(TsEnergyReader.ADAPTER_CLASS);
            Object instance;
            synchronized (TsEnergyReader.ADAPTER_LOCK) {
                instance = type.getMethod("getInstance", Context.class).invoke(null, appContext.getApplicationContext());
            }
            if (instance == null) return state = "getInstance returned null";
            boundGetter = type.getMethod("isCarServiceBound");
            connect = type.getMethod("connect");
            managerGetter = type.getMethod("getCarAdapterManager", String.class);
            adapter = instance;
            state = "connecting";
            if (!Boolean.TRUE.equals(boundGetter.invoke(adapter))) connectUnlessBatteryDoes();
            return state;
        } catch (Throwable error) {
            adapter = null;
            return state = "error " + BydEnergyReader.describe(error);
        }
    }

    /** km/h, or NaN when the adapter is unbound or the read fails. Never throws. */
    double speedKmh() {
        try {
            if (!bound()) return Double.NaN;
            if (sensor == null) {
                sensor = managerGetter.invoke(adapter, SENSOR_MANAGER);
                speedGetter = sensor != null ? sensor.getClass().getMethod(SPEED_GETTER) : null;
                speedState = sensor == null ? "no sensor manager" : "ok " + sensor.getClass().getName();
                if (sensor == null) return failedSpeed();
            }
            Object value = speedGetter.invoke(sensor);
            double kmh = value instanceof Number ? ((Number) value).doubleValue() : Double.NaN;
            if (!(kmh >= 0 && kmh <= MAX_KMH)) return failedSpeed();
            speedReads++;
            return kmh;
        } catch (Throwable error) {
            sensor = null;
            speedState = "error " + BydEnergyReader.describe(error);
            return failedSpeed();
        }
    }

    /** {@link BydGear#PARK}, {@link BydGear#NEUTRAL}, {@link BydGear#DRIVE} or {@link BydGear#UNKNOWN}. Never throws. */
    int gear() {
        try {
            if (!bound()) return BydGear.UNKNOWN;
            if (body == null) {
                body = managerGetter.invoke(adapter, BODY_MANAGER);
                gearGetter = body != null ? body.getClass().getMethod(GEAR_GETTER) : null;
                gearState = body == null ? "no body manager" : "ok " + body.getClass().getName();
                if (body == null) {
                    gearFailures++;
                    return BydGear.UNKNOWN;
                }
            }
            Object value = gearGetter.invoke(body);
            if (!(value instanceof Integer)) {
                gearFailures++;
                return BydGear.UNKNOWN;
            }
            int raw = (Integer) value;
            gearReads++;
            noteRawGear(raw);
            return classify(raw);
        } catch (Throwable error) {
            body = null;
            gearState = "error " + BydEnergyReader.describe(error);
            gearFailures++;
            return BydGear.UNKNOWN;
        }
    }

    /** The TS shift mode as a gear: 1 P, 3 N, 4 D; anything else unknown. Plain Java. */
    static int classify(int raw) {
        switch (raw) {
            case TS_PARK:
                return BydGear.PARK;
            case TS_NEUTRAL:
                return BydGear.NEUTRAL;
            case TS_DRIVE:
                return BydGear.DRIVE;
            default:
                return BydGear.UNKNOWN;
        }
    }

    private double failedSpeed() {
        speedFailures++;
        return Double.NaN;
    }

    // Managers are dropped while unbound; reconnects every 5 s (30 s after 12 tries) unless BYD battery's reader does.
    private boolean bound() throws Exception {
        long at = SystemClock.elapsedRealtime();
        if (adapter == null) {
            if (context == null || at - initAtMs < RETRY_INIT_MS) return false;
            init(context);
            if (adapter == null) return false;
        }
        boolean now = Boolean.TRUE.equals(boundGetter.invoke(adapter));
        if (now != wasBound) {
            wasBound = now;
            if (now) {
                binds++;
                connectsSinceBind = 0;
                state = "bound";
            } else {
                unbinds++;
                unboundSinceMs = at;
                state = "not bound";
            }
        }
        if (now) return true;
        sensor = null;
        body = null;
        if (unboundSinceMs == 0) unboundSinceMs = at;
        long every = connectsSinceBind < FAST_CONNECTS ? RECONNECT_MS : SLOW_RECONNECT_MS;
        if (at - unboundSinceMs >= RECONNECT_MS && at - lastConnectMs >= every) connectUnlessBatteryDoes();
        return false;
    }

    private void connectUnlessBatteryDoes() throws Exception {
        if (BydBatteryPatch.usesTsAdapter()) {
            state = "not bound (BYD battery connects it)";
            return;
        }
        lastConnectMs = SystemClock.elapsedRealtime();
        connects++;
        connectsSinceBind++;
        synchronized (TsEnergyReader.ADAPTER_LOCK) {
            connect.invoke(adapter);
        }
    }

    private void noteRawGear(int raw) {
        if (rawGears.contains(raw) || rawGears.size() >= MAX_RAW_GEARS) return;
        rawGears.add(raw);
        rawGearsSeen = rawGears.toString();
    }

    JSONObject report() throws JSONException {
        return new JSONObject()
                .put("state", state)
                .put("inits", inits)
                .put("speed", speedState)
                .put("gear", gearState)
                .put("binds", binds)
                .put("unbinds", unbinds)
                .put("connects", connects)
                .put("speed_reads", speedReads)
                .put("speed_failures", speedFailures)
                .put("gear_reads", gearReads)
                .put("gear_failures", gearFailures)
                .put("raw_gears_seen", rawGearsSeen.isEmpty() ? new JSONArray() : new JSONArray(rawGearsSeen));
    }
}
