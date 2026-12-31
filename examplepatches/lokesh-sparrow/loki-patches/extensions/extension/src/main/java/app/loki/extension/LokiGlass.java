/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.transition.ChangeBounds;
import android.transition.TransitionManager;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/**
 * The Liquid Glass bar: an app's own floating bottom bar gets a background that blurs and bends what scrolls
 * behind it, a selection pill that glides between the tabs, and it can shrink to icons while the list scrolls.
 * Everything is read from the settings as it is drawn, so a slider changes the bar at once. Blur needs
 * Android 12, the bending edge Android 13; older phones get a tinted pill.
 */
public final class LokiGlass {
    public static final String ON = "glass_on";
    /** The switch this choice replaced: off meant the bar never changes. */
    private static final String SHRINK = "glass_shrink";
    private static final String SCROLL = "glass_scroll";
    /** What the bar does while the page scrolls. */
    public static final int STAY = 0, SHRINK_BAR = 1, HIDE = 2;

    public static int whileScrolling(Context context) {
        int fallback = LokiSwitches.get(context, SHRINK) ? SHRINK_BAR : STAY;
        return LokiPrefs.store(context).getInt(SCROLL, fallback);
    }

    public static void setWhileScrolling(Context context, int choice) {
        LokiPrefs.store(context).edit().putInt(SCROLL, choice).apply();
    }

    /** key, label, default, maximum. */
    public static final String[][] SLIDERS = {
            {"glass_radius", "Corner radius", "32", "32"},
            {"glass_blur", "Blur", "8", "30"},
            {"glass_tint", "Tint opacity", "50", "90"},
            {"glass_band", "Bending height", "45", "100"},
            {"glass_bend", "Bending amount", "55", "100"},
            {"glass_fringe", "Colour fringe", "20", "100"},
            {"glass_depth", "Depth", "45", "100"},
            {"glass_width", "Bar width", "90", "100"},
            {"glass_height", "Bar height", "50", "100"},
    };

    private static final int WIDTH = 7;
    private static final int OWN_WIDTH = 90;
    private static final int HEIGHT = 8;
    private static final int OWN_HEIGHT = 50;

    /** 0.8 of the app's height at 0, the app's own in the middle, 1.3 at 100. */
    private static float tallness(Context context) {
        int by = value(context, HEIGHT) - OWN_HEIGHT;
        return 1 + by * (by < 0 ? 0.004f : 0.006f);
    }

    private static final String SHADER = ""
            + "uniform shader content;\n"
            + "uniform float2 origin;\n"
            + "uniform float2 size;\n"
            + "uniform float radius;\n"
            + "uniform float band;\n"
            + "uniform float bend;\n"
            + "uniform float fringe;\n"
            + "uniform float depth;\n"
            + "half4 main(float2 at) {\n"
            + "  float2 half_ = size * 0.5;\n"
            + "  float2 p = at - origin - half_;\n"
            + "  float2 q = abs(p) - half_ + radius;\n"
            + "  float sd = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;\n"
            + "  if (sd > 0.0 || -sd >= band || band < 1.0) return content.eval(at);\n"
            + "  float2 n = max(q, 0.0);\n"
            + "  if (length(n) < 0.001) n = q.x > q.y ? float2(1.0, 0.0) : float2(0.0, 1.0);\n"
            + "  n = normalize(n) * float2(p.x < 0.0 ? -1.0 : 1.0, p.y < 0.0 ? -1.0 : 1.0);\n"
            + "  float k = 1.0 + sd / band;\n"
            + "  float2 shift = -n * bend * k * k;\n"
            + "  half4 c = content.eval(at + shift);\n"
            + "  c.r = content.eval(at + shift * (1.0 + fringe)).r;\n"
            + "  c.b = content.eval(at + shift * (1.0 - fringe)).b;\n"
            + "  float light = depth * k * k * k * (0.35 + 0.35 * abs(n.y));\n"
            + "  c.rgb += half3(light) * c.a;\n"
            + "  return c;\n"
            + "}\n";

    private static final WeakHashMap<View, Bar> BARS = new WeakHashMap<>();

    private LokiGlass() {
    }

    public static int value(Context context, int slider) {
        int fallback = Integer.parseInt(SLIDERS[slider][2]);
        return context == null ? fallback : LokiPrefs.store(context).getInt(SLIDERS[slider][0], fallback);
    }

    public static void put(Context context, int slider, int value) {
        LokiPrefs.store(context).edit().putInt(SLIDERS[slider][0], value).apply();
    }

    public static void reset(Context context) {
        for (String[] slider : SLIDERS) LokiPrefs.store(context).edit().remove(slider[0]).apply();
    }

    public static boolean on(Context context) {
        return LokiSwitches.get(context, ON);
    }

    // region Apps

    /** Google Photos: the tabs pill and the search button beside it. */
    static void install(Context context) {
        if (context == null || !MenuInfo.on(context, "app.loki.menu.liquidglass")) return;
        Application app = (Application) context.getApplicationContext();
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            private final WeakHashMap<Activity, Boolean> watched = new WeakHashMap<>();

            @Override
            public void onActivityResumed(Activity activity) {
                if (activity instanceof MenuActivity || watched.put(activity, true) != null) return;
                View decor = activity.getWindow().getDecorView();
                decor.getViewTreeObserver().addOnPreDrawListener(() -> {
                    try {
                        find(activity, decor);
                    } catch (Throwable error) {
                        LokiLog.note("glass: " + error);
                    }
                    return true;
                });
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle state) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle state) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    private static final WeakHashMap<View, View[]> FOUND = new WeakHashMap<>();

