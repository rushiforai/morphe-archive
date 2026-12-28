package app.schweizerle.extension.beeper.settings;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** The SchweizerleLab mark: one line, drawn once, then the lamp at its end goes on. */
final class MarkView extends View {

    private static final float VIEWBOX = 120f;
    private static final float STROKE = 18f;
    private static final float LAMP_X = 24f;
    private static final float LAMP_Y = 98f;
    private static final float LAMP_RADIUS = 15f;
    private static final float LAMP_ON_AT = 0.85f;
    private static final long DRAW_DURATION_MS = 1100L;

    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lamp = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path full = new Path();
    private final Path drawn = new Path();
    private final PathMeasure measure;
    private float progress;

    MarkView(Context context) {
        super(context);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setStrokeJoin(Paint.Join.ROUND);
        line.setColor(Palette.INK);
        lamp.setColor(Palette.LIVE);

        // M92 18 H52 A20 20 0 0 0 52 58 H68 A20 20 0 0 1 68 98 H40
        full.moveTo(92f, 18f);
        full.lineTo(52f, 18f);
        full.arcTo(new RectF(32f, 18f, 72f, 58f), 270f, -180f);
        full.lineTo(68f, 58f);
        full.arcTo(new RectF(48f, 58f, 88f, 98f), 270f, 180f);
        full.lineTo(40f, 98f);
        measure = new PathMeasure(full, false);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(DRAW_DURATION_MS);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            progress = (float) animation.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float scale = Math.min(getWidth(), getHeight()) / VIEWBOX;
        canvas.save();
        canvas.scale(scale, scale);
        drawn.rewind();
        measure.getSegment(0f, measure.getLength() * progress, drawn, true);
        canvas.drawPath(drawn, line);
        if (progress >= LAMP_ON_AT) {
            float on = (progress - LAMP_ON_AT) / (1f - LAMP_ON_AT);
            lamp.setAlpha(Math.round(255 * on));
            lamp.setShadowLayer(12f * on, 0f, 0f, Palette.LIVE);
            canvas.drawCircle(LAMP_X, LAMP_Y, LAMP_RADIUS, lamp);
        }
        canvas.restore();
    }
}
