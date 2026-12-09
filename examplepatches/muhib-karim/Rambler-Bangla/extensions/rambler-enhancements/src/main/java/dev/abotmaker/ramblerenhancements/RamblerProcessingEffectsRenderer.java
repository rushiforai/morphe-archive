package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;

/**
 * Consolidated zero-allocation API 26+ {@link Canvas} renderer for the four standalone Processing
 * styles ({@code comet_orbit}, {@code thinking_wave}, {@code harmonic_ripple},
 * {@code prism_shimmer}) so any Processing effect pairs seamlessly with any Listening style.
 */
final class RamblerProcessingEffectsRenderer {
    private static final float TAU = HexDotScopeSimulation.TAU;
    private static final int COMET_COUNT = 3;
    private static final int COMET_TAIL = 10;
    private static final int WAVE_POINTS = 48;
    private static final int RIPPLE_BARS = 29;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shimmerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path wavePath = new Path();
    private final Path clipPath = new Path();
    private final RectF clipRect = new RectF();
    private final RectF scratchRect = new RectF();
    private final Matrix shimmerMatrix = new Matrix();
    private final float[] clipRadii = new float[8];
    private final float[] baseRgb = new float[3];
    private final float[] coreRgb = new float[3];
    private final float[] hsvScratch = new float[3];
    private final float[] lobeScratch = new float[3];
    private final float[][] cometTailX = new float[COMET_COUNT][COMET_TAIL];
    private final float[][] cometTailY = new float[COMET_COUNT][COMET_TAIL];
    private final int[] shimmerColors = new int[5];
    private final float[] shimmerPositions = {0.0f, 0.30f, 0.50f, 0.70f, 1.0f};

    private LinearGradient cachedShimmer;
    private int cachedShimmerBase = -1;
    private int cachedShimmerCore = -1;
    private int cachedShimmerAlpha = -1;
    private RamblerAiBrandWaveformRenderer aiBrandRenderer;

    private float time = 0.0f;

    RamblerProcessingEffectsRenderer() {
        fillPaint.setStyle(Paint.Style.FILL);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        glowPaint.setStyle(Paint.Style.FILL);
        shimmerPaint.setStyle(Paint.Style.FILL);
    }

    void reset() {
        time = 0.0f;
        if (aiBrandRenderer != null) {
            aiBrandRenderer.reset();
        }
    }

