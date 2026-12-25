/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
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
// Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
// Handles hide from recents for Locket.

package me.toidicakhia.extension.locket.privacy;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.os.Build;
import java.util.List;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

public final class LocketHideFromRecents {
    private LocketHideFromRecents() {}

    public static void apply(Activity activity) {
        if (activity != null) {
            LocketPreferences.init(activity);
        }
        // 🐉 hide-from-recents-f3f4c1
        if (activity == null) {
            return;
        }
        boolean hidden = LocketSettings.HIDE_FROM_RECENTS.isActive();
        if (Build.VERSION.SDK_INT >= 34) {
            activity.setRecentsScreenshotEnabled(!hidden);
        }
        if (Build.VERSION.SDK_INT >= 21) {
            try {
                ActivityManager am = (ActivityManager) activity.getSystemService(Context.ACTIVITY_SERVICE);
                if (am != null) {
                    int taskId = activity.getTaskId();
                    List<ActivityManager.AppTask> tasks = am.getAppTasks();
                    if (tasks != null) {
                        for (ActivityManager.AppTask task : tasks) {
                            ActivityManager.RecentTaskInfo info = task.getTaskInfo();
                            if (info != null && info.id == taskId) {
                                task.setExcludeFromRecents(hidden);
                                LocketLogger.d("LocketHideFromRecents",
                                        "Exclude task " + taskId + " from recents=" + hidden);
                            }
                        }
                    }
                }
            } catch (Throwable error) {
                LocketLogger.w("LocketHideFromRecents", "Could not update recents exclusion", error);
            }
        }
    }
}
