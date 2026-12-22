/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushpinterest.extension.pinterest.actions.PinPageViewer;
import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.StringSetting;

/**
 * Arrows on pin pages (#48). A pin opened from a grid sits in Pinterest's pin pager, which a
 * sideways swipe moves through. With the switch on, an arrow on each side moves to the pin before
 * or after it the same way: the pager gets the key a keyboard's Alt and left or right arrow send,
 * which pages it like a swipe. An arrow shows only while the pager can move its way, so the first
 * pin, the last one loaded and a pager Pinterest has locked show fewer or none. Off or paused,
 * nothing shows. Either arrow can be dragged anywhere over the pin and stays there on every pin
 * page until settings put it back, and `Plain arrows` draws them without their dark circle.
 * With `Full screen button on pin pages` on, a button just under the next arrow, wherever that
 * sits, opens the shown pin's picture full screen in View, which moves through this pager's pins.
 */
public final class PinPageArrows {
    private PinPageArrows() {}

    /**
     * Where the previous arrow was dragged to: its middle's share of the way across and down the
     * pager's holder, so it keeps its place when the screen turns. Empty for its own spot.
     */
    public static final StringSetting PREVIOUS_SPOT = new StringSetting("hushpinterest_previous_arrow_spot", "", false, false);
    /** The same for the next arrow. */
    public static final StringSetting NEXT_SPOT = new StringSetting("hushpinterest_next_arrow_spot", "", false, false);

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
    /** Counts pagers coming on the screen, so the newest pin page is known. Main thread only. */
    private static long attaches;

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

