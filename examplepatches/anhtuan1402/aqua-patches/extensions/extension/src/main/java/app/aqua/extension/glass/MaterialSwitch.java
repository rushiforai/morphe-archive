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
 * Smooth ColorOS 17-styled pill switch (48x28dp borderless capsule track,
 * 22dp soft-shadowed circular white thumb, smooth slide animation).
 */
public final class MaterialSwitch extends CompoundButton {
    private static final float TRACK_W_DP = 48f;
    private static final float TRACK_H_DP = 28f;
    private static final float THUMB_DP = 22f;
    private static final float THUMB_INSET_DP = 3f;

    private final float density;
    private final boolean dark;
    private final int accentColor;
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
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
        thumbPaint.setColor(Color.WHITE);
        thumbPaint.setShadowLayer(4f * density, 0f, 1.5f * density, 0x2A000000);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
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
        animator.setDuration(190L);
        animator.setInterpolator(new DecelerateInterpolator(1.6f));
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

        int trackOff = dark ? 0x3DFFFFFF : 0x26000000;

        // Borderless pill track
        trackPaint.setColor(blend(trackOff, accentColor, progress));
        trackRect.set(left, top, left + trackW, top + trackH);
        canvas.drawRoundRect(trackRect, radius, radius, trackPaint);

        // Smooth circular white thumb
        float thumbD = THUMB_DP * density;
        float thumbR = thumbD * 0.5f;
        float inset = THUMB_INSET_DP * density;
        float startCx = left + inset + thumbR;
        float endCx = left + trackW - inset - thumbR;
        float cx = startCx + (endCx - startCx) * progress;
        float cy = top + trackH * 0.5f;

        thumbPaint.setColor(Color.WHITE);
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
