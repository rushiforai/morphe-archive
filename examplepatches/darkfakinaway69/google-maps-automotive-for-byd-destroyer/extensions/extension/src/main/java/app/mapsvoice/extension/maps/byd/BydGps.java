package app.mapsvoice.extension.maps.byd;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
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

import java.util.Arrays;

/**
 * BYD GPS fixes for Google Maps Automotive (patch "BYD GPS fixes"). Based on fangkampanat's "BYD GPS interval" and
 * "BYD location flicker fix" (github.com/fangkampanat/google-maps-automotive-patches, GPL-3.0).
 * <p>
 * <b>GPS rate.</b> During guidance Maps asks for a GPS fix every 100 ms, but a BYD head unit's GPS gives one only every
 * 500 ms (DiLink 3) whatever is asked. Every GPS request of Maps goes through {@link #interval}, which asks at the rate
 * the car really delivers. On DiLink 3 that is 500 ms from the start. On other BYD head units (DiLink 4 and 5) the rate
 * is measured while Maps' own requests run (a passive listener reads the fixes Maps gets, it starts no GPS of its own),
 * and used from then on; it is measured again every 30 days. Maps' slower requests (about 1 s) keep their own rate, and
 * no request is made slower than 1 s.
 * <p>
 * <b>Location flicker.</b> BYD's GPS watchdog (com.byd.gpsinfo) turns location off and on again within about 70 ms when
 * it sees no satellites (parked under a roof: every 7 to 77 s), and Maps flashed its "Turn on location" lockout each
 * time. Maps' lockout receiver asks {@link #holdLocationOff} first: while location has been off for less than 3 s, the
 * broadcast waits; if location comes back meanwhile Maps never hears of the flip, and if it stays off Maps gets it after
 * the 3 s and shows its lockout as before.
 * <p>
 * BYD head units only (BYD in the maker, brand or model); elsewhere Maps is unchanged. Both log to the patch log
 * (tag BydGps).
 */
@SuppressWarnings("unused")
public final class BydGps {
    private static final String TAG = "BydGps";
    private static final String PREFS = "byd_gps";
    private static final String KEY_INTERVAL = "fix_interval_ms", KEY_MEASURED_AT = "measured_at";
    /** The two switches in BYD Settings (both on by default). */
    private static final String KEY_RATE = "rate_on", KEY_FLICKER = "flicker_on";
    public static final String TITLE = "BYD GPS stability";

    /** DiLink 3's fix interval, and the slowest rate this asks for. */
    private static final long DILINK3_FIX_MS = 500, SLOWEST_MS = 1000;
    /** How many gaps between fixes make a measurement, and when it is measured again. */
    private static final int SAMPLES = 40;
    private static final long REMEASURE_MS = 30L * 24 * 60 * 60 * 1000;
    /** How long location may be off before Maps hears of it. */
    private static final long GRACE_MS = 3000;

    private static final Handler main = new Handler(Looper.getMainLooper());

    // GPS rate.
    private static volatile boolean watching;
    /** The car's fix interval in use (ms), 0 = none yet (Maps' own rate). */
    private static volatile long carMs = -1;
    /** Whether this process measures (it asked at Maps' own rate). */
    private static volatile boolean measuring;
    private static final long[] gaps = new long[SAMPLES];
    private static int gapCount;
    private static long lastFixNanos;
    private static volatile int raised;

    // Location flicker (main thread: Maps registers its receiver without a handler).
    private static long offSince = -1;
    private static Runnable pending;
    private static int flips;

    private BydGps() {
    }

    // ---- GPS rate ----

    /** Injection point: start of Maps' location request wrapper. The interval to ask [provider] for, in ms. */
    public static long interval(String provider, long maps) {
        long asked = choose(provider, maps);
        try {
            if (LocationManager.GPS_PROVIDER.equals(provider) && BydCar.isByd()) GpsCounter.asks(asked);
        } catch (Throwable ignored) {
        }
        return asked;
    }

