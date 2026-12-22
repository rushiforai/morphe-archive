/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.text.Layout;
import android.text.TextPaint;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.shared.ResourceType;
import app.hushpinterest.extension.shared.ResourceUtils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;

/**
 * Keeps the names under Pinterest's floating bottom tabs whole (#67). 14.47.0 gives every tab that
 * shows a name the same 60 dp, whatever the name is, so a longer translation ends in dots
 * ("Căut..." for the Romanian Search) even with tabs hidden and half the row empty. When a name
 * doesn't fit, every tab gets the same wider width, up to the 76 dp Pinterest allows a tab with a
 * name in its own wider layout and never past its share of the row, and only past that is the text
 * made smaller, down to {@link #SMALLEST} of Pinterest's size. A bar whose names all fit is left
 * alone, and so is every bar while HushPinterest is paused.
 */
final class TabLabels {
    private TabLabels() {}

    /** The rounded box around a tab's icon and name, the one view with a width of its own. */
    static final String BOX = "tab_item_root";
    static final String NAME = "tab_label";
    private static final int WIDEST_DP = 76;
    /** What stays clear between a name and each side of its box. */
    private static final int EDGE_DP = 4;
    static final float SMALLEST = 0.8f;
    static final String COUNTED = "tab names given more room";

    static int boxId = -1, nameId = -1;

    /** What Pinterest had on each box fitted here, and what it has now. Main thread only. */
    private static final Map<View, Fit> FITS = new WeakHashMap<>();

    /** The paint a name is measured with. Main thread only. */
    private static final TextPaint MEASURE = new TextPaint();

    private static final class Fit {
        final int width, fitWidth;
        final float size, fitSize;

        Fit(int width, float size, int fitWidth, float fitSize) {
            this.width = width;
            this.size = size;
            this.fitWidth = fitWidth;
            this.fitSize = fitSize;
        }
    }

    /** One tab showing a name, with the width and text size Pinterest gave it. */
    private static final class Named {
        final View box;
        final TextView name;
        final int width;
        final float size;

        Named(View box, TextView name) {
            this.box = box;
            this.name = name;
            Fit was = FITS.get(box);
            // A value that isn't ours anymore is one Pinterest set again since.
            int now = box.getLayoutParams().width;
            width = was != null && now == was.fitWidth ? was.width : now;
            float text = name.getTextSize();
            size = was != null && text == was.fitSize ? was.size : text;
        }

        /** The width its name takes at Pinterest's text size. */
        int need() {
            // Measured at that size, never scaled up from a smaller one: letters round to whole pixels,
            // so the scaled answer is another width and the tabs would change size on every measure.
            MEASURE.set(name.getPaint());
            MEASURE.setTextSize(size);
            float text = Layout.getDesiredWidth(name.getText(), MEASURE);
            // A pixel over the name's own width, so rounding can't cut it again.
            return (int) Math.ceil(text) + 1 + name.getPaddingLeft() + name.getPaddingRight();
        }

        void set(int fitWidth, float fitSize) {
            if (fitWidth == width && fitSize == size) FITS.remove(box);
            else FITS.put(box, new Fit(width, size, fitWidth, fitSize));
            ViewGroup.LayoutParams params = box.getLayoutParams();
            if (params.width != fitWidth) {
                params.width = fitWidth;
                box.setLayoutParams(params);
            }
            if (name.getTextSize() != fitSize) name.setTextSize(TypedValue.COMPLEX_UNIT_PX, fitSize);
        }
    }

    /**
     * The bottom bar is about to measure itself, with [tabs] the ones it shows. Every measure works
     * from Pinterest's own sizes, so a tab hidden or shown, another language and a pause each settle
     * on the next one.
     */
    static void fit(View bar, List<View> tabs) {
        if (boxId < 0) boxId = id(bar, BOX);
        if (nameId < 0) nameId = id(bar, NAME);
        if (boxId == 0 || nameId == 0) return;
        List<Named> named = new ArrayList<>(tabs.size());
        int widest = 0;
        boolean cut = false;
        for (View tab : tabs) {
            View box = tab.findViewById(boxId), name = tab.findViewById(nameId);
            if (box == null || !(name instanceof TextView) || box.getLayoutParams() == null) continue;
            Named one = new Named(box, (TextView) name);
            if (one.width <= 0 || one.size <= 0f) continue;
            named.add(one);
            if (name.getVisibility() != View.VISIBLE || one.name.length() == 0) continue;
            int need = one.need();
            widest = Math.max(widest, need);
            cut |= need > one.width;
        }
        if (!cut || HushPinterestPause.isPaused()) {
            for (Named one : named) one.set(one.width, one.size);
            return;
        }
        DisplayMetrics screen = bar.getResources().getDisplayMetrics();
        int edges = 2 * Math.round(EDGE_DP * screen.density);
        int most = Math.min(Math.round(WIDEST_DP * screen.density), share(bar, tabs, screen.widthPixels));
        int room = Math.min(widest + edges, most);
        float scale = Math.max(SMALLEST, Math.min(1f, (room - edges) / (float) widest));
        boolean changed = false;
        for (Named one : named) {
            int width = Math.max(one.width, room);
            float size = one.size * scale;
            changed |= one.box.getLayoutParams().width != width || one.name.getTextSize() != size;
            one.set(width, size);
        }
        if (changed) HookStatus.counted(FamilyNames.HIDE_NAVIGATION_BUTTONS, COUNTED);
    }

    /** The most each of [tabs] can take with the row's other views, margins and padding left as they are. */
    private static int share(View bar, List<View> tabs, int screen) {
        int left = screen - margins(bar) - bar.getPaddingLeft() - bar.getPaddingRight();
        if (bar instanceof ViewGroup) {
            ViewGroup row = (ViewGroup) bar;
            for (int index = 0; index < row.getChildCount(); index++) {
                View child = row.getChildAt(index);
                if (child.getVisibility() == View.GONE) continue;
                left -= margins(child);
                if (!tabs.contains(child)) left -= child.getWidth();
            }
        }
        return left / Math.max(1, tabs.size());
    }

    private static int margins(View view) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (!(params instanceof ViewGroup.MarginLayoutParams)) return 0;
        ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
        return margins.leftMargin + margins.rightMargin;
    }

    private static int id(View view, String name) {
        return ResourceUtils.getIdentifier(view.getContext(), ResourceType.ID, name);
    }
}
