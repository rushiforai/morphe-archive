package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

/**
 * Unified lazy-allocating waveform rendering engine shared by {@link RamblerWaveformRuntime}
 * and {@link RamblerWaveformPreviewView}. Individual renderers stay {@code null} until first
 * drawn, and active drawing incurs zero per-frame heap allocations on API 26+ {@link Canvas}.
 */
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
    private RamblerAiBrandWaveformRenderer aiBrandRenderer;
    private RamblerProcessingEffectsRenderer processingEffectsRenderer;

    private final Paint sweepPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Matrix sweepMatrix = new Matrix();
    private final Path sweepClipPath = new Path();
    private final RectF sweepClipRect = new RectF();
    private final float[] sweepClipRadii = new float[8];
    private final float[] sweepBaseRgb = new float[3], sweepCoreRgb = new float[3], sweepHsv = new float[3];
    private final RamblerWaveformPrimitives.SymmetricLinearCache sweepGradCache =
            new RamblerWaveformPrimitives.SymmetricLinearCache(RamblerWaveformPrimitives.POS_5_EVEN, 0.48f);

    private boolean lastFrameUsedDotScope;

    void resetForPreviewChange(
            String prevListening, String nextListening, String prevProcessing, String nextProcessing,
            HexDotScopeSimulation.Stage activeStage) {
        if (prevListening != null && !prevListening.equals(nextListening)) {
            if (androidWaveSimulation != null) androidWaveSimulation.reset();
            if (liquidRibbonRenderer != null) liquidRibbonRenderer.reset();
            if (spectrumBarsRenderer != null) spectrumBarsRenderer.reset();
            if (auroraWaveRenderer != null) auroraWaveRenderer.reset();
            if (voiceFilamentRenderer != null) voiceFilamentRenderer.reset();
            if (particleStreamRenderer != null) particleStreamRenderer.reset();
            if (aiBrandRenderer != null) aiBrandRenderer.reset();
        }
        if (prevProcessing != null && !prevProcessing.equals(nextProcessing)) {
            if (processingEffectsRenderer != null) processingEffectsRenderer.reset();
            if (dotScopeSimulation != null && activeStage == HexDotScopeSimulation.Stage.PROCESSING) {
                dotScopeSimulation.resetForNewSession(false);
                dotScopeSimulation.primeVisibleForHandoff();
            }
        }
    }

    void configureDotScopeIfPresent(int widthPx, int heightPx, float density, float dotSpacingDp) {
        if (dotScopeSimulation != null && widthPx > 8 && heightPx > 8) {
            dotScopeSimulation.configureForBounds(widthPx, heightPx, density, dotSpacingDp);
        }
    }

    boolean drawFrame(
            Canvas canvas, Rect bounds, float density, float cornerRadiusPx,
            float leadingInsetDp, float trailingInsetDp, float windowFadeDp,
            boolean isDark, int themeAccent, RamblerWaveformSettings.SettingsSnapshot settings,
            HexDotScopeSimulation.Stage stage, float dtSeconds, float level01, float loudnessDb,
            float externalOpacity, boolean reduceMotion, float commitSweepProgress) {
        if (canvas == null || bounds == null || settings == null || bounds.width() <= 4 || bounds.height() <= 4) {
            return false;
        }
        float clampedOpacity = RamblerWaveformPrimitives.clamp(externalOpacity, 0.0f, 1.0f);
        if (clampedOpacity <= 0.002f) {
            return false;
        }

        if (settings.isGboardDefault()) {
            lastFrameUsedDotScope = false;
            if (stockBarRenderer == null) stockBarRenderer = new GboardDefaultBarRenderer();
            return stockBarRenderer.draw(canvas, bounds, density, themeAccent, level01, clampedOpacity,
                    stage == HexDotScopeSimulation.Stage.PROCESSING, settings.isStockGradient());
        }

        boolean painted;
        if (stage == HexDotScopeSimulation.Stage.RECORDING) {
            String listening = settings.getListeningStyle();
            lastFrameUsedDotScope = false;
            if (RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE.equals(listening)) {
                if (androidWaveSimulation == null) androidWaveSimulation = new HexAndroidWaveSimulation();
                if (androidWaveRenderer == null) androidWaveRenderer = new HexAndroidWaveRenderer();
                androidWaveSimulation.advance(dtSeconds, level01, settings.getVoiceResponse(), reduceMotion);
                painted = androidWaveRenderer.draw(canvas, bounds, density, cornerRadiusPx,
                        leadingInsetDp, trailingInsetDp, windowFadeDp, isDark, themeAccent,
                        settings, androidWaveSimulation, clampedOpacity);
            } else if (RamblerWaveformSettings.LISTENING_LIQUID_RIBBON.equals(listening)) {
                if (liquidRibbonRenderer == null) liquidRibbonRenderer = new RamblerLiquidRibbonRenderer();
                painted = liquidRibbonRenderer.draw(canvas, bounds, density, cornerRadiusPx, leadingInsetDp,
                        trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, dtSeconds, level01, clampedOpacity, reduceMotion);
            } else if (RamblerWaveformSettings.LISTENING_SPECTRUM_BARS.equals(listening)) {
                if (spectrumBarsRenderer == null) spectrumBarsRenderer = new RamblerSpectrumBarsRenderer();
                painted = spectrumBarsRenderer.draw(canvas, bounds, density, cornerRadiusPx, leadingInsetDp,
                        trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, dtSeconds, level01, clampedOpacity, reduceMotion);
            } else if (RamblerWaveformSettings.LISTENING_AURORA_WAVE.equals(listening)) {
                if (auroraWaveRenderer == null) auroraWaveRenderer = new RamblerAuroraWaveRenderer();
                painted = auroraWaveRenderer.draw(canvas, bounds, density, cornerRadiusPx, leadingInsetDp,
                        trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, dtSeconds, level01, clampedOpacity, reduceMotion);
            } else if (RamblerWaveformSettings.LISTENING_VOICE_FILAMENT.equals(listening)) {
                if (voiceFilamentRenderer == null) voiceFilamentRenderer = new RamblerVoiceFilamentRenderer();
                painted = voiceFilamentRenderer.draw(canvas, bounds, density, cornerRadiusPx, leadingInsetDp,
                        trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, dtSeconds, level01, clampedOpacity, reduceMotion);
            } else if (RamblerWaveformSettings.LISTENING_PARTICLE_STREAM.equals(listening)) {
                if (particleStreamRenderer == null) particleStreamRenderer = new RamblerParticleStreamRenderer();
                painted = particleStreamRenderer.draw(canvas, bounds, density, cornerRadiusPx, leadingInsetDp,
                        trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, dtSeconds, level01, clampedOpacity, reduceMotion);
            } else if (RamblerWaveformSettings.isBrandStyle(listening)) {
                if (aiBrandRenderer == null) aiBrandRenderer = new RamblerAiBrandWaveformRenderer();
                painted = aiBrandRenderer.drawListening(canvas, bounds, density, cornerRadiusPx, leadingInsetDp,
                        trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, dtSeconds, level01, clampedOpacity, reduceMotion);
            } else {
                painted = drawDotScope(canvas, bounds, density, cornerRadiusPx, leadingInsetDp, trailingInsetDp,
                        windowFadeDp, isDark, themeAccent, settings, stage, dtSeconds, loudnessDb, clampedOpacity, reduceMotion, false);
                lastFrameUsedDotScope = true;
            }
        } else if (settings.isHexDotScopeProcessing()) {
            painted = drawDotScope(canvas, bounds, density, cornerRadiusPx, leadingInsetDp, trailingInsetDp,
                    windowFadeDp, isDark, themeAccent, settings, stage, dtSeconds, loudnessDb, clampedOpacity, reduceMotion, !lastFrameUsedDotScope);
            lastFrameUsedDotScope = true;
        } else {
            if (processingEffectsRenderer == null) processingEffectsRenderer = new RamblerProcessingEffectsRenderer();
            painted = processingEffectsRenderer.draw(canvas, bounds, density, cornerRadiusPx, leadingInsetDp,
                    trailingInsetDp, windowFadeDp, isDark, themeAccent, settings, dtSeconds, clampedOpacity, reduceMotion);
            lastFrameUsedDotScope = false;
        }

        if (painted && !reduceMotion && commitSweepProgress > 0.001f && commitSweepProgress < 0.999f) {
            drawCommitSweepOverlay(canvas, bounds, cornerRadiusPx, isDark, themeAccent, settings, clampedOpacity, commitSweepProgress);
        }
        return painted;
    }

    private boolean drawDotScope(
            Canvas canvas, Rect bounds, float density, float cornerRadiusPx,
            float leadingInsetDp, float trailingInsetDp, float windowFadeDp,
            boolean isDark, int themeAccent, RamblerWaveformSettings.SettingsSnapshot settings,
            HexDotScopeSimulation.Stage stage, float dtSeconds, float loudnessDb,
            float externalOpacity, boolean reduceMotion, boolean primeForHandoff) {
        if (dotScopeSimulation == null) dotScopeSimulation = new HexDotScopeSimulation();
        if (dotScopeRenderer == null) dotScopeRenderer = new HexDotScopeRenderer();
        dotScopeSimulation.configureForBounds(bounds.width(), bounds.height(), density, settings.getDotSpacingDp());
        dotScopeSimulation.setProcessingMode(settings.getProcessingMode());
        dotScopeSimulation.setVoiceResponse(settings.getVoiceResponse());
        if (primeForHandoff) {
            dotScopeSimulation.primeVisibleForHandoff();
        }
        dotScopeSimulation.advance(dtSeconds, stage, true, loudnessDb, reduceMotion);
        return dotScopeRenderer.draw(canvas, bounds, density, cornerRadiusPx, leadingInsetDp, trailingInsetDp,
                windowFadeDp, isDark, themeAccent, settings, dotScopeSimulation, externalOpacity);
    }

    private void drawCommitSweepOverlay(
            Canvas canvas, Rect bounds, float cornerRadiusPx, boolean isDark, int themeAccent,
            RamblerWaveformSettings.SettingsSnapshot settings, float externalOpacity, float progress) {
        float slotAlpha = RamblerWaveformPrimitives.resolveEffectiveSlotPalette(
                settings.getProcessingStyle(), settings.getProcessingColorValue(), isDark, themeAccent, true,
                sweepBaseRgb, sweepCoreRgb, sweepHsv);
        int coreRgb = HexDotScopeRenderer.packRgb(sweepCoreRgb[0], sweepCoreRgb[1], sweepCoreRgb[2]);
        float peakAlpha = (isDark ? 0.42f : 0.28f) * (float) Math.sin(progress * Math.PI) * externalOpacity * slotAlpha;
        int alphaByte = RamblerWaveformPrimitives.toAlphaByte(peakAlpha, 0.72f);
        if (alphaByte < 2) {
            return;
        }
        LinearGradient grad = sweepGradCache.get(coreRgb, coreRgb, alphaByte);
        float w = bounds.width(), bandW = Math.max(24.0f, w * 0.34f);
        float sweepX = bounds.left - bandW * 0.5f + progress * (w + bandW);
        sweepMatrix.setScale(bandW, 1.0f);
        sweepMatrix.postTranslate(sweepX - bandW * 0.5f, 0.0f);
        grad.setLocalMatrix(sweepMatrix);
        sweepPaint.setShader(grad);

        boolean clipped = cornerRadiusPx > 0.5f;
        int saveCount = clipped
                ? HexDotScopeRenderer.clipBottomRoundedCorners(canvas, bounds, cornerRadiusPx, sweepClipPath, sweepClipRect, sweepClipRadii)
                : 0;
        try {
            canvas.drawRect(bounds.left, bounds.top, bounds.right, bounds.bottom, sweepPaint);
        } finally {
            if (clipped) {
                canvas.restoreToCount(saveCount);
            }
        }
    }
}
