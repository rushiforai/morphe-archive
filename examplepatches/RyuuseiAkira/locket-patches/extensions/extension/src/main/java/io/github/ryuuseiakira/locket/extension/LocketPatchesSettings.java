// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchesSettings.java
// Java / Android API 26+ / Data-driven SharedPreferences-backed runtime toggle store

package io.github.ryuuseiakira.locket.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.os.Build;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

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

    private static final EnumSet<LocketPatchFeature> APPLIED =
            EnumSet.noneOf(LocketPatchFeature.class);

    private static volatile Context appContext;
    private static volatile boolean pendingRestart;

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
    public static void markApplied(String featureId) {
        LocketPatchFeature feature = LocketPatchFeature.fromId(featureId);
        if (feature == null) {
            LocketPatchesLogger.warn("Settings", "Unknown feature id in markApplied: " + featureId);
            return;
        }
        synchronized (APPLIED) {
            APPLIED.add(feature);
        }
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
        return feature != null && !isPaused() && isEnabled(feature);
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
        }
        return sb.toString().trim();
    }

    public static void resetToDefaults(Context context) {
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null) {
            prefs.edit().clear().apply();
        }
        markPendingRestart();
        LocketPatchesLogger.info("Settings", "Reset all toggles to defaults");
    }

    private static void setBoolean(Context context, String key, boolean value) {
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null) {
            prefs.edit().putBoolean(key, value).apply();
        }
        LocketPatchesLogger.info("Settings", "Toggle " + key + " = " + value);
    }

    private static SharedPreferences preferences() {
        Context context = appContext;
        return context == null
                ? null
                : context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
