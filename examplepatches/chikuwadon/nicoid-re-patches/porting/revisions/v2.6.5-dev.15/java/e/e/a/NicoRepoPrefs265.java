package e.e.a;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

/** A local display category. No account identity, request state or actor selection is persisted. */
final class NicoRepoPrefs265 {
    private static final String KEY = "nicoid_nicorepo_tab_v1";
    private NicoRepoPrefs265() {}

    static int restore(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        return normalized(read(prefs, 0));
    }

    private static int read(SharedPreferences prefs, int fallback) {
        try {
            return prefs.getInt(KEY, fallback);
        } catch (ClassCastException badValue) {
            return fallback;
        }
    }

    private static int normalized(int value) {
        return value >= 0 && value <= 3 ? value : 0;
    }

    /** Called once after the existing feed controller accepts a new category. */
    static void save(Context context, int value) {
        if (value < 0 || value > 3) return;
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        if (read(prefs, -1) == value) return;
        // Apply on this UI entry: preference is immediately visible in process, disk writes
        // stay on Android's worker and are flushed by the normal activity lifecycle.
        prefs.edit().putInt(KEY, value).apply();
    }
}
