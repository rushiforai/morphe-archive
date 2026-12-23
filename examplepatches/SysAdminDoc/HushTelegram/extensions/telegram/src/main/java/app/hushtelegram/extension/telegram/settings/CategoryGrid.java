/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b23e5e6 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026. HushGram's settings look
 * (https://github.com/SysAdminDoc/HushGram), by way of HushThreads.
 *
 * Forked from https://github.com/SysAdminDoc/HushGram at 28c5df9ec (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 */
package app.hushtelegram.extension.telegram.settings;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.preference.Preference;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The main page's categories as tiles in two columns (three on a screen 600 dp wide or more), in
 * place of their rows on the group cards. One row of the list holds the whole grid. A tile shows
 * the category's colored tile, its name and what its page holds, and a tap opens that page, as the
 * category's row does.
 */
@SuppressWarnings("deprecation")
final class CategoryGrid extends Preference {
    static final String KEY = "hushtelegram_category_grid";
    /** Marks a tile's view, so a test can find it. */
    static final String TILE_TAG = "hushtelegram_category_tile";
    /** The room between two tiles, and the margin around each. */
    private static final int GAP_DP = 4;
    private static final int PADDING_DP = 14;
    private static final int MIN_HEIGHT_DP = 64;

    /** What a tap on a tile does: opens the page of the category with route id [id]. */
    interface Opener {
        void open(String id);
    }

    /**
     * One category on the grid: its route id, its name, what its page holds, if a line says it,
     * and whether it holds a switch that's new ({@link NewRowDots}).
     */
    static final class Tile {
        final String id;
        final CharSequence title;
        @Nullable final CharSequence detail;
        final boolean fresh;

        Tile(String id, CharSequence title, @Nullable CharSequence detail) {
            this(id, title, detail, false);
        }

        Tile(String id, CharSequence title, @Nullable CharSequence detail, boolean fresh) {
            this.id = id;
            this.title = title;
            this.detail = detail;
            this.fresh = fresh;
        }
    }

    private final Opener opener;
    private List<Tile> tiles = Collections.emptyList();

    CategoryGrid(Context context, Opener opener) {
        super(context);
        this.opener = opener;
        setKey(KEY);
        setPersistent(false);
        // The tiles take the taps, so the row that holds them is never one to select.
        setSelectable(false);
    }

    /** The categories to show, in the main page's order. */
    void show(List<Tile> next) {
        tiles = new ArrayList<>(next);
    }

    List<Tile> tiles() {
        return tiles;
    }

    /** The tile of the category with route id [id] in [grid], a view this row drew, or null. */
    @Nullable
    static View tileOf(View grid, @Nullable String id) {
        if (id == null) return null;
        if (grid instanceof TileView && id.equals(((TileView) grid).tile.id)) return grid;
        if (grid instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) grid;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = tileOf(group.getChildAt(i), id);
                if (found != null) return found;
            }
        }
        return null;
    }

    @Override
    protected View onCreateView(ViewGroup parent) {
        LinearLayout grid = new LinearLayout(getContext());
        grid.setOrientation(LinearLayout.VERTICAL);
        return grid;
    }

    @Override
    protected void onBindView(View view) {
        LinearLayout grid = (LinearLayout) view;
        grid.removeAllViews();
        Context context = grid.getContext();
        int gap = dp(context, GAP_DP);
        // With each tile's own margin, the tiles' outer edges line up with the cards around them.
        int inset = dp(context, ScreenColors.CARD_INSET - GAP_DP);
        grid.setPaddingRelative(inset, gap, inset, gap);
        int columns = context.getResources().getConfiguration().screenWidthDp >= 600 ? 3 : 2;
        for (int start = 0; start < tiles.size(); start += columns) {
            LinearLayout line = new LinearLayout(context);
            line.setOrientation(LinearLayout.HORIZONTAL);
            for (int column = 0; column < columns; column++) {
                int at = start + column;
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.MATCH_PARENT, 1);
                params.setMargins(gap, gap, gap, gap);
                if (at < tiles.size()) line.addView(tile(context, tiles.get(at)), params);
                else line.addView(new View(context), params);
            }
            grid.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }
    }

    private View tile(Context context, Tile category) {
        ScreenColors colors = ScreenColors.DEFAULT;
        int pad = dp(context, PADDING_DP);
        TileView tile = new TileView(context, category);
        tile.setTag(TILE_TAG);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.START);
        tile.setPaddingRelative(pad, pad, pad, pad);
        tile.setMinimumHeight(dp(context, MIN_HEIGHT_DP));
        tile.setClickable(true);
        tile.setFocusable(true);
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(colors.card);
        surface.setCornerRadius(dp(context, ScreenColors.CARD_RADIUS));
        // The card's own color until focus outlines it, as the rows' cards are.
        surface.setStroke(dp(context, 1), colors.rowOutline());
        tile.setBackground(new RippleDrawable(ScreenColors.interactionRipple(colors.heading), surface, null));

        // The same colored tile and white glyph the category's row wears.
        ImageView icon = new ImageView(context);
        icon.setImageDrawable(SettingsIcons.icon(context, CategoryTiles.glyphOf(category.id), Color.WHITE));
        icon.setBackground(CategoryTiles.tile(context, CategoryTiles.colorOf(category.id), CategoryTiles.RADIUS_DP));
        int inset = dp(context, CategoryTiles.GLYPH_INSET_DP);
        icon.setPadding(inset, inset, inset, inset);
        icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int size = dp(context, CategoryTiles.TILE_DP);
        tile.addView(icon, new LinearLayout.LayoutParams(size, size));

        TextView title = new TextView(context);
        title.setId(android.R.id.title);
        title.setText(category.title);
        title.setTextColor(colors.title);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.topMargin = dp(context, 10);
        tile.addView(title, titleParams);
        // The same dot the category's row wears while its page holds a new switch.
        NewRowDots.dot(tile, category.fresh, colors.accent);

        if (!TextUtils.isEmpty(category.detail)) {
            TextView summary = new TextView(context);
            summary.setId(android.R.id.summary);
            summary.setText(category.detail);
            summary.setTextColor(colors.summary);
            summary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            summary.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            LinearLayout.LayoutParams summaryParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            summaryParams.topMargin = dp(context, 2);
            tile.addView(summary, summaryParams);
        }
        tile.setOnClickListener(tapped -> opener.open(category.id));
        tile.setAccessibilityDelegate(new TileSemantics(category));
        return tile;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /** A tile's view, which knows its category, so Back can give it a screen reader's focus. */
    static final class TileView extends LinearLayout {
        final Tile tile;

        TileView(Context context, Tile tile) {
            super(context);
            this.tile = tile;
        }
    }

    /** A tile is a button, named by its category's name and what its page holds. */
    private final class TileSemantics extends View.AccessibilityDelegate {
        private final Tile category;

        TileSemantics(Tile category) {
            this.category = category;
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(host, info);
            info.setClassName(Button.class.getName());
            CharSequence name = category.fresh ? NewRowDots.spoken(category.title) : category.title;
            info.setContentDescription(TextUtils.isEmpty(category.detail) ? name
                    : TextUtils.concat(name, "\n", category.detail));
            info.setClickable(true);
            if (!info.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK)) {
                info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK);
            }
        }

        @Override
        public boolean performAccessibilityAction(View host, int action, Bundle arguments) {
            if (action == AccessibilityNodeInfo.ACTION_CLICK) {
                opener.open(category.id);
                return true;
            }
            return super.performAccessibilityAction(host, action, arguments);
        }
    }
}
