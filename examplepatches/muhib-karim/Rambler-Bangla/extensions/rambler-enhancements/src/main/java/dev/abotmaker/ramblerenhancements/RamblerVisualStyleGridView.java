package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.TypedValue;

/** Live-animated visual gallery for AI Themes, Classic styles, and Stock Gboard presets. */
public final class RamblerVisualStyleGridView extends RamblerWaveformPrimitives.BaseStyleGridView {
    private static final float TAU = RamblerWaveformPrimitives.TAU, PI = RamblerWaveformPrimitives.PI, REDUCE_T = 1.35f;
    private static final int[] GLIF_COLORS = {0xFF4285F4, 0xFFEA4335, 0xFFFBBC05, 0xFF34A353};
    private static final float[] CLAWD_LEGS = {-2.55f, -0.95f, 0.95f, 2.55f};

    private final RamblerWaveformPrimitives.GaussianCloudCache cloudCache = new RamblerWaveformPrimitives.GaussianCloudCache();
    private final Paint fillPaint = RamblerWaveformPrimitives.newFillPaint(), glowPaint = RamblerWaveformPrimitives.newFillPaint(),
            strokePaint = RamblerWaveformPrimitives.newRoundStrokePaint(), labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint.FontMetrics labelFm = new Paint.FontMetrics();
    private final RectF scratchRect = new RectF();
    private final Path wavePath = new Path(), auxPath = new Path();
    private final Matrix shaderMatrix = new Matrix();
    private final float[] baseRgb = new float[3], coreRgb = new float[3], hsvScratch = new float[3];
    private final String[] shortLabels;
    private final boolean isProcessing;
    private float frameT, framePh, frameLevel, frameEff;
    private int frameBaseRgb, frameCoreRgb;

