/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifySettings.java
// Java 8 / Android API 26+ / Central state & isApplied registry for Spotify X0R (JVM-testable)

package app.zaxor.extension.spotify;

import app.zaxor.aurora.AuroraFlagLabStore;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@SuppressWarnings("unused")
public final class SpotifySettings {

    public static final String PREFS_NAME = "zaxor_spotify_patches";

    public static final String KEY_PAUSED = "sp_master_paused";
    public static final String KEY_LANGUAGE = "sp_language";

    // Sub-options
    public static final String KEY_PIN_LIMIT = "sp_pin_limit_value";
    public static final String KEY_KEEP_SHARE_CONTEXT = "sp_keep_share_context";
    public static final String KEY_NIGHT_DIM_PCT = "sp_night_dim_pct";
    public static final String KEY_NIGHT_WARMTH_PCT = "sp_night_warmth_pct";
    public static final String KEY_EAR_HEALTH_MAX_PCT = "sp_ear_health_max_pct";
    public static final String KEY_EAR_HEALTH_REMINDER_MIN = "sp_ear_health_reminder_min";
    public static final String KEY_SLEEP_DURATION_MIN = "sp_sleep_duration_min";
    public static final String KEY_SLEEP_FADE_SEC = "sp_sleep_fade_sec";
    public static final String KEY_SLEEP_SHAKE_EXTEND = "sp_sleep_shake_extend";
    public static final String KEY_EQ_PRESET = "sp_eq_preset";
    public static final String KEY_EQ_LOUDNESS_MB = "sp_eq_loudness_mb";
    public static final String KEY_VOL_SKIP_HOLD_MS = "sp_vol_skip_hold_ms";
    public static final String KEY_DRIVING_LANDSCAPE_LOCK = "sp_driving_landscape_lock";
    public static final String KEY_CURFEW_HOUR = "sp_curfew_hour";
    public static final String KEY_STATS_TOTAL_SEC = "sp_stats_total_sec";
    public static final String KEY_STATS_TODAY_SEC = "sp_stats_today_sec";
    public static final String KEY_STATS_TODAY_DAY = "sp_stats_today_day";
    public static final String KEY_APP_LOCK_TIMEOUT_SEC = "sp_app_lock_timeout_sec";
    public static final String KEY_APP_LOCK_PIN_HASH = "sp_app_lock_pin_hash";
    public static final String KEY_APP_LOCK_PIN_SALT = "sp_app_lock_pin_salt";
    public static final String KEY_PROXY_TYPE = "sp_proxy_type";
    public static final String KEY_PROXY_HOST = "sp_proxy_host";
    public static final String KEY_PROXY_PORT = "sp_proxy_port";
    public static final String KEY_DEVICE_VOLUMES_JSON = "sp_device_volumes_json";
    public static final String KEY_TRACK_NOTES_JSON = "sp_track_notes_json";
    public static final String KEY_QUICK_PINS_JSON = "sp_quick_pins_json";
    public static final String KEY_PILL_X_FRAC = "sp_pill_x_frac";
    public static final String KEY_PILL_Y_FRAC = "sp_pill_y_frac";
    public static final String KEY_ACCENT_PRESET = "sp_accent_preset";
    public static final String KEY_ACCENT_CUSTOM_HEX = "sp_accent_custom_hex";
    public static final String KEY_VINYL_PRESET = "sp_vinyl_preset";
    public static final String KEY_LAN_SERVER_URL = "sp_lan_server_url";
    public static final String KEY_SINGLE_EAR_MONO = "sp_single_ear_mono";
    public static final String KEY_STEREO_BALANCE_PCT = "sp_stereo_balance_pct";
    public static final String KEY_SKIP_BLACKLIST_CSV = "sp_skip_blacklist_csv";
    public static final String KEY_BASS_BOOST_PCT = "sp_bass_boost_pct";
    public static final String KEY_SPONSORBLOCK_CATEGORIES = "sp_sponsorblock_categories_csv";
    public static final String KEY_SPONSORBLOCK_SKIP_TOAST = "sp_sponsorblock_skip_toast";

