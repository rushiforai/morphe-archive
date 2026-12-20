package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

/** Zero-allocation {@link Canvas} renderer for Hex's braided {@link HexDotScopeSimulation}. */
public final class HexDotScopeRenderer {
    // [dark=0 / light=1][you=0 / agent=1 / coral=2]
    private static final float[][][] BASE_LUT = {
            {{0.86f, 0.83f, 0.77f}, {0.70f, 0.78f, 0.90f}, {1.00f, 0.38f, 0.31f}},
            {{0.62f, 0.53f, 0.40f}, {0.40f, 0.47f, 0.58f}, {0.82f, 0.24f, 0.20f}}
    };
    private static final float[][][] CORE_LUT = {
            {{0.98f, 0.96f, 0.92f}, {0.92f, 0.95f, 1.00f}, {1.00f, 0.66f, 0.60f}},
            {{0.47f, 0.38f, 0.26f}, {0.24f, 0.31f, 0.43f}, {0.64f, 0.14f, 0.12f}}
    };
    private static final float[] LOBE_ALPHA = {0.28f, 0.36f, 0.42f}, LOBE_RADIUS = {1.45f, 0.95f, 0.52f};

    private final Paint dotPaint = RamblerWaveformPrimitives.newFillPaint(), glowPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Path clipPath = new Path();
    private final RectF clipRect = new RectF();
    private final float[] clipRadii = new float[8], listenBase = new float[3], listenCore = new float[3],
            processBase = new float[3], processCore = new float[3], frameBase = new float[3], frameCore = new float[3],
            saturatedGlow = new float[3], hsvScratch = new float[3];

    public HexDotScopeRenderer() {}

