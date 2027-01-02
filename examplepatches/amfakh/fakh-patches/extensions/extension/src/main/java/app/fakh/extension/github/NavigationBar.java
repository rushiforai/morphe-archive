/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.app.Activity;
import android.os.Build;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.RectF;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import app.fakh.extension.shared.Features;
import app.fakh.extension.shared.GlassCapsule;
import app.fakh.extension.shared.GlassTabs;
import app.fakh.extension.shared.SlidingPill;
import app.fakh.extension.shared.TabSlide;
import app.fakh.extension.shared.AppRuntime;

/**
 * Shapes GitHub's bottom bar, a Compose NavigationBar inside the {@code navigation_bar} ComposeView: whether its
 * tabs show a label, and the glass look, drawn by the shared {@link GlassCapsule} behind the ComposeView while the
 * Compose container turns transparent. Both are read from the settings.
 */
@SuppressWarnings("unused")
public final class NavigationBar {
    public static final String GLASS = "fakh_glass_navbar";
    public static final String HIDE_NAV_BAR_LABELS = "fakh_hide_nav_labels";
    public static final String SMALLER = "fakh_smaller_navbar";
    /** The Liquid Glass switch, on until turned off: the settings row shows it on before it is ever saved. */
    public static final String LIQUID = "fakh_liquid_glass";
    private static final float LANDSCAPE_HEIGHT_DP = 272f;
    public static final String NAV_RIGHT = "fakh_nav_right";
    /** Prefix of the switch that hides each tab, which {@link ChoiceSheets} sets from the tab sheet. */
    static final String HIDE_TAB = "fakh_hide_tab_";
    /** The tabs after Home in the order the user dragged them to, as label names joined by commas. */
    static final String TAB_ORDER = "fakh_tab_order";
    /** The name of the label of the Home tab. */
    static final String HOME_TAB = "menu_home";
    /** Every tab the app lists, before the hidden ones are dropped, for the sheet. */
    static List<Object> allTabs = new ArrayList<>();

    private static final int SIDE_MARGIN_DP = 12;
    private static final int INNER_PADDING_DP = 8;
    private static final int VERTICAL_MARGIN_DP = 6;
    /** Opaque enough to hide the text behind the bar, as on LinkedIn. */
    private static final float FILL_ALPHA = 0.85f;
    /** Height of the tabs without and with a label, lower than Material 3's 80dp so the pill isn't a tall block. */
    private static final int ICON_ONLY_HEIGHT_DP = 56;
    private static final int LABELED_HEIGHT_DP = 56;
    /** Space the bar keeps between its tabs. */
    private static final int TAB_GAP_DP = 8;
    /** The tabs the bar shows, in order; empty until the app lists them. */
    private static List<Object> shownTabs = new ArrayList<>();
    /** How far the pill stays in from the capsule's edges, and how far past its tab it reaches on either side. */
    private static final int PILL_INSET_DP = 4;
    private static final int PILL_GROW_DP = 4;
    /** The rail's tabs are 56dp squares, 4dp apart, centered in the rail; smaller when that many do not fit. */
    private static final int RAIL_TAB_DP = 56;
    private static final int RAIL_GAP_DP = 4;
    /** Space the rail keeps above its first tab and below its last. */
    private static final int RAIL_EDGE_DP = 8;

    /** The click lambda each tab was last drawn with, by its position in {@link #shownTabs}. */
    private static final java.util.Map<Integer, Object> tabClicks = new java.util.HashMap<>();
    /** Whether a tab was drawn since the last time the pill was placed. */
    private static boolean drawn;
    /** Which of the tabs of the portrait bar is selected. */
    private static int selectedIndex = -1;
    /** The pill behind the selected tab, or null while the bar is not glass. */
    private static SlidingPill slider;
    private static View pillBar;
    /** Whether the bar is the landscape rail, whose pill slides from top to bottom. */
    private static boolean vertical;

    /** The color of the page behind the bar, which the capsule takes so it blends in; 0 until it is read. */
    private static int pageColor;

    /** The container color the bar had before it turned transparent. */
    private static int barColor = Color.DKGRAY;
    private static GlassCapsule capsule;

    private NavigationBar() {
    }

    /** Injected before the call that draws a tab: its label composable, or null while labels are hidden. */
    public static Object label(Object label) {
        return Features.on(HIDE_NAV_BAR_LABELS) ? null : label;
    }

    /**
     * Injected before the divider above the bar is drawn: under glass its colors are the 0 the app passes, which is
     * transparent, instead of its defaults, so no line crosses the top of the capsule.
     *
     * @param defaults the bits of the parameters the divider takes its default for
     * @return {@code defaults}, without the bits of its background and line colors under glass
     */
    public static int dividerDefaults(int defaults) {
        return glass() ? defaults & ~6 : defaults;
    }

