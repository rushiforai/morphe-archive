package twitchster.extension.twitch;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.util.Log;

/**
 * Home in landscape. Twitch's phone app locks its home activity to portrait and frees it only
 * for the full-size player, so the home snaps back to portrait when a landscape stream is
 * minimised. Every Activity.setRequestedOrientation call in Twitch's code comes here (see the
 * patch), and a portrait lock of the home activity becomes "follow the system's auto-rotate".
 * Landscape requests, such as the player's fullscreen button, pass unchanged.
 *
 * Derived from ReTwitch's HomeOrientation (GPLv3, see NOTICE), reduced to its auto-rotate mode.
 */
@SuppressWarnings("unused")
public final class HomeOrientation {

    private HomeOrientation() {
    }

    /** Injection point: replaces Activity.setRequestedOrientation(int). */
    public static void request(Activity activity, int requested) {
        int result = requested;
        try {
            if (Tweaks.homeLandscape && Settings.on(Settings.HOME_LANDSCAPE) && isHome(activity) && isPortraitLock(requested)) {
                result = ActivityInfo.SCREEN_ORIENTATION_USER;
            }
        } catch (Throwable t) {
            Log.w(Tweaks.TAG, "orientation mapping failed", t);
        }
        activity.setRequestedOrientation(result);
    }

    /** Frees a portrait lock the home activity already has, such as one from its manifest entry. */
    static void release(Activity activity) {
        if (Settings.on(Settings.HOME_LANDSCAPE) && isHome(activity) && isPortraitLock(activity.getRequestedOrientation())) {
            activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_USER);
        }
    }

    /** ViewerLandingActivity in current versions, LandingActivity in older ones. */
    private static boolean isHome(Activity activity) {
        return activity.getClass().getName().endsWith("LandingActivity");
    }

    private static boolean isPortraitLock(int requested) {
        return requested == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                || requested == ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                || requested == ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT
                || requested == ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT;
    }
}
