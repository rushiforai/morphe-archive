package app.schweizerle.extension.beeper;

import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;

/**
 * The Compose modifiers the patches add to Beeper's own elements, under their names in 4.64.0.
 * If one is missing, the element keeps the modifier it came with.
 */
final class ComposeBridge {
    private static Method background, padding, corner;
    private static boolean unavailable;
    private static Method positioned, drawBehind, then, localToWindow;
    private static Class<?> function;
    private static Object empty;
    private static boolean followFailed;

    private ComposeBridge() {
    }

    /** Modifier.background(color, RoundedCornerShape(radius)). */
    static Object background(Object modifier, int argb, float radiusDp) {
        if (!ready(modifier)) return modifier;
        try {
            return background.invoke(null, SchemeColors.fromArgb(argb), corner.invoke(null, radiusDp), modifier);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return unavailable(modifier, e);
        }
    }

    /** Modifier.background(color, shape) with a shape of Beeper's own. */
    static Object background(Object modifier, int argb, Object shape) {
        if (!ready(modifier)) return modifier;
        try {
            return background.invoke(null, SchemeColors.fromArgb(argb), shape, modifier);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return unavailable(modifier, e);
        }
    }

    /** Where an element's corner lies in the window, as two packed floats. Fails once the element is gone. */
    static long inWindow(Object coordinates) throws ReflectiveOperationException {
        if (localToWindow == null) {
            localToWindow = Class.forName("androidx.compose.ui.layout.LayoutCoordinates", false,
                    coordinates.getClass().getClassLoader()).getMethod("f", long.class);
        }
        return (Long) localToWindow.invoke(coordinates, 0L);
    }

    static boolean isAttached(Object coordinates) {
        try {
            inWindow(coordinates);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    /** Modifier.padding(horizontal, vertical). */
    static Object padding(Object modifier, float horizontalDp, float verticalDp) {
        if (!ready(modifier)) return modifier;
        try {
            return padding.invoke(null, modifier, horizontalDp, verticalDp);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return unavailable(modifier, e);
        }
    }

    /** One callback of Compose, which hands over a single argument and expects nothing back. */
    interface Callback {
        void call(Object argument);
    }

    /**
     * Puts two callbacks in front of a background: one gets the element's coordinates whenever it
     * has moved, the other runs right before the background is drawn.
     */
    static Object follow(Object background, Callback moved, Callback drawing) {
        if (followFailed) return background;
        try {
            if (then == null) {
                ClassLoader loader = ComposeBridge.class.getClassLoader();
                Class<?> modifier = Class.forName("androidx.compose.ui.Modifier", false, loader);
                function = Class.forName("vd5", false, loader);
                Field companion = Class.forName("x39", true, loader).getDeclaredField("c");
                companion.setAccessible(true);
                empty = companion.get(null);
                positioned = find(loader, "fjh", "b", null, function);
                drawBehind = find(loader, "wsg", "b", null, function);
                then = modifier.getMethod("then", modifier);
            }
            Object placed = positioned.invoke(null, empty, proxy(moved));
            return then.invoke(drawBehind.invoke(null, placed, proxy(drawing)), background);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            followFailed = true;
            Log.w("SchweizerlePatches", "Bubble position unavailable", e);
            return background;
        }
    }

    private static Object proxy(Callback callback) {
        return Proxy.newProxyInstance(function.getClassLoader(), new Class<?>[]{function}, (self, method, args) -> {
            switch (method.getName()) {
                case "equals":
                    return self == args[0];
                case "hashCode":
                    return System.identityHashCode(self);
                case "toString":
                    return "SchweizerleCallback";
                default:
                    if (args != null && args.length == 1) callback.call(args[0]);
                    return null;
            }
        });
    }

    private static boolean ready(Object modifier) {
        if (unavailable || modifier == null) return false;
        if (background != null) return true;
        try {
            ClassLoader loader = ComposeBridge.class.getClassLoader();
            corner = find(loader, "ykb", "b", float.class);
            padding = find(loader, "zjh", "h", null, float.class, float.class);
            background = find(loader, "x38", "c", long.class, null, null);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            unavailable(modifier, e);
            return false;
        }
    }

    private static Object unavailable(Object modifier, Exception e) {
        unavailable = true;
        Log.w("SchweizerlePatches", "Compose bridge unavailable", e);
        return modifier;
    }

    /** Null in the parameter list stands for any reference type. */
    private static Method find(ClassLoader loader, String owner, String name, Class<?>... parameters)
            throws ReflectiveOperationException {
        for (Method method : Class.forName(owner, false, loader).getDeclaredMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (!method.getName().equals(name) || !Modifier.isStatic(method.getModifiers())
                    || types.length != parameters.length) continue;
            boolean matches = true;
            for (int i = 0; i < types.length; i++) {
                matches &= parameters[i] == null ? !types[i].isPrimitive() : types[i] == parameters[i];
            }
            if (matches) {
                method.setAccessible(true);
                return method;
            }
        }
        throw new NoSuchMethodException(owner + "." + name);
    }
}
