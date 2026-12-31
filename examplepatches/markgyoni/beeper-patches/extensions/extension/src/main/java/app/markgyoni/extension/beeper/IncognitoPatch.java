package app.markgyoni.extension.beeper;

import app.markgyoni.extension.beeper.settings.Settings;

/**
 * Unlocks the incognito mode of the Beeper Plus plan.
 * The "Incognito" patch calls this from the app code.
 */
@SuppressWarnings("unused")
public final class IncognitoPatch {
    /** Must be the same as SETTING_KEY in IncognitoPatch.kt. */
    private static final String SETTING_KEY = "incognito_mode";

    private IncognitoPatch() {
    }

    /** @return true when the setting is on, else what the app decided. */
    public static boolean force(boolean original) {
        return Settings.isEnabled(SETTING_KEY) || original;
    }
}