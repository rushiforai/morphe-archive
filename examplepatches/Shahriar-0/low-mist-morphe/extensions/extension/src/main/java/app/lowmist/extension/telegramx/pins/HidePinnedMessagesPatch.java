package app.lowmist.extension.telegramx.pins;

import android.content.SharedPreferences;

import java.util.LinkedHashSet;
import java.util.Set;

import app.lowmist.extension.telegramx.settings.Settings;
import app.morphe.extension.shared.Logger;

/**
 * Starts each chat as if the user already closed its pinned messages. The app remembers for each chat which pinned
 * message was closed last, and shows "Pinned message" in the menu of the chat to open them again.
 * <p>
 * Chats where the user does that are remembered here, until the pinned messages of the chat are closed again.
 */
@SuppressWarnings("unused")
public final class HidePinnedMessagesPatch {

    private static final String SEPARATOR = "\n";

    private HidePinnedMessagesPatch() {
    }

    /**
     * Injection point. Called instead of {@link SharedPreferences#getLong}.
     *
     * @param preferences The preferences of the app.
     * @param key         Has the account and the chat.
     * @return The newest pinned message that the user closed.
     */
    public static long getClosedMessageId(SharedPreferences preferences, String key, long defaultValue) {
        try {
            if (Settings.HIDE_PINNED_MESSAGES.get() && !getOpenedChats().contains(key)) {
                return Long.MAX_VALUE;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "getClosedMessageId failure", ex);
        }
        return preferences.getLong(key, defaultValue);
    }

    /**
     * Injection point. The user opened the pinned messages from the menu.
     */
    public static void onPinnedMessagesOpened(String key) {
        update(key, true);
    }

    /**
     * Injection point. The user closed the pinned messages.
     */
    public static void onPinnedMessagesClosed(String key) {
        update(key, false);
    }

    private static synchronized void update(String key, boolean opened) {
        try {
            Set<String> chats = getOpenedChats();
            if (opened ? chats.add(key) : chats.remove(key)) {
                Settings.OPENED_PINNED_MESSAGES.save(String.join(SEPARATOR, chats));
            }
        } catch (Exception ex) {
            Logger.printException(() -> "update failure", ex);
        }
    }

    private static Set<String> getOpenedChats() {
        Set<String> chats = new LinkedHashSet<>();
        for (String key : Settings.OPENED_PINNED_MESSAGES.get().split(SEPARATOR)) {
            if (!key.isEmpty()) chats.add(key);
        }
        return chats;
    }
}
