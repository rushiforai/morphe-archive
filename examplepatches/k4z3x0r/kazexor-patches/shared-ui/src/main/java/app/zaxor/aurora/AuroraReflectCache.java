/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// shared-ui/src/main/java/app/zaxor/aurora/AuroraReflectCache.java
// Java / Android API 26+ / Cross-app lock-free reflection handle cache with negative-lookup sentinels

package app.zaxor.aurora;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Shared lock-free reflection handle cache for all KazeXor X0R extensions (Zalo, Locket, Netflix, Photos).
 *
 * <p>Replaces ad-hoc {@code Class.forName}, {@code getDeclaredField}, {@code getDeclaredMethod},
 * {@code getMethod}, and {@code getDeclaredConstructor} calls on hot UI, camera, playback, and media
 * paths. Missing symbols are stored with an immutable sentinel so absent APIs across Android or host
 * app versions never repeatedly allocate exception stack traces.
 */
public final class AuroraReflectCache {

    private static final Object ABSENT = new Object();

    private static final ConcurrentHashMap<String, Object> CLASS_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Object> DECLARED_FIELD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Object> PUBLIC_FIELD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Object> DECLARED_METHOD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Object> PUBLIC_METHOD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Object> CTOR_CACHE = new ConcurrentHashMap<>();

    private AuroraReflectCache() {
    }

    /** Resolves and caches a class using {@code loader} (without initializing) or default {@code Class.forName}. */
    public static Class<?> findClass(ClassLoader loader, String className) {
        if (className == null || className.isEmpty()) {
            return null;
        }
        String key = loaderKey(loader) + '|' + className;
        Object cached = CLASS_CACHE.get(key);
        if (cached != null) {
            return cached == ABSENT ? null : (Class<?>) cached;
        }
        Class<?> resolved = null;
        try {
            resolved = loader != null
                    ? Class.forName(className, false, loader)
                    : Class.forName(className);
        } catch (Throwable ignored) {
            resolved = null;
        }
        CLASS_CACHE.putIfAbsent(key, resolved != null ? resolved : ABSENT);
        return resolved;
    }

    /** Resolves a class using the current extension classloader. */
    public static Class<?> findClass(String className) {
        return findClass(null, className);
    }

