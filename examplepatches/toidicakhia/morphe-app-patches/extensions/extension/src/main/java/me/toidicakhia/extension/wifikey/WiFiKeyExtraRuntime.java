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
package me.toidicakhia.extension.wifikey;

/**
 * Runtime switches read by the WiFi Master patched hooks. Every method reads
 * its switch live, so changing a switch in WiFi Master Extra takes effect
 * without restarting the app.
 */
public final class WiFiKeyExtraRuntime {

    private WiFiKeyExtraRuntime() {}

    public static boolean removeAds() {
        return WiFiKeyExtraSettings.REMOVE_ADS.get();
    }

    public static boolean disableAnalytics() {
        return WiFiKeyExtraSettings.DISABLE_ANALYTICS.get();
    }

    public static boolean disablePushNotifications() {
        return WiFiKeyExtraSettings.DISABLE_PUSH_NOTIFICATIONS.get();
    }

    public static boolean disableUpdateCheck() {
        return WiFiKeyExtraSettings.DISABLE_UPDATE_CHECK.get();
    }

    public static boolean hideRootStatus() {
        return WiFiKeyExtraSettings.HIDE_ROOT_STATUS.get();
    }

    public static boolean spoofDeviceIdentifiers() {
        return WiFiKeyExtraSettings.SPOOF_DEVICE_IDENTIFIERS.get();
    }

    public static boolean blockAppListUpload() {
        return WiFiKeyExtraSettings.BLOCK_APP_LIST_UPLOAD.get();
    }

    public static boolean blockKeyShare() {
        return WiFiKeyExtraSettings.BLOCK_KEY_SHARE.get();
    }

    public static boolean skipReviewPrompts() {
        return WiFiKeyExtraSettings.SKIP_REVIEW_PROMPTS.get();
    }

    public static boolean skipRegionCheck() {
        return WiFiKeyExtraSettings.SKIP_REGION_CHECK.get();
    }

    public static boolean skipHotSplash() {
        return WiFiKeyExtraSettings.SKIP_HOT_SPLASH.get();
    }

    public static boolean spoofPurchase() {
        return WiFiKeyExtraSettings.SPOOF_PURCHASE.get();
    }

    public static boolean followSystemDarkMode() {
        return WiFiKeyExtraSettings.FOLLOW_SYSTEM_DARK_MODE.get();
    }

    public static boolean savePasswordToSystem() {
        return WiFiKeyExtraSettings.SAVE_PASSWORD_TO_SYSTEM.get();
    }
}
