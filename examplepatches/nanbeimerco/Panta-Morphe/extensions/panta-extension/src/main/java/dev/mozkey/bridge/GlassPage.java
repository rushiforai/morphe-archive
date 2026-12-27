package dev.mozkey.bridge;

import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.LayerDrawable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Gboard's pages of symbols, emoticons, stickers and so on: a row of kinds above, a bar with the
 * pages' tabs below. Nothing there has a shape of its own: it all lies on the blurred picture. The
 * only glass is a lens under what is picked, one in each row, which slides to the next one picked.
 */
final class GlassPage {
    private static final String BAR = "for-expression-footer", TAB = "scrollable-expression-tab", KIND = "for-category-key",
        ITEM = "expression-category-item-cn", HEAD = "keyboard-header-area", PAGE = "expression-keyboard-background", BACK = "nav_back_key",
        SIDE = "expression-category-item-tablet";  // on a wide screen the kinds stand in a list at the side
    /** Gboard builds the bar anew for each page: its lens goes on from where it was, if it was seen within this, ms. */
    private static final int KEPT = 700;

    private final View layer;
    private View bar;
    private final List<View> heads = new ArrayList<>(), sides = new ArrayList<>(), backs = new ArrayList<>();
    private final Slide tabs = new Slide(), kinds = new Slide();
    private final Set<Drawable> bared = Collections.newSetFromMap(new WeakHashMap<>());
    private final Map<Drawable, Integer> alphas = new WeakHashMap<>();  // what was hidden, and how much it was seen
    private String traced = "";

    GlassPage(View layer) {
        this.layer = layer;
    }

    /** Whether Gboard shows such a page. */
    boolean find(View gboard) {
        List<View> found = new ArrayList<>();
        GlassLayer.findTagged(gboard, BAR, found);
        View was = bar;
        bar = found.isEmpty() ? null : found.get(0);
        heads.clear();
        sides.clear();
        backs.clear();
        if (bar != null) {
            GlassLayer.findTagged(gboard, BACK, backs);
            GlassLayer.findTagged(gboard, HEAD, heads);
            found.clear();
            GlassLayer.findTagged(gboard, PAGE, found);  // the row above and the page itself have this ground
            for (View v : found) if (v.getHeight() <= 72 * density()) heads.add(v);
            found.clear();
            GlassLayer.findTagged(gboard, SIDE, found);
            for (View v : found) {
                View list = v.getParent() instanceof View ? (View) v.getParent() : v;
                if (GlassLayer.tagged(v, SIDE) && !GlassLayer.tagged(list, SIDE) && !sides.contains(list)) sides.add(list);
            }
        }
        if (bar != was) {
            kinds.forget();
            if (bar == null) tabs.leave();
            MozkeyBridge.trace("glass page " + (bar == null ? "none" : bar.getTag() + " " + bar.getWidth() + "x" + bar.getHeight()
                + " heads=" + heads.size() + " sides=" + sides.size()));
        }
        if (bar != null) bar.invalidate();  // the picture or a setting may be another one
        return bar != null;
    }

    // ------------------------------------------------------------------ before each frame

    /** Clears Gboard's own shapes, and follows what is picked. True: the layer has to draw its lens anew. */
    boolean look() {
        if (bar == null) return false;
        Drawable d = bar.getBackground();
        if (!(d instanceof Floor)) {
            int l = bar.getPaddingLeft(), t = bar.getPaddingTop(), r = bar.getPaddingRight(), b = bar.getPaddingBottom();
            bar.setBackground(new Floor(bar, d));
            bar.setPadding(l, t, r, b);
        }
        float dp = density();
        View tab = pick(bar, TAB, 0), kind = null;
        clearTabs(bar, 0);
        for (View h : heads) {
            clearSmall(h, 64 * dp, 0);
            if (kind == null) kind = pick(h, KIND, 0);
        }
        for (View b : backs) clear(b);
        boolean side = false;
        for (View l : sides) {
            if (!(l instanceof ViewGroup)) continue;
            ViewGroup g = (ViewGroup) l;
            for (int i = 0; i < g.getChildCount(); i++) if (GlassLayer.tagged(g.getChildAt(i), SIDE)) clear(g.getChildAt(i));
            if (kind == null && (kind = pick(l, SIDE, 0)) != null) side = true;
        }
        if (kind != null && kind.getParent() instanceof View && GlassLayer.tagged((View) kind.getParent(), ITEM)) {
            kind = (View) kind.getParent();
        }
        if (tabs.follow(tab, bar, 38 * dp)) bar.invalidate();
        boolean on = kinds.follow(kind, layer, (side ? 40 : 34) * dp);
        String s = "glass page picked tab=" + tabs.told() + " kind=" + kinds.told();
        if (!s.equals(traced) && !tabs.moving && !kinds.moving) MozkeyBridge.trace(traced = s);
        return on;
    }

