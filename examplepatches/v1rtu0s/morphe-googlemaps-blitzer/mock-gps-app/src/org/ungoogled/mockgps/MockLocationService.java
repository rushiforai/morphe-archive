package org.ungoogled.mockgps;

import android.app.AppOpsManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationManager;
import android.location.provider.ProviderProperties;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.Process;
import android.os.SystemClock;
import android.provider.Settings;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Lightweight Foreground Service injecting 2 Hz road-locked GNSS mock fixes
 * along the active preset or user-planned custom route.
 */
public final class MockLocationService extends Service {
    public static final String ACTION_START = "org.ungoogled.mockgps.ACTION_START";
    public static final String ACTION_STOP = "org.ungoogled.mockgps.ACTION_STOP";
    public static final String ACTION_TOGGLE_PAUSE = "org.ungoogled.mockgps.ACTION_TOGGLE_PAUSE";
    public static final String ACTION_SPEED_DOWN = "org.ungoogled.mockgps.ACTION_SPEED_DOWN";
    public static final String ACTION_SPEED_UP = "org.ungoogled.mockgps.ACTION_SPEED_UP";
    public static final String ACTION_RESTART_ROUTE = "org.ungoogled.mockgps.ACTION_RESTART_ROUTE";

    private static final String PREFS = "mock_gps_simple_prefs";
    private static final String ACTIVE_ROUTE_FILE = "active_route.json";
    private static final String SAVED_ROUTES_FILE = "saved_routes.json";
    private static final int MAX_SAVED_CUSTOM_ROUTES = 15;
    private static final String CHANNEL_ID = "mock_gps_drive_v1";
    private static final int NOTIF_ID = 7401;
    private static final int TICK_MS = 500;

    private static final String K_SPEED_KMH = "speed_kmh";
    private static final String K_LOOP_AT_END = "loop_at_end";
    private static final String K_TARGET_MAPS_PKG = "target_maps_pkg";

    public interface StateListener {
        void onMockStateChanged();
    }

    public static final class Snapshot {
        public boolean running;
        public boolean paused;
        public boolean loopAtEnd = true;
        public float targetSpeedKmh = 60f;
        public float liveSpeedKmh = 0f;
        public double traveledM = 0.0;
        public double totalLengthM = 0.0;
        public double curLat = 52.499369;
        public double curLng = 13.379749;
        public float headingDeg = 315f;
        public String errorMsg = null;
        public MockRouteEngine.MockRoute route = MockRouteEngine.defaultMockRoute();
    }

    private static final Object LOCK = new Object();
    private static final CopyOnWriteArrayList<StateListener> LISTENERS = new CopyOnWriteArrayList<>();

    private static volatile boolean loaded = false;
    private static float targetSpeedKmh = 60f;
    private static boolean loopAtEnd = true;
    private static String preferredMapsPkg = null;
    private static MockRouteEngine.MockRoute activeRoute = MockRouteEngine.defaultMockRoute();

    private static volatile boolean running = false;
    private static volatile boolean paused = false;
    private static volatile double traveledM = 0.0;
    private static volatile float currentSpeedMs = 0f;
    private static volatile float liveSpeedKmh = 0f;
    private static volatile double curLat;
    private static volatile double curLng;
    private static volatile float curHeadingDeg;
    private static volatile String lastError = null;

    private static long lastTickElapsedNs = 0L;
    private static long lastTickWallMs = 0L;
    private static long lastNetPushMs = 0L;

    static {
        double[] init = activeRoute.geometry.sampleAtDistance(0.0);
        curLat = init[0];
        curLng = init[1];
        curHeadingDeg = (float) init[2];
    }

    private final Handler handler = new Handler(Looper.getMainLooper());
    private PowerManager.WakeLock wakeLock;
    private boolean gpsTestProviderRegistered = false;
    private boolean netTestProviderRegistered = false;
    private boolean fusedTestProviderRegistered = false;
    private long nextTickUptimeMs = 0L;
    private long lastNotifUpdateMs = 0L;

