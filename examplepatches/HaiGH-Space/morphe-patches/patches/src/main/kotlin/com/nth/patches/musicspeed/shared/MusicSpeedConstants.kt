/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.musicspeed.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal const val MUSIC_SPEED_PACKAGE_NAME = "com.smp.musicspeed"

object MusicSpeedConstants {
    val COMPATIBILITY_MUSIC_SPEED = Compatibility(
        name = "Music Speed Changer",
        packageName = MUSIC_SPEED_PACKAGE_NAME,
        apkFileType = ApkFileType.APKM,
        signatures = setOf(
            "87c621ed0b73aeb62c96737a8d2ddd4e28ac1309799f9331b389d9c76ca02dc5"
        ),
        appIconColor = 0xFF5722,
        targets = listOf(
            AppTarget(
                version = "14.2.1-pl",
                versionCode = 4001667,
                minSdk = 25,
            )
        )
    )
}
