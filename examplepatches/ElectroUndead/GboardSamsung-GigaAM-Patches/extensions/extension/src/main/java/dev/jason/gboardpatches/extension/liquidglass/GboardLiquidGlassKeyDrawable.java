package dev.jason.gboardpatches.extension.liquidglass;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.view.animation.PathInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;

import dev.jason.gboardpatches.extension.keyeffects.GboardKeyCapEffectDrawable;
import dev.jason.gboardpatches.extension.keyeffects.GboardKeyEffectsSettings;

/**
 * Glass keycap drawable using AGSL RuntimeShader on Android 13+ with gradient fallback on Android 12.
 * Supports action key accent tint, SDF liquid-bridge merging, and Goo spring/lens integration.
 */
public final class GboardLiquidGlassKeyDrawable extends Drawable {
    private static final long KEY_COLOR_EFFECT_DURATION_MS = 460L;
    private final View host;
    private final View softKeyView;
    private final boolean dark;
    private final boolean actionKey;
    private final boolean pillShape;
    private final float dp;

    private final RectF cap = new RectF();
    private final RectF innerEdge = new RectF();
    private final RectF outerEdge = new RectF();
    private final RectF mergeRect = new RectF();

    private final Paint glassPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint specPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lipPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fringePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private int accentColor;
    private float edgeFactor;
    private float tintFactor;
    private float dispersionFactor;
    private float thicknessFactor = 1f;
    private float depthFactor = 1f;
    private boolean lensEnabled;
    private boolean jellyEnabled;
    private boolean hintsOn;
    private boolean denseGrid;
    boolean panel;
    private boolean popupPanel;
    private boolean popupOpacityEnabled = GboardLiquidGlassSettings.DEFAULT_POPUP_OPACITY_ENABLED;
    private int popupOpacityPct = GboardLiquidGlassSettings.DEFAULT_POPUP_OPACITY;
    float panelRadius = -1f;
    boolean round;
    boolean accessPointItem;
    private boolean hasCustomPill;
    private final RectF customPill = new RectF();
    private float customPillRadius = -1f;
    private float customCapLeft = Float.NaN;
    private float customCapRight = Float.NaN;

    private boolean hidden;
    private boolean merged;
    private float mergeRadius;
    private float mergeK;
    private boolean mergeDirty = true;

    private Object runtimeShader;
    private float lastWidth = -1f;
    private float lastHeight = -1f;
    private float lastRadius = -1f;
    private float lastLightX = Float.NaN;
    private float lastLightY = Float.NaN;
    private float lastPress = -1f;
    private float lastTint = -1f;
    private float lastEdge = -1f;
    private float lastDisp = -1f;
    private float lastThickness = -1f;
    private float lastDepth = -1f;
    private boolean paintsDirty = true;

    private boolean pressed;
    private float pressAmount;
    private ValueAnimator animator;

    private boolean keyColorActive;
    private int keyColorMode = GboardKeyEffectsSettings.KEY_COLOR_OFF;
    private int keyColorC1;
    private int keyColorC2;
    private float keyColorAlphaScale = 1f;
    private long keyColorStartMs;
    private long keyColorSeed;
    private final Paint keyColorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path keyColorClipPath = new Path();

    GboardLiquidGlassKeyDrawable(
            View host,
            View softKeyView,
            boolean dark,
            boolean actionKey,
            boolean pillShape,
            int edgePct,
            int tintPct,
            int dispersionPct,
            boolean lensEnabled,
            boolean jellyEnabled) {
        this.host = host;
        this.softKeyView = softKeyView;
        this.dark = dark;
        this.actionKey = actionKey;
        this.pillShape = pillShape;
        this.dp = host.getResources().getDisplayMetrics().density;
        this.rimPaint.setStyle(Paint.Style.STROKE);
        this.rimPaint.setStrokeWidth(dp);
        this.lipPaint.setStyle(Paint.Style.STROKE);
        this.lipPaint.setStrokeWidth(1.4f * dp);
        this.fringePaint.setStyle(Paint.Style.STROKE);
        this.fringePaint.setStrokeWidth(dp);
        this.accentColor = actionKey ? resolveAccentTint(host.getContext(), dark) : 0;
        updateConfig(edgePct, tintPct, dispersionPct, lensEnabled, jellyEnabled);
    }

