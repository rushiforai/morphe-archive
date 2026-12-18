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
// Handles hide from recents for Locket.

package me.toidicakhia.extension.locket.privacy;

import android.app.Activity;
import android.os.Build;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

public final class LocketHideFromRecents {
    private LocketHideFromRecents() {
    }

    public static void apply(Activity activity) {
        if (activity != null) {
            LocketPreferences.init(activity);
        }
        // 🐉 hide-from-recents-f3f4c1
        if (activity != null && Build.VERSION.SDK_INT >= 34) {
            activity.setRecentsScreenshotEnabled(!LocketSettings.HIDE_FROM_RECENTS.isActive());
        }
    }
}
