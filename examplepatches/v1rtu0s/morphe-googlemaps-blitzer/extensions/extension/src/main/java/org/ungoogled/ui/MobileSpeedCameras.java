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

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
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
    public static final String KEY_CUSTOM_ICON_PREFIX = "mobile_speed_cameras_custom_icon_";

    /** Map marker rendering styles: native Google Maps GL location markers vs classic 2D overlay badges. */
    public static final int RENDER_NATIVE = 0;
    public static final int RENDER_OVERLAY = 1;

    public static final String[] RENDER_MODE_LABELS = {
            "Native map pins (Google Maps · emoji only)",
            "Vector road-sign pins (custom icons, no emojis)",
    };

    private static final String[] RENDER_MODE_LABELS_DE = {
            "Native Karten-Pins (Google Maps · nur Emoji)",
            "Vektor-Verkehrsschild-Pins (eigene Symbole, ohne Emojis)",
    };

    static String[] renderModeLabels() {
        return I18n.isGerman() ? RENDER_MODE_LABELS_DE : RENDER_MODE_LABELS;
    }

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

    private static final String[] MARKER_SIZE_LABELS_DE = {
            "Minimal · Nur Symbol (klein)",
            "Kompakt · Nur Tempolimit",
            "Standard · Tempo & Typ",
            "Gro\u00DF · Vollst\u00E4ndige Anzeige",
    };

    static String[] markerSizeLabels() {
        return I18n.isGerman() ? MARKER_SIZE_LABELS_DE : MARKER_SIZE_LABELS;
    }

    /** Four varied, high-contrast native map pin icon sets. */
    public static final int ICON_STYLE_BOLD = 0;
    public static final int ICON_STYLE_ALERT = 1;
    public static final int ICON_STYLE_CLASSIC = 2;
    public static final int ICON_STYLE_MINIMAL = 3;

    public static final String[] ICON_STYLE_LABELS = {
            "Tactical symbols (recommended) · \u26A1 \uD83D\uDE90 \uD83D\uDEA6 \uD83D\uDCCF \uD83D\uDE93 \uD83D\uDCF8",
            "Signal beacons · \uD83D\uDEA8 \uD83D\uDE9A \uD83D\uDEA6 \u23F1\uFE0F \uD83D\uDC6E \uD83C\uDFA5",
            "Geometric tags · \uD83D\uDD3A \uD83D\uDD36 \uD83D\uDEA6 \u2194\uFE0F \uD83D\uDD37 \uD83D\uDCF9",
            "Compact clarity · \u2757 \uD83D\uDCE6 \uD83D\uDEA5 \u23F3 \uD83D\uDEE1\uFE0F \uD83D\uDD2D",
    };

    private static final String[] ICON_STYLE_LABELS_DE = {
            "Taktische Symbole (empfohlen) · \u26A1 \uD83D\uDE90 \uD83D\uDEA6 \uD83D\uDCCF \uD83D\uDE93 \uD83D\uDCF8",
            "Signalleuchten · \uD83D\uDEA8 \uD83D\uDE9A \uD83D\uDEA6 \u23F1\uFE0F \uD83D\uDC6E \uD83C\uDFA5",
            "Geometrische Marken · \uD83D\uDD3A \uD83D\uDD36 \uD83D\uDEA6 \u2194\uFE0F \uD83D\uDD37 \uD83D\uDCF9",
            "Kompakte Klarheit · \u2757 \uD83D\uDCE6 \uD83D\uDEA5 \u23F3 \uD83D\uDEE1\uFE0F \uD83D\uDD2D",
    };

    static String[] iconStyleLabels() {
        return I18n.isGerman() ? ICON_STYLE_LABELS_DE : ICON_STYLE_LABELS;
    }

    /** Per-category icon slots shared with fixed cameras and Flock plate readers. */
    static final int ICON_SLOT_MOBILE = 0;
    static final int ICON_SLOT_TRAILER = 1;
    static final int ICON_SLOT_REDLIGHT = 2;
    static final int ICON_SLOT_DISTANCE = 3;
    static final int ICON_SLOT_POLICE = 4;
    static final int ICON_SLOT_FIXED = 5;
    static final int ICON_SLOT_FLOCK = 6;
    static final int ICON_SLOT_STOP = 7;
    static final int ICON_SLOT_COUNT = 8;

    public static final String[] ICON_SLOT_LABELS = {
            "Mobile speed trap",
            "Enforcement trailer",
            "Red-light camera",
            "Distance camera",
            "Police & checks",
            "Fixed speed camera",
            "Flock plate reader",
            "Stop-sign camera",
    };

    private static final String[] ICON_SLOT_LABELS_DE = {
            "Mobiler Blitzer",
            "Blitzer-Anh\u00E4nger",
            "Ampelblitzer",
            "Abstandsblitzer",
            "Polizei & Kontrollen",
            "Fester Blitzer",
            "Flock-Kennzeichenscanner",
            "Stoppschild-Blitzer",
    };

    static String[] iconSlotLabels() {
        return I18n.isGerman() ? ICON_SLOT_LABELS_DE : ICON_SLOT_LABELS;
    }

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

    private static final String[] PROFILE_LABELS_DE = {
            "Ausgewogen · 2 Min. Navigation, 5 Min. Karte",
            "H\u00E4ufig · 30 s Navigation, 90 s Karte",
            "Entspannt · 5 Min. Navigation, 15 Min. Karte",
            "Minimal · 10 Min. Navigation, 30 Min. Karte",
    };

    static String[] profileLabels() {
        return I18n.isGerman() ? PROFILE_LABELS_DE : PROFILE_LABELS;
    }

    /** Selectable camera data source modes. */
    public static final int SOURCE_BLITZER_MOBILE = 0;
    public static final int SOURCE_BLITZER_ALL = 1;
    public static final int SOURCE_MULTI_FUSION = 2;

    public static final String[] SOURCE_LABELS = {
            "Blitzer.de · Mobile & trailers",
            "Blitzer.de · Mobile, trailers & fixed",
            "All sources · Blitzer.de, OpenStreetMap & Waze",
    };

    private static final String[] SOURCE_LABELS_DE = {
            "Blitzer.de · Mobil & Anh\u00E4nger",
            "Blitzer.de · Mobil, Anh\u00E4nger & fest",
            "Alle Quellen · Blitzer.de, OpenStreetMap & Waze",
    };

    static String[] sourceLabels() {
        return I18n.isGerman() ? SOURCE_LABELS_DE : SOURCE_LABELS;
    }

    public static final String[] CONFIRM_LABELS = {
            "All reports (0+ confirmations)",
            "Confirmed reports (1+)",
            "High confidence only (3+)",
    };

    private static final String[] CONFIRM_LABELS_DE = {
            "Alle Meldungen (ab 0 Best\u00E4tigungen)",
            "Best\u00E4tigte Meldungen (ab 1)",
            "Nur hohe Zuverl\u00E4ssigkeit (ab 3)",
    };

    static String[] confirmLabels() {
        return I18n.isGerman() ? CONFIRM_LABELS_DE : CONFIRM_LABELS;
    }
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

    static final int MAX_NORMAL_PINS = 2400;
    private static final int MAX_NAV_PINS = 48;
    /** Minimum Google Maps zoom required for passive auto-loading of new regions (lower zoom = zoomed out farther). */
    static final float AUTO_LOAD_MIN_ZOOM = 9.5f;
    static final float AUTO_LOAD_ROUTE_PREVIEW_MIN_ZOOM = 6.0f;
    private static final long GPS_FRESH_NS = 45_000_000_000L;
    private static final long GPS_FRESH_NAV_NS = 2_000_000_000L;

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
    private static final String[] CUSTOM_ICON_OVERRIDES = new String[ICON_SLOT_COUNT];
    private static volatile int ICON_OVERRIDE_GEN = 0;

    private static volatile double spotlightFocusLat = Double.NaN, spotlightFocusLng = Double.NaN;
    static volatile double lastScannedCenterLat = Double.NaN, lastScannedCenterLng = Double.NaN;
    static volatile double lastScannedHalfLat = 0.0, lastScannedHalfLng = 0.0;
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

    static final Map<String, Long> audioAlerted = new HashMap<>();
    static final Map<String, Long> watcherAlerted = new ConcurrentHashMap<>();
    static final Map<String, ApproachState> approaches = new HashMap<>();

    private static volatile MobileCamera watcherWakeCam;
    private static volatile double watcherWakeDistM;
    private static volatile double watcherWakeLookaheadM = 720.0;
    private static volatile long watcherWakeElapsed;
    private static volatile String watcherWakeReason = "";
    private static volatile long watcherLastTriggerElapsed;
    private static volatile long lastFastDriveElapsed;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService NET = Executors.newSingleThreadExecutor(new WorkerThreadFactory());

    static volatile Location lastLocation;
    static Location previousFix;
    static float currentHeading = Float.NaN;
    static float currentSpeedMs = 0f;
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
    static volatile boolean navigating;
    private static boolean listening, tracking;
    private static volatile int listenMode = LISTEN_OFF;
    private static volatile boolean listenBatterySaver = false;
    private static volatile boolean watcherSleeping = false;
    private static volatile boolean watcherNearTrap = true;
    private static double watcherAnchorLat = Double.NaN, watcherAnchorLng = Double.NaN;
    private static long watcherAnchorElapsed = 0L;
    private static long lastNearTrapCheckElapsed = 0L;
    private static volatile boolean sigMotionArmed = false;
    private static SignificantMotionListener sigMotionListener;
    private static final WatcherWakeRunnable WATCHER_WAKE_RUNNABLE = new WatcherWakeRunnable();
    private static int resumed;

    // Active navigation HUD tracking (audio cooldown is kept strictly separate in audioAlerted)
    static MobileCamera activeWarnCam;
    static double activeWarnMinDistM = Double.MAX_VALUE;
    static double activeWarnLastDistM = 0.0;
    static long activeWarnLastDistElapsed = 0L;
    private static double activeWarnRailScaleM = 1000.0;
    static boolean activeWarnApproaching = true;
    private static boolean activeWarnOnRouteLock = false;
    static long activeWarnPassedAtElapsed = 0L;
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
    static volatile List<RouteGeometry> candidateRoutes = Collections.emptyList();
    static volatile boolean candidateRoutesFromSession = false;
    static volatile long candidateRoutesUpdatedElapsed = 0L;
    static int lockedRouteIdx = -1;
    static double lockedRouteAlongM = 0.0;
    static int routeLostStreak = 0;
    private static int routeSwitchCandIdx = -1;
    private static int routeSwitchStreak = 0;

    // Authoritative Google Maps navigation progress forwarded from PowerSaving.toNextStep
    private static volatile boolean navGoogleOnRoute = true;
    private static volatile long navGoogleProgressAtElapsed = 0L;
    private static volatile int navMetersToNextStep = -1;

    private static volatile boolean initialCamPollScheduled = false;

    // Real-pipeline virtual Test Drive simulator & projection telemetry
    static volatile boolean debugNavActive = false;
    private static volatile boolean pendingStartDebugNav = false;
    private static volatile boolean debugNavPaused = false;
    private static volatile boolean debugFreeSteer = false;
    private static volatile boolean debugUsingLiveTraps = false;
    private static volatile int debugNavScenarioIdx = 0; // 0 = live nearby traps (fallback demo), 1 = mixed demo loop
    private static volatile int debugNextJumpIdx = 0;
    private static volatile double debugStartLat = Double.NaN, debugStartLng = Double.NaN;
    private static volatile double debugUserLat = Double.NaN, debugUserLng = Double.NaN;
    private static volatile float debugHeadingDeg = 0f;
    private static volatile float debugSpeedKmh = 72f;
    private static volatile double debugAlongM = 0.0;
    private static volatile double debugInitialDistM = 740.0;
    private static volatile long debugLastStepMs = 0L;
    private static volatile long debugLastEvalMs = 0L;
    private static volatile long debugNavStartedElapsed = 0L;
    private static volatile RouteGeometry debugRoute = null;
    private static volatile List<MobileCamera> debugDemoCams = Collections.emptyList();
    private static volatile List<MobileCamera> debugRouteTraps = Collections.emptyList();
    private static volatile MobileCamera debugPrimaryCam = null;
    private static volatile MobileCamera debugSecondaryCam = null;

    // Pre-test snapshot so exiting Test Drive restores 100% of real state cleanly
    private static volatile boolean debugStateSaved = false;
    private static volatile List<RouteGeometry> savedRealCandidateRoutes = Collections.emptyList();
    private static volatile boolean savedRealRoutesFromSession = false;
    private static volatile int savedRealLockedRouteIdx = -1;
    private static volatile double savedRealLockedRouteAlongM = 0.0;
    private static volatile int savedRealRouteLostStreak = 0;
    private static volatile Location savedRealLastLocation = null;
    private static volatile float savedRealCurrentHeading = Float.NaN;
    private static volatile float savedRealCurrentSpeedMs = 0f;
    private static Map<String, ApproachState> savedRealApproaches = null;
    private static Map<String, Long> savedRealAudioAlerted = null;

    static final class PlaceTrapMatch {
        final String title;
        final String subtitle;
        final MobileCamera cam;
        final double lat;
        final double lng;

        PlaceTrapMatch(String title, String subtitle, MobileCamera cam, double lat, double lng) {
            this.title = title;
            this.subtitle = subtitle;
            this.cam = cam;
            this.lat = lat;
            this.lng = lng;
        }
    }

    // Place Sheet ($placeType / PlacemarkPlaceSummaryViewModel / PlaceSheetHeader) resolution state
    private static volatile WeakReference<Object> lastPlaceObjRef = new WeakReference<>(null);
    private static volatile MobileCamera lastPlaceCam = null;
    private static volatile PlaceTrapMatch lastPlaceMatch = null;
    private static volatile long lastPlaceLookupElapsed = 0L;
    private static Method placePosGetter;
    private static Method placeFidGetter;
    private static boolean placeMethodsBound = false;

    // ---- bytecode patch hooks ----------------------------------------------------------

    /** Rewritten at patch time by MobileSpeedCamerasPatch.kt with discovered bjow & place field/method names. */
    public static String cameraSpec() {
        return "";
    }

    static boolean isPlaceSheetResolutionEnabled() {
        return ON
                || (Shapes.speedCamerasPatched() && (SpeedCameras.ON || SpeedCameras.FLOCK))
                || (Shapes.wazeAlertsPatched() && WazeAlerts.ON);
    }

    /**
     * Called from SaveButtonIconFingerprint stateClass.<init> when a Place Sheet is opened on the map.
     */
    public static void onPlaceSheetShown(Object place) {
        if (!isPlaceSheetResolutionEnabled() || place == null) return;
        try {
            PlaceTrapMatch matched = matchTrapForPlaceObject(place);
            if (matched != null) {
                MobileCameraOverlay.onPlaceSheetUpdated();
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Called at entry of $placeType getters, PlacemarkPlaceSummaryViewModel, and PlaceSheetHeader methods.
     */
    public static void onPlaceRead(Object place) {
        if (!isPlaceSheetResolutionEnabled() || place == null) return;
        try {
            Object prev = lastPlaceObjRef.get();
            if (prev == place && lastPlaceMatch != null
                    && (SystemClock.elapsedRealtime() - lastPlaceLookupElapsed) < 4_000L) {
                return;
            }
            matchTrapForPlaceObject(place);
        } catch (Throwable ignored) {}
    }

    /**
     * Called at RETURN_OBJECT of $placeType display-name getters.
     * Replaces raw DMS/decimal coordinates or dropped-pin names with the exact trap type,
     * speed limit, and confirmation count.
     */
    public static String resolvePlaceName(String original) {
        if (!isPlaceSheetResolutionEnabled()) return original;
        try {
            if (original != null && !original.isEmpty()) {
                PlaceTrapMatch byCoord = matchTrapForCoordinateText(original);
                if (byCoord != null) {
                    lastPlaceMatch = byCoord;
                    lastPlaceCam = byCoord.cam;
                    lastPlaceLookupElapsed = SystemClock.elapsedRealtime();
                    return byCoord.title;
                }
            }
            PlaceTrapMatch active = activePlaceSheetMatch();
            if (active != null && (original == null || original.trim().isEmpty()
                    || isCoordinateOrGenericPinTitle(original)
                    || isShortNativePinTitle(original, active.cam))) {
                return active.title;
            }
        } catch (Throwable ignored) {}
        return original;
    }

    private static boolean isShortNativePinTitle(String original, MobileCamera cam) {
        if (original == null) return false;
        String t = original.trim();
        if (t.isEmpty()) return true;
        if (t.length() <= 34) {
            if (cam != null && !cam.vmax.isEmpty() && (t.startsWith(cam.vmax) || t.equals(cam.badgeGlyph))) return true;
            if (t.startsWith("\uD83D\uDEA8") || t.startsWith("\u26A0") || t.startsWith("\u26A1")
                    || t.startsWith("\uD83D\uDCF8")) return true;
            String low = t.toLowerCase(Locale.ROOT);
            if (low.contains("km/h") || low.contains("mph") || low.contains("mobile") || low.contains("fixed")
                    || low.contains("trailer") || low.contains("red light") || low.contains("distance")
                    || low.contains("police") || low.contains("on route") || low.contains("blitzer")
                    || low.contains("ampel") || low.contains("anh\u00E4nger") || low.contains("abstand")
                    || low.contains("polizei") || low.contains("fest") || low.contains("mobil")
                    || low.contains("auf route") || low.contains("stopp")
                    || "flock".equals(low) || "stop cam".equals(low) || low.endsWith("cam")) {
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
        if (!isPlaceSheetResolutionEnabled() || original == null || original.isEmpty()) return original;
        try {
            PlaceTrapMatch byCoord = matchTrapForCoordinateText(original);
            if (byCoord != null) {
                lastPlaceMatch = byCoord;
                lastPlaceCam = byCoord.cam;
                lastPlaceLookupElapsed = SystemClock.elapsedRealtime();
                return byCoord.subtitle;
            }
            PlaceTrapMatch active = activePlaceSheetMatch();
            if (active != null && isCoordinateOrGenericPinTitle(original)) {
                return active.subtitle;
            }
        } catch (Throwable ignored) {}
        return original;
    }

    /**
     * Kept for ABI compatibility with patch bytecode helpers.
     */
    public static String resolvePlaceString(String original) {
        if (!isPlaceSheetResolutionEnabled() || original == null || original.isEmpty()) return original;
        try {
            PlaceTrapMatch byCoord = matchTrapForCoordinateText(original);
            if (byCoord != null) {
                lastPlaceMatch = byCoord;
                lastPlaceCam = byCoord.cam;
                lastPlaceLookupElapsed = SystemClock.elapsedRealtime();
                return byCoord.title;
            }
            PlaceTrapMatch active = activePlaceSheetMatch();
            if (active != null && isCoordinateOrGenericPinTitle(original)) {
                return active.title;
            }
        } catch (Throwable ignored) {}
        return original;
    }

    static MobileCamera activePlaceSheetCamera() {
        PlaceTrapMatch m = activePlaceSheetMatch();
        if (m != null && m.cam != null) return m.cam;
        MobileCamera cam = lastPlaceCam;
        if (cam != null && (SystemClock.elapsedRealtime() - lastPlaceLookupElapsed) <= 15_000L) {
            return cam;
        }
        return null;
    }

    static PlaceTrapMatch activePlaceSheetMatch() {
        PlaceTrapMatch m = lastPlaceMatch;
        if (m != null && (SystemClock.elapsedRealtime() - lastPlaceLookupElapsed) <= 15_000L) {
            return m;
        }
        MobileCamera cam = lastPlaceCam;
        if (cam != null && (SystemClock.elapsedRealtime() - lastPlaceLookupElapsed) <= 15_000L) {
            return new PlaceTrapMatch(label(cam), subtitle(cam, System.currentTimeMillis()), cam, cam.lat, cam.lng);
        }
        return null;
    }

    private static synchronized void bindPlaceMethodsIfNeeded(Class<?> placeCls) {
        if (placeMethodsBound && placePosGetter != null && placePosGetter.getDeclaringClass() == placeCls) {
            return;
        }
        try {
            String spec = cameraSpec();
            String pmName = MapsCameraBridge.parseSpecValue(spec, "pm");
            String fmName = MapsCameraBridge.parseSpecValue(spec, "fm");

            if (!pmName.isEmpty()) {
                placePosGetter = MapsCameraBridge.findNoArgMethodRecursive(placeCls, pmName);
            }
            if (!fmName.isEmpty()) {
                placeFidGetter = MapsCameraBridge.findNoArgMethodRecursive(placeCls, fmName);
            }
            if (placePosGetter == null) {
                for (Method m : placeCls.getDeclaredMethods()) {
                    if (java.lang.reflect.Modifier.isStatic(m.getModifiers()) || m.getParameterTypes().length != 0) continue;
                    Class<?> rtCls = m.getReturnType();
                    String rt = rtCls.getName();
                    if ("bjaw".equals(rt) || "bjbd".equals(rt) || MapsCameraBridge.hasLatLngDoubleFields(rtCls)) {
                        m.setAccessible(true);
                        placePosGetter = m;
                        break;
                    }
                }
            }
        } catch (Throwable ignored) {}
        placeMethodsBound = true;
    }

    private static PlaceTrapMatch matchTrapForPlaceObject(Object place) {
        if (place == null) return null;
        try {
            Class<?> cls = place.getClass();
            bindPlaceMethodsIfNeeded(cls);

            Object posObj = null;
            if (placePosGetter != null) {
                try { posObj = placePosGetter.invoke(place); } catch (Throwable ignored) {}
            }
            if (posObj == null) return null;

            double[] latLng = MapsCameraBridge.extractLatLngFromAnyObject(posObj);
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

            double maxRadiusM = isCoordFeatureId ? 115.0 : 55.0;
            PlaceTrapMatch match = findNearestTrapMatch(latLng[0], latLng[1], maxRadiusM, isCoordFeatureId);
            lastPlaceObjRef = new WeakReference<>(place);
            lastPlaceMatch = match;
            lastPlaceCam = match != null ? match.cam : null;
            lastPlaceLookupElapsed = match != null ? SystemClock.elapsedRealtime() : 0L;
            return match;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static PlaceTrapMatch findNearestTrapMatch(double lat, double lng, double maxDistMeters, boolean allowUnfilteredFallback) {
        if (!isValidNonZeroLatLng(lat, lng)) return null;
        MobileCamera cam = findNearestCamera(lat, lng, maxDistMeters);
        if (cam == null && allowUnfilteredFallback && ON) {
            List<MobileCamera> raw = BlitzerApiClient.cached;
            double bestD = maxDistMeters;
            for (int i = 0; i < raw.size(); i++) {
                MobileCamera c = raw.get(i);
                double d = distMeters(lat, lng, c.lat, c.lng);
                if (d <= bestD) {
                    bestD = d;
                    cam = c;
                }
            }
        }
        if (cam != null) {
            return new PlaceTrapMatch(label(cam), subtitle(cam, System.currentTimeMillis()), cam, cam.lat, cam.lng);
        }
        if (Shapes.speedCamerasPatched()) {
            String[] sc = SpeedCameras.findNearestTrapText(lat, lng, maxDistMeters);
            if (sc != null && sc.length >= 2) {
                return new PlaceTrapMatch(sc[0], sc[1], null, lat, lng);
            }
        }
        if (Shapes.wazeAlertsPatched()) {
            String[] wz = WazeAlerts.findNearestAlertText(lat, lng, maxDistMeters);
            if (wz != null && wz.length >= 2) {
                return new PlaceTrapMatch(wz[0], wz[1], null, lat, lng);
            }
        }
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
        List<MobileCamera> all = BlitzerApiClient.withLiveExternalSources(BlitzerApiClient.cached, lat, lng);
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
        String t = normalizeCoordNoise(s).trim();
        if (t.isEmpty()) return false;
        if (parseCoordinatesFromText(t) != null) return true;
        int nl = t.indexOf('\n');
        String firstLine = nl > 0 ? t.substring(0, nl).trim() : t;
        String low = firstLine.toLowerCase(Locale.ROOT);
        return "dropped pin".equals(low)
                || "gesetzte markierung".equals(low)
                || "markierung".equals(low)
                || "selected pin".equals(low)
                || "selected location".equals(low)
                || "marked location".equals(low)
                || "unnamed road".equals(low)
                || "unbenannte stra\u00DFe".equals(low)
                || "rep\u00E8re plac\u00E9".equals(low)
                || "chincheta colocada".equals(low)
                || "segnaposto inserito".equals(low);
    }

    static PlaceTrapMatch matchTrapForCoordinateText(String text) {
        if (text == null || text.isEmpty()) return null;
        double[] pair = parseCoordinatesFromText(text);
        if (pair != null) {
            double v1 = pair[0], v2 = pair[1];
            double[][] combos = {
                    {v1, v2}, {v1, -v2}, {-v1, v2}, {-v1, -v2},
                    {v2, v1}, {v2, -v1}, {-v2, v1}, {-v2, -v1}
            };
            PlaceTrapMatch best = null;
            double bestDist = 115.0;
            for (int i = 0; i < combos.length; i++) {
                double la = combos[i][0], lo = combos[i][1];
                if (!isValidNonZeroLatLng(la, lo)) continue;
                PlaceTrapMatch cand = findNearestTrapMatch(la, lo, bestDist, true);
                if (cand != null) {
                    double d = distMeters(la, lo, cand.lat, cand.lng);
                    if (d <= bestDist) {
                        bestDist = d;
                        best = cand;
                    }
                }
            }
            if (best != null) return best;

            PlaceTrapMatch active = activePlaceSheetMatch();
            if (active != null) {
                for (int i = 0; i < combos.length; i++) {
                    double la = combos[i][0], lo = combos[i][1];
                    if (isValidNonZeroLatLng(la, lo) && distMeters(la, lo, active.lat, active.lng) <= 180.0) {
                        return active;
                    }
                }
            }
        }
        return null;
    }

    /**
     * Checks whether [text] is a DMS or decimal coordinate string (or generic "Dropped pin" /
     * "Gesetzte Markierung" while a speed trap Place Sheet is active) and returns the matching
     * MobileCamera if within 115m.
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
            double bestDist = 115.0;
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
            // coordinate within 180m of that trap, still match it!
            MobileCamera active = activePlaceSheetCamera();
            if (active != null) {
                for (int i = 0; i < combos.length; i++) {
                    double la = combos[i][0], lo = combos[i][1];
                    if (isValidNonZeroLatLng(la, lo) && distMeters(la, lo, active.lat, active.lng) <= 180.0) {
                        return active;
                    }
                }
            }
        }
        return null;
    }

    private static String normalizeCoordNoise(String text) {
        if (text == null || text.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\u200E' || c == '\u200F' || (c >= '\u202A' && c <= '\u202E')
                    || (c >= '\u2066' && c <= '\u2069') || c == '\uFEFF') {
                continue;
            }
            if (c == '\u00A0' || c == '\u2007' || c == '\u2009' || c == '\u202F') {
                sb.append(' ');
            } else if (c == '\u2212' || c == '\u2013') {
                sb.append('-');
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Parses locale-agnostic DMS coordinates (e.g. `52°31'12.0"N 13°24'18.0"E`,
     * `52°31'12,0"N 13°24'18,0"O` in German, or `52° 31′ 12,0″ N 13° 24′ 18,0″ O`)
     * or decimal coordinate pairs (e.g. `52.52000, 13.40500`) into unsigned/signed `{v1, v2}`.
     */
    static double[] parseCoordinatesFromText(String text) {
        if (text == null) return null;
        String norm = normalizeCoordNoise(text).trim();
        if (norm.isEmpty()) return null;

        int nl = norm.indexOf('\n');
        if (nl >= 0) {
            String first = norm.substring(0, nl).trim();
            double[] r1 = parseCoordinatesFromText(first);
            if (r1 != null) return r1;
            String rest = norm.substring(nl + 1).trim();
            return parseCoordinatesFromText(rest);
        }

        int sep = norm.indexOf(" \u00B7 ");
        if (sep < 0) sep = norm.indexOf('\u00B7');
        if (sep > 6) {
            norm = norm.substring(0, sep).trim();
        }

        String s = norm.trim();
        int len = s.length();
        if (len < 7 || len > 96) return null;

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
        MapsCameraBridge.onCameraPosition(camPos);
    }

    /** Called from SharedCameraControllerImpl.<init> (Lblyz;) after its fields (including x: Lblyw;) are initialized. */
    public static void onSharedCamera(Object controller) {
        MapsCameraBridge.onSharedCamera(controller);
    }

    /**
     * Called from Lblyw;-><init> and immediately after every write to Lblyw;->d (Optional<bjow>,
     * refreshed every frame from nativeGetCameraAnimatedPosition).
     */
    public static void onCameraReader(Object reader) {
        MapsCameraBridge.onCameraReader(reader);
    }

    /** Called from Laoqa;-><init> (Google Maps' screen RectF -> LatLngBounds converter). */
    public static void onBoundsConverter(Object conv) {
        MapsCameraBridge.onBoundsConverter(conv);
    }

    /** Called from Laoqa;->rectMethod(cam, RectF) to tag the primary main-map camera instance. */
    public static void onAoqaCamera(Object cam) {
        MapsCameraBridge.onAoqaCamera(cam);
    }

    /** Called from Google Maps' live main-map camera controller (<init> and camera/bounds getters). */
    public static void onMapCamera(Object cam) {
        MapsCameraBridge.onMapCamera(cam);
    }

    static void triggerInitialCamPollIfNeeded(long delayMs) {
        if (ON && BlitzerApiClient.fetchedAtElapsed == 0L && !busy && !initialCamPollScheduled) {
            initialCamPollScheduled = true;
            MAIN.postDelayed(INITIAL_CAMERA_POLL, delayMs);
        }
    }

    static boolean isNavigatingSnapshot() { return navigating; }
    static Location lastLocationSnapshot() { return lastLocation; }
    static float currentHeadingSnapshot() { return currentHeading; }
    static double fetchedLatSnapshot() { return BlitzerApiClient.fetchedLat; }
    static double fetchedLngSnapshot() { return BlitzerApiClient.fetchedLng; }
    static List<MobileCamera> cachedSnapshot() { return BlitzerApiClient.cached; }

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

            List<OsmRoadMatcher.TrackFix> track = OsmRoadMatcher.snapshotRecentDriveTrack(nowElapsed);
            double hd = OsmRoadMatcher.computeSmoothedDrivenHeading(lat, lng, currentSpeedMs, currentHeading, track);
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
                                OsmRoadMatcher.TrackFix tf = track.get(k);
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
            BlitzerApiClient.clearSpatialCoverageCache();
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
        BlitzerApiClient.clearSpatialCoverageCache();
        BlitzerApiClient.lastOsmFetchWallMs = 0L;
        changedSettings(c, true);
    }

    public static void setMinConfirmsIdx(Context c, int idx) {
        prefs(c).edit().putInt(KEY_MIN_CONFIRMS, Math.max(0, Math.min(CONFIRM_THRESHOLDS.length - 1, idx))).commit();
        invalidateMemoizedLists();
        changedSettings(c, false);
    }

    public static void setIncludePolice(Context c, boolean on) {
        prefs(c).edit().putBoolean(KEY_POLICE, on).commit();
        BlitzerApiClient.clearSpatialCoverageCache();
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
                OsmRoadMatcher.maybeFetchRoadTileAsync(l.getLatitude(), l.getLongitude());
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
                I18n.tr("Test Road (Android Auto preview)", "Teststra\u00DFe (Android-Auto-Vorschau)"), 5,
                nowWall - 5 * 60_000L, nowWall - 60_000L,
                I18n.tr("Preview", "Vorschau"), ORIGIN_BLITZER, nowWall);
        Chime.mobileCamera(true);
        return MobileWatcherService.postAaAlert(c, testCam, 350.0, I18n.tr("ROAD AHEAD", "VORAUS"));
    }

    public static void setBatterySaver(Context c, boolean on) {
        prefs(c).edit().putBoolean(KEY_BATTERY_SAVER, on).commit();
        BATTERY_SAVER = on;
        changedSettings(c, false);
        if (Shapes.speedCamerasPatched()) SpeedCameras.onBatterySaverChanged();
        if (Shapes.wazeAlertsPatched()) WazeAlerts.onBatterySaverChanged();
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

    private static void loadCustomIcons(Context c) {
        SharedPreferences p = prefs(c);
        for (int i = 0; i < ICON_SLOT_COUNT; i++) {
            String v = p.getString(KEY_CUSTOM_ICON_PREFIX + i, "");
            CUSTOM_ICON_OVERRIDES[i] = (v != null && !v.isEmpty()) ? v : null;
        }
        ICON_OVERRIDE_GEN++;
    }

    public static String customIcon(Context c, int slot) {
        if (slot < 0 || slot >= ICON_SLOT_COUNT) return "";
        String v = prefs(c).getString(KEY_CUSTOM_ICON_PREFIX + slot, "");
        return v != null ? v : "";
    }

    public static boolean hasCustomIcons(Context c) {
        SharedPreferences p = prefs(c);
        for (int i = 0; i < ICON_SLOT_COUNT; i++) {
            String v = p.getString(KEY_CUSTOM_ICON_PREFIX + i, "");
            if (v != null && !v.isEmpty()) return true;
        }
        return false;
    }

    public static void setCustomIcon(Context c, int slot, String glyph) {
        if (slot < 0 || slot >= ICON_SLOT_COUNT) return;
        String cleaned = glyph != null ? glyph.trim() : "";
        SharedPreferences.Editor ed = prefs(c).edit();
        if (cleaned.isEmpty()) {
            ed.remove(KEY_CUSTOM_ICON_PREFIX + slot);
            CUSTOM_ICON_OVERRIDES[slot] = null;
        } else {
            ed.putString(KEY_CUSTOM_ICON_PREFIX + slot, cleaned);
            CUSTOM_ICON_OVERRIDES[slot] = cleaned;
        }
        ed.commit();
        ICON_OVERRIDE_GEN++;
        invalidateMemoizedLists();
        SavedOnMap.refreshNow();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    public static void clearCustomIcons(Context c) {
        SharedPreferences.Editor ed = prefs(c).edit();
        for (int i = 0; i < ICON_SLOT_COUNT; i++) {
            ed.remove(KEY_CUSTOM_ICON_PREFIX + i);
            CUSTOM_ICON_OVERRIDES[i] = null;
        }
        ed.commit();
        ICON_OVERRIDE_GEN++;
        invalidateMemoizedLists();
        SavedOnMap.refreshNow();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    public static String effectiveIconSummary(Context c) {
        int style = iconStyle(c);
        SharedPreferences p = prefs(c);
        StringBuilder sb = new StringBuilder();
        boolean anyCustom = false;
        int[] previewSlots = {
                ICON_SLOT_MOBILE, ICON_SLOT_TRAILER, ICON_SLOT_REDLIGHT,
                ICON_SLOT_DISTANCE, ICON_SLOT_POLICE, ICON_SLOT_FIXED
        };
        for (int i = 0; i < previewSlots.length; i++) {
            int s = previewSlots[i];
            String ov = p.getString(KEY_CUSTOM_ICON_PREFIX + s, "");
            if (ov != null && !ov.isEmpty()) {
                sb.append(ov);
                anyCustom = true;
            } else {
                sb.append(presetEmojiForSlot(style, s));
            }
            if (i + 1 < previewSlots.length) sb.append(' ');
        }
        if (anyCustom) sb.append(I18n.tr(" · custom", " · benutzerdefiniert"));
        return sb.toString();
    }

    /** Fast non-Context lookup for map rendering (custom override first, else active preset). */
    static String iconForSlot(int slot) {
        if (slot >= 0 && slot < ICON_SLOT_COUNT) {
            String ov = CUSTOM_ICON_OVERRIDES[slot];
            if (ov != null && !ov.isEmpty()) return ov;
        }
        return presetEmojiForSlot(ICON_STYLE, slot);
    }

    /** Distinct high-contrast color ring per trap type for Overlay badges, Distance Rail, and Alert card. */
    static int badgeRingColor(int kind) {
        switch (kind) {
            case KIND_TRAILER: return 0xFFEF6C00;         // vivid deep orange
            case KIND_MOBILE_REDLIGHT: return 0xFF8E24AA; // vivid purple (distinct from mobile red)
            case KIND_MOBILE_DISTANCE: return 0xFFE69F00; // high-contrast amber-gold
            case KIND_POLICE: return 0xFF1A73E8;          // Google blue
            case KIND_FIXED_SPEED: return 0xFF455A64;     // cool slate camera steel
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
            case ICON_STYLE_ALERT: // Signal beacons
                switch (slot) {
                    case ICON_SLOT_TRAILER: return "\uD83D\uDE9A";  // enforcement truck/trailer
                    case ICON_SLOT_REDLIGHT: return "\uD83D\uDEA6"; // vertical traffic light
                    case ICON_SLOT_DISTANCE: return "\u23F1\uFE0F"; // stopwatch
                    case ICON_SLOT_POLICE: return "\uD83D\uDC6E";   // police officer
                    case ICON_SLOT_FIXED: return "\uD83C\uDFA5";    // mounted camera silhouette
                    case ICON_SLOT_FLOCK: return "\uD83D\uDC41\uFE0F"; // eye
                    case ICON_SLOT_STOP: return "\u270B";           // raised hand
                    default: return "\uD83D\uDEA8";                 // siren beacon
                }
            case ICON_STYLE_CLASSIC: // Geometric tags
                switch (slot) {
                    case ICON_SLOT_TRAILER: return "\uD83D\uDD36";  // orange diamond
                    case ICON_SLOT_REDLIGHT: return "\uD83D\uDEA6"; // vertical traffic light
                    case ICON_SLOT_DISTANCE: return "\u2194\uFE0F"; // horizontal gap arrow
                    case ICON_SLOT_POLICE: return "\uD83D\uDD37";   // blue diamond
                    case ICON_SLOT_FIXED: return "\uD83D\uDCF9";    // mounted camcorder
                    case ICON_SLOT_FLOCK: return "\uD83D\uDD0D";    // scanner lens
                    case ICON_SLOT_STOP: return "\u26A0\uFE0F";     // warning triangle
                    default: return "\uD83D\uDD3A";                 // red triangle
                }
            case ICON_STYLE_MINIMAL: // Compact clarity
                switch (slot) {
                    case ICON_SLOT_TRAILER: return "\uD83D\uDCE6";  // roadside box
                    case ICON_SLOT_REDLIGHT: return "\uD83D\uDEA5"; // horizontal traffic light
                    case ICON_SLOT_DISTANCE: return "\u23F3";       // hourglass timer
                    case ICON_SLOT_POLICE: return "\uD83D\uDEE1\uFE0F"; // shield
                    case ICON_SLOT_FIXED: return "\uD83D\uDD2D";    // optical speed scope
                    case ICON_SLOT_FLOCK: return "\uD83D\uDD0E";    // reader lens
                    case ICON_SLOT_STOP: return "\u270B";           // raised hand
                    default: return "\u2757";                       // bold exclamation
                }
            default: // ICON_STYLE_BOLD (Tactical symbols)
                switch (slot) {
                    case ICON_SLOT_TRAILER: return "\uD83D\uDE90";  // enforcement van/trailer
                    case ICON_SLOT_REDLIGHT: return "\uD83D\uDEA6"; // vertical traffic light
                    case ICON_SLOT_DISTANCE: return "\uD83D\uDCCF"; // distance gauge / ruler
                    case ICON_SLOT_POLICE: return "\uD83D\uDE93";   // patrol car
                    case ICON_SLOT_FIXED: return "\uD83D\uDCF8";    // camera with yellow flash burst
                    case ICON_SLOT_FLOCK: return "\uD83D\uDCE1";    // ALPR radar dish
                    case ICON_SLOT_STOP: return "\u26A0\uFE0F";     // warning triangle
                    default: return "\u26A1";                       // high-contrast lightning flash
                }
        }
    }

    static void onTransitStateChanged() {
        if (Steer.isNonDrivingNavSuppressed()) {
            resetActiveNavAlert();
        } else {
            if (!navigating && !debugNavActive && (Steer.sessionOpen() || SavedOnMap.isRouteDrawn())
                    && ON && (MAP || NAV || WATCHER)) {
                MAIN.removeCallbacks(DIRECTIONS_UPDATED_RUNNABLE);
                MAIN.post(DIRECTIONS_UPDATED_RUNNABLE);
            }
        }
        invalidateMemoizedLists();
        SavedOnMap.refreshNow();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    static int cachedCount() {
        return BlitzerApiClient.cached.size();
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

    static void invalidateMemoizedLists() {
        lastCorridorDigest = "";
        lastMapPinDigest = "";
        memoizedMapItemsKey = "";
        memoizedSpotlightKey = "";
    }

    static void updateLastDrawnFromLastLocation() {
        Location cur = lastLocation;
        if (cur != null) {
            lastDrawnLat = cur.getLatitude();
            lastDrawnLng = cur.getLongitude();
        }
    }

    static double[] aheadTargetForRoadTile(double lat, double lng) {
        RouteMatch rm = matchUserToRoutes(lat, lng, currentHeading);
        if (rm != null) {
            double[] ahead = rm.route.pointAtAlong(Math.min(rm.route.totalLengthM, rm.alongM + 450.0));
            if (ahead != null) {
                return ahead;
            }
        } else if (!Float.isNaN(currentHeading) && currentSpeedMs >= 2.0f) {
            return offsetGeo(lat, lng, currentHeading, 450.0);
        }
        return null;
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
        loadCustomIcons(c);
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
        return BlitzerApiClient.lastError;
    }

    static void navigating(final boolean on) {
        if (navigating == on) return;
        MAIN.post(new NavStateRunnable(on));
    }

    static void applyNavigatingState(boolean on) {
        if (navigating == on) return;
        navigating = on;
        Steer.navigation(on);
        if (on && debugNavActive) {
            stopDebugNav();
        }
        invalidateMemoizedLists();
        approaches.clear();
        MapsCameraBridge.flushForNavTransition(on);
        if (!on) {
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
        if (ON) schedulePoll(on && BlitzerApiClient.fetchedAtElapsed == 0L);
        if (on && ON && NAV) {
            rescheduleNavHeartbeat();
            Location cur = lastLocation;
            if (cur != null) {
                OsmRoadMatcher.maybeFetchRoadTileAsync(cur.getLatitude(), cur.getLongitude());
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
        BlitzerApiClient.blitzerRestUntilMs = 0L;
        BlitzerApiClient.failures = 0;
        BlitzerApiClient.retryAtElapsed = 0L;
        BlitzerApiClient.clearSpatialCoverageCache();
        BlitzerApiClient.lastOsmFetchWallMs = 0L;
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
    private static void computeViewportHalfSpans(MapViewport vp, boolean accountForBearing, double[] outHalfLatLng) {
        double worldPx = 256.0 * vp.density * Math.pow(2.0, vp.zoom);
        double degLngPerPx = 360.0 / worldPx;
        double cosLat = Math.max(0.20, Math.cos(Math.toRadians(vp.lat)));
        double degLatPerPx = degLngPerPx * cosLat;
        double effW = vp.widthPx;
        double effH = vp.heightPx;
        if (accountForBearing && vp.bearing != 0f) {
            double rad = Math.toRadians(vp.bearing);
            double absCos = Math.abs(Math.cos(rad)), absSin = Math.abs(Math.sin(rad));
            effW = vp.widthPx * absCos + vp.heightPx * absSin;
            effH = vp.widthPx * absSin + vp.heightPx * absCos;
        }
        outHalfLatLng[0] = Math.max(0.018, Math.min(0.28, (effH * 0.52) * degLatPerPx));
        outHalfLatLng[1] = Math.max(0.025, Math.min(0.32, (effW * 0.52) * degLngPerPx));
    }

    static boolean isViewportRecentlyScanned(ViewGroup decor, long maxAgeMs) {
        if (!ON || BlitzerApiClient.cached.isEmpty()) return false;
        MapViewport vp = readMapViewport(decor);
        double centerLat, centerLng;
        double visHalfLat = BlitzerApiClient.REGIONAL_HALF_LAT;
        double visHalfLng = BlitzerApiClient.REGIONAL_MAX_HALF_LNG;
        if (vp != null) {
            centerLat = vp.lat;
            centerLng = vp.lng;
            double[] spans = new double[2];
            computeViewportHalfSpans(vp, true, spans);
            visHalfLat = spans[0];
            visHalfLng = spans[1];
        } else {
            double[] fb = resolveQueryCoords(false);
            if (fb == null) return false;
            centerLat = fb[0];
            centerLng = fb[1];
        }
        return BlitzerApiClient.isViewportCoveredByCache(centerLat, centerLng, visHalfLat, visHalfLng, maxAgeMs);
    }

    private static void rescheduleTick() {
        MAIN.removeCallbacks(POLL_TICK);
        if (ON && (isAppForeground() || WATCHER)) {
            if (!navigating && watcherSleeping && BlitzerApiClient.fetchedAtElapsed > 0L) {
                return;
            }
            long waitMs;
            if (BlitzerApiClient.fetchedAtElapsed == 0L) {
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
        if (!Double.isNaN(BlitzerApiClient.fetchedLat) && !Double.isNaN(BlitzerApiClient.fetchedLng)
                && !preferMapOnManualRetry) {
            lastCoordSource = "cached";
            return new double[]{BlitzerApiClient.fetchedLat, BlitzerApiClient.fetchedLng};
        }
        if (vp != null) {
            lastCoordSource = "map";
            return new double[]{vp.lat, vp.lng};
        }
        if (!Double.isNaN(spotlightFocusLat) && !Double.isNaN(spotlightFocusLng)) {
            lastCoordSource = "spotlight";
            return new double[]{spotlightFocusLat, spotlightFocusLng};
        }
        if (!Double.isNaN(BlitzerApiClient.fetchedLat) && !Double.isNaN(BlitzerApiClient.fetchedLng)) {
            lastCoordSource = "cached";
            return new double[]{BlitzerApiClient.fetchedLat, BlitzerApiClient.fetchedLng};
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
        if (!force && !navigating && watcherSleeping && BlitzerApiClient.fetchedAtElapsed > 0L) return;

        // Ensure location providers & lastKnownLocation were checked at least once
        if (lastLocation == null && !listening) {
            listen();
        }

        // Only prefer map viewport over GPS on explicit manual retry (force == true && !navigating)
        double[] anchor = resolveQueryCoords(force && !navigating);
        if (anchor == null) return;

        long now = SystemClock.elapsedRealtime();
        if (!force && BlitzerApiClient.retryAtElapsed > now) return;

        if (!force) {
            long ttlMs = navigating ? currentIntervalMs() : BlitzerApiClient.regionalCacheTtlMs();
            if (BlitzerApiClient.isPointCoveredByFreshRegion(anchor[0], anchor[1], ttlMs)) {
                return;
            }
        }

        boolean expired = BlitzerApiClient.fetchedAtElapsed == 0L
                || (now - BlitzerApiClient.fetchedAtElapsed) >= currentIntervalMs();
        boolean drifted = false;
        if (BlitzerApiClient.fetchedAtElapsed > 0L
                && !BlitzerApiClient.isPointCoveredByFreshRegion(anchor[0], anchor[1], BlitzerApiClient.regionalCacheTtlMs())) {
            if (BlitzerApiClient.fetchedHalfLat > 0 && BlitzerApiClient.fetchedHalfLng > 0
                    && !Double.isNaN(BlitzerApiClient.fetchedLat)) {
                double dLat = Math.abs(anchor[0] - BlitzerApiClient.fetchedLat);
                double dLng = Math.abs(anchor[1] - BlitzerApiClient.fetchedLng);
                drifted = dLat > BlitzerApiClient.fetchedHalfLat * 0.75
                        || dLng > BlitzerApiClient.fetchedHalfLng * 0.75;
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
        double visHalfLat = BlitzerApiClient.REGIONAL_HALF_LAT;
        double visHalfLng = BlitzerApiClient.REGIONAL_MAX_HALF_LNG;

        if (vp != null) {
            centerLat = vp.lat;
            centerLng = vp.lng;
            double[] spans = new double[2];
            computeViewportHalfSpans(vp, true, spans);
            visHalfLat = spans[0];
            visHalfLng = spans[1];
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
        lastScannedHalfLat = Math.max(BlitzerApiClient.REGIONAL_HALF_LAT, visHalfLat);
        lastScannedHalfLng = Math.max(BlitzerApiClient.REGIONAL_MAX_HALF_LNG, visHalfLng);
        mapAnchorEpoch++;
        invalidateMemoizedLists();
        SavedOnMap.refreshNow();

        android.util.Log.i("UA", String.format(Locale.ROOT,
                "scanVisibleMap: force=%s center=%.5f,%.5f z=%.2f brg=%.1f tilt=%.1f src=%s cached=%d regions=%d",
                forceNetwork, centerLat, centerLng,
                vp != null ? vp.zoom : -1f, vp != null ? vp.bearing : 0f, vp != null ? vp.tilt : 0f,
                vp != null ? vp.source : "fallback",
                BlitzerApiClient.cached.size(), BlitzerApiClient.coveredRegions.size()));

        // Cap passive/automatic loading when zoomed out too far while keeping all already-loaded pins visible
        boolean routePreview = !navigating && (Steer.sessionOpen() || SavedOnMap.isRouteDrawn());
        float passiveMinZoom = routePreview ? AUTO_LOAD_ROUTE_PREVIEW_MIN_ZOOM : AUTO_LOAD_MIN_ZOOM;
        if (!forceNetwork && vp != null && vp.isLiveCamera && vp.zoom < passiveMinZoom) {
            MobileCameraOverlay.notifyScanCacheHit();
            return;
        }
        // Aggressive spatial cache hit: ONLY skip network on passive/non-manual triggers.
        // Tapping the Radar FAB passes forceNetwork=true so the user always gets a fresh live update!
        if (!forceNetwork && BlitzerApiClient.isViewportCoveredByCache(centerLat, centerLng, visHalfLat, visHalfLng)) {
            MobileCameraOverlay.notifyScanCacheHit();
            return;
        }

        BlitzerApiClient.blitzerRestUntilMs = 0L;
        BlitzerApiClient.retryAtElapsed = 0L;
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

    /**
     * Silently prefetches an uncovered regional tile once the user pans outside cached coverage
     * and rests for >= 1.5s (12s cooldown), so speed traps stay populated wherever the map scrolls.
     * Also keeps native GL map markers anchored to the live viewport when panning inside cached regions.
     */
    static void maybeAutoPrefetchViewport(ViewGroup decor) {
        boolean routePreview = !navigating && (Steer.sessionOpen() || SavedOnMap.isRouteDrawn());
        if (!ON || debugNavActive) return;
        if (!MAP && !WATCHER && !(NAV && (navigating || routePreview))) return;
        long now = SystemClock.elapsedRealtime();
        MapViewport vp = readMapViewportOnly(decor);
        // Stop auto-loading new tiles when zoomed out too far; already-loaded pins remain visible at exact locations.
        float minZoom = routePreview ? AUTO_LOAD_ROUTE_PREVIEW_MIN_ZOOM : AUTO_LOAD_MIN_ZOOM;
        if (vp == null || !vp.isLiveCamera || vp.zoom < minZoom) return;

        if (busy) return;
        if (BATTERY_SAVER && !routePreview) return;
        if (BlitzerApiClient.retryAtElapsed > now || (now - lastAutoPrefetchElapsed) < 12_000L) return;

        double[] spans = new double[2];
        computeViewportHalfSpans(vp, false, spans);
        double visHalfLat = spans[0];
        double visHalfLng = spans[1];

        if (BlitzerApiClient.isViewportCoveredByCache(vp.lat, vp.lng, visHalfLat, visHalfLng)) {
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
        lastScannedHalfLat = Math.max(BlitzerApiClient.REGIONAL_HALF_LAT, visHalfLat);
        lastScannedHalfLng = Math.max(BlitzerApiClient.REGIONAL_MAX_HALF_LNG, visHalfLng);
        mapAnchorEpoch++;
        busy = true;
        pendingForcePoll = false;
        NET.execute(new ViewportScanTask(vp.lat, vp.lng, visHalfLat, visHalfLng));
    }

    static List<MobileCamera> spotlightCameras(MapViewport vp) {
        if (!ON) return Collections.emptyList();
        double refLat = vp != null ? vp.lat : (!Double.isNaN(BlitzerApiClient.fetchedLat) ? BlitzerApiClient.fetchedLat : 0.0);
        double refLng = vp != null ? vp.lng : (!Double.isNaN(BlitzerApiClient.fetchedLng) ? BlitzerApiClient.fetchedLng : 0.0);
        List<MobileCamera> base = BlitzerApiClient.cached;
        List<WazeAlerts.Alert> waze = WazeAlerts.activeAlertsSnapshot();
        long qLat = Math.round(refLat * 8.0);
        long qLng = Math.round(refLng * 8.0);
        String key = System.identityHashCode(base) + ":" + MIN_CONFIRMS_IDX + ":"
                + (FILTER_REDLIGHT ? 1 : 0) + ":" + (POLICE ? 1 : 0) + ":" + SOURCE_MODE + ":"
                + (waze != null ? waze.size() : 0) + ":" + qLat + ":" + qLng;
        if (key.equals(memoizedSpotlightKey)) {
            return memoizedSpotlightCams;
        }

        List<MobileCamera> snap = BlitzerApiClient.withLiveExternalSources(base, refLat, refLng);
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

    // ---- live Google Maps camera reader (delegated to MapsCameraBridge) -----------------

    static MapViewport readMapViewportOnly(ViewGroup decor) {
        return MapsCameraBridge.readMapViewportOnly(decor);
    }

    static MapViewport readMapViewport(ViewGroup decor) {
        return MapsCameraBridge.readMapViewport(decor);
    }

    private static boolean isValidNonZeroLatLng(double lat, double lng) {
        return MapsCameraBridge.isValidNonZeroLatLng(lat, lng);
    }

    static void refreshMapIfNeeded(boolean nav) {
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
    static boolean hasAnyActiveMapCameras() {
        if (!ON) return false;
        if (!memoizedMapCameras.isEmpty()) return true;
        if (!hasScannedInSession && !MAP && !WATCHER && !navigating && !debugNavActive) {
            return false;
        }
        return !activeMapCameras().isEmpty();
    }

    static List<MobileCamera> activeMapCameras() {
        if (!ON) return Collections.emptyList();
        mapItems();
        return memoizedMapCameras;
    }

    static List<Object> mapItems() {
        if (!ON) {
            memoizedMapCameras = Collections.emptyList();
            memoizedMapItems = Collections.emptyList();
            memoizedMapItemsKey = "";
            return Collections.emptyList();
        }
        boolean nonDrivingNav = navigating && !debugNavActive && Steer.isNonDrivingNavSuppressed();
        boolean nav = (navigating && !nonDrivingNav) || debugNavActive;
        boolean routePreview = !nav && !nonDrivingNav && (Steer.sessionOpen() || SavedOnMap.isRouteDrawn());
        if (nav && !NAV && !MAP) return Collections.emptyList();
        if (!nav && !MAP && !WATCHER && !hasScannedInSession && !(routePreview && NAV)) return Collections.emptyList();

        double anchorLat = !Double.isNaN(MapsCameraBridge.lastLiveCamLat) && !Double.isNaN(MapsCameraBridge.lastLiveCamLng)
                ? MapsCameraBridge.lastLiveCamLat
                : (!Double.isNaN(spotlightFocusLat) ? spotlightFocusLat
                        : (!Double.isNaN(BlitzerApiClient.fetchedLat) ? BlitzerApiClient.fetchedLat
                                : (lastLocation != null ? lastLocation.getLatitude() : 0.0)));
        double anchorLng = !Double.isNaN(MapsCameraBridge.lastLiveCamLat) && !Double.isNaN(MapsCameraBridge.lastLiveCamLng)
                ? MapsCameraBridge.lastLiveCamLng
                : (!Double.isNaN(spotlightFocusLng) ? spotlightFocusLng
                        : (!Double.isNaN(BlitzerApiClient.fetchedLng) ? BlitzerApiClient.fetchedLng
                                : (lastLocation != null ? lastLocation.getLongitude() : 0.0)));
        if (debugNavActive) {
            anchorLat = !Double.isNaN(debugUserLat) ? debugUserLat : debugStartLat;
            anchorLng = !Double.isNaN(debugUserLng) ? debugUserLng : debugStartLng;
        } else if ((nav || WATCHER) && lastLocation != null) {
            anchorLat = lastLocation.getLatitude();
            anchorLng = lastLocation.getLongitude();
        } else if (routePreview && !Double.isNaN(MapsCameraBridge.lastLiveCamLat) && !Double.isNaN(MapsCameraBridge.lastLiveCamLng)) {
            anchorLat = MapsCameraBridge.lastLiveCamLat;
            anchorLng = MapsCameraBridge.lastLiveCamLng;
        }
        // Only nav/routePreview depends on camera anchor; browsing keeps all loaded pins visible at exact coords
        // without rebuilding or dropping pins as the user pans or zooms.
        long qAnchorLat = nav ? Math.round(anchorLat * 320.0) : (routePreview ? Math.round(anchorLat * 16.0) : 0L);
        long qAnchorLng = nav ? Math.round(anchorLng * 320.0) : (routePreview ? Math.round(anchorLng * 16.0) : 0L);
        long qNavAlong = nav ? Math.round(lockedRouteAlongM / 250.0) : 0L;
        int navRouteState = (nav || routePreview) ? (candidateRoutes.size() * 31 + lockedRouteIdx) : 0;
        MobileCamera wWake = !nav ? activeWatcherWakeCam() : null;
        String alertId = nav ? activeNavAlertCamId : (wWake != null ? wWake.id : "");
        String dbgPrimId = (debugNavActive && debugPrimaryCam != null) ? debugPrimaryCam.id : "";
        List<WazeAlerts.Alert> waze = WazeAlerts.activeAlertsSnapshot();
        String key = System.identityHashCode(BlitzerApiClient.cached)
                + ":" + System.identityHashCode(OsmRoadMatcher.cachedRoadTile)
                + ":" + (nav ? 1 : 0) + ":" + (routePreview ? 1 : 0) + ":" + (debugNavActive ? 1 : 0) + ":" + (WATCHER ? 1 : 0) + ":"
                + (MAP ? 1 : 0) + ":" + (hasScannedInSession ? 1 : 0) + ":" + MIN_CONFIRMS_IDX + ":" + mapAnchorEpoch + ":"
                + (FILTER_REDLIGHT ? 1 : 0) + ":" + (POLICE ? 1 : 0) + ":" + SOURCE_MODE + ":"
                + RENDER_MODE + ":" + MARKER_SIZE + ":" + ICON_STYLE + ":" + ICON_OVERRIDE_GEN + ":"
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
            String listEmoji = emoji(cam.kind);
            String listModeKey = "ungoogled:mobile:v3:" + iconStyle + ":" + cam.kind + ":"
                    + Integer.toHexString(listEmoji.hashCode());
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
            case KIND_TRAILER: return I18n.tr("Trailer", "Anh\u00E4nger");
            case KIND_MOBILE_REDLIGHT: return I18n.tr("Red light", "Ampel");
            case KIND_MOBILE_DISTANCE: return I18n.tr("Distance", "Abstand");
            case KIND_POLICE: return I18n.tr("Police", "Polizei");
            case KIND_FIXED_SPEED: return I18n.tr("Fixed cam", "Fest");
            default: return I18n.tr("Mobile cam", "Mobil");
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
            return (isAlertPin || onRoute) ? (full + I18n.tr(" · ON ROUTE", " · AUF ROUTE")) : full;
        }
        // MARKER_SIZE_STANDARD: ultra-scannable speed limit front-and-center
        if (!speedNum.isEmpty()) {
            if (cam.kind == KIND_MOBILE_REDLIGHT) {
                return speedNum + I18n.tr(" · Red light", " · Ampel");
            } else if (cam.kind == KIND_TRAILER) {
                return speedNum + I18n.tr(" · Trailer", " · Anh\u00E4nger");
            } else if (cam.kind == KIND_MOBILE_DISTANCE) {
                return speedNum + I18n.tr(" · Distance", " · Abstand");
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
            } else if (!Double.isNaN(MapsCameraBridge.lastLiveCamLat) && !Double.isNaN(MapsCameraBridge.lastLiveCamLng)) {
                refLat = MapsCameraBridge.lastLiveCamLat;
                refLng = MapsCameraBridge.lastLiveCamLng;
            } else if (!Double.isNaN(BlitzerApiClient.fetchedLat)) {
                refLat = BlitzerApiClient.fetchedLat;
                refLng = BlitzerApiClient.fetchedLng;
            }
        } else {
            boolean routePreview = Steer.sessionOpen() || SavedOnMap.isRouteDrawn();
            if (routePreview && !Double.isNaN(MapsCameraBridge.lastLiveCamLat) && !Double.isNaN(MapsCameraBridge.lastLiveCamLng)) {
                refLat = MapsCameraBridge.lastLiveCamLat;
                refLng = MapsCameraBridge.lastLiveCamLng;
            } else if (WATCHER && lastLocation != null) {
                refLat = lastLocation.getLatitude();
                refLng = lastLocation.getLongitude();
            } else if (!Double.isNaN(MapsCameraBridge.lastLiveCamLat) && !Double.isNaN(MapsCameraBridge.lastLiveCamLng)) {
                refLat = MapsCameraBridge.lastLiveCamLat;
                refLng = MapsCameraBridge.lastLiveCamLng;
            } else if (!Double.isNaN(spotlightFocusLat) && !Double.isNaN(spotlightFocusLng)) {
                refLat = spotlightFocusLat;
                refLng = spotlightFocusLng;
            } else if (!Double.isNaN(BlitzerApiClient.fetchedLat) && !Double.isNaN(BlitzerApiClient.fetchedLng)) {
                refLat = BlitzerApiClient.fetchedLat;
                refLng = BlitzerApiClient.fetchedLng;
            } else if (lastLocation != null) {
                refLat = lastLocation.getLatitude();
                refLng = lastLocation.getLongitude();
            }
        }

        List<MobileCamera> source = debugNavActive
                ? getDebugEvaluationSnapshot(refLat, refLng)
                : BlitzerApiClient.withLiveExternalSources(BlitzerApiClient.cached, refLat, refLng);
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
                Collections.sort(onRouteCams, CameraIdComparator.INSTANCE);
                Collections.sort(offRouteCams, CameraIdComparator.INSTANCE);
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
            // Stable ID ordering keeps every loaded pin visible at its exact location across all zooms and pans.
            Collections.sort(candidates, CameraIdComparator.INSTANCE);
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
        Collections.sort(nearbyFallback, new BlitzerApiClient.DistanceSqComparator(lat, lng));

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
            double drivenHeading = OsmRoadMatcher.computeSmoothedDrivenHeading(lat, lng, currentSpeedMs, currentHeading,
                    OsmRoadMatcher.snapshotRecentDriveTrack(SystemClock.elapsedRealtime()));
            List<RouteGeometry> sharedAlts = collectSharedAltRoutes(rm, lat, lng, drivenHeading);
            if (sharedAlts != null && alongOut[0] > 350.0 && !isPointOnAllRoutes(sharedAlts, camLat, camLng, 26.0)) {
                return false;
            }
            return true;
        }
        // If we have Google route polylines but driver momentarily drifted / is rerouting, suppress off-route pins
        if (!candidateRoutes.isEmpty()) return false;

        // No Google route polylines at all: tight forward corridor only (never a 360° radius)
        double drivenHeading = OsmRoadMatcher.computeSmoothedDrivenHeading(lat, lng, currentSpeedMs, currentHeading,
                OsmRoadMatcher.snapshotRecentDriveTrack(SystemClock.elapsedRealtime()));
        double effHdg = !Double.isNaN(drivenHeading) ? drivenHeading
                : (!Float.isNaN(currentHeading) ? (double) currentHeading : Double.NaN);
        if (Double.isNaN(effHdg)) return false;
        double d = distMeters(lat, lng, camLat, camLng);
        if (d < 5.0 || d > Math.min(550.0, maxAheadM)) return false;
        double off = angleDiff(bearingDeg(lat, lng, camLat, camLng), effHdg);
        if (off > 14.0) return false;
        double lateralM = d * Math.sin(Math.toRadians(off));
        if (lateralM > (exactFixed ? 15.0 : 20.0)) return false;
        return !OsmRoadMatcher.isTrapConflictingWithRouteDirection(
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
    static boolean isCornerVertexOvershoot(RouteGeometry rg, RouteProjection proj,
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
    static boolean projectPointOnRouteStrict(RouteGeometry rg, double userAlongM,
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
        if (OsmRoadMatcher.isTrapConflictingWithRouteDirection(
                camLat, camLng, projPt[0], projPt[1], segBrg, proj.crossTrackM, exactFixed, camStreet)) {
            return false;
        }

        if (outAlongAhead != null && outAlongAhead.length > 0) {
            outAlongAhead[0] = Math.max(0.0, proj.alongM - userAlongM);
        }
        return true;
    }

    static List<NavRoadMarker> selectRelevantNavMarkers(List<MobileCamera> source,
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
        double drivenHeading = OsmRoadMatcher.computeSmoothedDrivenHeading(lat, lng, currentSpeedMs, heading,
                OsmRoadMatcher.snapshotRecentDriveTrack(SystemClock.elapsedRealtime()));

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
            OsmRoadMatcher.RoadTile tile = OsmRoadMatcher.cachedRoadTile;
            boolean usedGraph = false;
            if (!Double.isNaN(effHdg) && tile != null && !tile.ways.isEmpty()
                    && distMeters(lat, lng, tile.centerLat, tile.centerLng) <= 2_400.0) {
                OsmRoadMatcher.DriverWayLock lock = OsmRoadMatcher.lockDriverOntoRoadWay(tile, lat, lng, effHdg,
                        OsmRoadMatcher.snapshotRecentDriveTrack(SystemClock.elapsedRealtime()));
                if (lock != null) {
                    usedGraph = true;
                    List<OsmRoadMatcher.RoadMatchedCandidate> graphMatches = new ArrayList<>();
                    OsmRoadMatcher.collectTrapsAlongRoadGraph(tile, lock, Math.min(1_400.0, maxRouteLookaheadM), filtered, graphMatches);
                    for (int i = 0; i < graphMatches.size(); i++) {
                        OsmRoadMatcher.RoadMatchedCandidate rmC = graphMatches.get(i);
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
                            && !OsmRoadMatcher.isTrapConflictingWithRouteDirection(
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

    static RouteMatch matchUserToRoutes(double lat, double lng, float heading) {
        List<RouteGeometry> routes = candidateRoutes;
        if (routes.isEmpty()) return null;

        double cosLat = Math.cos(Math.toRadians(lat));
        List<OsmRoadMatcher.TrackFix> track = OsmRoadMatcher.snapshotRecentDriveTrack(SystemClock.elapsedRealtime());
        double effHeading = OsmRoadMatcher.computeSmoothedDrivenHeading(lat, lng, currentSpeedMs, heading, track);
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
                        OsmRoadMatcher.TrackFix tf = track.get(k);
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

    static void evaluateNavigationWarning(Location l, float speedMs, float headingDeg) {
        if (l == null || !ON || !NAV || (!navigating && !debugNavActive)) return;
        if (!debugNavActive && Steer.isNonDrivingNavSuppressed()) {
            if (activeWarnCam != null) resetActiveNavAlert();
            return;
        }
        long now = SystemClock.elapsedRealtime();
        double lat = l.getLatitude(), lng = l.getLongitude();
        if (!debugNavActive && (speedMs >= 1.5f || OsmRoadMatcher.lastRoadTileAttemptElapsed == 0L
                || (now - OsmRoadMatcher.lastRoadTileAttemptElapsed) >= 15_000L)) {
            OsmRoadMatcher.maybeFetchRoadTileAsync(lat, lng);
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

        List<OsmRoadMatcher.TrackFix> track = OsmRoadMatcher.snapshotRecentDriveTrack(now);
        double drivenHeading = OsmRoadMatcher.computeSmoothedDrivenHeading(lat, lng, speedMs, headingDeg, track);
        if (rm == null && Double.isNaN(drivenHeading)) return;

        double reachM = Math.max(650.0, Math.min(1500.0, speedMs * 32.0));

        MobileCamera bestCam = null;
        double bestAlertDistM = Double.MAX_VALUE;
        boolean bestOnRoute = false;
        String bestReason = "ON ROUTE";

        // Identify any alternative candidate routes that currently share our trunk before an upcoming fork
        List<RouteGeometry> sharedAltRoutes = collectSharedAltRoutes(rm, lat, lng, drivenHeading);

        List<MobileCamera> snapshot = debugNavActive
                ? getDebugEvaluationSnapshot(lat, lng)
                : BlitzerApiClient.withLiveExternalSources(BlitzerApiClient.cached, lat, lng);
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
            OsmRoadMatcher.RoadTile tile = OsmRoadMatcher.cachedRoadTile;
            boolean usedGraph = false;
            if (tile != null && !tile.ways.isEmpty()
                    && distMeters(lat, lng, tile.centerLat, tile.centerLng) <= 2_400.0) {
                OsmRoadMatcher.DriverWayLock lock = OsmRoadMatcher.lockDriverOntoRoadWay(tile, lat, lng, drivenHeading, track);
                if (lock != null) {
                    usedGraph = true;
                    OsmRoadMatcher.RoadMatchedCandidate matched = OsmRoadMatcher.findClosestTrapAlongRoadGraph(
                            tile, lock, Math.min(reachM, 900.0), fallbackCandidates);
                    if (matched != null) {
                        bestCam = matched.cam;
                        bestAlertDistM = matched.roadDistM;
                        bestOnRoute = false;
                        bestReason = OsmRoadMatcher.formatMatchedRoadReason(lock.way);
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
                    if (OsmRoadMatcher.isTrapConflictingWithRouteDirection(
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
            if (debugNavActive && AA_ALERTS) {
                Context app = Shapes.appContext();
                if (app != null) {
                    try {
                        MobileWatcherService.postAaAlert(app, bestCam, bestAlertDistM, bestReason);
                    } catch (Throwable ignored) {}
                }
            }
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
                    routeConflict = OsmRoadMatcher.isTrapConflictingWithRouteDirection(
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
                if ((isGoogleReportingOffRoute() || (activeWarnOnRouteLock && !candidateRoutes.isEmpty() && routeLostStreak >= 2))
                        && diff > 45.0 && directDist > 40.0) {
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

    static void resetActiveNavAlert() {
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
        return activeWarnRailScaleM;
    }

    static float getCurrentNavSpeedMs() {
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
        if (!ON || !NAV || !navigating || maxCount <= 0 || Steer.isNonDrivingNavSuppressed()) {
            return Collections.emptyList();
        }

        List<NavRoadMarker> routeMarkers = collectNavMarkers(maxCount, true);
        double refLat, refLng;
        if (vp != null && isValidNonZeroLatLng(vp.lat, vp.lng)) {
            refLat = vp.lat;
            refLng = vp.lng;
        } else if (lastLocation != null) {
            refLat = lastLocation.getLatitude();
            refLng = lastLocation.getLongitude();
        } else if (!Double.isNaN(MapsCameraBridge.lastLiveCamLat) && !Double.isNaN(MapsCameraBridge.lastLiveCamLng)) {
            refLat = MapsCameraBridge.lastLiveCamLat;
            refLng = MapsCameraBridge.lastLiveCamLng;
        } else if (!Double.isNaN(BlitzerApiClient.fetchedLat) && !Double.isNaN(BlitzerApiClient.fetchedLng)) {
            refLat = BlitzerApiClient.fetchedLat;
            refLng = BlitzerApiClient.fetchedLng;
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

        List<MobileCamera> snap = BlitzerApiClient.withLiveExternalSources(BlitzerApiClient.cached, refLat, refLng);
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
        if (!ON || navigating || debugNavActive || maxCount <= 0) return Collections.emptyList();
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
        } else if (!Double.isNaN(BlitzerApiClient.fetchedLat) && !Double.isNaN(BlitzerApiClient.fetchedLng)) {
            refLat = BlitzerApiClient.fetchedLat;
            refLng = BlitzerApiClient.fetchedLng;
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
        List<MobileCamera> snap = BlitzerApiClient.withLiveExternalSources(BlitzerApiClient.cached, refLat, refLng);
        int minConfs = CONFIRM_THRESHOLDS[MIN_CONFIRMS_IDX];
        List<NavRoadMarker> ranked = new ArrayList<>(Math.min(maxCount + 8, snap.size() + 1));
        String wakeId = wakeCam != null ? wakeCam.id : "";
        boolean addedWake = false;

        if (wakeCam != null && !routePreview) {
            double wd = distMeters(userLat, userLng, wakeCam.lat, wakeCam.lng);
            ranked.add(new NavRoadMarker(wakeCam, wd, true, true));
            addedWake = true;
        }

        // Keep every loaded pin eligible across zoom changes so markers never pop in or out while zooming.
        for (int i = 0; i < snap.size(); i++) {
            MobileCamera cam = snap.get(i);
            if (addedWake && wakeId.equals(cam.id)) continue;
            if (!passesTypeAndConfirmFilter(cam, minConfs, FILTER_REDLIGHT, POLICE)) continue;
            double dVp = distMeters(refLat, refLng, cam.lat, cam.lng);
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
                || Steer.isNonDrivingNavSuppressed()) return Collections.emptyList();
        Location l = lastLocation;
        double lat, lng;
        if (l != null) {
            lat = l.getLatitude();
            lng = l.getLongitude();
        } else if (!Double.isNaN(MapsCameraBridge.lastLiveCamLat) && !Double.isNaN(MapsCameraBridge.lastLiveCamLng)) {
            lat = MapsCameraBridge.lastLiveCamLat;
            lng = MapsCameraBridge.lastLiveCamLng;
        } else if (!Double.isNaN(BlitzerApiClient.fetchedLat) && !Double.isNaN(BlitzerApiClient.fetchedLng)) {
            lat = BlitzerApiClient.fetchedLat;
            lng = BlitzerApiClient.fetchedLng;
        } else {
            return Collections.emptyList();
        }
        int minConfs = CONFIRM_THRESHOLDS[MIN_CONFIRMS_IDX];
        RouteMatch rm = matchUserToRoutes(lat, lng, currentHeading);
        List<MobileCamera> snapshot = BlitzerApiClient.withLiveExternalSources(BlitzerApiClient.cached, lat, lng);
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

    static boolean isDebugFreeSteer() {
        return debugFreeSteer;
    }

    static boolean isDebugUsingLiveTraps() {
        return debugUsingLiveTraps;
    }

    static double debugUserLat() {
        return debugUserLat;
    }

    static double debugUserLng() {
        return debugUserLng;
    }

    static float debugHeadingDeg() {
        return debugHeadingDeg;
    }

    static float debugSpeedKmh() {
        return debugSpeedKmh;
    }

    static RouteGeometry debugRouteGeometry() {
        return debugRoute;
    }

    static int minConfirmThreshold() {
        return CONFIRM_THRESHOLDS[MIN_CONFIRMS_IDX];
    }

    static List<MobileCamera> getDebugEvaluationSnapshot(double refLat, double refLng) {
        if (!debugNavActive) {
            return BlitzerApiClient.withLiveExternalSources(BlitzerApiClient.cached, refLat, refLng);
        }
        List<MobileCamera> demo = debugDemoCams;
        if (!debugUsingLiveTraps && !demo.isEmpty()) {
            return demo;
        }
        List<MobileCamera> live = BlitzerApiClient.withLiveExternalSources(BlitzerApiClient.cached, refLat, refLng);
        if (demo.isEmpty()) return live;
        List<MobileCamera> merged = new ArrayList<>(live.size() + demo.size());
        merged.addAll(demo);
        merged.addAll(live);
        return merged;
    }

    private static void saveRealStateForDebug() {
        if (debugStateSaved) return;
        debugStateSaved = true;
        savedRealCandidateRoutes = candidateRoutes;
        savedRealRoutesFromSession = candidateRoutesFromSession;
        savedRealLockedRouteIdx = lockedRouteIdx;
        savedRealLockedRouteAlongM = lockedRouteAlongM;
        savedRealRouteLostStreak = routeLostStreak;
        savedRealLastLocation = lastLocation;
        savedRealCurrentHeading = currentHeading;
        savedRealCurrentSpeedMs = currentSpeedMs;
        savedRealApproaches = new HashMap<>(approaches);
        savedRealAudioAlerted = new HashMap<>(audioAlerted);
    }

    private static void restoreRealStateAfterDebug() {
        if (!debugStateSaved) return;
        debugStateSaved = false;
        candidateRoutes = savedRealCandidateRoutes;
        candidateRoutesFromSession = savedRealRoutesFromSession;
        lockedRouteIdx = savedRealLockedRouteIdx;
        lockedRouteAlongM = savedRealLockedRouteAlongM;
        routeLostStreak = savedRealRouteLostStreak;
        lastLocation = savedRealLastLocation;
        currentHeading = savedRealCurrentHeading;
        currentSpeedMs = savedRealCurrentSpeedMs;
        approaches.clear();
        if (savedRealApproaches != null) {
            approaches.putAll(savedRealApproaches);
            savedRealApproaches = null;
        }
        audioAlerted.clear();
        if (savedRealAudioAlerted != null) {
            audioAlerted.putAll(savedRealAudioAlerted);
            savedRealAudioAlerted = null;
        }
    }

    static void startDebugNav(ViewGroup decor) {
        if (navigating) return;
        MapViewport vp = readMapViewport(decor);
        double anchorLat = vp != null ? vp.lat : (lastLocation != null ? lastLocation.getLatitude() : 52.52000);
        double anchorLng = vp != null ? vp.lng : (lastLocation != null ? lastLocation.getLongitude() : 13.40500);
        float initHeading = vp != null ? vp.bearing : 0f;
        startDebugNavAt(anchorLat, anchorLng, initHeading);
    }

    static void startDebugNavAt(double anchorLat, double anchorLng, float initHeading) {
        if (navigating) return;
        saveRealStateForDebug();
        debugStartLat = anchorLat;
        debugStartLng = anchorLng;
        debugHeadingDeg = ((initHeading % 360f) + 360f) % 360f;
        debugSpeedKmh = 72f;
        debugNavPaused = false;
        debugFreeSteer = false;
        debugNextJumpIdx = 0;
        debugNavStartedElapsed = SystemClock.elapsedRealtime();
        debugNavActive = true;
        rebuildDebugNavScenario();
        invalidateAndRefreshMapPins();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    static void stopDebugNav() {
        if (!debugNavActive && !pendingStartDebugNav) return;
        pendingStartDebugNav = false;
        debugNavActive = false;
        debugNavPaused = false;
        debugFreeSteer = false;
        debugNavStartedElapsed = 0L;
        debugRoute = null;
        debugDemoCams = Collections.emptyList();
        debugRouteTraps = Collections.emptyList();
        debugPrimaryCam = null;
        debugSecondaryCam = null;
        resetActiveNavAlert();
        restoreRealStateAfterDebug();
        invalidateAndRefreshMapPins();
        MobileCameraOverlay.onExitedDebugNavigation();
    }

    static void restartDebugNav() {
        if (!debugNavActive) return;
        debugNavPaused = false;
        debugFreeSteer = false;
        debugAlongM = 0.0;
        debugNextJumpIdx = 0;
        approaches.clear();
        audioAlerted.clear();
        resetActiveNavAlert();
        if (debugRoute != null) {
            candidateRoutes = Collections.singletonList(debugRoute);
            candidateRoutesFromSession = true;
        }
        lockedRouteIdx = debugRoute != null ? 0 : -1;
        lockedRouteAlongM = 0.0;
        routeLostStreak = 0;
        debugLastStepMs = SystemClock.elapsedRealtime();
        debugLastEvalMs = 0L;
        syncDebugCarFromRoute();
        evaluateDebugStepNow();
        invalidateAndRefreshMapPins();
    }

    static void toggleDebugNavPause() {
        if (!debugNavActive) return;
        debugNavPaused = !debugNavPaused;
        debugLastStepMs = SystemClock.elapsedRealtime();
        MobileCameraOverlay.onSettingsOrStateChanged();
    }

    static void toggleDebugFreeSteer() {
        if (!debugNavActive) return;
        debugFreeSteer = !debugFreeSteer;
        debugLastStepMs = SystemClock.elapsedRealtime();
        debugLastEvalMs = 0L;
        if (debugFreeSteer) {
            candidateRoutes = Collections.emptyList();
            lockedRouteIdx = -1;
            lockedRouteAlongM = 0.0;
            routeLostStreak = 0;
        } else if (debugRoute != null) {
            candidateRoutes = Collections.singletonList(debugRoute);
            candidateRoutesFromSession = true;
            RouteMatch rm = matchUserToRoutes(debugUserLat, debugUserLng, debugHeadingDeg);
            if (rm != null) {
                debugAlongM = rm.alongM;
            } else {
                syncDebugCarFromRoute();
            }
        }
        evaluateDebugStepNow();
        invalidateAndRefreshMapPins();
    }

    static void steerDebugNav(float deltaDeg) {
        if (!debugNavActive) return;
        if (!debugFreeSteer) {
            debugFreeSteer = true;
            candidateRoutes = Collections.emptyList();
            lockedRouteIdx = -1;
            lockedRouteAlongM = 0.0;
            routeLostStreak = 0;
        }
        debugHeadingDeg = ((debugHeadingDeg + deltaDeg) % 360f + 360f) % 360f;
        debugLastEvalMs = 0L;
        evaluateDebugStepNow();
    }

    static void adjustDebugNavSpeed(float deltaKmh) {
        debugSpeedKmh = Math.max(30f, Math.min(180f, debugSpeedKmh + deltaKmh));
    }

    static void cycleDebugNavScenario() {
        if (!debugNavActive) return;
        debugNavScenarioIdx = (debugNavScenarioIdx + 1) & 1;
        debugFreeSteer = false;
        rebuildDebugNavScenario();
        invalidateAndRefreshMapPins();
    }

    static void jumpToNextDebugTrap() {
        if (!debugNavActive || debugRoute == null || debugRouteTraps.isEmpty()) return;
        int idx = debugNextJumpIdx % debugRouteTraps.size();
        debugNextJumpIdx = (idx + 1) % debugRouteTraps.size();
        MobileCamera target = debugRouteTraps.get(idx);
        RouteProjection proj = debugRoute.projectAhead(target.lat, target.lng, 0.0, debugRoute.totalLengthM);
        if (proj != null) {
            double jumpAlong = proj.alongM - 560.0;
            if (jumpAlong < 0.0) jumpAlong += debugRoute.totalLengthM;
            debugAlongM = jumpAlong % debugRoute.totalLengthM;
        }
        debugFreeSteer = false;
        debugNavPaused = false;
        candidateRoutes = Collections.singletonList(debugRoute);
        candidateRoutesFromSession = true;
        lockedRouteIdx = 0;
        lockedRouteAlongM = debugAlongM;
        routeLostStreak = 0;
        approaches.clear();
        audioAlerted.remove(target.id);
        resetActiveNavAlert();
        debugLastStepMs = SystemClock.elapsedRealtime();
        debugLastEvalMs = 0L;
        syncDebugCarFromRoute();
        evaluateDebugStepNow();
        invalidateAndRefreshMapPins();
    }

    private static void rebuildDebugNavScenario() {
        long nowWall = System.currentTimeMillis();
        double originLat = !Double.isNaN(debugStartLat) ? debugStartLat : 52.52000;
        double originLng = !Double.isNaN(debugStartLng) ? debugStartLng : 13.40500;
        debugStartLat = originLat;
        debugStartLng = originLng;

        approaches.clear();
        audioAlerted.clear();
        resetActiveNavAlert();

        List<MobileCamera> livePicked = new ArrayList<>(3);
        if (debugNavScenarioIdx == 0) {
            List<MobileCamera> allLive = BlitzerApiClient.withLiveExternalSources(
                    BlitzerApiClient.cached, originLat, originLng);
            for (int i = 0; i < allLive.size(); i++) {
                MobileCamera c = allLive.get(i);
                double d = distMeters(originLat, originLng, c.lat, c.lng);
                if (d < 80.0 || d > 8_000.0) continue;
                livePicked.add(c);
            }
            if (livePicked.size() > 1) {
                for (int i = 0; i < livePicked.size() - 1; i++) {
                    for (int j = i + 1; j < livePicked.size(); j++) {
                        double di = distMeters(originLat, originLng, livePicked.get(i).lat, livePicked.get(i).lng);
                        double dj = distMeters(originLat, originLng, livePicked.get(j).lat, livePicked.get(j).lng);
                        if (dj < di) {
                            MobileCamera tmp = livePicked.get(i);
                            livePicked.set(i, livePicked.get(j));
                            livePicked.set(j, tmp);
                        }
                    }
                }
            }
            if (livePicked.size() > 3) {
                livePicked = new ArrayList<>(livePicked.subList(0, 3));
            }
        }

        if (!livePicked.isEmpty()) {
            debugUsingLiveTraps = true;
            debugDemoCams = Collections.emptyList();
            debugRouteTraps = livePicked;

            // Build a smooth route starting 620 m before the first live trap and extending 220 m past the last
            MobileCamera first = livePicked.get(0);
            double approachBrg = bearingDeg(originLat, originLng, first.lat, first.lng);
            double[] leadStart = offsetGeo(first.lat, first.lng, (approachBrg + 180.0) % 360.0, 620.0);
            MobileCamera last = livePicked.get(livePicked.size() - 1);
            double exitBrg = livePicked.size() >= 2
                    ? bearingDeg(livePicked.get(livePicked.size() - 2).lat, livePicked.get(livePicked.size() - 2).lng, last.lat, last.lng)
                    : approachBrg;
            double[] exitPt = offsetGeo(last.lat, last.lng, exitBrg, 240.0);

            int wpCount = 2 + livePicked.size();
            double[] pts = new double[wpCount * 2];
            pts[0] = leadStart[0];
            pts[1] = leadStart[1];
            for (int i = 0; i < livePicked.size(); i++) {
                pts[(i + 1) * 2] = livePicked.get(i).lat;
                pts[(i + 1) * 2 + 1] = livePicked.get(i).lng;
            }
            pts[(wpCount - 1) * 2] = exitPt[0];
            pts[(wpCount - 1) * 2 + 1] = exitPt[1];
            debugRoute = RouteGeometry.fromPolyline(pts);
            debugPrimaryCam = livePicked.get(0);
            debugSecondaryCam = livePicked.size() > 1 ? livePicked.get(1) : null;
        } else {
            // Mixed demo rectangular circuit with 90° turns + 4 trap types + 1 off-route decoy (48 m aside)
            debugUsingLiveTraps = false;
            double brg0 = debugHeadingDeg;
            double[] c0 = offsetGeo(originLat, originLng, brg0, 0.0);
            double[] c1 = offsetGeo(c0[0], c0[1], brg0, 860.0);
            double[] c2 = offsetGeo(c1[0], c1[1], (brg0 + 90.0) % 360.0, 740.0);
            double[] c3 = offsetGeo(c2[0], c2[1], (brg0 + 180.0) % 360.0, 860.0);
            double[] pts = new double[]{
                    c0[0], c0[1],
                    c1[0], c1[1],
                    c2[0], c2[1],
                    c3[0], c3[1],
                    c0[0], c0[1]
            };
            debugRoute = RouteGeometry.fromPolyline(pts);

            double[] pMobile = offsetGeo(c0[0], c0[1], brg0, 560.0);
            double[] pDecoyBase = offsetGeo(c0[0], c0[1], brg0, 340.0);
            double[] pDecoy = offsetGeo(pDecoyBase[0], pDecoyBase[1], (brg0 + 90.0) % 360.0, 48.0);
            double[] pTrailer = offsetGeo(c1[0], c1[1], (brg0 + 90.0) % 360.0, 430.0);
            double[] pFixed = offsetGeo(c2[0], c2[1], (brg0 + 180.0) % 360.0, 460.0);
            double[] pRedlight = offsetGeo(c3[0], c3[1], (brg0 + 270.0) % 360.0, 410.0);

            MobileCamera mCam = new MobileCamera("debug:mobile", pMobile[0], pMobile[1],
                    KIND_MOBILE_SPEED, "50 km/h", 50, "Test Hauptstra\u00DFe", 4,
                    nowWall - 6 * 60_000L, nowWall - 2 * 60_000L, "Simulation", ORIGIN_BLITZER, nowWall);
            MobileCamera dCam = new MobileCamera("debug:decoy", pDecoy[0], pDecoy[1],
                    KIND_MOBILE_SPEED, "30 km/h", 30, I18n.tr("Off-route side street", "Nebenstra\u00DFe (abseits)"), 3,
                    nowWall - 9 * 60_000L, nowWall - 3 * 60_000L, "Simulation", ORIGIN_BLITZER, nowWall);
            MobileCamera tCam = new MobileCamera("debug:trailer", pTrailer[0], pTrailer[1],
                    KIND_TRAILER, "70 km/h", 70, "Test Ringstra\u00DFe", 9,
                    nowWall - 18 * 60_000L, nowWall - 4 * 60_000L, "Simulation", ORIGIN_BLITZER, nowWall);
            MobileCamera fCam = new MobileCamera("debug:fixed", pFixed[0], pFixed[1],
                    KIND_FIXED_SPEED, "100 km/h", 100, "Test A100", 12,
                    nowWall - 60 * 60_000L, nowWall - 10 * 60_000L, "Simulation", ORIGIN_BLITZER, nowWall);
            MobileCamera rCam = new MobileCamera("debug:redlight", pRedlight[0], pRedlight[1],
                    KIND_MOBILE_REDLIGHT, "50 km/h", 50, "Test Kreuzung", 5,
                    nowWall - 12 * 60_000L, nowWall - 3 * 60_000L, "Simulation", ORIGIN_BLITZER, nowWall);

            List<MobileCamera> onRouteList = new ArrayList<>(4);
            onRouteList.add(mCam);
            onRouteList.add(tCam);
            onRouteList.add(fCam);
            onRouteList.add(rCam);
            debugRouteTraps = onRouteList;

            List<MobileCamera> allDemo = new ArrayList<>(5);
            allDemo.add(mCam);
            allDemo.add(dCam);
            allDemo.add(tCam);
            allDemo.add(fCam);
            allDemo.add(rCam);
            debugDemoCams = allDemo;
            debugPrimaryCam = mCam;
            debugSecondaryCam = tCam;
        }

        debugAlongM = 0.0;
        debugNextJumpIdx = 1 % Math.max(1, debugRouteTraps.size());
        debugInitialDistM = 1000.0;
        if (debugRoute != null) {
            candidateRoutes = Collections.singletonList(debugRoute);
            candidateRoutesFromSession = true;
        } else {
            candidateRoutes = Collections.emptyList();
        }
        lockedRouteIdx = debugRoute != null ? 0 : -1;
        lockedRouteAlongM = 0.0;
        routeLostStreak = 0;
        debugLastStepMs = SystemClock.elapsedRealtime();
        debugLastEvalMs = 0L;
        syncDebugCarFromRoute();
        evaluateDebugStepNow();
    }

    private static void syncDebugCarFromRoute() {
        RouteGeometry rg = debugRoute;
        if (rg == null || rg.totalLengthM <= 1.0) {
            debugUserLat = debugStartLat;
            debugUserLng = debugStartLng;
            return;
        }
        double clamped = Math.max(0.0, Math.min(rg.totalLengthM - 1.0, debugAlongM));
        double[] pos = rg.pointAtAlong(clamped);
        if (pos != null) {
            debugUserLat = pos[0];
            debugUserLng = pos[1];
        }
        double[] ahead = rg.pointAtAlong(Math.min(rg.totalLengthM, clamped + 18.0));
        if (pos != null && ahead != null && distMeters(pos[0], pos[1], ahead[0], ahead[1]) >= 2.0) {
            debugHeadingDeg = (float) bearingDeg(pos[0], pos[1], ahead[0], ahead[1]);
        }
    }

    static void stepDebugNavSimulation() {
        if (!debugNavActive) return;
        long now = SystemClock.elapsedRealtime();
        if (debugLastStepMs == 0L) debugLastStepMs = now;
        long dtMs = Math.max(0L, Math.min(200L, now - debugLastStepMs));
        debugLastStepMs = now;

        if (!debugNavPaused && dtMs > 0L) {
            double speedMs = debugSpeedKmh / 3.6;
            double stepM = speedMs * (dtMs / 1000.0);
            if (debugFreeSteer || debugRoute == null) {
                double[] next = offsetGeo(debugUserLat, debugUserLng, debugHeadingDeg, stepM);
                debugUserLat = next[0];
                debugUserLng = next[1];
            } else {
                debugAlongM += stepM;
                if (debugAlongM >= debugRoute.totalLengthM - 1.0) {
                    debugAlongM = 0.0;
                    approaches.clear();
                    audioAlerted.clear();
                    lockedRouteAlongM = 0.0;
                    resetActiveNavAlert();
                }
                syncDebugCarFromRoute();
            }
        }

        if (debugLastEvalMs == 0L || (now - debugLastEvalMs) >= 180L) {
            debugLastEvalMs = now;
            evaluateDebugStepNow();
        }
    }

    private static void evaluateDebugStepNow() {
        if (!debugNavActive || Double.isNaN(debugUserLat) || Double.isNaN(debugUserLng)) return;
        float speedMs = debugNavPaused ? 0f : (debugSpeedKmh / 3.6f);
        Location simLoc = new Location("debug-drive");
        simLoc.setLatitude(debugUserLat);
        simLoc.setLongitude(debugUserLng);
        simLoc.setSpeed(speedMs);
        simLoc.setBearing(debugHeadingDeg);
        simLoc.setAccuracy(4.0f);
        simLoc.setTime(System.currentTimeMillis());
        simLoc.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());

        lastLocation = simLoc;
        currentHeading = debugHeadingDeg;
        currentSpeedMs = speedMs;
        evaluateNavigationWarning(simLoc, debugSpeedKmh / 3.6f, debugHeadingDeg);
    }

    static MapViewport readDebugNavViewport(int w, int h, float density) {
        double uLat = Double.isNaN(debugUserLat) ? debugStartLat : debugUserLat;
        double uLng = Double.isNaN(debugUserLng) ? debugStartLng : debugUserLng;
        double[] camTarget = offsetGeo(uLat, uLng, debugHeadingDeg, 75.0);
        return new MapViewport(camTarget[0], camTarget[1], 16.4f, debugHeadingDeg, 52.0f, w, h, density, true, "debugSim");
    }

    private static List<NavRoadMarker> debugNavUpcomingMarkers(int maxCount) {
        if (!debugNavActive || maxCount <= 0) return Collections.emptyList();
        double uLat = Double.isNaN(debugUserLat) ? debugStartLat : debugUserLat;
        double uLng = Double.isNaN(debugUserLng) ? debugStartLng : debugUserLng;
        List<MobileCamera> snap = getDebugEvaluationSnapshot(uLat, uLng);
        if (snap.isEmpty()) return Collections.emptyList();
        List<NavRoadMarker> out = new ArrayList<>(Math.min(maxCount, snap.size()));
        MobileCamera active = activeWarnCam;
        if (active != null && activeWarnPassedAtElapsed == 0L) {
            out.add(new NavRoadMarker(active, Math.max(0.0, activeWarnLastDistM), true));
        }
        for (int i = 0; i < snap.size() && out.size() < maxCount; i++) {
            MobileCamera c = snap.get(i);
            if (active != null && active.id.equals(c.id)) continue;
            double d = distMeters(uLat, uLng, c.lat, c.lng);
            if (d > 2_200.0) continue;
            boolean onRoute = !debugFreeSteer && !"debug:decoy".equals(c.id);
            out.add(new NavRoadMarker(c, d, onRoute));
        }
        return out;
    }

    static String debugNavStatusLine() {
        if (!debugNavActive) return "";
        String src = debugUsingLiveTraps
                ? I18n.tr("Live", "Echt")
                : I18n.tr("Demo", "Demo");
        String steer = debugFreeSteer
                ? I18n.tr("FREE", "FREI")
                : I18n.tr("AUTO", "AUTO");
        MobileCamera active = activeWarnCam;
        String alertPart;
        if (active != null) {
            if (activeWarnPassedAtElapsed > 0L) {
                alertPart = I18n.tr("Passed", "Vorbei");
            } else {
                long m = Math.max(0L, Math.round(activeWarnLastDistM));
                alertPart = shortKindTag(active) + " " + m + " m";
            }
        } else {
            alertPart = I18n.tr("Scanning", "Aktiv");
        }
        return String.format(Locale.ROOT, "%s · %s · %s · %d km/h",
                src, steer, alertPart, Math.round(debugSpeedKmh));
    }

    private static String shortKindTag(MobileCamera c) {
        if (c == null) return I18n.tr("Trap", "Blitzer");
        switch (c.kind) {
            case KIND_TRAILER: return I18n.tr("Trailer", "Anh\u00E4nger");
            case KIND_FIXED_SPEED: return I18n.tr("Fixed", "Fest");
            case KIND_MOBILE_REDLIGHT: return I18n.tr("Red-light", "Ampel");
            case KIND_MOBILE_DISTANCE: return I18n.tr("Distance", "Abstand");
            case KIND_POLICE: return I18n.tr("Police", "Polizei");
            default: return I18n.tr("Mobile", "Mobil");
        }
    }

    static double[] offsetGeo(double latDeg, double lngDeg, double bearingDeg, double distM) {
        double rad = Math.toRadians(bearingDeg);
        double dLat = (distM * Math.cos(rad)) / 111_132.0;
        double cosLat = Math.max(0.15, Math.cos(Math.toRadians(latDeg)));
        double dLng = (distM * Math.sin(rad)) / (111_320.0 * cosLat);
        return new double[]{latDeg + dLat, lngDeg + dLng};
    }

    static String buildDebugHudText(MapViewport vp, int mapW, int mapH) {
        StringBuilder sb = new StringBuilder(180);
        sb.append("SRC: ").append(vp != null && !vp.source.isEmpty() ? vp.source : "none");
        String tier = MapsCameraBridge.diagActiveTier();
        if (!tier.isEmpty()) sb.append("  |  PROJ: ").append(tier);
        if (vp != null) {
            sb.append(String.format(Locale.ROOT, "\nCAM: %.5f, %.5f  z%.2f  brg %.0f°  tilt %.0f°",
                    vp.lat, vp.lng, vp.zoom, vp.bearing, vp.tilt));
        } else {
            sb.append("\nCAM: unavailable");
        }
        sb.append(String.format(Locale.ROOT, "\nVIEW: %dx%d  piv(%.0f, %.0f)  d=%.2f",
                mapW, mapH, MapsCameraBridge.diagPivotX(), MapsCameraBridge.diagPivotY(), vp != null ? vp.density : 0f));
        sb.append("\nCACHE: ").append(BlitzerApiClient.cached.size()).append(" traps in ")
                .append(BlitzerApiClient.coveredRegions.size()).append(" regions  |  drawn ").append(memoizedMapCameras.size());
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
        if (BlitzerApiClient.lastError != null) sb.append("  |  err ").append(BlitzerApiClient.lastError);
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
            if (sig != null) {
                if (sigMotionListener == null) sigMotionListener = new SignificantMotionListener();
                if (sm.requestTriggerSensor(sigMotionListener, sig)) {
                    sigMotionArmed = true;
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void disarmSignificantMotion(Context c) {
        if (!sigMotionArmed || c == null) return;
        sigMotionArmed = false;
        if (sigMotionListener == null) return;
        try {
            SensorManager sm = (SensorManager) c.getSystemService(Context.SENSOR_SERVICE);
            if (sm == null) return;
            Sensor sig = sm.getDefaultSensor(Sensor.TYPE_SIGNIFICANT_MOTION);
            if (sig != null) {
                sm.cancelTriggerSensor(sigMotionListener, sig);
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
            boolean near = speedMs >= 22.0f || BlitzerApiClient.cached.isEmpty();
            if (!near) {
                List<MobileCamera> snap = BlitzerApiClient.cached;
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
                        // Active navigation: 1 Hz GPS + coarse Passive fallback (avoids duplicate 1 Hz binder wakeups)
                        if (hasGps) {
                            try { lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1_000L, 0f, GPS, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        } else if (hasFused) {
                            try { lm.requestLocationUpdates(FUSED_PROVIDER_NAME, 1_000L, 0f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        }
                        if (hasPassive) {
                            try { lm.requestLocationUpdates(LocationManager.PASSIVE_PROVIDER, 5_000L, 15f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        }
                    } else if (targetMode == LISTEN_FG_MAP) {
                        // Casual main-map browsing (Watcher OFF): piggyback on Maps' own fixes via Passive + gentle fallback
                        if (hasPassive) {
                            try { lm.requestLocationUpdates(LocationManager.PASSIVE_PROVIDER, 2_000L, 10f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        }
                        if (hasFused) {
                            try { lm.requestLocationUpdates(FUSED_PROVIDER_NAME, 12_000L, 40f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        } else if (hasNet) {
                            try { lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 25_000L, 120f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        }
                    } else if (targetMode == LISTEN_FG_WATCHER) {
                        // Foreground Watcher ON: single 2s/5m GPS + coarse Passive fallback
                        if (hasGps) {
                            try { lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2_000L, 5f, GPS, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        } else if (hasFused) {
                            try { lm.requestLocationUpdates(FUSED_PROVIDER_NAME, 2_500L, 10f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        }
                        if (hasPassive) {
                            try { lm.requestLocationUpdates(LocationManager.PASSIVE_PROVIDER, 5_000L, 15f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        }
                    } else if (targetMode == LISTEN_BG_WATCHER_ACTIVE) {
                        // Background Watcher driving near a trap (<= 2.5 km or highway speed): single 2.5s/10m GPS + Passive fallback
                        if (hasGps) {
                            try { lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2_500L, 10f, GPS, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        } else if (hasFused) {
                            try { lm.requestLocationUpdates(FUSED_PROVIDER_NAME, 3_000L, 15f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
                        }
                        if (hasPassive) {
                            try { lm.requestLocationUpdates(LocationManager.PASSIVE_PROVIDER, 5_000L, 15f, ROUGH, Looper.getMainLooper()); } catch (Throwable ignored) {}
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

    private static final String[] NAV_FALLBACK_PROVIDERS = {
            LocationManager.GPS_PROVIDER, FUSED_PROVIDER_NAME, LocationManager.PASSIVE_PROVIDER
    };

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
                        for (int i = 0; i < NAV_FALLBACK_PROVIDERS.length; i++) {
                            try {
                                Location k = lm.getLastKnownLocation(NAV_FALLBACK_PROVIDERS[i]);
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
            if (currentSpeedMs >= 1.5f || OsmRoadMatcher.lastRoadTileAttemptElapsed == 0L
                    || (nowElapsed - OsmRoadMatcher.lastRoadTileAttemptElapsed) >= 15_000L) {
                OsmRoadMatcher.maybeFetchRoadTileAsync(cur.getLatitude(), cur.getLongitude());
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
        if (busy || !ON || (!MAP && !NAV && !WATCHER) || navigating || debugNavActive) {
            return;
        }
        long nowElapsed = SystemClock.elapsedRealtime();
        if (BlitzerApiClient.retryAtElapsed > nowElapsed || (nowElapsed - lastAutoPrefetchElapsed) < 2_500L) return;
        List<RouteGeometry> routes = freshCandidateRoutesForPreview();
        if (routes.isEmpty()) return;
        RouteGeometry rg = routes.get(0);
        if (rg == null || rg.totalLengthM < 200.0) return;
        long ttl = BlitzerApiClient.regionalCacheTtlMs();
        double[] fracs = rg.totalLengthM > 35_000.0
                ? new double[]{0.25, 0.55, 0.85}
                : new double[]{0.50, 0.90};
        for (int i = 0; i < fracs.length; i++) {
            double[] pt = rg.pointAtAlong(rg.totalLengthM * fracs[i]);
            if (pt != null && !BlitzerApiClient.isPointCoveredByFreshRegion(pt[0], pt[1], ttl)) {
                lastAutoPrefetchElapsed = nowElapsed;
                spotlightFocusLat = pt[0];
                spotlightFocusLng = pt[1];
                double spanLat = Math.max(BlitzerApiClient.REGIONAL_HALF_LAT, Math.min(0.28, (rg.maxLat - rg.minLat) * 0.55));
                double spanLng = Math.max(BlitzerApiClient.REGIONAL_MAX_HALF_LNG, Math.min(0.32, (rg.maxLng - rg.minLng) * 0.55));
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
        if (BlitzerApiClient.retryAtElapsed > nowElapsed) return;
        long interval = currentIntervalMs();

        RouteMatch rm = matchUserToRoutes(cur.getLatitude(), cur.getLongitude(), currentHeading);
        RouteGeometry rg = rm != null ? rm.route : (!candidateRoutes.isEmpty() ? candidateRoutes.get(0) : null);
        double baseAlong = rm != null ? rm.alongM : 0.0;
        if (rg != null) {
            double[] offsets = new double[]{1_500.0, 10_000.0, 22_000.0};
            for (int i = 0; i < offsets.length; i++) {
                double targetAlong = Math.min(rg.totalLengthM, baseAlong + offsets[i]);
                double[] pt = rg.pointAtAlong(targetAlong);
                if (pt != null && !BlitzerApiClient.isPointCoveredByFreshRegion(pt[0], pt[1], interval)) {
                    lastLocationPollCheckElapsed = nowElapsed;
                    busy = true;
                    NET.execute(new BgFetchTask(pt[0], pt[1], currentHeading, true));
                    return;
                }
                if (targetAlong >= rg.totalLengthM - 100.0) break;
            }
        } else if (!Float.isNaN(currentHeading) && currentSpeedMs >= 3.0f) {
            double[] ahead = offsetGeo(cur.getLatitude(), cur.getLongitude(), currentHeading, 6_500.0);
            if (!BlitzerApiClient.isPointCoveredByFreshRegion(ahead[0], ahead[1], interval)) {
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
        if (!watcherSleeping && (wasNull || BlitzerApiClient.fetchedAtElapsed == 0L || (nowElapsed - lastLocationPollCheckElapsed) >= 15_000L)) {
            lastLocationPollCheckElapsed = nowElapsed;
            maybePoll(false);
        }
        if (wasNull && MAP && !BlitzerApiClient.cached.isEmpty()) {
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
        OsmRoadMatcher.recordDriveBreadcrumb(l.getLatitude(), l.getLongitude(), speed, currentHeading, nowElapsed);

        if (BlitzerApiClient.fetchedAtElapsed == 0L || (nowElapsed - lastLocationPollCheckElapsed) >= 12_000L) {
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
            if ((MAP || WATCHER) && !BlitzerApiClient.cached.isEmpty()) {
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

    private static volatile PowerManager cachedPowerManager;

    private static boolean isScreenInteractive(Context c) {
        if (c == null) return true;
        try {
            PowerManager pm = cachedPowerManager;
            if (pm == null) {
                pm = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
                cachedPowerManager = pm;
            }
            return pm == null || pm.isInteractive();
        } catch (Throwable t) {
            return true;
        }
    }

    private static void evaluateWatcherProximity(Location l, float speedMs, float headingDeg) {
        if (!ON || !WATCHER || navigating || debugNavActive || l == null) return;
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
            OsmRoadMatcher.maybeFetchRoadTileAsync(lat, lng);
        }

        if (watcherLastTriggerElapsed > 0L && (now - watcherLastTriggerElapsed) < 7_500L) {
            return;
        }

        List<OsmRoadMatcher.TrackFix> track = OsmRoadMatcher.snapshotRecentDriveTrack(now);
        double drivenHeading = OsmRoadMatcher.computeSmoothedDrivenHeading(lat, lng, speedMs, headingDeg, track);
        if (Double.isNaN(drivenHeading)) return;

        List<MobileCamera> snap = BlitzerApiClient.withLiveExternalSources(BlitzerApiClient.cached, lat, lng);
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

        OsmRoadMatcher.RoadTile tile = OsmRoadMatcher.cachedRoadTile;
        boolean usedGraph = false;
        if (tile != null && !tile.ways.isEmpty()
                && distMeters(lat, lng, tile.centerLat, tile.centerLng) <= 1_450.0) {
            OsmRoadMatcher.DriverWayLock lock = OsmRoadMatcher.lockDriverOntoRoadWay(tile, lat, lng, drivenHeading, track);
            if (lock != null) {
                usedGraph = true;
                OsmRoadMatcher.RoadMatchedCandidate matched = OsmRoadMatcher.findClosestTrapAlongRoadGraph(
                        tile, lock, lookaheadM, candidates);
                if (matched != null) {
                    bestCam = matched.cam;
                    bestDistM = matched.roadDistM;
                    matchKind = "road:" + (lock.way.ref.isEmpty() ? lock.way.name : lock.way.ref);
                    matchReason = OsmRoadMatcher.formatMatchedRoadReason(lock.way);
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
                if (OsmRoadMatcher.isTrapConflictingWithRouteDirection(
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

    // ---- status & formatting -----------------------------------------------------------

    static String status() {
        if (!ON) return I18n.off();
        if (busy) return I18n.tr("Refreshing nearby traps...", "Aktualisiere Blitzer in der N\u00E4he...");
        if (BlitzerApiClient.fetchedAtElapsed == 0L) {
            if (BlitzerApiClient.lastError != null) {
                return I18n.tr("Couldn't refresh (", "Aktualisierung fehlgeschlagen (")
                        + BlitzerApiClient.lastError
                        + I18n.tr(") · tap to retry", ") · zum Wiederholen tippen");
            }
            return I18n.tr("Ready · tap to refresh nearby traps", "Bereit · zum Aktualisieren tippen");
        }
        long ageMs = SystemClock.elapsedRealtime() - BlitzerApiClient.fetchedAtElapsed;
        int minConfs = CONFIRM_THRESHOLDS[MIN_CONFIRMS_IDX];
        double refLat = !Double.isNaN(BlitzerApiClient.fetchedLat) ? BlitzerApiClient.fetchedLat : 0.0;
        double refLng = !Double.isNaN(BlitzerApiClient.fetchedLng) ? BlitzerApiClient.fetchedLng : 0.0;
        List<MobileCamera> snap = BlitzerApiClient.withLiveExternalSources(BlitzerApiClient.cached, refLat, refLng);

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
        if (I18n.isGerman()) {
            breakdown.append(total == 1 ? "1 aktiver Blitzer" : total + " aktive Blitzer");
        } else {
            breakdown.append(total == 1 ? "1 active trap" : total + " active traps");
        }
        if (total > 0) {
            breakdown.append(" (");
            boolean first = true;
            if (mobileCount > 0) { breakdown.append(mobileCount).append(I18n.tr(" mobile", " mobil")); first = false; }
            if (trailerCount > 0) { if (!first) breakdown.append(", "); breakdown.append(trailerCount).append(I18n.tr(" trailers", " Anh\u00E4nger")); first = false; }
            if (fixedCount > 0) { if (!first) breakdown.append(", "); breakdown.append(fixedCount).append(I18n.tr(" fixed", " fest")); first = false; }
            if (otherCount > 0) { if (!first) breakdown.append(", "); breakdown.append(otherCount).append(I18n.tr(" other", " weitere")); }
            breakdown.append(')');
        }
        breakdown.append(I18n.tr(" · Updated ", " · Aktualisiert ")).append(WazeAlerts.ago(ageMs));
        if (BlitzerApiClient.lastError != null) {
            breakdown.append(I18n.tr(" · retry: ", " · Wiederholung: ")).append(BlitzerApiClient.lastError);
        } else {
            breakdown.append(I18n.tr(" · tap to refresh", " · zum Aktualisieren tippen"));
        }
        return breakdown.toString();
    }

    static String label(MobileCamera cam) {
        String what;
        switch (cam.kind) {
            case KIND_TRAILER: what = I18n.tr("Enforcement trailer", "Blitzer-Anh\u00E4nger"); break;
            case KIND_MOBILE_REDLIGHT: what = I18n.tr("Mobile red-light camera", "Mobiler Ampelblitzer"); break;
            case KIND_MOBILE_DISTANCE: what = I18n.tr("Distance control camera", "Abstandsblitzer"); break;
            case KIND_POLICE: what = I18n.tr("Police / radar control", "Polizei / Radarkontrolle"); break;
            case KIND_FIXED_SPEED: what = I18n.tr("Fixed speed camera", "Fester Blitzer"); break;
            default: what = I18n.tr("Mobile speed camera", "Mobiler Blitzer");
        }
        StringBuilder sb = new StringBuilder(what);
        if (!cam.vmax.isEmpty()) {
            sb.append(" · ").append(cam.vmax);
        }
        if (cam.origin == ORIGIN_BLITZER) {
            if (cam.confirmations > 0) {
                sb.append(" · \u2713 ").append(cam.confirmations).append(I18n.tr("x confirmed", "x best\u00E4tigt"));
            } else if (cam.kind != KIND_FIXED_SPEED) {
                sb.append(I18n.tr(" · 1x reported", " · 1x gemeldet"));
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
        return (hrs / 24L) + (I18n.isGerman() ? "T" : "d");
    }

    static String subtitle(MobileCamera cam, long nowMs) {
        long refTime = Math.max(cam.createdAtMs, cam.confirmedAtMs);
        String compactAge = formatAgeCompact(Math.max(60_000L, nowMs - refTime));
        String age = I18n.isGerman() ? ("vor " + compactAge) : (compactAge + " ago");
        StringBuilder sb = new StringBuilder();
        if (!cam.street.isEmpty()) {
            sb.append(cam.street);
        }
        if (cam.origin == ORIGIN_BLITZER) {
            if (sb.length() > 0) sb.append(" · ");
            if (cam.confirmations > 0) {
                if (I18n.isGerman()) {
                    sb.append(cam.confirmations).append(cam.confirmations == 1 ? " Best\u00E4tigung" : " Best\u00E4tigungen");
                } else {
                    sb.append(cam.confirmations).append(cam.confirmations == 1 ? " confirmation" : " confirmations");
                }
            } else if (cam.kind != KIND_FIXED_SPEED) {
                sb.append(I18n.tr("Fresh report", "Neue Meldung"));
            } else {
                sb.append(I18n.tr("Stationary", "Station\u00E4r"));
            }
        } else if (cam.origin == ORIGIN_WAZE) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append(I18n.tr("Waze community report", "Waze-Meldung"));
        } else if (cam.origin == ORIGIN_OSM) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append("OpenStreetMap");
        }
        if (sb.length() > 0) sb.append(" · ");
        sb.append(age);
        if (!isExactStationaryCamera(cam)) {
            sb.append(I18n.tr(" · Approx. location", " · Ungef\u00E4hre Position"));
        }
        if (!cam.infoNote.isEmpty()) {
            sb.append(" · ").append(cam.infoNote);
        }
        return sb.toString();
    }

    private static String listTitle(int kind) {
        switch (kind) {
            case KIND_TRAILER: return I18n.tr("Enforcement trailers", "Blitzer-Anh\u00E4nger");
            case KIND_MOBILE_REDLIGHT: return I18n.tr("Red-light cameras", "Ampelblitzer");
            case KIND_MOBILE_DISTANCE: return I18n.tr("Distance cameras", "Abstandsblitzer");
            case KIND_POLICE: return I18n.tr("Police & traffic warnings", "Polizei & Verkehrswarnungen");
            case KIND_FIXED_SPEED: return I18n.tr("Fixed & section cameras", "Feste & Streckenblitzer");
            default: return I18n.tr("Mobile speed cameras", "Mobile Blitzer");
        }
    }

    private static String emoji(int kind) {
        return iconForSlot(kindToIconSlot(kind));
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

    static double signedAngleDiff(double a, double b) {
        return ((a - b) % 360.0 + 540.0) % 360.0 - 180.0;
    }

    // ---- Named inner classes (D8 safe: zero anonymous classes) ------------------------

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
        @Override public void run() { BlitzerApiClient.loadWarmCache(ctx); }
    }

    private static final class BootstrapRunnable implements Runnable {
        @Override public void run() {
            ensureLifecycleTracking(null);
            listen();
            if (ON && BlitzerApiClient.fetchedAtElapsed == 0L) {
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
            if (ON && BlitzerApiClient.fetchedAtElapsed == 0L && !busy) {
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
                    OsmRoadMatcher.maybeFetchRoadTileAsync(cur.getLatitude(), cur.getLongitude());
                    prefetchAlongNavRouteOrHeading(cur);
                    evaluateNavigationWarning(cur, currentSpeedMs, currentHeading);
                }
            } else if ((Steer.sessionOpen() || SavedOnMap.isRouteDrawn())
                    && ON && (MAP || NAV || WATCHER)) {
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
                BlitzerApiClient.fetchBlitzer(lat, lng, heading, nav);
            } catch (Throwable t) {
                BlitzerApiClient.lastError = t.getClass().getSimpleName();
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
                BlitzerApiClient.executeViewportScan(centerLat, centerLng, visHalfLat, visHalfLng);
            } catch (Throwable t) {
                BlitzerApiClient.lastError = t.getClass().getSimpleName();
                android.util.Log.w("UA", "mobile speed cameras viewport scan", t);
            } finally {
                busy = false;
                MobileCameraOverlay.notifyScanFinished();
                if (pendingForcePoll) {
                    pendingForcePoll = false;
                    schedulePoll(true);
                } else if (!navigating && !debugNavActive && Steer.sessionOpen()
                        && ON && (MAP || NAV || WATCHER)) {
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

    private static final class CameraIdComparator implements Comparator<MobileCamera> {
        static final CameraIdComparator INSTANCE = new CameraIdComparator();
        @Override public int compare(MobileCamera a, MobileCamera b) {
            String ia = a.id != null ? a.id : "";
            String ib = b.id != null ? b.id : "";
            return ia.compareTo(ib);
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

}