    private static long choose(String provider, long maps) {
        try {
            if (!LocationManager.GPS_PROVIDER.equals(provider) || !BydCar.isByd() || !on(KEY_RATE)) return maps;
            long car = carInterval();
            watch();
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
                SharedPreferences p = prefs();
                long stored = p == null ? 0 : p.getLong(KEY_INTERVAL, 0);
                long at = p == null ? 0 : p.getLong(KEY_MEASURED_AT, 0);
                if (stored > 0 && System.currentTimeMillis() - at < REMEASURE_MS) {
                    value = stored;
                } else {
                    measuring = true;   // Maps' own rate this time, to see what the car gives
                }
            }
            carMs = value;
            Log.i(TAG, value > 0 ? "car's GPS rate: every " + value + " ms" : "measuring the car's GPS rate");
            return value;
        }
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
            long nanos = location.getElapsedRealtimeNanos();
            long gap = (nanos - lastFixNanos) / 1_000_000L;
            lastFixNanos = nanos;
            if (gap < 50 || gap > 3000) return;   // the first fix, a pause, or a duplicate
            gaps[gapCount++] = gap;
            if (gapCount < SAMPLES) return;
            long[] sorted = Arrays.copyOf(gaps, SAMPLES);
            Arrays.sort(sorted);
            long median = Math.round(sorted[SAMPLES / 2] / 100.0) * 100;   // to 100 ms
            gapCount = 0;
            measuring = false;
            try {
                manager.removeUpdates(this);
            } catch (Throwable ignored) {
            }
            SharedPreferences p = prefs();
            if (p != null) {
                p.edit().putLong(KEY_INTERVAL, Math.max(100, median))
                        .putLong(KEY_MEASURED_AT, System.currentTimeMillis()).apply();
            }
            carMs = Math.max(100, median);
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
        if (!BydCar.isByd()) return "Not a BYD head unit: Maps is unchanged";
        return (on(KEY_RATE) ? rateText() : "GPS rate: Maps' own") + " · "
                + (on(KEY_FLICKER) ? "location flicker hidden" : "location flicker shown");
    }

    private static String rateText() {
        long car = carMs;
        if (car < 0) {
            if (BydCar.isDiLink3()) return "GPS every " + DILINK3_FIX_MS + " ms";
            SharedPreferences p = prefs();
            car = p == null ? 0 : p.getLong(KEY_INTERVAL, 0);
        }
        return car > 0 ? "GPS every " + car + " ms" : "measuring the car's GPS rate";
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
            String byd = BydCar.isByd() ? "" : " · not a BYD head unit";
            rows.add(SettingsPage.Row.toggle("Match the car's GPS rate",
                    (on(KEY_RATE) ? "Maps asks for GPS at the car's own rate (" + rateText() + ")"
                            : "Maps asks for GPS every 100 ms during guidance") + byd, on(KEY_RATE),
                    value -> { if (p != null) p.edit().putBoolean(KEY_RATE, value).apply(); GpsCounter.again(); }));
            rows.add(SettingsPage.Row.toggle("Hide brief location flips",
                    "Maps shows \"Turn on location\" only after location has been off for 3 s. Hidden this time: " + flips,
                    on(KEY_FLICKER),
                    value -> { if (p != null) p.edit().putBoolean(KEY_FLICKER, value).apply(); }));
        }
    }

    // ---- Location flicker ----

    /**
     * Injection point: start of Maps' location lockout receiver. True: Maps skips this broadcast now (location has
     * been off for less than 3 s; it gets it again when the 3 s are up, if location is still off).
     */
    public static boolean holdLocationOff(BroadcastReceiver receiver, Context context, Intent intent) {
        try {
            if (!BydCar.isByd() || !on(KEY_FLICKER)) return false;
            LocationManager lm = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            if (lm == null) return false;
            long now = SystemClock.elapsedRealtime();
            if (lm.isLocationEnabled()) {
                if (offSince >= 0) {
                    flips++;
                    Log.i(TAG, "location off for " + (now - offSince) + " ms and back: no lockout (flip " + flips + ")");
                    offSince = -1;
                }
                cancelPending();
                return false;
            }
            if (offSince < 0) offSince = now;
            long off = now - offSince;
            if (off >= GRACE_MS) {
                cancelPending();
                Log.i(TAG, "location off for " + off + " ms: Maps shows its lockout");
                return false;
            }
            cancelPending();
            Runnable again = () -> {
                pending = null;
                receiver.onReceive(context, intent);
            };
            pending = again;
            main.postDelayed(again, GRACE_MS - off + 20);   // a little past the grace, so it counts as elapsed
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "location change not held", t);
            return false;
        }
    }

    private static void cancelPending() {
        if (pending != null) {
            main.removeCallbacks(pending);
            pending = null;
        }
    }
}
