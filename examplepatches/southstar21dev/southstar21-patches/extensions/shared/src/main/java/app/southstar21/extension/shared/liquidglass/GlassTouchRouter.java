package app.southstar21.extension.shared.liquidglass;

import android.content.res.Resources;
import android.view.MotionEvent;
import android.view.Window;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.WeakHashMap;

/**
 * Lets a drag on the glass tab bar glide the lens instead of going to whatever under it handles
 * horizontal drags (the app's swipe navigation, a scrolling tab layout, pages that swipe
 * sideways).
 * <p>
 * Everything goes through the app normally, so taps, double taps and long presses on the tabs
 * behave as before, and anything covering the bar (bottom sheets) keeps working. Only when a
 * gesture that started on the pill turns into a horizontal drag does this cancel the app's half
 * of it and hand the rest to the lens. Each app's router adds its own steps through the hooks.
 */
public abstract class GlassTouchRouter<L extends GlassTouchRouter.Lens> implements InvocationHandler {
    /** Where events go when they're not the lens's: the window, or a view's own dispatch. */
    public interface Dispatch {
        boolean dispatch(MotionEvent event);
    }

    /** The lens over the tab bar, which the router drives. Its view methods come from View. */
    public interface Lens {
        /** Whether the down the app just got landed on the pill. */
        boolean claimedDown();

        void clearClaimedDown();

        void beginPress(float localX);

        boolean shouldStartDrag(float downLocalX, float localX);

        void dragTo(float localX);

        void endDrag(float localX);

        void release();

        /** The content scrolled by {@code dy} px under the bar (finger moving up is negative). */
        void onContentScroll(float dy);

        void getLocationOnScreen(int[] location);

        int getHeight();

        Resources getResources();
    }

    /** Makes an app's router for a window's callback. */
    protected interface Factory<R> {
        R make(Window.Callback original);
    }

    /** The window's callback, or null for a router of a view (the settings preview). */
    protected final Window.Callback window;
    protected final Dispatch original;
    /** Not final: a tab bar the app makes again in the same window takes over its router. */
    protected L lens;
    private final int[] location = new int[2];
    private boolean tracking;
    private boolean dragging;
    private float downX;
    // Vertical travel of a gesture on the content, for shrinking or hiding the bar on scroll.
    private float lastRawX, lastRawY, scrollDx, scrollDy;

    protected GlassTouchRouter(Window.Callback window, L lens) {
        this.window = window;
        this.original = window::dispatchTouchEvent;
        this.lens = lens;
    }

    /**
     * A router for a view (the settings preview) rather than a window: the view calls
     * {@link #dispatchTouchEvent} from its own, with {@code original} its super method.
     */
    protected GlassTouchRouter(Dispatch original, L lens) {
        this.window = null;
        this.original = original;
        this.lens = lens;
    }

    /**
     * The router installed on each window. Weak both ways: the window's callback (the proxy)
     * keeps its router, and a router kept here as a plain value would keep its window too.
     */
    private static final WeakHashMap<Window, WeakReference<GlassTouchRouter<?>>> ROUTERS = new WeakHashMap<>();