    // Hidden Features Lab (bytecode-verified RemoteConfig boolean groups; opt-in live toggles)
    public static final String KEY_LAB_KARAOKE = "sp_lab_karaoke_vocal_removal";
    public static final String KEY_LAB_TRANSCRIPT_PIP = "sp_lab_transcript_video_pip";
    public static final String KEY_LAB_PLAYBACK_UX = "sp_lab_speed_queue_eq";
    public static final String KEY_LAB_DJ_CAR = "sp_lab_dj_car_signifiers";
    public static final String KEY_LAB_AUTOMIX_CROSSFADE = "sp_lab_automix_crossfade";
    public static final String KEY_LAB_MUSIC_VIDEOS = "sp_lab_music_videos";
    public static final String KEY_LAB_LYRICS_PRO = "sp_lab_lyrics_pro";
    public static final String KEY_LAB_JAM_SOCIAL = "sp_lab_jam_social";
    public static final String KEY_LAB_DIRECT_CHAT_MINICHAT = "sp_lab_direct_chat_minichat";
    public static final String KEY_LAB_DJ_MIXING_AI_PLAYLIST = "sp_lab_dj_mixing_ai_playlist";
    public static final String KEY_LAB_SNAKE_POWER_GESTURES = "sp_lab_snake_power_gestures";
    public static final String KEY_LAB_SOCIAL_CURATOR_COMMENTS = "sp_lab_social_curator_comments";
    public static final String KEY_LAB_VISUAL_ICONS_COLORS = "sp_lab_visual_icons_colors";
    public static final String KEY_LAB_BEAT_REPEAT_PRO_QUEUE = "sp_lab_beat_repeat_pro_queue";
    public static final String KEY_LAB_IMPORT_BLENDS_FILTERS = "sp_lab_import_blends_filters";
    public static final String KEY_LAB_SMART_GLASSES_WEAR = "sp_lab_smart_glasses_wear";
    public static final String KEY_LAB_INTERNAL_DEBUG_SUITE = "sp_lab_internal_debug_suite";

    private static volatile SharedPreferences prefs;
    private static volatile Context appContext;
    private static final Set<String> APPLIED_FEATURES =
            Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static final Map<String, String> BUILD_DEFAULTS = new ConcurrentHashMap<>();
    private static final Map<String, Object> MEM_STORE = new ConcurrentHashMap<>();

