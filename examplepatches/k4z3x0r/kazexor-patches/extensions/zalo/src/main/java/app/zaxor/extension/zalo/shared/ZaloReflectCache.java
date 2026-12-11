/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/shared/ZaloReflectCache.java
// Java / Android API 26+ / Zalo facade over shared lock-free AuroraReflectCache

package app.zaxor.extension.zalo.shared;

import app.zaxor.aurora.AuroraReflectCache;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Zalo runtime facade delegating to KazeXor's shared cross-app {@link AuroraReflectCache}.
 */
public final class ZaloReflectCache {

    private ZaloReflectCache() {
    }

    public static Class<?> findClass(ClassLoader loader, String className) {
        return AuroraReflectCache.findClass(loader, className);
    }

    public static Class<?> findClass(String className) {
        return AuroraReflectCache.findClass(className);
    }

    public static Field findField(Class<?> cls, String name) {
        return AuroraReflectCache.findField(cls, name);
    }

    public static Field findPublicField(Class<?> cls, String name) {
        return AuroraReflectCache.findPublicField(cls, name);
    }

    public static Method findMethod(Class<?> cls, String name, Class<?>... paramTypes) {
        return AuroraReflectCache.findMethod(cls, name, paramTypes);
    }

    public static Method findPublicMethod(Class<?> cls, String name, Class<?>... paramTypes) {
        return AuroraReflectCache.findPublicMethod(cls, name, paramTypes);
    }

    public static Constructor<?> findConstructor(Class<?> cls, Class<?>... paramTypes) {
        return AuroraReflectCache.findConstructor(cls, paramTypes);
    }

    public static Object readField(Object target, String name) {
        return AuroraReflectCache.readField(target, name);
    }

    public static boolean writeField(Object target, String name, Object value) {
        return AuroraReflectCache.writeField(target, name, value);
    }

    static void clearForTest() {
        AuroraReflectCache.clearForTest();
    }

    static int cachedEntryCountForTest() {
        return AuroraReflectCache.cachedEntryCountForTest();
    }
}
