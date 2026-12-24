package io.github.forsigh.waze.extension.audioapps.settings;

import android.app.Activity;
import android.content.res.Resources;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Compacts Waze's phone HUD while {@code MainActivity} is in Picture-in-Picture so the map remains
 * visible instead of being buried under full-density turn banners, nearing-destination photo cards
 * ({@code com.waze.navbar.q}) and bottom bars ({@code scrollable_eta.f}).
 *
 * <p>Never hides {@code wazeMapAndroidView} or any ancestor container hosting the map SurfaceView.
 */
public final class PipUi {
    private static volatile boolean inPip;
    private static final WeakHashMap<Activity, State> STATES = new WeakHashMap<>();

    private static final class Saved {
        int visibility = View.VISIBLE;
        boolean hasVisibility;
        int minHeight;
        int padL, padT, padR, padB;
        boolean hasPadding;
        int width, height;
        boolean hasSize;
        float textSizePx;
        int maxLines;
        TextUtils.TruncateAt ellipsize;
        boolean hasText;
    }

    private static final class State {
        final Map<View, Saved> saved = new HashMap<>();
        final List<WeakReference<View>> hidden = new ArrayList<>();
        WeakReference<View> decorRef;
        ViewTreeObserver.OnPreDrawListener preDraw;
        ViewTreeObserver.OnGlobalLayoutListener globalLayout;
        WeakReference<View> scaled;
        WeakReference<View> contentRef;
        View.OnLayoutChangeListener layoutListener;
        int lpW, lpH;
        long lastScan;
        long lastLayoutScan;
        /** Other windows of the app (dialogs) hidden while in PiP: their own layout would break. */
        final List<WeakReference<View>> hiddenWindows = new ArrayList<>();
    }

    private PipUi() {
    }

    private static volatile float pageScale = 1f;

    /** Scale the page is drawn at in PiP (1 outside PiP): overlays follow it. */
    public static float pageScale() {
        return inPip ? pageScale : 1f;
    }

    /** Bottom of Waze's turn banner in window pixels (scaled page), 0 when none is shown. */
    public static int bannerBottom(Activity activity) {
        try {
            int id = activity.getResources().getIdentifier("navBarTop", "id", activity.getPackageName());
            View v = id == 0 ? null : activity.findViewById(id);
            if (v == null || !v.isShown()) return 0;
            int[] at = new int[2];
            v.getLocationInWindow(at);
            return at[1] + Math.round(v.getHeight() * pageScale());
        } catch (Throwable t) {
            return 0;
        }
    }

    /** True while Waze's map activity is floating in Picture-in-Picture. */
    public static boolean isInPip() {
        return inPip;
    }

    /** View resource entry names hidden while in PiP. Never hides the map or navBarTop. Pure. */
    static boolean shouldHideViewId(String idName) {
        if (idName == null || idName.isEmpty()) return false;
        switch (idName) {
            case "reportButtonShadow":      // report button: not usable in a floating window
            case "mainReportButtonContainer":
            case "dragHandle":              // bottom sheet handle
            case "leftMenuButtonContainer": // search
            case "rightMenuButtonContainer": // alternative routes
            case "contentContainer":        // destination address under the bar
            case "andThenContainer":        // second stop card in ETA drawer
            case "navBarThen":              // "then" chip: the next turn is enough
                return true;
            default:
                return false;
        }
    }

    /** View tags injected by the multi-stop / fuel UI that must stay hidden in PiP. Pure. */
    static boolean shouldHideTag(Object tag) {
        if (!(tag instanceof String)) return false;
        String s = (String) tag;
        return s.startsWith("forsigh_stops_") || s.startsWith("forsigh_stop1_") || s.startsWith("forsigh_fuel_");
    }

    /** Class names of Waze views hidden completely during PiP. Pure. */
    static boolean shouldHideClassName(String className) {
        return "com.waze.navbar.q".equals(className); // nearing-destination photo card
    }