    boolean draw(
            Canvas canvas,
            Rect bounds,
            float rawDensity,
            float cornerRadiusPx,
            float leadingInsetDp,
            float trailingInsetDp,
            float windowFadeDp,
            boolean isDark,
            int themeAccent,
            RamblerWaveformSettings.SettingsSnapshot settings,
            float dtSeconds,
            float externalOpacity,
            boolean reduceMotion) {
        if (canvas == null || bounds == null || settings == null) {
            return false;
        }
        String processingStyle = settings.getProcessingStyle();
        if (RamblerWaveformSettings.isBrandStyle(processingStyle)) {
            if (aiBrandRenderer == null) {
                aiBrandRenderer = new RamblerAiBrandWaveformRenderer();
            }
            return aiBrandRenderer.drawProcessing(
                    canvas, bounds, rawDensity, cornerRadiusPx,
                    leadingInsetDp, trailingInsetDp, windowFadeDp,
                    isDark, themeAccent, settings,
                    dtSeconds, externalOpacity, reduceMotion);
        }
        int widthPx = bounds.width();
        int heightPx = bounds.height();
        if (widthPx <= 8 || heightPx <= 8) {
            return false;
        }
        float density = Math.max(1.0f, rawDensity);
        float slotAlpha = HexDotScopeRenderer.resolveSlotColors(
                settings.getProcessingColorValue(),
                isDark,
                themeAccent,
                true,
                baseRgb,
                coreRgb,
                hsvScratch);
        float effectiveOpacity = HexDotScopeSimulation.clamp(externalOpacity, 0.0f, 1.0f) * slotAlpha;
        if (effectiveOpacity <= 0.002f) {
            return false;
        }

        float dt = HexDotScopeSimulation.clamp(dtSeconds, 0.0f, 0.05f);
        if (!reduceMotion) {
            time += dt;
            if (time > 3600.0f) {
                time -= 3600.0f;
            }
        }

        float widthDp = widthPx / density;
        float heightDp = heightPx / density;
        float glowScale = settings.getGlowIntensity();
        int baseColor = HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]);
        int coreColor = HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]);

        float startX = bounds.left + Math.max(0.0f, leadingInsetDp) * density;
        float endX = bounds.right - Math.max(0.0f, trailingInsetDp) * density;
        if (endX <= startX + 8.0f) {
            startX = bounds.left;
            endX = bounds.right;
        }

        int saveCount = 0;
        boolean clipped = cornerRadiusPx > 0.5f;
        if (clipped) {
            saveCount = HexDotScopeRenderer.clipBottomRoundedCorners(
                    canvas, bounds, cornerRadiusPx, clipPath, clipRect, clipRadii);
        }
        try {
            if (settings.isIosHaloGlow() && glowScale > 0.01f) {
                HexDotScopeRenderer.drawIosEdgeLobes(
                        canvas, bounds, density, widthDp, heightDp,
                        leadingInsetDp, trailingInsetDp, isDark,
                        0.55f, 0.0f, 1.0f, glowScale, effectiveOpacity,
                        baseRgb, coreRgb, lobeScratch, glowPaint);
            }

            String style = settings.getProcessingStyle();
            if (RamblerWaveformSettings.PROCESSING_COMET_ORBIT.equals(style)) {
                drawCometOrbit(canvas, bounds, startX, endX, density, isDark,
                        glowScale, effectiveOpacity, baseColor, coreColor, reduceMotion);
            } else if (RamblerWaveformSettings.PROCESSING_THINKING_WAVE.equals(style)) {
                drawThinkingWave(canvas, bounds, startX, endX, density, widthDp, heightDp,
                        cornerRadiusPx / density, leadingInsetDp, trailingInsetDp, windowFadeDp,
                        isDark, glowScale, effectiveOpacity, baseColor, coreColor, reduceMotion);
            } else if (RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE.equals(style)) {
                drawHarmonicRipple(canvas, bounds, startX, endX, density, widthDp, heightDp,
                        cornerRadiusPx / density, leadingInsetDp, trailingInsetDp, windowFadeDp,
                        isDark, glowScale, effectiveOpacity, baseColor, coreColor, reduceMotion);
            } else {
                drawPrismShimmer(canvas, bounds, startX, endX, density, isDark,
                        glowScale, effectiveOpacity, baseColor, coreColor, reduceMotion);
            }
        } finally {
            if (clipped) {
                canvas.restoreToCount(saveCount);
            }
        }
        return true;
    }

    private void drawCometOrbit(
            Canvas canvas,
            Rect bounds,
            float startX,
            float endX,
            float density,
            boolean isDark,
            float glowScale,
            float effectiveOpacity,
            int baseColor,
            int coreColor,
            boolean reduceMotion) {
        float midX = (startX + endX) * 0.5f;
        float midY = bounds.top + bounds.height() * 0.5f;
        float orbitRx = Math.min((endX - startX) * 0.34f, 96.0f * density);
        float orbitRy = bounds.height() * 0.24f;
        float beadR = 2.8f * density;

        if (reduceMotion) {
            for (int c = 0; c < COMET_COUNT; c++) {
                float x = midX + (c - 1) * orbitRx * 0.55f;
                int a = Math.round(255.0f * HexDotScopeSimulation.clamp(0.75f * effectiveOpacity, 0.0f, 1.0f));
                if (a >= 2) {
                    fillPaint.setColor((a << 24) | coreColor);
                    canvas.drawCircle(x, midY, beadR, fillPaint);
                }
            }
            return;
        }

        float omega = 2.35f;
        for (int c = 0; c < COMET_COUNT; c++) {
            float offset = c * (TAU / COMET_COUNT);
            // Sample 10 analytical tail points along figure-8 Lissajous path (frame-rate independent!)
            for (int s = 0; s < COMET_TAIL; s++) {
                float tSample = time * omega + offset - s * 0.095f;
                cometTailX[c][s] = midX + orbitRx * (float) Math.sin(tSample);
                cometTailY[c][s] = midY + orbitRy * (float) Math.sin(2.0f * tSample);
            }

            for (int s = COMET_TAIL - 1; s >= 1; s--) {
                float frac = 1.0f - (s / (float) COMET_TAIL);
                float alpha = frac * frac * 0.62f * effectiveOpacity;
                int ta = Math.round(255.0f * HexDotScopeSimulation.clamp(alpha, 0.0f, 0.85f));
                if (ta >= 2) {
                    fillPaint.setColor((ta << 24) | baseColor);
                    canvas.drawCircle(cometTailX[c][s], cometTailY[c][s], beadR * (0.35f + 0.55f * frac), fillPaint);
                }
            }

            float hx = cometTailX[c][0];
            float hy = cometTailY[c][0];
            if (glowScale > 0.01f) {
                int ga = Math.round(255.0f * HexDotScopeSimulation.clamp(
                        (isDark ? 0.32f : 0.20f) * Math.min(1.6f, glowScale) * effectiveOpacity, 0.0f, 0.7f));
                if (ga >= 2) {
                    glowPaint.setColor((ga << 24) | baseColor);
                    canvas.drawCircle(hx, hy, beadR * 2.4f, glowPaint);
                }
            }
            int ha = Math.round(255.0f * HexDotScopeSimulation.clamp(0.95f * effectiveOpacity, 0.0f, 1.0f));
            if (ha >= 2) {
                fillPaint.setColor((ha << 24) | coreColor);
                canvas.drawCircle(hx, hy, beadR, fillPaint);
            }
        }
    }

    private void drawThinkingWave(
            Canvas canvas,
            Rect bounds,
            float startX,
            float endX,
            float density,
            float widthDp,
            float heightDp,
            float radiusDp,
            float leadingInsetDp,
            float trailingInsetDp,
            float windowFadeDp,
            boolean isDark,
            float glowScale,
            float effectiveOpacity,
            int baseColor,
            int coreColor,
            boolean reduceMotion) {
        float spanX = endX - startX;
        float halfW = widthDp * 0.5f;
        float halfH = heightDp * 0.5f;
        float centerY = bounds.top + bounds.height() * 0.5f;
        float ampPx = bounds.height() * 0.20f;
        float breath = reduceMotion ? 0.55f : (0.58f + 0.42f * (float) Math.sin(time * 2.1f));

        for (int strand = 0; strand < 2; strand++) {
            float strandSign = strand == 0 ? 1.0f : -1.0f;
            float strandPhase = reduceMotion ? (strand * 1.2f) : (time * (strand == 0 ? 2.8f : -2.1f));
            wavePath.rewind();
            for (int i = 0; i < WAVE_POINTS; i++) {
                float u = i / (float) (WAVE_POINTS - 1);
                float xPx = startX + u * spanX;
                float pxDp = (xPx - bounds.left) / density - halfW;
                float win = HexDotScopeRenderer.scopeWindow(
                        pxDp, 0.0f, halfW, halfH, radiusDp,
                        leadingInsetDp, trailingInsetDp, windowFadeDp);
                float c = (u - 0.5f) * 2.0f;
                float env = (float) Math.exp(-c * c * 2.2f) * win;
                float y = centerY + strandSign * (float) Math.sin(u * TAU * 2.2f + strandPhase) * ampPx * breath * env;
                if (i == 0) {
                    wavePath.moveTo(xPx, y);
                } else {
                    wavePath.lineTo(xPx, y);
                }
            }
            if (glowScale > 0.01f && strand == 0) {
                int ga = Math.round(255.0f * HexDotScopeSimulation.clamp(
                        (isDark ? 0.24f : 0.14f) * Math.min(1.6f, glowScale) * effectiveOpacity, 0.0f, 0.65f));
                if (ga >= 2) {
                    strokePaint.setColor((ga << 24) | baseColor);
                    strokePaint.setStrokeWidth(4.5f * density);
                    canvas.drawPath(wavePath, strokePaint);
                }
            }
            float strandAlpha = (strand == 0 ? (reduceMotion ? 0.55f : 0.88f) : 0.44f) * effectiveOpacity;
            int sa = Math.round(255.0f * HexDotScopeSimulation.clamp(strandAlpha, 0.0f, 1.0f));
            if (sa >= 2) {
                strokePaint.setColor((sa << 24) | (strand == 0 ? coreColor : baseColor));
                strokePaint.setStrokeWidth((strand == 0 ? 1.85f : 1.35f) * density);
                canvas.drawPath(wavePath, strokePaint);
            }
        }

        // Bright traveling phase crest gliding smoothly left-to-right
        if (!reduceMotion) {
            float crestU = (time * 0.62f) % 1.0f;
            float crestX = startX + crestU * spanX;
            float env = (float) Math.sin(crestU * Math.PI);
            float crestY = centerY + (float) Math.sin(crestU * TAU * 2.2f + time * 2.8f) * ampPx * breath * env;
            int ca = Math.round(255.0f * HexDotScopeSimulation.clamp(0.85f * env * effectiveOpacity, 0.0f, 1.0f));
            if (ca >= 2) {
                glowPaint.setColor((Math.round(ca * 0.35f) << 24) | baseColor);
                canvas.drawCircle(crestX, crestY, 6.0f * density, glowPaint);
                fillPaint.setColor((ca << 24) | coreColor);
                canvas.drawCircle(crestX, crestY, 2.4f * density, fillPaint);
            }
        }
    }

    private void drawHarmonicRipple(
            Canvas canvas,
            Rect bounds,
            float startX,
            float endX,
            float density,
            float widthDp,
            float heightDp,
            float radiusDp,
            float leadingInsetDp,
            float trailingInsetDp,
            float windowFadeDp,
            boolean isDark,
            float glowScale,
            float effectiveOpacity,
            int baseColor,
            int coreColor,
            boolean reduceMotion) {
        float spanX = endX - startX;
        float halfW = widthDp * 0.5f;
        float halfH = heightDp * 0.5f;
        float centerY = bounds.top + bounds.height() * 0.5f;
        float pitchPx = spanX / Math.max(1, RIPPLE_BARS - 1);
        float barW = Math.max(2.0f * density, Math.min(4.2f * density, pitchPx * 0.52f));
        float halfBarW = barW * 0.5f;
        float maxHalfH = bounds.height() * 0.34f;
        float minHalfH = Math.max(1.8f * density, bounds.height() * 0.06f);
        float halfIdx = (RIPPLE_BARS - 1) * 0.5f;

        for (int i = 0; i < RIPPLE_BARS; i++) {
            float cx = startX + i * pitchPx;
            float pxDp = (cx - bounds.left) / density - halfW;
            float win = HexDotScopeRenderer.scopeWindow(
                    pxDp, 0.0f, halfW, halfH, radiusDp,
                    leadingInsetDp, trailingInsetDp, windowFadeDp);
            float dist = halfIdx > 0.0f ? Math.abs(i - halfIdx) / halfIdx : 0.0f;
            float arch = (float) Math.exp(-dist * dist * 2.1f);
            float wave = reduceMotion
                    ? 0.58f
                    : (0.48f + 0.52f * (float) Math.cos(dist * 7.8f - time * 5.2f));
            float hNorm = HexDotScopeSimulation.clamp(arch * wave * win, 0.05f, 1.0f);
            float hPx = minHalfH + (maxHalfH - minHalfH) * hNorm;

            if (glowScale > 0.01f && hNorm > 0.25f) {
                int ga = Math.round(255.0f * HexDotScopeSimulation.clamp(
                        (isDark ? 0.22f : 0.14f) * hNorm * Math.min(1.5f, glowScale) * effectiveOpacity,
                        0.0f, 0.6f));
                if (ga >= 2) {
                    float pad = 1.5f * density;
                    scratchRect.set(cx - halfBarW - pad, centerY - hPx - pad,
                            cx + halfBarW + pad, centerY + hPx + pad);
                    glowPaint.setColor((ga << 24) | baseColor);
                    canvas.drawRoundRect(scratchRect, halfBarW + pad, halfBarW + pad, glowPaint);
                }
            }

            float coreMix = HexDotScopeSimulation.clamp((hNorm - 0.35f) * 1.4f, 0.0f, 1.0f);
            int rgb = HexDotScopeRenderer.packRgb(
                    baseRgb[0] + (coreRgb[0] - baseRgb[0]) * coreMix,
                    baseRgb[1] + (coreRgb[1] - baseRgb[1]) * coreMix,
                    baseRgb[2] + (coreRgb[2] - baseRgb[2]) * coreMix);
            int a = Math.round(255.0f * HexDotScopeSimulation.clamp((0.35f + 0.60f * hNorm) * win * effectiveOpacity, 0.0f, 1.0f));
            if (a >= 2) {
                scratchRect.set(cx - halfBarW, centerY - hPx, cx + halfBarW, centerY + hPx);
                fillPaint.setColor((a << 24) | rgb);
                canvas.drawRoundRect(scratchRect, halfBarW, halfBarW, fillPaint);
            }
        }
    }

    private void drawPrismShimmer(
            Canvas canvas,
            Rect bounds,
            float startX,
            float endX,
            float density,
            boolean isDark,
            float glowScale,
            float effectiveOpacity,
            int baseColor,
            int coreColor,
            boolean reduceMotion) {
        float spanX = endX - startX;
        float pillW = Math.min(spanX * 0.86f, 210.0f * density);
        float pillH = Math.min(bounds.height() * 0.32f, 9.0f * density);
        float left = (startX + endX - pillW) * 0.5f;
        float top = bounds.top + (bounds.height() - pillH) * 0.5f;
        float r = pillH * 0.5f;

        // Soft outer glow pill
        if (glowScale > 0.01f) {
            int ga = Math.round(255.0f * HexDotScopeSimulation.clamp(
                    (isDark ? 0.20f : 0.12f) * Math.min(1.6f, glowScale) * effectiveOpacity, 0.0f, 0.55f));
            if (ga >= 2) {
                float pad = 3.5f * density;
                scratchRect.set(left - pad, top - pad, left + pillW + pad, top + pillH + pad);
                glowPaint.setColor((ga << 24) | baseColor);
                canvas.drawRoundRect(scratchRect, r + pad, r + pad, glowPaint);
            }
        }

        // Translucent base AI pill capsule
        int baseA = Math.round(255.0f * HexDotScopeSimulation.clamp(
                (isDark ? 0.30f : 0.24f) * effectiveOpacity, 0.0f, 0.65f));
        scratchRect.set(left, top, left + pillW, top + pillH);
        if (baseA >= 2) {
            fillPaint.setColor((baseA << 24) | baseColor);
            canvas.drawRoundRect(scratchRect, r, r, fillPaint);
        }

        // Cached incandescent shimmer shader (rebuilt only on color/opacity change)
        int shimA = Math.round(255.0f * HexDotScopeSimulation.clamp(0.92f * effectiveOpacity, 0.0f, 1.0f));
        if (cachedShimmer == null
                || cachedShimmerBase != baseColor
                || cachedShimmerCore != coreColor
                || cachedShimmerAlpha != shimA) {
            int midA = Math.round(shimA * 0.50f);
            shimmerColors[0] = baseColor; // alpha 0
            shimmerColors[1] = (midA << 24) | baseColor;
            shimmerColors[2] = (shimA << 24) | coreColor;
            shimmerColors[3] = (midA << 24) | baseColor;
            shimmerColors[4] = baseColor; // alpha 0
            cachedShimmer = new LinearGradient(
                    0.0f, 0.0f, 1.0f, 0.0f,
                    shimmerColors, shimmerPositions, Shader.TileMode.CLAMP);
            cachedShimmerBase = baseColor;
            cachedShimmerCore = coreColor;
            cachedShimmerAlpha = shimA;
        }
        shimmerPaint.setShader(cachedShimmer);

        float bandW = pillW * 0.52f;
        if (reduceMotion) {
            shimmerMatrix.reset();
            shimmerMatrix.setScale(bandW, 1.0f);
            shimmerMatrix.postTranslate(left + (pillW - bandW) * 0.5f, 0.0f);
            cachedShimmer.setLocalMatrix(shimmerMatrix);
            canvas.drawRoundRect(scratchRect, r, r, shimmerPaint);
        } else {
            // Dual counter-traveling incandescent shimmer highlights
            float u1 = (time * 0.72f) % 1.0f;
            float x1 = left - bandW * 0.4f + u1 * (pillW + bandW * 0.8f);
            shimmerMatrix.reset();
            shimmerMatrix.setScale(bandW, 1.0f);
            shimmerMatrix.postTranslate(x1 - bandW * 0.5f, 0.0f);
            cachedShimmer.setLocalMatrix(shimmerMatrix);
            canvas.drawRoundRect(scratchRect, r, r, shimmerPaint);

            float u2 = 1.0f - ((time * 0.48f + 0.37f) % 1.0f);
            float x2 = left - bandW * 0.4f + u2 * (pillW + bandW * 0.8f);
            shimmerMatrix.reset();
            shimmerMatrix.setScale(bandW * 0.75f, 1.0f);
            shimmerMatrix.postTranslate(x2 - bandW * 0.375f, 0.0f);
            cachedShimmer.setLocalMatrix(shimmerMatrix);
            canvas.drawRoundRect(scratchRect, r, r, shimmerPaint);
        }
    }
}
