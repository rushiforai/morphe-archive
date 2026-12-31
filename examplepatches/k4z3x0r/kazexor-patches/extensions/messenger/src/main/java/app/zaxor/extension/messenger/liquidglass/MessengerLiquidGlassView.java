/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/messenger/src/main/java/app/zaxor/extension/messenger/liquidglass/MessengerLiquidGlassView.java
// Independent KazeXor GPU RenderNode + RenderEffect (API 31+) & fallback surface container for Messenger.

package app.zaxor.extension.messenger.liquidglass;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RecordingCanvas;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.os.Build;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;

/**
 * KazeXor independent frosted glass container for Messenger floating docks and chat bars.
 * Uses Android {@link RenderNode} + {@link RenderEffect} on API 31+ with a translucent fallback on older APIs.
 */
public class MessengerLiquidGlassView extends FrameLayout {

    private final Paint tintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clipPath = new Path();

    private WeakReference<View> backdropRef = new WeakReference<>(null);
    private boolean dynamicBackground;
    private boolean sampleBelowSource;
    private boolean sampleNearestSourceEdge;
    private boolean blurOnly;
    private boolean pressEffect = true;
    private boolean lensHairline = true;
    private boolean observerAttached;

    private float cornerRadius = 999f;
    private float blurRadiusPx = 0f;
    private float saturationPct = 160f;
    private float specularIntensity = 1f;
    private int glassTint = 0x22FFFFFF;
    private int flatTint = 0x88141A24;
    private int hairlineColor = 0x48FFFFFF;
    private int backdropBaseColor = 0xFF0E1117;

    private RenderNode backdropNode;
    private boolean insideBackdropCapture;

    private final ViewTreeObserver.OnPreDrawListener preDrawInvalidator = () -> {
        if (dynamicBackground && isShown() && !insideBackdropCapture) {
            invalidate();
        }
        return true;
    };

    public MessengerLiquidGlassView(Context context) {
        this(context, null);
    }

