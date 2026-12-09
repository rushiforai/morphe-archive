package app.zaxor.extension.instagram;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.SystemClock;
import android.util.Base64;

import org.json.JSONObject;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Lock-free settings store for Instagram X0R.
 *
 * Security & correctness guarantees:
 * - cacheHydrated is set ONLY when SharedPreferences is actually non-null (cold-start safe).
 * - PBKDF2WithHmacSHA256 (100,000 iterations, 16-byte SecureRandom salt) + MessageDigest.isEqual
 *   for PIN verification, plus exponential backoff lockout after 5 failures and monotonic
 *   SystemClock.elapsedRealtime() unlock grace window.
 * - Master Pause cannot bypass active Focus Lock or App Biometric/PIN Lock.
 * - Bidirectional FLAG_SECURE arbitration: App Lock Recents Shield takes strict precedence over Allow Screenshots.
 * - Allowlisted JSON backup/restore (64 KB cap, strict secret redaction, excludes security-critical locks
 *   and raw MobileConfig injection, atomic validation before committing).
 */
public final class InstagramSettings {
    private static final String PREFS_NAME = "zaxor_instagram_patches";
    private static final String BACKUP_SCHEMA = "zaxor-instagram-settings";
    private static final int BACKUP_VERSION = 1;
    private static final int MAX_BACKUP_CHARS = 65_536;
    private static final int MAX_STRING_LEN = 16_384;
    private static final int PBKDF2_ITERATIONS = 100_000;
    private static final int PBKDF2_KEY_BITS = 256;

    // Non-feature setting keys
    public static final String KEY_LANGUAGE = "ig_ui_language";
    public static final String KEY_MASTER_PAUSE = "ig_master_pause";
    public static final String KEY_SHOW_FLOATING_PILL = "ig_show_floating_pill";
    public static final String KEY_CUSTOM_SHARE_DOMAIN = "ig_share_domain_value";
    public static final String KEY_CUSTOM_HOME_HEADER = "ig_home_header_value";
    public static final String KEY_ACCENT_COLOR_HEX = "ig_accent_color_hex";
    public static final String KEY_DEFAULT_TAB = "ig_default_tab";
    public static final String KEY_HIDDEN_TABS = "ig_hidden_tabs_csv";
    public static final String KEY_CONSCIOUS_LIMIT_MIN = "ig_conscious_limit_min";
    public static final String KEY_FOCUS_LOCK_UNTIL_MS = "ig_focus_lock_until_ms";
    public static final String KEY_NIGHT_DIMMER_ALPHA = "ig_night_dimmer_alpha";
    public static final String KEY_NOTIF_GROUP_MODE = "ig_notif_group_mode";
    public static final String KEY_MC_OVERRIDES_JSON = "ig_mc_overrides_json";
    public static final String KEY_APP_LOCK_GRACE_SEC = "ig_app_lock_grace_sec";
    public static final String KEY_APP_LOCK_SECURE_SHIELD = "ig_app_lock_secure_shield";
    public static final String KEY_APP_LOCK_ALLOW_BIOMETRICS = "ig_app_lock_allow_biometrics";
    public static final String KEY_USAGE_DAY_KEY = "ig_usage_day_key";
    public static final String KEY_USAGE_DAY_MS = "ig_usage_day_ms";
    public static final String KEY_USAGE_SESSIONS = "ig_usage_sessions";

    // Sensitive keys — NEVER exported or imported via JSON backup!
    private static final String KEY_PIN_SALT_B64 = "ig_sensitive_pin_salt";
    private static final String KEY_PIN_DERIVED_B64 = "ig_sensitive_pin_hash_v2";
    private static final String KEY_PIN_FAIL_COUNT = "ig_sensitive_pin_fails";
    private static final String KEY_PIN_LOCKOUT_WALL_MS = "ig_sensitive_pin_lockout_wall_ms";
    private static final String KEY_PROXY_TYPE = "ig_sensitive_proxy_type";
    private static final String KEY_PROXY_HOST = "ig_sensitive_proxy_host";
    private static final String KEY_PROXY_PORT = "ig_sensitive_proxy_port";

    // Local-only persisted vaults (never exported/imported as config)
    private static final String KEY_FOLLOWER_BASELINE_JSON = "ig_local_follower_baseline";
    private static final String KEY_FOLLOWER_UNFOLLOWERS_JSON = "ig_local_follower_unfollowers";
    private static final int MAX_LOCAL_VAULT_CHARS = 262_144;

    // Build-time patched defaults & applied flags
    private static final Set<String> APPLIED_FEATURES = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static final ConcurrentHashMap<String, Boolean> BOOL_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, String> STRING_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Integer> INT_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Long> LONG_CACHE = new ConcurrentHashMap<>();

    private static volatile String buildDefaultLanguage = "auto";
    private static volatile SharedPreferences prefs;
    private static volatile boolean cacheHydrated = false;

    // Monotonic PIN unlock & brute-force backoff state
    private static volatile long lastUnlockedElapsedMs = -1L;
    private static volatile int failedPinAttempts = 0;
    private static volatile long pinLockoutUntilElapsedMs = 0L;

    // Live lock-free on-device session telemetry counters (never leaves device)
    private static final AtomicLong STAT_ADS_BLOCKED = new AtomicLong();
    private static final AtomicLong STAT_TRACKERS_BLOCKED = new AtomicLong();
    private static final AtomicLong STAT_GHOST_BLOCKED = new AtomicLong();
    private static final AtomicLong STAT_LINKS_CLEANED = new AtomicLong();
    private static final AtomicLong STAT_MEDIA_SAVED = new AtomicLong();

    private static final Set<String> ALLOWED_IMPORT_STRINGS = new HashSet<>();
    private static final Set<String> ALLOWED_IMPORT_INTS = new HashSet<>();
    private static final Set<String> ALLOWED_IMPORT_BOOLS = new HashSet<>();

