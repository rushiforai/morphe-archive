/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.moovit.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_MOOVIT = Compatibility(
        name = "Moovit",
        packageName = "com.tranzmate",
        signatures = setOf("c42f9060274bc622dd53d1ac25dc1c0167c3023ec3d87649c3c9ec10e3ad7db0"),
        apkFileType = ApkFileType.APKM,
        targets = listOf(AppTarget(version = "5.207.1.1819", versionCode = 1819)),
    )
}
