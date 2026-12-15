package app.morphe.extension.shared.settings.search;

import android.app.Activity;
import android.preference.PreferenceScreen;
import android.view.View;

@SuppressWarnings("deprecation")
public class BaseSearchViewController {
    public interface BasePreferenceFragment {
        Activity getActivity();

        PreferenceScreen getPreferenceScreenForSearch();

        View getView();
    }
}
