package fr.josselinonduty.snapchat.travel;

import android.content.Context;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Non-root location spoofing engine. Registers test providers (gps, network and fused where
 * available) through LocationManager. Android only permits this when Snapchat is selected as the
 * mock location app in Developer options; otherwise start() fails with a SecurityException and the
 * UI shows the one-time setup instructions.
 *
 * Once running, the same engine teleports or drives along an OSRM route.
 */
public final class LocationSpoofer {
    private static final String TAG = "SnapTweaksSpoofer";

    public static final class LatLng {
        public final double lat;
        public final double lon;

        public LatLng(double lat, double lon) {
            this.lat = lat;
            this.lon = lon;
        }
    }

    public interface Listener {
        void onSpooferChanged();
    }

    private static final Object LOCK = new Object();
    private static final List<Listener> listeners = new CopyOnWriteArrayList<>();
    private static final Handler main = new Handler(Looper.getMainLooper());

    private static Context appContext;
    private static LocationManager locationManager;
    private static final List<String> providers = new ArrayList<>();
    private static ScheduledExecutorService executor;

    private static volatile boolean enabled = false;
    private static volatile String lastError = null;

    private static double lat = 40.7128;
    private static double lon = -74.0060;
    private static float bearing = 0f;
    private static float speedMps = 8.33f; // 30 km/h default
    private static float accuracy = 5f;
    private static long lastTickNanos = 0L;

    private static List<LatLng> route = Collections.emptyList();
    private static double[] routeCum = new double[0];
    private static double routeTotal = 0.0;
    private static double routeDist = 0.0;
    private static boolean routeRunning = false;
    private static boolean routeLoop = false;

    private LocationSpoofer() {}

    public static void init(Context context) {
        appContext = context.getApplicationContext();
        locationManager = (LocationManager) appContext.getSystemService(Context.LOCATION_SERVICE);
        lat = Prefs.getFloat(Prefs.SPOOF_LAT, (float) lat);
        lon = Prefs.getFloat(Prefs.SPOOF_LON, (float) lon);
        speedMps = Math.max(0.5f, Prefs.getFloat(Prefs.SPOOF_SPEED_KMH, 30f) / 3.6f);
        accuracy = Math.max(1f, Math.min(200f, Prefs.getFloat(Prefs.TRAVEL_ACCURACY, 5f)));
    }

