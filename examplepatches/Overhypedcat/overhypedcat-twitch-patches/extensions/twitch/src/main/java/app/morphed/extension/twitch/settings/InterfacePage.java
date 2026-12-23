package app.morphed.extension.twitch.settings;

import android.app.Activity;

import app.morphed.extension.twitch.ui.InterfacePrelude;

/** What's hidden on Twitch's own screens, each off until switched on. */
public final class InterfacePage {
    static final SwitchesPage PAGE = new SwitchesPage("Interface", new String[][]{
            {PatchSettings.HIDE_STORIES, "Hide stories", "Removes the row of stories at the top of Home."},
            {PatchSettings.HIDE_PLAYER_GIFTS, "Hide gift and subscribe beside full screen chat",
                    "Removes the Gift a Sub and Subscribe buttons over the video when chat sits beside it in full screen."},
            {PatchSettings.HIDE_CHAT_TOP, "Hide banners above chat",
                    "Removes top gifters, the hype train, predictions, polls and the pinned message above chat."},
            {PatchSettings.HIDE_CELEBRATIONS, "Hide on-screen celebrations",
                    "Removes celebration animations over the stream and the effects on power-up messages in chat."},
            {PatchSettings.HIDE_CHAT_MODE_MESSAGE, "Hide chat mode messages",
                    "Removes the message that names the chat layout when a double tap on the stream switches it."},
    });

    private InterfacePage() {
    }

    public static void show(Activity activity) {
        // (what's left out before layout: Twitch's screens restart)
        PAGE.show(activity, InterfacePrelude::applyChanges);
    }

    static String summary() {
        return PAGE.summary(InterfacePrelude.problem());
    }
}
