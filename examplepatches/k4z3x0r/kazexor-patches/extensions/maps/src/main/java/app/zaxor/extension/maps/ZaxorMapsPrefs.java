package app.zaxor.extension.maps;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.json.JSONObject;
import org.ungoogled.ui.Shapes;

/**
 * Centralized runtime configuration, Master Pause, live diagnostics hit counters,
 * and JSON backup/restore (strictly excluding private API keys) for Zaxor Maps.
 */
public final class ZaxorMapsPrefs {
    public static final String PREFS_NAME = "zaxor_maps_prefs";

    // Core Zaxor toggles
    public static final String KEY_MASTER_PAUSE = "master_pause";
    public static final String KEY_PIP_ENABLED = "pip_enabled";
    public static final String KEY_NO_LIVE_UPDATE = "no_live_update";
    public static final String KEY_KEEP_AWAKE = "keep_awake";
    public static final String KEY_DISABLE_HAPTICS = "disable_haptics";
    public static final String KEY_LIVE_HUD = "live_hud";
    public static final String KEY_HUD_IMPERIAL = "hud_imperial";
    public static final String KEY_CLEAN_SHARE = "clean_share";
    public static final String KEY_ELEVATE_NAV_BUTTONS = "elevate_nav_buttons";
    public static final String KEY_ELEVATE_NAV_DP = "elevate_nav_dp";
    public static final String KEY_SHOW_NAV_ICONS = "show_nav_icons";
    public static final String KEY_NAVATAR_ALL_MODES = "navatar_all_modes";
    public static final String KEY_AA_ANY_MODE = "aa_any_mode";
    public static final String KEY_AA_ALWAYS_TWO_WHEELER = "aa_always_two_wheeler";
    public static final String KEY_AA_SKIP_PRIVATE_CAR = "aa_skip_private_car";
    public static final String KEY_HOME_WORK_CHIPS = "home_work_chips";
    public static final String KEY_LABEL_SUGGESTIONS = "label_suggestions";
    public static final String KEY_REVIEW_COUNTS = "review_counts";
    public static final String KEY_SYSTEM_VOICE = "system_voice";
    public static final String KEY_BLITZER_MOBILE = "blitzer_mobile";
    public static final String KEY_BYD_BATTERY_CARD = "byd_battery_card";
    public static final String KEY_SHORT_LINK_EXPAND = "short_link_expand";
    public static final String KEY_NAV_AUDIO_CHANNEL = "nav_audio_channel";
    public static final String KEY_TTS_ENHANCEMENT = "tts_enhancement";
    public static final String KEY_BYD_MOTION_SENSORS = "byd_motion_sensors";
    public static final String KEY_EV_BATTERY_ICON = "ev_battery_icon";
    public static final String KEY_BLOCK_UPDATES = "block_updates";
    public static final String KEY_SPOOF_INSTALLER = "spoof_installer";
    public static final String KEY_ALWAYS_SCALEBAR = "always_scalebar";
    public static final String KEY_HIDE_LIVE_VIEW = "hide_live_view";
    public static final String KEY_UNLOCK_SPEED_LIMITS = "unlock_speed_limits";
    public static final String KEY_UNLOCK_3D_NAV = "unlock_3d_nav";
    public static final String KEY_VIRTUAL_LOC_MODE = "virtual_loc_mode";
    public static final String KEY_VIRTUAL_LOC_JITTER_M = "virtual_loc_jitter_m";
    public static final String KEY_VIRTUAL_LOC_COORDS = "virtual_loc_coords";
    public static final String KEY_APP_LOCK_ENABLED = "app_lock_enabled";
    public static final String KEY_APP_LOCK_TIMEOUT_SEC = "app_lock_timeout_sec";
    public static final String KEY_PRIVACY_SHIELD_MODE = "privacy_shield_mode";
    public static final String KEY_BRIGHTNESS_BOOST_PCT = "brightness_boost_pct";
    public static final String KEY_NIGHT_DIMMER_PCT = "night_dimmer_pct";
    public static final String KEY_ORIENTATION_MODE = "orientation_mode";
    public static final String KEY_IMMERSIVE_MODE = "immersive_mode";
    public static final String KEY_FONT_SCALE_PCT = "font_scale_pct";
    public static final String KEY_DOUBLE_BACK_EXIT = "double_back_exit";
    public static final String KEY_HIDE_WATERMARK = "hide_watermark";
    public static final String KEY_DISABLE_VIDEO_AUTOPLAY = "disable_video_autoplay";
    public static final String KEY_DISABLE_SURVEYS = "disable_surveys";
    public static final String KEY_ALLOW_OFFLINE_MOBILE = "allow_offline_mobile";
    public static final String KEY_UNLOCK_SPEED_CAM_ALERTS = "unlock_speed_cam_alerts";
    public static final String KEY_HIDE_ASK_MAPS = "hide_ask_maps";
    public static final String KEY_DENSITY_SCALE_PCT = "density_scale_pct";
    public static final String KEY_EXTERNAL_LINKS = "external_links";
    public static final String KEY_AUTO_NIGHT_DIMMER = "auto_night_dimmer";
    public static final String KEY_AUTO_NIGHT_START_HR = "auto_night_start_hr";
    public static final String KEY_AUTO_NIGHT_END_HR = "auto_night_end_hr";
    public static final String KEY_TRIP_EV_MODE = "trip_ev_mode";
    public static final String KEY_TRIP_CONSUMPTION_X10 = "trip_consumption_x10";
    public static final String KEY_TRIP_UNIT_PRICE = "trip_unit_price";
    public static final String KEY_TRIP_CURRENCY = "trip_currency";
    public static final String KEY_VIETMAP_PROVIDER = "vietmap_provider";
    public static final String KEY_SPEED_ALERT_KMH = "speed_alert_kmh";
    public static final String KEY_SPEED_ALERT_SOUND = "speed_alert_sound";
    public static final String KEY_DRIVING_BREAK_MIN = "driving_break_min";
    public static final String KEY_THERMAL_SHIELD_ENABLED = "thermal_shield_enabled";
    public static final String KEY_THERMAL_THRESHOLD_C = "thermal_threshold_c";
    public static final String KEY_THERMAL_AUTO_DIM = "thermal_auto_dim";
    public static final String KEY_NIGHT_TINT_MODE = "night_tint_mode";
    public static final String KEY_TUNNEL_AUTO_DIM = "tunnel_auto_dim";
    public static final String KEY_NIGHT_DASHBOARD_DIMMER = "maps_night_dashboard_dimmer";
    public static final String KEY_NAV_THERMAL_GOVERNOR = "maps_nav_thermal_governor";
    public static final String KEY_BATTERY_SAVER_GPS_NOTICE = "maps_battery_saver_gps_notice";
    public static final String KEY_OFFLINE_TRIP_NOTES = "maps_offline_trip_notes";
    public static final String KEY_HIGH_CONTRAST_TURN_CARDS = "maps_high_contrast_turn_cards";

