/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for HushMessenger (Messenger), 2026.
 */
package app.hushmessenger.extension;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;
import java.util.function.Consumer;

/**
 * HushGram's row of tabs on a category's page: every category by its name, sideways, the open one in the title color over
 * a short accent bar. A tap puts that category on the page in place of this one, so moving between them doesn't go back
 * through the main page, and Back still returns there. It sits under the bar, so it stays at the top while a long page
 * scrolls, on the page's color over a half-dp hairline that gives the rows scrolling under it an edge. A tab cut off at
 * the screen's edge fades out there.
 */
final class CategoryStrip {
    static final String TAG = "category_strip", CHIP = "chip_";
    /** A tab's height, the room either side of its name, and its underline's thickness (HushGram's TAB_*_DP). */
    static final int TAB_HEIGHT_DP = 48, TAB_SIDE_DP = 16, UNDERLINE_DP = 2;
    /** How far in a cut-off tab fades. */
    static final int FADE_DP = 24;

    private final SettingsUi ui;
    private final HorizontalScrollView scroll;
    private final LinearLayout row;
    private String open = "";

    CategoryStrip(SettingsUi ui) {
        this.ui = ui;
        scroll = new HorizontalScrollView(ui.context);
        scroll.setTag(TAG);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setFillViewport(true);
        // Only an edge with more tabs past it fades, so a cut-off name reads as "more this way".
        scroll.setHorizontalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(ui.dp(FADE_DP));
        row = new LinearLayout(ui.context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        // The tabs' own side room lines their names up with the section labels under them.
        int side = ui.dp(CategoryRows.LABEL_SIDE_DP - TAB_SIDE_DP);
        row.setPaddingRelative(side, 0, side, 0);
        scroll.addView(row, new HorizontalScrollView.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    View view() { return scroll; }

    /** The page's color with the cards' hairline along its bottom (HushGram's pinnedSurface). */
    static Drawable surface(SettingsUi ui) {
        LayerDrawable surface = new LayerDrawable(new Drawable[] {new ColorDrawable(ui.background), new ColorDrawable(ui.divider)});
        surface.setLayerGravity(1, Gravity.BOTTOM | Gravity.FILL_HORIZONTAL);
        surface.setLayerHeight(1, Math.max(1, Math.round(ui.context.getResources().getDisplayMetrics().density / 2)));
        return surface;
    }

    /** One tab per category, [chips] as id and name, in page order. [opener] gets a tapped category's id. */
    void fill(List<String[]> chips, Consumer<String> opener) {
        row.removeAllViews();
        for (String[] chip : chips) {
            row.addView(tab(chip[0], chip[1], opener), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        open = "";
    }

    /** Marks [id]'s tab as the open one and scrolls it to the middle where it can go. */
    void select(String id) {
        if (id.equals(open)) return;
        open = id;
        View current = null;
        for (int i = 0; i < row.getChildCount(); i++) {
            LinearLayout tab = (LinearLayout) row.getChildAt(i);
            boolean selected = (CHIP + id).equals(tab.getTag());
            paint(tab, selected);
            if (selected) current = tab;
        }
        if (current == null) return;
        View tab = current;
        scroll.post(() -> {
            int x = tab.getLeft() - (scroll.getWidth() - tab.getWidth()) / 2;
            scroll.scrollTo(Math.max(0, x), 0);
        });
    }

    private LinearLayout tab(String id, String name, Consumer<String> opener) {
        LinearLayout tab = new LinearLayout(ui.context);
        tab.setTag(CHIP + id);
        tab.setOrientation(LinearLayout.HORIZONTAL);
        tab.setGravity(Gravity.CENTER_VERTICAL);
        int side = ui.dp(TAB_SIDE_DP);
        tab.setPaddingRelative(side, 0, side, 0);
        tab.setMinimumHeight(ui.dp(TAB_HEIGHT_DP));
        // A fingertip's room each way, however short a language's name for the category.
        tab.setMinimumWidth(ui.dp(TAB_HEIGHT_DP));
        tab.setClickable(true);
        tab.setFocusable(true);
        tab.setContentDescription(name);
        TextView title = ui.text(name, 15, ui.muted, false);
        title.setSingleLine(true);
        tab.addView(title, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        tab.setOnClickListener(view -> {
            if (!view.isSelected()) opener.accept(id);
        });
        tab.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
                info.setSelected(host.isSelected());
            }

            @Override public boolean performAccessibilityAction(View host, int action, Bundle arguments) {
                if (action == AccessibilityNodeInfo.ACTION_CLICK) {
                    if (!host.isSelected()) opener.accept(id);
                    return true;
                }
                return super.performAccessibilityAction(host, action, arguments);
            }
        });
        paint(tab, false);
        return tab;
    }

    /**
     * The open tab (HushGram's 2026-12-28 tabs): its name in medium and the title color over a 2 dp accent bar, the rest
     * in regular gray. No glyph, outline or fill: a row of outlined chips with a glyph each was the busiest thing on the page.
     */
    private void paint(LinearLayout tab, boolean selected) {
        tab.setSelected(selected);
        int side = ui.dp(TAB_SIDE_DP);
        tab.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(ui.ripple),
            selected ? underline(ui.accent, side, ui.dp(UNDERLINE_DP)) : null, new ColorDrawable(Color.WHITE)));
        TextView title = (TextView) tab.getChildAt(0);
        title.setTextColor(selected ? ui.text : ui.muted);
        title.setTypeface(Typeface.create(selected ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
    }

    /** The open tab's bar: [color], [height] px along the bottom, as wide as the name ([side] px in from each end). */
    static Drawable underline(int color, int side, int height) {
        LayerDrawable bar = new LayerDrawable(new Drawable[] {new ColorDrawable(color)});
        bar.setLayerGravity(0, Gravity.BOTTOM | Gravity.FILL_HORIZONTAL);
        bar.setLayerHeight(0, Math.max(1, height));
        bar.setLayerInsetRelative(0, side, 0, side, 0);
        return bar;
    }
}
