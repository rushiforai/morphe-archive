package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

/** Unified lazy-allocating waveform engine shared by {@link RamblerWaveformRuntime} and {@link RamblerWaveformPreviewView}. */
final class RamblerWaveformEngine {
    private HexDotScopeSimulation dotScopeSimulation;
    private HexDotScopeRenderer dotScopeRenderer;
    private HexAndroidWaveSimulation androidWaveSimulation;
    private HexAndroidWaveRenderer androidWaveRenderer;
    private GboardDefaultBarRenderer stockBarRenderer;
    private RamblerLiquidRibbonRenderer liquidRibbonRenderer;
    private RamblerSpectrumBarsRenderer spectrumBarsRenderer;
    private RamblerAuroraWaveRenderer auroraWaveRenderer;
    private RamblerVoiceFilamentRenderer voiceFilamentRenderer;
    private RamblerParticleStreamRenderer particleStreamRenderer;
    private RamblerProcessingEffectsRenderer processingEffectsRenderer;
    private RamblerAiBrandWaveformRenderer aiBrandRenderer;
    private RamblerFullAreaWaveformRenderer fullAreaRenderer;
    private RamblerWaveformPrimitives.GaussianCloudCache ambientCloudCache;

    private final RamblerWaveformPrimitives.SymmetricLinearCache sweepGradCache =
            new RamblerWaveformPrimitives.SymmetricLinearCache(new float[]{0f, 0.25f, 0.50f, 0.75f, 1f}, 0.65f);
    private final Paint sweepPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Path sweepClipPath = new Path();
    private final RectF sweepClipRect = new RectF();
    private final float[] sweepClipRadii = new float[8], sweepBaseRgb = new float[3], sweepCoreRgb = new float[3], sweepHsv = new float[3];
    private final Matrix sweepMatrix = new Matrix();
    private boolean lastFrameUsedDotScope;
    private float ambientPhase;

    void resetForPreviewChange(String prevL, String nextL, String prevP, String nextP, HexDotScopeSimulation.Stage activeStage) {
        if (!equals(prevL, nextL)) {
            if (androidWaveSimulation != null) androidWaveSimulation.reset();
            if (liquidRibbonRenderer != null) liquidRibbonRenderer.reset();
            if (spectrumBarsRenderer != null) spectrumBarsRenderer.reset();
            if (auroraWaveRenderer != null) auroraWaveRenderer.reset();
            if (voiceFilamentRenderer != null) voiceFilamentRenderer.reset();
            if (particleStreamRenderer != null) particleStreamRenderer.reset();
            if (aiBrandRenderer != null) aiBrandRenderer.reset();
            if (fullAreaRenderer != null) fullAreaRenderer.reset();
        }
        if (!equals(prevP, nextP)) {
            if (processingEffectsRenderer != null) processingEffectsRenderer.reset();
            if (aiBrandRenderer != null) aiBrandRenderer.reset();
            if (fullAreaRenderer != null) fullAreaRenderer.reset();
        }
        if (dotScopeSimulation != null && activeStage != null) dotScopeSimulation.resetForNewSession(false);
        lastFrameUsedDotScope = false;
    }

    void configureDotScopeIfPresent(int widthPx, int heightPx, float density, float dotSpacingDp) {
        if (dotScopeSimulation != null) dotScopeSimulation.configureForBounds(widthPx, heightPx, density, dotSpacingDp);
    }

    private static boolean equals(String a, String b) { return a == null ? b == null : a.equals(b); }

