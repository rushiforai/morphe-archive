/*
 * Derived from Liquid-Glass-Android (https://github.com/QWEA0/Liquid-Glass-Android): ported from
 * Kotlin to Java and reduced to the GPU path for the Zalo liquid glass navigation bar.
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
package app.zaxor.extension.zalo.navigation.liquidglass;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;

/**
 * A FrameLayout whose own background is a live view of {@link #setBackdropSource the backdrop
 * source} drawn as glass; children draw on top. Constructed in code only.
 *
 * <ul>
 *   <li>API 33+: {@link GlassLensRenderer} (blur + AGSL refraction, dispersion and rim light).</li>
 *   <li>API 31-32: {@link HardwareBackdropBlur} (blur + saturation) with a tint overlay and a hairline.</li>
 *   <li>Below 31: a translucent tint fill and a hairline; nothing is captured.</li>
 * </ul>
 *
 * <p>Ported subset of the original LiquidGlassView: the CPU/native pipeline, displacement maps,
 * XML attributes, adaptive tint, luminance metering, the gravity-sensor light, accessibility
 * fallbacks, frame statistics, shadows and the press scale/stretch were removed. The press
 * effect keeps the lens press depth and touch bulge; it observes touches in
 * {@link #dispatchTouchEvent} because the children (tabs) consume them. The dynamic background
 * redraws on the window's pre-draw pass when the backdrop source is dirty, instead of
 * invalidating from every onDraw, so an idle screen does not redraw at 60 fps. The source must
 * therefore not be an ancestor of the glass when the dynamic background is on.
 */
public class LiquidGlassView extends FrameLayout {
    private static final float ADAPTIVE_REF_DP = 110f;
    private static final float ADAPTIVE_BEVEL_RATIO = 0.3f;
    private static final float ADAPTIVE_REFRACT_RATIO = 0.7f;
    private static final float ADAPTIVE_RIM_RATIO = 0.05f;
    private static final float RIM_BAND_MAX_PX = 6f;
    private static final float LIGHT_X = 0.866f;
    private static final float LIGHT_Y = 0.5f;

    private View backdropSource;
    private boolean capturingBackdrop;
    private boolean dynamicBackground;
    private boolean sampleBelowSource;
    private boolean sampleNearestSourceEdge;
    private boolean blurOnly;
    private boolean pressEffect = true;
    private boolean observerCapturedTouch;

    private float cornerRadius = 999f;
    private float blurRadius;
    private float saturation = 140f;
    private float bevelWidth = 48f;
    private float refractionHeight = 160f;
    private float refractionFalloff = 2f;
    private float dispersion = 0.10f;
    private float specStrength = 1f;
    private boolean adaptiveLens = true;
    private boolean lensHairline;
    private final java.util.List<OnTouchListener> touchObservers = new java.util.ArrayList<>(2);
    /** Straight-alpha ARGB over the glass on API 31+. */
    private int glassTint = 0x24FFFFFF;
    /** Straight-alpha ARGB fill below API 31. */
    private int flatTint = 0xEBFFFFFF;
    private int hairlineColor = 0x1F000000;
    /** Opaque fill under the captured backdrop, for areas where the source draws nothing. */
    private int backdropBaseColor = Color.TRANSPARENT;

    private float pressDepth;
    private float touchX;
    private float touchY;
    private boolean pressed;
    private ValueAnimator pressAnimator;

    private GlassLensRenderer lensRenderer;
    private HardwareBackdropBlur hardwareBlur;
    private final GlassLensRenderer.LensParams lensParams = new GlassLensRenderer.LensParams();
    private final Path clipPath = new Path();
    private final RectF rect = new RectF();
    private final Paint tintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hairlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final GradientDrawable outlineBackground = new GradientDrawable();

    // Redraw when the backdrop source changed since its last draw. isDirty() is set on the source
    // when anything inside it invalidates, but not by our own invalidate (the source is a sibling),
    // so this does not loop and an idle screen is not redrawn.
    private final ViewTreeObserver.OnPreDrawListener preDrawListener = () -> {
        View source = backdropView();
        if (dynamicBackground && getVisibility() == VISIBLE && source != null && source.isDirty()) invalidate();
        return true;
    };
    private ViewTreeObserver registeredObserver;

