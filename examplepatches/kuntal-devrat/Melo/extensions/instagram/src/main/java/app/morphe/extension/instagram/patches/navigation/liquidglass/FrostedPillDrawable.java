package app.morphe.extension.instagram.patches.navigation.liquidglass;

import android.annotation.SuppressLint;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;

/**
 * Reusable iOS 26 style frosted glass pill or circle drawable for UI elements outside the bottom
 * navbar (Explore & inbox search bars, DM thread composer, Story reply bar & action discs,
 * secondary header icon circles, and carousel/mute badges).
 * <p>
 * Renders an optional live-blurred backdrop {@link RenderNode} clipped to the capsule when supplied
 * on Android 12+, overlaid with an adaptive translucent fill, top glass sheen, pressed feedback,
 * and a directional specular rim gradient.
 */
final class FrostedPillDrawable extends Drawable implements Drawable.Callback {
    private final float density;
    private final boolean circle;
    private final boolean mediaSurface;
    private final Rect insets = new Rect();

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path clipPath = new Path();
    private final Matrix matrix = new Matrix();

    private LinearGradient rimShader;
    private LinearGradient sheenShader;
    private boolean shaderDark;
    private float rimVersion = Float.NaN;

    private final float strokeWidth;
    private float diameterPx;
    private float customCornerDp = -1f;
    private boolean dark = true;
    private boolean pressed;
    private float reveal = 1f;

    private Drawable original;
    private RenderNode backdropNode;
    private boolean hasBackdropBlur;
    private float backdropOffsetX;
    private float backdropOffsetY;
    private float backdropScale = 1f;

    /**
     * @param circle       true to draw a centered circle (sized by {@link #setDiameterPx(float)} or min side)
     * @param mediaSurface true for pills sitting over raw photos/videos/stories (uses higher-contrast dark glass)
     */
    FrostedPillDrawable(float density, boolean circle, boolean mediaSurface) {
        this.density = density;
        this.circle = circle;
        this.mediaSurface = mediaSurface;
        this.strokeWidth = Math.max(1f, 0.85f * density);
        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setStrokeWidth(strokeWidth);
        outerPaint.setStyle(Paint.Style.STROKE);
        outerPaint.setStrokeWidth(Math.max(1f, 0.5f * density));
    }

    void setOriginal(Drawable original) {
        this.original = original;
        if (original != null) original.setCallback(this);
    }

    Drawable original() {
        return original;
    }

    void setInsets(Rect r) {
        if (r == null) insets.setEmpty();
        else insets.set(r);
    }

    void setDiameterPx(float diameterPx) {
        if (Math.abs(this.diameterPx - diameterPx) < 0.25f) return;
        this.diameterPx = diameterPx;
        invalidateSelf();
    }

    void setCornerDp(float cornerDp) {
        if (Math.abs(this.customCornerDp - cornerDp) < 0.1f) return;
        this.customCornerDp = cornerDp;
        invalidateSelf();
    }

    void setDark(boolean dark) {
        if (this.dark == dark) return;
        this.dark = dark;
        invalidateSelf();
    }

    void setReveal(float reveal) {
        float clamped = Math.max(0f, Math.min(1f, reveal));
        if (Math.abs(this.reveal - clamped) < 0.01f) return;
        this.reveal = clamped;
        invalidateSelf();
    }

    /** Attaches a pre-recorded, blurred RenderNode (in this drawable's coordinate space via offsets). */
    @SuppressLint("NewApi")
    void setBackdropNode(RenderNode node, boolean active, float offsetX, float offsetY) {
        setBackdropNode(node, active, offsetX, offsetY, 1f);
    }

    @SuppressLint("NewApi")
    void setBackdropNode(RenderNode node, boolean active, float offsetX, float offsetY, float scale) {
        this.backdropNode = node;
        this.hasBackdropBlur = active && node != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
        this.backdropOffsetX = offsetX;
        this.backdropOffsetY = offsetY;
        this.backdropScale = scale > 0f ? scale : 1f;
    }

    @Override
    public boolean isStateful() {
        return true;
    }

    @Override
    protected boolean onStateChange(int[] state) {
        boolean now = false;
        for (int s : state) {
            if (s == android.R.attr.state_pressed) {
                now = true;
                break;
            }
        }
        if (now == pressed) return false;
        pressed = now;
        invalidateSelf();
        return true;
    }