    // Patch presence markers (rewritten to return true at patch time when the patch is included)
    public static boolean pipPatched() { return false; }
    public static boolean noLiveUpdatePatched() { return false; }
    public static boolean keepAwakePatched() { return false; }
    public static boolean disableHapticsPatched() { return false; }
    public static boolean liveHudPatched() { return false; }
    public static boolean cleanSharePatched() { return false; }
    public static boolean elevateNavButtonsPatched() { return false; }
    public static boolean showNavIconsPatched() { return false; }
    public static boolean navatarAllModesPatched() { return false; }
    public static boolean aaAnyModePatched() { return false; }
    public static boolean homeWorkChipsPatched() { return false; }
    public static boolean labelSuggestionsPatched() { return false; }
    public static boolean reviewCountsPatched() { return false; }
    public static boolean systemVoicePatched() { return false; }
    public static boolean elevenLabsPatched() { return false; }
    public static boolean blitzerMobilePatched() { return false; }
    public static boolean bydBatteryPatched() { return false; }
    public static boolean deviceCertPatched() { return false; }
    public static boolean shortLinkExpandPatched() { return false; }
    public static boolean navAudioRoutingPatched() { return false; }
    public static boolean ttsEnhancePatched() { return false; }
    public static boolean bydMotionSensorsPatched() { return false; }
    public static boolean evBatteryIconPatched() { return false; }
    public static boolean updateBypassPatched() { return false; }
    public static boolean installerSpoofPatched() { return false; }
    public static boolean alwaysScalebarPatched() { return false; }
    public static boolean hideLiveViewPatched() { return false; }
    public static boolean unlockSpeedLimitsPatched() { return false; }
    public static boolean unlock3dNavPatched() { return false; }
    public static boolean virtualLocationPatched() { return false; }
    public static boolean gpxRecorderPatched() { return false; }
    public static boolean appLockPatched() { return false; }
    public static boolean privacyShieldPatched() { return false; }
    public static boolean screenComfortPatched() { return false; }
    public static boolean displayControlPatched() { return false; }
    public static boolean fontScalePatched() { return false; }
    public static boolean doubleBackExitPatched() { return false; }
    public static boolean versionCodePatched() { return false; }
    public static boolean trustUserCertsPatched() { return false; }
    public static boolean hideWatermarkPatched() { return false; }
    public static boolean disableVideoAutoplayPatched() { return false; }
    public static boolean disableSurveysPatched() { return false; }
    public static boolean allowOfflineMobileDataPatched() { return false; }
    public static boolean unlockSpeedCamAlertsPatched() { return false; }
    public static boolean hideAskMapsPatched() { return false; }
    public static boolean customDensityPatched() { return false; }
    public static boolean externalLinksPatched() { return false; }
    public static boolean parkingSpotPatched() { return false; }
    public static boolean tripComputerPatched() { return false; }
    public static boolean autoNightDimmerPatched() { return false; }
    public static boolean vietMapAlertsPatched() { return false; }
    public static boolean speedLimitAlertPatched() { return false; }
    public static boolean drivingGuardPatched() { return false; }
    public static boolean thermalShieldPatched() { return false; }
    public static boolean emergencySosPatched() { return false; }
    public static boolean quickNotesPatched() { return false; }
    public static boolean compassRadarPatched() { return false; }
    public static boolean cockpitNightVisionPatched() { return false; }
    public static boolean gpxWaypointImporterPatched() { return false; }
    public static boolean drivingProfilesPatched() { return false; }
    public static boolean nightDashboardDimmerPatched() { return false; }
    public static boolean navThermalGovernorPatched() { return false; }
    public static boolean batterySaverGpsNoticePatched() { return false; }
    public static boolean offlineTripNotesPatched() { return false; }
    public static boolean highContrastTurnCardsPatched() { return false; }

    // Default dp injected by ElevateRightNavButtonsPatch option
    public static int defaultElevateNavDp() { return 165; }

    // Fast volatile mirrors refreshed on process start / activity attach / toggle write
    public static volatile boolean MASTER_PAUSED = false;
    public static volatile boolean PIP_ENABLED = true;
    public static volatile boolean NO_LIVE_UPDATE = false;
    public static volatile boolean KEEP_AWAKE = false;
    public static volatile boolean DISABLE_HAPTICS = false;
    public static volatile boolean LIVE_HUD = false;
    public static volatile boolean HUD_IMPERIAL = false;
    public static volatile boolean CLEAN_SHARE = true;
    public static volatile boolean ELEVATE_NAV_BUTTONS = true;
    public static volatile int ELEVATE_NAV_DP = 165;
    public static volatile boolean SHOW_NAV_ICONS = true;
    public static volatile boolean NAVATAR_ALL_MODES = true;
    public static volatile boolean AA_ANY_MODE = true;
    public static volatile boolean AA_ALWAYS_TWO_WHEELER = false;
    public static volatile boolean AA_SKIP_PRIVATE_CAR = true;
    public static volatile boolean HOME_WORK_CHIPS = true;
    public static volatile boolean LABEL_SUGGESTIONS = true;
    public static volatile boolean REVIEW_COUNTS = true;
    public static volatile boolean SYSTEM_VOICE = false;
    public static volatile boolean BLITZER_MOBILE = false;
    public static volatile boolean BYD_BATTERY_CARD = true;
    public static volatile boolean SHORT_LINK_EXPAND = true;
    public static volatile int NAV_AUDIO_CHANNEL = 0;
    public static volatile boolean TTS_ENHANCEMENT = true;
    public static volatile boolean BYD_MOTION_SENSORS = true;
    public static volatile boolean EV_BATTERY_ICON = true;
    public static volatile boolean BLOCK_UPDATES = true;
    public static volatile boolean SPOOF_INSTALLER = true;
    public static volatile boolean ALWAYS_SCALEBAR = true;
    public static volatile boolean HIDE_LIVE_VIEW = false;
    public static volatile boolean UNLOCK_SPEED_LIMITS = true;
    public static volatile boolean UNLOCK_3D_NAV = true;
    public static volatile int VIRTUAL_LOC_MODE = 0;
    public static volatile int VIRTUAL_LOC_JITTER_M = 500;
    public static volatile String VIRTUAL_LOC_COORDS = "21.028511, 105.854165";
    public static volatile boolean APP_LOCK_ENABLED = false;
    public static volatile int APP_LOCK_TIMEOUT_SEC = 60;
    public static volatile int PRIVACY_SHIELD_MODE = 0;
    public static volatile int BRIGHTNESS_BOOST_PCT = 0;
    public static volatile int NIGHT_DIMMER_PCT = 0;
    public static volatile int ORIENTATION_MODE = 0;
    public static volatile boolean IMMERSIVE_MODE = false;
    public static volatile int FONT_SCALE_PCT = 0;
    public static volatile boolean DOUBLE_BACK_EXIT = false;
    public static volatile boolean HIDE_WATERMARK = false;
    public static volatile boolean DISABLE_VIDEO_AUTOPLAY = true;
    public static volatile boolean DISABLE_SURVEYS = true;
    public static volatile boolean ALLOW_OFFLINE_MOBILE = false;
    public static volatile boolean UNLOCK_SPEED_CAM_ALERTS = true;
    public static volatile boolean HIDE_ASK_MAPS = true;
    public static volatile int DENSITY_SCALE_PCT = 0;
    public static volatile boolean EXTERNAL_LINKS = true;
    public static volatile boolean AUTO_NIGHT_DIMMER = false;
    public static volatile int AUTO_NIGHT_START_HR = 19;
    public static volatile int AUTO_NIGHT_END_HR = 6;
    public static volatile boolean TRIP_EV_MODE = false;
    public static volatile int TRIP_CONSUMPTION_X10 = 75;
    public static volatile int TRIP_UNIT_PRICE = 22000;
    public static volatile String TRIP_CURRENCY = "VND";
    public static volatile String VIETMAP_PROVIDER = "";
    public static volatile int SPEED_ALERT_KMH = 0;
    public static volatile boolean SPEED_ALERT_SOUND = true;
    public static volatile int DRIVING_BREAK_MIN = 0;
    public static volatile boolean THERMAL_SHIELD_ENABLED = false;
    public static volatile int THERMAL_THRESHOLD_C = MapsThermalShield.DEFAULT_THRESHOLD_C;
    public static volatile boolean THERMAL_AUTO_DIM = true;
    public static volatile int NIGHT_TINT_MODE = 0;
    public static volatile boolean TUNNEL_AUTO_DIM = false;
    public static volatile boolean NIGHT_DASHBOARD_DIMMER = false;
    public static volatile boolean NAV_THERMAL_GOVERNOR = true;
    public static volatile boolean BATTERY_SAVER_GPS_NOTICE = true;
    public static volatile boolean OFFLINE_TRIP_NOTES = true;
    public static volatile boolean HIGH_CONTRAST_TURN_CARDS = false;

    private static final ConcurrentHashMap<String, AtomicInteger> HOOK_HITS = new ConcurrentHashMap<>();
    private static volatile Context appContext;

    private ZaxorMapsPrefs() {}

    /** Returns real {active, total} counts across runtime Maps X0R features (zero fabrication). */
    public static int[] countActiveAndPatched() {
        boolean[] flags = {
            PIP_ENABLED, NO_LIVE_UPDATE, KEEP_AWAKE, DISABLE_HAPTICS, LIVE_HUD,
            CLEAN_SHARE, ELEVATE_NAV_BUTTONS, SHOW_NAV_ICONS, NAVATAR_ALL_MODES,
            AA_ANY_MODE, AA_ALWAYS_TWO_WHEELER, AA_SKIP_PRIVATE_CAR,
            HOME_WORK_CHIPS, LABEL_SUGGESTIONS, REVIEW_COUNTS, SYSTEM_VOICE,
            BLITZER_MOBILE, BYD_BATTERY_CARD, SHORT_LINK_EXPAND, TTS_ENHANCEMENT,
            BYD_MOTION_SENSORS, EV_BATTERY_ICON, BLOCK_UPDATES, SPOOF_INSTALLER,
            ALWAYS_SCALEBAR, HIDE_LIVE_VIEW, UNLOCK_SPEED_LIMITS, UNLOCK_3D_NAV,
            APP_LOCK_ENABLED, IMMERSIVE_MODE, DOUBLE_BACK_EXIT, HIDE_WATERMARK,
            DISABLE_VIDEO_AUTOPLAY, DISABLE_SURVEYS, ALLOW_OFFLINE_MOBILE,
            UNLOCK_SPEED_CAM_ALERTS, HIDE_ASK_MAPS, EXTERNAL_LINKS,
            AUTO_NIGHT_DIMMER, THERMAL_SHIELD_ENABLED, TUNNEL_AUTO_DIM,
            NIGHT_DASHBOARD_DIMMER, NAV_THERMAL_GOVERNOR, BATTERY_SAVER_GPS_NOTICE,
            OFFLINE_TRIP_NOTES, HIGH_CONTRAST_TURN_CARDS
        };
        int active = 0;
        if (!MASTER_PAUSED) {
            for (boolean b : flags) {
                if (b) active++;
            }
        }
        return new int[] { active, flags.length };
    }

