package app.morphe.extension.mapsautomotive.patches;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.SystemClock;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Method;
import java.util.Arrays;

import app.morphe.extension.shared.Utils;

/**
 * Smooth arrow: the car arrow without the back-and-forth while driving.
 * <p>
 * Maps' navigation arrow renderer starts a new 1-second curve each time a location arrives, at the arrival
 * time, aimed at the fix position plus 1 s of travel at the fix speed. Locations arrive 0.3-4 s after their own
 * timestamp, so the target can lie behind the arrow already drawn and the curve bends backwards. The patch
 * passes the curve's end value through this class:
 * <ul>
 * <li>{@link #routeEnd}: on the route (along-route distance curve): the end gets speed times the fix's age
 * (now minus the fix's elapsed-realtime timestamp, clamped to 0..2.5 s), and while the speed is above 1 m/s
 * it does not go below the drawn position plus a third of the start and end velocities (the least end at which
 * the cubic curve's control points stay in order, so the arrow does not move backwards).</li>
 * <li>{@link #freeEnd}: off the route (latitude and longitude curves): the end gets the 1-second travel along the
 * bearing times the fix's age.</li>
 * </ul>
 * With the car's speed (patch "BYD motion sensors", {@link CarSpeedTrail}) fresh, both use it instead of the fix's
 * own speed times its age (option A): the end is the fix position plus the meters the car speed says were driven
 * since the fix's timestamp plus 1 s at the car's speed now, and the curve's end velocity is the car's speed now
 * ({@link #routeEndVelocity}, {@link #freeVelocity}). Braking and stopping then follow the car, not the older and
 * higher fix speed, so the arrow stops where the car stops instead of overshooting and sliding back. Bridged fix
 * ages: up to 8 s on the route (the distance follows the route), 4 s off it (straight along the bearing). The
 * speedometer reads a few percent high; a factor learned from Maps' fix speeds (start 0.96) corrects it.
 * Without a fresh car speed the fix speed times its age applies as before.
 * <p>
 * Off returns Maps' own values unchanged. On by default (patch "Smooth arrow", switch "smooth_arrow"); a switch in the
 * "Position and arrow" row ({@link PositionArrow}); the shell sets it with
 * {@code am broadcast -a app.morphe.mapsautomotive.SMOOTH_ARROW -n <pkg>/<this>$ShellReceiver --ez on true|false}
 * (without the extra it reports). The switch applies at once. A log line per minute while the arrow moves
 * gives the counts, the ages and the clamps.
 */
@SuppressWarnings("unused")
public final class SmoothArrow {
    static final String TAG = "MorpheSmoothArrow";
    public static final String ACTION = "app.morphe.mapsautomotive.SMOOTH_ARROW";
    private static final String PREFS = "morphe_smooth_arrow";
    private static final String KEY_ON = "on";
    private static final double MAX_AGE_S = 2.5;
    /** An older fix time is a bad or replayed timestamp, not a late fix: its age counts as unknown (0). */
    private static final long MAX_TRUSTED_AGE_MS = 10_000L;
    private static final double MIN_SPEED_MPS = 1.0;
    /** On the route the car speed bridges fixes up to this old (the distance follows the route's curves). */
    private static final long MAX_TRAIL_AGE_ROUTE_MS = 8_000L;
    /** Off the route it goes straight along the fix's bearing, so not as far. */
    private static final long MAX_TRAIL_AGE_FREE_MS = 4_000L;
    /** Below this (m/s) the car counts as standing. */
    private static final double STANDING_MPS = 0.3;
    /** Speedometer to true speed: starts at the measured 3-7 % over-reading, then learned from Maps' fix speeds. */
    private static final double FACTOR_START = 0.96, FACTOR_MIN = 0.85, FACTOR_MAX = 1.10, FACTOR_WEIGHT = 0.02;
    private static final double LEARN_MIN_MPS = 5.0;
    private static final long LOG_MS = 60_000L;
    private static final int MAX_SAMPLES = 512;

    private static volatile Boolean on, safeOn;

    // Guarded by SmoothArrow.class.
    private static Class<?> elapsedClass;
    private static Method toMillis;
    private static boolean toMillisFailed;
    private static final long[] ages = new long[MAX_SAMPLES];
    private static int ageCount, routeCalls, freeCalls, ageClamps, ageIgnored, ageFailures, backClamps, routeSkipped, carRoute,
            carFree;
    private static double factor = FACTOR_START;
    private static long logAt;

