// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchesSettings.java
// Java / Android API 26+ / Data-driven SharedPreferences-backed runtime toggle store

package io.github.ryuuseiakira.locket.extension;

import android.content.ContentProvider;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.os.Build;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicIntegerArray;

/**
 * Persists runtime toggle states for Locket Patches in app-private {@link SharedPreferences},
 * driven entirely by the {@link LocketPatchFeature} registry.
 *
 * <p>Applied patches register themselves via {@link #markApplied(String)} during
 * {@code MainApplication.onCreate}, and live Dalvik hooks query {@link #isActive(String)}.
 */
@SuppressWarnings("unused")
public final class LocketPatchesSettings {

    private static final String PREFS_NAME = "locket_patches_prefs";
    private static final String KEY_PAUSED = "lp_paused";
    private static final String KEY_LOG_MODE = "lp_log_mode";

    private static final EnumSet<LocketPatchFeature> APPLIED =
            EnumSet.noneOf(LocketPatchFeature.class);
    private static final Map<LocketPatchOption, String> PATCH_DEFAULTS =
            new EnumMap<>(LocketPatchOption.class);
    private static final AtomicIntegerArray HOOK_HIT_COUNTS =
            new AtomicIntegerArray(LocketPatchFeature.values().length);
    /** Tracks last logged state per feature ordinal (-1 = unseen, 0 = false, 1 = true) for detailed mode. */
    private static final AtomicIntegerArray LAST_HOOK_STATES =
            initLastHookStates(LocketPatchFeature.values().length);

    private static volatile Context appContext;
    private static volatile SharedPreferences cachedPrefs;
    private static volatile boolean pendingRestart;
    private static volatile LocketPatchesLogger.LogMode defaultLogMode = LocketPatchesLogger.LogMode.STANDARD;

    private static AtomicIntegerArray initLastHookStates(int size) {
        AtomicIntegerArray arr = new AtomicIntegerArray(size);
        for (int i = 0; i < size; i++) {
            arr.set(i, -1);
        }
        return arr;
    }

    private LocketPatchesSettings() {
    }

    public static void init(Context context) {
        if (context == null) {
            return;
        }
        Context application = context.getApplicationContext();
        appContext = application != null ? application : context;
        LocketPatchesLogger.init(appContext);
    }

    /**
     * Initializes settings from an early {@link ContentProvider#onCreate()} (such as
     * {@code ReactNativeFirebaseCrashlyticsInitProvider}) that runs before
     * {@code MainApplication.onCreate()}.
     */
    public static void initFromProvider(ContentProvider provider) {
        if (provider == null) {
            return;
        }
        Context ctx = provider.getContext();
        if (ctx != null) {
            init(ctx);
        }
    }

    public static boolean isPendingRestart() {
        return pendingRestart;
    }

    public static void markPendingRestart() {
        pendingRestart = true;
    }

    public static void clearPendingRestart() {
        pendingRestart = false;
    }

    /** Called from {@code MainApplication.onCreate} by each applied Morphe patch. */
    /** Called from {@code MainApplication.onCreate} before {@link #init(Context)} to set the Morphe default log mode. */
    public static void setDefaultLogMode(String modeId) {
        defaultLogMode = LocketPatchesLogger.LogMode.fromId(modeId);
    }

    public static LocketPatchesLogger.LogMode getLogMode() {
        SharedPreferences prefs = preferences();
        if (prefs != null && prefs.contains(KEY_LOG_MODE)) {
            return LocketPatchesLogger.LogMode.fromId(prefs.getString(KEY_LOG_MODE, defaultLogMode.id));
        }
        return defaultLogMode;
    }

