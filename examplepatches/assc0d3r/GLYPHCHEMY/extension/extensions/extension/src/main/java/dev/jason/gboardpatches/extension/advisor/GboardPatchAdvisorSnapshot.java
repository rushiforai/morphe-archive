package dev.jason.gboardpatches.extension.advisor;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Build;
import android.os.PowerManager;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import dev.jason.gboardpatches.extension.atmention.AtMentionConfig;
import dev.jason.gboardpatches.extension.atmention.AtMentionStore;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Everything a rule may inspect, captured once when the diagnostics screen is built.
 *
 * <p>The snapshot deliberately holds only installed feature markers, an in-memory copy of the
 * settings map, and coarse device flags. It never reads typing text, clipboard items, learned
 * words, or any other user content, and it is not serialized.</p>
 */
public final class GboardPatchAdvisorSnapshot {
    private final Set<String> installedMarkers;
    private final Map<String, Object> preferences;
    private final int sdkInt;
    private final boolean crossWindowBlurEnabled;
    private final boolean rtlLayout;
    private final boolean powerSaveMode;

    public GboardPatchAdvisorSnapshot(Set<String> installedMarkers,
            Map<String, Object> preferences,
            int sdkInt,
            boolean crossWindowBlurEnabled,
            boolean rtlLayout,
            boolean powerSaveMode) {
        this.installedMarkers = Collections.unmodifiableSet(
                installedMarkers == null
                        ? new LinkedHashSet<String>()
                        : new LinkedHashSet<String>(installedMarkers));
        this.preferences = Collections.unmodifiableMap(
                preferences == null
                        ? new LinkedHashMap<String, Object>()
                        : new LinkedHashMap<String, Object>(preferences));
        this.sdkInt = sdkInt;
        this.crossWindowBlurEnabled = crossWindowBlurEnabled;
        this.rtlLayout = rtlLayout;
        this.powerSaveMode = powerSaveMode;
    }

    public static GboardPatchAdvisorSnapshot capture(Context context) {
        Context ctx = context == null ? null : context.getApplicationContext();
        if (ctx == null) {
            ctx = context;
        }
        if (ctx == null) {
            return new GboardPatchAdvisorSnapshot(null, null, 0, false, false, false);
        }

        Map<String, Object> values = new LinkedHashMap<String, Object>();
        try {
            SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(ctx);
            if (preferences != null) {
                values.putAll(preferences.getAll());
            }
        } catch (Throwable ignored) {
            // A locked device or a missing store yields an empty map and rules fail closed.
        }
        try {
            values.put(AtMentionStore.PREF_KEY_ENABLED, AtMentionStore.isEnabled(ctx));
        } catch (Throwable ignored) {
            // Keep the stored value when the at-mention runtime cannot be queried.
        }

        Set<String> markers = new LinkedHashSet<String>();
        addMarker(ctx, markers, GboardPatchesFeatureAvailability.FEATURE_AMOLED_DARK);
        addMarker(ctx, markers, GboardPatchesFeatureAvailability.FEATURE_BACKUP_RESTORE);
        addMarker(ctx, markers, GboardPatchesFeatureAvailability.FEATURE_CLIPBOARD_ENHANCEMENTS);
        addMarker(ctx, markers, GboardPatchesFeatureAvailability.FEATURE_CURSOR_TRACKPAD);
        addMarker(ctx, markers, GboardPatchesFeatureAvailability.FEATURE_CUSTOM_KEY_SOUNDS);
        addMarker(ctx, markers, GboardPatchesFeatureAvailability.FEATURE_CUSTOM_SYMBOLS);
        addMarker(ctx, markers, GboardPatchesFeatureAvailability.FEATURE_DEVELOPER_OPTIONS);
        addMarker(ctx, markers, GboardPatchesFeatureAvailability.FEATURE_FROSTED_GLASS);
        addMarker(ctx, markers, GboardPatchesFeatureAvailability.FEATURE_KEY_PRESS_EFFECTS);
        addMarker(ctx, markers, GboardPatchesFeatureAvailability.FEATURE_LONG_PRESS_QUICK_ACTIONS);
        addMarker(ctx, markers, GboardPatchesFeatureAvailability.FEATURE_PATCH_ADVISOR);
        addMarker(ctx, markers, GboardPatchesFeatureAvailability.FEATURE_SAMSUNG_SPACEBAR_GESTURES);
        addMarker(ctx, markers, GboardPatchesFeatureAvailability.FEATURE_SHIFT_FORWARD_DELETE);
        try {
            if (AtMentionConfig.FEATURE_AT_MENTION_SUGGESTIONS) {
                markers.add(GboardPatchAdvisorSnapshot.FEATURE_AT_MENTION);
            }
        } catch (Throwable ignored) {
            // The class always exists in this extension, but a failed read must not crash settings.
        }

        return new GboardPatchAdvisorSnapshot(
                markers,
                values,
                Build.VERSION.SDK_INT,
                isCrossWindowBlurEnabled(ctx),
                isRtl(ctx),
                isPowerSaveMode(ctx));
    }

