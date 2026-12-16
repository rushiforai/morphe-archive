package app.morphe.extension.shared.patches.toolkit;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.text.TextUtils;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Dynamic runtime self-healing symbol resolution for Google Photos Toolkit internals,
 * caching verified obfuscated symbols in SharedPreferences.
 */
public final class StructuralSymbolResolver {

    private static final String PREF_NAME = "morphe_toolkit_symbols";
    private static final ConcurrentHashMap<String, Object> MEM_CACHE = new ConcurrentHashMap<>();

    private StructuralSymbolResolver() {}

    private static String versionedKey(Context context, String key) {
        String version = "unknown";
        if (context != null) {
            try {
                PackageInfo pi = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
                if (pi.versionName != null) version = pi.versionName;
            } catch (Throwable ignored) {}
        }
        return "sym_" + version + "_" + key;
    }

    private static String getCachedString(Context context, String key) {
        if (context == null) return null;
        Object mem = MEM_CACHE.get(key);
        if (mem instanceof String) return (String) mem;
        try {
            String val = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                    .getString(versionedKey(context, key), null);
            if (val != null) MEM_CACHE.put(key, val);
            return val;
        } catch (Throwable ignored) { return null; }
    }

    private static void setCachedString(Context context, String key, String value) {
        if (context == null || value == null) return;
        MEM_CACHE.put(key, value);
        try {
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
                    .putString(versionedKey(context, key), value).apply();
        } catch (Throwable ignored) {}
    }

