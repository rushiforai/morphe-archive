package app.lowmist.extension.telegramx.privacy;

import app.lowmist.extension.telegramx.settings.Settings;

@SuppressWarnings("unused")
public final class HidePhoneNumberPatch {

    /**
     * Telegram X has this feature itself, but the switch is in a menu that only its testers can open. The app saves it
     * as the first bit of a number, so this cannot change in an update.
     */
    private static final int FEATURE_HIDE_PHONE_NUMBER = 1;

    private HidePhoneNumberPatch() {
    }

    /**
     * Injection point. Called before the app checks if one of its hidden features is on.
     *
     * @return If the feature is on, whatever the app saved.
     */
    public static boolean isFeatureForced(int feature) {
        return feature == FEATURE_HIDE_PHONE_NUMBER && Settings.HIDE_PHONE_NUMBER.get();
    }
}
