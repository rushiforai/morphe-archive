package app.template.extension.waze;

import java.util.HashMap;
import java.util.Map;

/**
 * The names of Waze's own classes, methods and fields in the version that was patched.
 *
 * They are minified again for each version of Waze. The patches find them in the app by what does not
 * change, and write them into this class. Classes have the name that they have in Waze's source, or a
 * name of our own if that is not known. Each patch only adds the names that it needs.
 */
final class WazeNames {
    private static final Map<String, String> NAMES = new HashMap<>();

    static {
        fill();
    }

    private WazeNames() {
    }

    /** The patches add a call for each name here. They need the two registers that this call uses. */
    private static void fill() {
        put("key", "name");
    }

    private static void put(String key, String name) {
        NAMES.put(key, name);
    }

    static String get(String key) {
        String name = NAMES.get(key);
        if (name == null) throw new IllegalStateException("The patch did not find " + key);
        return name;
    }

    static boolean has(String key) {
        return NAMES.containsKey(key);
    }

    static Class<?> type(String key) throws ClassNotFoundException {
        return Class.forName(get(key));
    }
}
