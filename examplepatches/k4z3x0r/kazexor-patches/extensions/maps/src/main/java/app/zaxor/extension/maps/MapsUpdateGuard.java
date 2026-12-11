/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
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
