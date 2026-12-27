package dev.mozkey.bridge;

import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import java.util.Arrays;

/**
 * The panel of one of Gboard's popups (the bubble over a key, the row of a long press) as glass. It
 * takes the place of Gboard's own, whose shape it has, and lets that one draw whenever the glass
 * look is not on.
 */
final class GlassPane extends Drawable {
    private final View host;
    private final Drawable own;
    private final Glass.Piece g = new Glass.Piece();
    private final Outline outline = new Outline();
    private final Rect r = new Rect();
    private float[] at = new float[2];

    private GlassPane(View host, Drawable own) {
        this.host = host;
        this.own = own;
    }

    /** Whether [tag] (Gboard's selectors, ".a.b") marks the panel of a popup, not what is around or in it. */
    static boolean panel(Object tag) {
        if (!(tag instanceof String)) return false;
        java.util.List<String> t = Arrays.asList(((String) tag).split("[.\\s]+"));
        return t.contains("popup") && !t.contains("modal-backdrop");
    }

    /** Looks for popups under [g], all but [but]; called before each frame. */
    static void look(ViewGroup g, View but, int depth) {
        for (int i = 0; i < g.getChildCount(); i++) {
            View v = g.getChildAt(i);
            if (v == but || v.getVisibility() != View.VISIBLE) continue;
            if (v.getClass().getSimpleName().endsWith("PopupView")) {
                panes(v, 0);
            } else if (v instanceof ViewGroup && depth < 10) {
                look((ViewGroup) v, but, depth + 1);
            }
        }
    }

    private static void panes(View v, int depth) {
        Drawable d = v.getBackground();
        if (d instanceof GlassPane) {
            ((GlassPane) d).follow();
            return;
        }
        if (d != null && !(v instanceof ImageView) && panel(v.getTag())) {
            GlassPane p = new GlassPane(v, d);
            int l = v.getPaddingLeft(), t = v.getPaddingTop(), r = v.getPaddingRight(), b = v.getPaddingBottom();
            v.setBackground(p);
            v.setPadding(l, t, r, b);
            MozkeyBridge.trace("glass popup " + v.getClass().getSimpleName() + " " + v.getTag() + " " + v.getWidth() + "x"
                + v.getHeight() + " of " + d.getClass().getSimpleName() + " r=" + p.radius());
            return;
        }
        if (!(v instanceof ViewGroup) || depth > 5) return;
        ViewGroup g = (ViewGroup) v;
        for (int i = 0; i < g.getChildCount(); i++) panes(g.getChildAt(i), depth + 1);
    }

    /** Drawn again where the popup has moved: another part of the picture is under it. */
    private void follow() {
        float[] n = GlassLayer.on(host);
        if (n[0] != at[0] || n[1] != at[1]) invalidateSelf();
    }

    private float radius() {
        outline.setEmpty();
        own.getOutline(outline);
        float most = Math.min(getBounds().width(), getBounds().height()) / 2f;
        float d = host.getResources().getDisplayMetrics().density;
        return Math.min(most, outline.getRect(r) && outline.getRadius() > 0 ? outline.getRadius() : 16 * d);
    }

    @Override
    public void draw(Canvas c) {
        if (!GlassLayer.active()) {
            own.draw(c);
            return;
        }
        at = GlassLayer.on(host);
        g.box.set(getBounds());
        float round = radius();
        if (!r.isEmpty() && outline.getRect(r)) g.box.set(r);  // its own shape may be inset
        // The bubble over a key is glass; a row to pick from lies calm, like the strip's ground.
        if (g.box.width() > 1.4f * g.box.height()) {
            calm(host, c, g.box, round, at);
            return;
        }
        g.round(round);
        pane(host, c, g, at);
    }

    private static final Path shape = new Path();

    /** The ground of a panel that glass or choices lie on: the picture blurred, and nothing else. */
    static void calm(View v, Canvas c, RectF r, float radius, float[] at) {
        shape.reset();
        shape.addRoundRect(r, radius, radius, Path.Direction.CW);
        Glass.pop(v.getContext(), c, shape, at[0], at[1]);
    }

    /** One popup's glass, [g]'s box and corners set, on the picture from [at] on. */
    static void pane(View v, Canvas c, Glass.Piece g, float[] at) {
        g.lens = true;
        Glass.dress(v.getContext(), g, at[0], at[1], 0, true);
        Glass.piece(v.getContext(), c, g, at[0], at[1]);
    }

    @Override
    protected void onBoundsChange(Rect b) {
        own.setBounds(b);
    }

    @Override
    public boolean isStateful() {
        return own.isStateful();
    }

    @Override
    protected boolean onStateChange(int[] state) {
        return own.setState(state);
    }

    @Override
    public boolean getPadding(Rect p) {
        return own.getPadding(p);
    }

    @Override
    public int getIntrinsicWidth() {
        return own.getIntrinsicWidth();
    }

    @Override
    public int getIntrinsicHeight() {
        return own.getIntrinsicHeight();
    }

    @Override
    public void getOutline(Outline o) {
        own.getOutline(o);
    }

    @Override
    public void setAlpha(int a) {
        own.setAlpha(a);
    }

    @Override
    public void setColorFilter(android.graphics.ColorFilter f) {
        own.setColorFilter(f);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
