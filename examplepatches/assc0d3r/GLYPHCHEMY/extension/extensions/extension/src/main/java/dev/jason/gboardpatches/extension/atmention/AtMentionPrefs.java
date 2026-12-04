package dev.jason.gboardpatches.extension.atmention;

import android.content.Context;
import android.content.SharedPreferences;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** Preference access shared by the at-mention store and its settings page. */
public final class AtMentionPrefs {
    public static final String PREF_FILE = "gboard_at_mention_prefs";

    private AtMentionPrefs() {
    }

    public static SharedPreferences preferencesOrNull(Context context) {
        return GboardPatchesSettings.openPreferences(context, PREF_FILE);
    }
}
