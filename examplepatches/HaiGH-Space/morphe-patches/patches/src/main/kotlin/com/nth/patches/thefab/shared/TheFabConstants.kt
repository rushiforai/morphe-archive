/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.thefab.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object TheFabConstants {
    val COMPATIBILITY_FABULOUS = Compatibility(
        name = "Fabulous: Daily Habit Tracker",
        packageName = "co.thefabulous.app",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x3F51B5,
        targets = listOf(
            AppTarget(
                version = "25.1",
                versionCode = 250101
            )
        )
    )

    val COMPATIBILITY_CLARIFY = Compatibility(
        name = "Clarify: Focus & Task Manager",
        packageName = "co.thefab.tm",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x3F51B5,
        targets = listOf(
            AppTarget(
                version = "25.1",
                versionCode = 250101
            )
        )
    )

    val COMPATIBILITY_AMBIANCE = Compatibility(
        name = "Ambiance",
        packageName = "co.thefab.ambiance",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x3F51B5,
        targets = listOf(
            AppTarget(
                version = "25.1",
                versionCode = 250101
            )
        )
    )
}
