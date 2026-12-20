/*
 * Shared cached reflection helpers for Gboard bytecode hooks.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lock-free cached reflection utility eliminating per-call {@code getDeclaredField} /
 * {@code getDeclaredMethod} walks on obfuscated Gboard classes (Android API 21+ safe).
 */
public final class RamblerReflect {
    private static final Object MISS = new Object();
    private static final ConcurrentHashMap<Class<?>, ClassMeta> CACHE = new ConcurrentHashMap<>();

    private static final class ClassMeta {
        final ConcurrentHashMap<String, Object> fields = new ConcurrentHashMap<>();
        final ConcurrentHashMap<MethodKey, Object> methods = new ConcurrentHashMap<>();
    }

    private static final class MethodKey {
        final String name;
        final Class<?>[] params;
        final int hash;

        MethodKey(String name, Class<?>[] params) {
            this.name = name;
            this.params = params == null ? EMPTY_PARAMS : params;
            this.hash = 31 * name.hashCode() + Arrays.hashCode(this.params);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MethodKey other)) return false;
            return hash == other.hash && name.equals(other.name) && Arrays.equals(params, other.params);
        }

        @Override
        public int hashCode() {
            return hash;
        }
    }

    private static final Class<?>[] EMPTY_PARAMS = new Class<?>[0];

    private RamblerReflect() {}

    public static void clearCache() {
        CACHE.clear();
    }

    public static Class<?> classOrNull(String name, ClassLoader loader) {
        if (name == null || name.isEmpty()) return null;
        try {
            return loader != null ? Class.forName(name, false, loader) : Class.forName(name);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static ClassMeta metaFor(Class<?> cls) {
        ClassMeta meta = CACHE.get(cls);
        if (meta != null) return meta;
        ClassMeta created = new ClassMeta();
        ClassMeta prev = CACHE.putIfAbsent(cls, created);
        return prev != null ? prev : created;
    }

    public static Field findField(Class<?> cls, String fieldName) {
        if (cls == null || fieldName == null || fieldName.isEmpty()) return null;
        ClassMeta meta = metaFor(cls);
        Object cached = meta.fields.get(fieldName);
        if (cached != null) {
            return cached == MISS ? null : (Field) cached;
        }
        Field found = null;
        for (Class<?> cur = cls; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            try {
                found = cur.getDeclaredField(fieldName);
                found.setAccessible(true);
                break;
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable ignored) {
                found = null;
                break;
            }
        }
        meta.fields.putIfAbsent(fieldName, found != null ? found : MISS);
        return found;
    }

    public static Method findMethod(Class<?> cls, String methodName, Class<?>... paramTypes) {
        if (cls == null || methodName == null || methodName.isEmpty()) return null;
        Class<?>[] params = paramTypes == null || paramTypes.length == 0 ? EMPTY_PARAMS : paramTypes;
        ClassMeta meta = metaFor(cls);
        MethodKey key = new MethodKey(methodName, params);
        Object cached = meta.methods.get(key);
        if (cached != null) {
            return cached == MISS ? null : (Method) cached;
        }
        Method found = null;
        for (Class<?> cur = cls; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            try {
                found = cur.getDeclaredMethod(methodName, params);
                found.setAccessible(true);
                break;
            } catch (NoSuchMethodException ignored) {
            } catch (Throwable ignored) {
                found = null;
                break;
            }
        }
        meta.methods.putIfAbsent(key, found != null ? found : MISS);
        return found;
    }

    public static Method findZeroArgMethodAny(Class<?> cls, String... candidateNames) {
        if (cls == null || candidateNames == null) return null;
        for (String name : candidateNames) {
            Method m = findMethod(cls, name);
            if (m != null) return m;
        }
        return null;
    }

    public static Object getField(Object target, String fieldName) {
        if (target == null) return null;
        Field f = findField(target.getClass(), fieldName);
        if (f == null) return null;
        try {
            return f.get(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Object getStaticField(Class<?> owner, String fieldName) {
        Field f = findField(owner, fieldName);
        if (f == null) return null;
        try {
            return f.get(null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean setField(Object target, String fieldName, Object value) {
        if (target == null) return false;
        Field f = findField(target.getClass(), fieldName);
        if (f == null) return false;
        try {
            f.set(target, value);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static Object invoke(Object target, String methodName) {
        if (target == null) return null;
        Method m = findMethod(target.getClass(), methodName);
        if (m == null) return null;
        try {
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Object invokeWith(Object target, String methodName, Class<?>[] paramTypes, Object... args) {
        if (target == null) return null;
        Method m = findMethod(target.getClass(), methodName, paramTypes);
        if (m == null) return null;
        try {
            return m.invoke(target, args);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Object invokeStatic(Class<?> owner, String methodName, Class<?>[] paramTypes, Object... args) {
        Method m = findMethod(owner, methodName, paramTypes);
        if (m == null) return null;
        try {
            return m.invoke(null, args);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