    /** Hook called from {@code MainActivity.onPictureInPictureModeChanged}. Never throws. */
    public static void onPipChanged(final Activity activity, final boolean entering) {
        try {
            inPip = entering;
            notifyOverlays(entering);
            if (activity == null || activity.getWindow() == null) return;
            final View decor = activity.getWindow().getDecorView();
            if (decor == null) return;
            if (entering) {
                enterPip(activity, decor);
            } else {
                exitPip(activity, decor);
            }
        } catch (Throwable t) {
            android.util.Log.w("ForsighPip", "onPipChanged failed", t);
        }
    }

    private static void notifyOverlays(boolean entering) {
        try {
            io.github.forsigh.waze.extension.audioapps.drive.Hud.setPip(entering);
        } catch (Throwable t) {
            android.util.Log.w("ForsighPip", "onPipChanged failed", t);
        }
        try {
            io.github.forsigh.waze.extension.audioapps.drive.StopsEtaUi.setPip(entering);
        } catch (Throwable t) {
            android.util.Log.w("ForsighPip", "onPipChanged failed", t);
        }
        try {
            io.github.forsigh.waze.extension.audioapps.drive.FuelSearch.setPip(entering);
        } catch (Throwable t) {
            android.util.Log.w("ForsighPip", "onPipChanged failed", t);
        }
        try {
            io.github.forsigh.waze.extension.audioapps.radars.RadarApi.repositionCard();
        } catch (Throwable t) {
            android.util.Log.w("ForsighPip", "onPipChanged failed", t);
        }
    }

