package app.template.extension.sofascore;

import android.util.Log;
import android.view.Menu;
import android.view.View;

import app.template.extension.hevalcontrols.ui.ProfileShortcut;

/**
 * A long press on the profile picture in the main toolbar opens Patch settings (#264); a tap stays
 * stock (the profile screen). Part of the "Patch settings" patch.
 */
@SuppressWarnings("unused")
public final class PatchSettingsShortcut {
    private static final String TAG = "HevalControls";

    /** The toolbar item that shows the profile picture (its action view gets the stock tap action). */
    static final String PROFILE_ITEM = "menu_profile";

    private PatchSettingsShortcut() {
    }

    /**
     * Patched in right after MainActivity.onCreateOptionsMenu inflates the toolbar menu: the action
     * views exist from then on, and the stock code only sets a click listener on this one.
     */
    public static void addToMenu(Menu menu) {
        try {
            View profile = ProfileShortcut.actionView(menu, PROFILE_ITEM);
            if (profile == null) {
                Log.w(TAG, "Patch settings shortcut not added: no profile picture in the toolbar");
                return;
            }
            ProfileShortcut.attach(profile);
        } catch (Throwable failure) {
            Log.e(TAG, "Patch settings shortcut not added: " + failure.getClass().getName());
        }
    }
}