    public static void recordHit(String hookName) {
        if (hookName == null || hookName.isEmpty()) return;
        AtomicInteger counter = HOOK_HITS.get(hookName);
        if (counter == null) {
            AtomicInteger created = new AtomicInteger(0);
            AtomicInteger existing = HOOK_HITS.putIfAbsent(hookName, created);
            counter = existing != null ? existing : created;
        }
        counter.incrementAndGet();
    }

    public static Map<String, Integer> snapshotHits() {
        Map<String, Integer> copy = new LinkedHashMap<>();
        for (Map.Entry<String, AtomicInteger> e : HOOK_HITS.entrySet()) {
            copy.put(e.getKey(), e.getValue().get());
        }
        return Collections.unmodifiableMap(copy);
    }

    public static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static final int MAX_IMPORT_JSON_CHARS = 32_768;
    private static final int MAX_IMPORT_KEYS = 150;
    private static final int MAX_STRING_VALUE_LEN = 64;

    private enum PrefType { BOOL, INT, STRING }

    private static final Map<String, PrefType> ZAXOR_ALLOWLIST = buildZaxorAllowlist();
    private static final Map<String, PrefType> UNGOOGLED_ALLOWLIST = buildUngoogledAllowlist();

    private static Map<String, PrefType> buildZaxorAllowlist() {
        Map<String, PrefType> m = new HashMap<>();
        m.put(KEY_PIP_ENABLED, PrefType.BOOL);
        m.put(KEY_NO_LIVE_UPDATE, PrefType.BOOL);
        m.put(KEY_KEEP_AWAKE, PrefType.BOOL);
        m.put(KEY_DISABLE_HAPTICS, PrefType.BOOL);
        m.put(KEY_LIVE_HUD, PrefType.BOOL);
        m.put(KEY_HUD_IMPERIAL, PrefType.BOOL);
        m.put(KEY_CLEAN_SHARE, PrefType.BOOL);
        m.put(KEY_ELEVATE_NAV_BUTTONS, PrefType.BOOL);
        m.put(KEY_ELEVATE_NAV_DP, PrefType.INT);
        m.put(KEY_SHOW_NAV_ICONS, PrefType.BOOL);
        m.put(KEY_NAVATAR_ALL_MODES, PrefType.BOOL);
        m.put(KEY_AA_ANY_MODE, PrefType.BOOL);
        m.put(KEY_AA_ALWAYS_TWO_WHEELER, PrefType.BOOL);
        m.put(KEY_AA_SKIP_PRIVATE_CAR, PrefType.BOOL);
        m.put(KEY_HOME_WORK_CHIPS, PrefType.BOOL);
        m.put(KEY_LABEL_SUGGESTIONS, PrefType.BOOL);
        m.put(KEY_REVIEW_COUNTS, PrefType.BOOL);
        m.put(KEY_SYSTEM_VOICE, PrefType.BOOL);
        m.put(KEY_BLITZER_MOBILE, PrefType.BOOL);
        m.put(KEY_BYD_BATTERY_CARD, PrefType.BOOL);
        m.put(KEY_SHORT_LINK_EXPAND, PrefType.BOOL);
        m.put(KEY_NAV_AUDIO_CHANNEL, PrefType.INT);
        m.put(KEY_TTS_ENHANCEMENT, PrefType.BOOL);
        m.put(KEY_BYD_MOTION_SENSORS, PrefType.BOOL);
        m.put(KEY_EV_BATTERY_ICON, PrefType.BOOL);
        m.put(KEY_BLOCK_UPDATES, PrefType.BOOL);
        m.put(KEY_SPOOF_INSTALLER, PrefType.BOOL);
        m.put(KEY_ALWAYS_SCALEBAR, PrefType.BOOL);
        m.put(KEY_HIDE_LIVE_VIEW, PrefType.BOOL);
        m.put(KEY_UNLOCK_SPEED_LIMITS, PrefType.BOOL);
        m.put(KEY_UNLOCK_3D_NAV, PrefType.BOOL);
        m.put(KEY_VIRTUAL_LOC_JITTER_M, PrefType.INT);
        m.put(KEY_BRIGHTNESS_BOOST_PCT, PrefType.INT);
        m.put(KEY_NIGHT_DIMMER_PCT, PrefType.INT);
        m.put(KEY_ORIENTATION_MODE, PrefType.INT);
        m.put(KEY_IMMERSIVE_MODE, PrefType.BOOL);
        m.put(KEY_FONT_SCALE_PCT, PrefType.INT);
        m.put(KEY_DOUBLE_BACK_EXIT, PrefType.BOOL);
        m.put(KEY_HIDE_WATERMARK, PrefType.BOOL);
        m.put(KEY_DISABLE_VIDEO_AUTOPLAY, PrefType.BOOL);
        m.put(KEY_DISABLE_SURVEYS, PrefType.BOOL);
        m.put(KEY_ALLOW_OFFLINE_MOBILE, PrefType.BOOL);
        m.put(KEY_UNLOCK_SPEED_CAM_ALERTS, PrefType.BOOL);
        m.put(KEY_HIDE_ASK_MAPS, PrefType.BOOL);
        m.put(KEY_DENSITY_SCALE_PCT, PrefType.INT);
        m.put(KEY_EXTERNAL_LINKS, PrefType.BOOL);
        m.put(KEY_AUTO_NIGHT_DIMMER, PrefType.BOOL);
        m.put(KEY_AUTO_NIGHT_START_HR, PrefType.INT);
        m.put(KEY_AUTO_NIGHT_END_HR, PrefType.INT);
        m.put(KEY_TRIP_EV_MODE, PrefType.BOOL);
        m.put(KEY_TRIP_CONSUMPTION_X10, PrefType.INT);
        m.put(KEY_TRIP_UNIT_PRICE, PrefType.INT);
        m.put(KEY_TRIP_CURRENCY, PrefType.STRING);
        m.put(KEY_VIETMAP_PROVIDER, PrefType.STRING);
        m.put(KEY_SPEED_ALERT_KMH, PrefType.INT);
        m.put(KEY_SPEED_ALERT_SOUND, PrefType.BOOL);
        m.put(KEY_DRIVING_BREAK_MIN, PrefType.INT);
        m.put(KEY_THERMAL_SHIELD_ENABLED, PrefType.BOOL);
        m.put(KEY_THERMAL_THRESHOLD_C, PrefType.INT);
        m.put(KEY_THERMAL_AUTO_DIM, PrefType.BOOL);
        m.put(KEY_NIGHT_TINT_MODE, PrefType.INT);
        m.put(KEY_TUNNEL_AUTO_DIM, PrefType.BOOL);
        m.put(KEY_NIGHT_DASHBOARD_DIMMER, PrefType.BOOL);
        m.put(KEY_NAV_THERMAL_GOVERNOR, PrefType.BOOL);
        m.put(KEY_BATTERY_SAVER_GPS_NOTICE, PrefType.BOOL);
        m.put(KEY_OFFLINE_TRIP_NOTES, PrefType.BOOL);
        m.put(KEY_HIGH_CONTRAST_TURN_CARDS, PrefType.BOOL);
        // Deliberately exclude security/privacy-boundary keys (KEY_MASTER_PAUSE, KEY_APP_LOCK_ENABLED,
        // KEY_APP_LOCK_TIMEOUT_SEC, KEY_PRIVACY_SHIELD_MODE, KEY_VIRTUAL_LOC_MODE, KEY_VIRTUAL_LOC_COORDS,
        // quick_notes_* private waypoints, and parking_* saved car location PII) from JSON export/import.
        return Collections.unmodifiableMap(m);
    }

