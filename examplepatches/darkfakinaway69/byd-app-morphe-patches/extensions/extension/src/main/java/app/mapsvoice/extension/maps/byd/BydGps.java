package app.mapsvoice.extension.maps.byd;

import static app.mapsvoice.words.Words.t;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import app.mapsvoice.extension.settings.SettingsPage;

import java.util.ArrayList;
import java.util.List;

/**
 * BYD GPS fixes for Google Maps Automotive (patch "BYD GPS stability").
 * <p>
 * <b>GPS rate.</b> While it guides, Maps wants ten positions a second. A BYD head unit gives two (DiLink 3), however often it
 * is asked. Maps makes its GPS requests through {@link #request}, which asks at the rate
 * the car really delivers. On DiLink 3 that is 500 ms from the start. On other BYD head units (DiLink 4 and 5) the rate
 * is found by itself during guidance ({@link GpsRate}; a passive listener reads the fixes Maps gets, it starts no GPS of
 * its own), and used from then on; it is measured again every 30 days, a slow one every week. Maps' slower requests
 * (about 1 s) keep their own rate, and no request is made slower than 1 s.
 * <p>
 * <b>Location flicker.</b> BYD's GPS watchdog (com.byd.gpsinfo) turns location off and on again within about 70 ms when
 * it sees no satellites (parked under a roof: every 7 to 77 s), and Maps flashed its "Turn on location" screen each
 * time. To decide on that screen Maps asks whether location is on; that question comes to {@link #locationOn}. Where
 * location was on and just went off, the answer stays yes for 3 s. Then Maps is made to ask once more: by then location is
 * back, or the answer is no and Maps shows its screen. Location that was off to begin with is off at once.
 * <p>
 * BYD head units only (BYD in the maker, brand or model); elsewhere Maps is unchanged. Both log to the patch log
 * (tag BydGps).
 */
@SuppressWarnings("unused")
public final class BydGps {
    private static final String TAG = "BydGps";
    private static final String PREFS = "byd_gps";
    /** (Up to 1.5.3-dev.5 "fix_interval_ms" and "measured_at": could be measured while Maps itself asked slowly.) */
    private static final String KEY_INTERVAL = "car_interval_ms", KEY_MEASURED_AT = "car_measured_at";
    /** The two switches in BYD Settings (both on by default). */
    private static final String KEY_RATE = "rate_on", KEY_FLICKER = "flicker_on";
    public static final String TITLE = "BYD GPS stability";

    /** DiLink 3's fix interval, and the slowest rate this asks for. */
    private static final long DILINK3_FIX_MS = 500, SLOWEST_MS = 1000;
    /** When it is measured again: a slow rate sooner, as it could have been Maps' own. */
    private static final long DAY_MS = 24L * 60 * 60 * 1000, REMEASURE_MS = 30 * DAY_MS, REMEASURE_SLOW_MS = 7 * DAY_MS;
    /** How long location may be off before Maps hears of it. */
    private static final long PATIENCE_MS = 3000;

    private static final Handler main = new Handler(Looper.getMainLooper());

    // GPS rate.
    private static volatile boolean watching;
    /** The car's fix interval in use (ms), 0 = none yet (Maps' own rate). */
    private static volatile long carMs = -1;
    /** Whether this process measures (it asked at Maps' own rate). */
    private static volatile boolean measuring;
    private static final GpsRate rate = new GpsRate();
    private static volatile int raised;

    /** Location as Maps' check saw it last (Maps checks on the main thread only). */
    private enum Seen { OFF, ON, JUST_WENT_OFF }

    private static Seen location = Seen.OFF;
    private static long wentOffAt;
    /** Makes Maps check again, once the 3 s are up. */
    private static Runnable secondLook;
    private static int flips;

    private BydGps() {
    }

    // ---- GPS rate ----

