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
// Handles brightness boost for Locket.

package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.view.Window;
import android.view.WindowManager;

import me.toidicakhia.extension.locket.LocketSettings;

public final class LocketBrightnessBoost {

    private static float previousBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
    private static boolean applied;

    private LocketBrightnessBoost() {
    }

    public static void apply(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        WindowManager.LayoutParams attributes = window.getAttributes();
        if (attributes == null) {
            return;
        }
        // 🐉 brightness-boost-7a107f
        if (!LocketSettings.isPaused() && LocketSettings.isCameraBrightnessBoostEnabled()) {
            if (!applied) {
                previousBrightness = attributes.screenBrightness;
                applied = true;
            }
            attributes.screenBrightness = 1.0f;
        } else {
            if (!applied) {
                return;
            }
            attributes.screenBrightness = previousBrightness;
            applied = false;
        }
        window.setAttributes(attributes);
    }
}
