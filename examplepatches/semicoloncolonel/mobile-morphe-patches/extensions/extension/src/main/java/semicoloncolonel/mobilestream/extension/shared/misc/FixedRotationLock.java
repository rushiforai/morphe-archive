package semicoloncolonel.mobilestream.extension.shared.misc;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Surface;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * "Respect rotation lock" for Fandango at Home and Fox One, whose players ask
 * for sensor orientations, which turn the screen with the phone even when
 * auto-rotate is off. RotationLock, used by the other "Respect rotation lock"
 * patches, turns SENSOR into USER, which would put Fox One's full-screen player back to
 * the locked rotation. This class keeps the screen where it is instead.
 *
 * SENSOR_LANDSCAPE and SENSOR_PORTRAIT become USER_LANDSCAPE and
 * USER_PORTRAIT: the screen still turns to the side the app wants, but flips
 * between its two ends only while auto-rotate is on. SENSOR and FULL_SENSOR
 * pass through while auto-rotate is on. While it is off, they become the fixed
 * orientation the screen is in, so the screen stays where it is.
 *
 * The auto-rotate setting is watched while an activity holds a SENSOR or
 * FULL_SENSOR request. Turning auto-rotate off during playback fixes the
 * screen where it is, and turning it back on restores the app's request.
 *
 * Each activity's last request is remembered, and a read returns it while the
 * value actually in effect is the one this class chose for it, so an app that
 * compares the orientation with the value it asked for still finds it.
 */
@SuppressWarnings("unused")
public final class FixedRotationLock {
    /** Activity → {requested, applied}. */
    private static final Map<Activity, int[]> REQUESTS = new WeakHashMap<>();
    private static ContentObserver observer;

    private FixedRotationLock() {
    }

    /** Replaces Activity.setRequestedOrientation(int). */
    public static void setRequestedOrientation(Activity activity, int orientation) {
        int applied = applied(activity, orientation);
        synchronized (REQUESTS) {
            REQUESTS.put(activity, new int[]{orientation, applied});
        }
        if (isSensor(orientation)) watchAutoRotate(activity);
        if (applied != activity.getRequestedOrientation()) {
            activity.setRequestedOrientation(applied);
        }
    }

    /** Replaces Activity.getRequestedOrientation(). */
    public static int getRequestedOrientation(Activity activity) {
        int actual = activity.getRequestedOrientation();
        int[] request;
        synchronized (REQUESTS) {
            request = REQUESTS.get(activity);
        }
        if (request != null && request[1] == actual) return request[0];
        return actual;
    }

    private static int applied(Activity activity, int orientation) {
        switch (orientation) {
            case ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE:
                return ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE;
            case ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT:
                return ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT;
            case ActivityInfo.SCREEN_ORIENTATION_SENSOR:
            case ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR:
                return autoRotate(activity) ? orientation : currentOrientation(activity);
            default:
                return orientation;
        }
    }

    private static boolean isSensor(int orientation) {
        return orientation == ActivityInfo.SCREEN_ORIENTATION_SENSOR
                || orientation == ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR;
    }

    /** The fixed orientation matching the way the screen is turned now. */
    @SuppressWarnings("deprecation")
    private static int currentOrientation(Activity activity) {
        int rotation;
        try {
            rotation = activity.getWindowManager().getDefaultDisplay().getRotation();
        } catch (Throwable t) {
            rotation = Surface.ROTATION_0;
        }
        boolean reversed = rotation == Surface.ROTATION_180 || rotation == Surface.ROTATION_270;
        if (activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {
            return reversed ? ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
                    : ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
        }
        return reversed ? ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT
                : ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
    }

    private static boolean autoRotate(Activity activity) {
        try {
            return Settings.System.getInt(activity.getContentResolver(),
                    Settings.System.ACCELEROMETER_ROTATION, 1) == 1;
        } catch (Throwable t) {
            return true;
        }
    }

    /** Registers one observer for the auto-rotate setting, the first time it is needed. */
    private static void watchAutoRotate(Activity activity) {
        synchronized (REQUESTS) {
            if (observer != null) return;
            observer = new ContentObserver(new Handler(Looper.getMainLooper())) {
                @Override
                public void onChange(boolean selfChange) {
                    reapply();
                }
            };
        }
        try {
            activity.getApplicationContext().getContentResolver().registerContentObserver(
                    Settings.System.getUriFor(Settings.System.ACCELEROMETER_ROTATION), false, observer);
        } catch (Throwable t) {
            synchronized (REQUESTS) {
                observer = null;
            }
        }
    }

    /** Applies each SENSOR or FULL_SENSOR request again after auto-rotate changes. */
    private static void reapply() {
        List<Map.Entry<Activity, int[]>> entries;
        synchronized (REQUESTS) {
            entries = new ArrayList<>(REQUESTS.entrySet());
        }
        for (Map.Entry<Activity, int[]> entry : entries) {
            Activity activity = entry.getKey();
            int[] request = entry.getValue();
            if (activity == null || activity.isFinishing() || !isSensor(request[0])) continue;
            // Only an orientation this class set is replaced; the app may have
            // changed it since through a call that was not routed here.
            if (activity.getRequestedOrientation() != request[1]) continue;
            try {
                int applied = applied(activity, request[0]);
                request[1] = applied;
                if (applied != activity.getRequestedOrientation()) {
                    activity.setRequestedOrientation(applied);
                }
            } catch (Throwable ignored) {
            }
        }
    }
}
