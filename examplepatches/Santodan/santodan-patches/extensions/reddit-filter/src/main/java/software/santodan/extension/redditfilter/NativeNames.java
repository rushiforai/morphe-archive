package software.santodan.extension.redditfilter;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Translates the reviewed Reddit 2026.52.0 names used in this extension to those of the installed
 * build. The version-independent patches write the mapping they resolved into {@link #data()};
 * without it every name is used as written.
 */
final class NativeNames {
    private static final Map<String, String> TYPES = new HashMap<>();
    /** By canonical class and by actual class, as "class member". */
    private static final Map<String, String> MEMBERS = new HashMap<>(), FIELDS = new HashMap<>();
    private static final Map<String, String> LISTS = new HashMap<>();
    private static boolean mapped;

    static { load(data()); }

    private static void load(String data) {
        mapped = !data.isEmpty();
        for (String line : data.split("\n")) {
            String[] part = line.split(" ");
            if (part[0].equals("C")) TYPES.put(part[1], part[2]);
            else if (part[0].equals("M")) {
                MEMBERS.put(part[1] + " " + part[3], part[4]);
                FIELDS.put(part[2] + " " + part[3], part[4]);
            } else if (part[0].equals("S")) {
                TYPES.put(part[1] + " " + part[2], part[3]);
                MEMBERS.put(part[1] + " " + part[2], part[4]);
            } else if (part[0].equals("L")) LISTS.put(part[1], part[2]);
        }
    }

    private NativeNames() {}

    /** Replaced while patching. See RedditNames.runtimeData() for the format. */
    static String data() { return ""; }

    /** An unresolved name becomes one that cannot exist, so it never matches an unrelated class. */
    static String type(String canonical) {
        return mapped ? TYPES.getOrDefault(canonical, "unresolved." + canonical) : canonical;
    }

    static boolean is(Object value, String canonical) {
        return value != null && value.getClass().getName().equals(type(canonical));
    }

    static Class<?> find(String canonical) throws ClassNotFoundException { return Class.forName(type(canonical)); }

    /** The utility class holding a static helper. */
    static Class<?> owner(String canonical, String helper) throws ClassNotFoundException {
        return Class.forName(mapped ? type(canonical + " " + helper) : canonical);
    }

    static String member(String canonicalClass, String canonicalName) {
        return mapped ? MEMBERS.getOrDefault(canonicalClass + " " + canonicalName, "unresolved") : canonicalName;
    }

    /** The field of a loaded class that corresponds to a canonical field name. */
    static String field(Class<?> type, String canonicalName) throws NoSuchFieldException {
        if (!mapped) return canonicalName;
        String actual = FIELDS.get(type.getName() + " " + canonicalName);
        if (actual == null) throw new NoSuchFieldException("unresolved " + type.getName() + "." + canonicalName);
        return actual;
    }

    static List<String> list(String key, String canonical) {
        return Arrays.asList((mapped ? LISTS.getOrDefault(key, "") : canonical).split(","));
    }
}
