// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixSettings.java
package app.zaxor.extension.netflix;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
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
        if (prefs == null) {
            prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }

    public static Context getAppContext() {
        Context ctx = appContext;
        if (ctx != null) {
            return ctx;
        }
        try {
            ctx = (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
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
        putString(KEY_LANGUAGE, lang == null ? NetflixI18n.LANG_AUTO : lang);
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
        return (raw == null || raw.trim().isEmpty()) ? "white" : raw.trim().toLowerCase();
    }

    public static void setSubtitleColor(String color) {
        putString(KEY_SUB_COLOR, (color == null || color.trim().isEmpty()) ? "white" : color.trim().toLowerCase());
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
        return (raw == null || raw.trim().isEmpty()) ? "NONE" : raw.trim().toUpperCase();
    }

    public static void setSubtitleBgOpacity(String opacity) {
        putString(KEY_SUB_BG_OPACITY, (opacity == null || opacity.trim().isEmpty()) ? "NONE" : opacity.trim().toUpperCase());
    }

    public static String getSubtitleEdgeStyle() {
        String raw = getString(KEY_SUB_EDGE, defaultString(KEY_SUB_EDGE, "DROP_SHADOW"));
        return (raw == null || raw.trim().isEmpty()) ? "DROP_SHADOW" : raw.trim().toUpperCase();
    }

    public static void setSubtitleEdgeStyle(String edge) {
        putString(KEY_SUB_EDGE, (edge == null || edge.trim().isEmpty()) ? "DROP_SHADOW" : edge.trim().toUpperCase());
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
        return (raw == null || raw.trim().isEmpty()) ? "default" : raw.trim().toLowerCase();
    }

    public static void setPrefAudioLang(String lang) {
        putString(KEY_PREF_AUDIO_LANG, (lang == null || lang.trim().isEmpty()) ? "default" : lang.trim().toLowerCase());
    }

    public static String getPrefSubLang() {
        String raw = getString(KEY_PREF_SUB_LANG, defaultString(KEY_PREF_SUB_LANG, "default"));
        return (raw == null || raw.trim().isEmpty()) ? "default" : raw.trim().toLowerCase();
    }

    public static void setPrefSubLang(String lang) {
        putString(KEY_PREF_SUB_LANG, (lang == null || lang.trim().isEmpty()) ? "default" : lang.trim().toLowerCase());
    }

    // ---- Wave 5 Getters / Setters ----

    public static String getAudioDspPreset() {
        String raw = getString(KEY_AUDIO_DSP_PRESET, defaultString(KEY_AUDIO_DSP_PRESET, NetflixAudioDsp.PRESET_OFF));
        return (raw == null || raw.trim().isEmpty()) ? NetflixAudioDsp.PRESET_OFF : raw.trim().toLowerCase();
    }

    public static void setAudioDspPreset(String preset) {
        putString(KEY_AUDIO_DSP_PRESET, (preset == null || preset.trim().isEmpty())
                ? NetflixAudioDsp.PRESET_OFF : preset.trim().toLowerCase());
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
        return (raw == null || raw.trim().isEmpty()) ? "default" : raw.trim().toLowerCase();
    }

    public static void setSubtitleFontFamily(String font) {
        putString(KEY_SUB_FONT_FAMILY, (font == null || font.trim().isEmpty()) ? "default" : font.trim().toLowerCase());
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
        return v;
    }

    public static void setControlsTimeoutMs(int ms) {
        putInt(KEY_CONTROLS_TIMEOUT_MS, Math.max(0, ms));
    }

    public static String getPlayerOrientationMode() {
        String raw = getString(KEY_PLAYER_ORIENTATION_MODE, defaultString(KEY_PLAYER_ORIENTATION_MODE, NetflixRotationLock.ORIENT_DEFAULT));
        return (raw == null || raw.trim().isEmpty()) ? NetflixRotationLock.ORIENT_DEFAULT : raw.trim().toLowerCase();
    }

    public static void setPlayerOrientationMode(String mode) {
        putString(KEY_PLAYER_ORIENTATION_MODE, (mode == null || mode.trim().isEmpty())
                ? NetflixRotationLock.ORIENT_DEFAULT : mode.trim().toLowerCase());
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
        return (raw == null || raw.trim().isEmpty()) ? NetflixPlayerToolbox.TINT_OFF : raw.trim().toLowerCase();
    }

    public static void setNightTintMode(String tint) {
        putString(KEY_NIGHT_TINT_MODE, (tint == null || tint.trim().isEmpty())
                ? NetflixPlayerToolbox.TINT_OFF : tint.trim().toLowerCase());
    }

    public static boolean isShowPlayerToolboxPill() {
        return getBoolean(KEY_SHOW_TOOLBOX_PILL, defaultBoolean(KEY_SHOW_TOOLBOX_PILL, true));
    }

    public static void setShowPlayerToolboxPill(boolean v) {
        putBoolean(KEY_SHOW_TOOLBOX_PILL, v);
    }

    public static String getRefreshRateMode() {
        String raw = getString(KEY_REFRESH_RATE_MODE, defaultString(KEY_REFRESH_RATE_MODE, NetflixLifecycleController.HZ_SMART));
        return (raw == null || raw.trim().isEmpty()) ? NetflixLifecycleController.HZ_AUTO : raw.trim().toLowerCase();
    }

    public static void setRefreshRateMode(String mode) {
        putString(KEY_REFRESH_RATE_MODE, (mode == null || mode.trim().isEmpty())
                ? NetflixLifecycleController.HZ_AUTO : mode.trim().toLowerCase());
    }

    public static String getProxyType() {
        String raw = getString(KEY_PROXY_TYPE, defaultString(KEY_PROXY_TYPE, NetflixProxyRouter.TYPE_SOCKS));
        return (raw == null || raw.trim().isEmpty()) ? NetflixProxyRouter.TYPE_SOCKS : raw.trim().toLowerCase();
    }

    public static void setProxyType(String type) {
        putString(KEY_PROXY_TYPE, (type == null || type.trim().isEmpty())
                ? NetflixProxyRouter.TYPE_SOCKS : type.trim().toLowerCase());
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
        return getProxyType().toUpperCase() + " " + host + ":" + port;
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
        MEMORY_PREFS.clear();
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            p.edit().clear().apply();
        }
    }

    private static final int MAX_BACKUP_JSON_CHARS = 65_536;
    private static final int MAX_BACKUP_KEYS = 256;

    static boolean isExportableKey(String k) {
        return k != null
                && k.startsWith("nf_")
                && !KEY_SLEEP_TIMER_END_MS.equals(k)
                && !KEY_PROXY_USER.equals(k)
                && !KEY_PROXY_PASS.equals(k)
                && !KEY_PAUSED.equals(k)
                && !KEY_APP_LOCK_TIMEOUT_SEC.equals(k)
                && !NetflixPatchFeature.APP_LOCK.prefKey.equals(k);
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
                    if (isExportableKey(k)) {
                        settings.put(k, entry.getValue());
                    }
                }
            } else {
                for (Map.Entry<String, Object> entry : MEMORY_PREFS.entrySet()) {
                    String k = entry.getKey();
                    if (isExportableKey(k)) {
                        settings.put(k, entry.getValue());
                    }
                }
            }
            root.put("settings", settings);
        } catch (Throwable ignored) {
        }
        return root.toString();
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
            int count = 0;
            Iterator<String> keys = settings.keys();
            while (keys.hasNext() && count < MAX_BACKUP_KEYS) {
                String k = keys.next();
                if (!isExportableKey(k)) {
                    continue;
                }
                Object val = settings.get(k);
                if (val instanceof Boolean) {
                    putBoolean(k, (Boolean) val);
                    count++;
                } else if (val instanceof Number) {
                    putInt(k, ((Number) val).intValue());
                    count++;
                } else if (val instanceof String) {
                    putString(k, (String) val);
                    count++;
                }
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
