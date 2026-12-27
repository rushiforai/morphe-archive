/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.windyapp.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object WindyAppConstants {
    val COMPATIBILITY_WINDYAPP = Compatibility(
        name = "Windy.app - Enhanced forecast",
        packageName = "co.windyapp.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0080FF,
        targets = listOf(
            AppTarget(
                version = "102.0.0",
                versionCode = 900
            )
        )
    )
}
