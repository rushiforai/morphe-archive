package dev.jason.gboardpatches.extension.settings;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.*;
import android.view.accessibility.*;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;

public final class GboardPatchesSliderRowView {
    public static final String VALUE_BADGE_TAG = "gboard-patches-slider-value-badge", RESET_CHIP_TAG = "gboard-patches-slider-reset-chip", SLIDER_CONTROL_TAG = "gboard-patches-slider-control";
    private static final float DISABLED_CONTENT_ALPHA = 0.38f;
    private static final Typeface MEDIUM_TYPEFACE = Typeface.create("sans-serif-medium", Typeface.NORMAL);

    public static final class Colors {
        public final int surface, textPrimary, textSecondary, textTertiary, accent, onAccent, accentContainer, onAccentContainer, pressedOverlay;
        public Colors(int surface, int textPrimary, int textSecondary, int textTertiary, int accent, int onAccent, int accentContainer, int onAccentContainer, int pressedOverlay) {
            this.surface = surface; this.textPrimary = textPrimary; this.textSecondary = textSecondary; this.textTertiary = textTertiary;
            this.accent = accent; this.onAccent = onAccent; this.accentContainer = accentContainer; this.onAccentContainer = onAccentContainer; this.pressedOverlay = pressedOverlay;
        }
    }

    public interface CommitDispatcher { void commit(int value); }
    private GboardPatchesSliderRowView() { }

