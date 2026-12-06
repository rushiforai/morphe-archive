/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Arrows on pin pages (#48). A pin opened from a grid sits in Pinterest's pin pager, which a
 * sideways swipe moves through. With the switch on, an arrow on each side moves to the pin before
 * or after it the same way: the pager gets the key a keyboard's Alt and left or right arrow send,
 * which pages it like a swipe. An arrow shows only while the pager can move its way, so the first
 * pin, the last one loaded and a pager Pinterest has locked show fewer or none. Off or paused,
 * nothing shows.
 */
public final class PinPageArrows {
    private PinPageArrows() {}

    static final String FAMILY = FamilyNames.SWIPE_TO_CLOSE_PINS;
    /** The pager class Pinterest's own pager extends, a library name that stays. */
    static final String VIEW_PAGER = "androidx.viewpager.widget.ViewPager";
    /** A holder that takes only fragments' views, so the arrows can't go in it. */
    static final String FRAGMENT_CONTAINER = "androidx.fragment.app.FragmentContainerView";
    /** How far under a screen's view its pager can sit. */
    private static final int DEPTH = 3;
    private static final int SIDE_DP = 48;
    private static final int MARGIN_DP = 8;

    /**
     * Each pager that got its listener, so a second call for the same one adds nothing. The pager's
     * own listener list keeps its arrows alive; this only points at them.
     */
    private static final Map<View, WeakReference<Arrows>> HELD = new WeakHashMap<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** True when the arrows show: their hook went in and their switch is on. */
    static boolean on() {
        try {
            return Utils.settingsReady() && PatchFamily.Capability.PIN_PAGE_ARROWS.installed()
                    && Settings.PIN_PAGE_ARROWS.get();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "pin page arrows switch read", failure);
            return false;
        }
    }

    /**
     * Injected first in onViewCreated of each screen Pinterest's pin pager uses, with the screen's
     * view. Its pager gets the arrows each time it's on the screen with the switch on.
     */
    public static void pager(View view) {
        try {
            HookStatus.invoked(FAMILY);
            ViewGroup pager = find(view);
            if (pager == null) {
                HookStatus.counted(FAMILY, "pin page without a pager");
                return;
            }
            if (arrowsOf(pager) != null) return;
            Arrows arrows = new Arrows(pager);
            HELD.put(pager, new WeakReference<>(arrows));
            pager.addOnAttachStateChangeListener(arrows);
            if (pager.isAttachedToWindow()) arrows.onViewAttachedToWindow(pager);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "pin page arrows", failure);
        }
    }

    /** The arrows a pager got, or null. For tests. */
    @Nullable
    static Arrows arrowsOf(View pager) {
        WeakReference<Arrows> held = HELD.get(pager);
        return held == null ? null : held.get();
    }

    /** [view] itself when it's a pager, or the first pager a few levels under it. */
    @Nullable
    static ViewGroup find(@Nullable View view) {
        ArrayDeque<View> pending = new ArrayDeque<>();
        ArrayDeque<Integer> depths = new ArrayDeque<>();
        if (view != null) {
            pending.add(view);
            depths.add(0);
        }
        while (!pending.isEmpty()) {
            View at = pending.removeFirst();
            int depth = depths.removeFirst();
            if (at instanceof ViewGroup && named(at.getClass(), VIEW_PAGER)) return (ViewGroup) at;
            if (!(at instanceof ViewGroup) || depth >= DEPTH) continue;
            ViewGroup group = (ViewGroup) at;
            for (int i = 0; i < group.getChildCount(); i++) {
                pending.addLast(group.getChildAt(i));
                depths.addLast(depth + 1);
            }
        }
        return null;
    }

    static boolean named(Class<?> type, String name) {
        for (Class<?> at = type; at != null; at = at.getSuperclass()) {
            if (at.getName().equals(name)) return true;
        }
        return false;
    }

    /**
     * One pager's arrows. They go in its holder right after it, so they draw over it and under any
     * screen Pinterest puts on top, and come out when the pager leaves the window. Views are added
     * and removed on a later turn of the main thread: Pinterest may be adding or removing the
     * pager's siblings at that moment.
     */
    static final class Arrows implements View.OnAttachStateChangeListener, ViewTreeObserver.OnGlobalLayoutListener,
            ViewTreeObserver.OnScrollChangedListener {
        final ViewGroup pager;
        @Nullable ArrowMark previous;
        @Nullable ArrowMark next;
        @Nullable private ViewTreeObserver observer;
        private boolean pending;

        Arrows(ViewGroup pager) {
            this.pager = pager;
        }

        @Override
        public void onViewAttachedToWindow(View view) {
            if (pending || previous != null) return;
            pending = true;
            pager.post(() -> {
                pending = false;
                try {
                    place();
                } catch (Throwable failure) {
                    HookStatus.threw(FAMILY, "place pin page arrows", failure);
                }
            });
        }

        private void place() {
            if (previous != null || !pager.isAttachedToWindow() || !on()) return;
            ViewParent parent = pager.getParent();
            if (!(parent instanceof FrameLayout) || named(parent.getClass(), FRAGMENT_CONTAINER)) {
                HookStatus.counted(FAMILY, "pin page arrows found no place beside the pager");
                return;
            }
            FrameLayout holder = (FrameLayout) parent;
            Context context = pager.getContext();
            float density = context.getResources().getDisplayMetrics().density;
            int side = Math.round(SIDE_DP * density);
            int margin = Math.round(MARGIN_DP * density);
            ArrowMark back = new ArrowMark(context, density, false);
            back.setContentDescription(L10n.t("Previous pin"));
            back.setOnClickListener(clicked -> step(-1));
            ArrowMark on = new ArrowMark(context, density, true);
            on.setContentDescription(L10n.t("Next pin"));
            on.setOnClickListener(clicked -> step(1));
            int at = holder.indexOfChild(pager) + 1;
            holder.addView(back, at, edge(side, margin, Gravity.START));
            holder.addView(on, at + 1, edge(side, margin, Gravity.END));
            previous = back;
            next = on;
            observer = pager.getViewTreeObserver();
            observer.addOnGlobalLayoutListener(this);
            observer.addOnScrollChangedListener(this);
            refresh();
            HookStatus.counted(FAMILY, "pin page arrows added");
        }

        private static FrameLayout.LayoutParams edge(int side, int margin, int gravity) {
            FrameLayout.LayoutParams at = new FrameLayout.LayoutParams(side, side, Gravity.CENTER_VERTICAL | gravity);
            at.setMargins(margin, margin, margin, margin);
            return at;
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            try {
                if (observer != null && observer.isAlive()) {
                    observer.removeOnGlobalLayoutListener(this);
                    observer.removeOnScrollChangedListener(this);
                }
                observer = null;
                View[] gone = {previous, next};
                previous = null;
                next = null;
                for (View arrow : gone) if (arrow != null) arrow.setVisibility(View.GONE);
                MAIN.post(() -> {
                    for (View arrow : gone) {
                        if (arrow != null && arrow.getParent() instanceof ViewGroup) ((ViewGroup) arrow.getParent()).removeView(arrow);
                    }
                });
            } catch (Throwable failure) {
                HookStatus.threw(FAMILY, "remove pin page arrows", failure);
            }
        }

        @Override
        public void onGlobalLayout() {
            refresh();
        }

        @Override
        public void onScrollChanged() {
            refresh();
        }

        /** Each arrow shows while the pager is on the screen and can move its way. */
        void refresh() {
            try {
                if (previous == null || next == null) return;
                boolean shown = pager.isShown() && on();
                show(previous, shown && pager.canScrollHorizontally(-1));
                show(next, shown && pager.canScrollHorizontally(1));
            } catch (Throwable failure) {
                HookStatus.threw(FAMILY, "refresh pin page arrows", failure);
            }
        }

        private static void show(View arrow, boolean visible) {
            int wanted = visible ? View.VISIBLE : View.GONE;
            if (arrow.getVisibility() != wanted) arrow.setVisibility(wanted);
        }

        /**
         * Pages the pager to the pin after the shown one, or before it for a negative [direction],
         * with the key Alt and an arrow key send. A right-to-left pager is drawn mirrored, so its
         * next pin comes in from the left, where the next arrow sits too.
         */
        void step(int direction) {
            try {
                int key = direction > 0 ? KeyEvent.KEYCODE_DPAD_RIGHT : KeyEvent.KEYCODE_DPAD_LEFT;
                long now = SystemClock.uptimeMillis();
                boolean moved = pager.dispatchKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, key, 0, KeyEvent.META_ALT_ON));
                pager.dispatchKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, key, 0, KeyEvent.META_ALT_ON));
                HookStatus.counted(FAMILY, moved ? "pin page arrow moved" : "pin page arrow went nowhere");
                refresh();
            } catch (Throwable failure) {
                HookStatus.threw(FAMILY, "pin page arrow", failure);
            }
        }
    }
}
