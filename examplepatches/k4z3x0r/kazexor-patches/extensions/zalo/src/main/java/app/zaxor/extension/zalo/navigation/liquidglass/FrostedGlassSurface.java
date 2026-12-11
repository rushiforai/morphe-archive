/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.navigation.liquidglass;

import android.annotation.TargetApi;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Path;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;

import app.zaxor.aurora.AuroraGraphics;

/**
 * Clean-room API 31+ hardware frosted glass surface for KazeXor's Zalo navigation & chat chrome.
 */
@TargetApi(Build.VERSION_CODES.S)
final class FrostedGlassSurface {

    private final RenderNode surfaceNode = new RenderNode("KazeXorFrostedSurface");
    private final PrismBackdropSampler sampler = new PrismBackdropSampler();
    private final int[] glassCoords = new int[2];
    private final int[] sourceCoords = new int[2];

    private float cachedBlur = -1f;
    private float cachedVibrancy = -1f;
    private boolean effectConfigured;

    boolean renderFrosted(Canvas canvas, LiquidGlassView host, float blurPx, float vibrancyPct, Path shapePath) {
        if (canvas == null || !canvas.isHardwareAccelerated()) {
            return false;
        }
        float effectiveBlur = (blurPx > 0.05f && !AuroraGraphics.isGpuBlurOperational()) ? 0f : blurPx;
        View source = host.resolveBackdropView();
        int width = host.getWidth();
        int height = host.getHeight();
        if (source == null || width <= 0 || height <= 0) {
            return false;
        }

        if (!effectConfigured || Math.abs(effectiveBlur - cachedBlur) > 0.01f || Math.abs(vibrancyPct - cachedVibrancy) > 0.01f) {
            surfaceNode.setRenderEffect(createBlurVibrancyChain(effectiveBlur, vibrancyPct));
            cachedBlur = effectiveBlur;
            cachedVibrancy = vibrancyPct;
            effectConfigured = true;
        }

        host.getLocationOnScreen(glassCoords);
        source.getLocationOnScreen(sourceCoords);
        float dx = glassCoords[0] - sourceCoords[0];
        int rawOffsetY = glassCoords[1] - sourceCoords[1];
        boolean shouldSample = host.shouldCaptureBackdrop(rawOffsetY);
        float dy = host.computeClampedBackdropY(rawOffsetY);

        surfaceNode.setPosition(0, 0, width, height);
        Canvas rec = surfaceNode.beginRecording(width, height);
        try {
            int baseColor = host.getBackdropFillColor();
            if (baseColor != 0) {
                rec.drawColor(baseColor);
            }
            if (shouldSample) {
                rec.translate(-dx, -dy);
                host.setSamplingInProgress(true);
                try {
                    sampler.captureScene(rec, source, host);
                } finally {
                    host.setSamplingInProgress(false);
                }
            }
        } finally {
            surfaceNode.endRecording();
        }

        int checkpoint = canvas.save();
        try {
            canvas.clipPath(shapePath);
            canvas.drawRenderNode(surfaceNode);
        } finally {
            canvas.restoreToCount(checkpoint);
        }
        return true;
    }

    private static RenderEffect createBlurVibrancyChain(float blurPx, float vibrancyPct) {
        RenderEffect blur = blurPx > 0.05f
            ? RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
            : null;
        if (Math.abs(vibrancyPct - 100f) > 0.5f) {
            ColorMatrix cm = new ColorMatrix();
            cm.setSaturation(Math.max(0f, vibrancyPct / 100f));
            RenderEffect sat = RenderEffect.createColorFilterEffect(new ColorMatrixColorFilter(cm));
            return blur != null ? RenderEffect.createChainEffect(sat, blur) : sat;
        }
        return blur;
    }

    void dispose() {
        surfaceNode.discardDisplayList();
        effectConfigured = false;
    }
}
