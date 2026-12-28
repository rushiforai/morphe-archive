package dev.mozkey.bridge;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import java.util.ArrayList;
import java.util.List;

/**
 * Under Gboard's view: the picture, and a piece of glass under each thing of Gboard's that has a
 * shape of its own (the keys; popups: GlassPane). Icons, candidates and emoji lie on the ground
 * itself, which is blurred there. The keys are Gboard's own and
 * only looked at: where they are, how round, whether pressed.
 */
final class GlassLayer extends View {
    private static final String TAG = "MozkeyGlass";
    private static GlassLayer layer;

    /** One of Gboard's keys, with the light and the pull of the finger on it. */
    private static final class Key {
        final View v;
        final RectF box = new RectF();      // in the layer
        final Glass.Piece piece = new Glass.Piece();
        float radius, dense;
        boolean down, action;               // action: Enter and what stands in its place, in the accent
        int held = -1;                      // the finger that came down on it
        float p, speed;                     // pressed, 0..1 (a spring: it may overshoot)
        float x, y;                         // the finger, last seen
        float glow;                         // its light, which stays a while
        float gx, gy;                       // how far the glass is pulled

        Key(View v) {
            this.v = v;
            look();
        }

        void look() {
            List<View> in = new ArrayList<>();
            findTagged(v, "for-action-key", in);
            action = !in.isEmpty();
        }
    }

    private final View gboard;
    private final List<Key> keys = new ArrayList<>();
    private boolean stale = true, broken, fitted;  // fitted: FitKeyboard draws the keys
    private final Rect area = new Rect();   // the keyboard, in the layer
    private int top = -1, room;             // its top; the picture starts above it
    private float corner;
    private long last;
    private final GlassRows rows = new GlassRows();  // where the keys begin, under icons and candidates
    private float firstTop;
    private int listed;                     // candidates in the opened list
    private boolean away;                   // the keys have made room for it
    private final GlassPage page;           // Gboard's pages of symbols and the like
    private View bar;                       // the window's paint under the system's buttons
    private View input;                     // Gboard's, which paints there itself
    private float open, openTo;             // how far the blur has spread over the whole keyboard
    private float fx, fy;
    private String traced = "";

    private GlassLayer(Context c, View gboard) {
        super(c);
        this.gboard = gboard;
        page = new GlassPage(this);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    // ------------------------------------------------------------------ on and off

    /** Called when the strip wraps Gboard's view (made anew with every theme). */
    static void attach(Glide.Frame f, View gboardView) {
        layer = null;
        Glass.forget();
        try {
            if (!Glass.supported()) return;
            GlassLayer l = new GlassLayer(f.getContext(), gboardView);
            f.addView(l, 0, new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            layer = l;
            l.watch(f);
        } catch (Throwable t) {
            Log.e(TAG, "attach", t);
        }
    }

    private void watch(Glide.Frame f) {
        ViewTreeObserver.OnPreDrawListener draw = () -> {
            update();
            return true;
        };
        ViewTreeObserver.OnGlobalLayoutListener layout = () -> stale = true;
        View.OnAttachStateChangeListener a = new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                v.getViewTreeObserver().addOnPreDrawListener(draw);
                v.getViewTreeObserver().addOnGlobalLayoutListener(layout);
                stale = true;
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.getViewTreeObserver().removeOnPreDrawListener(draw);
                v.getViewTreeObserver().removeOnGlobalLayoutListener(layout);
            }
        };
        f.addOnAttachStateChangeListener(a);
        if (f.isAttachedToWindow()) a.onViewAttachedToWindow(f);
    }

    /** The glass look is on the keyboard shown. */
    static boolean active() {
        return layer != null && !layer.broken && Glass.on(layer.getContext());
    }

    /** The picture or a setting is another one. */
    static void changed() {
        if (layer == null) return;
        layer.stale = true;
        layer.fitVersion = -1;
        layer.invalidate();
        FitKeyboard.redraw();
    }

    static void redraw() {
        if (layer != null) layer.invalidate();
    }

