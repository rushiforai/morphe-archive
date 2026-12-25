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
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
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
 * HushGram's row of chips on a category's page: every category with its glyph and name, sideways, the open one outlined
 * in the accent. A tap puts that category on the page in place of this one, so moving between them doesn't go back
 * through the main page, and Back still returns there. It sits under the bar, so it stays at the top while a long page
 * scrolls, on the page's color over a half-dp hairline that gives the rows scrolling under it an edge.
 */
final class CategoryStrip {
    static final String TAG = "category_strip", CHIP = "chip_";
    /** HushGram's 40 dp pill, drawn in the middle of a 48 dp touch area. */
    static final int PILL_DP = 40, TOUCH_DP = 48;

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
        scroll.setBackground(surface(ui));
        row = new LinearLayout(ui.context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        // A chip's 48 dp touch area holds its 40 dp pill, so 4 dp above and below each one are already its own.
        row.setPaddingRelative(ui.dp(14), 0, ui.dp(14), ui.dp(4));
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

    /** One chip per category, [chips] as id, name and glyph, in page order. [opener] gets a tapped category's id. */
    void fill(List<String[]> chips, Consumer<String> opener) {
        row.removeAllViews();
        for (String[] chip : chips) {
            LinearLayout.LayoutParams space = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            space.setMarginEnd(ui.dp(8));
            row.addView(chip(chip[0], chip[1], chip[2], opener), space);
        }
        open = "";
    }

    /** Marks [id]'s chip as the open one and scrolls it to the middle where it can go. */
    void select(String id) {
        if (id.equals(open)) return;
        open = id;
        View current = null;
        for (int i = 0; i < row.getChildCount(); i++) {
            LinearLayout chip = (LinearLayout) row.getChildAt(i);
            boolean selected = (CHIP + id).equals(chip.getTag());
            paint(chip, selected);
            if (selected) current = chip;
        }
        if (current == null) return;
        View chip = current;
        scroll.post(() -> {
            int x = chip.getLeft() - (scroll.getWidth() - chip.getWidth()) / 2;
            scroll.scrollTo(Math.max(0, x), 0);
        });
    }

    private LinearLayout chip(String id, String name, String glyph, Consumer<String> opener) {
        LinearLayout chip = new LinearLayout(ui.context);
        chip.setTag(CHIP + id);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setPaddingRelative(ui.dp(12), 0, ui.dp(14), 0);
        chip.setMinimumHeight(ui.dp(TOUCH_DP));
        chip.setClickable(true);
        chip.setFocusable(true);
        chip.setContentDescription(name);
        ImageView icon = new ImageView(ui.context);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        icon.setTag(glyph);
        chip.addView(icon, new LinearLayout.LayoutParams(ui.dp(18), ui.dp(18)));
        TextView title = ui.text(name, 14, ui.text, false);
        title.setSingleLine(true);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams titleSpace = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleSpace.setMarginStart(ui.dp(8));
        chip.addView(title, titleSpace);
        chip.setOnClickListener(view -> {
            if (!view.isSelected()) opener.accept(id);
        });
        chip.setAccessibilityDelegate(new View.AccessibilityDelegate() {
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
        paint(chip, false);
        return chip;
    }

    /** An open chip: the accent's 2 dp outline over a fill with 15% of it, and its glyph in the accent. */
    private void paint(LinearLayout chip, boolean selected) {
        chip.setSelected(selected);
        GradientDrawable fill = new GradientDrawable();
        fill.setColor(selected ? blend(ui.card, ui.accent) : ui.card);
        fill.setCornerRadius(ui.dp(PILL_DP / 2));
        fill.setStroke(ui.dp(selected ? 2 : 1), selected ? ui.accent : ui.outline);
        // With no mask, the press stays inside the pill.
        RippleDrawable press = new RippleDrawable(android.content.res.ColorStateList.valueOf(ui.ripple), fill, null);
        int inset = ui.dp((TOUCH_DP - PILL_DP) / 2);
        press.setLayerInset(0, 0, inset, 0, inset);
        chip.setBackground(press);
        ImageView icon = (ImageView) chip.getChildAt(0);
        icon.setImageDrawable(SettingsIcons.icon(ui.context, (String) icon.getTag(), selected ? ui.accent : ui.heading));
    }

    static int blend(int base, int accent) {
        return Color.argb(255,
            (Color.red(base) * 85 + Color.red(accent) * 15) / 100,
            (Color.green(base) * 85 + Color.green(accent) * 15) / 100,
            (Color.blue(base) * 85 + Color.blue(accent) * 15) / 100);
    }
}
