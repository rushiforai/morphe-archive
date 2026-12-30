package app.template.extension;

import android.content.Context;
import android.view.View;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;

/**
 * Puts ordinary Android views inside Firefox's Compose screens, so they sit in the page and
 * scroll with it. Compose's names are shortened and change every build, so the patch fills in
 * the class name and everything else is found by shape.
 */
final class Compose {
    private Compose() {}

    interface Factory {
        View create(Context context);
    }

    /** The class holding Compose's AndroidView. The patch replaces the empty text. */
    private static String androidView() {
        return "";
    }

    /**
     * Must be called while Compose is drawing, with the composer it passed in. Firefox's build
     * of AndroidView has no usable "update" step, so callers keep the view and update it.
     */
    static void view(Object composer, Factory factory) {
        try {
            Class<?> holder = Class.forName(androidView(), false, composer.getClass().getClassLoader());
            for (Method method : holder.getDeclaredMethods()) {
                Class<?>[] types = method.getParameterTypes();
                if (!Modifier.isStatic(method.getModifiers()) || types.length != 6
                        || !types[0].getName().equals("kotlin.jvm.functions.Function1")
                        || types[4] != int.class || types[5] != int.class) continue;
                method.setAccessible(true);
                Object create = proxy(types[0],
                        (proxy, called, args) -> factory.create((Context) args[0]));
                // The last number says which arguments to leave at their usual values.
                method.invoke(null, create, null, null, composer, 0, 6);
                return;
            }
            android.util.Log.w("FirefoxMods", "AndroidView not found");
        } catch (Exception e) {
            android.util.Log.w("FirefoxMods", "Could not add a view to the page", e);
        }
    }

    /** An object of a one-method interface. */
    static Object proxy(Class<?> type, InvocationHandler call) {
        return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type},
                (proxy, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        switch (method.getName()) {
                            case "equals": return proxy == args[0];
                            case "hashCode": return System.identityHashCode(proxy);
                            default: return type.getSimpleName();
                        }
                    }
                    return call.invoke(proxy, method, args);
                });
    }
}
