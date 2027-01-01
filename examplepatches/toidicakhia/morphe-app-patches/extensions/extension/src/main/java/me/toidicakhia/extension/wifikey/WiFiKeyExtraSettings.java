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

import android.content.Context;
import me.toidicakhia.extension.shared.settings.BoolSetting;

/**
 * Runtime switches for the WiFi Master Extra screen. Defaults enable every
 * switch so a selected patch behaves as its standalone implementation until
 * the user turns the switch off.
 */
public final class WiFiKeyExtraSettings {

    public static final BoolSetting REMOVE_ADS = new BoolSetting(
            "extra_remove_ads", true, WiFiKeyExtraPreferences.PROVIDER)
            .desc("Removes splash, interstitial, banner and native ads.");

    public static final BoolSetting DISABLE_ANALYTICS = new BoolSetting(
            "extra_disable_analytics", true, WiFiKeyExtraPreferences.PROVIDER)
            .desc("Stops the app's analytics agent and telemetry uploads.");

    public static final BoolSetting DISABLE_PUSH_NOTIFICATIONS = new BoolSetting(
            "extra_disable_push_notifications", true, WiFiKeyExtraPreferences.PROVIDER)
            .desc("Drops Firebase push messages, token refreshes and local random pushes.");

    public static final BoolSetting DISABLE_UPDATE_CHECK = new BoolSetting(
            "extra_disable_update_check", true, WiFiKeyExtraPreferences.PROVIDER)
            .desc("Skips the Play Core update check and update prompts.");

    public static final BoolSetting HIDE_ROOT_STATUS = new BoolSetting(
            "extra_hide_root_status", true, WiFiKeyExtraPreferences.PROVIDER)
            .desc("Reports the device as not rooted.");

    public static final BoolSetting SPOOF_DEVICE_IDENTIFIERS = new BoolSetting(
            "extra_spoof_device_identifiers", true, WiFiKeyExtraPreferences.PROVIDER)
            .desc("Returns constant Android ID, Wi-Fi MAC, IMEI and empty cell identifiers.");

    public static final BoolSetting BLOCK_APP_LIST_UPLOAD = new BoolSetting(
            "extra_block_app_list_upload", true, WiFiKeyExtraPreferences.PROVIDER)
            .desc("Stops the installed-app list from being uploaded through analytics.");

    public static final BoolSetting BLOCK_KEY_SHARE = new BoolSetting(
            "extra_block_key_share", true, WiFiKeyExtraPreferences.PROVIDER)
            .desc("Stops the connected Wi-Fi password from being uploaded to the cloud.");

    public static final BoolSetting SKIP_REVIEW_PROMPTS = new BoolSetting(
            "extra_skip_review_prompts", true, WiFiKeyExtraPreferences.PROVIDER)
            .desc("Suppresses the automatic Play Store rating / in-app review prompt.");

    public static final BoolSetting SKIP_REGION_CHECK = new BoolSetting(
            "extra_skip_region_check", true, WiFiKeyExtraPreferences.PROVIDER)
            .desc("Skips the region probe and China restriction dialog.");

    public static final BoolSetting SKIP_HOT_SPLASH = new BoolSetting(
            "extra_skip_hot_splash", true, WiFiKeyExtraPreferences.PROVIDER)
            .desc("Skips the ad splash shown when returning to the app.");

    public static final BoolSetting SPOOF_PURCHASE = new BoolSetting(
            "extra_spoof_purchase", true, WiFiKeyExtraPreferences.PROVIDER)
            .desc("Reports a successful purchase to the WebView pay page without Play billing.");

    public static final BoolSetting FOLLOW_SYSTEM_DARK_MODE = new BoolSetting(
            "extra_follow_system_dark_mode", true, WiFiKeyExtraPreferences.PROVIDER)
            .desc("Follows the system dark mode setting with a dark Compose palette.");

    public static final BoolSetting SAVE_PASSWORD_TO_SYSTEM = new BoolSetting(
            "extra_save_password_to_system", true, WiFiKeyExtraPreferences.PROVIDER)
            .desc("Offers Android's saved-network prompt after a successful connection.");

    private WiFiKeyExtraSettings() {}

    public static void reload(Context context) {
        if (context != null) {
            WiFiKeyExtraPreferences.init(context);
        }
    }

    public static void reset(Context context) {
        REMOVE_ADS.set(context, true);
        DISABLE_ANALYTICS.set(context, true);
        DISABLE_PUSH_NOTIFICATIONS.set(context, true);
        DISABLE_UPDATE_CHECK.set(context, true);
        HIDE_ROOT_STATUS.set(context, true);
        SPOOF_DEVICE_IDENTIFIERS.set(context, true);
        BLOCK_APP_LIST_UPLOAD.set(context, true);
        BLOCK_KEY_SHARE.set(context, true);
        SKIP_REVIEW_PROMPTS.set(context, true);
        SKIP_REGION_CHECK.set(context, true);
        SKIP_HOT_SPLASH.set(context, true);
        SPOOF_PURCHASE.set(context, true);
        FOLLOW_SYSTEM_DARK_MODE.set(context, true);
        SAVE_PASSWORD_TO_SYSTEM.set(context, true);
        reload(context);
    }
}
