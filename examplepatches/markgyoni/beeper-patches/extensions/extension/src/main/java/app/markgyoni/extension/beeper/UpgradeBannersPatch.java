package app.markgyoni.extension.beeper;

import app.markgyoni.extension.beeper.settings.Settings;

/** The "Hide upgrade banners" patch calls this from the app code. */
@SuppressWarnings("unused")
public final class UpgradeBannersPatch {
    /** Must be the same as SETTING_KEY in HideUpgradeBannersPatch.kt. */
    private static final String SETTING_KEY = "hide_upgrade_banners";

    private UpgradeBannersPatch() {
    }

    /** @return false when the setting is on, else what the app decided. */
    public static boolean shouldShow(boolean original) {
        return original && !Settings.isEnabled(SETTING_KEY);
    }
}
