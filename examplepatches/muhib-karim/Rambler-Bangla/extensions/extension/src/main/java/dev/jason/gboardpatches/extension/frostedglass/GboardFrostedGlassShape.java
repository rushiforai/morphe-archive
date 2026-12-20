package dev.jason.gboardpatches.extension.frostedglass;

import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;

final class GboardFrostedGlassShape {
    final Rect bounds; final float topLeft, topRight, bottomLeft, bottomRight;

    private GboardFrostedGlassShape(Rect bounds, float tl, float tr, float bl, float br) {
        this.bounds = new Rect(bounds); topLeft = tl; topRight = tr; bottomLeft = bl; bottomRight = br;
    }

    static GboardFrostedGlassShape rectangle(Rect bounds) { return new GboardFrostedGlassShape(bounds, 0, 0, 0, 0); }

    static GboardFrostedGlassShape resolve(View view, Drawable original) {
        if (view.getWidth() <= 0 || view.getHeight() <= 0) return null;
        ViewOutlineProvider provider = view.getOutlineProvider();
        if (view.getClipToOutline() && provider != null && provider != ViewOutlineProvider.BACKGROUND) {
            Outline o = new Outline(); provider.getOutline(view, o); return fromOutline(o);
        }
        if (original == null) return rectangle(new Rect(0, 0, view.getWidth(), view.getHeight()));
        Drawable source = original;
        for (int i = 0; i < 16 && source instanceof DrawableWrapper w; i++) source = w.getDrawable();
        if (source instanceof GradientDrawable g) {
            if (g.getShape() != GradientDrawable.RECTANGLE) return null;
            Rect outer = original.getBounds(), inner = source.getBounds();
            Rect b = outer.isEmpty() || inner.isEmpty() ? new Rect(0, 0, view.getWidth(), view.getHeight())
                    : new Rect(inner.left - outer.left, inner.top - outer.top,
                            view.getWidth() - (outer.right - inner.right), view.getHeight() - (outer.bottom - inner.bottom));
            if (b.isEmpty()) return null;
            float[] radii = g.getCornerRadii();
            if (radii != null) {
                if (radii.length != 8) return null;
                for (int i = 0; i < 8; i += 2) if (!valid(radii[i]) || radii[i] != radii[i + 1]) return null;
                return new GboardFrostedGlassShape(b, radii[0], radii[2], radii[6], radii[4]);
            }
            float r = g.getCornerRadius();
            return valid(r) ? new GboardFrostedGlassShape(b, r, r, r, r) : null;
        }
        Outline o = new Outline(); original.getOutline(o); return fromOutline(o);
    }

    private static GboardFrostedGlassShape fromOutline(Outline o) {
        Rect r = new Rect(); float rad = o.getRadius();
        return o.getRect(r) && !r.isEmpty() && valid(rad) ? new GboardFrostedGlassShape(r, rad, rad, rad, rad) : null;
    }

    private static boolean valid(float r) { return Float.isFinite(r) && r >= 0; }
    boolean sameGeometry(GboardFrostedGlassShape o) { return o != null && bounds.equals(o.bounds) && topLeft == o.topLeft && topRight == o.topRight && bottomLeft == o.bottomLeft && bottomRight == o.bottomRight; }
    boolean isUniform() { return topLeft == topRight && topLeft == bottomLeft && topLeft == bottomRight; }
    GboardFrostedGlassShape withoutBottomCorners() { return new GboardFrostedGlassShape(bounds, topLeft, topRight, 0, 0); }
    float[] pathRadii() { return new float[] {topLeft, topLeft, topRight, topRight, bottomRight, bottomRight, bottomLeft, bottomLeft}; }
    Path path(float ox, float oy) { RectF r = new RectF(bounds); r.offset(ox, oy); Path p = new Path(); p.addRoundRect(r, pathRadii(), Path.Direction.CW); return p; }
}
