package app.hagiahaya.extension.pepper;

import android.app.Activity;
import android.view.Menu;

import app.hagiahaya.extension.pepper.settings.Settings;

import app.hagiahaya.extension.shared.Logger;

/**
 * Shows the debug menu of the developers of Pepper on the home screen. Its items and their
 * actions are still in the app, but the release build no longer adds the menu.
 */
@SuppressWarnings("unused")
public final class EnableDebugMenuPatch {

    private static final String DEBUG_MENU = "activity_main_debug";

    /**
     * Injection point. Called when the home screen creates its options menu.
     */
    public static void addDebugMenu(Activity activity, Menu menu) {
        try {
            if (!Settings.isEnabled(Settings.DEBUG_MENU)) {
                return;
            }
            final int menuId = activity.getResources().getIdentifier(DEBUG_MENU, "menu", activity.getPackageName());
            if (menuId != 0) {
                activity.getMenuInflater().inflate(menuId, menu);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "addDebugMenu failure", ex);
        }
    }
}
