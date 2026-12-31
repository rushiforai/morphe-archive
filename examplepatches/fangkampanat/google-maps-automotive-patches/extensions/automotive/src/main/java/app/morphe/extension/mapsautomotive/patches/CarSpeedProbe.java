package app.morphe.extension.mapsautomotive.patches;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Process;
import android.os.SystemClock;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import app.morphe.extension.shared.Utils;

/**
 * Car speed probe (patch "BYD motion sensors", switch "wheel_speed"; from 0.2.3, issue #33): on a BYD with Android 11
 * or newer whose BYD battery does not read the BYD SDK (DiLink 5, the Sealion 7), while Maps' location pipeline runs,
 * looks for a place to read the car's speed. Every 2 s, next to the GPS speed of the last fix, it reads:
 * <ul>
 * <li>Android's car API through a Car connection of its own, made with a lifecycle listener (a Car made without one
 * ends its process when the car service restarts): PERF_VEHICLE_SPEED and PERF_VEHICLE_SPEED_DISPLAY (m/s, kept as
 * km/h), with whether Maps holds CAR_SPEED and whether the car lists the two properties;</li>
 * <li>the TS car adapter's general manager: every get/is method without parameters whose name has "speed" and that
 * returns a number, and getNaviGyroAccelUpdateMsg, taken apart into its numbers (array elements, or public numeric
 * fields and get/is methods).</li>
 * </ul>
 * Each number keeps reads, failures, changes and, while the GPS says 10 km/h or more, its correlation with the GPS speed
 * and how often it read 0; at a stop (GPS below 1 km/h), how often it read more than 1. A speed (the car API's and the
 * TS getters') also keeps its ratio to the GPS speed (mean and spread), maximum and last value. A part of the navigation
 * message keeps its ratio only when it behaves like a speed (correlation 0.9 or more over 5 min of driving, and a steady
 * ratio), and never a value, maximum or mean, so no position can be worked out from a report; parts with a position word
 * in their name are not read at all. Once, names
 * only: the TS adapter's public methods and the general manager's methods with parameters (listeners). A log line every
 * minute while moving, with the speeds only.
 * <p>
 * Read-only: Maps' own car connection and hooks are untouched, and nothing here reaches Maps. A later build picks a
 * source from a report. The TS adapter is asked to connect (every 30 s while unbound) only when neither BYD battery nor
 * the wheel speed (WheelSpeed.readsTs) reads it, since those connect it themselves.
 */
@SuppressWarnings("unused")
public final class CarSpeedProbe {
    private static final String TAG = "MorpheCarSpeedProbe";
    static final long PERIOD_MS = 2000;
    static final int PERF_VEHICLE_SPEED = 0x11600207, PERF_VEHICLE_SPEED_DISPLAY = 0x11600208;
    private static final String CAR_SPEED_PERMISSION = "android.car.permission.CAR_SPEED";
    private static final String NAVI_MESSAGE = "getNaviGyroAccelUpdateMsg";
    /** How long Car.createCar may wait for the car service, on the probe's thread. */
    private static final long CAR_WAIT_MS = 3000;
    static final double MOVING_KMH = 10, STANDING_KMH = 1;
    /**
     * A navigation part's ratio to the GPS speed is kept only from this correlation, this many moving pairs (5 min of
     * driving at 2 s) and a steady ratio (spread at most this share of its mean): a speed keeps a steady ratio, a
     * coordinate divided by a changing speed does not.
     */
    static final double SPEED_LIKE_CORRELATION = 0.9, SPEED_LIKE_RATIO_SPREAD = 0.1;
    static final int SPEED_LIKE_PAIRS = 150;
    private static final long LOG_EVERY_MS = 60_000;
    private static final int MAX_LOG_LINES = 60, MAX_NAMES = 120, MAX_NAVI_PARTS = 12, MAX_TRIES = 3, MAX_SOURCES = 40;
    /** A source that failed this many reads without one success is not read again in this process. */
    private static final int GIVE_UP_FAILURES = 30;
    /** Name words of a navigation part that is never read: it may hold the car's position. */
    private static final Set<String> POSITION_WORDS = new HashSet<>(Arrays.asList("lat", "latitude", "lon", "lng",
            "longitude", "alt", "altitude", "height", "elevation", "pos", "position", "coord", "coords", "coordinate",
            "coordinates", "gps", "gnss", "geo", "loc", "location"));

