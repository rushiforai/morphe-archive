package com.rov3r.extension.vsco;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Reflection helpers that tolerate R8 name obfuscation.
 *
 * <p>Starting with VSCO 508 most fields and methods are renamed to short
 * obfuscated names (a, b, c...), while class names are mostly kept. Lookups
 * therefore try the original member name first (older builds) and then fall
 * back to matching by declared type, which survives renames.</p>
 */
final class Reflect {
    private Reflect() {
    }

    /** Field declared on the class or a superclass with this exact name, or null. */
    static Field fieldByName(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException | RuntimeException ignored) {
                // Keep walking up the hierarchy.
            }
        }
        return null;
    }

    /**
     * First instance field on the class or a superclass whose declared type's
     * fully-qualified name ends with {@code typeSuffix} (e.g. ".VscoProfileImageView").
     */
    static Field fieldByType(Class<?> type, String typeSuffix) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            Field[] fields;
            try {
                fields = current.getDeclaredFields();
            } catch (RuntimeException | LinkageError ignored) {
                continue;
            }
            for (Field field : fields) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (field.getType().getName().endsWith(typeSuffix)) {
                    try {
                        field.setAccessible(true);
                        return field;
                    } catch (RuntimeException ignored) {
                        // Try the next candidate.
                    }
                }
            }
        }
        return null;
    }

    /** Reads a field by its original name, falling back to the first field of the given type. */
    static Object read(Object target, String name, String typeSuffix) {
        if (target == null) {
            return null;
        }
        try {
            Field field = name == null ? null : fieldByName(target.getClass(), name);
            if (field == null && typeSuffix != null) {
                field = fieldByType(target.getClass(), typeSuffix);
            }
            return field == null ? null : field.get(target);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    /** Reads a String field by exact name; returns "" when missing or not a String. */
    static String readStringField(Object target, String name) {
        if (target == null) {
            return "";
        }
        try {
            Field field = fieldByName(target.getClass(), name);
            Object value = field == null ? null : field.get(target);
            return value instanceof String ? (String) value : "";
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return "";
        }
    }

    /**
     * The singleton of a Kotlin object / enum. Tries the original {@code INSTANCE}
     * field, then any public static field whose type is the class itself.
     */
    static Object singleton(Class<?> type) {
        try {
            return type.getField("INSTANCE").get(null);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Obfuscated builds rename INSTANCE.
        }
        for (Field field : type.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType() == type) {
                try {
                    field.setAccessible(true);
                    Object value = field.get(null);
                    if (value != null) {
                        return value;
                    }
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    // Try the next candidate.
                }
            }
        }
        return null;
    }

    /** First no-argument method in the hierarchy whose return type is {@code returnType} or a subtype. */
    static Method noArgMethodReturning(Class<?> type, Class<?> returnType) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            Method[] methods;
            try {
                methods = current.getDeclaredMethods();
            } catch (RuntimeException | LinkageError ignored) {
                continue;
            }
            for (Method method : methods) {
                if (method.getParameterTypes().length == 0
                    && !Modifier.isStatic(method.getModifiers())
                    && returnType.isAssignableFrom(method.getReturnType())) {
                    try {
                        method.setAccessible(true);
                        return method;
                    } catch (RuntimeException ignored) {
                        // Try the next candidate.
                    }
                }
            }
        }
        return null;
    }

    /** Mirrors VSCO's own URL normaliser: keeps http(s) URLs, otherwise prefixes https://. */
    static String ensureHttps(String url) {
        if (url == null || url.isEmpty()) {
            return url;
        }
        if (url.startsWith("http://") || url.startsWith("https://")) {
            return url;
        }
        if (url.startsWith("//")) {
            return "https:" + url;
        }
        return "https://" + url;
    }
}
