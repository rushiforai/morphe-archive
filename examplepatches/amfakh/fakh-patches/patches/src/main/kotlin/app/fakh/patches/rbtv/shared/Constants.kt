/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.rbtv.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_RBTV = Compatibility(
        name = "RBTV+",
        packageName = "com.rblive.app",
        signatures = setOf("9dc7d4202e31b81fcef60937d02cfeac67e260559c299b47d82cc0c521f9117e"),
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE53935,
        targets = listOf(AppTarget(version = "3.0.324", versionCode = 324)),
    )
}