    public static void setLogMode(Context context, LocketPatchesLogger.LogMode mode) {
        LocketPatchesLogger.LogMode target = mode != null ? mode : LocketPatchesLogger.LogMode.STANDARD;
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null && !prefs.edit().putString(KEY_LOG_MODE, target.id).commit()) {
            LocketPatchesLogger.warn("Settings", "Failed to persist " + KEY_LOG_MODE + " = " + target.id);
        }
        LocketPatchesLogger.applyMode(target);
    }

    public static void markApplied(String featureId) {
        LocketPatchFeature feature = LocketPatchFeature.fromId(featureId);
        if (feature == null) {
            LocketPatchesLogger.warn("Settings", "Unknown feature id in markApplied: " + featureId);
            return;
        }
        synchronized (APPLIED) {
            APPLIED.add(feature);
        }
        LocketPatchesLogger.debug("Init", "Registered applied patch feature: " + feature.id);
    }

    public static boolean isApplied(LocketPatchFeature feature) {
        if (feature == null) {
            return false;
        }
        synchronized (APPLIED) {
            return APPLIED.contains(feature);
        }
    }

    public static boolean isPaused() {
        SharedPreferences prefs = preferences();
        return prefs != null && prefs.getBoolean(KEY_PAUSED, false);
    }

    public static void setPaused(Context context, boolean paused) {
        setBoolean(context, KEY_PAUSED, paused);
    }

    public static boolean isEnabled(LocketPatchFeature feature) {
        if (feature == null) {
            return false;
        }
        if (!feature.isToggleable()) {
            return true;
        }
        SharedPreferences prefs = preferences();
        return prefs == null ? feature.defaultEnabled : prefs.getBoolean(feature.prefKey, feature.defaultEnabled);
    }

    public static void setEnabled(Context context, LocketPatchFeature feature, boolean enabled) {
        if (feature == null || !feature.isToggleable()) {
            return;
        }
        setBoolean(context, feature.prefKey, enabled);
    }

    /** Effective runtime state for a feature (`false` when master Pause is enabled). */
    public static boolean isActive(LocketPatchFeature feature) {
        if (feature == null) {
            return false;
        }
        boolean active = !isPaused() && isEnabled(feature);
        if (LocketPatchesLogger.isDetailed()) {
            int ord = feature.ordinal();
            int hits = HOOK_HIT_COUNTS.incrementAndGet(ord);
            int stateInt = active ? 1 : 0;
            int prev = LAST_HOOK_STATES.getAndSet(ord, stateInt);
            if (prev == -1) {
                LocketPatchesLogger.debug("Hook", "First live check: " + feature.id + " -> " + active);
            } else if (prev != stateInt) {
                LocketPatchesLogger.debug("Hook", "Live state changed: " + feature.id + " -> " + active + " (hits=" + hits + ")");
            }
        }
        return active;
    }

    /** Formats per-feature live hook invocation counts collected during {@link LocketPatchesLogger.LogMode#DETAILED}. */
    static String buildHookStatsSummary() {
        LocketPatchFeature[] all = LocketPatchFeature.values();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < all.length; i++) {
            int hits = HOOK_HIT_COUNTS.get(i);
            if (hits > 0) {
                sb.append("- ").append(all[i].id).append(": ").append(hits).append(" checks\n");
            }
        }
        return sb.toString().trim();
    }

    /** Called from {@code MainApplication.onCreate} by patches to record Morphe patch-time option defaults. */
    public static void applyPatchDefault(String idEqValue) {
        if (idEqValue == null) {
            return;
        }
        int sep = idEqValue.indexOf('=');
        if (sep <= 0 || sep >= idEqValue.length() - 1) {
            LocketPatchesLogger.warn("Settings", "Malformed applyPatchDefault entry: " + idEqValue);
            return;
        }
        String id = idEqValue.substring(0, sep);
        String rawValue = idEqValue.substring(sep + 1);
        LocketPatchOption option = LocketPatchOption.fromId(id);
        if (option == null) {
            LocketPatchesLogger.warn("Settings", "Unknown option id in applyPatchDefault: " + id);
            return;
        }
        synchronized (PATCH_DEFAULTS) {
            PATCH_DEFAULTS.put(option, rawValue);
        }
        LocketPatchesLogger.debug("Init", "Registered patch default: " + option.id + "=" + rawValue);
    }

    private static String effectiveDefault(LocketPatchOption option) {
        synchronized (PATCH_DEFAULTS) {
            String patchDefault = PATCH_DEFAULTS.get(option);
            if (patchDefault != null && !patchDefault.isEmpty()) {
                return patchDefault;
            }
        }
        return option.defaultValue;
    }

    public static int getOptionInt(LocketPatchOption option) {
        if (option == null) {
            return 0;
        }
        int fallback = parseIntOrDefault(effectiveDefault(option), option.minValue);
        SharedPreferences prefs = preferences();
        if (prefs != null && prefs.contains(option.prefKey)) {
            return option.clampInt(prefs.getInt(option.prefKey, fallback));
        }
        return option.clampInt(fallback);
    }

    public static boolean getOptionBoolean(LocketPatchOption option) {
        if (option == null) {
            return false;
        }
        boolean fallback = "true".equalsIgnoreCase(effectiveDefault(option));
        SharedPreferences prefs = preferences();
        if (prefs != null && prefs.contains(option.prefKey)) {
            return prefs.getBoolean(option.prefKey, fallback);
        }
        return fallback;
    }

    public static String getOptionString(LocketPatchOption option) {
        if (option == null) {
            return "";
        }
        String fallback = effectiveDefault(option);
        SharedPreferences prefs = preferences();
        String raw = (prefs != null && prefs.contains(option.prefKey))
                ? prefs.getString(option.prefKey, fallback)
                : fallback;
        if (raw == null || raw.trim().isEmpty()) {
            return fallback;
        }
        if (option.type == LocketPatchOption.Type.EMOJI_TEXT) {
            try {
                return LocketEmojiParser.toDisplayString(raw);
            } catch (IllegalArgumentException ignored) {
                return fallback;
            }
        }
        return raw;
    }

    public static String formatOptionValue(LocketPatchOption option) {
        if (option == null) {
            return "";
        }
        if (option.isNumeric()) {
            int val = getOptionInt(option);
            if (option.unit.isEmpty()) {
                return Integer.toString(val);
            }
            if ("%".equals(option.unit) || "p".equals(option.unit)) {
                return val + option.unit;
            }
            return val + " " + option.unit;
        }
        if (option.type == LocketPatchOption.Type.BOOL) {
            return getOptionBoolean(option) ? "ON" : "OFF";
        }
        return getOptionString(option);
    }

    public static void setOptionInt(Context context, LocketPatchOption option, int value) {
        if (option == null || !option.isNumeric()) {
            return;
        }
        int clamped = option.clampInt(value);
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null && !prefs.edit().putInt(option.prefKey, clamped).commit()) {
            LocketPatchesLogger.warn("Settings", "Failed to persist " + option.prefKey + " = " + clamped);
        }
        LocketPatchesLogger.info("Settings", "Option " + option.id + " = " + clamped);
    }

    public static void setOptionBoolean(Context context, LocketPatchOption option, boolean value) {
        if (option == null || option.type != LocketPatchOption.Type.BOOL) {
            return;
        }
        setBoolean(context, option.prefKey, value);
    }

    public static void setOptionString(Context context, LocketPatchOption option, String value) {
        if (option == null || option.type != LocketPatchOption.Type.EMOJI_TEXT) {
            return;
        }
        String normalized = LocketEmojiParser.toDisplayString(value);
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null && !prefs.edit().putString(option.prefKey, normalized).commit()) {
            LocketPatchesLogger.warn("Settings", "Failed to persist " + option.prefKey);
        }
        LocketPatchesLogger.info("Settings", "Option " + option.id + " = " + normalized);
    }

    /** Returns {@code true} when the user has overridden [option] away from its effective default. */
    public static boolean isOptionModified(LocketPatchOption option) {
        if (option == null) {
            return false;
        }
        SharedPreferences prefs = preferences();
        if (prefs == null || !prefs.contains(option.prefKey)) {
            return false;
        }
        if (option.isNumeric()) {
            int defVal = option.clampInt(parseIntOrDefault(effectiveDefault(option), option.minValue));
            return getOptionInt(option) != defVal;
        }
        if (option.type == LocketPatchOption.Type.BOOL) {
            boolean defVal = "true".equalsIgnoreCase(effectiveDefault(option));
            return getOptionBoolean(option) != defVal;
        }
        String defRaw = effectiveDefault(option);
        String defDisplay = defRaw;
        if (option.type == LocketPatchOption.Type.EMOJI_TEXT) {
            try {
                defDisplay = LocketEmojiParser.toDisplayString(defRaw);
            } catch (IllegalArgumentException ignored) {
                defDisplay = defRaw;
            }
        }
        return !getOptionString(option).equals(defDisplay);
    }

    /** Restores a single option back to its Morphe patch default (or built-in registry default). */
    public static void resetOptionToDefault(Context context, LocketPatchOption option) {
        if (option == null) {
            return;
        }
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null && prefs.contains(option.prefKey)) {
            if (!prefs.edit().remove(option.prefKey).commit()) {
                LocketPatchesLogger.warn("Settings", "Failed to reset " + option.prefKey);
            }
        }
        LocketPatchesLogger.info("Settings", "Reset option " + option.id + " to default");
    }

    /** Formats a compact one-line summary of all sub-options belonging to [feature]. */
    public static String formatFeatureOptionsSummary(LocketPatchFeature feature) {
        List<LocketPatchOption> options = LocketPatchOption.forFeature(feature);
        if (options.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(64);
        for (int i = 0; i < options.size(); i++) {
            LocketPatchOption opt = options.get(i);
            if (i > 0) {
                sb.append(" · ");
            }
            sb.append(formatCompactOptionToken(opt));
        }
        return sb.toString();
    }

    private static String formatCompactOptionToken(LocketPatchOption option) {
        switch (option) {
            case CAPTIONS_UNCAP_HISTORY:
                return getOptionBoolean(option) ? "Full History" : "Capped History";
            case QUICK_REACTIONS_PIN_ORDER:
                return getOptionBoolean(option) ? "Pinned" : "Smart sort";
            case CATCH_UP_ALWAYS_OPEN:
                return "Always open: " + (getOptionBoolean(option) ? "ON" : "OFF");
            case UNSEND_SKIP_CONFIRMATION:
                return "Skip prompts: " + (getOptionBoolean(option) ? "ON" : "OFF");
            case VIDEO_MAX_SIZE_MIB:
                return "Max " + formatOptionValue(option);
            default:
                return formatOptionValue(option);
        }
    }

    private static int parseIntOrDefault(String raw, int fallback) {
        if (raw == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    /** Called directly by live Dalvik hooks (`invoke-static {v0}, ...->isActive(Ljava/lang/String;)Z`). */
    public static boolean isActive(String featureId) {
        return isActive(LocketPatchFeature.fromId(featureId));
    }

    public static int getAppliedPatchCount() {
        Set<String> groups = new HashSet<>();
        synchronized (APPLIED) {
            for (LocketPatchFeature f : APPLIED) {
                groups.add(f.patchGroup);
            }
        }
        return 1 + groups.size(); // Settings menu + distinct applied patches
    }

    public static String getLocketVersion(Context context) {
        if (context == null) {
            return "unknown";
        }
        try {
            PackageInfo info = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            return info != null && info.versionName != null ? info.versionName : "unknown";
        } catch (Exception ignored) {
            return "unknown";
        }
    }

    public static String buildDebugSummary(Context context) {
        boolean paused = isPaused();
        StringBuilder sb = new StringBuilder();
        sb.append("Locket Patches v").append(BuildConfig.BUNDLE_VERSION).append('\n');
        sb.append("Locket version: ").append(getLocketVersion(context)).append('\n');
        sb.append("Android: ").append(Build.VERSION.RELEASE)
                .append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("Paused: ").append(paused).append('\n');
        sb.append("Log mode: ").append(getLogMode().id).append('\n');
        sb.append("Applied patches (").append(getAppliedPatchCount()).append("):\n");
        sb.append("- Settings menu: ON\n");
        for (LocketPatchFeature feature : LocketPatchFeature.values()) {
            if (!isApplied(feature)) {
                continue;
            }
            boolean enabled = isEnabled(feature);
            sb.append("- ").append(feature.title).append(": ").append(enabled ? "ON" : "OFF");
            if (paused && feature.isToggleable() && enabled) {
                sb.append(" (paused)");
            }
            sb.append('\n');
            List<LocketPatchOption> options = LocketPatchOption.forFeature(feature);
            for (LocketPatchOption opt : options) {
                sb.append("  * ").append(opt.title).append(": ").append(formatOptionValue(opt)).append('\n');
            }
        }
        return sb.toString().trim();
    }

    public static void resetToDefaults(Context context) {
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null && !prefs.edit().clear().commit()) {
            LocketPatchesLogger.warn("Settings", "Failed to persist reset to defaults");
        }
        LocketPatchesLogger.applyMode(getLogMode());
        markPendingRestart();
        LocketPatchesLogger.info("Settings", "Reset all toggles to defaults");
    }

    /**
     * Persists synchronously with {@code commit()} (tiny XML, user-initiated only) so the
     * "Restart Locket" action, which kills the process right after, never drops the last toggle
     * still queued by {@code apply()}.
     */
    private static void setBoolean(Context context, String key, boolean value) {
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null && !prefs.edit().putBoolean(key, value).commit()) {
            LocketPatchesLogger.warn("Settings", "Failed to persist " + key + " = " + value);
        }
        LocketPatchesLogger.info("Settings", "Toggle " + key + " = " + value);
    }

    /**
     * Returns the cached preferences instance: live Dalvik hooks call {@link #isActive(String)} on
     * hot paths (analytics dispatch, share export), so this skips {@code ContextImpl}'s locked
     * name-to-file lookup after the first call.
     */
    private static SharedPreferences preferences() {
        SharedPreferences prefs = cachedPrefs;
        if (prefs != null) {
            return prefs;
        }
        Context context = appContext;
        if (context == null) {
            return null;
        }
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        cachedPrefs = prefs;
        return prefs;
    }
}
