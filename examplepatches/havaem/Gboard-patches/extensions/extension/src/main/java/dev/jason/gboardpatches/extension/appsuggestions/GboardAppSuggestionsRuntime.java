package dev.jason.gboardpatches.extension.appsuggestions;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.util.Log;
import android.view.inputmethod.EditorInfo;

import java.util.Map;

import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Called on entry to Gboard's shouldShowSuggestions with the value it would return when
 * nothing else turns suggestions off. Returns false in the apps picked in settings, which
 * turns off the suggestion strip and autocorrect there. Never throws.
 */
public final class GboardAppSuggestionsRuntime {
    private static final String TAG = "GboardAppSuggestions";
    public static final GboardAppSet APPS = new GboardAppSet(
            "pref_app_suggestions_enabled", "pref_app_suggestions_apps");
    /** Apps the keyboard was opened in, offered in the picker, newest first. */
    public static final String PREF_RECENT_APPS = "pref_app_suggestions_recent_apps";
    private static String lastNoted;

    private GboardAppSuggestionsRuntime() { }

    public static boolean filter(EditorInfo editor, boolean show) {
        try {
            String packageName = editor == null ? null : editor.packageName;
            if (packageName == null) return show;
            Context context = applicationContext();
            noteRecent(context, packageName);
            return show && !APPS.contains(context, packageName);
        } catch (Throwable failure) {
            Log.w(TAG, "Per-app suggestions failed", failure);
            return show;
        }
    }

    public static Map<String, String> recentApps(SharedPreferences preferences) {
        return GboardManualIncognitoSettings.decodeApps(
                preferences == null ? null : preferences.getString(PREF_RECENT_APPS, null));
    }

    /** Writes only when the app changes, so typing in one app costs nothing. */
    public static void noteRecent(Context context, String packageName) {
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

    public static Context applicationContext() {
        try {
            Object application = Class.forName("android.app.ActivityThread")
                    .getDeclaredMethod("currentApplication").invoke(null);
            return application instanceof Context context ? context : null;
        } catch (Throwable unavailable) {
            return null;
        }
    }
}
