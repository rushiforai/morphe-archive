/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.voidcaller.patches.shared

import app.morphe.patcher.patch.*

object Constants {
    const val PACKAGE = "com.voidware.voidcaller"

    val COMPATIBILITY_VOIDCALLER = Compatibility(
        name = "Voidcaller",
        packageName = PACKAGE,
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x5E4AE3,
        targets = listOf(
            AppTarget(version = "3.2.0.151226"),
            AppTarget(version = "3.1.1.031226"),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}
