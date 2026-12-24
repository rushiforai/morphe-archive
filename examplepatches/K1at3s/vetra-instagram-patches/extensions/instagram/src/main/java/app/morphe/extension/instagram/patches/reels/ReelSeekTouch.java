/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Ported for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.morphe.extension.instagram.patches.reels;

import android.graphics.Matrix;
import android.graphics.Point;
import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.AbsSeekBar;

import androidx.annotation.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;

/**
 * Prevents Instagram's expanded Reels seek strip from stealing taps intended for visible
 * overlay buttons (e.g. More / Audio) or navigation bar tabs overlapped by the strip.
 */
@SuppressWarnings("unused")
public final class ReelSeekTouch {
    private static final float SEEN_ALPHA = 0.05f;
    static final String TAB_BAR = "tab_bar";
    static volatile int tabBarId = -1;
    private static final Map<View, StripState> STRIPS = new WeakHashMap<>();
    private static final View.OnLayoutChangeListener STRIP_LAYOUT = (v, l, t, r, b, ol, ot, or, ob) ->
            applyStripPlacement(v);

    private static final class StripState {
        boolean hasBaseLpHeight;
        int baseLpHeight;
        int baseMeasuredHeight;
        boolean hasAppliedTy;
        float appliedTy;
        boolean applying;
    }

    private ReelSeekTouch() {
    }

    public static void listen(View strip, View.OnTouchListener instagram) {
        if (strip == null) return;
        strip.removeOnLayoutChangeListener(STRIP_LAYOUT);
        if (instagram != null) {
            strip.addOnLayoutChangeListener(STRIP_LAYOUT);
            applyStripPlacement(strip);
        }
        strip.setOnTouchListener(instagram == null ? null : new Gate(instagram));
    }

    static void applyStripPlacement(View strip) {
        if (strip == null) return;
        StripState state;
        synchronized (STRIPS) {
            state = STRIPS.get(strip);
            if (state == null) {
                state = new StripState();
                STRIPS.put(strip, state);
            }
        }
        if (state.applying) return;
        state.applying = true;
        try {
            float density = strip.getResources().getDisplayMetrics().density;
            int offsetDp = Pref.reelSeekBarOffsetDp();
            int touchHeightDp = Pref.reelSeekBarTouchHeightDp();

            ViewGroup.LayoutParams lp = strip.getLayoutParams();
            int currentHeight = strip.getHeight();
            if (lp != null && !state.hasBaseLpHeight && (lp.height > 0 || currentHeight > 0)) {
                state.hasBaseLpHeight = true;
                state.baseLpHeight = lp.height;
                state.baseMeasuredHeight = currentHeight > 0 ? currentHeight : Math.max(0, lp.height);
            }

            int extraPx = 0;
            if (lp != null && state.hasBaseLpHeight) {
                int targetHeight = lp.height;
                if (touchHeightDp > 0) {
                    int baseH = state.baseMeasuredHeight > 0 ? state.baseMeasuredHeight
                            : Math.max(0, state.baseLpHeight);
                    int wantPx = Math.round(touchHeightDp * density);
                    targetHeight = Math.max(baseH, wantPx);
                    extraPx = Math.max(0, targetHeight - baseH);
                } else {
                    targetHeight = state.baseLpHeight;
                }
                if (lp.height != targetHeight) {
                    lp.height = targetHeight;
                    strip.setLayoutParams(lp);
                }
            }

            float shiftPx = -offsetDp * density;
            if (extraPx > 0 && !isBottomAnchored(lp)) {
                // Non-bottom-gravity containers expand downward/centered: shift up so extra height
                // reaches above the seekbar rather than down into the nav bar.
                shiftPx -= extraPx * 0.5f;
            }
            if (shiftPx != 0f && strip.getParent() instanceof ViewGroup) {
                ViewGroup parent = (ViewGroup) strip.getParent();
                if (parent.getClipChildren()) parent.setClipChildren(false);
                if (parent.getClipToPadding()) parent.setClipToPadding(false);
            }
            if (!state.hasAppliedTy || Math.abs(strip.getTranslationY() - shiftPx) > 0.5f) {
                strip.setTranslationY(shiftPx);
                state.appliedTy = shiftPx;
                state.hasAppliedTy = true;
            }
        } catch (Throwable failure) {
            Logger.printException(() -> "ReelSeekTouch placement failure", failure);
        } finally {
            state.applying = false;
        }
    }

