package app.morphe.extension.yahoofantasy.patches;

import app.morphe.extension.yahoofantasy.settings.Settings;

@SuppressWarnings("unused")
public final class HideAdsPatch {
    /**
     * @return If this patch was included during patching.
     */
    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    /**
     * Injection point. Called at the start of the app's ad policy.
     *
     * @return True to report ads as disabled.
     */
    public static boolean hideAds() {
        return Settings.HIDE_ADS.get();
    }
}