    private float density() {
        return layer.getResources().getDisplayMetrics().density;
    }

    /** What is picked of the things with the selector [word] in [v]. */
    private static View pick(View v, String word, int depth) {
        if (v.getVisibility() != View.VISIBLE || v.getWidth() <= 0) return null;
        if (v.isSelected() && GlassLayer.tagged(v, word)) return v;
        if (!(v instanceof ViewGroup) || depth > 12) return null;
        ViewGroup g = (ViewGroup) v;
        for (int i = 0; i < g.getChildCount(); i++) {
            View r = pick(g.getChildAt(i), word, depth + 1);
            if (r != null) return r;
        }
        return null;
    }

    private void clearTabs(View v, int depth) {
        if (GlassLayer.tagged(v, TAB)) clear(v);
        if (!(v instanceof ViewGroup) || depth > 12) return;
        ViewGroup g = (ViewGroup) v;
        for (int i = 0; i < g.getChildCount(); i++) clearTabs(g.getChildAt(i), depth + 1);
    }

    /** The discs behind the icons above; what is larger (a field to search in) keeps its shape. */
    private void clearSmall(View v, float most, int depth) {
        if (v.getWidth() > 0 && v.getWidth() <= most && v.getHeight() <= most) clear(v);
        if (!(v instanceof ViewGroup) || depth > 12) return;
        ViewGroup g = (ViewGroup) v;
        for (int i = 0; i < g.getChildCount(); i++) clearSmall(g.getChildAt(i), most, depth + 1);
    }

    /**
     * Takes [v]'s shape away. To be done before each frame: Gboard's drawables set their own alpha
     * anew whenever their state changes, so when something is picked its mark would come back.
     */
    private void clear(View v) {
        Drawable d = v.getBackground();
        if (d == null) return;
        if (!bared.contains(d)) {
            int[] state = d.getState();
            d.mutate();
            d.setState(new int[0]);  // the copies inside have lost it: whether they are picked
            d.setState(state);
            bared.add(d);
        }
        bare(d);
    }

    /** Hides what [d] fills, and leaves how it answers a touch. */
    private void bare(Drawable d) {
        if (d instanceof DrawableWrapper) {
            bare(((DrawableWrapper) d).getDrawable());
        } else if (d instanceof LayerDrawable) {  // a ripple is one, too
            LayerDrawable l = (LayerDrawable) d;
            for (int i = 0; i < l.getNumberOfLayers(); i++) if (l.getId(i) != android.R.id.mask) bare(l.getDrawable(i));
        } else if (d != null && d.getAlpha() != 0) {
            alphas.put(d, d.getAlpha());
            d.setAlpha(0);
        }
    }

    /** No glass any more: Gboard's shapes come back. True: such a page was shown. */
    boolean off() {
        boolean was = bar != null;
        for (Map.Entry<Drawable, Integer> e : alphas.entrySet()) e.getKey().setAlpha(e.getValue());
        alphas.clear();
        for (Drawable d : bared) {  // and each takes the alpha that goes with its state
            int[] state = d.getState();
            d.setState(new int[] {android.R.attr.state_selected});
            d.setState(new int[0]);
            d.setState(state);
        }
        bared.clear();
        if (bar != null) bar.invalidate();
        bar = null;
        heads.clear();
        sides.clear();
        backs.clear();
        tabs.forget();
        kinds.forget();
        return was;
    }

    // ------------------------------------------------------------------ drawing

    /** The lens in the row above, for the layer under Gboard's view; ([ox], [oy]): where that lies on the picture. */
    void draw(Canvas c, float ox, float oy) {
        if (bar != null && kinds.draw(c, layer, new float[] {ox, oy})) layer.postInvalidateOnAnimation();
    }

    /** The lens under what is picked in one row. */
    private static final class Slide {
        View on;                          // what is picked
        boolean moving;
        private GlassLens lens;
        private final RectF to = new RectF(), was = new RectF(), clip = new RectF();
        private long left, began, drawn;  // when what was picked went; for the trace: its way, and the last frame
        private int frames, width;
        private long worst;

        /** Its row is gone; another one may follow at once. */
        void leave() {
            if (on != null) left = SystemClock.uptimeMillis();
            on = null;
        }

        void forget() {
            on = null;
            left = 0;
        }

        String told() {
            return on == null ? "none" : Math.round(to.left) + "," + Math.round(to.top) + "+" + Math.round(to.width()) + "x" + Math.round(to.height());
        }

