package app.southstar21.extension.instagram.liquidglass;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/**
 * A small piece of glass on the share sheet: the search field (a capsule) and the round
 * share action buttons. The panel behind it is already blurred glass, so this is a light
 * translucent fill with a fine rim lit from the top, and a little brighter while pressed.
 * Fully rounded: a square view gives a circle.
 */
final class ShareCapsuleDrawable extends Drawable implements Drawable.Callback {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Matrix matrix = new Matrix();
    private final float stroke;
    private final Rect insets;
    private LinearGradient rimShader;
    private boolean rimDark;
    private boolean dark;
    private boolean pressed;
    /** The sheet's glass, whose Milk and Rim light (see GlassLook) scale the fill and rim alphas. */
    private final ShareGlassDrawable look;
    /** The Rim light the rim gradient was made with. */
    private float rimFor = Float.NaN;

    /**
     * @param insets where the replaced background drew its shape inside the view
     * @param look   the sheet's glass, for its look
     */
    ShareCapsuleDrawable(float density, boolean dark, Rect insets, ShareGlassDrawable look) {
        this.insets = new Rect(insets);
        this.dark = dark;
        this.look = look;
        stroke = Math.max(1f, 0.8f * density);
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(stroke);
    }

    /** The flat shape drawn in place of glass in Material 3 Expressive, or null. */
    private Drawable flat;

    /** {@code shape} in place of a capsule. */
    static ShareCapsuleDrawable flat(float density, Drawable shape) {
        ShareCapsuleDrawable d = new ShareCapsuleDrawable(density, false, new Rect(), null);
        d.flat = shape;
        shape.setCallback(d);
        return d;
    }

    /** A flat capsule in {@code color}, with no glass behind it. */
    static ShareCapsuleDrawable flat(float density, int color, Rect insets) {
        return flat(density, new ExpressiveTile(color, 0f, 1000 * density, 14 * density, new Rect(insets)));
    }

    /**
     * The background this capsule replaced, drawn instead whenever Instagram gives it a color
     * (it colors the discs of some apps' buttons after they are shown), or null.
     */
    private Drawable original;

    void setOriginal(Drawable original) {
        this.original = original;
        if (original != null) {
            original.setCallback(this);
            original.setState(getState());
            original.setAlpha(alpha);
        }
    }

    /** Whether Instagram's own disc shows, in its app's color. */
    boolean showsOriginal() {
        return original != null && (colored || !ShareSheetGlass.isGrey(original));
    }

    Drawable original() {
        return original;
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

    void setDark(boolean dark) {
        if (this.dark == dark) return;
        this.dark = dark;
        invalidateSelf();
    }

    /** Whether a finger is on it, whatever it looks like now. */
    boolean held() {
        for (int s : getState()) if (s == android.R.attr.state_pressed) return true;
        return false;
    }

    @Override
    public boolean isStateful() {
        return true;
    }

    @Override
    protected boolean onStateChange(int[] state) {
        // Instagram's colored disc shows its own press while it's drawn instead.
        boolean changed = original != null && original.isStateful() && original.setState(state);
        if (flat != null) return flat.setState(state) || changed;
        boolean now = false;
        for (int s : state) {
            if (s == android.R.attr.state_pressed) now = true;
        }
        if (now == pressed) {
            if (changed) invalidateSelf();
            return changed;
        }
        pressed = now;
        invalidateSelf();
        return true;
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        if (b.isEmpty()) return;
        if (showsOriginal()) {
            original.setBounds(b);
            original.draw(canvas);
            return;
        }
        if (flat != null) {
            flat.setBounds(b);
            flat.draw(canvas);
            return;
        }
        look.syncLook();
        float milk = look.milk;
        float r;
        int fillColor = dark
                ? Color.argb(GlassLook.alpha((pressed ? 0x40 : 0x26) * milk), 0xFF, 0xFF, 0xFF)
                : Color.argb(GlassLook.alpha((pressed ? 0x30 : 0x18) * milk), 0x00, 0x00, 0x00);
        fill.setColor(fillColor);
        fill.setAlpha(fill.getAlpha() * alpha / 255);
        float left = b.left + insets.left, right = b.right - insets.right;
        float top = b.top + insets.top, bottom = b.bottom - insets.bottom;
        if (right <= left || bottom <= top) return;
        r = Math.min(right - left, bottom - top) / 2f;
        rect.set(left, top, right, bottom);
        canvas.drawRoundRect(rect, r, r, fill);

        float rimLight = look.rim;
        if (rimShader == null || rimDark != dark || rimFor != rimLight) {
            rimDark = dark;
            rimFor = rimLight;
            int rimTop = Color.argb(GlassLook.alpha((dark ? 0x60 : 0xF0) * rimLight), 0xFF, 0xFF, 0xFF);
            int mid = Color.argb(GlassLook.alpha((dark ? 0x14 : 0x60) * rimLight), 0xFF, 0xFF, 0xFF);
            int rimBottom = Color.argb(GlassLook.alpha((dark ? 0x4A : 0xC0) * rimLight), 0xFF, 0xFF, 0xFF);
            rimShader = new LinearGradient(0, 0, 0, 1, new int[]{rimTop, mid, rimBottom},
                    new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP);
            rim.setShader(rimShader);
        }
        matrix.setScale(1f, bottom - top);
        matrix.postTranslate(0f, top);
        rimShader.setLocalMatrix(matrix);
        rim.setAlpha(alpha);
        float half = stroke / 2f;
        rect.set(left + half, top + half, right - half, bottom - half);
        canvas.drawRoundRect(rect, r - half, r - half, rim);
    }

    /** The alpha the view gives its background (0 to 255), on the glass and on the original alike. */
    private int alpha = 0xFF;

    @Override
    public void setAlpha(int alpha) {
        if (this.alpha == alpha) return;
        this.alpha = alpha;
        if (original != null) original.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public int getAlpha() {
        return alpha;
    }

    /** Instagram colored the disc (with a tint or a color filter): the original shows instead. */
    private boolean colored;

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        if (original == null) return;
        original.setColorFilter(colorFilter);
        colored = colorFilter != null;
        invalidateSelf();
    }

    @Override
    public void setTintList(android.content.res.ColorStateList tint) {
        if (original == null) return;
        original.setTintList(tint);
        colored = tint != null && !ShareSheetGlass.isGreyTint(tint);
        invalidateSelf();
    }

    @Override
    public void setTintBlendMode(android.graphics.BlendMode mode) {
        if (original != null) original.setTintBlendMode(mode);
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
