package app.mapsvoice.extension.livecard;

import android.annotation.SuppressLint;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;

/**
 * A small press animation for a Live card's previous / next button, which is just its icon (no shape or ripple
 * around it). Pressed, the icon shrinks a little (fast spring); let go, it springs back. Tapped, the icon nudges the
 * way it skips, left for previous, right for next, and springs back. Everything stays inside the button's own touch
 * area (the 28 dp icon has 18 dp around it), so nothing is cut off by the card's edge.
 */
public final class SkipMotion {
    /** How small a pressed icon gets. */
    private static final float PRESSED_SCALE = 0.85f;
    /** How far the icon nudges on a tap (less than the 18 dp around it), and how long it heads there. */
    private static final float NUDGE_DP = 6f;
    private static final long NUDGE_MS = 90;

    private final View view;
    private final float nudge;
    private final Spring scale, shift;
    private final Runnable back;
    private boolean pressed;

    private SkipMotion(View view, int direction, Spring.Update iconShift) {
        this.view = view;
        float dp = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1f, view.getResources().getDisplayMetrics());
        nudge = direction * NUDGE_DP * dp;
        scale = new Spring(Spring.SPATIAL_FAST, 0.002f, s -> {
            view.setScaleX(s);
            view.setScaleY(s);
        });
        scale.snapTo(1f);
        shift = new Spring(Spring.SPATIAL_FAST, 0.3f, iconShift);
        shift.snapTo(0f);
        back = () -> shift.animateTo(0f, Spring.SPATIAL_DEFAULT);
    }

    /**
     * Adds the motion to [view]: [direction] -1 for previous, 1 for next; [iconShift] moves its icon sideways
     * (in pixels) for the nudge. Its click listener is kept: call {@link #skipped} from it.
     */
    @SuppressLint("ClickableViewAccessibility")
    public static SkipMotion attach(View view, int direction, Spring.Update iconShift) {
        SkipMotion motion = new SkipMotion(view, direction, iconShift);
        view.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (v.isEnabled()) motion.press(true);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    motion.press(false);
                    break;
                default:
                    break;
            }
            return false;   // the button still handles the touch (click)
        });
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                motion.stop();
            }
        });
        return motion;
    }

    /** The button was tapped: the icon nudges the way it skips, then springs back. */
    public void skipped() {
        view.removeCallbacks(back);
        shift.animateTo(nudge, Spring.SPATIAL_FAST);
        view.postDelayed(back, NUDGE_MS);
    }

    private void press(boolean down) {
        if (pressed == down) return;
        pressed = down;
        scale.animateTo(down ? PRESSED_SCALE : 1f, down ? Spring.SPATIAL_FAST : Spring.SPATIAL_DEFAULT);
    }

    private void stop() {
        view.removeCallbacks(back);
        pressed = false;
        scale.snapTo(1f);
        shift.snapTo(0f);
    }
}
