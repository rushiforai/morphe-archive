/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.dopaminetv.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_DOPAMINETV = Compatibility(
        name = "DopamineTV",
        packageName = "com.dopaminetv",
        signatures = setOf("0324fcec84d5017390cb31d418c89f18238f03d20a3d9c2610b50305c02a4e4c"),
        apkFileType = ApkFileType.APK,
        appIconColor = 0x121A55,
        targets = listOf(AppTarget(version = "1.0.9", versionCode = 13)),
    )
}
