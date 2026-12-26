package org.ungoogled.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.function.Consumer;

/**
 * In-process GPS mock spoofer for Google Maps + Blitzer / OSM / Waze testing.
 *
 * Replaces Android's LocationManager location delivery via bytecode hooks so Google Maps'
 * own blue dot, Turn-by-Turn Navigation, Speedometer, Watcher Mode, and Blitzer engine run
 * identically to real driving — with no Developer Options mock-location setup required.
 *
 * Uses named static classes exclusively (zero lambdas, zero anonymous inner classes) for D8 safety.
 */
public final class GpsSpoofer {
    private GpsSpoofer() {}

    // Route modes
    public static final int ROUTE_ACTIVE_MAPS = 0;
    public static final int ROUTE_CUSTOM_P2P = 1;
    public static final int ROUTE_LOOP_CIRCUIT = 2;
    public static final int ROUTE_FREE_HEADING = 3;
    public static final int ROUTE_STATIC = 4;

    // End-of-route behaviors
    public static final int END_LOOP = 0;
    public static final int END_PING_PONG = 1;
    public static final int END_STOP = 2;

    private static final String PREFS = "ua";
    private static final String KEY_ENABLED = "gps_spoof_enabled";
    private static final String KEY_ROUTE_MODE = "gps_spoof_route_mode";
    private static final String KEY_PRESET_IDX = "gps_spoof_preset_idx";
    private static final String KEY_START_LAT = "gps_spoof_start_lat";
    private static final String KEY_START_LNG = "gps_spoof_start_lng";
    private static final String KEY_DEST_LAT = "gps_spoof_dest_lat";
    private static final String KEY_DEST_LNG = "gps_spoof_dest_lng";
    private static final String KEY_SPEED_KMH = "gps_spoof_speed_kmh";
    private static final String KEY_TICK_MS = "gps_spoof_tick_ms";
    private static final String KEY_END_BEHAVIOR = "gps_spoof_end_behavior";
    private static final String KEY_SPEED_JITTER = "gps_spoof_speed_jitter";
    private static final String KEY_CORNER_SLOWDOWN = "gps_spoof_corner_slowdown";
    private static final String KEY_LOOP_RADIUS_M = "gps_spoof_loop_radius_m";

    private static final double DEFAULT_START_LAT = 52.52192; // Berlin Alexanderplatz
    private static final double DEFAULT_START_LNG = 13.41321;
    private static final double DEFAULT_DEST_LAT = 52.51454;  // Berlin Siegessaeule
    private static final double DEFAULT_DEST_LNG = 13.35011;

    static final class Preset {
        final String en;
        final String de;
        final double startLat, startLng, destLat, destLng;
        final int suggestedMode;
        final float suggestedSpeedKmh;

        Preset(String en, String de, double sLat, double sLng, double dLat, double dLng, int mode, float speed) {
            this.en = en;
            this.de = de;
            this.startLat = sLat;
            this.startLng = sLng;
            this.destLat = dLat;
            this.destLng = dLng;
            this.suggestedMode = mode;
            this.suggestedSpeedKmh = speed;
        }
    }

    static final Preset[] PRESETS = new Preset[]{
            new Preset("Berlin: Alexanderplatz -> Victory Column",
                    "Berlin: Alexanderplatz -> Siegess\u00E4ule",
                    52.52192, 13.41321, 52.51454, 13.35011, ROUTE_CUSTOM_P2P, 55f),
            new Preset("Berlin A100: Funkturm -> Tempelhof",
                    "Berlin A100: Funkturm -> Tempelhof",
                    52.50260, 13.28040, 52.46710, 13.38340, ROUTE_CUSTOM_P2P, 90f),
            new Preset("Munich: Marienplatz -> Olympiapark",
                    "M\u00FCnchen: Marienplatz -> Olympiapark",
                    48.13715, 11.57540, 48.17440, 11.55180, ROUTE_CUSTOM_P2P, 55f),
            new Preset("Frankfurt A5: Westkreuz -> Offenbach",
                    "Frankfurt A5: Westkreuz -> Offenbach",
                    50.11900, 8.60620, 50.07250, 8.76100, ROUTE_CUSTOM_P2P, 115f),
            new Preset("Hamburg A7: Elbtunnel -> Alster",
                    "Hamburg A7: Elbtunnel -> Alster",
                    53.54130, 9.91450, 53.56250, 10.00400, ROUTE_CUSTOM_P2P, 85f)
    };

    private static final Object LOCK = new Object();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final TickRunnable TICK_RUNNABLE = new TickRunnable();
    private static final ExecutorService BROUTER_EXEC = Executors.newSingleThreadExecutor(new BRouterThreadFactory());