    void updateFineTune(int thicknessPct, int depthPct) {
        int t = Math.max(0, Math.min(100, thicknessPct));
        int d = Math.max(0, Math.min(100, depthPct));
        float nextThickness = t <= 46 ? 0.30f + (t / 46f) * 0.48f : 0.78f + ((t - 46) / 54f) * 1.07f;
        float nextDepth = d <= 40 ? (d / 40f) * 0.68f : 0.68f + ((d - 40) / 60f) * 1.22f;
        if (Math.abs(this.thicknessFactor - nextThickness) > 0.001f
                || Math.abs(this.depthFactor - nextDepth) > 0.001f) {
            this.thicknessFactor = nextThickness;
            this.depthFactor = nextDepth;
            paintsDirty = true;
            invalidateSelf();
        }
    }

    void updateConfig(
            int edgePct,
            int tintPct,
            int dispersionPct,
            boolean lensEnabled,
            boolean jellyEnabled) {
        float nextEdge = edgePct / 100f;
        float nextTint = tintPct / 100f;
        float nextDisp = dispersionPct / 100f;
        boolean changed = this.edgeFactor != nextEdge
                || this.tintFactor != nextTint
                || this.dispersionFactor != nextDisp
                || this.lensEnabled != lensEnabled
                || this.jellyEnabled != jellyEnabled;
        this.edgeFactor = nextEdge;
        this.tintFactor = nextTint;
        this.dispersionFactor = nextDisp;
        this.lensEnabled = lensEnabled;
        this.jellyEnabled = jellyEnabled;
        if (!jellyEnabled && softKeyView != null) {
            GboardLiquidGlassGoo.restoreTransform(softKeyView);
        }
        if (!lensEnabled && softKeyView != null) {
            GboardLiquidGlassShader.clearPressLens(softKeyView);
        }
        if (changed) {
            paintsDirty = true;
            invalidateSelf();
        }
    }

    void setPanelMode(float panelRadius) {
        if (this.panel && !this.popupPanel && !this.accessPointItem && !this.round
                && Math.abs(this.panelRadius - panelRadius) < 0.25f) {
            return;
        }
        this.panel = true;
        this.popupPanel = false;
        this.accessPointItem = false;
        this.round = false;
        this.panelRadius = panelRadius;
        syncCapFromBounds(getBounds());
        paintsDirty = true;
        invalidateSelf();
    }

    void setPopupPanelMode(float panelRadius) {
        if (this.panel && this.popupPanel && !this.accessPointItem && !this.round
                && Math.abs(this.panelRadius - panelRadius) < 0.25f) {
            return;
        }
        this.panel = true;
        this.popupPanel = true;
        this.accessPointItem = false;
        this.round = false;
        this.panelRadius = panelRadius;
        syncCapFromBounds(getBounds());
        paintsDirty = true;
        invalidateSelf();
    }

    void updatePopupOpacity(boolean enabled, int popupOpacityPct) {
        int clamped = Math.max(GboardLiquidGlassSettings.MIN_PERCENT,
                Math.min(GboardLiquidGlassSettings.MAX_PERCENT, popupOpacityPct));
        if (this.popupOpacityEnabled != enabled || this.popupOpacityPct != clamped) {
            this.popupOpacityEnabled = enabled;
            this.popupOpacityPct = clamped;
            paintsDirty = true;
            invalidateSelf();
        }
    }

    void setAccessPointItemMode(float itemRadius) {
        if (this.accessPointItem && !this.panel && !this.popupPanel && !this.round
                && Math.abs(this.panelRadius - itemRadius) < 0.25f) {
            return;
        }
        this.accessPointItem = true;
        this.panel = false;
        this.popupPanel = false;
        this.round = false;
        this.panelRadius = itemRadius;
        syncCapFromBounds(getBounds());
        paintsDirty = true;
        invalidateSelf();
    }

