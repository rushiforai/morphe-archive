package app.template.extension.samsungkeyboard.controls;

import android.content.Context;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;

import app.template.extension.hevalcontrols.ui.MountHost;

/**
 * The "Patch settings" entry of Samsung Keyboard's settings pages: an overflow menu item added to
 * HoneyBoardSettingsFragment's options menu. Both hooks sit at the start of the fragment's
 * onCreateOptionsMenu and onOptionsItemSelected and pass the fragment's Context. On a Root Mount
 * install (stock manifest) the screen opens hosted under a stock activity's name (see MountHost);
 * without a host there is no item. Any error leaves the menu as it is.
 */
@SuppressWarnings("unused")
public final class HevalControlsEntry {
    private static final String TAG = "Morphe-SamsungKeyboard";

    private static final String LABEL = "Patch settings";

    /** Menu item id: not a resource id, so it cannot clash with the stock items. */
    private static final int ITEM_ID = 0x5EE70001;

    /** Sorts after the stock items. */
    private static final int ITEM_ORDER = 1000;

    /** Patched in at the start of onCreateOptionsMenu with the fragment's context. */
    public static void addItem(Context context, Menu menu) {
        try {
            if (context == null || menu == null) return;
            if (!MountHost.canOpen(context)) {
                Log.w(TAG, "Patch settings item not added: the screen cannot be opened on this install (Root Mount without a host?)");
                return;
            }
            if (menu.findItem(ITEM_ID) != null) return;
            menu.add(Menu.NONE, ITEM_ID, ITEM_ORDER, LABEL).setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        } catch (Throwable failure) {
            Log.e(TAG, "Patch settings item not added: " + failure.getClass().getName());
        }
    }

    /** Patched in at the start of onOptionsItemSelected: true when the item was ours and is handled. */
    public static boolean handles(Context context, MenuItem item) {
        try {
            if (context == null || item == null || item.getItemId() != ITEM_ID) return false;
            // On top of the current settings activity (MountHost unwraps the fragment's ContextWrapper).
            MountHost.open(context);
            return true;
        } catch (Throwable failure) {
            Log.e(TAG, "Patch settings item not handled: " + failure.getClass().getName());
            return false;
        }
    }

    private HevalControlsEntry() { }
}