        /** [v] is picked, in [host]'s row, at most [most] high. True: to be drawn anew. */
        boolean follow(View v, View host, float most) {
            if (v == null) {
                if (on == null) return left != 0 && SystemClock.uptimeMillis() - left > KEPT && forgot();
                on = null;
                left = SystemClock.uptimeMillis();
                return true;
            }
            within(v, host, to);
            float h = Math.min(most, to.height()), w = Math.max(h, to.width());
            to.set(to.centerX() - w / 2, to.centerY() - h / 2, to.centerX() + w / 2, to.centerY() + h / 2);
            View row = v;  // it slides under the row's ends
            for (ViewParent p = v.getParent(); p instanceof View && p != host; p = p.getParent()) {
                row = (View) p;
                if (row.getClass().getSimpleName().endsWith("RecyclerView")) break;
            }
            within(row, host, clip);
            boolean fresh = lens == null || width != host.getWidth() || on == null && SystemClock.uptimeMillis() - left > KEPT;
            width = host.getWidth();
            if (fresh) {
                if (lens == null) lens = new GlassLens(host.getResources().getDisplayMetrics().density);
                // Unhurried, to be seen going; Gboard is busy with the new page then, and a long frame must not become a leap.
                lens.pace = 19;
                lens.most = .018f;
                lens.put(to.centerX(), to.centerY(), to.width(), SystemClock.uptimeMillis());
            } else if (v == on) {
                if (to.equals(was)) return false;
                lens.x += to.centerX() - was.centerX();  // the row is being scrolled
                lens.y += to.centerY() - was.centerY();
            }
            if (v != on && !fresh) {
                began = drawn = SystemClock.uptimeMillis();
                frames = 0;
                worst = 0;
            }
            on = v;
            was.set(to);
            return true;
        }

        private boolean forgot() {
            left = 0;
            return true;
        }

        private static void within(View v, View host, RectF out) {
            out.set(0, 0, v.getWidth(), v.getHeight());
            int[] a = new int[2], b = new int[2];
            v.getLocationInWindow(a);
            host.getLocationInWindow(b);
            out.offset(a[0] - b[0], a[1] - b[1]);
        }

        /** True: still on its way. */
        boolean draw(Canvas c, View host, float[] at) {
            long now = SystemClock.uptimeMillis();
            if (on == null && (left == 0 || now - left > KEPT)) return false;
            float d = host.getResources().getDisplayMetrics().density, move = Glass.look(host.getContext()).pull;
            boolean far = Math.abs(lens.x - to.centerX()) + Math.abs(lens.y - to.centerY()) > 3 * d;
            moving = lens.step(now, to.centerX(), to.centerY(), to.width(), far, move);
            lens.form(to.height(), 8 * d, 4 * d, to.height(), 1, move);
            RectF all = new RectF(clip);  // one glass for the whole row
            all.top = to.top;
            all.bottom = to.bottom;
            all.offset(at[0], at[1]);
            lens.g.milk = Glass.milk(host.getContext());
            lens.g.dense = Glass.dense(host.getContext(), all, 0, true, true);
            c.save();
            c.clipRect(clip.left - 8 * d, clip.top - 8 * d, clip.right + 8 * d, clip.bottom + 8 * d);
            lens.draw(host.getContext(), c, at);
            c.restore();
            if (began != 0) {
                frames++;
                worst = Math.max(worst, now - drawn);
                drawn = now;
                if (!moving) {
                    MozkeyBridge.trace("glass lens slid in " + (now - began) + " ms, " + frames + " frames, longest " + worst + " ms");
                    began = 0;
                }
            }
            return moving || on == null;
        }
    }

    /** The bar's ground: the picture, as behind the rest of the page (which may go on under the bar). */
    private final class Floor extends Drawable {
        private final View host;
        private final Drawable own;
        private final Path path = new Path();

        Floor(View host, Drawable own) {
            this.host = host;
            this.own = own;
        }

        @Override
        public void draw(Canvas c) {
            if (!GlassLayer.active() || !Glass.ready() || !c.isHardwareAccelerated()) {
                if (own != null) {
                    own.setBounds(getBounds());
                    own.draw(c);
                }
                return;
            }
            float[] at = GlassLayer.on(host);
            path.reset();
            path.addRect(new RectF(getBounds()), Path.Direction.CW);
            Glass.ground(host.getContext(), c, path, at[0], at[1], 1);
            if (host == bar && tabs.draw(c, host, at)) host.postInvalidateOnAnimation();
        }

        @Override
        public void getOutline(Outline o) {
            o.setEmpty();  // no shadow: it is one with the page
        }

        @Override
        public void setAlpha(int a) {}

        @Override
        public void setColorFilter(android.graphics.ColorFilter f) {}

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
