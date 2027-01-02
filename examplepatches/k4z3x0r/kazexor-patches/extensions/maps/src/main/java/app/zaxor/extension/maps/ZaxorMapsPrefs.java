/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.maps;

import app.zaxor.aurora.AuroraFlagLabStore;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Centralized runtime configuration, Master Pause, live diagnostics hit counters,
 * and typed JSON backup/restore (strictly excluding private keys, proxy creds, and location PII)
 * for KazeXor Maps X0R.
 */
public final class ZaxorMapsPrefs {
    public static final String PREFS_NAME = "zaxor_maps_prefs";

    // Active Maps X0R Preference Keys (Zero Dead Keys)
    public static final String KEY_MASTER_PAUSE = "master_pause";
    public static final String KEY_FLOATING_PILL = "maps_floating_pill";
    public static final String KEY_HIGH_REFRESH = "maps_high_refresh_120hz";
    public static final String KEY_PIP_ENABLED = "pip_enabled";
    public static final String KEY_NO_LIVE_UPDATE = "no_live_update";
    public static final String KEY_KEEP_AWAKE = "keep_awake";
    public static final String KEY_DISABLE_HAPTICS = "disable_haptics";
    public static final String KEY_LIVE_HUD = "live_hud";
    public static final String KEY_HUD_IMPERIAL = "hud_imperial";
    public static final String KEY_CLEAN_SHARE = "clean_share";
    public static final String KEY_SHORT_LINK_EXPAND = "short_link_expand";
    public static final String KEY_NAV_AUDIO_CHANNEL = "nav_audio_channel";
    public static final String KEY_TTS_ENHANCEMENT = "tts_enhancement";
    public static final String KEY_TTS_SYSTEM_ENGINE = "tts_system_engine";
    public static final String KEY_TRANSIT_VOICE_MODE = "transit_voice_mode";
    public static final String KEY_BLOCK_UPDATES = "block_updates";
    public static final String KEY_SPOOF_INSTALLER = "spoof_installer";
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
    public static final String KEY_DISABLE_SURVEYS = "disable_surveys";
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

    // Distilled Essence Keys (Suites #17, #18, #19)
    public static final String KEY_LOCAL_TIMELINE_ENABLED = "maps_local_timeline_enabled";
    public static final String KEY_SPEED_CAM_RADAR_ENABLED = "maps_speed_cam_radar_enabled";
    public static final String KEY_SPEED_CAM_RADIUS_M = "maps_speed_cam_radius_m";
    public static final String KEY_SPEEDING_CHIME_ENABLED = "maps_speeding_chime_enabled";
    public static final String KEY_EXTERNAL_ALERT_BRIDGE = "maps_external_alert_bridge";
    public static final String KEY_FLOATING_MEDIA_STRIP = "maps_floating_media_strip";
    public static final String KEY_MAP_REGION_CODE = "maps_region_code";
    public static final String KEY_JAVA_PROXY_TYPE = "maps_proxy_type";
    public static final String KEY_JAVA_PROXY_HOST = "maps_proxy_host";
    public static final String KEY_JAVA_PROXY_PORT = "maps_proxy_port";

    // KazeXor Apex Original Labs Keys (Suites #20, #21, #22, #23)
    public static final String KEY_WINDSHIELD_HUD_COLOR = "maps_windshield_hud_color";
    public static final String KEY_WINDSHIELD_MIRROR_DEFAULT = "maps_windshield_mirror_default";
    public static final String KEY_GFORCE_TELEMETRY_ENABLED = "maps_gforce_telemetry_enabled";
    public static final String KEY_IMPACT_SOS_GUARD = "maps_impact_sos_guard";
    public static final String KEY_GNSS_MONITOR_ENABLED = "maps_gnss_monitor_enabled";
    public static final String KEY_TUNNEL_DEAD_RECKONING = "maps_tunnel_dead_reckoning";

    // KazeXor UI, Theme, Community Alerts, Car Host & Deep Privacy Keys
    public static final String KEY_NAV_ZOOM_CONTROLS = "maps_nav_zoom_controls";
    public static final String KEY_SPEED_AUTO_ZOOM_TILT = "maps_speed_auto_zoom_tilt";
    public static final String KEY_SPEED_AUTO_ZOOM_CITY_KMH = "maps_speed_auto_zoom_city_kmh";
    public static final String KEY_ZOOM_CLUSTER_Y_PCT = "maps_zoom_cluster_y_pct";
    public static final String KEY_USER_HAZARD_REPORTS_JSON = "maps_user_hazard_reports_json";
    public static final String KEY_HIDE_ADS_CLUTTER = "maps_hide_ads_clutter";
    public static final String KEY_HIDE_SIGNIN_PROMPTS = "maps_hide_signin_prompts";
    public static final String KEY_TRIM_ACCOUNT_MENU = "maps_trim_account_menu";
    public static final String KEY_MAP_THEME_MODE = "maps_theme_mode";
    public static final String KEY_RECTANGLE_SHAPES = "maps_rectangle_shapes";
    public static final String KEY_BLUE_PIN_RETICLE = "maps_blue_pin_reticle";
    public static final String KEY_AVOID_FLOCK_CAMERAS = "maps_avoid_flock_cameras";
    public static final String KEY_BETTER_OFFLINE_MAPS = "maps_better_offline_maps";
    public static final String KEY_ANY_ANDROID_AUTO_HOST = "maps_any_android_auto_host";
    public static final String KEY_THIRD_PARTY_ALERT_BRIDGE = "maps_third_party_alert_bridge";
    public static final String KEY_REMOVE_TELEMETRY = "maps_remove_telemetry";
    public static final String KEY_LOCATION_PROVIDER_MODE = "maps_location_provider_mode";

    // KazeXor Apex Expansion Keys (13-Patch Complete Feature Parity Suite)
    public static final String KEY_COLLAPSE_SEARCH_START = "maps_collapse_search_start";
    public static final String KEY_ELEVATE_NAV_BUTTONS = "maps_elevate_nav_buttons";
    public static final String KEY_ELEVATE_NAV_BUTTONS_DP = "maps_elevate_nav_buttons_dp";
    public static final String KEY_HIDE_ASSISTANT_BUTTON = "maps_hide_assistant_button";
    public static final String KEY_FORCE_3D_BUILDINGS = "maps_force_3d_buildings";
    public static final String KEY_SHOW_ALL_NAV_ICONS = "maps_show_all_nav_icons";
    public static final String KEY_NAV_SEARCH_REVIEW_COUNTS = "maps_nav_search_review_counts";
    public static final String KEY_LABEL_SEARCH_SUGGESTIONS = "maps_label_search_suggestions";
    public static final String KEY_NAV_VEHICLE_AVATAR = "maps_nav_vehicle_avatar";
    public static final String KEY_SMOOTH_NAV_ARROW = "maps_smooth_nav_arrow";
    public static final String KEY_TUNNEL_ARROW_RHYTHM = "maps_tunnel_arrow_rhythm";
    public static final String KEY_SHOW_BATTERY_ICON = "maps_show_battery_icon";
    public static final String KEY_FORCE_SPEED_LIMIT_BADGE = "maps_force_speed_limit_badge";
    public static final String KEY_UNIVERSAL_MEDIA_LIVE_CARD = "maps_universal_media_live_card";
    public static final String KEY_FOLLOW_ANY_MEDIA_APP = "maps_follow_any_media_app";
    public static final String KEY_MEDIA_PANEL_CLOSABLE = "maps_media_panel_closable";
    public static final String KEY_DEEP_ACCOUNT_TRIM = "maps_deep_account_trim";
    public static final String KEY_POSITION_PRIORITY_MODE = "maps_position_priority_mode";
    public static final String KEY_OSM_LIVE_CAMERAS = "maps_osm_live_cameras";
    public static final String KEY_BLITZER_LIVE_CAMERAS = "maps_blitzer_live_cameras";
    public static final String KEY_ELEVENLABS_ENABLED = "maps_elevenlabs_enabled";
    public static final String KEY_ELEVENLABS_API_KEY = "maps_elevenlabs_api_key";
    public static final String KEY_ELEVENLABS_VOICE_ID = "maps_elevenlabs_voice_id";
    public static final String KEY_C5_TBT_BRIDGE = "maps_c5_tbt_bridge";
    public static final String KEY_AUTO_CATCHER_STATS = "maps_auto_catcher_stats";
    public static final String KEY_AA_ALLOW_ANY_TRAVEL_MODE = "maps_aa_allow_any_travel_mode";
    public static final String KEY_AA_ALWAYS_TWO_WHEELER = "maps_aa_always_two_wheeler";
    public static final String KEY_AA_SKIP_PRIVATE_CONNECTION = "maps_aa_skip_private_connection";
    public static final String KEY_AA_FIND_HUB_PEOPLE = "maps_aa_find_hub_people";
    public static final String KEY_BYD_EV_NAV_CARD = "maps_byd_ev_nav_card";
    public static final String KEY_BYD_GPS_ANTI_FLICKER = "maps_byd_gps_anti_flicker";
    public static final String KEY_BYD_GPS_INTERVAL_MS = "maps_byd_gps_interval_ms";
    public static final String KEY_BYD_NAV_VOICE_VOL_PCT = "maps_byd_nav_voice_vol_pct";

