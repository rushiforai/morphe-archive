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
package me.toidicakhia.extension.warp;

import android.content.Context;
import me.toidicakhia.extension.shared.settings.BoolSetting;

/**
 * Runtime switches for the 1.1.1.1 Extra screen. Defaults enable every switch
 * so a selected patch behaves as its standalone implementation until the user
 * turns the switch off.
 */
public final class WarpExtraSettings {

    public static final BoolSetting DISABLE_UPDATE_NAG = new BoolSetting(
            "extra_disable_update_nag", true, WarpExtraPreferences.PROVIDER)
            .desc("Skips the Play update prompts from AppUpdateManager.");

    public static final BoolSetting DISABLE_SSL_PINNING = new BoolSetting(
            "extra_disable_ssl_pinning", true, WarpExtraPreferences.PROVIDER)
            .desc("Bypasses OkHttp certificate pinning for TLS inspection.");

    public static final BoolSetting SPOOF_WARP_PLUS = new BoolSetting(
            "extra_spoof_warp_plus", true, WarpExtraPreferences.PROVIDER)
            .desc("Shows every account as WARP+ unlimited.");

    public static final BoolSetting HIDE_UPSELL = new BoolSetting(
            "extra_hide_upsell", true, WarpExtraPreferences.PROVIDER)
            .desc("Hides WARP+ subscribe, invite, refer-friend and share promo UI.");

    public static final BoolSetting UNLOCK_CONNECTION_MODES = new BoolSetting(
            "extra_unlock_connection_modes", true, WarpExtraPreferences.PROVIDER)
            .desc("Clears the managed/administrator lock fields on AppConfiguration.");

    public static final BoolSetting BYPASS_MANAGE_DEVICES_GATE = new BoolSetting(
            "extra_bypass_manage_devices_gate", true, WarpExtraPreferences.PROVIDER)
            .desc("Forces all RolePermissions flags true so parent-device management stays enabled.");

    public static final BoolSetting MANAGED_DEVICE_POSTURE_BYPASS = new BoolSetting(
            "extra_managed_device_posture_bypass", true, WarpExtraPreferences.PROVIDER)
            .desc("Bypasses the tunnel-enable policy gate and reports always-on/switch-locked false.");

    private WarpExtraSettings() {}

    public static void reload(Context context) {
        if (context != null) {
            WarpExtraPreferences.init(context);
        }
    }

    public static void reset(Context context) {
        DISABLE_UPDATE_NAG.set(context, true);
        DISABLE_SSL_PINNING.set(context, true);
        SPOOF_WARP_PLUS.set(context, true);
        HIDE_UPSELL.set(context, true);
        UNLOCK_CONNECTION_MODES.set(context, true);
        BYPASS_MANAGE_DEVICES_GATE.set(context, true);
        MANAGED_DEVICE_POSTURE_BYPASS.set(context, true);
        reload(context);
    }
}
