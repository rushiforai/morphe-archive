package app.morphe.extension.twitch.emotes;

import android.app.Activity;
import android.view.View;
import android.widget.LinearLayout;

import app.morphe.extension.twitch.base.SimonSettingsSection;
import app.morphe.extension.twitch.base.SettingsUi;

/** EMOTES rows in the settings dialog. */
public final class EmoteSection implements SimonSettingsSection {

    @Override
    public String category() {
        return "Chat & Appearance";
    }

    @Override
    public void addTo(final Activity activity, LinearLayout container) {
        EmotePrefs.init(activity);
        final SettingsUi.ToggleRow[] statusHolder = new SettingsUi.ToggleRow[1];
        final View[] reloadHolder = new View[1];

        statusHolder[0] = SettingsUi.toggle(activity, container,
                "Show custom emotes", "EMOTES",
                "7TV, BTTV and FFZ emotes in Twitch chat.",
                stateText(), EmotePrefs.isEnabled(), checked -> {
                    EmotePrefs.setEnabled(checked);
                    EmoteInjector.setEnabled(checked);
                    statusHolder[0].setState(stateText());
                    if (reloadHolder[0] != null) {
                        reloadHolder[0].setEnabled(checked);
                        reloadHolder[0].setAlpha(checked ? 1f : 0.45f);
                    }
                });

        reloadHolder[0] = SettingsUi.action(activity, container,
                "Reload emotes", "EMOTES",
                "Fetch the latest 7TV, BTTV and FFZ sets.", () -> {
                    statusHolder[0].setState("Reloading emote sets...");
                    EmoteInjector.reload();
                    reloadHolder[0].postDelayed(() -> statusHolder[0].setState(stateText()), 4000L);
                });

        boolean enabled = EmotePrefs.isEnabled();
        reloadHolder[0].setEnabled(enabled);
        reloadHolder[0].setAlpha(enabled ? 1f : 0.45f);
    }

    private static String stateText() {
        return EmotePrefs.isEnabled()
                ? "On: channel and global emotes render in chat."
                : "Off: chat shows plain Twitch text.";
    }
}