    private static boolean isBottomAnchored(@Nullable ViewGroup.LayoutParams lp) {
        if (lp instanceof android.widget.FrameLayout.LayoutParams) {
            int verticalGravity = ((android.widget.FrameLayout.LayoutParams) lp).gravity
                    & android.view.Gravity.VERTICAL_GRAVITY_MASK;
            return verticalGravity == android.view.Gravity.BOTTOM;
        }
        return false;
    }

    static final class Gate implements View.OnTouchListener {
        final View.OnTouchListener instagram;
        private boolean passing;
        private boolean scrubbing;
        private boolean releasedToScroll;
        private float downX;
        private float downY;
        @Nullable private ViewGroup tabBar;
        @Nullable private MotionEvent press;

        Gate(View.OnTouchListener instagram) {
            this.instagram = instagram;
        }

        @Override
        public boolean onTouch(View strip, MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                applyStripPlacement(strip);
                forget();
                scrubbing = false;
                releasedToScroll = false;
                downX = event.getX();
                downY = event.getY();
                passing = givesWay(strip, event);
                if (!passing && toATab(strip, event)) return true;
            } else if (releasedToScroll) {
                return false;
            } else if (tabBar != null) {
                return onTheTab(strip, event, action);
            } else if (!passing && !scrubbing && action == MotionEvent.ACTION_MOVE) {
                float dx = Math.abs(event.getX() - downX);
                float dy = Math.abs(event.getY() - downY);
                int slop = ViewConfiguration.get(strip.getContext()).getScaledTouchSlop();
                if (dy > slop && dy > dx * 1.35f) {
                    releasedToScroll = true;
                    MotionEvent cancel = MotionEvent.obtain(event);
                    try {
                        cancel.setAction(MotionEvent.ACTION_CANCEL);
                        instagram.onTouch(strip, cancel);
                    } finally {
                        cancel.recycle();
                    }
                    ViewParent parent = strip.getParent();
                    if (parent != null) parent.requestDisallowInterceptTouchEvent(false);
                    return false;
                } else if (dx > slop && dx >= dy) {
                    scrubbing = true;
                }
            }
            return !passing && instagram.onTouch(strip, event);
        }

        private boolean toATab(View strip, MotionEvent event) {
            ViewGroup bar = tabBarUnder(strip, event);
            if (bar == null) return false;
            tabBar = bar;
            press = MotionEvent.obtain(event);
            toTheBar(strip, bar, event);
            return true;
        }