    public MessengerLiquidGlassView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public MessengerLiquidGlassView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setWillNotDraw(false);
        setClipToOutline(true);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                int w = view.getWidth();
                int h = view.getHeight();
                if (w > 0 && h > 0) {
                    float r = Math.min(cornerRadius, Math.min(w, h) * 0.5f);
                    outline.setRoundRect(0, 0, w, h, Math.max(0f, r));
                }
            }
        });
        rimPaint.setStyle(Paint.Style.STROKE);
    }

    /** Pure clamping helper for backdrop Y offset (verified by unit tests). */
    public static float computeBackdropOffsetY(
            float rawOffsetY,
            boolean sampleNearestEdge,
            boolean sampleBelow,
            int sourceHeight,
            int glassHeight
    ) {
        if (sampleBelow) {
            return Math.max(0f, rawOffsetY);
        }
        if (sampleNearestEdge && sourceHeight > 0 && glassHeight > 0) {
            float maxOffset = Math.max(0f, sourceHeight - glassHeight);
            return Math.max(0f, Math.min(rawOffsetY, maxOffset));
        }
        return rawOffsetY;
    }

    public void setBackdropSource(View source) {
        backdropRef = new WeakReference<>(source);
        invalidate();
    }

    public void setDynamicBackground(boolean dynamic) {
        this.dynamicBackground = dynamic;
        syncPreDrawObserver();
    }

    public void setSampleBelowSource(boolean sampleBelow) {
        this.sampleBelowSource = sampleBelow;
        invalidate();
    }

    public void setSampleNearestSourceEdge(boolean sampleNearest) {
        this.sampleNearestSourceEdge = sampleNearest;
        invalidate();
    }

    public void setCornerRadius(float radiusPx) {
        this.cornerRadius = Math.max(0f, radiusPx);
        invalidateOutline();
        invalidate();
    }

    public void setBlurOnly(boolean blurOnly) {
        this.blurOnly = blurOnly;
        invalidate();
    }

    public void setAdaptiveLens(boolean adaptive) {
        // Reserved for future optical profile tuning; no-op in baseline renderer.
    }

    public void setPressEffect(boolean enabled) {
        this.pressEffect = enabled;
    }

    public void setBlurRadius(float radiusPx) {
        this.blurRadiusPx = Math.max(0f, radiusPx);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            backdropNode = null;
        }
        invalidate();
    }

    public void setLens(float bevelPx, float refractPx, float falloff, float dispersion) {
        invalidate();
    }

    public void setSaturation(float pct) {
        this.saturationPct = Math.max(0f, pct);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            backdropNode = null;
        }
        invalidate();
    }

    public void setSpecular(float intensity) {
        this.specularIntensity = Math.max(0f, Math.min(1f, intensity));
        invalidate();
    }

    public void setTints(int glassTint, int flatTint, int hairlineColor) {
        this.glassTint = glassTint;
        this.flatTint = flatTint;
        this.hairlineColor = hairlineColor;
        invalidate();
    }

    public void setBackdropBaseColor(int baseColor) {
        this.backdropBaseColor = baseColor;
        invalidate();
    }

    public void setLensHairline(boolean enabled) {
        this.lensHairline = enabled;
        invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        syncPreDrawObserver();
    }

    @Override
    protected void onDetachedFromWindow() {
        detachPreDrawObserver();
        backdropNode = null;
        super.onDetachedFromWindow();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (pressEffect && event != null) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                animate().scaleX(0.985f).scaleY(0.985f).setDuration(90L).start();
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                animate().scaleX(1f).scaleY(1f).setDuration(140L).start();
            }
        }
        return super.onTouchEvent(event);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        float r = Math.min(cornerRadius, Math.min(w, h) * 0.5f);
        clipPath.reset();
        clipPath.addRoundRect(0f, 0f, w, h, r, r, Path.Direction.CW);

        int save = canvas.save();
        canvas.clipPath(clipPath);

        boolean gpuRendered = false;
        View source = backdropRef.get();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && source != null
                && source.getWidth() > 0
                && source.getHeight() > 0
                && canvas.isHardwareAccelerated()
                && !insideBackdropCapture) {
            gpuRendered = drawApi31Backdrop(canvas, source, w, h);
        }

        tintPaint.setColor(gpuRendered ? glassTint : flatTint);
        canvas.drawRect(0f, 0f, w, h, tintPaint);

        if (!blurOnly && specularIntensity > 0.01f) {
            int topSheen = Color.argb(Math.round(36 * specularIntensity), 255, 255, 255);
            sheenPaint.setShader(new LinearGradient(
                    0f, 0f, 0f, h * 0.55f,
                    topSheen, 0x00FFFFFF,
                    Shader.TileMode.CLAMP));
            canvas.drawRect(0f, 0f, w, h * 0.55f, sheenPaint);
        }

        if (lensHairline && Color.alpha(hairlineColor) > 0) {
            float stroke = Math.max(1.2f, getResources().getDisplayMetrics().density);
            rimPaint.setStrokeWidth(stroke);
            rimPaint.setColor(hairlineColor);
            float half = stroke * 0.5f;
            canvas.drawRoundRect(half, half, w - half, h - half, r, r, rimPaint);
        }

        canvas.restoreToCount(save);
    }

    private boolean drawApi31Backdrop(Canvas canvas, View source, int w, int h) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false;
        try {
            int[] selfLoc = new int[2];
            int[] srcLoc = new int[2];
            getLocationInWindow(selfLoc);
            source.getLocationInWindow(srcLoc);

            float dx = selfLoc[0] - srcLoc[0];
            float dy = computeBackdropOffsetY(
                    selfLoc[1] - srcLoc[1],
                    sampleNearestSourceEdge,
                    sampleBelowSource,
                    source.getHeight(),
                    h);

            if (backdropNode == null) {
                backdropNode = new RenderNode("KazeXorGlassBackdrop");
                RenderEffect effect = buildOpticalEffect();
                if (effect != null) {
                    backdropNode.setRenderEffect(effect);
                }
            }
            backdropNode.setPosition(0, 0, w, h);

            insideBackdropCapture = true;
            int prevVis = getVisibility();
            setVisibility(INVISIBLE);
            try {
                RecordingCanvas rc = backdropNode.beginRecording(w, h);
                rc.drawColor(backdropBaseColor);
                rc.translate(-dx, -dy);
                source.draw(rc);
                backdropNode.endRecording();
            } finally {
                setVisibility(prevVis);
                insideBackdropCapture = false;
            }
            canvas.drawRenderNode(backdropNode);
            return true;
        } catch (Throwable ignored) {
            insideBackdropCapture = false;
            return false;
        }
    }

    private RenderEffect buildOpticalEffect() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null;
        float radius = Math.max(1f, blurRadiusPx);
        RenderEffect blur = RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP);
        if (Math.abs(saturationPct - 100f) < 1f) {
            return blur;
        }
        ColorMatrix cm = new ColorMatrix();
        cm.setSaturation(saturationPct / 100f);
        RenderEffect sat = RenderEffect.createColorFilterEffect(new ColorMatrixColorFilter(cm));
        return RenderEffect.createChainEffect(sat, blur);
    }

    private void syncPreDrawObserver() {
        ViewTreeObserver vto = getViewTreeObserver();
        if (vto == null || !vto.isAlive()) return;
        if (dynamicBackground && !observerAttached) {
            vto.addOnPreDrawListener(preDrawInvalidator);
            observerAttached = true;
        } else if (!dynamicBackground && observerAttached) {
            vto.removeOnPreDrawListener(preDrawInvalidator);
            observerAttached = false;
        }
    }

    private void detachPreDrawObserver() {
        if (!observerAttached) return;
        ViewTreeObserver vto = getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            vto.removeOnPreDrawListener(preDrawInvalidator);
        }
        observerAttached = false;
    }

    static boolean hasAnyGlassChild(ViewGroup group) {
        if (group == null) return false;
        for (int i = 0; i < group.getChildCount(); i++) {
            if (group.getChildAt(i) instanceof MessengerLiquidGlassView) {
                return true;
            }
        }
        return false;
    }
}