    private static final Object lock = new Object();
    private static Handler handler;
    private static volatile boolean running;
    private static volatile int generation;
    private static volatile String status = "not started";
    private static volatile int starts, ticks;
    /** Names of sources beyond the 40 kept. Guarded by lock. */
    private static final Set<String> dropped = new HashSet<>();

    // The car API. Written on the probe's thread; the lifecycle listener (main thread) clears the manager.
    private static volatile Object car, propertyManager;
    private static Method isConnected, getCarManager, getFloat;
    // The probe's thread only.
    private static int carTries, tsTries, tsUnboundTicks;
    private static Object tsAdapter, tsGeneral, tsSensor;
    private static Method tsBound, tsConnect, naviGetter;
    private static final List<Method> tsSpeedGetters = new ArrayList<>(), tsSensorSpeedGetters = new ArrayList<>();
    /** The sensor manager was asked for on this connection (it may have none). */
    private static boolean tsSensorAsked;
    private static long lastLogMs;
    private static int logLines;
    private static String naviLast, loggedCarApi;

    // Read by the report.
    private static volatile String carApi = "not tried", permission, tsState = "not tried", naviType, naviShape;
    private static volatile String tsSensorState = "not asked";
    private static volatile Boolean speedListed, displayListed;
    private static volatile int naviReads, naviChanges, carDisconnects;
    /** Raised by the lifecycle listener at each "not ready": a manager fetched across one is not kept. */
    private static volatile int carGeneration;
    /** carGeneration when the kept manager was fetched (the probe's thread). */
    private static int managerGeneration;
    private static volatile JSONArray adapterMethods, generalListeners;
    /** Guarded by lock. */
    private static final Map<String, Track> tracks = new LinkedHashMap<>();

    private CarSpeedProbe() {
    }

    /** From WheelSpeed.start, when the BYD SDK gives no speed: Maps' location pipeline started. */
    static void start() {
        try {
            if (Build.VERSION.SDK_INT < 30) return;
            int loop;
            synchronized (lock) {
                if (running) return;
                if (handler == null) {
                    HandlerThread thread = new HandlerThread("MorpheCarSpeedProbe", Process.THREAD_PRIORITY_BACKGROUND);
                    thread.start();
                    handler = new Handler(thread.getLooper());
                }
                running = true;
                starts++;
                loop = ++generation;
                status = "running";
                handler.post(() -> tick(loop));
            }
            if (starts == 1) ReportLog.i(TAG, "car speed probe started: car API and TS adapter every " + PERIOD_MS + " ms next to the GPS speed");
        } catch (Throwable error) {
            status = "start failed";
            ReportLog.w(TAG, "car speed probe not started", error);
        }
    }

    /** From WheelSpeed.stop: Maps' location pipeline stops. */
    static void stop() {
        synchronized (lock) {
            if (!running) return;
            running = false;
            generation++;
            status = "stopped";
        }
    }

    private static void tick(int loop) {
        if (loop != generation) return;
        boolean ok = false;
        try {
            Context context = Utils.isContextSet() ? Utils.getContext() : null;
            if (context != null) {
                double gpsKmh = BydAltitude.speedKmh(context);
                readCar(context, gpsKmh);
                readTs(context, gpsKmh);
                maybeLog(gpsKmh);
                // So a report built in the report screen's process has the probe's state (at most once a minute).
                ReportBuilder.saveSnapshot(context.getApplicationContext(), false);
            }
            ticks++;
            ok = true;
        } catch (Throwable error) {
            status = "tick failed: " + BydEnergyReader.describe(error);
        }
        synchronized (lock) {
            if (loop != generation || !running) return;
            if (ok) status = "running";
            if (handler != null) handler.postDelayed(() -> tick(loop), PERIOD_MS);
        }
    }

    // ---- Android's car API ----

