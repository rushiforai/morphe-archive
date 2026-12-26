package dev.mozkey.bridge;

import androidx.preference.Preference;
import com.google.android.libraries.inputmethod.preferencewidgets.CommonPreferenceFragment;

/**
 * 「12キーの形」, a page of Gboard's own settings (MozkeySettingsResourcePatch adds its
 * XML). Nothing else belongs in this class: Gboard's methods are renamed, and any new one here
 * could override one. FitSettings does the work.
 */
public final class FitSettingsFragment extends CommonPreferenceFragment {
    @Override
    public int aD() {
        return FitSettings.page(x());
    }

    @Override
    public void ab() {
        super.ab();
        FitSettings.fill(this, x());
    }

    @Override
    public boolean aB(Preference p) {
        return FitSettings.tapped(this, x(), p) || super.aB(p);
    }
}
