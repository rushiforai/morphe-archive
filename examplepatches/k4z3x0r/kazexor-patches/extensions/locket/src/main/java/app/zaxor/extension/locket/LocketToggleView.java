/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketToggleView.java
// Java / Android API 26+ / Aurora X0R spring-animated luminous pill toggle

package app.zaxor.extension.locket;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.View;

import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

/**
 * Luminous Aurora X0R spring-animated pill toggle for Locket X0R Settings.
 */
final class LocketToggleView extends View {

    interface OnToggleListener {
        void onToggled(boolean checked);
    }

    private final int widthPx;
    private final int heightPx;
    private final float padPx;
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF trackRect = new RectF();
    private final AuroraTokens.AuroraPalette palette;
    private final int offFill;

    private LinearGradient onGrad;
    private int gradW;
    private boolean checked;
    private float progress;
    private ValueAnimator animator;
    private OnToggleListener listener;

    LocketToggleView(Context context, boolean initialChecked) {
        this(context, initialChecked, false);
    }

    LocketToggleView(Context context, boolean initialChecked, boolean compact) {
        super(context);
        AuroraConfig cfg = AuroraConfig.load(context);
        this.palette = AuroraTokens.resolve(context, true, cfg, LocketTheme.brandSpec(context));
        this.offFill = palette.dark ? 0xFF2B2E3E : 0xFFCBD5E1;
        this.widthPx = dp(compact ? 44 : 52);
        this.heightPx = dp(compact ? 25 : 30);
        this.padPx = compact ? dp(2) + 0.5f : dp(3);
        this.checked = initialChecked;
        this.progress = initialChecked ? 1f : 0f;
        borderPaint.setStyle(Paint.Style.STROKE);
        setMinimumWidth(this.widthPx);
        setMinimumHeight(this.heightPx);
        thumbPaint.setColor(0xFFFFFFFF);
        setClickable(true);
        setFocusable(true);
        setOnClickListener(v -> toggle());
    }

    void setOnToggleListener(OnToggleListener listener) {
        this.listener = listener;
    }

    boolean isChecked() {
        return checked;
    }

    void toggle() {
        if (!isEnabled()) {
            return;
        }
        if (!LocketPatchesSettings.isActive(LocketPatchFeature.DISABLE_HAPTICS) && palette.haptics) {
            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        }
        setChecked(!checked, true);
        if (listener != null) {
            listener.onToggled(checked);
        }
    }

    void setChecked(boolean value, boolean animate) {
        if (checked == value && !animate) {
            return;
        }
        checked = value;
        float target = value ? 1f : 0f;
        if (animator != null) {
            animator.cancel();
        }
        if (!animate || AuroraMotion.isReducedMotion(getContext(), palette)) {
            progress = target;
            invalidate();
            return;
        }
        animator = ValueAnimator.ofFloat(progress, target);
        animator.setDuration(AuroraMotion.durationMs(getContext(), palette, 230L));
        animator.setInterpolator(AuroraMotion.SPRING_EXPRESSIVE);
        animator.addUpdateListener(a -> {
            progress = (Float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(widthPx, heightPx);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0f || h <= 0f) return;
        float clamped = Math.max(0f, Math.min(1f, progress));
        float outerPad = dp(2);
        float th = h - outerPad * 2f;
        float radius = th / 2f;
        trackRect.set(outerPad, outerPad, w - outerPad, h - outerPad);

        if (clamped > 0.05f && palette.glowPct > 0) {
            int ga = Math.round(clamped * (palette.glowPct / 100f) * (palette.dark ? 70f : 40f));
            glowPaint.setColor(AuroraTokens.withAlpha(palette.accent, ga));
            canvas.drawRoundRect(0f, 0f, w, h, h / 2f, h / 2f, glowPaint);
        }

        trackPaint.setShader(null);
        trackPaint.setColor(offFill);
        canvas.drawRoundRect(trackRect, radius, radius, trackPaint);

        if (clamped > 0.01f) {
            if (onGrad == null || gradW != getWidth()) {
                gradW = getWidth();
                onGrad = new LinearGradient(0f, 0f, w, 0f, palette.accent, palette.accentSecondary, Shader.TileMode.CLAMP);
            }
            trackPaint.setShader(onGrad);
            trackPaint.setAlpha(Math.round(clamped * 255f));
            canvas.drawRoundRect(trackRect, radius, radius, trackPaint);
            trackPaint.setShader(null);
        }

        borderPaint.setStrokeWidth(Math.max(1f, dp(1)));
        borderPaint.setColor(clamped > 0.5f ? AuroraTokens.withAlpha(palette.cardSpecular, 120) : palette.cardBorder);
        canvas.drawRoundRect(trackRect, radius, radius, borderPaint);

        float thumbRadius = (th - 2f * padPx) / 2f;
        float startCx = outerPad + padPx + thumbRadius;
        float endCx = w - outerPad - padPx - thumbRadius;
        float cx = startCx + (endCx - startCx) * progress;
        thumbPaint.setColor(0xFFFFFFFF);
        canvas.drawCircle(cx, h / 2f, thumbRadius, thumbPaint);
        if (clamped > 0.4f) {
            thumbPaint.setColor(AuroraTokens.withAlpha(palette.accent, Math.round((clamped - 0.4f) * 140f)));
            canvas.drawCircle(cx, h / 2f, thumbRadius * 0.34f, thumbPaint);
        }
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                getResources().getDisplayMetrics()
        ));
    }
}
