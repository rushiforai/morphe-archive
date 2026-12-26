package android.app;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Config discovers the application's preferences by reflection. Keep the store in this JVM. */
public final class ActivityThread {
    public static final Map<String, Object> preferences = new ConcurrentHashMap<>();

    public static Context currentApplication() {
        return new ContextWrapper(null) {
            @Override public SharedPreferences getSharedPreferences(String name, int mode) {
                if (!name.equals("morphe_prefs") || mode != MODE_PRIVATE) throw new AssertionError(name);
                return (SharedPreferences) Proxy.newProxyInstance(SharedPreferences.class.getClassLoader(),
                        new Class<?>[]{SharedPreferences.class}, (proxy, method, args) -> {
                            if (method.getName().equals("getAll")) return new HashMap<>(preferences);
                            throw new AssertionError(method);
                        });
            }
        };
    }
}
