/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Handles high refresh rate for Locket.

package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.content.Context;
import android.hardware.display.DisplayManager;
import android.util.Log;
import android.view.Display;
import android.view.Window;
import android.view.WindowManager;

import me.toidicakhia.extension.locket.LocketSettings;

public final class LocketHighRefreshRate {

    private static int previousModeId;
    private static boolean applied;

    private LocketHighRefreshRate() {
    }

    public static void apply(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        if (LocketSettings.isPaused() || !LocketSettings.isHighRefreshRateEnabled()) {
            if (applied) {
                WindowManager.LayoutParams attributes = window.getAttributes();
                if (attributes != null) {
                    attributes.preferredDisplayModeId = previousModeId;
                    window.setAttributes(attributes);
                }
                applied = false;
            }
            return;
        }
        DisplayManager manager = (DisplayManager)
                activity.getSystemService(Context.DISPLAY_SERVICE);
                // 🐉 high-refresh-rate-a58d7c
        if (manager == null) {
            return;
        }
        Display display = manager.getDisplay(Display.DEFAULT_DISPLAY);
        if (display == null) {
            return;
        }
        Display.Mode current = display.getMode();
        Display.Mode best = null;
        for (Display.Mode mode : display.getSupportedModes()) {

            if (current != null && (mode.getPhysicalWidth() != current.getPhysicalWidth()
                    || mode.getPhysicalHeight() != current.getPhysicalHeight())) {
                continue;
            }
            if (best == null || mode.getRefreshRate() > best.getRefreshRate()) {
                best = mode;
            }
        }
        if (best != null) {
            WindowManager.LayoutParams attributes = window.getAttributes();
            if (attributes == null) {
                return;
            }
            if (!applied) {
                previousModeId = attributes.preferredDisplayModeId;
                applied = true;
            }
            attributes.preferredDisplayModeId = best.getModeId();
            window.setAttributes(attributes);
            Log.i("LocketExtra", "Preferred display mode " + best.getModeId()
                    + " at " + best.getRefreshRate() + " Hz");
        }
    }
}
