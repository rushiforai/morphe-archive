package io.github.shreeyansb.patches.aerium.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    val COMPATIBILITY_AERIUM = Compatibility(
        name = "Aerium",
        packageName = "com.aeriumbrowser.android",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x4F6BED,
        signatures = setOf(
            "bded2812df1d3154c01ae71389d452d921000200d466c1904d9adfa845685dd4"
        ),
        targets = listOf(
            AppTarget(
                version = "160.0.8195.15",
                minSdk = 29
            )
        )
    )
}
