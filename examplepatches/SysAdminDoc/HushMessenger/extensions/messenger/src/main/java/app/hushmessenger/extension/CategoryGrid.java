/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for HushMessenger (Messenger), 2026.
 */
package app.hushmessenger.extension;

import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * A group's categories as tiles in two columns, three on a screen 600 dp wide or more, in place of a row each (HushGram's
 * CategoryGrid). A tile shows the category's colored icon over its name, and a tap opens its page like the row does.
 */
final class CategoryGrid {
    static final String TILE = "home_tile_";
    static final int TILE_MIN_DP = 88, GAP_DP = 5;

    private CategoryGrid() { }

    /**
     * The grid for [ids], each named by [names] and drawn with [icons]. Each tile goes into [tiles] by its id, and a tap
     * hands its id to [open].
     */
    static LinearLayout build(SettingsUi ui, List<String> ids, Map<String, String> names, Map<String, String> icons,
                              Map<String, LinearLayout> tiles, Consumer<String> open) {
        LinearLayout grid = ui.column();
        int gap = ui.dp(GAP_DP);
        int columns = ui.context.getResources().getConfiguration().screenWidthDp >= 600 ? 3 : 2;
        for (int start = 0; start < ids.size(); start += columns) {
            LinearLayout line = ui.row();
            for (int column = 0; column < columns; column++) {
                int at = start + column;
                LinearLayout.LayoutParams space = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
                space.setMargins(gap, gap, gap, gap);
                if (at < ids.size()) {
                    String id = ids.get(at);
                    LinearLayout tile = tile(ui, id, names.get(id), icons.get(id), () -> open.accept(id));
                    tiles.put(id, tile);
                    line.addView(tile, space);
                } else {
                    line.addView(new View(ui.context), space);
                }
            }
            grid.addView(line, new LinearLayout.LayoutParams(-1, -2));
        }
        return grid;
    }

    /** One tile: the 30 dp colored icon, then the name, read out as one button. The name is the second child. */
    private static LinearLayout tile(SettingsUi ui, String id, String name, String icon, Runnable tap) {
        LinearLayout tile = ui.column();
        tile.setTag(TILE + id);
        tile.setGravity(Gravity.START);
        tile.setBackground(ui.interactive(ui.card, ui.outline, 14));
        // After the background, which would otherwise set the padding.
        tile.setPadding(ui.dp(14), ui.dp(14), ui.dp(14), ui.dp(14));
        tile.setMinimumHeight(ui.dp(TILE_MIN_DP));
        tile.setClickable(true);
        tile.setFocusable(true);
        tile.setContentDescription(name);
        tile.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
        ImageView glyph = new ImageView(ui.context);
        glyph.setImageDrawable(CategoryTiles.tile(ui.context, icon, CategoryTiles.color(id), CategoryTiles.TILE_DP,
            CategoryTiles.GLYPH_INSET_DP, CategoryTiles.RADIUS_DP));
        glyph.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        tile.addView(glyph, new LinearLayout.LayoutParams(ui.dp(CategoryTiles.TILE_DP), ui.dp(CategoryTiles.TILE_DP)));
        TextView title = ui.text(name, 15, ui.text, false);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        LinearLayout.LayoutParams titleSpace = new LinearLayout.LayoutParams(-1, -2);
        titleSpace.topMargin = ui.dp(10);
        tile.addView(title, titleSpace);
        tile.setOnClickListener(view -> tap.run());
        return tile;
    }

    /** Where the grid goes: out by a tile's margin at each side, so the tiles' edges line up with the cards'. */
    static LinearLayout.LayoutParams space(SettingsUi ui) {
        LinearLayout.LayoutParams space = new LinearLayout.LayoutParams(-1, -2);
        space.setMargins(-ui.dp(GAP_DP), 0, -ui.dp(GAP_DP), 0);
        return space;
    }

    /** The tile's name, which carries the dot for something new. */
    static TextView title(LinearLayout tile) { return (TextView) tile.getChildAt(1); }
}
