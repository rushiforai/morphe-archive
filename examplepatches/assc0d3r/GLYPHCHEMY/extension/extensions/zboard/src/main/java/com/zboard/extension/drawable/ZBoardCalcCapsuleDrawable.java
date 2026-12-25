package com.zboard.extension.drawable;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.RequiresApi;

/**
 * Full-stadium capsule drawable with luminous Contour Glow for Z-Board inline calculator results.
 * Renders via GPU AGSL SDF shader on Android 13+ (isolated in CalcCapsuleAgslBridge)
 * with a crisp 4-pass hardware-accelerated Canvas fallback on Android 10-12.
 *
 * Strictly enforces cornerRadius = innerCapsuleHeight / 2f and reserves glowPadPx
 * inside its bounds so outer contour bloom is never clipped flat.
 */
public final class ZBoardCalcCapsuleDrawable extends Drawable {
    public static final int TIER_FULL_LUMINOUS = 0;
    public static final int TIER_BALANCED = 1;
    public static final int TIER_SOLID = 2;

    public static final int DARK_TEXT_COLOR = 0xFFF7FAFF;
    public static final int OLED_TEXT_COLOR = 0xFFFFFFFF;
    public static final int LIGHT_TEXT_COLOR = 0xFF0E1525;

    private static final float GLOW_PAD_DP = 6f;

    private final float density;
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shaderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF innerRect = new RectF();
    private final Path clipPath = new Path();

    private boolean isDark = true;
    private boolean isOled = false;
    private int accentColor = 0xFF3B82F6;
    private int tier = TIER_FULL_LUMINOUS;
    private boolean contourEnabled = true;
    private boolean shimmerEnabled = true;
    private float sweepPos = -1f;
    private ValueAnimator shimmerAnimator;
    private LinearGradient cachedSheenShader;
    private boolean cachedSheenDark;
    private float cachedSheenLeft = Float.NaN;
    private float cachedSheenTop = Float.NaN;
    private float cachedSheenHeight = -1f;
    private Object agslShader;
    private boolean agslFailed;

    public ZBoardCalcCapsuleDrawable(float density) {
        this.density = Math.max(1f, density);
        strokePaint.setStyle(Paint.Style.STROKE);
    }

    public float getGlowPadPx() {
        return GLOW_PAD_DP * density;
    }

    public void configure(boolean isDark, boolean isOled, int accentColor,
                          int tier, boolean contourEnabled, boolean shimmerEnabled) {
        this.isDark = isDark;
        this.isOled = isOled;
        this.accentColor = accentColor;
        this.tier = tier;
        this.contourEnabled = contourEnabled;
        this.shimmerEnabled = shimmerEnabled;
        invalidateSelf();
    }

    public int getRecommendedTextColor() {
        if (isOled) return OLED_TEXT_COLOR;
        return isDark ? DARK_TEXT_COLOR : LIGHT_TEXT_COLOR;
    }

    public String getRendererLabel() {
        if (tier == TIER_SOLID || !contourEnabled) return "Solid";
        if (Build.VERSION.SDK_INT >= 33 && !agslFailed) return "AGSL SDF (API 33+)";
        return "Canvas Fallback";
    }

    public void triggerShimmerOnce() {
        if (!shimmerEnabled || !contourEnabled || tier != TIER_FULL_LUMINOUS) return;
        if (shimmerAnimator != null) shimmerAnimator.cancel();
        shimmerAnimator = ValueAnimator.ofFloat(-0.2f, 1.2f);
        shimmerAnimator.setDuration(550L);
        shimmerAnimator.setInterpolator(new DecelerateInterpolator());
        shimmerAnimator.addUpdateListener(anim -> {
            sweepPos = (float) anim.getAnimatedValue();
            invalidateSelf();
        });
        shimmerAnimator.start();
    }

    public static float computeCapsuleRadius(float innerCapsuleHeight) {
        return Math.max(0f, innerCapsuleHeight * 0.5f);
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        super.onBoundsChange(bounds);
        float pad = getGlowPadPx();
        innerRect.set(bounds.left + pad, bounds.top + pad, bounds.right - pad, bounds.bottom - pad);
        float r = computeCapsuleRadius(innerRect.height());
        clipPath.reset();
        clipPath.addRoundRect(innerRect, r, r, Path.Direction.CW);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds.isEmpty() || innerRect.isEmpty()) return;

