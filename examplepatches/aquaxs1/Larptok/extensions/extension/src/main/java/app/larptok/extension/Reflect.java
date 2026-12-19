package app.larptok.extension;

import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;

/** Cached field reads on TikTok's models, whose field names are their JSON names. */
public final class Reflect {
    private static final Object MISSING = new Object();
    private static final ConcurrentHashMap<String, Object> FIELDS = new ConcurrentHashMap<String, Object>();

    private Reflect() {
    }

    public static Field field(Class<?> owner, String name) {
        String key = owner.getName() + '#' + name;
        Object cached = FIELDS.get(key);
        if (cached == null) {
            cached = find(owner, name);
            FIELDS.put(key, cached == null ? MISSING : cached);
        }
        return cached == MISSING ? null : (Field) cached;
    }

    private static Field find(Class<?> owner, String name) {
        for (Class<?> type = owner; type != null && type != Object.class; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    public static Object get(Object target, String name) {
        if (target == null) return null;
        Field field = field(target.getClass(), name);
        if (field == null) return null;
        try {
            return field.get(target);
        } catch (Throwable t) {
            return null;
        }
    }

    public static String string(Object target, String name) {
        Object value = get(target, name);
        return value instanceof String ? (String) value : null;
    }

    /** A long field, or [fallback] when it is missing. */
    public static long longValue(Object target, String name, long fallback) {
        Object value = get(target, name);
        return value instanceof Number ? ((Number) value).longValue() : fallback;
    }
}
