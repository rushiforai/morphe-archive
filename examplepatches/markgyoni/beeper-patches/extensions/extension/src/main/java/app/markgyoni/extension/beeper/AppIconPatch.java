package app.markgyoni.extension.beeper;

import app.markgyoni.extension.beeper.settings.Settings;

/**
 * Unlocks the custom app icons of the Beeper Plus plan.
 * The "App icon" patch calls this from the app code.
 */
@SuppressWarnings("unused")
public final class AppIconPatch {
    /** Must be the same as SETTING_KEY in AppIconPatch.kt. */
    private static final String SETTING_KEY = "custom_app_icon";

    private AppIconPatch() {
    }

    /** @return true when the setting is on, else what the app decided. */
    public static boolean force(boolean original) {
        return Settings.isEnabled(SETTING_KEY) || original;
    }
}