package app.template.extension.zalo.ui;

import android.graphics.Rect;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.SeekBar;

/**
 * Shared gesture recognition thresholds, velocity tracking, swipe-block hit testing,
 * and subtle threshold haptics across Zen surfaces.
 */
// [Antigravity 2026-12-07] Unified gesture engine
public final class ZenGesture {
    public static final float AXIS_LOCK_RATIO = 1.35f;
    public static final float COMMIT_WIDTH_FRACTION = 0.18f;
    public static final float FLING_MIN_WIDTH_FRACTION = 0.07f;

    private ZenGesture() {}

    /** Locks horizontal dragging only when X motion clearly exceeds touch slop and Y motion. */
    public static boolean locksHorizontal(float absDx, float absDy, int touchSlop) {
        return absDx > touchSlop && absDx > AXIS_LOCK_RATIO * absDy;
    }

    /** Evaluates swipe completion consistently across distance and fling thresholds. */
    public static boolean isCommit(float distancePx, float towardTargetSpeedPxPerSec,
            int containerWidthPx, int touchSlop, float minFlingPxPerSec) {
        int safeWidth = Math.max(0, containerWidthPx);
        boolean passedDistance = distancePx >= Math.max(4f * touchSlop, safeWidth * COMMIT_WIDTH_FRACTION);
        boolean fling = towardTargetSpeedPxPerSec >= minFlingPxPerSec
            && distancePx >= Math.max(2f * touchSlop, safeWidth * FLING_MIN_WIDTH_FRACTION);
        return fling || (passedDistance && towardTargetSpeedPxPerSec > -minFlingPxPerSec);
    }

    public static float clampDragOffset(float deltaPx, int containerWidthPx) {
        return Math.min(Math.max(0, containerWidthPx), Math.max(0f, deltaPx));
    }

    /** Prevents horizontal back/close swipes from stealing touches on sliders, inputs, or horizontal scrollers. */
    public static boolean blocksHorizontalSwipe(View view, int rawX, int rawY) {
        if (view == null || !view.isShown()) return false;
        if (view instanceof SeekBar || view instanceof EditText || view instanceof HorizontalScrollView) {
            Rect bounds = new Rect();
            int[] position = new int[2];
            if (!view.getLocalVisibleRect(bounds)) return false;
            view.getLocationOnScreen(position);
            bounds.offset(position[0], position[1]);
            return bounds.contains(rawX, rawY);
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                if (blocksHorizontalSwipe(group.getChildAt(i), rawX, rawY)) return true;
            }
        }
        return false;
    }

    public static void hapticTick(View view) {
        if (view != null) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        }
    }

    /** Lifecycle-safe wrapper around {@link VelocityTracker}. */
    public static final class Tracker {
        private final int maxFlingVelocity;
        private VelocityTracker velocity;

        public Tracker(int maxFlingVelocity) {
            this.maxFlingVelocity = maxFlingVelocity;
        }

        public void resetAndTrack(MotionEvent downEvent) {
            recycle();
            velocity = VelocityTracker.obtain();
            if (downEvent != null) velocity.addMovement(downEvent);
        }

        public void addMovement(MotionEvent event) {
            if (velocity != null && event != null) velocity.addMovement(event);
        }

        public float xVelocity() {
            if (velocity == null) return 0f;
            velocity.computeCurrentVelocity(1000, maxFlingVelocity);
            return velocity.getXVelocity();
        }

        public void recycle() {
            if (velocity != null) {
                velocity.recycle();
                velocity = null;
            }
        }
    }
}