    private static void find(Activity activity, View decor) {
        View[] views = FOUND.get(decor);
        if (views != null && views[0].isAttachedToWindow()) return;
        View docked = byName(activity, decor, "bottomNavBar");
        if (docked instanceof ViewGroup && activity.getPackageName().startsWith("com.Splitwise")) {
            ViewGroup items = menuOf((ViewGroup) docked);
            if (items == null) return;
            attach(docked, items);
            Bar bar = BARS.get(docked);
            bar.docked = true;
            follow(activity, bar);
            FOUND.put(decor, new View[]{docked});
            return;
        }
        View slim = byName(activity, decor, "home_bottom_bar");
        if (slim instanceof ViewGroup && activity.getPackageName().startsWith("com.linkedin")) {
            View items = byName(activity, slim, "bb_slim_bottom_bar_item_container");
            if (!(items instanceof ViewGroup)) return;
            attach(slim, (ViewGroup) items);
            Bar bar = BARS.get(slim);
            bar.docked = true;
            bar.over = true;
            follow(activity, bar);
            FOUND.put(decor, new View[]{slim});
            return;
        }
        View pill = byName(activity, decor, "photos_tabbar_layout");
        View tabs = byName(activity, decor, "floating_tab_bar_buttons_layout");
        if (pill == null || !(tabs instanceof ViewGroup)) return;
        attach(pill, (ViewGroup) tabs);
        follow(activity, BARS.get(pill));
        View search = byName(activity, decor, "search_fab");
        if (search != null) {
            attach(search, null);
            BARS.get(pill).along = search;
        }
        FOUND.put(decor, new View[]{pill});
    }

    /** Feeds the bar the finger's vertical movement, for pages whose scrolling no view reports. */
    private static void follow(Activity activity, Bar bar) {
        android.view.Window window = activity.getWindow();
        android.view.Window.Callback real = window.getCallback();
        float[] last = new float[1];
        window.setCallback((android.view.Window.Callback) java.lang.reflect.Proxy.newProxyInstance(
                LokiGlass.class.getClassLoader(), new Class<?>[]{android.view.Window.Callback.class},
                (proxy, method, args) -> {
                    if ("dispatchTouchEvent".equals(method.getName())) {
                        android.view.MotionEvent event = (android.view.MotionEvent) args[0];
                        if (event.getActionMasked() == android.view.MotionEvent.ACTION_MOVE) {
                            bar.dragged(last[0] - event.getRawY());
                        }
                        last[0] = event.getRawY();
                    }
                    try {
                        return method.invoke(real, args);
                    } catch (java.lang.reflect.InvocationTargetException error) {
                        throw error.getCause();
                    }
                }));
    }

    /** The row of items inside a Material bottom bar: its child with the most children. */
    private static ViewGroup menuOf(ViewGroup bar) {
        ViewGroup best = null;
        for (int i = 0; i < bar.getChildCount(); i++) {
            View child = bar.getChildAt(i);
            if (child instanceof ViewGroup && (best == null
                    || ((ViewGroup) child).getChildCount() > best.getChildCount())) {
                best = (ViewGroup) child;
            }
        }
        return best;
    }

    /** By resource name; a renamed package keeps the original name on its resources. */
    private static View byName(Activity activity, View root, String name) {
        int id = activity.getResources().getIdentifier(name, "id", activity.getPackageName());
        if (id == 0) id = activity.getResources().getIdentifier(name, "id", "com.google.android.apps.photos");
        return id == 0 ? null : root.findViewById(id);
    }

    // endregion

    /** Makes {@code surface} glass; {@code tabs}, when given, holds its tab buttons. */
    public static void attach(View surface, ViewGroup tabs) {
        if (BARS.containsKey(surface)) return;
        Bar bar = new Bar(surface, tabs);
        BARS.put(surface, bar);
        surface.addOnAttachStateChangeListener(bar);
        if (surface.isAttachedToWindow()) bar.onViewAttachedToWindow(surface);
    }

    private static final class Bar extends Drawable
            implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
        private final View surface;
        private final ViewGroup tabs;
        private final float dp;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path clip = new Path();
        private final RectF pill = new RectF();
        private final RectF target = new RectF();
        private final int[] mine = new int[2];
        private final int[] theirs = new int[2];
        private Object node;
        private Object shader;
        private Drawable original;
        private boolean active;
        private boolean shrunk;
        /** Scrolled down: the bar is shrunk or away, as chosen. */
        private boolean collapsed;
        private boolean away;
        /** A button that leaves with the bar. */
        private View along;
        private View tracked;
        private View current;
        private final WeakHashMap<View, Drawable> own = new WeakHashMap<>();
        /** A bar fixed under the page: it is lifted into a pill and the page runs on behind it. */
        boolean docked;
        /** A docked bar the page already runs under: only the bar moves, the page is left as it is. */
        boolean over;
        private Dock dock;
        /** The page shown is a Compose one: no view moves as it scrolls, so the finger is followed instead. */
        private boolean byTouch;
        /** What each tab looked like with its word, while it shows an icon alone. */
        private final WeakHashMap<View, Saved> kept = new WeakHashMap<>();
        private int trackedTop;
        private int trackedScroll;
        private View list;
        private float travel;

        Bar(View surface, ViewGroup tabs) {
            this.surface = surface;
            this.tabs = tabs;
            dp = surface.getResources().getDisplayMetrics().density;
        }

        /** Set whenever the page may look different, for long enough to cover the animation that follows. */
        private long freshUntil;
        private long look;
        private final ViewTreeObserver.OnScrollChangedListener moved = this::fresh;
        private final ViewTreeObserver.OnGlobalLayoutListener moved2 = this::fresh;

