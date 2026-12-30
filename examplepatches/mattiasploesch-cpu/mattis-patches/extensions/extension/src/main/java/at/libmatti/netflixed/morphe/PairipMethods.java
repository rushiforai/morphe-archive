package at.libmatti.netflixed.morphe;

import java.lang.reflect.Array;
import java.lang.reflect.Method;

/**
 * Runtime helper used by the PairIP hoisted-field restoration.
 * Resolves a method by name and comma separated Java parameter types and marks it accessible.
 */
@SuppressWarnings("unused")
public final class PairipMethods {

    private PairipMethods() {
    }

    public static Method find(String className, String methodName, String parameterTypes) {
        try {
            Class<?>[] parameters = parseParameters(parameterTypes);
            Method method = Class.forName(className).getDeclaredMethod(methodName, parameters);
            method.setAccessible(true);
            return method;
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(className + "." + methodName + " is missing", ex);
        }
    }

    private static Class<?>[] parseParameters(String parameterTypes) throws ClassNotFoundException {
        if (parameterTypes.isEmpty()) {
            return new Class<?>[0];
        }
        String[] names = parameterTypes.split(",");
        Class<?>[] parameters = new Class<?>[names.length];
        for (int i = 0; i < names.length; i++) {
            parameters[i] = forName(names[i].trim());
        }
        return parameters;
    }

    private static Class<?> forName(String name) throws ClassNotFoundException {
        if (name.endsWith("[]")) {
            return Array.newInstance(forName(name.substring(0, name.length() - 2)), 0).getClass();
        }
        switch (name) {
            case "boolean":
                return boolean.class;
            case "byte":
                return byte.class;
            case "char":
                return char.class;
            case "double":
                return double.class;
            case "float":
                return float.class;
            case "int":
                return int.class;
            case "long":
                return long.class;
            case "short":
                return short.class;
            case "void":
                return void.class;
            default:
                return Class.forName(name);
        }
    }
}
