package com.nth.patches.playlingo.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object PlayLingoConstants {
    val COMPATIBILITY_PLAYLINGO = Compatibility(
        name = "PlayLingo",
        packageName = "app.playlingo.android",
        apkFileType = ApkFileType.XAPK,
        signatures = setOf(
            "0e6c0b1d0e4395cb898ea187874f5be74aec5bd2a2daf6e493efef3d8e743fc9"
        ),
        targets = listOf(
            AppTarget(
                version = "6.44",
                versionCode = 9
            )
        )
    )
}
