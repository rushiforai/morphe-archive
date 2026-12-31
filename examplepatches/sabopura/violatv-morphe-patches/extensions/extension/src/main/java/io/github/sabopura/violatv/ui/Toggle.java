package io.github.sabopura.violatv.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Switch;

/** The entire row owns the switch semantics. Only the thumb and track redraw during a change. */
final class Toggle extends View {
    private final Palette palette;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF track = new RectF();
    private float position;
    private ValueAnimator motion;

    Toggle(Context context, Palette palette) {
        super(context);
        this.palette = palette;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void set(boolean on, boolean enabled) {
        setAlpha(enabled ? 1f : 0.35f);
        if (motion != null) motion.cancel();
        float target = on ? 1f : 0f;
        if (isLaidOut()) performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);
        if (!isLaidOut() || !ValueAnimator.areAnimatorsEnabled()) {
            position = target;
            invalidate();
            return;
        }
        float from = position;
        motion = ValueAnimator.ofFloat(0f, 1f);
        motion.setDuration(150);
        motion.addUpdateListener(frame -> {
            position = from + (target - from) * frame.getAnimatedFraction();
            invalidate();
        });
        motion.start();
    }

    /** What the row tells TalkBack: a switch, and whether it is on. */
    static void describe(AccessibilityNodeInfo info, boolean on) {
        info.setClassName(Switch.class.getName());
        info.setCheckable(true);
        info.setChecked(on);
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        float dp = getResources().getDisplayMetrics().density;
        setMeasuredDimension(Math.round(42 * dp), Math.round(24 * dp));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float dp = getResources().getDisplayMetrics().density;
        track.set(2 * dp, 4 * dp, 40 * dp, 20 * dp);
        paint.setColor(palette.switchOff);
        canvas.drawRoundRect(track, 12 * dp, 12 * dp, paint);
        paint.setColor(palette.switchTrack);
        paint.setAlpha(Math.round(255 * position));
        canvas.drawRoundRect(track, 12 * dp, 12 * dp, paint);

        // Keep the outside edge within the track, stretching the thumb only in transit.
        float center = (11 + 20 * position) * dp;
        float radius = 11 * dp;
        float half = radius + 12 * position * (1 - position) * dp;
        track.set(center - half, 12 * dp - radius, center + half, 12 * dp + radius);
        paint.setColor(position < 0.5f ? palette.switchOffKnob : palette.switchOn);
        canvas.drawRoundRect(track, radius, radius, paint);
    }
}
