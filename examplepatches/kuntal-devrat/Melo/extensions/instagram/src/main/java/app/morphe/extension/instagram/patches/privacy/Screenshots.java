package app.morphe.extension.instagram.patches.privacy;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Window;

import java.lang.ref.WeakReference;

import app.morphe.extension.instagram.patches.dm.InboxLock;
import app.morphe.extension.instagram.utils.Pref;

/**
 * Instagram marks its windows secure, which blocks screenshots and screen recording of the whole
 * app. The flag is applied from several places (window helper, fragments, story viewer) rather
 * than one, so instead of patching every setter the resumed window is swept clean.
 * ponytail: 250ms sweep instead of hooking every setFlags call site. A shot taken in the quarter
 * second after a screen re-marks itself secure can still come out black; hooking the remaining
 * setters is the upgrade path.
 */
public final class Screenshots {
    private static final int FLAG_SECURE = 0x2000;
    private static final long SWEEP_MS = 250;
    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    private static WeakReference<Activity> resumed = new WeakReference<>(null);

    private static final Runnable SWEEP = new Runnable() {
        @Override
        public void run() {
            Activity activity = resumed.get();
            if (activity == null || !Pref.disableScreenshotDetection()) return;
            // Inbox lock keeps a locked inbox out of the recents snapshot with this flag on
            // Android 12 and older; that one is intentional.
            if (InboxLock.hidesFromRecents(activity)) {
                HANDLER.postDelayed(this, SWEEP_MS);
                return;
            }
            Window window = activity.getWindow();
            if (window != null && (window.getAttributes().flags & FLAG_SECURE) != 0) {
                window.clearFlags(FLAG_SECURE);
            }
            HANDLER.postDelayed(this, SWEEP_MS);
        }
    };

    public static void init(Application application) {
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity activity, Bundle saved) {}

            @Override public void onActivityStarted(Activity activity) {}

            @Override public void onActivityResumed(Activity activity) {
                resumed = new WeakReference<>(activity);
                HANDLER.removeCallbacks(SWEEP);
                HANDLER.post(SWEEP);
            }

            @Override public void onActivityPaused(Activity activity) {
                if (resumed.get() == activity) resumed = new WeakReference<>(null);
            }

            @Override public void onActivityStopped(Activity activity) {}

            @Override public void onActivitySaveInstanceState(Activity activity, Bundle out) {}

            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }

    private Screenshots() {
    }
}
