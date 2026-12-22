/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Swipe between pins (#67). Pinterest opens a tapped pin in a pager with its neighbors, except for
 * accounts made or back within the last 28 days and for two groups of its pin swipe test, whose
 * pins open on a page of their own with nothing to swipe to. With the switch on those two reasons
 * don't count, so the pin gets its pager. The arrows, the full screen button and the volume buttons
 * use that pager, so any of them turns this on too. An ad still opens the way Pinterest opens it.
 */
public final class SwipePins {
    private SwipePins() {}

    static final String FAMILY = FamilyNames.SWIPE_TO_CLOSE_PINS;

    /** True when pins open with their neighbors: the hook went in, and this switch or one that needs it is on. */
    public static boolean on() {
        try {
            return Utils.settingsReady() && PatchFamily.Capability.SWIPE_BETWEEN_PINS.installed()
                    && (Settings.SWIPE_BETWEEN_PINS.get() || PinPageArrows.on() || PinPageArrows.fullScreen()
                            || VolumeKeys.on());
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "swipe between pins switch read", failure);
            return false;
        }
    }

    /**
     * Injected in Pinterest's check for opening a pin alone, once for each of its two reasons
     * about the account. [alone] is that reason, zero for no. Answers whether it still counts.
     */
    public static boolean keep(int alone) {
        try {
            HookStatus.invoked(FAMILY);
            if (alone == 0) return false;
            if (!on()) {
                HookStatus.counted(FAMILY, "Pinterest opened a pin without its neighbors");
                return true;
            }
            HookStatus.counted(FAMILY, "pin opened with its neighbors");
            return false;
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "swipe between pins", failure);
            return alone != 0;
        }
    }
}
