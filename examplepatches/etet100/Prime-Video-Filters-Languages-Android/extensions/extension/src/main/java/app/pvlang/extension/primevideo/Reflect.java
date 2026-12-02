package app.pvlang.extension.primevideo;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Cached reflective method calls; also finds non-public methods in the class hierarchy. */
final class Reflect {

    private static final Map<String, Method> CACHE = new ConcurrentHashMap<>();
    /** Lookups that found nothing (same key format as CACHE) – getMethods() is expensive. */
    private static final java.util.Set<String> MISSES = java.util.Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());

    private Reflect() {
    }

    static Object call(Object target, String name, Object... args) throws Exception {
        Method method = find(target.getClass(), name, args);
        if (method == null) {
            throw new NoSuchMethodException(target.getClass().getName() + "#" + name + "/" + args.length);
        }
        return method.invoke(target, args);
    }

    static Object callOrNull(Object target, String name, Object... args) {
        try {
            return call(target, name, args);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Method find(Class<?> type, String name, Object[] args) {
        StringBuilder key = new StringBuilder(type.getName()).append('#').append(name);
        for (Object arg : args) key.append(',').append(arg == null ? "null" : arg.getClass().getName());
        String cacheKey = key.toString();
        Method cached = CACHE.get(cacheKey);
        if (cached != null) return cached;
        if (MISSES.contains(cacheKey)) return null;

        // Public ones first (including those inherited from interfaces), then those declared in the hierarchy.
        for (Method method : type.getMethods()) {
            if (matches(method, name, args)) {
                CACHE.put(cacheKey, method);
                return method;
            }
        }
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (Method method : c.getDeclaredMethods()) {
                if (matches(method, name, args)) {
                    method.setAccessible(true);
                    CACHE.put(cacheKey, method);
                    return method;
                }
            }
        }
        if (MISSES.size() < 2000) MISSES.add(cacheKey); // e.g. filterTiles asking non-title items for getTitleId
        return null;
    }

    private static boolean matches(Method method, String name, Object[] args) {
        if (!method.getName().equals(name)) return false;
        Class<?>[] params = method.getParameterTypes();
        if (params.length != args.length) return false;
        for (int i = 0; i < params.length; i++) {
            if (args[i] == null) {
                if (params[i].isPrimitive()) return false;
                continue;
            }
            if (!box(params[i]).isInstance(args[i])) return false;
        }
        return true;
    }

    private static Class<?> box(Class<?> type) {
        if (!type.isPrimitive()) return type;
        if (type == boolean.class) return Boolean.class;
        if (type == int.class) return Integer.class;
        if (type == long.class) return Long.class;
        if (type == double.class) return Double.class;
        if (type == float.class) return Float.class;
        if (type == short.class) return Short.class;
        if (type == byte.class) return Byte.class;
        return Character.class;
    }
}
