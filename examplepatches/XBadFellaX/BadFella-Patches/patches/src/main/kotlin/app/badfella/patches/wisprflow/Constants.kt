/*
 * Copyright (C) 2026 V4inwald
 *
 * Based on V4inwald/wispr-flow-patches (GPL-3.0).
 */

package app.badfella.patches.wisprflow

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    val COMPATIBILITY_WISPR_FLOW = Compatibility(
        name = "Wispr Flow",
        packageName = "com.wispr.flowapp",
        description = "Dictation app that inserts text with an accessibility service.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1F1F1F,
        signatures = setOf("0f0f93d294c479ccd0ddce1bad232af5640c1faaa468612869c2208d7714c432"),
        targets = listOf(
            AppTarget(version = "2.9.0", minSdk = 33),
            AppTarget(version = "2.9.1", minSdk = 33),
        ),
    )
}