    public boolean draw(Canvas canvas, Rect bounds, float rawDensity, float cornerRadiusPx,
            float leadingInsetDp, float trailingInsetDp, float windowFadeDp, boolean isDark,
            int themeAccentColor, RamblerWaveformSettings.SettingsSnapshot settings, HexDotScopeSimulation sim, float externalOpacity) {
        if (canvas == null || bounds == null || sim == null || settings == null) return false;
        int widthPx = bounds.width(), heightPx = bounds.height(), cols = sim.getColumns(), rows = sim.getRows();
        float[] dotPower = sim.getDotPower(), dotFresh = sim.getDotFresh();
        if (widthPx <= 4 || heightPx <= 4 || cols < 2 || rows < 2 || dotPower.length < cols * rows) return false;
        float opacity = RamblerWaveformPrimitives.clamp(sim.getOpacity() * externalOpacity, 0f, 1f);
        if (opacity <= 0.002f) return false;

        float density = Math.max(1f, rawDensity), widthDp = widthPx / density, heightDp = heightPx / density;
        float halfW = widthDp * 0.5f, halfH = heightDp * 0.5f;
        float radiusDp = RamblerWaveformPrimitives.clamp(cornerRadiusPx > 0f ? (cornerRadiusPx / density) : halfH, 0f, halfH);
        float pitchDp = sim.getSpacingDp(), pitchPx = pitchDp * density, glowScale = settings.getGlowIntensity();
        boolean iosHalo = settings.isIosHaloGlow();
        float effectiveOpacity = RamblerWaveformPrimitives.clamp(opacity * resolveFramePalette(isDark, themeAccentColor, settings, sim.getCool(), sim.getFail()), 0f, 1f);
        if (effectiveOpacity <= 0.002f) return false;

        boolean clipped = cornerRadiusPx > 0.5f;
        int saveCount = clipped ? clipBottomRoundedCorners(canvas, bounds, cornerRadiusPx, clipPath, clipRect, clipRadii) : 0;
        try {
            float centerX = bounds.left + widthPx * 0.5f, centerY = bounds.top + heightPx * 0.5f, colHalf = (cols - 1f) * 0.5f, rowHalf = (rows - 1f) * 0.5f;
            if (glowScale > 0.01f && iosHalo) {
                drawIosEdgeLobes(canvas, bounds, density, widthDp, heightDp, leadingInsetDp, trailingInsetDp, isDark,
                        sim.getGlow(), sim.getLive(), sim.getCool(), glowScale, effectiveOpacity, frameBase, frameCore, saturatedGlow, glowPaint);
            }
            int glowRgb = RamblerWaveformPrimitives.lerpRgb(frameBase, frameCore, 0.5f);
            float outerStr = (isDark ? 0.11f : 0.055f) * glowScale * effectiveOpacity, innerStr = (isDark ? 0.16f : 0.08f) * glowScale * effectiveOpacity;
            float unlit = iosHalo ? (isDark ? 0.055f : 0.10f) : (isDark ? 0.07f : 0.085f), full = iosHalo ? (isDark ? 0.85f : 0.88f) : (isDark ? 0.96f : 1.0f);
            float curveExp = iosHalo ? (isDark ? 0.90f : 0.76f) : (isDark ? 0.90f : 0.75f);
            float presence = 0.5f + 0.5f * Math.max(sim.getLive(), sim.getCool()), grid = sim.getGrid();

            for (int j = 0; j < rows; j++) {
                float cyDp = (j - rowHalf) * pitchDp, cyPx = centerY + cyDp * density;
                float floorAlpha = unlit * (1f - 0.7f * HexDotScopeSimulation.smoothstep(0.35f, 0.95f, Math.abs(cyDp) / Math.max(halfH, 1f))) * presence * grid;
                int rowOffset = j * cols;
                for (int i = 0; i < cols; i++) {
                    float cxDp = (i - colHalf) * pitchDp, mask = edgeMask(cxDp, cyDp, halfW, halfH, radiusDp, iosHalo);
                    if (mask <= 0.005f) continue;
                    float win = scopeWindow(cxDp, cyDp, halfW, halfH, radiusDp, leadingInsetDp, trailingInsetDp, windowFadeDp);
                    if (win <= 0.005f) continue;
                    int idx = rowOffset + i;
                    float power = Math.max(dotPower[idx], 1e-5f), fresh = dotFresh[idx], cxPx = centerX + cxDp * density;
                    if (!iosHalo && glowScale > 0.01f && power >= 0.22f && mask > 0.01f && win > 0.01f) {
                        float stripMask = edgeMask(cxDp, cyDp, halfW, halfH, radiusDp, false);
                        if (stripMask > 0.01f) {
                            float weight = power * power * stripMask * win;
                            RamblerWaveformPrimitives.drawFillCircle(canvas, glowPaint, cxPx, cyPx, pitchPx * 2.15f, glowRgb, outerStr * weight, 1f);
                            RamblerWaveformPrimitives.drawFillCircle(canvas, glowPaint, cxPx, cyPx, pitchPx * 1.15f, glowRgb, innerStr * weight, 1f);
                        }
                    }
                    float alpha = floorAlpha + (full - floorAlpha) * (float) Math.pow(power, curveExp * (1.4f - 0.4f * fresh));
                    int alphaByte = RamblerWaveformPrimitives.toAlphaByte(alpha * mask * win * effectiveOpacity, 1f);
                    if (alphaByte < 2) continue;
                    float blur = 1f - win, freshScale = 0.82f + 0.18f * fresh, sizeMix = HexDotScopeSimulation.smoothstep(0.03f, 0.20f, power);
                    float dotRadiusPx = (0.25f + 0.17f * (float) Math.pow(power, 0.6)) * (1f + (freshScale - 1f) * sizeMix) * pitchPx * (iosHalo ? (1f + 0.35f * blur) : 1f);
                    int dotRgb = RamblerWaveformPrimitives.lerpRgb(frameBase, frameCore, RamblerWaveformPrimitives.clamp(power * power * 1.1f, 0f, 0.9f) * (0.3f + 0.7f * fresh));
                    if (iosHalo && glowScale > 0.01f && power > 0.20f) {
                        RamblerWaveformPrimitives.drawFillCircle(canvas, glowPaint, cxPx, cyPx, dotRadiusPx + (0.28f + 0.35f * blur) * pitchPx,
                                dotRgb, 0.20f * power * power * glowScale * mask * win * effectiveOpacity, 0.85f);
                    }
                    dotPaint.setColor((alphaByte << 24) | dotRgb);
                    canvas.drawCircle(cxPx, cyPx, dotRadiusPx, dotPaint);
                }
            }
        } finally { if (clipped) canvas.restoreToCount(saveCount); }
        return true;
    }

