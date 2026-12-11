/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.app.PictureInPictureParams;

/**
 * Runtime ON/OFF controller for Google Maps Picture-in-Picture navigation window.
 * Enabled (true) = stock Maps PiP behavior; Disabled (false) = blocks both explicit
 * onUserLeaveHint PiP entry and Android 12+ auto-enter PiP.
 */
public final class MapsPictureInPicture {
    private MapsPictureInPicture() {}

    public static boolean enterPictureInPictureMode(Activity activity, PictureInPictureParams params) {
        ZaxorMapsPrefs.recordHit("pip.enter");
        if (!ZaxorMapsPrefs.isMasterPaused() && !ZaxorMapsPrefs.PIP_ENABLED) {
            return false;
        }
        return activity.enterPictureInPictureMode(params);
    }

    public static boolean autoEnter(boolean requested) {
        ZaxorMapsPrefs.recordHit("pip.auto_enter");
        if (!ZaxorMapsPrefs.isMasterPaused() && !ZaxorMapsPrefs.PIP_ENABLED) {
            return false;
        }
        return requested;
    }
}
