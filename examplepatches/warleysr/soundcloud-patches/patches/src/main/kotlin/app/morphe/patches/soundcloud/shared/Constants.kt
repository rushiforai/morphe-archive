/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.soundcloud.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    val COMPATIBILITY_SOUNDCLOUD = Compatibility(
        name = "SoundCloud",
        packageName = "com.soundcloud.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF5400,
        signatures = setOf(
            "aff930d671fa0a57b8c41d1678cc2a8ea717075a74e346942a140afa441339d2"
        ),
        targets = listOf(
            AppTarget(
                version = "2026.12.04-beta",
                minSdk = 32
            )
        )
    )
}
