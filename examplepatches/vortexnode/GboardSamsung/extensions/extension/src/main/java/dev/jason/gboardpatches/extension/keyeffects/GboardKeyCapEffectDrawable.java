package dev.jason.gboardpatches.extension.keyeffects;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.SystemClock;
import android.view.View;

import java.lang.ref.WeakReference;

/**
 * Custom animated Drawable attached as the background of a pressed SoftKeyView (or its inner
 * keycap background view) so all 6 Keys Cafe Key Color effects render ON the keycap and UNDER
 * the crisp key label, while moving in 100% lockstep with Key Motion transforms!
 */
public final class GboardKeyCapEffectDrawable extends DrawableWrapper {
    private static final long DURATION_MS = 460L;

    private final WeakReference<View> keyViewRef;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF keyRect = new RectF();
    private final Rect tempOutlineRect = new Rect();
    private final Outline tempOutline = new Outline();
    private final Path clipPath = new Path();

    private boolean active = false;
    private int mode = GboardKeyEffectsSettings.KEY_COLOR_OFF;
    private int c1;
    private int c2;
    private float alphaScale = 1f;
    private long startMs = 0L;
    private long seed = 0L;
    private boolean hasInnerBackground = false;

    public GboardKeyCapEffectDrawable(Drawable delegate, View keyView, boolean hasInnerBackground) {
        super(delegate);
        this.keyViewRef = new WeakReference<>(keyView);
        this.hasInnerBackground = hasInnerBackground;
    }

    public Drawable getDelegate() {
        return getDrawable();
    }

    public void trigger(int mode, int c1, int c2, int intensity) {
        if (mode == GboardKeyEffectsSettings.KEY_COLOR_OFF) {
            this.active = false;
            return;
        }
        this.mode = mode;
        this.c1 = c1;
        this.c2 = c2;
        this.alphaScale = Math.max(0.2f, Math.min(1.0f, intensity / 100f));
        this.startMs = SystemClock.uptimeMillis();
        this.seed = this.startMs ^ (c1 * 31L);
        this.active = true;
        requestNextFrame();
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        super.draw(canvas);
        if (!active) {
            return;
        }
        long now = SystemClock.uptimeMillis();
        float p = (now - startMs) / (float) DURATION_MS;
        if (p >= 1f) {
            active = false;
            return;
        }
        if (p < 0f) p = 0f;

        View view = keyViewRef.get();
        float density = view != null ? view.getResources().getDisplayMetrics().density : 3f;
        float radius = resolveKeycapGeometry(getDrawable(), b, view, density,
                hasInnerBackground, tempOutline, tempOutlineRect, keyRect);

        drawKeyColorEffect(canvas, paint, clipPath, keyRect, radius,
                mode, c1, c2, p, alphaScale, seed, density);

        requestNextFrame();
    }

    /**
     * Resolves the live visual keycap rectangle and corner radius directly from Gboard's underlying
     * keycap drawable (supporting InsetDrawable, GradientDrawable, StateListDrawable, square keys,
     * rounded keys, pill/circle action keys, and dynamically resized keyboards).
     */
    static float resolveKeycapGeometry(
            Drawable delegate,
            Rect outerBounds,
            View view,
            float density,
            boolean hasInnerBackground,
            Outline outline,
            Rect outlineRect,
            RectF outRect) {
        if (delegate != null && outerBounds != null && !outerBounds.isEmpty()) {
            try {
                outline.setEmpty();
                delegate.getOutline(outline);
                outlineRect.setEmpty();
                if (outline.getRect(outlineRect) && !outlineRect.isEmpty()) {
                    outRect.set(outlineRect);
                    float maxR = Math.min(outRect.width(), outRect.height()) * 0.5f;
                    float r = outline.getRadius();
                    if (Float.isFinite(r) && r >= 0f) {
                        return Math.min(r, maxR);
                    }
                    return Math.min(outRect.height() * 0.24f, 8.5f * density);
                }
            } catch (Throwable ignored) {
                // Fall back to direct drawable unwrapping.
            }

            Drawable unwrapped = unwrapKeycapDrawable(delegate);
            if (unwrapped instanceof GradientDrawable gd) {
                Rect inner = gd.getBounds();
                if (inner != null && !inner.isEmpty()) {
                    outRect.set(inner);
                } else {
                    computeKeycapRect(outerBounds, view, density, hasInnerBackground, outRect);
                }
                float maxR = Math.min(outRect.width(), outRect.height()) * 0.5f;
                float[] radii = gd.getCornerRadii();
                if (radii != null && radii.length >= 2 && Float.isFinite(radii[0]) && radii[0] >= 0f) {
                    return Math.min(radii[0], maxR);
                }
                float r = gd.getCornerRadius();
                if (Float.isFinite(r) && r >= 0f) {
                    return Math.min(r, maxR);
                }
                return Math.min(outRect.height() * 0.24f, 8.5f * density);
            }
        }
        computeKeycapRect(outerBounds, view, density, hasInnerBackground, outRect);
        return Math.min(outRect.height() * 0.24f, 8.5f * density);
    }

