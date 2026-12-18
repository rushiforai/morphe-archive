/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Ported for Melo. See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */
package app.morphe.extension.instagram.patches.dm;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Exits back to the DM chat when swiping up past the last reel in a chat's reels viewer while
 * "Stop after the chat's reels" is active.
 */
@SuppressWarnings("unused")
public final class ChatReelsExit {
    static final float EXIT_SHARE = 0.25f;
    static final String LIST_TYPE = "androidx.recyclerview.widget.RecyclerView";
    static final int DRAGGING = 1;

    private static final Map<View, Boolean> PAGERS = new WeakHashMap<>();
    private static final Map<Window, Boolean> WRAPPED = new WeakHashMap<>();
    @Nullable private static Handler handler;

    private ChatReelsExit() {
    }

    public static void viewer(Object pager, Object config) {
        try {
            if (!(pager instanceof View)) return;
            View view = (View) pager;
            if (!ChatReels.viewsChat(config)) {
                PAGERS.remove(view);
                return;
            }
            PAGERS.put(view, Boolean.TRUE);
            if (view.isAttachedToWindow()) {
                watch(view);
            } else {
                view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    @Override public void onViewAttachedToWindow(@NonNull View v) {
                        v.removeOnAttachStateChangeListener(this);
                        try {
                            watch(v);
                        } catch (Throwable failure) {
                            Logger.printException(() -> "ChatReelsExit attach failure", failure);
                        }
                    }

                    @Override public void onViewDetachedFromWindow(@NonNull View v) {
                    }
                });
            }
        } catch (Throwable failure) {
            Logger.printException(() -> "ChatReelsExit viewer failure", failure);
        }
    }

    private static void watch(View pager) {
        Activity activity = ownerOf(pager);
        Window window = activity == null ? null : activity.getWindow();
        if (window == null || WRAPPED.containsKey(window)) return;
        Window.Callback inner = window.getCallback();
        if (inner == null) return;
        window.setCallback((Window.Callback) Proxy.newProxyInstance(
                ChatReelsExit.class.getClassLoader(),
                new Class<?>[]{Window.Callback.class},
                new Watcher(inner, activity)));
        WRAPPED.put(window, Boolean.TRUE);
    }

    @Nullable
    static Activity ownerOf(View pager) {
        View root = pager.getRootView();
        for (Object at = pager; at instanceof View; at = ((View) at).getParent()) {
            Activity activity = activityOf(((View) at).getContext());
            Window window = activity == null ? null : activity.getWindow();
            if (window != null && window.peekDecorView() == root) return activity;
        }
        return null;
    }

    @Nullable
    static Activity activityOf(@Nullable Context context) {
        Context at = context;
        for (int depth = 0; depth < 10 && at instanceof ContextWrapper; depth++) {
            if (at instanceof Activity) return (Activity) at;
            at = ((ContextWrapper) at).getBaseContext();
        }
        return at instanceof Activity ? (Activity) at : null;
    }

    public static Window.Callback innerOf(Window.Callback callback) {
        if (callback != null && Proxy.isProxyClass(callback.getClass())
                && Proxy.getInvocationHandler(callback) instanceof Watcher) {
            return ((Watcher) Proxy.getInvocationHandler(callback)).inner;
        }
        return callback;
    }

    @Nullable
    private static View pagerAt(View decor, float x, float y) {
        int[] at = new int[2];
        for (View pager : new ArrayList<>(PAGERS.keySet())) {
            if (pager == null || !pager.isShown() || pager.getRootView() != decor) continue;
            pager.getLocationOnScreen(at);
            if (x >= at[0] && x < at[0] + pager.getWidth() && y >= at[1] && y < at[1] + pager.getHeight()) {
                return pager;
            }
        }
        return null;
    }

    @Nullable
    static View shownPager() {
        View shown = null;
        for (View pager : new ArrayList<>(PAGERS.keySet())) {
            if (pager == null || !pager.isShown()) continue;
            if (pager.hasWindowFocus()) return pager;
            if (shown == null) shown = pager;
        }
        return shown;
    }

    static boolean isChatPager(View view) {
        return PAGERS.containsKey(view);
    }

    @Nullable
    static View listOf(View pager) {
        if (!(pager instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) pager;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            for (Class<?> type = child.getClass(); type != null; type = type.getSuperclass()) {
                if (LIST_TYPE.equals(type.getName())) return child;
            }
        }
        return null;
    }

    private static boolean dragging(View list) throws ReflectiveOperationException {
        Method state = list.getClass().getMethod("getScrollState");
        return ((Integer) state.invoke(list)) == DRAGGING;
    }

    private static Handler handler() {
        Looper main = Looper.getMainLooper();
        if (handler == null || handler.getLooper() != main) handler = new Handler(main);
        return handler;
    }

    private static final class Watcher implements InvocationHandler {
        final Window.Callback inner;
        private final WeakReference<Activity> activity;
        @Nullable private View tracking;
        private float downX;
        private float downY;

        Watcher(Window.Callback inner, Activity activity) {
            this.inner = inner;
            this.activity = new WeakReference<>(activity);
        }

        @Override public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            boolean leave = false;
            if (args != null && args.length == 1 && args[0] instanceof MotionEvent
                    && "dispatchTouchEvent".equals(method.getName())) {
                try {
                    leave = seen((MotionEvent) args[0]);
                } catch (Throwable failure) {
                    tracking = null;
                    Logger.printException(() -> "ChatReelsExit swipe tracking failure", failure);
                }
            }
            Object result;
            try {
                result = method.invoke(inner, args);
            } catch (InvocationTargetException failure) {
                throw failure.getCause() == null ? failure : failure.getCause();
            }
            if (leave) {
                handler().post(this::back);
            }
            return result;
        }

        private boolean seen(MotionEvent event) throws ReflectiveOperationException {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    tracking = null;
                    Activity owner = activity.get();
                    Window window = owner == null ? null : owner.getWindow();
                    View decor = window == null ? null : window.peekDecorView();
                    if (decor == null || PAGERS.isEmpty() || !ChatReels.stop()) return false;
                    tracking = pagerAt(decor, event.getRawX(), event.getRawY());
                    downX = event.getRawX();
                    downY = event.getRawY();
                    return false;
                case MotionEvent.ACTION_UP:
                    View pager = tracking;
                    tracking = null;
                    if (pager == null) return false;
                    float dy = downY - event.getRawY();
                    float dx = Math.abs(event.getRawX() - downX);
                    if (dy < EXIT_SHARE * pager.getHeight() || dy <= 2 * dx) return false;
                    View list = listOf(pager);
                    boolean more = list != null && list.canScrollVertically(1);
                    boolean held = list != null && dragging(list);
                    return list != null && !more && held;
                case MotionEvent.ACTION_POINTER_DOWN:
                case MotionEvent.ACTION_CANCEL:
                    tracking = null;
                    return false;
                default:
                    return false;
            }
        }

        @SuppressWarnings("deprecation")
        private void back() {
            try {
                Activity owner = activity.get();
                if (owner != null && !owner.isFinishing() && !owner.isDestroyed()) owner.onBackPressed();
            } catch (Throwable failure) {
                Logger.printException(() -> "ChatReelsExit back failure", failure);
            }
        }
    }

    static void resetForTests() {
        PAGERS.clear();
        WRAPPED.clear();
    }
}
