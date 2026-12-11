package com.nth.patches.mapswithme.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object MapsWithMeConstants {
    val COMPATIBILITY_MAPS_WITH_ME = Compatibility(
        name = "MAPS.ME",
        packageName = "com.mapswithme.maps.pro",
        description = "Since the app already has all paid features unlocked by default, there will be no patch for \"unlocking premium\"; instead, there are minor patches for specific features that were otherwise restricted. If you need a patching for a specific feature, just open an issue on my GitHub repository.",
        apkFileType = ApkFileType.APKM,
        signatures = setOf(
            "bb78b8f17484f86ae008962f1e4a3560f5c43924b3cb088d5793a0cfce08eced"
        ),
        targets = listOf(
            AppTarget(
                version = "v18.0.72060-googleRelease",
                versionCode = 72060
            )
        )
    )
}
