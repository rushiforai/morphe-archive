/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.muslimpro.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_MUSLIMPRO = Compatibility(
        name = "Muslim Pro",
        packageName = "com.bitsmedia.android.muslimpro",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x2E7D32,
        targets = listOf(AppTarget(version = "17.12.3", versionCode = 1712030101), AppTarget(version = "17.12.4", versionCode = 1712040201)),
    )
}
