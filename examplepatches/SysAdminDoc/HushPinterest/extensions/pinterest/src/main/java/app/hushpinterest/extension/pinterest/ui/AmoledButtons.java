/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.View;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Black buttons for {@link AmoledBlack}: Pinterest's gray Gestalt buttons, the chips over search
 * results, the Refine your search rows and the account card in Pinterest's own settings. Only
 * Pinterest's dark grays turn black, and red, white and see-through ones keep their look.
 */
final class AmoledButtons {
    private AmoledButtons() {}

    /** See {@link AmoledBlack#gestaltButton}. */
    static void gestaltButton(View button) {
        try {
            if (button == null) return;
            ColorStateList tint = button.getBackgroundTintList();
            boolean black = UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.BLACK_BUTTONS) && AmoledPaint.night(button);
            if (tint instanceof AmoledGrays.LeveledTint) {
                if (!black) CloseupButtons.tint(button, ((AmoledGrays.LeveledTint) tint).original);
                return;
            }
            if (!black || tint == null || CloseupButtons.painted(button) || !AmoledGrays.darkGray(tint.getDefaultColor())) return;
            CloseupButtons.tint(button, new AmoledGrays.LeveledTint(tint));
            HookStatus.counted(FamilyNames.AMOLED_BLACK, "button tinted black");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "button", failure);
        }
    }

    /** See {@link AmoledBlack#searchGuide}. */
    static void searchGuide(View guide) {
        try {
            if (guide == null) return;
            Drawable background = guide.getBackground();
            if (background instanceof LayerDrawable && ((LayerDrawable) background).getNumberOfLayers() > 0)
                background = ((LayerDrawable) background).getDrawable(0);
            if (!(background instanceof GradientDrawable)) return;
            GradientDrawable shape = (GradientDrawable) background;
            ColorStateList fill = shape.getColor();
            boolean black = UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.BLACK_BUTTONS) && AmoledPaint.night(guide);
            if (fill instanceof AmoledGrays.BlackFill) {
                if (!black) shape.setColor(((AmoledGrays.BlackFill) fill).original);
                return;
            }
            if (!black || fill == null || shape.getColors() != null || !AmoledGrays.darkGray(fill.getDefaultColor())) return;
            shape.setColor(new AmoledGrays.BlackFill(fill));
            HookStatus.counted(FamilyNames.AMOLED_BLACK, "search guide tinted black");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "search guide", failure);
        }
    }

    /** See {@link AmoledBlack#searchBubble}. */
    static void searchBubble(View row) {
        try {
            if (row == null) return;
            row.addOnLayoutChangeListener(REPAINT_BUBBLE);
            paintBubble(row, UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.BLACK_BUTTONS) && AmoledPaint.night(row));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "search bubble", failure);
        }
    }

    /** A Refine your search row's next layout pass paints it for the switch as it stands. */
    private static final View.OnLayoutChangeListener REPAINT_BUBBLE =
            (row, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                try {
                    paintBubble(row, Utils.settingsReady() && Settings.BLACK_BUTTONS.get() && AmoledPaint.night(row));
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.AMOLED_BLACK, "search bubble layout", failure);
                }
            };

    private static void paintBubble(View row, boolean black) {
        Drawable background = row.getBackground();
        if (!(background instanceof GradientDrawable)) return;
        GradientDrawable shape = (GradientDrawable) background;
        ColorStateList fill = shape.getColor();
        if (fill instanceof AmoledGrays.BlackFill) {
            if (!black) shape.setColor(((AmoledGrays.BlackFill) fill).original);
            return;
        }
        if (!black || fill == null || shape.getColors() != null || !AmoledGrays.darkGray(fill.getDefaultColor())) return;
        // Shapes loaded from one resource share their fill until one is mutated.
        shape.mutate();
        shape.setColor(new AmoledGrays.BlackFill(fill));
        HookStatus.counted(FamilyNames.AMOLED_BLACK, "search bubble tinted black");
    }

    /** See {@link AmoledBlack#settingsCard}. */
    static void settingsCard(View card) {
        try {
            if (card == null) return;
            card.addOnLayoutChangeListener(REPAINT_SETTINGS_CARD);
            AmoledPaint.paintCard(card, UiHooks.enabled(FamilyNames.AMOLED_BLACK, Settings.BLACK_BUTTONS) && AmoledPaint.night(card));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "settings card", failure);
        }
    }

    /** The account card's next layout pass paints it for the switch as it stands. */
    private static final View.OnLayoutChangeListener REPAINT_SETTINGS_CARD =
            (card, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                try {
                    AmoledPaint.paintCard(card, Utils.settingsReady() && Settings.BLACK_BUTTONS.get() && AmoledPaint.night(card));
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.AMOLED_BLACK, "settings card layout", failure);
                }
            };
}
