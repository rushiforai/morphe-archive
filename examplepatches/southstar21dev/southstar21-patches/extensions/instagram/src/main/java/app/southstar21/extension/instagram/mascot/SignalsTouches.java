package app.southstar21.extension.instagram.mascot;

import static app.southstar21.extension.instagram.mascot.MascotSignals.viewAt;
import static app.southstar21.extension.instagram.mascot.MascotSignals.isRecyclerView;
import static app.southstar21.extension.instagram.mascot.MascotSignals.MEDIA_MIN_WIDTH;
import static app.southstar21.extension.instagram.mascot.MascotSignals.MEDIA_MIN_DP;
import static app.southstar21.extension.instagram.mascot.MascotSignals.buttonOf;

import android.graphics.RectF;
import android.view.ActionMode;
import android.view.KeyEvent;
import android.view.KeyboardShortcutGroup;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.TextView;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.List;
import app.southstar21.extension.instagram.mascot.MascotSignals.Listener;

/** Touches on Instagram's window, seen through a wrapper around its callback: taps, double taps on posts and flings. */
final class SignalsTouches {
    private final MascotSignals signals;

    SignalsTouches(MascotSignals signals) {
        this.signals = signals;
    }

    abstract static class Tap {
        final Window.Callback base;
        volatile MascotSignals owner;

        Tap(Window.Callback base, MascotSignals owner) {
            this.base = base;
            this.owner = owner;
        }

        final void see(MotionEvent event) {
            MascotSignals o = owner;
            if (o != null) o.windowTouches.observe(event);
        }
    }

    /** The wrapper we installed and what it is, and the callback last seen on top of the window. */
    Tap tap;
    Window.Callback hooked;
    private Window.Callback seenTop;

    /**
     * Wraps {@code base}. The glass bar's touch router won't wrap a callback that is already a
     * Proxy (that's how it tells it's installed). So over a Proxy (the router is in) we're a
     * Proxy too, which keeps it from installing twice; over anything else we're a plain class,
     * so the router can still go on top of us when the glass bar is switched on later.
     */
    void hook(Window window, Window.Callback base) {
        Window.Callback wrapper;
        Tap t;
        if (Proxy.isProxyClass(base.getClass())) {
            ProxyTap p = new ProxyTap(base, signals);
            wrapper = (Window.Callback) Proxy.newProxyInstance(Window.Callback.class.getClassLoader(),
                    new Class<?>[]{Window.Callback.class}, p);
            t = p;
        } else {
            CallbackTap c = new CallbackTap(base, signals);
            wrapper = c;
            t = c;
        }
        window.setCallback(wrapper);
        tap = t;
        hooked = wrapper;
        seenTop = wrapper;
    }

    /**
     * The window's callback changed since we last looked: fine if whoever set it wrapped us,
     * otherwise we were replaced, so we wrap the new one (the old wrapper, if it's still
     * somewhere, passes everything through without reporting).
     */
    void checkHook() {
        Window window = signals.windowRef.get();
        if (window == null) return;
        Window.Callback top = window.getCallback();
        if (top == null || top == seenTop) return;
        if (hooked != null && wraps(top, hooked, 0)) {
            seenTop = top;
            return;
        }
        if (tap != null) tap.owner = null;
        hook(window, top);
    }

    /** Whether {@code from} reaches {@code target} through its callback fields (or its Proxy handler's). */
    private static boolean wraps(Object from, Object target, int depth) {
        if (from == target) return true;
        if (from == null || depth > 4) return false;
        Object holder = Proxy.isProxyClass(from.getClass()) ? Proxy.getInvocationHandler(from) : from;
        for (Class<?> c = holder.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            String name = c.getName();
            // The framework's classes don't wrap callbacks, and reading their fields is restricted.
            if (name.startsWith("android.") || name.startsWith("java.") || name.startsWith("javax.")
                    || name.startsWith("dalvik.") || name.startsWith("com.android.")) {
                break;
            }
            Field[] fields;
            try {
                // Throws if a field's type can't be resolved (an app class missing a dependency).
                fields = c.getDeclaredFields();
            } catch (Throwable t) {
                continue;
            }
            for (Field field : fields) {
                if (Modifier.isStatic(field.getModifiers())
                        || !Window.Callback.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object value = field.get(holder);
                    if (value != null && value != from && wraps(value, target, depth + 1)) return true;
                } catch (Throwable ignored) {
                    // Unreadable: can't be followed.
                }
            }
        }
        return false;
    }

