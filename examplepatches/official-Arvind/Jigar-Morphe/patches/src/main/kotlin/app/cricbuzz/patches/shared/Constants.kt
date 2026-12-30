/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Modified for Jigar Morphe, 2026-12-18 (see NOTICE).
 */

package app.cricbuzz.patches.shared

import app.morphe.patcher.patch.*

/** Cricbuzz 16.12.00, the build this was read from. */
object Constants {
    const val PACKAGE = "com.cricbuzz.android"

    val COMPATIBILITY_CRICBUZZ = Compatibility(
        name = "Cricbuzz",
        packageName = PACKAGE,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00A650,
        targets = listOf(AppTarget(version = "16.12.00"), AppTarget(version = "16.13.00")),
    )
}