    void setRoundAccentMode(int accentArgb) {
        if (this.round && !this.panel && !this.popupPanel && !this.accessPointItem
                && this.accentColor == accentArgb) {
            return;
        }
        this.round = true;
        this.panel = false;
        this.popupPanel = false;
        this.accessPointItem = false;
        this.accentColor = accentArgb;
        syncCapFromBounds(getBounds());
        paintsDirty = true;
        invalidateSelf();
    }

    void setCustomPillRect(RectF rect) {
        setCustomPillRect(rect, -1f);
    }

    void setCustomPillRect(RectF rect, float cornerRadiusPx) {
        if (rect == null || rect.isEmpty()) {
            if (hasCustomPill && customPill.isEmpty()) return;
            hasCustomPill = true;
            customPillRadius = -1f;
            customPill.setEmpty();
            cap.setEmpty();
            invalidateSelf();
            return;
        }
        if (hasCustomPill && customPill.equals(rect) && Math.abs(customPillRadius - cornerRadiusPx) < 0.25f) return;
        hasCustomPill = true;
        customPillRadius = cornerRadiusPx;
        customPill.set(rect);
        cap.set(rect);
        paintsDirty = true;
        invalidateSelf();
    }

    void setHintsOn(boolean hintsOn) {
        if (this.hintsOn == hintsOn) return;
        this.hintsOn = hintsOn;
        paintsDirty = true;
        invalidateSelf();
    }

    void setDenseGrid(boolean denseGrid) {
        if (this.denseGrid == denseGrid) return;
        this.denseGrid = denseGrid;
        syncCapFromBounds(getBounds());
        paintsDirty = true;
        invalidateSelf();
    }

    void hide(boolean hide) {
        if (this.hidden == hide) return;
        this.hidden = hide;
        invalidateSelf();
    }

    void merge(RectF neighbour, float dx, float dy, float k, float radiusB) {
        if (neighbour == null || k <= 0.5f) {
            if (!merged) return;
            merged = false;
            mergeK = 0f;
            mergeDirty = true;
            invalidateSelf();
            return;
        }
        mergeRect.set(neighbour);
        mergeRect.offset(dx, dy);
        mergeRadius = radiusB;
        mergeK = k;
        merged = true;
        mergeDirty = true;
        invalidateSelf();
    }

    void setHorizontalCapOverride(float left, float right) {
        boolean sameLeft = Float.isNaN(left) ? Float.isNaN(this.customCapLeft) : Math.abs(left - this.customCapLeft) < 0.5f;
        boolean sameRight = Float.isNaN(right) ? Float.isNaN(this.customCapRight) : Math.abs(right - this.customCapRight) < 0.5f;
        if (sameLeft && sameRight) return;
        this.customCapLeft = left;
        this.customCapRight = right;
        syncCapFromBounds(getBounds());
        invalidateSelf();
    }

    RectF getCapRect() {
        if (cap.isEmpty()) {
            Rect b = getBounds();
            if (b != null && !b.isEmpty()) {
                syncCapFromBounds(b);
            }
        }
        return cap.isEmpty() ? null : new RectF(cap);
    }

    float getCornerRadius() {
        return resolveCornerRadius();
    }

    boolean matches(boolean dark, boolean actionKey, boolean pillShape) {
        return this.dark == dark && this.actionKey == actionKey && this.pillShape == pillShape;
    }

    public void triggerKeyColorEffect(int mode, int c1, int c2, int intensity) {
        if (mode == GboardKeyEffectsSettings.KEY_COLOR_OFF) {
            keyColorActive = false;
            invalidateSelf();
            return;
        }
        keyColorMode = mode;
        keyColorC1 = c1;
        keyColorC2 = c2;
        float themeScale = dark ? 0.88f : 0.68f;
        keyColorAlphaScale = Math.max(0.2f, Math.min(1.0f, (intensity / 100f) * themeScale));
        keyColorStartMs = SystemClock.uptimeMillis();
        keyColorSeed = keyColorStartMs ^ (c1 * 31L);
        keyColorActive = true;
        if (softKeyView != null && softKeyView.isAttachedToWindow()) {
            softKeyView.postInvalidateOnAnimation();
        } else {
            invalidateSelf();
        }
    }

