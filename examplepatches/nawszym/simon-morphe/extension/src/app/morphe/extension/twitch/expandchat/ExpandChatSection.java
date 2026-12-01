package app.morphe.extension.twitch.expandchat;

import android.app.Activity;
import android.widget.LinearLayout;

import app.morphe.extension.twitch.base.SimonSettingsSection;
import app.morphe.extension.twitch.base.SettingsUi;

/** EXPAND CHAT row in the settings dialog. */
public final class ExpandChatSection implements SimonSettingsSection {

    @Override
    public String category() {
        return "Chat & Appearance";
    }

    @Override
    public void addTo(final Activity activity, LinearLayout container) {
        ExpandChatPrefs.init(activity);
        final SettingsUi.ToggleRow[] row = new SettingsUi.ToggleRow[1];
        row[0] = SettingsUi.toggle(activity, container,
                "Use the full chat panel", "EXPAND CHAT",
                "Hides the footer button under the chat.",
                stateText(), ExpandChatPrefs.isEnabled(), checked -> {
                    ExpandChatPrefs.setEnabled(checked);
                    ExpandChatInjector.setEnabled(checked);
                    row[0].setState(stateText());
                });
    }

    private static String stateText() {
        return ExpandChatPrefs.isEnabled()
                ? "On: chat uses the full panel height."
                : "Off: the footer button is shown.";
    }
}
