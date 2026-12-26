package com.google.android.libraries.inputmethod.preferencewidgets;

import android.content.Context;
import androidx.preference.Preference;

/**
 * Gboard 18.8.3's settings page, as far as FitSettingsFragment uses it. Compiled against, never
 * shipped: Gboard has the real one. The names are Gboard's (renamed) ones.
 */
public class CommonPreferenceFragment {
    /** The page's XML. */
    public int aD() {
        return 0;
    }

    /** onPreferenceTreeClick. */
    public boolean aB(Preference p) {
        return false;
    }

    /** onResume. */
    public void ab() {}

    /** findPreference. */
    public final Preference m(CharSequence key) {
        return null;
    }

    /** requireContext. */
    public final Context x() {
        return null;
    }
}
