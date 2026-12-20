package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

/** Zero-allocation full-bar / Orb / Toolbar renderer for Perplexity, Claude Code, Google Gemini, Siri Aura, and Liquid Glass. */
final class RamblerAiBrandWaveformRenderer {
    private static final float TAU = RamblerWaveformPrimitives.TAU, PI = RamblerWaveformPrimitives.PI;
    private static final int WAVE_POINTS = 56, CLAUDE_PETALS = 12, GLASS_BAR_COUNT = 17, SPHERE_POINTS = 32;

    static final int PERPLEXITY_DEEP_ARGB = 0xFF0A4F5E, PERPLEXITY_CYAN_ARGB = 0xFF1FB8CD, PERPLEXITY_MINT_ARGB = 0xFF5CEEE6, PERPLEXITY_ICE_ARGB = 0xFFECFEFF;
    static final int CLAUDE_TERRA_ARGB = 0xFFD97757, CLAUDE_AMBER_ARGB = 0xFFE8A07A, CLAUDE_CREAM_ARGB = 0xFFFDEBD6, CLAUDE_DEEP_ARGB = 0xFFB85537;
    static final int GEMINI_BLUE = 0xFF4285F4, GEMINI_INDIGO = 0xFF669DF6, GEMINI_VIOLET = 0xFF8B6CE8, GEMINI_ROSE = 0xFFC96B8C, GEMINI_CYAN = 0xFF5EC8F8;
    static final int SIRI_PERIWINKLE_ARGB = 0xFF60A5FA, SIRI_AMETHYST_ARGB = 0xFFA855F7, SIRI_ROSE_ARGB = 0xFFF472B6, SIRI_APRICOT_ARGB = 0xFFFB923C, SIRI_PEARL_ARGB = 0xFFFFF8F1;

    private static final float[] CLAWD_LEG_OFFSETS = {-2.55f, -0.95f, 0.95f, 2.55f};
    private static final float[] SPHERE_X = new float[SPHERE_POINTS], SPHERE_Y = new float[SPHERE_POINTS], SPHERE_Z = new float[SPHERE_POINTS];
    static {
        for (int i = 0; i < SPHERE_POINTS; i++) {
            float y = 1f - (2f * (i + 0.5f)) / SPHERE_POINTS, r = (float) Math.sqrt(Math.max(0f, 1f - y * y)), th = 2.3999632f * i;
            SPHERE_X[i] = (float) Math.cos(th) * r; SPHERE_Y[i] = y; SPHERE_Z[i] = (float) Math.sin(th) * r;
        }
    }

    private final RamblerWaveformPrimitives.HeaderFrame frame = new RamblerWaveformPrimitives.HeaderFrame();
    private final RamblerWaveformPrimitives.WaveformClock clock = new RamblerWaveformPrimitives.WaveformClock(0.14f);
    private final RamblerWaveformPrimitives.GaussianCloudCache cloudCache = new RamblerWaveformPrimitives.GaussianCloudCache();
    private final RamblerWaveformPrimitives.BrandLinearCache brandLinearCache = new RamblerWaveformPrimitives.BrandLinearCache();
    private final RamblerWaveformPrimitives.VertLinearCache vertFillCache = new RamblerWaveformPrimitives.VertLinearCache(4);
    private final RamblerWaveformPrimitives.BeamLinearCache beamCache = new RamblerWaveformPrimitives.BeamLinearCache(0x54, 0xEC);
    private final Paint fillPaint = RamblerWaveformPrimitives.newFillPaint(), strokePaint = RamblerWaveformPrimitives.newRoundStrokePaint(),
            shaderStrokePaint = RamblerWaveformPrimitives.newRoundStrokePaint(), shaderFillPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Path wavePath = new Path(), fillWavePath = new Path(), starPath = new Path();
    private final RectF scratchRect = new RectF();
    private final Matrix shaderMatrix = new Matrix();
    private final float[] hsvAux = new float[3], glassBarLevels = new float[GLASS_BAR_COUNT];
    private final int[] chord5 = new int[5];

    void reset() { clock.reset(0.14f); for (int i = 0; i < GLASS_BAR_COUNT; i++) glassBarLevels[i] = 0f; }

    boolean drawListening(Canvas c, Rect b, float d, float r, float li, float ti, float wf, boolean dark, int acc, RamblerWaveformSettings.SettingsSnapshot s, float dt, float lvl, float op, boolean rm) {
        return drawInternal(c, b, d, r, li, ti, wf, dark, acc, s, false, dt, lvl, op, rm);
    }

    boolean drawProcessing(Canvas c, Rect b, float d, float r, float li, float ti, float wf, boolean dark, int acc, RamblerWaveformSettings.SettingsSnapshot s, float dt, float op, boolean rm) {
        return drawInternal(c, b, d, r, li, ti, wf, dark, acc, s, true, dt, 0f, op, rm);
    }

    private boolean drawInternal(Canvas c, Rect b, float d, float cr, float li, float ti, float wf, boolean dark, int acc,
            RamblerWaveformSettings.SettingsSnapshot snap, boolean isProc, float dt, float lvl, float extOp, boolean rm) {
        if (!frame.prepare(c, b, d, cr, li, ti, wf, dark, acc, snap, dt, lvl, extOp, isProc, true)) return false;
        String style = isProc ? snap.getProcessingStyle() : snap.getListeningStyle();
        String brand = RamblerWaveformSettings.resolveEffectiveBrand(style, isProc ? snap.getProcessingColorValue() : snap.getListeningColorValue());
        clock.step(frame.dt, frame.level, frame.response, isProc, rm, 0.46f, 0.14f, 1.22f, 15.5f, 2.15f, 1.75f, 3.25f);
        RamblerWaveformPrimitives.resolveChord5(brand, dark, frame.baseColor, frame.coreColor, chord5, hsvAux);
        frame.beginClipAndHalo(c, cr, dark, snap, clock.envelope, isProc ? 0f : 1f, isProc ? 1f : 0f, 0.85f);
        try {
            switch (style) {
                case RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR -> drawPerplexityLiquidBar(c, dark, isProc, brand, rm);
                case RamblerWaveformSettings.LISTENING_CLAUDE_SPARK -> drawClaudeCodeStudio(c, dark, isProc, brand, rm);
                case RamblerWaveformSettings.LISTENING_SIRI_AURA -> drawSiriAuraBar(c, dark, isProc, brand, rm);
                case RamblerWaveformSettings.LISTENING_LIQUID_GLASS -> drawLiquidGlassBar(c, dark, isProc, brand, rm);
                default -> drawGeminiVelvetAuroraBar(c, dark, isProc, brand, rm);
            }
        } finally { frame.endClip(c); }
        return true;
    }

    private void drawBarBeam(Canvas c, float cycle, float spanScale, float offStart, float halfWRatio,
            float skewX, float pivotY, int baseRgb, int hiRgb, float str, float maxA) {
        float w = frame.widthPx, bcx = frame.bounds.left + (offStart + spanScale * cycle) * w, hw = w * halfWRatio;
        scratchRect.set(frame.bounds);
        drawBeamSweepRect(c, beamCache, shaderMatrix, shaderFillPaint, scratchRect, false, bcx, hw, skewX, pivotY, baseRgb, hiRgb, str, maxA);
    }

    private static void drawBeamSweepRect(Canvas c, RamblerWaveformPrimitives.BeamLinearCache beamCache, Matrix m, Paint p,
            RectF rect, boolean isVert, float centerPx, float halfSpan, float skewX, float pivotY, int baseRgb, int hiRgb, float str, float maxA) {
        LinearGradient beam = beamCache.get(baseRgb, hiRgb);
        m.setScale(halfSpan * 2f, 1f);
        if (!isVert) { m.postTranslate(centerPx - halfSpan, rect.top); if (skewX != 0f) m.postSkew(skewX, 0f, centerPx, pivotY); }
        else { m.postRotate(90f); m.postTranslate(rect.centerX(), centerPx - halfSpan); }
        beam.setLocalMatrix(m); p.setShader(beam); p.setAlpha(RamblerWaveformPrimitives.toAlphaByte(str, maxA));
        c.drawRect(rect, p); p.setShader(null);
    }

