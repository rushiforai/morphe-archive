package app.mobilkincstar.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    val COMPATIBILITY_MOBILKINCSTAR = Compatibility(
        name = "MobilKincstár",
        packageName = "hu.dorsum.clavis.kincstar.mobile",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0058A3, // Primary blue color from Kincstár
        targets = listOf(
            AppTarget(
                version = "8.10.1-1",
                versionCodes = mapOf(
                    SupportedAbi.ARM64_V8A to 827
                )
            )
        )
    )
}
