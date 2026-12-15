package app.pcx.ext;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

/**
 * Scroll position after Back. Called from patched smali; no compile-time references to the app's obfuscated classes
 * (ScrollState = F.O0: field a = value (i0.m0, g() reads it), d(F) = dispatchRawDelta, a() = isScrollInProgress).
 *
 * S1: the app restores the page scroll once (scrollTo in a LaunchedEffect) before the nested product grid has its height, so the value is
 *     clamped to a short page. reapply() re-applies the saved value every 50 ms for up to 2 s, but only moves the page FORWARD toward the
 *     target, and gives up the moment anyone else moves it (touch, fling, programmatic scroll).
 * S2: the lazy grid saves only firstVisibleItemIndex; the offset is kept here per view model (saveOffset) and handed back to the state
 *     constructor through arm/takeGridOffset/disarm while the screen is composed.
 */
public final class PcxScroll {
    private static final String TAG = "PCXSCROLL";
    private static final long STEP_MS = 50, MAX_MS = 2000, ANCHOR_MS = 6000;
    /** The page keeps changing height for a while after Back (grids, ads): the anchor must hold this many ticks in a row (1.5 s) before the loop ends. */
    private static final int ANCHOR_HOLD = 30;
    private static final int SETTLE_TICKS = 4;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** Incremented by every touch event the activity sees: any touch during a re-apply window ends it. */
    private static volatile int touchSeq;
    private static final WeakHashMap<Object, Integer> GRID_OFFSET = new WeakHashMap<>();
    private static int armedOffset;
    private static final WeakHashMap<Object, Boolean> CLP_SEEN = new WeakHashMap<>();
    private static float downX, downY;
    private static long downT;
    /** The Browse category page's ScrollState (latest page composed), the activity of the last tap, and the tile the user opened last. */
    private static volatile Object clpState;
    private static WeakReference<Activity> activity;
    private static final ArrayList<Anchor> ANCHORS = new ArrayList<>();

    // reflection cache (ScrollState)
    private static Field fValue;
    private static Method mGet, mDispatch, mInProgress;
    private static boolean failed;

    /** MainActivity.dispatchTouchEvent, first instruction. Also remembers the tile the user taps on a Browse category page (S4). */
    public static void touch(Activity a, MotionEvent e) {
        touchSeq++;
        try {
            int act = e.getActionMasked();
            if (act == MotionEvent.ACTION_DOWN) {
                downX = e.getRawX();
                downY = e.getRawY();
                downT = SystemClock.uptimeMillis();
            } else if (act == MotionEvent.ACTION_UP && clpState != null && !failed && PcxPrefs.keepScroll()
                && Math.abs(e.getRawX() - downX) < 30 && Math.abs(e.getRawY() - downY) < 30 && SystemClock.uptimeMillis() - downT < 700) {
                activity = new WeakReference<>(a);
                recordAnchor(a, e.getRawX(), e.getRawY());
            }
        } catch (Throwable t) {
            Log.w(TAG, "anchor record failed", t);
        }
    }

    /** End of the three page-layout LaunchedEffect lambdas, after the app's own scrollTo(target) returned. */
    public static void reapply(Object state, int target) {
        try {
            if (state == null || target <= 0 || failed || !PcxPrefs.keepScroll()) return;
            if (!resolve(state)) return;
            Loop l = new Loop(state, target, false);
            l.expected = value(state);
            Log.i(TAG, "start value=" + l.expected + " target=" + target);
            if (l.expected >= target) return;
            MAIN.postDelayed(l, STEP_MS);
        } catch (Throwable t) {
            failed = true;
            Log.w(TAG, "reapply disabled", t);
        }
    }

    /**
     * CLPFragment page (Browse category pages; nested product grid inside a verticalScroll Column): the page's ScrollState is created with the saved
     * value, which Compose clamps to the first layout's short page. Called right after the state is remembered; recompositions return the same
     * state object, so only the first call per state starts the loop.
     */
    public static void clp(Object state, int target) {
        try {
            if (state == null || failed || !PcxPrefs.keepScroll()) return;
            synchronized (CLP_SEEN) {
                if (CLP_SEEN.put(state, Boolean.TRUE) != null) return;
            }
            if (!resolve(state)) return;
            clpState = state;
            if (target <= 0) return;
            ArrayList<Anchor> cands = new ArrayList<>();
            synchronized (ANCHORS) {
                for (Anchor a : ANCHORS) if (Math.abs(a.value - target) <= 2) cands.add(a);
                ANCHORS.clear();
            }
            if (!cands.isEmpty() && activity != null && activity.get() != null) {
                Log.i(TAG, "clp anchor start target=" + target + " candidates=" + cands.size() + " first top=" + cands.get(0).top);
                MAIN.postDelayed(new AnchorLoop(state, target, cands, activity.get()), STEP_MS);
                return;
            }
            Loop l = new Loop(state, target, true);
            l.expected = value(state);
            Log.i(TAG, "clp start value=" + l.expected + " target=" + target);
            MAIN.postDelayed(l, STEP_MS);
        } catch (Throwable t) {
            failed = true;
            Log.w(TAG, "clp disabled", t);
        }
    }

