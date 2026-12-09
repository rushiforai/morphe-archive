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
 * Unified lazy-allocating waveform rendering engine shared by {@link RamblerWaveformRuntime}
 * (API 29–36 live dictation bars) and {@link RamblerWaveformPreviewView} (settings &amp; pickers).
 *
 * <p>Individual style renderers remain {@code null} until first drawn so idle memory stays near
 * zero, while active drawing performs zero per-frame heap allocations on API 26+ {@link Canvas}.</p>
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

    // Pre-allocated commit sweep overlay primitives (zero alloc/frame)
    private final Paint sweepPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix sweepMatrix = new Matrix();
    private final Path sweepClipPath = new Path();
    private final RectF sweepClipRect = new RectF();
    private final float[] sweepClipRadii = new float[8];
    private final float[] sweepBaseRgb = new float[3];
    private final float[] sweepCoreRgb = new float[3];
    private final float[] sweepHsvScratch = new float[3];
    private final int[] sweepColors = new int[5];
    private final float[] sweepPositions = {0.0f, 0.25f, 0.50f, 0.75f, 1.0f};
    private LinearGradient cachedSweepGradient;
    private int cachedSweepCoreRgb = -1;
    private int cachedSweepAlpha = -1;

    private boolean lastFrameUsedDotScope = false;

    RamblerWaveformEngine() {
        sweepPaint.setStyle(Paint.Style.FILL);
    }

    void resetForPreviewChange(
            String prevListening,
            String nextListening,
            String prevProcessing,
            String nextProcessing,
            HexDotScopeSimulation.Stage activeStage) {
        boolean listeningChanged = prevListening != null && !prevListening.equals(nextListening);
        boolean processingChanged = prevProcessing != null && !prevProcessing.equals(nextProcessing);
        if (listeningChanged) {
            if (androidWaveSimulation != null) {
                androidWaveSimulation.reset();
            }
            if (liquidRibbonRenderer != null) {
                liquidRibbonRenderer.reset();
            }
            if (spectrumBarsRenderer != null) {
                spectrumBarsRenderer.reset();
            }
            if (auroraWaveRenderer != null) {
                auroraWaveRenderer.reset();
            }
            if (voiceFilamentRenderer != null) {
                voiceFilamentRenderer.reset();
            }
            if (particleStreamRenderer != null) {
                particleStreamRenderer.reset();
            }
            if (aiBrandRenderer != null) {
                aiBrandRenderer.reset();
            }
        }
        if (processingChanged) {
            if (processingEffectsRenderer != null) {
                processingEffectsRenderer.reset();
            }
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
            Canvas canvas,
            Rect bounds,
            float density,
            float cornerRadiusPx,
            float leadingInsetDp,
            float trailingInsetDp,
            float windowFadeDp,
            boolean isDark,
            int themeAccent,
            RamblerWaveformSettings.SettingsSnapshot settings,
            HexDotScopeSimulation.Stage stage,
            float dtSeconds,
            float level01,
            float loudnessDb,
            float externalOpacity,
            boolean reduceMotion,
            float commitSweepProgress) {
        if (canvas == null || bounds == null || settings == null) {
            return false;
        }
        if (bounds.width() <= 4 || bounds.height() <= 4) {
            return false;
        }
        float clampedOpacity = HexDotScopeSimulation.clamp(externalOpacity, 0.0f, 1.0f);
        if (clampedOpacity <= 0.002f) {
            return false;
        }

        if (settings.isGboardDefault()) {
            lastFrameUsedDotScope = false;
            boolean processing = stage == HexDotScopeSimulation.Stage.PROCESSING;
            return ensureStockBarRenderer().draw(
                    canvas,
                    bounds,
                    density,
                    themeAccent,
                    level01,
                    clampedOpacity,
                    processing,
                    settings.isStockGradient());
        }

        boolean painted;
        if (stage == HexDotScopeSimulation.Stage.RECORDING) {
            String listening = settings.getListeningStyle();
            if (RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE.equals(listening)) {
                painted = drawDotScope(
                        canvas, bounds, density, cornerRadiusPx,
                        leadingInsetDp, trailingInsetDp, windowFadeDp,
                        isDark, themeAccent, settings, stage, dtSeconds,
                        loudnessDb, clampedOpacity, reduceMotion, false);
                lastFrameUsedDotScope = true;
            } else if (RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE.equals(listening)) {
                HexAndroidWaveSimulation waveSim = ensureAndroidWaveSimulation();
                waveSim.advance(dtSeconds, level01, settings.getVoiceResponse(), reduceMotion);
                painted = ensureAndroidWaveRenderer().draw(
                        canvas, bounds, density, cornerRadiusPx,
                        leadingInsetDp, trailingInsetDp, windowFadeDp,
                        isDark, themeAccent, settings, waveSim, clampedOpacity);
                lastFrameUsedDotScope = false;
            } else if (RamblerWaveformSettings.LISTENING_LIQUID_RIBBON.equals(listening)) {
                painted = ensureLiquidRibbonRenderer().draw(
                        canvas, bounds, density, cornerRadiusPx,
                        leadingInsetDp, trailingInsetDp, windowFadeDp,
                        isDark, themeAccent, settings, dtSeconds, level01,
                        clampedOpacity, reduceMotion);
                lastFrameUsedDotScope = false;
            } else if (RamblerWaveformSettings.LISTENING_SPECTRUM_BARS.equals(listening)) {
                painted = ensureSpectrumBarsRenderer().draw(
                        canvas, bounds, density, cornerRadiusPx,
                        leadingInsetDp, trailingInsetDp, windowFadeDp,
                        isDark, themeAccent, settings, dtSeconds, level01,
                        clampedOpacity, reduceMotion);
                lastFrameUsedDotScope = false;
            } else if (RamblerWaveformSettings.LISTENING_AURORA_WAVE.equals(listening)) {
                painted = ensureAuroraWaveRenderer().draw(
                        canvas, bounds, density, cornerRadiusPx,
                        leadingInsetDp, trailingInsetDp, windowFadeDp,
                        isDark, themeAccent, settings, dtSeconds, level01,
                        clampedOpacity, reduceMotion);
                lastFrameUsedDotScope = false;
            } else if (RamblerWaveformSettings.LISTENING_VOICE_FILAMENT.equals(listening)) {
                painted = ensureVoiceFilamentRenderer().draw(
                        canvas, bounds, density, cornerRadiusPx,
                        leadingInsetDp, trailingInsetDp, windowFadeDp,
                        isDark, themeAccent, settings, dtSeconds, level01,
                        clampedOpacity, reduceMotion);
                lastFrameUsedDotScope = false;
            } else if (RamblerWaveformSettings.LISTENING_PARTICLE_STREAM.equals(listening)) {
                painted = ensureParticleStreamRenderer().draw(
                        canvas, bounds, density, cornerRadiusPx,
                        leadingInsetDp, trailingInsetDp, windowFadeDp,
                        isDark, themeAccent, settings, dtSeconds, level01,
                        clampedOpacity, reduceMotion);
                lastFrameUsedDotScope = false;
            } else if (RamblerWaveformSettings.isBrandStyle(listening)) {
                painted = ensureAiBrandRenderer().drawListening(
                        canvas, bounds, density, cornerRadiusPx,
                        leadingInsetDp, trailingInsetDp, windowFadeDp,
                        isDark, themeAccent, settings, dtSeconds, level01,
                        clampedOpacity, reduceMotion);
                lastFrameUsedDotScope = false;
            } else {
                painted = drawDotScope(
                        canvas, bounds, density, cornerRadiusPx,
                        leadingInsetDp, trailingInsetDp, windowFadeDp,
                        isDark, themeAccent, settings, stage, dtSeconds,
                        loudnessDb, clampedOpacity, reduceMotion, false);
                lastFrameUsedDotScope = true;
            }
        } else {
            // Stage.PROCESSING or Stage.DONE (collapsing)
            if (settings.isHexDotScopeProcessing()) {
                boolean needsPrime = !lastFrameUsedDotScope;
                painted = drawDotScope(
                        canvas, bounds, density, cornerRadiusPx,
                        leadingInsetDp, trailingInsetDp, windowFadeDp,
                        isDark, themeAccent, settings, stage, dtSeconds,
                        loudnessDb, clampedOpacity, reduceMotion, needsPrime);
                lastFrameUsedDotScope = true;
            } else {
                painted = ensureProcessingEffectsRenderer().draw(
                        canvas, bounds, density, cornerRadiusPx,
                        leadingInsetDp, trailingInsetDp, windowFadeDp,
                        isDark, themeAccent, settings, dtSeconds,
                        clampedOpacity, reduceMotion);
                lastFrameUsedDotScope = false;
            }
        }

        if (painted
                && !reduceMotion
                && commitSweepProgress > 0.001f
                && commitSweepProgress < 0.999f) {
            drawCommitSweepOverlay(
                    canvas, bounds, cornerRadiusPx, isDark, themeAccent,
                    settings, clampedOpacity, commitSweepProgress);
        }
        return painted;
    }

    private boolean drawDotScope(
            Canvas canvas,
            Rect bounds,
            float density,
            float cornerRadiusPx,
            float leadingInsetDp,
            float trailingInsetDp,
            float windowFadeDp,
            boolean isDark,
            int themeAccent,
            RamblerWaveformSettings.SettingsSnapshot settings,
            HexDotScopeSimulation.Stage stage,
            float dtSeconds,
            float loudnessDb,
            float externalOpacity,
            boolean reduceMotion,
            boolean primeForHandoff) {
        HexDotScopeSimulation sim = ensureDotScopeSimulation();
        sim.configureForBounds(bounds.width(), bounds.height(), density, settings.getDotSpacingDp());
        sim.setProcessingMode(settings.getProcessingMode());
        sim.setVoiceResponse(settings.getVoiceResponse());
        if (primeForHandoff) {
            sim.primeVisibleForHandoff();
        }
        sim.advance(dtSeconds, stage, true, loudnessDb, reduceMotion);
        return ensureDotScopeRenderer().draw(
                canvas,
                bounds,
                density,
                cornerRadiusPx,
                leadingInsetDp,
                trailingInsetDp,
                windowFadeDp,
                isDark,
                themeAccent,
                settings,
                sim,
                externalOpacity);
    }

    private void drawCommitSweepOverlay(
            Canvas canvas,
            Rect bounds,
            float cornerRadiusPx,
            boolean isDark,
            int themeAccent,
            RamblerWaveformSettings.SettingsSnapshot settings,
            float externalOpacity,
            float progress) {
        float slotAlpha;
        String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(
                settings.getProcessingStyle(), settings.getProcessingColorValue());
        if (effectiveBrand != null) {
            RamblerAiBrandWaveformRenderer.resolveBrandPaletteById(
                    effectiveBrand, isDark, true, sweepBaseRgb, sweepCoreRgb);
            slotAlpha = 1.0f;
        } else {
            slotAlpha = HexDotScopeRenderer.resolveSlotColors(
                    settings.getProcessingColorValue(),
                    isDark,
                    themeAccent,
                    true,
                    sweepBaseRgb,
                    sweepCoreRgb,
                    sweepHsvScratch);
        }
        int coreRgb = HexDotScopeRenderer.packRgb(sweepCoreRgb[0], sweepCoreRgb[1], sweepCoreRgb[2]);
        float envelope = (float) Math.sin(progress * Math.PI);
        float peakAlpha = HexDotScopeSimulation.clamp(
                (isDark ? 0.42f : 0.28f) * envelope * externalOpacity * slotAlpha, 0.0f, 0.72f);
        int alphaByte = Math.round(255.0f * peakAlpha);
        if (alphaByte < 2) {
            return;
        }
        if (cachedSweepGradient == null
                || cachedSweepCoreRgb != coreRgb
                || cachedSweepAlpha != alphaByte) {
            int midAlpha = Math.round(alphaByte * 0.48f);
            sweepColors[0] = coreRgb;
            sweepColors[1] = (midAlpha << 24) | coreRgb;
            sweepColors[2] = (alphaByte << 24) | coreRgb;
            sweepColors[3] = (midAlpha << 24) | coreRgb;
            sweepColors[4] = coreRgb;
            cachedSweepGradient = new LinearGradient(
                    0.0f, 0.0f, 1.0f, 0.0f,
                    sweepColors, sweepPositions, Shader.TileMode.CLAMP);
            cachedSweepCoreRgb = coreRgb;
            cachedSweepAlpha = alphaByte;
        }
        float w = bounds.width();
        float bandW = Math.max(24.0f, w * 0.34f);
        float sweepX = bounds.left - bandW * 0.5f + progress * (w + bandW);
        sweepMatrix.reset();
        sweepMatrix.setScale(bandW, 1.0f);
        sweepMatrix.postTranslate(sweepX - bandW * 0.5f, 0.0f);
        cachedSweepGradient.setLocalMatrix(sweepMatrix);
        sweepPaint.setShader(cachedSweepGradient);

        int saveCount = 0;
        boolean clipped = cornerRadiusPx > 0.5f;
        if (clipped) {
            saveCount = HexDotScopeRenderer.clipBottomRoundedCorners(
                    canvas, bounds, cornerRadiusPx, sweepClipPath, sweepClipRect, sweepClipRadii);
        }
        try {
            canvas.drawRect(bounds.left, bounds.top, bounds.right, bounds.bottom, sweepPaint);
        } finally {
            if (clipped) {
                canvas.restoreToCount(saveCount);
            }
        }
    }

    private HexDotScopeSimulation ensureDotScopeSimulation() {
        if (dotScopeSimulation == null) {
            dotScopeSimulation = new HexDotScopeSimulation();
        }
        return dotScopeSimulation;
    }

    private HexDotScopeRenderer ensureDotScopeRenderer() {
        if (dotScopeRenderer == null) {
            dotScopeRenderer = new HexDotScopeRenderer();
        }
        return dotScopeRenderer;
    }

    private HexAndroidWaveSimulation ensureAndroidWaveSimulation() {
        if (androidWaveSimulation == null) {
            androidWaveSimulation = new HexAndroidWaveSimulation();
        }
        return androidWaveSimulation;
    }

    private HexAndroidWaveRenderer ensureAndroidWaveRenderer() {
        if (androidWaveRenderer == null) {
            androidWaveRenderer = new HexAndroidWaveRenderer();
        }
        return androidWaveRenderer;
    }

    private GboardDefaultBarRenderer ensureStockBarRenderer() {
        if (stockBarRenderer == null) {
            stockBarRenderer = new GboardDefaultBarRenderer();
        }
        return stockBarRenderer;
    }

    private RamblerLiquidRibbonRenderer ensureLiquidRibbonRenderer() {
        if (liquidRibbonRenderer == null) {
            liquidRibbonRenderer = new RamblerLiquidRibbonRenderer();
        }
        return liquidRibbonRenderer;
    }

    private RamblerSpectrumBarsRenderer ensureSpectrumBarsRenderer() {
        if (spectrumBarsRenderer == null) {
            spectrumBarsRenderer = new RamblerSpectrumBarsRenderer();
        }
        return spectrumBarsRenderer;
    }

    private RamblerAuroraWaveRenderer ensureAuroraWaveRenderer() {
        if (auroraWaveRenderer == null) {
            auroraWaveRenderer = new RamblerAuroraWaveRenderer();
        }
        return auroraWaveRenderer;
    }

    private RamblerVoiceFilamentRenderer ensureVoiceFilamentRenderer() {
        if (voiceFilamentRenderer == null) {
            voiceFilamentRenderer = new RamblerVoiceFilamentRenderer();
        }
        return voiceFilamentRenderer;
    }

    private RamblerParticleStreamRenderer ensureParticleStreamRenderer() {
        if (particleStreamRenderer == null) {
            particleStreamRenderer = new RamblerParticleStreamRenderer();
        }
        return particleStreamRenderer;
    }

    private RamblerAiBrandWaveformRenderer ensureAiBrandRenderer() {
        if (aiBrandRenderer == null) {
            aiBrandRenderer = new RamblerAiBrandWaveformRenderer();
        }
        return aiBrandRenderer;
    }

    private RamblerProcessingEffectsRenderer ensureProcessingEffectsRenderer() {
        if (processingEffectsRenderer == null) {
            processingEffectsRenderer = new RamblerProcessingEffectsRenderer();
        }
        return processingEffectsRenderer;
    }
}