    /** Injection point: in place of LocationManager.requestLocationUpdates, wherever Maps calls it. */
    public static void request(LocationManager manager, String provider, long everyMs, float metres, LocationListener listener,
                               Looper looper) {
        long asked = choose(provider, everyMs);
        if (LocationManager.GPS_PROVIDER.equals(provider) && BydCar.isByd()) GpsCounter.asks(asked);
        manager.requestLocationUpdates(provider, asked, metres, listener, looper);
    }

    private static long choose(String provider, long maps) {
        try {
            if (!LocationManager.GPS_PROVIDER.equals(provider) || !BydCar.isByd() || !on(KEY_RATE)) return maps;
            long car = carInterval();
            if (measuring) {
                rate.asked(maps, SystemClock.elapsedRealtime());
                watch();
            }
            if (car <= 0 || maps >= car) return maps;
            // Slower than Maps asked, up to the car's rate, but never slower than 1 s, and never faster than Maps
            // asked (a car measured slower than 1 s must not speed up a request Maps made at, say, 1.5 s).
            long asked = Math.max(maps, Math.min(car, SLOWEST_MS));
            if (asked == maps) return maps;
            if (raised++ == 0) Log.i(TAG, "Maps asks GPS every " + maps + " ms; asking every " + asked + " ms (the car's rate)");
            return asked;
        } catch (Throwable t) {
            return maps;
        }
    }

    private static long carInterval() {
        long known = carMs;
        if (known >= 0) return known;
        synchronized (BydGps.class) {
            if (carMs >= 0) return carMs;
            long value = 0;
            if (BydCar.isDiLink3()) {
                value = DILINK3_FIX_MS;
            } else {
                value = stored();
                if (value == 0) measuring = true;   // Maps' own rate this time, to see what the car gives
            }
            carMs = value;
            Log.i(TAG, value > 0 ? "car's GPS rate: every " + value + " ms" : "measuring the car's GPS rate");
            return value;
        }
    }

    /** The rate measured before, 0: none, or too long ago. */
    private static long stored() {
        SharedPreferences p = prefs();
        long value = p == null ? 0 : p.getLong(KEY_INTERVAL, 0);
        if (value <= 0) return 0;
        long age = System.currentTimeMillis() - p.getLong(KEY_MEASURED_AT, 0);
        return age >= 0 && age < (value >= GpsRate.DOUBTFUL_MS ? REMEASURE_SLOW_MS : REMEASURE_MS) ? value : 0;
    }

    /** Reads the fixes Maps gets (passive: no GPS of its own), to measure the car's rate. */
    private static void watch() {
        if (watching || !measuring) return;
        watching = true;
        main.post(() -> {
            try {
                Context c = BydCar.context();
                LocationManager lm = c == null ? null : (LocationManager) c.getSystemService(Context.LOCATION_SERVICE);
                if (lm == null) return;
                lm.requestLocationUpdates(LocationManager.PASSIVE_PROVIDER, 0L, 0f, new Watcher(lm), Looper.getMainLooper());
            } catch (Throwable t) {
                Log.w(TAG, "can't read the GPS fixes", t);
            }
        });
    }

    private static final class Watcher implements LocationListener {
        private final LocationManager manager;

        Watcher(LocationManager manager) {
            this.manager = manager;
        }

        @Override
        public void onLocationChanged(Location location) {
            if (location == null || !LocationManager.GPS_PROVIDER.equals(location.getProvider())) return;
            long found = rate.fix(location.getElapsedRealtimeNanos() / 1_000_000L);
            if (found <= 0) return;
            measuring = false;
            try {
                manager.removeUpdates(this);
            } catch (Throwable ignored) {
            }
            SharedPreferences p = prefs();
            if (p != null) {
                p.edit().putLong(KEY_INTERVAL, found)
                        .putLong(KEY_MEASURED_AT, System.currentTimeMillis()).apply();
            }
            carMs = found;
            Log.i(TAG, "car's GPS rate measured: every " + carMs + " ms (used from Maps' next request)");
        }

        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {
        }

