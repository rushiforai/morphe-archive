package app.template.extension;

import android.app.ActivityManager;
import android.app.Application;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Scanner;

/** Forgets the saved tabs before Firefox restores them. */
public final class FreshStart {
    static final String KEY = "fxmods_fresh_start";
    static final String TITLE = "Fresh start";
    /** Android only keeps a weak reference to listeners, so hold it here. */
    private static SharedPreferences.OnSharedPreferenceChangeListener watcher;

    public static void clear(Application app) {
        String name = app.getPackageName();
        // Firefox has helper processes; only the main one may do this.
        try (InputStream in = new FileInputStream("/proc/self/cmdline")) {
            String process = new Scanner(in, "UTF-8").useDelimiter("\0").next();
            if (!name.equals(process.trim())) return;
        } catch (Exception e) {
            return;
        }
        watch(app);
        if (!on(app, "fenix_preferences") && !on(app, name + "_preferences")) return;
        // Android closing Firefox in the background is not the person starting over.
        if (closedBySystem(app)) return;
        // With no tabs left, show the homepage instead of going back to an empty browser.
        app.getSharedPreferences("fenix_preferences", Context.MODE_PRIVATE).edit()
                .putBoolean("pref_key_return_to_browser", false).apply();
        String session = "mozilla_components_session_storage_gecko.json";
        for (String suffix : new String[] {"", ".bak", ".new"}) {
            new File(app.getFilesDir(), session + suffix).delete();
        }
    }

    private static boolean closedBySystem(Application app) {
        if (Build.VERSION.SDK_INT < 30) return false;
        ActivityManager manager = (ActivityManager) app.getSystemService(Context.ACTIVITY_SERVICE);
        for (ApplicationExitInfo exit
                : manager.getHistoricalProcessExitReasons(app.getPackageName(), 0, 16)) {
            // Newest first; Firefox's helper processes are listed too.
            if (!app.getPackageName().equals(exit.getProcessName())) continue;
            int why = exit.getReason();
            return why == ApplicationExitInfo.REASON_LOW_MEMORY
                    || why == ApplicationExitInfo.REASON_SIGNALED
                    || why == ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE
                    || why == ApplicationExitInfo.REASON_OTHER;
        }
        return false;
    }

    /** Makes our choice and Firefox's three behave as one radio group. */
    private static void watch(Application app) {
        SharedPreferences prefs =
                app.getSharedPreferences("fenix_preferences", Context.MODE_PRIVATE);
        watcher = (changed, key) -> {
            if (KEY.equals(key)) {
                if (changed.getBoolean(KEY, false)) uncheckOthers(changed);
            } else if (key != null && key.startsWith("pref_key_start_on_home_")
                    && changed.getBoolean(key, false)) {
                for (String file : new String[] {
                        "fenix_preferences", app.getPackageName() + "_preferences"}) {
                    app.getSharedPreferences(file, Context.MODE_PRIVATE).edit()
                            .putBoolean(KEY, false).apply();
                }
            }
        };
        prefs.registerOnSharedPreferenceChangeListener(watcher);
        // Someone who turned on the old switch still has one of the others checked.
        if (prefs.getBoolean(KEY, false)) uncheckOthers(prefs);
    }

    private static void uncheckOthers(SharedPreferences prefs) {
        prefs.edit()
                .putBoolean("pref_key_start_on_home_always", false)
                .putBoolean("pref_key_start_on_home_never", false)
                .putBoolean("pref_key_start_on_home_after_four_hours", false)
                .apply();
    }

    private static boolean on(Context context, String file) {
        return context.getSharedPreferences(file, Context.MODE_PRIVATE)
                .getBoolean(KEY, false);
    }
}