    /**
     * Set by routeEnd / freeEnd, taken by the velocity hook right after on the same render thread (per thread, in
     * case a second map renders on another); NaN = keep Maps' own.
     */
    private static final class Velocities {
        double route = Double.NaN, free = Double.NaN;
    }

    private static final ThreadLocal<Velocities> VELOCITIES = new ThreadLocal<Velocities>() {
        @Override
        protected Velocities initialValue() {
            return new Velocities();
        }
    };

    private SmoothArrow() {
    }

    // ---- Injection points ----

    /**
     * Injection point: the end of the along-route distance curve on the route ({@code end} is Maps' own:
     * the fix's along-route distance plus 1 s of travel). {@code unitsPerMeter} is Maps' world units per meter at
     * the fix, {@code elapsed} the fix's elapsed-realtime timestamp (a Duration), {@code drawn} the drawn
     * position projected on the route, {@code velocity} the drawn velocity, {@code speed} the fix speed (units/s).
     */
    public static double routeEnd(double unitsPerMeter, Object elapsed, double drawn, double velocity, double end,
                                  double speed) {
        try {
            Velocities velocities = VELOCITIES.get();
            velocities.route = Double.NaN;
            if (!enabled()) return end;
            double car = routeEndByCar(velocities, unitsPerMeter, elapsed, drawn, velocity, end, speed);
            if (!Double.isNaN(car)) return car;
            long ageMs = ageMs(elapsed);
            double result = end + speed * (ageMs / 1000.0);
            boolean back = false;
            if (unitsPerMeter > 0 && speed > MIN_SPEED_MPS * unitsPerMeter) {
                double least = drawn + (Math.max(velocity, 0) + speed) / 3.0;
                if (result < least) {
                    result = least;
                    back = true;
                }
            }
            if (Double.isNaN(result) || Double.isInfinite(result)) {
                count(true, ageMs, false, true, false);
                return end;
            }
            count(true, ageMs, back, false, false);
            return result;
        } catch (Throwable error) {
            return end;
        }
    }

    /**
     * Injection point: the end of the latitude or longitude curve off the route ({@code end} is Maps' own: the
     * fix position plus {@code delta}, 1 s of travel along the bearing).
     */
    public static double freeEnd(double end, double delta, Object elapsed) {
        try {
            Velocities velocities = VELOCITIES.get();
            velocities.free = Double.NaN;
            if (!enabled()) return end;
            double car = freeEndByCar(velocities, end, delta, elapsed);
            if (!Double.isNaN(car)) return car;
            long ageMs = ageMs(elapsed);
            double result = end + delta * (ageMs / 1000.0);
            if (Double.isNaN(result) || Double.isInfinite(result)) return end;
            count(false, ageMs, false, false, false);
            return result;
        } catch (Throwable error) {
            return end;
        }
    }

    /** Injection point: the route curve's end velocity (Maps': the fix speed); the car speed when routeEnd used it. */
    public static double routeEndVelocity(double maps) {
        try {
            Velocities velocities = VELOCITIES.get();
            double v = velocities.route;
            velocities.route = Double.NaN;
            return Double.isNaN(v) ? maps : v;
        } catch (Throwable error) {
            return maps;
        }
    }

    /** Injection point: an off-route curve's end velocity (Maps': 1 s of travel); scaled to the car speed. */
    public static double freeVelocity(double maps) {
        try {
            Velocities velocities = VELOCITIES.get();
            double v = velocities.free;
            velocities.free = Double.NaN;
            return Double.isNaN(v) ? maps : v;
        } catch (Throwable error) {
            return maps;
        }
    }

    // ---- Car speed (option A) ----

