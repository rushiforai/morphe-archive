package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;
import android.graphics.SweepGradient;

/**
 * Zero-allocation API 26+ animated perimeter waveform border renderer for the Rambler Bangla
 * Floating Voice Toolbar (horizontal &amp; vertical rounded-rect pills) and Shrinkable Circular
 * Rambler+ Orb.
 *
 * <p>Supports all 9 Listening styles, all 7 Processing styles, the 280 ms celebratory Commit Sweep,
 * smooth attack/release voice envelopes, smooth idle fade-in/fade-out transitions, full slot color
 * resolution via {@link HexDotScopeRenderer#resolveSlotColors}, and {@code reduceMotion}.</p>
 */
public final class RamblerBorderWaveformRenderer {
    public static final int STAGE_IDLE = 0;
    public static final int STAGE_LISTENING = 1;
    public static final int STAGE_PROCESSING = 2;

    static final long COMMIT_SWEEP_DURATION_MS = 280L;

    private static final float TAU = HexDotScopeSimulation.TAU;
    private static final float FADE_IN_SECONDS = 0.14f;
    private static final float FADE_OUT_SECONDS = 0.18f;
    private static final float STAGE_CROSSFADE_SECONDS = 0.12f;
    private static final float MIN_VISIBLE_OPACITY = 0.008f;

    private static final int SPLINE_SAMPLES = 72;
    private static final int MAX_EQ_BARS = 56;
    private static final int WAVE_HISTORY = 48;
    private static final int MAX_PARTICLES = 44;

    private static final int GRADIENT_KIND_NONE = 0;
    private static final int GRADIENT_KIND_GLIF = 1;
    private static final int GRADIENT_KIND_AURORA = 2;
    private static final int GRADIENT_KIND_PRISM = 3;
    private static final int GRADIENT_KIND_GEMINI = 4;
    private static final int GRADIENT_KIND_CLAUDE = 5;
    private static final int GRADIENT_KIND_PERPLEXITY = 6;
    private static final int GRADIENT_KIND_SIRI = 7;
    private static final int GRADIENT_KIND_CUSTOM_HARMONIC = 8;

    // Google 4-color GLIF palette (seamless closed 5-stop loop)
    private static final int GLIF_BLUE = 0xFF4285F4;
    private static final int GLIF_RED = 0xFFEA4335;
    private static final int GLIF_YELLOW = 0xFFFBBC05;
    private static final int GLIF_GREEN = 0xFF34A853;

    private static final float[] GLIF_POSITIONS = {0.0f, 0.25f, 0.50f, 0.75f, 1.0f};
    private static final float[] GEMINI_6_POSITIONS = {0.0f, 0.20f, 0.40f, 0.60f, 0.80f, 1.0f};
    private static final float[] AURORA_POSITIONS = {0.0f, 0.24f, 0.50f, 0.76f, 1.0f};
    private static final float[] PRISM_POSITIONS = {
            0.0f, 0.16f, 0.34f, 0.50f, 0.68f, 0.84f, 1.0f
    };

    // Pre-allocated drawing primitives (strictly zero allocation per animated frame)
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shaderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path contourPath = new Path();
    private final Path segmentPath = new Path();
    private final Path wavePath = new Path();
    private final PathMeasure contourMeasure = new PathMeasure();
    private final RectF contourRect = new RectF();
    private final RectF scratchRect = new RectF();
    private final Matrix shaderMatrix = new Matrix();

    // Scratch buffers for perimeter sampling & closed splines
    private final float[] posScratch = new float[2];
    private final float[] tanScratch = new float[2];
    private final float[] normalScratch = new float[2];
    private final float[] splineX = new float[SPLINE_SAMPLES];
    private final float[] splineY = new float[SPLINE_SAMPLES];

    // Pre-allocated RGB/HSV color scratch buffers
    private final float[] listenBaseRgb = new float[3];
    private final float[] listenCoreRgb = new float[3];
    private final float[] processBaseRgb = new float[3];
    private final float[] processCoreRgb = new float[3];
    private final float[] frameBaseRgb = new float[3];
    private final float[] frameCoreRgb = new float[3];
    private final float[] sweepBaseRgb = new float[3];
    private final float[] sweepCoreRgb = new float[3];
    private final float[] hsvScratch = new float[3];
    private final float[] hsvAuxScratch = new float[3];
    private final int[] gradColors5 = new int[5];
    private final int[] gradColors6 = new int[6];
    private final int[] gradColors7 = new int[7];

    // Pre-allocated style simulation buffers
    private final float[] eqHeight = new float[MAX_EQ_BARS];
    private final float[] eqVel = new float[MAX_EQ_BARS];
    private final float[] eqPeak = new float[MAX_EQ_BARS];
    private final float[] eqHold = new float[MAX_EQ_BARS];

    private final float[] waveHistory = new float[WAVE_HISTORY];
    private int waveHead = 0;
    private float waveShiftAccum = 0.0f;

    private final float[] partU = new float[MAX_PARTICLES];
    private final float[] partRadial = new float[MAX_PARTICLES];
    private final float[] partSpeed = new float[MAX_PARTICLES];
    private final float[] partAge = new float[MAX_PARTICLES];
    private final float[] partMaxAge = new float[MAX_PARTICLES];
    private final float[] partSeed = new float[MAX_PARTICLES];
    private boolean particlesSeeded = false;
    private int rngState = 0x6D2B79F5;

    // Cached closed contour geometry
    private boolean geometryValid = false;
    private float cachedLeft = Float.NaN;
    private float cachedTop = Float.NaN;
    private float cachedWidth = Float.NaN;
    private float cachedHeight = Float.NaN;
    private float cachedCornerRadius = Float.NaN;
    private float cachedClampedRadius = 0.0f;
    private float cachedCx = 0.0f;
    private float cachedCy = 0.0f;
    private float cachedCircleRadius = 0.0f;
    private boolean cachedIsCircle = false;
    private boolean useAnalyticalPerimeter = false;
    private float perimeterLength = 0.0f;
    private int geometryRebuildCount = 0;

    // Cached SweepGradient (rebuilt ONLY when kind/colors/center change)
    private SweepGradient cachedGradient;
    private int cachedGradKind = GRADIENT_KIND_NONE;
    private int cachedGradColorA = -1;
    private int cachedGradColorB = -1;
    private float cachedGradCx = Float.NaN;
    private float cachedGradCy = Float.NaN;
    private int gradientRebuildCount = 0;

    // Animation, envelope & commit-sweep state
    private float time = 0.0f;
    private float phase = 0.0f;
    private float envelope = 0.0f;
    private float slowEnvelope = 0.0f;
    private float prevLevel = 0.0f;
    private float onsetKick = 0.0f;
    private float opacity = 0.0f;
    private float stageMix = 0.0f; // 0 = listening, 1 = processing
    private int lastActiveStage = STAGE_LISTENING;
    private boolean lastReduceMotion = false;
    private long commitSweepStartMs = -1L;
    private boolean commitSweepActive = false;

    public RamblerBorderWaveformRenderer() {
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);

        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeCap(Paint.Cap.ROUND);
        glowPaint.setStrokeJoin(Paint.Join.ROUND);

        fillPaint.setStyle(Paint.Style.FILL);

        shaderPaint.setStyle(Paint.Style.STROKE);
        shaderPaint.setStrokeCap(Paint.Cap.ROUND);
        shaderPaint.setStrokeJoin(Paint.Join.ROUND);

