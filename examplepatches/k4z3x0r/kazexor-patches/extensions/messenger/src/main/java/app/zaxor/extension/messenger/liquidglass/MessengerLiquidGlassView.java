/*
 * Derived from Liquid-Glass-Android (https://github.com/QWEA0/Liquid-Glass-Android)
 *
 * MIT License
 *
 * Copyright (c) 2025-2026 pandadog
 * Modified by https://github.com/k4z3x0r/kazexor-patches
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
// extensions/messenger/src/main/java/app/zaxor/extension/messenger/liquidglass/MessengerLiquidGlassView.java
// Java / Android API 26+ / Independent KazeXor Aurora Glass Surface (RenderNode + RenderEffect API 31+, frosted fallback API 26-30)

package app.zaxor.extension.messenger.liquidglass;

import android.animation.ValueAnimator;
import android.annotation.TargetApi;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.List;

import app.zaxor.aurora.AuroraGraphics;

/**
 * KazeXor Aurora Glass container for Messenger floating docks and chat bars.
 *
 * <p>Uses standard Android {@link RenderNode} + {@link RenderEffect} GPU blur on API 31+
 * (guarded via {@link AuroraGraphics#isGpuBlurOperational()}) and a multi-stop translucent
 * frosted surface with specular rim on API 26–30. Zero third-party shader dependencies.
 */
public class MessengerLiquidGlassView extends FrameLayout {

    private View backdropSource;
    private boolean recordingBackdrop;
    private boolean dynamicBackground;
    private boolean sampleBelowSource;
    private boolean sampleNearestSourceEdge;
    private boolean blurOnly;
    private boolean pressEffect = true;
    private boolean lensHairline = true;
    private boolean observerConsumedTouch;

    private float cornerRadius = 999f;
    private float blurRadiusPx;
    private float saturationPct = 160f;
    private float specularStrength = 1f;
    private int glassTint = 0x48181D27;
    private int flatTint = 0xE6181D27;
    private int hairlineColor = 0x55FFFFFF;
    private int backdropBaseColor = Color.TRANSPARENT;

    private float pressProgress;
    private ValueAnimator pressAnimator;
    private final List<OnTouchListener> touchObservers = new ArrayList<>(2);

    private final Path clipPath = new Path();
    private final RectF boundsRect = new RectF();
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final GradientDrawable shapeOutlineDrawable = new GradientDrawable();
    private int cachedSheenW = -1;
    private int cachedSheenH = -1;

    private Object gpuBlurNode; // Api31BlurPipeline instance on API 31+

    private volatile long lastDirtyInvalidateMs;
    private final ViewTreeObserver.OnPreDrawListener dirtyTracker = () -> {
        if (recordingBackdrop) return true;
        long now = android.os.SystemClock.uptimeMillis();
        if (now - lastDirtyInvalidateMs < 16L) return true;
        View src = resolveBackdropSource();
        if (dynamicBackground && getVisibility() == VISIBLE && src != null && src.isDirty()) {
            lastDirtyInvalidateMs = now;
            invalidate();
        }
        return true;
    };
    private ViewTreeObserver attachedObserver;

