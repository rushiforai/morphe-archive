package app.southstar21.extension.youtubemusic.settings;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.PathInterpolator;
import android.widget.Switch;

/**
 * The menu's switch, drawn by hand: a white knob on a pill that fades from
 * grey to the accent. The knob widens a little inside the track while it's held and glides across
 * when it's let go, easing into place without going past it. Ticks when the user flips it.
 */
public final class SpringSwitch extends View {
    public interface Listener {
        void onChanged(boolean checked);
    }

    private static final PathInterpolator GLIDE = new PathInterpolator(0.25f, 1f, 0.35f, 1f);
    private static final PathInterpolator EASE = new PathInterpolator(0.2f, 0.9f, 0.3f, 1f);

    private final float density;
    private final int onColor, offColor;
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private boolean checked;
    /** 0 off, 1 on. */
    private float position;
    /** 0 resting, 1 held. */
    private float stretch;
    private ValueAnimator positionAnimator, stretchAnimator;
    private Listener listener;

    public SpringSwitch(Context context, boolean dark, int onColor) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        this.onColor = onColor;
        this.offColor = dark ? 0xFF3A3A42 : 0xFFCFCFD6;
        thumbPaint.setColor(Color.WHITE);
        thumbPaint.setShadowLayer(2 * density, 0, 0.5f * density, 0x2E000000);
        // The thumb's shadow needs a software layer only before Android 9; after, it's drawn on the GPU
        // and the switch isn't redrawn on the CPU and uploaded again every frame it moves.
        if (android.os.Build.VERSION.SDK_INT < 28) setLayerType(LAYER_TYPE_SOFTWARE, null);
        setClickable(true);
        setFocusable(true);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public boolean isChecked() {
        return checked;
    }

    public void setChecked(boolean checked, boolean animate) {
        if (positionAnimator != null) positionAnimator.cancel();
        this.checked = checked;
        float target = checked ? 1f : 0f;
        if (!animate || !isAttachedToWindow()) {
            position = target;
            invalidate();
            return;
        }
        positionAnimator = ValueAnimator.ofFloat(position, target);
        positionAnimator.setDuration(300);
        positionAnimator.setInterpolator(GLIDE);
        positionAnimator.addUpdateListener(a -> {
            position = (float) a.getAnimatedValue();
            invalidate();
        });
        positionAnimator.start();
    }

    /** Flips it as if tapped: animates, ticks and tells the listener. */
    public void toggle() {
        setChecked(!checked, true);
        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_VIEW_CLICKED);
        if (listener != null) listener.onChanged(checked);
    }

    @Override
    public boolean performClick() {
        super.performClick();
        toggle();
        return true;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) return false;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                animateStretch(1f);
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                animateStretch(0f);
                break;
            default:
                break;
        }
        return super.onTouchEvent(event);
    }

    /** Stretches the thumb as if this switch were held, e.g. while its row is pressed. */
    public void hold(boolean held) {
        animateStretch(held ? 1f : 0f);
    }

    private void animateStretch(float target) {
        if (stretchAnimator != null) stretchAnimator.cancel();
        stretchAnimator = ValueAnimator.ofFloat(stretch, target);
        stretchAnimator.setDuration(160);
        stretchAnimator.setInterpolator(EASE);
        stretchAnimator.addUpdateListener(a -> {
            stretch = (float) a.getAnimatedValue();
            invalidate();
        });
        stretchAnimator.start();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(Math.round(48 * density), Math.round(28 * density));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        float colorPos = Math.max(0f, Math.min(1f, position));
        trackPaint.setColor(blend(offColor, onColor, colorPos));
        rect.set(0, 0, w, h);
        canvas.drawRoundRect(rect, h / 2, h / 2, trackPaint);

        float inset = 3 * density;
        float thumbH = h - 2 * inset;
        float thumbW = thumbH + 4 * density * stretch;
        float travel = w - 2 * inset - thumbW;
        float left = inset + travel * Math.max(0f, Math.min(1f, position));
        rect.set(left, inset, left + thumbW, inset + thumbH);
        canvas.drawRoundRect(rect, thumbH / 2, thumbH / 2, thumbPaint);
    }

    private static int blend(int a, int b, float t) {
        int ar = Color.red(a), ag = Color.green(a), ab = Color.blue(a);
        int br = Color.red(b), bg = Color.green(b), bb = Color.blue(b);
        return Color.rgb(Math.round(ar + (br - ar) * t), Math.round(ag + (bg - ag) * t),
                Math.round(ab + (bb - ab) * t));
    }

    @Override
    public CharSequence getAccessibilityClassName() {
        return Switch.class.getName();
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setCheckable(true);
        info.setChecked(checked);
    }
}