    private void installLinearStroke(String brand, int defKind, float scaleW, float tx) {
        LinearGradient g = brandLinearCache.get(brand, defKind, frame.baseColor, frame.coreColor);
        shaderMatrix.setScale(scaleW, 1f); shaderMatrix.postTranslate(tx, 0f); g.setLocalMatrix(shaderMatrix); shaderStrokePaint.setShader(g);
    }

    private void drawShaderRibbonPass(Canvas c, float sw, float a, float maxA) {
        shaderStrokePaint.setStrokeWidth(sw); shaderStrokePaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte(a, maxA)); c.drawPath(wavePath, shaderStrokePaint);
    }

    private void drawPerplexityLiquidBar(Canvas c, boolean dark, boolean isProc, String brand, boolean rm) {
        Rect b = frame.bounds;
        float w = frame.widthPx, h = frame.heightPx, d = frame.density, midY = b.top + h * 0.54f, gf = Math.min(1.7f, Math.max(0.25f, frame.glowScale)), ds = dark ? 1f : 0.72f, eff = frame.effectiveOpacity;
        int deep = chord5[0] & 0xFFFFFF, main = chord5[1] & 0xFFFFFF, bright = chord5[2] & 0xFFFFFF, ice = chord5[3] & 0xFFFFFF;
        float cloudA = (dark ? 0.34f : 0.22f) * (0.68f + 0.42f * clock.slowEnvelope) * gf * eff, t1 = rm ? 0.4f : clock.time;
        cloudCache.drawCloud(c, frame.glowPaint, shaderMatrix, scratchRect, b.left + w * (0.20f + 0.14f * (float) Math.sin(t1 * 0.72f)), b.bottom - h * 0.18f, w * 0.38f, h * 0.92f, deep, cloudA * 1.05f);
        cloudCache.drawCloud(c, frame.glowPaint, shaderMatrix, scratchRect, b.left + w * (0.52f + 0.18f * (float) Math.cos(t1 * 0.54f * 1.618f)), midY + h * 0.08f, w * 0.34f, h * 0.85f, main, cloudA * 0.95f);
        cloudCache.drawCloud(c, frame.glowPaint, shaderMatrix, scratchRect, b.left + w * (0.82f - 0.14f * (float) Math.sin(t1 * 0.63f * 1.272f)), b.bottom - h * 0.22f, w * 0.32f, h * 0.82f, bright, cloudA * 0.72f);

        installLinearStroke(brand, RamblerWaveformPrimitives.GRAD_PERPLEXITY, Math.max(72f, w * 0.95f), b.left + (rm ? 0f : ((isProc ? clock.time * 92f : clock.phase * 28f) * d)));
        float ampPx = h * (isProc ? 0.12f : (0.11f + 0.27f * clock.envelope));
        for (int lyr = 0; lyr < 3; lyr++) {
            float speed = lyr == 0 ? 0.64f : (lyr == 1 ? -0.88f : 1.18f), lp = rm ? (lyr * 1.3f) : (clock.phase * speed + lyr * 1.618f);
            float baseY = b.top + h * (lyr == 0 ? 0.52f : (lyr == 1 ? 0.58f : 0.63f)), lAmp = ampPx * (lyr == 0 ? 0.55f : (lyr == 1 ? 0.78f : 1f));
            wavePath.rewind(); fillWavePath.rewind();
            for (int i = 0; i < WAVE_POINTS; i++) {
                float u = i / (float) (WAVE_POINTS - 1), x = b.left + u * w, edge = 0.28f + 0.72f * (float) Math.sin(u * PI);
                float swl = 0.58f * (float) Math.sin(u * TAU * (1.35f + lyr * 0.42f) + lp) + 0.28f * (float) Math.cos(u * TAU * (2.65f + lyr * 0.35f) - lp * 0.74f) + 0.14f * (float) Math.sin(u * TAU * 4.2f + lp * 1.32f);
                float y = baseY + swl * lAmp * edge;
                if (i == 0) { wavePath.moveTo(x, y); fillWavePath.moveTo(x, b.bottom + 2f); } else wavePath.lineTo(x, y);
                fillWavePath.lineTo(x, y);
            }
            fillWavePath.lineTo(b.right, b.bottom + 2f); fillWavePath.lineTo(b.left, b.bottom + 2f); fillWavePath.close();
            LinearGradient vf = vertFillCache.get(0xFF000000 | (lyr == 2 ? bright : (lyr == 1 ? main : deep)), 0x6B000000 | deep, 0);
            shaderMatrix.setScale(1f, Math.max(8f, h * 0.72f)); shaderMatrix.postTranslate(0f, baseY - lAmp); vf.setLocalMatrix(shaderMatrix);
            shaderFillPaint.setShader(vf); shaderFillPaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte((lyr == 2 ? 0.44f : (lyr == 1 ? 0.30f : 0.22f)) * (0.72f + 0.36f * clock.slowEnvelope) * ds * eff, 0.62f));
            c.drawPath(fillWavePath, shaderFillPaint); shaderFillPaint.setShader(null); shaderFillPaint.setAlpha(255);
            if (lyr >= 1) {
                if (frame.glowScale > 0.01f) drawShaderRibbonPass(c, (lyr == 2 ? 6.2f : 4.2f) * d, (lyr == 2 ? 0.24f : 0.14f) * gf * ds * eff, 0.55f);
                drawShaderRibbonPass(c, (lyr == 2 ? 2.0f : 1.25f) * d, (lyr == 2 ? 0.90f : 0.46f) * eff, 0.98f);
                if (lyr == 2) RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, wavePath, ice, (dark ? 0.76f : 0.56f) * eff, 0.92f, 0.95f * d);
            }
        }
        if (isProc || !rm) drawBarBeam(c, rm ? 0.5f : RamblerWaveformPrimitives.positiveMod(clock.time * (isProc ? 0.62f : 0.26f), 1f), 1.48f, -0.24f, isProc ? 0.30f : 0.24f, -0.28f, midY, main, ice, (isProc ? (dark ? 0.44f : 0.30f) : (dark ? 0.16f : 0.11f) * (0.65f + 0.55f * clock.envelope)) * eff, 0.65f);
        if (!isProc) {
            float span = Math.max(24f, frame.spanX);
            for (int n = 0; n < 11; n++) {
                float u = (n + 0.5f) / 11f, edge = (float) Math.sin(u * PI), lp = rm ? (n * 0.6f) : (clock.phase * 1.18f + 3.236f);
                float swl = 0.58f * (float) Math.sin(u * TAU * 2.19f + lp) + 0.28f * (float) Math.cos(u * TAU * 3.35f - lp * 0.74f), pulse = rm ? 0.75f : (0.45f + 0.55f * (float) Math.sin(clock.time * 4.4f + n * 1.37f));
                RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, frame.startX + u * span, b.top + h * 0.63f + swl * ampPx * (0.28f + 0.72f * edge), (1.1f + 1.05f * pulse * Math.min(1f, clock.envelope)) * d, ice, (0.42f + 0.46f * pulse) * edge * eff, 0.92f);
            }
        }
    }

    private void drawGeminiVelvetAuroraBar(Canvas c, boolean dark, boolean isProc, String brand, boolean rm) {
        Rect b = frame.bounds;
        float w = frame.widthPx, h = frame.heightPx, d = frame.density, eff = frame.effectiveOpacity, midX = (frame.startX + frame.endX) * 0.5f, midY = frame.centerY;
        float gf = Math.min(1.7f, Math.max(0.25f, frame.glowScale)), ds = dark ? 1f : 0.72f, t = rm ? 0.5f : clock.time;
        int cBlue = chord5[0] & 0xFFFFFF, cPeri = chord5[1] & 0xFFFFFF, cIris = chord5[2] & 0xFFFFFF, cOrchid = chord5[3] & 0xFFFFFF, cSky = chord5[4] & 0xFFFFFF;
        float meshA = (dark ? 0.34f : 0.22f) * (0.72f + 0.38f * clock.slowEnvelope) * gf * eff;
        cloudCache.drawCloud(c, frame.glowPaint, shaderMatrix, scratchRect, b.left + w * (0.22f + 0.14f * (float) Math.sin(t * 0.62f)), b.bottom - h * 0.08f, w * 0.36f, h * (0.86f + 0.20f * clock.slowEnvelope), cBlue, meshA * 1.05f);
        cloudCache.drawCloud(c, frame.glowPaint, shaderMatrix, scratchRect, b.left + w * (0.50f + 0.16f * (float) Math.cos(t * 0.48f * 1.618f)), b.bottom - h * 0.14f, w * 0.34f, h * (0.90f + 0.22f * clock.slowEnvelope), cIris, meshA * 0.92f);
        cloudCache.drawCloud(c, frame.glowPaint, shaderMatrix, scratchRect, b.left + w * (0.78f - 0.14f * (float) Math.sin(t * 0.55f * 1.272f)), b.bottom - h * 0.10f, w * 0.32f, h * (0.82f + 0.18f * clock.slowEnvelope), cSky, meshA * 0.80f);
        cloudCache.drawCloud(c, frame.glowPaint, shaderMatrix, scratchRect, b.left + w * (0.50f - 0.24f * (float) Math.sin(t * 0.41f)), b.bottom + h * 0.04f, w * 0.26f, h * 0.68f, cOrchid, meshA * 0.46f);

        installLinearStroke(brand, RamblerWaveformPrimitives.GRAD_GEMINI, Math.max(72f, frame.spanX * 1.05f), frame.startX + (rm ? 0f : ((isProc ? clock.time * 82f : clock.phase * 22f) * d)));
        float ampPx = h * (isProc ? 0.11f : (0.08f + 0.20f * clock.envelope));
        for (int lyr = 0; lyr < 2; lyr++) {
            float lp = rm ? (lyr * 1.2f) : (lyr == 0 ? clock.phase * 0.92f : -clock.phase * 0.68f + 1.57f), lAmp = lyr == 0 ? ampPx : ampPx * 0.54f;
            wavePath.rewind();
            for (int i = 0; i < WAVE_POINTS; i++) {
                float u = i / (float) (WAVE_POINTS - 1), xPx = frame.startX + u * frame.spanX, dist = Math.abs(u - 0.5f) * 2f;
                float cradle = (0.24f + 0.76f * RamblerWaveformPrimitives.smoothstep(0.06f, 0.28f, dist)) * (float) Math.exp(-dist * dist * 1.45f) * frame.scopeWindowAtPx(xPx, Float.MIN_VALUE);
                float y = midY + (0.68f * (float) Math.sin(u * TAU * 1.45f + lp) + 0.32f * (float) Math.cos(u * TAU * 2.45f - lp * 0.62f)) * lAmp * cradle;
                if (i == 0) wavePath.moveTo(xPx, y); else wavePath.lineTo(xPx, y);
            }
            if (lyr == 0) {
                if (frame.glowScale > 0.01f) { drawShaderRibbonPass(c, 10.5f * d, 0.09f * gf * ds * eff, 0.24f); drawShaderRibbonPass(c, 6f * d, 0.20f * gf * ds * eff, 0.48f); drawShaderRibbonPass(c, 3.4f * d, 0.42f * gf * ds * eff, 0.72f); }
                drawShaderRibbonPass(c, 1.85f * d, 0.92f * eff, 0.98f);
                RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, wavePath, dark ? 0xF4F8FF : frame.coreColor, (dark ? 0.72f : 0.45f) * eff, 0.85f, 0.85f * d);
            } else drawShaderRibbonPass(c, 1.25f * d, 0.42f * eff, 0.62f);
        }
        if (isProc && !rm) drawBarBeam(c, RamblerWaveformPrimitives.positiveMod(clock.time * 0.48f, 1f), 1.40f, -0.20f, 0.32f, -0.22f, midY, cIris, dark ? 0xF0F6FF : cPeri, (dark ? 0.24f : 0.16f) * eff, 0.42f);
        float heroR = Math.min(h * 0.30f, 13.5f * d) * (isProc ? computeGeminiQuarterTurnScale(clock.time, rm) : (0.82f + 0.28f * clock.envelope));
        float rotDeg = isProc ? computeGeminiQuarterTurnDeg(clock.time, rm) : (rm ? 0f : 7.5f * (float) Math.sin(clock.phase * 0.45f));
        if (frame.glowScale > 0.01f) cloudCache.drawCloud(c, frame.glowPaint, shaderMatrix, scratchRect, midX, midY, heroR * 2.4f, heroR * 2.1f, cPeri, (dark ? 0.46f : 0.26f) * gf * eff);
        drawGeminiSparkleMark(c, midX, midY, heroR, rotDeg, rm ? -28f : (-28f + 16f * (float) Math.sin(clock.time * 0.9f)),
                dark ? 0xF2F7FF : cPeri, cBlue, cIris, dark ? 0xFFFFFF : frame.coreColor, 0.98f * eff, (dark ? 0.64f : 0.44f) * eff, 0.80f, vertFillCache, shaderMatrix, shaderFillPaint, fillPaint, starPath);
    }

    private void drawClaudeCodeStudio(Canvas c, boolean dark, boolean isProc, String brand, boolean rm) {
        float w = frame.widthPx, h = frame.heightPx, d = frame.density, eff = frame.effectiveOpacity, midX = (frame.startX + frame.endX) * 0.5f, midY = frame.centerY, gf = Math.min(1.7f, Math.max(0.25f, frame.glowScale));
        if (frame.glowScale > 0.01f) cloudCache.drawCloud(c, frame.glowPaint, shaderMatrix, scratchRect, midX, midY, w * 0.42f, h * 0.90f, frame.baseColor, (dark ? 0.24f : 0.14f) * (0.72f + 0.35f * clock.slowEnvelope) * gf * eff);
        installLinearStroke(brand, RamblerWaveformPrimitives.GRAD_CLAUDE, Math.max(64f, frame.spanX * 0.75f), frame.startX + (rm ? 0f : (clock.time * 92f * d)));
        float ampPx = h * (isProc ? 0.15f : (0.11f + 0.23f * clock.envelope)), breath = rm ? 0.72f : (isProc ? (0.68f + 0.32f * (float) Math.sin(clock.time * 2.4f)) : 1f);
        for (int st = 0; st < 2; st++) {
            float sign = st == 0 ? 1f : -1f, sp = rm ? (st * 1.15f) : (st == 0 ? clock.phase * 1.02f : -clock.phase * 0.76f + 0.95f);
            wavePath.rewind();
            for (int i = 0; i < WAVE_POINTS; i++) {
                float u = i / (float) (WAVE_POINTS - 1), xPx = frame.startX + u * frame.spanX, dist = Math.abs(u - 0.5f) * 2f;
                float cradle = RamblerWaveformPrimitives.smoothstep(0.08f, 0.25f, dist) * (float) Math.exp(-dist * dist * 1.80f) * frame.scopeWindowAtPx(xPx, Float.MIN_VALUE);
                float y = midY + sign * (0.64f * (float) Math.sin(u * TAU * 1.85f + sp) + 0.36f * (float) Math.cos(u * TAU * 3.1f - sp * 0.65f)) * ampPx * breath * cradle;
                if (i == 0) wavePath.moveTo(xPx, y); else wavePath.lineTo(xPx, y);
            }
            if (st == 0 && frame.glowScale > 0.01f) { drawShaderRibbonPass(c, 7.2f * d, (dark ? 0.14f : 0.09f) * gf * eff, 0.34f); drawShaderRibbonPass(c, 4f * d, (dark ? 0.30f : 0.18f) * gf * eff, 0.64f); }
            drawShaderRibbonPass(c, (st == 0 ? 2.15f : 1.40f) * d, (st == 0 ? 0.92f : 0.52f) * eff, 1f);
        }
        float cr = Math.min(h * 0.36f, 16.5f * d);
        if (isProc) drawClaudeStarburstEmblem(c, midX, midY, cr, clock.time, breath, rm, frame.baseColor, frame.coreColor, frame.glowScale, eff, d, strokePaint, fillPaint, frame.glowPaint, cloudCache, shaderMatrix, scratchRect);
        else drawMiniClawdCompanion(c, midX, midY, cr * 1.06f, clock.time, clock.envelope, rm, dark, frame.baseColor, frame.coreColor, frame.glowScale, eff, d, scratchRect, fillPaint, frame.glowPaint, cloudCache, shaderMatrix);
    }

    private void drawSiriAuraBar(Canvas c, boolean dark, boolean isProc, String brand, boolean rm) {
        Rect b = frame.bounds; float w = frame.widthPx, h = frame.heightPx, d = frame.density, eff = frame.effectiveOpacity, midY = frame.centerY;
        float gf = Math.min(1.7f, Math.max(0.25f, frame.glowScale)), ds = dark ? 1f : 0.72f, t = rm ? 0.4f : (isProc ? clock.time * 1.25f : clock.time);
        float swell = isProc ? 0.85f : (0.68f + 0.46f * clock.envelope), ca = (dark ? 0.36f : 0.24f) * swell * gf * eff;
        for (int k = 0; k < 4; k++) {
            float f = 0.55f + k * 0.17f;
            cloudCache.drawCloud(c, frame.glowPaint, shaderMatrix, scratchRect, b.left + w * (0.18f + 0.64f * (0.5f + 0.5f * (float) Math.sin(t * f + k * 1.57f))),
                    midY + h * 0.20f * (float) Math.cos(t * f * 1.32f + k * 2.09f), w * (0.28f + 0.06f * (float) Math.sin(t * 0.9f + k)), h * (0.76f + 0.22f * clock.slowEnvelope), chord5[k] & 0xFFFFFF, ca);
        }
        installLinearStroke(brand, RamblerWaveformPrimitives.GRAD_SIRI, Math.max(72f, w * 0.92f), b.left + (rm ? 0f : ((isProc ? clock.time * 105f : clock.phase * 26f) * d)));
        float ampPx = h * (isProc ? 0.10f : (0.09f + 0.22f * clock.envelope)), lp = rm ? 0.5f : (clock.phase * 0.95f); wavePath.rewind();
        for (int i = 0; i < WAVE_POINTS; i++) {
            float u = i / (float) (WAVE_POINTS - 1), y = midY + (0.60f * (float) Math.sin(u * TAU * 1.5f + lp) + 0.40f * (float) Math.cos(u * TAU * 2.618f - lp * 0.68f)) * ampPx * (float) Math.sin(u * PI);
            if (i == 0) wavePath.moveTo(b.left + u * w, y); else wavePath.lineTo(b.left + u * w, y);
        }
        if (frame.glowScale > 0.01f) { drawShaderRibbonPass(c, 9f * d, 0.14f * gf * ds * eff, 0.32f); drawShaderRibbonPass(c, 4.5f * d, 0.32f * gf * ds * eff, 0.62f); }
        drawShaderRibbonPass(c, 1.8f * d, 0.90f * eff, 0.98f);
        RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, wavePath, dark ? (chord5[4] & 0xFFFFFF) : frame.coreColor, (dark ? 0.72f : 0.48f) * eff, 0.88f, 0.95f * d);
        float insY = 1.8f * d, rimA = (dark ? 0.44f : 0.28f) * swell * eff;
        for (int pass = 0; pass < 2; pass++) {
            shaderStrokePaint.setStrokeWidth((pass == 0 ? 3.2f : 1.3f) * d);
            shaderStrokePaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte(pass == 0 ? rimA * 0.5f : rimA, pass == 0 ? 0.42f : 0.78f));
            c.drawLine(frame.startX, b.top + insY, frame.endX, b.top + insY, shaderStrokePaint);
            c.drawLine(frame.startX, b.bottom - insY, frame.endX, b.bottom - insY, shaderStrokePaint);
        }
    }

    private void drawLiquidGlassBar(Canvas c, boolean dark, boolean isProc, String brand, boolean rm) {
        Rect b = frame.bounds; float w = frame.widthPx, h = frame.heightPx, d = frame.density, eff = frame.effectiveOpacity, midX = (frame.startX + frame.endX) * 0.5f, midY = frame.centerY;
        float gf = Math.min(1.7f, Math.max(0.25f, frame.glowScale)), t = rm ? 0.4f : clock.time;
        int tint = chord5[1] & 0xFFFFFF, acc = chord5[2] & 0xFFFFFF, spec = dark ? 0xF8FAFC : frame.coreColor;
        cloudCache.drawCloud(c, frame.glowPaint, shaderMatrix, scratchRect, b.left + w * (0.34f + 0.18f * (float) Math.sin(t * 0.65f)), midY, w * 0.44f, h * 0.90f, tint, (dark ? 0.24f : 0.16f) * (0.70f + 0.35f * clock.slowEnvelope) * gf * eff);
        cloudCache.drawCloud(c, frame.glowPaint, shaderMatrix, scratchRect, b.left + w * (0.68f - 0.16f * (float) Math.cos(t * 0.52f)), midY, w * 0.36f, h * 0.80f, acc, (dark ? 0.18f : 0.12f) * gf * eff);
        drawBarBeam(c, rm ? 0.45f : RamblerWaveformPrimitives.positiveMod(clock.time * (isProc ? 0.65f : 0.28f), 1f), 1.44f, -0.22f, isProc ? 0.28f : 0.22f, -0.34f, midY, tint, spec, (isProc ? (dark ? 0.38f : 0.26f) : (dark ? 0.18f : 0.13f)) * eff, 0.56f);
        float maxH = h * 0.56f, minH = Math.max(3.4f * d, h * 0.11f), barW = 2.5f * d, pitch = Math.min(8.2f * d, Math.max(4.8f * d, frame.spanX * 0.56f / GLASS_BAR_COUNT)), totalW = (GLASS_BAR_COUNT - 1) * pitch, firstCx = midX - totalW * 0.5f;
        LinearGradient grad = brandLinearCache.get(brand, RamblerWaveformPrimitives.GRAD_CUSTOM, frame.baseColor, frame.coreColor);
        shaderMatrix.setScale(Math.max(48f, totalW * 1.1f), 1f); shaderMatrix.postTranslate(firstCx - (rm ? 0f : clock.time * 36f * d), 0f); grad.setLocalMatrix(shaderMatrix); shaderFillPaint.setShader(grad);
        float smoothK = rm ? 1f : (1f - (float) Math.exp(-14f * Math.max(frame.dt, 0.008f)));
        for (int i = 0; i < GLASS_BAR_COUNT; i++) {
            float u = (i / (float) (GLASS_BAR_COUNT - 1)) * 2f - 1f, bell = (float) Math.exp(-u * u * 2.25f);
            float target = isProc ? ((0.16f + 0.52f * (0.5f + 0.5f * (float) Math.sin(clock.time * 4.4f - Math.abs(u) * 5.2f))) * (0.42f + 0.58f * bell))
                    : ((0.10f + 0.90f * Math.min(1f, clock.envelope) * (0.55f + 0.45f * (float) Math.sin(clock.phase * 1.45f + i * 0.83f) * (float) Math.cos(clock.phase * 0.72f - i * 0.47f))) * (0.28f + 0.72f * bell));
            glassBarLevels[i] += (target - glassBarLevels[i]) * smoothK;
            float bh = minH + (maxH - minH) * RamblerWaveformPrimitives.clamp(glassBarLevels[i], 0f, 1f), cx = firstCx + i * pitch;
            scratchRect.set(cx - barW * 0.5f, midY - bh * 0.5f, cx + barW * 0.5f, midY + bh * 0.5f);
            shaderFillPaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte((0.62f + 0.36f * bell) * eff, 0.98f)); c.drawRoundRect(scratchRect, barW * 0.5f, barW * 0.5f, shaderFillPaint);
            if (bh > minH * 1.4f) { scratchRect.set(cx - barW * 0.28f, midY - bh * 0.44f, cx + barW * 0.28f, midY - bh * 0.14f); RamblerWaveformPrimitives.drawFillRoundRect(c, fillPaint, scratchRect, barW * 0.28f, barW * 0.28f, spec, (dark ? 0.52f : 0.36f) * bell * eff, 0.68f); }
        }
        shaderFillPaint.setShader(null);
    }

    static final class OrbBrandAnimator {
        private final Paint fillPaint = RamblerWaveformPrimitives.newFillPaint(), strokePaint = RamblerWaveformPrimitives.newRoundStrokePaint(),
                glowPaint = RamblerWaveformPrimitives.newFillPaint(), shaderFillPaint = RamblerWaveformPrimitives.newFillPaint();
        private final Path starPath = new Path(), clipPath = new Path(), wavePath = new Path(), petalPath = new Path();
        private final RectF scratchRect = new RectF();
        private final Matrix shaderMatrix = new Matrix();
        private final float[] baseRgb = new float[3], coreRgb = new float[3], hsvScratch = new float[3];
        private final int[] chord5 = new int[5];
        private final RamblerWaveformPrimitives.WaveformClock clock = new RamblerWaveformPrimitives.WaveformClock(0.16f);
        private final RamblerWaveformPrimitives.GaussianCloudCache cloudCache = new RamblerWaveformPrimitives.GaussianCloudCache();
        private final RamblerWaveformPrimitives.BrandLinearCache linearCache = new RamblerWaveformPrimitives.BrandLinearCache();
        private final RamblerWaveformPrimitives.BeamLinearCache beamCache = new RamblerWaveformPrimitives.BeamLinearCache(0x55, 0xE8);
        private final RamblerWaveformPrimitives.VertLinearCache markGradCache = new RamblerWaveformPrimitives.VertLinearCache(2);
        private RamblerFullAreaWaveformRenderer fullAreaRenderer;

        private RamblerFullAreaWaveformRenderer ensureFullArea() { return fullAreaRenderer != null ? fullAreaRenderer : (fullAreaRenderer = new RamblerFullAreaWaveformRenderer()); }
        void reset() { clock.reset(0.16f); if (fullAreaRenderer != null) fullAreaRenderer.reset(); }
        static int resolveIdleBrandAccentArgb(RamblerWaveformSettings.SettingsSnapshot snap, boolean isDark) {
            RamblerWaveformPrimitives.BrandSpec spec = snap == null ? null : RamblerWaveformPrimitives.brandSpecOrNull(RamblerWaveformSettings.resolveEffectiveBrand(snap.getListeningStyle(), snap.getListeningColorValue()));
            return spec == null ? 0 : (isDark ? spec.idleDarkArgb : spec.idleLightArgb);
        }

        private String resolvePaletteAndAdvance(RamblerWaveformSettings.SettingsSnapshot snap, boolean dark, int acc, boolean isProc, float dt, float lvl, boolean rm) {
            String style = isProc ? snap.getProcessingStyle() : snap.getListeningStyle(), color = isProc ? snap.getProcessingColorValue() : snap.getListeningColorValue();
            String brand = RamblerWaveformSettings.resolveEffectiveBrand(style, color);
            RamblerWaveformPrimitives.resolveEffectiveSlotPalette(style, color, dark, acc, isProc, baseRgb, coreRgb, hsvScratch);
            RamblerWaveformPrimitives.resolveChord5(brand, dark, HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]), HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]), chord5, hsvScratch);
            clock.step(dt, lvl, snap.getVoiceResponse(), isProc, rm, 0.46f, 0.16f, 1.18f, 16f, 2.15f, 1.80f, 3.25f);
            return brand;
        }

        private static boolean isValidRectAndStage(Canvas c, RectF r, RamblerWaveformSettings.SettingsSnapshot snap, float minSz, int stage) {
            return c != null && r != null && snap != null && RamblerWaveformPrimitives.isFinitePositive(r.width()) && RamblerWaveformPrimitives.isFinitePositive(r.height())
                    && r.width() > minSz && r.height() > minSz && Float.isFinite(r.left) && Float.isFinite(r.top)
                    && (stage == RamblerBorderWaveformRenderer.STAGE_PROCESSING || stage == RamblerBorderWaveformRenderer.STAGE_LISTENING);
        }

        boolean drawActiveToolbarSurface(Canvas c, RectF rect, float cr, float d, boolean dark, int acc, RamblerWaveformSettings.SettingsSnapshot snap, int stage, float dt, float lvl, boolean rm) {
            if (!isValidRectAndStage(c, rect, snap, 8f, stage) || !snap.isFullBarGlowEnabled()) return false;
            boolean isProc = stage == RamblerBorderWaveformRenderer.STAGE_PROCESSING; String style = isProc ? snap.getProcessingStyle() : snap.getListeningStyle();
            if (!isProc && RamblerWaveformSettings.LISTENING_STOCK.equals(style)) return false;
            if (RamblerWaveformSettings.isFullAreaStyle(style)) return ensureFullArea().drawToolbarSurface(c, rect, cr, d, dark, acc, snap, stage, dt, lvl, rm);
            resolvePaletteAndAdvance(snap, dark, acc, isProc, dt, lvl, rm);
            int baseColor = HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]), coreColor = HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]);
            float w = rect.width(), h = rect.height(), safeD = (Float.isFinite(d) && d > 0.5f) ? d : 1f, gf = Math.min(1.5f, Math.max(0.30f, snap.getGlowIntensity()));
            boolean isVert = h > w * 1.25f; float t = rm ? 0.45f : clock.time, rad = Math.min(Math.max(0f, cr), Math.min(w, h) * 0.5f);
            int save = c.save(); clipPath.rewind(); clipPath.addRoundRect(rect, rad, rad, Path.Direction.CW); c.clipPath(clipPath);
            try {
                float cloudMax = Math.min(dark ? 0.22f : 0.16f, (dark ? 0.20f : 0.14f) * gf * (0.72f + 0.30f * clock.slowEnvelope));
                switch (style) {
                    case RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR -> {
                        int deep = chord5[0] & 0xFFFFFF, main = chord5[1] & 0xFFFFFF, bright = chord5[2] & 0xFFFFFF;
                        for (int k = 0; k < 3; k++) drawAxisCloud(c, rect, isVert, (k == 0 ? 0.22f : (k == 1 ? 0.52f : 0.80f)) + 0.14f * (float) Math.sin(t * (0.65f + k * 0.22f) + k * 1.9f), 0.50f, 0.34f, 0.95f, k == 0 ? deep : (k == 1 ? main : bright), cloudMax * (k == 1 ? 1.05f : 0.88f));
                        float minorSpan = isVert ? w : h, baseMinor = (isVert ? rect.left : rect.top) + minorSpan * 0.54f, wAmp = minorSpan * (isProc ? 0.12f : (0.12f + 0.22f * clock.envelope)), lp = rm ? 0.8f : (clock.phase * 1.05f);
                        wavePath.rewind(); wavePath.moveTo(isVert ? rect.right + 1f : rect.left, isVert ? rect.top : rect.bottom + 1f);
                        for (int i = 0; i < 32; i++) { float u = i / 31f, wv = (0.64f * (float) Math.sin(u * TAU * 1.85f + lp) + 0.36f * (float) Math.cos(u * TAU * 3.1f - lp * 0.72f)) * wAmp; if (isVert) wavePath.lineTo(baseMinor + wv, rect.top + u * h); else wavePath.lineTo(rect.left + u * w, baseMinor + wv); }
                        wavePath.lineTo(isVert ? rect.right + 1f : rect.right, rect.bottom + (isVert ? 0f : 1f)); wavePath.close();
                        fillPaint.setColor((RamblerWaveformPrimitives.toAlphaByte((dark ? 0.16f : 0.11f) * (0.75f + 0.30f * clock.envelope), dark ? 0.20f : 0.14f) << 24) | main); c.drawPath(wavePath, fillPaint);
                        drawTbBeam(c, rect, isVert, deep, bright, isProc ? (dark ? 0.22f : 0.15f) : (dark ? 0.13f : 0.09f), isProc ? 0.64f : 0.30f, rm);
                    }
                    case RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT -> {
                        for (int k = 0; k < 3; k++) drawAxisCloud(c, rect, isVert, (k == 0 ? 0.20f : (k == 1 ? 0.50f : 0.80f)) + 0.15f * (float) Math.sin(t * (0.58f + k * 0.19f) + k * 2.1f), isVert ? 0.50f : 0.82f, 0.36f, isVert ? 0.96f : 0.92f, chord5[k == 0 ? 0 : (k == 1 ? 2 : 4)] & 0xFFFFFF, cloudMax);
                        if (isProc) drawTbBeam(c, rect, isVert, chord5[2] & 0xFFFFFF, dark ? 0xEEF4FF : (chord5[1] & 0xFFFFFF), dark ? 0.24f : 0.16f, 0.48f, rm);
                    }
                    case RamblerWaveformSettings.LISTENING_CLAUDE_SPARK -> {
                        cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, rect.centerX(), rect.centerY(), w * 0.56f, h * 0.90f, baseColor, cloudMax * 0.86f);
                        drawTbBeam(c, rect, isVert, baseColor, coreColor, isProc ? (dark ? 0.30f : 0.20f) : (dark ? 0.18f : 0.12f), isProc ? 0.52f : 0.32f, rm);
                    }
                    case RamblerWaveformSettings.LISTENING_SIRI_AURA -> {
                        for (int k = 0; k < 4; k++) drawAxisCloud(c, rect, isVert, 0.16f + 0.68f * (0.5f + 0.5f * (float) Math.sin(t * (0.55f + k * 0.16f) + k * 1.57f)), 0.50f, 0.32f, 0.95f, chord5[k] & 0xFFFFFF, cloudMax * 0.95f);
                    }
                    default -> {
                        drawAxisCloud(c, rect, isVert, 0.32f + 0.18f * (float) Math.sin(t * 0.62f), 0.50f, 0.38f, 0.92f, chord5[1] & 0xFFFFFF, cloudMax * 0.72f);
                        drawAxisCloud(c, rect, isVert, 0.68f - 0.18f * (float) Math.cos(t * 0.50f), 0.50f, 0.34f, 0.88f, chord5[2] & 0xFFFFFF, cloudMax * 0.56f);
                        drawTbBeam(c, rect, isVert, chord5[1] & 0xFFFFFF, dark ? 0xF8FAFC : coreColor, isProc ? (dark ? 0.28f : 0.18f) : (dark ? 0.14f : 0.10f), isProc ? 0.56f : 0.28f, rm);
                    }
                }
                if (!isVert) { float ins = Math.min(w * 0.22f, rad); RamblerWaveformPrimitives.drawStrokeLine(c, strokePaint, rect.left + ins, rect.top + 1.2f * safeD, rect.right - ins, rect.top + 1.2f * safeD, 0xFFFFFF, (dark ? 0.18f : 0.28f) * Math.min(1.2f, gf), 0.34f, safeD); }
            } finally { c.restoreToCount(save); }
            return true;
        }

        private void drawAxisCloud(Canvas c, RectF r, boolean vert, float uM, float uN, float rM, float rN, int rgb, float a) {
            float w = r.width(), h = r.height();
            cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, vert ? (r.left + uN * w) : (r.left + uM * w), vert ? (r.top + uM * h) : (r.top + uN * h), vert ? (w * rN) : (w * rM), vert ? (h * rM) : (h * rN), rgb, a);
        }

        private void drawTbBeam(Canvas c, RectF r, boolean vert, int baseRgb, int hiRgb, float str, float speedHz, boolean rm) {
            float cycle = rm ? 0.48f : RamblerWaveformPrimitives.positiveMod(clock.time * speedHz, 1f), span = vert ? r.height() : r.width();
            drawBeamSweepRect(c, beamCache, shaderMatrix, shaderFillPaint, r, vert, (vert ? r.top : r.left) + (-0.25f + 1.50f * cycle) * span, span * 0.32f, vert ? 0f : -0.28f, r.centerY(), baseRgb, hiRgb, str, 0.55f);
        }

        boolean drawActiveOrbCenterpiece(Canvas c, RectF orbContour, float d, boolean dark, int acc, RamblerWaveformSettings.SettingsSnapshot snap, int stage, float dt, float lvl, boolean rm) {
            if (!isValidRectAndStage(c, orbContour, snap, 4f, stage)) return false;
            boolean isProc = stage == RamblerBorderWaveformRenderer.STAGE_PROCESSING; String style = isProc ? snap.getProcessingStyle() : snap.getListeningStyle();
            if (RamblerWaveformSettings.isFullAreaStyle(style)) return ensureFullArea().drawOrbCenterpiece(c, orbContour, d, dark, acc, snap, stage, dt, lvl, rm);
            if (!RamblerWaveformSettings.isBrandStyle(style)) return false;
            String brand = resolvePaletteAndAdvance(snap, dark, acc, isProc, dt, lvl, rm);
            int baseColor = HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]), coreColor = HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]);
            float orbW = orbContour.width(), orbH = orbContour.height(), safeD = (Float.isFinite(d) && d > 0.5f) ? d : 1f, cx = orbContour.centerX(), cy = orbContour.centerY();
            float orbR = Math.min(orbW, orbH) * 0.5f, embCy = cy - orbW * 0.095f, embR = orbW * 0.255f, gs = snap.getGlowIntensity(), gf = Math.min(1.6f, Math.max(0.25f, gs));
            int save = c.save(); clipPath.rewind(); clipPath.addCircle(cx, cy, orbR, Path.Direction.CW); c.clipPath(clipPath);
            try {
                cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, cy, orbR * 1.02f, orbR * 1.02f, baseColor, (dark ? 0.34f : 0.20f) * (0.78f + 0.30f * clock.slowEnvelope));
                switch (style) {
                    case RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT -> {
                        int cBlue = chord5[0] & 0xFFFFFF, cPeri = chord5[1] & 0xFFFFFF, cIris = chord5[2] & 0xFFFFFF, cSky = chord5[4] & 0xFFFFFF;
                        float t = rm ? 0.4f : clock.time, drift = orbR * 0.28f;
                        cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx + (float) Math.cos(t * 0.95f) * drift, cy + (float) Math.sin(t * 0.80f) * drift, orbR * 0.85f, orbR * 0.85f, cBlue, (dark ? 0.36f : 0.20f) * gf);
                        cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx - (float) Math.cos(t * 0.82f) * drift, cy - (float) Math.sin(t * 1.05f) * drift, orbR * 0.78f, orbR * 0.78f, cIris, (dark ? 0.32f : 0.18f) * gf);
                        float pulseR = embR * (isProc ? computeGeminiQuarterTurnScale(clock.time, rm) : (0.84f + 0.28f * clock.envelope)), rotDeg = isProc ? computeGeminiQuarterTurnDeg(clock.time, rm) : (rm ? 0f : 7.5f * (float) Math.sin(clock.phase * 0.48f));
                        if (gs > 0.01f) cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, embCy, pulseR * 1.95f, pulseR * 1.95f, cSky, (dark ? 0.44f : 0.24f) * gf);
                        drawGeminiSparkleMark(c, cx, embCy, pulseR, rotDeg, rm ? -26f : (-26f + 18f * (float) Math.sin(t * 0.95f)), dark ? 0xF5F9FF : cPeri, cBlue, cIris, 0xFFFFFF, 1f, dark ? (0xB0 / 255f) : (0x7A / 255f), 1f, markGradCache, shaderMatrix, shaderFillPaint, fillPaint, starPath);
                    }
                    case RamblerWaveformSettings.LISTENING_CLAUDE_SPARK -> {
                        if (isProc) drawClaudeStarburstEmblem(c, cx, embCy, embR * 0.96f, clock.time, rm ? 0.78f : (0.72f + 0.28f * (float) Math.sin(clock.time * 2.6f)), rm, baseColor, coreColor, gs, 1f, safeD, strokePaint, fillPaint, glowPaint, cloudCache, shaderMatrix, scratchRect);
                        else drawMiniClawdCompanion(c, cx, embCy, embR * 1.04f, clock.time, clock.envelope, rm, dark, baseColor, coreColor, gs, 1f, safeD, scratchRect, fillPaint, glowPaint, cloudCache, shaderMatrix);
                    }
                    case RamblerWaveformSettings.LISTENING_SIRI_AURA -> {
                        float t = rm ? 0.4f : clock.time, r = embR * (isProc ? (0.92f + 0.10f * (float) Math.sin(t * 2.8f)) : (0.84f + 0.30f * clock.envelope));
                        for (int i = 0; i < 3; i++) {
                            float ang = (rm ? 0f : (t * (isProc ? 1.8f : 1.15f) * (i % 2 == 0 ? 1f : -0.82f))) + i * (TAU / 3f), off = r * (0.28f + 0.14f * Math.min(1f, clock.envelope));
                            cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx + (float) Math.cos(ang) * off, embCy + (float) Math.sin(ang) * off, r * 1.12f, r * 0.92f, chord5[i] & 0xFFFFFF, (dark ? 0.56f : 0.36f) * gf);
                        }
                        for (int p = 0; p < 3; p++) {
                            c.save(); c.rotate(rm ? (p * 40f) : ((t * (42f + p * 18f) * (p == 1 ? -1f : 1f)) + p * 60f), cx, embCy);
                            float rx = r * (0.86f - p * 0.08f), ry = r * (0.58f + p * 0.06f);
                            petalPath.rewind(); petalPath.addOval(cx - rx, embCy - ry, cx + rx, embCy + ry, Path.Direction.CW);
                            fillPaint.setColor((RamblerWaveformPrimitives.toAlphaByte(dark ? 0.30f : 0.22f, 0.42f) << 24) | (chord5[p] & 0xFFFFFF)); c.drawPath(petalPath, fillPaint); c.restore();
                        }
                        cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, embCy, r * 0.68f, r * 0.68f, chord5[4] & 0xFFFFFF, dark ? 0.78f : 0.52f);
                    }
                    case RamblerWaveformSettings.LISTENING_LIQUID_GLASS -> {
                        int tint = chord5[1] & 0xFFFFFF, spec = dark ? 0xF8FAFC : coreColor;
                        cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, embCy, embR * 1.48f, embR * 1.48f, tint, (dark ? 0.34f : 0.22f) * gf);
                        strokePaint.setColor((RamblerWaveformPrimitives.toAlphaByte(dark ? 0.32f : 0.24f, 0.42f) << 24) | spec); strokePaint.setStrokeWidth(1.05f * safeD); c.drawCircle(cx, embCy, embR * 1.02f, strokePaint);
                        LinearGradient bg = linearCache.get(brand, RamblerWaveformPrimitives.GRAD_CUSTOM, baseColor, coreColor);
                        shaderMatrix.setScale(Math.max(18f, embR * 1.8f), 1f); shaderMatrix.postTranslate(cx - embR * 0.9f, 0f); bg.setLocalMatrix(shaderMatrix);
                        shaderFillPaint.setShader(bg); shaderFillPaint.setAlpha(245);
                        float barW = Math.max(2f * safeD, embR * 0.17f), gap = barW * 1.68f, maxH = embR * 1.28f, minH = barW * 1.35f;
                        for (int i = 0; i < 5; i++) {
                            float u = (i - 2) / 2f, bell = 1f - 0.38f * u * u;
                            float amp = isProc ? (0.24f + 0.56f * (0.5f + 0.5f * (float) Math.sin(clock.time * 4.6f - i * 0.85f))) : (0.16f + 0.84f * Math.min(1f, clock.envelope) * (rm ? 0.65f : (0.42f + 0.58f * (0.5f + 0.5f * (float) Math.sin(clock.phase * 1.6f + i * 1.15f)))));
                            float bh = minH + (maxH - minH) * amp * bell, bx = cx + (i - 2) * gap;
                            scratchRect.set(bx - barW * 0.5f, embCy - bh * 0.5f, bx + barW * 0.5f, embCy + bh * 0.5f); c.drawRoundRect(scratchRect, barW * 0.5f, barW * 0.5f, shaderFillPaint);
                        }
                        shaderFillPaint.setShader(null);
                    }
                    default -> drawOrbPerplexity3DSphere(c, cx, embCy, embR, safeD, dark, isProc, gf, rm);
                }
            } finally { c.restoreToCount(save); }
            return true;
        }

        private void drawOrbPerplexity3DSphere(Canvas c, float cx, float cy, float baseR, float d, boolean dark, boolean isProc, float gf, boolean rm) {
            int deep = chord5[0] & 0xFFFFFF, main = chord5[1] & 0xFFFFFF, bright = chord5[2] & 0xFFFFFF, ice = chord5[3] & 0xFFFFFF;
            float spR = baseR * (isProc ? (0.94f + 0.06f * (float) Math.sin(clock.time * 2.8f)) : (0.86f + 0.24f * clock.envelope));
            cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, cy, spR * 1.85f, spR * 1.85f, main, (dark ? 0.42f : 0.25f) * gf);
            cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx - spR * 0.22f, cy - spR * 0.24f, spR * 0.95f, spR * 0.95f, ice, (dark ? 0.24f : 0.16f) * gf);
            float yaw = rm ? 0.55f : (clock.time * (isProc ? 1.85f : (0.72f + 1.05f * clock.envelope))), pitch = rm ? 0.38f : (0.36f + 0.20f * (float) Math.sin(clock.time * 0.72f));
            float cosY = (float) Math.cos(yaw), sinY = (float) Math.sin(yaw), cosP = (float) Math.cos(pitch), sinP = (float) Math.sin(pitch);
            for (int pass = 0; pass < 2; pass++) {
                boolean front = pass == 1;
                for (int i = 0; i < SPHERE_POINTS; i++) {
                    float x0 = SPHERE_X[i], y0 = SPHERE_Y[i], z0 = SPHERE_Z[i], hm = rm ? 0f : (float) Math.sin(y0 * 3.4f + clock.phase * (isProc ? 1.6f : 1.35f) + i * 0.37f);
                    float rMul = 1f + (isProc ? 0.05f : (0.07f + 0.20f * clock.envelope)) * hm;
                    float rx0 = x0 * cosY + z0 * sinY, rz0 = -x0 * sinY + z0 * cosY, ry = (y0 * cosP - rz0 * sinP) * rMul, rz = (y0 * sinP + rz0 * cosP) * rMul;
                    if ((rz >= 0f) != front) continue;
                    float persp = 1.85f / (2.45f - rz * 0.65f), d01 = RamblerWaveformPrimitives.clamp((rz + 1f) * 0.5f, 0f, 1f);
                    RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, cx + rx0 * rMul * spR * persp, cy + ry * spR * persp,
                            (0.78f + 1.15f * d01 * (0.85f + 0.30f * clock.envelope)) * d, d01 > 0.78f ? ice : (d01 > 0.45f ? bright : (dark ? main : deep)), 0.24f + 0.74f * d01 * d01, 0.98f);
                }
            }
            int rimA = RamblerWaveformPrimitives.toAlphaByte(dark ? 0.42f : 0.30f, 0.55f);
            if (rimA >= 2) { float rimR = spR * 0.96f; scratchRect.set(cx - rimR, cy - rimR, cx + rimR, cy + rimR); strokePaint.setColor((rimA << 24) | ice); strokePaint.setStrokeWidth(1.15f * d); c.drawArc(scratchRect, rm ? -145f : (-150f + (isProc ? clock.time * 88f : 16f * (float) Math.sin(clock.time * 1.1f))), 72f, false, strokePaint); }
        }
    }

    private static void drawGeminiSparkleMark(Canvas c, float cx, float cy, float radius, float rotDeg, float gradRotDeg, int topRgb, int midRgb, int botRgb, int gleamRgb,
            float mainAlpha, float gleamAlpha, float gleamMaxAlpha, RamblerWaveformPrimitives.VertLinearCache gradCache, Matrix matrix, Paint shaderFillPaint, Paint fillPaint, Path starPath) {
        LinearGradient markGrad = gradCache.get(0xFF000000 | topRgb, 0xFF000000 | midRgb, 0xFF000000 | botRgb);
        matrix.setScale(1f, Math.max(8f, radius * 2.2f)); matrix.postTranslate(cx, cy - radius * 1.1f); matrix.postRotate(gradRotDeg, cx, cy);
        markGrad.setLocalMatrix(matrix); shaderFillPaint.setShader(markGrad); shaderFillPaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte(mainAlpha, 1f));
        c.save(); c.rotate(rotDeg, cx, cy); buildFourPointStarPath(starPath, cx, cy, radius, 0.14f); c.drawPath(starPath, shaderFillPaint); shaderFillPaint.setShader(null);
        int specA = RamblerWaveformPrimitives.toAlphaByte(gleamAlpha, gleamMaxAlpha);
        if (specA >= 2) { buildFourPointStarPath(starPath, cx, cy, radius * 0.36f, 0.15f); fillPaint.setColor((specA << 24) | gleamRgb); c.drawPath(starPath, fillPaint); }
        c.restore();
    }

    static void drawMiniClawdCompanion(Canvas c, float cx, float cy, float radius, float time, float envelope, boolean rm,
            boolean dark, int baseColor, int coreColor, float glowScale, float eff, float d, RectF rect, Paint fillPaint, Paint glowPaint,
            RamblerWaveformPrimitives.GaussianCloudCache cloudCache, Matrix matrix) {
        float px = Math.max(1.25f * d, radius * 0.165f), vb = RamblerWaveformPrimitives.clamp(envelope, 0f, 1.15f);
        float bounceY = rm ? 0f : (-(float) Math.abs(Math.sin(time * (4.2f + 3.2f * vb))) * px * (0.65f + 1.05f * vb));
        float wu = px * (rm ? 1f : (1f + 0.06f * (float) Math.sin(time * 7f) * vb)), hu = px * (rm ? 1f : (1f - 0.05f * (float) Math.sin(time * 7f) * vb)), bodyCy = cy + bounceY;
        if (glowScale > 0.01f && cloudCache != null) cloudCache.drawCloud(c, glowPaint, matrix, rect, cx, bodyCy, radius * 1.9f, radius * 1.8f, baseColor, (dark ? 0.44f : 0.26f) * (0.72f + 0.36f * vb) * Math.min(1.6f, glowScale) * eff);
        int bodyAlpha = RamblerWaveformPrimitives.toAlphaByte(0.98f * eff, 1f); if (bodyAlpha < 2) return;
        float bL = cx - wu * 3.5f, bR = cx + wu * 3.5f, bT = bodyCy - hu * 2.5f, bB = bodyCy + hu * 2.1f, rC = Math.max(1f, px * 0.42f);
        fillPaint.setColor((bodyAlpha << 24) | baseColor); rect.set(bL, bT, bR, bB); c.drawRoundRect(rect, rC, rC, fillPaint);
        rect.set(bL + wu * 0.5f, bT + hu * 0.25f, bR - wu * 0.5f, bT + hu * 0.85f);
        RamblerWaveformPrimitives.drawFillRoundRect(c, fillPaint, rect, rC * 0.5f, rC * 0.5f, coreColor, 0.42f * eff, 0.55f);
        float armT = bodyCy - hu * 0.65f - (rm ? 0f : (hu * 0.85f * Math.min(1f, vb))), armB = armT + hu * 1.45f;
        fillPaint.setColor((bodyAlpha << 24) | baseColor);
        rect.set(bL - wu * 1.35f, armT, bL + wu * 0.15f, armB); c.drawRoundRect(rect, rC * 0.6f, rC * 0.6f, fillPaint);
        rect.set(bR - wu * 0.15f, armT, bR + wu * 1.35f, armB); c.drawRoundRect(rect, rC * 0.6f, rC * 0.6f, fillPaint);
        float stepWave = rm ? 0f : ((float) Math.sin(time * 9.5f) * hu * 0.42f * Math.min(1f, vb));
        for (int i = 0; i < 4; i++) {
            float lx = cx + CLAWD_LEG_OFFSETS[i] * wu, legShift = (i % 2 == 0) ? stepWave : -stepWave;
            rect.set(lx - wu * 0.45f, bB - hu * 0.15f, lx + wu * 0.45f, bB + hu * 1.45f + Math.max(-hu * 0.35f, legShift));
            c.drawRoundRect(rect, rC * 0.45f, rC * 0.45f, fillPaint);
        }
        boolean blinking = !rm && RamblerWaveformPrimitives.positiveMod(time, 3.4f) > 3.24f;
        fillPaint.setColor((bodyAlpha << 24) | (dark ? 0x1A1512 : 0x261B15));
        float eyeY = bodyCy - hu * 0.55f, eyeH = blinking ? (hu * 0.28f) : (hu * 1.15f), eyeW = wu * 0.88f;
        rect.set(cx - wu * 1.95f, eyeY - eyeH * 0.5f, cx - wu * 1.95f + eyeW, eyeY + eyeH * 0.5f); c.drawRoundRect(rect, rC * 0.35f, rC * 0.35f, fillPaint);
        rect.set(cx + wu * 1.95f - eyeW, eyeY - eyeH * 0.5f, cx + wu * 1.95f, eyeY + eyeH * 0.5f); c.drawRoundRect(rect, rC * 0.35f, rC * 0.35f, fillPaint);
        if (vb > 0.22f) RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, cx, bT - hu * (1f + 0.55f * Math.min(1f, vb)), Math.max(1.35f * d, px * 0.52f), coreColor, Math.min(1f, (vb - 0.22f) * 1.4f) * eff, 0.95f);
    }

    static void drawClaudeStarburstEmblem(Canvas c, float cx, float cy, float baseRadius, float time, float breath, boolean rm,
            int baseColor, int coreColor, float glowScale, float eff, float d, Paint strokePaint, Paint fillPaint, Paint glowPaint,
            RamblerWaveformPrimitives.GaussianCloudCache cloudCache, Matrix matrix, RectF rect) {
        if (glowScale > 0.01f && cloudCache != null) cloudCache.drawCloud(c, glowPaint, matrix, rect, cx, cy, baseRadius * 2f, baseRadius * 2f, baseColor, 0.42f * breath * Math.min(1.6f, glowScale) * eff);
        float rotRad = rm ? 0.22f : (time * 1.15f), innerR = baseRadius * 0.22f;
        for (int r = 0; r < CLAUDE_PETALS; r++) {
            float angle = rotRad + r * (TAU / CLAUDE_PETALS), wave = rm ? (r % 2 == 0 ? 1f : 0.72f) : (0.64f + 0.36f * (float) Math.sin(time * 3.8f + r * 0.95f));
            float len = baseRadius * (0.72f + 0.34f * wave * breath), cos = (float) Math.cos(angle), sin = (float) Math.sin(angle);
            RamblerWaveformPrimitives.drawStrokeLine(c, strokePaint, cx + cos * innerR, cy + sin * innerR, cx + cos * len, cy + sin * len, r % 2 == 0 ? baseColor : coreColor, (0.72f + 0.28f * wave) * eff, 1f, (r % 2 == 0 ? 2.15f : 1.55f) * d);
        }
        RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, cx, cy, Math.max(2f * d, innerR * 0.95f), coreColor, 0.96f * eff, 1f);
    }

    private static float computeGeminiQuarterTurnDeg(float time, boolean rm) {
        if (rm) return 0f;
        float beat = time * 0.72f, si = (float) Math.floor(beat), mt = RamblerWaveformPrimitives.smoothstep(0f, 0.62f, beat - si);
        return RamblerWaveformPrimitives.positiveMod((si + mt * mt * (3f - 2f * mt)) * 90f, 360f);
    }

    private static float computeGeminiQuarterTurnScale(float time, boolean rm) {
        return rm ? 0.96f : (0.90f + 0.14f * (float) Math.sin(RamblerWaveformPrimitives.smoothstep(0f, 0.62f, RamblerWaveformPrimitives.positiveMod(time * 0.72f, 1f)) * PI));
    }

    static void buildFourPointStarPath(Path out, float cx, float cy, float radius) { buildFourPointStarPath(out, cx, cy, radius, 0.14f); }

    static void buildFourPointStarPath(Path out, float cx, float cy, float radius, float concavity) {
        out.rewind(); float r = Math.max(1f, radius), c = RamblerWaveformPrimitives.clamp(concavity, 0.08f, 0.34f), tip = r * (0.36f + c * 0.55f), waist = r * c;
        out.moveTo(cx, cy - r); out.cubicTo(cx + waist * 0.32f, cy - tip, cx + tip, cy - waist * 0.32f, cx + r, cy);
        out.cubicTo(cx + tip, cy + waist * 0.32f, cx + waist * 0.32f, cy + tip, cx, cy + r);
        out.cubicTo(cx - waist * 0.32f, cy + tip, cx - tip, cy + waist * 0.32f, cx - r, cy);
        out.cubicTo(cx - tip, cy - waist * 0.32f, cx - waist * 0.32f, cy - tip, cx, cy - r); out.close();
    }

    static void resolveBrandPalette(String style, boolean dark, float[] outBase, float[] outCore) {
        String id = RamblerWaveformSettings.brandIdForStyle(style);
        resolveBrandPaletteById(id != null ? id : RamblerWaveformSettings.THEME_PACK_GEMINI, dark, false, outBase, outCore);
    }

    static void resolveBrandPaletteById(String id, boolean dark, boolean isProc, float[] outBase, float[] outCore) {
        RamblerWaveformPrimitives.BrandSpec sp = RamblerWaveformPrimitives.brandSpecOrGemini(id);
        RamblerWaveformPrimitives.unpackRgb24(dark ? (isProc ? sp.darkProc : sp.darkBase) : sp.lightBase, outBase);
        RamblerWaveformPrimitives.unpackRgb24(dark ? sp.darkCore : sp.lightCore, outCore);
    }

    static void resolveChord5(String brand, boolean dark, int baseRgb24, int coreRgb24, int[] out5, float[] hsv) {
        RamblerWaveformPrimitives.resolveChord5(brand, dark, baseRgb24, coreRgb24, out5, hsv);
    }
}
