/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for HushMessenger (Messenger), 2026.
 */
package app.hushmessenger.extension;

import android.content.Context;
import android.graphics.Typeface;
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
 * The main page's groups, after HushGram's CategoryGroups: a small-caps label over a raised card of rows, each a colored
 * tile, a title and a chevron. The lines between rows start under the title, so the tiles stand in one clean column.
 */
final class CategoryRows {
    /** A row's height, and where its tile and title start inside the card. */
    static final int ROW_DP = 56, TILE_START_DP = 12, TITLE_START_DP = 16;
    /** The room after a row's last part, the chevron or the title, to the card's end. */
    static final int END_DP = 16;
    /** The label's start inside the page's 18 dp, so it lines up with the tiles: 32 dp from the screen's edge. */
    static final int LABEL_START_DP = 14;

    private CategoryRows() { }

    /** The group's name in small capitals, like PRIVACY. Already in its language's capitals. */
    static TextView label(SettingsUi ui, String words, String tag) {
        TextView label = ui.text(words, 13, ui.muted, true);
        label.setTag(tag);
        label.setLetterSpacing(0.06f);
        label.setAccessibilityHeading(true);
        label.setPaddingRelative(ui.dp(LABEL_START_DP), ui.dp(22), ui.dp(LABEL_START_DP), ui.dp(8));
        return label;
    }

    /** A card the rows go in, with a hairline between rows that starts where the titles do. */
    static LinearLayout card(SettingsUi ui, boolean rightToLeft) {
        LinearLayout card = ui.column();
        card.setBackground(ui.cardShape());
        GradientDrawable line = new GradientDrawable();
        line.setColor(ui.divider);
        line.setSize(1, Math.max(1, Math.round(0.5f * ui.context.getResources().getDisplayMetrics().density)));
        int inset = ui.dp(TILE_START_DP + CategoryTiles.TILE_DP + TITLE_START_DP);
        card.setDividerDrawable(new InsetDrawable(line, rightToLeft ? 0 : inset, 0, rightToLeft ? inset : 0, 0));
        card.setShowDividers(LinearLayout.SHOW_DIVIDER_MIDDLE);
        card.setClipToOutline(true);
        return card;
    }

    /**
     * One row: [icon] on a [color] tile, [title], and a chevron when it [opens] a page. Read out as one button. The title
     * is the row's second child, so a dot for something new can go after it.
     */
    static LinearLayout row(SettingsUi ui, String tag, String icon, int color, String title, boolean opens, Runnable tap) {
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
        ImageView tile = new ImageView(context);
        tile.setImageDrawable(CategoryTiles.tile(context, icon, color, CategoryTiles.TILE_DP, CategoryTiles.GLYPH_INSET_DP,
            CategoryTiles.RADIUS_DP));
        tile.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        tile.setDuplicateParentStateEnabled(true);
        LinearLayout.LayoutParams tileSpace = new LinearLayout.LayoutParams(ui.dp(CategoryTiles.TILE_DP), ui.dp(CategoryTiles.TILE_DP));
        tileSpace.setMarginStart(ui.dp(TILE_START_DP));
        row.addView(tile, tileSpace);
        TextView name = ui.text(title, 16, ui.text, false);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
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
        TextView line = ui.text(words, 13, ui.muted, false);
        LinearLayout.LayoutParams lineSpace = new LinearLayout.LayoutParams(-1, -2);
        lineSpace.topMargin = ui.dp(2);
        column.addView(line, lineSpace);
        return line;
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
        TextView reason = ui.text(why, 13, ui.muted, false);
        reason.setTag(row.getTag() + "_unavailable");
        LinearLayout.LayoutParams reasonSpace = new LinearLayout.LayoutParams(-1, -2);
        reasonSpace.topMargin = ui.dp(2);
        words.addView(reason, reasonSpace);
        row.addView(words, 1, wordsSpace);
        row.setContentDescription(title.getText() + ". " + why);
    }
}
