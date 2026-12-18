package app.tikkamasalla.stremio.introskip

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val STREMIO_COMPATIBILITY = Compatibility(
        name = "Stremio",
        packageName = "com.stremio.one",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x5B67F1,
        targets = listOf(
            // Phone 2.7.1 (arm64-v8a, versionCode 23845729): every hook resolves exactly as on 2.5.0
            // (same 76 extension call sites, same optional-hook misses, no extension name lost).
            AppTarget(
                version = "2.7.1",
                description = "Stremio phone 2.7.1.",
            ),
            AppTarget(
                version = null,
                isExperimental = true,
                description = "Experimental support for Stremio Android versions.",
            ),
        ),
    )
}
