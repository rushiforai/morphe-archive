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
            Object app = notification.getClass().getField("appLabel").get(notification);
            String shown = title == null ? "" : title.toString().trim();
            String chat = normalize(shown);
            for (String name : names(chats)) {
                if (matches(chat, name)) {
                    log("quiet chats: no popup for \"" + shown + "\" (" + app + ")");
                    return true;
                }
            }
            // Only the chat's name, never the message, so a name that doesn't match can be checked.
            log("quiet chats: popup for \"" + shown + "\" (" + app + "), not on the list " + parsedList());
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
                String name = normalize(part);
                if (!name.isEmpty()) list.add(name);
            }
            names = list.toArray(new String[0]);
        }
        return names;
    }

    /**
     * Lower case, without invisible formatting characters. WhatsApp puts a left-to-right mark
     * (U+200E) before a chat's name once it bundles messages: "\u200EARUK (2 berichten)".
     */
    private static String normalize(String text) {
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); ) {
            int c = text.codePointAt(i);
            if (Character.getType(c) != Character.FORMAT) out.appendCodePoint(c);
            i += Character.charCount(c);
        }
        return out.toString().trim().toLowerCase(Locale.ROOT);
    }

    private static String parsedList() {
        StringBuilder out = new StringBuilder("[");
        for (int i = 0; i < names.length; i++) {
            if (i > 0) out.append(", ");
            out.append('"').append(names[i]).append('"');
        }
        return out.append(']').toString();
    }

    private static void log(String message) {
        Log.i("DutchPharaoh", message);
        try {
            Class.forName("app.seb3thehacker.gearslip.GearslipLog")
                    .getMethod("write", String.class, String.class, String.class)
                    .invoke(null, "I", message, "APP");
        } catch (Throwable ignored) {
        }
    }
}
