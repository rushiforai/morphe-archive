package dev.mozkey.bridge;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.Region;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Mozkey's segment strip, a row just above Gboard's keyboard.
 *
 * It shows the sentence being typed, split into Mozc's segments; segments Mozc is unsure about
 * are tinted. Tapping a segment focuses it in Gboard's session, so Gboard's own candidate bar
 * lists that segment's candidates (see mozcjni.cc, g_pending_focus).
 */
public final class SegmentStrip {
    private static final String TAG = "MozkeyBridge";
    private static final int LOW_GAP = 900;
    private static final long ANALYZE_DELAY_MS = 250;
    private static final Object ANALYZE_TOKEN = new Object();

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final ExecutorService worker = Executors.newSingleThreadExecutor();

    private static FrameLayout wrapper;
    private static View gboardView;
    private static View band;  // keyboard-coloured gap above Gboard's header when the strip is lowered
    private static LinearLayout strip;
    private static LinearLayout segRow;        // one line: scrolls sideways
    private static HorizontalScrollView segScroll;
    private static FlowRow flow;               // several lines: wraps, scrolls up and down
    private static android.widget.ScrollView flowScroll;
    private static int maxLines = 1;
    private static int lines = 1;
    private static TextView kanaButton;
    private static boolean tempAscii;
    private static int stripHeight;
    private static int chipHeight;     // one line: fits Gboard's header row, so no gap above it
    private static InputMethodService service;
    /** Keyboard top in Gboard's view, from the last insets (-1: not known yet). */
    private static int keyboardTopInView = -1;
    /** Keyboard colors read off Gboard's view: {background, key}; null until read. */
    private static int[] keyboardColors;
    private static final Object SAMPLE_TOKEN = new Object();

    // Gboard's candidate row is shown only while a segment is picked: otherwise the strip lies
    // over it (lowered), and picking a segment raises the strip off it with a spring. The
    // app's insets never change, so the app does not jump. Later a setting (this preference).
    private static boolean hideCandidates = true;
    private static boolean autoShowUserDict = true;
    private static final Object CALLBACK_TOKEN = new Object();
    private static int headerHeight;   // Gboard's candidate row (0: not found)
    /** Height of the row the lowered strip lies on: the candidate row (not an emoji row over it). */
    private static int coverHeight;
    private static boolean bandOn, bandBelow;
    private static int lowTop = -1;    // strip top in the wrapper, lowered / raised
    private static int highTop = -1;
    private static float raise = 1f;   // 0 lowered .. 1 raised (springs may overshoot)
    private static boolean raised = true;
    private static android.animation.ValueAnimator raiseAnim;

    // State, main thread only.
    private static final List<String[]> segments = new ArrayList<>();  // {value, reading, focused}
    private static String analyzedReadings;  // readings joined by '|' that gaps belong to
    private static List<Integer> gaps = new ArrayList<>();
    private static int generation;
    /** Segments whose value the user picked (same readings): no longer tinted. */
    private static final java.util.Set<Integer> chosen = new java.util.HashSet<>();
    /** Segments the user merged in the strip: merged reading -> length of its first part. */
    private static final java.util.Map<String, Integer> merged = new java.util.HashMap<>();
    /** Focused segment at the last render, to flash the merge marks once on a new focus. */
    private static int lastFocused = -1;

    private SegmentStrip() {}

    static InputMethodService service() {
        return service;
    }

    // ------------------------------------------------------------------ hooks

