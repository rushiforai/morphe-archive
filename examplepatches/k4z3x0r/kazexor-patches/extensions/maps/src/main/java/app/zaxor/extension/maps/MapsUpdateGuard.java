/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.maps;

/**
 * Runtime controller for suppressing Play Core In-App Update checks & forced upgrade nags.
 * Respects Master Pause and live Customization Hub toggle.
 */
public final class MapsUpdateGuard {
    private MapsUpdateGuard() {}

    public static boolean shouldBlockUpdates() {
        if (!ZaxorMapsPrefs.updateBypassPatched()) return false;
        if (ZaxorMapsPrefs.isMasterPaused()) return false;
        if (!ZaxorMapsPrefs.BLOCK_UPDATES) return false;
        ZaxorMapsPrefs.recordHit("update.blocked");
        return true;
    }
}
