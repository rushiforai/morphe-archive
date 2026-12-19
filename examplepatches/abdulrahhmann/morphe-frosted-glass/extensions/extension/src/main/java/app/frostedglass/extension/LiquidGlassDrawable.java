package app.frostedglass.extension;

import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;

import java.lang.ref.WeakReference;

/**
 * Authentic iOS 26 Liquid Glass Drawable:
 * - On Android 13+ (API 33+) hardware canvases: runs real-time AGSL RuntimeShader with
 *   SDF rounded-capsule optics, Snell curved-edge refraction, prismatic RGB chromatic dispersion,
 *   dual-sided tilt-reactive Fresnel specular rims, convex top meniscus gloss, and touch bloom.
 * - On API 26-32 or software canvases: renders a high-craft multi-pass optical Canvas glass
 *   with refracted wallpaper lensing, convex meniscus sheen, tilt-reactive Fresnel gradient rim,
 *   inner bevel, and touch specular bloom.
 * - Preserves Outline for crisp native elevation shadows and reacts automatically to press
 *   hotspot/state changes without interfering with host app touch listeners.
 */
public final class LiquidGlassDrawable extends Drawable {

    public enum SurfaceKind {
        CHROME_BAR,
        CARD,
        LIST_ITEM,
        BUTTON,
        TINTED_BUTTON,
        INPUT_FIELD,
        DIALOG_SHEET,
        POPUP_MENU,
        FLOATING_PILL
    }

    private static final long TOUCH_DECAY_MS = 240L;

    private final WeakReference<View> hostRef;
    private final SurfaceKind kind;
    private final float density;

    private float cornerRadiusPx;
    private boolean autoPillRadius;
    private int tintColor;
    private float refractionStrength; // 0..1
    private float dispersionStrength; // 0..1
    private float specularStrength;   // 0..1
    private float glassOpacity;       // 0..1
    private boolean isDarkScene;
    private BitmapShader backdropShader;

    // Reusable drawing primitives (zero allocation in draw())
    private final Paint agslPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint innerRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint touchPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF drawRect = new RectF();
    private final RectF strokeRect = new RectF();
    private final int[] locationBuf = new int[2];
    private final Matrix fallbackMatrix = new Matrix();
    private final Matrix localMatrixBuf = new Matrix();

    private Object refractShaderObj;
    private Object chromeShaderObj;
    private boolean agslFailed = false;

    // Cached Canvas fallback gradients
    private int cachedW = -1;
    private int cachedH = -1;
    private float cachedTiltX = Float.NaN;
    private float cachedTiltY = Float.NaN;
    private float cachedSpecular = -1f;
    private boolean cachedDark = false;
    private LinearGradient cachedSheenGrad;
    private LinearGradient cachedRimGrad;

    // Interactive press / touch bloom state
    private boolean isPressed = false;
    private float touchX = -1f;
    private float touchY = -1f;
    private long releaseTimeMs = 0L;

    private int drawableAlpha = 255;

    public LiquidGlassDrawable(
            View hostView,
            SurfaceKind kind,
            float density,
            float cornerRadiusPx,
            boolean autoPillRadius
    ) {
        this.hostRef = new WeakReference<>(hostView);
        this.kind = kind;
        this.density = Math.max(1f, density);
        this.cornerRadiusPx = Math.max(0f, cornerRadiusPx);
        this.autoPillRadius = autoPillRadius;

        this.rimPaint.setStyle(Paint.Style.STROKE);
        this.innerRimPaint.setStyle(Paint.Style.STROKE);

        LiquidGlassMotion.registerDrawable(this);
    }

    public void updateStyle(
            int tintColor,
            float refractionStrength,
            float dispersionStrength,
            float specularStrength,
            float glassOpacity,
            boolean isDarkScene,
            BitmapShader backdropShader
    ) {
        this.tintColor = tintColor;
        this.refractionStrength = clamp(refractionStrength, 0f, 1f);
        this.dispersionStrength = clamp(dispersionStrength, 0f, 1f);
        this.specularStrength = clamp(specularStrength, 0f, 1f);
        this.glassOpacity = clamp(glassOpacity, 0f, 1f);
        this.isDarkScene = isDarkScene;
        this.backdropShader = backdropShader;
        this.cachedW = -1; // Force Canvas fallback gradient refresh on next draw
        invalidateSelf();
    }

    public void setCornerRadiusPx(float radiusPx, boolean autoPill) {
        this.cornerRadiusPx = Math.max(0f, radiusPx);
        this.autoPillRadius = autoPill;
        invalidateSelf();
    }

