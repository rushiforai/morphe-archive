/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;

import java.util.Map;
import java.util.WeakHashMap;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * The Save to sheet's board tiles and its Profile tile, for {@link AmoledBlack}'s Black Save to
 * sheet. They are looked at before each of the sheet's frames, since Pinterest fills a tile's
 * empty slots as it binds the tile with no layout pass to catch it (#31).
 */
final class AmoledSaveTiles {
    private AmoledSaveTiles() {}

    /** The Save to sheets watched before each frame for their tiles. */
    private static final Map<View, Boolean> tiled = new WeakHashMap<>();
    /** Each Save to sheet tile slot turned black: the background Pinterest gave it, then the one it shows now. */
    private static final Map<View, Drawable[]> slots = new WeakHashMap<>();
    /** The layer type each Profile tile had before it was drawn through the levels. */
    private static final Map<View, Integer> layered = new WeakHashMap<>();

    /** A Save to sheet handed over: its tiles are looked at before each of its frames from now on, once. */
    static void watch(View sheet) {
        try {
            if (sheet != null && tiled.put(sheet, Boolean.TRUE) == null) {
                AmoledFrames.watch(sheet, "Save to sheet tiles", AmoledSaveTiles::tilesFrame);
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "Save to sheet tiles", failure);
        }
    }

    /**
     * Before each frame of an open Save to sheet (#31, #48). Pinterest binds a board tile as the
     * list scrolls, with no layout pass of the sheet, and fills each empty slot of its cover with
     * its secondary gray (#494943 on a Galaxy S22, 14.45.0). The Profile tile shows that gray too.
     * Pinterest's names for both are looked for, so a build that renames them keeps its gray.
     * Off with nothing black left costs one check of the switch.
     */
    private static void tilesFrame(View sheet) {
        boolean black = Utils.settingsReady() && Settings.BLACK_SAVE_SHEET.get() && AmoledPaint.night(sheet);
        if (black || !slots.isEmpty() || !layered.isEmpty()) paintTiles(sheet, black);
    }

    private static void paintTiles(View view, boolean black) {
        String name = view.getClass().getSimpleName();
        if ("BoardRep".equals(name)) {
            paintSlots(view, black);
            return;
        }
        if ("BoardPickerProfileSaveRowView".equals(name)) {
            paintLevels(view, black);
            return;
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) {
            View child = group.getChildAt(index);
            if (child != null) paintTiles(child, black);
        }
    }

    /** A board tile's cover slots, Pinterest's rounded image views, wherever they sit in the tile. */
    private static void paintSlots(View view, boolean black) {
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int index = 0; index < group.getChildCount(); index++) {
            View child = group.getChildAt(index);
            if (child == null) continue;
            if ("WebImageView".equals(child.getClass().getSimpleName())) paintSlot(child, black);
            else paintSlots(child, black);
        }
    }

    /**
     * Pinterest gives a cover slot its gray as a plain color each time it binds the tile, and its
     * rounded image view turns any background into a small rounded bitmap with no color to change,
     * so the whole background is swapped for black. A picture loaded into the slot draws over it.
     * The black one is known by the background the view shows right after the swap, so a gray
     * Pinterest binds in again turns black on the next frame, and off gives back its latest gray.
     */
    private static void paintSlot(View image, boolean black) {
        Drawable shown = image.getBackground();
        Drawable[] known = slots.get(image);
        boolean ours = known != null && known[1] == shown;
        if (!black) {
            if (known == null) return;
            slots.remove(image);
            if (ours) image.setBackground(known[0]);
            return;
        }
        if (ours || shown == null) return;
        image.setBackground(new ColorDrawable(Color.BLACK));
        slots.put(image, new Drawable[] {shown, image.getBackground()});
    }

    /** The lightest gray the Profile tile's levels send to black, above its #494943. */
    static final int TILE_BLACK = 0x50;

    /**
     * The Profile tile is drawn by Compose with no fill on a view, so the whole tile is drawn through
     * a layer whose levels send Pinterest's dark grays to black and keep white white: its icon, its
     * label and its check box keep their look. Off gives the tile its own layer back.
     */
    private static void paintLevels(View tile, boolean black) {
        Integer was = layered.get(tile);
        if (!black) {
            if (was == null) return;
            layered.remove(tile);
            tile.setLayerType(was, null);
            return;
        }
        if (was != null) return;
        layered.put(tile, tile.getLayerType());
        Paint levels = new Paint();
        levels.setColorFilter(new ColorMatrixColorFilter(tileLevels()));
        tile.setLayerType(View.LAYER_TYPE_HARDWARE, levels);
    }

    /** Each color channel stretched so [TILE_BLACK] and below land on black and white stays white. */
    static ColorMatrix tileLevels() {
        float scale = 255f / (255 - TILE_BLACK), shift = -TILE_BLACK * scale;
        return new ColorMatrix(new float[] {
                scale, 0, 0, 0, shift,
                0, scale, 0, 0, shift,
                0, 0, scale, 0, shift,
                0, 0, 0, 1, 0});
    }
}
