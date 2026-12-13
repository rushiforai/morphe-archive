/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixSettings.java
package app.zaxor.extension.netflix;

import app.zaxor.aurora.AuroraFlagLabStore;

import app.zaxor.aurora.AuroraReflectCache;
import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central state manager for Zaxor Netflix patches. Safe before {@link #init(Context)} completes
 * and supports pure-JVM unit tests via in-memory fallback.
 */
public final class NetflixSettings {

    public static final String PREFS_NAME = "zaxor_netflix_patches";

    public static final String KEY_PAUSED = "nf_master_paused";
    public static final String KEY_LANGUAGE = "nf_language";

    // Auto-skip sub-options
    public static final String KEY_SKIP_INTROS = "nf_skip_intros";
    public static final String KEY_SKIP_RECAPS = "nf_skip_recaps";
    public static final String KEY_SKIP_CUSTOM = "nf_skip_custom";
    public static final String KEY_AUTO_NEXT_EPISODE = "nf_auto_next_episode";

    // Autoplay sub-options
    public static final String KEY_DISABLE_PREVIEWS = "nf_disable_previews";
    public static final String KEY_DISABLE_NEXT_EPISODE = "nf_disable_next_episode";

    // Hold speed & double-tap seek sub-options
    public static final String KEY_HOLD_SPEED_X10 = "nf_hold_speed_x10"; // 15=1.5x, 20=2.0x, 25=2.5x, 30=3.0x
    public static final String KEY_SEEK_STEP_SECONDS = "nf_seek_step_seconds"; // 5, 10, 15, 20, 30

    // Nav tabs visibility sub-options (true = hide tab)
    public static final String KEY_HIDE_TAB_CLIPS = "nf_hide_tab_clips";
    public static final String KEY_HIDE_TAB_UPNEXT = "nf_hide_tab_upnext";
    public static final String KEY_HIDE_TAB_SEARCH = "nf_hide_tab_search";
    public static final String KEY_HIDE_TAB_MY_NETFLIX = "nf_hide_tab_my_netflix";
    public static final String KEY_HIDE_TAB_GAMES = "nf_hide_tab_games";
    public static final String KEY_FAVORITE_GENRES = "nf_favorite_genres";
    public static final String KEY_WATCH_GUARD_MINUTES = "nf_watch_guard_minutes";
    public static final String KEY_APP_LOCK_TIMEOUT_SEC = "nf_app_lock_timeout_sec";

    // Appearance sub-options
    public static final String KEY_AMOLED_ELEVATED = "nf_amoled_elevated";

    // Privacy sub-options
    public static final String KEY_SPOOF_ANDROID_ID = "nf_spoof_android_id";
    public static final String KEY_SPOOF_WIFI = "nf_spoof_wifi";
    public static final String KEY_HIDE_VPN = "nf_hide_vpn";
    public static final String KEY_ZERO_AD_ID = "nf_zero_ad_id";
    public static final String KEY_MINIMIZE_NET_FP = "nf_minimize_net_fp";
    public static final String KEY_HIDE_CARRIER = "nf_hide_carrier";

    // Wave 2: Codec / HDR sub-options
    public static final String KEY_FORCE_AV1 = "nf_force_av1";
    public static final String KEY_FORCE_HDR10 = "nf_force_hdr10";
    public static final String KEY_FORCE_DOLBY_VISION = "nf_force_dolby_vision";
    public static final String KEY_FORCE_AV1_HDR10PLUS = "nf_force_av1_hdr10plus";
    public static final String KEY_FORCE_SDR = "nf_force_sdr";
    public static final String KEY_UNLOCK_PIP = "nf_unlock_pip";

    // Wave 2: Home declutter sub-options
    public static final String KEY_HIDE_BILLBOARD = "nf_hide_billboard";
    public static final String KEY_HIDE_COMING_SOON = "nf_hide_coming_soon";
    public static final String KEY_HIDE_TOP_TEN = "nf_hide_top_ten";
    public static final String KEY_HIDE_TRENDING_CLIPS = "nf_hide_trending_clips";

    // Wave 2: Offline download sub-options
    public static final String KEY_OFFLINE_MULTICHANNEL = "nf_offline_multichannel";
    public static final String KEY_OFFLINE_FORCE_ENABLE = "nf_offline_force_enable";

    // Wave 2: Player swipe gesture sub-options
    public static final String KEY_SWIPE_BRIGHTNESS = "nf_swipe_brightness";
    public static final String KEY_SWIPE_VOLUME = "nf_swipe_volume";

    // Wave 3: Catalog language unlock sub-options
    public static final String KEY_CATALOG_LOCALE = "nf_catalog_locale";
    public static final String KEY_CATALOG_MERGE_TRACKS = "nf_catalog_merge_tracks";
    public static final String KEY_PROFILE_DETAILS_CLASS = "nf_profile_details_class";

    // Wave 3: Auto-select profile sub-options
    public static final String KEY_DEFAULT_PROFILE_GUID = "nf_default_profile_guid";
    public static final String KEY_DEFAULT_PROFILE_NAME = "nf_default_profile_name";
    public static final String KEY_AUTO_PROFILE_COLD_ONLY = "nf_auto_profile_cold_only";

    // Wave 3: Custom subtitle styling sub-options
    public static final String KEY_SUBTITLE_PREF_CLASS = "nf_subtitle_pref_class";
    public static final String KEY_SUB_COLOR = "nf_sub_color";
    public static final String KEY_SUB_SIZE_PCT = "nf_sub_size_pct";
    public static final String KEY_SUB_BG_OPACITY = "nf_sub_bg_opacity";
    public static final String KEY_SUB_EDGE = "nf_sub_edge";

    // Wave 3: Expanded & persistent playback speed sub-options
    public static final String KEY_PERSISTENT_SPEED_X100 = "nf_persistent_speed_x100";
    public static final String KEY_SPEED_SLIDER_MAX_X10 = "nf_speed_slider_max_x10";

    // Wave 3: Block UMA popups sub-options
    public static final String KEY_BLOCK_HARD_UMA = "nf_block_hard_uma";

    // Wave 4: Share sanitizer, Audio boost, Hide player buttons, Preferred languages
    public static final String KEY_STRIP_SHARE_LOCALE = "nf_strip_share_locale";
    public static final String KEY_AUDIO_BOOST_DB = "nf_audio_boost_db";
    public static final String KEY_AUDIO_DSP_PRESET = "nf_audio_dsp_preset";
    public static final String KEY_HIDE_BTN_MOMENTS = "nf_hide_btn_moments";
    public static final String KEY_HIDE_BTN_CAST = "nf_hide_btn_cast";
    public static final String KEY_HIDE_BTN_LOCK = "nf_hide_btn_lock";
    public static final String KEY_HIDE_BTN_REPORT = "nf_hide_btn_report";
    public static final String KEY_HIDE_BTN_NEXT = "nf_hide_btn_next";
    public static final String KEY_HIDE_BTN_KEYPLAYS = "nf_hide_btn_keyplays";
    public static final String KEY_PREF_AUDIO_LANG = "nf_pref_audio_lang";
    public static final String KEY_PREF_SUB_LANG = "nf_pref_sub_lang";

    // Wave 5: Ultimate Morphe Suite, Subtitle v2, Privacy v3, Cinema DSP, Night Filter, A-B Loop, Proxy & Local Stats
    public static final String KEY_SUB_BOTTOM_MARGIN_PCT = "nf_sub_bottom_margin_pct";
    public static final String KEY_SUB_FONT_FAMILY = "nf_sub_font_family";
    public static final String KEY_CUSTOM_CARRIER_NAME = "nf_custom_carrier_name";
    public static final String KEY_CONTROLS_TIMEOUT_MS = "nf_controls_timeout_ms";
    public static final String KEY_PLAYER_ORIENTATION_MODE = "nf_player_orientation_mode";
    public static final String KEY_NIGHT_DIM_PCT = "nf_night_dim_pct";
    public static final String KEY_NIGHT_TINT_MODE = "nf_night_tint_mode";
    public static final String KEY_SHOW_TOOLBOX_PILL = "nf_show_toolbox_pill";
    public static final String KEY_REFRESH_RATE_MODE = "nf_refresh_rate_mode";
    public static final String KEY_PROXY_TYPE = "nf_proxy_type";
    public static final String KEY_PROXY_HOST = "nf_proxy_host";
    public static final String KEY_PROXY_PORT = "nf_proxy_port";
    public static final String KEY_PROXY_USER = "nf_proxy_user";
    public static final String KEY_PROXY_PASS = "nf_proxy_pass";

    // Local watch-time statistics (100% on-device)
    public static final String KEY_STATS_WATCH_SEC_TOTAL = "nf_stats_watch_sec_total";
    public static final String KEY_STATS_WATCH_SEC_TODAY = "nf_stats_watch_sec_today";
    public static final String KEY_STATS_TODAY_DAY_KEY = "nf_stats_today_day_key";
    public static final String KEY_STATS_AUTO_SKIPS = "nf_stats_auto_skips";
    public static final String KEY_STATS_ADS_SKIPPED = "nf_stats_ads_skipped";

    // Sleep timer (runtime ephemeral, 0 = off)
    public static final String KEY_SLEEP_TIMER_END_MS = "nf_sleep_timer_end_ms";
    public static final String KEY_SLEEP_TIMER_MINUTES = "nf_sleep_timer_minutes";

    // Wave B: Ear Health Guard, Per-Device Audio Profiles, Volume-Key Seek
    public static final String KEY_EAR_HEALTH_THRESHOLD_MIN = "nf_ear_health_threshold_min";
    public static final String KEY_EAR_HEALTH_AUTO_STEP_DOWN = "nf_ear_health_auto_step_down";
    public static final String KEY_VOLUME_KEY_HOLD_MS = "nf_volume_key_hold_ms";
    public static final String KEY_AUDIO_PROF_BT_DB = "nf_audio_prof_bt_db";
    public static final String KEY_AUDIO_PROF_BT_DSP = "nf_audio_prof_bt_dsp";
    public static final String KEY_AUDIO_PROF_WIRED_DB = "nf_audio_prof_wired_db";
    public static final String KEY_AUDIO_PROF_WIRED_DSP = "nf_audio_prof_wired_dsp";
    public static final String KEY_AUDIO_PROF_SPK_DB = "nf_audio_prof_spk_db";
    public static final String KEY_AUDIO_PROF_SPK_DSP = "nf_audio_prof_spk_dsp";

    // Wave J: Stereo Audio Balance (-100..+100)
    public static final String KEY_AUDIO_BALANCE_PCT = "nf_audio_balance_pct";

    // Wave R: Widevine-safe Browse Font Scale (85..125)
    public static final String KEY_BROWSE_FONT_SCALE_PCT = "nf_browse_font_scale_pct";

    // Wave X: Cinema Stats HUD, Manual Bitrate Ceiling, Granular Zoom, Dark-Scene Lift, External SRT/VTT & BLE Shield
    public static final String KEY_SHOW_CINEMA_STATS_HUD = "nf_show_cinema_stats_hud";
    public static final String KEY_MANUAL_BITRATE_CEILING_KBPS = "nf_manual_bitrate_ceiling_kbps";
    public static final String KEY_VIDEO_ZOOM_PCT = "nf_video_zoom_pct";
    public static final String KEY_DARK_SCENE_LIFT_PCT = "nf_dark_scene_lift_pct";
    public static final String KEY_EXT_SUB_POS = "nf_ext_sub_pos";
    public static final String KEY_EXT_SUB_FONT_SP = "nf_ext_sub_font_sp";
    public static final String KEY_BLOCK_BLUETOOTH_SCAN = "nf_block_bluetooth_scan";

    // Wave Y: 5-Band Custom EQ, OLED Cinema Clock, Hardware Keyboard Shortcuts & Gesture Sensitivity Pro
    public static final String KEY_CUSTOM_EQ_BANDS = "nf_custom_eq_bands";
    public static final String KEY_SHOW_CINEMA_CLOCK = "nf_show_cinema_clock";
    public static final String KEY_KEYBOARD_SHORTCUTS = "nf_keyboard_shortcuts";
    public static final String KEY_SWIPE_SEEK_RANGE_SEC = "nf_swipe_seek_range_sec";
    public static final String KEY_GESTURE_SENSITIVITY_PCT = "nf_gesture_sensitivity_pct";

    // Wave Z: 2026 Play Store Feedback Killers (Podcasts/Dedupe/Blacklist, Anti-Spoiler, Details Lookup, SDH/HyperOS Sub, Screen-Off Pause, Tap-Seek Guard)
    public static final String KEY_HIDE_PODCASTS = "nf_hide_podcasts";
    public static final String KEY_DEDUPE_HOME_FEED = "nf_dedupe_home_feed";
    public static final String KEY_HOME_BLACKLIST_KEYWORDS = "nf_home_blacklist_keywords";
    public static final String KEY_ANTI_SPOILER_EPISODES = "nf_anti_spoiler_episodes";
    public static final String KEY_DETAILS_LOOKUP_CHIP = "nf_details_lookup_chip";
    public static final String KEY_STRIP_SDH_SUBTITLES = "nf_strip_sdh_subtitles";
    public static final String KEY_CAPTURE_SUBTITLE_TRANSCRIPT = "nf_capture_subtitle_transcript";
    public static final String KEY_PREFER_NON_SDH = "nf_prefer_non_sdh";
    public static final String KEY_SUB_CHAR_OPACITY = "nf_sub_char_opacity";
    public static final String KEY_FIX_SUB_HYPEROS_DIM = "nf_fix_sub_hyperos_dim";
    public static final String KEY_PAUSE_ON_SCREEN_OFF = "nf_pause_on_screen_off";
    public static final String KEY_PREVENT_TAP_SEEK = "nf_prevent_tap_seek";
    public static final String KEY_CUE_TEXT_FIELD = "nf_cue_text_field";
    public static final String KEY_EPISODE_FIELDS_PACKED = "nf_episode_fields_packed";

    private static final Set<String> APPLIED_FEATURES = Collections.synchronizedSet(new HashSet<String>());
    private static final Map<String, String> PATCH_DEFAULTS = new ConcurrentHashMap<>();
    private static final Map<String, Object> MEMORY_PREFS = new ConcurrentHashMap<>();

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;

    private NetflixSettings() {
    }

    public static void init(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        if (app == null) {
            app = context;
        }
        appContext = app;
        AuroraFlagLabStore.registerContext(app);
        if (prefs == null) {
            try {
                if (!android.os.Process.isIsolated()) {
                    prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                }
            } catch (Throwable ignored) {
                // Isolated / Direct-Boot child processes cannot access credential-encrypted SharedPreferences.
            }
        }
    }

    public static Context getAppContext() {
        Context ctx = appContext;
        if (ctx != null) {
            return ctx;
        }
        try {
            Class<?> at = AuroraReflectCache.findClass("android.app.ActivityThread");
            java.lang.reflect.Method currentApp = at != null
                    ? AuroraReflectCache.findPublicMethod(at, "currentApplication")
                    : null;
            ctx = currentApp != null ? (Context) currentApp.invoke(null) : null;
            if (ctx != null) {
                init(ctx);
            }
        } catch (Throwable ignored) {
        }
        return appContext;
    }

    private static SharedPreferences ensurePrefs() {
        SharedPreferences p = prefs;
        if (p != null) {
            return p;
        }
        getAppContext();
        return prefs;
    }

    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.isEmpty()) {
            APPLIED_FEATURES.add(featureId);
        }
    }

    public static void applyPatchDefault(String keyEqValue) {
        if (keyEqValue == null) {
            return;
        }
        int eq = keyEqValue.indexOf('=');
        if (eq > 0) {
            PATCH_DEFAULTS.put(keyEqValue.substring(0, eq), keyEqValue.substring(eq + 1));
        }
    }

    public static boolean isApplied(NetflixPatchFeature feature) {
        return feature != null && APPLIED_FEATURES.contains(feature.id);
    }

    public static boolean isApplied(String featureId) {
        return featureId != null && APPLIED_FEATURES.contains(featureId);
    }

    public static int getAppliedCount() {
        return APPLIED_FEATURES.size();
    }

    public static boolean isPaused() {
        return getBoolean(KEY_PAUSED, false);
    }

    public static void setPaused(boolean paused) {
        putBoolean(KEY_PAUSED, paused);
    }

    public static boolean isActive(String featureId) {
        if (featureId == null || isPaused()) {
            return false;
        }
        if (!APPLIED_FEATURES.isEmpty() && !isApplied(featureId)) {
            return false;
        }
        NetflixPatchFeature feature = NetflixPatchFeature.byId(featureId);
        if (feature == null) {
            return false;
        }
        if (!feature.isToggleable()) {
            return true;
        }
        boolean def = feature.defaultEnabled;
        String override = PATCH_DEFAULTS.get(feature.id);
        if ("true".equalsIgnoreCase(override)) {
            def = true;
        } else if ("false".equalsIgnoreCase(override)) {
            def = false;
        }
        return getBoolean(feature.prefKey, def);
    }

    /** Security-critical check for App Lock that cannot be bypassed by Master Pause. */
    public static boolean isAppLockEnabledIgnorePause() {
        NetflixPatchFeature f = NetflixPatchFeature.APP_LOCK;
        if (!APPLIED_FEATURES.isEmpty() && !isApplied(f.id)) {
            return false;
        }
        return getBoolean(f.prefKey, f.defaultEnabled);
    }

    public static boolean isActive(NetflixPatchFeature feature) {
        return feature != null && isActive(feature.id);
    }

    public static void setFeatureEnabled(NetflixPatchFeature feature, boolean enabled) {
        if (feature != null && feature.prefKey != null) {
            putBoolean(feature.prefKey, enabled);
        }
    }

    public static String getLanguage() {
        return getString(KEY_LANGUAGE, defaultString(KEY_LANGUAGE, NetflixI18n.LANG_AUTO));
    }

    public static void setLanguage(String lang) {
        String clean = app.zaxor.aurora.AuroraI18n.normalizeMode(lang);
        app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(clean);
        putString(KEY_LANGUAGE, clean);
    }

    public static boolean isSkipIntros() {
        return getBoolean(KEY_SKIP_INTROS, defaultBoolean(KEY_SKIP_INTROS, true));
    }

    public static void setSkipIntros(boolean v) {
        putBoolean(KEY_SKIP_INTROS, v);
    }

    public static boolean isSkipRecaps() {
        return getBoolean(KEY_SKIP_RECAPS, defaultBoolean(KEY_SKIP_RECAPS, true));
    }

    public static void setSkipRecaps(boolean v) {
        putBoolean(KEY_SKIP_RECAPS, v);
    }

    public static boolean isSkipCustom() {
        return getBoolean(KEY_SKIP_CUSTOM, defaultBoolean(KEY_SKIP_CUSTOM, false));
    }

    public static void setSkipCustom(boolean v) {
        putBoolean(KEY_SKIP_CUSTOM, v);
    }

    public static boolean isDisablePreviews() {
        return getBoolean(KEY_DISABLE_PREVIEWS, defaultBoolean(KEY_DISABLE_PREVIEWS, true));
    }

    public static void setDisablePreviews(boolean v) {
        putBoolean(KEY_DISABLE_PREVIEWS, v);
    }

    public static boolean isDisableNextEpisode() {
        return getBoolean(KEY_DISABLE_NEXT_EPISODE, defaultBoolean(KEY_DISABLE_NEXT_EPISODE, true));
    }

    public static void setDisableNextEpisode(boolean v) {
        putBoolean(KEY_DISABLE_NEXT_EPISODE, v);
    }

    public static int getHoldSpeedX10() {
        int val = getInt(KEY_HOLD_SPEED_X10, defaultInt(KEY_HOLD_SPEED_X10, 20));
        if (val < 10) {
            return 10;
        }
        return Math.min(val, 30);
    }

    public static void setHoldSpeedX10(int x10) {
        putInt(KEY_HOLD_SPEED_X10, Math.max(10, Math.min(30, x10)));
    }

    public static float getHoldSpeedFloat() {
        return getHoldSpeedX10() / 10.0f;
    }

    public static int getSeekStepSeconds() {
        int val = getInt(KEY_SEEK_STEP_SECONDS, defaultInt(KEY_SEEK_STEP_SECONDS, 15));
        if (val < 3) {
            return 3;
        }
        return Math.min(val, 60);
    }

    public static void setSeekStepSeconds(int sec) {
        putInt(KEY_SEEK_STEP_SECONDS, Math.max(3, Math.min(60, sec)));
    }

    public static boolean isHideTabClips() {
        return getBoolean(KEY_HIDE_TAB_CLIPS, defaultBoolean(KEY_HIDE_TAB_CLIPS, true));
    }

    public static void setHideTabClips(boolean v) {
        putBoolean(KEY_HIDE_TAB_CLIPS, v);
    }

    public static boolean isHideTabUpNext() {
        return getBoolean(KEY_HIDE_TAB_UPNEXT, defaultBoolean(KEY_HIDE_TAB_UPNEXT, false));
    }

    public static void setHideTabUpNext(boolean v) {
        putBoolean(KEY_HIDE_TAB_UPNEXT, v);
    }

    public static boolean isHideTabSearch() {
        return getBoolean(KEY_HIDE_TAB_SEARCH, defaultBoolean(KEY_HIDE_TAB_SEARCH, false));
    }

    public static void setHideTabSearch(boolean v) {
        putBoolean(KEY_HIDE_TAB_SEARCH, v);
    }

    public static boolean isHideTabMyNetflix() {
        return getBoolean(KEY_HIDE_TAB_MY_NETFLIX, defaultBoolean(KEY_HIDE_TAB_MY_NETFLIX, false));
    }

    public static void setHideTabMyNetflix(boolean v) {
        putBoolean(KEY_HIDE_TAB_MY_NETFLIX, v);
    }

    public static boolean isHideTabGames() {
        return getBoolean(KEY_HIDE_TAB_GAMES, defaultBoolean(KEY_HIDE_TAB_GAMES, false));
    }

    public static void setHideTabGames(boolean v) {
        putBoolean(KEY_HIDE_TAB_GAMES, v);
    }

    public static int getWatchGuardMinutes() {
        int m = getInt(KEY_WATCH_GUARD_MINUTES, defaultInt(KEY_WATCH_GUARD_MINUTES, 60));
        return Math.max(15, Math.min(240, m));
    }

    public static void setWatchGuardMinutes(int minutes) {
        putInt(KEY_WATCH_GUARD_MINUTES, Math.max(15, Math.min(240, minutes)));
    }

    public static int getAppLockTimeoutSec() {
        int s = getInt(KEY_APP_LOCK_TIMEOUT_SEC, defaultInt(KEY_APP_LOCK_TIMEOUT_SEC, 60));
        return Math.max(0, Math.min(3600, s));
    }

    public static void setAppLockTimeoutSec(int sec) {
        putInt(KEY_APP_LOCK_TIMEOUT_SEC, Math.max(0, Math.min(3600, sec)));
    }

    public static Set<String> getFavoriteGenres() {
        String raw = getString(KEY_FAVORITE_GENRES, "");
        Set<String> out = new HashSet<>();
        if (raw != null && !raw.isEmpty()) {
            for (String part : raw.split(",")) {
                String t = part.trim();
                if (!t.isEmpty()) {
                    out.add(t);
                }
            }
        }
        return out;
    }

    public static boolean toggleFavoriteGenre(String genreId) {
        if (genreId == null || genreId.trim().isEmpty()) {
            return false;
        }
        String id = genreId.trim();
        Set<String> set = getFavoriteGenres();
        boolean added;
        if (set.contains(id)) {
            set.remove(id);
            added = false;
        } else {
            set.add(id);
            added = true;
        }
        StringBuilder sb = new StringBuilder();
        for (String item : set) {
            if (sb.length() > 0) sb.append(',');
            sb.append(item);
        }
        putString(KEY_FAVORITE_GENRES, sb.toString());
        return added;
    }

    public static int getActiveFeatureCount() {
        int count = 0;
        for (NetflixPatchFeature f : NetflixPatchFeature.values()) {
            if (isApplied(f) && isActive(f)) {
                count++;
            }
        }
        return count;
    }

    public static boolean isAmoledElevated() {
        return getBoolean(KEY_AMOLED_ELEVATED, defaultBoolean(KEY_AMOLED_ELEVATED, true));
    }

    public static void setAmoledElevated(boolean v) {
        putBoolean(KEY_AMOLED_ELEVATED, v);
    }

    public static boolean isSpoofAndroidId() {
        return getBoolean(KEY_SPOOF_ANDROID_ID, defaultBoolean(KEY_SPOOF_ANDROID_ID, true));
    }

    public static void setSpoofAndroidId(boolean v) {
        putBoolean(KEY_SPOOF_ANDROID_ID, v);
    }

    public static boolean isSpoofWifi() {
        return getBoolean(KEY_SPOOF_WIFI, defaultBoolean(KEY_SPOOF_WIFI, false));
    }

    public static void setSpoofWifi(boolean v) {
        putBoolean(KEY_SPOOF_WIFI, v);
    }

    public static boolean isHideVpn() {
        return getBoolean(KEY_HIDE_VPN, defaultBoolean(KEY_HIDE_VPN, true));
    }

    public static void setHideVpn(boolean v) {
        putBoolean(KEY_HIDE_VPN, v);
    }

    public static boolean isForceAv1() {
        return getBoolean(KEY_FORCE_AV1, defaultBoolean(KEY_FORCE_AV1, true));
    }

    public static void setForceAv1(boolean v) {
        putBoolean(KEY_FORCE_AV1, v);
    }

    public static boolean isForceHdr10() {
        return getBoolean(KEY_FORCE_HDR10, defaultBoolean(KEY_FORCE_HDR10, true));
    }

    public static void setForceHdr10(boolean v) {
        putBoolean(KEY_FORCE_HDR10, v);
    }

    public static boolean isForceDolbyVision() {
        return getBoolean(KEY_FORCE_DOLBY_VISION, defaultBoolean(KEY_FORCE_DOLBY_VISION, true));
    }

    public static void setForceDolbyVision(boolean v) {
        putBoolean(KEY_FORCE_DOLBY_VISION, v);
    }

    public static boolean isForceAv1Hdr10Plus() {
        return getBoolean(KEY_FORCE_AV1_HDR10PLUS, defaultBoolean(KEY_FORCE_AV1_HDR10PLUS, false));
    }

    public static void setForceAv1Hdr10Plus(boolean v) {
        putBoolean(KEY_FORCE_AV1_HDR10PLUS, v);
    }

    public static boolean isHideBillboard() {
        return getBoolean(KEY_HIDE_BILLBOARD, defaultBoolean(KEY_HIDE_BILLBOARD, false));
    }

    public static void setHideBillboard(boolean v) {
        putBoolean(KEY_HIDE_BILLBOARD, v);
    }

    public static boolean isHideComingSoon() {
        return getBoolean(KEY_HIDE_COMING_SOON, defaultBoolean(KEY_HIDE_COMING_SOON, true));
    }

    public static void setHideComingSoon(boolean v) {
        putBoolean(KEY_HIDE_COMING_SOON, v);
    }

    public static boolean isHideTopTen() {
        return getBoolean(KEY_HIDE_TOP_TEN, defaultBoolean(KEY_HIDE_TOP_TEN, false));
    }

    public static void setHideTopTen(boolean v) {
        putBoolean(KEY_HIDE_TOP_TEN, v);
    }

    public static boolean isHideTrendingClips() {
        return getBoolean(KEY_HIDE_TRENDING_CLIPS, defaultBoolean(KEY_HIDE_TRENDING_CLIPS, true));
    }

    public static void setHideTrendingClips(boolean v) {
        putBoolean(KEY_HIDE_TRENDING_CLIPS, v);
    }

    public static boolean isOfflineMultiChannel() {
        return getBoolean(KEY_OFFLINE_MULTICHANNEL, defaultBoolean(KEY_OFFLINE_MULTICHANNEL, true));
    }

    public static void setOfflineMultiChannel(boolean v) {
        putBoolean(KEY_OFFLINE_MULTICHANNEL, v);
    }

    public static boolean isOfflineForceEnable() {
        return getBoolean(KEY_OFFLINE_FORCE_ENABLE, defaultBoolean(KEY_OFFLINE_FORCE_ENABLE, true));
    }

    public static void setOfflineForceEnable(boolean v) {
        putBoolean(KEY_OFFLINE_FORCE_ENABLE, v);
    }

    public static boolean isSwipeBrightness() {
        return getBoolean(KEY_SWIPE_BRIGHTNESS, defaultBoolean(KEY_SWIPE_BRIGHTNESS, true));
    }

    public static void setSwipeBrightness(boolean v) {
        putBoolean(KEY_SWIPE_BRIGHTNESS, v);
    }

    public static boolean isSwipeVolume() {
        return getBoolean(KEY_SWIPE_VOLUME, defaultBoolean(KEY_SWIPE_VOLUME, true));
    }

    public static void setSwipeVolume(boolean v) {
        putBoolean(KEY_SWIPE_VOLUME, v);
    }

    public static String getCatalogLocale() {
        String raw = getString(KEY_CATALOG_LOCALE, defaultString(KEY_CATALOG_LOCALE, "en-US"));
        if (raw == null || raw.trim().isEmpty()) {
            return "en-US";
        }
        return raw.trim();
    }

    public static void setCatalogLocale(String localeTag) {
        if (localeTag == null || localeTag.trim().isEmpty()) {
            putString(KEY_CATALOG_LOCALE, "en-US");
        } else {
            putString(KEY_CATALOG_LOCALE, localeTag.trim());
        }
    }

    public static boolean isCatalogMergeTracks() {
        return getBoolean(KEY_CATALOG_MERGE_TRACKS, defaultBoolean(KEY_CATALOG_MERGE_TRACKS, true));
    }

    public static void setCatalogMergeTracks(boolean v) {
        putBoolean(KEY_CATALOG_MERGE_TRACKS, v);
    }

    public static String getProfileDetailsClassName() {
        return defaultString(KEY_PROFILE_DETAILS_CLASS, "");
    }

    public static String getDefaultProfileGuid() {
        return getString(KEY_DEFAULT_PROFILE_GUID, "");
    }

    public static void setDefaultProfileGuid(String guid) {
        putString(KEY_DEFAULT_PROFILE_GUID, guid == null ? "" : guid.trim());
    }

    public static String getDefaultProfileName() {
        return getString(KEY_DEFAULT_PROFILE_NAME, "");
    }

    public static void setDefaultProfileName(String name) {
        putString(KEY_DEFAULT_PROFILE_NAME, name == null ? "" : name.trim());
    }

    public static boolean isAutoProfileColdOnly() {
        return getBoolean(KEY_AUTO_PROFILE_COLD_ONLY, defaultBoolean(KEY_AUTO_PROFILE_COLD_ONLY, true));
    }

    public static void setAutoProfileColdOnly(boolean v) {
        putBoolean(KEY_AUTO_PROFILE_COLD_ONLY, v);
    }

    public static String getSubtitlePrefClassName() {
        return defaultString(KEY_SUBTITLE_PREF_CLASS, "");
    }

    public static String getSubtitleColor() {
        String raw = getString(KEY_SUB_COLOR, defaultString(KEY_SUB_COLOR, "white"));
        return (raw == null || raw.trim().isEmpty()) ? "white" : raw.trim().toLowerCase(Locale.ROOT);
    }

    public static void setSubtitleColor(String color) {
        putString(KEY_SUB_COLOR, (color == null || color.trim().isEmpty()) ? "white" : color.trim().toLowerCase(Locale.ROOT));
    }

    public static int getSubtitleSizePercent() {
        int val = getInt(KEY_SUB_SIZE_PCT, defaultInt(KEY_SUB_SIZE_PCT, 125));
        if (val < 50) {
            return 50;
        }
        return Math.min(val, 220);
    }

    public static void setSubtitleSizePercent(int pct) {
        putInt(KEY_SUB_SIZE_PCT, Math.max(50, Math.min(220, pct)));
    }

    public static String getSubtitleBgOpacity() {
        String raw = getString(KEY_SUB_BG_OPACITY, defaultString(KEY_SUB_BG_OPACITY, "NONE"));
        return (raw == null || raw.trim().isEmpty()) ? "NONE" : raw.trim().toUpperCase(Locale.ROOT);
    }

    public static void setSubtitleBgOpacity(String opacity) {
        putString(KEY_SUB_BG_OPACITY, (opacity == null || opacity.trim().isEmpty()) ? "NONE" : opacity.trim().toUpperCase(Locale.ROOT));
    }

    public static String getSubtitleEdgeStyle() {
        String raw = getString(KEY_SUB_EDGE, defaultString(KEY_SUB_EDGE, "DROP_SHADOW"));
        return (raw == null || raw.trim().isEmpty()) ? "DROP_SHADOW" : raw.trim().toUpperCase(Locale.ROOT);
    }

    public static void setSubtitleEdgeStyle(String edge) {
        putString(KEY_SUB_EDGE, (edge == null || edge.trim().isEmpty()) ? "DROP_SHADOW" : edge.trim().toUpperCase(Locale.ROOT));
    }

    public static int getPersistentSpeedX100() {
        int val = getInt(KEY_PERSISTENT_SPEED_X100, defaultInt(KEY_PERSISTENT_SPEED_X100, 125));
        if (val < 50) {
            return 50;
        }
        return Math.min(val, 300);
    }

    public static void setPersistentSpeedX100(int x100) {
        putInt(KEY_PERSISTENT_SPEED_X100, Math.max(50, Math.min(300, x100)));
    }

    public static float getPersistentSpeedFloat() {
        return getPersistentSpeedX100() / 100.0f;
    }

    public static int getSpeedSliderMaxX10() {
        int val = getInt(KEY_SPEED_SLIDER_MAX_X10, defaultInt(KEY_SPEED_SLIDER_MAX_X10, 25));
        if (val < 15) {
            return 15;
        }
        return Math.min(val, 30);
    }

    public static void setSpeedSliderMaxX10(int x10) {
        putInt(KEY_SPEED_SLIDER_MAX_X10, Math.max(15, Math.min(30, x10)));
    }

    public static float getSpeedSliderMaxFloat() {
        return getSpeedSliderMaxX10() / 10.0f;
    }

    public static boolean isBlockHardUma() {
        return getBoolean(KEY_BLOCK_HARD_UMA, defaultBoolean(KEY_BLOCK_HARD_UMA, false));
    }

    public static void setBlockHardUma(boolean v) {
        putBoolean(KEY_BLOCK_HARD_UMA, v);
    }

    // ---- Wave 4 & Upgrade Getters / Setters ----

    public static boolean isAutoNextEpisode() {
        return getBoolean(KEY_AUTO_NEXT_EPISODE, defaultBoolean(KEY_AUTO_NEXT_EPISODE, false));
    }

    public static void setAutoNextEpisode(boolean v) {
        putBoolean(KEY_AUTO_NEXT_EPISODE, v);
    }

    public static boolean isZeroAdId() {
        return getBoolean(KEY_ZERO_AD_ID, defaultBoolean(KEY_ZERO_AD_ID, true));
    }

    public static void setZeroAdId(boolean v) {
        putBoolean(KEY_ZERO_AD_ID, v);
    }

    public static boolean isMinimizeNetFp() {
        return getBoolean(KEY_MINIMIZE_NET_FP, defaultBoolean(KEY_MINIMIZE_NET_FP, true));
    }

    public static void setMinimizeNetFp(boolean v) {
        putBoolean(KEY_MINIMIZE_NET_FP, v);
    }

    public static boolean isHideCarrier() {
        return getBoolean(KEY_HIDE_CARRIER, defaultBoolean(KEY_HIDE_CARRIER, false));
    }

    public static void setHideCarrier(boolean v) {
        putBoolean(KEY_HIDE_CARRIER, v);
    }

    public static boolean isForceSdr() {
        return getBoolean(KEY_FORCE_SDR, defaultBoolean(KEY_FORCE_SDR, false));
    }

    public static void setForceSdr(boolean v) {
        putBoolean(KEY_FORCE_SDR, v);
    }

    public static boolean isUnlockPip() {
        return getBoolean(KEY_UNLOCK_PIP, defaultBoolean(KEY_UNLOCK_PIP, true));
    }

    public static void setUnlockPip(boolean v) {
        putBoolean(KEY_UNLOCK_PIP, v);
    }

    public static boolean isStripShareLocale() {
        return getBoolean(KEY_STRIP_SHARE_LOCALE, defaultBoolean(KEY_STRIP_SHARE_LOCALE, true));
    }

    public static void setStripShareLocale(boolean v) {
        putBoolean(KEY_STRIP_SHARE_LOCALE, v);
    }

    public static int getAudioBoostDb() {
        int db = getInt(KEY_AUDIO_BOOST_DB, defaultInt(KEY_AUDIO_BOOST_DB, 6));
        if (db < 0) {
            return 0;
        }
        return Math.min(db, 15);
    }

    public static void setAudioBoostDb(int db) {
        putInt(KEY_AUDIO_BOOST_DB, Math.max(0, Math.min(15, db)));
    }

    public static boolean isHideBtnMoments() {
        return getBoolean(KEY_HIDE_BTN_MOMENTS, defaultBoolean(KEY_HIDE_BTN_MOMENTS, true));
    }

    public static void setHideBtnMoments(boolean v) {
        putBoolean(KEY_HIDE_BTN_MOMENTS, v);
    }

    public static boolean isHideBtnCast() {
        return getBoolean(KEY_HIDE_BTN_CAST, defaultBoolean(KEY_HIDE_BTN_CAST, false));
    }

    public static void setHideBtnCast(boolean v) {
        putBoolean(KEY_HIDE_BTN_CAST, v);
    }

    public static boolean isHideBtnLock() {
        return getBoolean(KEY_HIDE_BTN_LOCK, defaultBoolean(KEY_HIDE_BTN_LOCK, false));
    }

    public static void setHideBtnLock(boolean v) {
        putBoolean(KEY_HIDE_BTN_LOCK, v);
    }

    public static boolean isHideBtnReport() {
        return getBoolean(KEY_HIDE_BTN_REPORT, defaultBoolean(KEY_HIDE_BTN_REPORT, false));
    }

    public static void setHideBtnReport(boolean v) {
        putBoolean(KEY_HIDE_BTN_REPORT, v);
    }

    public static boolean isHideBtnNext() {
        return getBoolean(KEY_HIDE_BTN_NEXT, defaultBoolean(KEY_HIDE_BTN_NEXT, false));
    }

    public static void setHideBtnNext(boolean v) {
        putBoolean(KEY_HIDE_BTN_NEXT, v);
    }

    public static boolean isHideBtnKeyPlays() {
        return getBoolean(KEY_HIDE_BTN_KEYPLAYS, defaultBoolean(KEY_HIDE_BTN_KEYPLAYS, false));
    }

    public static void setHideBtnKeyPlays(boolean v) {
        putBoolean(KEY_HIDE_BTN_KEYPLAYS, v);
    }

    public static String getPrefAudioLang() {
        String raw = getString(KEY_PREF_AUDIO_LANG, defaultString(KEY_PREF_AUDIO_LANG, "default"));
        return (raw == null || raw.trim().isEmpty()) ? "default" : raw.trim().toLowerCase(Locale.ROOT);
    }

    public static void setPrefAudioLang(String lang) {
        putString(KEY_PREF_AUDIO_LANG, (lang == null || lang.trim().isEmpty()) ? "default" : lang.trim().toLowerCase(Locale.ROOT));
    }

    public static String getPrefSubLang() {
        String raw = getString(KEY_PREF_SUB_LANG, defaultString(KEY_PREF_SUB_LANG, "default"));
        return (raw == null || raw.trim().isEmpty()) ? "default" : raw.trim().toLowerCase(Locale.ROOT);
    }

    public static void setPrefSubLang(String lang) {
        putString(KEY_PREF_SUB_LANG, (lang == null || lang.trim().isEmpty()) ? "default" : lang.trim().toLowerCase(Locale.ROOT));
    }

    // ---- Wave 5 Getters / Setters ----

    public static String getAudioDspPreset() {
        String raw = getString(KEY_AUDIO_DSP_PRESET, defaultString(KEY_AUDIO_DSP_PRESET, NetflixAudioDsp.PRESET_OFF));
        return (raw == null || raw.trim().isEmpty()) ? NetflixAudioDsp.PRESET_OFF : raw.trim().toLowerCase(Locale.ROOT);
    }

    public static void setAudioDspPreset(String preset) {
        putString(KEY_AUDIO_DSP_PRESET, (preset == null || preset.trim().isEmpty())
                ? NetflixAudioDsp.PRESET_OFF : preset.trim().toLowerCase(Locale.ROOT));
    }

    public static int getSubtitleBottomMarginPct() {
        int v = getInt(KEY_SUB_BOTTOM_MARGIN_PCT, defaultInt(KEY_SUB_BOTTOM_MARGIN_PCT, 8));
        return Math.max(0, Math.min(35, v));
    }

    public static void setSubtitleBottomMarginPct(int pct) {
        putInt(KEY_SUB_BOTTOM_MARGIN_PCT, Math.max(0, Math.min(35, pct)));
    }

    public static String getSubtitleFontFamily() {
        String raw = getString(KEY_SUB_FONT_FAMILY, defaultString(KEY_SUB_FONT_FAMILY, "default"));
        return (raw == null || raw.trim().isEmpty()) ? "default" : raw.trim().toLowerCase(Locale.ROOT);
    }

    public static void setSubtitleFontFamily(String font) {
        putString(KEY_SUB_FONT_FAMILY, (font == null || font.trim().isEmpty()) ? "default" : font.trim().toLowerCase(Locale.ROOT));
    }

    public static String getCustomCarrierName() {
        String raw = getString(KEY_CUSTOM_CARRIER_NAME, defaultString(KEY_CUSTOM_CARRIER_NAME, ""));
        return raw == null ? "" : raw.trim();
    }

    public static void setCustomCarrierName(String name) {
        putString(KEY_CUSTOM_CARRIER_NAME, name == null ? "" : name.trim());
    }

    public static int getControlsTimeoutMs() {
        int v = getInt(KEY_CONTROLS_TIMEOUT_MS, defaultInt(KEY_CONTROLS_TIMEOUT_MS, 3000));
        if (v < 0) {
            return 0; // 0 = never auto-hide
        }
        return Math.min(v, 60_000);
    }

    public static void setControlsTimeoutMs(int ms) {
        putInt(KEY_CONTROLS_TIMEOUT_MS, Math.max(0, Math.min(60_000, ms)));
    }

    public static String getPlayerOrientationMode() {
        String raw = getString(KEY_PLAYER_ORIENTATION_MODE, defaultString(KEY_PLAYER_ORIENTATION_MODE, NetflixRotationLock.ORIENT_DEFAULT));
        return (raw == null || raw.trim().isEmpty()) ? NetflixRotationLock.ORIENT_DEFAULT : raw.trim().toLowerCase(Locale.ROOT);
    }

    public static void setPlayerOrientationMode(String mode) {
        putString(KEY_PLAYER_ORIENTATION_MODE, (mode == null || mode.trim().isEmpty())
                ? NetflixRotationLock.ORIENT_DEFAULT : mode.trim().toLowerCase(Locale.ROOT));
    }

    public static int getNightDimPercent() {
        int v = getInt(KEY_NIGHT_DIM_PCT, defaultInt(KEY_NIGHT_DIM_PCT, 0));
        return Math.max(0, Math.min(80, v));
    }

    public static void setNightDimPercent(int pct) {
        putInt(KEY_NIGHT_DIM_PCT, Math.max(0, Math.min(80, pct)));
    }

    public static String getNightTintMode() {
        String raw = getString(KEY_NIGHT_TINT_MODE, defaultString(KEY_NIGHT_TINT_MODE, NetflixPlayerToolbox.TINT_WARM));
        return (raw == null || raw.trim().isEmpty()) ? NetflixPlayerToolbox.TINT_OFF : raw.trim().toLowerCase(Locale.ROOT);
    }

    public static void setNightTintMode(String tint) {
        putString(KEY_NIGHT_TINT_MODE, (tint == null || tint.trim().isEmpty())
                ? NetflixPlayerToolbox.TINT_OFF : tint.trim().toLowerCase(Locale.ROOT));
    }

    public static boolean isShowPlayerToolboxPill() {
        return getBoolean(KEY_SHOW_TOOLBOX_PILL, defaultBoolean(KEY_SHOW_TOOLBOX_PILL, true));
    }

    public static void setShowPlayerToolboxPill(boolean v) {
        putBoolean(KEY_SHOW_TOOLBOX_PILL, v);
    }

    public static String getRefreshRateMode() {
        String raw = getString(KEY_REFRESH_RATE_MODE, defaultString(KEY_REFRESH_RATE_MODE, NetflixLifecycleController.HZ_SMART));
        return (raw == null || raw.trim().isEmpty()) ? NetflixLifecycleController.HZ_AUTO : raw.trim().toLowerCase(Locale.ROOT);
    }

    public static void setRefreshRateMode(String mode) {
        putString(KEY_REFRESH_RATE_MODE, (mode == null || mode.trim().isEmpty())
                ? NetflixLifecycleController.HZ_AUTO : mode.trim().toLowerCase(Locale.ROOT));
    }

    public static String getProxyType() {
        String raw = getString(KEY_PROXY_TYPE, defaultString(KEY_PROXY_TYPE, NetflixProxyRouter.TYPE_SOCKS));
        return (raw == null || raw.trim().isEmpty()) ? NetflixProxyRouter.TYPE_SOCKS : raw.trim().toLowerCase(Locale.ROOT);
    }

    public static void setProxyType(String type) {
        putString(KEY_PROXY_TYPE, (type == null || type.trim().isEmpty())
                ? NetflixProxyRouter.TYPE_SOCKS : type.trim().toLowerCase(Locale.ROOT));
    }

    public static String getProxyHost() {
        String raw = getString(KEY_PROXY_HOST, defaultString(KEY_PROXY_HOST, ""));
        return raw == null ? "" : raw.trim();
    }

    public static void setProxyHost(String host) {
        putString(KEY_PROXY_HOST, host == null ? "" : host.trim());
    }

    public static int getProxyPort() {
        int p = getInt(KEY_PROXY_PORT, defaultInt(KEY_PROXY_PORT, 0));
        return Math.max(0, Math.min(65535, p));
    }

    public static void setProxyPort(int port) {
        putInt(KEY_PROXY_PORT, Math.max(0, Math.min(65535, port)));
    }

    public static String getProxyUser() {
        String raw = getString(KEY_PROXY_USER, defaultString(KEY_PROXY_USER, ""));
        return raw == null ? "" : raw;
    }

    public static void setProxyUser(String user) {
        putString(KEY_PROXY_USER, user == null ? "" : user);
    }

    public static String getProxyPass() {
        String raw = getString(KEY_PROXY_PASS, defaultString(KEY_PROXY_PASS, ""));
        return raw == null ? "" : raw;
    }

    public static void setProxyPass(String pass) {
        putString(KEY_PROXY_PASS, pass == null ? "" : pass);
    }

    public static String getProxySummary() {
        String host = getProxyHost();
        int port = getProxyPort();
        if (host.isEmpty() || port <= 0) {
            return "";
        }
        return getProxyType().toUpperCase(Locale.ROOT) + " " + host + ":" + port;
    }

    // ---- Local Watch Statistics ----

    private static int currentDayKey() {
        return (int) (System.currentTimeMillis() / 86400000L);
    }

    public static void addWatchSeconds(int deltaSec) {
        if (deltaSec <= 0) {
            return;
        }
        int day = currentDayKey();
        int savedDay = getInt(KEY_STATS_TODAY_DAY_KEY, -1);
        int today = (savedDay == day) ? getInt(KEY_STATS_WATCH_SEC_TODAY, 0) : 0;
        putInt(KEY_STATS_TODAY_DAY_KEY, day);
        putInt(KEY_STATS_WATCH_SEC_TODAY, today + deltaSec);
        putInt(KEY_STATS_WATCH_SEC_TOTAL, getInt(KEY_STATS_WATCH_SEC_TOTAL, 0) + deltaSec);
    }

    public static int getWatchSecondsToday() {
        return getInt(KEY_STATS_TODAY_DAY_KEY, -1) == currentDayKey()
                ? getInt(KEY_STATS_WATCH_SEC_TODAY, 0) : 0;
    }

    public static int getWatchSecondsTotal() {
        return getInt(KEY_STATS_WATCH_SEC_TOTAL, 0);
    }

    public static void incrementAutoSkips() {
        putInt(KEY_STATS_AUTO_SKIPS, getInt(KEY_STATS_AUTO_SKIPS, 0) + 1);
    }

    public static int getAutoSkipsCount() {
        return getInt(KEY_STATS_AUTO_SKIPS, 0);
    }

    public static void incrementAdsSkipped() {
        putInt(KEY_STATS_ADS_SKIPPED, getInt(KEY_STATS_ADS_SKIPPED, 0) + 1);
    }

    public static int getAdsSkippedCount() {
        return getInt(KEY_STATS_ADS_SKIPPED, 0);
    }

    public static void resetWatchStats() {
        putInt(KEY_STATS_WATCH_SEC_TODAY, 0);
        putInt(KEY_STATS_WATCH_SEC_TOTAL, 0);
        putInt(KEY_STATS_AUTO_SKIPS, 0);
        putInt(KEY_STATS_ADS_SKIPPED, 0);
    }

    public static int getSleepTimerMinutes() {
        return getInt(KEY_SLEEP_TIMER_MINUTES, 0);
    }

    public static void setSleepTimerMinutes(int minutes) {
        putInt(KEY_SLEEP_TIMER_MINUTES, Math.max(0, minutes));
    }

    public static long getSleepTimerEndMs() {
        return getLong(KEY_SLEEP_TIMER_END_MS, 0L);
    }

    public static void setSleepTimerEndMs(long endMs) {
        putLong(KEY_SLEEP_TIMER_END_MS, Math.max(0L, endMs));
    }

    // ---- Wave B Settings: Ear Health Guard, Per-Device Audio Profiles, Volume-Key Seek ----

    public static int getEarHealthThresholdMin() {
        int v = getInt(KEY_EAR_HEALTH_THRESHOLD_MIN, defaultInt(KEY_EAR_HEALTH_THRESHOLD_MIN, 45));
        return Math.max(15, Math.min(120, v));
    }

    public static void setEarHealthThresholdMin(int minutes) {
        putInt(KEY_EAR_HEALTH_THRESHOLD_MIN, Math.max(15, Math.min(120, minutes)));
    }

    public static boolean isEarHealthAutoStepDown() {
        return getBoolean(KEY_EAR_HEALTH_AUTO_STEP_DOWN, defaultBoolean(KEY_EAR_HEALTH_AUTO_STEP_DOWN, false));
    }

    public static void setEarHealthAutoStepDown(boolean enabled) {
        putBoolean(KEY_EAR_HEALTH_AUTO_STEP_DOWN, enabled);
    }

    public static int getVolumeKeyHoldMs() {
        int v = getInt(KEY_VOLUME_KEY_HOLD_MS, defaultInt(KEY_VOLUME_KEY_HOLD_MS, 450));
        return Math.max(300, Math.min(800, v));
    }

    public static void setVolumeKeyHoldMs(int ms) {
        putInt(KEY_VOLUME_KEY_HOLD_MS, Math.max(300, Math.min(800, ms)));
    }

    private static String profileDbKey(String route) {
        if (NetflixDeviceAudioProfile.ROUTE_BLUETOOTH.equals(route)) {
            return KEY_AUDIO_PROF_BT_DB;
        }
        if (NetflixDeviceAudioProfile.ROUTE_WIRED.equals(route)) {
            return KEY_AUDIO_PROF_WIRED_DB;
        }
        return KEY_AUDIO_PROF_SPK_DB;
    }

    private static String profileDspKey(String route) {
        if (NetflixDeviceAudioProfile.ROUTE_BLUETOOTH.equals(route)) {
            return KEY_AUDIO_PROF_BT_DSP;
        }
        if (NetflixDeviceAudioProfile.ROUTE_WIRED.equals(route)) {
            return KEY_AUDIO_PROF_WIRED_DSP;
        }
        return KEY_AUDIO_PROF_SPK_DSP;
    }

    public static int getDeviceProfileBoostDb(String route) {
        int fallback = NetflixDeviceAudioProfile.ROUTE_SPEAKER.equals(route) ? 6 : 0;
        int v = getInt(profileDbKey(route), fallback);
        return Math.max(0, Math.min(15, v));
    }

    public static void setDeviceProfileBoostDb(String route, int db) {
        putInt(profileDbKey(route), Math.max(0, Math.min(15, db)));
    }

    public static String getDeviceProfileDspPreset(String route) {
        String fallback = NetflixDeviceAudioProfile.ROUTE_SPEAKER.equals(route)
                ? NetflixAudioDsp.PRESET_DIALOGUE
                : NetflixAudioDsp.PRESET_OFF;
        String raw = getString(profileDspKey(route), fallback);
        if (NetflixAudioDsp.PRESET_NIGHT_DRC.equals(raw)
                || NetflixAudioDsp.PRESET_DIALOGUE.equals(raw)
                || NetflixAudioDsp.PRESET_CINEMA_BASS.equals(raw)
                || NetflixAudioDsp.PRESET_CUSTOM.equals(raw)
                || NetflixAudioDsp.PRESET_OFF.equals(raw)) {
            return raw;
        }
        return fallback;
    }

    public static void setDeviceProfileDspPreset(String route, String preset) {
        String clean = NetflixAudioDsp.PRESET_OFF;
        if (NetflixAudioDsp.PRESET_NIGHT_DRC.equals(preset)
                || NetflixAudioDsp.PRESET_DIALOGUE.equals(preset)
                || NetflixAudioDsp.PRESET_CINEMA_BASS.equals(preset)
                || NetflixAudioDsp.PRESET_CUSTOM.equals(preset)) {
            clean = preset;
        }
        putString(profileDspKey(route), clean);
    }

    public static int getAudioBalancePct() {
        int v = getInt(KEY_AUDIO_BALANCE_PCT, defaultInt(KEY_AUDIO_BALANCE_PCT, 0));
        return Math.max(-100, Math.min(100, v));
    }

    public static void setAudioBalancePct(int pct) {
        putInt(KEY_AUDIO_BALANCE_PCT, Math.max(-100, Math.min(100, pct)));
    }

    public static boolean getBoolean(String key, boolean fallback) {
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            try {
                return p.getBoolean(key, fallback);
            } catch (ClassCastException ignored) {
                return fallback;
            }
        }
        Object v = MEMORY_PREFS.get(key);
        return v instanceof Boolean ? (Boolean) v : fallback;
    }

    public static void putBoolean(String key, boolean value) {
        MEMORY_PREFS.put(key, value);
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            p.edit().putBoolean(key, value).apply();
        }
    }

    public static int getBrowseFontScalePct() {
        return NetflixWaveRStudio.clampFontScalePct(
                getInt(KEY_BROWSE_FONT_SCALE_PCT, defaultInt(KEY_BROWSE_FONT_SCALE_PCT, NetflixWaveRStudio.DEFAULT_FONT_SCALE_PCT)));
    }

    public static void setBrowseFontScalePct(int pct) {
        putInt(KEY_BROWSE_FONT_SCALE_PCT, NetflixWaveRStudio.clampFontScalePct(pct));
    }

    // ---- Wave X Getters / Setters ----

    public static boolean isShowCinemaStatsHud() {
        return getBoolean(KEY_SHOW_CINEMA_STATS_HUD, defaultBoolean(KEY_SHOW_CINEMA_STATS_HUD, false));
    }

    public static void setShowCinemaStatsHud(boolean v) {
        putBoolean(KEY_SHOW_CINEMA_STATS_HUD, v);
    }

    public static int getManualBitrateCeilingKbps() {
        int v = getInt(KEY_MANUAL_BITRATE_CEILING_KBPS, defaultInt(KEY_MANUAL_BITRATE_CEILING_KBPS, 0));
        return Math.max(0, Math.min(50_000, v));
    }

    public static void setManualBitrateCeilingKbps(int kbps) {
        putInt(KEY_MANUAL_BITRATE_CEILING_KBPS, Math.max(0, Math.min(50_000, kbps)));
    }

    /** 0 = Fill-Screen (stock setZoom(true)), 100 = Native Fit, 105..135 = Granular scale %. */
    public static int getVideoZoomPercent() {
        int v = getInt(KEY_VIDEO_ZOOM_PCT, defaultInt(KEY_VIDEO_ZOOM_PCT, 0));
        if (v <= 0) return 0;
        return Math.max(100, Math.min(135, v));
    }

    public static void setVideoZoomPercent(int pct) {
        int clean = pct <= 0 ? 0 : Math.max(100, Math.min(135, pct));
        putInt(KEY_VIDEO_ZOOM_PCT, clean);
    }

    public static int getDarkSceneLiftPercent() {
        int v = getInt(KEY_DARK_SCENE_LIFT_PCT, defaultInt(KEY_DARK_SCENE_LIFT_PCT, 0));
        return Math.max(0, Math.min(45, v));
    }

    public static void setDarkSceneLiftPercent(int pct) {
        putInt(KEY_DARK_SCENE_LIFT_PCT, Math.max(0, Math.min(45, pct)));
    }

    public static String getExternalSubPosition() {
        String raw = getString(KEY_EXT_SUB_POS, defaultString(KEY_EXT_SUB_POS, NetflixExternalSubtitles.POS_TOP));
        return NetflixExternalSubtitles.POS_BOTTOM.equalsIgnoreCase(raw)
                ? NetflixExternalSubtitles.POS_BOTTOM
                : NetflixExternalSubtitles.POS_TOP;
    }

    public static void setExternalSubPosition(String pos) {
        String clean = NetflixExternalSubtitles.POS_BOTTOM.equalsIgnoreCase(pos)
                ? NetflixExternalSubtitles.POS_BOTTOM
                : NetflixExternalSubtitles.POS_TOP;
        putString(KEY_EXT_SUB_POS, clean);
    }

    public static int getExternalSubFontSp() {
        int v = getInt(KEY_EXT_SUB_FONT_SP, defaultInt(KEY_EXT_SUB_FONT_SP, 18));
        return Math.max(NetflixExternalSubtitles.MIN_FONT_SP, Math.min(NetflixExternalSubtitles.MAX_FONT_SP, v));
    }

    public static void setExternalSubFontSp(int sp) {
        putInt(KEY_EXT_SUB_FONT_SP, Math.max(NetflixExternalSubtitles.MIN_FONT_SP,
                Math.min(NetflixExternalSubtitles.MAX_FONT_SP, sp)));
    }

    public static boolean isBlockBluetoothScan() {
        return getBoolean(KEY_BLOCK_BLUETOOTH_SCAN, defaultBoolean(KEY_BLOCK_BLUETOOTH_SCAN, false));
    }

    public static void setBlockBluetoothScan(boolean v) {
        putBoolean(KEY_BLOCK_BLUETOOTH_SCAN, v);
    }

    // ---- Wave Y Getters / Setters ----

    public static String getCustomEqBands() {
        String raw = getString(KEY_CUSTOM_EQ_BANDS, defaultString(KEY_CUSTOM_EQ_BANDS, NetflixAudioEqStudio.DEFAULT_BANDS));
        return NetflixAudioEqStudio.serializeBands(NetflixAudioEqStudio.parseBands(raw));
    }

    public static void setCustomEqBands(String raw) {
        putString(KEY_CUSTOM_EQ_BANDS, NetflixAudioEqStudio.serializeBands(NetflixAudioEqStudio.parseBands(raw)));
    }

    public static boolean isShowCinemaClock() {
        return getBoolean(KEY_SHOW_CINEMA_CLOCK, defaultBoolean(KEY_SHOW_CINEMA_CLOCK, false));
    }

    public static void setShowCinemaClock(boolean v) {
        putBoolean(KEY_SHOW_CINEMA_CLOCK, v);
    }

    public static boolean isKeyboardShortcutsEnabled() {
        return getBoolean(KEY_KEYBOARD_SHORTCUTS, defaultBoolean(KEY_KEYBOARD_SHORTCUTS, true));
    }

    public static void setKeyboardShortcutsEnabled(boolean v) {
        putBoolean(KEY_KEYBOARD_SHORTCUTS, v);
    }

    public static int getSwipeSeekRangeSec() {
        int v = getInt(KEY_SWIPE_SEEK_RANGE_SEC, defaultInt(KEY_SWIPE_SEEK_RANGE_SEC, 120));
        return Math.max(30, Math.min(300, v));
    }

    public static void setSwipeSeekRangeSec(int sec) {
        putInt(KEY_SWIPE_SEEK_RANGE_SEC, Math.max(30, Math.min(300, sec)));
    }

    public static int getGestureSensitivityPct() {
        int v = getInt(KEY_GESTURE_SENSITIVITY_PCT, defaultInt(KEY_GESTURE_SENSITIVITY_PCT, 100));
        return Math.max(50, Math.min(180, v));
    }

    public static void setGestureSensitivityPct(int pct) {
        putInt(KEY_GESTURE_SENSITIVITY_PCT, Math.max(50, Math.min(180, pct)));
    }

    // ---- Wave Z Getters / Setters (2026 User Feedback Killers) ----

    public static boolean isHidePodcasts() {
        return getBoolean(KEY_HIDE_PODCASTS, defaultBoolean(KEY_HIDE_PODCASTS, true));
    }

    public static void setHidePodcasts(boolean v) {
        putBoolean(KEY_HIDE_PODCASTS, v);
    }

    public static boolean isDedupeHomeFeed() {
        return getBoolean(KEY_DEDUPE_HOME_FEED, defaultBoolean(KEY_DEDUPE_HOME_FEED, false));
    }

    public static void setDedupeHomeFeed(boolean v) {
        putBoolean(KEY_DEDUPE_HOME_FEED, v);
    }

    public static String getHomeBlacklistKeywords() {
        return getString(KEY_HOME_BLACKLIST_KEYWORDS, defaultString(KEY_HOME_BLACKLIST_KEYWORDS, ""));
    }

    public static void setHomeBlacklistKeywords(String csv) {
        putString(KEY_HOME_BLACKLIST_KEYWORDS, NetflixHomeFeedGuard.normalizeBlacklistCsv(csv));
    }

    public static boolean isAntiSpoilerEpisodes() {
        return getBoolean(KEY_ANTI_SPOILER_EPISODES, defaultBoolean(KEY_ANTI_SPOILER_EPISODES, false));
    }

    public static void setAntiSpoilerEpisodes(boolean v) {
        putBoolean(KEY_ANTI_SPOILER_EPISODES, v);
    }

    public static boolean isDetailsLookupChipEnabled() {
        return getBoolean(KEY_DETAILS_LOOKUP_CHIP, defaultBoolean(KEY_DETAILS_LOOKUP_CHIP, true));
    }

    public static void setDetailsLookupChipEnabled(boolean v) {
        putBoolean(KEY_DETAILS_LOOKUP_CHIP, v);
    }

    public static boolean isStripSdhSubtitles() {
        return getBoolean(KEY_STRIP_SDH_SUBTITLES, defaultBoolean(KEY_STRIP_SDH_SUBTITLES, false));
    }

    public static void setStripSdhSubtitles(boolean v) {
        putBoolean(KEY_STRIP_SDH_SUBTITLES, v);
    }

    public static boolean isCaptureSubtitleTranscript() {
        return getBoolean(KEY_CAPTURE_SUBTITLE_TRANSCRIPT, defaultBoolean(KEY_CAPTURE_SUBTITLE_TRANSCRIPT, false));
    }

    public static void setCaptureSubtitleTranscript(boolean v) {
        putBoolean(KEY_CAPTURE_SUBTITLE_TRANSCRIPT, v);
    }

    public static boolean isPreferNonSdh() {
        return getBoolean(KEY_PREFER_NON_SDH, defaultBoolean(KEY_PREFER_NON_SDH, true));
    }

    public static void setPreferNonSdh(boolean v) {
        putBoolean(KEY_PREFER_NON_SDH, v);
    }

    public static String getSubtitleCharOpacity() {
        String raw = getString(KEY_SUB_CHAR_OPACITY, defaultString(KEY_SUB_CHAR_OPACITY, "OPAQUE"));
        return "SEMI_TRANSPARENT".equalsIgnoreCase(raw) ? "SEMI_TRANSPARENT" : "OPAQUE";
    }

    public static void setSubtitleCharOpacity(String opacity) {
        putString(KEY_SUB_CHAR_OPACITY, "SEMI_TRANSPARENT".equalsIgnoreCase(opacity) ? "SEMI_TRANSPARENT" : "OPAQUE");
    }

    public static boolean isFixSubtitleHyperOsDim() {
        return getBoolean(KEY_FIX_SUB_HYPEROS_DIM, defaultBoolean(KEY_FIX_SUB_HYPEROS_DIM, true));
    }

    public static void setFixSubtitleHyperOsDim(boolean v) {
        putBoolean(KEY_FIX_SUB_HYPEROS_DIM, v);
    }

    public static boolean isPauseOnScreenOff() {
        return getBoolean(KEY_PAUSE_ON_SCREEN_OFF, defaultBoolean(KEY_PAUSE_ON_SCREEN_OFF, false));
    }

    public static void setPauseOnScreenOff(boolean v) {
        putBoolean(KEY_PAUSE_ON_SCREEN_OFF, v);
    }

    public static boolean isPreventTapSeek() {
        return getBoolean(KEY_PREVENT_TAP_SEEK, defaultBoolean(KEY_PREVENT_TAP_SEEK, false));
    }

    public static void setPreventTapSeek(boolean v) {
        putBoolean(KEY_PREVENT_TAP_SEEK, v);
    }

    public static String getCueTextFieldName() {
        return defaultString(KEY_CUE_TEXT_FIELD, "");
    }

    public static String getEpisodeFieldsPacked() {
        return defaultString(KEY_EPISODE_FIELDS_PACKED, "");
    }

    public static int getInt(String key, int fallback) {
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            try {
                return p.getInt(key, fallback);
            } catch (ClassCastException ignored) {
                return fallback;
            }
        }
        Object v = MEMORY_PREFS.get(key);
        return v instanceof Number ? ((Number) v).intValue() : fallback;
    }

    public static void putInt(String key, int value) {
        MEMORY_PREFS.put(key, value);
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            p.edit().putInt(key, value).apply();
        }
    }

    public static long getLong(String key, long fallback) {
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            try {
                return p.getLong(key, fallback);
            } catch (ClassCastException ignored) {
                return fallback;
            }
        }
        Object v = MEMORY_PREFS.get(key);
        return v instanceof Number ? ((Number) v).longValue() : fallback;
    }

    public static void putLong(String key, long value) {
        MEMORY_PREFS.put(key, value);
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            p.edit().putLong(key, value).apply();
        }
    }

    public static String getString(String key, String fallback) {
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            try {
                return p.getString(key, fallback);
            } catch (ClassCastException ignored) {
                return fallback;
            }
        }
        Object v = MEMORY_PREFS.get(key);
        return v instanceof String ? (String) v : fallback;
    }

    public static void putString(String key, String value) {
        if (value == null) {
            MEMORY_PREFS.remove(key);
        } else {
            MEMORY_PREFS.put(key, value);
        }
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            SharedPreferences.Editor ed = p.edit();
            if (value == null) {
                ed.remove(key);
            } else {
                ed.putString(key, value);
            }
            ed.apply();
        }
    }

    private static boolean defaultBoolean(String key, boolean fallback) {
        String s = PATCH_DEFAULTS.get(key);
        if ("true".equalsIgnoreCase(s)) {
            return true;
        }
        if ("false".equalsIgnoreCase(s)) {
            return false;
        }
        return fallback;
    }

    private static int defaultInt(String key, int fallback) {
        String s = PATCH_DEFAULTS.get(key);
        if (s != null) {
            try {
                return Integer.parseInt(s.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return fallback;
    }

    private static String defaultString(String key, String fallback) {
        String s = PATCH_DEFAULTS.get(key);
        return s != null && !s.isEmpty() ? s : fallback;
    }

    public static void resetAllToDefaults() {
        String lockKey = NetflixPatchFeature.APP_LOCK.prefKey;
        SharedPreferences p = ensurePrefs();
        boolean hadLock = MEMORY_PREFS.containsKey(lockKey) || (p != null && p.contains(lockKey));
        boolean keepLock = getBoolean(lockKey, false);
        boolean hadTimeout = MEMORY_PREFS.containsKey(KEY_APP_LOCK_TIMEOUT_SEC) || (p != null && p.contains(KEY_APP_LOCK_TIMEOUT_SEC));
        int keepTimeout = getAppLockTimeoutSec();
        MEMORY_PREFS.clear();
        if (hadLock) MEMORY_PREFS.put(lockKey, keepLock);
        if (hadTimeout) MEMORY_PREFS.put(KEY_APP_LOCK_TIMEOUT_SEC, keepTimeout);
        if (p != null) {
            SharedPreferences.Editor ed = p.edit().clear();
            if (hadLock) ed.putBoolean(lockKey, keepLock);
            if (hadTimeout) ed.putInt(KEY_APP_LOCK_TIMEOUT_SEC, keepTimeout);
            ed.commit();
        }
    }

    private static final int MAX_BACKUP_JSON_CHARS = 65_536;
    private static final int MAX_BACKUP_KEYS = 256;

    /** Strict per-type positive allowlists for portable, non-sensitive Netflix X0R keys (excludes proxy, App Lock, Master Pause, PII, stats, ephemeral state). */
    private static final Set<String> BOOLEAN_EXPORT_KEYS = buildBooleanExportKeys();
    private static final Map<String, int[]> INT_EXPORT_RANGES = buildIntExportRanges();
    private static final Set<String> STRING_EXPORT_KEYS = buildStringExportKeys();
    private static final Map<String, Set<String>> STRING_ENUM_ALLOWLISTS = buildStringEnumAllowlists();

    private static Set<String> buildBooleanExportKeys() {
        Set<String> s = new HashSet<>();
        for (NetflixPatchFeature f : NetflixPatchFeature.values()) {
            if (f != NetflixPatchFeature.APP_LOCK && f != NetflixPatchFeature.NETWORK_PROXY
                    && f.prefKey != null && !f.prefKey.isEmpty()) {
                s.add(f.prefKey);
            }
        }
        Collections.addAll(s,
                KEY_SKIP_INTROS, KEY_SKIP_RECAPS, KEY_SKIP_CUSTOM, KEY_AUTO_NEXT_EPISODE,
                KEY_DISABLE_PREVIEWS, KEY_DISABLE_NEXT_EPISODE,
                KEY_HIDE_TAB_CLIPS, KEY_HIDE_TAB_UPNEXT, KEY_HIDE_TAB_SEARCH, KEY_HIDE_TAB_MY_NETFLIX, KEY_HIDE_TAB_GAMES,
                KEY_AMOLED_ELEVATED,
                KEY_SPOOF_ANDROID_ID, KEY_SPOOF_WIFI, KEY_HIDE_VPN, KEY_ZERO_AD_ID, KEY_MINIMIZE_NET_FP, KEY_HIDE_CARRIER,
                KEY_FORCE_AV1, KEY_FORCE_HDR10, KEY_FORCE_DOLBY_VISION, KEY_FORCE_AV1_HDR10PLUS, KEY_FORCE_SDR, KEY_UNLOCK_PIP,
                KEY_HIDE_BILLBOARD, KEY_HIDE_COMING_SOON, KEY_HIDE_TOP_TEN, KEY_HIDE_TRENDING_CLIPS,
                KEY_OFFLINE_MULTICHANNEL, KEY_OFFLINE_FORCE_ENABLE,
                KEY_SWIPE_BRIGHTNESS, KEY_SWIPE_VOLUME,
                KEY_CATALOG_MERGE_TRACKS, KEY_AUTO_PROFILE_COLD_ONLY,
                KEY_BLOCK_HARD_UMA, KEY_STRIP_SHARE_LOCALE,
                KEY_HIDE_BTN_MOMENTS, KEY_HIDE_BTN_CAST, KEY_HIDE_BTN_LOCK, KEY_HIDE_BTN_REPORT, KEY_HIDE_BTN_NEXT, KEY_HIDE_BTN_KEYPLAYS,
                KEY_SHOW_TOOLBOX_PILL, KEY_EAR_HEALTH_AUTO_STEP_DOWN,
                KEY_SHOW_CINEMA_STATS_HUD, KEY_BLOCK_BLUETOOTH_SCAN,
                KEY_SHOW_CINEMA_CLOCK, KEY_KEYBOARD_SHORTCUTS,
                KEY_HIDE_PODCASTS, KEY_DEDUPE_HOME_FEED, KEY_ANTI_SPOILER_EPISODES,
                KEY_DETAILS_LOOKUP_CHIP, KEY_STRIP_SDH_SUBTITLES, KEY_CAPTURE_SUBTITLE_TRANSCRIPT, KEY_PREFER_NON_SDH,
                KEY_FIX_SUB_HYPEROS_DIM, KEY_PAUSE_ON_SCREEN_OFF, KEY_PREVENT_TAP_SEEK
        );
        return Collections.unmodifiableSet(s);
    }

    private static Map<String, int[]> buildIntExportRanges() {
        Map<String, int[]> m = new HashMap<>();
        m.put(KEY_HOLD_SPEED_X10, new int[]{10, 30});
        m.put(KEY_SEEK_STEP_SECONDS, new int[]{3, 60});
        m.put(KEY_WATCH_GUARD_MINUTES, new int[]{15, 240});
        m.put(KEY_SUB_SIZE_PCT, new int[]{50, 220});
        m.put(KEY_PERSISTENT_SPEED_X100, new int[]{50, 300});
        m.put(KEY_SPEED_SLIDER_MAX_X10, new int[]{15, 30});
        m.put(KEY_AUDIO_BOOST_DB, new int[]{0, 15});
        m.put(KEY_SUB_BOTTOM_MARGIN_PCT, new int[]{0, 35});
        m.put(KEY_CONTROLS_TIMEOUT_MS, new int[]{0, 60_000});
        m.put(KEY_NIGHT_DIM_PCT, new int[]{0, 80});
        m.put(KEY_EAR_HEALTH_THRESHOLD_MIN, new int[]{15, 120});
        m.put(KEY_VOLUME_KEY_HOLD_MS, new int[]{300, 800});
        m.put(KEY_AUDIO_PROF_BT_DB, new int[]{0, 15});
        m.put(KEY_AUDIO_PROF_WIRED_DB, new int[]{0, 15});
        m.put(KEY_AUDIO_PROF_SPK_DB, new int[]{0, 15});
        m.put(KEY_AUDIO_BALANCE_PCT, new int[]{-100, 100});
        m.put(KEY_BROWSE_FONT_SCALE_PCT, new int[]{NetflixWaveRStudio.MIN_FONT_SCALE_PCT, NetflixWaveRStudio.MAX_FONT_SCALE_PCT});
        m.put(KEY_MANUAL_BITRATE_CEILING_KBPS, new int[]{0, 50_000});
        m.put(KEY_VIDEO_ZOOM_PCT, new int[]{0, 135});
        m.put(KEY_DARK_SCENE_LIFT_PCT, new int[]{0, 45});
        m.put(KEY_EXT_SUB_FONT_SP, new int[]{NetflixExternalSubtitles.MIN_FONT_SP, NetflixExternalSubtitles.MAX_FONT_SP});
        m.put(KEY_SWIPE_SEEK_RANGE_SEC, new int[]{30, 300});
        m.put(KEY_GESTURE_SENSITIVITY_PCT, new int[]{50, 180});
        return Collections.unmodifiableMap(m);
    }

    private static Set<String> buildStringExportKeys() {
        Set<String> s = new HashSet<>();
        Collections.addAll(s,
                KEY_LANGUAGE,
                KEY_FAVORITE_GENRES,
                KEY_CATALOG_LOCALE,
                KEY_SUB_COLOR, KEY_SUB_BG_OPACITY, KEY_SUB_EDGE, KEY_SUB_FONT_FAMILY,
                KEY_AUDIO_DSP_PRESET,
                KEY_PREF_AUDIO_LANG, KEY_PREF_SUB_LANG,
                KEY_CUSTOM_CARRIER_NAME,
                KEY_PLAYER_ORIENTATION_MODE,
                KEY_NIGHT_TINT_MODE,
                KEY_REFRESH_RATE_MODE,
                KEY_AUDIO_PROF_BT_DSP, KEY_AUDIO_PROF_WIRED_DSP, KEY_AUDIO_PROF_SPK_DSP,
                KEY_EXT_SUB_POS, KEY_CUSTOM_EQ_BANDS,
                KEY_HOME_BLACKLIST_KEYWORDS, KEY_SUB_CHAR_OPACITY
        );
        return Collections.unmodifiableSet(s);
    }

    private static Set<String> setOf(String... vals) {
        Set<String> s = new HashSet<>();
        Collections.addAll(s, vals);
        return Collections.unmodifiableSet(s);
    }

    private static Map<String, Set<String>> buildStringEnumAllowlists() {
        Map<String, Set<String>> m = new HashMap<>();
        Set<String> dspPresets = setOf(
                NetflixAudioDsp.PRESET_OFF,
                NetflixAudioDsp.PRESET_NIGHT_DRC,
                NetflixAudioDsp.PRESET_DIALOGUE,
                NetflixAudioDsp.PRESET_CINEMA_BASS,
                NetflixAudioDsp.PRESET_CUSTOM
        );
        m.put(KEY_LANGUAGE, setOf(NetflixI18n.LANG_AUTO, NetflixI18n.LANG_VI, NetflixI18n.LANG_TR, NetflixI18n.LANG_EN));
        m.put(KEY_AUDIO_DSP_PRESET, dspPresets);
        m.put(KEY_AUDIO_PROF_BT_DSP, dspPresets);
        m.put(KEY_AUDIO_PROF_WIRED_DSP, dspPresets);
        m.put(KEY_AUDIO_PROF_SPK_DSP, dspPresets);
        m.put(KEY_NIGHT_TINT_MODE, setOf(
                NetflixPlayerToolbox.TINT_OFF,
                NetflixPlayerToolbox.TINT_WARM,
                NetflixPlayerToolbox.TINT_CANDLE,
                NetflixPlayerToolbox.TINT_AMBER
        ));
        m.put(KEY_REFRESH_RATE_MODE, setOf(
                NetflixLifecycleController.HZ_AUTO,
                NetflixLifecycleController.HZ_SMART,
                NetflixLifecycleController.HZ_120,
                NetflixLifecycleController.HZ_90,
                NetflixLifecycleController.HZ_60
        ));
        m.put(KEY_PLAYER_ORIENTATION_MODE, setOf(
                NetflixRotationLock.ORIENT_DEFAULT,
                NetflixRotationLock.ORIENT_LANDSCAPE,
                NetflixRotationLock.ORIENT_REVERSE_LANDSCAPE,
                NetflixRotationLock.ORIENT_SENSOR_LANDSCAPE,
                NetflixRotationLock.ORIENT_PORTRAIT,
                NetflixRotationLock.ORIENT_AUTO_SENSOR
        ));
        m.put(KEY_EXT_SUB_POS, setOf(
                NetflixExternalSubtitles.POS_TOP,
                NetflixExternalSubtitles.POS_BOTTOM
        ));
        m.put(KEY_SUB_CHAR_OPACITY, setOf("opaque", "semi_transparent"));
        return Collections.unmodifiableMap(m);
    }

    private static String sanitizeImportedString(String key, String raw) {
        if (raw == null) {
            return null;
        }
        int maxLen = KEY_FAVORITE_GENRES.equals(key) ? 2048 : 128;
        if (raw.length() > maxLen) {
            return null;
        }
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c < 0x20 || c == 0x7F || (c >= 0x202A && c <= 0x202E) || (c >= 0x2066 && c <= 0x2069)) {
                continue;
            }
            sb.append(c);
        }
        String clean = sb.toString().trim();
        if (KEY_LANGUAGE.equals(key)) {
            if (!app.zaxor.aurora.AuroraI18n.isSupportedMode(clean)) return null;
            String norm = app.zaxor.aurora.AuroraI18n.normalizeMode(clean);
            app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(norm);
            return norm;
        }
        Set<String> allowed = STRING_ENUM_ALLOWLISTS.get(key);
        if (allowed != null) {
            String lower = clean.toLowerCase(Locale.ROOT);
            return allowed.contains(lower) ? lower : null;
        }
        return clean;
    }

    static boolean isExportableKey(String k) {
        return k != null && (BOOLEAN_EXPORT_KEYS.contains(k)
                || INT_EXPORT_RANGES.containsKey(k)
                || STRING_EXPORT_KEYS.contains(k));
    }

    public static String exportJson() {
        JSONObject root = new JSONObject();
        try {
            root.put("schema", 1);
            root.put("app", "netflix");
            JSONObject settings = new JSONObject();
            SharedPreferences p = ensurePrefs();
            if (p != null) {
                for (Map.Entry<String, ?> entry : p.getAll().entrySet()) {
                    String k = entry.getKey();
                    Object v = entry.getValue();
                    if ((BOOLEAN_EXPORT_KEYS.contains(k) && v instanceof Boolean)
                            || (INT_EXPORT_RANGES.containsKey(k) && v instanceof Integer)
                            || (STRING_EXPORT_KEYS.contains(k) && v instanceof String)) {
                        settings.put(k, v);
                    }
                }
            } else {
                for (Map.Entry<String, Object> entry : MEMORY_PREFS.entrySet()) {
                    String k = entry.getKey();
                    Object v = entry.getValue();
                    if ((BOOLEAN_EXPORT_KEYS.contains(k) && v instanceof Boolean)
                            || (INT_EXPORT_RANGES.containsKey(k) && v instanceof Integer)
                            || (STRING_EXPORT_KEYS.contains(k) && v instanceof String)) {
                        settings.put(k, v);
                    }
                }
            }
            root.put("settings", settings);
        } catch (Throwable ignored) {
        }
        return root.toString();
    }

    /** Returns expected value type ('b' boolean, 'i' int, 's' string, or 0 if not exportable). */
    static char expectedExportType(String k) {
        if (k == null) return 0;
        if (STRING_EXPORT_KEYS.contains(k)) return 's';
        if (INT_EXPORT_RANGES.containsKey(k)) return 'i';
        if (BOOLEAN_EXPORT_KEYS.contains(k)) return 'b';
        return 0;
    }

    public static int importJson(String json) {
        if (json == null || json.length() > MAX_BACKUP_JSON_CHARS || json.trim().isEmpty()) {
            return -1;
        }
        try {
            JSONObject root = new JSONObject(json);
            JSONObject settings = root.optJSONObject("settings");
            if (settings == null) {
                settings = root;
            }
            SharedPreferences p = ensurePrefs();
            SharedPreferences.Editor batch = p != null ? p.edit() : null;
            int count = 0;
            int inspected = 0;
            int maxInspect = MAX_BACKUP_KEYS * 2;
            String importedLang = null;
            Iterator<String> keys = settings.keys();
            while (keys.hasNext() && count < MAX_BACKUP_KEYS && inspected < maxInspect) {
                inspected++;
                String k = keys.next();
                char expected = expectedExportType(k);
                if (expected == 0) {
                    continue;
                }
                Object val = settings.get(k);
                if (expected == 'b') {
                    if (val instanceof Boolean) {
                        boolean bv = (Boolean) val;
                        MEMORY_PREFS.put(k, bv);
                        if (batch != null) {
                            batch.putBoolean(k, bv);
                        }
                        count++;
                    }
                } else if (expected == 'i') {
                    if (val instanceof Integer || val instanceof Long) {
                        long lv = ((Number) val).longValue();
                        int[] range = INT_EXPORT_RANGES.get(k);
                        int min = range[0];
                        int max = range[1];
                        int clamped = lv < min ? min : (lv > max ? max : (int) lv);
                        MEMORY_PREFS.put(k, clamped);
                        if (batch != null) {
                            batch.putInt(k, clamped);
                        }
                        count++;
                    }
                } else if (expected == 's') {
                    if (val instanceof String) {
                        String clean = sanitizeImportedString(k, (String) val);
                        if (clean != null) {
                            MEMORY_PREFS.put(k, clean);
                            if (batch != null) {
                                batch.putString(k, clean);
                            }
                            if (KEY_LANGUAGE.equals(k)) {
                                importedLang = clean;
                            }
                            count++;
                        }
                    }
                }
            }
            if (batch != null && count > 0) {
                batch.commit();
            }
            if (importedLang != null) {
                app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(importedLang);
            }
            return count;
        } catch (Throwable t) {
            NetflixLogger.error("Settings import failed", t);
            return -1;
        }
    }

    static void clearTestState() {
        APPLIED_FEATURES.clear();
        PATCH_DEFAULTS.clear();
        MEMORY_PREFS.clear();
        appContext = null;
        prefs = null;
    }
}