    /**
     * On the route: the fix's along-route distance (Maps' end minus its 1 s of travel), plus the meters the car
     * speed says were driven since the fix's timestamp, plus 1 s at the car's speed now; the end velocity becomes
     * the car's speed now. Standing: both stop where the car is. NaN when the car speed cannot be used.
     */
    private static double routeEndByCar(Velocities velocities, double unitsPerMeter, Object elapsed, double drawn,
                                        double velocity, double end, double speed) {
        if (!(unitsPerMeter > 0)) return Double.NaN;
        long now = SystemClock.elapsedRealtime();
        long fixMs = fixMs(elapsed);
        if (fixMs < 0 || now < fixMs || now - fixMs > MAX_TRAIL_AGE_ROUTE_MS) return Double.NaN;
        double driven = CarSpeedTrail.distance(fixMs, now);
        double carNow = CarSpeedTrail.speedNow(now);
        if (Double.isNaN(driven) || Double.isNaN(carNow)) return Double.NaN;
        double f = learn(speed / unitsPerMeter, CarSpeedTrail.speedAt(fixMs));
        double fixAlong = end - speed;
        double endVelocity = unitsPerMeter * f * carNow;
        double result = fixAlong + unitsPerMeter * f * (driven + carNow);
        boolean back = false;
        if (f * carNow > MIN_SPEED_MPS) {
            double least = drawn + (Math.max(velocity, 0) + endVelocity) / 3.0;
            if (result < least) {
                result = least;
                back = true;
            }
        }
        if (Double.isNaN(result) || Double.isInfinite(result) || Double.isNaN(endVelocity)) return Double.NaN;
        velocities.route = endVelocity;
        countCar(true, now - fixMs, back);
        return result;
    }

    /**
     * Off the route ({@code delta} = Maps' 1 s of travel along the bearing for this axis): the fix position plus
     * the driven meters and 1 s at the car's speed now along the bearing. Standing at the fix time and now: the fix
     * position. NaN when the car speed cannot be used.
     */
    private static double freeEndByCar(Velocities velocities, double end, double delta, Object elapsed) {
        long now = SystemClock.elapsedRealtime();
        long fixMs = fixMs(elapsed);
        if (fixMs < 0 || now < fixMs || now - fixMs > MAX_TRAIL_AGE_FREE_MS) return Double.NaN;
        double driven = CarSpeedTrail.distance(fixMs, now);
        double carNow = CarSpeedTrail.speedNow(now);
        double carAtFix = CarSpeedTrail.speedAt(fixMs);
        if (Double.isNaN(driven) || Double.isNaN(carNow) || Double.isNaN(carAtFix)) return Double.NaN;
        double f;
        synchronized (SmoothArrow.class) {
            f = factor;
        }
        double fixPosition = end - delta;
        double result;
        double endVelocity;
        if (Math.abs(f * carAtFix) >= MIN_SPEED_MPS) {
            double perMeter = delta / (f * carAtFix); // Maps' 1 s of travel was about the car's speed at the fix
            result = fixPosition + perMeter * f * (driven + carNow);
            endVelocity = perMeter * f * carNow;
        } else if (Math.abs(f * carNow) < STANDING_MPS) {
            result = fixPosition;
            endVelocity = 0;
        } else {
            return Double.NaN; // starting off: no bearing scale yet, Maps' own path with the age
        }
        if (Double.isNaN(result) || Double.isInfinite(result) || Double.isNaN(endVelocity)) return Double.NaN;
        velocities.free = endVelocity;
        countCar(false, now - fixMs, false);
        return result;
    }

    /** Learns speedometer to true speed from Maps' fix speed against the car speed at the fix; returns the factor. */
    private static synchronized double learn(double mapsMps, double carAtFixMps) {
        if (mapsMps > LEARN_MIN_MPS && carAtFixMps > LEARN_MIN_MPS) {
            double ratio = Math.max(FACTOR_MIN, Math.min(FACTOR_MAX, mapsMps / carAtFixMps));
            factor = factor + FACTOR_WEIGHT * (ratio - factor);
        }
        return factor;
    }

    private static synchronized void countCar(boolean route, long ageMs, boolean back) {
        if (route) carRoute++;
        else carFree++;
        count(route, ageMs, back, false, true);
    }

    // ---- Age ----

    /**
     * The fix's age in ms, clamped to 0..2.5 s; 0 when the timestamp is unreadable, in the future or more than
     * {@link #MAX_TRUSTED_AGE_MS} old.
     */
    private static synchronized long ageMs(Object elapsed) {
        long fixMs = fixMs(elapsed);
        if (fixMs < 0) return 0;
        long age = SystemClock.elapsedRealtime() - fixMs;
        if (age < 0) return 0;
        if (age > MAX_TRUSTED_AGE_MS) {
            ageIgnored++;
            return 0;
        }
        long max = (long) (MAX_AGE_S * 1000);
        return Math.min(age, max);
    }