    public LiquidGlassView(Context context) {
        super(context);
        setWillNotDraw(false);
        blurRadius = 8f * getResources().getDisplayMetrics().density;
        hairlinePaint.setStyle(Paint.Style.STROKE);
        hairlinePaint.setStrokeWidth(Math.max(1f, getResources().getDisplayMetrics().density * 0.5f));
        // A transparent background with the pill outline: unmasked tab ripples project onto the
        // nearest ancestor with a background, and clipToOutline keeps them inside the pill.
        outlineBackground.setColor(Color.TRANSPARENT);
        setBackground(outlineBackground);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), effectiveRadius());
            }
        });
        setClipToOutline(true);
    }

    // ==================== configuration ====================

    /** The view whose drawing is shown through the glass (a sibling or ancestor; never a descendant). */
    public void setBackdropSource(View source) {
        if (source == this || isDescendant(source)) return;
        backdropSource = source;
        invalidate();
    }

    public void setCornerRadius(float radius) {
        cornerRadius = Math.max(0f, radius);
        outlineBackground.setCornerRadius(effectiveRadius());
        updateClipPath();
        invalidateOutline();
        invalidate();
    }

    /**
     * When true, a glass positioned above its backdrop source (such as the floating main search bar
     * or QR/+ circles above the pager) clamps negative Y offsets to the top edge of the source
     * instead of sampling empty black space above it.
     */
    public void setSampleBelowSource(boolean enabled) {
        sampleBelowSource = enabled;
        invalidate();
    }

    /**
     * When true, clamps vertical backdrop sampling to the nearest in-bounds edge of the source
     * ({@code [0, sourceHeight - glassHeight]}), preventing black seams on top/bottom strips.
     */
    public void setSampleNearestSourceEdge(boolean enabled) {
        sampleNearestSourceEdge = enabled;
        invalidate();
    }

    /** When true, bypasses AGSL refraction and renders pure hardware backdrop blur + tint. */
    public void setBlurOnly(boolean enabled) {
        blurOnly = enabled;
        invalidate();
    }

    /** Pure clamping helper for backdrop Y offset (exposed for unit tests). */
    public static float computeBackdropOffsetY(
            float rawOffsetY,
            boolean sampleNearestEdge,
            boolean sampleBelow,
            int sourceHeight,
            int glassHeight
    ) {
        if (sampleNearestEdge && sourceHeight > 0) {
            float maxOffset = sourceHeight - glassHeight;
            return Math.max(0f, Math.min(rawOffsetY, maxOffset));
        }
        if (sampleBelow) {
            return Math.max(0f, rawOffsetY);
        }
        return rawOffsetY;
    }

    float backdropOffsetY(float rawOffsetY) {
        int sourceHeight = backdropSource != null ? backdropSource.getHeight() : 0;
        return computeBackdropOffsetY(
            rawOffsetY, sampleNearestSourceEdge, sampleBelowSource, sourceHeight, getHeight());
    }

    /** Redraws whenever the window draws, so content moving under the glass is followed. */
    public void setDynamicBackground(boolean enabled) {
        dynamicBackground = enabled;
        if (enabled) invalidate();
    }

    public void setPressEffect(boolean enabled) {
        pressEffect = enabled;
        // Turned off while pressed (a live settings change): let the lens settle instead of freezing.
        if (!enabled && (pressed || pressDepth > 0f)) {
            pressed = false;
            animatePress(false);
        }
    }

    /**
     * Lens shape (API 33+): {@code bevelPx} is the edge band where refraction and the rim highlight
     * live, {@code refractPx} how far inward the rim samples, {@code falloff} the inverse-power
     * profile (0 = square bevel), {@code dispersion} the chromatic split at the rim.
     */
    public void setLens(float bevelPx, float refractPx, float falloff, float dispersion) {
        bevelWidth = Math.max(2f, bevelPx);
        refractionHeight = Math.max(0f, refractPx);
        refractionFalloff = Math.max(0f, falloff);
        this.dispersion = Math.max(0f, dispersion);
        invalidate();
    }

    /** Upstream shrinks bevel/refraction on shapes under 110dp; a 52dp bar then barely bends. */
    public void setAdaptiveLens(boolean enabled) {
        adaptiveLens = enabled;
        invalidate();
    }

    /** Also strokes the hairline over the lens; on light backgrounds the white rim alone vanishes. */
    public void setLensHairline(boolean enabled) {
        lensHairline = enabled;
        invalidate();
    }

    public void setSaturation(float value) {
        saturation = Math.max(0f, value);
        invalidate();
    }

    public void setSpecular(float strength) {
        specStrength = Math.max(0f, strength);
        invalidate();
    }

    /** Sees every touch on the glass before its children do (the tab bar consumes them). */
    public void setTouchObserver(OnTouchListener observer) {
        touchObservers.clear();
        if (observer != null) touchObservers.add(observer);
    }

    /** Registers an additional touch observer without replacing existing observers (e.g. tab indicator + dock stretch). */
    public void addTouchObserver(OnTouchListener observer) {
        if (observer != null && !touchObservers.contains(observer)) {
            touchObservers.add(observer);
        }
    }

    public void setBlurRadius(float radiusPx) {
        blurRadius = Math.max(0f, radiusPx);
        invalidate();
    }

    /**
     * Tint colours: {@code glass} over the blurred/refracted backdrop (API 31+), {@code flat} as the
     * plain fill below API 31, and {@code hairline} for the edge stroke when there is no lens.
     */
    public void setTints(int glass, int flat, int hairline) {
        glassTint = glass;
        flatTint = flat;
        hairlineColor = hairline;
        invalidate();
    }

    /**
     * Colour painted under the backdrop before it is captured. Without it, transparent parts of the
     * source (the window background shows through there on screen) are sampled as black.
     */
    public void setBackdropBaseColor(int color) {
        backdropBaseColor = color;
        invalidate();
    }

    int backdropBaseColor() {
        return backdropBaseColor;
    }

    View backdropView() {
        if (backdropSource != null) return backdropSource;
        ViewParent parent = getParent();
        return parent instanceof View ? (View) parent : null;
    }

    void setCapturingBackdrop(boolean capturing) {
        capturingBackdrop = capturing;
    }

    private boolean isDescendant(View view) {
        if (view == null) return false;
        ViewParent parent = view.getParent();
        while (parent != null) {
            if (parent == this) return true;
            parent = parent.getParent();
        }
        return false;
    }

    private float effectiveRadius() {
        int w = getWidth();
        int h = getHeight();
        return w > 0 && h > 0 ? Math.min(cornerRadius, Math.min(w, h) / 2f) : cornerRadius;
    }

    private void updateClipPath() {
        clipPath.reset();
        if (getWidth() <= 0 || getHeight() <= 0) return;
        rect.set(0f, 0f, getWidth(), getHeight());
        float radius = effectiveRadius();
        clipPath.addRoundRect(rect, radius, radius, Path.Direction.CW);
    }

    // ==================== drawing ====================

    @Override
    public void draw(Canvas canvas) {
        // Skip ourselves while our own backdrop is being recorded.
        if (capturingBackdrop) return;
        super.draw(canvas);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        // A move changes which part of the backdrop is under the glass.
        if (changed) invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        outlineBackground.setCornerRadius(effectiveRadius());
        updateClipPath();
        invalidateOutline();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (getWidth() <= 0 || getHeight() <= 0) return;
        if (!blurOnly && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && tryDrawLens(canvas)) {
            if (lensHairline) drawHairline(canvas);
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && tryDrawBlur(canvas)) {
            fillShape(canvas, glassTint);
            drawHairline(canvas);
            return;
        }
        fillShape(canvas, flatTint);
        drawHairline(canvas);
    }

    private boolean tryDrawBlur(Canvas canvas) {
        if (hardwareBlur == null) hardwareBlur = new HardwareBackdropBlur();
        return hardwareBlur.draw(canvas, this, quantize(blurRadius, 2f), saturation, clipPath);
    }

    private boolean tryDrawLens(Canvas canvas) {
        if (lensRenderer == null) lensRenderer = new GlassLensRenderer();
        if (!lensRenderer.isAvailable()) return false;
        float w = getWidth();
        float h = getHeight();
        float halfW = Math.max(1f, w / 2f);
        float halfH = Math.max(1f, h / 2f);
        float radius = Math.max(0f, Math.min(cornerRadius, Math.min(halfW, halfH)));

        // Size-adaptive clamp of bevel, refraction and rim band (the defaults suit large panels).
        float minDim = 2f * Math.min(halfW, halfH);
        float refPx = ADAPTIVE_REF_DP * getResources().getDisplayMetrics().density;
        float refractCap = ADAPTIVE_REFRACT_RATIO * minDim * Math.min(1f, minDim / refPx);

        GlassLensRenderer.LensParams p = lensParams;
        p.blurRadius = quantize(blurRadius, 2f);
        p.shapeCX = w / 2f;
        p.shapeCY = h / 2f;
        p.shapeHW = halfW;
        p.shapeHH = halfH;
        p.radiusTL = radius;
        p.radiusTR = radius;
        p.radiusBR = radius;
        p.radiusBL = radius;
        if (adaptiveLens) {
            p.bevel = Math.max(2f, Math.min(bevelWidth, minDim * ADAPTIVE_BEVEL_RATIO));
            p.refract = Math.min(refractionHeight, refractCap);
            p.rimBandMax = Math.max(2f, Math.min(RIM_BAND_MAX_PX, minDim * ADAPTIVE_RIM_RATIO));
        } else {
            p.bevel = Math.max(2f, Math.min(bevelWidth, minDim * 0.5f));
            p.refract = refractionHeight;
            p.rimBandMax = RIM_BAND_MAX_PX;
        }
        p.falloff = quantize(refractionFalloff, 100f);
        p.dispersion = dispersion;
        p.lightX = LIGHT_X;
        p.lightY = LIGHT_Y;
        p.spec = specStrength;
        p.tint = glassTint;
        p.saturation = saturation;
        float press = quantize(pressDepth, 100f);
        p.press = press;
        p.touchAmp = pressed || press > 0f ? press : 0f;
        p.touchX = quantize(touchX, 2f);
        p.touchY = quantize(touchY, 2f);

        int margin = lensMargin(p.blurRadius);
        return lensRenderer.draw(canvas, this, p, margin);
    }

    /** Recording outset: about 3 sigma of blur pull-in, 16px aligned to limit effect rebuilds. */
    private static int lensMargin(float blur) {
        float need = Math.max(blur * 3f, 32f);
        return Math.max(32, (((int) need + 15) / 16) * 16);
    }

    private static float quantize(float value, float steps) {
        return ((int) (value * steps)) / steps;
    }

    private void fillShape(Canvas canvas, int color) {
        if (Color.alpha(color) == 0) return;
        tintPaint.setColor(color);
        canvas.drawPath(clipPath, tintPaint);
    }

    private void drawHairline(Canvas canvas) {
        if (Color.alpha(hairlineColor) == 0) return;
        float inset = hairlinePaint.getStrokeWidth() / 2f;
        rect.set(inset, inset, getWidth() - inset, getHeight() - inset);
        float radius = Math.max(0f, effectiveRadius() - inset);
        hairlinePaint.setColor(hairlineColor);
        canvas.drawRoundRect(rect, radius, radius, hairlinePaint);
    }

    // ==================== press effect ====================

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            observerCapturedTouch = false;
        }
        boolean anyCaptured = false;
        for (int i = 0; i < touchObservers.size(); i++) {
            if (touchObservers.get(i).onTouch(this, event)) {
                anyCaptured = true;
            }
        }
        if (anyCaptured && !observerCapturedTouch) {
            observerCapturedTouch = true;
            MotionEvent cancel = MotionEvent.obtain(event);
            cancel.setAction(MotionEvent.ACTION_CANCEL);
            super.dispatchTouchEvent(cancel);
            cancel.recycle();
        }
        if (pressEffect && isEnabled()) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    touchX = event.getX();
                    touchY = event.getY();
                    pressed = true;
                    animatePress(true);
                    break;
                case MotionEvent.ACTION_MOVE:
                    touchX = event.getX();
                    touchY = event.getY();
                    invalidate();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    pressed = false;
                    animatePress(false);
                    break;
                default:
                    break;
            }
        }
        return observerCapturedTouch || super.dispatchTouchEvent(event);
    }

    private void animatePress(boolean down) {
        if (pressAnimator != null) pressAnimator.cancel();
        ValueAnimator animator = ValueAnimator.ofFloat(pressDepth, down ? 1f : 0f);
        animator.setDuration(down ? 180 : 320);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            pressDepth = (Float) animation.getAnimatedValue();
            invalidate();
        });
        pressAnimator = animator;
        animator.start();
    }

    // ==================== lifecycle ====================

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ViewTreeObserver observer = getViewTreeObserver();
        if (observer.isAlive()) {
            observer.addOnPreDrawListener(preDrawListener);
            registeredObserver = observer;
        }
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (registeredObserver != null && registeredObserver.isAlive()) {
            registeredObserver.removeOnPreDrawListener(preDrawListener);
        }
        registeredObserver = null;
        if (pressAnimator != null) pressAnimator.cancel();
        pressAnimator = null;
        pressDepth = 0f;
        pressed = false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && lensRenderer != null) lensRenderer.release();
        lensRenderer = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && hardwareBlur != null) hardwareBlur.release();
        hardwareBlur = null;
    }
}
