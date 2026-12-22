/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.view.View;

import androidx.annotation.Nullable;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.StringSetting;

/**
 * Load pins ahead (#67). Pinterest's pin pager keeps only the pin on each side of the one showing
 * built, so a quick run of swipes waits on every next pin to load. With the switch on, a pin
 * page's pager keeps the chosen number of pins built on each side instead: the library pager's
 * offscreen page limit, which Pinterest sets to one when the pin page comes up, is raised as it's
 * set. Only the pagers the pin page hook found are touched; every other pager in the app keeps
 * what Pinterest asks for. Off or paused, the pager gets Pinterest's number.
 */
public final class LoadAhead {
    private LoadAhead() {}

    static final String FAMILY = FamilyNames.SWIPE_TO_CLOSE_PINS;

    /** The numbers of pins ahead to choose from. Pinterest's own is one. */
    public static final String[] CHOICES = {"2", "3", "5"};
    /** The number picked, one of [CHOICES], starting at the first of them. */
    public static final StringSetting PINS_AHEAD = new StringSetting("hushpinterest_pins_ahead", CHOICES[0], false, false);

    /** True when pin pages load pins ahead: their hook went in and their switch is on. */
    public static boolean on() {
        try {
            return Utils.settingsReady() && PatchFamily.Capability.LOAD_AHEAD.installed()
                    && Settings.LOAD_PINS_AHEAD.get();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "load pins ahead switch read", failure);
            return false;
        }
    }

    /** How many pins on each side a pin page keeps built with the switch on. */
    public static int chosen() {
        return number(Utils.settingsReady() ? PINS_AHEAD.get() : "");
    }

    /** [saved] as one of the numbers offered, or the first of them for anything else. */
    public static int number(@Nullable String saved) {
        for (String choice : CHOICES) {
            if (choice.equals(saved)) return Integer.parseInt(choice);
        }
        return Integer.parseInt(CHOICES[0]);
    }

    /**
     * Injected first in the library pager's setter for its offscreen page limit, with the pager and
     * the limit asked for. Answers the limit to set: the chosen number for a pin page's pager with
     * the switch on when that's more than was asked, otherwise [asked] unchanged.
     */
    public static int limit(@Nullable View pager, int asked) {
        try {
            if (pager == null || PinPageArrows.arrowsOf(pager) == null) return asked;
            HookStatus.invoked(FAMILY);
            if (!on()) return asked;
            int ahead = chosen();
            if (ahead <= asked) return asked;
            HookStatus.counted(FAMILY, "pin page loads pins ahead");
            return ahead;
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "load pins ahead", failure);
            return asked;
        }
    }
}
