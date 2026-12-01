package app.template.extension.xswipe;

import android.app.Activity;
import android.app.Application;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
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

    /** XApplication.onCreate start. */
    public static void install(Application app) {
        try {
            if (installed) return;
            installed = true;
            listener = new OrientationEventListener(app) {
                @Override public void onOrientationChanged(int o) { degrees = o; }
            };
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityResumed(Activity a) {
                    try { if (listener != null && listener.canDetectOrientation()) listener.enable(); }
                    catch (Throwable ignored) { }
                }
                @Override public void onActivityPaused(Activity a) {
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

    /** Called by the swipe patch just before the fullscreen (landscape) toggle. */
    static void beforeEnter(Activity a) {
        try {
            if (!installed || a == null || !rightSideDown()) return;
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