    public SurfaceKind getSurfaceKind() {
        return kind;
    }

    View getHostView() {
        return hostRef.get();
    }

    boolean usesBackdropRefraction() {
        return backdropShader != null && refractionStrength > 0.01f;
    }

    private float resolveCornerRadius(float width, float height) {
        float maxR = Math.min(width, height) * 0.5f;
        if (autoPillRadius) {
            return maxR;
        }
        return Math.min(cornerRadiusPx, maxR);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        int w = bounds.width();
        int h = bounds.height();
        if (w <= 1 || h <= 1 || drawableAlpha <= 0) {
            return;
        }

        float wf = (float) w;
        float hf = (float) h;
        float r = resolveCornerRadius(wf, hf);
        float tiltX = LiquidGlassMotion.getTiltX();
        float tiltY = LiquidGlassMotion.getTiltY();
        float touchIntensity = computeTouchIntensity();

        if (touchX < 0f || touchY < 0f) {
            touchX = wf * 0.5f;
            touchY = hf * 0.5f;
        }

        int saved = canvas.save();
        if (bounds.left != 0 || bounds.top != 0) {
            canvas.translate(bounds.left, bounds.top);
        }

        boolean drawnWithAgsl = false;
        if (Build.VERSION.SDK_INT >= 33
                && !agslFailed
                && canvas.isHardwareAccelerated()
                && LiquidGlassShader.isSupported()) {
            drawnWithAgsl = tryDrawAgsl(canvas, wf, hf, r, tiltX, tiltY, touchIntensity);
        }

        if (!drawnWithAgsl) {
            drawCanvasFallback(canvas, wf, hf, r, tiltX, tiltY, touchIntensity);
        }

        canvas.restoreToCount(saved);

        if (touchIntensity > 0.01f && !isPressed) {
            invalidateSelf();
        }
    }

    private boolean tryDrawAgsl(
            Canvas canvas,
            float w,
            float h,
            float r,
            float tiltX,
            float tiltY,
            float touchIntensity
    ) {
        try {
            int effectiveTint = applyAlphaScale(tintColor, drawableAlpha / 255f);
            float effectiveOpacity = glassOpacity * (drawableAlpha / 255f);

            if (backdropShader != null && refractionStrength > 0.005f) {
                if (refractShaderObj == null) {
                    refractShaderObj = LiquidGlassShader.createRefractShader();
                }
                if (refractShaderObj == null) {
                    agslFailed = true;
                    return false;
                }
                float originX = 0f;
                float originY = 0f;
                View host = hostRef.get();
                if (host != null && host.isAttachedToWindow()) {
                    host.getLocationOnScreen(locationBuf);
                    originX = locationBuf[0];
                    originY = locationBuf[1];
                }
                if (LiquidGlassShader.bindRefractUniforms(
                        refractShaderObj,
                        backdropShader,
                        w,
                        h,
                        originX,
                        originY,
                        r,
                        density,
                        refractionStrength,
                        dispersionStrength,
                        specularStrength,
                        effectiveOpacity,
                        effectiveTint,
                        tiltX,
                        tiltY,
                        touchX,
                        touchY,
                        touchIntensity,
                        isDarkScene)) {
                    agslPaint.setShader((Shader) refractShaderObj);
                    canvas.drawRect(0f, 0f, w, h, agslPaint);
                    return true;
                }
            } else {
                if (chromeShaderObj == null) {
                    chromeShaderObj = LiquidGlassShader.createChromeShader();
                }
                if (chromeShaderObj == null) {
                    agslFailed = true;
                    return false;
                }
                if (LiquidGlassShader.bindChromeUniforms(
                        chromeShaderObj,
                        w,
                        h,
                        r,
                        density,
                        dispersionStrength,
                        specularStrength,
                        effectiveTint,
                        tiltX,
                        tiltY,
                        touchX,
                        touchY,
                        touchIntensity,
                        isDarkScene)) {
                    agslPaint.setShader((Shader) chromeShaderObj);
                    canvas.drawRect(0f, 0f, w, h, agslPaint);
                    return true;
                }
            }
        } catch (Throwable ignored) {
            agslFailed = true;
        }
        return false;
    }

