/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b23e5e6 (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for HushThreads (Threads), 2026.
 */
package app.hushpinterest.extension.pinterest.settings;

import android.content.Context;
import android.graphics.Color;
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
    static final String TAG = "hushpinterest_category_strip";
    /** A chip's tag is this followed by its category's id. */
    static final String CHIP = "hushpinterest_chip:";

    /** A category, as a chip shows it. */
    static final class Chip {
        final String id;
        final CharSequence title;
        final String glyph;

        Chip(String id, CharSequence title, String glyph) {
            this.id = id;
            this.title = title;
            this.glyph = glyph;
        }
    }

    private final LinearLayout row;
    private final ScreenColors colors;
    private String shown = "";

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
        for (Chip chip : chips) row.addView(chip(chip, chip.id.equals(current), pick));
        // The open one in view, once it's laid out.
        post(this::centreShown);
    }

    /** The id of the category the strip shows as open. */
    String shown() {
        return shown;
    }

    /** The chips are in another language now, so the next page draws them again, on the same category too. */
    void outdate() {
        shown = "";
    }

    /** The open chip in the middle, or from its beginning when large text makes it wider than the strip. */
    private void centreShown() {
        View open = row.findViewWithTag(CHIP + shown);
        if (open == null || getWidth() == 0) return;
        int target = open.getLeft() + open.getWidth() / 2 - getWidth() / 2;
        if (open.getWidth() > getWidth()) {
            boolean rightToLeft = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
            target = rightToLeft ? open.getRight() + dp(14) - getWidth() : open.getLeft() - dp(14);
        }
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
        // The page shows through a closed chip's outline, and the open one is filled as well.
        surface.setColor(open ? blend(colors.accent, colors.background, 0.15f) : colors.background);
        surface.setStroke(dp(open ? 2 : 1), open ? colors.accent : colors.outline);
        view.setBackground(new RippleDrawable(ScreenColors.interactionRipple(colors.heading), surface, null));
        view.setFocusable(true);
        view.setClickable(true);
        ImageView icon = new ImageView(context);
        icon.setImageDrawable(SettingsIcons.icon(context, chip.glyph, open ? colors.accent : colors.heading));
        icon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams iconSpace = new LinearLayout.LayoutParams(dp(18), dp(18));
        iconSpace.setMarginEnd(dp(8));
        view.addView(icon, iconSpace);
        TextView name = new TextView(context);
        name.setText(chip.title);
        name.setTextColor(colors.title);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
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
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(40));
        place.setMarginEnd(dp(8));
        view.setLayoutParams(place);
        return view;
    }

    /** [top] laid over [bottom] at [amount], fully opaque. */
    static int blend(int top, int bottom, float amount) {
        float rest = 1 - amount;
        return Color.rgb(Math.round(Color.red(top) * amount + Color.red(bottom) * rest),
                Math.round(Color.green(top) * amount + Color.green(bottom) * rest),
                Math.round(Color.blue(top) * amount + Color.blue(bottom) * rest));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
