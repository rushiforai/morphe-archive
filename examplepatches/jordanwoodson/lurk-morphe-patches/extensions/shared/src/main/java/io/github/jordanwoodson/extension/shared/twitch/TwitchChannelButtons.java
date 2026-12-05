package io.github.jordanwoodson.extension.shared.twitch;

import java.util.ArrayList;
import java.util.List;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Hide follow and notification buttons (issue 122): the Follow button, the heart that unfollows and the
 * notification bell in the stream info under the native player, and Follow in chat's header.
 *
 * Twitch draws both rows from a state object that holds the list of its buttons. Each button is an object named
 * by its toString (FollowButton, UnfollowIconButton, AllNotificationsIconButton and so on); the patch checks at
 * patch time that those names are still there. The list is filtered as the state is made. With everything off the
 * list goes through untouched.
 */
@SuppressWarnings({"unused", "rawtypes", "unchecked"})
public final class TwitchChannelButtons {
    static final String FOLLOW = "hide_follow_button";
    static final String NOTIFICATIONS = "hide_notification_button";
    /** The follow choice: Twitch's default, only where the viewer follows already, always. */
    static final int FOLLOWED_ONLY = 1;
    static final int ALWAYS = 2;

    private TwitchChannelButtons() {
    }

    /** Injection point: the stream info bar's button state is being made with these buttons. */
    public static ArrayList visible(ArrayList buttons) {
        List kept = filter(buttons);
        return kept == buttons ? buttons : (ArrayList) kept;
    }

    /** Injection point: chat's header button state is being made with these buttons. */
    public static List visible(List buttons) {
        return filter(buttons);
    }

    /** {@code buttons} itself when nothing is hidden, otherwise a copy without the hidden ones. */
    static List filter(List buttons) {
        if (buttons == null || buttons.isEmpty()) return buttons;
        try {
            int follow = Settings.isRegistered(FOLLOW) ? Settings.getInt(FOLLOW) : 0;
            boolean bell = Settings.isRegistered(NOTIFICATIONS) && Settings.isEnabled(NOTIFICATIONS);
            if (follow == 0 && !bell) return buttons;
            ArrayList kept = new ArrayList(buttons.size());
            for (Object button : buttons) {
                if (!hidden(String.valueOf(button), follow, bell)) kept.add(button);
            }
            return kept.size() == buttons.size() ? buttons : kept;
        } catch (RuntimeException e) {
            Logger.d("channel buttons: " + e);
            return buttons;
        }
    }

    static boolean hidden(String name, int follow, boolean bell) {
        switch (name) {
            case "FollowButton":
                // Shown to someone who doesn't follow the channel yet.
                return follow == ALWAYS;
            case "UnfollowIconButton":
                return follow == FOLLOWED_ONLY || follow == ALWAYS;
            case "PersonalizedNotificationsIconButton":
            case "LiveOnlyNotificationsIconButton":
            case "AllNotificationsIconButton":
            case "NoneNotificationsIconButton":
                return bell;
            default:
                return false;
        }
    }
}