    private static void readCar(Context context, double gpsKmh) {
        Object manager = propertyManager;
        if (manager == null) {
            if (car == null) {
                if (carTries >= MAX_TRIES) return;
                carTries++;
                connectCar(context);
            }
            manager = car != null ? fetchPropertyManager() : null;
            if (!carApi.equals(loggedCarApi)) {
                loggedCarApi = carApi;
                ReportLog.i(TAG, "car API: " + carApi + "; CAR_SPEED " + permission + ", PERF_VEHICLE_SPEED listed " + speedListed
                        + ", PERF_VEHICLE_SPEED_DISPLAY listed " + displayListed);
            }
            if (manager == null) return;
        }
        Object current = manager;
        // Through a dead car service a read may give 0 instead of failing: no read while not connected, nor with a
        // manager from before a "not ready" (a quick reconnect between two ticks).
        if (!connected(car) || managerGeneration != carGeneration) {
            if (propertyManager == current) propertyManager = null;
            carApi = "not connected";
            return;
        }
        readNumber("car_api.speed_kmh", true, gpsKmh, () -> kmh(getFloat.invoke(current, PERF_VEHICLE_SPEED, 0)));
        readNumber("car_api.speed_display_kmh", true, gpsKmh, () -> kmh(getFloat.invoke(current, PERF_VEHICLE_SPEED_DISPLAY, 0)));
    }

    /** Car.createCar(Context, Handler, long, CarServiceLifecycleListener) (Android 11): never the variant that ends its process. */
    private static void connectCar(Context context) {
        Object made = null;
        try {
            permission = context.checkSelfPermission(CAR_SPEED_PERMISSION) == PackageManager.PERMISSION_GRANTED ? "granted" : "denied";
            Class<?> carClass = Class.forName("android.car.Car");
            Class<?> listenerType = Class.forName("android.car.Car$CarServiceLifecycleListener");
            Method create = carClass.getMethod("createCar", Context.class, Handler.class, long.class, listenerType);
            isConnected = carClass.getMethod("isConnected");
            getCarManager = carClass.getMethod("getCarManager", String.class);
            Object listener = Proxy.newProxyInstance(listenerType.getClassLoader(), new Class<?>[]{listenerType}, (proxy, method, args) -> {
                switch (method.getName()) {
                    case "onLifecycleChanged":
                        // Main thread. Not ready: the car service went away; the Car connects again by itself.
                        if (!(args != null && args.length > 1 && Boolean.TRUE.equals(args[1]))) {
                            if (propertyManager != null) carDisconnects++;
                            propertyManager = null;
                            carGeneration++;
                        }
                        return null;
                    case "hashCode":
                        return System.identityHashCode(proxy);
                    case "equals":
                        return args != null && args.length == 1 && proxy == args[0];
                    case "toString":
                        return "MorpheCarSpeedProbe car lifecycle";
                    default:
                        return null;
                }
            });
            made = create.invoke(null, context.getApplicationContext(), handler, CAR_WAIT_MS, listener);
            if (made == null) {
                carApi = "Car.createCar returned null";
                return;
            }
            car = made;
            carApi = "Car made";
        } catch (Throwable error) {
            carApi = "error " + BydEnergyReader.describe(cause(error));
            disconnect(made);
        }
    }

    private static boolean connected(Object made) {
        try {
            return made != null && Boolean.TRUE.equals(isConnected.invoke(made));
        } catch (Throwable error) {
            return false;
        }
    }

    /** The property manager of a connected Car, with the two properties' listing once; null otherwise. */
    private static Object fetchPropertyManager() {
        Object made = car;
        int fetchedIn = carGeneration;
        try {
            if (!connected(made)) {
                carApi = "not connected";
                return null;
            }
            Object manager = getCarManager.invoke(made, "property");
            if (manager == null) {
                carApi = "no property manager";
                return null;
            }
            Class<?> type = manager.getClass();
            if (speedListed == null) {
                Method config = type.getMethod("getCarPropertyConfig", int.class);
                speedListed = config.invoke(manager, PERF_VEHICLE_SPEED) != null;
                displayListed = config.invoke(manager, PERF_VEHICLE_SPEED_DISPLAY) != null;
            }
            getFloat = type.getMethod("getFloatProperty", int.class, int.class);
            if (fetchedIn != carGeneration) {
                // The car service went away while fetching: this manager is dead.
                carApi = "not connected";
                return null;
            }
            managerGeneration = fetchedIn;
            propertyManager = manager;
            carApi = "connected";
            return manager;
        } catch (Throwable error) {
            carApi = "error " + BydEnergyReader.describe(cause(error));
            // A Car that cannot serve the property manager is let go; a later try makes a new one.
            car = null;
            disconnect(made);
            return null;
        }
    }

