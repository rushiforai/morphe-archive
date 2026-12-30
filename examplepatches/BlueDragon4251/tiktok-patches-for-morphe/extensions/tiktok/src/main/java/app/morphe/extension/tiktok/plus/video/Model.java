package app.morphe.extension.tiktok.plus.video;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/** Resolve only the fixed, read-only model attributes used by the video tools. */
final class Model {
    private Model() {}

    // Feed pages contain many instances of the same four or five models.
    // Remember missing fields too, so checking an alternate version stays cheap.
    private static final Map<Class<?>, Map<String, Object>> CACHE = new HashMap<>();

    private static synchronized Object reader(Class<?> type, String key) {
        Map<String, Object> readers = CACHE.get(type);
        if (readers == null) {
            if (CACHE.size() >= 48) CACHE.clear();
            CACHE.put(type, readers = new HashMap<>());
        }
        if (readers.containsKey(key)) return readers.get(key);
        Object result = null;
        String suffix = Character.toUpperCase(key.charAt(0)) + key.substring(1);
        for (String prefix : new String[] {"get", "is"}) {
            try {
                Method method = type.getMethod(prefix + suffix);
                method.setAccessible(true);
                result = method;
                break;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { }
        }
        if (result == null) {
            for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    Field field = c.getDeclaredField(key);
                    field.setAccessible(true);
                    result = field;
                    break;
                } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { }
            }
        }
        readers.put(key, result);
        return result;
    }

    static Object read(Object object, String... names) {
        if (object == null) return null;
        for (String name : names) {
            try {
                Object reader = reader(object.getClass(), name);
                Object value = reader instanceof Method ? ((Method) reader).invoke(object)
                        : reader instanceof Field ? ((Field) reader).get(object) : null;
                if (value != null && !"".equals(value)) return value;
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { }
        }
        return null;
    }

    static String string(Object object, String... names) {
        Object value = read(object, names);
        return value instanceof CharSequence || value instanceof Number ? value.toString() : "";
    }

    static long number(Object object, String... names) {
        Object value = read(object, names);
        if (value instanceof Number) return ((Number) value).longValue();
        if (value instanceof String) {
            try { return Long.parseLong((String) value); }
            catch (NumberFormatException ignored) { }
        }
        return -1L;
    }

    static boolean yes(Object object, String... names) {
        Object value = read(object, names);
        return Boolean.TRUE.equals(value) || (value instanceof Number && ((Number) value).intValue() != 0);
    }
}