    public MessengerLiquidGlassView(Context context) {
        super(context);
        setWillNotDraw(false);
        float density = context.getResources().getDisplayMetrics().density;
        blurRadiusPx = 8f * density;
        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setStrokeWidth(Math.max(1f, density * 0.85f));
        shapeOutlineDrawable.setColor(Color.TRANSPARENT);
        setBackground(shapeOutlineDrawable);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), resolveCornerRadius());
            }
        });
        setClipToOutline(true);
    }

    /** Pure clamping helper for backdrop Y offset (verified by unit tests). */
    public static float computeBackdropOffsetY(
            float rawOffsetY,
            boolean sampleNearestEdge,
            boolean sampleBelow,
            int sourceHeight,
            int glassHeight
    ) {
        if (sampleNearestEdge && sourceHeight > 0) {
            float maxOffset = Math.max(0f, sourceHeight - glassHeight);
            return Math.max(0f, Math.min(rawOffsetY, maxOffset));
        }
        if (sampleBelow) {
            return Math.max(0f, rawOffsetY);
        }
        return rawOffsetY;
    }

    public void setBackdropSource(View source) {
        if (source == this || isChildOfSelf(source)) return;
        backdropSource = source;
        invalidate();
    }

    public void setCornerRadius(float radius) {
        cornerRadius = Math.max(0f, radius);
        shapeOutlineDrawable.setCornerRadius(resolveCornerRadius());
        rebuildClipPath();
        invalidateOutline();
        invalidate();
    }

    public void setSampleBelowSource(boolean enabled) {
        sampleBelowSource = enabled;
        invalidate();
    }

    public void setSampleNearestSourceEdge(boolean enabled) {
        sampleNearestSourceEdge = enabled;
        invalidate();
    }

    public void setBlurOnly(boolean enabled) {
        blurOnly = enabled;
        invalidate();
    }

    public void setDynamicBackground(boolean enabled) {
        dynamicBackground = enabled;
        if (enabled) invalidate();
    }

    public void setPressEffect(boolean enabled) {
        pressEffect = enabled;
        if (!enabled && pressProgress > 0f) {
            animatePress(false);
        }
    }

    public void setLens(float bevelPx, float refractPx, float falloff, float dispersionValue) {
        invalidate();
    }

    public void setAdaptiveLens(boolean enabled) {
        invalidate();
    }

    public void setLensHairline(boolean enabled) {
        lensHairline = enabled;
        invalidate();
    }

    public void setSaturation(float value) {
        saturationPct = Math.max(0f, value);
        invalidate();
    }

    public void setSpecular(float strength) {
        specularStrength = Math.max(0f, strength);
        cachedSheenW = -1;
        invalidate();
    }

    public void setBlurRadius(float radiusPx) {
        blurRadiusPx = Math.max(0f, radiusPx);
        invalidate();
    }

    public void setTints(int glass, int flat, int hairline) {
        glassTint = glass;
        flatTint = flat;
        hairlineColor = hairline;
        invalidate();
    }

    public void setBackdropBaseColor(int color) {
        backdropBaseColor = color;
        invalidate();
    }

    public void addTouchObserver(OnTouchListener observer) {
        if (observer != null && !touchObservers.contains(observer)) {
            touchObservers.add(observer);
        }
    }

    private View resolveBackdropSource() {
        if (backdropSource != null) return backdropSource;
        ViewParent p = getParent();
        return p instanceof View ? (View) p : null;
    }

    private boolean isChildOfSelf(View candidate) {
        if (candidate == null) return false;
        ViewParent p = candidate.getParent();
        while (p != null) {
            if (p == this) return true;
            p = p.getParent();
        }
        return false;
    }

    private float resolveCornerRadius() {
        int w = getWidth();
        int h = getHeight();
        return (w > 0 && h > 0) ? Math.min(cornerRadius, Math.min(w, h) * 0.5f) : cornerRadius;
    }

    private void rebuildClipPath() {
        clipPath.reset();
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        boundsRect.set(0f, 0f, w, h);
        float r = resolveCornerRadius();
        clipPath.addRoundRect(boundsRect, r, r, Path.Direction.CW);
    }

    @Override
    public void draw(Canvas canvas) {
        if (recordingBackdrop) return;
        super.draw(canvas);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        shapeOutlineDrawable.setCornerRadius(resolveCornerRadius());
        rebuildClipPath();
        invalidateOutline();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        boolean drewLiveBlur = false;
        if (Build.VERSION.SDK_INT >= 31 && canvas.isHardwareAccelerated() && AuroraGraphics.isGpuBlurOperational()) {
            drewLiveBlur = renderGpuBlurApi31(canvas, w, h);
        }

        int tint = drewLiveBlur ? glassTint : flatTint;
        if (Color.alpha(tint) > 0) {
            fillPaint.setColor(tint);
            canvas.drawPath(clipPath, fillPaint);
        }
        if (pressProgress > 0.01f) {
            int pressAlpha = Math.min(36, Math.round(pressProgress * 28f));
            fillPaint.setColor(Color.argb(pressAlpha, 255, 255, 255));
            canvas.drawPath(clipPath, fillPaint);
        }
        drawSpecularGradient(canvas, w, h);
        if (lensHairline && Color.alpha(hairlineColor) > 0) {
            float halfStroke = rimPaint.getStrokeWidth() * 0.5f;
            boundsRect.set(halfStroke, halfStroke, w - halfStroke, h - halfStroke);
            float r = Math.max(0f, resolveCornerRadius() - halfStroke);
            rimPaint.setColor(hairlineColor);
            canvas.drawRoundRect(boundsRect, r, r, rimPaint);
        }
    }

    private void drawSpecularGradient(Canvas canvas, int w, int h) {
        if (specularStrength <= 0f) return;
        if (w != cachedSheenW || h != cachedSheenH) {
            cachedSheenW = w;
            cachedSheenH = h;
            int topA = Math.min(64, Math.round(38f * specularStrength));
            int midA = Math.min(20, Math.round(6f * specularStrength));
            int botA = Math.min(32, Math.round(16f * specularStrength));
            sheenPaint.setShader(new LinearGradient(
                    0f, 0f, 0f, h,
                    new int[]{Color.argb(topA, 255, 255, 255), Color.argb(midA, 255, 255, 255), Color.argb(botA, 255, 255, 255)},
                    new float[]{0f, 0.48f, 1f},
                    Shader.TileMode.CLAMP));
        }
        canvas.drawPath(clipPath, sheenPaint);
    }

    private boolean renderGpuBlurApi31(Canvas targetCanvas, int w, int h) {
        View src = resolveBackdropSource();
        if (src == null || src.getWidth() <= 0 || src.getHeight() <= 0) return false;
        if (gpuBlurNode == null) {
            gpuBlurNode = new Api31BlurPipeline();
        }
        return ((Api31BlurPipeline) gpuBlurNode).draw(targetCanvas, this, src, w, h);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            observerConsumedTouch = false;
        }
        boolean captured = false;
        for (int i = 0; i < touchObservers.size(); i++) {
            if (touchObservers.get(i).onTouch(this, event)) {
                captured = true;
            }
        }
        if (captured && !observerConsumedTouch) {
            observerConsumedTouch = true;
            MotionEvent cancel = MotionEvent.obtain(event);
            cancel.setAction(MotionEvent.ACTION_CANCEL);
            super.dispatchTouchEvent(cancel);
            cancel.recycle();
        }
        if (pressEffect && isEnabled()) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                animatePress(true);
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                animatePress(false);
            }
        }
        return observerConsumedTouch || super.dispatchTouchEvent(event);
    }

    private void animatePress(boolean down) {
        if (pressAnimator != null) pressAnimator.cancel();
        pressAnimator = ValueAnimator.ofFloat(pressProgress, down ? 1f : 0f);
        pressAnimator.setDuration(down ? 140L : 240L);
        pressAnimator.setInterpolator(new DecelerateInterpolator());
        pressAnimator.addUpdateListener(anim -> {
            pressProgress = (Float) anim.getAnimatedValue();
            invalidate();
        });
        pressAnimator.start();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ViewTreeObserver vto = getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            vto.addOnPreDrawListener(dirtyTracker);
            attachedObserver = vto;
        }
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (attachedObserver != null && attachedObserver.isAlive()) {
            attachedObserver.removeOnPreDrawListener(dirtyTracker);
        }
        attachedObserver = null;
        if (pressAnimator != null) {
            pressAnimator.cancel();
            pressAnimator = null;
        }
        pressProgress = 0f;
        if (Build.VERSION.SDK_INT >= 31 && gpuBlurNode != null) {
            ((Api31BlurPipeline) gpuBlurNode).release();
            gpuBlurNode = null;
        }
    }

    @TargetApi(31)
    private static final class Api31BlurPipeline {
        private final RenderNode node = new RenderNode("KazeXorAuroraGlass");
        private final int[] selfLoc = new int[2];
        private final int[] srcLoc = new int[2];
        private float cachedRadius = -1f;
        private float cachedSat = -1f;

        boolean draw(Canvas canvas, MessengerLiquidGlassView glass, View src, int w, int h) {
            float radius = Math.max(1f, Math.min(glass.blurRadiusPx, 36f));
            if (Math.abs(radius - cachedRadius) > 0.25f || Math.abs(glass.saturationPct - cachedSat) > 1f) {
                RenderEffect blur = RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP);
                float sat = Math.max(0.5f, Math.min(glass.saturationPct / 100f, 2.2f));
                if (Math.abs(sat - 1f) > 0.05f) {
                    ColorMatrix cm = new ColorMatrix();
                    cm.setSaturation(sat);
                    blur = RenderEffect.createChainEffect(
                            RenderEffect.createColorFilterEffect(new ColorMatrixColorFilter(cm)),
                            blur);
                }
                node.setRenderEffect(blur);
                cachedRadius = radius;
                cachedSat = glass.saturationPct;
            }
            node.setPosition(0, 0, w, h);

            glass.getLocationInWindow(selfLoc);
            src.getLocationInWindow(srcLoc);
            float dx = selfLoc[0] - srcLoc[0];
            float rawDy = selfLoc[1] - srcLoc[1];
            float dy = computeBackdropOffsetY(
                    rawDy, glass.sampleNearestSourceEdge, glass.sampleBelowSource, src.getHeight(), h);

            glass.recordingBackdrop = true;
            try {
                Canvas rec = node.beginRecording(w, h);
                try {
                    if (Color.alpha(glass.backdropBaseColor) > 0) {
                        rec.drawColor(glass.backdropBaseColor);
                    }
                    rec.translate(-dx, -dy);
                    drawBackdropExcludingGlass(src, rec, glass);
                } finally {
                    node.endRecording();
                }
            } catch (Throwable ignored) {
                return false;
            } finally {
                glass.recordingBackdrop = false;
            }

            int save = canvas.save();
            canvas.clipPath(glass.clipPath);
            canvas.drawRenderNode(node);
            canvas.restoreToCount(save);
            return true;
        }

        private static void collectAndSuppressNestedGlass(
                ViewGroup vg, MessengerLiquidGlassView self, List<MessengerLiquidGlassView> suppressed, int depth) {
            if (depth > 12) return;
            int n = vg.getChildCount();
            for (int i = 0; i < n; i++) {
                View c = vg.getChildAt(i);
                if (c instanceof MessengerLiquidGlassView) {
                    MessengerLiquidGlassView g = (MessengerLiquidGlassView) c;
                    if (g != self && !g.recordingBackdrop) {
                        g.recordingBackdrop = true;
                        suppressed.add(g);
                    }
                } else if (c instanceof ViewGroup) {
                    collectAndSuppressNestedGlass((ViewGroup) c, self, suppressed, depth + 1);
                }
            }
        }

        private static void drawBackdropExcludingGlass(View src, Canvas rec, MessengerLiquidGlassView self) {
            if (!(src instanceof ViewGroup)) {
                src.draw(rec);
                return;
            }
            List<MessengerLiquidGlassView> suppressed = new ArrayList<>(4);
            collectAndSuppressNestedGlass((ViewGroup) src, self, suppressed, 0);
            try {
                src.draw(rec);
            } finally {
                for (int i = 0; i < suppressed.size(); i++) {
                    suppressed.get(i).recordingBackdrop = false;
                }
            }
        }

        void release() {
            node.discardDisplayList();
        }
    }
}