    private static void disconnect(Object made) {
        if (made == null) return;
        try {
            made.getClass().getMethod("disconnect").invoke(made);
        } catch (Throwable ignored) {
        }
    }

    private static double kmh(Object metresPerSecond) {
        return metresPerSecond instanceof Number ? ((Number) metresPerSecond).doubleValue() * 3.6 : Double.NaN;
    }

    // ---- The TS car adapter ----

    private static void readTs(Context context, double gpsKmh) {
        try {
            if (tsAdapter == null) {
                if (tsTries >= MAX_TRIES) return;
                if (HudCluster.opensFirst(context)) {
                    tsState = "waits for the head-up display to open";
                    return;
                }
                tsTries++;
                Class<?> type = Class.forName(TsEnergyReader.ADAPTER_CLASS);
                Object adapter;
                synchronized (TsEnergyReader.ADAPTER_LOCK) {
                    adapter = type.getMethod("getInstance", Context.class).invoke(null, context.getApplicationContext());
                }
                if (adapter == null) {
                    tsState = "getInstance returned null";
                    return;
                }
                tsBound = type.getMethod("isCarServiceBound");
                tsConnect = type.getMethod("connect");
                tsAdapter = adapter;
                adapterMethods = methodNames(type, false);
            }
            if (!Boolean.TRUE.equals(tsBound.invoke(tsAdapter))) {
                tsGeneral = null;
                tsSensor = null;
                tsSensorAsked = false;
                // BYD battery's reader, or WheelSpeed's when it reads the car's speed here, connects the adapter itself.
                boolean batteryReads = BydBatteryPatch.usesTsAdapter(), wheelSpeedReads = WheelSpeed.readsTs();
                tsState = batteryReads ? "not bound (BYD battery connects it)"
                        : wheelSpeedReads ? "not bound (the wheel speed connects it)" : "not bound";
                if (!batteryReads && !wheelSpeedReads && tsUnboundTicks++ % 15 == 0) {
                    synchronized (TsEnergyReader.ADAPTER_LOCK) {
                        tsConnect.invoke(tsAdapter);
                    }
                }
                return;
            }
            tsUnboundTicks = 0;
            if (tsGeneral == null && !resolveGeneral()) return;
            for (Method getter : tsSpeedGetters) {
                readNumber("ts." + getter.getName(), true, gpsKmh, () -> number(getter.invoke(tsGeneral)));
            }
            if (naviGetter != null) readNavi(gpsKmh);
            // The sensor manager's getCurrentSpeed is the one WheelSpeed sends to Maps on DiLink 5 (issue #33).
            if (!tsSensorAsked) {
                // Asked once per connection: a failure here leaves the general manager's reads alone.
                tsSensorAsked = true;
                try {
                    resolveSensor();
                } catch (Throwable error) {
                    tsSensor = null;
                    tsSensorSpeedGetters.clear();
                    tsSensorState = "error " + BydEnergyReader.describe(cause(error));
                }
            }
            for (Method getter : tsSensorSpeedGetters) {
                readNumber("ts.sensor." + getter.getName(), true, gpsKmh, () -> number(getter.invoke(tsSensor)));
            }
        } catch (Throwable error) {
            tsGeneral = null;
            tsSensor = null;
            tsSensorAsked = false;
            tsState = "error " + BydEnergyReader.describe(cause(error));
        }
    }

    private static boolean resolveGeneral() throws Exception {
        Object general = tsAdapter.getClass().getMethod("getCarAdapterManager", String.class).invoke(tsAdapter, "general");
        if (general == null) {
            tsState = "no general manager";
            return false;
        }
        Class<?> type = general.getClass();
        tsSpeedGetters.clear();
        naviGetter = null;
        TreeSet<String> names = new TreeSet<>();
        for (Method method : type.getMethods()) {
            if (!isGetter(method)) continue;
            String name = method.getName();
            if (name.equals(NAVI_MESSAGE)) {
                naviGetter = method;
            } else if (name.toLowerCase(Locale.ROOT).contains("speed") && isNumber(method.getReturnType()) && names.add(name)) {
                tsSpeedGetters.add(method);
            }
        }
        tsSpeedGetters.sort((a, b) -> a.getName().compareTo(b.getName()));
        if (generalListeners == null) generalListeners = methodNames(type, true);
        tsGeneral = general;
        tsState = "bound, " + tsSpeedGetters.size() + " speed getters" + (naviGetter != null ? ", " + NAVI_MESSAGE : "");
        ReportLog.i(TAG, "TS adapter: " + tsState + ": " + names);
        return true;
    }