        @Override
        public void onProviderEnabled(String provider) {
        }

        @Override
        public void onProviderDisabled(String provider) {
        }
    }

    private static SharedPreferences prefs() {
        Context c = BydCar.context();
        return c == null ? null : c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // ---- Settings ----

    /** Turned on by the BYD GPS stability patch: its settings are in BYD Settings. */
    public static boolean patched() {
        return false;
    }

    private static boolean on(String key) {
        SharedPreferences p = prefs();
        return p == null || p.getBoolean(key, true);
    }

    public static String summary(Context context) {
        if (!BydCar.isByd()) return t("Not a BYD head unit: Maps is unchanged");
        return (on(KEY_RATE) ? rateText() : t("GPS rate: Maps' own")) + " · "
                + t(on(KEY_FLICKER) ? "location flicker hidden" : "location flicker shown");
    }

    private static String rateText() {
        long car = carMs;
        if (car < 0) {
            if (BydCar.isDiLink3()) return t("GPS every {0} ms", DILINK3_FIX_MS);
            car = stored();
        }
        return car > 0 ? t("GPS every {0} ms", car) : t("GPS rate found by itself during navigation");
    }

    public static void openPage(Activity host) {
        SettingsPage.open(host, null, "GPS", () -> {
            List<SettingsPage.Row> rows = new ArrayList<>();
            addRows(host, rows);
            return rows;
        });
    }

    /** Its two switches, on the main page's GPS group; the notes are in their summaries. */
    public static void addRows(Activity host, List<SettingsPage.Row> rows) {
        {
            SharedPreferences p = prefs();
            String byd = BydCar.isByd() ? "" : t(" · not a BYD head unit");
            rows.add(SettingsPage.Row.toggle("Match the car's GPS rate",
                    (on(KEY_RATE) ? t("Maps asks for GPS at the car's own rate ({0})", rateText())
                            : t("As Maps does it: 10 requests a second while driving a route")) + byd, on(KEY_RATE),
                    value -> { if (p != null) p.edit().putBoolean(KEY_RATE, value).apply(); GpsCounter.again(); }));
            rows.add(SettingsPage.Row.toggle("Hide brief location flips",
                    t("Maps shows \"Turn on location\" only after location has been off for 3 s. Hidden this time: {0}", flips),
                    on(KEY_FLICKER),
                    value -> { if (p != null) p.edit().putBoolean(KEY_FLICKER, value).apply(); }));
        }
    }

    // ---- Location flicker ----

    /** Injection point: Maps' check for its "Turn on location" screen ([check]) asks whether location is on. */
    public static boolean locationOn(LocationManager manager, Object check) {
        boolean on = manager.isLocationEnabled();
        if (!BydCar.isByd() || !on(KEY_FLICKER)) return on;
        long now = SystemClock.elapsedRealtime();
        if (on) {
            if (location == Seen.JUST_WENT_OFF) Log.i(TAG, "on again within " + (now - wentOffAt) + " ms, kept from Maps (" + ++flips + ")");
            location = Seen.ON;
        } else if (location == Seen.ON) {
            location = Seen.JUST_WENT_OFF;
            wentOffAt = now;
            if (secondLook != null) main.removeCallbacks(secondLook);
            secondLook = () -> lookAgain(check);
            main.postDelayed(secondLook, PATIENCE_MS + 50);   // a little later, so the 3 s are over by then
        } else if (location == Seen.JUST_WENT_OFF && now - wentOffAt >= PATIENCE_MS) {
            location = Seen.OFF;
            Log.i(TAG, "really off (" + PATIENCE_MS / 1000 + " s): Maps is told");
        }
        return location != Seen.OFF;
    }

    /** Runs Maps' check again. The patch writes it. */
    private static void lookAgain(Object check) {
        Log.w(TAG, "not patched");
    }
}