    /**
     * Shows the normal full-screen page shrunk into the PiP window: the content root keeps its
     * full-screen layout size and is scaled down uniformly, so the map, route and car icon stay
     * where they normally are instead of Waze re-laying out its HUD for a tiny window.
     */
    private static void enterPip(final Activity activity, final View decor) {
        State state;
        synchronized (STATES) {
            state = STATES.get(activity);
            if (state == null) {
                state = new State();
                STATES.put(activity, state);
            }
        }
        final ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null || content.getChildCount() == 0) return;
        final View root = content.getChildAt(0);
        int sw, sh;
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            android.graphics.Rect full = activity.getWindowManager().getMaximumWindowMetrics().getBounds();
            sw = full.width();
            sh = full.height();
        } else {
            android.util.DisplayMetrics m = new android.util.DisplayMetrics();
            activity.getWindowManager().getDefaultDisplay().getRealMetrics(m);
            sw = m.widthPixels;
            sh = m.heightPixels;
        }
        final int fullW = Math.min(sw, sh);
        ViewGroup.LayoutParams lp = root.getLayoutParams();
        if (lp == null) return;
        if (state.scaled == null) {
            state.scaled = new WeakReference<>(root);
            state.lpW = lp.width;
            state.lpH = lp.height;
        }
        root.setPivotX(0f);
        root.setPivotY(0f);
        state.hidden.clear();
        hideClutter(decor, activity.getResources(), state);
        hideOtherWindows(decor, state);
        applyScale(content, root, fullW);
        if (state.layoutListener == null) {
            state.layoutListener = (v, l, t, r, b, ol, ot, or, ob) -> {
                if (inPip) applyScale(content, root, fullW);
            };
            content.addOnLayoutChangeListener(state.layoutListener);
            state.contentRef = new WeakReference<>(content);
        }
        if (state.preDraw == null) {
            final State st = state;
            state.preDraw = () -> {
                if (!inPip) return true;
                // Waze may hand its page new layout params (route start, alert sheets): the page
                // would then lay out at the tiny window size and be shrunk a second time.
                applyScale(content, root, fullW);
                // Views Waze adds while in PiP (the nearing-destination card shows up ~150 m before
                // arrival) are caught by a fresh pass, at most twice a second.
                long now = android.os.SystemClock.uptimeMillis();
                if (now - st.lastScan >= RESCAN_MS) {
                    st.lastScan = now;
                    hideClutter(decor, activity.getResources(), st);
                    hideOtherWindows(decor, st);
                }
                for (int i = 0; i < st.hidden.size(); i++) {
                    View h = st.hidden.get(i).get();
                    if (h != null && h.getVisibility() != View.GONE) h.setVisibility(View.GONE);
                }
                return true;
            };
            state.decorRef = new WeakReference<>(decor);
            decor.getViewTreeObserver().addOnPreDrawListener(state.preDraw);
            // A view Waze adds in PiP is laid out before it is drawn: hide it then, throttled during bursts.
            state.globalLayout = () -> {
                if (!inPip) return;
                long now = android.os.SystemClock.uptimeMillis();
                if (now - st.lastLayoutScan < 250L) return;
                st.lastLayoutScan = now;
                hideClutter(decor, activity.getResources(), st);
            };
            decor.getViewTreeObserver().addOnGlobalLayoutListener(state.globalLayout);
        }
        decor.requestLayout();
    }

    /**
     * Width (as a share of the phone's width) Waze lays its page out at inside PiP. Below 1 the
     * page is narrower than the phone, so once shrunk into the window every banner, number and icon
     * comes out bigger than a plain miniature: readable at a glance from the driver's seat.
     */
    static final float VIRTUAL_WIDTH = 0.72f;

    /** Virtual page size {width, height} for a PiP window of w x h. Same ratio: nothing is cropped. Pure. */
    static int[] virtualSize(int w, int h, int fullW) {
        int vw = Math.max(w, Math.round(fullW * VIRTUAL_WIDTH));
        int vh = Math.round(vw * (float) h / w);
        return new int[] {vw, vh};
    }

    private static void applyScale(View content, View root, int fullW) {
        // The window's own size (its DecorView), never the content's: the content can grow with the
        // page we size here, and reading it back would feed on itself (a page stuck too big).
        View window = content.getRootView();
        int w = window.getWidth();
        int h = window.getHeight();
        if (w <= 0 || h <= 0 || fullW <= 0) return;
        if (w >= fullW) return; // not shrunk yet: the window still has the full screen
        int[] v = virtualSize(w, h, fullW);
        ViewGroup.LayoutParams lp = root.getLayoutParams();
        if (lp != null && (lp.width != v[0] || lp.height != v[1])) {
            if (lp.width != v[0] && lp.width != ViewGroup.LayoutParams.MATCH_PARENT
                    && lp.width > 0 && lp.width != root.getWidth()) {
                android.util.Log.i("ForsighPip", "page size reset to " + lp.width + "x" + lp.height
                        + ", back to " + v[0] + "x" + v[1]);
            } else if (lp.width == ViewGroup.LayoutParams.MATCH_PARENT && root.getScaleX() < 1f) {
                android.util.Log.i("ForsighPip", "page size reset to match_parent, back to " + v[0] + "x" + v[1]);
            }
            lp.width = v[0];
            lp.height = v[1];
            root.setLayoutParams(lp);
        } else if (root.getWidth() != v[0] || root.getHeight() != v[1]) {
            // Android drops a request made from the layout listener when its parent had one pending:
            // the page would stay at the window's size, shrunk twice.
            root.requestLayout();
        }
        float s = (float) w / v[0];
        if (s != pageScale) {
            pageScale = s;
            try {
                io.github.forsigh.waze.extension.audioapps.radars.RadarApi.repositionCard();
            } catch (Throwable ignored) {
            }
        }
        root.setScaleX(s);
        root.setScaleY(s);
        root.setTranslationX(0f);
        root.setTranslationY(0f);
    }

    /**
     * Dialogs (Waze's Crit'Air "Pass requis", rating prompts...) live in their own window, which the
     * PiP scaling does not reach: they would lay out at the window's tiny size and cover the map
     * with a broken shape. Nothing in a PiP window can be tapped anyway, so they are hidden until
     * the driver opens Waze again, where they show as usual.
     */
    private static void hideOtherWindows(View mainDecor, State state) {
        for (View w : appRootViews()) {
            if (w == mainDecor || w.getVisibility() != View.VISIBLE) continue;
            if (w.getClass().getName().startsWith("io.github.forsigh.")) continue; // the mod's own
            w.setVisibility(View.INVISIBLE);
            state.hiddenWindows.add(new WeakReference<>(w));
        }
    }

    private static java.lang.reflect.Field rootsField;
    private static Object windowManagerGlobal;

    /** Root views of every window the app has open, or empty when Android hides them. */
    private static List<View> appRootViews() {
        try {
            if (rootsField == null) {
                Class<?> c = Class.forName("android.view.WindowManagerGlobal");
                windowManagerGlobal = c.getMethod("getInstance").invoke(null);
                java.lang.reflect.Field f = c.getDeclaredField("mViews");
                f.setAccessible(true);
                rootsField = f;
            }
            Object views = rootsField.get(windowManagerGlobal);
            if (views instanceof List) {
                List<View> out = new ArrayList<>();
                // read on the UI thread, where windows are added and removed: a copy is enough
                for (Object o : ((List<?>) views).toArray()) if (o instanceof View) out.add((View) o);
                return out;
            }
        } catch (Throwable t) {
            android.util.Log.w("ForsighPip", "onPipChanged failed", t);
        }
        return new ArrayList<>();
    }

    private static void hideClutter(View v, Resources res, State state) {
        if (v == null) return;
        int id = v.getId();
        if (id != View.NO_ID) {
            String name = null;
            try {
                name = res.getResourceEntryName(id);
            } catch (Throwable ignored) {
            }
            if ("wazeMapAndroidView".equals(name)) return;
            if (shouldHideViewId(name)) {
                hide(state, v);
                return;
            }
        }
        if (shouldHideTag(v.getTag())) {
            hide(state, v);
            return;
        }
        if (shouldHideClassName(v.getClass().getName())) {
            hide(state, v);
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) hideClutter(vg.getChildAt(i), res, state);
        }
    }

    private static void exitPip(Activity activity, View decor) {
        State state;
        synchronized (STATES) {
            state = STATES.remove(activity);
        }
        if (state == null) return;
        detachListener(state);
        View content = state.contentRef == null ? null : state.contentRef.get();
        if (content != null && state.layoutListener != null) {
            content.removeOnLayoutChangeListener(state.layoutListener);
        }
        for (Map.Entry<View, Saved> e : state.saved.entrySet()) {
            if (e.getKey() != null && e.getValue().hasVisibility) e.getKey().setVisibility(e.getValue().visibility);
        }
        for (WeakReference<View> ref : state.hiddenWindows) {
            View w = ref.get();
            if (w != null && w.isAttachedToWindow() && w.getVisibility() == View.INVISIBLE) {
                w.setVisibility(View.VISIBLE);
            }
        }
        state.hiddenWindows.clear();
        View root = state.scaled == null ? null : state.scaled.get();
        if (root != null) {
            root.setScaleX(1f);
            root.setScaleY(1f);
            root.setTranslationX(0f);
            root.setTranslationY(0f);
            ViewGroup.LayoutParams lp = root.getLayoutParams();
            if (lp != null) {
                lp.width = state.lpW;
                lp.height = state.lpH;
                root.setLayoutParams(lp);
            }
        }
        state.saved.clear();
        state.hidden.clear();
        decor.requestLayout();
        decor.invalidate();
    }

    private static void detachListener(State state) {
        if (state.preDraw == null || state.decorRef == null) return;
        View d = state.decorRef.get();
        if (d != null && d.getViewTreeObserver().isAlive()) {
            d.getViewTreeObserver().removeOnPreDrawListener(state.preDraw);
            if (state.globalLayout != null) d.getViewTreeObserver().removeOnGlobalLayoutListener(state.globalLayout);
        }
        state.preDraw = null;
        state.globalLayout = null;
        state.decorRef = null;
    }

    private static Saved savedFor(State state, View v) {
        Saved s = state.saved.get(v);
        if (s == null) {
            s = new Saved();
            state.saved.put(v, s);
        }
        return s;
    }

    private static final long RESCAN_MS = 500;

    private static void hide(State state, View v) {
        Saved s = savedFor(state, v);
        if (!s.hasVisibility) {
            s.visibility = v.getVisibility();
            s.hasVisibility = true;
        }
        v.setVisibility(View.GONE);
        for (WeakReference<View> r : state.hidden) if (r.get() == v) return;
        state.hidden.add(new WeakReference<>(v));
    }
}
