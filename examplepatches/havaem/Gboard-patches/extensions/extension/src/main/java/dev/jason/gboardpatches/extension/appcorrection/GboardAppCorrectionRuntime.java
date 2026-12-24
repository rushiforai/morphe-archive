package dev.jason.gboardpatches.extension.appcorrection;

import android.content.Context;
import android.util.Log;
import android.view.inputmethod.EditorInfo;

import dev.jason.gboardpatches.extension.appsuggestions.GboardAppSet;
import dev.jason.gboardpatches.extension.appsuggestions.GboardAppSuggestionsRuntime;

/**
 * Called on entry to the Latin keyboard's check for autocorrect in a text field. Returns true
 * in the apps picked in settings, where the check then answers no. Never throws.
 */
public final class GboardAppCorrectionRuntime {
    private static final String TAG = "GboardAppCorrection";
    public static final GboardAppSet APPS = new GboardAppSet(
            "pref_app_correction_enabled", "pref_app_correction_apps");

    private GboardAppCorrectionRuntime() { }

    public static boolean isOff(EditorInfo editor) {
        try {
            String packageName = editor == null ? null : editor.packageName;
            if (packageName == null) return false;
            Context context = GboardAppSuggestionsRuntime.applicationContext();
            // Per-App Suggestions Off may not be installed, so the picker's list is kept here too.
            GboardAppSuggestionsRuntime.noteRecent(context, packageName);
            return APPS.contains(context, packageName);
        } catch (Throwable failure) {
            Log.w(TAG, "Per-app correction failed", failure);
            return false;
        }
    }
}