    /** A plain wrapper: everything goes to {@code base}, touches are seen first. */
    private static final class CallbackTap extends Tap implements Window.Callback {
        CallbackTap(Window.Callback base, MascotSignals owner) {
            super(base, owner);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            see(event);
            return base.dispatchTouchEvent(event);
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent event) {
            return base.dispatchKeyEvent(event);
        }

        @Override
        public boolean dispatchKeyShortcutEvent(KeyEvent event) {
            return base.dispatchKeyShortcutEvent(event);
        }

        @Override
        public boolean dispatchTrackballEvent(MotionEvent event) {
            return base.dispatchTrackballEvent(event);
        }

        @Override
        public boolean dispatchGenericMotionEvent(MotionEvent event) {
            return base.dispatchGenericMotionEvent(event);
        }

        @Override
        public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) {
            return base.dispatchPopulateAccessibilityEvent(event);
        }

        @Override
        public View onCreatePanelView(int featureId) {
            return base.onCreatePanelView(featureId);
        }

        @Override
        public boolean onCreatePanelMenu(int featureId, Menu menu) {
            return base.onCreatePanelMenu(featureId, menu);
        }

        @Override
        public boolean onPreparePanel(int featureId, View view, Menu menu) {
            return base.onPreparePanel(featureId, view, menu);
        }

        @Override
        public boolean onMenuOpened(int featureId, Menu menu) {
            return base.onMenuOpened(featureId, menu);
        }

        @Override
        public boolean onMenuItemSelected(int featureId, MenuItem item) {
            return base.onMenuItemSelected(featureId, item);
        }

        @Override
        public void onWindowAttributesChanged(WindowManager.LayoutParams attrs) {
            base.onWindowAttributesChanged(attrs);
        }

        @Override
        public void onContentChanged() {
            base.onContentChanged();
        }

        @Override
        public void onWindowFocusChanged(boolean hasFocus) {
            base.onWindowFocusChanged(hasFocus);
        }

        @Override
        public void onAttachedToWindow() {
            base.onAttachedToWindow();
        }

        @Override
        public void onDetachedFromWindow() {
            base.onDetachedFromWindow();
        }

        @Override
        public void onPanelClosed(int featureId, Menu menu) {
            base.onPanelClosed(featureId, menu);
        }

        @Override
        public boolean onSearchRequested() {
            return base.onSearchRequested();
        }

        @Override
        public boolean onSearchRequested(SearchEvent searchEvent) {
            return base.onSearchRequested(searchEvent);
        }

