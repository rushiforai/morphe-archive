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
import android.content.res.ColorStateList;
import android.graphics.Typeface;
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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;
import java.util.function.Consumer;

/**
 * The row of chips under a category page's search, one per category with its glyph, the open one
 * outlined. A tap on a chip opens that category in place. It stays under the bar while a long page
 * scrolls, and then ends in a hairline so the rows passing under it have an edge.
 */
final class CategoryStrip extends HorizontalScrollView {
    static final String TAG = "hushtelegram_category_strip";
    /** A chip's tag is this followed by its category's id. */
    static final String CHIP = "hushtelegram_chip:";

    /** A category, as a chip shows it, and whether it holds a switch that's new ({@link NewRowDots}). */
    static final class Chip {
        final String id;
        final CharSequence title;
        final String glyph;
        final int color;
        final boolean fresh;

        Chip(String id, CharSequence title, String glyph, int color) {
            this(id, title, glyph, color, false);
        }

        Chip(String id, CharSequence title, String glyph, int color, boolean fresh) {
            this.id = id;
            this.title = title;
            this.glyph = glyph;
            this.color = color;
            this.fresh = fresh;
        }
    }

    private final LinearLayout row;
    private final ScreenColors colors;
    private String shown = "";
    /** The chips last shown, by id and dot, so a dot that comes or goes draws them again. */
    private String drawn = "";

    CategoryStrip(Context context, ScreenColors colors) {
        super(context);
        this.colors = colors;
        setTag(TAG);
        setHorizontalScrollBarEnabled(false);
        setFillViewport(false);
        row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPaddingRelative(dp(14), dp(4), dp(14), dp(8));
        addView(row, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        pin(false);
    }

    /** Shows [chips], [current] outlined, a tap on one handed to [pick]. */
    void show(List<Chip> chips, String current, Consumer<String> pick) {
        row.removeAllViews();
        shown = current;
        drawn = signature(chips);
        for (Chip chip : chips) row.addView(chip(chip, chip.id.equals(current), pick));
        // The open one in the middle of the strip, once it's laid out.
        post(this::centreShown);
    }

    /** The id of the category the strip shows as open. */
    String shown() {
        return shown;
    }

    /** Whether the strip already draws [chips], each with the dot it should have. */
    boolean draws(List<Chip> chips) {
        return drawn.equals(signature(chips));
    }

    private static String signature(List<Chip> chips) {
        StringBuilder out = new StringBuilder();
        for (Chip chip : chips) out.append(chip.id).append('|').append(chip.fresh).append('\n');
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

    private View chip(Chip chip, boolean open, Consumer<String> pick) {
        Context context = getContext();
        LinearLayout view = new LinearLayout(context);
        view.setTag(CHIP + chip.id);
        view.setOrientation(LinearLayout.HORIZONTAL);
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setMinimumHeight(dp(40));
        view.setPaddingRelative(dp(12), 0, dp(14), 0);
        GradientDrawable surface = new GradientDrawable();
        surface.setCornerRadius(dp(20));
        surface.setColor(open ? PicturePair.Palette.blend(colors.accent, colors.card, 0.15f) : colors.card);
        surface.setStroke(dp(open ? 2 : 1), open ? ColorStateList.valueOf(colors.heading) : colors.rowOutline());
        view.setBackground(new RippleDrawable(ScreenColors.interactionRipple(colors.heading), surface, null));
        view.setFocusable(true);
        view.setClickable(true);
        ImageView icon = new ImageView(context);
        icon.setImageDrawable(SettingsIcons.icon(context, chip.glyph, chip.color));
        icon.setImageTintList(ColorStateList.valueOf(chip.color));
        icon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams iconSpace = new LinearLayout.LayoutParams(dp(18), dp(18));
        iconSpace.setMarginEnd(dp(8));
        view.addView(icon, iconSpace);
        TextView name = new TextView(context);
        name.setId(android.R.id.title);
        name.setText(chip.title);
        name.setTextColor(colors.title);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        name.setSingleLine(true);
        view.addView(name);
        // The same dot the category's row wears while its page holds a new switch.
        NewRowDots.dot(view, chip.fresh, colors.accent);
        view.setOnClickListener(tapped -> pick.accept(chip.id));
        view.setAccessibilityDelegate(new AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
                info.setSelected(open);
            }
        });
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(40));
        place.setMarginEnd(dp(8));
        place.topMargin = dp(4);
        place.bottomMargin = dp(4);
        view.setLayoutParams(place);
        return view;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
