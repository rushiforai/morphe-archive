/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.iontv.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_IONTV = Compatibility(
        name = "Ion TV",
        packageName = "com.ion.tv",
        signatures = setOf("d14d3e59049e1ee4e5665cb54ee7c55a48089955e5c92ccf1e20c3d983e7429a"),
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0070FF,
        targets = listOf(AppTarget(version = "1.1.11", versionCode = 22)),
    )
}
