package app.template.extension.pdb;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Reflection access to Pdb's MMKV stores (used by local Soul history, the
 * visitor-limit counter report/reset and the in-app dark-mode reader).
 *
 * Pdb wraps {@code com.tencent.mmkv.MMKV}; R8 renames its methods, so an
 * instance is resolved by signature: the single static {@code MMKV <name>(String)}
 * method. Key enumeration uses MMKV's own allKeys() equivalent because MMKV's
 * getAll() is intentionally unsupported.
 */
public final class PdbMmkv {
    public static final String MMKV_ID = "pdb";
    private static final String MMKV_CLASS = "com.tencent.mmkv.MMKV";

    private static volatile boolean resolved = false;
    private static volatile SharedPreferences store = null;
    private static volatile Context appCtx = null;

    private PdbMmkv() {}

    public static void init(Context ctx) {
        if (ctx != null) appCtx = ctx.getApplicationContext();
    }

    public static SharedPreferences store() {
        if (!resolved) resolve();
        return store;
    }

    private static synchronized void resolve() {
        resolved = true;
        store = open(MMKV_ID);
    }

    private static Method findWithId(Class<?> mmkv, Method[] methods) {
        if (methods == null) return null;
        for (Method m : methods) {
            if (!Modifier.isStatic(m.getModifiers())) continue;
            Class<?>[] params = m.getParameterTypes();
            if (params.length == 1
                && params[0] == String.class
                && mmkv.isAssignableFrom(m.getReturnType())) {
                return m;
            }
        }
        return null;
    }

    private static Object instance(String id) {
        try {
            Class<?> mmkv = Class.forName(MMKV_CLASS);
            Method withId = findWithId(mmkv, mmkv.getDeclaredMethods());
            if (withId == null) withId = findWithId(mmkv, mmkv.getMethods());
            if (withId == null) return null;
            return withId.invoke(null, id);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static SharedPreferences storeFor(String id) {
        return open(id);
    }

    private static SharedPreferences open(String id) {
        Object o = instance(id);
        return o instanceof SharedPreferences ? (SharedPreferences) o : null;
    }

    public static boolean available() {
        return store() != null;
    }

    /** MMKV store ids present on disk (default id first). */
    public static List<String> ids() {
        List<String> out = new ArrayList<>();
        Context ctx = appCtx;
        File dir = ctx == null ? null : new File(ctx.getFilesDir(), "mmkv");
        File[] files = dir == null ? null : dir.listFiles();
        if (files != null) {
            Arrays.sort(files, (a, b) -> a.getName().compareTo(b.getName()));
            for (File f : files) {
                String name = f.getName();
                if (!f.isFile() || name.endsWith(".crc")) continue;
                out.add(name);
            }
        }
        out.remove(MMKV_ID);
        out.add(0, MMKV_ID);
        return out;
    }

    public static long getNumberAnyStore(String key, long def) {
        for (String id : ids()) {
            SharedPreferences sp = open(id);
            if (sp == null || !sp.contains(key)) continue;
            try {
                return sp.getLong(key, def);
            } catch (Throwable notLong) {
                try {
                    return sp.getInt(key, (int) def);
                } catch (Throwable ignored) {
                }
            }
        }
        return def;
    }

    /** Keys in one store, sorted. */
    public static List<String> keys(String id) {
        List<String> out = new ArrayList<>();
        Object o = instance(id);
        if (o == null) return out;
        Object value = null;
        try {
            Method allKeys = o.getClass().getMethod("allKeys");
            value = allKeys.invoke(o);
        } catch (Throwable ignored) {
        }
        if (!(value instanceof String[])) {
            for (Method m : o.getClass().getMethods()) {
                if (m.getParameterTypes().length == 0
                    && m.getReturnType() == String[].class) {
                    try {
                        Object candidate = m.invoke(o);
                        if (candidate instanceof String[]) {
                            value = candidate;
                            break;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        if (!(value instanceof String[])) {
            try {
                Method m = o.getClass().getDeclaredMethod("allKeys", long.class, boolean.class);
                m.setAccessible(true);
                java.lang.reflect.Field handle = o.getClass().getDeclaredField("nativeHandle");
                handle.setAccessible(true);
                Object candidate = m.invoke(o, handle.getLong(o), true);
                if (candidate instanceof String[]) value = candidate;
            } catch (Throwable ignored) {
            }
        }
        if (value instanceof String[]) {
            for (String key : (String[]) value) if (key != null) out.add(key);
        }
        if (out.isEmpty() && o instanceof SharedPreferences) {
            try {
                out.addAll(((SharedPreferences) o).getAll().keySet());
            } catch (Throwable ignored) {
            }
        }
        Collections.sort(out);
        return out;
    }

    public static List<String> keys() {
        return keys(MMKV_ID);
    }

    public static String value(String id, String key) {
        SharedPreferences sp = open(id);
        if (sp == null) return null;
        try {
            String s = sp.getString(key, null);
            if (s != null && !s.isEmpty()) return s;
        } catch (Throwable ignored) {
        }
        try {
            java.util.Set<String> set = sp.getStringSet(key, null);
            if (set != null) return set.toString();
        } catch (Throwable ignored) {
        }
        try {
            int v = sp.getInt(key, Integer.MIN_VALUE);
            if (v != Integer.MIN_VALUE) return String.valueOf(v);
        } catch (Throwable ignored) {
        }
        try {
            long v = sp.getLong(key, Long.MIN_VALUE);
            if (v != Long.MIN_VALUE) return String.valueOf(v);
        } catch (Throwable ignored) {
        }
        try {
            float v = sp.getFloat(key, Float.NaN);
            if (!Float.isNaN(v)) return String.valueOf(v);
        } catch (Throwable ignored) {
        }
        try {
            if (sp.contains(key)) return String.valueOf(sp.getBoolean(key, false));
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static String getString(String key) {
        if (key == null) return null;
        String v = value(MMKV_ID, key);
        if (v != null) return v;
        for (String id : ids()) {
            if (MMKV_ID.equals(id)) continue;
            v = value(id, key);
            if (v != null) return v;
        }
        return null;
    }

    public static boolean putString(String key, String value) {
        SharedPreferences sp = store();
        if (sp == null) return false;
        try {
            sp.edit().putString(key, value).apply();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
