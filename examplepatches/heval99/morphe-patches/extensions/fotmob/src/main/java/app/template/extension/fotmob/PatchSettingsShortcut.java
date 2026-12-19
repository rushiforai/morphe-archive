package app.template.extension.fotmob;

import android.app.Activity;
import android.content.res.Resources;
import android.util.Log;
import android.view.View;

import app.template.extension.hevalcontrols.ui.ProfileShortcut;

/**
 * FotMob's main screen has no profile picture, so a long press on the bottom bar's More tab (where
 * the profile and Settings live) opens Patch settings (#264). A tap stays stock; on the More tab the
 * long press replaces the tab's tooltip. Part of the "Patch settings" patch.
 */
@SuppressWarnings("unused")
public final class PatchSettingsShortcut {
    private static final String TAG = "HevalControls";

    /** The More tab's menu item id; the bar gives the tab's view the same id. */
    static final String MORE_TAB = "navigation_more";

    /** The bottom bar, and the navigation rail that newer versions show on large screens. */
    static final String[] BARS = {"bottomNavigationView", "navigationRailView"};

    private PatchSettingsShortcut() {
    }

    /** Called from ActivityHooks.onActivityResumed: the bar may rebuild its tab views, so on every resume. */
    static void onResumed(Activity activity) {
        try {
            if (activity == null || !MainTabs.isMainActivity(activity.getClass().getName())) return;
            Resources resources = activity.getResources();
            String pkg = activity.getPackageName();
            for (String name : BARS) {
                int barId = resources.getIdentifier(name, "id", pkg);
                View bar = barId == 0 ? null : activity.findViewById(barId);
                if (bar != null) ProfileShortcut.attach(ProfileShortcut.findByEntryName(bar, MORE_TAB, resources));
            }
        } catch (Throwable failure) {
            Log.e(TAG, "Patch settings shortcut not added: " + failure.getClass().getName());
        }
    }
}
