/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b23e5e6 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026. HushGram's settings look
 * (https://github.com/SysAdminDoc/HushGram), by way of HushThreads.
 *
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for HushThreads (Threads), 2026.
 *
 */
package app.hushtelegram.extension.telegram.settings;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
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
 * The row of tabs at the top of a category page, one per category by its name, the open one in the
 * title colour over a short blue bar (the 2026-12-28 redesign: a row of outlined chips with an icon
 * each was the busiest thing on the page). A tap on a tab opens that category in place. It stays
 * under the bar while a long page scrolls, and then ends in a hairline so the rows passing under it
 * have an edge.
 */
final class CategoryStrip extends HorizontalScrollView {
    static final String TAG = "hushtelegram_category_strip";
    /** A tab's tag is this followed by its category's id. */
    static final String CHIP = "hushtelegram_chip:";

    /** A tab's height, the room either side of its name, and its underline's thickness. */
    static final int TAB_HEIGHT_DP = 48;
    static final int TAB_SIDE_DP = 16;
    static final int UNDERLINE_DP = 2;
    static final int TAB_SP = 15;
    /** How far a tab cut off at a screen edge fades out. */
    static final int FADE_DP = 24;

    /** A category, as a tab shows it. */
    static final class Chip {
        final String id;
        final CharSequence title;

        Chip(String id, CharSequence title) {
            this.id = id;
            this.title = title;
        }
    }

    private final LinearLayout row;
    private final ScreenColors colors;
    private String shown = "";
    /** The tabs last shown, by id and name, so a renamed one draws them again. */
    private String drawn = "";

    CategoryStrip(Context context, ScreenColors colors) {
        super(context);
        this.colors = colors;
        setTag(TAG);
        setHorizontalScrollBarEnabled(false);
        setFillViewport(false);
        // A tab cut off at a screen edge fades out there, so it reads as "more this way" rather than
        // a stray piece of a word. Only an edge with more tabs past it fades.
        setHorizontalFadingEdgeEnabled(true);
        setFadingEdgeLength(dp(FADE_DP));
        row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        // The tabs' own side room lines their names up with the section labels under them.
        int side = dp(ScreenColors.LABEL_SIDE_DP - TAB_SIDE_DP);
        row.setPaddingRelative(side, 0, side, 0);
        addView(row, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        pin(false);
    }

    /** Shows [chips], [current] open, a tap on one handed to [pick]. */
    void show(List<Chip> chips, String current, Consumer<String> pick) {
        row.removeAllViews();
        shown = current;
        drawn = signature(chips);
        for (Chip chip : chips) row.addView(tab(chip, chip.id.equals(current), pick));
        // The open one in the middle of the strip, once it's laid out.
        post(this::centreShown);
    }

    /** The id of the category the strip shows as open. */
    String shown() {
        return shown;
    }

    /** Whether the strip already draws [chips]. */
    boolean draws(List<Chip> chips) {
        return drawn.equals(signature(chips));
    }

    private static String signature(List<Chip> chips) {
        StringBuilder out = new StringBuilder();
        for (Chip chip : chips) out.append(chip.id).append('|').append(chip.title).append('\n');
        return out.toString();
    }

    private void centreShown() {
        View open = row.findViewWithTag(CHIP + shown);
        if (open == null || getWidth() == 0) return;
        int target = open.getLeft() + open.getWidth() / 2 - getWidth() / 2;
        scrollTo(Math.max(0, target), 0);
    }

    /**
     * The strip's background: the page's while it scrolls with the top, and the page's over a
     * half-dp hairline in the divider color once it sits pinned under the bar.
     */
    void pin(boolean pinned) {
        setBackground(pinnedSurface(colors, pinned, getResources().getDisplayMetrics().density));
    }

    static Drawable pinnedSurface(ScreenColors colors, boolean pinned, float density) {
        GradientDrawable page = new GradientDrawable();
        page.setColor(colors.background);
        if (!pinned) return page;
        GradientDrawable line = new GradientDrawable();
        line.setColor(colors.divider);
        LayerDrawable layers = new LayerDrawable(new Drawable[]{line, page});
        int hairline = Math.max(1, Math.round(density / 2));
        layers.setLayerInset(1, 0, 0, 0, hairline);
        return layers;
    }

    /**
     * A tab: the category's name alone, grey, and the open one's in the title colour over a 2 dp
     * bar in the heading blue. No icon, outline, fill or dot.
     */
    private View tab(Chip chip, boolean open, Consumer<String> pick) {
        Context context = getContext();
        LinearLayout view = new LinearLayout(context);
        view.setTag(CHIP + chip.id);
        view.setOrientation(LinearLayout.HORIZONTAL);
        view.setGravity(Gravity.CENTER_VERTICAL);
        int side = dp(TAB_SIDE_DP);
        view.setPaddingRelative(side, 0, side, 0);
        view.setMinimumHeight(dp(TAB_HEIGHT_DP));
        view.setBackground(new RippleDrawable(ScreenColors.interactionRipple(colors.heading),
                open ? underline(colors.heading, side, getResources().getDisplayMetrics().density) : null,
                new ColorDrawable(Color.WHITE)));
        view.setFocusable(true);
        view.setClickable(true);
        TextView name = new TextView(context);
        name.setId(android.R.id.title);
        name.setText(chip.title);
        name.setTextColor(open ? colors.title : colors.summary);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, TAB_SP);
        name.setTypeface(Typeface.create(open ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        name.setSingleLine(true);
        view.addView(name);
        view.setOnClickListener(tapped -> pick.accept(chip.id));
        view.setAccessibilityDelegate(new AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
                info.setSelected(open);
            }
        });
        view.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(TAB_HEIGHT_DP)));
        return view;
    }

    /** The open tab's bar: [color], along the bottom under the name, as wide as the name. */
    static Drawable underline(int color, int side, float density) {
        LayerDrawable bar = new LayerDrawable(new Drawable[]{new ColorDrawable(color)});
        bar.setLayerGravity(0, Gravity.BOTTOM | Gravity.FILL_HORIZONTAL);
        bar.setLayerHeight(0, Math.max(1, Math.round(UNDERLINE_DP * density)));
        bar.setLayerInsetRelative(0, side, 0, side, 0);
        return bar;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