    /**
     * The at-mention patch has no manifest marker; its generated config field is the marker.
     * Keeping the key here lets rules and the report use one stable spelling.
     */
    public static final String FEATURE_AT_MENTION =
            "dev.jason.gboardpatches.feature.at_mention";

    private static void addMarker(Context context, Set<String> markers, String marker) {
        try {
            if (GboardPatchesFeatureAvailability.hasFeature(context, marker)) {
                markers.add(marker);
            }
        } catch (Throwable ignored) {
            // Feature detection fails closed.
        }
    }

    private static boolean isCrossWindowBlurEnabled(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return false;
        }
        try {
            Object service = context.getSystemService(Context.WINDOW_SERVICE);
            return service instanceof WindowManager
                    && ((WindowManager) service).isCrossWindowBlurEnabled();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isRtl(Context context) {
        try {
            Configuration configuration = context.getResources().getConfiguration();
            Locale locale = configuration.getLocales().isEmpty()
                    ? Locale.getDefault() : configuration.getLocales().get(0);
            return TextUtils.getLayoutDirectionFromLocale(locale)
                    == View.LAYOUT_DIRECTION_RTL;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isPowerSaveMode(Context context) {
        try {
            Object service = context.getSystemService(Context.POWER_SERVICE);
            return service instanceof PowerManager
                    && ((PowerManager) service).isPowerSaveMode();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public Set<String> getInstalledMarkers() {
        return installedMarkers;
    }

    public boolean hasMarker(String marker) {
        return marker != null && installedMarkers.contains(marker);
    }

    public boolean getBoolean(String key, boolean fallback) {
        Object raw = preferences.get(key);
        if (raw instanceof Boolean) {
            return ((Boolean) raw).booleanValue();
        }
        if (raw instanceof String) {
            String value = (String) raw;
            if ("true".equalsIgnoreCase(value)) {
                return true;
            }
            if ("false".equalsIgnoreCase(value)) {
                return false;
            }
        }
        if (raw instanceof Number) {
            return ((Number) raw).intValue() != 0;
        }
        return fallback;
    }

    public int getInt(String key, int fallback) {
        Object raw = preferences.get(key);
        if (raw instanceof Number) {
            return ((Number) raw).intValue();
        }
        if (raw instanceof String) {
            try {
                return Integer.parseInt((String) raw);
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
        return fallback;
    }

    public String getString(String key, String fallback) {
        Object raw = preferences.get(key);
        return raw instanceof String ? (String) raw : fallback;
    }

    public int getSdkInt() {
        return sdkInt;
    }

    public boolean isCrossWindowBlurEnabled() {
        return crossWindowBlurEnabled;
    }

    public boolean isRtlLayout() {
        return rtlLayout;
    }

    public boolean isPowerSaveMode() {
        return powerSaveMode;
    }

    /** Sorted marker keys for the diagnostics report. */
    public List<String> sortedInstalledMarkers() {
        List<String> sorted = new ArrayList<String>(installedMarkers);
        Collections.sort(sorted);
        return sorted;
    }
}
