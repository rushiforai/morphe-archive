package app.morphe.extension.mfp.patches;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import app.morphe.extension.shared.Logger;

/**
 * Runs a task repeatedly on the main thread while a screen is in the foreground.
 * It pauses when the screen pauses, resumes with the screen, and stops when it is destroyed,
 * so nothing keeps running in the background.
 */
final class ScreenLoop implements Application.ActivityLifecycleCallbacks {
    private final Activity activity;
    private final long intervalMillis;
    private final Runnable task;
    private final Runnable onResume;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean running;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!running) return;
            try {
                task.run();
            } catch (Exception ex) {
                Logger.printException(() -> "ScreenLoop task failure", ex);
            }
            if (running) handler.postDelayed(this, intervalMillis);
        }
    };

    /**
     * @param onResume Run when the screen comes back to the foreground, before the task. May be null.
     */
    ScreenLoop(Activity activity, long intervalMillis, Runnable task, Runnable onResume) {
        this.activity = activity;
        this.intervalMillis = intervalMillis;
        this.task = task;
        this.onResume = onResume;
    }

    /** Starts the loop now, and follows the screen's pauses and resumes from here on. */
    void start() {
        activity.registerActivityLifecycleCallbacks(this);
        resume();
    }

    private void resume() {
        if (running) return;
        running = true;
        handler.post(tick);
    }

    private void pause() {
        running = false;
        handler.removeCallbacks(tick);
    }

    @Override
    public void onActivityResumed(Activity activity) {
        if (running) return;
        if (onResume != null) onResume.run();
        resume();
    }

    @Override
    public void onActivityPaused(Activity activity) {
        pause();
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        pause();
        activity.unregisterActivityLifecycleCallbacks(this);
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
    }

    @Override
    public void onActivityStarted(Activity activity) {
    }

    @Override
    public void onActivityStopped(Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
    }
}
