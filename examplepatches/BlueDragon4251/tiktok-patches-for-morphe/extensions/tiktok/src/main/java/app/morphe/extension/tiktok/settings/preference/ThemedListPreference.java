package app.morphe.extension.tiktok.settings.preference;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.preference.ListPreference;

/** Use the same BlueIT frame and list-row colors for all single-choice settings. */
@SuppressWarnings("deprecation")
abstract class ThemedListPreference extends ListPreference {
    ThemedListPreference(Context context) {
        super(context);
    }

    @Override
    protected void showDialog(Bundle state) {
        super.showDialog(state);
        if (getDialog() instanceof AlertDialog) {
            SettingsUi.styleStandardAlertDialog((AlertDialog) getDialog());
        }
    }
}
