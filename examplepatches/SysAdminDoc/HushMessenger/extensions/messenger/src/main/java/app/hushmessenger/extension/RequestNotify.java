package app.hushmessenger.extension;

/**
 * Notify for message requests. Messenger's new-message check ends with no notification for a chat in the PENDING folder
 * (Message requests) or the OTHER folder (the requests it filtered), since only an INBOX chat gets through it. With the
 * switch on, those two folders go through the check as INBOX, the same way Notify for restricted chats lets a
 * restricted chat through, so the mute and the other checks still run. SPAM stays quiet. Only that local read changes:
 * the chat stays in Message requests until it's accepted, and nothing is sent anywhere.
 */
final class RequestNotify {
    static final String KEY = "request_notify";
    private static volatile boolean logged;

    private RequestNotify() {}

    /** Whether a chat in [folder], an enum constant's name, notifies like an inbox chat right now. */
    static boolean notifies(String folder) {
        return ("PENDING".equals(folder) || "OTHER".equals(folder)) && Settings.enabled(KEY);
    }

    /** A request just went through as an inbox chat: one line in the log, so a phone check can tell it got this far. */
    static void passed() {
        if (logged) return;
        logged = true;
        android.util.Log.i("HushMessenger", "request_notify: a message request goes through the same checks as an inbox chat");
    }

    static void resetForTests() { logged = false; }
}