        private boolean onTheTab(View strip, MotionEvent event, int action) {
            ViewGroup bar = tabBar;
            MotionEvent first = press;
            if (action == MotionEvent.ACTION_MOVE && first != null && moved(strip, first, event)) {
                tabBar = null;
                press = null;
                try {
                    cancel(strip, bar, event);
                    instagram.onTouch(strip, first);
                } finally {
                    first.recycle();
                }
                return instagram.onTouch(strip, event);
            }
            toTheBar(strip, bar, event);
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) forget();
            return true;
        }

        private void forget() {
            tabBar = null;
            if (press != null) press.recycle();
            press = null;
        }
    }

    @Nullable
    static ViewGroup tabBarUnder(View strip, MotionEvent event) {
        try {
            ViewParent parent = strip.getParent();
            if (!(parent instanceof ViewGroup)) return null;
            Rect stripArea = new Rect();
            Point offset = new Point();
            if (!strip.getGlobalVisibleRect(stripArea, offset)) return null;
            int x = offset.x + Math.round(event.getX());
            int y = offset.y + Math.round(event.getY());
            ViewGroup group = (ViewGroup) parent;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View child = group.getChildAt(i);
                if (child == strip || !(child instanceof ViewGroup) || !onTheTabBar(child, x, y)) continue;
                View tab = taker(child, x, y);
                return tab == null || tab == child || tab instanceof AbsSeekBar ? null : (ViewGroup) child;
            }
            return null;
        } catch (Throwable failure) {
            Logger.printException(() -> "ReelSeekTouch tabBarUnder failure", failure);
            return null;
        }
    }

    private static boolean moved(View strip, MotionEvent first, MotionEvent event) {
        int slop = ViewConfiguration.get(strip.getContext()).getScaledTouchSlop();
        return Math.hypot(event.getX() - first.getX(), event.getY() - first.getY()) > slop;
    }

    static void toTheBar(View strip, ViewGroup bar, MotionEvent event) {
        MotionEvent copy = MotionEvent.obtain(event);
        try {
            if (!strip.getMatrix().isIdentity()) copy.transform(strip.getMatrix());
            copy.offsetLocation(strip.getLeft() - bar.getLeft(), strip.getTop() - bar.getTop());
            if (!bar.getMatrix().isIdentity()) {
                Matrix inverse = new Matrix();
                if (bar.getMatrix().invert(inverse)) copy.transform(inverse);
            }
            bar.dispatchTouchEvent(copy);
        } finally {
            copy.recycle();
        }
    }

    private static void cancel(View strip, ViewGroup bar, MotionEvent event) {
        MotionEvent cancel = MotionEvent.obtain(event);
        try {
            cancel.setAction(MotionEvent.ACTION_CANCEL);
            toTheBar(strip, bar, cancel);
        } finally {
            cancel.recycle();
        }
    }

    static boolean givesWay(View strip, MotionEvent event) {
        try {
            return buttonAt(strip, event.getX(), event.getY()) != null;
        } catch (Throwable failure) {
            Logger.printException(() -> "ReelSeekTouch givesWay failure", failure);
            return false;
        }
    }

    @Nullable
    static View buttonAt(View strip, float x, float y) {
        ViewParent parent = strip.getParent();
        if (!(parent instanceof ViewGroup)) return null;
        Rect stripArea = new Rect();
        Point offset = new Point();
        if (!strip.getGlobalVisibleRect(stripArea, offset)) return null;
        int pointX = offset.x + Math.round(x);
        int pointY = offset.y + Math.round(y);
        if (!stripArea.contains(pointX, pointY)) return null;
        ViewGroup group = (ViewGroup) parent;
        for (int i = group.getChildCount() - 1; i >= 0; i--) {
            View child = group.getChildAt(i);
            if (child == strip) continue;
            if (onTheTabBar(child, pointX, pointY)) return null;
            View taker = taker(child, pointX, pointY);
            if (taker == null) continue;
            Rect area = new Rect();
            taker.getGlobalVisibleRect(area);
            boolean button = !(taker instanceof AbsSeekBar) && taker.isEnabled() && !area.contains(stripArea);
            return button ? taker : null;
        }
        return null;
    }

    static boolean onTheTabBar(View view, int x, int y) {
        int id = view.getId();
        if (id == View.NO_ID || id != tabBarId() || view.getVisibility() != View.VISIBLE) return false;
        Rect area = new Rect();
        return view.getGlobalVisibleRect(area) && area.contains(x, y);
    }

    private static int tabBarId() {
        int id = tabBarId;
        if (id == -1) {
            try {
                id = ResourceUtils.getIdentifier(ResourceType.ID, TAB_BAR);
            } catch (Throwable ignored) {
                id = 0;
            }
            tabBarId = id;
        }
        return id;
    }

    @Nullable
    private static View taker(View view, int x, int y) {
        if (view.getVisibility() != View.VISIBLE || view.getAlpha() < SEEN_ALPHA) return null;
        Rect area = new Rect();
        if (!view.getGlobalVisibleRect(area) || !area.contains(x, y)) return null;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View taker = taker(group.getChildAt(i), x, y);
                if (taker != null) return taker;
            }
        }
        return view instanceof AbsSeekBar || view.isClickable() || view.isLongClickable() ? view : null;
    }
}
