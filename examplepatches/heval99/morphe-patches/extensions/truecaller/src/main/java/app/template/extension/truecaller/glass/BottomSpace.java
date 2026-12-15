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
 */
package app.template.extension.truecaller.glass;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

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
        if (reserved != this.reserved) {
            this.reserved = reserved;
            for (View view : new ArrayList<>(this.basePadding.keySet())) {
                pad(view);
            }
            for (View view : new ArrayList<>(this.baseMargin.keySet())) {
                lift(view);
            }
        }
        for (int id : this.liftedIds) {
            final View view = (id != 0) ? this.root.findViewById(id) : null;
            if (view != null && !this.baseMargin.containsKey(view)
                    && view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams margins) {
                this.baseMargin.put(view, margins.bottomMargin);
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

    private void lift(View view) {
        final Integer base = this.baseMargin.get(view);
        if (base == null || !(view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams margins)) {
            return;
        }
        final int bottom = base + this.reserved;
        if (margins.bottomMargin != bottom) {
            margins.bottomMargin = bottom;
            view.setLayoutParams(margins);
        }
    }

    private static int bottomMargin(View view) {
        return (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams margins) ? margins.bottomMargin : 0;
    }

}