    public RamblerVisualStyleGridView(Context ctx, String[] styles, String[] shortLabels, int cols, boolean isProc, String desc) {
        super(ctx, styles, cols, 8f, 10f, 36f, 17f, desc == null ? "Animation style visual selector" : desc);
        this.shortLabels = shortLabels != null ? shortLabels.clone() : new String[0]; this.isProcessing = isProc;
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(ctx != null && ctx.getResources() != null
                ? TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 9.5f, ctx.getResources().getDisplayMetrics()) : (9.5f * density));
        labelPaint.getFontMetrics(labelFm);
    }

    public void setSelectionState(String selectedStyle, String colorSpec) {
        this.selectedStyle = selectedStyle; this.colorSpec = RamblerWaveformSettings.normalizeColorValue(colorSpec); invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas); int w = getWidth(), h = getHeight(); if (w <= 16 || h <= 16 || styles.length == 0) return;
        stepDemoClock(!cachedReduceMotion); frameT = cachedReduceMotion ? REDUCE_T : demoTime;
        framePh = frameT * (isProcessing ? 2.4f : 3.2f); frameLevel = isProcessing ? 0.55f : (cachedReduceMotion ? 0.65f : HexDotScopeSimulation.demoLevel(frameT));
        String col = RamblerWaveformSettings.isBrandColor(colorSpec) ? RamblerWaveformSettings.COLOR_HEX_DEFAULT : colorSpec;
        frameEff = HexDotScopeRenderer.resolveSlotColors(col, true, cachedAccent, isProcessing, baseRgb, coreRgb, hsvScratch);
        frameBaseRgb = HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]); frameCoreRgb = HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]);
        drawGridFrame(canvas, w, h);
    }

    @Override void drawTileContent(Canvas canvas, int idx, String style) {
        RectF box = innerRect; float w = box.width(), h = box.height(), cx = box.centerX(), cy = box.centerY(), u = Math.max(0.8f, Math.min(w, h) / 64f);
        float t = frameT, ph = framePh, lvl = frameLevel, eff = frameEff; int b = frameBaseRgb, k = frameCoreRgb;
        switch (style) {
            case RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR -> drawPerplexityMini(canvas, box, cx, cy, w, h, u, t, ph);
            case RamblerWaveformSettings.LISTENING_CLAUDE_SPARK -> drawClaudeMini(canvas, box, cx, cy, w, h, u, t, ph, lvl);
            case RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT -> drawGeminiMini(canvas, cx, cy, w, h, u, t);
            case RamblerWaveformSettings.LISTENING_SIRI_AURA -> drawSiriMini(canvas, cx, cy, w, h, t);
            case RamblerWaveformSettings.LISTENING_LIQUID_GLASS -> drawLiquidGlassMini(canvas, box, cx, cy, w, h, u, t, ph);
            case RamblerWaveformSettings.LISTENING_STOCK -> drawStockMini(canvas, cx, cy, w, h, lvl, false);
            case RamblerWaveformSettings.LISTENING_STOCK_GRADIENT -> drawStockMini(canvas, cx, cy, w, h, lvl, true);
            case RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE -> drawDotWaveMini(canvas, box, w, h, ph, lvl, eff, b, k);
            case RamblerWaveformSettings.PROCESSING_PULSE -> drawPulseMatrixMini(canvas, cx, cy, w, h, ph, eff, b, k);
            case RamblerWaveformSettings.PROCESSING_SWEEP -> drawDotScopeMini(canvas, box, w, h, t, ph, lvl, eff, b, k, true);
            case RamblerWaveformSettings.LISTENING_LIQUID_RIBBON, RamblerWaveformSettings.PROCESSING_THINKING_WAVE -> drawRibbonMini(canvas, box, cy, w, h, u, ph, lvl, eff, b, k);
            case RamblerWaveformSettings.LISTENING_SPECTRUM_BARS, RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE -> drawSpectrumBarsMini(canvas, box, cy, w, h, ph, lvl, eff, b, k);
            case RamblerWaveformSettings.LISTENING_AURORA_WAVE -> drawAuroraMini(canvas, box, cy, w, h, u, ph, lvl, eff, b, k);
            case RamblerWaveformSettings.LISTENING_VOICE_FILAMENT -> drawFilamentMini(canvas, box, cy, w, h, u, ph, lvl, eff, b, k);
            case RamblerWaveformSettings.LISTENING_PARTICLE_STREAM -> drawParticleStreamMini(canvas, cx, cy, w, h, t, lvl, eff, b, k);
            case RamblerWaveformSettings.PROCESSING_COMET_ORBIT -> drawCometOrbitMini(canvas, cx, cy, w, h, u, t, eff, b, k);
            case RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER -> drawPrismMini(canvas, cx, cy, w, h, u, t, eff, b, k);
            default -> drawDotScopeMini(canvas, box, w, h, t, ph, lvl, eff, b, k, false);
        }
    }

    @Override void onAfterTileDrawn(Canvas c, int idx, String style, boolean sel) {
        labelPaint.setColor(sel ? 0xFF93C5FD : 0xFFD1D5DB); labelPaint.setTypeface(sel ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        c.drawText(idx < shortLabels.length ? shortLabels[idx] : style, tileRect.centerX(), tileRect.bottom + dp(3f) - labelFm.ascent, labelPaint);
    }

    private void traceSineWave(RectF box, float cy, float w, float h, int pts, float xPad, float yOff, float cyc, float ph, float ampY, boolean pin) {
        wavePath.rewind(); float x0 = box.left + w * xPad, span = w * (1f - 2f * xPad);
        for (int i = 0; i < pts; i++) {
            float v = i / (float) (pts - 1), y = cy + yOff + (float) Math.sin(v * TAU * cyc + ph) * h * ampY * (pin ? (float) Math.sin(v * PI) : 1f);
            if (i == 0) wavePath.moveTo(x0 + v * span, y); else wavePath.lineTo(x0 + v * span, y);
        }
    }

    private void drawPerplexityMini(Canvas c, RectF box, float cx, float cy, float w, float h, float u, float t, float ph) {
        int deep = RamblerAiBrandWaveformRenderer.PERPLEXITY_DEEP_ARGB & 0xFFFFFF, cyan = RamblerAiBrandWaveformRenderer.PERPLEXITY_CYAN_ARGB & 0xFFFFFF;
        int mint = RamblerAiBrandWaveformRenderer.PERPLEXITY_MINT_ARGB & 0xFFFFFF, ice = RamblerAiBrandWaveformRenderer.PERPLEXITY_ICE_ARGB & 0xFFFFFF;
        cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, cy, w * 0.56f, h * 0.56f, deep, 0.55f);
        cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, cy, w * 0.42f, h * 0.34f, cyan, 0.52f);
        wavePath.rewind();
        for (int i = 0; i < 22; i++) {
            float v = i / 21f, x = box.left + w * 0.06f + v * w * 0.88f;
            float y = cy + (0.65f * (float) Math.sin(v * TAU * 1.4f + ph) + 0.35f * (float) Math.cos(v * TAU * 2.5f - ph * 0.7f)) * h * 0.22f * (float) Math.sin(v * PI);
            if (i == 0) wavePath.moveTo(x, y); else wavePath.lineTo(x, y);
        }
        RamblerWaveformPrimitives.drawDualStroke(c, strokePaint, wavePath, cyan, mint, 0.45f, 0.7f, 4f * u, 0.88f, 1.5f * u);
        float orbR = Math.min(w, h) * 0.24f;
        for (int i = 0; i < 12; i++) {
            float a = t * 1.4f + i * (TAU / 12f), z = (float) Math.sin(a), d01 = (z + 1f) * 0.5f;
            RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, cx + (float) Math.cos(a) * orbR, cy + z * orbR * 0.48f, (1.1f + 0.9f * d01) * u, d01 > 0.6f ? ice : mint, 0.42f + 0.55f * d01, 0.98f);
        }
    }

    private void drawClaudeMini(Canvas c, RectF box, float cx, float cy, float w, float h, float u, float t, float ph, float lvl) {
        int deep = RamblerAiBrandWaveformRenderer.CLAUDE_DEEP_ARGB & 0xFFFFFF, terra = RamblerAiBrandWaveformRenderer.CLAUDE_TERRA_ARGB & 0xFFFFFF;
        int amber = RamblerAiBrandWaveformRenderer.CLAUDE_AMBER_ARGB & 0xFFFFFF, cream = RamblerAiBrandWaveformRenderer.CLAUDE_CREAM_ARGB & 0xFFFFFF;
        cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, cy, w * 0.55f, h * 0.52f, deep, 0.58f);
        cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, cy, w * 0.36f, h * 0.36f, terra, 0.48f);
        if (isProcessing) {
            float rot = t * 1.15f, rOut = Math.min(w, h) * 0.38f;
            for (int i = 0; i < 12; i++) { float a = rot + i * (TAU / 12f), len = rOut * (0.65f + 0.35f * (float) Math.sin(ph + i * 1.3f)); RamblerWaveformPrimitives.drawStrokeLine(c, strokePaint, cx, cy, cx + (float) Math.cos(a) * len, cy + (float) Math.sin(a) * len, (i & 1) == 0 ? cream : amber, 0.85f, 0.95f, 1.8f * u); }
            RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, cx, cy, 4f * u, terra, 0.98f, 1f); return;
        }
        traceSineWave(box, cy, w, h, 20, 0.08f, h * 0.08f, 1.8f, ph, 0.14f, true);
        RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, wavePath, cream, 0.72f, 0.9f, 1.6f * u);
        float unit = Math.min(w, h) * 0.048f, bobY = cy - unit * (0.4f + 1.1f * lvl);
        drawRoundBox(c, cx - unit * 4.4f, bobY - unit * 3f, cx + unit * 4.4f, bobY + unit * 2f, unit * 0.9f, terra);
        drawRoundBox(c, cx - unit * 5.6f, bobY - unit * 1.4f, cx - unit * 4f, bobY + unit * 0.6f, unit * 0.4f, terra);
        drawRoundBox(c, cx + unit * 4f, bobY - unit * 1.4f, cx + unit * 5.6f, bobY + unit * 0.6f, unit * 0.4f, terra);
        for (float lx : CLAWD_LEGS) drawRoundBox(c, cx + lx * unit - unit * 0.55f, bobY + unit * 1.8f, cx + lx * unit + unit * 0.55f, bobY + unit * 3.6f, unit * 0.3f, terra);
        RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, cx - unit * 1.8f, bobY - unit * 0.7f, unit * 0.72f, 0x1F100A, 0.95f, 1f);
        RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, cx + unit * 1.8f, bobY - unit * 0.7f, unit * 0.72f, 0x1F100A, 0.95f, 1f);
    }

    private void drawRoundBox(Canvas c, float l, float t, float r, float b, float cr, int rgb) { scratchRect.set(l, t, r, b); RamblerWaveformPrimitives.drawFillRoundRect(c, fillPaint, scratchRect, cr, cr, rgb, 0.98f, 1f); }

    private void drawGeminiMini(Canvas c, float cx, float cy, float w, float h, float u, float t) {
        cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx - w * 0.14f, cy + h * 0.08f, w * 0.48f, h * 0.48f, RamblerAiBrandWaveformRenderer.GEMINI_BLUE & 0xFFFFFF, 0.58f);
        cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx + w * 0.14f, cy - h * 0.08f, w * 0.44f, h * 0.44f, RamblerAiBrandWaveformRenderer.GEMINI_VIOLET & 0xFFFFFF, 0.56f);
        cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, cy, w * 0.32f, h * 0.32f, RamblerAiBrandWaveformRenderer.GEMINI_CYAN & 0xFFFFFF, 0.44f);
        float r = Math.min(w, h) * (0.28f + 0.05f * (float) Math.sin(t * 2.4f)), rot = t * 0.85f; auxPath.rewind();
        for (int i = 0; i < 8; i++) { float a = rot + i * (PI * 0.25f), rad = (i & 1) == 0 ? r : (r * 0.28f), px = cx + (float) Math.cos(a) * rad, py = cy + (float) Math.sin(a) * rad; if (i == 0) auxPath.moveTo(px, py); else auxPath.lineTo(px, py); }
        auxPath.close(); fillPaint.setColor(0xE8F2F7FF); c.drawPath(auxPath, fillPaint);
        RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, auxPath, RamblerAiBrandWaveformRenderer.GEMINI_INDIGO & 0xFFFFFF, 0.65f, 0.9f, 1.4f * u);
    }

    private void drawSiriMini(Canvas c, float cx, float cy, float w, float h, float t) {
        int[] cols = {RamblerAiBrandWaveformRenderer.SIRI_PERIWINKLE_ARGB & 0xFFFFFF, RamblerAiBrandWaveformRenderer.SIRI_AMETHYST_ARGB & 0xFFFFFF,
                RamblerAiBrandWaveformRenderer.SIRI_ROSE_ARGB & 0xFFFFFF, RamblerAiBrandWaveformRenderer.SIRI_APRICOT_ARGB & 0xFFFFFF};
        float orbit = Math.min(w, h) * 0.16f;
        for (int i = 0; i < 4; i++) { float a = t * 1.15f + i * (TAU * 0.25f); cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx + (float) Math.cos(a) * orbit, cy + (float) Math.sin(a) * orbit, w * 0.36f, h * 0.36f, cols[i], 0.56f); }
        cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, cy, w * 0.24f, h * 0.24f, RamblerAiBrandWaveformRenderer.SIRI_PEARL_ARGB & 0xFFFFFF, 0.68f);
    }

    private void drawLiquidGlassMini(Canvas c, RectF box, float cx, float cy, float w, float h, float u, float t, float ph) {
        cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, cy, w * 0.52f, h * 0.42f, 0x94A3B8, 0.36f);
        scratchRect.set(box.left + w * 0.08f, cy - h * 0.22f, box.right - w * 0.08f, cy + h * 0.22f); float rx = scratchRect.height() * 0.5f;
        RamblerWaveformPrimitives.drawFillRoundRect(c, fillPaint, scratchRect, rx, rx, 0xE2E8F0, 0.28f, 0.45f);
        strokePaint.setColor(0x9AE2E8F0); strokePaint.setStrokeWidth(1.3f * u); c.drawRoundRect(scratchRect, rx, rx, strokePaint);
        float specX = box.left + w * (0.20f + 0.60f * RamblerWaveformPrimitives.positiveMod(t * 0.45f, 1f));
        RamblerWaveformPrimitives.drawStrokeLine(c, strokePaint, specX - w * 0.08f, scratchRect.bottom, specX + w * 0.08f, scratchRect.top, 0xF8FAFC, 0.72f, 0.9f, 2.2f * u);
        traceSineWave(box, cy, w, h, 16, 0.14f, 0f, 1.6f, -ph, 0.10f, true); RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, wavePath, 0xF8FAFC, 0.85f, 0.95f, 1.3f * u);
    }

    private void drawStockMini(Canvas c, float cx, float cy, float w, float h, float lvl, boolean grad) {
        float barH = h * (0.14f + 0.08f * lvl), totalW = w * (0.72f + 0.14f * lvl), left = cx - totalW * 0.5f;
        if (!grad) { scratchRect.set(left, cy - barH * 0.5f, left + totalW, cy + barH * 0.5f); RamblerWaveformPrimitives.drawFillRoundRect(c, fillPaint, scratchRect, barH * 0.5f, barH * 0.5f, 0x4285F4, 0.92f, 1f); return; }
        float segW = totalW / 4f;
        for (int i = 0; i < 4; i++) { scratchRect.set(left + i * segW, cy - barH * 0.5f, left + (i + 1) * segW + (i < 3 ? 1.5f : 0f), cy + barH * 0.5f); RamblerWaveformPrimitives.drawFillRoundRect(c, fillPaint, scratchRect, barH * 0.45f, barH * 0.45f, GLIF_COLORS[i], 0.94f, 1f); }
    }

    private void drawDotScopeMini(Canvas c, RectF box, float w, float h, float t, float ph, float lvl, float eff, int b, int k, boolean sweep) {
        float dotMax = Math.min(w, h) * 0.056f, su = RamblerWaveformPrimitives.positiveMod(t * 0.55f, 1f);
        for (int col = 0; col < 9; col++) {
            float u = (col + 0.5f) / 9f, x = box.left + w * 0.08f + u * w * 0.84f;
            float yA = sweep ? 0.5f : (0.5f + 0.28f * (0.5f + 0.5f * lvl) * (float) Math.sin(u * TAU * 1.4f - ph));
            float yB = sweep ? 0.5f : (0.5f - 0.28f * (0.5f + 0.5f * lvl) * (float) Math.sin(u * TAU * 1.4f - ph * 0.9f + 0.7f));
            for (int row = 0; row < 5; row++) {
                float v = (row + 0.5f) / 5f, y = box.top + h * 0.16f + v * h * 0.68f;
                float e = sweep ? ((row == 2 ? 0.35f + 0.65f * (float) Math.exp(-Math.pow((u - su) * 4.5f, 2.0)) : 0.12f * (float) Math.exp(-Math.pow((u - su) * 4.5f, 2.0))))
                        : RamblerWaveformPrimitives.clamp(1f - Math.min(Math.abs(v - yA), Math.abs(v - yB)) * 3.6f, 0.10f, 1f);
                RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, x, y, dotMax * (0.45f + 0.65f * e), e > 0.65f ? k : b, e * eff, 0.98f);
            }
        }
    }

    private void drawDotWaveMini(Canvas c, RectF box, float w, float h, float ph, float lvl, float eff, int b, int k) {
        float dotR = Math.min(w, h) * 0.046f;
        for (int col = 0; col < 9; col++) {
            float u = (col + 0.5f) / 9f, x = box.left + w * 0.08f + u * w * 0.84f, wave = (0.35f + 0.65f * lvl) * (0.55f + 0.45f * (float) Math.sin(u * TAU * 1.3f - ph));
            for (int row = 0; row < 7; row++) {
                float v = (row + 0.5f) / 7f, e = RamblerWaveformPrimitives.clamp((wave - Math.abs(v - 0.5f) * 2f + 0.25f) * 1.8f, 0.12f, 1f);
                RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, x, box.top + h * 0.14f + v * h * 0.72f, dotR, e > 0.7f ? k : b, e * eff, 0.98f);
            }
        }
    }

    private void drawPulseMatrixMini(Canvas c, float cx, float cy, float w, float h, float ph, float eff, int b, int k) {
        float step = Math.min(w, h) * 0.74f / 5f, dotR = step * 0.30f;
        for (int r = 0; r < 5; r++) for (int col = 0; col < 5; col++) {
            float dx = (col - 2f) / 2f, dy = (r - 2f) / 2f, p = 0.5f + 0.5f * (float) Math.cos((float) Math.sqrt(dx * dx + dy * dy) * 5f - ph * 1.5f);
            RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, cx + (col - 2f) * step, cy + (r - 2f) * step, dotR * (0.55f + 0.50f * p), p > 0.68f ? k : b, (0.20f + 0.78f * p) * eff, 0.98f);
        }
    }

    private void drawRibbonMini(Canvas c, RectF box, float cy, float w, float h, float u, float ph, float lvl, float eff, int b, int k) {
        for (int s = 0; s < 3; s++) {
            traceSineWave(box, cy, w, h, 18, 0.06f, 0f, 1.2f + 0.35f * s, ph * (s == 1 ? -0.9f : 1.1f), (s == 0 ? 1f : (s == 1 ? -0.85f : 0.55f)) * (0.16f + 0.14f * lvl), true);
            RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, wavePath, s == 0 ? k : b, (s == 0 ? 0.92f : 0.52f) * eff, 0.96f, (s == 0 ? 2.1f : 1.4f) * u);
        }
    }

    private void drawSpectrumBarsMini(Canvas c, RectF box, float cy, float w, float h, float ph, float lvl, float eff, int b, int k) {
        float barW = (w * 0.82f) / (7 * 1.45f), pitch = (w * 0.82f) / 7f;
        for (int i = 0; i < 7; i++) {
            float bh = h * (0.20f + 0.48f * (0.5f + 0.5f * lvl) * (0.55f + 0.45f * (float) Math.sin((i / 6f) * PI)) * (0.55f + 0.45f * (float) Math.sin(ph * 1.3f + i * 0.95f)));
            float bx = box.left + w * 0.09f + i * pitch + (pitch - barW) * 0.5f;
            scratchRect.set(bx, cy - bh * 0.5f, bx + barW, cy + bh * 0.5f); RamblerWaveformPrimitives.drawFillRoundRect(c, fillPaint, scratchRect, barW * 0.5f, barW * 0.5f, i == 3 ? k : b, 0.88f * eff, 0.96f);
        }
    }

    private void drawAuroraMini(Canvas c, RectF box, float cy, float w, float h, float u, float ph, float lvl, float eff, int b, int k) {
        cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, box.centerX(), cy - h * 0.08f, w * 0.44f, h * 0.34f, b, 0.55f * eff);
        cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, box.centerX() + w * 0.14f, cy + h * 0.06f, w * 0.34f, h * 0.28f, k, 0.46f * eff);
        traceSineWave(box, cy, w, h, 18, 0.06f, 0f, 1.5f, -ph, 0.14f + 0.12f * lvl, false); RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, wavePath, k, 0.90f * eff, 0.96f, 1.8f * u);
    }

    private void drawFilamentMini(Canvas c, RectF box, float cy, float w, float h, float u, float ph, float lvl, float eff, int b, int k) {
        for (int pass = 0; pass < 2; pass++) { traceSineWave(box, cy, w, h, 20, 0.06f, 0f, 2.2f, ph - (pass == 0 ? 0.55f : 0f), 0.20f + 0.14f * lvl, true); RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, wavePath, pass == 0 ? b : k, (pass == 0 ? 0.36f : 0.94f) * eff, 0.98f, (pass == 0 ? 3.2f : 1.3f) * u); }
    }

    private void drawParticleStreamMini(Canvas c, float cx, float cy, float w, float h, float t, float lvl, float eff, int b, int k) {
        cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, cy, w * 0.36f, h * 0.32f, b, 0.42f * eff); float minD = Math.min(w, h);
        for (int i = 0; i < 12; i++) {
            float p = RamblerWaveformPrimitives.positiveMod(t * 0.65f + i / 12f, 1f), dir = (i & 1) == 0 ? 1f : -1f;
            RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, cx + dir * p * w * 0.42f, cy + ((i % 5) - 2f) * h * 0.13f * (0.4f + 0.6f * p) * (0.7f + 0.4f * lvl), minD * (0.045f - 0.02f * p), p < 0.4f ? k : b, (1f - p) * eff, 0.96f);
        }
    }

    private void drawCometOrbitMini(Canvas c, float cx, float cy, float w, float h, float u, float t, float eff, int b, int k) {
        wavePath.rewind();
        for (int i = 0; i <= 32; i++) { float a = (i / 32f) * TAU, px = cx + (float) Math.sin(a) * w * 0.38f, py = cy + (float) Math.sin(a * 2f) * h * 0.24f; if (i == 0) wavePath.moveTo(px, py); else wavePath.lineTo(px, py); }
        RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, wavePath, b, 0.30f * eff, 0.5f, 1.3f * u);
        for (int i = 0; i < 3; i++) {
            float a = t * 1.9f + i * (TAU / 3f), bx = cx + (float) Math.sin(a) * w * 0.38f, by = cy + (float) Math.sin(a * 2f) * h * 0.24f;
            cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, bx, by, w * 0.14f, h * 0.14f, b, 0.48f * eff);
            RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, bx, by, 2.5f * u, k, 0.94f * eff, 1f);
        }
    }

    private void drawPrismMini(Canvas c, float cx, float cy, float w, float h, float u, float t, float eff, int b, int k) {
        scratchRect.set(cx - w * 0.38f, cy - h * 0.17f, cx + w * 0.38f, cy + h * 0.17f); float r = scratchRect.height() * 0.5f;
        RamblerWaveformPrimitives.drawFillRoundRect(c, fillPaint, scratchRect, r, r, b, 0.34f * eff, 0.52f);
        strokePaint.setColor((RamblerWaveformPrimitives.toAlphaByte(0.75f * eff, 0.9f) << 24) | k); strokePaint.setStrokeWidth(1.4f * u); c.drawRoundRect(scratchRect, r, r, strokePaint);
        float p = RamblerWaveformPrimitives.positiveMod(t * 0.55f, 1f);
        RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, scratchRect.left + p * scratchRect.width(), cy, r * 0.65f, k, 0.65f * eff, 0.85f);
        RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, scratchRect.right - p * scratchRect.width(), cy, r * 0.55f, k, 0.50f * eff, 0.85f);
    }
}
