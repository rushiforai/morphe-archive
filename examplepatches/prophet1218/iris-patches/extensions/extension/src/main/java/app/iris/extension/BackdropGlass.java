package app.iris.extension;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RenderNode;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;

/**
 * Background for a top bar that Instagram keeps redrawing (profile, search, messages): instead
 * of hiding the bar, its background becomes a piece of liquid glass. The views its parent draws
 * before it (the page under the bar) are recorded once more into a render node, which gets the
 * same shader as the bottom bar (blur, refraction and edge light along its bottom edge), with the
 * glass skin on top. The bar's own icons and text are drawn by Instagram over it, crisp.
 * (Approach from HushGram's GlassTopBar, GPLv3, https://github.com/SysAdminDoc/HushGram.)
 */
final class BackdropGlass extends Drawable {
    private final View bar;
    final RenderNode node = new RenderNode("iris-backdrop");
    private final LensEffect lens;
    final GlassSkin skin;
    private final float d;
    final Drawable original;
    /** How far the glass reaches up above the bar, behind the status bar (px). */
    int extraTop = 0;
    /** The node holds this frame's picture (the overlay may draw its status bar part). */
    boolean recorded = false;

    BackdropGlass(View bar, float density, boolean night) {
        this.bar = bar;
        this.d = density;
        this.original = bar.getBackground();
        lens = new LensEffect(node);
        lens.setParams(30 * d, 30 * d, 0.06f);
        lens.setRim(Color.argb(150, 255, 255, 255), 2.2f * d);
        lens.setGlobal(false, 1f);
        skin = GlassSkin.forSurface(d, night, true);
        skin.cornerRadius = 0f;
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b0 = getBounds();
        // the glass reaches up behind the status bar too, like on Home
        Rect b = new Rect(b0.left, b0.top - extraTop, b0.right, b0.bottom);
        int w = b.width(), h = b.height();
        if (w <= 0 || h <= 0) return;
        if (canvas.isHardwareAccelerated() && bar.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) bar.getParent();
            int index = parent.indexOfChild(bar);
            node.setPosition(0, 0, w, h);
            RecordingCanvas rc = node.beginRecording(w, h);
            try {
                rc.drawColor(Color.TRANSPARENT);
                // the parent's coordinates, shifted so the bar's corner is at 0,0
                rc.translate(-(bar.getLeft() + bar.getTranslationX()) + parent.getScrollX(),
                    -(bar.getTop() + bar.getTranslationY()) + parent.getScrollY() + extraTop);
                for (int i = 0; i < index; i++) {
                    View v = parent.getChildAt(i);
                    if (v.getVisibility() != View.VISIBLE || v.getAlpha() <= 0f || v.getWidth() == 0) continue;
                    int s = rc.save();
                    rc.translate(v.getLeft() + v.getTranslationX() - parent.getScrollX(), v.getTop() + v.getTranslationY() - parent.getScrollY());
                    v.draw(rc);
                    rc.restoreToCount(s);
                }
            } finally {
                node.endRecording();
            }
            // rounded corners pushed off the sides and top: only the bottom edge bends and shines
            float r = 24 * d;
            lens.setSlot(0, -r - 4 * d, -r - 4 * d, w + r + 4 * d, h, r, 2 * d, 1f, 0f);
            lens.apply();
            // only the bar's own part here (Instagram clips it); the part behind the status bar is
            // drawn by the overlay above the page, so Instagram's clipping stays as it was
            int s = canvas.save();
            canvas.clipRect(b0);
            canvas.translate(b.left, b.top);
            canvas.drawRenderNode(node);
            canvas.restoreToCount(s);
            recorded = true;
        }
        skin.setBounds(b0);
        skin.draw(canvas);
    }

    @Override public void setAlpha(int alpha) { }
    @Override public void setColorFilter(ColorFilter cf) { }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
