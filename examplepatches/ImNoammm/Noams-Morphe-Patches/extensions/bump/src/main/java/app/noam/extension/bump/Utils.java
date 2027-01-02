package app.noam.extension.bump;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.lang.ref.WeakReference;

/** The app's context and the patches' own settings. */
public final class Utils {
    private static Context context;
    private static WeakReference<Activity> resumed = new WeakReference<>(null);
    /** How many of Bump's screens are showing. */
    private static int started;

    private Utils() {
    }

    public static void onApplicationCreate(Application application) {
        context = application.getApplicationContext();
        SettingsEntry.addShortcut(application);
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                resumed = new WeakReference<>(activity);
                FriendStickers.appShown();
                SettingsEntry.screenShown(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
                if (resumed.get() == activity) resumed = new WeakReference<>(null);
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle state) {
                SettingsEntry.screenMade(activity, state != null);
            }

            @Override
            public void onActivityStarted(Activity activity) {
                if (started++ == 0) ClosedLocation.appShown();
            }

            @Override
            public void onActivityStopped(Activity activity) {
                if (--started == 0) ClosedLocation.appHidden();
                StickerSpam.appHidden();
                FriendStickers.appHidden();
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle state) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    /** The screen in front, if it's one of Bump's. */
    static Activity resumedActivity() {
        return resumed.get();
    }

    static void toast(String message) {
        if (context == null) return;
        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(context, message, Toast.LENGTH_SHORT).show());
    }

    static Context context() {
        return context;
    }

    static void setContext(Context ctx) {
        if (context == null && ctx != null) context = ctx.getApplicationContext();
    }

    static SharedPreferences prefs() {
        return context == null ? null : context.getSharedPreferences("noam_patches", Context.MODE_PRIVATE);
    }

    static boolean getBoolean(String key, boolean fallback) {
        SharedPreferences prefs = prefs();
        return prefs == null ? fallback : prefs.getBoolean(key, fallback);
    }

    static void setBoolean(String key, boolean value) {
        SharedPreferences prefs = prefs();
        if (prefs != null) prefs.edit().putBoolean(key, value).apply();
    }

    static String getString(String key, String fallback) {
        SharedPreferences prefs = prefs();
        return prefs == null ? fallback : prefs.getString(key, fallback);
    }

    static void setString(String key, String value) {
        SharedPreferences prefs = prefs();
        if (prefs != null) prefs.edit().putString(key, value).apply();
    }
}