        float r = computeCapsuleRadius(innerRect.height());
        float contourIntensity = !contourEnabled ? 0f
                : (tier == TIER_FULL_LUMINOUS ? 1.0f : (tier == TIER_BALANCED ? 0.55f : 0f));

        // 1. Opaque/near-opaque inner capsule fill so underlying candidate never bleeds through
        int innerFill;
        if (isOled) {
            innerFill = 0xF50D1016;
        } else if (isDark) {
            innerFill = blendColor(0xF2202632, accentColor, 0.14f);
        } else {
            innerFill = 0xFCFFFFFF;
        }
        fillPaint.setColor(innerFill);
        canvas.drawRoundRect(innerRect, r, r, fillPaint);

        // 2. Subtle top-edge inner specular sheen clipped to capsule
        canvas.save();
        canvas.clipPath(clipPath);
        if (cachedSheenShader == null
                || cachedSheenDark != isDark
                || Math.abs(cachedSheenLeft - innerRect.left) > 0.5f
                || Math.abs(cachedSheenTop - innerRect.top) > 0.5f
                || Math.abs(cachedSheenHeight - innerRect.height()) > 0.5f) {
            cachedSheenShader = new LinearGradient(
                    innerRect.left, innerRect.top, innerRect.left, innerRect.top + innerRect.height() * 0.55f,
                    isDark ? 0x33FFFFFF : 0x66FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP);
            cachedSheenDark = isDark;
            cachedSheenLeft = innerRect.left;
            cachedSheenTop = innerRect.top;
            cachedSheenHeight = innerRect.height();
        }
        sheenPaint.setShader(cachedSheenShader);
        canvas.drawRect(innerRect, sheenPaint);
        canvas.restore();

        // 3. Outer bloom + directional luminous rim
        if (contourEnabled && tier != TIER_SOLID && Build.VERSION.SDK_INT >= 33 && !agslFailed) {
            try {
                if (agslShader == null) {
                    agslShader = CalcCapsuleAgslBridge.create();
                }
                CalcCapsuleAgslBridge.bind(
                        agslShader,
                        bounds.width(), bounds.height(),
                        innerRect.left - bounds.left, innerRect.top - bounds.top,
                        innerRect.right - bounds.left, innerRect.bottom - bounds.top,
                        r, contourIntensity, sweepPos, isDark ? 1f : 0f, accentColor);
                shaderPaint.setShader((Shader) agslShader);
                canvas.drawRect(bounds, shaderPaint);
                return;
            } catch (Throwable t) {
                agslFailed = true;
            }
        }

