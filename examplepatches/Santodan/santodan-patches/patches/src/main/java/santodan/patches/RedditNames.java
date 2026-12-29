package santodan.patches;

import java.util.*;

/**
 * Names of one Reddit build, keyed by the reviewed 2026.52.0 ("canonical") names. The patch reads
 * descriptors from it, and {@link #runtimeData()} hands the same mapping to the extension.
 */
final class RedditNames {
    private final Map<String, String> types = new TreeMap<>();
    private final Map<String, String> members = new TreeMap<>();
    private final Map<String, String> helpers = new TreeMap<>();
    private final Map<String, String> lists = new TreeMap<>();
    /** Hook role to the exact method it applies to, as owner->name(parameters)result. */
    private final Map<String, List<String>> hooks = new TreeMap<>();

    void type(String canonical, String actual) { put(types, canonical, actual); }

    void member(String canonicalType, String canonicalName, String actual) {
        if (!types.containsKey(canonicalType)) throw new IllegalArgumentException("Unmapped type " + canonicalType);
        put(members, canonicalType + "->" + canonicalName, actual);
    }

    /** A static helper; R8 may move each one to a different utility class. */
    void helper(String canonicalType, String canonicalName, String actualType, String actualName) {
        put(helpers, canonicalType + "->" + canonicalName, actualType + "->" + actualName);
    }

    void list(String key, List<String> values) { put(lists, key, String.join(",", values)); }

    void hook(String role, List<String> methods) {
        if (hooks.put(role, methods) != null) throw new IllegalArgumentException("Duplicate hook " + role);
    }

    private static void put(Map<String, String> target, String key, String value) {
        if (value == null) throw new IllegalArgumentException("No value for " + key);
        String previous = target.put(key, value);
        if (previous != null && !previous.equals(value))
            throw new IllegalArgumentException(key + " maps to both " + previous + " and " + value);
    }

    String type(String canonical) {
        String actual = types.get(canonical);
        if (actual == null) throw new IllegalArgumentException("Unresolved type " + canonical);
        return actual;
    }

    String member(String canonicalType, String canonicalName) {
        String actual = members.get(canonicalType + "->" + canonicalName);
        if (actual == null) throw new IllegalArgumentException("Unresolved member " + canonicalType + "->" + canonicalName);
        return actual;
    }

    List<String> hooks(String role) {
        List<String> actual = hooks.get(role);
        if (actual == null) throw new IllegalArgumentException("Unresolved hook " + role);
        return actual;
    }

    Map<String, String> types() { return Collections.unmodifiableMap(types); }
    Map<String, String> members() { return Collections.unmodifiableMap(members); }
    Map<String, String> helpers() { return Collections.unmodifiableMap(helpers); }
    Map<String, String> lists() { return Collections.unmodifiableMap(lists); }
    Map<String, List<String>> hooks() { return Collections.unmodifiableMap(hooks); }

    static String binaryName(String descriptor) {
        return descriptor.substring(1, descriptor.length() - 1).replace('/', '.');
    }

    /**
     * One entry per line for the extension:
     * "C canonical actual", "M canonicalClass actualClass canonicalMember actualMember",
     * "S canonicalClass canonicalMember actualClass actualMember", "L key a,b,c".
     */
    String runtimeData() {
        StringBuilder result = new StringBuilder();
        for (Map.Entry<String, String> entry : types.entrySet())
            result.append("C ").append(binaryName(entry.getKey())).append(' ').append(binaryName(entry.getValue())).append('\n');
        for (Map.Entry<String, String> entry : members.entrySet()) {
            int split = entry.getKey().indexOf("->");
            String type = entry.getKey().substring(0, split);
            result.append("M ").append(binaryName(type)).append(' ').append(binaryName(type(type))).append(' ')
                .append(entry.getKey().substring(split + 2)).append(' ').append(entry.getValue()).append('\n');
        }
        for (Map.Entry<String, String> entry : helpers.entrySet()) {
            String[] canonical = entry.getKey().split("->"), actual = entry.getValue().split("->");
            result.append("S ").append(binaryName(canonical[0])).append(' ').append(canonical[1]).append(' ')
                .append(binaryName(actual[0])).append(' ').append(actual[1]).append('\n');
        }
        for (Map.Entry<String, String> entry : lists.entrySet())
            result.append("L ").append(entry.getKey()).append(' ').append(entry.getValue()).append('\n');
        return result.toString();
    }
}
