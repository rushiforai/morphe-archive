package dev.materialtidal.extension.tidal.featureflags;

import dev.materialtidal.extension.tidal.settings.PatchSettingsPrefs;

/**
 * Runtime configuration for the Feature Flags &amp; Telemetry Blocker patch.
 *
 * <p>Patch-time option values are written into {@code isPatchInstalled()} and {@code default*()}
 * via {@code returnEarly(...)}. Public getters consult {@link PatchSettingsPrefs} so users can
 * adjust flags live in Settings &rarr; MaterialTidal &rarr; Developer &amp; Privacy.
 */
@SuppressWarnings("unused")
public final class FeatureFlagsConfig {

    private FeatureFlagsConfig() {
    }

    public static boolean isPatchInstalled() {
        return false;
    }

    public static boolean defaultFloatOutputEnabled() {
        return true;
    }

    public static boolean defaultDebugMenuEnabled() {
        return true;
    }

    public static boolean defaultExportLogsEnabled() {
        return true;
    }

    public static boolean defaultBlockDatadogTelemetry() {
        return true;
    }

    public static boolean isFloatOutputEnabled() {
        return PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_FF_FLOAT_OUTPUT,
                defaultFloatOutputEnabled()
        );
    }

    public static boolean isDebugMenuEnabled() {
        return PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_FF_DEBUG_MENU,
                defaultDebugMenuEnabled()
        );
    }

    public static boolean isExportLogsEnabled() {
        return PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_FF_EXPORT_LOGS,
                defaultExportLogsEnabled()
        );
    }

    public static boolean isBlockDatadogTelemetryEnabled() {
        return PatchSettingsPrefs.getBoolean(
                PatchSettingsPrefs.OPT_FF_BLOCK_DATADOG,
                defaultBlockDatadogTelemetry()
        );
    }
}
