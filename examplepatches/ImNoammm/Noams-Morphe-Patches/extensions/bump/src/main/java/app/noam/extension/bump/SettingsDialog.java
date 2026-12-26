package app.noam.extension.bump;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.view.Window;

/**
 * The same Noam's Patches screen, as a full-screen window over Bump's own activity. Used when Android
 * doesn't know the activity, as in a root install that mounts over the Play copy.
 */
final class SettingsDialog {
    private SettingsDialog() {
    }

    static void show(Activity activity) {
        Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_Light_NoActionBar);
        dialog.setContentView(PatchesMenu.build(dialog.getContext(), dialog::dismiss));
        Window window = dialog.getWindow();
        window.setDecorFitsSystemWindows(false);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        // Bump itself has no public style for this (it's inside its own Compose navigation), so this is a
        // plain platform fade rather than an exact copy of Bump's own push transition.
        window.setWindowAnimations(android.R.style.Animation_Translucent);
        dialog.show();
        NoamSettingsActivity.lightBars(window);
    }
}
