package dev.mozkey.bridge;

import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsetsController;

/**
 * The strip under the keyboard, where the system lays its own buttons, as the end of the picture.
 * Gboard paints it in one colour (black for a theme without a colour for it): on Android 15 and
 * later itself, over its input view's bottom padding, before that through the window's bar. This is
 * laid over the one and takes the place of the other; neither shows anything while the glass is off.
 */
final class GlassFoot extends Drawable {
    private final View host;
    private final Drawable own;  // the window's paint; null: Gboard's, which stays under this
    private final Path path = new Path();
    private float open;
    private boolean shown;       // the picture is there

    private GlassFoot(View host, Drawable own) {
        this.host = host;
        this.own = own;
    }

    /** The window's bar below in [root], or null: none, or at the side. */
    static View bar(View root) {
        View v = root.findViewById(android.R.id.navigationBarBackground);
        return v != null && v.getVisibility() == View.VISIBLE && v.getHeight() > 0 && v.getWidth() > v.getHeight() ? v : null;
    }

    /** Gboard's input view, which paints its own foot, in [v]; null: another Gboard. */
    static View input(View v, int depth) {
        if (v.getClass().getSimpleName().equals("InputView")) return v;
        if (!(v instanceof ViewGroup) || depth > 4) return null;
        ViewGroup g = (ViewGroup) v;
        for (int i = 0; i < g.getChildCount(); i++) {
            View r = input(g.getChildAt(i), depth + 1);
            if (r != null) return r;
        }
        return null;
    }

    private static GlassFoot over;  // the one laid over the input view

    /** Before each frame, with the picture there: over [input] and in [bar] (either may be null). */
    static void look(View input, View bar, float open) {
        if (input != null) {
            if (over == null || over.host != input) {
                over = new GlassFoot(input, null);
                input.getOverlay().add(over);
                MozkeyBridge.trace("glass foot over " + input.getWidth() + "x" + input.getHeight() + " pad=" + input.getPaddingBottom());
            }
            int h = input.getHeight();
            over.setBounds(0, h - input.getPaddingBottom(), input.getWidth(), h);
            over.open(open);
        }
        if (bar != null) {
            Drawable d = bar.getBackground();
            if (d != null && !(d instanceof GlassFoot)) {  // new, or painted again by the window
                bar.setBackground(d = new GlassFoot(bar, d));
                MozkeyBridge.trace("glass foot in the bar " + bar.getWidth() + "x" + bar.getHeight());
            }
            if (d != null) ((GlassFoot) d).open(open);
        }
        View v = input != null ? input : bar;
        if (v == null) return;
        // The system's buttons are dark or light like the letters.
        WindowInsetsController c = v.getWindowInsetsController();
        int flag = WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS, want = Glass.lightInk() ? 0 : flag;
        if (c != null && (c.getSystemBarsAppearance() & flag) != want) c.setSystemBarsAppearance(want, flag);
    }

    private void open(float o) {
        if (open == o) return;
        open = o;
        invalidateSelf();
    }

    /** The glass look is off: what is under this shows again. */
    static void off() {
        if (over != null && over.shown) {
            over.shown = false;
            over.invalidateSelf();
        }
    }

    /** The picture is another one. */
    static void redraw() {
        if (over != null) over.invalidateSelf();
    }

    @Override
    public void draw(Canvas c) {
        if (getBounds().isEmpty()) return;
        if (!GlassLayer.active() || !Glass.ready() || !c.isHardwareAccelerated() || SegmentStrip.floating()) {
            if (own != null) {
                own.setBounds(getBounds());
                own.draw(c);
            }
            return;
        }
        shown = true;
        float[] at = GlassLayer.on(host);
        path.reset();
        path.addRect(new RectF(getBounds()), Path.Direction.CW);
        Glass.ground(host.getContext(), c, path, at[0], at[1], open);
    }

    @Override
    public void setAlpha(int a) {
        if (own != null) own.setAlpha(a);
    }

    @Override
    public void setColorFilter(android.graphics.ColorFilter f) {
        if (own != null) own.setColorFilter(f);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