        @Override
        public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) {
            return base.onWindowStartingActionMode(callback);
        }

        @Override
        public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) {
            return base.onWindowStartingActionMode(callback, type);
        }

        @Override
        public void onActionModeStarted(ActionMode mode) {
            base.onActionModeStarted(mode);
        }

        @Override
        public void onActionModeFinished(ActionMode mode) {
            base.onActionModeFinished(mode);
        }

        @Override
        public void onProvideKeyboardShortcuts(List<KeyboardShortcutGroup> data, Menu menu, int deviceId) {
            base.onProvideKeyboardShortcuts(data, menu, deviceId);
        }

        @Override
        public void onPointerCaptureChanged(boolean hasCapture) {
            base.onPointerCaptureChanged(hasCapture);
        }
    }

    /** A Proxy wrapper, used over another Proxy (see {@link #hook}). */
    private static final class ProxyTap extends Tap implements InvocationHandler {
        ProxyTap(Window.Callback base, MascotSignals owner) {
            super(base, owner);
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if (args != null && args.length == 1 && args[0] instanceof MotionEvent
                    && "dispatchTouchEvent".equals(method.getName())) {
                see((MotionEvent) args[0]);
            }
            try {
                return method.invoke(base, args);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        }
    }

    VelocityTracker velocity;
    boolean fingerDown;
    float downX, downY;
    /** The gesture is still a tap: one finger, hasn't moved past the slop. */
    private boolean tapCandidate;
    /** The last single tap, a double tap's first half. 0 when there's none. */
    private long lastTapUp;
    private float lastTapX, lastTapY;
    final RectF ignoreRect = new RectF();

    /** A touch on its way to Instagram. Never throws into the window. */
    private void observe(MotionEvent event) {
        if (signals.stopped) return;
        try {
            Listener l = signals.listener;
            if (l != null) l.onTouch(event);
        } catch (Throwable t) {
            signals.fail("Mascot touch listener failed", t);
        }
        // The listener may have stopped us (its menu closing the overlay, say).
        if (signals.stopped) return;
        try {
            track(event);
        } catch (Throwable t) {
            signals.fail("Mascot touch tracking failed", t);
        }
    }

    private void track(MotionEvent event) {
        int action = event.getActionMasked();
        if (velocity == null) velocity = VelocityTracker.obtain();
        if (action == MotionEvent.ACTION_DOWN) {
            velocity.clear();
            fingerDown = true;
            signals.decaying = false;
            signals.flingPending = 0f;
            downX = event.getX();
            downY = event.getY();
            tapCandidate = true;
            signals.pullCandidate = false;
            signals.startPull(downX, downY);
        }
        velocity.addMovement(event);
        switch (action) {
            case MotionEvent.ACTION_POINTER_DOWN:
                tapCandidate = false;
                signals.pullCandidate = false;
                lastTapUp = 0;
                break;
            case MotionEvent.ACTION_MOVE: {
                float dx = event.getX() - downX;
                float dy = event.getY() - downY;
                if (tapCandidate && dx * dx + dy * dy > signals.touchSlop * (float) signals.touchSlop) tapCandidate = false;
                // Moving up (the list scrolls) or sideways (paging) isn't a pull.
                if (signals.pullCandidate && (dy < -signals.touchSlop || (Math.abs(dx) > signals.touchSlop && Math.abs(dx) > Math.abs(dy)))) {
                    signals.pullCandidate = false;
                }
                break;
            }
            case MotionEvent.ACTION_UP:
                fingerDown = false;
                signals.release();
                tap(event);
                signals.endPull(event);
                break;
            case MotionEvent.ACTION_CANCEL:
                fingerDown = false;
                tapCandidate = false;
                signals.pullCandidate = false;
                lastTapUp = 0;
                break;
            default:
                break;
        }
    }

    /**
     * Double taps the way GestureDetector tells them: two taps (up before the long press
     * time, inside the touch slop), the second down within the double tap timeout of the
     * first up and the double tap slop of the first down. Taps on the mascot or the tab bar
     * don't count.
     */
    void tap(MotionEvent up) {
        if (!tapCandidate || up.getEventTime() - up.getDownTime() >= ViewConfiguration.getLongPressTimeout()) {
            lastTapUp = 0;
            return;
        }
        long gap = up.getDownTime() - lastTapUp;
        float dx = downX - lastTapX;
        float dy = downY - lastTapY;
        if (lastTapUp != 0 && gap >= 40 && gap <= ViewConfiguration.getDoubleTapTimeout()
                && dx * dx + dy * dy < signals.doubleTapSlop * (float) signals.doubleTapSlop) {
            // A third tap starts over.
            lastTapUp = 0;
            float x = up.getX();
            float y = up.getY();
            if (ignoreRect.contains(x, y) || (signals.tabBar.barShown && signals.tabBar.reportedBar.contains(x, y))) return;
            // Only a double tap that likes something: on a post's photo or video, or a reel.
            if (!likelyLike(x, y)) return;
            Listener l = signals.listener;
            if (l != null) l.onDoubleTap(x, y);
            return;
        }
        lastTapUp = up.getEventTime();
        lastTapX = downX;
        lastTapY = downY;
    }

    /**
     * Whether a double tap at (x, y) likes something: in Reels anywhere but a button or text,
     * on the feed (or a list of posts) only on the post's photo or video, told by its size
     * (nearly the window's width and at least {@link #MEDIA_MIN_DP} tall). One look down the
     * tree under the point, nothing allocated.
     */
    private boolean likelyLike(float x, float y) {
        View decor = signals.decorRef.get();
        if (decor == null) return false;
        boolean reels = signals.screen == Mascot.Screen.REELS;
        if (!reels && signals.screen != Mascot.Screen.FEED && !signals.postsScreen) return false;
        float w = decor.getWidth(), h = decor.getHeight();
        View hit = viewAt(decor, x, y);
        if (reels) {
            return hit == null || (!(hit instanceof TextView) && buttonOf(hit, w, signals.density) == null);
        }
        if (hit == null || hit instanceof TextView || isRecyclerView(hit)) return false;
        int hw = hit.getWidth(), hh = hit.getHeight();
        return hw >= w * MEDIA_MIN_WIDTH && hh >= MEDIA_MIN_DP * signals.density && hh <= h * 0.85f;
    }
}
