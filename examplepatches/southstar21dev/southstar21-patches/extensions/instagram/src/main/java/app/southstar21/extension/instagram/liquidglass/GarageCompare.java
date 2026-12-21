package app.southstar21.extension.instagram.liquidglass;

import static app.southstar21.extension.instagram.liquidglass.GlassGarage.HEADROOM_DP;
import static app.southstar21.extension.instagram.liquidglass.GlassGarage.COND;
import static app.southstar21.extension.instagram.liquidglass.GlassGarage.STAGE_TEXT;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import app.southstar21.extension.shared.settings.Motion;
import java.util.Map;

/** Your bar | New: the stage's split, the bar as it is left of a line the user drags and the new look right of it. */
final class GarageCompare {
    private final GlassGarage garage;

    GarageCompare(GlassGarage garage) {
        this.garage = garage;
    }

    /** The bar's height and the gap under it, in dp, for a set of values. */
    private static int barSpan(Map<String, Integer> values) {
        Integer h = values.get(NavbarStyle.HEIGHT.key), g = values.get(NavbarStyle.BOTTOM_GAP.key);
        return (h != null ? h : 64) + (g != null ? g : 8);
    }

    /** Just the bar and a little room above it, for whichever of the two bars is taller. */
    int stageHeight() {
        return dp(Math.max(barSpan(garage.saved), barSpan(garage.draft)) + HEADROOM_DP);
    }

