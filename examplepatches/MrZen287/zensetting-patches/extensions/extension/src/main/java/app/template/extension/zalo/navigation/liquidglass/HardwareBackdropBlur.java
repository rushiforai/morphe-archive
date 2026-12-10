/*
 * Derived from Liquid-Glass-Android (https://github.com/QWEA0/Liquid-Glass-Android): ported from
 * Kotlin to Java and reduced to the GPU path for the Zalo liquid glass navigation bar.
 *
 * MIT License
 *
 * Copyright (c) 2025-2026 pandadog
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package app.template.extension.zalo.navigation.liquidglass;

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

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.buglog.ZenLog;

/**
 * API 31+ GPU backdrop: records the backdrop source into a {@link RenderNode} (skipping the glass)
 * with a blur and saturation {@link RenderEffect}, then draws that node clipped to the glass shape.
 * No bitmaps, no CPU pixel work, and the backdrop stays live while it scrolls.
 *
 * <p>Dropped from the original: the API 33 chromatic-aberration shader (it needs the CPU-generated
 * displacement maps) and the API 36 vibrancy colour filter. On API 33+ {@link GlassLensRenderer}
 * is used instead.
 */
@TargetApi(Build.VERSION_CODES.S)
final class HardwareBackdropBlur {
    private final RenderNode renderNode = new RenderNode("LiquidGlassBackdrop");
    private final BackdropCapture backdropCapture = new BackdropCapture();
    private final int[] location = new int[2];
    private final int[] parentLocation = new int[2];

    private float lastBlurRadius = Float.NaN;
    private float lastSaturation = Float.NaN;
    private boolean effectBuilt;

    /**
     * Draws the processed backdrop. Returns false when it could not (software canvas, no source,
     * zero size), so the caller can fall back.
     */
    boolean draw(Canvas canvas, LiquidGlassView glass, float blurRadius, float saturation, Path clipPath) {
        if (!canvas.isHardwareAccelerated() || BackdropCapture.isCapturing()) return false;
        View source = glass.backdropView();
        int width = glass.getWidth();
        int height = glass.getHeight();
        if (source == null || !glass.isAttachedToWindow() || !source.isAttachedToWindow()
                || width <= 0 || height <= 0) return false;

        if (!effectBuilt || blurRadius != lastBlurRadius || saturation != lastSaturation) {
            renderNode.setRenderEffect(buildEffect(blurRadius, saturation));
            lastBlurRadius = blurRadius;
            lastSaturation = saturation;
            effectBuilt = true;
        }

        glass.getLocationOnScreen(location);
        source.getLocationOnScreen(parentLocation);
        float offsetX = location[0] - parentLocation[0];
        float offsetY = location[1] - parentLocation[1];

        renderNode.setPosition(0, 0, width, height);
        boolean captured;
        try {
            Canvas recording = renderNode.beginRecording(width, height);
            try {
                if (glass.backdropBaseColor() != 0) recording.drawColor(glass.backdropBaseColor());
                recording.translate(-offsetX, -offsetY);
                glass.setCapturingBackdrop(true);
                try {
                    captured = backdropCapture.draw(recording, source, glass);
                } finally {
                    glass.setCapturingBackdrop(false);
                }
            } finally {
                renderNode.endRecording();
            }
        } catch (IllegalStateException failure) {
            ZenLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, "HardwareBackdropBlur",
                "backdrop capture failed, using fallback", failure);
            return false;
        }
        if (!captured) return false;

        int save = canvas.save();
        canvas.clipPath(clipPath);
        canvas.drawRenderNode(renderNode);
        canvas.restoreToCount(save);
        return true;
    }

    /** Blur first (inner), then saturation. */
    private static RenderEffect buildEffect(float blurRadius, float saturation) {
        RenderEffect effect = blurRadius > 0f
            ? RenderEffect.createBlurEffect(blurRadius, blurRadius, Shader.TileMode.CLAMP) : null;
        if (saturation != 100f) {
            ColorMatrix matrix = new ColorMatrix();
            matrix.setSaturation(saturation / 100f);
            RenderEffect saturate = RenderEffect.createColorFilterEffect(new ColorMatrixColorFilter(matrix));
            effect = effect != null ? RenderEffect.createChainEffect(saturate, effect) : saturate;
        }
        return effect;
    }

    void release() {
        renderNode.discardDisplayList();
        effectBuilt = false;
    }
}
