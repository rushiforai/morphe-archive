package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

/**
 * Zero-allocation API 26+ {@link Canvas} renderer for the {@code particle_stream} Listening style:
 * fixed 56-particle primitive-array stardust stream emitting from a vocal center spine outward
 * toward both edges with velocity micro-streaks and incandescent ember dots.
 */
final class RamblerParticleStreamRenderer {
    private static final int MAX_PARTICLES = 56;
    private static final float TAU = HexDotScopeSimulation.TAU;

    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint streakPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clipPath = new Path();
    private final RectF clipRect = new RectF();
    private final float[] clipRadii = new float[8];
    private final float[] baseRgb = new float[3];
    private final float[] coreRgb = new float[3];
    private final float[] hsvScratch = new float[3];
    private final float[] lobeScratch = new float[3];

    // Parallel primitive particle pool (zero per-particle heap objects)
    private final float[] px = new float[MAX_PARTICLES];
    private final float[] py = new float[MAX_PARTICLES];
    private final float[] vx = new float[MAX_PARTICLES];
    private final float[] vy = new float[MAX_PARTICLES];
    private final float[] age = new float[MAX_PARTICLES];
    private final float[] maxAge = new float[MAX_PARTICLES];
    private final float[] seed = new float[MAX_PARTICLES];

    private boolean seeded = false;
    private int rngState = 0x5A17C391;
    private float spinePhase = 0.0f;
    private float energy = 0.16f;

    RamblerParticleStreamRenderer() {
        dotPaint.setStyle(Paint.Style.FILL);
        streakPaint.setStyle(Paint.Style.STROKE);
        streakPaint.setStrokeCap(Paint.Cap.ROUND);
        glowPaint.setStyle(Paint.Style.FILL);
    }

