package app.template.extension.zalo.notes;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import java.lang.ref.WeakReference;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/**
 * The activity in front, for the editor dialog opened from the chat info list (whose click gives no
 * context). Registered from {@code MainApplication.attachBaseContext} in every process.
 */
public final class NoteScreen {
    private NoteScreen() { }

    private static final String TAG = "NoteScreen";
    private static WeakReference<Activity> top = new WeakReference<>(null);
    private static boolean installed;

    /** Called from {@code MainApplication.attachBaseContext}. */
    public static void install(Context context) {
        try {
            if (!(context instanceof Application)) return;
            synchronized (NoteScreen.class) {
                if (installed) return;
                installed = true;
            }
            Application application = (Application) context;
            new Handler(Looper.getMainLooper()).post(() -> application.registerActivityLifecycleCallbacks(new Callbacks()));
        } catch (Throwable failure) {
            NezumiLog.swallowed(Patch.CONVERSATION_NOTES, TAG, "foreground tracking not registered", failure);
        }
    }

    /** The foreground activity, or null. */
    static Activity topActivity() {
        Activity activity = top.get();
        return activity == null || activity.isFinishing() ? null : activity;
    }

    private static final class Callbacks implements Application.ActivityLifecycleCallbacks {
        @Override public void onActivityResumed(Activity activity) { top = new WeakReference<>(activity); }
        @Override public void onActivityCreated(Activity activity, Bundle state) { }
        @Override public void onActivityStarted(Activity activity) { }
        @Override public void onActivityPaused(Activity activity) { }
        @Override public void onActivityStopped(Activity activity) { }
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
        @Override public void onActivityDestroyed(Activity activity) { }
    }
}
