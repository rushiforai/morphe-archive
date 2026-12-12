package app.mapsvoice.extension.livecard;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;

/**
 * The bar beside an open Live card, on its inside edge (the side facing the map): a slim pill, like a drag handle.
 * Pull it toward the screen's edge to close the card to its bar there. Its touch area is much wider and taller than
 * the pill, so it is easy to catch while driving.
 */
public final class PullBar extends View {
    /** The pill: {@link #PILL_W} x {@link #PILL_H} dp, in a touch area of {@link #TOUCH_W} x {@link #TOUCH_H} dp. */
    public static final int PILL_W = 6, PILL_H = 64, TOUCH_W = 36, TOUCH_H = 112;

    /** What the card does with a pull. */
    public interface Listener {
        /** The finger moved [dx] px sideways since it went down (toward the screen's edge is positive). */
        void onPull(float dx);

        /** The finger lifted after pulling [dx] px, at [velocity] px/s (toward the edge is positive). */
        void onRelease(float dx, float velocity);
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF pill = new RectF();
    private final float density;
    private final int slop;
    private Listener listener;
    /** The pill is at the right of the touch area (the card is to its left). */
    private boolean outerRight;
    /** +1 when the screen's edge (where a pull closes the card) is to the right, else -1. */
    private int edge = 1;
    private float downX, downY;
    private boolean pulling;
    private VelocityTracker velocity;

    public PullBar(Context context) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        slop = ViewConfiguration.get(context).getScaledTouchSlop();
        paint.setColor(0xFF1F1F1F);
        setContentDescription("Pull to close the card");
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setColor(int color) {
        paint.setColor(color);
        invalidate();
    }

    /** [edgeRight]: the screen edge the card closes to is on the right. The pill sits next to the card. */
    public void setSide(boolean edgeRight) {
        edge = edgeRight ? 1 : -1;
        boolean right = !edgeRight;   // the card is on the right of the bar: the pill hugs the card
        if (right != outerRight) {
            outerRight = right;
            invalidate();
        }
    }

    /** The space between the pill and the card. */
    public int pillGap() {
        return dp(3);
    }

    private int dp(float v) {
        return Math.round(v * density);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = dp(PILL_W), h = dp(PILL_H);
        float left = outerRight ? getWidth() - pillGap() - w : pillGap();
        float top = (getHeight() - h) / 2f;
        pill.set(left, top, left + w, top + h);
        canvas.drawRoundRect(pill, w / 2f, w / 2f, paint);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = e.getRawX();
                downY = e.getRawY();
                pulling = false;
                if (velocity != null) velocity.recycle();
                velocity = VelocityTracker.obtain();
                velocity.addMovement(e);
                getParent().requestDisallowInterceptTouchEvent(true);
                return true;
            case MotionEvent.ACTION_MOVE: {
                if (velocity != null) velocity.addMovement(e);
                float dx = (e.getRawX() - downX) * edge;
                if (!pulling && Math.abs(e.getRawX() - downX) > slop) pulling = true;
                if (pulling && listener != null) listener.onPull(dx);
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL: {
                float dx = (e.getRawX() - downX) * edge;
                float v = 0;
                if (velocity != null) {
                    velocity.addMovement(e);
                    velocity.computeCurrentVelocity(1000);
                    v = velocity.getXVelocity() * edge;
                    velocity.recycle();
                    velocity = null;
                }
                boolean cancel = e.getActionMasked() == MotionEvent.ACTION_CANCEL;
                if (listener != null && (pulling || !cancel)) listener.onRelease(cancel ? 0 : dx, cancel ? 0 : v);
                pulling = false;
                return true;
            }
            default:
                return true;
        }
    }
}
