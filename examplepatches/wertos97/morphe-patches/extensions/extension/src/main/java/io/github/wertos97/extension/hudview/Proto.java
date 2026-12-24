package io.github.wertos97.extension.hudview;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/** Small reflection layer over Waze's generated protobuf classes. */
final class Proto {
    private static final Map<String, Method> METHODS = new HashMap<>();

    private Proto() {
    }

    static Object parse(String className, byte[] data) throws Exception {
        if (data == null || data.length == 0) return null;
        Method m = method(loadClass(className), "parseFrom", byte[].class);
        return m.invoke(null, (Object) data);
    }

    static Class<?> loadClass(String name) throws ClassNotFoundException {
        ClassLoader cl = Proto.class.getClassLoader();
        if (cl != null) {
            try {
                return Class.forName(name, false, cl);
            } catch (ClassNotFoundException ignored) {
            }
        }
        return Class.forName(name);
    }

    static Object invoke(Object target, String name) throws Exception {
        if (target == null) return null;
        return method(target.getClass(), name).invoke(target);
    }

    static Object invoke(Object target, String name, Class<?>[] params, Object... args) throws Exception {
        if (target == null) return null;
        return method(target.getClass(), name, params).invoke(target, args);
    }

    static boolean invokeBool(Object target, String name) throws Exception {
        Object v = invoke(target, name);
        return v instanceof Boolean && ((Boolean) v).booleanValue();
    }

    static int invokeInt(Object target, String name) throws Exception {
        Object v = invoke(target, name);
        return v instanceof Number ? ((Number) v).intValue() : 0;
    }

    static double invokeDouble(Object target, String name) throws Exception {
        Object v = invoke(target, name);
        return v instanceof Number ? ((Number) v).doubleValue() : 0.0;
    }

    static String enumName(Object value) {
        if (value instanceof Enum) return ((Enum<?>) value).name();
        return value == null ? "" : String.valueOf(value);
    }

    private static Method method(Class<?> cls, String name, Class<?>... params) throws NoSuchMethodException {
        StringBuilder key = new StringBuilder(cls.getName()).append('#').append(name);
        for (Class<?> p : params) key.append('#').append(p.getName());
        String k = key.toString();
        synchronized (METHODS) {
            Method m = METHODS.get(k);
            if (m != null) return m;
        }
        Method m = cls.getMethod(name, params);
        m.setAccessible(true);
        synchronized (METHODS) {
            METHODS.put(k, m);
        }
        return m;
    }
}
