package dev.materialtidal.extension.tidal.featureflags;

import android.app.Activity;
import android.content.Intent;
import android.util.Log;

/**
 * Runtime bridge invoked by hooked TIDAL feature-flag clients and Datadog OkHttp interceptors.
 */
@SuppressWarnings("unused")
public final class FeatureFlagsBridge {

    private static final String TAG = "MaterialTidalFlags";

    public static final String FLAG_FLOAT_OUTPUT = "android-player-float-output";
    public static final String FLAG_DEBUG_MENU = "debug-menu";
    public static final String FLAG_EXPORT_LOGS = "export-logs";
    public static final String FLAG_MOBILE_USE_DATADOG = "mobile-use-datadog";

    private FeatureFlagsBridge() {
    }

    /**
     * Returns an override value for managed boolean flags, or {@code null} to let TIDAL evaluate
     * the flag normally.
     */
    public static Boolean getBooleanOverride(String key) {
        if (key == null || !FeatureFlagsConfig.isPatchInstalled()) {
            return null;
        }
        switch (key) {
            case FLAG_FLOAT_OUTPUT:
                return Boolean.valueOf(FeatureFlagsConfig.isFloatOutputEnabled());
            case FLAG_DEBUG_MENU:
                return Boolean.valueOf(FeatureFlagsConfig.isDebugMenuEnabled());
            case FLAG_EXPORT_LOGS:
                return Boolean.valueOf(FeatureFlagsConfig.isExportLogsEnabled());
            case FLAG_MOBILE_USE_DATADOG:
                return FeatureFlagsConfig.isBlockDatadogTelemetryEnabled() ? Boolean.FALSE : null;
            default:
                return null;
        }
    }

    /**
     * Resolves the default value for {@code BooleanFlag.getDefaultValue()}.
     */
    public static boolean resolveBooleanFlagDefault(String key, boolean originalDefault) {
        Boolean override = getBooleanOverride(key);
        return override != null ? override.booleanValue() : originalDefault;
    }

    /**
     * Returns {@code true} when Datadog OkHttp tracing/RUM interceptor overhead should be skipped.
     */
    public static boolean shouldBlockDatadogTraffic() {
        return FeatureFlagsConfig.isPatchInstalled()
                && FeatureFlagsConfig.isBlockDatadogTelemetryEnabled();
    }

    /**
     * Launches TIDAL's built-in Compose {@code DebugMenuActivity}.
     * Parameter is typed as {@link Object} so pure-JVM unit tests can inspect this class without
     * loading Android SDK stubs.
     */
    public static boolean launchDebugMenu(Object activityObj) {
        if (activityObj == null) {
            return false;
        }
        return Launcher.launch(activityObj);
    }

    private static final class Launcher {
        static boolean launch(Object activityObj) {
            if (!(activityObj instanceof Activity)) {
                return false;
            }
            Activity activity = (Activity) activityObj;
            try {
                Intent intent = new Intent();
                intent.setClassName(activity.getPackageName(), "com.tidal.android.debugmenu.DebugMenuActivity");
                activity.startActivity(intent);
                return true;
            } catch (Throwable t) {
                Log.w(TAG, "Failed launching DebugMenuActivity", t);
                return false;
            }
        }
    }
}
