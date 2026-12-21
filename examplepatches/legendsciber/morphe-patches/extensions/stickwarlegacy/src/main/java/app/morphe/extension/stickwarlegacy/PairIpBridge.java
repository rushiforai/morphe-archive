package app.morphe.extension.stickwarlegacy;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Reflection bridge for the recreated PairIP callback holders.
 *
 * <p>The PairIP callback classes that normally ship inside the startup asset are restored
 * as ordinary Java classes in this extension. Their original bodies call synthetic helper
 * methods and read/write fields on application classes that are not available on the
 * extension's compile classpath, and some helpers live in the application's unnamed
 * package. This bridge resolves those members at runtime by exact name and compatible
 * parameter types, so the extension never links directly against the target APK.
 */
public final class PairIpBridge {

    private PairIpBridge() {
    }

    /**
     * Invokes a static method and lets checked exceptions from the target escape unchanged.
     * Callers that need to catch a specific checked exception use this entry point.
     */
    public static Object callStaticThrowing(String className, String methodName, Object... args)
            throws Exception {
        Method method = findMethod(loadClass(className), methodName, args);
        try {
            method.setAccessible(true);
            return method.invoke(null, args);
        } catch (InvocationTargetException e) {
            throw sneakyThrow(e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(
                    "PairIP static call failed: " + className + "." + methodName, e);
        }
    }

    /** Invokes a static method; checked target exceptions are rethrown unchanged. */
    public static Object callStatic(String className, String methodName, Object... args) {
        try {
            return callStaticThrowing(className, methodName, args);
        } catch (Exception e) {
            throw sneakyThrow(e);
        }
    }

    /** Constructs an application class by matching its public constructor parameters. */
    public static Object newInstance(String className, Object... args) {
        Constructor<?> constructor = findConstructor(loadClass(className), args);
        try {
            constructor.setAccessible(true);
            return constructor.newInstance(args);
        } catch (InvocationTargetException e) {
            throw sneakyThrow(e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("PairIP construction failed: " + className, e);
        }
    }

    /** Reads an instance field from an application object. */
    public static Object getField(Object target, String fieldName) {
        if (target == null) {
            throw new NullPointerException("Cannot read field " + fieldName + " from null");
        }
        try {
            return findField(target.getClass(), fieldName).get(target);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("PairIP field read failed: " + fieldName, e);
        }
    }

    /** Writes an instance field on an application object. */
    public static void setField(Object target, String fieldName, Object value) {
        if (target == null) {
            throw new NullPointerException("Cannot write field " + fieldName + " on null");
        }
        try {
            findField(target.getClass(), fieldName).set(target, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("PairIP field write failed: " + fieldName, e);
        }
    }

    /** Reads a static field from an application class. */
    public static Object getStaticField(String className, String fieldName) {
        try {
            return findField(loadClass(className), fieldName).get(null);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(
                    "PairIP static field read failed: " + className + "." + fieldName, e);
        }
    }

    private static Class<?> loadClass(String className) {
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("PairIP class not found: " + className, e);
        }
    }

    private static Method findMethod(Class<?> type, String name, Object[] args) {
        Method match = null;
        for (Method method : type.getDeclaredMethods()) {
            if (!method.getName().equals(name) || !matches(method.getParameterTypes(), args)) {
                continue;
            }
            if (match != null) {
                throw new IllegalStateException(
                        "Ambiguous PairIP method: " + type.getName() + "." + name);
            }
            match = method;
        }
        if (match == null) {
            throw new IllegalStateException("PairIP method not found: " + type.getName() + "." + name);
        }
        return match;
    }

    private static Constructor<?> findConstructor(Class<?> type, Object[] args) {
        Constructor<?> match = null;
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            if (!matches(constructor.getParameterTypes(), args)) {
                continue;
            }
            if (match != null) {
                throw new IllegalStateException("Ambiguous PairIP constructor: " + type.getName());
            }
            match = constructor;
        }
        if (match == null) {
            throw new IllegalStateException("PairIP constructor not found: " + type.getName());
        }
        return match;
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // Continue through superclasses.
            }
        }
        throw new IllegalStateException("PairIP field not found: " + type.getName() + "." + name);
    }

    private static boolean matches(Class<?>[] parameterTypes, Object[] args) {
        if (parameterTypes.length != args.length) {
            return false;
        }
        for (int i = 0; i < parameterTypes.length; i++) {
            if (!matches(parameterTypes[i], args[i])) {
                return false;
            }
        }
        return true;
    }

    private static boolean matches(Class<?> parameterType, Object arg) {
        if (arg == null) {
            return !parameterType.isPrimitive();
        }
        Class<?> argType = arg.getClass();
        if (!parameterType.isPrimitive()) {
            return parameterType.isAssignableFrom(argType);
        }
        if (parameterType == boolean.class) return argType == Boolean.class;
        if (parameterType == byte.class) return argType == Byte.class;
        if (parameterType == char.class) return argType == Character.class;
        if (parameterType == short.class) return argType == Short.class;
        if (parameterType == int.class) return argType == Integer.class;
        if (parameterType == long.class) return argType == Long.class;
        if (parameterType == float.class) return argType == Float.class;
        if (parameterType == double.class) return argType == Double.class;
        return false;
    }

    @SuppressWarnings("unchecked")
    private static <T extends Throwable> RuntimeException sneakyThrow(Throwable throwable) throws T {
        throw (T) throwable;
    }
}
