package app.markgyoni.extension.beeper;

import app.markgyoni.extension.beeper.settings.Settings;

/**
 * Unlocks the labels of the Beeper Plus plan.
 * The "Labels" patch calls this from the app code.
 */
@SuppressWarnings("unused")
public final class LabelsPatch {
    /** Must be the same as SETTING_KEY in LabelsPatch.kt. */
    private static final String SETTING_KEY = "labels";

    private LabelsPatch() {
    }

    /** @return true when the setting is on, else what the app decided. */
    public static boolean force(boolean original) {
        return Settings.isEnabled(SETTING_KEY) || original;
    }
}