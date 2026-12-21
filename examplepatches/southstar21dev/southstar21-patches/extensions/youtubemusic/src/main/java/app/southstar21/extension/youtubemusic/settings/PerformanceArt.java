package app.southstar21.extension.youtubemusic.settings;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;

/** Performance's picture: a gauge, its needle swinging smoothly between low and high. */
final class PerformanceArt extends Art {
    private static final int GREEN = 0xFF30D158, YELLOW = 0xFFFFD60A, RED = 0xFFFF453A;
    private android.graphics.SweepGradient scale;
    private final android.graphics.Matrix turn = new android.graphics.Matrix();

    PerformanceArt(Activity activity) {
        super(activity, null, null);
    }

    @Override
    protected void update(Setting setting) {
    }

    @Override
    protected boolean moves() {
        return animating();
    }

    @Override
    protected void paintArt(Canvas c) {
        float cx = w / 2f, cy = 166f, r = 104f, t = time();
        glow(c, cx, 150f, 150f, GREEN, 0.8f);
        // The dial: an arc from lower left to lower right, green into yellow into red.
        if (scale == null) {
            // Back to green after the dial's end, so the round cap at its start stays green.
            scale = new android.graphics.SweepGradient(0f, 0f, new int[]{GREEN, GREEN, YELLOW, RED, RED, GREEN},
                    new float[]{0f, 0.15f, 0.42f, 0.62f, 0.8f, 0.95f});
        }
        turn.setRotate(150f);
        turn.postTranslate(cx, cy);
        scale.setLocalMatrix(turn);
        rect.set(cx - r, cy - r, cx + r, cy + r);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(14f);
        paint.setShader(null);
        paint.setColor(dark ? 0x1FFFFFFF : 0x14000000);
        c.drawArc(rect, 150f, 240f, false, paint);
        // How far the needle is: it eases up and back down, slowly, over and over.
        float f = 0.5f - 0.5f * (float) Math.cos(t * 2 * Math.PI / 4.2);
        float at = 0.12f + 0.62f * f;
        paint.setShader(scale);
        paint.setColor(0xFF000000);
        c.drawArc(rect, 150f, 240f * at, false, paint);
        paint.setShader(null);
        // Ticks.
        paint.setStrokeWidth(2f);
        paint.setColor(dark ? 0x40FFFFFF : 0x33000000);
        for (int i = 0; i <= 8; i++) {
            double a = Math.toRadians(150 + 30 * i);
            float x1 = cx + (float) Math.cos(a) * (r - 22f), y1 = cy + (float) Math.sin(a) * (r - 22f);
            float x2 = cx + (float) Math.cos(a) * (r - 30f), y2 = cy + (float) Math.sin(a) * (r - 30f);
            c.drawLine(x1, y1, x2, y2, paint);
        }
        // The needle and its hub.
        double a = Math.toRadians(150 + 240 * at);
        paint.setStrokeWidth(5f);
        paint.setColor(ink);
        paint.setShadowLayer(8f, 0f, 3f, 0x59000000);
        c.drawLine(cx, cy, cx + (float) Math.cos(a) * (r - 34f), cy + (float) Math.sin(a) * (r - 34f), paint);
        paint.clearShadowLayer();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(dark ? 0xFF2C2C2E : 0xFFFFFFFF);
        paint.setShadowLayer(10f, 0f, 3f, 0x59000000);
        c.drawCircle(cx, cy, 16f, paint);
        paint.clearShadowLayer();
        icon(c, "bolt", cx, cy, 18f, GREEN, 2.2f, 1f);
    }
}