    /** Walks {@code cls} and its superclasses once for a declared field, marks accessible, and caches. */
    public static Field findField(Class<?> cls, String name) {
        if (cls == null || name == null || name.isEmpty()) {
            return null;
        }
        String key = classKey(cls) + '#' + name;
        Object cached = DECLARED_FIELD_CACHE.get(key);
        if (cached != null) {
            return cached == ABSENT ? null : (Field) cached;
        }
        Field resolved = null;
        for (Class<?> cur = cls; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                resolved = f;
                break;
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable ignored) {
                break;
            }
        }
        DECLARED_FIELD_CACHE.putIfAbsent(key, resolved != null ? resolved : ABSENT);
        return resolved;
    }

    /** Resolves and caches a public field via {@link Class#getField(String)}. */
    public static Field findPublicField(Class<?> cls, String name) {
        if (cls == null || name == null || name.isEmpty()) {
            return null;
        }
        String key = classKey(cls) + '#' + name;
        Object cached = PUBLIC_FIELD_CACHE.get(key);
        if (cached != null) {
            return cached == ABSENT ? null : (Field) cached;
        }
        Field resolved = null;
        try {
            resolved = cls.getField(name);
            try {
                resolved.setAccessible(true);
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
            resolved = null;
        }
        PUBLIC_FIELD_CACHE.putIfAbsent(key, resolved != null ? resolved : ABSENT);
        return resolved;
    }

    /** Walks {@code cls} and its superclasses once for a declared method, marks accessible, and caches. */
    public static Method findMethod(Class<?> cls, String name, Class<?>... paramTypes) {
        if (cls == null || name == null || name.isEmpty()) {
            return null;
        }
        String key = memberKey(cls, name, paramTypes);
        Object cached = DECLARED_METHOD_CACHE.get(key);
        if (cached != null) {
            return cached == ABSENT ? null : (Method) cached;
        }
        Method resolved = null;
        for (Class<?> cur = cls; cur != null; cur = cur.getSuperclass()) {
            try {
                Method m = cur.getDeclaredMethod(name, paramTypes);
                m.setAccessible(true);
                resolved = m;
                break;
            } catch (NoSuchMethodException ignored) {
            } catch (Throwable ignored) {
                break;
            }
        }
        DECLARED_METHOD_CACHE.putIfAbsent(key, resolved != null ? resolved : ABSENT);
        return resolved;
    }

    /** Resolves and caches a public method via {@link Class#getMethod(String, Class[])}. */
    public static Method findPublicMethod(Class<?> cls, String name, Class<?>... paramTypes) {
        if (cls == null || name == null || name.isEmpty()) {
            return null;
        }
        String key = memberKey(cls, name, paramTypes);
        Object cached = PUBLIC_METHOD_CACHE.get(key);
        if (cached != null) {
            return cached == ABSENT ? null : (Method) cached;
        }
        Method resolved = null;
        try {
            resolved = cls.getMethod(name, paramTypes);
            try {
                resolved.setAccessible(true);
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
            resolved = null;
        }
        PUBLIC_METHOD_CACHE.putIfAbsent(key, resolved != null ? resolved : ABSENT);
        return resolved;
    }

    /** Resolves and caches a declared constructor with {@code setAccessible(true)}. */
    public static Constructor<?> findConstructor(Class<?> cls, Class<?>... paramTypes) {
        if (cls == null) {
            return null;
        }
        String key = memberKey(cls, "<init>", paramTypes);
        Object cached = CTOR_CACHE.get(key);
        if (cached != null) {
            return cached == ABSENT ? null : (Constructor<?>) cached;
        }
        Constructor<?> resolved = null;
        try {
            Constructor<?> c = cls.getDeclaredConstructor(paramTypes);
            c.setAccessible(true);
            resolved = c;
        } catch (Throwable ignored) {
            resolved = null;
        }
        CTOR_CACHE.putIfAbsent(key, resolved != null ? resolved : ABSENT);
        return resolved;
    }

    /** Reads a declared instance field value, returning {@code null} on miss or access error. */
    public static Object readField(Object target, String name) {
        if (target == null) {
            return null;
        }
        Field f = findField(target.getClass(), name);
        if (f == null) {
            return null;
        }
        try {
            return f.get(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Reads a declared static field value, returning {@code null} on miss or access error. */
    public static Object readStaticField(Class<?> cls, String name) {
        if (cls == null) {
            return null;
        }
        Field f = findField(cls, name);
        if (f == null) {
            return null;
        }
        try {
            return f.get(null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Writes a declared instance field value, returning {@code true} on success. */
    public static boolean writeField(Object target, String name, Object value) {
        if (target == null) {
            return false;
        }
        Field f = findField(target.getClass(), name);
        if (f == null) {
            return false;
        }
        try {
            f.set(target, value);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Invokes a zero-arg declared/public instance method, returning {@code null} on miss or failure. */
    public static Object invoke(Object target, String name) {
        if (target == null) {
            return null;
        }
        Method m = findPublicMethod(target.getClass(), name);
        if (m == null) {
            m = findMethod(target.getClass(), name);
        }
        if (m == null) {
            return null;
        }
        try {
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Invokes a declared/public instance method with explicit parameter types, returning {@code null} on failure. */
    public static Object invoke(Object target, String name, Class<?>[] paramTypes, Object... args) {
        if (target == null) {
            return null;
        }
        Class<?>[] types = paramTypes != null ? paramTypes : new Class<?>[0];
        Method m = findPublicMethod(target.getClass(), name, types);
        if (m == null) {
            m = findMethod(target.getClass(), name, types);
        }
        if (m == null) {
            return null;
        }
        try {
            return m.invoke(target, args);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Invokes a static method on {@code cls} with explicit parameter types, returning {@code null} on failure. */
    public static Object invokeStatic(Class<?> cls, String name, Class<?>[] paramTypes, Object... args) {
        if (cls == null) {
            return null;
        }
        Class<?>[] types = paramTypes != null ? paramTypes : new Class<?>[0];
        Method m = findPublicMethod(cls, name, types);
        if (m == null) {
            m = findMethod(cls, name, types);
        }
        if (m == null) {
            return null;
        }
        try {
            return m.invoke(null, args);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Instantiates {@code cls} using a cached declared constructor, returning {@code null} on failure. */
    public static Object newInstance(Class<?> cls, Class<?>[] paramTypes, Object... args) {
        if (cls == null) {
            return null;
        }
        Class<?>[] types = paramTypes != null ? paramTypes : new Class<?>[0];
        Constructor<?> c = findConstructor(cls, types);
        if (c == null) {
            return null;
        }
        try {
            return c.newInstance(args);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Clears all cached handles (strictly for unit tests). */
    public static void clearForTest() {
        CLASS_CACHE.clear();
        DECLARED_FIELD_CACHE.clear();
        PUBLIC_FIELD_CACHE.clear();
        DECLARED_METHOD_CACHE.clear();
        PUBLIC_METHOD_CACHE.clear();
        CTOR_CACHE.clear();
    }

    /** Returns total cached entries across all tables (strictly for unit tests). */
    public static int cachedEntryCountForTest() {
        return CLASS_CACHE.size()
                + DECLARED_FIELD_CACHE.size()
                + PUBLIC_FIELD_CACHE.size()
                + DECLARED_METHOD_CACHE.size()
                + PUBLIC_METHOD_CACHE.size()
                + CTOR_CACHE.size();
    }

    private static String loaderKey(ClassLoader loader) {
        return loader == null ? "sys" : Integer.toHexString(System.identityHashCode(loader));
    }

    private static String classKey(Class<?> cls) {
        return Integer.toHexString(System.identityHashCode(cls)) + ':' + cls.getName();
    }

    private static String memberKey(Class<?> cls, String name, Class<?>[] params) {
        StringBuilder sb = new StringBuilder(64);
        sb.append(classKey(cls)).append('#').append(name);
        if (params != null && params.length > 0) {
            sb.append('(');
            for (int i = 0; i < params.length; i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append(params[i] != null ? params[i].getName() : "null");
            }
            sb.append(')');
        }
        return sb.toString();
    }
}
