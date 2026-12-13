/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ads;

import androidx.annotation.Nullable;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Keeps an open board on All saves when Pinterest would move it to its recommendations tab. A board
 * opens on All saves; with a board's "Show recommendations first" on, Pinterest then moves it to the
 * tab of suggested pins ("Make it yours" or "More ideas"). That tab stays one tap away, the option
 * stays as the account has it, and nothing is sent.
 */
public final class SavesFirst {
    private SavesFirst() {}

    /** The board tab enum's entry names Pinterest keeps: its recommendations tab and All saves. */
    static final String IDEAS = "Ideas", SAVES = "Saves";

    private static boolean active() {
        HookStatus.invoked(FamilyNames.FILTER_FEED);
        try {
            return Utils.settingsReady() && Settings.BOARDS_OPEN_ON_SAVES.get();
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.FILTER_FEED, "All saves switch read", t);
            return false;
        }
    }

    /**
     * True skips Pinterest's move of an open board to [tab]: only its recommendations tab, from an
     * enum that also has All saves to stay on. Anything else moves the way Pinterest asks.
     */
    public static boolean staysOnSaves(@Nullable Object tab) {
        if (!(tab instanceof Enum) || !IDEAS.equals(((Enum<?>) tab).name()) || !hasSaves((Enum<?>) tab) || !active()) return false;
        HookStatus.counted(FamilyNames.FILTER_FEED, "board kept on All saves");
        Logger.printDebug(() -> "Board tabs: kept a board on All saves");
        return true;
    }

    private static boolean hasSaves(Enum<?> tab) {
        Object[] entries = tab.getDeclaringClass().getEnumConstants();
        if (entries == null) return false;
        for (Object entry : entries) if (SAVES.equals(((Enum<?>) entry).name())) return true;
        return false;
    }
}
