package app.morphe.extension.kicktv.chatbackground;

import android.app.Activity;
import android.widget.LinearLayout;

import app.morphe.extension.kicktv.base.MorpheSection;
import app.morphe.extension.kicktv.base.SettingsUi;

/** CHAT BACKGROUND row in the settings dialog. */
public final class ChatBackgroundSection implements MorpheSection {

    @Override
    public String category() {
        return "Chat & Appearance";
    }

    @Override
    public void addTo(final Activity activity, LinearLayout container) {
        ChatBackgroundPrefs.init(activity);
        final SettingsUi.ToggleRow[] row = new SettingsUi.ToggleRow[1];
        row[0] = SettingsUi.toggle(activity, container,
                "Black chat background", "CHAT BACKGROUND",
                "Pure black chat panel for AMOLED screens.",
                stateText(), ChatBackgroundPrefs.isAmoledEnabled(), checked -> {
                    ChatBackgroundPrefs.setAmoledEnabled(checked);
                    row[0].setState(stateText());
                });
    }

    private static String stateText() {
        return ChatBackgroundPrefs.isAmoledEnabled()
                ? "On: the chat panel is pure black."
                : "Off: KICK uses its stock dark grey.";
    }
}
