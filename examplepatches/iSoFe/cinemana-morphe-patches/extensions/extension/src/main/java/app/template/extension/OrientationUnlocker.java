package app.template.extension;

import android.app.Activity;
import android.content.pm.ActivityInfo;

@SuppressWarnings("unused")
public final class OrientationUnlocker {
    public static void unlock(Activity activity) {
        try {
            activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR);
        } catch (Exception ignored) {
        }
    }
}
