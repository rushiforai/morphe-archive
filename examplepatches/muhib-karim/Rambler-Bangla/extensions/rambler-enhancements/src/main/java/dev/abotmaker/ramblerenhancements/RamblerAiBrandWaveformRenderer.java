package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import java.util.Arrays;

/**
 * Zero-allocation API 26+ shader-grade {@link Canvas} renderer for Rambler Bangla's flagship AI
 * Studio animations across the Keyboard Dictation Bar, Floating Voice Toolbar Pill, and Circular
 * Voice Orb (Perplexity, Gemini, Claude Code, Siri Aura, and Liquid Glass).
 */
final class RamblerAiBrandWaveformRenderer {
    private static final float TAU = RamblerWaveformPrimitives.TAU;
    private static final float PI = RamblerWaveformPrimitives.PI;
    private static final int WAVE_POINTS = 56;
    private static final int CLAUDE_PETALS = 12;
    private static final int GLASS_BAR_COUNT = 17;
    private static final int SPHERE_POINTS = 32;

    // Public-within-package curated ARGB stops referenced by Activity/Dialogs swatches
    static final int PERPLEXITY_DEEP_ARGB = 0xFF0A4F5E;
    static final int PERPLEXITY_CYAN_ARGB = 0xFF1FB8CD;
    static final int PERPLEXITY_MINT_ARGB = 0xFF5CEEE6;
    static final int PERPLEXITY_ICE_ARGB = 0xFFECFEFF;

    static final int CLAUDE_TERRA_ARGB = 0xFFD97757;
    static final int CLAUDE_AMBER_ARGB = 0xFFE8A07A;
    static final int CLAUDE_CREAM_ARGB = 0xFFFDEBD6;
    static final int CLAUDE_DEEP_ARGB = 0xFFB85537;

    static final int GEMINI_BLUE = 0xFF4285F4;
    static final int GEMINI_INDIGO = 0xFF669DF6;
    static final int GEMINI_VIOLET = 0xFF8B6CE8;
    static final int GEMINI_ROSE = 0xFFC96B8C;
    static final int GEMINI_CYAN = 0xFF5EC8F8;

    static final int SIRI_PERIWINKLE_ARGB = 0xFF60A5FA;
    static final int SIRI_AMETHYST_ARGB = 0xFFA855F7;
    static final int SIRI_ROSE_ARGB = 0xFFF472B6;
    static final int SIRI_APRICOT_ARGB = 0xFFFB923C;
    static final int SIRI_PEARL_ARGB = 0xFFFFF8F1;

    private static final float[] CLAWD_LEG_OFFSETS = {-2.55f, -0.95f, 0.95f, 2.55f};
    private static final float[] SPHERE_X = new float[SPHERE_POINTS];
    private static final float[] SPHERE_Y = new float[SPHERE_POINTS];
    private static final float[] SPHERE_Z = new float[SPHERE_POINTS];

    static {
        final float goldenAngle = 2.3999632f;
        for (int i = 0; i < SPHERE_POINTS; i++) {
            float y = 1.0f - (2.0f * (i + 0.5f)) / SPHERE_POINTS;
            float r = (float) Math.sqrt(Math.max(0.0f, 1.0f - y * y));
            float theta = goldenAngle * i;
            SPHERE_X[i] = (float) Math.cos(theta) * r;
            SPHERE_Y[i] = y;
            SPHERE_Z[i] = (float) Math.sin(theta) * r;
        }
    }

    private final RamblerWaveformPrimitives.HeaderFrame frame = new RamblerWaveformPrimitives.HeaderFrame();
    private final RamblerWaveformPrimitives.GaussianCloudCache cloudCache = new RamblerWaveformPrimitives.GaussianCloudCache();
    private final RamblerWaveformPrimitives.BrandLinearCache brandLinearCache = new RamblerWaveformPrimitives.BrandLinearCache();
    private final RamblerWaveformPrimitives.VertLinearCache vertFillCache = new RamblerWaveformPrimitives.VertLinearCache(4);
    private final RamblerWaveformPrimitives.BeamLinearCache beamCache = new RamblerWaveformPrimitives.BeamLinearCache(0x54, 0xEC);

    private final Paint fillPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint strokePaint = RamblerWaveformPrimitives.newRoundStrokePaint();
    private final Paint shaderStrokePaint = RamblerWaveformPrimitives.newRoundStrokePaint();
    private final Paint shaderFillPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Path wavePath = new Path();
    private final Path fillWavePath = new Path();
    private final Path starPath = new Path();
    private final RectF scratchRect = new RectF();
    private final Matrix shaderMatrix = new Matrix();
    private final float[] hsvAux = new float[3];
    private final int[] chord5 = new int[5];
    private final float[] glassBarLevels = new float[GLASS_BAR_COUNT];

    private float time, phase, envelope = 0.14f, slowEnvelope = 0.14f;

    void reset() {
        time = 0.0f;
        phase = 0.0f;
        envelope = slowEnvelope = 0.14f;
        Arrays.fill(glassBarLevels, 0.16f);
    }

    boolean drawListening(
            Canvas canvas, Rect bounds, float rawDensity, float cornerRadiusPx,
            float leadingInsetDp, float trailingInsetDp, float windowFadeDp,
            boolean isDark, int themeAccent, RamblerWaveformSettings.SettingsSnapshot settings,
            float dtSeconds, float level01, float externalOpacity, boolean reduceMotion) {
        return drawInternal(canvas, bounds, rawDensity, cornerRadiusPx, leadingInsetDp, trailingInsetDp,
                windowFadeDp, isDark, themeAccent, settings, false, dtSeconds, level01, externalOpacity, reduceMotion);
    }

    boolean drawProcessing(
            Canvas canvas, Rect bounds, float rawDensity, float cornerRadiusPx,
            float leadingInsetDp, float trailingInsetDp, float windowFadeDp,
            boolean isDark, int themeAccent, RamblerWaveformSettings.SettingsSnapshot settings,
            float dtSeconds, float externalOpacity, boolean reduceMotion) {
        return drawInternal(canvas, bounds, rawDensity, cornerRadiusPx, leadingInsetDp, trailingInsetDp,
                windowFadeDp, isDark, themeAccent, settings, true, dtSeconds, 0.0f, externalOpacity, reduceMotion);
    }

    private boolean drawInternal(
            Canvas canvas, Rect bounds, float rawDensity, float cornerRadiusPx,
            float leadingInsetDp, float trailingInsetDp, float windowFadeDp,
            boolean isDark, int themeAccent, RamblerWaveformSettings.SettingsSnapshot settings,
            boolean isProcessing, float dtSeconds, float level01, float externalOpacity, boolean reduceMotion) {
        if (!frame.prepare(canvas, bounds, rawDensity, cornerRadiusPx, leadingInsetDp, trailingInsetDp,
                windowFadeDp, isDark, themeAccent, settings, dtSeconds, level01, externalOpacity, isProcessing, true)) {
            return false;
        }
        String style = isProcessing ? settings.getProcessingStyle() : settings.getListeningStyle();
        String colorValue = isProcessing ? settings.getProcessingColorValue() : settings.getListeningColorValue();
        String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(style, colorValue);

        float targetEnv = isProcessing ? 0.46f
                : RamblerWaveformPrimitives.clamp(0.14f + frame.level * 0.94f * frame.response, 0.12f, 1.22f);
        if (reduceMotion) {
            envelope = slowEnvelope = targetEnv;
        } else {
            float rate = targetEnv > envelope ? (15.5f * frame.response) : 5.4f;
            envelope += (targetEnv - envelope) * (1.0f - (float) Math.exp(-rate * frame.dt));
            slowEnvelope += (envelope - slowEnvelope) * (1.0f - (float) Math.exp(-3.2f * frame.dt));
            time = RamblerWaveformPrimitives.wrapPhase(time + frame.dt, 3600.0f);
            phase = RamblerWaveformPrimitives.wrapPhase(
                    phase + frame.dt * (isProcessing ? 2.15f : (1.75f + 3.25f * envelope)), TAU * 64.0f);
        }

        RamblerWaveformPrimitives.resolveChord5(effectiveBrand, isDark, frame.baseColor, frame.coreColor, chord5, hsvAux);
        frame.beginClipAndHalo(canvas, cornerRadiusPx, isDark, settings, envelope,
                isProcessing ? 0.0f : 1.0f, isProcessing ? 1.0f : 0.0f, 0.85f);
        try {
            if (RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR.equals(style)) {
                drawPerplexityLiquidBar(canvas, isDark, isProcessing, effectiveBrand, reduceMotion);
            } else if (RamblerWaveformSettings.LISTENING_CLAUDE_SPARK.equals(style)) {
                drawClaudeCodeStudio(canvas, isDark, isProcessing, effectiveBrand, reduceMotion);
            } else if (RamblerWaveformSettings.LISTENING_SIRI_AURA.equals(style)) {
                drawSiriAuraBar(canvas, isDark, isProcessing, effectiveBrand, reduceMotion);
            } else if (RamblerWaveformSettings.LISTENING_LIQUID_GLASS.equals(style)) {
                drawLiquidGlassBar(canvas, isDark, isProcessing, effectiveBrand, reduceMotion);
            } else {
                drawGeminiVelvetAuroraBar(canvas, isDark, isProcessing, effectiveBrand, reduceMotion);
            }
        } finally {
            frame.endClip(canvas);
        }
        return true;
    }