    private final Runnable tickTask = new Runnable() {
        @Override
        public void run() {
            if (!running) return;
            stepAndPushLocation();
            nextTickUptimeMs += TICK_MS;
            long nowUp = SystemClock.uptimeMillis();
            if (nextTickUptimeMs < nowUp) {
                nextTickUptimeMs = nowUp + TICK_MS;
            }
            handler.postAtTime(this, nextTickUptimeMs);
        }
    };

    public static void addListener(StateListener l) {
        if (l != null) LISTENERS.addIfAbsent(l);
    }

    public static void removeListener(StateListener l) {
        LISTENERS.remove(l);
    }

    private static void notifyListeners() {
        for (StateListener l : LISTENERS) {
            try {
                l.onMockStateChanged();
            } catch (Throwable ignored) {}
        }
    }

    public static void ensureLoaded(Context ctx) {
        if (loaded || ctx == null) return;
        synchronized (LOCK) {
            if (loaded) return;
            Context app = ctx.getApplicationContext();
            SharedPreferences sp = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            targetSpeedKmh = sp.getFloat(K_SPEED_KMH, 60f);
            loopAtEnd = sp.getBoolean(K_LOOP_AT_END, true);
            preferredMapsPkg = sp.getString(K_TARGET_MAPS_PKG, null);

            MockRouteEngine.MockRoute restored = readActiveRouteFile(app);
            if (restored != null) {
                activeRoute = restored;
                if (!running) {
                    double[] init = activeRoute.geometry.sampleAtDistance(0.0);
                    curLat = init[0];
                    curLng = init[1];
                    curHeadingDeg = (float) init[2];
                }
            }
            loaded = true;
        }
    }

    private static void savePrefs(Context ctx) {
        if (ctx == null) return;
        SharedPreferences.Editor ed = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit();
        synchronized (LOCK) {
            ed.putFloat(K_SPEED_KMH, targetSpeedKmh);
            ed.putBoolean(K_LOOP_AT_END, loopAtEnd);
            if (preferredMapsPkg != null && !preferredMapsPkg.isEmpty()) {
                ed.putString(K_TARGET_MAPS_PKG, preferredMapsPkg);
            } else {
                ed.remove(K_TARGET_MAPS_PKG);
            }
        }
        ed.apply();
    }

    public static String getPreferredMapsPackage(Context ctx) {
        ensureLoaded(ctx);
        synchronized (LOCK) {
            return preferredMapsPkg;
        }
    }

    public static void setPreferredMapsPackage(Context ctx, String pkg) {
        ensureLoaded(ctx);
        synchronized (LOCK) {
            preferredMapsPkg = pkg;
        }
        savePrefs(ctx);
    }

    public static MockRouteEngine.MockRoute activeRoute(Context ctx) {
        ensureLoaded(ctx);
        synchronized (LOCK) {
            return activeRoute;
        }
    }

    public static void setActiveRoute(Context ctx, MockRouteEngine.MockRoute route, boolean saveToLibrary) {
        if (route == null) return;
        ensureLoaded(ctx);
        boolean wasRunning;
        synchronized (LOCK) {
            activeRoute = route;
            traveledM = 0.0;
            currentSpeedMs = 0f;
            liveSpeedKmh = 0f;
            lastTickElapsedNs = 0L;
            double[] s = route.geometry.sampleAtDistance(0.0);
            curLat = s[0];
            curLng = s[1];
            curHeadingDeg = (float) s[2];
            wasRunning = running;
        }
        if (ctx != null) {
            Context app = ctx.getApplicationContext();
            writeActiveRouteFile(app, route);
            if (saveToLibrary && route.custom) {
                upsertSavedCustomRoute(app, route);
            }
            if (wasRunning) {
                sendServiceAction(app, ACTION_RESTART_ROUTE);
            }
        }
        notifyListeners();
    }