    private void drawKeyColorOverlay(@NonNull Canvas canvas, float radius) {
        if (!keyColorActive) {
            return;
        }
        if (softKeyView != null
                && (!softKeyView.isAttachedToWindow()
                        || !softKeyView.isShown()
                        || softKeyView.getWindowVisibility() != View.VISIBLE)) {
            keyColorActive = false;
            return;
        }
        long now = SystemClock.uptimeMillis();
        float progress = (now - keyColorStartMs) / (float) KEY_COLOR_EFFECT_DURATION_MS;
        if (progress >= 1f) {
            keyColorActive = false;
            return;
        }
        if (progress < 0f) {
            progress = 0f;
        }
        GboardKeyCapEffectDrawable.drawKeyColorEffect(
                canvas,
                keyColorPaint,
                keyColorClipPath,
                cap,
                radius,
                keyColorMode,
                keyColorC1,
                keyColorC2,
                progress,
                keyColorAlphaScale,
                keyColorSeed,
                dp);
        if (softKeyView != null && softKeyView.isAttachedToWindow() && softKeyView.isShown()) {
            softKeyView.postInvalidateOnAnimation();
        } else {
            keyColorActive = false;
        }
    }

    void stopAnimations() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
        pressAmount = 0f;
        pressed = false;
        keyColorActive = false;
    }

    void detach() {
        stopAnimations();
        hidden = false;
        merged = false;
        mergeDirty = true;
        if (softKeyView != null) {
            GboardLiquidGlassGoo.restoreTransform(softKeyView);
            GboardLiquidGlassShader.clearPressLens(softKeyView);
        }
    }

    @Override
    protected void onBoundsChange(@NonNull Rect bounds) {
        syncCapFromBounds(bounds);
    }

    private void syncCapFromBounds(Rect bounds) {
        if (bounds == null || bounds.isEmpty()) {
            cap.setEmpty();
            return;
        }
        if (hasCustomPill) {
            cap.set(customPill);
            paintsDirty = true;
            return;
        }
        if (round) {
            float d = Math.min(bounds.width(), bounds.height());
            float cx = bounds.exactCenterX();
            float cy = bounds.exactCenterY();
            cap.set(cx - d * 0.5f, cy - d * 0.5f, cx + d * 0.5f, cy + d * 0.5f);
        } else if (panel) {
            cap.set(bounds);
        } else if (pillShape) {
            float d = Math.max(4f * dp, Math.min(bounds.width(), bounds.height()) - 8f * dp);
            float cx = bounds.exactCenterX();
            float cy = bounds.exactCenterY();
            cap.set(cx - d * 0.5f, cy - d * 0.5f, cx + d * 0.5f, cy + d * 0.5f);
        } else {
            float ix = denseGrid
                    ? Math.min(0.75f * dp, bounds.width() * 0.02f)
                    : Math.min(3.0f * dp, bounds.width() * 0.08f);
            float iy = denseGrid
                    ? Math.min(1.0f * dp, bounds.height() * 0.025f)
                    : Math.min(4.5f * dp, bounds.height() * 0.10f);
            float left = bounds.left + ix;
            float right = bounds.right - ix;
            if (!Float.isNaN(customCapLeft) && !Float.isNaN(customCapRight)
                    && customCapRight > customCapLeft + 4f * dp) {
                left = Math.max(bounds.left, customCapLeft);
                right = Math.min(bounds.right, customCapRight);
            }
            cap.set(left, bounds.top + iy, right, bounds.bottom - iy);
        }
        paintsDirty = true;
    }

    private float resolveCornerRadius() {
        if (cap.isEmpty()) return 0f;
        if (hasCustomPill) {
            if (customPillRadius > 0f) {
                return Math.min(customPillRadius, Math.min(cap.width(), cap.height()) * 0.5f);
            }
            return cap.height() * 0.5f;
        }
        if (round || pillShape) {
            return Math.min(cap.width(), cap.height()) * 0.5f;
        }
        if ((panel || accessPointItem) && panelRadius > 0f) {
            return Math.min(panelRadius, Math.min(cap.width(), cap.height()) * 0.45f);
        }
        float cornerDp = denseGrid
                ? (hintsOn ? 6.0f : 7.5f)
                : (hintsOn ? 9.0f : 11.5f);
        return Math.min(cornerDp * dp, Math.min(cap.width(), cap.height()) * 0.34f);
    }

    @Override
    public void getOutline(@NonNull Outline outline) {
        if (cap.isEmpty()) {
            outline.setEmpty();
            return;
        }
        outline.setRoundRect(
                (int) cap.left, (int) cap.top, (int) cap.right, (int) cap.bottom,
                resolveCornerRadius());
        outline.setAlpha(0f);
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        if (hidden) return;
        if (cap.isEmpty()) {
            if (hasCustomPill) return;
            Rect b = getBounds();
            if (b != null && !b.isEmpty()) {
                syncCapFromBounds(b);
            }
            if (cap.isEmpty()) return;
        }
        float radius = resolveCornerRadius();
        if (panel && accentColor == 0) {
            if (popupPanel) {
                if (popupOpacityEnabled) {
                    int alpha = Math.max(0, Math.min(255, Math.round(popupOpacityPct * 2.55f)));
                    int rgb = dark ? 0x001D232D : 0x00F4F6FA;
                    accentPaint.setColor((alpha << 24) | rgb);
                } else {
                    accentPaint.setColor(dark ? 0x9E1D232D : 0xBEF4F6FA);
                }
            } else {
                accentPaint.setColor(dark ? 0x7A171C26 : 0xB8FFFFFF);
            }
            canvas.drawRoundRect(cap, radius, radius, accentPaint);
        } else if (accessPointItem && accentColor == 0) {
            accentPaint.setColor(dark ? 0x58161B25 : 0x88FFFFFF);
            canvas.drawRoundRect(cap, radius, radius, accentPaint);
        } else if (accentColor != 0) {
            accentPaint.setColor(accentColor);
            canvas.drawRoundRect(cap, radius, radius, accentPaint);
        } else if (dark) {
            accentPaint.setColor(0x6E0E1118);
            canvas.drawRoundRect(cap, radius, radius, accentPaint);
        }
        drawKeyColorOverlay(canvas, radius);
        if (Build.VERSION.SDK_INT >= 33
                && GboardLiquidGlassShader.isShaderAvailable()
                && canvas.isHardwareAccelerated()) {
            if (drawShaderApi33(canvas, radius)) {
                GboardLiquidGlassShader.consecutiveFailures = 0;
                return;
            }
        }
        drawFallbackPaints(canvas, radius);
    }

    @RequiresApi(33)
    private boolean drawShaderApi33(Canvas canvas, float radius) {
        int saved = -1;
        try {
            RuntimeShader shader = (RuntimeShader) runtimeShader;
            if (shader == null) {
                shader = new RuntimeShader(GboardLiquidGlassShader.CAP_AGSL);
                runtimeShader = shader;
                glassPaint.setShader(shader);
                shader.setFloatUniform("dark", dark ? 1f : 0f);
                shader.setFloatUniform("dp", dp);
                shader.setFloatUniform("density", panel ? 2.2f : 1.0f);
                mergeDirty = true;
            }
            float w = cap.width();
            float h = cap.height();
            if (lastWidth != w || lastHeight != h) {
                shader.setFloatUniform("size", w, h);
                lastWidth = w;
                lastHeight = h;
            }
            if (lastRadius != radius) {
                shader.setFloatUniform("radius", radius);
                lastRadius = radius;
            }
            float lx = GboardLiquidGlassShader.lightX;
            float ly = GboardLiquidGlassShader.lightY;
            if (lastLightX != lx || lastLightY != ly) {
                shader.setFloatUniform("light", lx, ly);
                lastLightX = lx;
                lastLightY = ly;
            }
            float effectivePress = Math.min(1f, Math.max(pressAmount, GboardLiquidGlassGoo.pressOf(softKeyView)));
            if (lastPress != effectivePress) {
                shader.setFloatUniform("press", effectivePress);
                lastPress = effectivePress;
            }
            if (lastTint != tintFactor) {
                shader.setFloatUniform("tintK", tintFactor);
                lastTint = tintFactor;
            }
            if (lastEdge != edgeFactor) {
                shader.setFloatUniform("edgeK", edgeFactor);
                lastEdge = edgeFactor;
            }
            if (lastDisp != dispersionFactor) {
                shader.setFloatUniform("dispK", dispersionFactor);
                lastDisp = dispersionFactor;
            }
            if (lastThickness != thicknessFactor) {
                shader.setFloatUniform("thicknessK", thicknessFactor);
                lastThickness = thicknessFactor;
            }
            if (lastDepth != depthFactor) {
                shader.setFloatUniform("depthK", depthFactor);
                lastDepth = depthFactor;
            }
            if (mergeDirty) {
                shader.setFloatUniform("merge", merged ? 1f : 0f);
                if (merged) {
                    shader.setFloatUniform("rectB", mergeRect.left, mergeRect.top, mergeRect.right, mergeRect.bottom);
                } else {
                    shader.setFloatUniform("rectB", 0f, 0f, 0f, 0f);
                }
                shader.setFloatUniform("radiusB", mergeRadius);
                shader.setFloatUniform("k", mergeK);
                mergeDirty = false;
            }
            saved = canvas.save();
            canvas.translate(cap.left, cap.top);
            if (merged) {
                float pad = mergeK;
                canvas.drawRect(
                        Math.min(0f, mergeRect.left) - pad,
                        Math.min(0f, mergeRect.top) - pad,
                        Math.max(w, mergeRect.right) + pad,
                        Math.max(h, mergeRect.bottom) + pad,
                        glassPaint);
            } else {
                canvas.drawRect(0f, 0f, w, h, glassPaint);
            }
            canvas.restore();
            return true;
        } catch (Throwable ignored) {
            if (saved >= 0) {
                try {
                    canvas.restoreToCount(saved);
                } catch (Throwable ignoredRestore) {
                }
            }
            if (++GboardLiquidGlassShader.consecutiveFailures >= 3) {
                GboardLiquidGlassShader.shaderBroken = true;
            }
            return false;
        }
    }

    private void drawFallbackPaints(Canvas canvas, float radius) {
        if (paintsDirty) {
            updateFallbackPaints();
            paintsDirty = false;
        }
        float effectivePress = Math.min(1f, Math.max(pressAmount, GboardLiquidGlassGoo.pressOf(softKeyView)));
        canvas.drawRoundRect(cap, radius, radius, fillPaint);
        canvas.drawRoundRect(cap, radius, radius, specPaint);
        if (effectivePress > 0.01f) {
            glowPaint.setAlpha((int) (255 * Math.min(1f, effectivePress)));
            canvas.drawRoundRect(cap, radius, radius, glowPaint);
        }
        float innerRadius = Math.max(0f, radius - 1.5f * dp);
        canvas.drawRoundRect(innerEdge, innerRadius, innerRadius, lipPaint);
        canvas.drawRoundRect(outerEdge, radius, radius, rimPaint);
        if (dispersionFactor > 0.01f) {
            canvas.drawRoundRect(outerEdge, radius, radius, fringePaint);
        }
    }

    private void updateFallbackPaints() {
        innerEdge.set(cap);
        innerEdge.inset(1.5f * dp, 1.5f * dp);
        outerEdge.set(cap);
        outerEdge.inset(0.5f * dp, 0.5f * dp);
        fillPaint.setShader(new LinearGradient(
                0f, cap.top, 0f, cap.bottom,
                white(dark ? 46 : 140, tintFactor),
                white(dark ? 18 : 89, tintFactor),
                Shader.TileMode.CLAMP));
        rimPaint.setShader(new LinearGradient(
                cap.left, cap.top, cap.right, cap.bottom,
                new int[]{
                        white(dark ? 140 : 255, edgeFactor),
                        white(dark ? 26 : 102, edgeFactor),
                        white(dark ? 64 : 179, edgeFactor)
                },
                new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP));
        lipPaint.setShader(new LinearGradient(
                0f, cap.bottom - 8f * dp, 0f, cap.bottom,
                0x00ffffff,
                white(dark ? 51 : 128, edgeFactor),
                Shader.TileMode.CLAMP));
        float specRadius = Math.max(1f, Math.max(cap.width(), cap.height()) * 0.7f);
        specPaint.setShader(new RadialGradient(
                cap.left + cap.width() * 0.3f, cap.top, specRadius,
                white(dark ? 48 : 115, edgeFactor), 0x00ffffff, Shader.TileMode.CLAMP));
        float glowRadius = Math.max(1f, Math.max(cap.width(), cap.height()) * 0.8f);
        glowPaint.setShader(new RadialGradient(
                cap.centerX(), cap.centerY(), glowRadius,
                dark ? 0x40ffffff : 0x66ffffff, 0x00ffffff, Shader.TileMode.CLAMP));
        fringePaint.setShader(new LinearGradient(
                cap.left, cap.top, cap.right, cap.bottom,
                new int[]{0x194ecbff, 0x00ffffff, 0x19ff78b5},
                null,
                Shader.TileMode.CLAMP));
        fringePaint.setAlpha(Math.min(255, Math.round(32 * dispersionFactor)));
    }

    private static int white(int alpha, float factor) {
        return (Math.min(255, Math.round(alpha * factor)) << 24) | 0x00ffffff;
    }

    @Override
    public boolean isStateful() {
        return true;
    }

    @Override
    protected boolean onStateChange(@NonNull int[] state) {
        boolean nextPressed = false;
        for (int s : state) {
            if (s == android.R.attr.state_pressed) {
                nextPressed = true;
                break;
            }
        }
        if (nextPressed == pressed) return false;
        pressed = nextPressed;
        if (GboardLiquidGlassGoo.owns(softKeyView)) {
            return true;
        }
        animatePress(nextPressed);
        return true;
    }

    private void animatePress(boolean down) {
        if (animator != null) {
            animator.cancel();
        }
        animator = ValueAnimator.ofFloat(pressAmount, down ? 1f : 0f);
        animator.setDuration(down ? 90L : 460L);
        animator.setInterpolator(down
                ? new PathInterpolator(0.2f, 0f, 0f, 1f)
                : new PathInterpolator(0.3f, 1.35f, 0.6f, 1f));
        animator.addUpdateListener(anim -> {
            if (GboardLiquidGlassGoo.recentlyTouched(softKeyView)) {
                anim.cancel();
                return;
            }
            pressAmount = (Float) anim.getAnimatedValue();
            if (softKeyView != null) {
                if (jellyEnabled) {
                    float swell = 1f + 0.10f * pressAmount;
                    softKeyView.setScaleX(swell);
                    softKeyView.setScaleY(swell);
                }
                if (lensEnabled) {
                    GboardLiquidGlassShader.applyPressLens(
                            softKeyView,
                            pressAmount,
                            softKeyView.getWidth() * 0.5f,
                            softKeyView.getHeight() * 0.5f,
                            dispersionFactor);
                }
            }
            invalidateSelf();
        });
        animator.start();
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    static int resolveAccentTint(Context context, boolean dark) {
        if (context == null) return 0x483b82f6;
        try {
            if (Build.VERSION.SDK_INT >= 31) {
                int colorRes = dark
                        ? android.R.color.system_accent1_300
                        : android.R.color.system_accent1_400;
                int c = context.getColor(colorRes);
                return (0x48 << 24) | (c & 0x00ffffff);
            }
            TypedArray a = context.obtainStyledAttributes(new int[]{android.R.attr.colorAccent});
            try {
                int c = a.getColor(0, 0x3b82f6);
                return (0x48 << 24) | (c & 0x00ffffff);
            } finally {
                a.recycle();
            }
        } catch (Throwable ignored) {
            return 0x483b82f6;
        }
    }
}
