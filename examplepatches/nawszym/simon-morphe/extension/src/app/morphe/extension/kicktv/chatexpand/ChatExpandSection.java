package app.morphe.extension.kicktv.chatexpand;

import android.app.Activity;
import android.widget.LinearLayout;

import app.morphe.extension.kicktv.base.MorpheSection;
import app.morphe.extension.kicktv.base.SettingsUi;

/** EXPAND CHAT row in the settings dialog. */
public final class ChatExpandSection implements MorpheSection {

    @Override
    public String category() {
        return "Chat & Appearance";
    }

    @Override
    public void addTo(final Activity activity, LinearLayout container) {
        SettingsUi.toggle(activity, container,
                "Use the full chat panel", "EXPAND CHAT",
                "Hides the Join the Chat footer so messages reach the bottom.",
                ChatExpandPrefs.isChatExpandEnabled()
                        ? "On: chat fills the freed space."
                        : "Off: the footer button is shown.",
                ChatExpandPrefs.isChatExpandEnabled(),
                checked -> ChatExpandPrefs.setChatExpandEnabled(checked));
    }
}
