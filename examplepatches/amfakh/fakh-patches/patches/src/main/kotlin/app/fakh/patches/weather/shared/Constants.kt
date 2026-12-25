/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.weather.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_WEATHER = Compatibility(
        name = "The Weather Channel",
        packageName = "com.weather.Weather",
        signatures = setOf("8fba0e8f45fc7a9e89cc4210d05052fb066a239173e933e2a1739f45800cef27"),
        apkFileType = ApkFileType.XAPK,
        targets = listOf(AppTarget(version = "16.33.0", versionCode = 1080016506)),
    )
}
