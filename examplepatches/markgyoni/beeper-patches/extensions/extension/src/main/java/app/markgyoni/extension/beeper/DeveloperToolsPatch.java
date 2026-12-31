package app.markgyoni.extension.beeper;

import app.markgyoni.extension.beeper.settings.Settings;

/** The "Developer tools" patch calls this from the app code. */
@SuppressWarnings("unused")
public final class DeveloperToolsPatch {
    /** Must be the same as SETTING_KEY in DeveloperToolsPatch.kt. */
    private static final String SETTING_KEY = "show_developer_tools";

    private DeveloperToolsPatch() {
    }

    /** @return true (as a Boolean) when the setting is on, else what the app decided. */
    public static Object isEnabled(Object original) {
        return Settings.isEnabled(SETTING_KEY) ? Boolean.TRUE : original;
    }
}
