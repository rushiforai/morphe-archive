package app.hushmessenger.extension;

import android.util.Log;

import java.util.concurrent.ConcurrentHashMap;

/**
 * The chat list's "n new messages" line for a chat read on this phone (#395). Messenger's own unread count never heard
 * about that read, so the first message after it showed as every message since the chat was last read on Messenger's
 * side. Here the line counts only what came in after the read on this phone: one new message shows as itself, the way
 * Messenger shows one, and two or more show as that many.
 *
 * The part read here is Messenger's count at the last moment the chat answered read on this phone, which the line's own
 * look at the unread answer hands over. It's kept in memory only: after a restart the first look at a chat that still
 * reads as read here sets it again.
 */
public final class UnreadLine {
    private static final ConcurrentHashMap<String, Long> readHere = new ConcurrentHashMap<>();
    private static volatile boolean logged;

    private UnreadLine() {}

    static void resetForTests() {
        readHere.clear();
        logged = false;
    }

    /** The line asked the unread answer and got [unread] (0 for read). A chat read on this phone has all of [count] read. */
    public static void asked(Object chat, long count, int unread) {
        try {
            if (chat == null || unread != 0 || !Settings.readHereOn()) return;
            String key = String.valueOf(chat);
            if (Settings.localReadMarks().containsKey(key)) readHere.put(key, count);
        } catch (RuntimeException error) {
            Settings.hookFailed(Settings.LOCAL_READ_KEY, "Can't note the count a chat had when it was read on this phone", error);
        }
    }

    /** What the line counts for a chat that's unread again: Messenger's [count] less what was read here. */
    public static long count(Object chat, long count) {
        try {
            if (chat == null || !Settings.readHereOn()) return count;
            String key = String.valueOf(chat);
            Long read = readHere.get(key);
            if (read == null) return count;
            if (count < read || !Settings.localReadMarks().containsKey(key)) {
                // Messenger's count went down, so the chat was read for real somewhere, or it went back to unread
                // here: either way Messenger's own count is the right one again.
                readHere.remove(key, read);
                return count;
            }
            if (!logged) {
                logged = true;
                Log.i("HushMessenger", "local_read: the new messages line counts from the read on this phone");
            }
            return count - read;
        } catch (RuntimeException error) {
            Settings.hookFailed(Settings.LOCAL_READ_KEY, "Can't count a chat's new messages from the read on this phone", error);
            return count;
        }
    }
}
