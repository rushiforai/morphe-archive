package app.lowmist.extension.telegramx.updates;

import app.lowmist.extension.telegramx.settings.Settings;

@SuppressWarnings("unused")
public final class DisableUpdateChecksPatch {

    private DisableUpdateChecksPatch() {
    }

    /**
     * Injection point.
     */
    public static boolean disableUpdateChecks() {
        return Settings.DISABLE_UPDATE_CHECKS.get();
    }
}
