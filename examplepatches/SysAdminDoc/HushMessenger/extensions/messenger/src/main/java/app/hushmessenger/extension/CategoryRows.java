/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for HushMessenger (Messenger), 2026.
 */
package app.hushmessenger.extension;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The main page's groups, after HushGram's CategoryGroups: a grey label over a raised card of rows, each a small grey line
 * glyph, a title and a chevron (the 2026-12-28 redesign took the colored tiles off the rows; the grid keeps them). The
 * lines between rows start under the title, so the glyphs stand in one clean column.
 */
final class CategoryRows {
    /** A row's height, where its glyph starts inside the card, the glyph's size and the room between it and the title. */
    static final int ROW_DP = SettingsUi.ROW_MIN, GLYPH_START_DP = SettingsUi.CARD_TEXT, GLYPH_DP = 22, TITLE_START_DP = 16;
    /** The room after a row's last part, the chevron or the title, to the card's end. */
    static final int END_DP = 16;
    /** The label's start inside the page's 16 dp, just in from the cards' edge (HushGram's LABEL_SIDE_DP, 20 dp in all). */
    static final int LABEL_START_DP = 4, LABEL_SIDE_DP = SettingsUi.CARD_SIDE + LABEL_START_DP;
    /** A label's room over it and under it (HushGram's LABEL_ABOVE_DP and LABEL_BELOW_DP). */
    static final int LABEL_ABOVE_DP = 14, LABEL_BELOW_DP = 4;

    private CategoryRows() { }

    /** The group's name in sentence case, like Privacy, as HushGram's redesign labels its groups. */
    static TextView label(SettingsUi ui, String words, String tag) {
        TextView label = ui.label(words);
        label.setTag(tag);
        label.setPaddingRelative(ui.dp(LABEL_START_DP), ui.dp(LABEL_ABOVE_DP), ui.dp(LABEL_START_DP), ui.dp(LABEL_BELOW_DP));
        return label;
    }

    /** A card the rows go in, with a hairline between rows that starts where the titles do. */
    static LinearLayout card(SettingsUi ui, boolean rightToLeft) {
        LinearLayout card = ui.column();
        card.setBackground(ui.cardShape());
        GradientDrawable line = new GradientDrawable();
        line.setColor(ui.divider);
        line.setSize(1, Math.max(1, Math.round(0.5f * ui.context.getResources().getDisplayMetrics().density)));
        int inset = ui.dp(TITLE_INSET_DP);
        card.setDividerDrawable(new InsetDrawable(line, rightToLeft ? 0 : inset, 0, rightToLeft ? inset : 0, 0));
        card.setShowDividers(LinearLayout.SHOW_DIVIDER_MIDDLE);
        card.setClipToOutline(true);
        return card;
    }

    /** Where a row's title starts inside its card: past the glyph and the room after it. */
    static final int TITLE_INSET_DP = GLYPH_START_DP + GLYPH_DP + TITLE_START_DP;

    /** [icon] as the row's 22 dp line glyph, in the summary grey (HushGram's SettingsIcons on its home rows). */
    static android.graphics.drawable.Drawable glyph(SettingsUi ui, String icon) {
        return SettingsIcons.icon(ui.context, icon, ui.muted);
    }

    /**
     * One row: [icon] as a grey glyph, [title], and a chevron when it [opens] a page. Read out as one button. The title is
     * the row's second child, so a dot for something new can go after it.
     */
    static LinearLayout row(SettingsUi ui, String tag, String icon, String title, boolean opens, Runnable tap) {
        Context context = ui.context;
        LinearLayout row = ui.row();
        row.setTag(tag);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(ui.dp(ROW_DP));
        // Square: the card clips the first and last rows' press to its own corners.
        row.setBackground(ui.interactive(0, 0, 0));
        // After the background, which would otherwise set the padding. The ends are the children's margins, since relative
        // padding set before the row is attached stays on the left in a mirrored layout.
        row.setPadding(0, ui.dp(8), 0, ui.dp(8));
        row.setClickable(true);
        row.setFocusable(true);
        row.setContentDescription(title);
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
        ImageView glyph = new ImageView(context);
        glyph.setImageDrawable(glyph(ui, icon));
        glyph.setScaleType(ImageView.ScaleType.FIT_CENTER);
        glyph.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        glyph.setDuplicateParentStateEnabled(true);
        LinearLayout.LayoutParams glyphSpace = new LinearLayout.LayoutParams(ui.dp(GLYPH_DP), ui.dp(GLYPH_DP));
        glyphSpace.setMarginStart(ui.dp(GLYPH_START_DP));
        row.addView(glyph, glyphSpace);
        // Every row's name in one regular weight, 17 sp (HushGram's TITLE_SP).
        TextView name = ui.text(title, SettingsUi.TITLE_SP, ui.text, false);
        name.setDuplicateParentStateEnabled(true);
        LinearLayout.LayoutParams nameSpace = new LinearLayout.LayoutParams(0, -2, 1);
        nameSpace.setMarginStart(ui.dp(TITLE_START_DP));
        nameSpace.setMarginEnd(ui.dp(opens ? 0 : END_DP));
        row.addView(name, nameSpace);
        if (opens) {
            ImageView chevron = new ImageView(context);
            chevron.setImageDrawable(new Chevron(ui.muted, ui.dp(2)));
            chevron.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            chevron.setDuplicateParentStateEnabled(true);
            LinearLayout.LayoutParams chevronSpace = new LinearLayout.LayoutParams(ui.dp(20), ui.dp(20));
            chevronSpace.setMarginStart(ui.dp(8));
            chevronSpace.setMarginEnd(ui.dp(END_DP));
            row.addView(chevron, chevronSpace);
        }
        row.setOnClickListener(view -> tap.run());
        return row;
    }

