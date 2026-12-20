/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.truecaller.patches.shared

import app.morphe.patcher.patch.*

/**
 * Truecaller ships as an app bundle (arm64 + armv7 only, no x86_64), so compatibility is APKM. The two newest stable
 * releases are supported; the hooks find Truecaller's obfuscated classes by what they do, not by name, so a newer
 * release is offered as experimental.
 */
object Constants {
    const val PACKAGE = "com.truecaller"

    val COMPATIBILITY_TRUECALLER = Compatibility(
        name = "Truecaller",
        packageName = PACKAGE,
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0B6EFD,
        targets = listOf(
            AppTarget(version = "26.47.6"),
            AppTarget(version = "26.46.7"),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}