    private void drawBarBeam(
            Canvas canvas, float cycle, float spanScale, float offsetStart, float halfWRatio,
            float skewX, float pivotY, int baseRgb, int hiRgb, float strength, float maxAlpha) {
        float fullW = frame.widthPx;
        float beamCx = frame.bounds.left + (offsetStart + spanScale * cycle) * fullW;
        float beamHalfW = fullW * halfWRatio;
        LinearGradient beam = beamCache.get(baseRgb, hiRgb);
        shaderMatrix.setScale(beamHalfW * 2.0f, 1.0f);
        shaderMatrix.postTranslate(beamCx - beamHalfW, frame.bounds.top);
        shaderMatrix.postSkew(skewX, 0.0f, beamCx, pivotY);
        beam.setLocalMatrix(shaderMatrix);
        shaderFillPaint.setShader(beam);
        shaderFillPaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte(strength, maxAlpha));
        canvas.drawRect(frame.bounds, shaderFillPaint);
        shaderFillPaint.setShader(null);
    }

    private void installLinearStroke(
            String effectiveBrand, int defaultKind, float scaleW, float translateX) {
        LinearGradient grad = brandLinearCache.get(effectiveBrand, defaultKind, frame.baseColor, frame.coreColor);
        shaderMatrix.setScale(scaleW, 1.0f);
        shaderMatrix.postTranslate(translateX, 0.0f);
        grad.setLocalMatrix(shaderMatrix);
        shaderStrokePaint.setShader(grad);
    }

    // -------------------------------------------------------------------------
    // 1. Perplexity — Whole-Bar Fluid Liquid-Teal Wave Shader & Comet Light Sweep
    // -------------------------------------------------------------------------

    private void drawPerplexityLiquidBar(
            Canvas canvas, boolean isDark, boolean isProcessing, String effectiveBrand, boolean reduceMotion) {
        Rect bounds = frame.bounds;
        float fullW = frame.widthPx, fullH = frame.heightPx, d = frame.density;
        float midY = bounds.top + fullH * 0.54f;
        float glowFactor = Math.min(1.7f, Math.max(0.25f, frame.glowScale));
        float darkScale = isDark ? 1.0f : 0.72f, eff = frame.effectiveOpacity;
        int deepRgb = chord5[0] & 0xFFFFFF, mainRgb = chord5[1] & 0xFFFFFF;
        int brightRgb = chord5[2] & 0xFFFFFF, iceRgb = chord5[3] & 0xFFFFFF;

        float cloudAlpha = (isDark ? 0.34f : 0.22f) * (0.68f + 0.42f * slowEnvelope) * glowFactor * eff;
        float t1 = reduceMotion ? 0.4f : time;
        cloudCache.drawCloud(canvas, frame.glowPaint, shaderMatrix, scratchRect,
                bounds.left + fullW * (0.20f + 0.14f * (float) Math.sin(t1 * 0.72f)),
                bounds.bottom - fullH * 0.18f, fullW * 0.38f, fullH * 0.92f, deepRgb, cloudAlpha * 1.05f);
        cloudCache.drawCloud(canvas, frame.glowPaint, shaderMatrix, scratchRect,
                bounds.left + fullW * (0.52f + 0.18f * (float) Math.cos(t1 * 0.54f * 1.618f)),
                midY + fullH * 0.08f, fullW * 0.34f, fullH * 0.85f, mainRgb, cloudAlpha * 0.95f);
        cloudCache.drawCloud(canvas, frame.glowPaint, shaderMatrix, scratchRect,
                bounds.left + fullW * (0.82f - 0.14f * (float) Math.sin(t1 * 0.63f * 1.272f)),
                bounds.bottom - fullH * 0.22f, fullW * 0.32f, fullH * 0.82f, brightRgb, cloudAlpha * 0.72f);

        float shiftPx = reduceMotion ? 0.0f : ((isProcessing ? (time * 92.0f) : (phase * 28.0f)) * d);
        LinearGradient brandGrad = brandLinearCache.get(
                effectiveBrand, RamblerWaveformPrimitives.GRAD_PERPLEXITY, frame.baseColor, frame.coreColor);
        shaderMatrix.setScale(Math.max(72.0f, fullW * 0.95f), 1.0f);
        shaderMatrix.postTranslate(bounds.left + shiftPx, 0.0f);
        brandGrad.setLocalMatrix(shaderMatrix);

        float ampPx = fullH * (isProcessing ? 0.12f : (0.11f + 0.27f * envelope));
        for (int layer = 0; layer < 3; layer++) {
            float speed = layer == 0 ? 0.64f : (layer == 1 ? -0.88f : 1.18f);
            float lPhase = reduceMotion ? (layer * 1.3f) : (phase * speed + layer * 1.618f);
            float baseLineY = bounds.top + fullH * (layer == 0 ? 0.52f : (layer == 1 ? 0.58f : 0.63f));
            float lAmp = ampPx * (layer == 0 ? 0.55f : (layer == 1 ? 0.78f : 1.0f));

            wavePath.rewind();
            fillWavePath.rewind();
            for (int i = 0; i < WAVE_POINTS; i++) {
                float u = i / (float) (WAVE_POINTS - 1);
                float x = bounds.left + u * fullW;
                float edgeEnv = 0.28f + 0.72f * (float) Math.sin(u * PI);
                float swell = 0.58f * (float) Math.sin(u * TAU * (1.35f + layer * 0.42f) + lPhase)
                        + 0.28f * (float) Math.cos(u * TAU * (2.65f + layer * 0.35f) - lPhase * 0.74f)
                        + 0.14f * (float) Math.sin(u * TAU * 4.2f + lPhase * 1.32f);
                float y = baseLineY + swell * lAmp * edgeEnv;
                if (i == 0) {
                    wavePath.moveTo(x, y);
                    fillWavePath.moveTo(x, bounds.bottom + 2.0f);
                } else {
                    wavePath.lineTo(x, y);
                }
                fillWavePath.lineTo(x, y);
            }
            fillWavePath.lineTo(bounds.right, bounds.bottom + 2.0f);
            fillWavePath.lineTo(bounds.left, bounds.bottom + 2.0f);
            fillWavePath.close();

            int topCol = layer == 2 ? brightRgb : (layer == 1 ? mainRgb : deepRgb);
            LinearGradient vertFill = vertFillCache.get(0xFF000000 | topCol, 0x6B000000 | deepRgb, 0x00000000);
            shaderMatrix.setScale(1.0f, Math.max(8.0f, fullH * 0.72f));
            shaderMatrix.postTranslate(0.0f, baseLineY - lAmp);
            vertFill.setLocalMatrix(shaderMatrix);
            shaderFillPaint.setShader(vertFill);
            shaderFillPaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte(
                    (layer == 2 ? 0.44f : (layer == 1 ? 0.30f : 0.22f))
                            * (0.72f + 0.36f * slowEnvelope) * darkScale * eff, 0.62f));
            canvas.drawPath(fillWavePath, shaderFillPaint);
            shaderFillPaint.setShader(null);
            shaderFillPaint.setAlpha(255);

            if (layer >= 1) {
                shaderStrokePaint.setShader(brandGrad);
                if (frame.glowScale > 0.01f) {
                    shaderStrokePaint.setStrokeWidth((layer == 2 ? 6.2f : 4.2f) * d);
                    shaderStrokePaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte(
                            (layer == 2 ? 0.24f : 0.14f) * glowFactor * darkScale * eff, 0.55f));
                    canvas.drawPath(wavePath, shaderStrokePaint);
                }
                shaderStrokePaint.setStrokeWidth((layer == 2 ? 2.0f : 1.25f) * d);
                shaderStrokePaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte((layer == 2 ? 0.90f : 0.46f) * eff, 0.98f));
                canvas.drawPath(wavePath, shaderStrokePaint);
                if (layer == 2) {
                    RamblerWaveformPrimitives.drawStrokePath(
                            canvas, strokePaint, wavePath, iceRgb, (isDark ? 0.76f : 0.56f) * eff, 0.92f, 0.95f * d);
                }
            }
        }

        if (isProcessing || !reduceMotion) {
            float cycle = reduceMotion ? 0.5f : RamblerWaveformPrimitives.positiveMod(time * (isProcessing ? 0.62f : 0.26f), 1.0f);
            float strength = isProcessing ? (isDark ? 0.44f : 0.30f) : (isDark ? 0.16f : 0.11f) * (0.65f + 0.55f * envelope);
            drawBarBeam(canvas, cycle, 1.48f, -0.24f, isProcessing ? 0.30f : 0.24f, -0.28f, midY, mainRgb, iceRgb, strength * eff, 0.65f);
        }

        if (!isProcessing) {
            float span = Math.max(24.0f, frame.spanX);
            for (int n = 0; n < 11; n++) {
                float u = (n + 0.5f) / 11.0f;
                float edge = (float) Math.sin(u * PI);
                float lPhase = reduceMotion ? (n * 0.6f) : (phase * 1.18f + 3.236f);
                float swell = 0.58f * (float) Math.sin(u * TAU * 2.19f + lPhase)
                        + 0.28f * (float) Math.cos(u * TAU * 3.35f - lPhase * 0.74f);
                float y = bounds.top + fullH * 0.63f + swell * ampPx * (0.28f + 0.72f * edge);
                float pulse = reduceMotion ? 0.75f : (0.45f + 0.55f * (float) Math.sin(time * 4.4f + n * 1.37f));
                RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, frame.startX + u * span, y,
                        (1.1f + 1.05f * pulse * Math.min(1.0f, envelope)) * d, iceRgb,
                        (0.42f + 0.46f * pulse) * edge * eff, 0.92f);
            }
        }
    }

    // -------------------------------------------------------------------------
    // 2. Google Gemini — Bottom-Up Diffused Plasma Mesh & Silky Sparkle
    // -------------------------------------------------------------------------

    private void drawGeminiVelvetAuroraBar(
            Canvas canvas, boolean isDark, boolean isProcessing, String effectiveBrand, boolean reduceMotion) {
        Rect bounds = frame.bounds;
        float fullW = frame.widthPx, fullH = frame.heightPx, d = frame.density, eff = frame.effectiveOpacity;
        float midX = (frame.startX + frame.endX) * 0.5f, midY = frame.centerY;
        float glowFactor = Math.min(1.7f, Math.max(0.25f, frame.glowScale)), darkScale = isDark ? 1.0f : 0.72f;
        int cBlue = chord5[0] & 0xFFFFFF, cPeri = chord5[1] & 0xFFFFFF;
        int cIris = chord5[2] & 0xFFFFFF, cOrchid = chord5[3] & 0xFFFFFF, cSky = chord5[4] & 0xFFFFFF;

        float t = reduceMotion ? 0.5f : time;
        float meshAlpha = (isDark ? 0.34f : 0.22f) * (0.72f + 0.38f * slowEnvelope) * glowFactor * eff;
        cloudCache.drawCloud(canvas, frame.glowPaint, shaderMatrix, scratchRect,
                bounds.left + fullW * (0.22f + 0.14f * (float) Math.sin(t * 0.62f)),
                bounds.bottom - fullH * 0.08f, fullW * 0.36f, fullH * (0.86f + 0.20f * slowEnvelope), cBlue, meshAlpha * 1.05f);
        cloudCache.drawCloud(canvas, frame.glowPaint, shaderMatrix, scratchRect,
                bounds.left + fullW * (0.50f + 0.16f * (float) Math.cos(t * 0.48f * 1.618f)),
                bounds.bottom - fullH * 0.14f, fullW * 0.34f, fullH * (0.90f + 0.22f * slowEnvelope), cIris, meshAlpha * 0.92f);
        cloudCache.drawCloud(canvas, frame.glowPaint, shaderMatrix, scratchRect,
                bounds.left + fullW * (0.78f - 0.14f * (float) Math.sin(t * 0.55f * 1.272f)),
                bounds.bottom - fullH * 0.10f, fullW * 0.32f, fullH * (0.82f + 0.18f * slowEnvelope), cSky, meshAlpha * 0.80f);
        cloudCache.drawCloud(canvas, frame.glowPaint, shaderMatrix, scratchRect,
                bounds.left + fullW * (0.50f - 0.24f * (float) Math.sin(t * 0.41f)),
                bounds.bottom + fullH * 0.04f, fullW * 0.26f, fullH * 0.68f, cOrchid, meshAlpha * 0.46f);

        float shiftPx = reduceMotion ? 0.0f : ((isProcessing ? (time * 82.0f) : (phase * 22.0f)) * d);
        installLinearStroke(effectiveBrand, RamblerWaveformPrimitives.GRAD_GEMINI, Math.max(72.0f, frame.spanX * 1.05f), frame.startX + shiftPx);

        float ampPx = fullH * (isProcessing ? 0.11f : (0.08f + 0.20f * envelope));
        for (int layer = 0; layer < 2; layer++) {
            float lPhase = reduceMotion ? (layer * 1.2f) : (layer == 0 ? phase * 0.92f : -phase * 0.68f + 1.57f);
            float lAmp = layer == 0 ? ampPx : ampPx * 0.54f;
            wavePath.rewind();
            for (int i = 0; i < WAVE_POINTS; i++) {
                float u = i / (float) (WAVE_POINTS - 1);
                float xPx = frame.startX + u * frame.spanX;
                float dist = Math.abs(u - 0.5f) * 2.0f;
                float cradle = (0.24f + 0.76f * RamblerWaveformPrimitives.smoothstep(0.06f, 0.28f, dist))
                        * (float) Math.exp(-dist * dist * 1.45f) * frame.scopeWindowAtPx(xPx, Float.MIN_VALUE);
                float y = midY + (0.68f * (float) Math.sin(u * TAU * 1.45f + lPhase)
                        + 0.32f * (float) Math.cos(u * TAU * 2.45f - lPhase * 0.62f)) * lAmp * cradle;
                if (i == 0) { wavePath.moveTo(xPx, y); } else { wavePath.lineTo(xPx, y); }
            }
            if (layer == 0) {
                if (frame.glowScale > 0.01f) {
                    drawShaderRibbonPass(canvas, 10.5f * d, 0.09f * glowFactor * darkScale * eff, 0.24f);
                    drawShaderRibbonPass(canvas, 6.0f * d, 0.20f * glowFactor * darkScale * eff, 0.48f);
                    drawShaderRibbonPass(canvas, 3.4f * d, 0.42f * glowFactor * darkScale * eff, 0.72f);
                }
                drawShaderRibbonPass(canvas, 1.85f * d, 0.92f * eff, 0.98f);
                RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, wavePath,
                        isDark ? 0xF4F8FF : frame.coreColor, (isDark ? 0.72f : 0.45f) * eff, 0.85f, 0.85f * d);
            } else {
                drawShaderRibbonPass(canvas, 1.25f * d, 0.42f * eff, 0.62f);
            }
        }

        if (isProcessing && !reduceMotion) {
            drawBarBeam(canvas, RamblerWaveformPrimitives.positiveMod(time * 0.48f, 1.0f),
                    1.40f, -0.20f, 0.32f, -0.22f, midY, cIris, isDark ? 0xF0F6FF : cPeri,
                    (isDark ? 0.24f : 0.16f) * eff, 0.42f);
        }

        float heroR = Math.min(fullH * 0.30f, 13.5f * d)
                * (isProcessing ? computeGeminiQuarterTurnScale(time, reduceMotion) : (0.82f + 0.28f * envelope));
        float heroRotDeg = isProcessing ? computeGeminiQuarterTurnDeg(time, reduceMotion)
                : (reduceMotion ? 0.0f : (7.5f * (float) Math.sin(phase * 0.45f)));
        if (frame.glowScale > 0.01f) {
            cloudCache.drawCloud(canvas, frame.glowPaint, shaderMatrix, scratchRect,
                    midX, midY, heroR * 2.4f, heroR * 2.1f, cPeri, (isDark ? 0.46f : 0.26f) * glowFactor * eff);
        }
        drawGeminiSparkleMark(canvas, midX, midY, heroR, heroRotDeg,
                reduceMotion ? -28.0f : (-28.0f + 16.0f * (float) Math.sin(time * 0.9f)),
                isDark ? 0xF2F7FF : cPeri, cBlue, cIris, isDark ? 0xFFFFFF : frame.coreColor,
                0.98f * eff, (isDark ? 0.64f : 0.44f) * eff, 0.80f,
                vertFillCache, shaderMatrix, shaderFillPaint, fillPaint, starPath);
    }

    // -------------------------------------------------------------------------
    // 3. Claude Code — Animated Mini Clawd + Morphing Starburst & Warm Shimmer
    // -------------------------------------------------------------------------

    private void drawClaudeCodeStudio(
            Canvas canvas, boolean isDark, boolean isProcessing, String effectiveBrand, boolean reduceMotion) {
        float fullW = frame.widthPx, fullH = frame.heightPx, d = frame.density, eff = frame.effectiveOpacity;
        float midX = (frame.startX + frame.endX) * 0.5f, midY = frame.centerY;
        float glowFactor = Math.min(1.7f, Math.max(0.25f, frame.glowScale));

        if (frame.glowScale > 0.01f) {
            cloudCache.drawCloud(canvas, frame.glowPaint, shaderMatrix, scratchRect, midX, midY,
                    fullW * 0.42f, fullH * 0.90f, frame.baseColor,
                    (isDark ? 0.24f : 0.14f) * (0.72f + 0.35f * slowEnvelope) * glowFactor * eff);
        }

        installLinearStroke(effectiveBrand, RamblerWaveformPrimitives.GRAD_CLAUDE,
                Math.max(64.0f, frame.spanX * 0.75f), frame.startX + (reduceMotion ? 0.0f : (time * 92.0f * d)));

        float ampPx = fullH * (isProcessing ? 0.15f : (0.11f + 0.23f * envelope));
        float breath = reduceMotion ? 0.72f : (isProcessing ? (0.68f + 0.32f * (float) Math.sin(time * 2.4f)) : 1.0f);
        for (int strand = 0; strand < 2; strand++) {
            float sign = strand == 0 ? 1.0f : -1.0f;
            float sPhase = reduceMotion ? (strand * 1.15f) : (strand == 0 ? phase * 1.02f : -phase * 0.76f + 0.95f);
            wavePath.rewind();
            for (int i = 0; i < WAVE_POINTS; i++) {
                float u = i / (float) (WAVE_POINTS - 1);
                float xPx = frame.startX + u * frame.spanX;
                float dist = Math.abs(u - 0.5f) * 2.0f;
                float cradle = RamblerWaveformPrimitives.smoothstep(0.08f, 0.25f, dist)
                        * (float) Math.exp(-dist * dist * 1.80f) * frame.scopeWindowAtPx(xPx, Float.MIN_VALUE);
                float y = midY + sign * (0.64f * (float) Math.sin(u * TAU * 1.85f + sPhase)
                        + 0.36f * (float) Math.cos(u * TAU * 3.1f - sPhase * 0.65f)) * ampPx * breath * cradle;
                if (i == 0) { wavePath.moveTo(xPx, y); } else { wavePath.lineTo(xPx, y); }
            }
            if (strand == 0 && frame.glowScale > 0.01f) {
                drawShaderRibbonPass(canvas, 7.2f * d, (isDark ? 0.14f : 0.09f) * glowFactor * eff, 0.34f);
                drawShaderRibbonPass(canvas, 4.0f * d, (isDark ? 0.30f : 0.18f) * glowFactor * eff, 0.64f);
            }
            drawShaderRibbonPass(canvas, (strand == 0 ? 2.15f : 1.40f) * d, (strand == 0 ? 0.92f : 0.52f) * eff, 1.0f);
        }

        float centerRadius = Math.min(fullH * 0.36f, 16.5f * d);
        if (isProcessing) {
            drawClaudeStarburstEmblem(canvas, midX, midY, centerRadius, time, breath, reduceMotion,
                    frame.baseColor, frame.coreColor, frame.glowScale, eff, d,
                    strokePaint, fillPaint, frame.glowPaint, cloudCache, shaderMatrix, scratchRect);
        } else {
            drawMiniClawdCompanion(canvas, midX, midY, centerRadius * 1.06f, time, envelope, reduceMotion,
                    isDark, frame.baseColor, frame.coreColor, frame.glowScale, eff, d,
                    scratchRect, fillPaint, frame.glowPaint, cloudCache, shaderMatrix);
        }
    }

    // -------------------------------------------------------------------------
    // 4. Apple Intelligence / Siri Aura — Full-Bar Chromatic Pastel Nebula Mesh
    // -------------------------------------------------------------------------

    private void drawSiriAuraBar(
            Canvas canvas, boolean isDark, boolean isProcessing, String effectiveBrand, boolean reduceMotion) {
        Rect bounds = frame.bounds;
        float fullW = frame.widthPx, fullH = frame.heightPx, d = frame.density, eff = frame.effectiveOpacity;
        float midY = frame.centerY, glowFactor = Math.min(1.7f, Math.max(0.25f, frame.glowScale));
        float darkScale = isDark ? 1.0f : 0.72f;
        float t = reduceMotion ? 0.4f : (isProcessing ? time * 1.25f : time);
        float swell = isProcessing ? 0.85f : (0.68f + 0.46f * envelope);

        float cloudBaseA = (isDark ? 0.36f : 0.24f) * swell * glowFactor * eff;
        for (int c = 0; c < 4; c++) {
            float orbitFreq = 0.55f + c * 0.17f;
            float cx = bounds.left + fullW * (0.18f + 0.64f * (0.5f + 0.5f * (float) Math.sin(t * orbitFreq + c * 1.57f)));
            float cy = midY + fullH * 0.20f * (float) Math.cos(t * (orbitFreq * 1.32f) + c * 2.09f);
            cloudCache.drawCloud(canvas, frame.glowPaint, shaderMatrix, scratchRect, cx, cy,
                    fullW * (0.28f + 0.06f * (float) Math.sin(t * 0.9f + c)), fullH * (0.76f + 0.22f * slowEnvelope),
                    chord5[c] & 0xFFFFFF, cloudBaseA);
        }

        float shiftPx = reduceMotion ? 0.0f : ((isProcessing ? (time * 105.0f) : (phase * 26.0f)) * d);
        installLinearStroke(effectiveBrand, RamblerWaveformPrimitives.GRAD_SIRI, Math.max(72.0f, fullW * 0.92f), bounds.left + shiftPx);

        float ampPx = fullH * (isProcessing ? 0.10f : (0.09f + 0.22f * envelope));
        wavePath.rewind();
        for (int i = 0; i < WAVE_POINTS; i++) {
            float u = i / (float) (WAVE_POINTS - 1);
            float x = bounds.left + u * fullW;
            float lPhase = reduceMotion ? 0.5f : (phase * 0.95f);
            float y = midY + (0.60f * (float) Math.sin(u * TAU * 1.5f + lPhase)
                    + 0.40f * (float) Math.cos(u * TAU * 2.618f - lPhase * 0.68f)) * ampPx * (float) Math.sin(u * PI);
            if (i == 0) { wavePath.moveTo(x, y); } else { wavePath.lineTo(x, y); }
        }
        if (frame.glowScale > 0.01f) {
            drawShaderRibbonPass(canvas, 9.0f * d, 0.14f * glowFactor * darkScale * eff, 0.32f);
            drawShaderRibbonPass(canvas, 4.5f * d, 0.32f * glowFactor * darkScale * eff, 0.62f);
        }
        drawShaderRibbonPass(canvas, 1.8f * d, 0.90f * eff, 0.98f);
        RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, wavePath,
                isDark ? (chord5[4] & 0xFFFFFF) : frame.coreColor, (isDark ? 0.72f : 0.48f) * eff, 0.88f, 0.95f * d);

        float insetY = 1.8f * d, rimGlowA = (isDark ? 0.44f : 0.28f) * swell * eff;
        shaderStrokePaint.setStrokeWidth(3.2f * d);
        shaderStrokePaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte(rimGlowA * 0.5f, 0.42f));
        canvas.drawLine(frame.startX, bounds.top + insetY, frame.endX, bounds.top + insetY, shaderStrokePaint);
        canvas.drawLine(frame.startX, bounds.bottom - insetY, frame.endX, bounds.bottom - insetY, shaderStrokePaint);
        shaderStrokePaint.setStrokeWidth(1.3f * d);
        shaderStrokePaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte(rimGlowA, 0.78f));
        canvas.drawLine(frame.startX, bounds.top + insetY, frame.endX, bounds.top + insetY, shaderStrokePaint);
        canvas.drawLine(frame.startX, bounds.bottom - insetY, frame.endX, bounds.bottom - insetY, shaderStrokePaint);
    }

    // -------------------------------------------------------------------------
    // 5. Liquid Glass — Frosted Caustic Refraction & Minimalist Studio Micro-Bars
    // -------------------------------------------------------------------------

    private void drawLiquidGlassBar(
            Canvas canvas, boolean isDark, boolean isProcessing, String effectiveBrand, boolean reduceMotion) {
        Rect bounds = frame.bounds;
        float fullW = frame.widthPx, fullH = frame.heightPx, d = frame.density, eff = frame.effectiveOpacity;
        float midX = (frame.startX + frame.endX) * 0.5f, midY = frame.centerY;
        float glowFactor = Math.min(1.7f, Math.max(0.25f, frame.glowScale));
        int tintRgb = chord5[1] & 0xFFFFFF, accentRgb = chord5[2] & 0xFFFFFF;
        int specRgb = isDark ? 0xF8FAFC : frame.coreColor;

        float t = reduceMotion ? 0.4f : time;
        cloudCache.drawCloud(canvas, frame.glowPaint, shaderMatrix, scratchRect,
                bounds.left + fullW * (0.34f + 0.18f * (float) Math.sin(t * 0.65f)),
                midY, fullW * 0.44f, fullH * 0.90f, tintRgb,
                (isDark ? 0.24f : 0.16f) * (0.70f + 0.35f * slowEnvelope) * glowFactor * eff);
        cloudCache.drawCloud(canvas, frame.glowPaint, shaderMatrix, scratchRect,
                bounds.left + fullW * (0.68f - 0.16f * (float) Math.cos(t * 0.52f)),
                midY, fullW * 0.36f, fullH * 0.80f, accentRgb, (isDark ? 0.18f : 0.12f) * glowFactor * eff);

        float cycle = reduceMotion ? 0.45f : RamblerWaveformPrimitives.positiveMod(time * (isProcessing ? 0.65f : 0.28f), 1.0f);
        drawBarBeam(canvas, cycle, 1.44f, -0.22f, isProcessing ? 0.28f : 0.22f, -0.34f, midY, tintRgb, specRgb,
                (isProcessing ? (isDark ? 0.38f : 0.26f) : (isDark ? 0.18f : 0.13f)) * eff, 0.56f);

        float maxBarH = fullH * 0.56f, minBarH = Math.max(3.4f * d, fullH * 0.11f), barW = 2.5f * d;
        float pitch = Math.min(8.2f * d, Math.max(4.8f * d, frame.spanX * 0.56f / GLASS_BAR_COUNT));
        float totalW = (GLASS_BAR_COUNT - 1) * pitch, firstCx = midX - totalW * 0.5f;

        LinearGradient barGrad = brandLinearCache.get(
                effectiveBrand, RamblerWaveformPrimitives.GRAD_CUSTOM, frame.baseColor, frame.coreColor);
        shaderMatrix.setScale(Math.max(48.0f, totalW * 1.1f), 1.0f);
        shaderMatrix.postTranslate(firstCx - (reduceMotion ? 0.0f : time * 36.0f * d), 0.0f);
        barGrad.setLocalMatrix(shaderMatrix);
        shaderFillPaint.setShader(barGrad);

        float smoothK = reduceMotion ? 1.0f : (1.0f - (float) Math.exp(-14.0f * Math.max(frame.dt, 0.008f)));
        for (int i = 0; i < GLASS_BAR_COUNT; i++) {
            float u = (i / (float) (GLASS_BAR_COUNT - 1)) * 2.0f - 1.0f;
            float bell = (float) Math.exp(-u * u * 2.25f);
            float target = isProcessing
                    ? ((0.16f + 0.52f * (0.5f + 0.5f * (float) Math.sin(time * 4.4f - Math.abs(u) * 5.2f))) * (0.42f + 0.58f * bell))
                    : ((0.10f + 0.90f * Math.min(1.0f, envelope)
                            * (0.55f + 0.45f * (float) Math.sin(phase * 1.45f + i * 0.83f) * (float) Math.cos(phase * 0.72f - i * 0.47f)))
                            * (0.28f + 0.72f * bell));
            glassBarLevels[i] += (target - glassBarLevels[i]) * smoothK;
            float h = minBarH + (maxBarH - minBarH) * RamblerWaveformPrimitives.clamp(glassBarLevels[i], 0.0f, 1.0f);
            float cx = firstCx + i * pitch;
            scratchRect.set(cx - barW * 0.5f, midY - h * 0.5f, cx + barW * 0.5f, midY + h * 0.5f);
            shaderFillPaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte((0.62f + 0.36f * bell) * eff, 0.98f));
            canvas.drawRoundRect(scratchRect, barW * 0.5f, barW * 0.5f, shaderFillPaint);
            if (h > minBarH * 1.4f) {
                scratchRect.set(cx - barW * 0.28f, midY - h * 0.44f, cx + barW * 0.28f, midY - h * 0.14f);
                RamblerWaveformPrimitives.drawFillRoundRect(canvas, fillPaint, scratchRect, barW * 0.28f, barW * 0.28f,
                        specRgb, (isDark ? 0.52f : 0.36f) * bell * eff, 0.68f);
            }
        }
        shaderFillPaint.setShader(null);
    }

    private void drawShaderRibbonPass(Canvas canvas, float strokeW, float alpha, float maxAlpha) {
        shaderStrokePaint.setStrokeWidth(strokeW);
        shaderStrokePaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte(alpha, maxAlpha));
        canvas.drawPath(wavePath, shaderStrokePaint);
    }

    // -------------------------------------------------------------------------
    // Shared Procedural Brand Animator (Circular Orb Centerpiece + Whole Toolbar Pill Surface)
    // -------------------------------------------------------------------------

    static final class OrbBrandAnimator {
        private final Paint fillPaint = RamblerWaveformPrimitives.newFillPaint();
        private final Paint strokePaint = RamblerWaveformPrimitives.newRoundStrokePaint();
        private final Paint glowPaint = RamblerWaveformPrimitives.newFillPaint();
        private final Paint shaderFillPaint = RamblerWaveformPrimitives.newFillPaint();
        private final Path starPath = new Path(), clipPath = new Path(), wavePath = new Path(), petalPath = new Path();
        private final RectF scratchRect = new RectF();
        private final Matrix shaderMatrix = new Matrix();
        private final float[] baseRgb = new float[3], coreRgb = new float[3], hsvScratch = new float[3];
        private final int[] chord5 = new int[5];

        private final RamblerWaveformPrimitives.GaussianCloudCache cloudCache = new RamblerWaveformPrimitives.GaussianCloudCache();
        private final RamblerWaveformPrimitives.BrandLinearCache linearCache = new RamblerWaveformPrimitives.BrandLinearCache();
        private final RamblerWaveformPrimitives.BeamLinearCache beamCache = new RamblerWaveformPrimitives.BeamLinearCache(0x55, 0xE8);
        private final RamblerWaveformPrimitives.VertLinearCache markGradCache = new RamblerWaveformPrimitives.VertLinearCache(2);
        private RamblerFullAreaWaveformRenderer fullAreaRenderer;

        private float time, phase, envelope = 0.16f, slowEnvelope = 0.16f;

        private RamblerFullAreaWaveformRenderer ensureFullArea() {
            if (fullAreaRenderer == null) {
                fullAreaRenderer = new RamblerFullAreaWaveformRenderer();
            }
            return fullAreaRenderer;
        }

        void reset() {
            time = phase = 0.0f;
            envelope = slowEnvelope = 0.16f;
            if (fullAreaRenderer != null) {
                fullAreaRenderer.reset();
            }
        }

        static int resolveIdleBrandAccentArgb(RamblerWaveformSettings.SettingsSnapshot snap, boolean isDark) {
            if (snap == null) {
                return 0;
            }
            RamblerWaveformPrimitives.BrandSpec spec = RamblerWaveformPrimitives.brandSpecOrNull(
                    RamblerWaveformSettings.resolveEffectiveBrand(snap.getListeningStyle(), snap.getListeningColorValue()));
            return spec == null ? 0 : (isDark ? spec.idleDarkArgb : spec.idleLightArgb);
        }

        private void advanceClock(
                RamblerWaveformSettings.SettingsSnapshot snap, boolean isProcessing,
                float dtSeconds, float level01, boolean reduceMotion) {
            float dt = RamblerWaveformPrimitives.clamp(
                    (Float.isFinite(dtSeconds) && dtSeconds > 0.0f) ? dtSeconds : 0.0f, 0.0f, 0.05f);
            float level = isProcessing ? 0.0f : RamblerWaveformPrimitives.clamp(Float.isFinite(level01) ? level01 : 0.0f, 0.0f, 1.0f);
            float response = snap.getVoiceResponse();
            float targetEnv = isProcessing ? 0.46f : RamblerWaveformPrimitives.clamp(0.16f + level * 0.90f * response, 0.14f, 1.18f);
            if (reduceMotion) {
                envelope = slowEnvelope = targetEnv;
            } else {
                envelope += (targetEnv - envelope) * (1.0f - (float) Math.exp(-(targetEnv > envelope ? 16.0f * response : 5.5f) * dt));
                slowEnvelope += (envelope - slowEnvelope) * (1.0f - (float) Math.exp(-3.2f * dt));
                time = RamblerWaveformPrimitives.wrapPhase(time + dt, 3600.0f);
                phase = RamblerWaveformPrimitives.wrapPhase(
                        phase + dt * (isProcessing ? 2.15f : (1.80f + 3.25f * envelope)), TAU * 64.0f);
            }
        }

        private String resolvePaletteAndAdvance(
                RamblerWaveformSettings.SettingsSnapshot snap, boolean isDark, int themeAccent,
                boolean isProcessing, float dtSeconds, float level01, boolean reduceMotion) {
            String style = isProcessing ? snap.getProcessingStyle() : snap.getListeningStyle();
            String colorValue = isProcessing ? snap.getProcessingColorValue() : snap.getListeningColorValue();
            String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(style, colorValue);
            RamblerWaveformPrimitives.resolveEffectiveSlotPalette(
                    style, colorValue, isDark, themeAccent, isProcessing, baseRgb, coreRgb, hsvScratch);
            RamblerWaveformPrimitives.resolveChord5(effectiveBrand, isDark,
                    HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]),
                    HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]), chord5, hsvScratch);
            advanceClock(snap, isProcessing, dtSeconds, level01, reduceMotion);
            return effectiveBrand;
        }

        boolean drawActiveToolbarSurface(
                Canvas canvas, RectF pillContour, float cornerRadiusPx, float density,
                boolean isDark, int themeAccent, RamblerWaveformSettings.SettingsSnapshot snap,
                int voiceStage, float dtSeconds, float level01, boolean reduceMotion) {
            if (canvas == null || pillContour == null || snap == null || !snap.isFullBarGlowEnabled()) {
                return false;
            }
            float w = pillContour.width(), h = pillContour.height();
            if (!RamblerWaveformPrimitives.isFinitePositive(w) || !RamblerWaveformPrimitives.isFinitePositive(h)
                    || w <= 8.0f || h <= 8.0f
                    || !Float.isFinite(pillContour.left) || !Float.isFinite(pillContour.top)) {
                return false;
            }
            boolean isProcessing = voiceStage == RamblerBorderWaveformRenderer.STAGE_PROCESSING;
            if (!isProcessing && voiceStage != RamblerBorderWaveformRenderer.STAGE_LISTENING) {
                return false;
            }
            String style = isProcessing ? snap.getProcessingStyle() : snap.getListeningStyle();
            if (!isProcessing && RamblerWaveformSettings.LISTENING_STOCK.equals(style)) {
                return false;
            }
            if (RamblerWaveformSettings.isFullAreaStyle(style)) {
                return ensureFullArea().drawToolbarSurface(canvas, pillContour, cornerRadiusPx, density,
                        isDark, themeAccent, snap, voiceStage, dtSeconds, level01, reduceMotion);
            }
            resolvePaletteAndAdvance(snap, isDark, themeAccent, isProcessing, dtSeconds, level01, reduceMotion);
            int baseColor = HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]);
            int coreColor = HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]);

            float safeDensity = (Float.isFinite(density) && density > 0.5f) ? density : 1.0f;
            float glowFactor = Math.min(1.5f, Math.max(0.30f, snap.getGlowIntensity()));
            boolean isVertical = h > w * 1.25f;
            float t = reduceMotion ? 0.45f : time;
            float safeCorner = (Float.isFinite(cornerRadiusPx) && cornerRadiusPx > 0.0f) ? cornerRadiusPx : 0.0f;
            float r = Math.min(safeCorner, Math.min(w, h) * 0.5f);

            int save = canvas.save();
            clipPath.rewind();
            clipPath.addRoundRect(pillContour, r, r, Path.Direction.CW);
            canvas.clipPath(clipPath);
            try {
                float cloudMax = Math.min(isDark ? 0.22f : 0.16f,
                        (isDark ? 0.20f : 0.14f) * glowFactor * (0.72f + 0.30f * slowEnvelope));

                if (RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR.equals(style)) {
                    int deepRgb = chord5[0] & 0xFFFFFF, mainRgb = chord5[1] & 0xFFFFFF, brightRgb = chord5[2] & 0xFFFFFF;
                    for (int c = 0; c < 3; c++) {
                        float u = (c == 0 ? 0.22f : (c == 1 ? 0.52f : 0.80f))
                                + 0.14f * (float) Math.sin(t * (0.65f + c * 0.22f) + c * 1.9f);
                        drawAxisCloud(canvas, pillContour, isVertical, u, 0.50f, 0.34f, 0.95f,
                                c == 0 ? deepRgb : (c == 1 ? mainRgb : brightRgb), cloudMax * (c == 1 ? 1.05f : 0.88f));
                    }
                    // Unified horizontal/vertical liquid wave curtain
                    float minorSpan = isVertical ? w : h;
                    float baseMinor = (isVertical ? pillContour.left : pillContour.top) + minorSpan * 0.54f;
                    float waveAmp = minorSpan * (isProcessing ? 0.12f : (0.12f + 0.22f * envelope));
                    float lPhase = reduceMotion ? 0.8f : (phase * 1.05f);
                    wavePath.rewind();
                    if (isVertical) {
                        wavePath.moveTo(pillContour.right + 1.0f, pillContour.top);
                    } else {
                        wavePath.moveTo(pillContour.left, pillContour.bottom + 1.0f);
                    }
                    for (int i = 0; i < 32; i++) {
                        float u = i / 31.0f;
                        float wave = (0.64f * (float) Math.sin(u * TAU * 1.85f + lPhase)
                                + 0.36f * (float) Math.cos(u * TAU * 3.1f - lPhase * 0.72f)) * waveAmp;
                        if (isVertical) {
                            wavePath.lineTo(baseMinor + wave, pillContour.top + u * h);
                        } else {
                            wavePath.lineTo(pillContour.left + u * w, baseMinor + wave);
                        }
                    }
                    wavePath.lineTo(isVertical ? pillContour.right + 1.0f : pillContour.right, pillContour.bottom + (isVertical ? 0.0f : 1.0f));
                    wavePath.close();
                    fillPaint.setColor((RamblerWaveformPrimitives.toAlphaByte(
                            (isDark ? 0.16f : 0.11f) * (0.75f + 0.30f * envelope), isDark ? 0.20f : 0.14f) << 24) | mainRgb);
                    canvas.drawPath(wavePath, fillPaint);

                    drawToolbarBeamSweep(canvas, pillContour, isVertical, deepRgb, brightRgb,
                            isProcessing ? (isDark ? 0.22f : 0.15f) : (isDark ? 0.13f : 0.09f),
                            isProcessing ? 0.64f : 0.30f, reduceMotion);
                } else if (RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT.equals(style)) {
                    for (int c = 0; c < 3; c++) {
                        float u = (c == 0 ? 0.20f : (c == 1 ? 0.50f : 0.80f))
                                + 0.15f * (float) Math.sin(t * (0.58f + c * 0.19f) + c * 2.1f);
                        drawAxisCloud(canvas, pillContour, isVertical, u, isVertical ? 0.50f : 0.82f, 0.36f, isVertical ? 0.96f : 0.92f,
                                chord5[c == 0 ? 0 : (c == 1 ? 2 : 4)] & 0xFFFFFF, cloudMax);
                    }
                    if (isProcessing) {
                        drawToolbarBeamSweep(canvas, pillContour, isVertical,
                                chord5[2] & 0xFFFFFF, isDark ? 0xEEF4FF : (chord5[1] & 0xFFFFFF),
                                isDark ? 0.24f : 0.16f, 0.48f, reduceMotion);
                    }
                } else if (RamblerWaveformSettings.LISTENING_CLAUDE_SPARK.equals(style)) {
                    cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                            pillContour.centerX(), pillContour.centerY(), w * 0.56f, h * 0.90f, baseColor, cloudMax * 0.86f);
                    drawToolbarBeamSweep(canvas, pillContour, isVertical, baseColor, coreColor,
                            isProcessing ? (isDark ? 0.30f : 0.20f) : (isDark ? 0.18f : 0.12f),
                            isProcessing ? 0.52f : 0.32f, reduceMotion);
                } else if (RamblerWaveformSettings.LISTENING_SIRI_AURA.equals(style)) {
                    for (int c = 0; c < 4; c++) {
                        float u = 0.16f + 0.68f * (0.5f + 0.5f * (float) Math.sin(t * (0.55f + c * 0.16f) + c * 1.57f));
                        drawAxisCloud(canvas, pillContour, isVertical, u, 0.50f, 0.32f, 0.95f, chord5[c] & 0xFFFFFF, cloudMax * 0.95f);
                    }
                } else {
                    drawAxisCloud(canvas, pillContour, isVertical, 0.32f + 0.18f * (float) Math.sin(t * 0.62f),
                            0.50f, 0.38f, 0.92f, chord5[1] & 0xFFFFFF, cloudMax * 0.72f);
                    drawAxisCloud(canvas, pillContour, isVertical, 0.68f - 0.18f * (float) Math.cos(t * 0.50f),
                            0.50f, 0.34f, 0.88f, chord5[2] & 0xFFFFFF, cloudMax * 0.56f);
                    drawToolbarBeamSweep(canvas, pillContour, isVertical,
                            chord5[1] & 0xFFFFFF, isDark ? 0xF8FAFC : coreColor,
                            isProcessing ? (isDark ? 0.28f : 0.18f) : (isDark ? 0.14f : 0.10f),
                            isProcessing ? 0.56f : 0.28f, reduceMotion);
                }

                if (!isVertical) {
                    float inset = Math.min(w * 0.22f, r);
                    RamblerWaveformPrimitives.drawStrokeLine(canvas, strokePaint,
                            pillContour.left + inset, pillContour.top + 1.2f * safeDensity,
                            pillContour.right - inset, pillContour.top + 1.2f * safeDensity,
                            0xFFFFFF, (isDark ? 0.18f : 0.28f) * Math.min(1.2f, glowFactor), 0.34f, 1.0f * safeDensity);
                }
            } finally {
                canvas.restoreToCount(save);
            }
            return true;
        }

        private void drawAxisCloud(
                Canvas canvas, RectF rect, boolean isVertical, float uMajor, float uMinor,
                float rMajorRatio, float rMinorRatio, int rgb, float alpha) {
            float w = rect.width(), h = rect.height();
            float cx = isVertical ? (rect.left + uMinor * w) : (rect.left + uMajor * w);
            float cy = isVertical ? (rect.top + uMajor * h) : (rect.top + uMinor * h);
            float rx = isVertical ? (w * rMinorRatio) : (w * rMajorRatio);
            float ry = isVertical ? (h * rMajorRatio) : (h * rMinorRatio);
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, cy, rx, ry, rgb, alpha);
        }

        private void drawToolbarBeamSweep(
                Canvas canvas, RectF rect, boolean isVertical, int baseRgb, int highlightRgb,
                float strength, float speedHz, boolean reduceMotion) {
            float cycle = reduceMotion ? 0.48f : RamblerWaveformPrimitives.positiveMod(time * speedHz, 1.0f);
            LinearGradient beam = beamCache.get(baseRgb, highlightRgb);
            if (!isVertical) {
                float span = rect.width(), halfW = span * 0.32f, cx = rect.left + (-0.25f + 1.50f * cycle) * span;
                shaderMatrix.setScale(halfW * 2.0f, 1.0f);
                shaderMatrix.postTranslate(cx - halfW, rect.top);
                shaderMatrix.postSkew(-0.28f, 0.0f, cx, rect.centerY());
            } else {
                float span = rect.height(), halfH = span * 0.32f, cy = rect.top + (-0.25f + 1.50f * cycle) * span;
                shaderMatrix.setScale(halfH * 2.0f, 1.0f);
                shaderMatrix.postRotate(90.0f);
                shaderMatrix.postTranslate(rect.centerX(), cy - halfH);
            }
            beam.setLocalMatrix(shaderMatrix);
            shaderFillPaint.setShader(beam);
            shaderFillPaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte(strength, 0.55f));
            canvas.drawRect(rect, shaderFillPaint);
            shaderFillPaint.setShader(null);
        }

        boolean drawActiveOrbCenterpiece(
                Canvas canvas, RectF orbContour, float density, boolean isDark, int themeAccent,
                RamblerWaveformSettings.SettingsSnapshot snap, int voiceStage,
                float dtSeconds, float level01, boolean reduceMotion) {
            if (canvas == null || orbContour == null || snap == null) {
                return false;
            }
            float orbW = orbContour.width(), orbH = orbContour.height();
            if (!RamblerWaveformPrimitives.isFinitePositive(orbW) || !RamblerWaveformPrimitives.isFinitePositive(orbH)
                    || orbW <= 4.0f || orbH <= 4.0f
                    || !Float.isFinite(orbContour.left) || !Float.isFinite(orbContour.top)) {
                return false;
            }
            boolean isProcessing = voiceStage == RamblerBorderWaveformRenderer.STAGE_PROCESSING;
            if (!isProcessing && voiceStage != RamblerBorderWaveformRenderer.STAGE_LISTENING) {
                return false;
            }
            String style = isProcessing ? snap.getProcessingStyle() : snap.getListeningStyle();
            if (RamblerWaveformSettings.isFullAreaStyle(style)) {
                return ensureFullArea().drawOrbCenterpiece(canvas, orbContour, density, isDark, themeAccent,
                        snap, voiceStage, dtSeconds, level01, reduceMotion);
            }
            if (!RamblerWaveformSettings.isBrandStyle(style)) {
                return false;
            }
            String effectiveBrand = resolvePaletteAndAdvance(snap, isDark, themeAccent, isProcessing, dtSeconds, level01, reduceMotion);
            int baseColor = HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]);
            int coreColor = HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]);

            float safeDensity = (Float.isFinite(density) && density > 0.5f) ? density : 1.0f;
            float cx = orbContour.centerX(), cy = orbContour.centerY();
            float orbR = Math.min(orbW, orbH) * 0.5f, emblemCy = cy - orbW * 0.095f, emblemR = orbW * 0.255f;
            float glowScale = snap.getGlowIntensity();

            int save = canvas.save();
            clipPath.rewind();
            clipPath.addCircle(cx, cy, orbR, Path.Direction.CW);
            canvas.clipPath(clipPath);
            try {
                cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, cy, orbR * 1.02f, orbR * 1.02f,
                        baseColor, (isDark ? 0.34f : 0.20f) * (0.78f + 0.30f * slowEnvelope));

                if (RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT.equals(style)) {
                    drawOrbGeminiHero(canvas, cx, cy, emblemCy, orbR, emblemR, isDark, isProcessing, glowScale, reduceMotion);
                } else if (RamblerWaveformSettings.LISTENING_CLAUDE_SPARK.equals(style)) {
                    if (isProcessing) {
                        float breath = reduceMotion ? 0.78f : (0.72f + 0.28f * (float) Math.sin(time * 2.6f));
                        drawClaudeStarburstEmblem(canvas, cx, emblemCy, emblemR * 0.96f, time, breath, reduceMotion,
                                baseColor, coreColor, glowScale, 1.0f, safeDensity,
                                strokePaint, fillPaint, glowPaint, cloudCache, shaderMatrix, scratchRect);
                    } else {
                        drawMiniClawdCompanion(canvas, cx, emblemCy, emblemR * 1.04f, time, envelope, reduceMotion,
                                isDark, baseColor, coreColor, glowScale, 1.0f, safeDensity,
                                scratchRect, fillPaint, glowPaint, cloudCache, shaderMatrix);
                    }
                } else if (RamblerWaveformSettings.LISTENING_SIRI_AURA.equals(style)) {
                    drawOrbSiriHero(canvas, cx, emblemCy, emblemR, isDark, isProcessing, glowScale, reduceMotion);
                } else if (RamblerWaveformSettings.LISTENING_LIQUID_GLASS.equals(style)) {
                    drawOrbLiquidGlassHero(canvas, cx, emblemCy, emblemR, safeDensity, isDark, isProcessing,
                            baseColor, coreColor, effectiveBrand, glowScale, reduceMotion);
                } else {
                    drawOrbPerplexity3DSphere(canvas, cx, emblemCy, emblemR, safeDensity, isDark, isProcessing, glowScale, reduceMotion);
                }
            } finally {
                canvas.restoreToCount(save);
            }
            return true;
        }

        private void drawOrbGeminiHero(
                Canvas canvas, float orbCx, float orbCy, float emblemCy, float orbR, float baseR,
                boolean isDark, boolean isProcessing, float glowScale, boolean reduceMotion) {
            int cBlue = chord5[0] & 0xFFFFFF, cPeri = chord5[1] & 0xFFFFFF, cIris = chord5[2] & 0xFFFFFF, cSky = chord5[4] & 0xFFFFFF;
            float glowFactor = Math.min(1.6f, Math.max(0.25f, glowScale)), t = reduceMotion ? 0.4f : time, drift = orbR * 0.28f;
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                    orbCx + (float) Math.cos(t * 0.95f) * drift, orbCy + (float) Math.sin(t * 0.80f) * drift,
                    orbR * 0.85f, orbR * 0.85f, cBlue, (isDark ? 0.36f : 0.20f) * glowFactor);
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                    orbCx - (float) Math.cos(t * 0.82f) * drift, orbCy - (float) Math.sin(t * 1.05f) * drift,
                    orbR * 0.78f, orbR * 0.78f, cIris, (isDark ? 0.32f : 0.18f) * glowFactor);

            float pulseR = baseR * (isProcessing ? computeGeminiQuarterTurnScale(time, reduceMotion) : (0.84f + 0.28f * envelope));
            float rotDeg = isProcessing ? computeGeminiQuarterTurnDeg(time, reduceMotion)
                    : (reduceMotion ? 0.0f : (7.5f * (float) Math.sin(phase * 0.48f)));
            if (glowScale > 0.01f) {
                cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                        orbCx, emblemCy, pulseR * 1.95f, pulseR * 1.95f, cSky, (isDark ? 0.44f : 0.24f) * glowFactor);
            }
            drawGeminiSparkleMark(canvas, orbCx, emblemCy, pulseR, rotDeg,
                    reduceMotion ? -26.0f : (-26.0f + 18.0f * (float) Math.sin(t * 0.95f)),
                    isDark ? 0xF5F9FF : cPeri, cBlue, cIris, 0xFFFFFF,
                    1.0f, isDark ? (0xB0 / 255.0f) : (0x7A / 255.0f), 1.0f,
                    markGradCache, shaderMatrix, shaderFillPaint, fillPaint, starPath);
        }

        private void drawOrbPerplexity3DSphere(
                Canvas canvas, float cx, float cy, float baseR, float d,
                boolean isDark, boolean isProcessing, float glowScale, boolean reduceMotion) {
            int deepRgb = chord5[0] & 0xFFFFFF, mainRgb = chord5[1] & 0xFFFFFF;
            int brightRgb = chord5[2] & 0xFFFFFF, iceRgb = chord5[3] & 0xFFFFFF;
            float glowFactor = Math.min(1.6f, Math.max(0.25f, glowScale));
            float sphereR = baseR * (isProcessing ? (0.94f + 0.06f * (float) Math.sin(time * 2.8f)) : (0.86f + 0.24f * envelope));

            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, cy, sphereR * 1.85f, sphereR * 1.85f,
                    mainRgb, (isDark ? 0.42f : 0.25f) * glowFactor);
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                    cx - sphereR * 0.22f, cy - sphereR * 0.24f, sphereR * 0.95f, sphereR * 0.95f,
                    iceRgb, (isDark ? 0.24f : 0.16f) * glowFactor);

            float yaw = reduceMotion ? 0.55f : (time * (isProcessing ? 1.85f : (0.72f + 1.05f * envelope)));
            float pitch = reduceMotion ? 0.38f : (0.36f + 0.20f * (float) Math.sin(time * 0.72f));
            float cosY = (float) Math.cos(yaw), sinY = (float) Math.sin(yaw);
            float cosP = (float) Math.cos(pitch), sinP = (float) Math.sin(pitch);

            for (int pass = 0; pass < 2; pass++) {
                boolean frontPass = pass == 1;
                for (int i = 0; i < SPHERE_POINTS; i++) {
                    float x0 = SPHERE_X[i], y0 = SPHERE_Y[i], z0 = SPHERE_Z[i];
                    float harmonic = reduceMotion ? 0.0f
                            : (float) Math.sin(y0 * 3.4f + phase * (isProcessing ? 1.6f : 1.35f) + i * 0.37f);
                    float rMul = 1.0f + (isProcessing ? 0.05f : (0.07f + 0.20f * envelope)) * harmonic;
                    float rx0 = x0 * cosY + z0 * sinY, rz0 = -x0 * sinY + z0 * cosY;
                    float ry = (y0 * cosP - rz0 * sinP) * rMul, rz = (y0 * sinP + rz0 * cosP) * rMul, rx = rx0 * rMul;
                    if ((rz >= 0.0f) != frontPass) {
                        continue;
                    }
                    float persp = 1.85f / (2.45f - rz * 0.65f);
                    float depth01 = RamblerWaveformPrimitives.clamp((rz + 1.0f) * 0.5f, 0.0f, 1.0f);
                    int dotRgb = depth01 > 0.78f ? iceRgb : (depth01 > 0.45f ? brightRgb : (isDark ? mainRgb : deepRgb));
                    RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint,
                            cx + rx * sphereR * persp, cy + ry * sphereR * persp,
                            (0.78f + 1.15f * depth01 * (0.85f + 0.30f * envelope)) * d,
                            dotRgb, 0.24f + 0.74f * depth01 * depth01, 0.98f);
                }
            }

            int rimA = RamblerWaveformPrimitives.toAlphaByte(isDark ? 0.42f : 0.30f, 0.55f);
            if (rimA >= 2) {
                float rimR = sphereR * 0.96f;
                scratchRect.set(cx - rimR, cy - rimR, cx + rimR, cy + rimR);
                strokePaint.setColor((rimA << 24) | iceRgb);
                strokePaint.setStrokeWidth(1.15f * d);
                float arcStart = reduceMotion ? -145.0f
                        : (-150.0f + (isProcessing ? (time * 88.0f) : (16.0f * (float) Math.sin(time * 1.1f))));
                canvas.drawArc(scratchRect, arcStart, 72.0f, false, strokePaint);
            }
        }

        private void drawOrbSiriHero(
                Canvas canvas, float cx, float cy, float baseR,
                boolean isDark, boolean isProcessing, float glowScale, boolean reduceMotion) {
            float t = reduceMotion ? 0.4f : time;
            float r = baseR * (isProcessing ? (0.92f + 0.10f * (float) Math.sin(t * 2.8f)) : (0.84f + 0.30f * envelope));
            float glowFactor = Math.min(1.6f, Math.max(0.25f, glowScale));

            for (int i = 0; i < 3; i++) {
                float ang = (reduceMotion ? 0.0f : (t * (isProcessing ? 1.8f : 1.15f) * (i % 2 == 0 ? 1.0f : -0.82f)))
                        + i * (TAU / 3.0f);
                float off = r * (0.28f + 0.14f * Math.min(1.0f, envelope));
                cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                        cx + (float) Math.cos(ang) * off, cy + (float) Math.sin(ang) * off,
                        r * 1.12f, r * 0.92f, chord5[i] & 0xFFFFFF, (isDark ? 0.56f : 0.36f) * glowFactor);
            }
            for (int p = 0; p < 3; p++) {
                float rot = reduceMotion ? (p * 40.0f) : ((t * (42.0f + p * 18.0f) * (p == 1 ? -1.0f : 1.0f)) + p * 60.0f);
                canvas.save();
                canvas.rotate(rot, cx, cy);
                float rx = r * (0.86f - p * 0.08f), ry = r * (0.58f + p * 0.06f);
                petalPath.rewind();
                petalPath.addOval(cx - rx, cy - ry, cx + rx, cy + ry, Path.Direction.CW);
                fillPaint.setColor((RamblerWaveformPrimitives.toAlphaByte(isDark ? 0.30f : 0.22f, 0.42f) << 24) | (chord5[p] & 0xFFFFFF));
                canvas.drawPath(petalPath, fillPaint);
                canvas.restore();
            }
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, cy, r * 0.68f, r * 0.68f,
                    chord5[4] & 0xFFFFFF, isDark ? 0.78f : 0.52f);
        }

        private void drawOrbLiquidGlassHero(
                Canvas canvas, float cx, float cy, float baseR, float d, boolean isDark, boolean isProcessing,
                int baseColor, int coreColor, String effectiveBrand, float glowScale, boolean reduceMotion) {
            int tintRgb = chord5[1] & 0xFFFFFF, specRgb = isDark ? 0xF8FAFC : coreColor;
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, cy, baseR * 1.48f, baseR * 1.48f,
                    tintRgb, (isDark ? 0.34f : 0.22f) * Math.min(1.6f, Math.max(0.25f, glowScale)));
            strokePaint.setColor((RamblerWaveformPrimitives.toAlphaByte(isDark ? 0.32f : 0.24f, 0.42f) << 24) | specRgb);
            strokePaint.setStrokeWidth(1.05f * d);
            canvas.drawCircle(cx, cy, baseR * 1.02f, strokePaint);

            LinearGradient barGrad = linearCache.get(effectiveBrand, RamblerWaveformPrimitives.GRAD_CUSTOM, baseColor, coreColor);
            shaderMatrix.setScale(Math.max(18.0f, baseR * 1.8f), 1.0f);
            shaderMatrix.postTranslate(cx - baseR * 0.9f, 0.0f);
            barGrad.setLocalMatrix(shaderMatrix);
            shaderFillPaint.setShader(barGrad);
            shaderFillPaint.setAlpha(245);

            float barW = Math.max(2.0f * d, baseR * 0.17f), gap = barW * 1.68f, maxH = baseR * 1.28f, minH = barW * 1.35f;
            for (int i = 0; i < 5; i++) {
                float u = (i - 2) / 2.0f, bell = 1.0f - 0.38f * u * u;
                float amp = isProcessing
                        ? (0.24f + 0.56f * (0.5f + 0.5f * (float) Math.sin(time * 4.6f - i * 0.85f)))
                        : (0.16f + 0.84f * Math.min(1.0f, envelope)
                                * (reduceMotion ? 0.65f : (0.42f + 0.58f * (0.5f + 0.5f * (float) Math.sin(phase * 1.6f + i * 1.15f)))));
                float h = minH + (maxH - minH) * amp * bell, bx = cx + (i - 2) * gap;
                scratchRect.set(bx - barW * 0.5f, cy - h * 0.5f, bx + barW * 0.5f, cy + h * 0.5f);
                canvas.drawRoundRect(scratchRect, barW * 0.5f, barW * 0.5f, shaderFillPaint);
            }
            shaderFillPaint.setShader(null);
        }
    }

    // -------------------------------------------------------------------------
    // Shared Procedural Emblems (Gemini Sparkle, Mini Clawd, 12-Petal Starburst)
    // -------------------------------------------------------------------------

    private static void drawGeminiSparkleMark(
            Canvas canvas, float cx, float cy, float radius, float rotDeg, float gradRotDeg,
            int topRgb, int midRgb, int botRgb, int gleamRgb,
            float mainAlpha, float gleamAlpha, float gleamMaxAlpha,
            RamblerWaveformPrimitives.VertLinearCache gradCache, Matrix matrix,
            Paint shaderFillPaint, Paint fillPaint, Path starPath) {
        LinearGradient markGrad = gradCache.get(0xFF000000 | topRgb, 0xFF000000 | midRgb, 0xFF000000 | botRgb);
        matrix.setScale(1.0f, Math.max(8.0f, radius * 2.2f));
        matrix.postTranslate(cx, cy - radius * 1.1f);
        matrix.postRotate(gradRotDeg, cx, cy);
        markGrad.setLocalMatrix(matrix);
        shaderFillPaint.setShader(markGrad);
        shaderFillPaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte(mainAlpha, 1.0f));

        canvas.save();
        canvas.rotate(rotDeg, cx, cy);
        buildFourPointStarPath(starPath, cx, cy, radius, 0.14f);
        canvas.drawPath(starPath, shaderFillPaint);
        shaderFillPaint.setShader(null);

        int specA = RamblerWaveformPrimitives.toAlphaByte(gleamAlpha, gleamMaxAlpha);
        if (specA >= 2) {
            buildFourPointStarPath(starPath, cx, cy, radius * 0.36f, 0.15f);
            fillPaint.setColor((specA << 24) | gleamRgb);
            canvas.drawPath(starPath, fillPaint);
        }
        canvas.restore();
    }

    static void drawMiniClawdCompanion(
            Canvas canvas, float cx, float cy, float radius, float time, float envelope,
            boolean reduceMotion, boolean isDark, int baseColor, int coreColor,
            float glowScale, float eff, float d, RectF scratchRect,
            Paint fillPaint, Paint glowPaint,
            RamblerWaveformPrimitives.GaussianCloudCache cloudCache, Matrix shaderMatrix) {
        float px = Math.max(1.25f * d, radius * 0.165f);
        float voiceBoost = RamblerWaveformPrimitives.clamp(envelope, 0.0f, 1.15f);
        float bounceY = reduceMotion ? 0.0f : (-(float) Math.abs(Math.sin(time * (4.2f + 3.2f * voiceBoost))) * px * (0.65f + 1.05f * voiceBoost));
        float wUnit = px * (reduceMotion ? 1.0f : (1.0f + 0.06f * (float) Math.sin(time * 7.0f) * voiceBoost));
        float hUnit = px * (reduceMotion ? 1.0f : (1.0f - 0.05f * (float) Math.sin(time * 7.0f) * voiceBoost));
        float bodyCy = cy + bounceY;

        if (glowScale > 0.01f && cloudCache != null) {
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, bodyCy,
                    radius * 1.9f, radius * 1.8f, baseColor,
                    (isDark ? 0.44f : 0.26f) * (0.72f + 0.36f * voiceBoost) * Math.min(1.6f, glowScale) * eff);
        }
        int bodyAlpha = RamblerWaveformPrimitives.toAlphaByte(0.98f * eff, 1.0f);
        if (bodyAlpha < 2) {
            return;
        }
        float bodyL = cx - wUnit * 3.5f, bodyR = cx + wUnit * 3.5f, bodyT = bodyCy - hUnit * 2.5f, bodyB = bodyCy + hUnit * 2.1f;
        float rCorner = Math.max(1.0f, px * 0.42f);

        fillPaint.setColor((bodyAlpha << 24) | baseColor);
        scratchRect.set(bodyL, bodyT, bodyR, bodyB);
        canvas.drawRoundRect(scratchRect, rCorner, rCorner, fillPaint);

        scratchRect.set(bodyL + wUnit * 0.5f, bodyT + hUnit * 0.25f, bodyR - wUnit * 0.5f, bodyT + hUnit * 0.85f);
        RamblerWaveformPrimitives.drawFillRoundRect(canvas, fillPaint, scratchRect, rCorner * 0.5f, rCorner * 0.5f, coreColor, 0.42f * eff, 0.55f);

        float armT = bodyCy - hUnit * 0.65f - (reduceMotion ? 0.0f : (hUnit * 0.85f * Math.min(1.0f, voiceBoost)));
        float armB = armT + hUnit * 1.45f;
        fillPaint.setColor((bodyAlpha << 24) | baseColor);
        scratchRect.set(bodyL - wUnit * 1.35f, armT, bodyL + wUnit * 0.15f, armB);
        canvas.drawRoundRect(scratchRect, rCorner * 0.6f, rCorner * 0.6f, fillPaint);
        scratchRect.set(bodyR - wUnit * 0.15f, armT, bodyR + wUnit * 1.35f, armB);
        canvas.drawRoundRect(scratchRect, rCorner * 0.6f, rCorner * 0.6f, fillPaint);

        float stepWave = reduceMotion ? 0.0f : ((float) Math.sin(time * 9.5f) * hUnit * 0.42f * Math.min(1.0f, voiceBoost));
        for (int i = 0; i < 4; i++) {
            float lx = cx + CLAWD_LEG_OFFSETS[i] * wUnit;
            float legShift = (i % 2 == 0) ? stepWave : -stepWave;
            scratchRect.set(lx - wUnit * 0.45f, bodyB - hUnit * 0.15f, lx + wUnit * 0.45f,
                    bodyB + hUnit * 1.45f + Math.max(-hUnit * 0.35f, legShift));
            canvas.drawRoundRect(scratchRect, rCorner * 0.45f, rCorner * 0.45f, fillPaint);
        }

        boolean blinking = !reduceMotion && RamblerWaveformPrimitives.positiveMod(time, 3.4f) > 3.24f;
        fillPaint.setColor((bodyAlpha << 24) | (isDark ? 0x1A1512 : 0x261B15));
        float eyeY = bodyCy - hUnit * 0.55f, eyeH = blinking ? (hUnit * 0.28f) : (hUnit * 1.15f), eyeW = wUnit * 0.88f;
        scratchRect.set(cx - wUnit * 1.95f, eyeY - eyeH * 0.5f, cx - wUnit * 1.95f + eyeW, eyeY + eyeH * 0.5f);
        canvas.drawRoundRect(scratchRect, rCorner * 0.35f, rCorner * 0.35f, fillPaint);
        scratchRect.set(cx + wUnit * 1.95f - eyeW, eyeY - eyeH * 0.5f, cx + wUnit * 1.95f, eyeY + eyeH * 0.5f);
        canvas.drawRoundRect(scratchRect, rCorner * 0.35f, rCorner * 0.35f, fillPaint);

        if (voiceBoost > 0.22f) {
            RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, cx,
                    bodyT - hUnit * (1.0f + 0.55f * Math.min(1.0f, voiceBoost)),
                    Math.max(1.35f * d, px * 0.52f), coreColor, Math.min(1.0f, (voiceBoost - 0.22f) * 1.4f) * eff, 0.95f);
        }
    }

    static void drawClaudeStarburstEmblem(
            Canvas canvas, float cx, float cy, float baseRadius, float time, float breath,
            boolean reduceMotion, int baseColor, int coreColor, float glowScale, float eff, float d,
            Paint strokePaint, Paint fillPaint, Paint glowPaint,
            RamblerWaveformPrimitives.GaussianCloudCache cloudCache, Matrix shaderMatrix, RectF scratchRect) {
        if (glowScale > 0.01f && cloudCache != null) {
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, cy,
                    baseRadius * 2.0f, baseRadius * 2.0f, baseColor, 0.42f * breath * Math.min(1.6f, glowScale) * eff);
        }
        float rotRad = reduceMotion ? 0.22f : (time * 1.15f), innerR = baseRadius * 0.22f;
        for (int r = 0; r < CLAUDE_PETALS; r++) {
            float angle = rotRad + r * (TAU / CLAUDE_PETALS);
            float wave = reduceMotion ? (r % 2 == 0 ? 1.0f : 0.72f) : (0.64f + 0.36f * (float) Math.sin(time * 3.8f + r * 0.95f));
            float len = baseRadius * (0.72f + 0.34f * wave * breath);
            float cos = (float) Math.cos(angle), sin = (float) Math.sin(angle);
            RamblerWaveformPrimitives.drawStrokeLine(canvas, strokePaint,
                    cx + cos * innerR, cy + sin * innerR, cx + cos * len, cy + sin * len,
                    r % 2 == 0 ? baseColor : coreColor, (0.72f + 0.28f * wave) * eff, 1.0f, (r % 2 == 0 ? 2.15f : 1.55f) * d);
        }
        RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, cx, cy, Math.max(2.0f * d, innerR * 0.95f), coreColor, 0.96f * eff, 1.0f);
    }

    private static float computeGeminiQuarterTurnDeg(float time, boolean reduceMotion) {
        if (reduceMotion) {
            return 0.0f;
        }
        float beat = time * 0.72f, stepIndex = (float) Math.floor(beat);
        float moveT = RamblerWaveformPrimitives.smoothstep(0.0f, 0.62f, beat - stepIndex);
        return RamblerWaveformPrimitives.positiveMod((stepIndex + moveT * moveT * (3.0f - 2.0f * moveT)) * 90.0f, 360.0f);
    }

    private static float computeGeminiQuarterTurnScale(float time, boolean reduceMotion) {
        if (reduceMotion) {
            return 0.96f;
        }
        float moveT = RamblerWaveformPrimitives.smoothstep(0.0f, 0.62f, RamblerWaveformPrimitives.positiveMod(time * 0.72f, 1.0f));
        return 0.90f + 0.14f * (float) Math.sin(moveT * PI);
    }

    static void buildFourPointStarPath(Path out, float cx, float cy, float radius) {
        buildFourPointStarPath(out, cx, cy, radius, 0.14f);
    }

    static void buildFourPointStarPath(Path out, float cx, float cy, float radius, float concavity) {
        out.rewind();
        float r = Math.max(1.0f, radius);
        float c = RamblerWaveformPrimitives.clamp(concavity, 0.08f, 0.34f);
        float tip = r * (0.36f + c * 0.55f), waist = r * c;
        out.moveTo(cx, cy - r);
        out.cubicTo(cx + waist * 0.32f, cy - tip, cx + tip, cy - waist * 0.32f, cx + r, cy);
        out.cubicTo(cx + tip, cy + waist * 0.32f, cx + waist * 0.32f, cy + tip, cx, cy + r);
        out.cubicTo(cx - waist * 0.32f, cy + tip, cx - tip, cy + waist * 0.32f, cx - r, cy);
        out.cubicTo(cx - tip, cy - waist * 0.32f, cx - waist * 0.32f, cy - tip, cx, cy - r);
        out.close();
    }

    static void resolveBrandPalette(String style, boolean isDark, float[] outBaseRgb, float[] outCoreRgb) {
        String brandId = RamblerWaveformSettings.brandIdForStyle(style);
        resolveBrandPaletteById(brandId != null ? brandId : RamblerWaveformSettings.THEME_PACK_GEMINI,
                isDark, false, outBaseRgb, outCoreRgb);
    }

    static void resolveBrandPaletteById(
            String brandId, boolean isDark, boolean isProcessing, float[] outBaseRgb, float[] outCoreRgb) {
        RamblerWaveformPrimitives.BrandSpec spec = RamblerWaveformPrimitives.brandSpecOrGemini(brandId);
        RamblerWaveformPrimitives.unpackRgb24(isDark ? (isProcessing ? spec.darkProc : spec.darkBase) : spec.lightBase, outBaseRgb);
        RamblerWaveformPrimitives.unpackRgb24(isDark ? spec.darkCore : spec.lightCore, outCoreRgb);
    }

    static void resolveChord5(
            String effectiveBrand, boolean isDark, int baseRgb24, int coreRgb24, int[] out5, float[] hsvScratch) {
        RamblerWaveformPrimitives.resolveChord5(effectiveBrand, isDark, baseRgb24, coreRgb24, out5, hsvScratch);
    }
}
