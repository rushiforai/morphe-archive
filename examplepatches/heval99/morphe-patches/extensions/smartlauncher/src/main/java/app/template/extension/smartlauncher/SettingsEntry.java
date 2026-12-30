package app.template.extension.smartlauncher;

import android.content.Context;
import android.util.Log;

import app.template.extension.hevalcontrols.AppContext;
import app.template.extension.hevalcontrols.ui.MountHost;

/**
 * The "Patch settings" row at the end of Smart Launcher's main settings list. The list builder adds the row when
 * {@link #visible()} says the screen can be opened, and the list's click handler hands every row id to
 * {@link #handles(Context, int)} first. Any error leaves the stock behaviour.
 */
@SuppressWarnings("unused")
public final class SettingsEntry {
    private static final String TAG = "Morphe-SLSettings";

    /** The row's id; the stock ids are all below 1000. */
    public static final int ITEM_ID = 0x5EE7;

    private SettingsEntry() {
    }

    /** Called by the list builder: whether to add the row. */
    public static boolean visible() {
        try {
            Context context = AppContext.currentApplication();
            return context != null && MountHost.canOpen(context);
        } catch (Throwable failure) {
            Log.w(TAG, "Patch settings row left out: " + failure.getClass().getName());
            return false;
        }
    }

    /** Called at the start of the click handler; true when the click was ours (skip the stock code). */
    public static boolean handles(Context context, int itemId) {
        if (itemId != ITEM_ID) return false;
        try {
            if (context != null) MountHost.open(context);
        } catch (Throwable failure) {
            Log.e(TAG, "Cannot open Patch settings: " + failure.getClass().getName());
        }
        return true;
    }
}