    /** The sensor manager's number getters named like a speed; none when it has no sensor manager. */
    private static void resolveSensor() throws Exception {
        tsSensorSpeedGetters.clear();
        Object sensor = tsAdapter.getClass().getMethod("getCarAdapterManager", String.class).invoke(tsAdapter, "sensor");
        if (sensor == null) {
            tsSensorState = "no sensor manager";
            return;
        }
        TreeSet<String> names = new TreeSet<>();
        for (Method method : sensor.getClass().getMethods()) {
            String name = method.getName();
            if (isGetter(method) && name.toLowerCase(Locale.ROOT).contains("speed") && isNumber(method.getReturnType()) && names.add(name)) {
                tsSensorSpeedGetters.add(method);
            }
        }
        tsSensorSpeedGetters.sort((a, b) -> a.getName().compareTo(b.getName()));
        tsSensor = sensor;
        tsSensorState = sensor.getClass().getName() + ", " + tsSensorSpeedGetters.size() + " speed getters";
        ReportLog.i(TAG, "TS adapter sensor manager: " + tsSensorState + ": " + names);
    }

    /** A public get/is method without parameters, not static and not Object's: one that only reads. */
    private static boolean isGetter(Method method) {
        String name = method.getName();
        return method.getParameterTypes().length == 0 && !Modifier.isStatic(method.getModifiers())
                && method.getDeclaringClass() != Object.class && (name.startsWith("get") || name.startsWith("is"));
    }

    /** The navigation message's numbers, by part; none named like a position. */
    private static void readNavi(double gpsKmh) {
        Object message;
        try {
            message = naviGetter.invoke(tsGeneral);
        } catch (Throwable error) {
            readNumber("navi", false, gpsKmh, () -> {
                throw error;
            });
            return;
        }
        naviReads++;
        if (message == null) return;
        if (naviType == null) naviType = message.getClass().getName();
        Map<String, Double> parts = parts(message);
        naviShape = parts.keySet().toString();
        String values = parts.values().toString();
        if (!values.equals(naviLast)) {
            if (naviLast != null) naviChanges++;
            naviLast = values;
        }
        for (Map.Entry<String, Double> part : parts.entrySet()) {
            double value = part.getValue();
            readNumber("navi." + part.getKey(), false, gpsKmh, () -> value);
        }
    }

    /** Up to 12 numbers: a number, an array's elements, or an object's public numeric fields and get/is methods. */
    private static Map<String, Double> parts(Object message) {
        Map<String, Double> parts = new LinkedHashMap<>();
        if (message instanceof Number) {
            parts.put("value", ((Number) message).doubleValue());
        } else if (message.getClass().isArray()) {
            int length = Array.getLength(message);
            for (int i = 0; i < length && parts.size() < MAX_NAVI_PARTS; i++) {
                double value = number(Array.get(message, i));
                if (!Double.isNaN(value)) parts.put(Integer.toString(i), value);
            }
        } else if (!(message instanceof CharSequence)) {
            for (Field field : message.getClass().getFields()) {
                if (parts.size() >= MAX_NAVI_PARTS) break;
                if (Modifier.isStatic(field.getModifiers()) || !isNumber(field.getType()) || positionLike(field.getName())) continue;
                try {
                    parts.put(field.getName(), number(field.get(message)));
                } catch (Throwable ignored) {
                }
            }
            for (Method method : message.getClass().getMethods()) {
                if (parts.size() >= MAX_NAVI_PARTS) break;
                String name = method.getName();
                if (!isGetter(method) || !isNumber(method.getReturnType()) || positionLike(name) || parts.containsKey(name)) continue;
                try {
                    parts.put(name, number(method.invoke(message)));
                } catch (Throwable ignored) {
                }
            }
        }
        return parts;
    }

    /** Whether a name has a word of a position (camelCase, digits and separators split words: "longitudinal" is not "long"). */
    static boolean positionLike(String name) {
        for (String word : name.split("(?<=[a-z0-9])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])|(?<=[A-Za-z])(?=[0-9])|[^A-Za-z0-9]+")) {
            if (POSITION_WORDS.contains(word.toLowerCase(Locale.ROOT))) return true;
        }
        return false;
    }

