package dev.syrup.tekelsilen.extension;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;
import android.view.animation.LinearInterpolator;

/**
 * A usage bar drawn like the bars of the "Kalan Kullanımlarım" page: a rounded track, a fill that fades from a
 * darker shade into its color, and a faint glow around the fill. An unlimited bar is full, with a light
 * that sweeps across it.
 */
final class UsageBar extends View {
    /** The track and fill are 6dp tall; the glow reaches 1dp around the fill. */
    private static final float BAR_DP = 6;
    private static final float GLOW_DP = 1;
    private static final int GLOW_ALPHA = 26;
    /** The app's red fill starts at #970000 and ends at #E60000: about two thirds as bright. */
    private static final float DARKER = 0.34f;
    private static final long SWEEP_MILLIS = 2000;
    private static final ArgbEvaluator BLEND = new ArgbEvaluator();

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final float density;
    private final int color;
    private final int track;
    private final float share;
    private final boolean unlimited;
    private ValueAnimator sweep;
    private float sweepAt;

    UsageBar(Context context, int color, int track, double share, boolean unlimited) {
        super(context);
        this.density = context.getResources().getDisplayMetrics().density;
        this.color = color;
        this.track = track;
        this.share = unlimited ? 1 : (float) Math.max(0, Math.min(1, share));
        this.unlimited = unlimited;
    }

    /** The height the bar needs, with its glow. */
    static int height(Context context) {
        return Math.round((BAR_DP + 2 * GLOW_DP) * context.getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!unlimited) return;
        sweep = ValueAnimator.ofFloat(0, 1);
        sweep.setDuration(SWEEP_MILLIS);
        sweep.setRepeatCount(ValueAnimator.INFINITE);
        sweep.setInterpolator(new LinearInterpolator());
        sweep.addUpdateListener(animation -> {
            sweepAt = (float) animation.getAnimatedValue();
            invalidate();
        });
        sweep.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (sweep != null) sweep.cancel();
        sweep = null;
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float glow = GLOW_DP * density;
        float bar = BAR_DP * density;
        float top = (getHeight() - bar) / 2;
        float left = glow;
        float right = getWidth() - glow;
        float radius = bar / 2;
        paint.setShader(null);

        paint.setColor(track);
        rect.set(left, top, right, top + bar);
        canvas.drawRoundRect(rect, radius, radius, paint);
        if (share <= 0) return;

        // A sliver is still drawn as a full rounded end, as the app does.
        float end = Math.max(left + bar, left + (right - left) * share);
        paint.setColor(Color.argb(GLOW_ALPHA, Color.red(color), Color.green(color), Color.blue(color)));
        rect.set(left - glow, top - glow, end + glow, top + bar + glow);
        canvas.drawRoundRect(rect, radius + glow, radius + glow, paint);

        // The shader takes the paint's transparency, so the fill resets the glow's.
        rect.set(left, top, end, top + bar);
        paint.setColor(Color.BLACK);
        paint.setShader(unlimited ? sweepShader(left, right) : fillShader(left, end));
        canvas.drawRoundRect(rect, radius, radius, paint);
    }

    /** Where a fill of this color starts. */
    static int darker(int color) {
        return (int) BLEND.evaluate(DARKER, color, Color.BLACK);
    }

    private Shader fillShader(float left, float end) {
        return new LinearGradient(left, 0, end, 0, darker(color), color, Shader.TileMode.CLAMP);
    }

    /** The solid color with a light band, a third of the bar wide, that moves from left to right. */
    private Shader sweepShader(float left, float right) {
        float width = (right - left) / 3;
        float start = left - width + (right - left + width) * sweepAt;
        int light = (int) BLEND.evaluate(0.6f, color, Color.WHITE);
        return new LinearGradient(start, 0, start + width, 0, new int[] {color, light, color}, null,
                Shader.TileMode.CLAMP);
    }
}
