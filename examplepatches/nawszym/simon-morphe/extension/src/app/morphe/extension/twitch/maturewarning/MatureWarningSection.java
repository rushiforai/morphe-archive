package app.morphe.extension.twitch.maturewarning;

import android.app.Activity;
import android.widget.LinearLayout;

import app.morphe.extension.twitch.base.SimonSettingsSection;
import app.morphe.extension.twitch.base.SettingsUi;

/** SKIP 18+ WARNING row in the settings dialog. */
public final class MatureWarningSection implements SimonSettingsSection {

    @Override
    public String category() {
        return "Playback & Navigation";
    }

    @Override
    public void addTo(final Activity activity, LinearLayout container) {
        MatureWarningPrefs.init(activity);
        final SettingsUi.ToggleRow[] row = new SettingsUi.ToggleRow[1];
        row[0] = SettingsUi.toggle(activity, container,
                "Skip the 18+ warning", "SKIP 18+ WARNING",
                "Mature streams start without the extra confirmation click.",
                stateText(), MatureWarningPrefs.isEnabled(), checked -> {
                    MatureWarningPrefs.setEnabled(checked);
                    MatureWarningInjector.setEnabled(checked);
                    row[0].setState(stateText());
                });
    }

    private static String stateText() {
        return MatureWarningPrefs.isEnabled()
                ? "On: the warning is accepted automatically."
                : "Off: Twitch shows the warning as usual.";
    }
}