    private static boolean isNumber(Class<?> type) {
        return type == int.class || type == long.class || type == float.class || type == double.class || type == short.class
                || type == byte.class || Number.class.isAssignableFrom(type);
    }

    private static double number(Object value) {
        return value instanceof Number ? ((Number) value).doubleValue() : Double.NaN;
    }

    private static Throwable cause(Throwable error) {
        return error instanceof InvocationTargetException && error.getCause() != null ? error.getCause() : error;
    }

    /** Public methods, names and parameter types only; with parameters only, or all. */
    private static JSONArray methodNames(Class<?> type, boolean withParametersOnly) {
        TreeSet<String> names = new TreeSet<>();
        for (Method method : type.getMethods()) {
            if (method.getDeclaringClass() == Object.class || Modifier.isStatic(method.getModifiers())) continue;
            Class<?>[] parameters = method.getParameterTypes();
            if (withParametersOnly && parameters.length == 0) continue;
            StringBuilder text = new StringBuilder(method.getName()).append('(');
            for (int i = 0; i < parameters.length; i++) text.append(i > 0 ? "," : "").append(parameters[i].getSimpleName());
            names.add(text.append(')').toString());
        }
        JSONArray list = new JSONArray();
        for (String name : names) {
            if (list.length() >= MAX_NAMES) break;
            list.put(name);
        }
        return list;
    }

    // ---- Tracks ----

    private interface Reading {
        double read() throws Throwable;
    }

    private static void readNumber(String name, boolean speed, double gpsKmh, Reading reading) {
        Track track;
        synchronized (lock) {
            track = tracks.get(name);
            if (track == null) {
                if (tracks.size() >= MAX_SOURCES) {
                    if (dropped.size() < 100) dropped.add(name);
                    return;
                }
                track = new Track(speed);
                tracks.put(name, track);
            }
            if (track.failures >= GIVE_UP_FAILURES && track.reads == 0) return;
        }
        double value;
        String error = null;
        try {
            value = reading.read();
        } catch (Throwable thrown) {
            value = Double.NaN;
            error = BydEnergyReader.describe(cause(thrown));
        }
        synchronized (lock) {
            track.add(value, error, gpsKmh);
        }
    }

    private static final class Track {
        final boolean speed;
        int reads, failures, changes, movingPairs, zeroWhileMoving, standing, nonzeroWhileStanding;
        double last = Double.NaN, max = Double.NaN, ratioSum, ratioSquares;
        // Moving pairs (value x, GPS speed y), for the correlation.
        double sumX, sumY, sumXX, sumYY, sumXY;
        String error;

        Track(boolean speed) {
            this.speed = speed;
        }

        void add(double value, String failure, double gpsKmh) {
            if (failure != null || Double.isNaN(value) || Double.isInfinite(value)) {
                failures++;
                if (error == null) error = failure != null ? failure : "not a number";
                return;
            }
            if (reads > 0 && value != last) changes++;
            reads++;
            last = value;
            if (Double.isNaN(max) || value > max) max = value;
            if (gpsKmh >= MOVING_KMH) {
                movingPairs++;
                double ratio = value / gpsKmh;
                ratioSum += ratio;
                ratioSquares += ratio * ratio;
                sumX += value;
                sumY += gpsKmh;
                sumXX += value * value;
                sumYY += gpsKmh * gpsKmh;
                sumXY += value * gpsKmh;
                if (value == 0) zeroWhileMoving++;
            } else if (gpsKmh < STANDING_KMH) {
                standing++;
                if (Math.abs(value) > 1) nonzeroWhileStanding++;
            }
        }

        /** Pearson's correlation with the GPS speed over the moving pairs; NaN with fewer than 3 or no spread. */
        double correlation() {
            if (movingPairs < 3) return Double.NaN;
            double n = movingPairs;
            double cov = n * sumXY - sumX * sumY;
            double varX = n * sumXX - sumX * sumX, varY = n * sumYY - sumY * sumY;
            return varX > 0 && varY > 0 ? cov / Math.sqrt(varX * varY) : Double.NaN;
        }

        double ratioMean() {
            return movingPairs > 0 ? ratioSum / movingPairs : Double.NaN;
        }

