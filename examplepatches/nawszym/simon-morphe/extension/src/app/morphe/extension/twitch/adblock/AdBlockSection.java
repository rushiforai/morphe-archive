package app.morphe.extension.twitch.adblock;

import android.app.Activity;
import android.widget.LinearLayout;

import app.morphe.extension.twitch.base.SimonSettingsSection;
import app.morphe.extension.twitch.base.SettingsUi;

/** AD BLOCK row in the settings dialog. */
public final class AdBlockSection implements SimonSettingsSection {

    @Override
    public String category() {
        return "Playback & Navigation";
    }

    @Override
    public void addTo(final Activity activity, LinearLayout container) {
        AdBlockPrefs.init(activity);
        final SettingsUi.ToggleRow[] row = new SettingsUi.ToggleRow[1];
        row[0] = SettingsUi.toggle(activity, container,
                "Block Twitch ads", "AD BLOCK",
                "Stitched ads are filtered from the stream.",
                stateText(), AdBlockPrefs.isEnabled(), checked -> {
                    AdBlockPrefs.setEnabled(checked);
                    AdBlockInjector.setEnabled(checked);
                    row[0].setState(stateText());
                });
    }

    private static String stateText() {
        return AdBlockPrefs.isEnabled()
                ? "On: ad segments are removed from playback."
                : "Off: Twitch plays ads normally.";
    }
}
