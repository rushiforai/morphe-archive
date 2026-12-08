package dev.jason.gboardpatches.extension.appsuggestions;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.util.Log;
import android.view.inputmethod.EditorInfo;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Called on entry to Gboard's shouldShowSuggestions with the value it would return when
 * nothing else turns suggestions off. Returns false in the apps picked in settings, which
 * turns off the suggestion strip and autocorrect there. Never throws.
 */
public final class GboardAppSuggestionsRuntime {
    private static final String TAG = "GboardAppSuggestions";
    public static final String PREF_ENABLED = "pref_app_suggestions_enabled";
    /** Apps with suggestions off, package TAB label per line. */
    public static final String PREF_APPS = "pref_app_suggestions_apps";
    /** Apps the keyboard was opened in, offered in the picker, newest first. */
    public static final String PREF_RECENT_APPS = "pref_app_suggestions_recent_apps";
    private static volatile Set<String> blocked;
    private static String lastNoted;
    // Held strongly: SharedPreferences keeps listeners only weakly.
    private static SharedPreferences.OnSharedPreferenceChangeListener listener;

    private GboardAppSuggestionsRuntime() { }

    public static boolean filter(EditorInfo editor, boolean show) {
        try {
            String packageName = editor == null ? null : editor.packageName;
            if (packageName == null) return show;
            Context context = applicationContext();
            noteRecent(context, packageName);
            return show && !blocked(context).contains(packageName);
        } catch (Throwable failure) {
            Log.w(TAG, "Per-app suggestions failed", failure);
            return show;
        }
    }

    public static boolean enabled(SharedPreferences preferences) {
        return preferences != null && preferences.getBoolean(PREF_ENABLED, true);
    }

    public static Map<String, String> apps(SharedPreferences preferences) {
        return GboardManualIncognitoSettings.decodeApps(
                preferences == null ? null : preferences.getString(PREF_APPS, null));
    }

    public static Map<String, String> recentApps(SharedPreferences preferences) {
        return GboardManualIncognitoSettings.decodeApps(
                preferences == null ? null : preferences.getString(PREF_RECENT_APPS, null));
    }

    private static Set<String> blocked(Context context) {
        Set<String> current = blocked;
        if (current != null) return current;
        synchronized (GboardAppSuggestionsRuntime.class) {
            if (blocked != null) return blocked;
            SharedPreferences preferences = context == null
                    || !GboardPatchesSettings.isUserUnlocked(context) ? null
                    : GboardPatchesSettings.preferencesOrNull(context);
            // Locked storage: suggestions stay on now; look again on the next field.
            if (preferences == null) return Collections.emptySet();
            listener = (changed, key) -> {
                if (key == null || PREF_ENABLED.equals(key) || PREF_APPS.equals(key)) {
                    blocked = read(changed);
                }
            };
            preferences.registerOnSharedPreferenceChangeListener(listener);
            blocked = read(preferences);
            return blocked;
        }
    }

    private static Set<String> read(SharedPreferences preferences) {
        return enabled(preferences) ? Collections.unmodifiableSet(apps(preferences).keySet())
                : Collections.emptySet();
    }

    /** Writes only when the app changes, so typing in one app costs nothing. */
    private static void noteRecent(Context context, String packageName) {
        if (context == null || packageName.equals(lastNoted)
                || packageName.equals(context.getPackageName())) {
            return;
        }
        lastNoted = packageName;
        if (!GboardPatchesSettings.isUserUnlocked(context)) return;
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        if (preferences == null) return;
        Map<String, String> recent = recentApps(preferences);
        if (packageName.equals(recent.keySet().stream().findFirst().orElse(null))) return;
        String label = packageName;
        try {
            PackageManager packages = context.getPackageManager();
            label = String.valueOf(packages.getApplicationLabel(
                    packages.getApplicationInfo(packageName, 0)));
        } catch (PackageManager.NameNotFoundException hidden) {
            // Keep the package name as the label.
        }
        preferences.edit().putString(PREF_RECENT_APPS, GboardManualIncognitoSettings.encodeApps(
                GboardManualIncognitoSettings.withRecent(recent, packageName, label))).apply();
    }

    private static Context applicationContext() {
        try {
            Object application = Class.forName("android.app.ActivityThread")
                    .getDeclaredMethod("currentApplication").invoke(null);
            return application instanceof Context context ? context : null;
        } catch (Throwable unavailable) {
            return null;
        }
    }
}