    /** The Duration's milliseconds through its toMillis(), looked up once; -1 on any failure. */
    private static synchronized long fixMs(Object elapsed) {
        if (elapsed == null || toMillisFailed) return failed();
        try {
            if (toMillis == null || elapsedClass != elapsed.getClass()) {
                elapsedClass = elapsed.getClass();
                toMillis = elapsedClass.getMethod("toMillis");
            }
            Object value = toMillis.invoke(elapsed);
            if (value instanceof Long) return (Long) value;
        } catch (Throwable error) {
            toMillisFailed = true;
            ReportLog.w(TAG, "No fix timestamp (" + elapsed.getClass().getName() + "), age 0 from now on", error);
        }
        return failed();
    }

    private static long failed() {
        ageFailures++;
        return -1;
    }

    // ---- Log ----

    private static synchronized void count(boolean route, long ageMs, boolean back, boolean skipped, boolean byCar) {
        if (route) routeCalls++;
        else freeCalls++;
        if (skipped) routeSkipped++;
        if (back) backClamps++;
        // The car path's ages are not clamped (it bridges up to 8 s).
        if (!byCar && ageMs >= (long) (MAX_AGE_S * 1000)) ageClamps++;
        if (ageCount < MAX_SAMPLES) ages[ageCount++] = ageMs;
        long now = SystemClock.elapsedRealtime();
        if (logAt == 0) logAt = now;
        if (now - logAt < LOG_MS) return;
        long[] sorted = Arrays.copyOf(ages, ageCount);
        Arrays.sort(sorted);
        long median = sorted.length == 0 ? 0 : sorted[sorted.length / 2];
        long max = sorted.length == 0 ? 0 : sorted[sorted.length - 1];
        ReportLog.i(TAG, "last " + (now - logAt) / 1000 + " s: route " + routeCalls + ", off route " + freeCalls
                + ", age median " + median + " ms max " + max + " ms, age clamped (2.5 s) " + ageClamps
                + ", age over 10 s ignored " + ageIgnored
                + ", backwards clamped " + backClamps + ", no timestamp " + ageFailures + ", invalid kept " + routeSkipped
                + ", by car speed route " + carRoute + " off route " + carFree + ", speedometer factor "
                + String.format(java.util.Locale.ROOT, "%.3f", factor));
        logAt = now;
        ageCount = routeCalls = freeCalls = ageClamps = ageIgnored = ageFailures = backClamps = routeSkipped = carRoute = carFree = 0;
    }

    // ---- Switch ----

    /** The safe-mode switch (fixed for the process, read once: this runs for every curve) and the owner's choice. */
    static boolean enabled() {
        Boolean safe = safeOn;
        if (safe == null) {
            safe = SafeMode.on(SafeMode.SMOOTH_ARROW);
            safeOn = safe;
        }
        if (!safe) return false;
        Boolean value = on;
        if (value != null) return value;
        Context context = Utils.isContextSet() ? Utils.getContext() : null;
        if (context == null) return true;
        value = chosen(context);
        on = value;
        ReportLog.i(TAG, "Smooth arrow " + (value ? "on" : "off"));
        return value;
    }

    /** The owner's choice in the "Position and arrow" row, on by default. */
    static boolean chosen(Context context) {
        return prefs(context).getBoolean(KEY_ON, true);
    }

    static void setChosen(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_ON, value).apply();
        on = value;
        ReportLog.i(TAG, "Smooth arrow set " + (value ? "on" : "off"));
    }

    private static SharedPreferences prefs(Context context) {
        Context app = context.getApplicationContext();
        return (app != null ? app : context).getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** For the problem report (main process). */
    static synchronized JSONObject report(Context context) throws JSONException {
        return new JSONObject()
                .put("on", SafeMode.on(SafeMode.SMOOTH_ARROW) && chosen(context))
                .put("chosen", chosen(context))
                .put("speedometer_factor", Math.round(factor * 1000) / 1000.0)
                .put("timestamp_failed", toMillisFailed);
    }

    /** For the shell (adb), which holds android.permission.DUMP: --ez on true|false sets the choice; without it, reports. */
    public static final class ShellReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (!ACTION.equals(intent.getAction())) return;
            if (intent.hasExtra(KEY_ON)) setChosen(context, intent.getBooleanExtra(KEY_ON, true));
            on = null;
            String result = "on=" + enabled();
            ReportLog.i(TAG, "shell -> " + result);
            setResultData(result);
        }
    }
}
