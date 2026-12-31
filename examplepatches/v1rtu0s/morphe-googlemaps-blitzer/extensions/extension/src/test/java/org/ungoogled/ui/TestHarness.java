package org.ungoogled.ui;

import android.app.ActivityThread;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Toast;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Shared test harness, fake Android Application/SharedPreferences, state resetter, and assertions.
 */
final class TestHarness {
    private TestHarness() {}

    private static TestAppContext testApp;

    static TestAppContext ensureApp() {
        if (testApp == null) {
            try {
                File root = Files.createTempDirectory("blitzer-jvm-test-").toFile();
                root.deleteOnExit();
                testApp = new TestAppContext(root);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        ActivityThread.setTestApplication(testApp);
        return testApp;
    }

    static void resetAllState() {
        TestAppContext app = ensureApp();
        app.clearAllPrefsAndCache();

        SystemClock.resetTestClock();
        Looper.clearMainLooper();
        AudioTrack.resetTestStats();
        AudioManager.resetTestStats();
        Toast.resetTestStats();
        I18n.resetForTest();

        // Keep unit tests isolated from live internet endpoints unless a test binds a loopback mock.
        BlitzerApiClient.BLITZER_BASE = "http://127.0.0.1:1";
        BlitzerApiClient.OVERPASS_SERVERS = new String[]{"http://127.0.0.1:1/api/interpreter"};
        BlitzerApiClient.cached = Collections.emptyList();
        BlitzerApiClient.fetchedLat = Double.NaN;
        BlitzerApiClient.fetchedLng = Double.NaN;
        BlitzerApiClient.fetchedHalfLat = 0.0;
        BlitzerApiClient.fetchedHalfLng = 0.0;
        BlitzerApiClient.fetchedAtElapsed = 0L;
        BlitzerApiClient.fetchedAtWall = 0L;
        BlitzerApiClient.retryAtElapsed = 0L;
        BlitzerApiClient.blitzerRestUntilMs = 0L;
        BlitzerApiClient.failures = 0;
        BlitzerApiClient.lastError = null;
        BlitzerApiClient.lastOsmFetchWallMs = 0L;
        BlitzerApiClient.clearSpatialCoverageCache();

        Arrays.fill(OsmRoadMatcher.driveTrack, null);
        OsmRoadMatcher.driveTrackHead = 0;
        OsmRoadMatcher.driveTrackCount = 0;
        OsmRoadMatcher.cachedRoadTile = null;
        OsmRoadMatcher.roadTileBusy = false;
        OsmRoadMatcher.lastRoadTileAttemptElapsed = 0L;

        MobileSpeedCameras.ON = true;
        MobileSpeedCameras.MAP = true;
        MobileSpeedCameras.MAP_BUTTON = true;
        MobileSpeedCameras.NAV = true;
        MobileSpeedCameras.FILTER_REDLIGHT = false;
        MobileSpeedCameras.MOBILE_ONLY = false;
        MobileSpeedCameras.POLICE = false;
        MobileSpeedCameras.DEBUG_HUD = false;
        MobileSpeedCameras.WATCHER = false;
        MobileSpeedCameras.AA_ALERTS = false;
        MobileSpeedCameras.BATTERY_SAVER = false;
        MobileSpeedCameras.PROFILE = MobileSpeedCameras.PROFILE_BALANCED;
        MobileSpeedCameras.MIN_CONFIRMS_IDX = 0;
        MobileSpeedCameras.SOURCE_MODE = MobileSpeedCameras.SOURCE_BLITZER_MOBILE;
        MobileSpeedCameras.MOBILE_SOUND = Chime.SOUND_BLITZER_BEEP;
        MobileSpeedCameras.RENDER_MODE = MobileSpeedCameras.RENDER_NATIVE;
        MobileSpeedCameras.MARKER_SIZE = MobileSpeedCameras.MARKER_SIZE_STANDARD;
        MobileSpeedCameras.ICON_STYLE = MobileSpeedCameras.ICON_STYLE_BOLD;

        MobileSpeedCameras.applyNavigatingState(false);
        MobileSpeedCameras.resetActiveNavAlert();
        MobileSpeedCameras.approaches.clear();
        MobileSpeedCameras.audioAlerted.clear();
        MobileSpeedCameras.watcherAlerted.clear();
        MobileSpeedCameras.candidateRoutes = Collections.emptyList();
        MobileSpeedCameras.candidateRoutesFromSession = false;
        MobileSpeedCameras.candidateRoutesUpdatedElapsed = 0L;
        MobileSpeedCameras.lockedRouteIdx = -1;
        MobileSpeedCameras.lockedRouteAlongM = 0.0;
        MobileSpeedCameras.routeLostStreak = 0;
        MobileSpeedCameras.lastLocation = null;
        MobileSpeedCameras.previousFix = null;
        MobileSpeedCameras.currentHeading = Float.NaN;
        MobileSpeedCameras.currentSpeedMs = 0f;
        MobileSpeedCameras.invalidateMemoizedLists();

        Steer.navigation(false);
        Steer.navNonDrivingHint = false;
        Steer.directionsMode = -1;
        Steer.directionsModeElapsed = 0L;
        Steer.routeClosedSinceSession = false;
        Steer.navSessionStartElapsed = 0L;
        Steer.lastLiveDrivingSignalElapsed = 0L;
        Steer.lastPreNavDrivingSignalElapsed = 0L;
        Steer.session(null);
        MapsCameraBridge.resetForTest();

        SavedOnMap.clearRouteDrawn();
        SavedOnMap.resetWatchdogForTest();
        MobileCameraOverlay.resetSpotlightStateForTest();
        MobileSpeedCameras.ON = false;
        Looper.drainMainLooper();
        MobileSpeedCameras.ON = true;
    }

    static Location makeLocation(double lat, double lng, float speedMs, float bearingDeg) {
        Location l = new Location("gps");
        l.setLatitude(lat);
        l.setLongitude(lng);
        if (!Float.isNaN(speedMs)) l.setSpeed(speedMs);
        if (!Float.isNaN(bearingDeg)) l.setBearing(bearingDeg);
        l.setAccuracy(4.0f);
        l.setTime(System.currentTimeMillis());
        l.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());
        return l;
    }

    static MobileSpeedCameras.MobileCamera makeCam(
            String id, double lat, double lng, int kind, String vmax, int kmh, String street, int confirms) {
        long now = System.currentTimeMillis();
        return new MobileSpeedCameras.MobileCamera(
                id, lat, lng, kind, vmax, kmh, street, confirms,
                now - 120_000L, now - 30_000L, "", MobileSpeedCameras.ORIGIN_BLITZER, now);
    }

    static HttpServer startLoopbackServer(HttpHandler handler) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", handler);
        server.setExecutor(null);
        server.start();
        return server;
    }

