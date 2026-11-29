package io.github.sabopura.violatv.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Switch;

/**
 * A switch drawn like Twitch's own, measured on Twitch 32.2.0's Preferences (on a phone, 2026-11-25): a
 * 34 x 14 dp track and a 20 dp knob that overhangs it, with a faint shadow, so rows match Twitch's
 * settings. It is not focusable itself: the whole row is the touch and TalkBack target, and the row
 * reports it as a switch with its state.
 */
final class Toggle extends View {
    private final Palette palette;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF track = new RectF();
    private boolean on;

    Toggle(Context context, Palette palette) {
        super(context);
        this.palette = palette;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void set(boolean on, boolean enabled) {
        this.on = on;
        setAlpha(enabled ? 1f : 0.35f);
        invalidate();
    }

    /** What the row tells TalkBack: a switch, and whether it is on. */
    static void describe(AccessibilityNodeInfo info, boolean on) {
        info.setClassName(Switch.class.getName());
        info.setCheckable(true);
        info.setChecked(on);
    }

    /** Room around the knob for its shadow. */
    private static final float MARGIN = 1.5f;

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        float dp = getResources().getDisplayMetrics().density;
        setMeasuredDimension(Math.round((34 + 2 * MARGIN) * dp), Math.round((20 + 2 * MARGIN) * dp));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float dp = getResources().getDisplayMetrics().density;
        float left = MARGIN * dp;
        float middle = (10 + MARGIN) * dp;
        track.set(left, middle - 7 * dp, left + 34 * dp, middle + 7 * dp);
        paint.clearShadowLayer();
        paint.setColor(on ? palette.switchTrack : palette.switchOff);
        canvas.drawRoundRect(track, 7 * dp, 7 * dp, paint);
        paint.setShadowLayer(1.2f * dp, 0, 0.4f * dp, 0x66000000);
        paint.setColor(on ? palette.switchOn : palette.switchOffKnob);
        canvas.drawCircle(on ? track.right - 10 * dp : track.left + 10 * dp, middle, 10 * dp, paint);
    }
}