    /**
     * Explicit allowlist of non-sensitive Ungoogled Maps UI keys safe for JSON backup/restore.
     * Deliberately EXCLUDES proxy* (traffic hijack/LAN leakage), location_sharing_notice_accepted
     * (Google account email PII Set<String>), prev_* internal restore state, and account_pulled_at.
     */
    private static Map<String, PrefType> buildUngoogledAllowlist() {
        Map<String, PrefType> m = new HashMap<>();
        m.put(Shapes.KEY_RECT, PrefType.BOOL);
        m.put(Shapes.KEY_BLACK, PrefType.BOOL);
        m.put(Shapes.KEY_HIDE_ADS, PrefType.BOOL);
        m.put(Shapes.KEY_HIDE_EXPLORE, PrefType.BOOL);
        m.put(Shapes.KEY_HIDE_TABS, PrefType.BOOL);
        m.put(Shapes.KEY_HIDE_DIRECTORY, PrefType.BOOL);
        m.put(Shapes.KEY_HIDE_AI, PrefType.BOOL);
        m.put(Shapes.KEY_CAR_SATELLITE, PrefType.BOOL);
        m.put(Shapes.KEY_SATELLITE_STARTUP, PrefType.BOOL);
        m.put(Shapes.KEY_NAVATAR_KEEP, PrefType.BOOL);
        m.put(Shapes.KEY_HIDE_SCREENSHOT_SHARE, PrefType.BOOL);
        m.put(Shapes.KEY_LIGHT_MAP, PrefType.BOOL);
        m.put(Shapes.KEY_MAP_REGION, PrefType.STRING);
        m.put(Shapes.KEY_SPEEDING_CHIME, PrefType.INT);
        m.put(Shapes.KEY_HIGH_REFRESH, PrefType.BOOL);
        m.put(Shapes.KEY_BETTER_OFFLINE, PrefType.BOOL);
        m.put(Shapes.KEY_PLAY_LOCATION, PrefType.BOOL);
        m.put(Shapes.KEY_LOCATION_SOURCE, PrefType.STRING);
        m.put(Shapes.KEY_NAV_ZOOM, PrefType.BOOL);
        m.put("nav_tile_left", PrefType.INT);
        m.put("nav_tile_bottom", PrefType.INT);
        return Collections.unmodifiableMap(m);
    }

