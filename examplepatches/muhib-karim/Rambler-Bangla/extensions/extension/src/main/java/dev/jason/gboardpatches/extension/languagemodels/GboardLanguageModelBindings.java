package dev.jason.gboardpatches.extension.languagemodels;

import android.content.Context;
import java.lang.reflect.*;
import java.util.concurrent.ConcurrentHashMap;
import org.json.JSONObject;

/** Member references packaged with the selected, reviewed target transformation. */
final class GboardLanguageModelBindings {
    private static final ConcurrentHashMap<String, Field> FIELDS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Method> METHODS = new ConcurrentHashMap<>();
    private static volatile JSONObject bindings;
    private GboardLanguageModelBindings() {}

    private static String ref(String key) throws Exception {
        JSONObject val = bindings;
        if (val == null) {
            Context ctx = GboardLanguageModelRuntime.application();
            if (ctx == null) throw new IllegalStateException("Application unavailable");
            bindings = val = new JSONObject(GboardLanguageModelContentVersions.asset(ctx, "target-bindings.json"));
        }
        return val.getString(key);
    }

    static String name(String key) throws Exception {
        String v = ref(key).split("->", 2)[1];
        int end = v.indexOf('(');
        return v.substring(0, end < 0 ? v.indexOf(':') : end);
    }

    static String owner(String key) throws Exception {
        String v = ref(key).split("->", 2)[0];
        return v.substring(1, v.length() - 1).replace('/', '.');
    }

    static Field field(Object r, String k) throws Exception {
        Field f = FIELDS.get(k);
        if (f != null) return f;
        (f = Class.forName(owner(k), false, r.getClass().getClassLoader()).getDeclaredField(name(k))).setAccessible(true);
        FIELDS.putIfAbsent(k, f);
        return f;
    }

    static Object read(Object r, String k) throws Exception { return field(r, k).get(r); }

    static Method method(Object r, String k, Class<?>... p) throws Exception {
        Method m = METHODS.get(k);
        if (m != null) return m;
        (m = Class.forName(owner(k), false, r.getClass().getClassLoader()).getMethod(name(k), p)).setAccessible(true);
        METHODS.putIfAbsent(k, m);
        return m;
    }

    static Object call(Object r, String k) throws Exception { return method(r, k).invoke(r); }
}