    public static boolean isInitialised() {
        return appContext != null;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static String getLastError() {
        return lastError;
    }

    public static double getLat() {
        synchronized (LOCK) {
            return lat;
        }
    }

    public static double getLon() {
        synchronized (LOCK) {
            return lon;
        }
    }

    public static float getBearing() {
        synchronized (LOCK) {
            return bearing;
        }
    }

    public static float getSpeedKmh() {
        synchronized (LOCK) {
            return speedMps * 3.6f;
        }
    }

    public static void setSpeedKmh(float kmh) {
        synchronized (LOCK) {
            speedMps = Math.max(0.3f, Math.min(200f, kmh)) / 3.6f;
        }
        Prefs.setFloat(Prefs.SPOOF_SPEED_KMH, Math.max(0.3f, Math.min(200f, kmh)));
    }

    public static void addListener(Listener l) {
        if (l != null && !listeners.contains(l)) listeners.add(l);
    }

    public static void removeListener(Listener l) {
        listeners.remove(l);
    }

    private static void notifyListeners() {
        main.post(() -> {
            for (Listener l : listeners) {
                try {
                    l.onSpooferChanged();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    /** Restores a previously enabled spoofer at app start, if the mock permission is still granted. */
    public static void resumeIfNeeded(final Context context) {
        if (context == null) return;
        main.postDelayed(() -> {
            try {
                if (Prefs.getBool(Prefs.TRAVEL_BOOT_RESUME, true)) resumeNow(context);
            } catch (Throwable ignored) {
            }
        }, 1500L);
    }

    /**
     * Synchronous resume used by boot / package-replaced receivers: re-registers the mock
     * providers immediately when the spoofer was left on before the reboot.
     */
    public static boolean resumeNow(Context context) {
        if (context == null) return false;
        init(context);
        if (Prefs.getBool(Prefs.TRAVEL_BOOT_RESUME, true) && Prefs.getBool(Prefs.SPOOFER_ENABLED, false)) {
            return startInternal(false);
        }
        return false;
    }

    public static boolean start() {
        return startInternal(true);
    }

    private static boolean startInternal(boolean persist) {
        if (appContext == null) return false;
        synchronized (LOCK) {
            if (enabled) return true;
            try {
                lastError = null;
                if (locationManager == null) {
                    locationManager = (LocationManager) appContext.getSystemService(Context.LOCATION_SERVICE);
                }
                if (locationManager == null) {
                    lastError = "Location service unavailable";
                    return false;
                }
                providers.clear();
                addProvider(LocationManager.GPS_PROVIDER);
                addProvider(LocationManager.NETWORK_PROVIDER);
                if (Build.VERSION.SDK_INT >= 31) {
                    addProvider("fused");
                }
                if (providers.isEmpty()) {
                    lastError = "Mock location denied. Enable Developer options → Select mock location app → Snapchat";
                    if (persist) Prefs.setBool(Prefs.SPOOFER_ENABLED, false);
                    notifyListeners();
                    return false;
                }
                enabled = true;
                lastTickNanos = 0L;
                if (persist) Prefs.setBool(Prefs.SPOOFER_ENABLED, true);
                pushLocationLocked();
                startTickerLocked();
                Log.i(TAG, "Location spoofing started with providers " + providers);
                notifyListeners();
                return true;
            } catch (SecurityException se) {
                enabled = false;
                providers.clear();
                lastError = "Mock location denied. Enable Developer options → Select mock location app → Snapchat";
                if (persist) Prefs.setBool(Prefs.SPOOFER_ENABLED, false);
                Log.w(TAG, "Mock location permission missing", se);
                notifyListeners();
                return false;
            } catch (Throwable t) {
                enabled = false;
                providers.clear();
                lastError = "Unable to start spoofer: " + t.getClass().getSimpleName();
                if (persist) Prefs.setBool(Prefs.SPOOFER_ENABLED, false);
                Log.e(TAG, "start failed", t);
                notifyListeners();
                return false;
            }
        }
    }

    private static void addProvider(String name) {
        try {
            removeProvider(name);
            int power = Build.VERSION.SDK_INT >= 30 ? 1 : 0;
            int acc = Build.VERSION.SDK_INT >= 30 ? 2 : 5;
            locationManager.addTestProvider(name, false, false, false, false, false, true, true, power, acc);
            locationManager.setTestProviderEnabled(name, true);
            providers.add(name);
        } catch (Throwable t) {
            Log.d(TAG, "Provider " + name + " rejected: " + t.getClass().getSimpleName());
            removeProvider(name);
        }
    }

    private static void removeProvider(String name) {
        try {
            locationManager.removeTestProvider(name);
        } catch (Throwable ignored) {
        }
    }

    public static void stop() {
        synchronized (LOCK) {
            enabled = false;
            routeRunning = false;
            route = Collections.emptyList();
            routeCum = new double[0];
            routeTotal = 0.0;
            routeDist = 0.0;
            routeLoop = false;
            stopTickerLocked();
            if (locationManager != null) {
                for (String p : providers) removeProvider(p);
            }
            providers.clear();
            Prefs.setBool(Prefs.SPOOFER_ENABLED, false);
            notifyListeners();
        }
    }

    private static void startTickerLocked() {
        stopTickerLocked();
        executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "SnapTweaksSpoofer");
            t.setDaemon(true);
            return t;
        });
        executor.scheduleAtFixedRate(() -> {
            try {
                tick();
            } catch (Throwable t) {
                Log.w(TAG, "tick failed", t);
            }
        }, 0L, 300L, TimeUnit.MILLISECONDS);
    }

    private static void stopTickerLocked() {
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
    }

    private static void tick() {
        boolean changed = false;
        synchronized (LOCK) {
            if (!enabled) return;
            long now = SystemClock.elapsedRealtimeNanos();
            double dt = lastTickNanos == 0L ? 0.3 : (now - lastTickNanos) / 1_000_000_000.0;
            lastTickNanos = now;
            dt = Math.max(0.05, Math.min(1.5, dt));
            if (routeRunning && route.size() >= 2) {
                routeDist += speedMps * dt;
                if (routeDist >= routeTotal) {
                    if (routeLoop && routeTotal > 0.5) {
                        routeDist = routeDist % routeTotal;
                    } else {
                        routeDist = routeTotal;
                        routeRunning = false;
                    }
                }
                applyRoutePositionLocked();
                changed = true;
            }
            pushLocationLocked();
        }
        if (changed) notifyListeners();
    }

    private static void pushLocationLocked() {
        if (!enabled || locationManager == null) return;
        for (String name : providers) {
            try {
                Location loc = new Location(name);
                loc.setLatitude(lat);
                loc.setLongitude(lon);
                loc.setAltitude(12.0);
                loc.setAccuracy(accuracy);
                loc.setTime(System.currentTimeMillis());
                loc.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());
                loc.setSpeed(speedMps);
                loc.setBearing(bearing);
                if (Build.VERSION.SDK_INT >= 26) {
                    loc.setVerticalAccuracyMeters(1.0f);
                    loc.setSpeedAccuracyMetersPerSecond(0.1f);
                    loc.setBearingAccuracyDegrees(1.0f);
                }
                locationManager.setTestProviderLocation(name, loc);
            } catch (Throwable t) {
                Log.w(TAG, "setTestProviderLocation failed for " + name, t);
            }
        }
    }

    /** Teleports the spoofed position and stops any active route motion. */
    public static void setTarget(double newLat, double newLon) {
        synchronized (LOCK) {
            lat = clampLat(newLat);
            lon = wrapLon(newLon);
            routeRunning = false;
            savePositionLocked();
            pushLocationLocked();
        }
        notifyListeners();
    }

    public static void setPersistedTarget(double newLat, double newLon) {
        synchronized (LOCK) {
            lat = clampLat(newLat);
            lon = wrapLon(newLon);
            savePositionLocked();
            pushLocationLocked();
        }
        notifyListeners();
    }

    private static void savePositionLocked() {
        Prefs.setFloat(Prefs.SPOOF_LAT, (float) lat);
        Prefs.setFloat(Prefs.SPOOF_LON, (float) lon);
    }

    public static void setAccuracy(float meters) {
        float clamped = Math.max(1f, Math.min(200f, meters));
        synchronized (LOCK) {
            accuracy = clamped;
        }
        Prefs.setFloat(Prefs.TRAVEL_ACCURACY, clamped);
    }

    public static float getAccuracy() {
        synchronized (LOCK) {
            return accuracy;
        }
    }

    // ---- Route driving ----

    public static List<LatLng> getRoute() {
        synchronized (LOCK) {
            return new ArrayList<>(route);
        }
    }

    public static boolean isRouteRunning() {
        synchronized (LOCK) {
            return routeRunning;
        }
    }

    public static boolean hasRoute() {
        synchronized (LOCK) {
            return route.size() >= 2;
        }
    }

    public static double getRouteTotalMeters() {
        synchronized (LOCK) {
            return routeTotal;
        }
    }

    public static double getRouteProgress() {
        synchronized (LOCK) {
            return routeTotal <= 0 ? 0 : Math.max(0, Math.min(1, routeDist / routeTotal));
        }
    }

    public static void setRoute(List<LatLng> points) {
        synchronized (LOCK) {
            if (points == null || points.size() < 2) {
                route = Collections.emptyList();
                routeCum = new double[0];
                routeTotal = 0;
                routeRunning = false;
                routeDist = 0;
            } else {
                route = new ArrayList<>(points);
                routeCum = new double[route.size()];
                routeCum[0] = 0;
                for (int i = 1; i < route.size(); i++) {
                    routeCum[i] = routeCum[i - 1] + haversineMeters(route.get(i - 1), route.get(i));
                }
                routeTotal = routeCum[routeCum.length - 1];
                routeDist = 0;
                routeRunning = false;
            }
        }
        notifyListeners();
    }

    public static void clearRoute() {
        setRoute(null);
    }

    public static boolean startRouteDrive(double kmh, boolean loop) {
        synchronized (LOCK) {
            if (route.size() < 2 || routeTotal < 1.0) return false;
            setSpeedLocked((float) kmh);
            routeDist = 0;
            routeLoop = loop;
            routeRunning = true;
            applyRoutePositionLocked();
            savePositionLocked();
            pushLocationLocked();
        }
        notifyListeners();
        return true;
    }

    public static void stopRouteDrive() {
        synchronized (LOCK) {
            routeRunning = false;
            savePositionLocked();
        }
        notifyListeners();
    }

    private static void setSpeedLocked(float kmh) {
        float clamped = Math.max(0.3f, Math.min(200f, kmh));
        speedMps = clamped / 3.6f;
        Prefs.setFloat(Prefs.SPOOF_SPEED_KMH, clamped);
    }

    private static void applyRoutePositionLocked() {
        if (route.size() < 2 || routeCum.length != route.size()) return;
        double d = Math.max(0, Math.min(routeTotal, routeDist));
        int idx = 0;
        // Binary search for the segment [idx, idx+1].
        int lo = 0, hi = routeCum.length - 2;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            if (routeCum[mid] <= d) {
                idx = mid;
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        idx = Math.max(0, Math.min(routeCum.length - 2, idx));
        double segStart = routeCum[idx];
        double segEnd = routeCum[idx + 1];
        double t = segEnd > segStart ? (d - segStart) / (segEnd - segStart) : 0.0;
        LatLng a = route.get(idx);
        LatLng b = route.get(idx + 1);
        lat = a.lat + (b.lat - a.lat) * t;
        lon = wrapLon(a.lon + (b.lon - a.lon) * t);
        bearing = (float) bearingDeg(a.lat, a.lon, b.lat, b.lon);
    }

    // ---- Geo helpers ----

    public static double haversineMeters(LatLng a, LatLng b) {
        return haversineMeters(a.lat, a.lon, b.lat, b.lon);
    }

    public static double haversineMeters(double lat1, double lon1, double lat2, double lon2) {
        double r = 6371008.8;
        double p1 = Math.toRadians(lat1), p2 = Math.toRadians(lat2);
        double dp = Math.toRadians(lat2 - lat1), dl = Math.toRadians(lon2 - lon1);
        double h = Math.sin(dp / 2) * Math.sin(dp / 2) + Math.cos(p1) * Math.cos(p2) * Math.sin(dl / 2) * Math.sin(dl / 2);
        return 2 * r * Math.asin(Math.min(1.0, Math.sqrt(h)));
    }

    public static double bearingDeg(double lat1, double lon1, double lat2, double lon2) {
        double p1 = Math.toRadians(lat1), p2 = Math.toRadians(lat2);
        double dl = Math.toRadians(lon2 - lon1);
        double y = Math.sin(dl) * Math.cos(p2);
        double x = Math.cos(p1) * Math.sin(p2) - Math.sin(p1) * Math.cos(p2) * Math.cos(dl);
        return normalize((float) Math.toDegrees(Math.atan2(y, x)));
    }

    private static float normalize(float deg) {
        float d = deg % 360f;
        if (d < 0) d += 360f;
        return d;
    }

    private static double clampLat(double v) {
        return Math.max(-85.05112878, Math.min(85.05112878, v));
    }

    private static double wrapLon(double v) {
        while (v > 180.0) v -= 360.0;
        while (v < -180.0) v += 360.0;
        return v;
    }

    /** Offset a coordinate by meters east/north (used for tap-to-nudge controls). */
    public static LatLng offset(double lat, double lon, double eastMeters, double northMeters) {
        double newLat = clampLat(lat + Math.toDegrees(northMeters / 6378137.0));
        double cos = Math.cos(Math.toRadians(newLat));
        double newLon = wrapLon(lon + Math.toDegrees(eastMeters / (6378137.0 * Math.max(0.01, cos))));
        return new LatLng(newLat, newLon);
    }

    /** Point shown as live: the spoofed position while active, otherwise the device's real last fix. */
    public static LatLng getLivePoint(Context context) {
        if (enabled) return new LatLng(getLat(), getLon());
        LatLng real = context == null ? null : getRealLastKnown(context);
        return real != null ? real : new LatLng(getLat(), getLon());
    }

    /** Reads the device's real last known fix (for the "Use my GPS" button). */
    public static LatLng getRealLastKnown(Context context) {
        try {
            LocationManager lm = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            if (lm == null) return null;
            Location best = null;
            String[] names = Build.VERSION.SDK_INT >= 31
                    ? new String[]{"fused", LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER}
                    : new String[]{LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER};
            for (String p : names) {
                try {
                    Location l = lm.getLastKnownLocation(p);
                    if (l != null && (best == null || l.getTime() > best.getTime())) best = l;
                } catch (Throwable ignored) {
                }
            }
            if (best != null) return new LatLng(best.getLatitude(), best.getLongitude());
        } catch (Throwable ignored) {
        }
        return null;
    }
}

