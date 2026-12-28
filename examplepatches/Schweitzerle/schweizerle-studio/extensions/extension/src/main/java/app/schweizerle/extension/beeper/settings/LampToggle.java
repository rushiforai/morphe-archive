package app.schweizerle.extension.beeper.settings;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/**
 * A switch whose knob is the lamp of the mark: it slides right and lights up green when on.
 */
final class LampToggle extends View {

    private static final float TRACK_WIDTH_DP = 46f;
    private static final float TRACK_HEIGHT_DP = 28f;
    private static final float KNOB_INSET_DP = 4f;
    private static final float GLOW_DP = 9f;
    private static final long SLIDE_MS = 200L;

    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint knob = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final float density;
    private boolean on;
    private float progress;
    private ValueAnimator slide;

    LampToggle(Context context) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
    }

    void setOn(boolean on) {
        setOn(on, false);
    }

    void setOn(boolean on, boolean animate) {
        this.on = on;
        if (slide != null) {
            slide.cancel();
        }
        float target = on ? 1f : 0f;
        if (!animate) {
            progress = target;
            invalidate();
            return;
        }
        slide = ValueAnimator.ofFloat(progress, target);
        slide.setDuration(SLIDE_MS);
        slide.setInterpolator(new DecelerateInterpolator(1.6f));
        slide.addUpdateListener(animation -> {
            progress = (float) animation.getAnimatedValue();
            invalidate();
        });
        slide.start();
    }

    boolean isOn() {
        return on;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float width = TRACK_WIDTH_DP * density;
        float height = TRACK_HEIGHT_DP * density;
        float left = (getWidth() - width) / 2f;
        float top = (getHeight() - height) / 2f;
        rect.set(left, top, left + width, top + height);
        track.setColor(blend(Palette.FIELD, Palette.TRACK_ON, progress));
        canvas.drawRoundRect(rect, height / 2f, height / 2f, track);

        float inset = KNOB_INSET_DP * density;
        float radius = height / 2f - inset;
        float startX = left + inset + radius;
        float endX = left + width - inset - radius;
        float x = startX + (endX - startX) * progress;
        int color = blend(Palette.LAMP_OFF, Palette.LIVE, progress);
        knob.setColor(color);
        if (progress > 0f) {
            knob.setShadowLayer(GLOW_DP * density * progress, 0f, 0f, color);
        } else {
            knob.clearShadowLayer();
        }
        canvas.drawCircle(x, top + height / 2f, radius, knob);
    }

    private static int blend(int from, int to, float amount) {
        int r = Math.round(((from >> 16) & 0xFF) + ((((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * amount));
        int g = Math.round(((from >> 8) & 0xFF) + ((((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * amount));
        int b = Math.round((from & 0xFF) + (((to & 0xFF) - (from & 0xFF)) * amount));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
}
