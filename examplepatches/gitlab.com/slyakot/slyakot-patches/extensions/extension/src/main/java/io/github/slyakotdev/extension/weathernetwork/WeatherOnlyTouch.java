package io.github.slyakotdev.extension.weathernetwork;

import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;

/**
 * Makes the 8.0 tab bar work in Weather-only mode, where Weather and Maps are moved.
 *
 * <p>React Native's JavaScript still believes the tabs are in their original places and cancels a
 * press as soon as the finger moves "outside" of them. This turns a gesture that starts on either
 * half of the bar into a plain tap at the centre of that half's tab.
 */
final class WeatherOnlyTouch {
    private static WeakReference<View> home = new WeakReference<>(null);
    private static WeakReference<View> maps = new WeakReference<>(null);
    /** The tab the current gesture started on, or null when the gesture is not on the bar. */
    private static WeakReference<View> pressed;

    private WeatherOnlyTouch() {
    }

    static void install(Window window, View homeTab, View mapsTab) {
        if (window == null || homeTab == null || mapsTab == null) {
            return;
        }
        if (home.get() != homeTab) {
            home = new WeakReference<>(homeTab);
        }
        if (maps.get() != mapsTab) {
            maps = new WeakReference<>(mapsTab);
        }
        final Window.Callback original = window.getCallback();
        if (original == null || (Proxy.isProxyClass(original.getClass())
                && Proxy.getInvocationHandler(original) instanceof Handler)) {
            return;
        }
        window.setCallback((Window.Callback) Proxy.newProxyInstance(
                WeatherOnlyTouch.class.getClassLoader(),
                new Class<?>[]{Window.Callback.class}, new Handler(original)));
    }

    private static final class Handler implements java.lang.reflect.InvocationHandler {
        private final Window.Callback original;

        Handler(Window.Callback original) {
            this.original = original;
        }

        @Override
        public Object invoke(Object proxy, java.lang.reflect.Method method, Object[] args)
                throws Throwable {
            if ("dispatchTouchEvent".equals(method.getName())) {
                return dispatch(original, (MotionEvent) args[0]);
            }
            try {
                return method.invoke(original, args);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        }
    }

    private static boolean dispatch(Window.Callback original, MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            View started = PatchUi.weatherOnlyActive()
                    ? tabAt(event.getX(), event.getY()) : null;
            pressed = started == null ? null : new WeakReference<>(started);
        }
        if (pressed == null) {
            return original.dispatchTouchEvent(event);
        }
        View tab = pressed.get();
        boolean up = action == MotionEvent.ACTION_UP;
        boolean cancel = action == MotionEvent.ACTION_CANCEL;
        if (action != MotionEvent.ACTION_DOWN && !up && !cancel) {
            return true;
        }
        if (up || cancel) {
            pressed = null;
        }
        MotionEvent tap = MotionEvent.obtain(event);
        try {
            if (tab == null || !tab.isAttachedToWindow()) {
                // The screen changed during the press.
                tap.setAction(MotionEvent.ACTION_CANCEL);
                return original.dispatchTouchEvent(tap);
            }
            if (up && tabAt(event.getX(), event.getY()) != tab) {
                // The finger left the tab before it was lifted.
                tap.setAction(MotionEvent.ACTION_CANCEL);
            }
            int[] at = new int[2];
            tab.getLocationInWindow(at);
            tap.setLocation(at[0] + tab.getWidth() / 2f, at[1] + tab.getHeight() / 2f);
            return original.dispatchTouchEvent(tap);
        } finally {
            tap.recycle();
        }
    }

    private static View tabAt(float x, float y) {
        View homeTab = home.get();
        View mapsTab = maps.get();
        if (homeTab == null || mapsTab == null || !isUsable(homeTab)
                || !isUsable(mapsTab) || homeTab.getParent() != mapsTab.getParent()
                || !(homeTab.getParent() instanceof View)) {
            return null;
        }
        View bar = (View) homeTab.getParent();
        int[] at = new int[2];
        bar.getLocationInWindow(at);
        // The bar also reaches under the gesture area; only its tabs' height is tappable.
        float top = at[1] + homeTab.getTop();
        if (x < at[0] || x >= at[0] + bar.getWidth()
                || y < at[1] || y >= top + homeTab.getHeight() || isCovered(bar, x, y)) {
            return null;
        }
        return x < at[0] + bar.getWidth() / 2f ? homeTab : mapsTab;
    }

    private static boolean isUsable(View tab) {
        return tab.isShown() && tab.isAttachedToWindow() && tab.getWidth() > 0
                && tab.getHeight() > 0;
    }

    /** Whether something drawn above the bar (such as a dialog or the side panel) is at x, y. */
    private static boolean isCovered(View bar, float x, float y) {
        View child = bar;
        ViewParent parent = child.getParent();
        int[] at = new int[2];
        while (parent instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) parent;
            for (int i = group.indexOfChild(child) + 1; i < group.getChildCount(); i++) {
                View above = group.getChildAt(i);
                if (above.getVisibility() != View.VISIBLE || above.getAlpha() == 0f) {
                    continue;
                }
                above.getLocationInWindow(at);
                if (x >= at[0] && x < at[0] + above.getWidth()
                        && y >= at[1] && y < at[1] + above.getHeight()) {
                    return true;
                }
            }
            child = group;
            parent = group.getParent();
        }
        return false;
    }
}
