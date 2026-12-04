package app.template.extension.xswipe;

import android.app.Activity;
import android.app.Application;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Choreographer;
import android.view.OrientationEventListener;

import java.lang.ref.WeakReference;

/**
 * "Follow device rotation" (own patch, independent of the swipe and ambient patches).
 *
 * X always enters fullscreen with the same landscape (left side of the screen at the bottom of the phone).
 * When the phone is physically held with the RIGHT side down (rotated clockwise), this makes the viewer enter
 * the reverse landscape instead, so the video is upright for the way the phone is held.
 *
 * While the video stays in fullscreen landscape, flipping the phone 180 degrees (left side down <-> right side
 * down) flips the video with it, in both directions. X pins the landscape it entered with, so the system never
 * flips on its own; this watches the sensor and switches between LANDSCAPE and REVERSE_LANDSCAPE.
 * It only acts while the activity is currently pinned to a landscape orientation, so portrait and every other
 * screen are left alone.
 *
 * The swipe patch calls beforeEnter() right before it triggers fullscreen; it does nothing unless this patch
 * was applied (install() was called). Never throws into the app.
 */
public final class OrientationFollow {
    private OrientationFollow() { }

    private static final String TAG = "XSwipe";

    private static volatile boolean installed;
    private static volatile int degrees = OrientationEventListener.ORIENTATION_UNKNOWN;
    private static OrientationEventListener listener;

    private static WeakReference<Activity> target = new WeakReference<>(null);
    private static long enforceUntil;
    private static boolean enforcing;

    // Live follow: the resumed activity, and a small debounce so a quick wobble does not flip the video.
    private static WeakReference<Activity> current = new WeakReference<>(null);
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static boolean livePending;
    private static final long LIVE_DEBOUNCE_MS = 250;

    /** XApplication.onCreate start. */
    public static void install(Application app) {
        try {
            if (installed) return;
            installed = true;
            listener = new OrientationEventListener(app) {
                @Override public void onOrientationChanged(int o) {
                    degrees = o;
                    scheduleLive();
                }
            };
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityResumed(Activity a) {
                    current = new WeakReference<>(a);
                    try { if (listener != null && listener.canDetectOrientation()) listener.enable(); }
                    catch (Throwable ignored) { }
                }
                @Override public void onActivityPaused(Activity a) {
                    if (current.get() == a) current = new WeakReference<>(null);
                    try { if (listener != null) listener.disable(); } catch (Throwable ignored) { }
                }
                @Override public void onActivityCreated(Activity a, Bundle b) { }
                @Override public void onActivityStarted(Activity a) { }
                @Override public void onActivityStopped(Activity a) { }
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
                @Override public void onActivityDestroyed(Activity a) { }
            });
        } catch (Throwable t) {
            log("install failed: " + t);
        }
    }

    /** True while the phone is held rotated clockwise: the right side of the screen is at the bottom. */
    private static boolean rightSideDown() {
        int d = degrees;
        return d >= 45 && d < 135;
    }

    /** 1 = right side down (reverse landscape), 2 = left side down (landscape), 0 = in between / unknown. */
    private static int zone() {
        int d = degrees;
        if (d >= 60 && d <= 120) return 1;
        if (d >= 240 && d <= 300) return 2;
        return 0;
    }

    private static boolean isLandscapeRequest(int r) {
        return r == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                || r == ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
                || r == ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE
                || r == ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE;
    }

    /** Sensor callback: if the phone is held landscape but the activity is pinned to the other one, fix it (debounced). */
    private static void scheduleLive() {
        try {
            if (!installed || livePending || zone() == 0 || !SwipeSettings.enabled(SwipeSettings.ROTATION)) return;
            Activity a = current.get();
            if (a == null) return;
            int r = a.getRequestedOrientation();
            if (!isLandscapeRequest(r)) return;
            int want = zone() == 1 ? ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
                    : ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
            if (r == want) return;
            livePending = true;
            main.postDelayed(liveApply, LIVE_DEBOUNCE_MS);
        } catch (Throwable t) {
            livePending = false;
        }
    }

    private static final Runnable liveApply = new Runnable() {
        @Override public void run() {
            livePending = false;
            try {
                Activity a = current.get();
                int z = zone();   // re-read: the phone may have moved back during the debounce
                if (a == null || a.isFinishing() || z == 0) return;
                int r = a.getRequestedOrientation();
                if (!isLandscapeRequest(r)) return;   // portrait or unspecified: not fullscreen, leave it alone
                int want = z == 1 ? ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
                        : ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
                if (r == want) return;
                enforceUntil = 0;   // stop the entry enforcement, the live follow decides from here
                log("flip with phone (" + degrees + "): " + (z == 1 ? "reverse landscape" : "landscape"));
                a.setRequestedOrientation(want);
            } catch (Throwable t) {
                log("live follow failed: " + t);
            }
        }
    };

    /** Called by the swipe patch just before the fullscreen (landscape) toggle. */
    static void beforeEnter(Activity a) {
        try {
            if (!installed || a == null || !rightSideDown() || !SwipeSettings.enabled(SwipeSettings.ROTATION)) return;
            log("right side down (" + degrees + "): reverse landscape");
            a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE);
            target = new WeakReference<>(a);
            enforceUntil = SystemClock.uptimeMillis() + 1000;
            if (!enforcing) {
                enforcing = true;
                Choreographer.getInstance().postFrameCallback(frame);
            }
        } catch (Throwable t) {
            log("beforeEnter failed: " + t);
        }
    }

    // X sets its own (normal) landscape a moment after the toggle: keep putting the reverse one back for ~1 s.
    private static final Choreographer.FrameCallback frame = new Choreographer.FrameCallback() {
        @Override public void doFrame(long ns) {
            try {
                Activity a = target.get();
                if (a == null || SystemClock.uptimeMillis() > enforceUntil) { enforcing = false; return; }
                int r = a.getRequestedOrientation();
                if (r == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                        || r == ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE) {
                    a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE);
                }
                Choreographer.getInstance().postFrameCallback(this);
            } catch (Throwable t) {
                enforcing = false;
            }
        }
    };

    private static void log(String m) {
        try { android.util.Log.d(TAG, "orient: " + m); } catch (Throwable ignored) { }
    }
}
