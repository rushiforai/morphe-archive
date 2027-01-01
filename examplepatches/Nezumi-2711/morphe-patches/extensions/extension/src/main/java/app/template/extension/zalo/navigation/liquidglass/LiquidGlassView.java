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

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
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
    /** Follow the backdrop only once it stops changing (see {@link #setSettledBackground}). */
    private boolean settledBackground;
    private static final long SETTLE_MS = 120;
    private final Runnable settledRedraw = this::invalidate;
    private boolean pressEffect = true;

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
    private OnTouchListener touchObserver;
    /** Straight-alpha ARGB over the glass on API 31+. */
    private int glassTint = 0x24FFFFFF;
    /** Straight-alpha ARGB fill below API 31. */
    private int flatTint = 0xEBFFFFFF;
    private int hairlineColor = 0x1F000000;
    /** Opaque fill under the captured backdrop, for areas where the source draws nothing. */
    private int backdropBaseColor = Color.TRANSPARENT;
    private Underlay backdropUnderlay;

    private float pressDepth;
    private float touchX;
    private float touchY;
    private boolean pressed;
    private ValueAnimator pressAnimator;

    /** Shapes inside the view instead of the view's own rounded rect; see {@link #setShapes}. */
    private boolean shaped;
    private final RectF first = new RectF();
    private final RectF second = new RectF();
    private float firstRadius;
    private float secondRadius;
    private float blend;
    private float neckX;
    private float neckHalfWidth;
    private float neckTaper;
    private final float[] sweep = new float[8];
    private float specularBoost;
    private final Path secondPath = new Path();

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
        if (dynamicBackground && getVisibility() == VISIBLE && source != null && source.isDirty()) {
            if (settledBackground) {
                removeCallbacks(settledRedraw);
                postDelayed(settledRedraw, SETTLE_MS);
            } else {
                invalidate();
            }
        }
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
                if (shaped) {
                    shapedOutline(outline);
                    return;
                }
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
     * Draws the glass as one or two rounded rects inside the view, in its coordinates, instead of the view's own
     * shape; {@code other} may be null. Clip, shadow outline and hairline follow them.
     */
    public void setShapes(RectF one, float oneRadius, RectF other, float otherRadius) {
        float nextOtherRadius = other == null ? 0f : otherRadius;
        if (shaped && first.equals(one) && firstRadius == oneRadius && secondRadius == nextOtherRadius
                && (other == null ? second.isEmpty() : second.equals(other))) {
            return;
        }
        if (!shaped) {
            shaped = true;
            // Only a rect or round rect outline can clip.
            setClipToOutline(false);
        }
        first.set(one);
        firstRadius = oneRadius;
        if (other == null) second.setEmpty();
        else second.set(other);
        secondRadius = nextOtherRadius;
        updateClipPath();
        invalidateOutline();
        invalidate();
    }

    /**
     * API 33+: the two shapes melt into each other where closer than {@code k}; {@code taper} (0..1) takes that part
     * of it away from {@code centerX} outwards over {@code halfWidth}, which pinches the neck.
     */
    public void setNeck(float k, float centerX, float halfWidth, float taper) {
        if (blend == k && neckX == centerX && neckHalfWidth == halfWidth && neckTaper == taper) return;
        blend = k;
        neckX = centerX;
        neckHalfWidth = halfWidth;
        neckTaper = taper;
        invalidate();
    }

    /**
     * API 33+: a white band from ({@code ax}, {@code ay}) to ({@code bx}, {@code by}), strongest half way, on the rows
     * {@code top..bottom}: {@code fill} over the glass and {@code edge} more along its rim. All zero for none.
     */
    public void setSweep(float ax, float ay, float bx, float by, float top, float bottom, float fill, float edge) {
        float[] next = { ax, ay, bx, by, top, bottom, fill, edge };
        if (java.util.Arrays.equals(next, sweep)) return;
        System.arraycopy(next, 0, sweep, 0, next.length);
        invalidate();
    }

    /** Extra rim light on top of {@link #setSpecular}, 0 for none. */
    public void setSpecularBoost(float boost) {
        if (specularBoost == boost) return;
        specularBoost = boost;
        invalidate();
    }

    private void shapedOutline(Outline outline) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !second.isEmpty()) {
            outline.setPath(clipPath);
            return;
        }
        // Before API 30 an outline path has to be convex: the first shape alone casts the shadow.
        Rect bounds = new Rect();
        first.roundOut(bounds);
        outline.setRoundRect(bounds, Math.min(firstRadius, Math.min(first.width(), first.height()) / 2f));
    }

    /** Redraws whenever the window draws, so content moving under the glass is followed. */
    public void setDynamicBackground(boolean enabled) {
        dynamicBackground = enabled;
        if (enabled) invalidate();
    }

    /**
     * With a dynamic background: redraw once the backdrop has not changed for a moment instead of on
     * every frame it changes. For small glass where a lagging backdrop is barely visible, since each
     * redraw re-records and re-filters the whole source.
     */
    public void setSettledBackground(boolean enabled) {
        settledBackground = enabled;
        if (!enabled) removeCallbacks(settledRedraw);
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
        touchObserver = observer;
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

    /** The edge stroke alone, see {@link #setTints}. */
    public void setHairlineColor(int color) {
        hairlineColor = color;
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

    /** Draws what lies behind the source, in the source's coordinates; for a source without a background. */
    public interface Underlay {
        void draw(Canvas canvas);
    }

    public void setBackdropUnderlay(Underlay underlay) {
        backdropUnderlay = underlay;
        invalidate();
    }

    void drawBackdropUnderlay(Canvas canvas) {
        if (backdropUnderlay != null) backdropUnderlay.draw(canvas);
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
        if (shaped) {
            clipPath.addRoundRect(first, firstRadius, firstRadius, Path.Direction.CW);
            if (!second.isEmpty()) {
                secondPath.reset();
                secondPath.addRoundRect(second, secondRadius, secondRadius, Path.Direction.CW);
                clipPath.op(secondPath, Path.Op.UNION);
            }
            return;
        }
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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && tryDrawLens(canvas)) {
            // Shaped glass has its hairline in the shader, which follows the neck.
            if (lensHairline && !shaped) drawHairline(canvas);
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
        float w = shaped ? first.width() : getWidth();
        float h = shaped ? first.height() : getHeight();
        float halfW = Math.max(1f, w / 2f);
        float halfH = Math.max(1f, h / 2f);
        float radius = Math.max(0f, Math.min(shaped ? firstRadius : cornerRadius, Math.min(halfW, halfH)));

        // Size-adaptive clamp of bevel, refraction and rim band (the defaults suit large panels).
        float minDim = 2f * Math.min(halfW, halfH);
        float refPx = ADAPTIVE_REF_DP * getResources().getDisplayMetrics().density;
        float refractCap = ADAPTIVE_REFRACT_RATIO * minDim * Math.min(1f, minDim / refPx);

        GlassLensRenderer.LensParams p = lensParams;
        p.blurRadius = quantize(blurRadius, 2f);
        p.shapeCX = shaped ? first.centerX() : w / 2f;
        p.shapeCY = shaped ? first.centerY() : h / 2f;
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
        p.spec = specStrength * (1f + specularBoost);
        p.secondCX = second.centerX();
        p.secondCY = second.centerY();
        p.secondHW = second.width() / 2f;
        p.secondHH = second.height() / 2f;
        p.secondRadius = secondRadius;
        p.blend = blend;
        p.neckX = neckX;
        p.neckHalfWidth = neckHalfWidth;
        p.neckTaper = neckTaper;
        p.sweepAX = sweep[0];
        p.sweepAY = sweep[1];
        p.sweepBX = sweep[2];
        p.sweepBY = sweep[3];
        p.sweepTop = sweep[4];
        p.sweepBottom = sweep[5];
        p.sweepFill = sweep[6];
        p.sweepEdge = sweep[7];
        p.edge = shaped && lensHairline ? hairlineColor : 0;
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
        if (shaped) {
            hairlinePaint.setColor(hairlineColor);
            canvas.drawPath(clipPath, hairlinePaint);
            return;
        }
        float inset = hairlinePaint.getStrokeWidth() / 2f;
        rect.set(inset, inset, getWidth() - inset, getHeight() - inset);
        float radius = Math.max(0f, effectiveRadius() - inset);
        hairlinePaint.setColor(hairlineColor);
        canvas.drawRoundRect(rect, radius, radius, hairlinePaint);
    }

    // ==================== press effect ====================

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (touchObserver != null) touchObserver.onTouch(this, event);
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
        return super.dispatchTouchEvent(event);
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
        removeCallbacks(settledRedraw);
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