    private void drawCanvasFallback(
            Canvas canvas,
            float w,
            float h,
            float r,
            float tiltX,
            float tiltY,
            float touchIntensity
    ) {
        drawRect.set(0f, 0f, w, h);
        float alphaScale = drawableAlpha / 255f;

        // 1. Optional refracted-feel magnified backdrop crop (screen-space aligned)
        if (backdropShader != null && refractionStrength > 0.01f) {
            View host = hostRef.get();
            float ox = 0f;
            float oy = 0f;
            if (host != null && host.isAttachedToWindow()) {
                host.getLocationOnScreen(locationBuf);
                ox = locationBuf[0];
                oy = locationBuf[1];
            }
            float lensZoom = 1f + 0.045f * refractionStrength;
            fallbackMatrix.reset();
            backdropShader.getLocalMatrix(fallbackMatrix);
            localMatrixBuf.set(fallbackMatrix);
            localMatrixBuf.postTranslate(-ox, -oy);
            localMatrixBuf.postScale(lensZoom, lensZoom, w * 0.5f, h * 0.5f);

            fillPaint.setShader(backdropShader);
            backdropShader.setLocalMatrix(localMatrixBuf);
            fillPaint.setAlpha(Math.round(clamp(glassOpacity * alphaScale, 0f, 1f) * 255f));
            canvas.drawRoundRect(drawRect, r, r, fillPaint);
            // Restore screen-space matrix on shared backdropShader
            backdropShader.setLocalMatrix(fallbackMatrix);
            fillPaint.setShader(null);
        }

        // 2. Material glass tint fill
        int bodyTint = applyAlphaScale(tintColor, alphaScale);
        if (Color.alpha(bodyTint) > 0) {
            fillPaint.setColor(bodyTint);
            canvas.drawRoundRect(drawRect, r, r, fillPaint);
        }

        // 3. Convex top meniscus gloss & bottom ambient bounce
        ensureFallbackGradients((int) w, (int) h, tiltX, tiltY);
        if (cachedSheenGrad != null && specularStrength > 0.01f) {
            sheenPaint.setShader(cachedSheenGrad);
            sheenPaint.setAlpha(Math.round(alphaScale * 255f));
            canvas.drawRoundRect(drawRect, r, r, sheenPaint);
        }

        // 4. Interactive touch liquid bloom
        if (touchIntensity > 0.01f) {
            float rad = Math.max(Math.min(w, h) * 0.72f, 36f * density);
            int glowA = Math.round(touchIntensity * 90f * alphaScale);
            RadialGradient rg = new RadialGradient(
                    touchX, touchY, rad,
                    Color.argb(glowA, 255, 255, 255),
                    Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
            );
            touchPaint.setShader(rg);
            canvas.drawRoundRect(drawRect, r, r, touchPaint);
        }

        // 5. Inner soft glass bevel + directional Fresnel specular rim stroke
        if (specularStrength > 0.01f && cachedRimGrad != null) {
            float innerStrokeW = Math.max(1.5f, 2.4f * density);
            float innerInset = innerStrokeW * 0.8f;
            strokeRect.set(innerInset, innerInset, w - innerInset, h - innerInset);
            innerRimPaint.setStrokeWidth(innerStrokeW);
            int innerAlpha = Math.round((isDarkScene ? 24f : 34f) * specularStrength * alphaScale);
            innerRimPaint.setColor(Color.argb(innerAlpha, 255, 255, 255));
            canvas.drawRoundRect(strokeRect, Math.max(0f, r - innerInset), Math.max(0f, r - innerInset), innerRimPaint);

            float rimW = Math.max(1f, 1.25f * density);
            float inset = rimW * 0.5f;
            strokeRect.set(inset, inset, w - inset, h - inset);
            rimPaint.setStrokeWidth(rimW);
            rimPaint.setShader(cachedRimGrad);
            rimPaint.setAlpha(Math.round(alphaScale * 255f));
            canvas.drawRoundRect(strokeRect, Math.max(0f, r - inset), Math.max(0f, r - inset), rimPaint);
        }
    }