    void reset() {
        seeded = false;
        rngState = 0x5A17C391;
        spinePhase = 0.0f;
        energy = 0.16f;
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
            float level01,
            float externalOpacity,
            boolean reduceMotion) {
        if (canvas == null || bounds == null || settings == null) {
            return false;
        }
        int widthPx = bounds.width();
        int heightPx = bounds.height();
        if (widthPx <= 8 || heightPx <= 8) {
            return false;
        }
        float density = Math.max(1.0f, rawDensity);
        float slotAlpha = HexDotScopeRenderer.resolveSlotColors(
                settings.getListeningColorValue(),
                isDark,
                themeAccent,
                false,
                baseRgb,
                coreRgb,
                hsvScratch);
        float effectiveOpacity = HexDotScopeSimulation.clamp(externalOpacity, 0.0f, 1.0f) * slotAlpha;
        if (effectiveOpacity <= 0.002f) {
            return false;
        }

        float dt = HexDotScopeSimulation.clamp(dtSeconds, 0.0f, 0.05f);
        float level = HexDotScopeSimulation.clamp(level01, 0.0f, 1.0f);
        float response = settings.getVoiceResponse();
        float targetEnergy = HexDotScopeSimulation.clamp(0.14f + level * 0.92f * response, 0.12f, 1.2f);
        if (reduceMotion) {
            energy = targetEnergy;
        } else {
            float k = 1.0f - (float) Math.exp(-(targetEnergy > energy ? 14.0f * response : 6.0f) * dt);
            energy += (targetEnergy - energy) * k;
            spinePhase += dt * (2.4f + 3.6f * energy);
            if (spinePhase > TAU * 64.0f) {
                spinePhase -= TAU * 64.0f;
            }
        }

        float widthDp = widthPx / density;
        float heightDp = heightPx / density;
        float halfW = widthDp * 0.5f;
        float halfH = heightDp * 0.5f;
        float radiusDp = cornerRadiusPx / density;
        float spacingNorm = (settings.getDotSpacingDp() - RamblerWaveformSettings.MIN_DOT_SPACING_DP)
                / (RamblerWaveformSettings.MAX_DOT_SPACING_DP - RamblerWaveformSettings.MIN_DOT_SPACING_DP);
        int activeCount = Math.round(MAX_PARTICLES - 24.0f * HexDotScopeSimulation.clamp(spacingNorm, 0.0f, 1.0f));
        activeCount = Math.max(28, Math.min(MAX_PARTICLES, activeCount));
        float baseDotR = (1.3f + 0.95f * spacingNorm) * density;
        float glowScale = settings.getGlowIntensity();
        int baseColor = HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]);
        int coreColor = HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]);

        float startX = bounds.left + Math.max(0.0f, leadingInsetDp) * density;
        float endX = bounds.right - Math.max(0.0f, trailingInsetDp) * density;
        if (endX <= startX + 8.0f) {
            startX = bounds.left;
            endX = bounds.right;
        }
        float midX = (startX + endX) * 0.5f;
        float halfSpanX = (endX - startX) * 0.5f;
        float centerY = bounds.top + heightPx * 0.5f;
        float maxSpreadY = heightPx * 0.36f;

        if (!seeded) {
            for (int i = 0; i < MAX_PARTICLES; i++) {
                respawnParticle(i, true);
            }
            seeded = true;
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
                        energy, 1.0f, 0.0f, glowScale, effectiveOpacity,
                        baseRgb, coreRgb, lobeScratch, glowPaint);
            }

            if (reduceMotion) {
                // Static calm constellation responding smoothly to instantaneous speech level
                int count = Math.min(24, activeCount);
                for (int i = 0; i < count; i++) {
                    float u = (i + 0.5f) / count;
                    float xPx = startX + u * (endX - startX);
                    float pxDp = (xPx - bounds.left) / density - halfW;
                    float win = HexDotScopeRenderer.scopeWindow(
                            pxDp, 0.0f, halfW, halfH, radiusDp,
                            leadingInsetDp, trailingInsetDp, windowFadeDp);
                    float yOff = (float) Math.sin(u * TAU * 2.0f) * maxSpreadY * 0.55f * energy * win;
                    float r = baseDotR * (0.75f + 0.55f * energy);
                    int a = Math.round(255.0f * HexDotScopeSimulation.clamp((0.40f + 0.50f * energy) * win * effectiveOpacity, 0.0f, 1.0f));
                    if (a >= 2) {
                        dotPaint.setColor((a << 24) | coreColor);
                        canvas.drawCircle(xPx, centerY + yOff, r, dotPaint);
                    }
                }
                return true;
            }

            float speedBoost = 0.65f + 1.25f * energy;
            for (int i = 0; i < activeCount; i++) {
                age[i] += dt * (0.85f + 0.55f * energy);
                if (age[i] >= maxAge[i] || Math.abs(px[i]) > 1.05f) {
                    respawnParticle(i, false);
                } else {
                    px[i] += vx[i] * speedBoost * dt;
                    py[i] += vy[i] * dt + 0.18f * (float) Math.sin(spinePhase + seed[i] * TAU) * dt;
                }

                float lifeFrac = HexDotScopeSimulation.clamp(age[i] / Math.max(0.1f, maxAge[i]), 0.0f, 1.0f);
                float fadeIn = HexDotScopeSimulation.smoothstep(0.0f, 0.14f, lifeFrac);
                float fadeOut = 1.0f - HexDotScopeSimulation.smoothstep(0.62f, 1.0f, lifeFrac);
                float xPx = midX + px[i] * halfSpanX;
                float yPx = centerY + py[i] * maxSpreadY * (0.45f + 0.65f * energy);
                float pxDp = (xPx - bounds.left) / density - halfW;
                float pyDp = (yPx - bounds.top) / density - halfH;
                float win = HexDotScopeRenderer.scopeWindow(
                        pxDp, pyDp, halfW, halfH, radiusDp,
                        leadingInsetDp, trailingInsetDp, windowFadeDp);

                float alpha = fadeIn * fadeOut * win * (0.42f + 0.58f * Math.min(1.0f, energy)) * effectiveOpacity;
                if (alpha <= 0.01f) {
                    continue;
                }

                float r = baseDotR * (0.65f + 0.65f * seed[i] * (0.7f + 0.4f * energy));
                // Velocity micro-streak behind moving ember
                float trailDx = vx[i] * speedBoost * halfSpanX * 0.048f;
                float trailDy = vy[i] * maxSpreadY * 0.048f;
                int sa = Math.round(255.0f * HexDotScopeSimulation.clamp(alpha * 0.46f, 0.0f, 0.72f));
                if (sa >= 2) {
                    streakPaint.setColor((sa << 24) | baseColor);
                    streakPaint.setStrokeWidth(r * 1.15f);
                    canvas.drawLine(xPx - trailDx, yPx - trailDy, xPx, yPx, streakPaint);
                }

                // Soft outer halo
                if (glowScale > 0.01f) {
                    int ga = Math.round(255.0f * HexDotScopeSimulation.clamp(
                            alpha * (isDark ? 0.30f : 0.18f) * Math.min(1.6f, glowScale), 0.0f, 0.65f));
                    if (ga >= 2) {
                        glowPaint.setColor((ga << 24) | baseColor);
                        canvas.drawCircle(xPx, yPx, r * 2.25f, glowPaint);
                    }
                }

                // Incandescent ember core
                int ca = Math.round(255.0f * HexDotScopeSimulation.clamp(alpha, 0.0f, 1.0f));
                if (ca >= 2) {
                    int rgb = lifeFrac < 0.45f ? coreColor : baseColor;
                    dotPaint.setColor((ca << 24) | rgb);
                    canvas.drawCircle(xPx, yPx, r, dotPaint);
                }
            }
        } finally {
            if (clipped) {
                canvas.restoreToCount(saveCount);
            }
        }
        return true;
    }

    private void respawnParticle(int i, boolean staggerAge) {
        float dir = (i & 1) == 0 ? 1.0f : -1.0f;
        float r1 = nextRand01();
        float r2 = nextRand01();
        float r3 = nextRand01();
        px[i] = (r1 - 0.5f) * 0.24f;
        py[i] = (float) Math.sin(spinePhase + r2 * TAU) * 0.32f + (r2 - 0.5f) * 0.48f;
        vx[i] = dir * (0.28f + 0.54f * r3);
        vy[i] = (nextRand01() - 0.5f) * 0.45f;
        maxAge[i] = 0.85f + 0.95f * nextRand01();
        age[i] = staggerAge ? (maxAge[i] * nextRand01()) : 0.0f;
        seed[i] = 0.35f + 0.65f * r2;
    }

    private float nextRand01() {
        rngState = rngState * 1664525 + 1013904223;
        return ((rngState >>> 8) & 0xFFFFFF) / (float) 0x1000000;
    }
}