    static void sendResponse(com.sun.net.httpserver.HttpExchange ex, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    static boolean waitUntilAudioCountAtLeast(int target, long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            if (AudioTrack.getTestPlayCount() >= target) return true;
            try { Thread.sleep(10L); } catch (InterruptedException ignored) {}
        }
        return AudioTrack.getTestPlayCount() >= target;
    }

    static void assertTrue(boolean cond, String msg) {
        if (!cond) throw new AssertionError("Assertion failed: " + msg);
    }

    static void assertFalse(boolean cond, String msg) {
        if (cond) throw new AssertionError("Expected false: " + msg);
    }

    static void assertNotNull(Object obj, String msg) {
        if (obj == null) throw new AssertionError("Expected non-null: " + msg);
    }

    static void assertNull(Object obj, String msg) {
        if (obj != null) throw new AssertionError("Expected null (" + msg + "), got: " + obj);
    }

    static void assertEquals(int expected, int actual, String msg) {
        if (expected != actual) {
            throw new AssertionError(msg + " — expected " + expected + ", got " + actual);
        }
    }

    static void assertEquals(long expected, long actual, String msg) {
        if (expected != actual) {
            throw new AssertionError(msg + " — expected " + expected + ", got " + actual);
        }
    }

    static void assertEquals(String expected, String actual, String msg) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(msg + " — expected '" + expected + "', got '" + actual + "'");
        }
    }

    static void assertApprox(double expected, double actual, double tol, String msg) {
        if (Double.isNaN(actual) || Math.abs(expected - actual) > tol) {
            throw new AssertionError(msg + " — expected " + expected + " (±" + tol + "), got " + actual);
        }
    }

    static void assertContains(String haystack, String needle, String msg) {
        if (haystack == null || !haystack.contains(needle)) {
            throw new AssertionError(msg + " — expected '" + haystack + "' to contain '" + needle + "'");
        }
    }

    static final class TestAppContext extends Application {
        private final File filesDir;
        private final File cacheDir;
        private final Map<String, InMemoryPrefs> prefsMap = new HashMap<>();
        private final AudioManager audioManager = new AudioManager();

        TestAppContext(File rootDir) {
            this.filesDir = new File(rootDir, "files");
            this.cacheDir = new File(rootDir, "cache");
            this.filesDir.mkdirs();
            this.cacheDir.mkdirs();
        }

        void clearAllPrefsAndCache() {
            synchronized (prefsMap) {
                prefsMap.clear();
            }
            File[] files = cacheDir.listFiles();
            if (files != null) {
                for (int i = 0; i < files.length; i++) {
                    files[i].delete();
                }
            }
        }

        @Override public Context getApplicationContext() { return this; }
        @Override public String getPackageName() { return "com.google.android.apps.maps"; }
        @Override public File getFilesDir() { return filesDir; }
        @Override public File getCacheDir() { return cacheDir; }
        @Override public File[] getExternalFilesDirs(String type) { return new File[] { filesDir }; }
        @Override public int checkSelfPermission(String permission) { return PackageManager.PERMISSION_GRANTED; }

        @Override public Object getSystemService(String name) {
            if (Context.AUDIO_SERVICE.equals(name)) return audioManager;
            return null;
        }

        @Override
        public SharedPreferences getSharedPreferences(String name, int mode) {
            synchronized (prefsMap) {
                InMemoryPrefs p = prefsMap.get(name);
                if (p == null) {
                    p = new InMemoryPrefs();
                    prefsMap.put(name, p);
                }
                return p;
            }
        }
    }

    static final class InMemoryPrefs implements SharedPreferences {
        final Map<String, Object> store = new HashMap<>();

        @Override public Map<String, ?> getAll() {
            synchronized (store) { return new HashMap<>(store); }
        }
        @Override public String getString(String key, String defValue) {
            synchronized (store) {
                Object v = store.get(key);
                return v instanceof String ? (String) v : defValue;
            }
        }
        @Override @SuppressWarnings("unchecked")
        public Set<String> getStringSet(String key, Set<String> defValues) {
            synchronized (store) {
                Object v = store.get(key);
                return v instanceof Set ? new HashSet<>((Set<String>) v) : defValues;
            }
        }
        @Override public int getInt(String key, int defValue) {
            synchronized (store) {
                Object v = store.get(key);
                return v instanceof Number ? ((Number) v).intValue() : defValue;
            }
        }
        @Override public long getLong(String key, long defValue) {
            synchronized (store) {
                Object v = store.get(key);
                return v instanceof Number ? ((Number) v).longValue() : defValue;
            }
        }
        @Override public float getFloat(String key, float defValue) {
            synchronized (store) {
                Object v = store.get(key);
                return v instanceof Number ? ((Number) v).floatValue() : defValue;
            }
        }
        @Override public boolean getBoolean(String key, boolean defValue) {
            synchronized (store) {
                Object v = store.get(key);
                return v instanceof Boolean ? ((Boolean) v).booleanValue() : defValue;
            }
        }
        @Override public boolean contains(String key) {
            synchronized (store) { return store.containsKey(key); }
        }
        @Override public Editor edit() { return new InMemoryEditor(this); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
    }

    static final class InMemoryEditor implements SharedPreferences.Editor {
        private final InMemoryPrefs target;
        private final Map<String, Object> pending = new HashMap<>();
        private final Set<String> removals = new HashSet<>();
        private boolean clearAll;

        InMemoryEditor(InMemoryPrefs target) {
            this.target = target;
        }

        @Override public SharedPreferences.Editor putString(String key, String value) {
            if (value == null) removals.add(key); else pending.put(key, value);
            return this;
        }
        @Override public SharedPreferences.Editor putStringSet(String key, Set<String> values) {
            if (values == null) removals.add(key); else pending.put(key, new HashSet<>(values));
            return this;
        }
        @Override public SharedPreferences.Editor putInt(String key, int value) {
            pending.put(key, Integer.valueOf(value));
            return this;
        }
        @Override public SharedPreferences.Editor putLong(String key, long value) {
            pending.put(key, Long.valueOf(value));
            return this;
        }
        @Override public SharedPreferences.Editor putFloat(String key, float value) {
            pending.put(key, Float.valueOf(value));
            return this;
        }
        @Override public SharedPreferences.Editor putBoolean(String key, boolean value) {
            pending.put(key, Boolean.valueOf(value));
            return this;
        }
        @Override public SharedPreferences.Editor remove(String key) {
            removals.add(key);
            pending.remove(key);
            return this;
        }
        @Override public SharedPreferences.Editor clear() {
            clearAll = true;
            pending.clear();
            removals.clear();
            return this;
        }
        @Override public boolean commit() {
            synchronized (target.store) {
                if (clearAll) target.store.clear();
                for (String k : removals) target.store.remove(k);
                target.store.putAll(pending);
            }
            return true;
        }
        @Override public void apply() {
            commit();
        }
    }
}