    boolean drawFrame(Canvas canvas, Rect bounds, float density, float cornerRadiusPx, float leadingInsetDp,
            float trailingInsetDp, float windowFadeDp, boolean isDark, int themeAccent,
            RamblerWaveformSettings.SettingsSnapshot settings, HexDotScopeSimulation.Stage stage,
            float dtSeconds, float level01, float loudnessDb, float externalOpacity, boolean reduceMotion, float commitSweepProgress) {
        if (canvas == null || bounds == null || settings == null || bounds.width() <= 4 || bounds.height() <= 4) return false;
        float clampedOpacity = RamblerWaveformPrimitives.clamp(externalOpacity, 0f, 1f);
        if (clampedOpacity <= 0.002f) return false;
        if (settings.isGboardDefault()) {
            lastFrameUsedDotScope = false;
            if (stockBarRenderer == null) stockBarRenderer = new GboardDefaultBarRenderer();
            return stockBarRenderer.draw(canvas, bounds, density, themeAccent, level01, clampedOpacity,
                    stage == HexDotScopeSimulation.Stage.PROCESSING, settings.isStockGradient());
        }
        boolean isRec = stage == HexDotScopeSimulation.Stage.RECORDING;
        String activeStyle = isRec ? settings.getListeningStyle() : settings.getProcessingStyle();
        if (settings.isFullBarGlowEnabled() && !RamblerWaveformSettings.isBrandStyle(activeStyle) && !RamblerWaveformSettings.isFullAreaStyle(activeStyle)) {
            drawClassicFullAreaAmbientBackdrop(canvas, bounds, cornerRadiusPx, isDark, themeAccent, settings, !isRec, dtSeconds, level01, clampedOpacity, reduceMotion);
        }
        boolean painted;
        if (isRec) {
            String l = settings.getListeningStyle();
            lastFrameUsedDotScope = false;
            if (RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE.equals(l)) {
                if (androidWaveSimulation == null) androidWaveSimulation = new HexAndroidWaveSimulation();
                if (androidWaveRenderer == null) androidWaveRenderer = new HexAndroidWaveRenderer();
                androidWaveSimulation.advance(dtSeconds, level01, settings.getVoiceResponse(), reduceMotion);
                painted = androidWaveRenderer.draw(canvas, bounds, density, cornerRadiusPx, leadingInsetDp, trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, androidWaveSimulation, clampedOpacity);
            } else if (RamblerWaveformSettings.LISTENING_LIQUID_RIBBON.equals(l)) {
                if (liquidRibbonRenderer == null) liquidRibbonRenderer = new RamblerLiquidRibbonRenderer();
                painted = liquidRibbonRenderer.draw(canvas, bounds, density, cornerRadiusPx, leadingInsetDp, trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, dtSeconds, level01, clampedOpacity, reduceMotion);
            } else if (RamblerWaveformSettings.LISTENING_SPECTRUM_BARS.equals(l)) {
                if (spectrumBarsRenderer == null) spectrumBarsRenderer = new RamblerSpectrumBarsRenderer();
                painted = spectrumBarsRenderer.draw(canvas, bounds, density, cornerRadiusPx, leadingInsetDp, trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, dtSeconds, level01, clampedOpacity, reduceMotion);
            } else if (RamblerWaveformSettings.LISTENING_AURORA_WAVE.equals(l)) {
                if (auroraWaveRenderer == null) auroraWaveRenderer = new RamblerAuroraWaveRenderer();
                painted = auroraWaveRenderer.draw(canvas, bounds, density, cornerRadiusPx, leadingInsetDp, trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, dtSeconds, level01, clampedOpacity, reduceMotion);
            } else if (RamblerWaveformSettings.LISTENING_VOICE_FILAMENT.equals(l)) {
                if (voiceFilamentRenderer == null) voiceFilamentRenderer = new RamblerVoiceFilamentRenderer();
                painted = voiceFilamentRenderer.draw(canvas, bounds, density, cornerRadiusPx, leadingInsetDp, trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, dtSeconds, level01, clampedOpacity, reduceMotion);
            } else if (RamblerWaveformSettings.LISTENING_PARTICLE_STREAM.equals(l)) {
                if (particleStreamRenderer == null) particleStreamRenderer = new RamblerParticleStreamRenderer();
                painted = particleStreamRenderer.draw(canvas, bounds, density, cornerRadiusPx, leadingInsetDp, trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, dtSeconds, level01, clampedOpacity, reduceMotion);
            } else if (RamblerWaveformSettings.isFullAreaStyle(l)) {
                if (fullAreaRenderer == null) fullAreaRenderer = new RamblerFullAreaWaveformRenderer();
                painted = fullAreaRenderer.drawListening(canvas, bounds, density, cornerRadiusPx, leadingInsetDp, trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, dtSeconds, level01, clampedOpacity, reduceMotion);
            } else if (RamblerWaveformSettings.isBrandStyle(l)) {
                if (aiBrandRenderer == null) aiBrandRenderer = new RamblerAiBrandWaveformRenderer();
                painted = aiBrandRenderer.drawListening(canvas, bounds, density, cornerRadiusPx, leadingInsetDp, trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, dtSeconds, level01, clampedOpacity, reduceMotion);
            } else {
                painted = drawDotScope(canvas, bounds, density, cornerRadiusPx, leadingInsetDp, trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, stage, dtSeconds, loudnessDb, clampedOpacity, reduceMotion, false);
                lastFrameUsedDotScope = true;
            }
        } else if (RamblerWaveformSettings.isFullAreaStyle(settings.getProcessingStyle())) {
            if (fullAreaRenderer == null) fullAreaRenderer = new RamblerFullAreaWaveformRenderer();
            painted = fullAreaRenderer.drawProcessing(canvas, bounds, density, cornerRadiusPx, leadingInsetDp, trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, dtSeconds, clampedOpacity, reduceMotion);
            lastFrameUsedDotScope = false;
        } else if (settings.isHexDotScopeProcessing()) {
            painted = drawDotScope(canvas, bounds, density, cornerRadiusPx, leadingInsetDp, trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, stage, dtSeconds, loudnessDb, clampedOpacity, reduceMotion, !lastFrameUsedDotScope);
            lastFrameUsedDotScope = true;
        } else {
            if (processingEffectsRenderer == null) processingEffectsRenderer = new RamblerProcessingEffectsRenderer();
            painted = processingEffectsRenderer.draw(canvas, bounds, density, cornerRadiusPx, leadingInsetDp, trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, dtSeconds, clampedOpacity, reduceMotion);
            lastFrameUsedDotScope = false;
        }
        if (painted && !reduceMotion && commitSweepProgress > 0.001f && commitSweepProgress < 0.999f) {
            drawCommitSweepOverlay(canvas, bounds, cornerRadiusPx, isDark, themeAccent, settings, clampedOpacity, commitSweepProgress);
        }
        return painted;
    }