        drawFallbackContourCapsule(canvas, r, contourIntensity);
    }

    private void drawFallbackContourCapsule(Canvas canvas, float r, float contourIntensity) {
        if (contourIntensity > 0f) {
            float[] widthsDp = {1.0f, 2.2f, 3.6f, 5.0f};
            float[] alphas = {0.26f, 0.16f, 0.10f, 0.05f};
            float tierScale = isDark ? 1.0f : 0.65f;
            for (int i = 0; i < widthsDp.length; i++) {
                float w = widthsDp[i] * density;
                int a = Math.min(255, Math.round(alphas[i] * contourIntensity * tierScale * 255f));
                strokePaint.setShader(null);
                strokePaint.setStrokeWidth(w);
                strokePaint.setColor(withAlpha(accentColor, a));
                float expand = w * 0.5f;
                canvas.drawRoundRect(
                        innerRect.left - expand, innerRect.top - expand,
                        innerRect.right + expand, innerRect.bottom + expand,
                        r + expand, r + expand, strokePaint);
            }
        }

        // Crisp directional 1.5dp contour border
        float strokeW = (contourEnabled ? 1.5f : 1.0f) * density;
        strokePaint.setStrokeWidth(strokeW);
        if (contourEnabled) {
            int topRim = isDark ? blendColor(0xFFE8F1FF, accentColor, 0.25f) : 0xFFFFFFFF;
            int midRim = withAlpha(accentColor, isDark ? 217 : 199);
            int botRim = isDark ? blendColor(withAlpha(accentColor, 122), 0xFFFFFFFF, 0.20f) : withAlpha(accentColor, 128);
            strokePaint.setShader(new LinearGradient(
                    innerRect.left, innerRect.top, innerRect.left, innerRect.bottom,
                    new int[]{topRim, midRim, botRim}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        } else {
            strokePaint.setShader(null);
            strokePaint.setColor(isDark ? 0x29FFFFFF : 0x1F000000);
        }
        canvas.drawRoundRect(innerRect, r, r, strokePaint);
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(Math.max(0, Math.min(255, alpha)),
                Color.red(color), Color.green(color), Color.blue(color));
    }

    private static int blendColor(int base, int overlay, float ratio) {
        float inv = 1f - ratio;
        int r = Math.round(Color.red(base) * inv + Color.red(overlay) * ratio);
        int g = Math.round(Color.green(base) * inv + Color.green(overlay) * ratio);
        int b = Math.round(Color.blue(base) * inv + Color.blue(overlay) * ratio);
        return Color.argb(Color.alpha(base), r, g, b);
    }

    @Override
    public void setAlpha(int alpha) {
        fillPaint.setAlpha(alpha);
        strokePaint.setAlpha(alpha);
        shaderPaint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        fillPaint.setColorFilter(colorFilter);
        strokePaint.setColorFilter(colorFilter);
        shaderPaint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    /**
     * Isolated Android 13+ AGSL SDF contour glow shader so Android 10-12 ART verification never crashes.
     */
    @RequiresApi(33)
    public static final class CalcCapsuleAgslBridge {
        private static final String AGSL =
                "uniform float2 uSize;\n"
                + "uniform float4 uRect;\n"
                + "uniform float uRadius;\n"
                + "uniform float uContour;\n"
                + "uniform float uSweepPos;\n"
                + "uniform float uIsDark;\n"
                + "uniform half4 uAccent;\n"
                + "float sdCapsuleBox(float2 p, float2 halfSize, float r) {\n"
                + "  float2 q = abs(p) - halfSize + float2(r);\n"
                + "  return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;\n"
                + "}\n"
                + "half4 main(float2 fragCoord) {\n"
                + "  float2 center = 0.5 * (uRect.xy + uRect.zw);\n"
                + "  float2 halfSize = 0.5 * (uRect.zw - uRect.xy);\n"
                + "  float2 p = fragCoord - center;\n"
                + "  float d = sdCapsuleBox(p, halfSize, uRadius);\n"
                + "  float outerGlow = exp(-max(d, 0.0) * 0.28) * step(-0.5, d) * uContour * (uIsDark > 0.5 ? 0.42 : 0.24);\n"
                + "  float ny = clamp((p.y / max(halfSize.y, 1.0)), -1.0, 1.0);\n"
                + "  float rimMask = 1.0 - smoothstep(0.0, 2.2, abs(d));\n"
                + "  float topBias = clamp(0.65 - ny * 0.55, 0.25, 1.15);\n"
                + "  float rimLight = rimMask * topBias * (0.55 + 0.45 * uContour);\n"
                + "  float sweep = 0.0;\n"
                + "  if (uSweepPos >= 0.0) {\n"
                + "    float nx = (p.x + halfSize.x) / max(halfSize.x * 2.0, 1.0);\n"
                + "    float diag = nx * 0.85 + (ny * 0.5 + 0.5) * 0.15;\n"
                + "    sweep = exp(-pow((diag - uSweepPos) * 5.2, 2.0)) * rimMask * 0.65 * uContour;\n"
                + "  }\n"
                + "  half3 rimTint = mix(uAccent.rgb, half3(1.0, 1.0, 1.0), clamp(0.45 - ny * 0.35 + sweep, 0.0, 0.90));\n"
                + "  half3 glowTint = uAccent.rgb;\n"
                + "  float alpha = clamp(outerGlow + rimLight + sweep, 0.0, 0.96);\n"
                + "  half3 outRgb = (glowTint * outerGlow + rimTint * (rimLight + sweep)) / max(alpha, 0.001);\n"
                + "  return half4(outRgb * alpha, alpha);\n"
                + "}\n";

        private CalcCapsuleAgslBridge() {}

        static RuntimeShader create() {
            return new RuntimeShader(AGSL);
        }

        static void bind(Object shaderObj, float w, float h,
                         float left, float top, float right, float bottom,
                         float radius, float contour, float sweepPos, float isDark, int accent) {
            RuntimeShader s = (RuntimeShader) shaderObj;
            s.setFloatUniform("uSize", w, h);
            s.setFloatUniform("uRect", left, top, right, bottom);
            s.setFloatUniform("uRadius", radius);
            s.setFloatUniform("uContour", contour);
            s.setFloatUniform("uSweepPos", sweepPos);
            s.setFloatUniform("uIsDark", isDark);
            s.setColorUniform("uAccent", accent);
        }
    }
}