    static void touch(MotionEvent e) {
        GlassLayer l = layer;
        if (l == null) return;
        int i = e.getActionIndex();
        if (e.getActionMasked() == MotionEvent.ACTION_MOVE) i = e.getPointerCount() - 1;
        l.fx = e.getX(i);
        l.fy = e.getY(i);
        int what = e.getActionMasked(), id = e.getPointerId(i);
        boolean ends = what == MotionEvent.ACTION_UP || what == MotionEvent.ACTION_CANCEL;
        if (what == MotionEvent.ACTION_DOWN || what == MotionEvent.ACTION_POINTER_DOWN) {
            // Gboard marks the key as pressed later, and need not draw anything for that.
            for (Key k : l.keys) if (k.box.contains(l.fx, l.fy)) k.held = id;
        }
        for (Key k : l.keys) {
            if (k.held >= 0 && (ends || what == MotionEvent.ACTION_POINTER_UP && k.held == id)) k.held = -1;
        }
        if (what != MotionEvent.ACTION_MOVE) {
            l.watch = android.os.SystemClock.uptimeMillis() + 150;
            l.invalidate();
        }
        for (Key k : l.keys) if (k.down) l.invalidate();
        if (l.fitted) FitKeyboard.redraw();
    }

    /** Where [v] lies on the picture: {x, y}. */
    static float[] on(View v) {
        GlassLayer l = layer;
        if (l == null) return new float[2];
        int[] a = new int[2], b = new int[2];
        if (v.getRootView() == l.getRootView()) {
            v.getLocationInWindow(a);
            l.getLocationInWindow(b);
        } else {  // a popup in a window of its own
            v.getLocationOnScreen(a);
            l.getLocationOnScreen(b);
        }
        return new float[] {a[0] - b[0], a[1] - b[1] - l.start()};
    }

    /** The picture's top in the layer. */
    private int start() {
        return Math.max(0, top - room);
    }

    // ------------------------------------------------------------------ what Gboard shows

