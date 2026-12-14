package app.template.extension.firefoxfocus;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * The Android Components classes and members the add-on menu reads. Since Focus 162.0 R8 renames
 * them (BrowserState is jg0, WebExtensionState wx8, ...), so the patch resolves them from Focus's
 * own code and writes them into {@link #table()} as "key=value;key=value": Java class names
 * (Class.forName form) and field or method names. Keys: see FocusSymbols.kt in the patches.
 */
@SuppressWarnings("unused")
public final class FocusSymbols {
    private static volatile Map<String, String> symbols;

    private FocusSymbols() {
    }

    /**
     * The resolved symbols, or "" when unpatched. Rewritten at patch time to
     * {@code return "<table>"}; keep it a plain static String getter without overloads.
     */
    public static String table() {
        return "";
    }

    /** "a=b;c=d" to a map; a malformed entry fails, so a bad table is never half-used. */
    static Map<String, String> parse(String table) {
        Map<String, String> map = new HashMap<>();
        if (table == null || table.isEmpty()) return map;
        for (String entry : table.split(";")) {
            int at = entry.indexOf('=');
            if (at <= 0 || at == entry.length() - 1 || entry.indexOf('=', at + 1) >= 0) {
                throw new IllegalArgumentException("malformed symbol entry: " + entry);
            }
            if (map.put(entry.substring(0, at), entry.substring(at + 1)) != null) {
                throw new IllegalArgumentException("duplicate symbol: " + entry.substring(0, at));
            }
        }
        return Collections.unmodifiableMap(map);
    }

    /** The symbol [key]; throws when the patch did not resolve it. */
    static String get(String key) {
        Map<String, String> map = symbols;
        if (map == null) {
            map = parse(table());
            symbols = map;
        }
        String value = map.get(key);
        if (value == null) throw new IllegalStateException("Focus symbol " + key + " was not resolved by the patch");
        return value;
    }
}
