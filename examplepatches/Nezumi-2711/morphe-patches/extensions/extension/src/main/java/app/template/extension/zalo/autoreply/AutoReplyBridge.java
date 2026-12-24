package app.template.extension.zalo.autoreply;

import java.util.List;

import org.json.JSONObject;

/**
 * Typed access to Zalo's obfuscated auto-reply, message and contact classes. Every body is a placeholder the
 * Custom auto replies patch replaces with smali; the default answers make callers do nothing.
 */
final class AutoReplyBridge {
    private AutoReplyBridge() { }

    /** The account's package: 0 is personal, anything else a paid business package (so is this placeholder). */
    static int packageId() {
        return -1;
    }

    /** The lock guarding {@link #templates()}. */
    static Object lock() {
        return AutoReplyBridge.class;
    }

    /** Zalo's live template list (elements for {@link #template}). */
    static List<?> templates() {
        return null;
    }

    /** An {@link AutoReplyRules.Template} copy of one element of {@link #templates()}. */
    static Object template(Object item) {
        return null;
    }

    static long version() {
        return 0;
    }

    /** Zalo's own handlers of a server push: change the list, save it, refresh the screens. */
    static void applyCreate(JSONObject item, long fromVersion, long toVersion) { }

    static void applyUpdate(long id, JSONObject item, long fromVersion, long toVersion) { }

    static void applyDelete(long id, long fromVersion, long toVersion) { }

    /** Forgets the local version and fetches the whole list from the server. */
    static void fetchFromServer() { }

    /** Reports success to whoever sent the request. */
    static void succeed(Object request, JSONObject response) { }

    static boolean isFriend(String uid) {
        return false;
    }

    /** Server clock, millis. */
    static long now() {
        return 0;
    }

    /** The {@code source} an own message was sent with, the same object. */
    static String source(Object message) {
        return null;
    }

    /** The other person of a 1-1 chat, or {@code group_...}. */
    static String thread(Object message) {
        return null;
    }

    static String sender(Object message) {
        return null;
    }

    static boolean isMine(Object message) {
        return false;
    }

    static int type(Object message) {
        return -1;
    }

    /** Server time of the message, millis. */
    static long time(Object message) {
        return 0;
    }

    /** Sends a text the way the notification's quick reply does; false when Zalo refused to build it. */
    static boolean send(String uid, String text, String source) {
        return false;
    }

    /** This account's friends (elements for {@link #contactId} and {@link #contactName}). */
    static List<?> friends() {
        return null;
    }

    static String contactId(Object contact) {
        return null;
    }

    /** URL of the profile picture; may be empty. */
    static String contactAvatar(Object contact) {
        return null;
    }

    /** The nickname this account gave, else the friend's own name. */
    static String contactName(Object contact) {
        return null;
    }
}