    /**
     * Injected at the start of the NavigationBar composable: the container color, which is transparent while the
     * glass look is on so the capsule behind the ComposeView shows through.
     *
     * @param color the container color as a packed Compose Color
     * @return the color to draw
     */
    public static long containerColor(long color) {
        if (!glass()) return color;
        barColor = (int) (color >>> 32);
        if (capsule != null && pageColor == 0) capsule.setColor(barColor);
        return 0L;
    }

    /**
     * Injected before each tab is drawn. A tab is told apart by the tab of the list its click lambda holds, so the
     * position of the selected one is known even when only some of the tabs are drawn again, or drawn with a new
     * icon, as when a popup over a tab goes away. The label is the accessibility action of the selected tab, not its
     * text. The pill behind the selected tab is drawn by the capsule, which slides it between tabs.
     */
    public static void tab(boolean selected, Object onClick, Object icon, Object modifier, Object onLongClick, String label) {
        if (slider == null || pillBar == null || onClick == null || !glass()) return;
        int index = position(onClick);
        if (index < 0) return;
        tabClicks.put(index, onClick);
        if (!drawn) pillBar.post(NavigationBar::finishDraw);
        drawn = true;
        if (selected) selectedIndex = index;
    }

    /**
     * The size of each rail tab: 56dp, or less when that many tabs would not fit in the rail.
     *
     * @param railDp the height of the rail, in dp
     * @param count how many tabs the rail shows
     * @return the side of each tab, in dp
     */
    private static float railTabDp(float railDp, int count) {
        if (count <= 0 || railDp <= 0) return RAIL_TAB_DP;
        return Math.min(RAIL_TAB_DP, (railDp - 2 * RAIL_EDGE_DP - (count - 1) * RAIL_GAP_DP) / count);
    }

    /**
     * Injected where the landscape rail sizes each tab, a 56dp square. Six tabs do not fit a phone's landscape
     * rail at that size, and the last ones would be squeezed, so every tab shrinks until all of them fit. The rail's
     * height is the bar's once it is laid out, the screen's before.
     *
     * @param size the side the app gives the tab, in dp
     * @return the side that lets every tab fit
     */
    public static float railTabSize(float size) {
        View bar = pillBar;
        float railDp = vertical && bar != null && bar.getHeight() > 0
                ? bar.getHeight() / bar.getResources().getDisplayMetrics().density
                : AppRuntime.application().getResources().getConfiguration().screenHeightDp;
        return Math.min(size, railTabDp(railDp, shownTabs.size()));
    }

    /** Injected before each tab of the landscape rail is drawn, which takes no label. */
    public static void railTab(boolean selected, Object onClick, Object icon) {
        tab(selected, onClick, icon, null, null, null);
    }

    /** The position in {@link #shownTabs} of the tab the click lambda opens, or -1 when it holds none. */
    private static int position(Object onClick) {
        for (Field field : onClick.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            try {
                field.setAccessible(true);
                int index = shownTabs.indexOf(field.get(onClick));
                if (index >= 0) return index;
            } catch (IllegalAccessException ignored) {
            }
        }
        return -1;
    }

    /** Places the pill once the tabs of a frame are drawn. */
    private static void finishDraw() {
        drawn = false;
        syncPill();
    }

    /**
     * Injected before GitHub copies a tab label's text style, whose color would win over the label's content color.
     * On the glass bar the copy takes an unspecified color instead, so the label shows its content color: the accent
     * on the selected tab and gray on the others, like the icons.
     *
     * @param mask which of the copy's arguments keep the style's own value; bit 0 is the color
     * @return the mask, with the color taken from the arguments while the bar is glass
     */
    public static int labelStyleMask(int mask) {
        int result = glass() ? mask & ~1 : mask;
        return smaller() ? result & ~2 : result;
    }

    /** Smaller label font size (10sp) when the smaller navigation bar is enabled. */
    public static long labelFontSize(long fontSize) {
        return smaller() ? 0x141200000L : fontSize;
    }

    /** The indicator the app draws behind the selected tab: none where the capsule draws its own pill. */
    public static long indicatorColor(long color) {
        return slider == null || !glass() ? color : 0L;
    }

    /**
     * The space Material 3 puts between a tab's icon indicator and its label, in dp: none on the glass bar, or -2dp on
     * the smaller bar to offset the indicator's own 4dp bottom padding so the label sits closer to the icon.
     */
    public static float labelGap(float gap) {
        if (smaller()) return -2f;
        return slider != null && glass() ? 0f : gap;
    }

    /** The ripple a pressed tab shows behind its icon, or none on the glass bar, where the pill marks the tab. */
    public static Object tabIndication(Object indication) {
        return slider == null || !glass() ? indication : null;
    }

    /**
     * Moves the pill to the selected tab: on the portrait bar the tabs share its padded width, 8dp apart; on the
     * rail they are stacked in its middle.
     */
    private static void syncPill() {
        if (slider == null || selectedIndex < 0) return;
        float[] span = span(selectedIndex);
        if (span != null) slider.select(span[0], span[1]);
    }

