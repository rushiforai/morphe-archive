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
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The top of a category's page: its colored tile with the glyph in white, and its name beside it
 * in large bold type, the two together in the middle of the page. One compact row, the same shape
 * as the main page's header.
 */
final class PageHero {
    /** Tags of its parts, for the tests. */
    static final String ROW = "hushpinterest_page_hero";
    static final String TILE = "hushpinterest_page_hero_tile";
    static final String NAME = "hushpinterest_page_hero_name";
    static final int TOP_DP = 6;
    static final int BOTTOM_DP = 8;
    private static final int LARGEST_SP = 22;
    private static final int SMALLEST_SP = 16;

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

        TextView name = new TextView(context);
        name.setTag(NAME);
        name.setText(title);
        name.setTextColor(ScreenColors.DEFAULT.title);
        name.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        fitOneLine(name, context.getResources().getConfiguration().screenWidthDp * density
                - 2 * side - size - tileSpace.getMarginEnd());
        // A name too long for one line even then wraps under itself rather than losing its end.
        ScreenColors.splitLongWords(name);
        name.setGravity(Gravity.CENTER_VERTICAL);
        name.setAccessibilityHeading(true);
        row.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return row;
    }

    /** The largest size from 22 sp down to 16 that keeps [name] on one line [room] pixels wide. */
    private static void fitOneLine(TextView name, float room) {
        int size = LARGEST_SP;
        do name.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        while (name.getPaint().measureText(name.getText().toString()) > room && --size >= SMALLEST_SP);
    }
}
