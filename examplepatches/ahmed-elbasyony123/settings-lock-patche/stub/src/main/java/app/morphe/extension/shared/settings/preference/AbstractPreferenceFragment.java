package app.morphe.extension.shared.settings.preference;

import android.preference.Preference;
import android.preference.PreferenceFragment;
import android.preference.PreferenceScreen;

import java.lang.ref.WeakReference;

@SuppressWarnings("deprecation")
public abstract class AbstractPreferenceFragment extends PreferenceFragment {
    public static WeakReference<AbstractPreferenceFragment> instance = new WeakReference<>(null);

    public static void performClick(Preference preference, PreferenceScreen rootScreen) {
    }

    public void showImportExportTextDialog() {
    }
}
