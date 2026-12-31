package app.template.extension.xswipe;

import android.animation.ValueAnimator;
import android.util.Log;
import android.view.animation.DecelerateInterpolator;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Slides Spaces participant avatars to their new place instead of letting them jump.
 * Compose is reached by reflection. Participant fields h/a are the same in
 * X 12.53.0-prod.01 and 12.54.3-prod.01; compose names that moved have
 * fallbacks below, each absent in the other version.
 */
public final class SpaceSlide {
    private static final String TAG = "XSpaceSlide";
    private static final LinkedHashMap<Object, Entry> ENTRIES = new LinkedHashMap<Object, Entry>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Object, SpaceSlide.Entry> eldest) {
            return size() > 300;
        }
    };
    private static Object currentKey;

    private static final class Entry {
        float x = Float.NaN, y;
        int index = -1;
        Object key;
        float tx, ty;
        Object stateX, stateY, positioned, layer;
        ValueAnimator animator;
    }

    /** Called right before each participant cell, with com.x.spaces.model.u. */
    public static void user(Object participant) {
        try {
            Object key = participant.getClass().getField("h").get(participant);
            if (key == null) key = participant.getClass().getField("a").get(participant);
            currentKey = key;
        } catch (Throwable t) {
            currentKey = null;
            Log.e(TAG, "key", t);
        }
    }

    public static Object wrap(Object modifier) {
        if (currentKey == null) return modifier;
        try {
            ClassLoader loader = SpaceSlide.class.getClassLoader();
            Entry entry = ENTRIES.get(currentKey);
            if (entry == null) {
                entry = create(loader);
                entry.key = currentKey;
                ENTRIES.put(currentKey, entry);
            }
            Class<?> modifierClass = loader.loadClass("androidx.compose.ui.Modifier");
            Class<?> function = loader.loadClass("kotlin.jvm.functions.Function1");
            // Position reader first (outer), so it never sees our own translation.
            Object result = loader.loadClass("androidx.compose.ui.layout.n")
                    .getMethod("t", modifierClass, function)
                    .invoke(null, modifier, entry.positioned);
            // Modifier.graphicsLayer: ui/graphics/n0.u in 12.53, m0.u in 12.54.3.
            Class<?> graphics;
            try {
                graphics = loader.loadClass("androidx.compose.ui.graphics.n0");
                graphics.getMethod("u", modifierClass, function);
            } catch (NoSuchMethodException e) {
                graphics = loader.loadClass("androidx.compose.ui.graphics.m0");
            }
            return graphics
                    .getMethod("u", modifierClass, function)
                    .invoke(null, result, entry.layer);
        } catch (Throwable t) {
            Log.e(TAG, "wrap", t);
            return modifier;
        }
    }

    private static Entry create(ClassLoader loader) throws Exception {
        final Entry e = new Entry();
        // mutableStateOf: runtime/i.y(Object) in 12.53, i.A(Object) in 12.54.3.
        Method stateOf;
        try {
            stateOf = loader.loadClass("androidx.compose.runtime.i").getMethod("y", Object.class);
        } catch (NoSuchMethodException ex) {
            stateOf = loader.loadClass("androidx.compose.runtime.i").getMethod("A", Object.class);
        }
        e.stateX = stateOf.invoke(null, 0f);
        e.stateY = stateOf.invoke(null, 0f);
        e.positioned = function(loader, coordinates -> moved(e, coordinates));
        e.layer = function(loader, scope -> {
            // Reading the states here is what makes Compose redraw on every animation step.
            // setTranslationX: z(float) in 12.53, y(float) in 12.54.3.
            // setTranslationY is A(float) in both.
            try {
                call(scope, "z", float.class, call(e.stateX, "getValue"));
            } catch (NoSuchMethodException ex) {
                call(scope, "y", float.class, call(e.stateX, "getValue"));
            }
            call(scope, "A", float.class, call(e.stateY, "getValue"));
        });
        return e;
    }

    private static void moved(Entry e, Object coordinates) throws Exception {
        // LayoutCoordinates: localToRoot c0(long) / size f() in 12.53,
        // d0(long) / g() in 12.54.3 (identical bodies in the impl class).
        long position;
        try {
            position = (Long) call(coordinates, "c0", long.class, 0L);
        } catch (NoSuchMethodException ex) {
            position = (Long) call(coordinates, "d0", long.class, 0L);
        }
        long size;
        try {
            size = (Long) call(coordinates, "f");
        } catch (NoSuchMethodException ex) {
            size = (Long) call(coordinates, "g");
        }
        float x = Float.intBitsToFloat((int) (position >> 32));
        float y = Float.intBitsToFloat((int) position);
        // A column change, or a new place in the list: scrolling and sheet drags are neither.
        int index = SpaceOrder.indexOf(e.key);
        boolean listMoved = index != e.index && !Float.isNaN(e.x)
                && Math.abs(y - e.y) > (int) size / 2f;
        e.index = index;
        boolean reordered = !Float.isNaN(e.x) && (listMoved
                || Math.abs(x - e.x) > (int) (size >> 32) / 2f);
        float fromX = e.tx + e.x - x;
        float fromY = e.ty + e.y - y;
        e.x = x;
        e.y = y;
        if (!reordered) return;

        if (e.animator != null) e.animator.cancel();
        translate(e, fromX, fromY);
        e.animator = ValueAnimator.ofFloat(1f, 0f);
        // Always normal speed, whatever the phone's animator scale is.
        float scale = 1f;
        try {
            scale = (Float) ValueAnimator.class.getMethod("getDurationScale").invoke(null);
        } catch (Throwable ignored) { }
        e.animator.setDuration(scale > 0 ? (long) (350 / scale) : 350);
        e.animator.setInterpolator(new DecelerateInterpolator(1.5f));
        e.animator.addUpdateListener(a -> {
            float left = (Float) a.getAnimatedValue();
            try {
                translate(e, fromX * left, fromY * left);
            } catch (Throwable t) {
                Log.e(TAG, "frame", t);
            }
        });
        e.animator.start();
    }

    private static void translate(Entry e, float tx, float ty) throws Exception {
        e.tx = tx;
        e.ty = ty;
        call(e.stateX, "setValue", Object.class, tx);
        call(e.stateY, "setValue", Object.class, ty);
    }

    private static Object call(Object target, String name) throws Exception {
        Method method = target.getClass().getMethod(name);
        method.setAccessible(true);
        return method.invoke(target);
    }

    private static Object call(Object target, String name, Class<?> type, Object value) throws Exception {
        Method method = target.getClass().getMethod(name, type);
        method.setAccessible(true);
        return method.invoke(target, value);
    }

    private interface Body {
        void run(Object argument) throws Exception;
    }

    private static Object function(ClassLoader loader, Body body) throws Exception {
        InvocationHandler handler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "equals": return proxy == args[0];
                case "hashCode": return System.identityHashCode(proxy);
                case "toString": return TAG;
                default:
                    try {
                        body.run(args[0]);
                    } catch (Throwable t) {
                        Log.e(TAG, "callback", t);
                    }
                    return null;
            }
        };
        return Proxy.newProxyInstance(loader,
                new Class<?>[]{loader.loadClass("kotlin.jvm.functions.Function1")}, handler);
    }
}
