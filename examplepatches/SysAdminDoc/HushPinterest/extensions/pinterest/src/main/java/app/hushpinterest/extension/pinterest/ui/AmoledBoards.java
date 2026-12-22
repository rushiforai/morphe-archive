/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;

import java.util.Map;
import java.util.WeakHashMap;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Black board and profile buttons for {@link AmoledBlack}: the gray bar that floats over a board,
 * the filter buttons on a profile and the empty header card on Edit board. The bar is a card whose
 * tint changes. The filter buttons are drawn by Compose with no fill on a view, so their tints go
 * through the levels curve, which maps Pinterest's dark grays to black and keeps white white.
 */
final class AmoledBoards {
    private AmoledBoards() {}

    /** The board and profile pieces handed over so far, each repainted after its layout passes. */
    private static final Map<View, Piece> pieces = new WeakHashMap<>();
    /** The background each board header image had before it turned black. */
    private static final Map<View, Drawable> headerFills = new WeakHashMap<>();

    /** board_header_image's and board_header_image_blur's ids, read once, 0 for a build without one. */
    static int headerImage = -1, headerBlur = -1;

    /** The views' fills and tints, which off, Pause or light mode give back, follow on their layout passes. */
    private static final View.OnLayoutChangeListener REPAINT_PIECE =
            (view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                try {
                    Piece piece = pieces.get(view);
                    if (piece != null) paintPiece(view, piece, Utils.settingsReady() && Settings.BLACK_BOARDS.get() && AmoledPaint.night(view));
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.AMOLED_BLACK, "board and profile buttons layout", failure);
                }
            };

    /** See {@link AmoledBlack#boardToolBar}. */
    static void boardToolBar(View bar) {
        handedOver(bar, Piece.TOOL_BAR, "board tool bar");
    }

    /** See {@link AmoledBlack#profileFilters}. */
    static void profileFilters(View row) {
        handedOver(row, Piece.FILTERS, "profile filters");
    }

    /** See {@link AmoledBlack#boardHeader}. */
    static void boardHeader(View header) {
        handedOver(header, Piece.HEADER, "board header");
    }

    /** What a board or profile piece is, which says how it's painted. */
    private enum Piece { TOOL_BAR, FILTERS, HEADER }

    private static void handedOver(View view, Piece piece, String what) {
        try {
            if (view == null) return;
            if (pieces.put(view, piece) == null) {
                view.addOnLayoutChangeListener(REPAINT_PIECE);
                if (piece == Piece.FILTERS) {
                    AmoledFrames.watch(view, "profile filters frame",
                            row -> tintButtons(row, Utils.settingsReady() && Settings.BLACK_BOARDS.get() && AmoledPaint.night(row)));
                }
            }
            paintPiece(view, piece, UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.BLACK_BOARDS) && AmoledPaint.night(view));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, what, failure);
        }
    }

    private static void paintPiece(View view, Piece piece, boolean black) {
        switch (piece) {
            case TOOL_BAR:
                AmoledPaint.paintCard(view, black);
                break;
            case FILTERS:
                tintButtons(view, black);
                break;
            default:
                if (headerImage < 0) headerImage = AmoledPaint.id(view, "board_header_image");
                if (headerBlur < 0) headerBlur = AmoledPaint.id(view, "board_header_image_blur");
                if (headerImage != 0) paintHeaderFill(view.findViewById(headerImage), black);
                if (headerBlur != 0) paintHeaderFill(view.findViewById(headerBlur), black);
        }
    }

    /**
     * The header's gray is sema_color_background_secondary, at night a light gray at 30% (#4D72727E
     * in 14.44.0) that reads #333339 over the page. Pinterest's image view hands its background to
     * the rounded image inside it, which turns any fill into a small bitmap with no color to change
     * (seen on a Galaxy S25, #39), so the whole background is swapped for black and given back.
     */
    private static void paintHeaderFill(View view, boolean black) {
        if (view == null) return;
        if (!black) {
            Drawable original = headerFills.remove(view);
            if (original != null) view.setBackground(original);
            return;
        }
        Drawable background = view.getBackground();
        if (background == null || headerFills.containsKey(view)) return;
        headerFills.put(view, background);
        view.setBackground(new ColorDrawable(Color.BLACK));
    }

    /**
     * Every button in the row that has a fill under a tint takes Pinterest's tint through the
     * levels curve, or gets Pinterest's own tint back. The row's labels and icons stay as they are.
     */
    private static void tintButtons(View view, boolean black) {
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) tintButtons(group.getChildAt(index), black);
        }
        ColorStateList tint = view.getBackgroundTintList();
        if (tint == null || view.getBackground() == null) return;
        if (!black) {
            if (tint instanceof AmoledGrays.LeveledTint) view.setBackgroundTintList(((AmoledGrays.LeveledTint) tint).original);
            return;
        }
        if (tint instanceof AmoledGrays.LeveledTint) return;
        view.setBackgroundTintList(new AmoledGrays.LeveledTint(tint));
        Logger.printDebug(() -> "Profile filter " + view.getClass().getSimpleName() + " tinted black");
    }
}
