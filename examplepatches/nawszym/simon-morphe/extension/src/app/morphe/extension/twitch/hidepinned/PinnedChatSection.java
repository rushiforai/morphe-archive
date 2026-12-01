package app.morphe.extension.twitch.hidepinned;

import android.app.Activity;
import android.widget.LinearLayout;

import app.morphe.extension.twitch.base.SimonSettingsSection;
import app.morphe.extension.twitch.base.SettingsUi;

/** HIDE PINNED row in the settings dialog. */
public final class PinnedChatSection implements SimonSettingsSection {

    @Override
    public String category() {
        return "Chat & Appearance";
    }

    @Override
    public void addTo(final Activity activity, LinearLayout container) {
        PinnedChatPrefs.init(activity);
        final SettingsUi.ToggleRow[] row = new SettingsUi.ToggleRow[1];
        row[0] = SettingsUi.toggle(activity, container,
                "Hide the pinned message", "HIDE PINNED",
                "Removes the pinned card, badge and highlight.",
                stateText(), PinnedChatPrefs.isHidePinnedEnabled(), checked -> {
                    PinnedChatPrefs.setHidePinnedEnabled(checked);
                    PinnedChatInjector.setEnabled(checked);
                    row[0].setState(stateText());
                });
    }

    private static String stateText() {
        return PinnedChatPrefs.isHidePinnedEnabled()
                ? "On: pinned cards are hidden."
                : "Off: Twitch shows the pinned card.";
    }
}
