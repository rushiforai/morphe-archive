package app.markgyoni.extension.beeper;

import app.markgyoni.extension.beeper.settings.Settings;

/** The "Hide rating and update popups" patch calls this from the app code. */
@SuppressWarnings("unused")
public final class PopupsPatch {
    /** Must be the same as SETTING_KEY in HidePopupsPatch.kt. */
    private static final String SETTING_KEY = "hide_popups";

    private PopupsPatch() {
    }

    /** @param show true if the app wants to show the popup. */
    public static boolean shouldShow(boolean show) {
        return show && !Settings.isEnabled(SETTING_KEY);
    }
}