    static {
        ALLOWED_IMPORT_STRINGS.add(KEY_LANGUAGE);
        ALLOWED_IMPORT_STRINGS.add(KEY_CUSTOM_SHARE_DOMAIN);
        ALLOWED_IMPORT_STRINGS.add(KEY_CUSTOM_HOME_HEADER);
        ALLOWED_IMPORT_STRINGS.add(KEY_ACCENT_COLOR_HEX);
        ALLOWED_IMPORT_STRINGS.add(KEY_DEFAULT_TAB);
        ALLOWED_IMPORT_STRINGS.add(KEY_HIDDEN_TABS);
        ALLOWED_IMPORT_STRINGS.add(KEY_NOTIF_GROUP_MODE);

        ALLOWED_IMPORT_INTS.add(KEY_CONSCIOUS_LIMIT_MIN);
        ALLOWED_IMPORT_INTS.add(KEY_NIGHT_DIMMER_ALPHA);

        ALLOWED_IMPORT_BOOLS.add(KEY_SHOW_FLOATING_PILL);
        for (InstagramPatchFeature f : InstagramPatchFeature.values()) {
            // Security-critical APP_BIOMETRIC_LOCK is excluded from silent JSON import
            if (f.prefKey != null && f != InstagramPatchFeature.APP_BIOMETRIC_LOCK) {
                ALLOWED_IMPORT_BOOLS.add(f.prefKey);
            }
        }
    }

    private InstagramSettings() {
    }

    private static long nowElapsedMs() {
        try {
            long v = SystemClock.elapsedRealtime();
            if (v > 0L) {
                return v;
            }
        } catch (Throwable ignored) {
        }
        return System.currentTimeMillis();
    }

