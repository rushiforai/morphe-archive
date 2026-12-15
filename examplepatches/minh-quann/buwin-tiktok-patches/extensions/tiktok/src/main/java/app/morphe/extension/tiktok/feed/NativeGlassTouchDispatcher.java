/* Copyright 2026 Buwin contributors. */
package app.morphe.extension.tiktok.feed;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.WeakHashMap;

/** Gives the original Compose detector one uninterrupted stream before native pagers see it. */
public final class NativeGlassTouchDispatcher {
    public interface Receiver { boolean dispatch(MotionEvent event); }
    private static final WeakHashMap<Window, WeakReference<Bridge>> WINDOWS = new WeakHashMap<>();
    private NativeGlassTouchDispatcher() { }

    public static void attach(View view, Receiver receiver) {
        Window window = window(view.getContext());
        if (window != null) attach(window, receiver);
    }
    public static void detach(View view, Receiver receiver) {
        Window window = window(view.getContext());
        WeakReference<Bridge> reference = window == null ? null : WINDOWS.get(window);
        Bridge bridge = reference == null ? null : reference.get();
        if (bridge != null) bridge.receivers.removeIf(item -> item.get() == null || item.get() == receiver);
    }
    static void attach(Window window, Receiver receiver) {
        WeakReference<Bridge> reference = WINDOWS.get(window);
        Bridge bridge = reference == null ? null : reference.get();
        if (bridge == null) {
            Window.Callback inner = window.getCallback();
            if (inner == null) return;
            bridge = new Bridge();
            Bridge bound = bridge;
            window.setCallback((Window.Callback) Proxy.newProxyInstance(Window.Callback.class.getClassLoader(),
                    new Class<?>[]{Window.Callback.class}, (proxy, method, args) -> {
                        if ("dispatchTouchEvent".equals(method.getName()) && args != null
                                && args.length == 1 && args[0] instanceof MotionEvent event
                                && bound.dispatch(event)) return true;
                        try { return method.invoke(inner, args); }
                        catch (InvocationTargetException error) { throw error.getCause(); }
                    }));
            WINDOWS.put(window, new WeakReference<>(bridge));
        }
        for (WeakReference<Receiver> item : bridge.receivers) if (item.get() == receiver) return;
        bridge.receivers.add(new WeakReference<>(receiver));
    }
    /** Comment input belongs to the sheet even while the native tabs remain underneath it. */
    public static boolean covered(View view) {
        Activity activity = activity(view.getContext());
        return activity != null && app.morphe.extension.tiktok.blockauthor.FeedVisibility.isCommentSheetVisible(activity);
    }
    private static Window window(Context context) {
        Activity activity = activity(context);
        return activity == null ? null : activity.getWindow();
    }
    private static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity activity) return activity;
            Context base = ((ContextWrapper) context).getBaseContext();
            if (base == context) break;
            context = base;
        }
        return context instanceof Activity activity ? activity : null;
    }
    private static final class Bridge {
        final ArrayList<WeakReference<Receiver>> receivers = new ArrayList<>();
        WeakReference<Receiver> gesture = new WeakReference<>(null);
        boolean taken;
        boolean dispatch(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                taken = false;
                gesture.clear();
                for (int i = receivers.size() - 1; i >= 0; i--) {
                    Receiver receiver = receivers.get(i).get();
                    if (receiver == null) { receivers.remove(i); continue; }
                    if (receiver.dispatch(event)) {
                        taken = true;
                        gesture = receivers.get(i);
                        BurnInGuard.touched(action);
                        return true;
                    }
                }
                return false;
            }
            if (!taken) return false;
            try {
                Receiver receiver = gesture.get();
                if (receiver != null) receiver.dispatch(event);
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) BurnInGuard.touched(action);
                // Even a detached/hidden receiver owns the remainder of its stream. Native
                // pagers must never receive a MOVE/UP whose DOWN they did not receive.
                return true;
            } finally {
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    taken = false;
                    gesture = new WeakReference<>(null);
                }
            }
        }
    }
}
