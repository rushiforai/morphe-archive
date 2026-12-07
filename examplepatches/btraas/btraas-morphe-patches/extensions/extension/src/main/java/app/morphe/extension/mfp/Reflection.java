package app.morphe.extension.mfp;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Reflection on the app's obfuscated classes: members in a class or its superclasses, public or not. */
public final class Reflection {
    private Reflection() {
    }

    /** The field with this name, made accessible. */
    public static Field field(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try {
                Field field = c.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(name);
    }

    /** The method with this name and number of parameters, made accessible. */
    public static Method method(Class<?> type, String name, int parameters) throws NoSuchMethodException {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (Method method : c.getDeclaredMethods()) {
                if (method.getName().equals(name) && method.getParameterTypes().length == parameters) {
                    method.setAccessible(true);
                    return method;
                }
            }
        }
        throw new NoSuchMethodException(name);
    }

    /** The method with this name that takes this one argument, made accessible. */
    public static Method methodFor(Class<?> type, String name, Object argument) throws NoSuchMethodException {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (Method method : c.getDeclaredMethods()) {
                Class<?>[] parameters = method.getParameterTypes();
                if (method.getName().equals(name) && parameters.length == 1 && parameters[0].isInstance(argument)) {
                    method.setAccessible(true);
                    return method;
                }
            }
        }
        throw new NoSuchMethodException(name);
    }

    /**
     * The value of a dependency injection Lazy or Provider (an interface, or one it extends,
     * with only get()), or the value itself if it is neither.
     */
    public static Object unwrapLazy(Object value) {
        if (value == null) return null;
        for (Class<?> c = value.getClass(); c != null; c = c.getSuperclass()) {
            for (Class<?> type : c.getInterfaces()) {
                Method get = lazyGet(type);
                if (get == null) continue;
                try {
                    get.setAccessible(true);
                    Object resolved = get.invoke(value);
                    if (resolved != null) return resolved;
                } catch (Exception ignored) {
                }
            }
        }
        return value;
    }

    /** The get() of an interface with only that method, or of one it extends, or null. */
    private static Method lazyGet(Class<?> type) {
        Method[] methods = type.getDeclaredMethods();
        if (methods.length == 1 && methods[0].getName().equals("get") && methods[0].getParameterTypes().length == 0) {
            return methods[0];
        }
        for (Class<?> parent : type.getInterfaces()) {
            Method get = lazyGet(parent);
            if (get != null) return get;
        }
        return null;
    }
}
