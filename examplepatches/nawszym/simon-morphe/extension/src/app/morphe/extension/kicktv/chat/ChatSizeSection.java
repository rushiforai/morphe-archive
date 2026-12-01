package app.morphe.extension.kicktv.chat;

import android.app.Activity;
import android.widget.LinearLayout;

import app.morphe.extension.kicktv.base.MorpheSection;
import app.morphe.extension.kicktv.base.SettingsUi;

/** CHAT SIZE rows in the settings dialog. */
public final class ChatSizeSection implements MorpheSection {

    @Override
    public String category() {
        return "Chat & Appearance";
    }

    @Override
    public void addTo(final Activity activity, LinearLayout container) {
        final SettingsUi.ChoiceRow[] sizeHolder = new SettingsUi.ChoiceRow[1];
        final SettingsUi.ToggleRow[] stateHolder = new SettingsUi.ToggleRow[1];

        stateHolder[0] = SettingsUi.toggle(activity, container,
                "Resize the chat panel", "CHAT SIZE",
                "Choose how much of the screen chat takes in video/chat view.",
                stateText(), ChatSizePrefs.isChatResizeEnabled(), checked -> {
                    ChatSizePrefs.setChatResizeEnabled(checked);
                    sizeHolder[0].setEnabled(checked);
                    stateHolder[0].setState(stateText());
                });

        sizeHolder[0] = SettingsUi.choice(activity, container,
                "Chat panel size", "CHAT SIZE",
                "Native, Twitch-like or Big. Applies when you next open chat.",
                ChatSizePrefs.getChatSizeLabel(), () -> {
                    int next = ChatSizePrefs.nextChatSizePercent(ChatSizePrefs.getChatSizePercent());
                    ChatSizePrefs.setChatSizePercent(next);
                    sizeHolder[0].setValue(ChatSizePrefs.getChatSizeLabel());
                });
        sizeHolder[0].setEnabled(ChatSizePrefs.isChatResizeEnabled());
    }

    private static String stateText() {
        return ChatSizePrefs.isChatResizeEnabled()
                ? "On: chat uses the " + ChatSizePrefs.getChatSizeLabel() + " layout."
                : "Off: KICK keeps its stock chat width.";
    }
}
