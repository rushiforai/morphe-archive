package app.tweakbox.extension.reddit;

import android.util.Log;

/** Hook of the update prompt patch: whether Reddit may open Google Play's update page. */
@SuppressWarnings("unused")
public final class AppUpdates {
    private AppUpdates() {}

    /** Called before Reddit reads Google Play's update answer. True keeps the update page closed. */
    public static boolean hidesPrompt() {
        try {
            return ExtraFeatures.read(ExtraFeatures.HIDE_UPDATE_PROMPT);
        } catch (RuntimeException | LinkageError unavailable) {
            Log.w("Tweakbox", "Could not read the update prompt setting", unavailable);
            return false;
        }
    }
}
