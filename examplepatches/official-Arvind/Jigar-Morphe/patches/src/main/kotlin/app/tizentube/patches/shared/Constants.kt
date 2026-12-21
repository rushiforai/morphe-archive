/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.tizentube.patches.shared

import app.morphe.patcher.patch.*

object Constants {
    const val PACKAGE = "io.gh.reisxd.tizentube.cobalt"

    val COMPATIBILITY_TIZENTUBE_COBALT = Compatibility(
        name = "TizenTube Cobalt",
        packageName = PACKAGE,
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE50914,
        targets = listOf(
            AppTarget(version = "2.0.3"),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}
