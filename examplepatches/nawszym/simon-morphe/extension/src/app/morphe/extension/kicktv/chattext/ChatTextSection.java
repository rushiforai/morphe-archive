package app.morphe.extension.kicktv.chattext;

import android.app.Activity;
import android.widget.LinearLayout;

import app.morphe.extension.kicktv.base.MorpheSection;
import app.morphe.extension.kicktv.base.SettingsUi;

/** CHAT TEXT SIZE row in the settings dialog. */
public final class ChatTextSection implements MorpheSection {

    @Override
    public String category() {
        return "Chat & Appearance";
    }

    @Override
    public void addTo(final Activity activity, LinearLayout container) {
        final SettingsUi.ChoiceRow[] row = new SettingsUi.ChoiceRow[1];
        row[0] = SettingsUi.choice(activity, container,
                "Chat text", "CHAT TEXT SIZE",
                "Message size, line spacing and the gap between messages.",
                stateText(), () -> {
                    int next = ChatTextPrefs.nextSizeSp(ChatTextPrefs.getSizeSp());
                    ChatTextPrefs.setSizeSp(next);
                    row[0].setValue(stateText());
                });
    }

    private static String stateText() {
        return ChatTextPrefs.isEnabled()
                ? "Twitch-like: 15 sp text, 6 dp message gap."
                : "Native: stock KICK text and spacing.";
    }
}