    /**
     * Routes {@code window}'s touches through a router {@code factory} makes. Once per window:
     * told so by the window itself rather than by its callback being a Proxy, which another
     * bundle's wrapper can be too. Installed again for a new tab bar, the router moves over to
     * the new lens.
     *
     * @return the new router, or null if the window already had one or has no callback
     */
    @SuppressWarnings("unchecked")
    protected static <L extends Lens, R extends GlassTouchRouter<L>> R install(
            Window window, L lens, Factory<R> factory) {
        WeakReference<GlassTouchRouter<?>> ref = ROUTERS.get(window);
        GlassTouchRouter<?> installed = ref != null ? ref.get() : null;
        if (installed != null) {
            ((GlassTouchRouter<L>) installed).lens = lens;
            return null;
        }
        Window.Callback original = window.getCallback();
        if (original == null) return null;
        R router = factory.make(original);
        window.setCallback((Window.Callback) Proxy.newProxyInstance(
                Window.Callback.class.getClassLoader(),
                new Class<?>[]{Window.Callback.class},
                router));
        ROUTERS.put(window, new WeakReference<>(router));
        return router;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if ("dispatchTouchEvent".equals(method.getName()) && args != null && args.length == 1) {
            return dispatchTouchEvent((MotionEvent) args[0]);
        }
        onWindowCall(method, args);
        // The proxy is its own object, not the callback it wraps.
        if ("equals".equals(method.getName()) && args != null && args.length == 1) return proxy == args[0];
        if ("hashCode".equals(method.getName()) && args == null) return System.identityHashCode(proxy);
        try {
            return method.invoke(window, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    // region Hooks

    /** Any other call on the window's callback, before it goes through. */
    protected void onWindowCall(Method method, Object[] args) {
    }

    /** Every touch, before the router looks at it. */
    protected void onTouch(MotionEvent event) {
    }

    /** A new gesture starts, before the app sees its down. */
    protected void onGestureStart(MotionEvent event) {
    }

    /**
     * A quick tap on the pill lifted without a drag: true to cancel it for the app and let the
     * lens finish it instead.
     */
    protected boolean takeTap(MotionEvent up) {
        return false;
    }

    /** The finger travelled far enough up or down: whether to count it as the content scrolling. */
    protected boolean countTravel() {
        return true;
    }

    // endregion

    public boolean dispatchTouchEvent(MotionEvent event) {
        onTouch(event);
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            tracking = false;
            dragging = false;
            lens.clearClaimedDown();
            lastRawX = event.getRawX();
            lastRawY = event.getRawY();
            scrollDx = scrollDy = 0f;
            onGestureStart(event);
            // The app gets the down as usual; the lens only notes whether it was on the pill.
            boolean handled = original.dispatch(event);
            if (lens.claimedDown()) {
                tracking = true;
                downX = localX(event);
                lens.beginPress(downX);
            }
            return handled;
        }
        if (!tracking) {
            if (action == MotionEvent.ACTION_MOVE) trackContentScroll(event);
            return original.dispatch(event);
        }

        float x = localX(event);
        switch (action) {
            case MotionEvent.ACTION_MOVE:
                if (!dragging && lens.shouldStartDrag(downX, x)) {
                    dragging = true;
                    // From here on the gesture is ours: the app must not see a tap or a swipe.
                    cancelForApp(event);
                }
                if (dragging) {
                    lens.dragTo(x);
                    return true;
                }
                // Held back: the app only needs the down and the up for its taps, double taps
                // and long presses. Seeing the finger start to move would let anything that swipes
                // (Instagram's swipe navigation: left on the home feed opens Messages) measure a
                // fling, which it then finishes when the drag cancels it, opening another tab.
                return true;
            case MotionEvent.ACTION_UP:
                tracking = false;
                if (dragging) {
                    lens.endDrag(x);
                    return true;
                }
                if (leftPill(event)) {
                    // Slid off the bar before lifting: no tap, as on any button. The app saw none
                    // of the moves, so it has to be told.
                    cancelForApp(event);
                    lens.release();
                    return true;
                }
                if (takeTap(event)) {
                    cancelForApp(event);
                    return true;
                }
                lens.release();
                return original.dispatch(event);
            case MotionEvent.ACTION_CANCEL:
                tracking = false;
                lens.release();
                return dragging || original.dispatch(event);
            default:
                return dragging || original.dispatch(event);
        }
    }

    /** Whether the finger is above or below the lens, by more than a finger's wobble. */
    private boolean leftPill(MotionEvent event) {
        lens.getLocationOnScreen(location);
        float slop = 8 * lens.getResources().getDisplayMetrics().density;
        float y = event.getRawY() - location[1];
        return y < -slop || y > lens.getHeight() + slop;
    }

    private void cancelForApp(MotionEvent event) {
        MotionEvent cancel = MotionEvent.obtain(event);
        cancel.setAction(MotionEvent.ACTION_CANCEL);
        original.dispatch(cancel);
        cancel.recycle();
    }

    private void trackContentScroll(MotionEvent event) {
        scrollDx += event.getRawX() - lastRawX;
        scrollDy += event.getRawY() - lastRawY;
        lastRawX = event.getRawX();
        lastRawY = event.getRawY();
        float threshold = 24 * lens.getResources().getDisplayMetrics().density;
        if (Math.abs(scrollDy) > threshold && Math.abs(scrollDy) > Math.abs(scrollDx) * 1.5f) {
            if (!countTravel()) return;
            // Finger moving up scrolls the content down.
            lens.onContentScroll(scrollDy);
            scrollDx = scrollDy = 0f;
        } else if (Math.abs(scrollDx) > threshold) {
            scrollDx = scrollDy = 0f;
        }
    }

    private float localX(MotionEvent event) {
        lens.getLocationOnScreen(location);
        return event.getRawX() - location[0];
    }
}
