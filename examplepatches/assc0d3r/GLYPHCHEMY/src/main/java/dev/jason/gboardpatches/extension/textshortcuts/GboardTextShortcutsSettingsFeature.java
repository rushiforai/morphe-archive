package dev.jason.gboardpatches.extension.textshortcuts;

/**
 * Settings feature for Text Shortcuts quick-add return-to-app.
 * Adds finishOnDismiss overload to return to the calling app after adding a text shortcut.
 */
public final class GboardTextShortcutsSettingsFeature {
    private static final String TAG = "GboardTextShortcutsSettingsFeature";

    private GboardTextShortcutsSettingsFeature() {
    }

    /**
     * Whether the text shortcuts settings activity should finish on dismiss,
     * returning to the calling app after adding a shortcut.
     *
     * @return true if the activity should finish on dismiss
     */
    public static boolean finishOnDismiss() {
        // The quick-add return-to-app behavior is controlled by Morphe settings
        return false;
    }
}