    /** Called from the patched LatinIME.setInputView: puts the strip over Gboard's view. */
    public static View wrap(InputMethodService ims, View gboardView) {
        try {
            if (gboardView == null) return null;
            service = ims;
            SegmentStrip.gboardView = gboardView;
            ViewParent parent = gboardView.getParent();
            if (wrapper != null && parent == wrapper) return wrapper;
            if (parent instanceof ViewGroup) ((ViewGroup) parent).removeView(gboardView);
            keyboardColors = null;  // a new view: maybe a new theme
            build(gboardView.getContext());
            ViewGroup.LayoutParams lp = gboardView.getLayoutParams();
            wrapper.addView(gboardView, lp != null ? new FrameLayout.LayoutParams(lp)
                : new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            wrapper.addView(band, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, stripHeight, Gravity.TOP));
            wrapper.addView(strip, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, stripHeight, Gravity.TOP));
            Glide.attach((Glide.Frame) wrapper, gboardView);
            Log.i(TAG, "segment strip attached");
            return wrapper;
        } catch (Throwable t) {
            Log.e(TAG, "segment strip failed; using Gboard's view only", t);
            return gboardView;
        }
    }

    /** Called at the end of Gboard's onComputeInsets: place the strip above the keyboard. */
    public static void fixInsets(InputMethodService ims, InputMethodService.Insets insets) {
        try {
            if (strip == null || wrapper == null || !wrapper.isAttachedToWindow()) return;
            int[] loc = new int[2];
            wrapper.getLocationInWindow(loc);
            int keyboardTop = insets.contentTopInsets;
            if (strip.getParent() != wrapper && keyboardTop < loc[1] + wrapper.getHeight() - 2) restoreStrip();
            if (placeFloating(insets, loc, keyboardTop)) return;
            int header = hideCandidates ? findHeaderHeight(keyboardTop) : 0;
            if (keyboardTop - loc[1] != keyboardTopInView) {
                keyboardTopInView = keyboardTop - loc[1];
                scheduleSample(0);
            }
            if (header != headerHeight) {
                headerHeight = header;
                MozkeyBridge.trace("strip header=" + header + " stripHeight=" + stripHeight);
                main.post(SegmentStrip::render);  // the strip's height follows the header row
                scheduleSample(0);
            }
            // Raised: above Gboard's header row (as before). Lowered: over the header row.
            int high = keyboardTop - stripHeight;
            int low = header > 0 ? keyboardTop + header - stripHeight : high;
            if (high < loc[1]) return;  // no room above (full screen keyboards etc.)
            highTop = high - loc[1];
            lowTop = low - loc[1];
            // The band fills what the lowered strip leaves: the gap above the header row, or
            // (a header taller than the strip, an emoji row over the candidates) its top part.
            bandBelow = low > keyboardTop;
            band.setTranslationY(Math.min(low, keyboardTop) - loc[1]);
            int bandHeight = Math.abs(keyboardTop - low);
            if (band.getLayoutParams().height != bandHeight) {
                band.getLayoutParams().height = bandHeight;
                band.requestLayout();
            }
            bandOn = header > 0 && bandHeight > 0;
            applyRaise();
            int top = (raised ? highTop : lowTop) + loc[1];  // touchable from the strip's resting place
            // The app's area ends at the lowered strip; a raised strip floats over the app.
            insets.contentTopInsets = Math.min(low, keyboardTop);
            insets.visibleTopInsets = Math.min(insets.visibleTopInsets, insets.contentTopInsets);
            Rect area = new Rect(loc[0], top, loc[0] + wrapper.getWidth(), keyboardTop);
            if (insets.touchableInsets == InputMethodService.Insets.TOUCHABLE_INSETS_REGION) {
                insets.touchableRegion.op(area, Region.Op.UNION);
            } else {
                insets.touchableRegion.setEmpty();
                insets.touchableRegion.set(loc[0], top, loc[0] + wrapper.getWidth(), loc[1] + wrapper.getHeight());
                insets.touchableInsets = InputMethodService.Insets.TOUCHABLE_INSETS_REGION;
            }
        } catch (Throwable t) {
            Log.e(TAG, "fixInsets", t);
        }
    }

    /** Width of the floating keyboard the strip sits on, or 0 when the keyboard is docked. */
    private static int floatingWidth;
    private static Rect lastStripArea;  // what the floating strip added to the touchable region
    private static String lastFloatTrace = "";

    /**
     * Gboard's floating keyboard leaves the app its whole window (the insets end at the bottom),
     * so the strip, placed above the insets, was off screen. Find where the keyboard is drawn and
     * put the strip on its top edge, as wide as it. False when the keyboard is docked.
     */
    private static boolean placeFloating(InputMethodService.Insets insets, int[] loc, int keyboardTop) {
        Context ctx = wrapper.getContext();
        // Floating, Gboard gives the app its whole window and lets touches through everywhere
        // but on the keyboard: its touchable region is where the keyboard is drawn (the views
        // keep their docked places). Leave out what the strip added to it last time.
        boolean open = keyboardTop >= loc[1] + wrapper.getHeight() - 2
            && insets.touchableInsets == InputMethodService.Insets.TOUCHABLE_INSETS_REGION
            && gboardView != null && gboardView.getVisibility() == View.VISIBLE;
        Rect kb = null;
        if (open) {
            Region r = new Region(insets.touchableRegion);
            if (lastStripArea != null) r.op(lastStripArea, Region.Op.DIFFERENCE);
            if (!r.isEmpty()) kb = r.getBounds();
        }
        boolean floating = kb != null && kb.width() > dp(ctx, 100) && kb.height() > dp(ctx, 100);
        // Not found here: the keys may float in a window of their own (placed from there).
        // Gboard's views move to the floating place after this, sometimes in another window:
        // watch every window of the process (this one too) as it draws, and place from there.
        boolean atBottom = keyboardTop >= loc[1] + wrapper.getHeight() - 2;
        watchRoots(atBottom && !floating);
        if (atBottom && !floating) {
            if (floatHost == wrapper.getRootView() && !floatArea.isEmpty()
                    && strip.getVisibility() == View.VISIBLE) {
                if (insets.touchableInsets == InputMethodService.Insets.TOUCHABLE_INSETS_REGION) {
                    insets.touchableRegion.op(floatArea, Region.Op.UNION);
                }
            }
            return true;
        }
        String t = "strip float=" + floating + " kb=" + kb + " insetTop=" + keyboardTop + " wrapper="
            + loc[0] + "," + loc[1] + "+" + wrapper.getWidth() + "x" + wrapper.getHeight()
            + " touch=" + insets.touchableInsets;
        if (!t.equals(lastFloatTrace)) {
            lastFloatTrace = t;
            MozkeyBridge.trace(t);
        }
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) strip.getLayoutParams();
        if (!floating) {
            lastStripArea = null;
            if (floatingWidth != 0) {  // docked again
                floatingWidth = 0;
                lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                strip.setLayoutParams(lp);
                strip.setTranslationX(0);
                main.post(SegmentStrip::render);
            }
            return false;
        }
        if (floatingWidth != kb.width()) {
            floatingWidth = kb.width();
            lp.width = kb.width();
            lp.gravity = Gravity.TOP | Gravity.START;
            strip.setLayoutParams(lp);
            main.post(SegmentStrip::render);
        }
        strip.setTranslationX(kb.left - loc[0]);
        if (kb.top - loc[1] != keyboardTopInView) {
            keyboardTopInView = kb.top - loc[1];
            scheduleSample(0);
        }
        if (headerHeight != 0) {  // the strip stays above the floating keyboard's own rows
            headerHeight = 0;
            main.post(SegmentStrip::render);
        }
        int top = kb.top - stripHeight;
        if (top < loc[1]) top = kb.bottom;  // no room above: under the keyboard
        highTop = lowTop = top - loc[1];
        bandOn = false;
        applyRaise();
        Rect area = new Rect(kb.left, top, kb.right, top + stripHeight);
        lastStripArea = new Rect(area);
        if (insets.touchableInsets == InputMethodService.Insets.TOUCHABLE_INSETS_REGION) {
            insets.touchableRegion.op(area, Region.Op.UNION);
        } else {
            insets.touchableRegion.set(kb);
            insets.touchableRegion.op(area, Region.Op.UNION);
            insets.touchableInsets = InputMethodService.Insets.TOUCHABLE_INSETS_REGION;
        }
        return true;
    }

    // ---- floating keyboard in a window of its own
    // Floating, Gboard hides the IME window's keyboard and draws the keys in another
    // full-screen window of this process. The strip moves into that window, above the keys.

    private static final java.util.Map<View, android.view.ViewTreeObserver.OnPreDrawListener> watched =
        new java.util.HashMap<>();
    private static View floatHost;  // the window the strip was moved into, or null
    private static final Rect floatSeen = new Rect();
    private static final java.util.Map<View, String> lastRows = new java.util.HashMap<>();
    private static String lastWindowsTrace = "";

    @SuppressWarnings("unchecked")
    private static List<View> processRoots() {
        try {
            Class<?> g = Class.forName("android.view.WindowManagerGlobal");
            Object wmg = g.getMethod("getInstance").invoke(null);
            java.lang.reflect.Field f = g.getDeclaredField("mViews");
            f.setAccessible(true);
            Object lock = null;
            try {
                java.lang.reflect.Field lf = g.getDeclaredField("mLock");
                lf.setAccessible(true);
                lock = lf.get(wmg);
            } catch (Throwable ignored) {}
            if (lock != null) {
                synchronized (lock) { return new ArrayList<>((List<View>) f.get(wmg)); }
            }
            return new ArrayList<>((List<View>) f.get(wmg));
        } catch (Throwable t) {
            MozkeyBridge.trace("strip windows failed " + t);
            return new ArrayList<>();
        }
    }

    /** Watches this process's other windows for the floating keys (on = the keyboard floats). */
    private static void watchRoots(boolean on) {
        View own = wrapper != null ? wrapper.getRootView() : null;
        List<View> roots = on ? processRoots() : new ArrayList<>();
        StringBuilder b = new StringBuilder("strip windows");
        int[] p = new int[2];
        java.util.Set<View> keep = new java.util.HashSet<>();
        for (View r : roots) {
            if (r == null) continue;
            r.getLocationOnScreen(p);
            b.append(" | ").append(r.getClass().getSimpleName()).append(" vis=").append(r.getVisibility())
                .append(" scr=").append(p[0]).append(',').append(p[1]).append(' ')
                .append(r.getWidth()).append('x').append(r.getHeight()).append(r == own ? "(own)" : "");
            if (!(r instanceof ViewGroup)) continue;
            keep.add(r);
            if (!watched.containsKey(r)) {
                final View root = r;
                android.view.ViewTreeObserver.OnPreDrawListener l = () -> {
                    onRootDraw(root);
                    return true;
                };
                watched.put(r, l);
                r.getViewTreeObserver().addOnPreDrawListener(l);
                onRootDraw(r);
            }
        }
        for (java.util.Iterator<java.util.Map.Entry<View, android.view.ViewTreeObserver.OnPreDrawListener>> it =
                 watched.entrySet().iterator(); it.hasNext(); ) {
            java.util.Map.Entry<View, android.view.ViewTreeObserver.OnPreDrawListener> e = it.next();
            if (keep.contains(e.getKey())) continue;
            try { e.getKey().getViewTreeObserver().removeOnPreDrawListener(e.getValue()); } catch (Throwable ignored) {}
            it.remove();
        }
        if (on) {
            String t = b.toString();
            if (!t.equals(lastWindowsTrace)) {
                lastWindowsTrace = t;
                MozkeyBridge.trace(t);
            }
        } else {
            restoreStrip();
        }
    }

    private static void onRootDraw(View root) {
        try {
            if (watched.isEmpty() || strip == null) return;
            Rect k = rootKeyboardOnScreen(root);
            String kt = String.valueOf(k);
            if (!kt.equals(lastRows.get(root))) {
                lastRows.put(root, kt);
                MozkeyBridge.trace("strip float rows " + root.getClass().getSimpleName()
                    + (root == wrapper.getRootView() ? "(own)" : "") + " k=" + kt);
            }
            // Full width: still the docked layout (before Gboard moves the keys), not floating.
            if (k == null || k.width() >= wrapper.getWidth() - 2) return;
            // Placed again when the keys move, or when the strip's height changes (lines).
            if (root == floatHost && k.equals(floatSeen) && stripHeight == placedHeight) return;
            floatSeen.set(k);
            placedHeight = stripHeight;
            placeIn((ViewGroup) root, k);
        } catch (Throwable t) {
            MozkeyBridge.trace("strip float place failed " + t);
        }
    }

    /** Puts the strip into floating window [host], above the keys at [kb] (screen). */
    private static void placeIn(ViewGroup host, Rect kb) {
        if (host == wrapper.getRootView()) {
            // The keys float inside the IME window: the strip stays in the wrapper, moved over
            // them, and the insets (fixInsets) make it touchable.
            restoreStrip();
            floatHost = host;
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) strip.getLayoutParams();
            if (lp.width != kb.width()) {
                lp.width = kb.width();
                lp.gravity = Gravity.TOP | Gravity.START;
                strip.setLayoutParams(lp);
            }
            if (floatingWidth != kb.width()) {
                floatingWidth = kb.width();
                main.post(SegmentStrip::render);
            }
            int[] w = new int[2];
            wrapper.getLocationOnScreen(w);
            int[] inWin = new int[2];
            wrapper.getLocationInWindow(inWin);
            int left = kb.left - w[0];
            int gap = dp(strip.getContext(), FLOAT_GAP_DP);
            int top = kb.top - stripHeight - gap - w[1];
            if (top < 0) top = kb.bottom + gap - w[1];
            if (kb.top - w[1] != keyboardTopInView || left != sampleX0) {
                keyboardTopInView = kb.top - w[1];
                sampleX0 = left;
                sampleX1 = left + kb.width();
                scheduleSample(0);
            }
            strip.setTranslationX(left);
            headerHeight = 0;
            highTop = lowTop = top;
            bandOn = false;
            applyRaise();
            floatArea.set(left + inWin[0], top + inWin[1], left + inWin[0] + kb.width(), top + inWin[1] + stripHeight);
            wrapper.requestLayout();  // new insets with the strip touchable
            return;
        }
        if (strip.getParent() != host) {
            ViewParent old = strip.getParent();
            if (old instanceof ViewGroup) ((ViewGroup) old).removeView(strip);
            host.addView(strip, new FrameLayout.LayoutParams(kb.width(), stripHeight, Gravity.TOP | Gravity.START));
            floatHost = host;
            MozkeyBridge.trace("strip moved into floating window kb=" + kb);
        } else if (strip.getLayoutParams().width != kb.width()) {
            strip.getLayoutParams().width = kb.width();
            strip.requestLayout();
        }
        if (floatingWidth != kb.width()) {
            floatingWidth = kb.width();
            main.post(SegmentStrip::render);
        }
        int[] p = new int[2];
        host.getLocationOnScreen(p);
        strip.setTranslationX(kb.left - p[0]);
        int top = kb.top - stripHeight - p[1];
        if (top < 0) top = kb.bottom - p[1];
        headerHeight = 0;
        highTop = lowTop = top;
        bandOn = false;
        applyRaise();
    }

    private static final Rect floatArea = new Rect();   // the strip over keys floating in the IME window
    private static final float FLOAT_RADIUS_DP = 18;     // Gboard's floating keyboard corners (measured)
    private static final float FLOAT_GAP_DP = 6;
    private static int sampleX0 = -1, sampleX1 = -1;
    private static int placedHeight = -1;  // the strip's height when last placed over floating keys     // the floating keyboard's columns in the view

    /** Back into the IME window (docked again). */
    private static void restoreStrip() {
        if (strip == null || wrapper == null) return;
        if (strip.getParent() == wrapper) {
            if (floatHost != null && floatHost == wrapper.getRootView() && !watched.containsKey(floatHost)) {
                // Docked again after floating inside the IME window.
                floatHost = null;
                floatArea.setEmpty();
                floatSeen.setEmpty();
                sampleX0 = sampleX1 = -1;
                keyboardTopInView = -1;  // docked insets set it again and sample the colors
                FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) strip.getLayoutParams();
                lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                strip.setLayoutParams(lp);
                strip.setTranslationX(0);
                floatingWidth = 0;
                main.post(SegmentStrip::render);
            }
            return;
        }
        ViewParent old = strip.getParent();
        if (old instanceof ViewGroup) ((ViewGroup) old).removeView(strip);
        wrapper.addView(strip, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, stripHeight, Gravity.TOP));
        strip.setTranslationX(0);
        floatHost = null;
        floatSeen.setEmpty();
        floatingWidth = 0;
        main.post(SegmentStrip::render);
        MozkeyBridge.trace("strip back in IME window");
    }

    /** Where the keyboard rows inside [root] are on screen, or null if it shows none. */
    private static Rect rootKeyboardOnScreen(View root) {
        if (root == null || !root.isAttachedToWindow() || root.getVisibility() != View.VISIBLE) return null;
        Rect rows = null;
        java.util.ArrayDeque<View> todo = new java.util.ArrayDeque<>();
        todo.add(root);
        int[] p = new int[2];
        while (!todo.isEmpty()) {
            View v = todo.poll();
            if (v == strip || v == band) continue;
            if (v.getVisibility() != View.VISIBLE || v.getWidth() <= 0 || v.getHeight() <= 0) continue;
            String name = v.getClass().getSimpleName();
            if (name.equals("KeyboardViewHolder") || name.equals("SoftKeyboardView")
                    || name.equals("KeyboardHolder")) {
                v.getLocationOnScreen(p);
                Rect r = new Rect(p[0], p[1], p[0] + v.getWidth(), p[1] + v.getHeight());
                if (rows == null) rows = r; else rows.union(r);
                continue;
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++) todo.add(g.getChildAt(i));
            }
        }
        return rows;
    }

    /**
     * Gboard's header row (candidates, or the toolbar in the same slot): the tallest
     * full-width view that starts at the keyboard's top and is header-sized.
     */
    private static int findHeaderHeight(int keyboardTop) {
        if (gboardView == null) return 0;
        Context ctx = gboardView.getContext();
        int min = dp(ctx, 32), max = dp(ctx, 72), width = gboardView.getWidth();
        int best = 0;
        // Some editors (X, notes apps) get an extra row (emoji suggestions...) over the
        // candidates: then the header ends where the keys start, below both.
        int bodyTop = Integer.MAX_VALUE, bodyMin = dp(ctx, 120), slack = dp(ctx, 16), far = dp(ctx, 160);
        StringBuilder why = new StringBuilder();
        java.util.ArrayDeque<View> todo = new java.util.ArrayDeque<>();
        todo.add(gboardView);
        int[] loc = new int[2];
        while (!todo.isEmpty()) {
            View v = todo.poll();
            if (v.getVisibility() != View.VISIBLE) continue;
            v.getLocationInWindow(loc);
            int h = v.getHeight();
            boolean wide = v.getWidth() >= width * 9 / 10;
            if (wide && Math.abs(loc[1] - keyboardTop) <= 2 && h >= min && h <= max) {
                best = Math.max(best, h);
            }
            int rel = loc[1] - keyboardTop;
            if (wide && h >= bodyMin && rel > slack && rel <= far) bodyTop = Math.min(bodyTop, rel);
            if (wide && rel >= -2 && rel <= far && h > 0 && why.length() < 1500) {
                why.append(' ').append(v.getClass().getSimpleName()).append('@').append(rel).append('+').append(h);
            }
            if (v instanceof ViewGroup && loc[1] <= keyboardTop + far) {
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++) todo.add(g.getChildAt(i));
            }
        }
        int result = bodyTop != Integer.MAX_VALUE && bodyTop > best ? bodyTop : best;
        if (result != headerHeight) MozkeyBridge.trace("strip views" + why + " body=" + bodyTop + " row=" + best);
        // Two rows over the keys (Gboard's emoji row over the candidates): the strip lies on
        // the candidate row only, and the emoji row stays in view (Gboard's setting).
        boolean twoRows = bodyTop != Integer.MAX_VALUE && bodyTop - best >= min && bodyTop - best <= max;
        coverHeight = twoRows ? bodyTop - best : result;
        return result;
    }

    private static void applyRaise() {
        if (strip == null || lowTop < 0) return;
        strip.setTranslationY(lowTop + (highTop - lowTop) * raise);
        // Over floating keys the strip is a card of its own: shown only with something in it.
        boolean show = tempAscii || !segments.isEmpty() || glidePreview != null
            || (floatingWidth == 0 && (!hideCandidates || headerHeight == 0));
        int vis = show ? View.VISIBLE : View.INVISIBLE;
        if (strip.getVisibility() != vis) {
            strip.setVisibility(vis);
            if (floatingWidth > 0 && wrapper != null) wrapper.requestLayout();  // touchable or not
        }
        if (band != null) {
            // Only a gap above the header row needs filling; below the keyboard's top is
            // Gboard's own emoji row, which stays visible.
            boolean b = bandOn && !bandBelow;
            band.setVisibility(b ? View.VISIBLE : View.GONE);
        }
    }

    /** Raise the strip off Gboard's candidate row (a segment is picked) or lower it over it. */
    private static void setRaised(boolean up) {
        if (!hideCandidates || headerHeight == 0) up = true;
        if (up == raised) return;
        raised = up;
        if (raiseAnim != null) raiseAnim.cancel();
        // Material 3 Expressive motion: a fast spatial spring (bouncy) to show, no bounce to hide.
        Spring spring = up ? new Spring(0.6f, 800f) : new Spring(1f, 800f);
        raiseAnim = android.animation.ValueAnimator.ofFloat(raise, up ? 1f : 0f);
        raiseAnim.setDuration(spring.durationMs());
        raiseAnim.setInterpolator(spring);
        raiseAnim.addUpdateListener(a -> {
            raise = (float) a.getAnimatedValue();
            applyRaise();
        });
        raiseAnim.start();
        if (wrapper != null) wrapper.requestLayout();  // touchable area follows the strip
    }

    /** A damped spring (damping ratio, stiffness) from 0 to 1, as a time interpolator. */
    static final class Spring implements android.animation.TimeInterpolator {
        private final double z, w, seconds;

        Spring(float damping, float stiffness) {
            z = damping;
            w = Math.sqrt(stiffness);
            seconds = Math.log(500) / (z * w);  // until within 0.2% of rest
        }

        long durationMs() {
            return Math.round(seconds * 1000);
        }

        @Override
        public float getInterpolation(float x) {
            if (x >= 1f) return 1f;
            double t = x * seconds;
            if (z < 1) {
                double wd = w * Math.sqrt(1 - z * z);
                return (float) (1 - Math.exp(-z * w * t) * (Math.cos(wd * t) + z * w / wd * Math.sin(wd * t)));
            }
            return (float) (1 - (1 + w * t) * Math.exp(-w * t));
        }
    }

    /** Gboard changed the sentence (any thread). */
    static void onSentenceChanged() {
        main.post(SegmentStrip::refresh);
    }

    /** The sentence was committed or abandoned (any thread). */
    static void onSentenceClosed() {
        scheduleSample(400);  // between sentences: catches a theme change for the next one
        main.post(() -> {
            if (!segments.isEmpty()) {
                StringBuilder r = new StringBuilder(), v = new StringBuilder();
                for (String[] s : segments) {
                    v.append(s[0]);
                    r.append(s[1]);
                }
                GlideLog.sentence(r.toString(), v.toString());
            }
            generation++;
            segments.clear();
            analyzedReadings = null;
            chosen.clear();
            merged.clear();
            lastFocused = -1;
            tempAscii = false;
            render();
        });
    }

    // ------------------------------------------------------------------ logic

    private static void refresh() {
        int gen = ++generation;
        List<String[]> now = parseSegments(MozkeyBridge.segments());
        tempAscii = MozkeyBridge.temporaryAscii();
        if (readingsOf(now).equals(readingsOf(segments))) {
            for (int i = 0; i < now.size(); i++) {
                if (!now.get(i)[0].equals(segments.get(i)[0])) chosen.add(i);
            }
        } else {
            chosen.clear();
        }
        segments.clear();
        segments.addAll(now);
        render();
        scheduleCallback();
        main.removeCallbacksAndMessages(ANALYZE_TOKEN);
        main.postAtTime(() -> analyze(gen), ANALYZE_TOKEN, SystemClock.uptimeMillis() + ANALYZE_DELAY_MS);
    }

    /**
     * The engine asked for a command after a delay (zenz live correction polls for its result).
     * After the delay, a cursor move is poked into Gboard; the bridge runs the command on it,
     * so Gboard shows the engine's answer.
     */
    private static void scheduleCallback() {
        int delay = MozkeyBridge.takeCallbackDelay();
        if (delay < 0) return;
        long now = SystemClock.uptimeMillis();
        long due = now + Math.max(0, delay);
        // Live conversion delay counts from the first key not converted yet, not from the last
        // one: a key typed while a callback is waiting does not push it back. The bridge runs
        // the engine's latest request, so what was typed since is converted too.
        if (callbackDue > now && callbackDue <= due) return;
        callbackDue = due;
        main.removeCallbacksAndMessages(CALLBACK_TOKEN);
        main.postAtTime(() -> {
            callbackDue = 0;
            if (service == null) return;
            // Zenz corrects a sentence typed to its end: not while the cursor is inside it
            // (a poke there would also move the cursor the user just put there).
            boolean inside = MozkeyBridge.cursorInside();
            MozkeyBridge.trace("callback due delay=" + delay + " inside=" + inside
                + " displayCursor=" + MozkeyBridge.displayCursor());
            if (inside) return;
            MozkeyBridge.requestCallback(true);
            if (!SoftCommit.pokeEnd(service)) {
                MozkeyBridge.trace("callback poke failed");
                MozkeyBridge.requestCallback(false);
                return;
            }
            // The answer may change nothing on screen (no refresh): look for the next request.
            main.postAtTime(SegmentStrip::scheduleCallback, CALLBACK_TOKEN, SystemClock.uptimeMillis() + 80);
        }, CALLBACK_TOKEN, due);
    }

    private static long callbackDue;  // when the waiting engine callback runs (0: none)

    private static void analyze(int gen) {
        if (segments.isEmpty()) return;
        String readings = readingsOf(segments);
        if (readings.equals(analyzedReadings)) return;
        worker.execute(() -> {
            String result = MozkeyBridge.analyze();
            main.post(() -> {
                if (gen != generation) return;
                List<Integer> g = new ArrayList<>();
                List<String[]> segs = new ArrayList<>();
                for (String line : result.split("\n")) {
                    if (line.isEmpty()) continue;
                    String[] f = line.split("\t", -1);
                    if (f.length < 3) continue;
                    segs.add(new String[] {f[0], f[1], "0"});
                    int gap;
                    try { gap = Integer.parseInt(f[2]); } catch (NumberFormatException e) { gap = Integer.MAX_VALUE; }
                    g.add(gap);
                }
                // When the sentence is not analyzable, remember it anyway: no retry for it.
                analyzedReadings = readings;
                gaps = !segs.isEmpty() && readingsOf(segs).equals(readings) ? g : new ArrayList<>();
                render();
            });
        });
    }

    private static boolean analyzed() {
        return analyzedReadings != null && analyzedReadings.equals(readingsOf(segments))
            && gaps.size() == segments.size();
    }

    private static boolean isLow(int i) {
        return analyzed() && !chosen.contains(i) && gaps.get(i) < LOW_GAP;
    }

    private static int lastTapIndex = -1;
    private static long lastTapAt;
    private static final long DOUBLE_TAP_MS = 350;

    /**
     * Focus segment [i] in Gboard, which then lists its candidates in its own bar. A second tap
     * on the same segment soon after puts the cursor at its end instead.
     */
    private static void onSegmentTapped(int i) {
        if (service == null || i < 0 || i >= segments.size()) return;
        int offset = 0;
        for (int k = 0; k < i; k++) offset += segments.get(k)[0].length();
        long now = android.os.SystemClock.uptimeMillis();
        boolean twice = i == lastTapIndex && now - lastTapAt < DOUBLE_TAP_MS;
        MozkeyBridge.trace("strip tap segment " + i + (twice ? " (twice)" : "") + " offset " + offset);
        lastTapIndex = twice ? -1 : i;
        lastTapAt = now;
        if (twice) {
            MozkeyBridge.requestFocus(-1);
            MozkeyBridge.requestCursorEnd(i);
            if (!SoftCommit.pokeCursor(service, offset)) MozkeyBridge.requestCursorEnd(-1);
            return;
        }
        MozkeyBridge.requestFocus(i);
        if (!SoftCommit.pokeCursor(service, offset)) MozkeyBridge.requestFocus(-1);
    }

    private static int cps(String s) {
        return s.codePointCount(0, s.length());
    }

    /** "+" beside the focused segment [i]: join it with its neighbour on that side. */
    private static void onMergeTapped(int i, boolean left) {
        int a = left ? i - 1 : i;  // the segment that grows
        int b = a + 1;             // the one it takes in
        if (service == null || a < 0 || b >= segments.size()) return;
        String ra = segments.get(a)[1], rb = segments.get(b)[1];
        merged.put(ra + rb, cps(ra));
        resize(a, cps(rb));
    }

    /** "↶" on a merged segment: split it back where the merge joined it. */
    private static void onUnmergeTapped(int i) {
        if (service == null || i < 0 || i >= segments.size()) return;
        String r = segments.get(i)[1];
        Integer first = merged.remove(r);
        if (first == null || first >= cps(r)) return;
        resize(i, first - cps(r));
    }

    private static void resize(int index, int amount) {
        int offset = 0;
        for (int k = 0; k < index; k++) offset += segments.get(k)[0].length();
        MozkeyBridge.requestResize(index, amount);
        if (!SoftCommit.pokeCursor(service, offset)) MozkeyBridge.requestResize(-1, 0);
    }

    /** "あ": leave Shift-English and go on with the same sentence in Japanese. */
    private static void onKanaTapped() {
        if (service == null) return;
        MozkeyBridge.trace("strip tap kana");
        MozkeyBridge.requestHiragana(true);
        if (!SoftCommit.pokeCursor(service, 0)) {
            MozkeyBridge.requestHiragana(false);
            return;
        }
        main.post(SegmentStrip::refresh);
    }

    /** "✓": fix the sentence as it is, without a new line. */
    private static void onCommitTapped() {
        if (service == null) return;
        MozkeyBridge.trace("strip tap commit");
        MozkeyBridge.requestSubmit(true);
        if (!SoftCommit.pokeCursor(service, 0)) MozkeyBridge.requestSubmit(false);
    }

    private static List<String[]> parseSegments(String s) {
        List<String[]> out = new ArrayList<>();
        for (String line : s.split("\n")) {
            if (line.isEmpty()) continue;
            String[] f = line.split("\t", -1);
            if (f.length >= 2) out.add(new String[] {f[0], f[1], f.length >= 3 ? f[2] : "0"});
        }
        return out;
    }

    /** The open sentence's reading, as the strip last showed it (main thread). */
    static String currentReading() {
        StringBuilder b = new StringBuilder();
        for (String[] s : segments) b.append(s[1]);
        return b.toString();
    }

    private static String readingsOf(List<String[]> segs) {
        StringBuilder b = new StringBuilder();
        for (String[] s : segs) b.append(s[1]).append('|');
        return b.toString();
    }

    // ------------------------------------------------------------------ views

    private static boolean dark(Context ctx) {
        return (ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
            == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Context ctx, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, ctx.getResources().getDisplayMetrics()));
    }

    // ------------------------------------------------------------------ colors

    /** Reads the keyboard's colors again after [delayMs], off the typing path. */
    private static void scheduleSample(long delayMs) {
        main.removeCallbacksAndMessages(SAMPLE_TOKEN);
        main.postAtTime(() -> {
            int[] c = sampleKeyboard();
            if (c == null) return;
            boolean changed = keyboardColors == null || c[0] != keyboardColors[0] || c[1] != keyboardColors[1];
            keyboardColors = c;
            if (changed) {
                MozkeyBridge.trace(String.format("strip colors bg=%08x key=%08x", c[0], c[1]));
                render();
            }
        }, SAMPLE_TOKEN, SystemClock.uptimeMillis() + delayMs);
    }

    /**
     * The keyboard's colors, read off a quarter-size drawing of Gboard's view: the background
     * is the commonest color of the header row (the strip lies over it), the key color the
     * commonest other color below it. Works for any theme, Material You and pictures included.
     */
    private static int[] sampleKeyboard() {
        // Floating: the keys may lie outside Gboard's view; draw the whole window (it starts
        // where the wrapper does).
        View v = sampleX0 >= 0 && floatHost != null ? floatHost : gboardView;
        if (v == null || keyboardTopInView < 0 || !v.isAttachedToWindow()) return null;
        int w = v.getWidth(), h = v.getHeight();
        if (w <= 0 || h <= keyboardTopInView) return null;
        final float s = 0.25f;
        int bw = Math.max(1, Math.round(w * s)), bh = Math.max(1, Math.round(h * s));
        Bitmap b = null;
        try {
            b = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(b);
            c.scale(s, s);
            v.draw(c);
            Context ctx = v.getContext();
            int top = Math.round(keyboardTopInView * s);
            int header = Math.round((headerHeight > 0 ? Math.min(headerHeight, dp(ctx, 72)) : dp(ctx, 44)) * s);
            int x0 = sampleX0 >= 0 ? Math.round(sampleX0 * s) : 0;
            int x1 = sampleX0 >= 0 ? Math.min(bw, Math.round(sampleX1 * s)) : bw;
            int bottom = sampleX0 >= 0 ? Math.min(bh, top + Math.round(dp(ctx, 260) * s)) : bh;
            int bg = commonest(b, top + 1, Math.min(bh, top + header - 1), 0, false, x0, x1);
            if (bg == 0) return null;
            int key = commonest(b, Math.min(bh, top + header + 1), bottom, bg, true, x0, x1);
            return new int[] {bg, key};
        } catch (Throwable t) {
            Log.w(TAG, "keyboard colors", t);
            return null;
        } finally {
            if (b != null) b.recycle();
        }
    }

    /** The commonest opaque color in rows [y0, y1); [exclude]: skip colors close to [other]. */
    private static int commonest(Bitmap b, int y0, int y1, int other, boolean exclude, int x0, int x1) {
        java.util.HashMap<Integer, int[]> count = new java.util.HashMap<>();
        int best = 0, bestN = 0;
        for (int y = Math.max(0, y0); y < y1; y++) {
            for (int x = Math.max(0, x0); x < Math.min(x1, b.getWidth()); x += 2) {
                int p = b.getPixel(x, y);
                if ((p >>> 24) < 0xF0) continue;
                if (exclude && distance(p, other) < 20) continue;
                int[] n = count.computeIfAbsent(p & 0xFFF8F8F8, k -> new int[1]);
                if (++n[0] > bestN) {
                    bestN = n[0];
                    best = p | 0xFF000000;
                }
            }
        }
        return best;
    }

    private static int distance(int a, int b) {
        return Math.abs(((a >> 16) & 0xFF) - ((b >> 16) & 0xFF)) + Math.abs(((a >> 8) & 0xFF) - ((b >> 8) & 0xFF))
            + Math.abs((a & 0xFF) - (b & 0xFF));
    }

    private static double luminance(int c) {
        return (0.2126 * ((c >> 16) & 0xFF) + 0.7152 * ((c >> 8) & 0xFF) + 0.0722 * (c & 0xFF)) / 255.0;
    }

    /** [a] moved toward [b] by [t] (0..1). */
    private static int mix(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = Math.round(((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = Math.round((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    /** The Science themes' own accents (background, key -> accent), as designed. */
    private static final int[][] THEME_ACCENTS = {
        {0xFF1C3177, 0xFF2E4488, 0xFFF7BB25},  // Science
        {0xFFF2F4F9, 0xFFFFFFFF, 0xFF1C3177},  // Science Light
        {0xFFFFFFFF, 0xFFE9EDF6, 0xFFF2A900},  // Science Paper
        {0xFF0D1838, 0xFF1B2A57, 0xFF7F96C2},  // Science Midnight
        {0xFF070B18, 0xFF151D36, 0xFFF7BB25},  // Science Ink
    };

    /** For the glide's drawing: the strip's palette, Gboard's top in the wrapper, its header row. */
    static int[] colors(Context ctx) {
        return palette(ctx);
    }

    static int mixColor(int a, int b, float t) {
        return mix(a, b, t);
    }

    static int keyboardTop() {
        return floatingWidth != 0 || floatHost != null ? -1 : keyboardTopInView;
    }

    static int header() {
        return headerHeight;
    }

    /** The strip's colors: {background, chip, text, unsure chip, unsure text, accent}. */
    private static int[] palette(Context ctx) {
        int[] k = keyboardColors;
        if (k == null) {  // not read yet: neutral colors for the system theme
            return dark(ctx)
                ? new int[] {0xFF1B1C21, 0xFF2D2F36, 0xFFE3E3E8, 0xFF5C4718, 0xFFFFD98A, 0xFFA8C7FA}
                : new int[] {0xFFEEF0F4, 0xFFFFFFFF, 0xFF1F1F23, 0xFFFFE3A3, 0xFF5A4100, 0xFF0B57D0};
        }
        int bg = k[0];
        boolean dk = luminance(bg) < 0.5;
        // Keys the same as the background (borderless themes): chips a step off it.
        int chip = k[1] != 0 && distance(k[1], bg) >= 12 ? k[1] : mix(bg, dk ? 0xFFFFFFFF : 0xFF000000, dk ? 0.10f : 0.06f);
        int text = dk ? mix(0xFFFFFFFF, bg, 0.06f) : mix(0xFF000000, bg, 0.12f);
        int accent = 0;
        for (int[] t : THEME_ACCENTS) {
            if (distance(t[0], bg) < 12 && distance(t[1], chip) < 12) accent = t[2];
        }
        if (accent == 0) {
            float[] hsl = new float[3];
            rgbToHsl(bg, hsl);
            accent = hsl[1] >= 0.12f
                ? hslToColor(hsl[0], dk ? 0.70f : 0.75f, dk ? 0.78f : 0.38f)
                : (dk ? 0xFFA8C7FA : 0xFF0B57D0);
        }
        int lowBg = dk ? mix(chip, 0xFFF7BB25, 0.32f) : mix(chip, 0xFFFFC94D, 0.45f);
        int lowText = dk ? 0xFFFFDC8F : 0xFF5A4100;
        return new int[] {bg, chip, text, lowBg, lowText, accent};
    }

    private static void rgbToHsl(int c, float[] out) {
        float r = ((c >> 16) & 0xFF) / 255f, g = ((c >> 8) & 0xFF) / 255f, b = (c & 0xFF) / 255f;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b)), d = max - min;
        float l = (max + min) / 2f, h, s;
        if (d == 0) {
            h = s = 0f;
        } else {
            if (max == r) h = ((g - b) / d) % 6f;
            else if (max == g) h = (b - r) / d + 2f;
            else h = (r - g) / d + 4f;
            s = d / (1f - Math.abs(2f * l - 1f));
        }
        h = (h * 60f) % 360f;
        if (h < 0) h += 360f;
        out[0] = h;
        out[1] = Math.max(0f, Math.min(1f, s));
        out[2] = l;
    }

    private static int hslToColor(float h, float s, float l) {
        float c = (1f - Math.abs(2 * l - 1f)) * s, m = l - 0.5f * c, x = c * (1f - Math.abs((h / 60f % 2f) - 1f));
        int hi = (int) h / 60;
        float r, g, b;
        switch (hi) {
            case 0: r = c; g = x; b = 0; break;
            case 1: r = x; g = c; b = 0; break;
            case 2: r = 0; g = c; b = x; break;
            case 3: r = 0; g = x; b = c; break;
            case 4: r = x; g = 0; b = c; break;
            default: r = c; g = 0; b = x; break;
        }
        return 0xFF000000 | (Math.round((r + m) * 255) << 16) | (Math.round((g + m) * 255) << 8) | Math.round((b + m) * 255);
    }

    // ------------------------------------------------------------------ build

    private static void build(Context ctx) {
        stripHeight = dp(ctx, 56);  // room for ruby above the segments
        chipHeight = dp(ctx, 48);
        loadSettings(ctx);
        raised = !hideCandidates;
        raise = raised ? 1f : 0f;
        wrapper = new Glide.Frame(ctx);
        band = new View(ctx);
        band.setVisibility(View.GONE);
        wrapper.setClipChildren(false);
        strip = new LinearLayout(ctx);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setGravity(Gravity.CENTER_VERTICAL);
        strip.setPadding(dp(ctx, 6), 0, dp(ctx, 6), 0);
        strip.setVisibility(View.INVISIBLE);
        segScroll = new HorizontalScrollView(ctx);
        segScroll.setHorizontalScrollBarEnabled(false);
        segRow = new LinearLayout(ctx);
        segRow.setGravity(Gravity.CENTER_VERTICAL);
        // As tall as the strip, so the chips sit in its middle (equal space above and below).
        segScroll.addView(segRow, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.MATCH_PARENT));
        strip.addView(segScroll, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        flowScroll = new android.widget.ScrollView(ctx);
        flowScroll.setVerticalScrollBarEnabled(false);
        flow = new FlowRow(ctx, dp(ctx, 4));
        flowScroll.setPadding(0, dp(ctx, 4), 0, dp(ctx, 4));
        flowScroll.setClipToPadding(false);
        flowScroll.addView(flow);
        strip.addView(flowScroll, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        kanaButton = new TextView(ctx);
        kanaButton.setOnClickListener(x -> {
            if (tempAscii) onKanaTapped();
            else onCommitTapped();
        });
        strip.addView(kanaButton);
        render();
    }

    /** Reads the strip's settings (see {@link Settings}). */
    private static void loadSettings(Context ctx) {
        hideCandidates = Settings.bool(ctx, Settings.STRIP_HIDE_CANDIDATES, true);
        autoShowUserDict = Settings.bool(ctx, Settings.STRIP_AUTO_SHOW_USER_DICT, true);
        maxLines = Math.max(1, Math.min(4, Settings.integer(ctx, Settings.STRIP_MAX_LINES, 1)));
    }

    /** A setting changed (any thread): the strip follows at once. */
    static void onSettingsChanged() {
        main.post(() -> {
            if (strip == null) return;
            loadSettings(strip.getContext());
            if (!hideCandidates) setRaised(true);
            render();
            if (wrapper != null) wrapper.requestLayout();
        });
    }

    /**
     * Several lines when the sentence needs them, up to the setting; one line when it fits.
     * Lines beyond that scroll, keeping the picked segment (or the end, where typing goes) in view.
     */
    private static void fitLines(Context ctx, boolean multi, int focused) {
        int want = 1;
        if (multi && wrapper != null && wrapper.getWidth() > 0) {
            int avail = (floatingWidth > 0 ? floatingWidth : wrapper.getWidth()) - strip.getPaddingLeft() - strip.getPaddingRight() - dp(ctx, 48 + 6);
            want = Math.min(maxLines, flow.countLines(avail));
        }
        int margin = maxLines == 1 && chipHeight < dp(ctx, 48) ? dp(ctx, 4) : dp(ctx, 8);
        int height = margin + want * chipHeight + (want - 1) * dp(ctx, 4);
        if (want != lines || height != stripHeight) {
            lines = want;
            stripHeight = height;
            strip.getLayoutParams().height = height;
            strip.requestLayout();
            if (wrapper != null) wrapper.requestLayout();  // insets follow the new height
        }
        if (multi) {
            final int target = focused >= 0 ? focused : flow.getChildCount() - 1;
            flowScroll.post(() -> {
                if (target < 0 || target >= flow.getChildCount()) return;
                View c = flow.getChildAt(target);
                int y = c.getTop() - (flowScroll.getHeight() - c.getHeight()) / 2;
                flowScroll.smoothScrollTo(0, Math.max(0, y));
            });
        }
    }

    /** Chips in rows: a row wraps when the next chip would not fit. */
    static final class FlowRow extends ViewGroup {
        private final int gap;

        FlowRow(Context ctx, int gap) {
            super(ctx);
            this.gap = gap;
        }

        /** Lines the current children take in [width]. */
        int countLines(int width) {
            int n = 1, x = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View c = getChildAt(i);
                c.measure(MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                int w = c.getMeasuredWidth();
                if (x > 0 && x + w > width) {
                    n++;
                    x = 0;
                }
                x += w + gap;
            }
            return n;
        }

        @Override
        protected void onMeasure(int wSpec, int hSpec) {
            int width = MeasureSpec.getSize(wSpec);
            int x = 0, y = 0, lineH = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View c = getChildAt(i);
                ViewGroup.LayoutParams lp = c.getLayoutParams();
                c.measure(MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED),
                    lp != null && lp.height > 0 ? MeasureSpec.makeMeasureSpec(lp.height, MeasureSpec.EXACTLY)
                        : MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                if (x > 0 && x + c.getMeasuredWidth() > width) {
                    x = 0;
                    y += lineH + gap;
                    lineH = 0;
                }
                x += c.getMeasuredWidth() + gap;
                lineH = Math.max(lineH, c.getMeasuredHeight());
            }
            setMeasuredDimension(width, y + lineH);
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int width = r - l;
            int x = 0, y = 0, lineH = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View c = getChildAt(i);
                int w = c.getMeasuredWidth(), h = c.getMeasuredHeight();
                if (x > 0 && x + w > width) {
                    x = 0;
                    y += lineH + gap;
                    lineH = 0;
                }
                c.layout(x, y, x + w, y + h);
                x += w + gap;
                lineH = Math.max(lineH, h);
            }
        }
    }

    private static void render() {
        if (strip == null) return;
        Context ctx = strip.getContext();
        if (keyboardColors == null && !segments.isEmpty()) scheduleSample(0);
        int[] pal = palette(ctx);
        int bg = pal[0], chip = pal[1], text = pal[2], lowBg = pal[3], lowText = pal[4], accent = pal[5];
        // One line fits Gboard's header row, 2-4dp above and below: the strip then covers it
        // exactly and leaves no band above the keyboard. 40dp keeps reading and word unclipped.
        int chipH = dp(ctx, 48);
        if (maxLines == 1 && hideCandidates && coverHeight > 0 && coverHeight <= dp(ctx, 72)) {
            chipH = Math.max(dp(ctx, 40), Math.min(dp(ctx, 48), coverHeight - dp(ctx, 4)));
        }
        chipHeight = chipH;
        if (floatingWidth > 0) {
            // Over a floating keyboard: a card of its own, rounded like it.
            GradientDrawable card = new GradientDrawable();
            card.setColor(bg);
            card.setCornerRadius(dp(ctx, FLOAT_RADIUS_DP));
            strip.setBackground(card);
            strip.setClipToOutline(true);
        } else {
            strip.setBackgroundColor(bg);
            strip.setClipToOutline(false);
        }
        if (band != null) band.setBackgroundColor(bg);
        segRow.removeAllViews();
        flow.removeAllViews();
        if (glidePreview != null) {
            renderGlidePreview(ctx, text);
            return;
        }
        boolean multi = maxLines > 1;
        segScroll.setVisibility(multi ? View.GONE : View.VISIBLE);
        flowScroll.setVisibility(multi ? View.VISIBLE : View.GONE);
        ViewGroup row = multi ? flow : segRow;
        int focusedNow = -1;
        for (int i = 0; i < segments.size(); i++) if ("1".equals(segments.get(i)[2])) focusedNow = i;
        boolean flash = focusedNow >= 0 && focusedNow != lastFocused;
        lastFocused = focusedNow;
        boolean userDictHit = autoShowUserDict && UserDictTracker.matches(ctx, segments);
        setRaised(focusedNow >= 0 || userDictHit);
        applyRaise();
        for (int i = 0; i < segments.size(); i++) {
            final int idx = i;
            boolean low = isLow(i);
            boolean focused = i == focusedNow;
            boolean isMerged = merged.containsKey(segments.get(i)[1]);
            // Corner marks in the ruby row: "+" joins with the neighbour, "↶" splits a merge.
            Integer leftMark = null, rightMark = null;
            if (focused && i > 0) leftMark = MARK_PLUS;
            if (isMerged) rightMark = MARK_UNDO;
            else if (focused && i + 1 < segments.size()) rightMark = MARK_PLUS;
            View v = segmentChip(ctx, segments.get(i)[0], segments.get(i)[1],
                low ? lowBg : chip, low ? lowText : text, focused ? accent : 0,
                leftMark, x -> onMergeTapped(idx, true),
                rightMark, isMerged ? x -> onUnmergeTapped(idx) : x -> onMergeTapped(idx, false),
                accent, flash);
            v.setOnClickListener(x -> onSegmentTapped(idx));
            row.addView(v);
        }
        fitLines(ctx, multi, focusedNow);
        if (kanaButton != null) {
            // Shift-English: back to Japanese. Otherwise: fix the sentence (no new line).
            TextView k = chip(ctx, tempAscii ? "\u3042" : "\u2713", accent, bg, 0);
            kanaButton.setText(k.getText());
            kanaButton.setTextColor(bg);
            kanaButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            kanaButton.setGravity(Gravity.CENTER);
            // The chip's padding is for text chips: here it would cut off the glyph's bottom.
            kanaButton.setPadding(0, 0, 0, 0);
            kanaButton.setIncludeFontPadding(false);
            if (tempAscii) {
                kanaButton.setBackground(k.getBackground());
            } else {  // Lucide "check", 20dp, centred in the 48x34dp button
                kanaButton.setText("");
                kanaButton.setBackground(new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[] {
                    k.getBackground(),
                    new android.graphics.drawable.InsetDrawable(new LucideIcon(LucideIcon.CHECK, bg),
                        dp(ctx, 14), dp(ctx, 7), dp(ctx, 14), dp(ctx, 7))}));
            }
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(ctx, 48), dp(ctx, 34));
            lp.setMarginStart(dp(ctx, 6));
            kanaButton.setLayoutParams(lp);
            kanaButton.setVisibility(tempAscii || !segments.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }

    /** While a glide is drawn: the reading a release would type, faint, from the left edge. */
    private static String glidePreview;

    static void glidePreview(String reading) {
        String r = reading == null ? null : reading;
        if (r != null && r.equals(glidePreview)) return;
        glidePreview = r;
        render();
    }

    private static void renderGlidePreview(Context ctx, int text) {
        segScroll.setVisibility(View.VISIBLE);
        flowScroll.setVisibility(View.GONE);
        if (kanaButton != null) kanaButton.setVisibility(View.GONE);
        applyRaise();
        TextView t = new TextView(ctx);
        t.setText(glidePreview.isEmpty() ? "…" : glidePreview);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        t.setTextColor((text & 0xFFFFFF) | 0x8C000000);  // faint: what a release would type
        t.setSingleLine(true);
        t.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        t.setPadding(dp(ctx, 10), 0, dp(ctx, 10), 0);
        segRow.addView(t, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.MATCH_PARENT));
        segScroll.post(() -> segScroll.fullScroll(View.FOCUS_RIGHT));
    }

    private static int fold(int c) {
        return c >= 0x30A1 && c <= 0x30F6 ? c - 0x60 : c;  // katakana -> hiragana
    }

    private static String sub(int[] cps, int from, int to) {
        return new String(cps, from, Math.max(0, to - from));
    }

    private static boolean isKana(int c) {
        int f = fold(c);
        return (f >= 0x3041 && f <= 0x3096) || c == 0x30FC;  // hiragana, katakana, ー
    }

    /**
     * Splits a segment into {base, ruby} parts. Kana in the segment match the reading as they
     * are, so each kanji run gets just its own reading: 良い天気を -> 良(い) い 天気(てんき) を.
     * When the reading cannot be matched that way, the kana at both ends are still kept apart.
     */
    private static List<String[]> rubyParts(String value, String reading) {
        int[] v = value.codePoints().toArray();
        int[] k = reading.codePoints().toArray();
        List<String[]> runs = new ArrayList<>();  // {text, "1" if kana}
        StringBuilder regex = new StringBuilder("^");
        int i = 0;
        while (i < v.length) {
            boolean kana = isKana(v[i]);
            int j = i;
            while (j < v.length && isKana(v[j]) == kana) j++;
            String text = sub(v, i, j);
            runs.add(new String[] {text, kana ? "1" : "0"});
            if (kana) {
                StringBuilder folded = new StringBuilder();
                for (int c : text.codePoints().toArray()) folded.appendCodePoint(fold(c));
                regex.append(java.util.regex.Pattern.quote(folded.toString()));
            } else {
                regex.append("(.+?)");
            }
            i = j;
        }
        regex.append("$");
        StringBuilder foldedReading = new StringBuilder();
        for (int c : k) foldedReading.appendCodePoint(fold(c));
        List<String[]> parts = new ArrayList<>();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(regex.toString())
            .matcher(foldedReading.toString());
        if (m.matches()) {
            int g = 1;
            for (String[] run : runs) {
                if (run[1].equals("1")) {
                    parts.add(new String[] {run[0], ""});
                } else {
                    String r = m.group(g++);
                    parts.add(new String[] {run[0], r.equals(run[0]) ? "" : r});  // iPhone: no ruby
                }
            }
            return parts;
        }
        // Fallback: kana at both ends match the reading; the rest gets the rest of it.
        int n = Math.min(v.length, k.length);
        int p = 0;
        while (p < n && fold(v[p]) == fold(k[p])) p++;
        int q = 0;
        if (!(p == v.length && p == k.length)) {
            while (q < n - p && fold(v[v.length - 1 - q]) == fold(k[k.length - 1 - q])) q++;
        }
        if (p + q >= v.length) {
            parts.add(new String[] {value, ""});
            return parts;
        }
        if (p > 0) parts.add(new String[] {sub(v, 0, p), ""});
        parts.add(new String[] {sub(v, p, v.length - q), sub(k, p, k.length - q)});
        if (q > 0) parts.add(new String[] {sub(v, v.length - q, v.length), ""});
        return parts;
    }

    /**
     * A segment with its reading as ruby over each kanji run. The ruby row is always there, so
     * chips keep their height and the base text does not jump as conversions come and go.
     */
    private static View segmentChip(Context ctx, String value, String reading, int fill, int fg, int stroke,
            Integer leftMark, View.OnClickListener onLeft, Integer rightMark, View.OnClickListener onRight,
            int markColor, boolean flash) {
        View row = segmentChip(ctx, value, reading, fill, fg, stroke);
        if (leftMark == null && rightMark == null) return row;
        // The marks sit in the ruby row's corners, over the chip's side padding: the chip keeps
        // its width. Each mark answers taps over a corner box larger than the glyph.
        FrameLayout box = new FrameLayout(ctx);
        box.setLayoutParams(row.getLayoutParams());
        row.setLayoutParams(new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        // Room for the marks beside the ruby, so they do not crowd it or the border.
        int extra = dp(ctx, 10);
        row.setPadding(row.getPaddingLeft() + (leftMark != null ? extra : 0), row.getPaddingTop(),
            row.getPaddingRight() + (rightMark != null ? extra : 0), row.getPaddingBottom());
        box.addView(row);
        if (leftMark != null) box.addView(cornerMark(ctx, leftMark, markColor, Gravity.TOP | Gravity.START, onLeft, flash));
        if (rightMark != null) box.addView(cornerMark(ctx, rightMark, markColor, Gravity.TOP | Gravity.END, onRight, flash));
        return box;
    }

    private static final int MARK_PLUS = LucideIcon.PLUS;
    private static final int MARK_UNDO = LucideIcon.UNDO;

    /**
     * A Lucide icon in a chip's top corner, centred on the ruby line. Every mark is the same
     * 11dp box at the same inset, so + and undo line up; the tappable box around it is larger.
     */
    private static View cornerMark(Context ctx, int icon, int color, int gravity,
            View.OnClickListener onClick, boolean flash) {
        android.widget.ImageView t = new android.widget.ImageView(ctx);
        t.setImageDrawable(new LucideIcon(icon, color));
        t.setScaleType(android.widget.ImageView.ScaleType.FIT_XY);
        int w = dp(ctx, 30), h = dp(ctx, 30), size = dp(ctx, 11), side = dp(ctx, 6), top = dp(ctx, 12);
        boolean start = (gravity & Gravity.START) == Gravity.START;
        int far = w - side - size;
        t.setPadding(start ? side : far, top, start ? far : side, h - top - size);
        t.setOnClickListener(onClick);
        t.setContentDescription(icon == MARK_PLUS ? "となりとつなぐ" : "元に戻す");
        t.setLayoutParams(new FrameLayout.LayoutParams(w, h, gravity));
        if (flash && icon == MARK_PLUS) {
            t.setScaleX(1.6f);
            t.setScaleY(1.6f);
            t.setAlpha(0.3f);
            t.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(350).start();
        }
        return t;
    }

    private static View segmentChip(Context ctx, String value, String reading, int fill, int fg, int stroke) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.BOTTOM);
        int h = dp(ctx, 10);
        row.setPadding(h, 0, h, chipHeight < dp(ctx, 48) ? dp(ctx, 3) : dp(ctx, 4));
        for (String[] part : rubyParts(value, reading)) row.addView(rubyColumn(ctx, part[0], part[1], fg));
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(ctx, 10));
        if (stroke != 0) d.setStroke(dp(ctx, 2), stroke);
        row.setBackground(d);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, chipHeight);
        lp.setMarginEnd(dp(ctx, 4));
        row.setLayoutParams(lp);
        return row;
    }

    private static View rubyColumn(Context ctx, String base, String ruby, int fg) {
        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        // Both rows have fixed heights, so a column without ruby (its row empty) puts its
        // text on the same line as one with ruby: the fonts' own line heights differ.
        TextView r = new TextView(ctx);
        r.setText(ruby);
        r.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        r.setTextColor((fg & 0x00FFFFFF) | 0xB0000000);
        r.setSingleLine(true);
        r.setIncludeFontPadding(false);
        r.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        TextView b = new TextView(ctx);
        b.setText(base);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        b.setTextColor(fg);
        b.setSingleLine(true);
        b.setIncludeFontPadding(false);
        b.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        if (android.os.Build.VERSION.SDK_INT >= 28) {
            r.setFallbackLineSpacing(false);
            b.setFallbackLineSpacing(false);
        }
        col.addView(r, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(ctx, 13)));
        col.addView(b, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(ctx, 22)));
        return col;
    }

    private static TextView chip(Context ctx, String label, int fill, int fg, int stroke) {
        TextView v = new TextView(ctx);
        v.setText(label);
        v.setTextColor(fg);
        v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        v.setSingleLine(true);
        v.setGravity(Gravity.CENTER);
        int h = dp(ctx, 10);
        v.setPadding(h, 0, h, 0);
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(ctx, 10));
        if (stroke != 0) d.setStroke(dp(ctx, 2), stroke);
        v.setBackground(d);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(ctx, 34));
        lp.setMarginEnd(dp(ctx, 4));
        v.setLayoutParams(lp);
        return v;
    }
}
