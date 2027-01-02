package app.lowmist.extension.telegramx.messages;

import app.lowmist.extension.telegramx.settings.Settings;

@SuppressWarnings("unused")
public final class HideChannelButtonPatch {

    // What the button does. Others are to join a channel, and to unpin all messages.
    private static final int ACTION_MUTE = 2;
    private static final int ACTION_DISCUSS = 4;

    private HideChannelButtonPatch() {
    }

    /**
     * Injection point. Called when the button at the bottom of a chat is about to appear or change.
     */
    public static boolean isVisible(int action) {
        return (action != ACTION_MUTE && action != ACTION_DISCUSS) || !Settings.HIDE_CHANNEL_BUTTON.get();
    }
}
