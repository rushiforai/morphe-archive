package app.template.extension.xswipe;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.Window;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Lets a swipe open X's side drawer only when it starts in the outer 40% of the screen
 * and is within 20 degrees of horizontal. Closing the drawer and the avatar tap are untouched.
 */
public final class DrawerGuard {
    private static final String TAG = "XDrawerGuard"; // adb/aShell: logcat -d -s XDrawerGuard
    private static final float ZONE = 0.40f;
    private static final float MAX_SLOPE = 0.364f; // tan(20 degrees)

    private static boolean allowed = true;
    private static boolean deciding;
    private static boolean rtl;
    private static float downX, downY;
    private static boolean logged;

    private DrawerGuard() {
    }

    public static void install(Application app) {
        Log.i(TAG, "installed");
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity a) { wrap(a); }
            @Override public void onActivityCreated(Activity a, Bundle b) { }
            @Override public void onActivityStarted(Activity a) { }
            @Override public void onActivityPaused(Activity a) { }
            @Override public void onActivityStopped(Activity a) { }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
            @Override public void onActivityDestroyed(Activity a) { }
        });
    }

    /**
     * Called by X's drawer before it applies a drag delta or a fling velocity (positive means
     * opening). While the drawer is closed and the current gesture is not allowed, it gets 0.
     */
    public static float filter(float progress, float value) {
        // Under half open counts as closed: the resting progress is not guaranteed to be exactly 0.
        boolean block = !allowed && progress < 0.5f && value > 0f;
        if (value > 0f && !logged) {
            logged = true;
            Log.i(TAG, "filter progress=" + progress + " allowed=" + allowed + " blocked=" + block);
        }
        return block ? 0f : value;
    }

    private static void wrap(Activity activity) {
        try {
            final Window window = activity.getWindow();
            final Window.Callback original = window.getCallback();
            if (original == null) return;
            if (Proxy.isProxyClass(original.getClass())
                    && Proxy.getInvocationHandler(original) instanceof Handler) return;
            window.setCallback((Window.Callback) Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(),
                    new Class<?>[]{Window.Callback.class},
                    new Handler(window, original)));
            Log.i(TAG, "wrapped " + activity.getClass().getName());
        } catch (Throwable t) {
            Log.w(TAG, "wrap failed", t);
        }
    }

    private static void track(Window window, MotionEvent e) {
        View decor = window.getDecorView();
        int action = e.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            downX = e.getX();
            downY = e.getY();
            rtl = decor.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            float fromEdge = rtl ? decor.getWidth() - downX : downX;
            deciding = fromEdge <= decor.getWidth() * ZONE;
            allowed = false;
            logged = false;
            Log.i(TAG, "down x=" + downX + " width=" + decor.getWidth() + " inZone=" + deciding);
        } else if (action == MotionEvent.ACTION_MOVE && deciding) {
            float dx = e.getX() - downX;
            float dy = Math.abs(e.getY() - downY);
            // Twice the touch slop: the first few pixels of a thumb swipe give a noisy angle.
            float enough = 2f * ViewConfiguration.get(decor.getContext()).getScaledTouchSlop();
            if (Math.hypot(dx, dy) < enough) return;
            deciding = false;
            float opening = rtl ? -dx : dx;
            allowed = opening > 0f && dy <= opening * MAX_SLOPE;
            Log.i(TAG, "decided dx=" + opening + " dy=" + dy + " allowed=" + allowed);
        }
    }

    private static final class Handler implements InvocationHandler {
        private final Window window;
        private final Window.Callback original;

        Handler(Window window, Window.Callback original) {
            this.window = window;
            this.original = original;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if ("dispatchTouchEvent".equals(method.getName()) && args != null && args.length == 1) {
                try {
                    track(window, (MotionEvent) args[0]);
                } catch (Throwable ignored) {
                }
            }
            try {
                return method.invoke(original, args);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        }
    }
}
