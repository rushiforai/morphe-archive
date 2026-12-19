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
 * package renamed; adapted to FotMob: only the page (main_fragment) is searched for scrolling views,
 * web views are left alone, nothing is lifted or hidden, and while the floating bar is hidden the page
 * keeps the system navigation bar's space only while the stock bar is still shown (with the stock bar
 * gone, FotMob pads the page itself). Guarded: a failure here, or a failed glass bar, freezes the space
 * as it is and removes the listener (reported once).
 * 2026-12-18: each padded scrolling view is handed to the bar for Hide on scroll.
 */
package app.template.extension.fotmob.glass;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.webkit.WebView;

import app.template.extension.hevalcontrols.HevalSettings;

final class BottomSpace implements ViewTreeObserver.OnGlobalLayoutListener {

    private final View glass;

    private final ViewGroup page;

    private final View bar;

    private final Map<View, Integer> basePadding = new WeakHashMap<>();

    private int reserved;

    private int systemBarBottom;

    private final GlassFailure failure = new GlassFailure();

    BottomSpace(View glass, ViewGroup page, View bar) {
        this.glass = glass;
        this.page = page;
        this.bar = bar;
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
            // Attached views share the window's tree observer, where the listener was merged.
            this.page.getViewTreeObserver().removeOnGlobalLayoutListener(this);
        } catch (Throwable ignored) {
            // The listener stays registered but returns at once.
        }
    }

    private void adjust() {
        // With the stock bar GONE (wide window, navigation rail), FotMob's insets listener pads
        // main_fragment by the system navigation bar itself, so nothing is reserved then.
        final int systemBar = (this.bar.getVisibility() == View.VISIBLE) ? this.systemBarBottom : 0;
        final int reserved = GlassConfig.reservedSpace(this.glass.getVisibility() == View.VISIBLE,
                this.glass.getHeight(), bottomMargin(this.glass), systemBar);
        if (reserved != this.reserved) {
            this.reserved = reserved;
            for (View view : new ArrayList<>(this.basePadding.keySet())) {
                pad(view);
            }
        }
        for (int index = 0; index < this.page.getChildCount(); index++) {
            reserve(this.page.getChildAt(index));
        }
    }

    private void reserve(View view) {
        if (!(view instanceof ViewGroup group) || view instanceof WebView || view.getVisibility() != View.VISIBLE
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

    private static int bottomMargin(View view) {
        return (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams margins) ? margins.bottomMargin : 0;
    }

}