    /** True when the full screen button shows: its capability went in and its switch is on. */
    static boolean fullScreen() {
        try {
            return Utils.settingsReady() && PatchFamily.Capability.PIN_PAGE_FULL_SCREEN.installed()
                    && Settings.PIN_PAGE_FULL_SCREEN.get();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "full screen button switch read", failure);
            return false;
        }
    }

    /** True when the arrows, on pin pages and in View, are drawn without their dark circle. */
    public static boolean plain() {
        try {
            return Utils.settingsReady() && Settings.PLAIN_ARROWS.get();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "plain arrows switch read", failure);
            return false;
        }
    }

    /** True when either arrow sits somewhere it was dragged to. */
    public static boolean moved() {
        return spot(PREVIOUS_SPOT.get()) != null || spot(NEXT_SPOT.get()) != null;
    }

    /** Puts both arrows back at the sides, on a pin page open right now too. */
    public static void putBack() {
        PREVIOUS_SPOT.resetToDefault();
        NEXT_SPOT.resetToDefault();
        for (WeakReference<Arrows> held : new ArrayList<>(HELD.values())) {
            Arrows arrows = held.get();
            if (arrows != null) arrows.refresh();
        }
    }

    /** A saved spot as its share across and down, or null when it's empty or not one. */
    @Nullable
    public static float[] spot(@Nullable String saved) {
        int comma = saved == null ? -1 : saved.indexOf(',');
        if (comma <= 0) return null;
        try {
            float across = Float.parseFloat(saved.substring(0, comma));
            float down = Float.parseFloat(saved.substring(comma + 1));
            if (!(across >= 0 && across <= 1 && down >= 0 && down <= 1)) return null;
            return new float[] {across, down};
        } catch (NumberFormatException notASpot) {
            return null;
        }
    }

    /** The way a drag saves a spot, which a settings file carries too. */
    public static String spot(float across, float down) {
        return String.format(Locale.US, "%.4f,%.4f", across, down);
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
            arrows.screen = view;
            HELD.put(pager, new WeakReference<>(arrows));
            pager.addOnAttachStateChangeListener(arrows);
            if (pager.isAttachedToWindow()) arrows.onViewAttachedToWindow(pager);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "pin page arrows", failure);
        }
    }

    /** The arrows a pager got, or null: null for any pager that isn't a pin page's. */
    @Nullable
    static Arrows arrowsOf(View pager) {
        WeakReference<Arrows> held = HELD.get(pager);
        return held == null ? null : held.get();
    }

    /**
     * The arrows of the pin page in front in [activity]: a pager on its screen, the one that came on
     * last when more than one is. They work with their switch off too, since paging needs no arrow
     * drawn. Null with no pin page showing there.
     */
    @Nullable
    static Arrows inFront(@Nullable Activity activity) {
        View decor = activity == null || activity.getWindow() == null ? null : activity.getWindow().peekDecorView();
        if (decor == null) return null;
        Arrows front = null;
        for (WeakReference<Arrows> held : new ArrayList<>(HELD.values())) {
            Arrows arrows = held.get();
            if (arrows == null || !arrows.pager.isShown() || arrows.pager.getRootView() != decor) continue;
            if (front == null || arrows.attached > front.attached) front = arrows;
        }
        return front;
    }

    /**
     * Pages [pager] to the pin after the one it shows, or before it for a negative [direction],
     * with the key Alt and an arrow key send. A right-to-left pager is drawn mirrored, so its next
     * pin comes in from the left, where the next arrow sits too. True when the pager took the key.
     */
    public static boolean page(View pager, int direction) {
        int key = direction > 0 ? KeyEvent.KEYCODE_DPAD_RIGHT : KeyEvent.KEYCODE_DPAD_LEFT;
        long now = SystemClock.uptimeMillis();
        boolean moved = pager.dispatchKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, key, 0, KeyEvent.META_ALT_ON));
        pager.dispatchKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, key, 0, KeyEvent.META_ALT_ON));
        return moved;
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
        /** The view the pager's screen built, which the screen's fragment is tagged on. */
        @Nullable View screen;
        @Nullable ArrowMark previous;
        @Nullable ArrowMark next;
        /** The full screen button, there only when its switch was on as the arrows went in. */
        @Nullable FullScreenMark full;
        @Nullable private ViewTreeObserver observer;
        private boolean pending;
        private int side;
        private int margin;
        /** When the pager last came on the screen, in [attaches]. */
        long attached;

        Arrows(ViewGroup pager) {
            this.pager = pager;
        }

        @Override
        public void onViewAttachedToWindow(View view) {
            attached = ++attaches;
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

        /**
         * Puts the arrows beside the pager when either they or the full screen button are on, the
         * arrows hidden while only the button is, so the button always has the next arrow's spot.
         */
        private void place() {
            boolean fullScreen = fullScreen();
            if (previous != null || !pager.isAttachedToWindow() || !(on() || fullScreen)) return;
            ViewParent parent = pager.getParent();
            if (!(parent instanceof FrameLayout) || named(parent.getClass(), FRAGMENT_CONTAINER)) {
                HookStatus.counted(FAMILY, "pin page arrows found no place beside the pager");
                return;
            }
            FrameLayout holder = (FrameLayout) parent;
            Context context = pager.getContext();
            float density = context.getResources().getDisplayMetrics().density;
            side = Math.round(SIDE_DP * density);
            margin = Math.round(MARGIN_DP * density);
            int slop = ViewConfiguration.get(context).getScaledTouchSlop();
            ArrowMark back = new ArrowMark(context, density, false);
            back.setContentDescription(L10n.t("Previous pin"));
            back.setOnClickListener(clicked -> step(-1));
            back.setOnTouchListener(new Drag(PREVIOUS_SPOT, slop));
            ArrowMark on = new ArrowMark(context, density, true);
            on.setContentDescription(L10n.t("Next pin"));
            on.setOnClickListener(clicked -> step(1));
            on.setOnTouchListener(new Drag(NEXT_SPOT, slop));
            int at = holder.indexOfChild(pager) + 1;
            holder.addView(back, at, edge(side, margin, Gravity.START));
            holder.addView(on, at + 1, edge(side, margin, Gravity.END));
            previous = back;
            next = on;
            if (fullScreen) {
                FullScreenMark button = new FullScreenMark(context, density);
                button.setContentDescription(L10n.t("Full screen"));
                button.setOnClickListener(clicked -> openFullScreen());
                holder.addView(button, at + 2, underNext(side, margin));
                full = button;
            }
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

        /**
         * The full screen button's own spot: at the next arrow's side, a button and a margin lower.
         * A centered child sits its top margin less its bottom margin off the middle.
         */
        private static FrameLayout.LayoutParams underNext(int side, int margin) {
            FrameLayout.LayoutParams at = new FrameLayout.LayoutParams(side, side, Gravity.CENTER_VERTICAL | Gravity.END);
            at.setMargins(margin, side + 2 * margin, margin, margin);
            return at;
        }

        /** The button's tap: the shown pin's picture, full screen in View. */
        private void openFullScreen() {
            try {
                HookStatus.counted(FAMILY, "full screen button tapped");
                PinPageViewer.open(screen, pager);
            } catch (Throwable failure) {
                HookStatus.threw(FAMILY, "full screen from a pin page", failure);
            }
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            try {
                if (observer != null && observer.isAlive()) {
                    observer.removeOnGlobalLayoutListener(this);
                    observer.removeOnScrollChangedListener(this);
                }
                observer = null;
                View[] gone = {previous, next, full};
                previous = null;
                next = null;
                full = null;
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

        /**
         * Each arrow shows while the pager is on the screen and can move its way, plain or on its
         * circle, at the spot it was dragged to or its own.
         */
        void refresh() {
            try {
                if (previous == null || next == null) return;
                boolean shown = pager.isShown() && on();
                show(previous, shown && pager.canScrollHorizontally(-1));
                show(next, shown && pager.canScrollHorizontally(1));
                boolean plain = plain();
                previous.setPlain(plain);
                next.setPlain(plain);
                placeAt(previous, PREVIOUS_SPOT, Gravity.START);
                placeAt(next, NEXT_SPOT, Gravity.END);
                if (full != null) {
                    show(full, pager.isShown() && fullScreen());
                    full.setPlain(plain);
                    placeFull(full);
                }
            } catch (Throwable failure) {
                HookStatus.threw(FAMILY, "refresh pin page arrows", failure);
            }
        }

        /**
         * Lays the full screen button out a button and a margin under the next arrow's spot, or
         * above it when the arrow was dragged too near the bottom, kept whole inside the holder.
         */
        private void placeFull(FullScreenMark button) {
            if (!(button.getParent() instanceof ViewGroup)) return;
            ViewGroup holder = (ViewGroup) button.getParent();
            float[] at = spot(NEXT_SPOT.get());
            FrameLayout.LayoutParams wanted;
            if (at == null) {
                wanted = underNext(side, margin);
            } else {
                int width = holder.getWidth(), height = holder.getHeight();
                if (width <= 0 || height <= 0) return;
                wanted = new FrameLayout.LayoutParams(side, side, Gravity.LEFT | Gravity.TOP);
                int left = within(Math.round(at[0] * width - side / 2f), width - side);
                int top = within(Math.round(at[1] * height - side / 2f), height - side);
                int below = top + side + margin;
                wanted.leftMargin = left;
                wanted.topMargin = within(below + side <= height ? below : top - side - margin, height - side);
            }
            if (!same(button.getLayoutParams(), wanted)) button.setLayoutParams(wanted);
        }

        /**
         * Lays [arrow] out at its saved spot, kept whole inside the holder, or at its own side with
         * none. Nothing changes when it's already there, so a layout doesn't start another.
         */
        private void placeAt(ArrowMark arrow, StringSetting saved, int gravity) {
            if (!(arrow.getParent() instanceof ViewGroup)) return;
            ViewGroup holder = (ViewGroup) arrow.getParent();
            float[] at = spot(saved.get());
            FrameLayout.LayoutParams wanted;
            if (at == null) {
                wanted = edge(side, margin, gravity);
            } else {
                int width = holder.getWidth(), height = holder.getHeight();
                if (width <= 0 || height <= 0) return;
                wanted = new FrameLayout.LayoutParams(side, side, Gravity.LEFT | Gravity.TOP);
                wanted.leftMargin = within(Math.round(at[0] * width - side / 2f), width - side);
                wanted.topMargin = within(Math.round(at[1] * height - side / 2f), height - side);
            }
            if (!same(arrow.getLayoutParams(), wanted)) arrow.setLayoutParams(wanted);
        }

        private static int within(int value, int most) {
            return Math.max(0, Math.min(value, Math.max(0, most)));
        }

        private static boolean same(@Nullable ViewGroup.LayoutParams now, FrameLayout.LayoutParams wanted) {
            if (!(now instanceof FrameLayout.LayoutParams)) return false;
            FrameLayout.LayoutParams was = (FrameLayout.LayoutParams) now;
            return was.gravity == wanted.gravity && was.width == wanted.width && was.height == wanted.height
                    && was.leftMargin == wanted.leftMargin && was.topMargin == wanted.topMargin
                    && was.rightMargin == wanted.rightMargin && was.bottomMargin == wanted.bottomMargin;
        }

        /**
         * Moves an arrow with the finger once it has gone past the touch slop and saves where it was
         * let go. A touch that stays inside the slop is a tap, which pages as before; a drag never
         * pages.
         */
        final class Drag implements View.OnTouchListener {
            private final StringSetting saved;
            private final int slop;
            private float downX;
            private float downY;
            private boolean dragging;

            Drag(StringSetting saved, int slop) {
                this.saved = saved;
                this.slop = slop;
            }

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                try {
                    switch (event.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            downX = event.getRawX();
                            downY = event.getRawY();
                            dragging = false;
                            view.setPressed(true);
                            ViewParent parent = view.getParent();
                            if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            float across = event.getRawX() - downX, down = event.getRawY() - downY;
                            if (!dragging && across * across + down * down > (float) slop * slop) {
                                dragging = true;
                                view.setPressed(false);
                            }
                            if (dragging) follow(view, across, down);
                            return true;
                        case MotionEvent.ACTION_UP:
                            view.setPressed(false);
                            if (dragging) drop(view);
                            else view.performClick();
                            dragging = false;
                            return true;
                        case MotionEvent.ACTION_CANCEL:
                            view.setPressed(false);
                            view.setTranslationX(0);
                            view.setTranslationY(0);
                            dragging = false;
                            return true;
                        default:
                            return true;
                    }
                } catch (Throwable failure) {
                    HookStatus.threw(FAMILY, "drag pin page arrow", failure);
                    return false;
                }
            }

            /** Shifts the arrow by the finger's way so far, never past the holder's edges. */
            private void follow(View view, float across, float down) {
                if (!(view.getParent() instanceof View)) return;
                View holder = (View) view.getParent();
                view.setTranslationX(Math.max(-view.getLeft(), Math.min(across, holder.getWidth() - view.getRight())));
                view.setTranslationY(Math.max(-view.getTop(), Math.min(down, holder.getHeight() - view.getBottom())));
            }

            private void drop(View view) {
                if (!(view.getParent() instanceof View)) return;
                View holder = (View) view.getParent();
                int width = holder.getWidth(), height = holder.getHeight();
                if (width > 0 && height > 0) {
                    float middleX = view.getLeft() + view.getTranslationX() + view.getWidth() / 2f;
                    float middleY = view.getTop() + view.getTranslationY() + view.getHeight() / 2f;
                    saved.save(spot(clamp(middleX / width), clamp(middleY / height)));
                    HookStatus.counted(FAMILY, "pin page arrow dragged");
                }
                view.setTranslationX(0);
                view.setTranslationY(0);
                refresh();
            }
        }

        private static float clamp(float share) {
            return Math.max(0f, Math.min(1f, share));
        }

        private static void show(View arrow, boolean visible) {
            int wanted = visible ? View.VISIBLE : View.GONE;
            if (arrow.getVisibility() != wanted) arrow.setVisibility(wanted);
        }

        /** Pages the pager to the pin after the shown one, or before it for a negative [direction]. */
        void step(int direction) {
            try {
                boolean moved = page(pager, direction);
                HookStatus.counted(FAMILY, moved ? "pin page arrow moved" : "pin page arrow went nowhere");
                refresh();
            } catch (Throwable failure) {
                HookStatus.threw(FAMILY, "pin page arrow", failure);
            }
        }
    }
}