    // KazeXor Apex Ultimate Wave Keys (8-Patch 21-Feature Exclusive Suite)
    public static final String KEY_SPOOF_SIM_COUNTRY = "maps_spoof_sim_country";
    public static final String KEY_HIDE_BOTTOM_NAV_BAR = "maps_hide_bottom_nav_bar";
    public static final String KEY_HIDE_CATEGORY_CHIPS = "maps_hide_category_chips";
    public static final String KEY_HIDE_LIVE_VIEW_AR = "maps_hide_live_view_ar";
    public static final String KEY_AUTO_RECENTER_SEC = "maps_auto_recenter_sec";
    public static final String KEY_GPS_JOYSTICK_ENABLED = "maps_gps_joystick_enabled";
    public static final String KEY_GPS_JOYSTICK_STEP_M = "maps_gps_joystick_step_m";
    public static final String KEY_EPHEMERAL_PRIVACY_SESSION = "maps_ephemeral_privacy_session";
    public static final String KEY_SECTION_CONTROL_ENABLED = "maps_section_control_enabled";
    public static final String KEY_LIVE_WEATHER_PILL = "maps_live_weather_pill";
    public static final String KEY_WEATHER_INTERVAL_KM = "maps_weather_interval_km";
    public static final String KEY_SUN_GLARE_COMPASS = "maps_sun_glare_compass";
    public static final String KEY_RAIN_TOUCH_LOCK = "maps_rain_touch_lock";
    public static final String KEY_VOLUME_KEY_ZOOM = "maps_volume_key_zoom";
    public static final String KEY_STATIONARY_AUTO_DIM = "maps_stationary_auto_dim";

    // Patch presence markers (rewritten to return true at patch time — 53 Active / 0 Dead)
    public static boolean auroraHubPatched() { return false; }
    public static boolean floatingPillPatched() { return false; }
    public static boolean drivingProfilesPatched() { return false; }
    public static boolean highRefreshPatched() { return false; }
    public static boolean clonePackagePatched() { return false; }
    public static boolean microgBridgePatched() { return false; }
    public static boolean customBrandingPatched() { return false; }
    public static boolean versionCodePatched() { return false; }
    public static boolean trustUserCertsPatched() { return false; }
    public static boolean pipPatched() { return false; }
    public static boolean noLiveUpdatePatched() { return false; }
    public static boolean keepAwakePatched() { return false; }
    public static boolean disableHapticsPatched() { return false; }
    public static boolean liveHudPatched() { return false; }
    public static boolean cleanSharePatched() { return false; }
    public static boolean shortLinkExpandPatched() { return false; }
    public static boolean navAudioRoutingPatched() { return false; }
    public static boolean ttsEnhancePatched() { return false; }
    public static boolean updateBypassPatched() { return false; }
    public static boolean installerSpoofPatched() { return false; }
    public static boolean virtualLocationPatched() { return false; }
    public static boolean gpxRecorderPatched() { return false; }
    public static boolean appLockPatched() { return false; }
    public static boolean privacyShieldPatched() { return false; }
    public static boolean screenComfortPatched() { return false; }
    public static boolean displayControlPatched() { return false; }
    public static boolean fontScalePatched() { return false; }
    public static boolean doubleBackExitPatched() { return false; }
    public static boolean disableSurveysPatched() { return false; }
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
    public static boolean nightDashboardDimmerPatched() { return false; }
    public static boolean navThermalGovernorPatched() { return false; }
    public static boolean batterySaverGpsNoticePatched() { return false; }
    public static boolean offlineTripNotesPatched() { return false; }
    public static boolean highContrastTurnCardsPatched() { return false; }
    public static boolean localPlacesVaultPatched() { return false; }
    public static boolean speedCameraRadarPatched() { return false; }
    public static boolean oledPowerSaverPatched() { return false; }
    public static boolean floatingMediaStripPatched() { return false; }
    public static boolean regionProxyPatched() { return false; }
    public static boolean windshieldHudPatched() { return false; }
    public static boolean gForceTelemetryPatched() { return false; }
    public static boolean routeOptimizerAlarmPatched() { return false; }
    public static boolean gnssSkyplotPatched() { return false; }
    public static boolean navZoomControlsPatched() { return false; }
    public static boolean declutterUiPatched() { return false; }
    public static boolean amoledThemePatched() { return false; }
    public static boolean rectangleShapesPatched() { return false; }
    public static boolean bluePinPatched() { return false; }
    public static boolean communityAlertsPatched() { return false; }
    public static boolean offlineMapGuardPatched() { return false; }
    public static boolean carHostEvPatched() { return false; }
    public static boolean thirdPartyAlertPatched() { return false; }
    public static boolean deepTelemetryPatched() { return false; }
    public static boolean locationProviderPatched() { return false; }
    public static boolean phenotypeLabPatched() { return false; }
    public static boolean navLayoutPolishPatched() { return false; }
    public static boolean mapPoiDiscoveryPatched() { return false; }
    public static boolean vehicleAvatarPatched() { return false; }
    public static boolean hybridAndStatusPatched() { return false; }
    public static boolean universalMediaPanelPatched() { return false; }
    public static boolean accountVaultPatched() { return false; }
    public static boolean permissionPriorityPatched() { return false; }
    public static boolean legacyCertBackportPatched() { return false; }
    public static boolean onlineCameraFeedsPatched() { return false; }
    public static boolean elevenLabsVoicePatched() { return false; }
    public static boolean c5AndAutoCatcherPatched() { return false; }
    public static boolean androidAutoProPatched() { return false; }
    public static boolean bydAutomotivePatched() { return false; }
    public static boolean timelineRegionUnlockerPatched() { return false; }
    public static boolean ultraCleanCanvasPatched() { return false; }
    public static boolean joystickAndEphemeralPatched() { return false; }
    public static boolean sectionControlPatched() { return false; }
    public static boolean weatherAndSunGlarePatched() { return false; }
    public static boolean gloveLockHardwarePatched() { return false; }
    public static boolean obdVehicleLedgerPatched() { return false; }
    public static boolean surveyFieldToolkitPatched() { return false; }

