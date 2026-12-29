package app.morphe.extension.newx.settings;

import androidx.annotation.Nullable;

import app.morphe.extension.crimera.logging.LogSanitizer;
import app.morphe.extension.crimera.logging.PikoLogger;
import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.settings.Setting;

/**
 * NewX binding of the shared {@link PikoLogger}: supplies the NewX logging setting as its gate. Morphe's info and exception log methods are unconditional, so
 * NewX code logs through here.
 */
public final class NewXLogger {
    static final String LOGGING_SETTING_ID = "newx.advanced.debug_tools.logging";

    private static final PikoLogger LOGGER = new PikoLogger(
            NewXLogger::isLoggingEnabled,
            () -> false,
            LogSanitizer.withExtraKeys("bounce[_-]?deeplink")
    );
    // Setting objects are stable after freeze with volatile values. Caching the
    // reference skips the registry map lookup on every log-gate check in hot paths.
    private static volatile Setting<?> cachedLoggingSetting;

    private NewXLogger() {
    }

    /** The shared logger instance, handed to the settings host so its diagnostics follow the same gates. */
    static PikoLogger logger() {
        return LOGGER;
    }

    public static boolean isLoggingEnabled() {
        Setting<?> cached = cachedLoggingSetting;
        if (cached instanceof BooleanSetting booleanSetting) {
            try {
                return booleanSetting.get();
            } catch (RuntimeException ignored) {
            }
        }
        boolean enabled = SettingsRegistry.getBooleanOrDefault(LOGGING_SETTING_ID, false);
        Setting<?> resolved = SettingsRegistry.settingOrNull(LOGGING_SETTING_ID);
        if (resolved instanceof BooleanSetting) cachedLoggingSetting = resolved;
        return enabled;
    }

    public static void printInfo(Logger.LogMessage message) {
        LOGGER.printInfo(message);
    }

    public static void printInfo(Logger.LogMessage message, Exception exception) {
        LOGGER.printInfo(message, exception);
    }

    public static void printException(Logger.LogMessage message) {
        LOGGER.printException(message);
    }

    public static void printException(Logger.LogMessage message, Throwable throwable) {
        LOGGER.printException(message, throwable);
    }

    public static void logger(Object value) {
        LOGGER.log(value);
    }

    /**
     * Records download outcome for diagnostics. Device state (missing grant, refused
     * provider, blocked notifications) cannot be reproduced from a verbal report.
     */
    public static void captureDownloadFailure(String detail, @Nullable Throwable throwable) {
        LOGGER.capture("download_failure", detail, throwable);
    }
}