    /**
     * Grows or shrinks the stage to fit the bars. Only once a setting is let go: resizing under a
     * finger would move the slider it's on.
     */
    void fitStage() {
        if (garage.stageHolder == null || garage.closing) return;
        ViewGroup.LayoutParams lp = garage.stageHolder.getLayoutParams();
        ViewGroup.LayoutParams slotLp = garage.stageSlot.getLayoutParams();
        int target = garage.dockHeight();
        if (lp == null || slotLp == null || (lp.height == target && garage.stageResize == null)) return;
        if (garage.stageResize != null) garage.stageResize.cancel();
        ValueAnimator a = ValueAnimator.ofInt(lp.height, target);
        a.setDuration(280);
        a.setInterpolator(Motion.EASE);
        // The stage and its place in the list grow together, so what's under it moves along.
        a.addUpdateListener(v -> {
            lp.height = (int) v.getAnimatedValue();
            slotLp.height = lp.height;
            garage.stageHolder.requestLayout();
            garage.stageSlot.requestLayout();
        });
        a.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (garage.stageResize != a) return;
                garage.stageResize = null;
                garage.stageView.post(GarageCompare.this::syncWipe);
            }
        });
        garage.stageResize = a;
        a.start();
    }

    /** Whether the stage should show the line: the draft differs from the bar and nothing else is playing. */
    private boolean wipeWanted() {
        return !garage.closing && !garage.driving && garage.stageView != null && garage.stageView.getWidth() > 0 && garage.changes() > 0;
    }

    final Runnable syncWipe = this::syncWipe;

    /** Shows the line while the draft differs from the bar, hides it otherwise. */
    void syncWipe() {
        garage.stir();
        if (garage.stageView == null || garage.comparing) return;
        if (!wipeWanted()) {
            endCompare();
            return;
        }
        if (!garage.compareOn) {
            garage.compareOn = true;
            garage.compare.reveal(180);
            garage.stir();
        }
        garage.compare.invalidate();
        garage.yourBarClip.invalidate();
    }

    /** Hides the line. */
    void endCompare() {
        endCompare(200);
    }

    void endCompare(long fadeMs) {
        if (!garage.compareOn) return;
        garage.compareOn = false;
        if (garage.compare != null) garage.compare.conceal(fadeMs);
    }

    /**
     * Over the stage: the picture of the bar as it is left of the line, the live stage right of
     * it, a handle on the line in the room above the bar, and a tag in each top corner. Dragging
     * anywhere but on the bar moves the line; the bar's tabs still take taps.
     */
    final class Compare extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Path chevron = new Path();
        private boolean shown, dragging;

        Compare() {
            super(garage.activity);
            label.setTypeface(COND);
            label.setTextAlign(Paint.Align.CENTER);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            stroke.setColor(0xFF111113);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        boolean showing() {
            return shown && !garage.comparing;
        }

        float lineX() {
            return getWidth() * garage.wipeAt;
        }

        void reveal(long fadeMs) {
            animate().cancel();
            garage.yourBarClip.animate().cancel();
            garage.yourBar.letGo();
            garage.yourBarClip.setVisibility(View.VISIBLE);
            shown = true;
            // While it shows, TalkBack can find it and move it (see performAccessibilityAction).
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
            if (fadeMs <= 0) {
                setAlpha(1f);
                garage.yourBarClip.setAlpha(1f);
            } else {
                setAlpha(0f);
                animate().alpha(1f).setDuration(fadeMs).setInterpolator(Motion.EASE).start();
                garage.yourBarClip.animate().alpha(1f).setDuration(fadeMs).setInterpolator(Motion.EASE).start();
            }
            invalidate();
        }

        /** Your bar's side goes: out of sight, it stops drawing. */
        private void hideYourBar(long fadeMs) {
            garage.yourBarClip.animate().cancel();
            if (fadeMs <= 0) {
                garage.yourBarClip.setVisibility(View.GONE);
                garage.yourBar.hold();
                return;
            }
            garage.yourBarClip.animate().alpha(0f).setDuration(fadeMs).setInterpolator(Motion.EASE)
                    .withEndAction(() -> {
                        if (shown) return;
                        garage.yourBarClip.setVisibility(View.GONE);
                        // Held while hidden; reveal lets it go again.
                        garage.yourBar.hold();
                    }).start();
        }

        void conceal(long fadeMs) {
            animate().cancel();
            dragging = false;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            if (shown) hideYourBar(fadeMs);
            if (shown && fadeMs <= 0) {
                setAlpha(0f);
                shown = false;
                if (!garage.compareOn && !garage.driving && garage.changes() == 0) garage.preview.feedSpeed(1f);
                invalidate();
                return;
            }
            if (!shown) {
                if (!garage.driving && garage.changes() == 0) garage.preview.feedSpeed(1f);
                return;
            }
            animate().alpha(0f).setDuration(fadeMs).setInterpolator(Motion.EASE).withEndAction(() -> {
                shown = false;
                // Still while there are changes, so the stage doesn't jump when the line comes back.
                if (!garage.compareOn && !garage.driving && garage.changes() == 0) garage.preview.feedSpeed(1f);
                invalidate();
            }).start();
        }

        /** The top of the taller of the two bars. */
        private float barsTop() {
            NavbarStyle now = garage.stageStyle(), was = garage.savedStyle();
            float tallest = Math.max(now.bottomGapDp + now.heightDp, was.bottomGapDp + was.heightDp);
            return getHeight() - tallest * garage.density;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (!showing()) return;
            float w = getWidth(), h = getHeight(), d = garage.density;
            float x = lineX();

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0x59000000);
            rect.set(x - 1.75f * d, 0, x + 1.75f * d, h);
            canvas.drawRect(rect, paint);
            paint.setColor(Color.WHITE);
            rect.set(x - d, 0, x + d, h);
            canvas.drawRect(rect, paint);

            // The handle and the tags make way for the rulers and labels of a touched setting.
            if (garage.focus != null) return;
            float cy = Math.max(15 * d, barsTop() / 2f);
            paint.setColor(0x47000000);
            canvas.drawCircle(x, cy + 1.5f * d, 15 * d, paint);
            paint.setColor(Color.WHITE);
            canvas.drawCircle(x, cy, 14 * d, paint);
            stroke.setStrokeWidth(2 * d);
            chevron.reset();
            chevron.moveTo(x - 2 * d, cy - 4.5f * d);
            chevron.lineTo(x - 6.5f * d, cy);
            chevron.lineTo(x - 2 * d, cy + 4.5f * d);
            chevron.moveTo(x + 2 * d, cy - 4.5f * d);
            chevron.lineTo(x + 6.5f * d, cy);
            chevron.lineTo(x + 2 * d, cy + 4.5f * d);
            canvas.drawPath(chevron, stroke);

            tag(canvas, true, cy, x, "Your bar", 0xE61C1C1E, STAGE_TEXT);
            tag(canvas, false, cy, x, "New", garage.accent, Color.WHITE);
        }

        /** A tag in a top corner, faded out while the handle passes over it. */
        private void tag(Canvas canvas, boolean left, float cy, float lineX, String text, int bg, int fg) {
            float d = garage.density;
            label.setTextSize(12 * d);
            String s = text;
            float tw = label.measureText(s) + 16 * d, th = 20 * d;
            float x0 = left ? 10 * d : getWidth() - 10 * d - tw;
            rect.set(x0, cy - th / 2, x0 + tw, cy + th / 2);
            float gap = left ? lineX - 16 * d - rect.right : rect.left - (lineX + 16 * d);
            float alpha = Math.max(0f, Math.min(1f, gap / (12 * d)));
            if (alpha <= 0f) return;
            paint.setColor(bg);
            paint.setAlpha(Math.round(Color.alpha(bg) * alpha));
            canvas.drawRoundRect(rect, th / 2, th / 2, paint);
            label.setColor(fg);
            label.setAlpha(Math.round(255 * alpha));
            Paint.FontMetrics fm = label.getFontMetrics();
            canvas.drawText(s, rect.centerX(), cy - (fm.ascent + fm.descent) / 2, label);
            paint.setAlpha(255);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (!showing() && !dragging) return false;
            float x = e.getX(), y = e.getY(), d = garage.density;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: {
                    // On the bar, away from the line, the touch is the bar's: a tap on a tab.
                    boolean nearLine = Math.abs(x - lineX()) < 24 * d;
                    if (!nearLine && y >= barsTop() - 4 * d) return false;
                    dragging = true;
                    getParent().requestDisallowInterceptTouchEvent(true);
                    moveTo(x);
                    return true;
                }
                case MotionEvent.ACTION_MOVE:
                    if (dragging) moveTo(x);
                    return dragging;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    dragging = false;
                    return true;
                default:
                    return dragging;
            }
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            if (!showing()) return;
            info.setContentDescription("Compare line, " + Math.round(garage.wipeAt * 100) + "% across: your bar on the "
                    + "left, the new look on the right. Swipe up or down to move it.");
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
        }

        @Override
        public boolean performAccessibilityAction(int action, Bundle arguments) {
            if (showing() && (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
                    || action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)) {
                float step = getWidth() * 0.1f;
                moveTo(lineX() + (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD ? step : -step));
                return true;
            }
            return super.performAccessibilityAction(action, arguments);
        }

        private void moveTo(float x) {
            float at = Math.max(0.03f, Math.min(0.97f, x / Math.max(1, getWidth())));
            if (at == garage.wipeAt) return;
            garage.wipeAt = at;
            invalidate();
            garage.yourBarClip.invalidate();
            garage.annotations.invalidate();
        }
    }

    private int dp(float value) {
        return garage.dp(value);
    }
}
