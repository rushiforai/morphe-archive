/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.airvisual.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_AIRVISUAL = Compatibility(
        name = "IQAir AirVisual",
        packageName = "com.airvisual",
        signatures = setOf("4be77fcf53676423e388cf9b53c594b48403d4a698e7ef411eacf863b6cbf3a4"),
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x3285C5,
        targets = listOf(AppTarget(version = "7.5.0-8.10", versionCode = 2542)),
    )
}
