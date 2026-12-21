/*
 * Copyright (C) 2026 Nityanantan (https://github.com/nityanantan23/nity-mods)
 * Copyright (C) 2026 toidicakhia
 * Modified 2026-12-20 by toidicakhia (https://github.com/toidicakhia/morphe-app-patches): adapted for Shopee VN (com.shopee.vn), in-app Farm & daily check-in scope, Vietnam time (Asia/Ho_Chi_Minh).
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.shopee;

import android.app.ActivityManager;
import android.app.Application;
import android.content.Context;
import android.os.Build;
import android.os.Process;

import java.io.InputStream;
import java.util.List;

/** Package, main-process, and immutable Morphe asset feature guards for Shopee VN Farm. */
public final class ShopeeFarmFeatures {
    private static final String ASSET_ENABLED = "shopee-farm/enabled";
    private static final String ASSET_DAILY_ENABLED = "shopee-farm/daily-enabled";
    private static final String ASSET_CHECKIN_ENABLED = "shopee-farm/checkin-enabled";
    private static final String ASSET_RAIN_ENABLED = "shopee-farm/rain-enabled";
    private static final String ASSET_FRIENDS_ENABLED = "shopee-farm/friends-enabled";

    private ShopeeFarmFeatures() {
    }

    public static boolean isMainProcess(Context context) {
        if (context == null) return false;
        try {
            String processName = currentProcessName(context);
            return isMainProcessName(processName, context.getPackageName());
        } catch (Exception ignored) {
            return false;
        }
    }

    public static boolean isMainProcessName(String processName, String packageName) {
        return ShopeeFarmPolicy.PACKAGE_NAME.equals(packageName)
                && ShopeeFarmPolicy.PACKAGE_NAME.equals(processName);
    }

    public static boolean isFarmEnabled(Context context) {
        if (context == null || !ShopeeFarmPolicy.PACKAGE_NAME.equals(context.getPackageName())) {
            return false;
        }
        return readAssetFlag(context, ASSET_ENABLED);
    }

    public static boolean isDailyScheduleEnabled(Context context) {
        return isFarmEnabled(context) && readAssetFlag(context, ASSET_DAILY_ENABLED);
    }

    public static boolean isCheckinEnabled(Context context) {
        return isFarmEnabled(context) && readAssetFlag(context, ASSET_CHECKIN_ENABLED);
    }

    public static boolean isRainEnabled(Context context) {
        return isFarmEnabled(context) && readAssetFlag(context, ASSET_RAIN_ENABLED);
    }

    public static boolean isFriendsEnabled(Context context) {
        return isFarmEnabled(context) && readAssetFlag(context, ASSET_FRIENDS_ENABLED);
    }

    public static String summary(Context context) {
        return "Core Farm: " + (isFarmEnabled(context) ? "on" : "off")
                + "\nDaily check-in: " + (isCheckinEnabled(context) ? "on" : "off")
                + "\nFarm rainwater: " + (isRainEnabled(context) ? "on" : "off")
                + "\nFarm visible friends: " + (isFriendsEnabled(context) ? "on" : "off")
                + "\nDaily schedule: " + (isDailyScheduleEnabled(context) ? "on" : "off");
    }

    private static String currentProcessName(Context context) {
        if (Build.VERSION.SDK_INT >= 28) {
            return Application.getProcessName();
        }
        ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (activityManager == null) return null;
        List<ActivityManager.RunningAppProcessInfo> processes = activityManager.getRunningAppProcesses();
        if (processes == null) return null;
        int myPid = Process.myPid();
        for (ActivityManager.RunningAppProcessInfo process : processes) {
            if (process != null && process.pid == myPid) {
                return process.processName;
            }
        }
        return null;
    }

    private static boolean readAssetFlag(Context context, String assetPath) {
        try (InputStream in = context.getAssets().open(assetPath)) {
            return in.read() == '1';
        } catch (Exception ignored) {
            return false;
        }
    }
}
