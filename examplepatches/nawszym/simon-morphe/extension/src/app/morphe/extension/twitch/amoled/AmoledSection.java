package app.morphe.extension.twitch.amoled;

import android.app.Activity;
import android.widget.LinearLayout;

import app.morphe.extension.twitch.base.SimonSettingsSection;
import app.morphe.extension.twitch.base.SettingsUi;

/** AMOLED row in the settings dialog. */
public final class AmoledSection implements SimonSettingsSection {

    @Override
    public String category() {
        return "Chat & Appearance";
    }

    @Override
    public void addTo(final Activity activity, LinearLayout container) {
        AmoledPrefs.init(activity);
        final SettingsUi.ToggleRow[] row = new SettingsUi.ToggleRow[1];
        row[0] = SettingsUi.toggle(activity, container,
                "Use a black background", "AMOLED",
                "Page, player bars and chat panel turn pure black.",
                stateText(), AmoledPrefs.isEnabled(), checked -> {
                    AmoledPrefs.setEnabled(checked);
                    AmoledInjector.setEnabled(checked);
                    row[0].setState(stateText());
                });
    }

    private static String stateText() {
        return AmoledPrefs.isEnabled()
                ? "On: those surfaces are pure black."
                : "Off: Twitch uses its standard dark greys.";
    }
}
