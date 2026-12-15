package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;

/**
 * Zero-allocation API 26+ {@link Canvas} renderer for the {@code particle_stream} Listening style:
 * fixed 56-particle primitive-array stardust stream emitting outward with velocity micro-streaks.
 */
final class RamblerParticleStreamRenderer {
    private static final int MAX_PARTICLES = 56;
    private static final float TAU = RamblerWaveformPrimitives.TAU;

    private final RamblerWaveformPrimitives.HeaderFrame frame = new RamblerWaveformPrimitives.HeaderFrame();
    private final Paint dotPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint streakPaint = RamblerWaveformPrimitives.newRoundStrokePaint();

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

    void reset() {
        seeded = false;
        rngState = 0x5A17C391;
        spinePhase = 0.0f;
        energy = 0.16f;
    }

    boolean draw(
            Canvas canvas, Rect bounds, float rawDensity, float cornerRadiusPx,
            float leadingInsetDp, float trailingInsetDp, float windowFadeDp,
            boolean isDark, int themeAccent, RamblerWaveformSettings.SettingsSnapshot settings,
            float dtSeconds, float level01, float externalOpacity, boolean reduceMotion) {
        if (!frame.prepare(canvas, bounds, rawDensity, cornerRadiusPx, leadingInsetDp, trailingInsetDp,
                windowFadeDp, isDark, themeAccent, settings, dtSeconds, level01, externalOpacity, false, false)) {
            return false;
        }
        float targetEnergy = RamblerWaveformPrimitives.clamp(0.14f + frame.level * 0.92f * frame.response, 0.12f, 1.2f);
        if (reduceMotion) {
            energy = targetEnergy;
        } else {
            float k = 1.0f - (float) Math.exp(-(targetEnergy > energy ? 14.0f * frame.response : 6.0f) * frame.dt);
            energy += (targetEnergy - energy) * k;
            spinePhase = RamblerWaveformPrimitives.wrapPhase(
                    spinePhase + frame.dt * (2.4f + 3.6f * energy), TAU * 64.0f);
        }

        int activeCount = RamblerWaveformPrimitives.clampInt(
                Math.round(MAX_PARTICLES - 24.0f * RamblerWaveformPrimitives.clamp(frame.spacingNorm, 0.0f, 1.0f)),
                28, MAX_PARTICLES);
        float baseDotR = (1.3f + 0.95f * frame.spacingNorm) * frame.density;
        float midX = (frame.startX + frame.endX) * 0.5f;
        float halfSpanX = frame.spanX * 0.5f;
        float maxSpreadY = frame.heightPx * 0.36f;

        if (!seeded) {
            for (int i = 0; i < MAX_PARTICLES; i++) {
                respawnParticle(i, true);
            }
            seeded = true;
        }

        frame.beginClipAndHalo(canvas, cornerRadiusPx, isDark, settings, energy, 1.0f, 0.0f, 1.0f);
        try {
            if (reduceMotion) {
                int count = Math.min(24, activeCount);
                for (int i = 0; i < count; i++) {
                    float u = (i + 0.5f) / count;
                    float xPx = frame.startX + u * frame.spanX;
                    float win = frame.scopeWindowAtPx(xPx, Float.MIN_VALUE);
                    float yOff = (float) Math.sin(u * TAU * 2.0f) * maxSpreadY * 0.55f * energy * win;
                    RamblerWaveformPrimitives.drawFillCircle(
                            canvas, dotPaint, xPx, frame.centerY + yOff,
                            baseDotR * (0.75f + 0.55f * energy), frame.coreColor,
                            (0.40f + 0.50f * energy) * win * frame.effectiveOpacity, 1.0f);
                }
                return true;
            }

            float speedBoost = 0.65f + 1.25f * energy;
            for (int i = 0; i < activeCount; i++) {
                age[i] += frame.dt * (0.85f + 0.55f * energy);
                if (age[i] >= maxAge[i] || Math.abs(px[i]) > 1.05f) {
                    respawnParticle(i, false);
                } else {
                    px[i] += vx[i] * speedBoost * frame.dt;
                    py[i] += vy[i] * frame.dt + 0.18f * (float) Math.sin(spinePhase + seed[i] * TAU) * frame.dt;
                }

                float lifeFrac = RamblerWaveformPrimitives.clamp(age[i] / Math.max(0.1f, maxAge[i]), 0.0f, 1.0f);
                float fade = RamblerWaveformPrimitives.smoothstep(0.0f, 0.14f, lifeFrac)
                        * (1.0f - RamblerWaveformPrimitives.smoothstep(0.62f, 1.0f, lifeFrac));
                float xPx = midX + px[i] * halfSpanX;
                float yPx = frame.centerY + py[i] * maxSpreadY * (0.45f + 0.65f * energy);
                float win = frame.scopeWindowAtPx(xPx, yPx);
                float alpha = fade * win * (0.42f + 0.58f * Math.min(1.0f, energy)) * frame.effectiveOpacity;
                if (alpha <= 0.01f) {
                    continue;
                }

                float r = baseDotR * (0.65f + 0.65f * seed[i] * (0.7f + 0.4f * energy));
                float trailDx = vx[i] * speedBoost * halfSpanX * 0.048f;
                float trailDy = vy[i] * maxSpreadY * 0.048f;
                RamblerWaveformPrimitives.drawStrokeLine(
                        canvas, streakPaint, xPx - trailDx, yPx - trailDy, xPx, yPx,
                        frame.baseColor, alpha * 0.46f, 0.72f, r * 1.15f);
                if (frame.glowScale > 0.01f) {
                    RamblerWaveformPrimitives.drawFillCircle(
                            canvas, frame.glowPaint, xPx, yPx, r * 2.25f, frame.baseColor,
                            alpha * (isDark ? 0.30f : 0.18f) * Math.min(1.6f, frame.glowScale), 0.65f);
                }
                RamblerWaveformPrimitives.drawFillCircle(
                        canvas, dotPaint, xPx, yPx, r,
                        lifeFrac < 0.45f ? frame.coreColor : frame.baseColor, alpha, 1.0f);
            }
        } finally {
            frame.endClip(canvas);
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
