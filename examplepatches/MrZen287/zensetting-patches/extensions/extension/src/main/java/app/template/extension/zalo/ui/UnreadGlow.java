package app.template.extension.zalo.ui;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;

/** Pulsing halo shared by Zen badges and dock icons. */
public final class UnreadGlow {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int color;

    public UnreadGlow() {
        this(0xFF404F);
    }

    public UnreadGlow(int color) {
        this.color = color & 0xFFFFFF;
    }

    private float x;
    private float y;
    private float radius;

    public boolean setBounds(float x, float y, float radius) {
        if (x == this.x && y == this.y && radius == this.radius) return false;
        this.x = x;
        this.y = y;
        this.radius = radius;
        paint.setShader(radius > 0f ? new RadialGradient(x, y, radius,
            new int[] {0x80000000 | color, 0x36000000 | color, color}, new float[] {0f, .48f, 1f},
            Shader.TileMode.CLAMP) : null);
        return true;
    }

    public boolean isVisible() {
        return radius > 0f;
    }

    public static float pulse() {
        if (!ValueAnimator.areAnimatorsEnabled()) return .55f;
        float phase = (SystemClock.uptimeMillis() % 2250L) / 2250f;
        return .5f - .5f * (float) Math.cos(phase * Math.PI * 2);
    }

    public void draw(Canvas canvas) {
        if (!isVisible()) return;
        float pulse = pulse();
        paint.setAlpha(Math.round(34f + 221f * pulse));
        float scale = .90f + .30f * pulse;
        int state = canvas.save();
        canvas.scale(scale, scale, x, y);
        canvas.drawCircle(x, y, radius, paint);
        canvas.restoreToCount(state);
    }
}
