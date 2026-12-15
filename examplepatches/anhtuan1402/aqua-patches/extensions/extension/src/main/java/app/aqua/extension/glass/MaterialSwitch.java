package app.aqua.extension.glass;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.animation.DecelerateInterpolator;
import android.widget.CompoundButton;

/**
 * Pure Android-View Material 3 Switch (52x32dp capsule track, 2dp outline when off,
 * smooth 16dp -> 24dp expanding thumb when on, zero external Material library dependencies).
 */
public final class MaterialSwitch extends CompoundButton {
    private static final float TRACK_W_DP = 52f;
    private static final float TRACK_H_DP = 32f;
    private static final float THUMB_OFF_DP = 16f;
    private static final float THUMB_ON_DP = 24f;
    private static final float STROKE_DP = 2f;

    private final float density;
    private final boolean dark;
    private final int accentColor;
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF trackRect = new RectF();

    private float progress;
    private ValueAnimator animator;

    public MaterialSwitch(Context context, boolean dark, int accentColor) {
        super(context);
        this.density = context.getResources().getDisplayMetrics().density;
        this.dark = dark;
        this.accentColor = accentColor;
        setButtonDrawable(null);
        setBackground(null);
        setClickable(true);
        setFocusable(true);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(STROKE_DP * density);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = Math.round(TRACK_W_DP * density);
        int h = Math.round(TRACK_H_DP * density);
        setMeasuredDimension(resolveSize(w, widthMeasureSpec), resolveSize(h, heightMeasureSpec));
    }

    @Override
    public void setChecked(boolean checked) {
        boolean changed = isChecked() != checked;
        super.setChecked(checked);
        float target = checked ? 1f : 0f;
        if (!isAttachedToWindow() || !changed) {
            if (animator != null) animator.cancel();
            progress = target;
            invalidate();
            return;
        }
        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(progress, target);
        animator.setDuration(160L);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> {
            progress = (Float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        float trackW = Math.min(w, TRACK_W_DP * density);
        float trackH = Math.min(h, TRACK_H_DP * density);
        float left = (w - trackW) * 0.5f;
        float top = (h - trackH) * 0.5f;
        float radius = trackH * 0.5f;

        int trackOff = dark ? 0xFF36343B : 0xFFE6E0E9;
        int outlineOff = dark ? 0xFF938F99 : 0xFF79747E;
        int thumbOff = dark ? 0xFF938F99 : 0xFF79747E;
        int thumbOn = Color.WHITE;

        // Track fill
        trackPaint.setColor(blend(trackOff, accentColor, progress));
        trackRect.set(left, top, left + trackW, top + trackH);
        canvas.drawRoundRect(trackRect, radius, radius, trackPaint);

        // Unchecked 2dp outline fades out as switch turns on
        if (progress < 0.99f) {
            int strokeAlpha = Math.round(Color.alpha(outlineOff) * (1f - progress));
            strokePaint.setColor((outlineOff & 0x00FFFFFF) | (strokeAlpha << 24));
            float halfStroke = (STROKE_DP * density) * 0.5f;
            trackRect.inset(halfStroke, halfStroke);
            canvas.drawRoundRect(trackRect, radius - halfStroke, radius - halfStroke, strokePaint);
        }

        // Thumb expands smoothly from 16dp (off) to 24dp (on)
        float thumbD = (THUMB_OFF_DP + (THUMB_ON_DP - THUMB_OFF_DP) * progress) * density;
        float thumbR = thumbD * 0.5f;
        float startCx = left + radius;
        float endCx = left + trackW - radius;
        float cx = startCx + (endCx - startCx) * progress;
        float cy = top + radius;

        thumbPaint.setColor(blend(thumbOff, thumbOn, progress));
        canvas.drawCircle(cx, cy, thumbR, thumbPaint);
    }

    private static int blend(int from, int to, float t) {
        float u = 1f - t;
        int a = Math.round(Color.alpha(from) * u + Color.alpha(to) * t);
        int r = Math.round(Color.red(from) * u + Color.red(to) * t);
        int g = Math.round(Color.green(from) * u + Color.green(to) * t);
        int b = Math.round(Color.blue(from) * u + Color.blue(to) * t);
        return Color.argb(a, r, g, b);
    }
}
