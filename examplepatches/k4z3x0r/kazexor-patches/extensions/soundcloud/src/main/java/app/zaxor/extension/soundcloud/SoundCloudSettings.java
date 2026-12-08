// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudSettings.java
// Java / Android API 26+ / SharedPreferences store, Master Pause, Audio/Glass/Cache/Tab/Comfort options & JSON backup

package app.zaxor.extension.soundcloud;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central state manager for Zaxor SoundCloud patches. Works safely before {@link #init(Context)}
 * completes and runs cleanly in pure-JVM unit tests.
 */
@SuppressWarnings("unused")
public final class SoundCloudSettings {

    public static final String PREFS_NAME = "zaxor_soundcloud_patches";

    // Core keys
    public static final String KEY_PAUSED = "sc_master_paused";
    public static final String KEY_LANGUAGE = "sc_language";

    // Audio Studio (10-band EQ + DSP + Accessibility)
    public static final String KEY_EQ_ENABLED = "sc_eq_enabled";
    public static final String KEY_EQ_PRESET = "sc_eq_preset";
    public static final String KEY_EQ_BANDS = "sc_eq_bands";
    public static final String KEY_PREAMP_DB = "sc_preamp_db";
    public static final String KEY_BASS_LEVEL = "sc_bass_level"; // 0..3
    public static final String KEY_REVERB_LEVEL = "sc_reverb_level"; // 0..3
    public static final String KEY_LOUDNESS_NORM = "sc_loudness_norm";
    public static final String KEY_STEREO_BALANCE = "sc_stereo_balance"; // -100..+100 (0 = center)
    public static final String KEY_MONO_DOWNMIX = "sc_mono_downmix";
    public static final String KEY_STEREO_WIDTH = "sc_stereo_width"; // 50..150 (100 = normal)
    public static final String KEY_SAFE_CEILING_DB = "sc_safe_ceiling_db"; // -12..0 (0 = full scale)

    // Playback Speed, Pitch & Crossfade
    public static final String KEY_SPEED_PERCENT = "sc_speed_percent"; // 50..200 (100 = 1.0x)
    public static final String KEY_PITCH_LINKED = "sc_pitch_linked"; // true = vinyl/slowed+reverb, false = podcast
    public static final String KEY_SKIP_RETIMED_TITLES = "sc_skip_retimed_titles";
    public static final String KEY_CROSSFADE_SEC = "sc_crossfade_sec"; // 0, 2, 4, 6, 8

    // Sleep Timer
    public static final String KEY_SLEEP_FADE_OUT = "sc_sleep_fade_out";

    // Stream Cache
    public static final String KEY_STREAM_CACHE_MB = "sc_stream_cache_mb"; // 0 = stock, 250..20480
    public static final String KEY_STREAM_CACHE_DAYS = "sc_stream_cache_days"; // 0 = keep, 7/30/90
    public static final String KEY_STREAM_CACHE_CLEAR = "sc_stream_cache_clear";

    // Liquid Glass Tuner (default 55% for crisp legibility per 2kshoka@0c20530c parity)
    public static final String KEY_GLASS_TRANSPARENCY = "sc_glass_transparency"; // 35..92 (default 55)
    public static final String KEY_GLASS_BLUR_DP = "sc_glass_blur_dp"; // 0..16 (default 4)
    public static final String KEY_GLASS_REFRACTION_DP = "sc_glass_refraction_dp"; // 0..48 (default 30)
    public static final String KEY_GLASS_DISPERSION = "sc_glass_dispersion"; // 0..200 (scaled /100f, default 120 = 1.2)

    // Bottom Navigation Bar
    public static final String KEY_HIDE_TAB_HOME = "sc_hide_tab_home";
    public static final String KEY_HIDE_TAB_FEED = "sc_hide_tab_feed";
    public static final String KEY_HIDE_TAB_SEARCH = "sc_hide_tab_search";
    public static final String KEY_START_TAB = "sc_start_tab"; // "", "home", "feed", "search", "library"

    // Waveform Accent Color
    public static final String KEY_WAVEFORM_COLOR = "sc_waveform_color"; // ARGB hex int, default 0xFFFF5500

    // Battery & Screen Comfort
    public static final String KEY_INBOX_POLL_SEC = "sc_inbox_poll_sec"; // 60..300 (default 180)
    public static final String KEY_NIGHT_DIMMER_PCT = "sc_night_dimmer_pct"; // 0 = off, 1..50

    // SoundCloud Go+ & /configuration local controls
    public static final String KEY_GO_PLAN_OVERRIDE = "sc_go_plan_override";
    public static final String KEY_GO_OFFLINE_SYNC = "sc_go_offline_sync";
    public static final String KEY_GO_NO_AUDIO_ADS = "sc_go_no_audio_ads";
    public static final String KEY_GO_HQ_AUDIO = "sc_go_hq_audio";
    public static final String KEY_GO_HIDE_UPSELLS = "sc_go_hide_upsells";
    public static final String KEY_GO_DISABLE_ADS = "sc_go_disable_ads";

    // Shake Controls
    public static final String KEY_SHAKE_ACTION = "sc_shake_action"; // "next" | "play_pause"
    public static final String KEY_SHAKE_SENSITIVITY = "sc_shake_sensitivity"; // 0=Low, 1=Med, 2=High

    // Wave B Additions: Lyrics Offset, Mix Resume, Per-Output EQ, Double-Tap Seek & App Lock
    public static final String KEY_LYRICS_OFFSET_MS = "sc_lyrics_offset_ms"; // -5000..+5000 (step 250)
    public static final String KEY_MIX_RESUME_MIN_MINUTES = "sc_mix_resume_min_min"; // 5, 15, 30
    public static final String KEY_MIX_RESUME_STORE = "sc_mix_resume_store"; // JSON map
    public static final String KEY_EQ_PROFILE_BT = "sc_eq_profile_bt";
    public static final String KEY_EQ_PROFILE_WIRED = "sc_eq_profile_wired";
    public static final String KEY_EQ_PROFILE_SPEAKER = "sc_eq_profile_speaker";
    public static final String KEY_DOUBLE_TAP_SEEK_SEC = "sc_double_tap_seek_sec"; // 5..60 (default 15)
    public static final String KEY_APP_LOCK_TIMEOUT_SEC = "sc_app_lock_timeout_sec"; // 0, 30, 60, 300

    // Wave C Additions: Ear Health Guard & Song/Artist Blocklist
    public static final String KEY_EAR_HEALTH_LIMIT_MIN = "sc_ear_health_limit_min"; // 15..120 (default 45)
    public static final String KEY_EAR_HEALTH_AUTO_LOWER = "sc_ear_health_auto_lower";
    public static final String KEY_BLOCKLIST_TRACKS = "sc_blocklist_tracks"; // JSON array of track URNs
    public static final String KEY_BLOCKLIST_ARTISTS = "sc_blocklist_artists"; // JSON array of normalized artist names

    // Wave G Additions: Bookmarks, Trash Bin, Silence Tuning, Display Studio, Draggable Dock & Extended Stats
    public static final String KEY_TRACK_BOOKMARKS_STORE = "sc_track_bookmarks_store";
    public static final String KEY_TRASH_BIN_STORE = "sc_trash_bin_store";
    public static final String KEY_SILENCE_DBFS = "sc_silence_dbfs"; // -55..-25 (default -45)
    public static final String KEY_SILENCE_MIN_MS = "sc_silence_min_ms"; // 250..1500 (default 450)
    public static final String KEY_STATS_SILENCE_SAVED_MS = "sc_stats_silence_saved_ms";
    public static final String KEY_STATS_TOP_ARTISTS_JSON = "sc_stats_top_artists";
    public static final String KEY_STATS_HOURLY_JSON = "sc_stats_hourly";
    public static final String KEY_KEEP_SCREEN_AWAKE_ONLY = "sc_keep_screen_awake";
    public static final String KEY_DISPLAY_REFRESH_HZ = "sc_display_refresh_hz"; // "auto", "60", "90", "120"
    public static final String KEY_DISPLAY_ORIENTATION = "sc_display_orientation"; // "auto", "portrait", "landscape"
    public static final String KEY_WARM_TINT_MODE = "sc_warm_tint_mode"; // "off", "warm", "amber"
    public static final String KEY_NIGHT_DUSK_SCHEDULE = "sc_night_dusk_schedule";
    public static final String KEY_DOCK_POS_X = "sc_dock_pos_x";
    public static final String KEY_DOCK_POS_Y = "sc_dock_pos_y";

    // Wave J Additions: Focus Pomodoro Listening Timer
    public static final String KEY_POMODORO_WORK_MIN = "sc_pomodoro_work_min"; // 1..180 (default 25)
    public static final String KEY_POMODORO_BREAK_MIN = "sc_pomodoro_break_min"; // 1..60 (default 5)
    public static final String KEY_POMODORO_COMPLETED = "sc_pomodoro_completed"; // completed focus sessions counter

    private static final Set<String> APPLIED_FEATURES = Collections.synchronizedSet(new HashSet<>());
    private static final Map<String, String> PATCH_DEFAULTS = new ConcurrentHashMap<>();
    private static final Map<String, Object> MEMORY_PREFS = new ConcurrentHashMap<>();

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;

    private SoundCloudSettings() {
    }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        appContext = app;
        if (prefs == null) {
            prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }

    public static Context getAppContext() {
        Context ctx = appContext;
        if (ctx != null) return ctx;
        try {
            ctx = (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            if (ctx != null) init(ctx);
        } catch (Throwable ignored) {
        }
        return appContext;
    }

    private static SharedPreferences ensurePrefs() {
        SharedPreferences p = prefs;
        if (p != null) return p;
        getAppContext();
        return prefs;
    }

    /** Called from patched Application.onCreate() for each applied patch. */
    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.isEmpty()) {
            APPLIED_FEATURES.add(featureId);
        }
    }

    /** Called from patched Application.onCreate() as {@code "key=value"}. */
    public static void applyPatchDefault(String keyEqValue) {
        if (keyEqValue == null) return;
        int eq = keyEqValue.indexOf('=');
        if (eq > 0) {
            PATCH_DEFAULTS.put(keyEqValue.substring(0, eq), keyEqValue.substring(eq + 1));
        }
    }

    public static boolean isApplied(SoundCloudPatchFeature feature) {
        return feature != null && APPLIED_FEATURES.contains(feature.id);
    }

    public static boolean isApplied(String featureId) {
        return featureId != null && APPLIED_FEATURES.contains(featureId);
    }

    public static int getAppliedFeatureCount() {
        return APPLIED_FEATURES.size();
    }

    public static boolean isMasterPaused() {
        return getBoolean(KEY_PAUSED, false);
    }

    public static void setMasterPaused(boolean paused) {
        putBoolean(KEY_PAUSED, paused);
    }

    public static boolean isFeatureEnabled(SoundCloudPatchFeature feature) {
        if (feature == null) return false;
        if (feature.prefKey == null) return true;
        boolean fallback = feature.defaultEnabled;
        String patchDef = PATCH_DEFAULTS.get(feature.prefKey);
        if (patchDef != null) {
            fallback = Boolean.parseBoolean(patchDef);
        }
        return getBoolean(feature.prefKey, fallback);
    }

    public static void setFeatureEnabled(SoundCloudPatchFeature feature, boolean enabled) {
        if (feature != null && feature.prefKey != null) {
            putBoolean(feature.prefKey, enabled);
        }
    }

    /** Returns true when feature is active (respects Master Pause and applied state if registered). */
    public static boolean isActive(String featureId) {
        if (isMasterPaused()) return false;
        SoundCloudPatchFeature feature = SoundCloudPatchFeature.byId(featureId);
        if (feature == null) return false;
        if (!APPLIED_FEATURES.isEmpty() && !APPLIED_FEATURES.contains(featureId)) return false;
        return isFeatureEnabled(feature);
    }

    /** Security-critical check for App Lock that cannot be bypassed by Master Pause. */
    public static boolean isAppLockActiveIgnorePause() {
        SoundCloudPatchFeature feature = SoundCloudPatchFeature.byId("app_lock");
        if (feature == null) return false;
        if (!APPLIED_FEATURES.isEmpty() && !APPLIED_FEATURES.contains("app_lock")) return false;
        return isFeatureEnabled(feature);
    }

    /** Resets all user-modified sc_* preferences back to defaults (preserves applied patch list and App Lock). */
    public static void resetAllToDefaults() {
        String lockKey = SoundCloudPatchFeature.APP_LOCK.prefKey;
        SharedPreferences p = ensurePrefs();
        boolean hadLock = MEMORY_PREFS.containsKey(lockKey) || (p != null && p.contains(lockKey));
        boolean keepLock = getBoolean(lockKey, false);
        boolean hadTimeout = MEMORY_PREFS.containsKey(KEY_APP_LOCK_TIMEOUT_SEC) || (p != null && p.contains(KEY_APP_LOCK_TIMEOUT_SEC));
        int keepTimeout = getAppLockTimeoutSeconds();
        MEMORY_PREFS.clear();
        if (hadLock) MEMORY_PREFS.put(lockKey, keepLock);
        if (hadTimeout) MEMORY_PREFS.put(KEY_APP_LOCK_TIMEOUT_SEC, keepTimeout);
        if (p != null) {
            SharedPreferences.Editor ed = p.edit().clear();
            if (hadLock) ed.putBoolean(lockKey, keepLock);
            if (hadTimeout) ed.putInt(KEY_APP_LOCK_TIMEOUT_SEC, keepTimeout);
            ed.commit();
        }
        app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.invalidateCache();
    }

    // ---- Typed preference helpers ----

    public static boolean getBoolean(String key, boolean def) {
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            try {
                return p.getBoolean(key, def);
            } catch (ClassCastException ignored) {
                return def;
            }
        }
        Object v = MEMORY_PREFS.get(key);
        return v instanceof Boolean ? (Boolean) v : def;
    }

    public static void putBoolean(String key, boolean value) {
        MEMORY_PREFS.put(key, value);
        SharedPreferences p = ensurePrefs();
        if (p != null) p.edit().putBoolean(key, value).apply();
    }

    public static int getInt(String key, int def) {
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            try {
                return p.getInt(key, def);
            } catch (ClassCastException ignored) {
                return def;
            }
        }
        Object v = MEMORY_PREFS.get(key);
        return v instanceof Number ? ((Number) v).intValue() : def;
    }

    public static void putInt(String key, int value) {
        MEMORY_PREFS.put(key, value);
        SharedPreferences p = ensurePrefs();
        if (p != null) p.edit().putInt(key, value).apply();
    }

    public static long getLong(String key, long def) {
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            try {
                return p.getLong(key, def);
            } catch (ClassCastException ignored) {
                return def;
            }
        }
        Object v = MEMORY_PREFS.get(key);
        return v instanceof Number ? ((Number) v).longValue() : def;
    }

    public static void putLong(String key, long value) {
        MEMORY_PREFS.put(key, value);
        SharedPreferences p = ensurePrefs();
        if (p != null) p.edit().putLong(key, value).apply();
    }

    public static String getString(String key, String def) {
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            try {
                String val = p.getString(key, null);
                if (val != null) return val;
            } catch (ClassCastException ignored) {
                return def;
            }
        }
        Object v = MEMORY_PREFS.get(key);
        if (v instanceof String) return (String) v;
        String patchDef = PATCH_DEFAULTS.get(key);
        return patchDef != null ? patchDef : def;
    }

    public static void putString(String key, String value) {
        if (value == null) MEMORY_PREFS.remove(key);
        else MEMORY_PREFS.put(key, value);
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            if (value == null) p.edit().remove(key).apply();
            else p.edit().putString(key, value).apply();
        }
    }

    // ---- Domain getters ----

    public static String getLanguage() { return getString(KEY_LANGUAGE, "auto"); }
    public static void setLanguage(String lang) {
        String clean = app.zaxor.aurora.AuroraI18n.normalizeMode(lang);
        app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(clean);
        putString(KEY_LANGUAGE, clean);
    }

    public static boolean isEqEnabled() { return isActive("software_equalizer") && getBoolean(KEY_EQ_ENABLED, false); }
    public static void setEqEnabled(boolean enabled) { putBoolean(KEY_EQ_ENABLED, enabled); }

    public static String getEqPreset() { return getString(KEY_EQ_PRESET, "flat"); }
    public static void setEqPreset(String preset) { putString(KEY_EQ_PRESET, preset == null ? "flat" : preset); }

    public static float[] getEqBands() {
        float[] out = new float[10];
        String raw = getString(KEY_EQ_BANDS, "");
        if (raw == null || raw.isEmpty()) return out;
        String[] parts = raw.split(",");
        for (int i = 0; i < Math.min(out.length, parts.length); i++) {
            try {
                float db = Float.parseFloat(parts[i].trim());
                out[i] = Math.max(-12f, Math.min(12f, db));
            } catch (NumberFormatException ignored) {
            }
        }
        return out;
    }

    public static void setEqBands(float[] bands) {
        if (bands == null || bands.length != 10) return;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            if (i > 0) sb.append(',');
            float clamped = Math.max(-12f, Math.min(12f, bands[i]));
            sb.append(String.format(Locale.ROOT, "%.1f", clamped));
        }
        putString(KEY_EQ_BANDS, sb.toString());
    }

    public static float getPreampDb() { return Math.max(-18f, Math.min(18f, getInt(KEY_PREAMP_DB, 0) / 2f)); }
    public static void setPreampHalfDb(int halfDb) { putInt(KEY_PREAMP_DB, Math.max(-36, Math.min(36, halfDb))); }

    public static int getBassLevel() { return Math.max(0, Math.min(3, getInt(KEY_BASS_LEVEL, 0))); }
    public static void setBassLevel(int level) { putInt(KEY_BASS_LEVEL, Math.max(0, Math.min(3, level))); }

    public static int getReverbLevel() { return Math.max(0, Math.min(3, getInt(KEY_REVERB_LEVEL, 0))); }
    public static void setReverbLevel(int level) { putInt(KEY_REVERB_LEVEL, Math.max(0, Math.min(3, level))); }

    public static boolean isLoudnessNormEnabled() { return isActive("software_equalizer") && getBoolean(KEY_LOUDNESS_NORM, false); }
    public static void setLoudnessNormEnabled(boolean enabled) { putBoolean(KEY_LOUDNESS_NORM, enabled); }

    public static int getStereoBalancePercent() { return Math.max(-100, Math.min(100, getInt(KEY_STEREO_BALANCE, 0))); }
    public static void setStereoBalancePercent(int pct) { putInt(KEY_STEREO_BALANCE, Math.max(-100, Math.min(100, pct))); }

    public static boolean isMonoDownmixEnabled() { return getBoolean(KEY_MONO_DOWNMIX, false); }
    public static void setMonoDownmixEnabled(boolean mono) { putBoolean(KEY_MONO_DOWNMIX, mono); }

    public static int getStereoWidthPercent() { return Math.max(50, Math.min(150, getInt(KEY_STEREO_WIDTH, 100))); }
    public static void setStereoWidthPercent(int pct) { putInt(KEY_STEREO_WIDTH, Math.max(50, Math.min(150, pct))); }

    public static float getSafeCeilingDb() { return Math.max(-12f, Math.min(0f, getInt(KEY_SAFE_CEILING_DB, 0))); }
    public static void setSafeCeilingDb(int db) { putInt(KEY_SAFE_CEILING_DB, Math.max(-12, Math.min(0, db))); }

    public static int getSpeedPercent() { return Math.max(50, Math.min(200, getInt(KEY_SPEED_PERCENT, 100))); }
    public static void setSpeedPercent(int percent) { putInt(KEY_SPEED_PERCENT, Math.max(50, Math.min(200, percent))); }

    public static boolean isPitchLinked() { return getBoolean(KEY_PITCH_LINKED, true); }
    public static void setPitchLinked(boolean linked) { putBoolean(KEY_PITCH_LINKED, linked); }

    public static boolean isSkipRetimedTitles() { return getBoolean(KEY_SKIP_RETIMED_TITLES, true); }
    public static void setSkipRetimedTitles(boolean skip) { putBoolean(KEY_SKIP_RETIMED_TITLES, skip); }

    public static int getCrossfadeSeconds() { return Math.max(0, Math.min(8, getInt(KEY_CROSSFADE_SEC, 4))); }
    public static void setCrossfadeSeconds(int sec) { putInt(KEY_CROSSFADE_SEC, Math.max(0, Math.min(8, sec))); }

    public static boolean isSleepFadeOutEnabled() { return getBoolean(KEY_SLEEP_FADE_OUT, true); }
    public static void setSleepFadeOutEnabled(boolean enabled) { putBoolean(KEY_SLEEP_FADE_OUT, enabled); }

    public static long getStreamCacheBytes() {
        int mb = Math.max(0, Math.min(20480, getInt(KEY_STREAM_CACHE_MB, 2048)));
        return mb * 1024L * 1024L;
    }

    public static int getStreamCacheMb() { return Math.max(0, Math.min(20480, getInt(KEY_STREAM_CACHE_MB, 2048))); }
    public static void setStreamCacheMb(int mb) { putInt(KEY_STREAM_CACHE_MB, Math.max(0, Math.min(20480, mb))); }

    public static int getStreamCacheDays() { return Math.max(0, Math.min(365, getInt(KEY_STREAM_CACHE_DAYS, 30))); }
    public static void setStreamCacheDays(int days) { putInt(KEY_STREAM_CACHE_DAYS, Math.max(0, Math.min(365, days))); }

    public static int getGlassTransparency() { return Math.max(35, Math.min(92, getInt(KEY_GLASS_TRANSPARENCY, 55))); }
    public static void setGlassTransparency(int pct) { putInt(KEY_GLASS_TRANSPARENCY, Math.max(35, Math.min(92, pct))); }

    public static int getPomodoroWorkMinutes() { return Math.max(1, Math.min(180, getInt(KEY_POMODORO_WORK_MIN, 25))); }
    public static void setPomodoroWorkMinutes(int min) { putInt(KEY_POMODORO_WORK_MIN, Math.max(1, Math.min(180, min))); }
    public static int getPomodoroBreakMinutes() { return Math.max(1, Math.min(60, getInt(KEY_POMODORO_BREAK_MIN, 5))); }
    public static void setPomodoroBreakMinutes(int min) { putInt(KEY_POMODORO_BREAK_MIN, Math.max(1, Math.min(60, min))); }
    public static int getPomodoroCompletedCount() { return Math.max(0, getInt(KEY_POMODORO_COMPLETED, 0)); }
    public static void incrementPomodoroCompleted() { putInt(KEY_POMODORO_COMPLETED, getPomodoroCompletedCount() + 1); }

    public static int getGlassBlurDp() { return Math.max(0, Math.min(16, getInt(KEY_GLASS_BLUR_DP, 4))); }
    public static void setGlassBlurDp(int dp) { putInt(KEY_GLASS_BLUR_DP, Math.max(0, Math.min(16, dp))); }

    public static int getGlassRefractionDp() { return Math.max(0, Math.min(48, getInt(KEY_GLASS_REFRACTION_DP, 30))); }
    public static void setGlassRefractionDp(int dp) { putInt(KEY_GLASS_REFRACTION_DP, Math.max(0, Math.min(48, dp))); }

    public static float getGlassDispersion() { return Math.max(0, Math.min(200, getInt(KEY_GLASS_DISPERSION, 120))) / 100f; }
    public static void setGlassDispersionPct(int pct) { putInt(KEY_GLASS_DISPERSION, Math.max(0, Math.min(200, pct))); }

    public static int getWaveformAccentColor() { return getInt(KEY_WAVEFORM_COLOR, 0xFFFF5500); }
    public static void setWaveformAccentColor(int argb) { putInt(KEY_WAVEFORM_COLOR, argb); }

    public static String getStartTab() { return getString(KEY_START_TAB, ""); }
    public static void setStartTab(String tab) { putString(KEY_START_TAB, tab == null ? "" : tab); }

    public static int getInboxPollSeconds() { return Math.max(30, Math.min(600, getInt(KEY_INBOX_POLL_SEC, 180))); }
    public static void setInboxPollSeconds(int sec) { putInt(KEY_INBOX_POLL_SEC, Math.max(30, Math.min(600, sec))); }

    public static int getNightDimmerPercent() { return Math.max(0, Math.min(50, getInt(KEY_NIGHT_DIMMER_PCT, 0))); }
    public static void setNightDimmerPercent(int pct) { putInt(KEY_NIGHT_DIMMER_PCT, Math.max(0, Math.min(50, pct))); }

    public static boolean isGoPlanOverrideEnabled() { return getBoolean(KEY_GO_PLAN_OVERRIDE, true); }
    public static void setGoPlanOverrideEnabled(boolean enabled) { putBoolean(KEY_GO_PLAN_OVERRIDE, enabled); }

    public static boolean isGoOfflineSyncEnabled() { return getBoolean(KEY_GO_OFFLINE_SYNC, true); }
    public static void setGoOfflineSyncEnabled(boolean enabled) { putBoolean(KEY_GO_OFFLINE_SYNC, enabled); }

    public static boolean isGoNoAudioAdsEnabled() { return getBoolean(KEY_GO_NO_AUDIO_ADS, true); }
    public static void setGoNoAudioAdsEnabled(boolean enabled) { putBoolean(KEY_GO_NO_AUDIO_ADS, enabled); }

    public static boolean isGoHqAudioEnabled() { return getBoolean(KEY_GO_HQ_AUDIO, true); }
    public static void setGoHqAudioEnabled(boolean enabled) { putBoolean(KEY_GO_HQ_AUDIO, enabled); }

    public static boolean isGoHideUpsellsEnabled() { return getBoolean(KEY_GO_HIDE_UPSELLS, true); }
    public static void setGoHideUpsellsEnabled(boolean enabled) { putBoolean(KEY_GO_HIDE_UPSELLS, enabled); }

    public static boolean isGoDisableAdsEnabled() { return getBoolean(KEY_GO_DISABLE_ADS, true); }
    public static void setGoDisableAdsEnabled(boolean enabled) { putBoolean(KEY_GO_DISABLE_ADS, enabled); }

    public static String getShakeAction() { return getString(KEY_SHAKE_ACTION, "next"); }
    public static void setShakeAction(String action) { putString(KEY_SHAKE_ACTION, "play_pause".equals(action) ? "play_pause" : "next"); }

    public static int getShakeSensitivity() { return Math.max(0, Math.min(2, getInt(KEY_SHAKE_SENSITIVITY, 1))); }
    public static void setShakeSensitivity(int level) { putInt(KEY_SHAKE_SENSITIVITY, Math.max(0, Math.min(2, level))); }

    public static int getLyricsOffsetMs() { return Math.max(-5000, Math.min(5000, getInt(KEY_LYRICS_OFFSET_MS, 0))); }
    public static void setLyricsOffsetMs(int ms) { putInt(KEY_LYRICS_OFFSET_MS, Math.max(-5000, Math.min(5000, ms))); }

    public static int getMixResumeMinMinutes() { return Math.max(3, Math.min(60, getInt(KEY_MIX_RESUME_MIN_MINUTES, 15))); }
    public static void setMixResumeMinMinutes(int mins) { putInt(KEY_MIX_RESUME_MIN_MINUTES, Math.max(3, Math.min(60, mins))); }

    public static String getOutputRoutePreset(String route) {
        if ("bluetooth".equals(route)) return getString(KEY_EQ_PROFILE_BT, "none");
        if ("wired".equals(route)) return getString(KEY_EQ_PROFILE_WIRED, "none");
        return getString(KEY_EQ_PROFILE_SPEAKER, "none");
    }

    public static void setOutputRoutePreset(String route, String presetId) {
        String safe = (presetId == null || presetId.isEmpty()) ? "none" : presetId;
        if ("bluetooth".equals(route)) putString(KEY_EQ_PROFILE_BT, safe);
        else if ("wired".equals(route)) putString(KEY_EQ_PROFILE_WIRED, safe);
        else putString(KEY_EQ_PROFILE_SPEAKER, safe);
    }

    public static int getDoubleTapSeekSeconds() { return Math.max(5, Math.min(60, getInt(KEY_DOUBLE_TAP_SEEK_SEC, 15))); }
    public static void setDoubleTapSeekSeconds(int sec) { putInt(KEY_DOUBLE_TAP_SEEK_SEC, Math.max(5, Math.min(60, sec))); }

    public static int getAppLockTimeoutSeconds() { return Math.max(0, Math.min(3600, getInt(KEY_APP_LOCK_TIMEOUT_SEC, 30))); }
    public static void setAppLockTimeoutSeconds(int sec) { putInt(KEY_APP_LOCK_TIMEOUT_SEC, Math.max(0, Math.min(3600, sec))); }

    public static int getEarHealthLimitMinutes() { return Math.max(15, Math.min(120, getInt(KEY_EAR_HEALTH_LIMIT_MIN, 45))); }
    public static void setEarHealthLimitMinutes(int mins) { putInt(KEY_EAR_HEALTH_LIMIT_MIN, Math.max(15, Math.min(120, mins))); }

    public static boolean isEarHealthAutoLowerEnabled() { return getBoolean(KEY_EAR_HEALTH_AUTO_LOWER, false); }
    public static void setEarHealthAutoLowerEnabled(boolean enabled) { putBoolean(KEY_EAR_HEALTH_AUTO_LOWER, enabled); }

    public static int getSilenceThresholdDbfs() { return Math.max(-55, Math.min(-25, getInt(KEY_SILENCE_DBFS, -45))); }
    public static void setSilenceThresholdDbfs(int dbfs) { putInt(KEY_SILENCE_DBFS, Math.max(-55, Math.min(-25, dbfs))); }

    public static int getSilenceMinMs() { return Math.max(250, Math.min(1500, getInt(KEY_SILENCE_MIN_MS, 450))); }
    public static void setSilenceMinMs(int ms) { putInt(KEY_SILENCE_MIN_MS, Math.max(250, Math.min(1500, ms))); }

    public static boolean isKeepScreenAwakeOnly() { return getBoolean(KEY_KEEP_SCREEN_AWAKE_ONLY, true); }
    public static void setKeepScreenAwakeOnly(boolean on) { putBoolean(KEY_KEEP_SCREEN_AWAKE_ONLY, on); }

    public static String getDisplayRefreshHz() {
        String v = getString(KEY_DISPLAY_REFRESH_HZ, "auto");
        return ("60".equals(v) || "90".equals(v) || "120".equals(v)) ? v : "auto";
    }
    public static void setDisplayRefreshHz(String hz) {
        String safe = ("60".equals(hz) || "90".equals(hz) || "120".equals(hz)) ? hz : "auto";
        putString(KEY_DISPLAY_REFRESH_HZ, safe);
    }

    public static String getDisplayOrientation() {
        String v = getString(KEY_DISPLAY_ORIENTATION, "auto");
        return ("portrait".equals(v) || "landscape".equals(v)) ? v : "auto";
    }
    public static void setDisplayOrientation(String mode) {
        String safe = ("portrait".equals(mode) || "landscape".equals(mode)) ? mode : "auto";
        putString(KEY_DISPLAY_ORIENTATION, safe);
    }

    public static String getWarmTintMode() {
        String v = getString(KEY_WARM_TINT_MODE, "off");
        return ("warm".equals(v) || "amber".equals(v)) ? v : "off";
    }
    public static void setWarmTintMode(String mode) {
        String safe = ("warm".equals(mode) || "amber".equals(mode)) ? mode : "off";
        putString(KEY_WARM_TINT_MODE, safe);
    }

    public static boolean isNightDuskScheduleEnabled() { return getBoolean(KEY_NIGHT_DUSK_SCHEDULE, false); }
    public static void setNightDuskScheduleEnabled(boolean on) { putBoolean(KEY_NIGHT_DUSK_SCHEDULE, on); }

    public static int getDockOffsetX() { return getInt(KEY_DOCK_POS_X, 0); }
    public static int getDockOffsetY() { return getInt(KEY_DOCK_POS_Y, 0); }
    public static void setDockOffset(int x, int y) {
        putInt(KEY_DOCK_POS_X, x);
        putInt(KEY_DOCK_POS_Y, y);
    }

    // ---- JSON Backup / Restore (explicit positive allowlist + strict per-key type validation) ----

    private static final int MAX_BACKUP_JSON_CHARS = 65_536;
    private static final int MAX_BACKUP_KEYS = 256;
    private static final int MAX_BACKUP_STRING_CHARS = 2048;

    private static final Set<String> BOOLEAN_BACKUP_KEYS = buildBooleanBackupKeys();
    private static final Set<String> INT_BACKUP_KEYS = buildIntBackupKeys();
    private static final Set<String> STRING_BACKUP_KEYS = buildStringBackupKeys();

    private static Set<String> buildBooleanBackupKeys() {
        Set<String> s = new HashSet<>();
        for (SoundCloudPatchFeature f : SoundCloudPatchFeature.values()) {
            if (f != SoundCloudPatchFeature.APP_LOCK && f.prefKey != null && !f.prefKey.isEmpty()) {
                s.add(f.prefKey);
            }
        }
        Collections.addAll(s,
                KEY_EQ_ENABLED, KEY_LOUDNESS_NORM, KEY_MONO_DOWNMIX,
                KEY_PITCH_LINKED, KEY_SKIP_RETIMED_TITLES, KEY_SLEEP_FADE_OUT,
                KEY_HIDE_TAB_HOME, KEY_HIDE_TAB_FEED, KEY_HIDE_TAB_SEARCH,
                KEY_GO_PLAN_OVERRIDE, KEY_GO_OFFLINE_SYNC, KEY_GO_NO_AUDIO_ADS,
                KEY_GO_HQ_AUDIO, KEY_GO_HIDE_UPSELLS, KEY_GO_DISABLE_ADS,
                KEY_EAR_HEALTH_AUTO_LOWER, KEY_KEEP_SCREEN_AWAKE_ONLY, KEY_NIGHT_DUSK_SCHEDULE
        );
        return Collections.unmodifiableSet(s);
    }

    private static Set<String> buildIntBackupKeys() {
        Set<String> s = new HashSet<>();
        Collections.addAll(s,
                KEY_PREAMP_DB, KEY_BASS_LEVEL, KEY_REVERB_LEVEL,
                KEY_STEREO_BALANCE, KEY_STEREO_WIDTH, KEY_SAFE_CEILING_DB,
                KEY_SPEED_PERCENT, KEY_CROSSFADE_SEC,
                KEY_STREAM_CACHE_MB, KEY_STREAM_CACHE_DAYS,
                KEY_GLASS_TRANSPARENCY, KEY_GLASS_BLUR_DP, KEY_GLASS_REFRACTION_DP, KEY_GLASS_DISPERSION,
                KEY_WAVEFORM_COLOR, KEY_INBOX_POLL_SEC, KEY_NIGHT_DIMMER_PCT,
                KEY_SHAKE_SENSITIVITY, KEY_LYRICS_OFFSET_MS, KEY_MIX_RESUME_MIN_MINUTES,
                KEY_DOUBLE_TAP_SEEK_SEC, KEY_EAR_HEALTH_LIMIT_MIN,
                KEY_SILENCE_DBFS, KEY_SILENCE_MIN_MS,
                KEY_POMODORO_WORK_MIN, KEY_POMODORO_BREAK_MIN
        );
        return Collections.unmodifiableSet(s);
    }

    private static Set<String> buildStringBackupKeys() {
        Set<String> s = new HashSet<>();
        Collections.addAll(s,
                KEY_LANGUAGE, KEY_EQ_PRESET, KEY_EQ_BANDS, KEY_START_TAB,
                KEY_SHAKE_ACTION, KEY_EQ_PROFILE_BT, KEY_EQ_PROFILE_WIRED, KEY_EQ_PROFILE_SPEAKER,
                KEY_BLOCKLIST_TRACKS, KEY_BLOCKLIST_ARTISTS,
                KEY_DISPLAY_REFRESH_HZ, KEY_DISPLAY_ORIENTATION, KEY_WARM_TINT_MODE
        );
        return Collections.unmodifiableSet(s);
    }

    static boolean isPortableBackupKey(String k) {
        return k != null && (BOOLEAN_BACKUP_KEYS.contains(k)
                || INT_BACKUP_KEYS.contains(k)
                || STRING_BACKUP_KEYS.contains(k));
    }

    private static Integer parseStrictBackupInt(Object v) {
        if (v instanceof Integer) return (Integer) v;
        if (v instanceof Long) {
            long lv = (Long) v;
            if (lv > Integer.MAX_VALUE) return Integer.MAX_VALUE;
            if (lv < Integer.MIN_VALUE) return Integer.MIN_VALUE;
            return (int) lv;
        }
        return null;
    }

    private static int clampImportedInt(String key, int val) {
        if (KEY_PREAMP_DB.equals(key)) return Math.max(-36, Math.min(36, val));
        if (KEY_BASS_LEVEL.equals(key) || KEY_REVERB_LEVEL.equals(key)) return Math.max(0, Math.min(3, val));
        if (KEY_STEREO_BALANCE.equals(key)) return Math.max(-100, Math.min(100, val));
        if (KEY_STEREO_WIDTH.equals(key)) return Math.max(50, Math.min(150, val));
        if (KEY_SAFE_CEILING_DB.equals(key)) return Math.max(-12, Math.min(0, val));
        if (KEY_SPEED_PERCENT.equals(key)) return Math.max(50, Math.min(200, val));
        if (KEY_CROSSFADE_SEC.equals(key)) return Math.max(0, Math.min(8, val));
        if (KEY_STREAM_CACHE_MB.equals(key)) return Math.max(0, Math.min(20480, val));
        if (KEY_STREAM_CACHE_DAYS.equals(key)) return Math.max(0, Math.min(365, val));
        if (KEY_GLASS_TRANSPARENCY.equals(key)) return Math.max(35, Math.min(92, val));
        if (KEY_GLASS_BLUR_DP.equals(key)) return Math.max(0, Math.min(16, val));
        if (KEY_GLASS_REFRACTION_DP.equals(key)) return Math.max(0, Math.min(48, val));
        if (KEY_GLASS_DISPERSION.equals(key)) return Math.max(0, Math.min(200, val));
        if (KEY_INBOX_POLL_SEC.equals(key)) return Math.max(30, Math.min(600, val));
        if (KEY_NIGHT_DIMMER_PCT.equals(key)) return Math.max(0, Math.min(50, val));
        if (KEY_SHAKE_SENSITIVITY.equals(key)) return Math.max(0, Math.min(2, val));
        if (KEY_LYRICS_OFFSET_MS.equals(key)) return Math.max(-5000, Math.min(5000, val));
        if (KEY_MIX_RESUME_MIN_MINUTES.equals(key)) return Math.max(3, Math.min(60, val));
        if (KEY_DOUBLE_TAP_SEEK_SEC.equals(key)) return Math.max(5, Math.min(60, val));
        if (KEY_EAR_HEALTH_LIMIT_MIN.equals(key)) return Math.max(15, Math.min(120, val));
        if (KEY_SILENCE_DBFS.equals(key)) return Math.max(-55, Math.min(-25, val));
        if (KEY_SILENCE_MIN_MS.equals(key)) return Math.max(250, Math.min(1500, val));
        if (KEY_POMODORO_WORK_MIN.equals(key)) return Math.max(1, Math.min(180, val));
        if (KEY_POMODORO_BREAK_MIN.equals(key)) return Math.max(1, Math.min(60, val));
        return val;
    }

    public static String exportBackupJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("format", "zaxor-soundcloud-settings");
            root.put("version", 2);
            JSONObject values = new JSONObject();
            SharedPreferences p = ensurePrefs();
            Map<String, ?> all = p != null ? p.getAll() : MEMORY_PREFS;
            for (Map.Entry<String, ?> e : all.entrySet()) {
                String k = e.getKey();
                if (isPortableBackupKey(k)) {
                    values.put(k, e.getValue());
                }
            }
            root.put("values", values);
            return root.toString(2);
        } catch (Throwable t) {
            SoundCloudLogger.error("Settings JSON export failed", t);
            return "{}";
        }
    }

    public static int importBackupJson(String json) {
        if (json == null || json.length() > MAX_BACKUP_JSON_CHARS || json.trim().isEmpty()) return -1;
        try {
            JSONObject root = new JSONObject(json);
            if (!"zaxor-soundcloud-settings".equals(root.optString("format"))) return -1;
            JSONObject values = root.optJSONObject("values");
            if (values == null) return -1;
            SharedPreferences p = ensurePrefs();
            SharedPreferences.Editor ed = p != null ? p.edit() : null;
            int count = 0;
            boolean blocklistTouched = false;
            Iterator<String> keys = values.keys();
            while (keys.hasNext() && count < MAX_BACKUP_KEYS) {
                String k = keys.next();
                Object v = values.get(k);
                if (BOOLEAN_BACKUP_KEYS.contains(k)) {
                    if (!(v instanceof Boolean)) continue;
                    MEMORY_PREFS.put(k, v);
                    if (ed != null) ed.putBoolean(k, (Boolean) v);
                    count++;
                } else if (INT_BACKUP_KEYS.contains(k)) {
                    Integer iv = parseStrictBackupInt(v);
                    if (iv == null) continue;
                    int clamped = clampImportedInt(k, iv);
                    MEMORY_PREFS.put(k, clamped);
                    if (ed != null) ed.putInt(k, clamped);
                    count++;
                } else if (STRING_BACKUP_KEYS.contains(k)) {
                    if (!(v instanceof String)) continue;
                    String raw = (String) v;
                    String safe;
                    if (KEY_BLOCKLIST_TRACKS.equals(k)) {
                        safe = app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.sanitizeImportedTracksJson(raw);
                        if (safe == null) continue;
                        blocklistTouched = true;
                    } else if (KEY_BLOCKLIST_ARTISTS.equals(k)) {
                        safe = app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.sanitizeImportedArtistsJson(raw);
                        if (safe == null) continue;
                        blocklistTouched = true;
                    } else if (KEY_DISPLAY_REFRESH_HZ.equals(k)) {
                        safe = ("60".equals(raw) || "90".equals(raw) || "120".equals(raw)) ? raw : "auto";
                    } else if (KEY_DISPLAY_ORIENTATION.equals(k)) {
                        safe = ("portrait".equals(raw) || "landscape".equals(raw)) ? raw : "auto";
                    } else if (KEY_WARM_TINT_MODE.equals(k)) {
                        safe = ("warm".equals(raw) || "amber".equals(raw)) ? raw : "off";
                    } else if (KEY_LANGUAGE.equals(k)) {
                        safe = app.zaxor.aurora.AuroraI18n.normalizeMode(raw);
                        app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(safe);
                    } else {
                        if (raw.length() > MAX_BACKUP_STRING_CHARS) continue;
                        safe = raw;
                    }
                    MEMORY_PREFS.put(k, safe);
                    if (ed != null) ed.putString(k, safe);
                    count++;
                }
            }
            if (ed != null) ed.commit();
            if (blocklistTouched) {
                app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.invalidateCache();
            }
            return count;
        } catch (Throwable t) {
            SoundCloudLogger.error("Settings JSON import failed", t);
            return -1;
        }
    }

    /** Test helper to isolate JVM unit tests. */
    public static void resetForTesting() {
        APPLIED_FEATURES.clear();
        PATCH_DEFAULTS.clear();
        MEMORY_PREFS.clear();
        appContext = null;
        prefs = null;
        app.zaxor.extension.soundcloud.audio.SoundCloudTrackBlocklist.invalidateCache();
    }
}