    private static final class BRouterThreadFactory implements ThreadFactory {
        @Override public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "ua-brouter");
            t.setDaemon(true);
            return t;
        }
    }

    private static final int DISPATCH_RING_SIZE = 48;
    private static final Location[] DISPATCHED_LOCS = new Location[DISPATCH_RING_SIZE];
    private static int dispatchedRingIdx = 0;

    private static final WeakHashMap<LocationListener, ListenerEntry> LISTENERS = new WeakHashMap<>();

    private static volatile Context appCtx;
    private static volatile boolean loaded = false;
    private static volatile boolean spoofEnabled = false;
    private static volatile boolean tickerActive = false;
    private static volatile boolean paused = false;

    // Persisted configuration
    private static volatile int routeMode = ROUTE_CUSTOM_P2P;
    private static volatile int presetIdx = 0;
    private static volatile double startLat = DEFAULT_START_LAT;
    private static volatile double startLng = DEFAULT_START_LNG;
    private static volatile double destLat = DEFAULT_DEST_LAT;
    private static volatile double destLng = DEFAULT_DEST_LNG;
    private static volatile float targetSpeedKmh = 70f;
    private static volatile int tickIntervalMs = 1_000;
    private static volatile int endBehavior = END_LOOP;
    private static volatile boolean speedJitter = true;
    private static volatile boolean cornerSlowdown = true;
    private static volatile float loopRadiusM = 800f;

    // Simulation state (guarded by LOCK)
    private static volatile double curLat = DEFAULT_START_LAT;
    private static volatile double curLng = DEFAULT_START_LNG;
    private static volatile float curHeadingDeg = 260f;
    private static volatile float curSpeedMs = 0f;
    private static volatile double curAlongM = 0.0;
    private static volatile boolean pingPongReverse = false;
    private static volatile long lastTickElapsed = 0L;
    private static volatile long tickSeq = 0L;
    private static volatile Location lastSpoofLocation = null;

    // Active route geometry & BRouter cache
    private static volatile MobileSpeedCameras.RouteGeometry activeRoute = null;
    private static volatile String activeRouteKey = "";
    private static volatile boolean activeRouteUsingMaps = false;
    private static volatile String brouterCacheKey = "";
    private static volatile MobileSpeedCameras.RouteGeometry brouterCachedRoute = null;
    private static volatile String brouterFetchingKey = "";
    private static volatile int brouterState = 0; // 0=idle, 1=fetching, 2=ready, 3=fallback

    // Restart advisory tracking (if Play/microG fused location was already active at startup)
    private static volatile boolean bootPlayChecked = false;
    private static volatile boolean bootHadPlayLocation = false;

    // Optional Android 12+ reflection handles (--min-api 29 D8 safe)
    private static volatile boolean api31LookedUp = false;
    private static Method mGetLastKnownReq;
    private static Method mRequestUpdatesReqExec;
    private static Method mGetCurrentLocationReq;

    private static final class ListenerEntry {
        final LocationManager lm;
        final String provider;
        final Looper looper;
        final Executor executor;
        final boolean usesListCallback;

        ListenerEntry(LocationManager lm, String provider, Looper looper, Executor executor, boolean usesList) {
            this.lm = lm;
            this.provider = provider;
            this.looper = looper;
            this.executor = executor;
            this.usesListCallback = usesList;
        }
    }

    // ---- Initialization & Config Persistence -------------------------------------------

    public static void ensureLoaded(Context c) {
        if (c == null) return;
        Context app = c.getApplicationContext();
        appCtx = app != null ? app : c;
        if (loaded) return;
        synchronized (LOCK) {
            if (loaded) return;
            SharedPreferences p = appCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            spoofEnabled = p.getBoolean(KEY_ENABLED, false);
            routeMode = clampInt(p.getInt(KEY_ROUTE_MODE, ROUTE_CUSTOM_P2P), ROUTE_ACTIVE_MAPS, ROUTE_STATIC);
            presetIdx = p.getInt(KEY_PRESET_IDX, 0);
            startLat = readDoublePref(p, KEY_START_LAT, DEFAULT_START_LAT);
            startLng = readDoublePref(p, KEY_START_LNG, DEFAULT_START_LNG);
            destLat = readDoublePref(p, KEY_DEST_LAT, DEFAULT_DEST_LAT);
            destLng = readDoublePref(p, KEY_DEST_LNG, DEFAULT_DEST_LNG);
            targetSpeedKmh = clampFloat(p.getFloat(KEY_SPEED_KMH, 70f), 0f, 250f);
            tickIntervalMs = normalizeTickMs(p.getInt(KEY_TICK_MS, 1_000));
            endBehavior = clampInt(p.getInt(KEY_END_BEHAVIOR, END_LOOP), END_LOOP, END_STOP);
            speedJitter = p.getBoolean(KEY_SPEED_JITTER, true);
            cornerSlowdown = p.getBoolean(KEY_CORNER_SLOWDOWN, true);
            loopRadiusM = clampFloat(p.getFloat(KEY_LOOP_RADIUS_M, 800f), 250f, 10_000f);
            curLat = startLat;
            curLng = startLng;
            curHeadingDeg = computeInitialBearing(startLat, startLng, destLat, destLng);
            curSpeedMs = 0f;
            curAlongM = 0.0;
            pingPongReverse = false;
            loaded = true;
            if (spoofEnabled) {
                rebuildRouteLocked(true);
                startTickerLocked();
            }
        }
    }

    public static void noteProcessLocationInit(boolean playLocationActive) {
        if (!bootPlayChecked) {
            bootPlayChecked = true;
            bootHadPlayLocation = playLocationActive;
        }
    }

    public static boolean needsRestartForLocationSource() {
        return spoofEnabled && bootPlayChecked && bootHadPlayLocation;
    }

    public static boolean isSpoofEnabled() {
        return spoofEnabled;
    }

    public static boolean isSpoofActive() {
        return spoofEnabled;
    }

    public static boolean isPaused() {
        return paused;
    }

    public static int routeMode(Context c) {
        ensureLoaded(c);
        return routeMode;
    }

    public static int presetIndex(Context c) {
        ensureLoaded(c);
        return presetIdx;
    }

    public static double startLat() { return startLat; }
    public static double startLng() { return startLng; }
    public static double destLat() { return destLat; }
    public static double destLng() { return destLng; }
    public static double currentLat() { return curLat; }
    public static double currentLng() { return curLng; }
    public static float speedKmh() { return targetSpeedKmh; }
    public static float liveSpeedKmh() { return curSpeedMs * 3.6f; }
    public static float headingDeg() { return curHeadingDeg; }
    public static int tickIntervalMs() { return tickIntervalMs; }
    public static int endBehavior() { return endBehavior; }
    public static boolean speedJitter() { return speedJitter; }
    public static boolean cornerSlowdown() { return cornerSlowdown; }
    public static float loopRadiusM() { return loopRadiusM; }

    public static float progressFraction() {
        MobileSpeedCameras.RouteGeometry rg = activeRoute;
        if (rg == null || rg.totalLengthM <= 1.0) return 0f;
        return clampFloat((float) (curAlongM / rg.totalLengthM), 0f, 1f);
    }

    public static void setEnabled(Context c, boolean on) {
        ensureLoaded(c);
        synchronized (LOCK) {
            if (spoofEnabled == on) return;
            spoofEnabled = on;
            persistPrefsLocked();
            if (on) {
                paused = false;
                pingPongReverse = false;
                curAlongM = 0.0;
                tickSeq = 0L;
                lastTickElapsed = 0L;
                rebuildRouteLocked(true);
                startTickerLocked();
            } else {
                tickerActive = false;
                MAIN.removeCallbacks(TICK_RUNNABLE);
                curSpeedMs = 0f;
                lastSpoofLocation = null;
            }
        }
        Shapes.refreshPlayLocation(appCtx != null ? appCtx : c);
        if (on) {
            emitSpoofFixNow();
        } else {
            // Re-enable real GPS listeners & clear stale spoof fix
            try {
                MobileSpeedCameras.invalidateAndRefreshMapPins();
            } catch (Throwable ignored) {}
        }
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    public static void stop(Context c) {
        Context ctx = c != null ? c : appCtx;
        if (ctx != null) {
            setEnabled(ctx, false);
        } else {
            synchronized (LOCK) {
                spoofEnabled = false;
                tickerActive = false;
                MAIN.removeCallbacks(TICK_RUNNABLE);
                curSpeedMs = 0f;
                lastSpoofLocation = null;
            }
            MobileCameraOverlay.onSettingsOrStateChanged();
        }
    }

    public static void setRouteMode(Context c, int mode) {
        ensureLoaded(c);
        int m = clampInt(mode, ROUTE_ACTIVE_MAPS, ROUTE_STATIC);
        synchronized (LOCK) {
            routeMode = m;
            paused = false;
            pingPongReverse = false;
            curAlongM = 0.0;
            persistPrefsLocked();
            rebuildRouteLocked(true);
        }
        if (spoofEnabled) emitSpoofFixNow();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    public static void applyPreset(Context c, int idx) {
        ensureLoaded(c);
        if (idx < 0 || idx >= PRESETS.length) return;
        Preset pr = PRESETS[idx];
        synchronized (LOCK) {
            presetIdx = idx;
            startLat = pr.startLat;
            startLng = pr.startLng;
            destLat = pr.destLat;
            destLng = pr.destLng;
            routeMode = pr.suggestedMode;
            targetSpeedKmh = pr.suggestedSpeedKmh;
            curAlongM = 0.0;
            pingPongReverse = false;
            paused = false;
            persistPrefsLocked();
            rebuildRouteLocked(true);
        }
        if (spoofEnabled) emitSpoofFixNow();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    public static void setStartCoords(Context c, double lat, double lng) {
        if (!MobileSpeedCameras.isValidNonZeroLatLng(lat, lng)) return;
        ensureLoaded(c);
        synchronized (LOCK) {
            presetIdx = -1;
            startLat = lat;
            startLng = lng;
            curAlongM = 0.0;
            pingPongReverse = false;
            brouterCacheKey = "";
            brouterCachedRoute = null;
            persistPrefsLocked();
            rebuildRouteLocked(true);
        }
        if (spoofEnabled) emitSpoofFixNow();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    public static void setDestCoords(Context c, double lat, double lng) {
        if (!MobileSpeedCameras.isValidNonZeroLatLng(lat, lng)) return;
        ensureLoaded(c);
        synchronized (LOCK) {
            presetIdx = -1;
            destLat = lat;
            destLng = lng;
            curAlongM = 0.0;
            pingPongReverse = false;
            brouterCacheKey = "";
            brouterCachedRoute = null;
            persistPrefsLocked();
            rebuildRouteLocked(true);
        }
        if (spoofEnabled) emitSpoofFixNow();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    public static void swapStartAndDest(Context c) {
        ensureLoaded(c);
        synchronized (LOCK) {
            double tmpLat = startLat, tmpLng = startLng;
            startLat = destLat;
            startLng = destLng;
            destLat = tmpLat;
            destLng = tmpLng;
            presetIdx = -1;
            curAlongM = 0.0;
            pingPongReverse = false;
            brouterCacheKey = "";
            brouterCachedRoute = null;
            persistPrefsLocked();
            rebuildRouteLocked(true);
        }
        if (spoofEnabled) emitSpoofFixNow();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    public static boolean useMapCenterAsStart(Context c) {
        ensureLoaded(c);
        double lat = MapsCameraBridge.lastLiveCamLat;
        double lng = MapsCameraBridge.lastLiveCamLng;
        if (!MobileSpeedCameras.isValidNonZeroLatLng(lat, lng)) {
            Location l = MobileSpeedCameras.lastLocation;
            if (l != null && MobileSpeedCameras.isValidNonZeroLatLng(l.getLatitude(), l.getLongitude())) {
                lat = l.getLatitude();
                lng = l.getLongitude();
            } else {
                return false;
            }
        }
        double[] defaultDest = MobileSpeedCameras.offsetGeo(lat, lng, 45.0, 2_800.0);
        synchronized (LOCK) {
            presetIdx = -1;
            startLat = lat;
            startLng = lng;
            destLat = defaultDest[0];
            destLng = defaultDest[1];
            curAlongM = 0.0;
            pingPongReverse = false;
            brouterCacheKey = "";
            brouterCachedRoute = null;
            persistPrefsLocked();
            rebuildRouteLocked(true);
        }
        if (spoofEnabled) emitSpoofFixNow();
        MobileCameraOverlay.onSettingsOrStateChanged();
        return true;
    }

    public static void setSpeedKmh(Context c, float kmh) {
        ensureLoaded(c);
        float clamped = clampFloat(kmh, 0f, 250f);
        synchronized (LOCK) {
            targetSpeedKmh = clamped;
            if (clamped > 0f && routeMode == ROUTE_STATIC) {
                paused = false;
            }
            persistPrefsLocked();
        }
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    public static void adjustSpeedKmh(float deltaKmh) {
        synchronized (LOCK) {
            targetSpeedKmh = clampFloat(targetSpeedKmh + deltaKmh, 0f, 250f);
            persistPrefsLocked();
        }
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    public static void setTickIntervalMs(Context c, int ms) {
        ensureLoaded(c);
        int norm = normalizeTickMs(ms);
        synchronized (LOCK) {
            tickIntervalMs = norm;
            persistPrefsLocked();
        }
    }

    public static void setEndBehavior(Context c, int behavior) {
        ensureLoaded(c);
        int b = clampInt(behavior, END_LOOP, END_STOP);
        synchronized (LOCK) {
            endBehavior = b;
            persistPrefsLocked();
        }
    }

    public static void setSpeedJitter(Context c, boolean on) {
        ensureLoaded(c);
        synchronized (LOCK) {
            speedJitter = on;
            persistPrefsLocked();
        }
    }

    public static void setCornerSlowdown(Context c, boolean on) {
        ensureLoaded(c);
        synchronized (LOCK) {
            cornerSlowdown = on;
            persistPrefsLocked();
        }
    }

    public static void setLoopRadiusM(Context c, float radiusM) {
        ensureLoaded(c);
        float r = clampFloat(radiusM, 250f, 10_000f);
        synchronized (LOCK) {
            loopRadiusM = r;
            persistPrefsLocked();
            if (routeMode == ROUTE_LOOP_CIRCUIT) {
                curAlongM = 0.0;
                rebuildRouteLocked(true);
            }
        }
        if (spoofEnabled) emitSpoofFixNow();
    }

    public static void togglePause() {
        synchronized (LOCK) {
            if (!spoofEnabled) return;
            paused = !paused;
            lastTickElapsed = SystemClock.elapsedRealtime();
        }
        emitSpoofFixNow();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    public static void restartRoute() {
        synchronized (LOCK) {
            paused = false;
            pingPongReverse = false;
            curAlongM = 0.0;
            lastTickElapsed = SystemClock.elapsedRealtime();
            rebuildRouteLocked(true);
        }
        emitSpoofFixNow();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    public static void steerDeg(float deltaDeg) {
        synchronized (LOCK) {
            if (!spoofEnabled) return;
            if (routeMode != ROUTE_FREE_HEADING) {
                routeMode = ROUTE_FREE_HEADING;
                activeRoute = null;
                activeRouteUsingMaps = false;
                persistPrefsLocked();
            }
            curHeadingDeg = ((curHeadingDeg + deltaDeg) % 360f + 360f) % 360f;
        }
        emitSpoofFixNow();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    public static void stepProgressFraction(float deltaFrac) {
        synchronized (LOCK) {
            if (!spoofEnabled) return;
            MobileSpeedCameras.RouteGeometry rg = activeRoute;
            if (rg == null || rg.totalLengthM <= 1.0) return;
            double next = curAlongM + rg.totalLengthM * deltaFrac;
            if (next < 0.0) next = 0.0;
            if (next >= rg.totalLengthM) next = rg.totalLengthM - 1.0;
            curAlongM = next;
            paused = false;
            syncPosFromRouteLocked(rg);
        }
        emitSpoofFixNow();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    public static void onCandidateRoutesUpdated() {
        if (!spoofEnabled || routeMode != ROUTE_ACTIVE_MAPS) return;
        synchronized (LOCK) {
            rebuildRouteLocked(false);
        }
    }

    public static String[] presetLabels() {
        String[] out = new String[PRESETS.length];
        for (int i = 0; i < PRESETS.length; i++) {
            out[i] = I18n.tr(PRESETS[i].en, PRESETS[i].de);
        }
        return out;
    }

    public static String[] routeModeLabels() {
        return new String[]{
                I18n.tr("Active Google Maps route", "Aktive Google-Maps-Route"),
                I18n.tr("Custom Start -> Destination (real roads)", "Start -> Ziel (echte Stra\u00DFen)"),
                I18n.tr("Closed loop circuit", "Rundkurs (Endlosschleife)"),
                I18n.tr("Free-steer heading", "Freie Fahrt (manuell lenken)"),
                I18n.tr("Static pinned position", "Feste Position (geparkt)")
        };
    }

    public static String[] endBehaviorLabels() {
        return new String[]{
                I18n.tr("Loop continuously", "Endlos wiederholen"),
                I18n.tr("Reverse back & forth (ping-pong)", "Hin & zur\u00FCck pendeln"),
                I18n.tr("Park at destination", "Am Ziel anhalten")
        };
    }

    public static String shortRouteModeTag() {
        switch (routeMode) {
            case ROUTE_ACTIVE_MAPS:
                return activeRouteUsingMaps ? I18n.tr("MAPS", "MAPS") : I18n.tr("WAIT", "WARTE");
            case ROUTE_LOOP_CIRCUIT:
                return I18n.tr("LOOP", "RUND");
            case ROUTE_FREE_HEADING:
                return I18n.tr("FREE", "FREI");
            case ROUTE_STATIC:
                return I18n.tr("FIX", "FEST");
            default:
                return brouterState == 2 ? I18n.tr("ROAD", "STR") : I18n.tr("P2P", "P2P");
        }
    }

    public static String statusLine() {
        if (!spoofEnabled) return I18n.off();
        int spd = Math.round(liveSpeedKmh());
        if (paused) {
            return String.format(Locale.ROOT, "%s · %s · %d°",
                    shortRouteModeTag(), I18n.tr("PAUSED", "PAUSE"), Math.round(curHeadingDeg));
        }
        if (routeMode == ROUTE_FREE_HEADING || routeMode == ROUTE_STATIC || activeRoute == null) {
            return String.format(Locale.ROOT, "%s · %d km/h · %d°",
                    shortRouteModeTag(), spd, Math.round(curHeadingDeg));
        }
        int pct = Math.round(progressFraction() * 100f);
        return String.format(Locale.ROOT, "%s · %d km/h · %d%%",
                shortRouteModeTag(), spd, pct);
    }

    public static String detailedSummary() {
        int listeners;
        synchronized (LOCK) {
            listeners = LISTENERS.size();
        }
        if (!spoofEnabled) {
            return I18n.tr("Off \u2014 using real device GPS", "Aus \u2014 echtes Ger\u00E4te-GPS aktiv");
        }
        String roadInfo;
        if (routeMode == ROUTE_ACTIVE_MAPS) {
            roadInfo = activeRouteUsingMaps
                    ? I18n.tr("Maps route locked", "Maps-Route aktiv")
                    : I18n.tr("No Maps route (using P2P fallback)", "Keine Maps-Route (P2P-Fallback)");
        } else if (routeMode == ROUTE_CUSTOM_P2P) {
            if (brouterState == 1) roadInfo = I18n.tr("Loading road route...", "Lade Stra\u00DFenroute...");
            else if (brouterState == 2) roadInfo = I18n.tr("BRouter roads ready", "Stra\u00DFenroute aktiv");
            else roadInfo = I18n.tr("Straight P2P fallback", "Luftlinie (Fallback)");
        } else {
            roadInfo = routeModeLabels()[clampInt(routeMode, 0, 4)];
        }
        return String.format(Locale.ROOT, "%.5f, %.5f · %d km/h (%d°) · %s · %d %s",
                curLat, curLng, Math.round(liveSpeedKmh()), Math.round(curHeadingDeg),
                roadInfo, listeners, I18n.tr("listeners", "Empf\u00E4nger"));
    }

    // ---- Route Construction & Async BRouter Polyline Fetch -----------------------------

    private static void rebuildRouteLocked(boolean resetPosition) {
        if (routeMode == ROUTE_FREE_HEADING || routeMode == ROUTE_STATIC) {
            activeRoute = null;
            activeRouteKey = "";
            activeRouteUsingMaps = false;
            if (resetPosition) {
                curLat = startLat;
                curLng = startLng;
                if (routeMode == ROUTE_FREE_HEADING) {
                    curHeadingDeg = computeInitialBearing(startLat, startLng, destLat, destLng);
                }
            }
            return;
        }

        if (routeMode == ROUTE_ACTIVE_MAPS) {
            List<MobileSpeedCameras.RouteGeometry> cand = MobileSpeedCameras.candidateRoutes;
            if (cand != null && !cand.isEmpty()) {
                int idx = MobileSpeedCameras.lockedRouteIdx;
                if (idx < 0 || idx >= cand.size()) idx = 0;
                MobileSpeedCameras.RouteGeometry mapsRg = cand.get(idx);
                if (mapsRg != null && mapsRg.totalLengthM > 5.0) {
                    boolean changed = mapsRg != activeRoute || !activeRouteUsingMaps;
                    activeRoute = mapsRg;
                    activeRouteUsingMaps = true;
                    activeRouteKey = "maps:" + System.identityHashCode(mapsRg);
                    if (changed) {
                        if (resetPosition) {
                            curAlongM = 0.0;
                        } else {
                            MobileSpeedCameras.RouteProjection proj = mapsRg.projectAhead(curLat, curLng, 0.0, mapsRg.totalLengthM);
                            curAlongM = proj != null ? proj.alongM : 0.0;
                        }
                        syncPosFromRouteLocked(mapsRg);
                    }
                    return;
                }
            }
            activeRouteUsingMaps = false;
            // Fallback seamlessly to custom P2P route until Maps provides a route
        } else {
            activeRouteUsingMaps = false;
        }

        if (routeMode == ROUTE_LOOP_CIRCUIT) {
            String key = String.format(Locale.ROOT, "loop:%.5f,%.5f:%.0f", startLat, startLng, loopRadiusM);
            if (!key.equals(activeRouteKey) || activeRoute == null) {
                activeRoute = buildLoopRoute(startLat, startLng, loopRadiusM);
                activeRouteKey = key;
            }
            if (resetPosition) {
                curAlongM = 0.0;
                syncPosFromRouteLocked(activeRoute);
            }
            return;
        }

        // ROUTE_CUSTOM_P2P (or ROUTE_ACTIVE_MAPS fallback): use cached BRouter road route or P2P fallback
        String p2pKey = String.format(Locale.ROOT, "%.5f,%.5f|%.5f,%.5f", startLat, startLng, destLat, destLng);
        if (p2pKey.equals(brouterCacheKey) && brouterCachedRoute != null) {
            activeRoute = brouterCachedRoute;
            activeRouteKey = "brouter:" + p2pKey;
            brouterState = 2;
        } else {
            if (!("p2p:" + p2pKey).equals(activeRouteKey) || activeRoute == null) {
                activeRoute = buildLinearRoute(startLat, startLng, destLat, destLng);
                activeRouteKey = "p2p:" + p2pKey;
            }
            if (!p2pKey.equals(brouterFetchingKey) && MobileSpeedCameras.distMeters(startLat, startLng, destLat, destLng) >= 30.0) {
                brouterFetchingKey = p2pKey;
                brouterState = 1;
                BROUTER_EXEC.execute(new FetchBRouterTask(p2pKey, startLat, startLng, destLat, destLng));
            }
        }
        if (resetPosition && activeRoute != null) {
            curAlongM = 0.0;
            syncPosFromRouteLocked(activeRoute);
        }
    }

    static MobileSpeedCameras.RouteGeometry buildLinearRoute(double sLat, double sLng, double dLat, double dLng) {
        int steps = 16;
        double[] pts = new double[(steps + 1) * 2];
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / (double) steps;
            pts[i * 2] = sLat + t * (dLat - sLat);
            pts[i * 2 + 1] = sLng + t * (dLng - sLng);
        }
        return MobileSpeedCameras.RouteGeometry.fromPolyline(pts);
    }

    static MobileSpeedCameras.RouteGeometry buildLoopRoute(double centerLat, double centerLng, double radiusM) {
        // Rounded 24-point stadium/circuit loop so corners test cornerSlowdown and straightaways test acceleration
        int nPts = 24;
        double[] pts = new double[(nPts + 1) * 2];
        double r = Math.max(150.0, radiusM);
        for (int i = 0; i <= nPts; i++) {
            int k = i % nPts;
            double ang = (2.0 * Math.PI * k) / nPts;
            // Squircle-like stadium shape (longer E-W straights, distinct corners)
            double cosA = Math.cos(ang);
            double sinA = Math.sin(ang);
            double rx = Math.signum(cosA) * Math.pow(Math.abs(cosA), 0.72) * r * 1.15;
            double ry = Math.signum(sinA) * Math.pow(Math.abs(sinA), 0.72) * r * 0.85;
            double dist = Math.hypot(rx, ry);
            double brg = (Math.toDegrees(Math.atan2(rx, ry)) + 360.0) % 360.0;
            double[] p = MobileSpeedCameras.offsetGeo(centerLat, centerLng, brg, dist);
            pts[i * 2] = p[0];
            pts[i * 2 + 1] = p[1];
        }
        return MobileSpeedCameras.RouteGeometry.fromPolyline(pts);
    }

    static MobileSpeedCameras.RouteGeometry parseBRouterGeoJson(String json) {
        if (json == null || json.isEmpty()) return null;
        try {
            JSONObject root = new JSONObject(json);
            JSONArray features = root.optJSONArray("features");
            if (features == null || features.length() == 0) return null;
            JSONObject f0 = features.optJSONObject(0);
            if (f0 == null) return null;
            JSONObject geom = f0.optJSONObject("geometry");
            if (geom == null) return null;
            JSONArray coords = geom.optJSONArray("coordinates");
            if (coords == null || coords.length() < 2) return null;
            int n = coords.length();
            double[] pts = new double[n * 2];
            int count = 0;
            for (int i = 0; i < n; i++) {
                JSONArray c = coords.optJSONArray(i);
                if (c == null || c.length() < 2) continue;
                double lng = c.optDouble(0, Double.NaN);
                double lat = c.optDouble(1, Double.NaN);
                if (Double.isNaN(lat) || Double.isNaN(lng)) continue;
                pts[count * 2] = lat;
                pts[count * 2 + 1] = lng;
                count++;
            }
            if (count < 2) return null;
            if (count < n) {
                double[] trimmed = new double[count * 2];
                System.arraycopy(pts, 0, trimmed, 0, count * 2);
                pts = trimmed;
            }
            return MobileSpeedCameras.RouteGeometry.fromPolyline(pts);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static final class FetchBRouterTask implements Runnable {
        private final String key;
        private final double sLat, sLng, dLat, dLng;

        FetchBRouterTask(String key, double sLat, double sLng, double dLat, double dLng) {
            this.key = key;
            this.sLat = sLat;
            this.sLng = sLng;
            this.dLat = dLat;
            this.dLng = dLng;
        }

        @Override public void run() {
            MobileSpeedCameras.RouteGeometry parsed = null;
            HttpURLConnection conn = null;
            try {
                String urlStr = String.format(Locale.ROOT,
                        "https://brouter.de/brouter?lonlats=%.6f,%.6f%%7C%.6f,%.6f&profile=car-fast&alternativeidx=0&format=geojson",
                        sLng, sLat, dLng, dLat);
                conn = (HttpURLConnection) new URL(urlStr).openConnection();
                conn.setConnectTimeout(6_000);
                conn.setReadTimeout(8_000);
                conn.setRequestProperty("User-Agent", "ungoogled-maps-spoofer/1.0");
                int code = conn.getResponseCode();
                if (code >= 200 && code < 300) {
                    StringBuilder sb = new StringBuilder(8192);
                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                    try {
                        String line;
                        while ((line = br.readLine()) != null) {
                            sb.append(line);
                        }
                    } finally {
                        try { br.close(); } catch (Throwable ignored) {}
                    }
                    parsed = parseBRouterGeoJson(sb.toString());
                }
            } catch (Throwable t) {
                android.util.Log.w("UA", "BRouter route fetch failed: " + t.getMessage());
            } finally {
                if (conn != null) conn.disconnect();
            }

            synchronized (LOCK) {
                if (key.equals(brouterFetchingKey)) {
                    brouterFetchingKey = "";
                }
                if (parsed != null && parsed.totalLengthM > 10.0) {
                    brouterCacheKey = key;
                    brouterCachedRoute = parsed;
                    brouterState = 2;
                    String expectedKey = String.format(Locale.ROOT, "%.5f,%.5f|%.5f,%.5f",
                            startLat, startLng, destLat, destLng);
                    if (key.equals(expectedKey) && (routeMode == ROUTE_CUSTOM_P2P || (routeMode == ROUTE_ACTIVE_MAPS && !activeRouteUsingMaps))) {
                        MobileSpeedCameras.RouteGeometry prev = activeRoute;
                        double frac = (prev != null && prev.totalLengthM > 1.0)
                                ? Math.max(0.0, Math.min(1.0, curAlongM / prev.totalLengthM)) : 0.0;
                        activeRoute = parsed;
                        activeRouteKey = "brouter:" + key;
                        curAlongM = frac * parsed.totalLengthM;
                        syncPosFromRouteLocked(parsed);
                    }
                } else {
                    brouterState = 3;
                }
            }
            MAIN.post(new SyncOverlayStatusRunnable());
        }
    }

    // ---- Kinematics & Synthetic Location Generation ------------------------------------

    private static void startTickerLocked() {
        if (tickerActive) return;
        tickerActive = true;
        lastTickElapsed = SystemClock.elapsedRealtime();
        MAIN.removeCallbacks(TICK_RUNNABLE);
        MAIN.postDelayed(TICK_RUNNABLE, tickIntervalMs);
    }

    private static final class TickRunnable implements Runnable {
        @Override public void run() {
            if (!spoofEnabled) {
                tickerActive = false;
                return;
            }
            Location loc = stepAndBuildLocation(SystemClock.elapsedRealtime());
            if (loc != null) {
                dispatchToAllListeners(loc);
            }
            int nextDelay;
            synchronized (LOCK) {
                if (!spoofEnabled) {
                    tickerActive = false;
                    return;
                }
                nextDelay = tickIntervalMs;
            }
            MAIN.postDelayed(this, nextDelay);
        }
    }

    private static final class SyncOverlayStatusRunnable implements Runnable {
        @Override public void run() {
            MobileCameraOverlay.onSettingsOrStateChanged();
        }
    }

    static Location stepAndBuildLocation(long nowElapsedMs) {
        synchronized (LOCK) {
            if (!spoofEnabled) return null;
            if (routeMode == ROUTE_ACTIVE_MAPS && !activeRouteUsingMaps) {
                List<MobileSpeedCameras.RouteGeometry> cand = MobileSpeedCameras.candidateRoutes;
                if (cand != null && !cand.isEmpty()) {
                    rebuildRouteLocked(false);
                }
            }
            long prevMs = lastTickElapsed;
            lastTickElapsed = nowElapsedMs;
            double dtSec = (prevMs > 0L && nowElapsedMs > prevMs)
                    ? Math.min(5.0, (nowElapsedMs - prevMs) / 1000.0)
                    : (tickIntervalMs / 1000.0);
            tickSeq++;

            float desiredMs = (paused || routeMode == ROUTE_STATIC) ? 0f : (targetSpeedKmh / 3.6f);
            MobileSpeedCameras.RouteGeometry rg = activeRoute;

            if (desiredMs > 0f) {
                double mult = 1.0;
                if (cornerSlowdown && rg != null && rg.totalLengthM > 1.0) {
                    int seg = findSegIdxAtAlong(rg, curAlongM);
                    double bend = rg.maxCornerBendDeg(seg);
                    if (bend > 15.0) {
                        double factor = Math.min(1.0, (bend - 15.0) / 55.0);
                        mult *= (1.0 - 0.45 * factor);
                    }
                }
                if (speedJitter) {
                    double wave = 0.038 * Math.sin(tickSeq * 0.43) + 0.022 * Math.cos(tickSeq * 0.19);
                    mult *= (1.0 + wave);
                }
                desiredMs = Math.max(0f, (float) (desiredMs * mult));
            }
            // Smooth acceleration/deceleration slew limit so Maps speed badge ramps cleanly
            if (curSpeedMs <= 0f || desiredMs == 0f || Math.abs(desiredMs - curSpeedMs) > 12f) {
                curSpeedMs = desiredMs;
            } else {
                float maxDelta = (float) (4.5 * dtSec);
                if (desiredMs > curSpeedMs) {
                    curSpeedMs = Math.min(desiredMs, curSpeedMs + maxDelta);
                } else {
                    curSpeedMs = Math.max(desiredMs, curSpeedMs - maxDelta * 1.4f);
                }
            }

            if (routeMode != ROUTE_STATIC && !paused && curSpeedMs > 0.01f && dtSec > 0.0) {
                double stepM = curSpeedMs * dtSec;
                if (routeMode == ROUTE_FREE_HEADING || rg == null || rg.totalLengthM <= 1.0) {
                    double[] next = MobileSpeedCameras.offsetGeo(curLat, curLng, curHeadingDeg, stepM);
                    curLat = next[0];
                    curLng = next[1];
                } else {
                    double nextAlong = curAlongM + (pingPongReverse ? -stepM : stepM);
                    if (nextAlong >= rg.totalLengthM) {
                        if (endBehavior == END_PING_PONG) {
                            pingPongReverse = true;
                            curAlongM = Math.max(0.0, rg.totalLengthM - (nextAlong - rg.totalLengthM));
                        } else if (endBehavior == END_STOP) {
                            curAlongM = rg.totalLengthM;
                            paused = true;
                            curSpeedMs = 0f;
                        } else {
                            pingPongReverse = false;
                            curAlongM = nextAlong % rg.totalLengthM;
                        }
                    } else if (nextAlong <= 0.0) {
                        if (endBehavior == END_PING_PONG) {
                            pingPongReverse = false;
                            curAlongM = Math.min(rg.totalLengthM, -nextAlong);
                        } else if (endBehavior == END_STOP) {
                            curAlongM = 0.0;
                            paused = true;
                            curSpeedMs = 0f;
                        } else {
                            curAlongM = Math.max(0.0, nextAlong);
                        }
                    } else {
                        curAlongM = nextAlong;
                    }
                    syncPosFromRouteLocked(rg);
                }
            }

            Location loc = buildLocationObject(LocationManager.GPS_PROVIDER);
            recordDispatchedLocked(loc);
            lastSpoofLocation = loc;
            return loc;
        }
    }

    private static void syncPosFromRouteLocked(MobileSpeedCameras.RouteGeometry rg) {
        if (rg == null || rg.totalLengthM <= 0.5) return;
        double clamped = Math.max(0.0, Math.min(rg.totalLengthM, curAlongM));
        double[] pos = rg.pointAtAlong(clamped);
        if (pos == null) return;
        curLat = pos[0];
        curLng = pos[1];
        double lookM = pingPongReverse ? Math.max(0.0, clamped - 16.0) : Math.min(rg.totalLengthM, clamped + 16.0);
        double[] ahead = rg.pointAtAlong(lookM);
        if (ahead != null && MobileSpeedCameras.distMeters(pos[0], pos[1], ahead[0], ahead[1]) >= 1.5) {
            curHeadingDeg = (float) MobileSpeedCameras.bearingDeg(pos[0], pos[1], ahead[0], ahead[1]);
        }
    }

    private static int findSegIdxAtAlong(MobileSpeedCameras.RouteGeometry rg, double alongM) {
        if (rg == null || rg.cumDistM.length < 2) return 0;
        for (int i = 0; i < rg.cumDistM.length - 1; i++) {
            if (alongM <= rg.cumDistM[i + 1]) return i;
        }
        return Math.max(0, rg.cumDistM.length - 2);
    }

    private static Location buildLocationObject(String provider) {
        String prov = (provider != null && !provider.isEmpty()) ? provider : LocationManager.GPS_PROVIDER;
        Location loc = new Location(prov);
        loc.setLatitude(curLat);
        loc.setLongitude(curLng);
        loc.setAltitude(42.0);
        loc.setSpeed(paused ? 0f : curSpeedMs);
        loc.setBearing(curHeadingDeg);
        loc.setAccuracy(4.2f);
        loc.setTime(System.currentTimeMillis());
        loc.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());
        if (Build.VERSION.SDK_INT >= 26) {
            try {
                loc.setSpeedAccuracyMetersPerSecond(0.4f);
                loc.setBearingAccuracyDegrees(4.0f);
                loc.setVerticalAccuracyMeters(3.5f);
            } catch (Throwable ignored) {}
        }
        return loc;
    }

    private static void recordDispatchedLocked(Location loc) {
        DISPATCHED_LOCS[dispatchedRingIdx] = loc;
        dispatchedRingIdx = (dispatchedRingIdx + 1) % DISPATCH_RING_SIZE;
    }

    private static boolean isOurDispatchedLocation(Location loc) {
        if (loc == null) return false;
        synchronized (LOCK) {
            for (int i = 0; i < DISPATCH_RING_SIZE; i++) {
                if (DISPATCHED_LOCS[i] == loc) return true;
            }
        }
        return false;
    }

    public static Location currentSpoofLocation(String provider) {
        synchronized (LOCK) {
            Location loc = buildLocationObject(provider);
            recordDispatchedLocked(loc);
            lastSpoofLocation = loc;
            return loc;
        }
    }

    public static void emitSpoofFixNow() {
        Location loc = stepAndBuildLocation(SystemClock.elapsedRealtime());
        if (loc != null) {
            dispatchToAllListeners(loc);
        }
    }

    private static void dispatchToAllListeners(Location baseLoc) {
        List<Map.Entry<LocationListener, ListenerEntry>> snapshot;
        synchronized (LOCK) {
            if (LISTENERS.isEmpty()) return;
            snapshot = new ArrayList<>(LISTENERS.entrySet());
        }
        for (int i = 0; i < snapshot.size(); i++) {
            Map.Entry<LocationListener, ListenerEntry> e = snapshot.get(i);
            LocationListener l = e.getKey();
            ListenerEntry entry = e.getValue();
            if (l == null || entry == null) continue;
            deliverToListener(l, entry, baseLoc);
        }
    }

    private static void deliverToListener(LocationListener listener, ListenerEntry entry, Location template) {
        if (listener == null || template == null) return;
        Location copy;
        synchronized (LOCK) {
            copy = new Location(template);
            if (entry.provider != null && !entry.provider.isEmpty()) {
                copy.setProvider(entry.provider);
            }
            recordDispatchedLocked(copy);
        }
        DispatchOneRunnable task = new DispatchOneRunnable(listener, copy, entry.usesListCallback);
        if (entry.executor != null) {
            try {
                entry.executor.execute(task);
                return;
            } catch (Throwable ignored) {}
        }
        Looper targetLooper = entry.looper != null ? entry.looper : Looper.getMainLooper();
        if (Looper.myLooper() == targetLooper) {
            task.run();
        } else {
            new Handler(targetLooper).post(task);
        }
    }

    private static final class DispatchOneRunnable implements Runnable {
        private final LocationListener listener;
        private final Location loc;
        private final boolean usesList;

        DispatchOneRunnable(LocationListener listener, Location loc, boolean usesList) {
            this.listener = listener;
            this.loc = loc;
            this.usesList = usesList;
        }

        @Override public void run() {
            try {
                if (usesList && Build.VERSION.SDK_INT >= 31) {
                    listener.onLocationChanged(Collections.singletonList(loc));
                } else {
                    listener.onLocationChanged(loc);
                }
            } catch (Throwable ignored) {}
        }
    }

    private static final class DeliverCurrentLocRunnable implements Runnable {
        private final Consumer consumer;
        private final CancellationSignal cs;
        private final Location loc;

        DeliverCurrentLocRunnable(Consumer consumer, CancellationSignal cs, Location loc) {
            this.consumer = consumer;
            this.cs = cs;
            this.loc = loc;
        }

        @Override @SuppressWarnings("unchecked") public void run() {
            try {
                if (cs == null || !cs.isCanceled()) {
                    consumer.accept(loc);
                }
            } catch (Throwable ignored) {}
        }
    }

    private static boolean detectsListCallbackOverride(LocationListener listener) {
        if (listener == null || Build.VERSION.SDK_INT < 31) return false;
        try {
            Method m = listener.getClass().getMethod("onLocationChanged", List.class);
            return m.getDeclaringClass() != LocationListener.class;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void captureListenerLocked(LocationManager lm, String provider, Looper looper,
                                              Executor exec, LocationListener listener) {
        if (listener == null) return;
        ListenerEntry existing = LISTENERS.get(listener);
        if (existing == null || lm != null) {
            LISTENERS.put(listener, new ListenerEntry(
                    lm != null ? lm : (existing != null ? existing.lm : null),
                    provider != null ? provider : (existing != null ? existing.provider : LocationManager.GPS_PROVIDER),
                    looper != null ? looper : (existing != null ? existing.looper : null),
                    exec != null ? exec : (existing != null ? existing.executor : null),
                    detectsListCallbackOverride(listener)));
        }
    }

    // ---- Android LocationManager & Listener Bytecode Hook Entrypoints ------------------

    private static void ensureApi31Methods() {
        if (api31LookedUp || Build.VERSION.SDK_INT < 31) return;
        api31LookedUp = true;
        try {
            Class<?> llrCls = Class.forName("android.location.LastLocationRequest");
            mGetLastKnownReq = LocationManager.class.getMethod("getLastKnownLocation", String.class, llrCls);
        } catch (Throwable ignored) {}
        try {
            Class<?> lrCls = Class.forName("android.location.LocationRequest");
            mRequestUpdatesReqExec = LocationManager.class.getMethod(
                    "requestLocationUpdates", String.class, lrCls, Executor.class, LocationListener.class);
            mGetCurrentLocationReq = LocationManager.class.getMethod(
                    "getCurrentLocation", String.class, lrCls, CancellationSignal.class, Executor.class, Consumer.class);
        } catch (Throwable ignored) {}
    }

    public static Location lmGetLastKnownLocation(LocationManager lm, String provider) {
        if (spoofEnabled) {
            return currentSpoofLocation(provider);
        }
        return lm != null ? lm.getLastKnownLocation(provider) : null;
    }

    public static Location lmGetLastKnownLocationReq(LocationManager lm, String provider, Object req) {
        if (spoofEnabled) {
            return currentSpoofLocation(provider);
        }
        if (lm == null) return null;
        ensureApi31Methods();
        if (mGetLastKnownReq != null) {
            try {
                return (Location) mGetLastKnownReq.invoke(lm, provider, req);
            } catch (Throwable ignored) {}
        }
        return lm.getLastKnownLocation(provider);
    }

    public static void lmRequestUpdates(LocationManager lm, String provider, long minTimeMs,
                                        float minDistanceM, LocationListener listener) {
        ListenerEntry entry;
        synchronized (LOCK) {
            captureListenerLocked(lm, provider, Looper.myLooper(), null, listener);
            entry = listener != null ? LISTENERS.get(listener) : null;
        }
        if (lm != null && listener != null) {
            try { lm.requestLocationUpdates(provider, minTimeMs, minDistanceM, listener); } catch (Throwable ignored) {}
        }
        if (spoofEnabled && listener != null && entry != null) {
            deliverToListener(listener, entry, currentSpoofLocation(provider));
        }
    }

    public static void lmRequestUpdatesLooper(LocationManager lm, String provider, long minTimeMs,
                                              float minDistanceM, LocationListener listener, Looper looper) {
        ListenerEntry entry;
        synchronized (LOCK) {
            captureListenerLocked(lm, provider, looper != null ? looper : Looper.getMainLooper(), null, listener);
            entry = listener != null ? LISTENERS.get(listener) : null;
        }
        if (lm != null && listener != null) {
            try { lm.requestLocationUpdates(provider, minTimeMs, minDistanceM, listener, looper); } catch (Throwable ignored) {}
        }
        if (spoofEnabled && listener != null && entry != null) {
            deliverToListener(listener, entry, currentSpoofLocation(provider));
        }
    }

    public static void lmRequestUpdatesExecutor(LocationManager lm, String provider, long minTimeMs,
                                                float minDistanceM, Executor exec, LocationListener listener) {
        ListenerEntry entry;
        synchronized (LOCK) {
            captureListenerLocked(lm, provider, null, exec, listener);
            entry = listener != null ? LISTENERS.get(listener) : null;
        }
        if (lm != null && listener != null && Build.VERSION.SDK_INT >= 30) {
            try { lm.requestLocationUpdates(provider, minTimeMs, minDistanceM, exec, listener); } catch (Throwable ignored) {}
        }
        if (spoofEnabled && listener != null && entry != null) {
            deliverToListener(listener, entry, currentSpoofLocation(provider));
        }
    }

    public static void lmRequestUpdatesCriteria(LocationManager lm, long minTimeMs, float minDistanceM,
                                                Criteria criteria, LocationListener listener, Looper looper) {
        ListenerEntry entry;
        synchronized (LOCK) {
            captureListenerLocked(lm, LocationManager.GPS_PROVIDER, looper != null ? looper : Looper.getMainLooper(), null, listener);
            entry = listener != null ? LISTENERS.get(listener) : null;
        }
        if (lm != null && listener != null) {
            try { lm.requestLocationUpdates(minTimeMs, minDistanceM, criteria, listener, looper); } catch (Throwable ignored) {}
        }
        if (spoofEnabled && listener != null && entry != null) {
            deliverToListener(listener, entry, currentSpoofLocation(LocationManager.GPS_PROVIDER));
        }
    }

    public static void lmRequestUpdatesCriteriaExec(LocationManager lm, long minTimeMs, float minDistanceM,
                                                    Criteria criteria, Executor exec, LocationListener listener) {
        ListenerEntry entry;
        synchronized (LOCK) {
            captureListenerLocked(lm, LocationManager.GPS_PROVIDER, null, exec, listener);
            entry = listener != null ? LISTENERS.get(listener) : null;
        }
        if (lm != null && listener != null && Build.VERSION.SDK_INT >= 30) {
            try { lm.requestLocationUpdates(minTimeMs, minDistanceM, criteria, exec, listener); } catch (Throwable ignored) {}
        }
        if (spoofEnabled && listener != null && entry != null) {
            deliverToListener(listener, entry, currentSpoofLocation(LocationManager.GPS_PROVIDER));
        }
    }

    public static void lmRequestUpdatesReqExecutor(LocationManager lm, String provider, Object req,
                                                   Executor exec, LocationListener listener) {
        ListenerEntry entry;
        synchronized (LOCK) {
            captureListenerLocked(lm, provider, null, exec, listener);
            entry = listener != null ? LISTENERS.get(listener) : null;
        }
        if (lm != null && listener != null) {
            ensureApi31Methods();
            if (mRequestUpdatesReqExec != null) {
                try { mRequestUpdatesReqExec.invoke(lm, provider, req, exec, listener); } catch (Throwable ignored) {}
            }
        }
        if (spoofEnabled && listener != null && entry != null) {
            deliverToListener(listener, entry, currentSpoofLocation(provider));
        }
    }

    @SuppressWarnings("deprecation")
    public static void lmRequestSingleUpdateLooper(LocationManager lm, String provider,
                                                   LocationListener listener, Looper looper) {
        if (spoofEnabled && listener != null) {
            Looper l = looper != null ? looper : Looper.getMainLooper();
            new Handler(l).post(new DispatchOneRunnable(listener, currentSpoofLocation(provider), detectsListCallbackOverride(listener)));
            return;
        }
        if (lm != null && listener != null) {
            try { lm.requestSingleUpdate(provider, listener, looper); } catch (Throwable ignored) {}
        }
    }

    @SuppressWarnings("deprecation")
    public static void lmRequestSingleUpdateCriteria(LocationManager lm, Criteria criteria,
                                                     LocationListener listener, Looper looper) {
        if (spoofEnabled && listener != null) {
            Looper l = looper != null ? looper : Looper.getMainLooper();
            new Handler(l).post(new DispatchOneRunnable(listener, currentSpoofLocation(LocationManager.GPS_PROVIDER), detectsListCallbackOverride(listener)));
            return;
        }
        if (lm != null && listener != null) {
            try { lm.requestSingleUpdate(criteria, listener, looper); } catch (Throwable ignored) {}
        }
    }

    public static void lmGetCurrentLocation(LocationManager lm, String provider, CancellationSignal cs,
                                            Executor exec, Consumer<Location> consumer) {
        if (spoofEnabled && consumer != null) {
            if (cs != null && cs.isCanceled()) return;
            DeliverCurrentLocRunnable r = new DeliverCurrentLocRunnable(consumer, cs, currentSpoofLocation(provider));
            if (exec != null) {
                try { exec.execute(r); return; } catch (Throwable ignored) {}
            }
            MAIN.post(r);
            return;
        }
        if (lm != null && Build.VERSION.SDK_INT >= 30) {
            lm.getCurrentLocation(provider, cs, exec, consumer);
        }
    }

    public static void lmGetCurrentLocationReq(LocationManager lm, String provider, Object req, CancellationSignal cs,
                                               Executor exec, Consumer<Location> consumer) {
        if (spoofEnabled && consumer != null) {
            if (cs != null && cs.isCanceled()) return;
            DeliverCurrentLocRunnable r = new DeliverCurrentLocRunnable(consumer, cs, currentSpoofLocation(provider));
            if (exec != null) {
                try { exec.execute(r); return; } catch (Throwable ignored) {}
            }
            MAIN.post(r);
            return;
        }
        if (lm != null) {
            ensureApi31Methods();
            if (mGetCurrentLocationReq != null) {
                try { mGetCurrentLocationReq.invoke(lm, provider, req, cs, exec, consumer); } catch (Throwable ignored) {}
            }
        }
    }

    public static void lmRemoveUpdates(LocationManager lm, LocationListener listener) {
        synchronized (LOCK) {
            if (listener != null) LISTENERS.remove(listener);
        }
        if (lm != null && listener != null) {
            try { lm.removeUpdates(listener); } catch (Throwable ignored) {}
        }
    }

    public static boolean lmIsProviderEnabled(LocationManager lm, String provider) {
        if (spoofEnabled && ("gps".equals(provider) || "fused".equals(provider)
                || "network".equals(provider) || "passive".equals(provider))) {
            return true;
        }
        return lm != null && lm.isProviderEnabled(provider);
    }

    public static boolean lmIsLocationEnabled(LocationManager lm) {
        if (spoofEnabled) return true;
        if (lm == null) return false;
        return Build.VERSION.SDK_INT < 28 || lm.isLocationEnabled();
    }

    public static Location filterLocation(Object listener, Location loc) {
        if (!spoofEnabled) return loc;
        if (listener instanceof LocationListener) {
            synchronized (LOCK) {
                if (!LISTENERS.containsKey(listener)) {
                    captureListenerLocked(null, loc != null ? loc.getProvider() : LocationManager.GPS_PROVIDER,
                            Looper.myLooper(), null, (LocationListener) listener);
                }
            }
        }
        return isOurDispatchedLocation(loc) ? loc : null;
    }

    public static List<Location> filterLocationList(Object listener, List<Location> locs) {
        if (!spoofEnabled) return locs;
        if (listener instanceof LocationListener) {
            synchronized (LOCK) {
                if (!LISTENERS.containsKey(listener)) {
                    captureListenerLocked(null, LocationManager.GPS_PROVIDER, Looper.myLooper(), null, (LocationListener) listener);
                }
            }
        }
        if (locs == null || locs.isEmpty()) return null;
        List<Location> allowed = null;
        for (int i = 0; i < locs.size(); i++) {
            Location l = locs.get(i);
            if (isOurDispatchedLocation(l)) {
                if (allowed == null) allowed = new ArrayList<>(locs.size());
                allowed.add(l);
            }
        }
        return (allowed == null || allowed.isEmpty()) ? null : allowed;
    }

    public static boolean shouldSuppressProviderDisabled(Object listener, String provider) {
        return spoofEnabled;
    }

    public static Location filterGmsLocation(Location loc) {
        if (!spoofEnabled) return loc;
        return currentSpoofLocation("fused");
    }

    public static List<Location> filterGmsLocationList(List<Location> locs) {
        if (!spoofEnabled) return locs;
        return Collections.singletonList(currentSpoofLocation("fused"));
    }

    // ---- Test Helpers ------------------------------------------------------------------

    static int trackedListenerCount() {
        synchronized (LOCK) {
            return LISTENERS.size();
        }
    }

    static MobileSpeedCameras.RouteGeometry activeRouteForTests() {
        return activeRoute;
    }

    static void resetForTests() {
        synchronized (LOCK) {
            spoofEnabled = false;
            tickerActive = false;
            paused = false;
            loaded = false;
            routeMode = ROUTE_CUSTOM_P2P;
            presetIdx = 0;
            startLat = DEFAULT_START_LAT;
            startLng = DEFAULT_START_LNG;
            destLat = DEFAULT_DEST_LAT;
            destLng = DEFAULT_DEST_LNG;
            targetSpeedKmh = 70f;
            tickIntervalMs = 1_000;
            endBehavior = END_LOOP;
            speedJitter = true;
            cornerSlowdown = true;
            loopRadiusM = 800f;
            curLat = startLat;
            curLng = startLng;
            curHeadingDeg = computeInitialBearing(startLat, startLng, destLat, destLng);
            curSpeedMs = 0f;
            curAlongM = 0.0;
            pingPongReverse = false;
            lastTickElapsed = 0L;
            tickSeq = 0L;
            lastSpoofLocation = null;
            activeRoute = null;
            activeRouteKey = "";
            activeRouteUsingMaps = false;
            brouterCacheKey = "";
            brouterCachedRoute = null;
            brouterFetchingKey = "";
            brouterState = 0;
            bootPlayChecked = false;
            bootHadPlayLocation = false;
            LISTENERS.clear();
            for (int i = 0; i < DISPATCH_RING_SIZE; i++) DISPATCHED_LOCS[i] = null;
            dispatchedRingIdx = 0;
            try { MAIN.removeCallbacks(TICK_RUNNABLE); } catch (Throwable ignored) {}
        }
    }

    // ---- Internal Helpers --------------------------------------------------------------

    private static void persistPrefsLocked() {
        Context c = appCtx;
        if (c == null) return;
        try {
            c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putBoolean(KEY_ENABLED, spoofEnabled)
                    .putInt(KEY_ROUTE_MODE, routeMode)
                    .putInt(KEY_PRESET_IDX, presetIdx)
                    .putLong(KEY_START_LAT, Double.doubleToRawLongBits(startLat))
                    .putLong(KEY_START_LNG, Double.doubleToRawLongBits(startLng))
                    .putLong(KEY_DEST_LAT, Double.doubleToRawLongBits(destLat))
                    .putLong(KEY_DEST_LNG, Double.doubleToRawLongBits(destLng))
                    .putFloat(KEY_SPEED_KMH, targetSpeedKmh)
                    .putInt(KEY_TICK_MS, tickIntervalMs)
                    .putInt(KEY_END_BEHAVIOR, endBehavior)
                    .putBoolean(KEY_SPEED_JITTER, speedJitter)
                    .putBoolean(KEY_CORNER_SLOWDOWN, cornerSlowdown)
                    .putFloat(KEY_LOOP_RADIUS_M, loopRadiusM)
                    .commit();
        } catch (Throwable ignored) {}
    }

    private static double readDoublePref(SharedPreferences p, String key, double def) {
        if (!p.contains(key)) return def;
        try {
            double v = Double.longBitsToDouble(p.getLong(key, Double.doubleToRawLongBits(def)));
            return Double.isNaN(v) || Double.isInfinite(v) ? def : v;
        } catch (Throwable t) {
            return def;
        }
    }

    private static float computeInitialBearing(double sLat, double sLng, double dLat, double dLng) {
        if (MobileSpeedCameras.distMeters(sLat, sLng, dLat, dLng) < 2.0) return 0f;
        return (float) MobileSpeedCameras.bearingDeg(sLat, sLng, dLat, dLng);
    }

    private static int clampInt(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static float clampFloat(float v, float lo, float hi) {
        if (Float.isNaN(v) || Float.isInfinite(v)) return lo;
        return Math.max(lo, Math.min(hi, v));
    }

    private static int normalizeTickMs(int ms) {
        if (ms <= 650) return 500;
        if (ms >= 1_500) return 2_000;
        return 1_000;
    }
}
