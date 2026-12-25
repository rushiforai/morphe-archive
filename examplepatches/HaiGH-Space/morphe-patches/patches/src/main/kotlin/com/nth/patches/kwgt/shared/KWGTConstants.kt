/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.kwgt.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal const val KWGT_PACKAGE_NAME = "org.kustom.widget"

object KWGTConstants {
    val COMPATIBILITY_KWGT = Compatibility(
        name = "KWGT Kustom Widget Maker",
        packageName = KWGT_PACKAGE_NAME,
        apkFileType = ApkFileType.XAPK,
        targets = listOf(
            AppTarget(
                version = "3.82b621115",
                versionCode = 382621115,
                minSdk = 26,
            )
        )
    )
}
