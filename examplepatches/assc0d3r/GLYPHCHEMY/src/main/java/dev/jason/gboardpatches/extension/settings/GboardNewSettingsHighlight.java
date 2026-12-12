package dev.jason.gboardpatches.extension.settings;

/**
 * Runtime for Restart Indicator Counter & Teal Highlight Dots.
 * Tracks auto-restart on all trackable settings rows and adds teal highlight dots
 * to indicate new/changed settings after restart.
 */
public final class GboardNewSettingsHighlight {
    private static final String TAG = "GboardNewSettingsHighlight";

    private GboardNewSettingsHighlight() {
    }

    /**
     * Whether a settings row should be tracked for restart indicator purposes.
     *
     * @param rowKey The settings row key
     * @return true if the row should be tracked
     */
    public static boolean isTrackableRow(String rowKey) {
        // The restart indicator is controlled by Morphe settings
        // When enabled, all trackable rows are monitored for restart
        return false;
    }

    /**
     * Whether teal highlight dots should be shown for new/changed settings.
     *
     * @param settingKey The settings key
     * @return true if teal highlight dots should be shown
     */
    public static boolean shouldShowTealHighlight(String settingKey) {
        return false;
    }
}
