package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;

/**
 * Zero-allocation API 26+ shader-grade {@link Canvas} renderer for Rambler Bangla's flagship AI
 * Studio animations across all three live surfaces:
 * <ul>
 *   <li><b>Keyboard Dictation Bar</b> — edge-to-edge volumetric fluid waves, Gaussian radial
 *       mesh light clouds, and optical glass caustic sweeps.</li>
 *   <li><b>Floating Voice Toolbar Pill</b> — full-bar interior atmospheric fluid tide &amp; light
 *       shimmer clipped cleanly underneath the 8 toolbar controls (contrast-safe in Light, Dark,
 *       and AMOLED modes, horizontal &amp; vertical).</li>
 *   <li><b>Circular Voice Orb</b> — bespoke animated centerpieces:
 *     <ul>
 *       <li><b>Perplexity</b> ({@code perplexity_sonar}) — whole-bar oceanic liquid-teal fluid
 *           wave curtains &amp; Comet light-beam sweep, plus a 32-point 3D rotating Fibonacci
 *           particle sphere inside the Orb.</li>
 *       <li><b>Google Gemini</b> ({@code gemini_starlight}) — editorial Android Gemini bottom-up
 *           diffused Gaussian plasma mesh, silky 4-pass feathered ribbon, and a refined cubic-Bezier
 *           4-point Gemini sparkle with smooth quarter-turn processing cadence.</li>
 *       <li><b>Claude Code</b> ({@code claude_spark}) — Anthropic terracotta &rarr; apricot &rarr;
 *           parchment shimmer with live animated Mini Clawd (Gaussian candlelight halo) &amp;
 *           morphing 12-petal starburst.</li>
 *       <li><b>Siri Aura</b> ({@code siri_aura}) — Apple Intelligence chromatic pastel nebula
 *           mesh across the full bar and a morphing 3-lobe layered glass orb.</li>
 *       <li><b>Liquid Glass</b> ({@code liquid_glass}) — frosted optical light-refraction sheen
 *           paired with minimalist studio voice capsules adapting harmoniously to any color.</li>
 *     </ul>
 *   </li>
 * </ul>
 */
final class RamblerAiBrandWaveformRenderer {
    private static final float TAU = HexDotScopeSimulation.TAU;
    private static final float PI = (float) Math.PI;
    private static final int WAVE_POINTS = 56;
    private static final int CLAUDE_PETALS = 12;
    private static final int GLASS_BAR_COUNT = 17;
    private static final int SPHERE_POINTS = 32;

    // -------------------------------------------------------------------------
    // Curated Editorial Brand Palettes (24-bit RGB & 32-bit ARGB)
    // -------------------------------------------------------------------------

    // Perplexity — Deep Ocean Glass + Signature Teal + Luminous Aqua-Cyan + Crisp Ice
    static final int PERPLEXITY_BASE_DARK = 0x1FB8CD;
    static final int PERPLEXITY_PROC_DARK = 0x22D3EE;
    static final int PERPLEXITY_CORE_DARK = 0xE2FDFF;
    static final int PERPLEXITY_BASE_LIGHT = 0x0E7490;
    static final int PERPLEXITY_CORE_LIGHT = 0x094A59;
    static final int PERPLEXITY_DEEP_ARGB = 0xFF0A4F5E;
    static final int PERPLEXITY_CYAN_ARGB = 0xFF1FB8CD;
    static final int PERPLEXITY_MINT_ARGB = 0xFF5CEEE6;
    static final int PERPLEXITY_ICE_ARGB = 0xFFECFEFF;

    // Claude Code — Warm Editorial Terracotta + Apricot + Parchment Cream
    static final int CLAUDE_BASE_DARK = 0xD97757;
    static final int CLAUDE_PROC_DARK = 0xE5946B;
    static final int CLAUDE_CORE_DARK = 0xFDEBD6;
    static final int CLAUDE_BASE_LIGHT = 0xC25B3A;
    static final int CLAUDE_CORE_LIGHT = 0x7C2D12;
    static final int CLAUDE_TERRA_ARGB = 0xFFD97757;
    static final int CLAUDE_AMBER_ARGB = 0xFFE8A07A;
    static final int CLAUDE_CREAM_ARGB = 0xFFFDEBD6;
    static final int CLAUDE_DEEP_ARGB = 0xFFB85537;

    // Google Gemini — Refined Android Gemini Sapphire + Periwinkle + Soft Iris + Subtle Orchid + Sky
    static final int GEMINI_BASE_DARK = 0x4285F4;
    static final int GEMINI_PROC_DARK = 0x8B6CE8;
    static final int GEMINI_CORE_DARK = 0xEEF4FF;
    static final int GEMINI_BASE_LIGHT = 0x2F6FE0;
    static final int GEMINI_CORE_LIGHT = 0x4C39B8;
    static final int GEMINI_BLUE = 0xFF4285F4;
    static final int GEMINI_INDIGO = 0xFF669DF6;
    static final int GEMINI_VIOLET = 0xFF8B6CE8;
    static final int GEMINI_ROSE = 0xFFC96B8C;
    static final int GEMINI_CYAN = 0xFF5EC8F8;

    // Apple Intelligence / Siri Aura — Luminous Periwinkle + Amethyst + Rose Quartz + Warm Apricot
    static final int SIRI_BASE_DARK = 0x7C9BFF;
    static final int SIRI_PROC_DARK = 0xB47CFF;
    static final int SIRI_CORE_DARK = 0xFFF7F0;
    static final int SIRI_BASE_LIGHT = 0x5A6CF0;
    static final int SIRI_CORE_LIGHT = 0x6B21A8;
    static final int SIRI_PERIWINKLE_ARGB = 0xFF60A5FA;
    static final int SIRI_AMETHYST_ARGB = 0xFFA855F7;
    static final int SIRI_ROSE_ARGB = 0xFFF472B6;
    static final int SIRI_APRICOT_ARGB = 0xFFFB923C;
    static final int SIRI_PEARL_ARGB = 0xFFFFF8F1;

    private static final float[] FIVE_STOP_POS = {0.0f, 0.25f, 0.50f, 0.75f, 1.0f};
    private static final float[] SIX_STOP_POS = {0.0f, 0.20f, 0.40f, 0.60f, 0.80f, 1.0f};
    private static final float[] BEAM_5_POS = {0.0f, 0.26f, 0.50f, 0.74f, 1.0f};
    private static final float[] VERT_3_POS = {0.0f, 0.48f, 1.0f};
    private static final float[] GAUSS_4_POS = {0.0f, 0.32f, 0.68f, 1.0f};
    private static final float[] CLAWD_LEG_OFFSETS = {-2.55f, -0.95f, 0.95f, 2.55f};

    // Precomputed 32-point Fibonacci unit sphere for Perplexity's 3D rotating Voice Orb (zero alloc)
    private static final float[] SPHERE_X = new float[SPHERE_POINTS];
    private static final float[] SPHERE_Y = new float[SPHERE_POINTS];
    private static final float[] SPHERE_Z = new float[SPHERE_POINTS];

    static {
        final float goldenAngle = 2.3999632f; // PI * (3 - sqrt(5))
        for (int i = 0; i < SPHERE_POINTS; i++) {
            float y = 1.0f - (2.0f * (i + 0.5f)) / SPHERE_POINTS;
            float r = (float) Math.sqrt(Math.max(0.0f, 1.0f - y * y));
            float theta = goldenAngle * i;
            SPHERE_X[i] = (float) Math.cos(theta) * r;
            SPHERE_Y[i] = y;
            SPHERE_Z[i] = (float) Math.sin(theta) * r;
        }
    }

    private static final int GRAD_GEMINI_BRAND = 1;
    private static final int GRAD_CLAUDE_BRAND = 2;
    private static final int GRAD_PERPLEXITY_BRAND = 3;
    private static final int GRAD_SIRI_BRAND = 4;
    private static final int GRAD_CUSTOM = 5;

    // Pre-allocated drawing primitives (zero allocation per animated frame)
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shaderStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shaderFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path wavePath = new Path();
    private final Path fillWavePath = new Path();
    private final Path starPath = new Path();
    private final Path clipPath = new Path();
    private final RectF clipRect = new RectF();
    private final RectF scratchRect = new RectF();
    private final Matrix shaderMatrix = new Matrix();
    private final float[] clipRadii = new float[8];
    private final float[] baseRgb = new float[3];
    private final float[] coreRgb = new float[3];
    private final float[] hsvScratch = new float[3];
    private final float[] hsvAux = new float[3];
    private final float[] lobeScratch = new float[3];
    private final int[] chord5 = new int[5];
    private final int[] gradColors5 = new int[5];
    private final int[] gradColors6 = new int[6];
    private final int[] vertColors3 = new int[3];
    private final int[] beamColors5 = new int[5];
    private final float[] glassBarLevels = new float[GLASS_BAR_COUNT];
    private final GaussianCloudCache cloudCache = new GaussianCloudCache();

    private LinearGradient cachedLinearGradient;
    private int cachedGradKind = 0;
    private int cachedGradKeyA = -1;
    private int cachedGradKeyB = -1;

    private static final int VERT_SLOTS = 4;
    private final LinearGradient[] cachedVertFills = new LinearGradient[VERT_SLOTS];
    private final int[] cachedVertKeyA = new int[VERT_SLOTS];
    private final int[] cachedVertKeyB = new int[VERT_SLOTS];
    private final int[] cachedVertKeyC = new int[VERT_SLOTS];
    private int nextVertSlot = 0;

    private LinearGradient cachedBeamGrad;
    private int cachedBeamKeyA = -1;
    private int cachedBeamKeyB = -1;

    private float time = 0.0f;
    private float phase = 0.0f;
    private float envelope = 0.14f;
    private float slowEnvelope = 0.14f;

    RamblerAiBrandWaveformRenderer() {
        fillPaint.setStyle(Paint.Style.FILL);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        glowPaint.setStyle(Paint.Style.FILL);
        shaderStrokePaint.setStyle(Paint.Style.STROKE);
        shaderStrokePaint.setStrokeCap(Paint.Cap.ROUND);
        shaderStrokePaint.setStrokeJoin(Paint.Join.ROUND);
        shaderFillPaint.setStyle(Paint.Style.FILL);
    }

    void reset() {
        time = 0.0f;
        phase = 0.0f;
        envelope = 0.14f;
        slowEnvelope = 0.14f;
        for (int i = 0; i < GLASS_BAR_COUNT; i++) {
            glassBarLevels[i] = 0.16f;
        }
    }

    boolean drawListening(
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
        return drawInternal(
                canvas, bounds, rawDensity, cornerRadiusPx,
                leadingInsetDp, trailingInsetDp, windowFadeDp,
                isDark, themeAccent, settings,
                false, dtSeconds, level01, externalOpacity, reduceMotion);
    }

    boolean drawProcessing(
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
        return drawInternal(
                canvas, bounds, rawDensity, cornerRadiusPx,
                leadingInsetDp, trailingInsetDp, windowFadeDp,
                isDark, themeAccent, settings,
                true, dtSeconds, 0.0f, externalOpacity, reduceMotion);
    }

