package app.template.extension.fotmob;

import android.app.Activity;
import android.content.res.Resources;
import android.util.Log;
import android.view.View;

import java.util.Map;
import java.util.WeakHashMap;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Hide social and advertising rows" (switch fotmob.hide_settings_rows): the social and "Advertise
 * with us" rows of FotMob's Settings screen are set GONE each time that screen
 * resumes while the switch is on, and shown again (only the rows hidden here) when it is off. Called
 * from ActivityHooks.onActivityResumed; any error leaves the screen as it is.
 */
@SuppressWarnings("unused")
public final class SettingsRows {
    static final String FEATURE = "fotmob.hide_settings_rows";
    static final String ACTIVITY = "com.fotmob.android.feature.setting.ui.SettingsActivity";
    /** Ids of the stock rows (the roots of the included row layouts), resolved by name. */
    static final String[] ROWS = {"layout_social", "layout_advertise_with_us"};

    private static final String TAG = "Morphe-FotMob";
    private static final Map<View, Boolean> hidden = new WeakHashMap<>();

    private SettingsRows() {
    }

    static boolean isSettingsActivity(String className) {
        return ACTIVITY.equals(className);
    }

    static void onResumed(Activity activity) {
        try {
            if (activity == null || !isSettingsActivity(activity.getClass().getName())) return;
            boolean enabled = HevalSettings.isEnabled(FEATURE);
            Resources resources = activity.getResources();
            for (String name : ROWS) {
                int id = resources.getIdentifier(name, "id", activity.getPackageName());
                View row = id == 0 ? null : activity.findViewById(id);
                if (row == null) continue;
                if (enabled) {
                    if (row.getVisibility() != View.GONE) {
                        row.setVisibility(View.GONE);
                        hidden.put(row, Boolean.TRUE);
                    }
                } else if (hidden.remove(row) != null) {
                    row.setVisibility(View.VISIBLE);
                }
            }
        } catch (Throwable failure) {
            Log.w(TAG, "Settings rows not changed: " + failure.getClass().getName());
        }
    }
}
