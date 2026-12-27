/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.notebloc.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal const val NOTEBLOC_PACKAGE_NAME = "com.notebloc.app"

object NoteblocConstants {
    val COMPATIBILITY_NOTEBLOC = Compatibility(
        name = "Notebloc Scanner: PDF & OCR",
        packageName = NOTEBLOC_PACKAGE_NAME,
        apkFileType = ApkFileType.APKM,
        signatures = setOf(
            "cbd2d2fa8787ee93e8f61989cd72cabccaef9376c6fbef5c3c7ba8b4d955dd1b"
        ),
        appIconColor = 0x009688,
        targets = listOf(
            AppTarget(
                version = "6.0.3",
                versionCode = 90000603,
                minSdk = 24,
            )
        )
    )
}