    // ── Patch-time bridges ─────────────────────────────────────────────────────

    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.isEmpty()) {
            APPLIED_FEATURES.add(featureId);
        }
    }

    public static void applyPatchDefault(String pair) {
        if (pair == null || pair.isEmpty()) {
            return;
        }
        int eq = pair.indexOf('=');
        if (eq <= 0) {
            return;
        }
        String key = pair.substring(0, eq).trim();
        String value = pair.substring(eq + 1).trim();
        if ("ig_language".equals(key) || "defaultLanguage".equals(key)) {
            buildDefaultLanguage = app.zaxor.aurora.AuroraI18n.normalizeMode(value);
        }
    }

    public static boolean isApplied(InstagramPatchFeature feature) {
        return feature != null && APPLIED_FEATURES.contains(feature.id);
    }

    public static int getAppliedCount() {
        return APPLIED_FEATURES.size();
    }

    public static int getActiveCount() {
        int count = 0;
        for (InstagramPatchFeature f : InstagramPatchFeature.values()) {
            if (isActive(f)) {
                count++;
            }
        }
        return count;
    }

    // ── Lifecycle Init ─────────────────────────────────────────────────────────

    private static volatile Context appContext;

    public static void init(Context context) {
        if (context == null) {
            return;
        }
        Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        appContext = appCtx;
        if (prefs == null) {
            synchronized (InstagramSettings.class) {
                if (prefs == null) {
                    prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                }
            }
        }
        hydrateIfNeeded();
    }

    private static void hydrateIfNeeded() {
        if (cacheHydrated) {
            return;
        }
        SharedPreferences sp = prefs;
        if (sp == null) {
            // CRITICAL: do NOT set cacheHydrated=true while sp is null!
            return;
        }
        synchronized (InstagramSettings.class) {
            if (cacheHydrated || prefs == null) {
                return;
            }
            try {
                Map<String, ?> all = prefs.getAll();
                if (all != null) {
                    for (Map.Entry<String, ?> entry : all.entrySet()) {
                        String k = entry.getKey();
                        Object v = entry.getValue();
                        if (k == null || v == null) {
                            continue;
                        }
                        if (v instanceof Boolean) {
                            BOOL_CACHE.put(k, (Boolean) v);
                        } else if (v instanceof String) {
                            STRING_CACHE.put(k, (String) v);
                        } else if (v instanceof Integer) {
                            INT_CACHE.put(k, (Integer) v);
                        } else if (v instanceof Long) {
                            LONG_CACHE.put(k, (Long) v);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            cacheHydrated = true;
        }
    }

    // ── Master Pause, Safe Mode & Feature Resolution ───────────────────────────

    public static boolean isMasterPaused() {
        return InstagramLogger.isSafeMode() || getBool(KEY_MASTER_PAUSE, false);
    }

    public static boolean isMasterPausedOnly() {
        return getBool(KEY_MASTER_PAUSE, false);
    }

    /**
     * Master Pause cannot be enabled while 24h Focus Lock or PIN App Lock is active.
     * Returns true if applied, false if blocked by an active lock guard.
     */
    public static boolean setMasterPaused(boolean paused) {
        if (paused && (isFocusLockActive() || isAppLockEnforced())) {
            return false;
        }
        putBool(KEY_MASTER_PAUSE, paused);
        return true;
    }

    public static boolean isActive(InstagramPatchFeature feature) {
        if (feature == null) {
            return false;
        }
        // Build-time structural patches stay active once applied
        if (!feature.isToggleable()) {
            return isApplied(feature);
        }
        if (getAppliedCount() > 0 && !isApplied(feature)) {
            return false;
        }
        // Security-critical App Lock remains enforced even in Safe Mode / Master Pause
        if (feature == InstagramPatchFeature.APP_BIOMETRIC_LOCK && hasPinConfigured()) {
            return isFeatureEnabled(feature);
        }
        // Safe Mode pauses non-security features
        if (InstagramLogger.isSafeMode()) {
            return false;
        }
        boolean exemptFromPause = isFocusLockActive() && isDistractionGuard(feature);
        if (!exemptFromPause && getBool(KEY_MASTER_PAUSE, false)) {
            return false;
        }
        // Bidirectional FLAG_SECURE conflict guard: App Lock Shield ALWAYS wins over Allow Screenshots
        if (feature == InstagramPatchFeature.ALLOW_SCREENSHOTS
                && isFeatureEnabled(InstagramPatchFeature.APP_BIOMETRIC_LOCK)
                && isAppLockSecureShieldEnabled()) {
            return false;
        }
        return isFeatureEnabled(feature);
    }

    public static boolean isFeatureEnabled(InstagramPatchFeature feature) {
        if (feature == null || feature.prefKey == null) {
            return isApplied(feature);
        }
        return getBool(feature.prefKey, feature.defaultEnabled);
    }

    public static boolean setFeatureEnabled(InstagramPatchFeature feature, boolean enabled) {
        if (feature == null || feature.prefKey == null) {
            return false;
        }
        if (!enabled && isFocusLockActive() && isDistractionGuard(feature)) {
            return false;
        }
        putBool(feature.prefKey, enabled);

        if (feature == InstagramPatchFeature.APP_BIOMETRIC_LOCK && enabled && isAppLockSecureShieldEnabled()) {
            putBool(InstagramPatchFeature.ALLOW_SCREENSHOTS.prefKey, false);
        } else if (feature == InstagramPatchFeature.ALLOW_SCREENSHOTS && enabled
                && !hasPinConfigured()
                && isFeatureEnabled(InstagramPatchFeature.APP_BIOMETRIC_LOCK)
                && isAppLockSecureShieldEnabled()) {
            putBool(KEY_APP_LOCK_SECURE_SHIELD, false);
        }
        return true;
    }

    private static boolean isDistractionGuard(InstagramPatchFeature f) {
        return f == InstagramPatchFeature.DISABLE_REELS_COMPLETELY
                || f == InstagramPatchFeature.DISABLE_ENDLESS_REELS_SCROLL
                || f == InstagramPatchFeature.HIDE_HOME_FEED
                || f == InstagramPatchFeature.HIDE_REELS_IN_FEED
                || f == InstagramPatchFeature.HIDE_EXPLORE_GRID
                || f == InstagramPatchFeature.CHAT_ONLY_MODE
                || f == InstagramPatchFeature.CONSCIOUS_SCROLL_GATE
                || f == InstagramPatchFeature.DAILY_REELS_TIME_BUDGET;
    }

    // ── Focus Lock (24-Hour Cooldown) ──────────────────────────────────────────

    public static boolean isFocusLockActive() {
        long until = getLong(KEY_FOCUS_LOCK_UNTIL_MS, 0L);
        return until > System.currentTimeMillis();
    }

    public static long getFocusLockRemainingMinutes() {
        long rem = getLong(KEY_FOCUS_LOCK_UNTIL_MS, 0L) - System.currentTimeMillis();
        return rem > 0L ? (rem / 60_000L) : 0L;
    }

    public static void activateFocusLockHours(int hours) {
        int clamped = Math.max(1, Math.min(72, hours));
        putLong(KEY_FOCUS_LOCK_UNTIL_MS, System.currentTimeMillis() + clamped * 3_600_000L);
        putBool(KEY_MASTER_PAUSE, false);
    }

    // ── Cryptographic PIN App Lock (PBKDF2WithHmacSHA256, 100k iters) ──────────

    public static boolean hasPinConfigured() {
        String salt = getString(KEY_PIN_SALT_B64, "");
        String derived = getString(KEY_PIN_DERIVED_B64, "");
        return !salt.isEmpty() && !derived.isEmpty();
    }

    public static boolean isAppLockEnforced() {
        // Security invariant: App PIN Lock remains enforced even in CrashGuard Safe Mode
        return isFeatureEnabled(InstagramPatchFeature.APP_BIOMETRIC_LOCK)
                && hasPinConfigured();
    }

    private static volatile long backgroundedAtElapsedMs = -1L;

    public static void onAppBackgrounded() {
        backgroundedAtElapsedMs = nowElapsedMs();
    }

    public static void onAppForegrounded() {
        if (!isAppLockEnforced()) {
            backgroundedAtElapsedMs = -1L;
            return;
        }
        long bg = backgroundedAtElapsedMs;
        backgroundedAtElapsedMs = -1L;
        if (bg > 0L) {
            long elapsed = nowElapsedMs() - bg;
            long graceMs = getAppLockGraceSeconds() * 1000L;
            if (graceMs == 0L || elapsed < 0L || elapsed >= graceMs) {
                lockNow();
            }
        }
    }

    public static boolean isCurrentlyUnlocked() {
        if (!isAppLockEnforced()) {
            return true;
        }
        if (lastUnlockedElapsedMs < 0L) {
            return false;
        }
        long bg = backgroundedAtElapsedMs;
        if (bg > 0L) {
            long elapsed = nowElapsedMs() - bg;
            long graceMs = getAppLockGraceSeconds() * 1000L;
            if (graceMs == 0L || elapsed < 0L || elapsed >= graceMs) {
                lockNow();
                return false;
            }
        }
        return true;
    }

    public static void markUnlockedNow() {
        lastUnlockedElapsedMs = nowElapsedMs();
        backgroundedAtElapsedMs = -1L;
        failedPinAttempts = 0;
        pinLockoutUntilElapsedMs = 0L;
        putInt(KEY_PIN_FAIL_COUNT, 0);
        putLong(KEY_PIN_LOCKOUT_WALL_MS, 0L);
    }

    public static void lockNow() {
        lastUnlockedElapsedMs = -1L;
    }

    public static long getPinLockoutRemainingSeconds() {
        long remElapsed = pinLockoutUntilElapsedMs - nowElapsedMs();
        long wallUntil = getLong(KEY_PIN_LOCKOUT_WALL_MS, 0L);
        long nowWall = System.currentTimeMillis();
        long remWall = wallUntil > nowWall ? Math.min(wallUntil - nowWall, 960_000L) : 0L;
        long rem = Math.max(remElapsed, remWall);
        return rem > 0L ? ((rem + 999L) / 1000L) : 0L;
    }

    public static boolean setPin(String pin) {
        if (pin == null) {
            return false;
        }
        String clean = pin.trim();
        if (clean.length() < 4 || clean.length() > 16) {
            return false;
        }
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            byte[] derived = pbkdf2(clean.toCharArray(), salt);
            if (derived == null) {
                return false;
            }
            putString(KEY_PIN_SALT_B64, encodeBase64(salt));
            putString(KEY_PIN_DERIVED_B64, encodeBase64(derived));
            markUnlockedNow();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void clearPin() {
        putString(KEY_PIN_SALT_B64, "");
        putString(KEY_PIN_DERIVED_B64, "");
        putBool(InstagramPatchFeature.APP_BIOMETRIC_LOCK.prefKey, false);
        putBool(KEY_APP_LOCK_ALLOW_BIOMETRICS, false);
        lastUnlockedElapsedMs = -1L;
        failedPinAttempts = 0;
        pinLockoutUntilElapsedMs = 0L;
        putInt(KEY_PIN_FAIL_COUNT, 0);
        putLong(KEY_PIN_LOCKOUT_WALL_MS, 0L);
    }

    public static boolean isAppLockBiometricsAllowed() {
        return getBool(KEY_APP_LOCK_ALLOW_BIOMETRICS, false);
    }

    public static void setAppLockBiometricsAllowed(boolean allowed) {
        putBool(KEY_APP_LOCK_ALLOW_BIOMETRICS, allowed);
    }

    public static boolean verifyPin(String candidate) {
        if (!hasPinConfigured()) {
            return true;
        }
        if (getPinLockoutRemainingSeconds() > 0L) {
            return false;
        }
        if (candidate == null || candidate.trim().isEmpty()) {
            recordFailedPinAttempt();
            return false;
        }
        try {
            byte[] salt = decodeBase64(getString(KEY_PIN_SALT_B64, ""));
            byte[] expected = decodeBase64(getString(KEY_PIN_DERIVED_B64, ""));
            if (salt == null || expected == null || salt.length < 16 || expected.length == 0) {
                return false;
            }
            byte[] actual = pbkdf2(candidate.trim().toCharArray(), salt);
            if (actual != null && MessageDigest.isEqual(expected, actual)) {
                markUnlockedNow();
                return true;
            }
        } catch (Throwable ignored) {
        }
        recordFailedPinAttempt();
        return false;
    }

    private static void recordFailedPinAttempt() {
        int persisted = getInt(KEY_PIN_FAIL_COUNT, 0);
        int next = Math.max(failedPinAttempts, persisted) + 1;
        failedPinAttempts = next;
        putInt(KEY_PIN_FAIL_COUNT, next);
        if (next >= 5) {
            int exponent = Math.min(next - 5, 5);
            long lockoutMs = 30_000L << exponent; // 30s, 60s, 120s, 240s, 480s, 960s
            pinLockoutUntilElapsedMs = nowElapsedMs() + lockoutMs;
            putLong(KEY_PIN_LOCKOUT_WALL_MS, System.currentTimeMillis() + lockoutMs);
        }
    }

    private static byte[] pbkdf2(char[] pinChars, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(pinChars, salt, PBKDF2_ITERATIONS, PBKDF2_KEY_BITS);
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] out = skf.generateSecret(spec).getEncoded();
            spec.clearPassword();
            return out;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String encodeBase64(byte[] data) {
        try {
            String enc = Base64.encodeToString(data, Base64.NO_WRAP);
            if (enc != null && !enc.isEmpty()) {
                return enc;
            }
        } catch (Throwable ignored) {
        }
        return java.util.Base64.getEncoder().encodeToString(data);
    }

    private static byte[] decodeBase64(String b64) {
        if (b64 == null || b64.isEmpty()) {
            return null;
        }
        try {
            byte[] decoded = Base64.decode(b64, Base64.NO_WRAP);
            if (decoded != null && decoded.length > 0) {
                return decoded;
            }
        } catch (Throwable ignored) {
        }
        try {
            return java.util.Base64.getDecoder().decode(b64);
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ── Persisted Daily Usage Counter (yyyyMMdd) ───────────────────────────────

    public static void addPersistedForegroundMs(long deltaMs, boolean newSession) {
        if (deltaMs < 0L) {
            return;
        }
        String today = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        String savedDay = getString(KEY_USAGE_DAY_KEY, "");
        long total = today.equals(savedDay) ? getLong(KEY_USAGE_DAY_MS, 0L) : 0L;
        int sessions = today.equals(savedDay) ? getInt(KEY_USAGE_SESSIONS, 0) : 0;
        total += deltaMs;
        if (newSession) {
            sessions++;
        }
        putString(KEY_USAGE_DAY_KEY, today);
        putLong(KEY_USAGE_DAY_MS, total);
        putInt(KEY_USAGE_SESSIONS, sessions);
    }

    public static long getPersistedTodayMs() {
        String today = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        if (!today.equals(getString(KEY_USAGE_DAY_KEY, ""))) {
            return 0L;
        }
        return getLong(KEY_USAGE_DAY_MS, 0L);
    }

    public static int getPersistedTodaySessions() {
        String today = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        if (!today.equals(getString(KEY_USAGE_DAY_KEY, ""))) {
            return 0;
        }
        return getInt(KEY_USAGE_SESSIONS, 0);
    }

    // ── Live Session Protection Counters (Zero External Telemetry) ────────────

    public static void recordAdBlocked() {
        STAT_ADS_BLOCKED.incrementAndGet();
    }

    public static void recordTrackerBlocked() {
        STAT_TRACKERS_BLOCKED.incrementAndGet();
    }

    public static void recordGhostBlocked() {
        STAT_GHOST_BLOCKED.incrementAndGet();
    }

    public static void recordLinkCleaned() {
        STAT_LINKS_CLEANED.incrementAndGet();
    }

    public static void recordMediaSaved() {
        STAT_MEDIA_SAVED.incrementAndGet();
    }

    public static long getAdsBlockedCount() {
        return STAT_ADS_BLOCKED.get();
    }

    public static long getTrackersBlockedCount() {
        return STAT_TRACKERS_BLOCKED.get();
    }

    public static long getGhostBlockedCount() {
        return STAT_GHOST_BLOCKED.get();
    }

    public static long getLinksCleanedCount() {
        return STAT_LINKS_CLEANED.get();
    }

    public static long getMediaSavedCount() {
        return STAT_MEDIA_SAVED.get();
    }

    // ── 1-Tap Presets ──────────────────────────────────────────────────────────

    public static void applyPreset(String presetId) {
        if (presetId == null) {
            return;
        }
        switch (presetId) {
            case "ghost":
                setFeatureEnabled(InstagramPatchFeature.GHOST_STORIES, true);
                setFeatureEnabled(InstagramPatchFeature.GHOST_LIVE, true);
                setFeatureEnabled(InstagramPatchFeature.GHOST_DM_SEEN, true);
                setFeatureEnabled(InstagramPatchFeature.GHOST_TYPING, true);
                setFeatureEnabled(InstagramPatchFeature.GHOST_ONLINE_STATUS, true);
                setFeatureEnabled(InstagramPatchFeature.GHOST_INSTANTS, true);
                setFeatureEnabled(InstagramPatchFeature.GHOST_DM_VISUAL_MEDIA, true);
                setFeatureEnabled(InstagramPatchFeature.GHOST_FEED_HISTORY, true);
                setFeatureEnabled(InstagramPatchFeature.BLOCK_SCREENSHOT_DETECTION, true);
                setFeatureEnabled(InstagramPatchFeature.SANITIZE_SHARE_LINKS, true);
                setFeatureEnabled(InstagramPatchFeature.DONT_SAVE_RECENT_SEARCHES, true);
                setFeatureEnabled(InstagramPatchFeature.HIDE_GALLERY_LOCATIONS, true);
                setFeatureEnabled(InstagramPatchFeature.GHOST_BLEND_VISITS, true);
                break;
            case "clean":
                setFeatureEnabled(InstagramPatchFeature.HIDE_FEED_ADS, true);
                setFeatureEnabled(InstagramPatchFeature.HIDE_REELS_STORIES_ADS, true);
                setFeatureEnabled(InstagramPatchFeature.HIDE_SUGGESTED_POSTS, true);
                setFeatureEnabled(InstagramPatchFeature.HIDE_META_AI, true);
                setFeatureEnabled(InstagramPatchFeature.HIDE_MADE_WITH_EDITS, true);
                setFeatureEnabled(InstagramPatchFeature.HIDE_AD_DATA_REMINDERS, true);
                setFeatureEnabled(InstagramPatchFeature.HIDE_NOTIFICATION_PROMPTS, true);
                setFeatureEnabled(InstagramPatchFeature.HIDE_SUGGESTED_STORIES, true);
                setFeatureEnabled(InstagramPatchFeature.HIDE_DM_SUGGESTED_ACCOUNTS, true);
                setFeatureEnabled(InstagramPatchFeature.BLOCK_TELEMETRY_TRACKERS, true);
                setFeatureEnabled(InstagramPatchFeature.BLOCK_CRASH_DIAGNOSTICS, true);
                setFeatureEnabled(InstagramPatchFeature.SKIP_COLLECTIONS_TRAY, true);
                setFeatureEnabled(InstagramPatchFeature.KEEP_HOME_SCROLL_PLACE, true);
                break;
            case "creator":
                setFeatureEnabled(InstagramPatchFeature.DOWNLOAD_MEDIA_HD, true);
                setFeatureEnabled(InstagramPatchFeature.SAVE_PROFILE_PICTURE, true);
                setFeatureEnabled(InstagramPatchFeature.SAVE_INSTANTS_MEDIA, true);
                setFeatureEnabled(InstagramPatchFeature.FULL_RESOLUTION_UPLOADS, true);
                setFeatureEnabled(InstagramPatchFeature.PRESERVE_POST_CAPTION, true);
                setFeatureEnabled(InstagramPatchFeature.KEEP_SCREEN_ON_VIDEO, true);
                setFeatureEnabled(InstagramPatchFeature.DOWNLOAD_DM_VOICE_AND_MEDIA, true);
                setFeatureEnabled(InstagramPatchFeature.STRIP_UPLOAD_EXIF_GPS, true);
                break;
            case "focus":
                setFeatureEnabled(InstagramPatchFeature.LIMIT_FEED_TO_FOLLOWING, true);
                setFeatureEnabled(InstagramPatchFeature.DISABLE_ENDLESS_REELS_SCROLL, true);
                setFeatureEnabled(InstagramPatchFeature.HIDE_EXPLORE_GRID, true);
                setFeatureEnabled(InstagramPatchFeature.HIDE_REELS_IN_FEED, true);
                setFeatureEnabled(InstagramPatchFeature.HIDE_SUGGESTED_POSTS, true);
                setFeatureEnabled(InstagramPatchFeature.HIDE_LIKE_COUNTS, true);
                setFeatureEnabled(InstagramPatchFeature.CONSCIOUS_SCROLL_GATE, true);
                setFeatureEnabled(InstagramPatchFeature.STOP_VIDEO_LOOPING, true);
                setFeatureEnabled(InstagramPatchFeature.STOP_STORY_AUTO_ADVANCE, true);
                setFeatureEnabled(InstagramPatchFeature.STOP_SWIPE_TO_CREATE, true);
                break;
            default:
                break;
        }
    }

    // ── Typed Accessors ────────────────────────────────────────────────────────

    public static String getLanguage() {
        return getString(KEY_LANGUAGE, buildDefaultLanguage);
    }

    public static boolean setLanguage(String lang) {
        if (lang == null) {
            return false;
        }
        String trimmed = lang.trim();
        if (trimmed.isEmpty()) {
            return false;
        }
        if ("auto".equalsIgnoreCase(trimmed)) {
            app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(app.zaxor.aurora.AuroraI18n.LANG_AUTO);
            putString(KEY_LANGUAGE, app.zaxor.aurora.AuroraI18n.LANG_AUTO);
            return true;
        }
        String canon = app.zaxor.aurora.AuroraGlobalStrings.canonicalize(trimmed);
        if (canon != null) {
            app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(canon);
            putString(KEY_LANGUAGE, canon);
            return true;
        }
        return false;
    }

    public static boolean isFloatingPillVisible() {
        return getBool(KEY_SHOW_FLOATING_PILL, true);
    }

    public static void setFloatingPillVisible(boolean visible) {
        putBool(KEY_SHOW_FLOATING_PILL, visible);
    }

    public static String getCustomShareDomain() {
        return getString(KEY_CUSTOM_SHARE_DOMAIN, "kkinstagram.com");
    }

    public static boolean setCustomShareDomain(String raw) {
        if (raw == null) {
            return false;
        }
        String clean = raw.trim().toLowerCase(Locale.US);
        if (clean.startsWith("https://")) {
            clean = clean.substring(8);
        } else if (clean.startsWith("http://")) {
            clean = clean.substring(7);
        }
        int slash = clean.indexOf('/');
        if (slash >= 0) {
            clean = clean.substring(0, slash);
        }
        if (clean.isEmpty() || clean.length() > 120 || !clean.matches("^[a-z0-9.-]+\\.[a-z]{2,}$")) {
            return false;
        }
        putString(KEY_CUSTOM_SHARE_DOMAIN, clean);
        return true;
    }

    public static String getCustomHomeHeader() {
        return getString(KEY_CUSTOM_HOME_HEADER, "Instagram X0R");
    }

    public static void setCustomHomeHeader(String text) {
        String clean = text == null ? "" : text.trim();
        if (clean.length() > 40) {
            clean = clean.substring(0, 40);
        }
        putString(KEY_CUSTOM_HOME_HEADER, clean);
    }

    public static String getAccentHex() {
        return getString(KEY_ACCENT_COLOR_HEX, "#E1306C");
    }

    public static int getAccentColorInt() {
        if (!isActive(InstagramPatchFeature.ACCENT_COLOR_STUDIO)) {
            return 0xFFE1306C;
        }
        String hex = getAccentHex();
        if (hex != null && hex.matches("^#[0-9A-Fa-f]{6}$")) {
            try {
                return 0xFF000000 | Integer.parseInt(hex.substring(1), 16);
            } catch (Throwable ignored) {
            }
        }
        try {
            int parsed = Color.parseColor(hex);
            return parsed != 0 ? parsed : 0xFFE1306C;
        } catch (Throwable ignored) {
            return 0xFFE1306C;
        }
    }

    public static boolean setAccentHex(String hex) {
        if (hex == null) {
            return false;
        }
        String clean = hex.trim().toUpperCase(Locale.US);
        if (!clean.startsWith("#")) {
            clean = "#" + clean;
        }
        if (!clean.matches("^#[0-9A-F]{6}$")) {
            return false;
        }
        putString(KEY_ACCENT_COLOR_HEX, clean);
        return true;
    }

    public static String getDefaultTab() {
        return getString(KEY_DEFAULT_TAB, "feed");
    }

    public static void setDefaultTab(String tab) {
        if (tab != null && !tab.trim().isEmpty()) {
            putString(KEY_DEFAULT_TAB, tab.trim().toLowerCase(Locale.US));
        }
    }

    public static String getHiddenTabsCsv() {
        return getString(KEY_HIDDEN_TABS, "");
    }

    public static void setHiddenTabsCsv(String csv) {
        putString(KEY_HIDDEN_TABS, csv == null ? "" : csv.trim());
    }

    public static int getConsciousLimitMinutes() {
        return Math.max(5, Math.min(240, getInt(KEY_CONSCIOUS_LIMIT_MIN, 30)));
    }

    public static void setConsciousLimitMinutes(int mins) {
        putInt(KEY_CONSCIOUS_LIMIT_MIN, Math.max(5, Math.min(240, mins)));
    }

    public static int getNightDimmerAlpha() {
        return Math.max(0, Math.min(180, getInt(KEY_NIGHT_DIMMER_ALPHA, 75)));
    }

    public static void setNightDimmerAlpha(int alpha) {
        putInt(KEY_NIGHT_DIMMER_ALPHA, Math.max(0, Math.min(180, alpha)));
    }

    public static String getNotificationGroupMode() {
        return getString(KEY_NOTIF_GROUP_MODE, "account");
    }

    public static void setNotificationGroupMode(String mode) {
        if ("account".equals(mode) || "unified".equals(mode)) {
            putString(KEY_NOTIF_GROUP_MODE, mode);
        }
    }

    public static String getMobileConfigOverridesJson() {
        return getString(KEY_MC_OVERRIDES_JSON, "{}");
    }

    public static boolean setMobileConfigOverridesJson(String json) {
        String clean = json == null ? "{}" : json.trim();
        if (clean.length() > MAX_STRING_LEN) {
            return false;
        }
        try {
            new JSONObject(clean);
        } catch (Throwable ignored) {
            return false;
        }
        putString(KEY_MC_OVERRIDES_JSON, clean);
        InstagramMediaAndCreationHelpers.reloadMobileConfigOverrides();
        return true;
    }

    public static int getAppLockGraceSeconds() {
        return Math.max(0, Math.min(3600, getInt(KEY_APP_LOCK_GRACE_SEC, 60)));
    }

    public static void setAppLockGraceSeconds(int seconds) {
        putInt(KEY_APP_LOCK_GRACE_SEC, Math.max(0, Math.min(3600, seconds)));
    }

    public static boolean isAppLockSecureShieldEnabled() {
        return getBool(KEY_APP_LOCK_SECURE_SHIELD, true);
    }

    public static void setAppLockSecureShieldEnabled(boolean enabled) {
        putBool(KEY_APP_LOCK_SECURE_SHIELD, enabled);
        if (enabled && isFeatureEnabled(InstagramPatchFeature.APP_BIOMETRIC_LOCK)) {
            putBool(InstagramPatchFeature.ALLOW_SCREENSHOTS.prefKey, false);
        }
    }

    // ── Sensitive Proxy Settings (NEVER exported/imported via JSON) ────────────

    public static String getProxyType() {
        return getString(KEY_PROXY_TYPE, "HTTP");
    }

    public static String getProxyHost() {
        return getString(KEY_PROXY_HOST, "");
    }

    public static int getProxyPort() {
        return getInt(KEY_PROXY_PORT, 0);
    }

    public static boolean isValidProxyHost(String host) {
        if (host == null || host.isEmpty() || host.length() > 120) return false;
        for (int i = 0; i < host.length(); i++) {
            char c = host.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '.' || c == '-' || c == ':';
            if (!ok) return false;
        }
        if (host.startsWith("-") || host.endsWith("-") || host.startsWith(".") || host.endsWith(".")) {
            return false;
        }
        return true;
    }

    public static boolean setProxyConfig(String type, String host, int port) {
        String normType = "SOCKS5".equalsIgnoreCase(type) ? "SOCKS5" : "HTTP";
        String cleanHost = host == null ? "" : host.trim();
        if (cleanHost.isEmpty()) {
            putString(KEY_PROXY_TYPE, normType);
            putString(KEY_PROXY_HOST, "");
            putInt(KEY_PROXY_PORT, 0);
            return true;
        }
        if (!isValidProxyHost(cleanHost) || port < 1 || port > 65535) {
            return false;
        }
        putString(KEY_PROXY_TYPE, normType);
        putString(KEY_PROXY_HOST, cleanHost);
        putInt(KEY_PROXY_PORT, port);
        return true;
    }

    // ── Local Persisted Follower Snapshot Vault (Zero External Export) ────────

    public static String getFollowerBaselineJson() {
        return getString(KEY_FOLLOWER_BASELINE_JSON, "[]");
    }

    public static void setFollowerBaselineJson(String json) {
        if (json == null || json.length() > MAX_LOCAL_VAULT_CHARS) {
            return;
        }
        putString(KEY_FOLLOWER_BASELINE_JSON, json);
    }

    public static String getFollowerUnfollowersJson() {
        return getString(KEY_FOLLOWER_UNFOLLOWERS_JSON, "[]");
    }

    public static void setFollowerUnfollowersJson(String json) {
        if (json == null || json.length() > MAX_LOCAL_VAULT_CHARS) {
            return;
        }
        putString(KEY_FOLLOWER_UNFOLLOWERS_JSON, json);
    }

    // ── Allowlisted, Secret-Redacted, Atomic JSON Backup & Restore ─────────────

    public static String exportJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("schema", BACKUP_SCHEMA);
            root.put("version", BACKUP_VERSION);

            JSONObject settings = new JSONObject();
            settings.put(KEY_LANGUAGE, getLanguage());
            settings.put(KEY_SHOW_FLOATING_PILL, isFloatingPillVisible());
            settings.put(KEY_CUSTOM_SHARE_DOMAIN, getCustomShareDomain());
            settings.put(KEY_CUSTOM_HOME_HEADER, getCustomHomeHeader());
            settings.put(KEY_ACCENT_COLOR_HEX, getAccentHex());
            settings.put(KEY_DEFAULT_TAB, getDefaultTab());
            settings.put(KEY_HIDDEN_TABS, getHiddenTabsCsv());
            settings.put(KEY_CONSCIOUS_LIMIT_MIN, getConsciousLimitMinutes());
            settings.put(KEY_NIGHT_DIMMER_ALPHA, getNightDimmerAlpha());
            settings.put(KEY_NOTIF_GROUP_MODE, getNotificationGroupMode());

            for (InstagramPatchFeature f : InstagramPatchFeature.values()) {
                if (f.prefKey != null && f != InstagramPatchFeature.APP_BIOMETRIC_LOCK) {
                    settings.put(f.prefKey, isFeatureEnabled(f));
                }
            }
            root.put("settings", settings);
            return root.toString(2);
        } catch (Throwable t) {
            InstagramLogger.error("exportJson failed", t);
            return "{}";
        }
    }

    /**
     * Validates the entire payload before mutating any state (atomic all-or-nothing import).
     * Never imports sensitive secrets, Master Pause, App Lock state, or raw MobileConfig overrides.
     */
    public static boolean importJson(String rawJson) {
        if (rawJson == null || rawJson.length() > MAX_BACKUP_CHARS) {
            return false;
        }
        String trimmed = rawJson.trim();
        if (trimmed.isEmpty() || !trimmed.startsWith("{")) {
            return false;
        }
        try {
            JSONObject root = new JSONObject(trimmed);
            if (!BACKUP_SCHEMA.equals(root.optString("schema", ""))) {
                return false;
            }
            int ver = root.optInt("version", -1);
            if (ver != BACKUP_VERSION) {
                return false;
            }
            JSONObject settings = root.optJSONObject("settings");
            if (settings == null) {
                return false;
            }

            Map<String, Boolean> stagedBools = new HashMap<>();
            Map<String, Integer> stagedInts = new HashMap<>();
            Map<String, String> stagedStrings = new HashMap<>();

            Iterator<String> keys = settings.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if (k == null || k.startsWith("ig_sensitive_")
                        || k.startsWith("ig_local_")
                        || KEY_MASTER_PAUSE.equals(k)
                        || KEY_MC_OVERRIDES_JSON.equals(k)
                        || KEY_APP_LOCK_SECURE_SHIELD.equals(k)
                        || KEY_APP_LOCK_ALLOW_BIOMETRICS.equals(k)
                        || InstagramPatchFeature.APP_BIOMETRIC_LOCK.prefKey.equals(k)) {
                    continue;
                }
                Object val = settings.opt(k);
                if (val == null || val == JSONObject.NULL) {
                    continue;
                }
                if (ALLOWED_IMPORT_BOOLS.contains(k) && val instanceof Boolean) {
                    stagedBools.put(k, (Boolean) val);
                } else if (ALLOWED_IMPORT_INTS.contains(k) && val instanceof Number) {
                    long lv = ((Number) val).longValue();
                    if (lv < Integer.MIN_VALUE || lv > Integer.MAX_VALUE) {
                        return false;
                    }
                    stagedInts.put(k, (int) lv);
                } else if (ALLOWED_IMPORT_STRINGS.contains(k) && val instanceof String) {
                    String s = (String) val;
                    if (s.length() > MAX_STRING_LEN) {
                        return false;
                    }
                    if (!validateImportString(k, s)) {
                        return false;
                    }
                    stagedStrings.put(k, s);
                }
            }

            // Commit staged values atomically
            for (Map.Entry<String, Boolean> e : stagedBools.entrySet()) {
                if (KEY_SHOW_FLOATING_PILL.equals(e.getKey())) {
                    setFloatingPillVisible(e.getValue());
                } else {
                    InstagramPatchFeature matched = findByPrefKey(e.getKey());
                    if (matched != null) {
                        setFeatureEnabled(matched, e.getValue());
                    }
                }
            }
            for (Map.Entry<String, Integer> e : stagedInts.entrySet()) {
                String k = e.getKey();
                int v = e.getValue();
                if (KEY_CONSCIOUS_LIMIT_MIN.equals(k)) {
                    setConsciousLimitMinutes(v);
                } else if (KEY_NIGHT_DIMMER_ALPHA.equals(k)) {
                    setNightDimmerAlpha(v);
                }
            }
            for (Map.Entry<String, String> e : stagedStrings.entrySet()) {
                String k = e.getKey();
                String s = e.getValue();
                if (KEY_LANGUAGE.equals(k)) {
                    String nl = app.zaxor.aurora.AuroraI18n.normalizeMode(s);
                    setLanguage(nl);
                    app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(nl);
                    if (appContext != null) {
                        app.zaxor.aurora.AuroraConfig.setLanguageMode(appContext, nl);
                    }
                } else if (KEY_CUSTOM_SHARE_DOMAIN.equals(k)) {
                    setCustomShareDomain(s);
                } else if (KEY_CUSTOM_HOME_HEADER.equals(k)) {
                    setCustomHomeHeader(s);
                } else if (KEY_ACCENT_COLOR_HEX.equals(k)) {
                    setAccentHex(s);
                } else if (KEY_DEFAULT_TAB.equals(k)) {
                    setDefaultTab(s);
                } else if (KEY_HIDDEN_TABS.equals(k)) {
                    setHiddenTabsCsv(s);
                } else if (KEY_NOTIF_GROUP_MODE.equals(k)) {
                    setNotificationGroupMode(s);
                }
            }
            return true;
        } catch (Throwable t) {
            InstagramLogger.error("importJson rejected", t);
            return false;
        }
    }

    private static boolean validateImportString(String key, String s) {
        if (KEY_LANGUAGE.equals(key)) {
            return app.zaxor.aurora.AuroraI18n.isSupportedMode(s);
        }
        if (KEY_CUSTOM_SHARE_DOMAIN.equals(key)) {
            String c = s.trim().toLowerCase(Locale.US);
            if (c.startsWith("https://")) c = c.substring(8);
            else if (c.startsWith("http://")) c = c.substring(7);
            int sl = c.indexOf('/');
            if (sl >= 0) c = c.substring(0, sl);
            return !c.isEmpty() && c.length() <= 120 && c.matches("^[a-z0-9.-]+\\.[a-z]{2,}$");
        }
        if (KEY_ACCENT_COLOR_HEX.equals(key)) {
            String c = s.trim().toUpperCase(Locale.US);
            if (!c.startsWith("#")) c = "#" + c;
            return c.matches("^#[0-9A-F]{6}$");
        }
        if (KEY_NOTIF_GROUP_MODE.equals(key)) {
            return "account".equals(s) || "unified".equals(s);
        }
        return true;
    }

    private static InstagramPatchFeature findByPrefKey(String prefKey) {
        for (InstagramPatchFeature f : InstagramPatchFeature.values()) {
            if (prefKey.equals(f.prefKey)) {
                return f;
            }
        }
        return null;
    }

    public static boolean resetAllToDefaults() {
        if (isFocusLockActive()) {
            return false;
        }
        for (InstagramPatchFeature f : InstagramPatchFeature.values()) {
            if (f.prefKey != null && f != InstagramPatchFeature.APP_BIOMETRIC_LOCK) {
                putBool(f.prefKey, f.defaultEnabled);
            }
        }
        if (!isAppLockEnforced()) {
            putBool(KEY_MASTER_PAUSE, false);
        }
        putBool(KEY_SHOW_FLOATING_PILL, true);
        putString(KEY_LANGUAGE, buildDefaultLanguage);
        putString(KEY_CUSTOM_SHARE_DOMAIN, "kkinstagram.com");
        putString(KEY_CUSTOM_HOME_HEADER, "Instagram X0R");
        putString(KEY_ACCENT_COLOR_HEX, "#E1306C");
        putString(KEY_DEFAULT_TAB, "feed");
        putString(KEY_HIDDEN_TABS, "");
        putInt(KEY_CONSCIOUS_LIMIT_MIN, 30);
        putInt(KEY_NIGHT_DIMMER_ALPHA, 75);
        putString(KEY_NOTIF_GROUP_MODE, "account");
        putString(KEY_MC_OVERRIDES_JSON, "{}");
        InstagramMediaAndCreationHelpers.reloadMobileConfigOverrides();
        return true;
    }

    // ── Cache-Backed Primitives (Async .apply(), Zero Nulls) ───────────────────

    public static boolean getBool(String key, boolean def) {
        hydrateIfNeeded();
        Boolean cached = BOOL_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        SharedPreferences sp = prefs;
        boolean val = sp != null ? sp.getBoolean(key, def) : def;
        BOOL_CACHE.put(key, val);
        return val;
    }

    public static void putBool(String key, boolean val) {
        if (key == null) {
            return;
        }
        BOOL_CACHE.put(key, val);
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putBoolean(key, val).apply();
        }
    }

    public static String getString(String key, String def) {
        hydrateIfNeeded();
        String cached = STRING_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        SharedPreferences sp = prefs;
        String val = sp != null ? sp.getString(key, def) : def;
        String safe = val != null ? val : (def != null ? def : "");
        STRING_CACHE.put(key, safe);
        return safe;
    }

    public static void putString(String key, String val) {
        if (key == null) {
            return;
        }
        String safe = val != null ? val : "";
        STRING_CACHE.put(key, safe);
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putString(key, safe).apply();
        }
    }

    public static int getInt(String key, int def) {
        hydrateIfNeeded();
        Integer cached = INT_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        SharedPreferences sp = prefs;
        int val = sp != null ? sp.getInt(key, def) : def;
        INT_CACHE.put(key, val);
        return val;
    }

    public static void putInt(String key, int val) {
        if (key == null) {
            return;
        }
        INT_CACHE.put(key, val);
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putInt(key, val).apply();
        }
    }

    public static long getLong(String key, long def) {
        hydrateIfNeeded();
        Long cached = LONG_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        SharedPreferences sp = prefs;
        long val = sp != null ? sp.getLong(key, def) : def;
        LONG_CACHE.put(key, val);
        return val;
    }

    public static void putLong(String key, long val) {
        if (key == null) {
            return;
        }
        LONG_CACHE.put(key, val);
        SharedPreferences sp = prefs;
        if (sp != null) {
            sp.edit().putLong(key, val).apply();
        }
    }

    /**
     * Test-only state reset helper (package-private).
     */
    static void resetForTests() {
        APPLIED_FEATURES.clear();
        BOOL_CACHE.clear();
        STRING_CACHE.clear();
        INT_CACHE.clear();
        LONG_CACHE.clear();
        buildDefaultLanguage = "auto";
        prefs = null;
        cacheHydrated = false;
        lastUnlockedElapsedMs = -1L;
        backgroundedAtElapsedMs = -1L;
        failedPinAttempts = 0;
        pinLockoutUntilElapsedMs = 0L;
        STAT_ADS_BLOCKED.set(0L);
        STAT_TRACKERS_BLOCKED.set(0L);
        STAT_GHOST_BLOCKED.set(0L);
        STAT_LINKS_CLEANED.set(0L);
        STAT_MEDIA_SAVED.set(0L);
    }
}
