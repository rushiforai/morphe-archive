/*
 * [INPUT]: Netflix 物件與混淆符號
 * [OUTPUT]: 沿繼承鏈查找欄位與方法
 * [POS]: 播放橋接與字幕繪製共用的反射入口
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.extension.netflix.dualsubs;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Superclass-walking reflection helpers used by {@link NetflixBridge}.
 */
final class ReflectionHelper {
    private ReflectionHelper() {}

    static Field findField(Class<?> cls, String name) {
        if (cls == null || name == null || name.isEmpty()) {
            return null;
        }
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }

    static Method findMethod(Class<?> cls, String name, Class<?>... params) {
        if (cls == null || name == null || name.isEmpty()) {
            return null;
        }
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            try {
                Method m = cur.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }

    static Object readObjectField(Object target, String name) {
        if (target == null || name == null || name.isEmpty()) {
            return null;
        }
        try {
            Field f = findField(target.getClass(), name);
            return f == null ? null : f.get(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static String readStringField(Object target, String name) {
        Object val = readObjectField(target, name);
        return val instanceof String ? (String) val : "";
    }

    static String readStringFieldOrNull(Object target, String name) {
        Object val = readObjectField(target, name);
        return val instanceof String ? (String) val : null;
    }

    static boolean readBooleanField(Object target, String name) {
        Object val = readObjectField(target, name);
        return val instanceof Boolean && ((Boolean) val).booleanValue();
    }

    static String invokeStringMethod(Object target, String name) {
        String val = invokeStringMethodOrNull(target, name);
        return val == null ? "" : val;
    }

    static String invokeStringMethodOrNull(Object target, String name) {
        if (target == null || name == null || name.isEmpty()) {
            return null;
        }
        try {
            Method m = findMethod(target.getClass(), name);
            if (m != null) {
                Object val = m.invoke(target);
                return val instanceof String ? (String) val : null;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
