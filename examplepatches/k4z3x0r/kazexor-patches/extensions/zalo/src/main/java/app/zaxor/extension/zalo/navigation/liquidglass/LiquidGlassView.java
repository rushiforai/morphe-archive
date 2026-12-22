/*
 * Derived from Liquid-Glass-Android (https://github.com/QWEA0/Liquid-Glass-Android)
 *
 * MIT License
 *
 * Copyright (c) 2025-2026 pandadog
 * Intermediate source: https://github.com/Nezumi-2711/morphe-patches @ 10a2e203
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * The Java GPU implementation was adapted through Nezumi-2711 from the Kotlin library.
 * KazeXor restored this intermediate credit on 2026-12-20.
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
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * KazeXor prismatic glass container for Zalo navigation, search chrome, and chat bars.
 *
 * <p>Rendering tiers:
 * <ul>
 *   <li>API 33+: {@link PrismOpticsRenderer} (Cauchy chromatic dispersion + Schlick-Fresnel rim sheen + thermal quality tiering).</li>
 *   <li>API 31–32: {@link FrostedGlassSurface} (hardware blur + vibrancy chain + tint + crisp hairline).</li>
 *   <li>API 26–30: Translucent flat backdrop tint + hairline stroke with zero offscreen capture overhead.</li>
 * </ul>
 */
public class LiquidGlassView extends FrameLayout {

    private static final float SMALL_SURFACE_REF_DP = 110f;
    private static final float SMALL_BEVEL_RATIO = 0.30f;
    private static final float SMALL_REFRACT_RATIO = 0.70f;
    private static final float SMALL_RIM_RATIO = 0.05f;
    private static final float MAX_RIM_BAND_PX = 6f;
    private static final float KEY_LIGHT_DIR_X = 0.866f;
    private static final float KEY_LIGHT_DIR_Y = 0.500f;

    private View backdropSource;
    private boolean samplingInProgress;
    private boolean liveBackdropTracking;
    private boolean clampAboveSource;
    private boolean clampNearestEdge;
    private boolean frostedOnly;
    private boolean tactileOpticsEnabled = true;
    private boolean observerHijackedGesture;

    private float cornerRadiusPx = 999f;
    private float blurRadiusPx;
    private float vibrancyPct = 140f;
    private float bevelWidthPx = 48f;
    private float refractDepthPx = 160f;
    private float refractExponent = 2f;
    private float cauchyDispersion = 0.10f;
    private float rimIntensity = 1f;
    private boolean scaleOpticsToSize = true;
    private boolean drawRimHairline;

    private int glassOverlayArgb = 0x24FFFFFF;
    private int fallbackFillArgb = 0xEBFFFFFF;
    private int hairlineArgb = 0x1F000000;
    private int backdropFillArgb = Color.TRANSPARENT;

    private float pressAmount;
    private float pointerX;
    private float pointerY;
    private boolean pointerDown;
    private ValueAnimator pressSpring;
    private float specularSheenShift;
    private ValueAnimator sheenReturnAnim;

    private PrismOpticsRenderer prismRenderer;
    private FrostedGlassSurface frostedSurface;
    private final PrismOpticsRenderer.OpticalFrame frame = new PrismOpticsRenderer.OpticalFrame();
    private final List<OnTouchListener> gestureObservers = new ArrayList<>(2);
    private final Path capsulePath = new Path();
    private final RectF boundsScratch = new RectF();
    private final Paint surfacePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fallbackDomePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fallbackSheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final GradientDrawable clipBackdrop = new GradientDrawable();
    private int cachedFallbackW;
    private int cachedFallbackH;
    private float cachedFallbackSheen = Float.NaN;
    private boolean cachedFallbackDark;

    private final ViewTreeObserver.OnPreDrawListener dirtyTracker = () -> {
        View src = resolveBackdropView();
        if (liveBackdropTracking && getVisibility() == VISIBLE && src != null && src.isDirty()) {
            invalidate();
        }
        return true;
    };
    private ViewTreeObserver boundObserver;

