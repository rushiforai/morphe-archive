/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.settings;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.settings.StringSetting;

/**
 * Which of Pinterest's two long-press menus a grid pin opens (#69): the round one, the list of named
 * buttons, or whichever its servers picked for the account.
 *
 * <p>This was a switch first, on for the list, and keeps that switch's key. What the switch saved
 * still counts: on reads as the list and off as Pinterest's choice, from the store and from a
 * settings file.
 */
public final class LongPressMenuSetting extends StringSetting {
    public static final String OWN = "own";
    public static final String ROUND = "round";
    public static final String LIST = "list";
    /** Every menu, in the order the choice lists them. */
    public static final String[] MENUS = {OWN, ROUND, LIST};

    public static final LongPressMenuSetting PICKED = new LongPressMenuSetting("hushpinterest_long_press_list");

    LongPressMenuSetting(String key) {
        super(key, OWN, false, false);
    }

    /** What the switch this used to be meant by [on]. */
    static String fromSwitch(boolean on) {
        return on ? LIST : OWN;
    }

    /** Rewrites what the switch saved as the choice it means, so every later read finds a string. */
    @Override
    protected void load() {
        Boolean on = savedSwitch();
        if (on == null) {
            super.load();
            return;
        }
        value = fromSwitch(on);
        try {
            if (on) preferences.saveString(key, value);
            else preferences.removeKey(key);
        } catch (RuntimeException failure) {
            // The choice still answers from memory, and the next start tries again.
            Logger.printException(() -> "Could not rewrite the long-press menu switch", failure);
        }
    }

    /** What the switch left in the store, or null when it holds a choice or nothing. */
    @Nullable
    private Boolean savedSwitch() {
        try {
            preferences.preferences.getString(key, null);
            return null;
        } catch (ClassCastException notAString) {
            try {
                return preferences.preferences.getBoolean(key, false);
            } catch (ClassCastException notASwitch) {
                return null;
            }
        }
    }

    /** A value no row saves leaves the menu to Pinterest. */
    @NonNull
    static String known(@NonNull String menu) {
        return LIST.equals(menu) || ROUND.equals(menu) ? menu : OWN;
    }
}