    public static List<MockRouteEngine.MockRoute> loadSavedCustomRoutes(Context ctx) {
        List<MockRouteEngine.MockRoute> out = new ArrayList<>();
        if (ctx == null) return out;
        String raw = readTextFile(new File(ctx.getApplicationContext().getFilesDir(), SAVED_ROUTES_FILE));
        if (raw == null || raw.trim().isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                MockRouteEngine.MockRoute r = MockRouteEngine.MockRoute.fromJson(arr.optJSONObject(i));
                if (r != null) out.add(r);
            }
        } catch (Throwable ignored) {}
        return out;
    }

    public static void deleteSavedCustomRoute(Context ctx, String routeId) {
        if (ctx == null || routeId == null) return;
        Context app = ctx.getApplicationContext();
        List<MockRouteEngine.MockRoute> current = loadSavedCustomRoutes(app);
        List<MockRouteEngine.MockRoute> kept = new ArrayList<>();
        for (MockRouteEngine.MockRoute r : current) {
            if (!routeId.equals(r.id)) kept.add(r);
        }
        writeSavedCustomRoutesFile(app, kept);
    }

    private static void upsertSavedCustomRoute(Context app, MockRouteEngine.MockRoute route) {
        List<MockRouteEngine.MockRoute> existing = loadSavedCustomRoutes(app);
        List<MockRouteEngine.MockRoute> next = new ArrayList<>();
        next.add(route);
        for (MockRouteEngine.MockRoute r : existing) {
            if (!route.id.equals(r.id) && !route.title.equals(r.title)) {
                next.add(r);
            }
            if (next.size() >= MAX_SAVED_CUSTOM_ROUTES) break;
        }
        writeSavedCustomRoutesFile(app, next);
    }

    private static void writeSavedCustomRoutesFile(Context app, List<MockRouteEngine.MockRoute> routes) {
        try {
            JSONArray arr = new JSONArray();
            for (MockRouteEngine.MockRoute r : routes) {
                arr.put(r.toJson());
            }
            writeTextFile(new File(app.getFilesDir(), SAVED_ROUTES_FILE), arr.toString());
        } catch (Throwable ignored) {}
    }

    private static MockRouteEngine.MockRoute readActiveRouteFile(Context app) {
        String raw = readTextFile(new File(app.getFilesDir(), ACTIVE_ROUTE_FILE));
        if (raw == null || raw.trim().isEmpty()) return null;
        try {
            JSONObject obj = new JSONObject(raw);
            String id = obj.optString("id", "");
            if (!obj.optBoolean("custom", true)) {
                MockRouteEngine.MockRoute preset = MockRouteEngine.findPreset(id);
                if (preset != null) return preset;
            }
            return MockRouteEngine.MockRoute.fromJson(obj);
        } catch (Throwable t) {
            return null;
        }
    }

    private static void writeActiveRouteFile(Context app, MockRouteEngine.MockRoute route) {
        try {
            writeTextFile(new File(app.getFilesDir(), ACTIVE_ROUTE_FILE), route.toJson().toString());
        } catch (Throwable ignored) {}
    }

    private static String readTextFile(File f) {
        if (!f.exists() || f.length() <= 0) return null;
        try (FileInputStream fis = new FileInputStream(f);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = fis.read(buf)) > 0) {
                bos.write(buf, 0, n);
            }
            return new String(bos.toByteArray(), StandardCharsets.UTF_8);
        } catch (Throwable t) {
            return null;
        }
    }

    private static void writeTextFile(File f, String content) {
        try (FileOutputStream fos = new FileOutputStream(f)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
        } catch (Throwable ignored) {}
    }

    public static Snapshot snapshot(Context ctx) {
        ensureLoaded(ctx);
        Snapshot s = new Snapshot();
        synchronized (LOCK) {
            s.running = running;
            s.paused = paused;
            s.loopAtEnd = loopAtEnd;
            s.targetSpeedKmh = targetSpeedKmh;
            s.liveSpeedKmh = running ? liveSpeedKmh : 0f;
            s.traveledM = traveledM;
            s.totalLengthM = activeRoute.geometry.totalLengthM;
            s.curLat = curLat;
            s.curLng = curLng;
            s.headingDeg = curHeadingDeg;
            s.errorMsg = lastError;
            s.route = activeRoute;
        }
        return s;
    }

    public static void setTargetSpeedKmh(Context ctx, float kmh) {
        ensureLoaded(ctx);
        synchronized (LOCK) {
            targetSpeedKmh = Math.max(0f, Math.min(160f, kmh));
        }
        savePrefs(ctx);
        notifyListeners();
    }

    public static void setLoopAtEnd(Context ctx, boolean loop) {
        ensureLoaded(ctx);
        synchronized (LOCK) {
            loopAtEnd = loop;
        }
        savePrefs(ctx);
        notifyListeners();
    }

    public static boolean isMockLocationAllowed(Context ctx) {
        try {
            AppOpsManager ops = (AppOpsManager) ctx.getSystemService(Context.APP_OPS_SERVICE);
            if (ops == null) return false;
            int modeVal = ops.checkOpNoThrow(AppOpsManager.OPSTR_MOCK_LOCATION, Process.myUid(), ctx.getPackageName());
            return modeVal == AppOpsManager.MODE_ALLOWED;
        } catch (Throwable t) {
            return false;
        }
    }

    public static void openDeveloperOptions(Context ctx) {
        try {
            Intent dev = new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS);
            dev.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(dev);
        } catch (Throwable t) {
            try {
                Intent appSettings = new Intent(Settings.ACTION_SETTINGS);
                appSettings.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(appSettings);
            } catch (Throwable ignored) {}
        }
    }

    public static void sendServiceAction(Context ctx, String action) {
        ensureLoaded(ctx);
        if (ACTION_STOP.equals(action) && !running) return;
        Intent intent = new Intent(ctx, MockLocationService.class);
        intent.setAction(action);
        if (Build.VERSION.SDK_INT >= 26 && ACTION_START.equals(action)) {
            ctx.startForegroundService(intent);
        } else {
            ctx.startService(intent);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        ensureLoaded(this);
        String action = intent != null ? intent.getAction() : ACTION_START;
        if (ACTION_STOP.equals(action)) {
            stopSpoofingAndSelf();
            return START_NOT_STICKY;
        }
        if (ACTION_TOGGLE_PAUSE.equals(action)) {
            if (!running) { stopSelf(); return START_NOT_STICKY; }
            synchronized (LOCK) {
                paused = !paused;
                lastTickElapsedNs = 0L;
                if (paused) {
                    currentSpeedMs = 0f;
                    liveSpeedKmh = 0f;
                }
            }
            updateNotification(true);
            notifyListeners();
            return START_STICKY;
        }
        if (ACTION_SPEED_DOWN.equals(action)) {
            if (!running) { stopSelf(); return START_NOT_STICKY; }
            synchronized (LOCK) {
                targetSpeedKmh = Math.max(0f, targetSpeedKmh - 10f);
            }
            savePrefs(this);
            updateNotification(true);
            notifyListeners();
            return START_STICKY;
        }
        if (ACTION_SPEED_UP.equals(action)) {
            if (!running) { stopSelf(); return START_NOT_STICKY; }
            synchronized (LOCK) {
                targetSpeedKmh = Math.min(160f, targetSpeedKmh + 10f);
            }
            savePrefs(this);
            updateNotification(true);
            notifyListeners();
            return START_STICKY;
        }
        if (ACTION_RESTART_ROUTE.equals(action)) {
            if (!running) {
                synchronized (LOCK) {
                    traveledM = 0.0;
                    currentSpeedMs = 0f;
                    liveSpeedKmh = 0f;
                    double[] s = activeRoute.geometry.sampleAtDistance(0.0);
                    curLat = s[0];
                    curLng = s[1];
                    curHeadingDeg = (float) s[2];
                }
                notifyListeners();
                stopSelf();
                return START_NOT_STICKY;
            }
            synchronized (LOCK) {
                traveledM = 0.0;
                paused = false;
                currentSpeedMs = 0f;
                lastTickElapsedNs = 0L;
            }
            stepAndPushLocation();
            updateNotification(true);
            notifyListeners();
            return START_STICKY;
        }

        // ACTION_START
        if (!ensureForegroundSafe()) {
            running = false;
            notifyListeners();
            stopSelf();
            return START_NOT_STICKY;
        }
        if (!setupTestProviders()) {
            running = false;
            notifyListeners();
            stopForegroundCompat();
            stopSelf();
            return START_NOT_STICKY;
        }

        synchronized (LOCK) {
            running = true;
            paused = false;
            lastError = null;
            if (traveledM >= activeRoute.geometry.totalLengthM - 1.0) {
                traveledM = 0.0;
            }
            currentSpeedMs = 0f;
            lastTickElapsedNs = 0L;
            lastTickWallMs = 0L;
            lastNetPushMs = 0L;
        }
        acquireWakeLock();
        handler.removeCallbacks(tickTask);
        stepAndPushLocation();
        nextTickUptimeMs = SystemClock.uptimeMillis() + TICK_MS;
        handler.postAtTime(tickTask, nextTickUptimeMs);
        updateNotification(true);
        notifyListeners();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        running = false;
        handler.removeCallbacks(tickTask);
        teardownTestProviders();
        releaseWakeLock();
        notifyListeners();
        super.onDestroy();
    }

    private void stopSpoofingAndSelf() {
        running = false;
        paused = false;
        currentSpeedMs = 0f;
        liveSpeedKmh = 0f;
        lastTickElapsedNs = 0L;
        handler.removeCallbacks(tickTask);
        teardownTestProviders();
        releaseWakeLock();
        stopForegroundCompat();
        notifyListeners();
        stopSelf();
    }

    private boolean ensureForegroundSafe() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (nm != null) {
                NotificationChannel ch = new NotificationChannel(
                        CHANNEL_ID, getString(R.string.notif_channel_name), NotificationManager.IMPORTANCE_LOW);
                ch.setDescription(getString(R.string.notif_channel_desc));
                ch.setShowBadge(false);
                nm.createNotificationChannel(ch);
            }
        }
        Notification notif = buildNotification();
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);
            } else {
                startForeground(NOTIF_ID, notif);
            }
            return true;
        } catch (Throwable t) {
            synchronized (LOCK) {
                lastError = "Grant Location & Notification permissions to run Mock GPS";
            }
            return false;
        }
    }

    private void stopForegroundCompat() {
        try {
            if (Build.VERSION.SDK_INT >= 24) {
                stopForeground(STOP_FOREGROUND_REMOVE);
            } else {
                stopForeground(true);
            }
        } catch (Throwable ignored) {}
    }

    private boolean setupTestProviders() {
        LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
        if (lm == null) {
            synchronized (LOCK) {
                lastError = "LocationManager unavailable on device";
            }
            return false;
        }
        try {
            try { lm.removeTestProvider(LocationManager.GPS_PROVIDER); } catch (Throwable ignored) {}
            if (Build.VERSION.SDK_INT >= 31) {
                ProviderProperties props = new ProviderProperties.Builder()
                        .setHasSatelliteRequirement(true)
                        .setHasAltitudeSupport(true)
                        .setHasSpeedSupport(true)
                        .setHasBearingSupport(true)
                        .setPowerUsage(ProviderProperties.POWER_USAGE_MEDIUM)
                        .setAccuracy(ProviderProperties.ACCURACY_FINE)
                        .build();
                lm.addTestProvider(LocationManager.GPS_PROVIDER, props);
            } else {
                lm.addTestProvider(
                        LocationManager.GPS_PROVIDER,
                        false, true, false, false,
                        true, true, true,
                        Criteria.POWER_MEDIUM, Criteria.ACCURACY_FINE);
            }
            lm.setTestProviderEnabled(LocationManager.GPS_PROVIDER, true);
            gpsTestProviderRegistered = true;
        } catch (SecurityException se) {
            synchronized (LOCK) {
                lastError = "Select 'RouteMock GPS' in Developer options \u2192 Select mock location app";
            }
            return false;
        } catch (Throwable t) {
            synchronized (LOCK) {
                lastError = "Could not attach mock GPS provider: " + t.getMessage();
            }
            return false;
        }

        try {
            try { lm.removeTestProvider(LocationManager.NETWORK_PROVIDER); } catch (Throwable ignored) {}
            if (Build.VERSION.SDK_INT >= 31) {
                ProviderProperties nProps = new ProviderProperties.Builder()
                        .setHasNetworkRequirement(true)
                        .setHasAltitudeSupport(false)
                        .setHasSpeedSupport(false)
                        .setHasBearingSupport(false)
                        .setPowerUsage(ProviderProperties.POWER_USAGE_LOW)
                        .setAccuracy(ProviderProperties.ACCURACY_COARSE)
                        .build();
                lm.addTestProvider(LocationManager.NETWORK_PROVIDER, nProps);
            } else {
                lm.addTestProvider(
                        LocationManager.NETWORK_PROVIDER,
                        true, false, true, false,
                        false, false, false,
                        Criteria.POWER_LOW, Criteria.ACCURACY_COARSE);
            }
            lm.setTestProviderEnabled(LocationManager.NETWORK_PROVIDER, true);
            netTestProviderRegistered = true;
        } catch (Throwable ignored) {
            netTestProviderRegistered = false;
        }

        if (Build.VERSION.SDK_INT >= 31) {
            try {
                try { lm.removeTestProvider(LocationManager.FUSED_PROVIDER); } catch (Throwable ignored) {}
                ProviderProperties fProps = new ProviderProperties.Builder()
                        .setHasAltitudeSupport(true)
                        .setHasSpeedSupport(true)
                        .setHasBearingSupport(true)
                        .setPowerUsage(ProviderProperties.POWER_USAGE_MEDIUM)
                        .setAccuracy(ProviderProperties.ACCURACY_FINE)
                        .build();
                lm.addTestProvider(LocationManager.FUSED_PROVIDER, fProps);
                lm.setTestProviderEnabled(LocationManager.FUSED_PROVIDER, true);
                fusedTestProviderRegistered = true;
            } catch (Throwable ignored) {
                fusedTestProviderRegistered = false;
            }
        }
        return true;
    }

    private void teardownTestProviders() {
        LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
        if (lm == null) return;
        if (gpsTestProviderRegistered) {
            try { lm.setTestProviderEnabled(LocationManager.GPS_PROVIDER, false); } catch (Throwable ignored) {}
            try { lm.removeTestProvider(LocationManager.GPS_PROVIDER); } catch (Throwable ignored) {}
            gpsTestProviderRegistered = false;
        }
        if (netTestProviderRegistered) {
            try { lm.setTestProviderEnabled(LocationManager.NETWORK_PROVIDER, false); } catch (Throwable ignored) {}
            try { lm.removeTestProvider(LocationManager.NETWORK_PROVIDER); } catch (Throwable ignored) {}
            netTestProviderRegistered = false;
        }
        if (fusedTestProviderRegistered && Build.VERSION.SDK_INT >= 31) {
            try { lm.setTestProviderEnabled(LocationManager.FUSED_PROVIDER, false); } catch (Throwable ignored) {}
            try { lm.removeTestProvider(LocationManager.FUSED_PROVIDER); } catch (Throwable ignored) {}
            fusedTestProviderRegistered = false;
        }
    }

    private void stepAndPushLocation() {
        final long nowNs = SystemClock.elapsedRealtimeNanos();
        final long sysWallMs = System.currentTimeMillis();

        synchronized (LOCK) {
            MockRouteEngine.RouteGeometry g = activeRoute.geometry;
            long rawDtNs = lastTickElapsedNs > 0L ? Math.max(0L, nowNs - lastTickElapsedNs) : 0L;
            long exactDtNs = Math.min(3_000_000_000L, rawDtNs);
            double exactDtSec = exactDtNs / 1_000_000_000.0;
            if (lastTickElapsedNs == 0L || lastTickWallMs == 0L || rawDtNs > 3_000_000_000L) {
                lastTickWallMs = sysWallMs;
            } else {
                lastTickWallMs += Math.round(rawDtNs / 1_000_000.0);
            }
            lastTickElapsedNs = nowNs;
            final long fixWallMs = lastTickWallMs;

            float speedMs;
            if (paused) {
                speedMs = 0f;
                currentSpeedMs = 0f;
            } else {
                float desiredMs = Math.max(0f, targetSpeedKmh / 3.6f);
                if (!loopAtEnd) {
                    double remM = Math.max(0.0, g.totalLengthM - traveledM);
                    double stopCap = Math.sqrt(2.0 * MockRouteEngine.BRAKE_DECEL_MS2 * remM);
                    desiredMs = (float) Math.min(desiredMs, stopCap);
                }
                float prevSpeed = currentSpeedMs;
                float nextSpeed = MockRouteEngine.stepVelocityMs(prevSpeed, desiredMs, exactDtSec);
                double avgSpeed = 0.5 * (prevSpeed + nextSpeed);
                if (exactDtSec > 0.0 && avgSpeed > 0.05) {
                    traveledM += avgSpeed * exactDtSec;
                    if (traveledM >= g.totalLengthM) {
                        if (loopAtEnd) {
                            traveledM = traveledM % g.totalLengthM;
                        } else {
                            traveledM = g.totalLengthM;
                            paused = true;
                            nextSpeed = 0f;
                        }
                    }
                }
                currentSpeedMs = nextSpeed;
                speedMs = nextSpeed;
            }

            double[] sample = g.sampleAtDistance(traveledM);
            curLat = sample[0];
            curLng = sample[1];
            curHeadingDeg = (float) sample[2];
            liveSpeedKmh = speedMs * 3.6f;

            pushSynchronizedLocations(curLat, curLng, speedMs, curHeadingDeg, fixWallMs, nowNs);
        }

        long now = SystemClock.elapsedRealtime();
        if (running && now - lastNotifUpdateMs >= 1000L) {
            updateNotification(false);
        }
        notifyListeners();
    }

    private void pushSynchronizedLocations(double lat, double lng, float speedMs, float bearingDeg,
                                           long wallMs, long elapsedNs) {
        LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
        if (lm == null) return;

        float cleanBearing = ((bearingDeg % 360f) + 360f) % 360f;
        float cleanSpeed = Math.max(0f, speedMs);
        Bundle extras = new Bundle(1);
        extras.putInt("satellites", 12);

        long elapsedMsNow = elapsedNs / 1_000_000L;
        if (netTestProviderRegistered && (lastNetPushMs == 0L || elapsedMsNow - lastNetPushMs >= 5000L)) {
            lastNetPushMs = elapsedMsNow;
            try {
                Location netLoc = new Location(LocationManager.NETWORK_PROVIDER);
                netLoc.setLatitude(lat);
                netLoc.setLongitude(lng);
                netLoc.setAccuracy(25.0f);
                netLoc.setTime(wallMs);
                netLoc.setElapsedRealtimeNanos(elapsedNs);
                lm.setTestProviderLocation(LocationManager.NETWORK_PROVIDER, netLoc);
            } catch (Throwable ignored) {}
        }

        Location gpsLoc = new Location(LocationManager.GPS_PROVIDER);
        gpsLoc.setLatitude(lat);
        gpsLoc.setLongitude(lng);
        gpsLoc.setAccuracy(4.5f);
        gpsLoc.setAltitude(45.0);
        gpsLoc.setSpeed(cleanSpeed);
        gpsLoc.setBearing(cleanBearing);
        gpsLoc.setTime(wallMs);
        gpsLoc.setElapsedRealtimeNanos(elapsedNs);
        gpsLoc.setExtras(extras);
        if (Build.VERSION.SDK_INT >= 26) {
            gpsLoc.setVerticalAccuracyMeters(4.0f);
            gpsLoc.setSpeedAccuracyMetersPerSecond(0.25f);
            gpsLoc.setBearingAccuracyDegrees(2.5f);
        }

        try {
            lm.setTestProviderLocation(LocationManager.GPS_PROVIDER, gpsLoc);
        } catch (SecurityException se) {
            lastError = "Mock permission revoked in Developer options";
            stopSpoofingAndSelf();
            return;
        } catch (Throwable ignored) {}

        if (fusedTestProviderRegistered && Build.VERSION.SDK_INT >= 31) {
            try {
                Location fusedLoc = new Location(gpsLoc);
                fusedLoc.setProvider(LocationManager.FUSED_PROVIDER);
                lm.setTestProviderLocation(LocationManager.FUSED_PROVIDER, fusedLoc);
            } catch (Throwable ignored) {}
        }
    }

    private void updateNotification(boolean force) {
        long now = SystemClock.elapsedRealtime();
        if (!force && now - lastNotifUpdateMs < 950L) return;
        lastNotifUpdateMs = now;
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm != null) {
            try {
                nm.notify(NOTIF_ID, buildNotification());
            } catch (Throwable ignored) {}
        }
    }

    private Notification buildNotification() {
        Intent openUi = new Intent(this, MainActivity.class);
        openUi.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
        PendingIntent contentPi = PendingIntent.getActivity(this, 10, openUi, piFlags);

        String title;
        String text;
        synchronized (LOCK) {
            MockRouteEngine.MockRoute r = activeRoute;
            title = paused
                    ? "RouteMock GPS \u00B7 Paused"
                    : String.format(Locale.ROOT, "RouteMock GPS \u00B7 %.0f km/h", liveSpeedKmh);
            int mDone = (int) Math.round(traveledM);
            int mTotal = (int) Math.round(r.geometry.totalLengthM);
            text = String.format(Locale.ROOT, "%s \u00B7 %d / %d m", r.shortLabel(), mDone, mTotal);
        }

        PendingIntent pausePi = PendingIntent.getService(
                this, 11, new Intent(this, MockLocationService.class).setAction(ACTION_TOGGLE_PAUSE), piFlags);
        PendingIntent slowerPi = PendingIntent.getService(
                this, 12, new Intent(this, MockLocationService.class).setAction(ACTION_SPEED_DOWN), piFlags);
        PendingIntent fasterPi = PendingIntent.getService(
                this, 13, new Intent(this, MockLocationService.class).setAction(ACTION_SPEED_UP), piFlags);
        PendingIntent stopPi = PendingIntent.getService(
                this, 14, new Intent(this, MockLocationService.class).setAction(ACTION_STOP), piFlags);

        Notification.Builder nb = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);
        nb.setSmallIcon(R.drawable.ic_notif)
                .setContentTitle(title)
                .setContentText(text)
                .setContentIntent(contentPi)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .addAction(new Notification.Action.Builder(R.drawable.ic_notif, paused ? "Resume" : "Pause", pausePi).build())
                .addAction(new Notification.Action.Builder(R.drawable.ic_notif, "-10", slowerPi).build())
                .addAction(new Notification.Action.Builder(R.drawable.ic_notif, "+10", fasterPi).build())
                .addAction(new Notification.Action.Builder(R.drawable.ic_notif, "Stop", stopPi).build());
        return nb.build();
    }

    private void acquireWakeLock() {
        try {
            if (wakeLock == null) {
                PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
                if (pm != null) {
                    wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "RouteMockGPS::DriveLock");
                    wakeLock.setReferenceCounted(false);
                }
            }
            if (wakeLock != null && !wakeLock.isHeld()) {
                wakeLock.acquire(4 * 60 * 60 * 1000L);
            }
        } catch (Throwable ignored) {}
    }

    private void releaseWakeLock() {
        try {
            if (wakeLock != null && wakeLock.isHeld()) {
                wakeLock.release();
            }
        } catch (Throwable ignored) {}
    }
}
