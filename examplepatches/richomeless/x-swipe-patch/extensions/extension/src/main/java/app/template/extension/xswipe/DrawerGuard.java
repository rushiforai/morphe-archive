package app.template.extension.xswipe;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.Window;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Lets a swipe open X's side drawer only when it is within 20 degrees of horizontal, so a
 * diagonal scroll never opens it. Closing the drawer and the avatar tap are untouched.
 */
public final class DrawerGuard {
    private static final float MAX_SLOPE = 0.364f; // tan(20 degrees)

    private static boolean allowed = true;
    private static boolean deciding;
    private static boolean rtl;
    private static float downX, downY;
    private static boolean pagerDeciding, pagerBlocked;
    private static final java.util.Map<Object, Boolean> homePagers = new java.util.WeakHashMap<>();
    private static final java.util.Map<Window, Boolean> wrappedWindows =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static int cachedTouchSlop = -1;

    private DrawerGuard() {
    }

    public static void install(Application app) {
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
        return block ? 0f : value;
    }

    /** Called while the home timeline tabs are composed, with their PagerState. */
    public static void watchPager(Object state) {
        homePagers.put(state, Boolean.TRUE);
    }

    /**
     * Whether a pager must ignore this scroll delta. Only the home timelines and only while
     * the gesture is slanted and the pager has not committed to the switch yet.
     *
     * The angle is re-evaluated on every MOVE, so a swipe that starts horizontal and arcs
     * diagonal would turn blocked halfway, freezing the page between tabs. Once the pager
     * has visibly left its resting page the switch is committed: stop deciding, let this
     * gesture finish. A slanted swipe is decided in dispatchTouchEvent before the pager sees
     * that MOVE, so its offset is still near rest and stays blocked. The block is also
     * cleared on finger-up (see track), so the settle/fling after release is never eaten.
     */
    public static boolean blocksPager(Object state, float offset) {
        if (!pagerBlocked || !homePagers.containsKey(state)) return false;
        if (Math.abs(offset) > 0.05f) {
            pagerBlocked = false;
            pagerDeciding = false;
            return false;
        }
        return true;
    }

    private static void wrap(Activity activity) {
        try {
            final Window window = activity.getWindow();
            final Window.Callback original = window.getCallback();
            if (original == null) return;
            // Guard per Window so another proxy wrapper (e.g. SmoothScroll) cannot cause
            // unbounded re-wrapping across every onActivityResumed().
            if (Boolean.TRUE.equals(wrappedWindows.get(window))) return;
            if (Proxy.isProxyClass(original.getClass())
                    && Proxy.getInvocationHandler(original) instanceof Handler) {
                wrappedWindows.put(window, Boolean.TRUE);
                return;
            }
            window.setCallback((Window.Callback) Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(),
                    new Class<?>[]{Window.Callback.class},
                    new Handler(window, original)));
            wrappedWindows.put(window, Boolean.TRUE);
        } catch (Throwable ignored) {
        }
    }

    private static int touchSlop(View decor) {
        int slop = cachedTouchSlop;
        if (slop < 0) {
            slop = ViewConfiguration.get(decor.getContext()).getScaledTouchSlop();
            cachedTouchSlop = slop;
        }
        return slop;
    }

    private static void track(Window window, MotionEvent e) {
        View decor = window.getDecorView();
        int action = e.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            downX = e.getX();
            downY = e.getY();
            rtl = decor.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            deciding = true;
            allowed = false;
            pagerDeciding = true;
            pagerBlocked = false;
            return;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            // Release: the settle/fling animation after this must never be blocked,
            // otherwise the page stays stuck between tabs.
            pagerDeciding = false;
            pagerBlocked = false;
            return;
        }
        if (action == MotionEvent.ACTION_MOVE && pagerDeciding) {
            float dx = Math.abs(e.getX() - downX);
            float dy = Math.abs(e.getY() - downY);
            // One touch slop, so this is decided before the pager starts to move.
            if (Math.hypot(dx, dy) >= touchSlop(decor)) {
                pagerBlocked = dy > dx * MAX_SLOPE;
            }
        }
        if (action == MotionEvent.ACTION_MOVE && deciding) {
            float dx = e.getX() - downX;
            float dy = Math.abs(e.getY() - downY);
            // Twice the touch slop: the first few pixels of a thumb swipe give a noisy angle.
            float enough = 2f * touchSlop(decor);
            if (Math.hypot(dx, dy) < enough) return;
            deciding = false;
            float opening = rtl ? -dx : dx;
            allowed = opening > 0f && dy <= opening * MAX_SLOPE;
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
