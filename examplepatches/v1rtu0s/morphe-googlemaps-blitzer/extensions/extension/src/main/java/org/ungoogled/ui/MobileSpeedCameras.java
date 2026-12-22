package org.ungoogled.ui;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Point;
import android.graphics.PointF;
import android.graphics.Rect;
import android.graphics.RectF;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.hardware.TriggerEvent;
import android.hardware.TriggerEventListener;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * Live user-reported mobile speed cameras, enforcement trailers, semi-stationary radars, and
 * multi-source speed enforcement (Blitzer.de live API + OpenStreetMap Overpass + Waze IPC bridge),
 * upgraded in v3 with:
 *  1) Regional ~32 km Blitzer.de scan + automatic 2-stage type=1000 cluster centroid drill-down
 *     so 100% of mobile traps and multi-day parked enforcement trailers in Blitzer.de Pro are resolved.
 *  2) Cold-start & mid-session lifecycle bootstrap via ActivityThread.currentApplication() and
 *     WindowManagerGlobal root-window inspection (fixes attachBaseContext null-Application deadlock).
 *  3) Indoor / Play Services / GmsCore location support ("fused" + network + passive + GPS) with
 *     seamless fallback to Google Maps' live camera viewport coordinates when GPS has no fix.
 *  4) Selectable multi-source fusion (Blitzer.de Mobile+Trailers, Blitzer.de + Fixed/Section,
 *     and Blitzer.de + OpenStreetMap Overpass + Waze Bridge), route-locked navigation HUD, and
 *     60fps main-map Radar Spotlight.
 */
public final class MobileSpeedCameras {
    private MobileSpeedCameras() {}

    public static final String KEY_ON = "mobile_speed_cameras_api";
    public static final String KEY_MAP = "mobile_speed_cameras_map";
    public static final String KEY_MAP_BUTTON = "mobile_speed_cameras_map_btn";
    public static final String KEY_NAV = "mobile_speed_cameras_nav";
    public static final String KEY_FILTER_REDLIGHT = "mobile_speed_cameras_filter_redlight";
    public static final String KEY_PROFILE = "mobile_speed_cameras_profile";
    public static final String KEY_MIN_CONFIRMS = "mobile_speed_cameras_min_confirms";
    public static final String KEY_POLICE = "mobile_speed_cameras_police";
    public static final String KEY_SOURCES = "mobile_speed_cameras_sources";
    public static final String KEY_DEBUG_HUD = "mobile_speed_cameras_debug_hud";
    public static final String KEY_MOBILE_SOUND = "mobile_speed_cameras_sound";
    public static final String KEY_WATCHER = "mobile_speed_cameras_watcher";
    public static final String KEY_AA_ALERTS = "mobile_speed_cameras_aa_alerts";
    public static final String KEY_BATTERY_SAVER = "mobile_speed_cameras_battery_saver";
    public static final String KEY_RENDER_MODE = "mobile_speed_cameras_render_mode";
    public static final String KEY_MARKER_SIZE = "mobile_speed_cameras_marker_size";
    public static final String KEY_ICON_STYLE = "mobile_speed_cameras_icon_style";

    /** Map marker rendering styles: native Google Maps GL location markers vs classic 2D overlay badges. */
    public static final int RENDER_NATIVE = 0;
    public static final int RENDER_OVERLAY = 1;

    public static final String[] RENDER_MODE_LABELS = {
            "Native map markers (recommended)",
            "Overlay badges (classic)",
    };

    /** Marker size & label density presets (applies to native label footprint and overlay badge scale). */
    public static final int MARKER_SIZE_MINIMAL = 0;
    public static final int MARKER_SIZE_COMPACT = 1;
    public static final int MARKER_SIZE_STANDARD = 2;
    public static final int MARKER_SIZE_LARGE = 3;

    public static final String[] MARKER_SIZE_LABELS = {
            "Minimal · Icon only (small)",
            "Compact · Speed limit only",
            "Standard · Bold speed & type",
            "Large · Full callout (big)",
    };

    /** Four varied, high-contrast native map pin icon sets. */
    public static final int ICON_STYLE_BOLD = 0;
    public static final int ICON_STYLE_ALERT = 1;
    public static final int ICON_STYLE_CLASSIC = 2;
    public static final int ICON_STYLE_MINIMAL = 3;

    public static final String[] ICON_STYLE_LABELS = {
            "Color signs (recommended) · \uD83D\uDD34 \uD83D\uDFE7 \uD83D\uDED1 \uD83D\uDFE1 \uD83D\uDD35 \u26D4",
            "Sirens & flashes · \uD83D\uDEA8 \uD83D\uDCA5 \uD83D\uDEA6 \u26A1 \uD83D\uDE94 \u2757",
            "Cameras & vehicles · \uD83D\uDCF8 \uD83D\uDE9A \uD83D\uDEA6 \u23F1\uFE0F \uD83D\uDC6E \uD83D\uDCF7",
            "Minimal hazard marks · \u2757 \u26A0\uFE0F \uD83D\uDD3A \uD83D\uDCCF \uD83D\uDEE1\uFE0F \u274C",
    };

    /** Per-category icon slots shared with fixed cameras and Flock plate readers. */
    static final int ICON_SLOT_MOBILE = 0;
    static final int ICON_SLOT_TRAILER = 1;
    static final int ICON_SLOT_REDLIGHT = 2;
    static final int ICON_SLOT_DISTANCE = 3;
    static final int ICON_SLOT_POLICE = 4;
    static final int ICON_SLOT_FIXED = 5;
    static final int ICON_SLOT_FLOCK = 6;
    static final int ICON_SLOT_STOP = 7;

    private static final float[] OVERLAY_MARKER_SCALES = {0.78f, 0.90f, 1.00f, 1.30f};

    private static final double WATCHER_MIN_LOOKAHEAD_M = 380.0;
    private static final double WATCHER_MAX_LOOKAHEAD_M = 1050.0;

    /** Wide-spread polling profiles: Balanced (default), Frequent, Relaxed, Minimal. */
    public static final int PROFILE_BALANCED = 0;
    public static final int PROFILE_FREQUENT = 1;
    public static final int PROFILE_RELAXED = 2;
    public static final int PROFILE_MINIMAL = 3;

    public static final String[] PROFILE_LABELS = {
            "Balanced · 2 min in nav, 5 min on map",
            "Frequent · 30 s in nav, 90 s on map",
            "Relaxed · 5 min in nav, 15 min on map",
            "Minimal · 10 min in nav, 30 min on map",
    };

    /** Selectable camera data source modes. */
    public static final int SOURCE_BLITZER_MOBILE = 0;
    public static final int SOURCE_BLITZER_ALL = 1;
    public static final int SOURCE_MULTI_FUSION = 2;

    public static final String[] SOURCE_LABELS = {
            "Blitzer.de · Mobile & trailers",
            "Blitzer.de · Mobile, trailers & fixed",
            "All sources · Blitzer.de, OpenStreetMap & Waze",
    };

    public static final String[] CONFIRM_LABELS = {
            "All reports (0+ confirmations)",
            "Confirmed reports (1+)",
            "High confidence only (3+)",
    };
    private static final int[] CONFIRM_THRESHOLDS = {0, 1, 3};

    /** Normalized enforcement camera kinds. */
    static final int KIND_MOBILE_SPEED = 1;
    static final int KIND_TRAILER = 2;
    static final int KIND_MOBILE_REDLIGHT = 3;
    static final int KIND_MOBILE_DISTANCE = 4;
    static final int KIND_POLICE = 5;
    static final int KIND_FIXED_SPEED = 6;

    /** Proven source origins so box-eviction only evicts stale Blitzer items. */
    static final int ORIGIN_BLITZER = 0;
    static final int ORIGIN_OSM = 1;
    static final int ORIGIN_WAZE = 2;

    private static final String FUSED_PROVIDER_NAME = "fused";

    private static final int MAX_NORMAL_PINS = 400;
    private static final int MAX_NAV_PINS = 36;
    private static final int MAX_CACHED_CAMERAS = 1600;
    private static final int MAX_COVERED_REGIONS = 36;
    private static final long CACHE_RETENTION_MS = 4L * 60 * 60 * 1000L; // 4h memory retention across regions
    private static final long MIN_WARM_CACHE_MS = 45L * 60 * 1000L;      // 45m warm disk cache across restarts
    private static final long MIN_MAP_REGION_TTL_MS = 15L * 60 * 1000L;  // 15m aggressive regional cache on main map
    private static final long GPS_FRESH_NS = 45_000_000_000L;
    private static final long GPS_FRESH_NAV_NS = 2_000_000_000L;
    private static final double DEDUPE_METERS = 55.0;

    /**
     * Regional overview box (~31 km x 33 km, matching Blitzer.de Pro's regional feed) plus
     * tight unclustered drill-down boxes (L1: ~8.4 km, L2: ~3.2 km) to unpack every type=1000 cluster.
     */
    private static final double REGIONAL_HALF_LAT = 0.140;
    private static final double REGIONAL_MAX_HALF_LNG = 0.240;
    private static final double DRILL_L1_HALF_LAT = 0.038;
    private static final double DRILL_L1_MAX_HALF_LNG = 0.062;
    private static final double DRILL_L2_HALF_LAT = 0.015;
    private static final double DRILL_L2_MAX_HALF_LNG = 0.024;
    private static final int MAX_L1_CLUSTER_DRILLS = 12;
    private static final int MAX_L2_CLUSTER_DRILLS = 6;

    private static final String BLITZER_BASE = "https://www.blitzer.de";
    private static final String[] OVERPASS_SERVERS = {
            "https://lz4.overpass-api.de/api/interpreter",
            "https://z.overpass-api.de/api/interpreter",
            "https://overpass.private.coffee/api/interpreter",
            "https://overpass-api.de/api/interpreter",
    };

    private static volatile long blitzerRestUntilMs;
    private static final long REST_ERR_MS = 45_000L;
    private static final long REST_RATE_MS = 180_000L;
    private static final String USER_AGENT =
            "Mozilla/5.0 (Linux; Android 16) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/135.0.0.0 Mobile Safari/537.36";
    private static final String REFERER = "https://www.blitzer.de/karte/";
    private static final String OSM_AGENT = "Ungoogled-Maps-speed-cameras/1.0";
    private static final String CACHE_FILE = "mobile_cameras_cache_v3.json";

    static final class MobileCamera {
        final String id;
        final double lat, lng;
        final int kind;
        final String vmax;
        final int speedLimitKmh;
        final String street;
        final int confirmations;
        final long createdAtMs;
        final long confirmedAtMs;
        final String infoNote;
        final int origin;
        final long fetchedWallMs;
        final String badgeGlyph;

        MobileCamera(String id, double lat, double lng, int kind, String vmax, int speedLimitKmh,
                     String street, int confirmations, long createdAtMs, long confirmedAtMs,
                     String infoNote, int origin, long fetchedWallMs) {
            this.id = id;
            this.lat = lat;
            this.lng = lng;
            this.kind = kind;
            this.vmax = vmax;
            this.speedLimitKmh = speedLimitKmh;
            this.street = street;
            this.confirmations = confirmations;
            this.createdAtMs = createdAtMs;
            this.confirmedAtMs = confirmedAtMs;
            this.infoNote = infoNote;
            this.origin = origin;
            this.fetchedWallMs = fetchedWallMs;
            this.badgeGlyph = computeBadgeGlyph(vmax, kind);
        }

        private static String computeBadgeGlyph(String vmax, int kind) {
            if (vmax != null && !vmax.isEmpty()) {
                int start = -1, end = -1;
                for (int i = 0; i < vmax.length(); i++) {
                    char ch = vmax.charAt(i);
                    if (ch >= '0' && ch <= '9') {
                        if (start < 0) start = i;
                        end = i + 1;
                    } else if (start >= 0) {
                        break;
                    }
                }
                if (start >= 0) return vmax.substring(start, end);
            }
            switch (kind) {
                case KIND_TRAILER: return "TRL";
                case KIND_MOBILE_REDLIGHT: return "RL";
                case KIND_MOBILE_DISTANCE: return "DST";
                case KIND_POLICE: return "POL";
                case KIND_FIXED_SPEED: return "FIX";
                default: return "CAM";
            }
        }
    }

    static final class MapViewport {
        final double lat, lng;
        final float zoom, bearing, tilt;
        final int widthPx, heightPx;
        final float density;
        final boolean isLiveCamera;
        final String source;

        MapViewport(double lat, double lng, float zoom, float bearing, int widthPx, int heightPx, float density) {
            this(lat, lng, zoom, bearing, 0f, widthPx, heightPx, density, true, "");
        }

        MapViewport(double lat, double lng, float zoom, float bearing, int widthPx, int heightPx,
                    float density, boolean isLiveCamera) {
            this(lat, lng, zoom, bearing, 0f, widthPx, heightPx, density, isLiveCamera, "");
        }

        MapViewport(double lat, double lng, float zoom, float bearing, float tilt,
                    int widthPx, int heightPx, float density, boolean isLiveCamera) {
            this(lat, lng, zoom, bearing, tilt, widthPx, heightPx, density, isLiveCamera, "");
        }

        MapViewport(double lat, double lng, float zoom, float bearing, float tilt,
                    int widthPx, int heightPx, float density, boolean isLiveCamera, String source) {
            this.lat = lat;
            this.lng = lng;
            this.zoom = zoom;
            this.bearing = bearing;
            this.tilt = tilt;
            this.widthPx = widthPx;
            this.heightPx = heightPx;
            this.density = density;
            this.isLiveCamera = isLiveCamera;
            this.source = source != null ? source : "";
        }
    }

    static final class NavRoadMarker {
        final MobileCamera cam;
        final double distM;
        final boolean isPrimaryAlert;
        final boolean onRoute;

        NavRoadMarker(MobileCamera cam, double distM, boolean isPrimaryAlert) {
            this(cam, distM, isPrimaryAlert, true);
        }

        NavRoadMarker(MobileCamera cam, double distM, boolean isPrimaryAlert, boolean onRoute) {
            this.cam = cam;
            this.distM = distM;
            this.isPrimaryAlert = isPrimaryAlert;
            this.onRoute = onRoute;
        }
    }

    private static final class ClusterPoint {
        final double lat, lng;
        final int count;

        ClusterPoint(double lat, double lng, int count) {
            this.lat = lat;
            this.lng = lng;
            this.count = count;
        }
    }

    private static final class AtudoParseResult {
        final List<MobileCamera> cameras;
        final List<ClusterPoint> clusters;
        final boolean poisNull;

        AtudoParseResult(List<MobileCamera> cameras, List<ClusterPoint> clusters, boolean poisNull) {
            this.cameras = cameras;
            this.clusters = clusters;
            this.poisNull = poisNull;
        }
    }

    static final class FetchedRegion {
        final double centerLat, centerLng;
        final double halfLat, halfLng;
        final long fetchedElapsed;
        final long fetchedWallMs;

        FetchedRegion(double centerLat, double centerLng, double halfLat, double halfLng,
                      long fetchedElapsed, long fetchedWallMs) {
            this.centerLat = centerLat;
            this.centerLng = centerLng;
            this.halfLat = halfLat;
            this.halfLng = halfLng;
            this.fetchedElapsed = fetchedElapsed;
            this.fetchedWallMs = fetchedWallMs;
        }
    }

    static volatile boolean ON, MAP, MAP_BUTTON, NAV, FILTER_REDLIGHT, POLICE, DEBUG_HUD, WATCHER, AA_ALERTS, BATTERY_SAVER;
    static volatile int PROFILE = PROFILE_BALANCED;
    static volatile int MIN_CONFIRMS_IDX = 0;
    static volatile int SOURCE_MODE = SOURCE_BLITZER_MOBILE;
    static volatile int MOBILE_SOUND = Chime.SOUND_BLITZER_BEEP;
    static volatile int RENDER_MODE = RENDER_NATIVE;
    static volatile int MARKER_SIZE = MARKER_SIZE_STANDARD;
    static volatile int ICON_STYLE = ICON_STYLE_BOLD;

    private static volatile List<MobileCamera> cached = Collections.emptyList();
    private static volatile List<FetchedRegion> coveredRegions = Collections.emptyList();
    private static volatile double fetchedLat = Double.NaN, fetchedLng = Double.NaN;
    private static volatile double fetchedHalfLat, fetchedHalfLng;
    private static volatile double spotlightFocusLat = Double.NaN, spotlightFocusLng = Double.NaN;
    static volatile double lastScannedCenterLat = Double.NaN, lastScannedCenterLng = Double.NaN;
    static volatile double lastScannedHalfLat = 0.0, lastScannedHalfLng = 0.0;
    private static volatile long fetchedAtElapsed;
    private static volatile long fetchedAtWall;
    private static volatile String lastHost = "blitzer.de";
    private static volatile String lastError;
    private static volatile String lastCoordSource = "";
    private static volatile String lastCorridorDigest = "";
    private static volatile String lastMapPinDigest = "";
    private static volatile List<Object> memoizedMapItems = Collections.emptyList();
    private static volatile List<MobileCamera> memoizedMapCameras = Collections.emptyList();
    private static volatile String memoizedMapItemsKey = "";
    private static volatile List<MobileCamera> memoizedSpotlightCams = Collections.emptyList();
    private static volatile String memoizedSpotlightKey = "";
    private static volatile long mapAnchorEpoch = 1L;
    private static volatile long lastLocationPollCheckElapsed = 0L;
    private static volatile boolean hasScannedInSession = false;

    static boolean hasScannedInSession() {
        return hasScannedInSession;
    }
    private static volatile boolean busy;
    private static volatile boolean pendingForcePoll;
    private static volatile boolean diskLoaded;
    private static volatile long retryAtElapsed;
    private static int failures;

    private static volatile long lastOsmFetchWallMs;
    private static volatile double lastOsmLat = Double.NaN, lastOsmLng = Double.NaN;
    private static volatile List<MobileCamera> directOsmCached = Collections.emptyList();

    private static final Map<String, Long> audioAlerted = new HashMap<>();
    private static final Map<String, Long> watcherAlerted = new ConcurrentHashMap<>();
    private static final Map<String, ApproachState> approaches = new HashMap<>();

    private static volatile MobileCamera watcherWakeCam;
    private static volatile double watcherWakeDistM;
    private static volatile double watcherWakeLookaheadM = 720.0;
    private static volatile long watcherWakeElapsed;
    private static volatile String watcherWakeReason = "";
    private static volatile long watcherLastTriggerElapsed;
    private static volatile long lastFastDriveElapsed;

    // Recent GPS driving breadcrumbs (zero-allocation ring) + cached OSM drivable road-network tile
    private static final int DRIVE_TRACK_CAP = 14;
    private static final TrackFix[] driveTrack = new TrackFix[DRIVE_TRACK_CAP];
    private static int driveTrackHead = 0;
    private static int driveTrackCount = 0;
    private static volatile RoadTile cachedRoadTile;
    private static volatile boolean roadTileBusy = false;
    private static volatile long lastRoadTileAttemptElapsed = 0L;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService NET = Executors.newSingleThreadExecutor(new WorkerThreadFactory());
    private static final ExecutorService ROAD_NET = Executors.newSingleThreadExecutor(new RoadThreadFactory());

    private static volatile Location lastLocation;
    private static Location previousFix;
    private static float currentHeading = Float.NaN;
    private static float currentSpeedMs = 0f;
    private static double smoothedYawRateDegPerSec = 0.0;
    private static float prevHeadingForYaw = Float.NaN;
    private static long prevHeadingNanos = 0L;
    private static volatile long lastLocatedElapsed = 0L;

    private static final int LISTEN_OFF = 0;
    private static final int LISTEN_FG_MAP = 1;
    private static final int LISTEN_FG_WATCHER = 2;
    private static final int LISTEN_NAV = 3;
    private static final int LISTEN_BG_WATCHER_ACTIVE = 4;
    private static final int LISTEN_BG_WATCHER_CRUISE = 5;
    private static final int LISTEN_BG_WATCHER_SLEEP = 6;

    private static final long WATCHER_STATIONARY_SLEEP_MS = 150_000L; // 2.5 min parked -> GNSS off
    private static final long WATCHER_AUTO_STOP_MS = 25 * 60 * 1000L; // 25 min parked in Battery saver -> auto-stop Watcher
    private static final double WATCHER_NEAR_TRAP_RADIUS_M = 2_500.0;

    private static long lastCorridorCheckElapsed;
    private static double lastDrawnLat = Double.NaN, lastDrawnLng = Double.NaN;
    private static volatile boolean navigating;
    private static boolean listening, tracking;
    private static volatile int listenMode = LISTEN_OFF;
    private static volatile boolean listenBatterySaver = false;
    private static volatile boolean watcherSleeping = false;
    private static volatile boolean watcherNearTrap = true;
    private static double watcherAnchorLat = Double.NaN, watcherAnchorLng = Double.NaN;
    private static long watcherAnchorElapsed = 0L;
    private static long lastNearTrapCheckElapsed = 0L;
    private static volatile boolean sigMotionArmed = false;
    private static final SignificantMotionListener SIG_MOTION = new SignificantMotionListener();
    private static final WatcherWakeRunnable WATCHER_WAKE_RUNNABLE = new WatcherWakeRunnable();
    private static int resumed;

    // Active navigation HUD tracking (audio cooldown is kept strictly separate in audioAlerted)
    private static MobileCamera activeWarnCam;
    private static double activeWarnMinDistM = Double.MAX_VALUE;
    private static double activeWarnLastDistM = 0.0;
    private static long activeWarnLastDistElapsed = 0L;
    private static double activeWarnRailScaleM = 1000.0;
    private static boolean activeWarnApproaching = true;
    private static boolean activeWarnOnRouteLock = false;
    private static long activeWarnPassedAtElapsed = 0L;
    private static int activeWarnOffRouteTicks = 0;
    private static double activeWarnJumpDistM = Double.NaN;
    private static int activeWarnJumpStreak = 0;
    private static String preemptCandId = "";
    private static int preemptCandStreak = 0;
    private static volatile String activeNavAlertCamId = "";
    private static volatile String activeWarnReason = "";
    private static String smoothedReturnCamId = "";
    private static double lastReturnedSmoothedDistM = 0.0;

    // Directions route polylines captured via Steer.response
    private static volatile List<RouteGeometry> candidateRoutes = Collections.emptyList();
    private static volatile boolean candidateRoutesFromSession = false;
    private static volatile long candidateRoutesUpdatedElapsed = 0L;
    private static int lockedRouteIdx = -1;
    private static double lockedRouteAlongM = 0.0;
    private static int routeLostStreak = 0;
    private static int routeSwitchCandIdx = -1;
    private static int routeSwitchStreak = 0;

    // Authoritative Google Maps navigation progress forwarded from PowerSaving.toNextStep
    private static volatile boolean navGoogleOnRoute = true;
    private static volatile long navGoogleProgressAtElapsed = 0L;
    private static volatile int navMetersToNextStep = -1;

    // Live Google Maps camera reader:
    //  1. Authoritative: Lblyw;->d (Optional<bjow> refreshed from nativeGetCameraAnimatedPosition) +
    //     Laoqa; screen RectF -> LatLngBounds converter + main-map camera getter.
    //  2. Fallback: 4-slot ring buffer fed by post-iput CameraPosition (Lbjow;-><init>).
    private static final Object[] recentCamPositions = new Object[4];
    private static final long[] recentCamWrittenElapsed = new long[4];
    private static volatile int recentCamWriteIdx = 0;
    private static volatile Object latestVerifiedCamPos = null;
    private static volatile boolean initialCamPollScheduled = false;
    private static volatile double lastLiveCamLat = Double.NaN, lastLiveCamLng = Double.NaN;
    private static volatile float lastLiveCamZoom = Float.NaN, lastLiveCamBearing = 0f, lastLiveCamTilt = 0f;
    private static volatile long lastLiveCamAtElapsed = 0L;
    private static volatile long navEndedAtElapsed = 0L;

    private static volatile WeakReference<Object> sharedCameraRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> cameraReaderRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> boundsConverterRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> mapCameraRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> verifiedMapCameraRef = new WeakReference<>(null);
    private static final int MAX_CAM_SLOTS = 12;
    private static final WeakReference<?>[] camSlotRefs = new WeakReference<?>[MAX_CAM_SLOTS];
    private static final long[] camSlotElapsed = new long[MAX_CAM_SLOTS];
    private static final boolean[] camSlotNav = new boolean[MAX_CAM_SLOTS];
    private static final boolean[] camSlotFromAoqa = new boolean[MAX_CAM_SLOTS];
    private static final boolean[] camSlotActuallyMoved = new boolean[MAX_CAM_SLOTS];
    private static final long[] camSlotChangedElapsed = new long[MAX_CAM_SLOTS];
    private static final double[] camSlotLastLat = new double[MAX_CAM_SLOTS];
    private static final double[] camSlotLastLng = new double[MAX_CAM_SLOTS];
    private static final float[] camSlotLastZoom = new float[MAX_CAM_SLOTS];
    private static final float[] camSlotLastBearing = new float[MAX_CAM_SLOTS];
    private static final float[] camSlotLastTilt = new float[MAX_CAM_SLOTS];
    private static final ConcurrentHashMap<Class<?>, Method> mapCamPosMethods = new ConcurrentHashMap<>();

    private static volatile long lastSlotPollElapsed = 0L;
    private static volatile double readerLastLat = Double.NaN, readerLastLng = Double.NaN;
    private static volatile float readerLastZoom = Float.NaN, readerLastBearing = 0f, readerLastTilt = 0f;
    private static volatile long readerChangedElapsed = 0L;
    private static volatile long bestCamSlotChangedElapsed = 0L;
    private static volatile long bestGenuineSlotMovedElapsed = 0L;
    private static volatile long lastRecentCamChangedElapsed = 0L;
    private static volatile float lastMeasuredScaleRatio = 1.0f;
    private static volatile double recentLastLat = Double.NaN, recentLastLng = Double.NaN;
    private static volatile float recentLastZoom = Float.NaN, recentLastBearing = 0f, recentLastTilt = 0f;

    private static volatile Object synthesizedBoundsConverter = null;
    private static volatile boolean boundsConverterInitTried = false;
    private static volatile boolean synthesizedBoundsBroken = false;
    private static Method boundsRectMethod;
    private static Field boundsSwField, boundsNeField;
    private static Field boundsLatField, boundsLngField;

    private static boolean nativeGtsCoordInitTried = false;
    private static Class<?> nativeGtsLatLngClass;
    private static Constructor<?> nativeGtsLatLngCtor;
    private static Method nativeGtsLatLngFactory;
    private static Class<?> nativeGtsPointClass;
    private static Constructor<?> nativeGtsPointCtor;
    private static Method nativeGtsPointFactory;
    private static String nativeGtsMethodName = "";
    private static final ConcurrentHashMap<Class<?>, Method> nativeGtsMethodsByClass = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, List<Method>> nativeGtsAllMethodsByClass = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Boolean> nativeGtsClassMisses = new ConcurrentHashMap<>();
    private static volatile int nativeGtsOffsetX = 0;
    private static volatile int nativeGtsOffsetY = 0;
    private static volatile int nativeGtsVerifiedCamHash = 0;

    private static boolean nativeStgInitTried = false;
    private static String nativeStgMethodName = "";
    private static final ConcurrentHashMap<Class<?>, List<Method>> nativeStgMethodsByClass = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Boolean> nativeStgClassMisses = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Method> mapCamBoundsMethods = new ConcurrentHashMap<>();

    // Cached 3D planar projective homography from 4+1 verified Laoqa screen probes
    private static final double[] cachedHomParams = new double[11];
    private static boolean cachedHomValid = false;
    private static int cachedHomCamHash = 0;
    private static int cachedHomW = 0, cachedHomH = 0;
    private static double cachedHomLat = Double.NaN, cachedHomLng = Double.NaN;
    private static float cachedHomZoom = Float.NaN, cachedHomBearing = 0f, cachedHomTilt = 0f;
    private static long cachedHomElapsed = 0L;
    private static volatile float navPivotYFrac = 0.72f;

    // Debug / Test Live Navigation View simulator & projection telemetry
    static volatile boolean debugNavActive = false;
    private static volatile boolean pendingStartDebugNav = false;
    private static volatile boolean debugNavPaused = false;
    private static volatile int debugNavScenarioIdx = 0; // 0=nearest real/synth 50, 1=synth 50 mobile, 2=synth 70 trailer, 3=synth 100 fixed
    private static volatile double debugStartLat = Double.NaN, debugStartLng = Double.NaN;
    private static volatile double debugUserLat = Double.NaN, debugUserLng = Double.NaN;
    private static volatile float debugHeadingDeg = 28f;
    private static volatile float debugSpeedKmh = 72f;
    private static volatile double debugRemainingM = 740.0;
    private static volatile double debugInitialDistM = 740.0;
    private static volatile long debugLastStepMs = 0L;
    private static volatile long debugNavStartedElapsed = 0L;
    private static volatile boolean debugPassedShown = false;
    private static volatile MobileCamera debugPrimaryCam = null;
    private static volatile MobileCamera debugSecondaryCam = null;

    private static volatile String diagActiveTier = "";
    private static volatile String diagVpSrc = "";
    private static volatile float diagPivotX = 0f, diagPivotY = 0f;
    private static volatile long diagLastLogMs = 0L;

    private static boolean camIntrospected;
    private static Field camReaderField;      // blyz.x
    private static Field camOptionalField;    // blyw.d
    private static Method optIsPresentMethod;
    private static Method optGetMethod;
    private static Field posZoomField;        // bjow.q
    private static Field posBearingField;
    private static Field posTiltField;
    private static Field posTargetField;
    private static Method posTargetMethod;

    private static final int TARGET_NONE = 0;
    private static final int TARGET_LATLNG_FIELDS = 1;
    private static final int TARGET_POINT_METHODS = 2;
    private static final int TARGET_NESTED_METHOD_LATLNG = 3;
    private static final int TARGET_NESTED_METHOD_POINT = 4;
    private static final int TARGET_NESTED_FIELD_LATLNG = 5;
    private static final int TARGET_NESTED_FIELD_POINT = 6;
    private static final int TARGET_TOSTRING = 7;
    private static int targetMode = TARGET_NONE;
    private static Method pointLatMethod, pointLngMethod;
    private static Field latLngLatField, latLngLngField;
    private static Method nestedUnwrapMethod;
    private static Field nestedUnwrapField;

    // Place Sheet ($placeType / PlacemarkPlaceSummaryViewModel / PlaceSheetHeader) resolution state
    private static volatile WeakReference<Object> lastPlaceObjRef = new WeakReference<>(null);
    private static volatile MobileCamera lastPlaceCam = null;
    private static volatile long lastPlaceLookupElapsed = 0L;
    private static Method placePosGetter;
    private static Method placeFidGetter;
    private static boolean placeMethodsBound = false;

    // ---- bytecode patch hooks ----------------------------------------------------------

    /** Rewritten at patch time by MobileSpeedCamerasPatch.kt with discovered bjow & place field/method names. */
    public static String cameraSpec() {
        return "";
    }

    /**
     * Called from SaveButtonIconFingerprint stateClass.<init> when a Place Sheet is opened on the map.
     */
    public static void onPlaceSheetShown(Object place) {
        if (!ON || place == null) return;
        try {
            MobileCamera cam = matchCameraForPlaceObject(place);
            if (cam != null) {
                MobileCameraOverlay.onPlaceSheetUpdated();
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Called at entry of $placeType getters, PlacemarkPlaceSummaryViewModel, and PlaceSheetHeader methods.
     */
    public static void onPlaceRead(Object place) {
        if (!ON || place == null) return;
        try {
            Object prev = lastPlaceObjRef.get();
            if (prev == place && (SystemClock.elapsedRealtime() - lastPlaceLookupElapsed) < 4_000L) {
                return;
            }
            matchCameraForPlaceObject(place);
        } catch (Throwable ignored) {}
    }

    /**
     * Called at RETURN_OBJECT of $placeType->nameGetter()Ljava/lang/String;.
     * Replaces raw DMS/decimal coordinates or dropped-pin names with the exact camera type,
     * speed limit, and confirmation count.
     */
    public static String resolvePlaceName(String original) {
        if (!ON) return original;
        try {
            if (original != null && !original.isEmpty()) {
                MobileCamera byCoord = matchCameraForCoordinateText(original);
                if (byCoord != null) {
                    lastPlaceCam = byCoord;
                    lastPlaceLookupElapsed = SystemClock.elapsedRealtime();
                    return label(byCoord);
                }
            }
            MobileCamera active = activePlaceSheetCamera();
            if (active != null && (original == null || original.trim().isEmpty()
                    || isCoordinateOrGenericPinTitle(original)
                    || isShortNativePinTitle(original, active))) {
                return label(active);
            }
        } catch (Throwable ignored) {}
        return original;
    }

    private static boolean isShortNativePinTitle(String original, MobileCamera cam) {
        if (original == null || cam == null) return false;
        String t = original.trim();
        if (t.isEmpty()) return true;
        if (t.length() <= 34) {
            if (!cam.vmax.isEmpty() && (t.startsWith(cam.vmax) || t.equals(cam.badgeGlyph))) return true;
            if (t.startsWith("\uD83D\uDEA8") || t.startsWith("\u26A0")) return true;
            String low = t.toLowerCase(Locale.ROOT);
            if (low.contains("km/h") || low.contains("mobile") || low.contains("fixed")
                    || low.contains("trailer") || low.contains("red light") || low.contains("distance")
                    || low.contains("police") || low.contains("on route") || low.contains("blitzer")
                    || low.endsWith("cam")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Called at RETURN_OBJECT of $placeType->categoryGetter() and PlacemarkPlaceSummaryViewModel.categoryHelper().
     * Supplies the street, confirmation count, and report age when the Place Sheet category is coordinates or generic pin text.
     */
    public static String resolvePlaceCategory(String original) {
        if (!ON || original == null || original.isEmpty()) return original;
        try {
            MobileCamera byCoord = matchCameraForCoordinateText(original);
            if (byCoord != null) {
                lastPlaceCam = byCoord;
                lastPlaceLookupElapsed = SystemClock.elapsedRealtime();
                return subtitle(byCoord, System.currentTimeMillis());
            }
            MobileCamera active = activePlaceSheetCamera();
            if (active != null && isCoordinateOrGenericPinTitle(original)) {
                return subtitle(active, System.currentTimeMillis());
            }
        } catch (Throwable ignored) {}
        return original;
    }

    /**
     * Kept for ABI compatibility with patch bytecode helpers.
     */
    public static String resolvePlaceString(String original) {
        if (!ON || original == null || original.isEmpty()) return original;
        try {
            MobileCamera byCoord = matchCameraForCoordinateText(original);
            if (byCoord != null) {
                lastPlaceCam = byCoord;
                lastPlaceLookupElapsed = SystemClock.elapsedRealtime();
                return label(byCoord);
            }
            MobileCamera active = activePlaceSheetCamera();
            if (active != null && isCoordinateOrGenericPinTitle(original)) {
                return label(active);
            }
        } catch (Throwable ignored) {}
        return original;
    }

    static MobileCamera activePlaceSheetCamera() {
        MobileCamera cam = lastPlaceCam;
        if (cam != null && (SystemClock.elapsedRealtime() - lastPlaceLookupElapsed) <= 15_000L) {
            return cam;
        }
        return null;
    }

    private static boolean hasLatLngDoubleFields(Class<?> c) {
        if (c == null || c.isPrimitive() || c == String.class) return false;
        try {
            Field fa = findDeclaredFieldRecursive(c, "a");
            Field fb = findDeclaredFieldRecursive(c, "b");
            return fa != null && fb != null && fa.getType() == double.class && fb.getType() == double.class;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static synchronized void bindPlaceMethodsIfNeeded(Class<?> placeCls) {
        if (placeMethodsBound && placePosGetter != null && placePosGetter.getDeclaringClass() == placeCls) {
            return;
        }
        try {
            String spec = cameraSpec();
            String pmName = parseSpecValue(spec, "pm");
            String fmName = parseSpecValue(spec, "fm");

            if (!pmName.isEmpty()) {
                placePosGetter = findNoArgMethodRecursive(placeCls, pmName);
            }
            if (!fmName.isEmpty()) {
                placeFidGetter = findNoArgMethodRecursive(placeCls, fmName);
            }
            if (placePosGetter == null) {
                for (Method m : placeCls.getDeclaredMethods()) {
                    if (java.lang.reflect.Modifier.isStatic(m.getModifiers()) || m.getParameterTypes().length != 0) continue;
                    Class<?> rtCls = m.getReturnType();
                    String rt = rtCls.getName();
                    if ("bjaw".equals(rt) || "bjbd".equals(rt) || hasLatLngDoubleFields(rtCls)) {
                        m.setAccessible(true);
                        placePosGetter = m;
                        break;
                    }
                }
            }
        } catch (Throwable ignored) {}
        placeMethodsBound = true;
    }

    private static MobileCamera matchCameraForPlaceObject(Object place) {
        if (place == null) return null;
        try {
            Class<?> cls = place.getClass();
            bindPlaceMethodsIfNeeded(cls);

            Object posObj = null;
            if (placePosGetter != null) {
                try { posObj = placePosGetter.invoke(place); } catch (Throwable ignored) {}
            }
            if (posObj == null) return null;

            double[] latLng = extractLatLngFromAnyObject(posObj);
            if (latLng == null || !isValidNonZeroLatLng(latLng[0], latLng[1])) return null;

            boolean isCoordFeatureId = true;
            if (placeFidGetter != null) {
                try {
                    Object fidObj = placeFidGetter.invoke(place);
                    if (fidObj != null) {
                        String fidStr = fidObj.toString();
                        isCoordFeatureId = (fidStr == null || fidStr.isEmpty() || "0x0:0x0".equals(fidStr));
                    }
                } catch (Throwable ignored) {}
            }

            double maxRadiusM = isCoordFeatureId ? 75.0 : 28.0;
            MobileCamera cam = findNearestCamera(latLng[0], latLng[1], maxRadiusM);
            lastPlaceObjRef = new WeakReference<>(place);
            lastPlaceCam = cam;
            lastPlaceLookupElapsed = cam != null ? SystemClock.elapsedRealtime() : 0L;
            return cam;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static double[] extractLatLngFromAnyObject(Object obj) {
        if (obj == null) return null;
        try {
            Class<?> tc = obj.getClass();
            Field fa = findDeclaredFieldRecursive(tc, "a");
            Field fb = findDeclaredFieldRecursive(tc, "b");
            if (fa != null && fb != null && fa.getType() == double.class && fb.getType() == double.class) {
                double la = fa.getDouble(obj);
                double lo = fb.getDouble(obj);
                if (isValidNonZeroLatLng(la, lo)) return new double[]{la, lo};
            }
            Method mb = findNoArgDoubleMethod(tc, "b");
            Method md = findNoArgDoubleMethod(tc, "d");
            if (mb != null && md != null) {
                double la = ((Number) mb.invoke(obj)).doubleValue();
                double lo = ((Number) md.invoke(obj)).doubleValue();
                if (isValidNonZeroLatLng(la, lo)) return new double[]{la, lo};
            }
            String s = obj.toString();
            if (s != null && s.indexOf("lat/lng") >= 0) {
                double[] parsed = parseLatLngString(s);
                if (parsed != null && isValidNonZeroLatLng(parsed[0], parsed[1])) return parsed;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    static MobileCamera findNearestCamera(double lat, double lng, double maxDistMeters) {
        if (!isValidNonZeroLatLng(lat, lng)) return null;
        MobileCamera best = null;
        double bestDist = maxDistMeters;

        List<MobileCamera> active = memoizedMapCameras;
        for (int i = 0; i < active.size(); i++) {
            MobileCamera c = active.get(i);
            double d = distMeters(lat, lng, c.lat, c.lng);
            if (d <= bestDist) {
                bestDist = d;
                best = c;
            }
        }
        if (best != null) return best;

        int minConfs = CONFIRM_THRESHOLDS[MIN_CONFIRMS_IDX];
        List<MobileCamera> all = withLiveExternalSources(cached, lat, lng);
        for (int i = 0; i < all.size(); i++) {
            MobileCamera c = all.get(i);
            if (!passesTypeAndConfirmFilter(c, minConfs, FILTER_REDLIGHT, POLICE)) continue;
            double d = distMeters(lat, lng, c.lat, c.lng);
            if (d <= bestDist) {
                bestDist = d;
                best = c;
            }
        }
        return best;
    }

    static boolean isCoordinateOrGenericPinTitle(String s) {
        if (s == null) return false;
        String t = s.trim();
        if (t.isEmpty()) return false;
        if (parseCoordinatesFromText(t) != null) return true;
        String low = t.toLowerCase(Locale.ROOT);
        return "dropped pin".equals(low)
                || "gesetzte markierung".equals(low)
                || "markierung".equals(low)
                || "selected pin".equals(low)
                || "repère placé".equals(low)
                || "chincheta colocada".equals(low)
                || "segnaposto inserito".equals(low);
    }

    /**
     * Checks whether [text] is a DMS or decimal coordinate string (or generic "Dropped pin" /
     * "Gesetzte Markierung" while a speed trap Place Sheet is active) and returns the matching
     * MobileCamera if within 85m.
     */
    static MobileCamera matchCameraForCoordinateText(String text) {
        if (text == null || text.isEmpty()) return null;
        double[] pair = parseCoordinatesFromText(text);
        if (pair != null) {
            double v1 = pair[0], v2 = pair[1];
            double[][] combos = {
                    {v1, v2}, {v1, -v2}, {-v1, v2}, {-v1, -v2},
                    {v2, v1}, {v2, -v1}, {-v2, v1}, {-v2, -v1}
            };
            MobileCamera best = null;
            double bestDist = 85.0;
            for (int i = 0; i < combos.length; i++) {
                double la = combos[i][0], lo = combos[i][1];
                if (!isValidNonZeroLatLng(la, lo)) continue;
                MobileCamera c = findNearestCamera(la, lo, bestDist);
                if (c != null) {
                    double d = distMeters(la, lo, c.lat, c.lng);
                    if (d <= bestDist) {
                        bestDist = d;
                        best = c;
                    }
                }
            }
            if (best != null) return best;

            // If user just tapped a speed trap pin and Google Maps reverse-geocoded/snapped the
            // coordinate within 160m of that trap, still match it!
            MobileCamera active = activePlaceSheetCamera();
            if (active != null) {
                for (int i = 0; i < combos.length; i++) {
                    double la = combos[i][0], lo = combos[i][1];
                    if (isValidNonZeroLatLng(la, lo) && distMeters(la, lo, active.lat, active.lng) <= 160.0) {
                        return active;
                    }
                }
            }
        }
        return null;
    }

    /**
     * Parses locale-agnostic DMS coordinates (e.g. `52°31'12.0"N 13°24'18.0"E`,
     * `52°31'12,0"N 13°24'18,0"O` in German, or `52° 31′ 12,0″ N 13° 24′ 18,0″ O`)
     * or decimal coordinate pairs (e.g. `52.52000, 13.40500`) into unsigned/signed `{v1, v2}`.
     */
    static double[] parseCoordinatesFromText(String text) {
        if (text == null) return null;
        String s = text.trim();
        int len = s.length();
        if (len < 7 || len > 68) return null;

        boolean hasDeg = s.indexOf('\u00B0') >= 0 || s.indexOf('\u02DA') >= 0;
        if (hasDeg) {
            // DMS format: replace comma between digits (e.g. 12,0 -> 12.0) and extract numeric tokens
            double[] nums = new double[8];
            int count = 0;
            int i = 0;
            while (i < len && count < 8) {
                char c = s.charAt(i);
                if ((c >= '0' && c <= '9') || ((c == '-' || c == '+') && i + 1 < len && s.charAt(i + 1) >= '0' && s.charAt(i + 1) <= '9')) {
                    StringBuilder tok = new StringBuilder();
                    if (c == '-' || c == '+') {
                        tok.append(c);
                        i++;
                    }
                    boolean seenDot = false;
                    while (i < len) {
                        char ch = s.charAt(i);
                        if (ch >= '0' && ch <= '9') {
                            tok.append(ch);
                            i++;
                        } else if ((ch == '.' || ch == ',') && !seenDot && i + 1 < len && s.charAt(i + 1) >= '0' && s.charAt(i + 1) <= '9') {
                            tok.append('.');
                            seenDot = true;
                            i++;
                        } else {
                            break;
                        }
                    }
                    try {
                        nums[count++] = Math.abs(Double.parseDouble(tok.toString()));
                    } catch (Throwable ignored) {}
                } else {
                    i++;
                }
            }
            if (count == 6 && nums[1] < 60.0 && nums[2] < 60.0 && nums[4] < 60.0 && nums[5] < 60.0) {
                double v1 = nums[0] + nums[1] / 60.0 + nums[2] / 3600.0;
                double v2 = nums[3] + nums[4] / 60.0 + nums[5] / 3600.0;
                if (v1 <= 90.0 && v2 <= 180.0) return new double[]{v1, v2};
            } else if (count == 4 && nums[1] < 60.0 && nums[3] < 60.0) {
                double v1 = nums[0] + nums[1] / 60.0;
                double v2 = nums[2] + nums[3] / 60.0;
                if (v1 <= 90.0 && v2 <= 180.0) return new double[]{v1, v2};
            } else if (count == 2 && nums[0] <= 90.0 && nums[1] <= 180.0) {
                return new double[]{nums[0], nums[1]};
            }
            return null;
        }

        // Non-DMS decimal pair check: must contain only digits, '.', ',', '-', '+', '(', ')', ';', whitespace, or N/S/E/W/O
        int digitCount = 0;
        int letterCount = 0;
        for (int i = 0; i < len; i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') {
                digitCount++;
            } else if (Character.isLetter(c)) {
                char u = Character.toUpperCase(c);
                if (u != 'N' && u != 'S' && u != 'E' && u != 'W' && u != 'O') {
                    return null;
                }
                letterCount++;
                if (letterCount > 2) return null;
            } else if (c != '.' && c != ',' && c != '-' && c != '+' && c != ' ' && c != '(' && c != ')' && c != ';') {
                return null;
            }
        }
        if (digitCount < 6) return null;

        String cleaned = s.replace('(', ' ').replace(')', ' ')
                .replaceAll("[NSEWOnsewo]", " ").trim();
        String[] parts;
        if (cleaned.indexOf('.') >= 0) {
            parts = cleaned.split("[,;\\s]+");
        } else if (cleaned.indexOf(';') >= 0) {
            parts = cleaned.split(";");
        } else if (cleaned.indexOf(", ") >= 0) {
            parts = cleaned.split(",\\s+");
        } else {
            return null;
        }
        if (parts.length != 2) return null;
        String p0 = parts[0].trim().replace(',', '.');
        String p1 = parts[1].trim().replace(',', '.');
        if (p0.indexOf('.') < 0 || p1.indexOf('.') < 0) return null;
        try {
            double v1 = Double.parseDouble(p0);
            double v2 = Double.parseDouble(p1);
            if (Math.abs(v1) <= 85.2 && Math.abs(v2) <= 180.0) {
                return new double[]{v1, v2};
            }
        } catch (Throwable ignored) {}
        return null;
    }

    /**
     * Called from CameraPosition (Lbjow;-><init>) AFTER all instance fields (q, target, bearing, tilt)
     * have been initialized.
     */
    public static void onCameraPosition(Object camPos) {
        if (camPos == null) return;
        long now = SystemClock.elapsedRealtime();
        int next = (recentCamWriteIdx + 1) & 3;
        recentCamPositions[next] = camPos;
        recentCamWrittenElapsed[next] = now;
        recentCamWriteIdx = next;
        try {
            MapViewport vp = extractViewportFromPos(camPos, 1080, 2200, 2.625f, "bjow");
            if (vp != null) {
                boolean changed = Double.isNaN(recentLastLat)
                        || Math.abs(vp.lat - recentLastLat) > 1.5e-6
                        || Math.abs(vp.lng - recentLastLng) > 1.5e-6
                        || Math.abs(vp.zoom - recentLastZoom) > 0.004f
                        || Math.abs(vp.bearing - recentLastBearing) > 0.15f
                        || Math.abs(vp.tilt - recentLastTilt) > 0.15f;
                if (changed) {
                    recentLastLat = vp.lat;
                    recentLastLng = vp.lng;
                    recentLastZoom = vp.zoom;
                    recentLastBearing = vp.bearing;
                    recentLastTilt = vp.tilt;
                    lastRecentCamChangedElapsed = now;
                    MobileCameraOverlay.notifyCameraActivity();
                }
            }
        } catch (Throwable ignored) {}
        if (ON && fetchedAtElapsed == 0L && !busy && !initialCamPollScheduled) {
            initialCamPollScheduled = true;
            MAIN.postDelayed(INITIAL_CAMERA_POLL, 950L);
        }
    }

    /** Called from SharedCameraControllerImpl.<init> (Lblyz;) after its fields (including x: Lblyw;) are initialized. */
    public static void onSharedCamera(Object controller) {
        if (controller != null) {
            sharedCameraRef = new WeakReference<>(controller);
            try {
                if (camReaderField == null) {
                    String rxName = parseSpecValue(cameraSpec(), "crx");
                    if (rxName.isEmpty()) rxName = "x";
                    Field fx = controller.getClass().getDeclaredField(rxName);
                    fx.setAccessible(true);
                    camReaderField = fx;
                }
                Object r = camReaderField.get(controller);
                if (r != null) {
                    onCameraReader(r);
                }
            } catch (Throwable ignored) {}
            if (ON && fetchedAtElapsed == 0L && !busy && !initialCamPollScheduled) {
                initialCamPollScheduled = true;
                MAIN.postDelayed(INITIAL_CAMERA_POLL, 900L);
            }
        }
    }

    /**
     * Called from Lblyw;-><init> and immediately after every write to Lblyw;->d (Optional<bjow>,
     * refreshed every frame from nativeGetCameraAnimatedPosition).
     */
    public static void onCameraReader(Object reader) {
        if (reader == null) return;
        cameraReaderRef = new WeakReference<>(reader);
        try {
            if (camOptionalField == null) {
                String optName = parseSpecValue(cameraSpec(), "crd");
                if (optName.isEmpty()) optName = "d";
                Field fd = reader.getClass().getDeclaredField(optName);
                fd.setAccessible(true);
                camOptionalField = fd;
            }
            Object opt = camOptionalField.get(reader);
            if (opt != null) {
                if (optIsPresentMethod == null) {
                    optIsPresentMethod = opt.getClass().getMethod("isPresent");
                    optGetMethod = opt.getClass().getMethod("get");
                }
                if (Boolean.TRUE.equals(optIsPresentMethod.invoke(opt))) {
                    Object pos = optGetMethod.invoke(opt);
                    if (pos != null) {
                        latestVerifiedCamPos = pos;
                        updateReaderChangeClockIfMoved(pos);
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    /** Called from Laoqa;-><init> (Google Maps' screen RectF -> LatLngBounds converter). */
    public static void onBoundsConverter(Object conv) {
        if (conv != null) {
            boundsConverterRef = new WeakReference<>(conv);
        }
    }

    /** Called from Laoqa;->rectMethod(cam, RectF) to tag the primary main-map camera instance. */
    public static void onAoqaCamera(Object cam) {
        recordCameraSlot(cam, true);
    }

    /** Called from Google Maps' live main-map camera controller (<init> and camera/bounds getters). */
    public static void onMapCamera(Object cam) {
        recordCameraSlot(cam, false);
    }

    private static void recordCameraSlot(Object cam, boolean fromAoqa) {
        if (cam == null) return;
        mapCameraRef = new WeakReference<>(cam);
        long now = SystemClock.elapsedRealtime();
        boolean nav = navigating;
        synchronized (camSlotRefs) {
            int match = -1;
            int oldestIdx = 0;
            long oldestTs = Long.MAX_VALUE;
            for (int i = 0; i < MAX_CAM_SLOTS; i++) {
                Object existing = camSlotRefs[i] != null ? camSlotRefs[i].get() : null;
                if (existing == cam) {
                    match = i;
                    break;
                }
                if (existing == null) {
                    match = i;
                    break;
                }
                if (camSlotElapsed[i] < oldestTs) {
                    oldestTs = camSlotElapsed[i];
                    oldestIdx = i;
                }
            }
            int idx = match >= 0 ? match : oldestIdx;
            boolean isNewSlot = (camSlotRefs[idx] == null || camSlotRefs[idx].get() != cam);
            camSlotRefs[idx] = new WeakReference<>(cam);
            camSlotElapsed[idx] = now;
            camSlotNav[idx] = nav;
            if (isNewSlot) {
                camSlotFromAoqa[idx] = fromAoqa;
                camSlotActuallyMoved[idx] = false;
                camSlotChangedElapsed[idx] = now;
                camSlotLastLat[idx] = Double.NaN;
                camSlotLastLng[idx] = Double.NaN;
                camSlotLastZoom[idx] = Float.NaN;
                camSlotLastBearing[idx] = 0f;
                camSlotLastTilt[idx] = 0f;
            } else if (fromAoqa) {
                camSlotFromAoqa[idx] = true;
            }
        }
        if (ON && fetchedAtElapsed == 0L && !busy && !initialCamPollScheduled) {
            initialCamPollScheduled = true;
            MAIN.postDelayed(INITIAL_CAMERA_POLL, 900L);
        }
    }

    /** Called from PowerSaving.toNextStep() with Google Maps' own guided on-route signal. */
    public static void onNavRouteProgress(int meters, boolean onRoute) {
        navGoogleOnRoute = onRoute;
        navMetersToNextStep = onRoute ? meters : -1;
        navGoogleProgressAtElapsed = SystemClock.elapsedRealtime();
    }

    private static boolean isGoogleReportingOffRoute() {
        long at = navGoogleProgressAtElapsed;
        return at > 0L && (SystemClock.elapsedRealtime() - at) <= 6_000L && !navGoogleOnRoute;
    }

    /** Called from Steer.response() whenever Google Maps receives driving directions or reroutes. */
    public static void onDirectionsRoutes(List<double[]> rawPolylines) {
        onDirectionsRoutes(rawPolylines, true);
    }

    /**
     * Called from Steer.response() with whether the directions screen session is open.
     * Prevents silent place-sheet/POI ETA prefetches from overwriting the active navigation route.
     */
    public static void onDirectionsRoutes(List<double[]> rawPolylines, boolean fromDirectionsSession) {
        if (rawPolylines == null || rawPolylines.isEmpty()) return;
        List<RouteGeometry> built = new ArrayList<>(rawPolylines.size());
        for (int i = 0; i < rawPolylines.size(); i++) {
            double[] poly = rawPolylines.get(i);
            if (poly != null && poly.length >= 4) {
                RouteGeometry rg = RouteGeometry.fromPolyline(poly);
                if (rg != null && rg.totalLengthM >= 30.0) built.add(rg);
            }
        }
        if (built.isEmpty()) return;

        long nowElapsed = SystemClock.elapsedRealtime();
        List<RouteGeometry> prevRoutes = candidateRoutes;
        RouteGeometry prevLockedRg = (lockedRouteIdx >= 0 && lockedRouteIdx < prevRoutes.size())
                ? prevRoutes.get(lockedRouteIdx) : null;

        // Before navigation starts, do not let a silent background place-sheet ETA overwrite
        // routes from an explicitly opened directions screen within the last 5 minutes.
        if (!navigating && !fromDirectionsSession && !prevRoutes.isEmpty()
                && candidateRoutesFromSession
                && (nowElapsed - candidateRoutesUpdatedElapsed) < 5 * 60 * 1000L) {
            return;
        }

        int keepIdx = -1;
        double keepAlong = 0.0;
        Location cur = lastLocation;
        if (cur != null) {
            double lat = cur.getLatitude(), lng = cur.getLongitude();
            double cosLat = Math.max(0.25, Math.cos(Math.toRadians(lat)));

            // While navigating, protect the active route against silent POI/gas-station/ETA prefetches
            if (navigating && !prevRoutes.isEmpty()) {
                RouteGeometry activePrev = prevLockedRg != null ? prevLockedRg : prevRoutes.get(0);
                RouteProjection prevProj = activePrev.projectAhead(lat, lng, 0.0, activePrev.totalLengthM);
                boolean prevNear = prevProj != null && prevProj.crossTrackM <= 75.0;
                if (!prevNear) {
                    for (int r = 0; r < prevRoutes.size() && !prevNear; r++) {
                        RouteProjection pp = prevRoutes.get(r).projectAhead(lat, lng, 0.0, prevRoutes.get(r).totalLengthM);
                        if (pp != null && pp.crossTrackM <= 75.0) {
                            prevNear = true;
                            activePrev = prevRoutes.get(r);
                        }
                    }
                }
                if (prevNear) {
                    boolean newNear = false;
                    boolean matchesPrevDest = false;
                    double prevEndLat = activePrev.pts[(activePrev.n - 1) * 2];
                    double prevEndLng = activePrev.pts[(activePrev.n - 1) * 2 + 1];
                    for (int r = 0; r < built.size(); r++) {
                        RouteGeometry nrg = built.get(r);
                        if (!newNear) {
                            if (distMeters(lat, lng, nrg.pts[0], nrg.pts[1]) <= 220.0) {
                                newNear = true;
                            } else {
                                RouteProjection np = nrg.projectAhead(lat, lng, 0.0, nrg.totalLengthM);
                                if (np != null && np.crossTrackM <= 110.0) newNear = true;
                            }
                        }
                        double newEndLat = nrg.pts[(nrg.n - 1) * 2];
                        double newEndLng = nrg.pts[(nrg.n - 1) * 2 + 1];
                        if (distMeters(prevEndLat, prevEndLng, newEndLat, newEndLng) <= 1_200.0) {
                            matchesPrevDest = true;
                        }
                    }
                    if (!newNear) return;
                    // If driver is on-route and Google isn't reporting off-route, block silent non-session
                    // prefetches headed to a completely different destination (e.g. searching a stop/POI).
                    if (!fromDirectionsSession && !isGoogleReportingOffRoute() && !matchesPrevDest) {
                        return;
                    }
                }
            }

            List<TrackFix> track = snapshotRecentDriveTrack(nowElapsed);
            double hd = computeSmoothedDrivenHeading(lat, lng, currentSpeedMs, currentHeading, track);
            boolean checkHd = !Double.isNaN(hd) && currentSpeedMs >= 2.0f;
            double prevEndLat = prevLockedRg != null ? prevLockedRg.pts[(prevLockedRg.n - 1) * 2] : Double.NaN;
            double prevEndLng = prevLockedRg != null ? prevLockedRg.pts[(prevLockedRg.n - 1) * 2 + 1] : Double.NaN;

            for (int pass = 0; pass < 2 && keepIdx < 0; pass++) {
                double bestScore = Double.MAX_VALUE;
                double maxCross = (pass == 0) ? 45.0 : 85.0;
                boolean enforceHd = (pass == 0) && checkHd;
                for (int r = 0; r < built.size(); r++) {
                    RouteGeometry rg = built.get(r);
                    double destBonus = 0.0;
                    if (!Double.isNaN(prevEndLat)) {
                        double dEnd = distMeters(prevEndLat, prevEndLng,
                                rg.pts[(rg.n - 1) * 2], rg.pts[(rg.n - 1) * 2 + 1]);
                        if (dEnd <= 1_200.0) destBonus = -8.0;
                    }
                    for (int i = 0; i < rg.n - 1; i++) {
                        if (enforceHd && angleDiff(hd, rg.segBrg[i]) > 65.0) continue;
                        double latA = rg.pts[i * 2], lngA = rg.pts[i * 2 + 1];
                        double latB = rg.pts[(i + 1) * 2], lngB = rg.pts[(i + 1) * 2 + 1];
                        double bx = Math.toRadians(lngB - lngA) * 6_371_000.0 * cosLat;
                        double by = Math.toRadians(latB - latA) * 6_371_000.0;
                        double px = Math.toRadians(lng - lngA) * 6_371_000.0 * cosLat;
                        double py = Math.toRadians(lat - latA) * 6_371_000.0;
                        double lenSq = bx * bx + by * by;
                        double t = lenSq > 0.05 ? Math.max(0.0, Math.min(1.0, (px * bx + py * by) / lenSq)) : 0.0;
                        double cross = Math.hypot(px - t * bx, py - t * by);
                        if (cross > maxCross) continue;
                        double along = rg.cumDistM[i] + t * (rg.cumDistM[i + 1] - rg.cumDistM[i]);
                        double trackPenalty = 0.0;
                        if (built.size() > 1 && track.size() >= 2) {
                            int samples = Math.min(3, track.size());
                            double trackSum = 0.0;
                            for (int k = track.size() - samples; k < track.size(); k++) {
                                TrackFix tf = track.get(k);
                                RouteProjection tp = rg.projectAhead(tf.lat, tf.lng,
                                        Math.max(0.0, along - 260.0), along + 80.0);
                                trackSum += (tp != null) ? Math.min(45.0, tp.crossTrackM) : 45.0;
                            }
                            trackPenalty = (trackSum / samples) * 0.45;
                        }
                        double score = cross + trackPenalty + r * 0.8 + destBonus;
                        if (score < bestScore) {
                            bestScore = score;
                            keepIdx = r;
                            keepAlong = along;
                        }
                    }
                }
            }
        }

        candidateRoutes = Collections.unmodifiableList(built);
        candidateRoutesFromSession = fromDirectionsSession;
        candidateRoutesUpdatedElapsed = nowElapsed;
        lockedRouteIdx = keepIdx;
        lockedRouteAlongM = keepAlong;
        routeLostStreak = 0;
        routeSwitchCandIdx = -1;
        routeSwitchStreak = 0;
        invalidateMemoizedLists();
        MAIN.post(DIRECTIONS_UPDATED_RUNNABLE);
    }

    // ---- settings ----------------------------------------------------------------------

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(Shapes.PREFS, Context.MODE_PRIVATE);
    }

    public static boolean enabled(Context c) {
        return Shapes.mobileSpeedCamerasPatched() && prefs(c).getBoolean(KEY_ON, false);
    }

    public static boolean onMap(Context c) {
        return prefs(c).getBoolean(KEY_MAP, true);
    }

    public static boolean mapButton(Context c) {
        return prefs(c).getBoolean(KEY_MAP_BUTTON, true);
    }

    public static boolean onNav(Context c) {
        return prefs(c).getBoolean(KEY_NAV, true);
    }

    public static boolean filterRedLight(Context c) {
        return prefs(c).getBoolean(KEY_FILTER_REDLIGHT, true);
    }

    public static int profile(Context c) {
        int p = prefs(c).getInt(KEY_PROFILE, PROFILE_BALANCED);
        return Math.max(0, Math.min(PROFILE_LABELS.length - 1, p));
    }

    public static int sourceMode(Context c) {
        int s = prefs(c).getInt(KEY_SOURCES, SOURCE_BLITZER_MOBILE);
        return Math.max(0, Math.min(SOURCE_LABELS.length - 1, s));
    }

    public static int minConfirmsIdx(Context c) {
        int i = prefs(c).getInt(KEY_MIN_CONFIRMS, 0);
        return Math.max(0, Math.min(CONFIRM_THRESHOLDS.length - 1, i));
    }

    public static boolean includePolice(Context c) {
        return prefs(c).getBoolean(KEY_POLICE, false);
    }

    public static boolean debugHud(Context c) {
        return prefs(c).getBoolean(KEY_DEBUG_HUD, false);
    }

    public static int mobileSound(Context c) {
        int s = prefs(c).getInt(KEY_MOBILE_SOUND, Chime.SOUND_BLITZER_BEEP);
        return Math.max(0, Math.min(Chime.MOBILE_SOUND_LABELS.length - 1, s));
    }

    public static boolean watcher(Context c) {
        return prefs(c).getBoolean(KEY_WATCHER, false);
    }

    public static boolean aaAlerts(Context c) {
        return prefs(c).getBoolean(KEY_AA_ALERTS, true);
    }

    public static boolean batterySaver(Context c) {
        return prefs(c).getBoolean(KEY_BATTERY_SAVER, false);
    }

    public static int renderMode(Context c) {
        int m = prefs(c).getInt(KEY_RENDER_MODE, RENDER_NATIVE);
        return Math.max(0, Math.min(RENDER_MODE_LABELS.length - 1, m));
    }

    public static int markerSize(Context c) {
        int s = prefs(c).getInt(KEY_MARKER_SIZE, MARKER_SIZE_STANDARD);
        return Math.max(0, Math.min(MARKER_SIZE_LABELS.length - 1, s));
    }

    public static int iconStyle(Context c) {
        int s = prefs(c).getInt(KEY_ICON_STYLE, ICON_STYLE_BOLD);
        return Math.max(0, Math.min(ICON_STYLE_LABELS.length - 1, s));
    }

    static boolean useOverlayMarkers() {
        return RENDER_MODE == RENDER_OVERLAY;
    }

    static float overlayMarkerScale() {
        int idx = Math.max(0, Math.min(OVERLAY_MARKER_SCALES.length - 1, MARKER_SIZE));
        return OVERLAY_MARKER_SCALES[idx];
    }

    public static void setEnabled(Context c, boolean on) {
        prefs(c).edit().putBoolean(KEY_ON, on).commit();
        if (!on) resetActiveNavAlert();
        changedSettings(c, on);
    }

    public static void setOnMap(Context c, boolean on) {
        prefs(c).edit().putBoolean(KEY_MAP, on).commit();
        changedSettings(c, false);
    }

    public static void setMapButton(Context c, boolean on) {
        prefs(c).edit().putBoolean(KEY_MAP_BUTTON, on).commit();
        changedSettings(c, false);
    }

    public static void setOnNav(Context c, boolean on) {
        prefs(c).edit().putBoolean(KEY_NAV, on).commit();
        if (!on) resetActiveNavAlert();
        changedSettings(c, false);
    }

    public static void setFilterRedLight(Context c, boolean filterOut) {
        boolean wasFiltered = FILTER_REDLIGHT;
        prefs(c).edit().putBoolean(KEY_FILTER_REDLIGHT, filterOut).commit();
        if (wasFiltered && !filterOut) {
            clearSpatialCoverageCache();
        }
        invalidateMemoizedLists();
        if (filterOut && activeWarnCam != null && activeWarnCam.kind == KIND_MOBILE_REDLIGHT) {
            resetActiveNavAlert();
        }
        changedSettings(c, wasFiltered && !filterOut);
    }

    public static void setProfile(Context c, int p) {
        prefs(c).edit().putInt(KEY_PROFILE, Math.max(0, Math.min(PROFILE_LABELS.length - 1, p))).commit();
        changedSettings(c, false);
    }

    public static void setSourceMode(Context c, int s) {
        int clamped = Math.max(0, Math.min(SOURCE_LABELS.length - 1, s));
        prefs(c).edit().putInt(KEY_SOURCES, clamped).commit();
        clearSpatialCoverageCache();
        lastOsmFetchWallMs = 0L;
        changedSettings(c, true);
    }

    public static void setMinConfirmsIdx(Context c, int idx) {
        prefs(c).edit().putInt(KEY_MIN_CONFIRMS, Math.max(0, Math.min(CONFIRM_THRESHOLDS.length - 1, idx))).commit();
        invalidateMemoizedLists();
        changedSettings(c, false);
    }

    public static void setIncludePolice(Context c, boolean on) {
        prefs(c).edit().putBoolean(KEY_POLICE, on).commit();
        clearSpatialCoverageCache();
        changedSettings(c, true);
    }

    public static void setDebugHud(Context c, boolean on) {
        prefs(c).edit().putBoolean(KEY_DEBUG_HUD, on).commit();
        DEBUG_HUD = on;
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    public static void setMobileSound(Context c, int soundIdx) {
        int clamped = Math.max(0, Math.min(Chime.MOBILE_SOUND_LABELS.length - 1, soundIdx));
        prefs(c).edit().putInt(KEY_MOBILE_SOUND, clamped).commit();
        MOBILE_SOUND = clamped;
        if (clamped == Chime.SOUND_VOICE_BLITZER) {
            Chime.warmUpVoice(c);
        }
    }

    public static void setWatcher(Context c, boolean on) {
        prefs(c).edit().putBoolean(KEY_WATCHER, on).commit();
        WATCHER = ON && on;
        if (!on) {
            clearWatcherWake();
        } else {
            Location l = lastLocation;
            if (l != null) {
                maybeFetchRoadTileAsync(l.getLatitude(), l.getLongitude());
            }
        }
        changedSettings(c, false);
        MobileWatcherService.sync(c);
    }

    public static void setAaAlerts(Context c, boolean on) {
        prefs(c).edit().putBoolean(KEY_AA_ALERTS, on).commit();
        AA_ALERTS = ON && on;
        if (!on) {
            MobileWatcherService.cancelAaAlert(c);
        }
    }

    public static boolean triggerTestAaAlert(Context c) {
        if (c == null) return false;
        long nowWall = System.currentTimeMillis();
        MobileCamera testCam = new MobileCamera(
                "debug:aa_test",
                0.0, 0.0, KIND_MOBILE_SPEED, "50 km/h", 50,
                "Test Road (Android Auto preview)", 5,
                nowWall - 5 * 60_000L, nowWall - 60_000L,
                "Preview", ORIGIN_BLITZER, nowWall);
        Chime.mobileCamera(true);
        return MobileWatcherService.postAaAlert(c, testCam, 350.0, "ROAD AHEAD");
    }

    public static void setBatterySaver(Context c, boolean on) {
        prefs(c).edit().putBoolean(KEY_BATTERY_SAVER, on).commit();
        BATTERY_SAVER = on;
        changedSettings(c, false);
    }

    public static void setRenderMode(Context c, int mode) {
        int clamped = Math.max(0, Math.min(RENDER_MODE_LABELS.length - 1, mode));
        prefs(c).edit().putInt(KEY_RENDER_MODE, clamped).commit();
        RENDER_MODE = clamped;
        invalidateMemoizedLists();
        SavedOnMap.refreshNow();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    public static void setMarkerSize(Context c, int size) {
        int clamped = Math.max(0, Math.min(MARKER_SIZE_LABELS.length - 1, size));
        prefs(c).edit().putInt(KEY_MARKER_SIZE, clamped).commit();
        MARKER_SIZE = clamped;
        invalidateMemoizedLists();
        SavedOnMap.refreshNow();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    public static void setIconStyle(Context c, int style) {
        int clamped = Math.max(0, Math.min(ICON_STYLE_LABELS.length - 1, style));
        prefs(c).edit().putInt(KEY_ICON_STYLE, clamped).commit();
        ICON_STYLE = clamped;
        invalidateMemoizedLists();
        SavedOnMap.refreshNow();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    /** Fast non-Context lookup for map rendering. */
    static String iconForSlot(int slot) {
        return presetEmojiForSlot(ICON_STYLE, slot);
    }

    /** Distinct high-contrast color ring per trap type for Overlay badges, Distance Rail, and Alert card. */
    static int badgeRingColor(int kind) {
        switch (kind) {
            case KIND_TRAILER: return 0xFFEF6C00;         // vivid deep orange
            case KIND_MOBILE_REDLIGHT: return 0xFFC2185B; // ruby crimson
            case KIND_MOBILE_DISTANCE: return 0xFFE69F00; // high-contrast amber-gold
            case KIND_POLICE: return 0xFF1A73E8;          // Google blue
            case KIND_FIXED_SPEED: return 0xFFB71C1C;     // deep brick red
            default: return 0xFFD93025;                   // vivid red
        }
    }

    static int kindToIconSlot(int kind) {
        switch (kind) {
            case KIND_TRAILER: return ICON_SLOT_TRAILER;
            case KIND_MOBILE_REDLIGHT: return ICON_SLOT_REDLIGHT;
            case KIND_MOBILE_DISTANCE: return ICON_SLOT_DISTANCE;
            case KIND_POLICE: return ICON_SLOT_POLICE;
            case KIND_FIXED_SPEED: return ICON_SLOT_FIXED;
            default: return ICON_SLOT_MOBILE;
        }
    }

    static String presetEmojiForSlot(int style, int slot) {
        switch (style) {
            case ICON_STYLE_ALERT:
                switch (slot) {
                    case ICON_SLOT_TRAILER: return "\uD83D\uDCA5";
                    case ICON_SLOT_REDLIGHT: return "\uD83D\uDEA6";
                    case ICON_SLOT_DISTANCE: return "\u26A1";
                    case ICON_SLOT_POLICE: return "\uD83D\uDE94";
                    case ICON_SLOT_FIXED: return "\u2757";
                    case ICON_SLOT_FLOCK: return "\uD83D\uDC41\uFE0F";
                    case ICON_SLOT_STOP: return "\uD83D\uDED1";
                    default: return "\uD83D\uDEA8";
                }
            case ICON_STYLE_CLASSIC:
                switch (slot) {
                    case ICON_SLOT_TRAILER: return "\uD83D\uDE9A";
                    case ICON_SLOT_REDLIGHT: return "\uD83D\uDEA6";
                    case ICON_SLOT_DISTANCE: return "\u23F1\uFE0F";
                    case ICON_SLOT_POLICE: return "\uD83D\uDC6E";
                    case ICON_SLOT_FIXED: return "\uD83D\uDCF7";
                    case ICON_SLOT_FLOCK: return "\uD83D\uDCF9";
                    case ICON_SLOT_STOP: return "\uD83D\uDED1";
                    default: return "\uD83D\uDCF8";
                }
            case ICON_STYLE_MINIMAL:
                switch (slot) {
                    case ICON_SLOT_TRAILER: return "\u26A0\uFE0F";
                    case ICON_SLOT_REDLIGHT: return "\uD83D\uDD3A";
                    case ICON_SLOT_DISTANCE: return "\uD83D\uDCCF";
                    case ICON_SLOT_POLICE: return "\uD83D\uDEE1\uFE0F";
                    case ICON_SLOT_FIXED: return "\u274C";
                    case ICON_SLOT_FLOCK: return "\uD83D\uDCE1";
                    case ICON_SLOT_STOP: return "\uD83D\uDED1";
                    default: return "\u2757";
                }
            default: // ICON_STYLE_BOLD (color signs)
                switch (slot) {
                    case ICON_SLOT_TRAILER: return "\uD83D\uDFE7";
                    case ICON_SLOT_REDLIGHT: return "\uD83D\uDED1";
                    case ICON_SLOT_DISTANCE: return "\uD83D\uDFE1";
                    case ICON_SLOT_POLICE: return "\uD83D\uDD35";
                    case ICON_SLOT_FIXED: return "\u26D4";
                    case ICON_SLOT_FLOCK: return "\uD83D\uDFE3";
                    case ICON_SLOT_STOP: return "\uD83D\uDED1";
                    default: return "\uD83D\uDD34";
                }
        }
    }

    static void onTransitStateChanged() {
        if (Steer.isPublicTransportSuppressed()) {
            resetActiveNavAlert();
            clearWatcherWake();
        } else if (!navigating && !debugNavActive && (Steer.sessionOpen() || SavedOnMap.isRouteDrawn())
                && ON && (MAP || NAV || WATCHER)) {
            MAIN.removeCallbacks(DIRECTIONS_UPDATED_RUNNABLE);
            MAIN.post(DIRECTIONS_UPDATED_RUNNABLE);
        }
        invalidateMemoizedLists();
        SavedOnMap.refreshNow();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    static int cachedCount() {
        return cached.size();
    }

    static double watcherLookaheadMeters(float speedMs) {
        if (speedMs < 2.2f) return WATCHER_MIN_LOOKAHEAD_M;
        return Math.max(WATCHER_MIN_LOOKAHEAD_M, Math.min(WATCHER_MAX_LOOKAHEAD_M, speedMs * 24.0));
    }

    static double activeWatcherLookaheadM() {
        return watcherWakeLookaheadM > 0.0 ? watcherWakeLookaheadM : 720.0;
    }

    static boolean hasFreshWatcherWake() {
        MobileCamera cam = watcherWakeCam;
        if (cam == null || watcherWakeElapsed <= 0L) return false;
        return (SystemClock.elapsedRealtime() - watcherWakeElapsed) < 24_000L;
    }

    static MobileCamera activeWatcherWakeCam() {
        return hasFreshWatcherWake() ? watcherWakeCam : null;
    }

    static double activeWatcherWakeDistM() {
        MobileCamera cam = activeWatcherWakeCam();
        if (cam == null) return 0.0;
        Location l = lastLocation;
        if (l != null) {
            return distMeters(l.getLatitude(), l.getLongitude(), cam.lat, cam.lng);
        }
        return watcherWakeDistM;
    }

    static long watcherWakeElapsed() {
        return watcherWakeElapsed;
    }

    static String activeWatcherWakeReason() {
        return watcherWakeReason != null ? watcherWakeReason : "";
    }

    static String activeNavAlertReason() {
        if (debugNavActive) return "ON ROUTE";
        return activeWarnReason != null ? activeWarnReason : "";
    }

    static Location lastKnownDriverLocation() {
        return lastLocation;
    }

    static void clearWatcherWake() {
        watcherWakeCam = null;
        watcherWakeDistM = 0.0;
        watcherWakeElapsed = 0L;
        watcherWakeReason = "";
        MobileWatcherService.cancelAaAlert(Shapes.appContext());
        invalidateMemoizedLists();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    static boolean isWatcherSleeping() {
        return WATCHER && watcherSleeping && !navigating;
    }

    static boolean isScreenInteractiveNow() {
        return isScreenInteractive(Shapes.appContext());
    }

    static void onWatcherServiceTick(Context c) {
        if (!ON || !WATCHER) return;
        ensureLifecycleTracking(c);
        long now = SystemClock.elapsedRealtime();
        boolean fgInteractive = !navigating && isScreenInteractive(c) && (resumed > 0 || hasShownWindow());
        if (!navigating && !fgInteractive) {
            long lastMove = Math.max(watcherAnchorElapsed, lastFastDriveElapsed);
            if (lastMove == 0L) {
                watcherAnchorElapsed = now;
            } else if (BATTERY_SAVER && watcherSleeping && (now - lastMove) >= WATCHER_AUTO_STOP_MS) {
                // Parked for 25+ min in Battery saver: auto-stop Watcher so it never drains overnight
                setWatcher(c, false);
                return;
            } else if (!watcherSleeping && (now - lastMove) >= WATCHER_STATIONARY_SLEEP_MS) {
                watcherSleeping = true;
            }
        }
        listen();
        if (!watcherSleeping) {
            maybePoll(false);
            Location l = lastLocation;
            if (l != null) {
                evaluateWatcherProximity(l, currentSpeedMs, currentHeading);
            }
        }
    }

    static void onScreenPowerChanged() {
        MAIN.post(new BootstrapRunnable());
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    static void listenFromExternal() {
        MAIN.post(new BootstrapRunnable());
    }

    private static void invalidateMemoizedLists() {
        lastCorridorDigest = "";
        lastMapPinDigest = "";
        memoizedMapItemsKey = "";
        memoizedSpotlightKey = "";
    }

    static void invalidateAndRefreshMapPins() {
        invalidateMemoizedLists();
        SavedOnMap.refreshNow();
    }

    static void setActiveNavAlertCamId(String id) {
        String safe = id != null ? id : "";
        if (!safe.equals(activeNavAlertCamId)) {
            activeNavAlertCamId = safe;
            invalidateMemoizedLists();
            SavedOnMap.refresh();
        }
    }

    private static void clearSpatialCoverageCache() {
        fetchedAtElapsed = 0L;
        coveredRegions = Collections.emptyList();
        invalidateMemoizedLists();
    }

    private static void changedSettings(Context c, boolean forceFetch) {
        invalidateMemoizedLists();
        refresh(c);
        if (ON) schedulePoll(forceFetch);
        SavedOnMap.refresh();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    private static Application resolveApplication(Context c) {
        Context app = Shapes.appContext();
        if (app instanceof Application) return (Application) app;
        if (c instanceof Application) return (Application) c;
        if (c != null) {
            try {
                Context sub = c.getApplicationContext();
                if (sub instanceof Application) return (Application) sub;
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static void ensureLifecycleTracking(Context c) {
        if (tracking) return;
        Application app = resolveApplication(c);
        if (app != null) {
            tracking = true;
            app.registerActivityLifecycleCallbacks(new Lifecycle());
        }
    }

    private static boolean hasShownWindow() {
        List<View> roots = Shapes.rootViews();
        for (int i = 0; i < roots.size(); i++) {
            View v = roots.get(i);
            if (v instanceof ViewGroup && v.isShown() && v.getWidth() > 0 && v.getHeight() > 0) {
                return true;
            }
        }
        return false;
    }

    static boolean isAppForeground() {
        return resumed > 0 || navigating || hasShownWindow() || PowerSaving.isMinModeActive();
    }

    static void refresh(Context c) {
        ON = enabled(c);
        MAP = ON && onMap(c);
        MAP_BUTTON = ON && mapButton(c);
        NAV = ON && onNav(c);
        FILTER_REDLIGHT = filterRedLight(c);
        PROFILE = profile(c);
        SOURCE_MODE = sourceMode(c);
        MIN_CONFIRMS_IDX = minConfirmsIdx(c);
        POLICE = includePolice(c);
        DEBUG_HUD = debugHud(c);
        MOBILE_SOUND = mobileSound(c);
        WATCHER = ON && watcher(c);
        AA_ALERTS = ON && aaAlerts(c);
        BATTERY_SAVER = batterySaver(c);
        RENDER_MODE = renderMode(c);
        MARKER_SIZE = markerSize(c);
        ICON_STYLE = iconStyle(c);
        if (ON && MOBILE_SOUND == Chime.SOUND_VOICE_BLITZER) {
            Chime.warmUpVoice(c);
        }

        ensureLifecycleTracking(c);

        if (ON && !diskLoaded) {
            diskLoaded = true;
            Application app = resolveApplication(c);
            final Context cacheCtx = app != null ? app : c;
            NET.execute(new WarmCacheLoader(cacheCtx));
        }
        if (ON && WATCHER && (isAppForeground() || MobileWatcherService.isRunning())) {
            MobileWatcherService.sync(c);
        } else if (!ON || !WATCHER) {
            MobileWatcherService.sync(c);
        }
        MAIN.post(BOOTSTRAP_RUNNABLE);
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    static boolean isNavigating() {
        return navigating;
    }

    static boolean isBusy() {
        return busy;
    }

    static String lastError() {
        return lastError;
    }

    static void navigating(final boolean on) {
        if (navigating == on) return;
        MAIN.post(new NavStateRunnable(on));
    }

    private static void applyNavigatingState(boolean on) {
        if (navigating == on) return;
        navigating = on;
        Steer.navigation(on);
        if (on && debugNavActive) {
            debugNavActive = false;
            debugPrimaryCam = null;
            debugSecondaryCam = null;
        }
        invalidateMemoizedLists();
        approaches.clear();
        // Flush cross-mode camera snapshots so 3D tilted navigation camera never contaminates
        // main-map scanning/spotlight, and stale main-map camera never contaminates nav markers.
        latestVerifiedCamPos = null;
        verifiedMapCameraRef = new WeakReference<>(null);
        cachedHomValid = false;
        cachedHomCamHash = 0;
        nativeGtsVerifiedCamHash = 0;
        nativeGtsOffsetX = 0;
        nativeGtsOffsetY = 0;
        lastSlotPollElapsed = 0L;
        readerChangedElapsed = 0L;
        bestCamSlotChangedElapsed = 0L;
        bestGenuineSlotMovedElapsed = 0L;
        lastRecentCamChangedElapsed = 0L;
        lastMeasuredScaleRatio = 1.0f;
        navPivotYFrac = 0.72f;
        synchronized (camSlotRefs) {
            for (int i = 0; i < MAX_CAM_SLOTS; i++) {
                camSlotActuallyMoved[i] = false;
                camSlotChangedElapsed[i] = 0L;
                camSlotLastLat[i] = Double.NaN;
                camSlotLastLng[i] = Double.NaN;
                camSlotLastZoom[i] = Float.NaN;
            }
        }
        for (int i = 0; i < recentCamPositions.length; i++) {
            recentCamPositions[i] = null;
            recentCamWrittenElapsed[i] = 0L;
        }
        lastLiveCamLat = Double.NaN;
        lastLiveCamLng = Double.NaN;
        lastLiveCamZoom = Float.NaN;
        lastLiveCamBearing = 0f;
        lastLiveCamTilt = 0f;
        lastLiveCamAtElapsed = 0L;
        if (!on) {
            navEndedAtElapsed = SystemClock.elapsedRealtime();
            navGoogleOnRoute = true;
            navGoogleProgressAtElapsed = 0L;
            navMetersToNextStep = -1;
            MAIN.removeCallbacks(NAV_HEARTBEAT);
            resetActiveNavAlert();
            lockedRouteIdx = -1;
            lockedRouteAlongM = 0.0;
            routeLostStreak = 0;
            routeSwitchCandIdx = -1;
            routeSwitchStreak = 0;
            lastDrawnLat = Double.NaN;
            lastDrawnLng = Double.NaN;
            MobileCameraOverlay.onExitedNavigation();
        } else {
            navGoogleOnRoute = true;
            navGoogleProgressAtElapsed = 0L;
            navMetersToNextStep = -1;
            MobileCameraOverlay.onEnteredNavigation();
        }
        listen();
        if (ON) schedulePoll(on && fetchedAtElapsed == 0L);
        if (on && ON && NAV) {
            rescheduleNavHeartbeat();
            Location cur = lastLocation;
            if (cur != null) {
                maybeFetchRoadTileAsync(cur.getLatitude(), cur.getLongitude());
                prefetchAlongNavRouteOrHeading(cur);
                evaluateNavigationWarning(cur, currentSpeedMs, currentHeading);
            }
            MAIN.removeCallbacks(DELAYED_NAV_REFRESH);
            MAIN.postDelayed(DELAYED_NAV_REFRESH, 550L);
            MAIN.postDelayed(DELAYED_NAV_REFRESH, 1_800L);
        } else {
            MAIN.removeCallbacks(DELAYED_NAV_REFRESH);
        }
        SavedOnMap.refreshNow();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    public static void retryNow() {
        blitzerRestUntilMs = 0L;
        failures = 0;
        retryAtElapsed = 0L;
        clearSpatialCoverageCache();
        lastOsmFetchWallMs = 0L;
        ensureLifecycleTracking(null);
        MAIN.post(RETRY_NOW_RUNNABLE);
    }

    // ---- wide-spread adaptive polling scheduler & multi-region spatial cache -----------

    private static final PollTickRunnable POLL_TICK = new PollTickRunnable();
    private static final NavHeartbeatRunnable NAV_HEARTBEAT = new NavHeartbeatRunnable();
    private static final BootstrapRunnable BOOTSTRAP_RUNNABLE = new BootstrapRunnable();
    private static final RetryNowRunnable RETRY_NOW_RUNNABLE = new RetryNowRunnable();
    private static final InitialCameraPollRunnable INITIAL_CAMERA_POLL = new InitialCameraPollRunnable();
    private static final DelayedNavRefreshRunnable DELAYED_NAV_REFRESH = new DelayedNavRefreshRunnable();
    private static final DirectionsUpdatedRunnable DIRECTIONS_UPDATED_RUNNABLE = new DirectionsUpdatedRunnable();

    /** Computes the polling interval (ms) across our 4 wide-spread modes & current driving speed. */
    static long currentIntervalMs() {
        long baseMap, baseNav;
        switch (PROFILE) {
            case PROFILE_FREQUENT:
                baseNav = 30_000L;     // 30s nav
                baseMap = 90_000L;     // 90s map
                break;
            case PROFILE_RELAXED:
                baseNav = 300_000L;    // 5 min nav
                baseMap = 900_000L;    // 15 min map
                break;
            case PROFILE_MINIMAL:
                baseNav = 600_000L;    // 10 min nav
                baseMap = 1_800_000L;  // 30 min map
                break;
            default: // PROFILE_BALANCED
                baseNav = 120_000L;    // 2 min nav
                baseMap = 300_000L;    // 5 min map
                break;
        }
        if (BATTERY_SAVER) {
            baseNav = Math.max(baseNav, 300_000L);   // at least Relaxed (5 min) in nav
            baseMap = Math.max(baseMap, 900_000L);   // at least Relaxed (15 min) on map
        }
        if (!navigating) return baseMap;
        if (currentSpeedMs < 1.5f) return Math.min(900_000L, baseNav * 2L);
        if (currentSpeedMs >= 27.8f) return Math.max(25_000L, (long) (baseNav * 0.75));
        return baseNav;
    }

    /**
     * Regional cache TTL for main-map scrolling/browsing: at least 15 minutes on the main map
     * (or up to 30 min in Minimal profile) so panning around a fetched city is 100% served from cache.
     */
    static long regionalCacheTtlMs() {
        return navigating ? currentIntervalMs() : Math.max(currentIntervalMs(), MIN_MAP_REGION_TTL_MS);
    }

    /**
     * Checks whether (lat, lng) lies inside the inner core (78% radius, ~25 km x 27 km) of any
     * FetchedRegion younger than ttlMs.
     */
    static boolean isPointCoveredByFreshRegion(double lat, double lng, long ttlMs) {
        if (Double.isNaN(lat) || Double.isNaN(lng) || cached.isEmpty()) return false;
        long now = SystemClock.elapsedRealtime();
        List<FetchedRegion> regions = coveredRegions;
        for (int i = 0; i < regions.size(); i++) {
            FetchedRegion r = regions.get(i);
            long age = now - r.fetchedElapsed;
            if (age < 0L || age >= ttlMs) continue;
            if (Math.abs(lat - r.centerLat) <= r.halfLat * 0.78
                    && Math.abs(lng - r.centerLng) <= r.halfLng * 0.78) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether a map viewport centered at (centerLat, centerLng) is already covered by our
     * in-memory multi-region cache (either within a single FetchedRegion's core or across adjacent
     * FetchedRegions).
     */
    static boolean isViewportCoveredByCache(double centerLat, double centerLng,
                                            double visHalfLat, double visHalfLng) {
        return isViewportCoveredByCache(centerLat, centerLng, visHalfLat, visHalfLng, regionalCacheTtlMs());
    }

    static boolean isViewportCoveredByCache(double centerLat, double centerLng,
                                            double visHalfLat, double visHalfLng,
                                            long ttlMs) {
        if (Double.isNaN(centerLat) || Double.isNaN(centerLng) || cached.isEmpty()) return false;
        long now = SystemClock.elapsedRealtime();
        List<FetchedRegion> regions = coveredRegions;
        if (regions.isEmpty()) return false;

        // 1. Fast path: center is inside the 78% core (~25 km x 27 km) of any fresh region
        for (int i = 0; i < regions.size(); i++) {
            FetchedRegion r = regions.get(i);
            long age = now - r.fetchedElapsed;
            if (age < 0L || age >= ttlMs) continue;
            if (Math.abs(centerLat - r.centerLat) <= r.halfLat * 0.78
                    && Math.abs(centerLng - r.centerLng) <= r.halfLng * 0.78) {
                return true;
            }
        }

        // 2. Seam path: check if center + 4 inner quadrant points are covered by union of fresh regions
        double checkLat = Math.max(0.015, Math.min(0.065, visHalfLat * 0.45));
        double checkLng = Math.max(0.020, Math.min(0.095, visHalfLng * 0.45));
        double[] sampleLats = {
                centerLat,
                centerLat - checkLat, centerLat - checkLat,
                centerLat + checkLat, centerLat + checkLat
        };
        double[] sampleLngs = {
                centerLng,
                centerLng - checkLng, centerLng + checkLng,
                centerLng - checkLng, centerLng + checkLng
        };
        for (int s = 0; s < sampleLats.length; s++) {
            double sLat = sampleLats[s], sLng = sampleLngs[s];
            boolean ptCovered = false;
            for (int i = 0; i < regions.size(); i++) {
                FetchedRegion r = regions.get(i);
                long age = now - r.fetchedElapsed;
                if (age < 0L || age >= ttlMs) continue;
                if (Math.abs(sLat - r.centerLat) <= r.halfLat * 0.94
                        && Math.abs(sLng - r.centerLng) <= r.halfLng * 0.94) {
                    ptCovered = true;
                    break;
                }
            }
            if (!ptCovered) return false;
        }
        return true;
    }

    static boolean isViewportRecentlyScanned(ViewGroup decor, long maxAgeMs) {
        if (!ON || cached.isEmpty()) return false;
        MapViewport vp = readMapViewport(decor);
        double centerLat, centerLng;
        double visHalfLat = REGIONAL_HALF_LAT;
        double visHalfLng = REGIONAL_MAX_HALF_LNG;
        if (vp != null) {
            centerLat = vp.lat;
            centerLng = vp.lng;
            double worldPx = 256.0 * vp.density * Math.pow(2.0, vp.zoom);
            double degLngPerPx = 360.0 / worldPx;
            double cosLat = Math.max(0.20, Math.cos(Math.toRadians(vp.lat)));
            double degLatPerPx = degLngPerPx * cosLat;
            double rad = Math.toRadians(vp.bearing);
            double absCos = Math.abs(Math.cos(rad)), absSin = Math.abs(Math.sin(rad));
            double effW = vp.widthPx * absCos + vp.heightPx * absSin;
            double effH = vp.widthPx * absSin + vp.heightPx * absCos;
            visHalfLng = Math.max(0.025, Math.min(0.32, (effW * 0.52) * degLngPerPx));
            visHalfLat = Math.max(0.018, Math.min(0.28, (effH * 0.52) * degLatPerPx));
        } else {
            double[] fb = resolveQueryCoords(false);
            if (fb == null) return false;
            centerLat = fb[0];
            centerLng = fb[1];
        }
        return isViewportCoveredByCache(centerLat, centerLng, visHalfLat, visHalfLng, maxAgeMs);
    }

    private static void recordFetchedRegion(double centerLat, double centerLng,
                                            double halfLat, double halfLng,
                                            long elapsed, long wallMs) {
        double effHalfLat = Math.max(REGIONAL_HALF_LAT, halfLat);
        double effHalfLng = Math.max(REGIONAL_MAX_HALF_LNG, halfLng);
        List<FetchedRegion> cur = coveredRegions;
        List<FetchedRegion> next = new ArrayList<>(Math.min(MAX_COVERED_REGIONS, cur.size() + 1));
        next.add(new FetchedRegion(centerLat, centerLng, effHalfLat, effHalfLng, elapsed, wallMs));
        for (int i = 0; i < cur.size() && next.size() < MAX_COVERED_REGIONS; i++) {
            FetchedRegion old = cur.get(i);
            if (wallMs - old.fetchedWallMs > CACHE_RETENTION_MS) continue;
            if (distMeters(centerLat, centerLng, old.centerLat, old.centerLng) <= 6_500.0
                    && old.halfLat <= effHalfLat * 1.05
                    && old.halfLng <= effHalfLng * 1.05) {
                continue;
            }
            next.add(old);
        }
        coveredRegions = Collections.unmodifiableList(next);
    }

    private static void rescheduleTick() {
        MAIN.removeCallbacks(POLL_TICK);
        if (ON && (isAppForeground() || WATCHER)) {
            if (!navigating && watcherSleeping && fetchedAtElapsed > 0L) {
                return;
            }
            long waitMs;
            if (fetchedAtElapsed == 0L) {
                waitMs = 4_000L;
            } else if (!isAppForeground() && WATCHER) {
                waitMs = Math.max(90_000L, currentIntervalMs());
            } else {
                waitMs = Math.max(25_000L, Math.min(60_000L, currentIntervalMs() / 2L));
            }
            MAIN.postDelayed(POLL_TICK, waitMs);
        }
    }

    private static void schedulePoll(final boolean force) {
        MAIN.post(new SchedulePollRunnable(force));
    }

    /**
     * Resolves query coordinates for background polling vs manual retry:
     * - Background polling NEVER chases map scrolling when lastLocation or cached data exists!
     * - Only on initial cold start (fetchedAtElapsed == 0L && lastLocation == null) or manual retry
     *   does it fall back to the live map camera viewport.
     */
    private static double[] resolveQueryCoords(boolean preferMapOnManualRetry) {
        Location l = lastLocation;
        MapViewport vp = (!navigating) ? readMapViewportOnly(null) : null;
        if (preferMapOnManualRetry && vp != null) {
            if (l == null || distMeters(l.getLatitude(), l.getLongitude(), vp.lat, vp.lng) > 8_000.0) {
                lastCoordSource = "map";
                return new double[]{vp.lat, vp.lng};
            }
        }
        if (l != null) {
            lastCoordSource = l.getProvider() != null ? l.getProvider() : "gps";
            return new double[]{l.getLatitude(), l.getLongitude()};
        }
        if (!Double.isNaN(fetchedLat) && !Double.isNaN(fetchedLng) && !preferMapOnManualRetry) {
            lastCoordSource = "cached";
            return new double[]{fetchedLat, fetchedLng};
        }
        if (vp != null) {
            lastCoordSource = "map";
            return new double[]{vp.lat, vp.lng};
        }
        if (!Double.isNaN(spotlightFocusLat) && !Double.isNaN(spotlightFocusLng)) {
            lastCoordSource = "spotlight";
            return new double[]{spotlightFocusLat, spotlightFocusLng};
        }
        if (!Double.isNaN(fetchedLat) && !Double.isNaN(fetchedLng)) {
            lastCoordSource = "cached";
            return new double[]{fetchedLat, fetchedLng};
        }
        return null;
    }

    private static void maybePoll(boolean force) {
        if (!ON) return;
        if (busy) {
            if (force) pendingForcePoll = true;
            return;
        }
        if (!force && !isAppForeground() && !WATCHER) return;
        if (!force && !navigating && watcherSleeping && fetchedAtElapsed > 0L) return;

        // Ensure location providers & lastKnownLocation were checked at least once
        if (lastLocation == null && !listening) {
            listen();
        }

        // Only prefer map viewport over GPS on explicit manual retry (force == true && !navigating)
        double[] anchor = resolveQueryCoords(force && !navigating);
        if (anchor == null) return;

        long now = SystemClock.elapsedRealtime();
        if (!force && retryAtElapsed > now) return;

        if (!force) {
            long ttlMs = navigating ? currentIntervalMs() : regionalCacheTtlMs();
            if (isPointCoveredByFreshRegion(anchor[0], anchor[1], ttlMs)) {
                return;
            }
        }

        boolean expired = fetchedAtElapsed == 0L || (now - fetchedAtElapsed) >= currentIntervalMs();
        boolean drifted = false;
        if (fetchedAtElapsed > 0L && !isPointCoveredByFreshRegion(anchor[0], anchor[1], regionalCacheTtlMs())) {
            if (fetchedHalfLat > 0 && fetchedHalfLng > 0 && !Double.isNaN(fetchedLat)) {
                double dLat = Math.abs(anchor[0] - fetchedLat);
                double dLng = Math.abs(anchor[1] - fetchedLng);
                drifted = dLat > fetchedHalfLat * 0.75 || dLng > fetchedHalfLng * 0.75;
            }
        }
        if (!force && !expired && !drifted) return;

        final double lat = anchor[0];
        final double lng = anchor[1];
        final float heading = currentHeading;
        final boolean nav = navigating;

        busy = true;
        pendingForcePoll = false;
        MobileCameraOverlay.onSettingsOrStateChanged();
        NET.execute(new BgFetchTask(lat, lng, heading, nav));
    }

    // ---- dedicated main-map visible viewport scanner -----------------------------------

    static void scanVisibleMap(ViewGroup decor) {
        scanVisibleMap(decor, false);
    }

    /**
     * Scans the visible map viewport.
     * When forceNetwork == false (e.g. opening the Radar button or panning the map) and the viewport
     * is already covered by our multi-region cache, serves the cached cameras immediately with 0
     * network requests! Only hits the network when forceNetwork == true ("Rescan" button) or when
     * viewing an uncovered region.
     */
    static void scanVisibleMap(ViewGroup decor, boolean forceNetwork) {
        if (!ON) return;
        ensureLifecycleTracking(decor != null ? decor.getContext() : null);
        if (lastLocation == null && !listening) {
            listen();
        }
        MapViewport vp = readMapViewport(decor);
        double centerLat, centerLng;
        double visHalfLat = REGIONAL_HALF_LAT;
        double visHalfLng = REGIONAL_MAX_HALF_LNG;

        if (vp != null) {
            centerLat = vp.lat;
            centerLng = vp.lng;
            double worldPx = 256.0 * vp.density * Math.pow(2.0, vp.zoom);
            double degLngPerPx = 360.0 / worldPx;
            double cosLat = Math.max(0.20, Math.cos(Math.toRadians(vp.lat)));
            double degLatPerPx = degLngPerPx * cosLat;
            double rad = Math.toRadians(vp.bearing);
            double absCos = Math.abs(Math.cos(rad)), absSin = Math.abs(Math.sin(rad));
            double effW = vp.widthPx * absCos + vp.heightPx * absSin;
            double effH = vp.widthPx * absSin + vp.heightPx * absCos;
            visHalfLng = Math.max(0.025, Math.min(0.32, (effW * 0.52) * degLngPerPx));
            visHalfLat = Math.max(0.018, Math.min(0.28, (effH * 0.52) * degLatPerPx));
            lastCoordSource = "map";
        } else {
            double[] fallback = resolveQueryCoords(false);
            if (fallback == null) {
                MobileCameraOverlay.notifyScanFinished();
                return;
            }
            centerLat = fallback[0];
            centerLng = fallback[1];
        }

        hasScannedInSession = true;
        spotlightFocusLat = centerLat;
        spotlightFocusLng = centerLng;
        lastScannedCenterLat = centerLat;
        lastScannedCenterLng = centerLng;
        lastScannedHalfLat = Math.max(REGIONAL_HALF_LAT, visHalfLat);
        lastScannedHalfLng = Math.max(REGIONAL_MAX_HALF_LNG, visHalfLng);
        mapAnchorEpoch++;
        invalidateMemoizedLists();
        SavedOnMap.refreshNow();

        android.util.Log.i("UA", String.format(Locale.ROOT,
                "scanVisibleMap: force=%s center=%.5f,%.5f z=%.2f brg=%.1f tilt=%.1f src=%s cached=%d regions=%d",
                forceNetwork, centerLat, centerLng,
                vp != null ? vp.zoom : -1f, vp != null ? vp.bearing : 0f, vp != null ? vp.tilt : 0f,
                vp != null ? vp.source : "fallback", cached.size(), coveredRegions.size()));

        // Aggressive spatial cache hit: ONLY skip network on passive/non-manual triggers.
        // Tapping the Radar FAB passes forceNetwork=true so the user always gets a fresh live update!
        if (!forceNetwork && isViewportCoveredByCache(centerLat, centerLng, visHalfLat, visHalfLng)) {
            MobileCameraOverlay.notifyScanCacheHit();
            return;
        }

        blitzerRestUntilMs = 0L;
        retryAtElapsed = 0L;
        MobileCameraOverlay.notifyScanStarted();

        if (busy) {
            if (forceNetwork) pendingForcePoll = true;
            return;
        }
        busy = true;
        pendingForcePoll = false;
        NET.execute(new ViewportScanTask(centerLat, centerLng, visHalfLat, visHalfLng));
    }

    private static double autoPanLat = Double.NaN;
    private static double autoPanLng = Double.NaN;
    private static long autoPanStableAtElapsed;
    private static long lastAutoPrefetchElapsed;

    private static double nativePanAnchorLat = Double.NaN;
    private static double nativePanAnchorLng = Double.NaN;
    private static long lastNativePanRefreshElapsed;

    /**
     * Silently prefetches an uncovered regional tile once the user pans outside cached coverage
     * and rests for >= 1.5s (12s cooldown), so speed traps stay populated wherever the map scrolls.
     * Also keeps native GL map markers anchored to the live viewport when panning inside cached regions.
     */
    static void maybeAutoPrefetchViewport(ViewGroup decor) {
        if (Steer.isPublicTransportSuppressed()) return;
        boolean routePreview = !navigating && (Steer.sessionOpen() || SavedOnMap.isRouteDrawn());
        if (!ON || debugNavActive) return;
        if (!MAP && !WATCHER && !(NAV && (navigating || routePreview))) return;
        long now = SystemClock.elapsedRealtime();
        MapViewport vp = readMapViewportOnly(decor);
        float minZoom = routePreview ? 4.5f : 7.5f;
        if (vp == null || !vp.isLiveCamera || vp.zoom < minZoom) return;

        // Re-center native map markers smoothly when panning across already-cached areas (zero network calls)
        if (!navigating && !cached.isEmpty() && (now - lastNativePanRefreshElapsed) >= 1_200L) {
            if (Double.isNaN(nativePanAnchorLat)
                    || distMeters(nativePanAnchorLat, nativePanAnchorLng, vp.lat, vp.lng) > 2_200.0) {
                nativePanAnchorLat = vp.lat;
                nativePanAnchorLng = vp.lng;
                lastNativePanRefreshElapsed = now;
                spotlightFocusLat = vp.lat;
                spotlightFocusLng = vp.lng;
                mapAnchorEpoch++;
                SavedOnMap.refresh();
            }
        }

        if (busy) return;
        if (BATTERY_SAVER && !routePreview) return;
        if (retryAtElapsed > now || (now - lastAutoPrefetchElapsed) < 12_000L) return;

        double worldPx = 256.0 * vp.density * Math.pow(2.0, vp.zoom);
        double degLngPerPx = 360.0 / worldPx;
        double cosLat = Math.max(0.20, Math.cos(Math.toRadians(vp.lat)));
        double degLatPerPx = degLngPerPx * cosLat;
        double visHalfLng = Math.max(0.025, Math.min(0.32, (vp.widthPx * 0.52) * degLngPerPx));
        double visHalfLat = Math.max(0.018, Math.min(0.28, (vp.heightPx * 0.52) * degLatPerPx));

        if (isViewportCoveredByCache(vp.lat, vp.lng, visHalfLat, visHalfLng)) {
            autoPanStableAtElapsed = 0L;
            return;
        }
        if (Double.isNaN(autoPanLat) || distMeters(autoPanLat, autoPanLng, vp.lat, vp.lng) > 650.0) {
            autoPanLat = vp.lat;
            autoPanLng = vp.lng;
            autoPanStableAtElapsed = now;
            return;
        }
        if (autoPanStableAtElapsed == 0L || (now - autoPanStableAtElapsed) < 1_500L) return;

        lastAutoPrefetchElapsed = now;
        autoPanStableAtElapsed = 0L;
        spotlightFocusLat = vp.lat;
        spotlightFocusLng = vp.lng;
        lastScannedCenterLat = vp.lat;
        lastScannedCenterLng = vp.lng;
        lastScannedHalfLat = Math.max(REGIONAL_HALF_LAT, visHalfLat);
        lastScannedHalfLng = Math.max(REGIONAL_MAX_HALF_LNG, visHalfLng);
        mapAnchorEpoch++;
        busy = true;
        pendingForcePoll = false;
        NET.execute(new ViewportScanTask(vp.lat, vp.lng, visHalfLat, visHalfLng));
    }

    static List<MobileCamera> spotlightCameras(MapViewport vp) {
        if (!ON) return Collections.emptyList();
        double refLat = vp != null ? vp.lat : (!Double.isNaN(fetchedLat) ? fetchedLat : 0.0);
        double refLng = vp != null ? vp.lng : (!Double.isNaN(fetchedLng) ? fetchedLng : 0.0);
        List<MobileCamera> base = cached;
        List<WazeAlerts.Alert> waze = WazeAlerts.activeAlertsSnapshot();
        long qLat = Math.round(refLat * 8.0);
        long qLng = Math.round(refLng * 8.0);
        String key = System.identityHashCode(base) + ":" + MIN_CONFIRMS_IDX + ":"
                + (FILTER_REDLIGHT ? 1 : 0) + ":" + (POLICE ? 1 : 0) + ":" + SOURCE_MODE + ":"
                + (waze != null ? waze.size() : 0) + ":" + qLat + ":" + qLng;
        if (key.equals(memoizedSpotlightKey)) {
            return memoizedSpotlightCams;
        }

        List<MobileCamera> snap = withLiveExternalSources(base, refLat, refLng);
        if (snap.isEmpty()) {
            memoizedSpotlightCams = Collections.emptyList();
            memoizedSpotlightKey = key;
            return memoizedSpotlightCams;
        }
        int minConfs = CONFIRM_THRESHOLDS[MIN_CONFIRMS_IDX];
        List<MobileCamera> out = new ArrayList<>(snap.size());
        for (int i = 0; i < snap.size(); i++) {
            MobileCamera cam = snap.get(i);
            if (!passesTypeAndConfirmFilter(cam, minConfs, FILTER_REDLIGHT, POLICE)) continue;
            out.add(cam);
        }
        List<MobileCamera> unmod = Collections.unmodifiableList(out);
        memoizedSpotlightCams = unmod;
        memoizedSpotlightKey = key;
        return unmod;
    }

    private static void executeViewportScan(double centerLat, double centerLng, double visHalfLat, double visHalfLng) {
        double cosLat = Math.max(0.25, Math.cos(Math.toRadians(centerLat)));
        List<double[]> overviewBoxes = new ArrayList<>(4);
        double covHalfLat = Math.max(REGIONAL_HALF_LAT, visHalfLat);
        double covHalfLng = Math.max(REGIONAL_MAX_HALF_LNG, Math.min(0.295, Math.max(visHalfLng, covHalfLat / cosLat)));

        if (visHalfLat <= 0.175 && visHalfLng <= 0.295) {
            // Always fetch at least a full ~32 km x 34 km regional tile so subsequent pans are 100% cached!
            overviewBoxes.add(new double[]{
                    centerLat - covHalfLat, centerLng - covHalfLng,
                    centerLat + covHalfLat, centerLng + covHalfLng
            });
        } else {
            // Wide metro/region view: 2x2 grid of ~31 km regional boxes (covers ~60 km x 66 km)
            double tileHalfLat = Math.min(0.155, visHalfLat * 0.52);
            double tileHalfLng = Math.min(0.265, visHalfLng * 0.52);
            double stepLat = tileHalfLat * 0.94;
            double stepLng = tileHalfLng * 0.94;
            covHalfLat = stepLat + tileHalfLat;
            covHalfLng = stepLng + tileHalfLng;
            for (int r = -1; r <= 1; r += 2) {
                for (int c = -1; c <= 1; c += 2) {
                    double tLat = centerLat + r * stepLat;
                    double tLng = centerLng + c * stepLng;
                    overviewBoxes.add(new double[]{
                            tLat - tileHalfLat, tLng - tileHalfLng,
                            tLat + tileHalfLat, tLng + tileHalfLng
                    });
                }
            }
        }

        List<MobileCamera> collected = new ArrayList<>();
        List<ClusterPoint> allClusters = new ArrayList<>();
        List<double[]> cleanBoxes = new ArrayList<>();
        boolean anySuccess = false;

        for (int i = 0; i < overviewBoxes.size(); i++) {
            if (i > 0) sleepQuietly(55L);
            double[] bx = overviewBoxes.get(i);
            AtudoParseResult res = requestAndParseBox(bx[0], bx[1], bx[2], bx[3], 14, false, buildMobileTypeQuery());
            if (res != null) {
                anySuccess = true;
                collected.addAll(res.cameras);
                allClusters.addAll(res.clusters);
                if (!res.poisNull && res.clusters.isEmpty() && (!res.cameras.isEmpty() || cached.isEmpty())) {
                    cleanBoxes.add(bx);
                }
            }
        }

        // Drill down into every type=1000 cluster centroid so 100% of grouped cameras are unpacked
        if (!allClusters.isEmpty()) {
            drillDownClusters(allClusters, centerLat, centerLng, cosLat, false,
                    buildMobileTypeQuery(), collected, cleanBoxes, MAX_L1_CLUSTER_DRILLS + 4);
        }

        // Fetch semi-stationary (partly_fixed=1) + optional fixed/section cameras
        fetchFixedAndAdditionalSources(centerLat, centerLng, Math.min(0.14, covHalfLat),
                Math.min(0.24, covHalfLng), cosLat, collected);

        if (anySuccess || !collected.isEmpty()) {
            long nowElapsed = SystemClock.elapsedRealtime();
            long nowWall = System.currentTimeMillis();
            cached = mergeAndDedupe(collected, cached, cleanBoxes, centerLat, centerLng);
            fetchedLat = centerLat;
            fetchedLng = centerLng;
            fetchedHalfLat = covHalfLat;
            fetchedHalfLng = covHalfLng;
            fetchedAtElapsed = nowElapsed;
            fetchedAtWall = nowWall;
            lastScannedCenterLat = centerLat;
            lastScannedCenterLng = centerLng;
            lastScannedHalfLat = covHalfLat;
            lastScannedHalfLng = covHalfLng;
            recordFetchedRegion(centerLat, centerLng, covHalfLat, covHalfLng, nowElapsed, nowWall);
            invalidateMemoizedLists();
            saveWarmCache(centerLat, centerLng, covHalfLat, covHalfLng, nowWall, cached);
            SavedOnMap.refreshNow();
            refreshMapIfNeeded(false);
        }
    }

    // ---- live Google Maps camera reader (Lblyw.d + Laoqa screen probe + bjow fallback) ----

    private static List<Object> orderedCameraCandidates(boolean allowNavTagged) {
        List<Object> primary = new ArrayList<>(MAX_CAM_SLOTS + 3);
        List<Object> secondary = new ArrayList<>(MAX_CAM_SLOTS);
        long cutoff = navEndedAtElapsed;
        synchronized (camSlotRefs) {
            int[] idxs = new int[MAX_CAM_SLOTS];
            for (int i = 0; i < MAX_CAM_SLOTS; i++) idxs[i] = i;
            // Rank slots by most recent true activity (touched by Maps or observed moving),
            // tie-breaking within 80ms by Laoqa primary camera and confirmed movement.
            for (int i = 0; i < MAX_CAM_SLOTS - 1; i++) {
                for (int j = i + 1; j < MAX_CAM_SLOTS; j++) {
                    int a = idxs[i], b = idxs[j];
                    long actA = Math.max(camSlotChangedElapsed[a], camSlotElapsed[a]);
                    long actB = Math.max(camSlotChangedElapsed[b], camSlotElapsed[b]);
                    boolean swap = false;
                    if (Math.abs(actB - actA) > 80L) {
                        swap = actB > actA;
                    } else if (camSlotFromAoqa[b] != camSlotFromAoqa[a]) {
                        swap = camSlotFromAoqa[b];
                    } else if (camSlotActuallyMoved[b] != camSlotActuallyMoved[a]) {
                        swap = camSlotActuallyMoved[b];
                    } else {
                        swap = actB > actA;
                    }
                    if (swap) {
                        idxs[i] = b;
                        idxs[j] = a;
                    }
                }
            }
            for (int k = 0; k < MAX_CAM_SLOTS; k++) {
                int idx = idxs[k];
                Object c = camSlotRefs[idx] != null ? camSlotRefs[idx].get() : null;
                if (c == null) continue;
                boolean staleNav = !navigating && camSlotNav[idx] && cutoff > 0L && camSlotElapsed[idx] <= cutoff + 250L;
                if (staleNav) {
                    if (allowNavTagged) secondary.add(c);
                } else if (!primary.contains(c)) {
                    primary.add(c);
                }
            }
        }
        Object verified = verifiedMapCameraRef.get();
        if (verified != null && !primary.contains(verified) && !secondary.contains(verified)) {
            primary.add(verified);
        }
        Object direct = mapCameraRef.get();
        if (direct != null && !primary.contains(direct) && !secondary.contains(direct)) {
            primary.add(direct);
        }
        Object shared = sharedCameraRef.get();
        if (shared != null && !primary.contains(shared) && !secondary.contains(shared)) {
            secondary.add(shared);
        }
        primary.addAll(secondary);
        return primary;
    }

    /**
     * Orders camera controller candidates by tightest live match against [vp] (so a newly-instantiated
     * or currently active controller matching the rendered frame always beats any stale/lagging snapshot).
     */
    private static List<Object> orderedCameraCandidatesForViewport(MapViewport vp, boolean allowNavTagged, int maxScreenW) {
        List<Object> base = orderedCameraCandidates(allowNavTagged);
        if (vp == null || base.size() <= 1) return base;

        int n = base.size();
        final double[] scores = new double[n];
        final Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) {
            order[i] = i;
            scores[i] = scoreCamMatch(base.get(i), vp, maxScreenW);
        }
        // Simple insertion sort (n <= ~9) so no lambda/comparator class is needed for D8
        for (int i = 1; i < n; i++) {
            int keyIdx = order[i];
            double keyScore = scores[keyIdx];
            int j = i - 1;
            while (j >= 0 && scores[order[j]] > keyScore) {
                order[j + 1] = order[j];
                j--;
            }
            order[j + 1] = keyIdx;
        }
        List<Object> sorted = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            sorted.add(base.get(order[i]));
        }
        return sorted;
    }

    private static Object resolveBoundsConverter() {
        Object conv = boundsConverterRef.get();
        if (conv != null) return conv;
        if (synthesizedBoundsBroken) return null;
        if (synthesizedBoundsConverter != null) return synthesizedBoundsConverter;
        if (boundsConverterInitTried) return null;
        boundsConverterInitTried = true;
        try {
            ClassLoader cl = null;
            Object sample = mapCameraRef.get();
            if (sample == null) sample = sharedCameraRef.get();
            if (sample == null) sample = cameraReaderRef.get();
            if (sample == null) sample = latestVerifiedCamPos;
            if (sample != null) cl = sample.getClass().getClassLoader();
            if (cl == null) return null;

            Class<?> aoqaCls = Class.forName("aoqa", false, cl);
            Object instance = null;
            try {
                Constructor<?>[] ctors = aoqaCls.getDeclaredConstructors();
                for (int i = 0; i < ctors.length; i++) {
                    Class<?>[] pts = ctors[i].getParameterTypes();
                    if (pts.length == 0) {
                        ctors[i].setAccessible(true);
                        instance = ctors[i].newInstance();
                        break;
                    } else if (pts.length == 1 && pts[0] == long.class) {
                        ctors[i].setAccessible(true);
                        instance = ctors[i].newInstance(Long.MAX_VALUE / 4L);
                        break;
                    }
                }
            } catch (Throwable ignored) {}

            if (instance == null) {
                Class<?> unsafeCls = Class.forName("sun.misc.Unsafe");
                Field theUnsafeField = unsafeCls.getDeclaredField("theUnsafe");
                theUnsafeField.setAccessible(true);
                Object unsafe = theUnsafeField.get(null);
                Method alloc = unsafeCls.getMethod("allocateInstance", Class.class);
                instance = alloc.invoke(unsafe, aoqaCls);
            }
            if (instance != null) {
                try {
                    Field fb = aoqaCls.getDeclaredField("b");
                    fb.setAccessible(true);
                    if (fb.getType() == long.class) {
                        fb.setLong(instance, Long.MAX_VALUE / 4L);
                    }
                } catch (Throwable ignored) {}
                synthesizedBoundsConverter = instance;
                return instance;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static double[] queryScreenProbeGeoWithCam(Object cam, Object conv, android.graphics.RectF probeRect) {
        if (cam == null || conv == null || probeRect == null || probeRect.isEmpty()) return null;
        try {
            Method m = boundsRectMethod;
            if (m == null) {
                for (Method cand : conv.getClass().getDeclaredMethods()) {
                    Class<?>[] pt = cand.getParameterTypes();
                    if (pt.length == 2 && pt[1] == android.graphics.RectF.class) {
                        cand.setAccessible(true);
                        m = cand;
                        boundsRectMethod = cand;
                        break;
                    }
                }
            }
            if (m == null || !m.getParameterTypes()[0].isInstance(cam)) return null;

            Object bounds = m.invoke(conv, cam, probeRect);
            if (bounds == null) return null;

            if (boundsSwField == null || boundsNeField == null) {
                Field fa = bounds.getClass().getDeclaredField("a");
                Field fb = bounds.getClass().getDeclaredField("b");
                fa.setAccessible(true);
                fb.setAccessible(true);
                boundsSwField = fa;
                boundsNeField = fb;
            }
            Object sw = boundsSwField.get(bounds);
            Object ne = boundsNeField.get(bounds);
            if (sw == null || ne == null) return null;

            if (boundsLatField == null || boundsLngField == null) {
                Field la = sw.getClass().getDeclaredField("a");
                Field lo = sw.getClass().getDeclaredField("b");
                la.setAccessible(true);
                lo.setAccessible(true);
                boundsLatField = la;
                boundsLngField = lo;
            }
            double latMin = boundsLatField.getDouble(sw);
            double lngMin = boundsLngField.getDouble(sw);
            double latMax = boundsLatField.getDouble(ne);
            double lngMax = boundsLngField.getDouble(ne);
            if (!isValidNonZeroLatLng(latMin, lngMin) || !isValidNonZeroLatLng(latMax, lngMax)) return null;
            if (latMax <= latMin || lngMax <= lngMin) return null;
            return new double[]{latMin, lngMin, latMax, lngMax};
        } catch (Throwable t) {
            if (conv == synthesizedBoundsConverter) {
                synthesizedBoundsBroken = true;
                synthesizedBoundsConverter = null;
            }
            return null;
        }
    }

    private static double mercatorYRad(double latDeg) {
        double clamped = Math.max(-85.0511, Math.min(85.0511, latDeg));
        return Math.log(Math.tan(Math.PI / 4.0 + Math.toRadians(clamped) * 0.5));
    }

    private static double normMercU(double lngDeg) {
        return (lngDeg + 180.0) / 360.0;
    }

    private static double normMercV(double latDeg) {
        double clamped = Math.max(-85.0511, Math.min(85.0511, latDeg));
        return 0.5 - Math.log(Math.tan(Math.PI / 4.0 + Math.toRadians(clamped) * 0.5)) / (2.0 * Math.PI);
    }

    static float lastMeasuredScaleRatio() {
        return lastMeasuredScaleRatio;
    }

    private static MapViewport readCamViewportSafe(Object cam) {
        if (cam == null) return null;
        try {
            Method m = findCamPosMethodForClass(cam.getClass());
            if (m == null) return null;
            Object pos = m.invoke(cam);
            if (pos == null) return null;
            return extractViewportFromPos(pos, 1080, 2200, 2.625f, "camObj");
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static double scoreCamMatch(Object cam, MapViewport vp, int maxScreenW) {
        if (cam == null) return Double.MAX_VALUE;
        if (vp == null) return 0.0;
        MapViewport camVp = readCamViewportSafe(cam);
        if (camVp == null) return 10_000.0; // Unverified slot ranks behind verified matches
        double dz = Math.abs(camVp.zoom - vp.zoom);
        double db = angleDiff(camVp.bearing, vp.bearing);
        double dt = Math.abs(camVp.tilt - vp.tilt);
        double cosLat = Math.max(0.25, Math.cos(Math.toRadians(vp.lat)));
        double worldPx = 256.0 * Math.max(1.0f, vp.density) * Math.pow(2.0, vp.zoom);
        double mpp = (40_075_016.686 * cosLat) / Math.max(1.0, worldPx);
        double distM = distMeters(camVp.lat, camVp.lng, vp.lat, vp.lng);
        double distPx = distM / Math.max(1e-4, mpp);
        return distPx + dz * 450.0 + db * 12.0 + dt * 10.0;
    }

    static float navPivotYFrac() {
        return (navigating || debugNavActive) ? navPivotYFrac : 0.50f;
    }

    private static boolean camMatchesViewport(Object cam, MapViewport vp, int maxScreenW) {
        if (cam == null || vp == null) return true;
        MapViewport camVp = readCamViewportSafe(cam);
        if (camVp == null) return true;
        boolean navTilted = navigating || vp.tilt >= 1.8f;
        if (Math.abs(camVp.zoom - vp.zoom) > (navTilted ? 0.65f : 0.35f)) return false;
        if (angleDiff(camVp.bearing, vp.bearing) > (navTilted ? 22.0 : 8.0)) return false;
        if (Math.abs(camVp.tilt - vp.tilt) > (navTilted ? 14.0f : 6.0f)) return false;
        double cosLat = Math.max(0.25, Math.cos(Math.toRadians(vp.lat)));
        double worldPx = 256.0 * Math.max(1.0f, vp.density) * Math.pow(2.0, vp.zoom);
        double mpp = (40_075_016.686 * cosLat) / Math.max(1.0, worldPx);
        double distFrac = navTilted ? 0.30 : 0.14;
        double minDistM = navTilted ? 120.0 : 25.0;
        double maxDistM = Math.max(minDistM, Math.min(18_000.0, mpp * Math.max(400, maxScreenW) * distFrac));
        return distMeters(camVp.lat, camVp.lng, vp.lat, vp.lng) <= maxDistM;
    }

    private static boolean camWithinPass1Sanity(Object cam, MapViewport vp, int maxScreenW) {
        if (cam == null) return false;
        if (vp == null) return true;
        MapViewport camVp = readCamViewportSafe(cam);
        if (camVp == null) return true;
        // Allow active camera that is 1-3 frames ahead/behind during rapid pan/fling/pinch-zoom,
        // while rejecting completely unrelated cameras (e.g. different city or world-overview thumbnail).
        if (Math.abs(camVp.zoom - vp.zoom) > 1.35f) return false;
        if (angleDiff(camVp.bearing, vp.bearing) > 35.0) return false;
        if (Math.abs(camVp.tilt - vp.tilt) > 22.0f) return false;
        double cosLat = Math.max(0.25, Math.cos(Math.toRadians(vp.lat)));
        double worldPx = 256.0 * Math.max(1.0f, vp.density) * Math.pow(2.0, Math.min(vp.zoom, camVp.zoom));
        double mpp = (40_075_016.686 * cosLat) / Math.max(1.0, worldPx);
        double maxDistM = Math.max(250.0, Math.min(45_000.0, mpp * Math.max(400, maxScreenW) * 0.65));
        return distMeters(camVp.lat, camVp.lng, vp.lat, vp.lng) <= maxDistM;
    }

    private static synchronized void initNativeStgIfNeeded() {
        if (nativeStgInitTried) return;
        nativeStgInitTried = true;
        String stg = parseSpecValue(cameraSpec(), "stg");
        if (stg.isEmpty()) return;
        String[] parts = stg.split(":");
        if (parts.length >= 2) {
            nativeStgMethodName = parts[1];
        }
    }

    private static List<Method> findNativeStgMethodsForClass(Class<?> cls) {
        if (cls == null) return Collections.emptyList();
        List<Method> cachedList = nativeStgMethodsByClass.get(cls);
        if (cachedList != null) return cachedList;
        if (nativeStgClassMisses.containsKey(cls)) return Collections.emptyList();

        initNativeStgIfNeeded();
        List<Method> preferred = new ArrayList<>(2);
        List<Method> others = new ArrayList<>(4);
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            for (Method m : cur.getDeclaredMethods()) {
                if (java.lang.reflect.Modifier.isStatic(m.getModifiers())) continue;
                Class<?> rt = m.getReturnType();
                String rtName = rt.getName();
                boolean validRet = "bjaw".equals(rtName) || "bjbd".equals(rtName) || hasLatLngDoubleFields(rt);
                if (!validRet) continue;
                Class<?>[] pt = m.getParameterTypes();
                boolean validParams = (pt.length == 1 && (pt[0] == PointF.class || pt[0] == Point.class))
                        || (pt.length == 2 && pt[0] == float.class && pt[1] == float.class)
                        || (pt.length == 3 && pt[0] == float.class && pt[1] == float.class && pt[2] == boolean.class)
                        || (pt.length == 2 && pt[0] == int.class && pt[1] == int.class);
                if (!validParams) continue;
                m.setAccessible(true);
                if (!nativeStgMethodName.isEmpty() && m.getName().equals(nativeStgMethodName)) {
                    preferred.add(m);
                } else {
                    others.add(m);
                }
            }
            cur = cur.getSuperclass();
        }
        preferred.addAll(others);
        if (preferred.isEmpty()) {
            nativeStgClassMisses.put(cls, Boolean.TRUE);
            return Collections.emptyList();
        }
        List<Method> unmod = Collections.unmodifiableList(preferred);
        nativeStgMethodsByClass.put(cls, unmod);
        return unmod;
    }

    private static double[] queryScreenPointViaStg(Object cam, float sx, float sy) {
        if (cam == null) return null;
        List<Method> methods = findNativeStgMethodsForClass(cam.getClass());
        for (int i = 0; i < methods.size(); i++) {
            Method m = methods.get(i);
            try {
                Class<?>[] pt = m.getParameterTypes();
                Object res;
                if (pt.length == 1 && pt[0] == PointF.class) {
                    res = m.invoke(cam, new PointF(sx, sy));
                } else if (pt.length == 1 && pt[0] == Point.class) {
                    res = m.invoke(cam, new Point(Math.round(sx), Math.round(sy)));
                } else if (pt.length == 2 && pt[0] == float.class) {
                    res = m.invoke(cam, sx, sy);
                } else if (pt.length == 3 && pt[0] == float.class && pt[2] == boolean.class) {
                    res = m.invoke(cam, sx, sy, Boolean.FALSE);
                } else {
                    res = m.invoke(cam, Math.round(sx), Math.round(sy));
                }
                double[] ll = extractLatLngFromAnyObject(res);
                if (ll != null && Math.abs(ll[0]) <= 85.0511) {
                    return ll;
                }
            } catch (Throwable ignored) {}
        }
        return null;
    }

    /**
     * Exact screen pixel/box geo query using native [stg] first (works even when Laoqa is null)
     * and falling back to Laoqa small-box RectF probe. Returns {lat, lng}.
     */
    private static double[] probeSmallBoxWithCam(Object cam, Object conv, float sx, float sy, float halfBoxPx) {
        double[] stgPt = queryScreenPointViaStg(cam, sx, sy);
        if (stgPt != null) return stgPt;
        if (conv != null) {
            double[] box = queryScreenProbeGeoWithCam(
                    cam, conv, new RectF(sx - halfBoxPx, sy - halfBoxPx, sx + halfBoxPx, sy + halfBoxPx));
            if (box != null) {
                return new double[]{(box[0] + box[2]) * 0.5, (box[1] + box[3]) * 0.5};
            }
        }
        return null;
    }

    private static double[] queryScreenBoxViaStgOrConv(Object cam, Object conv, RectF rect) {
        if (conv != null) {
            double[] box = queryScreenProbeGeoWithCam(cam, conv, rect);
            if (box != null) return box;
        }
        double[] sw = queryScreenPointViaStg(cam, rect.left, rect.bottom);
        double[] ne = queryScreenPointViaStg(cam, rect.right, rect.top);
        if (sw != null && ne != null && ne[0] > sw[0] && ne[1] > sw[1]) {
            return new double[]{sw[0], sw[1], ne[0], ne[1]};
        }
        return null;
    }

    private static double[] getCamBoundsSafe(Object cam) {
        if (cam == null) return null;
        try {
            Class<?> cls = cam.getClass();
            Method bm = mapCamBoundsMethods.get(cls);
            if (bm == null) {
                Class<?> cur = cls;
                while (cur != null && cur != Object.class && bm == null) {
                    for (Method m : cur.getDeclaredMethods()) {
                        if (!java.lang.reflect.Modifier.isStatic(m.getModifiers())
                                && m.getParameterTypes().length == 0
                                && "bjax".equals(m.getReturnType().getName())) {
                            m.setAccessible(true);
                            bm = m;
                            mapCamBoundsMethods.put(cls, m);
                            break;
                        }
                    }
                    cur = cur.getSuperclass();
                }
            }
            if (bm == null) return null;
            Object bounds = bm.invoke(cam);
            if (bounds == null) return null;
            if (boundsSwField == null || boundsNeField == null) {
                Field fa = bounds.getClass().getDeclaredField("a");
                Field fb = bounds.getClass().getDeclaredField("b");
                fa.setAccessible(true);
                fb.setAccessible(true);
                boundsSwField = fa;
                boundsNeField = fb;
            }
            Object sw = boundsSwField.get(bounds);
            Object ne = boundsNeField.get(bounds);
            if (sw == null || ne == null) return null;
            if (boundsLatField == null || boundsLngField == null) {
                Field la = sw.getClass().getDeclaredField("a");
                Field lo = sw.getClass().getDeclaredField("b");
                la.setAccessible(true);
                lo.setAccessible(true);
                boundsLatField = la;
                boundsLngField = lo;
            }
            double swLat = boundsLatField.getDouble(sw);
            double swLng = boundsLngField.getDouble(sw);
            double neLat = boundsLatField.getDouble(ne);
            double neLng = boundsLngField.getDouble(ne);
            if (isValidNonZeroLatLng(swLat, swLng) && isValidNonZeroLatLng(neLat, neLng) && neLat > swLat) {
                return new double[]{swLat, swLng, neLat, neLng};
            }
        } catch (Throwable ignored) {}
        return null;
    }

    /**
     * Resolves whether [cam] uses SurfaceView-local coordinates (offset = mapBoundsPx.left/top)
     * or Decor-window coordinates (offset = 0,0) WITHOUT destructive gts(stg(p)) round-trip cancellation.
     */
    private static void resolveCamLocalOffset(Object cam, Object conv, Method gts,
                                              Rect mapBoundsPx, boolean tilted, int[] outOff) {
        outOff[0] = 0;
        outOff[1] = 0;
        if (cam == null || mapBoundsPx == null) return;
        if (mapBoundsPx.left == 0 && mapBoundsPx.top == 0) return;

        int mw = mapBoundsPx.width();
        int mh = mapBoundsPx.height();
        if (mw <= 0 || mh <= 0) return;

        // Default for Android OpenGL SurfaceView when inset from DecorView is SurfaceView-local.
        boolean isLocal = true;
        double[] bds = !tilted ? getCamBoundsSafe(cam) : null;
        if (bds != null) {
            boolean decided = false;
            if (gts != null) {
                float[] tlPt = new float[2];
                float[] brPt = new float[2];
                try {
                    if (invokeNativeGts(cam, gts, bds[2], bds[1], tlPt)
                            && invokeNativeGts(cam, gts, bds[0], bds[3], brPt)) {
                        float errLocal = Math.abs(tlPt[0]) + Math.abs(tlPt[1])
                                + Math.abs(brPt[0] - mw) + Math.abs(brPt[1] - mh);
                        float errWin = Math.abs(tlPt[0] - mapBoundsPx.left) + Math.abs(tlPt[1] - mapBoundsPx.top)
                                + Math.abs(brPt[0] - mapBoundsPx.right) + Math.abs(brPt[1] - mapBoundsPx.bottom);
                        if (Math.abs(errLocal - errWin) >= 6.0f) {
                            isLocal = errLocal < errWin;
                            decided = true;
                        }
                    }
                } catch (Throwable ignored) {}
            }
            if (!decided) {
                double[] pLocalTop = probeSmallBoxWithCam(cam, conv, mw * 0.5f, 6f, 4f);
                double[] pWinTop = probeSmallBoxWithCam(cam, conv, mapBoundsPx.exactCenterX(), mapBoundsPx.top + 6f, 4f);
                if (pLocalTop != null && pWinTop != null) {
                    double dLocal = Math.abs(pLocalTop[0] - bds[2]);
                    double dWin = Math.abs(pWinTop[0] - bds[2]);
                    if (Math.abs(dLocal - dWin) > 1e-6) {
                        isLocal = dLocal < dWin;
                    }
                }
            }
        }

        if (isLocal) {
            outOff[0] = mapBoundsPx.left;
            outOff[1] = mapBoundsPx.top;
        }
    }

    /**
     * Dual-scale linearity & camera-consistency verified screen probe on [mapBoundsPx] (via Laoqa or stg).
     */
    static boolean queryVerifiedScreenGeoBox(Rect mapBoundsPx, MapViewport vp, RectF probeRectOut, double[] geoOut) {
        if (mapBoundsPx == null || probeRectOut == null || geoOut == null || geoOut.length < 4) return false;
        int mw = mapBoundsPx.width(), mh = mapBoundsPx.height();
        if (mw < 120 || mh < 120) return false;
        Object conv = resolveBoundsConverter();

        float mx = mapBoundsPx.exactCenterX();
        float my = mapBoundsPx.exactCenterY();
        float pw = Math.max(48f, mw * 0.16f);
        float ph = Math.max(48f, mh * 0.16f);
        int[] off = new int[2];

        boolean allowStaleNav = (SystemClock.elapsedRealtime() - navEndedAtElapsed) > 1_200L;
        List<Object> cams = orderedCameraCandidatesForViewport(vp, allowStaleNav, mw);
        for (int i = 0; i < cams.size(); i++) {
            Object cam = cams.get(i);
            if (!camMatchesViewport(cam, vp, mw)) continue;

            resolveCamLocalOffset(cam, conv, null, mapBoundsPx, vp != null && vp.tilt >= 1.5f, off);
            float lmx = mx - off[0];
            float lmy = my - off[1];
            RectF rSmall = new RectF(lmx - pw * 0.5f, lmy - ph * 0.5f, lmx + pw * 0.5f, lmy + ph * 0.5f);
            RectF rLarge = new RectF(lmx - pw, lmy - ph, lmx + pw, lmy + ph);

            double[] gSmall = queryScreenBoxViaStgOrConv(cam, conv, rSmall);
            if (gSmall == null) continue;
            double[] gLarge = queryScreenBoxViaStgOrConv(cam, conv, rLarge);
            if (gLarge == null) continue;

            double dLngSmall = gSmall[3] - gSmall[1];
            double dLngLarge = gLarge[3] - gLarge[1];
            double dMercSmall = mercatorYRad(gSmall[2]) - mercatorYRad(gSmall[0]);
            double dMercLarge = mercatorYRad(gLarge[2]) - mercatorYRad(gLarge[0]);
            if (dLngSmall <= 1e-8 || dMercSmall <= 1e-8 || dLngLarge <= 1e-8 || dMercLarge <= 1e-8) continue;

            double rLng = dLngLarge / dLngSmall;
            double rMerc = dMercLarge / dMercSmall;
            if (rLng < 1.88 || rLng > 2.12 || rMerc < 1.88 || rMerc > 2.12) {
                continue;
            }

            if (vp != null) {
                MapViewport camVp = readCamViewportSafe(cam);
                MapViewport refVp = camVp != null ? camVp : vp;
                boolean flat = Math.min(refVp.bearing, 360f - refVp.bearing) < 1.5f && refVp.tilt < 1.5f;
                if (flat) {
                    float dens = vp.density > 0f ? vp.density : 2.625f;
                    double expectedWorldPx = 256.0 * dens * Math.pow(2.0, refVp.zoom);
                    double probeWorldPx = (pw / dLngSmall) * 360.0;
                    double scaleRatio = probeWorldPx / expectedWorldPx;
                    if (scaleRatio < 0.42 || scaleRatio > 2.35) {
                        continue;
                    }
                    lastMeasuredScaleRatio = (float) scaleRatio;
                }
                double mMinLarge = mercatorYRad(gLarge[0]);
                double vpx = off[0] + rLarge.left + (refVp.lng - gLarge[1]) / dLngLarge * rLarge.width();
                double vpy = off[1] + rLarge.bottom - (mercatorYRad(refVp.lat) - mMinLarge) / dMercLarge * rLarge.height();
                if (vpx < mapBoundsPx.left + mw * 0.08f || vpx > mapBoundsPx.right - mw * 0.08f
                        || vpy < mapBoundsPx.top + mh * 0.06f || vpy > mapBoundsPx.bottom - mh * 0.06f) {
                    continue;
                }
            }

            verifiedMapCameraRef = new WeakReference<>(cam);
            probeRectOut.set(rLarge.left + off[0], rLarge.top + off[1], rLarge.right + off[0], rLarge.bottom + off[1]);
            geoOut[0] = gLarge[0];
            geoOut[1] = gLarge[1];
            geoOut[2] = gLarge[2];
            geoOut[3] = gLarge[3];
            return true;
        }
        return false;
    }

    /**
     * 3-point + midpoint verified screen-to-Mercator affine solver (via native stg or Laoqa)
     * for flat viewports at any bearing. Output coordinates are always in Decor-window space matching [mapBoundsPx].
     * outParams: {cx, cy, uC, vC, invA, invB, invC, invD, worldPxRatio}
     */
    static boolean queryVerifiedAffineGeoTransform(Rect mapBoundsPx, MapViewport vp, double[] outParams) {
        if (mapBoundsPx == null || vp == null || outParams == null || outParams.length < 9) return false;
        if (vp.tilt >= 2.0f) return false;
        int mw = mapBoundsPx.width(), mh = mapBoundsPx.height();
        if (mw < 140 || mh < 140) return false;
        Object conv = resolveBoundsConverter();

        float cx = mapBoundsPx.exactCenterX();
        float cy = mapBoundsPx.exactCenterY();
        float hb = Math.max(8f, Math.min(14f, mw * 0.012f));
        float step = Math.max(72f, Math.min(mw, mh) * 0.16f);
        float dens = vp.density > 0f ? vp.density : 2.625f;
        int[] off = new int[2];

        boolean allowStaleNav = (SystemClock.elapsedRealtime() - navEndedAtElapsed) > 1_200L;
        List<Object> cams = orderedCameraCandidatesForViewport(vp, allowStaleNav, mw);
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < cams.size(); i++) {
                Object cam = cams.get(i);
                if (pass == 0 && !camMatchesViewport(cam, vp, mw)) continue;
                if (pass == 1 && (camMatchesViewport(cam, vp, mw) || !camWithinPass1Sanity(cam, vp, mw))) continue;

                MapViewport camVp = readCamViewportSafe(cam);
                MapViewport refVp = camVp != null ? camVp : vp;
                if (refVp.tilt >= 2.0f) continue;

                resolveCamLocalOffset(cam, conv, null, mapBoundsPx, false, off);
                float lcx = cx - off[0];
                float lcy = cy - off[1];

                double[] pC = probeSmallBoxWithCam(cam, conv, lcx, lcy, hb);
                if (pC == null) continue;
                double[] pX = probeSmallBoxWithCam(cam, conv, lcx + step, lcy, hb);
                if (pX == null) continue;
                double[] pY = probeSmallBoxWithCam(cam, conv, lcx, lcy + step, hb);
                if (pY == null) continue;
                double[] pM = probeSmallBoxWithCam(cam, conv, lcx + step * 0.5f, lcy + step * 0.5f, hb);
                if (pM == null) continue;

                double uC = normMercU(pC[1]);
                double vC = normMercV(pC[0]);
                double uX = normMercU(pX[1]);
                double vX = normMercV(pX[0]);
                double uY = normMercU(pY[1]);
                double vY = normMercV(pY[0]);
                double uM = normMercU(pM[1]);
                double vM = normMercV(pM[0]);

                double dUx = uX - uC;
                if (dUx > 0.5) dUx -= 1.0; else if (dUx < -0.5) dUx += 1.0;
                double dVx = vX - vC;

                double dUy = uY - uC;
                if (dUy > 0.5) dUy -= 1.0; else if (dUy < -0.5) dUy += 1.0;
                double dVy = vY - vC;

                double magX = Math.hypot(dUx, dVx);
                double magY = Math.hypot(dUy, dVy);
                if (magX < 1e-10 || magY < 1e-10) continue;

                double isoRatio = magX / magY;
                if (isoRatio < 0.90 || isoRatio > 1.11) continue;

                // Conformal check: screen +X and +Y axes must map to orthogonal Mercator directions
                double orthoDot = Math.abs((dUx * dUy + dVx * dVy) / (magX * magY));
                if (orthoDot > 0.14) continue;

                double expectedWorldPx = 256.0 * dens * Math.pow(2.0, refVp.zoom);
                double measuredWorldPx = step / magX;
                double scaleRatio = measuredWorldPx / expectedWorldPx;
                if (scaleRatio < 0.42 || scaleRatio > 2.35) continue;

                // Verify bearing direction consistency (East = (+1, 0) in Mercator should rotate by -bearing)
                double expCos = Math.cos(Math.toRadians(refVp.bearing));
                double expSin = Math.sin(Math.toRadians(refVp.bearing));
                double brgDot = (dUx / magX) * expCos + (dVx / magX) * expSin;
                if (brgDot < 0.85) continue;

                double a = dUx / step;
                double b = dUy / step;
                double c = dVx / step;
                double d = dVy / step;
                double det = a * d - b * c;
                if (Math.abs(det) < 1e-18) continue;

                double invA = d / det;
                double invB = -b / det;
                double invC = -c / det;
                double invD = a / det;

                // Verify midpoint linearity in pixels (< 4 px error)
                double predUm = uC + 0.5 * dUx + 0.5 * dUy;
                double predVm = vC + 0.5 * dVx + 0.5 * dVy;
                double errU = predUm - uM;
                if (errU > 0.5) errU -= 1.0; else if (errU < -0.5) errU += 1.0;
                double errV = predVm - vM;
                double errPx = Math.hypot(invA * errU + invB * errV, invC * errU + invD * errV);
                if (errPx > 4.0) continue;

                // Verify camera target lands inside map surface (allowing generous bottom-sheet/search-bar padding)
                double duVp = normMercU(refVp.lng) - uC;
                if (duVp > 0.5) duVp -= 1.0; else if (duVp < -0.5) duVp += 1.0;
                double dvVp = normMercV(refVp.lat) - vC;
                double vpx = cx + invA * duVp + invB * dvVp;
                double vpy = cy + invC * duVp + invD * dvVp;
                if (vpx < mapBoundsPx.left + mw * 0.08f || vpx > mapBoundsPx.right - mw * 0.08f
                        || vpy < mapBoundsPx.top + mh * 0.06f || vpy > mapBoundsPx.bottom - mh * 0.06f) {
                    continue;
                }

                verifiedMapCameraRef = new WeakReference<>(cam);
                if (refVp.tilt < 1.5f) {
                    lastMeasuredScaleRatio = (float) scaleRatio;
                }
                outParams[0] = cx;
                outParams[1] = cy;
                outParams[2] = uC;
                outParams[3] = vC;
                outParams[4] = invA;
                outParams[5] = invB;
                outParams[6] = invC;
                outParams[7] = invD;
                outParams[8] = scaleRatio;
                return true;
            }
        }
        return false;
    }

    /**
     * Queries a small centered screen point/rect via verified camera & stg/Laoqa to locate the
     * exact geo coordinate under the center of [mapBoundsPx] even when tilted or rotated.
     */
    static double[] queryCenterPointGeo(Rect mapBoundsPx, float boxPx, MapViewport vp) {
        if (mapBoundsPx == null || mapBoundsPx.width() <= 0 || mapBoundsPx.height() <= 0) return null;
        Object conv = resolveBoundsConverter();
        float halfBox = Math.max(6f, boxPx * 0.5f);
        float cx = mapBoundsPx.exactCenterX();
        float cy = mapBoundsPx.exactCenterY();
        int[] off = new int[2];
        double maxDistM = 4_500.0;
        int screenW = Math.max(400, mapBoundsPx.width());
        if (vp != null) {
            screenW = Math.max(400, vp.widthPx);
            double cosLat = Math.max(0.25, Math.cos(Math.toRadians(vp.lat)));
            double worldPx = 256.0 * Math.max(1.0f, vp.density) * Math.pow(2.0, vp.zoom);
            double metersPerPx = (40_075_016.686 * cosLat) / Math.max(1.0, worldPx);
            double maxDimPx = Math.max(320, Math.max(vp.widthPx, vp.heightPx));
            maxDistM = Math.max(35.0, Math.min(8_000.0, maxDimPx * metersPerPx * 0.42));
        }

        Object preferred = verifiedMapCameraRef.get();
        if (preferred != null && camMatchesViewport(preferred, vp, screenW)) {
            resolveCamLocalOffset(preferred, conv, null, mapBoundsPx, vp != null && vp.tilt >= 1.5f, off);
            double[] p = probeSmallBoxWithCam(preferred, conv, cx - off[0], cy - off[1], halfBox);
            if (p != null && (vp == null || distMeters(p[0], p[1], vp.lat, vp.lng) <= maxDistM)) {
                return new double[]{p[0], p[1], p[0], p[1]};
            }
        }
        List<Object> cams = orderedCameraCandidatesForViewport(vp, true, screenW);
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < cams.size(); i++) {
                Object cam = cams.get(i);
                if (pass == 0 && !camMatchesViewport(cam, vp, screenW)) continue;
                if (pass == 1 && (camMatchesViewport(cam, vp, screenW) || !camWithinPass1Sanity(cam, vp, screenW))) continue;
                resolveCamLocalOffset(cam, conv, null, mapBoundsPx, vp != null && vp.tilt >= 1.5f, off);
                double[] p = probeSmallBoxWithCam(cam, conv, cx - off[0], cy - off[1], halfBox);
                if (p != null && (vp == null || distMeters(p[0], p[1], vp.lat, vp.lng) <= maxDistM)) {
                    return new double[]{p[0], p[1], p[0], p[1]};
                }
            }
        }
        return null;
    }

    static double[] queryCenterPointGeo(float cx, float cy, float boxPx, MapViewport vp) {
        return queryCenterPointGeo(new Rect(0, 0, Math.round(cx * 2f), Math.round(cy * 2f)), boxPx, vp);
    }

    private static boolean verifyCoordInstance(Object inst) {
        if (inst == null) return false;
        double[] ll = extractLatLngFromAnyObject(inst);
        return ll != null && Math.abs(ll[0] - 52.5200) < 0.002 && Math.abs(ll[1] - 13.4050) < 0.002;
    }

    private static void bindVerifiedCoordType(ClassLoader cl, String clsName, boolean isPoint) {
        try {
            Class<?> paramCls = Class.forName(clsName, false, cl);
            Constructor<?> foundCtor = null;
            Method foundFactory = null;
            try {
                Constructor<?> c = paramCls.getDeclaredConstructor(double.class, double.class);
                c.setAccessible(true);
                if (verifyCoordInstance(c.newInstance(52.5200, 13.4050))) {
                    foundCtor = c;
                }
            } catch (Throwable ignored) {}
            if (foundCtor == null) {
                for (Method fm : paramCls.getDeclaredMethods()) {
                    if (java.lang.reflect.Modifier.isStatic(fm.getModifiers())
                            && fm.getReturnType() == paramCls
                            && fm.getParameterTypes().length == 2
                            && fm.getParameterTypes()[0] == double.class
                            && fm.getParameterTypes()[1] == double.class) {
                        try {
                            fm.setAccessible(true);
                            if (verifyCoordInstance(fm.invoke(null, 52.5200, 13.4050))) {
                                foundFactory = fm;
                                break;
                            }
                        } catch (Throwable ignored) {}
                    }
                }
            }
            if (foundCtor != null || foundFactory != null) {
                if (isPoint) {
                    nativeGtsPointClass = paramCls;
                    nativeGtsPointCtor = foundCtor;
                    nativeGtsPointFactory = foundFactory;
                } else {
                    nativeGtsLatLngClass = paramCls;
                    nativeGtsLatLngCtor = foundCtor;
                    nativeGtsLatLngFactory = foundFactory;
                }
            }
        } catch (Throwable ignored) {}
    }

    private static synchronized void initNativeGeoCoordIfNeeded(ClassLoader cl) {
        if (nativeGtsCoordInitTried || cl == null) return;
        nativeGtsCoordInitTried = true;
        String gts = parseSpecValue(cameraSpec(), "gts");
        if (!gts.isEmpty()) {
            String[] parts = gts.split(":");
            if (parts.length >= 2) {
                nativeGtsMethodName = parts[1];
            }
            if (parts.length >= 3) {
                String paramDesc = parts[2];
                String paramClsName = paramDesc.startsWith("L") && paramDesc.endsWith(";")
                        ? paramDesc.substring(1, paramDesc.length() - 1).replace('/', '.')
                        : paramDesc;
                if (!"bjaw".equals(paramClsName) && !"bjbd".equals(paramClsName)) {
                    bindVerifiedCoordType(cl, paramClsName, false);
                }
            }
        }
        if (nativeGtsLatLngClass == null) {
            bindVerifiedCoordType(cl, "bjaw", false);
        }
        if (nativeGtsPointClass == null) {
            bindVerifiedCoordType(cl, "bjbd", true);
        }
    }

    private static boolean isSupportedCoordParamClass(Class<?> c) {
        return (nativeGtsLatLngClass != null && c == nativeGtsLatLngClass)
                || (nativeGtsPointClass != null && c == nativeGtsPointClass);
    }

    private static List<Method> findAllNativeGtsMethodsForClass(Class<?> cls) {
        if (cls == null) return Collections.emptyList();
        List<Method> cachedAll = nativeGtsAllMethodsByClass.get(cls);
        if (cachedAll != null) return cachedAll;
        if (nativeGtsClassMisses.containsKey(cls)) return Collections.emptyList();

        if (!nativeGtsCoordInitTried) {
            initNativeGeoCoordIfNeeded(cls.getClassLoader());
        }
        if (nativeGtsLatLngClass == null && nativeGtsPointClass == null) {
            nativeGtsClassMisses.put(cls, Boolean.TRUE);
            return Collections.emptyList();
        }

        List<Method> preferred = new ArrayList<>(2);
        List<Method> others = new ArrayList<>(6);
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            for (Method m : cur.getDeclaredMethods()) {
                if (java.lang.reflect.Modifier.isStatic(m.getModifiers())) continue;
                Class<?>[] pt = m.getParameterTypes();
                Class<?> rt = m.getReturnType();
                boolean valid1 = pt.length == 1
                        && isSupportedCoordParamClass(pt[0])
                        && (rt == PointF.class || rt == Point.class || rt == float[].class);
                boolean valid2 = pt.length == 2
                        && isSupportedCoordParamClass(pt[0])
                        && (pt[1] == PointF.class || pt[1] == Point.class || pt[1] == float[].class)
                        && (rt == boolean.class || rt == void.class);
                if (!valid1 && !valid2) continue;
                m.setAccessible(true);
                if (!nativeGtsMethodName.isEmpty() && m.getName().equals(nativeGtsMethodName)) {
                    preferred.add(m);
                } else {
                    others.add(m);
                }
            }
            cur = cur.getSuperclass();
        }
        preferred.addAll(others);
        if (preferred.isEmpty()) {
            nativeGtsClassMisses.put(cls, Boolean.TRUE);
            return Collections.emptyList();
        }
        List<Method> unmod = Collections.unmodifiableList(preferred);
        nativeGtsAllMethodsByClass.put(cls, unmod);
        return unmod;
    }

    private static Method findNativeGtsMethodForClass(Class<?> cls) {
        if (cls == null) return null;
        Method cachedM = nativeGtsMethodsByClass.get(cls);
        if (cachedM != null) return cachedM;
        List<Method> all = findAllNativeGtsMethodsForClass(cls);
        if (all.isEmpty()) return null;
        return all.get(0);
    }

    private static Object makeNativeCoordForClass(Class<?> paramCls, double lat, double lng) throws Exception {
        if (paramCls == nativeGtsLatLngClass) {
            if (nativeGtsLatLngCtor != null) return nativeGtsLatLngCtor.newInstance(lat, lng);
            if (nativeGtsLatLngFactory != null) return nativeGtsLatLngFactory.invoke(null, lat, lng);
        }
        if (paramCls == nativeGtsPointClass) {
            if (nativeGtsPointCtor != null) return nativeGtsPointCtor.newInstance(lat, lng);
            if (nativeGtsPointFactory != null) return nativeGtsPointFactory.invoke(null, lat, lng);
        }
        return null;
    }

    private static boolean extractScreenXY(Object res, float[] outXY) {
        if (res instanceof PointF) {
            PointF pf = (PointF) res;
            outXY[0] = pf.x;
            outXY[1] = pf.y;
            return !Float.isNaN(pf.x) && !Float.isNaN(pf.y) && !Float.isInfinite(pf.x) && !Float.isInfinite(pf.y);
        }
        if (res instanceof Point) {
            Point p = (Point) res;
            outXY[0] = p.x;
            outXY[1] = p.y;
            return true;
        }
        if (res instanceof float[]) {
            float[] f = (float[]) res;
            if (f.length >= 2 && !Float.isNaN(f[0]) && !Float.isNaN(f[1]) && !Float.isInfinite(f[0]) && !Float.isInfinite(f[1])) {
                outXY[0] = f[0];
                outXY[1] = f[1];
                return true;
            }
        }
        return false;
    }

    private static boolean invokeNativeGts(Object cam, Method gts, double lat, double lng, float[] outXY) throws Exception {
        Class<?>[] pt = gts.getParameterTypes();
        Object arg0 = makeNativeCoordForClass(pt[0], lat, lng);
        if (arg0 == null) return false;
        if (pt.length == 1) {
            return extractScreenXY(gts.invoke(cam, arg0), outXY);
        }
        if (pt.length == 2) {
            Object outBuf;
            if (pt[1] == PointF.class) outBuf = new PointF();
            else if (pt[1] == Point.class) outBuf = new Point();
            else if (pt[1] == float[].class) outBuf = new float[4];
            else return false;
            Object ret = gts.invoke(cam, arg0, outBuf);
            if (gts.getReturnType() == boolean.class && Boolean.FALSE.equals(ret)) {
                return false;
            }
            return extractScreenXY(outBuf, outXY);
        }
        return false;
    }

    /**
     * Attempts Google Maps' native geo->screen projection per camera subclass, live-verified via
     * 2D conformal isotropy + bearing + stg inverse check, and calibrated cleanly for SurfaceView origin.
     */
    static Object resolveNativeProjector(MapViewport vp, Rect mapBoundsPx) {
        if (vp == null || mapBoundsPx == null) return null;
        if ("debugSim".equals(vp.source) || "gpsNav".equals(vp.source)) return null;
        int mw = mapBoundsPx.width(), mh = mapBoundsPx.height();
        if (mw < 120 || mh < 120) return null;

        boolean allowStaleNav = navigating || (SystemClock.elapsedRealtime() - navEndedAtElapsed) > 1_200L;
        List<Object> cams = orderedCameraCandidatesForViewport(vp, allowStaleNav, mw);
        if (cams.isEmpty()) return null;

        Object conv = resolveBoundsConverter();
        float[] p0 = new float[2];
        float[] p1 = new float[2];
        float[] p2 = new float[2];
        int[] off = new int[2];

        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < cams.size(); i++) {
                Object cam = cams.get(i);
                if (cam == null) continue;
                if (pass == 0 && !camMatchesViewport(cam, vp, mw)) continue;
                if (pass == 1 && (camMatchesViewport(cam, vp, mw) || !camWithinPass1Sanity(cam, vp, mw))) continue;
                List<Method> gtsCandidates = findAllNativeGtsMethodsForClass(cam.getClass());
                if (gtsCandidates.isEmpty()) continue;

                MapViewport camVp = readCamViewportSafe(cam);
                MapViewport refVp = camVp != null ? camVp : vp;
                boolean tiltedNav = navigating || refVp.tilt > 2.0f || vp.tilt > 2.0f;

                double cosLat = Math.max(0.25, Math.cos(Math.toRadians(refVp.lat)));
                double worldPx = 256.0 * Math.max(1.0f, vp.density) * Math.pow(2.0, refVp.zoom);
                double mpp = (40_075_016.686 * cosLat) / Math.max(1.0, worldPx);
                double dLngStep = Math.max(1e-5, 80.0 / worldPx * 360.0);
                double dLatStep = dLngStep * cosLat;
                double expCos = Math.cos(Math.toRadians(refVp.bearing));
                double expSin = -Math.sin(Math.toRadians(refVp.bearing));

                float minX = mapBoundsPx.left + mw * 0.08f;
                float maxX = mapBoundsPx.right - mw * 0.08f;
                float minY = mapBoundsPx.top + mh * 0.06f;
                float maxY = mapBoundsPx.bottom - mh * 0.06f;
                double minRatio = tiltedNav ? 0.30 : 0.42;
                double maxRatio = tiltedNav ? 2.45 : 2.35;
                double minDot = tiltedNav ? 0.72 : 0.90;

                for (int mIdx = 0; mIdx < gtsCandidates.size(); mIdx++) {
                    Method gts = gtsCandidates.get(mIdx);
                    try {
                        if (!invokeNativeGts(cam, gts, refVp.lat, refVp.lng, p0)) continue;
                        if (!invokeNativeGts(cam, gts, refVp.lat, refVp.lng + dLngStep, p1)) continue;

                        double dx = p1[0] - p0[0];
                        double dy = p1[1] - p0[1];
                        double distPx = Math.hypot(dx, dy);
                        if (distPx < 4.5) continue;
                        double ratio = distPx / 80.0;
                        if (ratio < minRatio || ratio > maxRatio) continue;

                        double dot = (dx / distPx) * expCos + (dy / distPx) * expSin;
                        if (dot < minDot) continue;

                        // Flat-mode 2D conformal verification: North step (+dLat) must have matching scale & 90° angle
                        if (!tiltedNav) {
                            if (!invokeNativeGts(cam, gts, refVp.lat + dLatStep, refVp.lng, p2)) continue;
                            double dx2 = p2[0] - p0[0];
                            double dy2 = p2[1] - p0[1];
                            double distPx2 = Math.hypot(dx2, dy2);
                            if (distPx2 < 4.5) continue;
                            double iso = distPx / distPx2;
                            if (iso < 0.86 || iso > 1.16) continue;
                            double ortho = Math.abs((dx * dx2 + dy * dy2) / (distPx * distPx2));
                            if (ortho > 0.16) continue;
                        }

                        resolveCamLocalOffset(cam, conv, gts, mapBoundsPx, tiltedNav, off);
                        int offX = off[0];
                        int offY = off[1];

                        float gx = p0[0] + offX;
                        float gy = p0[1] + offY;
                        if (gx < minX || gx > maxX || gy < minY || gy > maxY) {
                            continue;
                        }

                        // Inverse cross-check against native stg in raw gts coordinate space
                        double[] invRaw = queryScreenPointViaStg(cam, p0[0], p0[1]);
                        double[] invWin = (offX != 0 || offY != 0) ? queryScreenPointViaStg(cam, gx, gy) : null;
                        if (invRaw != null || invWin != null) {
                            double errRaw = invRaw != null
                                    ? Math.min(
                                        distMeters(invRaw[0], invRaw[1], vp.lat, vp.lng),
                                        distMeters(invRaw[0], invRaw[1], refVp.lat, refVp.lng)) / Math.max(1e-4, mpp)
                                    : Double.MAX_VALUE;
                            double errWin = invWin != null
                                    ? Math.min(
                                        distMeters(invWin[0], invWin[1], vp.lat, vp.lng),
                                        distMeters(invWin[0], invWin[1], refVp.lat, refVp.lng)) / Math.max(1e-4, mpp)
                                    : Double.MAX_VALUE;
                            if (Math.min(errRaw, errWin) > (tiltedNav ? 55.0 : 26.0)) {
                                continue;
                            }
                        }

                        if (tiltedNav) {
                            float frac = (gy - mapBoundsPx.top) / Math.max(1f, (float) mh);
                            if (frac >= 0.48f && frac <= 0.88f) {
                                navPivotYFrac = frac;
                            }
                        } else if (refVp.tilt < 1.5f) {
                            // Only record flat conformal scale ratio so tilted foreshortening never poisons fallback scale
                            lastMeasuredScaleRatio = (float) ratio;
                        }

                        nativeGtsMethodsByClass.put(cam.getClass(), gts);
                        nativeGtsOffsetX = offX;
                        nativeGtsOffsetY = offY;
                        nativeGtsVerifiedCamHash = System.identityHashCode(cam);
                        verifiedMapCameraRef = new WeakReference<>(cam);
                        return cam;
                    } catch (Throwable ignored) {}
                }
            }
        }
        return null;
    }

    static boolean projectNativeGeoToScreen(Object cam, double lat, double lng, float[] outXY) {
        if (cam == null) return false;
        Method gts = findNativeGtsMethodForClass(cam.getClass());
        if (gts == null) return false;
        try {
            if (!invokeNativeGts(cam, gts, lat, lng, outXY)) return false;
            if (System.identityHashCode(cam) == nativeGtsVerifiedCamHash) {
                outXY[0] += nativeGtsOffsetX;
                outXY[1] += nativeGtsOffsetY;
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Exact 5-point verified 2D planar projective homography via native stg or Laoqa for
     * tilted 3D cameras AND flat padded cameras. Outputs Decor-window coords matching [mapBoundsPx].
     * outParams[0..7] = H matrix coefficients, [8] = uRef, [9] = vRef, [10] = worldScale.
     */
    static boolean queryVerifiedTiltedHomography(Rect mapBoundsPx, MapViewport vp, double[] outParams) {
        if (mapBoundsPx == null || vp == null || outParams == null || outParams.length < 11) return false;
        if ("debugSim".equals(vp.source) || "gpsNav".equals(vp.source)) return false;
        int mw = mapBoundsPx.width(), mh = mapBoundsPx.height();
        if (mw < 140 || mh < 140) return false;

        long now = SystemClock.elapsedRealtime();
        if (cachedHomValid
                && cachedHomW == mw && cachedHomH == mh
                && (now - cachedHomElapsed) <= (navigating ? 120L : 40L)
                && !Double.isNaN(cachedHomLat)
                && distMeters(vp.lat, vp.lng, cachedHomLat, cachedHomLng) <= 0.10
                && Math.abs(vp.zoom - cachedHomZoom) <= 0.001f
                && angleDiff(vp.bearing, cachedHomBearing) <= 0.05
                && Math.abs(vp.tilt - cachedHomTilt) <= 0.05f) {
            System.arraycopy(cachedHomParams, 0, outParams, 0, 11);
            return true;
        }

        Object conv = resolveBoundsConverter();

        // 4 points across the visible mid/lower road plane + 5th center verification point (in Decor-window coords)
        float hb = Math.max(8f, Math.min(13f, mw * 0.012f));
        float[] sxPts = {
                mapBoundsPx.left + mw * 0.28f,
                mapBoundsPx.left + mw * 0.72f,
                mapBoundsPx.left + mw * 0.24f,
                mapBoundsPx.left + mw * 0.76f,
                mapBoundsPx.left + mw * 0.50f
        };
        float[] syPts = {
                mapBoundsPx.top + mh * 0.44f,
                mapBoundsPx.top + mh * 0.44f,
                mapBoundsPx.top + mh * 0.72f,
                mapBoundsPx.top + mh * 0.72f,
                mapBoundsPx.top + mh * 0.58f
        };

        float dens = vp.density > 0f ? vp.density : 2.625f;
        boolean allowStaleNav = navigating || (now - navEndedAtElapsed) > 1_200L;
        List<Object> cams = orderedCameraCandidatesForViewport(vp, allowStaleNav, mw);

        double[][] ptsLL = new double[5][];
        double[] X = new double[5];
        double[] Y = new double[5];
        double[][] matA = new double[8][8];
        double[] vecB = new double[8];
        double[] hSol = new double[8];
        double[] candidateOut = new double[11];
        float[] testXY = new float[2];
        int[] off = new int[2];

        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < cams.size(); i++) {
                Object cam = cams.get(i);
                if (pass == 0 && !camMatchesViewport(cam, vp, mw)) continue;
                if (pass == 1 && (camMatchesViewport(cam, vp, mw) || !camWithinPass1Sanity(cam, vp, mw))) continue;

                MapViewport camVp = readCamViewportSafe(cam);
                MapViewport refVp = camVp != null ? camVp : vp;
                double worldScale = 256.0 * dens * Math.pow(2.0, refVp.zoom);

                resolveCamLocalOffset(cam, conv, null, mapBoundsPx, refVp.tilt >= 1.5f, off);

                boolean allOk = true;
                for (int p = 0; p < 5; p++) {
                    ptsLL[p] = probeSmallBoxWithCam(cam, conv, sxPts[p] - off[0], syPts[p] - off[1], hb);
                    if (ptsLL[p] == null) {
                        allOk = false;
                        break;
                    }
                }
                if (!allOk) continue;

                double uRef = normMercU(ptsLL[4][1]);
                double vRef = normMercV(ptsLL[4][0]);
                for (int p = 0; p < 5; p++) {
                    double u = normMercU(ptsLL[p][1]);
                    double v = normMercV(ptsLL[p][0]);
                    double du = u - uRef;
                    if (du > 0.5) du -= 1.0; else if (du < -0.5) du += 1.0;
                    double dv = v - vRef;
                    X[p] = du * worldScale;
                    Y[p] = dv * worldScale;
                }

                // Build 8x8 linear system from points 0..3 mapping geo -> Decor-window (sxPts, syPts)
                for (int r = 0; r < 8; r++) {
                    for (int c = 0; c < 8; c++) matA[r][c] = 0.0;
                }
                for (int p = 0; p < 4; p++) {
                    double xp = X[p], yp = Y[p], sx = sxPts[p], sy = syPts[p];
                    int r0 = p * 2;
                    int r1 = r0 + 1;
                    matA[r0][0] = xp; matA[r0][1] = yp; matA[r0][2] = 1.0;
                    matA[r0][6] = -xp * sx; matA[r0][7] = -yp * sx;
                    vecB[r0] = sx;

                    matA[r1][3] = xp; matA[r1][4] = yp; matA[r1][5] = 1.0;
                    matA[r1][6] = -xp * sy; matA[r1][7] = -yp * sy;
                    vecB[r1] = sy;
                }

                if (!solveLinearSystem(matA, vecB, hSol, 8)) continue;

                for (int k = 0; k < 8; k++) candidateOut[k] = hSol[k];
                candidateOut[8] = uRef;
                candidateOut[9] = vRef;
                candidateOut[10] = worldScale;

                // Verify 5th center point accuracy (< 8 px residual)
                if (!projectHomography(candidateOut, ptsLL[4][0], ptsLL[4][1], testXY)) continue;
                if (Math.hypot(testXY[0] - sxPts[4], testXY[1] - syPts[4]) > 8.0) continue;

                // Verify camera target projects inside expanded map viewport
                if (!projectHomography(candidateOut, refVp.lat, refVp.lng, testXY)) continue;
                if (testXY[0] < mapBoundsPx.left - mw * 0.18f || testXY[0] > mapBoundsPx.right + mw * 0.18f
                        || testXY[1] < mapBoundsPx.top - mh * 0.18f || testXY[1] > mapBoundsPx.bottom + mh * 0.30f) {
                    continue;
                }

                if (navigating || refVp.tilt >= 1.8f) {
                    float frac = (testXY[1] - mapBoundsPx.top) / Math.max(1f, (float) mh);
                    if (frac >= 0.48f && frac <= 0.88f) {
                        navPivotYFrac = frac;
                    }
                }

                verifiedMapCameraRef = new WeakReference<>(cam);
                System.arraycopy(candidateOut, 0, outParams, 0, 11);
                System.arraycopy(candidateOut, 0, cachedHomParams, 0, 11);
                cachedHomCamHash = System.identityHashCode(cam);
                cachedHomW = mw;
                cachedHomH = mh;
                cachedHomLat = refVp.lat;
                cachedHomLng = refVp.lng;
                cachedHomZoom = refVp.zoom;
                cachedHomBearing = refVp.bearing;
                cachedHomTilt = refVp.tilt;
                cachedHomElapsed = now;
                cachedHomValid = true;
                return true;
            }
        }

        // Brief 450ms grace reuse ONLY during active navigation if live camera probe stalls mid-turn
        // (never reuse stale homography on main-map scroll/zoom where user can pan/pinch rapidly)
        if (navigating
                && cachedHomValid
                && cachedHomW == mw && cachedHomH == mh
                && (now - cachedHomElapsed) <= 450L
                && !Double.isNaN(cachedHomLat)
                && distMeters(vp.lat, vp.lng, cachedHomLat, cachedHomLng) <= 22.0
                && Math.abs(vp.zoom - cachedHomZoom) <= 0.35f
                && angleDiff(vp.bearing, cachedHomBearing) <= 10.0) {
            System.arraycopy(cachedHomParams, 0, outParams, 0, 11);
            return true;
        }
        return false;
    }

    static boolean projectHomography(double[] h, double lat, double lng, float[] outXY) {
        if (h == null || h.length < 11) return false;
        double du = normMercU(lng) - h[8];
        if (du > 0.5) du -= 1.0; else if (du < -0.5) du += 1.0;
        double dv = normMercV(lat) - h[9];
        double x = du * h[10];
        double y = dv * h[10];
        double w = h[6] * x + h[7] * y + 1.0;
        if (w <= 0.08) return false; // at or behind projective horizon
        float sx = (float) ((h[0] * x + h[1] * y + h[2]) / w);
        float sy = (float) ((h[3] * x + h[4] * y + h[5]) / w);
        if (Float.isNaN(sx) || Float.isNaN(sy) || Float.isInfinite(sx) || Float.isInfinite(sy)) return false;
        outXY[0] = sx;
        outXY[1] = sy;
        return true;
    }

    private static boolean solveLinearSystem(double[][] a, double[] b, double[] x, int n) {
        for (int col = 0; col < n; col++) {
            int piv = col;
            double bestAbs = Math.abs(a[col][col]);
            for (int r = col + 1; r < n; r++) {
                double v = Math.abs(a[r][col]);
                if (v > bestAbs) {
                    bestAbs = v;
                    piv = r;
                }
            }
            if (bestAbs < 1e-11) return false;
            if (piv != col) {
                double[] tmpR = a[col]; a[col] = a[piv]; a[piv] = tmpR;
                double tmpB = b[col]; b[col] = b[piv]; b[piv] = tmpB;
            }
            double diag = a[col][col];
            for (int r = col + 1; r < n; r++) {
                double factor = a[r][col] / diag;
                if (factor == 0.0) continue;
                for (int c = col; c < n; c++) {
                    a[r][c] -= factor * a[col][c];
                }
                b[r] -= factor * b[col];
            }
        }
        for (int r = n - 1; r >= 0; r--) {
            double sum = b[r];
            for (int c = r + 1; c < n; c++) {
                sum -= a[r][c] * x[c];
            }
            x[r] = sum / a[r][r];
        }
        return true;
    }

    private static void updateReaderChangeClockIfMoved(Object pos) {
        if (pos == null) return;
        try {
            MapViewport vp = extractViewportFromPos(pos, 1080, 2200, 2.625f, "reader");
            if (vp == null) return;
            boolean changed = Double.isNaN(readerLastLat)
                    || Math.abs(vp.lat - readerLastLat) > 1.5e-6
                    || Math.abs(vp.lng - readerLastLng) > 1.5e-6
                    || Math.abs(vp.zoom - readerLastZoom) > 0.004f
                    || Math.abs(vp.bearing - readerLastBearing) > 0.15f
                    || Math.abs(vp.tilt - readerLastTilt) > 0.15f;
            if (changed) {
                readerLastLat = vp.lat;
                readerLastLng = vp.lng;
                readerLastZoom = vp.zoom;
                readerLastBearing = vp.bearing;
                readerLastTilt = vp.tilt;
                readerChangedElapsed = SystemClock.elapsedRealtime();
                MobileCameraOverlay.notifyCameraActivity();
            }
        } catch (Throwable ignored) {}
    }

    private static Object readPosFromCameraReader(Object reader) {
        if (reader == null) return null;
        try {
            if (camOptionalField == null) {
                String optName = parseSpecValue(cameraSpec(), "crd");
                if (optName.isEmpty()) optName = "d";
                Field fd = reader.getClass().getDeclaredField(optName);
                fd.setAccessible(true);
                camOptionalField = fd;
            }
            Object opt = camOptionalField.get(reader);
            if (opt != null) {
                if (optIsPresentMethod == null) {
                    optIsPresentMethod = opt.getClass().getMethod("isPresent");
                    optGetMethod = opt.getClass().getMethod("get");
                }
                if (Boolean.TRUE.equals(optIsPresentMethod.invoke(opt))) {
                    Object pos = optGetMethod.invoke(opt);
                    if (pos != null) {
                        latestVerifiedCamPos = pos;
                        updateReaderChangeClockIfMoved(pos);
                        return pos;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static Object resolveCameraReader() {
        Object reader = cameraReaderRef.get();
        if (reader == null) {
            Object camCtrl = sharedCameraRef.get();
            if (camCtrl == null) {
                camCtrl = Shapes.navShared();
                if (camCtrl != null) sharedCameraRef = new WeakReference<>(camCtrl);
            }
            if (camCtrl != null) {
                try {
                    if (camReaderField == null) {
                        String rxName = parseSpecValue(cameraSpec(), "crx");
                        if (rxName.isEmpty()) rxName = "x";
                        Field fx = camCtrl.getClass().getDeclaredField(rxName);
                        fx.setAccessible(true);
                        camReaderField = fx;
                    }
                    reader = camReaderField.get(camCtrl);
                    if (reader != null) cameraReaderRef = new WeakReference<>(reader);
                } catch (Throwable ignored) {}
            }
        }
        return reader;
    }

    private static Method findCamPosMethodForClass(Class<?> cls) {
        Method cachedM = mapCamPosMethods.get(cls);
        if (cachedM != null) return cachedM;
        String cmNames = parseSpecValue(cameraSpec(), "cm");
        if (!cmNames.isEmpty()) {
            String[] names = cmNames.split(",");
            for (int i = 0; i < names.length; i++) {
                String n = names[i].trim();
                if (n.isEmpty()) continue;
                Method cand = findNoArgMethodRecursive(cls, n);
                if (cand != null && "bjow".equals(cand.getReturnType().getName())) {
                    mapCamPosMethods.put(cls, cand);
                    return cand;
                }
            }
        }
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            for (Method m : cur.getDeclaredMethods()) {
                if (!java.lang.reflect.Modifier.isStatic(m.getModifiers())
                        && m.getParameterTypes().length == 0
                        && "bjow".equals(m.getReturnType().getName())) {
                    m.setAccessible(true);
                    mapCamPosMethods.put(cls, m);
                    return m;
                }
            }
            cur = cur.getSuperclass();
        }
        return null;
    }

    private static int findCamSlotIndex(Object cam) {
        synchronized (camSlotRefs) {
            for (int i = 0; i < MAX_CAM_SLOTS; i++) {
                if (camSlotRefs[i] != null && camSlotRefs[i].get() == cam) return i;
            }
        }
        return -1;
    }

    private static boolean viewportsClose(MapViewport a, MapViewport b, int screenW) {
        if (a == null || b == null) return false;
        double cosLat = Math.max(0.25, Math.cos(Math.toRadians(a.lat)));
        double wPx = 256.0 * Math.max(1.0f, a.density) * Math.pow(2.0, a.zoom);
        double mpp = (40_075_016.686 * cosLat) / Math.max(1.0, wPx);
        double maxMatchM = Math.max(8.0, Math.min(350.0, mpp * Math.max(400, screenW) * 0.035));
        return distMeters(a.lat, a.lng, b.lat, b.lng) <= maxMatchM
                && Math.abs(a.zoom - b.zoom) <= 0.06f
                && angleDiff(a.bearing, b.bearing) <= 1.8
                && Math.abs(a.tilt - b.tilt) <= 1.8f;
    }

    private static MapViewport readNewestRecentBjow(int w, int h, float density) {
        int head = recentCamWriteIdx;
        for (int off = 0; off < 4; off++) {
            int idx = (head - off) & 3;
            Object pos = recentCamPositions[idx];
            if (pos == null) continue;
            if (!navigating && navEndedAtElapsed > 0L && recentCamWrittenElapsed[idx] <= navEndedAtElapsed + 450L) {
                continue;
            }
            try {
                MapViewport vp = extractViewportFromPos(pos, w, h, density, "bjow");
                if (vp != null) return vp;
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static MapViewport readFromMapCameraController(int w, int h, float density,
                                                           MapViewport readerVp, MapViewport recentVp) {
        long now = SystemClock.elapsedRealtime();
        boolean continuousPoll = (lastSlotPollElapsed > 0L) && (now - lastSlotPollElapsed) <= 250L;
        lastSlotPollElapsed = now;

        boolean allowNavTagged = navigating || (navEndedAtElapsed > 0L && (now - navEndedAtElapsed) >= 1_200L);
        List<Object> cams = orderedCameraCandidates(allowNavTagged);

        MapViewport bestVp = null;
        Object bestCam = null;
        long bestChanged = -1L;
        long bestGenuineMoved = 0L;
        long maxGenuineMoved = 0L;
        boolean bestIsGenuine = false;
        boolean bestFromAoqa = false;
        boolean bestMatchesReader = false;
        boolean bestMatchesRecent = false;

        for (int i = 0; i < cams.size(); i++) {
            Object mapCam = cams.get(i);
            try {
                Method m = findCamPosMethodForClass(mapCam.getClass());
                if (m == null) continue;
                Object pos = m.invoke(mapCam);
                if (pos == null) continue;
                MapViewport vp = extractViewportFromPos(pos, w, h, density, "camSlot");
                if (vp == null) continue;

                int slot = findCamSlotIndex(mapCam);
                long slotChanged = 0L;
                boolean fromAoqa = false;
                boolean genuinelyMoved = false;
                if (slot >= 0) {
                    synchronized (camSlotRefs) {
                        boolean hadPrev = !Double.isNaN(camSlotLastLat[slot]);
                        boolean moved = !hadPrev
                                || Math.abs(vp.lat - camSlotLastLat[slot]) > 1.5e-6
                                || Math.abs(vp.lng - camSlotLastLng[slot]) > 1.5e-6
                                || Math.abs(vp.zoom - camSlotLastZoom[slot]) > 0.004f
                                || Math.abs(vp.bearing - camSlotLastBearing[slot]) > 0.15f
                                || Math.abs(vp.tilt - camSlotLastTilt[slot]) > 0.15f;
                        if (moved) {
                            camSlotLastLat[slot] = vp.lat;
                            camSlotLastLng[slot] = vp.lng;
                            camSlotLastZoom[slot] = vp.zoom;
                            camSlotLastBearing[slot] = vp.bearing;
                            camSlotLastTilt[slot] = vp.tilt;
                            if (hadPrev) {
                                camSlotActuallyMoved[slot] = true;
                                // During continuous 60fps polling, seeing a delta proves live movement right now.
                                // On a cold poll after >250ms idle (e.g. tapping Scan after scrolling), bound the
                                // change timestamp by camSlotElapsed (when Maps actually touched this camera) so a
                                // stale camera never stamps T_tap and falsely beats readerVp!
                                long changeTs = continuousPoll
                                        ? now
                                        : Math.max(camSlotChangedElapsed[slot], camSlotElapsed[slot]);
                                camSlotChangedElapsed[slot] = changeTs;
                            } else {
                                camSlotChangedElapsed[slot] = Math.max(camSlotChangedElapsed[slot], camSlotElapsed[slot]);
                            }
                        }
                        slotChanged = Math.max(camSlotChangedElapsed[slot], camSlotElapsed[slot]);
                        fromAoqa = camSlotFromAoqa[slot];
                        genuinelyMoved = camSlotActuallyMoved[slot];
                    }
                }
                if (genuinelyMoved && slotChanged > maxGenuineMoved) {
                    maxGenuineMoved = slotChanged;
                }

                boolean matchesReader = viewportsClose(vp, readerVp, w);
                boolean matchesRecent = recentVp != null
                        && lastRecentCamChangedElapsed > 0L
                        && (now - lastRecentCamChangedElapsed) <= 15_000L
                        && viewportsClose(vp, recentVp, w);

                boolean candBeatsReader = genuinelyMoved && slotChanged > readerChangedElapsed + 150L;
                boolean bestBeatsReader = bestIsGenuine && bestChanged > readerChangedElapsed + 150L;
                boolean take = false;
                if (bestVp == null) {
                    take = true;
                } else if (matchesRecent != bestMatchesRecent
                        && lastRecentCamChangedElapsed >= Math.max(readerChangedElapsed, bestChanged) - 120L) {
                    take = matchesRecent;
                } else if (candBeatsReader != bestBeatsReader) {
                    take = candBeatsReader;
                } else if (!candBeatsReader && matchesReader != bestMatchesReader) {
                    take = matchesReader;
                } else if (slotChanged > bestChanged + 80L) {
                    take = true;
                } else if (Math.abs(slotChanged - bestChanged) <= 80L && fromAoqa != bestFromAoqa) {
                    take = fromAoqa;
                }

                if (take) {
                    bestVp = vp;
                    bestCam = mapCam;
                    bestChanged = slotChanged;
                    bestIsGenuine = genuinelyMoved;
                    bestGenuineMoved = genuinelyMoved ? slotChanged : 0L;
                    bestFromAoqa = fromAoqa;
                    bestMatchesReader = matchesReader;
                    bestMatchesRecent = matchesRecent;
                }
            } catch (Throwable ignored) {}
        }

        if (bestVp != null) {
            bestCamSlotChangedElapsed = bestChanged > 0L ? bestChanged : 0L;
            bestGenuineSlotMovedElapsed = Math.max(bestGenuineMoved, maxGenuineMoved);
            if (!navigating && bestCam != null && (bestMatchesRecent || bestMatchesReader || bestFromAoqa || bestGenuineMoved > 0L)) {
                verifiedMapCameraRef = new WeakReference<>(bestCam);
            }
            return bestVp;
        }
        return null;
    }

    private static MapViewport recordLiveCamera(MapViewport vp) {
        if (vp != null) {
            lastLiveCamLat = vp.lat;
            lastLiveCamLng = vp.lng;
            lastLiveCamZoom = vp.zoom;
            lastLiveCamBearing = vp.bearing;
            lastLiveCamTilt = vp.tilt;
            lastLiveCamAtElapsed = SystemClock.elapsedRealtime();
        }
        return vp;
    }

    static MapViewport readMapViewportOnly(ViewGroup decor) {
        int w = decor != null && decor.getWidth() > 0 ? decor.getWidth() : 1080;
        int h = decor != null && decor.getHeight() > 0 ? decor.getHeight() : 2200;
        float density = 2.625f;
        if (decor != null) {
            try { density = decor.getResources().getDisplayMetrics().density; } catch (Throwable ignored) {}
        } else {
            Context c = Shapes.appContext();
            if (c != null) {
                try { density = c.getResources().getDisplayMetrics().density; } catch (Throwable ignored) {}
            }
        }

        if (debugNavActive) {
            return readDebugNavViewport(w, h, density);
        }

        if (navigating) {
            // In active turn-by-turn navigation: Lblyw.d tracks nativeGetCameraAnimatedPosition at 60fps.
            Object verifiedPos = readPosFromCameraReader(resolveCameraReader());
            if (verifiedPos == null) verifiedPos = latestVerifiedCamPos;
            if (verifiedPos != null) {
                try {
                    MapViewport vp = extractViewportFromPos(verifiedPos, w, h, density, "reader");
                    if (vp != null) return recordLiveCamera(vp);
                } catch (Throwable ignored) {}
            }
            MapViewport mapVp = readFromMapCameraController(w, h, density, null, null);
            if (mapVp != null) return recordLiveCamera(mapVp);
        } else {
            long now = SystemClock.elapsedRealtime();
            long sinceNavEnd = now - navEndedAtElapsed;

            // Read all 3 live main-map camera signals: Lblyw reader, live camSlots, and newest bjow.<init>
            MapViewport readerVp = null;
            if (navEndedAtElapsed == 0L || sinceNavEnd >= 900L) {
                Object verifiedPos = readPosFromCameraReader(resolveCameraReader());
                if (verifiedPos == null && (now - readerChangedElapsed) < 10_000L) {
                    verifiedPos = latestVerifiedCamPos;
                }
                if (verifiedPos != null) {
                    try {
                        readerVp = extractViewportFromPos(verifiedPos, w, h, density, "reader");
                    } catch (Throwable ignored) {}
                }
            }
            MapViewport recentVp = readNewestRecentBjow(w, h, density);
            MapViewport slotVp = readFromMapCameraController(w, h, density, readerVp, recentVp);

            boolean recentFresh = recentVp != null
                    && lastRecentCamChangedElapsed > 0L
                    && (now - lastRecentCamChangedElapsed) <= 8_000L;

            if (readerVp != null && slotVp != null) {
                double dist = distMeters(readerVp.lat, readerVp.lng, slotVp.lat, slotVp.lng);
                double cosLat = Math.max(0.25, Math.cos(Math.toRadians(readerVp.lat)));
                double wPx = 256.0 * Math.max(1.0f, readerVp.density) * Math.pow(2.0, readerVp.zoom);
                double mpp = (40_075_016.686 * cosLat) / Math.max(1.0, wPx);
                double divergeM = Math.max(2.0, Math.min(60.0, mpp * 6.0));
                boolean diverge = dist > divergeM
                        || Math.abs(readerVp.zoom - slotVp.zoom) > 0.02f
                        || angleDiff(readerVp.bearing, slotVp.bearing) > 0.6
                        || Math.abs(readerVp.tilt - slotVp.tilt) > 0.6f;

                long slotActivityElapsed = Math.max(
                        bestGenuineSlotMovedElapsed,
                        bestCamSlotChangedElapsed > 1L ? bestCamSlotChangedElapsed : 0L);

                if (diverge) {
                    // Use newest bjow.<init> as tie-breaker when readerVp and slotVp disagree during pan/zoom
                    if (recentFresh) {
                        boolean slotMatchesRecent = viewportsClose(slotVp, recentVp, w);
                        boolean readerMatchesRecent = viewportsClose(readerVp, recentVp, w);
                        if (slotMatchesRecent && !readerMatchesRecent) {
                            return recordLiveCamera(slotVp);
                        }
                        if (readerMatchesRecent && !slotMatchesRecent) {
                            return recordLiveCamera(readerVp);
                        }
                    }
                    if (slotActivityElapsed > readerChangedElapsed + 120L) {
                        return recordLiveCamera(slotVp);
                    }
                    return recordLiveCamera(readerVp);
                }

                // readerVp and slotVp agree; only override with recentVp if both have been frozen
                // while bjow.<init> actively updated much more recently (e.g. manual scroll/zoom)
                if (recentFresh
                        && !viewportsClose(readerVp, recentVp, w)
                        && lastRecentCamChangedElapsed > Math.max(readerChangedElapsed, slotActivityElapsed) + 350L) {
                    return recordLiveCamera(recentVp);
                }
                return recordLiveCamera(readerVp);
            }
            if (readerVp != null) {
                if (recentFresh
                        && !viewportsClose(readerVp, recentVp, w)
                        && lastRecentCamChangedElapsed > readerChangedElapsed + 350L) {
                    return recordLiveCamera(recentVp);
                }
                return recordLiveCamera(readerVp);
            }
            if (slotVp != null) {
                long slotActivityElapsed = Math.max(
                        bestGenuineSlotMovedElapsed,
                        bestCamSlotChangedElapsed > 1L ? bestCamSlotChangedElapsed : 0L);
                if (recentFresh
                        && !viewportsClose(slotVp, recentVp, w)
                        && lastRecentCamChangedElapsed > slotActivityElapsed + 350L) {
                    return recordLiveCamera(recentVp);
                }
                return recordLiveCamera(slotVp);
            }

            if (recentVp != null) return recordLiveCamera(recentVp);

            // Fallback: verified linear Laoqa; dual-probe
            Rect boundsPx = new Rect(0, 0, w, h);
            RectF probeOut = new RectF();
            double[] geoOut = new double[4];
            if (queryVerifiedScreenGeoBox(boundsPx, null, probeOut, geoOut)) {
                double cLat = (geoOut[0] + geoOut[2]) * 0.5;
                double cLng = (geoOut[1] + geoOut[3]) * 0.5;
                double degSpan = Math.max(1e-6, geoOut[3] - geoOut[1]);
                double worldPx = (probeOut.width() / degSpan) * 360.0;
                float z = (float) Math.max(2.0, Math.min(21.0, Math.log(worldPx / (256.0 * Math.max(1.0f, density))) / Math.log(2.0)));
                lastLiveCamLat = cLat;
                lastLiveCamLng = cLng;
                lastLiveCamZoom = z;
                lastLiveCamAtElapsed = SystemClock.elapsedRealtime();
                return new MapViewport(cLat, cLng, z, lastLiveCamBearing, lastLiveCamTilt, w, h, density, true, "aoqa");
            }
        }

        // Fallback: newest post-iput CameraPosition (bjow) created AFTER any nav-exit reset (during nav fallback)
        int head = recentCamWriteIdx;
        for (int off = 0; off < 4; off++) {
            int idx = (head - off) & 3;
            Object pos = recentCamPositions[idx];
            if (pos == null) continue;
            if (!navigating && navEndedAtElapsed > 0L && recentCamWrittenElapsed[idx] <= navEndedAtElapsed + 450L) {
                continue;
            }
            try {
                MapViewport vp = extractViewportFromPos(pos, w, h, density, "bjow");
                if (vp != null) return recordLiveCamera(vp);
            } catch (Throwable ignored) {}
        }

        if (navigating) {
            if (!Double.isNaN(lastLiveCamLat) && !Double.isNaN(lastLiveCamLng) && !Float.isNaN(lastLiveCamZoom)
                    && (SystemClock.elapsedRealtime() - lastLiveCamAtElapsed) <= 1_200L) {
                return new MapViewport(lastLiveCamLat, lastLiveCamLng, lastLiveCamZoom,
                        lastLiveCamBearing, lastLiveCamTilt, w, h, density, true, "lastCam");
            }
            if (lastLocation != null) {
                Float nz = Shapes.navLiveZoom();
                float z = nz != null ? nz.floatValue() : 16.5f;
                float brg = !Float.isNaN(currentHeading) ? currentHeading : lastLiveCamBearing;
                double[] lookAhead = offsetGeo(lastLocation.getLatitude(), lastLocation.getLongitude(), brg, 65.0);
                return new MapViewport(lookAhead[0], lookAhead[1], z, brg, 48f, w, h, density, true, "gpsNav");
            }
        }

        // Cached last verified live CameraPosition snapshot
        if (!Double.isNaN(lastLiveCamLat) && !Double.isNaN(lastLiveCamLng) && !Float.isNaN(lastLiveCamZoom)) {
            return new MapViewport(lastLiveCamLat, lastLiveCamLng, lastLiveCamZoom,
                    lastLiveCamBearing, lastLiveCamTilt, w, h, density, true, "lastCam");
        }
        return null;
    }

    static MapViewport readMapViewport(ViewGroup decor) {
        MapViewport live = readMapViewportOnly(decor);
        if (live != null) return live;

        int w = decor != null && decor.getWidth() > 0 ? decor.getWidth() : 1080;
        int h = decor != null && decor.getHeight() > 0 ? decor.getHeight() : 2200;
        float density = 2.625f;
        Context c = Shapes.appContext();
        if (c != null) {
            try { density = c.getResources().getDisplayMetrics().density; } catch (Throwable ignored) {}
        }
        Location l = lastLocation;
        double baseLat = l != null ? l.getLatitude() : fetchedLat;
        double baseLng = l != null ? l.getLongitude() : fetchedLng;
        if (!Double.isNaN(baseLat) && !Double.isNaN(baseLng)) {
            // Adaptive regional zoom (~22 km wide) so fetched regional traps are visible even before first camera frame
            float fallbackZoom = computeAdaptiveFallbackZoom(baseLat, baseLng, w, h, density);
            return new MapViewport(baseLat, baseLng, fallbackZoom, 0f, 0f, w, h, density, false);
        }
        return null;
    }

    private static float computeAdaptiveFallbackZoom(double centerLat, double centerLng, int w, int h, float density) {
        List<MobileCamera> snap = cached;
        if (snap == null || snap.isEmpty()) return 11.2f;
        double maxDistM = 3500.0;
        int inspected = 0;
        for (int i = 0; i < snap.size() && inspected < 8; i++) {
            MobileCamera cam = snap.get(i);
            double dm = distMeters(centerLat, centerLng, cam.lat, cam.lng);
            if (dm <= 22_000.0) {
                if (dm > maxDistM) maxDistM = dm;
                inspected++;
            }
        }
        double cosLat = Math.max(0.25, Math.cos(Math.toRadians(centerLat)));
        double halfSpanMeters = Math.max(2500.0, maxDistM * 1.28);
        double neededMetersAcross = halfSpanMeters * 2.0;
        double earthMetersAtLat = 40_075_016.686 * cosLat;
        double minDimPx = Math.max(320.0, Math.min(w, h));
        double worldPx = (minDimPx / neededMetersAcross) * earthMetersAtLat;
        double z = Math.log(worldPx / (256.0 * Math.max(1.0f, density))) / Math.log(2.0);
        return (float) Math.max(9.8, Math.min(13.2, z));
    }

    private static MapViewport extractViewportFromPos(Object pos, int w, int h, float density, String source) throws Exception {
        if (!camIntrospected) {
            introspectCameraPosition(pos);
        }
        if (!camIntrospected || posZoomField == null) return null;

        float zoom = posZoomField.getFloat(pos);
        if (Float.isNaN(zoom) || zoom < 1.8f || zoom > 22.5f) return null;

        float bearing = 0f;
        if (posBearingField != null) {
            try {
                float b = posBearingField.getFloat(pos);
                if (!Float.isNaN(b) && b >= -360f && b <= 720f) bearing = ((b % 360f) + 360f) % 360f;
            } catch (Throwable ignored) {}
        }

        float tilt = 0f;
        if (posTiltField != null) {
            try {
                float t = posTiltField.getFloat(pos);
                if (!Float.isNaN(t) && t >= 0f && t <= 88f) tilt = t;
            } catch (Throwable ignored) {}
        }

        Object targetObj = null;
        if (posTargetField != null) targetObj = posTargetField.get(pos);
        else if (posTargetMethod != null) targetObj = posTargetMethod.invoke(pos);
        if (targetObj == null) return null;

        double[] coords = readLatLngWithBoundMode(targetObj);
        if (coords == null) return null;

        double lat = coords[0], lng = coords[1];
        if (!isValidNonZeroLatLng(lat, lng)) return null;
        return new MapViewport(lat, lng, zoom, bearing, tilt, w, h, density, true, source);
    }

    private static boolean isValidNonZeroLatLng(double lat, double lng) {
        if (Double.isNaN(lat) || Double.isNaN(lng) || Double.isInfinite(lat) || Double.isInfinite(lng)) return false;
        if (Math.abs(lat) > 85.2 || Math.abs(lng) > 180.0) return false;
        return !(Math.abs(lat) < 1e-5 && Math.abs(lng) < 1e-5);
    }

    private static double[] readLatLngWithBoundMode(Object targetObj) throws Exception {
        switch (targetMode) {
            case TARGET_LATLNG_FIELDS:
                return new double[]{latLngLatField.getDouble(targetObj), latLngLngField.getDouble(targetObj)};
            case TARGET_POINT_METHODS:
                return new double[]{
                        ((Number) pointLatMethod.invoke(targetObj)).doubleValue(),
                        ((Number) pointLngMethod.invoke(targetObj)).doubleValue()
                };
            case TARGET_NESTED_METHOD_LATLNG: {
                Object inner = nestedUnwrapMethod.invoke(targetObj);
                return inner == null ? null : new double[]{latLngLatField.getDouble(inner), latLngLngField.getDouble(inner)};
            }
            case TARGET_NESTED_METHOD_POINT: {
                Object inner = nestedUnwrapMethod.invoke(targetObj);
                return inner == null ? null : new double[]{
                        ((Number) pointLatMethod.invoke(inner)).doubleValue(),
                        ((Number) pointLngMethod.invoke(inner)).doubleValue()
                };
            }
            case TARGET_NESTED_FIELD_LATLNG: {
                Object inner = nestedUnwrapField.get(targetObj);
                return inner == null ? null : new double[]{latLngLatField.getDouble(inner), latLngLngField.getDouble(inner)};
            }
            case TARGET_NESTED_FIELD_POINT: {
                Object inner = nestedUnwrapField.get(targetObj);
                return inner == null ? null : new double[]{
                        ((Number) pointLatMethod.invoke(inner)).doubleValue(),
                        ((Number) pointLngMethod.invoke(inner)).doubleValue()
                };
            }
            case TARGET_TOSTRING:
                return parseLatLngString(targetObj.toString());
            default:
                return null;
        }
    }

    private static synchronized void introspectCameraPosition(Object pos) {
        if (camIntrospected || pos == null) return;
        Class<?> cls = pos.getClass();
        String spec = cameraSpec();
        String specZoomField = parseSpecValue(spec, "zf");
        String specTargetField = parseSpecValue(spec, "tf");
        String specTargetMethod = parseSpecValue(spec, "tm");
        String specBearingField = parseSpecValue(spec, "bf");
        String specTiltField = parseSpecValue(spec, "tlf");

        Field zf = null;
        if (!specZoomField.isEmpty()) {
            zf = findDeclaredFieldRecursive(cls, specZoomField);
        }
        if (zf == null) {
            zf = findDeclaredFieldRecursive(cls, "q");
        }
        if (zf == null) return;
        try {
            float zSample = zf.getFloat(pos);
            if (Float.isNaN(zSample) || zSample < 1.8f || zSample > 22.5f) {
                // Constructor on another thread may not have finished writing fields yet; wait for next frame!
                return;
            }
        } catch (Throwable t) {
            return;
        }
        posZoomField = zf;

        if (!specBearingField.isEmpty() && posBearingField == null) {
            posBearingField = findDeclaredFieldRecursive(cls, specBearingField);
        }
        if (!specTiltField.isEmpty() && posTiltField == null) {
            posTiltField = findDeclaredFieldRecursive(cls, specTiltField);
        }
        if (posTiltField == null && posBearingField != null) {
            for (Field f : cls.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || f.getType() != float.class) continue;
                if (f.getName().equals(zf.getName())) continue;
                if (f.getName().equals(posBearingField.getName())) continue;
                try {
                    f.setAccessible(true);
                    float tv = f.getFloat(pos);
                    if (!Float.isNaN(tv) && tv >= 0f && tv <= 90f) {
                        posTiltField = f;
                        break;
                    }
                } catch (Throwable ignored) {}
            }
        }

        if (!specTargetField.isEmpty()) {
            Field tf = findDeclaredFieldRecursive(cls, specTargetField);
            if (tf != null) {
                try {
                    Object sample = tf.get(pos);
                    if (bindTargetAccessor(sample, true)) {
                        posTargetField = tf;
                        posTargetMethod = null;
                        camIntrospected = true;
                        return;
                    }
                } catch (Throwable ignored) {}
            }
        }

        if (!specTargetMethod.isEmpty()) {
            Method tm = findNoArgMethodRecursive(cls, specTargetMethod);
            if (tm != null) {
                try {
                    Object sample = tm.invoke(pos);
                    if (bindTargetAccessor(sample, true)) {
                        posTargetMethod = tm;
                        posTargetField = null;
                        camIntrospected = true;
                        return;
                    }
                } catch (Throwable ignored) {}
            }
        }

        for (Field f : cls.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
            try {
                f.setAccessible(true);
                Object sample = f.get(pos);
                if (bindTargetAccessor(sample, true)) {
                    posTargetField = f;
                    posTargetMethod = null;
                    camIntrospected = true;
                    return;
                }
            } catch (Throwable ignored) {}
        }

        for (Method m : cls.getDeclaredMethods()) {
            if (java.lang.reflect.Modifier.isStatic(m.getModifiers())
                    || m.getParameterTypes().length != 0
                    || m.getReturnType().isPrimitive()
                    || m.getReturnType() == String.class
                    || m.getReturnType() == Class.class) {
                continue;
            }
            try {
                m.setAccessible(true);
                Object sample = m.invoke(pos);
                if (bindTargetAccessor(sample, true)) {
                    posTargetMethod = m;
                    posTargetField = null;
                    camIntrospected = true;
                    return;
                }
            } catch (Throwable ignored) {}
        }
    }

    private static Field findDeclaredFieldRecursive(Class<?> cls, String name) {
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (Throwable ignored) {}
            cur = cur.getSuperclass();
        }
        return null;
    }

    private static Method findNoArgMethodRecursive(Class<?> cls, String name) {
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            try {
                Method m = cur.getDeclaredMethod(name);
                m.setAccessible(true);
                return m;
            } catch (Throwable ignored) {}
            cur = cur.getSuperclass();
        }
        return null;
    }

    private static Method findNoArgDoubleMethod(Class<?> cls, String name) {
        Method m = findNoArgMethodRecursive(cls, name);
        return (m != null && m.getReturnType() == double.class) ? m : null;
    }

    private static boolean bindTargetAccessor(Object sample, boolean allowNested) {
        if (sample == null) return false;
        Class<?> tc = sample.getClass();
        String clsName = tc.getName();

        // Exact match for Point (Lbjbd;) first: double methods b() (lat) and d() (lng)
        if ("bjbd".equals(clsName)) {
            Method mb = findNoArgDoubleMethod(tc, "b");
            Method md = findNoArgDoubleMethod(tc, "d");
            if (mb != null && md != null) {
                try {
                    double la = ((Number) mb.invoke(sample)).doubleValue();
                    double lo = ((Number) md.invoke(sample)).doubleValue();
                    if (isValidNonZeroLatLng(la, lo)) {
                        targetMode = TARGET_POINT_METHODS;
                        pointLatMethod = mb;
                        pointLngMethod = md;
                        return true;
                    }
                } catch (Throwable ignored) {}
            }
        }

        // 1. LatLng (Lbjaw;) style: double fields a (lat), b (lng)
        Field fa = findDeclaredFieldRecursive(tc, "a");
        Field fb = findDeclaredFieldRecursive(tc, "b");
        if (fa != null && fb != null && fa.getType() == double.class && fb.getType() == double.class) {
            try {
                double la = fa.getDouble(sample);
                double lo = fb.getDouble(sample);
                if (isValidNonZeroLatLng(la, lo)) {
                    targetMode = TARGET_LATLNG_FIELDS;
                    latLngLatField = fa;
                    latLngLngField = fb;
                    return true;
                }
            } catch (Throwable ignored) {}
        }

        // 2. Point (Lbjbd;) style: double methods b() (lat) and d() (lng)
        Method mb = findNoArgDoubleMethod(tc, "b");
        Method md = findNoArgDoubleMethod(tc, "d");
        if (mb != null && md != null) {
            try {
                double la = ((Number) mb.invoke(sample)).doubleValue();
                double lo = ((Number) md.invoke(sample)).doubleValue();
                if (isValidNonZeroLatLng(la, lo)) {
                    targetMode = TARGET_POINT_METHODS;
                    pointLatMethod = mb;
                    pointLngMethod = md;
                    return true;
                }
            } catch (Throwable ignored) {}
        }

        // 3. Nested 1-level unwrap (e.g. wrapper holding Lbjbd; or Lbjaw;)
        if (allowNested) {
            for (Field nf : tc.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(nf.getModifiers()) || nf.getType().isPrimitive()) continue;
                try {
                    nf.setAccessible(true);
                    Object inner = nf.get(sample);
                    if (inner != null && inner != sample && bindTargetAccessor(inner, false)) {
                        nestedUnwrapField = nf;
                        targetMode = (targetMode == TARGET_LATLNG_FIELDS)
                                ? TARGET_NESTED_FIELD_LATLNG : TARGET_NESTED_FIELD_POINT;
                        return true;
                    }
                } catch (Throwable ignored) {}
            }
            for (Method nm : tc.getDeclaredMethods()) {
                if (java.lang.reflect.Modifier.isStatic(nm.getModifiers())
                        || nm.getParameterTypes().length != 0
                        || nm.getReturnType().isPrimitive()
                        || nm.getReturnType() == String.class
                        || nm.getReturnType() == Class.class) {
                    continue;
                }
                try {
                    nm.setAccessible(true);
                    Object inner = nm.invoke(sample);
                    if (inner != null && inner != sample && bindTargetAccessor(inner, false)) {
                        nestedUnwrapMethod = nm;
                        targetMode = (targetMode == TARGET_LATLNG_FIELDS)
                                ? TARGET_NESTED_METHOD_LATLNG : TARGET_NESTED_METHOD_POINT;
                        return true;
                    }
                } catch (Throwable ignored) {}
            }
        }

        // 4. String representation ("lat/lng: (52.5200,13.4050)")
        try {
            String s = sample.toString();
            if (s != null && s.indexOf("lat/lng") >= 0) {
                double[] parsed = parseLatLngString(s);
                if (parsed != null && isValidNonZeroLatLng(parsed[0], parsed[1])) {
                    targetMode = TARGET_TOSTRING;
                    return true;
                }
            }
        } catch (Throwable ignored) {}

        return false;
    }

    private static double[] parseLatLngString(String s) {
        if (s == null) return null;
        int open = s.indexOf('(');
        int comma = open >= 0 ? s.indexOf(',', open) : -1;
        int close = comma >= 0 ? s.indexOf(')', comma) : -1;
        if (open < 0 || comma < 0 || close < 0) return null;
        try {
            double lat = Double.parseDouble(s.substring(open + 1, comma).trim());
            double lng = Double.parseDouble(s.substring(comma + 1, close).trim());
            return new double[]{lat, lng};
        } catch (Throwable t) {
            return null;
        }
    }

    private static String parseSpecValue(String spec, String key) {
        if (spec == null || spec.isEmpty()) return "";
        String prefix = key + "=";
        String[] parts = spec.split(";");
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].startsWith(prefix)) return parts[i].substring(prefix.length()).trim();
        }
        return "";
    }

    // ---- HTTP Blitzer.de regional scan + 2-stage cluster drill-down + multi-source -----

    static String buildMobileTypeQuery() {
        StringBuilder sb = new StringBuilder("ts,0,1,");
        if (!FILTER_REDLIGHT) sb.append("2,");
        sb.append("3,4,5,6,7");
        if (POLICE) sb.append(",vwd");
        return sb.toString();
    }

    private static String buildFixedTypeQuery() {
        if (FILTER_REDLIGHT) {
            return "101,102,103,104,105,106,108,109,110,112,113,114,115";
        }
        return "101,102,103,104,105,106,107,108,109,110,111,112,113,114,115";
    }

    private static String requestBlitzerMarkers(double lat1, double lng1, double lat2, double lng2,
                                                int zoom, boolean nav, String types) {
        if (System.currentTimeMillis() < blitzerRestUntilMs) return null;
        String box = String.format(Locale.ROOT, "%.5f,%.5f,%.5f,%.5f", lat1, lng1, lat2, lng2);
        String url = BLITZER_BASE + "/karte/api/markers?type=" + types
                + "&z=" + zoom + "&box=" + box + (nav ? "&follow=1" : "");
        try {
            String body = get(url, 8_500, 10_500);
            lastHost = "blitzer.de";
            lastError = null;
            failures = 0;
            retryAtElapsed = 0L;
            blitzerRestUntilMs = 0L;
            return body;
        } catch (HttpStatusException hse) {
            lastError = "HTTP " + hse.code;
            if (hse.code == 429 || hse.code == 403) {
                blitzerRestUntilMs = System.currentTimeMillis() + REST_RATE_MS;
            } else {
                blitzerRestUntilMs = System.currentTimeMillis() + REST_ERR_MS;
            }
        } catch (SocketTimeoutException ste) {
            lastError = "Timeout";
        } catch (Throwable t) {
            lastError = t.getClass().getSimpleName();
        }
        return null;
    }

    private static AtudoParseResult requestAndParseBox(double lat1, double lng1, double lat2, double lng2,
                                                       int zoom, boolean nav, String types) {
        boolean includeAllFixed = SOURCE_MODE >= SOURCE_BLITZER_ALL;
        String body = requestBlitzerMarkers(lat1, lng1, lat2, lng2, zoom, nav, types);
        if (body == null) return null;
        try {
            return parseAtudoResponse(body, includeAllFixed);
        } catch (Throwable t) {
            lastError = t.getClass().getSimpleName();
            return null;
        }
    }

    private static void drillDownClusters(List<ClusterPoint> clusters, double refLat, double refLng,
                                          double cosLat, boolean nav, String types,
                                          List<MobileCamera> collected, List<double[]> cleanBoxes,
                                          int maxL1) {
        if (clusters.isEmpty()) return;
        Collections.sort(clusters, new ClusterDistanceComparator(refLat, refLng));

        double l1HalfLat = DRILL_L1_HALF_LAT;
        double l1HalfLng = Math.min(DRILL_L1_MAX_HALF_LNG, l1HalfLat / cosLat);
        List<double[]> queriedL1 = new ArrayList<>();
        List<ClusterPoint> remainingL2 = new ArrayList<>();

        int drills = 0;
        for (int i = 0; i < clusters.size() && drills < maxL1; i++) {
            ClusterPoint cp = clusters.get(i);
            if (isCoveredByAnyBox(cp.lat, cp.lng, queriedL1, 0.30)) continue;

            if (drills > 0) sleepQuietly(45L);
            double[] box = new double[]{
                    cp.lat - l1HalfLat, cp.lng - l1HalfLng,
                    cp.lat + l1HalfLat, cp.lng + l1HalfLng
            };
            queriedL1.add(box);
            drills++;

            AtudoParseResult sub = requestAndParseBox(box[0], box[1], box[2], box[3], 15, nav, types);
            if (sub != null) {
                collected.addAll(sub.cameras);
                if (!sub.clusters.isEmpty()) {
                    remainingL2.addAll(sub.clusters);
                } else if (!sub.poisNull) {
                    cleanBoxes.add(box);
                }
            }
        }

        // Second-level precision drill-down if two traps right next to each other stayed clustered
        if (!remainingL2.isEmpty()) {
            Collections.sort(remainingL2, new ClusterDistanceComparator(refLat, refLng));
            double l2HalfLat = DRILL_L2_HALF_LAT;
            double l2HalfLng = Math.min(DRILL_L2_MAX_HALF_LNG, l2HalfLat / cosLat);
            List<double[]> queriedL2 = new ArrayList<>();
            int l2Drills = 0;
            for (int i = 0; i < remainingL2.size() && l2Drills < MAX_L2_CLUSTER_DRILLS; i++) {
                ClusterPoint cp = remainingL2.get(i);
                if (isCoveredByAnyBox(cp.lat, cp.lng, queriedL2, 0.25)) continue;

                sleepQuietly(40L);
                double[] box = new double[]{
                        cp.lat - l2HalfLat, cp.lng - l2HalfLng,
                        cp.lat + l2HalfLat, cp.lng + l2HalfLng
                };
                queriedL2.add(box);
                l2Drills++;

                AtudoParseResult sub2 = requestAndParseBox(box[0], box[1], box[2], box[3], 17, nav, types);
                if (sub2 != null) {
                    collected.addAll(sub2.cameras);
                    if (sub2.clusters.isEmpty() && !sub2.poisNull) {
                        cleanBoxes.add(box);
                    }
                }
            }
        }
    }

    private static boolean isCoveredByAnyBox(double lat, double lng, List<double[]> boxes, double marginFrac) {
        for (int i = 0; i < boxes.size(); i++) {
            double[] b = boxes.get(i);
            double padLat = (b[2] - b[0]) * 0.5 * marginFrac;
            double padLng = (b[3] - b[1]) * 0.5 * marginFrac;
            if (lat >= b[0] + padLat && lat <= b[2] - padLat
                    && lng >= b[1] + padLng && lng <= b[3] - padLng) {
                return true;
            }
        }
        return false;
    }

    private static void fetchBlitzer(double lat, double lng, float heading, boolean nav) {
        double cosLat = Math.max(0.25, Math.cos(Math.toRadians(lat)));
        double regHalfLat = REGIONAL_HALF_LAT;
        double regHalfLng = Math.min(REGIONAL_MAX_HALF_LNG, regHalfLat / cosLat);

        // During navigation, bias the ~31 km regional window 35% ahead along travel direction
        double centerLat = lat;
        double centerLng = lng;
        if (nav && !Float.isNaN(heading)) {
            double rad = Math.toRadians(heading);
            centerLat += Math.cos(rad) * regHalfLat * 0.35;
            centerLng += Math.sin(rad) * regHalfLng * 0.35;
        }

        String mobileTypes = buildMobileTypeQuery();
        List<MobileCamera> collected = new ArrayList<>();
        List<double[]> cleanBoxes = new ArrayList<>();
        boolean anyOk = false;

        double[] regBox = new double[]{
                centerLat - regHalfLat, centerLng - regHalfLng,
                centerLat + regHalfLat, centerLng + regHalfLng
        };
        AtudoParseResult regRes = requestAndParseBox(
                regBox[0], regBox[1], regBox[2], regBox[3], 14, nav, mobileTypes);

        if (regRes != null && !regRes.poisNull) {
            anyOk = true;
            collected.addAll(regRes.cameras);
            if (regRes.clusters.isEmpty()) {
                if (!regRes.cameras.isEmpty() || cached.isEmpty()) {
                    cleanBoxes.add(regBox);
                }
            } else {
                drillDownClusters(regRes.clusters, lat, lng, cosLat, nav,
                        mobileTypes, collected, cleanBoxes, MAX_L1_CLUSTER_DRILLS);
            }
        } else {
            // Fallback tight unclustered box around user if regional box ever returned pois=null
            double tightLat = DRILL_L1_HALF_LAT;
            double tightLng = Math.min(DRILL_L1_MAX_HALF_LNG, tightLat / cosLat);
            double[] localBox = new double[]{lat - tightLat, lng - tightLng, lat + tightLat, lng + tightLng};
            AtudoParseResult localRes = requestAndParseBox(
                    localBox[0], localBox[1], localBox[2], localBox[3], 15, nav, mobileTypes);
            if (localRes != null) {
                anyOk = true;
                collected.addAll(localRes.cameras);
                if (localRes.clusters.isEmpty() && !localRes.poisNull) {
                    if (!localRes.cameras.isEmpty() || cached.isEmpty()) {
                        cleanBoxes.add(localBox);
                    }
                } else if (!localRes.clusters.isEmpty()) {
                    drillDownClusters(localRes.clusters, lat, lng, cosLat, nav,
                            mobileTypes, collected, cleanBoxes, 6);
                }
            }
        }

        // Fetch semi-stationary (partly_fixed=1) + optional fixed/section & OSM sources
        fetchFixedAndAdditionalSources(centerLat, centerLng, regHalfLat, regHalfLng, cosLat, collected);

        if (anyOk || !collected.isEmpty()) {
            long nowElapsed = SystemClock.elapsedRealtime();
            long nowWall = System.currentTimeMillis();
            cached = mergeAndDedupe(collected, cached, cleanBoxes, centerLat, centerLng);
            fetchedLat = centerLat;
            fetchedLng = centerLng;
            fetchedHalfLat = regHalfLat;
            fetchedHalfLng = regHalfLng;
            fetchedAtElapsed = nowElapsed;
            fetchedAtWall = nowWall;
            recordFetchedRegion(centerLat, centerLng, regHalfLat, regHalfLng, nowElapsed, nowWall);
            invalidateMemoizedLists();
            Location cur = lastLocation;
            if (cur != null) {
                lastDrawnLat = cur.getLatitude();
                lastDrawnLng = cur.getLongitude();
            }
            saveWarmCache(centerLat, centerLng, regHalfLat, regHalfLng, nowWall, cached);
            refreshMapIfNeeded(nav);
            return;
        }

        failures = Math.min(failures + 1, 5);
        long backoff = Math.min(5 * 60 * 1000L, 20_000L << (failures - 1));
        retryAtElapsed = SystemClock.elapsedRealtime() + backoff;
    }

    private static void fetchFixedAndAdditionalSources(double centerLat, double centerLng,
                                                       double halfLat, double halfLng,
                                                       double cosLat, List<MobileCamera> out) {
        // 1. Check Blitzer 101..115 locally:
        //    - In SOURCE_BLITZER_MOBILE (default), only partly_fixed==1 semi-stationary trailers are kept.
        //    - In SOURCE_BLITZER_ALL / SOURCE_MULTI_FUSION, fixed & section cameras are also kept.
        double fixHalfLat = Math.min(0.11, halfLat);
        double fixHalfLng = Math.min(0.18, fixHalfLat / cosLat);
        String fixedTypes = buildFixedTypeQuery();
        AtudoParseResult fixRes = requestAndParseBox(
                centerLat - fixHalfLat, centerLng - fixHalfLng,
                centerLat + fixHalfLat, centerLng + fixHalfLng,
                14, false, fixedTypes);
        if (fixRes != null) {
            out.addAll(fixRes.cameras);
            if (!fixRes.clusters.isEmpty()) {
                List<double[]> dummy = new ArrayList<>();
                drillDownClusters(fixRes.clusters, centerLat, centerLng, cosLat, false,
                        fixedTypes, out, dummy, SOURCE_MODE >= SOURCE_BLITZER_ALL ? 4 : 3);
            }
        }

        // 2. OpenStreetMap Overpass fusion when Multi-Source mode is chosen
        if (SOURCE_MODE == SOURCE_MULTI_FUSION) {
            List<MobileCamera> osm = collectOsmCameras(centerLat, centerLng, cosLat);
            if (!osm.isEmpty()) {
                out.addAll(osm);
                if (!lastHost.contains("OSM")) lastHost = "blitzer.de + OSM";
            }
        }
    }

    private static List<MobileCamera> collectOsmCameras(double lat, double lng, double cosLat) {
        long nowWall = System.currentTimeMillis();
        // First reuse SpeedCameras' existing 1-week tile cache if already populated on device
        try {
            List<SpeedCameras.Camera> existing = SpeedCameras.cachedCamerasNear(lat, lng);
            if (existing != null && !existing.isEmpty()) {
                List<MobileCamera> mapped = new ArrayList<>(existing.size());
                for (int i = 0; i < existing.size(); i++) {
                    SpeedCameras.Camera sc = existing.get(i);
                    int kind = (sc.kind == SpeedCameras.RED_LIGHT) ? KIND_MOBILE_REDLIGHT : KIND_FIXED_SPEED;
                    int kmh = parseOsmSpeedKmh(sc.limit);
                    String vmax = kmh > 0 ? kmh + " km/h" : (sc.limit != null ? sc.limit : "");
                    mapped.add(new MobileCamera(
                            "osm:" + sc.id, sc.lat, sc.lng, kind, vmax, kmh,
                            "OpenStreetMap", 3, nowWall, nowWall, "OSM verified",
                            ORIGIN_OSM, nowWall));
                }
                return mapped;
            }
        } catch (Throwable ignored) {}

        // Otherwise query Overpass directly at most once per 15 minutes per ~15 km region
        if (!directOsmCached.isEmpty() && (nowWall - lastOsmFetchWallMs) < 15 * 60 * 1000L
                && !Double.isNaN(lastOsmLat) && distMeters(lat, lng, lastOsmLat, lastOsmLng) < 12_000.0) {
            return directOsmCached;
        }

        double hLat = 0.12;
        double hLng = Math.min(0.20, hLat / cosLat);
        String q = String.format(Locale.ROOT,
                "[out:json][timeout:12];node[\"highway\"=\"speed_camera\"](%.4f,%.4f,%.4f,%.4f);out body 180;",
                lat - hLat, lng - hLng, lat + hLat, lng + hLng);

        for (int s = 0; s < OVERPASS_SERVERS.length; s++) {
            try {
                String resp = postForm(OVERPASS_SERVERS[s], "data=" + URLEncoder.encode(q, "UTF-8"), 6_500, 10_000);
                JSONObject root = new JSONObject(resp);
                JSONArray els = root.optJSONArray("elements");
                if (els == null) continue;
                List<MobileCamera> parsed = new ArrayList<>(els.length());
                for (int i = 0; i < els.length(); i++) {
                    JSONObject el = els.optJSONObject(i);
                    if (el == null) continue;
                    double eLat = el.optDouble("lat", Double.NaN);
                    double eLng = el.optDouble("lon", Double.NaN);
                    if (Double.isNaN(eLat) || Double.isNaN(eLng)) continue;
                    long id = el.optLong("id", i);
                    JSONObject tags = el.optJSONObject("tags");
                    String maxspeed = tags != null ? optStr(tags, "maxspeed") : "";
                    String enf = tags != null ? optStr(tags, "enforcement").toLowerCase(Locale.ROOT) : "";
                    String street = tags != null ? optStr(tags, "name") : "";
                    if (street.isEmpty() && tags != null) street = optStr(tags, "ref");
                    boolean isRed = enf.contains("traffic_signals") || enf.contains("red_light");
                    int kind = isRed ? KIND_MOBILE_REDLIGHT : KIND_FIXED_SPEED;
                    int kmh = parseOsmSpeedKmh(maxspeed);
                    String vmax = kmh > 0 ? kmh + " km/h" : formatVmax(maxspeed);
                    parsed.add(new MobileCamera(
                            "osm:" + id, eLat, eLng, kind, vmax, kmh,
                            street.isEmpty() ? "OpenStreetMap" : street,
                            3, nowWall, nowWall, "OSM",
                            ORIGIN_OSM, nowWall));
                }
                directOsmCached = Collections.unmodifiableList(parsed);
                lastOsmFetchWallMs = nowWall;
                lastOsmLat = lat;
                lastOsmLng = lng;
                return directOsmCached;
            } catch (Throwable ignored) {}
        }
        return directOsmCached;
    }

    private static volatile List<MobileCamera> extMergedBaseRef;
    private static volatile int extMergedWazeSize = -1;
    private static volatile String extMergedWazeHead = "";
    private static volatile int extMergedOsmSize = -1;
    private static volatile long extMergedQLat = Long.MIN_VALUE;
    private static volatile long extMergedQLng = Long.MIN_VALUE;
    private static volatile int extMergedSourceMode = -1;
    private static volatile boolean extMergedSpeedCamsOn = false;
    private static volatile long extMergedAtElapsed = 0L;
    private static volatile List<MobileCamera> extMergedCached = Collections.emptyList();

    private static List<MobileCamera> withLiveExternalSources(List<MobileCamera> base, double refLat, double refLng) {
        List<WazeAlerts.Alert> wazeList = WazeAlerts.activeAlertsSnapshot();
        boolean wantSpeedCamsBridge = (SOURCE_MODE == SOURCE_MULTI_FUSION) && Shapes.speedCamerasPatched() && SpeedCameras.ON;
        int wazeSize = wazeList != null ? wazeList.size() : 0;
        if (wazeSize == 0 && !wantSpeedCamsBridge) {
            return base;
        }

        String wazeHead = wazeSize > 0 ? String.valueOf(wazeList.get(0).id) : "";
        long qLat = Double.isNaN(refLat) ? Long.MIN_VALUE : Math.round(refLat * 10.0);
        long qLng = Double.isNaN(refLng) ? Long.MIN_VALUE : Math.round(refLng * 10.0);
        List<SpeedCameras.Camera> scList = (wantSpeedCamsBridge && !Double.isNaN(refLat))
                ? SpeedCameras.cachedCamerasNear(refLat, refLng)
                : null;
        int scSize = scList != null ? scList.size() : 0;
        long nowEl = SystemClock.elapsedRealtime();

        if (base == extMergedBaseRef
                && wazeSize == extMergedWazeSize
                && scSize == extMergedOsmSize
                && qLat == extMergedQLat
                && qLng == extMergedQLng
                && SOURCE_MODE == extMergedSourceMode
                && wantSpeedCamsBridge == extMergedSpeedCamsOn
                && wazeHead.equals(extMergedWazeHead)
                && (nowEl - extMergedAtElapsed) < 2_500L) {
            return extMergedCached;
        }

        long now = System.currentTimeMillis();
        List<MobileCamera> extra = new ArrayList<>(wazeSize + scSize);
        if (wazeSize > 0) {
            for (int i = 0; i < wazeSize; i++) {
                WazeAlerts.Alert wa = wazeList.get(i);
                int mappedKind;
                if (wa.kind == WazeAlerts.CAMERA) mappedKind = KIND_MOBILE_SPEED;
                else if (wa.kind == WazeAlerts.POLICE) mappedKind = KIND_POLICE;
                else continue;
                String street = wa.title != null && !wa.title.isEmpty() ? wa.title : "Waze live report";
                extra.add(new MobileCamera(
                        "waze:" + wa.id, wa.lat, wa.lng, mappedKind, "", 0,
                        street, 2, now, now, "Waze", ORIGIN_WAZE, now));
            }
        }
        if (scList != null && scSize > 0) {
            for (int i = 0; i < scSize; i++) {
                SpeedCameras.Camera sc = scList.get(i);
                int kind = (sc.kind == SpeedCameras.RED_LIGHT) ? KIND_MOBILE_REDLIGHT : KIND_FIXED_SPEED;
                int kmh = parseOsmSpeedKmh(sc.limit);
                String vmax = kmh > 0 ? kmh + " km/h" : (sc.limit != null ? sc.limit : "");
                extra.add(new MobileCamera(
                        "osm:" + sc.id, sc.lat, sc.lng, kind, vmax, kmh,
                        "OpenStreetMap", 3, now, now, "OSM", ORIGIN_OSM, now));
            }
        }
        List<MobileCamera> result;
        if (extra.isEmpty()) {
            result = base;
        } else {
            List<MobileCamera> merged = new ArrayList<>(base.size() + extra.size());
            merged.addAll(base);
            double latTol = (DEDUPE_METERS + 12.0) / 111_000.0;
            double lngTol = latTol * 3.0;
            for (int i = 0; i < extra.size(); i++) {
                MobileCamera cand = extra.get(i);
                boolean dup = false;
                for (int j = 0; j < merged.size(); j++) {
                    MobileCamera kept = merged.get(j);
                    if (Math.abs(kept.lat - cand.lat) > latTol || Math.abs(kept.lng - cand.lng) > lngTol) {
                        continue;
                    }
                    if (distMeters(kept.lat, kept.lng, cand.lat, cand.lng) <= DEDUPE_METERS) {
                        dup = true;
                        break;
                    }
                }
                if (!dup) merged.add(cand);
            }
            result = Collections.unmodifiableList(merged);
        }

        extMergedBaseRef = base;
        extMergedWazeSize = wazeSize;
        extMergedWazeHead = wazeHead;
        extMergedOsmSize = scSize;
        extMergedQLat = qLat;
        extMergedQLng = qLng;
        extMergedSourceMode = SOURCE_MODE;
        extMergedSpeedCamsOn = wantSpeedCamsBridge;
        extMergedAtElapsed = nowEl;
        extMergedCached = result;
        return result;
    }

    private static List<MobileCamera> mergeAndDedupe(List<MobileCamera> fresh, List<MobileCamera> older,
                                                     List<double[]> cleanBoxes, double refLat, double refLng) {
        Set<String> freshIds = new HashSet<>(fresh.size() * 2 + 1);
        int freshBlitzerInClean = 0;
        for (int i = 0; i < fresh.size(); i++) {
            MobileCamera f = fresh.get(i);
            freshIds.add(f.id);
            if (f.origin == ORIGIN_BLITZER && isInsideAnyCleanBox(f.lat, f.lng, cleanBoxes)) {
                freshBlitzerInClean++;
            }
        }
        int olderBlitzerInClean = 0;
        for (int i = 0; i < older.size(); i++) {
            MobileCamera o = older.get(i);
            if (o.origin == ORIGIN_BLITZER && isInsideAnyCleanBox(o.lat, o.lng, cleanBoxes)) {
                olderBlitzerInClean++;
            }
        }
        // Guard against Blitzer throttling / transient empty responses wiping populated map traps
        boolean allowCleanEviction = (lastError == null)
                && (freshBlitzerInClean > 0 || olderBlitzerInClean == 0);

        List<MobileCamera> combined = new ArrayList<>(fresh.size() + older.size());
        combined.addAll(fresh);
        long now = System.currentTimeMillis();

        for (int i = 0; i < older.size(); i++) {
            MobileCamera old = older.get(i);
            if (freshIds.contains(old.id)) continue;
            if (now - old.fetchedWallMs > CACHE_RETENTION_MS) continue;
            if (allowCleanEviction && old.origin == ORIGIN_BLITZER && isInsideAnyCleanBox(old.lat, old.lng, cleanBoxes)) {
                // Server returned live data for this region and confirmed this trap is gone
                continue;
            }
            if (distMeters(refLat, refLng, old.lat, old.lng) <= 250_000.0) {
                combined.add(old);
            }
        }

        Collections.sort(combined, CameraPriorityComparator.INSTANCE);
        List<MobileCamera> deduped = new ArrayList<>(combined.size());
        for (int i = 0; i < combined.size(); i++) {
            MobileCamera cand = combined.get(i);
            boolean dup = false;
            for (int j = 0; j < deduped.size(); j++) {
                MobileCamera kept = deduped.get(j);
                boolean sameCategory = (kept.kind == cand.kind)
                        || (kept.origin != cand.origin && kept.kind != KIND_POLICE && cand.kind != KIND_POLICE);
                if (sameCategory && distMeters(kept.lat, kept.lng, cand.lat, cand.lng) <= DEDUPE_METERS) {
                    dup = true;
                    break;
                }
            }
            if (!dup) {
                deduped.add(cand);
            }
        }
        if (deduped.size() > MAX_CACHED_CAMERAS) {
            Collections.sort(deduped, new DistanceSqComparator(refLat, refLng));
            deduped = new ArrayList<>(deduped.subList(0, MAX_CACHED_CAMERAS));
        }
        return Collections.unmodifiableList(deduped);
    }

    private static boolean isInsideAnyCleanBox(double lat, double lng, List<double[]> cleanBoxes) {
        if (cleanBoxes == null || cleanBoxes.isEmpty()) return false;
        for (int i = 0; i < cleanBoxes.size(); i++) {
            double[] b = cleanBoxes.get(i);
            double insetLat = (b[2] - b[0]) * 0.04;
            double insetLng = (b[3] - b[1]) * 0.04;
            if (lat >= b[0] + insetLat && lat <= b[2] - insetLat
                    && lng >= b[1] + insetLng && lng <= b[3] - insetLng) {
                return true;
            }
        }
        return false;
    }

    private static void refreshMapIfNeeded(boolean nav) {
        if (!nav) {
            if (!MAP) return;
            List<MobileCamera> visible = selectVisible(false);
            StringBuilder sb = new StringBuilder(visible.size() * 14);
            for (int i = 0; i < visible.size(); i++) {
                MobileCamera cam = visible.get(i);
                sb.append(cam.id).append(':').append(cam.confirmations).append(',');
            }
            String digest = sb.toString();
            if (!digest.equals(lastMapPinDigest)) {
                lastMapPinDigest = digest;
                invalidateMemoizedLists();
                SavedOnMap.refresh();
            }
            return;
        }
        if (!NAV) return;
        List<MobileCamera> visible = selectVisible(true);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < visible.size(); i++) {
            MobileCamera cam = visible.get(i);
            sb.append(cam.id).append(':').append(cam.confirmations).append(',');
        }
        String digest = sb.toString();
        if (!digest.equals(lastCorridorDigest)) {
            lastCorridorDigest = digest;
            invalidateMemoizedLists();
            SavedOnMap.refresh();
        }
    }

    private static AtudoParseResult parseAtudoResponse(String json, boolean includeFixed) throws Exception {
        JSONObject root = new JSONObject(json);
        if (root.isNull("pois")) {
            return new AtudoParseResult(Collections.<MobileCamera>emptyList(), Collections.<ClusterPoint>emptyList(), true);
        }
        JSONArray pois = root.optJSONArray("pois");
        if (pois == null) {
            return new AtudoParseResult(Collections.<MobileCamera>emptyList(), Collections.<ClusterPoint>emptyList(), true);
        }

        long now = System.currentTimeMillis();
        TimeZone berlin = TimeZone.getTimeZone("Europe/Berlin");
        SimpleDateFormat fmtDateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT);
        fmtDateTime.setTimeZone(berlin);
        SimpleDateFormat fmtDateOnly = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
        fmtDateOnly.setTimeZone(berlin);

        List<MobileCamera> rawList = new ArrayList<>(pois.length());
        List<ClusterPoint> clusters = new ArrayList<>();

        for (int i = 0; i < pois.length(); i++) {
            JSONObject p = pois.optJSONObject(i);
            if (p == null) continue;

            double lat = p.optDouble("lat", Double.NaN);
            double lng = p.optDouble("lng", Double.NaN);
            if (Double.isNaN(lat) || Double.isNaN(lng) || (lat == 0.0 && lng == 0.0)) continue;

            String typeStr = optStr(p, "type").trim().toLowerCase(Locale.ROOT);
            int typeNum = parseInt(typeStr, -1);
            if (typeNum == 1000 || "1000".equals(typeStr)) {
                int count = Math.max(1, parseInt(optStr(p, "counter"), 2));
                clusters.add(new ClusterPoint(lat, lng, count));
                continue;
            }

            JSONObject infoObj = optJsonObj(p.opt("info"));
            boolean partlyFixed = infoObj != null
                    && ("1".equals(optStr(infoObj, "partly_fixed")) || infoObj.optInt("partly_fixed", 0) == 1);
            String rawVmax = optStr(p, "vmax");
            boolean redLightHint = "rot".equalsIgnoreCase(rawVmax)
                    || typeNum == 2
                    || typeNum == 107
                    || typeNum == 111;

            int kind;
            if ("vwd".equals(typeStr) || "vwda".equals(typeStr)) {
                kind = KIND_POLICE;
            } else if ("ts".equals(typeStr) || typeNum == 7 || (partlyFixed && !redLightHint)) {
                kind = KIND_TRAILER;
            } else if (redLightHint) {
                if (typeNum >= 100 && !partlyFixed && !includeFixed) continue;
                kind = KIND_MOBILE_REDLIGHT;
            } else if (typeNum == 6) {
                kind = KIND_MOBILE_DISTANCE;
            } else if (typeNum >= 0 && typeNum < 20) {
                kind = KIND_MOBILE_SPEED;
            } else if (typeNum >= 101 && typeNum <= 115) {
                if (!includeFixed) continue;
                kind = (typeNum == 101 || typeNum == 102 || typeNum == 103) ? KIND_MOBILE_DISTANCE : KIND_FIXED_SPEED;
            } else {
                continue;
            }

            String id = optStr(p, "id");
            if (id.isEmpty()) id = optStr(p, "key");
            if (id.isEmpty()) id = String.format(Locale.ROOT, "%.5f,%.5f", lat, lng);
            id = "blz:" + id;

            boolean suppressVmax = (kind == KIND_MOBILE_REDLIGHT
                    || kind == KIND_MOBILE_DISTANCE
                    || kind == KIND_POLICE);
            int speedLimitKmh = suppressVmax ? 0 : parseNumericSpeed(rawVmax);
            String vmax = suppressVmax ? "" : formatVmax(rawVmax);

            JSONObject addr = p.optJSONObject("address");
            String street = addr != null ? optStr(addr, "street") : "";
            if (street.isEmpty()) street = optStr(p, "street");
            if (street.isEmpty() && addr != null) street = optStr(addr, "city");

            int confirms = Math.max(0, parseInt(optStr(p, "counter"), 0));
            long created = parseDate(fmtDateTime, fmtDateOnly, optStr(p, "create_date"), now);
            long confirmed = parseDate(fmtDateTime, fmtDateOnly, optStr(p, "confirm_date"), created);

            String infoNote = buildInfoNote(p, infoObj, kind, typeNum);
            rawList.add(new MobileCamera(id, lat, lng, kind, vmax, speedLimitKmh,
                    street, confirms, created, confirmed, infoNote, ORIGIN_BLITZER, now));
        }

        Collections.sort(rawList, CameraPriorityComparator.INSTANCE);
        List<MobileCamera> deduped = new ArrayList<>(rawList.size());
        for (int i = 0; i < rawList.size(); i++) {
            MobileCamera cand = rawList.get(i);
            boolean duplicate = false;
            for (int j = 0; j < deduped.size(); j++) {
                MobileCamera kept = deduped.get(j);
                if (kept.kind == cand.kind && distMeters(kept.lat, kept.lng, cand.lat, cand.lng) <= DEDUPE_METERS) {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate) deduped.add(cand);
        }
        return new AtudoParseResult(Collections.unmodifiableList(deduped), clusters, false);
    }

    private static String optStr(JSONObject o, String key) {
        if (o == null || o.isNull(key)) return "";
        Object v = o.opt(key);
        return v == null || v == JSONObject.NULL ? "" : String.valueOf(v).trim();
    }

    private static JSONObject optJsonObj(Object raw) {
        if (raw == null || raw == JSONObject.NULL) return null;
        if (raw instanceof JSONObject) return (JSONObject) raw;
        String s = String.valueOf(raw).trim();
        if (s.startsWith("{")) {
            try { return new JSONObject(s); } catch (Throwable ignored) {}
        }
        return null;
    }

    private static String buildInfoNote(JSONObject p, JSONObject infoObj, int kind, int typeNum) {
        if (kind == KIND_POLICE) {
            String reason = optStr(p, "reason");
            if (reason.isEmpty() && infoObj != null) reason = optStr(infoObj, "reason");
            if (!reason.isEmpty()) {
                String clean = reason.replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();
                return clean.length() > 90 ? clean.substring(0, 87) + "..." : clean;
            }
        }
        if (typeNum == 112) return "Section Control";
        if (typeNum == 114) return "Tunnel camera";
        if (infoObj != null) {
            String lenKm = optStr(infoObj, "length_km");
            if (!lenKm.isEmpty() && !"0".equals(lenKm)) return lenKm + " km section";
            String c180 = optStr(infoObj, "count_180d");
            if (!c180.isEmpty() && !"0".equals(c180)) return c180 + "x in 180d";
        }
        return "";
    }

    // ---- warm-restart cache (serialized resolved cameras) ------------------------------

    private static void saveWarmCache(double lat, double lng, double halfLat, double halfLng,
                                      long wallMs, List<MobileCamera> items) {
        Context c = Shapes.appContext();
        if (c == null) return;
        try {
            JSONObject wrap = new JSONObject();
            wrap.put("lat", lat);
            wrap.put("lng", lng);
            wrap.put("halfLat", halfLat);
            wrap.put("halfLng", halfLng);
            wrap.put("wallMs", wallMs);
            wrap.put("sourceMode", SOURCE_MODE);
            JSONArray regArr = new JSONArray();
            List<FetchedRegion> regions = coveredRegions;
            int regLimit = Math.min(regions.size(), 24);
            for (int i = 0; i < regLimit; i++) {
                FetchedRegion r = regions.get(i);
                JSONObject ro = new JSONObject();
                ro.put("lat", r.centerLat);
                ro.put("lng", r.centerLng);
                ro.put("hLat", r.halfLat);
                ro.put("hLng", r.halfLng);
                ro.put("wMs", r.fetchedWallMs);
                regArr.put(ro);
            }
            wrap.put("regions", regArr);
            JSONArray arr = new JSONArray();
            List<MobileCamera> nearestItems = items;
            if (items.size() > 800) {
                nearestItems = new ArrayList<>(items);
                Collections.sort(nearestItems, new DistanceSqComparator(lat, lng));
            }
            int limit = Math.min(nearestItems.size(), 800);
            for (int i = 0; i < limit; i++) {
                MobileCamera cam = nearestItems.get(i);
                JSONObject o = new JSONObject();
                o.put("id", cam.id);
                o.put("lat", cam.lat);
                o.put("lng", cam.lng);
                o.put("kind", cam.kind);
                o.put("vmax", cam.vmax);
                o.put("kmh", cam.speedLimitKmh);
                o.put("street", cam.street);
                o.put("conf", cam.confirmations);
                o.put("cMs", cam.createdAtMs);
                o.put("fMs", cam.confirmedAtMs);
                o.put("note", cam.infoNote);
                o.put("orig", cam.origin);
                arr.put(o);
            }
            wrap.put("items", arr);
            File f = new File(c.getCacheDir(), CACHE_FILE);
            try (OutputStream out = new FileOutputStream(f)) {
                out.write(wrap.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Throwable ignored) {}
    }

    private static void loadWarmCache(Context c) {
        if (c == null) return;
        File f = new File(c.getCacheDir(), CACHE_FILE);
        if (!f.isFile()) return;
        try (InputStream is = new FileInputStream(f)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) > 0) out.write(buf, 0, n);
            JSONObject wrap = new JSONObject(out.toString("UTF-8"));
            long maxAllowed = Math.max(MIN_WARM_CACHE_MS, currentIntervalMs());
            long nowWall = System.currentTimeMillis();
            long nowElapsed = SystemClock.elapsedRealtime();
            long wallMs = wrap.optLong("wallMs", 0L);
            long age = nowWall - wallMs;
            if (age < 0 || age > maxAllowed) return;
            if (wrap.optInt("sourceMode", SOURCE_BLITZER_MOBILE) != SOURCE_MODE) return;

            JSONArray arr = wrap.optJSONArray("items");
            if (arr == null || arr.length() == 0) return;
            List<MobileCamera> restored = new ArrayList<>(arr.length());
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                restored.add(new MobileCamera(
                        optStr(o, "id"),
                        o.optDouble("lat", 0.0),
                        o.optDouble("lng", 0.0),
                        o.optInt("kind", KIND_MOBILE_SPEED),
                        optStr(o, "vmax"),
                        o.optInt("kmh", 0),
                        optStr(o, "street"),
                        o.optInt("conf", 0),
                        o.optLong("cMs", wallMs),
                        o.optLong("fMs", wallMs),
                        optStr(o, "note"),
                        o.optInt("orig", ORIGIN_BLITZER),
                        wallMs));
            }
            if (fetchedAtElapsed == 0L && !restored.isEmpty()) {
                cached = Collections.unmodifiableList(restored);
                fetchedLat = wrap.getDouble("lat");
                fetchedLng = wrap.getDouble("lng");
                fetchedHalfLat = wrap.getDouble("halfLat");
                fetchedHalfLng = wrap.getDouble("halfLng");
                fetchedAtWall = wallMs;
                long baseElapsed = Math.max(1L, nowElapsed - age);
                fetchedAtElapsed = baseElapsed;

                List<FetchedRegion> restoredRegions = new ArrayList<>();
                JSONArray regArr = wrap.optJSONArray("regions");
                if (regArr != null && regArr.length() > 0) {
                    for (int i = 0; i < regArr.length(); i++) {
                        JSONObject ro = regArr.optJSONObject(i);
                        if (ro == null) continue;
                        long rwMs = ro.optLong("wMs", wallMs);
                        long rAge = Math.max(0L, nowWall - rwMs);
                        if (rAge <= maxAllowed) {
                            restoredRegions.add(new FetchedRegion(
                                    ro.optDouble("lat", fetchedLat),
                                    ro.optDouble("lng", fetchedLng),
                                    ro.optDouble("hLat", Math.max(REGIONAL_HALF_LAT, fetchedHalfLat)),
                                    ro.optDouble("hLng", Math.max(REGIONAL_MAX_HALF_LNG, fetchedHalfLng)),
                                    Math.max(1L, nowElapsed - rAge),
                                    rwMs));
                        }
                    }
                }
                if (restoredRegions.isEmpty()) {
                    restoredRegions.add(new FetchedRegion(
                            fetchedLat, fetchedLng,
                            Math.max(REGIONAL_HALF_LAT, fetchedHalfLat),
                            Math.max(REGIONAL_MAX_HALF_LNG, fetchedHalfLng),
                            baseElapsed, wallMs));
                }
                coveredRegions = Collections.unmodifiableList(restoredRegions);
                invalidateMemoizedLists();
                SavedOnMap.refresh();
                MobileCameraOverlay.onSettingsOrStateChanged();
            }
        } catch (Throwable ignored) {}
    }

    // ---- normal map view vs navigation rendering ---------------------------------------

    static boolean passesTypeAndConfirmFilter(MobileCamera cam, int minConfs,
                                              boolean filterRedLight, boolean allowPolice) {
        if (cam.kind == KIND_MOBILE_REDLIGHT && filterRedLight) return false;
        if (cam.kind == KIND_POLICE && !allowPolice) return false;
        if (cam.kind == KIND_FIXED_SPEED && SOURCE_MODE < SOURCE_BLITZER_ALL) return false;
        if (cam.kind != KIND_POLICE && cam.kind != KIND_FIXED_SPEED && cam.confirmations < minConfs) return false;
        return true;
    }

    /**
     * Returns the exact list of speed cameras currently rendered as native Google Maps icons via SavedOnMap,
     * so the temporary pulsing red glow indicator highlights the exact same traps.
     */
    static List<MobileCamera> activeMapCameras() {
        if (!ON) return Collections.emptyList();
        mapItems();
        return memoizedMapCameras;
    }

    static List<Object> mapItems() {
        if (!ON || Steer.isPublicTransportSuppressed()) {
            memoizedMapCameras = Collections.emptyList();
            memoizedMapItems = Collections.emptyList();
            memoizedMapItemsKey = "";
            return Collections.emptyList();
        }
        boolean nav = navigating || debugNavActive;
        boolean routePreview = !nav && (Steer.sessionOpen() || SavedOnMap.isRouteDrawn());
        if (nav && !NAV) return Collections.emptyList();
        if (!nav && !MAP && !WATCHER && !hasScannedInSession && !(routePreview && NAV)) return Collections.emptyList();

        double anchorLat = !Double.isNaN(lastLiveCamLat) && !Double.isNaN(lastLiveCamLng)
                ? lastLiveCamLat
                : (!Double.isNaN(spotlightFocusLat) ? spotlightFocusLat
                        : (!Double.isNaN(fetchedLat) ? fetchedLat : (lastLocation != null ? lastLocation.getLatitude() : 0.0)));
        double anchorLng = !Double.isNaN(lastLiveCamLat) && !Double.isNaN(lastLiveCamLng)
                ? lastLiveCamLng
                : (!Double.isNaN(spotlightFocusLng) ? spotlightFocusLng
                        : (!Double.isNaN(fetchedLng) ? fetchedLng : (lastLocation != null ? lastLocation.getLongitude() : 0.0)));
        if (debugNavActive) {
            anchorLat = !Double.isNaN(debugUserLat) ? debugUserLat : debugStartLat;
            anchorLng = !Double.isNaN(debugUserLng) ? debugUserLng : debugStartLng;
        } else if ((nav || WATCHER) && lastLocation != null) {
            anchorLat = lastLocation.getLatitude();
            anchorLng = lastLocation.getLongitude();
        } else if (routePreview && !Double.isNaN(lastLiveCamLat) && !Double.isNaN(lastLiveCamLng)) {
            anchorLat = lastLiveCamLat;
            anchorLng = lastLiveCamLng;
        }
        // On nav map, quantize to ~320m + route along bucket so passed/off-route traps prune crisply
        // while SavedOnMap.cachedItem keeps pin identity stable on the GL canvas.
        long qAnchorLat = nav ? Math.round(anchorLat * 320.0) : (WATCHER ? Math.round(anchorLat * 48.0) : Math.round(anchorLat * 16.0));
        long qAnchorLng = nav ? Math.round(anchorLng * 320.0) : (WATCHER ? Math.round(anchorLng * 48.0) : Math.round(anchorLng * 16.0));
        long qNavAlong = nav ? Math.round(lockedRouteAlongM / 250.0) : 0L;
        int navRouteState = (nav || routePreview) ? (candidateRoutes.size() * 31 + lockedRouteIdx) : 0;
        MobileCamera wWake = !nav ? activeWatcherWakeCam() : null;
        String alertId = nav ? activeNavAlertCamId : (wWake != null ? wWake.id : "");
        String dbgPrimId = (debugNavActive && debugPrimaryCam != null) ? debugPrimaryCam.id : "";
        List<WazeAlerts.Alert> waze = WazeAlerts.activeAlertsSnapshot();
        String key = System.identityHashCode(cached) + ":" + System.identityHashCode(cachedRoadTile)
                + ":" + (nav ? 1 : 0) + ":" + (routePreview ? 1 : 0) + ":" + (debugNavActive ? 1 : 0) + ":" + (WATCHER ? 1 : 0) + ":"
                + (MAP ? 1 : 0) + ":" + (hasScannedInSession ? 1 : 0) + ":" + MIN_CONFIRMS_IDX + ":" + mapAnchorEpoch + ":"
                + (FILTER_REDLIGHT ? 1 : 0) + ":" + (POLICE ? 1 : 0) + ":" + SOURCE_MODE + ":"
                + RENDER_MODE + ":" + MARKER_SIZE + ":" + ICON_STYLE + ":"
                + navRouteState + ":" + qNavAlong + ":" + alertId + ":" + dbgPrimId + ":"
                + (waze != null ? waze.size() : 0) + ":" + qAnchorLat + ":" + qAnchorLng;
        if (key.equals(memoizedMapItemsKey)) {
            return memoizedMapItems;
        }

        List<MobileCamera> chosen = selectVisible(nav);
        if (chosen.isEmpty()) {
            memoizedMapCameras = Collections.emptyList();
            memoizedMapItems = Collections.emptyList();
            memoizedMapItemsKey = key;
            return memoizedMapItems;
        }
        memoizedMapCameras = Collections.unmodifiableList(new ArrayList<>(chosen));
        List<RouteGeometry> previewRoutes = routePreview ? freshCandidateRoutesForPreview() : Collections.emptyList();
        RouteMatch activeNavRoute = (nav && !debugNavActive) ? matchUserToRoutes(anchorLat, anchorLng, currentHeading) : null;
        List<RouteGeometry> navCandidateRoutes = (nav && !debugNavActive && activeNavRoute == null)
                ? candidateRoutes : Collections.emptyList();
        List<Object> out = new ArrayList<>(chosen.size());
        Map<String, Object> lists = new HashMap<>();
        // Bucket subtitle age to 5-minute intervals so SavedOnMap.cachedItem reuses identical pin instances!
        long bucketedNowMs = (System.currentTimeMillis() / 300_000L) * 300_000L;
        int iconStyle = ICON_STYLE;
        for (int i = 0; i < chosen.size(); i++) {
            MobileCamera cam = chosen.get(i);
            boolean isAlertPin = !alertId.isEmpty() && alertId.equals(cam.id);
            boolean onRouteHighlight = false;
            if (routePreview && !previewRoutes.isEmpty()) {
                onRouteHighlight = isPointOnAnyCandidateRoute(cam.lat, cam.lng, previewRoutes, 65.0);
            } else if (nav && !debugNavActive) {
                if (activeNavRoute != null) {
                    boolean exactFixed = isExactStationaryCamera(cam);
                    onRouteHighlight = projectPointOnRouteStrict(
                            activeNavRoute.route, activeNavRoute.alongM, -12.0, 15_000.0,
                            cam.lat, cam.lng, exactFixed, cam.street, null);
                } else if (!navCandidateRoutes.isEmpty()) {
                    onRouteHighlight = isPointOnAnyCandidateRoute(cam.lat, cam.lng, navCandidateRoutes, 65.0);
                }
            }
            String listModeKey = "ungoogled:mobile:" + iconStyle + ":" + cam.kind;
            String listEmoji = emoji(cam.kind);
            Object list = lists.get(listModeKey);
            if (list == null && !lists.containsKey(listModeKey)) {
                list = SavedOnMap.cachedListInfo(
                        listModeKey,
                        "CUSTOM",
                        listTitle(cam.kind),
                        listEmoji);
                lists.put(listModeKey, list);
            }
            String title = nativePinTitle(cam, isAlertPin, onRouteHighlight);
            String subtitle = subtitle(cam, Math.max(bucketedNowMs, Math.max(cam.createdAtMs, cam.confirmedAtMs)));
            Object item = SavedOnMap.cachedItem(0, 0, cam.lat, cam.lng, title, subtitle, 0, list, false);
            if (item != null) out.add(item);
        }
        List<Object> unmod = Collections.unmodifiableList(out);
        memoizedMapItems = unmod;
        memoizedMapItemsKey = key;
        return unmod;
    }

    private static String shortKindWord(int kind) {
        switch (kind) {
            case KIND_TRAILER: return "Trailer";
            case KIND_MOBILE_REDLIGHT: return "Red light";
            case KIND_MOBILE_DISTANCE: return "Distance";
            case KIND_POLICE: return "Police";
            case KIND_FIXED_SPEED: return "Fixed cam";
            default: return "Mobile cam";
        }
    }

    private static String nativePinTitle(MobileCamera cam, boolean isAlertPin, boolean onRoute) {
        int size = MARKER_SIZE;
        String speedNum = (!cam.vmax.isEmpty() && !"?".equals(cam.vmax))
                ? cam.vmax.replace(" km/h", "").trim()
                : "";
        if (size == MARKER_SIZE_MINIMAL) {
            if (isAlertPin || onRoute) {
                return !speedNum.isEmpty() ? speedNum : shortKindWord(cam.kind);
            }
            return "";
        }
        if (size == MARKER_SIZE_COMPACT) {
            return !speedNum.isEmpty() ? speedNum : shortKindWord(cam.kind);
        }
        if (size == MARKER_SIZE_LARGE) {
            String full = label(cam);
            return (isAlertPin || onRoute) ? (full + " · ON ROUTE") : full;
        }
        // MARKER_SIZE_STANDARD: ultra-scannable speed limit front-and-center
        if (!speedNum.isEmpty()) {
            if (cam.kind == KIND_MOBILE_REDLIGHT) {
                return speedNum + " · Red light";
            } else if (cam.kind == KIND_TRAILER) {
                return speedNum + " · Trailer";
            } else if (cam.kind == KIND_MOBILE_DISTANCE) {
                return speedNum + " · Distance";
            } else {
                return speedNum + " km/h";
            }
        }
        return shortKindWord(cam.kind);
    }

    private static List<MobileCamera> selectVisible(boolean nav) {
        double refLat = Double.NaN, refLng = Double.NaN;
        if (debugNavActive) {
            refLat = !Double.isNaN(debugUserLat) ? debugUserLat : debugStartLat;
            refLng = !Double.isNaN(debugUserLng) ? debugUserLng : debugStartLng;
        } else if (nav) {
            Location l = lastLocation;
            if (l != null) {
                refLat = l.getLatitude();
                refLng = l.getLongitude();
            } else if (!Double.isNaN(lastLiveCamLat) && !Double.isNaN(lastLiveCamLng)) {
                refLat = lastLiveCamLat;
                refLng = lastLiveCamLng;
            } else if (!Double.isNaN(fetchedLat)) {
                refLat = fetchedLat;
                refLng = fetchedLng;
            }
        } else {
            boolean routePreview = Steer.sessionOpen() || SavedOnMap.isRouteDrawn();
            if (routePreview && !Double.isNaN(lastLiveCamLat) && !Double.isNaN(lastLiveCamLng)) {
                refLat = lastLiveCamLat;
                refLng = lastLiveCamLng;
            } else if (WATCHER && lastLocation != null) {
                refLat = lastLocation.getLatitude();
                refLng = lastLocation.getLongitude();
            } else if (!Double.isNaN(lastLiveCamLat) && !Double.isNaN(lastLiveCamLng)) {
                refLat = lastLiveCamLat;
                refLng = lastLiveCamLng;
            } else if (!Double.isNaN(spotlightFocusLat) && !Double.isNaN(spotlightFocusLng)) {
                refLat = spotlightFocusLat;
                refLng = spotlightFocusLng;
            } else if (!Double.isNaN(fetchedLat) && !Double.isNaN(fetchedLng)) {
                refLat = fetchedLat;
                refLng = fetchedLng;
            } else if (lastLocation != null) {
                refLat = lastLocation.getLatitude();
                refLng = lastLocation.getLongitude();
            }
        }

        List<MobileCamera> source = withLiveExternalSources(cached, refLat, refLng);
        if (debugNavActive && (debugPrimaryCam != null || debugSecondaryCam != null)) {
            List<MobileCamera> merged = new ArrayList<>(source.size() + 2);
            if (debugPrimaryCam != null) merged.add(debugPrimaryCam);
            if (debugSecondaryCam != null) merged.add(debugSecondaryCam);
            for (int i = 0; i < source.size(); i++) {
                MobileCamera c = source.get(i);
                if (debugPrimaryCam != null && debugPrimaryCam.id.equals(c.id)) continue;
                if (debugSecondaryCam != null && debugSecondaryCam.id.equals(c.id)) continue;
                merged.add(c);
            }
            source = merged;
        }
        if (source.isEmpty()) return Collections.emptyList();

        if (Double.isNaN(refLat) || Double.isNaN(refLng)) {
            if (!nav && (Steer.sessionOpen() || SavedOnMap.isRouteDrawn())) {
                List<RouteGeometry> routes = freshCandidateRoutesForPreview();
                if (!routes.isEmpty() && routes.get(0) != null) {
                    double[] mid = routes.get(0).pointAtAlong(routes.get(0).totalLengthM * 0.5);
                    if (mid != null) {
                        refLat = mid[0];
                        refLng = mid[1];
                    }
                }
            }
            if (Double.isNaN(refLat) || Double.isNaN(refLng)) {
                refLat = source.get(0).lat;
                refLng = source.get(0).lng;
            }
        }

        int cap = nav ? MAX_NAV_PINS : MAX_NORMAL_PINS;
        RouteMatch rm = (nav && !debugNavActive) ? matchUserToRoutes(refLat, refLng, currentHeading) : null;
        return selectVisibleAt(source, refLat, refLng, currentHeading, nav,
                CONFIRM_THRESHOLDS[MIN_CONFIRMS_IDX], FILTER_REDLIGHT, POLICE, rm, cap);
    }

    static List<MobileCamera> selectVisibleAt(List<MobileCamera> source, double lat, double lng,
                                              float heading, boolean nav, int minConfs,
                                              boolean filterRedLight, boolean allowPolice,
                                              RouteMatch activeRoute, int cap) {
        if (!nav) {
            boolean routePreview = Steer.sessionOpen() || SavedOnMap.isRouteDrawn();
            List<RouteGeometry> previewRoutes = routePreview ? freshCandidateRoutesForPreview() : Collections.emptyList();
            if (!previewRoutes.isEmpty()) {
                List<MobileCamera> onRouteCams = new ArrayList<>();
                List<MobileCamera> offRouteCams = new ArrayList<>();
                for (int i = 0; i < source.size(); i++) {
                    MobileCamera cam = source.get(i);
                    if (!passesTypeAndConfirmFilter(cam, minConfs, filterRedLight, allowPolice)) continue;
                    if (isPointOnAnyCandidateRoute(cam.lat, cam.lng, previewRoutes, 65.0)) {
                        onRouteCams.add(cam);
                    } else {
                        offRouteCams.add(cam);
                    }
                }
                DistanceSqComparator cmp = new DistanceSqComparator(lat, lng);
                Collections.sort(onRouteCams, cmp);
                Collections.sort(offRouteCams, cmp);
                List<MobileCamera> out = new ArrayList<>(Math.min(cap, onRouteCams.size() + offRouteCams.size()));
                for (int i = 0; i < onRouteCams.size() && out.size() < cap; i++) out.add(onRouteCams.get(i));
                for (int i = 0; i < offRouteCams.size() && out.size() < cap; i++) out.add(offRouteCams.get(i));
                return out;
            }
            List<MobileCamera> candidates = new ArrayList<>();
            for (int i = 0; i < source.size(); i++) {
                MobileCamera cam = source.get(i);
                if (passesTypeAndConfirmFilter(cam, minConfs, filterRedLight, allowPolice)) {
                    candidates.add(cam);
                }
            }
            Collections.sort(candidates, new DistanceSqComparator(lat, lng));
            return candidates.size() <= cap ? candidates : candidates.subList(0, cap);
        }

        // Active Turn-by-Turn Navigation map pins:
        // 1. Active alert trap + all upcoming traps on the active route (up to 15 km ahead, never
        //    dropped just because alternative routes diverge ahead) come first.
        // 2. If activeRoute isn't locked yet (parked at start, GPS settling, mid-reroute), prioritize
        //    traps along candidateRoutes.
        // 3. Fill remaining slots up to cap with nearby traps (within 8 km) so native map pins never
        //    disappear during navigation while audio/HUD alerts remain strictly route-locked.
        String alertId = activeNavAlertCamId;
        List<NavRoadMarker> onRouteRanked = new ArrayList<>();
        List<MobileCamera> nearbyFallback = new ArrayList<>();
        Set<String> seenIds = new HashSet<>();
        List<RouteGeometry> fallbackRoutes = (activeRoute == null) ? candidateRoutes : Collections.emptyList();
        double[] alongOut = new double[1];

        for (int i = 0; i < source.size(); i++) {
            MobileCamera cam = source.get(i);
            boolean isAlerted = !alertId.isEmpty() && alertId.equals(cam.id);
            if (!isAlerted && !passesTypeAndConfirmFilter(cam, minConfs, filterRedLight, allowPolice)) continue;
            if (isAlerted) {
                double d = Math.max(0.0, activeWarnLastDistM > 0.0 ? activeWarnLastDistM : distMeters(lat, lng, cam.lat, cam.lng));
                onRouteRanked.add(new NavRoadMarker(cam, d, true, true));
                seenIds.add(cam.id);
                continue;
            }
            if (activeRoute != null) {
                boolean exactFixed = isExactStationaryCamera(cam);
                if (projectPointOnRouteStrict(activeRoute.route, activeRoute.alongM, -12.0, 15_000.0,
                        cam.lat, cam.lng, exactFixed, cam.street, alongOut)) {
                    onRouteRanked.add(new NavRoadMarker(cam, alongOut[0], false, true));
                    seenIds.add(cam.id);
                    continue;
                }
            } else if (!fallbackRoutes.isEmpty()
                    && isPointOnAnyCandidateRoute(cam.lat, cam.lng, fallbackRoutes, 65.0)) {
                double d = distMeters(lat, lng, cam.lat, cam.lng);
                if (d <= 20_000.0) {
                    onRouteRanked.add(new NavRoadMarker(cam, d, false, true));
                    seenIds.add(cam.id);
                    continue;
                }
            }
            double distM = distMeters(lat, lng, cam.lat, cam.lng);
            if (distM <= 8_000.0) {
                nearbyFallback.add(cam);
            }
        }

        Collections.sort(onRouteRanked, NavMarkerPriorityComparator.INSTANCE);
        Collections.sort(nearbyFallback, new DistanceSqComparator(lat, lng));

        List<MobileCamera> out = new ArrayList<>(Math.min(cap, onRouteRanked.size() + nearbyFallback.size()));
        for (int i = 0; i < onRouteRanked.size() && out.size() < cap; i++) {
            out.add(onRouteRanked.get(i).cam);
        }
        for (int i = 0; i < nearbyFallback.size() && out.size() < cap; i++) {
            MobileCamera cam = nearbyFallback.get(i);
            if (seenIds.add(cam.id)) {
                out.add(cam);
            }
        }
        return out;
    }

    /**
     * Used by SpeedCameras (OSM) and WazeAlerts so their pins and chimes also strictly ignore
     * off-route speed traps during active turn-by-turn navigation.
     */
    static boolean isNavRouteFilterActive() {
        return navigating && !debugNavActive && (!candidateRoutes.isEmpty() || lastLocation != null);
    }

    static boolean isPointOnActiveNavRoute(double camLat, double camLng, double maxAheadM, boolean exactFixed) {
        if (!navigating || debugNavActive) return true;
        Location cur = lastLocation;
        if (cur == null) return false;
        double lat = cur.getLatitude(), lng = cur.getLongitude();
        RouteMatch rm = matchUserToRoutes(lat, lng, currentHeading);
        if (rm != null) {
            double[] alongOut = new double[1];
            if (!projectPointOnRouteStrict(rm.route, rm.alongM, -8.0, maxAheadM,
                    camLat, camLng, exactFixed, null, alongOut)) {
                return false;
            }
            double drivenHeading = computeSmoothedDrivenHeading(lat, lng, currentSpeedMs, currentHeading,
                    snapshotRecentDriveTrack(SystemClock.elapsedRealtime()));
            List<RouteGeometry> sharedAlts = collectSharedAltRoutes(rm, lat, lng, drivenHeading);
            if (sharedAlts != null && alongOut[0] > 350.0 && !isPointOnAllRoutes(sharedAlts, camLat, camLng, 26.0)) {
                return false;
            }
            return true;
        }
        // If we have Google route polylines but driver momentarily drifted / is rerouting, suppress off-route pins
        if (!candidateRoutes.isEmpty()) return false;

        // No Google route polylines at all: tight forward corridor only (never a 360° radius)
        double drivenHeading = computeSmoothedDrivenHeading(lat, lng, currentSpeedMs, currentHeading,
                snapshotRecentDriveTrack(SystemClock.elapsedRealtime()));
        double effHdg = !Double.isNaN(drivenHeading) ? drivenHeading
                : (!Float.isNaN(currentHeading) ? (double) currentHeading : Double.NaN);
        if (Double.isNaN(effHdg)) return false;
        double d = distMeters(lat, lng, camLat, camLng);
        if (d < 5.0 || d > Math.min(550.0, maxAheadM)) return false;
        double off = angleDiff(bearingDeg(lat, lng, camLat, camLng), effHdg);
        if (off > 14.0) return false;
        double lateralM = d * Math.sin(Math.toRadians(off));
        if (lateralM > (exactFixed ? 15.0 : 20.0)) return false;
        return !isTrapConflictingWithRouteDirection(
                camLat, camLng, Double.NaN, Double.NaN, effHdg, lateralM, exactFixed, null);
    }

    private static List<RouteGeometry> collectSharedAltRoutes(RouteMatch activeRoute, double lat, double lng,
                                                              double drivenHeading) {
        if (activeRoute == null) return null;
        List<RouteGeometry> allRoutes = candidateRoutes;
        if (allRoutes.size() <= 1) return null;
        List<RouteGeometry> shared = null;
        for (int rIdx = 0; rIdx < allRoutes.size(); rIdx++) {
            RouteGeometry alt = allRoutes.get(rIdx);
            if (alt == activeRoute.route) continue;
            RouteProjection altUser = alt.projectAhead(lat, lng, 0.0, alt.totalLengthM);
            if (altUser != null && altUser.crossTrackM <= 24.0) {
                if (Double.isNaN(drivenHeading) || currentSpeedMs < 2.0f
                        || angleDiff(drivenHeading, alt.localBearing(altUser.segIdx, altUser.projT)) <= 55.0) {
                    if (shared == null) shared = new ArrayList<>(2);
                    shared.add(alt);
                }
            }
        }
        return shared;
    }

    private static boolean isPointOnAllRoutes(List<RouteGeometry> routes, double lat, double lng, double maxCrossM) {
        if (routes == null || routes.isEmpty()) return true;
        for (int i = 0; i < routes.size(); i++) {
            RouteGeometry alt = routes.get(i);
            RouteProjection altCam = alt.projectAhead(lat, lng, 0.0, alt.totalLengthM);
            if (altCam == null || altCam.crossTrackM > maxCrossM) {
                return false;
            }
        }
        return true;
    }

    /**
     * Rejects cameras projecting onto a sharp turn's corner vertex (projT near 0 or 1) that actually
     * sit past the turn on the un-taken straight continuation or the wrong arm of an intersection.
     */
    private static boolean isCornerVertexOvershoot(RouteGeometry rg, RouteProjection proj,
                                                   double camLat, double camLng) {
        if (rg == null || proj == null || proj.crossTrackM <= 8.0) return false;
        int vIdx = -1;
        if (proj.projT <= 0.04) vIdx = proj.segIdx;
        else if (proj.projT >= 0.96) vIdx = proj.segIdx + 1;
        if (vIdx <= 0 || vIdx >= rg.n - 1) return false;

        double inBrg = rg.segBrg[vIdx - 1];
        double outBrg = rg.segBrg[vIdx];
        if (angleDiff(inBrg, outBrg) < 25.0) return false;

        double vLat = rg.pts[vIdx * 2];
        double vLng = rg.pts[vIdx * 2 + 1];
        double vToCam = bearingDeg(vLat, vLng, camLat, camLng);

        // Camera lies straight ahead past the turn (un-taken road continuation)
        if (angleDiff(vToCam, inBrg) <= 38.0 && angleDiff(vToCam, outBrg) >= 26.0) {
            return true;
        }
        // Camera lies on the opposite/un-taken arm of the cross street at the turn
        double revOut = (outBrg + 180.0) % 360.0;
        double revIn = (inBrg + 180.0) % 360.0;
        if (angleDiff(vToCam, revOut) <= 38.0 && angleDiff(vToCam, revIn) >= 26.0) {
            return true;
        }
        return false;
    }

    /**
     * Single source of truth for whether a speed trap lies strictly on the active navigation route.
     * Applies tight cross-track tolerances, corner-vertex overshoot rejection, and OSM + street-name
     * direction/carriageway/cross-street conflict checks (never bypassed on bends).
     */
    private static boolean projectPointOnRouteStrict(RouteGeometry rg, double userAlongM,
                                                     double minOffsetM, double maxAheadM,
                                                     double camLat, double camLng,
                                                     boolean exactFixed, String camStreet,
                                                     double[] outAlongAhead) {
        RouteProjection proj = rg.projectAhead(camLat, camLng, userAlongM + minOffsetM, userAlongM + maxAheadM);
        if (proj == null) return false;

        double baseCross = exactFixed ? 13.5 : 18.0;
        double bendDeg = rg.maxCornerBendDeg(proj.segIdx);
        double maxCross = baseCross + (bendDeg > 25.0 ? (exactFixed ? 2.0 : 2.5) : 0.0);
        if (proj.crossTrackM > maxCross) return false;

        if (isCornerVertexOvershoot(rg, proj, camLat, camLng)) return false;

        double[] projPt = rg.pointOnSeg(proj.segIdx, proj.projT);
        double segBrg = rg.localBearing(proj.segIdx, proj.projT);
        if (isTrapConflictingWithRouteDirection(
                camLat, camLng, projPt[0], projPt[1], segBrg, proj.crossTrackM, exactFixed, camStreet)) {
            return false;
        }

        if (outAlongAhead != null && outAlongAhead.length > 0) {
            outAlongAhead[0] = Math.max(0.0, proj.alongM - userAlongM);
        }
        return true;
    }

    private static List<NavRoadMarker> selectRelevantNavMarkers(List<MobileCamera> source,
                                                                double lat, double lng, float heading,
                                                                int minConfs, boolean filterRedLight,
                                                                boolean allowPolice, RouteMatch activeRoute,
                                                                double maxRouteLookaheadM, int cap) {
        String alertId = activeNavAlertCamId;
        List<MobileCamera> filtered = new ArrayList<>(source.size());
        for (int i = 0; i < source.size(); i++) {
            MobileCamera cam = source.get(i);
            boolean isAlerted = !alertId.isEmpty() && alertId.equals(cam.id);
            if (!isAlerted && !passesTypeAndConfirmFilter(cam, minConfs, filterRedLight, allowPolice)) continue;
            filtered.add(cam);
        }
        if (filtered.isEmpty()) return Collections.emptyList();

        List<NavRoadMarker> ranked = new ArrayList<>(Math.min(cap + 8, filtered.size()));
        Set<String> addedIds = new HashSet<>(Math.min(cap + 8, filtered.size()) * 2);
        double drivenHeading = computeSmoothedDrivenHeading(lat, lng, currentSpeedMs, heading,
                snapshotRecentDriveTrack(SystemClock.elapsedRealtime()));

        if (activeRoute != null) {
            List<RouteGeometry> sharedAltRoutes = collectSharedAltRoutes(activeRoute, lat, lng, drivenHeading);
            double[] alongOut = new double[1];
            for (int i = 0; i < filtered.size(); i++) {
                MobileCamera cam = filtered.get(i);
                boolean isAlerted = !alertId.isEmpty() && alertId.equals(cam.id);
                if (isAlerted) {
                    double d = Math.max(0.0, activeWarnLastDistM > 0.0 ? activeWarnLastDistM : distMeters(lat, lng, cam.lat, cam.lng));
                    ranked.add(new NavRoadMarker(cam, d, true));
                    addedIds.add(cam.id);
                    continue;
                }
                boolean exactFixed = isExactStationaryCamera(cam);
                if (projectPointOnRouteStrict(activeRoute.route, activeRoute.alongM, -8.0, maxRouteLookaheadM,
                        cam.lat, cam.lng, exactFixed, cam.street, alongOut)) {
                    double orderDist = alongOut[0];
                    if (sharedAltRoutes != null && orderDist > 350.0
                            && !isPointOnAllRoutes(sharedAltRoutes, cam.lat, cam.lng, 26.0)) {
                        continue;
                    }
                    ranked.add(new NavRoadMarker(cam, orderDist, false));
                    addedIds.add(cam.id);
                }
            }
        } else {
            // If we have Google route polylines but driver momentarily drifted / is mid-reroute,
            // do NOT spray off-route traps from a blind cone — only keep an active alerted trap if any.
            if (!candidateRoutes.isEmpty()) {
                if (!alertId.isEmpty()) {
                    for (int i = 0; i < filtered.size(); i++) {
                        MobileCamera cam = filtered.get(i);
                        if (alertId.equals(cam.id)) {
                            double d = Math.max(0.0, activeWarnLastDistM > 0.0 ? activeWarnLastDistM : distMeters(lat, lng, cam.lat, cam.lng));
                            ranked.add(new NavRoadMarker(cam, d, true));
                            break;
                        }
                    }
                }
                return ranked;
            }

            // No Google route polylines available at all: try OSM RoadTile directed graph first,
            // then a strictly narrow forward corridor (no 360° unknown-heading fallback).
            double effHdg = !Double.isNaN(drivenHeading) ? drivenHeading
                    : (!Float.isNaN(heading) ? (double) heading : Double.NaN);
            RoadTile tile = cachedRoadTile;
            boolean usedGraph = false;
            if (!Double.isNaN(effHdg) && tile != null && !tile.ways.isEmpty()
                    && distMeters(lat, lng, tile.centerLat, tile.centerLng) <= 2_400.0) {
                DriverWayLock lock = lockDriverOntoRoadWay(tile, lat, lng, effHdg,
                        snapshotRecentDriveTrack(SystemClock.elapsedRealtime()));
                if (lock != null) {
                    usedGraph = true;
                    List<RoadMatchedCandidate> graphMatches = new ArrayList<>();
                    collectTrapsAlongRoadGraph(tile, lock, Math.min(1_400.0, maxRouteLookaheadM), filtered, graphMatches);
                    for (int i = 0; i < graphMatches.size(); i++) {
                        RoadMatchedCandidate rmC = graphMatches.get(i);
                        boolean isAlerted = !alertId.isEmpty() && alertId.equals(rmC.cam.id);
                        if (addedIds.add(rmC.cam.id)) {
                            ranked.add(new NavRoadMarker(rmC.cam, rmC.roadDistM, isAlerted));
                        }
                    }
                }
            }

            for (int i = 0; i < filtered.size(); i++) {
                MobileCamera cam = filtered.get(i);
                if (addedIds.contains(cam.id)) continue;
                boolean isAlerted = !alertId.isEmpty() && alertId.equals(cam.id);
                if (isAlerted) {
                    double d = Math.max(0.0, activeWarnLastDistM > 0.0 ? activeWarnLastDistM : distMeters(lat, lng, cam.lat, cam.lng));
                    ranked.add(new NavRoadMarker(cam, d, true));
                    addedIds.add(cam.id);
                    continue;
                }
                if (usedGraph || Double.isNaN(effHdg)) continue;
                double d = distMeters(lat, lng, cam.lat, cam.lng);
                if (d < 8.0 || d > Math.min(600.0, maxRouteLookaheadM)) continue;
                double brg = bearingDeg(lat, lng, cam.lat, cam.lng);
                double off = angleDiff(brg, effHdg);
                if (off <= 14.0) {
                    double latErr = d * Math.sin(Math.toRadians(off));
                    boolean exactFixed = isExactStationaryCamera(cam);
                    double maxLat = exactFixed ? 16.0 : 20.0;
                    if (latErr <= maxLat
                            && !isTrapConflictingWithRouteDirection(
                                cam.lat, cam.lng, Double.NaN, Double.NaN, effHdg, latErr, exactFixed, cam.street)) {
                        ranked.add(new NavRoadMarker(cam, d, false));
                        addedIds.add(cam.id);
                    }
                }
            }
        }

        Collections.sort(ranked, NavMarkerPriorityComparator.INSTANCE);
        return ranked.size() <= cap ? ranked : ranked.subList(0, cap);
    }

    // ---- intelligent route-locked + kinematic trajectory warning engine ----------------

    static final class RouteGeometry {
        final double[] pts;
        final double[] cumDistM;
        final float[] segBrg;
        final int n;
        final double totalLengthM;
        final double minLat, maxLat, minLng, maxLng;

        private RouteGeometry(double[] pts, double[] cumDistM, float[] segBrg, int n,
                              double minLat, double maxLat, double minLng, double maxLng) {
            this.pts = pts;
            this.cumDistM = cumDistM;
            this.segBrg = segBrg;
            this.n = n;
            this.totalLengthM = cumDistM[n - 1];
            this.minLat = minLat;
            this.maxLat = maxLat;
            this.minLng = minLng;
            this.maxLng = maxLng;
        }

        static RouteGeometry fromPolyline(double[] raw) {
            int count = raw.length / 2;
            if (count < 2) return null;
            double[] cum = new double[count];
            float[] brgs = new float[count - 1];
            double sum = 0.0;
            double mnLat = raw[0], mxLat = raw[0], mnLng = raw[1], mxLng = raw[1];
            for (int i = 0; i < count - 1; i++) {
                double lat1 = raw[i * 2], lng1 = raw[i * 2 + 1];
                double lat2 = raw[(i + 1) * 2], lng2 = raw[(i + 1) * 2 + 1];
                if (lat2 < mnLat) mnLat = lat2;
                if (lat2 > mxLat) mxLat = lat2;
                if (lng2 < mnLng) mnLng = lng2;
                if (lng2 > mxLng) mxLng = lng2;
                double segLen = distMeters(lat1, lng1, lat2, lng2);
                sum += segLen;
                cum[i + 1] = sum;
                brgs[i] = segLen > 0.3 ? (float) bearingDeg(lat1, lng1, lat2, lng2) : (i > 0 ? brgs[i - 1] : 0f);
            }
            return new RouteGeometry(raw, cum, brgs, count, mnLat, mxLat, mnLng, mxLng);
        }

        /** Fast zero-allocation check whether (qLat, qLng) lies within maxCrossM of any segment of this route. */
        boolean isNearAnySegment(double qLat, double qLng, double maxCrossM) {
            double padLat = maxCrossM / 111_000.0 + 0.0004;
            if (qLat < minLat - padLat || qLat > maxLat + padLat) return false;
            double cosLat = Math.max(0.20, Math.cos(Math.toRadians(qLat)));
            double padLng = padLat / cosLat;
            if (qLng < minLng - padLng || qLng > maxLng + padLng) return false;
            double maxSq = maxCrossM * maxCrossM;
            double lngScale = 6_371_000.0 * Math.PI / 180.0 * cosLat;
            double latScale = 6_371_000.0 * Math.PI / 180.0;
            for (int i = 0; i < n - 1; i++) {
                double latA = pts[i * 2], lngA = pts[i * 2 + 1];
                double latB = pts[(i + 1) * 2], lngB = pts[(i + 1) * 2 + 1];
                double segMinLat = latA < latB ? latA : latB;
                double segMaxLat = latA > latB ? latA : latB;
                if (qLat < segMinLat - padLat || qLat > segMaxLat + padLat) continue;
                double segMinLng = lngA < lngB ? lngA : lngB;
                double segMaxLng = lngA > lngB ? lngA : lngB;
                if (qLng < segMinLng - padLng || qLng > segMaxLng + padLng) continue;
                double bx = (lngB - lngA) * lngScale;
                double by = (latB - latA) * latScale;
                double px = (qLng - lngA) * lngScale;
                double py = (qLat - latA) * latScale;
                double lenSq = bx * bx + by * by;
                double t = lenSq > 0.05 ? Math.max(0.0, Math.min(1.0, (px * bx + py * by) / lenSq)) : 0.0;
                double dx = px - t * bx;
                double dy = py - t * by;
                if (dx * dx + dy * dy <= maxSq) return true;
            }
            return false;
        }

        double maxNeighborBendDeg(int segIdx) {
            double maxB = 0.0;
            if (segIdx > 0 && segIdx < segBrg.length) {
                maxB = Math.max(maxB, angleDiff(segBrg[segIdx - 1], segBrg[segIdx]));
            }
            if (segIdx >= 0 && segIdx + 1 < segBrg.length) {
                maxB = Math.max(maxB, angleDiff(segBrg[segIdx], segBrg[segIdx + 1]));
            }
            return maxB;
        }

        double maxCornerBendDeg(int segIdx) {
            double maxB = maxNeighborBendDeg(segIdx);
            if (segIdx < 0 || segIdx >= segBrg.length) return maxB;
            double centerAlong = 0.5 * (cumDistM[segIdx] + cumDistM[segIdx + 1]);
            for (int j = Math.max(0, segIdx - 2); j <= Math.min(segBrg.length - 1, segIdx + 2); j++) {
                if (Math.abs(cumDistM[j] - centerAlong) <= 70.0) {
                    maxB = Math.max(maxB, angleDiff(segBrg[segIdx], segBrg[j]));
                }
            }
            return maxB;
        }

        float localBearing(int segIdx, double projT) {
            if (segBrg.length == 0) return 0f;
            int idx = Math.max(0, Math.min(segBrg.length - 1, segIdx));
            if (projT <= 0.04 && idx > 0) {
                return segBrg[idx - 1];
            }
            if (projT >= 0.96 && idx + 1 < segBrg.length) {
                return segBrg[idx + 1];
            }
            return segBrg[idx];
        }

        double[] pointOnSeg(int segIdx, double projT) {
            int idx = Math.max(0, Math.min(n - 2, segIdx));
            double t = Math.max(0.0, Math.min(1.0, projT));
            return new double[]{
                    pts[idx * 2] + t * (pts[(idx + 1) * 2] - pts[idx * 2]),
                    pts[idx * 2 + 1] + t * (pts[(idx + 1) * 2 + 1] - pts[idx * 2 + 1])
            };
        }

        double[] pointAtAlong(double targetAlongM) {
            if (n < 1) return null;
            if (targetAlongM <= 0.0) return new double[]{pts[0], pts[1]};
            if (targetAlongM >= totalLengthM) return new double[]{pts[(n - 1) * 2], pts[(n - 1) * 2 + 1]};
            for (int i = 0; i < n - 1; i++) {
                double s0 = cumDistM[i], s1 = cumDistM[i + 1];
                if (targetAlongM <= s1) {
                    double span = Math.max(0.01, s1 - s0);
                    double t = Math.max(0.0, Math.min(1.0, (targetAlongM - s0) / span));
                    return new double[]{
                            pts[i * 2] + t * (pts[(i + 1) * 2] - pts[i * 2]),
                            pts[i * 2 + 1] + t * (pts[(i + 1) * 2 + 1] - pts[i * 2 + 1])
                    };
                }
            }
            return new double[]{pts[(n - 1) * 2], pts[(n - 1) * 2 + 1]};
        }

        RouteProjection projectAhead(double qLat, double qLng, double minAlongM, double maxAlongM) {
            double cosLat = Math.cos(Math.toRadians(qLat));
            double bestCross = Double.MAX_VALUE;
            double bestAlong = 0.0;
            double bestT = 0.0;
            int bestSeg = -1;

            for (int i = 0; i < n - 1; i++) {
                double sStart = cumDistM[i];
                double sEnd = cumDistM[i + 1];
                if (sEnd < minAlongM || sStart > maxAlongM) continue;

                double latA = pts[i * 2], lngA = pts[i * 2 + 1];
                double latB = pts[(i + 1) * 2], lngB = pts[(i + 1) * 2 + 1];

                double bx = Math.toRadians(lngB - lngA) * 6_371_000.0 * cosLat;
                double by = Math.toRadians(latB - latA) * 6_371_000.0;
                double px = Math.toRadians(qLng - lngA) * 6_371_000.0 * cosLat;
                double py = Math.toRadians(qLat - latA) * 6_371_000.0;

                double lenSq = bx * bx + by * by;
                double t = lenSq > 0.05 ? Math.max(0.0, Math.min(1.0, (px * bx + py * by) / lenSq)) : 0.0;
                double along = sStart + t * (sEnd - sStart);
                if (along < minAlongM || along > maxAlongM) continue;

                double dx = px - t * bx;
                double dy = py - t * by;
                double cross = Math.hypot(dx, dy);
                if (cross < bestCross) {
                    bestCross = cross;
                    bestAlong = along;
                    bestT = t;
                    bestSeg = i;
                }
            }
            return bestSeg < 0 ? null : new RouteProjection(bestCross, bestAlong, bestSeg, bestT);
        }
    }

    static final class RouteProjection {
        final double crossTrackM;
        final double alongM;
        final int segIdx;
        final double projT;

        RouteProjection(double crossTrackM, double alongM, int segIdx, double projT) {
            this.crossTrackM = crossTrackM;
            this.alongM = alongM;
            this.segIdx = segIdx;
            this.projT = projT;
        }
    }

    static final class RouteMatch {
        final RouteGeometry route;
        final double alongM;
        final double crossTrackM;

        RouteMatch(RouteGeometry route, double alongM, double crossTrackM) {
            this.route = route;
            this.alongM = alongM;
            this.crossTrackM = crossTrackM;
        }
    }

    private static final class ApproachState {
        double lastDirectDistM;
        long lastTickElapsed;
        int closingStreak;

        ApproachState(double dist, long now) {
            this.lastDirectDistM = dist;
            this.lastTickElapsed = now;
            this.closingStreak = 0;
        }
    }

    private static RouteMatch matchUserToRoutes(double lat, double lng, float heading) {
        List<RouteGeometry> routes = candidateRoutes;
        if (routes.isEmpty()) return null;

        double cosLat = Math.cos(Math.toRadians(lat));
        List<TrackFix> track = snapshotRecentDriveTrack(SystemClock.elapsedRealtime());
        double effHeading = computeSmoothedDrivenHeading(lat, lng, currentSpeedMs, heading, track);
        boolean checkHeading = !Double.isNaN(effHeading) && currentSpeedMs >= 2.0f;

        RouteGeometry bestRoute = null;
        int bestRouteIdx = -1;
        double bestScore = Double.MAX_VALUE;
        double bestCross = Double.MAX_VALUE;
        double bestAlong = 0.0;

        RouteGeometry lockedRg = (lockedRouteIdx >= 0 && lockedRouteIdx < routes.size()) ? routes.get(lockedRouteIdx) : null;
        double lockedScore = Double.MAX_VALUE;
        double lockedCross = Double.MAX_VALUE;
        double lockedAlong = 0.0;

        double maxFwdM = Math.max(450.0, currentSpeedMs * 24.0);

        for (int rIdx = 0; rIdx < routes.size(); rIdx++) {
            RouteGeometry rg = routes.get(rIdx);
            boolean isPrevLocked = (rIdx == lockedRouteIdx);
            for (int i = 0; i < rg.n - 1; i++) {
                double hdErr = 0.0;
                if (checkHeading) {
                    hdErr = angleDiff(effHeading, rg.segBrg[i]);
                    if (hdErr > 60.0) continue;
                }
                double alongStart = rg.cumDistM[i];
                double alongEnd = rg.cumDistM[i + 1];
                // When already locked on a route leg, do not let distant self-intersections/loops hijack alongM
                if (isPrevLocked && lockedRouteAlongM > 0.0 && routeLostStreak < 3) {
                    if (alongEnd < lockedRouteAlongM - 100.0 || alongStart > lockedRouteAlongM + maxFwdM) {
                        continue;
                    }
                }

                double latA = rg.pts[i * 2], lngA = rg.pts[i * 2 + 1];
                double latB = rg.pts[(i + 1) * 2], lngB = rg.pts[(i + 1) * 2 + 1];

                double bx = Math.toRadians(lngB - lngA) * 6_371_000.0 * cosLat;
                double by = Math.toRadians(latB - latA) * 6_371_000.0;
                double px = Math.toRadians(lng - lngA) * 6_371_000.0 * cosLat;
                double py = Math.toRadians(lat - latA) * 6_371_000.0;

                double lenSq = bx * bx + by * by;
                double t = lenSq > 0.05 ? Math.max(0.0, Math.min(1.0, (px * bx + py * by) / lenSq)) : 0.0;
                double cross = Math.hypot(px - t * bx, py - t * by);
                if (cross > 55.0) continue;

                double along = alongStart + t * (alongEnd - alongStart);
                double score = cross + hdErr * 0.30 + rIdx * 1.2;
                if (isPrevLocked && lockedRouteAlongM > 0.0) {
                    double jump = Math.abs(along - lockedRouteAlongM);
                    if (jump > 110.0) score += Math.min(45.0, (jump - 110.0) * 0.20);
                } else if (!isPrevLocked && track.size() >= 2) {
                    // Use recent drive breadcrumbs to distinguish parallel alternative routes cleanly
                    int samples = Math.min(3, track.size());
                    double trackSum = 0.0;
                    for (int k = track.size() - samples; k < track.size(); k++) {
                        TrackFix tf = track.get(k);
                        RouteProjection tp = rg.projectAhead(tf.lat, tf.lng,
                                Math.max(0.0, along - 260.0), along + 80.0);
                        trackSum += (tp != null) ? Math.min(50.0, tp.crossTrackM) : 50.0;
                    }
                    score += (trackSum / samples) * 0.45;
                }

                if (isPrevLocked && score < lockedScore) {
                    lockedScore = score;
                    lockedCross = cross;
                    lockedAlong = along;
                }
                if (score < bestScore) {
                    bestScore = score;
                    bestRoute = rg;
                    bestRouteIdx = rIdx;
                    bestCross = cross;
                    bestAlong = along;
                }
            }
        }

        // Responsive hysteresis: stay on lockedRouteIdx while closely aligned (<= 24m) unless a rival
        // candidate route beats it cleanly by >= 10m (or immediately if lockedCross > 30m).
        if (lockedRg != null && lockedScore < Double.MAX_VALUE && lockedCross <= 30.0) {
            boolean rivalBetter = bestRouteIdx != lockedRouteIdx
                    && ((bestScore + 10.0) < lockedScore || lockedCross > 24.0);
            if (rivalBetter) {
                if (routeSwitchCandIdx == bestRouteIdx) {
                    routeSwitchStreak++;
                } else {
                    routeSwitchCandIdx = bestRouteIdx;
                    routeSwitchStreak = 1;
                }
                int neededTicks = lockedCross > 24.0 ? 1 : 2;
                if (routeSwitchStreak < neededTicks) {
                    bestRoute = lockedRg;
                    bestRouteIdx = lockedRouteIdx;
                    bestCross = lockedCross;
                    bestAlong = lockedAlong;
                } else {
                    routeSwitchCandIdx = -1;
                    routeSwitchStreak = 0;
                }
            } else {
                bestRoute = lockedRg;
                bestRouteIdx = lockedRouteIdx;
                bestCross = lockedCross;
                bestAlong = lockedAlong;
                routeSwitchCandIdx = -1;
                routeSwitchStreak = 0;
            }
        }

        // Pass 2a: expanded local window on locked route (no 60-deg heading cutoff) for sharp switchbacks/ramps
        if (bestRoute == null && lockedRg != null) {
            double winMin = lockedRouteAlongM > 0.0 ? (lockedRouteAlongM - 110.0) : -1.0;
            double winMax = lockedRouteAlongM > 0.0 ? (lockedRouteAlongM + Math.max(600.0, maxFwdM * 1.35)) : Double.MAX_VALUE;
            double bestLocalPenalty = Double.MAX_VALUE;
            for (int i = 0; i < lockedRg.n - 1; i++) {
                double alongStart = lockedRg.cumDistM[i];
                double alongEnd = lockedRg.cumDistM[i + 1];
                if (alongEnd < winMin || alongStart > winMax) continue;

                double latA = lockedRg.pts[i * 2], lngA = lockedRg.pts[i * 2 + 1];
                double latB = lockedRg.pts[(i + 1) * 2], lngB = lockedRg.pts[(i + 1) * 2 + 1];
                double bx = Math.toRadians(lngB - lngA) * 6_371_000.0 * cosLat;
                double by = Math.toRadians(latB - latA) * 6_371_000.0;
                double px = Math.toRadians(lng - lngA) * 6_371_000.0 * cosLat;
                double py = Math.toRadians(lat - latA) * 6_371_000.0;
                double lenSq = bx * bx + by * by;
                double t = lenSq > 0.05 ? Math.max(0.0, Math.min(1.0, (px * bx + py * by) / lenSq)) : 0.0;
                double cross = Math.hypot(px - t * bx, py - t * by);
                if (cross > 95.0) continue;
                double along = alongStart + t * (alongEnd - alongStart);
                double penalty = cross + (lockedRouteAlongM > 0.0 ? Math.abs(along - lockedRouteAlongM) * 0.12 : 0.0);
                if (penalty < bestLocalPenalty) {
                    bestLocalPenalty = penalty;
                    bestRoute = lockedRg;
                    bestRouteIdx = lockedRouteIdx;
                    bestCross = cross;
                    bestAlong = along;
                }
            }
        }

        // Pass 2b: immediate full-route recovery across all candidate routes (still rejects opposite-direction legs)
        if (bestRoute == null) {
            double bestGlobalScore = Double.MAX_VALUE;
            for (int rIdx = 0; rIdx < routes.size(); rIdx++) {
                RouteGeometry rg = routes.get(rIdx);
                for (int i = 0; i < rg.n - 1; i++) {
                    if (checkHeading && angleDiff(effHeading, rg.segBrg[i]) > 85.0) continue;
                    double latA = rg.pts[i * 2], lngA = rg.pts[i * 2 + 1];
                    double latB = rg.pts[(i + 1) * 2], lngB = rg.pts[(i + 1) * 2 + 1];
                    double bx = Math.toRadians(lngB - lngA) * 6_371_000.0 * cosLat;
                    double by = Math.toRadians(latB - latA) * 6_371_000.0;
                    double px = Math.toRadians(lng - lngA) * 6_371_000.0 * cosLat;
                    double py = Math.toRadians(lat - latA) * 6_371_000.0;
                    double lenSq = bx * bx + by * by;
                    double t = lenSq > 0.05 ? Math.max(0.0, Math.min(1.0, (px * bx + py * by) / lenSq)) : 0.0;
                    double cross = Math.hypot(px - t * bx, py - t * by);
                    if (cross > 70.0) continue;
                    double along = rg.cumDistM[i] + t * (rg.cumDistM[i + 1] - rg.cumDistM[i]);
                    double hdPenalty = checkHeading ? angleDiff(effHeading, rg.segBrg[i]) * 0.18 : 0.0;
                    double score = cross + hdPenalty + rIdx * 1.5;
                    if (score < bestGlobalScore) {
                        bestGlobalScore = score;
                        bestRoute = rg;
                        bestRouteIdx = rIdx;
                        bestCross = cross;
                        bestAlong = along;
                    }
                }
            }
        }

        if (bestRoute == null) {
            routeLostStreak = Math.min(10, routeLostStreak + 1);
            return null;
        }
        routeLostStreak = 0;
        lockedRouteIdx = bestRouteIdx;
        lockedRouteAlongM = bestAlong;
        return new RouteMatch(bestRoute, bestAlong, bestCross);
    }

    private static void evaluateNavigationWarning(Location l, float speedMs, float headingDeg) {
        if (l == null || !ON || !NAV || !navigating) return;
        if (Steer.isPublicTransportSuppressed()) {
            if (activeWarnCam != null) resetActiveNavAlert();
            return;
        }
        long now = SystemClock.elapsedRealtime();
        double lat = l.getLatitude(), lng = l.getLongitude();
        if (speedMs >= 1.5f || lastRoadTileAttemptElapsed == 0L || (now - lastRoadTileAttemptElapsed) >= 15_000L) {
            maybeFetchRoadTileAsync(lat, lng);
        }
        int minConfs = CONFIRM_THRESHOLDS[MIN_CONFIRMS_IDX];
        RouteMatch rm = matchUserToRoutes(lat, lng, headingDeg);

        if (activeWarnCam != null) {
            if (!passesTypeAndConfirmFilter(activeWarnCam, minConfs, FILTER_REDLIGHT, POLICE)) {
                resetActiveNavAlert();
            } else {
                updateActiveWarningHud(lat, lng, speedMs, headingDeg, rm, now);
            }
        }

        List<TrackFix> track = snapshotRecentDriveTrack(now);
        double drivenHeading = computeSmoothedDrivenHeading(lat, lng, speedMs, headingDeg, track);
        if (rm == null && Double.isNaN(drivenHeading)) return;

        double reachM = Math.max(650.0, Math.min(1500.0, speedMs * 32.0));

        MobileCamera bestCam = null;
        double bestAlertDistM = Double.MAX_VALUE;
        boolean bestOnRoute = false;
        String bestReason = "ON ROUTE";

        // Identify any alternative candidate routes that currently share our trunk before an upcoming fork
        List<RouteGeometry> sharedAltRoutes = collectSharedAltRoutes(rm, lat, lng, drivenHeading);

        List<MobileCamera> snapshot = withLiveExternalSources(cached, lat, lng);
        List<MobileCamera> fallbackCandidates = new ArrayList<>();
        double[] alongOut = new double[1];
        for (int i = 0; i < snapshot.size(); i++) {
            MobileCamera cam = snapshot.get(i);
            if (!passesTypeAndConfirmFilter(cam, minConfs, FILTER_REDLIGHT, POLICE)) continue;

            double directDist = distMeters(lat, lng, cam.lat, cam.lng);
            if (directDist > reachM + 260.0) continue;

            ApproachState st = approaches.get(cam.id);
            if (st == null) {
                st = new ApproachState(directDist, now);
                approaches.put(cam.id, st);
            } else if (now - st.lastTickElapsed >= 600L) {
                double delta = st.lastDirectDistM - directDist;
                if (delta >= 0.7) st.closingStreak = Math.min(10, st.closingStreak + 1);
                else if (delta <= -3.5) st.closingStreak = 0;
                st.lastDirectDistM = directDist;
                st.lastTickElapsed = now;
            }

            boolean exactFixed = isExactStationaryCamera(cam);

            if (rm != null) {
                if (!projectPointOnRouteStrict(rm.route, rm.alongM, -6.0, reachM,
                        cam.lat, cam.lng, exactFixed, cam.street, alongOut)) {
                    continue;
                }

                double alongAhead = alongOut[0];
                // If multiple Google candidate routes still overlap at our current position, wait until committed past the fork
                if (sharedAltRoutes != null && alongAhead > 350.0
                        && !isPointOnAllRoutes(sharedAltRoutes, cam.lat, cam.lng, 26.0)) {
                    continue;
                }

                if (alongAhead < bestAlertDistM) {
                    bestCam = cam;
                    bestAlertDistM = alongAhead;
                    bestOnRoute = true;
                    bestReason = "ON ROUTE";
                }
            } else {
                fallbackCandidates.add(cam);
            }
        }

        // If Google routes exist and we just momentarily lost route lock / are rerouting, do not fire
        // blind off-route cone alerts while waiting for relock or Google's reroute response.
        boolean allowFallbackAlerts = candidateRoutes.isEmpty() || routeLostStreak > 5;
        if (rm == null && allowFallbackAlerts && !fallbackCandidates.isEmpty() && !Double.isNaN(drivenHeading)) {
            RoadTile tile = cachedRoadTile;
            boolean usedGraph = false;
            if (tile != null && !tile.ways.isEmpty()
                    && distMeters(lat, lng, tile.centerLat, tile.centerLng) <= 2_400.0) {
                DriverWayLock lock = lockDriverOntoRoadWay(tile, lat, lng, drivenHeading, track);
                if (lock != null) {
                    usedGraph = true;
                    RoadMatchedCandidate matched = findClosestTrapAlongRoadGraph(
                            tile, lock, Math.min(reachM, 900.0), fallbackCandidates);
                    if (matched != null) {
                        bestCam = matched.cam;
                        bestAlertDistM = matched.roadDistM;
                        bestOnRoute = false;
                        bestReason = formatMatchedRoadReason(lock.way);
                    }
                }
            }
            if (!usedGraph) {
                double maxCorridorM = Math.min(reachM, 550.0);
                double clampedYaw = Math.max(-4.0, Math.min(4.0, smoothedYawRateDegPerSec));
                for (int i = 0; i < fallbackCandidates.size(); i++) {
                    MobileCamera cam = fallbackCandidates.get(i);
                    double directDist = distMeters(lat, lng, cam.lat, cam.lng);
                    if (directDist > maxCorridorM || directDist < 8.0) continue;
                    boolean exactFixed = isExactStationaryCamera(cam);
                    double brgToCam = bearingDeg(lat, lng, cam.lat, cam.lng);
                    double tau = Math.min(2.0, directDist / Math.max(5.0, speedMs));
                    double expectedBrg = drivenHeading + 0.5 * clampedYaw * tau;
                    double angErr = angleDiff(brgToCam, expectedBrg);
                    if (angErr > 14.0) continue;
                    double lateralM = directDist * Math.sin(Math.toRadians(angErr));
                    if (lateralM > (exactFixed ? 16.0 : 20.0)) continue;
                    ApproachState st = approaches.get(cam.id);
                    if (directDist > 220.0 && (st == null || st.closingStreak < 1) && speedMs >= 2.5f) continue;
                    if (isTrapConflictingWithRouteDirection(
                            cam.lat, cam.lng, Double.NaN, Double.NaN, expectedBrg, lateralM, exactFixed, cam.street)) continue;

                    if (directDist < bestAlertDistM) {
                        bestCam = cam;
                        bestAlertDistM = directDist;
                        bestOnRoute = false;
                        bestReason = "ROAD AHEAD";
                    }
                }
            }
        }

        if (approaches.size() > 160) pruneApproaches(now);
        if (bestCam == null) {
            preemptCandId = "";
            preemptCandStreak = 0;
            return;
        }

        if (activeWarnCam != null) {
            if (activeWarnCam.id.equals(bestCam.id)) {
                preemptCandId = "";
                preemptCandStreak = 0;
                return;
            }
            // Only preempt an active unpassed warning if a genuinely closer trap (>= 120m closer) holds for 3 consecutive checks
            if (activeWarnPassedAtElapsed == 0L) {
                if (bestAlertDistM + 120.0 >= activeWarnLastDistM) {
                    preemptCandId = "";
                    preemptCandStreak = 0;
                    return;
                }
                if (bestCam.id.equals(preemptCandId)) {
                    preemptCandStreak++;
                } else {
                    preemptCandId = bestCam.id;
                    preemptCandStreak = 1;
                }
                if (preemptCandStreak < 3) {
                    return;
                }
            }
        }
        preemptCandId = "";
        preemptCandStreak = 0;

        // Visual HUD always displays every trap ahead on route; only audio chime & flash are cooldown-gated (4 min)
        boolean soundCooldownOk = false;
        Long prevAudio = audioAlerted.get(bestCam.id);
        if ((prevAudio == null || (now - prevAudio) >= 4 * 60 * 1000L)
                && (speedMs >= 1.2f || (bestOnRoute && bestAlertDistM <= 700.0))) {
            soundCooldownOk = true;
            if (audioAlerted.size() > 200) pruneAudioAlerted(now);
            for (int i = 0; i < snapshot.size(); i++) {
                MobileCamera c = snapshot.get(i);
                if (distMeters(bestCam.lat, bestCam.lng, c.lat, c.lng) <= 80.0) {
                    audioAlerted.put(c.id, now);
                }
            }
        }

        activeWarnCam = bestCam;
        activeWarnMinDistM = bestAlertDistM;
        activeWarnLastDistM = bestAlertDistM;
        activeWarnLastDistElapsed = now;
        activeWarnRailScaleM = bestAlertDistM > 980.0 ? 1500.0 : 1000.0;
        activeWarnApproaching = true;
        activeWarnOnRouteLock = bestOnRoute;
        activeWarnReason = bestReason;
        activeWarnPassedAtElapsed = 0L;
        activeWarnOffRouteTicks = 0;
        activeWarnJumpDistM = Double.NaN;
        activeWarnJumpStreak = 0;

        android.util.Log.i("UA", "mobile camera ahead (" + bestReason + "): "
                + label(bestCam) + ", " + Math.round(bestAlertDistM) + " m");
        if (soundCooldownOk) {
            Chime.mobileCamera();
            MobileCameraOverlay.triggerRedFlash();
        }
        MobileCameraOverlay.showOrUpdateNavAlert(bestCam, bestAlertDistM, bestOnRoute, false);
    }

    static boolean isExactStationaryCamera(MobileCamera cam) {
        return cam != null && cam.kind == KIND_FIXED_SPEED;
    }

    private static void updateActiveWarningHud(double lat, double lng, float speedMs,
                                               float headingDeg, RouteMatch rm, long now) {
        MobileCamera cam = activeWarnCam;
        if (cam == null) return;

        boolean exactFixed = isExactStationaryCamera(cam);
        if (activeWarnPassedAtElapsed > 0L) {
            if (!exactFixed || now - activeWarnPassedAtElapsed >= 2_800L) {
                resetActiveNavAlert();
            }
            return;
        }

        double directDist = distMeters(lat, lng, cam.lat, cam.lng);
        activeWarnMinDistM = Math.min(activeWarnMinDistM, directDist);

        double dtSec = activeWarnLastDistElapsed > 0L
                ? Math.max(0.05, Math.min(8.0, (now - activeWarnLastDistElapsed) / 1000.0))
                : 1.0;
        double deadReckoned = Math.max(0.0, activeWarnLastDistM - Math.max(0f, speedMs) * dtSec);

        double displayDist = directDist;
        boolean onRoute = false;
        boolean passed = false;
        boolean approaching = activeWarnApproaching;
        boolean gotRouteProj = false;

        if (rm != null) {
            RouteProjection proj = rm.route.projectAhead(cam.lat, cam.lng, rm.alongM - 175.0, rm.alongM + 1650.0);
            double offCross = exactFixed ? 18.0 : 25.0;
            boolean routeConflict = false;
            if (proj != null && proj.crossTrackM <= offCross) {
                if (isCornerVertexOvershoot(rm.route, proj, cam.lat, cam.lng)) {
                    routeConflict = true;
                } else {
                    double[] projPt = rm.route.pointOnSeg(proj.segIdx, proj.projT);
                    routeConflict = isTrapConflictingWithRouteDirection(
                            cam.lat, cam.lng, projPt[0], projPt[1],
                            rm.route.localBearing(proj.segIdx, proj.projT),
                            proj.crossTrackM, exactFixed, cam.street);
                }
            }
            if (proj == null || proj.crossTrackM > offCross || routeConflict) {
                if (directDist > 30.0) {
                    activeWarnOffRouteTicks++;
                    if (activeWarnOffRouteTicks >= 2) {
                        resetActiveNavAlert();
                        return;
                    }
                }
                displayDist = activeWarnLastDistM > 0.0 ? deadReckoned : directDist;
            } else {
                gotRouteProj = true;
                activeWarnOffRouteTicks = 0;
                onRoute = true;
                activeWarnOnRouteLock = true;
                activeWarnReason = "ON ROUTE";
                double alongAhead = proj.alongM - rm.alongM;
                if (exactFixed) {
                    if (alongAhead < -10.0) {
                        passed = true;
                    } else {
                        displayDist = Math.max(0.0, alongAhead);
                        approaching = true;
                    }
                } else {
                    if (alongAhead < -145.0) {
                        resetActiveNavAlert();
                        return;
                    }
                    approaching = alongAhead >= 0.0;
                    displayDist = approaching ? Math.max(0.0, alongAhead) : Math.max(5.0, Math.abs(alongAhead));
                }
            }
        } else {
            // Avoid snapping suddenly from winding route distance to straight-line distance during rm dropouts
            if (activeWarnOnRouteLock && activeWarnLastDistM > 0.0) {
                displayDist = Math.min(deadReckoned, directDist * 1.45 + 35.0);
            }
            if (!Float.isNaN(headingDeg)) {
                double brg = bearingDeg(lat, lng, cam.lat, cam.lng);
                double diff = angleDiff(brg, headingDeg);
                if (isGoogleReportingOffRoute() && diff > 45.0 && directDist > 40.0) {
                    resetActiveNavAlert();
                    return;
                }
                if (exactFixed) {
                    if (activeWarnMinDistM < 95.0 && (diff > 105.0 || directDist > activeWarnMinDistM + 16.0)) {
                        passed = true;
                    } else if (diff > 85.0 && directDist > 160.0) {
                        activeWarnOffRouteTicks++;
                        if (activeWarnOffRouteTicks >= 3) {
                            resetActiveNavAlert();
                            return;
                        }
                    } else {
                        activeWarnOffRouteTicks = 0;
                    }
                } else {
                    if (activeWarnMinDistM < 130.0 && diff > 118.0 && directDist > 145.0) {
                        resetActiveNavAlert();
                        return;
                    } else if (diff > 85.0 && directDist > 180.0) {
                        activeWarnOffRouteTicks++;
                        if (activeWarnOffRouteTicks >= 3) {
                            resetActiveNavAlert();
                            return;
                        }
                    } else {
                        activeWarnOffRouteTicks = 0;
                    }
                    approaching = (diff <= 90.0);
                }
            }
        }

        if (passed && exactFixed) {
            activeWarnLastDistM = 0.0;
            activeWarnLastDistElapsed = now;
            activeWarnApproaching = false;
            activeWarnPassedAtElapsed = now;
            MobileCameraOverlay.showOrUpdateNavAlert(cam, 0.0, onRoute, true);
            return;
        }

        // Strict outlier rejection so noisy GPS / polyline re-locks never cause hundreds-of-meters jumps
        if (activeWarnLastDistElapsed > 0L && dtSec < 12.0) {
            double maxAdvance = Math.max(55.0, (Math.max(4f, speedMs) + 12.0) * dtSec * 1.5);
            double maxRetreat = approaching ? 18.0 : Math.max(55.0, (Math.max(4f, speedMs) + 12.0) * dtSec * 1.5);
            double diffFromLast = displayDist - activeWarnLastDistM;
            boolean outlier = (diffFromLast < -maxAdvance) || (diffFromLast > maxRetreat);
            if (outlier) {
                if (!Double.isNaN(activeWarnJumpDistM) && Math.abs(displayDist - activeWarnJumpDistM) <= maxAdvance) {
                    activeWarnJumpStreak++;
                } else {
                    activeWarnJumpStreak = 1;
                }
                activeWarnJumpDistM = displayDist;
                if (activeWarnJumpStreak < 4) {
                    // Advance smoothly via dead-reckoning while rejecting transient multi-hundred-meter jump
                    displayDist = deadReckoned;
                } else {
                    activeWarnJumpDistM = Double.NaN;
                    activeWarnJumpStreak = 0;
                }
            } else {
                activeWarnJumpDistM = Double.NaN;
                activeWarnJumpStreak = 0;
                // Suppress upward bounce while approaching so displayed distance monotonically counts down
                if (approaching && displayDist > activeWarnLastDistM && displayDist <= activeWarnLastDistM + 35.0) {
                    displayDist = activeWarnLastDistM;
                }
            }
        }

        activeWarnLastDistM = displayDist;
        activeWarnLastDistElapsed = now;
        activeWarnApproaching = approaching;
        MobileCameraOverlay.showOrUpdateNavAlert(cam, displayDist, onRoute, false);
    }

    private static void resetActiveNavAlert() {
        activeWarnCam = null;
        activeWarnMinDistM = Double.MAX_VALUE;
        activeWarnLastDistM = 0.0;
        activeWarnLastDistElapsed = 0L;
        activeWarnRailScaleM = 1000.0;
        activeWarnApproaching = true;
        activeWarnOnRouteLock = false;
        activeWarnReason = "";
        activeWarnPassedAtElapsed = 0L;
        activeWarnOffRouteTicks = 0;
        activeWarnJumpDistM = Double.NaN;
        activeWarnJumpStreak = 0;
        preemptCandId = "";
        preemptCandStreak = 0;
        smoothedReturnCamId = "";
        lastReturnedSmoothedDistM = 0.0;
        setActiveNavAlertCamId("");
        MobileCameraOverlay.clearNavAlert();
    }

    static double getSmoothedNavAlertDistM() {
        if (debugNavActive) {
            return Math.max(0.0, debugRemainingM);
        }
        MobileCamera cam = activeWarnCam;
        if (cam == null || activeWarnPassedAtElapsed > 0L) {
            return 0.0;
        }
        double base = activeWarnLastDistM;
        double est;
        if (!activeWarnApproaching || currentSpeedMs < 1.8f || activeWarnLastDistElapsed <= 0L) {
            est = Math.max(0.0, base);
        } else {
            double dtSec = Math.max(0.0, (SystemClock.elapsedRealtime() - activeWarnLastDistElapsed) / 1000.0);
            double clampedDt = Math.min(0.95, dtSec);
            est = Math.max(0.0, base - currentSpeedMs * clampedDt);
        }
        if (cam.id.equals(smoothedReturnCamId) && activeWarnApproaching) {
            // Never sawtooth upward on the live counter while approaching the same camera
            if (est > lastReturnedSmoothedDistM && est <= lastReturnedSmoothedDistM + 35.0) {
                est = lastReturnedSmoothedDistM;
            }
        }
        smoothedReturnCamId = cam.id;
        lastReturnedSmoothedDistM = est;
        return est;
    }

    static double getActiveWarnRailScaleM() {
        if (debugNavActive) {
            return debugInitialDistM > 980.0 ? 1500.0 : 1000.0;
        }
        return activeWarnRailScaleM;
    }

    static float getCurrentNavSpeedMs() {
        if (debugNavActive) {
            return debugSpeedKmh / 3.6f;
        }
        return currentSpeedMs;
    }

    /**
     * Returns up to [maxCount] upcoming speed traps (active alerted trap first, followed by secondary
     * upcoming traps ahead along the route/road graph within 2.4 km) for the vertical distance gauge.
     */
    static List<NavRoadMarker> navUpcomingMarkers(int maxCount) {
        return collectNavMarkers(maxCount, false);
    }

    /**
     * Returns up to [maxCount] speed traps to render on the navigation map at all times:
     * active alerted trap first, followed by upcoming traps along the active route (onRoute=true),
     * plus all remaining visible traps within the current navigation viewport (onRoute=false)
     * so speed trap icons never disappear while driving, rerouting, panning, or viewing route overview.
     */
    static List<NavRoadMarker> navVisibleRoadMarkers(int maxCount) {
        return navVisibleRoadMarkers(null, maxCount);
    }

    static List<NavRoadMarker> navVisibleRoadMarkers(MapViewport vp, int maxCount) {
        if (debugNavActive) {
            return debugNavUpcomingMarkers(maxCount);
        }
        if (!ON || !NAV || !navigating || maxCount <= 0) return Collections.emptyList();

        List<NavRoadMarker> routeMarkers = collectNavMarkers(maxCount, true);
        double refLat, refLng;
        if (vp != null && isValidNonZeroLatLng(vp.lat, vp.lng)) {
            refLat = vp.lat;
            refLng = vp.lng;
        } else if (lastLocation != null) {
            refLat = lastLocation.getLatitude();
            refLng = lastLocation.getLongitude();
        } else if (!Double.isNaN(lastLiveCamLat) && !Double.isNaN(lastLiveCamLng)) {
            refLat = lastLiveCamLat;
            refLng = lastLiveCamLng;
        } else if (!Double.isNaN(fetchedLat) && !Double.isNaN(fetchedLng)) {
            refLat = fetchedLat;
            refLng = fetchedLng;
        } else {
            return routeMarkers;
        }

        double maxRadiusM = 8_000.0;
        if (vp != null && vp.zoom > 1.0f && vp.widthPx > 0 && vp.heightPx > 0) {
            double dens = vp.density > 0f ? vp.density : 2.5;
            double mPerPx = 156543.03392 * Math.cos(Math.toRadians(refLat)) / (Math.pow(2.0, vp.zoom) * dens);
            double diagM = Math.hypot(vp.widthPx, vp.heightPx) * mPerPx;
            maxRadiusM = Math.max(2_600.0, Math.min(45_000.0, diagM * 1.15));
        }

        List<MobileCamera> snap = withLiveExternalSources(cached, refLat, refLng);
        if (snap.isEmpty()) return routeMarkers;

        int minConfs = CONFIRM_THRESHOLDS[MIN_CONFIRMS_IDX];
        List<NavRoadMarker> combined = new ArrayList<>(Math.min(maxCount + 12, routeMarkers.size() + snap.size()));
        Set<String> seenIds = new HashSet<>(Math.min(maxCount + 12, routeMarkers.size() + 32) * 2);

        for (int i = 0; i < routeMarkers.size(); i++) {
            NavRoadMarker rm = routeMarkers.get(i);
            if (seenIds.add(rm.cam.id)) {
                combined.add(rm);
            }
        }

        double degLatMax = maxRadiusM / 111_000.0;
        double degLngMax = degLatMax / Math.max(0.20, Math.cos(Math.toRadians(refLat)));
        for (int i = 0; i < snap.size(); i++) {
            MobileCamera cam = snap.get(i);
            if (seenIds.contains(cam.id)) continue;
            if (!passesTypeAndConfirmFilter(cam, minConfs, FILTER_REDLIGHT, POLICE)) continue;
            if (Math.abs(cam.lat - refLat) > degLatMax || Math.abs(cam.lng - refLng) > degLngMax) continue;
            double dVp = distMeters(refLat, refLng, cam.lat, cam.lng);
            if (dVp > maxRadiusM) continue;
            seenIds.add(cam.id);
            combined.add(new NavRoadMarker(cam, dVp, false, false));
        }

        if (combined.isEmpty()) return Collections.emptyList();
        Collections.sort(combined, NavMarkerPriorityComparator.INSTANCE);
        return combined.size() <= maxCount ? combined : combined.subList(0, maxCount);
    }

    private static List<RouteGeometry> freshCandidateRoutesForPreview() {
        List<RouteGeometry> routes = candidateRoutes;
        if (routes == null || routes.isEmpty()) return Collections.emptyList();
        long age = SystemClock.elapsedRealtime() - candidateRoutesUpdatedElapsed;
        if (age > 15 * 60 * 1000L) return Collections.emptyList();
        return routes;
    }

    private static boolean isPointOnAnyCandidateRoute(double lat, double lng,
                                                      List<RouteGeometry> routes, double maxCrossM) {
        if (routes == null || routes.isEmpty()) return false;
        for (int i = 0; i < routes.size(); i++) {
            if (routes.get(i).isNearAnySegment(lat, lng, maxCrossM)) return true;
        }
        return false;
    }

    /**
     * Returns exact-position markers for Main Map, Watcher Mode & Directions Route Preview so every
     * active/nearby speed trap (and traps along candidate navigation routes) stays visible at all times.
     */
    static List<NavRoadMarker> mainMapVisibleRoadMarkers(MapViewport vp, int maxCount) {
        if (!ON || navigating || debugNavActive || maxCount <= 0
                || Steer.isPublicTransportSuppressed()) return Collections.emptyList();
        boolean routePreview = Steer.sessionOpen() || SavedOnMap.isRouteDrawn();
        MobileCamera wakeCam = activeWatcherWakeCam();
        if (!WATCHER && !MAP && !hasScannedInSession && wakeCam == null && !(routePreview && NAV)) {
            return Collections.emptyList();
        }
        double refLat, refLng;
        if (vp != null && isValidNonZeroLatLng(vp.lat, vp.lng)) {
            refLat = vp.lat;
            refLng = vp.lng;
        } else if (lastLocation != null) {
            refLat = lastLocation.getLatitude();
            refLng = lastLocation.getLongitude();
        } else if (!Double.isNaN(fetchedLat) && !Double.isNaN(fetchedLng)) {
            refLat = fetchedLat;
            refLng = fetchedLng;
        } else {
            return Collections.emptyList();
        }

        double userLat = lastLocation != null ? lastLocation.getLatitude() : refLat;
        double userLng = lastLocation != null ? lastLocation.getLongitude() : refLng;

        // Span scales automatically with current map zoom so zoomed-in and zoomed-out views both populate cleanly.
        // During Directions route preview, allow a wider cap (up to 120 km radius) so full multi-city routes populate.
        double maxRadiusM = routePreview ? 12_000.0 : 6_000.0;
        if (vp != null && vp.zoom > 1.0f && vp.widthPx > 0 && vp.heightPx > 0) {
            double dens = vp.density > 0f ? vp.density : 2.5;
            double mPerPx = 156543.03392 * Math.cos(Math.toRadians(refLat)) / (Math.pow(2.0, vp.zoom) * dens);
            double diagM = Math.hypot(vp.widthPx, vp.heightPx) * mPerPx;
            if (routePreview) {
                maxRadiusM = Math.max(4_000.0, Math.min(120_000.0, diagM * 0.95));
            } else {
                maxRadiusM = Math.max(2_200.0, Math.min(45_000.0, diagM * 0.85));
            }
        }

        List<RouteGeometry> previewRoutes = routePreview ? freshCandidateRoutesForPreview() : Collections.emptyList();
        List<MobileCamera> snap = withLiveExternalSources(cached, refLat, refLng);
        int minConfs = CONFIRM_THRESHOLDS[MIN_CONFIRMS_IDX];
        List<NavRoadMarker> ranked = new ArrayList<>(Math.min(maxCount + 8, snap.size() + 1));
        String wakeId = wakeCam != null ? wakeCam.id : "";
        boolean addedWake = false;

        if (wakeCam != null && !routePreview) {
            double wd = distMeters(userLat, userLng, wakeCam.lat, wakeCam.lng);
            ranked.add(new NavRoadMarker(wakeCam, wd, true, true));
            addedWake = true;
        }

        double degLatMax = maxRadiusM / 111_000.0;
        double degLngMax = degLatMax / Math.max(0.20, Math.cos(Math.toRadians(refLat)));
        for (int i = 0; i < snap.size(); i++) {
            MobileCamera cam = snap.get(i);
            if (addedWake && wakeId.equals(cam.id)) continue;
            if (!passesTypeAndConfirmFilter(cam, minConfs, FILTER_REDLIGHT, POLICE)) continue;
            if (Math.abs(cam.lat - refLat) > degLatMax || Math.abs(cam.lng - refLng) > degLngMax) continue;
            double dVp = distMeters(refLat, refLng, cam.lat, cam.lng);
            if (dVp > maxRadiusM) continue;
            boolean onCandRoute = !previewRoutes.isEmpty()
                    && isPointOnAnyCandidateRoute(cam.lat, cam.lng, previewRoutes, 65.0);
            ranked.add(new NavRoadMarker(cam, dVp, false, onCandRoute));
        }

        if (ranked.isEmpty()) return Collections.emptyList();
        Collections.sort(ranked, NavMarkerPriorityComparator.INSTANCE);
        return ranked.size() <= maxCount ? ranked : ranked.subList(0, maxCount);
    }

    private static List<NavRoadMarker> collectNavMarkers(int maxCount, boolean extendedAhead) {
        if (debugNavActive) {
            return debugNavUpcomingMarkers(maxCount);
        }
        if (!ON || !NAV || !navigating || maxCount <= 0
                || Steer.isPublicTransportSuppressed()) return Collections.emptyList();
        Location l = lastLocation;
        double lat, lng;
        if (l != null) {
            lat = l.getLatitude();
            lng = l.getLongitude();
        } else if (!Double.isNaN(lastLiveCamLat) && !Double.isNaN(lastLiveCamLng)) {
            lat = lastLiveCamLat;
            lng = lastLiveCamLng;
        } else if (!Double.isNaN(fetchedLat) && !Double.isNaN(fetchedLng)) {
            lat = fetchedLat;
            lng = fetchedLng;
        } else {
            return Collections.emptyList();
        }
        int minConfs = CONFIRM_THRESHOLDS[MIN_CONFIRMS_IDX];
        RouteMatch rm = matchUserToRoutes(lat, lng, currentHeading);
        List<MobileCamera> snapshot = withLiveExternalSources(cached, lat, lng);
        double lookaheadM = extendedAhead ? 8_000.0 : 3_200.0;
        List<NavRoadMarker> out = selectRelevantNavMarkers(snapshot, lat, lng, currentHeading,
                minConfs, FILTER_REDLIGHT, POLICE, rm, lookaheadM, maxCount);
        // Guarantee the active alerted trap is ALWAYS present in nav markers even if cached list just refreshed
        MobileCamera active = activeWarnCam;
        if (active != null && activeWarnPassedAtElapsed == 0L) {
            boolean found = false;
            for (int i = 0; i < out.size(); i++) {
                if (active.id.equals(out.get(i).cam.id)) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                List<NavRoadMarker> withPrimary = new ArrayList<>(out.size() + 1);
                double d = activeWarnLastDistM > 0.0 ? activeWarnLastDistM : distMeters(lat, lng, active.lat, active.lng);
                withPrimary.add(new NavRoadMarker(active, d, true));
                withPrimary.addAll(out);
                return withPrimary.size() <= maxCount ? withPrimary : withPrimary.subList(0, maxCount);
            }
        }
        return out;
    }

    // ---- live navigation debug simulator & projection diagnostics ------------------------

    public static void requestStartDebugNav() {
        ON = true;
        NAV = true;
        pendingStartDebugNav = true;
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    static boolean consumePendingStartDebugNav() {
        if (!pendingStartDebugNav) return false;
        pendingStartDebugNav = false;
        return true;
    }

    static boolean isNavOrDebugActive() {
        return navigating || debugNavActive;
    }

    static boolean isDebugNavActive() {
        return debugNavActive;
    }

    static boolean isDebugNavPaused() {
        return debugNavPaused;
    }

    static void startDebugNav(ViewGroup decor) {
        if (navigating) return;
        MapViewport vp = readMapViewport(decor);
        double anchorLat = vp != null ? vp.lat : (lastLocation != null ? lastLocation.getLatitude() : 52.52000);
        double anchorLng = vp != null ? vp.lng : (lastLocation != null ? lastLocation.getLongitude() : 13.40500);
        debugStartLat = anchorLat;
        debugStartLng = anchorLng;
        debugHeadingDeg = vp != null ? vp.bearing : 28f;
        debugSpeedKmh = 72f;
        debugNavPaused = false;
        debugNavStartedElapsed = SystemClock.elapsedRealtime();
        debugNavActive = true;
        rebuildDebugNavScenario(false);
        invalidateAndRefreshMapPins();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    static void stopDebugNav() {
        if (!debugNavActive && !pendingStartDebugNav) return;
        pendingStartDebugNav = false;
        debugNavActive = false;
        debugNavPaused = false;
        debugNavStartedElapsed = 0L;
        debugPassedShown = false;
        debugPrimaryCam = null;
        debugSecondaryCam = null;
        activeNavAlertCamId = "";
        invalidateAndRefreshMapPins();
        MobileCameraOverlay.onExitedDebugNavigation();
    }

    static void restartDebugNav() {
        if (!debugNavActive) return;
        debugNavPaused = false;
        debugPassedShown = false;
        debugRemainingM = debugInitialDistM;
        debugLastStepMs = SystemClock.elapsedRealtime();
        stepDebugNavPosition();
        if (debugPrimaryCam != null) {
            Chime.mobileCamera(true);
            MobileCameraOverlay.triggerRedFlash();
            MobileCameraOverlay.showOrUpdateNavAlert(debugPrimaryCam, debugRemainingM, true, false);
        }
        invalidateAndRefreshMapPins();
    }

    static void toggleDebugNavPause() {
        if (!debugNavActive) return;
        debugNavPaused = !debugNavPaused;
        debugLastStepMs = SystemClock.elapsedRealtime();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    static void adjustDebugNavSpeed(float deltaKmh) {
        debugSpeedKmh = Math.max(30f, Math.min(180f, debugSpeedKmh + deltaKmh));
    }

    static void cycleDebugNavScenario() {
        if (!debugNavActive) return;
        debugNavScenarioIdx = (debugNavScenarioIdx + 1) & 3;
        rebuildDebugNavScenario(true);
        invalidateAndRefreshMapPins();
    }

    private static void rebuildDebugNavScenario(boolean keepUserOrigin) {
        long nowWall = System.currentTimeMillis();
        double originLat = !Double.isNaN(debugStartLat) ? debugStartLat : 52.52000;
        double originLng = !Double.isNaN(debugStartLng) ? debugStartLng : 13.40500;
        if (!keepUserOrigin) {
            debugStartLat = originLat;
            debugStartLng = originLng;
        }

        MobileCamera realNearest = null;
        if (debugNavScenarioIdx == 0 && !cached.isEmpty()) {
            double bestD = 3_500.0;
            for (int i = 0; i < cached.size(); i++) {
                MobileCamera c = cached.get(i);
                double d = distMeters(originLat, originLng, c.lat, c.lng);
                if (d >= 180.0 && d <= bestD) {
                    bestD = d;
                    realNearest = c;
                }
            }
        }

        if (realNearest != null) {
            double d = distMeters(originLat, originLng, realNearest.lat, realNearest.lng);
            debugHeadingDeg = (float) bearingDeg(originLat, originLng, realNearest.lat, realNearest.lng);
            debugInitialDistM = Math.min(820.0, Math.max(420.0, d));
            double[] startPt = offsetGeo(realNearest.lat, realNearest.lng, (debugHeadingDeg + 180.0) % 360.0, debugInitialDistM);
            debugStartLat = startPt[0];
            debugStartLng = startPt[1];
            debugPrimaryCam = realNearest;
        } else {
            debugInitialDistM = 740.0;
            int kind;
            String vmax;
            int kmh;
            int confs;
            String street;
            if (debugNavScenarioIdx == 2) {
                kind = KIND_TRAILER;
                vmax = "70 km/h";
                kmh = 70;
                confs = 9;
                street = "Test Ring Road (Trailer)";
            } else if (debugNavScenarioIdx == 3) {
                kind = KIND_FIXED_SPEED;
                vmax = "100 km/h";
                kmh = 100;
                confs = 12;
                street = "Test Autobahn A100";
            } else {
                kind = KIND_MOBILE_SPEED;
                vmax = "50 km/h";
                kmh = 50;
                confs = 4;
                street = "Test Main St (Mobile)";
            }
            double[] pPos = offsetGeo(debugStartLat, debugStartLng, debugHeadingDeg, debugInitialDistM);
            debugPrimaryCam = new MobileCamera(
                    "debug:primary:" + debugNavScenarioIdx,
                    pPos[0], pPos[1], kind, vmax, kmh, street, confs,
                    nowWall - 7 * 60_000L, nowWall - 2 * 60_000L, "Simulation", ORIGIN_BLITZER, nowWall);
        }

        double[] secPos = offsetGeo(debugStartLat, debugStartLng, debugHeadingDeg, debugInitialDistM + 480.0);
        debugSecondaryCam = new MobileCamera(
                "debug:secondary",
                secPos[0], secPos[1], KIND_TRAILER, "70 km/h", 70, "Next trap ahead", 6,
                nowWall - 15 * 60_000L, nowWall - 5 * 60_000L, "Simulation", ORIGIN_BLITZER, nowWall);

        debugRemainingM = debugInitialDistM;
        debugPassedShown = false;
        debugLastStepMs = SystemClock.elapsedRealtime();
        stepDebugNavPosition();

        Chime.mobileCamera(true);
        MobileCameraOverlay.triggerRedFlash();
        MobileCameraOverlay.showOrUpdateNavAlert(debugPrimaryCam, debugRemainingM, true, false);
    }

    static void stepDebugNavSimulation() {
        if (!debugNavActive) return;
        long now = SystemClock.elapsedRealtime();
        if (debugLastStepMs == 0L) debugLastStepMs = now;
        long dtMs = Math.max(0L, Math.min(200L, now - debugLastStepMs));
        debugLastStepMs = now;

        if (!debugNavPaused) {
            double speedMs = debugSpeedKmh / 3.6;
            debugRemainingM -= speedMs * (dtMs / 1000.0);
            boolean exactFixed = isExactStationaryCamera(debugPrimaryCam);
            double loopThreshold = exactFixed ? -65.0 : -110.0;
            if (debugRemainingM <= loopThreshold) {
                // Auto-loop approach smoothly for continuous visual inspection
                debugRemainingM = debugInitialDistM;
                debugPassedShown = false;
                Chime.mobileCamera(true);
                MobileCameraOverlay.triggerRedFlash();
                MobileCameraOverlay.showOrUpdateNavAlert(debugPrimaryCam, debugRemainingM, true, false);
            } else if (debugRemainingM <= 0.0) {
                if (exactFixed) {
                    if (!debugPassedShown) {
                        debugPassedShown = true;
                        MobileCameraOverlay.showOrUpdateNavAlert(debugPrimaryCam, 0.0, true, true);
                    }
                } else {
                    MobileCameraOverlay.showOrUpdateNavAlert(
                            debugPrimaryCam, Math.max(10.0, Math.abs(debugRemainingM)), true, false);
                }
            } else {
                MobileCameraOverlay.showOrUpdateNavAlert(debugPrimaryCam, debugRemainingM, true, false);
            }
        }
        stepDebugNavPosition();
    }

    private static void stepDebugNavPosition() {
        MobileCamera cam = debugPrimaryCam;
        if (cam == null) return;
        double traveledM = debugInitialDistM - debugRemainingM;
        double[] pos = offsetGeo(debugStartLat, debugStartLng, debugHeadingDeg, traveledM);
        debugUserLat = pos[0];
        debugUserLng = pos[1];
    }

    private static MapViewport readDebugNavViewport(int w, int h, float density) {
        double uLat = Double.isNaN(debugUserLat) ? debugStartLat : debugUserLat;
        double uLng = Double.isNaN(debugUserLng) ? debugStartLng : debugUserLng;
        // Look slightly ahead of vehicle along heading (matching Google Maps tilted 3D nav camera)
        double[] camTarget = offsetGeo(uLat, uLng, debugHeadingDeg, 75.0);
        return new MapViewport(camTarget[0], camTarget[1], 17.0f, debugHeadingDeg, 54.0f, w, h, density, true, "debugSim");
    }

    private static List<NavRoadMarker> debugNavUpcomingMarkers(int maxCount) {
        if (!debugNavActive || debugPrimaryCam == null || maxCount <= 0) return Collections.emptyList();
        boolean exactFixed = isExactStationaryCamera(debugPrimaryCam);
        List<NavRoadMarker> out = new ArrayList<>(2);
        if (debugRemainingM > (exactFixed ? -12.0 : -95.0)) {
            out.add(new NavRoadMarker(debugPrimaryCam, Math.max(0.0, debugRemainingM), true));
        }
        if (debugSecondaryCam != null && out.size() < maxCount) {
            out.add(new NavRoadMarker(debugSecondaryCam, Math.max(40.0, debugRemainingM + 480.0), false));
        }
        return out;
    }

    static String debugNavStatusLine() {
        if (!debugNavActive) return "";
        boolean exactFixed = isExactStationaryCamera(debugPrimaryCam);
        String mode = debugPrimaryCam != null && !debugPrimaryCam.id.startsWith("debug:") ? "Live trap" : shortKindTag(debugPrimaryCam);
        String distStr;
        if (exactFixed && debugRemainingM <= 0.0) {
            distStr = "Passed";
        } else {
            long meters = Math.max(10L, Math.round(Math.abs(debugRemainingM)));
            distStr = (exactFixed ? "" : "~") + meters + " m";
        }
        return String.format(Locale.ROOT, "Preview · %s · %s · %d km/h",
                mode, distStr, Math.round(debugSpeedKmh));
    }

    private static String shortKindTag(MobileCamera c) {
        if (c == null) return "Simulated";
        switch (c.kind) {
            case KIND_TRAILER: return "Trailer";
            case KIND_FIXED_SPEED: return "Fixed cam";
            default: return "Mobile trap";
        }
    }

    private static double[] offsetGeo(double latDeg, double lngDeg, double bearingDeg, double distM) {
        double rad = Math.toRadians(bearingDeg);
        double dLat = (distM * Math.cos(rad)) / 111_132.0;
        double cosLat = Math.max(0.15, Math.cos(Math.toRadians(latDeg)));
        double dLng = (distM * Math.sin(rad)) / (111_320.0 * cosLat);
        return new double[]{latDeg + dLat, lngDeg + dLng};
    }

    static void recordProjectionDiag(String tier, String vpSrc, float pivX, float pivY) {
        diagActiveTier = tier != null ? tier : "";
        diagVpSrc = vpSrc != null ? vpSrc : "";
        diagPivotX = pivX;
        diagPivotY = pivY;
        long now = SystemClock.elapsedRealtime();
        if (DEBUG_HUD && (now - diagLastLogMs) >= 1_500L) {
            diagLastLogMs = now;
            android.util.Log.i("UA", "projDiag tier=" + diagActiveTier + " vpSrc=" + diagVpSrc
                    + " piv=" + Math.round(pivX) + "," + Math.round(pivY));
        }
    }

    static String buildDebugHudText(MapViewport vp, int mapW, int mapH) {
        StringBuilder sb = new StringBuilder(180);
        sb.append("SRC: ").append(vp != null && !vp.source.isEmpty() ? vp.source : "none");
        if (!diagActiveTier.isEmpty()) sb.append("  |  PROJ: ").append(diagActiveTier);
        if (vp != null) {
            sb.append(String.format(Locale.ROOT, "\nCAM: %.5f, %.5f  z%.2f  brg %.0f°  tilt %.0f°",
                    vp.lat, vp.lng, vp.zoom, vp.bearing, vp.tilt));
        } else {
            sb.append("\nCAM: unavailable");
        }
        sb.append(String.format(Locale.ROOT, "\nVIEW: %dx%d  piv(%.0f, %.0f)  d=%.2f",
                mapW, mapH, diagPivotX, diagPivotY, vp != null ? vp.density : 0f));
        sb.append("\nCACHE: ").append(cached.size()).append(" traps in ")
                .append(coveredRegions.size()).append(" regions  |  drawn ").append(memoizedMapCameras.size());
        List<RouteGeometry> rts = candidateRoutes;
        int lIdx = lockedRouteIdx;
        if (!rts.isEmpty()) {
            if (lIdx >= 0 && lIdx < rts.size()) {
                sb.append(String.format(Locale.ROOT, "\nROUTE: locked #%d/%d (%.1f km)  |  gOnRoute=%s",
                        lIdx, rts.size(), rts.get(lIdx).totalLengthM / 1000.0,
                        navGoogleProgressAtElapsed > 0L ? (navGoogleOnRoute ? "yes" : "NO") : "?"));
            } else {
                sb.append("\nROUTE: unlocked (").append(rts.size()).append(" cands)");
            }
        } else if (navigating) {
            sb.append("\nROUTE: none");
        }
        if (lastError != null) sb.append("  |  err ").append(lastError);
        return sb.toString();
    }

    private static final class NavRoadMarkerDistComparator implements Comparator<NavRoadMarker> {
        @Override public int compare(NavRoadMarker a, NavRoadMarker b) {
            return Double.compare(a.distM, b.distM);
        }
    }

    private static void pruneApproaches(long now) {
        Iterator<Map.Entry<String, ApproachState>> it = approaches.entrySet().iterator();
        while (it.hasNext()) {
            if (now - it.next().getValue().lastTickElapsed > 60_000L) it.remove();
        }
    }

    private static void pruneAudioAlerted(long now) {
        Iterator<Map.Entry<String, Long>> it = audioAlerted.entrySet().iterator();
        while (it.hasNext()) {
            if (now - it.next().getValue() > 4 * 60 * 1000L) it.remove();
        }
    }

    // ---- GPS, Fused, Network & Passive location listeners ------------------------------

    private static final GpsListener GPS = new GpsListener();
    private static final RoughListener ROUGH = new RoughListener();

    private static void armSignificantMotion(Context c) {
        if (sigMotionArmed || c == null) return;
        try {
            SensorManager sm = (SensorManager) c.getSystemService(Context.SENSOR_SERVICE);
            if (sm == null) return;
            Sensor sig = sm.getDefaultSensor(Sensor.TYPE_SIGNIFICANT_MOTION);
            if (sig != null && sm.requestTriggerSensor(SIG_MOTION, sig)) {
                sigMotionArmed = true;
            }
        } catch (Throwable ignored) {}
    }

    private static void disarmSignificantMotion(Context c) {
        if (!sigMotionArmed || c == null) return;
        sigMotionArmed = false;
        try {
            SensorManager sm = (SensorManager) c.getSystemService(Context.SENSOR_SERVICE);
            if (sm == null) return;
            Sensor sig = sm.getDefaultSensor(Sensor.TYPE_SIGNIFICANT_MOTION);
            if (sig != null) {
                sm.cancelTriggerSensor(SIG_MOTION, sig);
            }
        } catch (Throwable ignored) {}
    }

    private static void wakeWatcherFromSleep() {
        if (!watcherSleeping) return;
        watcherSleeping = false;
        watcherAnchorElapsed = SystemClock.elapsedRealtime();
        watcherNearTrap = true;
        lastNearTrapCheckElapsed = 0L;
        listen();
        MobileWatcherService.refreshNotificationIfRunning();
    }

    private static void updateWatcherMotionAndProximity(Location l, float speedMs, long nowElapsed) {
        if (!ON || !WATCHER || navigating || l == null) return;
        Context c = Shapes.appContext();
        double lat = l.getLatitude(), lng = l.getLongitude();
        boolean fgInteractive = isScreenInteractive(c) && (resumed > 0 || hasShownWindow());

        if (fgInteractive) {
            if (watcherSleeping) {
                wakeWatcherFromSleep();
            }
            watcherAnchorLat = lat;
            watcherAnchorLng = lng;
            watcherAnchorElapsed = nowElapsed;
            return;
        }

        if (speedMs >= 2.2f) {
            watcherAnchorLat = lat;
            watcherAnchorLng = lng;
            watcherAnchorElapsed = nowElapsed;
            if (watcherSleeping) {
                wakeWatcherFromSleep();
            }
        } else if (Double.isNaN(watcherAnchorLat)) {
            watcherAnchorLat = lat;
            watcherAnchorLng = lng;
            watcherAnchorElapsed = nowElapsed;
        } else {
            double disp = distMeters(watcherAnchorLat, watcherAnchorLng, lat, lng);
            if (watcherSleeping) {
                if (disp >= 75.0) {
                    watcherAnchorLat = lat;
                    watcherAnchorLng = lng;
                    wakeWatcherFromSleep();
                }
            } else if (disp >= 35.0) {
                watcherAnchorLat = lat;
                watcherAnchorLng = lng;
                watcherAnchorElapsed = nowElapsed;
            } else if ((nowElapsed - watcherAnchorElapsed) >= WATCHER_STATIONARY_SLEEP_MS) {
                watcherSleeping = true;
                listen();
                MobileWatcherService.refreshNotificationIfRunning();
                return;
            }
        }

        if (!watcherSleeping && (lastNearTrapCheckElapsed == 0L || (nowElapsed - lastNearTrapCheckElapsed) >= 10_000L)) {
            lastNearTrapCheckElapsed = nowElapsed;
            boolean near = speedMs >= 22.0f || cached.isEmpty();
            if (!near) {
                List<MobileCamera> snap = cached;
                for (int i = 0; i < snap.size(); i++) {
                    MobileCamera cam = snap.get(i);
                    if (distMeters(lat, lng, cam.lat, cam.lng) <= WATCHER_NEAR_TRAP_RADIUS_M) {
                        near = true;
                        break;
                    }
                }
            }
            if (near != watcherNearTrap) {
                watcherNearTrap = near;
                listen();
            }
        }
    }

    private static int computeDesiredListenMode(Context c) {
        if (!ON) return LISTEN_OFF;
        if (navigating) return LISTEN_NAV;
        boolean fgInteractive = isScreenInteractive(c) && (resumed > 0 || hasShownWindow());
        if (fgInteractive) {
            return WATCHER ? LISTEN_FG_WATCHER : LISTEN_FG_MAP;
        }
        if (!WATCHER) return LISTEN_OFF;
        if (watcherSleeping) return LISTEN_BG_WATCHER_SLEEP;
        return watcherNearTrap ? LISTEN_BG_WATCHER_ACTIVE : LISTEN_BG_WATCHER_CRUISE;
    }

    private static void listen() {
        Context c = Shapes.appContext();
        if (c == null) return;
        if (navigating || !WATCHER || (isScreenInteractive(c) && (resumed > 0 || hasShownWindow()))) {
            watcherSleeping = false;
        }
        int targetMode = computeDesiredListenMode(c);
        boolean bs = BATTERY_SAVER;
        if (targetMode == listenMode && bs == listenBatterySaver && (targetMode != LISTEN_OFF) == listening) return;

        LocationManager lm = (LocationManager) c.getSystemService(Context.LOCATION_SERVICE);
        if (lm == null) return;
        try {
            if (targetMode == LISTEN_OFF) {
                try { lm.removeUpdates(GPS); } catch (Throwable ignored) {}
                try { lm.removeUpdates(ROUGH); } catch (Throwable ignored) {}
                disarmSignificantMotion(c);
                MAIN.removeCallbacks(POLL_TICK);
                MAIN.removeCallbacks(NAV_HEARTBEAT);
                previousFix = null;
                prevHeadingForYaw = Float.NaN;
                smoothedYawRateDegPerSec = 0.0;
                listening = false;
                listenMode = LISTEN_OFF;
                return;
            }

            boolean hasFine = c.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED;
            boolean hasCoarse = hasFine || c.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED;
            if (!hasCoarse) {
                rescheduleTick(); // Still allow map-camera viewport polling without location permission!
                return;
            }

            List<String> providers = lm.getAllProviders();
            if (providers != null) {
                try { lm.removeUpdates(GPS); } catch (Throwable ignored) {}
                try { lm.removeUpdates(ROUGH); } catch (Throwable ignored) {}
                boolean hasGps = hasFine && providers.contains(LocationManager.GPS_PROVIDER);
                boolean hasFused = providers.contains(FUSED_PROVIDER_NAME);
                boolean hasPassive = providers.contains(LocationManager.PASSIVE_PROVIDER);
                boolean hasNet = providers.contains(LocationManager.NETWORK_PROVIDER);

                if (targetMode == LISTEN_BG_WATCHER_SLEEP) {
                    // Stationary deep-sleep: completely power down GNSS; wake on hardware motion sensor or coarse drift
                    armSignificantMotion(c);
                    if (hasNet) {
                        try { lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 120_000L, 150f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                    }
                    if (hasPassive) {
                        try { lm.requestLocationUpdates(LocationManager.PASSIVE_PROVIDER, 15_000L, 40f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                    }
                } else {
                    disarmSignificantMotion(c);
                    if (targetMode == LISTEN_NAV) {
                        // Active navigation: 1 Hz GPS + zero-cost Passive (no redundant Fused/Network streams)
                        if (hasGps) {
                            try { lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1_000L, 0f, GPS, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        } else if (hasFused) {
                            try { lm.requestLocationUpdates(FUSED_PROVIDER_NAME, 1_000L, 0f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        }
                        if (hasPassive) {
                            try { lm.requestLocationUpdates(LocationManager.PASSIVE_PROVIDER, 1_000L, 0f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        }
                    } else if (targetMode == LISTEN_FG_MAP) {
                        // Casual main-map browsing (Watcher OFF): piggyback on Maps' own fixes via Passive + gentle fallback
                        if (hasPassive) {
                            try { lm.requestLocationUpdates(LocationManager.PASSIVE_PROVIDER, 1_000L, 0f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        }
                        if (hasFused) {
                            try { lm.requestLocationUpdates(FUSED_PROVIDER_NAME, 10_000L, 30f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        } else if (hasNet) {
                            try { lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 20_000L, 100f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        }
                    } else if (targetMode == LISTEN_FG_WATCHER) {
                        // Foreground Watcher ON: single 2s/5m GPS + zero-cost Passive
                        if (hasGps) {
                            try { lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2_000L, 5f, GPS, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        } else if (hasFused) {
                            try { lm.requestLocationUpdates(FUSED_PROVIDER_NAME, 2_500L, 10f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        }
                        if (hasPassive) {
                            try { lm.requestLocationUpdates(LocationManager.PASSIVE_PROVIDER, 1_000L, 0f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        }
                    } else if (targetMode == LISTEN_BG_WATCHER_ACTIVE) {
                        // Background Watcher driving near a trap (<= 2.5 km or highway speed): single 2.5s/10m GPS + Passive
                        if (hasGps) {
                            try { lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2_500L, 10f, GPS, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        } else if (hasFused) {
                            try { lm.requestLocationUpdates(FUSED_PROVIDER_NAME, 3_000L, 15f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        }
                        if (hasPassive) {
                            try { lm.requestLocationUpdates(LocationManager.PASSIVE_PROVIDER, 2_000L, 0f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        }
                    } else {
                        // LISTEN_BG_WATCHER_CRUISE: open stretch > 2.5 km from any trap -> single cruise provider + Passive
                        long cruiseMs = bs ? 12_000L : 7_000L;
                        float cruiseM = bs ? 100f : 50f;
                        if (hasFused) {
                            try { lm.requestLocationUpdates(FUSED_PROVIDER_NAME, cruiseMs, cruiseM, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        } else if (hasGps) {
                            try { lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, cruiseMs, cruiseM, GPS, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        }
                        if (hasPassive) {
                            try { lm.requestLocationUpdates(LocationManager.PASSIVE_PROVIDER, 3_000L, 15f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        }
                    }
                }
                listenBatterySaver = bs;

                if (!listening) {
                    Location newest = null;
                    long newestTime = Long.MIN_VALUE;
                    for (int i = 0; i < providers.size(); i++) {
                        try {
                            Location k = lm.getLastKnownLocation(providers.get(i));
                            if (k != null) {
                                long t = k.getTime() > 0 ? k.getTime() : (k.getElapsedRealtimeNanos() / 1_000_000L);
                                if (newest == null || t > newestTime) {
                                    newest = k;
                                    newestTime = t;
                                }
                            }
                        } catch (Throwable ignored) {}
                    }
                    if (newest != null) {
                        if (LocationManager.GPS_PROVIDER.equals(newest.getProvider())) located(newest);
                        else roughly(newest);
                    }
                }
            }
            listening = true;
            listenMode = targetMode;
            if (targetMode != LISTEN_BG_WATCHER_SLEEP) {
                maybePoll(false);
            }
            rescheduleTick();
            if (targetMode == LISTEN_NAV) rescheduleNavHeartbeat();
            else MAIN.removeCallbacks(NAV_HEARTBEAT);
        } catch (Throwable t) {
            android.util.Log.w("UA", "mobile speed cameras: location", t);
        }
    }

    private static void rescheduleNavHeartbeat() {
        MAIN.removeCallbacks(NAV_HEARTBEAT);
        if (ON && NAV && navigating && isAppForeground()) {
            MAIN.postDelayed(NAV_HEARTBEAT, 1_000L);
        }
    }

    private static void tickNavHeartbeat() {
        if (!ON || !NAV || !navigating || !isAppForeground()) return;
        long nowElapsed = SystemClock.elapsedRealtime();
        Location cur = lastLocation;
        if ((nowElapsed - lastLocatedElapsed) >= 1_600L) {
            Context c = Shapes.appContext();
            if (c != null) {
                try {
                    LocationManager lm = (LocationManager) c.getSystemService(Context.LOCATION_SERVICE);
                    if (lm != null) {
                        Location freshest = null;
                        long freshestNs = cur != null ? cur.getElapsedRealtimeNanos() : 0L;
                        String[] ps = new String[]{LocationManager.GPS_PROVIDER, FUSED_PROVIDER_NAME, LocationManager.PASSIVE_PROVIDER};
                        for (int i = 0; i < ps.length; i++) {
                            try {
                                Location k = lm.getLastKnownLocation(ps[i]);
                                if (k != null && k.getElapsedRealtimeNanos() > freshestNs + 500_000_000L
                                        && (!k.hasAccuracy() || k.getAccuracy() <= 55f)) {
                                    freshest = k;
                                    freshestNs = k.getElapsedRealtimeNanos();
                                }
                            } catch (Throwable ignored) {}
                        }
                        if (freshest != null) {
                            located(freshest);
                            rescheduleNavHeartbeat();
                            return;
                        }
                    }
                } catch (Throwable ignored) {}
            }
        }
        if (cur != null) {
            if (currentSpeedMs >= 1.5f || lastRoadTileAttemptElapsed == 0L || (nowElapsed - lastRoadTileAttemptElapsed) >= 15_000L) {
                maybeFetchRoadTileAsync(cur.getLatitude(), cur.getLongitude());
            }
            if ((nowElapsed - lastCorridorCheckElapsed) >= 1_800L) {
                lastCorridorCheckElapsed = nowElapsed;
                refreshMapIfNeeded(true);
                SavedOnMap.refreshIfEmptyInNav();
            }
            prefetchAlongNavRouteOrHeading(cur);
            evaluateNavigationWarning(cur, currentSpeedMs, currentHeading);
        }
        rescheduleNavHeartbeat();
    }

    private static void prefetchCandidateRoutesForPreview() {
        if (busy || !ON || (!MAP && !NAV && !WATCHER) || navigating || debugNavActive
                || Steer.isPublicTransportSuppressed()) {
            return;
        }
        long nowElapsed = SystemClock.elapsedRealtime();
        if (retryAtElapsed > nowElapsed || (nowElapsed - lastAutoPrefetchElapsed) < 2_500L) return;
        List<RouteGeometry> routes = freshCandidateRoutesForPreview();
        if (routes.isEmpty()) return;
        RouteGeometry rg = routes.get(0);
        if (rg == null || rg.totalLengthM < 200.0) return;
        long ttl = regionalCacheTtlMs();
        double[] fracs = rg.totalLengthM > 35_000.0
                ? new double[]{0.25, 0.55, 0.85}
                : new double[]{0.50, 0.90};
        for (int i = 0; i < fracs.length; i++) {
            double[] pt = rg.pointAtAlong(rg.totalLengthM * fracs[i]);
            if (pt != null && !isPointCoveredByFreshRegion(pt[0], pt[1], ttl)) {
                lastAutoPrefetchElapsed = nowElapsed;
                spotlightFocusLat = pt[0];
                spotlightFocusLng = pt[1];
                double spanLat = Math.max(REGIONAL_HALF_LAT, Math.min(0.28, (rg.maxLat - rg.minLat) * 0.55));
                double spanLng = Math.max(REGIONAL_MAX_HALF_LNG, Math.min(0.32, (rg.maxLng - rg.minLng) * 0.55));
                lastScannedCenterLat = pt[0];
                lastScannedCenterLng = pt[1];
                lastScannedHalfLat = spanLat;
                lastScannedHalfLng = spanLng;
                mapAnchorEpoch++;
                busy = true;
                pendingForcePoll = false;
                NET.execute(new ViewportScanTask(pt[0], pt[1], spanLat, spanLng));
                return;
            }
        }
    }

    private static void prefetchAlongNavRouteOrHeading(Location cur) {
        if (busy || cur == null || !ON || !NAV) return;
        long nowElapsed = SystemClock.elapsedRealtime();
        if (retryAtElapsed > nowElapsed) return;
        long interval = currentIntervalMs();

        RouteMatch rm = matchUserToRoutes(cur.getLatitude(), cur.getLongitude(), currentHeading);
        RouteGeometry rg = rm != null ? rm.route : (!candidateRoutes.isEmpty() ? candidateRoutes.get(0) : null);
        double baseAlong = rm != null ? rm.alongM : 0.0;
        if (rg != null) {
            double[] offsets = new double[]{1_500.0, 10_000.0, 22_000.0};
            for (int i = 0; i < offsets.length; i++) {
                double targetAlong = Math.min(rg.totalLengthM, baseAlong + offsets[i]);
                double[] pt = rg.pointAtAlong(targetAlong);
                if (pt != null && !isPointCoveredByFreshRegion(pt[0], pt[1], interval)) {
                    lastLocationPollCheckElapsed = nowElapsed;
                    busy = true;
                    NET.execute(new BgFetchTask(pt[0], pt[1], currentHeading, true));
                    return;
                }
                if (targetAlong >= rg.totalLengthM - 100.0) break;
            }
        } else if (!Float.isNaN(currentHeading) && currentSpeedMs >= 3.0f) {
            double[] ahead = offsetGeo(cur.getLatitude(), cur.getLongitude(), currentHeading, 6_500.0);
            if (!isPointCoveredByFreshRegion(ahead[0], ahead[1], interval)) {
                lastLocationPollCheckElapsed = nowElapsed;
                busy = true;
                NET.execute(new BgFetchTask(ahead[0], ahead[1], currentHeading, true));
            }
        }
    }

    private static void roughly(Location l) {
        if (l == null || LocationManager.GPS_PROVIDER.equals(l.getProvider())) return;
        Location cur = lastLocation;
        long freshWindowNs = navigating ? GPS_FRESH_NAV_NS : GPS_FRESH_NS;
        if (cur != null && LocationManager.GPS_PROVIDER.equals(cur.getProvider())
                && SystemClock.elapsedRealtimeNanos() - cur.getElapsedRealtimeNanos() < freshWindowNs) {
            return;
        }
        // When navigating or cruising on Fused/Passive with accurate fixes, drive full location pipeline
        String p = l.getProvider();
        boolean accurateAux = !l.hasAccuracy() || l.getAccuracy() <= 60f;
        if (accurateAux && (navigating || listenMode == LISTEN_BG_WATCHER_CRUISE || listenMode == LISTEN_FG_MAP)
                && (FUSED_PROVIDER_NAME.equals(p) || LocationManager.PASSIVE_PROVIDER.equals(p))) {
            located(l);
            return;
        }
        boolean wasNull = (cur == null);
        lastLocation = l;
        long nowElapsed = SystemClock.elapsedRealtime();
        float spd = l.hasSpeed() ? l.getSpeed() : 0f;
        if (ON && WATCHER && !navigating && !debugNavActive) {
            updateWatcherMotionAndProximity(l, spd, nowElapsed);
        }
        if (!watcherSleeping && (wasNull || fetchedAtElapsed == 0L || (nowElapsed - lastLocationPollCheckElapsed) >= 15_000L)) {
            lastLocationPollCheckElapsed = nowElapsed;
            maybePoll(false);
        }
        if (wasNull && MAP && !cached.isEmpty()) {
            refreshMapIfNeeded(false);
        }
        if (ON && WATCHER && !watcherSleeping && !navigating && !debugNavActive && (!l.hasAccuracy() || l.getAccuracy() <= 90f)) {
            float brg = (l.hasBearing() && spd >= 1.8f) ? l.getBearing() : currentHeading;
            evaluateWatcherProximity(l, spd > 0f ? spd : currentSpeedMs, brg);
        }
    }

    private static void located(Location l) {
        if (l == null) return;
        lastLocation = l;
        lastLocatedElapsed = SystemClock.elapsedRealtime();
        float speed = l.hasSpeed() ? l.getSpeed() : 0f;
        boolean bearingGood = l.hasBearing() && speed >= 1.8f
                && (!l.hasBearingAccuracy() || l.getBearingAccuracyDegrees() <= 25f);
        float heading = bearingGood ? l.getBearing() : Float.NaN;
        if (previousFix == null) {
            previousFix = l;
        } else {
            float moved = previousFix.distanceTo(l);
            if (moved >= 7f) {
                long dt = l.getElapsedRealtimeNanos() - previousFix.getElapsedRealtimeNanos();
                if (speed < 0.5f && dt > 0) speed = moved / (dt / 1e9f);
                if (Float.isNaN(heading)) heading = previousFix.bearingTo(l);
                previousFix = l;
            }
        }
        currentSpeedMs = speed;
        if (!Float.isNaN(heading)) {
            long fixNs = l.getElapsedRealtimeNanos();
            if (!Float.isNaN(prevHeadingForYaw) && prevHeadingNanos > 0L) {
                double dtSec = (fixNs - prevHeadingNanos) / 1e9;
                if (dtSec >= 0.4 && dtSec <= 6.0 && speed >= 3.5f) {
                    double signedDelta = signedAngleDiff(heading, prevHeadingForYaw);
                    double rawRate = Math.max(-14.0, Math.min(14.0, signedDelta / dtSec));
                    smoothedYawRateDegPerSec = smoothedYawRateDegPerSec * 0.6 + rawRate * 0.4;
                } else {
                    smoothedYawRateDegPerSec *= 0.5;
                }
            }
            prevHeadingForYaw = heading;
            prevHeadingNanos = fixNs;
            currentHeading = heading;
        } else {
            // Keep last valid currentHeading when stopped at lights / slow congestion
            smoothedYawRateDegPerSec *= 0.7;
        }

        long nowElapsed = lastLocatedElapsed;
        if (speed >= 2.2f) {
            lastFastDriveElapsed = nowElapsed;
        }
        recordDriveBreadcrumb(l.getLatitude(), l.getLongitude(), speed, currentHeading, nowElapsed);

        if (fetchedAtElapsed == 0L || (nowElapsed - lastLocationPollCheckElapsed) >= 12_000L) {
            lastLocationPollCheckElapsed = nowElapsed;
            maybePoll(false);
        }

        if (navigating) {
            if (NAV) {
                if (nowElapsed - lastCorridorCheckElapsed >= 3_000L) {
                    lastCorridorCheckElapsed = nowElapsed;
                    refreshMapIfNeeded(true);
                }
                evaluateNavigationWarning(l, speed, currentHeading);
            }
        } else {
            if (WATCHER && !debugNavActive) {
                updateWatcherMotionAndProximity(l, speed, nowElapsed);
                if (!watcherSleeping) {
                    evaluateWatcherProximity(l, speed, currentHeading);
                }
            }
            if ((MAP || WATCHER) && !cached.isEmpty()) {
                double refreshStepM = WATCHER ? 1_500.0 : 4_000.0;
                if (Double.isNaN(lastDrawnLat)
                        || distMeters(lastDrawnLat, lastDrawnLng, l.getLatitude(), l.getLongitude()) >= refreshStepM) {
                    lastDrawnLat = l.getLatitude();
                    lastDrawnLng = l.getLongitude();
                    refreshMapIfNeeded(false);
                }
            }
        }
    }

    private static synchronized void recordDriveBreadcrumb(double lat, double lng, float speedMs,
                                                           float headingDeg, long nowElapsed) {
        if (!isValidNonZeroLatLng(lat, lng)) return;
        if (driveTrackCount > 0) {
            int lastIdx = (driveTrackHead - 1 + DRIVE_TRACK_CAP) % DRIVE_TRACK_CAP;
            TrackFix prev = driveTrack[lastIdx];
            if (prev != null) {
                double movedM = distMeters(prev.lat, prev.lng, lat, lng);
                long dtMs = nowElapsed - prev.elapsedMs;
                if (movedM < 8.0 && (dtMs < 1_500L || speedMs < 1.8f)) {
                    return;
                }
                if (movedM > 5_000.0) {
                    driveTrackCount = 0;
                    driveTrackHead = 0;
                }
            }
        }
        driveTrack[driveTrackHead] = new TrackFix(lat, lng, speedMs, headingDeg, nowElapsed);
        driveTrackHead = (driveTrackHead + 1) % DRIVE_TRACK_CAP;
        if (driveTrackCount < DRIVE_TRACK_CAP) driveTrackCount++;
    }

    private static synchronized List<TrackFix> snapshotRecentDriveTrack(long nowElapsed) {
        if (driveTrackCount == 0) return Collections.emptyList();
        List<TrackFix> out = new ArrayList<>(driveTrackCount);
        int start = (driveTrackHead - driveTrackCount + DRIVE_TRACK_CAP) % DRIVE_TRACK_CAP;
        for (int i = 0; i < driveTrackCount; i++) {
            TrackFix tf = driveTrack[(start + i) % DRIVE_TRACK_CAP];
            if (tf != null && (nowElapsed - tf.elapsedMs) <= 45_000L) {
                out.add(tf);
            }
        }
        return out;
    }

    private static double computeSmoothedDrivenHeading(double curLat, double curLng,
                                                       float speedMs, float gpsHeadingDeg,
                                                       List<TrackFix> track) {
        double trackBrg = Double.NaN;
        if (!track.isEmpty()) {
            for (int i = track.size() - 1; i >= 0; i--) {
                TrackFix tf = track.get(i);
                double d = distMeters(tf.lat, tf.lng, curLat, curLng);
                if (d >= 22.0 && d <= 160.0) {
                    trackBrg = bearingDeg(tf.lat, tf.lng, curLat, curLng);
                    break;
                }
            }
        }
        if (!Double.isNaN(trackBrg) && !Float.isNaN(gpsHeadingDeg) && speedMs >= 2.8f) {
            double diff = signedAngleDiff(gpsHeadingDeg, trackBrg);
            if (Math.abs(diff) <= 35.0) {
                return (trackBrg + diff * 0.55 + 360.0) % 360.0;
            }
            return gpsHeadingDeg;
        }
        if (!Float.isNaN(gpsHeadingDeg) && speedMs >= 2.2f) return gpsHeadingDeg;
        if (!Double.isNaN(trackBrg)) return trackBrg;
        return Float.isNaN(gpsHeadingDeg) ? Double.NaN : (double) gpsHeadingDeg;
    }

    private static boolean isScreenInteractive(Context c) {
        if (c == null) return true;
        try {
            PowerManager pm = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
            return pm == null || pm.isInteractive();
        } catch (Throwable t) {
            return true;
        }
    }

    private static void evaluateWatcherProximity(Location l, float speedMs, float headingDeg) {
        if (!ON || !WATCHER || navigating || debugNavActive || l == null) return;
        if (Steer.isPublicTransportSuppressed()) {
            if (watcherWakeCam != null) clearWatcherWake();
            return;
        }
        Context c = Shapes.appContext();
        if (c == null) return;

        if (l.hasAccuracy() && l.getAccuracy() > 100f) return;

        long now = SystemClock.elapsedRealtime();
        double lat = l.getLatitude();
        double lng = l.getLongitude();

        // Update live distance or clear stale wake alert once passed / retreated
        MobileCamera curWake = activeWatcherWakeCam();
        if (curWake != null) {
            double curDist = distMeters(lat, lng, curWake.lat, curWake.lng);
            if (curDist > Math.max(420.0, watcherWakeLookaheadM + 260.0)
                    || (!Float.isNaN(headingDeg) && speedMs >= 2.5f && curDist > 45.0
                        && angleDiff(bearingDeg(lat, lng, curWake.lat, curWake.lng), headingDeg) > 125.0
                        && (now - watcherWakeElapsed) > 5_000L)) {
                clearWatcherWake();
            } else {
                watcherWakeDistM = curDist;
            }
        }

        // Only warn while genuinely driving (or briefly stopped <15s right before a close trap)
        boolean drivingNow = speedMs >= 2.2f;
        boolean recentlyDrove = lastFastDriveElapsed > 0L && (now - lastFastDriveElapsed) < 15_000L;
        if (!drivingNow && !recentlyDrove) return;

        // Fetch local drivable OSM road network lazily once per ~1 km when actively driving
        if (drivingNow || recentlyDrove) {
            maybeFetchRoadTileAsync(lat, lng);
        }

        if (watcherLastTriggerElapsed > 0L && (now - watcherLastTriggerElapsed) < 7_500L) {
            return;
        }

        List<TrackFix> track = snapshotRecentDriveTrack(now);
        double drivenHeading = computeSmoothedDrivenHeading(lat, lng, speedMs, headingDeg, track);
        if (Double.isNaN(drivenHeading)) return;

        List<MobileCamera> snap = withLiveExternalSources(cached, lat, lng);
        if (snap.isEmpty()) return;

        double lookaheadM = watcherLookaheadMeters(speedMs);
        int minConfs = CONFIRM_THRESHOLDS[MIN_CONFIRMS_IDX];

        // Prune expired cooldown entries
        Iterator<Map.Entry<String, Long>> wit = watcherAlerted.entrySet().iterator();
        while (wit.hasNext()) {
            Map.Entry<String, Long> e = wit.next();
            if ((now - e.getValue()) > 5 * 60 * 1000L) {
                wit.remove();
            }
        }

        // Collect eligible un-cooled cameras within rough bounding distance first
        List<MobileCamera> candidates = new ArrayList<>();
        for (int i = 0; i < snap.size(); i++) {
            MobileCamera cam = snap.get(i);
            if (!passesTypeAndConfirmFilter(cam, minConfs, FILTER_REDLIGHT, POLICE)) continue;
            double directD = distMeters(lat, lng, cam.lat, cam.lng);
            if (directD > lookaheadM + 260.0) {
                if (directD > lookaheadM + 450.0) {
                    watcherAlerted.remove(cam.id);
                }
                continue;
            }
            if (!drivingNow && directD > 250.0) continue;

            Long prevW = watcherAlerted.get(cam.id);
            if (prevW != null && (now - prevW) < 4 * 60 * 1000L) continue;
            Long prevA = audioAlerted.get(cam.id);
            if (prevA != null && (now - prevA) < 4 * 60 * 1000L) continue;

            ApproachState st = approaches.get(cam.id);
            if (st == null) {
                st = new ApproachState(directD, now);
                approaches.put(cam.id, st);
            } else if (now - st.lastTickElapsed >= 600L) {
                double delta = st.lastDirectDistM - directD;
                if (delta >= 0.6) st.closingStreak = Math.min(10, st.closingStreak + 1);
                else if (delta <= -4.0) st.closingStreak = 0;
                st.lastDirectDistM = directD;
                st.lastTickElapsed = now;
            }
            candidates.add(cam);
        }
        if (approaches.size() > 160) pruneApproaches(now);
        if (candidates.isEmpty()) return;

        MobileCamera bestCam = null;
        double bestDistM = Double.MAX_VALUE;
        String matchKind = "corridor";
        String matchReason = "ROAD AHEAD";

        RoadTile tile = cachedRoadTile;
        boolean usedGraph = false;
        if (tile != null && !tile.ways.isEmpty()
                && distMeters(lat, lng, tile.centerLat, tile.centerLng) <= 1_450.0) {
            DriverWayLock lock = lockDriverOntoRoadWay(tile, lat, lng, drivenHeading, track);
            if (lock != null) {
                usedGraph = true;
                RoadMatchedCandidate matched = findClosestTrapAlongRoadGraph(
                        tile, lock, lookaheadM, candidates);
                if (matched != null) {
                    bestCam = matched.cam;
                    bestDistM = matched.roadDistM;
                    matchKind = "road:" + (lock.way.ref.isEmpty() ? lock.way.name : lock.way.ref);
                    matchReason = formatMatchedRoadReason(lock.way);
                }
            }
        }

        // Tight geometric heading/corridor fallback only when road tile is not yet available or off-network
        if (!usedGraph) {
            double maxCorridorM = Math.min(lookaheadM, 650.0);
            double clampedYaw = Math.max(-4.0, Math.min(4.0, smoothedYawRateDegPerSec));
            for (int i = 0; i < candidates.size(); i++) {
                MobileCamera cam = candidates.get(i);
                double d = distMeters(lat, lng, cam.lat, cam.lng);
                if (d > maxCorridorM || d < 8.0) continue;
                boolean exactFixed = isExactStationaryCamera(cam);
                double brg = bearingDeg(lat, lng, cam.lat, cam.lng);
                double tau = Math.min(2.5, d / Math.max(5.0, speedMs));
                double expectedBrg = drivenHeading + 0.5 * clampedYaw * tau;
                double angErr = angleDiff(brg, expectedBrg);
                double maxAng = d <= 160.0 ? 26.0 : 16.0;
                if (angErr > maxAng) continue;
                double lateralM = d * Math.sin(Math.toRadians(angErr));
                double maxLat = exactFixed ? 18.0 : 26.0;
                if (lateralM > maxLat) continue;
                ApproachState st = approaches.get(cam.id);
                if (d > 220.0 && (st == null || st.closingStreak < 1)) continue;
                if (isTrapConflictingWithRouteDirection(
                        cam.lat, cam.lng, Double.NaN, Double.NaN, expectedBrg, lateralM, exactFixed)) {
                    continue;
                }
                if (d < bestDistM) {
                    bestDistM = d;
                    bestCam = cam;
                    matchReason = "ROAD AHEAD";
                }
            }
        }

        if (bestCam == null) return;

        for (int i = 0; i < snap.size(); i++) {
            MobileCamera cam = snap.get(i);
            if (distMeters(bestCam.lat, bestCam.lng, cam.lat, cam.lng) <= 95.0) {
                watcherAlerted.put(cam.id, now);
                audioAlerted.put(cam.id, now);
            }
        }

        watcherWakeCam = bestCam;
        watcherWakeDistM = bestDistM;
        watcherWakeLookaheadM = lookaheadM;
        watcherWakeElapsed = now;
        watcherWakeReason = matchReason;
        watcherLastTriggerElapsed = now;

        spotlightFocusLat = bestCam.lat;
        spotlightFocusLng = bestCam.lng;
        hasScannedInSession = true;
        mapAnchorEpoch++;
        invalidateMemoizedLists();
        SavedOnMap.refreshNow();

        boolean screenOn = isScreenInteractive(c);
        boolean appFg = isAppForeground();
        boolean carMode = MobileWatcherService.isCarMode(c);
        android.util.Log.i("UA", "watcher road-match (" + matchKind + " / " + matchReason + "): "
                + label(bestCam) + " at " + Math.round(bestDistM) + " m"
                + " (screenOn=" + screenOn + ", appFg=" + appFg + ", carMode=" + carMode + ")");

        Chime.mobileCamera(true);
        boolean aaPosted = false;
        if (AA_ALERTS && (carMode || !appFg)) {
            aaPosted = MobileWatcherService.postAaAlert(c, bestCam, bestDistM, matchReason);
        }
        if ((!screenOn || !appFg) && !(carMode && aaPosted)) {
            MobileWatcherService.wakeAndShowMaps(c, bestCam);
        }
        MobileCameraOverlay.onWatcherWakeTriggered();
    }

    // ---- Intelligent OSM Driven-Road Graph Matcher for Watcher Mode -------------------

    private static void maybeFetchRoadTileAsync(double lat, double lng) {
        if (BATTERY_SAVER) return;
        long nowWall = System.currentTimeMillis();
        long nowElapsed = SystemClock.elapsedRealtime();

        // Bias the RoadTile center 450m ahead along the active nav route (or driving heading)
        // so OSM road geometry covers upcoming traps along the route, not just behind the car.
        double targetLat = lat, targetLng = lng;
        if (navigating) {
            RouteMatch rm = matchUserToRoutes(lat, lng, currentHeading);
            if (rm != null) {
                double[] ahead = rm.route.pointAtAlong(Math.min(rm.route.totalLengthM, rm.alongM + 450.0));
                if (ahead != null) {
                    targetLat = ahead[0];
                    targetLng = ahead[1];
                }
            } else if (!Float.isNaN(currentHeading) && currentSpeedMs >= 2.0f) {
                double[] ahead = offsetGeo(lat, lng, currentHeading, 450.0);
                targetLat = ahead[0];
                targetLng = ahead[1];
            }
        }

        RoadTile cur = cachedRoadTile;
        if (cur != null
                && distMeters(targetLat, targetLng, cur.centerLat, cur.centerLng) <= 1_450.0
                && (nowWall - cur.fetchedWallMs) < 20 * 60 * 1000L) {
            return;
        }
        if (roadTileBusy) return;
        if (lastRoadTileAttemptElapsed > 0L && (nowElapsed - lastRoadTileAttemptElapsed) < 25_000L) {
            return;
        }
        roadTileBusy = true;
        lastRoadTileAttemptElapsed = nowElapsed;
        ROAD_NET.execute(new RoadFetchTask(targetLat, targetLng));
    }

    private static RoadTile fetchOverpassRoadTile(double lat, double lng) {
        String q = String.format(Locale.ROOT,
                "[out:json][timeout:10];way[\"highway\"~\"^(motorway|trunk|primary|secondary|tertiary|unclassified|residential|motorway_link|trunk_link|primary_link|secondary_link)$\"](around:2600,%.5f,%.5f);out body geom;",
                lat, lng);
        long nowWall = System.currentTimeMillis();
        double cosLat = Math.max(0.20, Math.cos(Math.toRadians(lat)));

        for (int s = 0; s < OVERPASS_SERVERS.length; s++) {
            try {
                String resp = postForm(OVERPASS_SERVERS[s], "data=" + URLEncoder.encode(q, "UTF-8"), 5_500, 9_500);
                JSONObject root = new JSONObject(resp);
                JSONArray els = root.optJSONArray("elements");
                if (els == null) continue;

                List<RoadWay> ways = new ArrayList<>(els.length());
                Map<Long, List<RoadVertex>> adj = new HashMap<>(els.length() * 3);

                for (int i = 0; i < els.length(); i++) {
                    JSONObject el = els.optJSONObject(i);
                    if (el == null || !"way".equals(el.optString("type"))) continue;
                    JSONArray geom = el.optJSONArray("geometry");
                    if (geom == null || geom.length() < 2) continue;

                    int n = geom.length();
                    double[] pts = new double[n * 2];
                    double minLat = 90.0, maxLat = -90.0, minLng = 180.0, maxLng = -180.0;
                    boolean valid = true;
                    for (int k = 0; k < n; k++) {
                        JSONObject pt = geom.optJSONObject(k);
                        if (pt == null) { valid = false; break; }
                        double pLat = pt.optDouble("lat", Double.NaN);
                        double pLng = pt.optDouble("lon", Double.NaN);
                        if (Double.isNaN(pLat) || Double.isNaN(pLng)) { valid = false; break; }
                        pts[k * 2] = pLat;
                        pts[k * 2 + 1] = pLng;
                        if (pLat < minLat) minLat = pLat;
                        if (pLat > maxLat) maxLat = pLat;
                        if (pLng < minLng) minLng = pLng;
                        if (pLng > maxLng) maxLng = pLng;
                    }
                    if (!valid) continue;

                    JSONObject tags = el.optJSONObject("tags");
                    String highway = tags != null ? optStr(tags, "highway") : "";
                    String name = tags != null ? optStr(tags, "name") : "";
                    String ref = tags != null ? optStr(tags, "ref") : "";
                    String onewayTag = tags != null ? optStr(tags, "oneway").toLowerCase(Locale.ROOT) : "";
                    String junctionTag = tags != null ? optStr(tags, "junction").toLowerCase(Locale.ROOT) : "";

                    int oneway = 0;
                    if ("yes".equals(onewayTag) || "1".equals(onewayTag) || "true".equals(onewayTag)) {
                        oneway = 1;
                    } else if ("-1".equals(onewayTag) || "reverse".equals(onewayTag)) {
                        oneway = -1;
                    } else if (!"no".equals(onewayTag)
                            && ("motorway".equals(highway) || "motorway_link".equals(highway)
                                || "roundabout".equals(junctionTag))) {
                        oneway = 1;
                    }

                    boolean isLink = highway.endsWith("_link");
                    int roadClass = classifyHighway(highway);
                    long wayId = el.optLong("id", i + 1L);
                    RoadWay way = new RoadWay(wayId, name, ref, oneway, isLink, roadClass, pts, n, minLat, maxLat, minLng, maxLng);
                    ways.add(way);

                    for (int k = 0; k < n; k++) {
                        long qk = quantGeoKey(pts[k * 2], pts[k * 2 + 1]);
                        List<RoadVertex> list = adj.get(qk);
                        if (list == null) {
                            list = new ArrayList<>(3);
                            adj.put(qk, list);
                        }
                        list.add(new RoadVertex(way, k));
                    }
                }
                return new RoadTile(lat, lng, cosLat, nowWall,
                        Collections.unmodifiableList(ways), adj);
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static long quantGeoKey(double lat, double lng) {
        long qLat = Math.round(lat * 100_000.0);
        long qLng = Math.round(lng * 100_000.0);
        return (qLat << 32) ^ (qLng & 0xFFFFFFFFL);
    }

    private static DriverWayLock lockDriverOntoRoadWay(RoadTile tile, double lat, double lng,
                                                       double drivenHeading, List<TrackFix> track) {
        double degLatMargin = 55.0 / 111_000.0;
        double degLngMargin = degLatMargin / tile.cosLat;

        DriverWayLock best = null;
        double bestScore = Double.MAX_VALUE;

        for (int i = 0; i < tile.ways.size(); i++) {
            RoadWay w = tile.ways.get(i);
            if (lat < w.minLat - degLatMargin || lat > w.maxLat + degLatMargin
                    || lng < w.minLng - degLngMargin || lng > w.maxLng + degLngMargin) {
                continue;
            }
            SegProj sp = closestPointOnWay(w, lat, lng, tile.cosLat);
            if (sp == null || sp.crossM > 38.0) continue;

            double aLat = w.pts[sp.segIdx * 2], aLng = w.pts[sp.segIdx * 2 + 1];
            double bLat = w.pts[(sp.segIdx + 1) * 2], bLng = w.pts[(sp.segIdx + 1) * 2 + 1];
            double segFwdBrg = bearingDeg(aLat, aLng, bLat, bLng);
            double diffFwd = angleDiff(drivenHeading, segFwdBrg);
            double diffRev = angleDiff(drivenHeading, (segFwdBrg + 180.0) % 360.0);

            int dir = 0;
            double headingErr = 180.0;
            if (w.oneway >= 0 && diffFwd <= 58.0) {
                dir = 1;
                headingErr = diffFwd;
            }
            if (w.oneway <= 0 && diffRev <= 58.0 && diffRev < headingErr) {
                dir = -1;
                headingErr = diffRev;
            }
            if (dir == 0) continue;

            // Multi-fix breadcrumb track fit further separates overlapping ramps & carriageways
            double trackPenalty = 0.0;
            int samples = Math.min(4, track.size());
            if (samples > 0) {
                double sumTrackCross = 0.0;
                for (int t = track.size() - samples; t < track.size(); t++) {
                    TrackFix tf = track.get(t);
                    SegProj tsp = closestPointOnWay(w, tf.lat, tf.lng, tile.cosLat);
                    sumTrackCross += (tsp != null) ? Math.min(60.0, tsp.crossM) : 60.0;
                }
                trackPenalty = (sumTrackCross / samples) * 0.65;
            }

            double score = sp.crossM + headingErr * 0.45 + trackPenalty;
            if (score < bestScore) {
                bestScore = score;
                best = new DriverWayLock(w, sp.segIdx, sp.t, sp.crossM, segFwdBrg, dir);
            }
        }
        return best;
    }

    private static SegProj closestPointOnWay(RoadWay w, double lat, double lng, double cosLat) {
        int bestSeg = -1;
        double bestT = 0.0;
        double bestCross = Double.MAX_VALUE;
        double mPerLat = 111_195.0;
        double mPerLng = 111_195.0 * cosLat;

        for (int s = 0; s < w.n - 1; s++) {
            double aLat = w.pts[s * 2], aLng = w.pts[s * 2 + 1];
            double bLat = w.pts[(s + 1) * 2], bLng = w.pts[(s + 1) * 2 + 1];
            double bx = (bLng - aLng) * mPerLng;
            double by = (bLat - aLat) * mPerLat;
            double px = (lng - aLng) * mPerLng;
            double py = (lat - aLat) * mPerLat;
            double lenSq = bx * bx + by * by;
            double t = lenSq > 0.04 ? Math.max(0.0, Math.min(1.0, (px * bx + py * by) / lenSq)) : 0.0;
            double cross = Math.hypot(px - t * bx, py - t * by);
            if (cross < bestCross) {
                bestCross = cross;
                bestSeg = s;
                bestT = t;
            }
        }
        return bestSeg >= 0 ? new SegProj(bestSeg, bestT, bestCross) : null;
    }

    private static RoadMatchedCandidate findClosestTrapAlongRoadGraph(
            RoadTile tile, DriverWayLock lock, double lookaheadM, List<MobileCamera> candidates) {
        List<RoadMatchedCandidate> matches = new ArrayList<>(4);
        collectTrapsAlongRoadGraph(tile, lock, lookaheadM, candidates, matches);
        return matches.isEmpty() ? null : matches.get(0);
    }

    private static int classifyHighway(String highway) {
        if (highway == null) return 0;
        if ("motorway".equals(highway) || "motorway_link".equals(highway)) return 5;
        if ("trunk".equals(highway) || "trunk_link".equals(highway)) return 4;
        if ("primary".equals(highway) || "primary_link".equals(highway)) return 3;
        if ("secondary".equals(highway) || "secondary_link".equals(highway)) return 2;
        if ("tertiary".equals(highway)) return 1;
        return 0;
    }

    private static String formatMatchedRoadReason(RoadWay w) {
        if (w == null) return "ROAD AHEAD";
        String id = !w.ref.isEmpty() ? w.ref : w.name;
        if (id == null) return "ROAD AHEAD";
        id = id.trim();
        if (id.isEmpty()) return "ROAD AHEAD";
        if (id.length() > 16) id = id.substring(0, 16).trim();
        return "ON " + id.toUpperCase(Locale.ROOT);
    }

    private static void collectTrapsAlongRoadGraph(
            RoadTile tile, DriverWayLock lock, double lookaheadM,
            List<MobileCamera> candidates, List<RoadMatchedCandidate> out) {
        double mPerLat = 111_195.0;
        double mPerLng = 111_195.0 * tile.cosLat;

        List<RoadCursor> queue = new ArrayList<>(64);
        Set<Long> visitedEdges = new HashSet<>(96);
        queue.add(new RoadCursor(lock.way, lock.segIdx, lock.dir, lock.projT, 0.0, lock.segFwdBrg, true, 0));

        Map<String, RoadMatchedCandidate> bestById = new HashMap<>();

        int qIdx = 0;
        int expansions = 0;
        while (qIdx < queue.size() && expansions < 240) {
            RoadCursor cur = queue.get(qIdx++);
            RoadWay w = cur.way;
            int s = cur.segIdx;
            if (s < 0 || s >= w.n - 1) continue;

            long edgeKey = (w.id * 1315423911L) ^ ((long) s << 3) ^ (cur.dir > 0 ? 1L : 2L);
            if (!visitedEdges.add(edgeKey)) continue;
            expansions++;

            double startLat, startLng, endLat, endLng;
            if (cur.dir > 0) {
                double aLat = w.pts[s * 2], aLng = w.pts[s * 2 + 1];
                double bLat = w.pts[(s + 1) * 2], bLng = w.pts[(s + 1) * 2 + 1];
                double t0 = cur.firstSeg ? cur.firstProjT : 0.0;
                startLat = aLat + t0 * (bLat - aLat);
                startLng = aLng + t0 * (bLng - aLng);
                endLat = bLat;
                endLng = bLng;
            } else {
                double aLat = w.pts[s * 2], aLng = w.pts[s * 2 + 1];
                double bLat = w.pts[(s + 1) * 2], bLng = w.pts[(s + 1) * 2 + 1];
                double t0 = cur.firstSeg ? cur.firstProjT : 1.0;
                startLat = aLat + t0 * (bLat - aLat);
                startLng = aLng + t0 * (bLng - aLng);
                endLat = aLat;
                endLng = aLng;
            }

            double segDx = (endLng - startLng) * mPerLng;
            double segDy = (endLat - startLat) * mPerLat;
            double segLenSq = segDx * segDx + segDy * segDy;
            double segLenM = Math.sqrt(segLenSq);
            double edgeBrg = segLenM >= 0.8 ? bearingDeg(startLat, startLng, endLat, endLng) : cur.lastBrg;

            // Check candidate cameras against this directed driven-road segment
            if (segLenM >= 0.5) {
                for (int i = 0; i < candidates.size(); i++) {
                    MobileCamera cam = candidates.get(i);
                    double cx = (cam.lng - startLng) * mPerLng;
                    double cy = (cam.lat - startLat) * mPerLat;
                    double t = Math.max(0.0, Math.min(1.0, (cx * segDx + cy * segDy) / segLenSq));
                    double crossM = Math.hypot(cx - t * segDx, cy - t * segDy);
                    double maxCross = isExactStationaryCamera(cam) ? 18.0 : 26.0;
                    if (crossM > maxCross) continue;

                    double roadDistM = cur.cumDistM + t * segLenM;
                    if (roadDistM < -5.0 || roadDistM > lookaheadM) {
                        continue;
                    }
                    RoadMatchedCandidate prev = bestById.get(cam.id);
                    double clampedDist = Math.max(0.0, roadDistM);
                    if (prev != null && clampedDist >= prev.roadDistM) {
                        continue;
                    }
                    if (!isCameraClosestToConflictingWay(tile, w, edgeBrg, crossM, cam)) {
                        bestById.put(cam.id, new RoadMatchedCandidate(cam, clampedDist));
                    }
                }
            }

            double nextCumDist = cur.cumDistM + segLenM;
            if (nextCumDist > lookaheadM) continue;

            // Step to next segment along primary driven road (strictly suppressing exit-ramp & side-street fan-out)
            long qk = quantGeoKey(endLat, endLng);
            List<RoadVertex> links = tile.adj.get(qk);
            if (links != null) {
                boolean hasStraightCont = false;
                for (int li = 0; li < links.size() && !hasStraightCont; li++) {
                    RoadVertex rv = links.get(li);
                    RoadWay nw = rv.way;
                    boolean sameWay = (nw.id == w.id);
                    boolean nameMatch = sameWay || sharesRoadIdentity(w, nw);
                    if (nw.oneway != -1 && rv.vIdx < nw.n - 1) {
                        boolean sameSegLoop = sameWay && (rv.vIdx == s);
                        if (!sameSegLoop && (cur.dir > 0 || !sameWay)) {
                            double nBrg = bearingDeg(
                                    nw.pts[rv.vIdx * 2], nw.pts[rv.vIdx * 2 + 1],
                                    nw.pts[(rv.vIdx + 1) * 2], nw.pts[(rv.vIdx + 1) * 2 + 1]);
                            double turn = angleDiff(edgeBrg, nBrg);
                            if (sameWay || (nameMatch && turn <= 50.0)
                                    || (!w.isLink && !nw.isLink && nw.roadClass >= w.roadClass && turn <= 22.0)) {
                                hasStraightCont = true;
                            }
                        }
                    }
                    if (!hasStraightCont && nw.oneway != 1 && rv.vIdx > 0) {
                        int nSeg = rv.vIdx - 1;
                        boolean sameSegLoop = sameWay && (nSeg == s);
                        if (!sameSegLoop && (cur.dir < 0 || !sameWay)) {
                            double nBrg = bearingDeg(
                                    nw.pts[rv.vIdx * 2], nw.pts[rv.vIdx * 2 + 1],
                                    nw.pts[nSeg * 2], nw.pts[nSeg * 2 + 1]);
                            double turn = angleDiff(edgeBrg, nBrg);
                            if (sameWay || (nameMatch && turn <= 50.0)
                                    || (!w.isLink && !nw.isLink && nw.roadClass >= w.roadClass && turn <= 22.0)) {
                                hasStraightCont = true;
                            }
                        }
                    }
                }

                for (int li = 0; li < links.size(); li++) {
                    RoadVertex rv = links.get(li);
                    RoadWay nw = rv.way;
                    boolean sameWay = (nw.id == w.id);
                    boolean nameMatch = sameWay || sharesRoadIdentity(w, nw);
                    if (!w.isLink && nw.isLink && hasStraightCont) continue;
                    if (!nameMatch && hasStraightCont && nw.roadClass < w.roadClass) continue;
                    if (!nameMatch && cur.branchDepth >= 1) continue;

                    double maxTurn = nameMatch ? 68.0 : (hasStraightCont ? 24.0 : 35.0);
                    int nextBranch = nameMatch ? cur.branchDepth : (cur.branchDepth + (hasStraightCont ? 1 : 0));

                    if (nw.oneway != -1 && rv.vIdx < nw.n - 1) {
                        boolean sameSegLoop = sameWay && (rv.vIdx == s);
                        if (!sameSegLoop && (cur.dir > 0 || !sameWay)) {
                            double nBrg = bearingDeg(
                                    nw.pts[rv.vIdx * 2], nw.pts[rv.vIdx * 2 + 1],
                                    nw.pts[(rv.vIdx + 1) * 2], nw.pts[(rv.vIdx + 1) * 2 + 1]);
                            if (angleDiff(edgeBrg, nBrg) <= maxTurn) {
                                queue.add(new RoadCursor(nw, rv.vIdx, 1, 0.0, nextCumDist, nBrg, false, nextBranch));
                            }
                        }
                    }
                    if (nw.oneway != 1 && rv.vIdx > 0) {
                        int nSeg = rv.vIdx - 1;
                        boolean sameSegLoop = sameWay && (nSeg == s);
                        if (!sameSegLoop && (cur.dir < 0 || !sameWay)) {
                            double nBrg = bearingDeg(
                                    nw.pts[rv.vIdx * 2], nw.pts[rv.vIdx * 2 + 1],
                                    nw.pts[nSeg * 2], nw.pts[nSeg * 2 + 1]);
                            if (angleDiff(edgeBrg, nBrg) <= maxTurn) {
                                queue.add(new RoadCursor(nw, nSeg, -1, 1.0, nextCumDist, nBrg, false, nextBranch));
                            }
                        }
                    }
                }
            } else {
                int nextSeg = cur.dir > 0 ? s + 1 : s - 1;
                if (nextSeg >= 0 && nextSeg < w.n - 1) {
                    queue.add(new RoadCursor(w, nextSeg, cur.dir, cur.dir > 0 ? 0.0 : 1.0, nextCumDist, edgeBrg, false, cur.branchDepth));
                }
            }
        }

        if (!bestById.isEmpty()) {
            out.addAll(bestById.values());
            Collections.sort(out, RoadMatchedComparator.INSTANCE);
        }
    }

    private static boolean isTrapConflictingWithRouteDirection(double camLat, double camLng,
                                                               double routeLat, double routeLng,
                                                               double expectedBrg, double routeCrossM,
                                                               boolean exactFixed) {
        return isTrapConflictingWithRouteDirection(
                camLat, camLng, routeLat, routeLng, expectedBrg, routeCrossM, exactFixed, null);
    }

    /**
     * Checks cached OSM RoadTile ways near both the route point and the camera (plus any reported
     * street/highway token on the trap) to reject traps seated tightly on an opposite one-way
     * carriageway, a different parallel street / frontage road, or a perpendicular cross street.
     */
    private static boolean isTrapConflictingWithRouteDirection(double camLat, double camLng,
                                                               double routeLat, double routeLng,
                                                               double expectedBrg, double routeCrossM,
                                                               boolean exactFixed, String camStreet) {
        RoadTile tile = cachedRoadTile;
        if (tile == null || tile.ways.isEmpty()) return false;
        if (distMeters(camLat, camLng, tile.centerLat, tile.centerLng) > 2_400.0) return false;

        double degLatMargin = 45.0 / 111_000.0;
        double degLngMargin = degLatMargin / tile.cosLat;

        // First identify the OSM road way carrying the active route itself (if routeLat/Lng provided)
        RoadWay routeWay = null;
        double bestRouteWayCross = Double.MAX_VALUE;
        if (!Double.isNaN(routeLat) && !Double.isNaN(routeLng)) {
            for (int i = 0; i < tile.ways.size(); i++) {
                RoadWay w = tile.ways.get(i);
                if (routeLat < w.minLat - degLatMargin || routeLat > w.maxLat + degLatMargin
                        || routeLng < w.minLng - degLngMargin || routeLng > w.maxLng + degLngMargin) {
                    continue;
                }
                SegProj sp = closestPointOnWay(w, routeLat, routeLng, tile.cosLat);
                if (sp == null || sp.crossM > 18.0) continue;
                double wBrg = bearingDeg(
                        w.pts[sp.segIdx * 2], w.pts[sp.segIdx * 2 + 1],
                        w.pts[(sp.segIdx + 1) * 2], w.pts[(sp.segIdx + 1) * 2 + 1]);
                boolean aligned;
                if (w.oneway != 0) {
                    double oDirBrg = w.oneway > 0 ? wBrg : (wBrg + 180.0) % 360.0;
                    aligned = angleDiff(expectedBrg, oDirBrg) <= 45.0;
                } else {
                    double minAng = Math.min(
                            angleDiff(expectedBrg, wBrg),
                            angleDiff(expectedBrg, (wBrg + 180.0) % 360.0));
                    aligned = minAng <= 42.0;
                }
                if (aligned && sp.crossM < bestRouteWayCross) {
                    bestRouteWayCross = sp.crossM;
                    routeWay = w;
                }
            }
        }

        double camToRouteWayCross = Double.MAX_VALUE;
        if (routeWay != null) {
            SegProj csp = closestPointOnWay(routeWay, camLat, camLng, tile.cosLat);
            if (csp != null) camToRouteWayCross = csp.crossM;
        }

        double bestAlignedCross = Double.MAX_VALUE;
        RoadWay bestAlignedWay = null;
        double bestDiffParallelCross = Double.MAX_VALUE;
        RoadWay bestDiffParallelWay = null;
        double bestOppCross = Double.MAX_VALUE;
        double bestCrossStreetCross = Double.MAX_VALUE;
        RoadWay bestCrossStreetWay = null;

        for (int i = 0; i < tile.ways.size(); i++) {
            RoadWay w = tile.ways.get(i);
            if (camLat < w.minLat - degLatMargin || camLat > w.maxLat + degLatMargin
                    || camLng < w.minLng - degLngMargin || camLng > w.maxLng + degLngMargin) {
                continue;
            }
            SegProj sp = closestPointOnWay(w, camLat, camLng, tile.cosLat);
            if (sp == null || sp.crossM > 36.0) continue;

            double wBrg = bearingDeg(
                    w.pts[sp.segIdx * 2], w.pts[sp.segIdx * 2 + 1],
                    w.pts[(sp.segIdx + 1) * 2], w.pts[(sp.segIdx + 1) * 2 + 1]);
            boolean aligned;
            boolean oppOneway = false;
            if (w.oneway != 0) {
                double oDirBrg = w.oneway > 0 ? wBrg : (wBrg + 180.0) % 360.0;
                double diff = angleDiff(expectedBrg, oDirBrg);
                aligned = diff <= 48.0;
                oppOneway = diff >= 120.0;
            } else {
                double minAng = Math.min(
                        angleDiff(expectedBrg, wBrg),
                        angleDiff(expectedBrg, (wBrg + 180.0) % 360.0));
                aligned = minAng <= 44.0;
            }
            if (aligned) {
                if (sp.crossM < bestAlignedCross) {
                    bestAlignedCross = sp.crossM;
                    bestAlignedWay = w;
                }
                if (routeWay != null && w.id != routeWay.id && !sharesRoadIdentity(routeWay, w)) {
                    if (sp.crossM < bestDiffParallelCross) {
                        bestDiffParallelCross = sp.crossM;
                        bestDiffParallelWay = w;
                    }
                }
            } else if (oppOneway) {
                if (sp.crossM < bestOppCross) bestOppCross = sp.crossM;
            } else {
                double minAng = Math.min(
                        angleDiff(expectedBrg, wBrg),
                        angleDiff(expectedBrg, (wBrg + 180.0) % 360.0));
                if (minAng >= 52.0 && sp.crossM < bestCrossStreetCross) {
                    bestCrossStreetCross = sp.crossM;
                    bestCrossStreetWay = w;
                }
            }
        }

        double refAlignedCross = routeWay != null ? Math.min(camToRouteWayCross, routeCrossM) : Math.min(bestAlignedCross, routeCrossM);

        // 0. Street/ref identity mismatch: if the trap's reported street matches a nearby different
        //    parallel or crossing road way and does NOT match our route road (which has a known name/ref).
        String normCamStreet = normalizeRoadToken(camStreet);
        if (!normCamStreet.isEmpty() && routeWay != null && hasRoadIdentity(routeWay)
                && !streetMatchesWay(normCamStreet, routeWay)) {
            if (bestDiffParallelWay != null && bestDiffParallelCross <= 14.0
                    && streetMatchesWay(normCamStreet, bestDiffParallelWay)) {
                return true;
            }
            if (bestCrossStreetWay != null && bestCrossStreetCross <= 14.0
                    && streetMatchesWay(normCamStreet, bestCrossStreetWay)) {
                return true;
            }
        }

        // 1. Opposite one-way carriageway (e.g. Autobahn oncoming lane across median)
        double maxOpp = exactFixed ? 13.0 : 12.0;
        double oppLead = exactFixed ? 4.0 : 5.5;
        if (bestOppCross <= maxOpp && (bestOppCross + oppLead) < Math.max(11.0, refAlignedCross)) {
            return true;
        }
        // 2. Different parallel street / frontage road / exit ramp clearly closer to the trap than our route road
        if (routeWay != null && bestDiffParallelCross <= 11.0
                && (bestDiffParallelCross + 6.5) < Math.min(camToRouteWayCross, routeCrossM)) {
            return true;
        }
        // 3. Perpendicular cross-street (no longer gated behind routeCrossM >= 13m)
        RoadWay refWay = routeWay != null ? routeWay : bestAlignedWay;
        if (bestCrossStreetCross <= 11.0) {
            boolean sameNamedRoad = refWay != null && bestCrossStreetWay != null
                    && sharesRoadIdentity(refWay, bestCrossStreetWay);
            if (!sameNamedRoad && (bestCrossStreetCross + 5.5) < refAlignedCross) {
                return true;
            }
        }
        return false;
    }

    private static boolean isCameraClosestToConflictingWay(RoadTile tile, RoadWay matchedWay,
                                                           double matchedBrg, double matchedCrossM,
                                                           MobileCamera cam) {
        double degLatMargin = 45.0 / 111_000.0;
        double degLngMargin = degLatMargin / tile.cosLat;
        double bestOtherCross = Double.MAX_VALUE;
        RoadWay bestOtherWay = null;
        double bestOtherBrg = 0.0;

        for (int i = 0; i < tile.ways.size(); i++) {
            RoadWay other = tile.ways.get(i);
            if (other.id == matchedWay.id) continue;
            if (cam.lat < other.minLat - degLatMargin || cam.lat > other.maxLat + degLatMargin
                    || cam.lng < other.minLng - degLngMargin || cam.lng > other.maxLng + degLngMargin) {
                continue;
            }
            SegProj sp = closestPointOnWay(other, cam.lat, cam.lng, tile.cosLat);
            if (sp != null && sp.crossM < bestOtherCross) {
                bestOtherCross = sp.crossM;
                bestOtherWay = other;
                bestOtherBrg = bearingDeg(
                        other.pts[sp.segIdx * 2], other.pts[sp.segIdx * 2 + 1],
                        other.pts[(sp.segIdx + 1) * 2], other.pts[(sp.segIdx + 1) * 2 + 1]);
            }
        }
        if (bestOtherWay == null) return false;
        boolean exactFixed = isExactStationaryCamera(cam);
        boolean sameIdentity = sharesRoadIdentity(matchedWay, bestOtherWay);
        if (sameIdentity && bestOtherWay.oneway == 0) return false;

        String normCamStreet = normalizeRoadToken(cam.street);
        if (!normCamStreet.isEmpty() && hasRoadIdentity(matchedWay)
                && !streetMatchesWay(normCamStreet, matchedWay)
                && bestOtherCross <= 14.0 && streetMatchesWay(normCamStreet, bestOtherWay)) {
            return true;
        }

        if (bestOtherWay.oneway != 0) {
            double oDirBrg = bestOtherWay.oneway > 0 ? bestOtherBrg : (bestOtherBrg + 180.0) % 360.0;
            if (angleDiff(matchedBrg, oDirBrg) >= 120.0) {
                double maxOpp = exactFixed ? 13.0 : 12.0;
                double oppLead = exactFixed ? 4.0 : 5.5;
                return bestOtherCross <= maxOpp && (bestOtherCross + oppLead) < Math.max(11.0, matchedCrossM);
            }
        }
        // Reject traps seated tightly on a different parallel street or slip/frontage road
        if (!sameIdentity && bestOtherCross <= 11.0 && (bestOtherCross + 6.5) < matchedCrossM) {
            return true;
        }
        double minCrossAng = Math.min(
                angleDiff(matchedBrg, bestOtherBrg),
                angleDiff(matchedBrg, (bestOtherBrg + 180.0) % 360.0));
        return minCrossAng >= 52.0
                && !sameIdentity
                && bestOtherCross <= 11.0
                && (bestOtherCross + 5.5) < matchedCrossM;
    }

    private static boolean hasRoadIdentity(RoadWay w) {
        return w != null && (!w.ref.isEmpty() || !w.name.isEmpty());
    }

    private static String normalizeRoadToken(String s) {
        if (s == null || s.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char ch = Character.toLowerCase(s.charAt(i));
            if (ch == 'ß') {
                sb.append("ss");
            } else if ((ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9')) {
                sb.append(ch);
            }
        }
        String out = sb.toString();
        if (out.endsWith("strasse")) {
            out = out.substring(0, out.length() - 7) + "str";
        }
        return out;
    }

    private static boolean streetMatchesWay(String normCamStreet, RoadWay w) {
        if (normCamStreet == null || normCamStreet.isEmpty() || w == null) return false;
        String wRef = normalizeRoadToken(w.ref);
        if (!wRef.isEmpty() && (normCamStreet.equals(wRef)
                || (wRef.length() >= 2 && normCamStreet.startsWith(wRef) && normCamStreet.length() <= wRef.length() + 4))) {
            return true;
        }
        String wName = normalizeRoadToken(w.name);
        if (!wName.isEmpty() && (normCamStreet.equals(wName)
                || (wName.length() >= 5 && (normCamStreet.contains(wName) || wName.contains(normCamStreet))))) {
            return true;
        }
        return false;
    }

    private static boolean sharesRoadIdentity(RoadWay a, RoadWay b) {
        if (!a.ref.isEmpty() && a.ref.equalsIgnoreCase(b.ref)) return true;
        return !a.name.isEmpty() && a.name.equalsIgnoreCase(b.name);
    }

    // ---- status & formatting -----------------------------------------------------------

    static String status() {
        if (!ON) return "Off";
        if (busy) return "Refreshing nearby traps...";
        if (fetchedAtElapsed == 0L) {
            if (lastError != null) {
                return "Couldn't refresh (" + lastError + ") · tap to retry";
            }
            return "Ready · tap to refresh nearby traps";
        }
        long ageMs = SystemClock.elapsedRealtime() - fetchedAtElapsed;
        int minConfs = CONFIRM_THRESHOLDS[MIN_CONFIRMS_IDX];
        double refLat = !Double.isNaN(fetchedLat) ? fetchedLat : 0.0;
        double refLng = !Double.isNaN(fetchedLng) ? fetchedLng : 0.0;
        List<MobileCamera> snap = withLiveExternalSources(cached, refLat, refLng);

        int mobileCount = 0, trailerCount = 0, fixedCount = 0, otherCount = 0;
        for (int i = 0; i < snap.size(); i++) {
            MobileCamera c = snap.get(i);
            if (!passesTypeAndConfirmFilter(c, minConfs, FILTER_REDLIGHT, POLICE)) continue;
            if (c.kind == KIND_TRAILER) trailerCount++;
            else if (c.kind == KIND_FIXED_SPEED) fixedCount++;
            else if (c.kind == KIND_MOBILE_SPEED || c.kind == KIND_MOBILE_DISTANCE) mobileCount++;
            else otherCount++;
        }
        int total = mobileCount + trailerCount + fixedCount + otherCount;
        StringBuilder breakdown = new StringBuilder();
        breakdown.append(total == 1 ? "1 active trap" : total + " active traps");
        if (total > 0) {
            breakdown.append(" (");
            boolean first = true;
            if (mobileCount > 0) { breakdown.append(mobileCount).append(" mobile"); first = false; }
            if (trailerCount > 0) { if (!first) breakdown.append(", "); breakdown.append(trailerCount).append(" trailers"); first = false; }
            if (fixedCount > 0) { if (!first) breakdown.append(", "); breakdown.append(fixedCount).append(" fixed"); first = false; }
            if (otherCount > 0) { if (!first) breakdown.append(", "); breakdown.append(otherCount).append(" other"); }
            breakdown.append(')');
        }
        breakdown.append(" · Updated ").append(WazeAlerts.ago(ageMs));
        if (lastError != null) breakdown.append(" · retry: ").append(lastError);
        else breakdown.append(" · tap to refresh");
        return breakdown.toString();
    }

    static String label(MobileCamera cam) {
        String what;
        switch (cam.kind) {
            case KIND_TRAILER: what = "Enforcement trailer"; break;
            case KIND_MOBILE_REDLIGHT: what = "Mobile red-light camera"; break;
            case KIND_MOBILE_DISTANCE: what = "Distance control camera"; break;
            case KIND_POLICE: what = "Police / radar control"; break;
            case KIND_FIXED_SPEED: what = "Fixed speed camera"; break;
            default: what = "Mobile speed camera";
        }
        StringBuilder sb = new StringBuilder(what);
        if (!cam.vmax.isEmpty()) {
            sb.append(" · ").append(cam.vmax);
        }
        if (cam.origin == ORIGIN_BLITZER) {
            if (cam.confirmations > 0) {
                sb.append(" · \u2713 ").append(cam.confirmations).append("x confirmed");
            } else if (cam.kind != KIND_FIXED_SPEED) {
                sb.append(" · 1x reported");
            }
        } else if (cam.origin == ORIGIN_WAZE) {
            sb.append(" · Waze live");
        } else if (cam.origin == ORIGIN_OSM) {
            sb.append(" · OSM");
        }
        return sb.toString();
    }

    static String formatAgeCompact(long ageMs) {
        long min = Math.max(1L, ageMs / 60_000L);
        if (min < 60L) return min + "m";
        long hrs = min / 60L;
        if (hrs < 48L) return hrs + "h";
        return (hrs / 24L) + "d";
    }

    static String subtitle(MobileCamera cam, long nowMs) {
        long refTime = Math.max(cam.createdAtMs, cam.confirmedAtMs);
        String age = formatAgeCompact(Math.max(60_000L, nowMs - refTime)) + " ago";
        StringBuilder sb = new StringBuilder();
        if (!cam.street.isEmpty()) {
            sb.append(cam.street);
        }
        if (cam.origin == ORIGIN_BLITZER) {
            if (sb.length() > 0) sb.append(" · ");
            if (cam.confirmations > 0) {
                sb.append(cam.confirmations).append(cam.confirmations == 1 ? " confirmation" : " confirmations");
            } else if (cam.kind != KIND_FIXED_SPEED) {
                sb.append("Fresh report");
            } else {
                sb.append("Stationary");
            }
        } else if (cam.origin == ORIGIN_WAZE) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append("Waze community report");
        } else if (cam.origin == ORIGIN_OSM) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append("OpenStreetMap");
        }
        if (sb.length() > 0) sb.append(" · ");
        sb.append(age);
        if (!isExactStationaryCamera(cam)) {
            sb.append(" · Approx. location");
        }
        if (!cam.infoNote.isEmpty()) {
            sb.append(" · ").append(cam.infoNote);
        }
        return sb.toString();
    }

    private static String listTitle(int kind) {
        switch (kind) {
            case KIND_TRAILER: return "Enforcement trailers";
            case KIND_MOBILE_REDLIGHT: return "Red-light cameras";
            case KIND_MOBILE_DISTANCE: return "Distance cameras";
            case KIND_POLICE: return "Police & traffic warnings";
            case KIND_FIXED_SPEED: return "Fixed & section cameras";
            default: return "Mobile speed cameras";
        }
    }

    private static String emoji(int kind) {
        return iconForSlot(kindToIconSlot(kind));
    }

    private static int parseOsmSpeedKmh(String raw) {
        if (raw == null || raw.isEmpty()) return 0;
        String s = raw.trim().toLowerCase(Locale.ROOT);
        if (s.endsWith("mph")) {
            int mph = parseInt(s.replace("mph", "").trim(), 0);
            return mph > 0 ? (int) Math.round(mph * 1.60934) : 0;
        }
        String digits = s.replaceAll("[^0-9]", "");
        int n = parseInt(digits, 0);
        return (n >= 5 && n <= 250) ? n : 0;
    }

    private static int parseNumericSpeed(String raw) {
        if (raw == null) return 0;
        String v = raw.trim();
        if (v.matches("\\d+")) {
            int n = parseInt(v, 0);
            return (n >= 5 && n <= 250) ? n : 0;
        }
        return 0;
    }

    private static String formatVmax(String raw) {
        if (raw == null) return "";
        String v = raw.trim();
        if (v.isEmpty() || "0".equals(v) || "?".equals(v) || "/".equals(v) || "-".equals(v)) return "";
        if ("v".equalsIgnoreCase(v)) return "Variable";
        if (v.matches("\\d+")) {
            int n = parseInt(v, 0);
            return n > 0 ? n + " km/h" : "";
        }
        return v;
    }

    private static int parseInt(String s, int fallback) {
        if (s == null || s.isEmpty()) return fallback;
        try { return Integer.parseInt(s.trim()); } catch (Throwable t) { return fallback; }
    }

    private static long parseDate(SimpleDateFormat fmtDateTime, SimpleDateFormat fmtDateOnly, String s, long fallback) {
        if (s == null || s.isEmpty() || s.startsWith("0000")) return fallback;
        String trimmed = s.trim();
        try {
            if (trimmed.length() <= 10) return fmtDateOnly.parse(trimmed).getTime();
            return fmtDateTime.parse(trimmed).getTime();
        } catch (Throwable t) {
            return fallback;
        }
    }

    private static void sleepQuietly(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }

    static double distMeters(double lat1, double lng1, double lat2, double lng2) {
        double r = 6_371_000.0;
        double p1 = Math.toRadians(lat1), p2 = Math.toRadians(lat2);
        double dp = p2 - p1;
        double dl = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dp * 0.5) * Math.sin(dp * 0.5)
                + Math.cos(p1) * Math.cos(p2) * Math.sin(dl * 0.5) * Math.sin(dl * 0.5);
        return 2.0 * r * Math.atan2(Math.sqrt(a), Math.sqrt(Math.max(0.0, 1.0 - a)));
    }

    static double bearingDeg(double lat1, double lng1, double lat2, double lng2) {
        double p1 = Math.toRadians(lat1), p2 = Math.toRadians(lat2);
        double dl = Math.toRadians(lng2 - lng1);
        double y = Math.sin(dl) * Math.cos(p2);
        double x = Math.cos(p1) * Math.sin(p2) - Math.sin(p1) * Math.cos(p2) * Math.cos(dl);
        return (Math.toDegrees(Math.atan2(y, x)) + 360.0) % 360.0;
    }

    static double angleDiff(double a, double b) {
        return Math.abs(((a - b) % 360.0 + 540.0) % 360.0 - 180.0);
    }

    private static double signedAngleDiff(double a, double b) {
        return ((a - b) % 360.0 + 540.0) % 360.0 - 180.0;
    }

    private static double sq(double aLat, double aLng, double bLat, double bLng) {
        double dy = aLat - bLat;
        double dx = (aLng - bLng) * Math.cos(Math.toRadians(bLat));
        return dx * dx + dy * dy;
    }

    // ---- HTTP helpers & named inner classes (D8 safe: zero anonymous classes) ----------

    private static final class HttpStatusException extends Exception {
        final int code;
        HttpStatusException(int code) { super("HTTP " + code); this.code = code; }
    }

    private static String get(String urlStr, int connTimeoutMs, int readTimeoutMs) throws Exception {
        HttpURLConnection http = (HttpURLConnection) new URL(urlStr).openConnection();
        try {
            http.setConnectTimeout(connTimeoutMs);
            http.setReadTimeout(readTimeoutMs);
            http.setRequestMethod("GET");
            http.setRequestProperty("User-Agent", USER_AGENT);
            http.setRequestProperty("Accept", "application/json");
            http.setRequestProperty("Referer", REFERER);
            int code = http.getResponseCode();
            if (code != 200) throw new HttpStatusException(code);
            try (InputStream is = http.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = is.read(buf)) > 0) out.write(buf, 0, n);
                return out.toString("UTF-8");
            }
        } finally {
            http.disconnect();
        }
    }

    private static String postForm(String urlStr, String formBody, int connTimeoutMs, int readTimeoutMs) throws Exception {
        HttpURLConnection http = (HttpURLConnection) new URL(urlStr).openConnection();
        try {
            http.setConnectTimeout(connTimeoutMs);
            http.setReadTimeout(readTimeoutMs);
            http.setRequestMethod("POST");
            http.setDoOutput(true);
            http.setRequestProperty("User-Agent", OSM_AGENT);
            http.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
            byte[] payload = formBody.getBytes(StandardCharsets.UTF_8);
            http.setFixedLengthStreamingMode(payload.length);
            try (OutputStream os = http.getOutputStream()) {
                os.write(payload);
            }
            int code = http.getResponseCode();
            if (code != 200) throw new HttpStatusException(code);
            try (InputStream is = http.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = is.read(buf)) > 0) out.write(buf, 0, n);
                return out.toString("UTF-8");
            }
        } finally {
            http.disconnect();
        }
    }

    private static final class WorkerThreadFactory implements ThreadFactory {
        @Override public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "ua-mobile-cameras");
            t.setDaemon(true);
            return t;
        }
    }

    private static final class WarmCacheLoader implements Runnable {
        private final Context ctx;
        WarmCacheLoader(Context ctx) { this.ctx = ctx; }
        @Override public void run() { loadWarmCache(ctx); }
    }

    private static final class BootstrapRunnable implements Runnable {
        @Override public void run() {
            ensureLifecycleTracking(null);
            listen();
            if (ON && fetchedAtElapsed == 0L) {
                maybePoll(false);
            }
            rescheduleTick();
            MobileCameraOverlay.onSettingsOrStateChanged();
        }
    }

    private static final class RetryNowRunnable implements Runnable {
        @Override public void run() {
            ensureLifecycleTracking(null);
            listen();
            maybePoll(true);
            rescheduleTick();
            MobileCameraOverlay.onSettingsOrStateChanged();
        }
    }

    private static final class InitialCameraPollRunnable implements Runnable {
        @Override public void run() {
            if (ON && fetchedAtElapsed == 0L && !busy) {
                maybePoll(false);
                rescheduleTick();
            }
        }
    }

    private static final class NavStateRunnable implements Runnable {
        private final boolean on;
        NavStateRunnable(boolean on) { this.on = on; }
        @Override public void run() { applyNavigatingState(on); }
    }

    private static final class PollTickRunnable implements Runnable {
        @Override public void run() {
            if (!ON) return;
            ensureLifecycleTracking(null);
            if (!isAppForeground() && !WATCHER) return;
            if (!listening) listen();
            maybePoll(false);
            rescheduleTick();
        }
    }

    private static final class NavHeartbeatRunnable implements Runnable {
        @Override public void run() {
            tickNavHeartbeat();
        }
    }

    private static final class DelayedNavRefreshRunnable implements Runnable {
        @Override public void run() {
            if (isNavOrDebugActive() && ON && NAV) {
                invalidateAndRefreshMapPins();
            }
        }
    }

    private static final class DirectionsUpdatedRunnable implements Runnable {
        @Override public void run() {
            invalidateAndRefreshMapPins();
            if (navigating && ON && NAV) {
                Location cur = lastLocation;
                if (cur != null) {
                    maybeFetchRoadTileAsync(cur.getLatitude(), cur.getLongitude());
                    prefetchAlongNavRouteOrHeading(cur);
                    evaluateNavigationWarning(cur, currentSpeedMs, currentHeading);
                }
            } else if ((Steer.sessionOpen() || SavedOnMap.isRouteDrawn())
                    && !Steer.isPublicTransportSuppressed() && ON && (MAP || NAV || WATCHER)) {
                prefetchCandidateRoutesForPreview();
                MobileCameraOverlay.onSettingsOrStateChanged();
            }
        }
    }

    private static final class SchedulePollRunnable implements Runnable {
        private final boolean force;
        SchedulePollRunnable(boolean force) { this.force = force; }
        @Override public void run() {
            ensureLifecycleTracking(null);
            maybePoll(force);
            rescheduleTick();
        }
    }

    private static final class BgFetchTask implements Runnable {
        private final double lat, lng;
        private final float heading;
        private final boolean nav;

        BgFetchTask(double lat, double lng, float heading, boolean nav) {
            this.lat = lat;
            this.lng = lng;
            this.heading = heading;
            this.nav = nav;
        }

        @Override public void run() {
            try {
                fetchBlitzer(lat, lng, heading, nav);
            } catch (Throwable t) {
                lastError = t.getClass().getSimpleName();
                android.util.Log.w("UA", "mobile speed cameras", t);
            } finally {
                busy = false;
                MobileCameraOverlay.notifyBackgroundPollFinished();
                if (pendingForcePoll) {
                    pendingForcePoll = false;
                    schedulePoll(true);
                }
            }
        }
    }

    private static final class ViewportScanTask implements Runnable {
        private final double centerLat, centerLng, visHalfLat, visHalfLng;

        ViewportScanTask(double centerLat, double centerLng, double visHalfLat, double visHalfLng) {
            this.centerLat = centerLat;
            this.centerLng = centerLng;
            this.visHalfLat = visHalfLat;
            this.visHalfLng = visHalfLng;
        }

        @Override public void run() {
            try {
                executeViewportScan(centerLat, centerLng, visHalfLat, visHalfLng);
            } catch (Throwable t) {
                lastError = t.getClass().getSimpleName();
                android.util.Log.w("UA", "mobile speed cameras viewport scan", t);
            } finally {
                busy = false;
                MobileCameraOverlay.notifyScanFinished();
                if (pendingForcePoll) {
                    pendingForcePoll = false;
                    schedulePoll(true);
                } else if (!navigating && !debugNavActive && Steer.sessionOpen()
                        && !Steer.isPublicTransportSuppressed() && ON && (MAP || NAV || WATCHER)) {
                    MAIN.postDelayed(new PreviewPrefetchFollowupRunnable(), 2_600L);
                }
            }
        }
    }

    private static final class PreviewPrefetchFollowupRunnable implements Runnable {
        @Override public void run() {
            prefetchCandidateRoutesForPreview();
        }
    }

    private static final class ClusterDistanceComparator implements Comparator<ClusterPoint> {
        private final double lat, lng;
        ClusterDistanceComparator(double lat, double lng) { this.lat = lat; this.lng = lng; }
        @Override public int compare(ClusterPoint a, ClusterPoint b) {
            return Double.compare(sq(a.lat, a.lng, lat, lng), sq(b.lat, b.lng, lat, lng));
        }
    }

    private static final class CameraPriorityComparator implements Comparator<MobileCamera> {
        static final CameraPriorityComparator INSTANCE = new CameraPriorityComparator();
        @Override public int compare(MobileCamera a, MobileCamera b) {
            // Prefer Blitzer live reports over static OSM when deduplicating at identical coords
            int o = Integer.compare(a.origin, b.origin);
            if (o != 0) return o;
            int c = Integer.compare(b.confirmations, a.confirmations);
            if (c != 0) return c;
            return Long.compare(Math.max(b.createdAtMs, b.confirmedAtMs),
                    Math.max(a.createdAtMs, a.confirmedAtMs));
        }
    }

    private static final class DistanceSqComparator implements Comparator<MobileCamera> {
        private final double lat, lng;
        DistanceSqComparator(double lat, double lng) { this.lat = lat; this.lng = lng; }
        @Override public int compare(MobileCamera a, MobileCamera b) {
            return Double.compare(sq(a.lat, a.lng, lat, lng), sq(b.lat, b.lng, lat, lng));
        }
    }

    private static final class GpsListener implements LocationListener {
        @Override public void onLocationChanged(Location l) { located(l); }
        @Override public void onStatusChanged(String p, int s, Bundle b) {}
        @Override public void onProviderEnabled(String p) {}
        @Override public void onProviderDisabled(String p) {}
    }

    private static final class RoughListener implements LocationListener {
        @Override public void onLocationChanged(Location l) { roughly(l); }
        @Override public void onStatusChanged(String p, int s, Bundle b) {}
        @Override public void onProviderEnabled(String p) {}
        @Override public void onProviderDisabled(String p) {}
    }

    private static final class SignificantMotionListener extends TriggerEventListener {
        @Override public void onTrigger(TriggerEvent event) {
            sigMotionArmed = false;
            MAIN.post(WATCHER_WAKE_RUNNABLE);
        }
    }

    private static final class WatcherWakeRunnable implements Runnable {
        @Override public void run() {
            wakeWatcherFromSleep();
        }
    }

    private static final class Lifecycle implements Application.ActivityLifecycleCallbacks {
        @Override public void onActivityResumed(Activity a) {
            resumed++;
            listen();
            maybePoll(false);
            rescheduleTick();
            if (ON && WATCHER && !MobileWatcherService.isRunning() && a != null) {
                MobileWatcherService.sync(a);
            }
            MobileCameraOverlay.onActivityResumed(a);
        }
        @Override public void onActivityPaused(Activity a) {
            resumed = Math.max(0, resumed - 1);
            if (debugNavActive && a != null && "com.google.android.maps.MapsActivity".equals(a.getClass().getName())) {
                long started = debugNavStartedElapsed;
                if (started == 0L || (SystemClock.elapsedRealtime() - started) > 500L) {
                    stopDebugNav();
                }
            }
            listen();
            MobileCameraOverlay.onActivityPaused(a);
        }
        @Override public void onActivityCreated(Activity a, Bundle b) {}
        @Override public void onActivityStarted(Activity a) {}
        @Override public void onActivityStopped(Activity a) {}
        @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
        @Override public void onActivityDestroyed(Activity a) {}
    }

    private static final class RoadThreadFactory implements ThreadFactory {
        @Override public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "ua-watcher-roads");
            t.setDaemon(true);
            return t;
        }
    }

    private static final class RoadFetchTask implements Runnable {
        private final double lat, lng;
        RoadFetchTask(double lat, double lng) { this.lat = lat; this.lng = lng; }
        @Override public void run() {
            try {
                RoadTile tile = fetchOverpassRoadTile(lat, lng);
                if (tile != null) {
                    cachedRoadTile = tile;
                    invalidateMemoizedLists();
                }
            } catch (Throwable ignored) {
            } finally {
                roadTileBusy = false;
            }
        }
    }

    private static final class TrackFix {
        final double lat, lng;
        final float speedMs, bearingDeg;
        final long elapsedMs;
        TrackFix(double lat, double lng, float speedMs, float bearingDeg, long elapsedMs) {
            this.lat = lat;
            this.lng = lng;
            this.speedMs = speedMs;
            this.bearingDeg = bearingDeg;
            this.elapsedMs = elapsedMs;
        }
    }

    private static final class RoadWay {
        final long id;
        final String name, ref;
        final int oneway;
        final boolean isLink;
        final int roadClass;
        final double[] pts;
        final int n;
        final double minLat, maxLat, minLng, maxLng;
        RoadWay(long id, String name, String ref, int oneway, boolean isLink, int roadClass,
                double[] pts, int n, double minLat, double maxLat, double minLng, double maxLng) {
            this.id = id;
            this.name = name;
            this.ref = ref;
            this.oneway = oneway;
            this.isLink = isLink;
            this.roadClass = roadClass;
            this.pts = pts;
            this.n = n;
            this.minLat = minLat;
            this.maxLat = maxLat;
            this.minLng = minLng;
            this.maxLng = maxLng;
        }
    }

    private static final class RoadVertex {
        final RoadWay way;
        final int vIdx;
        RoadVertex(RoadWay way, int vIdx) {
            this.way = way;
            this.vIdx = vIdx;
        }
    }

    private static final class RoadTile {
        final double centerLat, centerLng, cosLat;
        final long fetchedWallMs;
        final List<RoadWay> ways;
        final Map<Long, List<RoadVertex>> adj;
        RoadTile(double centerLat, double centerLng, double cosLat, long fetchedWallMs,
                 List<RoadWay> ways, Map<Long, List<RoadVertex>> adj) {
            this.centerLat = centerLat;
            this.centerLng = centerLng;
            this.cosLat = cosLat;
            this.fetchedWallMs = fetchedWallMs;
            this.ways = ways;
            this.adj = adj;
        }
    }

    private static final class SegProj {
        final int segIdx;
        final double t, crossM;
        SegProj(int segIdx, double t, double crossM) {
            this.segIdx = segIdx;
            this.t = t;
            this.crossM = crossM;
        }
    }

    private static final class DriverWayLock {
        final RoadWay way;
        final int segIdx, dir;
        final double projT, crossM, segFwdBrg;
        DriverWayLock(RoadWay way, int segIdx, double projT, double crossM, double segFwdBrg, int dir) {
            this.way = way;
            this.segIdx = segIdx;
            this.projT = projT;
            this.crossM = crossM;
            this.segFwdBrg = segFwdBrg;
            this.dir = dir;
        }
    }

    private static final class RoadCursor {
        final RoadWay way;
        final int segIdx, dir;
        final double firstProjT, cumDistM, lastBrg;
        final boolean firstSeg;
        final int branchDepth;
        RoadCursor(RoadWay way, int segIdx, int dir, double firstProjT,
                   double cumDistM, double lastBrg, boolean firstSeg, int branchDepth) {
            this.way = way;
            this.segIdx = segIdx;
            this.dir = dir;
            this.firstProjT = firstProjT;
            this.cumDistM = cumDistM;
            this.lastBrg = lastBrg;
            this.firstSeg = firstSeg;
            this.branchDepth = branchDepth;
        }
    }

    private static final class RoadMatchedCandidate {
        final MobileCamera cam;
        final double roadDistM;
        RoadMatchedCandidate(MobileCamera cam, double roadDistM) {
            this.cam = cam;
            this.roadDistM = roadDistM;
        }
    }

    private static final class NavMarkerPriorityComparator implements Comparator<NavRoadMarker> {
        static final NavMarkerPriorityComparator INSTANCE = new NavMarkerPriorityComparator();
        @Override public int compare(NavRoadMarker a, NavRoadMarker b) {
            if (a.isPrimaryAlert != b.isPrimaryAlert) return a.isPrimaryAlert ? -1 : 1;
            if (a.onRoute != b.onRoute) return a.onRoute ? -1 : 1;
            return Double.compare(a.distM, b.distM);
        }
    }

    private static final class RoadMatchedComparator implements Comparator<RoadMatchedCandidate> {
        static final RoadMatchedComparator INSTANCE = new RoadMatchedComparator();
        @Override public int compare(RoadMatchedCandidate a, RoadMatchedCandidate b) {
            return Double.compare(a.roadDistM, b.roadDistM);
        }
    }
}
