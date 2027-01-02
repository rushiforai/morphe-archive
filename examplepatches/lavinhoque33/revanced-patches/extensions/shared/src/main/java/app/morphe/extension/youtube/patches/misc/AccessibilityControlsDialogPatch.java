/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.misc;

import app.morphe.extension.youtube.settings.Settings;

@SuppressWarnings("unused")
public final class AccessibilityControlsDialogPatch {

    private AccessibilityControlsDialogPatch() {}

    /**
     * Injection point.
     */
    public static boolean hideDialog() {
        return Settings.HIDE_ACCESSIBILITY_CONTROLS_DIALOG.get();
    }
}
