package dev.mozkey.bridge;

import android.content.Context;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import java.util.ArrayDeque;

/**
 * Down-swipe on Gboard's Enter / action key (Settings.ENTER_SWIPE): commits an open sentence
 * and sends Enter / editor action, cancelling Gboard's own key press so normal taps only commit.
 */
final class EnterSwipe {
    static final float SWIPE_DP = 16f;
    static final float DOWN_RATIO = 1.4f;

    /**
     * Pure gesture recognizer for the downward swipe on the Enter key, unit-testable without Views.
     */
    static final class Tracker {
        private boolean armed;
        private boolean swallowing;
        private int pointerId = -1;
        private float downX, downY;
        private float thresholdPx;
        private float maxSidePx;
        private long downTime;

        boolean armed() {
            return armed;
        }

        boolean swallowing() {
            return swallowing;
        }

        int pointerId() {
            return pointerId;
        }

        long downTime() {
            return downTime;
        }

        void reset() {
            armed = false;
            swallowing = false;
            pointerId = -1;
        }

        /** Starts tracking from an ACTION_DOWN on the Enter key. */
        void down(int pointerId, float x, float y, float thresholdPx, float keyWidthPx, long downTime) {
            this.armed = true;
            this.swallowing = false;
            this.pointerId = pointerId;
            this.downX = x;
            this.downY = y;
            this.thresholdPx = Math.max(1f, thresholdPx);
            this.maxSidePx = Math.max(this.thresholdPx * 1.5f, keyWidthPx * 0.6f);
            this.downTime = downTime;
        }

        /**
         * Processes an ACTION_MOVE point. Returns true once on the first move that completes
         * a downward swipe (and transitions to swallowing the rest of the gesture).
         */
        boolean move(float x, float y) {
            if (!armed) return false;
            float dx = x - downX;
            float dy = y - downY;
            float adx = Math.abs(dx);
            if (dy < -thresholdPx || adx > maxSidePx) {
                armed = false;
                return false;
            }
            if (dy >= thresholdPx && dy > adx * DOWN_RATIO) {
                armed = false;
                swallowing = true;
                return true;
            }
            return false;
        }

        /** Multi-touch cancels arming (unless already swallowing the triggered swipe). */
        void pointerDown() {
            armed = false;
        }

        /** Ends the gesture on ACTION_UP or ACTION_CANCEL. Returns true if it was swallowed. */
        boolean end() {
            armed = false;
            pointerId = -1;
            if (!swallowing) return false;
            swallowing = false;
            return true;
        }
    }

    private static final Tracker tracker = new Tracker();
    private static Glide.Frame frame;
    private static View gboard;

    private EnterSwipe() {}

    static void attach(Glide.Frame f, View gboardView) {
        tracker.reset();
        frame = f;
        gboard = gboardView;
    }

    /** Before LongPress, Glide and Gboard see [ev]: true when this swipe owns it. Main thread. */
    static boolean onTouch(MotionEvent ev) {
        if (frame == null) return false;
        int a = ev.getActionMasked();
        if (tracker.swallowing()) {
            if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                tracker.end();
                return true;
            }
            if (a != MotionEvent.ACTION_DOWN) return true;
            tracker.reset();
        }
        if (LongPress.holding()) {
            if (tracker.armed()) tracker.reset();
            return false;
        }
        switch (a) {
            case MotionEvent.ACTION_DOWN:
                tracker.reset();
                arm(ev);
                return false;
            case MotionEvent.ACTION_POINTER_DOWN:
                tracker.pointerDown();
                return false;
            case MotionEvent.ACTION_MOVE: {
                if (!tracker.armed()) return false;
                int idx = ev.findPointerIndex(tracker.pointerId());
                if (idx < 0) {
                    tracker.reset();
                    return false;
                }
                float x = ev.getX(idx), y = ev.getY(idx);
                if (tracker.move(x, y)) {
                    fire(x, y);
                    return true;
                }
                return false;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                return tracker.end();
            default:
                return false;
        }
    }

    private static boolean enabled(Context ctx) {
        return !InputMode.simple()
            && Settings.ENTER_SWIPE.equals(Settings.string(ctx, Settings.ENTER, Settings.ENTER_NEWLINE));
    }

    private static void arm(MotionEvent ev) {
        Context ctx = frame.getContext();
        if (!enabled(ctx) || !SoftCommit.canEnterSwipe()) return;
        float x = ev.getX(0), y = ev.getY(0);
        RectF key = actionKeyAt(x, y);
        if (key == null) return;
        float threshold = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, SWIPE_DP, ctx.getResources().getDisplayMetrics());
        tracker.down(ev.getPointerId(0), x, y, threshold, key.width(), ev.getDownTime());
    }

    private static void fire(float x, float y) {
        MozkeyBridge.trace("enter swipe down");
        MotionEvent cancel = MotionEvent.obtain(
            tracker.downTime(), SystemClock.uptimeMillis(), MotionEvent.ACTION_CANCEL, x, y, 0);
        frame.toGboard(cancel);
        cancel.recycle();
        LongPress.cancel();
        Glide.dropTouch();
        SegmentStrip.keyHaptic(frame);
        SoftCommit.enterDownSwipe();
    }

    /** Bounds of Gboard's Enter / action SoftKeyView containing (x, y) in frame coords, or null. */
    private static RectF actionKeyAt(float x, float y) {
        if (frame == null || gboard == null || !gboard.isAttachedToWindow()) return null;
        int[] f = new int[2], p = new int[2];
        frame.getLocationInWindow(f);
        ArrayDeque<View> todo = new ArrayDeque<>();
        todo.add(gboard);
        while (!todo.isEmpty()) {
            View v = todo.poll();
            if (v.getVisibility() != View.VISIBLE || v.getWidth() <= 0 || v.getHeight() <= 0) continue;
            if (v.getClass().getSimpleName().equals("SoftKeyView")) {
                v.getLocationInWindow(p);
                float l = p[0] - f[0], t = p[1] - f[1];
                if (x >= l && x < l + v.getWidth() && y >= t && y < t + v.getHeight() && isActionKey(v)) {
                    return new RectF(l, t, l + v.getWidth(), t + v.getHeight());
                }
                continue;
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++) todo.add(g.getChildAt(i));
            }
        }
        return null;
    }

    /** True when [v] or a visible descendant carries Gboard's action-key tag (GlassLayer). */
    private static boolean isActionKey(View v) {
        if (v.getVisibility() != View.VISIBLE || v.getWidth() <= 0 || v.getHeight() <= 0) return false;
        if (GlassLayer.tagged(v, "for-action-key")) return true;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                if (isActionKey(g.getChildAt(i))) return true;
            }
        }
        return false;
    }
}
