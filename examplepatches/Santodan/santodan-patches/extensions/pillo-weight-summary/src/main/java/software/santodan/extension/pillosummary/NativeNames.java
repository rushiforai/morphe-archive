package software.santodan.extension.pillosummary;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * R8/app names of the running Pillo release, keyed by their reviewed 0.6.27 name.
 *
 * <p>The version-pinned patches leave {@link #table()} empty, so every lookup returns the given name and the
 * runtime keeps its own per-release handling. The "any version" patches resolve each name from the original DEX
 * while patching and replace the literal in {@link #table()} with {@code key=value} lines. A lookup the patch did
 * not resolve fails instead of falling back to a 0.6.27 name.
 */
final class NativeNames {
    private static Map<String, String> names;
    private NativeNames() {}

    /** The patch replaces this one string literal; keep the method a plain constant return. */
    static String table() { return ""; }

    private static synchronized Map<String, String> names() {
        if (names == null) names = parse(table());
        return names;
    }
    static Map<String, String> parse(String table) {
        if (table.isEmpty()) return Collections.emptyMap();
        Map<String, String> result = new HashMap<>();
        for (String line : table.split("\n")) {
            int separator = line.indexOf('=');
            if (separator < 1) throw new IllegalStateException("Damaged Pillo name table");
            result.put(line.substring(0, separator), line.substring(separator + 1));
        }
        return result;
    }

    /** True when an "any version" patch resolved this build. */
    static boolean resolved() { return !names().isEmpty(); }

    private static String find(String key, String fallback) {
        if (!resolved()) return fallback;
        String value = names().get(key);
        if (value == null) throw new IllegalStateException("Unresolved Pillo name " + key);
        return value;
    }
    /** Class name for a 0.6.27 class name. */
    static String type(String name) { return find(name, name); }
    /** Method or field name for a 0.6.27 member. */
    static String member(String owner, String name) { return find(owner + "." + name, name); }
    /** Resolved non-name fact, for example a schema version. */
    static String fact(String key, String fallback) { return find("#" + key, fallback); }
    static int number(String key, int fallback) { return Integer.parseInt(fact(key, String.valueOf(fallback))); }
}