    /** Where tab {@code index} spans along the bar, or down the rail; null before the bar is laid out. */
    private static float[] span(int index) {
        View bar = pillBar;
        int count = shownTabs.size();
        if (bar == null || count == 0 || index < 0) return null;
        float density = bar.getResources().getDisplayMetrics().density;
        if (vertical) {
            float tab = railTabDp(bar.getHeight() / density, count) * density;
            float step = tab + RAIL_GAP_DP * density;
            float top = (bar.getHeight() - count * step + RAIL_GAP_DP * density) / 2 + index * step;
            return new float[] {top, top + tab};
        }
        float region = bar.getWidth();
        if (region <= 0) return null;
        float gap = TAB_GAP_DP * density;
        float width = (region - gap * (count - 1)) / count;
        float left = index * (width + gap);
        return new float[] {left, left + width};
    }

    /** The tabs for {@link TabSlide}: spans from {@link #span}, opened through their own click lambda. */
    private static final TabSlide.Tabs SLIDE_TABS = new TabSlide.Tabs() {
        @Override
        public int count() {
            return shownTabs.size();
        }

        @Override
        public float start(int index) {
            float[] span = span(index);
            return span == null ? 0 : span[0];
        }

        @Override
        public float end(int index) {
            float[] span = span(index);
            return span == null ? 0 : span[1];
        }

        @Override
        public int selected() {
            return selectedIndex;
        }

        @Override
        public void open(int index) {
            Object click = tabClicks.get(index);
            if (click == null) return;
            // A Kotlin () -> Unit, called as a tap on the tab would. R8 renames invoke() along with Kotlin's
            // Function0, so it is the lambda's one method that takes nothing and returns an Object.
            for (java.lang.reflect.Method invoke : click.getClass().getDeclaredMethods()) {
                if (invoke.getParameterTypes().length != 0 || invoke.getReturnType() != Object.class
                        || Modifier.isStatic(invoke.getModifiers())) continue;
                try {
                    invoke.setAccessible(true);
                    invoke.invoke(click);
                } catch (ReflectiveOperationException ignored) {
                }
                return;
            }
        }
    };

    /** The color of the background the landscape rail draws behind itself: none while the bar is glass. */
    public static long railBackground(long color) {
        return glass() ? 0L : color;
    }

    /** Whether the activities are watched for their bottom bar. */
    private static boolean watching;

