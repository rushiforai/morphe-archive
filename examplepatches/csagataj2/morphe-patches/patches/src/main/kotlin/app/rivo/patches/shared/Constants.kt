package app.rivo.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_RIVO = Compatibility(
        name = "Rivo",
        packageName = "com.grinch.rivo4",
        description = "Modern Material 3 dialer and contacts app.",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x10B981,
        signatures = setOf(
            "af7bc8101ac9d74b935b314b71c7ee1ded0f9d45ab074c727f821189f45650c5"
        ),
        targets = listOf(
            AppTarget(
                version = "2.4",
                versionCode = 2026092100
            )
        )
    )
}
