package app.morphe.extension.tiktok.stickers;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** Tolerant reflection helpers for TikTok's obfuscated model/runtime classes. */
final class ReflectUtil {
    private ReflectUtil() {}

    static Object readField(Object target, String name) {
        if (target == null) return null;
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException ignored) {
                // Continue up the hierarchy.
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    static boolean hasField(Object target, String name) {
        if (target == null) return false;
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                type.getDeclaredField(name);
                return true;
            } catch (NoSuchFieldException ignored) {
                // Continue up the hierarchy.
            } catch (Throwable ignored) {
                return false;
            }
        }
        return false;
    }

    static Object invokeNoArg(Object target, String name) {
        if (target == null) return null;
        try {
            Method method = target.getClass().getMethod(name);
            method.setAccessible(true);
            return method.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static Object callStatic(String className, String methodName, Class<?>[] parameterTypes, Object... args) {
        try {
            Class<?> type = Class.forName(className);
            Method method = type.getMethod(methodName, parameterTypes);
            method.setAccessible(true);
            return method.invoke(null, args);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static Object call(Object target, String methodName, Class<?>[] parameterTypes, Object... args) {
        if (target == null) return null;
        try {
            Method method = target.getClass().getMethod(methodName, parameterTypes);
            method.setAccessible(true);
            return method.invoke(target, args);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static Object singleFieldValue(Object value) {
        if (value == null) return null;
        Field found = null;
        int count = 0;
        for (Field field : value.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            count++;
            if (count > 1) return null;
            found = field;
        }
        if (found == null) return null;
        try {
            found.setAccessible(true);
            return found.get(value);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static Object throwableFromBox(Object value) {
        if (value instanceof Throwable) return value;
        if (value == null) return null;
        String name = value.getClass().getName();
        if ("X.0360".equals(name) || value.getClass().getSimpleName().equals("0360")) {
            Object cause = readField(value, "exception");
            if (cause instanceof Throwable) return cause;
            return value;
        }
        Object exception = readField(value, "exception");
        if (exception instanceof Throwable && !hasField(value, "stickers")) return exception;
        return null;
    }

    /** Removes likely secrets/URLs from diagnostic text before logging. */
    static String sanitizeDiagnostic(String text) {
        if (text == null) return "";
        String value = text.replaceAll("https?://\\S+", "[url]");
        value = value.replaceAll("(?i)(secret|token|key|uid|expires)=\\S+", "$1=[redacted]");
        if (value.length() > 200) value = value.substring(0, 200);
        return value;
    }
}