    /**
     * Injected at the start of every activity's attachBaseContext by the glass and landscape position patches: from
     * then on each activity that comes to the front has its bottom bar shaped by {@link #install}.
     *
     * @param base the activity's base context, which reaches the application
     */
    public static void watch(Context base) {
        if (watching || !(base.getApplicationContext() instanceof Application)) return;
        watching = true;
        ((Application) base.getApplicationContext()).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                install(activity);
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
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
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    /** Called when an activity comes to the front: gives its bottom bar the capsule. */
    static void install(Activity activity) {
        boolean glass = glass();
        boolean right = Features.on(NAV_RIGHT);
        boolean small = smaller();
        int bottomMargin = bottomMarginDp();
        if (!glass && !right && !small && bottomMargin == 0) return;
        boolean portrait = activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT;
        View bar = activity.findViewById(activity.getResources().getIdentifier(
                "navigation_bar", "id", activity.getPackageName()));
        if (bar == null || bar.getTag(bar.getId()) != null) return;
        bar.setTag(bar.getId(), Boolean.TRUE);
        if (portrait) {
            bar.setTranslationY(-Math.round(bottomMargin * bar.getResources().getDisplayMetrics().density));
        }
        if (!portrait) {
            slider = null;
            pillBar = null;
            if (right) moveRight(activity, bar);
            if (glass) installLandscapeGlass(activity, bar);
            return;
        }
        float density = bar.getResources().getDisplayMetrics().density;
        if (!glass) {
            ViewGroup.LayoutParams size = bar.getLayoutParams();
            size.height = Math.round((Features.on(HIDE_NAV_BAR_LABELS) ? 48 : 52) * density) + bar.getPaddingBottom();
            bar.setLayoutParams(size);
            return;
        }
        int vertical = Math.round((small ? 4 : VERTICAL_MARGIN_DP) * density);
        bar.setPadding(0, vertical, 0, vertical);
        // The tabs are at least 80dp tall; a bar that is shorter clamps them and centers the icon and label.
        int heightDp = small ? (Features.on(HIDE_NAV_BAR_LABELS) ? 42 : 46)
                : (Features.on(HIDE_NAV_BAR_LABELS) ? ICON_ONLY_HEIGHT_DP : LABELED_HEIGHT_DP);
        ViewGroup.LayoutParams size = bar.getLayoutParams();
        size.height = Math.round(heightDp * density) + 2 * vertical;
        bar.setLayoutParams(size);
        GlassCapsule.clearSystemBar(activity);
        reachGestureArea(activity, bar, vertical, size.height);
        capsule = new GlassCapsule(barColor, density, new GlassCapsule.Layout() {
            private final RectF shape = new RectF();

            @Override
            public boolean capsule(RectF out) {
                // The capsule spans the ComposeView, with vertical margins around the tabs.
                out.set(0, bar.getPaddingTop(),
                        bar.getWidth(),
                        bar.getHeight() - bar.getPaddingBottom());
                return out.height() > 0;
            }

            @Override
            public boolean pill(RectF out) {
                if (slider == null || !slider.has() || !capsule(shape)) return false;
                // The whole tab, icon and label, a little wider than the tab, with a thin rim of the capsule all around.
                float inset = (small ? 3 : PILL_INSET_DP) * density;
                float grow = PILL_GROW_DP * density;
                float center = (slider.start() + slider.end()) / 2;
                float half = Math.min((slider.end() - slider.start()) / 2 + grow,
                        Math.min(center - shape.left - inset, shape.right - inset - center));
                out.set(center - half, shape.top + inset, center + half, shape.bottom - inset);
                return true;
            }
        }, FILL_ALPHA);
        bar.setBackground(capsule);
        capsule.setLiquid(Features.on(LIQUID));
        capsule.setBevel(true);
        startPill(bar, false);
        matchPage(activity);
        // The bar floats over the screen like a glass bar should: the screen above it reaches down behind it.
        bar.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (!(v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) || v.getHeight() == 0) return;
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            fitWidth(v);
            syncPill();
            if (params.topMargin == -v.getHeight()) return;
            params.topMargin = -v.getHeight();
            v.setLayoutParams(params);
        });
        // The lists of the screen scroll behind the bar; their last item has to be able to come out above it.
        View host = activity.findViewById(activity.getResources().getIdentifier(
                "nav_host_fragment", "id", activity.getPackageName()));
        if (host != null) {
            host.getViewTreeObserver().addOnGlobalLayoutListener(
                    () -> padScrollers(host, host, bar.isShown() ? bar.getHeight() : 0));
        }
    }

    /**
     * Lets the screen reach the bottom edge of the display. The app pads its main container by the system navigation
     * bar, so its background shows as a strip under the glass bar, and it pads it again while a list scrolls. The
     * container's own insets listener takes that over: it pads by the status bar and the cutout, and at the bottom
     * only by the keyboard, while the navigation bar's height goes into the bottom padding of the bar, which keeps
     * the capsule above the gesture area while the page shows behind it.
     *
     * @param activity the activity of the bar
     * @param bar the bottom bar
     * @param vertical the bar's own top and bottom padding, in pixels
     * @param height the bar's own height, in pixels
     */
    private static void reachGestureArea(Activity activity, View bar, int vertical, int height) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return;
        View container = activity.findViewById(activity.getResources().getIdentifier(
                "main_activity_container", "id", activity.getPackageName()));
        if (container == null) return;
        container.setOnApplyWindowInsetsListener((v, insets) -> {
            android.graphics.Insets bars = insets.getInsets(android.view.WindowInsets.Type.systemBars()
                    | android.view.WindowInsets.Type.displayCutout());
            boolean keyboard = insets.isVisible(android.view.WindowInsets.Type.ime());
            int bottom = keyboard ? insets.getInsets(android.view.WindowInsets.Type.ime()).bottom : 0;
            if (v.getPaddingLeft() != bars.left || v.getPaddingTop() != bars.top || v.getPaddingRight() != bars.right
                    || v.getPaddingBottom() != bottom) {
                v.setPadding(bars.left, bars.top, bars.right, bottom);
            }
            int extra = keyboard ? 0 : bars.bottom;
            if (bar.getPaddingBottom() != vertical + extra) {
                bar.setPadding(bar.getPaddingLeft(), vertical, bar.getPaddingRight(), vertical + extra);
                ViewGroup.LayoutParams size = bar.getLayoutParams();
                size.height = height + extra;
                bar.setLayoutParams(size);
            }
            return insets;
        });
        container.requestApplyInsets();
    }

    /** Whether the view is a scrolling list: a framework one, or an androidx RecyclerView or NestedScrollView. */
    private static boolean isScroller(View view) {
        if (view instanceof android.widget.ScrollView || view instanceof android.widget.AbsListView) return true;
        for (Class<?> type = view.getClass(); type != null; type = type.getSuperclass()) {
            String name = type.getName();
            if (name.equals("androidx.recyclerview.widget.RecyclerView")
                    || name.equals("androidx.core.widget.NestedScrollView")) return true;
        }
        return false;
    }

    /** Whether the view is the ComposeView of a whole screen, as opposed to a small one inside a row. */
    private static boolean isScreenCompose(View view, int hostHeight) {
        return view.getClass().getName().equals("androidx.compose.ui.platform.ComposeView")
                && hostHeight > 0 && view.getHeight() >= hostHeight * 0.8f;
    }

    /** Tags of a screen's ComposeView: when it was last scanned for a text field, whether it had one, a rescan queued. */
    private static final int SCANNED = 0x46616b6a;
    private static final int HAS_INPUT = 0x46616b6b;
    private static final int REFRESH = 0x46616b6c;
    /** Tags of the lowest and highest semantics ids a screen was found to have, so a rescan looks only around them. */
    private static final int LOW_ID = 0x46616b6d;
    private static final int HIGH_ID = 0x46616b6e;
    /** The highest semantics id looked at in one scan; Compose numbers its nodes from 1 as they are created. */
    private static final int SCAN_IDS = 300000;

    /**
     * Whether a Compose screen has a text field in the lower part of the host. The accessibility tree is the only
     * public view of Compose's nodes, and it lists no children without a connected service, so every id up to
     * {@link #SCAN_IDS} is asked for; ids that are not in the screen answer null at once. Once a screen has a field it
     * keeps the answer, so it does not drop behind the bar when the field loses focus. The answer is kept for a
     * second, so a scrolling page does not rescan on every layout pass, and one later pass looks again.
     *
     * @param screen the screen's ComposeView
     * @param host the nav host, whose lower 40% counts as the bottom
     * @return whether a text field sits in the bottom of the screen
     */
    private static boolean hasBottomInput(View screen, View host) {
        if (Boolean.TRUE.equals(screen.getTag(HAS_INPUT))) return true;
        long now = android.os.SystemClock.uptimeMillis();
        Long scanned = (Long) screen.getTag(SCANNED);
        if (scanned != null && now - scanned < 1000) {
            if (screen.getTag(REFRESH) == null) {
                screen.setTag(REFRESH, true);
                screen.postDelayed(() -> {
                    screen.setTag(REFRESH, null);
                    screen.requestLayout();
                }, 1100);
            }
            return false;
        }
        boolean found = false;
        int nodes = 0;
        // The provider belongs to the AndroidComposeView inside the ComposeView.
        View inner = screen instanceof ViewGroup && ((ViewGroup) screen).getChildCount() > 0
                ? ((ViewGroup) screen).getChildAt(0) : screen;
        android.view.accessibility.AccessibilityNodeProvider provider = inner.getAccessibilityNodeProvider();
        if (provider != null) {
            int[] at = new int[2];
            host.getLocationOnScreen(at);
            int bottomTop = at[1] + Math.round(host.getHeight() * 0.6f);
            android.graphics.Rect bounds = new android.graphics.Rect();
            Integer low = (Integer) screen.getTag(LOW_ID);
            Integer high = (Integer) screen.getTag(HIGH_ID);
            // The first scan reads every id; the next ones the range the screen was found in, and a little past it.
            int from = low == null ? 1 : low;
            int to = high == null ? SCAN_IDS : Math.min(SCAN_IDS, high + 5000);
            int first = Integer.MAX_VALUE;
            int last = 0;
            for (int id = from; id <= to && !found; id++) {
                android.view.accessibility.AccessibilityNodeInfo node = provider.createAccessibilityNodeInfo(id);
                if (node == null) continue;
                nodes++;
                first = Math.min(first, id);
                last = Math.max(last, id);
                node.getBoundsInScreen(bounds);
                found = node.isEditable() && bounds.centerY() > bottomTop;
            }
            if (nodes > 0) {
                screen.setTag(LOW_ID, first);
                screen.setTag(HIGH_ID, high == null ? last : Math.max(high, last));
            }
        }
        screen.setTag(SCANNED, now);
        screen.setTag(HAS_INPUT, found);
        return found;
    }

    /** Tag of a lifted screen whose padded strip is already filled. */
    private static final int FILLED = 0x46616b6f;

    /**
     * Paints the strip a lifted screen leaves under its content with the screen's own background. Compose draws
     * nothing in the padding, so the window's color would show there as a band behind the glass bar. The color is read
     * from the pixel at the left edge, just above the strip, which holds the screen's background.
     *
     * @param screen the lifted ComposeView
     * @param barHeight the height of the strip, in pixels
     */
    private static void fillStrip(View screen, int barHeight) {
        if (screen.getTag(FILLED) != null || Build.VERSION.SDK_INT < Build.VERSION_CODES.O || screen.getHeight() <= barHeight) return;
        Context context = screen.getContext();
        while (context instanceof android.content.ContextWrapper && !(context instanceof Activity)) {
            context = ((android.content.ContextWrapper) context).getBaseContext();
        }
        if (!(context instanceof Activity)) return;
        screen.setTag(FILLED, true);
        int[] at = new int[2];
        screen.getLocationInWindow(at);
        int x = at[0] + 2;
        int y = at[1] + screen.getHeight() - barHeight - 6;
        android.graphics.Bitmap pixel = android.graphics.Bitmap.createBitmap(1, 1, android.graphics.Bitmap.Config.ARGB_8888);
        try {
            android.view.PixelCopy.request(((Activity) context).getWindow(), new android.graphics.Rect(x, y, x + 1, y + 1), pixel,
                    result -> {
                        if (result == android.view.PixelCopy.SUCCESS) screen.setBackgroundColor(pixel.getPixel(0, 0));
                        else screen.setTag(FILLED, null);
                    }, screen.getHandler());
        } catch (RuntimeException e) {
            screen.setTag(FILLED, null);
        }
    }

    /** Whether the view is a short, visible one whose bottom edge is the bottom edge of the host: a pinned button or bar. */
    private static boolean isBottomAnchored(View view, View host) {
        if (view.getVisibility() != View.VISIBLE || view.getHeight() == 0 || view.getHeight() >= host.getHeight() * 0.4f
                || isScroller(view)) return false;
        int bottom = view.getHeight();
        for (View v = view; v != host; v = (View) v.getParent()) {
            bottom += v.getTop();
            if (!(v.getParent() instanceof View)) return false;
        }
        return Math.abs(bottom - host.getHeight()) <= 4 * host.getResources().getDisplayMetrics().density;
    }

    /** Sets the part of a view's bottom padding that belongs to the bar, keeping the padding the app gave it. */
    private static void addBottomPadding(ViewGroup view, int extra) {
        Integer added = (Integer) view.getTag(PADDED);
        if (added == null ? extra == 0 : added == extra) return;
        int own = view.getPaddingBottom() - (added == null ? 0 : added);
        view.setClipToPadding(false);
        view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(), own + extra);
        view.setTag(PADDED, extra);
    }

    /** Tag of a scroller that already has the bar's height added to its bottom padding, with that height. */
    private static final int PADDED = 0x46616b68;
    /** Tag of a view pinned to the bottom of the screen that is lifted above the bar, with the height it is lifted by. */
    private static final int LIFTED = 0x46616b69;

    /**
     * Called by the patched Material 3 Scaffold layout with each bottom inset it places the floating button and the
     * snackbar by. While the glass bottom bar shows, raises it to the bar's height so both sit above the bar; the
     * landscape rail is beside the screen and leaves it as it is.
     *
     * @param bottom the Scaffold's bottom inset, in pixels
     * @return the inset that clears the bar, or {@code bottom} while there is no glass bar to clear
     */
    public static int scaffoldBottom(int bottom) {
        View bar = pillBar;
        if (bar == null || vertical || !glass() || !bar.isShown()) return bottom;
        return Math.max(bottom, bar.getHeight() - Math.round(bar.getTranslationY()));
    }

    static final String BOTTOM_MARGIN = "fakh_nav_bottom_margin";

    /** Returns the extra bottom margin selected in Fakh Patches, in dp. */
    public static int bottomMarginDp() {
        try {
            return Integer.parseInt(Features.text(BOTTOM_MARGIN, "0"));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    /**
     * Keeps the bottom padding of every scrolling list under {@code root} at its own padding plus the height of
     * the bar, so the content stops above the bar and does not clip when it scrolls behind it. The height follows
     * the bar, which is shorter without labels, and is 0 while the bar is hidden, which takes the padding away.
     *
     * @param host the nav host, to tell a whole-screen ComposeView from a small one and to find what is pinned to its bottom
     */
    private static void padScrollers(View root, View host, int barHeight) {
        int hostHeight = host.getHeight();
        if (isScroller(root)) {
            addBottomPadding((ViewGroup) root, barHeight);
            return;
        }
        if (isScreenCompose(root, hostHeight)) {
            // A Compose screen reaches down behind the bar; its Scaffold keeps the floating button above the bar
            // through scaffoldBottom. A screen with a text field near the bottom is lifted above the bar instead, or
            // the field would sit behind it.
            if (root instanceof ViewGroup) {
                boolean keyboard = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && root.getRootWindowInsets() != null
                        && root.getRootWindowInsets().isVisible(android.view.WindowInsets.Type.ime());
                boolean lift = barHeight > 0 && !vertical && !keyboard && hasBottomInput(root, host);
                addBottomPadding((ViewGroup) root, lift ? barHeight : 0);
                if (lift) fillStrip(root, barHeight);
            }
            return;
        }
        if (!(root instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) root;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (isBottomAnchored(child, host)) {
                // A button or bar pinned to the bottom of the screen would sit behind the glass bar; one lifted
                // before comes back down while the bar is hidden, as under the keyboard.
                if (barHeight > 0 || child.getTag(LIFTED) != null) {
                    child.setTranslationY(-barHeight);
                    child.setTag(LIFTED, barHeight);
                }
            } else {
                padScrollers(child, host, barHeight);
            }
        }
    }

    /**
     * Landscape: moves the rail from the left edge to the right one. The rail sits at the start of a
     * ConstraintLayout and the nav host fills the rest, so translating the rail to the far edge and the host
     * by the rail's width the other way swaps them without touching the (obfuscated) constraint fields.
     */
    private static void moveRight(Activity activity, View bar) {
        View host = activity.findViewById(activity.getResources().getIdentifier(
                "nav_host_fragment", "id", activity.getPackageName()));
        if (host == null || !(bar.getParent() instanceof View)) return;
        View parent = (View) bar.getParent();
        View.OnLayoutChangeListener listener = (v, l, t, r, b, ol, ot, or, ob) -> {
            int width = bar.getWidth();
            bar.setTranslationX(parent.getWidth() - bar.getLeft() - width);
            host.setTranslationX(-width);
        };
        bar.addOnLayoutChangeListener(listener);
        host.addOnLayoutChangeListener(listener);
    }

    /** Landscape: the same capsule, upright around the rail's tabs. */
    private static void installLandscapeGlass(Activity activity, View bar) {
        boolean small = smaller();
        float density = bar.getResources().getDisplayMetrics().density;
        // The rail is 80dp wide on its own (64dp when smaller); the capsule hugs it and is only as tall as the four tabs.
        bar.setPadding(0, 0, 0, 0);
        GlassCapsule.clearSystemBar(activity);
        capsule = new GlassCapsule(barColor, density, new GlassCapsule.Layout() {
            private final RectF shape = new RectF();

            @Override
            public boolean capsule(RectF out) {
                int count = shownTabs.size();
                float tab = railTabDp(bar.getHeight() / density, count);
                float contentHeight = (count > 0 ? count * (tab + RAIL_GAP_DP) - RAIL_GAP_DP : 236) * density;
                float pad = (small ? 4 : 6) * density;
                float height = Math.min(bar.getHeight() - 2 * VERTICAL_MARGIN_DP * density, contentHeight + 2 * pad);
                float top = (bar.getHeight() - height) / 2f;
                float sideInset = (small ? 14 : 8) * density;
                out.set(sideInset, top, bar.getWidth() - sideInset, top + height);
                return out.width() > 0 && out.height() > 0;
            }

            @Override
            public boolean pill(RectF out) {
                if (slider == null || !slider.has() || !capsule(shape)) return false;
                // The whole tab, a little taller than it, with a thin rim of the capsule all around.
                float inset = (small ? 3 : PILL_INSET_DP) * density;
                float grow = (small ? 1 : PILL_GROW_DP) * density;
                out.set(shape.left + inset, Math.max(shape.top + inset, slider.start() - grow),
                        shape.right - inset, Math.min(shape.bottom - inset, slider.end() + grow));
                return true;
            }
        }, FILL_ALPHA);
        bar.setBackground(capsule);
        capsule.setLiquid(Features.on(LIQUID));
        capsule.setBevel(true);
        startPill(bar, true);
        bar.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> syncPill());
        matchPage(activity);
    }

    /**
     * Gives a new bar its pill, as on the other glass bars: a wash of the wallpaper's accent with Material You, and
     * neutral gray without it. The app's own indicator is a pale container color that vanishes on the light capsule.
     */
    private static void startPill(View bar, boolean rail) {
        boolean night = app.fakh.extension.shared.MaterialYou.night(bar.getContext());
        Integer accent = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ? null : MaterialYou.system(bar.getContext(),
                night ? android.R.color.system_accent1_200 : android.R.color.system_accent1_600, night);
        if (accent != null) capsule.setAccent(accent);
        tabClicks.clear();
        drawn = false;
        selectedIndex = -1;
        vertical = rail;
        slider = capsule.slider();
        pillBar = bar;
        syncPill();
        TabSlide.install(bar, capsule, rail, SLIDE_TABS);
    }

    /**
     * Gives the capsule the color of the page: the nav host is drawn once and a pixel of its left edge, where
     * screens keep a margin, is read. The container color of the bar is a darker surface that would turn the
     * capsule gray.
     */
    private static void matchPage(Activity activity) {
        View host = activity.findViewById(activity.getResources().getIdentifier(
                "nav_host_fragment", "id", activity.getPackageName()));
        if (host == null) return;
        host.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                if (host.getWidth() == 0 || host.getHeight() == 0) return;
                host.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                host.postDelayed(() -> readPageColor(activity, host), 600);
            }
        });
    }

    /** Copies the pixel of {@code host} that {@link #matchPage} is after, and colors the capsule with it. */
    private static void readPageColor(Activity activity, View host) {
        if (!host.isAttachedToWindow()) return;
        // One pixel copied from what the window shows: drawing the page into a software canvas throws on the
        // hardware bitmaps some pages hold, such as avatars on Explore.
        int[] place = new int[2];
        host.getLocationInWindow(place);
        int x = place[0] + 2;
        int y = place[1] + host.getHeight() / 2;
        android.graphics.Bitmap pixel = android.graphics.Bitmap.createBitmap(1, 1, android.graphics.Bitmap.Config.ARGB_8888);
        try {
            android.view.PixelCopy.request(activity.getWindow(), new android.graphics.Rect(x, y, x + 1, y + 1), pixel, result -> {
                int color = pixel.getPixel(0, 0);
                if (result == android.view.PixelCopy.SUCCESS && Color.alpha(color) == 255 && capsule != null) {
                    pageColor = color;
                    capsule.setColor(color);
                }
            }, host.getHandler());
        } catch (IllegalArgumentException noSurface) {
            // The window shows nothing yet, as when a theme change rebuilds a screen behind another one. Read the
            // color once the screen is in front.
            host.getViewTreeObserver().addOnWindowFocusChangeListener(new android.view.ViewTreeObserver.OnWindowFocusChangeListener() {
                @Override
                public void onWindowFocusChanged(boolean focused) {
                    if (!focused) return;
                    host.getViewTreeObserver().removeOnWindowFocusChangeListener(this);
                    host.postDelayed(() -> readPageColor(activity, host), 600);
                }
            });
        }
    }

    private static boolean glass() {
        return Features.on(GLASS);
    }

    private static boolean smaller() {
        return Features.on(SMALLER);
    }

    /**
     * Injected at the return of the method that lists the tabs of the bar, which both the bar and the start tab
     * read: drops the tabs switched off in the sheet, and keeps them all when none would be left.
     */
    public static List<Object> tabs(List<Object> tabs) {
        tabs = new ArrayList<>(tabs);
        tabs.addAll(ExtraTab.all());
        List<String> order = java.util.Arrays.asList(Features.text(TAB_ORDER, "").split(","));
        // A stable sort: Home first, then the dragged order, then tabs the user has not placed yet.
        tabs.sort(java.util.Comparator.comparingInt(tab -> {
            String name = labelName(tab);
            int index = order.indexOf(name);
            return HOME_TAB.equals(name) ? -1 : index < 0 ? order.size() : index;
        }));
        allTabs = new ArrayList<>(tabs);
        List<Object> shown = new ArrayList<>();
        for (Object tab : tabs) {
            if (!hidden(labelName(tab))) shown.add(tab);
        }
        List<Object> result = shown.isEmpty() ? tabs : shown;
        shownTabs = result;
        return result;
    }

    /**
     * Sizes the ComposeView itself: its content does not follow the Android view's horizontal padding.
     * The capsule and the tab spans then share the same bounds as the icons.
     */
    private static void fitWidth(View bar) {
        int count = shownTabs.size();
        if (count == 0 || !(bar.getParent() instanceof View)) return;
        View parent = (View) bar.getParent();
        if (parent.getWidth() == 0) return;
        float density = bar.getResources().getDisplayMetrics().density;
        int maxTab = Features.on(HIDE_NAV_BAR_LABELS) ? GlassTabs.MAX_ICON_TAB_DP : GlassTabs.MAX_TAB_DP;
        int side = GlassTabs.sidePadding(parent.getWidth(), count, Math.round(TAB_GAP_DP * density),
                Math.round(SIDE_MARGIN_DP * density), density, maxTab);
        int width = parent.getWidth() - 2 * side + Math.round(2 * INNER_PADDING_DP * density);
        width = Math.min(width, parent.getWidth() - Math.round(2 * SIDE_MARGIN_DP * density));
        if (width <= 0) return;
        ViewGroup.LayoutParams size = bar.getLayoutParams();
        if (size.width != width) {
            size.width = width;
            bar.setLayoutParams(size);
        }
        bar.setTranslationX((parent.getWidth() - bar.getWidth()) / 2f - bar.getLeft());
    }

    /**
     * Whether the user switched the tab named [name] off; the Home tab never is, as the app starts on it. The tabs the
     * app does not have, Repositories and Stars, start off.
     */
    static boolean hidden(String name) {
        return !HOME_TAB.equals(name) && Features.value(HIDE_TAB + name, ExtraTab.LABELS.contains(name));
    }

    /**
     * The label of a tab, as a string resource id. The tab keeps it in one of its int fields, next to its icons,
     * so it is the one that names a string; 0 when none does.
     */
    static int labelId(Object tab) {
        Context context = AppRuntime.application();
        if (context == null) return 0;
        for (Class<?> type = tab.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.getType() != int.class || Modifier.isStatic(field.getModifiers())) continue;
                try {
                    field.setAccessible(true);
                    int id = field.getInt(tab);
                    if (id != 0 && "string".equals(context.getResources().getResourceTypeName(id))) return id;
                } catch (ReflectiveOperationException | Resources.NotFoundException ignored) {
                }
            }
        }
        return 0;
    }

    /** The icon of a tab, as a drawable resource id: the first of its int fields that names a drawable; 0 when none does. */
    static int iconId(Object tab) {
        Context context = AppRuntime.application();
        if (context == null) return 0;
        for (Class<?> type = tab.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.getType() != int.class || Modifier.isStatic(field.getModifiers())) continue;
                try {
                    field.setAccessible(true);
                    int id = field.getInt(tab);
                    if (id != 0 && "drawable".equals(context.getResources().getResourceTypeName(id))) return id;
                } catch (ReflectiveOperationException | Resources.NotFoundException ignored) {
                }
            }
        }
        return 0;
    }

    /** The resource name of a tab's label, such as menu_home, which names its setting across app versions. */
    static String labelName(Object tab) {
        int id = labelId(tab);
        Context context = AppRuntime.application();
        return id == 0 || context == null ? String.valueOf(tab) : context.getResources().getResourceEntryName(id);
    }
}
