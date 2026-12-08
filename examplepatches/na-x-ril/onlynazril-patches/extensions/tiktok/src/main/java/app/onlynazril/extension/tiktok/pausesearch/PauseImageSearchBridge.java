package app.onlynazril.extension.tiktok.pausesearch;

import app.onlynazril.extension.tiktok.settings.PauseImageSearchSettings;

/**
 * The bytecode guard for the pause-panel image-search item.
 * <p>
 * The patch puts one call at the top of the item manager's list method. When the disable switch is
 * on the bridge answers `true` and the method returns an empty list, so the pause panel has no
 * image-search entry; when it is off the app's own list is built as before.
 * <p>
 * The answer defaults to the switch's own default when the settings cannot be read, so a damaged
 * preferences file leaves the panel as the feature ships it rather than crashing the app inside its
 * list method.
 */
public final class PauseImageSearchBridge {
    private PauseImageSearchBridge() {}

    public static boolean hidden() {
        try {
            return PauseImageSearchSettings.isDisabled();
        } catch (Throwable ignored) {
            return true;
        }
    }
}
