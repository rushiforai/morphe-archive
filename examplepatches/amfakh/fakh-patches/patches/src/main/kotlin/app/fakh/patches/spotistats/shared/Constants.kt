/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.spotistats.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_SPOTISTATS = Compatibility(
        name = "stats.fm",
        packageName = "dev.netlob.spotistats",
        signatures = setOf("6f37c728f5cc1b1a3c0141f2a8d841785649f9445ae13c704fe27c0fe2f59534"),
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1CD860,
        targets = listOf(AppTarget(version = "2.19.0", versionCode = 422517)),
    )
}
