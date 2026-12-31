package app.mapsvoice.words;

import android.os.LocaleList;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The patches' texts in the system's language, as Maps' own are: no setting. The same languages as BYD Destroyer Assistant,
 * see {@link WordTable}; English for every other one, and for a text without a translation.
 * <p>
 * Shared by the extension and the Compose cards (prebuilt/livecards), which are built apart.
 * The English text is the key. "Fuel##shortcut" is "Fuel" with a translation of its own: only the part before ## is shown.
 */
public final class Words {
    private static final String NOTE = "##";
    /** The system's languages the words were chosen for, and the words: null in English, which never loads the table. */
    private static volatile Chosen chosen;

    private Words() {
    }

    private static final class Chosen {
        final Object from;
        final Map<String, String> words;

        Chosen(Object from, Map<String, String> words) {
            this.from = from;
            this.words = words;
        }
    }

    /** [english] in the system's language. A text that isn't in the table (a name, an already translated one) stays as it is. */
    public static String t(String english) {
        if (english == null) return null;
        String found = null;
        try {
            Map<String, String> words = words();
            if (words != null) found = words.get(english);
        } catch (Throwable ignored) {
        }
        if (found != null) return found;
        int note = english.indexOf(NOTE);
        return note < 0 ? english : english.substring(0, note);
    }

    /** The same with values in it: "{0}" is the first one. */
    public static String t(String english, Object... values) {
        return fill(t(english), values);
    }

    /** Each of [english], in a new array. */
    public static String[] all(String... english) {
        String[] said = new String[english.length];
        for (int i = 0; i < said.length; i++) said[i] = t(english[i]);
        return said;
    }

    static String fill(String text, Object... values) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int n = c == '{' && i + 2 < text.length() && text.charAt(i + 2) == '}' ? text.charAt(i + 1) - '0' : -1;
            if (n >= 0 && n < values.length) {
                b.append(values[n]);
                i += 2;
            } else b.append(c);
        }
        return b.toString();
    }

    private static Map<String, String> words() {
        LocaleList now = LocaleList.getDefault();
        Chosen last = chosen;
        if (last != null && now.equals(last.from)) return last.words;
        int column = 0;
        for (int i = 0; i < now.size() && column == 0; i++) {
            column = column(now.get(i));
            if ("en".equals(now.get(i).getLanguage())) break;
        }
        Map<String, String> words = column == 0 ? null : column(column);
        chosen = new Chosen(now, words);
        return words;
    }

    static Map<String, String> column(int column) {
        String[][] rows = WordTable.rows();
        Map<String, String> words = new HashMap<>(rows.length * 2);
        for (String[] row : rows) words.put(row[0], row[column]);
        return words;
    }

    /** [locale]'s place in the rows of {@link WordTable}; 0 without one. */
    static int column(Locale locale) {
        switch (locale.getLanguage()) {
            case "es":
                return 1;
            case "in":   // Android's old and new code for Indonesian
            case "id":
                return 2;
            case "pt":
                return 3;
            case "ru":
                return 4;
            case "th":
                return 5;
            case "zh":
                String script = locale.getScript(), country = locale.getCountry();
                boolean traditional = script.isEmpty() ? "TW".equals(country) || "HK".equals(country) || "MO".equals(country)
                        : "Hant".equals(script);
                return traditional ? 0 : 6;
            default:
                return 0;
        }
    }
}
