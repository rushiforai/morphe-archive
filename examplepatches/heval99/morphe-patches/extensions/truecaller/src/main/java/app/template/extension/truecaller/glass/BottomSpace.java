/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
/*
 * Modified for Heval's Morphe Patches on 2026-12-14 from hxreborn/morphe-patches (commit 55f4dc7),
 * extensions/viber/src/main/java/app/hxreborn/extension/viber/navigation/BottomSpace.java:
 * package renamed; adapted to Truecaller: floating views are lifted by their bottom margin, stock
 * views that belonged to the old bar stay hidden, and while the floating bar is hidden the page
 * keeps the system navigation bar's space. Guarded: a failure here, or a failed glass bar, freezes
 * the space as it is and removes the listener (reported once). Lifted views are not padded inside.
 * 2026-12-15: a lifted view whose bottom margin the app sets again (Truecaller resets the dial pad
 * button's margin on a tab switch) takes that margin as its new base and is lifted again; a view
 * the app resets on every layout pass is released (left as the app places it) instead of looping.
 * 2026-12-18: each padded scrolling view is handed to the bar for Hide on scroll.
 */
package app.template.extension.truecaller.glass;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import app.template.extension.hevalcontrols.HevalSettings;

final class BottomSpace implements ViewTreeObserver.OnGlobalLayoutListener {

    private final View glass;

    private final ViewGroup root;

    private final View placeholder;

    private final int[] liftedIds;

    private final int[] hiddenIds;

    private final Map<View, Integer> basePadding = new WeakHashMap<>();

    private final Map<View, Integer> baseMargin = new WeakHashMap<>();

    /** The bottom margin this class last gave each lifted view. */
    private final Map<View, Integer> liftedMargin = new WeakHashMap<>();

    /** Per lifted view: start of the current re-base window and the re-bases in it. */
    private final Map<View, long[]> rebases = new WeakHashMap<>();

    /** Lifted views the app keeps resetting; they are left as the app places them. */
    private final Map<View, Boolean> released = new WeakHashMap<>();

    /** More app resets than this within REBASE_WINDOW_MS means the app re-sets the margin on every pass. */
    private static final int MAX_REBASES_PER_WINDOW = 5;

    private static final long REBASE_WINDOW_MS = 1000;

    private int reserved;

    private int systemBarBottom;

    private final GlassFailure failure = new GlassFailure();

    BottomSpace(View glass, ViewGroup root, View placeholder, int[] liftedIds, int[] hiddenIds) {
        this.glass = glass;
        this.root = root;
        this.placeholder = placeholder;
        this.liftedIds = liftedIds;
        this.hiddenIds = hiddenIds;
    }

    void setSystemBarBottom(int systemBarBottom) {
        this.systemBarBottom = systemBarBottom;
    }

    @Override
    public void onGlobalLayout() {
        if (this.failure.isFailed()) {
            return;
        }
        if (this.glass instanceof FloatingNavigationView bar && bar.hasFailed()) {
            // The bar is a plain stock bar now: keep the space as it is and stop adjusting.
            stop();
            return;
        }
        try {
            adjust();
        } catch (Throwable failure) {
            if (this.failure.fail()) {
                stop();
                try {
                    HevalSettings.reportFailure(FloatingNavigationBar.FEATURE, failure);
                } catch (Throwable ignored) {
                    // Reporting must not break the layout pass.
                }
            }
        }
    }

    private void stop() {
        this.failure.fail();
        try {
            this.root.getViewTreeObserver().removeOnGlobalLayoutListener(this);
        } catch (Throwable ignored) {
            // The listener stays registered but returns at once.
        }
    }

    private void adjust() {
        final int reserved = GlassConfig.reservedSpace(this.glass.getVisibility() == View.VISIBLE,
                this.glass.getHeight(), bottomMargin(this.glass), this.systemBarBottom);
        final boolean reservedChanged = reserved != this.reserved;
        this.reserved = reserved;
        // Lifted views first, so an app reset in the same pass as a new reservation is re-based
        // before everything is lifted by the new amount.
        for (int id : this.liftedIds) {
            final View view = (id != 0) ? this.root.findViewById(id) : null;
            if (view == null || !(view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams margins)) {
                continue;
            }
            final Integer lifted = this.liftedMargin.get(view);
            final boolean isNew = !this.baseMargin.containsKey(view);
            if (isNew || (lifted != null && margins.bottomMargin != lifted && mayRebase(view))) {
                // New view, or the app set its own margin since the last lift: that is the new base.
                this.baseMargin.put(view, margins.bottomMargin);
                lift(view);
            }
        }
        if (reservedChanged) {
            for (View view : new ArrayList<>(this.basePadding.keySet())) {
                pad(view);
            }
            for (View view : new ArrayList<>(this.baseMargin.keySet())) {
                lift(view);
            }
        }
        for (int id : this.hiddenIds) {
            final View view = (id != 0) ? this.root.findViewById(id) : null;
            if (view != null && view.getVisibility() != View.GONE) {
                view.setVisibility(View.GONE);
            }
        }
        for (int index = 0; index < this.root.getChildCount(); index++) {
            final View child = this.root.getChildAt(index);
            if (child != this.glass && child != this.placeholder && !this.baseMargin.containsKey(child)) {
                reserve(child);
            }
        }
    }

    private void reserve(View view) {
        if (!(view instanceof ViewGroup group) || view.getVisibility() != View.VISIBLE
                || this.basePadding.containsKey(view)) {
            return;
        }
        if (group.canScrollVertically(1) || group.canScrollVertically(-1)) {
            this.basePadding.put(view, view.getPaddingBottom());
            group.setClipToPadding(false);
            pad(view);
            if (this.glass instanceof FloatingNavigationView bar) {
                bar.trackScroller(view);
            }
            return;
        }
        for (int index = 0; index < group.getChildCount(); index++) {
            reserve(group.getChildAt(index));
        }
    }

    private void pad(View view) {
        final Integer base = this.basePadding.get(view);
        if (base == null) {
            return;
        }
        final int bottom = base + this.reserved;
        if (view.getPaddingBottom() != bottom) {
            view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(), bottom);
        }
    }

    /**
     * Whether an app reset of [view]'s margin may be lifted again. A view reset more than
     * MAX_REBASES_PER_WINDOW times within REBASE_WINDOW_MS is released for good, so the lift
     * and an app that sets its margin on every layout pass never relayout each other forever.
     */
    private boolean mayRebase(View view) {
        if (this.released.containsKey(view)) {
            return false;
        }
        final long now = SystemClock.uptimeMillis();
        long[] window = this.rebases.get(view);
        if (window == null || now - window[0] > REBASE_WINDOW_MS) {
            window = new long[] { now, 0 };
            this.rebases.put(view, window);
        }
        if (++window[1] > MAX_REBASES_PER_WINDOW) {
            this.released.put(view, Boolean.TRUE);
            return false;
        }
        return true;
    }

    private void lift(View view) {
        if (this.released.containsKey(view)) {
            return;
        }
        final Integer base = this.baseMargin.get(view);
        if (base == null || !(view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams margins)) {
            return;
        }
        final int bottom = base + this.reserved;
        this.liftedMargin.put(view, bottom);
        if (margins.bottomMargin != bottom) {
            margins.bottomMargin = bottom;
            view.setLayoutParams(margins);
        }
    }

    private static int bottomMargin(View view) {
        return (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams margins) ? margins.bottomMargin : 0;
    }

}
