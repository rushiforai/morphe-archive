package me.toidicakhia.extension.locket.privacy;

import android.app.Activity;
import android.view.WindowManager;

import me.toidicakhia.extension.locket.LocketSettings;

/**
 * Removes Locket's screenshot/recording protection while the Extra switch is
 * on. The main window flag is cleared on every resume, and the React Native
 * modal helper is patched to skip setting FLAG_SECURE while the switch is on.
 */
@SuppressWarnings("unused")
public final class LocketScreenshotPrivacy {

    private LocketScreenshotPrivacy() {
    }

    /** Clears FLAG_SECURE from the activity when the switch is active. */
    public static void apply(Activity activity) {
        if (activity == null) {
            return;
        }
        LocketSettings.init(activity);
        if (!LocketSettings.isScreenshotPrivacyActive()) {
            if (LocketSettings.isScreenshotPrivacyPatchApplied()) {
                // The switch was turned off again: restore the stock
                // protection immediately instead of waiting for a restart.
                activity.getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE,
                        WindowManager.LayoutParams.FLAG_SECURE);
            }
            return;
        }
        activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
    }

    /**
     * Called from ReactModalHostView's stock secure-window check. Returning
     * false lets the modal be captured; when the switch is off, keep the stock
     * behaviour so the app still protects its own dialogs.
     */
    public static boolean shouldSecureModal(Activity activity) {
        if (activity == null) {
            return false;
        }
        LocketSettings.init(activity);
        if (LocketSettings.isScreenshotPrivacyActive()) {
            return false;
        }
        return (activity.getWindow().getAttributes().flags
                & WindowManager.LayoutParams.FLAG_SECURE) != 0;
    }
}
