package app.template.extension.fotmob;

import android.app.Activity;
import android.util.Log;
import android.view.Window;
import android.view.WindowManager;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Keep screen on in matches" (switch fotmob.keep_screen_on_match): while the match page is open the
 * window keeps the screen from turning off. Set each time the match page resumes while the switch is
 * on, and cleared again (only where this class set it) when the switch is off. Called from
 * ActivityHooks.onActivityResumed; any error leaves the screen as it is.
 */
@SuppressWarnings("unused")
public final class KeepScreenOn {
    static final String FEATURE = "fotmob.keep_screen_on_match";
    static final String ACTIVITY = "com.fotmob.android.feature.match.ui.MatchActivity";

    private static final String TAG = "Morphe-FotMob";
    private static final Set<Activity> flagged = Collections.newSetFromMap(new WeakHashMap<Activity, Boolean>());

    private KeepScreenOn() {
    }

    static boolean isMatchActivity(String className) {
        return ACTIVITY.equals(className);
    }

    static void onResumed(Activity activity) {
        try {
            if (activity == null || !isMatchActivity(activity.getClass().getName())) return;
            Window window = activity.getWindow();
            if (window == null) return;
            if (HevalSettings.isEnabled(FEATURE)) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                flagged.add(activity);
            } else if (flagged.remove(activity)) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
        } catch (Throwable failure) {
            Log.w(TAG, "Keep screen on not applied: " + failure.getClass().getName());
        }
    }
}