    private void ensureFallbackGradients(int w, int h, float tiltX, float tiltY) {
        if (cachedW == w
                && cachedH == h
                && cachedDark == isDarkScene
                && Math.abs(cachedSpecular - specularStrength) < 0.01f
                && !Float.isNaN(cachedTiltX)
                && Math.abs(cachedTiltX - tiltX) < 0.025f
                && Math.abs(cachedTiltY - tiltY) < 0.025f) {
            return;
        }
        cachedW = w;
        cachedH = h;
        cachedTiltX = tiltX;
        cachedTiltY = tiltY;
        cachedSpecular = specularStrength;
        cachedDark = isDarkScene;

        int topA = Math.round(clamp(56f * specularStrength, 0f, 130f));
        int midA = Math.round(clamp(8f * specularStrength, 0f, 36f));
        int botA = Math.round(clamp(22f * specularStrength, 0f, 70f));
        cachedSheenGrad = new LinearGradient(
                0f, 0f, 0f, h,
                new int[]{
                        Color.argb(topA, 255, 255, 255),
                        Color.argb(midA, 255, 255, 255),
                        Color.TRANSPARENT,
                        Color.argb(botA, 255, 255, 255)
                },
                new float[]{0f, 0.28f, 0.72f, 1f},
                Shader.TileMode.CLAMP
        );

        // Directional dual-sided Fresnel specular gradient driven by tilt
        float cx = w * 0.5f;
        float cy = h * 0.5f;
        float dx = (-0.60f + tiltX * 0.55f) * w * 0.65f;
        float dy = (-0.80f + tiltY * 0.55f) * h * 0.65f;

        int brightRimA = Math.round(clamp((isDarkScene ? 205f : 235f) * specularStrength, 0f, 255f));
        int ambientRimA = Math.round(clamp(44f * specularStrength, 0f, 120f));
        int bounceRimA = Math.round(clamp((isDarkScene ? 120f : 145f) * specularStrength, 0f, 220f));

        int primaryColor = dispersionStrength > 0.2f
                ? Color.argb(brightRimA, 244, 250, 255)
                : Color.argb(brightRimA, 255, 255, 255);
        int bounceColor = dispersionStrength > 0.2f
                ? Color.argb(bounceRimA, 255, 246, 240)
                : Color.argb(bounceRimA, 255, 255, 255);

        cachedRimGrad = new LinearGradient(
                cx + dx, cy + dy,
                cx - dx, cy - dy,
                new int[]{
                        primaryColor,
                        Color.argb(ambientRimA, 255, 255, 255),
                        Color.argb(Math.max(12, ambientRimA / 2), 255, 255, 255),
                        bounceColor
                },
                new float[]{0f, 0.36f, 0.68f, 1f},
                Shader.TileMode.CLAMP
        );
    }

    private float computeTouchIntensity() {
        if (isPressed) {
            return 1f;
        }
        if (releaseTimeMs == 0L) {
            return 0f;
        }
        long elapsed = SystemClock.uptimeMillis() - releaseTimeMs;
        if (elapsed >= TOUCH_DECAY_MS || elapsed < 0L) {
            releaseTimeMs = 0L;
            return 0f;
        }
        float frac = 1f - (elapsed / (float) TOUCH_DECAY_MS);
        return frac * frac;
    }

    @Override
    public boolean isStateful() {
        return true;
    }

    @Override
    protected boolean onStateChange(int[] state) {
        boolean pressedNow = false;
        if (state != null) {
            for (int s : state) {
                if (s == android.R.attr.state_pressed) {
                    pressedNow = true;
                    break;
                }
            }
        }
        if (pressedNow != isPressed) {
            isPressed = pressedNow;
            if (!pressedNow) {
                releaseTimeMs = SystemClock.uptimeMillis();
            }
            invalidateSelf();
            return true;
        }
        return false;
    }

    @Override
    public void setHotspot(float x, float y) {
        touchX = x;
        touchY = y;
        if (isPressed) {
            invalidateSelf();
        }
    }

    @Override
    public void getOutline(Outline outline) {
        Rect bounds = getBounds();
        if (bounds.isEmpty()) {
            outline.setEmpty();
            return;
        }
        float r = resolveCornerRadius(bounds.width(), bounds.height());
        outline.setRoundRect(bounds, r);
        outline.setAlpha(Math.min(1f, glassOpacity));
    }

    @Override
    public void setAlpha(int alpha) {
        int clamped = Math.max(0, Math.min(255, alpha));
        if (drawableAlpha != clamped) {
            drawableAlpha = clamped;
            invalidateSelf();
        }
    }

    @Override
    public int getAlpha() {
        return drawableAlpha;
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        agslPaint.setColorFilter(colorFilter);
        fillPaint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @SuppressWarnings("deprecation")
    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    private static int applyAlphaScale(int argb, float scale) {
        int a = Math.round(Color.alpha(argb) * clamp(scale, 0f, 1f));
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    private static float clamp(float v, float min, float max) {
        if (v < min) return min;
        if (v > max) return max;
        return v;
    }
}
