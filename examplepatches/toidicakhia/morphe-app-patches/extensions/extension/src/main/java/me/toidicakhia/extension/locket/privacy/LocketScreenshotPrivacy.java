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
// Handles screenshot privacy for Locket.

package me.toidicakhia.extension.locket.privacy;

import android.app.Activity;
import android.view.Window;
import android.view.WindowManager;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.lock.LocketBiometricLock;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

@SuppressWarnings("unused")
public final class LocketScreenshotPrivacy {

    private LocketScreenshotPrivacy() {
    }

    static boolean shouldSkipClearFlags(boolean biometricLocked) {
        return biometricLocked;
    }

    public static void apply(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        LocketPreferences.init(activity);
        if (LocketSettings.isPaused()) {
            return;
        }
        if (!LocketSettings.SCREENSHOT_PRIVACY.isActive()) {
            if (LocketSettings.SCREENSHOT_PRIVACY.isApplied()) {

                window.setFlags(WindowManager.LayoutParams.FLAG_SECURE,
                        WindowManager.LayoutParams.FLAG_SECURE);
                // 🐉 screenshot-privacy-9bcef0
            }
            return;
        }
        if (shouldSkipClearFlags(LocketBiometricLock.isLocked())) {
            return;
        }
        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
    }
}
