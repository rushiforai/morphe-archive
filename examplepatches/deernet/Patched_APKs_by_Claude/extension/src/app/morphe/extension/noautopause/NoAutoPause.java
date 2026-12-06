package app.morphe.extension.noautopause;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.ref.WeakReference;

/**
 * Stops the "Video paused. Continue watching?" auto-pause.
 *
 * YouTube Music records the time of the last user interaction (a key press or touch goes through
 * Activity.onUserInteraction) and pauses playback when it gets too old. This reports an interaction
 * every few minutes, exactly as a button press would, so that time never gets old.
 */
public final class NoAutoPause {
    private static final String TAG = "MorpheNoAutoPause";
    private static final long INTERVAL_MS = 5 * 60 * 1000L;

    private static final Handler handler = new Handler(Looper.getMainLooper());
    private static WeakReference<Activity> current = new WeakReference<>(null);

    private static final Runnable tick = new Runnable() {
        @Override
        public void run() {
            Activity activity = current.get();
            if (activity == null || activity.isDestroyed()) return; // a new activity restarts the loop
            try {
                activity.onUserInteraction();
                Log.i(TAG, "Reported user interaction");
            } catch (Throwable t) {
                Log.e(TAG, "onUserInteraction failed", t);
            }
            handler.postDelayed(this, INTERVAL_MS);
        }
    };

    private NoAutoPause() {
    }

    /** Called at the start of the main activity's onCreate. */
    public static void onActivityCreated(Activity activity) {
        current = new WeakReference<>(activity);
        handler.removeCallbacks(tick);
        handler.postDelayed(tick, INTERVAL_MS);
    }
}
