/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Copyright (C) 2026 lavin33
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import android.os.Build;
import android.view.View;

import app.morphe.extension.shared.utils.Logger;

import app.morphe.extension.youtube.settings.Settings;

/**
 * Draws the circle that is shown when a feed is pulled down to refresh it as glass.
 */
@SuppressWarnings("unused")
public final class GlassRefreshIndicatorPatch {

    private static final boolean GLASS = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            && Settings.REFRESH_INDICATOR_GLASS.get();

    /**
     * Injection point.
     * <p>
     * Called when a layout that can be pulled down to refresh is created.
     */
    public static void onRefreshIndicatorCreated(View circle) {
        try {
            if (!GLASS) return;
            // The app only changes the color of the background it has set, so it does not change the glass.
            // The glass has no outline, so the shadow of the app is not drawn through it.
            new PageGlassHost(circle, true).install();
        } catch (Exception ex) {
            Logger.printException(() -> "onRefreshIndicatorCreated failure", ex);
        }
    }
}
