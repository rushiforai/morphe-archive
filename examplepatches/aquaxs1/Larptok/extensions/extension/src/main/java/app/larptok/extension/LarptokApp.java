package app.larptok.extension;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * The app context and the activity on screen, for hooks that are handed neither.
 * Both are found once through ActivityThread; after that the activity is followed with
 * lifecycle callbacks.
 */
public final class LarptokApp {
    private static volatile Application application;
    private static volatile WeakReference<Activity> resumed = new WeakReference<Activity>(null);

    private LarptokApp() {
    }

    /** The application context, or null before TikTok's Application exists. */
    public static Context context() {
        Application app = application;
        if (app != null) return app;
        synchronized (LarptokApp.class) {
            if (application != null) return application;
            try {
                Object current = Class.forName("android.app.ActivityThread")
                        .getMethod("currentApplication").invoke(null);
                if (current instanceof Application) {
                    application = (Application) current;
                    follow(application);
                }
            } catch (Throwable t) {
                LarptokLog.e("Could not find the application", t);
            }
            return application;
        }
    }

    /** Restarts TikTok, through a helper activity in its own process (see RestartActivity). */
    public static void restart(Activity from) {
        try {
            LarptokSettings.flush();
            android.content.Intent intent = new android.content.Intent(from, app.larptok.extension.hub.RestartActivity.class);
            intent.putExtra(app.larptok.extension.hub.RestartActivity.EXTRA_PID, android.os.Process.myPid());
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            from.startActivity(intent);
        } catch (Throwable t) {
            LarptokLog.e("Could not restart TikTok", t);
        }
    }

    /** The resumed activity, or null when none is on screen. */
    public static Activity visibleActivity() {
        context();
        Activity activity = resumed.get();
        if (usable(activity)) return activity;
        activity = fromActivityThread();
        if (usable(activity)) resumed = new WeakReference<Activity>(activity);
        return usable(activity) ? activity : null;
    }

    private static boolean usable(Activity activity) {
        return activity != null && !activity.isFinishing() && !activity.isDestroyed();
    }

    private static void follow(Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                resumed = new WeakReference<Activity>(activity);
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                if (resumed.get() == activity) resumed = new WeakReference<Activity>(null);
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle state) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle state) {
            }
        });
    }

    /** The first activity ActivityThread holds that is not paused. */
    private static Activity fromActivityThread() {
        try {
            Class<?> type = Class.forName("android.app.ActivityThread");
            Object thread = type.getMethod("currentActivityThread").invoke(null);
            Field records = type.getDeclaredField("mActivities");
            records.setAccessible(true);
            Object map = records.get(thread);
            if (!(map instanceof Map)) return null;
            for (Object record : ((Map<?, ?>) map).values()) {
                Field paused = record.getClass().getDeclaredField("paused");
                paused.setAccessible(true);
                if (paused.getBoolean(record)) continue;
                Field activity = record.getClass().getDeclaredField("activity");
                activity.setAccessible(true);
                Object value = activity.get(record);
                if (value instanceof Activity) return (Activity) value;
            }
        } catch (Throwable t) {
            LarptokLog.e("Could not find the visible activity", t);
        }
        return null;
    }
}