    private static final class Loop implements Runnable {
        final Object st;
        final int target;
        final long t0 = SystemClock.uptimeMillis();
        final int seq0 = touchSeq;
        /** Nested-grid pages (CLP): the saved value is not clamped until the first layout, so wait until the value has held at the target. */
        final boolean settle;
        int expected, held;

        Loop(Object st, int target, boolean settle) {
            this.st = st;
            this.target = target;
            this.settle = settle;
        }

        @Override public void run() {
            try {
                long dt = SystemClock.uptimeMillis() - t0;
                if (touchSeq != seq0) { Log.i(TAG, "stop touch at " + dt + " ms"); return; }
                if (dt > MAX_MS) { Log.i(TAG, "stop timeout value=" + value(st) + " target=" + target); return; }
                if (((Boolean) mInProgress.invoke(st)).booleanValue()) { Log.i(TAG, "stop scrolling at " + dt + " ms"); return; }
                int cur = value(st);
                if (cur >= target) {
                    if (!settle || ++held >= SETTLE_TICKS) { Log.i(TAG, "stop reached " + cur + " at " + dt + " ms"); return; }
                    expected = cur;
                    MAIN.postDelayed(this, STEP_MS);
                    return;
                }
                held = 0;
                if (!settle && cur != expected) { Log.i(TAG, "stop moved " + expected + "->" + cur + " at " + dt + " ms"); return; }
                mDispatch.invoke(st, (float) (target - cur));
                expected = value(st);
                if (expected >= target && !settle) { Log.i(TAG, "stop reached " + expected + " at " + dt + " ms"); return; }
                MAIN.postDelayed(this, STEP_MS);
            } catch (Throwable t) {
                failed = true;
                Log.w(TAG, "loop stopped", t);
            }
        }
    }

    // ---- S4: anchor on the product tile the user opened --------------------------------------------------------------------
    // After Back the page lays out with other content above the saved scroll value (two extra blocks of one screen height before the first drag), so
    // restoring the value lands on other products. The tile the user tapped is remembered (its semantics description, which holds name and price, its
    // rank among tiles with the same description, and its on-screen top); after Back the page is scrolled until that tile is at the same top again.
    // Compose semantics classes (obfuscated in this build): b1.p SemanticsOwner (a() = root node), b1.o SemanticsNode (g(boolean, boolean) = children,
    // i() = merged config, c() = layout coordinates), b1.j config (a = property map: keys b, values c), b1.u key (a = name), R0.p0.g(coords) = root
    // coordinates, L(coords, false) on it = unclipped bounds (A0.c: floats a b c d), U0.z = the Compose view (getSemanticsOwner()).

    private static final class Anchor {
        String desc;
        int nth, top, value;
    }

    private static final class Tile {
        String desc;
        int top, bottom;
        boolean add;
    }

    private static Class<?> cView, cNode;
    private static Method mOwner, mRoot, mChildren, mMerged, mCoords, mRootCoords, mBounds;
    private static Field fProps, fKeys, fVals, fKeyName;

    private static void semantics() throws Exception {
        if (mOwner != null) return;
        cView = Class.forName("U0.z");
        cNode = Class.forName("b1.o");
        Class<?> cOwner = Class.forName("b1.p"), cConfig = Class.forName("b1.j"), cKey = Class.forName("b1.u");
        mRoot = cOwner.getMethod("a");
        mChildren = cNode.getMethod("g", boolean.class, boolean.class);
        mMerged = cNode.getMethod("i");
        mCoords = cNode.getMethod("c");
        fProps = cConfig.getField("a");
        Class<?> cMap = fProps.getType();
        fKeys = cMap.getField("b");
        fVals = cMap.getField("c");
        fKeyName = cKey.getField("a");
        for (Method m : Class.forName("R0.p0").getMethods()) {
            if (m.getName().equals("g") && m.getParameterTypes().length == 1) mRootCoords = m;
        }
        mOwner = cView.getMethod("getSemanticsOwner");
    }

