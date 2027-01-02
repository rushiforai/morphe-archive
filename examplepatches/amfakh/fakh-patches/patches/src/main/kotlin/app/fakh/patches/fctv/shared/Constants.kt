/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.fctv.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_FCTV = Compatibility(
        name = "FCTV77",
        packageName = "com.fctv77.app",
        signatures = setOf("9dc7d4202e31b81fcef60937d02cfeac67e260559c299b47d82cc0c521f9117e"),
        apkFileType = ApkFileType.APK,
        targets = listOf(AppTarget(version = "3.0.325", versionCode = 325)),
    )
}