    static void drawIosEdgeLobes(Canvas canvas, Rect bounds, float density, float widthDp, float heightDp,
            float leadingInsetDp, float trailingInsetDp, boolean isDark, float simGlow, float live, float cool,
            float glowScale, float effectiveOpacity, float[] baseRgb, float[] coreRgb, float[] scratchRgb, Paint glowPaint) {
        float lobeG = Math.min(1f, simGlow * 0.85f + 0.045f * Math.max(live, cool * 0.6f));
        if (lobeG <= 0.005f) return;
        float k = isDark ? 1.5f : 1.8f;
        float r = isDark ? (baseRgb[0] + coreRgb[0]) * 0.5f : baseRgb[0], g = isDark ? (baseRgb[1] + coreRgb[1]) * 0.5f : baseRgb[1], b = isDark ? (baseRgb[2] + coreRgb[2]) * 0.5f : baseRgb[2];
        float lum = 0.299f * r + 0.587f * g + 0.114f * b;
        scratchRgb[0] = RamblerWaveformPrimitives.clamp(lum + (r - lum) * k, 0f, 1f);
        scratchRgb[1] = RamblerWaveformPrimitives.clamp(lum + (g - lum) * k, 0f, 1f);
        scratchRgb[2] = RamblerWaveformPrimitives.clamp(lum + (b - lum) * k, 0f, 1f);
        if (!isDark) for (int c = 0; c < 3; c++) scratchRgb[c] += (1f - scratchRgb[c]) * 0.12f;
        int lobeRgb = packRgb(scratchRgb[0], scratchRgb[1], scratchRgb[2]);
        float peak = (isDark ? 0.30f : 0.18f) * 0.55f * Math.min(1.8f, glowScale) * effectiveOpacity;
        float cyPx = bounds.top + bounds.height() * 0.5f, baseR = Math.max(heightDp * 0.58f, 22f + 22f * lobeG) * density;
        for (int i = 0; i < LOBE_ALPHA.length; i++) {
            float radius = baseR * LOBE_RADIUS[i], leftA = Math.min(0.65f, lobeG * peak) * LOBE_ALPHA[i];
            RamblerWaveformPrimitives.drawFillCircle(canvas, glowPaint, bounds.left + (leadingInsetDp + 24f) * density, cyPx, radius, lobeRgb, leftA, 1f);
            if (widthDp > 90f) RamblerWaveformPrimitives.drawFillCircle(canvas, glowPaint, bounds.right - (trailingInsetDp + 24f) * density, cyPx, radius, lobeRgb, leftA * 0.92f, 1f);
        }
    }

    static int clipBottomRoundedCorners(Canvas canvas, Rect bounds, float cornerRadiusPx, Path clipPath, RectF clipRect, float[] clipRadii) {
        int saveCount = canvas.save();
        clipPath.rewind(); clipRect.set(bounds.left, bounds.top, bounds.right, bounds.bottom);
        for (int i = 0; i < 4; i++) { clipRadii[i] = 0f; clipRadii[i + 4] = cornerRadiusPx; }
        clipPath.addRoundRect(clipRect, clipRadii, Path.Direction.CW); canvas.clipPath(clipPath);
        return saveCount;
    }

    private float resolveFramePalette(boolean isDark, int themeAccent, RamblerWaveformSettings.SettingsSnapshot settings, float cool, float fail) {
        float la = resolveSlotColors(settings.getListeningColorValue(), isDark, themeAccent, false, listenBase, listenCore, hsvScratch);
        float pa = resolveSlotColors(settings.getProcessingColorValue(), isDark, themeAccent, true, processBase, processCore, hsvScratch);
        int darkIdx = isDark ? 0 : 1;
        for (int c = 0; c < 3; c++) {
            float b = listenBase[c] + (processBase[c] - listenBase[c]) * cool, cr = listenCore[c] + (processCore[c] - listenCore[c]) * cool;
            frameBase[c] = b + (BASE_LUT[darkIdx][2][c] - b) * fail;
            frameCore[c] = cr + (CORE_LUT[darkIdx][2][c] - cr) * fail;
        }
        return la + (pa - la) * cool;
    }

    static float resolveSlotColors(String colorSpec, boolean isDark, int themeAccent, boolean isProc, float[] outBase, float[] outCore) {
        return resolveSlotColors(colorSpec, isDark, themeAccent, isProc, outBase, outCore, null);
    }

