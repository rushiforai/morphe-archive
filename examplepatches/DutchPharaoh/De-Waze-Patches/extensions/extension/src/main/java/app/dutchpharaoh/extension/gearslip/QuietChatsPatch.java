package app.dutchpharaoh.extension.gearslip;

import android.util.Log;

import java.util.Locale;

/**
 * Keeps messages from chosen chats off the car screen's popup. They still land in Gearslip's
 * notifications list: they are posted as "quiet", the way Gearslip posts what isn't worth a popup.
 */
@SuppressWarnings("unused")
public final class QuietChatsPatch {
    private static String parsedFrom;
    private static String[] names = new String[0];

    private QuietChatsPatch() {
    }

    /**
     * @param notification an app.seb3thehacker.gearslip.notify.CarNotification
     * @param chats        the chat names from the patch option, separated by commas
     */
    public static boolean quiet(Object notification, boolean quiet, String chats) {
        if (quiet || chats == null || chats.trim().isEmpty()) return quiet;
        try {
            Object title = notification.getClass().getField("title").get(notification);
            if (title == null) return false;
            String chat = title.toString().trim().toLowerCase(Locale.ROOT);
            for (String name : names(chats)) {
                if (matches(chat, name)) return true;
            }
        } catch (Throwable t) {
            Log.e("DutchPharaoh", "quiet chats", t);
        }
        return false;
    }

    /** "Family" matches the title "Family", and also "Family (3 messages)" or "Family: Anna". */
    private static boolean matches(String chat, String name) {
        if (chat.equals(name)) return true;
        if (!chat.startsWith(name)) return false;
        char next = chat.charAt(name.length());
        return next == ' ' || next == '(' || next == ':' || next == '@';
    }

    private static synchronized String[] names(String chats) {
        if (!chats.equals(parsedFrom)) {
            parsedFrom = chats;
            java.util.List<String> list = new java.util.ArrayList<>();
            for (String part : chats.split(",")) {
                String name = part.trim().toLowerCase(Locale.ROOT);
                if (!name.isEmpty()) list.add(name);
            }
            names = list.toArray(new String[0]);
        }
        return names;
    }
}
