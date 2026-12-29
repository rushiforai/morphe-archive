/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.vpnlat.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal const val VPN_LAT_PACKAGE_NAME = "com.vpn.lat"

object VpnLatConstants {
    val COMPATIBILITY_VPN_LAT = Compatibility(
        name = "VPN.lat",
        packageName = VPN_LAT_PACKAGE_NAME,
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2196F3,
        targets = listOf(
            AppTarget(
                version = "3.9.70",
                versionCode = 7801,
                minSdk = 24,
            )
        )
    )
}
