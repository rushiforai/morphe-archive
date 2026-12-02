package app.glassworks.extension.tidal.pill;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.animation.PathInterpolator;

import androidx.compose.runtime.MutableFloatState;
import androidx.compose.runtime.PrimitiveSnapshotStateKt;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import app.glassworks.extension.tidal.settings.GlassworksSettings;

/**
 * Collapses the two pills into one row while the content is scrolled down, like the tab bar in
 * Apple's iOS 26 apps: the tab bar shrinks to a circle around the selected tab, the mini player
 * moves down between that circle and the separate tab, and scrolling up expands them again.
 * <p>
 * TIDAL's pages are fragments (Views, some hosting Compose) in a container below the AppScaffold
 * ComposeView, so there is no single scroll state to observe. Instead the activity's window
 * callback is wrapped to watch vertical drags over the content. The scrolling view under the
 * finger (a list, or a ComposeView, which answers for its scrolling content) is found, and as in
 * Apple Music the bar collapses once that content scrolls down from the top, and only expands again
 * when it is back at the top, including when a fling carries it there. Horizontal drags
 * (carousels), content that cannot scroll, and touches on the bar itself are ignored.
 * <p>
 * The collapse progress (0 expanded, 1 collapsed) is a Compose snapshot state. Hooks that read it
 * during composition or drawing are updated by Compose on every animation frame.
 * <p>
 * Pill positions are recorded by {@link FrostedPillNode} while expanded, so the collapsed layout
 * can be computed from where the pills really are.
 */
public final class CollapseController {

    private static final String TAG = "Glassworks";

    /** How far a drag must move in one direction before the bar changes state, in dp. */
    private static final float DRAG_THRESHOLD_DP = 20f;
    /** Movement before a drag counts as vertical or horizontal, in dp. */
    private static final float SLOP_DP = 8f;
    private static final long DURATION_MS = 380L;
    /** How long to watch for a fling reaching the top after the finger lifts. */
    private static final long TOP_WATCH_MS = 2500L;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static MutableFloatState progressState;
    /** Mirror of the progress for reads that must not subscribe to the state. */
    private static volatile float progressValue;
    private static ValueAnimator animator;
    private static boolean collapsed;

    // Pill geometry in px, relative to the AppScaffold ComposeView. Recorded while expanded.
    private static volatile float density = 0f;
    private static volatile float tabLeft;
    private static volatile float tabTop;
    private static volatile float tabWidth;
    private static volatile float tabHeight;
    private static volatile float miniLeft;
    private static volatile float miniTop;
    private static volatile float miniWidth;
    private static volatile float miniHeight;
    private static volatile boolean hasTab;
    private static volatile boolean hasMini;
    /** Top of the bar in screen coordinates, for ignoring touches that start on it. */
    private static volatile float barTopOnScreen = Float.MAX_VALUE;

    private CollapseController() {
    }

    // region Progress

    private static synchronized MutableFloatState state() {
        if (progressState == null) {
            progressState = PrimitiveSnapshotStateKt.mutableFloatStateOf(0f);
        }
        return progressState;
    }

    /**
     * The collapse progress, from 0 (expanded) to 1 (collapsed). Reading it in a composable or in
     * drawing makes Compose update that code as it animates. Always 0 when collapsing is off.
     */
    static float progress() {
        if (!GlassworksSettings.isCollapseOnScroll()) {
            return 0f;
        }
        float value = state().getFloatValue();
        return Math.max(0f, Math.min(1f, value));
    }

    /** The progress without subscribing to changes. */
    static float currentProgress() {
        return progressValue;
    }

    /** Whether the bar is collapsed or collapsing. */
    static boolean isCollapsed() {
        return collapsed;
    }

    /** Collapses the bar, if collapsing is on and it is not collapsed already. */
    static void collapse() {
        if (GlassworksSettings.isCollapseOnScroll()) {
            animateTo(true);
        }
    }

    /** Expands the bar, if it is collapsed. */
    static void expand() {
        animateTo(false);
    }

    /** Expands the bar from any thread, such as from composition, where state must not be written. */
    static void expandLater() {
        MAIN.post(CollapseController::expand);
    }

