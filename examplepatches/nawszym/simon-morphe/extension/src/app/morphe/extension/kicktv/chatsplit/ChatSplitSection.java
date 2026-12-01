package app.morphe.extension.kicktv.chatsplit;

import android.app.Activity;
import android.widget.LinearLayout;

import app.morphe.extension.kicktv.base.MorpheSection;
import app.morphe.extension.kicktv.base.SettingsUi;

/** DEFAULT SPLIT VIEW row in the settings dialog. */
public final class ChatSplitSection implements MorpheSection {

    @Override
    public String category() {
        return "Playback & Navigation";
    }

    @Override
    public void addTo(final Activity activity, LinearLayout container) {
        final SettingsUi.ToggleRow[] row = new SettingsUi.ToggleRow[1];
        row[0] = SettingsUi.toggle(activity, container,
                "Start streams in split view", "DEFAULT SPLIT VIEW",
                "Open video and chat side by side instead of an overlay.",
                stateText(), ChatSplitPrefs.isEnabled(), checked -> {
                    ChatSplitPrefs.setEnabled(checked);
                    row[0].setState(stateText());
                });
    }

    private static String stateText() {
        return ChatSplitPrefs.isEnabled()
                ? "On: streams open in video/chat split view."
                : "Off: streams open with the small overlay chat.";
    }
}