    private boolean drawInternal(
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
            boolean isProcessing,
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
        float density = (Float.isFinite(rawDensity) && rawDensity > 0.5f) ? rawDensity : 1.0f;
        String style = isProcessing ? settings.getProcessingStyle() : settings.getListeningStyle();
        String colorValue = isProcessing
                ? settings.getProcessingColorValue()
                : settings.getListeningColorValue();
        String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(style, colorValue);

        float slotAlpha;
        if (effectiveBrand != null) {
            resolveBrandPaletteById(effectiveBrand, isDark, isProcessing, baseRgb, coreRgb);
            slotAlpha = 1.0f;
        } else {
            slotAlpha = HexDotScopeRenderer.resolveSlotColors(
                    colorValue,
                    isDark,
                    themeAccent,
                    isProcessing,
                    baseRgb,
                    coreRgb,
                    hsvScratch);
        }

        float effectiveOpacity = HexDotScopeSimulation.clamp(externalOpacity, 0.0f, 1.0f) * slotAlpha;
        if (effectiveOpacity <= 0.002f) {
            return false;
        }

        float safeDt = (Float.isFinite(dtSeconds) && dtSeconds > 0.0f) ? dtSeconds : 0.0f;
        float dt = HexDotScopeSimulation.clamp(safeDt, 0.0f, 0.05f);
        float rawLevel = Float.isFinite(level01) ? level01 : 0.0f;
        float level = isProcessing ? 0.0f : HexDotScopeSimulation.clamp(rawLevel, 0.0f, 1.0f);
        float response = settings.getVoiceResponse();
        float targetEnv = isProcessing
                ? 0.46f
                : HexDotScopeSimulation.clamp(0.14f + level * 0.94f * response, 0.12f, 1.22f);
        if (reduceMotion) {
            envelope = targetEnv;
            slowEnvelope = targetEnv;
        } else {
            float rate = targetEnv > envelope ? (15.5f * response) : 5.4f;
            float k = 1.0f - (float) Math.exp(-rate * dt);
            envelope += (targetEnv - envelope) * k;
            float slowK = 1.0f - (float) Math.exp(-3.2f * dt);
            slowEnvelope += (envelope - slowEnvelope) * slowK;
            time += dt;
            if (time > 3600.0f) {
                time -= 3600.0f;
            }
            phase += dt * (isProcessing ? 2.15f : (1.75f + 3.25f * envelope));
            if (phase > TAU * 64.0f) {
                phase -= TAU * 64.0f;
            }
        }

        float widthDp = widthPx / density;
        float heightDp = heightPx / density;
        float radiusDp = HexDotScopeSimulation.clamp(cornerRadiusPx / density, 0.0f, heightDp * 0.5f);
        float glowScale = settings.getGlowIntensity();
        int baseColor = HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]);
        int coreColor = HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]);
        resolveChord5(effectiveBrand, isDark, baseColor, coreColor, chord5, hsvAux);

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
                        envelope, isProcessing ? 0.0f : 1.0f, isProcessing ? 1.0f : 0.0f,
                        glowScale * 0.85f, effectiveOpacity,
                        baseRgb, coreRgb, lobeScratch, glowPaint);
            }

            if (RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR.equals(style)) {
                drawPerplexityLiquidBar(
                        canvas, bounds, startX, endX, density,
                        isDark, isProcessing, effectiveBrand, glowScale, effectiveOpacity,
                        baseColor, coreColor, reduceMotion);
            } else if (RamblerWaveformSettings.LISTENING_CLAUDE_SPARK.equals(style)) {
                drawClaudeCodeStudio(
                        canvas, bounds, startX, endX, density, widthDp, heightDp, radiusDp,
                        leadingInsetDp, trailingInsetDp, windowFadeDp,
                        isDark, isProcessing, effectiveBrand, glowScale, effectiveOpacity,
                        baseColor, coreColor, reduceMotion);
            } else if (RamblerWaveformSettings.LISTENING_SIRI_AURA.equals(style)) {
                drawSiriAuraBar(
                        canvas, bounds, startX, endX, density,
                        isDark, isProcessing, effectiveBrand, glowScale, effectiveOpacity,
                        baseColor, coreColor, reduceMotion);
            } else if (RamblerWaveformSettings.LISTENING_LIQUID_GLASS.equals(style)) {
                drawLiquidGlassBar(
                        canvas, bounds, startX, endX, density,
                        isDark, isProcessing, effectiveBrand, glowScale, effectiveOpacity,
                        baseColor, coreColor, dt, reduceMotion);
            } else {
                drawGeminiVelvetAuroraBar(
                        canvas, bounds, startX, endX, density, widthDp, heightDp, radiusDp,
                        leadingInsetDp, trailingInsetDp, windowFadeDp,
                        isDark, isProcessing, effectiveBrand, glowScale, effectiveOpacity,
                        baseColor, coreColor, reduceMotion);
            }
        } finally {
            if (clipped) {
                canvas.restoreToCount(saveCount);
            }
        }
        return true;
    }

    // -------------------------------------------------------------------------
    // 1. Perplexity — Whole-Bar Fluid Liquid-Teal Wave Shader & Comet Light Sweep
    // -------------------------------------------------------------------------

    private void drawPerplexityLiquidBar(
            Canvas canvas,
            Rect bounds,
            float startX,
            float endX,
            float density,
            boolean isDark,
            boolean isProcessing,
            String effectiveBrand,
            float glowScale,
            float effectiveOpacity,
            int baseColor,
            int coreColor,
            boolean reduceMotion) {
        float fullW = bounds.width();
        float fullH = bounds.height();
        float midY = bounds.top + fullH * 0.54f;
        float glowFactor = Math.min(1.7f, Math.max(0.25f, glowScale));
        float darkScale = isDark ? 1.0f : 0.72f;

        int deepRgb = chord5[0] & 0xFFFFFF;
        int mainRgb = chord5[1] & 0xFFFFFF;
        int brightRgb = chord5[2] & 0xFFFFFF;
        int iceRgb = chord5[3] & 0xFFFFFF;

        // 1. Full-bar edge-to-edge bioluminescent ocean-teal radial mesh clouds (golden-ratio drift)
        float cloudAlpha = (isDark ? 0.34f : 0.22f) * (0.68f + 0.42f * slowEnvelope)
                * glowFactor * effectiveOpacity;
        float t1 = reduceMotion ? 0.4f : time;
        float c0x = bounds.left + fullW * (0.20f + 0.14f * (float) Math.sin(t1 * 0.72f));
        float c1x = bounds.left + fullW * (0.52f + 0.18f * (float) Math.cos(t1 * 0.54f * 1.618f));
        float c2x = bounds.left + fullW * (0.82f - 0.14f * (float) Math.sin(t1 * 0.63f * 1.272f));
        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                c0x, bounds.bottom - fullH * 0.18f, fullW * 0.38f, fullH * 0.92f,
                deepRgb, cloudAlpha * 1.05f);
        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                c1x, midY + fullH * 0.08f, fullW * 0.34f, fullH * 0.85f,
                mainRgb, cloudAlpha * 0.95f);
        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                c2x, bounds.bottom - fullH * 0.22f, fullW * 0.32f, fullH * 0.82f,
                brightRgb, cloudAlpha * 0.72f);

        // 2. Three edge-to-edge FILLED liquid-glass wave curtains spanning 100% of the bar
        LinearGradient brandGrad = ensureBrandLinearGradient(
                effectiveBrand, GRAD_PERPLEXITY_BRAND, baseColor, coreColor);
        float shiftPx = reduceMotion ? 0.0f : ((isProcessing ? (time * 92.0f) : (phase * 28.0f)) * density);
        shaderMatrix.reset();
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
            float firstX = bounds.left;
            for (int i = 0; i < WAVE_POINTS; i++) {
                float u = i / (float) (WAVE_POINTS - 1);
                float x = bounds.left + u * fullW;
                // Gentle edge taper right at corners while keeping whole bar luxuriously alive
                float edgeEnv = 0.28f + 0.72f * (float) Math.sin(u * PI);
                float swell = 0.58f * (float) Math.sin(u * TAU * (1.35f + layer * 0.42f) + lPhase)
                        + 0.28f * (float) Math.cos(u * TAU * (2.65f + layer * 0.35f) - lPhase * 0.74f)
                        + 0.14f * (float) Math.sin(u * TAU * 4.2f + lPhase * 1.32f);
                float y = baseLineY + swell * lAmp * edgeEnv;
                if (i == 0) {
                    wavePath.moveTo(x, y);
                    fillWavePath.moveTo(x, bounds.bottom + 2.0f);
                    fillWavePath.lineTo(x, y);
                } else {
                    wavePath.lineTo(x, y);
                    fillWavePath.lineTo(x, y);
                }
            }
            fillWavePath.lineTo(bounds.right, bounds.bottom + 2.0f);
            fillWavePath.lineTo(firstX, bounds.bottom + 2.0f);
            fillWavePath.close();

            int topCol = (layer == 2 ? brightRgb : (layer == 1 ? mainRgb : deepRgb));
            int topAlpha = toAlphaByte(
                    (layer == 2 ? 0.44f : (layer == 1 ? 0.30f : 0.22f))
                            * (0.72f + 0.36f * slowEnvelope) * darkScale * effectiveOpacity,
                    0.62f);
            // Constant-alpha cached vertical gradient (zero alloc per frame); dynamic opacity via setAlpha!
            LinearGradient vertFill = ensureVertFillGradient(
                    0xFF000000 | topCol,
                    0x6B000000 | deepRgb,
                    0x00000000);
            shaderMatrix.reset();
            shaderMatrix.setScale(1.0f, Math.max(8.0f, fullH * 0.72f));
            shaderMatrix.postTranslate(0.0f, baseLineY - lAmp);
            vertFill.setLocalMatrix(shaderMatrix);
            shaderFillPaint.setShader(vertFill);
            shaderFillPaint.setAlpha(topAlpha);
            canvas.drawPath(fillWavePath, shaderFillPaint);
            shaderFillPaint.setShader(null);
            shaderFillPaint.setAlpha(255);

            // Soft Gaussian caustic crest glow on middle & front liquid wave
            if (layer >= 1) {
                shaderStrokePaint.setShader(brandGrad);
                if (glowScale > 0.01f) {
                    shaderStrokePaint.setStrokeWidth((layer == 2 ? 6.2f : 4.2f) * density);
                    shaderStrokePaint.setAlpha(toAlphaByte(
                            (layer == 2 ? 0.24f : 0.14f) * glowFactor * darkScale * effectiveOpacity, 0.55f));
                    canvas.drawPath(wavePath, shaderStrokePaint);
                }
                shaderStrokePaint.setStrokeWidth((layer == 2 ? 2.0f : 1.25f) * density);
                shaderStrokePaint.setAlpha(toAlphaByte(
                        (layer == 2 ? 0.90f : 0.46f) * effectiveOpacity, 0.98f));
                canvas.drawPath(wavePath, shaderStrokePaint);

                // Razor-thin crystalline ice-white optical caustic riding the primary wave peak
                if (layer == 2) {
                    int iceA = toAlphaByte((isDark ? 0.76f : 0.56f) * effectiveOpacity, 0.92f);
                    if (iceA >= 2) {
                        strokePaint.setColor((iceA << 24) | iceRgb);
                        strokePaint.setStrokeWidth(0.95f * density);
                        canvas.drawPath(wavePath, strokePaint);
                    }
                }
            }
        }

        // 3. Whole-bar Perplexity Comet / Sonar volumetric diagonal light-curtain sweep
        if (isProcessing || !reduceMotion) {
            float sweepCycle = reduceMotion
                    ? 0.5f
                    : positiveMod(time * (isProcessing ? 0.62f : 0.26f), 1.0f);
            // Smooth ease across [-0.25 .. 1.25] so beam enters and exits without pop
            float beamCx = bounds.left + (-0.24f + 1.48f * sweepCycle) * fullW;
            float beamHalfW = fullW * (isProcessing ? 0.30f : 0.24f);
            LinearGradient beam = ensureBeamGradient(mainRgb, iceRgb);
            shaderMatrix.reset();
            shaderMatrix.setScale(beamHalfW * 2.0f, 1.0f);
            shaderMatrix.postTranslate(beamCx - beamHalfW, bounds.top);
            shaderMatrix.postSkew(-0.28f, 0.0f, beamCx, midY);
            beam.setLocalMatrix(shaderMatrix);
            shaderFillPaint.setShader(beam);
            float beamStrength = isProcessing
                    ? (isDark ? 0.44f : 0.30f)
                    : (isDark ? 0.16f : 0.11f) * (0.65f + 0.55f * envelope);
            shaderFillPaint.setAlpha(toAlphaByte(beamStrength * effectiveOpacity, 0.65f));
            canvas.drawRect(bounds, shaderFillPaint);
            shaderFillPaint.setShader(null);
        }

        // 4. Subtle kinetic acoustic harmonic shimmer pearls floating gracefully across the bar
        if (!isProcessing) {
            int nodeCount = 11;
            float span = Math.max(24.0f, endX - startX);
            for (int n = 0; n < nodeCount; n++) {
                float u = (n + 0.5f) / nodeCount;
                float x = startX + u * span;
                float edge = (float) Math.sin(u * PI);
                float lPhase = reduceMotion ? (n * 0.6f) : (phase * 1.18f + 3.236f);
                float swell = 0.58f * (float) Math.sin(u * TAU * 2.19f + lPhase)
                        + 0.28f * (float) Math.cos(u * TAU * 3.35f - lPhase * 0.74f);
                float y = bounds.top + fullH * 0.63f + swell * ampPx * (0.28f + 0.72f * edge);
                float pulse = reduceMotion
                        ? 0.75f
                        : (0.45f + 0.55f * (float) Math.sin(time * 4.4f + n * 1.37f));
                float r = (1.1f + 1.05f * pulse * Math.min(1.0f, envelope)) * density;
                int pa = toAlphaByte((0.42f + 0.46f * pulse) * edge * effectiveOpacity, 0.92f);
                if (pa >= 2) {
                    fillPaint.setColor((pa << 24) | iceRgb);
                    canvas.drawCircle(x, y, r, fillPaint);
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // 2. Google Gemini — True Editorial Bottom-Up Diffused Plasma Mesh & Silky Sparkle
    // -------------------------------------------------------------------------

    private void drawGeminiVelvetAuroraBar(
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
            boolean isProcessing,
            String effectiveBrand,
            float glowScale,
            float effectiveOpacity,
            int baseColor,
            int coreColor,
            boolean reduceMotion) {
        float fullW = bounds.width();
        float fullH = bounds.height();
        float spanX = endX - startX;
        float midX = (startX + endX) * 0.5f;
        float midY = bounds.top + fullH * 0.50f;
        float halfW = widthDp * 0.5f;
        float halfH = heightDp * 0.5f;
        float glowFactor = Math.min(1.7f, Math.max(0.25f, glowScale));
        float darkScale = isDark ? 1.0f : 0.72f;

        int cBlue = chord5[0] & 0xFFFFFF;
        int cPeri = chord5[1] & 0xFFFFFF;
        int cIris = chord5[2] & 0xFFFFFF;
        int cOrchid = chord5[3] & 0xFFFFFF;
        int cSky = chord5[4] & 0xFFFFFF;

        // 1. Authentic Android Gemini Bottom-Up Diffused Radial Plasma Mesh (ZERO hard edges!)
        float t = reduceMotion ? 0.5f : time;
        float breath = 0.72f + 0.38f * slowEnvelope;
        float meshAlpha = (isDark ? 0.34f : 0.22f) * breath * glowFactor * effectiveOpacity;

        float x0 = bounds.left + fullW * (0.22f + 0.14f * (float) Math.sin(t * 0.62f));
        float x1 = bounds.left + fullW * (0.50f + 0.16f * (float) Math.cos(t * 0.48f * 1.618f));
        float x2 = bounds.left + fullW * (0.78f - 0.14f * (float) Math.sin(t * 0.55f * 1.272f));
        float x3 = bounds.left + fullW * (0.50f - 0.24f * (float) Math.sin(t * 0.41f));

        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                x0, bounds.bottom - fullH * 0.08f, fullW * 0.36f, fullH * (0.86f + 0.20f * slowEnvelope),
                cBlue, meshAlpha * 1.05f);
        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                x1, bounds.bottom - fullH * 0.14f, fullW * 0.34f, fullH * (0.90f + 0.22f * slowEnvelope),
                cIris, meshAlpha * 0.92f);
        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                x2, bounds.bottom - fullH * 0.10f, fullW * 0.32f, fullH * (0.82f + 0.18f * slowEnvelope),
                cSky, meshAlpha * 0.80f);
        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                x3, bounds.bottom + fullH * 0.04f, fullW * 0.26f, fullH * 0.68f,
                cOrchid, meshAlpha * 0.46f);

        // 2. Silky Dual-Layer Gemini Horizon Silk Wave with 4-Pass Gaussian Optical Feathering
        LinearGradient grad = ensureBrandLinearGradient(
                effectiveBrand, GRAD_GEMINI_BRAND, baseColor, coreColor);
        float shiftPx = reduceMotion ? 0.0f : ((isProcessing ? (time * 82.0f) : (phase * 22.0f)) * density);
        shaderMatrix.reset();
        shaderMatrix.setScale(Math.max(72.0f, spanX * 1.05f), 1.0f);
        shaderMatrix.postTranslate(startX + shiftPx, 0.0f);
        grad.setLocalMatrix(shaderMatrix);
        shaderStrokePaint.setShader(grad);

        float ampPx = fullH * (isProcessing ? 0.11f : (0.08f + 0.20f * envelope));
        for (int layer = 0; layer < 2; layer++) {
            float lPhase = reduceMotion
                    ? (layer * 1.2f)
                    : (layer == 0 ? phase * 0.92f : -phase * 0.68f + 1.57f);
            float lAmp = layer == 0 ? ampPx : ampPx * 0.54f;
            wavePath.rewind();
            for (int i = 0; i < WAVE_POINTS; i++) {
                float u = i / (float) (WAVE_POINTS - 1);
                float xPx = startX + u * spanX;
                float pxDp = (xPx - bounds.left) / density - halfW;
                float win = HexDotScopeRenderer.scopeWindow(
                        pxDp, 0.0f, halfW, halfH, radiusDp,
                        leadingInsetDp, trailingInsetDp, windowFadeDp);
                float dist = Math.abs(u - 0.5f) * 2.0f;
                // Softly bow under/around the refined central Gemini sparkle without hard cuts
                float cradle = (0.24f + 0.76f * smoothstep(0.06f, 0.28f, dist))
                        * (float) Math.exp(-dist * dist * 1.45f) * win;
                float y = midY + (0.68f * (float) Math.sin(u * TAU * 1.45f + lPhase)
                        + 0.32f * (float) Math.cos(u * TAU * 2.45f - lPhase * 0.62f))
                        * lAmp * cradle;
                if (i == 0) {
                    wavePath.moveTo(xPx, y);
                } else {
                    wavePath.lineTo(xPx, y);
                }
            }
            if (layer == 0) {
                // 4-pass Gaussian optical feathering (silky atmospheric bloom -> razor specular core)
                if (glowScale > 0.01f) {
                    shaderStrokePaint.setStrokeWidth(10.5f * density);
                    shaderStrokePaint.setAlpha(toAlphaByte(0.09f * glowFactor * darkScale * effectiveOpacity, 0.24f));
                    canvas.drawPath(wavePath, shaderStrokePaint);

                    shaderStrokePaint.setStrokeWidth(6.0f * density);
                    shaderStrokePaint.setAlpha(toAlphaByte(0.20f * glowFactor * darkScale * effectiveOpacity, 0.48f));
                    canvas.drawPath(wavePath, shaderStrokePaint);

                    shaderStrokePaint.setStrokeWidth(3.4f * density);
                    shaderStrokePaint.setAlpha(toAlphaByte(0.42f * glowFactor * darkScale * effectiveOpacity, 0.72f));
                    canvas.drawPath(wavePath, shaderStrokePaint);
                }
                shaderStrokePaint.setStrokeWidth(1.85f * density);
                shaderStrokePaint.setAlpha(toAlphaByte(0.92f * effectiveOpacity, 0.98f));
                canvas.drawPath(wavePath, shaderStrokePaint);

                int specA = toAlphaByte((isDark ? 0.72f : 0.45f) * effectiveOpacity, 0.85f);
                if (specA >= 2) {
                    strokePaint.setColor((specA << 24) | (isDark ? 0xF4F8FF : coreColor));
                    strokePaint.setStrokeWidth(0.85f * density);
                    canvas.drawPath(wavePath, strokePaint);
                }
            } else {
                shaderStrokePaint.setStrokeWidth(1.25f * density);
                shaderStrokePaint.setAlpha(toAlphaByte(0.42f * effectiveOpacity, 0.62f));
                canvas.drawPath(wavePath, shaderStrokePaint);
            }
        }

        // 3. Subtle processing full-bar velvety iridescent veil
        if (isProcessing && !reduceMotion) {
            float sweepCycle = positiveMod(time * 0.48f, 1.0f);
            float beamCx = bounds.left + (-0.20f + 1.40f * sweepCycle) * fullW;
            float beamHalfW = fullW * 0.32f;
            LinearGradient beam = ensureBeamGradient(cIris, isDark ? 0xF0F6FF : cPeri);
            shaderMatrix.reset();
            shaderMatrix.setScale(beamHalfW * 2.0f, 1.0f);
            shaderMatrix.postTranslate(beamCx - beamHalfW, bounds.top);
            shaderMatrix.postSkew(-0.22f, 0.0f, beamCx, midY);
            beam.setLocalMatrix(shaderMatrix);
            shaderFillPaint.setShader(beam);
            shaderFillPaint.setAlpha(toAlphaByte((isDark ? 0.24f : 0.16f) * effectiveOpacity, 0.42f));
            canvas.drawRect(bounds, shaderFillPaint);
            shaderFillPaint.setShader(null);
        }

        // 4. Editorial Cubic-Bezier Google Gemini 4-Point Sparkle (true Gaussian halo, calm poise)
        float heroR = Math.min(fullH * 0.30f, 13.5f * density)
                * (isProcessing
                        ? computeGeminiQuarterTurnScale(time, reduceMotion)
                        : (0.82f + 0.28f * envelope));
        float heroRotDeg = isProcessing
                ? computeGeminiQuarterTurnDeg(time, reduceMotion)
                : (reduceMotion ? 0.0f : (7.5f * (float) Math.sin(phase * 0.45f)));

        // Smooth Gaussian radial glow behind the Gemini mark (NO hard circle!)
        if (glowScale > 0.01f) {
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                    midX, midY, heroR * 2.4f, heroR * 2.1f,
                    cPeri, (isDark ? 0.46f : 0.26f) * glowFactor * effectiveOpacity);
        }

        // Clean editorial diagonal Sapphire -> Periwinkle -> Starlight gradient across the mark
        LinearGradient markGrad = ensureVertFillGradient(
                0xFF000000 | (isDark ? 0xF2F7FF : cPeri),
                0xFF000000 | cBlue,
                0xFF000000 | cIris);
        shaderMatrix.reset();
        shaderMatrix.setScale(1.0f, Math.max(8.0f, heroR * 2.2f));
        shaderMatrix.postTranslate(midX, midY - heroR * 1.1f);
        shaderMatrix.postRotate(reduceMotion ? -28.0f : (-28.0f + 16.0f * (float) Math.sin(time * 0.9f)),
                midX, midY);
        markGrad.setLocalMatrix(shaderMatrix);
        shaderFillPaint.setShader(markGrad);
        shaderFillPaint.setAlpha(toAlphaByte(0.98f * effectiveOpacity, 1.0f));

        canvas.save();
        canvas.rotate(heroRotDeg, midX, midY);
        buildFourPointStarPath(starPath, midX, midY, heroR, 0.14f);
        canvas.drawPath(starPath, shaderFillPaint);
        shaderFillPaint.setShader(null);

        // Delicate pearlescent center gleam
        int specA = toAlphaByte((isDark ? 0.64f : 0.44f) * effectiveOpacity, 0.80f);
        if (specA >= 2) {
            buildFourPointStarPath(starPath, midX, midY, heroR * 0.36f, 0.15f);
            fillPaint.setColor((specA << 24) | (isDark ? 0xFFFFFF : coreColor));
            canvas.drawPath(starPath, fillPaint);
        }
        canvas.restore();
    }

    // -------------------------------------------------------------------------
    // 3. Claude Code — Animated Mini Clawd + Morphing Starburst & Warm Shimmer
    // -------------------------------------------------------------------------

    private void drawClaudeCodeStudio(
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
            boolean isProcessing,
            String effectiveBrand,
            float glowScale,
            float effectiveOpacity,
            int baseColor,
            int coreColor,
            boolean reduceMotion) {
        float fullW = bounds.width();
        float fullH = bounds.height();
        float spanX = endX - startX;
        float midX = (startX + endX) * 0.5f;
        float midY = bounds.top + fullH * 0.5f;
        float halfW = widthDp * 0.5f;
        float halfH = heightDp * 0.5f;
        float glowFactor = Math.min(1.7f, Math.max(0.25f, glowScale));

        // 0. Subtle warm candlelight radial atmosphere behind the bar
        if (glowScale > 0.01f) {
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                    midX, midY, fullW * 0.42f, fullH * 0.90f,
                    baseColor, (isDark ? 0.24f : 0.14f) * (0.72f + 0.35f * slowEnvelope) * glowFactor * effectiveOpacity);
        }

        // 1. Signature Claude Code warm terracotta-to-cream shimmer gradient
        LinearGradient grad = ensureBrandLinearGradient(
                effectiveBrand, GRAD_CLAUDE_BRAND, baseColor, coreColor);
        float shimmerShiftPx = reduceMotion ? 0.0f : ((time * 92.0f) * density);
        shaderMatrix.reset();
        shaderMatrix.setScale(Math.max(64.0f, spanX * 0.75f), 1.0f);
        shaderMatrix.postTranslate(startX + shimmerShiftPx, 0.0f);
        grad.setLocalMatrix(shaderMatrix);
        shaderStrokePaint.setShader(grad);

        // 2. Smooth warm terracotta-cream silk waves with Claude Code left-to-right shimmer
        float ampPx = fullH * (isProcessing ? 0.15f : (0.11f + 0.23f * envelope));
        float breath = reduceMotion
                ? 0.72f
                : (isProcessing ? (0.68f + 0.32f * (float) Math.sin(time * 2.4f)) : 1.0f);
        for (int strand = 0; strand < 2; strand++) {
            float sign = strand == 0 ? 1.0f : -1.0f;
            float sPhase = reduceMotion
                    ? (strand * 1.15f)
                    : (strand == 0 ? phase * 1.02f : -phase * 0.76f + 0.95f);
            wavePath.rewind();
            for (int i = 0; i < WAVE_POINTS; i++) {
                float u = i / (float) (WAVE_POINTS - 1);
                float xPx = startX + u * spanX;
                float pxDp = (xPx - bounds.left) / density - halfW;
                float win = HexDotScopeRenderer.scopeWindow(
                        pxDp, 0.0f, halfW, halfH, radiusDp,
                        leadingInsetDp, trailingInsetDp, windowFadeDp);
                float dist = Math.abs(u - 0.5f) * 2.0f;
                float cradle = smoothstep(0.08f, 0.25f, dist)
                        * (float) Math.exp(-dist * dist * 1.80f) * win;
                float y = midY + sign
                        * (0.64f * (float) Math.sin(u * TAU * 1.85f + sPhase)
                                + 0.36f * (float) Math.cos(u * TAU * 3.1f - sPhase * 0.65f))
                        * ampPx * breath * cradle;
                if (i == 0) {
                    wavePath.moveTo(xPx, y);
                } else {
                    wavePath.lineTo(xPx, y);
                }
            }
            if (strand == 0 && glowScale > 0.01f) {
                shaderStrokePaint.setStrokeWidth(7.2f * density);
                shaderStrokePaint.setAlpha(toAlphaByte(
                        (isDark ? 0.14f : 0.09f) * glowFactor * effectiveOpacity, 0.34f));
                canvas.drawPath(wavePath, shaderStrokePaint);

                shaderStrokePaint.setStrokeWidth(4.0f * density);
                shaderStrokePaint.setAlpha(toAlphaByte(
                        (isDark ? 0.30f : 0.18f) * glowFactor * effectiveOpacity, 0.64f));
                canvas.drawPath(wavePath, shaderStrokePaint);
            }
            shaderStrokePaint.setStrokeWidth((strand == 0 ? 2.15f : 1.40f) * density);
            shaderStrokePaint.setAlpha(toAlphaByte(
                    (strand == 0 ? 0.92f : 0.52f) * effectiveOpacity, 1.0f));
            canvas.drawPath(wavePath, shaderStrokePaint);
        }

        // 3. Centerpiece: Animated Mini Clawd (Listening) or Morphing 12-Petal Starburst (Processing)
        float centerRadius = Math.min(fullH * 0.36f, 16.5f * density);
        if (isProcessing) {
            drawClaudeStarburstEmblem(
                    canvas, midX, midY, centerRadius, time, breath, reduceMotion,
                    baseColor, coreColor, glowScale, effectiveOpacity, density,
                    strokePaint, fillPaint, glowPaint, cloudCache, shaderMatrix, scratchRect);
        } else {
            drawMiniClawdCompanion(
                    canvas, midX, midY, centerRadius * 1.06f, time, envelope, reduceMotion,
                    isDark, baseColor, coreColor, glowScale, effectiveOpacity, density,
                    scratchRect, fillPaint, glowPaint, cloudCache, shaderMatrix);
        }
    }

    // -------------------------------------------------------------------------
    // 4. Apple Intelligence / Siri Aura — Full-Bar Chromatic Pastel Nebula Mesh
    // -------------------------------------------------------------------------

    private void drawSiriAuraBar(
            Canvas canvas,
            Rect bounds,
            float startX,
            float endX,
            float density,
            boolean isDark,
            boolean isProcessing,
            String effectiveBrand,
            float glowScale,
            float effectiveOpacity,
            int baseColor,
            int coreColor,
            boolean reduceMotion) {
        float fullW = bounds.width();
        float fullH = bounds.height();
        float midY = bounds.top + fullH * 0.50f;
        float glowFactor = Math.min(1.7f, Math.max(0.25f, glowScale));
        float darkScale = isDark ? 1.0f : 0.72f;
        float t = reduceMotion ? 0.4f : (isProcessing ? time * 1.25f : time);
        float swell = isProcessing ? 0.85f : (0.68f + 0.46f * envelope);

        // 1. Four luxuriously orbiting Apple Intelligence Gaussian pastel mesh clouds across entire bar
        float cloudBaseA = (isDark ? 0.36f : 0.24f) * swell * glowFactor * effectiveOpacity;
        for (int c = 0; c < 4; c++) {
            float orbitFreq = 0.55f + c * 0.17f;
            float cx = bounds.left + fullW * (0.18f + 0.64f * (0.5f + 0.5f * (float) Math.sin(t * orbitFreq + c * 1.57f)));
            float cy = midY + fullH * 0.20f * (float) Math.cos(t * (orbitFreq * 1.32f) + c * 2.09f);
            float rx = fullW * (0.28f + 0.06f * (float) Math.sin(t * 0.9f + c));
            float ry = fullH * (0.76f + 0.22f * slowEnvelope);
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                    cx, cy, rx, ry, chord5[c] & 0xFFFFFF, cloudBaseA);
        }

        // 2. Silky Chromatic Inner Edge Framing (top & bottom luminous pearlescent silk edges)
        LinearGradient grad = ensureBrandLinearGradient(
                effectiveBrand, GRAD_SIRI_BRAND, baseColor, coreColor);
        float shiftPx = reduceMotion ? 0.0f : ((isProcessing ? (time * 105.0f) : (phase * 26.0f)) * density);
        shaderMatrix.reset();
        shaderMatrix.setScale(Math.max(72.0f, fullW * 0.92f), 1.0f);
        shaderMatrix.postTranslate(bounds.left + shiftPx, 0.0f);
        grad.setLocalMatrix(shaderMatrix);
        shaderStrokePaint.setShader(grad);

        float ampPx = fullH * (isProcessing ? 0.10f : (0.09f + 0.22f * envelope));
        wavePath.rewind();
        for (int i = 0; i < WAVE_POINTS; i++) {
            float u = i / (float) (WAVE_POINTS - 1);
            float x = bounds.left + u * fullW;
            float edge = (float) Math.sin(u * PI);
            float lPhase = reduceMotion ? 0.5f : (phase * 0.95f);
            float y = midY + (0.60f * (float) Math.sin(u * TAU * 1.5f + lPhase)
                    + 0.40f * (float) Math.cos(u * TAU * 2.618f - lPhase * 0.68f)) * ampPx * edge;
            if (i == 0) {
                wavePath.moveTo(x, y);
            } else {
                wavePath.lineTo(x, y);
            }
        }
        // Soft diffused silk ribbon + pearlescent center gleam
        if (glowScale > 0.01f) {
            shaderStrokePaint.setStrokeWidth(9.0f * density);
            shaderStrokePaint.setAlpha(toAlphaByte(0.14f * glowFactor * darkScale * effectiveOpacity, 0.32f));
            canvas.drawPath(wavePath, shaderStrokePaint);

            shaderStrokePaint.setStrokeWidth(4.5f * density);
            shaderStrokePaint.setAlpha(toAlphaByte(0.32f * glowFactor * darkScale * effectiveOpacity, 0.62f));
            canvas.drawPath(wavePath, shaderStrokePaint);
        }
        shaderStrokePaint.setStrokeWidth(1.8f * density);
        shaderStrokePaint.setAlpha(toAlphaByte(0.90f * effectiveOpacity, 0.98f));
        canvas.drawPath(wavePath, shaderStrokePaint);

        int pearlA = toAlphaByte((isDark ? 0.72f : 0.48f) * effectiveOpacity, 0.88f);
        if (pearlA >= 2) {
            strokePaint.setColor((pearlA << 24) | (isDark ? (chord5[4] & 0xFFFFFF) : coreColor));
            strokePaint.setStrokeWidth(0.95f * density);
            canvas.drawPath(wavePath, strokePaint);
        }

        // Top & bottom subtle Apple Intelligence perimeter glow lines
        float insetY = Math.max(1.5f * density, 1.8f * density);
        float rimGlowA = (isDark ? 0.44f : 0.28f) * swell * effectiveOpacity;
        shaderStrokePaint.setStrokeWidth(3.2f * density);
        shaderStrokePaint.setAlpha(toAlphaByte(rimGlowA * 0.5f, 0.42f));
        canvas.drawLine(startX, bounds.top + insetY, endX, bounds.top + insetY, shaderStrokePaint);
        canvas.drawLine(startX, bounds.bottom - insetY, endX, bounds.bottom - insetY, shaderStrokePaint);
        shaderStrokePaint.setStrokeWidth(1.3f * density);
        shaderStrokePaint.setAlpha(toAlphaByte(rimGlowA, 0.78f));
        canvas.drawLine(startX, bounds.top + insetY, endX, bounds.top + insetY, shaderStrokePaint);
        canvas.drawLine(startX, bounds.bottom - insetY, endX, bounds.bottom - insetY, shaderStrokePaint);
    }

    // -------------------------------------------------------------------------
    // 5. Liquid Glass — Frosted Caustic Refraction & Minimalist Studio Micro-Bars
    // -------------------------------------------------------------------------

    private void drawLiquidGlassBar(
            Canvas canvas,
            Rect bounds,
            float startX,
            float endX,
            float density,
            boolean isDark,
            boolean isProcessing,
            String effectiveBrand,
            float glowScale,
            float effectiveOpacity,
            int baseColor,
            int coreColor,
            float dt,
            boolean reduceMotion) {
        float fullW = bounds.width();
        float fullH = bounds.height();
        float midX = (startX + endX) * 0.5f;
        float midY = bounds.top + fullH * 0.50f;
        float glowFactor = Math.min(1.7f, Math.max(0.25f, glowScale));
        int tintRgb = chord5[1] & 0xFFFFFF;
        int accentRgb = chord5[2] & 0xFFFFFF;
        int specRgb = isDark ? 0xF8FAFC : coreColor;

        // 1. Soft full-bar frosted ambient glass luminance
        float t = reduceMotion ? 0.4f : time;
        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                bounds.left + fullW * (0.34f + 0.18f * (float) Math.sin(t * 0.65f)),
                midY, fullW * 0.44f, fullH * 0.90f,
                tintRgb, (isDark ? 0.24f : 0.16f) * (0.70f + 0.35f * slowEnvelope) * glowFactor * effectiveOpacity);
        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                bounds.left + fullW * (0.68f - 0.16f * (float) Math.cos(t * 0.52f)),
                midY, fullW * 0.36f, fullH * 0.80f,
                accentRgb, (isDark ? 0.18f : 0.12f) * glowFactor * effectiveOpacity);

        // 2. Silky angled frosted-glass specular light refraction gliding across the whole bar
        float sweepCycle = reduceMotion
                ? 0.45f
                : positiveMod(time * (isProcessing ? 0.65f : 0.28f), 1.0f);
        float beamCx = bounds.left + (-0.22f + 1.44f * sweepCycle) * fullW;
        float beamHalfW = fullW * (isProcessing ? 0.28f : 0.22f);
        LinearGradient beam = ensureBeamGradient(tintRgb, specRgb);
        shaderMatrix.reset();
        shaderMatrix.setScale(beamHalfW * 2.0f, 1.0f);
        shaderMatrix.postTranslate(beamCx - beamHalfW, bounds.top);
        shaderMatrix.postSkew(-0.34f, 0.0f, beamCx, midY);
        beam.setLocalMatrix(shaderMatrix);
        shaderFillPaint.setShader(beam);
        shaderFillPaint.setAlpha(toAlphaByte(
                (isProcessing ? (isDark ? 0.38f : 0.26f) : (isDark ? 0.18f : 0.13f)) * effectiveOpacity, 0.56f));
        canvas.drawRect(bounds, shaderFillPaint);
        shaderFillPaint.setShader(null);

        // 3. Minimalist Wispr-Flow / Raycast 17-capsule centered studio voice wave
        float maxBarH = fullH * 0.56f;
        float minBarH = Math.max(3.4f * density, fullH * 0.11f);
        float barW = Math.max(2.2f * density, 2.5f * density);
        float pitch = Math.min(8.2f * density, Math.max(4.8f * density, (endX - startX) * 0.56f / GLASS_BAR_COUNT));
        float totalW = (GLASS_BAR_COUNT - 1) * pitch;
        float firstCx = midX - totalW * 0.5f;

        LinearGradient barGrad = ensureBrandLinearGradient(
                effectiveBrand, GRAD_CUSTOM, baseColor, coreColor);
        shaderMatrix.reset();
        shaderMatrix.setScale(Math.max(48.0f, totalW * 1.1f), 1.0f);
        shaderMatrix.postTranslate(firstCx - (reduceMotion ? 0.0f : time * 36.0f * density), 0.0f);
        barGrad.setLocalMatrix(shaderMatrix);
        shaderFillPaint.setShader(barGrad);

        float smoothK = reduceMotion ? 1.0f : (1.0f - (float) Math.exp(-14.0f * Math.max(dt, 0.008f)));
        for (int i = 0; i < GLASS_BAR_COUNT; i++) {
            float u = (i / (float) (GLASS_BAR_COUNT - 1)) * 2.0f - 1.0f; // -1..+1
            float bell = (float) Math.exp(-u * u * 2.25f);
            float target;
            if (isProcessing) {
                float ripple = 0.5f + 0.5f * (float) Math.sin(time * 4.4f - Math.abs(u) * 5.2f);
                target = (0.16f + 0.52f * ripple) * (0.42f + 0.58f * bell);
            } else {
                float harmonic = 0.55f + 0.45f * (float) Math.sin(phase * 1.45f + i * 0.83f)
                        * (float) Math.cos(phase * 0.72f - i * 0.47f);
                target = (0.10f + 0.90f * Math.min(1.0f, envelope) * harmonic) * (0.28f + 0.72f * bell);
            }
            glassBarLevels[i] += (target - glassBarLevels[i]) * smoothK;
            float h = minBarH + (maxBarH - minBarH) * HexDotScopeSimulation.clamp(glassBarLevels[i], 0.0f, 1.0f);
            float cx = firstCx + i * pitch;
            scratchRect.set(cx - barW * 0.5f, midY - h * 0.5f, cx + barW * 0.5f, midY + h * 0.5f);
            shaderFillPaint.setAlpha(toAlphaByte((0.62f + 0.36f * bell) * effectiveOpacity, 0.98f));
            canvas.drawRoundRect(scratchRect, barW * 0.5f, barW * 0.5f, shaderFillPaint);

            // Crisp frosted white inner highlight cap on taller bars
            if (h > minBarH * 1.4f) {
                int capA = toAlphaByte((isDark ? 0.52f : 0.36f) * bell * effectiveOpacity, 0.68f);
                if (capA >= 2) {
                    fillPaint.setColor((capA << 24) | specRgb);
                    scratchRect.set(cx - barW * 0.28f, midY - h * 0.44f, cx + barW * 0.28f, midY - h * 0.14f);
                    canvas.drawRoundRect(scratchRect, barW * 0.28f, barW * 0.28f, fillPaint);
                }
            }
        }
        shaderFillPaint.setShader(null);
    }

    // -------------------------------------------------------------------------
    // Shared Procedural Brand Animator (Circular Orb Centerpiece + Whole Toolbar Pill Surface!)
    // -------------------------------------------------------------------------

    /**
     * Zero-allocation stateful animator rendering:
     * <ol>
     *   <li><b>Whole-Toolbar Pill Surface</b> ({@link #drawActiveToolbarSurface}) — living fluid
     *       liquid-teal waves, Android Gemini plasma mist, Claude warm shimmer, Siri pastel mesh,
     *       or universal Liquid Glass caustics clipped cleanly inside the Floating Voice Toolbar
     *       pill underneath its 8 buttons.</li>
     *   <li><b>Circular Orb Centerpieces</b> ({@link #drawActiveOrbCenterpiece}) — 3D rotating
     *       Perplexity particle sphere, editorial Gemini sparkle &amp; nebula, Mini Clawd / starburst,
     *       Apple Intelligence morphing petal sphere, or Liquid Glass studio micro-EQ.</li>
     * </ol>
     */
    static final class OrbBrandAnimator {
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint shaderFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path starPath = new Path();
        private final Path clipPath = new Path();
        private final Path wavePath = new Path();
        private final Path petalPath = new Path();
        private final RectF scratchRect = new RectF();
        private final Matrix shaderMatrix = new Matrix();
        private final float[] baseRgb = new float[3];
        private final float[] coreRgb = new float[3];
        private final float[] hsvScratch = new float[3];
        private final int[] chord5 = new int[5];
        private final int[] gradColors5 = new int[5];
        private final int[] gradColors6 = new int[6];
        private final int[] beamColors5 = new int[5];
        private final int[] vertColors3 = new int[3];
        private final GaussianCloudCache cloudCache = new GaussianCloudCache();

        private LinearGradient cachedGradient;
        private int cachedGradKind = 0;
        private int cachedKeyA = -1;
        private int cachedKeyB = -1;

        private LinearGradient cachedBeam;
        private int cachedBeamA = -1;
        private int cachedBeamB = -1;

        private LinearGradient cachedMarkGrad;
        private int cachedMarkA = 0;
        private int cachedMarkB = 0;
        private int cachedMarkC = 0;

        private float time = 0.0f;
        private float phase = 0.0f;
        private float envelope = 0.16f;
        private float slowEnvelope = 0.16f;

        OrbBrandAnimator() {
            fillPaint.setStyle(Paint.Style.FILL);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            glowPaint.setStyle(Paint.Style.FILL);
            shaderFillPaint.setStyle(Paint.Style.FILL);
        }

        void reset() {
            time = 0.0f;
            phase = 0.0f;
            envelope = 0.16f;
            slowEnvelope = 0.16f;
        }

        /**
         * Returns the active AI brand accent ARGB for idle Orb rim tinting, or {@code 0}
         * when no brand style/color is configured.
         */
        static int resolveIdleBrandAccentArgb(
                RamblerWaveformSettings.SettingsSnapshot snap, boolean isDark) {
            if (snap == null) {
                return 0;
            }
            String brand = RamblerWaveformSettings.resolveEffectiveBrand(
                    snap.getListeningStyle(), snap.getListeningColorValue());
            if (RamblerWaveformSettings.THEME_PACK_GEMINI.equals(brand)) {
                return isDark ? 0xFF669DF6 : 0xFF4285F4;
            }
            if (RamblerWaveformSettings.THEME_PACK_CLAUDE.equals(brand)) {
                return isDark ? 0xFFD97757 : 0xFFC25B3A;
            }
            if (RamblerWaveformSettings.THEME_PACK_PERPLEXITY.equals(brand)) {
                return isDark ? 0xFF20D4E0 : 0xFF0E7490;
            }
            if (RamblerWaveformSettings.THEME_PACK_SIRI.equals(brand)) {
                return isDark ? 0xFFA855F7 : 0xFF6366F1;
            }
            return 0;
        }

        private void advanceClock(
                RamblerWaveformSettings.SettingsSnapshot snap,
                boolean isProcessing,
                float dtSeconds,
                float level01,
                boolean reduceMotion) {
            float safeDt = (Float.isFinite(dtSeconds) && dtSeconds > 0.0f) ? dtSeconds : 0.0f;
            float dt = HexDotScopeSimulation.clamp(safeDt, 0.0f, 0.05f);
            float rawLevel = Float.isFinite(level01) ? level01 : 0.0f;
            float level = isProcessing ? 0.0f : HexDotScopeSimulation.clamp(rawLevel, 0.0f, 1.0f);
            float response = snap.getVoiceResponse();
            float targetEnv = isProcessing
                    ? 0.46f
                    : HexDotScopeSimulation.clamp(0.16f + level * 0.90f * response, 0.14f, 1.18f);
            if (reduceMotion) {
                envelope = targetEnv;
                slowEnvelope = targetEnv;
            } else {
                float rate = targetEnv > envelope ? (16.0f * response) : 5.5f;
                envelope += (targetEnv - envelope) * (1.0f - (float) Math.exp(-rate * dt));
                slowEnvelope += (envelope - slowEnvelope) * (1.0f - (float) Math.exp(-3.2f * dt));
                time += dt;
                if (time > 3600.0f) {
                    time -= 3600.0f;
                }
                phase += dt * (isProcessing ? 2.15f : (1.80f + 3.25f * envelope));
                if (phase > TAU * 64.0f) {
                    phase -= TAU * 64.0f;
                }
            }
        }

        /**
         * Animates the ENTIRE Floating Voice Toolbar pill surface (both horizontal and vertical!)
         * cleanly clipped inside {@code pillContour}, drawn underneath the 8 toolbar buttons so
         * icons stay razor-sharp while the whole bar comes alive.
         */
        boolean drawActiveToolbarSurface(
                Canvas canvas,
                RectF pillContour,
                float cornerRadiusPx,
                float density,
                boolean isDark,
                int themeAccent,
                RamblerWaveformSettings.SettingsSnapshot snap,
                int voiceStage,
                float dtSeconds,
                float level01,
                boolean reduceMotion) {
            if (canvas == null || pillContour == null || snap == null || !snap.isFullBarGlowEnabled()) {
                return false;
            }
            float w = pillContour.width();
            float h = pillContour.height();
            if (!Float.isFinite(w) || !Float.isFinite(h) || w <= 8.0f || h <= 8.0f
                    || !Float.isFinite(pillContour.left) || !Float.isFinite(pillContour.top)) {
                return false;
            }
            boolean isProcessing = voiceStage == RamblerBorderWaveformRenderer.STAGE_PROCESSING;
            boolean isListening = voiceStage == RamblerBorderWaveformRenderer.STAGE_LISTENING;
            if (!isListening && !isProcessing) {
                return false;
            }
            String style = isProcessing ? snap.getProcessingStyle() : snap.getListeningStyle();
            if (!isProcessing && RamblerWaveformSettings.LISTENING_STOCK.equals(style)) {
                return false;
            }
            String colorValue = isProcessing
                    ? snap.getProcessingColorValue()
                    : snap.getListeningColorValue();
            String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(style, colorValue);
            if (effectiveBrand != null) {
                resolveBrandPaletteById(effectiveBrand, isDark, isProcessing, baseRgb, coreRgb);
            } else {
                HexDotScopeRenderer.resolveSlotColors(
                        colorValue, isDark, themeAccent, isProcessing, baseRgb, coreRgb, hsvScratch);
            }
            int baseColor = HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]);
            int coreColor = HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]);
            resolveChord5(effectiveBrand, isDark, baseColor, coreColor, chord5, hsvScratch);

            advanceClock(snap, isProcessing, dtSeconds, level01, reduceMotion);

            float safeDensity = (Float.isFinite(density) && density > 0.5f) ? density : 1.0f;
            float glowFactor = Math.min(1.5f, Math.max(0.30f, snap.getGlowIntensity()));
            boolean isVertical = h > w * 1.25f;
            float t = reduceMotion ? 0.45f : time;

            int save = canvas.save();
            clipPath.rewind();
            float safeCorner = (Float.isFinite(cornerRadiusPx) && cornerRadiusPx > 0.0f) ? cornerRadiusPx : 0.0f;
            float r = Math.min(safeCorner, Math.min(w, h) * 0.5f);
            clipPath.addRoundRect(pillContour, r, r, Path.Direction.CW);
            canvas.clipPath(clipPath);
            try {
                // Strictly clamped interior opacity ceilings so toolbar icons stay crisp (>= 6.5:1) even at max glow
                float cloudMax = Math.min(
                        isDark ? 0.22f : 0.16f,
                        (isDark ? 0.20f : 0.14f) * glowFactor * (0.72f + 0.30f * slowEnvelope));

                if (RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR.equals(style)) {
                    // WHOLE-BAR PERPLEXITY FLUID TIDE + COMET SHIMMER CURTAIN!
                    int deepRgb = chord5[0] & 0xFFFFFF;
                    int mainRgb = chord5[1] & 0xFFFFFF;
                    int brightRgb = chord5[2] & 0xFFFFFF;
                    int iceRgb = chord5[3] & 0xFFFFFF;

                    // 3 drifting bioluminescent radial fluid pools along major axis
                    for (int c = 0; c < 3; c++) {
                        float u = (c == 0 ? 0.22f : (c == 1 ? 0.52f : 0.80f))
                                + 0.14f * (float) Math.sin(t * (0.65f + c * 0.22f) + c * 1.9f);
                        float cx = isVertical ? pillContour.centerX() : (pillContour.left + u * w);
                        float cy = isVertical ? (pillContour.top + u * h) : pillContour.centerY();
                        float rx = isVertical ? (w * 0.95f) : (w * 0.34f);
                        float ry = isVertical ? (h * 0.34f) : (h * 0.95f);
                        int rgb = c == 0 ? deepRgb : (c == 1 ? mainRgb : brightRgb);
                        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                                cx, cy, rx, ry, rgb, cloudMax * (c == 1 ? 1.05f : 0.88f));
                    }

                    // Translucent liquid wave curtain rippling along the full length of the pill
                    if (!isVertical) {
                        float baseLineY = pillContour.top + h * 0.54f;
                        float waveAmp = h * (isProcessing ? 0.12f : (0.12f + 0.22f * envelope));
                        wavePath.rewind();
                        wavePath.moveTo(pillContour.left, pillContour.bottom + 1.0f);
                        int pts = 32;
                        for (int i = 0; i < pts; i++) {
                            float u = i / (float) (pts - 1);
                            float x = pillContour.left + u * w;
                            float lPhase = reduceMotion ? 0.8f : (phase * 1.05f);
                            float y = baseLineY + (0.64f * (float) Math.sin(u * TAU * 1.85f + lPhase)
                                    + 0.36f * (float) Math.cos(u * TAU * 3.1f - lPhase * 0.72f)) * waveAmp;
                            wavePath.lineTo(x, y);
                        }
                        wavePath.lineTo(pillContour.right, pillContour.bottom + 1.0f);
                        wavePath.close();
                        int wA = toAlphaByte((isDark ? 0.16f : 0.11f) * (0.75f + 0.30f * envelope), isDark ? 0.20f : 0.14f);
                        fillPaint.setColor((wA << 24) | mainRgb);
                        canvas.drawPath(wavePath, fillPaint);
                    } else {
                        float baseLineX = pillContour.left + w * 0.54f;
                        float waveAmp = w * (isProcessing ? 0.12f : (0.12f + 0.22f * envelope));
                        wavePath.rewind();
                        wavePath.moveTo(pillContour.right + 1.0f, pillContour.top);
                        int pts = 32;
                        for (int i = 0; i < pts; i++) {
                            float u = i / (float) (pts - 1);
                            float y = pillContour.top + u * h;
                            float lPhase = reduceMotion ? 0.8f : (phase * 1.05f);
                            float x = baseLineX + (0.64f * (float) Math.sin(u * TAU * 1.85f + lPhase)
                                    + 0.36f * (float) Math.cos(u * TAU * 3.1f - lPhase * 0.72f)) * waveAmp;
                            wavePath.lineTo(x, y);
                        }
                        wavePath.lineTo(pillContour.right + 1.0f, pillContour.bottom);
                        wavePath.close();
                        int wA = toAlphaByte((isDark ? 0.16f : 0.11f) * (0.75f + 0.30f * envelope), isDark ? 0.20f : 0.14f);
                        fillPaint.setColor((wA << 24) | mainRgb);
                        canvas.drawPath(wavePath, fillPaint);
                    }

                    // Full-pill Comet/Sonar diagonal light-beam shimmer sweeping end-to-end (icon-contrast safe)
                    drawToolbarBeamSweep(canvas, pillContour, isVertical, deepRgb, brightRgb,
                            isProcessing ? (isDark ? 0.22f : 0.15f) : (isDark ? 0.13f : 0.09f),
                            isProcessing ? 0.64f : 0.30f, reduceMotion);
                } else if (RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT.equals(style)) {
                    // WHOLE-BAR EDITORIAL GEMINI VELVET PLASMA MESH
                    for (int c = 0; c < 3; c++) {
                        float u = (c == 0 ? 0.20f : (c == 1 ? 0.50f : 0.80f))
                                + 0.15f * (float) Math.sin(t * (0.58f + c * 0.19f) + c * 2.1f);
                        float cx = isVertical ? pillContour.centerX() : (pillContour.left + u * w);
                        float cy = isVertical ? (pillContour.top + u * h) : (pillContour.bottom - h * 0.18f);
                        float rx = isVertical ? (w * 0.96f) : (w * 0.36f);
                        float ry = isVertical ? (h * 0.36f) : (h * 0.92f);
                        int rgb = chord5[c == 0 ? 0 : (c == 1 ? 2 : 4)] & 0xFFFFFF;
                        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                                cx, cy, rx, ry, rgb, cloudMax);
                    }
                    if (isProcessing) {
                        drawToolbarBeamSweep(canvas, pillContour, isVertical,
                                chord5[2] & 0xFFFFFF, isDark ? 0xEEF4FF : (chord5[1] & 0xFFFFFF),
                                isDark ? 0.24f : 0.16f, 0.48f, reduceMotion);
                    }
                } else if (RamblerWaveformSettings.LISTENING_CLAUDE_SPARK.equals(style)) {
                    // WHOLE-BAR CLAUDE WARM TERRACOTTA-PARCHMENT SHIMMER
                    cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                            pillContour.centerX(), pillContour.centerY(),
                            w * 0.56f, h * 0.90f, baseColor, cloudMax * 0.86f);
                    drawToolbarBeamSweep(canvas, pillContour, isVertical,
                            baseColor, coreColor,
                            isProcessing ? (isDark ? 0.30f : 0.20f) : (isDark ? 0.18f : 0.12f),
                            isProcessing ? 0.52f : 0.32f, reduceMotion);
                } else if (RamblerWaveformSettings.LISTENING_SIRI_AURA.equals(style)) {
                    // WHOLE-BAR APPLE INTELLIGENCE PASTEL NEBULA MESH
                    for (int c = 0; c < 4; c++) {
                        float u = 0.16f + 0.68f * (0.5f + 0.5f * (float) Math.sin(t * (0.55f + c * 0.16f) + c * 1.57f));
                        float cx = isVertical ? pillContour.centerX() : (pillContour.left + u * w);
                        float cy = isVertical ? (pillContour.top + u * h) : pillContour.centerY();
                        float rx = isVertical ? (w * 0.95f) : (w * 0.32f);
                        float ry = isVertical ? (h * 0.32f) : (h * 0.95f);
                        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                                cx, cy, rx, ry, chord5[c] & 0xFFFFFF, cloudMax * 0.95f);
                    }
                } else {
                    // LIQUID GLASS & UNIVERSAL FULL-BAR OPTICAL CAUSTIC WASH (for all combinations!)
                    float u1 = 0.32f + 0.18f * (float) Math.sin(t * 0.62f);
                    float u2 = 0.68f - 0.18f * (float) Math.cos(t * 0.50f);
                    cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                            isVertical ? pillContour.centerX() : (pillContour.left + u1 * w),
                            isVertical ? (pillContour.top + u1 * h) : pillContour.centerY(),
                            isVertical ? (w * 0.92f) : (w * 0.38f),
                            isVertical ? (h * 0.38f) : (h * 0.92f),
                            chord5[1] & 0xFFFFFF, cloudMax * 0.72f);
                    cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                            isVertical ? pillContour.centerX() : (pillContour.left + u2 * w),
                            isVertical ? (pillContour.top + u2 * h) : pillContour.centerY(),
                            isVertical ? (w * 0.88f) : (w * 0.34f),
                            isVertical ? (h * 0.34f) : (h * 0.88f),
                            chord5[2] & 0xFFFFFF, cloudMax * 0.56f);
                    drawToolbarBeamSweep(canvas, pillContour, isVertical,
                            chord5[1] & 0xFFFFFF, isDark ? 0xF8FAFC : coreColor,
                            isProcessing ? (isDark ? 0.28f : 0.18f) : (isDark ? 0.14f : 0.10f),
                            isProcessing ? 0.56f : 0.28f, reduceMotion);
                }

                // Subtle top-edge liquid-glass specular sheen line (1dp hairline inside pill)
                int sheenA = toAlphaByte((isDark ? 0.18f : 0.28f) * Math.min(1.2f, glowFactor), 0.34f);
                if (sheenA >= 2 && !isVertical) {
                    strokePaint.setColor((sheenA << 24) | 0xFFFFFF);
                    strokePaint.setStrokeWidth(1.0f * safeDensity);
                    float inset = Math.min(w * 0.22f, r);
                    canvas.drawLine(pillContour.left + inset, pillContour.top + 1.2f * safeDensity,
                            pillContour.right - inset, pillContour.top + 1.2f * safeDensity, strokePaint);
                }
            } finally {
                canvas.restoreToCount(save);
            }
            return true;
        }

        private void drawToolbarBeamSweep(
                Canvas canvas,
                RectF rect,
                boolean isVertical,
                int baseRgb,
                int highlightRgb,
                float strength,
                float speedHz,
                boolean reduceMotion) {
            float cycle = reduceMotion ? 0.48f : positiveMod(time * speedHz, 1.0f);
            LinearGradient beam = ensureBeam(baseRgb, highlightRgb);
            shaderMatrix.reset();
            if (!isVertical) {
                float span = rect.width();
                float halfW = span * 0.32f;
                float cx = rect.left + (-0.25f + 1.50f * cycle) * span;
                shaderMatrix.setScale(halfW * 2.0f, 1.0f);
                shaderMatrix.postTranslate(cx - halfW, rect.top);
                shaderMatrix.postSkew(-0.28f, 0.0f, cx, rect.centerY());
            } else {
                float span = rect.height();
                float halfH = span * 0.32f;
                float cy = rect.top + (-0.25f + 1.50f * cycle) * span;
                shaderMatrix.setScale(halfH * 2.0f, 1.0f);
                shaderMatrix.postRotate(90.0f);
                shaderMatrix.postTranslate(rect.centerX(), cy - halfH);
            }
            beam.setLocalMatrix(shaderMatrix);
            shaderFillPaint.setShader(beam);
            shaderFillPaint.setAlpha(toAlphaByte(strength, 0.55f));
            canvas.drawRect(rect, shaderFillPaint);
            shaderFillPaint.setShader(null);
        }

        /**
         * Draws a bespoke animated AI company centerpiece inside the Circular Orb while
         * Listening or Processing. Returns {@code true} if a brand visual was drawn (so the
         * caller skips the default static mic icon), or {@code false} to keep the classic mic.
         */
        boolean drawActiveOrbCenterpiece(
                Canvas canvas,
                RectF orbContour,
                float density,
                boolean isDark,
                int themeAccent,
                RamblerWaveformSettings.SettingsSnapshot snap,
                int voiceStage,
                float dtSeconds,
                float level01,
                boolean reduceMotion) {
            if (canvas == null || orbContour == null || snap == null) {
                return false;
            }
            float orbW = orbContour.width();
            float orbH = orbContour.height();
            if (!Float.isFinite(orbW) || !Float.isFinite(orbH)
                    || orbW <= 4.0f || orbH <= 4.0f
                    || !Float.isFinite(orbContour.left) || !Float.isFinite(orbContour.top)) {
                return false;
            }
            float safeDensity = (Float.isFinite(density) && density > 0.5f) ? density : 1.0f;
            boolean isProcessing = voiceStage == RamblerBorderWaveformRenderer.STAGE_PROCESSING;
            boolean isListening = voiceStage == RamblerBorderWaveformRenderer.STAGE_LISTENING;
            if (!isListening && !isProcessing) {
                return false;
            }
            String style = isProcessing ? snap.getProcessingStyle() : snap.getListeningStyle();
            if (!RamblerWaveformSettings.isBrandStyle(style)) {
                return false;
            }

            String colorValue = isProcessing
                    ? snap.getProcessingColorValue()
                    : snap.getListeningColorValue();
            String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(style, colorValue);
            if (effectiveBrand != null) {
                resolveBrandPaletteById(effectiveBrand, isDark, isProcessing, baseRgb, coreRgb);
            } else {
                HexDotScopeRenderer.resolveSlotColors(
                        colorValue, isDark, themeAccent, isProcessing, baseRgb, coreRgb, hsvScratch);
            }
            int baseColor = HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]);
            int coreColor = HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]);
            resolveChord5(effectiveBrand, isDark, baseColor, coreColor, chord5, hsvScratch);

            advanceClock(snap, isProcessing, dtSeconds, level01, reduceMotion);

            float cx = orbContour.centerX();
            float cy = orbContour.centerY();
            float orbR = Math.min(orbW, orbH) * 0.5f;
            // Position hero centerpiece gracefully above the bottom language micro-badge pill
            float emblemCy = cy - orbW * 0.095f;
            float emblemR = orbW * 0.255f;
            float glowScale = snap.getGlowIntensity();

            int save = canvas.save();
            clipPath.rewind();
            clipPath.addCircle(cx, cy, orbR, Path.Direction.CW);
            canvas.clipPath(clipPath);
            try {
                // Soft Gaussian radial inner wash (zero hard circles!)
                cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                        cx, cy, orbR * 1.02f, orbR * 1.02f,
                        baseColor, (isDark ? 0.34f : 0.20f) * (0.78f + 0.30f * slowEnvelope));

                if (RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT.equals(style)) {
                    drawOrbGeminiHero(
                            canvas, cx, cy, emblemCy, orbR, emblemR, isDark, isProcessing,
                            glowScale, reduceMotion);
                } else if (RamblerWaveformSettings.LISTENING_CLAUDE_SPARK.equals(style)) {
                    if (isProcessing) {
                        float breath = reduceMotion ? 0.78f : (0.72f + 0.28f * (float) Math.sin(time * 2.6f));
                        drawClaudeStarburstEmblem(
                                canvas, cx, emblemCy, emblemR * 0.96f, time, breath, reduceMotion,
                                baseColor, coreColor, glowScale, 1.0f, safeDensity,
                                strokePaint, fillPaint, glowPaint, cloudCache, shaderMatrix, scratchRect);
                    } else {
                        drawMiniClawdCompanion(
                                canvas, cx, emblemCy, emblemR * 1.04f, time, envelope, reduceMotion,
                                isDark, baseColor, coreColor, glowScale, 1.0f, safeDensity,
                                scratchRect, fillPaint, glowPaint, cloudCache, shaderMatrix);
                    }
                } else if (RamblerWaveformSettings.LISTENING_SIRI_AURA.equals(style)) {
                    drawOrbSiriHero(
                            canvas, cx, emblemCy, emblemR, isDark, isProcessing, glowScale, reduceMotion);
                } else if (RamblerWaveformSettings.LISTENING_LIQUID_GLASS.equals(style)) {
                    drawOrbLiquidGlassHero(
                            canvas, cx, emblemCy, emblemR, safeDensity, isDark, isProcessing,
                            baseColor, coreColor, effectiveBrand, glowScale, reduceMotion);
                } else {
                    drawOrbPerplexity3DSphere(
                            canvas, cx, emblemCy, emblemR, safeDensity, isDark, isProcessing,
                            glowScale, reduceMotion);
                }
            } finally {
                canvas.restoreToCount(save);
            }
            return true;
        }

        /** Editorial Google Gemini Orb: 2 smooth Gaussian nebula pools + refined cubic-Bezier sparkle. */
        private void drawOrbGeminiHero(
                Canvas canvas,
                float orbCx,
                float orbCy,
                float emblemCy,
                float orbR,
                float baseR,
                boolean isDark,
                boolean isProcessing,
                float glowScale,
                boolean reduceMotion) {
            int cBlue = chord5[0] & 0xFFFFFF;
            int cPeri = chord5[1] & 0xFFFFFF;
            int cIris = chord5[2] & 0xFFFFFF;
            int cSky = chord5[4] & 0xFFFFFF;
            float glowFactor = Math.min(1.6f, Math.max(0.25f, glowScale));
            float t = reduceMotion ? 0.4f : time;

            // Two softly counter-drifting Gaussian nebula pools filling the glass orb
            float drift = orbR * 0.28f;
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                    orbCx + (float) Math.cos(t * 0.95f) * drift,
                    orbCy + (float) Math.sin(t * 0.80f) * drift,
                    orbR * 0.85f, orbR * 0.85f,
                    cBlue, (isDark ? 0.36f : 0.20f) * glowFactor);
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                    orbCx - (float) Math.cos(t * 0.82f) * drift,
                    orbCy - (float) Math.sin(t * 1.05f) * drift,
                    orbR * 0.78f, orbR * 0.78f,
                    cIris, (isDark ? 0.32f : 0.18f) * glowFactor);

            float pulseR = baseR * (isProcessing
                    ? computeGeminiQuarterTurnScale(time, reduceMotion)
                    : (0.84f + 0.28f * envelope));
            float rotDeg = isProcessing
                    ? computeGeminiQuarterTurnDeg(time, reduceMotion)
                    : (reduceMotion ? 0.0f : (7.5f * (float) Math.sin(phase * 0.48f)));

            // Smooth Gaussian halo right behind the Gemini sparkle (NO hard circle!)
            if (glowScale > 0.01f) {
                cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                        orbCx, emblemCy, pulseR * 1.95f, pulseR * 1.95f,
                        cSky, (isDark ? 0.44f : 0.24f) * glowFactor);
            }

            // Editorial diagonal Sapphire -> Periwinkle -> Starlight gradient
            LinearGradient markGrad = ensureMarkGrad(
                    0xFF000000 | (isDark ? 0xF5F9FF : cPeri),
                    0xFF000000 | cBlue,
                    0xFF000000 | cIris);
            shaderMatrix.reset();
            shaderMatrix.setScale(1.0f, Math.max(8.0f, pulseR * 2.2f));
            shaderMatrix.postTranslate(orbCx, emblemCy - pulseR * 1.1f);
            shaderMatrix.postRotate(reduceMotion ? -26.0f : (-26.0f + 18.0f * (float) Math.sin(t * 0.95f)),
                    orbCx, emblemCy);
            markGrad.setLocalMatrix(shaderMatrix);
            shaderFillPaint.setShader(markGrad);
            shaderFillPaint.setAlpha(255);

            canvas.save();
            canvas.rotate(rotDeg, orbCx, emblemCy);
            buildFourPointStarPath(starPath, orbCx, emblemCy, pulseR, 0.14f);
            canvas.drawPath(starPath, shaderFillPaint);
            shaderFillPaint.setShader(null);

            buildFourPointStarPath(starPath, orbCx, emblemCy, pulseR * 0.36f, 0.15f);
            fillPaint.setColor(((isDark ? 0xB0 : 0x7A) << 24) | 0xFFFFFF);
            canvas.drawPath(starPath, fillPaint);
            canvas.restore();
        }

        /**
         * Perplexity's real Voice Mode 3D Rotating Fibonacci Particle Sphere (32 depth-sorted
         * luminous teal/cyan/ice points + Fresnel liquid-glass core, zero per-frame allocations).
         */
        private void drawOrbPerplexity3DSphere(
                Canvas canvas,
                float cx,
                float cy,
                float baseR,
                float density,
                boolean isDark,
                boolean isProcessing,
                float glowScale,
                boolean reduceMotion) {
            int deepRgb = chord5[0] & 0xFFFFFF;
            int mainRgb = chord5[1] & 0xFFFFFF;
            int brightRgb = chord5[2] & 0xFFFFFF;
            int iceRgb = chord5[3] & 0xFFFFFF;
            float glowFactor = Math.min(1.6f, Math.max(0.25f, glowScale));

            float sphereR = baseR * (isProcessing
                    ? (0.94f + 0.06f * (float) Math.sin(time * 2.8f))
                    : (0.86f + 0.24f * envelope));

            // Smooth Fresnel liquid-teal core aura
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                    cx, cy, sphereR * 1.85f, sphereR * 1.85f,
                    mainRgb, (isDark ? 0.42f : 0.25f) * glowFactor);
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                    cx - sphereR * 0.22f, cy - sphereR * 0.24f, sphereR * 0.95f, sphereR * 0.95f,
                    iceRgb, (isDark ? 0.24f : 0.16f) * glowFactor);

            float yaw = reduceMotion
                    ? 0.55f
                    : (time * (isProcessing ? 1.85f : (0.72f + 1.05f * envelope)));
            float pitch = reduceMotion
                    ? 0.38f
                    : (0.36f + 0.20f * (float) Math.sin(time * 0.72f));
            float cosY = (float) Math.cos(yaw);
            float sinY = (float) Math.sin(yaw);
            float cosP = (float) Math.cos(pitch);
            float sinP = (float) Math.sin(pitch);

            // Two-pass depth render (back hemisphere dim deep-teal, front hemisphere bright cyan/ice)
            for (int pass = 0; pass < 2; pass++) {
                boolean frontPass = (pass == 1);
                for (int i = 0; i < SPHERE_POINTS; i++) {
                    float x0 = SPHERE_X[i];
                    float y0 = SPHERE_Y[i];
                    float z0 = SPHERE_Z[i];

                    // Organic spherical-harmonic voice breathing displacement
                    float harmonic = reduceMotion
                            ? 0.0f
                            : (float) Math.sin(y0 * 3.4f + phase * (isProcessing ? 1.6f : 1.35f) + i * 0.37f);
                    float rMul = 1.0f + (isProcessing ? 0.05f : (0.07f + 0.20f * envelope)) * harmonic;

                    // Rotate unit sphere point cleanly (yaw around Y, then pitch around X), then apply radial displacement once
                    float rx0 = x0 * cosY + z0 * sinY;
                    float rz0 = -x0 * sinY + z0 * cosY;
                    float ry0 = y0 * cosP - rz0 * sinP;
                    float rzUnit = y0 * sinP + rz0 * cosP;
                    float rx = rx0 * rMul;
                    float ry = ry0 * rMul;
                    float rz = rzUnit * rMul;

                    if ((rz >= 0.0f) != frontPass) {
                        continue;
                    }
                    float persp = 1.85f / (2.45f - rz * 0.65f);
                    float px = cx + rx * sphereR * persp;
                    float py = cy + ry * sphereR * persp;
                    float depth01 = HexDotScopeSimulation.clamp((rz + 1.0f) * 0.5f, 0.0f, 1.0f);
                    float dotR = (0.78f + 1.15f * depth01 * (0.85f + 0.30f * envelope)) * density;
                    int dotAlpha = toAlphaByte(0.24f + 0.74f * depth01 * depth01, 0.98f);
                    int dotRgb;
                    if (depth01 > 0.78f) {
                        dotRgb = iceRgb;
                    } else if (depth01 > 0.45f) {
                        dotRgb = brightRgb;
                    } else {
                        dotRgb = isDark ? mainRgb : deepRgb;
                    }
                    if (dotAlpha >= 2) {
                        fillPaint.setColor((dotAlpha << 24) | dotRgb);
                        canvas.drawCircle(px, py, dotR, fillPaint);
                    }
                }
            }

            // Delicate glassy Fresnel crescent specular highlight along upper-left rim
            int rimA = toAlphaByte(isDark ? 0.42f : 0.30f, 0.55f);
            if (rimA >= 2) {
                float rimR = sphereR * 0.96f;
                scratchRect.set(cx - rimR, cy - rimR, cx + rimR, cy + rimR);
                strokePaint.setColor((rimA << 24) | iceRgb);
                strokePaint.setStrokeWidth(1.15f * density);
                float arcStart = reduceMotion ? -145.0f : (-150.0f + (isProcessing ? (time * 88.0f) : (16.0f * (float) Math.sin(time * 1.1f))));
                canvas.drawArc(scratchRect, arcStart, 72.0f, false, strokePaint);
            }
        }

        /** Apple Intelligence / Siri Aura Orb: 3 layered counter-rotating pastel glass petals + pearl core. */
        private void drawOrbSiriHero(
                Canvas canvas,
                float cx,
                float cy,
                float baseR,
                boolean isDark,
                boolean isProcessing,
                float glowScale,
                boolean reduceMotion) {
            float t = reduceMotion ? 0.4f : time;
            float pulse = isProcessing
                    ? (0.92f + 0.10f * (float) Math.sin(t * 2.8f))
                    : (0.84f + 0.30f * envelope);
            float r = baseR * pulse;
            float glowFactor = Math.min(1.6f, Math.max(0.25f, glowScale));

            // 3 orbiting translucent pastel clouds (Periwinkle, Amethyst, Rose-Apricot)
            for (int i = 0; i < 3; i++) {
                float ang = (reduceMotion ? 0.0f : (t * (isProcessing ? 1.8f : 1.15f) * (i % 2 == 0 ? 1.0f : -0.82f)))
                        + i * (TAU / 3.0f);
                float off = r * (0.28f + 0.14f * Math.min(1.0f, envelope));
                float lx = cx + (float) Math.cos(ang) * off;
                float ly = cy + (float) Math.sin(ang) * off;
                cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                        lx, ly, r * 1.12f, r * 0.92f,
                        chord5[i] & 0xFFFFFF, (isDark ? 0.56f : 0.36f) * glowFactor);
            }

            // Layered morphing translucent glass petal lobes
            for (int p = 0; p < 3; p++) {
                float rot = (reduceMotion ? (p * 40.0f) : ((t * (42.0f + p * 18.0f) * (p == 1 ? -1.0f : 1.0f)) + p * 60.0f));
                canvas.save();
                canvas.rotate(rot, cx, cy);
                float rx = r * (0.86f - p * 0.08f);
                float ry = r * (0.58f + p * 0.06f);
                petalPath.rewind();
                petalPath.addOval(cx - rx, cy - ry, cx + rx, cy + ry, Path.Direction.CW);
                int pa = toAlphaByte((isDark ? 0.30f : 0.22f), 0.42f);
                fillPaint.setColor((pa << 24) | (chord5[p] & 0xFFFFFF));
                canvas.drawPath(petalPath, fillPaint);
                canvas.restore();
            }

            // Luminous pearlescent core glow
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                    cx, cy, r * 0.68f, r * 0.68f,
                    chord5[4] & 0xFFFFFF, isDark ? 0.78f : 0.52f);
        }

        /** Liquid Glass Orb: Frosted optical glass lens + 5 minimalist studio voice micro-bars. */
        private void drawOrbLiquidGlassHero(
                Canvas canvas,
                float cx,
                float cy,
                float baseR,
                float density,
                boolean isDark,
                boolean isProcessing,
                int baseColor,
                int coreColor,
                String effectiveBrand,
                float glowScale,
                boolean reduceMotion) {
            int tintRgb = chord5[1] & 0xFFFFFF;
            int specRgb = isDark ? 0xF8FAFC : coreColor;
            float glowFactor = Math.min(1.6f, Math.max(0.25f, glowScale));

            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                    cx, cy, baseR * 1.48f, baseR * 1.48f,
                    tintRgb, (isDark ? 0.34f : 0.22f) * glowFactor);

            // Subtle frosted lens ring
            int lensA = toAlphaByte(isDark ? 0.32f : 0.24f, 0.42f);
            strokePaint.setColor((lensA << 24) | specRgb);
            strokePaint.setStrokeWidth(1.05f * density);
            canvas.drawCircle(cx, cy, baseR * 1.02f, strokePaint);

            // 5 sleek studio EQ micro-capsules centered in the frosted lens
            LinearGradient barGrad = ensureGradient(effectiveBrand, GRAD_CUSTOM, baseColor, coreColor);
            shaderMatrix.reset();
            shaderMatrix.setScale(Math.max(18.0f, baseR * 1.8f), 1.0f);
            shaderMatrix.postTranslate(cx - baseR * 0.9f, 0.0f);
            barGrad.setLocalMatrix(shaderMatrix);
            shaderFillPaint.setShader(barGrad);
            shaderFillPaint.setAlpha(245);

            float barW = Math.max(2.0f * density, baseR * 0.17f);
            float gap = barW * 1.68f;
            float maxH = baseR * 1.28f;
            float minH = barW * 1.35f;
            for (int i = 0; i < 5; i++) {
                float u = (i - 2) / 2.0f;
                float bell = 1.0f - 0.38f * u * u;
                float amp;
                if (isProcessing) {
                    amp = 0.24f + 0.56f * (0.5f + 0.5f * (float) Math.sin(time * 4.6f - i * 0.85f));
                } else {
                    float hMod = reduceMotion
                            ? 0.65f
                            : (0.42f + 0.58f * (0.5f + 0.5f * (float) Math.sin(phase * 1.6f + i * 1.15f)));
                    amp = 0.16f + 0.84f * Math.min(1.0f, envelope) * hMod;
                }
                float h = minH + (maxH - minH) * amp * bell;
                float bx = cx + (i - 2) * gap;
                scratchRect.set(bx - barW * 0.5f, cy - h * 0.5f, bx + barW * 0.5f, cy + h * 0.5f);
                canvas.drawRoundRect(scratchRect, barW * 0.5f, barW * 0.5f, shaderFillPaint);
            }
            shaderFillPaint.setShader(null);
        }

        private LinearGradient ensureGradient(String effectiveBrand, int defaultKind, int baseRgb, int coreRgb) {
            int kind = resolveGradKind(effectiveBrand, defaultKind);
            if (cachedGradient != null
                    && cachedGradKind == kind
                    && (kind != GRAD_CUSTOM || (cachedKeyA == baseRgb && cachedKeyB == coreRgb))) {
                return cachedGradient;
            }
            cachedGradient = buildBrandLinearGradient(
                    kind, baseRgb, coreRgb, gradColors5, gradColors6, hsvScratch);
            cachedGradKind = kind;
            cachedKeyA = baseRgb;
            cachedKeyB = coreRgb;
            return cachedGradient;
        }

        private LinearGradient ensureBeam(int baseRgb, int highlightRgb) {
            if (cachedBeam != null && cachedBeamA == baseRgb && cachedBeamB == highlightRgb) {
                return cachedBeam;
            }
            beamColors5[0] = 0x00000000;
            beamColors5[1] = (0x55 << 24) | (baseRgb & 0xFFFFFF);
            beamColors5[2] = (0xE8 << 24) | (highlightRgb & 0xFFFFFF);
            beamColors5[3] = (0x55 << 24) | (baseRgb & 0xFFFFFF);
            beamColors5[4] = 0x00000000;
            cachedBeam = new LinearGradient(
                    0.0f, 0.0f, 1.0f, 0.0f,
                    beamColors5, BEAM_5_POS, Shader.TileMode.CLAMP);
            cachedBeamA = baseRgb;
            cachedBeamB = highlightRgb;
            return cachedBeam;
        }

        private LinearGradient ensureMarkGrad(int c0, int c1, int c2) {
            if (cachedMarkGrad != null && cachedMarkA == c0 && cachedMarkB == c1 && cachedMarkC == c2) {
                return cachedMarkGrad;
            }
            vertColors3[0] = c0;
            vertColors3[1] = c1;
            vertColors3[2] = c2;
            cachedMarkGrad = new LinearGradient(
                    0.0f, 0.0f, 0.0f, 1.0f,
                    vertColors3, VERT_3_POS, Shader.TileMode.CLAMP);
            cachedMarkA = c0;
            cachedMarkB = c1;
            cachedMarkC = c2;
            return cachedMarkGrad;
        }
    }

    // -------------------------------------------------------------------------
    // Zero-Alloc Unit-Radius Gaussian Radial Cloud Cache (True Diffused Optical Glow)
    // -------------------------------------------------------------------------

    static final class GaussianCloudCache {
        private static final int SLOTS = 6;
        private final RadialGradient[] grads = new RadialGradient[SLOTS];
        private final int[] keys = new int[SLOTS];
        private final int[] colors4 = new int[4];
        private int nextSlot = 0;

        GaussianCloudCache() {
            for (int i = 0; i < SLOTS; i++) {
                keys[i] = -1;
            }
        }

        void drawCloud(
                Canvas canvas,
                Paint paint,
                Matrix matrix,
                RectF scratchRect,
                float cx,
                float cy,
                float rx,
                float ry,
                int rgb,
                float alpha01) {
            if (!Float.isFinite(cx) || !Float.isFinite(cy)
                    || !Float.isFinite(rx) || !Float.isFinite(ry)
                    || rx <= 1.0f || ry <= 1.0f) {
                return;
            }
            int alphaByte = toAlphaByte(alpha01, 1.0f);
            if (alphaByte < 2) {
                return;
            }
            RadialGradient grad = getOrCreate(rgb & 0xFFFFFF);
            matrix.reset();
            matrix.setScale(rx, ry);
            matrix.postTranslate(cx, cy);
            grad.setLocalMatrix(matrix);
            paint.setShader(grad);
            paint.setAlpha(alphaByte);
            scratchRect.set(cx - rx, cy - ry, cx + rx, cy + ry);
            canvas.drawOval(scratchRect, paint);
            paint.setShader(null);
            paint.setAlpha(255);
        }

        private RadialGradient getOrCreate(int rgb24) {
            for (int i = 0; i < SLOTS; i++) {
                if (keys[i] == rgb24 && grads[i] != null) {
                    return grads[i];
                }
            }
            // True smooth Gaussian optical falloff curve (100% -> 52% -> 14% -> 0%)
            colors4[0] = (0xFF << 24) | rgb24;
            colors4[1] = (0x85 << 24) | rgb24;
            colors4[2] = (0x24 << 24) | rgb24;
            colors4[3] = 0x00000000;
            RadialGradient created = new RadialGradient(
                    0.0f, 0.0f, 1.0f,
                    colors4, GAUSS_4_POS, Shader.TileMode.CLAMP);
            int idx = nextSlot;
            nextSlot = (nextSlot + 1) % SLOTS;
            keys[idx] = rgb24;
            grads[idx] = created;
            return created;
        }
    }

    // -------------------------------------------------------------------------
    // Claude Code Procedural Emblems (Mini Clawd + 12-Petal Starburst)
    // -------------------------------------------------------------------------

    /**
     * Draws an adorable procedural pixel-art Mini Clawd companion (inspired by Claude Code's
     * terracotta mascot) bouncing &amp; blinking in real time to live speech energy, backed by a
     * smooth Gaussian candlelight halo. Zero allocations per frame.
     */
    static void drawMiniClawdCompanion(
            Canvas canvas,
            float cx,
            float cy,
            float radius,
            float time,
            float envelope,
            boolean reduceMotion,
            boolean isDark,
            int baseColor,
            int coreColor,
            float glowScale,
            float effectiveOpacity,
            float density,
            RectF scratchRect,
            Paint fillPaint,
            Paint glowPaint,
            GaussianCloudCache cloudCache,
            Matrix shaderMatrix) {
        float px = Math.max(1.25f * density, radius * 0.165f);
        float voiceBoost = HexDotScopeSimulation.clamp(envelope, 0.0f, 1.15f);
        float bounceY = reduceMotion
                ? 0.0f
                : (-(float) Math.abs(Math.sin(time * (4.2f + 3.2f * voiceBoost))) * px * (0.65f + 1.05f * voiceBoost));
        float squashX = reduceMotion ? 1.0f : (1.0f + 0.06f * (float) Math.sin(time * 7.0f) * voiceBoost);
        float squashY = reduceMotion ? 1.0f : (1.0f - 0.05f * (float) Math.sin(time * 7.0f) * voiceBoost);
        float bodyCx = cx;
        float bodyCy = cy + bounceY;

        // Smooth Gaussian warm candlelight halo behind Mini Clawd (zero hard circles!)
        if (glowScale > 0.01f && cloudCache != null) {
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                    bodyCx, bodyCy, radius * 1.9f, radius * 1.8f,
                    baseColor, (isDark ? 0.44f : 0.26f) * (0.72f + 0.36f * voiceBoost)
                            * Math.min(1.6f, glowScale) * effectiveOpacity);
        }

        int bodyAlpha = toAlphaByte(0.98f * effectiveOpacity, 1.0f);
        if (bodyAlpha < 2) {
            return;
        }

        float wUnit = px * squashX;
        float hUnit = px * squashY;

        // Main rounded-pixel torso (7x4.6 units)
        float bodyL = bodyCx - wUnit * 3.5f;
        float bodyR = bodyCx + wUnit * 3.5f;
        float bodyT = bodyCy - hUnit * 2.5f;
        float bodyB = bodyCy + hUnit * 2.1f;
        float rCorner = Math.max(1.0f, px * 0.42f);

        fillPaint.setColor((bodyAlpha << 24) | baseColor);
        scratchRect.set(bodyL, bodyT, bodyR, bodyB);
        canvas.drawRoundRect(scratchRect, rCorner, rCorner, fillPaint);

        // Subtle warm cream highlight crest along top edge for crisp 3D polish
        int hiAlpha = toAlphaByte(0.42f * effectiveOpacity, 0.55f);
        if (hiAlpha >= 2) {
            fillPaint.setColor((hiAlpha << 24) | coreColor);
            scratchRect.set(bodyL + wUnit * 0.5f, bodyT + hUnit * 0.25f,
                    bodyR - wUnit * 0.5f, bodyT + hUnit * 0.85f);
            canvas.drawRoundRect(scratchRect, rCorner * 0.5f, rCorner * 0.5f, fillPaint);
        }

        // Expressive stubby pixel side arms (lift cheerfully with speech!)
        float armLift = reduceMotion ? 0.0f : (hUnit * 0.85f * Math.min(1.0f, voiceBoost));
        float armT = bodyCy - hUnit * 0.65f - armLift;
        float armB = armT + hUnit * 1.45f;
        fillPaint.setColor((bodyAlpha << 24) | baseColor);
        scratchRect.set(bodyL - wUnit * 1.35f, armT, bodyL + wUnit * 0.15f, armB);
        canvas.drawRoundRect(scratchRect, rCorner * 0.6f, rCorner * 0.6f, fillPaint);
        scratchRect.set(bodyR - wUnit * 0.15f, armT, bodyR + wUnit * 1.35f, armB);
        canvas.drawRoundRect(scratchRect, rCorner * 0.6f, rCorner * 0.6f, fillPaint);

        // Four cute pixel legs stepping alternatingly when speaking
        float stepWave = reduceMotion ? 0.0f : ((float) Math.sin(time * 9.5f) * hUnit * 0.42f * Math.min(1.0f, voiceBoost));
        for (int i = 0; i < 4; i++) {
            float legShift = (i % 2 == 0) ? stepWave : -stepWave;
            float lx = bodyCx + CLAWD_LEG_OFFSETS[i] * wUnit;
            scratchRect.set(
                    lx - wUnit * 0.45f,
                    bodyB - hUnit * 0.15f,
                    lx + wUnit * 0.45f,
                    bodyB + hUnit * 1.45f + Math.max(-hUnit * 0.35f, legShift));
            canvas.drawRoundRect(scratchRect, rCorner * 0.45f, rCorner * 0.45f, fillPaint);
        }

        // Adorable blinking dark-ink eyes (blinks smoothly every ~3.4s)
        float blinkCycle = positiveMod(time, 3.4f);
        boolean blinking = !reduceMotion && blinkCycle > 3.24f;
        int eyeColor = isDark ? 0x1A1512 : 0x261B15;
        fillPaint.setColor((bodyAlpha << 24) | eyeColor);
        float eyeY = bodyCy - hUnit * 0.55f;
        float eyeH = blinking ? (hUnit * 0.28f) : (hUnit * 1.15f);
        float eyeW = wUnit * 0.88f;
        scratchRect.set(bodyCx - wUnit * 1.95f, eyeY - eyeH * 0.5f,
                bodyCx - wUnit * 1.95f + eyeW, eyeY + eyeH * 0.5f);
        canvas.drawRoundRect(scratchRect, rCorner * 0.35f, rCorner * 0.35f, fillPaint);
        scratchRect.set(bodyCx + wUnit * 1.95f - eyeW, eyeY - eyeH * 0.5f,
                bodyCx + wUnit * 1.95f, eyeY + eyeH * 0.5f);
        canvas.drawRoundRect(scratchRect, rCorner * 0.35f, rCorner * 0.35f, fillPaint);

        // Floating warm voice-reactive spark dot above Mini Clawd's head
        if (voiceBoost > 0.22f) {
            int sparkA = toAlphaByte(Math.min(1.0f, (voiceBoost - 0.22f) * 1.4f) * effectiveOpacity, 0.95f);
            if (sparkA >= 2) {
                fillPaint.setColor((sparkA << 24) | coreColor);
                float sparkY = bodyT - hUnit * (1.0f + 0.55f * Math.min(1.0f, voiceBoost));
                canvas.drawCircle(bodyCx, sparkY, Math.max(1.35f * density, px * 0.52f), fillPaint);
            }
        }
    }

    /**
     * Draws Claude Code's iconic 12-petal rotating organic terracotta/cream starburst spinner.
     * Zero allocations per frame.
     */
    static void drawClaudeStarburstEmblem(
            Canvas canvas,
            float cx,
            float cy,
            float baseRadius,
            float time,
            float breath,
            boolean reduceMotion,
            int baseColor,
            int coreColor,
            float glowScale,
            float effectiveOpacity,
            float density,
            Paint strokePaint,
            Paint fillPaint,
            Paint glowPaint,
            GaussianCloudCache cloudCache,
            Matrix shaderMatrix,
            RectF scratchRect) {
        if (glowScale > 0.01f && cloudCache != null) {
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                    cx, cy, baseRadius * 2.0f, baseRadius * 2.0f,
                    baseColor, 0.42f * breath * Math.min(1.6f, glowScale) * effectiveOpacity);
        }

        float rotRad = reduceMotion ? 0.22f : (time * 1.15f);
        float innerR = baseRadius * 0.22f;
        for (int r = 0; r < CLAUDE_PETALS; r++) {
            float angle = rotRad + r * (TAU / CLAUDE_PETALS);
            float wave = reduceMotion
                    ? (r % 2 == 0 ? 1.0f : 0.72f)
                    : (0.64f + 0.36f * (float) Math.sin(time * 3.8f + r * 0.95f));
            float len = baseRadius * (0.72f + 0.34f * wave * breath);
            float cos = (float) Math.cos(angle);
            float sin = (float) Math.sin(angle);
            int ra = toAlphaByte((0.72f + 0.28f * wave) * effectiveOpacity, 1.0f);
            if (ra >= 2) {
                strokePaint.setColor((ra << 24) | (r % 2 == 0 ? baseColor : coreColor));
                strokePaint.setStrokeWidth((r % 2 == 0 ? 2.15f : 1.55f) * density);
                canvas.drawLine(
                        cx + cos * innerR, cy + sin * innerR,
                        cx + cos * len, cy + sin * len,
                        strokePaint);
            }
        }

        int hubA = toAlphaByte(0.96f * effectiveOpacity, 1.0f);
        if (hubA >= 2) {
            fillPaint.setColor((hubA << 24) | coreColor);
            canvas.drawCircle(cx, cy, Math.max(2.0f * density, innerR * 0.95f), fillPaint);
        }
    }

    // -------------------------------------------------------------------------
    // Optical Geometry, Easing & Perceptually Harmonious Palette Helpers
    // -------------------------------------------------------------------------

    /** Google Gemini's authentic cubic-eased 90° quarter-turn processing cadence. */
    private static float computeGeminiQuarterTurnDeg(float time, boolean reduceMotion) {
        if (reduceMotion) {
            return 0.0f;
        }
        float beat = time * 0.72f;
        float stepIndex = (float) Math.floor(beat);
        float frac = beat - stepIndex;
        float moveT = smoothstep(0.0f, 0.62f, frac);
        float eased = moveT * moveT * (3.0f - 2.0f * moveT);
        return positiveMod((stepIndex + eased) * 90.0f, 360.0f);
    }

    private static float computeGeminiQuarterTurnScale(float time, boolean reduceMotion) {
        if (reduceMotion) {
            return 0.96f;
        }
        float frac = positiveMod(time * 0.72f, 1.0f);
        float moveT = smoothstep(0.0f, 0.62f, frac);
        return 0.90f + 0.14f * (float) Math.sin(moveT * PI);
    }

    static void buildFourPointStarPath(Path out, float cx, float cy, float radius) {
        buildFourPointStarPath(out, cx, cy, radius, 0.14f);
    }

    /**
     * Builds an optically graceful Google Gemini 4-point star using smooth cubic Bézier curves
     * so each lobe tapers cleanly to a razor point with zero corner kinks.
     */
    static void buildFourPointStarPath(Path out, float cx, float cy, float radius, float concavity) {
        out.rewind();
        float r = Math.max(1.0f, radius);
        float c = HexDotScopeSimulation.clamp(concavity, 0.08f, 0.34f);
        float tip = r * (0.36f + c * 0.55f);
        float waist = r * c;
        out.moveTo(cx, cy - r);
        out.cubicTo(cx + waist * 0.32f, cy - tip, cx + tip, cy - waist * 0.32f, cx + r, cy);
        out.cubicTo(cx + tip, cy + waist * 0.32f, cx + waist * 0.32f, cy + tip, cx, cy + r);
        out.cubicTo(cx - waist * 0.32f, cy + tip, cx - tip, cy + waist * 0.32f, cx - r, cy);
        out.cubicTo(cx - tip, cy - waist * 0.32f, cx - waist * 0.32f, cy - tip, cx, cy - r);
        out.close();
    }

    static void resolveBrandPalette(String style, boolean isDark, float[] outBaseRgb, float[] outCoreRgb) {
        String brandId = RamblerWaveformSettings.brandIdForStyle(style);
        resolveBrandPaletteById(
                brandId != null ? brandId : RamblerWaveformSettings.THEME_PACK_GEMINI,
                isDark, false, outBaseRgb, outCoreRgb);
    }

    static void resolveBrandPaletteById(
            String brandId,
            boolean isDark,
            boolean isProcessing,
            float[] outBaseRgb,
            float[] outCoreRgb) {
        int base;
        int core;
        if (RamblerWaveformSettings.THEME_PACK_PERPLEXITY.equals(brandId)) {
            base = isDark ? (isProcessing ? PERPLEXITY_PROC_DARK : PERPLEXITY_BASE_DARK) : PERPLEXITY_BASE_LIGHT;
            core = isDark ? PERPLEXITY_CORE_DARK : PERPLEXITY_CORE_LIGHT;
        } else if (RamblerWaveformSettings.THEME_PACK_CLAUDE.equals(brandId)) {
            base = isDark ? (isProcessing ? CLAUDE_PROC_DARK : CLAUDE_BASE_DARK) : CLAUDE_BASE_LIGHT;
            core = isDark ? CLAUDE_CORE_DARK : CLAUDE_CORE_LIGHT;
        } else if (RamblerWaveformSettings.THEME_PACK_SIRI.equals(brandId)) {
            base = isDark ? (isProcessing ? SIRI_PROC_DARK : SIRI_BASE_DARK) : SIRI_BASE_LIGHT;
            core = isDark ? SIRI_CORE_DARK : SIRI_CORE_LIGHT;
        } else {
            base = isDark ? (isProcessing ? GEMINI_PROC_DARK : GEMINI_BASE_DARK) : GEMINI_BASE_LIGHT;
            core = isDark ? GEMINI_CORE_DARK : GEMINI_CORE_LIGHT;
        }
        outBaseRgb[0] = ((base >> 16) & 0xFF) / 255.0f;
        outBaseRgb[1] = ((base >> 8) & 0xFF) / 255.0f;
        outBaseRgb[2] = (base & 0xFF) / 255.0f;
        outCoreRgb[0] = ((core >> 16) & 0xFF) / 255.0f;
        outCoreRgb[1] = ((core >> 8) & 0xFF) / 255.0f;
        outCoreRgb[2] = (core & 0xFF) / 255.0f;
    }

    /**
     * Synthesizes a curated 5-color harmonic chord for any brand OR any user-chosen color theme,
     * guaranteeing tasteful, cohesive combinations across every animation style.
     */
    static void resolveChord5(
            String effectiveBrand,
            boolean isDark,
            int baseRgb24,
            int coreRgb24,
            int[] out5,
            float[] hsvScratch) {
        if (RamblerWaveformSettings.THEME_PACK_GEMINI.equals(effectiveBrand)) {
            out5[0] = GEMINI_BLUE;
            out5[1] = GEMINI_INDIGO;
            out5[2] = GEMINI_VIOLET;
            out5[3] = GEMINI_ROSE;
            out5[4] = GEMINI_CYAN;
            return;
        }
        if (RamblerWaveformSettings.THEME_PACK_PERPLEXITY.equals(effectiveBrand)) {
            out5[0] = PERPLEXITY_DEEP_ARGB;
            out5[1] = PERPLEXITY_CYAN_ARGB;
            out5[2] = PERPLEXITY_MINT_ARGB;
            out5[3] = PERPLEXITY_ICE_ARGB;
            out5[4] = PERPLEXITY_CYAN_ARGB;
            return;
        }
        if (RamblerWaveformSettings.THEME_PACK_CLAUDE.equals(effectiveBrand)) {
            out5[0] = CLAUDE_DEEP_ARGB;
            out5[1] = CLAUDE_TERRA_ARGB;
            out5[2] = CLAUDE_AMBER_ARGB;
            out5[3] = CLAUDE_CREAM_ARGB;
            out5[4] = CLAUDE_TERRA_ARGB;
            return;
        }
        if (RamblerWaveformSettings.THEME_PACK_SIRI.equals(effectiveBrand)) {
            out5[0] = SIRI_PERIWINKLE_ARGB;
            out5[1] = SIRI_AMETHYST_ARGB;
            out5[2] = SIRI_ROSE_ARGB;
            out5[3] = SIRI_APRICOT_ARGB;
            out5[4] = SIRI_PEARL_ARGB;
            return;
        }
        int baseArgb = 0xFF000000 | (baseRgb24 & 0xFFFFFF);
        int coreArgb = 0xFF000000 | (coreRgb24 & 0xFFFFFF);
        out5[0] = shiftHarmonic(baseArgb, -22.0f, 1.06f, isDark ? 0.78f : 0.86f, hsvScratch);
        out5[1] = baseArgb;
        out5[2] = shiftHarmonic(baseArgb, 24.0f, 1.08f, isDark ? 1.08f : 0.96f, hsvScratch);
        out5[3] = coreArgb;
        out5[4] = shiftHarmonic(baseArgb, -12.0f, 0.92f, isDark ? 1.12f : 1.02f, hsvScratch);
    }

    private LinearGradient ensureBrandLinearGradient(
            String effectiveBrand, int defaultBrandKind, int baseRgb, int coreRgb) {
        int kind = resolveGradKind(effectiveBrand, defaultBrandKind);
        if (cachedLinearGradient != null
                && cachedGradKind == kind
                && (kind != GRAD_CUSTOM || (cachedGradKeyA == baseRgb && cachedGradKeyB == coreRgb))) {
            return cachedLinearGradient;
        }
        cachedLinearGradient = buildBrandLinearGradient(
                kind, baseRgb, coreRgb, gradColors5, gradColors6, hsvAux);
        cachedGradKind = kind;
        cachedGradKeyA = baseRgb;
        cachedGradKeyB = coreRgb;
        return cachedLinearGradient;
    }

    private LinearGradient ensureVertFillGradient(int topArgb, int midArgb, int botArgb) {
        for (int i = 0; i < VERT_SLOTS; i++) {
            if (cachedVertFills[i] != null
                    && cachedVertKeyA[i] == topArgb
                    && cachedVertKeyB[i] == midArgb
                    && cachedVertKeyC[i] == botArgb) {
                return cachedVertFills[i];
            }
        }
        vertColors3[0] = topArgb;
        vertColors3[1] = midArgb;
        vertColors3[2] = botArgb;
        LinearGradient created = new LinearGradient(
                0.0f, 0.0f, 0.0f, 1.0f,
                vertColors3, VERT_3_POS, Shader.TileMode.CLAMP);
        int idx = nextVertSlot;
        nextVertSlot = (nextVertSlot + 1) % VERT_SLOTS;
        cachedVertFills[idx] = created;
        cachedVertKeyA[idx] = topArgb;
        cachedVertKeyB[idx] = midArgb;
        cachedVertKeyC[idx] = botArgb;
        return created;
    }

    private LinearGradient ensureBeamGradient(int baseRgb, int highlightRgb) {
        if (cachedBeamGrad != null && cachedBeamKeyA == baseRgb && cachedBeamKeyB == highlightRgb) {
            return cachedBeamGrad;
        }
        beamColors5[0] = 0x00000000;
        beamColors5[1] = (0x54 << 24) | (baseRgb & 0xFFFFFF);
        beamColors5[2] = (0xEC << 24) | (highlightRgb & 0xFFFFFF);
        beamColors5[3] = (0x54 << 24) | (baseRgb & 0xFFFFFF);
        beamColors5[4] = 0x00000000;
        cachedBeamGrad = new LinearGradient(
                0.0f, 0.0f, 1.0f, 0.0f,
                beamColors5, BEAM_5_POS, Shader.TileMode.CLAMP);
        cachedBeamKeyA = baseRgb;
        cachedBeamKeyB = highlightRgb;
        return cachedBeamGrad;
    }

    private static int resolveGradKind(String effectiveBrand, int defaultKind) {
        if (RamblerWaveformSettings.THEME_PACK_GEMINI.equals(effectiveBrand)) {
            return GRAD_GEMINI_BRAND;
        }
        if (RamblerWaveformSettings.THEME_PACK_CLAUDE.equals(effectiveBrand)) {
            return GRAD_CLAUDE_BRAND;
        }
        if (RamblerWaveformSettings.THEME_PACK_PERPLEXITY.equals(effectiveBrand)) {
            return GRAD_PERPLEXITY_BRAND;
        }
        if (RamblerWaveformSettings.THEME_PACK_SIRI.equals(effectiveBrand)) {
            return GRAD_SIRI_BRAND;
        }
        return effectiveBrand == null ? GRAD_CUSTOM : defaultKind;
    }

    private static LinearGradient buildBrandLinearGradient(
            int kind,
            int baseRgb,
            int coreRgb,
            int[] colors5,
            int[] colors6,
            float[] hsvScratch) {
        if (kind == GRAD_GEMINI_BRAND) {
            colors6[0] = GEMINI_BLUE;
            colors6[1] = GEMINI_INDIGO;
            colors6[2] = GEMINI_VIOLET;
            colors6[3] = GEMINI_ROSE;
            colors6[4] = GEMINI_CYAN;
            colors6[5] = GEMINI_BLUE;
            return new LinearGradient(
                    0.0f, 0.0f, 1.0f, 0.0f,
                    colors6, SIX_STOP_POS, Shader.TileMode.REPEAT);
        }
        if (kind == GRAD_CLAUDE_BRAND) {
            colors5[0] = CLAUDE_DEEP_ARGB;
            colors5[1] = CLAUDE_TERRA_ARGB;
            colors5[2] = CLAUDE_CREAM_ARGB;
            colors5[3] = CLAUDE_AMBER_ARGB;
            colors5[4] = CLAUDE_DEEP_ARGB;
            return new LinearGradient(
                    0.0f, 0.0f, 1.0f, 0.0f,
                    colors5, FIVE_STOP_POS, Shader.TileMode.REPEAT);
        }
        if (kind == GRAD_PERPLEXITY_BRAND) {
            colors5[0] = PERPLEXITY_DEEP_ARGB;
            colors5[1] = PERPLEXITY_CYAN_ARGB;
            colors5[2] = PERPLEXITY_ICE_ARGB;
            colors5[3] = PERPLEXITY_MINT_ARGB;
            colors5[4] = PERPLEXITY_DEEP_ARGB;
            return new LinearGradient(
                    0.0f, 0.0f, 1.0f, 0.0f,
                    colors5, FIVE_STOP_POS, Shader.TileMode.REPEAT);
        }
        if (kind == GRAD_SIRI_BRAND) {
            colors6[0] = SIRI_PERIWINKLE_ARGB;
            colors6[1] = SIRI_AMETHYST_ARGB;
            colors6[2] = SIRI_ROSE_ARGB;
            colors6[3] = SIRI_APRICOT_ARGB;
            colors6[4] = SIRI_PEARL_ARGB;
            colors6[5] = SIRI_PERIWINKLE_ARGB;
            return new LinearGradient(
                    0.0f, 0.0f, 1.0f, 0.0f,
                    colors6, SIX_STOP_POS, Shader.TileMode.REPEAT);
        }
        int baseArgb = 0xFF000000 | baseRgb;
        int coreArgb = 0xFF000000 | coreRgb;
        colors5[0] = shiftHarmonic(baseArgb, -22.0f, 1.04f, 0.90f, hsvScratch);
        colors5[1] = baseArgb;
        colors5[2] = coreArgb;
        colors5[3] = shiftHarmonic(baseArgb, 24.0f, 1.06f, 1.04f, hsvScratch);
        colors5[4] = colors5[0];
        return new LinearGradient(
                0.0f, 0.0f, 1.0f, 0.0f,
                colors5, FIVE_STOP_POS, Shader.TileMode.REPEAT);
    }

    private static int shiftHarmonic(
            int argb, float deltaHueDeg, float satScale, float valScale, float[] hsvScratch) {
        Color.colorToHSV(argb, hsvScratch);
        hsvScratch[0] = positiveMod(hsvScratch[0] + deltaHueDeg, 360.0f);
        float minSat = hsvScratch[1] < 0.14f ? 0.20f : hsvScratch[1];
        hsvScratch[1] = HexDotScopeSimulation.clamp(minSat * satScale, 0.16f, 0.92f);
        hsvScratch[2] = HexDotScopeSimulation.clamp(hsvScratch[2] * valScale, 0.24f, 0.98f);
        return Color.HSVToColor(0xFF, hsvScratch);
    }

    private static int toAlphaByte(float alpha, float maxAlpha) {
        return Math.round(255.0f * HexDotScopeSimulation.clamp(alpha, 0.0f, maxAlpha));
    }

    private static float positiveMod(float value, float modulus) {
        float m = value % modulus;
        return m < 0.0f ? (m + modulus) : m;
    }

    private static float smoothstep(float edge0, float edge1, float x) {
        float t = HexDotScopeSimulation.clamp((x - edge0) / Math.max(edge1 - edge0, 1e-6f), 0.0f, 1.0f);
        return t * t * (3.0f - 2.0f * t);
    }
}
