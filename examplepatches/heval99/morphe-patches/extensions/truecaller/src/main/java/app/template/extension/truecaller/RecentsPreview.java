package app.template.extension.truecaller;

import android.app.Activity;
import android.app.Application;
import android.os.Build;
import android.os.Bundle;

import java.util.Map;
import java.util.WeakHashMap;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Hide in recent apps": the recent apps screen shows a blank preview of the app's own screens (Android 13 and newer;
 * nothing happens before that). The switch applies the next time a screen is shown or left. Main thread only.
 */
@SuppressWarnings("unused")
public final class RecentsPreview implements Application.ActivityLifecycleCallbacks {
    static final String FEATURE = "truecaller.hide_in_recents";

    /** What each screen was last told; Android keeps it with the screen until told otherwise. */
    private final Map<Activity, Boolean> hidden = new WeakHashMap<>();

    private RecentsPreview() {
    }

    /** From the start of Application.onCreate. */
    public static void install(Application application) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        application.registerActivityLifecycleCallbacks(new RecentsPreview());
    }

    /**
     * Android only needs to hear about a change. A new screen starts out visible, but one that Android {@code restored}
     * (a rotation, or after the app was closed) still has what it was told before.
     */
    static boolean mustTell(Boolean last, boolean hide, boolean restored) {
        return last == null ? hide || restored : last != hide;
    }

    private void update(Activity activity, boolean restored) {
        try {
            boolean hide = HevalSettings.isEnabled(FEATURE);
            if (!mustTell(hidden.get(activity), hide, restored)) return;
            hidden.put(activity, hide);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) activity.setRecentsScreenshotEnabled(!hide);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE, failure);
        }
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle state) {
        update(activity, state != null);
    }

    @Override
    public void onActivityResumed(Activity activity) {
        update(activity, false);
    }

    /** Before Android takes the preview, for a switch changed on this very screen. */
    @Override
    public void onActivityPaused(Activity activity) {
        update(activity, false);
    }

    @Override
    public void onActivityStarted(Activity activity) {
    }

    @Override
    public void onActivityStopped(Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle state) {
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
    }
}