    private static void composeViews(View v, ArrayList<View> out, int depth) {
        if (depth > 40 || v.getVisibility() != View.VISIBLE) return;
        if (v.getClass() == cView) {
            if (v.isShown()) out.add(v);
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) composeViews(g.getChildAt(i), out, depth + 1);
        }
    }

    /** Product tiles in one Compose view: semantics nodes whose description reads "..., $x.xx, ..." and is wide and tall like a tile. */
    private static void tiles(View cv, List<Tile> out) throws Exception {
        Object root = mRoot.invoke(mOwner.invoke(cv));
        int[] loc = new int[2];
        cv.getLocationOnScreen(loc);
        walk(root, loc[1], out, 0);
    }

    private static void walk(Object node, int viewTop, List<Tile> out, int depth) throws Exception {
        if (depth > 80) return;
        String d = description(node);
        boolean add = d != null && d.startsWith("Add ");
        if (d != null && (add || d.contains(", $"))) {
            Object coords = mCoords.invoke(node);
            if (coords != null) {
                Object rootC = mRootCoords.invoke(null, coords);
                if (mBounds == null) {
                    for (Method m : rootC.getClass().getMethods()) {
                        if (m.getName().equals("L") && m.getParameterTypes().length == 2 && m.getParameterTypes()[1] == boolean.class) mBounds = m;
                    }
                }
                Object r = mBounds.invoke(rootC, coords, Boolean.FALSE);
                Class<?> rc = r.getClass();
                float top = rc.getField("b").getFloat(r), bottom = rc.getField("d").getFloat(r), left = rc.getField("a").getFloat(r), right = rc.getField("c").getFloat(r);
                if (add || (right - left > 200 && bottom - top > 200)) {
                    Tile t = new Tile();
                    t.desc = d;
                    t.add = add;
                    t.top = viewTop + Math.round(top);
                    t.bottom = viewTop + Math.round(bottom);
                    out.add(t);
                }
            }
        }
        List<?> kids = (List<?>) mChildren.invoke(node, Boolean.TRUE, Boolean.FALSE);
        for (int i = 0; i < kids.size(); i++) walk(kids.get(i), viewTop, out, depth + 1);
    }

    /** The node's merged ContentDescription as one string (null when it has none). */
    private static String description(Object node) throws Exception {
        Object cfg = mMerged.invoke(node);
        Object map = fProps.get(cfg);
        Object[] keys = (Object[]) fKeys.get(map), vals = (Object[]) fVals.get(map);
        for (int i = 0; i < keys.length; i++) {
            Object k = keys[i];
            if (k != null && cKeyIs(k) && "ContentDescription".equals(fKeyName.get(k))) {
                List<?> l = (List<?>) vals[i];
                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < l.size(); j++) sb.append(j == 0 ? "" : ", ").append(l.get(j));
                return sb.toString();
            }
        }
        return null;
    }

    private static boolean cKeyIs(Object k) {
        return k.getClass() == fKeyName.getDeclaringClass();
    }

    private static List<Tile> allTiles(Activity a) throws Exception {
        semantics();
        ArrayList<View> views = new ArrayList<>();
        composeViews(a.getWindow().getDecorView(), views, 0);
        ArrayList<Tile> out = new ArrayList<>();
        for (View v : views) tiles(v, out);
        return out;
    }

    private static void recordAnchor(Activity a, float x, float y) throws Exception {
        long t0 = SystemClock.uptimeMillis();
        List<Tile> all = allTiles(a);
        // the tapped tile: the smallest tile rectangle that holds the touch (a tap on an Add button, whose description starts with "Add ", is not a tile tap)
        Tile best = null;
        for (Tile t : all) if (t.add && t.top <= y && y < t.bottom) { Log.i(TAG, "anchor: tap on an Add button, ignored"); return; }
        for (Tile t : all) if (!t.add && t.top <= y && y < t.bottom && (best == null || t.bottom - t.top < best.bottom - best.top)) best = t;
        if (best == null) { Log.i(TAG, "anchor: no tile at y=" + y + " (" + all.size() + " tiles)"); return; }
        Anchor an = new Anchor();
        an.desc = best.desc;
        an.top = best.top;
        for (Tile t : all) if (!t.add && t.desc.equals(best.desc) && t.top < best.top) an.nth++;
        an.value = value(clpState);
        synchronized (ANCHORS) {
            ANCHORS.add(0, an);
            while (ANCHORS.size() > 4) ANCHORS.remove(ANCHORS.size() - 1);
        }
        Log.i(TAG, "anchor tile=" + an.nth + ":" + an.desc.hashCode() + " top=" + an.top + " value=" + an.value + " tiles=" + all.size() + " ms=" + (SystemClock.uptimeMillis() - t0));
    }

    /**
     * After Back: scroll until the opened tile is at its old top; until it has composed, push the page toward the saved value as the settle loop does.
     * Taps made on other screens while the page was away (a tile on a product page) are tried too, newest first; the first whose tile is on this page wins.
     */
    private static final class AnchorLoop implements Runnable {
        final Object st;
        final int target;
        final List<Anchor> cands;
        final Activity act;
        final long t0 = SystemClock.uptimeMillis();
        final int seq0 = touchSeq;
        Anchor an;
        int held;

        AnchorLoop(Object st, int target, List<Anchor> cands, Activity act) {
            this.st = st;
            this.target = target;
            this.cands = cands;
            this.act = act;
        }

        private Tile find(Anchor a, List<Tile> all) {
            ArrayList<Tile> same = new ArrayList<>();
            for (Tile t : all) if (!t.add && t.desc.equals(a.desc)) same.add(t);
            java.util.Collections.sort(same, new java.util.Comparator<Tile>() {
                @Override public int compare(Tile x, Tile y) { return x.top - y.top; }
            });
            return a.nth < same.size() ? same.get(a.nth) : null;
        }

        @Override public void run() {
            try {
                long dt = SystemClock.uptimeMillis() - t0;
                if (touchSeq != seq0) { Log.i(TAG, "anchor stop touch at " + dt + " ms"); return; }
                if (dt > ANCHOR_MS) { Log.i(TAG, "anchor stop timeout value=" + value(st)); return; }
                if (((Boolean) mInProgress.invoke(st)).booleanValue()) { Log.i(TAG, "anchor stop scrolling at " + dt + " ms"); return; }
                int cur = value(st);
                List<Tile> all = allTiles(act);
                Tile found = null;
                if (an != null) found = find(an, all);
                else for (Anchor a : cands) if ((found = find(a, all)) != null) { an = a; break; }
                if (found == null) {
                    if (cur < target) mDispatch.invoke(st, (float) (target - cur));
                    MAIN.postDelayed(this, STEP_MS);
                    return;
                }
                int delta = found.top - an.top;
                if (Math.abs(delta) <= 2) {
                    if (++held >= ANCHOR_HOLD) { Log.i(TAG, "anchor stop reached value=" + cur + " top=" + found.top + " at " + dt + " ms"); return; }
                } else {
                    held = 0;
                    mDispatch.invoke(st, (float) delta);
                    Log.i(TAG, "anchor step delta=" + delta + " value " + cur + "->" + value(st) + " at " + dt + " ms");
                }
                MAIN.postDelayed(this, STEP_MS);
            } catch (Throwable t) {
                failed = true;
                Log.w(TAG, "anchor loop stopped", t);
            }
        }
    }

    private static boolean resolve(Object st) throws Exception {
        if (mGet != null) return true;
        Class<?> c = st.getClass();
        fValue = c.getField("a");
        mGet = fValue.get(st).getClass().getMethod("g");
        mDispatch = c.getMethod("d", float.class);
        mInProgress = c.getMethod("a");
        return true;
    }

    private static int value(Object st) throws Exception {
        return ((Integer) mGet.invoke(fValue.get(st))).intValue();
    }

    /** ProductTileGridViewModel dispose: remember the grid's partial-row offset next to the index the app already keeps. */
    public static void saveOffset(Object viewModel, int offset) {
        synchronized (GRID_OFFSET) {
            GRID_OFFSET.put(viewModel, offset);
        }
    }

    /** Just before rememberLazyGridState(index): the offset saved for this view model (0 if none). */
    public static void arm(Object viewModel) {
        int o = 0;
        if (!PcxPrefs.keepScroll()) { armedOffset = 0; return; }
        synchronized (GRID_OFFSET) {
            Integer v = GRID_OFFSET.get(viewModel);
            if (v != null) o = v.intValue();
        }
        armedOffset = o;
    }

    /** LazyGridState factory (only runs when the state is created, not on recomposition). */
    public static int takeGridOffset() {
        int o = armedOffset;
        armedOffset = 0;
        return o;
    }

    /** Right after rememberLazyGridState returns: nothing stays armed for unrelated grids. */
    public static void disarm() {
        armedOffset = 0;
    }
}