    private static void animateTo(boolean collapse) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(() -> animateTo(collapse));
            return;
        }
        if (collapsed == collapse) {
            return;
        }
        collapsed = collapse;
        if (animator != null) {
            animator.cancel();
        }
        float from = progressValue;
        float to = collapse ? 1f : 0f;
        ValueAnimator next = ValueAnimator.ofFloat(from, to);
        next.setDuration(Math.max(120L, (long) (DURATION_MS * Math.abs(to - from))));
        // A soft ease out, close to the spring of Apple's tab bar.
        next.setInterpolator(new PathInterpolator(0.25f, 1f, 0.35f, 1f));
        next.addUpdateListener(animation -> setProgress((Float) animation.getAnimatedValue()));
        animator = next;
        next.start();
    }

    private static void setProgress(float value) {
        progressValue = value;
        try {
            state().setFloatValue(value);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to update the collapse progress", t);
        }
        FrostedPillNode.redrawAllNow();
    }

    // endregion

    // region Geometry

    /**
     * Called by the pills when they are drawn, with their bounds relative to the ComposeView.
     * Positions are only kept while the bar is fully expanded, so they are the resting positions.
     */
    static void recordPill(int kind, View host, float left, float top, float width, float height) {
        if (host != null) {
            density = host.getResources().getDisplayMetrics().density;
        }
        if (progressValue != 0f) {
            return;
        }
        if (kind == FrostedPillElement.KIND_TAB_BAR) {
            tabLeft = left;
            tabTop = top;
            tabWidth = width;
            tabHeight = height;
            hasTab = true;
        } else if (kind == FrostedPillElement.KIND_MINI_PLAYER) {
            miniLeft = left;
            miniTop = top;
            miniWidth = width;
            miniHeight = height;
            hasMini = true;
        }
        if (host != null) {
            int[] location = new int[2];
            host.getLocationOnScreen(location);
            float top0 = hasMini ? Math.min(miniTop, tabTop) : tabTop;
            barTopOnScreen = location[1] + top0;
        }
    }

    /** Whether the tab bar has been drawn, so the collapsed layout can be computed. */
    static boolean hasTabGeometry() {
        return hasTab && density > 0f && tabWidth > 0f && tabHeight > 0f;
    }

    static boolean hasMiniGeometry() {
        return hasTabGeometry() && hasMini && miniWidth > 0f && miniHeight > 0f;
    }

    static float tabWidthDp() {
        return tabWidth / density;
    }

    static float tabHeightDp() {
        return tabHeight / density;
    }

    /**
     * How far the mini player moves down when collapsed, in dp: from its resting center to the
     * center of the tab bar.
     */
    static float miniShiftDownDp() {
        return ((tabTop + tabHeight / 2f) - (miniTop + miniHeight / 2f)) / density;
    }

    /** Extra start padding of the collapsed mini player, in dp, so it starts after the tab circle. */
    static float miniExtraStartDp(float gapDp) {
        float collapsedLeft = tabLeft + tabHeight + gapDp * density;
        return Math.max(0f, (collapsedLeft - miniLeft) / density);
    }

    /** Extra end padding of the collapsed mini player, in dp, so it ends before the separate tab. */
    static float miniExtraEndDp(float gapDp, boolean separateTab) {
        float tabRight = tabLeft + tabWidth;
        float collapsedRight = separateTab ? tabRight - tabHeight - gapDp * density : tabRight;
        return Math.max(0f, ((miniLeft + miniWidth) - collapsedRight) / density);
    }

    // endregion

    // region Touch tracking

    /** Wraps the window callback of the activity hosting {@code view}, once per window. */
    static void install(View view) {
        try {
            Activity activity = findActivity(view.getContext());
            if (activity == null) {
                return;
            }
            Window window = activity.getWindow();
            Window.Callback original = window.getCallback();
            if (original == null || (Proxy.isProxyClass(original.getClass())
                    && Proxy.getInvocationHandler(original) instanceof TouchWatcher)) {
                return;
            }
            float px = view.getResources().getDisplayMetrics().density;
            Window.Callback wrapped = (Window.Callback) Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(),
                    new Class<?>[]{Window.Callback.class},
                    new TouchWatcher(original, window, DRAG_THRESHOLD_DP * px, SLOP_DP * px));
            window.setCallback(wrapped);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to watch scrolling for the collapsing bar", t);
        }
    }

    private static Activity findActivity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) {
                return (Activity) context;
            }
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    /** Forwards every window callback, watching touch events on the way. */
    private static final class TouchWatcher implements InvocationHandler {

        private final Window.Callback original;
        private final Window window;
        private final float threshold;
        private final float slop;
        private final int[] location = new int[2];

        private boolean tracking;
        private boolean vertical;
        private float downX;
        private float downY;
        private float anchorY;
        /** The scrolling view (a list, or a ComposeView with a scrolling list) the drag moves. */
        private View target;
        private long topWatchEnd;
        private final Runnable topWatch = this::checkTopAfterFling;

        TouchWatcher(Window.Callback original, Window window, float threshold, float slop) {
            this.original = original;
            this.window = window;
            this.threshold = threshold;
            this.slop = slop;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "equals":
                        return proxy == args[0];
                    case "hashCode":
                        return System.identityHashCode(proxy);
                    case "toString":
                        return "Glassworks(" + original + ")";
                    default:
                        break;
                }
            }
            boolean touch = "dispatchTouchEvent".equals(method.getName()) && args != null && args.length == 1
                    && args[0] instanceof MotionEvent;
            Object result;
            try {
                result = method.invoke(original, args);
            } catch (InvocationTargetException e) {
                throw e.getCause() != null ? e.getCause() : e;
            }
            // After dispatch, so the views (including ComposeViews, which answer scroll questions
            // for the last touch-down point) have seen the event.
            if (touch) {
                try {
                    onTouch((MotionEvent) args[0]);
                } catch (Throwable t) {
                    Log.e(TAG, "Collapsing bar touch tracking failed", t);
                }
            }
            return result;
        }

        private void onTouch(MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    stopTopWatch();
                    tracking = GlassworksSettings.isCollapseOnScroll() && event.getRawY() < barTopOnScreen;
                    vertical = false;
                    target = null;
                    downX = event.getRawX();
                    downY = event.getRawY();
                    anchorY = downY;
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (!tracking) {
                        return;
                    }
                    float x = event.getRawX();
                    float y = event.getRawY();
                    if (!vertical) {
                        float dx = Math.abs(x - downX);
                        float dy = Math.abs(y - downY);
                        if (dx < slop && dy < slop) {
                            return;
                        }
                        if (dx > dy) {
                            // A horizontal drag, such as a carousel: leave the bar as it is.
                            tracking = false;
                            return;
                        }
                        vertical = true;
                        target = findScrollTarget(window.getDecorView(), (int) downX, (int) downY);
                        if (target == null) {
                            // Nothing here scrolls, so the bar stays as it is.
                            tracking = false;
                            return;
                        }
                    }
                    float moved = anchorY - y;
                    if (collapsed && isAtTop()) {
                        // Back at the top, as in Apple Music: the full bar returns.
                        expand();
                        anchorY = y;
                    } else if (moved > threshold) {
                        // Finger moving up: the content scrolls down, once it has left the top.
                        if (!isAtTop()) {
                            collapse();
                        }
                        anchorY = y;
                    } else if (moved < 0f) {
                        // Finger moving down: the bar stays collapsed until the top is reached.
                        anchorY = y;
                    }
                    break;
                case MotionEvent.ACTION_UP:
                    if (tracking && vertical && collapsed && target != null) {
                        // A fling may still carry the content to the top.
                        topWatchEnd = android.os.SystemClock.uptimeMillis() + TOP_WATCH_MS;
                        target.postOnAnimation(topWatch);
                    }
                    tracking = false;
                    break;
                case MotionEvent.ACTION_POINTER_DOWN:
                case MotionEvent.ACTION_CANCEL:
                    tracking = false;
                    break;
                default:
                    break;
            }
        }

        private boolean isAtTop() {
            return target != null && target.isAttachedToWindow() && !target.canScrollVertically(-1);
        }

        private void checkTopAfterFling() {
            if (target == null || !collapsed) {
                return;
            }
            if (isAtTop()) {
                expand();
                return;
            }
            if (android.os.SystemClock.uptimeMillis() < topWatchEnd) {
                target.postOnAnimation(topWatch);
            }
        }

        private void stopTopWatch() {
            if (target != null) {
                target.removeCallbacks(topWatch);
            }
            topWatchEnd = 0L;
        }

        /**
         * The innermost view at the given screen point that can scroll vertically, or null. Children
         * are checked from the top-most down, so overlays that do not scroll there (such as the
         * bar's own ComposeView) are passed over, and horizontal carousels inside a list are skipped.
         */
        private View findScrollTarget(View view, int x, int y) {
            if (view == null || view.getVisibility() != View.VISIBLE) {
                return null;
            }
            view.getLocationOnScreen(location);
            if (x < location[0] || y < location[1]
                    || x >= location[0] + view.getWidth() || y >= location[1] + view.getHeight()) {
                return null;
            }
            if (view instanceof android.view.ViewGroup) {
                android.view.ViewGroup group = (android.view.ViewGroup) view;
                for (int i = group.getChildCount() - 1; i >= 0; i--) {
                    View found = findScrollTarget(group.getChildAt(i), x, y);
                    if (found != null) {
                        return found;
                    }
                }
            }
            if (view.canScrollVertically(1) || view.canScrollVertically(-1)) {
                return view;
            }
            return null;
        }
    }

    // endregion
}