    private boolean drawDotScope(Canvas canvas, Rect bounds, float density, float cornerRadiusPx, float leadingInsetDp,
            float trailingInsetDp, float windowFadeDp, boolean isDark, int themeAccent, RamblerWaveformSettings.SettingsSnapshot settings,
            HexDotScopeSimulation.Stage stage, float dtSeconds, float loudnessDb, float externalOpacity, boolean reduceMotion, boolean primeForHandoff) {
        if (dotScopeSimulation == null) dotScopeSimulation = new HexDotScopeSimulation();
        if (dotScopeRenderer == null) dotScopeRenderer = new HexDotScopeRenderer();
        dotScopeSimulation.configureForBounds(bounds.width(), bounds.height(), density, settings.getDotSpacingDp());
        dotScopeSimulation.setProcessingMode(settings.getProcessingMode());
        dotScopeSimulation.setVoiceResponse(settings.getVoiceResponse());
        if (primeForHandoff) dotScopeSimulation.primeVisibleForHandoff();
        dotScopeSimulation.advance(dtSeconds, stage, true, loudnessDb, reduceMotion);
        return dotScopeRenderer.draw(canvas, bounds, density, cornerRadiusPx, leadingInsetDp, trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, dotScopeSimulation, externalOpacity);
    }

    private void drawClassicFullAreaAmbientBackdrop(Canvas canvas, Rect bounds, float cornerRadiusPx, boolean isDark, int themeAccent,
            RamblerWaveformSettings.SettingsSnapshot settings, boolean isProcessing, float dtSeconds, float level01, float externalOpacity, boolean reduceMotion) {
        float glow = settings.getGlowIntensity();
        if (glow <= 0.01f) return;
        float slotAlpha = RamblerWaveformPrimitives.resolveEffectiveSlotPalette(isProcessing ? settings.getProcessingStyle() : settings.getListeningStyle(),
                isProcessing ? settings.getProcessingColorValue() : settings.getListeningColorValue(), isDark, themeAccent, isProcessing, sweepBaseRgb, sweepCoreRgb, sweepHsv);
        if (slotAlpha <= 0.002f) return;
        int baseRgb = HexDotScopeRenderer.packRgb(sweepBaseRgb[0], sweepBaseRgb[1], sweepBaseRgb[2]);
        int coreRgb = HexDotScopeRenderer.packRgb(sweepCoreRgb[0], sweepCoreRgb[1], sweepCoreRgb[2]);
        if (!reduceMotion) ambientPhase = RamblerWaveformPrimitives.wrapPhase(ambientPhase + (Float.isFinite(dtSeconds) && dtSeconds > 0f ? Math.min(dtSeconds, 0.05f) : 0f) * 1.15f, RamblerWaveformPrimitives.TAU * 32f);
        float t = reduceMotion ? 0.85f : ambientPhase, boost = isProcessing ? 0.45f : RamblerWaveformPrimitives.clamp(Float.isFinite(level01) ? level01 : 0f, 0f, 1f);
        float alpha = (isDark ? 0.16f : 0.10f) * (0.72f + 0.42f * boost) * Math.min(1.5f, glow) * externalOpacity * slotAlpha;
        if (alpha <= 0.004f) return;
        if (ambientCloudCache == null) ambientCloudCache = new RamblerWaveformPrimitives.GaussianCloudCache();
        float w = bounds.width(), h = bounds.height(), cy = bounds.top + h * 0.52f;
        boolean clipped = cornerRadiusPx > 0.5f;
        int save = clipped ? HexDotScopeRenderer.clipBottomRoundedCorners(canvas, bounds, cornerRadiusPx, sweepClipPath, sweepClipRect, sweepClipRadii) : 0;
        try {
            ambientCloudCache.drawCloud(canvas, sweepPaint, sweepMatrix, sweepClipRect, bounds.left + w * (0.18f + 0.09f * (float) Math.sin(t)), cy, w * 0.28f, h * 0.86f, baseRgb, alpha);
            ambientCloudCache.drawCloud(canvas, sweepPaint, sweepMatrix, sweepClipRect, bounds.left + w * (0.50f + 0.11f * (float) Math.cos(t * 0.82f)), cy, w * 0.34f, h * 0.92f, coreRgb, alpha * 0.78f);
            ambientCloudCache.drawCloud(canvas, sweepPaint, sweepMatrix, sweepClipRect, bounds.left + w * (0.82f - 0.09f * (float) Math.sin(t * 0.91f)), cy, w * 0.28f, h * 0.86f, baseRgb, alpha);
        } finally { if (clipped) canvas.restoreToCount(save); }
    }

