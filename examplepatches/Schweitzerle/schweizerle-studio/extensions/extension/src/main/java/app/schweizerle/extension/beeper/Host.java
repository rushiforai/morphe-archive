package app.schweizerle.extension.beeper;

import android.app.Activity;
import app.schweizerle.extension.beeper.settings.PatchSettingsActivity;
import android.app.Application;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.Map;

/** Keeps track of the activity in the foreground, for code that needs its window. */
final class Host {

    private static final long FIRST_ACTIVITY_RETRY_MS = 500L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static boolean tracking;
    private static boolean refreshPending;
    private static WeakReference<Activity> editorOwner = new WeakReference<>(null);

    static void editing(Activity activity) {
        editorOwner = new WeakReference<>(activity);
    }

    /** Studio closes normally. Recreate only the returning Beeper activity, once it is resumed. */
    static void refreshAfterStudio() {
        // Synchronous commit has finished. The returning activity may compose before onResume.
        PatchSettings.reload();
        refreshPending = tracking;
    }
    private static WeakReference<Activity> resumed = new WeakReference<>(null);

    private Host() {
    }

    /** Starts tracking. Called from hooks that run during the first composition, before onResume. */
    static synchronized void ensureTracking() {
        if (tracking) {
            return;
        }
        Application application = PatchSettings.application();
        if (application == null) {
            return;
        }
        tracking = true;
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                resumed = new WeakReference<>(activity);
                if (activity instanceof PatchSettingsActivity) return;
                Activity owner = editorOwner.get();
                if (refreshPending && (owner == null || owner == activity || owner.isDestroyed())) {
                    // Recreate outside the lifecycle dispatch. A transient pause must not consume
                    // the request, and the next instance must not recreate itself again.
                    MAIN.post(() -> {
                        if (!refreshPending || !inFront(activity)) return;
                        refreshPending = false;
                        editorOwner.clear();
                        activity.recreate();
                    });
                    return;
                }
                AvatarBackdrop.attach(activity);
                // Beeper can replace the splash/background after onResume, also on recreation.
                MAIN.postDelayed(() -> {
                    if (inFront(activity)) AvatarBackdrop.attach(activity);
                }, FIRST_ACTIVITY_RETRY_MS);
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityPaused(Activity activity) {
                if (resumed.get() == activity) resumed.clear();
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
        // The first activity may already be in front, or may get there within this frame.
        MAIN.post(Host::attachToCurrentActivity);
        MAIN.postDelayed(Host::attachToCurrentActivity, FIRST_ACTIVITY_RETRY_MS);
    }

    private static boolean inFront(Activity activity) {
        return resumed.get() == activity && !activity.isFinishing() && !activity.isDestroyed();
    }

    private static void attachToCurrentActivity() {
        Activity activity = resumedActivity();
        if (activity != null) {
            AvatarBackdrop.attach(activity);
        }
    }

    static Activity resumedActivity() {
        Activity activity = resumed.get();
        return activity != null ? activity : findResumedActivity();
    }

    /**
     * Tracking starts during the first composition, after the first activity resumed, so that
     * activity is looked up in ActivityThread's record of activities.
     */
    private static Activity findResumedActivity() {
        try {
            Class<?> threadClass = Class.forName("android.app.ActivityThread");
            Object thread = threadClass.getMethod("currentActivityThread").invoke(null);
            Field activitiesField = threadClass.getDeclaredField("mActivities");
            activitiesField.setAccessible(true);
            for (Object record : ((Map<?, ?>) activitiesField.get(thread)).values()) {
                Field pausedField = record.getClass().getDeclaredField("paused");
                pausedField.setAccessible(true);
                if (pausedField.getBoolean(record)) {
                    continue;
                }
                Field activityField = record.getClass().getDeclaredField("activity");
                activityField.setAccessible(true);
                Activity activity = (Activity) activityField.get(record);
                resumed = new WeakReference<>(activity);
                return activity;
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.w("SchweizerlePatches", "No resumed activity found", e);
        }
        return null;
    }
}
