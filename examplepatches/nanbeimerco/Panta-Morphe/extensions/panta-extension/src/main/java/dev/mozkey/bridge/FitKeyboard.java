package dev.mozkey.bridge;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.accessibility.AccessibilityManager;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Gboard's Japanese 12-key keyboard with keys shaped to the user's finger (FitShape).
 *
 * Gboard's own keys stay laid out in their grid, unseen, and stay the ones that type: a touch is
 * turned into one on the grid's key, a flick into a straight one. What is drawn over them, inside
 * Gboard's own view, is the new shape filled with the key's own colour, with the key's own label
 * in it; the colour and the size follow the key as it is pressed. Gboard's bubble over a pressed
 * key is moved to where the key is now. The candidates and everything else are Gboard's.
 */
final class FitKeyboard {
    private static final String TAG = "MozkeyFit";
    private static final Handler main = new Handler(Looper.getMainLooper());

    /** Measuring or adjusting (FitActivity): the keyboard's touches go there, not to Gboard. */
    interface Host {
        void down(float x, float y);

        void move(float x, float y);

        void up(float x, float y, boolean cancelled);

        /** Draws the keyboard while it measures; false: the keys are shown (adjusting). */
        boolean draw(Canvas c, Board b, float h);

        /** Over the keys, when they are shown. */
        void over(Canvas c, FitShape.Outline[] o, Path[] paths);

        /** A 12-key keyboard is there to work on, or not (any more). */
        void ready(boolean on);
    }

    private static Glide.Frame frame;
    private static View gboard;
    private static ViewGroup grid;        // Gboard's view that holds the keys
    // 20 keys; 21 when one key of the grid is two (split: its right half is the last one).
    private static View[] keys = new View[FitShape.KEYS];
    private static RectF[] flat = new RectF[FitShape.KEYS];  // as drawn, in the grid
    private static int split = -1;
    private static final RectF whole = new RectF();  // both halves
    private static final RectF area = new RectF();  // of all the keys, in the grid
    private static float unit;            // px of the grid for one unit of FitShape
    private static float height;          // the keyboard's height in that unit
    private static Board board;
    private static boolean stale = true, on, trial;
    private static boolean broken;        // it failed on this keyboard: Gboard's own keys stay
    private static boolean wide;          // there is a 12-key keyboard, too wide for a shape
    private static Host host;
    private static FitShape.Key[] shape;  // as shown when nothing moves
    private static SharedPreferences.OnSharedPreferenceChangeListener listener;

    private FitKeyboard() {}

    // ------------------------------------------------------------------ on and off

