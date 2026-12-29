package app.morphe.extension.newx.misc;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.newx.settings.NewXLogger;

/** Decides which extra buttons the composer's toolbar shows. */
public final class ComposerButtons {
    private ComposerButtons() {
    }

    /** Injection point. */
    public static boolean showGrok() {
        return !isHidden("newx.post_actions_media.hide_composer_grok");
    }

    /** Injection point. */
    public static boolean showLive(boolean stock) {
        return stock && !isHidden("newx.post_actions_media.hide_composer_live");
    }

    private static boolean isHidden(String setting) {
        try {
            return SettingsRegistry.getBooleanOrDefault(setting, true);
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to read " + setting, exception);
            return true;
        }
    }
}
