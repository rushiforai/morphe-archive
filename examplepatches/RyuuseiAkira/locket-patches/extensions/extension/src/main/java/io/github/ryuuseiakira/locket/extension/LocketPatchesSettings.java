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
    private static final String KEY_VIEWFINDER_ICONS_VISIBLE = "lp_viewfinder_icons_visible";
    private static final String KEY_LAST_CUSTOM_TIMER_SEC = "lp_last_custom_timer_sec";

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
        LocketRemoteConfigStore.init(appContext);
        LocketPatchesLogger.init(appContext);
        LocketUnsentStore.init(appContext);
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
        LocketGridDrawable.refreshAll();
        if (paused) {
            LocketBridgeDispatcher.cancelTimerCountdown();
        }
        LocketWidgetController.rescheduleNow(appContext);
        LocketBridgeDispatcher.pushTimerConfigFromSettings();
    }

    /** Master live visibility toggle for all custom viewfinder overlay icons (grid, timer, etc.). */
    public static boolean isViewfinderIconsVisible() {
        SharedPreferences prefs = preferences();
        return prefs == null || prefs.getBoolean(KEY_VIEWFINDER_ICONS_VISIBLE, true);
    }

    public static void setViewfinderIconsVisible(Context context, boolean visible) {
        setBoolean(context, KEY_VIEWFINDER_ICONS_VISIBLE, visible);
        LocketGridDrawable.refreshAll();
    }

    /** True when at least one patch that renders a viewfinder overlay button is applied. */
    public static boolean hasAnyViewfinderIconFeatureApplied() {
        return isApplied(LocketPatchFeature.CAMERA_GRID_OVERLAY)
                || isApplied(LocketPatchFeature.VOLUME_ZOOM_AND_TIMER);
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
        if (feature == LocketPatchFeature.CAMERA_GRID_OVERLAY) {
            LocketGridDrawable.refreshAll();
        } else if (feature == LocketPatchFeature.WIDGET_CONTROL) {
            LocketWidgetController.rescheduleNow(appContext);
        } else if (feature == LocketPatchFeature.VOLUME_ZOOM_AND_TIMER) {
            LocketBridgeDispatcher.pushTimerConfigFromSettings();
            if (!enabled) {
                LocketBridgeDispatcher.cancelTimerCountdown();
            }
            LocketGridDrawable.refreshAll();
        }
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
            try {
                return option.clampInt(prefs.getInt(option.prefKey, fallback));
            } catch (ClassCastException ignored) {
                // Migrate legacy String-stored options (e.g. CAMERA_SELF_TIMER_SEC upgraded from PRESET_CHOICE).
                String legacy = prefs.getString(option.prefKey, null);
                return option.clampInt(parseIntOrDefault(legacy, fallback));
            }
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
        if (option.type == LocketPatchOption.Type.ZOOM_STOPS_TEXT) {
            try {
                return LocketZoomStopsParser.toEditableString(raw);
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
            if (option == LocketPatchOption.WIDGET_REFRESH_MINUTES && val == 0) {
                return "Manual";
            }
            if (option == LocketPatchOption.CAMERA_SELF_TIMER_SEC) {
                return val <= 0 ? "Off" : (val + " s");
            }
            if (option == LocketPatchOption.ANTI_UNSEND_RETENTION_HOURS) {
                if (val == 0) {
                    return "Never";
                }
                if (val >= 24 && (val % 24) == 0) {
                    int days = val / 24;
                    return days == 1 ? "24h" : (days + "d");
                }
                return val + " h";
            }
            if (option.unit.isEmpty()) {
                return Integer.toString(val);
            }
            if ("%".equals(option.unit) || "p".equals(option.unit) || "×".equals(option.unit)) {
                return val + option.unit;
            }
            return val + " " + option.unit;
        }
        if (option.type == LocketPatchOption.Type.BOOL) {
            return getOptionBoolean(option) ? "ON" : "OFF";
        }
        if (option.type == LocketPatchOption.Type.PRESET_CHOICE) {
            return option.presetLabelFor(getOptionString(option));
        }
        if (option.type == LocketPatchOption.Type.ZOOM_STOPS_TEXT) {
            try {
                return LocketZoomStopsParser.toDisplayString(getOptionString(option));
            } catch (IllegalArgumentException ignored) {
                return LocketZoomStopsParser.toDisplayString(option.defaultValue);
            }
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
        if (prefs != null) {
            SharedPreferences.Editor editor = prefs.edit().putInt(option.prefKey, clamped);
            if (option == LocketPatchOption.CAMERA_SELF_TIMER_SEC
                    && clamped > 0 && clamped != 3 && clamped != 5 && clamped != 10) {
                editor.putInt(KEY_LAST_CUSTOM_TIMER_SEC, clamped);
            }
            if (!editor.commit()) {
                LocketPatchesLogger.warn("Settings", "Failed to persist " + option.prefKey + " = " + clamped);
            }
        }
        LocketPatchesLogger.info("Settings", "Option " + option.id + " = " + clamped);
        if (option == LocketPatchOption.ANTI_UNSEND_RETENTION_HOURS) {
            LocketUnsentStore.pruneNow();
        }
        notifyLiveOptionChanged(option);
    }

    /** Returns the last user-chosen custom non-preset timer duration (1–60 s), or {@code 0} if none. */
    public static int getLastCustomTimerSec() {
        SharedPreferences prefs = preferences();
        if (prefs == null || !prefs.contains(KEY_LAST_CUSTOM_TIMER_SEC)) {
            return 0;
        }
        try {
            int val = prefs.getInt(KEY_LAST_CUSTOM_TIMER_SEC, 0);
            if (val <= 0 || val > 60 || val == 3 || val == 5 || val == 10) {
                return 0;
            }
            return val;
        } catch (ClassCastException ignored) {
            return 0;
        }
    }

    public static void setOptionBoolean(Context context, LocketPatchOption option, boolean value) {
        if (option == null || option.type != LocketPatchOption.Type.BOOL) {
            return;
        }
        setBoolean(context, option.prefKey, value);
        notifyLiveOptionChanged(option);
    }

    public static void setOptionString(Context context, LocketPatchOption option, String value) {
        if (option == null) {
            return;
        }
        String normalized;
        if (option.type == LocketPatchOption.Type.EMOJI_TEXT) {
            normalized = LocketEmojiParser.toDisplayString(value);
        } else if (option.type == LocketPatchOption.Type.PRESET_CHOICE) {
            normalized = resolvePresetValue(option, value);
        } else if (option.type == LocketPatchOption.Type.ZOOM_STOPS_TEXT) {
            normalized = LocketZoomStopsParser.toEditableString(value);
        } else {
            return;
        }
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null && !prefs.edit().putString(option.prefKey, normalized).commit()) {
            LocketPatchesLogger.warn("Settings", "Failed to persist " + option.prefKey);
        }
        LocketPatchesLogger.info("Settings", "Option " + option.id + " = " + normalized);
        if (option == LocketPatchOption.ANTI_UNSEND_MODE) {
            LocketUnsentStore.pruneNow();
        }
        notifyLiveOptionChanged(option);
    }

    private static String resolvePresetValue(LocketPatchOption option, String candidate) {
        if (candidate != null) {
            for (LocketPatchOption.Preset p : option.presets) {
                if (candidate.equals(p.value)) {
                    return p.value;
                }
            }
        }
        return option.defaultValue;
    }

    private static void notifyLiveOptionChanged(LocketPatchOption option) {
        if (option == null || !option.isLive()) {
            return;
        }
        if (option.feature == LocketPatchFeature.CAMERA_GRID_OVERLAY) {
            LocketGridDrawable.refreshAll();
        } else if (option == LocketPatchOption.WIDGET_REFRESH_MINUTES) {
            LocketWidgetController.rescheduleNow(appContext);
        } else if (option == LocketPatchOption.CAMERA_SELF_TIMER_SEC) {
            LocketBridgeDispatcher.pushTimerConfigFromSettings();
            LocketGridDrawable.refreshAll();
        } else if (option == LocketPatchOption.TIMER_QUICK_TOGGLE) {
            LocketGridDrawable.refreshAll();
        }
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
        } else if (option.type == LocketPatchOption.Type.ZOOM_STOPS_TEXT) {
            try {
                defDisplay = LocketZoomStopsParser.toEditableString(defRaw);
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
        if (prefs != null && (prefs.contains(option.prefKey)
                || (option == LocketPatchOption.CAMERA_SELF_TIMER_SEC && prefs.contains(KEY_LAST_CUSTOM_TIMER_SEC)))) {
            SharedPreferences.Editor editor = prefs.edit().remove(option.prefKey);
            if (option == LocketPatchOption.CAMERA_SELF_TIMER_SEC) {
                editor.remove(KEY_LAST_CUSTOM_TIMER_SEC);
            }
            if (!editor.commit()) {
                LocketPatchesLogger.warn("Settings", "Failed to reset " + option.prefKey);
            }
        }
        LocketPatchesLogger.info("Settings", "Reset option " + option.id + " to default");
        notifyLiveOptionChanged(option);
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
            case GRID_STYLE: {
                String style = getOptionString(option);
                if (LocketGridDrawable.STYLE_GRID4.equals(style)) {
                    return "4×4";
                }
                if (LocketGridDrawable.STYLE_GOLDEN.equals(style)) {
                    return "Golden";
                }
                if (LocketGridDrawable.STYLE_CROSSHAIR.equals(style)) {
                    return "Crosshair";
                }
                return "3×3";
            }
            case GRID_QUICK_TOGGLE:
                return getOptionBoolean(option) ? "Quick btn ON" : "Quick btn OFF";
            case ZOOM_TAP_STOPS_LIST:
                return formatOptionValue(option);
            case TIMESTAMPS_24_HOUR:
                return getOptionBoolean(option) ? "24h" : "12h";
            case TIMESTAMPS_ALWAYS_IN_CHAT:
                return getOptionBoolean(option) ? "All chat bubbles" : "Grouped chat";
            case WIDGET_REFRESH_MINUTES: {
                int min = getOptionInt(option);
                return min == 0 ? "Manual only" : ("Every " + min + " min");
            }
            case ANTI_UNSEND_SHOW_BADGE:
                return getOptionBoolean(option) ? "[unsent] badge ON" : "No badge";
            case VOLUME_KEY_ACTION: {
                String mode = getOptionString(option);
                if ("zoom_smooth".equals(mode)) {
                    return "Vol: Smooth ±0.5×";
                }
                if ("shutter".equals(mode)) {
                    return "Vol: Stock shutter";
                }
                if ("system".equals(mode)) {
                    return "Vol: System";
                }
                return "Vol: Zoom stops";
            }
            case CAMERA_SELF_TIMER_SEC: {
                int sec = getOptionInt(option);
                return sec <= 0 ? "Timer OFF" : ("Timer " + sec + "s");
            }
            case TIMER_QUICK_TOGGLE:
                return getOptionBoolean(option) ? "Timer btn ON" : "Timer btn OFF";
            case SILENCE_DAILY_STREAK_REMINDERS:
                return getOptionBoolean(option) ? "Reminders muted" : "Reminders on";
            case SILENCE_ROLLCALL_PROMPTS:
                return getOptionBoolean(option) ? "Rollcall prompts muted" : "Prompts on";
            case HIDE_STREAK_COUNTERS_UI:
                return getOptionBoolean(option) ? "Counters hidden" : "Counters visible";
            case WIDGET_STEALTH_OPEN:
                return getOptionBoolean(option) ? "Stealth open ON" : "Stealth open OFF";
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
        sb.append("Viewfinder icons: ").append(isViewfinderIconsVisible() ? "visible" : "hidden").append('\n');
        sb.append("Log mode: ").append(getLogMode().id).append('\n');
        int rcCount = LocketRemoteConfigStore.getOverrideCount();
        if (rcCount > 0) {
            sb.append("RC overrides: ").append(rcCount).append('\n');
        }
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
        LocketGridDrawable.refreshAll();
        LocketBridgeDispatcher.cancelTimerCountdown();
        LocketWidgetController.rescheduleNow(appContext);
        LocketBridgeDispatcher.pushTimerConfigFromSettings();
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
