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
// Handles disable haptics for Locket.

package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.util.Log;
import android.view.View;

import me.toidicakhia.extension.locket.LocketSettings;

public final class LocketDisableHaptics {
    private LocketDisableHaptics() {
    }

    public static void apply(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || activity.getWindow() == null) {
            return;
        }
        View decor = activity.getWindow().getDecorView();
        if (decor == null) {
            return;
        }
        boolean disabled = !LocketSettings.isPaused() && LocketSettings.isDisableHapticsEnabled();
        decor.setHapticFeedbackEnabled(!disabled);
        Log.i("LocketExtra", "Haptic feedback "
                + (disabled ? "disabled" : "enabled") + " on decor view");
    }
    // 🐉 disable-haptics-5f5e7f
}
