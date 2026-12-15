package app.template.extension.zalo.update;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

import app.template.extension.zalo.ui.ZaloUi;

/**
 * Dims a {@link MockScreen} except a rounded hole around one of its parts, ringed with a pulsing accent
 * outline. Lies on top of the mock, same size; {@link #focus} moves the hole.
 */
final class Spotlight extends View {
    private static final long PULSE_MS = 1400;

    private final Paint dim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF hole = new RectF();
    private final int[] own = new int[2];
    private final int[] other = new int[2];
    private final float padding;
    private final float radius;
    private final float spread;
    private View target;
    private float pulse;
    private ValueAnimator animator;

    Spotlight(Context context, boolean dark) {
        super(context);
        dim.setColor(dark ? 0xB3000000 : 0x8C000000);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(ZaloUi.px(context, 2));
        ring.setColor(ZaloUi.accentColor(dark));
        padding = ZaloUi.px(context, 4);
        radius = ZaloUi.px(context, 10);
        spread = ZaloUi.px(context, 6);
    }

    /** Spotlights {@code view} (a descendant of the mock), or dims nothing when null. */
    void focus(View view) {
        target = view;
        invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        // "Remove animations" on: a still ring.
        if (android.os.Build.VERSION.SDK_INT >= 26 && !ValueAnimator.areAnimatorsEnabled()) return;
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(PULSE_MS);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.addUpdateListener(animation -> {
            pulse = (Float) animation.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        animator = null;
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        View view = target;
        if (view == null || view.getWidth() == 0) return;
        // Positions in window space, so the target may sit at any depth under the mock.
        getLocationInWindow(own);
        view.getLocationInWindow(other);
        float left = other[0] - own[0] - padding;
        float top = other[1] - own[1] - padding;
        hole.set(left, top, left + view.getWidth() + 2 * padding, top + view.getHeight() + 2 * padding);

        path.reset();
        path.setFillType(Path.FillType.EVEN_ODD);
        path.addRect(0, 0, getWidth(), getHeight(), Path.Direction.CW);
        path.addRoundRect(hole, radius, radius, Path.Direction.CW);
        canvas.drawPath(path, dim);

        ring.setAlpha(255);
        canvas.drawRoundRect(hole, radius, radius, ring);
        float grow = spread * pulse;
        ring.setAlpha((int) (200 * (1f - pulse)));
        canvas.drawRoundRect(hole.left - grow, hole.top - grow, hole.right + grow, hole.bottom + grow,
            radius + grow, radius + grow, ring);
    }
}