    private static Drawable unwrapKeycapDrawable(Drawable drawable) {
        Drawable current = drawable;
        for (int depth = 0; depth < 16 && current != null; depth++) {
            if (current instanceof DrawableWrapper wrapper) {
                Drawable inner = wrapper.getDrawable();
                if (inner == null || inner == current) break;
                current = inner;
                continue;
            }
            if (current instanceof LayerDrawable layer && layer.getNumberOfLayers() > 0) {
                Drawable first = layer.getDrawable(0);
                if (first == null || first == current) break;
                current = first;
                continue;
            }
            Drawable active = current.getCurrent();
            if (active != null && active != current) {
                current = active;
                continue;
            }
            break;
        }
        return current;
    }

    private static void computeKeycapRect(
            Rect b, View view, float density, boolean hasInnerBackground, RectF out) {
        float l = b.left;
        float t = b.top;
        float r = b.right;
        float bt = b.bottom;
        if (!hasInnerBackground && view != null) {
            // Strip SoftKeyView outer touch padding so keycap color fits strictly inside the visual keycap
            l += view.getPaddingLeft();
            t += view.getPaddingTop();
            r -= view.getPaddingRight();
            bt -= view.getPaddingBottom();
            float w = r - l;
            float h = bt - t;
            float insetX = Math.min(w * 0.08f, 2.5f * density);
            float insetY = Math.min(h * 0.12f, 5.0f * density);
            if (w > h * 2.2f) {
                insetY = Math.min(h * 0.16f, 6.5f * density);
            }
            if (w > insetX * 2f && h > insetY * 2f) {
                l += insetX;
                t += insetY;
                r -= insetX;
                bt -= insetY;
            }
        }
        out.set(l, t, r, bt);
    }

    private void requestNextFrame() {
        View view = keyViewRef.get();
        if (view != null && view.isAttachedToWindow()) {
            view.postInvalidateOnAnimation();
        } else {
            invalidateSelf();
        }
    }



    /**
     * Shared renderer for all 6 Keys Cafe Key Color effects.
     * Used by BOTH the real Gboard keycap AND the Settings Studio preview/tiles.
     */
    public static void drawKeyColorEffect(
            Canvas canvas,
            Paint paint,
            Path clipPath,
            RectF rect,
            float radius,
            int mode,
            int c1,
            int c2,
            float progress,
            float alphaScale,
            long seed,
            float density) {
        if (rect.width() <= 1f || rect.height() <= 1f) {
            return;
        }
        float fade = (float) Math.pow(1f - progress, 1.25);
        float easeOut = 1f - (1f - progress) * (1f - progress);
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);

        int save = canvas.save();
        clipPath.reset();
        clipPath.addRoundRect(rect, radius, radius, Path.Direction.CW);
        canvas.clipPath(clipPath);