    public static LinearLayout create(Context context, GboardPatchesSettingsContract.SliderRow rowModel, Colors colors, CommitDispatcher commitDispatcher) {
        boolean en = rowModel.isEnabled(); float d = context.getResources().getDisplayMetrics().density;
        LinearLayout row = ll(context, LinearLayout.VERTICAL); row.setGravity(Gravity.CENTER_VERTICAL); row.setMinimumHeight(dp(d, 72));
        row.setPadding(dp(d, 16), dp(d, 14), dp(d, 16), dp(d, 12)); row.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, 0));
        row.setEnabled(en); row.setClickable(false); row.setFocusable(false);
        int titleC = en ? colors.textPrimary : blendAlpha(colors.textPrimary, DISABLED_CONTENT_ALPHA);
        int sumBase = GboardPatchesSwitchDrawables.blend(colors.textSecondary, colors.textTertiary, 0.5f), sumC = en ? sumBase : blendAlpha(sumBase, DISABLED_CONTENT_ALPHA);
        LinearLayout header = ll(context, LinearLayout.HORIZONTAL); header.setGravity(Gravity.CENTER_VERTICAL);
        header.setLayoutParams(lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, 0));
        header.addView(newTv(context, rowModel.getTitle(), 16f, titleC, MEDIUM_TYPEFACE), lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, dp(d, 10)));
        Integer defVal = rowModel.getDefaultValue(); String resetLbl = rowModel.getResetLabel();
        TextView resetChip = (defVal == null || TextUtils.isEmpty(resetLbl)) ? null : buildPill(context, d, RESET_CHIP_TAG, resetLbl, 12f, colors.accent,
                new RippleDrawable(ColorStateList.valueOf(colors.pressedOverlay), pillBg(d, blendAlpha(colors.accent, 0.11f)), pillBg(d, Color.WHITE)));
        if (resetChip != null) { resetChip.setClickable(en); resetChip.setFocusable(en); header.addView(resetChip, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, dp(d, 6))); }
        TextView valueBadge = buildPill(context, d, VALUE_BADGE_TAG, rowModel.formatValue(rowModel.getValue()), 12.5f,
                en ? colors.onAccentContainer : blendAlpha(colors.textSecondary, DISABLED_CONTENT_ALPHA),
                pillBg(d, en ? colors.accentContainer : blendAlpha(colors.textSecondary, 0.10f)));
        header.addView(valueBadge, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, 0, 0)); row.addView(header);
        String summary = rowModel.getSummary();
        if (!TextUtils.isEmpty(summary)) {
            TextView sv = newTv(context, summary, 13.5f, sumC, null); sv.setLineSpacing(0f, 1.1f);
            row.addView(sv, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, dp(d, 4), 0));
        }
        ExpressiveSliderView slider = new ExpressiveSliderView(context, rowModel, colors);
        slider.setTag(SLIDER_CONTROL_TAG); slider.setEnabled(en); row.addView(slider, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(d, 44), 0f, dp(d, 6), 0));
        Runnable syncReset = () -> { if (resetChip != null && defaultValMissingCheck(defVal)) resetChip.setVisibility(en && slider.getValue() != defVal ? View.VISIBLE : View.GONE); };
        syncReset.run();
        slider.setListener(new ExpressiveSliderView.Listener() {
            @Override public void onValueChanged(int val, boolean fromUser) {
                valueBadge.setText(rowModel.formatValue(val)); syncReset.run();
                if (fromUser && rowModel.getPreviewAction() != null) try { rowModel.getPreviewAction().accept(val); } catch (Throwable ignored) {}
            }
            @Override public void onValueCommitted(int val) { valueBadge.setText(rowModel.formatValue(val)); syncReset.run(); dispatchCommit(commitDispatcher, rowModel, val); }
        });
        if (resetChip != null && defVal != null) resetChip.setOnClickListener(v -> {
            try {
                if (!en || slider.getValue() == defVal) return;
                performStepHaptic(v); slider.setValueAnimated(defVal);
                valueBadge.setText(rowModel.formatValue(defVal)); syncReset.run(); dispatchCommit(commitDispatcher, rowModel, defVal);
            } catch (Throwable ignored) {}
        });
        String minLbl = rowModel.getMinLabel(), maxLbl = rowModel.getMaxLabel();
        if (!TextUtils.isEmpty(minLbl) || !TextUtils.isEmpty(maxLbl)) {
            LinearLayout rr = ll(context, LinearLayout.HORIZONTAL); rr.setPadding(dp(d, 10), 0, dp(d, 10), 0);
            int lc = en ? colors.textTertiary : blendAlpha(colors.textTertiary, DISABLED_CONTENT_ALPHA);
            rr.addView(rangeText(context, minLbl, lc, Gravity.START), lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, 0));
            rr.addView(rangeText(context, maxLbl, lc, Gravity.END), lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, 0));
            row.addView(rr, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0f, dp(d, -2), 0));
        }
        return row;
    }

    private static boolean defaultValMissingCheck(Integer v) { return v != null; }
    private static LinearLayout ll(Context c, int orientation) { LinearLayout l = new LinearLayout(c); l.setOrientation(orientation); return l; }
    private static LinearLayout.LayoutParams lp(int w, int h, float wt, int top, int end) { var p = new LinearLayout.LayoutParams(w, h, wt); if (top != 0) p.topMargin = top; if (end != 0) p.setMarginEnd(end); return p; }
    private static TextView newTv(Context c, CharSequence t, float sp, int color, Typeface tf) { var tv = new TextView(c); tv.setText(t == null ? "" : t); tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp); tv.setTextColor(color); if (tf != null) tv.setTypeface(tf); return tv; }
    private static TextView buildPill(Context ctx, float d, String tag, String txt, float sp, int tc, Drawable bg) { var tv = newTv(ctx, txt, sp, tc, MEDIUM_TYPEFACE); tv.setTag(tag); tv.setSingleLine(true); tv.setGravity(Gravity.CENTER); tv.setMinHeight(dp(d, 28)); tv.setPadding(dp(d, 10), dp(d, 3), dp(d, 10), dp(d, 3)); tv.setBackground(bg); return tv; }
    private static GradientDrawable pillBg(float d, int color) { GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(d, 999)); return g; }
    private static TextView rangeText(Context ctx, String l, int c, int grav) { TextView tv = newTv(ctx, l, 11.5f, c, null); tv.setSingleLine(true); tv.setGravity(grav); return tv; }
    private static void dispatchCommit(CommitDispatcher d, GboardPatchesSettingsContract.SliderRow r, int v) { try { if (d != null) d.commit(v); else if (r.getChangeAction() != null) r.getChangeAction().accept(v); } catch (Throwable ignored) {} }
    private static void performStepHaptic(View v) { if (v != null) try { v.performHapticFeedback(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1 ? HapticFeedbackConstants.TEXT_HANDLE_MOVE : HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) {} }
    private static int dp(float d, float dp) { return Math.round(dp * d); }
    private static int blendAlpha(int c, float a) { return Color.argb(Math.round(Color.alpha(c) * a), Color.red(c), Color.green(c), Color.blue(c)); }

    public static final class ExpressiveSliderView extends View {
        private static final float TRACK_H = 10f, OUTER_R = 5f, INNER_R = 2f, THUMB_W_IDLE = 4f, THUMB_W_PRESSED = 2.5f;
        private static final float THUMB_H_IDLE = 30f, THUMB_H_PRESSED = 34f, GAP_IDLE = 5f, GAP_PRESSED = 6f, HALO_R = 19f, INSET = 10f, DOT_R = 1.75f;
        interface Listener { void onValueChanged(int newValue, boolean fromUser); void onValueCommitted(int committedValue); }
        private final GboardPatchesSettingsContract.SliderRow model; private final Colors colors; private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG); private final RectF rect = new RectF();
        private final Path trackPath = new Path(); private final float[] radii = new float[8];
        private int currentValue, dragStartValue; private float visualFraction, pressedProgress; private boolean dragging;
        private ValueAnimator pressAnimator, valueAnimator; private Listener listener;

        ExpressiveSliderView(Context context, GboardPatchesSettingsContract.SliderRow model, Colors colors) {
            super(context); this.model = model; this.colors = colors; this.density = context.getResources().getDisplayMetrics().density;
            this.currentValue = model.getValue(); this.dragStartValue = this.currentValue; this.visualFraction = fractionOf(this.currentValue);
            setFocusable(true); setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES); updateContentDescription();
        }
        void setListener(Listener l) { this.listener = l; }
        public int getValue() { return currentValue; }
        void setValueAnimated(int targetValue) {
            int snapped = model.snap(targetValue); currentValue = snapped; dragStartValue = snapped; updateContentDescription();
            float target = fractionOf(snapped); if (valueAnimator != null) valueAnimator.cancel();
            if (!isAttachedToWindow()) { visualFraction = target; invalidate(); return; }
            valueAnimator = startAnim(visualFraction, target, 180L, v -> visualFraction = v);
        }
        private ValueAnimator startAnim(float from, float to, long dur, java.util.function.Consumer<Float> setter) {
            ValueAnimator a = ValueAnimator.ofFloat(from, to); a.setDuration(dur); a.setInterpolator(new DecelerateInterpolator());
            a.addUpdateListener(anim -> { setter.accept((float) anim.getAnimatedValue()); invalidate(); }); a.start(); return a;
        }
        private float fractionOf(int v) { int span = model.getMax() - model.getMin(); return span <= 0 ? 0f : Math.max(0f, Math.min(1f, (float) (v - model.getMin()) / span)); }
        private boolean isRtl() { return getLayoutDirection() == LAYOUT_DIRECTION_RTL; }
        private float xForFraction(float f, float l, float r) { return l + (r - l) * (isRtl() ? 1f - f : f); }
        private int valueForX(float x) {
            float inset = INSET * density, usable = Math.max(1f, getWidth() - inset * 2f), f = Math.max(0f, Math.min(1f, (x - inset) / usable));
            if (isRtl()) f = 1f - f; return model.snap(model.getMin() + Math.round(f * (model.getMax() - model.getMin())));
        }
        @Override protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            if (pressAnimator != null) { pressAnimator.cancel(); pressAnimator = null; }
            if (valueAnimator != null) { valueAnimator.cancel(); valueAnimator = null; }
        }
        private void updateContentDescription() { CharSequence t = model.getTitle(); setContentDescription((t == null ? "" : t) + ", " + model.formatValue(currentValue)); }
        private void animatePressed(boolean pressed) {
            float target = pressed ? 1f : 0f; if (pressAnimator != null) pressAnimator.cancel();
            if (!isAttachedToWindow()) { pressedProgress = target; invalidate(); return; }
            pressAnimator = startAnim(pressedProgress, target, 130L, v -> pressedProgress = v);
        }
        @Override public boolean onTouchEvent(MotionEvent ev) {
            try {
                if (!isEnabled() || ev == null) return false;
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN -> { if (valueAnimator != null) valueAnimator.cancel(); dragging = true; dragStartValue = currentValue; requestParentDisallow(true); animatePressed(true); applyTouchX(ev.getX()); return true; }
                    case MotionEvent.ACTION_MOVE -> { if (!dragging) return false; applyTouchX(ev.getX()); return true; }
                    case MotionEvent.ACTION_UP -> {
                        if (!dragging) return false; dragging = false; requestParentDisallow(false); animatePressed(false); applyTouchX(ev.getX());
                        if (currentValue != dragStartValue && listener != null) { dragStartValue = currentValue; listener.onValueCommitted(currentValue); }
                        return true;
                    }
                    case MotionEvent.ACTION_CANCEL -> {
                        if (!dragging) return false; dragging = false; requestParentDisallow(false); animatePressed(false);
                        if (currentValue != dragStartValue) { currentValue = dragStartValue; visualFraction = fractionOf(dragStartValue); updateContentDescription(); if (listener != null) listener.onValueChanged(currentValue, false); invalidate(); }
                        return true;
                    }
                    default -> { return super.onTouchEvent(ev); }
                }
            } catch (Throwable ignored) { return false; }
        }
        private void applyTouchX(float touchX) {
            int next = valueForX(touchX); boolean changed = next != currentValue; currentValue = next; visualFraction = fractionOf(next);
            if (changed) { performStepHaptic(this); updateContentDescription(); sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SELECTED); if (listener != null) listener.onValueChanged(currentValue, true); }
            invalidate();
        }
        private void requestParentDisallow(boolean d) { ViewParent p = getParent(); if (p != null) p.requestDisallowInterceptTouchEvent(d); }
        @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info); info.setClassName(SeekBar.class.getName());
            info.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT, model.getMin(), model.getMax(), currentValue));
            if (isEnabled()) { if (currentValue < model.getMax()) info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD); if (currentValue > model.getMin()) info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD); }
        }
        @Override public boolean performAccessibilityAction(int action, Bundle args) {
            try {
                if (super.performAccessibilityAction(action, args)) return true;
                if (!isEnabled()) return false;
                int delta = action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD ? model.getStep() : (action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD ? -model.getStep() : 0);
                if (delta == 0) return false;
                int next = model.snap(currentValue + delta);
                if (next != currentValue) { currentValue = next; dragStartValue = next; visualFraction = fractionOf(next); updateContentDescription(); invalidate(); if (listener != null) { listener.onValueChanged(currentValue, true); listener.onValueCommitted(currentValue); } }
                return true;
            } catch (Throwable ignored) { return false; }
        }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas); int w = getWidth(), h = getHeight(); if (w <= 0 || h <= 0) return;
            boolean en = isEnabled(), rtl = isRtl();
            float inset = INSET * density, tLeft = inset, tRight = Math.max(tLeft + 1f, w - inset), cy = h * 0.5f, tH = TRACK_H * density;
            float tTop = cy - tH * 0.5f, tBot = cy + tH * 0.5f, oR = OUTER_R * density, iR = INNER_R * density;
            float tx = xForFraction(visualFraction, tLeft, tRight), tw = lerp(THUMB_W_IDLE, THUMB_W_PRESSED, pressedProgress) * density;
            float th = lerp(THUMB_H_IDLE, THUMB_H_PRESSED, pressedProgress) * density, gap = lerp(GAP_IDLE, GAP_PRESSED, pressedProgress) * density;
            int activeC = en ? colors.accent : blendAlpha(colors.textPrimary, DISABLED_CONTENT_ALPHA);
            int inactiveC = en ? GboardPatchesSwitchDrawables.blend(colors.surface, colors.textSecondary, 0.20f) : blendAlpha(colors.textPrimary, 0.12f);
            float lRight = tx - tw * 0.5f - gap, rLeft = tx + tw * 0.5f + gap;
            if (lRight > tLeft + 1f) { drawSeg(canvas, tLeft, tTop, lRight, tBot, oR, iR, rtl ? inactiveC : activeC); if (rtl) drawStopDot(canvas, tLeft + tH * 0.5f, lRight, true, cy, en, activeC); }
            if (tRight > rLeft + 1f) { drawSeg(canvas, rLeft, tTop, tRight, tBot, iR, oR, rtl ? activeC : inactiveC); if (!rtl) drawStopDot(canvas, tRight - tH * 0.5f, rLeft, false, cy, en, activeC); }
            Integer def = model.getDefaultValue();
            if (def != null && def > model.getMin() && def < model.getMax()) {
                float dx = xForFraction(fractionOf(def), tLeft, tRight);
                if (Math.abs(dx - tx) > tw * 0.5f + gap + DOT_R * density * 1.5f) {
                    boolean inAct = rtl ? (dx > tx) : (dx < tx);
                    paint.setColor(!en ? blendAlpha(colors.surface, 0.55f) : blendAlpha(inAct ? colors.onAccent : colors.accent, inAct ? 0.72f : 0.55f));
                    canvas.drawCircle(dx, cy, DOT_R * density, paint);
                }
            }
            if (en && pressedProgress > 0.01f) { paint.setColor(blendAlpha(colors.accent, 0.14f * pressedProgress)); canvas.drawCircle(tx, cy, HALO_R * density, paint); }
            rect.set(tx - tw * 0.5f, cy - th * 0.5f, tx + tw * 0.5f, cy + th * 0.5f);
            paint.setStyle(Paint.Style.FILL); paint.setColor(activeC); canvas.drawRoundRect(rect, tw * 0.5f, tw * 0.5f, paint);
        }
        private void drawSeg(Canvas c, float l, float t, float r, float b, float lr, float rr, int color) {
            rect.set(l, t, r, b); radii[0] = radii[1] = radii[6] = radii[7] = lr; radii[2] = radii[3] = radii[4] = radii[5] = rr;
            trackPath.reset(); trackPath.addRoundRect(rect, radii, Path.Direction.CW); paint.setStyle(Paint.Style.FILL); paint.setColor(color); c.drawPath(trackPath, paint);
        }
        private void drawStopDot(Canvas c, float dx, float bx, boolean left, float cy, boolean en, int act) {
            if (left ? dx < bx - DOT_R * density * 2f : dx > bx + DOT_R * density * 2f) { paint.setColor(en ? act : blendAlpha(colors.textPrimary, 0.24f)); c.drawCircle(dx, cy, DOT_R * density, paint); }
        }
        private static float lerp(float a, float b, float t) { return a + (b - a) * t; }
    }
}
