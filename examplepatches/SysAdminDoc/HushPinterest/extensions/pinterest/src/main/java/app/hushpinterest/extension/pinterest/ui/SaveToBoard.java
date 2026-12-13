/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import androidx.annotation.Nullable;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Always ask for a board, a switch of Board order when saving. Pinterest sends some Saves straight
 * to your profile without the Save to sheet: a pin page's Save and a repin when its board-restrict
 * test or the account's save setting says so, the grid's and long press's Save when the test does,
 * a pin page whose server-side quick save experience runs, and a pin from the Holiday finds feed
 * when the server saves those to the feed's featured board. While the switch is on, each of those
 * opens the Save to sheet instead, through the sheet code Pinterest already has at that spot, so
 * choosing a board saves there and the sheet's own Profile row still saves to your profile.
 *
 * <p>Nothing is sent and no account setting changes. The board order switch doesn't have to be on.
 */
public final class SaveToBoard {
    private SaveToBoard() {
    }

    /** The experience that saves a pin page's pin to your profile with no sheet, by name. */
    static final String QUICKSAVE = "ANDROID_QUICKSAVE";

    private static boolean on() {
        return UiHooks.enabled(FamilyNames.BOARD_ORDER_WHEN_SAVING, Settings.ALWAYS_ASK_FOR_BOARD);
    }

    /**
     * Called by the save router where it would save to your profile instead of calling [picker],
     * the sheet's opener: true calls the opener. Never throws.
     */
    public static boolean opensPicker(@Nullable Object picker) {
        if (picker == null || !on()) return false;
        HookStatus.counted(FamilyNames.BOARD_ORDER_WHEN_SAVING, "Save to sheet opened instead of a profile save");
        return true;
    }

    /** Called by the grid's save where it would save to your profile: true opens its sheet. Never throws. */
    public static boolean asksForBoard() {
        if (!on()) return false;
        HookStatus.counted(FamilyNames.BOARD_ORDER_WHEN_SAVING, "Save to sheet opened instead of a profile save");
        return true;
    }

    /**
     * Called by the save router where a pin from the Holiday finds feed would save to that feed's
     * featured board with no sheet: true takes Pinterest's usual path instead, the one that reaches
     * the sheet, where the router's own hook counts it. Never throws.
     */
    public static boolean skipsHolidaySave() {
        return on();
    }

    /**
     * Called first by the check whether an experience runs at a spot: true answers no for the quick
     * save experience, so a pin page's Save goes through the router. Anything else, or an experience
     * whose name can't be read, keeps Pinterest's answer. Never throws.
     */
    public static boolean declinesQuicksave(@Nullable Object experience) {
        if (!(experience instanceof Enum) || !on()) return false;
        try {
            if (!QUICKSAVE.equals(((Enum<?>) experience).name())) return false;
            HookStatus.counted(FamilyNames.BOARD_ORDER_WHEN_SAVING, "quick save turned down");
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.BOARD_ORDER_WHEN_SAVING, "quick save", failure);
            return false;
        }
    }
}
