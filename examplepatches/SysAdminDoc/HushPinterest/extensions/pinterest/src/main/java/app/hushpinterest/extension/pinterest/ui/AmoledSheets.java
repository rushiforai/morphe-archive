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
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.BooleanSetting;

/**
 * The sheets and menus that slide up, for {@link AmoledBlack}: the comments sheet, a pin's menu and
 * its See more and See less cards, the Save to sheet in both its forms, and Pinterest's other
 * Gestalt sheets, lego menus and a pin's details drawer, each behind its own switch. They are
 * painted as Pinterest finishes building them and again after their layout passes. The strip
 * behind the gesture handle is black while a black sheet is open, and gets its page's color back
 * when the sheet leaves.
 */
final class AmoledSheets {
    private AmoledSheets() {}

    /** The sheets handed over so far. Each one repaints after its layout passes. */
    private static final Map<View, Sheet> sheets = new WeakHashMap<>();

    /**
     * Pinterest can give a sheet another background after it has handed the sheet over, and off or
     * Pause should give the gray back while the sheet is still open. Both come with a layout pass.
     */
    private static final View.OnLayoutChangeListener REPAINT_SHEET =
            (sheet, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                try {
                    Sheet known = sheets.get(sheet);
                    if (known != null) paintSheet(sheet, known, Utils.settingsReady() && switchOf(sheet, known).get() && AmoledPaint.night(sheet));
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.AMOLED_BLACK, "sheet layout", failure);
                }
            };

    /** See {@link AmoledBlack#comments}. */
    static void comments(View sheet) {
        built(sheet, Settings.BLACK_COMMENTS, false, false, true, false, "comment_starters", null, "comments",
                "comments_feed", "comment_bottom_bar", "floating_comment_view", "comment_reaction_header",
                "community_insight_comment_header");
    }

    /** See {@link AmoledBlack#pinMenu}. */
    static void pinMenu(View sheet) {
        built(sheet, Settings.BLACK_PIN_MENU, false, false, false, false, null, null, "pin menu", "modal_header", "modal_container");
    }

    /** See {@link AmoledBlack#saveSheet}. */
    static void saveSheet(View sheet) {
        built(sheet, Settings.BLACK_SAVE_SHEET, false, false, false, false, null, null, "Save to sheet", "draggable_sheet",
                "gestalt_sheet_header", "gestalt_sheet_container", "sheet_overlay_container", "sheet_scroll_view",
                "sheet_scroll_inner_layout", "footer_container");
        AmoledSaveTiles.watch(sheet);
    }

    /** See {@link AmoledBlack#listSaveSheet}. */
    static void listSaveSheet(View sheet) {
        built(sheet, Settings.BLACK_SAVE_SHEET, false, false, false, true, "board_picker_search_bar",
                "board_picker_search_bar", "list Save to sheet", "board_picker_bottom_sheet_view", "bottom_sheet_view",
                "header_view", "fl_empty_state_footer_text", "p_recycler_view", "loading_container", "section_picker_wrapper",
                "create_board_cell_id");
    }

    /** See {@link AmoledBlack#gestaltSheet}. */
    static void gestaltSheet(View sheet) {
        built(sheet, Settings.BLACK_SHEETS, true, false, false, false, null, "collab_board_rep", "sheet", "draggable_sheet", "gestalt_sheet_header",
                "gestalt_sheet_container", "sheet_overlay_container", "sheet_scroll_view", "sheet_scroll_inner_layout",
                "gestalt_sheet_footer", "footer_container");
    }

    /** See {@link AmoledBlack#legoModal}. */
    static void legoModal(View menu) {
        built(menu, Settings.BLACK_SHEETS, true, true, false, false, null, null, "menu", "modal_header", "modal_container",
                "lego_modal_scroll_view", "lego_modal_container", "lego_modal_content_container", "lego_close_container",
                "lego_close_container_sticky");
    }

    /** See {@link AmoledBlack#pinDetails}. */
    static void pinDetails(View drawer) {
        built(drawer, Settings.BLACK_SHEETS, true, false, false, false, null, null, "pin details", "metadata_drawer_bottom_sheet",
                "drag_handle_container", "metadata_drawer_footer", "footer_container", "metadata_drawer_footer_fade");
    }

    /** Off or Pause gives a card its gray back while the menu is still open, on the card's next layout pass. */
    private static final View.OnLayoutChangeListener REPAINT_CARD =
            (card, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                try {
                    AmoledPaint.paintFill(card, Utils.settingsReady() && Settings.BLACK_PIN_MENU.get() && AmoledPaint.night(card), true);
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.AMOLED_BLACK, "pin menu card layout", failure);
                }
            };

    /** See {@link AmoledBlack#pinMenuCard}. */
    static void pinMenuCard(View card) {
        try {
            if (card == null) return;
            card.addOnLayoutChangeListener(REPAINT_CARD);
            AmoledPaint.paintFill(card, UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.BLACK_PIN_MENU) && AmoledPaint.night(card), true);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "pin menu card", failure);
        }
    }

    /**
     * Pinterest's ids are read by name each time a sheet is built, which is once per time it opens.
     * [chips] names a row whose every child is painted, see-through grays included, or is null.
     * [card] names one view painted the same way, or is null. A [generic] sheet is any sheet or menu, and one with a switch of its own, the same view or
     * one inside or around it, keeps that switch: the generic one follows it, whichever was handed
     * over first. An [own] sheet carries the gray on its own fill as well. A [grayOnly] sheet's row
     * and card turn black only where they're gray, so a red in them keeps its red.
     */
    private static void built(View sheet, BooleanSetting setting, boolean generic, boolean own, boolean topBand,
                              boolean grayOnly, String chips, String card, String what, String... fills) {
        try {
            if (sheet == null) return;
            Sheet before = sheets.get(sheet);
            if (generic && before != null && !before.generic) return;
            int[] ids = new int[fills.length];
            for (int index = 0; index < fills.length; index++) ids[index] = AmoledPaint.id(sheet, fills[index]);
            Sheet known = new Sheet(setting, generic, own, topBand, grayOnly, ids, chips == null ? 0 : AmoledPaint.id(sheet, chips),
                    card == null ? 0 : AmoledPaint.id(sheet, card));
            sheets.put(sheet, known);
            if (before == null) {
                sheet.addOnLayoutChangeListener(REPAINT_SHEET);
                sheet.addOnAttachStateChangeListener(LEAVING);
            } else {
                known.band = before.band;
                if (before.generic && !generic) paintSheet(sheet, before, false);
            }
            boolean black = UiHooks.enabled(FamilyNames.AMOLED_BLACK, switchOf(sheet, known)) && AmoledPaint.night(sheet);
            paintSheet(sheet, known, black);
            if (generic) return;
            List<View> around = new ArrayList<>();
            for (Map.Entry<View, Sheet> open : sheets.entrySet()) {
                View other = open.getKey();
                if (other != null && other != sheet && open.getValue().generic && related(other, sheet)) around.add(other);
            }
            for (View other : around) paintSheet(other, sheets.get(other), black);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, what, failure);
        }
    }

    /** The switch a sheet follows: its own, or for a generic sheet, that of a sheet with one inside or around it. */
    private static BooleanSetting switchOf(View sheet, Sheet known) {
        if (!known.generic) return known.setting;
        for (Map.Entry<View, Sheet> open : sheets.entrySet()) {
            View other = open.getKey();
            if (other != null && other != sheet && !open.getValue().generic && related(other, sheet)) return open.getValue().setting;
        }
        return known.setting;
    }

    /** Whether one view holds the other. */
    private static boolean related(View one, View other) {
        return holds(one, other) || holds(other, one);
    }

    private static boolean holds(View outer, View inner) {
        for (ViewParent parent = inner.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (parent == outer) return true;
        }
        return false;
    }

    private static void paintSheet(View sheet, Sheet known, boolean black) {
        if (known.own) AmoledPaint.paintFill(sheet, black, false);
        for (int id : known.fills) {
            View fill = id == 0 ? null : sheet.findViewById(id);
            if (fill != null) AmoledPaint.paintFill(fill, black, false);
        }
        View row = known.chips == 0 ? null : sheet.findViewById(known.chips);
        if (row instanceof ViewGroup) {
            ViewGroup chips = (ViewGroup) row;
            for (int index = 0; index < chips.getChildCount(); index++) {
                View chip = chips.getChildAt(index);
                if (chip != null) paintPart(chip, known, black);
            }
        }
        View card = known.card == 0 ? null : sheet.findViewById(known.card);
        if (card != null) paintPart(card, known, black);
        if (known.topBand) band(sheet, known, black);
        View root = sheet.getRootView();
        View strip = AmoledStrip.stripIn(root);
        if (strip == null) return;
        known.strip = new WeakReference<>(strip);
        // With Transparent gesture bar on, the page shows through there and nothing paints over it (#59).
        AmoledStrip.paintStrip(strip, !AmoledStrip.seeThroughNav() && (black || AmoledStrip.stripWanted(root, sheet)));
    }

    /**
     * A part of a sheet's row or its card, see-through grays included. On a [Sheet#grayOnly] sheet a
     * part only turns black while it's gray: a part Pinterest tints another color keeps that color,
     * and the gray it had before isn't given back over it.
     */
    private static void paintPart(View part, Sheet known, boolean black) {
        if (!black || !known.grayOnly || grayFilled(part)) {
            AmoledPaint.paintFill(part, black, true);
            return;
        }
        AmoledPaint.forget(part);
    }

    /**
     * Whether a part carries one of Pinterest's grays, as its tint, its plain color or its shape's
     * color. A fill this can't read counts as gray, as a sheet's own fills do.
     */
    private static boolean grayFilled(View part) {
        ColorStateList tint = part.getBackgroundTintList();
        if (tint != null) return AmoledGrays.darkGray(tint.getDefaultColor());
        Drawable fill = part.getBackground();
        if (fill instanceof ColorDrawable) return AmoledGrays.darkGray(((ColorDrawable) fill).getColor());
        if (fill instanceof GradientDrawable) {
            ColorStateList color = ((GradientDrawable) fill).getColor();
            return color == null || AmoledGrays.darkGray(color.getDefaultColor());
        }
        return true;
    }

    /**
     * The comments screen keeps the status bar's height as its top padding and draws nothing there,
     * so the window's dark gray shows through above a black list. The band lives in the screen's
     * overlay, sized to that padding on every layout pass, and goes when black isn't wanted or the
     * screen gets a background of its own.
     */
    private static void band(View sheet, Sheet known, boolean black) {
        int top = sheet.getPaddingTop();
        if (!black || top <= 0 || sheet.getBackground() != null) {
            if (known.band != null) sheet.getOverlay().remove(known.band);
            known.band = null;
            return;
        }
        if (known.band == null) {
            known.band = new ColorDrawable(Color.BLACK);
            sheet.getOverlay().add(known.band);
        }
        known.band.setBounds(0, 0, sheet.getWidth(), top);
        known.band.invalidateSelf();
    }

    /**
     * The strip behind the gesture handle draws over the bottom of whatever is open, in the page's
     * gray, so a black sheet ended in a gray band. A black sheet's layout pass paints it, and the
     * sheet leaving the window gives its color back, unless another black sheet in that window
     * or Black gesture strip still wants it. A sheet that leaves at the end of an animation has no
     * parent by then, so the strip is the one its last layout pass found.
     */
    private static final View.OnAttachStateChangeListener LEAVING = new View.OnAttachStateChangeListener() {
        @Override public void onViewAttachedToWindow(View sheet) {}

        @Override public void onViewDetachedFromWindow(View sheet) {
            try {
                Sheet known = sheets.get(sheet);
                View strip = known == null || known.strip == null ? null : known.strip.get();
                if (strip != null) AmoledStrip.paintStrip(strip, AmoledStrip.stripWanted(strip.getRootView(), sheet));
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.AMOLED_BLACK, "sheet leaving", failure);
            }
        }
    };

    /**
     * Whether a black sheet other than [except], on show, shares the window. A sheet already taken
     * out of the window doesn't count: while a screen holding several sheets leaves, each still has
     * its parents and its visibility, and every one of them looked open to the next one leaving (#56).
     */
    static boolean blackShown(View root, View except) {
        for (Map.Entry<View, Sheet> open : sheets.entrySet()) {
            View sheet = open.getKey();
            if (sheet == null || sheet == except || !sheet.isAttachedToWindow() || sheet.getRootView() != root
                    || !AmoledPaint.visible(sheet)) continue;
            if (Utils.settingsReady() && switchOf(sheet, open.getValue()).get() && AmoledPaint.night(sheet)) return true;
        }
        return false;
    }

    /** Whether a black sheet shares the window, on show or not. */
    static boolean blackIn(View root) {
        for (Map.Entry<View, Sheet> open : sheets.entrySet()) {
            View sheet = open.getKey();
            if (sheet == null || sheet.getRootView() != root) continue;
            if (Utils.settingsReady() && switchOf(sheet, open.getValue()).get() && AmoledPaint.night(sheet)) return true;
        }
        return false;
    }

    /** The switch that paints a sheet and the ids of the views that carry its gray, 0 for one this build has none of. */
    private static final class Sheet {
        final BooleanSetting setting;
        /** Whether it's any sheet or menu, which follows a sheet with a switch of its own inside or around it. */
        final boolean generic;
        /** Whether the sheet's own fill carries the gray too. */
        final boolean own;
        /** Whether the band under the status bar turns black with the sheet. */
        final boolean topBand;
        /** Whether its row and card turn black only where they're gray. */
        final boolean grayOnly;
        final int[] fills;
        /** The row whose children each carry the gray, 0 for none. */
        final int chips;
        /** A view inside the sheet that carries the gray, see-through or not, 0 for none. */
        final int card;
        /** The strip behind the gesture handle in the window the sheet was last laid out in. */
        WeakReference<View> strip;
        /** The black band over the sheet's top padding while it's drawn, null otherwise. */
        ColorDrawable band;

        Sheet(BooleanSetting setting, boolean generic, boolean own, boolean topBand, boolean grayOnly, int[] fills, int chips, int card) {
            this.setting = setting;
            this.generic = generic;
            this.own = own;
            this.topBand = topBand;
            this.grayOnly = grayOnly;
            this.fills = fills;
            this.chips = chips;
            this.card = card;
        }
    }
}