    private static void find(View v, String cls, List<View> out) {
        if (v.getVisibility() != VISIBLE || v.getWidth() <= 0 || v.getHeight() <= 0) return;
        if (v.getClass().getSimpleName().equals(cls)) {
            out.add(v);
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) find(g.getChildAt(i), cls, out);
        }
    }

    static boolean tagged(View v, String word) {
        Object t = v.getTag();
        return t instanceof String && ((String) t + ".").contains("." + word + ".");
    }

    /** What is seen of [v] and in it with the selector [word]. */
    static void findTagged(View v, String word, List<View> out) {
        if (v.getVisibility() != VISIBLE || v.getWidth() <= 0 || v.getHeight() <= 0) return;
        if (tagged(v, word)) out.add(v);
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) findTagged(g.getChildAt(i), word, out);
        }
    }

    /** Where [v] is drawn in the layer, inside its padding; false: not (wholly) there. */
    private boolean where(View v, RectF out) {
        float l = v.getPaddingLeft(), t = v.getPaddingTop();
        float r = v.getWidth() - v.getPaddingRight(), b = v.getHeight() - v.getPaddingBottom();
        out.set(l, t, r, b);
        Object o = v;
        while (o instanceof View && o != getParent()) {
            View w = (View) o;
            w.getMatrix().mapRect(out);
            out.offset(w.getLeft(), w.getTop());
            o = w.getParent();
            if (o instanceof View && o != getParent()) out.offset(-((View) o).getScrollX(), -((View) o).getScrollY());
        }
        return o == getParent() && out.right > 0 && out.left < getWidth();
    }

    private void scan() {
        List<View> found = new ArrayList<>();
        find(gboard, "SoftKeyView", found);
        Rect kb = SegmentStrip.keyboardArea();
        if (kb != null) area.set(kb);
        if (!area.isEmpty()) top = area.top;
        room = dp(130);
        if (top < 0 || getHeight() <= top) return;
        // The picture goes on under the system's buttons.
        boolean docked = !SegmentStrip.floating();
        bar = docked ? GlassFoot.bar(getRootView()) : null;
        input = docked ? GlassFoot.input(gboard, 0) : null;
        int deep = getHeight();
        if (bar != null) {
            int[] a = new int[2], me = new int[2];
            bar.getLocationInWindow(a);
            getLocationInWindow(me);
            deep = Math.max(deep, a[1] - me[1] + bar.getHeight());
            bar.invalidate();
        }
        GlassFoot.redraw();
        Glass.foot(footAt() - start());
        Glass.size(getContext(), getWidth(), deep - start(), getResources().getDisplayMetrics().density);
        List<Key> was = new ArrayList<>(keys);
        keys.clear();
        RectF r = new RectF();
        Look look = new Look(getContext());
        List<View> tops = new ArrayList<>();
        java.util.Map<Integer, Integer> inks = new java.util.HashMap<>();
        float first = Float.MAX_VALUE;
        StringBuilder b = new StringBuilder();
        // A page of symbols: they are keys to Gboard, but lie on the ground as emoji do.
        boolean paged = page.find(gboard);
        if (paged) found.clear();
        List<View> seen = new ArrayList<>();
        List<GlassRows.Box> boxes = new ArrayList<>();
        for (View v : found) {
            if (!where(v, r) || r.width() < dp(14) || r.height() < dp(24)) continue;
            tops.clear();
            findTagged(v, "for-candidate-key", tops);
            boolean candidate = !tops.isEmpty();
            if (!candidate) findTagged(v, "keytop", tops);
            seen.add(v);
            boxes.add(new GlassRows.Box(r.left, r.top, r.width(), r.height(), candidate, !candidate && !tops.isEmpty()));
        }
        if (!paged) rows.look(boxes, area.left, top, area.right, area.bottom, getResources().getDisplayMetrics().density);
        listed = paged ? 0 : rows.listed;
        float row = rows.row;
        for (int i = 0; i < seen.size(); i++) {
            GlassRows.Box box = boxes.get(i);
            // Above the keys: icons on the ground. A candidate: a key to Gboard, but without a shape.
            if (box.candidate || box.top < rows.edge) continue;
            View v = seen.get(i);
            r.set(box.left, box.top, box.left + box.width, box.top + box.height);
            Key k = null;
            for (Key o : was) if (o.v == v) k = o;
            if (k == null) k = new Key(v);
            k.box.set(r);
            k.look();
            k.radius = look.radius(v, r);
            k.dense = Glass.dense(getContext(), onPicture(r), 0, false, false);
            letters(v, inks);
            keys.add(k);
            first = Math.min(first, r.top);
            if (b.length() < 400) b.append(' ').append(Math.round(r.left)).append(',').append(Math.round(r.top)).append('+')
                .append(Math.round(r.width())).append('x').append(Math.round(r.height())).append('r').append(Math.round(k.radius));
        }
        int most = 0, letters = 0;
        for (java.util.Map.Entry<Integer, Integer> i : inks.entrySet()) {
            if (i.getValue() <= most) continue;
            most = i.getValue();
            letters = i.getKey();
        }
        if (most > 90) Glass.seen(letters);  // more than a stray word
        if (keys.size() < 8) {   // a page of Gboard's without a keyboard: only what is a key there too
            for (int i = keys.size() - 1; i >= 0; i--) {
                tops.clear();
                findTagged(keys.get(i).v, "keytop", tops);
                if (tops.isEmpty()) keys.remove(i);
            }
        }
        // Candidates over the whole keyboard, or a page: all of the ground becomes calm.
        openTo = paged || listed > 0 || keys.size() < 8 && !found.isEmpty() ? 1 : 0;
        firstTop = first;
        away = listed > 0 && row > 0 && first > row + dp(40);
        if (Glass.line((row > 0 ? row - dp(6) : top + dp(50)) - start())) SegmentStrip.reglass();
        corner = SegmentStrip.corner();
        String t = "glass keys=" + keys.size() + "/" + found.size() + " top=" + top + " size=" + getWidth() + "x" + getHeight()
            + " corner=" + corner + " listed=" + listed + " row=" + Math.round(row) + b;
        if (!t.equals(traced)) {
            traced = t;
            MozkeyBridge.trace(t);
        }
    }

    /** Where the strip under the keyboard begins, in the layer; its end if there is none. */
    private float footAt() {
        View v = input != null && input.getPaddingBottom() > 0 ? input : bar;
        if (v == null) return getHeight();
        int[] a = new int[2], me = new int[2];
        v.getLocationInWindow(a);
        getLocationInWindow(me);
        return a[1] - me[1] + (v == bar ? 0 : v.getHeight() - v.getPaddingBottom());
    }

    /** Counts the colours of the letters in [v], the large ones for more than the hints beside them. */
    private static void letters(View v, java.util.Map<Integer, Integer> out) {
        if (v.getVisibility() != VISIBLE) return;
        if (v instanceof android.widget.TextView) {
            android.widget.TextView t = (android.widget.TextView) v;
            if (t.length() > 0) out.merge(t.getCurrentTextColor() | 0xFF000000, Math.round(t.getTextSize()), Integer::sum);
        } else if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) letters(g.getChildAt(i), out);
        }
    }

    private RectF onPicture(RectF r) {
        return new RectF(r.left, r.top - start(), r.right, r.bottom - start());
    }

    /** What the scan needs of the settings and of Gboard's keys. */
    private static final class Look {
        final float dp;
        private final Outline o = new Outline();
        private final Rect r = new Rect();

        Look(Context c) {
            dp = c.getResources().getDisplayMetrics().density;
        }

        /** The key's own corners, off its background; else a little round. */
        float radius(View v, RectF box) {
            float best = -1;
            for (View w = v; w != null; ) {
                Drawable d = w.getBackground();
                if (d != null) {
                    o.setEmpty();
                    d.getOutline(o);
                    if (o.getRect(r) && r.width() > box.width() * .7f && o.getRadius() > 0) best = Math.max(best, o.getRadius());
                }
                w = w instanceof ViewGroup && ((ViewGroup) w).getChildCount() > 0 ? ((ViewGroup) w).getChildAt(0) : null;
            }
            float most = Math.min(box.width(), box.height()) / 2;
            return Math.min(most, best > 0 ? Math.max(best, 6 * dp) : 10 * dp);
        }
    }

    private final RectF now = new RectF();

    /** Before each frame the keyboard draws. */
    private final List<View> mics = new ArrayList<>();
    private final java.util.Map<Drawable, Integer> micSeen = new java.util.WeakHashMap<>();
    private String micTraced = "";

    /** The microphone is an icon like its neighbours: its disc shows only while it listens. */
    private void mics(boolean glass) {
        if (stale) {
            mics.clear();
            findTagged(gboard, "background-icon.for-mic", mics);
        }
        for (View v : mics) {
            Drawable d = v.getBackground();
            if (d == null) continue;
            int alpha = !glass || v.isActivated() ? 255 : 0;
            Integer was = micSeen.get(d);
            // Gboard's drawable sets its alpha anew when its state changes: look at what it is now.
            if (alpha == 255 ? was == null || was == 255 : d.getAlpha() == 0) continue;
            micSeen.put(d, alpha);
            d.mutate().setAlpha(alpha);
            String t = "glass mic " + d.getClass().getSimpleName() + " alpha=" + d.getAlpha() + " activated=" + v.isActivated();
            if (!t.equals(micTraced)) MozkeyBridge.trace(micTraced = t);
        }
    }

    private void update() {
        if (broken) return;
        try {
            boolean glass = Glass.on(getContext());
            mics(glass);
            if (!glass) {
                GlassFoot.off();
                if (page.off()) invalidate();
                if (!keys.isEmpty()) {  // no longer: the keys go back to their places
                    for (Key k : keys) {
                        k.v.setTranslationX(0);
                        k.v.setTranslationY(0);
                    }
                    keys.clear();
                    invalidate();
                }
                stale = true;
                return;
            }
            foot();
            if (getRootView() instanceof ViewGroup) GlassPane.look((ViewGroup) getRootView(), (View) getParent(), 0);
            Rect kb = SegmentStrip.keyboardArea();
            if (kb != null && !kb.equals(area)) stale = true;
            if (stale || listed > 0) {  // the list slides, and goes, without a new layout
                boolean all = stale;
                float to = openTo, at = firstTop;
                boolean gone = away;
                stale = false;
                scan();
                foot();  // just found, and maybe no other frame follows
                if (page.look()) invalidate();
                if (all || to != openTo || gone != away || at != firstTop) invalidate();
                return;
            }
            if (page.look()) invalidate();
            if (FitKeyboard.fitted() != fitted) {
                fitted = !fitted;
                invalidate();
            }
            boolean again = false;
            for (Key k : keys) {
                if (fitted) break;
                if (pressed(k) != k.down) again = true;
                if (!k.v.isShown() || !where(k.v, now)) {
                    stale = again = true;
                } else if (Math.abs(now.left - k.gx * .35f - k.box.left) > .3f || Math.abs(now.top - k.gy * .35f - k.box.top) > .3f
                        || Math.abs(now.width() - k.box.width()) > .3f) {
                    k.box.set(now);
                    k.box.offset(-k.gx * .35f, -k.gy * .35f);
                    again = true;
                }
            }
            if (again) invalidate();
        } catch (Throwable t) {
            fail(t);
        }
    }

    private void foot() {
        if (Glass.ready() && !SegmentStrip.floating()) GlassFoot.look(input, bar, open);
    }

    private void fail(Throwable t) {
        Log.e(TAG, "layer", t);
        MozkeyBridge.trace("glass failed " + t);
        broken = true;
        keys.clear();
        postInvalidate();
    }

    // ------------------------------------------------------------------ drawing

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private final Path shape = new Path();

    @Override
    protected void onDraw(Canvas c) {
        if (top < 0 || !Glass.on(getContext())) return;
        try {
            // The keyboard's own outline: its upper corners are round with Expressive Look.
            shape.reset();
            float below = SegmentStrip.floating() ? corner : 0;
            shape.addRoundRect(area.left, top, area.right, area.bottom,
                new float[] {corner, corner, corner, corner, below, below, below, below}, Path.Direction.CW);
            if (broken || !c.isHardwareAccelerated() || !Glass.ready()) {
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                p.setColor(Glass.palette()[0]);
                c.drawPath(shape, p);
                return;
            }
            long t = android.os.SystemClock.uptimeMillis();
            float dt = Math.min(.034f, Math.max(.001f, (t - last) / 1000f));
            last = t;
            open = android.animation.ValueAnimator.areAnimatorsEnabled()
                ? open + (openTo - open) * (1 - (float) Math.exp(-dt * 13)) : openTo;
            boolean more = Math.abs(openTo - open) > .004f;
            if (!more) open = openTo;
            Glass.ground(getContext(), c, shape, 0, -start(), open);
            page.draw(c, 0, -start());
            if (!fitted && !away) for (Key k : keys) more |= key(c, k, dt);
            if (more || t < watch) postInvalidateOnAnimation();
        } catch (Throwable t) {
            fail(t);
        }
    }

    /** Draws one key's glass; true while it still moves. */
    private boolean key(Canvas c, Key k, float dt) {
        boolean more = move(k, dt, fx, fy);
        Glass.piece(getContext(), c, k.piece, 0, -start());
        if (k.v.getTranslationX() != k.gx * .35f || k.v.getTranslationY() != k.gy * .35f) {  // the letter goes along
            k.v.setTranslationX(k.gx * .35f);
            k.v.setTranslationY(k.gy * .35f);
        }
        return more;
    }

    private long watch;                     // until then a key may still become pressed, or be let go

    /** Whether [k] is to look pressed: by Gboard's word, or while the finger that came down on it is near. */
    private boolean pressed(Key k) {
        if (k.v.isPressed()) return true;
        return k.held >= 0 && Math.hypot(fx - k.box.centerX(), fy - k.box.centerY()) < 1.5f * Math.max(k.box.width(), k.box.height());
    }

    /**
     * One step of [k]'s light and pull, the finger being at ([fx], [fy]); true while it still moves.
     * After the pressed glass of github.com/Glass-HQ/liquid-glass (MIT; notice: THIRD_PARTY_NOTICES.md, 8).
     */
    private boolean move(Key k, float dt, float fx, float fy) {
        boolean down = pressed(k);
        if (down && !k.down) {
            k.p = Math.max(k.p, .55f);  // a short tap is seen too
            k.x = fx;
            k.y = fy;
            // Down before the finger was seen (a hardware key): lit from its middle.
            if (!k.box.contains(fx, fy)) {
                k.x = k.box.centerX();
                k.y = k.box.centerY();
            }
        }
        k.down = down;
        if (down && Math.hypot(fx - k.box.centerX(), fy - k.box.centerY()) < 3 * Math.max(k.box.width(), k.box.height())
                && k.box.contains(k.x, k.y)) {
            k.x = fx;
            k.y = fy;
        }
        float to = down ? 1 : 0, w = down ? 34 : 20, z = down ? .8f : .5f;
        for (int i = 0; i < 4; i++) {
            float h = dt / 4;
            k.speed += (w * w * (to - k.p) - 2 * z * w * k.speed) * h;
            k.p += k.speed * h;
        }
        boolean more = Math.abs(to - k.p) > .004f || Math.abs(k.speed) > .02f;
        if (!more) {
            k.p = to;
            k.speed = 0;
        }
        float pull = Glass.look(getContext()).pull;
        // The glass gives towards the finger, less and less the farther it goes.
        float dx = k.x - k.box.centerX(), dy = k.y - k.box.centerY(), len = (float) Math.hypot(dx, dy), max = dp(16) * pull;
        float far = len < 1 ? 0 : max * (1 - (float) Math.exp(-len / (dp(46)))) * k.p;
        float gx = len < 1 ? 0 : dx / len * far, gy = len < 1 ? 0 : dy / len * far;
        Glass.Piece g = k.piece;
        float grow = dp(1.6f) * k.p * pull;
        g.box.set(k.box);
        g.box.inset(-grow, -grow);
        if (gx > 0) g.box.right += gx; else g.box.left += gx;
        if (gy > 0) g.box.bottom += gy; else g.box.top += gy;
        // Pulled out one way, it gets a little narrower the other.
        g.box.inset(Math.abs(gy) * .10f, Math.abs(gx) * .10f);
        g.round(k.radius + grow);
        g.milk = k.action ? Glass.accent() : Glass.milk(getContext());
        g.dense = k.action ? Glass.TINTED : k.dense;
        g.tx = Math.max(g.box.left, Math.min(g.box.right, k.x));
        g.ty = Math.max(g.box.top, Math.min(g.box.bottom, k.y));
        // The finger hides the key: the light stays a little when it has gone.
        k.glow = down ? Math.max(k.glow, Math.min(1, k.p)) : k.glow * (float) Math.exp(-dt / .16f);
        if (k.glow < .01f) k.glow = 0;
        g.press = Math.max(k.glow, Math.max(0, k.p));
        k.gx = gx;
        k.gy = gy;
        return more || k.glow > 0 && !down;
    }

    // ------------------------------------------------------------------ keys of the user's own shape (FitKeyboard)

    private Key[] fit;
    private android.graphics.Path[] fitPaths;
    private Object fitFor;                  // the outlines fitPaths are made of
    private Bitmap fitField;
    private Object fitWanted, fitMade;
    private boolean fitMaking;
    private int fitVersion = -1;
    private long fitLast;
    private float fitDt;

    /** Before FitKeyboard draws its keys: [o] in its units, [unit] px each, from ([left], [top]) in [grid]. */
    static boolean fitStart(View grid, View[] v, FitShape.Outline[] o, android.graphics.Path[] paths, float left, float top, float unit) {
        GlassLayer l = layer;
        if (l == null || !active()) return false;
        long t = android.os.SystemClock.uptimeMillis();
        l.fitDt = Math.min(.034f, Math.max(.001f, (t - l.fitLast) / 1000f));
        l.fitLast = t;
        if (l.fit == null || l.fit.length != v.length || l.fit[0].v != v[0]) {
            l.fit = new Key[v.length];
            for (int i = 0; i < v.length; i++) l.fit[i] = new Key(v[i]);
            l.fitFor = null;
        }
        if (l.fitFor != o || l.fitVersion != Glass.drawn()) {
            l.fitFor = o;
            l.fitVersion = Glass.drawn();
            float[] at = on(grid);
            Matrix m = new Matrix();
            m.setScale(unit, unit);
            l.fitPaths = new android.graphics.Path[o.length];
            for (int i = 0; i < o.length; i++) {
                l.fitPaths[i] = new android.graphics.Path();
                paths[i].transform(m, l.fitPaths[i]);
                RectF b = l.fit[i].box;
                b.set(o[i].left * unit, o[i].top * unit, o[i].right * unit, o[i].bottom * unit);
                RectF p = new RectF(b);
                p.offset(at[0] + left, at[1] + top);
                l.fit[i].look();
                l.fit[i].dense = Glass.dense(l.getContext(), p, 0, false, false);
            }
            l.fitWanted = o;
            l.fitField(o, unit, grid);
        }
        return true;
    }

    /** Makes the depths of [o] off the main thread; until then those of the shape before serve. */
    private void fitField(FitShape.Outline[] o, float unit, View grid) {
        if (fitMaking || fitMade == o) return;
        fitMaking = true;
        float w = 0, h = 0;
        float[][] k = new float[o.length][];
        for (int i = 0; i < o.length; i++) {
            k[i] = o[i].p.clone();
            w = Math.max(w, o[i].right * unit);
            h = Math.max(h, o[i].bottom * unit);
        }
        final int pw = Math.round(w) + 8, ph = Math.round(h) + 8;
        final float dp = getResources().getDisplayMetrics().density;
        SegmentStrip.runOffMain(() -> {
            Bitmap b = null;
            try {
                long t = android.os.SystemClock.uptimeMillis();
                b = GlassField.make(k, unit, pw, ph, dp);
                MozkeyBridge.trace("glass field " + b.getWidth() + "x" + b.getHeight() + " ms="
                    + (android.os.SystemClock.uptimeMillis() - t));
            } catch (Throwable t) {
                Log.e(TAG, "field", t);
                MozkeyBridge.trace("glass field failed " + t);
            }
            final Bitmap made = b;
            post(() -> {
                fitMaking = false;
                fitMade = o;
                if (made != null) fitField = made;
                if (fitWanted != o && fitWanted instanceof FitShape.Outline[]) {
                    fitField((FitShape.Outline[]) fitWanted, unit, grid);
                }
                FitKeyboard.redraw();
            });
        });
    }

    /** Glass for the fitted key [i]; the canvas' point (0, 0) is the keys' upper left corner, in px. */
    static boolean fitKey(Canvas c, View grid, int i, float left, float top, float[] pulled) {
        GlassLayer l = layer;
        if (l == null || l.fit == null || l.fitPaths == null) return false;
        Key k = l.fit[i];
        float[] at = on(grid);
        float ox = at[0] + left, oy = at[1] + top;
        boolean more = l.move(k, l.fitDt, l.fx - ox, l.fy - oy - l.start());
        Glass.Piece g = k.piece;
        // The shape itself is pulled: drawn larger, towards the finger.
        c.save();
        c.translate(g.box.centerX(), g.box.centerY());
        c.scale(g.box.width() / k.box.width(), g.box.height() / k.box.height());
        c.translate(-k.box.centerX(), -k.box.centerY());
        g.box.set(k.box);
        Glass.shape(l.getContext(), c, l.fitPaths[i], l.fitField, g, ox, oy);
        c.restore();
        pulled[0] = k.gx * .35f;
        pulled[1] = k.gy * .35f;
        return more;
    }

    // ------------------------------------------------------------------ for Panta's own strip

    /** The picture as the strip's ground, moving with it. */
    static final class Ground extends Drawable {
        private final View host;
        private final float[] radii;
        private final Path path = new Path();

        private final boolean panel;

        /** Corners: [top] above, [bottom] below. */
        Ground(View host, float top, float bottom) {
            this(host, top, bottom, false);
        }

        /** [panel]: of something that has risen over the rest, blurred all over. [host] may be on its way up. */
        Ground(View host, float top, float bottom, boolean panel) {
            this.host = host;
            this.panel = panel;
            radii = new float[] {top, top, top, top, bottom, bottom, bottom, bottom};
        }

        @Override
        public void draw(Canvas c) {
            float[] at = on(host);
            path.reset();
            path.addRoundRect(new RectF(getBounds()), radii, Path.Direction.CW);
            if (!c.isHardwareAccelerated()) {
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                p.setColor(Glass.palette()[0]);
                c.drawPath(path, p);
                return;
            }
            if (panel) {
                GlassPane.calm(host, c, new RectF(getBounds()), radii[0], new float[] {at[0], at[1] - host.getTranslationY()});
                return;
            }
            Glass.ground(host.getContext(), c, path, at[0], at[1], 0);
        }

        @Override
        public void getOutline(Outline o) {
            o.setRoundRect(getBounds(), radii[0]);
            o.setAlpha(1);
        }

        @Override
        public void setAlpha(int a) {}

        @Override
        public void setColorFilter(android.graphics.ColorFilter f) {}

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    /** A button of glass: lit where it is touched, and a little larger meanwhile. */
    static final class Button extends Drawable {
        private final View host;
        private final Glass.Piece g = new Glass.Piece();
        private final float radius;
        private int milk;
        private float dense, p, speed, hx = -1, hy, room = 7;
        private boolean down;
        private long last;

        Button(View host, float radius, int milk, float dense) {
            this.host = host;
            this.radius = radius;
            this.milk = milk;
            this.dense = dense;
        }

        /** There are [dp] around it for its shadow. */
        void room(float dp) {
            if (room == dp) return;
            room = dp;
            invalidateSelf();
        }

        void colour(int milk, float dense) {
            if (this.milk == milk && this.dense == dense) return;
            this.milk = milk;
            this.dense = dense;
            invalidateSelf();
        }

        @Override
        public boolean isStateful() {
            return true;
        }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean d = false;
            for (int s : state) d |= s == android.R.attr.state_pressed;
            if (d == down) return false;
            down = d;
            if (d) p = Math.max(p, .55f);
            last = android.os.SystemClock.uptimeMillis();
            invalidateSelf();
            return true;
        }

        @Override
        public void setHotspot(float x, float y) {
            hx = x;
            hy = y;
        }

        @Override
        public void draw(Canvas c) {
            long t = android.os.SystemClock.uptimeMillis();
            float dt = Math.min(.034f, (t - last) / 1000f), to = down ? 1 : 0, w = down ? 34 : 20, z = down ? .8f : .5f;
            last = t;
            for (int i = 0; i < 4; i++) {
                speed += (w * w * (to - p) - 2 * z * w * speed) * dt / 4;
                p += speed * dt / 4;
            }
            boolean more = Math.abs(to - p) > .004f || Math.abs(speed) > .02f;
            if (!more) {
                p = to;
                speed = 0;
            }
            g.box.set(getBounds());
            float d = host.getResources().getDisplayMetrics().density, grow = 2 * d * p * Glass.look(host.getContext()).pull;
            g.box.inset(-grow, -grow);
            g.round(radius + grow);
            g.room = Math.max(1, room - grow / d);
            g.milk = milk;
            g.dense = dense;
            g.press = Math.max(0, p);
            g.tx = hx < 0 ? g.box.centerX() : hx;
            g.ty = hx < 0 ? g.box.centerY() : hy;
            float[] at = on(host);
            Glass.piece(host.getContext(), c, g, at[0], at[1]);
            if (more) host.postInvalidateOnAnimation();
        }

        @Override
        public void setAlpha(int a) {}

        @Override
        public void setColorFilter(android.graphics.ColorFilter f) {}

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }
}
