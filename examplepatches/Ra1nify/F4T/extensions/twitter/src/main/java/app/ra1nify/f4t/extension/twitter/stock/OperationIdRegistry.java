package app.ra1nify.f4t.extension.twitter.stock;

import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Dynamically extracts GraphQL operationId and operationName from host Apollo x0
 * operation classes without invoking constructors or pinning host versions.
 */
public final class OperationIdRegistry {

    public static final class OperationMeta {
        public final String key;
        public final String operationId;
        public final String operationName;
        public final String className;

        public OperationMeta(String key, String operationId, String operationName, String className) {
            this.key = key;
            this.operationId = operationId;
            this.operationName = operationName;
            this.className = className;
        }
    }

    private static final String TAG = "F4TStockP0";
    private static final Map<String, String> KEY_TO_CLASS = new ConcurrentHashMap<>();
    private static final Map<String, OperationMeta> BY_KEY = new ConcurrentHashMap<>();
    private static final Map<String, OperationMeta> BY_NAME = new ConcurrentHashMap<>();

    private OperationIdRegistry() {
    }

    /** Registers a single operation class by FQCN (e.g. CreatePost). */
    public static void registerClassName(String key, String className) {
        if (key == null || key.isEmpty() || className == null) return;
        String trimmed = className.trim();
        if (trimmed.isEmpty()) return;
        KEY_TO_CLASS.put(key.trim(), trimmed);
    }

    /** Registers packed "key=fqcn|key2=fqcn2" spec produced at patch time. */
    public static void registerPackedSpec(String packedSpec) {
        if (packedSpec == null || packedSpec.isEmpty()) return;
        String[] parts = packedSpec.split("\\|");
        int count = 0;
        for (String part : parts) {
            int eq = part.indexOf('=');
            if (eq > 0 && eq < part.length() - 1) {
                String key = part.substring(0, eq).trim();
                String clsName = part.substring(eq + 1).trim();
                if (!key.isEmpty() && !clsName.isEmpty()) {
                    KEY_TO_CLASS.put(key, clsName);
                    count++;
                }
            }
        }
        Log.i(TAG, "OperationIdRegistry registered " + count + " class mappings");
    }

    /** Resolves OperationMeta by logical key (e.g. "userByScreenName") or operationName. */
    public static OperationMeta resolve(String keyOrName) {
        if (keyOrName == null || keyOrName.isEmpty()) return null;
        OperationMeta cached = BY_KEY.get(keyOrName);
        if (cached != null) return cached;
        cached = BY_NAME.get(keyOrName);
        if (cached != null) return cached;

        String clsName = KEY_TO_CLASS.get(keyOrName);
        if (clsName != null) {
            return inspectAndCache(keyOrName, clsName);
        }
        // Fallback: scan registered classes to match by operationName.
        for (Map.Entry<String, String> entry : KEY_TO_CLASS.entrySet()) {
            OperationMeta meta = inspectAndCache(entry.getKey(), entry.getValue());
            if (meta != null && keyOrName.equals(meta.operationName)) {
                return meta;
            }
        }
        return null;
    }

    public static int registeredCount() {
        return KEY_TO_CLASS.size();
    }

    private static OperationMeta inspectAndCache(String key, String className) {
        OperationMeta existing = BY_KEY.get(key);
        if (existing != null) return existing;
        try {
            ClassLoader cl = OperationIdRegistry.class.getClassLoader();
            Class<?> cls = Class.forName(className, false, cl);
            Object shell = allocateWithoutConstructor(cls);
            if (shell == null) {
                Log.w(TAG, "Failed to allocate shell for " + className);
                return null;
            }
            String opName = null;
            String opId = null;
            for (Method m : cls.getDeclaredMethods()) {
                if (Modifier.isStatic(m.getModifiers())) continue;
                if (m.getParameterTypes().length != 0) continue;
                if (m.getReturnType() != String.class) continue;
                String mName = m.getName();
                if ("toString".equals(mName)) continue;
                m.setAccessible(true);
                Object res;
                try {
                    res = m.invoke(shell);
                } catch (Throwable ignored) {
                    continue;
                }
                if (!(res instanceof String)) continue;
                String s = (String) res;
                if (s.isEmpty()) continue;
                if ("name".equals(mName)) {
                    opName = s;
                } else if (looksLikeOperationId(s)) {
                    opId = s;
                }
            }
            if (opName != null && opId != null) {
                OperationMeta meta = new OperationMeta(key, opId, opName, className);
                BY_KEY.put(key, meta);
                BY_NAME.put(opName, meta);
                return meta;
            }
            Log.w(TAG, "Incomplete op metadata for " + key + " (" + className
                    + "): name=" + opName + " id=" + opId);
        } catch (Throwable t) {
            Log.w(TAG, "Failed inspecting op class " + className, t);
        }
        return null;
    }

    private static boolean looksLikeOperationId(String s) {
        int len = s.length();
        if (len < 12 || len > 64) return false;
        for (int i = 0; i < len; i++) {
            char c = s.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z')
                    || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9')
                    || c == '_' || c == '-';
            if (!ok) return false;
        }
        return true;
    }

    private static Object allocateWithoutConstructor(Class<?> cls) {
        try {
            Class<?> unsafeCls = Class.forName("sun.misc.Unsafe");
            Field f = unsafeCls.getDeclaredField("theUnsafe");
            f.setAccessible(true);
            Object unsafe = f.get(null);
            Method alloc = unsafeCls.getMethod("allocateInstance", Class.class);
            return alloc.invoke(unsafe, cls);
        } catch (Throwable t) {
            Log.w(TAG, "Unsafe.allocateInstance failed for " + cls.getName(), t);
            return null;
        }
    }
}
