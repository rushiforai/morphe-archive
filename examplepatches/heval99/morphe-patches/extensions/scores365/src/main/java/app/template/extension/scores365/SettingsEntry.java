package app.template.extension.scores365;

import android.content.Context;
import android.util.Log;

import app.template.extension.hevalcontrols.ui.MountHost;

/**
 * The "Patch settings" row of 365Scores' Settings page. The page's list builder adds one more row
 * (an item with this class's {@link #TITLE} and {@link #ITEM_ID} as its id, which no stock row
 * uses), and the page's row click handler hands a row's id to {@link #handles(Context, int)} first:
 * for this row it opens the Patch settings screen and the stock handler is skipped. Any error
 * leaves the stock behaviour. On a Root Mount install (stock manifest) the screen opens hosted
 * under a stock activity's name (see MountHost); without a host the patch still adds the row and
 * the click does nothing.
 */
@SuppressWarnings("unused")
public final class SettingsEntry {
    private static final String TAG = "Morphe-365Settings";

    /** Row title. */
    public static final String TITLE = "Patch settings";

    /** The row's id: far above every stock row id (the SettingsItemType values are small). */
    public static final int ITEM_ID = 0x5EE7;

    private SettingsEntry() {
    }

    /** Patched in at the start of the row click handler; true when the click was ours (skip the stock code). */
    public static boolean handles(Context context, int itemId) {
        try {
            if (itemId != ITEM_ID) return false;
            if (context == null) return true;
            if (!MountHost.canOpen(context)) {
                Log.w(TAG, "Patch settings not opened: the screen cannot be opened on this install (Root Mount without a host?)");
                return true;
            }
            MountHost.open(context);
            return true;
        } catch (Throwable failure) {
            Log.e(TAG, "Cannot open Patch settings: " + failure.getClass().getName());
            return itemId == ITEM_ID;
        }
    }
}
