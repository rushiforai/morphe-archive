package app.rvzo.extension.settings;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

/** Stores the settings of all RVZO6 patches. */
public final class RvzoSettings {
    private static final String TAG = "RvzoPatches";
    private static final String PREFS_NAME = "rvzo_patches_settings";

    public static final String REFRESH_COOLDOWN_MINUTES = "refresh_cooldown_minutes";
    public static final int REFRESH_COOLDOWN_MINUTES_DEFAULT = 30;
    public static final String REFRESH_OLDER_PAGES = "refresh_older_pages";
    public static final int REFRESH_OLDER_PAGES_DEFAULT = 5;

    private RvzoSettings() {
    }

    public static int getInt(String key, int defaultValue) {
        SharedPreferences prefs = prefs();
        return prefs == null ? defaultValue : prefs.getInt(key, defaultValue);
    }

    public static void putInt(String key, int value) {
        SharedPreferences prefs = prefs();
        if (prefs != null) prefs.edit().putInt(key, value).apply();
    }

    public static SharedPreferences prefs() {
        Context context = context();
        return context == null ? null : context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /** The application context of the patched app. */
    @SuppressLint("PrivateApi")
    public static Context context() {
        try {
            return (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication")
                    .invoke(null);
        } catch (Throwable t) {
            Log.e(TAG, "Could not get the application context", t);
            return null;
        }
    }
}