        double ratioSpread() {
            if (movingPairs == 0) return Double.NaN;
            double mean = ratioMean();
            return Math.sqrt(Math.max(0, ratioSquares / movingPairs - mean * mean));
        }

        JSONObject json() throws JSONException {
            double r = correlation();
            // A part that does not follow the GPS speed keeps no ratio: with the logged GPS speeds a ratio could give back
            // a position.
            double mean = ratioMean(), spread = ratioSpread();
            boolean ratio = speed || r >= SPEED_LIKE_CORRELATION && movingPairs >= SPEED_LIKE_PAIRS
                    && Math.abs(mean) > 0 && spread <= SPEED_LIKE_RATIO_SPREAD * Math.abs(mean);
            JSONObject o = new JSONObject().put("reads", reads).put("failures", failures)
                    .put("error", error != null ? error : JSONObject.NULL).put("changes", changes)
                    .put("moving_pairs", movingPairs).put("correlation_with_gps", round(r, 1000))
                    .put("zero_while_moving", zeroWhileMoving).put("standing", standing)
                    .put("nonzero_while_standing", nonzeroWhileStanding);
            if (ratio) o.put("ratio_to_gps_mean", round(mean, 1000)).put("ratio_to_gps_spread", round(spread, 1000));
            if (speed) o.put("max", round(max, 10)).put("last", round(last, 10));
            return o;
        }
    }

    private static Object round(double value, int scale) {
        return Double.isNaN(value) || Double.isInfinite(value) ? JSONObject.NULL : Math.round(value * scale) / (double) scale;
    }

    /** Every minute while the GPS says the car moves: the GPS speed and each speed source's last value. */
    private static void maybeLog(double gpsKmh) {
        long now = SystemClock.elapsedRealtime();
        if (!(gpsKmh >= MOVING_KMH) || logLines >= MAX_LOG_LINES || (lastLogMs != 0 && now - lastLogMs < LOG_EVERY_MS)) return;
        lastLogMs = now;
        logLines++;
        StringBuilder text = new StringBuilder(String.format(Locale.ROOT, "gps %.1f km/h", gpsKmh));
        synchronized (lock) {
            for (Map.Entry<String, Track> entry : tracks.entrySet()) {
                Track track = entry.getValue();
                if (!track.speed) continue;
                text.append("; ").append(entry.getKey()).append(' ')
                        .append(Double.isNaN(track.last) ? "-" : String.format(Locale.ROOT, "%.1f", track.last));
            }
        }
        if (naviShape != null) text.append("; navi changes ").append(naviChanges).append(" of ").append(naviReads);
        ReportLog.i(TAG, text.toString());
    }

    /** For the problem report (main process). */
    static JSONObject report() throws JSONException {
        JSONObject sources = new JSONObject();
        int droppedSources;
        synchronized (lock) {
            for (Map.Entry<String, Track> entry : tracks.entrySet()) sources.put(entry.getKey(), entry.getValue().json());
            droppedSources = dropped.size();
        }
        Boolean listed = speedListed, displayListed = CarSpeedProbe.displayListed;
        JSONArray methods = adapterMethods, listeners = generalListeners;
        return new JSONObject()
                .put("status", status)
                .put("starts", starts)
                .put("ticks", ticks)
                .put("car_api", new JSONObject()
                        .put("state", carApi)
                        .put("car_speed_permission", permission != null ? permission : JSONObject.NULL)
                        .put("speed_listed", listed != null ? listed : JSONObject.NULL)
                        .put("speed_display_listed", displayListed != null ? displayListed : JSONObject.NULL)
                        .put("disconnects", carDisconnects))
                .put("ts", new JSONObject()
                        .put("state", tsState)
                        .put("sensor_manager", tsSensorState)
                        .put("navi_type", naviType != null ? naviType : JSONObject.NULL)
                        .put("navi_parts", naviShape != null ? naviShape : JSONObject.NULL)
                        .put("navi_reads", naviReads)
                        .put("navi_changes", naviChanges)
                        .put("adapter_methods", methods != null ? methods : JSONObject.NULL)
                        .put("general_methods_with_parameters", listeners != null ? listeners : JSONObject.NULL))
                .put("sources", sources)
                .put("dropped_sources", droppedSources);
    }
}
