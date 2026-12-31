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
import android.graphics.drawable.RippleDrawable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.TextView;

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

        try {
            View view = keyViewRef.get();
            if (view == null || !view.isAttachedToWindow() || !view.isShown()
                    || view.getWindowVisibility() != View.VISIBLE) {
                active = false;
                return;
            }
            float density = view.getResources().getDisplayMetrics().density;
            float radius = resolveKeycapGeometry(getDrawable(), b, view, density,
                    hasInnerBackground, tempOutline, tempOutlineRect, keyRect);

            drawKeyColorEffect(canvas, paint, clipPath, keyRect, radius,
                    mode, c1, c2, p, alphaScale, seed, density);

            requestNextFrame();
        } catch (Throwable ignored) {
            // Issue #83: prevent Android 11 / MIUI Key Colors draw crashes from restarting Gboard
            active = false;
        }
    }

    /**
     * Returns the visual horizontal center of a key view in its own local coordinates,
     * accounting for off-center outer-edge letter keys ('a', 'l') so keyboard-layer effects
     * spawn directly behind the visual keycap rather than the outer touch margin.
     */
    static float resolveVisualCenterX(View keyView) {
        if (keyView == null) {
            return 0f;
        }
        float w = keyView.getWidth();
        float h = keyView.getHeight();
        if (w <= 0f || h <= 0f || w >= h * 2.2f) {
            return w * 0.5f;
        }
        float density = keyView.getResources().getDisplayMetrics().density;
        TextView primary = findPrimaryLetterLabel(keyView);
        if (primary == null || primary.getWidth() <= 0) {
            return w * 0.5f;
        }
        float labelCx = primary.getWidth() * 0.5f;
        View cur = primary;
        while (cur != null && cur != keyView) {
            labelCx += cur.getLeft();
            ViewParent p = cur.getParent();
            cur = (p instanceof View pv) ? pv : null;
        }
        if (cur == keyView && Math.abs(labelCx - w * 0.5f) > 5f * density) {
            return labelCx;
        }
        return w * 0.5f;
    }

    /**
     * Resolves the live visual keycap rectangle and corner radius directly from Gboard's underlying
     * keycap drawable. For keys whose SoftKeyView has no background drawable (such as 'a' and 'l'),
     * reads the exact vertical bounds and corner radius from a sibling key in the same row and
     * aligns the horizontal bounds around the primary letter label.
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
        float resolvedRadius = -1f;
        boolean hasInsetRect = false;

        if (delegate != null && outerBounds != null && !outerBounds.isEmpty()) {
            long outerArea = (long) outerBounds.width() * outerBounds.height();
            Rect bestRect = null;
            float bestRadius = -1f;

            Drawable[] queue = new Drawable[32];
            int head = 0;
            int tail = 0;
            queue[tail++] = delegate;

            while (head < tail) {
                Drawable current = queue[head++];
                if (current == null) {
                    continue;
                }

                Rect candidate = null;
                float candidateRadius = -1f;
                try {
                    outline.setEmpty();
                    current.getOutline(outline);
                    outlineRect.setEmpty();
                    if (outline.getRect(outlineRect) && !outlineRect.isEmpty()) {
                        float r = outline.getRadius();
                        if (Float.isFinite(r) && r >= 0f) {
                            candidateRadius = r;
                            if (resolvedRadius < 0f) {
                                resolvedRadius = r;
                            }
                        }
                        if (!outlineRect.equals(outerBounds) && outerBounds.contains(outlineRect)) {
                            candidate = new Rect(outlineRect);
                        }
                    }
                } catch (Throwable ignored) {
                }

                if (candidate == null) {
                    Rect b = current.getBounds();
                    if (b != null && !b.isEmpty() && !b.equals(outerBounds) && outerBounds.contains(b)) {
                        candidate = b;
                    }
                }

                if (candidate != null && outerArea > 0L) {
                    long area = (long) candidate.width() * candidate.height();
                    if (area * 4L >= outerArea) {
                        if (bestRect == null) {
                            bestRect = new Rect(candidate);
                            if (candidateRadius >= 0f) bestRadius = candidateRadius;
                        } else {
                            boolean similarSize = Math.abs(candidate.width() - bestRect.width()) <= 4f * density
                                    && Math.abs(candidate.height() - bestRect.height()) <= 4f * density;
                            if ((similarSize && candidate.top < bestRect.top)
                                    || (!similarSize && area < (long) bestRect.width() * bestRect.height())) {
                                bestRect.set(candidate);
                                if (candidateRadius >= 0f) bestRadius = candidateRadius;
                            }
                        }
                    }
                }

                if (current instanceof GradientDrawable gd) {
                    float[] radii = null;
                    try {
                        radii = gd.getCornerRadii();
                    } catch (Throwable ignored) {
                        // Android 11 / MIUI GradientDrawable.getCornerRadii() throws NPE when mRadiusArray is null
                    }
                    if (radii != null && radii.length >= 2 && Float.isFinite(radii[0]) && radii[0] >= 0f) {
                        if (resolvedRadius < 0f) resolvedRadius = radii[0];
                    } else {
                        try {
                            float r = gd.getCornerRadius();
                            if (Float.isFinite(r) && r >= 0f && resolvedRadius < 0f) {
                                resolvedRadius = r;
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }

                if (current instanceof DrawableWrapper wrapper) {
                    Drawable inner = wrapper.getDrawable();
                    if (inner != null && inner != current && tail < queue.length) {
                        queue[tail++] = inner;
                    }
                } else if (current instanceof LayerDrawable layer) {
                    int count = layer.getNumberOfLayers();
                    for (int i = count - 1; i >= 0 && tail < queue.length; i--) {
                        if (current instanceof RippleDrawable && layer.getId(i) == android.R.id.mask) {
                            continue;
                        }
                        Drawable child = layer.getDrawable(i);
                        if (child != null && child != current) {
                            queue[tail++] = child;
                        }
                    }
                } else {
                    try {
                        Drawable active = current.getCurrent();
                        if (active != null && active != current && tail < queue.length) {
                            queue[tail++] = active;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }

            if (bestRect != null) {
                outRect.set(bestRect);
                hasInsetRect = true;
                if (bestRadius >= 0f) {
                    resolvedRadius = bestRadius;
                }
            }
        }

        if (hasInsetRect) {
            if (view != null && outerBounds != null && !outerBounds.isEmpty()) {
                int padL = view.getPaddingLeft();
                int padR = view.getPaddingRight();
                if (Math.abs(padL - padR) > 2f * density) {
                    float paddedL = outerBounds.left + padL;
                    float paddedR = outerBounds.right - padR;
                    if (paddedR > paddedL + 4f * density) {
                        outRect.left = Math.max(outRect.left, paddedL);
                        outRect.right = Math.min(outRect.right, paddedR);
                    }
                }
            }
        } else {
            computeKeycapRect(outerBounds, view, density, hasInnerBackground, outRect);
            float siblingRadius = applySiblingRowMetrics(view, outRect, outline, outlineRect);
            if (resolvedRadius < 0f && siblingRadius >= 0f) {
                resolvedRadius = siblingRadius;
            }
        }

        alignOuterKeycapToPrimaryLabel(view, outRect, density);

        float maxR = Math.min(outRect.width(), outRect.height()) * 0.5f;
        if (resolvedRadius >= 0f) {
            return Math.min(resolvedRadius, maxR);
        }
        return Math.min(outRect.height() * 0.14f, 7.0f * density);
    }

    /**
     * When a key (such as 'a' or 'l') has no background Drawable on its SoftKeyView,
     * borrows the exact vertical top/bottom bounds and corner radius from a sibling key
     * in the same LinearLayout row.
     */
    private static float applySiblingRowMetrics(
            View view, RectF outRect, Outline outline, Rect outlineRect) {
        if (view == null || !(view.getParent() instanceof ViewGroup parent)) {
            return -1f;
        }
        int vh = view.getHeight();
        if (vh <= 0) {
            return -1f;
        }
        int count = parent.getChildCount();
        for (int i = 0; i < count; i++) {
            View sibling = parent.getChildAt(i);
            if (sibling == null || sibling == view || sibling.getVisibility() != View.VISIBLE) {
                continue;
            }
            if (sibling.getHeight() != vh || sibling.getWidth() <= 0) {
                continue;
            }
            Drawable bg = sibling.getBackground();
            if (bg instanceof GboardKeyCapEffectDrawable cap) {
                bg = cap.getDelegate();
            }
            if (bg == null) {
                continue;
            }
            try {
                outline.setEmpty();
                bg.getOutline(outline);
                outlineRect.setEmpty();
                if (outline.getRect(outlineRect) && !outlineRect.isEmpty()
                        && (outlineRect.top > 0 || outlineRect.bottom < vh)) {
                    outRect.top = outlineRect.top;
                    outRect.bottom = outlineRect.bottom;
                    float r = outline.getRadius();
                    return (Float.isFinite(r) && r >= 0f) ? r : -1f;
                }
            } catch (Throwable ignored) {
            }
        }
        return -1f;
    }

    /**
     * On QWERTY outer-edge letter keys ('a', 'l'), Gboard widens the touch container on the
     * screen-edge side while keeping the visual keycap (and its centered letter label) narrow.
     * When the primary letter label is significantly off-center inside outRect, mirror the
     * inner-side half-width around the label center so the effect hugs the visual keycap.
     */
    private static void alignOuterKeycapToPrimaryLabel(View view, RectF outRect, float density) {
        if (view == null || outRect.width() <= 0f || outRect.height() <= 0f) {
            return;
        }
        if (outRect.width() >= outRect.height() * 2.2f) {
            return;
        }
        TextView primary = findPrimaryLetterLabel(view);
        if (primary == null || primary.getWidth() <= 0) {
            return;
        }
        float labelCx = primary.getWidth() * 0.5f;
        View cur = primary;
        while (cur != null && cur != view) {
            labelCx += cur.getLeft();
            ViewParent p = cur.getParent();
            cur = (p instanceof View pv) ? pv : null;
        }
        if (cur != view) {
            return;
        }
        float rectCx = outRect.centerX();
        float delta = labelCx - rectCx;
        float threshold = 5f * density;
        if (delta > threshold) {
            // Right-aligned visual keycap (e.g. 'a' on the left edge)
            float halfW = outRect.right - labelCx;
            if (halfW > 8f * density && halfW * 2f < outRect.width() - threshold) {
                outRect.left = Math.max(outRect.left, labelCx - halfW);
            }
        } else if (delta < -threshold) {
            // Left-aligned visual keycap (e.g. 'l' on the right edge)
            float halfW = labelCx - outRect.left;
            if (halfW > 8f * density && halfW * 2f < outRect.width() - threshold) {
                outRect.right = Math.min(outRect.right, labelCx + halfW);
            }
        }
    }

    private static TextView findPrimaryLetterLabel(View root) {
        TextView best = null;
        float bestSize = -1f;
        View[] stack = new View[24];
        int sp = 0;
        stack[sp++] = root;
        while (sp > 0) {
            View v = stack[--sp];
            if (v == null || v.getVisibility() != View.VISIBLE) {
                continue;
            }
            if (v instanceof TextView tv) {
                CharSequence text = tv.getText();
                if (text != null && text.length() >= 1 && text.length() <= 3 && tv.getWidth() > 0) {
                    float size = tv.getTextSize();
                    if (size > bestSize) {
                        bestSize = size;
                        best = tv;
                    }
                }
            } else if (v instanceof ViewGroup group) {
                for (int i = group.getChildCount() - 1; i >= 0 && sp < stack.length; i--) {
                    stack[sp++] = group.getChildAt(i);
                }
            }
        }
        return best;
    }

    private static void computeKeycapRect(
            Rect b, View view, float density, boolean hasInnerBackground, RectF out) {
        float l = b.left;
        float t = b.top;
        float r = b.right;
        float bt = b.bottom;
        if (view != null) {
            l += view.getPaddingLeft();
            t += view.getPaddingTop();
            r -= view.getPaddingRight();
            bt -= view.getPaddingBottom();
            if (!hasInnerBackground) {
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
        }
        out.set(l, t, r, bt);
    }

    private void requestNextFrame() {
        View view = keyViewRef.get();
        if (view != null && view.isAttachedToWindow() && view.isShown()
                && view.getWindowVisibility() == View.VISIBLE) {
            view.postInvalidateOnAnimation();
        } else {
            active = false;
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
            case GboardKeyEffectsSettings.KEY_COLOR_GRADIENT_TOP: {
                // 7. Top-down Soft Gradient: color starts at the top edge and fades to transparent at bottom
                int aTop = clampAlpha(235 * fade * alphaScale);
                int aMid = clampAlpha(120 * fade * alphaScale);
                paint.setShader(new LinearGradient(
                        rect.centerX(), rect.top, rect.centerX(), rect.bottom,
                        new int[] {withAlpha(c1, aTop), withAlpha(c2, aMid), 0},
                        new float[] {0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
                canvas.drawRoundRect(rect, radius, radius, paint);
                paint.setShader(null);
                break;
            }
            case GboardKeyEffectsSettings.KEY_COLOR_BORDER: {
                // 6. Glowing Neon Border flush with the keycap perimeter
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(withAlpha(c1, clampAlpha(45 * fade * alphaScale)));
                canvas.drawRoundRect(rect, radius, radius, paint);

                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(2f, 4.2f * density));
                paint.setColor(withAlpha(c1, clampAlpha(110 * fade * alphaScale)));
                canvas.drawRoundRect(rect, radius, radius, paint);

                float inset = Math.max(0.75f, 0.9f * density);
                RectF inner = new RectF(rect.left + inset, rect.top + inset,
                        rect.right - inset, rect.bottom - inset);
                if (inner.width() > 0f && inner.height() > 0f) {
                    paint.setStrokeWidth(Math.max(1.5f, 1.8f * density));
                    paint.setColor(withAlpha(c1, clampAlpha(245 * fade * alphaScale)));
                    float innerRadius = radius <= 0.5f ? 0f : Math.max(0f, radius - inset);
                    canvas.drawRoundRect(inner, innerRadius, innerRadius, paint);
                }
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
