package app.morphe.extension.newx.featureswitches;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.newx.settings.NewXLogger;

/** Ties Larry's settings to features that X has finished but switched off. */
final class HiddenFeatures {
    private HiddenFeatures() {
    }

    /** Whether the setting for this switch is on. False for every other switch. */
    static boolean isOn(String featureSwitch) {
        String setting = settingFor(featureSwitch);
        if (setting == null) return false;
        try {
            return SettingsRegistry.getBooleanOrDefault(setting, false);
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to read " + setting, exception);
            return false;
        }
    }

    static String settingFor(String featureSwitch) {
        return switch (featureSwitch) {
            case "android_prevent_sleep_reading_enabled" -> "newx.timeline.keep_screen_on";
            case "x_lite_composer_undo_redo_enabled" -> "newx.post_actions_media.composer_undo";
            case "x_lite_profile_sticky_tabs_enabled" -> "newx.navigation.sticky_profile_tabs";
            default -> null;
        };
    }
}