        switch (mode) {
            case GboardKeyEffectsSettings.KEY_COLOR_PAW: {
                // 1. Paw Prints: cute colorful paw prints stamped on the keycap (exact Keys Cafe #1)
                int pawAlpha = clampAlpha(225 * fade * alphaScale);
                float unit = Math.min(rect.width(), rect.height());
                float scale = 0.72f + 0.34f * easeOut;
                // First paw bottom-left
                drawPawPrint(canvas, paint,
                        rect.left + rect.width() * 0.28f,
                        rect.top + rect.height() * 0.68f,
                        unit * 0.22f * scale, -22f, withAlpha(c1, pawAlpha));
                // Second paw top-right (slightly delayed)
                if (progress > 0.08f) {
                    drawPawPrint(canvas, paint,
                            rect.left + rect.width() * 0.72f,
                            rect.top + rect.height() * 0.32f,
                            unit * 0.19f * scale, 18f, withAlpha(c2, clampAlpha(195 * fade * alphaScale)));
                }
                break;
            }
            case GboardKeyEffectsSettings.KEY_COLOR_SOLID: {
                // 2. Solid Key Fill: crisp vivid fill of the entire keycap behind the letter
                paint.setColor(withAlpha(c1, clampAlpha(220 * fade * alphaScale)));
                canvas.drawRoundRect(rect, radius, radius, paint);
                break;
            }
            case GboardKeyEffectsSettings.KEY_COLOR_WATERCOLOR: {
                // 3. Watercolor on Key: overlapping soft painterly brush blotches inside the keycap
                float w = rect.width();
                float h = rect.height();
                float r1 = Math.max(w, h) * (0.48f + 0.35f * easeOut);
                float r2 = Math.max(w, h) * (0.40f + 0.32f * easeOut);
                int a1 = clampAlpha(215 * fade * alphaScale);
                int a2 = clampAlpha(195 * fade * alphaScale);
                paint.setShader(new RadialGradient(
                        rect.left + w * 0.32f, rect.top + h * 0.35f, Math.max(1f, r1),
                        new int[] {withAlpha(c1, a1), withAlpha(c1, a1 / 2), 0},
                        new float[] {0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
                canvas.drawCircle(rect.left + w * 0.32f, rect.top + h * 0.35f, r1, paint);

                paint.setShader(new RadialGradient(
                        rect.left + w * 0.72f, rect.top + h * 0.68f, Math.max(1f, r2),
                        new int[] {withAlpha(c2, a2), withAlpha(c2, a2 / 2), 0},
                        new float[] {0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
                canvas.drawCircle(rect.left + w * 0.72f, rect.top + h * 0.68f, r2, paint);
                paint.setShader(null);
                break;
            }
            case GboardKeyEffectsSettings.KEY_COLOR_INK_DROP: {
                // 4. Center Ink Drop: circular drop expands smoothly from keycap center to edges
                float maxR = (float) Math.hypot(rect.width(), rect.height()) * 0.62f;
                float r = Math.max(1f, maxR * (0.18f + 0.92f * easeOut));
                int a = clampAlpha(225 * fade * alphaScale);
                paint.setShader(new RadialGradient(
                        rect.centerX(), rect.centerY(), r,
                        new int[] {withAlpha(c1, a), withAlpha(c2, (int) (a * 0.72f)), 0},
                        new float[] {0f, 0.70f, 1f}, Shader.TileMode.CLAMP));
                canvas.drawCircle(rect.centerX(), rect.centerY(), r, paint);
                paint.setShader(null);
                break;
            }
            case GboardKeyEffectsSettings.KEY_COLOR_GRADIENT: {
                // 5. Bottom-up Soft Gradient: color rises smoothly from the bottom edge of the keycap
                int aBot = clampAlpha(235 * fade * alphaScale);
                int aMid = clampAlpha(120 * fade * alphaScale);
                paint.setShader(new LinearGradient(
                        rect.centerX(), rect.bottom, rect.centerX(), rect.top,
                        new int[] {withAlpha(c1, aBot), withAlpha(c2, aMid), 0},
                        new float[] {0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
                canvas.drawRoundRect(rect, radius, radius, paint);
                paint.setShader(null);
                break;
            }
            case GboardKeyEffectsSettings.KEY_COLOR_BORDER: {
                // 6. Glowing Neon Border hugging the keycap perimeter
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(withAlpha(c1, clampAlpha(45 * fade * alphaScale)));
                canvas.drawRoundRect(rect, radius, radius, paint);

                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(2f, 4.5f * density));
                paint.setColor(withAlpha(c1, clampAlpha(110 * fade * alphaScale)));
                canvas.drawRoundRect(rect, radius, radius, paint);

                float inset = Math.max(1f, 1.3f * density);
                RectF inner = new RectF(rect.left + inset, rect.top + inset,
                        rect.right - inset, rect.bottom - inset);
                paint.setStrokeWidth(Math.max(1.5f, 2.2f * density));
                paint.setColor(withAlpha(c1, clampAlpha(245 * fade * alphaScale)));
                float innerRadius = radius <= 0.5f ? 0f : Math.max(0f, radius - inset);
                canvas.drawRoundRect(inner, innerRadius, innerRadius, paint);
                paint.setStyle(Paint.Style.FILL);
                break;
            }
            default:
                break;
        }

        canvas.restoreToCount(save);
    }

    private static void drawPawPrint(Canvas canvas, Paint paint, float cx, float cy,
                                     float size, float rotateDeg, int color) {
        int save = canvas.save();
        canvas.translate(cx, cy);
        canvas.rotate(rotateDeg);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        // Main pad
        canvas.drawOval(-size * 0.52f, -size * 0.15f, size * 0.52f, size * 0.62f, paint);
        // 4 toes
        float toeR = size * 0.22f;
        canvas.drawCircle(-size * 0.52f, -size * 0.36f, toeR, paint);
        canvas.drawCircle(-size * 0.18f, -size * 0.60f, toeR, paint);
        canvas.drawCircle(size * 0.18f, -size * 0.60f, toeR, paint);
        canvas.drawCircle(size * 0.52f, -size * 0.36f, toeR, paint);
        canvas.restoreToCount(save);
    }

    private static int clampAlpha(float a) {
        return Math.max(0, Math.min(255, Math.round(a)));
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (Math.max(0, Math.min(255, alpha)) << 24);
    }
}
