/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package cv.nguoiquanli.nqlpatches.extension.tuya;

import android.content.Context;
import android.graphics.RectF;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.AbsListView;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import android.widget.TabHost;
import android.widget.TabWidget;

import cv.nguoiquanli.nqlpatches.extension.tuya.shared.GlassCapsule;
import cv.nguoiquanli.nqlpatches.extension.tuya.shared.TabSlide;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Draws the bottom bar of Smart Life, Tuya Smart and BARDI (a {@link TabWidget} in the app's tab host) as a floating,
 * translucent capsule with the shared {@link GlassCapsule}. The icons and labels keep the app's own colors, and the
 * pill behind the selected tab stays neutral.
 */
public final class GlassNavigationBar {
    private static final int SIDE_MARGIN_DP = 30;
    private static final int BOTTOM_MARGIN_DP = 6;
    /** Space between the capsule and the AI ask bar above it. */
    private static final int AI_BAR_GAP_DP = 6;
    /** How opaque the AI ask bar's glass is, like the cards'. */
    private static final float AI_BAR_FILL_ALPHA = 0.92f;
    /** Room above and below the capsule for its shadow, which the bar's bounds would cut off. */
    private static final int SHADOW_DP = 1;
    /** How far the pill stays in from the capsule's edges, and how far past its tab it reaches on either side. */
    private static final int INNER_PADDING_DP = 8;
    private static final int PILL_INSET_DP = 3;
    private static final int PILL_GROW_DP = 4;

    /** The bottom padding each page's scroll view had before it was padded for the bar, by view. */
    private static final Map<View, Integer> pagePadding = new WeakHashMap<>();
    /** How far the bar reaches up into the page, from the page's bottom; 0 until the bar is laid out. */
    private static int cover;
    /** The lists the AI ask bar's controller pads, each with the bottom padding the controller gave it. */
    private static final Map<View, Integer> retreatLists = new WeakHashMap<>();
    private static int scanTick;
    /** The bottom padding the ask bar's controller is to give each list it pads. */
    private static final Map<View, Integer> retreatWant = new WeakHashMap<>();
    /** The id the AI ask bar's controller tags its lists with, or -1 until looked up. */
    private static int askBarId = -1;

    private GlassNavigationBar() {
    }

    /**
     * Injected before the home screen's root pads its bottom by the system bars: no padding while the pages reach
     * under the bar, so the page runs to the window's bottom instead of stopping on a strip of the root's background.
     *
     * @param bottom the system bars' bottom inset the app pads by
     * @return the bottom padding to use
     */
    public static int rootBottom(int bottom) {
        return Switches.pagesBehindBar() ? 0 : bottom;
    }

    /**
     * Injected at the start of the home theme's bottom padding setter, which runs on every frame.
     *
     * @param view the view being padded
     * @param padding the padding the theme gives it
     * @return the padding set for a list the pages-behind-bar logic governs, else the theme's own
     */
    public static Integer themePadding(View view, Integer padding) {
        Integer want = Switches.pagesBehindBar() ? retreatWant.get(view) : null;
        return want == null ? padding : Integer.valueOf(want);
    }

    /**
     * Injected before the AI ask bar's controller pads a list it registered, which it does on every layout of the
     * list: the padding covers the glass bar too while the pages reach under it.
     *
     * @param bottom the ask bar's height the app pads by, or 0 while the ask bar is hidden
     * @param list the list being padded
     * @return the bottom padding to use
     */
    public static int retreatBottom(int bottom, View list) {
        if (!Switches.pagesBehindBar()) return bottom;
        Integer want = retreatWant.get(list);
        return want == null ? bottom : want;
    }

    /**
     * Injected before each return of the home theme's tab content transformer, which sets the bottom margin of the
     * tab content to the bar's height on every frame; the pages reach under the bar when it sets none. Setting the
     * margin from outside would fight the theme, which puts it back on the next frame and cancels the frame's draw.
     *
     * @param margin the margin the theme wants, or null to leave it as it is
     * @return 0 while the pages reach under the bar, else {@code margin}
     */
    public static Integer tabContentMargin(Integer margin) {
        return Switches.pagesBehindBar() ? Integer.valueOf(0) : margin;
    }

    /**
     * Injected after the tab host adds a tab; only the first call installs the capsule, or the label hiding when the
     * glass is off.
     *
     * @param host the app's tab host
     */
    public static void install(TabHost host) {
        TabWidget widget = host.getTabWidget();
        if (!Switches.liquidGlass(host.getContext())) {
            // The labels switch does not depend on the glass: the plain bar loses its labels too.
            if (widget != null && Switches.hideTabLabels()) {
                widget.getViewTreeObserver().addOnPreDrawListener(() -> {
                    hideLabels(widget);
                    return true;
                });
            }
            return;
        }
        if (widget == null || widget.getBackground() instanceof GlassCapsule) return;
        Context context = host.getContext();
        float density = context.getResources().getDisplayMetrics().density;
        Selection selection = new Selection(widget, density);
        GlassCapsule capsule = new GlassCapsule(GlassCards.tint(context), density, selection);
        selection.glass = capsule;
        capsule.setShadowRings(3);
        capsule.setBevel(true);

        // The divider line above the bar has no place on a floating capsule.
        int divider = context.getResources().getIdentifier("tab_divider", "id", context.getPackageName());
        View line = divider == 0 ? null : host.findViewById(divider);
        if (line != null) line.setScaleY(0);

        // The bar keeps the app's height: its theme sets the height again on every layout, so a taller bar would
        // never settle. Only the bottom margin changes, which lifts the capsule off the screen's edge.
        setBottomMargin(widget, Math.round(BOTTOM_MARGIN_DP * density));
        boolean behind = Switches.pagesBehindBar();
        // The capsule's shadow reaches past the bar's bounds.
        if (widget.getParent() instanceof ViewGroup) ((ViewGroup) widget.getParent()).setClipChildren(false);
        GlassCapsule.clearSystemBar(context);
        widget.setBackground(capsule);
        TabSlide.install(widget, capsule, false, TabSlide.children(widget, widget));
        // The AI ask bar sits right on top of where the app's bar was; it moves up as far as the capsule was lifted,
        // plus a gap, so it doesn't cover the capsule's top edge. The app adds it after the tabs.
        int aiBar = context.getResources().getIdentifier("hometab_hey_entry_host", "id", context.getPackageName());
        boolean hideLabels = Switches.hideTabLabels();
        widget.getViewTreeObserver().addOnPreDrawListener(() -> {
            if (widget.getBackground() != capsule) widget.setBackground(capsule);
            selection.arrange();
            selection.refresh();
            if (hideLabels) hideLabels(widget);
            // With the root's padding gone, the AI ask bar is lifted over the gesture area too.
            int gesture = behind ? gestureInset(widget) : 0;
            if (behind) {
                contentUnderBar(host);
                if (retreatLists.isEmpty() && scanTick++ % 20 == 0) collectRetreat(host.getTabContentView());
                for (Map.Entry<View, Integer> page : retreatLists.entrySet()) governList(page.getKey(), page.getValue(), 0);
                for (Map.Entry<View, Integer> page : pagePadding.entrySet()) {
                    if (page.getKey() != null && isRecycler(page.getKey())) governList(page.getKey(), page.getValue(), page.getValue());
                }
            }
            float lift = -(BOTTOM_MARGIN_DP + AI_BAR_GAP_DP) * density - gesture;
            View ask = aiBar == 0 ? null : widget.getRootView().findViewById(aiBar);
            if (ask != null) {
                if (ask.getTranslationY() != lift) ask.setTranslationY(lift);
                glassAiBar(ask, density);
            }
            return true;
        });
        if (behind) {
            // After each layout, not before a draw: these change the layout, and a layout requested while the window
            // draws its first frame can leave it blank.
            widget.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
                setBottomMargin(widget, Math.round(BOTTOM_MARGIN_DP * density) + gestureInset(widget));
                behindBar(host, widget);
            });
        }
    }

    /**
     * Drops the bottom margin the tab content keeps for the bar. Done before a draw: from a global layout listener the
     * first frame of the window is never drawn.
     */
    private static void contentUnderBar(TabHost host) {
        View content = host.getTabContentView();
        ViewGroup.LayoutParams params = content == null ? null : content.getLayoutParams();
        if (!(params instanceof ViewGroup.MarginLayoutParams) || ((ViewGroup.MarginLayoutParams) params).bottomMargin == 0) return;
        ((ViewGroup.MarginLayoutParams) params).bottomMargin = 0;
        content.setLayoutParams(params);
    }

    /** Sets the bar's bottom margin when it differs, as a layout pass follows every change. */
    private static void setBottomMargin(View widget, int margin) {
        ViewGroup.LayoutParams params = widget.getLayoutParams();
        if (!(params instanceof FrameLayout.LayoutParams) || ((FrameLayout.LayoutParams) params).bottomMargin == margin) return;
        ((FrameLayout.LayoutParams) params).bottomMargin = margin;
        widget.setLayoutParams(params);
    }

    /** The height of the system navigation bar (the gesture area) at the window's bottom. */
    private static int gestureInset(View view) {
        WindowInsets insets = view.getRootWindowInsets();
        if (insets == null) return 0;
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? insets.getInsets(WindowInsets.Type.navigationBars()).bottom
                : insets.getStableInsetBottom();
    }

    /**
     * Lets the page run on behind the bar. The tab content stops above the bar by a bottom margin of the bar's height;
     * the margin goes, and each page's scroll view that reaches the bottom is padded by what the bar covers and stops
     * clipping to its padding, so its last item can still be scrolled above the bar. The strip the home screen draws
     * in the navigation bar's color over the gesture area is hidden too.
     */
    private static void behindBar(TabHost host, TabWidget widget) {
        View content = host.getTabContentView();
        if (content == null) return;
        // FamilyHomeActivity adds a plain View at the bottom of the content, elevated over everything, sized to the
        // navigation bar and filled with its color.
        View root = host.getRootView().findViewById(android.R.id.content);
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child.getClass() == View.class && child.getScaleY() != 0
                        && child.getLayoutParams() instanceof FrameLayout.LayoutParams
                        && ((FrameLayout.LayoutParams) child.getLayoutParams()).gravity == Gravity.BOTTOM) {
                    child.setScaleY(0);
                }
            }
        }
        int covered = content.getHeight() - widget.getTop();
        if (covered != cover) {
            cover = covered;
            // The ask bar's controller pads its lists again on their next layout.
            requestRetreatLayout(content);
        }
        padPages(content, content, covered);
    }

    /**
     * Sets the bottom padding of a RecyclerView under the glass bar. A list lays out rows only down to its bottom
     * padding, so rows under the bar would be missing wherever the list is not scrolled to: the padding is only there
     * once the last row is on screen, so that row can rise above the bars.
     *
     * @param list the list
     * @param base the padding the list had before the bar, or the one the ask bar's controller gave it
     * @param rest the padding the list keeps away from its end: none for a list the ask bar's controller pads, since
     *     that padding would stop rows short of the bottom
     */
    private static void governList(View list, int base, int rest) {
        if (list == null || !list.isShown()) return;
        int pad = base + cover;
        boolean wasPadded = list.getPaddingBottom() > Math.max(base, rest);
        // Padded, the list stops laying rows out short of the bottom, so a last row that is not there may only be just
        // below the fold: the padding goes once the rows end below the list's own bottom edge.
        boolean atEnd = lastItemShown(list) || (wasPadded && lowestChildBottom(list) < list.getHeight() - 8);
        int want = atEnd ? pad : rest;
        retreatWant.put(list, want);
        if (list.getPaddingBottom() == want) return;
        boolean stuck = want > list.getPaddingBottom() && !list.canScrollVertically(1);
        list.setPadding(list.getPaddingLeft(), list.getPaddingTop(), list.getPaddingRight(), want);
        // A list already at its end stays put when the room under it grows, so the last row would still sit behind the
        // bars: it glides up by the growth, once.
        if (stuck && !wasPadded) list.post(() -> {
            try {
                list.getClass().getMethod("smoothScrollBy", int.class, int.class).invoke(list, 0, pad - rest);
            } catch (ReflectiveOperationException e) {
                ((ViewGroup) list).scrollBy(0, pad - rest);
            }
        });
    }

    /** The bottom edge of the lowest child of a list. */
    private static int lowestChildBottom(View list) {
        int bottom = 0;
        ViewGroup group = (ViewGroup) list;
        for (int i = 0; i < group.getChildCount(); i++) bottom = Math.max(bottom, group.getChildAt(i).getBottom());
        return bottom;
    }

    /** Whether the last item of a RecyclerView's adapter is among its children. */
    private static boolean lastItemShown(View list) {
        try {
            Class<?> type = list.getClass();
            Object adapter = type.getMethod("getAdapter").invoke(list);
            int last = (int) adapter.getClass().getMethod("getItemCount").invoke(adapter) - 1;
            ViewGroup group = (ViewGroup) list;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                if ((int) type.getMethod("getChildAdapterPosition", View.class).invoke(list, group.getChildAt(i)) == last) return true;
            }
        } catch (ReflectiveOperationException | NullPointerException e) {
            return !list.canScrollVertically(1);
        }
        return false;
    }

    /** Remembers each list the AI ask bar's controller pads, with the padding the controller gave it. */
    private static void collectRetreat(View view) {
        if (view == null || view.getVisibility() != View.VISIBLE) return;
        if (retreatTarget(view)) {
            retreatLists.put(view, view.getPaddingBottom());
            return;
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) collectRetreat(group.getChildAt(i));
    }

    /** Lays out again the lists the AI ask bar's controller pads, so they take a new {@link #cover}. */
    private static void requestRetreatLayout(View view) {
        if (retreatTarget(view)) view.requestLayout();
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) requestRetreatLayout(group.getChildAt(i));
    }

    /** Whether the AI ask bar's controller pads {@code view}: it tags the lists it registered with the ask bar's id. */
    private static boolean retreatTarget(View view) {
        // Looked up once: asking the app's resources for an id costs far more than the walk over the pages that calls this.
        if (askBarId < 0) {
            askBarId = view.getResources().getIdentifier("hometab_hey_entry_host", "id", view.getContext().getPackageName());
        }
        return askBarId != 0 && view.getTag(askBarId) != null;
    }

    /** Pads the scroll views under {@code view} that reach the bottom of {@code content} by {@code cover}. */
    private static void padPages(View view, View content, int cover) {
        if (view.getVisibility() != View.VISIBLE || cover <= 0 || retreatTarget(view)) return;
        if (scrolls(view)) {
            int[] at = new int[2];
            int[] contentAt = new int[2];
            view.getLocationInWindow(at);
            content.getLocationInWindow(contentAt);
            if (at[1] + view.getHeight() < contentAt[1] + content.getHeight() - 1) return;
            // Once per list: a list whose padding the app sets again on every layout would fight this one forever.
            if (pagePadding.containsKey(view)) return;
            pagePadding.put(view, view.getPaddingBottom());
            ((ViewGroup) view).setClipToPadding(false);
            if (isRecycler(view)) return;
            view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(), view.getPaddingBottom() + cover);
            return;
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) padPages(group.getChildAt(i), content, cover);
    }

    /**
     * Whether a view scrolls its content vertically: a ScrollView, a list, or a RecyclerView. The RecyclerView inside
     * a ViewPager2 holds the pages, which must fill it, so it is not one: the pages' own lists are padded instead.
     */
    /** Whether a view is an AndroidX RecyclerView, whose class R8 keeps by name. */
    private static boolean isRecycler(View view) {
        for (Class<?> type = view.getClass(); type != null && type != View.class; type = type.getSuperclass()) {
            if (type.getName().equals("androidx.recyclerview.widget.RecyclerView")) return true;
        }
        return false;
    }

    private static boolean scrolls(View view) {
        if (view instanceof ScrollView || view instanceof AbsListView) return true;
        if (view.getParent() != null && view.getParent().getClass().getName().equals("androidx.viewpager2.widget.ViewPager2")) return false;
        for (Class<?> type = view.getClass(); type != null && type != View.class; type = type.getSuperclass()) {
            if (type.getName().equals("androidx.recyclerview.widget.RecyclerView")) return true;
        }
        return false;
    }

    /** Hides the text under each tab's icon and centers the icon in the tab. */
    private static void hideLabels(TabWidget widget) {
        Context context = widget.getContext();
        int title = context.getResources().getIdentifier("title", "id", context.getPackageName());
        int icon = context.getResources().getIdentifier("icon", "id", context.getPackageName());
        for (int i = 0; i < widget.getChildCount(); i++) {
            View tab = widget.getChildAt(i);
            View label = tab.findViewById(title);
            View image = tab.findViewById(icon);
            if (label == null || image == null) continue;
            label.setVisibility(View.GONE);
            image.setTranslationY((tab.getHeight() - image.getHeight()) / 2f - image.getTop());
        }
    }

    /**
     * Draws the AI ask bar's pill as the same glass as the capsule under it. The app draws the pill as a CardView; its
     * background becomes a glass capsule with no halo, as the app's own shadow layout already shades around it.
     */
    private static void glassAiBar(View ask, float density) {
        int id = ask.getResources().getIdentifier("layoutAiBar", "id", ask.getContext().getPackageName());
        View pill = id == 0 ? null : ask.findViewById(id);
        if (pill == null || pill.getBackground() instanceof GlassCapsule) return;
        // The containers around the pill paint their own background over the page, which cuts the cards in a band
        // along the ask bar's bottom edge; the pill is all that should show.
        for (View parent = (View) pill.getParent(); parent != null; parent = parent.getParent() instanceof View ? (View) parent.getParent() : null) {
            parent.setBackground(null);
            if (parent == ask) break;
        }
        GlassCapsule glass = new GlassCapsule(GlassCards.tint(pill.getContext()), density, new GlassCapsule.Layout() {
            @Override
            public boolean capsule(RectF out) {
                out.set(0, 0, pill.getWidth(), pill.getHeight());
                return out.width() > 0;
            }

            @Override
            public boolean pill(RectF out) {
                return false;
            }
        }, AI_BAR_FILL_ALPHA);
        glass.setShadowRings(0);
        glass.setBevel(true);
        pill.setBackground(glass);
    }

    /** Where the capsule and the pill behind the selected tab are, for the shared {@link GlassCapsule}. */
    private static final class Selection implements GlassCapsule.Layout {
        private final TabWidget widget;
        private final float density;
        private GlassCapsule glass;

        Selection(TabWidget widget, float density) {
            this.widget = widget;
            this.density = density;
        }

        /** Fill phone screens while keeping a visible gutter and a reach limit on tablets. */
        void arrange() {
            int count = widget.getChildCount();
            if (count == 0 || widget.getWidth() == 0) return;
            int gutter = Math.round(SIDE_MARGIN_DP * density);
            int side = Math.max(gutter, (widget.getWidth() - Math.round(600 * density)) / 2)
                + Math.round(INNER_PADDING_DP * density);
            if (widget.getPaddingLeft() != side || widget.getPaddingRight() != side) {
                widget.setPadding(side, widget.getPaddingTop(), side, widget.getPaddingBottom());
            }
        }

        /** Moves the pill to the selected tab; the tabs get their final width only after the first layout. */
        void refresh() {
            for (int i = 0; i < widget.getChildCount(); i++) {
                View tab = widget.getChildAt(i);
                if (tab.isSelected()) {
                    glass.slider().select(tab.getLeft(), tab.getRight());
                    return;
                }
            }
        }

        @Override
        public boolean capsule(RectF out) {
            int count = widget.getChildCount();
            if (count == 0) return false;
            float shadow = SHADOW_DP * density;
            out.set(widget.getChildAt(0).getLeft(), shadow, widget.getChildAt(count - 1).getRight(),
                    widget.getHeight() - shadow);
            out.inset(-Math.min(INNER_PADDING_DP * density, widget.getPaddingLeft()), 0);
            return out.width() > 0;
        }

        @Override
        public boolean pill(RectF out) {
            if (!glass.slider().has()) return false;
            float inset = (SHADOW_DP + PILL_INSET_DP) * density;
            float grow = PILL_GROW_DP * density;
            out.set(glass.slider().start() - grow, inset, glass.slider().end() + grow, widget.getHeight() - inset);
            return true;
        }
    }
}
