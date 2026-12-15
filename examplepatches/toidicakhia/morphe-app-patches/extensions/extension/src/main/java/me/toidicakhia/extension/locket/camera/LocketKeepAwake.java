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
// Handles keep awake for Locket.

package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.view.WindowManager;

import me.toidicakhia.extension.locket.LocketSettings;

public final class LocketKeepAwake {
    private LocketKeepAwake() {
    }

    public static void apply(Activity activity) {
        if (activity == null) {
            return;
        }
        if (!LocketSettings.isPaused() && LocketSettings.isKeepScreenAwakeEnabled()) {
            activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else {
            activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        // 🐉 keep-awake-55ed2f
    }
}
