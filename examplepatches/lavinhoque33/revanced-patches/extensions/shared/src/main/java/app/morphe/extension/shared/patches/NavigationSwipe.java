/*
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.patches;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Observes the activity window so horizontal tab gestures can start anywhere on screen.
 * Uses the live tab views rather than an enum list, preserving custom actions and visual order.
 */
public final class NavigationSwipe {
    private static final WeakHashMap<Window, NavigationSwipe> windows = new WeakHashMap<>();
    private final List<WeakReference<View>> tabs = new ArrayList<>();
    private final Rect touchBounds = new Rect();
    private final int[] screenLocation = new int[2];
    private final List<View> visible = new ArrayList<>();
    private final Comparator<View> byScreenPosition = Comparator.comparingInt(tab -> {
        tab.getLocationOnScreen(screenLocation);
        return screenLocation[0];
    });
    private float density;
    private float startX, startY;
    private boolean tracking, consumed;

    private NavigationSwipe() { }

    /** Register a tab without retaining its activity after the window is destroyed. */
    public static void register(View tab) {
        Context context = tab.getContext();
        while (context instanceof ContextWrapper && !(context instanceof Activity)) {
            Context base = ((ContextWrapper) context).getBaseContext();
            if (base == context) return;
            context = base;
        }
        if (!(context instanceof Activity)) return;
        Window window = ((Activity) context).getWindow();
        NavigationSwipe swipe = windows.get(window);
        if (swipe == null) {
            swipe = new NavigationSwipe();
            NavigationSwipe handler = swipe;
            Window.Callback original = window.getCallback();
            if (original == null) return;
            window.setCallback((Window.Callback) Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(), new Class<?>[]{Window.Callback.class},
                    (proxy, method, args) -> {
                        if (method.getName().equals("dispatchTouchEvent")
                                && handler.onTouch((MotionEvent) args[0], original)) return true;
                        try {
                            return method.invoke(original, args);
                        } catch (InvocationTargetException ex) {
                            throw ex.getCause();
                        }
                    }));
            windows.put(window, swipe);
        }
        for (WeakReference<View> ref : swipe.tabs) {
            if (ref.get() == tab) return;
        }
        swipe.tabs.removeIf(ref -> ref.get() == null);
        swipe.tabs.add(new WeakReference<>(tab));
    }

    /** Leaves the rest of the current touch to a view that handles horizontal drags itself. */
    public static void stopTracking(View view) {
        View root = view.getRootView();
        for (Map.Entry<Window, NavigationSwipe> entry : windows.entrySet()) {
            if (entry.getKey().peekDecorView() == root) entry.getValue().tracking = false;
        }
    }

    private static boolean selected(View view) {
        if (view.isSelected() || view.isActivated()) return true;
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                if (selected(group.getChildAt(i))) return true;
            }
        }
        return false;
    }

    private static boolean isVisibleTab(View tab) {
        return tab != null && tab.isShown() && tab.isEnabled() && tab.getWidth() > 0 && tab.getHeight() > 0;
    }

    private View rootWithMultipleTabs() {
        View first = null;
        for (int index = 0; index < tabs.size(); index++) {
            View tab = tabs.get(index).get();
            if (isVisibleTab(tab)) {
                if (first != null) return first.getRootView();
                first = tab;
            }
        }
        return null;
    }

    private View adjacentTab(boolean forward) {
        try {
            for (int index = 0; index < tabs.size(); index++) {
                View tab = tabs.get(index).get();
                if (isVisibleTab(tab)) visible.add(tab);
            }
            if (visible.size() < 2) return null;

            visible.sort(byScreenPosition);
            int current = -1;
            for (int index = 0; index < visible.size(); index++) {
                if (selected(visible.get(index))) {
                    current = index;
                    break;
                }
            }

            // When the current tab is hidden, enter the visible row from the relevant edge.
            int next = current < 0 ? (forward ? 0 : visible.size() - 1) : current + (forward ? 1 : -1);
            return next < 0 || next >= visible.size() ? null : visible.get(next);
        } finally {
            visible.clear();
        }
    }

    /**
     * Reserve gestures starting on horizontal shelves for their native scroll handler.
     * Check both directions at touch down so reaching a shelf edge cannot switch tabs.
     */
    private boolean touchesHorizontalScroller(View view, int x, int y) {
        if (!view.isShown() || !view.getGlobalVisibleRect(touchBounds) || !touchBounds.contains(x, y)) {
            return false;
        }
        if (view.canScrollHorizontally(-1) || view.canScrollHorizontally(1)) return true;
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                if (touchesHorizontalScroller(group.getChildAt(i), x, y)) return true;
            }
        }
        return false;
    }

    /** Cancel the original stream before activating a tab, avoiding a second click on release. */
    private boolean onTouch(MotionEvent event, Window.Callback original) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            consumed = false;
            tracking = false;
            View root = rootWithMultipleTabs();
            if (root == null) return false;

            root.getLocationOnScreen(screenLocation);
            tracking = !touchesHorizontalScroller(root,
                    (int) event.getRawX() - screenLocation[0], (int) event.getRawY() - screenLocation[1]);
            density = root.getResources().getDisplayMetrics().density;
            startX = event.getX();
            startY = event.getY();
        } else if (consumed) {
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) consumed = false;
            return true;
        } else if (action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_CANCEL
                || action == MotionEvent.ACTION_UP) {
            tracking = false;
        } else if (tracking && action == MotionEvent.ACTION_MOVE) {
            float dx = event.getX() - startX;
            float dy = event.getY() - startY;
            if (Math.abs(dy) > 24 * density && Math.abs(dy) >= Math.abs(dx)) tracking = false;
            if (Math.abs(dx) < 72 * density || Math.abs(dx) < Math.abs(dy) * 2) return false;
            tracking = false;
            View target = adjacentTab(dx < 0);
            if (target == null) return false;
            MotionEvent cancel = MotionEvent.obtain(event);
            cancel.setAction(MotionEvent.ACTION_CANCEL);
            original.dispatchTouchEvent(cancel);
            cancel.recycle();
            consumed = true;
            // Dispatch a real tap: replacement Music tabs use an OnTouchListener.
            long now = SystemClock.uptimeMillis();
            MotionEvent tap = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN,
                    target.getWidth() / 2f, target.getHeight() / 2f, 0);
            target.dispatchTouchEvent(tap);
            tap.setAction(MotionEvent.ACTION_UP);
            target.dispatchTouchEvent(tap);
            tap.recycle();
            return true;
        }
        return false;
    }
}