    public static Context getAppContext() {
        Context c = appContext;
        if (c != null) return c;
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Object app = at.getMethod("currentApplication").invoke(null);
            if (app instanceof Context) {
                appContext = (Context) app;
                return appContext;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static boolean safeBool(SharedPreferences p, String key, boolean defVal) {
        try { return p.getBoolean(key, defVal); } catch (ClassCastException ignored) { return defVal; }
    }

    private static int safeInt(SharedPreferences p, String key, int defVal) {
        try { return p.getInt(key, defVal); } catch (ClassCastException ignored) { return defVal; }
    }

    private static String safeString(SharedPreferences p, String key, String defVal) {
        try {
            String v = p.getString(key, defVal);
            return v != null ? v : defVal;
        } catch (ClassCastException ignored) {
            return defVal;
        }
    }

    public static void refresh(Context ctx) {
        if (ctx == null) return;
        try {
            Context app = ctx.getApplicationContext();
            if (app != null) appContext = app;
            else if (appContext == null) appContext = ctx;
            SharedPreferences p = prefs(ctx);
            MASTER_PAUSED = safeBool(p, KEY_MASTER_PAUSE, false);
            PIP_ENABLED = safeBool(p, KEY_PIP_ENABLED, true);
            NO_LIVE_UPDATE = noLiveUpdatePatched() && safeBool(p, KEY_NO_LIVE_UPDATE, false);
            KEEP_AWAKE = keepAwakePatched() && safeBool(p, KEY_KEEP_AWAKE, false);
            DISABLE_HAPTICS = disableHapticsPatched() && safeBool(p, KEY_DISABLE_HAPTICS, false);
            LIVE_HUD = liveHudPatched() && safeBool(p, KEY_LIVE_HUD, false);
            HUD_IMPERIAL = safeBool(p, KEY_HUD_IMPERIAL, false);
            CLEAN_SHARE = cleanSharePatched() && safeBool(p, KEY_CLEAN_SHARE, true);
            ELEVATE_NAV_BUTTONS = elevateNavButtonsPatched() && safeBool(p, KEY_ELEVATE_NAV_BUTTONS, true);
            ELEVATE_NAV_DP = clampDp(safeInt(p, KEY_ELEVATE_NAV_DP, defaultElevateNavDp()));
            SHOW_NAV_ICONS = showNavIconsPatched() && safeBool(p, KEY_SHOW_NAV_ICONS, true);
            NAVATAR_ALL_MODES = navatarAllModesPatched() && safeBool(p, KEY_NAVATAR_ALL_MODES, true);
            AA_ANY_MODE = aaAnyModePatched() && safeBool(p, KEY_AA_ANY_MODE, true);
            AA_ALWAYS_TWO_WHEELER = aaAnyModePatched() && safeBool(p, KEY_AA_ALWAYS_TWO_WHEELER, false);
            AA_SKIP_PRIVATE_CAR = aaAnyModePatched() && safeBool(p, KEY_AA_SKIP_PRIVATE_CAR, true);
            HOME_WORK_CHIPS = homeWorkChipsPatched() && safeBool(p, KEY_HOME_WORK_CHIPS, true);
            LABEL_SUGGESTIONS = labelSuggestionsPatched() && safeBool(p, KEY_LABEL_SUGGESTIONS, true);
            REVIEW_COUNTS = reviewCountsPatched() && safeBool(p, KEY_REVIEW_COUNTS, true);
            SYSTEM_VOICE = systemVoicePatched() && safeBool(p, KEY_SYSTEM_VOICE, false);
            BLITZER_MOBILE = blitzerMobilePatched() && safeBool(p, KEY_BLITZER_MOBILE, false);
            BYD_BATTERY_CARD = bydBatteryPatched() && safeBool(p, KEY_BYD_BATTERY_CARD, true);
            SHORT_LINK_EXPAND = shortLinkExpandPatched() && safeBool(p, KEY_SHORT_LINK_EXPAND, true);
            NAV_AUDIO_CHANNEL = navAudioRoutingPatched()
                    ? MapsAudioRouting.clampChannel(safeInt(p, KEY_NAV_AUDIO_CHANNEL, MapsAudioRouting.CHANNEL_AUTO_BYD))
                    : MapsAudioRouting.CHANNEL_STOCK;
            TTS_ENHANCEMENT = ttsEnhancePatched() && safeBool(p, KEY_TTS_ENHANCEMENT, true);
            BYD_MOTION_SENSORS = bydMotionSensorsPatched() && safeBool(p, KEY_BYD_MOTION_SENSORS, true);
            EV_BATTERY_ICON = evBatteryIconPatched() && safeBool(p, KEY_EV_BATTERY_ICON, true);
            BLOCK_UPDATES = updateBypassPatched() && safeBool(p, KEY_BLOCK_UPDATES, true);
            SPOOF_INSTALLER = installerSpoofPatched() && safeBool(p, KEY_SPOOF_INSTALLER, true);
            ALWAYS_SCALEBAR = alwaysScalebarPatched() && safeBool(p, KEY_ALWAYS_SCALEBAR, true);
            HIDE_LIVE_VIEW = hideLiveViewPatched() && safeBool(p, KEY_HIDE_LIVE_VIEW, false);
            UNLOCK_SPEED_LIMITS = unlockSpeedLimitsPatched() && safeBool(p, KEY_UNLOCK_SPEED_LIMITS, true);
            UNLOCK_3D_NAV = unlock3dNavPatched() && safeBool(p, KEY_UNLOCK_3D_NAV, true);
            VIRTUAL_LOC_MODE = virtualLocationPatched()
                    ? MapsVirtualLocation.clampMode(safeInt(p, KEY_VIRTUAL_LOC_MODE, MapsVirtualLocation.MODE_OFF))
                    : MapsVirtualLocation.MODE_OFF;
            VIRTUAL_LOC_JITTER_M = MapsVirtualLocation.clampJitterMeters(safeInt(p, KEY_VIRTUAL_LOC_JITTER_M, 500));
            VIRTUAL_LOC_COORDS = safeString(p, KEY_VIRTUAL_LOC_COORDS, "21.028511, 105.854165");
            APP_LOCK_ENABLED = appLockPatched() && safeBool(p, KEY_APP_LOCK_ENABLED, false);
            APP_LOCK_TIMEOUT_SEC = MapsAppLock.clampTimeoutSec(safeInt(p, KEY_APP_LOCK_TIMEOUT_SEC, 60));
            PRIVACY_SHIELD_MODE = privacyShieldPatched()
                    ? MapsPrivacyShield.clampMode(safeInt(p, KEY_PRIVACY_SHIELD_MODE, MapsPrivacyShield.MODE_OFF))
                    : MapsPrivacyShield.MODE_OFF;
            BRIGHTNESS_BOOST_PCT = screenComfortPatched()
                    ? MapsScreenComfort.clampBrightnessPct(safeInt(p, KEY_BRIGHTNESS_BOOST_PCT, 0))
                    : 0;
            NIGHT_DIMMER_PCT = screenComfortPatched()
                    ? MapsScreenComfort.clampNightDimmerPct(safeInt(p, KEY_NIGHT_DIMMER_PCT, 0))
                    : 0;
            ORIENTATION_MODE = displayControlPatched()
                    ? MapsDisplayControl.clampOrientationMode(safeInt(p, KEY_ORIENTATION_MODE, MapsDisplayControl.ORIENT_AUTO))
                    : MapsDisplayControl.ORIENT_AUTO;
            IMMERSIVE_MODE = displayControlPatched() && safeBool(p, KEY_IMMERSIVE_MODE, false);
            FONT_SCALE_PCT = fontScalePatched()
                    ? MapsMapUiTweaks.clampFontScalePct(safeInt(p, KEY_FONT_SCALE_PCT, 0))
                    : 0;
            DOUBLE_BACK_EXIT = doubleBackExitPatched() && safeBool(p, KEY_DOUBLE_BACK_EXIT, false);
            HIDE_WATERMARK = hideWatermarkPatched() && safeBool(p, KEY_HIDE_WATERMARK, false);
            DISABLE_VIDEO_AUTOPLAY = disableVideoAutoplayPatched() && safeBool(p, KEY_DISABLE_VIDEO_AUTOPLAY, true);
            DISABLE_SURVEYS = disableSurveysPatched() && safeBool(p, KEY_DISABLE_SURVEYS, true);
            ALLOW_OFFLINE_MOBILE = allowOfflineMobileDataPatched() && safeBool(p, KEY_ALLOW_OFFLINE_MOBILE, false);
            UNLOCK_SPEED_CAM_ALERTS = unlockSpeedCamAlertsPatched() && safeBool(p, KEY_UNLOCK_SPEED_CAM_ALERTS, true);
            HIDE_ASK_MAPS = hideAskMapsPatched() && safeBool(p, KEY_HIDE_ASK_MAPS, true);
            DENSITY_SCALE_PCT = customDensityPatched()
                    ? MapsMapUiTweaks.clampDensityScalePct(safeInt(p, KEY_DENSITY_SCALE_PCT, 0))
                    : 0;
            EXTERNAL_LINKS = externalLinksPatched() && safeBool(p, KEY_EXTERNAL_LINKS, true);
            AUTO_NIGHT_DIMMER = autoNightDimmerPatched() && safeBool(p, KEY_AUTO_NIGHT_DIMMER, false);
            AUTO_NIGHT_START_HR = MapsScreenComfort.clampHour(safeInt(p, KEY_AUTO_NIGHT_START_HR, 19));
            AUTO_NIGHT_END_HR = MapsScreenComfort.clampHour(safeInt(p, KEY_AUTO_NIGHT_END_HR, 6));
            TRIP_EV_MODE = safeBool(p, KEY_TRIP_EV_MODE, false);
            TRIP_CONSUMPTION_X10 = MapsTripComputer.clampConsumptionX10(safeInt(p, KEY_TRIP_CONSUMPTION_X10, TRIP_EV_MODE ? 160 : 75));
            TRIP_UNIT_PRICE = MapsTripComputer.clampUnitPrice(safeInt(p, KEY_TRIP_UNIT_PRICE, TRIP_EV_MODE ? 3500 : 22000));
            TRIP_CURRENCY = MapsTripComputer.normalizeCurrency(safeString(p, KEY_TRIP_CURRENCY, "VND"));
            String rawVm = safeString(p, KEY_VIETMAP_PROVIDER, "");
            VIETMAP_PROVIDER = MapsVietnamAlerts.isSupportedPackage(rawVm) ? rawVm : "";
            SPEED_ALERT_KMH = speedLimitAlertPatched()
                    ? MapsSpeedLimitAlert.clampLimitKmh(safeInt(p, KEY_SPEED_ALERT_KMH, 0))
                    : 0;
            SPEED_ALERT_SOUND = safeBool(p, KEY_SPEED_ALERT_SOUND, true);
            DRIVING_BREAK_MIN = drivingGuardPatched()
                    ? MapsDrivingGuard.clampBreakMinutes(safeInt(p, KEY_DRIVING_BREAK_MIN, 0))
                    : 0;
            THERMAL_SHIELD_ENABLED = thermalShieldPatched() && safeBool(p, KEY_THERMAL_SHIELD_ENABLED, false);
            THERMAL_THRESHOLD_C = MapsThermalShield.clampThresholdC(safeInt(p, KEY_THERMAL_THRESHOLD_C, MapsThermalShield.DEFAULT_THRESHOLD_C));
            THERMAL_AUTO_DIM = safeBool(p, KEY_THERMAL_AUTO_DIM, true);
            NIGHT_TINT_MODE = cockpitNightVisionPatched()
                    ? MapsScreenComfort.clampTintMode(safeInt(p, KEY_NIGHT_TINT_MODE, MapsScreenComfort.TINT_BLACK))
                    : MapsScreenComfort.TINT_BLACK;
            TUNNEL_AUTO_DIM = cockpitNightVisionPatched() && safeBool(p, KEY_TUNNEL_AUTO_DIM, false);
            NIGHT_DASHBOARD_DIMMER = nightDashboardDimmerPatched() && safeBool(p, KEY_NIGHT_DASHBOARD_DIMMER, false);
            NAV_THERMAL_GOVERNOR = navThermalGovernorPatched() && safeBool(p, KEY_NAV_THERMAL_GOVERNOR, true);
            BATTERY_SAVER_GPS_NOTICE = batterySaverGpsNoticePatched() && safeBool(p, KEY_BATTERY_SAVER_GPS_NOTICE, true);
            OFFLINE_TRIP_NOTES = offlineTripNotesPatched() && safeBool(p, KEY_OFFLINE_TRIP_NOTES, true);
            HIGH_CONTRAST_TURN_CARDS = highContrastTurnCardsPatched() && safeBool(p, KEY_HIGH_CONTRAST_TURN_CARDS, false);
        } catch (Throwable ignored) {}
    }

    public static int clampDp(int dp) {
        if (dp < 0) return 0;
        if (dp > 400) return 400;
        return dp;
    }

    public static boolean isMasterPaused() {
        return MASTER_PAUSED;
    }

    public static void setMasterPaused(Context ctx, boolean paused) {
        if (ctx == null) return;
        prefs(ctx).edit().putBoolean(KEY_MASTER_PAUSE, paused).commit();
        MASTER_PAUSED = paused;
        refresh(ctx);
        Shapes.refreshHideFlags(ctx);
    }

    public static boolean getBool(Context ctx, String key, boolean defVal) {
        if (ctx == null) return defVal;
        return safeBool(prefs(ctx), key, defVal);
    }

    public static void setBool(Context ctx, String key, boolean value) {
        if (ctx == null) return;
        prefs(ctx).edit().putBoolean(key, value).commit();
        refresh(ctx);
    }

    public static int getInt(Context ctx, String key, int defVal) {
        if (ctx == null) return defVal;
        return safeInt(prefs(ctx), key, defVal);
    }

    public static void setInt(Context ctx, String key, int value) {
        if (ctx == null) return;
        prefs(ctx).edit().putInt(key, value).commit();
        refresh(ctx);
    }

    public static String getString(Context ctx, String key, String defVal) {
        if (ctx == null) return defVal;
        return safeString(prefs(ctx), key, defVal);
    }

    public static void setString(Context ctx, String key, String value) {
        if (ctx == null) return;
        prefs(ctx).edit().putString(key, value != null ? value : "").commit();
        refresh(ctx);
    }

    /** Export allowlisted non-sensitive Zaxor + Ungoogled settings to JSON (excludes API keys, proxy config, emails, and internal state). */
    public static String exportSettingsJson(Context ctx) {
        if (ctx == null) return "{}";
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-maps-settings-v1");
            root.put("language", MapsI18n.getLanguageMode(ctx));

            JSONObject zaxor = new JSONObject();
            exportAllowlisted(prefs(ctx).getAll(), ZAXOR_ALLOWLIST, zaxor);
            root.put("zaxor", zaxor);

            JSONObject ungoogled = new JSONObject();
            SharedPreferences up = ctx.getSharedPreferences(Shapes.PREFS, Context.MODE_PRIVATE);
            exportAllowlisted(up.getAll(), UNGOOGLED_ALLOWLIST, ungoogled);
            root.put("ungoogled", ungoogled);
            return root.toString(2);
        } catch (Throwable t) {
            return "{}";
        }
    }

    static void exportAllowlisted(Map<String, ?> source, Map<String, PrefType> allowlist, JSONObject dest)
            throws org.json.JSONException {
        if (source == null) return;
        for (Map.Entry<String, ?> e : source.entrySet()) {
            String k = e.getKey();
            Object v = e.getValue();
            if (k == null || v == null || v instanceof Set || isSensitiveKey(k)) continue;
            PrefType expected = allowlist.get(k);
            if (expected == null) continue;
            if (expected == PrefType.BOOL && v instanceof Boolean) {
                dest.put(k, v);
            } else if (expected == PrefType.INT && v instanceof Integer) {
                dest.put(k, v);
            } else if (expected == PrefType.STRING && v instanceof String && ((String) v).length() <= MAX_STRING_VALUE_LEN) {
                dest.put(k, v);
            }
        }
    }

    /** Import allowlisted non-sensitive settings JSON safely with strict schema & type validation. Returns keys applied, or -1 on invalid JSON. */
    public static int importSettingsJson(Context ctx, String json) {
        if (ctx == null || json == null || json.length() > MAX_IMPORT_JSON_CHARS || json.trim().isEmpty()) return -1;
        try {
            JSONObject root = new JSONObject(json);
            if (!"zaxor-maps-settings-v1".equals(root.optString("schema"))) return -1;
            int count = 0;
            Object langObj = root.opt("language");
            if (langObj instanceof String) {
                String rawLang = ((String) langObj).trim();
                if (app.zaxor.aurora.AuroraI18n.isSupportedMode(rawLang)) {
                    String norm = app.zaxor.aurora.AuroraI18n.normalizeMode(rawLang);
                    MapsI18n.setLanguageMode(ctx, norm);
                    app.zaxor.aurora.AuroraConfig.setLanguageMode(ctx, norm);
                    count++;
                }
            }
            JSONObject zaxor = root.optJSONObject("zaxor");
            if (zaxor != null) {
                SharedPreferences.Editor ed = prefs(ctx).edit();
                count += applyAllowlisted(zaxor, ZAXOR_ALLOWLIST, ed, MAX_IMPORT_KEYS - count);
                ed.commit();
            }
            JSONObject ungoogled = root.optJSONObject("ungoogled");
            if (ungoogled != null) {
                SharedPreferences.Editor ed = ctx.getSharedPreferences(Shapes.PREFS, Context.MODE_PRIVATE).edit();
                count += applyAllowlisted(ungoogled, UNGOOGLED_ALLOWLIST, ed, MAX_IMPORT_KEYS - count);
                ed.commit();
            }
            refresh(ctx);
            Shapes.refreshHideFlags(ctx);
            return count;
        } catch (Throwable t) {
            return -1;
        }
    }

    private static int clampTilePos(int v) {
        if (v < 0) return 0;
        if (v > 4096) return 4096;
        return v;
    }

    private static boolean isValidMapRegion(String s) {
        if (s == null) return false;
        if (s.isEmpty()) return true;
        return s.length() == 2
                && s.charAt(0) >= 'A' && s.charAt(0) <= 'Z'
                && s.charAt(1) >= 'A' && s.charAt(1) <= 'Z';
    }

    private static boolean isValidLocationSource(String s) {
        return "android".equals(s) || "google".equals(s) || "microg".equals(s);
    }

    /** Shared strict validator for allowlisted JSON import values (used by both live import and tests). */
    private static Object sanitizeAllowlistedValue(String k, PrefType expected, Object v) {
        if (v == null || v == JSONObject.NULL) return null;
        if (expected == PrefType.BOOL && v instanceof Boolean) {
            return v;
        }
        if (expected == PrefType.INT && (v instanceof Integer || v instanceof Long)) {
            long raw = ((Number) v).longValue();
            if (raw < Integer.MIN_VALUE || raw > Integer.MAX_VALUE) return null;
            int iv = (int) raw;
            if (KEY_ELEVATE_NAV_DP.equals(k)) iv = clampDp(iv);
            else if (KEY_NAV_AUDIO_CHANNEL.equals(k)) iv = MapsAudioRouting.clampChannel(iv);
            else if (KEY_VIRTUAL_LOC_JITTER_M.equals(k)) iv = MapsVirtualLocation.clampJitterMeters(iv);
            else if (KEY_BRIGHTNESS_BOOST_PCT.equals(k)) iv = MapsScreenComfort.clampBrightnessPct(iv);
            else if (KEY_NIGHT_DIMMER_PCT.equals(k)) iv = MapsScreenComfort.clampNightDimmerPct(iv);
            else if (KEY_NIGHT_TINT_MODE.equals(k)) iv = MapsScreenComfort.clampTintMode(iv);
            else if (KEY_ORIENTATION_MODE.equals(k)) iv = MapsDisplayControl.clampOrientationMode(iv);
            else if (KEY_FONT_SCALE_PCT.equals(k)) iv = MapsMapUiTweaks.clampFontScalePct(iv);
            else if (KEY_DENSITY_SCALE_PCT.equals(k)) iv = MapsMapUiTweaks.clampDensityScalePct(iv);
            else if (KEY_AUTO_NIGHT_START_HR.equals(k) || KEY_AUTO_NIGHT_END_HR.equals(k)) iv = MapsScreenComfort.clampHour(iv);
            else if (KEY_TRIP_CONSUMPTION_X10.equals(k)) iv = MapsTripComputer.clampConsumptionX10(iv);
            else if (KEY_TRIP_UNIT_PRICE.equals(k)) iv = MapsTripComputer.clampUnitPrice(iv);
            else if (KEY_SPEED_ALERT_KMH.equals(k)) iv = MapsSpeedLimitAlert.clampLimitKmh(iv);
            else if (KEY_DRIVING_BREAK_MIN.equals(k)) iv = MapsDrivingGuard.clampBreakMinutes(iv);
            else if (KEY_THERMAL_THRESHOLD_C.equals(k)) iv = MapsThermalShield.clampThresholdC(iv);
            else if ("nav_tile_left".equals(k) || "nav_tile_bottom".equals(k)) iv = clampTilePos(iv);
            else if (Shapes.KEY_SPEEDING_CHIME.equals(k) && (iv < 0 || iv > 3)) return null;
            return iv;
        }
        if (expected == PrefType.STRING && v instanceof String) {
            String sv = (String) v;
            if (sv.length() > MAX_STRING_VALUE_LEN) return null;
            if (Shapes.KEY_MAP_REGION.equals(k) && !isValidMapRegion(sv)) return null;
            if (Shapes.KEY_LOCATION_SOURCE.equals(k) && !isValidLocationSource(sv)) return null;
            if (KEY_TRIP_CURRENCY.equals(k)) {
                if (!MapsTripComputer.isValidCurrency(sv)) return null;
                sv = MapsTripComputer.normalizeCurrency(sv);
            }
            if (KEY_VIETMAP_PROVIDER.equals(k) && !sv.isEmpty() && !MapsVietnamAlerts.isSupportedPackage(sv)) return null;
            return sv;
        }
        return null;
    }

    static int applyAllowlisted(JSONObject obj, Map<String, PrefType> allowlist,
                                SharedPreferences.Editor ed, int maxRemaining) {
        int count = 0;
        if (obj == null || maxRemaining <= 0) return 0;
        java.util.Iterator<String> it = obj.keys();
        while (it.hasNext() && count < maxRemaining) {
            String k = it.next();
            if (k == null || isSensitiveKey(k)) continue;
            PrefType expected = allowlist.get(k);
            if (expected == null) continue;
            Object clean = sanitizeAllowlistedValue(k, expected, obj.opt(k));
            if (clean == null) continue;
            if (expected == PrefType.BOOL) ed.putBoolean(k, (Boolean) clean);
            else if (expected == PrefType.INT) ed.putInt(k, (Integer) clean);
            else if (expected == PrefType.STRING) ed.putString(k, (String) clean);
            count++;
        }
        return count;
    }

    public static void resetAllDefaults(Context ctx) {
        if (ctx == null) return;
        MapsTripComputer.stop();
        MapsTripComputer.reset();
        MapsSpeedLimitAlert.resetState();
        MapsDrivingGuard.resetSession();
        MapsThermalShield.resetState();
        MapsQuickNotes.clearAll(ctx);
        SharedPreferences zp = prefs(ctx);
        boolean keepLock = safeBool(zp, KEY_APP_LOCK_ENABLED, false);
        int keepTimeout = safeInt(zp, KEY_APP_LOCK_TIMEOUT_SEC, 60);
        SharedPreferences.Editor zed = zp.edit().clear();
        if (keepLock) {
            zed.putBoolean(KEY_APP_LOCK_ENABLED, true);
            zed.putInt(KEY_APP_LOCK_TIMEOUT_SEC, MapsAppLock.clampTimeoutSec(keepTimeout));
        }
        zed.commit();
        SharedPreferences up = ctx.getSharedPreferences(Shapes.PREFS, Context.MODE_PRIVATE);
        SharedPreferences.Editor ued = up.edit();
        for (String k : up.getAll().keySet()) {
            if (k != null && !k.startsWith("prev_") && !"location_sharing_notice_accepted".equals(k)) {
                ued.remove(k);
            }
        }
        ued.commit();
        refresh(ctx);
        Shapes.refreshHideFlags(ctx);
    }

    static boolean isSensitiveKey(String key) {
        if (key == null) return true;
        String low = key.toLowerCase(Locale.ROOT);
        return low.contains("api_key") || low.contains("apikey") || low.contains("token")
                || low.contains("secret") || low.contains("password") || low.contains("auth")
                || low.contains("proxy") || low.contains("cred") || low.contains("cookie")
                || low.contains("email") || low.contains("account") || low.contains("notice_accepted")
                || low.startsWith("prev_") || low.contains("pulled_at") || low.startsWith("parking_")
                || low.startsWith("quick_notes_") || low.startsWith("trip_notes_")
                || low.contains("app_lock") || low.equals("master_pause") || low.contains("privacy_shield")
                || low.equals("virtual_loc_mode") || low.equals("virtual_loc_coords");
    }

    /** Pure-Java helper for unit tests verifying allowlist filtering without Android SharedPreferences. */
    static JSONObject filterExportForTest(Map<String, ?> source, boolean isUngoogled) throws org.json.JSONException {
        JSONObject out = new JSONObject();
        exportAllowlisted(source, isUngoogled ? UNGOOGLED_ALLOWLIST : ZAXOR_ALLOWLIST, out);
        return out;
    }

    /** Pure-Java helper for unit tests verifying strict typed allowlist import without Android SharedPreferences. */
    static Map<String, Object> validateImportForTest(String json) {
        if (json == null || json.length() > MAX_IMPORT_JSON_CHARS || json.trim().isEmpty()) return null;
        try {
            JSONObject root = new JSONObject(json);
            if (!"zaxor-maps-settings-v1".equals(root.optString("schema"))) return null;
            Map<String, Object> out = new LinkedHashMap<>();
            collectValid(root.optJSONObject("zaxor"), ZAXOR_ALLOWLIST, "zaxor.", out);
            collectValid(root.optJSONObject("ungoogled"), UNGOOGLED_ALLOWLIST, "ungoogled.", out);
            return out;
        } catch (Throwable t) {
            return null;
        }
    }

    private static void collectValid(JSONObject obj, Map<String, PrefType> allowlist,
                                     String prefix, Map<String, Object> out) {
        if (obj == null) return;
        java.util.Iterator<String> it = obj.keys();
        while (it.hasNext() && out.size() < MAX_IMPORT_KEYS) {
            String k = it.next();
            if (k == null || isSensitiveKey(k)) continue;
            PrefType expected = allowlist.get(k);
            if (expected == null) continue;
            Object clean = sanitizeAllowlistedValue(k, expected, obj.opt(k));
            if (clean != null) out.put(prefix + k, clean);
        }
    }

    /** Human-readable summary of all compiled/active Maps patches & live hook counters. */
    public static String buildDiagnosticReport(Context ctx) {
        StringBuilder sb = new StringBuilder();
        sb.append("Zaxor Google Maps Diagnostics\n");
        sb.append("Package: ").append(ctx != null ? ctx.getPackageName() : "?").append('\n');
        sb.append("Master Pause: ").append(MASTER_PAUSED ? "ON (Paused)" : "OFF (Active)").append('\n');
        sb.append("UI Language: ").append(MapsI18n.getLanguageMode(ctx)).append('\n');
        sb.append("\n[Active Patch Modules]\n");
        appendFlag(sb, "Black Theme", Shapes.blackThemePatched(), Shapes.BLACK);
        appendFlag(sb, "Light Map", Shapes.lightMapPatched(), Shapes.LIGHT_MAP);
        appendFlag(sb, "120Hz Refresh Rate", Shapes.highRefreshPatched(), Shapes.HIGH_REFRESH);
        appendFlag(sb, "Rectangle Shapes", Shapes.rectShapesPatched(), Shapes.RECT);
        appendFlag(sb, "Map Region", Shapes.mapRegionPatched(), !Shapes.MAP_REGION.isEmpty());
        appendFlag(sb, "Hide Ads & Sponsored", Shapes.hideAdsPatched(), Shapes.HIDE_ADS);
        appendFlag(sb, "Hide Explore Feed", Shapes.hideExplorePatched(), Shapes.HIDE_EXPLORE);
        appendFlag(sb, "Hide Bottom Tabs", Shapes.hideTabsPatched(), Shapes.HIDE_TABS);
        appendFlag(sb, "Hide Directory Suggestions", Shapes.hideDirectoryPatched(), Shapes.HIDE_DIRECTORY);
        appendFlag(sb, "Hide AI Summaries", Shapes.hideAiPatched(), Shapes.HIDE_AI);
        appendFlag(sb, "Hide Screenshot Share", Shapes.screenshotSharePatched(), Shapes.HIDE_SCREENSHOT_SHARE);
        appendFlag(sb, "Keep Screen Awake", keepAwakePatched(), KEEP_AWAKE);
        appendFlag(sb, "Disable Haptics", disableHapticsPatched(), DISABLE_HAPTICS);
        appendFlag(sb, "Live GPS HUD", liveHudPatched(), LIVE_HUD);
        appendFlag(sb, "Clean Share Links", cleanSharePatched(), CLEAN_SHARE);
        appendFlag(sb, "Picture-in-Picture Toggle", pipPatched(), PIP_ENABLED);
        appendFlag(sb, "No Live Update Notification", noLiveUpdatePatched(), NO_LIVE_UPDATE);
        appendFlag(sb, "Elevate Right Nav Buttons (" + ELEVATE_NAV_DP + "dp)", elevateNavButtonsPatched(), ELEVATE_NAV_BUTTONS);
        appendFlag(sb, "Zoom Controls in Nav", Shapes.navZoomPatched(), Shapes.NAV_ZOOM_BUTTONS);
        appendFlag(sb, "Show All Map Icons in Nav", showNavIconsPatched(), SHOW_NAV_ICONS);
        appendFlag(sb, "3D Vehicle All Travel Modes", navatarAllModesPatched(), NAVATAR_ALL_MODES);
        appendFlag(sb, "Review Counts in Nav Search", reviewCountsPatched(), REVIEW_COUNTS);
        appendFlag(sb, "Power Saving Mode", Shapes.powerSavingPatched(), true);
        appendFlag(sb, "Better Offline Maps", Shapes.betterOfflinePatched(), Shapes.BETTER_OFFLINE);
        appendFlag(sb, "Offline Saved Places", Shapes.localSavedPatched(), true);
        appendFlag(sb, "Home & Work Shortcuts", homeWorkChipsPatched(), HOME_WORK_CHIPS);
        appendFlag(sb, "Label Search Suggestions", labelSuggestionsPatched(), LABEL_SUGGESTIONS);
        appendFlag(sb, "Speeding Chime", Shapes.speedingChimePatched(), Shapes.SPEEDING_CHIME != 0);
        appendFlag(sb, "OSM Speed Cameras", Shapes.speedCamerasPatched(), true);
        appendFlag(sb, "Blitzer.de Live Mobile Cameras", blitzerMobilePatched(), BLITZER_MOBILE);
        appendFlag(sb, "Flock ALPR Cameras", Shapes.flockCamerasPatched(), true);
        appendFlag(sb, "Avoid Flock Cameras", Shapes.flockAvoidPatched(), true);
        appendFlag(sb, "Third-Party Road Alerts", Shapes.wazeAlertsPatched(), true);
        appendFlag(sb, "System TTS Voice", systemVoicePatched(), SYSTEM_VOICE);
        appendFlag(sb, "ElevenLabs AI Voice", elevenLabsPatched(), true);
        appendFlag(sb, "Android Auto Options", Shapes.carOptionsPatched(), Shapes.CAR_SATELLITE || Shapes.NAVATAR_KEEP);
        appendFlag(sb, "AA Any Travel Mode / 2-Wheeler", aaAnyModePatched(), AA_ANY_MODE);
        appendFlag(sb, "BYD EV Battery Card", bydBatteryPatched(), BYD_BATTERY_CARD);
        appendFlag(sb, "Device Certification Fix", deviceCertPatched(), true);
        appendFlag(sb, "Short Maps Link Expander", shortLinkExpandPatched(), SHORT_LINK_EXPAND);
        appendFlag(sb, "Navigation Audio Channel (" + NAV_AUDIO_CHANNEL + ")", navAudioRoutingPatched(), NAV_AUDIO_CHANNEL != MapsAudioRouting.CHANNEL_STOCK);
        appendFlag(sb, "Navigation TTS Warmup & Synth", ttsEnhancePatched(), TTS_ENHANCEMENT);
        appendFlag(sb, "BYD Dead-Reckoning IMU", bydMotionSensorsPatched(), BYD_MOTION_SENSORS);
        appendFlag(sb, "EV Arrival Battery Pill", evBatteryIconPatched(), EV_BATTERY_ICON);
        appendFlag(sb, "Bypass In-App Update Prompts", updateBypassPatched(), BLOCK_UPDATES);
        appendFlag(sb, "Spoof Play Store Installer", installerSpoofPatched(), SPOOF_INSTALLER);
        appendFlag(sb, "Always Show Scale Bar", alwaysScalebarPatched(), ALWAYS_SCALEBAR);
        appendFlag(sb, "Hide Live View AR Button", hideLiveViewPatched(), HIDE_LIVE_VIEW);
        appendFlag(sb, "Unlock Speed Limits Setting", unlockSpeedLimitsPatched(), UNLOCK_SPEED_LIMITS);
        appendFlag(sb, "Unlock 3D Buildings in Nav", unlock3dNavPatched(), UNLOCK_3D_NAV);
        appendFlag(sb, "Virtual GPS & Privacy Mask", virtualLocationPatched(), VIRTUAL_LOC_MODE != 0);
        appendFlag(sb, "GPX Trip Recorder & Toolkit", gpxRecorderPatched(), MapsGpxRecorder.isRecording());
        appendFlag(sb, "Biometric / PIN App Lock", appLockPatched(), APP_LOCK_ENABLED);
        appendFlag(sb, "Recents & Screenshot Shield", privacyShieldPatched(), PRIVACY_SHIELD_MODE != 0);
        appendFlag(sb, "Brightness Boost & Night Dimmer", screenComfortPatched(), BRIGHTNESS_BOOST_PCT > 0 || NIGHT_DIMMER_PCT > 0);
        appendFlag(sb, "Orientation & Immersive Mode", displayControlPatched(), ORIENTATION_MODE != 0 || IMMERSIVE_MODE);
        appendFlag(sb, "Custom UI Font Scale (" + FONT_SCALE_PCT + "%)", fontScalePatched(), FONT_SCALE_PCT > 0);
        appendFlag(sb, "Double-Back to Exit", doubleBackExitPatched(), DOUBLE_BACK_EXIT);
        appendFlag(sb, "Change Version Code", versionCodePatched(), true);
        appendFlag(sb, "Trust User CA Certificates", trustUserCertsPatched(), true);
        appendFlag(sb, "Hide Map Watermark", hideWatermarkPatched(), HIDE_WATERMARK);
        appendFlag(sb, "Disable Video Autoplay", disableVideoAutoplayPatched(), DISABLE_VIDEO_AUTOPLAY);
        appendFlag(sb, "Disable Surveys & Shake Feedback", disableSurveysPatched(), DISABLE_SURVEYS);
        appendFlag(sb, "Allow Offline Maps Over Mobile Data", allowOfflineMobileDataPatched(), ALLOW_OFFLINE_MOBILE);
        appendFlag(sb, "Unlock Speed-Cam Full Audio & Alerts", unlockSpeedCamAlertsPatched(), UNLOCK_SPEED_CAM_ALERTS);
        appendFlag(sb, "Hide Ask Maps & Gemini Search", hideAskMapsPatched(), HIDE_ASK_MAPS);
        appendFlag(sb, "Custom Display Density (" + DENSITY_SCALE_PCT + "%)", customDensityPatched(), DENSITY_SCALE_PCT > 0 && DENSITY_SCALE_PCT != 100);
        appendFlag(sb, "Open External Map Links", externalLinksPatched(), EXTERNAL_LINKS);
        appendFlag(sb, "Parking Spot Saver & Timer", parkingSpotPatched(), MapsParkingSpot.hasSpot(ctx));
        appendFlag(sb, "Trip Computer & Fuel/EV Cost", tripComputerPatched(), MapsTripComputer.isActive());
        appendFlag(sb, "Scheduled Auto Night Dimmer (" + AUTO_NIGHT_START_HR + "h-" + AUTO_NIGHT_END_HR + "h)", autoNightDimmerPatched(), AUTO_NIGHT_DIMMER);
        appendFlag(sb, "VietMap / WYN / Waze Mod Companion Setup", vietMapAlertsPatched(),
                !VIETMAP_PROVIDER.isEmpty() && MapsVietnamAlerts.isProviderInstalled(ctx, VIETMAP_PROVIDER));
        appendFlag(sb, "Personal Speed Limit Alert (" + SPEED_ALERT_KMH + " km/h)", speedLimitAlertPatched(), SPEED_ALERT_KMH > 0);
        appendFlag(sb, "Driving Fatigue & Break Guard (" + DRIVING_BREAK_MIN + "m)", drivingGuardPatched(), DRIVING_BREAK_MIN > 0);
        appendFlag(sb, "Battery Thermal Shield (" + THERMAL_THRESHOLD_C + "°C)", thermalShieldPatched(), THERMAL_SHIELD_ENABLED);
        appendFlag(sb, "Emergency SOS Location Card", emergencySosPatched(), !MASTER_PAUSED);
        appendFlag(sb, "Offline Quick Waypoint Notes (" + MapsQuickNotes.count(ctx) + ")", quickNotesPatched(), !MASTER_PAUSED);
        appendFlag(sb, "Digital Compass & Parked-Car Radar", compassRadarPatched(), !MASTER_PAUSED);
        appendFlag(sb, "Cockpit Night-Vision & Tunnel Dimmer (tint=" + NIGHT_TINT_MODE + ")", cockpitNightVisionPatched(), !MASTER_PAUSED && (NIGHT_TINT_MODE != 0 || TUNNEL_AUTO_DIM));
        appendFlag(sb, "Offline GPX Waypoint Importer", gpxWaypointImporterPatched(), !MASTER_PAUSED);
        appendFlag(sb, "1-Tap Driving Profiles", drivingProfilesPatched(), !MASTER_PAUSED);
        appendFlag(sb, "Night Driving OLED HUD Dimmer", nightDashboardDimmerPatched(), !MASTER_PAUSED && NIGHT_DASHBOARD_DIMMER);
        appendFlag(sb, "Thermal-Aware Nav Frame Governor", navThermalGovernorPatched(), !MASTER_PAUSED && NAV_THERMAL_GOVERNOR);
        appendFlag(sb, "Battery-Saver GPS Accuracy Pill", batterySaverGpsNoticePatched(), !MASTER_PAUSED && BATTERY_SAVER_GPS_NOTICE);
        appendFlag(sb, "Offline Route & Stop Notes Vault", offlineTripNotesPatched(), !MASTER_PAUSED && OFFLINE_TRIP_NOTES);
        appendFlag(sb, "High-Contrast Turn Cards (WCAG AA)", highContrastTurnCardsPatched(), !MASTER_PAUSED && HIGH_CONTRAST_TURN_CARDS);
        appendFlag(sb, "Location Provider Toggle", Shapes.locationSourcePatched(), true);
        appendFlag(sb, "HTTP Proxy", Shapes.proxyPatched(), ctx != null && !Shapes.proxy(ctx).isEmpty());
        appendFlag(sb, "MicroG-RE Mode", Shapes.microgPatched(), Shapes.microgPatched());

        sb.append("\n[Runtime Hook Hits]\n");
        Map<String, Integer> hits = snapshotHits();
        if (hits.isEmpty()) {
            sb.append("  (none recorded yet)\n");
        } else {
            for (Map.Entry<String, Integer> e : hits.entrySet()) {
                sb.append("  ").append(e.getKey()).append(": ").append(e.getValue()).append('\n');
            }
        }
        return sb.toString();
    }

    private static void appendFlag(StringBuilder sb, String name, boolean patched, boolean active) {
        if (!patched) return;
        sb.append("  [v] ").append(name).append(" -> ").append(active ? "ON" : "OFF").append('\n');
    }
}