    private void drawCommitSweepOverlay(Canvas canvas, Rect bounds, float cornerRadiusPx, boolean isDark, int themeAccent,
            RamblerWaveformSettings.SettingsSnapshot settings, float externalOpacity, float progress) {
        float slotAlpha = RamblerWaveformPrimitives.resolveEffectiveSlotPalette(settings.getProcessingStyle(), settings.getProcessingColorValue(), isDark, themeAccent, true, sweepBaseRgb, sweepCoreRgb, sweepHsv);
        int coreRgb = HexDotScopeRenderer.packRgb(sweepCoreRgb[0], sweepCoreRgb[1], sweepCoreRgb[2]);
        int alphaByte = RamblerWaveformPrimitives.toAlphaByte((isDark ? 0.42f : 0.28f) * (float) Math.sin(progress * Math.PI) * externalOpacity * slotAlpha, 0.72f);
        if (alphaByte < 2) return;
        LinearGradient grad = sweepGradCache.get(coreRgb, coreRgb, alphaByte);
        float w = bounds.width(), bandW = Math.max(24f, w * 0.34f), sweepX = bounds.left - bandW * 0.5f + progress * (w + bandW);
        sweepMatrix.setScale(bandW, 1f); sweepMatrix.postTranslate(sweepX - bandW * 0.5f, 0f); grad.setLocalMatrix(sweepMatrix); sweepPaint.setShader(grad);
        boolean clipped = cornerRadiusPx > 0.5f;
        int save = clipped ? HexDotScopeRenderer.clipBottomRoundedCorners(canvas, bounds, cornerRadiusPx, sweepClipPath, sweepClipRect, sweepClipRadii) : 0;
        try { canvas.drawRect(bounds.left, bounds.top, bounds.right, bounds.bottom, sweepPaint); } finally { if (clipped) canvas.restoreToCount(save); }
    }
}
