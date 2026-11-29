package app.template.extension.extension;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MotionEvent;
import android.view.Window;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public final class SearchSheet {
    private static final Handler HANDLER = new Handler(Looper.getMainLooper());
    private static WeakReference<Object> collector = new WeakReference<>(null);
    private static final long TIMEOUT_MS = 10000;
    private static boolean down;
    private static boolean beforeFirstTouch = true;
    private static final Runnable AUTO_HIDE = () -> {
        Object item = collector.get();
        if (item == null || down) return;
        try {
            Object state = sheet(item);
            Object settled = state.getClass().getMethod(is528(state) ? "i" : "h").invoke(state);
            if (!(settled instanceof Enum) || "Hidden".equals(((Enum<?>) settled).name())) return;
            Method emit = null;
            for (Method m : item.getClass().getDeclaredMethods())
                if (m.getName().equals("emit") && m.getParameterCount() == 2) { emit = m; break; }
            if (emit == null) throw new NoSuchMethodException("emit");
            emit.setAccessible(true);
            emit.invoke(item, null, null);
        } catch (Throwable e) { Log.w("WazeSearchPatch", "Auto-hide failed", e); }
    };

    private static Object field(Object object, String name) throws Exception {
        Field field = object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(object);
    }
    private static Object sheet(Object item) throws Exception {
        Object screen = field(item, "a");
        Method holderMethod;
        try {
            Method candidate = screen.getClass().getMethod("b");
            holderMethod = candidate.getReturnType().getName().equals("com.waze.main_screen.af")
                    ? candidate : screen.getClass().getMethod("a");
        } catch (NoSuchMethodException e) { holderMethod = screen.getClass().getMethod("a"); }
        Object holder = holderMethod.invoke(screen);
        return holder.getClass().getMethod("c").invoke(holder);
    }
    private static boolean is528(Object state) { return state.getClass().getName().equals("com.waze.ab.a.c.ad"); }
    private static void schedule() {
        HANDLER.removeCallbacks(AUTO_HIDE);
        if (!down && collector.get() != null) HANDLER.postDelayed(AUTO_HIDE, TIMEOUT_MS);
    }
    public static void register(Object item) {
        try {
            Object id;
            try { id = field(item, "$cid"); } catch (NoSuchFieldException ignored) { id = field(item, "c"); }
            if (((Integer) id) != 1) return;
            collector = new WeakReference<>(item);
            schedule();
        } catch (Throwable e) { Log.w("WazeSearchPatch", "Registration failed", e); }
    }
    public static Object toggle(Object holder, Object continuation) throws Throwable {
        try {
            Object state = holder.getClass().getMethod("c").invoke(holder);
            Object current = state.getClass().getMethod(is528(state) ? "j" : "i").invoke(state);
            boolean hidden = current instanceof Enum && "Hidden".equals(((Enum<?>) current).name());
            Method transition = null;
            for (Method m : state.getClass().getMethods())
                if (m.getName().equals(is528(state) ? (hidden ? "p" : "n") : (hidden ? "o" : "m")) && m.getParameterCount() == 1 && m.getParameterTypes()[0].isInstance(continuation)) { transition = m; break; }
            if (transition == null) throw new NoSuchMethodException("sheet transition");
            Object result = transition.invoke(state, continuation);
            schedule();
            return result;
        } catch (InvocationTargetException e) { throw e.getCause(); }
    }
    public static Object predictionTransition(Object state, Object continuation) throws Throwable {
        try {
            String target = is528(state) ? (beforeFirstTouch ? "l" : "o") : (beforeFirstTouch ? "k" : "n");
            for (Method method : state.getClass().getMethods()) {
                if (method.getName().equals(target) && method.getParameterCount() == 1
                        && method.getParameterTypes()[0].isInstance(continuation)) {
                    return method.invoke(state, continuation);
                }
            }
            throw new NoSuchMethodException("prediction sheet transition " + target);
        } catch (InvocationTargetException e) { throw e.getCause(); }
    }
    public static void install(Activity activity) {
        try {
            beforeFirstTouch = true;
            Window window = activity.getWindow();
            Window.Callback original = window.getCallback();
            if (original == null || Proxy.isProxyClass(original.getClass())) return;
            Window.Callback wrapped = (Window.Callback) Proxy.newProxyInstance(
                Window.Callback.class.getClassLoader(), new Class<?>[]{Window.Callback.class}, (proxy, method, args) -> {
                    if ("dispatchTouchEvent".equals(method.getName()) && args != null && args[0] instanceof MotionEvent) {
                        int action = ((MotionEvent) args[0]).getActionMasked();
                        if (action == MotionEvent.ACTION_DOWN) { beforeFirstTouch = false; down = true; HANDLER.removeCallbacks(AUTO_HIDE); }
                        else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) { down = false; schedule(); }
                    }
                    try { return method.invoke(original, args); }
                    catch (InvocationTargetException e) { throw e.getCause(); }
                });
            window.setCallback(wrapped);
        } catch (Throwable e) { Log.w("WazeSearchPatch", "Touch monitoring unavailable", e); }
    }
}