        private void fresh() {
            freshUntil = android.os.SystemClock.uptimeMillis() + 700;
        }

        /**
         * Whether the copy of the page needs taking again. Not on every frame: copying can itself ask for another
         * frame, which never ends. In between the copy still follows what each view redraws.
         */
        private boolean changed(Context context) {
            long now = shrunk ? 1 : away ? 2 : 0;
            for (int i = 0; i < SLIDERS.length; i++) now = now * 101 + value(context, i);
            now = now * 31 + System.identityHashCode(current);
            now = now * 31 + surface.getWidth() * 4096L + surface.getHeight();
            if (now != look || node == null) {
                look = now;
                fresh();
            }
            return android.os.SystemClock.uptimeMillis() < freshUntil;
        }

        @Override
        public void onViewAttachedToWindow(View view) {
            view.getViewTreeObserver().addOnPreDrawListener(this);
            view.getViewTreeObserver().addOnScrollChangedListener(moved);
            view.getViewTreeObserver().addOnGlobalLayoutListener(moved2);
            fresh();
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            view.getViewTreeObserver().removeOnPreDrawListener(this);
            view.getViewTreeObserver().removeOnScrollChangedListener(moved);
            view.getViewTreeObserver().removeOnGlobalLayoutListener(moved2);
            tracked = null;
            list = null;
        }

        @Override
        public boolean onPreDraw() {
            try {
                Context context = surface.getContext();
                boolean wanted = LokiGlass.on(context);
                if (wanted != active) {
                    active = wanted;
                    if (wanted) {
                        original = surface.getBackground();
                        surface.setBackground(this);
                    } else {
                        surface.setBackground(original);
                        collapsed = false;
                        sync();
                        dress(false);
                        undock();
                        widen(OWN_WIDTH, 1);
                    }
                }
                if (!wanted) return true;
                if (surface.getBackground() != this) {
                    original = surface.getBackground();
                    surface.setBackground(this);
                }
                dress(true);
                if (docked && !dock()) return true;
                if (tabs != null) {
                    View now = selected();
                    if (now != current) {
                        // Another tab: the app has just moved its icon, and the new page starts with the words shown.
                        if (current != null) {
                            forgetIcons();
                            if (shrunk) label(false);
                            collapse(false);
                            list = null;
                        }
                        current = now;
                    }
                    watchScroll();
                    sync();
                    if (shrunk) label(false);
                    else if (!docked) widen(value(context, WIDTH), tallness(context));
                    if (!docked && tallness(context) < 1) surface.setMinimumHeight(0);
                    if (along != null && !away) level();
                    aim();
                }
                if (surface.isShown() && surface.getWidth() > 0 && changed(context)) record();
            } catch (Throwable error) {
                LokiLog.note("glass draw: " + error);
                surface.getViewTreeObserver().removeOnPreDrawListener(this);
            }
            return true;
        }