    @Override
    @SuppressLint("NewApi")
    public void draw(Canvas canvas) {
        if (reveal <= 0.01f) return;
        Rect b = getBounds();
        if (b.isEmpty()) return;

        float left = b.left + insets.left;
        float top = b.top + insets.top;
        float right = b.right - insets.right;
        float bottom = b.bottom - insets.bottom;
        if (right <= left || bottom <= top) return;

        if (circle) {
            float d = diameterPx > 0f ? Math.min(diameterPx, Math.min(right - left, bottom - top))
                    : Math.min(right - left, bottom - top);
            float cx = (left + right) / 2f;
            float cy = (top + bottom) / 2f;
            float r = d / 2f;
            rect.set(cx - r, cy - r, cx + r, cy + r);
        } else {
            rect.set(left, top, right, bottom);
        }

        float w = rect.width();
        float h = rect.height();
        if (w <= 1f || h <= 1f) return;
        float radius = circle
                ? Math.min(w, h) / 2f
                : customCornerDp > 0f ? Math.min(Math.min(w, h) / 2f, customCornerDp * density)
                : Math.min(w, h) / 2f;

        if (hasBackdropBlur && backdropNode != null && canvas.isHardwareAccelerated()) {
            int save = canvas.save();
            clipPath.reset();
            clipPath.addRoundRect(rect, radius, radius, Path.Direction.CW);
            canvas.clipPath(clipPath);
            canvas.translate(-backdropOffsetX, -backdropOffsetY);
            if (backdropScale != 1f) {
                float inv = 1f / backdropScale;
                canvas.scale(inv, inv);
            }
            canvas.drawRenderNode(backdropNode);
            canvas.restoreToCount(save);
        }

        int fillColor = computeFillColor();
        fillPaint.setColor(scaleAlpha(fillColor, reveal));
        canvas.drawRoundRect(rect, radius, radius, fillPaint);

        ensureShaders();
        matrix.setScale(1f, h);
        matrix.postTranslate(0f, rect.top);
        sheenShader.setLocalMatrix(matrix);
        sheenPaint.setAlpha(Math.round(255 * reveal));
        canvas.drawRoundRect(rect, radius, radius, sheenPaint);

        if (!dark && !mediaSurface) {
            outerPaint.setColor(scaleAlpha(0x16000000, reveal));
            canvas.drawRoundRect(rect, radius, radius, outerPaint);
        }

        rimShader.setLocalMatrix(matrix);
        rimPaint.setAlpha(Math.round(255 * reveal));
        float half = strokeWidth / 2f;
        rect.inset(half, half);
        canvas.drawRoundRect(rect, Math.max(0f, radius - half), Math.max(0f, radius - half), rimPaint);
    }

    private int computeFillColor() {
        if (mediaSurface) {
            int alpha = hasBackdropBlur ? (pressed ? 0x8E : 0x74) : (pressed ? 0x9E : 0x7E);
            return Color.argb(alpha, 16, 18, 22);
        }
        if (dark) {
            int alpha = hasBackdropBlur ? (pressed ? 0x6A : 0x4E) : (pressed ? 0x56 : 0x3E);
            return Color.argb(alpha, 18, 20, 26);
        }
        int alpha = hasBackdropBlur ? (pressed ? 0xA8 : 0x86) : (pressed ? 0xCC : 0xA6);
        return Color.argb(alpha, 255, 255, 255);
    }

    private void ensureShaders() {
        float rimScale = GlassLook.rim(GlassLook.SHEET);
        boolean darkLook = dark || mediaSurface;
        if (rimShader != null && sheenShader != null && shaderDark == darkLook && rimVersion == rimScale) {
            return;
        }
        shaderDark = darkLook;
        rimVersion = rimScale;

        int rimTop = Color.argb(GlassLook.alpha((darkLook ? 0x76 : 0xFA) * rimScale), 255, 255, 255);
        int rimMid = Color.argb(GlassLook.alpha((darkLook ? 0x16 : 0x4C) * rimScale), 255, 255, 255);
        int rimBot = Color.argb(GlassLook.alpha((darkLook ? 0x48 : 0xC8) * rimScale), 255, 255, 255);
        rimShader = new LinearGradient(0f, 0f, 0f, 1f,
                new int[]{rimTop, rimMid, rimBot}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP);
        rimPaint.setShader(rimShader);

        int sheenTop = Color.argb(GlassLook.alpha((darkLook ? 0x1E : 0x50) * rimScale), 255, 255, 255);
        sheenShader = new LinearGradient(0f, 0f, 0f, 1f,
                new int[]{sheenTop, Color.TRANSPARENT}, new float[]{0f, 0.55f}, Shader.TileMode.CLAMP);
        sheenPaint.setShader(sheenShader);
    }

    private static int scaleAlpha(int color, float scale) {
        int a = Math.round(Color.alpha(color) * scale);
        return Color.argb(Math.max(0, Math.min(255, a)), Color.red(color), Color.green(color), Color.blue(color));
    }

    static Rect opticalInsets(Drawable bg) {
        if (bg == null) return null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && bg instanceof android.graphics.drawable.InsetDrawable) {
            android.graphics.Insets in = ((android.graphics.drawable.InsetDrawable) bg).getOpticalInsets();
            return new Rect(in.left, in.top, in.right, in.bottom);
        }
        Rect padding = new Rect();
        bg.getPadding(padding);
        return null;
    }

    static void setBackgroundKeepingPadding(View v, Drawable background) {
        int l = v.getPaddingLeft();
        int t = v.getPaddingTop();
        int r = v.getPaddingRight();
        int b = v.getPaddingBottom();
        v.setBackground(background);
        v.setPadding(l, t, r, b);
    }

    @Override
    public void invalidateDrawable(Drawable who) {
        invalidateSelf();
    }

    @Override
    public void scheduleDrawable(Drawable who, Runnable what, long when) {
        scheduleSelf(what, when);
    }

    @Override
    public void unscheduleDrawable(Drawable who, Runnable what) {
        unscheduleSelf(what);
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
    }

    @Override
    public void setTintList(ColorStateList tint) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    @Override
    public boolean getPadding(Rect padding) {
        padding.set(0, 0, 0, 0);
        return false;
    }
}