    public LiquidGlassView(Context context) {
        super(context);
        setWillNotDraw(false);
        float density = getResources().getDisplayMetrics().density;
        blurRadiusPx = 8f * density;
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(Math.max(1f, density * 0.5f));
        fallbackSheenPaint.setStyle(Paint.Style.STROKE);
        fallbackSheenPaint.setStrokeWidth(Math.max(1.25f, density * 0.85f));

        clipBackdrop.setColor(Color.TRANSPARENT);
        setBackground(clipBackdrop);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), clampedCornerRadius());
            }
        });
        setClipToOutline(true);
    }

    // ---- Public Configuration Contract ----

    public void setBackdropSource(View source) {
        if (source == this || containsAsDescendant(source)) return;
        backdropSource = source;
        invalidate();
    }

    public void setCornerRadius(float radius) {
        cornerRadiusPx = Math.max(0f, radius);
        clipBackdrop.setCornerRadius(clampedCornerRadius());
        rebuildCapsulePath();
        invalidateOutline();
        invalidate();
    }

    public void setSampleBelowSource(boolean enabled) {
        clampAboveSource = enabled;
        invalidate();
    }

    public void setSampleNearestSourceEdge(boolean enabled) {
        clampNearestEdge = enabled;
        invalidate();
    }

    public void setBlurOnly(boolean enabled) {
        frostedOnly = enabled;
        invalidate();
    }

    public static boolean shouldSampleBackdrop(
            float rawOffsetY,
            boolean sampleNearestEdge,
            boolean sampleBelow,
            int sourceHeight,
            int glassHeight
    ) {
        if (sourceHeight <= 0 || glassHeight <= 0) return false;
        if (sampleNearestEdge || sampleBelow) return true;
        return (rawOffsetY + glassHeight) > 0f && rawOffsetY < sourceHeight;
    }

    public static float computeBackdropOffsetY(
            float rawOffsetY,
            boolean sampleNearestEdge,
            boolean sampleBelow,
            int sourceHeight,
            int glassHeight
    ) {
        if (sampleNearestEdge && sourceHeight > 0) {
            float limit = sourceHeight - glassHeight;
            return Math.max(0f, Math.min(rawOffsetY, limit));
        }
        if (sampleBelow) {
            return Math.max(0f, rawOffsetY);
        }
        return rawOffsetY;
    }

    public void setDynamicBackground(boolean enabled) {
        liveBackdropTracking = enabled;
        if (enabled) invalidate();
    }

    public void setPressEffect(boolean enabled) {
        tactileOpticsEnabled = enabled;
        if (!enabled && (pointerDown || pressAmount > 0f)) {
            pointerDown = false;
            runPressTransition(false);
        }
    }

    public void setLens(float bevelPx, float refractPx, float falloff, float dispersion) {
        bevelWidthPx = Math.max(2f, bevelPx);
        refractDepthPx = Math.max(0f, refractPx);
        refractExponent = Math.max(0f, falloff);
        cauchyDispersion = Math.max(0f, dispersion);
        invalidate();
    }

    public void setAdaptiveLens(boolean enabled) {
        scaleOpticsToSize = enabled;
        invalidate();
    }

    public void setLensHairline(boolean enabled) {
        drawRimHairline = enabled;
        invalidate();
    }

    public void setSaturation(float value) {
        vibrancyPct = Math.max(0f, value);
        invalidate();
    }

    public void setSpecular(float strength) {
        rimIntensity = Math.max(0f, strength);
        invalidate();
    }

    /**
     * Pure key-light direction vector for the crystal bevel rim, sweeping smoothly around the
     * canonical 30-degree diagonal key light in response to scroll momentum ({@code sheenShift in [-1, 1]}).
     */
    public static float[] computeKeyLightVector(float sheenShift) {
        float clamped = Math.max(-1f, Math.min(1f, sheenShift));
        if (Math.abs(clamped) < 0.005f) {
            return new float[] { KEY_LIGHT_DIR_X, KEY_LIGHT_DIR_Y };
        }
        double rad = Math.toRadians(30.0 + clamped * 28.0);
        return new float[] { (float) Math.cos(rad), (float) Math.sin(rad) };
    }

    /**
     * Nudges the crystal bevel specular highlight along the rim as content scrolls underneath,
     * then glides smoothly back to the resting key-light angle across ALL Android versions (API 26+).
     * On API 33+ this drives the AGSL {@code uKeyLight} uniform; on API 26–32 it sweeps the
     * lightweight Canvas crystal rim sheen (zero allocations when stationary).
     */
    public void nudgeSpecularSheen(float normalizedDelta) {
        if (getVisibility() != VISIBLE || !isAttachedToWindow()) return;
        float target = Math.max(-1f, Math.min(1f, specularSheenShift * 0.65f + normalizedDelta * 0.55f));
        if (Math.abs(target - specularSheenShift) < 0.02f && Math.abs(target) < 0.02f) return;
        specularSheenShift = target;
        invalidate();
        if (sheenReturnAnim != null) sheenReturnAnim.cancel();
        ValueAnimator anim = ValueAnimator.ofFloat(specularSheenShift, 0f);
        anim.setDuration(260L);
        anim.setInterpolator(new DecelerateInterpolator(1.6f));
        anim.addUpdateListener(a -> {
            float next = (Float) a.getAnimatedValue();
            if (Math.abs(next) < 0.015f) next = 0f;
            if (Math.abs(next - specularSheenShift) >= 0.015f || next == 0f) {
                specularSheenShift = next;
                invalidate();
            }
        });
        sheenReturnAnim = anim;
        anim.start();
    }

    public void setTouchObserver(OnTouchListener observer) {
        gestureObservers.clear();
        if (observer != null) gestureObservers.add(observer);
    }

    public void addTouchObserver(OnTouchListener observer) {
        if (observer != null && !gestureObservers.contains(observer)) {
            gestureObservers.add(observer);
        }
    }

    public void setBlurRadius(float radiusPx) {
        blurRadiusPx = Math.max(0f, radiusPx);
        invalidate();
    }

    public void setTints(int glass, int flat, int hairline) {
        glassOverlayArgb = glass;
        fallbackFillArgb = flat;
        hairlineArgb = hairline;
        invalidate();
    }

    public void setBackdropBaseColor(int color) {
        backdropFillArgb = color;
        invalidate();
    }

    // ---- Package-Private Renderer Bridge ----

    View resolveBackdropView() {
        if (backdropSource != null) return backdropSource;
        ViewParent p = getParent();
        return p instanceof View ? (View) p : null;
    }

    boolean shouldCaptureBackdrop(int rawOffsetY) {
        int srcH = backdropSource != null ? backdropSource.getHeight() : 0;
        return shouldSampleBackdrop(rawOffsetY, clampNearestEdge, clampAboveSource, srcH, getHeight());
    }

    float computeClampedBackdropY(int rawOffsetY) {
        int srcH = backdropSource != null ? backdropSource.getHeight() : 0;
        return computeBackdropOffsetY(rawOffsetY, clampNearestEdge, clampAboveSource, srcH, getHeight());
    }

    int getBackdropFillColor() {
        return backdropFillArgb;
    }

    void setSamplingInProgress(boolean active) {
        samplingInProgress = active;
    }

    private boolean containsAsDescendant(View candidate) {
        if (candidate == null) return false;
        ViewParent cursor = candidate.getParent();
        while (cursor != null) {
            if (cursor == this) return true;
            cursor = cursor.getParent();
        }
        return false;
    }

    private float clampedCornerRadius() {
        int w = getWidth();
        int h = getHeight();
        return (w > 0 && h > 0) ? Math.min(cornerRadiusPx, Math.min(w, h) * 0.5f) : cornerRadiusPx;
    }

    private void rebuildCapsulePath() {
        capsulePath.reset();
        if (getWidth() <= 0 || getHeight() <= 0) return;
        boundsScratch.set(0f, 0f, getWidth(), getHeight());
        float r = clampedCornerRadius();
        capsulePath.addRoundRect(boundsScratch, r, r, Path.Direction.CW);
    }

    // ---- Drawing Pipeline ----

    @Override
    public void draw(Canvas canvas) {
        if (samplingInProgress) return;
        super.draw(canvas);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (changed) invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        clipBackdrop.setCornerRadius(clampedCornerRadius());
        rebuildCapsulePath();
        invalidateOutline();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (getWidth() <= 0 || getHeight() <= 0) return;
        if (!frostedOnly && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && renderPrismaticPass(canvas)) {
            if (drawRimHairline) paintHairlineBorder(canvas);
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && renderFrostedPass(canvas)) {
            paintSolidTint(canvas, glassOverlayArgb);
            paintCrystalSheenFallback(canvas, isDarkSurfaceTint(glassOverlayArgb));
            paintHairlineBorder(canvas);
            return;
        }
        paintSolidTint(canvas, fallbackFillArgb);
        paintCrystalSheenFallback(canvas, isDarkSurfaceTint(fallbackFillArgb));
        paintHairlineBorder(canvas);
    }

    private boolean renderFrostedPass(Canvas canvas) {
        if (frostedSurface == null) frostedSurface = new FrostedGlassSurface();
        return frostedSurface.renderFrosted(canvas, this, snapStep(blurRadiusPx, 2f), vibrancyPct, capsulePath);
    }

    private boolean renderPrismaticPass(Canvas canvas) {
        if (prismRenderer == null) prismRenderer = new PrismOpticsRenderer();
        if (!prismRenderer.isOperational()) return false;

        float w = getWidth();
        float h = getHeight();
        float minEdge = Math.min(w, h);
        float radius = Math.max(0f, Math.min(cornerRadiusPx, minEdge * 0.5f));
        float refSizePx = SMALL_SURFACE_REF_DP * getResources().getDisplayMetrics().density;
        float refractCeiling = SMALL_REFRACT_RATIO * minEdge * Math.min(1f, minEdge / Math.max(refSizePx, 1f));

        frame.blurPx = snapStep(blurRadiusPx, 2f);
        frame.cornerRadiusPx = radius;
        if (scaleOpticsToSize) {
            frame.bevelPx = Math.max(2f, Math.min(bevelWidthPx, minEdge * SMALL_BEVEL_RATIO));
            frame.refractPx = Math.min(refractDepthPx, refractCeiling);
            frame.rimWidthMaxPx = Math.max(2f, Math.min(MAX_RIM_BAND_PX, minEdge * SMALL_RIM_RATIO));
        } else {
            frame.bevelPx = Math.max(2f, Math.min(bevelWidthPx, minEdge * 0.5f));
            frame.refractPx = refractDepthPx;
            frame.rimWidthMaxPx = MAX_RIM_BAND_PX;
        }
        frame.falloffPow = snapStep(refractExponent, 100f);
        frame.cauchySplit = cauchyDispersion;
        float snappedSheen = snapStep(specularSheenShift, 50f);
        float[] keyLight = computeKeyLightVector(snappedSheen);
        frame.keyLightX = keyLight[0];
        frame.keyLightY = keyLight[1];
        frame.rimStrength = rimIntensity;
        frame.tintArgb = glassOverlayArgb;
        frame.vibrancy = vibrancyPct / 100f;
        float snappedPress = snapStep(pressAmount, 100f);
        frame.pressLevel = (pointerDown || snappedPress > 0f) ? snappedPress : 0f;
        frame.fingerX = snapStep(pointerX, 2f);
        frame.fingerY = snapStep(pointerY, 2f);

        int padPx = computeSamplingPaddingPx(frame.blurPx);
        return prismRenderer.renderPrism(canvas, this, frame, padPx);
    }

    static int computeSamplingPaddingPx(float blurPx) {
        float sigmaSpan = Math.max(blurPx * 3f, 32f);
        return Math.max(32, (((int) sigmaSpan + 15) / 16) * 16);
    }

    static float snapStep(float value, float precision) {
        return Math.round(value * precision) / precision;
    }

    private void paintSolidTint(Canvas canvas, int argb) {
        if (Color.alpha(argb) == 0) return;
        surfacePaint.setColor(argb);
        canvas.drawPath(capsulePath, surfacePaint);
    }

    /** Pure luminance check classifying whether a glass surface tint is dark-mode or light-mode. */
    public static boolean isDarkSurfaceTint(int argb) {
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        return (r * 2126 + g * 7152 + b * 722) < 1280000;
    }

    /**
     * Pure gradient endpoints {@code [x0, y0, x1, y1]} for the API 26–32 Canvas specular rim sheen,
     * sweeping smoothly along the capsule in response to {@code sheenShift in [-1, 1]}.
     */
    public static float[] computeFallbackSheenEndpoints(float width, float height, float sheenShift) {
        float[] dir = computeKeyLightVector(sheenShift);
        float cx = width * 0.5f;
        float cy = height * 0.5f;
        float rx = width * 0.5f;
        float ry = height * 0.5f;
        return new float[] {
            cx - dir[0] * rx, cy - dir[1] * ry,
            cx + dir[0] * rx, cy + dir[1] * ry
        };
    }

    /**
     * API 26–32 Crystal Glass polish pass (top optical dome crescent + scroll-swept specular bevel rim)
     * so Android 8–12L devices share the same modern fluid glass aesthetic as API 33+ AGSL.
     */
    private void paintCrystalSheenFallback(Canvas canvas, boolean darkSurface) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0 || rimIntensity <= 0.01f) return;
        float snappedSheen = snapStep(specularSheenShift, 50f);
        if (w != cachedFallbackW || h != cachedFallbackH
                || snappedSheen != cachedFallbackSheen || darkSurface != cachedFallbackDark) {
            cachedFallbackW = w;
            cachedFallbackH = h;
            cachedFallbackSheen = snappedSheen;
            cachedFallbackDark = darkSurface;

            fallbackDomePaint.setShader(new LinearGradient(
                0f, 0f, 0f, h * 0.28f,
                darkSurface ? new int[] { 0x1AFFFFFF, 0x05FFFFFF, 0x00FFFFFF }
                            : new int[] { 0x36FFFFFF, 0x10FFFFFF, 0x00FFFFFF },
                new float[] { 0f, 0.45f, 1f },
                Shader.TileMode.CLAMP));

            float[] pts = computeFallbackSheenEndpoints(w, h, snappedSheen);
            int[] rimColors = darkSurface
                ? new int[] { 0x66FFFFFF, 0x26D0ECFF, 0x0EFFFFFF, 0x22B4D8FF, 0x52FFFFFF }
                : new int[] { 0xD8FFFFFF, 0x6CE0F4FF, 0x1E80B0E0, 0x5CE0F2FF, 0xC4FFFFFF };
            fallbackSheenPaint.setShader(new LinearGradient(
                pts[0], pts[1], pts[2], pts[3],
                rimColors,
                new float[] { 0f, 0.24f, 0.50f, 0.76f, 1f },
                Shader.TileMode.CLAMP));
        }

        int save = canvas.save();
        canvas.clipPath(capsulePath);
        canvas.drawRect(0f, 0f, w, h * 0.28f, fallbackDomePaint);
        canvas.restoreToCount(save);

        float halfStroke = fallbackSheenPaint.getStrokeWidth() * 0.5f;
        boundsScratch.set(halfStroke, halfStroke, w - halfStroke, h - halfStroke);
        float r = Math.max(0f, clampedCornerRadius() - halfStroke);
        canvas.drawRoundRect(boundsScratch, r, r, fallbackSheenPaint);
    }

    private void paintHairlineBorder(Canvas canvas) {
        if (Color.alpha(hairlineArgb) == 0) return;
        float halfStroke = strokePaint.getStrokeWidth() * 0.5f;
        boundsScratch.set(halfStroke, halfStroke, getWidth() - halfStroke, getHeight() - halfStroke);
        float r = Math.max(0f, clampedCornerRadius() - halfStroke);
        strokePaint.setColor(hairlineArgb);
        canvas.drawRoundRect(boundsScratch, r, r, strokePaint);
    }

    // ---- Gesture Observation & Tactile Optics ----

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            observerHijackedGesture = false;
        }
        boolean intercepted = false;
        for (int i = 0; i < gestureObservers.size(); i++) {
            if (gestureObservers.get(i).onTouch(this, event)) {
                intercepted = true;
            }
        }
        if (intercepted && !observerHijackedGesture) {
            observerHijackedGesture = true;
            MotionEvent cancel = MotionEvent.obtain(event);
            cancel.setAction(MotionEvent.ACTION_CANCEL);
            super.dispatchTouchEvent(cancel);
            cancel.recycle();
        }
        if (tactileOpticsEnabled && isEnabled()) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    pointerX = event.getX();
                    pointerY = event.getY();
                    pointerDown = true;
                    runPressTransition(true);
                    break;
                case MotionEvent.ACTION_MOVE:
                    pointerX = event.getX();
                    pointerY = event.getY();
                    invalidate();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    pointerDown = false;
                    runPressTransition(false);
                    break;
                default:
                    break;
            }
        }
        return observerHijackedGesture || super.dispatchTouchEvent(event);
    }

    private void runPressTransition(boolean pressedNow) {
        if (pressSpring != null) pressSpring.cancel();
        ValueAnimator anim = ValueAnimator.ofFloat(pressAmount, pressedNow ? 1f : 0f);
        anim.setDuration(pressedNow ? 175L : 310L);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.addUpdateListener(a -> {
            pressAmount = (Float) a.getAnimatedValue();
            invalidate();
        });
        pressSpring = anim;
        anim.start();
    }

    // ---- Window Lifecycle ----

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ViewTreeObserver vto = getViewTreeObserver();
        if (vto.isAlive()) {
            vto.addOnPreDrawListener(dirtyTracker);
            boundObserver = vto;
        }
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (boundObserver != null && boundObserver.isAlive()) {
            boundObserver.removeOnPreDrawListener(dirtyTracker);
        }
        boundObserver = null;
        if (pressSpring != null) pressSpring.cancel();
        pressSpring = null;
        if (sheenReturnAnim != null) sheenReturnAnim.cancel();
        sheenReturnAnim = null;
        specularSheenShift = 0f;
        pressAmount = 0f;
        pointerDown = false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && prismRenderer != null) {
            prismRenderer.dispose();
        }
        prismRenderer = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && frostedSurface != null) {
            frostedSurface.dispose();
        }
        frostedSurface = null;
    }
}