    static float resolveSlotColors(String colorSpec, boolean isDark, int themeAccent, boolean isProc, float[] outBase, float[] outCore, float[] hsvScratch) {
        if (RamblerWaveformSettings.isHexDefault(colorSpec)) {
            int d = isDark ? 0 : 1, slot = isProc ? 1 : 0;
            System.arraycopy(BASE_LUT[d][slot], 0, outBase, 0, 3);
            System.arraycopy(CORE_LUT[d][slot], 0, outCore, 0, 3);
            return 1f;
        }
        String brandId = RamblerWaveformSettings.brandIdForColor(colorSpec);
        if (brandId != null) {
            RamblerWaveformPrimitives.BrandSpec spec = RamblerWaveformPrimitives.brandSpecOrGemini(brandId);
            RamblerWaveformPrimitives.unpackRgb24(isDark ? (isProc ? spec.darkProc : spec.darkBase) : spec.lightBase, outBase);
            RamblerWaveformPrimitives.unpackRgb24(isDark ? spec.darkCore : spec.lightCore, outCore);
            return 1f;
        }
        int fallback = isProc ? 0xFF7FA6E8 : 0xFFDBD4C4, argb;
        if (RamblerWaveformSettings.isThemeAuto(colorSpec)) {
            argb = themeAccent != 0 ? themeAccent : fallback;
            if (isProc) {
                float[] hsv = hsvScratch != null ? hsvScratch : new float[3];
                Color.colorToHSV(argb, hsv);
                hsv[0] = (hsv[0] + 32f) % 360f; hsv[1] = RamblerWaveformPrimitives.clamp(hsv[1] * 0.92f, 0.18f, 1f);
                argb = Color.HSVToColor(Color.alpha(argb), hsv);
            }
        } else {
            Integer parsed = RamblerWaveformSettings.tryParseArgb(colorSpec);
            argb = parsed != null ? parsed : fallback;
        }
        float r = Color.red(argb) / 255f, g = Color.green(argb) / 255f, b = Color.blue(argb) / 255f;
        outBase[0] = r; outBase[1] = g; outBase[2] = b; derivePhosphorCore(r, g, b, isDark, outCore);
        return RamblerWaveformPrimitives.clamp(Color.alpha(argb) / 255f, 0.15f, 1f);
    }

    static void derivePhosphorCore(float r, float g, float b, boolean isDark, float[] outCore) {
        outCore[0] = RamblerWaveformPrimitives.clamp(isDark ? (r + (1f - r) * 0.55f) : (r * 0.65f), 0f, 1f);
        outCore[1] = RamblerWaveformPrimitives.clamp(isDark ? (g + (1f - g) * 0.55f) : (g * 0.65f), 0f, 1f);
        outCore[2] = RamblerWaveformPrimitives.clamp(isDark ? (b + (1f - b) * 0.55f) : (b * 0.65f), 0f, 1f);
    }

    private static float edgeMask(float px, float py, float halfW, float halfH, float radius, boolean iosHalo) {
        float qx = Math.abs(px) - halfW + radius, qy = Math.abs(py) - halfH + radius;
        float ox = Math.max(qx, 0f), oy = Math.max(qy, 0f);
        float cap = -((float) Math.sqrt(ox * ox + oy * oy) + Math.min(Math.max(qx, qy), 0f) - radius);
        return iosHalo ? HexDotScopeSimulation.smoothstep(2.0f, 6.2f, cap) : HexDotScopeSimulation.smoothstep(1.4f, 4.6f, cap);
    }

    static float scopeWindow(float px, float py, float halfW, float halfH, float radius, float leadingInset, float trailingInset, float fade) {
        if (fade <= 0.01f) return 1f;
        float xFromLeft = px + halfW, xFromRight = halfW * 2f - xFromLeft, dy = Math.max(Math.abs(py) - (halfH - radius), 0f);
        float rimInset = radius - (float) Math.sqrt(Math.max(radius * radius - dy * dy, 0f));
        float sL = HexDotScopeSimulation.smoothstep(leadingInset + rimInset, leadingInset + rimInset + fade, xFromLeft);
        float sR = HexDotScopeSimulation.smoothstep(trailingInset + rimInset, trailingInset + rimInset + fade, xFromRight);
        return Math.min(leadingInset > 0.5f ? sL : (1f + (sL - 1f) * 0.72f), trailingInset > 0.5f ? sR : (1f + (sR - 1f) * 0.72f));
    }

    static int packRgb(float r, float g, float b) {
        return (Math.round(255f * RamblerWaveformPrimitives.clamp(r, 0f, 1f)) << 16)
                | (Math.round(255f * RamblerWaveformPrimitives.clamp(g, 0f, 1f)) << 8)
                | Math.round(255f * RamblerWaveformPrimitives.clamp(b, 0f, 1f));
    }
}
