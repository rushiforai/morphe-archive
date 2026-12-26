package app.morphe.extension.syncforreddit.ui.nav;

import android.content.Context;
import android.content.pm.PackageManager;

import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * Where the two ends of a list of buttons land on the screen, said for each place the list is
 * drawn: the phone's layout, and the side bar where the side bar draws it too.
 */
public final class Ends {
    private Ends() {}

    /** Where the first of a list lands, and where the last does. */
    public static final class Said {
        public final String first;
        public final String last;

        Said(String first, String last) {
            this.first = first;
            this.last = last;
        }
    }

    /**
     * Whether there is a side bar to speak of: tablet mode is on, or would be by default on this
     * screen, or the phone folds open into a screen that has one.
     */
    public static boolean sideBar(Context context) {
        try {
            boolean wide = context.getResources().getConfiguration().smallestScreenWidthDp >= 600;
            boolean folds = android.os.Build.VERSION.SDK_INT >= 30 && context.getPackageManager()
                    .hasSystemFeature(PackageManager.FEATURE_SENSOR_HINGE_ANGLE);
            return t7.z.g("Ends").getBoolean("tablet_mode", wide || folds);
        } catch (Throwable ex) {
            return false;
        }
    }

    /** The two ends where the phone's and the side bar's words can be put together. */
    private static String both(String phone, String side) {
        if (phone.equals(side)) return phone + ", on the phone and the side bar";
        return phone + " on the phone, " + side.toLowerCase() + " on the side bar";
    }

    /** The floating button's list: the button first, then its actions, nearest first. */
    public static Said floatingButton(Context context) {
        boolean row = FloatingBar.actionsInARow()
                || SyncUpSettings.number("sync_up_fab_orientation", 0) != 0;
        // A column stands over the button, so the button is at the foot; a row runs out from
        // the button towards the middle of the screen, so the button is at the right.
        String phoneFirst = row ? "Right" : "Bottom";
        String phoneLast = row ? "Left" : "Top";
        if (!sideBar(context) || !RailButton.chosen()) {
            return new Said(phoneFirst, phoneLast);
        }
        // In the side bar the button is at the foot of its column, or at the head where the
        // column is turned over.
        boolean reversed = "reversed".equals(
                SyncUpSettings.word("sync_up_bar_button_rail_order", "same"));
        String sideFirst = reversed ? "Top" : "Bottom";
        String sideLast = reversed ? "Bottom" : "Top";
        return new Said(both(phoneFirst, sideFirst), both(phoneLast, sideLast));
    }

    /** The bottom bar's list, which the side bar also draws where it copies or adds to it. */
    public static Said bottomBar(Context context) {
        String mode = SyncUpSettings.word(NavButtons.RAIL_MODE, NavButtons.MORE);
        if (!sideBar(context) || NavButtons.OWN.equals(mode)) {
            return new Said("Left", "Right");
        }
        return new Said("Left on the phone, top on the side bar",
                NavButtons.MORE.equals(mode)
                        ? "Right on the phone, then the side bar's own below it"
                        : "Right on the phone, bottom on the side bar");
    }
}
