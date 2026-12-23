/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Home and Search under Transparent status bar, for {@link AmoledBlack}: their pins scroll up
 * behind the header and under the clock (#56). Pinterest's layout stays: its header keeps its place
 * under the clock, its tabs and buttons take every touch there, and pull to refresh works as before.
 * Only the list of pins grows, up to the top of the page, padded by as much, so its first row rests
 * where Pinterest puts it.
 *
 * <p>A profile keeps Pinterest's layout. Its header is an app bar that folds as the page scrolls and
 * places the list below itself on every step of it. So does the page you type a search on, a short
 * list with nothing to scroll under the clock.
 */
final class AmoledListPages {
    private AmoledListPages() {}

    /**
     * How much of the page's color lies over the pins behind a header, dark pages and light. Pinterest
     * fades the Search page's own bar to the same two over a picture (14.47.0), so its words still read.
     */
    static final int NIGHT_VEIL = 153, DAY_VEIL = 204;
    /** A header's own fill while the veil stands in for it: too faint to see, and known from one Pinterest cleared. */
    private static final int CLEARED = 2;

    /** The lists that scroll, by the ids of Pinterest's views around them: Home's main feed, search results, the rest. */
    private static final String[] LISTS = {"p_recycler_view_home", "fragment_search_recycler_view", "p_recycler_view"};
    /** What a page keeps above its list or over it: Home's greeting and tabs, Search's bar, the results' filters. */
    private static final String[] HEADERS = {"home_feed_greeting_header_view", "home_feed_view_pager_tab_layout_container",
            "home_feed_view_pager_tab_layout", "header_bar", "search_header_container", "search_header_view"};

    // The ids above, read by name the first time: null or -1 before that, 0 for one this build doesn't have.
    static int[] listIds, headerIds;
    static int pager = -1;
    static int scroller = -1;

    /** The pages watched so far. */
    private static final Map<View, Page> pages = new WeakHashMap<>();

    /** See {@link AmoledBlack#listPage}. */
    static void listPage(View page) {
        try {
            HookStatus.invoked(FamilyNames.AMOLED_BLACK);
            if (!(page instanceof ViewGroup) || pages.containsKey(page)) return;
            if (listIds == null) {
                pager = AmoledPaint.id(page, "content_pager_vw");
                scroller = AmoledPaint.id(page, "recycler_adapter_view");
                headerIds = ids(page, HEADERS);
                listIds = ids(page, LISTS);
            }
            if (scroller == 0) return;
            Page watch = new Page((ViewGroup) page);
            pages.put(page, watch);
            page.addOnAttachStateChangeListener(watch);
            AmoledFrames.watchSwitches();
            if (page.isAttachedToWindow()) watch.onViewAttachedToWindow(page);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "list page", failure);
        }
    }

    private static int[] ids(View page, String[] names) {
        int[] ids = new int[names.length];
        for (int index = 0; index < names.length; index++) ids[index] = AmoledPaint.id(page, names[index]);
        return ids;
    }

    /**
     * Every page on a screen watches its frames again. Home is built once and stays for as long as
     * Pinterest does, so a switch turned on later has to find it. One with nothing to do stops on
     * its next frame: a switch that just changed may still read as it was here.
     */
    static void wake() {
        for (Map.Entry<View, Page> page : pages.entrySet()) {
            View view = page.getKey();
            if (view != null && view.isAttachedToWindow()) page.getValue().watch(view);
        }
    }

    private static boolean on() {
        return Utils.settingsReady() && Settings.TRANSPARENT_STATUS_BAR.get();
    }

    /** Whether [page] has its frames watched now. */
    static boolean watching(View page) {
        Page watch = pages.get(page);
        return watch != null && watch.observer != null;
    }

    /**
     * One page while Transparent status bar is on. Before each frame its list is given the room
     * above it: a top margin that takes it up to the page's top edge and as much padding, with the
     * views between the two no longer cutting it off. Where the page's header would hide the pins
     * again, its fill gives way to a veil of the page's color, drawn over the list and under the
     * header. The room is measured from Pinterest's own layout each time, so the list follows when
     * the header folds, a tab row comes or goes, the phone turns or the window's insets change.
     *
     * <p>Off or paused, or in a window with no inset at its top, everything goes back as Pinterest
     * had it. With the switch off, the frames stop being watched until it's turned on again.
     */
    private static final class Page implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
        private final WeakReference<ViewGroup> page;
        /** The page's list, where it has one of its own, and the pager that holds one on each of its tabs. */
        private final WeakReference<View> own;
        private final WeakReference<ViewGroup> tabs;
        private final List<WeakReference<View>> headers = new ArrayList<>();
        /** Each tab's list, as found. */
        private final Map<View, WeakReference<View>> found = new WeakHashMap<>();
        /** Each list that was given room, by Pinterest's view around it. */
        private final Map<View, Reach> reaches = new WeakHashMap<>();
        /** Each view between a list and the page that cut it off: whether it clips its children, and to its padding. */
        private final Map<ViewGroup, boolean[]> clips = new WeakHashMap<>();
        /** Each view moved under the header it comes after, with its own height over the page. */
        private final Map<View, Float> sunk = new WeakHashMap<>();
        /** Each header fill made fainter, with its alpha before, the one it was left with and the most it may have. */
        private final Map<Drawable, int[]> faded = new WeakHashMap<>();
        private ViewTreeObserver observer;

        Page(ViewGroup page) {
            this.page = new WeakReference<>(page);
            View pages = pager == 0 ? null : page.findViewById(pager);
            tabs = new WeakReference<>(pages instanceof ViewGroup ? (ViewGroup) pages : null);
            own = new WeakReference<>(pages == null ? list(page) : null);
            for (int id : headerIds) {
                View header = id == 0 ? null : page.findViewById(id);
                if (header != null) headers.add(new WeakReference<>(header));
            }
        }

        private static View list(View within) {
            for (int id : listIds) {
                View list = id == 0 ? null : within.findViewById(id);
                if (list != null) return list;
            }
            return null;
        }

        @Override public void onViewAttachedToWindow(View view) {
            // Off, a page that never had its list moved has nothing to give back either.
            if (on() || !reaches.isEmpty()) watch(view);
            else stop();
        }

        void watch(View view) {
            stop();
            observer = view.getViewTreeObserver();
            observer.addOnPreDrawListener(this);
        }

        @Override public void onViewDetachedFromWindow(View view) {
            stop();
        }

        private void stop() {
            if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
            observer = null;
        }

        @Override public boolean onPreDraw() {
            try {
                ViewGroup root = page.get();
                if (root == null) return true;
                boolean on = on();
                if (!on || !AmoledSystemBars.watched(root.getRootView())) giveBack();
                // A page behind another tab keeps what it has until it's back.
                else if (root.isShown()) reach(root);
                if (!on) stop();
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.AMOLED_BLACK, "list page frame", failure);
            }
            return true;
        }

        private void reach(ViewGroup root) {
            // The page has to start at the window's top edge, and the window to have a clock there.
            boolean under = below(root, root.getRootView()) == 0 && !AmoledPinPage.noTopInset(root);
            int most = 0;
            ViewGroup tabbed = tabs.get();
            if (tabbed == null) most = reach(root, own.get(), under);
            else for (int index = 0; index < tabbed.getChildCount(); index++) {
                View tab = tabbed.getChildAt(index);
                WeakReference<View> known = found.get(tab);
                View list = known == null ? null : known.get();
                if (list == null) {
                    list = list(tab);
                    if (list == null) continue;
                    found.put(tab, new WeakReference<>(list));
                }
                most = Math.max(most, reach(root, list, under));
            }
            int full = AmoledPaint.night(root) ? NIGHT_VEIL : DAY_VEIL;
            int alpha = most == 0 ? full : fadeHeaders(root, most, full);
            for (Map.Entry<View, Reach> reach : reaches.entrySet()) {
                if (reach.getKey() != null) reach.getValue().veil(reach.getKey(), alpha);
            }
            if (most == 0) restore();
        }

        /** Gives [list] the room above it on the page and answers how much that is, 0 for a list left as it is. */
        private int reach(ViewGroup root, View list, boolean under) {
            if (list == null) return 0;
            Reach reach = reaches.get(list);
            int room = under ? Reach.room(list, reach, root) : 0;
            if (reach == null) {
                View rows = room == 0 ? null : list.findViewById(scroller);
                if (rows == null) return 0;
                reach = new Reach(list, rows);
                reaches.put(list, reach);
            }
            if (reach.up == 0 && room > 0) open(root, list);
            reach.take(list, room);
            return room;
        }

        /**
         * Fades the fills of the page's headers and answers how strong the veil over the pins is. A
         * header above the list has the veil behind it, so its own fill goes. One Pinterest lays over
         * the list is its own veil, and where Pinterest fades that bar further, over a picture at the
         * top of Search, the strip under the clock fades with it.
         */
        private int fadeHeaders(View root, int room, int full) {
            int alpha = full;
            for (WeakReference<View> kept : headers) {
                View header = kept.get();
                Drawable fill = header == null ? null : header.getBackground();
                if (fill == null) continue;
                boolean over = header.isShown() && below(header, root) + header.getHeight() > room;
                fade(fill, over ? full : CLEARED);
                if (over) alpha = Math.min(alpha, fill.getAlpha());
            }
            return alpha;
        }

        /**
         * Lets [list] draw above the views it sits in, up to the page. A view placed after a header in
         * a column would draw over it, so it goes under.
         */
        private void open(ViewGroup root, View list) {
            View holder = (View) list.getParent();
            for (View at = holder; at instanceof ViewGroup; at = (View) at.getParent()) {
                ViewGroup group = (ViewGroup) at;
                if (!clips.containsKey(group)) clips.put(group, new boolean[] {group.getClipChildren(), group.getClipToPadding()});
                if (group != holder) group.setClipChildren(false);
                group.setClipToPadding(false);
                if (group == root || !(group.getParent() instanceof View)) return;
                if (group.getParent() instanceof LinearLayout && ((ViewGroup) group.getParent()).indexOfChild(group) > 0
                        && !sunk.containsKey(group)) {
                    sunk.put(group, group.getTranslationZ());
                    group.setTranslationZ(-1f);
                }
            }
        }

        /** Brings a header's fill down to [most] of 255. A fainter one of Pinterest's stays, and a color it sets later is caught again. */
        private void fade(Drawable fill, int most) {
            int now = fill.getAlpha();
            int[] kept = faded.get(fill);
            boolean ours = kept != null && kept[1] == now;
            if (ours ? kept[2] == most : now <= most) return;
            int before = ours ? kept[0] : now;
            fill.mutate();
            fill.setAlpha(Math.min(before, most));
            faded.put(fill, new int[] {before, fill.getAlpha(), most});
        }

        /** Every list gives its room back, and the views around it are as Pinterest had them. */
        private void giveBack() {
            for (Map.Entry<View, Reach> reach : reaches.entrySet()) {
                if (reach.getKey() == null) continue;
                reach.getValue().take(reach.getKey(), 0);
                reach.getValue().veil(reach.getKey(), 0);
            }
            restore();
        }

        private void restore() {
            for (Map.Entry<ViewGroup, boolean[]> clip : clips.entrySet()) {
                if (clip.getKey() == null) continue;
                clip.getKey().setClipChildren(clip.getValue()[0]);
                clip.getKey().setClipToPadding(clip.getValue()[1]);
            }
            clips.clear();
            for (Map.Entry<View, Float> under : sunk.entrySet()) {
                if (under.getKey() != null) under.getKey().setTranslationZ(under.getValue());
            }
            sunk.clear();
            for (Map.Entry<Drawable, int[]> fill : faded.entrySet()) {
                Drawable header = fill.getKey();
                // A color Pinterest set since is its own already.
                if (header == null || header.getAlpha() != fill.getValue()[1]) continue;
                header.setAlpha(fill.getValue()[0]);
                // A plain color multiplies the alpha it's given by its own.
                if (header.getAlpha() != fill.getValue()[0]) header.setAlpha(255);
            }
            faded.clear();
        }
    }

    /** How far below the top of [outer] Pinterest laid [view] out, or below zero when it isn't inside. */
    private static int below(View view, View outer) {
        int top = 0;
        for (View at = view; at != outer; at = (View) at.getParent()) {
            if (!(at.getParent() instanceof View)) return -1;
            top += at.getTop();
        }
        return top;
    }

    /** One list with room above it: Pinterest's own margin and padding, and what was added to each. */
    private static final class Reach {
        private final WeakReference<View> rows;
        /** Pinterest's top margin on its list view, and how far that view goes up past it. */
        private int margin;
        int up;
        /** Pinterest's top padding on the list that scrolls inside, and what was added to it. */
        private int padding, added;
        /** Whether the list that scrolls cut its rows off at its padding before. */
        private boolean cut;
        private ColorDrawable veil;

        Reach(View list, View rows) {
            this.rows = new WeakReference<>(rows);
            margin = ((ViewGroup.MarginLayoutParams) list.getLayoutParams()).topMargin;
            padding = rows.getPaddingTop();
        }

        /**
         * The room above [list] on the page, measured from where Pinterest puts it: 0 where its layout
         * isn't the one known here, the list filling a frame, or it sits too far down the page to be
         * under a header.
         */
        static int room(View list, Reach reach, View root) {
            if (!(list.getParent() instanceof FrameLayout) || !(list.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)
                    || list.getLayoutParams().height != ViewGroup.LayoutParams.MATCH_PARENT) return 0;
            View holder = (View) list.getParent();
            int top = below(holder, root);
            int margin = ((ViewGroup.MarginLayoutParams) list.getLayoutParams()).topMargin;
            int own = reach != null && margin == reach.margin - reach.up ? reach.margin : margin;
            int room = top + holder.getPaddingTop() + own;
            return top < 0 || room <= 0 || room > root.getHeight() / 2 ? 0 : room;
        }

        /**
         * Takes the list up by [room]. This frame was laid out before that, so the frame around the
         * list is laid out again right then, at the size and place it has. A list resting at its top
         * keeps resting there as its padding grows, and one the room is new to keeps its rows in place.
         */
        void take(View list, int room) {
            View scrolling = rows.get();
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) list.getLayoutParams();
            if (scrolling == null || params == null) return;
            if (params.topMargin != margin - up) {
                // Pinterest placed the list itself since.
                margin = params.topMargin;
                up = 0;
            }
            if (scrolling.getPaddingTop() != padding + added) {
                // Pinterest padded the list itself since.
                padding = scrolling.getPaddingTop();
                added = 0;
            }
            if (up == room && added == room) return;
            boolean resting = up == 0 || !scrolling.canScrollVertically(-1);
            int grew = room - added;
            if (up != room) {
                up = room;
                params.topMargin = margin - room;
                list.setLayoutParams(params);
            }
            added = room;
            scrolling.setPaddingRelative(scrolling.getPaddingStart(), padding + room, scrolling.getPaddingEnd(), scrolling.getPaddingBottom());
            if (scrolling instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) scrolling;
                if (room > 0 && group.getClipToPadding()) {
                    cut = true;
                    group.setClipToPadding(false);
                } else if (room == 0 && cut) {
                    cut = false;
                    group.setClipToPadding(true);
                }
            }
            View holder = (View) list.getParent();
            if (holder == null || holder.getWidth() == 0 || holder.getHeight() == 0) return;
            holder.measure(View.MeasureSpec.makeMeasureSpec(holder.getWidth(), View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(holder.getHeight(), View.MeasureSpec.EXACTLY));
            holder.layout(holder.getLeft(), holder.getTop(), holder.getRight(), holder.getBottom());
            if (grew > 0 && resting) scrolling.scrollBy(0, -grew);
        }

        /** Lays the page's color over the rows behind its header, at [alpha], for as far as the list goes up. */
        void veil(View list, int alpha) {
            if (up == 0) {
                if (veil != null) list.getOverlay().remove(veil);
                veil = null;
                return;
            }
            int color = pageColor(list) & 0xFFFFFF | alpha << 24;
            if (veil == null) {
                veil = new ColorDrawable(color);
                list.getOverlay().add(veil);
            } else if (veil.getColor() != color) {
                veil.setColor(color);
            }
            veil.setBounds(0, 0, list.getWidth(), up);
        }
    }

    /** The color the page shows behind its pins: the first solid one from the list outward. */
    private static int pageColor(View list) {
        for (View at = list; at != null; at = at.getParent() instanceof View ? (View) at.getParent() : null) {
            Drawable fill = at.getBackground();
            if (fill instanceof ColorDrawable && AmoledPaint.opaque(((ColorDrawable) fill).getColor())) return ((ColorDrawable) fill).getColor();
        }
        return AmoledPaint.night(list) ? Color.BLACK : Color.WHITE;
    }
}
