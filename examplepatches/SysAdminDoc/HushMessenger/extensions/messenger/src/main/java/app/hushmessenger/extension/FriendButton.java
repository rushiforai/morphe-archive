package app.hushmessenger.extension;

import java.util.ArrayList;
import java.util.List;

/**
 * Hide Add friend: takes the Add friend button out of a chat's top bar when the chat is with someone you aren't friends
 * with (#207). Messenger builds that button with its own test tag, so it's told apart the way {@link CallButtons} tells
 * the call buttons apart, and it goes ahead of the Mark as read button's placing through {@link MarkReadButton}. The
 * chat's details page keeps its own Add friend row.
 */
public final class FriendButton {
    static final String KEY = "hide_add_friend";
    /** The test tag Messenger gives the top bar's Add friend button on every 588 build. */
    static final String TAG = "friendship_status_button";

    private FriendButton() { }

    /** Whether a top bar button is the Add friend one, by the test tag it keeps. */
    static boolean isAddFriend(Object button) throws IllegalAccessException {
        return button != null && MarkReadButton.hasTag(button, TAG);
    }

    /** The older bar's list is padded with nulls that it skips, so the button's place just goes empty. */
    static void blank(List<Object> buttons) {
        try {
            if (buttons == null || !Settings.enabled(KEY)) return;
            for (int i = 0; i < buttons.size(); i++) {
                if (isAddFriend(buttons.get(i))) buttons.set(i, null);
            }
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't hide the Add friend button", error);
        }
    }

    /** The newer bar's finished list can't change or hold nulls, so a copy comes back. Without the button it's the same list. */
    static List<Object> without(List<Object> buttons) {
        try {
            if (buttons == null || !Settings.enabled(KEY)) return buttons;
            List<Object> kept = new ArrayList<>(buttons.size());
            for (Object held : buttons) {
                if (!isAddFriend(held)) kept.add(held);
            }
            return kept.size() == buttons.size() ? buttons : kept;
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't hide the Add friend button", error);
            return buttons;
        }
    }
}
