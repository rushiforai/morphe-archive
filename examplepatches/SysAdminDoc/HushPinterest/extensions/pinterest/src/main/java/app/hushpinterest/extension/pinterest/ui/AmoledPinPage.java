/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * A pin page under Transparent status bar, for {@link AmoledBlack}: the pin scrolls up under the
 * clock (#56). Pinterest's top inset moves from the page to its list, and the floating back button
 * bar moves down to where it was. Pages whose header stays pinned at the top keep Pinterest's layout.
 */
final class AmoledPinPage {
    private AmoledPinPage() {}

    // A pin page's ids, read by name the first time: -1 before that, 0 when this build has none.
    static int pinFrame = -1;
    static int pinContainer = -1;
    static int pinList = -1;
    static int pinScroller = -1;
    static int pinTopBar = -1;
    static int pinGradient = -1;
    static int pinOverflowStub = -1;
    static int pinOverflow = -1;

    /** The window's top inset as a test sets it, or below zero to read the window's own. */
    static int pinWindowTopForTests = -1;

    /** The pin pages watched so far. */
    private static final Map<View, PinPage> pinPages = new WeakHashMap<>();

    /** See {@link AmoledBlack#pinPage}. */
    static void pinPage(View page) {
        try {
            if (page == null || pinPages.containsKey(page)
                    || !UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.TRANSPARENT_STATUS_BAR)) return;
            if (pinFrame < 0) {
                pinFrame = AmoledPaint.id(page, "fragment_pin");
                pinContainer = AmoledPaint.id(page, "lego_closeup_container");
                pinList = AmoledPaint.id(page, "closeup_recycler_view");
                pinScroller = AmoledPaint.id(page, "recycler_adapter_view");
                pinTopBar = AmoledPaint.id(page, "closeup_floating_top_bar");
                pinGradient = AmoledPaint.id(page, "status_bar_gradient");
                pinOverflowStub = AmoledPaint.id(page, "viewstub_closeup_floating_overflow_button");
                pinOverflow = AmoledPaint.id(page, "overflow_button_container");
            }
            if (pinFrame == 0 || pinContainer == 0 || pinList == 0 || pinScroller == 0) return;
            View frame = page.findViewById(pinFrame);
            View container = frame == null ? null : frame.findViewById(pinContainer);
            View list = container == null ? null : container.findViewById(pinList);
            // The drawer a pin can open in keeps its list in a sheet of its own, and stays as it is.
            if (list == null || list.getParent() != container) return;
            PinPage watch = new PinPage(page, frame, (ViewGroup) container, list);
            pinPages.put(page, watch);
            page.addOnAttachStateChangeListener(watch);
            if (page.isAttachedToWindow()) watch.onViewAttachedToWindow(page);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "pin page", failure);
        }
    }

    /**
     * One pin page while Transparent status bar is on. Pinterest puts the status bar's height on
     * the page's top padding, or on fragment_pin's top margin under its swipe-down-to-close layout,
     * and does it again each time the window's insets come in. Before each frame that height is
     * taken off again and held by the list and the floating pieces instead, and the page is laid
     * out again right then, so that frame draws it moved. However many frames in a row the padding
     * comes back on, none of them shows the page dropped by a status bar's height with the band
     * under the clock in view (#56), and no frame is held back. Pinterest's own padding on the list
     * and margins on the pieces are kept under it. Off or paused, Pinterest's padding goes back
     * where Pinterest put it, and the list and the pieces lose what was added. In a window with no
     * inset at its top (full screen, the lower half of a split screen) Pinterest pads by nothing,
     * so nothing is held there either.
     */
    private static final class PinPage implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
        private final WeakReference<View> page, pin, list;
        private final WeakReference<ViewGroup> container;
        /** The page's top padding and fragment_pin's top margin before Pinterest added the inset. */
        private final int padTop, marginTop;
        /** What Pinterest added to each, taken off here and given to the list and the pieces. */
        private int padInset, marginInset;
        /** The list that scrolls, inside Pinterest's list view, with its own top padding and what was added to it. */
        private WeakReference<View> scroller = new WeakReference<>(null);
        private int scrollerTop, scrollerAdded;
        /** Each floating piece's layout, with its own top margin and what was added to it. */
        private final Map<ViewGroup.LayoutParams, int[]> shifted = new WeakHashMap<>();
        private ViewTreeObserver observer;

        PinPage(View page, View pin, ViewGroup container, View list) {
            this.page = new WeakReference<>(page);
            this.pin = new WeakReference<>(pin);
            this.container = new WeakReference<>(container);
            this.list = new WeakReference<>(list);
            padTop = page.getPaddingTop();
            ViewGroup.MarginLayoutParams margins = margins(pin);
            marginTop = margins == null ? 0 : margins.topMargin;
        }

        @Override public void onViewAttachedToWindow(View view) {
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
                View root = page.get();
                if (root != null && moved(root)) layOutAgain(root);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.AMOLED_BLACK, "pin page frame", failure);
            }
            return true;
        }

        /**
         * This frame was laid out before anything moved, so the page is laid out again now, at the
         * size and place it has, and the frame draws what moved. A page that is fragment_pin itself
         * has its margin placed by its parent, so the parent is laid out again instead. A page with
         * no size yet draws nothing this frame, and its first layout pass finds everything moved.
         */
        private void layOutAgain(View root) {
            View host = root;
            if (pin.get() == root && root.getParent() instanceof View) host = (View) root.getParent();
            if (host.getWidth() == 0 || host.getHeight() == 0) return;
            host.measure(View.MeasureSpec.makeMeasureSpec(host.getWidth(), View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(host.getHeight(), View.MeasureSpec.EXACTLY));
            host.layout(host.getLeft(), host.getTop(), host.getRight(), host.getBottom());
        }

        /** Moves the inset or gives it back, and answers whether anything moved. */
        private boolean moved(View root) {
            View frame = pin.get();
            if (frame == null) return false;
            ViewGroup.MarginLayoutParams margins = margins(frame);
            boolean changed = false;
            if (Utils.settingsReady() && Settings.TRANSPARENT_STATUS_BAR.get() && AmoledSystemBars.watched(root.getRootView())) {
                int pad = root.getPaddingTop() - padTop;
                int margin = margins == null ? 0 : margins.topMargin - marginTop;
                if (pad != 0 || margin != 0) {
                    // Pinterest's inset came in, the first time or again: it's taken off.
                    padInset = pad;
                    marginInset = margin;
                    if (pad != 0) topPadding(root, padTop);
                    if (margin != 0) {
                        margins.topMargin = marginTop;
                        frame.setLayoutParams(margins);
                    }
                    changed = true;
                } else if ((padInset != 0 || marginInset != 0) && noTopInset(root)) {
                    // The window lost its top inset since, and Pinterest padded by nothing: the
                    // list and the pieces give up what they held for the last one.
                    padInset = 0;
                    marginInset = 0;
                }
            } else if (padInset != 0 || marginInset != 0) {
                if (padInset != 0 && root.getPaddingTop() == padTop) topPadding(root, padTop + padInset);
                if (marginInset != 0 && margins != null && margins.topMargin == marginTop) {
                    margins.topMargin = marginTop + marginInset;
                    frame.setLayoutParams(margins);
                }
                padInset = 0;
                marginInset = 0;
                changed = true;
            }
            int inset = padInset + marginInset;
            changed |= padScroller(inset);
            ViewGroup pieces = container.get();
            if (pieces != null) for (int i = 0; i < pieces.getChildCount(); i++) {
                View piece = pieces.getChildAt(i);
                int id = piece.getId();
                if (id != View.NO_ID && (id == pinTopBar || id == pinGradient || id == pinOverflowStub || id == pinOverflow)) {
                    changed |= shift(piece, inset);
                }
            }
            return changed;
        }

        /** True when the window [view] is in has no inset at its top. Not known yet counts as having one. */
        @SuppressWarnings("deprecation")
        private static boolean noTopInset(View view) {
            if (pinWindowTopForTests >= 0) return pinWindowTopForTests == 0;
            WindowInsets insets = view.getRootWindowInsets();
            if (insets == null) return false;
            int top = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.statusBars() | WindowInsets.Type.displayCutout()).top
                    : insets.getSystemWindowInsetTop();
            return top == 0;
        }

        /** The list that scrolls gets its own top padding plus [inset]. Pinterest's list view draws it past its padding. */
        private boolean padScroller(int inset) {
            View scrolling = scroller.get();
            if (scrolling == null) {
                View holder = list.get();
                scrolling = holder == null ? null : holder.findViewById(pinScroller);
                if (scrolling == null) return false;
                scroller = new WeakReference<>(scrolling);
                scrollerTop = scrolling.getPaddingTop();
                scrollerAdded = 0;
            }
            int top = scrolling.getPaddingTop();
            if (top != scrollerTop + scrollerAdded) {
                // Pinterest padded the list itself since.
                scrollerTop = top;
                scrollerAdded = 0;
            }
            if (scrollerAdded == inset) return false;
            scrollerAdded = inset;
            topPadding(scrolling, scrollerTop + inset);
            return true;
        }

        /** A floating piece gets its own top margin plus [inset]. A stub's layout goes on to the view it brings in. */
        private boolean shift(View piece, int inset) {
            ViewGroup.MarginLayoutParams params = margins(piece);
            if (params == null) return false;
            int[] kept = shifted.get(params);
            // Pinterest set a margin of its own since.
            if (kept != null && params.topMargin != kept[0] + kept[1]) kept = null;
            if ((kept == null ? 0 : kept[1]) == inset) return false;
            if (kept == null) {
                kept = new int[] {params.topMargin, 0};
                shifted.put(params, kept);
            }
            kept[1] = inset;
            params.topMargin = kept[0] + inset;
            piece.setLayoutParams(params);
            return true;
        }

        private static void topPadding(View view, int top) {
            view.setPaddingRelative(view.getPaddingStart(), top, view.getPaddingEnd(), view.getPaddingBottom());
        }

        private static ViewGroup.MarginLayoutParams margins(View view) {
            return view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams
                    ? (ViewGroup.MarginLayoutParams) view.getLayoutParams() : null;
        }
    }
}
