package app.southstar21.extension.instagram.liquidglass;

import android.annotation.SuppressLint;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;

import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Your bar next to the new look: a line across the stage, the bar as it is left of it and the
 * draft right of it. Dragging above the bar moves the line; the bar's tabs still take taps.
 */
@SuppressLint("ViewConstructor")
final class GarageCompare extends View {
    private final Garage garage;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path arrows = new Path();
    private boolean on, dragging;
    /** Where the line is, as a fraction of the stage's width. */
    private float at = 0.5f;

    GarageCompare(Garage garage) {
        super(garage.activity);
        this.garage = garage;
        label.setTypeface(Fluid.BOLD);
        label.setTextAlign(Paint.Align.CENTER);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        stroke.setColor(0xFF111113);
        setAlpha(0f);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    boolean on() {
        return on;
    }

    float lineX() {
        return getWidth() * at;
    }

    void set(boolean now) {
        if (now == on) return;
        on = now;
        dragging = false;
        setImportantForAccessibility(now ? IMPORTANT_FOR_ACCESSIBILITY_YES : IMPORTANT_FOR_ACCESSIBILITY_NO);
        animate().cancel();
        garage.yourBarClip.animate().cancel();
        if (now) {
            // The middle tab, so the line splits the selection.
            garage.preview.selectTab(garage.preview.demoTab(2));
            garage.yourBarClip.setAlpha(0f);
            garage.yourBarClip.setVisibility(VISIBLE);
            garage.yourBar.studioChanged();
        }
        animate().alpha(now ? 1f : 0f).setDuration(200).setInterpolator(Motion.EASE).start();
        garage.yourBarClip.animate().alpha(now ? 1f : 0f).setDuration(200).setInterpolator(Motion.EASE).withEndAction(() -> {
            // Out of sight, it stops drawing.
            if (!on) garage.yourBarClip.setVisibility(GONE);
        }).start();
        invalidate();
    }

    /** The top of the taller of the two bars. */
    private float barsTop() {
        NavbarStyle now = garage.draftStyle(), was = garage.savedStyle();
        return getHeight() - Math.max(now.bottomGapDp + now.heightDp, was.bottomGapDp + was.heightDp) * garage.density;
    }

    /** Where the handle and the names are: a little above the bars. */
    private float handleY() {
        return Math.max(16 * garage.density, barsTop() - 24 * garage.density);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float h = getHeight(), d = garage.density, x = lineX(), cy = handleY();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x40000000);
        canvas.drawRect(x - 1.75f * d, 0, x + 1.75f * d, h, paint);
        paint.setColor(Color.WHITE);
        canvas.drawRect(x - d, 0, x + d, h, paint);
        paint.setColor(0x33000000);
        canvas.drawCircle(x, cy + 1.5f * d, 15 * d, paint);
        paint.setColor(Color.WHITE);
        canvas.drawCircle(x, cy, 14 * d, paint);
        stroke.setStrokeWidth(2 * d);
        arrows.rewind();
        for (int side = -1; side <= 1; side += 2) {
            arrows.moveTo(x + side * 2.5f * d, cy - 4.5f * d);
            arrows.lineTo(x + side * 7 * d, cy);
            arrows.lineTo(x + side * 2.5f * d, cy + 4.5f * d);
        }
        canvas.drawPath(arrows, stroke);
        name(canvas, true, cy, x, Tr.t("Your bar"), 0xB3000000, Color.WHITE);
        name(canvas, false, cy, x, Tr.t("New"), garage.accent,
                garage.pal.onAccent());
    }

    /** One side's name, gone while the handle passes over it. */
    private void name(Canvas canvas, boolean left, float cy, float lineX, String text, int bg, int fg) {
        float d = garage.density;
        label.setTextSize(12 * d);
        float tw = label.measureText(text) + 20 * d, th = 24 * d;
        float x0 = left ? 12 * d : getWidth() - 12 * d - tw;
        rect.set(x0, cy - th / 2, x0 + tw, cy + th / 2);
        float gap = left ? lineX - 16 * d - rect.right : rect.left - (lineX + 16 * d);
        float alpha = Math.max(0f, Math.min(1f, gap / (12 * d)));
        if (alpha <= 0f) return;
        paint.setColor(bg);
        paint.setAlpha(Math.round(Color.alpha(bg) * alpha));
        canvas.drawRoundRect(rect, th / 2, th / 2, paint);
        label.setColor(fg);
        label.setAlpha(Math.round(255 * alpha));
        canvas.drawText(text, rect.centerX(), cy - (label.ascent() + label.descent()) / 2, label);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (!on) return false;
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                // On the bar, away from the line, the touch is the bar's: a tap on a tab.
                if (Math.abs(e.getX() - lineX()) > 24 * garage.density && e.getY() >= barsTop() - 4 * garage.density) return false;
                dragging = true;
                moveTo(e.getX());
                return true;
            case MotionEvent.ACTION_MOVE:
                if (dragging) moveTo(e.getX());
                return dragging;
            default:
                dragging = false;
                return true;
        }
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        if (!on) return;
        info.setContentDescription(Tr.f("Compare line, %s%% across: your bar on the left, the new look on the right. "
                + "Swipe up or down to move it.", Math.round(at * 100)));
        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
        info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
    }

    @Override
    public boolean performAccessibilityAction(int action, Bundle arguments) {
        boolean forward = action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD;
        if (on && (forward || action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)) {
            moveTo(lineX() + getWidth() * (forward ? 0.1f : -0.1f));
            return true;
        }
        return super.performAccessibilityAction(action, arguments);
    }

    private void moveTo(float x) {
        at = Math.max(0.03f, Math.min(0.97f, x / Math.max(1, getWidth())));
        invalidate();
        garage.yourBarClip.invalidate();
    }
}
