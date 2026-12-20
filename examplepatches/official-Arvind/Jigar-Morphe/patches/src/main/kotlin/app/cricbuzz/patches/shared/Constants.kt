/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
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