    static void attach(Glide.Frame f, View gboardView) {
        leave();
        frame = f;
        gboard = gboardView;
        stale = true;
        broken = false;
        system = null;
        reload(false);
        if (listener == null) {  // Gboard's settings page stores the switch
            listener = (p, key) -> {
                if (FitLayouts.ON.equals(key)) onSettingsChanged();
            };
            StockEngine.gboard(f.getContext()).registerOnSharedPreferenceChangeListener(listener);
        }
        final Glide.Frame own = f;
        ViewTreeObserver.OnPreDrawListener draw = () -> {
            if (own == frame) update();
            return true;
        };
        ViewTreeObserver.OnGlobalLayoutListener layout = () -> stale = true;
        f.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                watch(v.getViewTreeObserver(), draw, layout);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.getViewTreeObserver().removeOnPreDrawListener(draw);
                v.getViewTreeObserver().removeOnGlobalLayoutListener(layout);
            }
        });
        if (f.isAttachedToWindow()) watch(f.getViewTreeObserver(), draw, layout);
    }

    private static void watch(ViewTreeObserver o, ViewTreeObserver.OnPreDrawListener draw,
            ViewTreeObserver.OnGlobalLayoutListener layout) {
        o.addOnPreDrawListener(draw);
        o.addOnGlobalLayoutListener(layout);
        stale = true;
    }

    private static void reload(boolean animate) {
        Context ctx = frame.getContext();
        on = FitLayouts.on(ctx);
        FitLayouts.Layout l = FitLayouts.load(ctx).current();
        chosen = l;
        if (grid != null) reshape(animate);
    }

    private static FitLayouts.Layout chosen;

    /** The switch or the layout chosen changed. Any thread. */
    static void onSettingsChanged() {
        main.post(() -> {
            if (frame == null) return;
            stale = true;
            broken = false;
            reload(true);
            frame.invalidate();
        });
    }

    /** From FitActivity: null when it is done. */
    static void host(Host h, boolean tryOut) {
        host = h;
        trial = tryOut;
        stale = true;
        if (h != null) broken = wide = false;
        own = 0;
        if (board != null) board.invalidate();
        if (frame != null) frame.invalidate();
    }

    static float height() {
        return height;
    }

    static Board board() {
        return board;
    }

    private static boolean wanted() {
        return !broken && (on || trial || host != null) && SegmentStrip.service() != null
            && !SegmentStrip.floating()  // not yet
            && !explored();
    }

    /** TalkBack reads the keys out: their places would not be the drawn ones. */
    private static boolean explored() {
        InputMethodService ims = SegmentStrip.service();
        AccessibilityManager am = ims == null ? null
            : (AccessibilityManager) ims.getSystemService(Context.ACCESSIBILITY_SERVICE);
        return am != null && am.isTouchExplorationEnabled();
    }

    static final String FLOATS = "フローティング中は使えません。キーボードを画面の下に戻してください。";

    /** Why a 12-key keyboard on the screen is not taken; null: there is none. For FitActivity. */
    static String why() {
        if (SegmentStrip.floating()) return FLOATS;
        if (explored()) return "TalkBackを使っている間は使えません。";
        if (broken) return "キーをうまく表示できませんでした。";
        return wide ? "横に広いキーボードでは使えません。縦向きでお使いください。" : null;
    }

    private static int[] system;

    /** SegmentStrip's colors; the system's until the keyboard's own are read. */
    static int[] colors(Context ctx) {
        if (SegmentStrip.sampled()) return SegmentStrip.colors(ctx);
        if (system == null) {
            SettingsActivity.Palette p = new SettingsActivity.Palette(ctx);
            system = SegmentStrip.colors(ctx).clone();
            system[0] = p.background;
            system[1] = p.surface;
            system[2] = p.onSurface;
            system[5] = p.primary;
        }
        return system;
    }

    /** Key [i] as Gboard has it, in FitShape's unit. */
    static RectF standard(int i) {
        RectF r = i == split ? whole : flat[i];
        return new RectF((r.left - area.left) / unit, (r.top - area.top) / unit,
            (r.right - area.left) / unit, (r.bottom - area.top) / unit);
    }

    /** The keys are drawn here, and touches are for them. */
    static boolean active() {
        return grid != null || !held.isEmpty();
    }

    /** The keys on the screen are drawn here. */
    static boolean fitted() {
        return grid != null;
    }

    /** The glass under the keys is another one. */
    static void redraw() {
        if (board != null) board.invalidate();
    }

    /** Before each frame the keyboard draws. */
    private static void update() {
        try {
            if (frame == null || !frame.isAttachedToWindow() || !wanted()) {
                if (grid != null) leave();
                stale = true;  // looked for again as soon as it is wanted
                return;
            }
            if (stale || (grid != null ? !grid.isShown() : host != null)) {
                stale = false;
                scan();
            }
            if (grid == null) return;
            if (grid.isDirty() || moved()) board.invalidate();
            bubbles();
        } catch (Throwable t) {
            fail("update", t);
            leave();
        }
    }

    /** Gboard's own keys again (update does it before the next frame), until the keyboard is made anew. */
    private static void fail(String where, Throwable t) {
        Log.e(TAG, where, t);
        MozkeyBridge.trace("fit " + where + " failed " + t);
        broken = true;
        held.clear();
        if (frame != null) frame.postInvalidate();
    }

    private static final float[] lastScale = new float[FitShape.KEYS + 1];

    private static boolean moved() {
        boolean m = false;
        for (int i = 0; i < keys.length; i++) {
            float s = keys[i].getScaleX();
            m |= s != lastScale[i];
            lastScale[i] = s;
        }
        return m;
    }

    private static void leave() {
        if (grid == null) return;
        for (int i = 0; i < grid.getChildCount(); i++) grid.getChildAt(i).setAlpha(1f);
        grid.getOverlay().remove(board);
        grid = null;
        board = null;
        MozkeyBridge.trace("fit off");
        if (host != null) host.ready(false);
    }

    // ------------------------------------------------------------------ Gboard's grid

    private static void find(View v, String cls, List<View> out) {
        if (v.getVisibility() != View.VISIBLE || v.getWidth() <= 0 || v.getHeight() <= 0) return;
        String name = v.getClass().getSimpleName();
        if (name.equals(cls)) {
            out.add(v);
            return;
        }
        if (v instanceof ViewGroup && !name.contains("Recycler")) {  // all the candidates: not keys
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) find(g.getChildAt(i), cls, out);
        }
    }

    private static RectF in(View v, View root) {
        float x = 0, y = 0;
        for (View o = v; o != root; o = (View) o.getParent()) {
            x += o.getLeft();
            y += o.getTop();
        }
        return new RectF(x, y, x + v.getWidth(), y + v.getHeight());
    }

    /**
     * Finds the 12-key keyboard (any page of it): 5 columns of 4 keys. Without Gboard's three-state
     * keyboard the emoji key of the left column is two, ?123 and the emoji's, in the place of one.
     */
    private static void scan() {
        wide = false;
        List<View> boards = new ArrayList<>(), k = new ArrayList<>();
        find(gboard, "SoftKeyboardView", boards);
        for (View b : boards) {
            List<View> in = new ArrayList<>();
            find(b, "SoftKeyView", in);
            if (in.size() == FitShape.KEYS || in.size() == FitShape.KEYS + 1) k = in;
        }
        ViewGroup g = null;
        if (!k.isEmpty()) {
            for (Object o = k.get(0).getParent(); g == null && o instanceof ViewGroup && o != frame; o = ((View) o).getParent()) {
                boolean all = true;
                for (View v : k) all &= inside(v, (ViewGroup) o);
                if (all) g = (ViewGroup) o;
            }
        }
        if (g == null || !place(k, g)) {
            leave();
            return;
        }
        if (g != grid) {
            leave();
            grid = g;
            board = new Board(g.getContext());
            for (int i = 0; i < g.getChildCount(); i++) g.getChildAt(i).setAlpha(0f);
            g.getOverlay().add(board);
            MozkeyBridge.trace("fit on area=" + area + " unit=" + unit + " height=" + height);
            if (host != null) host.ready(true);
        }
        board.layout(0, 0, g.getWidth(), g.getHeight());
        reshape(false);
        board.invalidate();
    }

    private static boolean inside(View v, ViewGroup g) {
        for (Object o = v.getParent(); o instanceof View; o = ((View) o).getParent()) if (o == g) return true;
        return false;
    }

    private static boolean place(List<View> k, ViewGroup g) {
        Map<View, RectF> at = new HashMap<>();
        for (View v : k) {
            RectF r = in(v, g);
            r.set(r.left + v.getPaddingLeft(), r.top + v.getPaddingTop(),
                r.right - v.getPaddingRight(), r.bottom - v.getPaddingBottom());
            at.put(v, r);
        }
        View one = null, second = null;
        RectF first = null, half = null;
        if (k.size() > FitShape.KEYS) {  // the two stand for one key till the keys are in order
            float[][] all = new float[k.size()][];
            for (int i = 0; i < all.length; i++) {
                RectF a = at.get(k.get(i));
                all[i] = new float[] {a.left, a.top, a.right, a.bottom};
            }
            int[] pair = FitShape.halves(all);
            if (pair == null) return false;
            one = k.get(pair[0]);
            second = k.get(pair[1]);
            k.remove(second);
            half = at.remove(second);
            first = new RectF(at.get(one));
            at.get(one).union(half);
        }
        k.sort((a, b) -> Float.compare(at.get(a).centerX(), at.get(b).centerX()));
        View[] by = new View[FitShape.KEYS];
        for (int c = 0; c < 5; c++) {
            List<View> col = new ArrayList<>(k.subList(c * 4, c * 4 + 4));
            col.sort((a, b) -> Float.compare(at.get(a).centerY(), at.get(b).centerY()));
            for (int r = 0; r < 4; r++) {
                RectF a = at.get(col.get(r));
                // each under the one before it, and beside the column before
                if (r > 0 && a.centerY() - at.get(col.get(r - 1)).centerY() < a.height() * .6f) return false;
                if (Math.abs(a.centerX() - at.get(col.get(0)).centerX()) > a.width() * .3f) return false;
                by[c == 0 ? 12 + r : c == 4 ? 16 + r : r * 3 + c - 1] = col.get(r);
            }
        }
        RectF all = new RectF(at.get(by[0]));
        for (RectF r : at.values()) all.union(r);
        float ratio = all.height() / all.width();
        wide = ratio < .4f;  // landscape: the shape would be squashed
        if (wide || ratio > 1.1f) return false;
        int two = -1;
        for (int i = 0; i < by.length; i++) if (by[i] == one) two = i;
        if (one != null && two < FitShape.KANA) return false;
        int n = one == null ? by.length : by.length + 1;
        if (keys.length != n || split != two) {  // the outlines are for other keys
            keys = new View[n];
            flat = new RectF[n];
            outlines = null;
        }
        split = two;
        for (int i = 0; i < by.length; i++) {
            keys[i] = by[i];
            flat[i] = at.get(by[i]);
        }
        if (one != null) {
            whole.set(flat[two]);
            flat[two] = first;
            keys[n - 1] = second;
            flat[n - 1] = half;
        }
        area.set(all);
        unit = area.width() / FitShape.W;
        height = area.height() / unit;
        return true;
    }

    // ------------------------------------------------------------------ the shape shown

    private static FitShape.Key[] from, shown;    // while it changes from one to another
    private static long since;
    private static float grow = 999;
    private static boolean growing;
    private static FitShape.Key[] drawn;  // shown, a key that is two as its halves
    private static FitShape.Outline[] outlines;
    private static Path[] paths;
    private static final Map<Integer, float[]> labels = new HashMap<>();

    /** The layout chosen, on this keyboard. */
    private static void reshape(boolean animate) {
        if (own > 0 && shape != null) {  // being adjusted: not the stored one
            if (own != height) shape = shown = FitShape.stretch(shape, own, height);
            own = height;
            cut();
            return;
        }
        FitShape.Key[] to = FitShape.stretch(chosen.keys, chosen.h, height);
        if (same(to, shape) && outlines != null && paths != null) {
            cut();
            return;
        }
        from = animate && shown != null ? shown : null;
        since = SystemClock.uptimeMillis();
        chasing = false;
        shape = to;
        growing = false;
        grow = 999;
        if (from == null) shown = to;
        cut();
        if (board != null) board.invalidate();
    }

    private static boolean same(FitShape.Key[] a, FitShape.Key[] b) {
        if (a == null || b == null || a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) {
            if (a[i].x != b[i].x || a[i].y != b[i].y || a[i].t != b[i].t || a[i].w != b[i].w || a[i].h != b[i].h) return false;
        }
        return true;
    }

    /** The keys grow out of the measured places until they meet. */
    static void grow() {
        growing = true;
        since = SystemClock.uptimeMillis();
        from = null;
        chasing = false;
        shown = shape;
        if (board != null) board.invalidate();
    }

    /** The keyboard's height the shape shown was set for by FitActivity; 0: it is the stored one. */
    private static float own;

    /** Adjusting: the shape shown is [k] now. */
    static void show(FitShape.Key[] k) {
        own = height;
        shape = shown = k;
        from = null;
        growing = chasing = false;
        grow = 999;
        cut();
        if (board != null) board.invalidate();
    }

    private static boolean chasing;
    private static long chased;

    /** Adjusting: the shape is [k] now; key [held] is there at once, the others glide there. */
    static void chase(FitShape.Key[] k, int held) {
        if (shown == null || shown.length != k.length) {
            show(k);
            return;
        }
        FitShape.Key[] now = new FitShape.Key[k.length];
        for (int i = 0; i < k.length; i++) {
            // Pushed aside itself, it glides too.
            boolean there = i == held && Math.hypot(k[i].x - shown[i].x, k[i].y - shown[i].y) < 20;
            now[i] = there ? k[i].copy() : shown[i].copy();
        }
        own = height;
        shape = k;
        shown = now;
        from = null;
        growing = false;
        grow = 999;
        if (!chasing) chased = SystemClock.uptimeMillis();
        chasing = true;
        cut();
        if (board != null) board.invalidate();
    }

    /** One frame of it: the way left shrinks by the time gone. */
    private static void glide() {
        long t = SystemClock.uptimeMillis();
        float f = 1 - (float) Math.exp(-(t - chased) / 55.0);
        chased = t;
        float most = 0;
        for (int i = 0; i < shown.length; i++) {
            FitShape.Key a = shown[i], b = shape[i];
            a.x += (b.x - a.x) * f;
            a.y += (b.y - a.y) * f;
            a.t += (b.t - a.t) * f;
            a.w += (b.w - a.w) * f;
            a.h += (b.h - a.h) * f;
            most = Math.max(most, Math.max(Math.abs(b.x - a.x), Math.abs(b.y - a.y)));
            most = Math.max(most, Math.max(Math.abs(b.t - a.t), Math.abs(b.w - a.w)));
        }
        if (most < .3f) {
            chasing = false;
            shown = shape;
        }
        cut();
    }

    static FitShape.Key[] shape() {
        return shape;
    }

    private static void cut() {
        if (shown == null || height <= 0) return;
        drawn = split < 0 ? shown : FitShape.split(shown, split, height);
        outlines = FitShape.outlines(drawn, height, rounds(drawn.length), grow);
        paths = new Path[outlines.length];
        for (int i = 0; i < paths.length; i++) paths[i] = path(outlines[i]);
        labels.clear();
    }

    private static float[] rounds(int n) {
        float[] round = new float[n];
        for (int i = 0; i < n; i++) round[i] = i == 15 || i == 19 ? 13 : 4.2f;  // Gboard's two pills
        return round;
    }

    /** For adjusting, where the two halves are one key. */
    private static void over(Canvas c) {
        if (split < 0) {
            host.over(c, outlines, paths);
            return;
        }
        FitShape.Outline[] o = FitShape.outlines(shown, height, rounds(shown.length), grow);
        Path[] p = new Path[o.length];
        for (int i = 0; i < p.length; i++) p[i] = path(o[i]);
        host.over(c, o, p);
    }

    private static Path path(FitShape.Outline o) {
        Path p = new Path();
        int n = o.p.length / 2;
        for (int i = 0; i < n; i++) {  // curves from the middle of one step to the next one's
            int k = (i + 1) % n;
            float x = o.p[2 * i], y = o.p[2 * i + 1];
            float mx = (x + o.p[2 * k]) / 2, my = (y + o.p[2 * k + 1]) / 2;
            if (i == 0) p.moveTo((o.p[2 * n - 2] + x) / 2, (o.p[2 * n - 1] + y) / 2);
            p.quadTo(x, y, mx, my);
        }
        p.close();
        return p;
    }

    /** One frame of a change; true while it goes on. */
    private static boolean step() {
        if (chasing) {
            glide();
            return true;
        }
        if (from == null && !growing) return false;
        float t = (SystemClock.uptimeMillis() - since) / (growing ? 1300f : 480f);
        if (growing) {
            float g = FitShape.clamp((t - .25f) / .75f, 0, 1);
            grow = t >= 1 ? 999 : g * g * (3 - 2 * g) * 110;
            growing = t < 1;
            cut();
            return true;
        }
        if (t >= 1) {
            from = null;
            shown = shape;
        } else {
            float e = LongPress.spring(t);
            FitShape.Key[] k = new FitShape.Key[shape.length];
            for (int i = 0; i < k.length; i++) {
                k[i] = shape[i].copy();
                k[i].x += (from[i].x - k[i].x) * (1 - e);
                k[i].y += (from[i].y - k[i].y) * (1 - e);
                k[i].t += (from[i].t - k[i].t) * (1 - e);
                k[i].w += (from[i].w - k[i].w) * (1 - e);
                k[i].h += (from[i].h - k[i].h) * (1 - e);
            }
            shown = k;
        }
        cut();
        return true;
    }

    // ------------------------------------------------------------------ touch

    /** A finger on the shaped keys: the key it came down on, and where that is in Gboard's grid. */
    private static final class Finger {
        int key = -1;
        float x, y;             // where it came down, in the frame
        float gx, gy;           // the grid key's middle, in the frame
        float per;              // px of the frame for one unit
        int dir = -1;
        boolean mine;           // measuring or adjusting
    }

    private static final Map<Integer, Finger> held = new HashMap<>();
    private static long streamDown;
    private static final float FLICK = 13;  // units: a finger moving less than this taps

    /** Where the grid is in the frame: {left, top, scale}. One-handed, Gboard scales it down. */
    private static float[] gridAt() {
        int[] f = new int[2], p = new int[2];
        frame.getLocationInWindow(f);
        grid.getLocationInWindow(p);
        float s = 1;
        for (Object o = grid; o instanceof View && o != frame; o = ((View) o).getParent()) s *= ((View) o).getScaleX();
        return new float[] {p[0] - f[0], p[1] - f[1], s};
    }

    private static Finger finger(float x, float y) {
        Finger n = new Finger();
        n.x = x;
        n.y = y;
        if (grid == null) return n;
        float[] g = gridAt();
        float u = ((x - g[0]) / g[2] - area.left) / unit, v = ((y - g[1]) / g[2] - area.top) / unit;
        if (u < -8 || u > FitShape.W + 8 || v < -5 || v > height + 5) return n;  // not on the keys
        n.per = unit * g[2];
        if (host != null) {
            n.mine = true;
            return n;
        }
        n.key = FitShape.hit(drawn, u, v);
        RectF r = flat[n.key];
        n.gx = g[0] + r.centerX() * g[2];
        n.gy = g[1] + r.centerY() * g[2];
        return n;
    }

    /** The key pressed last and its flick, for the triangle and the bubble. */
    private static int dirOf(int key) {
        for (Finger f : held.values()) if (f.key == key) return f.dir;
        return -1;
    }

    /** The place in Gboard's grid the finger at (x, y) stands for, into [c]. */
    private static void toGrid(Finger f, float x, float y, MotionEvent.PointerCoords c) {
        c.x = x;
        c.y = y;
        if (f == null || f.key < 0) return;
        float dx = x - f.x, dy = y - f.y;
        if (f.key >= FitShape.KANA) {  // Gboard's own keys: the finger as it moves
            c.x = f.gx + dx;
            c.y = f.gy + dy;
            return;
        }
        float len = (float) Math.hypot(dx, dy);
        f.dir = len < FLICK * f.per ? -1 : FitShape.pick(shape[f.key], FitShape.angle(dx, dy));
        c.x = f.gx;
        c.y = f.gy;
        if (f.dir < 0) return;
        double a = FitShape.rad(FitShape.BASE[f.dir]);
        float far = Math.max(len, dp(36));  // Gboard's own flick begins at about 18dp
        c.x += (float) Math.cos(a) * far;
        c.y += (float) Math.sin(a) * far;
    }

    /** A touch in the frame while the keys are shaped. */
    static boolean onTouch(MotionEvent ev) {
        int a = ev.getActionMasked(), i = ev.getActionIndex(), id = ev.getPointerId(i);
        if (a != MotionEvent.ACTION_DOWN && LongPress.holding()) {
            // The popup lies over the keys as drawn: it takes the finger where it is.
            try {
                LongPress.onTouch(ev);
            } catch (Throwable t) {
                Log.e(TAG, "long press", t);
            }
            if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) held.clear();
            return true;
        }
        if (a == MotionEvent.ACTION_DOWN) {
            held.clear();
            streamDown = ev.getEventTime();
        }
        boolean taken = false;
        MotionEvent out = null;
        try {
            if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_POINTER_DOWN) {
                held.put(id, finger(ev.getX(i), ev.getY(i)));
            }
            Finger first = held.get(ev.getPointerId(0));
            taken = first != null && first.mine && host != null;
            if (taken) measure(ev, a, first);
            else out = turned(ev);
        } catch (Throwable t) {
            fail("touch", t);
        }
        if (!taken) frame.pass(out != null ? out : ev);
        if (out != null) out.recycle();
        if (a == MotionEvent.ACTION_POINTER_UP) held.remove(id);
        if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) held.clear();
        if (board != null) board.invalidate();
        return true;
    }

    private static void measure(MotionEvent ev, int a, Finger f) {
        if (grid == null) return;
        float[] g = gridAt();
        for (int h = 0; h <= ev.getHistorySize(); h++) {
            boolean last = h == ev.getHistorySize();
            float x = last ? ev.getX(0) : ev.getHistoricalX(0, h), y = last ? ev.getY(0) : ev.getHistoricalY(0, h);
            float u = ((x - g[0]) / g[2] - area.left) / unit, v = ((y - g[1]) / g[2] - area.top) / unit;
            if (a == MotionEvent.ACTION_DOWN) {
                SegmentStrip.keyHaptic(board);
                host.down(u, v);
            } else if (a == MotionEvent.ACTION_MOVE) {
                host.move(u, v);
            } else if (last && (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL)) {
                host.up(u, v, a == MotionEvent.ACTION_CANCEL);
            }
            if (host == null) return;  // that was the last one
        }
    }

    /** The touch for Gboard's grid, the fingers on shaped keys moved to theirs there. */
    private static MotionEvent turned(MotionEvent ev) {
        int n = ev.getPointerCount(), h = ev.getHistorySize();
        MotionEvent.PointerProperties[] props = new MotionEvent.PointerProperties[n];
        for (int k = 0; k < n; k++) {
            props[k] = new MotionEvent.PointerProperties();
            ev.getPointerProperties(k, props[k]);
        }
        MotionEvent out = null;
        for (int t = 0; t <= h; t++) {
            MotionEvent.PointerCoords[] coords = new MotionEvent.PointerCoords[n];
            for (int k = 0; k < n; k++) {
                MotionEvent.PointerCoords c = coords[k] = new MotionEvent.PointerCoords();
                if (t < h) ev.getHistoricalPointerCoords(k, t, c);
                else ev.getPointerCoords(k, c);
                toGrid(held.get(ev.getPointerId(k)), c.x, c.y, c);
            }
            long time = t < h ? ev.getHistoricalEventTime(t) : ev.getEventTime();
            if (out == null) {
                out = MotionEvent.obtain(streamDown, time, ev.getAction(), n, props, coords, ev.getMetaState(),
                    ev.getButtonState(), ev.getXPrecision(), ev.getYPrecision(), ev.getDeviceId(),
                    ev.getEdgeFlags(), ev.getSource(), ev.getFlags());
            } else {
                out.addBatch(time, coords, ev.getMetaState());
            }
        }
        return out;
    }

    /** Where the key at [r] (in the frame, in Gboard's grid) is drawn, as a box; null: there. */
    static RectF place(RectF r) {
        if (grid == null || host != null) return null;
        float[] g = gridAt();
        for (int i = 0; i < flat.length; i++) {
            float x = g[0] + flat[i].centerX() * g[2], y = g[1] + flat[i].centerY() * g[2];
            if (!r.contains(x, y)) continue;
            float cx = g[0] + (area.left + drawn[i].x * unit) * g[2], cy = g[1] + (area.top + drawn[i].y * unit) * g[2];
            float w = Math.min(r.width(), (outlines[i].right - outlines[i].left) * unit * g[2]) / 2;
            float e = Math.min(r.height(), (outlines[i].bottom - outlines[i].top) * unit * g[2]) / 2;
            return new RectF(cx - w, cy - e, cx + w, cy + e);
        }
        return null;
    }

    // ------------------------------------------------------------------ Gboard's bubbles

    /** The bubbles moved: {x, y where Gboard put it, x, y as moved}. */
    private static final Map<View, float[]> bubbles = new WeakHashMap<>();

    /**
     * Gboard puts its bubble over the key in the grid, in a layer of its own over the keyboard: it
     * is moved by as much as the key is, before it is drawn.
     */
    private static void bubbles() {
        if (host != null) return;
        View root = frame.getRootView();
        if (!(root instanceof ViewGroup)) return;
        popups((ViewGroup) root, 0);
    }

    private static void popups(ViewGroup g, int depth) {
        for (int i = 0; i < g.getChildCount(); i++) {
            View v = g.getChildAt(i);
            if (v == frame || v.getVisibility() != View.VISIBLE || !(v instanceof ViewGroup)) continue;
            if (hasPopup(v, 0) && g.getWidth() >= frame.getWidth() && v.getWidth() < frame.getWidth()) {
                shift(v);
            } else if (depth < 8) {
                popups((ViewGroup) v, depth + 1);
            }
        }
    }

    private static boolean hasPopup(View v, int depth) {
        if (v.getClass().getSimpleName().endsWith("PopupView")) return true;
        if (!(v instanceof ViewGroup) || depth > 3) return false;
        ViewGroup g = (ViewGroup) v;
        for (int i = 0; i < g.getChildCount(); i++) if (hasPopup(g.getChildAt(i), depth + 1)) return true;
        return false;
    }

    private static void shift(View v) {
        float x = v.getTranslationX(), y = v.getTranslationY();
        float[] was = bubbles.get(v);
        if (was != null && was[2] == x && was[3] == y) return;  // as moved
        // The key it is for: the one in the grid it stands over.
        int[] p = new int[2], f = new int[2];
        v.getLocationInWindow(p);
        frame.getLocationInWindow(f);
        float[] g = gridAt();
        float cx = p[0] - f[0] + v.getWidth() / 2f, bottom = p[1] - f[1] + v.getHeight();
        int best = -1;
        float least = Float.MAX_VALUE;
        for (int i = 0; i < flat.length; i++) {
            float dx = g[0] + flat[i].centerX() * g[2] - cx, dy = g[1] + flat[i].top * g[2] - bottom;
            float d = dx * dx + dy * dy;
            boolean down = false;
            for (Finger h : held.values()) down |= h.key == i;
            if (down) d *= .05f;
            if (d < least) {
                least = d;
                best = i;
            }
        }
        float dx = (area.left + drawn[best].x * unit - flat[best].centerX()) * g[2];
        float dy = (area.top + drawn[best].y * unit - flat[best].centerY()) * g[2];
        float edge = v.getWidth() / 2f;
        dx = FitShape.clamp(cx + dx, Math.min(edge, cx), Math.max(frame.getWidth() - edge, cx)) - cx;
        v.setTranslationX(x + dx);
        v.setTranslationY(y + dy);
        bubbles.put(v, new float[] {x, y, x + dx, y + dy});
    }

    // ------------------------------------------------------------------ drawing

    private static float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
            frame.getContext().getResources().getDisplayMetrics());
    }

    private static void leaves(View v, List<View> out) {
        if (v.getVisibility() != View.VISIBLE || v.getWidth() <= 0 || v.getHeight() <= 0
            || v.getAlpha() < 0.02f) return;
        if (v instanceof TextView ? ((TextView) v).getText().length() > 0
                : v instanceof ImageView && ((ImageView) v).getDrawable() != null) out.add(v);
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) leaves(g.getChildAt(i), out);
        }
    }

    /** What of a label is ink, in the label: not the room around it. */
    private static RectF ink(View l) {
        RectF r = new RectF(0, 0, l.getWidth(), l.getHeight());
        if (l instanceof TextView) {
            TextView t = (TextView) l;
            float w = Math.min(r.width(), t.getPaint().measureText(t.getText().toString()));
            float h = Math.min(r.height(), t.getTextSize());
            return new RectF(r.centerX() - w / 2, r.centerY() - h / 2, r.centerX() + w / 2, r.centerY() + h / 2);
        }
        Drawable d = ((ImageView) l).getDrawable();
        RectF b = new RectF(d.getBounds());
        ((ImageView) l).getImageMatrix().mapRect(b);
        b.offset(l.getPaddingLeft(), l.getPaddingTop());
        return b.isEmpty() || !b.intersect(r) ? r : b;
    }

    static final class Board extends View {
        final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path wedge = new Path(), scratch = new Path();
        private final int[] color = new int[FitShape.KEYS + 1];
        private final int[] state = new int[FitShape.KEYS + 1];

        private boolean glass, moving;                 // the keys are glass; one of them still moves
        private final float[] pulled = new float[2];

        Board(Context c) {
            super(c);
        }

        @Override
        protected void onDraw(Canvas c) {
            if (grid == null || shown == null || outlines == null) return;
            try {
                c.save();
                c.translate(area.left, area.top);
                c.scale(unit, unit);
                // Drawn into a bitmap, it is for the strip to read the keys' colours from.
                if (host != null && c.isHardwareAccelerated() && host.draw(c, this, height)) {
                    c.restore();
                    return;
                }
                boolean more = step();
                glass = c.isHardwareAccelerated() && GlassLayer.fitStart(grid, keys, outlines, paths, area.left, area.top, unit);
                moving = false;
                for (int i = 0; i < keys.length; i++) key(c, i);
                if (host != null) over(c);
                c.restore();
                if (more || moving) postInvalidateOnAnimation();
            } catch (Throwable t) {
                fail("draw", t);
            }
        }

        private void key(Canvas c, int i) {
            View v = keys[i];
            FitShape.Outline o = outlines[i];
            float s = v.getScaleX();
            c.save();
            if (s != 1) c.scale(s, v.getScaleY(), o.mx, o.my);
            fill.setStyle(Paint.Style.FILL);
            if (glass) {
                c.save();
                c.scale(1 / unit, 1 / unit);
                moving |= GlassLayer.fitKey(c, grid, i, area.left, area.top, pulled);
                c.restore();
                c.translate(pulled[0] / unit, pulled[1] / unit);
            }
            fill.setColor(colorOf(i));
            c.drawPath(paths[i], fill);
            List<View> in = new ArrayList<>();
            leaves(v, in);
            float[] at = label(i, in);
            int dir = dirOf(i);
            if (dir >= 0 && v.isPressed()) triangle(c, i, dir, at);
            if (!in.isEmpty() && (grow > 900 || grow > 8)) {
                c.save();
                c.translate(at[0], at[1]);
                c.rotate(drawn[i].t);
                c.scale(at[2] / unit, at[2] / unit);
                RectF mid = flat[i];
                float fade = grow > 900 ? 1 : FitShape.clamp((grow - 8) / 22, 0, 1);
                for (View l : in) {
                    RectF r = in(l, grid);
                    c.save();
                    c.translate(r.left - mid.centerX(), r.top - mid.centerY());
                    float a = fade;
                    for (Object p = l; p != v; p = ((View) p).getParent()) a *= ((View) p).getAlpha();
                    if (a < .99f) c.saveLayerAlpha(0, 0, l.getWidth(), l.getHeight(), Math.round(a * 255));
                    l.draw(c);
                    if (a < .99f) c.restore();
                    c.restore();
                }
                c.restore();
            }
            c.restore();
        }

        /** Where key [i]'s label goes: {x, y, scale}. By the finger's place as far as it fits there. */
        private float[] label(int i, List<View> in) {
            RectF ink = new RectF();
            for (View l : in) {
                RectF r = in(l, grid), k = ink(l);
                k.offset(r.left - flat[i].centerX(), r.top - flat[i].centerY());
                if (ink.isEmpty()) ink.set(k);
                else ink.union(k);
            }
            int size = Math.round(ink.width()) * 10000 + Math.round(ink.height());
            float[] was = labels.get(i);
            if (was != null && was[3] == size) return was;
            FitShape.Outline o = outlines[i];
            FitShape.Key k = drawn[i];
            boolean wide = i >= FitShape.KANA || i == FitShape.SMALL || i == FitShape.PUNCT;
            float x0 = wide ? o.mx : k.x, y0 = wide ? o.my : k.y;
            // As far from the middle as the ink reaches, and a little room.
            float hw = Math.max(-ink.left, ink.right) / unit + 2.5f, hh = Math.max(-ink.top, ink.bottom) / unit + 1.5f;
            float[] at = {o.mx, o.my, .55f, size};
            search:
            for (float s = 1; s > .56f; s -= .09f) {
                for (int q = 0; q <= 4; q++) {
                    float x = x0 + (o.mx - x0) * q / 4, y = y0 + (o.my - y0) * q / 4;
                    if (!fits(o, k.t, x, y, hw * s, hh * s)) continue;
                    at[0] = x;
                    at[1] = y;
                    at[2] = s;
                    break search;
                }
            }
            labels.put(i, at);
            return at;
        }

        private boolean fits(FitShape.Outline o, float turn, float x, float y, float hw, float hh) {
            double c = Math.cos(FitShape.rad(turn)), s = Math.sin(FitShape.rad(turn));
            for (int i = 0; i < 8; i++) {  // the corners cut a little: ink is seldom there
                float u = hw * new float[] {-.8f, 0, .8f, 1, .8f, 0, -.8f, -1}[i];
                float v = hh * new float[] {-.8f, -1, -.8f, 0, .8f, 1, .8f, 0}[i];
                if (!o.contains((float) (x + u * c - v * s), (float) (y + u * s + v * c))) return false;
            }
            return true;
        }

        /** Gboard's mark of a flick: a triangle from that side of the key to its middle. */
        private void triangle(Canvas c, int i, int dir, float[] at) {
            double a = FitShape.rad(Float.isNaN(shape[i].a[dir]) ? FitShape.BASE[dir] + shape[i].t : shape[i].a[dir]);
            float far = 90, side = 78;
            double nx = Math.cos(a), ny = Math.sin(a);
            wedge.reset();
            wedge.moveTo(at[0], at[1]);
            wedge.lineTo((float) (at[0] + nx * far - ny * side), (float) (at[1] + ny * far + nx * side));
            wedge.lineTo((float) (at[0] + nx * far + ny * side), (float) (at[1] + ny * far - nx * side));
            wedge.close();
            scratch.reset();
            if (!scratch.op(wedge, paths[i], Path.Op.INTERSECT)) return;
            fill.setColor(colors(getContext())[5]);
            c.drawPath(scratch, fill);
        }

        // ---- the key's own colour, in its state now

        /** A kana key's. */
        int keyColor() {
            return colorOf(4);
        }

        private int colorOf(int i) {
            View v = keys[i];
            int s = java.util.Arrays.hashCode(v.getDrawableState()) * 31 + System.identityHashCode(v.getBackground());
            if (s == state[i] && color[i] != 0 && !v.isPressed()) return color[i];
            int c = sample(v);
            state[i] = s;
            color[i] = c;  // 0 too: a borderless key let go has no colour again
            return color[i];
        }

        /** The key's, and that of what it holds (Enter's colour is there); not the flick's triangle. */
        private void backgrounds(View v, List<Drawable> out) {
            Drawable d = v.getBackground();
            Drawable in = d instanceof android.graphics.drawable.DrawableWrapper
                ? ((android.graphics.drawable.DrawableWrapper) d).getDrawable() : d;
            if (d != null && !(in instanceof android.graphics.drawable.LevelListDrawable)) out.add(d);
            if (!(v instanceof ViewGroup)) return;
            for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) backgrounds(((ViewGroup) v).getChildAt(i), out);
        }

        private Bitmap small;

        /** The commonest colour of the key's background. */
        private int sample(View v) {
            List<Drawable> all = new ArrayList<>();
            backgrounds(v, all);
            if (small == null) small = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888);
            small.eraseColor(0);
            for (Drawable d : all) {
                android.graphics.Rect b = d.getBounds();
                if (b.isEmpty()) continue;
                Canvas c = new Canvas(small);
                c.scale(16f / b.width(), 16f / b.height());
                c.translate(-b.left, -b.top);
                d.draw(c);
            }
            Map<Integer, Integer> n = new HashMap<>();
            int best = 0, most = 0;
            for (int y = 2; y < 14; y++) {
                for (int x = 2; x < 14; x++) {
                    int p = small.getPixel(x, y);
                    if (p >>> 24 < 24) continue;
                    int k = n.merge(p, 1, Integer::sum);
                    if (k > most) {
                        most = k;
                        best = p;
                    }
                }
            }
            return best;
        }
    }
}
