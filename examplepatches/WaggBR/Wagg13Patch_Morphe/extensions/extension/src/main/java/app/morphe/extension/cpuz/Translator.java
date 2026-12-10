package app.morphe.extension.cpuz;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.cpuz.lang.Languages;

/**
 * Translates the texts CPU-Z hard-codes in its own code (tab titles, row labels such as "Device",
 * "Battery", "Model", "Root Access" and a few row values such as "Yes"/"No"/"Charging").
 *
 * <p>The target language is the phone language ("auto") unless the patch option forces one.
 * Anything without a translation is returned untouched, so these methods are safe to call on any string
 * and never throw.
 */
@SuppressWarnings("unused")
public final class Translator {
    private Translator() {}

    /** Texts that are also translated when they show up as a row value. Dynamic values never match. */
    private static final Set<String> VALUE_KEYS = new HashSet<>(Arrays.asList(
            "Yes",
            "No",
            "Unknown",
            "Cold",
            "Unspecified Failure",
            "Over Voltage",
            "Dead",
            "Overheat",
            "Good",
            "Wireless",
            "USB Port",
            "AC Charger",
            "Charging",
            "Discharging",
            "Not Charging",
            "Full",
            "stopped",
            "Battery"
    ));

    private static final class Table {
        final String key;
        final Map<String, String> map; // null = leave the text as is

        Table(String key, Map<String, String> map) {
            this.key = key;
            this.map = map;
        }
    }

    private static volatile Table current;

    /** Replaced by the "Translate interface" patch with the chosen language; "auto" follows the system. */
    private static String configuredLanguage() {
        return "auto";
    }

    /** Language forced by the patch option, as a supported tag, or null when following the system. */
    public static String forcedLanguage() {
        try {
            String configured = configuredLanguage();
            if (configured == null) return null;
            configured = configured.trim();
            if (configured.isEmpty() || "auto".equalsIgnoreCase(configured)) return null;
            return Languages.canonical(configured);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Map<String, String> table() {
        String forced = forcedLanguage();
        String tag = forced != null ? forced : Languages.match(Locale.getDefault());
        String key = tag == null ? "-" : tag;
        Table table = current;
        if (table == null || !table.key.equals(key)) {
            table = new Table(key, tag == null ? null : Languages.load(tag));
            current = table;
        }
        return table.map;
    }

    /** Translates a tab title / row label. Unknown or dynamic text (sensor names, ...) is returned as is. */
    public static String label(String text) {
        try {
            if (text == null || text.isEmpty()) return text;
            Map<String, String> map = table();
            if (map == null) return text;

            String exact = map.get(text);
            if (exact != null) return exact;

            // "Thermal sensor <name>"
            String thermal = "Thermal sensor ";
            if (text.startsWith(thermal)) {
                String prefix = map.get("Thermal sensor");
                if (prefix != null) return prefix + " " + text.substring(thermal.length());
            }

            // "L1 Cache", "L2 I-Cache", "L1 D-Cache"
            if (text.length() > 3 && text.charAt(0) == 'L') {
                int space = text.indexOf(' ');
                if (space > 1 && isDigits(text, 1, space)) {
                    String kind = map.get(text.substring(space + 1));
                    if (kind != null) return text.substring(0, space) + " " + kind;
                }
            }
            return text;
        } catch (Throwable t) {
            return text;
        }
    }

    /** Translates a row value, but only the fixed words CPU-Z itself produces (Yes, No, Charging, ...). */
    public static String value(String text) {
        try {
            if (text == null || !VALUE_KEYS.contains(text)) return text;
            Map<String, String> map = table();
            if (map == null) return text;
            String translated = map.get(text);
            return translated != null ? translated : text;
        } catch (Throwable t) {
            return text;
        }
    }

    private static boolean isDigits(String s, int from, int to) {
        if (from >= to) return false;
        for (int i = from; i < to; i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }
}