        resetSimulationBuffers();
    }

    public void reset() {
        time = 0.0f;
        phase = 0.0f;
        envelope = 0.0f;
        slowEnvelope = 0.0f;
        prevLevel = 0.0f;
        onsetKick = 0.0f;
        opacity = 0.0f;
        stageMix = 0.0f;
        lastActiveStage = STAGE_LISTENING;
        lastReduceMotion = false;
        commitSweepStartMs = -1L;
        commitSweepActive = false;
        resetSimulationBuffers();
    }

    public void triggerCommitSweep(long nowUptimeMs) {
        commitSweepStartMs = Math.max(0L, nowUptimeMs);
        commitSweepActive = true;
    }

    public boolean isAnimating(int stage, long nowUptimeMs) {
        if (isCommitSweepRunning(nowUptimeMs)) {
            return true;
        }
        if (lastReduceMotion) {
            return false;
        }
        int normalized = normalizeStage(stage);
        if (normalized == STAGE_LISTENING || normalized == STAGE_PROCESSING) {
            return true;
        }
        return opacity > MIN_VISIBLE_OPACITY;
    }

    public boolean drawBorder(
            Canvas canvas,
            RectF contourBounds,
            float cornerRadiusPx,
            float density,
            boolean isDark,
            int themeAccent,
            RamblerWaveformSettings.SettingsSnapshot settings,
            int stage,
            float dtSeconds,
            float level01,
            boolean reduceMotion,
            long nowUptimeMs) {
        if (canvas == null || contourBounds == null) {
            return false;
        }
        float rawW = contourBounds.width();
        float rawH = contourBounds.height();
        if (!isFinitePositive(rawW) || !isFinitePositive(rawH) || rawW <= 2.0f || rawH <= 2.0f) {
            return false;
        }
        if (!Float.isFinite(contourBounds.left) || !Float.isFinite(contourBounds.top)) {
            return false;
        }

        RamblerWaveformSettings.SettingsSnapshot snap =
                settings != null ? settings : RamblerWaveformSettings.defaultSnapshot();
        float safeDensity = (Float.isFinite(density) && density > 0.5f) ? density : 1.0f;
        float safeCorner = Float.isFinite(cornerRadiusPx) ? Math.max(0.0f, cornerRadiusPx) : 0.0f;

        if (!ensureContourGeometry(contourBounds, safeCorner)) {
            return false;
        }

        lastReduceMotion = reduceMotion;
        int normalizedStage = normalizeStage(stage);
        float rawDt = (Float.isFinite(dtSeconds) && dtSeconds > 0.0f) ? dtSeconds : 0.0f;
        float physicsDt = clamp(rawDt, 0.0f, 0.05f);
        float fadeDt = clamp(rawDt, 0.0f, 0.5f);

        // Resolve commit sweep lifecycle (works even after stage flips back to STAGE_IDLE)
        float commitProgress = computeAndUpdateCommitSweep(nowUptimeMs);
        boolean hasCommitSweep = commitProgress >= 0.0f;

        // Update smooth fade-in (~140 ms) / fade-out (~180 ms) opacity & stage memory
        boolean stageActive = normalizedStage == STAGE_LISTENING || normalizedStage == STAGE_PROCESSING;
        if (stageActive) {
            boolean freshEntry = opacity <= 0.01f;
            lastActiveStage = normalizedStage;
            float targetMix = normalizedStage == STAGE_PROCESSING ? 1.0f : 0.0f;
            if (freshEntry || reduceMotion) {
                stageMix = targetMix;
            } else if (fadeDt > 0.0f) {
                float step = fadeDt / STAGE_CROSSFADE_SECONDS;
                stageMix = moveToward(stageMix, targetMix, step);
            }
            if (reduceMotion) {
                opacity = 1.0f;
            } else {
                float step = (fadeDt > 0.0f ? fadeDt : (1.0f / 60.0f)) / FADE_IN_SECONDS;
                opacity = clamp(opacity + step, 0.0f, 1.0f);
            }
        } else {
            if (reduceMotion) {
                opacity = 0.0f;
            } else if (opacity > 0.0f) {
                float step = fadeDt / FADE_OUT_SECONDS;
                opacity = clamp(opacity - step, 0.0f, 1.0f);
                if (opacity <= MIN_VISIBLE_OPACITY) {
                    opacity = 0.0f;
                }
            }
        }

        if (opacity <= MIN_VISIBLE_OPACITY && !hasCommitSweep) {
            opacity = 0.0f;
            return false;
        }

        // Smooth voice envelope & clocks
        float level = Float.isFinite(level01) ? clamp(level01, 0.0f, 1.0f) : 0.0f;
        float response = snap.getVoiceResponse();
        int effectiveStage = stageActive ? normalizedStage : lastActiveStage;
        float inputLevel = effectiveStage == STAGE_LISTENING ? level : 0.0f;
        float targetEnv = clamp(0.10f + inputLevel * 0.90f * response, 0.08f, 1.25f);
        float deltaLevel = Math.max(0.0f, inputLevel - prevLevel);
        prevLevel = inputLevel;

        if (reduceMotion) {
            envelope = targetEnv;
            slowEnvelope = targetEnv;
            onsetKick = 0.0f;
        } else {
            float envRate = targetEnv > envelope ? (18.0f * response) : 6.5f;
            float k = 1.0f - (float) Math.exp(-envRate * physicsDt);
            envelope += (targetEnv - envelope) * k;
            float slowK = 1.0f - (float) Math.exp(-5.0f * physicsDt);
            slowEnvelope += (envelope - slowEnvelope) * slowK;
            onsetKick = Math.max(
                    onsetKick * (float) Math.exp(-10.0f * physicsDt),
                    Math.min(0.45f, deltaLevel * 2.2f));
            time += physicsDt;
            if (time > 3600.0f) {
                time -= 3600.0f;
            }
            phase += physicsDt * (2.5f + 3.8f * envelope);
            if (phase > TAU * 64.0f) {
                phase -= TAU * 64.0f;
            }
        }

        boolean painted = false;
        float smoothAlpha = 0.35f * opacity + 0.65f * smoothstep(0.0f, 1.0f, opacity);
        if (opacity > MIN_VISIBLE_OPACITY) {
            float listenAlpha = resolveListeningPalette(snap, isDark, themeAccent);
            float processAlpha = resolveProcessingPalette(snap, isDark, themeAccent);

            for (int c = 0; c < 3; c++) {
                frameBaseRgb[c] = listenBaseRgb[c] + (processBaseRgb[c] - listenBaseRgb[c]) * stageMix;
                frameCoreRgb[c] = listenCoreRgb[c] + (processCoreRgb[c] - listenCoreRgb[c]) * stageMix;
            }
            float slotAlpha = listenAlpha + (processAlpha - listenAlpha) * stageMix;
            float effectiveOpacity = clamp(smoothAlpha * slotAlpha, 0.0f, 1.0f);

            if (effectiveOpacity > 0.0002f) {
                int baseRgb = HexDotScopeRenderer.packRgb(frameBaseRgb[0], frameBaseRgb[1], frameBaseRgb[2]);
                int coreRgb = HexDotScopeRenderer.packRgb(frameCoreRgb[0], frameCoreRgb[1], frameCoreRgb[2]);
                float minDimDp = Math.min(cachedWidth, cachedHeight) / safeDensity;
                float compactScale = clamp(minDimDp / 48.0f, 0.65f, 1.0f);

                if (reduceMotion) {
                    drawReducedMotionBorder(
                            canvas, safeDensity, isDark, snap, effectiveStage,
                            level, effectiveOpacity, baseRgb, coreRgb);
                } else if (effectiveStage == STAGE_LISTENING) {
                    drawListeningBorder(
                            canvas, safeDensity, isDark, snap, physicsDt,
                            compactScale, effectiveOpacity, baseRgb, coreRgb);
                } else {
                    drawProcessingBorder(
                            canvas, safeDensity, isDark, snap,
                            compactScale, effectiveOpacity, baseRgb, coreRgb);
                }
                painted = true;
            }
        }

        if (hasCommitSweep) {
            drawCommitSweep(
                    canvas, safeDensity, isDark, themeAccent, snap,
                    commitProgress, reduceMotion);
            painted = true;
        }

        // Under reduceMotion without an active commit sweep, the static color-coded ring has
        // already been drawn above; return false so callers do not spin postInvalidateOnAnimation().
        if (reduceMotion && !hasCommitSweep) {
            return false;
        }

        return painted;
    }

    // -------------------------------------------------------------------------
    // Palette Resolution
    // -------------------------------------------------------------------------

    private float resolveListeningPalette(
            RamblerWaveformSettings.SettingsSnapshot snap,
            boolean isDark,
            int themeAccent) {
        String listeningColor = snap.getListeningColorValue();
        String listeningStyle = snap.getListeningStyle();
        // Authentic AI brand palettes when BRAND_* is selected or HEX_DEFAULT accompanies a brand style
        String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(listeningStyle, listeningColor);
        if (effectiveBrand != null) {
            RamblerAiBrandWaveformRenderer.resolveBrandPaletteById(
                    effectiveBrand, isDark, false, listenBaseRgb, listenCoreRgb);
            return 1.0f;
        }
        // For stock Google Material ring, default to themeAccent (or Google Blue) when HEX_DEFAULT.
        if (RamblerWaveformSettings.LISTENING_STOCK.equals(listeningStyle)
                && RamblerWaveformSettings.isHexDefault(listeningColor)) {
            int accent = themeAccent != 0 ? themeAccent : GLIF_BLUE;
            float alpha = clamp(Color.alpha(accent) / 255.0f, 0.25f, 1.0f);
            float r = Color.red(accent) / 255.0f;
            float g = Color.green(accent) / 255.0f;
            float b = Color.blue(accent) / 255.0f;
            listenBaseRgb[0] = r;
            listenBaseRgb[1] = g;
            listenBaseRgb[2] = b;
            HexDotScopeRenderer.derivePhosphorCore(r, g, b, isDark, listenCoreRgb);
            return alpha;
        }
        return HexDotScopeRenderer.resolveSlotColors(
                listeningColor,
                isDark,
                themeAccent,
                false,
                listenBaseRgb,
                listenCoreRgb,
                hsvScratch);
    }

    private float resolveProcessingPalette(
            RamblerWaveformSettings.SettingsSnapshot snap,
            boolean isDark,
            int themeAccent) {
        String processingColor = snap.getProcessingColorValue();
        String processingStyle = snap.getProcessingStyle();
        String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(processingStyle, processingColor);
        if (effectiveBrand != null) {
            RamblerAiBrandWaveformRenderer.resolveBrandPaletteById(
                    effectiveBrand, isDark, true, processBaseRgb, processCoreRgb);
            return 1.0f;
        }
        return HexDotScopeRenderer.resolveSlotColors(
                processingColor,
                isDark,
                themeAccent,
                true,
                processBaseRgb,
                processCoreRgb,
                hsvScratch);
    }

    // -------------------------------------------------------------------------
    // Reduce Motion Static Ring
    // -------------------------------------------------------------------------

    private void drawReducedMotionBorder(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            int effectiveStage,
            float level,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        float glowScale = snap.getGlowIntensity();
        boolean listening = effectiveStage == STAGE_LISTENING;
        float voiceLift = listening ? clamp(level * snap.getVoiceResponse(), 0.0f, 1.0f) : 0.0f;
        float coreStrokePx = (listening ? (1.85f + 1.05f * voiceLift) : 2.0f) * density;

        // Soft static outer halo
        if (glowScale > 0.01f) {
            float haloAlpha = (isDark ? 0.22f : 0.14f)
                    * (listening ? (0.75f + 0.45f * voiceLift) : 0.85f)
                    * Math.min(1.5f, glowScale)
                    * effectiveOpacity;
            int ha = toAlphaByte(haloAlpha, 0.65f);
            if (ha >= 2) {
                glowPaint.setColor((ha << 24) | baseRgb);
                glowPaint.setStrokeWidth(coreStrokePx + 2.6f * density);
                drawParallelContour(canvas, 0.5f * density, glowPaint);
            }
        }

        String activeStyle = listening ? snap.getListeningStyle() : snap.getProcessingStyle();
        String activeColor = listening ? snap.getListeningColorValue() : snap.getProcessingColorValue();
        String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(activeStyle, activeColor);
        if (RamblerWaveformSettings.isBrandStyle(activeStyle) || effectiveBrand != null) {
            SweepGradient grad = ensureBrandOrHarmonicSweepGradient(effectiveBrand, baseRgb, coreRgb);
            shaderMatrix.reset();
            grad.setLocalMatrix(shaderMatrix);
            shaderPaint.setShader(grad);
            shaderPaint.setStrokeWidth(coreStrokePx);
            shaderPaint.setAlpha(toAlphaByte((0.84f + 0.14f * voiceLift) * effectiveOpacity, 1.0f));
            canvas.drawPath(contourPath, shaderPaint);
            return;
        }

        if (listening && RamblerWaveformSettings.LISTENING_STOCK_GRADIENT.equals(snap.getListeningStyle())) {
            SweepGradient glif = ensureGlifGradient();
            shaderMatrix.reset();
            glif.setLocalMatrix(shaderMatrix);
            shaderPaint.setShader(glif);
            shaderPaint.setStrokeWidth(coreStrokePx);
            shaderPaint.setAlpha(toAlphaByte((0.78f + 0.20f * voiceLift) * effectiveOpacity, 1.0f));
            canvas.drawPath(contourPath, shaderPaint);
            return;
        }

        if (!listening && RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER.equals(snap.getProcessingStyle())) {
            int slotBaseRgb = HexDotScopeRenderer.packRgb(processBaseRgb[0], processBaseRgb[1], processBaseRgb[2]);
            int slotCoreRgb = HexDotScopeRenderer.packRgb(processCoreRgb[0], processCoreRgb[1], processCoreRgb[2]);
            SweepGradient prism = ensurePrismGradient(slotBaseRgb, slotCoreRgb);
            shaderMatrix.reset();
            prism.setLocalMatrix(shaderMatrix);
            shaderPaint.setShader(prism);
            shaderPaint.setStrokeWidth(coreStrokePx);
            shaderPaint.setAlpha(toAlphaByte(0.84f * effectiveOpacity, 1.0f));
            canvas.drawPath(contourPath, shaderPaint);
            return;
        }

        float coreMix = listening ? (0.35f + 0.45f * voiceLift) : 0.42f;
        int ringRgb = lerpRgb(frameBaseRgb, frameCoreRgb, coreMix);
        int ringAlpha = toAlphaByte((listening ? (0.70f + 0.26f * voiceLift) : 0.78f) * effectiveOpacity, 1.0f);
        if (ringAlpha >= 2) {
            strokePaint.setColor((ringAlpha << 24) | ringRgb);
            strokePaint.setStrokeWidth(coreStrokePx);
            canvas.drawPath(contourPath, strokePaint);
        }
    }

    // -------------------------------------------------------------------------
    // Listening Styles Dispatch (ALL 9 Styles)
    // -------------------------------------------------------------------------

    private void drawListeningBorder(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float dt,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        String style = snap.getListeningStyle();
        if (RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE.equals(style)) {
            drawListeningHexDotScope(canvas, density, isDark, snap, compactScale, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE.equals(style)) {
            drawListeningHexAndroidWave(canvas, density, isDark, snap, dt, compactScale, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.LISTENING_LIQUID_RIBBON.equals(style)) {
            drawListeningLiquidRibbon(canvas, density, isDark, snap, compactScale, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.LISTENING_SPECTRUM_BARS.equals(style)) {
            drawListeningSpectrumBars(canvas, density, isDark, snap, dt, compactScale, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.LISTENING_AURORA_WAVE.equals(style)) {
            drawListeningAuroraWave(canvas, density, isDark, snap, compactScale, effectiveOpacity);
        } else if (RamblerWaveformSettings.LISTENING_VOICE_FILAMENT.equals(style)) {
            drawListeningVoiceFilament(canvas, density, isDark, snap, compactScale, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.LISTENING_PARTICLE_STREAM.equals(style)) {
            drawListeningParticleStream(canvas, density, isDark, snap, dt, compactScale, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR.equals(style)) {
            drawListeningPerplexitySonar(canvas, density, isDark, snap, compactScale, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.LISTENING_CLAUDE_SPARK.equals(style)) {
            drawListeningClaudeSpark(canvas, density, isDark, snap, compactScale, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT.equals(style)) {
            drawListeningGeminiStarlight(canvas, density, isDark, snap, compactScale, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.LISTENING_SIRI_AURA.equals(style)) {
            drawListeningSiriAura(canvas, density, isDark, snap, compactScale, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.LISTENING_LIQUID_GLASS.equals(style)) {
            drawListeningLiquidGlass(canvas, density, isDark, snap, compactScale, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.LISTENING_STOCK.equals(style)) {
            drawListeningStock(canvas, density, isDark, snap, compactScale, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.LISTENING_STOCK_GRADIENT.equals(style)) {
            drawListeningStockGradient(canvas, density, isDark, snap, compactScale, effectiveOpacity);
        } else {
            drawListeningHexDotScope(canvas, density, isDark, snap, compactScale, effectiveOpacity, baseRgb, coreRgb);
        }
    }

    /** 1. Braided double-strand glowing dots spaced along the closed perimeter. */
    private void drawListeningHexDotScope(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        drawSubtleBaseTrack(canvas, density, isDark, effectiveOpacity * 0.22f, baseRgb);

        float spacingDp = snap.getDotSpacingDp();
        float spacingScale = spacingDp / RamblerWaveformSettings.DEFAULT_DOT_SPACING_DP;
        float stepPx = clamp(spacingDp * 1.95f, 4.2f, 9.6f) * density;
        int dotCount = clampInt(Math.round(perimeterLength / stepPx), 16, 120);
        int cycles = Math.max(2, Math.round(perimeterLength / (66.0f * density)));
        float maxRadialPx = 4.2f * compactScale * density;
        float glowScale = snap.getGlowIntensity();
        boolean iosHalo = snap.isIosHaloGlow();
        int glowRgb = lerpRgb(frameBaseRgb, frameCoreRgb, 0.5f);

        for (int i = 0; i < dotCount; i++) {
            float u = i / (float) dotCount;
            float dist = u * perimeterLength;
            sampleContour(dist, posScratch, normalScratch);
            float px = posScratch[0];
            float py = posScratch[1];
            float nx = normalScratch[0];
            float ny = normalScratch[1];

            for (int strand = 0; strand < 2; strand++) {
                float w;
                if (strand == 0) {
                    w = 0.68f * (float) Math.sin(u * TAU * cycles + phase * 1.15f)
                            + 0.32f * (float) Math.sin(u * TAU * (cycles + 1) - phase * 0.72f);
                } else {
                    w = 0.68f * (float) Math.sin(u * TAU * cycles - phase * 0.92f + 1.57f)
                            + 0.32f * (float) Math.cos(u * TAU * (cycles + 2) + phase * 0.61f);
                }
                float power = clamp(0.24f + 0.76f * Math.abs(w) * (0.35f + 0.65f * envelope), 0.14f, 1.0f);
                float radialOffset = (0.32f * maxRadialPx * (0.35f + 0.65f * envelope))
                        + w * maxRadialPx * (0.25f + 0.75f * envelope);
                float dx = px + nx * radialOffset;
                float dy = py + ny * radialOffset;
                float dotR = (0.85f + 0.75f * power) * density * (0.82f + 0.24f * spacingScale);

                if (glowScale > 0.01f && power > 0.30f) {
                    float haloA = (isDark ? 0.22f : 0.13f) * (iosHalo ? 1.25f : 1.0f)
                            * power * power * Math.min(1.7f, glowScale) * effectiveOpacity;
                    int ha = toAlphaByte(haloA, 0.72f);
                    if (ha >= 2) {
                        fillPaint.setColor((ha << 24) | glowRgb);
                        canvas.drawCircle(dx, dy, dotR * (iosHalo ? 2.55f : 2.10f), fillPaint);
                    }
                }

                float strandWeight = strand == 0 ? 1.0f : 0.78f;
                int dotAlpha = toAlphaByte((0.32f + 0.66f * power) * strandWeight * effectiveOpacity, 1.0f);
                if (dotAlpha >= 2) {
                    int rgb = lerpRgb(frameBaseRgb, frameCoreRgb, clamp(power * power * 1.05f, 0.0f, 0.95f));
                    fillPaint.setColor((dotAlpha << 24) | rgb);
                    canvas.drawCircle(dx, dy, dotR, fillPaint);
                }
            }
        }
    }

    /** 2. Scrolling multi-pulse undulating wave arcs traveling around the perimeter. */
    private void drawListeningHexAndroidWave(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float dt,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        drawSubtleBaseTrack(canvas, density, isDark, effectiveOpacity * 0.26f, baseRgb);

        // Shift scrolling level ring buffer smoothly
        waveShiftAccum += dt * (16.0f + 22.0f * envelope);
        while (waveShiftAccum >= 1.0f) {
            waveShiftAccum -= 1.0f;
            waveHead = (waveHead + 1) % WAVE_HISTORY;
            waveHistory[waveHead] = clamp(0.18f + 0.82f * envelope, 0.14f, 1.0f);
        }

        float glowScale = snap.getGlowIntensity();
        int pulseCount = perimeterLength > 180.0f * density ? 4 : 3;
        float baseArcLen = perimeterLength / (pulseCount * 2.15f);
        float scrollOffset = (time * (0.42f + 0.55f * envelope)) * perimeterLength;

        for (int p = 0; p < pulseCount; p++) {
            float histSample = waveHistory[(waveHead - p * 7 + WAVE_HISTORY * 4) % WAVE_HISTORY];
            float pulseEnergy = clamp(0.32f + 0.68f * Math.max(histSample, envelope * 0.85f), 0.22f, 1.0f);
            float startD = scrollOffset + (p * perimeterLength) / pulseCount;
            float segLen = baseArcLen * (0.68f + 0.55f * pulseEnergy);
            float strokeW = (1.65f + 1.85f * pulseEnergy) * density;

            if (extractWrappedSegment(startD, segLen, segmentPath)) {
                if (glowScale > 0.01f) {
                    int ga = toAlphaByte((isDark ? 0.28f : 0.16f) * pulseEnergy
                            * Math.min(1.6f, glowScale) * effectiveOpacity, 0.72f);
                    if (ga >= 2) {
                        glowPaint.setColor((ga << 24) | baseRgb);
                        glowPaint.setStrokeWidth(strokeW + 3.2f * density);
                        canvas.drawPath(segmentPath, glowPaint);
                    }
                }
                int sa = toAlphaByte((0.55f + 0.42f * pulseEnergy) * effectiveOpacity, 1.0f);
                if (sa >= 2) {
                    strokePaint.setColor((sa << 24) | baseRgb);
                    strokePaint.setStrokeWidth(strokeW);
                    canvas.drawPath(segmentPath, strokePaint);
                }
            }

            // Bright core crest inside each pulse arc + undulating dot crest
            float crestLen = segLen * 0.46f;
            float crestStart = startD + (segLen - crestLen) * 0.5f;
            if (extractWrappedSegment(crestStart, crestLen, segmentPath)) {
                int ca = toAlphaByte((0.68f + 0.30f * pulseEnergy) * effectiveOpacity, 1.0f);
                if (ca >= 2) {
                    strokePaint.setColor((ca << 24) | coreRgb);
                    strokePaint.setStrokeWidth(strokeW * 0.62f);
                    canvas.drawPath(segmentPath, strokePaint);
                }
            }

            // Riding outward wave bead at pulse crest
            sampleContour(startD + segLen * 0.5f, posScratch, normalScratch);
            float waveDisp = (1.2f + 2.8f * pulseEnergy * compactScale) * density
                    * (0.55f + 0.45f * (float) Math.sin(phase * 1.6f + p * 1.9f));
            float bx = posScratch[0] + normalScratch[0] * waveDisp;
            float by = posScratch[1] + normalScratch[1] * waveDisp;
            int ba = toAlphaByte(0.90f * pulseEnergy * effectiveOpacity, 1.0f);
            if (ba >= 2) {
                fillPaint.setColor((ba << 24) | coreRgb);
                canvas.drawCircle(bx, by, (1.15f + 0.80f * pulseEnergy) * density, fillPaint);
            }
        }
    }

    /** 3. Silky continuous luminous closed wave-ribbon path around the border contour. */
    private void drawListeningLiquidRibbon(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        float spacingNorm = (snap.getDotSpacingDp() - RamblerWaveformSettings.MIN_DOT_SPACING_DP)
                / (RamblerWaveformSettings.MAX_DOT_SPACING_DP - RamblerWaveformSettings.MIN_DOT_SPACING_DP);
        int baseHarmonic = Math.max(2, Math.round(perimeterLength / (72.0f * density)));
        if (spacingNorm < 0.35f) {
            baseHarmonic += 1;
        }
        float maxAmpPx = 4.6f * compactScale * density;
        float glowScale = snap.getGlowIntensity();
        float liftScale = 0.70f + 0.30f * Math.min(1.6f, glowScale);

        // 3 layered silky closed ribbons (back bloom -> mid silk -> front bright core)
        for (int layer = 0; layer < 3; layer++) {
            float layerEnv = layer == 1 ? slowEnvelope : envelope;
            float layerAmp = maxAmpPx * (layer == 0 ? 1.0f : (layer == 1 ? 0.74f : 0.54f))
                    * (0.22f + 0.78f * layerEnv);
            int freq1 = baseHarmonic + layer;
            int freq2 = baseHarmonic * 2 + (layer == 2 ? 1 : 0);
            float layerPhase = phase * (layer == 0 ? 1.0f : (layer == 1 ? -0.78f : 1.32f)) + layer * 1.45f;

            for (int i = 0; i < SPLINE_SAMPLES; i++) {
                float u = i / (float) SPLINE_SAMPLES;
                sampleContour(u * perimeterLength, posScratch, normalScratch);
                float w1 = (float) Math.sin(u * TAU * freq1 + layerPhase);
                float w2 = 0.42f * (float) Math.sin(u * TAU * freq2 - layerPhase * 0.72f);
                float disp = (0.38f + 0.62f * (w1 + w2) * 0.72f) * layerAmp;
                splineX[i] = posScratch[0] + normalScratch[0] * disp;
                splineY[i] = posScratch[1] + normalScratch[1] * disp;
            }
            buildClosedSplinePath(SPLINE_SAMPLES, wavePath);

            if (layer == 0 && glowScale > 0.01f) {
                int ga = toAlphaByte((isDark ? 0.24f : 0.14f) * liftScale * effectiveOpacity, 0.68f);
                if (ga >= 2) {
                    glowPaint.setColor((ga << 24) | baseRgb);
                    glowPaint.setStrokeWidth((5.2f + 2.2f * slowEnvelope) * density);
                    canvas.drawPath(wavePath, glowPaint);
                }
            }

            float strokeW = (layer == 0 ? 3.1f : (layer == 1 ? 2.2f : 1.55f)) * density
                    * (0.85f + 0.25f * layerEnv);
            float alpha = (layer == 0 ? 0.42f : (layer == 1 ? 0.62f : 0.92f)) * effectiveOpacity;
            int rgb = layer == 2 ? coreRgb : lerpRgb(frameBaseRgb, frameCoreRgb, layer == 0 ? 0.15f : 0.50f);
            int sa = toAlphaByte(alpha, 1.0f);
            if (sa >= 2) {
                strokePaint.setColor((sa << 24) | rgb);
                strokePaint.setStrokeWidth(strokeW);
                canvas.drawPath(wavePath, strokePaint);
            }
        }
    }

    /** 4. Radial audio equalizer ticks projecting cleanly outward from the pill/circle border. */
    private void drawListeningSpectrumBars(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float dt,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        drawSubtleBaseTrack(canvas, density, isDark, effectiveOpacity * 0.34f, baseRgb);

        float pitchDp = clamp(snap.getDotSpacingDp() * 2.35f, 5.2f, 10.6f);
        int barCount = clampInt(Math.round(perimeterLength / (pitchDp * density)), 16, MAX_EQ_BARS);
        float barStrokePx = clamp(pitchDp * 0.40f, 1.6f, 3.2f) * density;
        float minLenPx = 1.4f * density;
        float maxLenPx = 6.2f * compactScale * density;
        float response = snap.getVoiceResponse();
        float glowScale = snap.getGlowIntensity();
        float stiffness = 135.0f * response;
        float damping = 16.5f;

        for (int i = 0; i < barCount; i++) {
            float u = i / (float) barCount;
            // Integer wrapped angular harmonics so bands tile seamlessly around the closed contour
            float bass = 0.55f + 0.45f * (float) Math.sin(phase * 1.15f - u * TAU * 2.0f);
            float mid = 0.55f + 0.45f * (float) Math.cos(phase * 2.05f + u * TAU * 4.0f);
            float presence = 0.55f + 0.45f * (float) Math.sin(phase * 3.10f - u * TAU * 6.0f);
            float band = 0.48f * bass + 0.34f * mid + 0.18f * presence;
            float energy = clamp(0.08f + (envelope * 0.88f + onsetKick * 0.62f) * band, 0.05f, 1.0f);

            float accel = (energy - eqHeight[i]) * stiffness - eqVel[i] * damping;
            eqVel[i] += accel * dt;
            eqHeight[i] = clamp(eqHeight[i] + eqVel[i] * dt, 0.05f, 1.0f);

            if (eqHeight[i] >= eqPeak[i]) {
                eqPeak[i] = eqHeight[i];
                eqHold[i] = 0.18f;
            } else if (eqHold[i] > 0.0f) {
                eqHold[i] -= dt;
            } else {
                eqPeak[i] = Math.max(eqHeight[i], eqPeak[i] - 0.90f * dt);
            }

            sampleContour(u * perimeterLength, posScratch, normalScratch);
            float px = posScratch[0];
            float py = posScratch[1];
            float nx = normalScratch[0];
            float ny = normalScratch[1];

            float hNorm = eqHeight[i];
            float barLen = minLenPx + (maxLenPx - minLenPx) * hNorm;
            float startOff = 0.35f * density;
            float x0 = px + nx * startOff;
            float y0 = py + ny * startOff;
            float x1 = px + nx * (startOff + barLen);
            float y1 = py + ny * (startOff + barLen);

            if (glowScale > 0.01f && hNorm > 0.16f) {
                int ga = toAlphaByte((isDark ? 0.24f : 0.14f) * hNorm
                        * Math.min(1.6f, glowScale) * effectiveOpacity, 0.65f);
                if (ga >= 2) {
                    glowPaint.setColor((ga << 24) | baseRgb);
                    glowPaint.setStrokeWidth(barStrokePx + 2.2f * density);
                    canvas.drawLine(x0, y0, x1, y1, glowPaint);
                }
            }

            int barRgb = lerpRgb(frameBaseRgb, frameCoreRgb, clamp((hNorm - 0.25f) * 1.25f, 0.0f, 1.0f));
            int ba = toAlphaByte((0.46f + 0.52f * hNorm) * effectiveOpacity, 1.0f);
            if (ba >= 2) {
                strokePaint.setColor((ba << 24) | barRgb);
                strokePaint.setStrokeWidth(barStrokePx);
                canvas.drawLine(x0, y0, x1, y1, strokePaint);
            }

            // Floating peak-hold cap dot
            if (eqPeak[i] > hNorm + 0.06f) {
                float peakDist = startOff + minLenPx + (maxLenPx - minLenPx) * eqPeak[i] + 1.1f * density;
                int pa = toAlphaByte(0.86f * effectiveOpacity, 1.0f);
                if (pa >= 2) {
                    fillPaint.setColor((pa << 24) | coreRgb);
                    canvas.drawCircle(px + nx * peakDist, py + ny * peakDist, barStrokePx * 0.45f, fillPaint);
                }
            }
        }
    }

    /** 5. Shimmering dual-layer iridescent aurora gradient glow flowing softly around the border. */
    private void drawListeningAuroraWave(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity) {
        int slotBaseRgb = HexDotScopeRenderer.packRgb(listenBaseRgb[0], listenBaseRgb[1], listenBaseRgb[2]);
        int slotCoreRgb = HexDotScopeRenderer.packRgb(listenCoreRgb[0], listenCoreRgb[1], listenCoreRgb[2]);
        SweepGradient aurora = ensureAuroraGradient(slotBaseRgb, slotCoreRgb);
        float glowScale = snap.getGlowIntensity();
        float liftScale = 0.72f + 0.28f * Math.min(1.7f, glowScale);
        float angle1 = (time * (38.0f + 54.0f * slowEnvelope)) % 360.0f;
        float angle2 = (360.0f - ((time * (26.0f + 36.0f * slowEnvelope) + 125.0f) % 360.0f)) % 360.0f;

        // Layer 1: Broad outer iridescent aurora bloom on parallel contour
        if (glowScale > 0.01f) {
            shaderMatrix.setRotate(angle1, cachedCx, cachedCy);
            aurora.setLocalMatrix(shaderMatrix);
            shaderPaint.setShader(aurora);
            shaderPaint.setStrokeWidth((5.2f + 2.8f * slowEnvelope) * density);
            shaderPaint.setAlpha(toAlphaByte((isDark ? 0.34f : 0.22f) * liftScale * effectiveOpacity, 0.72f));
            drawParallelContour(canvas, (0.9f + 1.1f * slowEnvelope) * compactScale * density, shaderPaint);
        }

        // Layer 2: Softly undulating counter-drifting aurora curtain ribbon
        int freq = Math.max(2, Math.round(perimeterLength / (90.0f * density)));
        float ampPx = (1.6f + 2.6f * envelope) * compactScale * density;
        for (int i = 0; i < SPLINE_SAMPLES; i++) {
            float u = i / (float) SPLINE_SAMPLES;
            sampleContour(u * perimeterLength, posScratch, normalScratch);
            float swell = 0.55f + 0.45f * (float) Math.cos(u * TAU * freq + phase * 0.72f);
            float disp = swell * ampPx;
            splineX[i] = posScratch[0] + normalScratch[0] * disp;
            splineY[i] = posScratch[1] + normalScratch[1] * disp;
        }
        buildClosedSplinePath(SPLINE_SAMPLES, wavePath);

        shaderMatrix.setRotate(angle2, cachedCx, cachedCy);
        aurora.setLocalMatrix(shaderMatrix);
        shaderPaint.setShader(aurora);
        shaderPaint.setStrokeWidth((2.6f + 1.4f * envelope) * density);
        shaderPaint.setAlpha(toAlphaByte((isDark ? 0.66f : 0.52f) * effectiveOpacity, 0.90f));
        canvas.drawPath(wavePath, shaderPaint);

        // Layer 3: Crisp iridescent horizon ring hugging contour
        shaderMatrix.setRotate(angle1, cachedCx, cachedCy);
        aurora.setLocalMatrix(shaderMatrix);
        shaderPaint.setShader(aurora);
        shaderPaint.setStrokeWidth((1.75f + 0.85f * envelope) * density);
        shaderPaint.setAlpha(toAlphaByte(0.92f * effectiveOpacity, 1.0f));
        canvas.drawPath(contourPath, shaderPaint);
    }

    /** 6. Dual incandescent electric filaments weaving over &amp; under the border with core sparks. */
    private void drawListeningVoiceFilament(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        drawSubtleBaseTrack(canvas, density, isDark, effectiveOpacity * 0.20f, baseRgb);

        float spacingNorm = (snap.getDotSpacingDp() - RamblerWaveformSettings.MIN_DOT_SPACING_DP)
                / (RamblerWaveformSettings.MAX_DOT_SPACING_DP - RamblerWaveformSettings.MIN_DOT_SPACING_DP);
        int freq = Math.max(3, Math.round(perimeterLength / ((46.0f + 18.0f * spacingNorm) * density)));
        float maxDeflectPx = 4.4f * compactScale * density;
        float glowScale = snap.getGlowIntensity();
        float sparkBoost = clamp(envelope + onsetKick * 0.8f, 0.10f, 1.35f);

        for (int strand = 0; strand < 2; strand++) {
            float sign = strand == 0 ? 1.0f : -1.0f;
            float strandPhase = phase * (strand == 0 ? 1.45f : -1.18f) + strand * 1.9f;
            for (int i = 0; i < SPLINE_SAMPLES; i++) {
                float u = i / (float) SPLINE_SAMPLES;
                sampleContour(u * perimeterLength, posScratch, normalScratch);
                float h1 = (float) Math.sin(u * TAU * freq + strandPhase);
                float h2 = 0.44f * (float) Math.sin(u * TAU * (freq * 2) - strandPhase * 1.45f);
                float h3 = 0.20f * (float) Math.cos(u * TAU * (freq * 3) + strandPhase * 0.85f);
                float disp = sign * (h1 + h2 + h3) * 0.62f * maxDeflectPx * (0.20f + 0.80f * sparkBoost);
                splineX[i] = posScratch[0] + normalScratch[0] * disp;
                splineY[i] = posScratch[1] + normalScratch[1] * disp;
            }
            buildClosedSplinePath(SPLINE_SAMPLES, wavePath);

            if (glowScale > 0.01f) {
                int ga = toAlphaByte((isDark ? 0.26f : 0.15f)
                        * (strand == 0 ? 1.0f : 0.72f)
                        * Math.min(1.6f, glowScale) * effectiveOpacity, 0.70f);
                if (ga >= 2) {
                    glowPaint.setColor((ga << 24) | baseRgb);
                    glowPaint.setStrokeWidth((strand == 0 ? 4.4f : 3.2f) * density);
                    canvas.drawPath(wavePath, glowPaint);
                }
            }

            int sa = toAlphaByte((strand == 0 ? 0.94f : 0.66f) * effectiveOpacity, 1.0f);
            if (sa >= 2) {
                strokePaint.setColor((sa << 24) | (strand == 0 ? coreRgb : baseRgb));
                strokePaint.setStrokeWidth((strand == 0 ? 1.65f : 1.25f) * density);
                canvas.drawPath(wavePath, strokePaint);
            }
        }

        // Speech-reactive incandescent core sparks dancing along filament crests
        if (sparkBoost > 0.22f) {
            int sparkCount = perimeterLength > 180.0f * density ? 6 : 4;
            float sparkIntensity = clamp((sparkBoost - 0.18f) * 1.15f, 0.0f, 1.0f);
            for (int s = 0; s < sparkCount; s++) {
                float u = positiveMod((s / (float) sparkCount) + time * (0.28f + 0.18f * (s & 1)), 1.0f);
                sampleContour(u * perimeterLength, posScratch, normalScratch);
                float flicker = 0.55f + 0.45f * (float) Math.sin(phase * 3.2f + s * 2.3f);
                float outOff = (1.2f + 2.8f * sparkIntensity * flicker) * compactScale * density;
                float sx = posScratch[0] + normalScratch[0] * outOff;
                float sy = posScratch[1] + normalScratch[1] * outOff;
                if (glowScale > 0.01f) {
                    int ga = toAlphaByte(0.32f * sparkIntensity * flicker * Math.min(1.5f, glowScale) * effectiveOpacity, 0.72f);
                    if (ga >= 2) {
                        fillPaint.setColor((ga << 24) | baseRgb);
                        canvas.drawCircle(sx, sy, (2.6f + 1.2f * sparkIntensity) * density, fillPaint);
                    }
                }
                int ca = toAlphaByte(0.95f * sparkIntensity * flicker * effectiveOpacity, 1.0f);
                if (ca >= 2) {
                    fillPaint.setColor((ca << 24) | coreRgb);
                    canvas.drawCircle(sx, sy, (1.1f + 0.65f * sparkIntensity) * density, fillPaint);
                }
            }
        }
    }

    /** 7. Orbiting luminous voice-driven particles drifting &amp; flaring outward around the border. */
    private void drawListeningParticleStream(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float dt,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        drawSubtleBaseTrack(canvas, density, isDark, effectiveOpacity * 0.24f, baseRgb);

        if (!particlesSeeded) {
            for (int i = 0; i < MAX_PARTICLES; i++) {
                respawnParticle(i, true);
            }
            particlesSeeded = true;
        }

        float spacingNorm = (snap.getDotSpacingDp() - RamblerWaveformSettings.MIN_DOT_SPACING_DP)
                / (RamblerWaveformSettings.MAX_DOT_SPACING_DP - RamblerWaveformSettings.MIN_DOT_SPACING_DP);
        int activeCount = clampInt(Math.round(MAX_PARTICLES - 16.0f * clamp(spacingNorm, 0.0f, 1.0f)), 22, MAX_PARTICLES);
        float baseDotR = (1.05f + 0.65f * spacingNorm) * density;
        float maxFlarePx = 5.4f * compactScale * density;
        float speedBoost = 0.65f + 1.95f * envelope;
        float glowScale = snap.getGlowIntensity();

        for (int i = 0; i < activeCount; i++) {
            partAge[i] += dt * (0.75f + 0.65f * envelope);
            if (partAge[i] >= partMaxAge[i]) {
                respawnParticle(i, false);
            } else {
                partU[i] = positiveMod(partU[i] + partSpeed[i] * speedBoost * dt, 1.0f);
                partRadial[i] += (0.28f + 0.85f * envelope) * dt;
            }

            float life = clamp(partAge[i] / Math.max(0.15f, partMaxAge[i]), 0.0f, 1.0f);
            float fadeIn = smoothstep(0.0f, 0.16f, life);
            float fadeOut = 1.0f - smoothstep(0.60f, 1.0f, life);
            float alpha = fadeIn * fadeOut * (0.45f + 0.55f * clamp(envelope, 0.0f, 1.0f)) * effectiveOpacity;
            if (alpha <= 0.01f) {
                continue;
            }

            float dist = partU[i] * perimeterLength;
            sampleContour(dist, posScratch, normalScratch);
            float radialOff = (0.3f + clamp(partRadial[i], 0.0f, 1.1f) * (0.35f + 0.65f * envelope)) * maxFlarePx;
            float px = posScratch[0] + normalScratch[0] * radialOff;
            float py = posScratch[1] + normalScratch[1] * radialOff;

            // Velocity micro-streak trailing along perimeter tangent
            float streakLen = clamp(partSpeed[i] * speedBoost * perimeterLength * 0.045f, 1.6f * density, 9.0f * density);
            float tailDist = positiveMod(dist - streakLen, perimeterLength);
            sampleContour(tailDist, posScratch, normalScratch);
            float tx = posScratch[0] + normalScratch[0] * (radialOff * 0.85f);
            float ty = posScratch[1] + normalScratch[1] * (radialOff * 0.85f);
            int sa = toAlphaByte(alpha * 0.48f, 0.75f);
            if (sa >= 2) {
                strokePaint.setColor((sa << 24) | baseRgb);
                strokePaint.setStrokeWidth(baseDotR * 1.05f);
                canvas.drawLine(tx, ty, px, py, strokePaint);
            }

            float r = baseDotR * (0.65f + 0.55f * (1.0f - life) + 0.30f * envelope);
            if (glowScale > 0.01f) {
                int ga = toAlphaByte(alpha * (isDark ? 0.32f : 0.20f) * Math.min(1.6f, glowScale), 0.70f);
                if (ga >= 2) {
                    fillPaint.setColor((ga << 24) | baseRgb);
                    canvas.drawCircle(px, py, r * 2.25f, fillPaint);
                }
            }

            int dotRgb = lerpRgb(frameBaseRgb, frameCoreRgb, clamp(1.0f - life * 0.6f, 0.2f, 1.0f));
            int da = toAlphaByte(alpha, 1.0f);
            if (da >= 2) {
                fillPaint.setColor((da << 24) | dotRgb);
                canvas.drawCircle(px, py, r, fillPaint);
            }
        }
    }

    /** 8. Sleek Google Material breathing luminous ring reacting cleanly to speech level. */
    private void drawListeningStock(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        float breath = 0.5f + 0.5f * (float) Math.sin(time * 3.1f);
        float pulse = clamp(0.18f * breath + 0.82f * envelope, 0.12f, 1.15f);
        float glowScale = snap.getGlowIntensity();
        float expandPx = (0.35f + 1.35f * pulse) * compactScale * density;
        float coreStrokePx = (2.0f + 1.45f * pulse) * density;

        if (glowScale > 0.01f) {
            float gScale = Math.min(1.8f, glowScale);
            int outerA = toAlphaByte((isDark ? 0.18f : 0.11f) * (0.55f + 0.55f * pulse) * gScale * effectiveOpacity, 0.58f);
            if (outerA >= 2) {
                glowPaint.setColor((outerA << 24) | baseRgb);
                glowPaint.setStrokeWidth(coreStrokePx + 4.4f * density);
                drawParallelContour(canvas, expandPx + 0.6f * density, glowPaint);
            }
            int innerA = toAlphaByte((isDark ? 0.30f : 0.20f) * (0.60f + 0.45f * pulse) * gScale * effectiveOpacity, 0.72f);
            if (innerA >= 2) {
                glowPaint.setColor((innerA << 24) | baseRgb);
                glowPaint.setStrokeWidth(coreStrokePx + 2.0f * density);
                drawParallelContour(canvas, expandPx * 0.5f, glowPaint);
            }
        }

        int ringRgb = lerpRgb(frameBaseRgb, frameCoreRgb, clamp(0.25f + 0.55f * pulse, 0.0f, 0.90f));
        int ringAlpha = toAlphaByte((0.76f + 0.22f * pulse) * effectiveOpacity, 1.0f);
        if (ringAlpha >= 2) {
            strokePaint.setColor((ringAlpha << 24) | ringRgb);
            strokePaint.setStrokeWidth(coreStrokePx);
            canvas.drawPath(contourPath, strokePaint);
        }
    }

    /** 9. Google 4-color GLIF rotating gradient smoothly orbiting the pill/circle border. */
    private void drawListeningStockGradient(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity) {
        SweepGradient glif = ensureGlifGradient();
        float angleDeg = (time * (78.0f + 110.0f * slowEnvelope)) % 360.0f;
        shaderMatrix.setRotate(angleDeg, cachedCx, cachedCy);
        glif.setLocalMatrix(shaderMatrix);
        shaderPaint.setShader(glif);

        float pulse = clamp(0.15f + 0.85f * envelope, 0.15f, 1.15f);
        float glowScale = snap.getGlowIntensity();
        float coreStrokePx = (2.2f + 1.35f * pulse) * density;

        if (glowScale > 0.01f) {
            shaderPaint.setStrokeWidth(coreStrokePx + 3.8f * density);
            shaderPaint.setAlpha(toAlphaByte(
                    (isDark ? 0.32f : 0.20f) * (0.60f + 0.45f * pulse)
                            * Math.min(1.7f, glowScale) * effectiveOpacity,
                    0.75f));
            drawParallelContour(canvas, (0.5f + 1.0f * pulse) * compactScale * density, shaderPaint);
        }

        shaderPaint.setStrokeWidth(coreStrokePx);
        shaderPaint.setAlpha(toAlphaByte((0.84f + 0.16f * pulse) * effectiveOpacity, 1.0f));
        canvas.drawPath(contourPath, shaderPaint);
    }

    /**
     * Draws a true 5-pass Gaussian-weighted optical glow along {@code contourPath} using whatever
     * {@link SweepGradient} is currently installed on {@link #shaderPaint}. Eliminates chunky flat
     * rings in favor of silky iOS / Android AGSL optical light diffusion.
     */
    private void drawGaussianSweepContour(
            Canvas canvas,
            float density,
            boolean isDark,
            float glowScale,
            float compactScale,
            float effectiveOpacity,
            float coreStrokePx,
            float pulse) {
        if (glowScale > 0.01f) {
            float g = Math.min(1.75f, glowScale);
            float darkMul = isDark ? 1.0f : 0.62f;
            float energy = 0.64f + 0.42f * pulse;

            // Pass 1: Wide diffused atmospheric mist
            shaderPaint.setStrokeWidth(coreStrokePx + 8.6f * density);
            shaderPaint.setAlpha(toAlphaByte(0.085f * darkMul * energy * g * effectiveOpacity, 0.24f));
            drawParallelContour(canvas, (1.15f + 0.90f * pulse) * compactScale * density, shaderPaint);

            // Pass 2: Soft outer halo
            shaderPaint.setStrokeWidth(coreStrokePx + 5.4f * density);
            shaderPaint.setAlpha(toAlphaByte(0.165f * darkMul * energy * g * effectiveOpacity, 0.42f));
            drawParallelContour(canvas, (0.65f + 0.55f * pulse) * compactScale * density, shaderPaint);

            // Pass 3: Luminous mid bloom
            shaderPaint.setStrokeWidth(coreStrokePx + 2.8f * density);
            shaderPaint.setAlpha(toAlphaByte(0.34f * darkMul * energy * g * effectiveOpacity, 0.68f));
            drawParallelContour(canvas, (0.25f + 0.28f * pulse) * compactScale * density, shaderPaint);
        }

        // Pass 4: Crisp luminous optical core filament
        shaderPaint.setStrokeWidth(coreStrokePx);
        shaderPaint.setAlpha(toAlphaByte((0.86f + 0.12f * pulse) * effectiveOpacity, 0.98f));
        canvas.drawPath(contourPath, shaderPaint);
    }

    /** 10. Perplexity Liquid Shader (Listening): 5-pass Gaussian teal optical aura + Fresnel mist + liquid glass glint. */
    private void drawListeningPerplexitySonar(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(
                snap.getListeningStyle(), snap.getListeningColorValue());
        int slotBaseRgb = HexDotScopeRenderer.packRgb(listenBaseRgb[0], listenBaseRgb[1], listenBaseRgb[2]);
        int slotCoreRgb = HexDotScopeRenderer.packRgb(listenCoreRgb[0], listenCoreRgb[1], listenCoreRgb[2]);
        SweepGradient grad = ensureBrandOrHarmonicSweepGradient(effectiveBrand, slotBaseRgb, slotCoreRgb);
        float angleDeg = (phase * 22.0f) % 360.0f;
        shaderMatrix.setRotate(angleDeg, cachedCx, cachedCy);
        grad.setLocalMatrix(shaderMatrix);
        shaderPaint.setShader(grad);

        float glowScale = snap.getGlowIntensity();
        float pulse = clamp(0.18f + 0.82f * envelope, 0.18f, 1.16f);
        float coreStrokePx = (1.85f + 1.05f * pulse) * density;
        drawGaussianSweepContour(canvas, density, isDark, glowScale, compactScale, effectiveOpacity, coreStrokePx, pulse);

        // Two feather-soft voice-accelerated Fresnel liquid blooms exhaling smoothly outward
        float maxRippleOutPx = (3.6f + 2.6f * clamp(envelope, 0.0f, 1.0f)) * compactScale * density;
        float sonarProgress = phase * 0.15f;
        for (int r = 0; r < 2; r++) {
            float p = positiveMod(sonarProgress + (r * 0.5f), 1.0f);
            float easeOut = 1.0f - (1.0f - p) * (1.0f - p);
            float fade = smoothstep(0.0f, 0.18f, p) * (1.0f - smoothstep(0.28f, 1.0f, p));
            int ra = toAlphaByte(fade * (0.30f + 0.36f * envelope) * effectiveOpacity, 0.62f);
            if (ra >= 2) {
                int rgb = lerpRgb(frameBaseRgb, frameCoreRgb, 1.0f - p);
                strokePaint.setColor((ra << 24) | rgb);
                strokePaint.setStrokeWidth((1.45f - 0.65f * p) * density);
                drawParallelContour(canvas, easeOut * maxRippleOutPx, strokePaint);
            }
        }

        // Twin silky glassy ice-cyan specular highlights gliding cleanly around the rim
        float arcLen = perimeterLength * (0.16f + 0.08f * envelope);
        float travel = (phase * 0.14f) * perimeterLength;
        for (int b = 0; b < 2; b++) {
            float startD = travel + b * (perimeterLength * 0.5f);
            if (extractWrappedSegment(startD, arcLen, segmentPath)) {
                int sa = toAlphaByte((0.68f + 0.24f * envelope) * effectiveOpacity, 0.92f);
                if (sa >= 2) {
                    strokePaint.setColor((sa << 24) | coreRgb);
                    strokePaint.setStrokeWidth(1.15f * density);
                    canvas.drawPath(segmentPath, strokePaint);
                }
            }
        }
    }

    /** 11. Claude Code (Listening): 5-pass Gaussian warm terracotta-cream shimmer aura. */
    private void drawListeningClaudeSpark(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(
                snap.getListeningStyle(), snap.getListeningColorValue());
        int slotBaseRgb = HexDotScopeRenderer.packRgb(listenBaseRgb[0], listenBaseRgb[1], listenBaseRgb[2]);
        int slotCoreRgb = HexDotScopeRenderer.packRgb(listenCoreRgb[0], listenCoreRgb[1], listenCoreRgb[2]);
        SweepGradient grad = ensureBrandOrHarmonicSweepGradient(effectiveBrand, slotBaseRgb, slotCoreRgb);
        float angleDeg = (phase * 20.0f) % 360.0f;
        shaderMatrix.setRotate(angleDeg, cachedCx, cachedCy);
        grad.setLocalMatrix(shaderMatrix);
        shaderPaint.setShader(grad);

        float glowScale = snap.getGlowIntensity();
        float pulse = clamp(0.18f + 0.82f * envelope, 0.18f, 1.16f);
        float coreStrokePx = (1.90f + 1.05f * pulse) * density;
        drawGaussianSweepContour(canvas, density, isDark, glowScale, compactScale, effectiveOpacity, coreStrokePx, pulse);

        // Two silky Claude Code warm cream-gold shimmer arcs gliding counter to each other
        float shimmerLen = perimeterLength * (0.20f + 0.08f * envelope);
        float s1 = (phase * 0.13f) * perimeterLength;
        float s2 = perimeterLength - positiveMod((phase * 0.09f + 0.5f) * perimeterLength, perimeterLength);
        int sa = toAlphaByte((0.72f + 0.22f * pulse) * effectiveOpacity, 0.94f);
        if (sa >= 2) {
            strokePaint.setColor((sa << 24) | coreRgb);
            strokePaint.setStrokeWidth((1.45f + 0.45f * pulse) * density);
            if (extractWrappedSegment(s1, shimmerLen, segmentPath)) {
                canvas.drawPath(segmentPath, strokePaint);
            }
            if (extractWrappedSegment(s2, shimmerLen * 0.72f, segmentPath)) {
                canvas.drawPath(segmentPath, strokePaint);
            }
        }
    }

    /** 12. Google Gemini (Listening): editorial 5-pass Gaussian plasma aura + silky starlight glass reflection (zero stickers). */
    private void drawListeningGeminiStarlight(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(
                snap.getListeningStyle(), snap.getListeningColorValue());
        int slotBaseRgb = HexDotScopeRenderer.packRgb(listenBaseRgb[0], listenBaseRgb[1], listenBaseRgb[2]);
        int slotCoreRgb = HexDotScopeRenderer.packRgb(listenCoreRgb[0], listenCoreRgb[1], listenCoreRgb[2]);
        SweepGradient grad = ensureBrandOrHarmonicSweepGradient(effectiveBrand, slotBaseRgb, slotCoreRgb);
        float angleDeg = (phase * 24.0f) % 360.0f;
        shaderMatrix.setRotate(angleDeg, cachedCx, cachedCy);
        grad.setLocalMatrix(shaderMatrix);
        shaderPaint.setShader(grad);

        float pulse = clamp(0.18f + 0.82f * envelope, 0.18f, 1.18f);
        float glowScale = snap.getGlowIntensity();
        float coreStrokePx = (1.85f + 1.10f * pulse) * density;
        drawGaussianSweepContour(canvas, density, isDark, glowScale, compactScale, effectiveOpacity, coreStrokePx, pulse);

        // One ultra-clean liquid starlight-white glass reflection sheen gliding smoothly along the edge
        float sheenLen = perimeterLength * (0.20f + 0.08f * pulse);
        float travel = (phase * 0.13f) * perimeterLength;
        int sheenRgb = isDark ? 0xF2F7FF : coreRgb;
        if (extractWrappedSegment(travel, sheenLen, segmentPath)) {
            int sa = toAlphaByte((isDark ? 0.74f : 0.48f) * (0.72f + 0.28f * pulse) * effectiveOpacity, 0.90f);
            if (sa >= 2) {
                strokePaint.setColor((sa << 24) | sheenRgb);
                strokePaint.setStrokeWidth(1.10f * density);
                canvas.drawPath(segmentPath, strokePaint);
            }
        }
    }

    /** 13. Apple Intelligence / Siri Aura (Listening): lush 5-pass Gaussian chromatic pastel edge glow + pearlescent glide. */
    private void drawListeningSiriAura(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(
                snap.getListeningStyle(), snap.getListeningColorValue());
        int slotBaseRgb = HexDotScopeRenderer.packRgb(listenBaseRgb[0], listenBaseRgb[1], listenBaseRgb[2]);
        int slotCoreRgb = HexDotScopeRenderer.packRgb(listenCoreRgb[0], listenCoreRgb[1], listenCoreRgb[2]);
        SweepGradient grad = ensureBrandOrHarmonicSweepGradient(effectiveBrand, slotBaseRgb, slotCoreRgb);
        float angleDeg = (time * (48.0f + 42.0f * slowEnvelope)) % 360.0f;
        shaderMatrix.setRotate(angleDeg, cachedCx, cachedCy);
        grad.setLocalMatrix(shaderMatrix);
        shaderPaint.setShader(grad);

        float pulse = clamp(0.22f + 0.80f * envelope, 0.22f, 1.18f);
        float glowScale = snap.getGlowIntensity();
        float coreStrokePx = (1.95f + 1.15f * pulse) * density;
        drawGaussianSweepContour(canvas, density, isDark, glowScale * 1.12f, compactScale, effectiveOpacity, coreStrokePx, pulse);

        // Two silky pearlescent opposing light crests breathing around the Siri aura border
        float arcLen = perimeterLength * (0.18f + 0.08f * pulse);
        float travel = (time * 0.24f + phase * 0.06f) * perimeterLength;
        int pearlRgb = isDark ? 0xFFF8F1 : coreRgb;
        for (int b = 0; b < 2; b++) {
            if (extractWrappedSegment(travel + b * (perimeterLength * 0.5f), arcLen, segmentPath)) {
                int pa = toAlphaByte((isDark ? 0.66f : 0.44f) * effectiveOpacity, 0.86f);
                if (pa >= 2) {
                    strokePaint.setColor((pa << 24) | pearlRgb);
                    strokePaint.setStrokeWidth(1.15f * density);
                    canvas.drawPath(segmentPath, strokePaint);
                }
            }
        }
    }

    /** 14. Liquid Glass (Listening): iOS 26 / Raycast frosted optical rim + opposing bright specular & color caustic refractions. */
    private void drawListeningLiquidGlass(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(
                snap.getListeningStyle(), snap.getListeningColorValue());
        int slotBaseRgb = HexDotScopeRenderer.packRgb(listenBaseRgb[0], listenBaseRgb[1], listenBaseRgb[2]);
        int slotCoreRgb = HexDotScopeRenderer.packRgb(listenCoreRgb[0], listenCoreRgb[1], listenCoreRgb[2]);
        SweepGradient grad = ensureBrandOrHarmonicSweepGradient(effectiveBrand, slotBaseRgb, slotCoreRgb);
        float angleDeg = (time * 36.0f + phase * 12.0f) % 360.0f;
        shaderMatrix.setRotate(angleDeg, cachedCx, cachedCy);
        grad.setLocalMatrix(shaderMatrix);
        shaderPaint.setShader(grad);

        float pulse = clamp(0.18f + 0.80f * envelope, 0.18f, 1.14f);
        float glowScale = snap.getGlowIntensity();
        // Delicate translucent frosted glass base + soft diffused tint
        drawGaussianSweepContour(canvas, density, isDark, glowScale * 0.78f, compactScale, effectiveOpacity * 0.74f,
                (1.45f + 0.65f * pulse) * density, pulse);

        // Two crisp opposing optical glass specular refraction arcs
        float arcLen = perimeterLength * (0.22f + 0.08f * pulse);
        float travel = (time * 0.22f + phase * 0.05f) * perimeterLength;
        int specRgb = isDark ? 0xFFFFFF : coreRgb;
        if (extractWrappedSegment(travel, arcLen, segmentPath)) {
            int sa = toAlphaByte((isDark ? 0.88f : 0.68f) * effectiveOpacity, 0.96f);
            if (sa >= 2) {
                strokePaint.setColor((sa << 24) | specRgb);
                strokePaint.setStrokeWidth((1.55f + 0.55f * pulse) * density);
                canvas.drawPath(segmentPath, strokePaint);
            }
        }
        if (extractWrappedSegment(travel + perimeterLength * 0.5f, arcLen * 0.82f, segmentPath)) {
            int ca = toAlphaByte((isDark ? 0.72f : 0.56f) * effectiveOpacity, 0.88f);
            if (ca >= 2) {
                strokePaint.setColor((ca << 24) | baseRgb);
                strokePaint.setStrokeWidth((1.45f + 0.45f * pulse) * density);
                canvas.drawPath(segmentPath, strokePaint);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Processing Styles Dispatch (ALL 7 Styles)
    // -------------------------------------------------------------------------

    private void drawProcessingBorder(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        String style = snap.getProcessingStyle();
        if (RamblerWaveformSettings.PROCESSING_FLOW.equals(style)) {
            drawProcessingFlow(canvas, density, isDark, snap, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.PROCESSING_PULSE.equals(style)) {
            drawProcessingPulse(canvas, density, isDark, snap, compactScale, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.PROCESSING_SWEEP.equals(style)) {
            drawProcessingSweep(canvas, density, isDark, snap, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.PROCESSING_COMET_ORBIT.equals(style)) {
            drawProcessingCometOrbit(canvas, density, isDark, snap, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.PROCESSING_THINKING_WAVE.equals(style)) {
            drawProcessingThinkingWave(canvas, density, isDark, snap, compactScale, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE.equals(style)) {
            drawProcessingHarmonicRipple(canvas, density, isDark, snap, compactScale, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER.equals(style)) {
            drawProcessingPrismShimmer(canvas, density, isDark, snap, compactScale, effectiveOpacity, coreRgb);
        } else if (RamblerWaveformSettings.PROCESSING_PERPLEXITY_SONAR.equals(style)) {
            drawProcessingPerplexitySonar(canvas, density, isDark, snap, compactScale, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.PROCESSING_CLAUDE_SPARK.equals(style)) {
            drawProcessingClaudeSpark(canvas, density, isDark, snap, compactScale, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.PROCESSING_GEMINI_STARLIGHT.equals(style)) {
            drawProcessingGeminiStarlight(canvas, density, isDark, snap, compactScale, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.PROCESSING_SIRI_AURA.equals(style)) {
            drawProcessingSiriAura(canvas, density, isDark, snap, compactScale, effectiveOpacity, baseRgb, coreRgb);
        } else if (RamblerWaveformSettings.PROCESSING_LIQUID_GLASS.equals(style)) {
            drawProcessingLiquidGlass(canvas, density, isDark, snap, compactScale, effectiveOpacity, baseRgb, coreRgb);
        } else {
            drawProcessingFlow(canvas, density, isDark, snap, effectiveOpacity, baseRgb, coreRgb);
        }
    }

    /** 1. Smooth directional luminous energy wave circulating steadily around the border. */
    private void drawProcessingFlow(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        drawSubtleBaseTrack(canvas, density, isDark, effectiveOpacity * 0.28f, baseRgb);

        float glowScale = snap.getGlowIntensity();
        int waves = 2;
        float travel = (time * 0.58f) * perimeterLength;
        float waveLen = perimeterLength * 0.34f;

        for (int w = 0; w < waves; w++) {
            float startD = travel + (w * perimeterLength) / waves;
            if (extractWrappedSegment(startD, waveLen, segmentPath)) {
                if (glowScale > 0.01f) {
                    int ga = toAlphaByte((isDark ? 0.28f : 0.17f) * Math.min(1.6f, glowScale) * effectiveOpacity, 0.68f);
                    if (ga >= 2) {
                        glowPaint.setColor((ga << 24) | baseRgb);
                        glowPaint.setStrokeWidth(5.4f * density);
                        canvas.drawPath(segmentPath, glowPaint);
                    }
                }
                int ba = toAlphaByte(0.70f * effectiveOpacity, 1.0f);
                if (ba >= 2) {
                    strokePaint.setColor((ba << 24) | baseRgb);
                    strokePaint.setStrokeWidth(2.4f * density);
                    canvas.drawPath(segmentPath, strokePaint);
                }
            }
            // Brighter leading front half of the directional wave
            if (extractWrappedSegment(startD + waveLen * 0.45f, waveLen * 0.55f, segmentPath)) {
                int ca = toAlphaByte(0.92f * effectiveOpacity, 1.0f);
                if (ca >= 2) {
                    strokePaint.setColor((ca << 24) | coreRgb);
                    strokePaint.setStrokeWidth(1.9f * density);
                    canvas.drawPath(segmentPath, strokePaint);
                }
            }
        }
    }

    /** 2. Calm rhythmic breathing halo glow around the full contour. */
    private void drawProcessingPulse(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        float breath = 0.5f + 0.5f * (float) Math.sin(time * 2.5f);
        float glowScale = snap.getGlowIntensity();
        float expandPx = (0.8f + 2.4f * breath) * compactScale * density;

        if (glowScale > 0.01f) {
            float gScale = Math.min(1.7f, glowScale);
            int outerA = toAlphaByte((isDark ? 0.22f : 0.14f) * (0.45f + 0.55f * breath) * gScale * effectiveOpacity, 0.62f);
            if (outerA >= 2) {
                glowPaint.setColor((outerA << 24) | baseRgb);
                glowPaint.setStrokeWidth((4.2f + 2.8f * breath) * density);
                drawParallelContour(canvas, expandPx, glowPaint);
            }
            int midA = toAlphaByte((isDark ? 0.34f : 0.22f) * (0.50f + 0.50f * breath) * gScale * effectiveOpacity, 0.72f);
            if (midA >= 2) {
                glowPaint.setColor((midA << 24) | baseRgb);
                glowPaint.setStrokeWidth((2.8f + 1.4f * breath) * density);
                drawParallelContour(canvas, expandPx * 0.45f, glowPaint);
            }
        }

        int ringRgb = lerpRgb(frameBaseRgb, frameCoreRgb, 0.25f + 0.65f * breath);
        int ringAlpha = toAlphaByte((0.55f + 0.42f * breath) * effectiveOpacity, 1.0f);
        if (ringAlpha >= 2) {
            strokePaint.setColor((ringAlpha << 24) | ringRgb);
            strokePaint.setStrokeWidth((1.75f + 0.95f * breath) * density);
            canvas.drawPath(contourPath, strokePaint);
        }
    }

    /** 3. Crisp glowing highlight arc sweeping continuously around the perimeter. */
    private void drawProcessingSweep(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        drawSubtleBaseTrack(canvas, density, isDark, effectiveOpacity * 0.30f, baseRgb);

        float glowScale = snap.getGlowIntensity();
        float arcLen = perimeterLength * 0.26f;
        float headStart = (time * 0.82f) * perimeterLength;

        if (extractWrappedSegment(headStart, arcLen, segmentPath)) {
            if (glowScale > 0.01f) {
                int ga = toAlphaByte((isDark ? 0.34f : 0.22f) * Math.min(1.6f, glowScale) * effectiveOpacity, 0.72f);
                if (ga >= 2) {
                    glowPaint.setColor((ga << 24) | baseRgb);
                    glowPaint.setStrokeWidth(5.8f * density);
                    canvas.drawPath(segmentPath, glowPaint);
                }
            }
            int ba = toAlphaByte(0.76f * effectiveOpacity, 1.0f);
            if (ba >= 2) {
                strokePaint.setColor((ba << 24) | baseRgb);
                strokePaint.setStrokeWidth(2.6f * density);
                canvas.drawPath(segmentPath, strokePaint);
            }
        }

        // Crisp glowing inner highlight hotspot
        float hotLen = arcLen * 0.44f;
        if (extractWrappedSegment(headStart + (arcLen - hotLen) * 0.5f, hotLen, segmentPath)) {
            int ca = toAlphaByte(0.96f * effectiveOpacity, 1.0f);
            if (ca >= 2) {
                strokePaint.setColor((ca << 24) | coreRgb);
                strokePaint.setStrokeWidth(2.1f * density);
                canvas.drawPath(segmentPath, strokePaint);
            }
        }
    }

    /** 4. Bright incandescent comet head with smoothly tapered fading luminous tail. */
    private void drawProcessingCometOrbit(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        drawSubtleBaseTrack(canvas, density, isDark, effectiveOpacity * 0.20f, baseRgb);

        float glowScale = snap.getGlowIntensity();
        float headDist = (time * 0.88f) * perimeterLength;
        float tailTotal = perimeterLength * 0.42f;
        int tailSlices = 8;
        float sliceLen = tailTotal / tailSlices;

        for (int s = tailSlices - 1; s >= 0; s--) {
            float frac = 1.0f - (s / (float) tailSlices); // 1.0 near head, fades toward tail end
            float segStart = headDist - (s + 1) * sliceLen;
            if (extractWrappedSegment(segStart, sliceLen * 1.12f, segmentPath)) {
                int ta = toAlphaByte(frac * frac * 0.84f * effectiveOpacity, 0.92f);
                if (ta >= 2) {
                    int rgb = lerpRgb(frameBaseRgb, frameCoreRgb, frac * frac * 0.72f);
                    strokePaint.setColor((ta << 24) | rgb);
                    strokePaint.setStrokeWidth((0.9f + 2.1f * frac) * density);
                    canvas.drawPath(segmentPath, strokePaint);
                }
            }
        }

        // Incandescent comet head
        sampleContour(headDist, posScratch, normalScratch);
        float hx = posScratch[0];
        float hy = posScratch[1];
        if (glowScale > 0.01f) {
            int ga = toAlphaByte((isDark ? 0.42f : 0.26f) * Math.min(1.6f, glowScale) * effectiveOpacity, 0.78f);
            if (ga >= 2) {
                fillPaint.setColor((ga << 24) | baseRgb);
                canvas.drawCircle(hx, hy, 5.0f * density, fillPaint);
            }
        }
        int ha = toAlphaByte(0.98f * effectiveOpacity, 1.0f);
        if (ha >= 2) {
            fillPaint.setColor((ha << 24) | coreRgb);
            canvas.drawCircle(hx, hy, 2.35f * density, fillPaint);
        }
    }

    /** 5. Dual opposing harmonic phase waves gliding smoothly around the contour. */
    private void drawProcessingThinkingWave(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        int cycles = Math.max(2, Math.round(perimeterLength / (78.0f * density)));
        float ampPx = 3.2f * compactScale * density;
        float breath = 0.62f + 0.38f * (float) Math.sin(time * 2.1f);
        float glowScale = snap.getGlowIntensity();

        for (int strand = 0; strand < 2; strand++) {
            float sign = strand == 0 ? 1.0f : -1.0f;
            float strandPhase = time * (strand == 0 ? 2.9f : -2.2f) + strand * 1.3f;
            for (int i = 0; i < SPLINE_SAMPLES; i++) {
                float u = i / (float) SPLINE_SAMPLES;
                sampleContour(u * perimeterLength, posScratch, normalScratch);
                float disp = sign * (float) Math.sin(u * TAU * cycles + strandPhase) * ampPx * breath;
                splineX[i] = posScratch[0] + normalScratch[0] * disp;
                splineY[i] = posScratch[1] + normalScratch[1] * disp;
            }
            buildClosedSplinePath(SPLINE_SAMPLES, wavePath);

            if (strand == 0 && glowScale > 0.01f) {
                int ga = toAlphaByte((isDark ? 0.24f : 0.14f) * Math.min(1.6f, glowScale) * effectiveOpacity, 0.65f);
                if (ga >= 2) {
                    glowPaint.setColor((ga << 24) | baseRgb);
                    glowPaint.setStrokeWidth(4.4f * density);
                    canvas.drawPath(wavePath, glowPaint);
                }
            }
            int sa = toAlphaByte((strand == 0 ? 0.90f : 0.54f) * effectiveOpacity, 1.0f);
            if (sa >= 2) {
                strokePaint.setColor((sa << 24) | (strand == 0 ? coreRgb : baseRgb));
                strokePaint.setStrokeWidth((strand == 0 ? 1.85f : 1.35f) * density);
                canvas.drawPath(wavePath, strokePaint);
            }
        }

        // Gliding luminous phase crest bead
        float crestDist = (time * 0.56f) * perimeterLength;
        sampleContour(crestDist, posScratch, normalScratch);
        float crestU = positiveMod(crestDist / perimeterLength, 1.0f);
        float crestDisp = (float) Math.sin(crestU * TAU * cycles + time * 2.9f) * ampPx * breath;
        float cx = posScratch[0] + normalScratch[0] * crestDisp;
        float cy = posScratch[1] + normalScratch[1] * crestDisp;
        if (glowScale > 0.01f) {
            int ga = toAlphaByte(0.34f * Math.min(1.6f, glowScale) * effectiveOpacity, 0.70f);
            if (ga >= 2) {
                fillPaint.setColor((ga << 24) | baseRgb);
                canvas.drawCircle(cx, cy, 4.4f * density, fillPaint);
            }
        }
        int ca = toAlphaByte(0.92f * effectiveOpacity, 1.0f);
        if (ca >= 2) {
            fillPaint.setColor((ca << 24) | coreRgb);
            canvas.drawCircle(cx, cy, 2.0f * density, fillPaint);
        }
    }

    /** 6. Expanding/fading concentric border ripple waves pulsing outward from the contour. */
    private void drawProcessingHarmonicRipple(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        float glowScale = snap.getGlowIntensity();
        float maxRippleOutPx = 5.8f * compactScale * density;

        // 3 staggered expanding concentric ripples
        for (int r = 0; r < 3; r++) {
            float p = positiveMod(time * 0.68f + (r / 3.0f), 1.0f);
            float easeOut = 1.0f - (1.0f - p) * (1.0f - p);
            float birth = smoothstep(0.0f, 0.14f, p);
            float fade = 1.0f - smoothstep(0.18f, 1.0f, p);
            float rippleAlpha = birth * fade * (isDark ? 0.72f : 0.56f)
                    * (0.72f + 0.28f * Math.min(1.6f, glowScale)) * effectiveOpacity;
            int ra = toAlphaByte(rippleAlpha, 0.88f);
            if (ra >= 2) {
                int rgb = lerpRgb(frameBaseRgb, frameCoreRgb, 1.0f - p);
                strokePaint.setColor((ra << 24) | rgb);
                strokePaint.setStrokeWidth((2.1f - 1.0f * p) * density);
                drawParallelContour(canvas, easeOut * maxRippleOutPx, strokePaint);
            }
        }

        // Crisp core contour anchor ring
        int coreAlpha = toAlphaByte(0.84f * effectiveOpacity, 1.0f);
        if (coreAlpha >= 2) {
            strokePaint.setColor((coreAlpha << 24) | coreRgb);
            strokePaint.setStrokeWidth(1.85f * density);
            canvas.drawPath(contourPath, strokePaint);
        }
    }

    /** 7. Iridescent multi-hue crystalline shimmer sweeping cleanly around the border. */
    private void drawProcessingPrismShimmer(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity,
            int coreRgb) {
        int slotBaseRgb = HexDotScopeRenderer.packRgb(processBaseRgb[0], processBaseRgb[1], processBaseRgb[2]);
        int slotCoreRgb = HexDotScopeRenderer.packRgb(processCoreRgb[0], processCoreRgb[1], processCoreRgb[2]);
        SweepGradient prism = ensurePrismGradient(slotBaseRgb, slotCoreRgb);
        float glowScale = snap.getGlowIntensity();
        float angleDeg = (time * 84.0f) % 360.0f;

        shaderMatrix.setRotate(angleDeg, cachedCx, cachedCy);
        prism.setLocalMatrix(shaderMatrix);
        shaderPaint.setShader(prism);

        if (glowScale > 0.01f) {
            shaderPaint.setStrokeWidth(5.0f * density);
            shaderPaint.setAlpha(toAlphaByte((isDark ? 0.30f : 0.18f) * Math.min(1.7f, glowScale) * effectiveOpacity, 0.70f));
            drawParallelContour(canvas, 0.8f * compactScale * density, shaderPaint);
        }

        shaderPaint.setStrokeWidth(2.35f * density);
        shaderPaint.setAlpha(toAlphaByte(0.92f * effectiveOpacity, 1.0f));
        canvas.drawPath(contourPath, shaderPaint);

        // Two counter-gliding crystalline specular highlight glints
        float glintLen = perimeterLength * 0.12f;
        float g1 = (time * 0.95f) * perimeterLength;
        float g2 = perimeterLength - positiveMod((time * 0.64f + 0.37f) * perimeterLength, perimeterLength);
        int ga = toAlphaByte(0.78f * effectiveOpacity, 0.95f);
        if (ga >= 2) {
            strokePaint.setColor((ga << 24) | coreRgb);
            strokePaint.setStrokeWidth(1.75f * density);
            if (extractWrappedSegment(g1, glintLen, segmentPath)) {
                canvas.drawPath(segmentPath, strokePaint);
            }
            if (extractWrappedSegment(g2, glintLen * 0.8f, segmentPath)) {
                canvas.drawPath(segmentPath, strokePaint);
            }
        }
    }

    /** 8. Perplexity Liquid Shader (Processing): 5-pass Gaussian teal glow + glassy dual orbital scanner. */
    private void drawProcessingPerplexitySonar(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(
                snap.getProcessingStyle(), snap.getProcessingColorValue());
        int slotBaseRgb = HexDotScopeRenderer.packRgb(processBaseRgb[0], processBaseRgb[1], processBaseRgb[2]);
        int slotCoreRgb = HexDotScopeRenderer.packRgb(processCoreRgb[0], processCoreRgb[1], processCoreRgb[2]);
        SweepGradient grad = ensureBrandOrHarmonicSweepGradient(effectiveBrand, slotBaseRgb, slotCoreRgb);
        float glowScale = snap.getGlowIntensity();
        shaderMatrix.setRotate((time * 88.0f) % 360.0f, cachedCx, cachedCy);
        grad.setLocalMatrix(shaderMatrix);
        shaderPaint.setShader(grad);

        drawGaussianSweepContour(canvas, density, isDark, glowScale, compactScale, effectiveOpacity,
                1.95f * density, 0.56f);

        float arcLen = perimeterLength * 0.24f;
        float travel = (time * 0.64f) * perimeterLength;
        for (int b = 0; b < 2; b++) {
            float startD = travel + b * (perimeterLength * 0.5f);
            if (extractWrappedSegment(startD, arcLen, segmentPath)) {
                int sa = toAlphaByte(0.86f * effectiveOpacity, 0.96f);
                if (sa >= 2) {
                    strokePaint.setColor((sa << 24) | coreRgb);
                    strokePaint.setStrokeWidth(1.65f * density);
                    canvas.drawPath(segmentPath, strokePaint);
                }
            }
        }
    }

    /** 9. Claude Code (Processing): 5-pass Gaussian warm terracotta-cream shimmer + dual ember arcs. */
    private void drawProcessingClaudeSpark(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(
                snap.getProcessingStyle(), snap.getProcessingColorValue());
        int slotBaseRgb = HexDotScopeRenderer.packRgb(processBaseRgb[0], processBaseRgb[1], processBaseRgb[2]);
        int slotCoreRgb = HexDotScopeRenderer.packRgb(processCoreRgb[0], processCoreRgb[1], processCoreRgb[2]);
        SweepGradient grad = ensureBrandOrHarmonicSweepGradient(effectiveBrand, slotBaseRgb, slotCoreRgb);
        float glowScale = snap.getGlowIntensity();
        float breath = 0.62f + 0.34f * (float) Math.sin(time * 2.4f);
        shaderMatrix.setRotate((time * 82.0f) % 360.0f, cachedCx, cachedCy);
        grad.setLocalMatrix(shaderMatrix);
        shaderPaint.setShader(grad);

        drawGaussianSweepContour(canvas, density, isDark, glowScale, compactScale, effectiveOpacity,
                2.0f * density, breath);

        float arcLen = perimeterLength * 0.22f;
        float travel = (time * 0.54f) * perimeterLength;
        for (int b = 0; b < 2; b++) {
            float startD = travel + b * (perimeterLength * 0.5f);
            if (extractWrappedSegment(startD, arcLen, segmentPath)) {
                int fa = toAlphaByte(0.84f * effectiveOpacity, 0.94f);
                if (fa >= 2) {
                    strokePaint.setColor((fa << 24) | coreRgb);
                    strokePaint.setStrokeWidth(1.60f * density);
                    canvas.drawPath(segmentPath, strokePaint);
                }
            }
        }
    }

    /** 10. Google Gemini (Processing): editorial 5-pass Gaussian rotating plasma sweep + silky starlight glass reflection (zero stickers). */
    private void drawProcessingGeminiStarlight(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(
                snap.getProcessingStyle(), snap.getProcessingColorValue());
        int slotBaseRgb = HexDotScopeRenderer.packRgb(processBaseRgb[0], processBaseRgb[1], processBaseRgb[2]);
        int slotCoreRgb = HexDotScopeRenderer.packRgb(processCoreRgb[0], processCoreRgb[1], processCoreRgb[2]);
        SweepGradient grad = ensureBrandOrHarmonicSweepGradient(effectiveBrand, slotBaseRgb, slotCoreRgb);
        float glowScale = snap.getGlowIntensity();
        float angleDeg = (time * 96.0f) % 360.0f;

        shaderMatrix.setRotate(angleDeg, cachedCx, cachedCy);
        grad.setLocalMatrix(shaderMatrix);
        shaderPaint.setShader(grad);

        float breath = 0.55f + 0.25f * (float) Math.sin(time * 2.8f);
        drawGaussianSweepContour(canvas, density, isDark, glowScale, compactScale, effectiveOpacity,
                2.05f * density, breath);

        float sheenLen = perimeterLength * 0.24f;
        float travel = (time * 0.62f) * perimeterLength;
        int sheenRgb = isDark ? 0xF2F7FF : coreRgb;
        if (extractWrappedSegment(travel, sheenLen, segmentPath)) {
            int sa = toAlphaByte((isDark ? 0.80f : 0.52f) * effectiveOpacity, 0.92f);
            if (sa >= 2) {
                strokePaint.setColor((sa << 24) | sheenRgb);
                strokePaint.setStrokeWidth(1.25f * density);
                canvas.drawPath(segmentPath, strokePaint);
            }
        }
    }

    /** 11. Apple Intelligence / Siri Aura (Processing): continuous rotating Gaussian pastel aura + opposing pearlescent waves. */
    private void drawProcessingSiriAura(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(
                snap.getProcessingStyle(), snap.getProcessingColorValue());
        int slotBaseRgb = HexDotScopeRenderer.packRgb(processBaseRgb[0], processBaseRgb[1], processBaseRgb[2]);
        int slotCoreRgb = HexDotScopeRenderer.packRgb(processCoreRgb[0], processCoreRgb[1], processCoreRgb[2]);
        SweepGradient grad = ensureBrandOrHarmonicSweepGradient(effectiveBrand, slotBaseRgb, slotCoreRgb);
        float glowScale = snap.getGlowIntensity();
        float breath = 0.62f + 0.28f * (float) Math.sin(time * 2.6f);
        shaderMatrix.setRotate((time * 108.0f) % 360.0f, cachedCx, cachedCy);
        grad.setLocalMatrix(shaderMatrix);
        shaderPaint.setShader(grad);

        drawGaussianSweepContour(canvas, density, isDark, glowScale * 1.12f, compactScale, effectiveOpacity,
                2.10f * density, breath);

        float arcLen = perimeterLength * 0.22f;
        float travel = (time * 0.58f) * perimeterLength;
        int pearlRgb = isDark ? 0xFFF8F1 : coreRgb;
        for (int b = 0; b < 2; b++) {
            if (extractWrappedSegment(travel + b * (perimeterLength * 0.5f), arcLen, segmentPath)) {
                int pa = toAlphaByte((isDark ? 0.74f : 0.48f) * effectiveOpacity, 0.90f);
                if (pa >= 2) {
                    strokePaint.setColor((pa << 24) | pearlRgb);
                    strokePaint.setStrokeWidth(1.30f * density);
                    canvas.drawPath(segmentPath, strokePaint);
                }
            }
        }
    }

    /** 12. Liquid Glass (Processing): frosted optical refraction ring with smooth counter-gliding specular reflections. */
    private void drawProcessingLiquidGlass(
            Canvas canvas,
            float density,
            boolean isDark,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float compactScale,
            float effectiveOpacity,
            int baseRgb,
            int coreRgb) {
        String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(
                snap.getProcessingStyle(), snap.getProcessingColorValue());
        int slotBaseRgb = HexDotScopeRenderer.packRgb(processBaseRgb[0], processBaseRgb[1], processBaseRgb[2]);
        int slotCoreRgb = HexDotScopeRenderer.packRgb(processCoreRgb[0], processCoreRgb[1], processCoreRgb[2]);
        SweepGradient grad = ensureBrandOrHarmonicSweepGradient(effectiveBrand, slotBaseRgb, slotCoreRgb);
        float glowScale = snap.getGlowIntensity();
        shaderMatrix.setRotate((time * 74.0f) % 360.0f, cachedCx, cachedCy);
        grad.setLocalMatrix(shaderMatrix);
        shaderPaint.setShader(grad);

        drawGaussianSweepContour(canvas, density, isDark, glowScale * 0.80f, compactScale, effectiveOpacity * 0.76f,
                1.65f * density, 0.55f);

        float arcLen = perimeterLength * 0.26f;
        float travel = (time * 0.66f) * perimeterLength;
        int specRgb = isDark ? 0xFFFFFF : coreRgb;
        if (extractWrappedSegment(travel, arcLen, segmentPath)) {
            int sa = toAlphaByte((isDark ? 0.90f : 0.68f) * effectiveOpacity, 0.96f);
            if (sa >= 2) {
                strokePaint.setColor((sa << 24) | specRgb);
                strokePaint.setStrokeWidth(1.75f * density);
                canvas.drawPath(segmentPath, strokePaint);
            }
        }
        if (extractWrappedSegment(travel + perimeterLength * 0.5f, arcLen * 0.82f, segmentPath)) {
            int ca = toAlphaByte((isDark ? 0.74f : 0.56f) * effectiveOpacity, 0.90f);
            if (ca >= 2) {
                strokePaint.setColor((ca << 24) | baseRgb);
                strokePaint.setStrokeWidth(1.55f * density);
                canvas.drawPath(segmentPath, strokePaint);
            }
        }
    }

    // -------------------------------------------------------------------------
    // 280 ms Celebratory Commit Sweep
    // -------------------------------------------------------------------------

    private void drawCommitSweep(
            Canvas canvas,
            float density,
            boolean isDark,
            int themeAccent,
            RamblerWaveformSettings.SettingsSnapshot snap,
            float progress,
            boolean reduceMotion) {
        float slotAlpha;
        String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(
                snap.getProcessingStyle(), snap.getProcessingColorValue());
        if (effectiveBrand != null) {
            RamblerAiBrandWaveformRenderer.resolveBrandPaletteById(
                    effectiveBrand, isDark, true, sweepBaseRgb, sweepCoreRgb);
            slotAlpha = 1.0f;
        } else {
            slotAlpha = HexDotScopeRenderer.resolveSlotColors(
                    snap.getProcessingColorValue(),
                    isDark,
                    themeAccent,
                    true,
                    sweepBaseRgb,
                    sweepCoreRgb,
                    hsvScratch);
        }
        int baseRgb = HexDotScopeRenderer.packRgb(sweepBaseRgb[0], sweepBaseRgb[1], sweepBaseRgb[2]);
        int coreRgb = HexDotScopeRenderer.packRgb(sweepCoreRgb[0], sweepCoreRgb[1], sweepCoreRgb[2]);

        float rise = 0.25f + 0.75f * smoothstep(0.0f, 0.10f, progress);
        float decay = 1.0f - smoothstep(0.55f, 1.0f, progress);
        float env = clamp(rise * decay * slotAlpha, 0.0f, 1.0f);
        if (env <= 0.005f) {
            return;
        }

        float glowScale = Math.max(0.5f, Math.min(1.6f, snap.getGlowIntensity()));
        if (reduceMotion) {
            int ha = toAlphaByte((isDark ? 0.36f : 0.24f) * env, 0.72f);
            if (ha >= 2) {
                glowPaint.setColor((ha << 24) | baseRgb);
                glowPaint.setStrokeWidth(4.2f * density);
                canvas.drawPath(contourPath, glowPaint);
            }
            int ca = toAlphaByte(0.92f * env, 1.0f);
            if (ca >= 2) {
                strokePaint.setColor((ca << 24) | coreRgb);
                strokePaint.setStrokeWidth(2.4f * density);
                canvas.drawPath(contourPath, strokePaint);
            }
            return;
        }

        // Cubic ease-out 360-degree celebratory light sweep around the entire contour
        float inv = 1.0f - progress;
        float eased = 1.0f - inv * inv * inv;
        float headDist = eased * perimeterLength;
        float wakeLen = Math.min(headDist, perimeterLength * 0.48f);
        float wakeStart = headDist - wakeLen;

        // Subtle celebratory completion flash across full contour near end of sweep
        if (progress > 0.58f) {
            float flashEnv = (float) Math.sin(((progress - 0.58f) / 0.42f) * Math.PI);
            int fa = toAlphaByte((isDark ? 0.34f : 0.22f) * flashEnv * slotAlpha, 0.65f);
            if (fa >= 2) {
                glowPaint.setColor((fa << 24) | coreRgb);
                glowPaint.setStrokeWidth(4.5f * density);
                canvas.drawPath(contourPath, glowPaint);
            }
        }

        if (wakeLen > 0.5f && extractWrappedSegment(wakeStart, wakeLen, segmentPath)) {
            int ga = toAlphaByte((isDark ? 0.44f : 0.28f) * env * glowScale, 0.80f);
            if (ga >= 2) {
                glowPaint.setColor((ga << 24) | baseRgb);
                glowPaint.setStrokeWidth(6.4f * density);
                canvas.drawPath(segmentPath, glowPaint);
            }
            int wa = toAlphaByte(0.86f * env, 1.0f);
            if (wa >= 2) {
                strokePaint.setColor((wa << 24) | baseRgb);
                strokePaint.setStrokeWidth(2.8f * density);
                canvas.drawPath(segmentPath, strokePaint);
            }
        }

        // Bright incandescent leading arc + flash bead
        float leadLen = Math.min(headDist, perimeterLength * 0.18f);
        if (leadLen > 0.5f && extractWrappedSegment(headDist - leadLen, leadLen, segmentPath)) {
            int la = toAlphaByte(0.98f * env, 1.0f);
            if (la >= 2) {
                strokePaint.setColor((la << 24) | coreRgb);
                strokePaint.setStrokeWidth(2.4f * density);
                canvas.drawPath(segmentPath, strokePaint);
            }
        }

        sampleContour(headDist, posScratch, normalScratch);
        int headGlowA = toAlphaByte(0.50f * env * glowScale, 0.85f);
        if (headGlowA >= 2) {
            fillPaint.setColor((headGlowA << 24) | baseRgb);
            canvas.drawCircle(posScratch[0], posScratch[1], 5.6f * density, fillPaint);
        }
        int headCoreA = toAlphaByte(0.98f * env, 1.0f);
        if (headCoreA >= 2) {
            fillPaint.setColor((headCoreA << 24) | coreRgb);
            canvas.drawCircle(posScratch[0], posScratch[1], 2.6f * density, fillPaint);
        }
    }

    // -------------------------------------------------------------------------
    // Cached Geometry, Perimeter Sampling & Parallel Offset Contours
    // -------------------------------------------------------------------------

    private boolean ensureContourGeometry(RectF bounds, float cornerRadiusPx) {
        float left = bounds.left;
        float top = bounds.top;
        float width = bounds.width();
        float height = bounds.height();
        if (geometryValid
                && Math.abs(left - cachedLeft) < 0.01f
                && Math.abs(top - cachedTop) < 0.01f
                && Math.abs(width - cachedWidth) < 0.01f
                && Math.abs(height - cachedHeight) < 0.01f
                && Math.abs(cornerRadiusPx - cachedCornerRadius) < 0.01f) {
            return perimeterLength > 1.0f;
        }

        cachedLeft = left;
        cachedTop = top;
        cachedWidth = width;
        cachedHeight = height;
        cachedCornerRadius = cornerRadiusPx;
        contourRect.set(left, top, left + width, top + height);
        cachedCx = left + width * 0.5f;
        cachedCy = top + height * 0.5f;

        float maxRadius = Math.min(width, height) * 0.5f;
        cachedClampedRadius = clamp(cornerRadiusPx, 0.0f, maxRadius);
        cachedIsCircle = Math.abs(width - height) <= 0.5f && cornerRadiusPx >= maxRadius - 0.5f;
        cachedCircleRadius = maxRadius;

        contourPath.rewind();
        if (cachedIsCircle) {
            contourPath.addCircle(cachedCx, cachedCy, cachedCircleRadius, Path.Direction.CW);
        } else {
            contourPath.addRoundRect(
                    contourRect, cachedClampedRadius, cachedClampedRadius, Path.Direction.CW);
        }
        contourMeasure.setPath(contourPath, true);
        float measuredLength = contourMeasure.getLength();
        if (Float.isFinite(measuredLength) && measuredLength > 1.0f) {
            useAnalyticalPerimeter = false;
            perimeterLength = measuredLength;
        } else {
            // Pure-math fallback only if platform PathMeasure is a no-op shadow (e.g. Robolectric LEGACY)
            useAnalyticalPerimeter = true;
            perimeterLength = computeAnalyticalPerimeter(width, height, cachedClampedRadius, cachedIsCircle);
        }
        geometryValid = perimeterLength > 1.0f;
        geometryRebuildCount++;
        return geometryValid;
    }

    private void drawSubtleBaseTrack(
            Canvas canvas, float density, boolean isDark, float alpha, int baseRgb) {
        int a = toAlphaByte(alpha * (isDark ? 1.0f : 0.85f), 0.45f);
        if (a < 2) {
            return;
        }
        strokePaint.setColor((a << 24) | baseRgb);
        strokePaint.setStrokeWidth(1.1f * density);
        canvas.drawPath(contourPath, strokePaint);
    }

    private void drawParallelContour(Canvas canvas, float outwardOffsetPx, Paint paint) {
        if (Math.abs(outwardOffsetPx) < 0.05f) {
            canvas.drawPath(contourPath, paint);
            return;
        }
        if (cachedIsCircle) {
            float r = Math.max(0.5f, cachedCircleRadius + outwardOffsetPx);
            canvas.drawCircle(cachedCx, cachedCy, r, paint);
            return;
        }
        scratchRect.set(
                contourRect.left - outwardOffsetPx,
                contourRect.top - outwardOffsetPx,
                contourRect.right + outwardOffsetPx,
                contourRect.bottom + outwardOffsetPx);
        float r = Math.max(0.0f, cachedClampedRadius + outwardOffsetPx);
        canvas.drawRoundRect(scratchRect, r, r, paint);
    }

    private void sampleContour(float distancePx, float[] outPos, float[] outNormal) {
        float d = positiveMod(distancePx, perimeterLength);
        if (useAnalyticalPerimeter || !contourMeasure.getPosTan(d, outPos, tanScratch)) {
            sampleAnalyticalContour(d, outPos, tanScratch);
        }
        computeOutwardNormal(
                outPos[0], outPos[1],
                tanScratch[0], tanScratch[1],
                cachedCx, cachedCy,
                outNormal);
    }

    private static float computeAnalyticalPerimeter(
            float width, float height, float radius, boolean isCircle) {
        if (isCircle) {
            return TAU * (Math.min(width, height) * 0.5f);
        }
        float sh = Math.max(0.0f, width - 2.0f * radius);
        float sv = Math.max(0.0f, height - 2.0f * radius);
        return 2.0f * sh + 2.0f * sv + TAU * radius;
    }

    private void sampleAnalyticalContour(float distancePx, float[] outPos, float[] outTan) {
        if (cachedIsCircle) {
            float r = Math.max(0.5f, cachedCircleRadius);
            float theta = distancePx / r;
            float cos = (float) Math.cos(theta);
            float sin = (float) Math.sin(theta);
            outPos[0] = cachedCx + r * cos;
            outPos[1] = cachedCy + r * sin;
            outTan[0] = -sin;
            outTan[1] = cos;
            return;
        }

        float l = contourRect.left;
        float t = contourRect.top;
        float rEdge = contourRect.right;
        float b = contourRect.bottom;
        float rad = cachedClampedRadius;
        float sh = Math.max(0.0f, cachedWidth - 2.0f * rad);
        float sv = Math.max(0.0f, cachedHeight - 2.0f * rad);
        float qa = (float) (Math.PI * 0.5) * rad;
        float d = distancePx;

        // 1. Top straight edge (left -> right)
        if (d < sh) {
            outPos[0] = l + rad + d;
            outPos[1] = t;
            outTan[0] = 1.0f;
            outTan[1] = 0.0f;
            return;
        }
        d -= sh;

        // 2. Top-right quarter arc (-PI/2 -> 0)
        if (d < qa && rad > 1e-4f) {
            float a = (float) (-Math.PI * 0.5) + d / rad;
            float cos = (float) Math.cos(a);
            float sin = (float) Math.sin(a);
            outPos[0] = (rEdge - rad) + rad * cos;
            outPos[1] = (t + rad) + rad * sin;
            outTan[0] = -sin;
            outTan[1] = cos;
            return;
        }
        d -= qa;

        // 3. Right straight edge (top -> bottom)
        if (d < sv) {
            outPos[0] = rEdge;
            outPos[1] = t + rad + d;
            outTan[0] = 0.0f;
            outTan[1] = 1.0f;
            return;
        }
        d -= sv;

        // 4. Bottom-right quarter arc (0 -> +PI/2)
        if (d < qa && rad > 1e-4f) {
            float a = d / rad;
            float cos = (float) Math.cos(a);
            float sin = (float) Math.sin(a);
            outPos[0] = (rEdge - rad) + rad * cos;
            outPos[1] = (b - rad) + rad * sin;
            outTan[0] = -sin;
            outTan[1] = cos;
            return;
        }
        d -= qa;

        // 5. Bottom straight edge (right -> left)
        if (d < sh) {
            outPos[0] = rEdge - rad - d;
            outPos[1] = b;
            outTan[0] = -1.0f;
            outTan[1] = 0.0f;
            return;
        }
        d -= sh;

        // 6. Bottom-left quarter arc (+PI/2 -> +PI)
        if (d < qa && rad > 1e-4f) {
            float a = (float) (Math.PI * 0.5) + d / rad;
            float cos = (float) Math.cos(a);
            float sin = (float) Math.sin(a);
            outPos[0] = (l + rad) + rad * cos;
            outPos[1] = (b - rad) + rad * sin;
            outTan[0] = -sin;
            outTan[1] = cos;
            return;
        }
        d -= qa;

        // 7. Left straight edge (bottom -> top)
        if (d < sv) {
            outPos[0] = l;
            outPos[1] = b - rad - d;
            outTan[0] = 0.0f;
            outTan[1] = -1.0f;
            return;
        }
        d -= sv;

        // 8. Top-left quarter arc (+PI -> +3*PI/2)
        if (rad > 1e-4f) {
            float a = (float) Math.PI + clamp(d, 0.0f, qa) / rad;
            float cos = (float) Math.cos(a);
            float sin = (float) Math.sin(a);
            outPos[0] = (l + rad) + rad * cos;
            outPos[1] = (t + rad) + rad * sin;
            outTan[0] = -sin;
            outTan[1] = cos;
        } else {
            outPos[0] = l;
            outPos[1] = t;
            outTan[0] = 1.0f;
            outTan[1] = 0.0f;
        }
    }

    /**
     * Derives the unit outward normal from a closed {@link Path.Direction#CW} tangent
     * {@code (tanY, -tanX)}, guaranteeing orientation strictly away from the contour center.
     */
    static void computeOutwardNormal(
            float px,
            float py,
            float tanX,
            float tanY,
            float centerX,
            float centerY,
            float[] outNormal) {
        float nx = tanY;
        float ny = -tanX;
        float lenSq = nx * nx + ny * ny;
        float rx = px - centerX;
        float ry = py - centerY;
        if (lenSq > 1e-10f) {
            float invLen = 1.0f / (float) Math.sqrt(lenSq);
            nx *= invLen;
            ny *= invLen;
            if (nx * rx + ny * ry < 0.0f) {
                nx = -nx;
                ny = -ny;
            }
        } else {
            float rLenSq = rx * rx + ry * ry;
            if (rLenSq > 1e-10f) {
                float invR = 1.0f / (float) Math.sqrt(rLenSq);
                nx = rx * invR;
                ny = ry * invR;
            } else {
                nx = 0.0f;
                ny = -1.0f;
            }
        }
        outNormal[0] = nx;
        outNormal[1] = ny;
    }

    private boolean extractWrappedSegment(float startDistPx, float lengthPx, Path outPath) {
        outPath.rewind();
        if (perimeterLength <= 1.0f || lengthPx <= 0.5f) {
            return false;
        }
        float len = Math.min(lengthPx, perimeterLength);
        float start = positiveMod(startDistPx, perimeterLength);
        if (useAnalyticalPerimeter) {
            int steps = clampInt((int) Math.ceil(len / 8.0f), 8, 32);
            for (int i = 0; i <= steps; i++) {
                float d = positiveMod(start + (len * i) / steps, perimeterLength);
                sampleAnalyticalContour(d, posScratch, tanScratch);
                if (i == 0) {
                    outPath.moveTo(posScratch[0], posScratch[1]);
                } else {
                    outPath.lineTo(posScratch[0], posScratch[1]);
                }
            }
            return true;
        }
        if (perimeterLength - start < 0.25f) {
            start = 0.0f;
        }
        if (start + len <= perimeterLength) {
            return contourMeasure.getSegment(start, start + len, outPath, true);
        }
        boolean addedFirst = contourMeasure.getSegment(start, perimeterLength, outPath, true);
        float remainder = (start + len) - perimeterLength;
        if (remainder > 0.25f) {
            boolean addedSecond = contourMeasure.getSegment(0.0f, remainder, outPath, !addedFirst);
            return addedFirst || addedSecond;
        }
        return addedFirst;
    }

    private void buildClosedSplinePath(int count, Path outPath) {
        outPath.rewind();
        float startMidX = (splineX[count - 1] + splineX[0]) * 0.5f;
        float startMidY = (splineY[count - 1] + splineY[0]) * 0.5f;
        outPath.moveTo(startMidX, startMidY);
        for (int i = 0; i < count; i++) {
            int next = (i + 1) % count;
            outPath.quadTo(
                    splineX[i],
                    splineY[i],
                    (splineX[i] + splineX[next]) * 0.5f,
                    (splineY[i] + splineY[next]) * 0.5f);
        }
        outPath.close();
    }

    // -------------------------------------------------------------------------
    // Zero-Alloc Cached SweepGradient Management
    // -------------------------------------------------------------------------

    private SweepGradient ensureGlifGradient() {
        if (cachedGradient != null
                && cachedGradKind == GRADIENT_KIND_GLIF
                && Math.abs(cachedCx - cachedGradCx) < 0.05f
                && Math.abs(cachedCy - cachedGradCy) < 0.05f) {
            return cachedGradient;
        }
        gradColors5[0] = GLIF_BLUE;
        gradColors5[1] = GLIF_RED;
        gradColors5[2] = GLIF_YELLOW;
        gradColors5[3] = GLIF_GREEN;
        gradColors5[4] = GLIF_BLUE;
        cachedGradient = new SweepGradient(cachedCx, cachedCy, gradColors5, GLIF_POSITIONS);
        cachedGradKind = GRADIENT_KIND_GLIF;
        cachedGradColorA = GLIF_BLUE;
        cachedGradColorB = GLIF_GREEN;
        cachedGradCx = cachedCx;
        cachedGradCy = cachedCy;
        gradientRebuildCount++;
        return cachedGradient;
    }

    private SweepGradient ensureAuroraGradient(int baseRgb, int coreRgb) {
        if (cachedGradient != null
                && cachedGradKind == GRADIENT_KIND_AURORA
                && cachedGradColorA == baseRgb
                && cachedGradColorB == coreRgb
                && Math.abs(cachedCx - cachedGradCx) < 0.05f
                && Math.abs(cachedCy - cachedGradCy) < 0.05f) {
            return cachedGradient;
        }
        int baseArgb = 0xFF000000 | baseRgb;
        int coreArgb = 0xFF000000 | coreRgb;
        int hueMinus = shiftColorHue(baseArgb, -28.0f, 1.08f, 1.0f);
        int huePlus = shiftColorHue(baseArgb, 34.0f, 1.12f, 1.04f);
        gradColors5[0] = hueMinus;
        gradColors5[1] = baseArgb;
        gradColors5[2] = coreArgb;
        gradColors5[3] = huePlus;
        gradColors5[4] = hueMinus;
        cachedGradient = new SweepGradient(cachedCx, cachedCy, gradColors5, AURORA_POSITIONS);
        cachedGradKind = GRADIENT_KIND_AURORA;
        cachedGradColorA = baseRgb;
        cachedGradColorB = coreRgb;
        cachedGradCx = cachedCx;
        cachedGradCy = cachedCy;
        gradientRebuildCount++;
        return cachedGradient;
    }

    private SweepGradient ensurePrismGradient(int baseRgb, int coreRgb) {
        if (cachedGradient != null
                && cachedGradKind == GRADIENT_KIND_PRISM
                && cachedGradColorA == baseRgb
                && cachedGradColorB == coreRgb
                && Math.abs(cachedCx - cachedGradCx) < 0.05f
                && Math.abs(cachedCy - cachedGradCy) < 0.05f) {
            return cachedGradient;
        }
        int baseArgb = 0xFF000000 | baseRgb;
        int coreArgb = 0xFF000000 | coreRgb;
        int c0 = shiftColorHue(baseArgb, -44.0f, 1.12f, 1.02f);
        int c1 = shiftColorHue(baseArgb, -16.0f, 1.04f, 1.04f);
        int c3 = shiftColorHue(baseArgb, 24.0f, 1.10f, 1.05f);
        int c4 = shiftColorHue(baseArgb, 56.0f, 1.14f, 1.02f);
        int c5 = shiftColorHue(baseArgb, 18.0f, 1.02f, 1.00f);
        gradColors7[0] = c0;
        gradColors7[1] = c1;
        gradColors7[2] = coreArgb;
        gradColors7[3] = c3;
        gradColors7[4] = c4;
        gradColors7[5] = c5;
        gradColors7[6] = c0;
        cachedGradient = new SweepGradient(cachedCx, cachedCy, gradColors7, PRISM_POSITIONS);
        cachedGradKind = GRADIENT_KIND_PRISM;
        cachedGradColorA = baseRgb;
        cachedGradColorB = coreRgb;
        cachedGradCx = cachedCx;
        cachedGradCy = cachedCy;
        gradientRebuildCount++;
        return cachedGradient;
    }

    /**
     * Unified brand-or-harmonic SweepGradient resolver so EVERY animation + color combination
     * (e.g. Perplexity motion + Gemini colors, Gemini motion + Siri pastel, Liquid Glass + Custom Hex)
     * renders with a rich, curated multi-stop gradient and zero per-frame allocations.
     */
    private SweepGradient ensureBrandOrHarmonicSweepGradient(
            String effectiveBrand, int baseRgb, int coreRgb) {
        if (RamblerWaveformSettings.THEME_PACK_GEMINI.equals(effectiveBrand)) {
            return ensureGeminiGradient(true, baseRgb, coreRgb);
        }
        if (RamblerWaveformSettings.THEME_PACK_CLAUDE.equals(effectiveBrand)) {
            return ensureClaudeGradient(effectiveBrand, baseRgb, coreRgb);
        }
        if (RamblerWaveformSettings.THEME_PACK_PERPLEXITY.equals(effectiveBrand)) {
            return ensurePerplexityGradient(effectiveBrand, baseRgb, coreRgb);
        }
        if (RamblerWaveformSettings.THEME_PACK_SIRI.equals(effectiveBrand)) {
            return ensureSiriGradient(baseRgb, coreRgb);
        }
        if (cachedGradient != null
                && cachedGradKind == GRADIENT_KIND_CUSTOM_HARMONIC
                && cachedGradColorA == baseRgb
                && cachedGradColorB == coreRgb
                && Math.abs(cachedCx - cachedGradCx) < 0.05f
                && Math.abs(cachedCy - cachedGradCy) < 0.05f) {
            return cachedGradient;
        }
        int baseArgb = 0xFF000000 | baseRgb;
        int coreArgb = 0xFF000000 | coreRgb;
        gradColors5[0] = shiftColorHue(baseArgb, -22.0f, 1.04f, 0.90f);
        gradColors5[1] = baseArgb;
        gradColors5[2] = coreArgb;
        gradColors5[3] = shiftColorHue(baseArgb, 24.0f, 1.06f, 1.04f);
        gradColors5[4] = gradColors5[0];
        cachedGradient = new SweepGradient(cachedCx, cachedCy, gradColors5, GLIF_POSITIONS);
        cachedGradKind = GRADIENT_KIND_CUSTOM_HARMONIC;
        cachedGradColorA = baseRgb;
        cachedGradColorB = coreRgb;
        cachedGradCx = cachedCx;
        cachedGradCy = cachedCy;
        gradientRebuildCount++;
        return cachedGradient;
    }

    private SweepGradient ensureSiriGradient(int baseRgb, int coreRgb) {
        int keyA = RamblerAiBrandWaveformRenderer.SIRI_PERIWINKLE_ARGB;
        int keyB = RamblerAiBrandWaveformRenderer.SIRI_ROSE_ARGB;
        if (cachedGradient != null
                && cachedGradKind == GRADIENT_KIND_SIRI
                && cachedGradColorA == keyA
                && cachedGradColorB == keyB
                && Math.abs(cachedCx - cachedGradCx) < 0.05f
                && Math.abs(cachedCy - cachedGradCy) < 0.05f) {
            return cachedGradient;
        }
        gradColors6[0] = RamblerAiBrandWaveformRenderer.SIRI_PERIWINKLE_ARGB;
        gradColors6[1] = RamblerAiBrandWaveformRenderer.SIRI_AMETHYST_ARGB;
        gradColors6[2] = RamblerAiBrandWaveformRenderer.SIRI_ROSE_ARGB;
        gradColors6[3] = RamblerAiBrandWaveformRenderer.SIRI_APRICOT_ARGB;
        gradColors6[4] = RamblerAiBrandWaveformRenderer.SIRI_PEARL_ARGB;
        gradColors6[5] = RamblerAiBrandWaveformRenderer.SIRI_PERIWINKLE_ARGB;
        cachedGradient = new SweepGradient(cachedCx, cachedCy, gradColors6, GEMINI_6_POSITIONS);
        cachedGradKind = GRADIENT_KIND_SIRI;
        cachedGradColorA = keyA;
        cachedGradColorB = keyB;
        cachedGradCx = cachedCx;
        cachedGradCy = cachedCy;
        gradientRebuildCount++;
        return cachedGradient;
    }

    private SweepGradient ensureGeminiGradient(boolean useBrandPalette, int baseRgb, int coreRgb) {
        int keyA = useBrandPalette ? RamblerAiBrandWaveformRenderer.GEMINI_BLUE : baseRgb;
        int keyB = useBrandPalette ? RamblerAiBrandWaveformRenderer.GEMINI_ROSE : coreRgb;
        if (cachedGradient != null
                && cachedGradKind == GRADIENT_KIND_GEMINI
                && cachedGradColorA == keyA
                && cachedGradColorB == keyB
                && Math.abs(cachedCx - cachedGradCx) < 0.05f
                && Math.abs(cachedCy - cachedGradCy) < 0.05f) {
            return cachedGradient;
        }
        if (useBrandPalette) {
            gradColors6[0] = RamblerAiBrandWaveformRenderer.GEMINI_BLUE;
            gradColors6[1] = RamblerAiBrandWaveformRenderer.GEMINI_INDIGO;
            gradColors6[2] = RamblerAiBrandWaveformRenderer.GEMINI_VIOLET;
            gradColors6[3] = RamblerAiBrandWaveformRenderer.GEMINI_ROSE;
            gradColors6[4] = RamblerAiBrandWaveformRenderer.GEMINI_CYAN;
            gradColors6[5] = RamblerAiBrandWaveformRenderer.GEMINI_BLUE;
            cachedGradient = new SweepGradient(cachedCx, cachedCy, gradColors6, GEMINI_6_POSITIONS);
        } else {
            int baseArgb = 0xFF000000 | baseRgb;
            int coreArgb = 0xFF000000 | coreRgb;
            gradColors5[0] = baseArgb;
            gradColors5[1] = shiftColorHue(baseArgb, 42.0f, 1.12f, 1.04f);
            gradColors5[2] = coreArgb;
            gradColors5[3] = shiftColorHue(baseArgb, -44.0f, 1.12f, 1.02f);
            gradColors5[4] = baseArgb;
            cachedGradient = new SweepGradient(cachedCx, cachedCy, gradColors5, GLIF_POSITIONS);
        }
        cachedGradKind = GRADIENT_KIND_GEMINI;
        cachedGradColorA = keyA;
        cachedGradColorB = keyB;
        cachedGradCx = cachedCx;
        cachedGradCy = cachedCy;
        gradientRebuildCount++;
        return cachedGradient;
    }

    private SweepGradient ensureClaudeGradient(String effectiveBrand, int baseRgb, int coreRgb) {
        boolean brand = RamblerWaveformSettings.THEME_PACK_CLAUDE.equals(effectiveBrand);
        int keyA = brand ? RamblerAiBrandWaveformRenderer.CLAUDE_TERRA_ARGB : baseRgb;
        int keyB = brand ? RamblerAiBrandWaveformRenderer.CLAUDE_CREAM_ARGB : coreRgb;
        if (cachedGradient != null
                && cachedGradKind == GRADIENT_KIND_CLAUDE
                && cachedGradColorA == keyA
                && cachedGradColorB == keyB
                && Math.abs(cachedCx - cachedGradCx) < 0.05f
                && Math.abs(cachedCy - cachedGradCy) < 0.05f) {
            return cachedGradient;
        }
        if (brand) {
            gradColors5[0] = RamblerAiBrandWaveformRenderer.CLAUDE_DEEP_ARGB;
            gradColors5[1] = RamblerAiBrandWaveformRenderer.CLAUDE_TERRA_ARGB;
            gradColors5[2] = RamblerAiBrandWaveformRenderer.CLAUDE_CREAM_ARGB;
            gradColors5[3] = RamblerAiBrandWaveformRenderer.CLAUDE_AMBER_ARGB;
            gradColors5[4] = RamblerAiBrandWaveformRenderer.CLAUDE_DEEP_ARGB;
        } else {
            int baseArgb = 0xFF000000 | baseRgb;
            int coreArgb = 0xFF000000 | coreRgb;
            gradColors5[0] = shiftColorHue(baseArgb, -12.0f, 1.08f, 0.90f);
            gradColors5[1] = baseArgb;
            gradColors5[2] = coreArgb;
            gradColors5[3] = shiftColorHue(baseArgb, 14.0f, 1.05f, 1.04f);
            gradColors5[4] = gradColors5[0];
        }
        cachedGradient = new SweepGradient(cachedCx, cachedCy, gradColors5, GLIF_POSITIONS);
        cachedGradKind = GRADIENT_KIND_CLAUDE;
        cachedGradColorA = keyA;
        cachedGradColorB = keyB;
        cachedGradCx = cachedCx;
        cachedGradCy = cachedCy;
        gradientRebuildCount++;
        return cachedGradient;
    }

    private SweepGradient ensurePerplexityGradient(String effectiveBrand, int baseRgb, int coreRgb) {
        boolean brand = RamblerWaveformSettings.THEME_PACK_PERPLEXITY.equals(effectiveBrand);
        int keyA = brand ? RamblerAiBrandWaveformRenderer.PERPLEXITY_DEEP_ARGB : baseRgb;
        int keyB = brand ? RamblerAiBrandWaveformRenderer.PERPLEXITY_ICE_ARGB : coreRgb;
        if (cachedGradient != null
                && cachedGradKind == GRADIENT_KIND_PERPLEXITY
                && cachedGradColorA == keyA
                && cachedGradColorB == keyB
                && Math.abs(cachedCx - cachedGradCx) < 0.05f
                && Math.abs(cachedCy - cachedGradCy) < 0.05f) {
            return cachedGradient;
        }
        if (brand) {
            gradColors5[0] = RamblerAiBrandWaveformRenderer.PERPLEXITY_DEEP_ARGB;
            gradColors5[1] = RamblerAiBrandWaveformRenderer.PERPLEXITY_CYAN_ARGB;
            gradColors5[2] = RamblerAiBrandWaveformRenderer.PERPLEXITY_ICE_ARGB;
            gradColors5[3] = RamblerAiBrandWaveformRenderer.PERPLEXITY_MINT_ARGB;
            gradColors5[4] = RamblerAiBrandWaveformRenderer.PERPLEXITY_DEEP_ARGB;
        } else {
            int baseArgb = 0xFF000000 | baseRgb;
            int coreArgb = 0xFF000000 | coreRgb;
            gradColors5[0] = shiftColorHue(baseArgb, -18.0f, 1.06f, 0.92f);
            gradColors5[1] = baseArgb;
            gradColors5[2] = coreArgb;
            gradColors5[3] = shiftColorHue(baseArgb, 18.0f, 1.08f, 1.04f);
            gradColors5[4] = gradColors5[0];
        }
        cachedGradient = new SweepGradient(cachedCx, cachedCy, gradColors5, GLIF_POSITIONS);
        cachedGradKind = GRADIENT_KIND_PERPLEXITY;
        cachedGradColorA = keyA;
        cachedGradColorB = keyB;
        cachedGradCx = cachedCx;
        cachedGradCy = cachedCy;
        gradientRebuildCount++;
        return cachedGradient;
    }

    private int shiftColorHue(int argb, float deltaHueDeg, float satScale, float valScale) {
        Color.colorToHSV(argb, hsvAuxScratch);
        hsvAuxScratch[0] = positiveMod(hsvAuxScratch[0] + deltaHueDeg, 360.0f);
        // Ensure near-neutral colors (like Warm Pearl / White) still show delicate iridescence
        float minSat = hsvAuxScratch[1] < 0.14f ? 0.24f : hsvAuxScratch[1];
        hsvAuxScratch[1] = clamp(minSat * satScale, 0.18f, 1.0f);
        hsvAuxScratch[2] = clamp(hsvAuxScratch[2] * valScale, 0.22f, 1.0f);
        return Color.HSVToColor(0xFF, hsvAuxScratch);
    }

    // -------------------------------------------------------------------------
    // Helpers & Package-Private Test Hooks
    // -------------------------------------------------------------------------

    private void resetSimulationBuffers() {
        for (int i = 0; i < MAX_EQ_BARS; i++) {
            eqHeight[i] = 0.08f;
            eqVel[i] = 0.0f;
            eqPeak[i] = 0.10f;
            eqHold[i] = 0.0f;
        }
        for (int i = 0; i < WAVE_HISTORY; i++) {
            waveHistory[i] = 0.18f;
        }
        waveHead = 0;
        waveShiftAccum = 0.0f;
        particlesSeeded = false;
        rngState = 0x6D2B79F5;
    }

    private void respawnParticle(int index, boolean randomInitialAge) {
        partU[index] = nextRand01();
        partRadial[index] = 0.0f;
        partSpeed[index] = 0.07f + 0.16f * nextRand01();
        partMaxAge[index] = 0.70f + 0.85f * nextRand01();
        partAge[index] = randomInitialAge ? (partMaxAge[index] * nextRand01()) : 0.0f;
        partSeed[index] = nextRand01();
    }

    private float nextRand01() {
        int x = rngState;
        x ^= x << 13;
        x ^= x >>> 17;
        x ^= x << 5;
        rngState = x;
        return (x & 0x7FFFFFFF) / (float) 0x80000000L;
    }

    private boolean isCommitSweepRunning(long nowUptimeMs) {
        if (!commitSweepActive || commitSweepStartMs < 0L) {
            return false;
        }
        long elapsed = nowUptimeMs - commitSweepStartMs;
        return elapsed >= 0L && elapsed < COMMIT_SWEEP_DURATION_MS;
    }

    private float computeAndUpdateCommitSweep(long nowUptimeMs) {
        if (!commitSweepActive || commitSweepStartMs < 0L) {
            return -1.0f;
        }
        long elapsed = nowUptimeMs - commitSweepStartMs;
        if (elapsed < 0L || elapsed >= COMMIT_SWEEP_DURATION_MS) {
            commitSweepActive = false;
            commitSweepStartMs = -1L;
            return -1.0f;
        }
        return elapsed / (float) COMMIT_SWEEP_DURATION_MS;
    }

    private static int normalizeStage(int stage) {
        if (stage == STAGE_LISTENING || stage == STAGE_PROCESSING) {
            return stage;
        }
        return STAGE_IDLE;
    }

    private static int lerpRgb(float[] a, float[] b, float t) {
        float f = clamp(t, 0.0f, 1.0f);
        return HexDotScopeRenderer.packRgb(
                a[0] + (b[0] - a[0]) * f,
                a[1] + (b[1] - a[1]) * f,
                a[2] + (b[2] - a[2]) * f);
    }

    private static int toAlphaByte(float alpha, float maxAlpha) {
        return Math.round(255.0f * clamp(alpha, 0.0f, maxAlpha));
    }

    private static float positiveMod(float value, float modulus) {
        float m = value % modulus;
        return m < 0.0f ? (m + modulus) : m;
    }

    private static float moveToward(float current, float target, float maxDelta) {
        if (current < target) {
            return Math.min(target, current + maxDelta);
        }
        return Math.max(target, current - maxDelta);
    }

    private static float clamp(float value, float min, float max) {
        if (value < min) {
            return min;
        }
        if (value > max) {
            return max;
        }
        return value;
    }

    private static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float smoothstep(float edge0, float edge1, float x) {
        float t = clamp((x - edge0) / Math.max(edge1 - edge0, 1e-6f), 0.0f, 1.0f);
        return t * t * (3.0f - 2.0f * t);
    }

    private static boolean isFinitePositive(float v) {
        return Float.isFinite(v) && v > 0.0f;
    }

    // Package-private inspection helpers for unit tests
    boolean ensureGeometryForTesting(RectF bounds, float cornerRadiusPx) {
        if (bounds == null || bounds.width() <= 2.0f || bounds.height() <= 2.0f) {
            return false;
        }
        return ensureContourGeometry(bounds, Math.max(0.0f, cornerRadiusPx));
    }

    float getPerimeterLengthForTesting() {
        return perimeterLength;
    }

    boolean isCircleGeometryForTesting() {
        return cachedIsCircle;
    }

    void sampleContourForTesting(float distancePx, float[] outPos, float[] outNormal) {
        sampleContour(distancePx, outPos, outNormal);
    }

    int getGeometryRebuildCountForTesting() {
        return geometryRebuildCount;
    }

    int getGradientRebuildCountForTesting() {
        return gradientRebuildCount;
    }

    float getOpacityForTesting() {
        return opacity;
    }
}