    /** The row's title, which carries the dot for something new. */
    static TextView title(LinearLayout row) {
        View second = row.getChildAt(1);
        return (TextView) (second instanceof LinearLayout ? ((LinearLayout) second).getChildAt(0) : second);
    }

    /** Puts [words] in a muted line under the row's title, for a state like On or Off, and returns the line. */
    static TextView line(SettingsUi ui, LinearLayout row, String words) {
        TextView title = title(row);
        LinearLayout column;
        if (title.getParent() != row) {
            column = (LinearLayout) title.getParent();
        } else {
            column = ui.column();
            LinearLayout.LayoutParams wordsSpace = (LinearLayout.LayoutParams) title.getLayoutParams();
            row.removeView(title);
            column.addView(title, new LinearLayout.LayoutParams(-1, -2));
            row.addView(column, 1, wordsSpace);
        }
        TextView line = ui.text(words, SettingsUi.SUMMARY_SP, ui.muted, false);
        LinearLayout.LayoutParams lineSpace = new LinearLayout.LayoutParams(-1, -2);
        lineSpace.topMargin = ui.dp(2);
        column.addView(line, lineSpace);
        return line;
    }

    /**
     * Puts [words], a short state like On or Off, at the end of the row's title line before its chevron (HushGram's value
     * at the end, 2026-12-28), and returns it.
     */
    static TextView value(SettingsUi ui, LinearLayout row, String words) {
        TextView value = ui.text(words, SettingsUi.SUMMARY_SP, ui.muted, false);
        value.setSingleLine(true);
        value.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_END);
        value.setDuplicateParentStateEnabled(true);
        LinearLayout.LayoutParams space = new LinearLayout.LayoutParams(-2, -2);
        space.setMarginStart(ui.dp(12));
        // After the glyph and the title, before a chevron.
        row.addView(value, 2, space);
        endsRow(ui, row, value, END_DP);
        return value;
    }

    /** With no chevron after [part], it takes the title's room at the row's end, [end] dp in from it. */
    private static void endsRow(SettingsUi ui, LinearLayout row, View part, int end) {
        if (row.indexOfChild(part) != row.getChildCount() - 1) return;
        ((LinearLayout.LayoutParams) row.getChildAt(1).getLayoutParams()).setMarginEnd(0);
        ((LinearLayout.LayoutParams) part.getLayoutParams()).setMarginEnd(ui.dp(end));
    }

    /**
     * A plain "?" at the end of the row's title line, before its chevron, that runs [open] (HushGram's Row.explained,
     * 2026-12-28): what the row does sits behind it instead of on a line under the name. A screen reader hears it in the
     * row's own description, so the "?" itself stays out of its way.
     */
    static View help(SettingsUi ui, LinearLayout row, Runnable open) {
        ImageView mark = new ImageView(ui.context);
        mark.setTag(row.getTag() + "_help");
        int size = Math.max(ui.dp(16), Math.round(ui.dp(SettingsUi.TITLE_SP) * 0.9f * ui.context.getResources().getConfiguration().fontScale));
        DescriptionInfo.Mark glyph = new DescriptionInfo.Mark(ui.hint, size);
        glyph.setBounds(0, 0, size, size);
        mark.setImageDrawable(glyph);
        mark.setScaleType(ImageView.ScaleType.CENTER);
        mark.setBackground(ui.interactive(0, 0, 12));
        mark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        mark.setFocusable(false);
        mark.setOnClickListener(view -> open.run());
        // A fingertip's room around the small glyph, which keeps the rows' end line.
        row.addView(mark, 2, new LinearLayout.LayoutParams(ui.dp(40), ui.dp(40)));
        endsRow(ui, row, mark, END_DP - 12);
        return mark;
    }

    /** Dims a row that can't do anything here and says why under its title, which keeps its full contrast. */
    static void unavailable(SettingsUi ui, LinearLayout row, String why) {
        row.setOnClickListener(null);
        row.setClickable(false);
        row.setEnabled(false);
        row.getChildAt(0).setAlpha(0.38f);
        TextView title = title(row);
        title.setAlpha(0.38f);
        LinearLayout words = ui.column();
        row.removeView(title);
        LinearLayout.LayoutParams wordsSpace = (LinearLayout.LayoutParams) title.getLayoutParams();
        words.addView(title, new LinearLayout.LayoutParams(-1, -2));
        TextView reason = ui.text(why, SettingsUi.SUMMARY_SP, ui.muted, false);
        reason.setTag(row.getTag() + "_unavailable");
        LinearLayout.LayoutParams reasonSpace = new LinearLayout.LayoutParams(-1, -2);
        reasonSpace.topMargin = ui.dp(2);
        words.addView(reason, reasonSpace);
        row.addView(words, 1, wordsSpace);
        row.setContentDescription(title.getText() + ". " + why);
    }
}
