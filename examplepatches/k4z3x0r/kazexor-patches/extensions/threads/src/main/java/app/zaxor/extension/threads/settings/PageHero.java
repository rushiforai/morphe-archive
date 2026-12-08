/*
 * Ported and adapted for KazeXor Patches (Threads X0R) from
 * https://github.com/SysAdminDoc/HushThreads (GPL-3.0).
 * Original upstream copyright and license notices preserved below.
 */
/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for HushThreads (Threads), 2026.
 */
package app.zaxor.extension.threads.settings;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.zaxor.aurora.AuroraTokens;

/**
 * The top of a category's page: its colored tile with the glyph in white, and its name beside it
 * in large bold type, the two together in the middle of the page. One compact row, the same shape
 * as the main page's header.
 */
final class PageHero {
    /** Tags of its parts, for the tests. */
    static final String ROW = "hushthreads_page_hero";
    static final String TILE = "hushthreads_page_hero_tile";
    static final String NAME = "hushthreads_page_hero_name";
    static final int TOP_DP = 6;
    static final int BOTTOM_DP = 8;

    private PageHero() {
    }

    static View build(Context context, CharSequence title, int color, String glyph) {
        float density = context.getResources().getDisplayMetrics().density;
        int side = Math.round((ScreenColors.CARD_SIDE_DP + 14) * density);
        LinearLayout row = new LinearLayout(context);
        row.setTag(ROW);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        row.setPaddingRelative(side, Math.round(TOP_DP * density), side, Math.round(BOTTOM_DP * density));

        ImageView tile = new ImageView(context);
        tile.setTag(TILE);
        tile.setImageDrawable(SettingsIcons.icon(context, glyph, Color.WHITE));
        tile.setImageTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
        tile.setBackground(CategoryTiles.tile(context, color, CategoryTiles.HERO_RADIUS_DP));
        int inset = Math.round(CategoryTiles.HERO_INSET_DP * density);
        tile.setPadding(inset, inset, inset, inset);
        tile.setScaleType(ImageView.ScaleType.FIT_CENTER);
        tile.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int size = Math.round(CategoryTiles.HERO_TILE_DP * density);
        LinearLayout.LayoutParams tileSpace = new LinearLayout.LayoutParams(size, size);
        tileSpace.setMarginEnd(Math.round(12 * density));
        row.addView(tile, tileSpace);

        AuroraTokens.AuroraPalette ap = ScreenColors.aurora(context);
        TextView name = new TextView(context);
        name.setTag(NAME);
        name.setText(title);
        name.setTextColor(ap.textPrimary);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        name.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        // A long name at a large text size wraps under itself rather than losing its end.
        name.setGravity(Gravity.CENTER_VERTICAL);
        name.setAccessibilityHeading(true);
        row.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setMinimumHeight(Math.round(64 * density));
        return row;
    }
}