        /**
         * Lifts the bar off the bottom edge and lets the page it was under run down behind it, with room at the end
         * of each list for the last row. Checked on every frame: the app sets these again as screens change.
         */
        private boolean dock() {
            ViewGroup holder = (ViewGroup) surface.getParent();
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) surface.getLayoutParams();
            View page = holder.getChildAt(0);
            if (dock == null) {
                if (surface.getHeight() == 0 || (!over && page == surface)) return false;
                dock = new Dock(params, surface, page.getLayoutParams().height);
            }
            if (surface.getPaddingBottom() > 0) {
                dock.inset = surface.getPaddingBottom();
                surface.setPadding(surface.getPaddingLeft(), surface.getPaddingTop(), surface.getPaddingRight(), 0);
            }
            // Width: 8 dp from each edge at 100, 78 dp at 0; small screens keep room for every item.
            float gap = 8 + (100 - value(surface.getContext(), WIDTH)) * 0.7f + (shrunk ? 42 : 0);
            int count = tabs == null ? 4 : tabs.getChildCount();
            int room = (int) ((holder.getWidth() - count * (shrunk ? 52 : 68) * dp) / 2);
            int side = Math.max((int) (8 * dp), Math.min((int) (gap * dp), room));
            int bottom = dock.inset + (int) (8 * dp);
            if (over && away) bottom = -surface.getHeight();
            float tall = tallness(surface.getContext());
            // Splitwise's items cannot get lower than they are without the word running into the icon.
            if (!over && !shrunk) tall = Math.max(1, tall);
            int height = shrunk ? (int) (Math.max(42, 46 * tall) * dp)
                    : tall == 1 || dock.natural == 0 ? ViewGroup.LayoutParams.WRAP_CONTENT
                    : Math.round(dock.natural * tall);
            // The whole row is moved to the middle: a frame around the items would clip them if they moved alone.
            View row = tabs;
            while (row.getParent() != surface && row.getParent() instanceof View) row = (View) row.getParent();
            // Some bars stretch their items over whatever height they get; in a taller one they keep their own.
            ViewGroup.LayoutParams rowParams = row.getLayoutParams();
            if (dock.row == 0) dock.row = rowParams.height;
            int rowHeight = tall > 1 && !shrunk && dock.natural > 0 ? dock.natural : dock.row;
            if (rowParams.height != rowHeight) {
                rowParams.height = rowHeight;
                row.setLayoutParams(rowParams);
            }
            row.setTranslationY(tall == 1 || height < 0 ? 0 : (height - row.getHeight()) / 2f - row.getTop());
            if (params.leftMargin != side || params.bottomMargin != bottom || params.height != height) {
                params.leftMargin = side;
                params.rightMargin = side;
                params.bottomMargin = bottom;
                params.height = height;
                surface.setLayoutParams(params);
            }
            surface.setClipToOutline(true);
            if (over) {
                byTouch = true;
                bare();
                return true;
            }
            ViewGroup.LayoutParams below = page.getLayoutParams();
            if (below.height != holder.getHeight()) {
                below.height = holder.getHeight();
                topAlign(below);
                page.setLayoutParams(below);
            }
            surface.setClipToOutline(true);
            byTouch = false;
            pad(page, away ? 0 : bottom + (int) (58 * dp * tall));
            return true;
        }

        private void undock() {
            if (dock == null) return;
            ViewGroup holder = (ViewGroup) surface.getParent();
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) surface.getLayoutParams();
            params.leftMargin = dock.left;
            params.rightMargin = dock.right;
            params.bottomMargin = dock.bottom;
            params.height = dock.height;
            surface.setLayoutParams(params);
            View row = tabs;
            while (row.getParent() != surface && row.getParent() instanceof View) row = (View) row.getParent();
            row.setTranslationY(0);
            if (dock.row != 0) {
                row.getLayoutParams().height = dock.row;
                row.requestLayout();
            }
            surface.setPadding(surface.getPaddingLeft(), surface.getPaddingTop(), surface.getPaddingRight(), dock.inset);
            if (over) {
                for (java.util.Map.Entry<View, Drawable> entry : fills.entrySet()) {
                    entry.getKey().setBackground(entry.getValue());
                }
                fills.clear();
                for (View line : lines.keySet()) line.setAlpha(1);
                lines.clear();
                dock = null;
                return;
            }
            View page = holder.getChildAt(0);
            ViewGroup.LayoutParams below = page.getLayoutParams();
            below.height = dock.page;
            page.setLayoutParams(below);
            pad(page, 0);
            dock = null;
        }

        private final WeakHashMap<View, Drawable> fills = new WeakHashMap<>();
        private final WeakHashMap<View, Boolean> lines = new WeakHashMap<>();

        /** The app's own fills, shadow and indicator line inside the bar would cover the glass. */
        private void bare() {
            for (View v = tabs; v != null && v != surface; v = (View) v.getParent()) {
                if (v.getBackground() == null) continue;
                fills.put(v, v.getBackground());
                v.setBackground(null);
            }
            for (String name : new String[]{"bb_slim_bottom_bar_shadow", "bottom_nav_indicator_view"}) {
                int id = surface.getResources().getIdentifier(name, "id", surface.getContext().getPackageName());
                View line = id == 0 ? null : surface.findViewById(id);
                if (line == null || line.getAlpha() == 0) continue;
                lines.put(line, true);
                line.setAlpha(0);
            }
        }

        /** A constraint layout centres a view taller than its constraints; a bias of zero keeps its top in place. */
        private static void topAlign(ViewGroup.LayoutParams params) {
            for (java.lang.reflect.Field field : params.getClass().getFields()) {
                try {
                    if (field.getType() == float.class && !java.lang.reflect.Modifier.isStatic(field.getModifiers())
                            && field.getFloat(params) == 0.5f) {
                        field.setFloat(params, 0f);
                    }
                } catch (ReflectiveOperationException ignored) {
                    // Not writable: the page stays centred, which only shifts it up by half a bar.
                }
            }
        }

        /** Room under the last row of every list on the page. */
        private final WeakHashMap<View, Integer> padded = new WeakHashMap<>();

        private void pad(View view, int room) {
            if (!(view instanceof ViewGroup) || view.getVisibility() != View.VISIBLE) return;
            ViewGroup group = (ViewGroup) view;
            // A Compose page cannot scroll into padding, so it ends above the bar; so do the floating buttons.
            boolean compose = group.getClass().getName().endsWith(".ComposeView");
            if (compose) byTouch = true;
            if (compose || isList(group) || named(group, "fabMenuLayout")) {
                Integer own = padded.get(group);
                if (own == null) padded.put(group, own = group.getPaddingBottom());
                int want = own + room;
                if (group.getPaddingBottom() != want) {
                    group.setClipToPadding(room == 0);
                    group.setPadding(group.getPaddingLeft(), group.getPaddingTop(), group.getPaddingRight(), want);
                }
                return;
            }
            for (int i = 0; i < group.getChildCount(); i++) pad(group.getChildAt(i), room);
        }

        private static boolean named(View view, String name) {
            int id = view.getId();
            return id != View.NO_ID && id == view.getResources().getIdentifier(name, "id",
                    view.getContext().getPackageName());
        }

        private static boolean isList(ViewGroup group) {
            if (group instanceof android.widget.ScrollView || group instanceof android.widget.AbsListView) return true;
            for (Class<?> type = group.getClass(); type != null && type != ViewGroup.class; type = type.getSuperclass()) {
                String name = type.getName();
                if (name.endsWith(".RecyclerView") || name.endsWith(".NestedScrollView")) return true;
            }
            return false;
        }

        /** The tabs' own selection shapes give way to the gliding pill. */
        private void dress(boolean glass) {
            if (tabs == null) return;
            for (int i = 0; i < tabs.getChildCount(); i++) {
                View tab = tabs.getChildAt(i);
                if (glass) {
                    if (tab.getBackground() == null) continue;
                    own.put(tab, tab.getBackground());
                    tab.setBackground(null);
                } else if (own.containsKey(tab)) {
                    tab.setBackground(own.remove(tab));
                }
            }
        }

        private View selected() {
            for (int i = 0; i < tabs.getChildCount(); i++) {
                View tab = tabs.getChildAt(i);
                if (tab.getVisibility() == View.VISIBLE && tab.isSelected()) return tab;
            }
            return null;
        }

        private void forgetIcons() {
            for (int i = 0; i < tabs.getChildCount(); i++) {
                View tab = tabs.getChildAt(i);
                Object saved = kept.get(tab);
                if (saved instanceof Saved) java.util.Arrays.fill(((Saved) saved).icons, null);
            }
        }

        private void aim() {
            target.setEmpty();
            for (int i = 0; i < tabs.getChildCount(); i++) {
                View tab = tabs.getChildAt(i);
                if (tab.getVisibility() != View.VISIBLE || !tab.isSelected()) continue;
                tab.getLocationInWindow(theirs);
                surface.getLocationInWindow(mine);
                target.set(theirs[0] - mine[0], theirs[1] - mine[1],
                        theirs[0] - mine[0] + tab.getWidth(), theirs[1] - mine[1] + tab.getHeight());
                if (docked) {
                    target.inset(6 * dp, 4 * dp);
                    target.top = Math.max(target.top, 4 * dp);
                    target.bottom = Math.min(target.bottom, surface.getHeight() - 4 * dp);
                }
            }
            if (!target.equals(pill)) surface.invalidate();
        }

        // region Shrink on scroll

        void dragged(float moved) {
            if (!active) return;
            fresh();
            surface.invalidate();
            if (!byTouch || whileScrolling(surface.getContext()) == STAY) return;
            scrolled(moved);
        }

        private void scrolled(float moved) {
            travel = Math.signum(moved) == Math.signum(travel) ? travel + moved : moved;
            if (travel > 24 * dp) collapse(true);
            else if (travel < -12 * dp) collapse(false);
        }

        private void watchScroll() {
            if (whileScrolling(surface.getContext()) == STAY) {
                collapse(false);
                return;
            }
            // Collections and Create are Compose pages: no view moves as they scroll.
            if (!docked) byTouch = composePage(surface.getRootView());
            if (byTouch) return;
            if (list == null || !list.isShown()) {
                list = beside();
                if (list == null) list = scroller(surface.getRootView());
                tracked = null;
                travel = 0;
            }
            if (list == null) return;
            int moved = 0;
            if (tracked != null && tracked.getParent() == list) moved = trackedTop - tracked.getTop();
            moved += list.getScrollY() - trackedScroll;
            trackedScroll = list.getScrollY();
            if (list instanceof ViewGroup && ((ViewGroup) list).getChildCount() > 0) {
                ViewGroup group = (ViewGroup) list;
                tracked = group.getChildAt(group.getChildCount() / 2);
                trackedTop = tracked.getTop();
            }
            if (moved != 0 && Math.abs(moved) < list.getHeight()) scrolled(moved);
            if (!list.canScrollVertically(-1)) collapse(false);
        }

        /** Whether a Compose view fills most of the screen; lists are not searched. */
        private boolean composePage(View view) {
            if (view.getVisibility() != View.VISIBLE || !(view instanceof ViewGroup)) return false;
            ViewGroup group = (ViewGroup) view;
            if (view.getClass().getName().endsWith(".ComposeView")) {
                return view.getHeight() > view.getRootView().getHeight() / 2;
            }
            if (isList(group)) return false;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (composePage(group.getChildAt(i))) return true;
            }
            return false;
        }

        /** A list right beside the bar in its own parent (the settings preview). */
        private View beside() {
            if (!(surface.getParent() instanceof ViewGroup)) return null;
            ViewGroup parent = (ViewGroup) surface.getParent();
            for (int i = 0; i < parent.getChildCount(); i++) {
                View view = parent.getChildAt(i);
                // By type too: before the first layout it cannot scroll yet, and the page behind would be taken.
                if (view != surface && (view instanceof android.widget.ScrollView || view.canScrollVertically(1)
                        || view.canScrollVertically(-1))) {
                    return view;
                }
            }
            return null;
        }

        /** The list being scrolled: the first shown view over half the screen tall that can scroll. */
        private View scroller(View view) {
            if (view.getVisibility() != View.VISIBLE) return null;
            boolean tall = view.getHeight() > view.getRootView().getHeight() / 2;
            if (tall && (view.canScrollVertically(1) || view.canScrollVertically(-1))) return view;
            if (!(view instanceof ViewGroup)) return null;
            ViewGroup group = (ViewGroup) view;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View found = scroller(group.getChildAt(i));
                if (found != null) return found;
            }
            return null;
        }

        private void collapse(boolean on) {
            if (on != collapsed) travel = 0;
            collapsed = on;
            sync();
        }

        /** Brings the bar to what the scrolling and the chosen behaviour ask for. */
        private void sync() {
            if (tabs == null) return;
            int choice = whileScrolling(surface.getContext());
            boolean gone = collapsed && choice == HIDE;
            if (gone != away) {
                away = gone;
                // LinkedIn puts its bar's position back itself, so that one is moved by its margin (see dock).
                if (over) animate();
                else slide(surface, gone);
                if (along != null) slide(along, gone);
                surface.invalidate();
            }
            shrink(collapsed && choice == SHRINK_BAR);
        }

        /** Keeps the button beside the bar at the bar's middle, whatever height the bar has. */
        private void level() {
            surface.getLocationInWindow(mine);
            along.getLocationInWindow(theirs);
            float off = mine[1] + surface.getHeight() / 2f - (theirs[1] + along.getHeight() / 2f);
            if (Math.abs(off) >= 1 && along.getHeight() > 0) along.setTranslationY(along.getTranslationY() + off);
        }

        /** Off the bottom of the screen, or back. */
        private void slide(View view, boolean off) {
            float by = 0;
            if (off) {
                int[] at = new int[2];
                view.getLocationInWindow(at);
                // In the settings preview the bar only has to leave its own frame.
                View frame = docked || along != null || view != surface ? view.getRootView() : (View) view.getParent();
                int[] edge = new int[2];
                frame.getLocationInWindow(edge);
                by = edge[1] + frame.getHeight() - at[1] + view.getTranslationY();
            }
            view.animate().translationY(by).setDuration(220).start();
        }

        /** Lets the next change of the bar's size or place glide; the page behind is left out of it. */
        private void animate() {
            ViewParent holder = surface.getParent();
            if (holder instanceof ViewGroup) {
                android.transition.Transition move = new ChangeBounds().setDuration(220);
                View page = ((ViewGroup) holder).getChildAt(0);
                if (over) {
                    ViewGroup all = (ViewGroup) holder;
                    for (int i = 0; i < all.getChildCount(); i++) {
                        View other = all.getChildAt(i);
                        if (other == surface) continue;
                        move.excludeTarget(other, true);
                        if (other instanceof ViewGroup) move.excludeChildren(other, true);
                    }
                } else if (docked && page != surface) {
                    move.excludeTarget(page, true);
                    if (page instanceof ViewGroup) move.excludeChildren(page, true);
                }
                TransitionManager.beginDelayedTransition((ViewGroup) holder, move);
            }
        }

        private void shrink(boolean small) {
            if (small == shrunk) return;
            shrunk = small;
            animate();
            label(!small);
        }

        /** Each tab's width as the app had it, and as it was drawn then. */
        private final WeakHashMap<View, int[]> natural = new WeakHashMap<>();

        /** Narrower or a little wider tabs, so the floating bar follows the width slider; never cuts a word. */
        private void widen(int value, float tall) {
            if (tabs == null || docked) return;
            for (int i = 0; i < tabs.getChildCount(); i++) {
                if (!(tabs.getChildAt(i) instanceof TextView)) continue;
                TextView tab = (TextView) tabs.getChildAt(i);
                ViewGroup.LayoutParams params = tab.getLayoutParams();
                int[] own = natural.get(tab);
                if (own == null) {
                    if ((value == OWN_WIDTH && tall == 1) || tab.getWidth() == 0) continue;
                    natural.put(tab, own = new int[]{params.width, tab.getWidth(), tab.getPaddingLeft(), tab.getPaddingRight(),
                            params.height, tab.getHeight()});
                }
                // The tab sizes itself around its word; only the room beside the word changes.
                int width = own[0];
                int left = own[2];
                int right = own[3];
                if (value != OWN_WIDTH) {
                    width = ViewGroup.LayoutParams.WRAP_CONTENT;
                    int by = (int) ((value - OWN_WIDTH) * 0.2f * dp);
                    left = Math.max((int) (4 * dp), left + by);
                    right = Math.max((int) (4 * dp), right + by);
                }
                int high = tall == 1 ? own[4] : Math.round(own[5] * tall);
                if (params.width != width || params.height != high || tab.getPaddingLeft() != left
                        || tab.getPaddingRight() != right) {
                    params.height = high;
                    tab.setMinimumHeight(0);
                    tab.setMinHeight(0);
                    tab.setPadding(left, tab.getPaddingTop(), right, tab.getPaddingBottom());
                    params.width = width;
                    tab.setLayoutParams(params);
                }
            }
        }

        /** Words on the tabs, or icons alone. Re-applied while small, as the app redraws its selected tab. */
        private void label(boolean words) {
            for (int i = 0; i < tabs.getChildCount(); i++) {
                View child = tabs.getChildAt(i);
                if (!(child instanceof TextView)) {
                    if (docked && child instanceof ViewGroup) bare((ViewGroup) child, words);
                    continue;
                }
                TextView tab = (TextView) child;
                ViewGroup.LayoutParams params = tab.getLayoutParams();
                Object saved = kept.get(tab);
                if (words) {
                    if (!(saved instanceof Saved)) continue;
                    Saved s = (Saved) saved;
                    tab.setTextColor(s.colors);
                    tab.setForeground(s.foreground);
                    params.width = s.width;
                    tab.setLayoutParams(params);
                    tab.setCompoundDrawablesRelative(s.icons[0], s.icons[1], s.icons[2], s.icons[3]);
                    kept.remove(tab);
                } else {
                    if (!(saved instanceof Saved)) {
                        saved = new Saved(tab.getTextColors(), params.width, tab.getForeground(),
                                tab.getCompoundDrawablesRelative().clone());
                        kept.put((TextView) tab, (Saved) saved);
                    }
                    int ink = ((Saved) saved).colors.getDefaultColor();
                    if (!(tab.getForeground() instanceof Glyph)) {
                        tab.setForeground(new Glyph(tab, i, ink, dp));
                        tab.setForegroundGravity(Gravity.FILL);
                    }
                    if (tab.getCurrentTextColor() != 0) tab.setTextColor(0);
                    Drawable[] icons = tab.getCompoundDrawablesRelative();
                    for (Drawable icon : icons) {
                        if (icon == null) continue;
                        // Kept as the app last set them, so the words come back with the right icon.
                        System.arraycopy(icons, 0, ((Saved) saved).icons, 0, 4);
                        tab.setCompoundDrawablesRelative(null, null, null, null);
                        break;
                    }
                    int narrow = (int) (52 * dp);
                    if (params.width != narrow) {
                        params.width = narrow;
                        tab.setLayoutParams(params);
                    }
                }
            }
        }

        /** A Material item without its label: the icon alone, in the middle. */
        private void bare(ViewGroup item, boolean words) {
            int labels = item.getResources().getIdentifier(
                    over ? "slim_notification_badge_label" : "navigation_bar_item_labels_group", "id",
                    item.getContext().getPackageName());
            int box = item.getResources().getIdentifier(
                    over ? "slim_notification_badge_icon" : "navigation_bar_item_icon_container", "id",
                    item.getContext().getPackageName());
            View text = labels == 0 ? null : item.findViewById(labels);
            View icon = box == 0 ? null : item.findViewById(box);
            if (text != null) text.setVisibility(words ? View.VISIBLE : View.INVISIBLE);
            if (icon != null) {
                icon.setTranslationY(words ? 0 : (item.getHeight() - icon.getHeight()) / 2f - icon.getTop());
            }
        }

        // endregion

        // region Drawing

        /** Records what lies under the bar into a node the bar draws through the blur and the lens. */
        private void record() {
            if (Build.VERSION.SDK_INT < 31) return;
            Context context = surface.getContext();
            int w = surface.getWidth();
            int h = surface.getHeight();
            int margin = (int) (40 * dp);
            RenderNode target = (RenderNode) node;
            if (target == null) node = target = new RenderNode("loki-glass");
            target.setPosition(-margin, -margin, w + margin, h + margin);

            List<View> path = new ArrayList<>();
            for (View v = surface; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
                path.add(0, v);
            }
            surface.getLocationInWindow(mine);
            Canvas canvas = target.beginRecording();
            try {
                canvas.drawColor(night(context) ? 0xFF000000 : 0xFFFFFFFF);
                for (int level = 0; level + 1 < path.size(); level++) {
                    ViewGroup parent = (ViewGroup) path.get(level);
                    Drawable behind = parent.getBackground();
                    if (behind != null && level > 0) {
                        parent.getLocationInWindow(theirs);
                        canvas.save();
                        canvas.translate(theirs[0] - mine[0] + margin, theirs[1] - mine[1] + margin);
                        behind.draw(canvas);
                        canvas.restore();
                    }
                    int stop = parent.indexOfChild(path.get(level + 1));
                    for (int i = 0; i < stop; i++) {
                        View sibling = parent.getChildAt(i);
                        if (sibling.getVisibility() != View.VISIBLE || sibling.getAlpha() == 0f
                                || sibling.getWidth() == 0) {
                            continue;
                        }
                        sibling.getLocationInWindow(theirs);
                        canvas.save();
                        canvas.translate(theirs[0] - mine[0] + margin - sibling.getScrollX(),
                                theirs[1] - mine[1] + margin - sibling.getScrollY());
                        sibling.draw(canvas);
                        canvas.restore();
                    }
                }
            } finally {
                target.endRecording();
            }

            float blur = value(context, 1) * dp;
            RenderEffect effect = blur > 0 ? RenderEffect.createBlurEffect(blur, blur, Shader.TileMode.CLAMP) : null;
            if (Build.VERSION.SDK_INT >= 33) effect = lens(context, effect, margin, w, h);
            target.setRenderEffect(effect);
        }

        private RenderEffect lens(Context context, RenderEffect blurred, int margin, int w, int h) {
            RuntimeShader lens = (RuntimeShader) shader;
            if (lens == null) shader = lens = new RuntimeShader(SHADER);
            lens.setFloatUniform("origin", margin, margin);
            lens.setFloatUniform("size", w, h);
            lens.setFloatUniform("radius", radius(context, h));
            lens.setFloatUniform("band", Math.min(value(context, 3) / 100f * 28 * dp, h / 2f));
            lens.setFloatUniform("bend", value(context, 4) / 100f * 30 * dp);
            lens.setFloatUniform("fringe", value(context, 5) / 100f * 0.35f);
            lens.setFloatUniform("depth", value(context, 6) / 100f);
            RenderEffect bent = RenderEffect.createRuntimeShaderEffect(lens, "content");
            return blurred == null ? bent : RenderEffect.createChainEffect(bent, blurred);
        }

        private float radius(Context context, int height) {
            return Math.min(value(context, 0) * dp, height / 2f);
        }

        private static boolean night(Context context) {
            return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    == Configuration.UI_MODE_NIGHT_YES;
        }

        @Override
        public void draw(Canvas canvas) {
            Context context = surface.getContext();
            Rect b = getBounds();
            float r = radius(context, b.height());
            boolean night = night(context);
            clip.reset();
            clip.addRoundRect(b.left, b.top, b.right, b.bottom, r, r, Path.Direction.CW);
            canvas.save();
            canvas.clipPath(clip);
            boolean seeThrough = Build.VERSION.SDK_INT >= 31 && node != null && canvas.isHardwareAccelerated();
            if (seeThrough) canvas.drawRenderNode((RenderNode) node);
            // Without the blur the tint carries the text on its own, so it stays near solid.
            int alpha = seeThrough ? value(context, 2) * 255 / 100 : 235;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor((alpha << 24) | (night ? 0x1C1C20 : 0xF4F4F8));
            canvas.drawRect(b, paint);
            canvas.restore();

            float depth = value(context, 6) / 100f;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp);
            paint.setColor(((int) (depth * 110) << 24) | 0xFFFFFF);
            canvas.drawRoundRect(b.left + dp / 2, b.top + dp / 2, b.right - dp / 2, b.bottom - dp / 2, r, r, paint);
            paint.setStyle(Paint.Style.FILL);

            if (target.isEmpty()) {
                pill.setEmpty();
                return;
            }
            if (pill.isEmpty()) pill.set(target);
            pill.set(step(pill.left, target.left), step(pill.top, target.top),
                    step(pill.right, target.right), step(pill.bottom, target.bottom));
            paint.setColor(night ? 0x30FFFFFF : 0x1C000000);
            float pr = Math.min(r, pill.height() / 2);
            canvas.drawRoundRect(pill, pr, pr, paint);
            if (!pill.equals(target)) surface.postInvalidateOnAnimation();
        }

        private static float step(float from, float to) {
            return Math.abs(to - from) < 1f ? to : from + (to - from) * 0.28f;
        }

        @Override
        public void getOutline(Outline outline) {
            Rect b = getBounds();
            outline.setRoundRect(b, radius(surface.getContext(), b.height()));
            outline.setAlpha(0.6f);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        // endregion
    }

    /** How a docked bar was before it was lifted. */
    private static final class Dock {
        final int left;
        final int right;
        final int bottom;
        final int height;
        final int page;
        int inset;
        /** The bar's own height, without the room for the navigation bar. */
        int natural;
        /** The height the row of items asked for. */
        int row;

        Dock(ViewGroup.MarginLayoutParams params, View bar, int page) {
            left = params.leftMargin;
            right = params.rightMargin;
            bottom = params.bottomMargin;
            height = params.height;
            this.page = page;
            inset = bar.getPaddingBottom();
            // Taken now, before the padding goes: the height still includes it.
            natural = bar.getHeight() - inset;
        }
    }

    private static final class Saved {
        final ColorStateList colors;
        final int width;
        final Drawable foreground;
        final Drawable[] icons;

        Saved(ColorStateList colors, int width, Drawable foreground, Drawable[] icons) {
            this.colors = colors;
            this.width = width;
            this.foreground = foreground;
            this.icons = icons;
        }
    }

    /** The icon a tab shows without its word: photo, collections (two cards) or create (a spark). */
    private static final class Glyph extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int kind;
        private final float dp;
        private final TextView tab;

        Glyph(TextView tab, int index, int color, float dp) {
            this.tab = tab;
            String word = String.valueOf(tab.getText());
            this.kind = word.startsWith("Home") ? 8 : word.startsWith("Groups") ? 3 : word.startsWith("Friends") ? 4 : word.startsWith("Activity") ? 5
                    : word.startsWith("Account") ? 6
                    : word.startsWith("Network") ? 4 : word.startsWith("Post") ? 2 : word.startsWith("Alerts") ? 5
                    : word.startsWith("Jobs") ? 7 : index == 0 ? 0 : word.startsWith("Create") || index >= 4 ? 2 : 1;
            this.dp = dp;
            paint.setColor(color);
            paint.setStrokeWidth(1.8f * dp);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStyle(Paint.Style.STROKE);
        }

        @Override
        public void draw(Canvas canvas) {
            canvas.save();
            // The tab's size now: the foreground's bounds can still be those of the wide tab.
            canvas.translate(tab.getScrollX() + tab.getWidth() / 2f - 11 * dp,
                    tab.getScrollY() + tab.getHeight() / 2f - 11 * dp);
            canvas.scale(dp, dp);
            paint.setStrokeWidth(1.8f);
            Path path = new Path();
            if (kind == 0) {
                path.addRoundRect(2, 2, 20, 20, 3, 3, Path.Direction.CW);
                path.moveTo(5, 16);
                path.lineTo(9, 11);
                path.lineTo(12, 14.5f);
                path.lineTo(14, 12);
                path.lineTo(17, 16);
            } else if (kind == 1) {
                path.addRoundRect(2, 6, 16, 20, 3, 3, Path.Direction.CW);
                path.moveTo(6, 2.5f);
                path.lineTo(17, 2.5f);
                path.quadTo(19.5f, 2.5f, 19.5f, 5);
                path.lineTo(19.5f, 16);
            } else if (kind == 3 || kind == 4) {
                float x = kind == 3 ? 8 : 11;
                path.addCircle(x, 7, 3.5f, Path.Direction.CW);
                path.moveTo(x - 6.5f, 19);
                path.quadTo(x - 6.5f, 13, x, 13);
                path.quadTo(x + 6.5f, 13, x + 6.5f, 19);
                path.close();
                if (kind == 3) {
                    path.moveTo(14, 4);
                    path.quadTo(18, 5, 17, 9);
                    path.quadTo(16.5f, 10.5f, 14.5f, 10.5f);
                    path.moveTo(17, 14);
                    path.quadTo(21, 15, 21, 19);
                }
            } else if (kind == 5) {
                path.addRoundRect(3, 3, 19, 19, 2, 2, Path.Direction.CW);
                path.moveTo(5.5f, 14);
                path.lineTo(9, 9);
                path.lineTo(12.5f, 13);
                path.lineTo(16.5f, 8);
            } else if (kind == 8) {
                path.moveTo(3, 10);
                path.lineTo(11, 3);
                path.lineTo(19, 10);
                path.lineTo(19, 19);
                path.lineTo(3, 19);
                path.close();
            } else if (kind == 7) {
                path.addRoundRect(3, 7, 19, 18, 2, 2, Path.Direction.CW);
                path.moveTo(8, 7);
                path.lineTo(8, 4);
                path.lineTo(14, 4);
                path.lineTo(14, 7);
                path.moveTo(3, 12);
                path.lineTo(19, 12);
            } else if (kind == 6) {
                path.addCircle(11, 11, 9, Path.Direction.CW);
                path.addCircle(11, 8.5f, 3, Path.Direction.CW);
                path.moveTo(5, 17.5f);
                path.quadTo(11, 11.5f, 17, 17.5f);
            } else {
                path.moveTo(11, 2);
                path.quadTo(12.5f, 9.5f, 20, 11);
                path.quadTo(12.5f, 12.5f, 11, 20);
                path.quadTo(9.5f, 12.5f, 2, 11);
                path.quadTo(9.5f, 9.5f, 11, 2);
                path.close();
            }
            canvas.drawPath(path, paint);
            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
