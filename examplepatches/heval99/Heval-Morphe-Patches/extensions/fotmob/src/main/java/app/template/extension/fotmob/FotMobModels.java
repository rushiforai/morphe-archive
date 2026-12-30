package app.template.extension.fotmob;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The (R8-renamed) field names of FotMob's data models ({@code com.fotmob.models.*}) that the
 * Spoiler-free, list filter, Copy match details and Copy match statistics hooks read through reflection, and the names of the few
 * getters they call ({@code League.shownName}).
 *
 * <p>Keys are {@code Class.fieldName} with the field name FotMob used before R8 renamed them (242:
 * {@code Match.HomeTeam}, {@code League.rawCountryCode}). The patch resolves every field at patch
 * time from semantic anchors (toString labels, unique types, getter shapes), fails the patch when a
 * field has no or several candidates, and rewrites {@link #spoilerNames()}, {@link #filterNames()},
 * {@link #copyNames()} and {@link #statisticsNames()} to {@code key=name;key=name}. A patch that is not applied leaves its stub empty. While all
 * stubs are empty (an unpatched extension, unit tests) every key stands for the field of the same name.
 * Once one is filled, a key none of them knows throws, so a missing resolution shows as a failure
 * instead of reading the wrong field.
 */
final class FotMobModels {
    private static final ConcurrentHashMap<String, Field> FIELDS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Method> METHODS = new ConcurrentHashMap<>();
    private static volatile Map<String, String> names;

    private FotMobModels() {
    }

    /** Patched by Spoiler-free mode: the fields its checks read. Empty when not patched. */
    static String spoilerNames() {
        return "";
    }

    /** Patched by the list filters (countries, competitions, finished matches): the fields they read. Empty when not patched. */
    static String filterNames() {
        return "";
    }

    /** Patched by Copy match details: the fields of a match it copies. Empty when not patched. */
    static String copyNames() {
        return "";
    }

    /**
     * Patched by Copy match statistics: the fields of a match it names, and the classes ({@code StatRow.class}) and
     * fields of the statistics rows. Empty when not patched.
     */
    static String statisticsNames() {
        return "";
    }

    static Map<String, String> parse(String... encoded) {
        Map<String, String> map = new HashMap<>();
        for (String part : encoded) {
            if (part == null || part.isEmpty()) continue;
            for (String entry : part.split(";")) {
                int eq = entry.indexOf('=');
                if (eq <= 0 || eq == entry.length() - 1) throw new IllegalStateException("bad model name entry");
                map.put(entry.substring(0, eq), entry.substring(eq + 1));
            }
        }
        return map;
    }

    private static Map<String, String> names() {
        Map<String, String> current = names;
        if (current == null) names = current = parse(spoilerNames(), filterNames(), copyNames(), statisticsNames());
        return current;
    }

    /** The runtime field name of {@code key} ("League.rawCountryCode"); throws when the patch did not resolve it. */
    static String name(String key) {
        return name(names(), key);
    }

    static String name(Map<String, String> names, String key) {
        if (names.isEmpty()) return key.substring(key.indexOf('.') + 1);
        String name = names.get(key);
        if (name == null) throw new IllegalStateException("model field not resolved: " + key);
        return name;
    }

    /** The accessible field of {@code owner} that {@code key} names. */
    static Field field(Class<?> owner, String key) throws Exception {
        String cacheKey = owner.getName() + '#' + key;
        Field field = FIELDS.get(cacheKey);
        if (field == null) {
            field = owner.getDeclaredField(name(key));
            field.setAccessible(true);
            FIELDS.put(cacheKey, field);
        }
        return field;
    }

    /** The accessible method of {@code owner} that {@code key} names. */
    static Method method(Class<?> owner, String key, Class<?>... parameters) throws Exception {
        String cacheKey = owner.getName() + '#' + key;
        Method method = METHODS.get(cacheKey);
        if (method == null) {
            method = owner.getDeclaredMethod(name(key), parameters);
            method.setAccessible(true);
            METHODS.put(cacheKey, method);
        }
        return method;
    }
}
