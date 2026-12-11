/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.widget.CompoundButton;

import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

/**
 * Futuristic Aurora X0R spring-animated luminous stadium toggle (50x28dp) implementing
 * {@link CompoundButton} for 100% compatibility with Zalo settings row reflection & toggles.
 */
public final class ZaloToggle extends CompoundButton {
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF trackRect = new RectF();
    private final AuroraTokens.AuroraPalette palette;
    private final int onStart;
    private final int onEnd;
    private final int offFill;
    private final int offBorder;
    private float progress;
    private ValueAnimator animator;
    private LinearGradient onGrad;
    private int gradW;

    ZaloToggle(Context context, boolean darkMode) {
        super(context);
        this.palette = ZaloUi.auroraPalette(context, darkMode);
        this.onStart = palette.accent;
        this.onEnd = palette.accentSecondary;
        this.offFill = palette.dark ? 0xFF282E42 : 0xFFE2E8F0;
        this.offBorder = palette.dark ? 0xFF475569 : 0xFF94A3B8;
        borderPaint.setStyle(Paint.Style.STROKE);
        setButtonDrawable(null);
        setBackground(null);
        setClickable(true);
        progress = isChecked() ? 1f : 0f;
    }

    @Override
    public CharSequence getAccessibilityClassName() {
        return android.widget.Switch.class.getName();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(ZaloUi.dp(getContext(), 50), ZaloUi.dp(getContext(), 28));
    }

    @Override
    public void setChecked(boolean checked) {
        boolean changed = checked != isChecked();
        super.setChecked(checked);
        if (!changed) return;
        float target = checked ? 1f : 0f;
        if (animator != null) animator.cancel();
        if (!isAttachedToWindow() || AuroraMotion.isReducedMotion(getContext(), palette)) {
            progress = target;
            invalidate();
            return;
        }
        AuroraMotion.hapticTick(this, palette);
        animator = ValueAnimator.ofFloat(progress, target);
        animator.setDuration(AuroraMotion.durationMs(getContext(), palette, 240L));
        animator.setInterpolator(AuroraMotion.SPRING_EXPRESSIVE);
        animator.addUpdateListener(animation -> {
            progress = (float) animation.getAnimatedValue();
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
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        if (w <= 0f || h <= 0f) return;
        float clamped = Math.max(0f, Math.min(1f, progress));
        float pad = ZaloUi.dp(getContext(), 2);
        float th = h - pad * 2f;
        float rad = th / 2f;
        trackRect.set(pad, pad, w - pad, h - pad);

        // Soft outer luminous halo when active
        if (clamped > 0.05f && palette.glowPct > 0) {
            int ga = Math.round(clamped * (palette.glowPct / 100f) * (palette.dark ? 72f : 42f));
            glowPaint.setColor(AuroraTokens.withAlpha(onStart, ga));
            canvas.drawRoundRect(0f, 0f, w, h, h / 2f, h / 2f, glowPaint);
        }

        // Off base track
        trackPaint.setShader(null);
        trackPaint.setColor(offFill);
        trackPaint.setAlpha(isEnabled() ? 255 : 120);
        canvas.drawRoundRect(trackRect, rad, rad, trackPaint);

        // Luminous gradient ON overlay
        if (clamped > 0.01f) {
            if (onGrad == null || gradW != getWidth()) {
                gradW = getWidth();
                onGrad = new LinearGradient(0f, 0f, w, 0f, onStart, onEnd, Shader.TileMode.CLAMP);
            }
            trackPaint.setShader(onGrad);
            trackPaint.setAlpha(Math.round(clamped * (isEnabled() ? 255 : 120)));
            canvas.drawRoundRect(trackRect, rad, rad, trackPaint);
            trackPaint.setShader(null);
        }

        // Subtle rim border
        borderPaint.setStrokeWidth(Math.max(1f, ZaloUi.px(getContext(), 1f)));
        borderPaint.setColor(clamped > 0.5f
            ? AuroraTokens.withAlpha(palette.cardSpecular, 120)
            : offBorder);
        canvas.drawRoundRect(trackRect, rad, rad, borderPaint);

        // Floating glowing knob
        float knobInset = ZaloUi.dp(getContext(), 3);
        float knobR = (th - knobInset * 2f) / 2f;
        float startX = pad + knobInset + knobR;
        float endX = w - pad - knobInset - knobR;
        float cx = startX + (endX - startX) * progress;
        float cy = h / 2f;
        thumbPaint.setColor(0xFFFFFFFF);
        thumbPaint.setAlpha(isEnabled() ? 255 : 180);
        canvas.drawCircle(cx, cy, knobR, thumbPaint);
        if (!palette.dark && clamped < 0.35f) {
            borderPaint.setStrokeWidth(Math.max(1f, ZaloUi.px(getContext(), 0.75f)));
            borderPaint.setColor(0x280F172A);
            canvas.drawCircle(cx, cy, knobR, borderPaint);
        }
        if (clamped > 0.4f) {
            thumbPaint.setColor(AuroraTokens.withAlpha(onStart, Math.round((clamped - 0.4f) * 140f)));
            canvas.drawCircle(cx, cy, knobR * 0.34f, thumbPaint);
        }
    }
}