    // Fast volatile mirrors refreshed on process start / activity attach / toggle write
    public static volatile boolean MASTER_PAUSED = false;
    public static volatile boolean FLOATING_PILL = false;
    public static volatile boolean HIGH_REFRESH = true;
    public static volatile boolean PIP_ENABLED = true;
    public static volatile boolean NO_LIVE_UPDATE = false;
    public static volatile boolean KEEP_AWAKE = false;
    public static volatile boolean DISABLE_HAPTICS = false;
    public static volatile boolean LIVE_HUD = false;
    public static volatile boolean HUD_IMPERIAL = false;
    public static volatile boolean CLEAN_SHARE = true;
    public static volatile boolean SHORT_LINK_EXPAND = true;
    public static volatile int NAV_AUDIO_CHANNEL = 0;
    public static volatile boolean TTS_ENHANCEMENT = true;
    public static volatile boolean TTS_SYSTEM_ENGINE = false;
    public static volatile int TRANSIT_VOICE_MODE = 0;
    public static volatile boolean BLOCK_UPDATES = true;
    public static volatile boolean SPOOF_INSTALLER = true;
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
    public static volatile boolean DISABLE_SURVEYS = true;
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
    public static volatile boolean LOCAL_TIMELINE_ENABLED = false;
    public static volatile boolean SPEED_CAM_RADAR_ENABLED = false;
    public static volatile int SPEED_CAM_RADIUS_M = 500;
    public static volatile boolean SPEEDING_CHIME_ENABLED = false;
    public static volatile boolean EXTERNAL_ALERT_BRIDGE = false;
    public static volatile boolean FLOATING_MEDIA_STRIP = false;
    public static volatile String MAP_REGION_CODE = "";
    public static volatile String JAVA_PROXY_TYPE = "DIRECT";
    public static volatile String JAVA_PROXY_HOST = "";
    public static volatile int JAVA_PROXY_PORT = 0;
    public static volatile int WINDSHIELD_HUD_COLOR = MapsWindshieldHudProjector.PALETTE_CYAN;
    public static volatile boolean WINDSHIELD_MIRROR_DEFAULT = true;
    public static volatile boolean GFORCE_TELEMETRY_ENABLED = false;
    public static volatile boolean IMPACT_SOS_GUARD = false;
    public static volatile boolean GNSS_MONITOR_ENABLED = false;
    public static volatile boolean TUNNEL_DEAD_RECKONING = true;
    public static volatile boolean NAV_ZOOM_CONTROLS = false;
    public static volatile boolean SPEED_AUTO_ZOOM_TILT = false;
    public static volatile int SPEED_AUTO_ZOOM_CITY_KMH = 50;
    public static volatile int ZOOM_CLUSTER_Y_PCT = 50;
    public static volatile boolean HIDE_ADS_CLUTTER = false;
    public static volatile boolean HIDE_SIGNIN_PROMPTS = false;
    public static volatile boolean TRIM_ACCOUNT_MENU = false;
    public static volatile String MAP_THEME_MODE = "system";
    public static volatile boolean RECTANGLE_SHAPES = false;
    public static volatile boolean BLUE_PIN_RETICLE = false;
    public static volatile boolean AVOID_FLOCK_CAMERAS = false;
    public static volatile boolean BETTER_OFFLINE_MAPS = false;
    public static volatile boolean ANY_ANDROID_AUTO_HOST = false;
    public static volatile boolean THIRD_PARTY_ALERT_BRIDGE = false;
    public static volatile boolean REMOVE_TELEMETRY = false;
    public static volatile String LOCATION_PROVIDER_MODE = "auto";
    public static volatile boolean COLLAPSE_SEARCH_START = false;
    public static volatile boolean ELEVATE_NAV_BUTTONS = false;
    public static volatile int ELEVATE_NAV_BUTTONS_DP = MapsNavLayoutPolishAndPoiEngine.DEFAULT_ELEVATE_DP;
    public static volatile boolean HIDE_ASSISTANT_BUTTON = false;
    public static volatile boolean FORCE_3D_BUILDINGS = false;
    public static volatile boolean SHOW_ALL_NAV_ICONS = false;
    public static volatile boolean NAV_SEARCH_REVIEW_COUNTS = false;
    public static volatile boolean LABEL_SEARCH_SUGGESTIONS = false;
    public static volatile int NAV_VEHICLE_AVATAR = MapsVehicleAvatarAndFreeformEngine.AVATAR_STOCK;
    public static volatile boolean SMOOTH_NAV_ARROW = false;
    public static volatile boolean TUNNEL_ARROW_RHYTHM = false;
    public static volatile boolean SHOW_BATTERY_ICON = false;
    public static volatile boolean FORCE_SPEED_LIMIT_BADGE = false;
    public static volatile boolean UNIVERSAL_MEDIA_LIVE_CARD = false;
    public static volatile boolean FOLLOW_ANY_MEDIA_APP = false;
    public static volatile boolean MEDIA_PANEL_CLOSABLE = true;
    public static volatile boolean DEEP_ACCOUNT_TRIM = false;
    public static volatile int POSITION_PRIORITY_MODE = MapsUniversalMediaAndAccountEngine.PRIORITY_AUTO;
    public static volatile boolean OSM_LIVE_CAMERAS = false;
    public static volatile boolean BLITZER_LIVE_CAMERAS = false;
    public static volatile boolean ELEVENLABS_ENABLED = false;
    public static volatile String ELEVENLABS_VOICE_ID = MapsOnlineCameraFeedAndVoiceEngine.DEFAULT_ELEVENLABS_VOICE_ID;
    public static volatile boolean C5_TBT_BRIDGE = false;
    public static volatile boolean AUTO_CATCHER_STATS = false;
    public static volatile boolean AA_ALLOW_ANY_TRAVEL_MODE = false;
    public static volatile boolean AA_ALWAYS_TWO_WHEELER = false;
    public static volatile boolean AA_SKIP_PRIVATE_CONNECTION = false;
    public static volatile boolean AA_FIND_HUB_PEOPLE = false;
    public static volatile boolean BYD_EV_NAV_CARD = false;
    public static volatile boolean BYD_GPS_ANTI_FLICKER = false;
    public static volatile int BYD_GPS_INTERVAL_MS = MapsBydAutomotiveEngine.DEFAULT_BYD_GPS_INTERVAL_MS;
    public static volatile int BYD_NAV_VOICE_VOL_PCT = 0;
    public static volatile String SPOOF_SIM_COUNTRY = "";
    public static volatile boolean HIDE_BOTTOM_NAV_BAR = false;
    public static volatile boolean HIDE_CATEGORY_CHIPS = false;
    public static volatile boolean HIDE_LIVE_VIEW_AR = false;
    public static volatile int AUTO_RECENTER_SEC = 0;
    public static volatile boolean GPS_JOYSTICK_ENABLED = false;
    public static volatile int GPS_JOYSTICK_STEP_M = 50;
    public static volatile boolean EPHEMERAL_PRIVACY_SESSION = false;
    public static volatile boolean SECTION_CONTROL_ENABLED = false;
    public static volatile boolean LIVE_WEATHER_PILL = false;
    public static volatile int WEATHER_INTERVAL_KM = 15;
    public static volatile boolean SUN_GLARE_COMPASS = false;
    public static volatile boolean RAIN_TOUCH_LOCK = false;
    public static volatile boolean VOLUME_KEY_ZOOM = false;
    public static volatile boolean STATIONARY_AUTO_DIM = false;

    private static final ConcurrentHashMap<String, AtomicInteger> HOOK_HITS = new ConcurrentHashMap<>();
    private static volatile Context appContext;

    private ZaxorMapsPrefs() {}

