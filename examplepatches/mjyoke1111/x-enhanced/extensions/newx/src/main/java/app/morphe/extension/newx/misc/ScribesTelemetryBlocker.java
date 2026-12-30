/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.newx.misc;

import app.morphe.extension.crimera.settings.SettingsRegistry;

/**
 * Runtime gate for hard-blocking NewX client scribe telemetry uploads ({@code ScribesWorker.doWork})
 * and periodic flush timers when the "Block telemetry &amp; linger logging" setting is enabled.
 */
@SuppressWarnings("unused")
public final class ScribesTelemetryBlocker {
    static final String BLOCK_TELEMETRY_SETTING = "newx.advanced.block_telemetry";

    private ScribesTelemetryBlocker() {
    }

    /**
     * Returns {@code true} when client scribe uploads and periodic flush jobs should be suppressed.
     * Fails open ({@code false}) if settings are unavailable.
     */
    public static boolean shouldBlockTelemetry() {
        try {
            return SettingsRegistry.getBooleanOrDefault(BLOCK_TELEMETRY_SETTING, false);
        } catch (RuntimeException exception) {
            return false;
        }
    }
}
