package app.onlynazril.extension.tiktok.internal;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Minimal reflection helper — no HookStatus dependency to keep extension
 * standalone (always-on patch doesn't need diagnostic counters).
 * <p>
 * A lookup that fails is cached too. Without that the walk up the class hierarchy ran again on
 * every call, and the feed asks for four signals per item: an item whose payload has no
 * {@code isSoftAd} paid a failed {@code getDeclaredMethod} per item, per page, for the life of the
 * process. The miss is remembered in the same map as a hit, keyed by the same string, so both
 * paths cost one map read after the first call.
 * <p>
 * The maps are keyed by class name rather than by {@link Class} so a cached entry cannot hold a
 * class loader alive, and the values are {@link Object} because a lookup result also has to carry
 * the "asked, not there" answer. A field or a method instance is not {@code null} when it exists, so
 * one shared sentinel is enough to tell the two apart.
 */
public final class Reflect {
    private static final Map<String, Object> METHOD_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, Object> FIELD_CACHE = new ConcurrentHashMap<>();

    /** Stands in for "asked and not there", so a missing member is not looked for twice. */
    private static final Object ABSENT = new Object();

    private Reflect() {}

    private static String key(Class<?> c, String n) { return c.getName() + "#" + n; }

    public static Method method(Class<?> type, String name) {
        if (type == null || name == null) return null;
        String k = key(type, name);
        Object cached = METHOD_CACHE.get(k);
        if (cached != null) return cached == ABSENT ? null : (Method) cached;
        Method found = findMethod(type, name);
        METHOD_CACHE.put(k, found == null ? ABSENT : found);
        return found;
    }

    private static Method findMethod(Class<?> type, String name) {
        for (Class<?> cur = type; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            try {
                Method m = cur.getDeclaredMethod(name);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
            } catch (Throwable ignored) {
                // A member the runtime refuses to open is not a member this extension can use.
            }
        }
        try {
            Method m = type.getMethod(name);
            m.setAccessible(true);
            return m;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Field field(Class<?> type, String name) {
        if (type == null || name == null) return null;
        String k = key(type, name);
        Object cached = FIELD_CACHE.get(k);
        if (cached != null) return cached == ABSENT ? null : (Field) cached;
        Field found = findField(type, name);
        FIELD_CACHE.put(k, found == null ? ABSENT : found);
        return found;
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> cur = type; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    public static Object property(Object obj, String getter, String field) {
        if (obj == null) return null;
        Method m = method(obj.getClass(), getter);
        if (m != null) {
            try { return m.invoke(obj); } catch (Throwable ignored) {}
        }
        Field f = field(obj.getClass(), field);
        if (f != null) {
            try { return f.get(obj); } catch (Throwable ignored) {}
        }
        return null;
    }

    public static String string(Object obj, String getter, String field) {
        Object v = property(obj, getter, field);
        return v instanceof String ? (String) v : null;
    }

    public static Object readField(Object obj, String field) {
        if (obj == null) return null;
        Field f = field(obj.getClass(), field);
        if (f != null) try { return f.get(obj); } catch (Throwable ignored) {}
        return null;
    }
}