    /** Returns real {active, total} counts across actually patched runtime Maps X0R features (zero fabrication). */
    public static int[] countActiveAndPatched() {
        boolean[][] entries = {
            { floatingPillPatched(), FLOATING_PILL },
            { highRefreshPatched(), HIGH_REFRESH },
            { pipPatched(), !PIP_ENABLED },
            { noLiveUpdatePatched(), NO_LIVE_UPDATE },
            { keepAwakePatched(), KEEP_AWAKE },
            { disableHapticsPatched(), DISABLE_HAPTICS },
            { liveHudPatched(), LIVE_HUD },
            { cleanSharePatched(), CLEAN_SHARE },
            { shortLinkExpandPatched(), SHORT_LINK_EXPAND },
            { navAudioRoutingPatched(), NAV_AUDIO_CHANNEL != MapsAudioRouting.CHANNEL_STOCK && NAV_AUDIO_CHANNEL != MapsAudioRouting.CHANNEL_AUTO_BYD },
            { ttsEnhancePatched(), TTS_ENHANCEMENT },
            { ttsEnhancePatched(), TTS_SYSTEM_ENGINE },
            { updateBypassPatched(), BLOCK_UPDATES },
            { installerSpoofPatched(), SPOOF_INSTALLER },
            { virtualLocationPatched(), VIRTUAL_LOC_MODE != MapsVirtualLocation.MODE_OFF },
            { appLockPatched(), APP_LOCK_ENABLED },
            { privacyShieldPatched(), PRIVACY_SHIELD_MODE != MapsPrivacyShield.MODE_OFF },
            { screenComfortPatched(), BRIGHTNESS_BOOST_PCT > 0 || NIGHT_DIMMER_PCT > 0 },
            { displayControlPatched(), ORIENTATION_MODE != MapsDisplayControl.ORIENT_AUTO || IMMERSIVE_MODE },
            { fontScalePatched(), FONT_SCALE_PCT > 0 },
            { customDensityPatched(), DENSITY_SCALE_PCT > 0 },
            { doubleBackExitPatched(), DOUBLE_BACK_EXIT },
            { disableSurveysPatched(), DISABLE_SURVEYS },
            { externalLinksPatched(), EXTERNAL_LINKS },
            { autoNightDimmerPatched(), AUTO_NIGHT_DIMMER },
            { speedLimitAlertPatched(), SPEED_ALERT_KMH > 0 },
            { drivingGuardPatched(), DRIVING_BREAK_MIN > 0 },
            { thermalShieldPatched(), THERMAL_SHIELD_ENABLED },
            { cockpitNightVisionPatched(), TUNNEL_AUTO_DIM || NIGHT_TINT_MODE != MapsScreenComfort.TINT_BLACK },
            { nightDashboardDimmerPatched(), NIGHT_DASHBOARD_DIMMER },
            { navThermalGovernorPatched(), NAV_THERMAL_GOVERNOR },
            { batterySaverGpsNoticePatched(), BATTERY_SAVER_GPS_NOTICE },
            { offlineTripNotesPatched(), OFFLINE_TRIP_NOTES },
            { highContrastTurnCardsPatched(), HIGH_CONTRAST_TURN_CARDS },
            { localPlacesVaultPatched(), LOCAL_TIMELINE_ENABLED },
            { speedCameraRadarPatched(), SPEED_CAM_RADAR_ENABLED },
            { speedCameraRadarPatched(), SPEEDING_CHIME_ENABLED },
            { speedCameraRadarPatched(), EXTERNAL_ALERT_BRIDGE },
            { floatingMediaStripPatched(), FLOATING_MEDIA_STRIP },
            { regionProxyPatched(), !MAP_REGION_CODE.isEmpty() || !"DIRECT".equals(JAVA_PROXY_TYPE) },
            { windshieldHudPatched(), MapsWindshieldHudProjector.isActive() },
            { gForceTelemetryPatched(), GFORCE_TELEMETRY_ENABLED },
            { gForceTelemetryPatched(), IMPACT_SOS_GUARD },
            { gnssSkyplotPatched(), GNSS_MONITOR_ENABLED },
            { gnssSkyplotPatched(), TUNNEL_DEAD_RECKONING },
            { navZoomControlsPatched(), NAV_ZOOM_CONTROLS },
            { declutterUiPatched(), HIDE_ADS_CLUTTER },
            { declutterUiPatched(), HIDE_SIGNIN_PROMPTS },
            { declutterUiPatched(), TRIM_ACCOUNT_MENU },
            { amoledThemePatched(), !"system".equals(MAP_THEME_MODE) },
            { rectangleShapesPatched(), RECTANGLE_SHAPES },
            { bluePinPatched(), BLUE_PIN_RETICLE },
            { communityAlertsPatched(), AVOID_FLOCK_CAMERAS },
            { offlineMapGuardPatched(), BETTER_OFFLINE_MAPS },
            { carHostEvPatched(), ANY_ANDROID_AUTO_HOST },
            { thirdPartyAlertPatched(), THIRD_PARTY_ALERT_BRIDGE },
            { deepTelemetryPatched(), REMOVE_TELEMETRY },
            { locationProviderPatched(), !"auto".equals(LOCATION_PROVIDER_MODE) },
            { navLayoutPolishPatched(), COLLAPSE_SEARCH_START || ELEVATE_NAV_BUTTONS || HIDE_ASSISTANT_BUTTON },
            { mapPoiDiscoveryPatched(), FORCE_3D_BUILDINGS || SHOW_ALL_NAV_ICONS || NAV_SEARCH_REVIEW_COUNTS || LABEL_SEARCH_SUGGESTIONS },
            { vehicleAvatarPatched(), NAV_VEHICLE_AVATAR != MapsVehicleAvatarAndFreeformEngine.AVATAR_STOCK || SMOOTH_NAV_ARROW || TUNNEL_ARROW_RHYTHM },
            { hybridAndStatusPatched(), SHOW_BATTERY_ICON || FORCE_SPEED_LIMIT_BADGE || MapsThemeAndShapeEngine.MODE_HYBRID_DARK_UI_LIGHT_MAP.equals(MAP_THEME_MODE) },
            { universalMediaPanelPatched(), UNIVERSAL_MEDIA_LIVE_CARD || FOLLOW_ANY_MEDIA_APP },
            { accountVaultPatched(), DEEP_ACCOUNT_TRIM },
            { permissionPriorityPatched(), POSITION_PRIORITY_MODE != MapsUniversalMediaAndAccountEngine.PRIORITY_AUTO },
            { onlineCameraFeedsPatched(), OSM_LIVE_CAMERAS || BLITZER_LIVE_CAMERAS },
            { elevenLabsVoicePatched(), ELEVENLABS_ENABLED },
            { c5AndAutoCatcherPatched(), C5_TBT_BRIDGE || AUTO_CATCHER_STATS },
            { androidAutoProPatched(), AA_ALLOW_ANY_TRAVEL_MODE || AA_ALWAYS_TWO_WHEELER || AA_SKIP_PRIVATE_CONNECTION || AA_FIND_HUB_PEOPLE },
            { bydAutomotivePatched(), BYD_EV_NAV_CARD || BYD_GPS_ANTI_FLICKER || BYD_NAV_VOICE_VOL_PCT > 0 },
            { timelineRegionUnlockerPatched(), !SPOOF_SIM_COUNTRY.isEmpty() },
            { ultraCleanCanvasPatched(), HIDE_BOTTOM_NAV_BAR || HIDE_CATEGORY_CHIPS || HIDE_LIVE_VIEW_AR || AUTO_RECENTER_SEC > 0 },
            { joystickAndEphemeralPatched(), GPS_JOYSTICK_ENABLED || EPHEMERAL_PRIVACY_SESSION },
            { sectionControlPatched(), SECTION_CONTROL_ENABLED },
            { weatherAndSunGlarePatched(), LIVE_WEATHER_PILL || SUN_GLARE_COMPASS },
            { gloveLockHardwarePatched(), RAIN_TOUCH_LOCK || VOLUME_KEY_ZOOM || STATIONARY_AUTO_DIM },
        };
        int active = 0;
        int patchedTotal = 0;
        for (boolean[] e : entries) {
            if (e[0]) {
                patchedTotal++;
                if (!MASTER_PAUSED && e[1]) active++;
            }
        }
        return new int[] { active, patchedTotal };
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

    private static Map<String, PrefType> buildZaxorAllowlist() {
        Map<String, PrefType> m = new HashMap<>();
        m.put(KEY_FLOATING_PILL, PrefType.BOOL);
        m.put(KEY_HIGH_REFRESH, PrefType.BOOL);
        m.put(KEY_PIP_ENABLED, PrefType.BOOL);
        m.put(KEY_NO_LIVE_UPDATE, PrefType.BOOL);
        m.put(KEY_KEEP_AWAKE, PrefType.BOOL);
        m.put(KEY_DISABLE_HAPTICS, PrefType.BOOL);
        m.put(KEY_LIVE_HUD, PrefType.BOOL);
        m.put(KEY_HUD_IMPERIAL, PrefType.BOOL);
        m.put(KEY_CLEAN_SHARE, PrefType.BOOL);
        m.put(KEY_SHORT_LINK_EXPAND, PrefType.BOOL);
        m.put(KEY_NAV_AUDIO_CHANNEL, PrefType.INT);
        m.put(KEY_TTS_ENHANCEMENT, PrefType.BOOL);
        m.put(KEY_TTS_SYSTEM_ENGINE, PrefType.BOOL);
        m.put(KEY_TRANSIT_VOICE_MODE, PrefType.INT);
        m.put(KEY_BLOCK_UPDATES, PrefType.BOOL);
        m.put(KEY_SPOOF_INSTALLER, PrefType.BOOL);
        m.put(KEY_VIRTUAL_LOC_JITTER_M, PrefType.INT);
        m.put(KEY_BRIGHTNESS_BOOST_PCT, PrefType.INT);
        m.put(KEY_NIGHT_DIMMER_PCT, PrefType.INT);
        m.put(KEY_ORIENTATION_MODE, PrefType.INT);
        m.put(KEY_IMMERSIVE_MODE, PrefType.BOOL);
        m.put(KEY_FONT_SCALE_PCT, PrefType.INT);
        m.put(KEY_DOUBLE_BACK_EXIT, PrefType.BOOL);
        m.put(KEY_DISABLE_SURVEYS, PrefType.BOOL);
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
        m.put(KEY_LOCAL_TIMELINE_ENABLED, PrefType.BOOL);
        m.put(KEY_SPEED_CAM_RADAR_ENABLED, PrefType.BOOL);
        m.put(KEY_SPEED_CAM_RADIUS_M, PrefType.INT);
        m.put(KEY_SPEEDING_CHIME_ENABLED, PrefType.BOOL);
        m.put(KEY_EXTERNAL_ALERT_BRIDGE, PrefType.BOOL);
        m.put(KEY_FLOATING_MEDIA_STRIP, PrefType.BOOL);
        m.put(KEY_MAP_REGION_CODE, PrefType.STRING);
        m.put(KEY_WINDSHIELD_HUD_COLOR, PrefType.INT);
        m.put(KEY_WINDSHIELD_MIRROR_DEFAULT, PrefType.BOOL);
        m.put(KEY_GFORCE_TELEMETRY_ENABLED, PrefType.BOOL);
        m.put(KEY_IMPACT_SOS_GUARD, PrefType.BOOL);
        m.put(KEY_GNSS_MONITOR_ENABLED, PrefType.BOOL);
        m.put(KEY_TUNNEL_DEAD_RECKONING, PrefType.BOOL);
        m.put(KEY_NAV_ZOOM_CONTROLS, PrefType.BOOL);
        m.put(KEY_SPEED_AUTO_ZOOM_TILT, PrefType.BOOL);
        m.put(KEY_SPEED_AUTO_ZOOM_CITY_KMH, PrefType.INT);
        m.put(KEY_ZOOM_CLUSTER_Y_PCT, PrefType.INT);
        m.put(KEY_HIDE_ADS_CLUTTER, PrefType.BOOL);
        m.put(KEY_HIDE_SIGNIN_PROMPTS, PrefType.BOOL);
        m.put(KEY_TRIM_ACCOUNT_MENU, PrefType.BOOL);
        m.put(KEY_MAP_THEME_MODE, PrefType.STRING);
        m.put(KEY_RECTANGLE_SHAPES, PrefType.BOOL);
        m.put(KEY_BLUE_PIN_RETICLE, PrefType.BOOL);
        m.put(KEY_AVOID_FLOCK_CAMERAS, PrefType.BOOL);
        m.put(KEY_BETTER_OFFLINE_MAPS, PrefType.BOOL);
        m.put(KEY_ANY_ANDROID_AUTO_HOST, PrefType.BOOL);
        m.put(KEY_THIRD_PARTY_ALERT_BRIDGE, PrefType.BOOL);
        m.put(KEY_REMOVE_TELEMETRY, PrefType.BOOL);
        m.put(KEY_LOCATION_PROVIDER_MODE, PrefType.STRING);
        m.put(KEY_COLLAPSE_SEARCH_START, PrefType.BOOL);
        m.put(KEY_ELEVATE_NAV_BUTTONS, PrefType.BOOL);
        m.put(KEY_ELEVATE_NAV_BUTTONS_DP, PrefType.INT);
        m.put(KEY_HIDE_ASSISTANT_BUTTON, PrefType.BOOL);
        m.put(KEY_FORCE_3D_BUILDINGS, PrefType.BOOL);
        m.put(KEY_SHOW_ALL_NAV_ICONS, PrefType.BOOL);
        m.put(KEY_NAV_SEARCH_REVIEW_COUNTS, PrefType.BOOL);
        m.put(KEY_LABEL_SEARCH_SUGGESTIONS, PrefType.BOOL);
        m.put(KEY_NAV_VEHICLE_AVATAR, PrefType.INT);
        m.put(KEY_SMOOTH_NAV_ARROW, PrefType.BOOL);
        m.put(KEY_TUNNEL_ARROW_RHYTHM, PrefType.BOOL);
        m.put(KEY_SHOW_BATTERY_ICON, PrefType.BOOL);
        m.put(KEY_FORCE_SPEED_LIMIT_BADGE, PrefType.BOOL);
        m.put(KEY_UNIVERSAL_MEDIA_LIVE_CARD, PrefType.BOOL);
        m.put(KEY_FOLLOW_ANY_MEDIA_APP, PrefType.BOOL);
        m.put(KEY_MEDIA_PANEL_CLOSABLE, PrefType.BOOL);
        m.put(KEY_DEEP_ACCOUNT_TRIM, PrefType.BOOL);
        m.put(KEY_POSITION_PRIORITY_MODE, PrefType.INT);
        m.put(KEY_OSM_LIVE_CAMERAS, PrefType.BOOL);
        m.put(KEY_BLITZER_LIVE_CAMERAS, PrefType.BOOL);
        m.put(KEY_ELEVENLABS_VOICE_ID, PrefType.STRING);
        m.put(KEY_C5_TBT_BRIDGE, PrefType.BOOL);
        m.put(KEY_AUTO_CATCHER_STATS, PrefType.BOOL);
        m.put(KEY_AA_ALLOW_ANY_TRAVEL_MODE, PrefType.BOOL);
        m.put(KEY_AA_ALWAYS_TWO_WHEELER, PrefType.BOOL);
        m.put(KEY_AA_SKIP_PRIVATE_CONNECTION, PrefType.BOOL);
        m.put(KEY_AA_FIND_HUB_PEOPLE, PrefType.BOOL);
        m.put(KEY_BYD_EV_NAV_CARD, PrefType.BOOL);
        m.put(KEY_BYD_GPS_ANTI_FLICKER, PrefType.BOOL);
        m.put(KEY_BYD_GPS_INTERVAL_MS, PrefType.INT);
        m.put(KEY_BYD_NAV_VOICE_VOL_PCT, PrefType.INT);
        m.put(KEY_SPOOF_SIM_COUNTRY, PrefType.STRING);
        m.put(KEY_HIDE_BOTTOM_NAV_BAR, PrefType.BOOL);
        m.put(KEY_HIDE_CATEGORY_CHIPS, PrefType.BOOL);
        m.put(KEY_HIDE_LIVE_VIEW_AR, PrefType.BOOL);
        m.put(KEY_AUTO_RECENTER_SEC, PrefType.INT);
        m.put(KEY_GPS_JOYSTICK_ENABLED, PrefType.BOOL);
        m.put(KEY_GPS_JOYSTICK_STEP_M, PrefType.INT);
        m.put(KEY_EPHEMERAL_PRIVACY_SESSION, PrefType.BOOL);
        m.put(KEY_SECTION_CONTROL_ENABLED, PrefType.BOOL);
        m.put(KEY_LIVE_WEATHER_PILL, PrefType.BOOL);
        m.put(KEY_SUN_GLARE_COMPASS, PrefType.BOOL);
        m.put(KEY_RAIN_TOUCH_LOCK, PrefType.BOOL);
        m.put(KEY_VOLUME_KEY_ZOOM, PrefType.BOOL);
        m.put(KEY_STATIONARY_AUTO_DIM, PrefType.BOOL);
        // Deliberately exclude security/privacy-boundary keys (KEY_MASTER_PAUSE, KEY_APP_LOCK_*,
        // KEY_PRIVACY_SHIELD_MODE, KEY_VIRTUAL_LOC_MODE, KEY_VIRTUAL_LOC_COORDS, proxy_*,
        // local_places_*, local_timeline_*, quick_notes_*, trip_notes_*, parking_*) from JSON backup.
        return Collections.unmodifiableMap(m);
    }

    public static Context getAppContext() {
        Context c = appContext;
        if (c != null) return c;
        try {
            Class<?> at = app.zaxor.aurora.AuroraReflectCache.findClass("android.app.ActivityThread");
            if (at != null) {
                Object curApp = app.zaxor.aurora.AuroraReflectCache.invokeStatic(
                        at, "currentApplication", new Class<?>[0], new Object[0]);
                if (curApp instanceof Context) {
                    appContext = (Context) curApp;
                    return appContext;
                }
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
            AuroraFlagLabStore.registerContext(appContext);
            SharedPreferences p = prefs(ctx);
            MASTER_PAUSED = safeBool(p, KEY_MASTER_PAUSE, false);
            FLOATING_PILL = floatingPillPatched() && safeBool(p, KEY_FLOATING_PILL, false);
            HIGH_REFRESH = highRefreshPatched() && safeBool(p, KEY_HIGH_REFRESH, true);
            PIP_ENABLED = !pipPatched() || safeBool(p, KEY_PIP_ENABLED, true);
            NO_LIVE_UPDATE = noLiveUpdatePatched() && safeBool(p, KEY_NO_LIVE_UPDATE, false);
            KEEP_AWAKE = keepAwakePatched() && safeBool(p, KEY_KEEP_AWAKE, false);
            DISABLE_HAPTICS = disableHapticsPatched() && safeBool(p, KEY_DISABLE_HAPTICS, false);
            LIVE_HUD = liveHudPatched() && safeBool(p, KEY_LIVE_HUD, false);
            HUD_IMPERIAL = safeBool(p, KEY_HUD_IMPERIAL, false);
            CLEAN_SHARE = cleanSharePatched() && safeBool(p, KEY_CLEAN_SHARE, true);
            SHORT_LINK_EXPAND = shortLinkExpandPatched() && safeBool(p, KEY_SHORT_LINK_EXPAND, true);
            NAV_AUDIO_CHANNEL = navAudioRoutingPatched()
                    ? MapsAudioRouting.clampChannel(safeInt(p, KEY_NAV_AUDIO_CHANNEL, MapsAudioRouting.CHANNEL_AUTO_BYD))
                    : MapsAudioRouting.CHANNEL_STOCK;
            TTS_ENHANCEMENT = ttsEnhancePatched() && safeBool(p, KEY_TTS_ENHANCEMENT, true);
            TTS_SYSTEM_ENGINE = ttsEnhancePatched() && safeBool(p, KEY_TTS_SYSTEM_ENGINE, false);
            int rawTransitMode = safeInt(p, KEY_TRANSIT_VOICE_MODE, 0);
            TRANSIT_VOICE_MODE = (rawTransitMode >= 0 && rawTransitMode <= 3) ? rawTransitMode : 0;
            BLOCK_UPDATES = updateBypassPatched() && safeBool(p, KEY_BLOCK_UPDATES, true);
            SPOOF_INSTALLER = installerSpoofPatched() && safeBool(p, KEY_SPOOF_INSTALLER, true);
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
            DISABLE_SURVEYS = disableSurveysPatched() && safeBool(p, KEY_DISABLE_SURVEYS, true);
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
            LOCAL_TIMELINE_ENABLED = localPlacesVaultPatched() && safeBool(p, KEY_LOCAL_TIMELINE_ENABLED, false);
            SPEED_CAM_RADAR_ENABLED = speedCameraRadarPatched() && safeBool(p, KEY_SPEED_CAM_RADAR_ENABLED, false);
            SPEED_CAM_RADIUS_M = clampRadarRadiusM(safeInt(p, KEY_SPEED_CAM_RADIUS_M, 500));
            SPEEDING_CHIME_ENABLED = speedCameraRadarPatched() && safeBool(p, KEY_SPEEDING_CHIME_ENABLED, false);
            EXTERNAL_ALERT_BRIDGE = speedCameraRadarPatched() && safeBool(p, KEY_EXTERNAL_ALERT_BRIDGE, false);
            FLOATING_MEDIA_STRIP = floatingMediaStripPatched() && safeBool(p, KEY_FLOATING_MEDIA_STRIP, false);
            String rawRegion = safeString(p, KEY_MAP_REGION_CODE, "");
            MAP_REGION_CODE = (regionProxyPatched() && isValidMapRegion(rawRegion)) ? rawRegion : "";
            JAVA_PROXY_TYPE = regionProxyPatched() ? normalizeProxyType(safeString(p, KEY_JAVA_PROXY_TYPE, "DIRECT")) : "DIRECT";
            JAVA_PROXY_HOST = regionProxyPatched() ? safeString(p, KEY_JAVA_PROXY_HOST, "").trim() : "";
            JAVA_PROXY_PORT = regionProxyPatched() ? clampPort(safeInt(p, KEY_JAVA_PROXY_PORT, 0)) : 0;
            WINDSHIELD_HUD_COLOR = windshieldHudPatched()
                    ? MapsWindshieldHudProjector.clampPalette(safeInt(p, KEY_WINDSHIELD_HUD_COLOR, MapsWindshieldHudProjector.PALETTE_CYAN))
                    : MapsWindshieldHudProjector.PALETTE_CYAN;
            WINDSHIELD_MIRROR_DEFAULT = windshieldHudPatched() && safeBool(p, KEY_WINDSHIELD_MIRROR_DEFAULT, true);
            GFORCE_TELEMETRY_ENABLED = gForceTelemetryPatched() && safeBool(p, KEY_GFORCE_TELEMETRY_ENABLED, false);
            IMPACT_SOS_GUARD = gForceTelemetryPatched() && safeBool(p, KEY_IMPACT_SOS_GUARD, false);
            GNSS_MONITOR_ENABLED = gnssSkyplotPatched() && safeBool(p, KEY_GNSS_MONITOR_ENABLED, false);
            TUNNEL_DEAD_RECKONING = gnssSkyplotPatched() && safeBool(p, KEY_TUNNEL_DEAD_RECKONING, true);
            NAV_ZOOM_CONTROLS = navZoomControlsPatched() && safeBool(p, KEY_NAV_ZOOM_CONTROLS, false);
            SPEED_AUTO_ZOOM_TILT = navZoomControlsPatched() && safeBool(p, KEY_SPEED_AUTO_ZOOM_TILT, false);
            SPEED_AUTO_ZOOM_CITY_KMH = Math.max(20, Math.min(80, safeInt(p, KEY_SPEED_AUTO_ZOOM_CITY_KMH, 50)));
            ZOOM_CLUSTER_Y_PCT = Math.max(18, Math.min(82, safeInt(p, KEY_ZOOM_CLUSTER_Y_PCT, 50)));
            HIDE_ADS_CLUTTER = declutterUiPatched() && safeBool(p, KEY_HIDE_ADS_CLUTTER, false);
            HIDE_SIGNIN_PROMPTS = declutterUiPatched() && safeBool(p, KEY_HIDE_SIGNIN_PROMPTS, false);
            TRIM_ACCOUNT_MENU = declutterUiPatched() && safeBool(p, KEY_TRIM_ACCOUNT_MENU, false);
            MAP_THEME_MODE = amoledThemePatched()
                    ? MapsThemeAndShapeEngine.normalizeThemeMode(safeString(p, KEY_MAP_THEME_MODE, "system"))
                    : "system";
            RECTANGLE_SHAPES = rectangleShapesPatched() && safeBool(p, KEY_RECTANGLE_SHAPES, false);
            BLUE_PIN_RETICLE = bluePinPatched() && safeBool(p, KEY_BLUE_PIN_RETICLE, false);
            AVOID_FLOCK_CAMERAS = communityAlertsPatched() && safeBool(p, KEY_AVOID_FLOCK_CAMERAS, false);
            BETTER_OFFLINE_MAPS = offlineMapGuardPatched() && safeBool(p, KEY_BETTER_OFFLINE_MAPS, false);
            ANY_ANDROID_AUTO_HOST = carHostEvPatched() && safeBool(p, KEY_ANY_ANDROID_AUTO_HOST, false);
            THIRD_PARTY_ALERT_BRIDGE = thirdPartyAlertPatched() && safeBool(p, KEY_THIRD_PARTY_ALERT_BRIDGE, false);
            REMOVE_TELEMETRY = deepTelemetryPatched() && safeBool(p, KEY_REMOVE_TELEMETRY, false);
            LOCATION_PROVIDER_MODE = locationProviderPatched()
                    ? MapsDeepPrivacyAndLocationEngine.normalizeProviderMode(safeString(p, KEY_LOCATION_PROVIDER_MODE, "auto"))
                    : "auto";
            COLLAPSE_SEARCH_START = navLayoutPolishPatched() && safeBool(p, KEY_COLLAPSE_SEARCH_START, false);
            ELEVATE_NAV_BUTTONS = navLayoutPolishPatched() && safeBool(p, KEY_ELEVATE_NAV_BUTTONS, false);
            ELEVATE_NAV_BUTTONS_DP = MapsNavLayoutPolishAndPoiEngine.clampElevateDp(
                    safeInt(p, KEY_ELEVATE_NAV_BUTTONS_DP, MapsNavLayoutPolishAndPoiEngine.DEFAULT_ELEVATE_DP));
            HIDE_ASSISTANT_BUTTON = navLayoutPolishPatched() && safeBool(p, KEY_HIDE_ASSISTANT_BUTTON, false);
            FORCE_3D_BUILDINGS = mapPoiDiscoveryPatched() && safeBool(p, KEY_FORCE_3D_BUILDINGS, false);
            SHOW_ALL_NAV_ICONS = mapPoiDiscoveryPatched() && safeBool(p, KEY_SHOW_ALL_NAV_ICONS, false);
            NAV_SEARCH_REVIEW_COUNTS = mapPoiDiscoveryPatched() && safeBool(p, KEY_NAV_SEARCH_REVIEW_COUNTS, false);
            LABEL_SEARCH_SUGGESTIONS = mapPoiDiscoveryPatched() && safeBool(p, KEY_LABEL_SEARCH_SUGGESTIONS, false);
            NAV_VEHICLE_AVATAR = vehicleAvatarPatched()
                    ? MapsVehicleAvatarAndFreeformEngine.clampAvatarMode(safeInt(p, KEY_NAV_VEHICLE_AVATAR, 0))
                    : 0;
            SMOOTH_NAV_ARROW = vehicleAvatarPatched() && safeBool(p, KEY_SMOOTH_NAV_ARROW, false);
            TUNNEL_ARROW_RHYTHM = vehicleAvatarPatched() && safeBool(p, KEY_TUNNEL_ARROW_RHYTHM, false);
            SHOW_BATTERY_ICON = hybridAndStatusPatched() && safeBool(p, KEY_SHOW_BATTERY_ICON, false);
            FORCE_SPEED_LIMIT_BADGE = hybridAndStatusPatched() && safeBool(p, KEY_FORCE_SPEED_LIMIT_BADGE, false);
            UNIVERSAL_MEDIA_LIVE_CARD = universalMediaPanelPatched() && safeBool(p, KEY_UNIVERSAL_MEDIA_LIVE_CARD, false);
            FOLLOW_ANY_MEDIA_APP = universalMediaPanelPatched() && safeBool(p, KEY_FOLLOW_ANY_MEDIA_APP, false);
            MEDIA_PANEL_CLOSABLE = !universalMediaPanelPatched() || safeBool(p, KEY_MEDIA_PANEL_CLOSABLE, true);
            DEEP_ACCOUNT_TRIM = accountVaultPatched() && safeBool(p, KEY_DEEP_ACCOUNT_TRIM, false);
            POSITION_PRIORITY_MODE = permissionPriorityPatched()
                    ? MapsUniversalMediaAndAccountEngine.clampPositionPriority(safeInt(p, KEY_POSITION_PRIORITY_MODE, 0))
                    : 0;
            OSM_LIVE_CAMERAS = onlineCameraFeedsPatched() && safeBool(p, KEY_OSM_LIVE_CAMERAS, false);
            BLITZER_LIVE_CAMERAS = onlineCameraFeedsPatched() && safeBool(p, KEY_BLITZER_LIVE_CAMERAS, false);
            ELEVENLABS_ENABLED = elevenLabsVoicePatched() && safeBool(p, KEY_ELEVENLABS_ENABLED, false);
            ELEVENLABS_VOICE_ID = safeString(p, KEY_ELEVENLABS_VOICE_ID,
                    MapsOnlineCameraFeedAndVoiceEngine.DEFAULT_ELEVENLABS_VOICE_ID);
            C5_TBT_BRIDGE = c5AndAutoCatcherPatched() && safeBool(p, KEY_C5_TBT_BRIDGE, false);
            AUTO_CATCHER_STATS = c5AndAutoCatcherPatched() && safeBool(p, KEY_AUTO_CATCHER_STATS, false);
            AA_ALLOW_ANY_TRAVEL_MODE = androidAutoProPatched() && safeBool(p, KEY_AA_ALLOW_ANY_TRAVEL_MODE, false);
            AA_ALWAYS_TWO_WHEELER = androidAutoProPatched() && safeBool(p, KEY_AA_ALWAYS_TWO_WHEELER, false);
            AA_SKIP_PRIVATE_CONNECTION = androidAutoProPatched() && safeBool(p, KEY_AA_SKIP_PRIVATE_CONNECTION, false);
            AA_FIND_HUB_PEOPLE = androidAutoProPatched() && safeBool(p, KEY_AA_FIND_HUB_PEOPLE, false);
            BYD_EV_NAV_CARD = bydAutomotivePatched() && safeBool(p, KEY_BYD_EV_NAV_CARD, false);
            BYD_GPS_ANTI_FLICKER = bydAutomotivePatched() && safeBool(p, KEY_BYD_GPS_ANTI_FLICKER, false);
            BYD_GPS_INTERVAL_MS = MapsBydAutomotiveEngine.clampGpsIntervalMs(
                    safeInt(p, KEY_BYD_GPS_INTERVAL_MS, MapsBydAutomotiveEngine.DEFAULT_BYD_GPS_INTERVAL_MS));
            BYD_NAV_VOICE_VOL_PCT = MapsBydAutomotiveEngine.clampNavVolumePct(
                    safeInt(p, KEY_BYD_NAV_VOICE_VOL_PCT, 0));
            SPOOF_SIM_COUNTRY = timelineRegionUnlockerPatched()
                    ? MapsRegionAndChromeUltraEngine.normalizeSimCountry(safeString(p, KEY_SPOOF_SIM_COUNTRY, ""))
                    : "";
            HIDE_BOTTOM_NAV_BAR = ultraCleanCanvasPatched() && safeBool(p, KEY_HIDE_BOTTOM_NAV_BAR, false);
            HIDE_CATEGORY_CHIPS = ultraCleanCanvasPatched() && safeBool(p, KEY_HIDE_CATEGORY_CHIPS, false);
            HIDE_LIVE_VIEW_AR = ultraCleanCanvasPatched() && safeBool(p, KEY_HIDE_LIVE_VIEW_AR, false);
            AUTO_RECENTER_SEC = ultraCleanCanvasPatched()
                    ? Math.max(0, Math.min(30, safeInt(p, KEY_AUTO_RECENTER_SEC, 0))) : 0;
            GPS_JOYSTICK_ENABLED = joystickAndEphemeralPatched() && safeBool(p, KEY_GPS_JOYSTICK_ENABLED, false);
            GPS_JOYSTICK_STEP_M = Math.max(5, Math.min(500, safeInt(p, KEY_GPS_JOYSTICK_STEP_M, 50)));
            EPHEMERAL_PRIVACY_SESSION = joystickAndEphemeralPatched() && safeBool(p, KEY_EPHEMERAL_PRIVACY_SESSION, false);
            SECTION_CONTROL_ENABLED = sectionControlPatched() && safeBool(p, KEY_SECTION_CONTROL_ENABLED, false);
            LIVE_WEATHER_PILL = weatherAndSunGlarePatched() && safeBool(p, KEY_LIVE_WEATHER_PILL, false);
            SUN_GLARE_COMPASS = weatherAndSunGlarePatched() && safeBool(p, KEY_SUN_GLARE_COMPASS, false);
            RAIN_TOUCH_LOCK = gloveLockHardwarePatched() && safeBool(p, KEY_RAIN_TOUCH_LOCK, false);
            VOLUME_KEY_ZOOM = gloveLockHardwarePatched() && safeBool(p, KEY_VOLUME_KEY_ZOOM, false);
            STATIONARY_AUTO_DIM = gloveLockHardwarePatched() && safeBool(p, KEY_STATIONARY_AUTO_DIM, false);
        } catch (Throwable ignored) {}
    }

    public static int clampDp(int dp) {
        if (dp < 0) return 0;
        if (dp > 400) return 400;
        return dp;
    }

    public static int clampRadarRadiusM(int meters) {
        if (meters < 150) return 150;
        if (meters > 2000) return 2000;
        return meters;
    }

    public static int clampPort(int port) {
        if (port < 0 || port > 65535) return 0;
        return port;
    }

    public static String normalizeProxyType(String raw) {
        if (raw == null) return "DIRECT";
        String up = raw.trim().toUpperCase(Locale.ROOT);
        if ("HTTP".equals(up) || "SOCKS".equals(up)) return up;
        return "DIRECT";
    }

    public static boolean isValidMapRegion(String s) {
        if (s == null) return false;
        if (s.isEmpty()) return true;
        return s.length() == 2
                && s.charAt(0) >= 'A' && s.charAt(0) <= 'Z'
                && s.charAt(1) >= 'A' && s.charAt(1) <= 'Z';
    }

    public static boolean isMasterPaused() {
        return MASTER_PAUSED;
    }

    public static void setMasterPaused(Context ctx, boolean paused) {
        if (ctx == null) return;
        prefs(ctx).edit().putBoolean(KEY_MASTER_PAUSE, paused).apply();
        MASTER_PAUSED = paused;
        refresh(ctx);
    }

    public static boolean getBool(Context ctx, String key, boolean defVal) {
        if (ctx == null) return defVal;
        return safeBool(prefs(ctx), key, defVal);
    }

    public static void setBool(Context ctx, String key, boolean value) {
        if (ctx == null) return;
        prefs(ctx).edit().putBoolean(key, value).apply();
        refresh(ctx);
    }

    public static int getInt(Context ctx, String key, int defVal) {
        if (ctx == null) return defVal;
        return safeInt(prefs(ctx), key, defVal);
    }

    public static void setInt(Context ctx, String key, int value) {
        if (ctx == null) return;
        prefs(ctx).edit().putInt(key, value).apply();
        refresh(ctx);
    }

    public static String getString(Context ctx, String key, String defVal) {
        if (ctx == null) return defVal;
        return safeString(prefs(ctx), key, defVal);
    }

    public static void setString(Context ctx, String key, String value) {
        if (ctx == null) return;
        prefs(ctx).edit().putString(key, value != null ? value : "").apply();
        refresh(ctx);
    }

    /** Export allowlisted non-sensitive KazeXor Maps settings to JSON (excludes secrets, proxy config, and private coords). */
    public static String exportSettingsJson(Context ctx) {
        if (ctx == null) return "{}";
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-maps-settings-v1");
            root.put("language", MapsI18n.getLanguageMode(ctx));

            JSONObject zaxor = new JSONObject();
            exportAllowlisted(prefs(ctx).getAll(), ZAXOR_ALLOWLIST, zaxor);
            root.put("zaxor", zaxor);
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

    /** Import allowlisted non-sensitive settings JSON safely with strict schema & type validation. */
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
            refresh(ctx);
            return count;
        } catch (Throwable t) {
            return -1;
        }
    }

    private static Object sanitizeAllowlistedValue(String k, PrefType expected, Object v) {
        if (v == null || v == JSONObject.NULL) return null;
        if (expected == PrefType.BOOL && v instanceof Boolean) {
            return v;
        }
        if (expected == PrefType.INT && (v instanceof Integer || v instanceof Long)) {
            long raw = ((Number) v).longValue();
            if (raw < Integer.MIN_VALUE || raw > Integer.MAX_VALUE) return null;
            int iv = (int) raw;
            if (KEY_NAV_AUDIO_CHANNEL.equals(k)) iv = MapsAudioRouting.clampChannel(iv);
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
            else if (KEY_SPEED_CAM_RADIUS_M.equals(k)) iv = clampRadarRadiusM(iv);
            else if (KEY_WINDSHIELD_HUD_COLOR.equals(k)) iv = MapsWindshieldHudProjector.clampPalette(iv);
            return iv;
        }
        if (expected == PrefType.STRING && v instanceof String) {
            String sv = (String) v;
            if (sv.length() > MAX_STRING_VALUE_LEN) return null;
            if (KEY_TRIP_CURRENCY.equals(k)) {
                if (!MapsTripComputer.isValidCurrency(sv)) return null;
                sv = MapsTripComputer.normalizeCurrency(sv);
            }
            if (KEY_VIETMAP_PROVIDER.equals(k) && !sv.isEmpty() && !MapsVietnamAlerts.isSupportedPackage(sv)) return null;
            if (KEY_MAP_REGION_CODE.equals(k) && !isValidMapRegion(sv)) return null;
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
        refresh(ctx);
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
                || low.startsWith("local_places_") || low.startsWith("local_timeline_")
                || low.contains("app_lock") || low.equals("master_pause") || low.contains("privacy_shield")
                || low.equals("virtual_loc_mode") || low.equals("virtual_loc_coords");
    }

    /** Pure-Java helper for unit tests verifying allowlist filtering without Android SharedPreferences. */
    static JSONObject filterExportForTest(Map<String, ?> source, boolean unusedLegacyFlag) throws org.json.JSONException {
        JSONObject out = new JSONObject();
        exportAllowlisted(source, ZAXOR_ALLOWLIST, out);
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
        sb.append("Runtime: ").append(MapsAndroid18CompatGuard.androidRuntimeSummary()).append('\n');
        sb.append("Package: ").append(ctx != null ? ctx.getPackageName() : "?").append('\n');
        sb.append("Location Router: ").append(MapsApiIdentityBridge.locationRouterSummary()).append('\n');
        sb.append("AMOLED Theme Mode: ").append(MAP_THEME_MODE).append('\n');
        sb.append("Offline Maps Guard: ").append(MapsCommunityAlertsAndOfflineEngine.offlineGuardSummary(false)).append('\n');
        sb.append("Master Pause: ").append(MASTER_PAUSED ? "ON (Paused)" : "OFF (Active)").append('\n');
        sb.append("UI Language: ").append(MapsI18n.getLanguageMode(ctx)).append('\n');
        sb.append("\n[Active Patch Modules]\n");
        appendFlag(sb, "Maps Aurora Aurora v5.1 Hub", auroraHubPatched(), true);
        appendFlag(sb, "Floating Hub Pill", floatingPillPatched(), FLOATING_PILL);
        appendFlag(sb, "120Hz High Refresh Rate", highRefreshPatched(), HIGH_REFRESH);
        appendFlag(sb, "Clone Package", clonePackagePatched(), true);
        appendFlag(sb, "MicroG Bridge", microgBridgePatched(), true);
        appendFlag(sb, "Custom Branding & Vector Icons", customBrandingPatched(), true);
        appendFlag(sb, "Keep Screen Awake", keepAwakePatched(), KEEP_AWAKE);
        appendFlag(sb, "Disable Haptics", disableHapticsPatched(), DISABLE_HAPTICS);
        appendFlag(sb, "Live GPS HUD & Elevation/Slope", liveHudPatched(), LIVE_HUD);
        appendFlag(sb, "Clean Share Links", cleanSharePatched(), CLEAN_SHARE);
        appendFlag(sb, "Picture-in-Picture Toggle", pipPatched(), PIP_ENABLED);
        appendFlag(sb, "No Live Update Notification", noLiveUpdatePatched(), NO_LIVE_UPDATE);
        appendFlag(sb, "Short Maps Link Expander", shortLinkExpandPatched(), SHORT_LINK_EXPAND);
        appendFlag(sb, "Navigation Audio Channel (" + NAV_AUDIO_CHANNEL + ")", navAudioRoutingPatched(), NAV_AUDIO_CHANNEL != MapsAudioRouting.CHANNEL_STOCK);
        appendFlag(sb, "Navigation TTS Warmup & System Engine", ttsEnhancePatched(), TTS_ENHANCEMENT);
        appendFlag(sb, "Bypass In-App Update Prompts", updateBypassPatched(), BLOCK_UPDATES);
        appendFlag(sb, "Spoof Play Store Installer", installerSpoofPatched(), SPOOF_INSTALLER);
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
        appendFlag(sb, "Custom Display Density (" + DENSITY_SCALE_PCT + "%)", customDensityPatched(), DENSITY_SCALE_PCT > 0 && DENSITY_SCALE_PCT != 100);
        appendFlag(sb, "Open External Map Links", externalLinksPatched(), EXTERNAL_LINKS);
        appendFlag(sb, "Parking Spot Saver & Timer", parkingSpotPatched(), MapsParkingSpot.hasSpot(ctx));
        appendFlag(sb, "Trip Computer, Fuel Range & Split-Fare", tripComputerPatched(), MapsTripComputer.isActive());
        appendFlag(sb, "Scheduled Auto Night Dimmer (" + AUTO_NIGHT_START_HR + "h-" + AUTO_NIGHT_END_HR + "h)", autoNightDimmerPatched(), AUTO_NIGHT_DIMMER);
        appendFlag(sb, "VietMap / WYN Companion Widget Bridge", vietMapAlertsPatched(),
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
        appendFlag(sb, "Local Saved Places, Home/Work & Timeline", localPlacesVaultPatched(), !MASTER_PAUSED);
        appendFlag(sb, "Offline OSM Speed Camera, ALPR & Chime (" + SPEED_CAM_RADIUS_M + "m)", speedCameraRadarPatched(), SPEED_CAM_RADAR_ENABLED || SPEEDING_CHIME_ENABLED);
        appendFlag(sb, "OLED Minimal Driving Power-Saver", oledPowerSaverPatched(), !MASTER_PAUSED);
        appendFlag(sb, "Compact Floating Media Strip", floatingMediaStripPatched(), FLOATING_MEDIA_STRIP);
        appendFlag(sb, "Map Region (" + (MAP_REGION_CODE.isEmpty() ? "AUTO" : MAP_REGION_CODE) + ") & Proxy (" + JAVA_PROXY_TYPE + ")", regionProxyPatched(), !MAP_REGION_CODE.isEmpty() || !"DIRECT".equals(JAVA_PROXY_TYPE));
        appendFlag(sb, "Windshield HUD Mirror Projection", windshieldHudPatched(), !MASTER_PAUSED && MapsWindshieldHudProjector.isActive());
        appendFlag(sb, "G-Force Friction Circle, Lean & Impact Guard", gForceTelemetryPatched(), !MASTER_PAUSED && (GFORCE_TELEMETRY_ENABLED || IMPACT_SOS_GUARD));
        appendFlag(sb, "Offline Multi-Stop Route Optimizer & Arrival Alarm (" + MapsGeoFenceAndDestinationWakeAlarmEngine.activeAlarmCount(ctx) + ")", routeOptimizerAlarmPatched(), !MASTER_PAUSED);
        appendFlag(sb, "GNSS Skyplot Radar & Tunnel Dead-Reckoning", gnssSkyplotPatched(), !MASTER_PAUSED && (GNSS_MONITOR_ENABLED || TUNNEL_DEAD_RECKONING));
        appendFlag(sb, "Collapsed Search & Elevated Nav Controls", navLayoutPolishPatched(), !MASTER_PAUSED && (COLLAPSE_SEARCH_START || ELEVATE_NAV_BUTTONS || HIDE_ASSISTANT_BUTTON));
        appendFlag(sb, "Full POI Icons, 3D Buildings & Review Badges", mapPoiDiscoveryPatched(), !MASTER_PAUSED && (FORCE_3D_BUILDINGS || SHOW_ALL_NAV_ICONS || NAV_SEARCH_REVIEW_COUNTS || LABEL_SEARCH_SUGGESTIONS));
        appendFlag(sb, "Universal Nav Vehicle Avatar & Smooth Arrow", vehicleAvatarPatched(), !MASTER_PAUSED && (NAV_VEHICLE_AVATAR != 0 || SMOOTH_NAV_ARROW || TUNNEL_ARROW_RHYTHM));
        appendFlag(sb, "Hybrid Theme, Freeform Window & Status Strip", hybridAndStatusPatched(), !MASTER_PAUSED && (SHOW_BATTERY_ICON || FORCE_SPEED_LIMIT_BADGE));
        appendFlag(sb, "Native Media Panel & Morphe YTM Bridge", universalMediaPanelPatched(), !MASTER_PAUSED && (UNIVERSAL_MEDIA_LIVE_CARD || FOLLOW_ANY_MEDIA_APP));
        appendFlag(sb, "Account Trimmer, Switcher & Map Data Vault", accountVaultPatched(), !MASTER_PAUSED && DEEP_ACCOUNT_TRIM);
        appendFlag(sb, "Manifest Permission Trimmer & Position Priority", permissionPriorityPatched(), !MASTER_PAUSED && POSITION_PRIORITY_MODE != 0);
        appendFlag(sb, "Device Certification & Android 9/10 Backport", legacyCertBackportPatched(), true);
        appendFlag(sb, "Live Online Speed & Red-Light Cameras (OSM/Blitzer)", onlineCameraFeedsPatched(), !MASTER_PAUSED && (OSM_LIVE_CAMERAS || BLITZER_LIVE_CAMERAS));
        appendFlag(sb, "ElevenLabs AI Navigation Voice", elevenLabsVoicePatched(), !MASTER_PAUSED && ELEVENLABS_ENABLED);
        appendFlag(sb, "C5 External Display TBT & Auto-Catcher", c5AndAutoCatcherPatched(), !MASTER_PAUSED && (C5_TBT_BRIDGE || AUTO_CATCHER_STATS));
        appendFlag(sb, "Android Auto Two-Wheeler & Any Travel Mode", androidAutoProPatched(), !MASTER_PAUSED && (AA_ALLOW_ANY_TRAVEL_MODE || AA_ALWAYS_TWO_WHEELER));
        appendFlag(sb, "BYD DiLink EV Card, GPS Stability & Audio", bydAutomotivePatched(), !MASTER_PAUSED && (BYD_EV_NAV_CARD || BYD_GPS_ANTI_FLICKER));
        appendFlag(sb, "Timeline Region & SIM Country Unlocker", timelineRegionUnlockerPatched(), !MASTER_PAUSED && !SPOOF_SIM_COUNTRY.isEmpty());
        appendFlag(sb, "Ultra-Clean Full-Bleed Canvas & Auto-Recenter", ultraCleanCanvasPatched(), !MASTER_PAUSED && (HIDE_BOTTOM_NAV_BAR || HIDE_CATEGORY_CHIPS || HIDE_LIVE_VIEW_AR || AUTO_RECENTER_SEC > 0));
        appendFlag(sb, "Floating GPS Joystick & Ephemeral Session", joystickAndEphemeralPatched(), !MASTER_PAUSED && (GPS_JOYSTICK_ENABLED || EPHEMERAL_PRIVACY_SESSION));
        appendFlag(sb, "Average Speed Section Control & Late Guard", sectionControlPatched(), !MASTER_PAUSED && SECTION_CONTROL_ENABLED);
        appendFlag(sb, "Live Open-Meteo Weather & Sun-Glare Compass", weatherAndSunGlarePatched(), !MASTER_PAUSED && (LIVE_WEATHER_PILL || SUN_GLARE_COMPASS));
        appendFlag(sb, "Rain Touch Lock, Vol-Key Zoom & Stationary Dim", gloveLockHardwarePatched(), !MASTER_PAUSED && (RAIN_TOUCH_LOCK || VOLUME_KEY_ZOOM || STATIONARY_AUTO_DIM));
        appendFlag(sb, "Universal OBD-II Telemetry & Vehicle Ledger", obdVehicleLedgerPatched(), !MASTER_PAUSED);
        appendFlag(sb, "Pro Survey VN-2000/UTM, Ruler & Convoy Toolkit", surveyFieldToolkitPatched(), !MASTER_PAUSED);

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