    private SpotifySettings() {
    }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
        AuroraFlagLabStore.registerContext(appContext);
        if (prefs == null) {
            try {
                prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            } catch (Throwable ignored) {
            }
        }
    }

    public static Context getAppContext() {
        return appContext;
    }

    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.isEmpty()) {
            APPLIED_FEATURES.add(featureId);
            if ("podcast_sponsors".equals(featureId)) PodcastSponsors.sync();
        }
    }

    public static void applyPatchDefault(String keyValue) {
        if (keyValue == null) return;
        int eq = keyValue.indexOf('=');
        if (eq <= 0) return;
        String key = keyValue.substring(0, eq).trim();
        String val = keyValue.substring(eq + 1).trim();
        if (!key.isEmpty()) {
            BUILD_DEFAULTS.put(key, val);
        }
    }

    public static String getBuildDefault(String key) {
        return key == null ? null : BUILD_DEFAULTS.get(key);
    }

    public static boolean isApplied(SpotifyPatchFeature feature) {
        return feature != null && APPLIED_FEATURES.contains(feature.id);
    }

    public static boolean isApplied(String featureId) {
        return featureId != null && APPLIED_FEATURES.contains(featureId);
    }

    public static int getAppliedCount() {
        return APPLIED_FEATURES.size();
    }

    public static Set<String> getAppliedFeatureIds() {
        return Collections.unmodifiableSet(APPLIED_FEATURES);
    }

    public static int getActiveFeatureCount() {
        int count = 0;
        for (SpotifyPatchFeature f : SpotifyPatchFeature.values()) {
            if (isFeatureActive(f)) count++;
        }
        return count;
    }

    public static boolean isMasterPaused() {
        return getBoolean(KEY_PAUSED, false);
    }

    public static boolean isLabEnabled(String key) {
        if (key == null || isMasterPaused()) return false;
        return getBoolean(key, false);
    }

    public static void setLabEnabled(String key, boolean enabled) {
        if (key == null || key.isEmpty()) return;
        putBoolean(key, enabled);
    }

    public static void setMasterPaused(boolean paused) {
        putBoolean(KEY_PAUSED, paused);
        PodcastSponsors.sync();
        SpotifyHooks.onMasterPauseChanged(paused);
        if (paused) {
            try {
                SpotifyAudioGuard.applyEqFromSettings();
                SpotifyAudiophileApexSuite.releaseBassBoost();
                SpotifyProxyRouter.applyFromSettings();
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Strict Zero-Dead-Control & Master-Pause predicate.
     * Note: If the feature has never been marked applied AND the X0R Hub itself was NOT installed
     * (standalone Morphe selection without hub), callers in standalone patches can still honor
     * {@link #isStandaloneOrActive(SpotifyPatchFeature)}.
     */
    public static boolean isFeatureActive(SpotifyPatchFeature feature) {
        if (feature == null) return false;
        if (!isApplied(feature)) return false;
        if (feature.prefKey == null) return !isMasterPaused();
        if (isMasterPaused()) return false;
        return getBoolean(feature.prefKey, feature.defaultEnabled);
    }

    /**
     * Supports both full X0R Hub installs (where every selected patch calls {@code markApplied})
     * and standalone unit tests or minimal custom builds where only a single patch was selected.
     */
    public static boolean isStandaloneOrActive(SpotifyPatchFeature feature) {
        if (feature == null) return false;
        if (isMasterPaused()) return false;
        if (APPLIED_FEATURES.isEmpty()) {
            return feature.prefKey == null || getBoolean(feature.prefKey, feature.defaultEnabled);
        }
        return isFeatureActive(feature);
    }

    /**
     * Infrastructure-level predicate for APK survival hooks (e.g. signature trust restoration)
     * that must remain active even when the user enables Master Pause (Safe Mode) to isolate UI bugs.
     */
    public static boolean isStandaloneOrEnabledIgnoringPause(SpotifyPatchFeature feature) {
        if (feature == null) return false;
        if (!APPLIED_FEATURES.isEmpty() && !isApplied(feature)) return false;
        return feature.prefKey == null || getBoolean(feature.prefKey, feature.defaultEnabled);
    }

    public static boolean isFeatureToggledOn(SpotifyPatchFeature feature) {
        if (feature == null) return false;
        if (feature.prefKey == null) return true;
        return getBoolean(feature.prefKey, feature.defaultEnabled);
    }

    public static void setFeatureToggledOn(SpotifyPatchFeature feature, boolean enabled) {
        if (feature == null || feature.prefKey == null) return;
        putBoolean(feature.prefKey, enabled);
        if (feature == SpotifyPatchFeature.PODCAST_SPONSORS) PodcastSponsors.sync();
        if (feature == SpotifyPatchFeature.CUSTOM_ACCENT_THEME_STUDIO) {
            SpotifyProAudioSuite.refreshAccentCache();
        }
    }

    public static String getLanguage() {
        String def = BUILD_DEFAULTS.getOrDefault(KEY_LANGUAGE, "auto");
        return getString(KEY_LANGUAGE, def);
    }

    public static void setLanguage(String lang) {
        putString(KEY_LANGUAGE, lang == null || lang.isEmpty() ? "auto" : lang);
    }

    public static boolean isVietnameseUi() {
        String lang = getLanguage();
        if ("vi".equalsIgnoreCase(lang)) return true;
        if ("en".equalsIgnoreCase(lang)) return false;
        Locale loc = Locale.getDefault();
        return loc != null && "vi".equalsIgnoreCase(loc.getLanguage());
    }

    // ---- Typed accessors with JVM-test fallback ----

    public static boolean getBoolean(String key, boolean defaultValue) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            try {
                return sp.getBoolean(key, defaultValue);
            } catch (Throwable ignored) {
            }
        }
        Object v = MEM_STORE.get(key);
        return v instanceof Boolean ? (Boolean) v : defaultValue;
    }

    public static void putBoolean(String key, boolean value) {
        MEM_STORE.put(key, value);
        SharedPreferences sp = prefs;
        if (sp != null) {
            try {
                sp.edit().putBoolean(key, value).apply();
            } catch (Throwable ignored) {
            }
        }
    }

    public static int getInt(String key, int defaultValue) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            try {
                return sp.getInt(key, defaultValue);
            } catch (Throwable ignored) {
            }
        }
        Object v = MEM_STORE.get(key);
        return v instanceof Integer ? (Integer) v : defaultValue;
    }

    public static void putInt(String key, int value) {
        MEM_STORE.put(key, value);
        SharedPreferences sp = prefs;
        if (sp != null) {
            try {
                sp.edit().putInt(key, value).apply();
            } catch (Throwable ignored) {
            }
        }
    }

    public static long getLong(String key, long defaultValue) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            try {
                return sp.getLong(key, defaultValue);
            } catch (Throwable ignored) {
            }
        }
        Object v = MEM_STORE.get(key);
        return v instanceof Long ? (Long) v : defaultValue;
    }

    public static void putLong(String key, long value) {
        MEM_STORE.put(key, value);
        SharedPreferences sp = prefs;
        if (sp != null) {
            try {
                sp.edit().putLong(key, value).apply();
            } catch (Throwable ignored) {
            }
        }
    }

    public static float getFloat(String key, float defaultValue) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            try {
                return sp.getFloat(key, defaultValue);
            } catch (Throwable ignored) {
            }
        }
        Object v = MEM_STORE.get(key);
        return v instanceof Float ? (Float) v : defaultValue;
    }

    public static void putFloat(String key, float value) {
        MEM_STORE.put(key, value);
        SharedPreferences sp = prefs;
        if (sp != null) {
            try {
                sp.edit().putFloat(key, value).apply();
            } catch (Throwable ignored) {
            }
        }
    }

    public static String getString(String key, String defaultValue) {
        SharedPreferences sp = prefs;
        if (sp != null) {
            try {
                return sp.getString(key, defaultValue);
            } catch (Throwable ignored) {
            }
        }
        Object v = MEM_STORE.get(key);
        return v instanceof String ? (String) v : defaultValue;
    }

    public static void putString(String key, String value) {
        if (value == null) {
            MEM_STORE.remove(key);
        } else {
            MEM_STORE.put(key, value);
        }
        SharedPreferences sp = prefs;
        if (sp != null) {
            try {
                if (value == null) {
                    sp.edit().remove(key).apply();
                } else {
                    sp.edit().putString(key, value).apply();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    // ---- Domain getters ----

    public static int getPinLimitValue() {
        int v = getInt(KEY_PIN_LIMIT, SpotifyPinLimit.RAISED_LIMIT);
        return Math.max(4, Math.min(99, v));
    }

    public static boolean isKeepShareContextEnabled() {
        return getBoolean(KEY_KEEP_SHARE_CONTEXT, false);
    }

    public static int getNightDimPct() {
        return Math.max(0, Math.min(75, getInt(KEY_NIGHT_DIM_PCT, 28)));
    }

    public static int getNightWarmthPct() {
        return Math.max(0, Math.min(80, getInt(KEY_NIGHT_WARMTH_PCT, 35)));
    }

    public static int getEarHealthMaxPct() {
        return Math.max(30, Math.min(100, getInt(KEY_EAR_HEALTH_MAX_PCT, 75)));
    }

    public static int getEarHealthReminderMinutes() {
        return Math.max(0, Math.min(240, getInt(KEY_EAR_HEALTH_REMINDER_MIN, 60)));
    }

    public static int getSleepDurationMinutes() {
        return Math.max(5, Math.min(180, getInt(KEY_SLEEP_DURATION_MIN, 30)));
    }

    public static int getSleepFadeSeconds() {
        return Math.max(0, Math.min(60, getInt(KEY_SLEEP_FADE_SEC, 20)));
    }

    public static boolean isSleepShakeExtendEnabled() {
        return getBoolean(KEY_SLEEP_SHAKE_EXTEND, true);
    }

    public static String getEqPreset() {
        return getString(KEY_EQ_PRESET, "FLAT");
    }

    public static int getEqLoudnessMb() {
        return Math.max(0, Math.min(1000, getInt(KEY_EQ_LOUDNESS_MB, 0)));
    }

    public static int getVolSkipHoldMs() {
        return Math.max(250, Math.min(1200, getInt(KEY_VOL_SKIP_HOLD_MS, 480)));
    }

    public static boolean isDrivingLandscapeLockEnabled() {
        return getBoolean(KEY_DRIVING_LANDSCAPE_LOCK, true);
    }

    public static int getCurfewHour() {
        return Math.max(-1, Math.min(23, getInt(KEY_CURFEW_HOUR, 23)));
    }

    public static int getAppLockTimeoutSeconds() {
        return Math.max(0, Math.min(1800, getInt(KEY_APP_LOCK_TIMEOUT_SEC, 30)));
    }

    public static Set<String> getSponsorBlockCategories() {
        String raw = getString(KEY_SPONSORBLOCK_CATEGORIES, "sponsor");
        return PodcastSegments.sanitizeCategoriesCsv(raw);
    }

    public static void setSponsorBlockCategories(Set<String> categories) {
        Set<String> clean = PodcastSegments.normalizeCategorySet(categories);
        StringBuilder sb = new StringBuilder();
        for (String cat : clean) {
            if (sb.length() > 0) sb.append(',');
            sb.append(cat);
        }
        putString(KEY_SPONSORBLOCK_CATEGORIES, sb.toString());
        PodcastSponsors.sync();
    }

    public static boolean isSponsorBlockToastEnabled() {
        return getBoolean(KEY_SPONSORBLOCK_SKIP_TOAST, true);
    }

    public static void setSponsorBlockToastEnabled(boolean enabled) {
        putBoolean(KEY_SPONSORBLOCK_SKIP_TOAST, enabled);
    }

    public static void resetForTests() {
        prefs = null;
        appContext = null;
        APPLIED_FEATURES.clear();
        BUILD_DEFAULTS.clear();
        MEM_STORE.clear();
    }
}