    public static Object resolveServiceLocator(Context context, Class<?> serviceClass) {
        if (context == null || serviceClass == null) return null;
        String cached = getCachedString(context, "service_locator");
        if (cached != null) {
            String[] p = cached.split("#");
            if (p.length == 2) {
                try {
                    Class<?> cls = ReflectionCache.findClassOrNull(p[0]);
                    Method m = cls != null ? ReflectionCache.getMethodOrNull(cls, p[1], Context.class, Class.class) : null;
                    Object res = m != null ? m.invoke(null, context, serviceClass) : null;
                    if (res != null) return res;
                } catch (Throwable ignored) {}
            }
        }
        for (String slName : ToolkitBindings.candidates(
                ToolkitBindings.getServiceLocatorClass(), ToolkitMappings.SERVICE_LOCATOR_CLASSES)) {
            try {
                Class<?> cls = ReflectionCache.findClassOrNull(slName);
                if (cls == null) continue;
                for (Method m : cls.getMethods()) {
                    Class<?>[] pt = m.getParameterTypes();
                    if (Modifier.isStatic(m.getModifiers()) && pt.length == 2 && pt[0] == Context.class && pt[1] == Class.class) {
                        try {
                            Object res = m.invoke(null, context, serviceClass);
                            if (res != null) {
                                setCachedString(context, "service_locator", slName + "#" + m.getName());
                                return res;
                            }
                        } catch (Throwable ignored) {}
                    }
                }
            } catch (Throwable ignored) {}
        }
        try {
            Class<?> aq = ReflectionCache.findClassOrNull("com.google.android.apps.photos.actionqueue.ActionWrapper");
            if (aq != null) {
                for (Method m : aq.getDeclaredMethods()) {
                    Class<?>[] pt = m.getParameterTypes();
                    if (Modifier.isStatic(m.getModifiers()) && pt.length >= 2 && pt[0] == Context.class) {
                        for (Class<?> p : pt) {
                            if (p == Class.class) {
                                Object res = m.invoke(null, context, serviceClass);
                                if (res != null) {
                                    setCachedString(context, "service_locator", aq.getName() + "#" + m.getName());
                                    return res;
                                }
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    public static Object resolveTrashMediaCollection(Context context, int accountId) {
        String cached = getCachedString(context, "trash_collection");
        if (cached != null) {
            try {
                Object coll;
                if (cached.contains("#")) {
                    String[] p = cached.split("#");
                    Class<?> fc = ReflectionCache.findClassOrNull(p[0]);
                    coll = fc != null ? fc.getMethod(p[1], int.class).invoke(null, accountId) : null;
                } else {
                    Class<?> tc = ReflectionCache.findClassOrNull(cached);
                    coll = tc != null ? tc.getConstructor(int.class).newInstance(accountId) : null;
                }
                if (coll != null && verifyTrashCollection(coll)) return coll;
            } catch (Throwable ignored) {}
        }
        for (String[] pair : ToolkitBindings.pairCandidates(
                ToolkitBindings.getTrashFactoryClass(), ToolkitBindings.getTrashFactoryMethod(), ToolkitMappings.TRASH_FACTORIES)) {
            Object coll = tryStaticIntFactory(context, "trash_collection", pair[0], accountId, true);
            if (coll != null) return coll;
        }
        for (String tName : ToolkitBindings.candidates(
                ToolkitBindings.getTrashCollectionClass(), ToolkitMappings.TRASH_COLLECTION_CLASSES)) {
            try {
                Class<?> tc = ReflectionCache.findClassOrNull(tName);
                if (tc != null) {
                    try {
                        Object coll = tc.getConstructor(int.class).newInstance(accountId);
                        if (coll != null && verifyTrashCollection(coll)) {
                            setCachedString(context, "trash_collection", tName);
                            return coll;
                        }
                    } catch (Throwable ignored) {}
                    Object coll = tryStaticIntFactory(context, "trash_collection", tName, accountId, true);
                    if (coll != null) return coll;
                }
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static Object tryStaticIntFactory(Context context, String cacheKey, String className, int accountId, boolean verifyTrash) {
        try {
            Class<?> cls = ReflectionCache.findClassOrNull(className);
            if (cls == null) return null;
            for (Method m : cls.getMethods()) {
                Class<?>[] pt = m.getParameterTypes();
                if (Modifier.isStatic(m.getModifiers()) && pt.length == 1 && pt[0] == int.class) {
                    try {
                        Object res = m.invoke(null, accountId);
                        if (res != null && (!verifyTrash || verifyTrashCollection(res))) {
                            setCachedString(context, cacheKey, className + "#" + m.getName());
                            Logger.printInfo(() -> "StructuralSymbolResolver: Resolved " + cacheKey + " via " + className + "#" + m.getName());
                            return res;
                        }
                    } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static boolean verifyTrashCollection(Object coll) {
        if (coll == null) return false;
        try {
            Object id = coll.getClass().getMethod("e").invoke(coll);
            if (id != null && id.toString().contains("TrashCore")) return true;
        } catch (Throwable ignored) {}
        String s = coll.toString();
        return s != null && s.contains("TrashCore");
    }

    public static String[] resolveMarsRemoveConfig(Context context) {
        String cached = getCachedString(context, "mars_remove_config");
        if (cached != null) {
            String[] parts = cached.split(",");
            if (parts.length == 5 && verifyMarsConfig(parts)) return parts;
        }
        String bound = ToolkitBindings.getMarsRemoveConfig();
        if (!bound.isEmpty()) {
            String[] parts = bound.split(",");
            if (parts.length == 5 && verifyMarsConfig(parts)) {
                setCachedString(context, "mars_remove_config", bound);
                return parts;
            }
        }
        for (String[] cfg : ToolkitMappings.MARS_REMOVE_CONFIGS) {
            if (verifyMarsConfig(cfg)) {
                setCachedString(context, "mars_remove_config", TextUtils.join(",", cfg));
                return cfg;
            }
        }
        return null;
    }

    private static boolean verifyMarsConfig(String[] cfg) {
        if (cfg == null || cfg.length != 5) return false;
        try {
            Class<?> argC = ReflectionCache.findClassOrNull(cfg[0]);
            Class<?> enumC = ReflectionCache.findClassOrNull(cfg[1]);
            Class<?> builderC = ReflectionCache.findClassOrNull(cfg[3]);
            if (argC == null || enumC == null || builderC == null || enumC.getField(cfg[2]).get(null) == null) return false;
            for (Method m : builderC.getMethods()) {
                if (m.getName().equals(cfg[4]) && m.getParameterTypes().length == 4) return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static Object resolveKeysMediaCollection(Context context, int accountId, List<String> mediaKeys) {
        if (mediaKeys == null || mediaKeys.isEmpty()) return null;
        String cached = getCachedString(context, "keys_collection");
        if (cached != null) {
            try {
                if (cached.contains("#")) {
                    String[] p = cached.split("#");
                    Class<?> cls = ReflectionCache.findClassOrNull(p[0]);
                    Method m = cls != null ? ReflectionCache.getMethodOrNull(cls, p[1], int.class, List.class) : null;
                    Object coll = m != null ? m.invoke(null, accountId, mediaKeys) : null;
                    if (coll != null) return coll;
                } else {
                    Class<?> bc = ReflectionCache.findClassOrNull(cached);
                    Object coll = bc != null ? tryInvokeKeysBuilder(bc, accountId, mediaKeys) : null;
                    if (coll != null) return coll;
                }
            } catch (Throwable ignored) {}
        }
        for (String[] pair : ToolkitBindings.pairCandidates(
                ToolkitBindings.getKeysCollectionClass(), ToolkitBindings.getKeysCollectionMethod(), ToolkitMappings.KEYS_COLLECTION_FACTORIES)) {
            try {
                Class<?> cls = ReflectionCache.findClassOrNull(pair[0]);
                if (cls == null) continue;
                for (Method m : cls.getMethods()) {
                    Class<?>[] pt = m.getParameterTypes();
                    if (Modifier.isStatic(m.getModifiers()) && pt.length == 2 && pt[0] == int.class
                            && (pt[1] == List.class || pt[1] == Collection.class)) {
                        try {
                            Object coll = m.invoke(null, accountId, mediaKeys);
                            if (coll != null) {
                                setCachedString(context, "keys_collection", pair[0] + "#" + m.getName());
                                return coll;
                            }
                        } catch (Throwable ignored) {}
                    }
                }
            } catch (Throwable ignored) {}
        }
        for (String bName : ToolkitBindings.candidates(
                ToolkitBindings.getKeysCollectionBuilder(), ToolkitMappings.KEYS_COLLECTION_BUILDERS)) {
            try {
                Class<?> bc = ReflectionCache.findClassOrNull(bName);
                Object coll = bc != null ? tryInvokeKeysBuilder(bc, accountId, mediaKeys) : null;
                if (coll != null) {
                    setCachedString(context, "keys_collection", bName);
                    return coll;
                }
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static Object tryInvokeKeysBuilder(Class<?> bClass, int accountId, List<String> mediaKeys) {
        try {
            Object builder = bClass.getConstructor().newInstance();
            bClass.getField("a").setInt(builder, accountId);
            bClass.getField("b").set(builder, mediaKeys);
            try { bClass.getField("d").setBoolean(builder, true); bClass.getField("e").setBoolean(builder, true); } catch (Throwable ignored) {}
            return bClass.getMethod("a").invoke(builder);
        } catch (Throwable ignored) { return null; }
    }
}
