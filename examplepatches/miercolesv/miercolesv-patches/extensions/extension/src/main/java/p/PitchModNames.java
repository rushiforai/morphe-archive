package p;

import android.util.Log;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/**
 * Names of Spotify's obfuscated classes, found by the patch in this build's code (they change
 * with every update). The patch replaces the string returned by spec() with lines
 * "key=value": a type descriptor (Lp/abc;) or a method descriptor (Lp/abc;-><init>(...)V).
 * A missing key turns the feature that needs it off instead of crashing.
 *
 * Keys: unit (kotlin.Unit), menuFn (song menu click callback), row (settings row constructor),
 * rowAction (action component constructor), rowAnalytics, rowCallbacks.
 */
public final class PitchModNames {
    private static final String TAG = "PitchMod";
    private static Map<String, String> map;
    private static Object unit;

    /** Replaced by the patch. */
    static String spec() {
        return "";
    }

    static synchronized String get(String key) {
        if (map == null) {
            map = new HashMap<String, String>();
            for (String line : spec().split("\n")) {
                int eq = line.indexOf('=');
                if (eq > 0) map.put(line.substring(0, eq), line.substring(eq + 1));
            }
            Log.d(TAG, "names: " + map.keySet());
        }
        return map.get(key);
    }

    static ClassLoader loader() {
        return PitchModNames.class.getClassLoader();
    }

    /** Class of a type descriptor (Lp/abc;, [Lp/abc;, I, Z ...). */
    static Class<?> type(String d) throws ClassNotFoundException {
        switch (d) {
            case "I": return int.class;
            case "Z": return boolean.class;
            case "J": return long.class;
            case "D": return double.class;
            case "F": return float.class;
            case "B": return byte.class;
            case "S": return short.class;
            case "C": return char.class;
            case "V": return void.class;
            default: break;
        }
        if (d.startsWith("[")) return Class.forName(d.replace('/', '.'), false, loader());
        return Class.forName(d.substring(1, d.length() - 1).replace('/', '.'), false, loader());
    }

    static Class<?> cls(String key) {
        String d = get(key);
        try { return d == null ? null : type(d); } catch (Throwable t) { Log.w(TAG, "class " + key + " " + d, t); return null; }
    }

    /** Parameter types of a method descriptor "Lp/a;-><init>(Lp/b;IZ)V". */
    static String[] params(String desc) {
        String p = desc.substring(desc.indexOf('(') + 1, desc.indexOf(')'));
        java.util.ArrayList<String> out = new java.util.ArrayList<String>();
        for (int i = 0; i < p.length(); ) {
            int s = i;
            while (p.charAt(i) == '[') i++;
            if (p.charAt(i) == 'L') i = p.indexOf(';', i);
            i++;
            out.add(p.substring(s, i));
        }
        return out.toArray(new String[0]);
    }

    /** Constructor of a method descriptor key, or null. */
    static Constructor<?> ctor(String key) {
        String d = get(key);
        if (d == null) return null;
        try {
            Class<?> c = type(d.substring(0, d.indexOf("->")));
            String[] ps = params(d);
            Class<?>[] types = new Class<?>[ps.length];
            for (int i = 0; i < ps.length; i++) types[i] = type(ps[i]);
            Constructor<?> k = c.getDeclaredConstructor(types);
            k.setAccessible(true);
            return k;
        } catch (Throwable t) {
            Log.w(TAG, "constructor " + key + " " + d, t);
            return null;
        }
    }

    /** kotlin.Unit's instance (returned by Kotlin callbacks), or null. */
    static synchronized Object unit() {
        if (unit == null) {
            Class<?> c = cls("unit");
            if (c != null) for (Field f : c.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) && f.getType() == c) {
                    try { f.setAccessible(true); unit = f.get(null); } catch (Throwable ignored) { }
                    break;
                }
            }
        }
        return unit;
    }

    /** Called with the arguments of every callback method (not Object's). */
    interface Call {
        Object call(Object[] args);
    }

    /** An object implementing the given Spotify callback interfaces (Kotlin lambdas). */
    static Object callback(final Call call, Class<?>... interfaces) {
        return Proxy.newProxyInstance(loader(), interfaces, new InvocationHandler() {
            public Object invoke(Object self, Method m, Object[] args) {
                if (m.getDeclaringClass() == Object.class) {
                    if (m.getName().equals("equals")) return self == args[0];
                    if (m.getName().equals("hashCode")) return System.identityHashCode(self);
                    return "PitchModCallback";
                }
                return call.call(args == null ? new Object[0] : args);
            }
        });
    }
}
