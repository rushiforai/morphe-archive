// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifySettings.java
// Java / Android API 26+ / Thread-safe SharedPreferences store, Master Pause, CrashGuard & allowlisted JSON backup

package app.zaxor.extension.spotify;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central state manager for Spotify X0R. Thread-safe, zero-spin, works cleanly before
 * {@link #init(Context)} completes and inside pure-JVM JUnit tests.
 */
@SuppressWarnings("unused")
public final class SpotifySettings {

    public static final String PREFS_NAME = "zaxor_spotify_patches";

    // Core control keys
    public static final String KEY_PAUSED = "sp_master_paused";
    public static final String KEY_LANGUAGE = "sp_language"; // "auto" | "vi" | "en"
    public static final String KEY_SAFE_MODE = "sp_crashguard_safe_mode";
    public static final String KEY_BOOT_STRIKES = "sp_crashguard_strikes";

    // Shuffle+ configuration
    public static final String KEY_SHUFFLE_TAP = "sp_shuffle_tap"; // false = long-press only, true = tap too
    public static final String KEY_SHUFFLE_COOLDOWN_HOURS = "sp_shuffle_cooldown_hours"; // 0..168, default 24

    // Audio Studio DSP configuration
    public static final String KEY_EQ_PRESET = "sp_eq_preset"; // 0..11
    public static final String KEY_BASS_STRENGTH = "sp_bass_strength"; // 0..1000
    public static final String KEY_LOUDNESS_MB = "sp_loudness_mb"; // 0..1500 (0..+15 dB)
    public static final String KEY_SAFE_CEILING_PCT = "sp_safe_ceiling_pct"; // 50..100 (100 = full)

    // Sleep timer configuration
    public static final String KEY_SLEEP_FADE_OUT = "sp_sleep_fade_out";
    public static final String KEY_SLEEP_FAVORITES = "sp_sleep_favorites";
    public static final String KEY_SLEEP_LAST_MIN = "sp_sleep_last_min";

    // Screen comfort, Theme, Font & Orientation configuration
    public static final String KEY_KEEP_SCREEN_ON = "sp_keep_screen_on";
    public static final String KEY_NIGHT_DIMMER_PCT = "sp_night_dimmer_pct"; // 0 = off, 1..60
    public static final String KEY_WARM_TINT = "sp_warm_tint";
    public static final String KEY_PLAYER_PALETTE = "sp_player_palette"; // 0=AMOLED, 1=Catppuccin, 2=Nord, 3=Dracula, 4=Tokyo, 5=Ocean, 6=AURA Olive
    public static final String KEY_ACCENT_COLOR = "sp_accent_color"; // ARGB int, default 0xFF1ED760
    public static final String KEY_FONT_STYLE = "sp_font_style"; // 0..6 (6 = custom SAF)
    public static final String KEY_FONT_SCALE_PCT = "sp_font_scale_pct"; // 85..135
    public static final String KEY_ORIENTATION_MODE = "sp_orientation_mode"; // 0=Auto, 1=Portrait, 2=Landscape, 3=FullSensor
    public static final String KEY_RECENTS_SHIELD = "sp_recents_shield";
    public static final String KEY_APP_LOCK_PIN = "sp_app_lock_pin"; // redacted from backup!
    public static final String KEY_APP_LOCK_FAILS = "sp_app_lock_fails"; // redacted from backup!
    public static final String KEY_APP_LOCK_LOCKOUT_UNTIL = "sp_app_lock_lockout_until"; // redacted from backup!
    public static final String KEY_APP_LOCK_GRACE_SEC = "sp_app_lock_grace_sec"; // redacted from backup!
    private static final int MAX_IMPORT_JSON_CHARS = 512 * 1024;

    // Shake & Floating pill configuration
    public static final String KEY_SHAKE_ACTION = "sp_shake_action"; // "next" | "play_pause"
    public static final String KEY_SHAKE_SENSITIVITY = "sp_shake_sensitivity"; // 0=Low, 1=Med, 2=High
    public static final String KEY_PILL_X_PCT = "sp_pill_x_pct";
    public static final String KEY_PILL_Y_PCT = "sp_pill_y_pct";

    // Wave 4 Studio configuration: Long-Track Bookmarks, Ear Health Guard & Per-Device Audio Profiles
    public static final String KEY_LONG_TRACK_THRESHOLD_MIN = "sp_long_track_min"; // 5..60, default 10
    public static final String KEY_LONG_TRACK_AUTO_RESUME = "sp_long_track_auto_resume"; // default true
    public static final String KEY_EAR_HEALTH_LIMIT_MIN = "sp_ear_health_limit_min"; // 15..120, default 45
    public static final String KEY_EAR_HEALTH_AUTO_LOWER = "sp_ear_health_auto_lower"; // default false
    public static final String[] DEVICE_EQ_SLOTS = {"speaker", "wired", "bluetooth", "usb_dac", "car_hdmi"};

    // Real versionCode preserved when Disable Play Auto-Updates bumps manifest versionCode
    public static final String KEY_SPOOFED_REAL_VC = "sp_real_version_code";

    private static final Set<String> NON_EXPORTABLE_KEYS = new HashSet<>(Arrays.asList(
            SpotifyPatchFeature.BIOMETRIC_APP_LOCK.prefKey,
            KEY_PAUSED,
            KEY_APP_LOCK_PIN,
            KEY_APP_LOCK_FAILS,
            KEY_APP_LOCK_LOCKOUT_UNTIL,
            KEY_APP_LOCK_GRACE_SEC,
            KEY_SAFE_MODE,
            KEY_BOOT_STRIKES,
            KEY_SPOOFED_REAL_VC
    ));

    private static final Set<String> EXPORTABLE_EXTRA_KEYS = new HashSet<>(Arrays.asList(
            KEY_LANGUAGE,
            KEY_SHUFFLE_TAP,
            KEY_SHUFFLE_COOLDOWN_HOURS,
            KEY_EQ_PRESET,
            KEY_BASS_STRENGTH,
            KEY_LOUDNESS_MB,
            KEY_SAFE_CEILING_PCT,
            KEY_SLEEP_FADE_OUT,
            KEY_SLEEP_FAVORITES,
            KEY_SLEEP_LAST_MIN,
            KEY_KEEP_SCREEN_ON,
            KEY_NIGHT_DIMMER_PCT,
            KEY_WARM_TINT,
            KEY_PLAYER_PALETTE,
            KEY_ACCENT_COLOR,
            KEY_FONT_STYLE,
            KEY_FONT_SCALE_PCT,
            KEY_ORIENTATION_MODE,
            KEY_RECENTS_SHIELD,
            KEY_SHAKE_ACTION,
            KEY_SHAKE_SENSITIVITY,
            KEY_PILL_X_PCT,
            KEY_PILL_Y_PCT,
            KEY_LONG_TRACK_THRESHOLD_MIN,
            KEY_LONG_TRACK_AUTO_RESUME,
            KEY_EAR_HEALTH_LIMIT_MIN,
            KEY_EAR_HEALTH_AUTO_LOWER,
            "sp_dev_eq_speaker", "sp_dev_bass_speaker", "sp_dev_loud_speaker",
            "sp_dev_eq_wired", "sp_dev_bass_wired", "sp_dev_loud_wired",
            "sp_dev_eq_bluetooth", "sp_dev_bass_bluetooth", "sp_dev_loud_bluetooth",
            "sp_dev_eq_usb_dac", "sp_dev_bass_usb_dac", "sp_dev_loud_usb_dac",
            "sp_dev_eq_car_hdmi", "sp_dev_bass_car_hdmi", "sp_dev_loud_car_hdmi"
    ));

    private static final Set<String> APPLIED_FEATURES = Collections.synchronizedSet(new HashSet<>());
    private static final Map<String, String> PATCH_DEFAULTS = new ConcurrentHashMap<>();
    private static final Map<String, Object> MEMORY_PREFS = new ConcurrentHashMap<>();

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;

    private SpotifySettings() {
    }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        appContext = app;
        if (prefs == null) {
            try {
                prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            } catch (Throwable ignored) {
            }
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

    /** Called from patched Spotify Application.onCreate() for each applied patch. */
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

    public static boolean isApplied(SpotifyPatchFeature feature) {
        return feature != null && APPLIED_FEATURES.contains(feature.id);
    }

    public static boolean isApplied(String featureId) {
        return featureId != null && APPLIED_FEATURES.contains(featureId);
    }

    public static int getAppliedFeatureCount() {
        return APPLIED_FEATURES.size();
    }

    public static int getEnabledAppliedFeatureCount() {
        if (isSafeModeActive()) return 0;
        if (isMasterPaused()) {
            return isApplied("biometric_app_lock") && isSecurityFeatureActive("biometric_app_lock") ? 1 : 0;
        }
        int count = 0;
        for (SpotifyPatchFeature f : SpotifyPatchFeature.values()) {
            if (isApplied(f) && isFeatureEnabled(f)) {
                count++;
            }
        }
        return count;
    }

    public static boolean isMasterPaused() {
        return getBoolean(KEY_PAUSED, false);
    }

    public static void setMasterPaused(boolean paused) {
        putBoolean(KEY_PAUSED, paused);
    }

    public static boolean isSafeModeActive() {
        return getBoolean(KEY_SAFE_MODE, false);
    }

    public static void setSafeModeActive(boolean safeMode) {
        putBoolean(KEY_SAFE_MODE, safeMode);
    }

    public static boolean isFeatureEnabled(SpotifyPatchFeature feature) {
        if (feature == null) return false;
        if (feature.prefKey == null) return true;
        boolean fallback = feature.defaultEnabled;
        String patchDef = PATCH_DEFAULTS.get(feature.prefKey);
        if (patchDef != null) {
            fallback = Boolean.parseBoolean(patchDef);
        }
        return getBoolean(feature.prefKey, fallback);
    }

    public static void setFeatureEnabled(SpotifyPatchFeature feature, boolean enabled) {
        if (feature != null && feature.prefKey != null) {
            putBoolean(feature.prefKey, enabled);
        }
    }

    /** True iff patch is not paused/safe-mode AND user switch is ON (and applied if runtime checks require it). */
    public static boolean isActive(String featureId) {
        if (isMasterPaused() || isSafeModeActive()) return false;
        return isSecurityFeatureActive(featureId);
    }

    /** Security-critical features (e.g. Biometric/PIN App Lock) remain immune to Master Pause & Safe Mode across all KazeXor apps. */
    public static boolean isSecurityFeatureActive(String featureId) {
        if (isSafeModeActive() && !"biometric_app_lock".equals(featureId)) return false;
        SpotifyPatchFeature feature = SpotifyPatchFeature.byId(featureId);
        if (feature == null) return false;
        if (!APPLIED_FEATURES.isEmpty() && !APPLIED_FEATURES.contains(featureId)) {
            return false;
        }
        return isFeatureEnabled(feature);
    }

    // ---- Typed configuration getters & setters ----

    public static String getLanguage() {
        String def = PATCH_DEFAULTS.getOrDefault(KEY_LANGUAGE, "auto");
        return getString(KEY_LANGUAGE, def);
    }

    public static void setLanguage(String lang) {
        if (lang == null || lang.trim().isEmpty()) return;
        String trimmed = lang.trim();
        String clean = "auto".equalsIgnoreCase(trimmed)
                ? app.zaxor.aurora.AuroraI18n.LANG_AUTO
                : app.zaxor.aurora.AuroraGlobalStrings.canonicalize(trimmed);
        if (clean != null) {
            app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(clean);
            putString(KEY_LANGUAGE, clean);
        }
    }

    public static boolean isShuffleTapEnabled() {
        return getBoolean(KEY_SHUFFLE_TAP, Boolean.parseBoolean(PATCH_DEFAULTS.getOrDefault(KEY_SHUFFLE_TAP, "false")));
    }

    public static void setShuffleTapEnabled(boolean enabled) {
        putBoolean(KEY_SHUFFLE_TAP, enabled);
    }

    public static int getShuffleCooldownHours() {
        int def = parseIntSafe(PATCH_DEFAULTS.get(KEY_SHUFFLE_COOLDOWN_HOURS), 24);
        return clamp(getInt(KEY_SHUFFLE_COOLDOWN_HOURS, def), 0, 168);
    }

    public static void setShuffleCooldownHours(int hours) {
        putIntAsync(KEY_SHUFFLE_COOLDOWN_HOURS, clamp(hours, 0, 168));
    }

    public static int getEqPreset() {
        return clamp(getInt(KEY_EQ_PRESET, 0), 0, 11);
    }

    public static void setEqPreset(int preset) {
        putInt(KEY_EQ_PRESET, clamp(preset, 0, 11));
    }

    public static int getBassStrength() {
        return clamp(getInt(KEY_BASS_STRENGTH, 0), 0, 1000);
    }

    public static void setBassStrength(int strength) {
        putIntAsync(KEY_BASS_STRENGTH, clamp(strength, 0, 1000));
    }

    public static int getLoudnessMb() {
        return clamp(getInt(KEY_LOUDNESS_MB, 0), 0, 1500);
    }

    public static void setLoudnessMb(int mb) {
        putIntAsync(KEY_LOUDNESS_MB, clamp(mb, 0, 1500));
    }

    public static int getSafeCeilingPct() {
        return clamp(getInt(KEY_SAFE_CEILING_PCT, 100), 50, 100);
    }

    public static void setSafeCeilingPct(int pct) {
        putIntAsync(KEY_SAFE_CEILING_PCT, clamp(pct, 50, 100));
    }

    public static boolean isSleepFadeOutEnabled() {
        return getBoolean(KEY_SLEEP_FADE_OUT, true);
    }

    public static void setSleepFadeOutEnabled(boolean enabled) {
        putBoolean(KEY_SLEEP_FADE_OUT, enabled);
    }

    public static String getSleepFavorites() {
        return getString(KEY_SLEEP_FAVORITES, "15,30,45,60");
    }

    public static void setSleepFavorites(String csv) {
        putString(KEY_SLEEP_FAVORITES, csv == null || csv.isEmpty() ? "15,30,45,60" : csv);
    }

    public static int getSleepLastMinutes() {
        return clamp(getInt(KEY_SLEEP_LAST_MIN, 30), 1, 180);
    }

    public static void setSleepLastMinutes(int min) {
        putInt(KEY_SLEEP_LAST_MIN, clamp(min, 1, 180));
    }

    public static boolean isKeepScreenOnEnabled() {
        return getBoolean(KEY_KEEP_SCREEN_ON, false);
    }

    public static void setKeepScreenOnEnabled(boolean enabled) {
        putBoolean(KEY_KEEP_SCREEN_ON, enabled);
    }

    public static int getNightDimmerPercent() {
        return clamp(getInt(KEY_NIGHT_DIMMER_PCT, 0), 0, 60);
    }

    public static void setNightDimmerPercent(int pct) {
        putIntAsync(KEY_NIGHT_DIMMER_PCT, clamp(pct, 0, 60));
    }

    public static boolean isWarmTintEnabled() {
        return getBoolean(KEY_WARM_TINT, false);
    }

    public static void setWarmTintEnabled(boolean enabled) {
        putBoolean(KEY_WARM_TINT, enabled);
    }

    public static int getPlayerPaletteIndex() {
        return clamp(getInt(KEY_PLAYER_PALETTE, 0), 0, 6);
    }

    public static void setPlayerPaletteIndex(int idx) {
        putInt(KEY_PLAYER_PALETTE, clamp(idx, 0, 6));
    }

    public static int getAccentColor() {
        return getInt(KEY_ACCENT_COLOR, 0xFF1ED760);
    }

    public static void setAccentColor(int argb) {
        putInt(KEY_ACCENT_COLOR, argb | 0xFF000000);
    }

    public static int getFontStyleIndex() {
        return clamp(getInt(KEY_FONT_STYLE, 0), 0, 6);
    }

    public static void setFontStyleIndex(int idx) {
        putInt(KEY_FONT_STYLE, clamp(idx, 0, 6));
    }

    public static int getFontScalePercent() {
        return clamp(getInt(KEY_FONT_SCALE_PCT, 100), 85, 135);
    }

    public static void setFontScalePercent(int pct) {
        putIntAsync(KEY_FONT_SCALE_PCT, clamp(pct, 85, 135));
    }

    public static int getOrientationMode() {
        return clamp(getInt(KEY_ORIENTATION_MODE, 0), 0, 3);
    }

    public static void setOrientationMode(int mode) {
        putInt(KEY_ORIENTATION_MODE, clamp(mode, 0, 3));
    }

    public static boolean isRecentsShieldEnabled() {
        return getBoolean(KEY_RECENTS_SHIELD, false);
    }

    public static void setRecentsShieldEnabled(boolean enabled) {
        putBoolean(KEY_RECENTS_SHIELD, enabled);
    }

    public static String getShakeAction() {
        return getString(KEY_SHAKE_ACTION, "next");
    }

    public static void setShakeAction(String action) {
        if ("next".equals(action) || "play_pause".equals(action)) {
            putString(KEY_SHAKE_ACTION, action);
        }
    }

    public static int getShakeSensitivity() {
        return clamp(getInt(KEY_SHAKE_SENSITIVITY, 1), 0, 2);
    }

    public static void setShakeSensitivity(int level) {
        putInt(KEY_SHAKE_SENSITIVITY, clamp(level, 0, 2));
    }

    /** Saved floating pill horizontal position in percent (0..100), or -1 for default top-right margin. */
    public static int getPillXPct() {
        int raw = getInt(KEY_PILL_X_PCT, -1);
        return raw < 0 ? -1 : clamp(raw, 0, 100);
    }

    public static void setPillXPct(int pct) {
        putIntAsync(KEY_PILL_X_PCT, pct < 0 ? -1 : clamp(pct, 0, 100));
    }

    /** Saved floating pill vertical position in percent (0..100), or -1 for default top-right margin. */
    public static int getPillYPct() {
        int raw = getInt(KEY_PILL_Y_PCT, -1);
        return raw < 0 ? -1 : clamp(raw, 0, 100);
    }

    public static void setPillYPct(int pct) {
        putIntAsync(KEY_PILL_Y_PCT, pct < 0 ? -1 : clamp(pct, 0, 100));
    }

    public static int getRealVersionCode() {
        return parseIntSafe(PATCH_DEFAULTS.get(KEY_SPOOFED_REAL_VC), 0);
    }

    public static int getLongTrackThresholdMinutes() {
        return clamp(getInt(KEY_LONG_TRACK_THRESHOLD_MIN, 10), 5, 60);
    }

    public static void setLongTrackThresholdMinutes(int minutes) {
        putInt(KEY_LONG_TRACK_THRESHOLD_MIN, clamp(minutes, 5, 60));
    }

    public static boolean isLongTrackAutoResumeEnabled() {
        return getBoolean(KEY_LONG_TRACK_AUTO_RESUME, true);
    }

    public static void setLongTrackAutoResumeEnabled(boolean enabled) {
        putBoolean(KEY_LONG_TRACK_AUTO_RESUME, enabled);
    }

    public static int getEarHealthLimitMinutes() {
        return clamp(getInt(KEY_EAR_HEALTH_LIMIT_MIN, 45), 15, 120);
    }

    public static void setEarHealthLimitMinutes(int minutes) {
        putInt(KEY_EAR_HEALTH_LIMIT_MIN, clamp(minutes, 15, 120));
    }

    public static boolean isEarHealthAutoLowerEnabled() {
        return getBoolean(KEY_EAR_HEALTH_AUTO_LOWER, false);
    }

    public static void setEarHealthAutoLowerEnabled(boolean enabled) {
        putBoolean(KEY_EAR_HEALTH_AUTO_LOWER, enabled);
    }

    public static boolean isValidDeviceSlot(String slot) {
        if (slot == null) return false;
        for (String s : DEVICE_EQ_SLOTS) {
            if (s.equals(slot)) return true;
        }
        return false;
    }

    public static int getDeviceEqPreset(String slot) {
        if (!isValidDeviceSlot(slot)) return getEqPreset();
        return clamp(getInt("sp_dev_eq_" + slot, getEqPreset()), 0, 11);
    }

    public static int getDeviceBassStrength(String slot) {
        if (!isValidDeviceSlot(slot)) return getBassStrength();
        return clamp(getInt("sp_dev_bass_" + slot, getBassStrength()), 0, 1000);
    }

    public static int getDeviceLoudnessMb(String slot) {
        if (!isValidDeviceSlot(slot)) return getLoudnessMb();
        return clamp(getInt("sp_dev_loud_" + slot, getLoudnessMb()), 0, 1500);
    }

    public static void saveDeviceAudioProfile(String slot, int preset, int bass, int loudMb) {
        if (!isValidDeviceSlot(slot)) return;
        int pVal = clamp(preset, 0, 11);
        int bVal = clamp(bass, 0, 1000);
        int lVal = clamp(loudMb, 0, 1500);
        String eqKey = "sp_dev_eq_" + slot;
        String bassKey = "sp_dev_bass_" + slot;
        String loudKey = "sp_dev_loud_" + slot;
        MEMORY_PREFS.put(eqKey, pVal);
        MEMORY_PREFS.put(bassKey, bVal);
        MEMORY_PREFS.put(loudKey, lVal);
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            try {
                p.edit()
                        .putInt(eqKey, pVal)
                        .putInt(bassKey, bVal)
                        .putInt(loudKey, lVal)
                        .apply();
            } catch (Throwable ignored) {
            }
        }
    }

    // ---- Low-level preference accessors ----

    public static boolean getBoolean(String key, boolean fallback) {
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            try {
                return p.getBoolean(key, fallback);
            } catch (Throwable ignored) {
            }
        }
        Object v = MEMORY_PREFS.get(key);
        return v instanceof Boolean ? (Boolean) v : fallback;
    }

    public static void putBoolean(String key, boolean value) {
        MEMORY_PREFS.put(key, value);
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            try {
                p.edit().putBoolean(key, value).commit();
            } catch (Throwable ignored) {
            }
        }
    }

    public static int getInt(String key, int fallback) {
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            try {
                return p.getInt(key, fallback);
            } catch (Throwable ignored) {
            }
        }
        Object v = MEMORY_PREFS.get(key);
        return v instanceof Integer ? (Integer) v : fallback;
    }

    public static void putInt(String key, int value) {
        MEMORY_PREFS.put(key, value);
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            try {
                p.edit().putInt(key, value).commit();
            } catch (Throwable ignored) {
            }
        }
    }

    /** Non-blocking preference write for high-frequency slider drags (avoids main-thread fsync jank). */
    public static void putIntAsync(String key, int value) {
        MEMORY_PREFS.put(key, value);
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            try {
                p.edit().putInt(key, value).apply();
            } catch (Throwable ignored) {
            }
        }
    }

    public static int getAppLockGraceSec() {
        int raw = getInt(KEY_APP_LOCK_GRACE_SEC, 0);
        return Math.max(0, Math.min(3600, raw));
    }

    public static void setAppLockGraceSec(int sec) {
        putInt(KEY_APP_LOCK_GRACE_SEC, Math.max(0, Math.min(3600, sec)));
    }

    public static String getString(String key, String fallback) {
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            try {
                String val = p.getString(key, fallback);
                return val != null ? val : fallback;
            } catch (Throwable ignored) {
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
            try {
                p.edit().putString(key, value).commit();
            } catch (Throwable ignored) {
            }
        }
    }

    // ---- Allowlisted JSON Backup / Restore & Safe Reset ----

    private static Set<String> allowlistedKeys() {
        Set<String> allowed = new HashSet<>(EXPORTABLE_EXTRA_KEYS);
        for (SpotifyPatchFeature f : SpotifyPatchFeature.values()) {
            if (f.prefKey != null && !NON_EXPORTABLE_KEYS.contains(f.prefKey)) {
                allowed.add(f.prefKey);
            }
        }
        return allowed;
    }

    /** Exports non-sensitive settings to a portable schema v1 JSON string. */
    public static String exportJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-spotify-settings-v1");
            root.put("version", BuildConfig.BUNDLE_VERSION);
            JSONObject data = new JSONObject();
            Set<String> allowed = allowlistedKeys();
            for (SpotifyPatchFeature f : SpotifyPatchFeature.values()) {
                if (f.prefKey != null && allowed.contains(f.prefKey)) {
                    data.put(f.prefKey, isFeatureEnabled(f));
                }
            }
            data.put(KEY_LANGUAGE, getLanguage());
            data.put(KEY_SHUFFLE_TAP, isShuffleTapEnabled());
            data.put(KEY_SHUFFLE_COOLDOWN_HOURS, getShuffleCooldownHours());
            data.put(KEY_EQ_PRESET, getEqPreset());
            data.put(KEY_BASS_STRENGTH, getBassStrength());
            data.put(KEY_LOUDNESS_MB, getLoudnessMb());
            data.put(KEY_SAFE_CEILING_PCT, getSafeCeilingPct());
            data.put(KEY_SLEEP_FADE_OUT, isSleepFadeOutEnabled());
            data.put(KEY_SLEEP_FAVORITES, getSleepFavorites());
            data.put(KEY_SLEEP_LAST_MIN, getSleepLastMinutes());
            data.put(KEY_KEEP_SCREEN_ON, isKeepScreenOnEnabled());
            data.put(KEY_NIGHT_DIMMER_PCT, getNightDimmerPercent());
            data.put(KEY_WARM_TINT, isWarmTintEnabled());
            data.put(KEY_PLAYER_PALETTE, getPlayerPaletteIndex());
            data.put(KEY_ACCENT_COLOR, getAccentColor());
            data.put(KEY_FONT_STYLE, getFontStyleIndex());
            data.put(KEY_FONT_SCALE_PCT, getFontScalePercent());
            data.put(KEY_ORIENTATION_MODE, getOrientationMode());
            data.put(KEY_RECENTS_SHIELD, isRecentsShieldEnabled());
            data.put(KEY_SHAKE_ACTION, getShakeAction());
            data.put(KEY_SHAKE_SENSITIVITY, getShakeSensitivity());
            data.put(KEY_PILL_X_PCT, getPillXPct());
            data.put(KEY_PILL_Y_PCT, getPillYPct());
            data.put(KEY_LONG_TRACK_THRESHOLD_MIN, getLongTrackThresholdMinutes());
            data.put(KEY_LONG_TRACK_AUTO_RESUME, isLongTrackAutoResumeEnabled());
            data.put(KEY_EAR_HEALTH_LIMIT_MIN, getEarHealthLimitMinutes());
            data.put(KEY_EAR_HEALTH_AUTO_LOWER, isEarHealthAutoLowerEnabled());
            for (String slot : DEVICE_EQ_SLOTS) {
                data.put("sp_dev_eq_" + slot, getDeviceEqPreset(slot));
                data.put("sp_dev_bass_" + slot, getDeviceBassStrength(slot));
                data.put("sp_dev_loud_" + slot, getDeviceLoudnessMb(slot));
            }
            root.put("settings", data);
            return root.toString(2);
        } catch (Throwable e) {
            SpotifyLogger.warn("exportJson failed", e);
            return "{}";
        }
    }

    /** Exposes the extra non-feature exportable keys for unit-test key-collision guards. */
    static Set<String> exportableExtraKeys() {
        return Collections.unmodifiableSet(EXPORTABLE_EXTRA_KEYS);
    }

    /** Imports allowlisted settings from JSON with strict per-key type/range validation and a single batched commit. */
    public static int importJson(String raw) {
        if (raw == null || raw.length() > MAX_IMPORT_JSON_CHARS || raw.trim().isEmpty()) return -1;
        try {
            JSONObject root = new JSONObject(raw);
            if (!"zaxor-spotify-settings-v1".equals(root.optString("schema"))) {
                return -1;
            }
            JSONObject data = root.optJSONObject("settings");
            if (data == null) return -1;
            Set<String> allowed = allowlistedKeys();
            Set<String> featureBoolKeys = new HashSet<>();
            for (SpotifyPatchFeature f : SpotifyPatchFeature.values()) {
                if (f.prefKey != null) featureBoolKeys.add(f.prefKey);
            }
            boolean lockProtected = isFeatureEnabled(SpotifyPatchFeature.BIOMETRIC_APP_LOCK)
                    || !getString(KEY_APP_LOCK_PIN, "").isEmpty();
            SharedPreferences p = ensurePrefs();
            SharedPreferences.Editor ed = p != null ? p.edit() : null;
            int count = 0;
            Iterator<String> keys = data.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if (!allowed.contains(k) || NON_EXPORTABLE_KEYS.contains(k)) continue;
                // Never allow portable JSON import to disable Recents Shield over an active lock.
                if (lockProtected && KEY_RECENTS_SHIELD.equals(k)) {
                    continue;
                }
                Object val = data.opt(k);
                if (val == null || val == JSONObject.NULL) continue;

                if (featureBoolKeys.contains(k) || KEY_SHUFFLE_TAP.equals(k)
                        || KEY_SLEEP_FADE_OUT.equals(k) || KEY_KEEP_SCREEN_ON.equals(k)
                        || KEY_WARM_TINT.equals(k) || KEY_RECENTS_SHIELD.equals(k)
                        || KEY_LONG_TRACK_AUTO_RESUME.equals(k) || KEY_EAR_HEALTH_AUTO_LOWER.equals(k)) {
                    if (val instanceof Boolean) {
                        boolean b = (Boolean) val;
                        MEMORY_PREFS.put(k, b);
                        if (ed != null) ed.putBoolean(k, b);
                        count++;
                    }
                } else if (KEY_LANGUAGE.equals(k)) {
                    if (val instanceof String) {
                        String rawLang = ((String) val).trim();
                        if (app.zaxor.aurora.AuroraI18n.isSupportedMode(rawLang)) {
                            String s = app.zaxor.aurora.AuroraI18n.normalizeMode(rawLang);
                            MEMORY_PREFS.put(k, s);
                            if (ed != null) ed.putString(k, s);
                            app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(s);
                            if (appContext != null) {
                                app.zaxor.aurora.AuroraConfig.setLanguageMode(appContext, s);
                            }
                            count++;
                        }
                    }
                } else if (KEY_SHAKE_ACTION.equals(k)) {
                    if (val instanceof String) {
                        String s = ((String) val).trim();
                        if ("next".equals(s) || "play_pause".equals(s)) {
                            MEMORY_PREFS.put(k, s);
                            if (ed != null) ed.putString(k, s);
                            count++;
                        }
                    }
                } else if (KEY_SLEEP_FAVORITES.equals(k)) {
                    if (val instanceof String) {
                        String s = ((String) val).trim();
                        if (!s.isEmpty() && s.length() <= 40 && s.matches("[0-9, ]+")) {
                            MEMORY_PREFS.put(k, s);
                            if (ed != null) ed.putString(k, s);
                            count++;
                        }
                    }
                } else if (val instanceof Integer || val instanceof Long) {
                    long rawLong = ((Number) val).longValue();
                    int n;
                    if (KEY_ACCENT_COLOR.equals(k)) {
                        n = (int) rawLong;
                    } else if (rawLong > Integer.MAX_VALUE) {
                        n = Integer.MAX_VALUE;
                    } else if (rawLong < Integer.MIN_VALUE) {
                        n = Integer.MIN_VALUE;
                    } else {
                        n = (int) rawLong;
                    }
                    Integer clamped = clampImportedInt(k, n);
                    if (clamped != null) {
                        MEMORY_PREFS.put(k, clamped);
                        if (ed != null) ed.putInt(k, clamped);
                        count++;
                    }
                }
            }
            if (ed != null && count > 0) {
                ed.commit();
            }
            return count;
        } catch (Throwable e) {
            SpotifyLogger.warn("importJson rejected invalid payload", e);
            return -1;
        }
    }

    private static Integer clampImportedInt(String key, int n) {
        if (KEY_SHUFFLE_COOLDOWN_HOURS.equals(key)) return clamp(n, 0, 168);
        if (KEY_EQ_PRESET.equals(key)) return clamp(n, 0, 11);
        if (KEY_BASS_STRENGTH.equals(key)) return clamp(n, 0, 1000);
        if (KEY_LOUDNESS_MB.equals(key)) return clamp(n, 0, 1500);
        if (KEY_SAFE_CEILING_PCT.equals(key)) return clamp(n, 50, 100);
        if (KEY_SLEEP_LAST_MIN.equals(key)) return clamp(n, 1, 180);
        if (KEY_NIGHT_DIMMER_PCT.equals(key)) return clamp(n, 0, 60);
        if (KEY_PLAYER_PALETTE.equals(key)) return clamp(n, 0, 6);
        if (KEY_ACCENT_COLOR.equals(key)) return n | 0xFF000000;
        if (KEY_FONT_STYLE.equals(key)) return clamp(n, 0, 6);
        if (KEY_FONT_SCALE_PCT.equals(key)) return clamp(n, 85, 135);
        if (KEY_ORIENTATION_MODE.equals(key)) return clamp(n, 0, 3);
        if (KEY_SHAKE_SENSITIVITY.equals(key)) return clamp(n, 0, 2);
        if (KEY_PILL_X_PCT.equals(key) || KEY_PILL_Y_PCT.equals(key)) return n < 0 ? -1 : clamp(n, 0, 100);
        if (KEY_LONG_TRACK_THRESHOLD_MIN.equals(key)) return clamp(n, 5, 60);
        if (KEY_EAR_HEALTH_LIMIT_MIN.equals(key)) return clamp(n, 15, 120);
        if (key.startsWith("sp_dev_eq_") && isValidDeviceSlot(key.substring("sp_dev_eq_".length()))) return clamp(n, 0, 11);
        if (key.startsWith("sp_dev_bass_") && isValidDeviceSlot(key.substring("sp_dev_bass_".length()))) return clamp(n, 0, 1000);
        if (key.startsWith("sp_dev_loud_") && isValidDeviceSlot(key.substring("sp_dev_loud_".length()))) return clamp(n, 0, 1500);
        return null;
    }

    /** Resets all configurable switches and tuners back to safe defaults while preserving App Lock security state. */
    public static void resetAll() {
        String savedPin = getString(KEY_APP_LOCK_PIN, "");
        boolean savedLockEnabled = isFeatureEnabled(SpotifyPatchFeature.BIOMETRIC_APP_LOCK);
        boolean savedRecentsShield = isRecentsShieldEnabled();
        int savedFails = getInt(KEY_APP_LOCK_FAILS, 0);
        String savedLockout = getString(KEY_APP_LOCK_LOCKOUT_UNTIL, "");
        MEMORY_PREFS.clear();
        if (!savedPin.isEmpty()) MEMORY_PREFS.put(KEY_APP_LOCK_PIN, savedPin);
        if (savedLockEnabled) MEMORY_PREFS.put(SpotifyPatchFeature.BIOMETRIC_APP_LOCK.prefKey, true);
        if (savedRecentsShield) MEMORY_PREFS.put(KEY_RECENTS_SHIELD, true);
        if (savedFails > 0) MEMORY_PREFS.put(KEY_APP_LOCK_FAILS, savedFails);
        if (!savedLockout.isEmpty()) MEMORY_PREFS.put(KEY_APP_LOCK_LOCKOUT_UNTIL, savedLockout);
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            try {
                SharedPreferences.Editor ed = p.edit().clear();
                if (!savedPin.isEmpty()) ed.putString(KEY_APP_LOCK_PIN, savedPin);
                if (savedLockEnabled) ed.putBoolean(SpotifyPatchFeature.BIOMETRIC_APP_LOCK.prefKey, true);
                if (savedRecentsShield) ed.putBoolean(KEY_RECENTS_SHIELD, true);
                if (savedFails > 0) ed.putInt(KEY_APP_LOCK_FAILS, savedFails);
                if (!savedLockout.isEmpty()) ed.putString(KEY_APP_LOCK_LOCKOUT_UNTIL, savedLockout);
                ed.commit();
            } catch (Throwable ignored) {
            }
        }
    }

    /** Test-only helper to clear static patch state between JVM unit test runs. */
    public static void clearForTests() {
        APPLIED_FEATURES.clear();
        PATCH_DEFAULTS.clear();
        MEMORY_PREFS.clear();
        prefs = null;
        appContext = null;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int parseIntSafe(String raw, int fallback) {
        if (raw == null) return fallback;
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }
}
